package com.lumiyaviewer.lumiya.render.glres;

import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLLoadQueue.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b&\u0018\u00002\u00020\u0001:\u0002\u000e\u000fB\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH&J\b\u0010\n\u001a\u00020\u0007H\u0016J\u0010\u0010\u000b\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\u0005H\u0016J\u0010\u0010\r\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\u0005H\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "", "()V", "loadQueue", "Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadable;", "RunLoadQueue", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "StopLoadQueue", "add", "glLoadable", "remove", "GLLoadHandler", "GLLoadable", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class GLLoadQueue {
    public final WeakQueue<GLLoadable> loadQueue = new WeakQueue<>();
    /* BUILD 9.105: stopped queues fail new arrivals
     * immediately instead of queueing into a dead queue. */
    private volatile boolean stopped;
    public final boolean isStopped() {
        return this.stopped;
    }
    /* Drain every queued loadable with a failure
     * completion (StopLoadQueue / context failure). */
    public final int drainFailed() {
        int drained = 0;
        GLLoadable item;
        while ((item = this.loadQueue.poll()) != null) {
            try {
                item.GLFailLoad();
            } catch (Throwable ignored) {
            }
            drained++;
        }
        return drained;
    }

    /* JADX INFO: compiled from: GLLoadQueue.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadHandler;", "", "GLResourceLoaded", "", "glLoadable", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadable;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface GLLoadHandler {
        void GLResourceLoaded(GLLoadable glLoadable);
    }

    /* JADX INFO: compiled from: GLLoadQueue.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\b\u0010\u0004\u001a\u00020\u0005H&J\u0018\u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH&¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadable;", "", "GLCompleteLoad", "", "GLGetLoadSize", "", "GLLoad", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "glLoadHandler", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadHandler;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface GLLoadable {
        void GLCompleteLoad();

        /* BUILD 9.105: the queue can never load this item
         * (stopped, loader context failed, load threw).
         * Complete it as the ordinary failure so holders
         * clear textureRequested and re-request, instead of
         * the queue silently dropping it. Default keeps the
         * historical completion for simple loadables. */
        default void GLFailLoad() {
            GLCompleteLoad();
        }

        int GLGetLoadSize();

        /* BUILD 9.127: screen-need priority for upload
         * ordering (lower = sooner; same scale as decode
         * priority). Default medium: non-texture loads
         * keep their standing. Only consulted while
         * texture streaming is ON; OFF keeps the
         * exact 9.126 queue order. */
        default int loadPriority() {
            return 5;
        }

        int GLLoad(RenderContext renderContext, GLLoadHandler glLoadHandler);
    }

    public abstract void RunLoadQueue(RenderContext renderContext);

    /* BUILD 9.81: budgeted variant; sync queue keeps
     * its own budget via the default delegation. */
    public void RunLoadQueue(RenderContext renderContext,
            int maxDone, long maxNs) {
        RunLoadQueue(renderContext);
    }

    public void StopLoadQueue() {
        /* BUILD 9.105: completion pairing -- clearing the
         * queue stranded every queued request unless holder
         * Flush happened to follow. Fail them all; holders
         * re-request on the new surface. */
        this.stopped = true;
        drainFailed();
    }

    public void add(GLLoadable glLoadable) {
        Intrinsics.checkNotNullParameter(glLoadable, "glLoadable");
        if (this.stopped) {
            try {
                glLoadable.GLFailLoad();
            } catch (Throwable ignored) {
            }
            return;
        }
        this.loadQueue.offer(glLoadable);
        if (this.stopped && this.loadQueue.remove(glLoadable)) {
            try {
                glLoadable.GLFailLoad();
            } catch (Throwable ignored) {
            }
        }
    }

    /* BUILD 9.127: pick the highest-need queued load
     * instead of the queue head. BUILD 9.128: bounded
     * snapshot (one lock, no drain/re-offer churn --
     * that cost 128 queue operations per upload for
     * uploadReordered=11/2756); only a strictly
     * higher-need queued load is removed and swapped
     * ahead, the head otherwise uploads as-is and the
     * rest stay queued untouched. Caller has already
     * taken/polled `first`. Returns first unchanged
     * when streaming is OFF (exact 9.126 order).
     * uploaded is counted by callers after GLLoad;
     * here only the reorder transition counts. */
    public GLLoadable pickStreamingFirst(GLLoadable first) {
        if (first == null
                || !com.lumiyaviewer.lumiya.res.textures
                        .TextureStreaming.enabled()) {
            return first;
        }
        int bestPriority = loadPriorityOf(first);
        if (bestPriority <= 1
                || this.loadQueue.getSize() == 0) {
            return first;
        }
        GLLoadable best = first;
        for (GLLoadable candidate
                : this.loadQueue.peekBatch(31)) {
            int p = loadPriorityOf(candidate);
            if (p < bestPriority) {
                best = candidate;
                bestPriority = p;
                if (p <= 1) break;
            }
        }
        if (best != first && this.loadQueue.remove(best)) {
            this.loadQueue.offer(first);
            com.lumiyaviewer.lumiya.res.textures
                    .TextureStreaming
                    .noteUploadReordered();
            return best;
        }
        return first;
    }
    private static int loadPriorityOf(GLLoadable item) {
        try {
            return item.loadPriority();
        } catch (Throwable ignored) {
            return 5;
        }
    }

    public void remove(GLLoadable glLoadable) {
        Intrinsics.checkNotNullParameter(glLoadable, "glLoadable");
        this.loadQueue.remove(glLoadable);
    }
}
