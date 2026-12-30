package com.lumiyaviewer.lumiya.render;

/* BUILD 9.190 Phase 1 (exact detail): GL30 rigged
 * skinning palette + GL state hygiene. No new
 * toggle; the palette path is the only GL30 rigged
 * path and positions are exact.
 *
 * Diagnosis (9.189 rigged_mesh_30.vsh): per vertex,
 * four 4x4 multiplies uJointMatrix[jointMap[vJoint]]
 * * jointMatrices[vJoint] * weight (unrolled on
 * Adreno even for zero weights) plus
 * transpose(inverse(finalMatrix)) per vertex. Two
 * UBOs: RiggingData (jointMap[256] std140 +
 * jointMatrices[256] = 20 KiB, static per mesh) and
 * AnimationData (joint world matrices, per avatar).
 * GL20 already skins from a CPU palette
 * (MeshRiggingData.UpdateRiggedMatrices ->
 * uJointVectors, 3 vec4/joint); GL30 now does the
 * same, once per joint per pose instead of per
 * vertex.
 *
 * Palette entry (7 vec4 = 112 B/joint, std140):
 *   [0..3] columns of P = jointWorld[joint] *
 *          inverseBind (affine 3x4; column 3 is the
 *          translation). Vertex: skinned =
 *          sum_i w_i * P_i * (bindShape * pos),
 *          algebraically the old
 *          sum_i w_i * (JW_i * IB_i) * bindShape * pos
 *          by linearity, zero weights included.
 *   [4..6] columns of N = transpose(inverse(
 *          upper3x3(P))). Vertex normal =
 *          uObjNormal * (sum_i w_i * N_i) *
 *          uBindNormal * n, where uObjNormal /
 *          uBindNormal are the CPU inverse-transposes
 *          of uObjWorldMatrix / uBindShapeMatrix.
 *          Exact for a single influence (or equal
 *          palettes); for blended influences it is
 *          the standard blend-of-inverse-transposes
 *          approximation to the old per-vertex
 *          inverse-transpose of the blended matrix.
 *          That is the one deliberate approximation
 *          in Phase 1, bounded in Build9190SeamsTest;
 *          it is strictly closer than the GL20 path
 *          (joint rotation ignored for normals) and
 *          the avatar.vsh upper-3x3 blend under
 *          non-uniform deformer scale.
 *
 * Only used joints are computed/uploaded
 * (joints.length entries, partial glBufferSubData
 * with orphaning); the declared block stays
 * 256 joints so any mesh fits. Palette cache is
 * keyed on (skeleton identity, poseVersion9190);
 * a shared interned MeshRiggingData alternating
 * between two skeletons recomputes on switch --
 * correct, and counted.
 *
 * State hygiene: DrawablePrim cull-face queries
 * (glIsEnabled per double-sided face/group) go
 * through a RenderContext shadow: query once when
 * unknown, track our own disable/enable, invalidate
 * at rigged-program setup/clear and glow restore
 * (fail-open: unknown re-queries, never guesses).
 * External scoped disable/enable pairs are net-zero
 * and keep the shadow valid; the impostor capture
 * (pure 9.144) does not change cull state.
 *
 * Counters are plain longs incremented in clean
 * code (same pattern as Perf9189); the skin9190
 * summary string is only read by the dev tool.
 * dumpEnabled9190 is set by the dev hook only. */
public final class Perf9190 {
    private Perf9190() {
    }

    /* Dev tool only; clean builds never set it. */
    public static volatile boolean dumpEnabled9190;

    public static final int FLOATS_PER_JOINT_9190 = 28;
    public static final int BYTES_PER_JOINT_9190 = 112;

    public static long paletteBinds9190;
    public static long paletteRecomputes9190;
    public static long paletteJoints9190;
    public static long paletteBytes9190;
    public static long paletteCacheHits9190;
    public static long paletteIdentityJoints9190;
    public static long paletteNoSkeleton9190;
    public static long cullQueries9190;
    public static long cullShadowHits9190;
    public static long cullToggles9190;
    public static int lastJoints9190;
    public static int maxJoints9190;

    /* Inverse-transpose of the upper 3x3 of a
     * column-major 4x4 at m[off..off+15], written
     * column-major to out[0..8]. Singular or
     * non-finite input writes identity and returns
     * false (fail-open: unrotated normal beats a
     * NaN normal). No allocation. */
    public static boolean normalMatrix9190(
            float[] m, int off, float[] out) {
        float a = m[off], b = m[off + 4], c = m[off + 8];
        float d = m[off + 1], e = m[off + 5], f = m[off + 9];
        float g = m[off + 2], h = m[off + 6], i = m[off + 10];
        float A = e * i - f * h;
        float B = f * g - d * i;
        float C = d * h - e * g;
        float det = a * A + b * B + c * C;
        if (det == 0.0f || Float.isNaN(det)
                || Float.isInfinite(det)) {
            out[0] = 1; out[1] = 0; out[2] = 0;
            out[3] = 0; out[4] = 1; out[5] = 0;
            out[6] = 0; out[7] = 0; out[8] = 1;
            return false;
        }
        float s = 1.0f / det;
        /* inverse = adjugate/det; transpose of that
         * is the cofactor matrix / det. Rows of the
         * cofactor matrix, stored column-major. */
        out[0] = A * s;
        out[1] = (c * h - b * i) * s;
        out[2] = (b * f - c * e) * s;
        out[3] = B * s;
        out[4] = (a * i - c * g) * s;
        out[5] = (c * d - a * f) * s;
        out[6] = C * s;
        out[7] = (b * g - a * h) * s;
        out[8] = (a * e - b * d) * s;
        return true;
    }

    /* Compute the palette for one mesh against one
     * pose into out (joints.length * 28 floats,
     * caller-owned and reused: no allocation).
     * jointWorld is the skeleton palette array
     * (16 floats per joint slot, attachment points
     * included); inverseBind is the mesh's
     * jointMatrices (16 per used joint). A joint
     * index outside jointWorld (including -1, which
     * the old shader indexed unchecked) yields the
     * identity palette entry, matching the GL20
     * path's guard. Returns joints computed. */
    public static int computePalette9190(
            float[] jointWorld, int[] joints,
            float[] inverseBind, float[] out) {
        int n = joints.length;
        int slots = jointWorld == null
                ? 0 : jointWorld.length / 16;
        for (int j = 0; j < n; j++) {
            int o = j * FLOATS_PER_JOINT_9190;
            int joint = joints[j];
            if (joint < 0 || joint >= slots) {
                paletteIdentityJoints9190++;
                for (int k = 0; k < 28; k++) {
                    out[o + k] = 0.0f;
                }
                out[o] = 1.0f;
                out[o + 5] = 1.0f;
                out[o + 10] = 1.0f;
                out[o + 16] = 1.0f;
                out[o + 21] = 1.0f;
                out[o + 26] = 1.0f;
                continue;
            }
            int w = joint * 16;
            int b = j * 16;
            /* P = JW * IB, column-major, affine:
             * P[col] = JW * IB[col] for col 0..2
             * (w=0 rows) and col 3 with w=1. Only the
             * upper 3 rows are stored. */
            for (int col = 0; col < 4; col++) {
                float x = inverseBind[b + col * 4];
                float y = inverseBind[b + col * 4 + 1];
                float z = inverseBind[b + col * 4 + 2];
                float t = col == 3 ? 1.0f : 0.0f;
                int p = o + col * 4;
                out[p] = jointWorld[w] * x
                        + jointWorld[w + 4] * y
                        + jointWorld[w + 8] * z
                        + jointWorld[w + 12] * t;
                out[p + 1] = jointWorld[w + 1] * x
                        + jointWorld[w + 5] * y
                        + jointWorld[w + 9] * z
                        + jointWorld[w + 13] * t;
                out[p + 2] = jointWorld[w + 2] * x
                        + jointWorld[w + 6] * y
                        + jointWorld[w + 10] * z
                        + jointWorld[w + 14] * t;
                out[p + 3] = 0.0f;
            }
            /* N = invT(upper3x3(P)) into vec4s 4..6.
             * Reuse a 16-float view: build the 3x3
             * from palette columns directly. */
            float a = out[o], bb = out[o + 4], c = out[o + 8];
            float d = out[o + 1], e = out[o + 5], f = out[o + 9];
            float g = out[o + 2], h = out[o + 6], ii = out[o + 10];
            float A = e * ii - f * h;
            float B = f * g - d * ii;
            float C = d * h - e * g;
            float det = a * A + bb * B + c * C;
            int q = o + 16;
            if (det == 0.0f || Float.isNaN(det)
                    || Float.isInfinite(det)) {
                for (int k = 0; k < 12; k++) {
                    out[q + k] = 0.0f;
                }
                out[q] = 1.0f;
                out[q + 5] = 1.0f;
                out[q + 10] = 1.0f;
            } else {
                float s = 1.0f / det;
                out[q] = A * s;
                out[q + 1] = (c * h - bb * ii) * s;
                out[q + 2] = (bb * f - c * e) * s;
                out[q + 3] = 0.0f;
                out[q + 4] = B * s;
                out[q + 5] = (a * ii - c * g) * s;
                out[q + 6] = (c * d - a * f) * s;
                out[q + 7] = 0.0f;
                out[q + 8] = C * s;
                out[q + 9] = (bb * g - a * h) * s;
                out[q + 10] = (a * e - bb * d) * s;
                out[q + 11] = 0.0f;
            }
        }
        return n;
    }

    /* Cull-face shadow state machine (pure seam):
     * -1 unknown (must query), 0 off, 1 on. Our own
     * toggles update it; invalidate() forces the
     * next consumer to re-query (fail-open). */
    public static final class CullShadow9190 {
        public int state = -1;

        public void invalidate() {
            state = -1;
        }

        public void noteSet(boolean on) {
            state = on ? 1 : 0;
        }

        /* Returns 1/0 if known, -1 if the caller
         * must query GL and then noteSet(result). */
        public int known() {
            return state;
        }
    }

    public static String summary9190() {
        return "paletteBinds=" + paletteBinds9190
                + " recomputes=" + paletteRecomputes9190
                + " cacheHits=" + paletteCacheHits9190
                + " jointsTotal=" + paletteJoints9190
                + " uploadBytes=" + paletteBytes9190
                + " lastJoints=" + lastJoints9190
                + " maxJoints=" + maxJoints9190
                + " identityJoints="
                + paletteIdentityJoints9190
                + " noSkeleton=" + paletteNoSkeleton9190
                + " cullQueries=" + cullQueries9190
                + " cullShadowHits=" + cullShadowHits9190
                + " cullToggles=" + cullToggles9190;
    }
}
