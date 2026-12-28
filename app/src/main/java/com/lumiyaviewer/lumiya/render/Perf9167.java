package com.lumiyaviewer.lumiya.render;

/* BUILD 9.167: cheaper submitted shadow casters.
 *
 * Evidence (Nessa's 9.166-dev Dacham scan): shadows
 * on, 1024 map, shadow pass 6.86 ms avg CPU
 * submission -- the largest pass (opaque 5.21,
 * avatar 4.01); busy frame casters tested 751,
 * submitted 245, batch saved 726. So 9.166 batching
 * engaged and the pass is still the biggest: the
 * remaining cost is per-submitted-caster state work
 * (texture bind, vColor, UV matrix, full material
 * staging, batch-group verification) plus a diffuse
 * texture sample per caster fragment, for a depth
 * map that needs none of it on solid faces.
 *
 * Changes, all behind the existing Shadow culling
 * toggle (gl_shadow_culling, default ON; OFF is the
 * exact 9.166 caster submission, mode 5 included):
 * - Whole-prim merged caster: a multi-face prim
 *   whose every face is provably solid opaque
 *   (solidOpaqueFaces -- the 9.134 occlusion proof:
 *   tint opaque, no glow, material opaque-or-none,
 *   texture verdict known + provably opaque, no
 *   live media), not rigged/flexi/texture-animated,
 *   no double-sided face, submits its whole index
 *   buffer ONCE with depth-only state instead of
 *   batch-group verification + one draw per group /
 *   ungrouped face. Every such face classified
 *   pass-1 with cutoff -1 in 9.166, so the depth
 *   written is identical; anything unproven fails
 *   open to the exact 9.166 path.
 * - Depth-only face/group state: a remaining caster
 *   face or batch group whose staged cutoff would
 *   be -1 (not auto-mask, no MASK classification
 *   cutoff), not placeholder-suppressed and not
 *   live media, stages only uMatMode 6 + cutoff -1
 *   and skips the vColor uniform, diffuse texture
 *   bind, UV-matrix uniform and full material
 *   staging. Masked faces (cutoff >= 0) keep the
 *   exact 9.166 staging and mode 5.
 * - uMatMode 6 in the four prim fragment shaders:
 *   packed depth with NO diffuse sample (mode 5
 *   fetched the texel before its cutoff check, so
 *   even solid casters paid a texture fetch per
 *   fragment). Terrain patches and the system
 *   avatar body -- both cutoff -1 casters -- also
 *   stage mode 6 with the toggle on.
 *
 * Deliberately NOT changed: the 56 m caster radius
 * (the receiver edge fade is smoothstep over the
 * outer 0.06 of the map, ~49.3-56 m, so tightening
 * the sphere pops shadows still at 65-100% strength;
 * a low sun also throws a far caster's shadow into
 * the unfaded zone), the small-caster cull, and map
 * update cadence (idle avatar animation, flexi,
 * texture animation and sun movement cannot be
 * proven static cheaply; a stale map judders
 * against the animated body). Rigged-30 worn
 * casters keep exact 9.166 staging. Avatar
 * impostors, far proxy, HUD pass 3 untouched.
 *
 * Counters only in clean code; surfaced in the dev
 * Feature checks. lastExactSubmissions is the
 * denominator: caster face/group submissions that
 * still took the exact path with the toggle on. */
public final class Perf9167 {
    private Perf9167() {
    }

    /* Pure seam: may this caster face/group skip
     * texture/colour/UV/material state? Only in
     * the caster pass, toggle on, pass 1, cutoff
     * -1 (no discard reads the texel), not
     * placeholder-suppressed (that path must bind
     * to re-request the texture, then draw
     * nothing) and not live media (its frame bind
     * drives the surface). */
    public static boolean depthOnly9167(
            boolean shadowCasterPass, boolean enabled,
            int pass, float cutoff, boolean autoMask,
            boolean suppressPlaceholder,
            boolean liveMedia) {
        return shadowCasterPass && enabled
                && pass == 1 && cutoff < 0.0f
                && !autoMask && !suppressPlaceholder
                && !liveMedia;
    }

    /* Pure seam: whole-prim merged caster. solid
     * is the caller's solidOpaqueFaces proof;
     * noCullOff means no face needs cull disabled
     * (mixed double-sided would add backface depth
     * 9.166 culled). */
    public static boolean mergedCaster9167(
            boolean shadowCasterPass, boolean enabled,
            int pass, boolean rigged, boolean flexi,
            boolean textureAnimOn, boolean multiFace,
            boolean solid, boolean noCullOff) {
        return shadowCasterPass && enabled
                && pass == 1 && !rigged && !flexi
                && !textureAnimOn && multiFace
                && solid && noCullOff;
    }

    /* Fragment mode for a cutoff -1 caster
     * (terrain / avatar body): 6 with the toggle
     * on, exact 9.166 mode 5 with it off, classic
     * 0 outside the caster pass. */
    public static int casterMode9167(
            boolean shadowCasterPass, boolean enabled) {
        if (!shadowCasterPass) {
            return 0;
        }
        return enabled ? 6 : 5;
    }

    /* ---- counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameMergedPrims;
    private static long frameMergedFaces;
    private static long frameDepthOnly;
    private static long frameExact;
    public static volatile long lastMergedPrims9167;
    public static volatile long lastMergedFaces9167;
    public static volatile long lastDepthOnly9167;
    public static volatile long lastExact9167;
    public static volatile long totalMergedPrims9167;
    public static volatile long totalMergedFaces9167;
    public static volatile long totalDepthOnly9167;
    public static volatile long totalExact9167;

    public static void beginShadowFrame9167() {
        lastMergedPrims9167 = frameMergedPrims;
        lastMergedFaces9167 = frameMergedFaces;
        lastDepthOnly9167 = frameDepthOnly;
        lastExact9167 = frameExact;
        frameMergedPrims = 0;
        frameMergedFaces = 0;
        frameDepthOnly = 0;
        frameExact = 0;
    }

    public static void noteMerged9167(int faces) {
        frameMergedPrims++;
        frameMergedFaces += faces;
        totalMergedPrims9167++;
        totalMergedFaces9167 += faces;
    }

    public static void noteDepthOnly9167() {
        frameDepthOnly++;
        totalDepthOnly9167++;
    }

    public static void noteExact9167() {
        frameExact++;
        totalExact9167++;
    }

    /* Dev-scan summary (called only from the dev
     * Feature checks; clean UI never shows it). */
    public static String summary9167() {
        return "enabled="
                + (Perf9166.enabled9166() ? 1 : 0)
                + " lastMergedPrims="
                + lastMergedPrims9167
                + " lastMergedFaces="
                + lastMergedFaces9167
                + " lastDepthOnlySubmissions="
                + lastDepthOnly9167
                + " lastExactSubmissions="
                + lastExact9167
                + " totalMergedPrims="
                + totalMergedPrims9167
                + " totalMergedFaces="
                + totalMergedFaces9167
                + " totalDepthOnlySubmissions="
                + totalDepthOnly9167
                + " totalExactSubmissions="
                + totalExact9167;
    }
}
