package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.Matrix;

/* BUILD 9.158: rezzed-object edit controls (Nessa:
 * axis move up/down/left/right, pos/rot toggle,
 * flight arrows in/out near/far, hold continuous /
 * tap small increments, Done returns the HUD to
 * normal and releases the object, rotation circles /
 * position arrows on the object by mode).
 *
 * This class holds the edit-session state shared by
 * the on-screen panel (ui/render/ObjectEditPanel9158,
 * UI thread) and the gizmo draw (render thread), the
 * pure step math, and the gizmo itself. The panel
 * owns touch/repeat; WorldViewActivity owns the
 * session lifecycle and sending; the renderer calls
 * drawGizmo9158 after the picked-object highlight.
 *
 * Control semantics (screen-relative, mobile-first;
 * Firestorm's gizmo axes are world X/Y/Z and the
 * gizmo drawn here keeps those colours -- X red,
 * Y green, Z blue):
 *  Position mode: Up/Down = world Z +/-, Left/Right
 *  = camera-right -/+, In = toward the camera
 *  (nearer), Out = away from the camera (farther),
 *  both horizontal so In/Out never changes height.
 *  Rotation mode: Up/Down = pitch about camera-right,
 *  Left/Right = yaw about world Z, In/Out = roll
 *  about camera-forward. Sign conventions are pinned
 *  in Build9158EditSeamsTest.
 *
 * Tap = one small increment; hold = continuous
 * repeats at a larger step (panel timing). */
public final class ObjectEdit9158 {
    private ObjectEdit9158() {
    }

    public static final int MODE_POS9158 = 0;
    public static final int MODE_ROT9158 = 1;

    public static final int CTRL_UP9158 = 0;
    public static final int CTRL_DOWN9158 = 1;
    public static final int CTRL_LEFT9158 = 2;
    public static final int CTRL_RIGHT9158 = 3;
    public static final int CTRL_IN9158 = 4;
    public static final int CTRL_OUT9158 = 5;

    /* Tap increments: 5 cm / 1 degree. Hold repeats:
     * 10 cm / 2 degrees per repeat tick. */
    public static final float TAP_POS_M9158 = 0.05f;
    public static final float HOLD_POS_M9158 = 0.10f;
    public static final float TAP_ROT_DEG9158 = 1.0f;
    public static final float HOLD_ROT_DEG9158 = 2.0f;

    public static volatile boolean active9158;
    public static volatile int mode9158 = MODE_POS9158;
    public static volatile int targetLocalID9158;
    public static volatile long steps9158;
    public static volatile long sessions9158;
    /* BUILD 9.159 disconnect fix counters: network
     * sends vs steps coalesced locally. */
    public static volatile long sends9159;
    public static volatile long coalesced9159;

    /* BUILD 9.159: Firestorm parity for edit traffic.
     * LLManipTranslate/LLManipRotate send NOTHING
     * during a drag -- one MultipleObjectUpdate on
     * mouse-up (llmaniptranslate.cpp handleMouseUp,
     * llmaniprotate.cpp handleMouseUp); LLManipScale
     * throttles to 10/s (UPDATE_DELAY 0.1). 9.158
     * streamed a legacy ObjectPosition/ObjectRotation
     * every 80 ms hold repeat plus reliable tap and
     * reliable release/Done duplicates -- each one
     * makes the sim broadcast an ObjectUpdate, and
     * Nessa was disconnected while using the tools.
     * 9.159: steps are local prediction only; the
     * network send is one MultipleObjectUpdate on
     * button release / Done (reliable), plus at most
     * one unreliable send per HOLD_SEND_MS9159 during
     * a long hold so the sim/others track roughly. */
    public static final long HOLD_SEND_MS9159 = 500L;
    /* MultipleObjectUpdate Type flags (Firestorm
     * llselectmgr.h): position | rotation | linked
     * sets (apply to the whole linkset from root). */
    public static final int UPD_TYPE9159 =
            0x01 | 0x02 | 0x08;

    /* Pure coalescing seam: a hold step may send
     * only when the hold interval has elapsed since
     * the last network send. Tap steps never send
     * (release flush sends the resting transform). */
    public static boolean holdSendDue9159(
            boolean hold, long nowMs, long lastSendMs) {
        return hold && nowMs - lastSendMs
                >= HOLD_SEND_MS9159;
    }

    /* Gizmo centre/radius + camera axes, written by
     * the activity (centre/radius on session/step) and
     * the renderer (axes each frame from the live
     * camera), read by both. Plain floats: a torn read
     * is one frame of gizmo offset, never a fault. */
    public static final float[] centre9158 =
            new float[3];
    public static volatile float radius9158 = 1.0f;
    public static final float[] camRight9158 =
            new float[]{1.0f, 0.0f, 0.0f};
    public static final float[] camForward9158 =
            new float[]{0.0f, 1.0f, 0.0f};

    public static void begin9158(int localID,
            float cx, float cy, float cz, float radius) {
        targetLocalID9158 = localID;
        centre9158[0] = cx;
        centre9158[1] = cy;
        centre9158[2] = cz;
        radius9158 = gizmoRadius9158(radius, 0.0f);
        mode9158 = MODE_POS9158;
        active9158 = true;
        sessions9158++;
    }

    public static void end9158() {
        active9158 = false;
        targetLocalID9158 = 0;
        mode9158 = MODE_POS9158;
    }

    /* Gizmo radius: a bit larger than the object,
     * floored so small prims still show a gizmo and
     * capped against camera distance so a huge
     * linkset's gizmo stays on screen. distM <= 0 =
     * unknown, no cap. */
    public static float gizmoRadius9158(
            float objRadiusM, float distM) {
        float r = Math.max(0.4f, objRadiusM * 1.3f);
        if (distM > 0.0f) {
            r = Math.min(r, Math.max(0.4f,
                    distM * 0.35f));
        }
        return r;
    }

    /* Rezzed-object eligibility: a placed prim/linkset
     * root, never an avatar, never a worn/HUD
     * attachment (parent is an avatar or the object
     * itself is flagged attachment). */
    public static boolean eligible9158(boolean isAvatar,
            boolean isAttachment, boolean parentIsAvatar,
            int localID) {
        return !isAvatar && !isAttachment
                && !parentIsAvatar && localID != 0;
    }

    /* BUILD 9.160 movement increments (Nessa: "we
     * also need a pull down menu for movement
     * increment increases and decreases"). The
     * panel pull-down selects one step per mode;
     * tap = the selected increment, hold repeats
     * at twice it (capped), preserving the 9.158
     * tap-small / hold-continuous feel. Defaults
     * are the 9.158/9.159 values (5 cm / 1 deg tap,
     * 10 cm / 2 deg hold). Indices persist for the
     * process so the menu remembers her choice
     * between edit sessions. */
    public static final float[] POS_STEPS9160 =
            {0.01f, 0.025f, 0.05f, 0.10f, 0.25f,
             0.50f, 1.0f};
    public static final String[] POS_STEP_LABELS9160 =
            {"1 cm", "2.5 cm", "5 cm", "10 cm",
             "25 cm", "50 cm", "1 m"};
    public static final float[] ROT_STEPS9160 =
            {0.1f, 0.5f, 1.0f, 2.0f, 5.0f, 15.0f,
             45.0f};
    public static final String[] ROT_STEP_LABELS9160 =
            {"0.1\u00B0", "0.5\u00B0", "1\u00B0",
             "2\u00B0", "5\u00B0", "15\u00B0",
             "45\u00B0"};
    public static volatile int posStepIndex9160 = 2;
    public static volatile int rotStepIndex9160 = 2;
    /* BUILD 9.160 Take: confirmed takes sent. */
    public static volatile long takes9160;

    public static int clampStepIndex9160(int mode,
            int index) {
        int n = mode == MODE_ROT9158
                ? ROT_STEPS9160.length
                : POS_STEPS9160.length;
        return Math.max(0, Math.min(n - 1, index));
    }

    public static float stepAmount9160(int mode,
            boolean hold, int posIndex, int rotIndex) {
        if (mode == MODE_ROT9158) {
            float step = ROT_STEPS9160[
                    clampStepIndex9160(mode, rotIndex)];
            return hold ? Math.min(45.0f, step * 2.0f)
                    : step;
        }
        float step = POS_STEPS9160[
                clampStepIndex9160(mode, posIndex)];
        return hold ? Math.min(1.0f, step * 2.0f)
                : step;
    }

    public static float stepAmount9158(int mode,
            boolean hold) {
        return stepAmount9160(mode, hold,
                posStepIndex9160, rotStepIndex9160);
    }

    /* Position step vector for a control. right and
     * forward are horizontal unit vectors. */
    public static void stepVector9158(int control,
            float[] right, float[] forward,
            float amountM, float[] out) {
        out[0] = 0.0f;
        out[1] = 0.0f;
        out[2] = 0.0f;
        switch (control) {
            case CTRL_UP9158:
                out[2] = amountM;
                break;
            case CTRL_DOWN9158:
                out[2] = -amountM;
                break;
            case CTRL_LEFT9158:
                out[0] = -right[0] * amountM;
                out[1] = -right[1] * amountM;
                break;
            case CTRL_RIGHT9158:
                out[0] = right[0] * amountM;
                out[1] = right[1] * amountM;
                break;
            case CTRL_IN9158:
                out[0] = -forward[0] * amountM;
                out[1] = -forward[1] * amountM;
                break;
            case CTRL_OUT9158:
                out[0] = forward[0] * amountM;
                out[1] = forward[1] * amountM;
                break;
            default:
                break;
        }
    }

    /* Rotation axis (unit) and signed angle in
     * degrees for a control; returns the signed
     * angle, axis written to outAxis. */
    public static float rotationStep9158(int control,
            float[] right, float[] forward,
            float amountDeg, float[] outAxis) {
        switch (control) {
            case CTRL_UP9158:
                outAxis[0] = right[0];
                outAxis[1] = right[1];
                outAxis[2] = 0.0f;
                return amountDeg;
            case CTRL_DOWN9158:
                outAxis[0] = right[0];
                outAxis[1] = right[1];
                outAxis[2] = 0.0f;
                return -amountDeg;
            case CTRL_LEFT9158:
                outAxis[0] = 0.0f;
                outAxis[1] = 0.0f;
                outAxis[2] = 1.0f;
                return amountDeg;
            case CTRL_RIGHT9158:
                outAxis[0] = 0.0f;
                outAxis[1] = 0.0f;
                outAxis[2] = 1.0f;
                return -amountDeg;
            case CTRL_IN9158:
                outAxis[0] = forward[0];
                outAxis[1] = forward[1];
                outAxis[2] = 0.0f;
                return amountDeg;
            case CTRL_OUT9158:
                outAxis[0] = forward[0];
                outAxis[1] = forward[1];
                outAxis[2] = 0.0f;
                return -amountDeg;
            default:
                outAxis[0] = 0.0f;
                outAxis[1] = 0.0f;
                outAxis[2] = 1.0f;
                return 0.0f;
        }
    }

    /* Horizontal camera right/forward from camera and
     * target positions (forward = camera -> target,
     * flattened; right = forward x up... in SL Z-up
     * right = (forward.y, -forward.x) normalised --
     * the far-object rect convention). Degenerate
     * (camera over target) keeps the previous axes. */
    public static boolean updateCameraAxes9158(
            float camX, float camY,
            float cx, float cy) {
        float fx = cx - camX;
        float fy = cy - camY;
        float len = (float) Math.sqrt(fx * fx + fy * fy);
        if (!(len > 0.01f)) {
            return false;
        }
        fx /= len;
        fy /= len;
        camForward9158[0] = fx;
        camForward9158[1] = fy;
        camForward9158[2] = 0.0f;
        camRight9158[0] = fy;
        camRight9158[1] = -fx;
        camRight9158[2] = 0.0f;
        return true;
    }

    public static String summary9158() {
        return "objectEdit9158 active="
                + (active9158 ? 1 : 0)
                + " mode=" + (mode9158 == MODE_ROT9158
                        ? "rot" : "pos")
                + " target=" + targetLocalID9158
                + " steps=" + steps9158
                + " sessions=" + sessions9158
                + " sends=" + sends9159
                + " coalesced=" + coalesced9159
                + " step="
                + (mode9158 == MODE_ROT9158
                        ? ROT_STEP_LABELS9160[
                                clampStepIndex9160(
                                        mode9158,
                                        rotStepIndex9160)]
                        : POS_STEP_LABELS9160[
                                clampStepIndex9160(
                                        mode9158,
                                        posStepIndex9160)])
                + " takes=" + takes9160;
    }

    public static void resetForTest() {
        active9158 = false;
        mode9158 = MODE_POS9158;
        targetLocalID9158 = 0;
        steps9158 = 0L;
        sessions9158 = 0L;
        sends9159 = 0L;
        coalesced9159 = 0L;
        radius9158 = 1.0f;
        posStepIndex9160 = 2;
        rotStepIndex9160 = 2;
        takes9160 = 0L;
    }

    /* ---- Gizmo draw (render thread) ----
     * Position mode: three axis arrows (X red, Y
     * green, Z blue) from the centre. Rotation mode:
     * three circles (about X red in the YZ plane,
     * about Y green in XZ, about Z blue in XY).
     * Drawn as small colourised quads through the
     * existing QuadProgram (no new shader): each
     * gizmo point is projected CPU-side with the live
     * MVP and stamped as a small NDC quad at its
     * depth. Depth test on, depth write off, so the
     * gizmo sits on the object without occluding the
     * scene; all state restored. GL20+ only; basic
     * tier simply has no gizmo (panel still works). */
    private static int whiteTex9158;
    private static int whiteTexContext9158;

    private static final float[][] AXIS_COLOUR9158 = {
            {1.0f, 0.25f, 0.25f},
            {0.25f, 1.0f, 0.25f},
            {0.35f, 0.55f, 1.0f}};

    public static void drawGizmo9158(RenderContext rc) {
        if (!active9158 || rc == null
                || !rc.getHasGL20()) {
            return;
        }
        try {
            com.lumiyaviewer.lumiya.render.shaders
                    .QuadProgram quad =
                    rc.getQuadProgram();
            if (quad == null) {
                return;
            }
            updateCameraAxes9158(
                    rc.frameCamera.getX(),
                    rc.frameCamera.getY(),
                    centre9158[0], centre9158[1]);
            int contextId = System.identityHashCode(rc);
            if (contextId != whiteTexContext9158) {
                whiteTexContext9158 = contextId;
                whiteTex9158 = 0;
            }
            if (whiteTex9158 == 0) {
                int[] ids = new int[1];
                GLES20.glGenTextures(1, ids, 0);
                whiteTex9158 = ids[0];
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,
                        whiteTex9158);
                GLES20.glTexParameteri(
                        GLES20.GL_TEXTURE_2D,
                        GLES20.GL_TEXTURE_MIN_FILTER,
                        GLES20.GL_NEAREST);
                GLES20.glTexParameteri(
                        GLES20.GL_TEXTURE_2D,
                        GLES20.GL_TEXTURE_MAG_FILTER,
                        GLES20.GL_NEAREST);
                java.nio.ByteBuffer px =
                        java.nio.ByteBuffer.allocateDirect(4);
                px.put((byte) 255).put((byte) 255)
                        .put((byte) 255).put((byte) 255);
                px.position(0);
                GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D,
                        0, GLES20.GL_RGBA, 1, 1, 0,
                        GLES20.GL_RGBA,
                        GLES20.GL_UNSIGNED_BYTE, px);
            }
            float dist = (float) Math.sqrt(
                    Math.pow(centre9158[0]
                            - rc.frameCamera.getX(), 2)
                    + Math.pow(centre9158[1]
                            - rc.frameCamera.getY(), 2)
                    + Math.pow(centre9158[2]
                            - rc.frameCamera.getZ(), 2));
            float radius = gizmoRadius9158(
                    radius9158 / 1.3f, dist);
            boolean prevBlend = GLES20.glIsEnabled(
                    GLES20.GL_BLEND);
            boolean prevCull = GLES20.glIsEnabled(
                    GLES20.GL_CULL_FACE);
            rc.getQuad().PrepareDrawQuads(rc);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,
                    whiteTex9158);
            GLES20.glUniform1i(quad.sTexture, 0);
            GLES20.glUniform1i(quad.uColorize, 1);
            GLES20.glUniform3f(quad.uPostTranslate,
                    0.0f, 0.0f, 0.0f);
            GLES20.glDisable(GLES20.GL_CULL_FACE);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glDepthMask(false);
            if (mode9158 == MODE_ROT9158) {
                for (int axis = 0; axis < 3; axis++) {
                    for (int i = 0; i < 48; i++) {
                        double a = i * Math.PI * 2.0
                                / 48.0;
                        float c = (float) Math.cos(a)
                                * radius;
                        float s = (float) Math.sin(a)
                                * radius;
                        float x = centre9158[0];
                        float y = centre9158[1];
                        float z = centre9158[2];
                        if (axis == 0) {
                            y += c; z += s;
                        } else if (axis == 1) {
                            x += c; z += s;
                        } else {
                            x += c; y += s;
                        }
                        stamp9158(rc, quad, x, y, z,
                                AXIS_COLOUR9158[axis],
                                0.012f);
                    }
                }
            } else {
                for (int axis = 0; axis < 3; axis++) {
                    for (int i = 0; i <= 16; i++) {
                        float t = radius * i / 16.0f;
                        float x = centre9158[0]
                                + (axis == 0 ? t : 0.0f);
                        float y = centre9158[1]
                                + (axis == 1 ? t : 0.0f);
                        float z = centre9158[2]
                                + (axis == 2 ? t : 0.0f);
                        stamp9158(rc, quad, x, y, z,
                                AXIS_COLOUR9158[axis],
                                0.012f);
                    }
                    /* Arrow head: two short barbs back
                     * from the tip along the other axes. */
                    for (int barb = 0; barb < 2; barb++) {
                        int other = (axis + 1 + barb) % 3;
                        for (int i = 1; i <= 4; i++) {
                            float t = radius
                                    - radius * 0.22f
                                            * i / 4.0f;
                            float o = radius * 0.14f
                                    * i / 4.0f;
                            float[] p = {
                                    centre9158[0],
                                    centre9158[1],
                                    centre9158[2]};
                            p[axis] += t;
                            p[other] += o;
                            stamp9158(rc, quad, p[0],
                                    p[1], p[2],
                                    AXIS_COLOUR9158[axis],
                                    0.012f);
                            p[other] -= 2.0f * o;
                            stamp9158(rc, quad, p[0],
                                    p[1], p[2],
                                    AXIS_COLOUR9158[axis],
                                    0.012f);
                        }
                    }
                }
            }
            GLES20.glDepthMask(true);
            if (prevCull) {
                GLES20.glEnable(GLES20.GL_CULL_FACE);
            }
            if (!prevBlend) {
                GLES20.glDisable(GLES20.GL_BLEND);
            }
            rc.getQuad().EndDrawQuads(rc);
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
        } catch (Throwable t) {
            /* Gizmo is decoration; never break a frame. */
            try {
                GLES20.glDepthMask(true);
                rc.setCurPrimProgram(null);
                rc.clearFaceTexture();
            } catch (Throwable ignored) {
            }
        }
    }

    private static final float[] STAMP_V9158 =
            new float[8];

    private static void stamp9158(RenderContext rc,
            com.lumiyaviewer.lumiya.render.shaders
                    .QuadProgram quad,
            float x, float y, float z,
            float[] colour, float sizeNdc) {
        float[] v = STAMP_V9158;
        v[0] = x;
        v[1] = y;
        v[2] = z;
        v[3] = 1.0f;
        Matrix.multiplyMV(v, 4,
                rc.modelViewMatrix.getMMatrix(),
                rc.modelViewMatrix.getMTop(), v, 0);
        if (!(v[7] > 0.01f)) {
            return;
        }
        GLES20.glUniform3f(quad.uPreTranslate,
                v[4] / v[7], v[5] / v[7], v[6] / v[7]);
        GLES20.glUniform3f(quad.uScale,
                sizeNdc, sizeNdc, 1.0f);
        GLES20.glUniform4f(quad.uColor,
                colour[0], colour[1], colour[2], 1.0f);
        rc.getQuad().DrawQuad(rc);
    }
}
