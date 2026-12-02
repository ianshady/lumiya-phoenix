package com.lumiyaviewer.lumiya.slproto.types;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Vector2Array.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0007\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0017\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\u0016\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nJ\u0016\u0010\u000b\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nJ\u0016\u0010\f\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nJ&\u0010\r\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u00002\u0006\u0010\u000f\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nJ\u0016\u0010\u0010\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\nJ\u001e\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\nJ\u001e\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014J\u0018\u0010\u0016\u001a\u00020\b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000f\u001a\u00020\u0003H\u0016¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/Vector2Array;", "Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;", "i", "", "(I)V", "vectorArray", "(Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;I)V", "add", "", "lLVector2", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "addToVector", "get", "getSub", "vector2Array", "i2", "minMaxVector", "lLVector22", "set", "f", "", "f2", "swap", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class Vector2Array extends VectorArray {
    public Vector2Array(int i) {
        super(2, i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public Vector2Array(VectorArray vectorArray, int i) {
        super(vectorArray, i);
        Intrinsics.checkNotNullParameter(vectorArray, "vectorArray");
    }

    public final void add(int i, LLVector2 lLVector2) {
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        d[i2 + 0] = d[i2 + 0] + lLVector2.getX();
        d[i2 + 1] = d[i2 + 1] + lLVector2.getY();
    }

    public final void addToVector(int i, LLVector2 lLVector2) {
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        lLVector2.setX(lLVector2.getX() + d[i2 + 0]);
        lLVector2.setY(d[i2 + 1] + lLVector2.getY());
    }

    public final void get(int i, LLVector2 lLVector2) {
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        lLVector2.setX(d[i2 + 0]);
        lLVector2.setY(d[i2 + 1]);
    }

    public final void getSub(int i, Vector2Array vector2Array, int i2, LLVector2 lLVector2) {
        Intrinsics.checkNotNullParameter(vector2Array, "vector2Array");
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        float[] od = vector2Array.data;
        Intrinsics.checkNotNull(od);
        int i3 = getOffset() + (this.numComponents * i);
        int i4 = vector2Array.getOffset() + (vector2Array.numComponents * i2);
        lLVector2.setX(d[i3 + 0] - od[i4 + 0]);
        lLVector2.setY(d[i3 + 1] - od[i4 + 1]);
    }

    public final void minMaxVector(int i, LLVector2 lLVector2, LLVector2 lLVector22) {
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        Intrinsics.checkNotNullParameter(lLVector22, "lLVector22");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        float f = d[i2 + 0];
        float f2 = d[i2 + 1];
        if (lLVector2.getX() > f) {
            lLVector2.setX(f);
        }
        if (lLVector22.getX() < f) {
            lLVector22.setX(f);
        }
        if (lLVector2.getY() > f2) {
            lLVector2.setY(f2);
        }
        if (lLVector22.getY() < f2) {
            lLVector22.setY(f2);
        }
    }

    public final void minMaxVector(LLVector2 lLVector2, LLVector2 lLVector22) {
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        Intrinsics.checkNotNullParameter(lLVector22, "lLVector22");
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i = getOffset();
        int i2 = this.length;
        for (int i3 = 0; i3 < i2; i3++) {
            float f = d[i + 0];
            float f2 = d[i + 1];
            if (lLVector2.getX() > f) {
                lLVector2.setX(f);
            }
            if (lLVector22.getX() < f) {
                lLVector22.setX(f);
            }
            if (lLVector2.getY() > f2) {
                lLVector2.setY(f2);
            }
            if (lLVector22.getY() < f2) {
                lLVector22.setY(f2);
            }
            i += this.numComponents;
        }
    }

    public final void set(int i, float f, float f2) {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i2 = getOffset() + (this.numComponents * i);
        d[i2 + 0] = f;
        d[i2 + 1] = f2;
    }

    public void swap(int i, int i2) {
        float[] d = this.data;
        Intrinsics.checkNotNull(d);
        int i3 = (this.numComponents * i) + getOffset();
        int i4 = (this.numComponents * i2) + getOffset();
        for (int i5 = 0; i5 < 2; i5++) {
            float f = d[i3 + i5];
            d[i3 + i5] = d[i4 + i5];
            d[i4 + i5] = f;
        }
    }
}
