package com.lumiyaviewer.lumiya.render;

import com.lumiyaviewer.lumiya.Debug;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SynchronousExecutor.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0005H\u0016J\u0006\u0010\t\u001a\u00020\u0007R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/SynchronousExecutor;", "Ljava/util/concurrent/Executor;", "()V", "queue", "Ljava/util/Queue;", "Ljava/lang/Runnable;", "execute", "", "runnable", "runQueuedTasks", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SynchronousExecutor implements Executor {
    private final Queue<Runnable> queue = new ConcurrentLinkedQueue();

    @Override // java.util.concurrent.Executor
    public void execute(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        this.queue.add(runnable);
    }

    public final void runQueuedTasks() {
        while (true) {
            Runnable task = this.queue.poll();
            if (task == null) {
                return;
            }
            try {
                task.run();
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }
}
