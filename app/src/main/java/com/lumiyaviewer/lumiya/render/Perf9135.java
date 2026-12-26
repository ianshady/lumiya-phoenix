package com.lumiyaviewer.lumiya.render;

/* BUILD 9.135 allocation round 3 counters. Same
 * honesty rule as Perf9131/9133/9134: every counter
 * counts a distinct allocation actually avoided at a
 * gated site -- never a consultation. All sites are
 * gated by the existing gl_gc_reduction toggle
 * (Perf9131.gcEnabled, default ON, live); OFF is the
 * exact 9.134 allocation path at gated sites.
 * Session totals; encode/network/render thread
 * writes, dev scan reads.
 *
 * Why these sites (9.134-dev Island Treasure scans,
 * 2026-12-25): process allocation 17.87GB -> 32.33GB
 * in ~14.5 min (~16 MB/s, ~420KB/frame) with the
 * 9133/9134 counters moving, so the dominant
 * allocator was outside the earlier gated sites.
 * Code audit convicted three remaining MB/s-class
 * carriers, none of them per-frame render work:
 *  1. Sidecar texture encode: AstcEncoder /
 *     Etc2AlphaEncoder allocated ~20 scratch arrays
 *     per block (decoded/mean/cov/proj/weights/
 *     endpoints/ISE streams...). One 512x512 ASTC
 *     mip chain is ~9,700 blocks, i.e. tens of MB of
 *     short-lived allocation per texture on the
 *     single encode worker, plus a synchronised
 *     HashMap lookup (boxing) per quantised weight.
 *  2. Object-update delivery: every full/compressed/
 *     terse update re-parsed the texture entry and
 *     re-ran the whole withMaterials/withMedia pass
 *     (45-face arrays, ID sets, FaceMaterial records
 *     + UV matrices) even when the pooled raw params
 *     were the identical instance as last delivery.
 *  3. Compressed updates ran a native apply whose
 *     every written field the JVM path then
 *     overwrote (allocateDirect + int[5] + float[10]
 *     + JNI per update, pure waste).
 * Plus unchanged-media-frame GL upload skip.
 *
 * Scope honesty: bytesAllocated is process-wide
 * (WebView page JS, texture decode, network/LLSD
 * parsing included) and no device A/B has run yet;
 * these counters + the same-spot toggle A/B are the
 * measurement that settles how much this round
 * bought. FPS/heat unproven until Nessa verdicts. */
public final class Perf9135 {
    private Perf9135() {
    }

    /* ASTC blocks encoded through the ThreadLocal
     * workspace (was ~20 scratch arrays + ISE stream
     * arrays + quantise map lookups per block).
     * Counts blocks, each block is many allocations. */
    public static volatile long astcBlocksReused;

    /* ETC2 blocks (alpha+RGB pair) encoded through
     * the ThreadLocal workspace. Counts 4x4 blocks. */
    public static volatile long etc2BlocksReused;

    /* Texture-entry parses skipped because the TE
     * bytes were identical to this object's previous
     * delivery (was a full up-to-45-face parse +
     * intern-pool probe per update). */
    public static volatile long teParseReuse;

    /* withMaterials/withMedia passes short-circuited
     * on an update delivery whose pooled raw params
     * instance, materials toggle and delivery kind
     * were all unchanged (was 45-face arrays, ID
     * sets, FaceMaterial records per update).
     * Material/media pokes never short-circuit. */
    public static volatile long withMaterialsShortCircuit;

    /* Dead native compressed-update applies skipped
     * (was allocateDirect + int[5] + float[10] + JNI
     * per compressed update, all fields overwritten
     * by the JVM path that always ran after it). */
    public static volatile long nativeCompressedSkipped;

    /* Media GL uploads skipped because the sampled
     * publish bitmap was identical to the last
     * uploaded frame (was texSubImage2D of the whole
     * padded canvas per capture at 10-15 fps). */
    public static volatile long mediaUploadSkippedUnchanged;

    public static long totalAvoided() {
        return astcBlocksReused + etc2BlocksReused
                + teParseReuse + withMaterialsShortCircuit
                + nativeCompressedSkipped
                + mediaUploadSkippedUnchanged;
    }

    public static void resetForTest() {
        astcBlocksReused = 0L;
        etc2BlocksReused = 0L;
        teParseReuse = 0L;
        withMaterialsShortCircuit = 0L;
        nativeCompressedSkipped = 0L;
        mediaUploadSkippedUnchanged = 0L;
    }

    public static String summary() {
        return "alloc9135 enabled=" + Perf9131.gcEnabled()
                + " astcBlocksReused=" + astcBlocksReused
                + " etc2BlocksReused=" + etc2BlocksReused
                + " teParseReuse=" + teParseReuse
                + " withMaterialsShortCircuit="
                + withMaterialsShortCircuit
                + " nativeCompressedSkipped="
                + nativeCompressedSkipped
                + " mediaUploadSkippedUnchanged="
                + mediaUploadSkippedUnchanged
                + " totalAvoided=" + totalAvoided();
    }
}
