package com.lumiyaviewer.lumiya.render.glres.buffers;

import android.opengl.GLES10;
import android.opengl.GLES11;
import android.opengl.GLES20;
import android.opengl.GLES30;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.GLCleanable;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.ByteBuffer;
import javax.annotation.Nonnull;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLLoadableBuffer.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0007\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u000f\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J6\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u000eJ6\u0010\u0013\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u000eJ6\u0010\u0015\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u000eJ\u000e\u0010\u0016\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u000e\u0010\u0017\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u0016\u0010\u0018\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0019\u001a\u00020\u000eJ\u001e\u0010\u001a\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0019\u001a\u00020\u000e2\u0006\u0010\u001b\u001a\u00020\u001cJ.\u0010\u001d\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\u000e2\u0006\u0010\u001f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u000eJ&\u0010 \u001a\u00020\n2\u0006\u0010\u001e\u001a\u00020\u000e2\u0006\u0010\u001f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u000eJ\b\u0010!\u001a\u00020\nH\u0016J\u000e\u0010\"\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u000e\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\u000eJ\u000e\u0010&\u001a\u00020\u000e2\u0006\u0010%\u001a\u00020\u000eR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\b¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "Lcom/lumiyaviewer/lumiya/render/glres/GLCleanable;", "rawBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "(Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;)V", "glBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLBuffer;", "getRawBuffer", "()Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "Bind", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "clientState", "", "size", "type", "stride", TypedValues.CycleType.S_WAVE_OFFSET, "Bind20", "attribIndex", "Bind30Integer", "BindElements", "BindElements20", "BindUniform", "bindingPoint", "BindUniformDynamic", "needsUpdate", "", "DrawElements", "mode", "count", "DrawElements20", "GLCleanup", "Reload", "getFloat", "", "index", "getShort", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLLoadableBuffer implements GLCleanable {
    private GLBuffer glBuffer;
    private final DirectByteBuffer rawBuffer;

    public GLLoadableBuffer(@Nonnull DirectByteBuffer rawBuffer) {
        Intrinsics.checkNotNullParameter(rawBuffer, "rawBuffer");
        this.rawBuffer = rawBuffer;
        this.rawBuffer.position(0);
    }

    public final DirectByteBuffer getRawBuffer() {
        return this.rawBuffer;
    }

    public final void Bind(RenderContext renderContext, int clientState, int size, int type, int stride, int offset) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!renderContext.getUseVBO()) {
            renderContext.keepBuffer(this.rawBuffer);
            GLES10.glEnableClientState(clientState);
            switch (clientState) {
                case 32884:
                    GLES10.glVertexPointer(size, type, stride, this.rawBuffer.positionFloat(offset));
                    break;
                case 32885:
                    GLES10.glNormalPointer(type, stride, this.rawBuffer.positionFloat(offset));
                    break;
                case LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY /* 32888 */:
                    GLES10.glTexCoordPointer(size, type, stride, this.rawBuffer.positionFloat(offset));
                    break;
            }
        }
        if (this.glBuffer == null) {
            renderContext.keepBuffer(this.rawBuffer);
            this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
            GLBuffer gLBuffer = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer);
            renderContext.glBindArrayBuffer(gLBuffer.handle);
            int capacity = this.rawBuffer.getCapacity();
            ByteBuffer byteBufferAsByteBuffer = this.rawBuffer.asByteBuffer();
            Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
            renderContext.glBufferArrayData(capacity, byteBufferAsByteBuffer, false);
            renderContext.getGlResourceManager().addCleanable(this);
        } else {
            GLBuffer gLBuffer2 = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer2);
            renderContext.glBindArrayBuffer(gLBuffer2.handle);
        }
        GLES10.glEnableClientState(clientState);
        switch (clientState) {
            case 32884:
                GLES11.glVertexPointer(size, type, stride, offset);
                break;
            case 32885:
                GLES11.glNormalPointer(type, stride, offset);
                break;
            case LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY /* 32888 */:
                GLES11.glTexCoordPointer(size, type, stride, offset);
                break;
        }
    }

    public final void Bind20(RenderContext renderContext, int attribIndex, int size, int type, int stride, int offset) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.glBuffer == null) {
            renderContext.keepBuffer(this.rawBuffer);
            this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
            GLBuffer gLBuffer = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer);
            GLES20.glBindBuffer(34962, gLBuffer.handle);
            GLES20.glBufferData(34962, this.rawBuffer.getCapacity(), this.rawBuffer.asByteBuffer(), 35044);
            renderContext.getGlResourceManager().addCleanable(this);
        } else {
            GLBuffer gLBuffer2 = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer2);
            GLES20.glBindBuffer(34962, gLBuffer2.handle);
        }
        GLES20.glEnableVertexAttribArray(attribIndex);
        GLES20.glVertexAttribPointer(attribIndex, size, type, false, stride, offset);
    }

    public final void Bind30Integer(RenderContext renderContext, int attribIndex, int size, int type, int stride, int offset) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.glBuffer == null) {
            renderContext.keepBuffer(this.rawBuffer);
            this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
            GLBuffer gLBuffer = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer);
            GLES20.glBindBuffer(34962, gLBuffer.handle);
            GLES20.glBufferData(34962, this.rawBuffer.getCapacity(), this.rawBuffer.asByteBuffer(), 35044);
            renderContext.getGlResourceManager().addCleanable(this);
        } else {
            GLBuffer gLBuffer2 = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer2);
            GLES20.glBindBuffer(34962, gLBuffer2.handle);
        }
        GLES30.glEnableVertexAttribArray(attribIndex);
        GLES30.glVertexAttribIPointer(attribIndex, size, type, stride, offset);
    }

    public final void BindElements(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (renderContext.getUseVBO()) {
            if (this.glBuffer != null) {
                GLBuffer gLBuffer = this.glBuffer;
                Intrinsics.checkNotNull(gLBuffer);
                renderContext.glBindElementArrayBuffer(gLBuffer.handle);
                return;
            }
            renderContext.keepBuffer(this.rawBuffer);
            this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
            GLBuffer gLBuffer2 = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer2);
            renderContext.glBindElementArrayBuffer(gLBuffer2.handle);
            int capacity = this.rawBuffer.getCapacity();
            ByteBuffer byteBufferAsByteBuffer = this.rawBuffer.asByteBuffer();
            Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
            renderContext.glBufferElementArrayData(capacity, byteBufferAsByteBuffer, false);
            renderContext.getGlResourceManager().addCleanable(this);
        }
    }

    public final void BindElements20(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.glBuffer != null) {
            GLBuffer gLBuffer = this.glBuffer;
            Intrinsics.checkNotNull(gLBuffer);
            GLES20.glBindBuffer(34963, gLBuffer.handle);
            return;
        }
        renderContext.keepBuffer(this.rawBuffer);
        this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
        GLBuffer gLBuffer2 = this.glBuffer;
        Intrinsics.checkNotNull(gLBuffer2);
        GLES20.glBindBuffer(34963, gLBuffer2.handle);
        GLES20.glBufferData(34963, this.rawBuffer.getCapacity(), this.rawBuffer.asByteBuffer(), 35044);
        renderContext.getGlResourceManager().addCleanable(this);
    }

    public final void BindUniform(RenderContext renderContext, int bindingPoint) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        boolean isNew = false;
        if (this.glBuffer == null) {
            this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
            renderContext.getGlResourceManager().addCleanable(this);
            isNew = true;
        }
        GLBuffer gLBuffer = this.glBuffer;
        Intrinsics.checkNotNull(gLBuffer);
        GLES30.glBindBufferBase(35345, bindingPoint, gLBuffer.handle);
        if (isNew) {
            GLES20.glBufferData(35345, this.rawBuffer.getCapacity(), this.rawBuffer.asByteBuffer(), 35044);
        }
    }

    public final void BindUniformDynamic(RenderContext renderContext, int bindingPoint, boolean needsUpdate) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        boolean isNew = false;
        if (this.glBuffer == null) {
            this.glBuffer = new GLBuffer(renderContext.getGlResourceManager(), this.rawBuffer);
            renderContext.getGlResourceManager().addCleanable(this);
            isNew = true;
        }
        GLBuffer gLBuffer = this.glBuffer;
        Intrinsics.checkNotNull(gLBuffer);
        GLES30.glBindBufferBase(35345, bindingPoint, gLBuffer.handle);
        if (isNew) {
            GLES20.glBufferData(35345, this.rawBuffer.getCapacity(), this.rawBuffer.asByteBuffer(), 35048);
        } else if (needsUpdate) {
            GLES20.glBufferSubData(35345, 0, this.rawBuffer.getCapacity(), this.rawBuffer.asByteBuffer());
        }
    }

    public final void DrawElements(RenderContext renderContext, int mode, int count, int type, int offset) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (renderContext.getUseVBO()) {
            GLES11.glDrawElements(mode, count, type, offset);
        } else {
            GLES10.glDrawElements(mode, count, 5123, this.rawBuffer.position(offset));
        }
    }

    public final void DrawElements20(int mode, int count, int type, int offset) {
        GLES20.glDrawElements(mode, count, type, offset);
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLCleanable
    public void GLCleanup() {
        this.glBuffer = null;
    }

    public final void Reload(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!renderContext.getUseVBO() || this.glBuffer == null) {
            return;
        }
        renderContext.keepBuffer(this.rawBuffer);
        GLBuffer gLBuffer = this.glBuffer;
        Intrinsics.checkNotNull(gLBuffer);
        renderContext.glBindArrayBuffer(gLBuffer.handle);
        int capacity = this.rawBuffer.getCapacity();
        ByteBuffer byteBufferAsByteBuffer = this.rawBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
        renderContext.glBufferArrayData(capacity, byteBufferAsByteBuffer, false);
    }

    public final float getFloat(int index) {
        return this.rawBuffer.getFloat(index);
    }

    public final int getShort(int index) {
        return this.rawBuffer.getShort(index);
    }
}
