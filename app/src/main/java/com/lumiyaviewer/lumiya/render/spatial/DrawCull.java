package com.lumiyaviewer.lumiya.render.spatial;

/* BUILD 9.44 (FPS audit #3): per-object frustum + angular-size
 * culling at draw-list build time. Until now culling was at
 * spatial-tree NODE granularity only: every entry of a visible
 * node entered the draw list, including prims whose own
 * bounding box lies wholly outside the frustum (edge nodes,
 * large union boxes near the camera) and prims too small on
 * screen to cover a pixel. Those entries then paid the full
 * per-frame submission cost (program/uniform staging, texture
 * bind checks, face loop, draw calls the GPU clips away).
 *
 * This class is the pure decision; SpatialTreeNode applies it
 * per prim entry during addDrawables, with the exemptions
 * decided there (avatars/terrain never reach it; HUD and every
 * worn attachment, animesh linksets, hover-text prims,
 * media-bearing prims, particle emitters and the picked prim
 * are exempt). The frustum predicate uses the SAME planes
 * and corner arithmetic as the node walk
 * (FrustrumPlanes.isBoxOutside; the walk's own
 * testBoundingBox early-returns INTERSECT on the first
 * straddled plane, which is right for nodes and wrong for a
 * leaf prim). Two conservatisms on top:
 *
 *  - the box is expanded by a margin before the frustum test
 *    (entry boxes come from prim scale; sculpt/mesh/flexi
 *    geometry can extend past it, and the node union box that
 *    used to keep such prims drawn was larger than the prim
 *    box). Margin: max(0.5 m, half the largest extent).
 *  - nothing within NEAR_KEEP metres of the camera centre is
 *    culled at all (sitting/standing surroundings, stale boxes
 *    on moving prims at arm's length).
 *
 * Angular floor: cull when the bounding-sphere radius over
 * camera distance is below ANGULAR_MIN_RATIO and the prim is
 * beyond ANGULAR_MIN_DISTANCE. 0.0008 is a diameter angle of
 * 0.0016 rad -- roughly one to two pixels at the default 75%
 * render scale on a 1080p phone; at the default 20 m draw
 * distance that only drops prims under ~1.6 cm radius, and it
 * grows useful exactly when the user raises draw distance
 * (at 100 m, under ~8 cm radius). Firestorm drops/LOD-downs
 * by angular size per object; this is the conservative floor
 * of that idea, not dynamic LOD (deferred, fence risk).
 *
 * Draw-list cadence is unchanged: culling is evaluated when
 * the list rebuilds, with the planes/camera of the walk that
 * preceded the rebuild in the same task. A camera move that
 * changes no depth bin rebuilds nothing today and still
 * rebuilds nothing -- the culled set can be one rebuild stale
 * in exactly the way the node-culled set already could. */
public final class DrawCull {

    public static final float NEAR_KEEP = 2.0f;
    public static final float ANGULAR_MIN_DISTANCE = 10.0f;
    public static final float ANGULAR_MIN_RATIO = 0.0008f;
    public static final float FRUSTUM_MARGIN_MIN = 0.5f;

    private DrawCull() {
    }

    /* bbox is DrawListEntry.boundingBox: min xyz, max xyz.
     * planes may be null (no walk yet) -- then nothing culls.
     * exempt is the caller's exemption verdict. */
    public static boolean shouldCull(float[] bbox, FrustrumPlanes planes,
                                     float camX, float camY, float camZ,
                                     boolean exempt, float[] scratch) {
        if (exempt || planes == null || bbox == null) {
            return false;
        }
        float cx = (bbox[0] + bbox[3]) * 0.5f;
        float cy = (bbox[1] + bbox[4]) * 0.5f;
        float cz = (bbox[2] + bbox[5]) * 0.5f;
        float dx = cx - camX;
        float dy = cy - camY;
        float dz = cz - camZ;
        float distSq = dx * dx + dy * dy + dz * dz;
        if (distSq < NEAR_KEEP * NEAR_KEEP) {
            return false;
        }
        float ex = bbox[3] - bbox[0];
        float ey = bbox[4] - bbox[1];
        float ez = bbox[5] - bbox[2];
        /* Degenerate/inverted boxes (never updated, clamped
         * away) are kept: absence of evidence is not culling
         * evidence. */
        if (!(ex >= 0.0f) || !(ey >= 0.0f) || !(ez >= 0.0f)) {
            return false;
        }
        if (distSq > ANGULAR_MIN_DISTANCE * ANGULAR_MIN_DISTANCE) {
            float radiusSq = (ex * ex + ey * ey + ez * ez) * 0.25f;
            float ratioSq = ANGULAR_MIN_RATIO * ANGULAR_MIN_RATIO;
            if (radiusSq < ratioSq * distSq) {
                return true;
            }
        }
        float margin = Math.max(FRUSTUM_MARGIN_MIN,
                Math.max(ex, Math.max(ey, ez)) * 0.5f);
        float[] expanded = scratch;
        expanded[0] = bbox[0] - margin;
        expanded[1] = bbox[1] - margin;
        expanded[2] = bbox[2] - margin;
        expanded[3] = bbox[3] + margin;
        expanded[4] = bbox[4] + margin;
        expanded[5] = bbox[5] + margin;
        return planes.isBoxOutside(expanded);
    }
}
