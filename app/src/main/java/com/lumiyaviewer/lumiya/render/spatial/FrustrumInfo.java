package com.lumiyaviewer.lumiya.render.spatial;

import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FrustrumInfo.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0003\u0018\u00002\u00020\u0001B7\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bBG\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\f\u001a\u00020\b\u0012\u0006\u0010\r\u001a\u00020\n¢\u0006\u0002\u0010\u000eJ\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0013\u001a\u00020\nH\u0016R\u0010\u0010\u000f\u001a\u00020\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumInfo;", "", "viewX", "", "viewY", "viewZ", "viewDistance", "floats", "", TypedValues.CycleType.S_WAVE_OFFSET, "", "(FFFF[FI)V", "floats2", "offset2", "(FFFF[FI[FI)V", "mvpMatrix", "equals", "", "other", "hashCode", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrustrumInfo {
    public final float[] mvpMatrix;
    public final float viewDistance;
    public final float viewX;
    public final float viewY;
    public final float viewZ;

    public FrustrumInfo(float viewX, float viewY, float viewZ, float viewDistance, float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        this.viewX = viewX;
        this.viewY = viewY;
        this.viewZ = viewZ;
        this.viewDistance = viewDistance;
        this.mvpMatrix = new float[16];
        System.arraycopy(floats, offset, this.mvpMatrix, 0, 16);
    }

    public FrustrumInfo(float viewX, float viewY, float viewZ, float viewDistance, float[] floats, int offset, float[] floats2, int offset2) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        Intrinsics.checkNotNullParameter(floats2, "floats2");
        this.viewX = viewX;
        this.viewY = viewY;
        this.viewZ = viewZ;
        this.viewDistance = viewDistance;
        this.mvpMatrix = new float[16];
        Matrix.multiplyMM(this.mvpMatrix, 0, floats2, offset2, floats, offset);
    }

    public boolean equals(Object other) {
        if (!(other instanceof FrustrumInfo)) {
            return false;
        }
        if (!(((FrustrumInfo) other).viewX == this.viewX)) {
            return false;
        }
        if (!(((FrustrumInfo) other).viewY == this.viewY)) {
            return false;
        }
        if (((FrustrumInfo) other).viewZ == this.viewZ) {
            return ((((FrustrumInfo) other).viewDistance > this.viewDistance ? 1 : (((FrustrumInfo) other).viewDistance == this.viewDistance ? 0 : -1)) == 0) && Arrays.equals(this.mvpMatrix, ((FrustrumInfo) other).mvpMatrix);
        }
        return false;
    }

    public int hashCode() {
        return Float.floatToIntBits(this.viewX) + 0 + Float.floatToIntBits(this.viewY) + Float.floatToIntBits(this.viewZ) + Float.floatToIntBits(this.viewDistance) + Arrays.hashCode(this.mvpMatrix);
    }
}
