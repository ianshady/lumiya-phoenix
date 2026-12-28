package com.lumiyaviewer.lumiya.render.drawable;

/* BUILD 9.125: draw-call batching policy + counters.
 *
 * Scope (bounded, conservative): in the GL20/GL30 fast
 * path (DrawablePrim.DrawFast20), pass 1 (opaque/masked)
 * only, a non-rigged, non-flexible prim's classic faces
 * (no material record -- the same exclusion the 9.44
 * consecutive face-run merge already applies) that share
 * identical submission state (colour, glow, fullbright,
 * diffuse texture params, UV matrix) are submitted as
 * ONE glDrawElements per state group via a cached
 * auxiliary index buffer, instead of one draw per face
 * (or per consecutive run). This extends the 9.44 merge
 * across non-consecutive faces and -- the larger win --
 * across mesh submesh faces, which never merged before
 * (per-face VAOs / face-relative indices; the auxiliary
 * buffer rebases indices into the shared vertex buffer).
 *
 * Everything else is untouched and falls back to the
 * exact 9.124 per-face submission: pass 2 (blended
 * ordering), pass 3 (HUD/highlight, 9.29 fence), rigged
 * mesh (LaraX/animesh), flexible prims, TextureAnim,
 * glow-source and shadow-caster passes, material/PBR
 * faces (submitted individually as before), live-media
 * faces, single-face prims, geometry over the 16-bit
 * index space, and the basic ES1 tier. Any per-frame
 * disagreement between grouped faces (classification
 * mask, auto-mask verdict, placeholder suppression --
 * texture verdicts settle asynchronously) also falls
 * back to the per-face loop for that prim that frame:
 * never invisible, never wrong-state.
 *
 * Kill switch: GlobalOptions.drawBatchingEnabled
 * (key gl_draw_batching, default ON, 3D performance
 * options). OFF is the exact 9.124 submission path
 * (9.44 run merge included, as before).
 *
 * Counters are render-thread written, scan-thread read
 * (volatile snapshot fields); beginFrame rotates the
 * per-frame counts once per rendered frame. */
public final class DrawBatching {

    private DrawBatching() {
    }

    /* Pure eligibility gate (rig-tested). vertexCount
     * must fit the 16-bit auxiliary index space. */
    public static boolean eligible(boolean enabled,
            int passMask, boolean rigged, boolean flexible,
            boolean textureAnimOn, boolean glowSourcePass,
            boolean shadowCasterPass, boolean singleFace,
            int faceCount, int vertexCount) {
        return eligible9164(enabled, passMask, rigged,
                flexible, textureAnimOn, glowSourcePass,
                shadowCasterPass, singleFace, faceCount,
                vertexCount, false);
    }

    /* BUILD 9.164: wideIndex admits >65,536-vertex
     * geometry (32-bit auxiliary indices, GL30 tier;
     * the caller computes it via Perf9164.indexType9164
     * so GL20/toggle-OFF stay in 16-bit space). */
    public static boolean eligible9164(boolean enabled,
            int passMask, boolean rigged, boolean flexible,
            boolean textureAnimOn, boolean glowSourcePass,
            boolean shadowCasterPass, boolean singleFace,
            int faceCount, int vertexCount,
            boolean wideIndex) {
        return enabled
                && passMask == 1
                && !rigged
                && !flexible
                && !textureAnimOn
                && !glowSourcePass
                && !shadowCasterPass
                && !singleFace
                && faceCount >= 2
                && vertexCount > 0
                && (vertexCount <= 65536 || wideIndex);
    }

    /* Pure partition: groups of eligible faces sharing
     * state. same[a][b] is the caller's static-state
     * equality (symmetric; diagonal ignored). Returns
     * groups in first-occurrence order, faces ascending
     * within a group; ineligible faces appear nowhere.
     * A group is only worth an auxiliary buffer at
     * size >= 2, but singletons are returned too and
     * the caller decides (it submits them per-face). */
    public static int[][] partition(boolean[] eligibleFace,
            boolean[][] same) {
        int n = eligibleFace == null ? 0 : eligibleFace.length;
        int[] groupOf = new int[n];
        java.util.Arrays.fill(groupOf, -1);
        int groups = 0;
        for (int i = 0; i < n; i++) {
            if (!eligibleFace[i] || groupOf[i] >= 0) {
                continue;
            }
            groupOf[i] = groups;
            for (int j = i + 1; j < n; j++) {
                if (eligibleFace[j] && groupOf[j] < 0
                        && same != null && same[i] != null
                        && j < same[i].length && same[i][j]) {
                    groupOf[j] = groups;
                }
            }
            groups++;
        }
        int[] sizes = new int[groups];
        for (int i = 0; i < n; i++) {
            if (groupOf[i] >= 0) {
                sizes[groupOf[i]]++;
            }
        }
        int[][] out = new int[groups][];
        for (int g = 0; g < groups; g++) {
            out[g] = new int[sizes[g]];
        }
        int[] fill = new int[groups];
        for (int i = 0; i < n; i++) {
            int g = groupOf[i];
            if (g >= 0) {
                out[g][fill[g]++] = i;
            }
        }
        return out;
    }

    /* ---- counters ---- */
    private static long frameDraws;
    private static long frameFaces;
    private static long frameGroups;
    private static long frameGroupFaces;
    private static long frameFallbacks;
    public static volatile long lastFrameDraws;
    public static volatile long lastFrameFaces;
    public static volatile long lastFrameGroups;
    public static volatile long lastFrameGroupFaces;
    public static volatile long lastFrameFallbacks;
    public static volatile long totalDraws;
    public static volatile long totalFaces;
    public static volatile long totalGroups;
    public static volatile long totalGroupFaces;
    public static volatile long totalFallbacks;

    /* One actual glDrawElements in the fast prim path
     * covering faceCount faces (1 = plain face,
     * >1 = 9.44 run or 9.125 group). */
    public static void noteDraw(int faceCount) {
        frameDraws++;
        frameFaces += Math.max(1, faceCount);
    }

    public static void noteGroup(int faceCount) {
        frameGroups++;
        frameGroupFaces += Math.max(0, faceCount);
        noteDraw(faceCount);
    }

    public static void noteFallback() {
        frameFallbacks++;
    }

    public static void beginFrame() {
        lastFrameDraws = frameDraws;
        lastFrameFaces = frameFaces;
        lastFrameGroups = frameGroups;
        lastFrameGroupFaces = frameGroupFaces;
        lastFrameFallbacks = frameFallbacks;
        totalDraws += frameDraws;
        totalFaces += frameFaces;
        totalGroups += frameGroups;
        totalGroupFaces += frameGroupFaces;
        totalFallbacks += frameFallbacks;
        frameDraws = 0;
        frameFaces = 0;
        frameGroups = 0;
        frameGroupFaces = 0;
        frameFallbacks = 0;
    }

    /* Draw calls saved last frame vs one-per-face. */
    public static long lastFrameSaved() {
        return Math.max(0L, lastFrameFaces - lastFrameDraws);
    }
}
