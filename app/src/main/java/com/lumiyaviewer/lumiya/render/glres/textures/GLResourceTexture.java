package com.lumiyaviewer.lumiya.render.glres.textures;

import android.opengl.GLES11;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import com.lumiyaviewer.lumiya.render.glres.GLResource;
import com.lumiyaviewer.lumiya.render.glres.GLResourceManager;
import com.lumiyaviewer.lumiya.render.glres.GLSizedResource;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLResourceTexture.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\b\u0016\u0018\u0000 \t2\u00020\u0001:\u0002\t\nB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0010\u0010\u0007\u001a\u00020\u00052\u0006\u0010\b\u001a\u00020\u0003H\u0014¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLResourceTexture;", "Lcom/lumiyaviewer/lumiya/render/glres/GLSizedResource;", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "loadedSize", "", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;I)V", "Allocate", "manager", "Companion", "GLResourceTexturesReference", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GLResourceTexture extends GLSizedResource {
    private static final ThreadLocal<int[]> idBuffer = new ThreadLocal<int[]>() { // from class: com.lumiyaviewer.lumiya.render.glres.textures.GLResourceTexture$Companion$idBuffer$1
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // java.lang.ThreadLocal
        public int[] initialValue() {
            return new int[1];
        }
    };

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLResourceTexture(GLResourceManager glResourceManager, int loadedSize) {
        super(glResourceManager, loadedSize);
        Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
        new GLResourceTexturesReference(this, this.handle, glResourceManager, loadedSize);
    }

    /* JADX INFO: compiled from: GLResourceTexture.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0005¢\u0006\u0002\u0010\tJ\b\u0010\n\u001a\u00020\u000bH\u0016R\u000e\u0010\b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLResourceTexture$GLResourceTexturesReference;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLResourceReference;", "glResource", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "handle", "", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "loadedSize", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResource;ILcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;I)V", "GLFree", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class GLResourceTexturesReference extends GLResourceManager.GLResourceReference {
        private final int loadedSize;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GLResourceTexturesReference(GLResource glResource, int handle, GLResourceManager glResourceManager, int loadedSize) {
            super(glResource, handle, glResourceManager);
            Intrinsics.checkNotNullParameter(glResource, "glResource");
            Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
            this.loadedSize = loadedSize;
            TextureMemoryTracker.allocTextureMemory(this.loadedSize);
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceManager.GLGenericResourceReference
        public void GLFree() {
            TextureMemoryTracker.releaseTextureMemory(this.loadedSize);
            int[] iArr = GLResourceTexture.idBuffer.get();
            Intrinsics.checkNotNull(iArr);
            int[] ints = iArr;
            ints[0] = this.handle;
            GLES11.glDeleteTextures(1, ints, 0);
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLResource
    protected int Allocate(GLResourceManager manager) {
        Intrinsics.checkNotNullParameter(manager, "manager");
        int[] iArr = idBuffer.get();
        Intrinsics.checkNotNull(iArr);
        int[] ints = iArr;
        GLES11.glGenTextures(1, ints, 0);
        return ints[0];
    }
}
