package com.lumiyaviewer.lumiya.react;

import com.lumiyaviewer.lumiya.Debug;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OpportunisticExecutor.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\u0017B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\fH\u0016J\n\u0010\u0015\u001a\u00060\u0016R\u00020\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\n \t*\u0004\u0018\u00010\b0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\f0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/OpportunisticExecutor;", "Ljava/util/concurrent/Executor;", "name", "", "(Ljava/lang/String;)V", "lock", "Ljava/util/concurrent/locks/ReentrantLock;", "notEmpty", "Ljava/util/concurrent/locks/Condition;", "kotlin.jvm.PlatformType", "queue", "Ljava/util/LinkedList;", "Ljava/lang/Runnable;", "runOnceRunnables", "", "thread", "Ljava/lang/Thread;", "worker", "execute", "", "runnable", "getRunOnceExecutor", "Lcom/lumiyaviewer/lumiya/react/OpportunisticExecutor$RunOnceExecutor;", "RunOnceExecutor", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OpportunisticExecutor implements Executor {
    private final ReentrantLock lock;
    private final Condition notEmpty;
    private final LinkedList<Runnable> queue;
    private final Set<Runnable> runOnceRunnables;
    private final Thread thread;
    private final Runnable worker;

    public OpportunisticExecutor(String name) {
        Intrinsics.checkNotNullParameter(name, "name");
        this.queue = new LinkedList<>();
        this.lock = new ReentrantLock();
        this.notEmpty = this.lock.newCondition();
        this.runOnceRunnables = new HashSet();
        this.worker = new Runnable() { // from class: com.lumiyaviewer.lumiya.react.OpportunisticExecutor$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                OpportunisticExecutor.worker$lambda$0(OpportunisticExecutor.this);
            }
        };
        Thread it = new Thread(this.worker, name);
        it.start();
        this.thread = it;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void worker$lambda$0(OpportunisticExecutor this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        while (true) {
            try {
                this$0.lock.lock();
                try {
                    try {
                        Runnable r = this$0.queue.poll();
                        if (r == null && !this$0.runOnceRunnables.isEmpty()) {
                            Iterator<Runnable> it = this$0.runOnceRunnables.iterator();
                            if (it.hasNext()) {
                                r = it.next();
                                it.remove();
                            }
                        }
                        while (r == null) {
                            this$0.notEmpty.await();
                            r = this$0.queue.poll();
                        }
                        Runnable runnable = r;
                        this$0.lock.unlock();
                        try {
                            runnable.run();
                        } catch (Exception e) {
                            Debug.Warning(e);
                        }
                    } catch (InterruptedException e2) {
                        Thread.currentThread().interrupt();
                        this$0.lock.unlock();
                        return;
                    }
                } catch (Throwable th) {
                    this$0.lock.unlock();
                    throw th;
                }
            } catch (Exception e3) {
                Debug.Warning(e3);
            }
        }
    }

    /* JADX INFO: compiled from: OpportunisticExecutor.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0007\b\u0000¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/OpportunisticExecutor$RunOnceExecutor;", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/react/OpportunisticExecutor;)V", "execute", "", "runnable", "Ljava/lang/Runnable;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class RunOnceExecutor implements Executor {
        public RunOnceExecutor() {
        }

        @Override // java.util.concurrent.Executor
        public void execute(Runnable runnable) {
            Intrinsics.checkNotNullParameter(runnable, "runnable");
            try {
                OpportunisticExecutor.this.lock.lock();
                OpportunisticExecutor.this.runOnceRunnables.add(runnable);
                OpportunisticExecutor.this.notEmpty.signalAll();
            } finally {
                OpportunisticExecutor.this.lock.unlock();
            }
        }
    }

    @Override // java.util.concurrent.Executor
    public void execute(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        try {
            this.lock.lock();
            if (Thread.currentThread().getId() == this.thread.getId() && this.queue.isEmpty()) {
                this.lock.unlock();
                try {
                    runnable.run();
                } catch (Exception e) {
                    Debug.Warning(e);
                }
                this.lock.lock();
            } else {
                this.queue.offer(runnable);
                this.notEmpty.signalAll();
            }
            this.lock.unlock();
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    public final RunOnceExecutor getRunOnceExecutor() {
        return new RunOnceExecutor();
    }
}
