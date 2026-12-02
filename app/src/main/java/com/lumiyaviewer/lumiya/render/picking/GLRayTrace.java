package com.lumiyaviewer.lumiya.render.picking;

import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.render.MatrixStack;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector4;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLRayTrace.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0004\u0018\u0000 \u00032\u00020\u0001:\u0002\u0003\u0004B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/GLRayTrace;", "", "()V", "Companion", "RayIntersectInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLRayTrace {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float EPSILON = 1.0E-7f;

    @JvmStatic
    public static final float getIntersectionDepth(RenderContext renderContext, LLVector4 lLVector4, float[] fArr) {
        return INSTANCE.getIntersectionDepth(renderContext, lLVector4, fArr);
    }

    @JvmStatic
    public static final RayIntersectInfo intersect_RayTriangle(LLVector3 lLVector3, LLVector3 lLVector4, LLVector3[] lLVector3Arr, int i) {
        return INSTANCE.intersect_RayTriangle(lLVector3, lLVector4, lLVector3Arr, i);
    }

    /* JADX INFO: compiled from: GLRayTrace.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u001f\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007J\b\u0010\b\u001a\u00020\tH\u0016R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/GLRayTrace$RayIntersectInfo;", "", "intersectPoint", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "s", "", "t", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;FF)V", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class RayIntersectInfo {
        public final LLVector4 intersectPoint;
        public final float s;
        public final float t;

        public RayIntersectInfo(LLVector4 intersectPoint, float s, float t) {
            Intrinsics.checkNotNullParameter(intersectPoint, "intersectPoint");
            this.intersectPoint = intersectPoint;
            this.s = s;
            this.t = t;
        }

        public String toString() {
            return "RayIntersectInfo{intersectPoint=" + this.intersectPoint + ", s=" + this.s + ", t=" + this.t + '}';
        }
    }

    /* JADX INFO: compiled from: GLRayTrace.kt */
    @Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0007J5\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u000f0\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0007¢\u0006\u0002\u0010\u0015R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/GLRayTrace$Companion;", "", "()V", "EPSILON", "", "getIntersectionDepth", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "point", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector4;", "transform", "", "intersect_RayTriangle", "Lcom/lumiyaviewer/lumiya/render/picking/GLRayTrace$RayIntersectInfo;", "rayOrigin", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "rayPoint", "vertices", "", TypedValues.CycleType.S_WAVE_OFFSET, "", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;I)Lcom/lumiyaviewer/lumiya/render/picking/GLRayTrace$RayIntersectInfo;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float getIntersectionDepth(RenderContext renderContext, LLVector4 point, float[] transform) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            Intrinsics.checkNotNullParameter(point, "point");
            Intrinsics.checkNotNullParameter(transform, "transform");
            float[] transformed = new float[8];
            Matrix.multiplyMV(transformed, 0, transform, 0, new float[]{point.getX(), point.getY(), point.getZ(), 1.0f}, 0);
            MatrixStack matrix = renderContext.getHasGL20() ? renderContext.modelViewMatrix : renderContext.projectionMatrix;
            Matrix.multiplyMV(transformed, 4, matrix.getMMatrix(), matrix.getMTop(), transformed, 0);
            return transformed[6];
        }

        @JvmStatic
        public final RayIntersectInfo intersect_RayTriangle(LLVector3 rayOrigin, LLVector3 rayPoint, LLVector3[] vertices, int offset) {
            Intrinsics.checkNotNullParameter(rayOrigin, "rayOrigin");
            Intrinsics.checkNotNullParameter(rayPoint, "rayPoint");
            Intrinsics.checkNotNullParameter(vertices, "vertices");
            LLVector3 edgeS = LLVector3.INSTANCE.sub(vertices[offset + 1], vertices[offset]);
            LLVector3 edgeT = LLVector3.INSTANCE.sub(vertices[offset + 2], vertices[offset]);
            LLVector3 normal = LLVector3.INSTANCE.cross(edgeS, edgeT);
            if (normal.isZero()) {
                return null;
            }
            LLVector3 ray = LLVector3.INSTANCE.sub(rayPoint, rayOrigin);
            float numerator = -normal.dot(LLVector3.INSTANCE.sub(rayOrigin, vertices[offset]));
            float denominator = normal.dot(ray);
            if (Math.abs(denominator) < 1.0E-7f) {
                return null;
            }
            float depth = numerator / denominator;
            if (depth < 0.0f) {
                return null;
            }
            LLVector3 intersection = new LLVector3(ray);
            intersection.mul(depth);
            intersection.add(rayOrigin);
            float ss = edgeS.dot(edgeS);
            float st = edgeS.dot(edgeT);
            float tt = edgeT.dot(edgeT);
            LLVector3 relative = LLVector3.INSTANCE.sub(intersection, vertices[offset]);
            float rs = relative.dot(edgeS);
            float rt = relative.dot(edgeT);
            float determinant = (st * st) - (ss * tt);
            if (Math.abs(determinant) < 1.0E-7f) {
                return null;
            }
            float s = ((st * rt) - (tt * rs)) / determinant;
            if (s >= 0.0f && s <= 1.0f) {
                float t = ((rs * st) - (rt * ss)) / determinant;
                if (t >= 0.0f && s + t <= 1.0f) {
                    return new RayIntersectInfo(new LLVector4(intersection.getX(), intersection.getY(), intersection.getZ(), depth), s, t);
                }
                return null;
            }
            return null;
        }
    }
}
