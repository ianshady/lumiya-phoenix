package com.lumiyaviewer.lumiya.res.executors;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimComputeExecutor.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u00122\u00020\u0001:\u0002\u0012\u0013B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0014J\u0006\u0010\u0010\u001a\u00020\u000bJ\u0006\u0010\u0011\u001a\u00020\u000bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\n \t*\u0004\u0018\u00010\b0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/PrimComputeExecutor;", "Lcom/lumiyaviewer/lumiya/res/executors/WeakExecutor;", "()V", "isPaused", "", "pauseLock", "Ljava/util/concurrent/locks/ReentrantLock;", "unpaused", "Ljava/util/concurrent/locks/Condition;", "kotlin.jvm.PlatformType", "beforeExecute", "", "thread", "Ljava/lang/Thread;", "runnable", "Ljava/lang/Runnable;", "pause", "resume", "Companion", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PrimComputeExecutor extends WeakExecutor {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private boolean isPaused;
    private long pausedSinceMs;
    private long lastTrickleMs;
    private final ReentrantLock pauseLock;
    private final Condition unpaused;

    public /* synthetic */ PrimComputeExecutor(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final PrimComputeExecutor getInstance() {
        return INSTANCE.getInstance();
    }

    private PrimComputeExecutor() {
        super("PrimCompute", 1);
        this.pauseLock = new ReentrantLock();
        this.unpaused = this.pauseLock.newCondition();
    }

    /* JADX INFO: compiled from: PrimComputeExecutor.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/PrimComputeExecutor$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/res/executors/PrimComputeExecutor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        public static final PrimComputeExecutor Instance = new PrimComputeExecutor(null);

        private InstanceHolder() {
        }
    }

    /* JADX INFO: compiled from: PrimComputeExecutor.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/PrimComputeExecutor$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/res/executors/PrimComputeExecutor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final PrimComputeExecutor getInstance() {
            return InstanceHolder.Instance;
        }
    }

    @Override // java.util.concurrent.ThreadPoolExecutor
    protected void beforeExecute(Thread thread, Runnable runnable) {
        Intrinsics.checkNotNullParameter(thread, "thread");
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        super.beforeExecute(thread, runnable);
        this.pauseLock.lock();
        while (this.isPaused) {
            /* BUILD 9.91: pause is a responsiveness
             * hint, not a stop -- after 1.5 s let one
             * construction task through so walking with
             * finger/fling cannot empty the world while
             * culling (own thread since 9.81) removes
             * the old set. */
            long nowMs = System.currentTimeMillis();
            long pausedForMs = this.pausedSinceMs > 0
                    ? nowMs - this.pausedSinceMs : 0L;
            /* BUILD 9.104: a pause that outlives a normal
             * gesture (stuck interacting/flinging, or a
             * long walk/turn through a club) must not hold
             * construction at one task per 1.5 s while
             * culling empties the world. After 4 s paused,
             * open a 600 ms construction burst every 2 s;
             * responsiveness still wins most of the time,
             * but the backlog drains. */
            if (pausedForMs > 4000L
                    && (pausedForMs % 2000L) < 600L) {
                break;
            }
            if (pausedForMs > 1500L
                    && nowMs - this.lastTrickleMs > 1500L) {
                this.lastTrickleMs = nowMs;
                break;
            }
            try {
                try {
                    this.unpaused.await(250L, java.util.concurrent.TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    thread.interrupt();
                    this.pauseLock.unlock();
                    return;
                }
            } catch (Throwable th) {
                this.pauseLock.unlock();
                throw th;
            }
        }
        this.pauseLock.unlock();
    }

    /* BUILD 9.104: dev-scan visibility. */
    public final boolean isPausedNow() {
        this.pauseLock.lock();
        try { return this.isPaused; }
        finally { this.pauseLock.unlock(); }
    }

    public final long pausedForMs() {
        this.pauseLock.lock();
        try {
            return this.isPaused && this.pausedSinceMs > 0
                ? System.currentTimeMillis() - this.pausedSinceMs
                : 0L;
        } finally { this.pauseLock.unlock(); }
    }

    public final void pause() {
        this.pauseLock.lock();
        try {
            if (!this.isPaused) {
                this.pausedSinceMs = System.currentTimeMillis();
                this.lastTrickleMs = this.pausedSinceMs;
            }
            this.isPaused = true;
        } finally {
            this.pauseLock.unlock();
        }
    }

    public final void resume() {
        this.pauseLock.lock();
        try {
            this.isPaused = false;
            this.pausedSinceMs = 0;
            this.lastTrickleMs = 0;
            this.unpaused.signalAll();
        } finally {
            this.pauseLock.unlock();
        }
    }
}
