package com.lumiyaviewer.lumiya.render.glres;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLSyncLoadQueue.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \r2\u00020\u00012\u00020\u0002:\u0001\rB\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\fH\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLSyncLoadQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadHandler;", "()V", "framesWait", "", "GLResourceLoaded", "", "glLoadable", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadable;", "RunLoadQueue", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLSyncLoadQueue extends GLLoadQueue implements GLLoadQueue.GLLoadHandler {
    private static final int MAX_LOADS_PER_FRAME = 16;
    private static final int MAX_SIZE_PER_FRAME = 4194304;
    private static final int WAIT_FRAMES_AFTER_LOAD = 3;
    private int framesWait;

    @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue.GLLoadHandler
    public void GLResourceLoaded(GLLoadQueue.GLLoadable glLoadable) {
        Intrinsics.checkNotNullParameter(glLoadable, "glLoadable");
        glLoadable.GLCompleteLoad();
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue
    public void RunLoadQueue(RenderContext renderContext) {
        GLLoadQueue.GLLoadable removed;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (this.framesWait != 0) {
            this.framesWait--;
            return;
        }
        int loadedSize = 0;
        int loadedCount = 0;
        while (TextureMemoryTracker.canAllocateMemory(0) && (removed = pickStreamingFirst(this.loadQueue.poll())) != null) {
            if (!TextureMemoryTracker.canAllocateMemory(removed.GLGetLoadSize())) {
                TextureMemoryTracker.stall();
                this.loadQueue.add(removed);
                break;
            }
            /* BUILD 9.151 upload budget, sync path:
             * render thread never sleeps -- a paced
             * upload requeues for a later frame.
             * First load of the frame always runs
             * (loadedCount==0 bypass) so the queue
             * can never stall outright. */
            if (loadedCount > 0) {
                int prio9151;
                try {
                    prio9151 = removed.loadPriority();
                } catch (Throwable t9151) {
                    prio9151 = 5;
                }
                if (!com.lumiyaviewer.lumiya.render
                        .Perf9151.tryAcquireUpload9151(
                                prio9151,
                                removed.GLGetLoadSize(),
                                System.nanoTime(),
                                com.lumiyaviewer.lumiya
                                        .render.Perf9151
                                        .emaFrameMs9151)) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9151.uploadDeferred9151++;
                    this.loadQueue.add(removed);
                    break;
                }
            }
            int newLoadedSize;
            try {
                newLoadedSize = removed.GLLoad(renderContext, this)
                        + loadedSize;
                /* BUILD 9.128: uploaded counts an actual
                 * load, not a speculative pick. */
                com.lumiyaviewer.lumiya.res.textures
                        .TextureStreaming.noteUploaded();
            } catch (Throwable t) {
                /* BUILD 9.105: a load throw stranded the item
                 * and propagated into the render frame. */
                Debug.Warning(t);
                try { removed.GLFailLoad(); }
                catch (Throwable ignored) {}
                continue;
            }
            this.framesWait = 3;
            int newLoadedCount = loadedCount + 1;
            if (newLoadedCount >= 16 || newLoadedSize >= 4194304) {
                break;
            }
            loadedCount = newLoadedCount;
            loadedSize = newLoadedSize;
        }
        if (loadedCount != 0) {
            Debug.Printf("waitForMemory: loadedCount %d, size %d", Integer.valueOf(loadedCount), Integer.valueOf(loadedSize));
        }
    }
}
