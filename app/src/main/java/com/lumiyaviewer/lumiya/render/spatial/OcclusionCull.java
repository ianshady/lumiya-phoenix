package com.lumiyaviewer.lumiya.render.spatial;

/* BUILD 9.126: conservative software occlusion culling.
 *
 * Why not the legacy GPU occlusion queries: they were
 * removed in 9.22 (the query pass disabled the depth
 * test, so a box could never fail against scene
 * geometry) and DrawableObject.TestOcclusion carried
 * sticky 10-frame hysteresis in BOTH directions -- an
 * object that became visible again stayed hidden for
 * frames. Nessa's requirement for this build is the
 * opposite: invisible -> visible must rez on the very
 * next frame check. So this is a pure per-frame test
 * with NO retained hidden state at all: the culled set
 * is recomputed from the current camera, current
 * occluders and current object boxes every frame, and
 * nothing is remembered between frames. An occluder
 * that moves away, turns transparent, is deleted, or a
 * camera that moves, un-culls everything behind it on
 * that same next frame by construction. There is no
 * hysteresis; fail-open on any doubt = draw.
 *
 * Existing culling this sits beside (not duplicated):
 * spatial-tree node frustum walk + DrawCull per-prim
 * frustum/angular culling at draw-list rebuild. Those
 * drop what is outside the view; this drops what is
 * inside the view but wholly hidden behind nearer
 * opaque geometry (interior furniture behind a wall,
 * the next room, objects behind a building).
 *
 * Test (deliberately conservative): project the world
 * AABB of each candidate to an NDC screen rect + depth
 * range (8 corners through the frame MVP). A small
 * set of large, provably-solid occluders (see
 * DrawableObject.occlusionSolid: classic non-mesh/
 * non-sculpt/non-flexi prim, no hollow/cut/taper/
 * twist/shear, every face tint-opaque, glow-free,
 * material-free, texture alpha verdict opaque) is
 * kept, nearest first, capped. An occludee is culled
 * only when its whole screen rect lies inside one
 * occluder's screen rect shrunk by SHRINK on every
 * side (the AABB projection overestimates a rotated
 * prim's silhouette; the shrink is the margin that
 * keeps the test honest) AND its nearest depth is
 * behind that occluder's farthest depth by
 * DEPTH_MARGIN. Partially visible = drawn. Anything
 * crossing the near plane, behind the camera,
 * degenerate, NaN, or too close to the camera = drawn.
 *
 * Exclusions (caller, DrawableObject.occlusionExempt):
 * picked/selected, worn/HUD attachments, animated
 * linksets / true animesh, rigged mesh, flexible,
 * media faces, TextureAnim, glow faces, hover text,
 * particle emitters. Avatars (own, others, impostors),
 * terrain, sky and water are never in the object list
 * this tests, so they can neither cull nor be culled.
 * Occluders additionally must be large on screen
 * (MIN_OCCLUDER_NDC_AREA) and few (MAX_OCCLUDERS), so
 * the per-frame cost is bounded: O(n * occluders)
 * cheap rect compares after one 8-corner projection
 * per object.
 *
 * Kill switch: GlobalOptions.occlusionCullingEnabled
 * (key gl_occlusion_culling, default ON, 3D
 * performance options). OFF never calls compute():
 * the exact 9.125 submission path (A/B switch).
 *
 * Counters are render-thread written, scan-thread read
 * (volatile snapshots); beginFrame rotates per-frame
 * counts once per rendered frame, DrawBatching shape.
 * tested = eligible occludees rect-tested,
 * culled = skipped this frame, occluders = solid
 * occluders used, fallbacks = objects drawn because
 * the test could not prove occlusion (exempt,
 * unprojectable, near camera, no occluder covered
 * them is NOT a fallback -- that is tested-drawn;
 * fallback counts only doubt paths). */
public final class OcclusionCull {

    /* Screen-rect shrink applied to every occluder
     * side, as a fraction of its width/height. */
    public static final float SHRINK = 0.08f;
    /* NDC-z separation required between occluder far
     * depth and occludee near depth. */
    public static final float DEPTH_MARGIN = 0.0005f;
    /* Occluder must cover at least this NDC area
     * (full screen = 4.0) to be worth testing. */
    public static final float MIN_OCCLUDER_NDC_AREA = 0.02f;
    public static final int MAX_OCCLUDERS = 24;
    /* Nothing whose centre is this close to the camera
     * is culled or occludes (arm's-length surroundings,
     * stale boxes on moving prims). */
    public static final float NEAR_KEEP = 2.0f;
    /* Occludees smaller than this screen area are not
     * worth the rect tests; they draw (DrawCull's
     * angular floor already drops sub-pixel prims at
     * rebuild). */
    public static final float MIN_OCCLUDEE_NDC_AREA = 0.00002f;

    private OcclusionCull() {
    }

    /* Pure eligibility gate (rig-tested). The caller
     * folds its object-level exemptions into exempt. */
    public static boolean eligible(boolean enabled,
            boolean exempt) {
        return enabled && !exempt;
    }

    /* Project a world AABB (min xyz, max xyz) through
     * a column-major MVP into out[0..5] =
     * minX, minY, maxX, maxY (NDC), nearZ, farZ
     * (NDC z, -1 near .. 1 far). Returns false (draw)
     * when any corner is behind/at the camera plane
     * (w <= epsilon), non-finite, or the box is
     * degenerate/inverted. Pure; rig-tested. */
    public static boolean projectBox(float[] bbox,
            float[] mvp, float[] out) {
        if (bbox == null || bbox.length < 6
                || mvp == null || mvp.length < 16
                || out == null || out.length < 6) {
            return false;
        }
        float ex = bbox[3] - bbox[0];
        float ey = bbox[4] - bbox[1];
        float ez = bbox[5] - bbox[2];
        if (!(ex > 0.0f) || !(ey > 0.0f) || !(ez > 0.0f)) {
            return false;
        }
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        float nearZ = Float.POSITIVE_INFINITY;
        float farZ = Float.NEGATIVE_INFINITY;
        for (int c = 0; c < 8; c++) {
            float x = (c & 1) == 0 ? bbox[0] : bbox[3];
            float y = (c & 2) == 0 ? bbox[1] : bbox[4];
            float z = (c & 4) == 0 ? bbox[2] : bbox[5];
            float cx = mvp[0] * x + mvp[4] * y
                    + mvp[8] * z + mvp[12];
            float cy = mvp[1] * x + mvp[5] * y
                    + mvp[9] * z + mvp[13];
            float cz = mvp[2] * x + mvp[6] * y
                    + mvp[10] * z + mvp[14];
            float cw = mvp[3] * x + mvp[7] * y
                    + mvp[11] * z + mvp[15];
            if (!(cw > 1.0e-4f)) {
                return false;
            }
            float nx = cx / cw;
            float ny = cy / cw;
            float nz = cz / cw;
            if (!Float.isFinite(nx) || !Float.isFinite(ny)
                    || !Float.isFinite(nz)) {
                return false;
            }
            if (nx < minX) minX = nx;
            if (nx > maxX) maxX = nx;
            if (ny < minY) minY = ny;
            if (ny > maxY) maxY = ny;
            if (nz < nearZ) nearZ = nz;
            if (nz > farZ) farZ = nz;
        }
        out[0] = minX;
        out[1] = minY;
        out[2] = maxX;
        out[3] = maxY;
        out[4] = nearZ;
        out[5] = farZ;
        return true;
    }

    /* Pure coverage test: is rect (projectBox output)
     * wholly inside occluder rect shrunk by SHRINK,
     * and wholly behind its far depth? */
    public static boolean coveredBy(float[] rect,
            float[] occluder) {
        float ow = occluder[2] - occluder[0];
        float oh = occluder[3] - occluder[1];
        if (!(ow > 0.0f) || !(oh > 0.0f)) {
            return false;
        }
        float sx = ow * SHRINK;
        float sy = oh * SHRINK;
        return rect[0] >= occluder[0] + sx
                && rect[2] <= occluder[2] - sx
                && rect[1] >= occluder[1] + sy
                && rect[3] <= occluder[3] - sy
                && rect[4] > occluder[5] + DEPTH_MARGIN;
    }

    /* Per-frame compute over parallel arrays the caller
     * fills from the draw list:
     *   boxes[i]    world AABB or null (unavailable)
     *   exempt[i]   never culled, never occludes
     *   solid[i]    may occlude (caller solidity proof)
     *   centreDistSq[i] camera distance squared of the
     *               box centre (NEAR_KEEP gate)
     * Fills culledOut[i] (true = skip this frame) and
     * returns the culled count. No state is retained:
     * calling again with an occluder moved away draws
     * the occludee on that call -- the next-frame rez
     * guarantee. Scratch arrays are caller-owned and
     * reused (rects: float[n][6] flattened n*6,
     * order: int[n]); grown by the caller. */
    public static int compute(int n, float[][] boxes,
            boolean[] exempt, boolean[] solid,
            float[] centreDistSq, float[] mvp,
            boolean[] culledOut, float[] rectScratch,
            boolean[] rectOkScratch, int[] orderScratch) {
        int culled = 0;
        int tested = 0;
        int fallbacks = 0;
        for (int i = 0; i < n; i++) {
            culledOut[i] = false;
            rectOkScratch[i] = false;
        }
        if (n <= 0 || mvp == null) {
            noteFrame(0, 0, 0, n);
            return 0;
        }
        /* Project everything once; collect occluder
         * candidates (solid, large, not near camera). */
        int occluderCount = 0;
        float nearSq = NEAR_KEEP * NEAR_KEEP;
        float[] one = new float[6];
        for (int i = 0; i < n; i++) {
            if (exempt[i] || boxes[i] == null
                    || centreDistSq[i] < nearSq) {
                continue;
            }
            if (!projectBox(boxes[i], mvp, one)) {
                continue;
            }
            System.arraycopy(one, 0, rectScratch, i * 6, 6);
            rectOkScratch[i] = true;
            if (solid[i]) {
                float area = (one[2] - one[0])
                        * (one[3] - one[1]);
                if (area >= MIN_OCCLUDER_NDC_AREA) {
                    orderScratch[occluderCount++] = i;
                }
            }
        }
        if (occluderCount == 0) {
            noteFrame(0, 0, 0, 0);
            return 0;
        }
        /* Nearest occluders first (nearZ ascending),
         * capped: nearer occluders cover more. Simple
         * insertion sort; candidate count is bounded by
         * solid large prims, and only the first
         * MAX_OCCLUDERS are kept. */
        for (int a = 1; a < occluderCount; a++) {
            int idx = orderScratch[a];
            float z = rectScratch[idx * 6 + 4];
            int b = a - 1;
            while (b >= 0 && rectScratch[
                    orderScratch[b] * 6 + 4] > z) {
                orderScratch[b + 1] = orderScratch[b];
                b--;
            }
            orderScratch[b + 1] = idx;
        }
        if (occluderCount > MAX_OCCLUDERS) {
            occluderCount = MAX_OCCLUDERS;
        }
        float[] rect = new float[6];
        float[] occ = new float[6];
        for (int i = 0; i < n; i++) {
            if (exempt[i]) {
                continue;
            }
            if (!rectOkScratch[i]) {
                /* Doubt path: no box / near camera /
                 * unprojectable. Draws. */
                fallbacks++;
                continue;
            }
            System.arraycopy(rectScratch, i * 6, rect, 0, 6);
            float area = (rect[2] - rect[0])
                    * (rect[3] - rect[1]);
            if (area < MIN_OCCLUDEE_NDC_AREA) {
                continue;
            }
            tested++;
            for (int k = 0; k < occluderCount; k++) {
                int oi = orderScratch[k];
                if (oi == i) {
                    continue;
                }
                System.arraycopy(rectScratch, oi * 6,
                        occ, 0, 6);
                if (coveredBy(rect, occ)) {
                    culledOut[i] = true;
                    culled++;
                    break;
                }
            }
        }
        noteFrame(tested, culled, occluderCount,
                fallbacks);
        return culled;
    }

    /* ---- counters (DrawBatching shape) ---- */
    private static long frameTested;
    private static long frameCulled;
    private static long frameOccluders;
    private static long frameFallbacks;
    public static volatile long lastFrameTested;
    public static volatile long lastFrameCulled;
    public static volatile long lastFrameOccluders;
    public static volatile long lastFrameFallbacks;
    public static volatile long totalTested;
    public static volatile long totalCulled;
    public static volatile long totalFallbacks;

    private static void noteFrame(int tested, int culled,
            int occluders, int fallbacks) {
        frameTested += tested;
        frameCulled += culled;
        frameOccluders = occluders;
        frameFallbacks += fallbacks;
    }

    public static void beginFrame() {
        lastFrameTested = frameTested;
        lastFrameCulled = frameCulled;
        lastFrameOccluders = frameOccluders;
        lastFrameFallbacks = frameFallbacks;
        totalTested += frameTested;
        totalCulled += frameCulled;
        totalFallbacks += frameFallbacks;
        frameTested = 0;
        frameCulled = 0;
        frameOccluders = 0;
        frameFallbacks = 0;
    }
}
