package com.lumiyaviewer.lumiya.slproto.types;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VectorArray.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0014\n\u0002\b\n\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005B\u0017\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0000\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0002\u0010\bJ\u0006\u0010\u000f\u001a\u00020\nJ\u000e\u0010\u0010\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u0003J\u0006\u0010\u0012\u001a\u00020\u0003J\u0006\u0010\u0013\u001a\u00020\u0003R\u0014\u0010\t\u001a\u0004\u0018\u00010\n8\u0004@\u0004X\u0085\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u00020\u00038\u0004@\u0004X\u0085\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0004@\u0004X\u0085\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u00020\u0003X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000e¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;", "", "numComponents", "", "length", "(II)V", "vectorArray", TypedValues.CycleType.S_WAVE_OFFSET, "(Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;I)V", "data", "", "getOffset", "()I", "setOffset", "(I)V", "getData", "getElementOffset", "i", "getLength", "getNumComponents", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class VectorArray {
    protected float[] data;
    protected int length;
    protected int numComponents;
    private int offset;

    protected final int getOffset() {
        return this.offset;
    }

    protected final void setOffset(int i) {
        this.offset = i;
    }

    public VectorArray(int numComponents, int length) {
        this.data = new float[numComponents * length];
        this.numComponents = numComponents;
        this.length = length;
        this.offset = 0;
    }

    public VectorArray(VectorArray vectorArray, int offset) {
        Intrinsics.checkNotNullParameter(vectorArray, "vectorArray");
        this.data = vectorArray.data;
        this.numComponents = vectorArray.numComponents;
        this.length = vectorArray.length;
        this.offset = offset;
    }

    public final float[] getData() {
        float[] fArr = this.data;
        Intrinsics.checkNotNull(fArr);
        return fArr;
    }

    public final int getElementOffset(int i) {
        return this.offset + (this.numComponents * i);
    }

    public final int getLength() {
        return this.length;
    }

    public final int getNumComponents() {
        return this.numComponents;
    }
}
