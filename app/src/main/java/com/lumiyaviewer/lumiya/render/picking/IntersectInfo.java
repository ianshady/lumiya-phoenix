package com.lumiyaviewer.lumiya.render.picking;

import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: IntersectInfo.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0000\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007B\u000f\b\u0016\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nB'\b\u0016\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\u0006\u0012\u0006\u0010\f\u001a\u00020\r\u0012\u0006\u0010\u000e\u001a\u00020\r¢\u0006\u0002\u0010\u000fR\u0010\u0010\u000b\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u00020\u00118\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\t8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u00020\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u00020\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u00020\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/IntersectInfo;", "", "source", "textureMatrix", "", TypedValues.CycleType.S_WAVE_OFFSET, "", "(Lcom/lumiyaviewer/lumiya/render/picking/IntersectInfo;[FI)V", "intersectPoint", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;)V", "faceID", "u", "", "v", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;IFF)V", "faceKnown", "", "s", "t", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class IntersectInfo {
    public final int faceID;
    public final boolean faceKnown;
    public final LLVector4 intersectPoint;
    public final float s;
    public final float t;
    /* BUILD 9.32: prim-local unit normal/binormal of the
     * hit triangle (zero when face not known). Transformed
     * to world axes by TouchSurface at touch time. */
    public final float nx;
    public final float ny;
    public final float nz;
    public final float bx;
    public final float by;
    public final float bz;
    public final float u;
    public final float v;

    public IntersectInfo(IntersectInfo source, float[] textureMatrix, int offset) {
        Intrinsics.checkNotNullParameter(source, "source");
        Intrinsics.checkNotNullParameter(textureMatrix, "textureMatrix");
        this.intersectPoint = source.intersectPoint;
        this.faceID = source.faceID;
        this.s = source.s;
        this.t = source.t;
        this.faceKnown = source.faceKnown;
        this.nx = source.nx;
        this.ny = source.ny;
        this.nz = source.nz;
        this.bx = source.bx;
        this.by = source.by;
        this.bz = source.bz;
        if (this.faceKnown) {
            float[] coordinates = {this.s, this.t, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f};
            Matrix.multiplyMV(coordinates, 4, textureMatrix, offset, coordinates, 0);
            this.u = coordinates[4];
            this.v = coordinates[5];
            return;
        }
        this.u = source.u;
        this.v = source.v;
    }

    public IntersectInfo(LLVector4 intersectPoint) {
        Intrinsics.checkNotNullParameter(intersectPoint, "intersectPoint");
        this.intersectPoint = intersectPoint;
        this.faceID = 0;
        this.u = 0.0f;
        this.v = 0.0f;
        this.s = 0.0f;
        this.t = 0.0f;
        this.faceKnown = false;
        this.nx = 0.0f;
        this.ny = 0.0f;
        this.nz = 0.0f;
        this.bx = 0.0f;
        this.by = 0.0f;
        this.bz = 0.0f;
    }

    public IntersectInfo(LLVector4 intersectPoint, int faceID, float u, float v) {
        this(intersectPoint, faceID, u, v, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
    }

    /* BUILD 9.32: hit with prim-local normal/binormal. */
    public IntersectInfo(LLVector4 intersectPoint, int faceID, float u, float v,
            float nx, float ny, float nz, float bx, float by, float bz) {
        Intrinsics.checkNotNullParameter(intersectPoint, "intersectPoint");
        this.intersectPoint = intersectPoint;
        this.faceID = faceID;
        this.u = u;
        this.v = v;
        this.s = u;
        this.t = v;
        this.faceKnown = true;
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
        this.bx = bx;
        this.by = by;
        this.bz = bz;
    }
}
