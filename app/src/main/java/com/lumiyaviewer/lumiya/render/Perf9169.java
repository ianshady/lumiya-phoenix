package com.lumiyaviewer.lumiya.render;

/* BUILD 9.169: opaque-pass + shadow exact/masked
 * staging attack.
 *
 * Evidence (Nessa's 9.168-dev scan ranking, CPU
 * submission): shadow 6.392 ms, opaque 5.669,
 * avatar 3.496, glow 1.2, alpha 0.899. Fast avatar
 * draw worked (avatar interval ~4.25 ms ON vs
 * 5.02 OFF); opaque and shadow are now the top
 * two. Shadow exact/masked submissions were still
 * ~39% of caster submissions after 9.167 cheap
 * casters.
 *
 * Audit of what those passes still paid in 9.168:
 * (1) Masked casters staged in full. A caster face
 * or batch group with a cutoff >= 0 (auto-mask
 * 0.33 or a MASK classification cutoff), a
 * placeholder-suppressed face, or a live-media
 * face took the exact path: vColor, diffuse bind,
 * UV matrix, then the full applyFaceMaterial walk
 * (legacy-emissive, alpha floor, dynamic-lighting
 * pair, fullbright, glow) to reach the caster arm
 * that stages only uMatMode 5 + cutoff. Mode 5 in
 * all four prim fragment shaders reads exactly
 * vLightColor.a (tint alpha), texel.a (diffuse
 * bind + UV matrix), useTexture and uAlphaCutoff
 * -- nothing else applyFaceMaterial stages. The
 * skipped uniforms keep their previous values in
 * the program, mode 5 never reads them, and the
 * staged-material cache entries for them still
 * describe the program truthfully (the same
 * argument 9.167 depth-only staging relies on),
 * so the next exact/opaque face restages exactly
 * what it needs. Bind order is preserved, so a
 * suppressed face still re-requests its texture
 * and draws nothing, and a live-media face still
 * binds its media frame and cuts by its alpha:
 * alpha-cut shadows stay shaped.
 * (2) Material faces restaged per face. The
 * per-DrawFast20 classic-staging cache only ever
 * skipped matDraw == null faces. A prim carrying
 * material records (retained for classification
 * even with Materials shading OFF, the default)
 * paid the full applyFaceMaterial walk on every
 * face and every batch group, including
 * consecutive faces with the identical record
 * object and identical auto-mask/fullbright/glow/
 * legacy-emissive, whose staged values and map
 * binds are already in the program. This is the
 * DrawFaceFast20 twin of 9.168's rigged-30
 * repeat-staging skip.
 * (3) Batch-group verification reclassified every
 * grouped face every frame in every pass that
 * batches (opaque, shadow, alpha scheduling):
 * getFaceRenderMask + isAutoMaskFace +
 * suppress/live-media checks per face, although
 * grouped faces share constructor state (colour,
 * glow, fullbright, field-identical material,
 * equal texture params) by the batch plan's own
 * construction. The only per-face inputs left are
 * the holder verdict fields; when those match the
 * group head's, classification, auto-mask,
 * suppression and live-media answers are the
 * head's by construction. Map-loaded agreement is
 * still checked per face.
 *
 * Changes, all behind Fast opaque draw
 * (gl_fast_opaque_draw, default OFF since 9.179, 3D performance
 * -> Scene detail, live; OFF is the exact 9.168
 * submission). The shadow pieces additionally
 * require Shadow culling on, so turning that off
 * keeps the exact older caster submission:
 * - Masked-caster cheap staging: stage only
 *   uMatMode 5 + the exact cutoff applyFaceMaterial
 *   would have staged (auto-mask 0.33, else the
 *   MASK classification cutoff), through the
 *   staged cache. vColor/bind/UV/cull wrap and
 *   draw order are unchanged.
 * - Repeat material-staging skip in
 *   DrawFaceFast20 and stageGroupStateFast20,
 *   keyed on record identity (null classic
 *   included) + auto-mask/fullbright/glow/legacy,
 *   reset at every DrawFast20 entry and
 *   invalidated by depth-only/masked staging.
 *   Pass 3 never skips (uniformCacheEnabled gate,
 *   9.29 HUD fence).
 * - Batch verification verdict reuse
 *   (DrawableFaceTexture.sameVerdictAs9169).
 *
 * Deliberately NOT changed: classification rules,
 * alpha ordering, batch grouping/fallback,
 * impostors (pure 9.144), far proxy (default
 * OFF), rigged-30 casters (exact staging kept,
 * as 9.167), DrawFace (highlight/ES1/pass-3)
 * staging, texture binds (holder-identity skip
 * kept; same-params bind skipping would fight
 * refresh-epoch and suppression semantics),
 * vertex/fragment cost and draw counts.
 *
 * Counters only in clean code; surfaced in the dev
 * Feature checks as check=opaquePass9169.
 * lastVerifyClassified is the denominator for
 * verification reuse; Perf9167
 * lastExactSubmissions should fall by roughly
 * lastMaskedCheap. */
public final class Perf9169 {
    private Perf9169() {
    }

    public static boolean enabled9169() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .fastOpaqueDrawEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure seam: may this caster face/group stage
     * only uMatMode 5 + cutoff? Only toggle on,
     * Shadow culling on (OFF keeps the exact older
     * caster), caster pass, pass 1, and a real
     * cutoff to stage. Cutoff -1 faces are 9.167
     * depth-only or exact-suppressed/media and
     * never take this path. */
    public static boolean maskedCaster9169(
            boolean enabled, boolean shadowCulling,
            boolean shadowCasterPass, int pass,
            float cutoff) {
        return enabled && shadowCulling
                && shadowCasterPass && pass == 1
                && cutoff >= 0.0f;
    }

    /* Pure seam: may a face/group skip
     * applyFaceMaterial as an identical repeat of
     * the previous staging in this DrawFast20?
     * Pass 3 (HUD fence) never skips; in the caster
     * pass Shadow culling must be on. The caller
     * keys record identity plus
     * auto-mask/fullbright/glow/legacy-emissive. */
    public static boolean repeatStagingSkip9169(
            boolean enabled, boolean shadowCasterPass,
            boolean shadowCulling, int pass,
            boolean sameRecord, boolean sameState) {
        return enabled && (pass == 1 || pass == 2)
                && (!shadowCasterPass || shadowCulling)
                && sameRecord && sameState;
    }

    /* Pure seam: may batch verification reuse the
     * group head's classification for this face?
     * Only toggle on, same holder verdicts (the
     * caller also guarantees the batch plan's
     * identical static state), and in the caster
     * pass only with Shadow culling on. */
    public static boolean verifyReuse9169(
            boolean enabled, boolean shadowCasterPass,
            boolean shadowCulling, boolean sameVerdict) {
        return enabled && sameVerdict
                && (!shadowCasterPass || shadowCulling);
    }

    /* ---- counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameMaskedCheap;
    private static long frameRepeatSkipped;
    private static long frameVerifyReused;
    private static long frameVerifyClassified;
    public static volatile long lastMaskedCheap9169;
    public static volatile long lastRepeatSkipped9169;
    public static volatile long lastVerifyReused9169;
    public static volatile long
            lastVerifyClassified9169;
    public static volatile long totalMaskedCheap9169;
    public static volatile long
            totalRepeatSkipped9169;
    public static volatile long totalVerifyReused9169;
    public static volatile long
            totalVerifyClassified9169;

    public static void beginFrame9169() {
        lastMaskedCheap9169 = frameMaskedCheap;
        lastRepeatSkipped9169 = frameRepeatSkipped;
        lastVerifyReused9169 = frameVerifyReused;
        lastVerifyClassified9169 =
                frameVerifyClassified;
        frameMaskedCheap = 0;
        frameRepeatSkipped = 0;
        frameVerifyReused = 0;
        frameVerifyClassified = 0;
    }

    public static void noteMaskedCheap9169() {
        frameMaskedCheap++;
        totalMaskedCheap9169++;
    }

    public static void noteRepeatSkipped9169() {
        frameRepeatSkipped++;
        totalRepeatSkipped9169++;
    }

    public static void noteVerifyReused9169() {
        frameVerifyReused++;
        totalVerifyReused9169++;
    }

    public static void noteVerifyClassified9169() {
        frameVerifyClassified++;
        totalVerifyClassified9169++;
    }

    /* Dev-scan summary (called only from the dev
     * Feature checks; clean UI never shows it). */
    public static String summary9169() {
        return "enabled=" + (enabled9169() ? 1 : 0)
                + " lastMaskedCheap="
                + lastMaskedCheap9169
                + " lastRepeatStagingSkipped="
                + lastRepeatSkipped9169
                + " lastVerifyReused="
                + lastVerifyReused9169
                + " lastVerifyClassified="
                + lastVerifyClassified9169
                + " totalMaskedCheap="
                + totalMaskedCheap9169
                + " totalRepeatStagingSkipped="
                + totalRepeatSkipped9169
                + " totalVerifyReused="
                + totalVerifyReused9169
                + " totalVerifyClassified="
                + totalVerifyClassified9169;
    }
}
