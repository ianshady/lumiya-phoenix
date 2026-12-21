package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.GLES30;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.zerofg.ZeroFgPresenter;

/**
 * BUILD 9.82 ZeroFG phase 1: GL-thread frame sink. After the renderer
 * finishes a frame into the window framebuffer exactly as today, this
 * blit-copies it into the next AHardwareBuffer ring slot for the
 * Vulkan presenter, which presents it 1:1 on a SurfaceView above the
 * GL surface. No frame generation yet.
 *
 * Fail-open: any failure reports through {@link Listener#onFailure}
 * once and the sink goes inert; the GL surface underneath always
 * holds the current frame, so removing the Vulkan view is a seamless
 * fallback. Nothing here throws into onDrawFrame.
 *
 * BUILD 9.84 presenter-thread decoupling: the 9.83-diag timing log
 * convicted the synchronous native submit on this thread -- 18.9 ms
 * average, 61% of the 31.6 ms frame interval, vsync-quantised
 * alternating waits halving FPS (61 -&gt; 30) and starving per-frame
 * rezzing work. submitFrame now only enqueues {slot, fenceFd, seq}
 * to a dedicated native presenter thread that owns the blocking FIFO
 * acquire/submit/present; this thread blits, fences, enqueues and
 * returns (~0.4 ms of copy/fence work in the log). The hidden GL
 * surface keeps its normal eglSwapInterval(1) pacing -- the 9.83
 * interval-0 machinery is removed -- and the 3-slot ring absorbs
 * phase between the two pacers (+~1 frame presented latency).
 * Ring-full / suspended drops are backpressure, not failure; the
 * sink fail-opens only on a hard native state or if no present
 * succeeds for ~2 s while frames are being enqueued (watchdog).
 * First-presented and failure callbacks fire from this GL thread by
 * polling native stats, never from the native presenter thread.
 *
 * All methods run on the GL render thread with the context current,
 * except the constructor.
 */
public final class ZeroFgFrameSink {

    public interface Listener {
        /** Called on the GL thread; post view work to the UI thread. */
        void onFailure(String reason, boolean hardFailure);
        /** First frame successfully presented (GL thread, via stats). */
        void onFirstPresented();
        /** BUILD 9.87: first generated frame presented. */
        void onFirstGenerated();
    }

    private static final int RING = 6;  // BUILD 9.86 x3/x4 phases hold prev + queue
    /** Presenter-thread FIFO acquire timeout (BUILD 9.84: 50 -&gt; 100;
     * cap-30/display-60 waits ~33 ms legitimately, and 100 ms bounds
     * lifecycle quiesce/join latency). */
    static final int SUBMIT_TIMEOUT_MS = 100;
    /** Fail open if no present succeeds for this long while frames
     * are being enqueued/dropped as backpressure. */
    static final long NO_PRESENT_WATCHDOG_MS = 2000;

    private final ZeroFgPresenter presenter;
    private final Listener listener;
    private final int[] textures = new int[RING];
    private final int[] fbos = new int[RING];
    private final long[] boundGenerationSlots = {-1, -1, -1, -1, -1, -1};
    private int width;
    private int height;
    private long boundGeneration = -1;
    private long seq;
    private long presentedObserved;
    private long attemptsSincePresent;
    private long lastPresentAdvanceMs;
    private boolean failed;
    private boolean firstPresentedFired;
    /** BUILD 9.87: watchdog degrade stage 0=none, 1=tier fallback,
     * 2=generation off (1:1); next expiry fail-opens. */
    private int watchdogStage;

    public ZeroFgFrameSink(ZeroFgPresenter presenter, Listener listener) {
        this.presenter = presenter;
        this.listener = listener;
        this.lastPresentAdvanceMs = System.currentTimeMillis();
    }

    /** Pure gate seam for the rig: feature path only when every term holds. */
    public static boolean gateOpen(boolean prefEnabled, boolean advanced,
            boolean arm64, boolean capable) {
        return prefEnabled && advanced && arm64 && capable;
    }

    /**
     * BUILD 9.84 pacing seam: the GL surface always swaps at interval
     * 1, presenter active or not. The two vsync pacers (GL swap and
     * Vulkan FIFO) now run on different threads with the ring between
     * them; 9.83's interval-0 single-pacer machinery is gone, so
     * fail-open needs no pacing restore.
     */
    public static int glSwapInterval(boolean presenterActive) {
        return 1;
    }

    /** Watchdog seam: expired only while frames are being attempted. */
    public static boolean watchdogExpired(long lastAdvanceMs, long nowMs,
            long attemptsSincePresent) {
        return attemptsSincePresent > 0
                && nowMs - lastAdvanceMs >= NO_PRESENT_WATCHDOG_MS;
    }

    public void afterFrame(int frameWidth, int frameHeight) {
        if (failed || frameWidth <= 0 || frameHeight <= 0) {
            return;
        }
        try {
            afterFrameInner(frameWidth, frameHeight);
        } catch (Throwable t) {
            fail("sink exception: " + t, false);
        }
    }

    private void afterFrameInner(int frameWidth, int frameHeight) {
        ZeroFgPresenter.Stats stats = presenter.stats();
        if (!pollPresenter(stats)) {
            return;
        }
        if (frameWidth != width || frameHeight != height) {
            int st = presenter.resizeRender(frameWidth, frameHeight);
            if (st != ZeroFgPresenter.OK) {
                fail("resizeRender " + frameWidth + "x" + frameHeight
                        + " status " + st + ": " + presenter.lastError(), false);
                return;
            }
            width = frameWidth;
            height = frameHeight;
            boundGeneration = -1;
            stats = presenter.stats();
        }
        int slot = presenter.acquireSlot(0);
        if (slot < 0) {
            // Ring full: presenter is a frame behind. Backpressure
            // drop only; the watchdog decides if it is truly stuck.
            attemptsSincePresent++;
            return;
        }
        if (!ensureSlotFbo(slot, stats.ringGeneration)) {
            presenter.abortSlot(slot);
            return;
        }
        GLES30.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, 0);
        GLES30.glBindFramebuffer(GLES30.GL_DRAW_FRAMEBUFFER, fbos[slot]);
        GLES30.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height,
                GLES20.GL_COLOR_BUFFER_BIT, GLES20.GL_NEAREST);
        int glErr = GLES20.glGetError();
        GLES30.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, 0);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        if (glErr != GLES20.GL_NO_ERROR) {
            presenter.abortSlot(slot);
            fail("glBlitFramebuffer error 0x" + Integer.toHexString(glErr), false);
            return;
        }
        int fenceFd = presenter.createFenceFd();
        if (fenceFd < 0) {
            // No native fence on this driver: finish synchronously and
            // submit with no wait (documented safe in ZeroFgPresenter).
            GLES20.glFinish();
        }
        // Enqueue only (BUILD 9.84): returns immediately; the native
        // presenter thread blocks on FIFO acquire, not this thread.
        int st = presenter.submitFrame(slot, fenceFd, seq++,
                SUBMIT_TIMEOUT_MS);
        if (st == ZeroFgPresenter.OK) {
            attemptsSincePresent++;
        } else if (st == ZeroFgPresenter.ERR_SUSPENDED) {
            // Surface detached (pause): not a failure, and the
            // watchdog clock restarts so resume gets a full window.
            lastPresentAdvanceMs = System.currentTimeMillis();
            attemptsSincePresent = 0;
        } else if (st == ZeroFgPresenter.ERR_NO_SLOT
                || st == ZeroFgPresenter.ERR_ACQUIRE_TIMEOUT) {
            attemptsSincePresent++;
        } else {
            fail("enqueue status " + st + ": " + presenter.lastError(),
                    st == ZeroFgPresenter.ERR_DEVICE_LOST
                            || st == ZeroFgPresenter.ERR_NOT_CAPABLE);
        }
    }

    /**
     * Poll native presenter progress on the GL thread: first-present
     * callback, hard-failure latch, no-present watchdog. Returns
     * false when the sink has failed open and must stop.
     */
    private boolean pollPresenter(ZeroFgPresenter.Stats stats) {
        long now = System.currentTimeMillis();
        if (stats.generatedPresented > generatedObserved) {
            generatedObserved = stats.generatedPresented;
            lastGeneratedAdvanceMs = now;
            if (!firstGeneratedFired) {
                firstGeneratedFired = true;
                if (listener != null) listener.onFirstGenerated();
            }
        }
        // BUILD 9.87 FPS pair correctness: real and presented rates
        // from the SAME 1 s window over native presented counters
        // (realPresented / framesPresented). The old pair mixed the
        // renderer's 10-frame real estimate with a 500 ms presented
        // window, so the two numbers described different intervals
        // and burst/backlog skewed the presented side.
        if (fpsWindowStartMs == 0) {
            fpsWindowStartMs = now;
            fpsWindowCount = stats.framesPresented;
            fpsWindowRealCount = stats.realPresented;
        } else if (now - fpsWindowStartMs >= 1000) {
            presentedFps = (stats.framesPresented - fpsWindowCount)
                    * 1000.0f / (now - fpsWindowStartMs);
            realPresentedFps = (stats.realPresented - fpsWindowRealCount)
                    * 1000.0f / (now - fpsWindowStartMs);
            fpsWindowStartMs = now;
            fpsWindowCount = stats.framesPresented;
            fpsWindowRealCount = stats.realPresented;
        }
        if (stats.framesPresented > presentedObserved) {
            presentedObserved = stats.framesPresented;
            attemptsSincePresent = 0;
            lastPresentAdvanceMs = now;
            if (!firstPresentedFired) {
                firstPresentedFired = true;
                Debug.Printf("ZEROFG presenter: first frame presented %dx%d",
                        width, height);
                if (listener != null) listener.onFirstPresented();
            }
        }
        if (stats.state == ZeroFgPresenter.STATE_FAILED) {
            fail("presenter failed: " + presenter.lastError(), true);
            return false;
        }
        long watchdogMs = watchdogStage == 0
                ? NO_PRESENT_WATCHDOG_MS : 500L;
        if (attemptsSincePresent > 0
                && now - lastPresentAdvanceMs >= watchdogMs) {
            // BUILD 9.87: engine init compile runs on the presenter
            // thread; extend the first window (capped 10 s) while it
            // is genuinely in progress instead of fail-opening
            // mid-compile.
            if (watchdogStage == 0 && stats.genInitInProgress) {
                if (initStallStartMs == 0) initStallStartMs = now;
                if (now - initStallStartMs < 10000) {
                    lastPresentAdvanceMs = now;
                    return true;
                }
            }
            // BUILD 9.87: degrade before dying, in stages. First
            // expiry advances the engine tier (Auto -> Compat);
            // second latches generation off for 1:1; only a third
            // (1:1 also stalled) fail-opens to GL with the toast.
            // 9.86's full-quality Zero engine watchdog-stopped the
            // presenter at x2/x3/x4 with no runtime fallback at all.
            if (watchdogStage < 2) {
                watchdogStage++;
                if (watchdogStage == 1) {
                    presenter.fallbackGeneration();
                } else {
                    presenter.disableGeneration();
                }
                Debug.Printf("ZEROFG watchdog stage %d: no present "
                        + "for %dms; %s (presented=%d dropped=%d "
                        + "acquireTimeouts=%d)",
                        watchdogStage, NO_PRESENT_WATCHDOG_MS,
                        watchdogStage == 1
                                ? "engine tier fallback requested"
                                : "generation latched off, 1:1 continues",
                        presentedObserved, stats.framesDropped,
                        stats.acquireTimeouts);
                attemptsSincePresent = 0;
                lastPresentAdvanceMs = now;
                return true;
            }
            fail("no successful present for " + NO_PRESENT_WATCHDOG_MS
                    + "ms while enqueueing (presented="
                    + presentedObserved + " dropped=" + stats.framesDropped
                    + " acquireTimeouts=" + stats.acquireTimeouts + ")",
                    false);
            return false;
        }
        return true;
    }

    private boolean ensureSlotFbo(int slot, long generation) {
        if (fbos[slot] != 0 && generation == boundGeneration) {
            return true;
        }
        if (fbos[slot] == 0) {
            int[] one = new int[1];
            GLES20.glGenTextures(1, one, 0);
            textures[slot] = one[0];
            GLES20.glGenFramebuffers(1, one, 0);
            fbos[slot] = one[0];
            if (textures[slot] == 0 || fbos[slot] == 0) {
                fail("glGen texture/fbo returned 0", false);
                return false;
            }
        }
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        int st = presenter.bindSlotTexture(slot, textures[slot]);
        if (st != ZeroFgPresenter.OK) {
            fail("bindSlotTexture status " + st + ": "
                    + presenter.lastError(), false);
            return false;
        }
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbos[slot]);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER,
                GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D,
                textures[slot], 0);
        int fbStatus = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        if (fbStatus != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            fail("AHB FBO incomplete 0x" + Integer.toHexString(fbStatus), false);
            return false;
        }
        // Rebind every slot lazily after a generation change: only mark
        // the generation once this slot is bound; other slots rebind on
        // their next acquire because their FBO still points at the old
        // texture image. Track per-slot via boundGenerationSlots.
        boundGenerationSlots[slot] = generation;
        boolean allBound = true;
        for (long g : boundGenerationSlots) if (g != generation) allBound = false;
        if (allBound) {
            boundGeneration = generation;
        }
        return true;
    }

    private void fail(String reason, boolean hardFailure) {
        if (failed) return;
        failed = true;
        Debug.Printf("ZEROFG presenter fail-open: %s", reason);
        if (listener != null) listener.onFailure(reason, hardFailure);
    }

    /** GL resources die with the context; forget ids, keep the sink. */
    public void onContextLost() {
        for (int i = 0; i < RING; i++) {
            textures[i] = 0;
            fbos[i] = 0;
            boundGenerationSlots[i] = -1;
        }
        boundGeneration = -1;
        width = 0;
        height = 0;
        // Context loss usually pairs with pause/resume; give the
        // watchdog a fresh window instead of failing on stale time.
        lastPresentAdvanceMs = System.currentTimeMillis();
        attemptsSincePresent = 0;
        try {
            presenter.invalidateEglCache(false);
        } catch (Throwable ignored) {
        }
    }

    /** Release GL objects (context current). Sink unusable afterwards. */
    public void releaseGl() {
        failed = true;
        for (int i = 0; i < RING; i++) {
            if (fbos[i] != 0) GLES20.glDeleteFramebuffers(1, fbos, i);
            if (textures[i] != 0) GLES20.glDeleteTextures(1, textures, i);
            fbos[i] = 0;
            textures[i] = 0;
        }
    }

    /** Frames the presenter thread has actually presented (polled). */
    public long presentedCount() {
        return presentedObserved;
    }

    // BUILD 9.85: presented-rate estimate for the FPS counter pair
    // (real -> presented). Updated in pollPresenter on the GL thread.
    private volatile float presentedFps;
    private volatile float realPresentedFps;
    private volatile long generatedObserved;
    private volatile long lastGeneratedAdvanceMs;
    private boolean firstGeneratedFired;
    private long initStallStartMs;
    private long fpsWindowStartMs;
    private long fpsWindowCount;
    private long fpsWindowRealCount;

    public float presentedFps() { return presentedFps; }
    /** BUILD 9.87: real frames presented/s, same window as presented. */
    public float realPresentedFps() { return realPresentedFps; }
    public long generatedCount() { return generatedObserved; }
    /** Generation actually producing recently (not ever, not degraded). */
    public boolean generationRecentlyActive() {
        return generatedObserved > 0 && watchdogStage < 2
                && System.currentTimeMillis() - lastGeneratedAdvanceMs < 1500;
    }
}
