package com.lumiyaviewer.lumiya.res.executors;

import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.util.ArrayList;
import java.util.List;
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
    /* BUILD 9.107 F1: ordered waiting room. Was a
     * WeakQueue of WeakHashMap sets: poll() returned hash
     * order -- no FIFO, no priority, no aging -- so under
     * saturation (1178 decoded pending, oldest ~224 s)
     * new arrivals repeatedly polled ahead of old ones
     * and selected/close textures never surfaced. Now:
     * live HasPriority at poll time (holders re-note
     * hints every 2 s), FIFO tiebreak, aging promotion
     * so far/unseen cannot starve past a bound. Strong
     * refs while waiting (bounded by pending count;
     * cancel/stale-expiry remove) -- a weak drop silently
     * stranded the request forever. */
    private final List<Waiting> waitingRequests =
            new ArrayList<>();
    private long nextSequence;
    private long staleExpired;
    private static final class Waiting {
        final Startable startable;
        final long sequence;
        final long enqueuedAtMs;
        Waiting(Startable s, long seq, long now) {
            startable = s; sequence = seq; enqueuedAtMs = now;
        }
    }
    /** Aging: one rank per 45 s waiting, floor 3 for
     *  decode-scale priorities (>=3) so aged far/unseen
     *  never jump selected, and Sculpt/Baked/fetch-high
     *  (<=2) are never demoted/promoted past their place. */
    public static int effectivePriority(int priority,
            long waitMs) {
        if (priority <= 2 || waitMs <= 0L) return priority;
        long promotion = Math.min(4L, waitMs / 45_000L);
        return (int) Math.max(3L, priority - promotion);
    }
    /* BUILD 9.116: bypass eligibility by EFFECTIVE
     * priority. The full-gate bypass tested raw
     * priority, so an unseen request aged to effective
     * 3 (180 s, the 9.115-dev oldest-pending shape)
     * still could not bypass and competed only for
     * the base slots against fresh close/medium work
     * -- head-of-line ageing with no exit. Aged work
     * now bypasses on the same bound (+4) as selected. */
    public static boolean bypassEligible(int priority,
            long waitMs) {
        return effectivePriority(priority, waitMs) <= 3;
    }

    public StartingExecutor() {
        this(0, 1, null);
    }

    public StartingExecutor(int maxConcurrentRequests) {
        this.maxConcurrentRequests = maxConcurrentRequests;
        Set<Startable> setNewSetFromMap = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.activeRequests = setNewSetFromMap;
        this.lock = new Object();
    }

    public /* synthetic */ StartingExecutor(int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? 1 : i);
    }

    private final void runQueue() {
        while (!this.paused) {
            Startable startablePoll;
            List<Startable> stale = null;
            synchronized (this.lock) {
                /* BUILD 9.108: bounded priority bypass.
                 * When the gate is full (decode slots, or
                 * download cap squeezed by backpressure),
                 * selected/sculpt/baked work (priority
                 * <=3) may still start, up to +4 over the
                 * cap, instead of waiting behind far/unseen
                 * bulk. Ordinary work keeps the hard cap. */
                boolean full = this.activeRequests.size()
                        >= this.maxConcurrentRequests;
                boolean bypassFull = this.activeRequests.size()
                        >= this.maxConcurrentRequests + 4;
                if (bypassFull) {
                    return;
                }
                long now = System.currentTimeMillis();
                Waiting best = null;
                int bestEff = Integer.MAX_VALUE;
                java.util.Iterator<Waiting> it =
                        this.waitingRequests.iterator();
                while (it.hasNext()) {
                    Waiting w = it.next();
                    boolean isStale = false;
                    try {
                        isStale = w.startable.isStaleDemand();
                    } catch (Throwable ignored) {
                    }
                    if (isStale) {
                        it.remove();
                        if (stale == null) {
                            stale = new ArrayList<>();
                        }
                        stale.add(w.startable);
                        this.staleExpired++;
                        continue;
                    }
                    int prio = w.startable instanceof HasPriority
                            ? ((HasPriority) w.startable)
                                    .getPriority()
                            : 5;
                    int eff = effectivePriority(prio,
                            now - w.enqueuedAtMs);
                    if (full && !bypassEligible(prio,
                            now - w.enqueuedAtMs)) {
                        continue;
                    }
                    if (best == null || eff < bestEff
                            || (eff == bestEff
                                && w.sequence
                                        < best.sequence)) {
                        best = w;
                        bestEff = eff;
                    }
                }
                if (best == null) {
                    startablePoll = null;
                } else {
                    this.waitingRequests.remove(best);
                    startablePoll = best.startable;
                    this.activeRequests.add(startablePoll);
                }
            }
            if (stale != null) {
                for (Startable st : stale) {
                    try {
                        st.onStaleDemand();
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (startablePoll == null) {
                return;
            }
            try {
                startablePoll.start();
            } catch (Throwable t) {
                /* BUILD 9.91: never leak the gate slot.
                 * BUILD 9.105: freeing the slot alone stranded
                 * the request (requestMap entry + every joined
                 * holder textureRequested forever); complete
                 * it as the ordinary failure too. */
                synchronized (this.lock) {
                    this.activeRequests.remove(startablePoll);
                }
                try {
                    startablePoll.onStartFailed(t);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /* BUILD 9.107 F0 scanner seams (read-only). */
    public final int waitingCount() {
        synchronized (this.lock) {
            return this.waitingRequests.size();
        }
    }
    public final int activeCount() {
        synchronized (this.lock) {
            return this.activeRequests.size();
        }
    }
    public final boolean isPaused() {
        return this.paused;
    }
    public final long staleExpiredCount() {
        synchronized (this.lock) {
            return this.staleExpired;
        }
    }
    public final long oldestWaitingAgeMs(long nowMs) {
        synchronized (this.lock) {
            long oldest = 0L;
            for (Waiting w : this.waitingRequests) {
                oldest = Math.max(oldest,
                        nowMs - w.enqueuedAtMs);
            }
            return oldest;
        }
    }

    public final void cancelRequest(Startable startable) {
        Intrinsics.checkNotNullParameter(startable, "startable");
        synchronized (this.lock) {
            java.util.Iterator<Waiting> it =
                    this.waitingRequests.iterator();
            while (it.hasNext()) {
                if (it.next().startable == startable) {
                    it.remove();
                }
            }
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
            for (Waiting w : this.waitingRequests) {
                if (w.startable == startable) {
                    return;
                }
            }
            this.waitingRequests.add(new Waiting(startable,
                    this.nextSequence++,
                    System.currentTimeMillis()));
        }
        runQueue();
    }

    public final void setMaxConcurrentTasks(int max) {
        this.maxConcurrentRequests = max;
        /* BUILD 9.108: raising the cap (backpressure
         * release) must admit waiting work now, not on
         * the next completion. */
        runQueue();
    }

    public final int maxConcurrentTasks() {
        return this.maxConcurrentRequests;
    }

    public final void unpause() {
        this.paused = false;
        runQueue();
    }
}
