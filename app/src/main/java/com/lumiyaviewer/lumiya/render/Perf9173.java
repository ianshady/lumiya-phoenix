package com.lumiyaviewer.lumiya.render;

/* BUILD 9.173: cheaper impostor capture / avatar
 * submission -- grouped rigged draw.
 *
 * Evidence (Nessa's 9.172 scan): change-gated
 * capture works but cannot help a close crowd --
 * AO idle poses move constantly (pose reason
 * 99.4%, 32 skipped vs 9,487 captures), capture
 * 2.647 ms/capture at 1.41 captures/frame, avatar
 * pass 15.784 ms avg. The snapshot itself and its
 * 2-4 frame close cadence (9.143 smoothness) are
 * unchanged; this build makes producing it (and
 * drawing a full avatar in the main pass) cheaper.
 *
 * Convicted repeat: rigged worn prims were the one
 * submission class excluded from draw-call
 * batching (DrawBatching.eligible requires
 * !rigged). Every rigged face paid its own
 * classification, vColor/texture/UV/material
 * staging, per-face VAO bind (GL30) or attribute
 * binds (GL20) and glDrawElements -- in the main
 * avatar pass and again in every impostor
 * capture. Faces of one prim that share identical
 * submission state (the existing 9.125/9.164 batch
 * plan: colour, glow, fullbright, diffuse texture
 * params, UV matrix, identical material record)
 * now submit as ONE draw over a combined
 * attribute set (offset-0 attributes incl.
 * joint/weight influences, indices rebased by each
 * face's first vertex -- groupedIndexData), with
 * the head face's state staged once.
 *
 * Scope/fences: scene pass 1 only (opaque/masked,
 * depth-tested; intra-prim order state-safe, the
 * 9.125 argument). Pass 2 (blended alpha order +
 * scoped LEQUAL, LaraX sheer), pass 3/HUD (9.29
 * fence), shadow-caster and glow-source passes
 * keep exact per-face submission. TextureAnim
 * prims, single-face prims and any per-frame
 * disagreement (classification mask, placeholder
 * suppression, live media, material-map loaded
 * state) fall back per group / per face to the
 * exact 9.172 loop -- fail-open, never invisible,
 * never wrong-state. GL30 uses one combined VAO
 * slot per prim (extra slot beside the per-face
 * set, same layout guard); GL20 (Marcus A54 tier)
 * binds offset-0 attributes + influences directly
 * and stays in 16-bit index space (wider geometry
 * falls back per-face there). Pure 9.144 impostor
 * rendering, cadence, resolutions and rules are
 * untouched; the snapshot drawn is the same full
 * avatar, only submitted in fewer draws.
 *
 * Behind Grouped rigged draw
 * (gl_rigged_group_draw, default ON, Graphics and
 * performance -> Performance optimisations ->
 * Fast draw, live; OFF is exact 9.172
 * submission). Counters in dev Feature checks as
 * check=riggedGroup9173: grouped faces/draws and
 * draws saved prove engagement in capture + main
 * avatar pass together (both take this path). */
public final class Perf9173 {
    private Perf9173() {
    }

    public static boolean enabled9173() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .riggedGroupDrawEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure seam: may a rigged prim take the grouped
     * pass-1 submission? Scene pass 1 only, no
     * shadow/glow, no texture animation, multi-face,
     * and the index space must fit the tier (GL30
     * admits 32-bit auxiliary indices; GL20 stays
     * 16-bit). Any doubt = per-face exact path. */
    public static boolean groupedRigged9173(
            boolean enabled, int passMask,
            boolean rigged, boolean singleFace,
            int faceCount, boolean textureAnimOn,
            boolean glowSourcePass,
            boolean shadowCasterPass,
            boolean hasGL30, int vertexCount) {
        return enabled
                && passMask == 1
                && rigged
                && !singleFace
                && faceCount >= 2
                && !textureAnimOn
                && !glowSourcePass
                && !shadowCasterPass
                && vertexCount > 0
                && (hasGL30 || vertexCount <= 65536);
    }

    /* Pure seam: auxiliary index type for the tier.
     * 5125 (32-bit) only on GL30 beyond the 16-bit
     * vertex space; 5123 otherwise. */
    public static int indexType9173(boolean hasGL30,
            int vertexCount) {
        return hasGL30 && vertexCount > 65536
                ? 5125 : 5123;
    }

    /* Pure seam: may one planned group submit as a
     * single draw this frame? Every face must
     * classify into pass 1 with the head's mask,
     * no placeholder suppression, no live media,
     * material maps loaded-agreeing. Material
     * groups additionally follow the 9.164 wide
     * toggle, exactly as scene batching does. */
    public static boolean groupSubmits9173(
            boolean materialGroup, boolean wideEnabled,
            boolean allPass1, boolean masksAgree,
            boolean anySuppressed, boolean anyLiveMedia,
            boolean mapsAgree) {
        return (!materialGroup || wideEnabled)
                && allPass1 && masksAgree
                && !anySuppressed && !anyLiveMedia
                && mapsAgree;
    }

    /* ---- counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameGroupedFaces;
    private static long frameGroupedDraws;
    private static long frameFallbackGroups;
    private static long frameGroupedPrims;
    public static volatile long lastGroupedFaces9173;
    public static volatile long lastGroupedDraws9173;
    public static volatile long
            lastFallbackGroups9173;
    public static volatile long lastGroupedPrims9173;
    public static volatile long totalGroupedFaces9173;
    public static volatile long totalGroupedDraws9173;
    public static volatile long
            totalFallbackGroups9173;
    public static volatile long totalGroupedPrims9173;

    public static void beginFrame9173() {
        lastGroupedFaces9173 = frameGroupedFaces;
        lastGroupedDraws9173 = frameGroupedDraws;
        lastFallbackGroups9173 = frameFallbackGroups;
        lastGroupedPrims9173 = frameGroupedPrims;
        frameGroupedFaces = 0;
        frameGroupedDraws = 0;
        frameFallbackGroups = 0;
        frameGroupedPrims = 0;
    }

    public static void noteGroup9173(int faces) {
        frameGroupedFaces += Math.max(0, faces);
        frameGroupedDraws++;
        totalGroupedFaces9173 += Math.max(0, faces);
        totalGroupedDraws9173++;
    }

    public static void noteFallbackGroup9173() {
        frameFallbackGroups++;
        totalFallbackGroups9173++;
    }

    public static void noteGroupedPrim9173() {
        frameGroupedPrims++;
        totalGroupedPrims9173++;
    }

    /* Draw calls saved vs one-per-face. */
    public static long totalDrawsSaved9173() {
        return Math.max(0L, totalGroupedFaces9173
                - totalGroupedDraws9173);
    }

    public static String summary9173() {
        return "enabled=" + (enabled9173() ? 1 : 0)
                + " lastGroupedFaces="
                + lastGroupedFaces9173
                + " lastGroupedDraws="
                + lastGroupedDraws9173
                + " lastGroupedPrims="
                + lastGroupedPrims9173
                + " lastFallbackGroups="
                + lastFallbackGroups9173
                + " totalGroupedFaces="
                + totalGroupedFaces9173
                + " totalGroupedDraws="
                + totalGroupedDraws9173
                + " totalDrawsSaved="
                + totalDrawsSaved9173()
                + " totalFallbackGroups="
                + totalFallbackGroups9173;
    }
}
