package com.lumiyaviewer.lumiya.render;

/* BUILD 9.166: shadow-pass culling + per-pass CPU
 * submission timing counters.
 *
 * Evidence (Island Treasure scans 2026-12-26): shadows
 * alone cost ~11 FPS, median render +6.4 ms (+42%),
 * draws +650-840/frame. Audit of the 9.165 caster
 * pass (LightingPass.renderShadowMap): casters are
 * the camera draw list culled only by a 56 m sphere
 * around the avatar (9.96), submitted pass 1
 * (opaque + alpha-mask; blended already excluded),
 * plus terrain patches and avatars. Two wastes:
 * (1) draw-call batching is explicitly disabled in
 * the caster pass (DrawBatching.eligible9164), so
 * every face the main pass merged is re-submitted
 * one draw per face into the shadow map;
 * (2) sub-texel casters (diameter under 2 shadow
 * texels) are submitted although their PCF-blurred
 * shadow cannot resolve.
 *
 * Changes, both behind gl_shadow_culling (default
 * ON, 3D performance -> Lighting; OFF is the exact
 * 9.165 caster submission):
 * - batching admitted in the caster pass with the
 *   same grouping/verification as the main pass
 *   (identical state per group, per-group fallback
 *   to per-face; verification now classifies with
 *   shadowCaster=true so authored-hidden
 *   tint-alpha-0 faces still cast nothing);
 * - small-caster cull: known position, radius
 *   under one texel (diameter < 2 texels), centre
 *   beyond the 10 m near exemption. Size/map-size
 *   criteria only -- no per-frame toggling; the
 *   only transition is crossing the exemption
 *   radius, where the shadow in question is a
 *   sub-0.25 m blob 10 m from the avatar.
 * Fail-open: unknown position/radius submits.
 * Nothing here touches the main pass: a culled
 * caster still draws normally, only its shadow is
 * skipped. Avatar/terrain casters unchanged.
 *
 * Per-pass timing: CPU submission time around each
 * pass (System.nanoTime, ~20 stamps/frame, no
 * glFinish -- GPU time is NOT measured and the dev
 * scan labels it as such). Counters only; surfaced
 * in the dev Feature checks, never in clean UI. */
public final class Perf9166 {
    private Perf9166() {
    }

    public static boolean enabled9166() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .shadowCullingEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Caster verdicts. */
    public static final int SUBMIT9166 = 0;
    public static final int CULL_FAR9166 = 1;
    public static final int CULL_SMALL9166 = 2;

    /* Near exemption: casters this close to the
     * shadow centre always cast, however small. */
    public static final float NEAR_EXEMPT9166 = 10.0f;

    /* Pure seam. dist2/radius are the caster centre
     * distance squared from the shadow centre and
     * the object radius (max scale / 2). Unknown
     * position submits (never cull blind, 9.96).
     * The far sphere (56 m + radius) is the 9.96
     * cull, kept in both toggle states; the small
     * cull applies only when enabled. mapSize <= 0
     * (shadows off / unknown) never small-culls. */
    public static int casterVerdict9166(boolean enabled,
            boolean known, float dist2, float radius,
            int mapSize) {
        if (!known || !(dist2 >= 0.0f)) {
            return SUBMIT9166;
        }
        float r = radius > 0.0f ? radius : 1.0f;
        float reach = LightingPass.SHADOW_RADIUS + r;
        if (dist2 > reach * reach) {
            return CULL_FAR9166;
        }
        if (!enabled || mapSize <= 0
                || !(radius > 0.0f)) {
            return SUBMIT9166;
        }
        float texel = (2.0f * LightingPass.SHADOW_RADIUS)
                / mapSize;
        if (radius < texel
                && dist2 > NEAR_EXEMPT9166
                        * NEAR_EXEMPT9166) {
            return CULL_SMALL9166;
        }
        return SUBMIT9166;
    }

    /* Effective shadowCasterPass flag handed to
     * DrawBatching.eligible9164: batching stays
     * excluded from the caster pass unless shadow
     * culling is on. Scene/glow passes unchanged. */
    public static boolean batchShadowFlag9166(
            boolean shadowCasterPass,
            boolean cullingEnabled) {
        return shadowCasterPass && !cullingEnabled;
    }

    /* ---- shadow counters (render-thread written,
     * scan-thread read) ---- */
    private static long frameTested, frameSubmitted;
    private static long frameCulledFar, frameCulledSmall;
    private static long frameTerrain, frameAvatars;
    private static long frameBatchGroups, frameBatchFaces;
    public static volatile long lastTested9166;
    public static volatile long lastSubmitted9166;
    public static volatile long lastCulledFar9166;
    public static volatile long lastCulledSmall9166;
    public static volatile long lastTerrain9166;
    public static volatile long lastAvatars9166;
    public static volatile long lastBatchGroups9166;
    public static volatile long lastBatchFaces9166;
    public static volatile long totalTested9166;
    public static volatile long totalSubmitted9166;
    public static volatile long totalCulledFar9166;
    public static volatile long totalCulledSmall9166;
    public static volatile long totalBatchGroups9166;
    public static volatile long totalBatchFaces9166;
    public static volatile long shadowFrames9166;

    public static void beginShadowFrame9166() {
        lastTested9166 = frameTested;
        lastSubmitted9166 = frameSubmitted;
        lastCulledFar9166 = frameCulledFar;
        lastCulledSmall9166 = frameCulledSmall;
        lastTerrain9166 = frameTerrain;
        lastAvatars9166 = frameAvatars;
        lastBatchGroups9166 = frameBatchGroups;
        lastBatchFaces9166 = frameBatchFaces;
        frameTested = 0;
        frameSubmitted = 0;
        frameCulledFar = 0;
        frameCulledSmall = 0;
        frameTerrain = 0;
        frameAvatars = 0;
        frameBatchGroups = 0;
        frameBatchFaces = 0;
        shadowFrames9166++;
    }

    public static void noteCaster9166(int verdict) {
        frameTested++;
        totalTested9166++;
        if (verdict == SUBMIT9166) {
            frameSubmitted++;
            totalSubmitted9166++;
        } else if (verdict == CULL_FAR9166) {
            frameCulledFar++;
            totalCulledFar9166++;
        } else if (verdict == CULL_SMALL9166) {
            frameCulledSmall++;
            totalCulledSmall9166++;
        }
    }

    public static void noteTerrainCaster9166() {
        frameTerrain++;
    }

    public static void noteAvatarCaster9166() {
        frameAvatars++;
    }

    /* One batched group submitted into the shadow
     * map: faces-1 draws saved vs per-face. */
    public static void noteShadowBatch9166(int faces) {
        frameBatchGroups++;
        frameBatchFaces += faces;
        totalBatchGroups9166++;
        totalBatchFaces9166 += faces;
    }

    /* ---- per-pass CPU submission timing ---- */
    public static final int PASS_SHADOW9166 = 0;
    public static final int PASS_OPAQUE9166 = 1;
    public static final int PASS_TERRAIN9166 = 2;
    public static final int PASS_AVATAR9166 = 3;
    public static final int PASS_SKY9166 = 4;
    public static final int PASS_ALPHA9166 = 5;
    public static final int PASS_GLOW9166 = 6;
    public static final int PASS_HUD9166 = 7;
    public static final int PASS_FXAA9166 = 8;
    public static final int PASS_IMPOSTOR9166 = 9;
    public static final int PASS_COUNT9166 = 10;

    public static final long[] passTotalNs9166 =
            new long[PASS_COUNT9166];
    public static final long[] passCount9166 =
            new long[PASS_COUNT9166];
    public static final long[] passLastNs9166 =
            new long[PASS_COUNT9166];
    public static final long[] passMaxNs9166 =
            new long[PASS_COUNT9166];

    public static long now9166() {
        return System.nanoTime();
    }

    public static void notePass9166(int pass,
            long startNs) {
        if (pass < 0 || pass >= PASS_COUNT9166) {
            return;
        }
        long dt = System.nanoTime() - startNs;
        if (dt < 0) {
            return;
        }
        passTotalNs9166[pass] += dt;
        passCount9166[pass]++;
        /* BUILD 9.176: recent-window FPS counters. */
        Perf9176.notePass9176(pass, dt);
        passLastNs9166[pass] = dt;
        if (dt > passMaxNs9166[pass]) {
            passMaxNs9166[pass] = dt;
        }
    }

    public static double passAvgMs9166(int pass) {
        long n = passCount9166[pass];
        return n == 0 ? 0.0
                : passTotalNs9166[pass] / 1000000.0 / n;
    }

    public static double passLastMs9166(int pass) {
        return passLastNs9166[pass] / 1000000.0;
    }

    public static double passMaxMs9166(int pass) {
        return passMaxNs9166[pass] / 1000000.0;
    }

    /* Dev-scan summaries (called only from the dev
     * Feature checks; clean UI never shows these). */
    public static String summary9166() {
        return "enabled=" + (enabled9166() ? 1 : 0)
                + " frames=" + shadowFrames9166
                + " lastTested=" + lastTested9166
                + " lastSubmitted=" + lastSubmitted9166
                + " lastCulledFar=" + lastCulledFar9166
                + " lastCulledSmall=" + lastCulledSmall9166
                + " lastTerrain=" + lastTerrain9166
                + " lastAvatars=" + lastAvatars9166
                + " lastBatchGroups="
                + lastBatchGroups9166
                + " lastBatchFaces=" + lastBatchFaces9166
                + " lastBatchSaved="
                + (lastBatchFaces9166
                        - lastBatchGroups9166)
                + " totalTested=" + totalTested9166
                + " totalSubmitted=" + totalSubmitted9166
                + " totalCulledSmall="
                + totalCulledSmall9166
                + " totalBatchSaved="
                + (totalBatchFaces9166
                        - totalBatchGroups9166);
    }

    private static final String[] PASS_NAMES9166 = {
        "shadow", "opaque", "terrain", "avatar",
        "sky", "alpha", "glow", "hud", "fxaa",
        "impostorCapture"};

    public static String passTimingSummary9166() {
        StringBuilder sb = new StringBuilder();
        sb.append("cpuSubmissionMs(not GPU, no"
                + " glFinish; media faces draw inside"
                + " opaque/alpha)");
        for (int i = 0; i < PASS_COUNT9166; i++) {
            sb.append(' ').append(PASS_NAMES9166[i])
                    .append("Avg=")
                    .append(String.format(
                            java.util.Locale.US,
                            "%.3f", passAvgMs9166(i)))
                    .append(" last=")
                    .append(String.format(
                            java.util.Locale.US,
                            "%.3f", passLastMs9166(i)))
                    .append(" max=")
                    .append(String.format(
                            java.util.Locale.US,
                            "%.3f", passMaxMs9166(i)))
                    .append(" n=")
                    .append(passCount9166[i]);
        }
        return sb.toString();
    }
}
