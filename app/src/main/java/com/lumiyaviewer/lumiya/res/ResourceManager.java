package com.lumiyaviewer.lumiya.res;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.lumiyaviewer.lumiya.res.executors.ResourceCleanupExecutor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ResourceManager.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\"\n\u0002\b\t\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0018\u001a\u00020\u00142\b\u0010\u0019\u001a\u0004\u0018\u00010\u000eJ-\u0010\u001a\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00028\u00002\b\u0010\u001c\u001a\u0004\u0018\u00018\u00012\f\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u000e0\u001eH\u0016¢\u0006\u0002\u0010\u001fJ5\u0010 \u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00072\u0006\u0010\u001b\u001a\u00028\u00002\u0012\u0010!\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0000H$¢\u0006\u0002\u0010\"J-\u0010#\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00028\u00002\b\u0010\u001c\u001a\u0004\u0018\u00018\u00012\f\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u000e0\u001eH\u0016¢\u0006\u0002\u0010\u001fJ\u001d\u0010$\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00028\u00002\u0006\u0010\u0019\u001a\u00020\u000eH\u0016¢\u0006\u0002\u0010%J\b\u0010&\u001a\u00020\u0014H\u0014R \u0010\u0005\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R~\u0010\f\u001ar\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u000e0\u000e\u0012$\u0012\"\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001 \u000f*\u0010\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u00070\u0007 \u000f*8\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u000e0\u000e\u0012$\u0012\"\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001 \u000f*\u0010\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u00070\u0007\u0018\u00010\r0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R2\u0010\u0011\u001a&\u0012\u001c\u0012\u001a\u0012\u0004\u0012\u00020\u000e\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00070\u0013\u0012\u0004\u0012\u00020\u00140\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0084\u0001\u0010\u0015\u001ar\u0012\f\u0012\n \u000f*\u0004\u0018\u00018\u00008\u0000\u0012$\u0012\"\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001 \u000f*\u0010\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u00070\u0007 \u000f*8\u0012\f\u0012\n \u000f*\u0004\u0018\u00018\u00008\u0000\u0012$\u0012\"\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001 \u000f*\u0010\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u00070\u0007\u0018\u00010\u00160\u0016X\u0082\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0017\u0010\u0004¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "ResourceParams", "ResourceType", "", "()V", "cancelledRequests", "Ljava/util/concurrent/ConcurrentLinkedQueue;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "cleanup", "Ljava/lang/Runnable;", "cleanupFuture", "Ljava/util/concurrent/ScheduledFuture;", "consumerMap", "Lcom/google/common/cache/Cache;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "kotlin.jvm.PlatformType", "lock", "removalListener", "Lkotlin/Function1;", "Lcom/google/common/cache/RemovalNotification;", "", "requestMap", "Lcom/google/common/cache/LoadingCache;", "getRequestMap$annotations", "CancelRequest", "consumer", "CompleteRequest", "params", "result", "consumers", "", "(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Set;)V", "CreateNewRequest", "manager", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "IntermediateResult", "RequestResource", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;)V", "collectReferences", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ResourceManager<ResourceParams, ResourceType> {
    private final Runnable cleanup;
    private volatile ScheduledFuture<?> cleanupFuture;
    private final Cache<ResourceConsumer, ResourceRequest<ResourceParams, ResourceType>> consumerMap;
    private final LoadingCache<ResourceParams, ResourceRequest<ResourceParams, ResourceType>> requestMap;
    private final Object lock = new Object();
    private final ConcurrentLinkedQueue<ResourceRequest<ResourceParams, ResourceType>> cancelledRequests = new ConcurrentLinkedQueue<>();
    private final Function1<RemovalNotification<ResourceConsumer, ResourceRequest<ResourceParams, ResourceType>>, Unit> removalListener = new Function1<RemovalNotification<ResourceConsumer, ResourceRequest<ResourceParams, ResourceType>>, Unit>() { // from class: com.lumiyaviewer.lumiya.res.ResourceManager$removalListener$1

        @Override // kotlin.jvm.functions.Function1
        public Unit invoke(RemovalNotification<ResourceConsumer, ResourceRequest<ResourceParams, ResourceType>> notification) {
            Intrinsics.checkNotNullParameter(notification, "notification");
            ResourceConsumer key = notification.getKey();
            ResourceRequest<ResourceParams, ResourceType> value = notification.getValue();
            if (value != null && !value.getIsCompleted() && !value.getIsCancelled()) {
                if (key != null) {
                    value.removeConsumer(key);
                }
                if (value.isStale()) {
                    value.setCancelled(true);
                    ((ResourceManager) ResourceManager.this).cancelledRequests.add(value);
                    ResourceRequest<ResourceParams, ResourceType> ifPresent = (ResourceRequest<ResourceParams, ResourceType>) ((ResourceManager) ResourceManager.this).requestMap.getIfPresent(value.getParams$app_debug());
                    if ((ifPresent instanceof ResourceRequest ? (ResourceRequest) ifPresent : null) == value) {
                        ((ResourceManager) ResourceManager.this).requestMap.invalidate(value.getParams$app_debug());
                    }
                }
            }
            return Unit.INSTANCE;
        }
    };

    private static /* synthetic */ void getRequestMap$annotations() {
    }

    protected abstract ResourceRequest<ResourceParams, ResourceType> CreateNewRequest(ResourceParams params, ResourceManager<ResourceParams, ResourceType> manager);

    public ResourceManager() {
        CacheBuilder<Object, Object> cacheBuilderWeakKeys = CacheBuilder.newBuilder().weakKeys();
        final Function1<RemovalNotification<ResourceConsumer, ResourceRequest<ResourceParams, ResourceType>>, Unit> function1 = this.removalListener;
        this.consumerMap = cacheBuilderWeakKeys.removalListener(new RemovalListener() { // from class: com.lumiyaviewer.lumiya.res.ResourceManager$$ExternalSyntheticLambda0
            @Override // com.google.common.cache.RemovalListener
            public final void onRemoval(RemovalNotification removalNotification) {
                ResourceManager.consumerMap$lambda$0(function1, removalNotification);
            }
        }).build();
        this.requestMap = (LoadingCache<ResourceParams, ResourceRequest<ResourceParams, ResourceType>>) CacheBuilder.newBuilder().weakValues().build(new CacheLoader<ResourceParams, ResourceRequest<ResourceParams, ResourceType>>() { // from class: com.lumiyaviewer.lumiya.res.ResourceManager$requestMap$1

            @Override // com.google.common.cache.CacheLoader
            public ResourceRequest<ResourceParams, ResourceType> load(ResourceParams key) {
                return ResourceManager.this.CreateNewRequest(key, ResourceManager.this);
            }
        });
        this.cleanup = new Runnable() { // from class: com.lumiyaviewer.lumiya.res.ResourceManager$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ResourceManager.cleanup$lambda$1(ResourceManager.this);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void consumerMap$lambda$0(Function1 tmp0, RemovalNotification notification) {
        Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
        tmp0.invoke(notification);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void cleanup$lambda$1(ResourceManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.collectReferences();
    }

    /* BUILD 9.33: detach consumer from its pending request
     * unless that request is for equal params (a re-request
     * of the same resource joins the in-flight request
     * instead of restarting it). */
    public final void CancelRequestUnlessParams(ResourceConsumer consumer,
            ResourceParams params) {
        if (consumer == null) {
            return;
        }
        synchronized (this.lock) {
            ResourceRequest<ResourceParams, ResourceType> pending =
                    (ResourceRequest<ResourceParams, ResourceType>)
                            this.consumerMap.getIfPresent(consumer);
            if (pending != null && params != null
                    && params.equals(pending.getParams$app_debug())) {
                return;
            }
        }
        CancelRequest(consumer);
    }

    /* BUILD 9.105: stuck-request recovery. A producer that
     * neither completes nor cancels (fetch escape, dead GL
     * queue, lost UDP transfer) leaves its requestMap entry
     * joining every later request for those params forever.
     * The visible holder's watchdog calls this: drop the
     * entry, cancel the producer, complete null to every
     * joined consumer (once-only, so a late producer finish
     * cannot double-deliver), and count the firing for the
     * dev scan. Returns true if a pending request was
     * recovered. */
    private final java.util.concurrent.atomic.AtomicLong
            stuckRecoveries =
            new java.util.concurrent.atomic.AtomicLong();
    public final long stuckRecoveryCount() {
        return this.stuckRecoveries.get();
    }
    public final int pendingRequestCount() {
        return (int) this.requestMap.size();
    }
    /* BUILD 9.130: params of pending requests younger
     * than maxAgeMs (cache churn guard: the evictor
     * must not delete the on-disk form of a texture
     * whose fetch/decode is still queued -- it was
     * deleted before first decode and refetched).
     * Age-bounded so a stuck request cannot exempt a
     * file forever; the holder watchdog recovers
     * stuck entries well inside the bound. */
    public final java.util.List<ResourceParams>
            pendingParams(long maxAgeMs, long nowMs) {
        java.util.List<ResourceParams> out =
                new java.util.ArrayList<>();
        for (ResourceRequest<ResourceParams, ResourceType> r
                : this.requestMap.asMap().values()) {
            if (r != null && r.startedAtMs > 0L
                    && nowMs - r.startedAtMs <= maxAgeMs) {
                out.add(r.getParams$app_debug());
            }
        }
        return out;
    }
    public final long oldestPendingAgeMs(long nowMs) {
        long oldest = 0L;
        for (ResourceRequest<ResourceParams, ResourceType> r
                : this.requestMap.asMap().values()) {
            if (r != null && r.startedAtMs > 0L) {
                oldest = Math.max(oldest, nowMs - r.startedAtMs);
            }
        }
        return oldest;
    }
    /* BUILD 9.107 F0: pending snapshot for the dev
     * scan -- oldest requests with class/age so the scan
     * can separate fetch-wait / gate-wait / decompressor
     * / stale instead of one pending count. Read-only,
     * bounded. Params toString is the identity the
     * caller formats (texture params carry UUID+class). */
    public final java.util.List<String> pendingSnapshot(
            int cap, long nowMs) {
        java.util.List<ResourceRequest<ResourceParams,
                ResourceType>> all =
                new java.util.ArrayList<>(
                        this.requestMap.asMap().values());
        java.util.Collections.sort(all,
                new java.util.Comparator<ResourceRequest<
                        ResourceParams, ResourceType>>() {
                    @Override public int compare(
                            ResourceRequest<ResourceParams,
                                    ResourceType> a,
                            ResourceRequest<ResourceParams,
                                    ResourceType> b) {
                        return Long.compare(a.startedAtMs,
                                b.startedAtMs);
                    }
                });
        java.util.List<String> out =
                new java.util.ArrayList<>();
        for (ResourceRequest<ResourceParams, ResourceType> r
                : all) {
            if (out.size() >= cap) break;
            if (r == null) continue;
            out.add(r.getClass().getSimpleName()
                    + " ageMs=" + (r.startedAtMs > 0L
                            ? Math.max(0L,
                                    nowMs - r.startedAtMs)
                            : -1L)
                    + " params=" + r.getParams$app_debug());
        }
        return out;
    }
    public final boolean cancelStuckRequest(
            ResourceConsumer consumer) {
        if (consumer == null) {
            return false;
        }
        ResourceRequest<ResourceParams, ResourceType> pending;
        synchronized (this.lock) {
            pending = (ResourceRequest<ResourceParams,
                    ResourceType>) this.consumerMap
                    .getIfPresent(consumer);
            if (pending == null || pending.getIsCompleted()) {
                return false;
            }
            ResourceRequest<ResourceParams, ResourceType>
                    current = (ResourceRequest<ResourceParams,
                            ResourceType>) this.requestMap
                            .getIfPresent(
                                    pending.getParams$app_debug());
            if (current == pending) {
                this.requestMap.invalidate(
                        pending.getParams$app_debug());
            }
        }
        this.stuckRecoveries.incrementAndGet();
        try {
            pending.cancelRequest();
        } catch (Throwable ignored) {
        }
        try {
            pending.completeRequest(null);
        } catch (Throwable ignored) {
        }
        collectReferences();
        return true;
    }

    /* BUILD 9.175: detach synchronously. Cancel
     * used to only invalidate consumerMap and rely
     * on its Guava removal listener to remove the
     * consumer from the pending request's consumer
     * set; removal notifications are queued for
     * cache maintenance, so a superseded request
     * could still complete into a consumer that had
     * already re-requested newer params and land
     * stale state over it (HUD section prims: a
     * script toggles alpha rapidly, the older
     * visible DrawablePrim lands after the newer
     * hidden one and the section stays showing).
     * Remove the consumer from the pending request
     * here, under the same lock RequestResource
     * joins under, and stale-cancel the request
     * exactly as the removal listener would; the
     * listener then finds nothing to do. */
    public final void CancelRequest(ResourceConsumer consumer) {
        if (consumer != null) {
            synchronized (this.lock) {
                ResourceRequest<ResourceParams, ResourceType> pending =
                        (ResourceRequest<ResourceParams, ResourceType>)
                                this.consumerMap.getIfPresent(consumer);
                this.consumerMap.invalidate(consumer);
                detachConsumer9175(consumer, pending);
                Unit unit = Unit.INSTANCE;
            }
            collectReferences();
        }
    }

    /* Caller holds lock. */
    private void detachConsumer9175(ResourceConsumer consumer,
            ResourceRequest<ResourceParams, ResourceType> pending) {
        if (pending == null) {
            return;
        }
        pending.removeConsumer(consumer);
        if (pending.getIsCompleted()
                || pending.getIsCancelled()) {
            return;
        }
        com.lumiyaviewer.lumiya.render.Perf9175
                .supersededDetach9175++;
        if (pending.isStale()) {
            pending.setCancelled(true);
            this.cancelledRequests.add(pending);
            ResourceRequest<ResourceParams, ResourceType> ifPresent =
                    (ResourceRequest<ResourceParams, ResourceType>)
                            this.requestMap.getIfPresent(
                                    pending.getParams$app_debug());
            if (ifPresent == pending) {
                this.requestMap.invalidate(
                        pending.getParams$app_debug());
            }
        }
    }

    /* BUILD 9.99: complete every pending request with the
     * ordinary failure and drop it from requestMap. A
     * request whose producer died with the old session
     * (circuit close, dropped UDP queue, overwritten
     * transfer) otherwise stays in requestMap for the
     * process lifetime: every later request for those
     * params joins the dead request and never loads, even
     * across relogins while the app process lives. Holders
     * clear their requested flag on the null delivery and
     * re-request against the new session. Completion is
     * once-only (ResourceRequest), so a producer that
     * later finishes cannot double-deliver. */
    public final void cancelAllPending() {
        java.util.List<ResourceRequest<ResourceParams, ResourceType>>
                pending;
        synchronized (this.lock) {
            pending = new java.util.ArrayList<>(
                    this.requestMap.asMap().values());
            this.requestMap.invalidateAll();
        }
        for (ResourceRequest<ResourceParams, ResourceType> request
                : pending) {
            try {
                request.cancelRequest();
            } catch (Throwable ignored) {
            }
            try {
                request.completeRequest(null);
            } catch (Throwable ignored) {
            }
        }
        collectReferences();
    }

    public void CompleteRequest(ResourceParams params, ResourceType result, Set<? extends ResourceConsumer> consumers) {
        ArrayList arrayList;
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        synchronized (this.lock) {
            this.requestMap.invalidate(params);
            arrayList = new ArrayList(consumers.size());
            for (ResourceConsumer consumer : consumers) {
                /* BUILD 9.175: never deliver a superseded
                 * completion over a newer request, and
                 * never invalidate the newer request's
                 * consumer mapping doing it. A consumer
                 * now mapped to different params has
                 * moved on; skip it here. */
                ResourceRequest<ResourceParams, ResourceType> mapped9175 =
                        (ResourceRequest<ResourceParams, ResourceType>)
                                this.consumerMap.getIfPresent(consumer);
                if (mapped9175 != null
                        && !java.util.Objects.equals(params,
                                mapped9175.getParams$app_debug())) {
                    continue;
                }
                arrayList.add(consumer);
                this.consumerMap.invalidate(consumer);
            }
            Unit unit = Unit.INSTANCE;
        }
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            ((ResourceConsumer) it.next()).OnResourceReady(result, false);
        }
        arrayList.clear();
        collectReferences();
    }

    public void IntermediateResult(ResourceParams params, ResourceType result, Set<? extends ResourceConsumer> consumers) {
        ArrayList<ResourceConsumer> arrayList;
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        synchronized (this.lock) {
            arrayList = new ArrayList(consumers.size());
            for (ResourceConsumer consumer : consumers) {
                ResourceRequest<ResourceParams, ResourceType> mapped9175 =
                        (ResourceRequest<ResourceParams, ResourceType>)
                                this.consumerMap.getIfPresent(consumer);
                if (mapped9175 != null
                        && !java.util.Objects.equals(params,
                                mapped9175.getParams$app_debug())) {
                    continue;
                }
                arrayList.add(consumer);
            }
            Unit unit = Unit.INSTANCE;
        }
        for (ResourceConsumer consumer2 : arrayList) {
            consumer2.OnResourceReady(result, true);
        }
        arrayList.clear();
        collectReferences();
    }

    public void RequestResource(ResourceParams params, ResourceConsumer consumer) {
        ResourceRequest<ResourceParams, ResourceType> unchecked;
        boolean willStart;
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        synchronized (this.lock) {
            unchecked = this.requestMap.getUnchecked(params);
            Intrinsics.checkNotNullExpressionValue(unchecked, "getUnchecked(...)");
            /* BUILD 9.175: a re-request for different
             * params detaches from the superseded
             * request synchronously (see CancelRequest);
             * joining the same request is unchanged. */
            ResourceRequest<ResourceParams, ResourceType> previous9175 =
                    (ResourceRequest<ResourceParams, ResourceType>)
                            this.consumerMap.getIfPresent(consumer);
            if (previous9175 != null
                    && previous9175 != unchecked) {
                detachConsumer9175(consumer, previous9175);
            }
            /* BUILD 9.175: joining the same in-flight
             * request must not re-put the consumer.
             * Guava fires the removal listener
             * synchronously for the REPLACED entry,
             * and that listener removes the consumer
             * from -- and stale-cancels -- the very
             * request being joined, invalidating
             * requestMap; the consumer is then re-added
             * to a cancelled request whose producer
             * (PrimCompute/geometry for a HUD section
             * prim) may never complete, so the previous
             * prim stays on screen. Rig-proven:
             * request A, re-request A, request B left
             * A cancelled with the consumer still in
             * its set. Only put on a genuine change. */
            if (previous9175 != unchecked) {
                this.consumerMap.put(consumer, unchecked);
            }
            unchecked.addConsumer(consumer);
            willStart = unchecked.willStart();
            if (willStart) {
                unchecked.epochStamp = epochFor(params);
            }
            if (this.cleanupFuture == null) {
                this.cleanupFuture = ResourceCleanupExecutor.INSTANCE.getInstance().scheduleAtFixedRate(this.cleanup, 1L, 1L, TimeUnit.SECONDS);
            }
            Unit unit = Unit.INSTANCE;
        }
        if (willStart) {
            try {
                unchecked.execute();
            } catch (Throwable t) {
                /* BUILD 9.105: an execute() escape (executor
                 * submit rejected, producer constructor throw
                 * downstream) stranded the requestMap entry;
                 * complete the ordinary failure instead. */
                try {
                    unchecked.completeRequest(null);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /* BUILD 9.77: invalidation epoch hooks. Plain
     * managers never invalidate, so every request is
     * current; ResourceMemoryCache overrides with its
     * per-params epoch map. */
    protected long epochFor(ResourceParams params) {
        return 0L;
    }

    final boolean epochCurrent(ResourceRequest<ResourceParams, ResourceType> request) {
        return request.epochStamp == epochFor(request.getParams$app_debug());
    }

    protected void collectReferences() {
        ArrayList<ResourceRequest> arrayList = null;
        synchronized (this.lock) {
            this.requestMap.cleanUp();
            this.consumerMap.cleanUp();
            while (true) {
                ResourceRequest<ResourceParams, ResourceType> resourceRequestPoll = this.cancelledRequests.poll();
                if (resourceRequestPoll == null) {
                    break;
                }
                Intrinsics.checkNotNull(resourceRequestPoll);
                if (arrayList == null) {
                    arrayList = new ArrayList();
                }
                arrayList.add(resourceRequestPoll);
            }
            if (this.requestMap.size() == 0 && this.consumerMap.size() == 0 && this.cancelledRequests.isEmpty()) {
                ScheduledFuture<?> scheduledFuture = this.cleanupFuture;
                if (scheduledFuture != null) {
                    scheduledFuture.cancel(false);
                }
                this.cleanupFuture = null;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (arrayList != null) {
            for (ResourceRequest request : arrayList) {
                request.cancelRequest();
            }
            arrayList.clear();
        }
    }
}
