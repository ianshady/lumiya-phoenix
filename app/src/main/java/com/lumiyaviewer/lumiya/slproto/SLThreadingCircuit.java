package com.lumiyaviewer.lumiya.slproto;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLThreadingCircuit.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u0000 \u001d2\u00020\u00012\u00020\u0002:\u0001\u001dB'\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0001¢\u0006\u0002\u0010\nJ\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u0014H\u0016J\b\u0010\u0018\u001a\u00020\u0014H\u0016J\b\u0010\u0019\u001a\u00020\u0014H\u0016J\u0010\u0010\u001a\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00020\rH\u0016J\b\u0010\u001c\u001a\u00020\u0014H\u0002R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/SLThreadingCircuit;", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuit;", "Ljava/util/concurrent/Executor;", "sLGridConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "sLCircuitInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "sLAuthReply", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;", "sLCircuit", "(Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply;Lcom/lumiyaviewer/lumiya/slproto/SLCircuit;)V", "queue", "Ljava/util/concurrent/BlockingQueue;", "Ljava/lang/Runnable;", "workEnabled", "", "workingRunnable", "workingThread", "Ljava/lang/Thread;", "HandleMessage", "", "message", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "ProcessCloseCircuit", "ProcessNetworkError", "ProcessTimeout", "execute", "runnable", "stopThread", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLThreadingCircuit extends SLCircuit implements Executor {
    private static final int DEFAULT_IDLE_INTERVAL = 1000;
    private final BlockingQueue<Runnable> queue;
    /* BUILD 9.150: queue depth without size()
     * (LinkedBlockingQueue.size() is O(n) -- the
     * exact flood case must not pay it). */
    private final java.util.concurrent.atomic
            .AtomicInteger queueDepth9150 =
            new java.util.concurrent.atomic
                    .AtomicInteger();
    private volatile boolean workEnabled;
    private final Runnable workingRunnable;
    private final Thread workingThread;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLThreadingCircuit(SLGridConnection sLGridConnection, SLCircuitInfo sLCircuitInfo, SLAuthReply sLAuthReply, SLCircuit sLCircuit) throws IOException {
        super(sLGridConnection, sLCircuitInfo, sLAuthReply, sLCircuit);
        Intrinsics.checkNotNullParameter(sLGridConnection, "sLGridConnection");
        Intrinsics.checkNotNullParameter(sLCircuitInfo, "sLCircuitInfo");
        Intrinsics.checkNotNullParameter(sLAuthReply, "sLAuthReply");
        this.queue = new LinkedBlockingQueue();
        this.workingRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.SLThreadingCircuit$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLThreadingCircuit._init_$lambda$0(SLThreadingCircuit.this);
            }
        };
        this.workingThread = new Thread(this.workingRunnable, "SLCircuit");
        this.workEnabled = true;
        this.workingThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(SLThreadingCircuit this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Debug.Printf("SLThreadingCircuit: working thread started.", new Object[0]);
        long lastIdleAt = System.currentTimeMillis();
        while (this$0.workEnabled) {
            try {
                long idleTimeout = this$0.getIdleInterval();
                Runnable runnable = this$0.queue.poll(idleTimeout, TimeUnit.MILLISECONDS);
                if (runnable != null) {
                    this$0.queueDepth9150
                            .decrementAndGet();
                }
                /* BUILD 9.103: idle must run on cadence
                 * even under load. Pre-9.96 the caps drain
                 * also ran ProcessIdle frequently; 9.96
                 * removed that (thread-race) leaving only
                 * queue-empty idle, which a busy sim starves
                 * -- object-name selection then wedged:
                 * doingObjectSelection never timed out and
                 * selection/HUD rows stuck at "(loading)".
                 * Same thread, so no race returns. */
                if (idleDue(lastIdleAt,
                        System.currentTimeMillis())) {
                    lastIdleAt = System.currentTimeMillis();
                    try {
                        this$0.InvokeProcessIdle();
                    } catch (Throwable t) {
                        Debug.Log("SLThreadingCircuit: idle threw, continuing: " + t);
                    }
                }
                if (runnable != null) {
                    try {
                        runnable.run();
                    } catch (Throwable t) {
                        /* BUILD 9.91: sole circuit thread must
                         * survive any handler throw -- death
                         * froze object updates, world emptied
                         * as she walked from the frozen set. */
                        Debug.Log("SLThreadingCircuit: runnable threw, continuing: " + t);
                    }
                } else {
                    /* BUILD 9.96: idle invocation was outside
                     * the runnable guard; a throw killed the
                     * sole circuit thread. */
                    try {
                        this$0.InvokeProcessIdle();
                    } catch (Throwable t) {
                        Debug.Log("SLThreadingCircuit: idle threw, continuing: " + t);
                    }
                }
            } catch (InterruptedException e) {
            } catch (Throwable t) {
                Debug.Log("SLThreadingCircuit: loop threw, continuing: " + t);
            }
        }
        Debug.Printf("SLThreadingCircuit: working thread exiting.", new Object[0]);
    }

    /* BUILD 9.103: idle cadence gate (500 ms), pure
     * for the rig seam. */
    public static boolean idleDue(long lastIdleAt, long now) {
        return now - lastIdleAt >= 500L;
    }

    private final void stopThread() {
        this.workEnabled = false;
        this.workingThread.interrupt();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void HandleMessage(final SLMessage message) {
        Intrinsics.checkNotNullParameter(message, "message");
        /* BUILD 9.150 keepalive guard: a sim
         * StartPingCheck must not wait FIFO behind
         * a crowd-flooded unbounded message queue
         * (5 min crowded -> kicked from online
         * status). Its handler only queues a
         * CompletePingCheck reply (thread-safe
         * outgoing queue, priority lane in
         * SLCircuit), so run it immediately on the
         * calling selector thread. Depth at bypass
         * is counted: a large value in her scan is
         * the discriminating evidence. */
        if (message instanceof com.lumiyaviewer.lumiya
                .slproto.messages.StartPingCheck) {
            com.lumiyaviewer.lumiya.render.Perf9150
                    .notePingBypass9150(
                            this.queueDepth9150.get());
            try {
                message.Handle(this);
            } catch (Throwable t) {
                Debug.Log("SLThreadingCircuit: ping bypass threw: " + t);
            }
            return;
        }
        int depth9150 = this.queueDepth9150
                .incrementAndGet();
        com.lumiyaviewer.lumiya.render.Perf9150
                .noteCircuitQueueDepth9150(depth9150);
        this.queue.offer(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.SLThreadingCircuit$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                SLThreadingCircuit.HandleMessage$lambda$1(message, SLThreadingCircuit.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void HandleMessage$lambda$1(SLMessage message, SLThreadingCircuit this$0) {
        Intrinsics.checkNotNullParameter(message, "$message");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        /* BUILD 9.137 sampling: dispatch + handlers
         * (objectUpdate/chat/avatarAnim nest inside;
         * outermost sampled unit wins). */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_MESSAGE_HANDLE);
        try {
            message.Handle(this$0);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessCloseCircuit() {
        stopThread();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessNetworkError() {
        stopThread();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLCircuit
    public void ProcessTimeout() {
        stopThread();
    }

    @Override // java.util.concurrent.Executor
    public void execute(Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        if (!this.workEnabled) {
            /* BUILD 9.96: drop work for a stopped circuit
             * instead of queueing it unboundedly. */
            return;
        }
        int depth9150 = this.queueDepth9150
                .incrementAndGet();
        com.lumiyaviewer.lumiya.render.Perf9150
                .noteCircuitQueueDepth9150(depth9150);
        this.queue.offer(runnable);
    }
}
