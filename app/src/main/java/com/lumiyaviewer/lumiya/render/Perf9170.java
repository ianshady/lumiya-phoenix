package com.lumiyaviewer.lumiya.render;

/* BUILD 9.170: glow-pass + avatar remaining-cost
 * attack.
 *
 * Evidence (Nessa's 9.169-dev scans): glow session
 * avg 4.452 ms, final interval at 50% render scale
 * glow 5.28 ms (far above the earlier ~1.2 ms),
 * avatar 6.43 ms interval / 4.55-6.67 ms with 2-3
 * full avatars, glow strength 3 (High). Fast opaque
 * draw helped (opaque 3.95 ON vs 5.08 OFF); shadows
 * were off, so this round is glow + avatar.
 *
 * Audit convictions:
 * (1) The glow-source pass redrew every opaque face
 * of any prim carrying one glow face. Classification
 * has no glow term outside the tint-alpha-0
 * exception, so a non-glow face classified pass 1,
 * staged uGlow 0 and drew full geometry at full
 * render resolution into the source FBO, writing
 * vec4(0,0,0,1) additively -- exactly zero RGB.
 * A mesh garment with one glowing trim face paid
 * its whole face list, vertex and fragment cost
 * included, for nothing. Mode 4 in the opaque
 * fragment shaders reads vBaseColor (vColor),
 * texel (diffuse bind + UV matrix), uGlow,
 * uAlphaCutoff and useTexture only, so glow faces
 * also paid the full applyFaceMaterial walk
 * (legacy-emissive, alpha floor, dynamic pair,
 * fullbright) to stage values mode 4 never reads.
 * (2) Non-rigged worn glow prims drew in pass 3
 * through the blended program, whose mode 4 is an
 * unconditional discard (alpha pool never glows,
 * Firestorm parity): the whole redraw, attachment
 * matrix included, submitted geometry that could
 * not write a pixel. Skipping it preserves the
 * exact current halo; making it emit would change
 * the look and is not this build.
 * (3) Avatar classic staging restaged per face when
 * material records differed by identity. With
 * Materials shading OFF (the default) records are
 * retained for classification, and
 * applyFaceMaterial's classic arm stages exactly
 * legacy-emissive, alpha floor (pass-fixed),
 * dynamic pair (frame-fixed), fullbright-staged,
 * glow-staged, uMatMode 0 and the cutoff -- no map
 * binds. Consecutive faces whose records differ
 * but whose staged outcome is identical (the mesh
 * clothing case) paid the full walk for staged-
 * cache hits. The 9.168/9.169 repeat skips keyed
 * record identity and missed them.
 * (4) Rigged blended pass 2 reclassified every face
 * of a blended prim although pass 1 of the same
 * frame had just computed each face's mask; only
 * an async texture-verdict landing between the
 * passes can differ (the same one-frame transition
 * 9.168's prim-level pass-2 skip already accepts).
 * (5) drawParts uploaded the 133-matrix joint
 * palette and lighting (glPrepare) even when every
 * system-body part was hidden by a mesh body --
 * no part drew, worn linksets stage their own
 * programs, and the setCurPrimProgram(null) after
 * the parts loop already forces the next bind.
 *
 * Changes, all behind Fast glow and avatar draw
 * (gl_fast_glow_avatar_draw, default ON, 3D
 * performance -> Scene detail, live; OFF is the
 * exact 9.169 submission):
 * - Non-glow faces skip the glow source entirely
 *   (face loops in DrawFast20/DrawRigged30, guard
 *   in DrawFaceFast20). Glow faces, order, binds
 *   and the halo are unchanged; skipped faces were
 *   already bound/requested by the scene passes.
 * - Glow faces stage cheap: uMatMode 4 + clamped
 *   TE glow + the exact cutoff applyFaceMaterial
 *   would stage, through the staged cache on
 *   passes 1/2. Pass 3 never reaches it (discard
 *   skip below), so the 9.29 HUD fence is
 *   untouched.
 * - Pass-3 glow submissions skip (non-rigged worn
 *   prims at the attachment walk, faces at the
 *   DrawFaceFast20 guard for the CAV rigid
 *   fallback): mode 4 discards there today.
 * - Classic-outcome staging skip in
 *   DrawFaceFast20 and DrawRigged30, keyed on the
 *   staged outcome (legacy/cutoff/fullbright-
 *   staged/glow-staged), classic arm only, never
 *   glow/shadow/pass 3. Materials ON with a record
 *   stages in full exactly as before.
 * - Rigged pass-2 mask reuse: pass 1 records each
 *   rigged face's mask (frame-keyed prim scratch);
 *   pass 2 skips faces recorded non-blended,
 *   OR-ing the recorded mask so return values are
 *   exact. Alpha ordering and the rigged LEQUAL
 *   scope are untouched.
 * - System-body prepare skip when no part is
 *   visible (GL20 only; ES1 exact).
 *
 * Deliberately NOT changed: glow blur/composite
 * resolution or gain (halo look), classification
 * rules, alpha ordering, skinning math and joint
 * uploads for drawn parts, impostors (pure
 * 9.144), far proxy (default OFF), batching,
 * shadow culling/cheap casters, Fast avatar/opaque
 * draw, texture binds for drawn faces.
 *
 * Counters only in clean code; surfaced in the dev
 * Feature checks as check=glowAvatar9170. */
public final class Perf9170 {
    private Perf9170() {
    }

    public static boolean enabled9170() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .fastGlowAvatarDrawEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure seam: may a face skip the glow source?
     * Only toggle on, glow-source pass, and TE glow
     * not positive (mode 4 would stage uGlow 0 and
     * add exactly zero RGB). */
    public static boolean glowFaceSkip9170(
            boolean enabled, boolean glowSourcePass,
            float glow) {
        return enabled && glowSourcePass
                && !(glow > 0.0f);
    }

    /* Pure seam: may a glow face stage only mode 4
     * + glow + cutoff? Passes 1/2 only; pass 3 is
     * the discard skip, never cheap staging, so no
     * cache is consulted on the HUD-fence pass. */
    public static boolean glowCheap9170(
            boolean enabled, boolean glowSourcePass,
            int pass) {
        return enabled && glowSourcePass
                && (pass == 1 || pass == 2);
    }

    /* Pure seam: may a pass-3 glow submission skip
     * outright? The blended program's mode 4
     * discards unconditionally, so it writes
     * nothing today. */
    public static boolean glowDiscardSkip9170(
            boolean enabled, boolean glowSourcePass,
            int pass) {
        return enabled && glowSourcePass && pass == 3;
    }

    /* Pure seam: may a face skip applyFaceMaterial
     * as a classic-outcome repeat? Classic arm only
     * (caller decides), identical staged outcome,
     * passes 1/2, never glow/shadow (their arms
     * stage different modes). */
    public static boolean classicOutcomeSkip9170(
            boolean enabled, int pass,
            boolean glowSourcePass,
            boolean shadowCasterPass,
            boolean classicArm, boolean sameOutcome) {
        return enabled && (pass == 1 || pass == 2)
                && !glowSourcePass && !shadowCasterPass
                && classicArm && sameOutcome;
    }

    /* Pure seam: may rigged pass 2 skip this face
     * on its pass-1 mask? Only a recorded mask
     * (>= 0; -1 = not recorded, never skip) with
     * no blended bit, scene passes only. */
    public static boolean pass2MaskReuse9170(
            boolean enabled, int pass,
            boolean glowSourcePass,
            boolean shadowCasterPass,
            int recordedMask) {
        return enabled && pass == 2
                && !glowSourcePass && !shadowCasterPass
                && recordedMask >= 0
                && (recordedMask & 2) == 0;
    }

    /* Pure seam: may drawParts skip the system-body
     * palette/lighting upload? Only when no part
     * will draw, GL20 only (ES1 prepare also resets
     * the texture matrix and stays exact). */
    public static boolean bodyPrepareSkip9170(
            boolean enabled, boolean hasGL20,
            boolean anyVisiblePart) {
        return enabled && hasGL20 && !anyVisiblePart;
    }

    /* ---- counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameGlowNonGlowSkipped;
    private static long frameGlowCheapStaged;
    private static long frameGlowPass3PrimsSkipped;
    private static long frameGlowPass3FacesSkipped;
    private static long frameClassicOutcomeSkipped;
    private static long framePass2MaskReused;
    private static long frameBodyPrepareSkipped;
    public static volatile long
            lastGlowNonGlowSkipped9170;
    public static volatile long lastGlowCheapStaged9170;
    public static volatile long
            lastGlowPass3PrimsSkipped9170;
    public static volatile long
            lastGlowPass3FacesSkipped9170;
    public static volatile long
            lastClassicOutcomeSkipped9170;
    public static volatile long lastPass2MaskReused9170;
    public static volatile long
            lastBodyPrepareSkipped9170;
    public static volatile long
            totalGlowNonGlowSkipped9170;
    public static volatile long totalGlowCheapStaged9170;
    public static volatile long
            totalGlowPass3PrimsSkipped9170;
    public static volatile long
            totalGlowPass3FacesSkipped9170;
    public static volatile long
            totalClassicOutcomeSkipped9170;
    public static volatile long totalPass2MaskReused9170;
    public static volatile long
            totalBodyPrepareSkipped9170;

    public static void beginFrame9170() {
        lastGlowNonGlowSkipped9170 =
                frameGlowNonGlowSkipped;
        lastGlowCheapStaged9170 = frameGlowCheapStaged;
        lastGlowPass3PrimsSkipped9170 =
                frameGlowPass3PrimsSkipped;
        lastGlowPass3FacesSkipped9170 =
                frameGlowPass3FacesSkipped;
        lastClassicOutcomeSkipped9170 =
                frameClassicOutcomeSkipped;
        lastPass2MaskReused9170 = framePass2MaskReused;
        lastBodyPrepareSkipped9170 =
                frameBodyPrepareSkipped;
        frameGlowNonGlowSkipped = 0;
        frameGlowCheapStaged = 0;
        frameGlowPass3PrimsSkipped = 0;
        frameGlowPass3FacesSkipped = 0;
        frameClassicOutcomeSkipped = 0;
        framePass2MaskReused = 0;
        frameBodyPrepareSkipped = 0;
    }

    public static void noteGlowNonGlowSkipped9170() {
        frameGlowNonGlowSkipped++;
        totalGlowNonGlowSkipped9170++;
    }

    public static void noteGlowCheapStaged9170() {
        frameGlowCheapStaged++;
        totalGlowCheapStaged9170++;
    }

    public static void noteGlowPass3PrimSkipped9170() {
        frameGlowPass3PrimsSkipped++;
        totalGlowPass3PrimsSkipped9170++;
    }

    public static void noteGlowPass3FaceSkipped9170() {
        frameGlowPass3FacesSkipped++;
        totalGlowPass3FacesSkipped9170++;
    }

    public static void noteClassicOutcomeSkipped9170() {
        frameClassicOutcomeSkipped++;
        totalClassicOutcomeSkipped9170++;
    }

    public static void notePass2MaskReused9170() {
        framePass2MaskReused++;
        totalPass2MaskReused9170++;
    }

    public static void noteBodyPrepareSkipped9170() {
        frameBodyPrepareSkipped++;
        totalBodyPrepareSkipped9170++;
    }

    /* Dev-scan summary (called only from the dev
     * Feature checks; clean UI never shows it). */
    public static String summary9170() {
        return "enabled=" + (enabled9170() ? 1 : 0)
                + " lastGlowNonGlowSkipped="
                + lastGlowNonGlowSkipped9170
                + " lastGlowCheapStaged="
                + lastGlowCheapStaged9170
                + " lastGlowPass3PrimsSkipped="
                + lastGlowPass3PrimsSkipped9170
                + " lastGlowPass3FacesSkipped="
                + lastGlowPass3FacesSkipped9170
                + " lastClassicOutcomeSkipped="
                + lastClassicOutcomeSkipped9170
                + " lastPass2MaskReused="
                + lastPass2MaskReused9170
                + " lastBodyPrepareSkipped="
                + lastBodyPrepareSkipped9170
                + " totalGlowNonGlowSkipped="
                + totalGlowNonGlowSkipped9170
                + " totalGlowCheapStaged="
                + totalGlowCheapStaged9170
                + " totalGlowPass3PrimsSkipped="
                + totalGlowPass3PrimsSkipped9170
                + " totalGlowPass3FacesSkipped="
                + totalGlowPass3FacesSkipped9170
                + " totalClassicOutcomeSkipped="
                + totalClassicOutcomeSkipped9170
                + " totalPass2MaskReused="
                + totalPass2MaskReused9170
                + " totalBodyPrepareSkipped="
                + totalBodyPrepareSkipped9170;
    }
}
