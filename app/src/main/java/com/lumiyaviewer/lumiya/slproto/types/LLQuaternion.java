package com.lumiyaviewer.lumiya.slproto.types;

import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: LLQuaternion.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0007\n\u0002\u0010\u0014\n\u0002\b\u000e\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u000f\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u0000 42\u00020\u0001:\u000245B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B'\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0004\u0012\u0006\u0010\u0007\u001a\u00020\u0004¢\u0006\u0002\u0010\bB\u000f\b\u0016\u0012\u0006\u0010\t\u001a\u00020\u0000¢\u0006\u0002\u0010\nB\u000f\b\u0016\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u0016\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\t\u001a\u00020\u00002\u0006\u0010\u001c\u001a\u00020\u0004J\u0006\u0010\u001d\u001a\u00020\u0000J\u000e\u0010\u001e\u001a\u00020\u00042\u0006\u0010\u001f\u001a\u00020 J\u0006\u0010!\u001a\u00020\fJ\u0016\u0010!\u001a\u00020\u001b2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\"\u001a\u00020#J\u0006\u0010$\u001a\u00020\fJ\u0006\u0010%\u001a\u00020\u0004J\u000e\u0010&\u001a\u00020\u001b2\u0006\u0010\t\u001a\u00020\u0000J\u0006\u0010'\u001a\u00020\u001bJ&\u0010(\u001a\u00020\u001b2\u0006\u0010\t\u001a\u00020\u00002\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010)\u001a\u00020\u00002\u0006\u0010*\u001a\u00020\u0004J\u0016\u0010+\u001a\u00020\u001b2\u0006\u0010\t\u001a\u00020\u00002\u0006\u0010)\u001a\u00020\u0000J\u0016\u0010,\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010-\u001a\u00020 J&\u0010,\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010*\u001a\u00020\u00042\u0006\u0010.\u001a\u00020\u00042\u0006\u0010/\u001a\u00020\u0004J&\u00100\u001a\u00020\u001b2\u0006\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u0004J\u0006\u00101\u001a\u00020\u001bJ\b\u00102\u001a\u000203H\u0016R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0011\"\u0004\b\u0015\u0010\u0013R\u001a\u0010\u0005\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0011\"\u0004\b\u0017\u0010\u0013R\u001a\u0010\u0006\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0018\u0010\u0011\"\u0004\b\u0019\u0010\u0013¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "", "()V", "x", "", "y", "z", "w", "(FFFF)V", "quaternion", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;)V", "floats", "", "([F)V", "inverseMatrix", "matrix", "getW", "()F", "setW", "(F)V", "getX", "setX", "getY", "setY", "getZ", "setZ", "addMul", "", "f", "conjQuat", "getAngleAxis", "vector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "getInverseMatrix", "i", "", "getMatrix", "normalize", "set", "setIdentity", "setLerp", "quaternion2", "f2", "setMul", "setQuat", "vector33", "f3", "f4", "setRaw", "setZero", "toString", "", "Companion", "Order", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LLQuaternion {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final float FP_MAG_THRESHOLD = 1.0E-7f;
    private float[] inverseMatrix;
    private float[] matrix;
    private float w;
    private float x;
    private float y;
    private float z;

    /* JADX INFO: compiled from: LLQuaternion.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion$Order;", "", "(Ljava/lang/String;I)V", "XYZ", "YZX", "ZXY", "XZY", "YXZ", "ZYX", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Order {
        XYZ,
        YZX,
        ZXY,
        XZY,
        YXZ,
        ZYX;

        private static final /* synthetic */ Order[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<Order> getEntries() {
            return $ENTRIES;
        }
    }

    @JvmStatic
    public static final LLQuaternion fromEuler(float f, float f2, float f3) {
        return INSTANCE.fromEuler(f, f2, f3);
    }

    @JvmStatic
    public static final LLQuaternion lerp(LLQuaternion lLQuaternion, LLQuaternion lLQuaternion2, float f) {
        return INSTANCE.lerp(lLQuaternion, lLQuaternion2, f);
    }

    @JvmStatic
    public static final LLQuaternion mayaQ(float f, float f2, float f3, Order order) {
        return INSTANCE.mayaQ(f, f2, f3, order);
    }

    @JvmStatic
    public static final LLQuaternion parseFloatVec3(ByteBuffer byteBuffer) {
        return INSTANCE.parseFloatVec3(byteBuffer);
    }

    @JvmStatic
    public static final LLQuaternion parseU16Vec3(ByteBuffer byteBuffer, float f, float f2) {
        return INSTANCE.parseU16Vec3(byteBuffer, f, f2);
    }

    @JvmStatic
    public static final LLQuaternion parseU8Vec3(ByteBuffer byteBuffer, float f, float f2) {
        return INSTANCE.parseU8Vec3(byteBuffer, f, f2);
    }

    @JvmStatic
    public static final LLQuaternion shortestArc(LLVector3 lLVector3, LLVector3 lLVector4) {
        return INSTANCE.shortestArc(lLVector3, lLVector4);
    }

    @JvmStatic
    public static final LLQuaternion unpackFromVector3(LLVector3 lLVector3) {
        return INSTANCE.unpackFromVector3(lLVector3);
    }

    public final float getW() {
        return this.w;
    }

    public final void setW(float f) {
        this.w = f;
    }

    public final float getX() {
        return this.x;
    }

    public final void setX(float f) {
        this.x = f;
    }

    public final float getY() {
        return this.y;
    }

    public final void setY(float f) {
        this.y = f;
    }

    public final float getZ() {
        return this.z;
    }

    public final void setZ(float f) {
        this.z = f;
    }

    public LLQuaternion() {
        this.w = 1.0f;
    }

    public LLQuaternion(float x, float y, float z, float w) {
        this.w = 1.0f;
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public LLQuaternion(LLQuaternion quaternion) {
        Intrinsics.checkNotNullParameter(quaternion, "quaternion");
        this.w = 1.0f;
        this.x = quaternion.x;
        this.y = quaternion.y;
        this.z = quaternion.z;
        this.w = quaternion.w;
    }

    public LLQuaternion(float[] floats) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        this.w = 1.0f;
        float f = floats[0] + 1.0f + floats[5] + floats[10];
        if (f > 0.5f) {
            float sqrt = (float) (Math.sqrt(f) * 2.0d);
            this.x = (floats[9] - floats[6]) / sqrt;
            this.y = (floats[2] - floats[8]) / sqrt;
            this.z = (floats[4] - floats[1]) / sqrt;
            this.w = 0.25f * sqrt;
            return;
        }
        if (floats[0] > floats[5] && floats[0] > floats[10]) {
            float sqrt2 = (float) (Math.sqrt(((floats[0] + 1.0f) - floats[5]) - floats[10]) * 2.0d);
            this.x = 0.25f * sqrt2;
            this.y = (floats[4] + floats[1]) / sqrt2;
            this.z = (floats[2] + floats[8]) / sqrt2;
            this.w = (floats[9] - floats[6]) / sqrt2;
            return;
        }
        if (floats[5] > floats[10]) {
            float sqrt3 = (float) (Math.sqrt(((floats[5] + 1.0f) - floats[0]) - floats[10]) * 2.0d);
            this.x = (floats[4] + floats[1]) / sqrt3;
            this.y = 0.25f * sqrt3;
            this.z = (floats[9] + floats[6]) / sqrt3;
            this.w = (floats[2] - floats[8]) / sqrt3;
            return;
        }
        float sqrt4 = (float) (Math.sqrt(((floats[10] + 1.0f) - floats[0]) - floats[5]) * 2.0d);
        this.x = (floats[2] + floats[8]) / sqrt4;
        this.y = (floats[9] + floats[6]) / sqrt4;
        this.z = 0.25f * sqrt4;
        this.w = (floats[4] - floats[1]) / sqrt4;
    }

    public final void addMul(LLQuaternion quaternion, float f) {
        Intrinsics.checkNotNullParameter(quaternion, "quaternion");
        this.x += quaternion.x * f;
        this.y += quaternion.y * f;
        this.z += quaternion.z * f;
        this.w += quaternion.w * f;
    }

    public final LLQuaternion conjQuat() {
        return new LLQuaternion(this.x * (-1.0f), this.y * (-1.0f), this.z * (-1.0f), this.w);
    }

    public final float getAngleAxis(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        float w = this.w;
        if (w > 1.0f) {
            w = 1.0f;
        }
        float f2 = w >= -1.0f ? w : -1.0f;
        float sqrtVal = (float) Math.sqrt(1.0f - (f2 * f2));
        float f3 = Math.abs(sqrtVal) >= 5.0E-4f ? 1.0f / sqrtVal : 1.0f;
        float angleAcos = ((float) Math.acos(f2)) * 2.0f;
        if (angleAcos > 3.1415927f) {
            vector3.setX((-this.x) * f3);
            vector3.setY((-this.y) * f3);
            vector3.setZ((-this.z) * f3);
            return 6.2831855f - angleAcos;
        }
        vector3.setX(this.x * f3);
        vector3.setY(this.y * f3);
        vector3.setZ(this.z * f3);
        return angleAcos;
    }

    public final void getInverseMatrix(float[] floats, int i) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        float f = this.x * this.x;
        float f2 = this.y * this.y;
        float f3 = this.z * this.z;
        float f4 = (-this.x) * (-this.y);
        float f5 = (-this.x) * (-this.z);
        float f6 = (-this.y) * (-this.z);
        float f7 = this.w * (-this.x);
        float f8 = this.w * (-this.y);
        float f9 = this.w * (-this.z);
        floats[i + 0] = 1.0f - ((f2 + f3) * 2.0f);
        floats[i + 1] = (f4 - f9) * 2.0f;
        floats[i + 2] = (f5 + f8) * 2.0f;
        floats[i + 3] = 0.0f;
        floats[i + 4] = (f4 + f9) * 2.0f;
        floats[i + 5] = 1.0f - ((f3 + f) * 2.0f);
        floats[i + 6] = (f6 - f7) * 2.0f;
        floats[i + 7] = 0.0f;
        floats[i + 8] = (f5 - f8) * 2.0f;
        floats[i + 9] = (f6 + f7) * 2.0f;
        floats[i + 10] = 1.0f - ((f + f2) * 2.0f);
        floats[i + 11] = 0.0f;
        floats[i + 12] = 0.0f;
        floats[i + 13] = 0.0f;
        floats[i + 14] = 0.0f;
        floats[i + 15] = 1.0f;
    }

    public final float[] getInverseMatrix() {
        float[] it = this.inverseMatrix;
        if (it != null) {
            return it;
        }
        float f = this.x * this.x;
        float f2 = this.y * this.y;
        float f3 = this.z * this.z;
        float f4 = (-this.x) * (-this.y);
        float f5 = (-this.x) * (-this.z);
        float f6 = (-this.y) * (-this.z);
        float f7 = this.w * (-this.x);
        float f8 = this.w * (-this.y);
        float f9 = this.w * (-this.z);
        float[] computed = {1.0f - ((f2 + f3) * 2.0f), (f4 - f9) * 2.0f, (f5 + f8) * 2.0f, 0.0f, (f4 + f9) * 2.0f, 1.0f - ((f3 + f) * 2.0f), (f6 - f7) * 2.0f, 0.0f, (f5 - f8) * 2.0f, (f6 + f7) * 2.0f, 1.0f - ((f + f2) * 2.0f), 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
        this.inverseMatrix = computed;
        return computed;
    }

    public final float[] getMatrix() {
        float[] it = this.matrix;
        if (it != null) {
            return it;
        }
        float f = this.x * this.x;
        float f2 = this.y * this.y;
        float f3 = this.z * this.z;
        float f4 = this.x * this.y;
        float f5 = this.x * this.z;
        float f6 = this.y * this.z;
        float f7 = this.w * this.x;
        float f8 = this.w * this.y;
        float f9 = this.w * this.z;
        float[] computed = {1.0f - ((f2 + f3) * 2.0f), (f4 - f9) * 2.0f, (f5 + f8) * 2.0f, 0.0f, (f4 + f9) * 2.0f, 1.0f - ((f3 + f) * 2.0f), (f6 - f7) * 2.0f, 0.0f, (f5 - f8) * 2.0f, (f6 + f7) * 2.0f, 1.0f - ((f + f2) * 2.0f), 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
        this.matrix = computed;
        return computed;
    }

    public final float normalize() {
        float sqrtVal = (float) Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z) + (this.w * this.w));
        if (sqrtVal <= 1.0E-7f) {
            this.x = 0.0f;
            this.y = 0.0f;
            this.z = 0.0f;
            this.w = 1.0f;
        } else if (Math.abs(1.0f - sqrtVal) > 1.0E-6f) {
            float f = 1.0f / sqrtVal;
            this.x *= f;
            this.y *= f;
            this.z *= f;
            this.w *= f;
        }
        this.matrix = null;
        this.inverseMatrix = null;
        return sqrtVal;
    }

    public final void set(LLQuaternion quaternion) {
        Intrinsics.checkNotNullParameter(quaternion, "quaternion");
        this.x = quaternion.x;
        this.y = quaternion.y;
        this.z = quaternion.z;
        this.w = quaternion.w;
        this.matrix = null;
        this.inverseMatrix = null;
    }

    public final void setIdentity() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.w = 1.0f;
    }

    public final void setLerp(LLQuaternion quaternion, float f, LLQuaternion quaternion2, float f2) {
        Intrinsics.checkNotNullParameter(quaternion, "quaternion");
        Intrinsics.checkNotNullParameter(quaternion2, "quaternion2");
        // BUILD 41 (facing-flip fix): hemisphere correction, as in Linden's
        // LLQuaternion::nlerp. Decoded keyframe keys always carry w >= 0
        // (unpackFromVector3), so a rotation track crossing the +-180 seam
        // yields adjacent keys with dot < 0; the plain weighted sum then
        // passes through ~zero (near-identity matrix: the facing snap).
        // Negating the second operand when dot < 0 interpolates toward the
        // same rotation the short way. dot >= 0 pairs are bit-identical to
        // the original sum (multiplication by +1.0f is exact). Sole caller:
        // AnimationRotKeyframe.setInterpolated (keyframe rotation sampling).
        float dot = (quaternion.x * quaternion2.x) + (quaternion.y * quaternion2.y) + (quaternion.z * quaternion2.z) + (quaternion.w * quaternion2.w);
        float sign = dot < 0.0f ? -1.0f : 1.0f;
        this.x = (quaternion.x * f) + ((sign * quaternion2.x) * f2);
        this.y = (quaternion.y * f) + ((sign * quaternion2.y) * f2);
        this.z = (quaternion.z * f) + ((sign * quaternion2.z) * f2);
        this.w = (quaternion.w * f) + ((sign * quaternion2.w) * f2);
        this.matrix = null;
        this.inverseMatrix = null;
    }

    public final void setMul(LLQuaternion quaternion, LLQuaternion quaternion2) {
        Intrinsics.checkNotNullParameter(quaternion, "quaternion");
        Intrinsics.checkNotNullParameter(quaternion2, "quaternion2");
        this.x = (((quaternion2.w * quaternion.x) + (quaternion2.x * quaternion.w)) + (quaternion2.y * quaternion.z)) - (quaternion2.z * quaternion.y);
        this.y = (((quaternion2.w * quaternion.y) + (quaternion2.y * quaternion.w)) + (quaternion2.z * quaternion.x)) - (quaternion2.x * quaternion.z);
        this.z = (((quaternion2.w * quaternion.z) + (quaternion2.z * quaternion.w)) + (quaternion2.x * quaternion.y)) - (quaternion2.y * quaternion.x);
        this.w = (((quaternion2.w * quaternion.w) - (quaternion2.x * quaternion.x)) - (quaternion2.y * quaternion.y)) - (quaternion2.z * quaternion.z);
        this.matrix = null;
        this.inverseMatrix = null;
    }

    public final void setQuat(float f, float f2, float f3, float f4) {
        LLVector3 vector3 = new LLVector3(f2, f3, f4);
        vector3.normVec();
        float f5 = 0.5f * f;
        float cosVal = (float) Math.cos(f5);
        float sinVal = (float) Math.sin(f5);
        this.x = vector3.getX() * sinVal;
        this.y = vector3.getY() * sinVal;
        this.z = vector3.getZ() * sinVal;
        this.w = cosVal;
        normalize();
        this.matrix = null;
        this.inverseMatrix = null;
    }

    public final void setQuat(float f, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        LLVector3 vector3 = new LLVector3(vector33);
        vector3.normVec();
        float f2 = 0.5f * f;
        float cosVal = (float) Math.cos(f2);
        float sinVal = (float) Math.sin(f2);
        this.x = vector3.getX() * sinVal;
        this.y = vector3.getY() * sinVal;
        this.z = vector3.getZ() * sinVal;
        this.w = cosVal;
        normalize();
        this.matrix = null;
        this.inverseMatrix = null;
    }

    public final void setRaw(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    /* BUILD 9.134 allocation: setRaw + cached-matrix
     * invalidation, for in-place rotation updates
     * (compressed object updates) without allocating
     * a new LLQuaternion per update. setRaw alone
     * leaves stale matrix/inverseMatrix caches. */
    public final void setComponents9134(float x, float y,
            float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
        this.matrix = null;
        this.inverseMatrix = null;
    }

    public final void setZero() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.w = 0.0f;
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(%.2f, %.2f, %.2f, %.2f)", Arrays.copyOf(new Object[]{Float.valueOf(this.x), Float.valueOf(this.y), Float.valueOf(this.z), Float.valueOf(this.w)}, 4));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    /* JADX INFO: compiled from: LLQuaternion.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u0004H\u0007J \u0010\n\u001a\u00020\u00062\u0006\u0010\u000b\u001a\u00020\u00062\u0006\u0010\f\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0004H\u0007J(\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\u00042\u0006\u0010\u0011\u001a\u00020\u0012H\u0007J\u0010\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0014\u001a\u00020\u0015H\u0007J \u0010\u0016\u001a\u00020\u00062\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0004H\u0007J \u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0004H\u0007J\u0018\u0010\u0018\u001a\u00020\u00062\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001aH\u0007J\u0010\u0010\u001c\u001a\u00020\u00062\u0006\u0010\u001d\u001a\u00020\u001aH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion$Companion;", "", "()V", "FP_MAG_THRESHOLD", "", "fromEuler", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "f", "f2", "f3", "lerp", "quaternion", "quaternion2", "mayaQ", "xRot", "yRot", "zRot", "order", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion$Order;", "parseFloatVec3", "byteBuffer", "Ljava/nio/ByteBuffer;", "parseU16Vec3", "parseU8Vec3", "shortestArc", "vector35", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "vector36", "unpackFromVector3", "vector3", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: LLQuaternion.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[Order.values().length];
                try {
                    iArr[Order.XYZ.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[Order.YZX.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[Order.ZXY.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                try {
                    iArr[Order.XZY.ordinal()] = 4;
                } catch (NoSuchFieldError e4) {
                }
                try {
                    iArr[Order.YXZ.ordinal()] = 5;
                } catch (NoSuchFieldError e5) {
                }
                try {
                    iArr[Order.ZYX.ordinal()] = 6;
                } catch (NoSuchFieldError e6) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LLQuaternion fromEuler(float f, float f2, float f3) {
            double cosVal = Math.cos(f / 2.0f);
            double sinVal = Math.sin(f / 2.0f);
            double cos2 = Math.cos(f2 / 2.0f);
            double sin2 = Math.sin(f2 / 2.0f);
            double cos3 = Math.cos(f3 / 2.0f);
            double sin3 = Math.sin(f3 / 2.0f);
            double d = cosVal * cos2;
            double d2 = sinVal * sin2;
            return new LLQuaternion((float) ((sinVal * cos2 * cos3) + (cosVal * sin2 * sin3)), (float) (((cosVal * sin2) * cos3) - ((sinVal * cos2) * sin3)), (float) ((d * sin3) + (d2 * cos3)), (float) ((d * cos3) - (d2 * sin3)));
        }

        @JvmStatic
        public final LLQuaternion lerp(LLQuaternion quaternion, LLQuaternion quaternion2, float f) {
            Intrinsics.checkNotNullParameter(quaternion, "quaternion");
            Intrinsics.checkNotNullParameter(quaternion2, "quaternion2");
            return new LLQuaternion(quaternion.getX() + ((quaternion2.getX() - quaternion.getX()) * f), quaternion.getY() + ((quaternion2.getY() - quaternion.getY()) * f), quaternion.getZ() + ((quaternion2.getZ() - quaternion.getZ()) * f), quaternion.getW() + ((quaternion2.getW() - quaternion.getW()) * f));
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @JvmStatic
        public final LLQuaternion mayaQ(float xRot, float yRot, float zRot, Order order) {
            Intrinsics.checkNotNullParameter(order, "order");
            LLQuaternion xQ = new LLQuaternion();
            LLQuaternion yQ = new LLQuaternion();
            LLQuaternion quaternion = new LLQuaternion();
            xQ.setQuat(xRot * 0.017453292f, new LLVector3(1.0f, 0.0f, 0.0f));
            yQ.setQuat(yRot * 0.017453292f, new LLVector3(0.0f, 1.0f, 0.0f));
            quaternion.setQuat(zRot * 0.017453292f, new LLVector3(0.0f, 0.0f, 1.0f));
            LLQuaternion tmp = new LLQuaternion();
            LLQuaternion ret = new LLQuaternion();
            switch (WhenMappings.$EnumSwitchMapping$0[order.ordinal()]) {
                case 1:
                    tmp.setMul(xQ, yQ);
                    ret.setMul(tmp, quaternion);
                    return ret;
                case 2:
                    tmp.setMul(yQ, quaternion);
                    ret.setMul(tmp, xQ);
                    return ret;
                case 3:
                    tmp.setMul(quaternion, xQ);
                    ret.setMul(tmp, yQ);
                    return ret;
                case 4:
                    tmp.setMul(xQ, quaternion);
                    ret.setMul(tmp, yQ);
                    return ret;
                case 5:
                    tmp.setMul(yQ, xQ);
                    ret.setMul(tmp, quaternion);
                    return ret;
                case 6:
                    tmp.setMul(quaternion, yQ);
                    ret.setMul(tmp, xQ);
                    return ret;
                default:
                    return ret;
            }
        }

        @JvmStatic
        public final LLQuaternion parseFloatVec3(ByteBuffer byteBuffer) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            float f = byteBuffer.getFloat();
            float f2 = byteBuffer.getFloat();
            float f3 = byteBuffer.getFloat();
            float f4 = 1.0f - (((f * f) + (f2 * f2)) + (f3 * f3));
            return new LLQuaternion(f, f2, f3, f4 > 0.0f ? (float) Math.sqrt(f4) : 0.0f);
        }

        @JvmStatic
        public final LLQuaternion parseU16Vec3(ByteBuffer byteBuffer, float f, float f2) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            return new LLQuaternion(LLTersePacking.U16_to_float(byteBuffer.getShort() & 0xFFFF, f, f2), LLTersePacking.U16_to_float(byteBuffer.getShort() & 0xFFFF, f, f2), LLTersePacking.U16_to_float(byteBuffer.getShort() & 0xFFFF, f, f2), LLTersePacking.U16_to_float(65535 & byteBuffer.getShort(), f, f2));
        }

        @JvmStatic
        public final LLQuaternion parseU8Vec3(ByteBuffer byteBuffer, float f, float f2) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            return new LLQuaternion(LLTersePacking.U8_to_float(byteBuffer.get() & 255, f, f2), LLTersePacking.U8_to_float(byteBuffer.get() & 255, f, f2), LLTersePacking.U8_to_float(byteBuffer.get() & 255, f, f2), LLTersePacking.U8_to_float(byteBuffer.get() & 255, f, f2));
        }

        @JvmStatic
        public final LLQuaternion shortestArc(LLVector3 vector35, LLVector3 vector36) {
            Intrinsics.checkNotNullParameter(vector35, "vector35");
            Intrinsics.checkNotNullParameter(vector36, "vector36");
            LLVector3 vector3 = new LLVector3(vector35);
            LLVector3 vector37 = new LLVector3(vector36);
            float normVec = vector3.normVec();
            float normVec2 = vector37.normVec();
            if (normVec < 1.0E-7f || normVec2 < 1.0E-7f) {
                return new LLQuaternion();
            }
            LLVector3 cross = LLVector3.INSTANCE.cross(vector3, vector37);
            float dot = vector3.dot(vector37);
            if (dot > 0.9999999f) {
                return new LLQuaternion();
            }
            if (dot >= -0.9999999f) {
                float angleAcos = (float) Math.acos(dot);
                LLQuaternion quaternion = new LLQuaternion();
                quaternion.setQuat(angleAcos, cross);
                return quaternion;
            }
            LLVector3 vector38 = new LLVector3(vector3);
            vector38.mul(vector3.getX() / vector3.dot(vector3));
            LLVector3 vector39 = new LLVector3(1.0f, 0.0f, 0.0f);
            vector39.sub(vector38);
            if (vector39.normVec() < 1.0E-7f) {
                vector39.set(0.0f, 0.0f, 1.0f);
            }
            return new LLQuaternion(vector39.getX(), vector39.getY(), vector39.getZ(), 0.0f);
        }

        @JvmStatic
        public final LLQuaternion unpackFromVector3(LLVector3 vector3) {
            Intrinsics.checkNotNullParameter(vector3, "vector3");
            float magVecSquared = 1.0f - vector3.magVecSquared();
            return new LLQuaternion(vector3.getX(), vector3.getY(), vector3.getZ(), magVecSquared > 0.0f ? (float) Math.sqrt(magVecSquared) : 0.0f);
        }
    }
}
