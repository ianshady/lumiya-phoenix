package com.lumiyaviewer.lumiya.render.glres;

import android.opengl.GLES10;
import android.os.SystemClock;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSequenceInfo;
import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nonnull;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLAsyncLoadQueue.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u00012\u00020\u0002:\u0001!B-\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u0010\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u0016H\u0016J\u0012\u0010\u001e\u001a\u00020\u001c2\b\b\u0001\u0010\u0003\u001a\u00020\u0004H\u0016J\b\u0010\u001f\u001a\u00020\u001cH\u0016J\u0012\u0010 \u001a\u00020\u001c2\b\b\u0001\u0010\u001d\u001a\u00020\u0016H\u0016R\u000e\u0010\u000e\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLAsyncLoadQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadHandler;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "egl10", "Ljavax/microedition/khronos/egl/EGL10;", "eglDisplay", "Ljavax/microedition/khronos/egl/EGLDisplay;", "eglConfig", "Ljavax/microedition/khronos/egl/EGLConfig;", "requestGL30", "", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;Ljavax/microedition/khronos/egl/EGL10;Ljavax/microedition/khronos/egl/EGLDisplay;Ljavax/microedition/khronos/egl/EGLConfig;Z)V", "contextFailed", "contextReady", "contextReadyLock", "", "eglBaseContext", "Ljavax/microedition/khronos/egl/EGLContext;", "loadedQueue", "Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue;", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue$GLLoadable;", "mustExit", "Ljava/util/concurrent/atomic/AtomicBoolean;", "thread", "Ljava/lang/Thread;", "GLResourceLoaded", "", "glLoadable", "RunLoadQueue", "StopLoadQueue", "remove", "EGLLoadThread", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLAsyncLoadQueue extends GLLoadQueue implements GLLoadQueue.GLLoadHandler {
    private volatile boolean contextFailed;
    private volatile boolean contextReady;
    private final Object contextReadyLock;
    private final EGL10 egl10;
    private final EGLContext eglBaseContext;
    private final EGLConfig eglConfig;
    private final EGLDisplay eglDisplay;
    private final WeakQueue<GLLoadQueue.GLLoadable> loadedQueue;
    private final AtomicBoolean mustExit;
    private final boolean requestGL30;
    private final Thread thread;

    public GLAsyncLoadQueue(RenderContext renderContext, EGL10 egl10, EGLDisplay eglDisplay, EGLConfig eglConfig, boolean requestGL30) throws InstantiationException {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(egl10, "egl10");
        Intrinsics.checkNotNullParameter(eglDisplay, "eglDisplay");
        Intrinsics.checkNotNullParameter(eglConfig, "eglConfig");
        this.egl10 = egl10;
        this.eglDisplay = eglDisplay;
        this.eglConfig = eglConfig;
        this.requestGL30 = requestGL30;
        this.mustExit = new AtomicBoolean(false);
        this.contextReadyLock = new Object();
        this.contextFailed = true;
        this.loadedQueue = new WeakQueue<>();
        EGLContext eGLContextEglGetCurrentContext = this.egl10.eglGetCurrentContext();
        Intrinsics.checkNotNullExpressionValue(eGLContextEglGetCurrentContext, "eglGetCurrentContext(...)");
        this.eglBaseContext = eGLContextEglGetCurrentContext;
        if (this.eglBaseContext == null || Intrinsics.areEqual(this.eglBaseContext, EGL10.EGL_NO_CONTEXT)) {
            throw new InstantiationException("TexLoad: current context was null");
        }
        this.thread = new Thread(new EGLLoadThread(this, renderContext), "EGLLoader");
        this.thread.setPriority(4);
        this.thread.start();
        try {
            Debug.Printf("TexLoad: Waiting for thread to create context", new Object[0]);
            synchronized (this.contextReadyLock) {
                while (!this.contextReady) {
                    Object obj = this.contextReadyLock;
                    Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
                    obj.wait();
                }
                Unit unit = Unit.INSTANCE;
            }
            Debug.Printf("TexLoad: Context created, failed = %b", Boolean.valueOf(this.contextFailed));
            if (!this.contextFailed) {
            } else {
                throw new InstantiationException("TexLoad: failed to create context");
            }
        } catch (InterruptedException e) {
            throw new InstantiationException("Interrupted: " + e.getMessage());
        }
    }

    /* JADX INFO: compiled from: GLAsyncLoadQueue.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\n\u0010\t\u001a\u0004\u0018\u00010\nH\u0002J\b\u0010\u000b\u001a\u00020\fH\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0002\u001a\u0010\u0012\f\u0012\n \b*\u0004\u0018\u00010\u00030\u00030\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLAsyncLoadQueue$EGLLoadThread;", "Ljava/lang/Runnable;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLAsyncLoadQueue;Lcom/lumiyaviewer/lumiya/render/RenderContext;)V", "eglSurface", "Ljavax/microedition/khronos/egl/EGLSurface;", "Ljava/util/concurrent/atomic/AtomicReference;", "kotlin.jvm.PlatformType", "createContext", "Ljavax/microedition/khronos/egl/EGLContext;", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class EGLLoadThread implements Runnable {
        private EGLSurface eglSurface;
        private final AtomicReference<RenderContext> renderContext;
        final /* synthetic */ GLAsyncLoadQueue this$0;

        public EGLLoadThread(GLAsyncLoadQueue this$0, RenderContext renderContext) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            this.this$0 = this$0;
            this.renderContext = new AtomicReference<>(renderContext);
        }

        private final EGLContext createContext() {
            Debug.Printf("TexLoad: create[1]: eglGetError = %d", Integer.valueOf(this.this$0.egl10.eglGetError()));
            int[] ints = {12440, this.this$0.requestGL30 ? 3 : 2, 12344};
            EGLContext eglCreateContext = this.this$0.egl10.eglCreateContext(this.this$0.eglDisplay, this.this$0.eglConfig, this.this$0.eglBaseContext, ints);
            Debug.Printf("TexLoad: create[2]: eglGetError = %d", Integer.valueOf(this.this$0.egl10.eglGetError()));
            EGLSurface eglCreatePbufferSurface = this.this$0.egl10.eglCreatePbufferSurface(this.this$0.eglDisplay, this.this$0.eglConfig, new int[]{12374, 128, 12375, 128, 12344});
            Debug.Printf("TexLoad: create[3]: eglGetError = %d", Integer.valueOf(this.this$0.egl10.eglGetError()));
            if (eglCreateContext == null || Intrinsics.areEqual(eglCreateContext, EGL10.EGL_NO_CONTEXT)) {
                Debug.Printf("TexLoad: Failed to create loader context", new Object[0]);
                this.this$0.egl10.eglDestroySurface(this.this$0.eglDisplay, eglCreatePbufferSurface);
                return null;
            }
            Debug.Printf("TexLoad: texture loader context created (%s)", eglCreateContext);
            this.eglSurface = eglCreatePbufferSurface;
            return eglCreateContext;
        }

        @Override // java.lang.Runnable
        public void run() {
            RenderContext rc = this.renderContext.getAndSet(null);
            EGLContext createContext = createContext();
            int failedAttempts = 0;
            long lastGcTime = 0;
            Debug.Printf("TexLoad: Signaling context readiness.", new Object[0]);
            Object obj = this.this$0.contextReadyLock;
            GLAsyncLoadQueue gLAsyncLoadQueue = this.this$0;
            synchronized (obj) {
                gLAsyncLoadQueue.contextFailed = createContext == null;
                gLAsyncLoadQueue.contextReady = true;
                Object obj2 = gLAsyncLoadQueue.contextReadyLock;
                Intrinsics.checkNotNull(obj2, "null cannot be cast to non-null type java.lang.Object");
                obj2.notifyAll();
                Unit unit = Unit.INSTANCE;
            }
            if (createContext != null) {
                Debug.Printf("TexLoad: thread init: eglGetError = %d", Integer.valueOf(this.this$0.egl10.eglGetError()));
                Debug.Printf("TexLoad: thread init: rc = %b, eglGetError = %d", Boolean.valueOf(this.this$0.egl10.eglMakeCurrent(this.this$0.eglDisplay, this.eglSurface, this.eglSurface, createContext)), Integer.valueOf(this.this$0.egl10.eglGetError()));
                while (!this.this$0.mustExit.get()) {
                    GLLoadQueue.GLLoadable take = null;
                    try {
                        take = this.this$0.loadQueue.take();
                        /* BUILD 9.127: upload highest screen
                         * need first (streaming ON); OFF
                         * returns the queue head unchanged. */
                        take = this.this$0
                                .pickStreamingFirst(take);
                        if (TextureMemoryTracker.canAllocateMemory(take.GLGetLoadSize())) {
                            /* BUILD 9.151 upload budget:
                             * pace GL uploads (count +
                             * bytes/sec by frame time,
                             * high-priority reserve) so
                             * upload churn cannot eat
                             * every frame's GPU/memory
                             * bandwidth. Deferred far/HQ
                             * uploads land later; holder
                             * keeps its current texture
                             * and the 9.150 HQ guard
                             * prevents downgrade flicker.
                             * Interrupt = queue stopping:
                             * fail-complete as before. */
                            int prio9151;
                            try {
                                prio9151 = take.loadPriority();
                            } catch (Throwable t9151) {
                                prio9151 = 5;
                            }
                            if (!com.lumiyaviewer.lumiya
                                    .render.Perf9151
                                    .awaitUpload9151(prio9151,
                                            take.GLGetLoadSize())) {
                                try { take.GLFailLoad(); }
                                catch (Throwable ignored) {}
                                continue;
                            }
                            Intrinsics.checkNotNull(rc);
                            take.GLLoad(rc, this.this$0);
                            /* BUILD 9.128: uploaded counts
                             * an actual load, not a pick. */
                            com.lumiyaviewer.lumiya.res
                                    .textures.TextureStreaming
                                    .noteUploaded();
                            /* BUILD 9.81: glFinish drained the
                             * whole shared GPU pipeline after
                             * every texture (movement bursts =
                             * repeated full stalls). Flush is
                             * enough: shared-context visibility
                             * is guaranteed by GL sync rules
                             * before the render thread samples. */
                            GLES10.glFlush();
                            failedAttempts = 0;
                        } else {
                            this.this$0.loadQueue.offer(take);
                            Thread.sleep(1000L);
                            failedAttempts++;
                            if (failedAttempts >= 10) {
                                long uptimeMillis = SystemClock.uptimeMillis();
                                if (uptimeMillis - lastGcTime >= AnimationSequenceInfo.MAX_ANIMATION_LENGTH) {
                                    Debug.Printf("TexLoad: invoking GC.", new Object[0]);
                                    System.gc();
                                    failedAttempts = 0;
                                    lastGcTime = uptimeMillis;
                                }
                            }
                        }
                    } catch (InterruptedException e) {
                        /* BUILD 9.105: interrupted mid-load
                         * (StopLoadQueue): fail the item in
                         * hand instead of dropping it. A take()
                         * interrupt has no item. */
                        if (take != null) {
                            try { take.GLFailLoad(); }
                            catch (Throwable ignored) {}
                        }
                    } catch (Throwable t) {
                        // BUILD 9.77: the load thread must
                        // survive any single load failure;
                        // a dead thread means no texture
                        // ever loads again this session.
                        // BUILD 9.105: surviving is not enough
                        // -- the failed item must complete or
                        // its holders strand forever.
                        com.lumiyaviewer.lumiya.Debug.Warning(t);
                        if (take != null) {
                            try { take.GLFailLoad(); }
                            catch (Throwable ignored) {}
                        }
                    }
                }
                /* BUILD 9.105: loaded-but-undelivered items
                 * fail-complete on exit (their GL handles die
                 * with this context); StopLoadQueue drains
                 * the load queue the same way. */
                this.this$0.drainLoadedFailed();
                Debug.Printf("TexLoad: Working thread exiting.", new Object[0]);
                this.this$0.egl10.eglMakeCurrent(this.this$0.eglDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT);
                this.this$0.egl10.eglDestroyContext(this.this$0.eglDisplay, createContext);
                this.this$0.egl10.eglDestroySurface(this.this$0.eglDisplay, this.eglSurface);
                this.eglSurface = null;
            } else {
                /* BUILD 9.105: context creation failed. The
                 * constructor throws and RenderContext falls
                 * back to the sync queue, but anything already
                 * queued here (or added later via a stale
                 * reference) must fail-complete, never strand
                 * in a dead queue. StopLoadQueue marks the
                 * queue stopped so late adds fail at once. */
                this.this$0.StopLoadQueue();
            }
        }
    }

    /* BUILD 9.105: fail-complete loaded-but-undelivered
     * items (see EGLLoadThread exit / StopLoadQueue). */
    final int drainLoadedFailed() {
        int drained = 0;
        GLLoadQueue.GLLoadable item;
        while ((item = this.loadedQueue.poll()) != null) {
            try {
                item.GLFailLoad();
            } catch (Throwable ignored) {
            }
            drained++;
        }
        return drained;
    }
    public final boolean contextFailed() {
        return this.contextFailed;
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue.GLLoadHandler
    public void GLResourceLoaded(GLLoadQueue.GLLoadable glLoadable) {
        Intrinsics.checkNotNullParameter(glLoadable, "glLoadable");
        if (isStopped() || this.mustExit.get()) {
            try {
                glLoadable.GLFailLoad();
            } catch (Throwable ignored) {
            }
            return;
        }
        this.loadedQueue.offer(glLoadable);
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue
    public void RunLoadQueue(@Nonnull RenderContext renderContext) {
        RunLoadQueue(renderContext, 48, 4000000L);
    }

    @Override
    public void RunLoadQueue(@Nonnull RenderContext renderContext,
            int maxDone, long maxNs) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.81: budget completions per frame
         * (was drain-all: a burst finishing during a
         * long frame landed as one render-thread spike,
         * each completion also running cache cleanup).
         * At least one always runs; remainder next frame. */
        long startNs = System.nanoTime();
        int done = 0;
        while (true) {
            GLLoadQueue.GLLoadable poll = this.loadedQueue.poll();
            if (poll == null) {
                return;
            }
            try {
                poll.GLCompleteLoad();
            } catch (Throwable t) {
                /* BUILD 9.105: one bad completion must not
                 * kill the frame's remaining completions. */
                com.lumiyaviewer.lumiya.Debug.Warning(t);
                try { poll.GLFailLoad(); }
                catch (Throwable ignored) {}
            }
            done++;
            if (done >= maxDone
                    || System.nanoTime() - startNs > maxNs) {
                return;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue
    public void StopLoadQueue() {
        Debug.Printf("TexLoad: StopLoadQueue called.", new Object[0]);
        this.mustExit.set(true);
        this.thread.interrupt();
        if (Thread.currentThread() != this.thread) {
            try {
                this.thread.join();
            } catch (InterruptedException e) {
            }
        }
        super.StopLoadQueue();
        drainLoadedFailed();
        Debug.Printf("TexLoad: StopLoadQueue exiting.", new Object[0]);
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLLoadQueue
    public void remove(@Nonnull GLLoadQueue.GLLoadable glLoadable) {
        Intrinsics.checkNotNullParameter(glLoadable, "glLoadable");
        this.loadedQueue.remove(glLoadable);
        super.remove(glLoadable);
    }
}
