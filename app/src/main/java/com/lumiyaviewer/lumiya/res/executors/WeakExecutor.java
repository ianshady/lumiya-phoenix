package com.lumiyaviewer.lumiya.res.executors;

import androidx.core.app.NotificationCompat;
import androidx.exifinterface.media.ExifInterface;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.lang.ref.WeakReference;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RunnableFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WeakExecutor.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001\u0015B\u0017\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B%\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\u0002\u0010\nJ)\u0010\r\u001a\b\u0012\u0004\u0012\u0002H\u000f0\u000e\"\u0004\b\u0000\u0010\u000f2\u0006\u0010\u0010\u001a\u00020\t2\u0006\u0010\u0011\u001a\u0002H\u000fH\u0014¢\u0006\u0002\u0010\u0012J\"\u0010\r\u001a\b\u0012\u0004\u0012\u0002H\u000f0\u000e\"\u0004\b\u0000\u0010\u000f2\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u0002H\u000f0\u0014H\u0014R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/WeakExecutor;", "Ljava/util/concurrent/ThreadPoolExecutor;", "name", "", "threads", "", "(Ljava/lang/String;I)V", "blockingQueue", "Ljava/util/concurrent/BlockingQueue;", "Ljava/lang/Runnable;", "(Ljava/lang/String;ILjava/util/concurrent/BlockingQueue;)V", "usePriorities", "", "newTaskFor", "Ljava/util/concurrent/RunnableFuture;", ExifInterface.GPS_DIRECTION_TRUE, "runnable", VrSettingsProviderContract.SETTING_VALUE_KEY, "(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/RunnableFuture;", "callable", "Ljava/util/concurrent/Callable;", "ComparableFutureTask", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class WeakExecutor extends ThreadPoolExecutor {
    private final boolean usePriorities;

    /* JADX INFO: compiled from: WeakExecutor.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\b\u0002\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u00022\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002H\u00010\u00000\u0003:\u0002\u000f\u0010B\u0017\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00028\u0000¢\u0006\u0002\u0010\u0007B\u0015\b\u0016\u0012\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00000\t¢\u0006\u0002\u0010\nJ\u0017\u0010\r\u001a\u00020\f2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00028\u00000\u0000H\u0096\u0002R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/WeakExecutor$ComparableFutureTask;", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/util/concurrent/FutureTask;", "", "runnable", "Ljava/lang/Runnable;", "result", "(Ljava/lang/Runnable;Ljava/lang/Object;)V", "callable", "Ljava/util/concurrent/Callable;", "(Ljava/util/concurrent/Callable;)V", "priority", "", "compareTo", "other", "WeakCallable", "WeakRunnable", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class ComparableFutureTask<T> extends FutureTask<T> implements Comparable<ComparableFutureTask<T>> {
        private final int priority;
        /* BUILD 9.107 F1: FIFO tiebreak within a priority
         * (heap order starved old equal-priority work). */
        private final long sequence = SEQUENCE.incrementAndGet();
        private static final java.util.concurrent.atomic.AtomicLong
                SEQUENCE = new java.util.concurrent.atomic.AtomicLong();

        /* JADX INFO: compiled from: WeakExecutor.kt */
        @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0002\u0018\u0000*\u0004\b\u0001\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\u0013\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0002¢\u0006\u0002\u0010\u0004J\u000f\u0010\b\u001a\u0004\u0018\u00018\u0001H\u0016¢\u0006\u0002\u0010\tR(\u0010\u0005\u001a\u001c\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00028\u0001 \u0007*\n\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u00020\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/WeakExecutor$ComparableFutureTask$WeakCallable;", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/util/concurrent/Callable;", "callable", "(Ljava/util/concurrent/Callable;)V", "callableRef", "Ljava/lang/ref/WeakReference;", "kotlin.jvm.PlatformType", NotificationCompat.CATEGORY_CALL, "()Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        private static final class WeakCallable<T> implements Callable<T> {
            private final WeakReference<Callable<T>> callableRef;

            public WeakCallable(Callable<T> callable) {
                Intrinsics.checkNotNullParameter(callable, "callable");
                this.callableRef = new WeakReference<>(callable);
            }

            @Override // java.util.concurrent.Callable
            public T call() throws Exception {
                Callable<T> callable = this.callableRef.get();
                if (callable != null) {
                    return callable.call();
                }
                return null;
            }
        }

        /* JADX INFO: compiled from: WeakExecutor.kt */
        @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0001¢\u0006\u0002\u0010\u0003J\b\u0010\u0007\u001a\u00020\bH\u0016R\u001c\u0010\u0004\u001a\u0010\u0012\f\u0012\n \u0006*\u0004\u0018\u00010\u00010\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/WeakExecutor$ComparableFutureTask$WeakRunnable;", "Ljava/lang/Runnable;", "runnable", "(Ljava/lang/Runnable;)V", "runnableRef", "Ljava/lang/ref/WeakReference;", "kotlin.jvm.PlatformType", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        private static final class WeakRunnable implements Runnable {
            private final WeakReference<Runnable> runnableRef;

            public WeakRunnable(Runnable runnable) {
                Intrinsics.checkNotNullParameter(runnable, "runnable");
                this.runnableRef = new WeakReference<>(runnable);
            }

            @Override // java.lang.Runnable
            public void run() {
                Runnable runnable = this.runnableRef.get();
                if (runnable != null) {
                    runnable.run();
                }
            }
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ComparableFutureTask(Runnable runnable, T t) {
            super(new WeakRunnable(runnable), t);
            Intrinsics.checkNotNullParameter(runnable, "runnable");
            this.priority = runnable instanceof HasPriority ? ((HasPriority) runnable).getPriority() : 0;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ComparableFutureTask(Callable<T> callable) {
            super(new WeakCallable(callable));
            Intrinsics.checkNotNullParameter(callable, "callable");
            this.priority = callable instanceof HasPriority ? ((HasPriority) callable).getPriority() : 0;
        }

        @Override // java.lang.Comparable
        public int compareTo(ComparableFutureTask<T> other) {
            Intrinsics.checkNotNullParameter(other, "other");
            if (other == this) {
                return 0;
            }
            int byPriority = Integer.compare(
                    this.priority, other.priority);
            return byPriority != 0 ? byPriority
                    : Long.compare(this.sequence,
                            other.sequence);
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public WeakExecutor(final String name, int threads) {
        super(threads, threads, 60L, TimeUnit.SECONDS, new WeakQueue(), new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.res.executors.WeakExecutor$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return WeakExecutor._init_$lambda$1(name, runnable);
            }
        });
        Intrinsics.checkNotNullParameter(name, "name");
        this.usePriorities = false;
        Debug.Printf("Executor for %s: maxThreads %d", name, Integer.valueOf(threads));
        allowCoreThreadTimeOut(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread _init_$lambda$1(String name, Runnable runnable) {
        Intrinsics.checkNotNullParameter(name, "$name");
        Thread it = new Thread(runnable, name);
        Debug.Printf("Creating thread %s got %d", name, Long.valueOf(it.getId()));
        it.setPriority(4);
        return it;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public WeakExecutor(final String name, int threads, BlockingQueue<Runnable> blockingQueue) {
        super(threads, threads, 60L, TimeUnit.SECONDS, blockingQueue, new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.res.executors.WeakExecutor$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return WeakExecutor._init_$lambda$3(name, runnable);
            }
        });
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(blockingQueue, "blockingQueue");
        this.usePriorities = true;
        Debug.Printf("Executor for %s: maxThreads %d", name, Integer.valueOf(threads));
        allowCoreThreadTimeOut(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread _init_$lambda$3(String name, Runnable runnable) {
        Intrinsics.checkNotNullParameter(name, "$name");
        Thread it = new Thread(runnable, name);
        Debug.Printf("Creating thread %s got %d", name, Long.valueOf(it.getId()));
        it.setPriority(4);
        return it;
    }

    @Override // java.util.concurrent.AbstractExecutorService
    protected <T> RunnableFuture<T> newTaskFor(Runnable runnable, T value) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        if (this.usePriorities) {
            return new ComparableFutureTask(runnable, value);
        }
        RunnableFuture<T> runnableFutureNewTaskFor = super.newTaskFor(runnable, value);
        Intrinsics.checkNotNullExpressionValue(runnableFutureNewTaskFor, "newTaskFor(...)");
        return runnableFutureNewTaskFor;
    }

    @Override // java.util.concurrent.AbstractExecutorService
    protected <T> RunnableFuture<T> newTaskFor(Callable<T> callable) {
        Intrinsics.checkNotNullParameter(callable, "callable");
        if (this.usePriorities) {
            return new ComparableFutureTask(callable);
        }
        RunnableFuture<T> runnableFutureNewTaskFor = super.newTaskFor(callable);
        Intrinsics.checkNotNullExpressionValue(runnableFutureNewTaskFor, "newTaskFor(...)");
        return runnableFutureNewTaskFor;
    }
}
