package com.lumiyaviewer.lumiya.react;

import android.os.Handler;
import android.os.Looper;
import com.lumiyaviewer.lumiya.Debug;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UIThreadExecutor.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u0000 \u00132\u00020\u0001:\u0002\u0013\u0014B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u000bH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/UIThreadExecutor;", "Ljava/util/concurrent/Executor;", "()V", "handler", "Landroid/os/Handler;", "lock", "Ljava/util/concurrent/locks/ReentrantLock;", "mainLooper", "Landroid/os/Looper;", "queue", "Ljava/util/concurrent/ConcurrentLinkedQueue;", "Ljava/lang/Runnable;", "queueRunnable", "runnablePosted", "Ljava/util/concurrent/atomic/AtomicBoolean;", "serialExecutor", "execute", "", "runnable", "Companion", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UIThreadExecutor implements Executor {

    /* BUILD 9.80: one drain task may run at most this long
     * (~8 ms, half a 60 Hz frame) before reposting itself
     * behind input/draw/layout. Order is unchanged: the
     * queue is still FIFO and a yield only splits one drain
     * into consecutive main-thread tasks. */
    public static final long DRAIN_BUDGET_NS = 8000000L;

    /** BUILD 9.80 seam: yield only after at least one
     * runnable ran (progress guarantee for a single long
     * runnable) and the slice budget is spent. */
    public static boolean shouldYieldDrain(long startNanos,
            long nowNanos, int ran) {
        return ran > 0
            && nowNanos - startNanos >= DRAIN_BUDGET_NS;
    }

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final Handler handler;
    private final Looper mainLooper;
    private final ConcurrentLinkedQueue<Runnable> queue;
    private final Runnable queueRunnable;
    private final Executor serialExecutor;
    private final ReentrantLock lock = new ReentrantLock();
    private final AtomicBoolean runnablePosted = new AtomicBoolean(false);

    @JvmStatic
    public static final Executor getInstance() {
        return INSTANCE.getInstance();
    }

    @JvmStatic
    public static final Executor getSerialInstance() {
        return INSTANCE.getSerialInstance();
    }

    public UIThreadExecutor() {
        Looper mainLooper = Looper.getMainLooper();
        Intrinsics.checkNotNullExpressionValue(mainLooper, "getMainLooper(...)");
        this.mainLooper = mainLooper;
        this.handler = new Handler(this.mainLooper);
        this.queue = new ConcurrentLinkedQueue<>();
        this.queueRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.react.UIThreadExecutor$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                UIThreadExecutor.queueRunnable$lambda$0(UIThreadExecutor.this);
            }
        };
        this.serialExecutor = new Executor() { // from class: com.lumiyaviewer.lumiya.react.UIThreadExecutor$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.Executor
            public final void execute(Runnable runnable) {
                UIThreadExecutor.serialExecutor$lambda$1(UIThreadExecutor.this, runnable);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void queueRunnable$lambda$0(UIThreadExecutor this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        /* BUILD 9.80: time-sliced drain. The lock is held
         * only to poll / test the queue and to flip
         * runnablePosted, never while a runnable runs --
         * exactly as before. On yield the drain reposts
         * itself (runnablePosted stays true, so producers
         * do not post a second drain) and returns, letting
         * input/draw/layout run before the next slice.
         * No runnable is lost or duplicated: poll removes
         * each entry exactly once and the reposted drain
         * resumes at the queue head. */
        long sliceStart = System.nanoTime();
        int ran = 0;
        this$0.lock.lock();
        try {
            this$0.runnablePosted.set(false);
            while (true) {
                Runnable runnable = this$0.queue.poll();
                if (runnable == null) {
                    return;
                }
                this$0.lock.unlock();
                try {
                    runnable.run();
                } catch (Throwable e) {
                    Debug.Warning(e);
                } finally {
                    this$0.lock.lock();
                }
                ran++;
                if (!this$0.queue.isEmpty()
                        && shouldYieldDrain(sliceStart,
                            System.nanoTime(), ran)) {
                    this$0.runnablePosted.set(true);
                    this$0.handler.post(this$0.queueRunnable);
                    return;
                }
            }
        } finally {
            this$0.lock.unlock();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void serialExecutor$lambda$1(UIThreadExecutor this$0, Runnable runnable) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            this$0.lock.lock();
            this$0.queue.add(runnable);
            if (!this$0.runnablePosted.getAndSet(true)) {
                this$0.handler.post(this$0.queueRunnable);
            }
        } finally {
            this$0.lock.unlock();
        }
    }

    /* JADX INFO: compiled from: UIThreadExecutor.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/UIThreadExecutor$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/react/UIThreadExecutor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        public static final UIThreadExecutor Instance = new UIThreadExecutor();

        private InstanceHolder() {
        }
    }

    /* JADX INFO: compiled from: UIThreadExecutor.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007J\b\u0010\u0005\u001a\u00020\u0004H\u0007¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/UIThreadExecutor$Companion;", "", "()V", "getInstance", "Ljava/util/concurrent/Executor;", "getSerialInstance", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Executor getInstance() {
            return InstanceHolder.Instance;
        }

        @JvmStatic
        public final Executor getSerialInstance() {
            return InstanceHolder.Instance.serialExecutor;
        }
    }

    @Override // java.util.concurrent.Executor
    public void execute(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        try {
            this.lock.lock();
            if (Intrinsics.areEqual(Looper.myLooper(), this.mainLooper) && this.queue.isEmpty()) {
                try {
                    this.lock.unlock();
                    try {
                        runnable.run();
                    } catch (Throwable e) {
                        Debug.Warning(e);
                    }
                    this.lock.lock();
                } catch (Throwable th) {
                    this.lock.lock();
                    throw th;
                }
            } else {
                this.queue.add(runnable);
                if (!this.runnablePosted.getAndSet(true)) {
                    this.handler.post(this.queueRunnable);
                }
            }
            this.lock.unlock();
        } catch (Throwable th2) {
            this.lock.unlock();
            throw th2;
        }
    }
}
