package com.lumiyaviewer.lumiya.render.glres.buffers;

import android.opengl.GLES11;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import com.lumiyaviewer.lumiya.render.glres.GLResource;
import com.lumiyaviewer.lumiya.render.glres.GLResourceManager;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLBuffer.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\b\u0016\u0018\u0000 \n2\u00020\u0001:\u0002\n\u000bB\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u0003H\u0014R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLBuffer;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "rawBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;)V", "Allocate", "", "manager", "Companion", "GLResourceBufferReference", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GLBuffer extends GLResource {
    private static final ThreadLocal<int[]> idBuffer = new ThreadLocal<int[]>() { // from class: com.lumiyaviewer.lumiya.render.glres.buffers.GLBuffer$Companion$idBuffer$1
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // java.lang.ThreadLocal
        public int[] initialValue() {
            return new int[1];
        }
    };
    private final DirectByteBuffer rawBuffer;
    /* BUILD 9.195: one CAS guard shared by the
     * explicit release and the phantom-reference
     * free, so a GL name is deleted at most once
     * even if the name is later reused. */
    final java.util.concurrent.atomic.AtomicBoolean
            released9195 =
            new java.util.concurrent.atomic
                    .AtomicBoolean();

    /* Explicit release (render thread). */
    public final void release9195() {
        if (!this.released9195.compareAndSet(
                false, true)) {
            return;
        }
        int[] ints = idBuffer.get();
        ints[0] = this.handle;
        GLES11.glDeleteBuffers(1, ints, 0);
        if (this.rawBuffer != null) {
            TextureMemoryTracker
                    .releaseBufferMemory(
                            this.rawBuffer
                                    .getCapacity());
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLBuffer(GLResourceManager glResourceManager, DirectByteBuffer rawBuffer) {
        super(glResourceManager);
        Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
        this.rawBuffer = rawBuffer;
        if (this.rawBuffer != null) {
            TextureMemoryTracker.allocBufferMemory(this.rawBuffer.getCapacity());
        }
        new GLResourceBufferReference(this, this.handle, glResourceManager, this.rawBuffer, this.released9195);
    }

    /* JADX INFO: compiled from: GLBuffer.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t¢\u0006\u0002\u0010\nJ\b\u0010\u000b\u001a\u00020\fH\u0016R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLBuffer$GLResourceBufferReference;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLResourceReference;", "glResource", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "handle", "", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "rawBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResource;ILcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;)V", "GLFree", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class GLResourceBufferReference extends GLResourceManager.GLResourceReference {
        private final DirectByteBuffer rawBuffer;
        private final java.util.concurrent.atomic
                .AtomicBoolean released9195;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GLResourceBufferReference(GLResource glResource, int handle, GLResourceManager glResourceManager, DirectByteBuffer rawBuffer, java.util.concurrent.atomic.AtomicBoolean released9195) {
            super(glResource, handle, glResourceManager);
            Intrinsics.checkNotNullParameter(glResource, "glResource");
            Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
            this.rawBuffer = rawBuffer;
            this.released9195 = released9195;
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceManager.GLGenericResourceReference
        public void GLFree() {
            if (this.released9195 != null
                    && !this.released9195
                            .compareAndSet(
                                    false, true)) {
                return;
            }
            int[] iArr = GLBuffer.idBuffer.get();
            Intrinsics.checkNotNull(iArr);
            int[] ints = iArr;
            ints[0] = this.handle;
            Debug.Printf("GLBuffer: deleted buffer %d", Integer.valueOf(ints[0]));
            GLES11.glDeleteBuffers(1, ints, 0);
            if (this.rawBuffer != null) {
                TextureMemoryTracker.releaseBufferMemory(this.rawBuffer.getCapacity());
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLResource
    protected int Allocate(GLResourceManager manager) {
        Intrinsics.checkNotNullParameter(manager, "manager");
        int[] iArr = idBuffer.get();
        Intrinsics.checkNotNull(iArr);
        int[] ints = iArr;
        GLES11.glGenBuffers(1, ints, 0);
        Debug.Printf("GLBuffer: allocated buffer %d", Integer.valueOf(ints[0]));
        return ints[0];
    }
}
