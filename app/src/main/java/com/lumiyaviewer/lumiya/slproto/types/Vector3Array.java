package com.lumiyaviewer.lumiya.slproto.types;

import android.opengl.Matrix;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Vector3Array.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0017\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\u001e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\u0003J.\u0010\f\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u0003J\u0016\u0010\u000f\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u0016\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u0006\u0010\u0013\u001a\u00020\bJ\u001e\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0011J\u001e\u0010\u0017\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u000e\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0002\u001a\u00020\u0003J\u0016\u0010\u0018\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u0016\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u000e\u0010\u001a\u001a\u00020\u00152\u0006\u0010\u0002\u001a\u00020\u0003J&\u0010\u001b\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u001c\u001a\u00020\u00002\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u001e\u0010\u001b\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u0016\u0010\u001d\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0011J\u001e\u0010\u001d\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0011J\u0016\u0010\u001e\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u001f\u001a\u00020 J\u0016\u0010!\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011J\u001e\u0010!\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u001c\u001a\u00020\u00002\u0006\u0010\u000b\u001a\u00020\u0003J&\u0010!\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\"\u001a\u00020\u00152\u0006\u0010#\u001a\u00020\u00152\u0006\u0010$\u001a\u00020\u0015J\u0016\u0010%\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\u0003J\u0016\u0010&\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0002\u001a\u00020\u0003¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;", "Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;", "i", "", "(I)V", "vectorArray", "(Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;I)V", "MatrixScale", "", "fArr", "", "i2", "MatrixTranslate", "fArr2", "i3", "add", "lLVector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "addToVector", "clear", "distToPlane", "", "lLVector32", "fill", "get", "getDistanceTo", "getMaxComponent", "getSub", "vector3Array", "minMaxVector", "mul", "lLQuaternion", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "set", "f", "f2", "f3", "setAdd", "subFromVector", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class Vector3Array extends VectorArray {
    public Vector3Array(int i) {
        super(3, i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public Vector3Array(VectorArray vectorArray, int i) {
        super(vectorArray, i);
        Intrinsics.checkNotNullParameter(vectorArray, "vectorArray");
    }

    public final void MatrixScale(float[] fArr, int i, int i2) {
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i3 = getOffset() + (this.numComponents * i2);
        Matrix.scaleM(fArr, i, d[i3 + 0], d[i3 + 1], d[i3 + 2]);
    }

    public final void MatrixTranslate(float[] fArr, int i, float[] fArr2, int i2, int i3) {
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        Intrinsics.checkNotNullParameter(fArr2, "fArr2");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i4 = getOffset() + (this.numComponents * i3);
        Matrix.translateM(fArr, i, fArr2, i2, d[i4 + 0], d[i4 + 1], d[i4 + 2]);
    }

    public final void add(int i, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        d[i2 + 0] = d[i2 + 0] + lLVector3.getX();
        d[i2 + 1] = d[i2 + 1] + lLVector3.getY();
        d[i2 + 2] = d[i2 + 2] + lLVector3.getZ();
    }

    public final void addToVector(int i, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        lLVector3.setX(lLVector3.getX() + d[i2 + 0]);
        lLVector3.setY(lLVector3.getY() + d[i2 + 1]);
        lLVector3.setZ(d[i2 + 2] + lLVector3.getZ());
    }

    public final void clear() {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i = getOffset();
        int i2 = this.length;
        for (int i3 = 0; i3 < i2; i3++) {
            d[i + 0] = 0.0f;
            d[i + 1] = 0.0f;
            d[i + 2] = 0.0f;
            i += this.numComponents;
        }
    }

    public final float distToPlane(int i, LLVector3 lLVector3, LLVector3 lLVector32) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        Intrinsics.checkNotNullParameter(lLVector32, "lLVector32");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        float f = d[i2 + 0] - lLVector3.getX();
        float f2 = d[i2 + 1] - lLVector3.getY();
        float f3 = d[i2 + 2] - lLVector3.getZ();
        return (lLVector32.getZ() * f3) + (lLVector32.getX() * f) + (lLVector32.getY() * f2);
    }

    public final void fill(int i, int i2, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i3 = (this.numComponents * i) + getOffset();
        for (int i4 = 0; i4 < i2; i4++) {
            d[i3 + 0] = lLVector3.getX();
            d[i3 + 1] = lLVector3.getY();
            d[i3 + 2] = lLVector3.getZ();
            i3 += this.numComponents;
        }
    }

    public final LLVector3 get(int i) {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        return new LLVector3(d[i2 + 0], d[i2 + 1], d[i2 + 2]);
    }

    public final void get(int i, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        lLVector3.setX(d[i2 + 0]);
        lLVector3.setY(d[i2 + 1]);
        lLVector3.setZ(d[i2 + 2]);
    }

    public final float getDistanceTo(int i, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        float f = d[i2 + 0] - lLVector3.getX();
        float f2 = d[i2 + 1] - lLVector3.getY();
        float f3 = d[i2 + 2] - lLVector3.getZ();
        return (float) Math.sqrt((f3 * f3) + (f * f) + (f2 * f2));
    }

    public final float getMaxComponent(int i) {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = (this.numComponents * i) + getOffset();
        float f = d[i2 + 0];
        if (d[i2 + 1] > f) {
            f = d[i2 + 1];
        }
        return d[i2 + 2] > f ? d[i2 + 2] : f;
    }

    public final void getSub(int i, int i2, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i3 = getOffset() + (this.numComponents * i);
        int i4 = getOffset() + (this.numComponents * i2);
        lLVector3.setX(d[i3 + 0] - d[i4 + 0]);
        lLVector3.setY(d[i3 + 1] - d[i4 + 1]);
        lLVector3.setZ(d[i3 + 2] - d[i4 + 2]);
    }

    public final void getSub(int i, Vector3Array vector3Array, int i2, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(vector3Array, "vector3Array");
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        float[] od = vector3Array.data;
        Intrinsics.checkNotNull(od);
        int i3 = getOffset() + (this.numComponents * i);
        int i4 = vector3Array.getOffset() + (vector3Array.numComponents * i2);
        lLVector3.setX(d[i3 + 0] - od[i4 + 0]);
        lLVector3.setY(d[i3 + 1] - od[i4 + 1]);
        lLVector3.setZ(d[i3 + 2] - od[i4 + 2]);
    }

    public final void minMaxVector(int i, LLVector3 lLVector3, LLVector3 lLVector32) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        Intrinsics.checkNotNullParameter(lLVector32, "lLVector32");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        float f = d[i2 + 0];
        float f2 = d[i2 + 1];
        float f3 = d[i2 + 2];
        if (lLVector3.getX() > f) {
            lLVector3.setX(f);
        }
        if (lLVector32.getX() < f) {
            lLVector32.setX(f);
        }
        if (lLVector3.getY() > f2) {
            lLVector3.setY(f2);
        }
        if (lLVector32.getY() < f2) {
            lLVector32.setY(f2);
        }
        if (lLVector3.getZ() > f3) {
            lLVector3.setZ(f3);
        }
        if (lLVector32.getZ() < f3) {
            lLVector32.setZ(f3);
        }
    }

    public final void minMaxVector(LLVector3 lLVector3, LLVector3 lLVector32) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        Intrinsics.checkNotNullParameter(lLVector32, "lLVector32");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i = getOffset();
        int i2 = this.length;
        for (int i3 = 0; i3 < i2; i3++) {
            float f = d[i + 0];
            float f2 = d[i + 1];
            float f3 = d[i + 2];
            if (lLVector3.getX() > f) {
                lLVector3.setX(f);
            }
            if (lLVector32.getX() < f) {
                lLVector32.setX(f);
            }
            if (lLVector3.getY() > f2) {
                lLVector3.setY(f2);
            }
            if (lLVector32.getY() < f2) {
                lLVector32.setY(f2);
            }
            if (lLVector3.getZ() > f3) {
                lLVector3.setZ(f3);
            }
            if (lLVector32.getZ() < f3) {
                lLVector32.setZ(f3);
            }
            i += this.numComponents;
        }
    }

    public final void mul(int i, LLQuaternion lLQuaternion) {
        Intrinsics.checkNotNullParameter(lLQuaternion, "lLQuaternion");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        float f = d[i2 + 0];
        float f2 = d[i2 + 1];
        float f3 = d[i2 + 2];
        float f4 = (((-lLQuaternion.getX()) * f) - (lLQuaternion.getY() * f2)) - (lLQuaternion.getZ() * f3);
        float f5 = ((lLQuaternion.getW() * f) + (lLQuaternion.getY() * f3)) - (lLQuaternion.getZ() * f2);
        float f6 = ((lLQuaternion.getW() * f2) + (lLQuaternion.getZ() * f)) - (lLQuaternion.getX() * f3);
        float f7 = ((lLQuaternion.getX() * f2) + (lLQuaternion.getW() * f3)) - (lLQuaternion.getY() * f);
        d[i2 + 0] = ((((-f4) * lLQuaternion.getX()) + (lLQuaternion.getW() * f5)) - (lLQuaternion.getZ() * f6)) + (lLQuaternion.getY() * f7);
        d[i2 + 1] = ((((-f4) * lLQuaternion.getY()) + (lLQuaternion.getW() * f6)) - (lLQuaternion.getX() * f7)) + (lLQuaternion.getZ() * f5);
        d[i2 + 2] = (((lLQuaternion.getW() * f7) + ((-f4) * lLQuaternion.getZ())) - (lLQuaternion.getY() * f5)) + (lLQuaternion.getX() * f6);
    }

    public final void set(int i, float f, float f2, float f3) {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        d[i2 + 0] = f;
        d[i2 + 1] = f2;
        d[i2 + 2] = f3;
    }

    public final void set(int i, LLVector3 lLVector3) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        d[i2 + 0] = lLVector3.getX();
        d[i2 + 1] = lLVector3.getY();
        d[i2 + 2] = lLVector3.getZ();
    }

    public final void set(int i, Vector3Array vector3Array, int i2) {
        Intrinsics.checkNotNullParameter(vector3Array, "vector3Array");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        float[] od = vector3Array.data;
        Intrinsics.checkNotNull(od);
        int i3 = getOffset() + (this.numComponents * i);
        int i4 = vector3Array.getOffset() + (vector3Array.numComponents * i2);
        d[i3 + 0] = od[i4 + 0];
        d[i3 + 1] = od[i4 + 1];
        d[i3 + 2] = od[i4 + 2];
    }

    public final void setAdd(int i, int i2) {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i3 = (this.numComponents * i) + getOffset();
        int i4 = (this.numComponents * i2) + getOffset();
        for (int i5 = 0; i5 < 3; i5++) {
            d[i3 + i5] = d[i3 + i5] + d[i4 + i5];
            d[i4 + i5] = d[i3 + i5];
        }
    }

    public final void subFromVector(LLVector3 lLVector3, int i) {
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        lLVector3.setX(lLVector3.getX() - d[i2 + 0]);
        lLVector3.setY(lLVector3.getY() - d[i2 + 1]);
        lLVector3.setZ(lLVector3.getZ() - d[i2 + 2]);
    }
}
