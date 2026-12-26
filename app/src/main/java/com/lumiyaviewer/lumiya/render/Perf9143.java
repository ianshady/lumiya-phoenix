package com.lumiyaviewer.lumiya.render;

/* BUILD 9.143: impostor animation cadence +
 * tidy impostor rules (Nessa on 9.142: "animations
 * at close range are still being throttled the
 * same as far avatars"; resolution options exactly
 * 32/64/128/256/512; impostor settings in their
 * own menu area; tidier rules; optional third
 * rule).
 *
 * Carrier of the close-range throttle, two legs:
 * (1) snapshot refresh period was Firestorm's
 * rank-band 32/48/64 FRAMES at every distance
 * (AvatarDistancePolicy.impostorRefreshPeriod-
 * Frames), so a close impostor's visible pose
 * updated about once a second at 30 FPS;
 * (2) skeleton compose for the impostor tier was
 * 100 ms inside 20 m / 166 / 250 ms beyond
 * (updateIntervalMs tier>=simplified), so even a
 * refreshed snapshot could only show a 10 Hz pose
 * close up. Both legs are now graded by distance
 * against the user's own rule distances: inside
 * half the close distance refresh every 2 frames
 * and compose every 16 ms (near-continuous), at
 * the close distance every 4 frames / 33 ms,
 * grading logarithmically to the far distance,
 * and beyond it the old far cadence exactly
 * (32/48/64-frame rank bands, 250 ms compose).
 * FPS protection: a per-frame capture budget
 * (MAX_CAPTURES_PER_FRAME) spreads a close crowd's
 * recaptures over following frames instead of
 * paying many full-avatar FBO draws in one frame;
 * a deferred impostor keeps showing its existing
 * clothed billboard, and a first capture (no
 * snapshot yet) is never deferred, so the
 * fallback-to-full-draw / never-naked contract is
 * untouched. Picked/self avatars are never
 * impostors and are unchanged.
 *
 * Rules (renumbered to page order in 9.144):
 * Rule 1 close (distance + resolution),
 * optional Rule 2 middle (distance + resolution,
 * off by default -- existing two-rule users see
 * no change), Rule 3 far (distance + resolution),
 * or one fixed resolution with distance
 * rules off. Resolutions are exactly the steps
 * 32/64/128/256/512 px; stored values from
 * 9.142's 32 px increments snap to the nearest
 * step (log-nearest, the doubling scale).
 * Distances are kept in order by construction:
 * far is never inside close, middle is clamped
 * between them, so an out-of-order entry cannot
 * invert the bands. Between rule anchors the
 * width cap interpolates in log2 and snaps to a
 * step; the effective snapshot width is that cap
 * bounded by twice the on-screen width, snapped
 * down to a step (never above the cap). */
public final class Perf9143 {
    private Perf9143() {
    }

    public static final int[] RESOLUTION_STEPS9143 =
            {32, 64, 128, 256, 512};
    public static final int BAND_CLOSE9143 = 0;
    public static final int BAND_STEP9143 = 1;
    public static final int BAND_FAR9143 = 2;
    public static final int BAND_FIXED9143 = 3;
    public static final int BAND_MID9143 = 4;
    public static final int DEFAULT_MID_DIST9143 = 40;
    public static final int DEFAULT_MID_RES9143 = 128;
    /* Capture budget per rendered frame. Two full-
     * avatar FBO captures a frame is the FPS guard
     * that lets close impostors refresh every
     * 2-4 frames without a close crowd recapturing
     * in lockstep; excess defers a frame or two,
     * still far faster than the old 32-frame floor. */
    public static final int MAX_CAPTURES_PER_FRAME9143 = 2;

    public static volatile long captures9143;
    public static volatile long close9143;
    public static volatile long mid9143;
    public static volatile long step9143;
    public static volatile long far9143;
    public static volatile long fixed9143;
    public static volatile long deferred9143;
    public static volatile int lastWidth9143;
    public static volatile int lastHeight9143;
    public static volatile int lastDist9143;
    public static volatile int lastBand9143 = -1;
    public static volatile int lastPeriod9143;

    private static long budgetFrame9143 = Long.MIN_VALUE;
    private static int budgetUsed9143;

    /* Nearest resolution step on the doubling
     * scale (geometric-mean thresholds), so a
     * stored 9.142 value like 96/160/192 migrates
     * to 128/128/256. Exact steps are identity,
     * which keeps the 9.142 defaults (256/64/128)
     * and the new middle default (128) unchanged. */
    public static int snapResolution9143(int px) {
        int best = RESOLUTION_STEPS9143[0];
        double bestErr = Double.MAX_VALUE;
        double v = Math.max(1, px);
        for (int step : RESOLUTION_STEPS9143) {
            double err = Math.abs(Math.log(v / step));
            if (err < bestErr) {
                bestErr = err;
                best = step;
            }
        }
        return best;
    }

    /* Largest step at or below px (effective width
     * never exceeds the rule cap or the on-screen
     * bound); floor is the smallest step. */
    public static int snapResolutionDown9143(int px) {
        int best = RESOLUTION_STEPS9143[0];
        for (int step : RESOLUTION_STEPS9143) {
            if (step <= px) best = step;
        }
        return best;
    }

    public static int clampDistance9143(int m) {
        return Perf9142.clampImpostorDistance9142(m);
    }

    /* Ordered effective distances: far never
     * inside close (an inverted entry is a single
     * step at the close distance, the 9.142
     * outcome), middle clamped between them. */
    public static int effectiveFarDist9143(
            int closeDistM, int farDistM) {
        return Math.max(clampDistance9143(closeDistM),
                clampDistance9143(farDistM));
    }

    public static int effectiveMidDist9143(
            int closeDistM, int midDistM, int farDistM) {
        int close = clampDistance9143(closeDistM);
        int far = effectiveFarDist9143(closeDistM, farDistM);
        return Math.max(close,
                Math.min(far, clampDistance9143(midDistM)));
    }

    public static int band9143(boolean stepsEnabled,
            boolean midEnabled, float distM,
            int closeDistM, int midDistM, int farDistM) {
        if (!stepsEnabled) return BAND_FIXED9143;
        int close = clampDistance9143(closeDistM);
        int far = effectiveFarDist9143(closeDistM, farDistM);
        float d = Float.isNaN(distM) ? far : distM;
        if (d <= close) return BAND_CLOSE9143;
        if (d >= far) return BAND_FAR9143;
        if (midEnabled && d <= effectiveMidDist9143(
                closeDistM, midDistM, farDistM)) {
            return BAND_MID9143;
        }
        return BAND_STEP9143;
    }

    /* Log2 interpolation between two rule anchors,
     * snapped to a resolution step. A zero-length
     * segment is a step at its distance. */
    private static int interpolateStep9143(float distM,
            int fromDist, int fromRes,
            int toDist, int toRes) {
        if (toDist <= fromDist) return snapResolution9143(toRes);
        double t = (distM - fromDist)
                / (double) (toDist - fromDist);
        t = Math.max(0.0, Math.min(1.0, t));
        double logW = Math.log(snapResolution9143(fromRes))
                / Math.log(2.0)
                + t * (Math.log(snapResolution9143(toRes))
                        / Math.log(2.0)
                        - Math.log(snapResolution9143(fromRes))
                                / Math.log(2.0));
        return snapResolution9143(
                (int) Math.round(Math.pow(2.0, logW)));
    }

    /* Rule width cap (a resolution step) before
     * the on-screen bound. */
    public static int ruleWidth9143(boolean stepsEnabled,
            boolean midEnabled, float distM,
            int closeDistM, int closeResPx,
            int midDistM, int midResPx,
            int farDistM, int farResPx,
            int fixedResPx) {
        if (!stepsEnabled) {
            return snapResolution9143(fixedResPx);
        }
        int close = clampDistance9143(closeDistM);
        int far = effectiveFarDist9143(closeDistM, farDistM);
        float d = Float.isNaN(distM) ? far : distM;
        if (d <= close) return snapResolution9143(closeResPx);
        if (d >= far) return snapResolution9143(farResPx);
        if (midEnabled) {
            int mid = effectiveMidDist9143(
                    closeDistM, midDistM, farDistM);
            if (d <= mid) {
                return interpolateStep9143(d, close,
                        closeResPx, mid, midResPx);
            }
            return interpolateStep9143(d, mid,
                    midResPx, far, farResPx);
        }
        return interpolateStep9143(d, close,
                closeResPx, far, farResPx);
    }

    /* Effective snapshot width: rule cap bounded
     * by twice the on-screen width (min 64 bound,
     * as 9.142), snapped down to a step so the
     * snapshot size itself is one of
     * 32/64/128/256/512. */
    public static int targetWidth9143(boolean stepsEnabled,
            boolean midEnabled, float distM,
            int closeDistM, int closeResPx,
            int midDistM, int midResPx,
            int farDistM, int farResPx,
            int fixedResPx, float rectWpx) {
        int rule = ruleWidth9143(stepsEnabled, midEnabled,
                distM, closeDistM, closeResPx,
                midDistM, midResPx, farDistM, farResPx,
                fixedResPx);
        float screen = Float.isNaN(rectWpx) ? 32.0f : rectWpx;
        int bound = Math.max(64,
                (int) Math.ceil(screen * 2.0f));
        return snapResolutionDown9143(Math.min(rule, bound));
    }

    /* Settings signature over snapped/ordered
     * values: any rule change (including adding
     * or removing the middle rule) flips it and
     * forces live recapture; a stored value that
     * snaps to the same step does not. */
    public static int settingsSignature9143(
            boolean stepsEnabled, boolean midEnabled,
            int closeDistM, int closeResPx,
            int midDistM, int midResPx,
            int farDistM, int farResPx,
            int fixedResPx) {
        int sig = stepsEnabled ? 1 : 0;
        sig = sig * 31 + (midEnabled ? 1 : 0);
        sig = sig * 31 + clampDistance9143(closeDistM);
        sig = sig * 31 + snapResolution9143(closeResPx);
        sig = sig * 31 + effectiveMidDist9143(
                closeDistM, midDistM, farDistM);
        sig = sig * 31 + snapResolution9143(midResPx);
        sig = sig * 31 + effectiveFarDist9143(
                closeDistM, farDistM);
        sig = sig * 31 + snapResolution9143(farResPx);
        sig = sig * 31 + snapResolution9143(fixedResPx);
        return sig;
    }

    /* Snapshot refresh period in frames, graded
     * by distance against the rule anchors.
     * Inside half the close distance: 2 frames
     * (near-continuous). At the close distance:
     * 4. Between close and far: logarithmic grade
     * 4 -> 32. At/beyond far: the old Firestorm
     * rank bands 32/48/64 exactly, so far crowds
     * cost what they cost in 9.142. The middle
     * rule needs no anchor of its own: the curve
     * already passes through its distance. Fixed-
     * resolution mode grades refresh by the same
     * close/far anchors (resolution fixed,
     * animation still distance-graded). */
    public static int refreshPeriodFrames9143(
            float distM, int closeDistM, int farDistM,
            int rank, int cap) {
        int close = clampDistance9143(closeDistM);
        int far = effectiveFarDist9143(closeDistM, farDistM);
        float d = Float.isNaN(distM) ? far : distM;
        if (d >= far) {
            return com.lumiyaviewer.lumiya.render.avatar
                    .AvatarDistancePolicy
                    .impostorRefreshPeriodFrames(rank, cap);
        }
        if (d <= Math.max(2.0f, close * 0.5f)) return 2;
        if (d <= close) return 4;
        if (far <= close) return 32;
        double t = (Math.log(Math.max(1.0f, d))
                - Math.log(close))
                / (Math.log(far) - Math.log(close));
        t = Math.max(0.0, Math.min(1.0, t));
        double period = 4.0 * Math.pow(8.0, t);
        return Math.max(4, Math.min(32,
                (int) Math.round(period)));
    }

    /* Refresh due check: phase-staggered like
     * 9.122, but the escape is period+2 frames
     * (not 2x period) so a budget-deferred close
     * impostor retries within a couple of frames
     * instead of waiting out its phase. */
    public static boolean refreshDue9143(long frame,
            long lastCaptureFrame, int period, int phase) {
        if (lastCaptureFrame < 0L) return true;
        int p = Math.max(1, period);
        long elapsed = frame - lastCaptureFrame;
        if (elapsed < 0L) return true;
        if (elapsed < p) return false;
        int ph = Math.floorMod(phase, p);
        return Math.floorMod(frame + ph, p) == 0L
                || elapsed >= p + 2L;
    }

    /* Skeleton compose interval for the impostor
     * tier, graded with the refresh period: 16 ms
     * inside half the close distance, 33 ms at
     * close, logarithmic to 166 ms approaching
     * far, 250 ms at/beyond far (the old far
     * value). Simplified/names-only tiers keep
     * their 9.108 intervals; this is impostor
     * only, and only while the throttle setting
     * is on (off keeps the legacy 16/66 exactly,
     * handled by the caller). */
    public static long animIntervalMs9143(float distM,
            int closeDistM, int farDistM) {
        int close = clampDistance9143(closeDistM);
        int far = effectiveFarDist9143(closeDistM, farDistM);
        float d = Float.isNaN(distM) ? far : distM;
        if (d >= far) return 250L;
        if (d <= Math.max(2.0f, close * 0.5f)) return 16L;
        if (d <= close) return 33L;
        if (far <= close) return 250L;
        double t = (Math.log(Math.max(1.0f, d))
                - Math.log(close))
                / (Math.log(far) - Math.log(close));
        t = Math.max(0.0, Math.min(1.0, t));
        double ms = 33.0 * Math.pow(166.0 / 33.0, t);
        return Math.max(33L, Math.min(166L,
                Math.round(ms)));
    }

    /* Per-frame capture budget. Returns false
     * (and counts a deferral) when this frame's
     * budget is spent; the caller keeps drawing
     * the existing clothed billboard and retries
     * next frame. First captures bypass via
     * noteForcedCapture9143 so nobody falls back
     * to a full draw for budget reasons. Render
     * thread only, like the capture itself. */
    public static boolean tryAcquireCapture9143(long frame) {
        if (frame != budgetFrame9143) {
            budgetFrame9143 = frame;
            budgetUsed9143 = 0;
        }
        if (budgetUsed9143 >= MAX_CAPTURES_PER_FRAME9143) {
            deferred9143++;
            return false;
        }
        budgetUsed9143++;
        return true;
    }

    public static void noteForcedCapture9143(long frame) {
        if (frame != budgetFrame9143) {
            budgetFrame9143 = frame;
            budgetUsed9143 = 0;
        }
        budgetUsed9143++;
    }

    public static void noteCapture9143(int band,
            int texW, int texH, float distM, int period) {
        captures9143++;
        if (band == BAND_CLOSE9143) close9143++;
        else if (band == BAND_MID9143) mid9143++;
        else if (band == BAND_STEP9143) step9143++;
        else if (band == BAND_FAR9143) far9143++;
        else fixed9143++;
        lastWidth9143 = texW;
        lastHeight9143 = texH;
        lastDist9143 = Math.round(distM);
        lastBand9143 = band;
        lastPeriod9143 = period;
    }

    public static void resetForTest() {
        captures9143 = 0L;
        close9143 = 0L;
        mid9143 = 0L;
        step9143 = 0L;
        far9143 = 0L;
        fixed9143 = 0L;
        deferred9143 = 0L;
        lastWidth9143 = 0;
        lastHeight9143 = 0;
        lastDist9143 = 0;
        lastBand9143 = -1;
        lastPeriod9143 = 0;
        budgetFrame9143 = Long.MIN_VALUE;
        budgetUsed9143 = 0;
    }

    public static long totalEvents() {
        return captures9143;
    }

    public static String summary9143() {
        String band = lastBand9143 == BAND_CLOSE9143
                ? "close"
                : lastBand9143 == BAND_MID9143 ? "mid"
                : lastBand9143 == BAND_STEP9143 ? "step"
                : lastBand9143 == BAND_FAR9143 ? "far"
                : lastBand9143 == BAND_FIXED9143 ? "fixed"
                : "none";
        return "impostorRules9143 captures=" + captures9143
                + " close=" + close9143
                + " mid=" + mid9143
                + " step=" + step9143
                + " far=" + far9143
                + " fixed=" + fixed9143
                + " deferred=" + deferred9143
                + " last=" + lastWidth9143 + "x"
                + lastHeight9143
                + " band=" + band
                + " dist=" + lastDist9143 + "m"
                + " period=" + lastPeriod9143 + "f";
    }
}
