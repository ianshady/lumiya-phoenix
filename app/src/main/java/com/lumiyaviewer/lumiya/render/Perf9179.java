package com.lumiyaviewer.lumiya.render;

/* BUILD 9.179: worn hover text fix + Fast opaque
 * default OFF + static spatial-cell merged
 * batches (default OFF).
 *
 * Worn hover: the renderer hover loop only walked
 * drawList.objects; worn linkset prims live in the
 * avatar attachment list and never reached
 * DrawHoverText, and their worldMatrix is the
 * local chain under the avatar (avatar parent =
 * identity), so even enumeration would have drawn
 * at the region origin. Fix enumerates attachment
 * objects per drawn avatar and composes
 * attachment-point world x local, the 9.41 worn
 * particle composition. HUD hover (z=true) and
 * world-object hover are untouched.
 *
 * Fast opaque: ON settled lower twice same scene,
 * no proven gain; default OFF with the 9.178
 * one-time migration shape so a deliberate ON
 * after this build sticks.
 *
 * Static merged batches: census 5,931-9,973
 * static-eligible faces/frame into 1,427-1,780
 * would-be batches. Classic opaque pass-1 faces
 * only, grouped by 16 m spatial cell + exact
 * submission state, baked to world space and
 * submitted as one draw per batch; member faces
 * are skipped in the per-object loop. Default
 * OFF (may cost more than it saves, like the
 * face verdict cache); OFF submits exactly the
 * prior path. Fail-open per group; membership
 * and signature are rebuilt every frame, so
 * update/move/delete invalidates next frame. */
public final class Perf9179 {
    public static volatile long wornHoverSeen9179;
    public static volatile long wornHoverDrawn9179;
    public static volatile long wornHoverUnresolved9179;
    public static volatile boolean dumpEnabled9179;
    /* BUILD 9.179 contents save crash: object
     * contents items have no parent folder, and
     * saveChanges checkNotNull(parentFolderUUID)
     * threw on every contents save. Counters
     * prove the save path now completes. */
    public static volatile long contentsSaveAttempts9179;
    public static volatile long contentsSaveFailures9179;
    public static volatile long contentsClickGuarded9179;

    public static String contentsSummary9179() {
        return "saveAttempts=" + contentsSaveAttempts9179
                + " saveFailures="
                + contentsSaveFailures9179
                + " clickGuarded="
                + contentsClickGuarded9179;
    }

    private static long frameBatches9179;
    private static long frameFaces9179;
    private static long frameSaved9179;
    private static long frameFallbacks9179;
    private static long frameGroups9179;
    private static long frameConsidered9179;
    private static long frameReuses9179;
    private static long frameRebuilds9179;
    public static volatile long lastBatches9179;
    public static volatile long lastFaces9179;
    public static volatile long lastSaved9179;
    public static volatile long lastFallbacks9179;
    public static volatile long lastGroups9179;
    public static volatile long lastConsidered9179;
    public static volatile long lastReuses9179;
    public static volatile long lastRebuilds9179;
    public static volatile long totalBatches9179;
    public static volatile long totalFaces9179;
    public static volatile long totalSaved9179;
    public static volatile long totalFallbacks9179;

    private Perf9179() {
    }

    public static boolean enabled9179() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .staticMergedBatchesEnabled;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void beginFrame9179() {
        lastBatches9179 = frameBatches9179;
        lastFaces9179 = frameFaces9179;
        lastSaved9179 = frameSaved9179;
        lastFallbacks9179 = frameFallbacks9179;
        lastGroups9179 = frameGroups9179;
        lastConsidered9179 = frameConsidered9179;
        lastReuses9179 = frameReuses9179;
        lastRebuilds9179 = frameRebuilds9179;
        frameBatches9179 = 0L;
        frameFaces9179 = 0L;
        frameSaved9179 = 0L;
        frameFallbacks9179 = 0L;
        frameGroups9179 = 0L;
        frameConsidered9179 = 0L;
        frameReuses9179 = 0L;
        frameRebuilds9179 = 0L;
    }

    public static void noteGroup9179(int faces) {
        frameGroups9179++;
        frameConsidered9179 += faces;
    }

    public static void noteBatch9179(int faces) {
        frameBatches9179++;
        frameFaces9179 += faces;
        frameSaved9179 += drawsSaved9179(faces, 1);
        totalBatches9179++;
        totalFaces9179 += faces;
        totalSaved9179 += drawsSaved9179(faces, 1);
    }

    public static void noteFallback9179() {
        frameFallbacks9179++;
        totalFallbacks9179++;
    }

    public static void noteReuse9179() {
        frameReuses9179++;
    }

    public static void noteRebuild9179() {
        frameRebuilds9179++;
    }

    /* Pure seam: 16 m spatial cell coordinate.
     * Floor, so negative coordinates cell the
     * same way on both sides of the origin. */
    public static int cell9179(float v) {
        return (int) Math.floor(v / 16.0f);
    }

    /* Pure seam: merged submission gate. Normal
     * view scene pass 1 on the GL20/GL30 fast
     * path only; shadow, glow, VR eye / capture
     * and basic ES1 keep the exact prior path.
     * OFF is exact prior behaviour. */
    public static boolean mergeGate9179(
            boolean enabled, int pass,
            boolean shadow, boolean glow,
            boolean eyeOrCapture, boolean gl20) {
        return enabled && pass == 1 && !shadow
                && !glow && !eyeOrCapture && gl20;
    }

    /* Pure seam: per-face merged eligibility.
     * Classic (no material record), no glow,
     * textured, no live media, not placeholder
     * suppressed, and classification mask exactly
     * pass-1 only, so blended faces keep their
     * pass-2 order untouched. */
    public static boolean faceGate9179(int mask,
            boolean material, boolean glowZero,
            boolean texNull, boolean liveMedia,
            boolean suppressed) {
        return mask == 1 && !material && glowZero
                && !texNull && !liveMedia
                && !suppressed;
    }

    /* Pure seam: gross submission units saved.
     * Existing intra-prim batching/instancing
     * already saves some of these; the same-spot
     * A/B decides the net. */
    public static int drawsSaved9179(int faces,
            int batches) {
        return Math.max(0, faces - batches);
    }

    /* Pure seam: member signature hash. Any
     * member, prim, face, matrix, scale or
     * texture-epoch change changes the signature
     * and rebuilds the cached merged buffers. */
    public static long signature9179(long[] parts) {
        long h = 1469598103934665603L;
        if (parts != null) {
            for (long p : parts) {
                h = (h ^ p) * 1099511628211L;
                h ^= h >>> 29;
            }
        }
        return h;
    }

    /* Pure seam: worn hover world translation =
     * attachment-point world matrix (column
     * major) applied to the local chain
     * translation. Identity base leaves the local
     * point unchanged. */
    public static void composeHover9179(
            float[] base, float[] local,
            float[] out) {
        float x = local[12];
        float y = local[13];
        float z = local[14];
        out[0] = base[0] * x + base[4] * y
                + base[8] * z + base[12];
        out[1] = base[1] * x + base[5] * y
                + base[9] * z + base[13];
        out[2] = base[2] * x + base[6] * y
                + base[10] * z + base[14];
    }

    /* Pure seam: worn world-hover decision. HUD
     * hover (z=true) and HUD attachment points
     * stay on the HUD path; only a non-HUD worn
     * prim composes through the attachment
     * point. */
    public static boolean wornHover9179(
            boolean hudPass, boolean avatarAncestor,
            boolean hudPoint) {
        return !hudPass && avatarAncestor
                && !hudPoint;
    }

    public static String hoverSummary9179() {
        return "wornSeen=" + wornHoverSeen9179
                + " wornDrawn=" + wornHoverDrawn9179
                + " unresolved="
                + wornHoverUnresolved9179;
    }

    public static String mergeSummary9179() {
        return "enabled=" + enabled9179()
                + " lastBatches=" + lastBatches9179
                + " lastFaces=" + lastFaces9179
                + " lastSaved=" + lastSaved9179
                + " lastFallbacks="
                + lastFallbacks9179
                + " lastGroups=" + lastGroups9179
                + " lastConsidered="
                + lastConsidered9179
                + " lastReuses=" + lastReuses9179
                + " lastRebuilds=" + lastRebuilds9179
                + " totalBatches=" + totalBatches9179
                + " totalFaces=" + totalFaces9179
                + " totalSaved=" + totalSaved9179
                + " totalFallbacks="
                + totalFallbacks9179;
    }
}
