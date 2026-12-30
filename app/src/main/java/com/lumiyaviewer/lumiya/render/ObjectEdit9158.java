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
 * Control semantics (BUILD 9.163, Nessa: editing
 * used the screen to rotate/move from; it must use
 * the prim's own axis as the point of rotation and
 * movement). Every direction is the linkset root's
 * OWN local axis in world space, recomputed from
 * its current rotation each step -- never camera /
 * screen axes, never world axes. Colours as
 * Firestorm: local X red, Y green, Z blue, and the
 * gizmo arrows/circles align with those same local
 * axes around the root centre (the pivot).
 *  Position mode: Right/Left = local X +/-, Out/In
 *  = local Y +/-, Up/Down = local Z +/-.
 *  Rotation mode: Up/Down = about local X +/-,
 *  In/Out = about local Y +/-, Left/Right = about
 *  local Z +/-. For an unrotated prim these are
 *  exactly the 9.158 directions/signs. Pinned in
 *  Build9163SeamsTest.
 * BUILD 9.163 also adds Reset position: restore
 * the position+rotation captured at edit start,
 * one coalesced send, session stays open.
 *
 * BUILD 9.165 (Nessa, 9.164 scan: rotating an
 * object, it suddenly flips): the wire carries
 * rotation as xyz only -- w is rebuilt sim-side
 * (and in every ObjectUpdate parse here) as the
 * POSITIVE sqrt(1-x2-y2-z2). Firestorm packs via
 * LLQuaternion::packToVector3, which negates xyz
 * when w < 0 so the rebuilt w matches. Phoenix
 * sent raw xyz: once continuous rotation carried
 * the local quaternion past w = 0, the sim rebuilt
 * (xyz, +|w|) instead of (-xyz, +|w|) -- a
 * different orientation (200 deg about an axis
 * came back as 160 deg), the sim echo rendered
 * flipped, and the next local step flipped it
 * back. Fix: canonicalise to w >= 0 at the wire
 * seam (packRotation9165, used by every edit
 * send) and after every local rotation step, so
 * local, gizmo, sim and echo all agree; q and -q
 * are the same rotation, axes unchanged. Plus a
 * short stale-echo guard: for 2 s after the last
 * edit step, an ObjectUpdate for the edit target
 * re-asserts the local edit transform instead of
 * snapping the rendered prim back to the older
 * transform the echo carries (hold sends are
 * 500 ms apart, steps 80 ms).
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

    /* Gizmo centre/radius + the root's local axes,
     * written by the activity on session/step/reset
     * from the root's current rotation, read by the
     * renderer. Plain floats: a torn read is one
     * frame of gizmo offset, never a fault.
     * localAxes9163 rows: [0..2] local X in world,
     * [3..5] local Y, [6..8] local Z. */
    public static final float[] centre9158 =
            new float[3];
    public static volatile float radius9158 = 1.0f;
    public static final float[] localAxes9163 =
            {1.0f, 0.0f, 0.0f,
             0.0f, 1.0f, 0.0f,
             0.0f, 0.0f, 1.0f};

    /* Local axes of a rotation quaternion (x,y,z,w)
     * in world space: the columns of the rotation
     * matrix, i.e. where the prim's own +X/+Y/+Z
     * point. Same algebra SLObjectInfo uses for the
     * world matrix (Translate * getInverseMatrix,
     * whose columns are these axes). Degenerate /
     * non-finite quaternion falls back to identity
     * axes, never NaN into a step or the gizmo. */
    public static void axesFromQuat9163(float qx,
            float qy, float qz, float qw, float[] out) {
        float len2 = qx * qx + qy * qy + qz * qz
                + qw * qw;
        if (!(len2 > 1.0e-12f)
                || Float.isInfinite(len2)) {
            out[0] = 1.0f; out[1] = 0.0f; out[2] = 0.0f;
            out[3] = 0.0f; out[4] = 1.0f; out[5] = 0.0f;
            out[6] = 0.0f; out[7] = 0.0f; out[8] = 1.0f;
            return;
        }
        float inv = 1.0f / (float) Math.sqrt(len2);
        float x = qx * inv;
        float y = qy * inv;
        float z = qz * inv;
        float w = qw * inv;
        /* Local X in world. */
        out[0] = 1.0f - 2.0f * (y * y + z * z);
        out[1] = 2.0f * (x * y + w * z);
        out[2] = 2.0f * (x * z - w * y);
        /* Local Y in world. */
        out[3] = 2.0f * (x * y - w * z);
        out[4] = 1.0f - 2.0f * (x * x + z * z);
        out[5] = 2.0f * (y * z + w * x);
        /* Local Z in world. */
        out[6] = 2.0f * (x * z + w * y);
        out[7] = 2.0f * (y * z - w * x);
        out[8] = 1.0f - 2.0f * (x * x + y * y);
    }

    public static void setLocalAxes9163(float qx,
            float qy, float qz, float qw) {
        axesFromQuat9163(qx, qy, qz, qw,
                localAxes9163);
    }

    public static void begin9158(int localID,
            float cx, float cy, float cz, float radius,
            float qx, float qy, float qz, float qw) {
        targetLocalID9158 = localID;
        centre9158[0] = cx;
        centre9158[1] = cy;
        centre9158[2] = cz;
        setLocalAxes9163(qx, qy, qz, qw);
        /* BUILD 9.165: seed the echo-guard transform
         * (canonical; begin itself is not a step, so
         * the guard window starts already expired --
         * it arms on the first real step). */
        canonical9165(qx, qy, qz, qw, editQuat9165);
        lastStepMs9165 = 0L;
        sizeGuard9188 = false;
        radius9158 = gizmoRadius9158(radius, 0.0f);
        mode9158 = MODE_POS9158;
        active9158 = true;
        sessions9158++;
    }

    public static void end9158() {
        active9158 = false;
        sizeGuard9188 = false;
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
    /* BUILD 9.163 Reset position: resets applied. */
    public static volatile long resets9163;
    /* BUILD 9.165 flip fix counters: sends/steps
     * whose quaternion needed w-sign canonicalising,
     * and stale sim echoes re-asserted over. */
    public static volatile long canonicalised9165;
    public static volatile long echoGuarded9165;
    /* BUILD 9.165: current edit rotation (canonical
     * w >= 0) + last step time, for the echo guard.
     * centre9158 is the matching edit position. */
    public static final float[] editQuat9165 =
            {0.0f, 0.0f, 0.0f, 1.0f};
    public static volatile long lastStepMs9165;
    public static final long ECHO_GUARD_MS9165 =
            2000L;
    /* BUILD 9.188 Size: live edit scale for the
     * same stale-echo guard (a pre-size echo must
     * not snap the predicted size back), armed
     * only once a size step happens. */
    public static final float[] editScale9188 =
            {0.5f, 0.5f, 0.5f};
    public static volatile boolean sizeGuard9188;

    /* BUILD 9.165: canonical hemisphere form.
     * Writes (x,y,z,w) into out[0..3], negated as a
     * whole when w < 0 (same rotation, w >= 0);
     * returns true when it negated. Non-finite /
     * degenerate input falls back to identity,
     * never NaN into a send or the gizmo. */
    public static boolean canonical9165(float qx,
            float qy, float qz, float qw, float[] out) {
        float len2 = qx * qx + qy * qy + qz * qz
                + qw * qw;
        if (!(len2 > 1.0e-12f)
                || Float.isInfinite(len2)) {
            out[0] = 0.0f; out[1] = 0.0f;
            out[2] = 0.0f; out[3] = 1.0f;
            return false;
        }
        float inv = 1.0f / (float) Math.sqrt(len2);
        float s = qw < 0.0f ? -inv : inv;
        out[0] = qx * s;
        out[1] = qy * s;
        out[2] = qz * s;
        out[3] = qw * s;
        return qw < 0.0f;
    }

    /* BUILD 9.165: wire form of an edit rotation
     * (Firestorm packToVector3 parity): xyz of the
     * canonical w >= 0 quaternion, so the sim's
     * positive-sqrt w rebuild reproduces exactly
     * this orientation at any total angle. Returns
     * true when xyz were negated. */
    public static boolean packRotation9165(float qx,
            float qy, float qz, float qw, float[] out3) {
        float[] q = new float[4];
        boolean flipped = canonical9165(qx, qy, qz,
                qw, q);
        out3[0] = q[0];
        out3[1] = q[1];
        out3[2] = q[2];
        return flipped;
    }

    /* BUILD 9.165: record the live edit transform
     * for the echo guard (canonicalised here too,
     * so every caller is safe). */
    public static void noteEditTransform9165(
            float px, float py, float pz,
            float qx, float qy, float qz, float qw,
            long nowMs) {
        centre9158[0] = px;
        centre9158[1] = py;
        centre9158[2] = pz;
        if (canonical9165(qx, qy, qz, qw,
                editQuat9165)) {
            canonicalised9165++;
        }
        lastStepMs9165 = nowMs;
    }

    /* BUILD 9.188: record the live edit scale
     * for the echo guard and arm it. */
    public static void noteEditScale9188(
            float sx, float sy, float sz,
            long nowMs) {
        editScale9188[0] = Perf9188
                .clampSize9188(sx);
        editScale9188[1] = Perf9188
                .clampSize9188(sy);
        editScale9188[2] = Perf9188
                .clampSize9188(sz);
        sizeGuard9188 = true;
        lastStepMs9165 = nowMs;
    }

    /* BUILD 9.165 stale-echo guard decision: only
     * the active edit target, only shortly after a
     * step (a resting object's later updates, and
     * everything after Done, apply normally -- a
     * refused edit still snaps back then). */
    public static boolean echoGuard9165(
            boolean active, int targetLocalID,
            int localID, long nowMs, long lastStepMs) {
        return active && targetLocalID != 0
                && targetLocalID == localID
                && nowMs - lastStepMs >= 0L
                && nowMs - lastStepMs
                        < ECHO_GUARD_MS9165;
    }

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

    /* BUILD 9.163 position step vector for a
     * control, along the root's own local axes
     * (axes rows X/Y/Z in world): Right/Left local
     * X +/-, Out/In local Y +/-, Up/Down local
     * Z +/-. The camera plays no part: orbiting
     * the view never changes what a button does. */
    public static void stepVector9163(int control,
            float[] axes, float amountM, float[] out) {
        int axis;
        float sign;
        switch (control) {
            case CTRL_RIGHT9158:
                axis = 0; sign = 1.0f; break;
            case CTRL_LEFT9158:
                axis = 0; sign = -1.0f; break;
            case CTRL_OUT9158:
                axis = 1; sign = 1.0f; break;
            case CTRL_IN9158:
                axis = 1; sign = -1.0f; break;
            case CTRL_UP9158:
                axis = 2; sign = 1.0f; break;
            case CTRL_DOWN9158:
                axis = 2; sign = -1.0f; break;
            default:
                out[0] = 0.0f;
                out[1] = 0.0f;
                out[2] = 0.0f;
                return;
        }
        float a = sign * amountM;
        out[0] = axes[axis * 3] * a;
        out[1] = axes[axis * 3 + 1] * a;
        out[2] = axes[axis * 3 + 2] * a;
    }

    /* BUILD 9.163 rotation axis (the root's own
     * local axis in world, unit) and signed angle
     * in degrees for a control; returns the signed
     * angle, axis written to outAxis. Up/Down turn
     * about local X, In/Out about local Y,
     * Left/Right about local Z. The activity
     * premultiplies the delta about this axis
     * through the root centre, so the prim spins
     * on its own axis/pivot, and the axes are
     * recomputed from the new rotation for the
     * next step (the axis turns with the prim). */
    public static float rotationStep9163(int control,
            float[] axes, float amountDeg,
            float[] outAxis) {
        int axis;
        float sign;
        switch (control) {
            case CTRL_UP9158:
                axis = 0; sign = 1.0f; break;
            case CTRL_DOWN9158:
                axis = 0; sign = -1.0f; break;
            case CTRL_IN9158:
                axis = 1; sign = 1.0f; break;
            case CTRL_OUT9158:
                axis = 1; sign = -1.0f; break;
            case CTRL_LEFT9158:
                axis = 2; sign = 1.0f; break;
            case CTRL_RIGHT9158:
                axis = 2; sign = -1.0f; break;
            default:
                outAxis[0] = axes[6];
                outAxis[1] = axes[7];
                outAxis[2] = axes[8];
                return 0.0f;
        }
        outAxis[0] = axes[axis * 3];
        outAxis[1] = axes[axis * 3 + 1];
        outAxis[2] = axes[axis * 3 + 2];
        return sign * amountDeg;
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
                + " takes=" + takes9160
                + " resets=" + resets9163
                + " canonicalised9165="
                + canonicalised9165
                + " echoGuarded9165="
                + echoGuarded9165
                + " " + Perf9188.summary9188();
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
        resets9163 = 0L;
        canonicalised9165 = 0L;
        echoGuarded9165 = 0L;
        lastStepMs9165 = 0L;
        sizeGuard9188 = false;
        Perf9188.resetForTest();
        editQuat9165[0] = 0.0f;
        editQuat9165[1] = 0.0f;
        editQuat9165[2] = 0.0f;
        editQuat9165[3] = 1.0f;
        setLocalAxes9163(0.0f, 0.0f, 0.0f, 1.0f);
    }

    /* ---- Gizmo draw (render thread) ----
     * Position mode: three axis arrows along the
     * root's local X (red) / Y (green) / Z (blue)
     * from the centre. Rotation mode: three circles
     * about those same local axes, each in the plane
     * of the other two. BUILD 9.163: the gizmo turns
     * with the prim, it is not world-aligned.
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
            float[] ax = localAxes9163;
            if (mode9158 == MODE_ROT9158) {
                for (int axis = 0; axis < 3; axis++) {
                    int u = (axis + 1) % 3;
                    int v = (axis + 2) % 3;
                    for (int i = 0; i < 48; i++) {
                        double a = i * Math.PI * 2.0
                                / 48.0;
                        float c = (float) Math.cos(a)
                                * radius;
                        float s = (float) Math.sin(a)
                                * radius;
                        float x = centre9158[0]
                                + c * ax[u * 3]
                                + s * ax[v * 3];
                        float y = centre9158[1]
                                + c * ax[u * 3 + 1]
                                + s * ax[v * 3 + 1];
                        float z = centre9158[2]
                                + c * ax[u * 3 + 2]
                                + s * ax[v * 3 + 2];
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
                                + t * ax[axis * 3];
                        float y = centre9158[1]
                                + t * ax[axis * 3 + 1];
                        float z = centre9158[2]
                                + t * ax[axis * 3 + 2];
                        stamp9158(rc, quad, x, y, z,
                                AXIS_COLOUR9158[axis],
                                0.012f);
                    }
                    /* Arrow head: two short barbs back
                     * from the tip, offset along the
                     * other local axes. */
                    for (int barb = 0; barb < 2; barb++) {
                        int other = (axis + 1 + barb) % 3;
                        for (int i = 1; i <= 4; i++) {
                            float t = radius
                                    - radius * 0.22f
                                            * i / 4.0f;
                            float o = radius * 0.14f
                                    * i / 4.0f;
                            float x = centre9158[0]
                                    + t * ax[axis * 3]
                                    + o * ax[other * 3];
                            float y = centre9158[1]
                                    + t * ax[axis * 3 + 1]
                                    + o * ax[other * 3 + 1];
                            float z = centre9158[2]
                                    + t * ax[axis * 3 + 2]
                                    + o * ax[other * 3 + 2];
                            stamp9158(rc, quad, x, y, z,
                                    AXIS_COLOUR9158[axis],
                                    0.012f);
                            stamp9158(rc, quad,
                                    x - 2.0f * o
                                            * ax[other * 3],
                                    y - 2.0f * o
                                            * ax[other * 3 + 1],
                                    z - 2.0f * o
                                            * ax[other * 3 + 2],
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
