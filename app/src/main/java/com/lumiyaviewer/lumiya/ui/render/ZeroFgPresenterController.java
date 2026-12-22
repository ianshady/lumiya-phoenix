package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.PowerManager;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.ZeroFgFrameSink;
import com.lumiyaviewer.lumiya.zerofg.ZeroFgPresenter;

/**
 * BUILD 9.82 ZeroFG phase 1: owns the Vulkan presenter SurfaceView and
 * its lifecycle. Default OFF (pref gl_zerofg_presenter). The GL surface
 * keeps rendering and presenting underneath exactly as before; the
 * Vulkan view sits above it (media-overlay z-order, below Android UI)
 * presenting copies of the same frames 1:1. Any failure removes the
 * Vulkan view and the user is back on the untouched GL path -- that is
 * the fail-open contract, and why other phones are unchanged: pref off
 * or incapable means no native library load, no view, no GL state.
 *
 * No frame generation in phase 1.
 */
public final class ZeroFgPresenterController {

    public static final String PREF_KEY = "gl_zerofg_presenter";
    public static final String GENERATION_PREF_KEY = "gl_zerofg_generation";
    private static final String MARKER_KEY = "gl_zerofg_presenter_attempting";

    private final WorldViewActivity activity;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    private SurfaceView vulkanView;
    private ZeroFgPresenter presenter;
    private ZeroFgFrameSink sink;
    private boolean desired;
    private boolean desiredGeneration;
    private boolean activeGeneration;
    private int desiredMultiplier = 2;
    private int activeMultiplier = 2;
    private boolean starting;
    private boolean sessionFailed;
    private int renderScalePercent = 75;
    // BUILD 9.95: payoff guard (PayoffGuard) polled every
    // 2 s while the presenter exists. Android
    // heat detector OFF (9.91, stays off); native status tiers
    // (0 full / 2 reduced resolution / 3 suspended 1:1)
    // are driven by the guard only.
    private int thermalStatus;
    private final PayoffGuard payoffGuard = new PayoffGuard();
    private final Runnable thermalPoll = new Runnable() {
        @Override public void run() {
            ZeroFgPresenter p = presenter;
            if (p == null) return;
            /* BUILD 9.96: repost in finally -- a throw in
             * the guard/toast/native status used to kill
             * payoff polling for the session. Heat detector
             * stays OFF; this is the payoff guard only. */
            try {
            long nowMs = System.currentTimeMillis();
            float realFps = realPresentedFps();
            int action = payoffGuard.sample(nowMs,
                    activeGeneration, realFps);
            if (action == PayoffGuard.ACTION_PAUSED) {
                Debug.Printf("ZEROFG payoff guard: paused "
                        + "(real %.1f FPS sustained low), "
                        + "quiet retry at reduced cost", realFps);
                if (payoffGuard.toastDue(nowMs)) {
                    Toast.makeText(activity,
                            "Frame generation paused: not keeping up "
                                    + "(will retry quietly)",
                            Toast.LENGTH_LONG).show();
                }
            } else if (action
                    == PayoffGuard.ACTION_RESUMED_REDUCED) {
                Debug.Printf("ZEROFG payoff guard: retrying "
                        + "at reduced generation resolution");
            } else if (action == PayoffGuard.ACTION_BACK_TO_FULL) {
                Debug.Printf("ZEROFG payoff guard: healthy, "
                        + "back to full generation");
            }
            int status = payoffGuard.status();
            if (status != thermalStatus) {
                thermalStatus = status;
                Debug.Printf("ZEROFG generation status %d", status);
                p.setThermalStatus(status);
            }
            } catch (Throwable t) {
                Debug.Printf("ZEROFG payoff poll threw: %s", t);
            } finally {
                if (presenter == p) {
                    uiHandler.postDelayed(this, 2000);
                }
            }
        }
    };

    public ZeroFgPresenterController(WorldViewActivity activity) {
        this.activity = activity;
    }

    private SharedPreferences prefs() {
        return PreferenceManager.getDefaultSharedPreferences(
                activity.getBaseContext());
    }

    private static boolean isArm64() {
        for (String abi : Build.SUPPORTED_ABIS) {
            if ("arm64-v8a".equals(abi)) return true;
        }
        return false;
    }

    /**
     * Push desired state from WorldViewActivity.onResume, after render
     * scale is set and before the GL view resumes.
     */
    public void applyDesiredState(boolean prefEnabled, boolean generation,
            int multiplier, int renderScale, FrameLayout holder,
            WorldSurfaceView glView) {
        multiplier = RenderSettings.snapZeroFgMultiplier(multiplier);
        /* BUILD 9.94: if a presenter already exists and the
         * scale changed, re-apply the Vulkan fixed size instead
         * of leaving the swapchain at the old extent. */
        if (renderScale != this.renderScalePercent
                && vulkanView != null) {
            this.renderScalePercent = renderScale;
            android.view.ViewParent parent = vulkanView.getParent();
            if (parent instanceof FrameLayout) {
                applyFixedSize(vulkanView, (FrameLayout) parent);
            }
        }
        this.renderScalePercent = renderScale;
        // BUILD 9.85: generation implies the presenter.
        prefEnabled = prefEnabled || generation;
        this.desired = prefEnabled;
        this.desiredGeneration = generation;
        this.desiredMultiplier = multiplier;
        if (generation != activeGeneration
                || (generation && multiplier != activeMultiplier)) {
            // BUILD 9.87: a changed generation config is a new
            // attempt; a previous config's session failure must not
            // block it (x3 fail then x4 never started).
            sessionFailed = false;
            payoffGuard.reset(System.currentTimeMillis());
        }
        if (presenter != null && (generation != activeGeneration
                || (generation && multiplier != activeMultiplier))) {
            // Toggle generation/multiplier: recreate presenter.
            teardown(holder, glView);
        }
        if (!prefEnabled) {
            sessionFailed = false;
            stop(holder, glView);
            return;
        }
        if (presenter != null || starting || sessionFailed) {
            return;
        }
        // Cheap Java gate before any native load: Advanced (wantGL20
        // implies the ES3 context the blit needs) + arm64 (only ABI
        // with the .so). Basic/other-ABI sessions stay bit-identical.
        if (!glView.isWantGL20() || !isArm64()) {
            Debug.Printf("ZEROFG presenter: gate closed (advanced=%s arm64=%s)",
                    glView.isWantGL20(), isArm64());
            return;
        }
        if (prefs().getBoolean(MARKER_KEY, false)) {
            // Previous attempt never reached first present: it died hard
            // (driver crash class). Do not retry until re-enabled.
            Debug.Printf("ZEROFG presenter: build-guard marker set, auto-off");
            autoUncheck("previous attempt did not complete");
            return;
        }
        starting = true;
        // Capability probe creates a throwaway Vulkan instance; keep it
        // off the UI thread.
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean capable;
                String report;
                try {
                    capable = ZeroFgPresenter.isCapable();
                    report = capable ? "" : ZeroFgPresenter.capabilityReport();
                } catch (Throwable t) {
                    capable = false;
                    report = String.valueOf(t);
                }
                final boolean ok = capable;
                final String why = report;
                uiHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        starting = false;
                        if (!desired || sessionFailed) return;
                        if (!ok) {
                            Debug.Printf("ZEROFG presenter: not capable\n%s", why);
                            autoUncheck("not supported on this device");
                            return;
                        }
                        startView(holder, glView);
                    }
                });
            }
        }, "zerofg-capability").start();
    }

    /* BUILD 9.89: Adaptive effective scale follows into the
     * Vulkan view fixed size (sink already follows GL frame size). */
    public void setRenderScalePercent(int percent) {
        if (percent == renderScalePercent) return;
        renderScalePercent = percent;
        if (vulkanView != null) {
            android.view.ViewParent parent = vulkanView.getParent();
            if (parent instanceof FrameLayout) {
                applyFixedSize(vulkanView, (FrameLayout) parent);
            }
        }
    }

    private void startView(final FrameLayout holder,
            final WorldSurfaceView glView) {
        if (vulkanView != null || holder == null) return;
        prefs().edit().putBoolean(MARKER_KEY, true).commit();
        final SurfaceView view = new SurfaceView(activity);
        view.setZOrderMediaOverlay(true);
        applyFixedSize(view, holder);
        view.getHolder().addCallback(new SurfaceHolder.Callback() {
            // BUILD 9.87: callbacks are bound to THIS view instance.
            // Multiplier/generation changes recreate the presenter and
            // view; the old view's surfaceDestroyed/Changed can fire
            // after the new presenter exists, and the old code then
            // detached/resized the NEW presenter (presenter field),
            // stalling x3/x4 before its first present. Stale-view
            // callbacks are now ignored by identity.
            @Override
            public void surfaceCreated(SurfaceHolder h) {
                if (view != vulkanView) return;
                onVulkanSurfaceCreated(h.getSurface(), holder, glView);
            }

            @Override
            public void surfaceChanged(SurfaceHolder h, int format,
                    int width, int height) {
                if (view != vulkanView) return;
                ZeroFgPresenter p = presenter;
                if (p != null) p.resizeSurface(width, height);
            }

            @Override
            public void surfaceDestroyed(SurfaceHolder h) {
                if (view != vulkanView) return;
                ZeroFgPresenter p = presenter;
                if (p != null) p.setSurface(null);
            }
        });
        // BUILD 9.89: vote for high refresh while presenting so
        // uncapped x2 can present above 60 where the panel allows.
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                view.getHolder().getSurface().setFrameRate(240.0f,
                        android.view.Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE);
            }
        } catch (Throwable ignored) {
        }
        vulkanView = view;
        holder.addView(view, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        Debug.Printf("ZEROFG presenter: Vulkan view added, waiting for surface");
    }

    private void applyFixedSize(SurfaceView view, FrameLayout holder) {
        int w = holder.getWidth();
        int h = holder.getHeight();
        if (w > 0 && h > 0) {
            view.getHolder().setFixedSize(
                    RenderSettings.scaledSurfaceSize(w, renderScalePercent),
                    RenderSettings.scaledSurfaceSize(h, renderScalePercent));
        }
    }

    private void onVulkanSurfaceCreated(Surface surface,
            FrameLayout holder, final WorldSurfaceView glView) {
        if (!desired || sessionFailed || presenter != null) return;
        int w = holder.getWidth();
        int h = holder.getHeight();
        int renderW = RenderSettings.scaledSurfaceSize(
                Math.max(1, w), renderScalePercent);
        int renderH = RenderSettings.scaledSurfaceSize(
                Math.max(1, h), renderScalePercent);
        ZeroFgPresenter p = ZeroFgPresenter.create(surface, renderW, renderH,
                desiredGeneration ? 6 : 3,
                desiredGeneration ? desiredMultiplier : 0);
        if (p == null) {
            /* BUILD 9.96: active* used to be set before
             * this check, so after a create failure the
             * session-failure trap could never clear by
             * re-enabling the same config (desired ==
             * active, so sessionFailed was never reset). */
            Debug.Printf("ZEROFG presenter: create failed: %s",
                    ZeroFgPresenter.lastCreateError());
            failOpen(holder, glView, true,
                    "Vulkan presenter unavailable on this device");
            return;
        }
        activeGeneration = desiredGeneration;
        activeMultiplier = desiredMultiplier;
        presenter = p;
        final ZeroFgPresenter owner = p;
        sink = new ZeroFgFrameSink(p, new ZeroFgFrameSink.Listener() {
            @Override
            public void onFailure(final String reason,
                    final boolean hardFailure) {
                uiHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        // BUILD 9.87: a stale sink (pre-recreate) must
                        // not fail-open the presenter that replaced it.
                        if (presenter != owner) return;
                        failOpen(null, glView, hardFailure,
                                "Vulkan presenter stopped: " + reason);
                    }
                });
            }

            @Override
            public void onFirstPresented() {
                // BUILD 9.84: fired from the GL thread by stats
                // polling (never the native presenter thread); post
                // prefs/view-adjacent work to the UI thread anyway.
                uiHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        // BUILD 9.96: stale sink must not clear
                        // the marker for its replacement.
                        if (presenter != owner) return;
                        // BUILD 9.87: seed real frame must not clear
                        // the crash marker before generation init;
                        // onFirstGenerated clears it when generation
                        // is desired.
                        if (!desiredGeneration) {
                            prefs().edit().putBoolean(MARKER_KEY, false).apply();
                        }
                        Debug.Printf(
                                "ZEROFG presenter: active (phase 1, 1:1)");
                    }
                });
            }
            @Override
            public void onFirstGenerated() {
                uiHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (presenter != owner) return;
                        prefs().edit().putBoolean(MARKER_KEY, false).apply();
                        Debug.Printf("ZEROFG generation: first generated frame presented");
                    }
                });
            }
        });
        glView.setZeroFgFrameSink(sink);
        thermalStatus = 0;
        payoffGuard.reset(System.currentTimeMillis());
        uiHandler.removeCallbacks(thermalPoll);
        uiHandler.post(thermalPoll);
    }

    /** Holder resized (rotation/split/chat): keep fixed size in step. */
    public void onHolderResized(FrameLayout holder) {
        if (vulkanView != null && holder != null) {
            applyFixedSize(vulkanView, holder);
        }
    }

    /** Full teardown; call before the GL view pauses. */
    public void stop(FrameLayout holder, WorldSurfaceView glView) {
        desired = false;
        teardown(holder, glView);
    }

    private void failOpen(FrameLayout holder, WorldSurfaceView glView,
            boolean hardFailure, String toast) {
        sessionFailed = true;
        teardown(holder, glView);
        if (hardFailure) {
            autoUncheck(toast);
        } else if (toast != null) {
            Toast.makeText(activity, toast, Toast.LENGTH_LONG).show();
        }
    }

    private void autoUncheck(String why) {
        prefs().edit()
                .putBoolean(PREF_KEY, false)
                .putBoolean(GENERATION_PREF_KEY, false)
                .putBoolean(MARKER_KEY, false)
                .commit();
        Toast.makeText(activity,
                "Frame generation presenter off: " + why,
                Toast.LENGTH_LONG).show();
    }

    private void teardown(FrameLayout holder, WorldSurfaceView glView) {
        uiHandler.removeCallbacks(thermalPoll);
        payoffGuard.reset(System.currentTimeMillis());
        thermalStatus = 0;
        sink = null;
        if (vulkanView != null) {
            vulkanView.setVisibility(View.GONE);
            if (vulkanView.getParent() instanceof FrameLayout) {
                ((FrameLayout) vulkanView.getParent()).removeView(vulkanView);
            }
            vulkanView = null;
        }
        /* BUILD 9.83/9.84: close the native presenter only after
         * the GL thread acknowledges sink detach, so no GL-thread
         * enqueue/acquire races native teardown. close() then stops
         * and joins the native presenter thread before freeing
         * Vulkan state. If the GL thread is paused the close lands
         * on resume, before the next frame. */
        final ZeroFgPresenter closing = presenter;
        presenter = null;
        if (glView != null) {
            glView.setZeroFgFrameSink(null, new Runnable() {
                @Override
                public void run() {
                    closePresenter(closing);
                }
            });
        } else {
            closePresenter(closing);
        }
        prefs().edit().putBoolean(MARKER_KEY, false).apply();
    }

    private static void closePresenter(final ZeroFgPresenter p) {
        if (p == null) return;
        // BUILD 9.87: native close joins the presenter thread and
        // device-waits-idle; never on the GL thread (a wedged queue
        // would freeze rendering). Sink detach ack already ran.
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    p.close();
                } catch (Throwable ignored) {
                }
            }
        }, "zerofg-close").start();
    }

    public boolean isActive() {
        return presenter != null;
    }

    /* BUILD 9.85: presented FPS + generated count for FPS counter. */
    public float presentedFps() {
        ZeroFgFrameSink s = sink;
        return s != null ? s.presentedFps() : 0.0f;
    }

    /** BUILD 9.87: real presented/s, same window as presentedFps. */
    public float realPresentedFps() {
        ZeroFgFrameSink s = sink;
        return s != null ? s.realPresentedFps() : 0.0f;
    }

    public boolean isGenerationActive() {
        ZeroFgFrameSink s = sink;
        return presenter != null && activeGeneration && s != null
                && s.generationRecentlyActive();
    }
}
