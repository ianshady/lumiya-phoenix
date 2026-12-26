package com.lumiyaviewer.lumiya.render;

/* BUILD 9.137: allocation round 5 counters.
 *
 * Her 9.136-dev settled Sunshine Bay scans showed
 * ~16-22 MB/s process allocation with the nine
 * 9.136 sampling categories explaining only ~11%
 * (coveragePct=11, elapsed 232 s, process delta
 * 5.48 GB). The remainder was uninstrumented:
 * network packet decode, message dispatch/handling
 * outside the object-update apply wrapper, LLSD
 * parsing, caps events, avatar/object animation,
 * chat, the GL load queue, spatial objects-update
 * runs and particle draw. 9.137 widens Perf9136
 * sampling to those paths (categories 9..17, same
 * outermost-sampled-unit nesting guard, so nested
 * work is never double-counted) and fixes the
 * extrapolatedMBps integer truncation that printed
 * 0 for every category under 1 MB/s (now KBps).
 *
 * Fixes convicted by audit, all gated by the
 * existing GC-reduction toggle (default ON, live;
 * OFF = exact 9.136 at gated sites):
 *  - SLCircuit.ProcessReceive allocated int[7] +
 *    int[256] (~1 KB) for every native-path packet.
 *    Reused per-circuit scratch, zero-filled before
 *    the native call so ack termination semantics
 *    are identical to a fresh array.
 *  - SpatialObjectIndex.ObjectsUpdateTask snapshot
 *    both pending sets with toArray(new [0]) twice
 *    per run (~1,883 runs in her scan window).
 *    Reusable snapshot lists, cleared after use.
 *  - TextureStreaming.completionBudget returned a
 *    fresh long[2] every frame from runLoadQueue.
 *    Packed-long form, identical values.
 * These are real but small; they do not claim to
 * explain the ~89% remainder. The widened sampling
 * is the instrument that ranks it on her next scan.
 */
public final class Perf9137 {
    private Perf9137() {
    }

    public static volatile long rxScratchReuse9137;
    public static volatile long spatialSnapshotReuse9137;
    public static volatile long budgetPacked9137;

    public static long totalAvoided() {
        return rxScratchReuse9137
                + spatialSnapshotReuse9137
                + budgetPacked9137;
    }

    public static void resetForTest() {
        rxScratchReuse9137 = 0L;
        spatialSnapshotReuse9137 = 0L;
        budgetPacked9137 = 0L;
    }

    public static String fixSummary() {
        return "alloc9137 enabled=" + Perf9131.gcEnabled()
                + " rxScratchReuse=" + rxScratchReuse9137
                + " spatialSnapshotReuse="
                + spatialSnapshotReuse9137
                + " budgetPacked=" + budgetPacked9137
                + " totalAvoided=" + totalAvoided();
    }
}
