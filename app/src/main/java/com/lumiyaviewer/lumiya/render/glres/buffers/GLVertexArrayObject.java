package com.lumiyaviewer.lumiya.render.glres.buffers;

import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.render.glres.GLGenericResource;
import com.lumiyaviewer.lumiya.render.glres.GLResourceManager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLVertexArrayObject.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001:\u0001\u000fB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0005J\u0006\u0010\u000e\u001a\u00020\fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLVertexArrayObject;", "Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "size", "", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;I)V", "getSize", "()I", "vaoIndices", "", "Bind", "", "i", "Unbind", "GLVertexArrayObjectReference", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLVertexArrayObject implements GLGenericResource {
    private final int size;
    private final int[] vaoIndices;
    /* BUILD 9.195: shared CAS guard, explicit
     * release vs phantom free (delete at most
     * once). */
    final java.util.concurrent.atomic.AtomicBoolean
            released9195 =
            new java.util.concurrent.atomic
                    .AtomicBoolean();

    public final void release9195() {
        if (this.released9195.compareAndSet(
                false, true)) {
            GLES30.glDeleteVertexArrays(
                    this.vaoIndices.length,
                    this.vaoIndices, 0);
        }
    }

    public GLVertexArrayObject(GLResourceManager glResourceManager, int size) {
        Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
        this.size = size;
        this.vaoIndices = new int[this.size];
        GLES30.glGenVertexArrays(this.size, this.vaoIndices, 0);
        new GLVertexArrayObjectReference(this, glResourceManager, this.vaoIndices, this.released9195);
    }

    public final int getSize() {
        return this.size;
    }

    /* JADX INFO: compiled from: GLVertexArrayObject.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\nH\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLVertexArrayObject$GLVertexArrayObjectReference;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLGenericResourceReference;", "glGenericResource", "Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "vaoIndices", "", "(Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;[I)V", "GLFree", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class GLVertexArrayObjectReference extends GLResourceManager.GLGenericResourceReference {
        private final int[] vaoIndices;
        private final java.util.concurrent.atomic
                .AtomicBoolean released9195;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GLVertexArrayObjectReference(GLGenericResource glGenericResource, GLResourceManager glResourceManager, int[] vaoIndices, java.util.concurrent.atomic.AtomicBoolean released9195) {
            super(glGenericResource, glResourceManager);
            Intrinsics.checkNotNullParameter(glGenericResource, "glGenericResource");
            Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
            Intrinsics.checkNotNullParameter(vaoIndices, "vaoIndices");
            this.vaoIndices = vaoIndices;
            this.released9195 = released9195;
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceManager.GLGenericResourceReference
        public void GLFree() {
            if (this.released9195 == null
                    || this.released9195
                            .compareAndSet(
                                    false, true)) {
                GLES30.glDeleteVertexArrays(
                        this.vaoIndices.length,
                        this.vaoIndices, 0);
            }
        }
    }

    public final void Bind(int i) {
        GLES30.glBindVertexArray(this.vaoIndices[i]);
    }

    public final void Unbind() {
        GLES30.glBindVertexArray(0);
    }
}
