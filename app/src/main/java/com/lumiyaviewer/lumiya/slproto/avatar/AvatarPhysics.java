package com.lumiyaviewer.lumiya.slproto.avatar;

/* BUILD 9.77: avatar jiggle physics, Firestorm model
 * (indra/newview/llphysicsmotion.cpp + avatar_lad.xml).
 *
 * Six independent 1-DOF spring/damper integrators in
 * parameter space p in [0,1] (rest 0.5): breast in/out,
 * breast up/down, breast left/right (reference joint
 * mChest), butt up/down, butt left/right, belly up/down
 * (mPelvis). Output is a driven-morph translation of the
 * LEFT_PEC / RIGHT_PEC / BELLY / BUTT collision volumes
 * only, so rigged mesh weighted to those volumes moves;
 * the system body (morph targets) and rigid pec attachment
 * points do not -- same scope as Firestorm.
 *
 * Formulas, direction vectors, driven weights and morph
 * offsets are copied from Firestorm exactly (signs are
 * load-bearing): joint velocity = projected displacement
 * * 100 / (dt * 30); joint acceleration smoothed 1/3 new
 * + 2/3 old over (dt * 30); forces spring / inertial gain
 * / gravity (projected +Z) / damping / drag (same sign as
 * joint velocity, an inertial-lag term); semi-implicit
 * Euler substeps of at most 0.05 s; driven weight =
 * k * MaxEffect * (p - 0.5) with k = 6 breast UD, 2.5
 * breast IO, 4 breast LR, 2 belly/butt, unclamped to the
 * driven range as Firestorm requests it. Deliberate
 * deviations: p/v initialise to 0.5/0 (Firestorm starts p
 * at 0 with uninitialised velocity), and a dt > 1 s gap
 * re-primes kinematics instead of spiking on the next
 * frame.
 *
 * Behaviour params are the physics wearable's ids
 * 10000-10032. Own avatar: real worn WT_PHYSICS values
 * arrive through the static side channel below (the 218
 * appearance array has no room for them). Remote avatars:
 * AvatarAppearance bytes beyond 218 are NOT safely
 * mappable to physics params -- Phoenix's 218 positional
 * order is not Firestorm's LAD transmitted order (it
 * includes the group-3 wrinkle params and excludes Hover
 * / AppearanceMessage_Version, while Firestorm places
 * 10000-10032 at transmitted positions 216-248, i.e.
 * inside, not after, the 218) -- so remote values are not
 * parsed positionally without a live capture proving the
 * layout.
 *
 * Phoenix default (documented product decision): when no
 * wearable MaxEffect is non-zero, each axis uses the LAD
 * defaults with a synthesized MaxEffect of
 * 0.5 * strengthScale, so physics is visible without a
 * physics wearable and the viewer's Physics strength
 * selector controls the amount. When any wearable
 * MaxEffect is non-zero, wearable values govern per axis
 * (zero axes stay zero) and strength scales them.
 * Strength scale: Off 0 / Low 0.5 / Default 1 / High 1.5.
 * Toggle off or strength Off resets to exact zero offsets.
 *
 * One instance per DrawableAvatar (real avatars only).
 * Control avatars / animated linksets never construct one
 * and their bones keep the default exact-zero offset. */
public final class AvatarPhysics {

    public static final int MOTION_BREAST_IO = 0;
    public static final int MOTION_BREAST_UD = 1;
    public static final int MOTION_BREAST_LR = 2;
    public static final int MOTION_BUTT_UD = 3;
    public static final int MOTION_BUTT_LR = 4;
    public static final int MOTION_BELLY_UD = 5;

    public static final int CV_LEFT_PEC = 0;
    public static final int CV_RIGHT_PEC = 1;
    public static final int CV_BELLY = 2;
    public static final int CV_BUTT = 3;

    /* Motion direction in reference-joint local space and
     * which joint drives it (0 = mChest, 1 = mPelvis),
     * Firestorm LLPhysicsMotionController::onInitialize. */
    private static final float[][] DIRECTION = {
        {-1f, 0f, 0f},   // breast in/out
        {0f, 0f, 1f},    // breast up/down
        {0f, -1f, 0f},   // breast left/right
        {0f, 0f, -1f},   // butt up/down
        {0f, -1f, 0f},   // butt left/right
        {0f, 0f, -1f},   // belly up/down
    };
    private static final int[] JOINT = {0, 0, 0, 1, 1, 1};
    /* Driven weight per unit MaxEffect*(p-0.5). */
    private static final float[] DRIVEN_K = {
        2.5f, 6f, 4f, 2f, 2f, 2f};

    /* Wearable param ids per motion: shared mass/gravity/
     * drag ids and per-axis max/spring/gain/damping ids,
     * as offsets from 10000. */
    private static final int[] MASS_ID = {0, 0, 0, 18, 18, 11};
    private static final int[] GRAVITY_ID = {1, 1, 1, 19, 19, 12};
    private static final int[] DRAG_ID = {2, 2, 2, 20, 20, 13};
    private static final int[] MAX_ID = {7, 3, 29, 21, 25, 14};
    private static final int[] SPRING_ID = {8, 4, 30, 22, 26, 15};
    private static final int[] GAIN_ID = {9, 5, 31, 23, 27, 16};
    private static final int[] DAMPING_ID = {10, 6, 32, 24, 28, 17};

    /* LAD defaults and ranges (avatar_lad.xml). */
    private static final float DEF_MASS = 0.1f;
    private static final float DEF_GRAVITY = 0f;
    private static final float DEF_DRAG = 1f;
    private static final float DEF_SPRING = 10f;
    private static final float DEF_GAIN = 10f;
    private static final float DEF_DAMPING = 0.2f;

    private static final float REST = 0.5f;
    private static final float SETTLE_EPS = 0.002f;

    private final float[] position = new float[6];
    private final float[] velocity = new float[6];
    private final float[] equilibrium = new float[6];
    private final float[] prevJointVelocity = new float[6];
    private final float[] prevJointAcceleration = new float[6];
    private final float[] offsets = new float[12];
    private final float[] prevChestPos = new float[3];
    private final float[] prevPelvisPos = new float[3];
    private boolean primed;

    /* Own worn WT_PHYSICS params (ids 10000-10032 as
     * indices 0-32, NaN = absent), published by
     * SLAvatarAppearance; null = no physics wearable.
     * Replaced wholesale on publish, never mutated after,
     * so the render thread can read the reference. */
    private static volatile float[] ownWearableParams;

    public static void setOwnWearableParams(float[] params) {
        ownWearableParams = params;
    }

    public static float[] ownWearableParams() {
        return ownWearableParams;
    }

    public AvatarPhysics() {
        reset();
    }

    /* Toggle off / discontinuity: exact zero offsets,
     * rest state, kinematics unprimed. */
    public void reset() {
        for (int i = 0; i < 6; i++) {
            position[i] = REST;
            velocity[i] = 0f;
            equilibrium[i] = REST;
            prevJointVelocity[i] = 0f;
            prevJointAcceleration[i] = 0f;
        }
        for (int i = 0; i < offsets.length; i++) {
            offsets[i] = 0f;
        }
        primed = false;
    }

    public float position(int motion) {
        return position[motion];
    }

    public float velocity(int motion) {
        return velocity[motion];
    }

    public float offsetX(int cv) {
        return offsets[cv * 3];
    }

    public float offsetY(int cv) {
        return offsets[cv * 3 + 1];
    }

    public float offsetZ(int cv) {
        return offsets[cv * 3 + 2];
    }

    public boolean hasNonZeroOffsets() {
        for (float o : offsets) {
            if (o != 0f) {
                return true;
            }
        }
        return false;
    }

    /* True while any motion is still travelling or displaced
     * from its (gravity) equilibrium: the animate gate term
     * that keeps a remote avatar composing and uploading its
     * palette until physics settles. */
    public boolean isUnsettled() {
        for (int i = 0; i < 6; i++) {
            if (Math.abs(velocity[i]) > SETTLE_EPS
                    || Math.abs(position[i] - equilibrium[i])
                            > SETTLE_EPS) {
                return true;
            }
        }
        return false;
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static float param(float[] wearable, int idOffset,
            float def, float lo, float hi) {
        if (wearable == null || idOffset >= wearable.length) {
            return def;
        }
        float v = wearable[idOffset];
        if (Float.isNaN(v) || Float.isInfinite(v)) {
            return def;
        }
        return clamp(v, lo, hi);
    }

    /* Step all six motions.
     * dt: seconds since the previous step for this avatar.
     * chestPos/pelvisPos: reference joint world positions.
     * chestRot/pelvisRot: joint world rotation as column-
     * major 3x3 basis (local X axis = elements 0-2, Y = 3-5,
     * Z = 6-8).
     * strengthScale: viewer strength (0 / 0.5 / 1 / 1.5).
     * wearable: ids 10000-10032 at indices 0-32, NaN absent,
     * or null for defaults + synthesized MaxEffect. */
    public void update(float dt, float[] chestPos, float[] chestRot,
            float[] pelvisPos, float[] pelvisRot,
            float strengthScale, float[] wearable) {
        if (chestPos == null || pelvisPos == null
                || chestRot == null || pelvisRot == null) {
            return;
        }
        if (!primed || dt <= 0f || dt > 1f) {
            /* First frame, non-increasing time, or a gap
             * (teleport / offscreen / stall): re-prime
             * kinematics, do not integrate across it. */
            System.arraycopy(chestPos, 0, prevChestPos, 0, 3);
            System.arraycopy(pelvisPos, 0, prevPelvisPos, 0, 3);
            for (int i = 0; i < 6; i++) {
                prevJointVelocity[i] = 0f;
                prevJointAcceleration[i] = 0f;
            }
            primed = true;
            return;
        }

        boolean anyWearableMax = false;
        float[] wearableMax = new float[6];
        for (int i = 0; i < 6; i++) {
            wearableMax[i] = param(wearable, MAX_ID[i], 0f, 0f, 3f);
            if (wearableMax[i] > 0f) {
                anyWearableMax = true;
            }
        }

        int steps = (int) (dt / 0.05f) + 1;
        float step = dt / steps;

        for (int i = 0; i < 6; i++) {
            float mass = param(wearable, MASS_ID[i], DEF_MASS, 0.1f, 1f);
            float gravity = param(wearable, GRAVITY_ID[i],
                    DEF_GRAVITY, 0f, 30f);
            float drag = param(wearable, DRAG_ID[i], DEF_DRAG, 0f, 10f);
            float spring = param(wearable, SPRING_ID[i],
                    DEF_SPRING, 0f, 100f);
            float gain = param(wearable, GAIN_ID[i], DEF_GAIN, 1f, 100f);
            float damping = param(wearable, DAMPING_ID[i],
                    DEF_DAMPING, 0f, 1f);
            float maxEffect = anyWearableMax
                    ? wearableMax[i] * strengthScale
                    : 0.5f * strengthScale;

            float[] jointPos = JOINT[i] == 0 ? chestPos : pelvisPos;
            float[] prevPos = JOINT[i] == 0 ? prevChestPos : prevPelvisPos;
            float[] rot = JOINT[i] == 0 ? chestRot : pelvisRot;
            float[] dir = DIRECTION[i];
            /* Direction in world: dir rotated by joint world
             * rotation, normalised (Firestorm toLocal). */
            float dx = dir[0] * rot[0] + dir[1] * rot[3] + dir[2] * rot[6];
            float dy = dir[0] * rot[1] + dir[1] * rot[4] + dir[2] * rot[7];
            float dz = dir[0] * rot[2] + dir[1] * rot[5] + dir[2] * rot[8];
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len <= 0f || Float.isNaN(len)) {
                continue;
            }
            dx /= len;
            dy /= len;
            dz /= len;

            float jointVelocity = (((jointPos[0] - prevPos[0]) * dx
                    + (jointPos[1] - prevPos[1]) * dy
                    + (jointPos[2] - prevPos[2]) * dz) * 100f)
                    / (dt * 30f);
            float accelRaw = (jointVelocity - prevJointVelocity[i])
                    / (dt * 30f);
            float jointAcceleration = accelRaw / 3f
                    + prevJointAcceleration[i] * 2f / 3f;
            /* Gravity force projects world +Z (up) onto the
             * motion direction, Firestorm sign convention. */
            float gravityLocal = dz;
            equilibrium[i] = spring > 0f
                    ? REST + (gravityLocal * gravity * mass) / spring
                    : REST;

            if (maxEffect == 0f) {
                position[i] = REST;
                velocity[i] = 0f;
            } else {
                for (int s = 0; s < steps; s++) {
                    float p = clamp(position[i], 0f, 1f);
                    float force = gain * (jointAcceleration * mass)
                            + gravityLocal * gravity * mass
                            - (p - REST) * spring
                            - damping * velocity[i]
                            + 0.5f * drag * jointVelocity * jointVelocity
                                    * (jointVelocity >= 0f ? 1f : -1f);
                    float vNew = clamp(velocity[i] + (force / mass) * step,
                            -100f, 100f);
                    float pNew = p + vNew * step;
                    if ((pNew < 0f && vNew < 0f)
                            || (pNew > 1f && vNew > 0f)) {
                        vNew = 0f;
                    }
                    if (Float.isNaN(pNew) || Float.isNaN(vNew)) {
                        pNew = REST;
                        vNew = 0f;
                        jointVelocity = 0f;
                        jointAcceleration = 0f;
                    }
                    position[i] = pNew;
                    velocity[i] = vNew;
                }
                /* Settle snap: at equilibrium with no travel
                 * left, pin exactly so a frozen remote palette
                 * holds the exact rest (or gravity-sag) offset
                 * and the animate gate can close. */
                if (Math.abs(velocity[i]) <= SETTLE_EPS
                        && Math.abs(position[i] - equilibrium[i])
                                <= SETTLE_EPS
                        && Math.abs(jointVelocity) <= SETTLE_EPS
                        && Math.abs(jointAcceleration) <= SETTLE_EPS) {
                    position[i] = equilibrium[i];
                    velocity[i] = 0f;
                }
            }
            prevJointVelocity[i] = jointVelocity;
            prevJointAcceleration[i] = jointAcceleration;
        }

        System.arraycopy(chestPos, 0, prevChestPos, 0, 3);
        System.arraycopy(pelvisPos, 0, prevPelvisPos, 0, 3);
        computeOffsets(strengthScale, wearableMax, anyWearableMax);
    }

    private void computeOffsets(float strengthScale,
            float[] wearableMax, boolean anyWearableMax) {
        for (int i = 0; i < offsets.length; i++) {
            offsets[i] = 0f;
        }
        float[] weight = new float[6];
        for (int i = 0; i < 6; i++) {
            float maxEffect = anyWearableMax
                    ? wearableMax[i] * strengthScale
                    : 0.5f * strengthScale;
            float p = clamp(position[i], 0f, 1f);
            weight[i] = DRIVEN_K[i] * maxEffect * (p - REST);
        }
        /* Driven volume-morph translations (avatar_lad.xml
         * 1200-1207), metres per unit driven weight. */
        // Breast in/out (1201): mirrored Y, toward centre.
        offsets[CV_LEFT_PEC * 3 + 1] += -0.026f * weight[MOTION_BREAST_IO];
        offsets[CV_RIGHT_PEC * 3 + 1] += 0.026f * weight[MOTION_BREAST_IO];
        // Breast up/down (1200): both pecs Z.
        offsets[CV_LEFT_PEC * 3 + 2] += -0.01f * weight[MOTION_BREAST_UD];
        offsets[CV_RIGHT_PEC * 3 + 2] += -0.01f * weight[MOTION_BREAST_UD];
        // Breast left/right (1207): both pecs Y.
        offsets[CV_LEFT_PEC * 3 + 1] += 0.03f * weight[MOTION_BREAST_LR];
        offsets[CV_RIGHT_PEC * 3 + 1] += 0.03f * weight[MOTION_BREAST_LR];
        // Butt up/down (1205) / left/right (1206).
        offsets[CV_BUTT * 3 + 2] += 0.05f * weight[MOTION_BUTT_UD];
        offsets[CV_BUTT * 3 + 1] += 0.05f * weight[MOTION_BUTT_LR];
        // Belly up/down (1204 torso; legs/skirt morphs empty).
        offsets[CV_BELLY * 3 + 2] += 0.05f * weight[MOTION_BELLY_UD];
    }
}
