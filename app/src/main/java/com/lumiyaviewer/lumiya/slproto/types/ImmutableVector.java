package com.lumiyaviewer.lumiya.slproto.types;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ImmutableVector.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u001d\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006¢\u0006\u0002\u0010\tJ\u0010\u0010\n\u001a\u00020\u00062\b\u0010\u000b\u001a\u0004\u0018\u00010\u0000J\u001e\u0010\n\u001a\u00020\u00062\u0006\u0010\f\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u0006J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0010\u0010\u0012\u001a\u00020\u00062\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003J\b\u0010\u0013\u001a\u00020\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0016H\u0017R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "", "lLVector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "x", "", "y", "z", "(FFF)V", "distanceTo", "immutableVector", "f", "f2", "f3", "equals", "", "other", "getDistanceTo", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ImmutableVector {
    public final float x;
    public final float y;
    public final float z;

    public ImmutableVector(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public ImmutableVector(LLVector3 lLVector3) {
        this(lLVector3.getX(), lLVector3.getY(), lLVector3.getZ());
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
    }

    public final float distanceTo(float f, float f2, float f3) {
        float f4 = f - this.x;
        float f5 = f2 - this.y;
        float f6 = f3 - this.z;
        return (float) Math.sqrt((f4 * f4) + (f5 * f5) + (f6 * f6));
    }

    public final float distanceTo(ImmutableVector immutableVector) {
        if (immutableVector == null) {
            return Float.NaN;
        }
        float f = this.x - immutableVector.x;
        float f2 = this.y - immutableVector.y;
        float f3 = this.z - immutableVector.z;
        return (float) Math.sqrt((f * f) + (f2 * f2) + (f3 * f3));
    }

    public final float getDistanceTo(LLVector3 lLVector3) {
        if (lLVector3 == null) {
            return Float.NaN;
        }
        float f = this.x - lLVector3.getX();
        float f2 = this.y - lLVector3.getY();
        float f3 = this.z - lLVector3.getZ();
        return (float) Math.sqrt((f * f) + (f2 * f2) + (f3 * f3));
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ImmutableVector)) {
            return false;
        }
        if (this.x == ((ImmutableVector) other).x) {
            if (this.y == ((ImmutableVector) other).y) {
                if (this.z == ((ImmutableVector) other).z) {
                    return true;
                }
            }
        }
        return false;
    }

    public int hashCode() {
        return Float.floatToRawIntBits(this.x) + Float.floatToRawIntBits(this.y) + Float.floatToRawIntBits(this.z);
    }

    public String toString() {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("(%f,%f,%f)", Arrays.copyOf(new Object[]{Float.valueOf(this.x), Float.valueOf(this.y), Float.valueOf(this.z)}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}
