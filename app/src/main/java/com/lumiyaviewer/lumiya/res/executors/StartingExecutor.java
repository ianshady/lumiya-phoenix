package com.lumiyaviewer.lumiya.res.executors;

import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: StartingExecutor.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\b\u0016\u0018\u00002\u00020\u0001B\u0011\b\u0007\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0007J\u000e\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0007J\u0006\u0010\u0011\u001a\u00020\u000eJ\u000e\u0010\u0012\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0007J\b\u0010\u0013\u001a\u00020\u000eH\u0002J\u000e\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u0015\u001a\u00020\u0003J\u0006\u0010\u0016\u001a\u00020\u000eR\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00070\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/StartingExecutor;", "", "maxConcurrentRequests", "", "(I)V", "activeRequests", "", "Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "lock", "paused", "", "waitingRequests", "Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue;", "cancelRequest", "", "startable", "completeRequest", "pause", "queueRequest", "runQueue", "setMaxConcurrentTasks", "max", "unpause", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class StartingExecutor {
    private final Set<Startable> activeRequests;
    private final Object lock;
    private int maxConcurrentRequests;
    private volatile boolean paused;
    private final WeakQueue<Startable> waitingRequests;

    public StartingExecutor() {
        this(0, 1, null);
    }

    public StartingExecutor(int maxConcurrentRequests) {
        this.maxConcurrentRequests = maxConcurrentRequests;
        this.waitingRequests = new WeakQueue<>();
        Set<Startable> setNewSetFromMap = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.activeRequests = setNewSetFromMap;
        this.lock = new Object();
    }

    public /* synthetic */ StartingExecutor(int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? 1 : i);
    }

    private final void runQueue() {
        Startable startablePoll;
        while (!this.paused) {
            synchronized (this.lock) {
                if (this.activeRequests.size() >= this.maxConcurrentRequests) {
                    return;
                }
                startablePoll = this.waitingRequests.poll();
                if (startablePoll == null) {
                    return;
                } else {
                    this.activeRequests.add(startablePoll);
                }
            }
            try {
                startablePoll.start();
            } catch (Throwable t) {
                /* BUILD 9.91: never leak the gate slot. */
                synchronized (this.lock) {
                    this.activeRequests.remove(startablePoll);
                }
            }
        }
    }

    public final void cancelRequest(Startable startable) {
        Intrinsics.checkNotNullParameter(startable, "startable");
        synchronized (this.lock) {
            this.waitingRequests.remove(startable);
            this.activeRequests.remove(startable);
        }
        runQueue();
    }

    public final void completeRequest(Startable startable) {
        Intrinsics.checkNotNullParameter(startable, "startable");
        synchronized (this.lock) {
            this.activeRequests.remove(startable);
        }
        runQueue();
    }

    public final void pause() {
        this.paused = true;
    }

    public final void queueRequest(Startable startable) {
        Intrinsics.checkNotNullParameter(startable, "startable");
        synchronized (this.lock) {
            this.waitingRequests.add(startable);
        }
        runQueue();
    }

    public final void setMaxConcurrentTasks(int max) {
        this.maxConcurrentRequests = max;
    }

    public final void unpause() {
        this.paused = false;
        runQueue();
    }
}
