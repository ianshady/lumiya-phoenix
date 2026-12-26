package com.lumiyaviewer.lumiya.render;

/* BUILD 9.144: impostor billboard sky transparency
 * + impostor rule order (Nessa on 9.143-dev: the
 * impostor's upper body turns invisible where sky
 * is behind her, sharp horizontal cut exactly at
 * the sky/ground horizon, lower body against the
 * ground renders; rules numbered 1 Close /
 * 3 Middle / 2 Far on the settings page).
 *
 * Carrier convicted from the frame order, both
 * WorldViewRenderer paths: opaque objects pass 1,
 * terrain, avatars (impostor billboard here),
 * THEN sky, then blended pass 2, particles, glow.
 * The sky (WindlightSky) is drawn at far-plane
 * depth (sky matrix z row -1/-1, NDC z = 1.0)
 * with depth func LEQUAL (515) and blending off:
 * it fills exactly the pixels where nothing wrote
 * depth closer than the far plane. Terrain and
 * full avatars write depth, so sky correctly
 * loses below the horizon and behind full
 * avatars. The impostor billboard was the one
 * avatar-pass draw with glDepthMask(false), so
 * where sky was behind it the depth buffer still
 * held the clear value 1.0 and the sky's
 * 1.0 <= 1.0 LEQUAL test passed, painting opaque
 * sky over the billboard -- the horizon cut in
 * the screenshot, upper body only.
 *
 * Fix: the billboard writes depth like every
 * other avatar-pass draw (Firestorm's
 * renderImpostor likewise never disables depth
 * write). The quad fragment shader discards
 * alpha < 0.1, so the transparent surround still
 * writes nothing and sky/blended content shows
 * through it; only the clothed figure's pixels
 * (alpha >= 0.1) record the billboard depth.
 * That also makes later passes occlude correctly
 * behind an impostor (blended glass, particles)
 * instead of blending over her. Snapshot
 * capture, fallback-to-full, never-naked,
 * cadence and resolution rules are untouched.
 *
 * Rules renumbered to page order: Rule 1 Close,
 * Rule 2 Middle (optional), Rule 3 Far. Keys,
 * defaults and band logic unchanged, so stored
 * settings carry over exactly. */
public final class Perf9144 {
    private Perf9144() {
    }

    /* quad.fsh: if (color.a < 0.1) discard. */
    public static final float ALPHA_DISCARD9144 =
            0.1f;
    /* Sky NDC depth and the depth clear value. */
    public static final float SKY_DEPTH9144 = 1.0f;
    public static final float CLEAR_DEPTH9144 =
            1.0f;

    public static volatile long billboards9144;
    public static volatile int lastDepthMilli9144;

    /* A billboard pixel records depth only if the
     * quad shader keeps it (alpha at/above the
     * discard threshold). */
    public static boolean pixelWritesDepth9144(
            float alpha) {
        return alpha >= ALPHA_DISCARD9144;
    }

    /* Stored depth after the billboard draw at one
     * pixel: depth func LESS against what opaque/
     * terrain already wrote, and only when depth
     * write is enabled (the 9.144 fix) and the
     * pixel survives the alpha discard. With depth
     * write disabled (9.143 and earlier) the stored
     * depth is unchanged whatever the billboard
     * shows -- the bug. */
    public static float storedDepth9144(
            float prevStored, float billboardZ,
            float alpha, boolean depthWriteEnabled) {
        if (depthWriteEnabled
                && pixelWritesDepth9144(alpha)
                && billboardZ < prevStored) {
            return billboardZ;
        }
        return prevStored;
    }

    /* Sky pass test at one pixel: far-plane depth
     * with LEQUAL, blending off. Paints iff the
     * stored depth is still the far plane. */
    public static boolean skyPaints9144(
            float storedDepth) {
        return SKY_DEPTH9144 <= storedDepth;
    }

    public static void noteBillboard9144(float z) {
        billboards9144++;
        lastDepthMilli9144 = Math.round(z * 1000.0f);
    }

    public static long totalEvents() {
        return billboards9144;
    }

    public static String summary9144() {
        return "impostorSky9144 billboards="
                + billboards9144
                + " depthWrite=on"
                + " lastZ=" + lastDepthMilli9144
                + "milli";
    }

    public static void resetForTest() {
        billboards9144 = 0L;
        lastDepthMilli9144 = 0;
    }
}
