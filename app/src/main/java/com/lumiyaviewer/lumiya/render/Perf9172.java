package com.lumiyaviewer.lumiya.render;

/* BUILD 9.172: change-gated impostor capture.
 *
 * Evidence: avatar/impostor capture is the
 * biggest remaining FPS term in a close crowd
 * (~9-11 ms, ~2.19 ms per capture, refresh
 * period 2-4 frames close on the 9.143
 * distance-graded cadence). Every due capture
 * redraws the FULL avatar (body + worn
 * linksets) into the snapshot FBO even when
 * nothing the snapshot shows has changed.
 *
 * Mechanism: at the existing due point (period,
 * Firestorm angle/distance trigger, quality-
 * settings trigger, texture-stale flag -- all
 * unchanged), a due recapture is skipped ONLY
 * when every tracked input to the snapshot is
 * provably unchanged since it was captured:
 * pose version (bumped on every skeleton
 * compose in RunAnimations, so an animating
 * avatar is never skipped), skeleton identity,
 * camera direction/distance to the avatar
 * (tight epsilon, far inside the existing
 * 0.985-dot / 10% triggers), billboard extent,
 * and appearance (texture-stale flag, quality
 * signature, rigged-mesh version, worn-list
 * identity, hidden-parts identity, windlight
 * preset / light count / shadow / underwater
 * lighting key). The existing clothed
 * billboard keeps drawing; the capture budget
 * is not consumed by a skip.
 *
 * Cadence smoothness is untouched: the 2-4
 * frame close period (32/48/64 far) remains
 * the maximum staleness for any tracked
 * change -- a changed pose/camera/extent/
 * appearance captures at the same due point
 * as 9.171, never later. A first capture (no
 * snapshot) is never deferred or skipped.
 * Safety bound: even a provably unchanged
 * snapshot is forcibly recaptured once its
 * age reaches maxAge9172 (64 frames, or
 * twice the period when longer), so untracked changes
 * (a worn linkset animating on its own
 * control avatar, a texture finishing
 * streaming, a moving dynamic light) can
 * never freeze a snapshot indefinitely.
 *
 * Pure 9.144 impostor rendering is preserved:
 * no new guard/token/budget machinery (the
 * 9.143 per-frame capture budget is the
 * existing one, untouched), no per-pixel
 * depth, resolutions exactly 32/64/128/256/
 * 512, rules 1 Close / 2 Middle (optional) /
 * 3 Far, clothed fallback on any failure.
 *
 * Behind Change-gated impostor capture
 * (gl_impostor_change_gate, default ON,
 * Graphics and performance -> Performance
 * optimisations, live; OFF is the exact
 * 9.171 capture behaviour). Counters by
 * reason are surfaced in the dev Feature
 * checks as check=impostorGate9172. */
public final class Perf9172 {
    private Perf9172() {
    }

    public static final int REASON_SKIP9172 = 0;
    public static final int REASON_FIRST9172 = 1;
    public static final int REASON_TOGGLE_OFF9172 = 2;
    public static final int REASON_POSE9172 = 3;
    public static final int REASON_CAMERA9172 = 4;
    public static final int REASON_EXTENT9172 = 5;
    public static final int REASON_APPEARANCE9172 = 6;
    public static final int REASON_MAX_AGE9172 = 7;

    /* Hard safety bound on snapshot age in
     * frames for a provably unchanged impostor.
     * 64 frames is ~2 s at 30 FPS: long enough
     * that a static close impostor (period 2-4)
     * skips ~94-97% of its due captures, short
     * enough that an untracked change shows
     * within a couple of seconds. The bound is
     * at least twice the period, so even the
     * farthest band (period 64) skips alternate
     * due captures instead of none. */
    public static final int MAX_AGE_FRAMES9172 = 64;

    /* Camera epsilon: direction dot at capture
     * vs now. 0.999 is ~2.6 degrees, far inside
     * the existing 0.985 (~10 degree) Firestorm
     * trigger; distance within 2% (existing
     * trigger 10%). Cumulative drift is compared
     * against the capture, so slow camera motion
     * still crosses the epsilon and recaptures. */
    public static final float CAMERA_DOT9172 = 0.999f;
    public static final float CAMERA_DIST_FRAC9172 =
            0.02f;
    /* Billboard extent epsilon (relative). */
    public static final float EXTENT_FRAC9172 = 0.02f;

    public static boolean enabled9172() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .impostorChangeGateEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    public static int maxAge9172(int periodFrames) {
        return Math.max(MAX_AGE_FRAMES9172,
                2 * Math.max(1, periodFrames));
    }

    /* Pure seam: decide a due recapture. SKIP
     * only when the toggle is on, a snapshot
     * exists, no tracked input changed, and the
     * snapshot is younger than the safety bound.
     * Every other outcome captures, with the
     * reason counted. First capture (no
     * snapshot) and toggle OFF always capture:
     * OFF is exact 9.171. */
    public static int decide9172(boolean enabled,
            boolean hasSnapshot, boolean poseChanged,
            boolean cameraChanged,
            boolean extentChanged,
            boolean appearanceChanged,
            long ageFrames, int periodFrames) {
        if (!hasSnapshot) return REASON_FIRST9172;
        if (!enabled) return REASON_TOGGLE_OFF9172;
        if (poseChanged) return REASON_POSE9172;
        if (cameraChanged) return REASON_CAMERA9172;
        if (extentChanged) return REASON_EXTENT9172;
        if (appearanceChanged) {
            return REASON_APPEARANCE9172;
        }
        if (ageFrames < 0L
                || ageFrames >= maxAge9172(periodFrames)) {
            return REASON_MAX_AGE9172;
        }
        return REASON_SKIP9172;
    }

    /* Camera viewpoint changed beyond epsilon?
     * NaN / non-positive capture distance fails
     * open (changed), never skips on bad data. */
    public static boolean cameraChanged9172(float dot,
            float dist, float captureDist) {
        if (!(captureDist > 0.0f) || Float.isNaN(dot)
                || Float.isNaN(dist)) {
            return true;
        }
        if (dot < CAMERA_DOT9172) return true;
        return Math.abs(dist - captureDist)
                > CAMERA_DIST_FRAC9172 * captureDist;
    }

    /* Billboard extent changed beyond epsilon? */
    public static boolean extentChanged9172(float w,
            float h, float captureW, float captureH) {
        if (!(captureW > 0.0f) || !(captureH > 0.0f)
                || Float.isNaN(w) || Float.isNaN(h)) {
            return true;
        }
        return Math.abs(w - captureW)
                > EXTENT_FRAC9172 * captureW
                || Math.abs(h - captureH)
                        > EXTENT_FRAC9172 * captureH;
    }

    /* ---- counters (render-thread written,
     * scan-thread read). Skipped counts due
     * captures the gate proved unnecessary;
     * captured counts actual FBO captures the
     * gate evaluated, by reason. A budget-
     * deferred capture is counted when it
     * actually captures, not when deferred. ---- */
    private static long frameSkipped9172;
    private static long frameCaptured9172;
    public static volatile long lastSkipped9172;
    public static volatile long lastCaptured9172;
    public static volatile long totalSkipped9172;
    public static volatile long totalCaptured9172;
    public static volatile long capturedFirst9172;
    public static volatile long capturedToggleOff9172;
    public static volatile long capturedPose9172;
    public static volatile long capturedCamera9172;
    public static volatile long capturedExtent9172;
    public static volatile long capturedAppearance9172;
    public static volatile long capturedMaxAge9172;

    public static void beginFrame9172() {
        lastSkipped9172 = frameSkipped9172;
        lastCaptured9172 = frameCaptured9172;
        frameSkipped9172 = 0;
        frameCaptured9172 = 0;
    }

    public static void noteSkipped9172() {
        frameSkipped9172++;
        totalSkipped9172++;
    }

    public static void noteCaptured9172(int reason) {
        frameCaptured9172++;
        totalCaptured9172++;
        switch (reason) {
            case REASON_FIRST9172:
                capturedFirst9172++;
                break;
            case REASON_TOGGLE_OFF9172:
                capturedToggleOff9172++;
                break;
            case REASON_POSE9172:
                capturedPose9172++;
                break;
            case REASON_CAMERA9172:
                capturedCamera9172++;
                break;
            case REASON_EXTENT9172:
                capturedExtent9172++;
                break;
            case REASON_APPEARANCE9172:
                capturedAppearance9172++;
                break;
            case REASON_MAX_AGE9172:
                capturedMaxAge9172++;
                break;
            default:
                break;
        }
    }

    public static void resetForTest9172() {
        frameSkipped9172 = 0;
        frameCaptured9172 = 0;
        lastSkipped9172 = 0;
        lastCaptured9172 = 0;
        totalSkipped9172 = 0;
        totalCaptured9172 = 0;
        capturedFirst9172 = 0;
        capturedToggleOff9172 = 0;
        capturedPose9172 = 0;
        capturedCamera9172 = 0;
        capturedExtent9172 = 0;
        capturedAppearance9172 = 0;
        capturedMaxAge9172 = 0;
    }

    public static String summary9172() {
        return "enabled=" + (enabled9172() ? 1 : 0)
                + " lastSkipped=" + lastSkipped9172
                + " lastCaptured=" + lastCaptured9172
                + " totalSkipped=" + totalSkipped9172
                + " totalCaptured=" + totalCaptured9172
                + " first=" + capturedFirst9172
                + " toggleOff=" + capturedToggleOff9172
                + " pose=" + capturedPose9172
                + " camera=" + capturedCamera9172
                + " extent=" + capturedExtent9172
                + " appearance=" + capturedAppearance9172
                + " maxAge=" + capturedMaxAge9172;
    }
}
