package com.lumiyaviewer.lumiya.eventbus;

import kotlin.Metadata;
import kotlin.Unit;

/* JADX INFO: compiled from: EventRateLimiter.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\b&\u0018\u00002\u00020\u0001B\u0017\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u000b\u001a\u00020\fJ\u0006\u0010\r\u001a\u00020\fJ\n\u0010\u000e\u001a\u0004\u0018\u00010\u0001H$J\b\u0010\u000f\u001a\u00020\fH\u0014R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/eventbus/EventRateLimiter;", "", "bus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "minInterval", "", "(Lcom/lumiyaviewer/lumiya/eventbus/EventBus;J)V", "isPending", "", "lastTimeFired", "lock", "fire", "", "firePending", "getEventToFire", "onActualFire", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class EventRateLimiter {
    private final EventBus bus;
    private volatile boolean isPending;
    private volatile long lastTimeFired;
    private final Object lock = new Object();
    private final long minInterval;

    protected abstract Object getEventToFire();

    public EventRateLimiter(EventBus bus, long minInterval) {
        this.bus = bus;
        this.minInterval = minInterval;
    }

    public final void fire() {
        synchronized (this.lock) {
            this.isPending = true;
            Unit unit = Unit.INSTANCE;
        }
        firePending();
    }

    public final void firePending() {
        EventBus eventBus;
        boolean shouldFire = false;
        synchronized (this.lock) {
            if (this.isPending) {
                long currentTimeMillis = System.currentTimeMillis();
                if (currentTimeMillis >= this.lastTimeFired + this.minInterval) {
                    shouldFire = true;
                    this.isPending = false;
                    this.lastTimeFired = currentTimeMillis;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        if (shouldFire) {
            onActualFire();
            Object eventToFire = getEventToFire();
            if (eventToFire != null && (eventBus = this.bus) != null) {
                eventBus.publish(eventToFire);
            }
        }
    }

    protected void onActualFire() {
    }
}
