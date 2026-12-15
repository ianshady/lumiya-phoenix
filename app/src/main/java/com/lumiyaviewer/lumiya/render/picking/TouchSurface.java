package com.lumiyaviewer.lumiya.render.picking;

/* BUILD 9.32 (in-world games touch): pure touch-payload
 * maths, factored for the rig. Firestorm parity
 * (lltoolgrab.cpp send_ObjectGrab_message /
 * send_ObjectDeGrab_message, llviewerwindow.cpp
 * LLPickInfo::getSurfaceInfo): SurfaceInfo Position is the
 * pick intersection in agent/region coordinates, Normal and
 * Binormal are world-axis unit directions, ST is the raw
 * surface coordinate and UV is ST through the face texture
 * entry. Phoenix picks in prim-local unit space, so the
 * local intersection/normal/binormal are transformed here
 * by the prim world matrix and scale. GrabOffset is
 * (rootPos - primPos) rotated into the root frame by the
 * inverse root rotation -- zero for the root itself. */
public final class TouchSurface {
    private TouchSurface() {
    }

    /* Single-tap routing decision: a tap touches only a
     * non-avatar object whose prim or root handles touch
     * (Firestorm flagHandleTouch gate, lltoolpie.cpp), and
     * never a media face -- media clicks are swallowed by
     * the media layer in Firestorm, focused or not, and
     * never generate script touch. Avatar picks keep
     * hold-to-interact exactly as before. */
    public static boolean tapShouldTouch(boolean isAvatar,
            boolean mediaFace, boolean primTouchable,
            boolean rootTouchable) {
        return !isAvatar && !mediaFace
                && (primTouchable || rootTouchable);
    }

    /* Region/agent-frame intersection: worldMatrix is
     * column-major rotation+translation (no scale; scale is
     * applied separately exactly as DrawableObject.PickObject
     * unprojects the ray), local is the prim-local unit-space
     * intersection point. Returns {x, y, z}. */
    public static float[] regionPosition(float[] worldMatrix,
            float scaleX, float scaleY, float scaleZ,
            float localX, float localY, float localZ) {
        float x = localX * scaleX;
        float y = localY * scaleY;
        float z = localZ * scaleZ;
        return new float[]{
            worldMatrix[0] * x + worldMatrix[4] * y
                    + worldMatrix[8] * z + worldMatrix[12],
            worldMatrix[1] * x + worldMatrix[5] * y
                    + worldMatrix[9] * z + worldMatrix[13],
            worldMatrix[2] * x + worldMatrix[6] * y
                    + worldMatrix[10] * z + worldMatrix[14]};
    }

    /* World-axis unit direction from a prim-local direction:
     * scale first (non-uniform scale skews the direction,
     * as the geometry itself is skewed), then the world
     * rotation, then normalise. Zero stays zero. */
    public static float[] worldDirection(float[] worldMatrix,
            float scaleX, float scaleY, float scaleZ,
            float localX, float localY, float localZ) {
        float x = localX * scaleX;
        float y = localY * scaleY;
        float z = localZ * scaleZ;
        float wx = worldMatrix[0] * x + worldMatrix[4] * y
                + worldMatrix[8] * z;
        float wy = worldMatrix[1] * x + worldMatrix[5] * y
                + worldMatrix[9] * z;
        float wz = worldMatrix[2] * x + worldMatrix[6] * y
                + worldMatrix[10] * z;
        float len = (float) Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (len <= 0.0f) {
            return new float[]{0.0f, 0.0f, 0.0f};
        }
        return new float[]{wx / len, wy / len, wz / len};
    }

    /* GrabOffset: (rootPos - primPos) in the root frame.
     * Quaternion is (x, y, z, w); rotation by the inverse
     * (conjugate, unit quaternion) via v + 2*cross(q, cross(q, v)
     * + w*v) with q negated. */
    public static float[] grabOffset(
            float rootX, float rootY, float rootZ,
            float primX, float primY, float primZ,
            float qx, float qy, float qz, float qw) {
        float vx = rootX - primX;
        float vy = rootY - primY;
        float vz = rootZ - primZ;
        float ix = -qx;
        float iy = -qy;
        float iz = -qz;
        float cx = iy * vz - iz * vy + qw * vx;
        float cy = iz * vx - ix * vz + qw * vy;
        float cz = ix * vy - iy * vx + qw * vz;
        return new float[]{
            vx + 2.0f * (iy * cz - iz * cy),
            vy + 2.0f * (iz * cx - ix * cz),
            vz + 2.0f * (ix * cy - iy * cx)};
    }
}
