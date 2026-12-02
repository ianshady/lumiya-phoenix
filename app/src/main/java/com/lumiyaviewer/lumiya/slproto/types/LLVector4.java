package com.lumiyaviewer.lumiya.slproto.types;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: LLVector4.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0010\u0002\n\u0002\b\u000b\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u0000 '2\u00020\u0001:\u0001'B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u001f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0004¢\u0006\u0002\u0010\u0007B'\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0004\u0012\u0006\u0010\b\u001a\u00020\u0004¢\u0006\u0002\u0010\tB\u000f\b\u0016\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fB\u000f\b\u0016\u0012\u0006\u0010\r\u001a\u00020\u0000¢\u0006\u0002\u0010\u000eJ\u000e\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\r\u001a\u00020\u0000J\u0006\u0010\u001b\u001a\u00020\u001aJ\u000e\u0010\u001c\u001a\u00020\u00042\u0006\u0010\r\u001a\u00020\u0000J\u000e\u0010\u001d\u001a\u00020\u001a2\u0006\u0010\u001e\u001a\u00020\u0004J\u0006\u0010\u001f\u001a\u00020\u0004J\u000e\u0010 \u001a\u00020\u001a2\u0006\u0010\r\u001a\u00020\u0000J\u001e\u0010 \u001a\u00020\u001a2\u0006\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0004J\u000e\u0010!\u001a\u00020\u001a2\u0006\u0010\"\u001a\u00020\u0000J\u000e\u0010#\u001a\u00020\u001a2\u0006\u0010$\u001a\u00020\u0000J\b\u0010%\u001a\u00020&H\u0016R\u001a\u0010\b\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0010\"\u0004\b\u0014\u0010\u0012R\u001a\u0010\u0005\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0010\"\u0004\b\u0016\u0010\u0012R\u001a\u0010\u0006\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0010\"\u0004\b\u0018\u0010\u0012¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "", "()V", "x", "", "y", "z", "(FFF)V", "w", "(FFFF)V", "vector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "vector4", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;)V", "getW", "()F", "setW", "(F)V", "getX", "setX", "getY", "setY", "getZ", "setZ", "add", "", "clear", "dot3", "mul", "f", "normalize3", "set", "setMax", "max", "setMin", "min", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLVector4 {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static float FP_MAG_THRESHOLD = 1.0E-7f;
    private float w;
    private float x;
    private float y;
    private float z;

    @JvmStatic
    public static final LLVector4 add(LLVector4 lLVector4, LLVector4 lLVector5) {
        return INSTANCE.add(lLVector4, lLVector5);
    }

    @JvmStatic
    public static final LLVector4 cross3(LLVector4 lLVector4, LLVector4 lLVector5) {
        return INSTANCE.cross3(lLVector4, lLVector5);
    }

    @JvmStatic
    public static final LLVector4 sub(LLVector4 lLVector4, LLVector4 lLVector5) {
        return INSTANCE.sub(lLVector4, lLVector5);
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

    public LLVector4() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.w = 0.0f;
    }

    public LLVector4(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = 0.0f;
    }

    public LLVector4(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public LLVector4(LLVector3 vector3) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        this.x = vector3.getX();
        this.y = vector3.getY();
        this.z = vector3.getZ();
        this.w = 0.0f;
    }

    public LLVector4(LLVector4 vector4) {
        Intrinsics.checkNotNullParameter(vector4, "vector4");
        this.x = vector4.x;
        this.y = vector4.y;
        this.z = vector4.z;
        this.w = vector4.w;
    }

    public final void add(LLVector4 vector4) {
        Intrinsics.checkNotNullParameter(vector4, "vector4");
        this.x += vector4.x;
        this.y += vector4.y;
        this.z += vector4.z;
        this.w += vector4.w;
    }

    public final void clear() {
        this.x = 0.0f;
        this.y = 0.0f;
        this.z = 0.0f;
        this.w = 0.0f;
    }

    public final float dot3(LLVector4 vector4) {
        Intrinsics.checkNotNullParameter(vector4, "vector4");
        return (this.x * vector4.x) + (this.y * vector4.y) + (this.z * vector4.z);
    }

    public final void mul(float f) {
        this.x *= f;
        this.y *= f;
        this.z *= f;
        this.w *= f;
    }

    public final float normalize3() {
        float sqrt = (float) Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
        if (sqrt > 1.0E-7f) {
            float f = 1.0f / sqrt;
            this.x *= f;
            this.y *= f;
            this.z *= f;
        } else {
            this.x = 0.0f;
            this.y = 0.0f;
            this.z = 0.0f;
        }
        return sqrt;
    }

    public final void set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = 0.0f;
    }

    public final void set(LLVector4 vector4) {
        Intrinsics.checkNotNullParameter(vector4, "vector4");
        this.x = vector4.x;
        this.y = vector4.y;
        this.z = vector4.z;
        this.w = vector4.w;
    }

    public final void setMax(LLVector4 max) {
        Intrinsics.checkNotNullParameter(max, "max");
        this.x = Math.max(this.x, max.x);
        this.y = Math.max(this.y, max.y);
        this.z = Math.max(this.z, max.z);
        this.w = Math.max(this.w, max.w);
    }

    public final void setMin(LLVector4 min) {
        Intrinsics.checkNotNullParameter(min, "min");
        this.x = Math.min(this.x, min.x);
        this.y = Math.min(this.y, min.y);
        this.z = Math.min(this.z, min.z);
        this.w = Math.min(this.w, min.w);
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(%f, %f, %f)", Arrays.copyOf(new Object[]{Float.valueOf(this.x), Float.valueOf(this.y), Float.valueOf(this.z)}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    /* JADX INFO: compiled from: LLVector4.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0007J\u0018\u0010\t\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0007J\u0018\u0010\n\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0007R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4$Companion;", "", "()V", "FP_MAG_THRESHOLD", "", "add", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "vector4", "vector43", "cross3", "sub", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LLVector4 add(LLVector4 vector4, LLVector4 vector43) {
            Intrinsics.checkNotNullParameter(vector4, "vector4");
            Intrinsics.checkNotNullParameter(vector43, "vector43");
            return new LLVector4(vector4.getX() + vector43.getX(), vector4.getY() + vector43.getY(), vector4.getZ() + vector43.getZ(), vector4.getW() + vector43.getW());
        }

        @JvmStatic
        public final LLVector4 cross3(LLVector4 vector4, LLVector4 vector43) {
            Intrinsics.checkNotNullParameter(vector4, "vector4");
            Intrinsics.checkNotNullParameter(vector43, "vector43");
            return new LLVector4((vector4.getY() * vector43.getZ()) - (vector4.getZ() * vector43.getY()), (vector4.getZ() * vector43.getX()) - (vector4.getX() * vector43.getZ()), (vector4.getX() * vector43.getY()) - (vector4.getY() * vector43.getX()), 0.0f);
        }

        @JvmStatic
        public final LLVector4 sub(LLVector4 vector4, LLVector4 vector43) {
            Intrinsics.checkNotNullParameter(vector4, "vector4");
            Intrinsics.checkNotNullParameter(vector43, "vector43");
            return new LLVector4(vector4.getX() - vector43.getX(), vector4.getY() - vector43.getY(), vector4.getZ() - vector43.getZ(), vector4.getW() - vector43.getW());
        }
    }
}
