package com.lumiyaviewer.lumiya.render;

/* BUILD 9.151: impostor FPS gain + near smoothness
 * (Nessa on 9.150: "Flicker fixed FPS gain still
 * not as good, near animations no longer smooth
 * like we made them").
 *
 * Scan (9.150-dev, The Right Chord, cap 1, 1 full
 * + 7-12 impostors, FPS 12-19, severe heat):
 * 2258 captures in 3061 frames (0.74/frame) at
 * avg 8.9 ms captureMs, periodFloor=32, uploads
 * 911 -> 3088 with no upload rate bound.
 *
 * Why 9.150 did not deliver: (1) its period floor
 * was GLOBAL -- at >100 ms frames every impostor,
 * near included, floored to 32 frames, exactly
 * the far cadence 9.143 removed from close range,
 * so near animation smoothness went with it.
 * (2) Its 4 ms capture budget was checked BEFORE
 * a capture, so the first capture each frame
 * always passed however long it took: ~1 capture
 * a frame survived at any FPS, aggregate capture
 * work unbounded per second, and draw order --
 * not distance -- decided who spent it.
 * (3) Texture GL uploads on the async loader
 * thread had no rate bound at all (only render-
 * thread completions were budgeted, and that
 * budget only tightened under Adaptive/thermal-
 * shed, both off in the scan): the loader took
 * the next texture immediately, competing for
 * GPU/memory bandwidth every frame.
 *
 * 9.151: savings come from far work, near work
 * is reserved.
 * - Period: near (Rule 1 close distance, or one
 *   of the nearest few by rank) keeps the exact
 *   9.143 period at any frame time/thermal shed.
 *   Mid floors grade to 24 frames, far to 96,
 *   as frame time grows. 9.150 flicker guards
 *   (HQ once/session, occlusion hysteresis, GL
 *   state restore, ping priority) untouched.
 * - Aggregate capture token bucket across ALL
 *   impostors, rate graded by smoothed frame
 *   interval. Near has a reserved sub-bucket far
 *   work cannot borrow; near may borrow the
 *   other bucket (work-conserving for smoothness,
 *   aggregate still bounded). Deferred recapture
 *   holds the existing clothed snapshot; first
 *   capture is never deferred (never invisible/
 *   naked, fallback-to-full untouched).
 * - Upload token bucket (count + bytes/sec,
 *   graded by frame interval) on the async GL
 *   loader and the sync queue: sculpt/baked/
 *   selected/close textures have a reserved
 *   sub-bucket, far/HQ-upgrade uploads pace in
 *   the other. A deferred upload simply lands
 *   later; the holder keeps showing what it has
 *   and the 9.150 HQ guard still prevents any
 *   final->low downgrade, so pacing cannot
 *   reintroduce flicker. Render-thread completion
 *   budget also tightens by frame interval now,
 *   not only Adaptive/thermal-shed.
 * 9.144 billboard/sky/depth behaviour untouched;
 * no 9.145-9.148 code. Rig-verified only. */
public final class Perf9151 {
    private Perf9151() {
    }

    public static final int CLS_NEAR9151 = 0;
    public static final int CLS_MID9151 = 1;
    public static final int CLS_FAR9151 = 2;

    /* Smoothed frame interval (EMA, render thread
     * via FrameStats). Instantaneous interval is
     * too noisy to grade rates on: one 600 ms
     * hitch must not throttle a healthy minute,
     * and one fast frame must not reopen the
     * floodgates in a slow crowd. */
    public static volatile long emaFrameMs9151;
    public static void noteFrame9151(int intervalUs) {
        long ms = intervalUs / 1000L;
        if (ms <= 0L) return;
        long ema = emaFrameMs9151;
        emaFrameMs9151 = ema <= 0L ? ms
                : (ema * 7L + ms) / 8L;
    }

    /* Near = inside Rule 1 close distance, or one
     * of the nearest few impostors by rank (rank
     * cap+1 is the first impostor; reserve covers
     * the nearest three) so a close crowd's front
     * row stays smooth even if the user's close
     * distance is set very small. */
    public static int classify9151(float distM,
            int closeDistM, int farDistM,
            int rank, int cap) {
        float d = Float.isNaN(distM) ? 1e9f : distM;
        if (d <= Math.max(1, closeDistM)
                || (rank > cap && rank <= cap + 3)) {
            return CLS_NEAR9151;
        }
        if (d < Math.max(closeDistM, farDistM)) {
            return CLS_MID9151;
        }
        return CLS_FAR9151;
    }

    /* Period by class. Near: base 9.143 period
     * exactly, whatever the 9.150 global floor
     * says. Mid: floor capped well below far.
     * Far: hard throttle under load. Thermal
     * shed >= 2 worsens mid/far only -- near
     * smoothness is the commissioned priority,
     * and the aggregate bucket below is what
     * bounds its total cost. Pure. */
    public static int period9151(int basePeriod,
            int cls, long emaMs, int thermalShed,
            int floor9150) {
        int base = Math.max(1, basePeriod);
        if (cls == CLS_NEAR9151) {
            lastNearPeriod9151 = base;
            return base;
        }
        int floor;
        if (cls == CLS_MID9151) {
            if (emaMs <= 33L) floor = 1;
            else if (emaMs <= 50L) floor = 8;
            else if (emaMs <= 100L) floor = 16;
            else floor = 24;
            if (thermalShed >= 2) {
                floor = Math.max(floor, 16);
            }
            int p = Math.max(base,
                    Math.min(floor, Math.max(1, floor9150)));
            lastMidPeriod9151 = p;
            return p;
        }
        if (emaMs <= 33L) floor = 1;
        else if (emaMs <= 50L) floor = 48;
        else if (emaMs <= 100L) floor = 64;
        else floor = 96;
        if (thermalShed >= 2) {
            floor = Math.max(floor, 64);
        }
        int p = Math.max(base, Math.max(floor, floor9150));
        lastFarPeriod9151 = p;
        return p;
    }

    public static volatile int lastNearPeriod9151;
    public static volatile int lastMidPeriod9151;
    public static volatile int lastFarPeriod9151;

    /* Aggregate capture rates (captures/sec):
     * {nearReserve, other}. Total is the sum and
     * bounds ALL impostor captures per second.
     * At scan conditions (EMA ~55 ms) total 20/s
     * vs the ~0.74/frame (~13/s at 18 FPS but
     * 8.9 ms each and far/mid spending it);
     * near reserve 13/s keeps the nearest few
     * recapturing every 2-4 frames at crowd FPS
     * while mid/far share 7/s. Healthy FPS rates
     * sit above 9.143 demand for a close crowd
     * (3 near at period 2, 60 FPS = 90/s demand
     * is capped by the per-frame limit first;
     * reserve+borrow = 90/s there). Pure. */
    public static int[] captureRates9151(long emaMs,
            int thermalShed) {
        int near;
        int other;
        if (emaMs <= 20L) { near = 54; other = 36; }
        else if (emaMs <= 33L) { near = 36; other = 24; }
        else if (emaMs <= 50L) { near = 22; other = 14; }
        else if (emaMs <= 100L) { near = 13; other = 7; }
        else { near = 7; other = 3; }
        if (thermalShed >= 2) {
            near = Math.max(4, near * 3 / 4);
            other = Math.max(1, other / 2);
        }
        return new int[]{near, other};
    }

    /* Token buckets, render thread only for
     * captures. Burst caps stop a quiet minute
     * banking a one-frame capture spike. */
    private static double nearTokens9151 = 4.0;
    private static double otherTokens9151 = 2.0;
    private static long bucketNs9151;
    public static volatile long nearCaptures9151;
    public static volatile long midCaptures9151;
    public static volatile long farCaptures9151;
    public static volatile long firstCaptures9151;
    public static volatile long nearDeferred9151;
    public static volatile long midDeferred9151;
    public static volatile long farDeferred9151;
    public static volatile long nearBorrowed9151;
    /* Aggregate captures in the last completed
     * 1 s window (discriminating counter). */
    public static volatile long capturesPerSec9151;
    private static long windowStartNs9151;
    private static long windowCount9151;

    private static void refill9151(long nowNs,
            long emaMs, int thermalShed) {
        if (bucketNs9151 == 0L) {
            bucketNs9151 = nowNs;
            windowStartNs9151 = nowNs;
            return;
        }
        double dt = Math.max(0L, nowNs - bucketNs9151)
                / 1.0e9;
        bucketNs9151 = nowNs;
        int[] rates = captureRates9151(emaMs, thermalShed);
        lastNearRate9151 = rates[0];
        lastOtherRate9151 = rates[1];
        nearTokens9151 = Math.min(4.0,
                nearTokens9151 + rates[0] * dt);
        otherTokens9151 = Math.min(2.0,
                otherTokens9151 + rates[1] * dt);
        if (nowNs - windowStartNs9151 >= 1_000_000_000L) {
            capturesPerSec9151 = windowCount9151;
            windowCount9151 = 0L;
            windowStartNs9151 = nowNs;
        }
    }
    public static volatile int lastNearRate9151;
    public static volatile int lastOtherRate9151;

    /* Admission for a REcapture. Near spends its
     * reserve first, then borrows other; mid/far
     * spend other only, so far work can never
     * starve near smoothness and the aggregate
     * rate is bounded by near+other. False =
     * hold the existing clothed snapshot. */
    public static boolean tryAcquireCapture9151(
            int cls, long nowNs, long emaMs,
            int thermalShed) {
        refill9151(nowNs, emaMs, thermalShed);
        if (cls == CLS_NEAR9151) {
            if (nearTokens9151 >= 1.0) {
                nearTokens9151 -= 1.0;
                return true;
            }
            if (otherTokens9151 >= 1.0) {
                otherTokens9151 -= 1.0;
                nearBorrowed9151++;
                return true;
            }
            nearDeferred9151++;
            return false;
        }
        if (otherTokens9151 >= 1.0) {
            otherTokens9151 -= 1.0;
            return true;
        }
        if (cls == CLS_MID9151) midDeferred9151++;
        else farDeferred9151++;
        return false;
    }

    public static void noteCapture9151(int cls,
            boolean first, long nowNs) {
        if (first) firstCaptures9151++;
        if (cls == CLS_NEAR9151) nearCaptures9151++;
        else if (cls == CLS_MID9151) midCaptures9151++;
        else farCaptures9151++;
        if (windowStartNs9151 == 0L) {
            windowStartNs9151 = nowNs;
        }
        windowCount9151++;
    }

    /* ---- Upload budget ----
     * Priority scale from GLLoadQueue.loadPriority:
     * sculpt 1, baked 2, selected 3, close prim 4,
     * medium/other 5, far prim 6, unseen 7.
     * High (<=4: sculpt/baked/selected/close, HUD
     * textures ride close/selected hints) has a
     * reserved sub-bucket; medium/far pace in the
     * other. Count and bytes both bounded: a few
     * 512px HQ uploads cost more than many small
     * ones. Rates {highCount, otherCount,
     * highKBps, otherKBps} by frame interval. */
    public static int[] uploadRates9151(long emaMs) {
        if (emaMs <= 20L) return new int[]{144, 96, 15360, 10240};
        if (emaMs <= 33L) return new int[]{96, 64, 10240, 6144};
        if (emaMs <= 50L) return new int[]{58, 38, 6144, 4096};
        if (emaMs <= 100L) return new int[]{34, 22, 3840, 2560};
        return new int[]{17, 11, 1920, 1280};
    }

    public static boolean uploadHigh9151(int priority) {
        return priority <= 4;
    }

    private static final Object UPLOAD_LOCK9151 =
            new Object();
    private static double upHighCount9151 = 8.0;
    private static double upOtherCount9151 = 4.0;
    private static double upHighBytes9151 = 2_000_000.0;
    private static double upOtherBytes9151 = 1_000_000.0;
    private static long upBucketNs9151;
    public static volatile long uploadsHigh9151;
    public static volatile long uploadsOther9151;
    public static volatile long uploadDeferred9151;
    public static volatile long uploadWaitMs9151;
    public static volatile long uploadBytes9151;
    public static volatile long completionTightened9151;

    /* Try to spend upload tokens. Cost is floored
     * so zero-size loads still pace by count, and
     * capped at the burst size so one huge texture
     * can always eventually pass (no deadlock
     * waiting for tokens that can never bank). */
    public static boolean tryAcquireUpload9151(
            int priority, int sizeBytes, long nowNs,
            long emaMs) {
        synchronized (UPLOAD_LOCK9151) {
            if (upBucketNs9151 == 0L) {
                upBucketNs9151 = nowNs;
            }
            double dt = Math.max(0L,
                    nowNs - upBucketNs9151) / 1.0e9;
            upBucketNs9151 = nowNs;
            int[] r = uploadRates9151(emaMs);
            upHighCount9151 = Math.min(8.0,
                    upHighCount9151 + r[0] * dt);
            upOtherCount9151 = Math.min(4.0,
                    upOtherCount9151 + r[1] * dt);
            upHighBytes9151 = Math.min(2_000_000.0,
                    upHighBytes9151 + r[2] * 1024.0 * dt);
            upOtherBytes9151 = Math.min(1_000_000.0,
                    upOtherBytes9151 + r[3] * 1024.0 * dt);
            double cost = Math.min(1_000_000.0,
                    Math.max(4096.0, sizeBytes));
            if (uploadHigh9151(priority)) {
                if (upHighCount9151 >= 1.0
                        && upHighBytes9151 >= cost) {
                    upHighCount9151 -= 1.0;
                    upHighBytes9151 -= cost;
                    uploadsHigh9151++;
                    uploadBytes9151 += Math.max(0, sizeBytes);
                    return true;
                }
                if (upOtherCount9151 >= 1.0
                        && upOtherBytes9151 >= cost) {
                    upOtherCount9151 -= 1.0;
                    upOtherBytes9151 -= cost;
                    uploadsHigh9151++;
                    uploadBytes9151 += Math.max(0, sizeBytes);
                    return true;
                }
                return false;
            }
            if (upOtherCount9151 >= 1.0
                    && upOtherBytes9151 >= cost) {
                upOtherCount9151 -= 1.0;
                upOtherBytes9151 -= cost;
                uploadsOther9151++;
                uploadBytes9151 += Math.max(0, sizeBytes);
                return true;
            }
            return false;
        }
    }

    /* Async loader pacing: sleep in short chunks
     * until tokens admit this upload. Returns
     * false if interrupted (queue stopping) so
     * the caller fail-completes as before. Wait
     * is bounded by refill maths: worst case one
     * burst-cap cost at the slowest rate, a few
     * hundred ms for far, far less for high. */
    public static boolean awaitUpload9151(
            int priority, int sizeBytes) {
        long start = System.nanoTime();
        boolean counted = false;
        while (!tryAcquireUpload9151(priority,
                sizeBytes, System.nanoTime(),
                emaFrameMs9151)) {
            if (!counted) {
                uploadDeferred9151++;
                counted = true;
            }
            try {
                Thread.sleep(10L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
            if (System.nanoTime() - start
                    > 5_000_000_000L) {
                /* Fail open after 5 s: pacing must
                 * never strand a texture forever
                 * (e.g. EMA stuck huge after a
                 * stall with no frames running). */
                uploadsOther9151++;
                return true;
            }
        }
        if (counted) {
            uploadWaitMs9151 +=
                    (System.nanoTime() - start) / 1_000_000L;
        }
        return true;
    }

    /* Render-thread completion budget tightening
     * by frame interval (packed count<<32|ns as
     * TextureStreaming). Returns 0 = keep the
     * existing budget. At least one completion
     * always runs in the queue, so this paces. */
    public static long completionCap9151(long emaMs) {
        if (emaMs > 100L) {
            completionTightened9151++;
            return (6L << 32) | 1_000_000L;
        }
        if (emaMs > 50L) {
            completionTightened9151++;
            return (12L << 32) | 1_500_000L;
        }
        return 0L;
    }

    public static long totalEvents9151() {
        return nearCaptures9151 + midCaptures9151
                + farCaptures9151 + nearDeferred9151
                + midDeferred9151 + farDeferred9151
                + uploadsHigh9151 + uploadsOther9151
                + uploadDeferred9151;
    }

    public static String summary9151() {
        return "perf9151 emaFrameMs=" + emaFrameMs9151
                + " capturesPerSec=" + capturesPerSec9151
                + " nearCap=" + nearCaptures9151
                + " midCap=" + midCaptures9151
                + " farCap=" + farCaptures9151
                + " firstCap=" + firstCaptures9151
                + " nearDeferred=" + nearDeferred9151
                + " midDeferred=" + midDeferred9151
                + " farDeferred=" + farDeferred9151
                + " nearBorrowed=" + nearBorrowed9151
                + " nearRate=" + lastNearRate9151
                + " otherRate=" + lastOtherRate9151
                + " nearPeriod=" + lastNearPeriod9151
                + " midPeriod=" + lastMidPeriod9151
                + " farPeriod=" + lastFarPeriod9151
                + " uploadsHigh=" + uploadsHigh9151
                + " uploadsOther=" + uploadsOther9151
                + " uploadDeferred=" + uploadDeferred9151
                + " uploadWaitMs=" + uploadWaitMs9151
                + " uploadBytes=" + uploadBytes9151
                + " completionTightened="
                + completionTightened9151;
    }

    public static void resetForTest9151() {
        emaFrameMs9151 = 0L;
        lastNearPeriod9151 = 0;
        lastMidPeriod9151 = 0;
        lastFarPeriod9151 = 0;
        nearTokens9151 = 4.0;
        otherTokens9151 = 2.0;
        bucketNs9151 = 0L;
        nearCaptures9151 = 0L;
        midCaptures9151 = 0L;
        farCaptures9151 = 0L;
        firstCaptures9151 = 0L;
        nearDeferred9151 = 0L;
        midDeferred9151 = 0L;
        farDeferred9151 = 0L;
        nearBorrowed9151 = 0L;
        capturesPerSec9151 = 0L;
        windowStartNs9151 = 0L;
        windowCount9151 = 0L;
        lastNearRate9151 = 0;
        lastOtherRate9151 = 0;
        synchronized (UPLOAD_LOCK9151) {
            upHighCount9151 = 8.0;
            upOtherCount9151 = 4.0;
            upHighBytes9151 = 2_000_000.0;
            upOtherBytes9151 = 1_000_000.0;
            upBucketNs9151 = 0L;
        }
        uploadsHigh9151 = 0L;
        uploadsOther9151 = 0L;
        uploadDeferred9151 = 0L;
        uploadWaitMs9151 = 0L;
        uploadBytes9151 = 0L;
        completionTightened9151 = 0L;
    }
}
