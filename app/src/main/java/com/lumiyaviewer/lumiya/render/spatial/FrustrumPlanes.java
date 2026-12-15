package com.lumiyaviewer.lumiya.render.spatial;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FrustrumPlanes.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\t\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J(\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000eH\u0002J \u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000b2\u0006\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u0012\u001a\u00020\u0003H\u0002J\u0018\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00032\b\u0010\u0015\u001a\u0004\u0018\u00010\u0003R\u000e\u0010\u0005\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumPlanes;", "", "matrix", "", "([F)V", "params", "pnIndex", "", "initPlane", "", "i", "", "axis", "sign", "", "planeDistance", "paramsIndex", "pnIndexBase", "vector", "testBoundingBox", "boxMin", "nearDistanceOut", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrustrumPlanes {
    public static final int INSIDE = 1;
    public static final int INTERSECT = 0;
    private static final int NUM_PLANES = 6;
    public static final int OUTSIDE = -1;
    private final float[] params;
    private final int[] pnIndex;

    public FrustrumPlanes(float[] matrix) {
        Intrinsics.checkNotNullParameter(matrix, "matrix");
        this.params = new float[24];
        this.pnIndex = new int[36];
        for (int i = 0; i < 6; i++) {
            initPlane(i, matrix, 2 - (i / 2), (i & 1) != 0 ? -1.0f : 1.0f);
        }
    }

    private final void initPlane(int i, float[] matrix, int axis, float sign) {
        int base = i * 4;
        for (int j = 0; j < 4; j++) {
            this.params[base + j] = matrix[(j * 4) + 3] + (matrix[(j * 4) + axis] * sign);
        }
        float lengthSquared = 0.0f;
        for (int k = 0; k < 3; k++) {
            float value = this.params[base + k];
            lengthSquared += value * value;
        }
        float length = (float) Math.sqrt(lengthSquared);
        for (int m = 0; m < 4; m++) {
            this.params[base + m] = this.params[base + m] / length;
        }
        for (int n = 0; n < 3; n++) {
            this.pnIndex[(i * 6) + n] = this.params[base + n] >= 0.0f ? n + 3 : n;
            this.pnIndex[(i * 6) + n + 3] = this.params[base + n] >= 0.0f ? n : n + 3;
        }
    }

    private final float planeDistance(int paramsIndex, int pnIndexBase, float[] vector) {
        float sum = 0.0f;
        for (int j = 0; j < 3; j++) {
            sum += this.params[paramsIndex + j] * vector[this.pnIndex[pnIndexBase + j]];
        }
        return this.params[paramsIndex + 3] + sum;
    }

    public final int testBoundingBox(float[] boxMin, float[] nearDistanceOut) {
        Intrinsics.checkNotNullParameter(boxMin, "boxMin");
        int pnIndexBase = 0;
        int paramsIndex = 0;
        for (int j = 0; j < 6; j++) {
            if (planeDistance(paramsIndex, pnIndexBase, boxMin) < 0.0f) {
                return -1;
            }
            float farDistance = planeDistance(paramsIndex, pnIndexBase + 3, boxMin);
            if (j == 0 && nearDistanceOut != null) {
                nearDistanceOut[0] = farDistance;
            }
            if (farDistance < 0.0f) {
                return 0;
            }
            paramsIndex += 4;
            pnIndexBase += 6;
        }
        return 1;
    }

    /* BUILD 9.44 (FPS audit #3): wholly-outside test for one
     * box against every plane, with no early INTERSECT exit.
     * testBoundingBox above returns INTERSECT as soon as one
     * plane straddles the box, without checking the remaining
     * planes -- right for the node walk (a straddling node is
     * kept and its children tested), but it would keep a prim
     * wholly outside in x merely for straddling in z. Here a
     * box is outside iff some plane has even its maximum-
     * distance corner (the pnIndex corner testBoundingBox
     * checks first) behind it. Same planes, same corner
     * arithmetic; the node walk is unchanged. */
    public final boolean isBoxOutside(float[] box) {
        Intrinsics.checkNotNullParameter(box, "box");
        int pnIndexBase = 0;
        int paramsIndex = 0;
        for (int j = 0; j < 6; j++) {
            if (planeDistance(paramsIndex, pnIndexBase, box) < 0.0f) {
                return true;
            }
            paramsIndex += 4;
            pnIndexBase += 6;
        }
        return false;
    }
}
