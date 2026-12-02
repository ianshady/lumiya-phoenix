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
        try {
            this$0.lock.lock();
            this$0.runnablePosted.set(false);
            while (true) {
                Runnable runnable = this$0.queue.poll();
                if (runnable != null) {
                    try {
                        this$0.lock.unlock();
                        try {
                            runnable.run();
                        } catch (Exception e) {
                            Debug.Warning(e);
                        }
                        this$0.lock.lock();
                    } catch (Throwable th) {
                        this$0.lock.lock();
                        throw th;
                    }
                } else {
                    this$0.lock.unlock();
                    return;
                }
            }
        } catch (Throwable th2) {
            this$0.lock.unlock();
            throw th2;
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
                    } catch (Exception e) {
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
