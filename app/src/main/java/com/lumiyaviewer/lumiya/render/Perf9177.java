package com.lumiyaviewer.lumiya.render;

import com.lumiyaviewer.lumiya.slproto.types
        .LLQuaternion;

/* BUILD 9.177: HUD stuck on the wrong section +
 * avatar lean after rotating, second round.
 *
 * HUD: 9.176 selected the ROOT prim's spatial
 * cluster and re-centred it. Scan _32 (9.176-dev)
 * convicts that: the Maitreya linkset is five
 * section panels stacked ~1 m apart in HUD-local
 * Z (Alpha/Layers/Skin-Base/Hands-Feet/Misc, logo
 * above), root prim inside Skin-Base. The script
 * shows a section by MOVING the whole linkset so
 * that section sits in the Firestorm HUD viewport;
 * the scan shows the linkset shift -2 m in Z
 * mid-session (a tap reached the script) while
 * the root cluster -- and therefore the screen --
 * never changed: stuck Skin/Base. Selection must
 * be by absolute viewport position, not root.
 *
 * Firestorm HUD ortho (llviewerdisplay.cpp
 * get_hud_matrices): screen Y in [-0.5*aspect,
 * 0.5*aspect], screen Z in [-0.5, 0.5]; a HUD
 * prim's screen position is its attachment-point
 * joint offset plus its linkset-local position
 * (our worldMatrix AABBs are linkset-local: the
 * attachment root's parent is the avatar, identity
 * base in updateWorldMatrix). So in local coords
 * the viewport rect is centred at -jointPos with
 * half-height 0.5 and half-width 0.5*aspect.
 * Pick the visible cluster with the greatest
 * overlap area with that rect; also include any
 * other cluster mostly inside the rect (centre in
 * rect and >=50% of its area overlapping, e.g. a
 * persistent header/logo beside the panel). No
 * overlap at all: return null and the caller
 * falls back to the 9.176 root cluster, so HUDs
 * designed outside the Firestorm window keep
 * their old behaviour.
 *
 * Lean: quaternion normalise (9.176) did not fix
 * it, so the lean is a real rotation, not shear.
 * Two defects in the exact blend path:
 * (1) AnimationData.animateArray returned false
 *     past the last keyframe and the caller
 *     ignored it, blending the STALE scratch
 *     quaternion (previous joint/animation) at
 *     full weight -- a wrong-joint rotation
 *     injected for the tail of every track whose
 *     last key precedes the sample time.
 * (2) Cross-animation blending (addMul) never
 *     aligned quaternion hemisphere: setLerp
 *     (build 41) can sample w<0 quats, and a
 *     weighted sum against an opposite-hemisphere
 *     accumulator rotates the wrong way (Linden
 *     nlerp negates on dot<0; we now do the same
 *     per contribution).
 * Counters + pelvis tilt recording below give the
 * next scan the evidence: keyClamp/signFlip
 * engagement and the actual pelvis lean angle. */
public final class Perf9177 {
    public static volatile long hudDraws9177;
    public static volatile long viewportChosen9177;
    public static volatile long fallbackRoot9177;
    public static volatile long hudClusterCount9177;
    public static volatile long chosenCentreYMilli9177;
    public static volatile long chosenCentreZMilli9177;
    public static volatile long chosenOverlapMilli9177;
    /* BUILD 9.180: chosen area + low-
     * confidence flag for HUD fail-open. */
    public static volatile long chosenAreaMilli9177;
    public static volatile boolean lowConfidence9177;
    public static volatile boolean dumpEnabled9177;
    public static volatile String hudDump9177 =
            "(no HUD drawn yet)";
    public static volatile long keyClamp9177;
    public static volatile long signFlip9177;
    public static volatile long pelvisTiltMaxMilliDeg9177;
    public static volatile String pelvisLast9177 =
            "(none)";

    private Perf9177() {
    }

    /* Pure seam (sets last* counters for the dev
     * summary): viewport-overlap cluster selection.
     * Arrays are per-prim AABB in HUD-local Y/Z,
     * visible = alpha-visible (9.176 test).
     * jointY/jointZ = attachment-point joint offset
     * (SLAttachmentPoint.getPosition). Returns null
     * when no visible cluster overlaps the viewport
     * rect (caller falls back to root cluster). */
    public static boolean[] selectViewportCluster9177(
            float[] minY, float[] maxY,
            float[] minZ, float[] maxZ,
            boolean[] visible,
            float jointY, float jointZ, float aspect) {
        int n = visible == null ? 0 : visible.length;
        if (n == 0 || minY == null || maxY == null
                || minZ == null || maxZ == null
                || minY.length < n || maxY.length < n
                || minZ.length < n || maxZ.length < n) {
            return null;
        }
        float halfW = 0.5f * Math.max(0.2f,
                Math.min(4.0f, aspect));
        float rectMinY = -jointY - halfW;
        float rectMaxY = -jointY + halfW;
        float rectMinZ = -jointZ - 0.5f;
        float rectMaxZ = -jointZ + 0.5f;
        /* Connected components among visible prims,
         * same gap rule as 9.176. */
        int[] comp = new int[n];
        for (int i = 0; i < n; i++) {
            comp[i] = -1;
        }
        int compCount = 0;
        for (int i = 0; i < n; i++) {
            if (!visible[i] || comp[i] >= 0) {
                continue;
            }
            comp[i] = compCount;
            boolean grew = true;
            while (grew) {
                grew = false;
                for (int a = 0; a < n; a++) {
                    if (!visible[a] || comp[a] >= 0) {
                        continue;
                    }
                    for (int b = 0; b < n; b++) {
                        if (comp[b] == compCount
                                && gap9177(minY, maxY,
                                        minZ, maxZ, a, b)
                                        <= Perf9176
                                        .CLUSTER_GAP9176) {
                            comp[a] = compCount;
                            grew = true;
                            break;
                        }
                    }
                }
            }
            compCount++;
        }
        if (compCount == 0) {
            return null;
        }
        float[] cMinY = new float[compCount];
        float[] cMaxY = new float[compCount];
        float[] cMinZ = new float[compCount];
        float[] cMaxZ = new float[compCount];
        for (int c = 0; c < compCount; c++) {
            cMinY[c] = Float.MAX_VALUE;
            cMinZ[c] = Float.MAX_VALUE;
            cMaxY[c] = -Float.MAX_VALUE;
            cMaxZ[c] = -Float.MAX_VALUE;
        }
        for (int i = 0; i < n; i++) {
            int c = comp[i];
            if (c < 0) {
                continue;
            }
            cMinY[c] = Math.min(cMinY[c], minY[i]);
            cMaxY[c] = Math.max(cMaxY[c], maxY[i]);
            cMinZ[c] = Math.min(cMinZ[c], minZ[i]);
            cMaxZ[c] = Math.max(cMaxZ[c], maxZ[i]);
        }
        int best = -1;
        float bestOverlap = 0.0f;
        float bestDist = Float.MAX_VALUE;
        float[] overlap = new float[compCount];
        float[] area = new float[compCount];
        for (int c = 0; c < compCount; c++) {
            float oy = Math.max(0.0f, Math.min(
                    cMaxY[c], rectMaxY)
                    - Math.max(cMinY[c], rectMinY));
            float oz = Math.max(0.0f, Math.min(
                    cMaxZ[c], rectMaxZ)
                    - Math.max(cMinZ[c], rectMinZ));
            overlap[c] = oy * oz;
            area[c] = Math.max(0.0f, cMaxY[c] - cMinY[c])
                    * Math.max(0.0f,
                            cMaxZ[c] - cMinZ[c]);
            float cy = (cMinY[c] + cMaxY[c]) / 2.0f
                    + jointY;
            float cz = (cMinZ[c] + cMaxZ[c]) / 2.0f
                    + jointZ;
            float dist = cy * cy + cz * cz;
            if (overlap[c] > bestOverlap + 1.0e-6f
                    || (overlap[c] > 0.0f
                            && Math.abs(overlap[c]
                                    - bestOverlap)
                                    <= 1.0e-6f
                            && dist < bestDist)) {
                best = c;
                bestOverlap = overlap[c];
                bestDist = dist;
            }
        }
        hudClusterCount9177 = compCount;
        lowConfidence9177 = false;
        if (best < 0 || bestOverlap <= 0.0f) {
            return null;
        }
        /* BUILD 9.180: tiny overlap fraction with
         * another visible cluster excluded is the
         * nothing-on-screen scan; caller fails
         * open to all visible prims. */
        chosenAreaMilli9177 = Math.round(
                area[best] * 1000.0f);
        chosenOverlapMilli9177 = Math.round(
                bestOverlap * 1000.0f);
        if (Perf9180.hudLowConfidence9180(
                bestOverlap, area[best],
                compCount)) {
            lowConfidence9177 = true;
            return null;
        }
        boolean[] in = new boolean[n];
        for (int c = 0; c < compCount; c++) {
            boolean include = c == best;
            if (!include && overlap[c] > 0.0f
                    && area[c] > 0.0f
                    && overlap[c] >= 0.5f * area[c]) {
                float cy = (cMinY[c] + cMaxY[c]) / 2.0f;
                float cz = (cMinZ[c] + cMaxZ[c]) / 2.0f;
                include = cy >= rectMinY
                        && cy <= rectMaxY
                        && cz >= rectMinZ
                        && cz <= rectMaxZ;
            }
            if (include) {
                for (int i = 0; i < n; i++) {
                    if (comp[i] == c) {
                        in[i] = true;
                    }
                }
            }
        }
        chosenCentreYMilli9177 = Math.round(
                ((cMinY[best] + cMaxY[best]) / 2.0f)
                        * 1000.0f);
        chosenCentreZMilli9177 = Math.round(
                ((cMinZ[best] + cMaxZ[best]) / 2.0f)
                        * 1000.0f);
        chosenOverlapMilli9177 = Math.round(
                bestOverlap * 1000.0f);
        return in;
    }

    private static float gap9177(float[] minY,
            float[] maxY, float[] minZ, float[] maxZ,
            int a, int b) {
        float gy = Math.max(0.0f, Math.max(
                minY[a] - maxY[b], minY[b] - maxY[a]));
        float gz = Math.max(0.0f, Math.max(
                minZ[a] - maxZ[b], minZ[b] - maxZ[a]));
        return Math.max(gy, gz);
    }

    /* Hemisphere alignment for one blend
     * contribution: negate q (scratch, caller-owned)
     * when it points opposite the accumulator.
     * Returns true when flipped. Zero accumulator
     * (first contribution) never flips. */
    public static boolean alignSign9177(
            LLQuaternion acc, LLQuaternion q) {
        if (acc == null || q == null) {
            return false;
        }
        float accMag2 = acc.getX() * acc.getX()
                + acc.getY() * acc.getY()
                + acc.getZ() * acc.getZ()
                + acc.getW() * acc.getW();
        if (accMag2 <= 1.0e-8f) {
            return false;
        }
        float dot = acc.getX() * q.getX()
                + acc.getY() * q.getY()
                + acc.getZ() * q.getZ()
                + acc.getW() * q.getW();
        if (dot >= 0.0f) {
            return false;
        }
        q.setX(-q.getX());
        q.setY(-q.getY());
        q.setZ(-q.getZ());
        q.setW(-q.getW());
        signFlip9177++;
        return true;
    }

    /* Record pelvis (animated index 0) lean: angle
     * between the pelvis up axis and world up, from
     * the blended+normalised joint quaternion.
     * Magnitude only; sign of the inverse matrix
     * does not change it. */
    public static void notePelvis9177(
            LLQuaternion q) {
        if (q == null) {
            return;
        }
        float x = q.getX();
        float y = q.getY();
        float mag2 = x * x + y * y
                + q.getZ() * q.getZ()
                + q.getW() * q.getW();
        if (mag2 <= 0.0001f) {
            return;
        }
        double upZ = 1.0 - 2.0 * (x * x + y * y)
                / mag2;
        if (upZ > 1.0) {
            upZ = 1.0;
        } else if (upZ < -1.0) {
            upZ = -1.0;
        }
        long milliDeg = Math.round(Math.toDegrees(
                Math.acos(upZ)) * 1000.0);
        if (milliDeg > pelvisTiltMaxMilliDeg9177) {
            pelvisTiltMaxMilliDeg9177 = milliDeg;
        }
        pelvisLast9177 = String.format(
                java.util.Locale.US,
                "(%.3f,%.3f,%.3f,%.3f) tiltMilliDeg=%d",
                x, y, q.getZ(), q.getW(), milliDeg);
    }

    public static String hudSummary9177() {
        return "hudDraws=" + hudDraws9177
                + " viewportChosen=" + viewportChosen9177
                + " fallbackRoot=" + fallbackRoot9177
                + " clusters(last)="
                + hudClusterCount9177
                + " chosenCentreYMilli="
                + chosenCentreYMilli9177
                + " chosenCentreZMilli="
                + chosenCentreZMilli9177
                + " chosenOverlapMilli="
                + chosenOverlapMilli9177
                + " dump=" + hudDump9177;
    }

    public static String leanSummary9177() {
        return "keyClamp=" + keyClamp9177
                + " signFlip=" + signFlip9177
                + " pelvisTiltMaxMilliDeg="
                + pelvisTiltMaxMilliDeg9177
                + " pelvisLast=" + pelvisLast9177;
    }
}
