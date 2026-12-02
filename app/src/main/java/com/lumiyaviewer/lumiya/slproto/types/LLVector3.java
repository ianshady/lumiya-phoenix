package com.lumiyaviewer.lumiya.slproto.types;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: LLVector3.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u000e\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u0000 72\u00020\u0001:\u00017B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u001f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0004¢\u0006\u0002\u0010\u0007B\u000f\b\u0016\u0012\u0006\u0010\b\u001a\u00020\u0000¢\u0006\u0002\u0010\tJ\u000e\u0010\u0012\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u0000J\u0016\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0004J\u0016\u0010\u0014\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010\u0017\u001a\u00020\u0004J\u000e\u0010\u0018\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0000J\u0013\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u000e\u0010\u001c\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0000J\u0006\u0010\u001d\u001a\u00020\u0004J\u0016\u0010\u001e\u001a\u00020\u00002\u0006\u0010\u0017\u001a\u00020\u00042\u0006\u0010\u001f\u001a\u00020\u0004J\b\u0010 \u001a\u00020!H\u0016J\u0006\u0010\"\u001a\u00020\u001aJ\u0006\u0010#\u001a\u00020\u0004J\u0006\u0010$\u001a\u00020\u0004J\u000e\u0010%\u001a\u00020\u00132\u0006\u0010&\u001a\u00020'J\u000e\u0010%\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u0000J\u000e\u0010%\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\u0004J\u0016\u0010(\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0004J\u0016\u0010(\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010\u0017\u001a\u00020\u0004J\u0006\u0010)\u001a\u00020\u0004J\u0010\u0010*\u001a\u00020\u00132\b\u0010\b\u001a\u0004\u0018\u00010\u0000J\u001e\u0010*\u001a\u00020\u00132\u0006\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0004J\u0016\u0010+\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010,\u001a\u00020\u0000J\u000e\u0010-\u001a\u00020\u00132\u0006\u0010.\u001a\u00020\u0000J\u001e\u0010/\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010,\u001a\u00020\u00002\u0006\u0010\u0017\u001a\u00020\u0004J&\u0010/\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010\u0017\u001a\u00020\u00042\u0006\u0010,\u001a\u00020\u00002\u0006\u0010\u001f\u001a\u00020\u0004J\u0016\u00100\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010,\u001a\u00020\u0000J\u0016\u00100\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010\u0017\u001a\u00020\u0004J\u0016\u00101\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u00002\u0006\u0010,\u001a\u00020\u0000J\u000e\u00102\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\u0000J\u0006\u00103\u001a\u000204J\b\u00105\u001a\u000206H\u0016R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u001a\u0010\u0005\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000b\"\u0004\b\u000f\u0010\rR\u001a\u0010\u0006\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u000b\"\u0004\b\u0011\u0010\r¨\u00068"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "", "()V", "x", "", "y", "z", "(FFF)V", "vector3", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "getX", "()F", "setX", "(F)V", "getY", "setY", "getZ", "setZ", "add", "", "addMul", "immutableVector", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "f", "dot", "equals", "", "other", "getDistanceTo", "getMax", "getRotatedOffset", "f2", "hashCode", "", "isZero", "magVec", "magVecSquared", "mul", "quaternion", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "mulWeighted", "normVec", "set", "setAdd", "vector33", "setCross", "cross", "setLerp", "setMul", "setSub", "sub", "toLLSD", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLVector3 {
    private float x;
    private float y;
    private float z;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final float FP_MAG_THRESHOLD = 1.0E-7f;
    public static final LLVector3 z_axis = new LLVector3(0.0f, 0.0f, 1.0f);
    public static final LLVector3 Zero = new LLVector3(0.0f, 0.0f, 0.0f);

    @JvmStatic
    public static final LLVector3 cross(LLVector3 lLVector3, LLVector3 lLVector4) {
        return INSTANCE.cross(lLVector3, lLVector4);
    }

    @JvmStatic
    public static final LLVector3 lerp(LLVector3 lLVector3, LLVector3 lLVector4, float f) {
        return INSTANCE.lerp(lLVector3, lLVector4, f);
    }

    @JvmStatic
    public static final LLVector3 parseFloatVec(ByteBuffer byteBuffer) {
        return INSTANCE.parseFloatVec(byteBuffer);
    }

    @JvmStatic
    public static final LLVector3 parseU16Vec(ByteBuffer byteBuffer, float f, float f2, float f3, float f4) {
        return INSTANCE.parseU16Vec(byteBuffer, f, f2, f3, f4);
    }

    @JvmStatic
    public static final LLVector3 parseU8Vec(ByteBuffer byteBuffer, float f, float f2, float f3, float f4) {
        return INSTANCE.parseU8Vec(byteBuffer, f, f2, f3, f4);
    }

    @JvmStatic
    public static final LLVector3 scaleFromMatrix(float[] fArr) {
        return INSTANCE.scaleFromMatrix(fArr);
    }

    @JvmStatic
    public static final LLVector3 sub(LLVector3 lLVector3, LLVector3 lLVector4) {
        return INSTANCE.sub(lLVector3, lLVector4);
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

    public LLVector3() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
    }

    public LLVector3(float x, float y, float z) {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public LLVector3(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.x = vector3.x;
        this.y = vector3.y;
        this.z = vector3.z;
    }

    public final void add(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x += vector3.x;
        this.y += vector3.y;
        this.z += vector3.z;
    }

    public final void addMul(ImmutableVector immutableVector, float f) {
        Intrinsics.checkNotNullParameter(immutableVector, "immutableVector");
        this.x += immutableVector.x * f;
        this.y += immutableVector.y * f;
        this.z += immutableVector.z * f;
    }

    public final void addMul(LLVector3 vector3, float f) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x += vector3.x * f;
        this.y += vector3.y * f;
        this.z += vector3.z * f;
    }

    public final float dot(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        return (this.x * vector3.x) + (this.y * vector3.y) + (this.z * vector3.z);
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof LLVector3)) {
            return false;
        }
        if (this.x == ((LLVector3) other).x) {
            if (this.y == ((LLVector3) other).y) {
                if (this.z == ((LLVector3) other).z) {
                    return true;
                }
            }
        }
        return false;
    }

    public final float getDistanceTo(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        float f = this.x - vector3.x;
        float f2 = this.y - vector3.y;
        float f3 = this.z - vector3.z;
        return (float) Math.sqrt((f * f) + (f2 * f2) + (f3 * f3));
    }

    public final float getMax() {
        return Math.max(Math.max(this.x, this.y), this.z);
    }

    public final LLVector3 getRotatedOffset(float f, float f2) {
        float f3 = (3.1415927f * f2) / 180.0f;
        return new LLVector3((((float) Math.cos(f3)) * f) + this.x, (((float) Math.sin(f3)) * f) + this.y, this.z);
    }

    public int hashCode() {
        return Float.floatToIntBits(this.x) + Float.floatToIntBits(this.y) + Float.floatToIntBits(this.z);
    }

    public final boolean isZero() {
        if (this.x == 0.0f) {
            if (this.y == 0.0f) {
                if (this.z == 0.0f) {
                    return true;
                }
            }
        }
        return false;
    }

    public final float magVec() {
        return (float) Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
    }

    public final float magVecSquared() {
        return (this.x * this.x) + (this.y * this.y) + (this.z * this.z);
    }

    public final void mul(float f) {
        this.x *= f;
        this.y *= f;
        this.z *= f;
    }

    public final void mul(LLQuaternion quaternion) {
        Intrinsics.checkNotNullParameter(quaternion, "quaternion");
        float f = (((-quaternion.getX()) * this.x) - (quaternion.getY() * this.y)) - (quaternion.getZ() * this.z);
        float f2 = ((quaternion.getW() * this.x) + (quaternion.getY() * this.z)) - (quaternion.getZ() * this.y);
        float f3 = ((quaternion.getW() * this.y) + (quaternion.getZ() * this.x)) - (quaternion.getX() * this.z);
        float f4 = ((quaternion.getW() * this.z) + (quaternion.getX() * this.y)) - (quaternion.getY() * this.x);
        this.x = ((((-f) * quaternion.getX()) + (quaternion.getW() * f2)) - (quaternion.getZ() * f3)) + (quaternion.getY() * f4);
        this.y = ((((-f) * quaternion.getY()) + (quaternion.getW() * f3)) - (quaternion.getX() * f4)) + (quaternion.getZ() * f2);
        this.z = ((((-f) * quaternion.getZ()) + (quaternion.getW() * f4)) - (quaternion.getY() * f2)) + (quaternion.getX() * f3);
    }

    public final void mul(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x *= vector3.x;
        this.y *= vector3.y;
        this.z *= vector3.z;
    }

    public final void mulWeighted(ImmutableVector immutableVector, float f) {
        Intrinsics.checkNotNullParameter(immutableVector, "immutableVector");
        this.x *= (immutableVector.x * f) + 1.0f;
        this.y *= (immutableVector.y * f) + 1.0f;
        this.z *= (immutableVector.z * f) + 1.0f;
    }

    public final void mulWeighted(LLVector3 vector3, float f) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x *= (vector3.x * f) + 1.0f;
        this.y *= (vector3.y * f) + 1.0f;
        this.z *= (vector3.z * f) + 1.0f;
    }

    public final float normVec() {
        float sqrtVal = (float) Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
        if (sqrtVal > 1.0E-7f) {
            float f = 1.0f / sqrtVal;
            this.x *= f;
            this.y *= f;
            this.z *= f;
        } else {
            this.x = 0.0f;
            this.y = 0.0f;
            this.z = 0.0f;
        }
        return sqrtVal;
    }

    public final void set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public final void set(LLVector3 vector3) {
        if (vector3 != null) {
            this.x = vector3.x;
            this.y = vector3.y;
            this.z = vector3.z;
        }
    }

    public final void setAdd(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.x = vector3.x + vector33.x;
        this.y = vector3.y + vector33.y;
        this.z = vector3.z + vector33.z;
    }

    public final void setCross(LLVector3 cross) {
        Intrinsics.checkNotNullParameter(cross, "cross");
        float f = (this.y * cross.z) - (cross.y * this.z);
        float f2 = (this.z * cross.x) - (cross.z * this.x);
        float f3 = (this.x * cross.y) - (cross.x * this.y);
        this.x = f;
        this.y = f2;
        this.z = f3;
    }

    public final void setLerp(LLVector3 vector3, float f, LLVector3 vector33, float f2) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.x = (vector3.x * f) + (vector33.x * f2);
        this.y = (vector3.y * f) + (vector33.y * f2);
        this.z = (vector3.z * f) + (vector33.z * f2);
    }

    public final void setLerp(LLVector3 vector3, LLVector3 vector33, float f) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.x = vector3.x + ((vector33.x - vector3.x) * f);
        this.y = vector3.y + ((vector33.y - vector3.y) * f);
        this.z = vector3.z + ((vector33.z - vector3.z) * f);
    }

    public final void setMul(LLVector3 vector3, float f) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x = vector3.x * f;
        this.y = vector3.y * f;
        this.z = vector3.z * f;
    }

    public final void setMul(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.x = vector3.x * vector33.x;
        this.y = vector3.y * vector33.y;
        this.z = vector3.z * vector33.z;
    }

    public final void setSub(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.x = vector3.x - vector33.x;
        this.y = vector3.y - vector33.y;
        this.z = vector3.z - vector33.z;
    }

    public final void sub(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x -= vector3.x;
        this.y -= vector3.y;
        this.z -= vector3.z;
    }

    public final LLSDNode toLLSD() {
        return new LLSDMap(new LLSDMap.LLSDMapEntry("X", new LLSDDouble(this.x)), new LLSDMap.LLSDMapEntry("Y", new LLSDDouble(this.y)), new LLSDMap.LLSDMapEntry("Z", new LLSDDouble(this.z)));
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(%f, %f, %f)", Arrays.copyOf(new Object[]{Float.valueOf(this.x), Float.valueOf(this.y), Float.valueOf(this.z)}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    /* JADX INFO: compiled from: LLVector3.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0014\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u0006H\u0007J \u0010\u000b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u00062\u0006\u0010\f\u001a\u00020\u0004H\u0007J\u0010\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000fH\u0007J0\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\f\u001a\u00020\u00042\u0006\u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u0004H\u0007J0\u0010\u0014\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\f\u001a\u00020\u00042\u0006\u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u0004H\u0007J\u0010\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0017H\u0007J\u0018\u0010\u0018\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u0006H\u0007R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3$Companion;", "", "()V", "FP_MAG_THRESHOLD", "", "Zero", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "z_axis", "cross", "vector3", "vector33", "lerp", "f", "parseFloatVec", "byteBuffer", "Ljava/nio/ByteBuffer;", "parseU16Vec", "f2", "f3", "f4", "parseU8Vec", "scaleFromMatrix", "floats", "", "sub", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LLVector3 cross(LLVector3 vector3, LLVector3 vector33) {
            Intrinsics.checkNotNullParameter(vector3, "vector3");
            Intrinsics.checkNotNullParameter(vector33, "vector33");
            return new LLVector3((vector3.getY() * vector33.getZ()) - (vector33.getY() * vector3.getZ()), (vector3.getZ() * vector33.getX()) - (vector33.getZ() * vector3.getX()), (vector3.getX() * vector33.getY()) - (vector33.getX() * vector3.getY()));
        }

        @JvmStatic
        public final LLVector3 lerp(LLVector3 vector3, LLVector3 vector33, float f) {
            Intrinsics.checkNotNullParameter(vector3, "vector3");
            Intrinsics.checkNotNullParameter(vector33, "vector33");
            return new LLVector3(vector3.getX() + ((vector33.getX() - vector3.getX()) * f), vector3.getY() + ((vector33.getY() - vector3.getY()) * f), vector3.getZ() + ((vector33.getZ() - vector3.getZ()) * f));
        }

        @JvmStatic
        public final LLVector3 parseFloatVec(ByteBuffer byteBuffer) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            return new LLVector3(byteBuffer.getFloat(), byteBuffer.getFloat(), byteBuffer.getFloat());
        }

        @JvmStatic
        public final LLVector3 parseU16Vec(ByteBuffer byteBuffer, float f, float f2, float f3, float f4) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            return new LLVector3(LLTersePacking.U16_to_float(byteBuffer.getShort() & 0xFFFF, f, f2), LLTersePacking.U16_to_float(byteBuffer.getShort() & 0xFFFF, f, f2), LLTersePacking.U16_to_float(65535 & byteBuffer.getShort(), f3, f4));
        }

        @JvmStatic
        public final LLVector3 parseU8Vec(ByteBuffer byteBuffer, float f, float f2, float f3, float f4) {
            Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
            return new LLVector3(LLTersePacking.U8_to_float(byteBuffer.get() & 255, f, f2), LLTersePacking.U8_to_float(byteBuffer.get() & 255, f, f2), LLTersePacking.U8_to_float(byteBuffer.get() & 255, f3, f4));
        }

        @JvmStatic
        public final LLVector3 scaleFromMatrix(float[] floats) {
            Intrinsics.checkNotNullParameter(floats, "floats");
            return new LLVector3((float) Math.sqrt((floats[0] * floats[0]) + (floats[1] * floats[1]) + (floats[2] * floats[2])), (float) Math.sqrt((floats[4] * floats[4]) + (floats[5] * floats[5]) + (floats[6] * floats[6])), (float) Math.sqrt((floats[8] * floats[8]) + (floats[9] * floats[9]) + (floats[10] * floats[10])));
        }

        @JvmStatic
        public final LLVector3 sub(LLVector3 vector3, LLVector3 vector33) {
            Intrinsics.checkNotNullParameter(vector3, "vector3");
            Intrinsics.checkNotNullParameter(vector33, "vector33");
            return new LLVector3(vector3.getX() - vector33.getX(), vector3.getY() - vector33.getY(), vector3.getZ() - vector33.getZ());
        }
    }
}
