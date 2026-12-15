package com.lumiyaviewer.lumiya.res;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ResourceMemoryCache.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0002\b\b\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004J-\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u00002\b\u0010\u000e\u001a\u0004\u0018\u00018\u00012\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010H\u0016¢\u0006\u0002\u0010\u0012J-\u0010\u0013\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u00002\b\u0010\u000e\u001a\u0004\u0018\u00018\u00012\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010H\u0016¢\u0006\u0002\u0010\u0012J\u0013\u0010\u0014\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u0000¢\u0006\u0002\u0010\u0015J\u001d\u0010\u0016\u001a\u00020\f2\u0006\u0010\r\u001a\u00028\u00002\u0006\u0010\u0017\u001a\u00020\u0011H\u0016¢\u0006\u0002\u0010\u0018RT\u0010\u0005\u001aB\u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00008\u0000\u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00018\u0001 \u0007* \u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00008\u0000\u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00018\u0001\u0018\u00010\u00060\u0006X\u0082\u0004¢\u0006\b\n\u0000\u0012\u0004\b\b\u0010\u0004RT\u0010\t\u001aB\u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00008\u0000\u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00018\u0001 \u0007* \u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00008\u0000\u0012\f\u0012\n \u0007*\u0004\u0018\u00018\u00018\u0001\u0018\u00010\u00060\u0006X\u0082\u0004¢\u0006\b\n\u0000\u0012\u0004\b\n\u0010\u0004¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "ResourceParams", "ResourceType", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "()V", "finalResults", "Lcom/google/common/cache/Cache;", "kotlin.jvm.PlatformType", "getFinalResults$annotations", "intermediateResults", "getIntermediateResults$annotations", "CompleteRequest", "", "params", "result", "consumers", "", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/Set;)V", "IntermediateResult", "InvalidateCachedResult", "(Ljava/lang/Object;)V", "RequestResource", "consumer", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ResourceMemoryCache<ResourceParams, ResourceType> extends ResourceManager<ResourceParams, ResourceType> {
    private final Cache<ResourceParams, ResourceType> finalResults = (Cache<ResourceParams, ResourceType>) CacheBuilder.newBuilder().weakValues().build();
    private final Cache<ResourceParams, ResourceType> intermediateResults = (Cache<ResourceParams, ResourceType>) CacheBuilder.newBuilder().weakValues().build();

    private static /* synthetic */ void getFinalResults$annotations() {
    }

    private static /* synthetic */ void getIntermediateResults$annotations() {
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void CompleteRequest(ResourceParams params, ResourceType result, Set<? extends ResourceConsumer> consumers) {
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        if (result != null) {
            this.finalResults.put(params, result);
        } else {
            this.finalResults.invalidate(params);
        }
        super.CompleteRequest(params, result, consumers);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void IntermediateResult(ResourceParams params, ResourceType result, Set<? extends ResourceConsumer> consumers) {
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        if (result != null) {
            this.intermediateResults.put(params, result);
        } else {
            this.intermediateResults.invalidate(params);
        }
        super.IntermediateResult(params, result, consumers);
    }

    public final void InvalidateCachedResult(ResourceParams params) {
        this.finalResults.invalidate(params);
        this.intermediateResults.invalidate(params);
    }

    /* BUILD 39 (release line): snapshot of the currently cached results
       (final + intermediate), for TextureRefresher's scene enumeration.
       Weak values may vanish concurrently; callers must tolerate that. */
    public final java.util.List<ResourceType> SnapshotCachedResults() {
        java.util.LinkedHashSet<ResourceType> out = new java.util.LinkedHashSet<>();
        out.addAll(this.finalResults.asMap().values());
        out.addAll(this.intermediateResults.asMap().values());
        return new java.util.ArrayList<>(out);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void RequestResource(ResourceParams params, ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        Object finalResult = this.finalResults.getIfPresent(params);
        if (finalResult != null) {
            /* BUILD 9.32 (LaraX layer hunt): cancel any
             * earlier still-pending request for this
             * consumer before the synchronous cache-hit
             * delivery. Without it the consumer stayed
             * registered on the pending request and its
             * stale result landed afterwards, overwriting
             * the cached one -- e.g. a worn layer drawable
             * reverting to alpha 0 while current params
             * say alpha 1, stuck until the next TE change. */
            CancelRequest(consumer);
            consumer.OnResourceReady(finalResult, false);
            return;
        }
        /* BUILD 9.33: same stale-landing guard on the
         * cache-miss arm. Detach the consumer from any
         * earlier still-pending request before registering
         * this one: otherwise the stale request completing
         * first delivers its result AND its consumerMap
         * invalidation detaches the consumer from this
         * live request, so the current result is cached
         * but never delivered -- the drawable stays at
         * the stale params (e.g. alpha 0) until the next
         * change. The consumerMap holds one request per
         * consumer per cache by design, so this only
         * makes the existing replacement synchronous. A
         * re-request of equal params joins the in-flight
         * request instead of restarting it. */
        CancelRequestUnlessParams(consumer, params);
        Object intermediateResult = this.intermediateResults.getIfPresent(params);
        if (intermediateResult != null) {
            consumer.OnResourceReady(intermediateResult, true);
        }
        super.RequestResource(params, consumer);
    }
}
