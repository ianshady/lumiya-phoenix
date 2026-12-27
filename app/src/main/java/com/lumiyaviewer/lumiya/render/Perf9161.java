package com.lumiyaviewer.lumiya.render;

/* BUILD 9.161: far proxy -- low-poly merged
 * geometry instead of the removed snapshot
 * billboards. One user rule: objects whose
 * nearest bounds are beyond the rule distance
 * draw their real geometry merged into ONE
 * submission (whole index buffer, first-face
 * state) instead of per-face draws. Real 3D
 * geometry, so depth and rotation are exact by
 * construction -- no billboard plane, no capture,
 * no recapture, nothing to flicker on rotation.
 * Default OFF (opt-in). Fail-open: any doubt
 * (alpha, material, rigged, flexi, media,
 * picked, worn, animated, glow, hover,
 * particles, TextureAnim, basic tier) draws in
 * full exactly as 9.156. Exit hysteresis 75%
 * so orbiting the boundary cannot flap. */
public final class Perf9161 {
    private Perf9161() {
    }

    public static final int MIN_DISTANCE9161 = 20;
    public static final int MAX_DISTANCE9161 = 512;
    public static final float EXIT_FRACTION9161 = 0.75f;

    public static volatile long eligible9161;
    public static volatile long proxied9161;
    public static volatile long fallbacks9161;

    /* Picked linkset root, set by the renderer on
     * selection change; never proxied. */
    public static volatile Object pickedRoot9161;

    public static int clampDistance9161(int m) {
        if (m < MIN_DISTANCE9161) {
            return MIN_DISTANCE9161;
        }
        if (m > MAX_DISTANCE9161) {
            return MAX_DISTANCE9161;
        }
        return m;
    }

    /* Nearest-bounds distance rule with exit
     * hysteresis: enter beyond the rule, leave
     * only inside 75% of it. NaN never proxies. */
    public static boolean shouldProxy9161(
            boolean enabled, float nearestDistM,
            int ruleM, boolean wasProxy) {
        if (!enabled || !(nearestDistM >= 0.0f)
                || ruleM <= 0) {
            return false;
        }
        float limit = wasProxy
                ? ruleM * EXIT_FRACTION9161 : ruleM;
        return nearestDistM > limit;
    }

    /* Distance from a point to an AABB
     * (min xyz, max xyz); 0 inside. */
    public static float aabbDistance9161(
            float[] box, float x, float y, float z) {
        if (box == null || box.length < 6) {
            return -1.0f;
        }
        float dx = Math.max(box[0] - x,
                Math.max(0.0f, x - box[3]));
        float dy = Math.max(box[1] - y,
                Math.max(0.0f, y - box[4]));
        float dz = Math.max(box[2] - z,
                Math.max(0.0f, z - box[5]));
        return (float) Math.sqrt(
                dx * dx + dy * dy + dz * dz);
    }

    public static long totalEvents() {
        return eligible9161 + proxied9161;
    }

    public static String summary9161() {
        com.lumiyaviewer.lumiya.GlobalOptions o =
                com.lumiyaviewer.lumiya.GlobalOptions
                        .INSTANCE.getInstance();
        return "enabled=" + (o.farProxyEnabled ? 1 : 0)
                + " rule=" + o.farProxyDistance + "m"
                + " eligible=" + eligible9161
                + " proxied=" + proxied9161
                + " fallbacks=" + fallbacks9161;
    }

    public static void resetForTest() {
        eligible9161 = 0L;
        proxied9161 = 0L;
        fallbacks9161 = 0L;
        pickedRoot9161 = null;
    }
}
