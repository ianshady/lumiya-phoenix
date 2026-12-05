package com.lumiyaviewer.lumiya.slproto.types;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.render.HeadTransformCompat;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: CameraParams.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u000f\b\u0017\u0018\u0000 22\u00020\u0001:\u00012B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0000J\u0016\u0010\u001c\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u0006J\u0006\u0010\u001f\u001a\u00020\u0006J\u0006\u0010 \u001a\u00020\u0013J\u0006\u0010!\u001a\u00020\u0006J\u001a\u0010\"\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u00002\b\u0010#\u001a\u0004\u0018\u00010$J\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010\u000b\u001a\u00020\tJ\b\u0010%\u001a\u00020\u001aH\u0002J\u0012\u0010&\u001a\u00020\u001a2\b\u0010#\u001a\u0004\u0018\u00010$H\u0002J\u0016\u0010'\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u0006J \u0010(\u001a\u00020\u001a2\b\u0010)\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u001d\u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u0006J\u000e\u0010*\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u0006J\u0010\u0010+\u001a\u00020\u001a2\b\u0010)\u001a\u0004\u0018\u00010\u0013J\u0018\u0010+\u001a\u00020\u001a2\b\u0010)\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u001d\u001a\u00020\u0006J&\u0010,\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u00062\u0006\u0010-\u001a\u00020\u00062\u0006\u0010.\u001a\u00020\u0006J\u0006\u0010/\u001a\u00020\u001aJ.\u00100\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u00062\u0006\u0010-\u001a\u00020\u00062\u0006\u0010.\u001a\u00020\u00062\u0006\u00101\u001a\u00020\u0006R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/CameraParams;", "", "()V", "flingStartTime", "", "heading", "", "headingFlingSpeed", "isFlinging", "", "isManualControl", "isValid", "lock", "manualControlStartTime", "manualFlySpeed", "manualMoveSpeed", "manualStrafeSpeed", "manualTurnSpeed", TypedValues.CycleType.S_WAVE_OFFSET, "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "offsetVR", "position", "tilt", "tiltFlingSpeed", "useOffset", "copyFrom", "", "cameraParams", "fling", "f", "f2", "getHeading", "getPosition", "getTilt", "getVRCamera", "headTransformCompat", "Lcom/lumiyaviewer/lumiya/render/HeadTransformCompat;", "processFling", "processManualControl", "rotate", "set", "lLVector3", "setHeading", "setPosition", "startManualControl", "f3", "f4", "stopManualControl", "zoom", "f5", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CameraParams {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float FLING_DECEL_PITCH = 100.0f;
    private static final float FLING_DECEL_YAW = 50.0f;
    private static final float MAX_PITCH = 85.0f;
    private static final float MIN_PITCH = -85.0f;
    private long flingStartTime;
    private float heading;
    private float headingFlingSpeed;
    private boolean isFlinging;
    private boolean isManualControl;
    private boolean isValid;
    private long manualControlStartTime;
    private float manualFlySpeed;
    private float manualMoveSpeed;
    private float manualStrafeSpeed;
    private float manualTurnSpeed;
    private float tilt;
    private float tiltFlingSpeed;
    private boolean useOffset;
    private final Object lock = new Object();
    private final LLVector3 offset = new LLVector3(-2.0f, 0.0f, 1.0f);
    private final LLVector3 offsetVR = new LLVector3(0.0f, 0.0f, 1.0f);
    private LLVector3 position = new LLVector3();

    @JvmStatic
    public static final float angleMinusAngle(float f, float f2) {
        return INSTANCE.angleMinusAngle(f, f2);
    }

    @JvmStatic
    public static final float wrapAngle(float f) {
        return INSTANCE.wrapAngle(f);
    }

    private final void processFling() {
        if (this.isFlinging) {
            long currentTimeMillis = System.currentTimeMillis();
            float f = (currentTimeMillis - this.flingStartTime) / 1000.0f;
            this.heading = INSTANCE.wrapAngle(this.heading + (this.headingFlingSpeed * f));
            this.tilt = Math.max(Math.min(this.tilt + (this.tiltFlingSpeed * f), MAX_PITCH), MIN_PITCH);
            if (this.headingFlingSpeed > 0.0f) {
                this.headingFlingSpeed -= FLING_DECEL_PITCH * f;
                if (this.headingFlingSpeed < 0.0f) {
                    this.headingFlingSpeed = 0.0f;
                }
            } else if (this.headingFlingSpeed < 0.0f) {
                this.headingFlingSpeed += FLING_DECEL_PITCH * f;
                if (this.headingFlingSpeed > 0.0f) {
                    this.headingFlingSpeed = 0.0f;
                }
            }
            if (this.tiltFlingSpeed > 0.0f) {
                this.tiltFlingSpeed -= 50.0f * f;
                if (this.tiltFlingSpeed < 0.0f) {
                    this.tiltFlingSpeed = 0.0f;
                }
            } else if (this.tiltFlingSpeed < 0.0f) {
                this.tiltFlingSpeed = (50.0f * f) + this.tiltFlingSpeed;
                if (this.tiltFlingSpeed > 0.0f) {
                    this.tiltFlingSpeed = 0.0f;
                }
            }
            this.flingStartTime = currentTimeMillis;
            if (this.tiltFlingSpeed == 0.0f) {
                if (this.headingFlingSpeed == 0.0f) {
                    this.isFlinging = false;
                }
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0057  */
    private final void processManualControl(HeadTransformCompat headTransformCompat) {
        float f;
        float f2;
        if (this.isManualControl) {
            long currentTimeMillis = System.currentTimeMillis();
            float f3 = (currentTimeMillis - this.manualControlStartTime) / 1000.0f;
            if (headTransformCompat != null) {
                f = INSTANCE.wrapAngle(headTransformCompat.yawDegrees + headTransformCompat.viewExtraYaw);
                f2 = headTransformCompat.pitchDegrees;
            } else {
                this.heading = INSTANCE.wrapAngle(this.heading + (this.manualTurnSpeed * f3));
                f = this.heading;
                f2 = this.tilt;
            }
            if (this.manualMoveSpeed == 0.0f) {
                if (this.manualFlySpeed == 0.0f) {
                    if (!(this.manualStrafeSpeed == 0.0f)) {
                        LLQuaternion mayaQ = LLQuaternion.INSTANCE.mayaQ(0.0f, f2, f, LLQuaternion.Order.YZX);
                        LLVector3 lLVector3 = new LLVector3(1.0f, 0.0f, 0.0f);
                        LLVector3 lLVector32 = new LLVector3(0.0f, 0.0f, 1.0f);
                        LLVector3 lLVector33 = new LLVector3(0.0f, 1.0f, 0.0f);
                        lLVector3.mul(mayaQ);
                        lLVector32.mul(mayaQ);
                        lLVector33.mul(mayaQ);
                        this.position.addMul(lLVector3, this.manualMoveSpeed * f3);
                        this.position.addMul(lLVector32, this.manualFlySpeed * f3);
                        this.position.addMul(lLVector33, this.manualStrafeSpeed * f3);
                    }
                } else {
                    LLQuaternion mayaQ2 = LLQuaternion.INSTANCE.mayaQ(0.0f, f2, f, LLQuaternion.Order.YZX);
                    LLVector3 lLVector4 = new LLVector3(1.0f, 0.0f, 0.0f);
                    LLVector3 lLVector34 = new LLVector3(0.0f, 0.0f, 1.0f);
                    LLVector3 lLVector35 = new LLVector3(0.0f, 1.0f, 0.0f);
                    lLVector4.mul(mayaQ2);
                    lLVector34.mul(mayaQ2);
                    lLVector35.mul(mayaQ2);
                    this.position.addMul(lLVector4, this.manualMoveSpeed * f3);
                    this.position.addMul(lLVector34, this.manualFlySpeed * f3);
                    this.position.addMul(lLVector35, this.manualStrafeSpeed * f3);
                }
            } else {
                LLQuaternion mayaQ3 = LLQuaternion.INSTANCE.mayaQ(0.0f, f2, f, LLQuaternion.Order.YZX);
                LLVector3 lLVector5 = new LLVector3(1.0f, 0.0f, 0.0f);
                LLVector3 lLVector36 = new LLVector3(0.0f, 0.0f, 1.0f);
                LLVector3 lLVector37 = new LLVector3(0.0f, 1.0f, 0.0f);
                lLVector5.mul(mayaQ3);
                lLVector36.mul(mayaQ3);
                lLVector37.mul(mayaQ3);
                this.position.addMul(lLVector5, this.manualMoveSpeed * f3);
                this.position.addMul(lLVector36, this.manualFlySpeed * f3);
                this.position.addMul(lLVector37, this.manualStrafeSpeed * f3);
            }
            this.manualControlStartTime = currentTimeMillis;
        }
    }

    public final void copyFrom(CameraParams cameraParams) {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        boolean z;
        if (cameraParams != null) {
            synchronized (cameraParams.lock) {
                cameraParams.processFling();
                cameraParams.processManualControl(null);
                f = cameraParams.position.getX();
                f2 = cameraParams.position.getY();
                f3 = cameraParams.position.getZ();
                f4 = cameraParams.heading;
                f5 = cameraParams.tilt;
                z = cameraParams.isValid;
                if (cameraParams.useOffset) {
                    // BUILD 40 (camera window): the follow offset is owned
                    // by the SOURCE params (SLAvatarControl's instance,
                    // where the camera UI drives it), not by this
                    // destination copy. Until build 40 nothing ever
                    // mutated either instance's offset (both sat at the
                    // default), so this is behaviour-identical for all
                    // pre-existing flows.
                    LLVector3 lLVector3 = new LLVector3(cameraParams.offset);
                    lLVector3.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, f5, f4, LLQuaternion.Order.YZX));
                    f += lLVector3.getX();
                    f2 += lLVector3.getY();
                    f3 += lLVector3.getZ();
                }
                Unit unit = Unit.INSTANCE;
            }
            synchronized (this.lock) {
                this.position.set(f, f2, f3);
                this.heading = f4;
                this.tilt = f5;
                this.isValid = z;
                Unit unit2 = Unit.INSTANCE;
            }
        }
    }

    public final void fling(float f, float f2) {
        synchronized (this.lock) {
            this.headingFlingSpeed = f;
            this.tiltFlingSpeed = f2;
            this.flingStartTime = System.currentTimeMillis();
            this.isFlinging = true;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final float getHeading() {
        float f;
        synchronized (this.lock) {
            f = this.heading;
        }
        return f;
    }

    // BUILD 40 (camera window): follow-offset access. The offset is the
    // camera's displacement from the focal point (the agent position),
    // expressed in camera space (x along the view axis, negative =
    // behind; y lateral, positive = left; z up) and rotated by
    // heading/tilt at composition time in copyFrom. The default is the
    // stock (-2, 0, 1). Nudges are clamped so the camera cannot be
    // driven through the avatar or arbitrarily far away.
    public static final float DEFAULT_OFFSET_X = -2.0f;
    public static final float DEFAULT_OFFSET_Y = 0.0f;
    public static final float DEFAULT_OFFSET_Z = 1.0f;
    private static final float MIN_OFFSET_X = -12.0f;
    private static final float MAX_OFFSET_X = 2.0f;
    private static final float MIN_OFFSET_Y = -8.0f;
    private static final float MAX_OFFSET_Y = 8.0f;
    private static final float MIN_OFFSET_Z = -2.0f;
    private static final float MAX_OFFSET_Z = 8.0f;

    private static float clampOffset(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public final LLVector3 getOffset() {
        synchronized (this.lock) {
            return new LLVector3(this.offset);
        }
    }

    public final void setOffset(float x, float y, float z) {
        synchronized (this.lock) {
            this.offset.set(clampOffset(x, MIN_OFFSET_X, MAX_OFFSET_X),
                    clampOffset(y, MIN_OFFSET_Y, MAX_OFFSET_Y),
                    clampOffset(z, MIN_OFFSET_Z, MAX_OFFSET_Z));
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void nudgeOffset(float dx, float dy, float dz) {
        synchronized (this.lock) {
            setOffset(this.offset.getX() + dx, this.offset.getY() + dy, this.offset.getZ() + dz);
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void resetOffset() {
        setOffset(DEFAULT_OFFSET_X, DEFAULT_OFFSET_Y, DEFAULT_OFFSET_Z);
    }

    // BUILD 44 (released as build 35): capture the CURRENT composed
    // camera framing as the follow offset. Manual camera mode positions
    // the camera through position/heading/tilt (processManualControl /
    // rotate), never through the offset, and leaving camera mode
    // re-seats position/heading/tilt from the agent -- so builds 40-43's
    // Save, which persisted only the offset, captured none of the
    // framing the user had set, and exit discarded it. This converts the
    // composed eye position (position + offset rotated by heading/tilt,
    // the same composition copyFrom performs) into the offset that
    // reproduces it from the agent under the follow basis in effect the
    // moment camera mode ends (heading = the agent heading, tilt = 0):
    // offset = R(followHeading, 0)^-1 * (eye - agentPosition), clamped
    // by setOffset like every offset write. The focal point is then
    // re-seated so the composed eye does not move at capture time under
    // the current heading/tilt. Returns the (clamped) offset {x, y, z}.
    public final float[] captureOffsetFromCurrentFraming(LLVector3 agentPosition, float followHeading) {
        synchronized (this.lock) {
            processFling();
            processManualControl(null);
            LLVector3 eye = new LLVector3(this.position);
            if (this.useOffset) {
                LLVector3 lLVector3 = new LLVector3(this.offset);
                lLVector3.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, this.tilt, this.heading, LLQuaternion.Order.YZX));
                eye.add(lLVector3);
            }
            LLVector3 disp = new LLVector3(eye.getX() - agentPosition.getX(),
                    eye.getY() - agentPosition.getY(), eye.getZ() - agentPosition.getZ());
            disp.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, 0.0f, followHeading, LLQuaternion.Order.YZX).conjQuat());
            setOffset(disp.getX(), disp.getY(), disp.getZ());
            LLVector3 lLVector32 = new LLVector3(this.offset);
            lLVector32.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, this.tilt, this.heading, LLQuaternion.Order.YZX));
            this.position.set(eye.getX() - lLVector32.getX(),
                    eye.getY() - lLVector32.getY(), eye.getZ() - lLVector32.getZ());
            Unit unit = Unit.INSTANCE;
            return new float[]{this.offset.getX(), this.offset.getY(), this.offset.getZ()};
        }
    }

    public final LLVector3 getPosition() {
        LLVector3 lLVector3;
        synchronized (this.lock) {
            lLVector3 = this.position;
        }
        return lLVector3;
    }

    public final float getTilt() {
        float f;
        synchronized (this.lock) {
            f = this.tilt;
        }
        return f;
    }

    public final void getVRCamera(CameraParams cameraParams, HeadTransformCompat headTransformCompat) {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        boolean z;
        if (cameraParams != null) {
            synchronized (cameraParams.lock) {
                cameraParams.processManualControl(headTransformCompat);
                f = cameraParams.position.getX();
                f2 = cameraParams.position.getY();
                f3 = cameraParams.position.getZ();
                f4 = cameraParams.heading;
                f5 = cameraParams.tilt;
                z = cameraParams.isValid;
                if (cameraParams.useOffset) {
                    LLVector3 lLVector3 = new LLVector3(this.offsetVR);
                    lLVector3.mul(LLQuaternion.INSTANCE.mayaQ(0.0f, f5, f4, LLQuaternion.Order.YZX));
                    f += lLVector3.getX();
                    f2 += lLVector3.getY();
                    f3 += lLVector3.getZ();
                }
                Unit unit = Unit.INSTANCE;
            }
            synchronized (this.lock) {
                this.position.set(f, f2, f3);
                this.heading = f4;
                this.tilt = f5;
                this.isValid = z;
                Unit unit2 = Unit.INSTANCE;
            }
        }
    }

    public final boolean isFlinging() {
        boolean z;
        synchronized (this.lock) {
            z = this.isFlinging;
        }
        return z;
    }

    public final boolean isValid() {
        boolean z;
        synchronized (this.lock) {
            z = this.isValid;
        }
        return z;
    }

    public final void rotate(float f, float f2) {
        synchronized (this.lock) {
            this.heading = INSTANCE.wrapAngle(this.heading + f);
            this.tilt = Math.max(Math.min(this.tilt + f2, MAX_PITCH), MIN_PITCH);
            this.isFlinging = false;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void set(LLVector3 lLVector3, float f, float f2) {
        synchronized (this.lock) {
            if (lLVector3 != null) {
                this.position.set(lLVector3);
            }
            this.heading = f;
            this.tilt = f2;
            this.isValid = true;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setHeading(float f) {
        synchronized (this.lock) {
            this.heading = f;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setPosition(LLVector3 lLVector3) {
        synchronized (this.lock) {
            if (lLVector3 != null) {
                this.position.set(lLVector3);
            }
            this.useOffset = true;
            this.isValid = true;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setPosition(LLVector3 lLVector3, float f) {
        synchronized (this.lock) {
            if (lLVector3 != null) {
                this.position.set(lLVector3);
            }
            this.heading = f;
            this.tilt = 0.0f;
            this.isFlinging = false;
            this.isValid = true;
            this.useOffset = true;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void startManualControl(float f, float f2, float f3, float f4) {
        synchronized (this.lock) {
            if (!this.isManualControl) {
                LLVector3 lLVector3 = new LLVector3(this.position);
                LLQuaternion mayaQ = LLQuaternion.INSTANCE.mayaQ(0.0f, this.tilt, this.heading, LLQuaternion.Order.YZX);
                if (!this.useOffset) {
                    LLVector3 lLVector32 = new LLVector3(this.offset);
                    lLVector32.mul(mayaQ);
                    lLVector3.add(lLVector32);
                    this.useOffset = true;
                }
                this.position.set(lLVector3);
                this.isManualControl = true;
                this.manualControlStartTime = System.currentTimeMillis();
            }
            this.manualMoveSpeed = f2;
            this.manualTurnSpeed = f;
            this.manualFlySpeed = f3;
            this.manualStrafeSpeed = f4;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void stopManualControl() {
        synchronized (this.lock) {
            this.isManualControl = false;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void zoom(float f, float f2, float f3, float f4, float f5) {
        synchronized (this.lock) {
            float f6 = f - 1.0f;
            LLVector3 lLVector3 = new LLVector3(this.position);
            LLQuaternion mayaQ = LLQuaternion.INSTANCE.mayaQ(0.0f, this.tilt, this.heading, LLQuaternion.Order.YZX);
            if (!this.useOffset) {
                LLVector3 lLVector32 = new LLVector3(this.offset);
                lLVector32.mul(mayaQ);
                lLVector3.add(lLVector32);
                this.useOffset = true;
            }
            LLVector3 lLVector33 = new LLVector3(1.0f, 0.0f, 0.0f);
            LLVector3 lLVector34 = new LLVector3(0.0f, 0.0f, 1.0f);
            LLVector3 lLVector35 = new LLVector3(0.0f, 1.0f, 0.0f);
            lLVector33.mul(mayaQ);
            lLVector33.mul(f6);
            lLVector34.mul(mayaQ);
            lLVector34.mul((f6 * f3) + f5);
            lLVector35.mul(mayaQ);
            lLVector35.mul((f6 * f2) + f4);
            lLVector3.add(lLVector33);
            lLVector3.add(lLVector34);
            lLVector3.add(lLVector35);
            this.position.set(lLVector3);
            Unit unit = Unit.INSTANCE;
        }
    }

    /* JADX INFO: compiled from: CameraParams.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\b\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u0004H\u0007J\u0010\u0010\u000b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/CameraParams$Companion;", "", "()V", "FLING_DECEL_PITCH", "", "FLING_DECEL_YAW", "MAX_PITCH", "MIN_PITCH", "angleMinusAngle", "f", "f2", "wrapAngle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float angleMinusAngle(float f, float f2) {
            return wrapAngle(wrapAngle(f) - wrapAngle(f2));
        }

        @JvmStatic
        public final float wrapAngle(float f) {
            float f2 = (f + 180.0f) % 360.0f;
            if (f2 < 0.0f) {
                f2 += 360.0f;
            }
            return f2 - 180.0f;
        }
    }
}
