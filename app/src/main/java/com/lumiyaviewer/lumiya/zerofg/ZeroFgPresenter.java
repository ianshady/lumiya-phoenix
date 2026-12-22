package com.lumiyaviewer.lumiya.zerofg;

import android.view.Surface;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * ZeroFG Phase 1 presenter bridge (clean 9.82 line, default OFF).
 *
 * <p>GLES keeps rendering exactly as today, except its final frame goes
 * into an AHardwareBuffer ring slot instead of the window surface.
 * Vulkan imports that AHB and blits it 1:1 to a plain
 * {@link android.view.SurfaceView}'s swapchain (FIFO). No frame
 * generation in phase 1; this proves surface handoff, resize/rotation,
 * pause/resume and fail-open before ZeroFG is wired in phase 2.
 *
 * <p>Fail-open contract: nothing here throws for a native failure.
 * {@link #create} returns null, other calls return a negative status,
 * and {@link #hasFailed()} / {@link #lastError()} let the caller poll
 * and fall back to the GLSurfaceView path for the session. The feature
 * is gated by {@link #isCapable()} and must stay behind a default-off
 * setting; this class never enables itself.
 *
 * <p>Threading (BUILD 9.84): {@link #acquireSlot},
 * {@link #bindSlotTexture}, {@link #createFenceFd} and
 * {@link #submitFrame} are called on the GL render thread, but
 * submitFrame only enqueues -- a dedicated native presenter thread
 * owns the blocking FIFO swapchain acquire/submit/present, so the
 * GL thread keeps its eglSwapInterval(1) pace. (9.83-diag convicted
 * the old synchronous GL-thread submit at 18.9 ms/frame, 61% of the
 * interval, halving FPS.) Slot state is atomic natively and no lock
 * is held across a blocking Vulkan call. Lifecycle ops quiesce the
 * presenter thread before touching swapchain/ring; close() joins it
 * before teardown. EGLImage teardown still makes the render thread
 * (or a paused renderer) the safest place for resizeRender/destroy.
 * stats/lastError may be polled from any thread and never block
 * behind the presenter thread.
 *
 * <p>Per-frame sequence on the render thread:
 * <pre>
 *   int slot = presenter.acquireSlot(50);
 *   if (slot &lt; 0) { skip frame; }
 *   presenter.bindSlotTexture(slot, tex[slot]);   // GL context current
 *   glBindFramebuffer(FBO[slot]); render scene+HUD at render size;
 *   int fd = presenter.createFenceFd();           // glFlush + fence
 *   presenter.submitFrame(slot, fd, seq++, 100);  // enqueue; native owns fd
 * </pre>
 * If rendering is abandoned after acquire, call {@link #abortSlot}.
 * If {@link Stats#ringGeneration} changes (render-size resize), every
 * slot texture must be rebound/reattached before next use.
 */
public final class ZeroFgPresenter implements AutoCloseable {

    // Status codes; mirror zerofg_presenter.h.
    public static final int OK = 0;
    public static final int ERR_INVALID_ARGUMENT = -1;
    public static final int ERR_NOT_CAPABLE = -2;
    public static final int ERR_VULKAN = -3;
    public static final int ERR_NO_SLOT = -4;
    public static final int ERR_SUSPENDED = -5;
    public static final int ERR_ACQUIRE_TIMEOUT = -6;
    public static final int ERR_EGL = -7;
    public static final int ERR_AHB = -8;
    public static final int ERR_WRONG_STATE = -9;
    public static final int ERR_DEVICE_LOST = -10;

    public static final int STATE_CREATED = 0;
    public static final int STATE_SUSPENDED = 1;
    public static final int STATE_FAILED = 2;

    // Capability bits; mirror zerofg_presenter.h.
    public static final int CAP_VULKAN_1_3 = 1 << 0;
    public static final int CAP_SYNC2 = 1 << 1;
    public static final int CAP_STORAGE_EXT_FORMATS = 1 << 2;
    public static final int CAP_A2B10_STORAGE = 1 << 3;
    public static final int CAP_AHB_EXTENSION = 1 << 4;
    public static final int CAP_EXTERNAL_SEMAPHORE_FD = 1 << 5;
    public static final int CAP_SWAPCHAIN = 1 << 6;
    public static final int CAP_ANDROID_SURFACE = 1 << 7;
    public static final int CAP_RGBA8_BLIT_SRC = 1 << 8;
    public static final int CAP_GRAPHICS_QUEUE = 1 << 9;
    public static final int CAP_AHB_ALLOC = 1 << 10;
    public static final int CAP_REQUIRED = (1 << 11) - 1;

    private static final boolean LIBRARY_LOADED;
    private static volatile String lastCreateError = "";

    static {
        boolean loaded;
        try {
            System.loadLibrary("zerofgpresenter");
            loaded = true;
        } catch (Throwable t) {
            loaded = false;
            lastCreateError = "loadLibrary zerofgpresenter: " + t;
        }
        LIBRARY_LOADED = loaded;
    }

    private long handle;
    /* BUILD 9.96: handle use-after-close guard. Uses
     * take the read lock, close() the write lock, so a
     * native call can never race nativeDestroy on the
     * same handle (was: check-then-call vs close). */
    private final ReentrantReadWriteLock handleLock =
            new ReentrantReadWriteLock();

    private ZeroFgPresenter(long handle) {
        this.handle = handle;
    }

    // ---- capability -------------------------------------------------

    /** Bitmask of CAP_*; 0 if the native library failed to load. Cached natively. */
    public static int capabilityMask() {
        return LIBRARY_LOADED ? nativeCapabilityMask() : 0;
    }

    /** Human-readable capability report (probe-style PASS/FAIL lines). */
    public static String capabilityReport() {
        if (!LIBRARY_LOADED) return "FAIL " + lastCreateError + "\n";
        String r = nativeCapabilityReport();
        return r != null ? r : "FAIL capability report null\n";
    }

    /** True only if every phase-2 requirement is present. Does not enable anything. */
    public static boolean isCapable() {
        return (capabilityMask() & CAP_REQUIRED) == CAP_REQUIRED;
    }

    // ---- lifecycle --------------------------------------------------

    /**
     * Create a presenter presenting to {@code surface} (from a plain
     * SurfaceView's holder), with an AHB ring of {@code ringSize} slots
     * (clamped 2..4, 3 recommended) at render size
     * {@code renderWidth x renderHeight} (the render-scale size; the
     * blit scales to the swapchain extent). Returns null on any
     * failure -- see {@link #lastCreateError()} -- and the caller stays
     * on the GLSurfaceView path.
     */
    public static ZeroFgPresenter create(Surface surface, int renderWidth,
                                         int renderHeight, int ringSize,
                                         int generationMultiplier) {
        if (!LIBRARY_LOADED || surface == null || !surface.isValid()) {
            if (LIBRARY_LOADED) lastCreateError = "null/invalid surface";
            return null;
        }
        long h = nativeCreate(surface, renderWidth, renderHeight, ringSize,
                generationMultiplier);
        if (h == 0) {
            String e = nativeLastCreateError();
            lastCreateError = e != null ? e : "nativeCreate failed";
            return null;
        }
        return new ZeroFgPresenter(h);
    }

    public static String lastCreateError() {
        return lastCreateError;
    }

    /**
     * Attach a new surface (resume / surface recreated), or detach with
     * null (pause / surface destroyed). Detach keeps device + ring;
     * submit returns ERR_SUSPENDED until a surface is attached again.
     * Quiesces the presenter thread first (queued frames drop).
     * Call detach before the old Surface is invalidated where possible.
     */
    public int setSurface(Surface surface) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeSetSurface(handle, surface);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * Surface extent changed (rotation/resize). Swapchain is recreated
     * lazily before the next submit; pass the holder's new size.
     */
    public int resizeSurface(int width, int height) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeResizeSurface(handle, width, height);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * Render size changed (render-scale setting). Reallocates the AHB
     * ring (waits for in-flight frames), bumps ringGeneration; rebind
     * slot textures afterwards. Safest on the render thread.
     */
    public int resizeRender(int width, int height) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeResizeRender(handle, width, height);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * GLES FBO origin is bottom-left, Vulkan/swapchain row 0 is top, so
     * the blit flips Y by default. Exposed so the on-device verdict can
     * flip it without a rebuild if a driver disagrees.
     */
    public int setFlipY(boolean flipY) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeSetFlipY(handle, flipY);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * Forget cached EGLImages after EGL context/display loss.
     * {@code destroyThem=false} leaks them deliberately when the old
     * display is already terminated and destroying would be unsafe.
     */
    public int invalidateEglCache(boolean destroyThem) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeInvalidateEglCache(handle, destroyThem);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /** Idempotent. Stops + joins the presenter thread, frees native. */
    @Override
    public void close() {
        handleLock.writeLock().lock();
        try {
            long h = handle;
            handle = 0;
            if (h != 0) nativeDestroy(h);
        } finally {
            handleLock.writeLock().unlock();
        }
    }

    // ---- per-frame (render thread) ----------------------------------

    /**
     * Acquire a free ring slot to render into, waiting up to
     * {@code timeoutMs} for Vulkan to finish reading the oldest slot
     * (0 = poll). Returns slot index &gt;= 0, or a negative status
     * (ERR_NO_SLOT: skip this frame, do not render).
     */
    public int acquireSlot(int timeoutMs) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeAcquireSlot(handle, timeoutMs);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * Bind the slot's AHB (via EGLImage, cached per slot) to the
     * Java-owned GL texture {@code texId}. GL context must be current.
     * Attach the texture to an FBO afterwards (per-slot FBOs preferred).
     */
    public int bindSlotTexture(int slot, int texId) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeBindSlotTexture(handle, slot, texId);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * glFlush + EGL native fence, dup'd to an fd. Call after rendering
     * the slot. Returns fd &gt;= 0 owned by the caller, or -1 on
     * failure (then either glFinish and submit with fd -1, or abort).
     */
    public int createFenceFd() {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return -1;
            return nativeCreateFenceFd(handle);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * Enqueue the rendered slot for the native presenter thread
     * (BUILD 9.84) and return immediately. Always takes ownership of
     * {@code fenceFd} (consumed by Vulkan import, or closed natively
     * on failure/drop) -- never close or reuse it after this call.
     * fd -1 means "no wait" and is only safe after glFinish.
     * {@code timeoutMs} is the presenter thread's FIFO acquire
     * timeout (100 ms); on timeout that frame is dropped natively
     * and counted in stats. Returns OK when queued, ERR_SUSPENDED /
     * ERR_NO_SLOT for backpressure drops (not failure), or a hard
     * status. Poll {@link #stats()} for framesPresented advance and
     * STATE_FAILED. {@code seq} is caller frame number, echoed in
     * stats for presented-vs-real accounting.
     */
    public int submitFrame(int slot, int fenceFd, long seq, int timeoutMs) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) {
                // Still honour fd ownership so callers never leak/double-close.
                if (fenceFd >= 0) nativeCloseFd(fenceFd);
                return ERR_WRONG_STATE;
            }
            return nativeSubmitFrame(handle, slot, fenceFd, seq, timeoutMs);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /** Return an acquired slot without presenting (render abandoned). */
    public int abortSlot(int slot) {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return ERR_WRONG_STATE;
            return nativeAbortSlot(handle, slot);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /** Diagnostic only: native AHardwareBuffer* for a slot. Never release it. */
    public long slotAhbPtr(int slot) {
        handleLock.readLock().lock();
        try {
            return handle == 0 ? 0 : nativeSlotAhbPtr(handle, slot);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    // ---- polling ----------------------------------------------------

    /** Immutable stats snapshot; poll from any thread. */
    public static final class Stats {
        public final int state;
        public final long framesPresented;
        public final long framesDropped;
        public final long acquireTimeouts;
        public final long swapchainRecreates;
        public final long failures;
        public final int lastVkResult;
        public final long ringGeneration;
        public final int swapchainWidth;
        public final int swapchainHeight;
        public final int renderWidth;
        public final int renderHeight;
        public final int ringSize;
        public final long lastSeq;
        public final long generatedPresented;
        public final long realPresented;
        public final boolean genInitInProgress;

        Stats(long[] v) {
            state = (int) v[0];
            framesPresented = v[1];
            framesDropped = v[2];
            acquireTimeouts = v[3];
            swapchainRecreates = v[4];
            failures = v[5];
            lastVkResult = (int) v[6];
            ringGeneration = v[7];
            swapchainWidth = (int) v[8];
            swapchainHeight = (int) v[9];
            renderWidth = (int) v[10];
            renderHeight = (int) v[11];
            ringSize = (int) v[12];
            lastSeq = v[13];
            generatedPresented = v.length > 14 ? v[14] : 0;
            realPresented = v.length > 15 ? v[15] : 0;
            genInitInProgress = v.length > 16 && v[16] != 0;
        }
    }

    public Stats stats() {
        handleLock.readLock().lock();
        try {
            long[] v = handle == 0 ? null : nativeStats(handle);
            if (v == null || v.length < 14) v = new long[17];
            return new Stats(v);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /**
     * BUILD 9.87 watchdog degrade: latch frame generation off
     * natively; the presenter thread continues 1:1. Used when no
     * present succeeds for the watchdog window while generating, so
     * a generation stall degrades to plain presentation instead of
     * killing the presenter outright.
     */
    /**
     * BUILD 9.87 watchdog first expiry: advance the native engine
     * tier (ReallyZero Auto -&gt; Compat) on the presenter thread.
     */
    public void fallbackGeneration() {
        handleLock.readLock().lock();
        try {
            if (handle != 0) nativeFallbackGeneration(handle);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    public void disableGeneration() {
        handleLock.readLock().lock();
        try {
            if (handle != 0) nativeDisableGeneration(handle);
        } finally {
            handleLock.readLock().unlock();
        }
    }
    /** BUILD 9.88: Android thermal status (0 none .. 3 severe+).
     * Moderate lowers generation resolution; severe suspends
     * generation to 1:1 until the phone cools. */
    public void setThermalStatus(int status) {
        handleLock.readLock().lock();
        try {
            if (handle != 0) nativeSetThermalStatus(handle, status);
        } finally {
            handleLock.readLock().unlock();
        }
    }

    /** True when unrecoverable: destroy and fall back for the session. */
    public boolean hasFailed() {
        handleLock.readLock().lock();
        try {
            return handle == 0 || stats().state == STATE_FAILED;
        } finally {
            handleLock.readLock().unlock();
        }
    }

    public String lastError() {
        handleLock.readLock().lock();
        try {
            if (handle == 0) return "presenter closed";
            String e = nativeLastError(handle);
            return e != null ? e : "";
        } finally {
            handleLock.readLock().unlock();
        }
    }

    // ---- native -----------------------------------------------------

    private static native int nativeCapabilityMask();
    private static native String nativeCapabilityReport();
    private static native String nativeLastCreateError();
    private static native long nativeCreate(Surface surface, int renderWidth,
                                            int renderHeight, int ringSize,
                                            int generationMultiplier);
    private static native void nativeDestroy(long handle);
    private static native int nativeSetSurface(long handle, Surface surface);
    private static native int nativeResizeSurface(long handle, int w, int h);
    private static native int nativeResizeRender(long handle, int w, int h);
    private static native int nativeSetFlipY(long handle, boolean flipY);
    private static native int nativeInvalidateEglCache(long handle, boolean destroyThem);
    private static native int nativeAcquireSlot(long handle, int timeoutMs);
    private static native int nativeBindSlotTexture(long handle, int slot, int texId);
    private static native int nativeCreateFenceFd(long handle);
    private static native int nativeSubmitFrame(long handle, int slot, int fenceFd,
                                                long seq, int timeoutMs);
    private static native int nativeAbortSlot(long handle, int slot);
    private static native long nativeSlotAhbPtr(long handle, int slot);
    private static native long[] nativeStats(long handle);
    private static native String nativeLastError(long handle);
    private static native void nativeFallbackGeneration(long handle);
    private static native void nativeDisableGeneration(long handle);
    private static native void nativeSetThermalStatus(long handle, int status);
    private static native void nativeCloseFd(int fd);
}
