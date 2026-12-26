package com.lumiyaviewer.lumiya.render;

/* BUILD 9.134 allocation round 2 counters. Same
 * honesty rule as Perf9131/9133: every counter counts
 * a distinct allocation actually avoided at a gated
 * site -- never a consultation. All sites are gated
 * by the existing gl_gc_reduction toggle
 * (Perf9131.gcEnabled, default ON, live); OFF is the
 * exact 9.133 allocation path at gated sites.
 * Session totals; render/main/network thread writes,
 * dev scan reads.
 *
 * Scope honesty: these are the next code-convicted
 * per-frame / per-capture / per-update sites. They
 * do not by themselves explain the whole measured
 * rate (28.5 GB busy, +12 GB in ~3 empty minutes at
 * 120 FPS on 9.133-dev); texture decode/cache churn,
 * WebView page JS, network message parsing and
 * draw-list rebuild list/array allocation remain
 * unconvicted carriers -- the dev scan A/B
 * (bytesAllocated/gcCount with the toggle ON vs OFF,
 * same spot) is the measurement that settles how
 * much this round bought. */
public final class Perf9134 {
    private Perf9134() {
    }

    /* OcclusionCull.compute scratch rects reused
     * (was 3x float[6] per compute, up to 2 computes
     * per frame). */
    public static volatile long occlusionScratchReuse;

    /* Hover-text camera-offset vector inlined
     * (was one LLVector3 per hover prim per frame). */
    public static volatile long hoverVectorsAvoided;

    /* Avatar attachment-matrix scratch reused
     * (was 2x float[16] per avatar per frame) and
     * attachment palette translated-matrix scratch
     * (was float[16] per rigged attachment draw). */
    public static volatile long attachMatrixReuse;
    public static volatile long paletteMatrixReuse;

    /* Impostor rect/centre arrays reused (was
     * float[6]+float[8]+float[3]+float[6] per
     * impostor per frame). */
    public static volatile long impostorScratchReuse;

    /* Media capture Canvas reused (was one Canvas +
     * one Matrix per capture at 10-15 fps/surface). */
    public static volatile long mediaCaptureReuse;

    /* Compressed-update coords written straight into
     * objectCoords / rotation fields mutated in place
     * (was 2x LLVector3 + 1x LLQuaternion per
     * compressed update on both native and JVM
     * paths). Counts updates, not objects. */
    public static volatile long compressedCoordsDirect;

    public static long totalAvoided() {
        return occlusionScratchReuse + hoverVectorsAvoided
                + attachMatrixReuse + paletteMatrixReuse
                + impostorScratchReuse + mediaCaptureReuse
                + compressedCoordsDirect;
    }

    public static void resetForTest() {
        occlusionScratchReuse = 0L;
        hoverVectorsAvoided = 0L;
        attachMatrixReuse = 0L;
        paletteMatrixReuse = 0L;
        impostorScratchReuse = 0L;
        mediaCaptureReuse = 0L;
        compressedCoordsDirect = 0L;
    }

    public static String summary() {
        return "alloc9134 enabled=" + Perf9131.gcEnabled()
                + " occlusionScratchReuse="
                + occlusionScratchReuse
                + " hoverVectorsAvoided="
                + hoverVectorsAvoided
                + " attachMatrixReuse=" + attachMatrixReuse
                + " paletteMatrixReuse="
                + paletteMatrixReuse
                + " impostorScratchReuse="
                + impostorScratchReuse
                + " mediaCaptureReuse="
                + mediaCaptureReuse
                + " compressedCoordsDirect="
                + compressedCoordsDirect
                + " totalAvoided=" + totalAvoided();
    }
}
