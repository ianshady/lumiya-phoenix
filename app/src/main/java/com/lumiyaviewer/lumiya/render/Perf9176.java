package com.lumiyaviewer.lumiya.render;

/* BUILD 9.176: HUD section stacking, second carrier
 * hunt + FPS recent-window counters.
 *
 * 9.175 device verdict: HUD unchanged, scan
 * hudAlphaZeroDrawn=0, stalePrimLandings=0. So the
 * stacked sections are NOT tint-alpha-0 faces being
 * drawn and NOT stale prim landings. DrawableHUD
 * normalised the WHOLE linkset extents (computed
 * once at construction, every prim incl. hidden
 * sections) to fit the screen: a HUD that hides
 * sections by moving them away from the visible
 * panel (off-screen in Firestorm HUD space) had
 * every hidden section shrunk back on-screen,
 * stacked vertically, exactly the screenshot.
 *
 * Fix (DrawableHUD): extents recomputed every draw
 * from alpha-visible prims in the root prim's
 * spatial cluster only; visible prims outside the
 * cluster (position-hidden sections) are not drawn
 * or picked. Alpha-hidden prims never expand
 * extents. Pure cluster seam below is rig-tested.
 *
 * FPS: recent-window (last 600 samples/pass) CPU
 * submission averages, because session averages mix
 * login/crowd/thermal phases. 9.175 scan: avatar
 * 7.91ms + opaque 7.35ms session CPU, wait-outside
 * 34.1ms recent, thermal severe 42C charging,
 * buckets 32.0 -> 15.6 FPS over 15 min, 3 avatars /
 * 251 objects, shadows/dynamic off, HUD last
 * 0.069ms. Counting only here. */
public final class Perf9176 {
    public static volatile long hudDraws9176;
    public static volatile long hudExcludedVisible9176;
    public static volatile long hudAlphaHidden9176;
    public static volatile long hudClusterPrims9176;
    public static volatile long hudTotalPrims9176;
    public static volatile boolean dumpEnabled9176;
    public static volatile long tiltNorm9176;
    public static volatile long tiltMaxDevMilli9176;
    public static volatile String hudDump9176 = "(no HUD drawn yet)";

    /* Gap (m, HUD local) within which two prim AABBs
     * count as one panel cluster. Panel buttons
     * overlap/touch their panel; position-hidden
     * sections are moved clear of it. */
    public static final float CLUSTER_GAP9176 = 0.12f;

    private Perf9176() {
    }

    /* Pure seam: select the root prim's cluster.
     * Arrays are per-prim AABB in HUD local Y/Z.
     * visible = has a non-alpha-0 face (or glow).
     * Root seeds even if alpha-hidden (logo root);
     * if root is alpha-hidden and isolated while
     * visible prims exist elsewhere, the largest
     * visible prim seeds instead (open-panel state
     * with hidden root). Alpha-hidden prims never
     * join (they must not expand extents), except
     * the root seed itself. Fail-open: degenerate
     * input selects every visible prim. */
    public static boolean[] selectCluster9176(
            float[] minY, float[] maxY,
            float[] minZ, float[] maxZ,
            boolean[] visible, int root) {
        int n = visible == null ? 0 : visible.length;
        boolean[] in = new boolean[n];
        if (n == 0 || minY == null || maxY == null
                || minZ == null || maxZ == null
                || minY.length < n || maxY.length < n
                || minZ.length < n || maxZ.length < n) {
            return in;
        }
        int seed = (root >= 0 && root < n) ? root : 0;
        boolean anyVisible = false;
        int largestVisible = -1;
        float largestArea = -1.0f;
        for (int i = 0; i < n; i++) {
            if (!visible[i]) {
                continue;
            }
            anyVisible = true;
            float area = Math.max(0.0f, maxY[i] - minY[i])
                    * Math.max(0.0f, maxZ[i] - minZ[i]);
            if (area > largestArea) {
                largestArea = area;
                largestVisible = i;
            }
        }
        if (!anyVisible) {
            in[seed] = true;
            return in;
        }
        /* Root hidden + no visible prim near it: seed
         * from the largest visible prim. */
        if (!visible[seed]) {
            boolean nearVisible = false;
            for (int i = 0; i < n; i++) {
                if (visible[i] && gap9176(minY, maxY,
                        minZ, maxZ, seed, i)
                        <= CLUSTER_GAP9176) {
                    nearVisible = true;
                    break;
                }
            }
            if (!nearVisible && largestVisible >= 0) {
                seed = largestVisible;
            }
        }
        in[seed] = true;
        boolean grew = true;
        while (grew) {
            grew = false;
            for (int i = 0; i < n; i++) {
                if (in[i] || !visible[i]) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (in[j] && gap9176(minY, maxY,
                            minZ, maxZ, i, j)
                            <= CLUSTER_GAP9176) {
                        in[i] = true;
                        grew = true;
                        break;
                    }
                }
            }
        }
        return in;
    }

    private static float gap9176(float[] minY,
            float[] maxY, float[] minZ, float[] maxZ,
            int a, int b) {
        float gy = Math.max(0.0f, Math.max(
                minY[a] - maxY[b], minY[b] - maxY[a]));
        float gz = Math.max(0.0f, Math.max(
                minZ[a] - maxZ[b], minZ[b] - maxZ[a]));
        return Math.max(gy, gz);
    }

    public static String fixSummary9176() {
        return "hudDraws=" + hudDraws9176
                + " clusterPrims(last)=" + hudClusterPrims9176
                + " totalPrims(last)=" + hudTotalPrims9176
                + " excludedVisibleTotal="
                + hudExcludedVisible9176
                + " alphaHiddenTotal=" + hudAlphaHidden9176
                + " tiltNorm=" + tiltNorm9176
                + " tiltMaxDevMilli=" + tiltMaxDevMilli9176
                + " dump=" + hudDump9176;
    }

    /* ---- FPS recent window: last 600 samples per
     * pass (Perf9166 pass indices), CPU submission
     * only, no glFinish. Ring sums updated in
     * notePass9166; ~10 passes/frame, a few ops. */
    private static final int WIN9176 = 600;
    private static final long[][] ring9176 =
            new long[Perf9166.PASS_COUNT9166][WIN9176];
    private static final long[] ringSum9176 =
            new long[Perf9166.PASS_COUNT9166];
    private static final int[] ringPos9176 =
            new int[Perf9166.PASS_COUNT9166];
    private static final long[] ringCount9176 =
            new long[Perf9166.PASS_COUNT9166];

    public static void notePass9176(int pass, long dtNs) {
        if (pass < 0 || pass >= Perf9166.PASS_COUNT9166
                || dtNs < 0) {
            return;
        }
        int p = ringPos9176[pass];
        ringSum9176[pass] += dtNs - ring9176[pass][p];
        ring9176[pass][p] = dtNs;
        ringPos9176[pass] = (p + 1) % WIN9176;
        ringCount9176[pass]++;
    }

    public static double recentAvgMs9176(int pass) {
        long n = Math.min(ringCount9176[pass], WIN9176);
        return n == 0 ? 0.0
                : ringSum9176[pass] / 1000000.0 / n;
    }

    private static final String[] NAMES9176 = {
        "shadow", "opaque", "terrain", "avatar",
        "sky", "alpha", "glow", "hud", "fxaa",
        "impostorCapture"};

    public static String fpsSummary9176() {
        StringBuilder sb = new StringBuilder();
        sb.append("recent600CpuMs(not GPU)");
        double total = 0.0;
        for (int i = 0; i < Perf9166.PASS_COUNT9166; i++) {
            double avg = recentAvgMs9176(i);
            if (i != Perf9166.PASS_HUD9166
                    && i != Perf9166.PASS_IMPOSTOR9166) {
                total += avg;
            }
            sb.append(' ').append(NAMES9176[i])
                    .append('=')
                    .append(String.format(
                            java.util.Locale.US,
                            "%.3f", avg))
                    .append("(n=")
                    .append(Math.min(ringCount9176[i],
                            WIN9176))
                    .append(')');
        }
        sb.append(" sumExHudImpostor=")
                .append(String.format(
                        java.util.Locale.US, "%.3f", total));
        return sb.toString();
    }
}
