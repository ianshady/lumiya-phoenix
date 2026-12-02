package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES20;
import android.opengl.GLES30;
import androidx.core.view.InputDeviceCompat;
import com.lumiyaviewer.lumiya.render.glres.GLQuery;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLVertexArrayObject;
import com.lumiyaviewer.lumiya.render.shaders.BoundingBoxProgram;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BoundingBox.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \r2\u00020\u0001:\u0001\rB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0016\u0010\t\u001a\u00020\n2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\fR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/BoundingBox;", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;)V", "vertexArrayObject", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLVertexArrayObject;", "vertexBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "OcclusionQuery", "", "glQuery", "Lcom/lumiyaviewer/lumiya/render/glres/GLQuery;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BoundingBox {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float[] cubeVertices = {-0.5f, -0.5f, -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f, -0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, 0.5f, 0.5f};
    private final GLVertexArrayObject vertexArrayObject;
    private final GLLoadableBuffer vertexBuffer;

    @JvmStatic
    public static final void EndOcclusionQueries(RenderContext renderContext) {
        INSTANCE.EndOcclusionQueries(renderContext);
    }

    @JvmStatic
    public static final void PrepareOcclusionQueries(RenderContext renderContext) {
        INSTANCE.PrepareOcclusionQueries(renderContext);
    }

    public BoundingBox(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DirectByteBuffer directByteBuffer = new DirectByteBuffer(cubeVertices.length * 4);
        directByteBuffer.loadFromFloatArray(0, cubeVertices, 0, cubeVertices.length);
        this.vertexBuffer = new GLLoadableBuffer(directByteBuffer);
        this.vertexArrayObject = new GLVertexArrayObject(renderContext.getGlResourceManager(), 1);
        BoundingBoxProgram boundingBoxProgram = renderContext.getBoundingBoxProgram();
        Intrinsics.checkNotNull(boundingBoxProgram);
        GLES20.glUseProgram(boundingBoxProgram.getHandle());
        this.vertexArrayObject.Bind(0);
        GLLoadableBuffer gLLoadableBuffer = this.vertexBuffer;
        BoundingBoxProgram boundingBoxProgram2 = renderContext.getBoundingBoxProgram();
        Intrinsics.checkNotNull(boundingBoxProgram2);
        gLLoadableBuffer.Bind20(renderContext, boundingBoxProgram2.vPosition, 3, 5126, 12, 0);
        GLES20.glBindBuffer(34963, 0);
        this.vertexArrayObject.Unbind();
        GLES20.glUseProgram(0);
    }

    public final void OcclusionQuery(RenderContext renderContext, GLQuery glQuery) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(glQuery, "glQuery");
        BoundingBoxProgram boundingBoxProgram = renderContext.getBoundingBoxProgram();
        Intrinsics.checkNotNull(boundingBoxProgram);
        renderContext.glObjWorldApplyMatrix(boundingBoxProgram.uObjWorldMatrix);
        BoundingBoxProgram boundingBoxProgram2 = renderContext.getBoundingBoxProgram();
        Intrinsics.checkNotNull(boundingBoxProgram2);
        renderContext.glObjScaleApplyVector(boundingBoxProgram2.uObjCoordScale);
        this.vertexArrayObject.Bind(0);
        glQuery.BeginOcclusionQuery(renderContext);
        GLES20.glDrawArrays(4, 0, cubeVertices.length / 3);
        glQuery.EndOcclusionQuery();
        this.vertexArrayObject.Unbind();
    }

    /* JADX INFO: compiled from: BoundingBox.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007J\u0010\u0010\t\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/BoundingBox$Companion;", "", "()V", "cubeVertices", "", "EndOcclusionQueries", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "PrepareOcclusionQueries", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void EndOcclusionQueries(RenderContext renderContext) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            GLES20.glUseProgram(0);
            renderContext.setCurPrimProgram(null);
            GLES30.glColorMask(true, true, true, true);
            GLES30.glDepthMask(true);
            GLES30.glDepthFunc(InputDeviceCompat.SOURCE_DPAD);
            GLES30.glEnable(2929);
        }

        @JvmStatic
        public final void PrepareOcclusionQueries(RenderContext renderContext) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            GLES30.glColorMask(false, false, false, false);
            GLES30.glDepthMask(false);
            GLES30.glDisable(2929);
            GLES30.glDepthFunc(515);
            BoundingBoxProgram boundingBoxProgram = renderContext.getBoundingBoxProgram();
            Intrinsics.checkNotNull(boundingBoxProgram);
            GLES20.glUseProgram(boundingBoxProgram.getHandle());
            BoundingBoxProgram boundingBoxProgram2 = renderContext.getBoundingBoxProgram();
            Intrinsics.checkNotNull(boundingBoxProgram2);
            renderContext.glModelApplyMatrix(boundingBoxProgram2.uMVPMatrix);
        }
    }
}
