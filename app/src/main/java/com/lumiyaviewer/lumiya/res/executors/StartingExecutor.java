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
        /* BUILD 9.128: per-entry streaming state, so
         * counters fire once on real transitions with
         * no synchronized weak set consulted per scan. */
        boolean seenLow;
        boolean deferredCounted;
        boolean pressureCounted;
        int scanPrio = 5;
        int scanEff = 5;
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

    /* BUILD 9.127: optional admission hook (texture
     * streaming). BUILD 9.128 redesign: the 9.127 hook
     * was consulted for EVERY waiting candidate on
     * EVERY queue scan under this lock, each call
     * rescanning the active set and a synchronized
     * weak set, and its counters fired on speculative
     * evaluations (ElvenMyst scan: deferred 544,787 /
     * starved 14,659 against queued 2,996, gateActive
     * 2 of 4 with 215 waiting -- reserved slots idle
     * while far work held). Now the hook is consulted
     * ONCE per runQueue pass for an immutable policy
     * snapshot; selection below is cheap arithmetic
     * over cached per-entry priorities, and callbacks
     * fire only on real transitions (a distinct
     * request actually deferred / pressure-held /
     * admitted borrowed, aged or upgraded).
     *
     * Work-conserving: low-priority work beyond its
     * cap may borrow idle slots when no near/high-need
     * work is waiting at the decision; near work
     * always wins a contested slot and gets the next
     * freed slot, never queues behind a far burst.
     * Under Adaptive/thermal pressure the policy caps
     * TOTAL concurrency explicitly (totalCap) instead
     * of idling reserved slots. Aged low work admits
     * over the cap paced to one concurrent aged
     * admission, so the aging floor cannot thunder.
     * Null hook or disabled policy = exact prior
     * (9.126) selection. */
    public static final int ADMIT_NORMAL = 0;
    public static final int ADMIT_BORROWED = 1;
    public static final int ADMIT_AGED = 2;
    public static final int ADMIT_UPGRADED = 3;
    public static final class AdmissionPolicy {
        public final boolean enabled;
        public final int lowPriorityThreshold;
        public final int lowPriorityCap;
        public final int totalCap;
        public final long agedAdmitMs;
        public AdmissionPolicy(boolean enabled,
                int lowPriorityThreshold,
                int lowPriorityCap, int totalCap,
                long agedAdmitMs) {
            this.enabled = enabled;
            this.lowPriorityThreshold =
                    lowPriorityThreshold;
            this.lowPriorityCap = lowPriorityCap;
            this.totalCap = totalCap;
            this.agedAdmitMs = agedAdmitMs;
        }
    }
    public interface AdmissionHook {
        AdmissionPolicy beginAdmission(
                int maxConcurrentRequests,
                int activeCount);
        void onDeferred(Startable startable);
        void onPressureHeld(Startable startable);
        void onAdmitted(Startable startable,
                int admissionKind);
    }
    private volatile AdmissionHook admissionHook;
    public final void setAdmissionHook(AdmissionHook hook) {
        this.admissionHook = hook;
    }
    /* Admission kind per active request (aged pacing
     * count must fall when that request completes). */
    private final java.util.Map<Startable, Integer>
            activeKinds = new IdentityHashMap<>();
    private int agedActive;
    /* Waiting candidates last known bypass-eligible
     * (priority <=3); -1 = unknown, scan. Lets a full
     * gate skip rescanning 200+ waiting entries on
     * every arrival when nothing can start anyway. */
    private int bypassWaitingKnown = -1;
    private boolean deferredMarkingCurrent;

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
        AdmissionHook hook = this.admissionHook;
        AdmissionPolicy policy = null;
        if (hook != null) {
            try {
                policy = hook.beginAdmission(
                        this.maxConcurrentRequests,
                        this.activeRequests.size());
            } catch (Throwable ignored) {
                policy = null;
            }
        }
        boolean streaming = policy != null
                && policy.enabled;
        while (!this.paused) {
            Startable startablePoll;
            int admittedKind = ADMIT_NORMAL;
            List<Startable> stale = null;
            List<Startable> deferredNow = null;
            List<Startable> pressureNow = null;
            synchronized (this.lock) {
                boolean bypassFull = this.activeRequests
                        .size()
                        >= this.maxConcurrentRequests + 4;
                if (bypassFull
                        || this.waitingRequests.isEmpty()) {
                    return;
                }
                long now = System.currentTimeMillis();
                int active = this.activeRequests.size();
                int totalCap = streaming
                        ? Math.max(1, policy.totalCap)
                        : this.maxConcurrentRequests;
                /* BUILD 9.128 fast path: gate at its
                 * (explicit) total cap, no known bypass
                 * candidate, nobody old enough for aging
                 * promotion to bypass rank, and deferred
                 * marking already current -- nothing can
                 * start, do not rescan the waiting list
                 * under the lock on every arrival. Any
                 * arrival/completion re-arms the scan. */
                if (streaming && active >= totalCap
                        && this.bypassWaitingKnown == 0
                        && now - this.waitingRequests
                                .get(0).enqueuedAtMs
                                < 45_000L
                        && (totalCap
                                >= this.maxConcurrentRequests
                            || this.deferredMarkingCurrent)) {
                    return;
                }
                /* Pass 1: stale expiry + cache live
                 * priorities (one getPriority per entry
                 * per slot decision, no hook calls). */
                int nearWaiting = 0;
                int bypassKnown = 0;
                java.util.Iterator<Waiting> it =
                        this.waitingRequests.iterator();
                while (it.hasNext()) {
                    Waiting w = it.next();
                    boolean isStale = false;
                    try {
                        isStale = w.startable
                                .isStaleDemand();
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
                    int prio = w.startable
                            instanceof HasPriority
                            ? ((HasPriority) w.startable)
                                    .getPriority()
                            : 5;
                    w.scanPrio = prio;
                    w.scanEff = effectivePriority(prio,
                            now - w.enqueuedAtMs);
                    if (prio <= 3) bypassKnown++;
                    if (streaming) {
                        if (prio >= policy
                                .lowPriorityThreshold) {
                            w.seenLow = true;
                        } else {
                            nearWaiting++;
                        }
                    }
                }
                this.bypassWaitingKnown = bypassKnown;
                int lowActive = 0;
                if (streaming) {
                    for (Startable a
                            : this.activeRequests) {
                        int prio = a instanceof HasPriority
                                ? ((HasPriority) a)
                                        .getPriority()
                                : 5;
                        if (prio >= policy
                                .lowPriorityThreshold) {
                            lowActive++;
                        }
                    }
                }
                boolean slotFree = active < totalCap;
                /* Pass 2: pick best eligible by effective
                 * priority / FIFO, applying the streaming
                 * cap only as commissioned: far beyond
                 * cap borrows an idle slot iff no near
                 * work waits, else one paced aged
                 * admission may pass. Near always wins a
                 * contested slot by effective priority. */
                Waiting best = null;
                int bestKind = ADMIT_NORMAL;
                List<Waiting> heldLow = null;
                for (Waiting w : this.waitingRequests) {
                    boolean low = streaming && w.scanPrio
                            >= policy.lowPriorityThreshold;
                    int kind = ADMIT_NORMAL;
                    if (low && (!slotFree || lowActive
                            >= Math.max(1,
                                    policy.lowPriorityCap))) {
                        if (slotFree && nearWaiting == 0) {
                            kind = ADMIT_BORROWED;
                        } else if (slotFree
                                && this.agedActive < 1
                                && now - w.enqueuedAtMs
                                        >= policy
                                                .agedAdmitMs) {
                            kind = ADMIT_AGED;
                        } else {
                            if (active
                                    < this.maxConcurrentRequests) {
                                if (heldLow == null) {
                                    heldLow =
                                            new ArrayList<>();
                                }
                                heldLow.add(w);
                            }
                            continue;
                        }
                    }
                    if (!slotFree && !bypassEligible(
                            w.scanPrio,
                            now - w.enqueuedAtMs)) {
                        continue;
                    }
                    if (streaming && w.seenLow && !low) {
                        kind = ADMIT_UPGRADED;
                    }
                    if (best == null
                            || w.scanEff < best.scanEff
                            || (w.scanEff == best.scanEff
                                && w.sequence
                                        < best.sequence)) {
                        best = w;
                        bestKind = kind;
                    }
                }
                if (best == null) {
                    startablePoll = null;
                    /* A slot sits idle only because the
                     * policy holds low work (pressure
                     * total cap): mark each distinct held
                     * request once. Ordinary full-gate
                     * queueing is not "deferred". */
                    if (streaming && heldLow != null
                            && active
                                    < this.maxConcurrentRequests) {
                        boolean pressure = totalCap
                                < this.maxConcurrentRequests;
                        for (Waiting w : heldLow) {
                            if (!w.deferredCounted) {
                                w.deferredCounted = true;
                                if (deferredNow == null) {
                                    deferredNow =
                                            new ArrayList<>();
                                }
                                deferredNow.add(w.startable);
                            }
                            if (pressure
                                    && !w.pressureCounted) {
                                w.pressureCounted = true;
                                if (pressureNow == null) {
                                    pressureNow =
                                            new ArrayList<>();
                                }
                                pressureNow.add(w.startable);
                            }
                        }
                        this.deferredMarkingCurrent = true;
                    }
                } else {
                    this.waitingRequests.remove(best);
                    startablePoll = best.startable;
                    admittedKind = bestKind;
                    this.activeRequests.add(startablePoll);
                    this.activeKinds.put(startablePoll,
                            bestKind);
                    if (bestKind == ADMIT_AGED) {
                        this.agedActive++;
                    }
                    if (best.scanPrio <= 3
                            && this.bypassWaitingKnown > 0) {
                        this.bypassWaitingKnown--;
                    }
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
            if (hook != null && streaming) {
                try {
                    if (deferredNow != null) {
                        for (Startable d : deferredNow) {
                            hook.onDeferred(d);
                        }
                    }
                    if (pressureNow != null) {
                        for (Startable d : pressureNow) {
                            hook.onPressureHeld(d);
                        }
                    }
                    if (startablePoll != null
                            && admittedKind
                                    != ADMIT_NORMAL) {
                        hook.onAdmitted(startablePoll,
                                admittedKind);
                    }
                } catch (Throwable ignored) {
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
                    Integer kind = this.activeKinds
                            .remove(startablePoll);
                    if (kind != null
                            && kind == ADMIT_AGED
                            && this.agedActive > 0) {
                        this.agedActive--;
                    }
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
            Integer kind = this.activeKinds.remove(startable);
            if (kind != null && kind == ADMIT_AGED
                    && this.agedActive > 0) {
                this.agedActive--;
            }
            this.bypassWaitingKnown = -1;
            this.deferredMarkingCurrent = false;
        }
        runQueue();
    }

    public final void completeRequest(Startable startable) {
        Intrinsics.checkNotNullParameter(startable, "startable");
        synchronized (this.lock) {
            this.activeRequests.remove(startable);
            Integer kind = this.activeKinds.remove(startable);
            if (kind != null && kind == ADMIT_AGED
                    && this.agedActive > 0) {
                this.agedActive--;
            }
            this.deferredMarkingCurrent = false;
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
            Waiting waiting = new Waiting(startable,
                    this.nextSequence++,
                    System.currentTimeMillis());
            /* BUILD 9.128: mark far-at-enqueue now;
             * the full-gate fast path may skip scans,
             * and walk-up upgrade counting needs the
             * seen-far transition recorded. Threshold
             * 6 = TextureStreaming.FAR_PRIORITY; scans
             * re-mark against the live policy. */
            if (startable instanceof HasPriority
                    && ((HasPriority) startable)
                            .getPriority() >= 6) {
                waiting.seenLow = true;
            }
            this.waitingRequests.add(waiting);
            if (this.bypassWaitingKnown >= 0
                    && startable instanceof HasPriority
                    && ((HasPriority) startable)
                            .getPriority() <= 3) {
                this.bypassWaitingKnown++;
            }
            this.deferredMarkingCurrent = false;
        }
        runQueue();
    }

    public final void setMaxConcurrentTasks(int max) {
        this.maxConcurrentRequests = max;
        synchronized (this.lock) {
            this.deferredMarkingCurrent = false;
        }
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
