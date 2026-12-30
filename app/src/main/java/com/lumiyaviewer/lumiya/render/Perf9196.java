package com.lumiyaviewer.lumiya.render;

/* BUILD 9.196: crowd stability governor (scan 64,
 * 9.195-dev ElvenMyst: 23 avatars, 5 full + 18
 * impostors, FPS ~2 current / 9-10 recent, avatar
 * 53 ms + impostor capture 21.7 ms, heap
 * 447-487/512 MB, GC ~68 ms/frame, allocation
 * 153 MB/s, prim queue 900+, draw list stale
 * 30 s, outfit compile churn 116 rebuilds /
 * 58 fails / 58 too-big / queue-full 1713).
 *
 * ONE bounded, reversible change, no new toggle.
 * The governor is automatic safety only: it
 * engages solely under measured, sustained
 * overload and disengages cleanly when the scene
 * recovers, restoring exact prior behaviour.
 * While not engaged every gate below allows, so
 * normal scenes run the prior path unchanged
 * (close impostor smoothness, compile cadence,
 * sidecar encode, watchdog backoff all exact).
 *
 * Scan 65 adds: camera away from the avatars,
 * FPS still 2.4-4.6 with avatar pass 77-87 ms
 * and capture ~22 ms (queue ~0, heap lower).
 * So the governor keys on frame rate / heap /
 * queue only -- never on visible avatar count
 * or view -- and while engaged an avatar whose
 * widened screen rect is entirely off-camera
 * is culled (impostor capture + billboard, and
 * full-tier submission) instead of being drawn
 * into clipped pixels. First capture still
 * forces when it returns to view; nothing
 * on-screen is ever culled, and shadow/glow
 * passes are exempt.
 *
 * While engaged it only DEFERS optional work,
 * never removes anything visible:
 *  - outfit compilation is backpressured to one
 *    schedule per token interval globally, and a
 *    failed/too-big outfit is negative-cached
 *    against near-identical keys (the outfit has
 *    not actually changed) instead of retrying
 *    on every prim-identity churn; the exact
 *    draw keeps every avatar fully clothed;
 *  - impostor REcaptures share a per-second
 *    count + millisecond budget and reuse the
 *    last clothed snapshot longer; a first
 *    capture (no snapshot) and an appearance-
 *    stale recapture are never deferred, so an
 *    impostor is never naked or simplified;
 *  - texture sidecar encode scheduling is
 *    deferred (the texture already uploaded
 *    uncompressed; a later load re-encodes);
 *  - the draw-list watchdog interval is capped
 *    so the list cannot sit stale for the 30 s
 *    backoff while overloaded.
 * Prim construction tasks are never dropped:
 * dropping unknown queue work risks vanishing
 * geometry, which is a worse fault than a deep
 * queue; freeing the CPU above is what lets
 * that queue drain.
 *
 * Fail-open everywhere: unknown/zero/NaN inputs
 * are not overload, any doubt allows prior
 * behaviour. Thermal/Adaptive, impostor rules
 * (pure 9.144, resolutions 32/64/128/256/512),
 * alpha staging, multi-draw gate, compiled
 * bounds and all good-set defaults untouched.
 * Counters are plain longs; the summary is read
 * only by the dev tool. */
public final class Perf9196 {
    private Perf9196() {
    }

    public static volatile boolean dumpEnabled9196;

    /* Engage thresholds (any one, sustained). */
    public static final float ENGAGE_FPS_9196 = 15.0f;
    public static final int ENGAGE_HEAP_PCT_9196 = 90;
    public static final int ENGAGE_QUEUE_9196 = 600;
    public static final long ENGAGE_SUSTAIN_MS_9196 =
            1500L;
    /* Disengage thresholds (all, sustained):
     * deliberately far from the engage line so
     * the governor cannot flap. */
    public static final float RELEASE_FPS_9196 = 25.0f;
    public static final int RELEASE_HEAP_PCT_9196 = 75;
    public static final int RELEASE_QUEUE_9196 = 250;
    public static final long RELEASE_SUSTAIN_MS_9196 =
            3000L;
    public static final long MIN_DWELL_MS_9196 = 5000L;
    public static final long SAMPLE_MIN_MS_9196 = 250L;

    /* Backpressure budgets while engaged. */
    public static final long COMPILE_TOKEN_MS_9196 =
            4000L;
    public static final int NEG_CACHE_OVERLAP_PCT_9196 =
            85;
    public static final long NEG_CACHE_MAX_AGE_MS_9196 =
            120000L;
    public static final int CAPTURE_MAX_PER_SEC_9196 = 6;
    public static final long CAPTURE_MS_PER_SEC_9196 =
            25L;
    public static final long WATCHDOG_CAP_MS_9196 =
            3000L;

    /* ---- counters ---- */
    public static long engagements9196;
    public static long releases9196;
    public static long engagedMs9196;
    public static long compileDeferred9196;
    public static long compileTokenUsed9196;
    public static long negCacheBlocked9196;
    public static long pendingCoalesced9196;
    public static long captureDeferred9196;
    public static long captureDeferredVisible9196;
    public static long captureDeferredOffCam9196;
    public static long impostorCulledOffCam9196;
    public static long fullCulledOffCam9196;
    public static long captureGranted9196;
    public static long captureMs9196;
    public static long sidecarDeferred9196;
    public static long watchdogCapped9196;
    public static long samples9196;
    public static long lastFpsX10_9196;
    public static long lastHeapPct9196;
    public static long lastQueue9196;

    /* ---- governor state (render thread samples;
     * gates read from render/compile/sidecar
     * threads, hence volatile) ---- */
    private static volatile boolean engaged9196;
    private static volatile long engagedSinceMs9196;
    private static volatile long overloadSinceMs9196;
    private static volatile long recoveredSinceMs9196;
    private static volatile long lastSampleMs9196;
    private static volatile long lastCompileTokenMs9196;
    private static volatile long captureWindowMs9196;
    private static volatile int captureWindowCount9196;
    private static volatile long captureWindowSpentMs9196;

    public static boolean engaged9196() {
        return engaged9196;
    }

    /* Pure seam: is this sample overload? Unknown
     * fps (<=0/NaN) is not evidence; heap/queue
     * must be real measured values. */
    public static boolean overload9196(float fps,
            int heapPct, int queueDepth) {
        return (fps > 0.0f && fps < ENGAGE_FPS_9196)
                || heapPct >= ENGAGE_HEAP_PCT_9196
                || queueDepth >= ENGAGE_QUEUE_9196;
    }

    /* Pure seam: has the scene recovered enough
     * to release? All three must be comfortably
     * clear; unknown fps cannot prove recovery
     * on its own unless heap and queue are both
     * well clear (fps==0 happens before the first
     * 10-frame average exists). */
    public static boolean recovered9196(float fps,
            int heapPct, int queueDepth) {
        boolean fpsOk = fps > RELEASE_FPS_9196
                || (fps <= 0.0f && heapPct >= 0
                        && heapPct
                                < RELEASE_HEAP_PCT_9196
                        && queueDepth >= 0
                        && queueDepth
                                < RELEASE_QUEUE_9196);
        return fpsOk
                && heapPct >= 0
                && heapPct < RELEASE_HEAP_PCT_9196
                && queueDepth >= 0
                && queueDepth < RELEASE_QUEUE_9196;
    }

    /* Sample once per frame from onFinishFrame;
     * internally throttled, allocation-free.
     * heapPct/queueDepth < 0 means unmeasured. */
    public static void sample9196(long nowMs, float fps,
            int heapPct, int queueDepth) {
        if (nowMs - lastSampleMs9196
                < SAMPLE_MIN_MS_9196) {
            return;
        }
        lastSampleMs9196 = nowMs;
        samples9196++;
        lastFpsX10_9196 = fps > 0.0f
                ? (long) (fps * 10.0f) : 0L;
        lastHeapPct9196 = heapPct;
        lastQueue9196 = queueDepth;
        if (!engaged9196) {
            if (overload9196(fps, heapPct,
                    queueDepth)) {
                if (overloadSinceMs9196 <= 0L) {
                    overloadSinceMs9196 = nowMs;
                } else if (nowMs - overloadSinceMs9196
                        >= ENGAGE_SUSTAIN_MS_9196) {
                    engaged9196 = true;
                    engagedSinceMs9196 = nowMs;
                    recoveredSinceMs9196 = 0L;
                    engagements9196++;
                }
            } else {
                overloadSinceMs9196 = 0L;
            }
            return;
        }
        engagedMs9196 = nowMs - engagedSinceMs9196;
        if (nowMs - engagedSinceMs9196
                < MIN_DWELL_MS_9196) {
            recoveredSinceMs9196 = 0L;
            return;
        }
        if (recovered9196(fps, heapPct, queueDepth)) {
            if (recoveredSinceMs9196 <= 0L) {
                recoveredSinceMs9196 = nowMs;
            } else if (nowMs - recoveredSinceMs9196
                    >= RELEASE_SUSTAIN_MS_9196) {
                engaged9196 = false;
                overloadSinceMs9196 = 0L;
                recoveredSinceMs9196 = 0L;
                releases9196++;
            }
        } else {
            recoveredSinceMs9196 = 0L;
        }
    }

    /* Pure seam: key overlap percent, -1 when
     * unknowable (fail open). */
    public static int overlapPct9196(int sameCount,
            int totalCount) {
        if (totalCount <= 0 || sameCount < 0
                || sameCount > totalCount) {
            return -1;
        }
        return (int) (sameCount * 100L / totalCount);
    }

    /* Pure seam: a failed/too-big outfit blocks
     * recompilation of a near-identical key only
     * while engaged and only until the outfit
     * actually changes (overlap drops) or the
     * negative entry ages out. */
    public static boolean negCacheBlocks9196(
            boolean engaged, int overlapPct,
            long failedAgeMs) {
        return engaged
                && overlapPct
                        >= NEG_CACHE_OVERLAP_PCT_9196
                && failedAgeMs >= 0L
                && failedAgeMs
                        <= NEG_CACHE_MAX_AGE_MS_9196;
    }

    /* Compile backpressure: not engaged = always
     * allowed (prior path). Engaged = one token
     * per interval across all avatars, so compile
     * work serialises and drains instead of
     * churning; nobody is starved permanently
     * because the token refills on wall time. */
    public static boolean compileToken9196(long nowMs) {
        if (!engaged9196) {
            return true;
        }
        if (nowMs - lastCompileTokenMs9196
                >= COMPILE_TOKEN_MS_9196) {
            lastCompileTokenMs9196 = nowMs;
            compileTokenUsed9196++;
            return true;
        }
        compileDeferred9196++;
        return false;
    }

    /* Impostor recapture budget: not engaged,
     * no snapshot yet (first capture), or an
     * appearance-stale snapshot are never
     * deferred. Otherwise a rolling one-second
     * count + millisecond budget applies; a
     * deferral reuses the last clothed snapshot. */
    /* Pure seam: widened NDC rect entirely
     * off-camera (margin covers linksets wider
     * than the proxy box). NaN/doubt = visible. */
    public static boolean offCamera9196(float minX,
            float minY, float maxX, float maxY) {
        float m = 0.25f;
        return maxX < -1.0f - m || minX > 1.0f + m
                || maxY < -1.0f - m
                || minY > 1.0f + m;
    }

    public static boolean captureAllowed9196(
            long nowMs, boolean hasSnapshot,
            boolean appearanceStale, boolean visible) {
        if (!engaged9196 || !hasSnapshot
                || appearanceStale) {
            return true;
        }
        if (nowMs - captureWindowMs9196 >= 1000L) {
            captureWindowMs9196 = nowMs;
            captureWindowCount9196 = 0;
            captureWindowSpentMs9196 = 0L;
        }
        if (captureWindowCount9196
                        < CAPTURE_MAX_PER_SEC_9196
                && captureWindowSpentMs9196
                        < CAPTURE_MS_PER_SEC_9196) {
            captureWindowCount9196++;
            captureGranted9196++;
            return true;
        }
        captureDeferred9196++;
        if (visible) {
            captureDeferredVisible9196++;
        } else {
            captureDeferredOffCam9196++;
        }
        return false;
    }

    /* Record measured recapture cost so the
     * millisecond budget is real, not assumed. */
    public static void noteCaptureMs9196(long ms) {
        if (ms > 0L) {
            captureWindowSpentMs9196 += ms;
            captureMs9196 += ms;
        }
    }

    /* Sidecar encode: deferred only while
     * engaged; the texture is already usable. */
    public static boolean sidecarAllowed9196() {
        if (engaged9196) {
            sidecarDeferred9196++;
            return false;
        }
        return true;
    }

    /* Draw-list watchdog: cap the backoff while
     * engaged so the list cannot go 30 s stale;
     * exact prior interval otherwise. */
    public static long watchdogInterval9196(
            long intervalMs) {
        if (engaged9196
                && intervalMs > WATCHDOG_CAP_MS_9196) {
            watchdogCapped9196++;
            return WATCHDOG_CAP_MS_9196;
        }
        return intervalMs;
    }

    /* Test/reset seam: back to disengaged prior
     * behaviour with zeroed state. */
    public static void reset9196() {
        engaged9196 = false;
        engagedSinceMs9196 = 0L;
        overloadSinceMs9196 = 0L;
        recoveredSinceMs9196 = 0L;
        lastSampleMs9196 = 0L;
        lastCompileTokenMs9196 = 0L;
        captureWindowMs9196 = 0L;
        captureWindowCount9196 = 0;
        captureWindowSpentMs9196 = 0L;
    }

    public static String summary9196() {
        return "engaged=" + (engaged9196 ? 1 : 0)
                + " engagements=" + engagements9196
                + " releases=" + releases9196
                + " engagedMs=" + engagedMs9196
                + " fpsX10=" + lastFpsX10_9196
                + " heapPct=" + lastHeapPct9196
                + " queue=" + lastQueue9196
                + " compileDeferred="
                + compileDeferred9196
                + " compileTokens="
                + compileTokenUsed9196
                + " negCacheBlocked="
                + negCacheBlocked9196
                + " pendingCoalesced="
                + pendingCoalesced9196
                + " captureDeferred="
                + captureDeferred9196
                + " captureDefVisible="
                + captureDeferredVisible9196
                + " captureDefOffCam="
                + captureDeferredOffCam9196
                + " impostorCulledOffCam="
                + impostorCulledOffCam9196
                + " fullCulledOffCam="
                + fullCulledOffCam9196
                + " captureAllowed="
                + captureGranted9196
                + " captureMs=" + captureMs9196
                + " sidecarDeferred="
                + sidecarDeferred9196
                + " watchdogCapped="
                + watchdogCapped9196
                + " samples=" + samples9196;
    }
}
