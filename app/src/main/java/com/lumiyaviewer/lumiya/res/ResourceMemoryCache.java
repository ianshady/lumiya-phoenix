package com.lumiyaviewer.lumiya.res;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalCause;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.google.common.cache.Weigher;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.jvm.internal.Intrinsics;

/**
 * BUILD 9.73: bounded strong result cache (cache-fix-spec).
 * Was weakValues() for final + intermediate results: frustum /
 * draw-distance / angular cull exit dropped the last strong
 * reference, GC evicted, and re-entry paid geometry recompute
 * + raw re-read + GL re-upload (diag2: PrimCache 10 hits /
 * 1372 requests, 478 reloads in ~110 s). Now strong values
 * under a per-subclass CachePolicy byte budget + entry cap
 * (floored weigher), Guava segmented approximate LRU on
 * request recency.
 *
 * Eviction drops only the cache's reference; nothing is
 * disposed on eviction. GL handles / VBOs / VAOs / native
 * image buffers keep their phantom-reference / finalize
 * disposal, so a still-drawn (holder-referenced) resource
 * can never be freed by eviction, and retention can never
 * resurrect a freed one. No glDelete in any listener, ever.
 *
 * ResourceManager request/consumer maps stay weak and
 * unchanged; the 9.32/9.33 stale-landing guards are
 * unchanged. Kill switch: pref strong_cache_enabled
 * selects the strong builder.
 *
 * BUILD 9.74: one transient body-exploding /
 * flicker-invisible episode on 9.73, gone after a crash
 * restart. That evidence demotes disk-cache poisoning
 * (a poisoned file would survive the restart; mesh/jp2
 * disk entries are immutable raw assets keyed by UUID,
 * the derived ETC2 cache is versioned etc2v1, and 9.73
 * changed no disk format) and keeps the in-memory
 * mechanisms on top: avatar-cap eviction of the live
 * avatar, foreground trim clearAll churn, stale-context
 * handles, transitive-pinning pressure. 9.74 therefore
 * keeps strong retention ON and gates those proven
 * bugs individually (avatar recency touch, no clearAll
 * on RUNNING_CRITICAL, previous-store clear on surface
 * recreation, heap-scaled prim cap, disk self-heal on
 * decode failure). The kill switch now also covers
 * avatar/stub caches (DrawableStore) and trim (below),
 * which 9.73 left ungated, so flipping it off is a true
 * 9.71 weak-value revert if the episode ever recurs.
 */
public abstract class ResourceMemoryCache<ResourceParams, ResourceType>
        extends ResourceManager<ResourceParams, ResourceType> {

    private static final Set<ResourceMemoryCache<?, ?>> REGISTRY =
            Collections.synchronizedSet(Collections.newSetFromMap(
                    new WeakHashMap<ResourceMemoryCache<?, ?>, Boolean>()));

    private final CachePolicy<ResourceParams, ResourceType> policy;
    private final Cache<ResourceParams, ResourceType> finalResults;
    private final Cache<ResourceParams, ResourceType> intermediateResults;
    private final AtomicLong evictSize = new AtomicLong();
    /* BUILD 9.77: per-params invalidation epochs (see
     * ResourceRequest.completeRequest). Bounded: past
     * the cap the map clears, which only re-opens the
     * pre-9.77 race for loads older than the clear. */
    private final java.util.concurrent.ConcurrentHashMap<ResourceParams, Long>
            invalidationEpochs = new java.util.concurrent.ConcurrentHashMap<>();
    private final AtomicLong epochCounter = new AtomicLong();
    private final AtomicLong evictExpired = new AtomicLong();

    /* BUILD 9.73: bounded default for direct subclasses
     * that do not declare a policy (rig seams); every
     * production subclass passes its own CachePolicy. */
    protected ResourceMemoryCache() {
        this(CachePolicy.<ResourceParams, ResourceType>entries(
                "default", 512));
    }

    protected ResourceMemoryCache(
            CachePolicy<ResourceParams, ResourceType> policy) {
        this.policy = policy;
        this.finalResults = buildCache(policy.finalMaxWeightBytes,
                policy.finalWeightFloor(), 0L);
        this.intermediateResults = buildCache(
                policy.intermediateMaxWeightBytes,
                policy.intermediateWeightFloor(),
                policy.intermediateExpireAfterAccessSeconds);
        REGISTRY.add(this);
    }

    private Cache<ResourceParams, ResourceType> buildCache(
            long maxWeight, final long floor, long expireSeconds) {
        if (!strongCacheEnabled()) {
            CacheBuilder<Object, Object> weak =
                    CacheBuilder.newBuilder().weakValues();
            if (expireSeconds > 0) {
                weak.expireAfterAccess(expireSeconds, TimeUnit.SECONDS);
            }
            return (Cache<ResourceParams, ResourceType>) weak.build();
        }
        final Weigher<ResourceParams, ResourceType> weigher = policy.weigher;
        CacheBuilder<Object, Object> builder = CacheBuilder.newBuilder()
                .maximumWeight(maxWeight)
                .weigher(new Weigher<Object, Object>() {
                    @Override
                    public int weigh(Object key, Object value) {
                        int real;
                        try {
                            real = weigher.weigh(
                                    (ResourceParams) key,
                                    (ResourceType) value);
                        } catch (RuntimeException ignored) {
                            /* A value the weigher cannot
                             * measure (foreign placeholder)
                             * charges the floor, never
                             * crashes the put. */
                            real = 0;
                        }
                        long w = Math.max(floor, (long) real);
                        return w > Integer.MAX_VALUE
                                ? Integer.MAX_VALUE : (int) w;
                    }
                })
                .concurrencyLevel(1) /* exact weight bound:
                 * segmented eviction would evict
                 * below the floored entry cap */
                .recordStats()
                .removalListener(new RemovalListener<Object, Object>() {
                    @Override
                    public void onRemoval(
                            RemovalNotification<Object, Object> n) {
                        // Counters only: no GL, no re-entry, no I/O.
                        if (n.getCause() == RemovalCause.SIZE) {
                            evictSize.incrementAndGet();
                        } else if (n.getCause() == RemovalCause.EXPIRED) {
                            evictExpired.incrementAndGet();
                        }
                    }
                });
        if (expireSeconds > 0) {
            builder.expireAfterAccess(expireSeconds, TimeUnit.SECONDS);
        }
        return (Cache<ResourceParams, ResourceType>) builder.build();
    }

    /** Kill switch: pref, default on (9.74 keeps strong
     * retention; see class comment). Off = true 9.71
     * weak-value behaviour across every cache. */
    public static boolean strongCacheEnabled() {
        try {
            android.content.SharedPreferences prefs =
                    com.lumiyaviewer.lumiya.LumiyaApp
                            .getDefaultSharedPreferences();
            return prefs == null
                    || prefs.getBoolean("strong_cache_enabled", true);
        } catch (Throwable t) {
            return true;
        }
    }

    public final String cacheName() {
        return policy.name;
    }

    public final int cachedFinalCount() {
        return (int) finalResults.size();
    }

    public final long evictSizeCount() {
        return evictSize.get();
    }

    public final long evictExpiredCount() {
        return evictExpired.get();
    }

    /** Recency touch without delivery (spec section 5):
     * keeps hot-but-quiet entries (HUD/worn textures) MRU.
     * BUILD 9.105: Guava getIfPresent does NOT update
     * eviction recency (documented), so touch/hit were
     * no-ops and eviction order was load order -- the
     * first textures of the session (own avatar, HUD, home
     * staples) evicted first while on screen. Re-put of
     * the same value updates recency; it cannot resurrect
     * an absent entry and the removal listener counts only
     * SIZE/EXPIRED (REPLACED is ignored). Weak kill-switch
     * mode: same re-put, no cap, still a true revert. */
    public final void touch(ResourceParams params) {
        if (params != null) {
            ResourceType value = finalResults.getIfPresent(params);
            if (value != null) {
                finalResults.put(params, value);
            }
            ResourceType inter =
                    intermediateResults.getIfPresent(params);
            if (inter != null) {
                intermediateResults.put(params, inter);
            }
        }
    }

    public final void cleanUpCaches() {
        finalResults.cleanUp();
        intermediateResults.cleanUp();
    }

    /** Drop all retained results. Holders keep drawing what
     * they hold; everything reloads on next request. */
    public final void clearAll() {
        finalResults.invalidateAll();
        intermediateResults.invalidateAll();
        cleanUpCaches();
    }

    /**
     * Memory-pressure trim (spec section 6). Levels are
     * ComponentCallbacks2 values, passed as ints so this
     * class stays Android-free apart from the kill switch.
     * UI_HIDDEN(20)/RUNNING_MODERATE(5): intermediates +
     * cheap finals. RUNNING_LOW(10): + cleanUp.
     * COMPLETE(80): clear all.
     *
     * BUILD 9.74: no-op while strong cache is off (9.71
     * had no trim; clearing weak caches mid-session only
     * forces reload churn). RUNNING_CRITICAL(15) fires
     * while foreground, so it no longer clearAll()s even
     * in strong mode -- intermediates + cheap finals
     * only; clearAll is reserved for COMPLETE(80).
     */
    public final void trim(int level) {
        if (!strongCacheEnabled()) {
            return;
        }
        if (level == 80) {
            clearAll();
            return;
        }
        if (level == 20 || level == 5 || level == 10
                || level == 15 || level == 40 || level == 60) {
            intermediateResults.invalidateAll();
            if (policy.clearFinalOnUiHidden) {
                finalResults.invalidateAll();
            }
            cleanUpCaches();
        }
    }

    /** Trim every registered cache (LumiyaApp.onTrimMemory).
     * Registry is weak: dead per-store caches are not
     * retained by it. */
    public static void trimAll(int level) {
        java.util.List<ResourceMemoryCache<?, ?>> snapshot;
        synchronized (REGISTRY) {
            snapshot = new java.util.ArrayList<ResourceMemoryCache<?, ?>>(
                    REGISTRY);
        }
        for (ResourceMemoryCache<?, ?> cache : snapshot) {
            cache.trim(level);
        }
    }

    /** BUILD 9.186 manual/auto Clear memory:
     * drop every registered reclaimable cache
     * regardless of strong-cache mode. Holders
     * keep drawing what they hold; entries
     * reload/re-fetch on next request. Nothing
     * on disk is touched. Fail-open per cache;
     * returns caches cleared. */
    public static int clearAllRegistered9186() {
        java.util.List<ResourceMemoryCache<?, ?>> snapshot;
        synchronized (REGISTRY) {
            snapshot = new java.util.ArrayList<ResourceMemoryCache<?, ?>>(
                    REGISTRY);
        }
        int cleared = 0;
        for (ResourceMemoryCache<?, ?> cache : snapshot) {
            try {
                cache.clearAll();
                cleared++;
            } catch (Throwable t) {
                // Fail-open: one cache must not
                // block freeing the rest.
            }
        }
        return cleared;
    }

    @Override
    protected void collectReferences() {
        super.collectReferences();
        cleanUpCaches();
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void CompleteRequest(ResourceParams params, ResourceType result,
            Set<? extends ResourceConsumer> consumers) {
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        // Put before delivery (unchanged): an entry heavier
        // than the whole budget is delivered to consumers
        // even though it is not retained.
        if (result != null) {
            this.finalResults.put(params, result);
        } else {
            this.finalResults.invalidate(params);
        }
        super.CompleteRequest(params, result, consumers);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void IntermediateResult(ResourceParams params,
            ResourceType result, Set<? extends ResourceConsumer> consumers) {
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        if (result != null) {
            this.intermediateResults.put(params, result);
        } else {
            this.intermediateResults.invalidate(params);
        }
        super.IntermediateResult(params, result, consumers);
    }

    public final void InvalidateCachedResult(ResourceParams params) {
        if (this.invalidationEpochs.size() > 4096) {
            this.invalidationEpochs.clear();
        }
        this.invalidationEpochs.put(params,
                this.epochCounter.incrementAndGet());
        this.finalResults.invalidate(params);
        this.intermediateResults.invalidate(params);
    }

    @Override
    protected long epochFor(ResourceParams params) {
        Long epoch = this.invalidationEpochs.get(params);
        return epoch != null ? epoch.longValue() : 0L;
    }

    /* BUILD 39 (release line): snapshot of the currently cached results
       (final + intermediate), for TextureRefresher's scene enumeration.
       BUILD 9.73: with strong retention this enumerates the retained
       vicinity set, not just the visible set; a manual refresh
       refreshes retained prims too (bounded by the prim entry cap). */
    public final java.util.List<ResourceType> SnapshotCachedResults() {
        java.util.LinkedHashSet<ResourceType> out =
                new java.util.LinkedHashSet<>();
        out.addAll(this.finalResults.asMap().values());
        out.addAll(this.intermediateResults.asMap().values());
        return new java.util.ArrayList<>(out);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void RequestResource(ResourceParams params,
            ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        Object finalResult = this.finalResults.getIfPresent(params);
        if (finalResult != null) {
            /* BUILD 9.105: hit delivery refreshes recency
             * (getIfPresent alone does not; see touch). */
            this.finalResults.put(params,
                    (ResourceType) finalResult);
            /* BUILD 9.32 stale-landing guard, unchanged. */
            CancelRequest(consumer);
            consumer.OnResourceReady(finalResult, false);
            return;
        }
        /* BUILD 9.33 stale-landing guard, unchanged. */
        CancelRequestUnlessParams(consumer, params);
        Object intermediateResult =
                this.intermediateResults.getIfPresent(params);
        if (intermediateResult != null) {
            this.intermediateResults.put(params,
                    (ResourceType) intermediateResult);
            consumer.OnResourceReady(intermediateResult, true);
        }
        super.RequestResource(params, consumer);
    }
}
