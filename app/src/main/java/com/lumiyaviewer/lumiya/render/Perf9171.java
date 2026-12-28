package com.lumiyaviewer.lumiya.render;

/* BUILD 9.171: avatar submission remaining-cost
 * attack (folded into the settings tidy build).
 *
 * Evidence: avatar pass ~5-6.4 ms interval with
 * 2-3 full avatars in recent scans; Fast avatar
 * draw (9.168) and Fast glow/avatar (9.170) already
 * removed the convicted per-face staging waste.
 *
 * Audit conviction (the one safe repeat left):
 * DrawableAvatar.glPrepare restaged the avatar
 * program's frame-fixed state for EVERY avatar
 * drawParts call -- scene pass, shadow caster,
 * glow and every impostor capture repeat it:
 * sTexture=0, uObjCoordScale=(1,1,1,1) and the
 * whole SetupLighting walk (windlight diffuse/
 * ambient, sun/moon direction, dynamic-light
 * arrays, shadow uniforms). Those values are
 * fixed for a given (frame, shadow-caster, glow,
 * underwater, windlight preset, light count,
 * shadow-enabled) combination: LightingPass.
 * prepare collects lights once per frame before
 * the scene passes, prim programs are different
 * programs and never write the avatar program's
 * lighting uniforms, and the only other avatar-
 * program user (animated linkset data) writes
 * texture-enabled/world/vColor/joint state, never
 * sTexture, uObjCoordScale or lighting. The
 * per-avatar values (MVP, material mode, cutoff,
 * 133-matrix joint palette) still upload on every
 * call, exactly as 9.170.
 *
 * Deliberately NOT touched: impostor capture/
 * billboard rendering (pure 9.144, no guard/
 * token/budget machinery), capture GL state
 * queries and billboard cull query (driver state
 * reads, not convicted; replacing them risks the
 * save/restore history), attachment partition
 * root-walks (caching risks stale control-avatar
 * classification), skinning math, joint uploads
 * for drawn parts, alpha ordering, HUD pass 3.
 *
 * Behind Fast avatar and impostor draw
 * (gl_fast_avatar_impostor_draw, default ON,
 * Graphics and performance -> Performance
 * optimisations, live; OFF is the exact 9.170
 * submission). Counters surfaced in the dev
 * Feature checks as check=avatarImpostor9171. */
public final class Perf9171 {
    private Perf9171() {
    }

    public static boolean enabled9171() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .fastAvatarImpostorDrawEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure seam: may glPrepare skip restaging the
     * frame-fixed avatar-program state? Only when
     * the toggle is on and a previous glPrepare in
     * this exact frame/pass combination already
     * staged identical values. Any key difference
     * restages (fail-open). */
    public static boolean lightingRepeat9171(
            boolean enabled, boolean sameContext,
            boolean sameFrame, boolean sameShadowCaster,
            boolean sameGlow, boolean sameUnderWater,
            boolean samePreset, boolean sameLightCount,
            boolean sameShadowEnabled) {
        return enabled && sameContext && sameFrame
                && sameShadowCaster && sameGlow
                && sameUnderWater && samePreset
                && sameLightCount && sameShadowEnabled;
    }

    /* Staged-state key (render thread only). */
    private static Object stagedContext9171;
    private static int stagedFrame9171 = -1;
    private static boolean stagedShadowCaster9171;
    private static boolean stagedGlow9171;
    private static boolean stagedUnderWater9171;
    private static Object stagedPreset9171;
    private static int stagedLightCount9171 = -1;
    private static boolean stagedShadowEnabled9171;

    /* Returns true when the caller may skip
     * sTexture/uObjCoordScale/SetupLighting; records
     * the key either way so the next identical call
     * can skip. Toggle off never skips and clears
     * the key, so OFF is exact 9.170 and turning
     * back on restages once. */
    public static boolean lightingStaged9171(
            RenderContext rc) {
        if (rc == null || !enabled9171()) {
            stagedContext9171 = null;
            stagedFrame9171 = -1;
            return false;
        }
        Object preset = null;
        try {
            preset = rc.getWindlightPreset();
        } catch (Throwable ignored) {
        }
        boolean repeat = lightingRepeat9171(true,
                stagedContext9171 == rc,
                stagedFrame9171 == rc.frameCount,
                stagedShadowCaster9171
                        == rc.shadowCasterPass,
                stagedGlow9171 == rc.glowSourcePass,
                stagedUnderWater9171 == rc.underWater,
                stagedPreset9171 == preset,
                stagedLightCount9171 == rc.lightCount,
                stagedShadowEnabled9171
                        == rc.shadowEnabledThisFrame);
        stagedContext9171 = rc;
        stagedFrame9171 = rc.frameCount;
        stagedShadowCaster9171 = rc.shadowCasterPass;
        stagedGlow9171 = rc.glowSourcePass;
        stagedUnderWater9171 = rc.underWater;
        stagedPreset9171 = preset;
        stagedLightCount9171 = rc.lightCount;
        stagedShadowEnabled9171 =
                rc.shadowEnabledThisFrame;
        if (repeat) {
            noteLightingSkipped9171();
        } else {
            noteLightingStaged9171();
        }
        return repeat;
    }

    public static void resetForTest9171() {
        stagedContext9171 = null;
        stagedFrame9171 = -1;
        frameLightingStaged = 0;
        frameLightingSkipped = 0;
        lastLightingStaged9171 = 0;
        lastLightingSkipped9171 = 0;
        totalLightingStaged9171 = 0;
        totalLightingSkipped9171 = 0;
    }

    /* ---- counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameLightingStaged;
    private static long frameLightingSkipped;
    public static volatile long lastLightingStaged9171;
    public static volatile long
            lastLightingSkipped9171;
    public static volatile long totalLightingStaged9171;
    public static volatile long
            totalLightingSkipped9171;

    public static void beginFrame9171() {
        lastLightingStaged9171 = frameLightingStaged;
        lastLightingSkipped9171 = frameLightingSkipped;
        frameLightingStaged = 0;
        frameLightingSkipped = 0;
    }

    public static void noteLightingStaged9171() {
        frameLightingStaged++;
        totalLightingStaged9171++;
    }

    public static void noteLightingSkipped9171() {
        frameLightingSkipped++;
        totalLightingSkipped9171++;
    }

    public static String summary9171() {
        return "enabled=" + (enabled9171() ? 1 : 0)
                + " lastLightingStaged="
                + lastLightingStaged9171
                + " lastLightingSkipped="
                + lastLightingSkipped9171
                + " totalLightingStaged="
                + totalLightingStaged9171
                + " totalLightingSkipped="
                + totalLightingSkipped9171;
    }
}
