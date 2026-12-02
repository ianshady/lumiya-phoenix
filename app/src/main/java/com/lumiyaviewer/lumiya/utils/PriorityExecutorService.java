package com.lumiyaviewer.lumiya.utils;

import java.util.Comparator;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PriorityExecutorService.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\u0018\u00002\u00020\u0001:\u0003\u001d\u001e\u001fB'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u000e\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0015J\u000e\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0015J\u000e\u0010\u001a\u001a\u00020\u00172\u0006\u0010\u0004\u001a\u00020\u0005J\u0006\u0010\u001b\u001a\u00020\u0017J\u000e\u0010\u001c\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0015R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\f\u001a\u00020\r8F¢\u0006\u0006\u001a\u0004\b\f\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u00058F¢\u0006\u0006\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0011\u001a\u00020\u00058F¢\u0006\u0006\u001a\u0004\b\u0012\u0010\u0010R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService;", "", "name", "", "numThreads", "", "numBins", "onExecutionCompleteListener", "Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$OnExecutionCompleteListener;", "(Ljava/lang/String;IILcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$OnExecutionCompleteListener;)V", "exe", "Ljava/util/concurrent/ThreadPoolExecutor;", "isShutdown", "", "()Z", "getNumThreads", "()I", "numWaitingTasks", "getNumWaitingTasks", "queue", "Lcom/lumiyaviewer/lumiya/utils/PriorityBinQueue;", "Ljava/lang/Runnable;", "cancel", "", "runnable", "execute", "setNumThreads", "shutdownNow", "updatePriority", "ComparePriority", "ExecutorWithListener", "OnExecutionCompleteListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PriorityExecutorService {
    private final ThreadPoolExecutor exe;
    private final PriorityBinQueue<Runnable> queue;

    /* JADX INFO: compiled from: PriorityExecutorService.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0003\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u001c\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$OnExecutionCompleteListener;", "", "onExecutionComplete", "", "runnable", "Ljava/lang/Runnable;", "throwable", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnExecutionCompleteListener {
        void onExecutionComplete(Runnable runnable, Throwable throwable);
    }

    public PriorityExecutorService(String name, int numThreads, int numBins, OnExecutionCompleteListener onExecutionCompleteListener) {
        Intrinsics.checkNotNullParameter(name, "name");
        this.queue = new PriorityBinQueue<>(numBins);
        this.exe = new ExecutorWithListener(name, numThreads, numThreads, 10L, TimeUnit.SECONDS, this.queue, onExecutionCompleteListener);
    }

    /* JADX INFO: compiled from: PriorityExecutorService.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u0002H\u0016¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$ComparePriority;", "Ljava/util/Comparator;", "Ljava/lang/Runnable;", "()V", "compare", "", "a", "b", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class ComparePriority implements Comparator<Runnable> {
        @Override // java.util.Comparator
        public int compare(Runnable a, Runnable b) {
            Intrinsics.checkNotNullParameter(a, "a");
            Intrinsics.checkNotNullParameter(b, "b");
            int pa = a instanceof HasPriority ? ((HasPriority) a).getPriority() : 0;
            int pb = b instanceof HasPriority ? ((HasPriority) b).getPriority() : 0;
            return pa - pb;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: PriorityExecutorService.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0003\n\u0000\b\u0002\u0018\u00002\u00020\u0001BE\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f\u0012\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f¢\u0006\u0002\u0010\u0010J\u001c\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\r2\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0014R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$ExecutorWithListener;", "Ljava/util/concurrent/ThreadPoolExecutor;", "name", "", "corePoolSize", "", "maximumPoolSize", "keepAliveTime", "", "unit", "Ljava/util/concurrent/TimeUnit;", "workQueue", "Ljava/util/concurrent/BlockingQueue;", "Ljava/lang/Runnable;", "onExecutionCompleteListener", "Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$OnExecutionCompleteListener;", "(Ljava/lang/String;IIJLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/BlockingQueue;Lcom/lumiyaviewer/lumiya/utils/PriorityExecutorService$OnExecutionCompleteListener;)V", "afterExecute", "", "r", "t", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class ExecutorWithListener extends ThreadPoolExecutor {
        private final OnExecutionCompleteListener onExecutionCompleteListener;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ExecutorWithListener(final String name, int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, OnExecutionCompleteListener onExecutionCompleteListener) {
            super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.utils.PriorityExecutorService$ExecutorWithListener$$ExternalSyntheticLambda0
                @Override // java.util.concurrent.ThreadFactory
                public final Thread newThread(Runnable runnable) {
                    return PriorityExecutorService.ExecutorWithListener._init_$lambda$0(name, runnable);
                }
            });
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(unit, "unit");
            Intrinsics.checkNotNullParameter(workQueue, "workQueue");
            this.onExecutionCompleteListener = onExecutionCompleteListener;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final Thread _init_$lambda$0(String name, Runnable runnable) {
            Intrinsics.checkNotNullParameter(name, "$name");
            return new Thread(runnable, name);
        }

        @Override // java.util.concurrent.ThreadPoolExecutor
        protected void afterExecute(Runnable r, Throwable t) {
            OnExecutionCompleteListener onExecutionCompleteListener = this.onExecutionCompleteListener;
            if (onExecutionCompleteListener != null) {
                onExecutionCompleteListener.onExecutionComplete(r, t);
            }
        }
    }

    public final void cancel(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        this.queue.remove(runnable);
    }

    public final void execute(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        this.exe.execute(runnable);
    }

    public final int getNumThreads() {
        return this.exe.getCorePoolSize();
    }

    public final int getNumWaitingTasks() {
        return this.exe.getQueue().size() + this.exe.getActiveCount();
    }

    public final boolean isShutdown() {
        return this.exe.isShutdown();
    }

    public final void setNumThreads(int numThreads) {
        if (numThreads == this.exe.getCorePoolSize() || numThreads <= 0) {
            return;
        }
        this.exe.setCorePoolSize(numThreads);
        this.exe.setMaximumPoolSize(numThreads);
    }

    public final void shutdownNow() {
        this.exe.shutdownNow();
    }

    public final void updatePriority(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        this.queue.updatePriority(runnable);
    }
}
