package com.lumiyaviewer.lumiya.render.glres;

import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import java.lang.ref.PhantomReference;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLResourceManager.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001:\u0002\u0011\u0012B\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\f\u001a\u00020\rJ\u0006\u0010\u000e\u001a\u00020\rJ\u000e\u0010\u000f\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0006R\u000e\u0010\u0003\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "", "()V", "glCleanableLock", "glCleanables", "", "Lcom/lumiyaviewer/lumiya/render/glres/GLCleanable;", "refQueue", "Ljava/lang/ref/ReferenceQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;", "refSet", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLGenericResourceReference;", "Cleanup", "", "Flush", "addCleanable", "glCleanable", "GLGenericResourceReference", "GLResourceReference", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLResourceManager {
    private final Object glCleanableLock;
    private final Set<GLCleanable> glCleanables;
    private final ReferenceQueue<GLGenericResource> refQueue = new ReferenceQueue<>();
    private final Set<GLGenericResourceReference> refSet;

    public GLResourceManager() {
        Set<GLGenericResourceReference> setSynchronizedSet = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap()));
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        this.refSet = setSynchronizedSet;
        this.glCleanableLock = new Object();
        Set<GLCleanable> setNewSetFromMap = Collections.newSetFromMap(new WeakHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.glCleanables = setNewSetFromMap;
    }

    /* JADX INFO: compiled from: GLResourceManager.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b&\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0002\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\bH&¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLGenericResourceReference;", "Ljava/lang/ref/PhantomReference;", "Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;", "glGenericResource", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;)V", "GLFree", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class GLGenericResourceReference extends PhantomReference<GLGenericResource> {
        public abstract void GLFree();

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GLGenericResourceReference(GLGenericResource glGenericResource, GLResourceManager glResourceManager) {
            super(glGenericResource, glResourceManager.refQueue);
            Intrinsics.checkNotNullParameter(glGenericResource, "glGenericResource");
            Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
            glResourceManager.refSet.add(this);
        }
    }

    /* JADX INFO: compiled from: GLResourceManager.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0010\u0010\u0004\u001a\u00020\u00058\u0004X\u0085\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLResourceReference;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLGenericResourceReference;", "glResource", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "handle", "", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResource;ILcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class GLResourceReference extends GLGenericResourceReference {
        protected final int handle;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GLResourceReference(GLResource glResource, int handle, GLResourceManager glResourceManager) {
            super(glResource, glResourceManager);
            Intrinsics.checkNotNullParameter(glResource, "glResource");
            Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
            this.handle = handle;
            glResourceManager.refSet.add(this);
        }
    }

    public final void Cleanup() {
        synchronized (this.glCleanableLock) {
            this.glCleanables.size();
        }
        while (true) {
            Reference<? extends GLGenericResource> referencePoll = this.refQueue.poll();
            if (referencePoll == null) {
                return;
            }
            if (referencePoll instanceof GLGenericResourceReference) {
                ((GLGenericResourceReference) referencePoll).GLFree();
                this.refSet.remove(referencePoll);
            }
        }
    }

    public final void Flush() {
        synchronized (this.glCleanableLock) {
            for (GLCleanable glCleanable : this.glCleanables) {
                glCleanable.GLCleanup();
            }
            this.glCleanables.clear();
            Unit unit = Unit.INSTANCE;
        }
        while (this.refQueue.poll() != null) {
        }
        this.refSet.clear();
        TextureMemoryTracker.releaseAllGLMemory();
    }

    public final void addCleanable(GLCleanable glCleanable) {
        Intrinsics.checkNotNullParameter(glCleanable, "glCleanable");
        synchronized (this.glCleanableLock) {
            this.glCleanables.add(glCleanable);
        }
    }
}
