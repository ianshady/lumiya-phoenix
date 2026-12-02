package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES10;
import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.QuadProgram;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Quad.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u001e\u0010\n\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\fJ\u000e\u0010\u000e\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\u000f\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/Quad;", "", "()V", "indexBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "vertexBuffer", "DrawQuad", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "DrawSingleQuadShader", "vPosition", "", "vTexCoord", "EndDrawQuads", "PrepareDrawQuads", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Quad {
    private final GLLoadableBuffer indexBuffer;
    private final GLLoadableBuffer vertexBuffer;
    private static final float[] squareCoords = {-0.5f, 0.5f, 0.0f, 0.0f, 0.0f, -0.5f, -0.5f, 0.0f, 0.0f, 1.0f, 0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 0.5f, 0.5f, 0.0f, 1.0f, 0.0f};
    private static final short[] drawOrder = {0, 1, 2, 0, 2, 3};

    public Quad() {
        DirectByteBuffer vertexBytes = new DirectByteBuffer(squareCoords.length * 4);
        FloatBuffer floatBuffer = vertexBytes.asFloatBuffer();
        floatBuffer.put(squareCoords);
        floatBuffer.position(0);
        DirectByteBuffer indexBytes = new DirectByteBuffer(drawOrder.length * 2);
        ShortBuffer shortBuffer = indexBytes.asShortBuffer();
        shortBuffer.put(drawOrder);
        shortBuffer.position(0);
        this.vertexBuffer = new GLLoadableBuffer(vertexBytes);
        this.indexBuffer = new GLLoadableBuffer(indexBytes);
    }

    public final void DrawQuad(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (renderContext.getHasGL20()) {
            this.indexBuffer.DrawElements20(4, drawOrder.length, 5123, 0);
        } else {
            this.indexBuffer.DrawElements(renderContext, 4, drawOrder.length, 5123, 0);
        }
    }

    public final void DrawSingleQuadShader(RenderContext renderContext, int vPosition, int vTexCoord) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (renderContext.getHasGL20()) {
            this.vertexBuffer.Bind20(renderContext, vPosition, 3, 5126, 20, 0);
            this.vertexBuffer.Bind20(renderContext, vTexCoord, 2, 5126, 20, 12);
            this.indexBuffer.DrawElements20(4, drawOrder.length, 5123, 0);
        }
    }

    public final void EndDrawQuads(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
    }

    public final void PrepareDrawQuads(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (renderContext.getHasGL20()) {
            QuadProgram quadProgram = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram);
            GLES20.glUseProgram(quadProgram.getHandle());
            GLLoadableBuffer gLLoadableBuffer = this.vertexBuffer;
            QuadProgram quadProgram2 = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram2);
            gLLoadableBuffer.Bind20(renderContext, quadProgram2.vPosition, 3, 5126, 20, 0);
            GLLoadableBuffer gLLoadableBuffer2 = this.vertexBuffer;
            QuadProgram quadProgram3 = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram3);
            gLLoadableBuffer2.Bind20(renderContext, quadProgram3.vTexCoord, 2, 5126, 20, 12);
            QuadProgram quadProgram4 = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram4);
            GLES20.glUniform1i(quadProgram4.sTexture, 0);
            this.indexBuffer.BindElements20(renderContext);
            return;
        }
        GLES10.glEnable(LegacyGlesBackend.GL_TEXTURE_2D);
        GLES10.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        this.vertexBuffer.Bind(renderContext, 32884, 3, 5126, 20, 0);
        this.vertexBuffer.Bind(renderContext, LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY, 2, 5126, 20, 12);
        GLES10.glEnableClientState(LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY);
        GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728.0f);
        GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728.0f);
        GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497.0f);
        GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497.0f);
        this.indexBuffer.BindElements(renderContext);
    }
}
