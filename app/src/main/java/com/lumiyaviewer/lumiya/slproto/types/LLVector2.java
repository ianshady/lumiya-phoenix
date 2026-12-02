package com.lumiyaviewer.lumiya.slproto.types;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: LLVector2.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u000b\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\n\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u0000 \"2\u00020\u0001:\u0001\"B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0017\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0004¢\u0006\u0002\u0010\u0006B\u000f\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\u0000¢\u0006\u0002\u0010\bJ\u000e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0007\u001a\u00020\u0000J\u000e\u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u0000J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u0006\u0010\u0017\u001a\u00020\u0004J\u000e\u0010\u0018\u001a\u00020\u00102\u0006\u0010\u0019\u001a\u00020\u0004J\u0006\u0010\u001a\u001a\u00020\u0004J\u0016\u0010\u001b\u001a\u00020\u00102\u0006\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0004J\u000e\u0010\u001c\u001a\u00020\u00102\u0006\u0010\u001d\u001a\u00020\u0000J\u000e\u0010\u001e\u001a\u00020\u00102\u0006\u0010\u001f\u001a\u00020\u0000J\b\u0010 \u001a\u00020!H\u0016R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\fR\u001a\u0010\u0005\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\n\"\u0004\b\u000e\u0010\f¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "", "()V", "x", "", "y", "(FF)V", "vector2", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;)V", "getX", "()F", "setX", "(F)V", "getY", "setY", "add", "", "dot", "equals", "", "other", "hashCode", "", "magVec", "mul", "f", "normVec", "set", "setMax", "max", "setMin", "min", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLVector2 {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static float FP_MAG_THRESHOLD = 1.0E-7f;
    private float x;
    private float y;

    @JvmStatic
    public static final LLVector2 sub(LLVector2 lLVector2, LLVector2 lLVector3) {
        return INSTANCE.sub(lLVector2, lLVector3);
    }

    @JvmStatic
    public static final LLVector2 sum(LLVector2 lLVector2, LLVector2 lLVector3) {
        return INSTANCE.sum(lLVector2, lLVector3);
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

    public LLVector2() {
        this.x = 0.0f;
        this.y = 0.0f;
    }

    public LLVector2(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public LLVector2(LLVector2 vector2) {
        Intrinsics.checkNotNullParameter(vector2, "vector2");
        this.x = vector2.x;
        this.y = vector2.y;
    }

    public final void add(LLVector2 vector2) {
        Intrinsics.checkNotNullParameter(vector2, "vector2");
        this.x += vector2.x;
        this.y += vector2.y;
    }

    public final float dot(LLVector2 vector2) {
        Intrinsics.checkNotNullParameter(vector2, "vector2");
        return (this.x * vector2.x) + (this.y * vector2.y);
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof LLVector2)) {
            return false;
        }
        if (this.x == ((LLVector2) other).x) {
            if (this.y == ((LLVector2) other).y) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return Float.floatToIntBits(this.x) + Float.floatToIntBits(this.y);
    }

    public final float magVec() {
        return (float) Math.sqrt((this.x * this.x) + (this.y * this.y));
    }

    public final void mul(float f) {
        this.x *= f;
        this.y *= f;
    }

    public final float normVec() {
        float sqrt = (float) Math.sqrt((this.x * this.x) + (this.y * this.y));
        if (sqrt > 1.0E-7f) {
            float f = 1.0f / sqrt;
            this.x *= f;
            this.y *= f;
        } else {
            this.x = 0.0f;
            this.y = 0.0f;
        }
        return sqrt;
    }

    public final void set(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public final void setMax(LLVector2 max) {
        Intrinsics.checkNotNullParameter(max, "max");
        this.x = Math.max(this.x, max.x);
        this.y = Math.max(this.y, max.y);
    }

    public final void setMin(LLVector2 min) {
        Intrinsics.checkNotNullParameter(min, "min");
        this.x = Math.min(this.x, min.x);
        this.y = Math.min(this.y, min.y);
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(%f, %f)", Arrays.copyOf(new Object[]{Float.valueOf(this.x), Float.valueOf(this.y)}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    /* JADX INFO: compiled from: LLVector2.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0007J\u0018\u0010\t\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0007R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2$Companion;", "", "()V", "FP_MAG_THRESHOLD", "", "sub", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "vector2", "vector23", "sum", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LLVector2 sub(LLVector2 vector2, LLVector2 vector23) {
            Intrinsics.checkNotNullParameter(vector2, "vector2");
            Intrinsics.checkNotNullParameter(vector23, "vector23");
            return new LLVector2(vector2.getX() - vector23.getX(), vector2.getY() - vector23.getY());
        }

        @JvmStatic
        public final LLVector2 sum(LLVector2 vector2, LLVector2 vector23) {
            Intrinsics.checkNotNullParameter(vector2, "vector2");
            Intrinsics.checkNotNullParameter(vector23, "vector23");
            return new LLVector2(vector2.getX() + vector23.getX(), vector2.getY() + vector23.getY());
        }
    }
}
