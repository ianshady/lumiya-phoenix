package com.lumiyaviewer.lumiya.render;

/* BUILD 9.168: avatar-pass CPU submission attack.
 *
 * Evidence (Nessa's 9.167-dev Dacham scan): shadows
 * on, 100% scale, avatar cap 3, ONE full avatar,
 * impostors not engaged -- pass timing CPU
 * submission shadow 5.09 ms, opaque 4.72, avatar
 * 3.62, glow 0.90, alpha 0.64. The avatar stamp
 * (Perf9166 PASS_AVATAR9166) wraps only
 * DrawableAvatar.Draw per avatar in both scene
 * branches: system body parts + worn linksets
 * (rigged ordinary/CAV two-pass, non-rigged
 * two-pass). Shadow casters are inside the shadow
 * stamp, not this one. 3.62 ms for one avatar
 * scales straight into crowds.
 *
 * Audit of what that one avatar paid in 9.167:
 * (1) Dynamic-lighting restage per face. The
 * staged-material cache (9.112) only cached the
 * count-0 / shadow-off dynamic state; with
 * shadows on (or any local light) EVERY drawn
 * face -- rigged-30 worn faces via
 * applyFaceMaterial, plus every DrawRigged30
 * entry -- restaged uLightCount, the light
 * arrays, uShadowEnabled/Map/Texel and the
 * 16-float uShadowMatrix, although
 * LightingPass.prepare sets all of those values
 * once per frame (initAllPrimPrograms then
 * invalidates the staged cache in both scene
 * branches, so no stale pair can cross a
 * prepare). Rigged-30 faces have no classic-
 * staging skip either, so a mesh body paid the
 * full restage on every face.
 * (2) Blended pass-2 re-walk of every worn prim.
 * If any rigged / CAV / non-rigged worn prim
 * reported a blended face in pass 1, pass 2
 * re-walked ALL of them -- per-prim entry
 * staging, matrix uploads, per-face
 * classification, and for CAV prims
 * runAnimations + program setup -- although
 * pass 1 had already computed each prim's face
 * mask and most prims have no blended face.
 * (3) Rigged-30 material restage per face:
 * consecutive faces with the identical material
 * record (or both classic) and identical
 * fullbright/glow/legacy-emissive staged the
 * same ~15 uniforms through the staged cache
 * (glUniform skipped on hits, but the full
 * applyFaceMaterial walk + map-bind lookups
 * still ran per face).
 *
 * Changes, all behind Fast avatar draw
 * (gl_fast_avatar_draw, default ON, 3D
 * performance -> Scene detail, live; OFF is the
 * exact 9.167 submission):
 * - stageDynamic9168 caches the exact
 *   (lightCount, shadow) pair in the staged
 *   cache (program+frame keyed as before); a
 *   repeat face skips the restage. The old
 *   stageDynamic keeps its exact 9.167 contract
 *   and keeps the pair record coherent, so a
 *   mid-frame toggle flip cannot serve a stale
 *   pair. Pass 3 / HUD / highlight never consult
 *   the cache (9.29 fence untouched). This also
 *   cuts the opaque/alpha passes, which paid
 *   the same per-face restage with shadows on.
 * - Pass-2 skip: DrawableAttachments records
 *   each worn prim's pass-1 mask and pass 2
 *   walks only prims that reported a blended
 *   face (pass2Skip9168). Order of the walked
 *   prims is unchanged (same pass2Order), alpha
 *   ordering untouched, rigged blended LEQUAL
 *   scope untouched. A texture verdict flipping
 *   between pass 1 and pass 2 of the same frame
 *   now lands next frame instead of this one --
 *   one frame on an async transition, never a
 *   missing face. Prims pass 1 did not walk
 *   (sentinel -1) are never skipped.
 * - Rigged-30 repeat staging skip: consecutive
 *   faces in one prim/pass with the identical
 *   material record object (or both classic)
 *   and identical fullbright/glow/legacy-
 *   emissive skip applyFaceMaterial; the staged
 *   values and map binds are already in the
 *   program (bind cache already skipped the
 *   rebind for the same holder this frame).
 *   Pass 3 never skips.
 *
 * Deliberately NOT changed: skinning math, joint
 * palette uploads, impostor behaviour (pure
 * 9.144), alpha ordering, classification,
 * control-avatar partition (recomputed per Draw;
 * caching it risks a stale dead CAV), cull-state
 * glIsEnabled queries (double-sided faces only;
 * tracking cull state across glow/HUD passes is
 * its own risk), system-body joint-matrix
 * upload (animation). GL20 rigged faces already
 * had the classic-staging skip (DrawFaceFast20)
 * and gain from the dynamic cache + pass-2 skip;
 * no GL30-only path is required.
 *
 * Counters only in clean code; surfaced in the
 * dev Feature checks as check=avatarPass9168.
 * lastDynamicSaved is the denominator proof:
 * faces/entries that would have restaged the
 * full dynamic state in 9.167. */
public final class Perf9168 {
    private Perf9168() {
    }

    public static boolean enabled9168() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .fastAvatarDrawEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure seam: may pass 2 skip this worn prim?
     * Only toggle on, pass 1 actually walked it
     * (flags >= 0; -1 = not walked, never skip),
     * and it reported no blended face. */
    public static boolean pass2Skip9168(
            boolean enabled, int pass1Flags) {
        return enabled && pass1Flags >= 0
                && (pass1Flags & 2) == 0;
    }

    /* Pure seam: may a rigged-30 face skip
     * applyFaceMaterial as an identical repeat of
     * the previous face in the same prim/pass?
     * Pass 3 (HUD fence) never skips; the caller
     * keys identity of the material record plus
     * fullbright/glow/legacy-emissive. */
    public static boolean riggedStagingSkip9168(
            boolean enabled, int pass,
            boolean sameRecord, boolean sameState) {
        return enabled && (pass == 1 || pass == 2)
                && sameRecord && sameState;
    }

    /* ---- counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameDynamicSaved;
    private static long frameDynamicStaged;
    private static long framePass2Skipped;
    private static long framePass2Walked;
    private static long frameRiggedStagingSkipped;
    public static volatile long lastDynamicSaved9168;
    public static volatile long lastDynamicStaged9168;
    public static volatile long lastPass2Skipped9168;
    public static volatile long lastPass2Walked9168;
    public static volatile long
            lastRiggedStagingSkipped9168;
    public static volatile long totalDynamicSaved9168;
    public static volatile long totalDynamicStaged9168;
    public static volatile long totalPass2Skipped9168;
    public static volatile long totalPass2Walked9168;
    public static volatile long
            totalRiggedStagingSkipped9168;

    public static void beginFrame9168() {
        lastDynamicSaved9168 = frameDynamicSaved;
        lastDynamicStaged9168 = frameDynamicStaged;
        lastPass2Skipped9168 = framePass2Skipped;
        lastPass2Walked9168 = framePass2Walked;
        lastRiggedStagingSkipped9168 =
                frameRiggedStagingSkipped;
        frameDynamicSaved = 0;
        frameDynamicStaged = 0;
        framePass2Skipped = 0;
        framePass2Walked = 0;
        frameRiggedStagingSkipped = 0;
    }

    public static void noteDynamicSaved9168() {
        frameDynamicSaved++;
        totalDynamicSaved9168++;
    }

    public static void noteDynamicStaged9168() {
        frameDynamicStaged++;
        totalDynamicStaged9168++;
    }

    public static void notePass2Skipped9168() {
        framePass2Skipped++;
        totalPass2Skipped9168++;
    }

    public static void notePass2Walked9168() {
        framePass2Walked++;
        totalPass2Walked9168++;
    }

    public static void noteRiggedStagingSkipped9168() {
        frameRiggedStagingSkipped++;
        totalRiggedStagingSkipped9168++;
    }

    /* Dev-scan summary (called only from the dev
     * Feature checks; clean UI never shows it). */
    public static String summary9168() {
        return "enabled=" + (enabled9168() ? 1 : 0)
                + " lastDynamicSaved="
                + lastDynamicSaved9168
                + " lastDynamicStaged="
                + lastDynamicStaged9168
                + " lastPass2SkippedPrims="
                + lastPass2Skipped9168
                + " lastPass2WalkedPrims="
                + lastPass2Walked9168
                + " lastRiggedStagingSkippedFaces="
                + lastRiggedStagingSkipped9168
                + " totalDynamicSaved="
                + totalDynamicSaved9168
                + " totalPass2SkippedPrims="
                + totalPass2Skipped9168
                + " totalRiggedStagingSkippedFaces="
                + totalRiggedStagingSkipped9168;
    }
}
