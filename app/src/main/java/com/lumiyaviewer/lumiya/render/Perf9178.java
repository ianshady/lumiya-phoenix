package com.lumiyaviewer.lumiya.render;

/* BUILD 9.178: HUD section buttons that do not
 * respond (9.177 display nailed, some buttons
 * dead) + Face verdict cache default OFF.
 *
 * HUD buttons: 9.176/9.177 draw AND pick only
 * the selected alpha-visible cluster. Many HUDs
 * put an invisible (alpha-0) touch-overlay prim
 * over the visible button graphic; the script
 * listens on the overlay link, not the graphic.
 * The overlay is alpha-hidden, so it never joins
 * the visible cluster and was never picked: the
 * tap landed on the graphic prim behind it (or
 * nothing) and the script ignored it. Buttons
 * whose graphic prim itself is the touch prim
 * worked -- exactly "some parts work, some
 * don't". Firestorm picks the frontmost prim
 * regardless of alpha.
 *
 * Fix: picking candidates = drawn cluster PLUS
 * any prim whose HUD-local Y/Z AABB intersects
 * the chosen section extents (small margin),
 * whatever its alpha. Position-hidden sections
 * sit ~1 m away, their AABBs do not intersect,
 * so they stay unpickable; overlays and
 * protruding tabs inside/overlapping the shown
 * section become pickable, frontmost wins by
 * pickDepth as before. Drawing is unchanged:
 * non-cluster prims are still not drawn, so the
 * 9.177 section display cannot regress.
 * Cluster null (degenerate fail-open): every
 * prim is a candidate, exact pre-9.176 pick.
 *
 * Verdict cache: scan _35 same-scene ON cost
 * +1.2-1.4 ms CPU / -6 FPS (about 7000 lookups
 * per frame); default OFF with a one-time
 * migration so existing installs that inherited
 * the old ON default actually turn off, while a
 * later deliberate ON sticks (GlobalOptions). */
public final class Perf9178 {
    public static volatile long pickEvents9178;
    public static volatile long pickExtraCandidates9178;
    public static volatile long pickExtraHits9178;
    public static volatile long pickHits9178;
    public static volatile boolean dumpEnabled9178;

    private Perf9178() {
    }

    /* Pure seam: pick candidates for the chosen
     * section extents. */
    public static boolean[] pickCandidates9178(
            boolean[] cluster,
            float[] minY, float[] maxY,
            float[] minZ, float[] maxZ,
            float useMinY, float useMaxY,
            float useMinZ, float useMaxZ) {
        int n = minY == null ? 0 : minY.length;
        boolean[] cand = new boolean[n];
        if (cluster == null) {
            for (int i = 0; i < n; i++) {
                cand[i] = true;
            }
            return cand;
        }
        float m = 0.02f;
        for (int i = 0; i < n; i++) {
            if (i < cluster.length && cluster[i]) {
                cand[i] = true;
                continue;
            }
            cand[i] = maxY[i] >= useMinY - m
                    && minY[i] <= useMaxY + m
                    && maxZ[i] >= useMinZ - m
                    && minZ[i] <= useMaxZ + m;
        }
        return cand;
    }

    public static String hudSummary9178() {
        return "pickEvents=" + pickEvents9178
                + " extraCandidates="
                + pickExtraCandidates9178
                + " extraHits=" + pickExtraHits9178
                + " pickHits=" + pickHits9178;
    }
}
