package com.lumiyaviewer.lumiya.render;

/* BUILD 9.189: compact draggable Size panel +
 * FPS round from Nessa's 9.188-dev scan 54
 * (Dacham, 50% scale, 64 m, texture 256,
 * Materials/Advanced/FXAA on, shadows/dynamic/
 * Adaptive/ZeroFG off, cap 5): settled 32-43
 * FPS, avatar pass 10.7-11.1 ms (~60% of CPU),
 * opaque 5.5-5.9, total CPU 17.5-18.2, render
 * 19.3-20.2, wait-outside 6.8-8.2 ms later in
 * the session; 4 full avatars, 0 impostors,
 * grouped rigged 982 faces -> 163 draws but
 * 172 fallback groups/frame; allocation
 * ~56 MB/s (renderFrame ~17, spatialObjects
 * ~3.9, particleDraw ~1.3 MB/s), GC +750 ms
 * over 21 s, GC-reduction toggles OFF in her
 * good set. No new toggle: the good set stays
 * exactly as scanned.
 *
 * 1) Rigged fallback attack (DrawablePrim
 *    drawGroupedRigged30): a planned group used
 *    to fall back WHOLE when any face disagreed
 *    per-frame (classification mask, placeholder
 *    suppression, live media, material-map
 *    loaded state) -- one async texture verdict
 *    un-batched every face in the group. Now a
 *    failing group partitions by per-face verdict
 *    key (subsetKey9189); each subset of >= 2
 *    faces that agree with each other submits as
 *    one grouped draw over a cached auxiliary
 *    index buffer (capped per prim, fail-open
 *    per face beyond the cap), and only the
 *    disagreeing remainder submits per-face.
 *    Pass 2 alpha order/LEQUAL, pass 3/HUD,
 *    shadow, glow and TextureAnim never enter;
 *    GL20 grouped rigged (drawBatchedFast20,
 *    16-bit bound) is unchanged. Fallback reason
 *    counters name why groups still fall back.
 *
 * 2) Allocation: scratch/list reuse that was
 *    gated behind gl_gc_reduction (OFF in her
 *    scanned set, so it never engaged) is now
 *    unconditional at three proven sites:
 *    grouped/batched per-prim group arrays
 *    (ThreadLocal, render thread), the grouped
 *    face scratch, and the spatial objects-task
 *    snapshot lists (single spatial executor,
 *    cleared after use). Behaviour is identical;
 *    only the allocation disappears. The toggle
 *    itself and its default are untouched.
 *
 * 3) Wait split (dev only): dumpEnabled9189 is
 *    set by the dev tool hook, never in clean.
 *    While on, WorldViewRenderer stamps the
 *    wait-outside-render gap into named parts --
 *    finishTail (onFinishFrame after the
 *    FrameStats stamp: draw-list update +
 *    watchdog), presentIdle (finish end to next
 *    onPrepareFrame: swap/vsync/scheduling/
 *    background), queuedTasks
 *    (renderThreadExecutor.runQueuedTasks at
 *    prepare head), prepareHead (the rest of
 *    prepare before paceStart) -- plus ART GC
 *    time delta per frame. Clean cost is one
 *    boolean read per stamp site. */
public final class Perf9189 {
    private Perf9189() {
    }

    /* Dev tool only; clean builds never set it. */
    public static volatile boolean dumpEnabled9189;

    /* Pure seam: per-face verdict key for subset
     * partitioning. -1 = this face can never join
     * a grouped subset this frame (not pass 1,
     * placeholder-suppressed, or live media --
     * each submits per-face exactly as before).
     * Otherwise faces with equal keys stage
     * identical pass-1 state: same classification
     * mask, same auto-mask verdict, same
     * material-map loaded pattern, and (static
     * plan construction) identical colour/glow/
     * fullbright/diffuse params/UV/material
     * record, and diffuseLoaded separates a
     * holder whose texture has landed from one
     * still on the placeholder (binding the
     * subset head must bind what each face would
     * have bound alone). mapsPattern is the
     * loaded bits of
     * mapUnit1/normalMap/emissiveMap (0-7), or
     * 8 when the face has no material record. */
    public static int subsetKey9189(int faceMask,
            boolean suppressed, boolean liveMedia,
            boolean autoMask, boolean diffuseLoaded,
            int mapsPattern) {
        if ((faceMask & 1) == 0 || suppressed
                || liveMedia) {
            return -1;
        }
        return (faceMask << 6)
                | (diffuseLoaded ? 32 : 0)
                | (autoMask ? 16 : 0)
                | (mapsPattern & 15);
    }

    /* Pure seam: loaded-pattern bits for a face's
     * material maps. hasMat=false -> 8 (classic);
     * else bit0/1/2 = mapUnit1/normal/emissive
     * holder present AND loaded. Two faces with
     * equal patterns and identical material
     * records (plan construction) stage the same
     * useMR/useSpec/useNormal/useEmissive. */
    public static int mapsPattern9189(boolean hasMat,
            boolean unit1Loaded, boolean normalLoaded,
            boolean emissiveLoaded) {
        if (!hasMat) {
            return 8;
        }
        return (unit1Loaded ? 1 : 0)
                | (normalLoaded ? 2 : 0)
                | (emissiveLoaded ? 4 : 0);
    }

    /* Pure seam: may a subset submit grouped?
     * At least 2 faces, material subsets follow
     * the wide toggle exactly as whole groups do. */
    public static boolean subsetSubmits9189(
            int subsetFaces, boolean materialGroup,
            boolean wideEnabled) {
        return subsetFaces >= 2
                && (!materialGroup || wideEnabled);
    }

    /* Pure seam: partition positions 0..n-1 by
     * key; key < 0 positions are excluded
     * (per-face). Returns buckets in first-seen
     * key order, positions ascending. */
    public static int[][] partition9189(int[] keys) {
        int n = keys == null ? 0 : keys.length;
        int[] bucketOf = new int[n];
        int[] bucketKey = new int[n];
        int buckets = 0;
        for (int i = 0; i < n; i++) {
            bucketOf[i] = -1;
            if (keys[i] < 0) {
                continue;
            }
            int b = -1;
            for (int j = 0; j < buckets; j++) {
                if (bucketKey[j] == keys[i]) {
                    b = j;
                    break;
                }
            }
            if (b < 0) {
                b = buckets++;
                bucketKey[b] = keys[i];
            }
            bucketOf[i] = b;
        }
        int[] sizes = new int[buckets];
        for (int i = 0; i < n; i++) {
            if (bucketOf[i] >= 0) {
                sizes[bucketOf[i]]++;
            }
        }
        int[][] out = new int[buckets][];
        for (int b = 0; b < buckets; b++) {
            out[b] = new int[sizes[b]];
        }
        int[] fill = new int[buckets];
        for (int i = 0; i < n; i++) {
            int b = bucketOf[i];
            if (b >= 0) {
                out[b][fill[b]++] = i;
            }
        }
        return out;
    }

    /* ---- subset / fallback-reason counters
     * (render-thread written, scan-thread read) ---- */
    private static long frameSubsetGroups;
    private static long frameSubsetFaces;
    private static long frameSubsetDrawsSaved;
    private static long frameReasonNotPass1;
    private static long frameReasonMaskDisagree;
    private static long frameReasonSuppressed;
    private static long frameReasonLiveMedia;
    private static long frameReasonMapsDisagree;
    private static long frameReasonMaterialWide;
    private static long frameFallbackFaces;
    public static volatile long lastSubsetGroups9189;
    public static volatile long lastSubsetFaces9189;
    public static volatile long
            lastSubsetDrawsSaved9189;
    public static volatile long
            lastReasonNotPass1_9189;
    public static volatile long
            lastReasonMaskDisagree9189;
    public static volatile long
            lastReasonSuppressed9189;
    public static volatile long
            lastReasonLiveMedia9189;
    public static volatile long
            lastReasonMapsDisagree9189;
    public static volatile long
            lastReasonMaterialWide9189;
    public static volatile long
            lastFallbackFaces9189;
    public static volatile long totalSubsetGroups9189;
    public static volatile long totalSubsetFaces9189;
    public static volatile long
            totalSubsetDrawsSaved9189;
    public static volatile long subsetBuffersBuilt9189;
    public static volatile long subsetCacheFull9189;

    /* ---- unconditional-reuse counters ---- */
    public static volatile long groupScratchReuse9189;
    public static volatile long
            spatialSnapshotReuse9189;

    public static void beginFrame9189() {
        lastSubsetGroups9189 = frameSubsetGroups;
        lastSubsetFaces9189 = frameSubsetFaces;
        lastSubsetDrawsSaved9189 =
                frameSubsetDrawsSaved;
        lastReasonNotPass1_9189 =
                frameReasonNotPass1;
        lastReasonMaskDisagree9189 =
                frameReasonMaskDisagree;
        lastReasonSuppressed9189 =
                frameReasonSuppressed;
        lastReasonLiveMedia9189 =
                frameReasonLiveMedia;
        lastReasonMapsDisagree9189 =
                frameReasonMapsDisagree;
        lastReasonMaterialWide9189 =
                frameReasonMaterialWide;
        lastFallbackFaces9189 = frameFallbackFaces;
        frameSubsetGroups = 0;
        frameSubsetFaces = 0;
        frameSubsetDrawsSaved = 0;
        frameReasonNotPass1 = 0;
        frameReasonMaskDisagree = 0;
        frameReasonSuppressed = 0;
        frameReasonLiveMedia = 0;
        frameReasonMapsDisagree = 0;
        frameReasonMaterialWide = 0;
        frameFallbackFaces = 0;
    }

    public static void noteSubset9189(int faces) {
        frameSubsetGroups++;
        frameSubsetFaces += Math.max(0, faces);
        frameSubsetDrawsSaved +=
                Math.max(0, faces - 1);
        totalSubsetGroups9189++;
        totalSubsetFaces9189 += Math.max(0, faces);
        totalSubsetDrawsSaved9189 +=
                Math.max(0, faces - 1);
    }

    /* One whole-group fallback, by first failing
     * reason in verification order. fallbackFaces
     * counts faces of failing groups that did not
     * join a subset (the true per-face remainder). */
    public static void noteFallbackReason9189(
            boolean materialWideOff, boolean allPass1,
            boolean masksAgree, boolean anySuppressed,
            boolean anyLiveMedia, boolean mapsAgree,
            int remainderFaces) {
        if (materialWideOff) {
            frameReasonMaterialWide++;
        } else if (!allPass1) {
            frameReasonNotPass1++;
        } else if (anySuppressed) {
            frameReasonSuppressed++;
        } else if (anyLiveMedia) {
            frameReasonLiveMedia++;
        } else if (!mapsAgree) {
            frameReasonMapsDisagree++;
        } else if (!masksAgree) {
            frameReasonMaskDisagree++;
        }
        frameFallbackFaces +=
                Math.max(0, remainderFaces);
    }

    /* ---- wait split (dev-gated stamps; all
     * nanosecond accumulators + frame count) ---- */
    public static volatile long waitFrames9189;
    public static volatile long waitFinishTailNs9189;
    public static volatile long waitPresentIdleNs9189;
    public static volatile long waitQueuedTasksNs9189;
    public static volatile long waitPrepareHeadNs9189;
    public static volatile long waitGcMs9189;
    public static volatile long waitMaxPresentIdleNs9189;
    public static volatile long waitMaxQueuedNs9189;
    private static long lastFinishEndNs9189;
    private static long lastGcMs9189 = -1L;

    /* Render thread, end of onFinishFrame. */
    public static void noteFinishEnd9189(long nowNs) {
        lastFinishEndNs9189 = nowNs;
    }

    /* Render thread, onPrepareFrame entry: the
     * gap since finish end is present/idle. */
    public static void notePrepareStart9189(
            long nowNs) {
        long prev = lastFinishEndNs9189;
        if (prev != 0L && nowNs > prev) {
            long gap = nowNs - prev;
            waitPresentIdleNs9189 += gap;
            if (gap > waitMaxPresentIdleNs9189) {
                waitMaxPresentIdleNs9189 = gap;
            }
        }
        lastFinishEndNs9189 = 0L;
    }

    public static void noteWaitPart9189(int part,
            long ns) {
        if (ns <= 0L) {
            return;
        }
        switch (part) {
            case 0:
                waitFinishTailNs9189 += ns;
                break;
            case 1:
                waitQueuedTasksNs9189 += ns;
                if (ns > waitMaxQueuedNs9189) {
                    waitMaxQueuedNs9189 = ns;
                }
                break;
            default:
                waitPrepareHeadNs9189 += ns;
                break;
        }
    }

    /* Render thread, once per frame while dev
     * dump is on: ART GC time delta since the
     * last sample, attributed to the interval. */
    public static void sampleGc9189() {
        try {
            String v = android.os.Debug.getRuntimeStat(
                    "art.gc.gc-time");
            if (v == null) {
                return;
            }
            long gc = Long.parseLong(v.trim());
            if (lastGcMs9189 >= 0L
                    && gc > lastGcMs9189) {
                waitGcMs9189 += gc - lastGcMs9189;
            }
            lastGcMs9189 = gc;
            waitFrames9189++;
        } catch (Throwable ignored9189) {
        }
    }

    private static String avgMs9189(long totalNs,
            long frames) {
        if (frames <= 0L) {
            return "0.00";
        }
        return String.format(java.util.Locale.US,
                "%.2f",
                totalNs / 1000000.0 / frames);
    }

    public static String summary9189() {
        long frames = waitFrames9189;
        return "subsetGroups=" + lastSubsetGroups9189
                + " subsetFaces=" + lastSubsetFaces9189
                + " subsetDrawsSaved="
                + lastSubsetDrawsSaved9189
                + " fallbackFaces="
                + lastFallbackFaces9189
                + " reason[notPass1="
                + lastReasonNotPass1_9189
                + " maskDisagree="
                + lastReasonMaskDisagree9189
                + " suppressed="
                + lastReasonSuppressed9189
                + " liveMedia="
                + lastReasonLiveMedia9189
                + " mapsDisagree="
                + lastReasonMapsDisagree9189
                + " materialWideOff="
                + lastReasonMaterialWide9189 + "]"
                + " totalSubsetGroups="
                + totalSubsetGroups9189
                + " totalSubsetFaces="
                + totalSubsetFaces9189
                + " subsetBuffersBuilt="
                + subsetBuffersBuilt9189
                + " subsetCacheFull="
                + subsetCacheFull9189
                + " groupScratchReuse="
                + groupScratchReuse9189
                + " spatialSnapshotReuse="
                + spatialSnapshotReuse9189
                + " waitSplitMsPerFrame[frames="
                + frames
                + " finishTail="
                + avgMs9189(waitFinishTailNs9189,
                        frames)
                + " presentIdle="
                + avgMs9189(waitPresentIdleNs9189,
                        frames)
                + " queuedTasks="
                + avgMs9189(waitQueuedTasksNs9189,
                        frames)
                + " prepareHead="
                + avgMs9189(waitPrepareHeadNs9189,
                        frames)
                + " gc="
                + (frames <= 0L ? "0.00"
                        : String.format(
                                java.util.Locale.US,
                                "%.2f",
                                (double) waitGcMs9189
                                        / frames))
                + " maxPresentIdleMs="
                + String.format(java.util.Locale.US,
                        "%.1f",
                        waitMaxPresentIdleNs9189
                                / 1000000.0)
                + " maxQueuedMs="
                + String.format(java.util.Locale.US,
                        "%.1f",
                        waitMaxQueuedNs9189
                                / 1000000.0)
                + "]";
    }
}
