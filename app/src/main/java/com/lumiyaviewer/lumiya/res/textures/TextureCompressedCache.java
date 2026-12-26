package com.lumiyaviewer.lumiya.res.textures;

import kotlin.text.KtTextDefaults;

import com.google.common.io.ByteStreams;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.HTTPFetchExecutor;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetchRequest;
import com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetcher;
import com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: TextureCompressedCache.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 \u001e2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001e\u001fB\u0005¢\u0006\u0002\u0010\u0004J0\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00132\u0006\u0010\u0014\u001a\u00020\u00022\u0012\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001H\u0014J\u0018\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u00022\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\u00172\b\u0010\u001b\u001a\u0004\u0018\u00010\u000eJ\u000e\u0010\u001c\u001a\u00020\u00172\u0006\u0010\u001d\u001a\u00020\fR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\f0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Ljava/io/File;", "()V", "downloadExecutor", "Lcom/lumiyaviewer/lumiya/res/executors/StartingExecutor;", "fetchCooldownUntil", "Ljava/util/concurrent/ConcurrentHashMap;", "", "", "fetchFailureStreak", "", "fetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "lock", "", "settledFailed", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "RequestResource", "", "consumer", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "setFetcher", "textureFetcher", "setMaxTextureDownloads", "maxTextureDownloads", "Companion", "TextureFetchRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TextureCompressedCache extends ResourceManager<DrawableTextureParams, File> {
    private static final int SETTLED_FAILURE_STREAK = 3;
    private static final long SETTLED_RETRY_AFTER_MS = 60000;
    private volatile SLTextureFetcher fetcher;
    private final StartingExecutor downloadExecutor = new StartingExecutor(GlobalOptions.INSTANCE.getInstance().maxTextureDownloads);
    /* BUILD 9.108: user download cap before decode
     * backpressure squeezes the gate (see
     * applyDownloadBackpressure). */
    private volatile int userDownloadCap =
            GlobalOptions.INSTANCE.getInstance()
                    .maxTextureDownloads;
    private final Object lock = new Object();
    private final ConcurrentHashMap<String, Long> fetchCooldownUntil = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Integer> fetchFailureStreak = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> settledFailed = new ConcurrentHashMap<>();

    /* BUILD 9.112: jp2 fetch-start admission deferral
     * (cache desk D). While emergency-latched at/over
     * cap, medium/far/unseen Prim fetches park here
     * instead of starting; selected/baked/sculpt always
     * admit, close admits to cap+32 MiB. Commits are
     * NEVER blocked -- dropping a downloaded jp2 would
     * break the delivery contract and impose the 10 s
     * failure cooldown (grey + refetch churn). Parking
     * is at fetch start, not by sleeping in runFetch:
     * with the HTTP pool squeezed to 4, sleeping bulk
     * would block bypass work behind it. */
    private static final class DeferredFetch {
        final TextureFetchRequest request;
        final boolean http;
        final long sequence;
        final long parkedAtMs;
        /* BUILD 9.120: bucket at park time. The live
         * hint TTL is 60 s, exactly the aged-admit
         * threshold, and an undrawn parked texture is
         * not re-noted -- by the time it aged, its
         * bucket had decayed to -1 and the near-only
         * aged floor could never fire for it
         * (aged-admitted 0 at 170 s in scan _41). */
        final int parkedBucket;
        DeferredFetch(TextureFetchRequest r, boolean http,
                long seq) {
            this.request = r;
            this.http = http;
            this.sequence = seq;
            this.parkedAtMs = System.currentTimeMillis();
            this.parkedBucket = TexturePriorityHints
                    .bucketFor(r.getParams$app_debug()
                            .getUuid());
        }
    }
    private final Object deferredLock = new Object();
    private final ArrayList<DeferredFetch> deferredFetches =
            new ArrayList<>();
    private long deferredSequence;
    private final java.util.concurrent.atomic.AtomicBoolean
            deferredDraining =
            new java.util.concurrent.atomic.AtomicBoolean();
    private final java.util.concurrent.atomic.AtomicLong
            deferredParkedTotal =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            deferredAdmittedTotal =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            deferredStaleDropped =
            new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            deferredAgedAdmittedTotal =
            new java.util.concurrent.atomic.AtomicLong();
    /* BUILD 9.119 bound-park counter (fetch flood). */
    private final java.util.concurrent.atomic.AtomicLong
            boundParkedTotal =
            new java.util.concurrent.atomic.AtomicLong();
    /* BUILD 9.120 stall-floor counter. */
    private final java.util.concurrent.atomic.AtomicLong
            stallFloorAdmittedTotal =
            new java.util.concurrent.atomic.AtomicLong();
    /* BUILD 9.116 admission-stall floor (Sandness:
     * 1027 parked, zero admitted). Latched at/over
     * cap+32MiB denies even close bucket; if the
     * estimate cannot fall (protected/young files,
     * accounting drift) and nothing completes, no
     * drain trigger ever fires -- zero-admitted
     * deadlock. Two bounds break it without opening
     * the floodgates: the 1 s adaptive tick drains
     * periodically, and entries parked over
     * AGED_ADMIT_MS admit as a trickle of at most
     * AGED_ADMIT_PER_DRAIN per drain (priority order,
     * stale still dropped, bypass unchanged). Cache
     * cap/eviction still bound total bytes; aged
     * admits are counted so scans see the floor
     * working instead of a silent stall. */
    /* BUILD 9.117: 60 s -> 20 s, 4/drain (Sandness
     * stall). BUILD 9.118 (Firestorm comparison):
     * that trickle became a turnstile -- far/unseen
     * parked work aged-admitted 4/s on the 1 s tick
     * straight through the latch, refilling what the
     * evictor just freed. Aged admission is now the
     * anti-deadlock floor for near work only:
     * bucket 0/1 or selected, 1 per drain, parked
     * >=60 s, estimate below cap+32 MiB. Far/unseen
     * never age-admit; they stay parked while
     * latched/pressured and leave by admission when
     * the estimate falls or by stale-demand drop
     * (holders re-request if drawn again). */
    public static final long AGED_ADMIT_MS = 60_000L;
    public static final int AGED_ADMIT_PER_DRAIN = 1;
    public static boolean agedAdmit(long parkedAgeMs,
            int agedAdmittedThisDrain) {
        return parkedAgeMs >= AGED_ADMIT_MS
                && agedAdmittedThisDrain
                        < AGED_ADMIT_PER_DRAIN;
    }
    public static boolean agedAdmit(long parkedAgeMs,
            int agedAdmittedThisDrain, int bucket,
            boolean selected, long estimatedBytes,
            long capBytes) {
        return agedAdmit(parkedAgeMs,
                        agedAdmittedThisDrain)
                && (selected || bucket == 0 || bucket == 1)
                && capBytes > 0L
                && estimatedBytes < capBytes
                        + 32L * 1024L * 1024L;
    }
    private boolean agedAdmitNow(DeferredFetch d,
            long nowMs, int agedAdmittedThisDrain) {
        DrawableTextureParams params =
                d.request.getParams$app_debug();
        int liveBucket = TexturePriorityHints.bucketFor(
                params.getUuid());
        /* BUILD 9.120: closest of live / parked bucket
         * (hint expiry must not demote aged near work
         * to unseen; see DeferredFetch.parkedBucket). */
        int bucket = liveBucket < 0 ? d.parkedBucket
                : (d.parkedBucket < 0 ? liveBucket
                        : Math.min(liveBucket,
                                d.parkedBucket));
        return agedAdmit(nowMs - d.parkedAtMs,
                agedAdmittedThisDrain,
                bucket,
                TexturePriorityHints.isSelected(
                        params.getUuid()),
                TextureCache.estimatedCacheBytes(),
                TextureCache.diskCapBytes());
    }
    public final long deferredOldestAgeMs() {
        long now = System.currentTimeMillis();
        long oldest = 0L;
        synchronized (this.deferredLock) {
            for (DeferredFetch d : this.deferredFetches) {
                oldest = Math.max(oldest,
                        now - d.parkedAtMs);
            }
        }
        return oldest;
    }

    /* BUILD 9.112 admission seam. bypassClass =
     * Baked/Sculpt/selected (user-intent textures never
     * grey behind the hard cap); closeBucket admits to
     * a hard ceiling of cap+32 MiB; everything else
     * defers while latched at/over the estimate cap.
     * Cache hits never reach this (RequestResource
     * serves them before any fetch starts). */
    public static boolean admitFetch(boolean latched,
            long estimatedBytes, long capBytes,
            boolean bypassClass, boolean closeBucket) {
        return admitFetch(latched, estimatedBytes, capBytes,
                bypassClass, closeBucket ? 0 : 1, false);
    }
    /* BUILD 9.113 admission under pressure (desk C):
     * latched rows identical to 9.112. Unlatched but
     * in the pressure dwell, far (bucket 2) and unseen
     * (-1) Prim defer while the estimate is at/above
     * the emergency target (0.90xcap); bypass
     * (selected/baked/sculpt), close (0) and medium
     * (1) always admit. Drain re-checks per entry, so
     * parked far work admits in priority order as the
     * estimate falls or pressure expires. Commits are
     * never blocked; cache hits never reach this. */
    public static boolean admitFetch(boolean latched,
            long estimatedBytes, long capBytes,
            boolean bypassClass, int bucket,
            boolean pressure) {
        if (bypassClass) return true;
        /* BUILD 9.118 pressure bands (brakes released
         * during refill): while pressured, far/unseen
         * defer from 0.85xcap and medium from
         * 0.95xcap, latched or not; close always
         * admits (selected/baked/sculpt are bypass).
         * Was far/unseen only, from 0.90, unlatched
         * only -- refill crossed the band unsqueezed. */
        if (pressure && capBytes > 0L) {
            if ((bucket == 2 || bucket < 0)
                    && estimatedBytes >= (long) (capBytes
                            * TextureDiskCacheEvictor
                                    .TARGET_FRACTION)) {
                return false;
            }
            if (bucket == 1 && estimatedBytes
                    >= (long) (capBytes * 0.95)) {
                return false;
            }
        }
        if (latched) {
            if (estimatedBytes < capBytes) return true;
            return bucket == 0 && estimatedBytes
                    < capBytes + 32L * 1024L * 1024L;
        }
        return true;
    }

    private boolean admitFetchNow(TextureFetchRequest req) {
        DrawableTextureParams params =
                req.getParams$app_debug();
        boolean bypass = params.getTextureClass()
                        == TextureClass.Baked
                || params.getTextureClass()
                        == TextureClass.Sculpt
                || TexturePriorityHints.isSelected(
                        params.getUuid());
        /* BUILD 9.113 (desk D): baked/sculpt jp2 stems
         * register for eviction-tier protection at
         * admit (class-free filename). */
        if (params.getTextureClass() == TextureClass.Baked
                || params.getTextureClass()
                        == TextureClass.Sculpt) {
            TexturePriorityHints.noteProtectedClass(
                    params.getUuid());
        }
        int bucket = TexturePriorityHints.bucketFor(
                params.getUuid());
        return admitFetch(TextureCache.emergencyLatched(),
                TextureCache.estimatedCacheBytes(),
                TextureCache.diskCapBytes(),
                bypass, bucket,
                TextureCache.cachePressureActive());
    }

    /* BUILD 9.119 fetch-flood bound (ElvenMyst scan:
     * compressed pending 1175, httpPoolActive 104 /
     * queued 1141 against effective cap 32, deferred
     * 0, 217 threads). Admission previously checked
     * only cache latch/pressure, so a login/crowd
     * burst submitted everything to the pool at once;
     * the pool had been constructed at the raw user
     * cap (128) and shrinking it cannot stop already
     * running fetches. Firestorm gates HTTP texture
     * work on a semaphore (non-pipelined high water
     * 40, low 20) and releases waiters in priority
     * order (lltexturefetch.cpp acquireHttpSemaphore
     * / releaseHttpWaiters); Phoenix OkHttp calls are
     * synchronous per thread (no pipelining), so the
     * mobile high water is 32. In-system HTTP work
     * (active+queued) is bounded at 4x the effective
     * cap; beyond that medium/far/unseen park in the
     * existing deferred queue, whose drain sorts by
     * LIVE priority and drops stale demand, instead
     * of freezing priority in the pool heap. Bypass
     * (selected/baked/sculpt) and close bucket 0
     * always admit: near-crowd textures are never
     * parked behind far bulk. Drain refills on every
     * completion and the 1 s tick. */
    public static final int MAX_HTTP_CONCURRENCY = 32;
    public static int fetchInSystemBound(int effective) {
        return Math.max(MAX_HTTP_CONCURRENCY,
                Math.max(1, effective) * 4);
    }
    public static boolean admitWithinBound(
            boolean bypass, int bucket,
            int inSystem, int bound) {
        return bypass || bucket == 0 || inSystem < bound;
    }
    private boolean bypassClass(TextureFetchRequest req) {
        DrawableTextureParams params =
                req.getParams$app_debug();
        return params.getTextureClass()
                        == TextureClass.Baked
                || params.getTextureClass()
                        == TextureClass.Sculpt
                || TexturePriorityHints.isSelected(
                        params.getUuid());
    }
    private int httpInSystem() {
        int active = httpPoolActive();
        int queued = httpPoolQueued();
        if (active < 0 || queued < 0) return 0;
        return active + queued;
    }
    private boolean admitWithinBoundNow(
            TextureFetchRequest req) {
        int effective = this.downloadExecutor
                .maxConcurrentTasks();
        return admitWithinBound(bypassClass(req),
                TexturePriorityHints.bucketFor(
                        req.getParams$app_debug()
                                .getUuid()),
                httpInSystem(),
                fetchInSystemBound(effective));
    }

    /* BUILD 9.120 fetch-stall floor (scans _40/_41:
     * 7 parked 58 s at 101 FPS pool idle; ElvenMyst
     * 1076 parked, httpPoolActive/Queued 0,
     * in-system 0, aged-admitted 0, cache pinned at
     * the scaled cap, latch on). Convicted
     * interaction, not the 9.119 in-system bound
     * (boundParked 20, in-system 0 of bound 32):
     * (1) a full cache is the steady state, but the
     * latch clears only at <=0.90xcap while the
     * evictor's only-copy floor stopped at cap, so
     * the latch could never clear once full;
     * (2) latched admission denies bucket 1/2/unseen
     * at estimate >= cap outright; (3) the aged
     * floor is near-only and its 60 s threshold
     * equals the hint TTL, so parked buckets decayed
     * to unseen before ageing (parkedBucket above).
     * Firestorm has no cache-full admission gate:
     * purge LRU to 0.80 (TEXTURE_CACHE_PURGE_AMOUNT
     * 0.20, lltexturecache.cpp purgeTextures) and
     * the HTTP semaphore alone bounds concurrency,
     * waiters released in priority order
     * (lltexturefetch.cpp releaseHttpWaiters).
     * Phoenix form: admission may defer bulk, but
     * never to zero while work is pending and the
     * pool has idle slots -- the drain (1 s tick,
     * completion, backpressure) fills the pool to
     * the effective cap in live priority order,
     * whatever the latch/pressure/bucket state.
     * Throughput stays bounded by the effective cap
     * and the 9.119 in-system bound; cache bytes
     * stay bounded by cap + eviction (9.120 evictor
     * purge floor). Stale demand still drops first. */
    public static int stallFloorSlots(int inSystem,
            int effectiveCap) {
        int cap = Math.max(1, Math.min(effectiveCap,
                MAX_HTTP_CONCURRENCY));
        return Math.max(0, cap - Math.max(0, inSystem));
    }
    public static boolean stallFloorAdmit(int inSystem,
            int effectiveCap) {
        return stallFloorSlots(inSystem, effectiveCap) > 0;
    }
    /* New-request form: only when nothing is parked
     * (a new far texture must not jump parked near
     * work; the drain owns priority order then). */
    private boolean stallFloorNow(boolean http) {
        if (deferredFetchCount() > 0) return false;
        int effective = this.downloadExecutor
                .maxConcurrentTasks();
        boolean ok = http
                ? stallFloorAdmit(httpInSystem(), effective)
                : stallFloorAdmit(
                        this.downloadExecutor.activeCount()
                                + this.downloadExecutor
                                        .waitingCount(),
                        effective);
        if (ok) {
            this.stallFloorAdmittedTotal
                    .incrementAndGet();
        }
        return ok;
    }

    private void parkDeferred(TextureFetchRequest req,
            boolean http, boolean boundPark) {
        if (boundPark) {
            this.boundParkedTotal.incrementAndGet();
        }
        synchronized (this.deferredLock) {
            for (DeferredFetch d : this.deferredFetches) {
                if (d.request == req) {
                    return;
                }
            }
            this.deferredFetches.add(new DeferredFetch(
                    req, http, ++this.deferredSequence));
        }
        this.deferredParkedTotal.incrementAndGet();
    }

    private void parkDeferred(TextureFetchRequest req,
            boolean http) {
        parkDeferred(req, http, false);
    }

    private void removeDeferred(TextureFetchRequest req) {
        synchronized (this.deferredLock) {
            Iterator<DeferredFetch> it =
                    this.deferredFetches.iterator();
            while (it.hasNext()) {
                if (it.next().request == req) {
                    it.remove();
                }
            }
        }
    }

    public final int deferredFetchCount() {
        synchronized (this.deferredLock) {
            return this.deferredFetches.size();
        }
    }

    /* BUILD 9.112: drain deferred admission in
     * priority-then-sequence order, re-checking
     * admitFetch per entry (estimate/latch/selection
     * may have moved since parking; a mid-drain
     * estimate re-crossing stops non-bypass admits).
     * Stale prim demand completes null via the existing
     * stale path (no cooldown). Called on latch
     * transition / pass end, backpressure recompute,
     * and fetch completion. Re-entrancy-guarded: a
     * stale completion inside the drain calls back
     * through applyDownloadBackpressure. */
    public final void drainDeferred() {
        if (!this.deferredDraining.compareAndSet(
                false, true)) {
            return;
        }
        try {
            while (true) {
                ArrayList<DeferredFetch> snapshot;
                synchronized (this.deferredLock) {
                    if (this.deferredFetches.isEmpty()) {
                        return;
                    }
                    snapshot = new ArrayList<>(
                            this.deferredFetches);
                }
                /* Cheap pre-scan: nothing stale or
                 * admissible -> leave the queue parked
                 * without sorting on every completion. */
                boolean anyActionable = false;
                long drainNowMs =
                        System.currentTimeMillis();
                /* BUILD 9.120: idle pool slots make the
                 * queue actionable by themselves. */
                int floorBudget = stallFloorSlots(
                        httpInSystem(),
                        this.downloadExecutor
                                .maxConcurrentTasks());
                for (DeferredFetch d : snapshot) {
                    if (d.request.isStaleDemand()
                            || (admitFetchNow(d.request)
                                && (!d.http
                                    || admitWithinBoundNow(
                                            d.request)))
                            || agedAdmitNow(d, drainNowMs,
                                    0)
                            || floorBudget > 0) {
                        anyActionable = true;
                        break;
                    }
                }
                if (!anyActionable) {
                    return;
                }
                java.util.Collections.sort(snapshot,
                        new java.util.Comparator<DeferredFetch>() {
                    @Override
                    public int compare(DeferredFetch a,
                            DeferredFetch b) {
                        int pa = a.request.getPriority();
                        int pb = b.request.getPriority();
                        if (pa != pb) return pa < pb ? -1 : 1;
                        return a.sequence < b.sequence ? -1
                                : (a.sequence == b.sequence
                                        ? 0 : 1);
                    }
                });
                boolean progressed = false;
                int agedAdmitted = 0;
                for (DeferredFetch d : snapshot) {
                    boolean stale = d.request.isStaleDemand();
                    boolean aged = !stale
                            && agedAdmitNow(d, drainNowMs,
                                    agedAdmitted);
                    boolean admitted = stale || aged
                            || admitFetchNow(d.request);
                    /* BUILD 9.120 stall floor: fill idle
                     * pool slots in priority order even
                     * when latch/pressure denies every
                     * bucket. HTTP re-checks live
                     * in-system (normal admits above may
                     * have filled the pool); UDP spends
                     * the shared floor budget. */
                    boolean floor = false;
                    if (!admitted && floorBudget > 0
                            && (!d.http || stallFloorAdmit(
                                    httpInSystem(),
                                    this.downloadExecutor
                                            .maxConcurrentTasks()))) {
                        floor = true;
                        admitted = true;
                    }
                    if (!admitted) {
                        continue;
                    }
                    /* BUILD 9.119: drain refills only to
                     * the in-system bound (aged near
                     * trickle exempt, 1/drain). BUILD
                     * 9.120: stall floor is inside the
                     * bound by construction (in-system
                     * below effective <= bound). */
                    if (!stale && !aged && !floor && d.http
                            && !admitWithinBoundNow(
                                    d.request)) {
                        continue;
                    }
                    if (floor) {
                        floorBudget--;
                        this.stallFloorAdmittedTotal
                                .incrementAndGet();
                    }
                    if (aged && !admitFetchNow(d.request)) {
                        agedAdmitted++;
                        this.deferredAgedAdmittedTotal
                                .incrementAndGet();
                    }
                    synchronized (this.deferredLock) {
                        if (!this.deferredFetches.remove(d)) {
                            continue;
                        }
                    }
                    progressed = true;
                    if (stale) {
                        this.deferredStaleDropped
                                .incrementAndGet();
                        d.request.onStaleDemand();
                    } else {
                        this.deferredAdmittedTotal
                                .incrementAndGet();
                        if (d.http) {
                            submitHttpFetch(d.request);
                        } else {
                            this.downloadExecutor
                                    .queueRequest(d.request);
                        }
                    }
                }
                if (!progressed) {
                    return;
                }
            }
        } finally {
            this.deferredDraining.set(false);
        }
    }

    private void submitHttpFetch(TextureFetchRequest req) {
        try {
            req.fetchTask = HTTPFetchExecutor.INSTANCE
                    .getInstance().submit(req);
        } catch (Throwable t) {
            /* BUILD 9.105: submit escape stranded the
             * requestMap entry + holders. */
            Debug.Warning(t);
            req.completeRequest((File) null);
        }
    }

    /* BUILD 9.112: UDP fetch start parks the same way
     * instead of holding a downloadExecutor slot. */
    private void queueUdpOrDefer(TextureFetchRequest req) {
        if (admitFetchNow(req) || stallFloorNow(false)) {
            this.downloadExecutor.queueRequest(req);
        } else {
            parkDeferred(req, false);
        }
    }

    /* JADX INFO: compiled from: TextureCompressedCache.kt */
    @Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\b\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u00052\u00020\u00062\u00020\u0007B3\u0012\u0006\u0010\b\u001a\u00020\u0002\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\n\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\u0002\u0010\u000eJ\u0010\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u0012H\u0016J\b\u0010\u001c\u001a\u00020\u001aH\u0016J\u0012\u0010\u001d\u001a\u00020\u001a2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010\u001f\u001a\u00020\u001aH\u0016J\b\u0010 \u001a\u00020\u001aH\u0016J\b\u0010!\u001a\u00020\u001aH\u0016R\u000e\u0010\u000b\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u00020\u00168VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0017\u0010\u0018¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache$TextureFetchRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Ljava/io/File;", "Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest$TextureFetchCompleteListener;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/utils/HasPriority;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "compressedFile", "fetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "(Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache;Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;)V", "fetchAttempted", "", "fetchRequest", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;", "fetchTask", "Ljava/util/concurrent/Future;", "priority", "", "getPriority", "()I", "OnTextureFetchComplete", "", "request", "cancelRequest", "completeRequest", "result", "execute", "run", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class TextureFetchRequest extends ResourceRequest<DrawableTextureParams, File> implements Startable, SLTextureFetchRequest.TextureFetchCompleteListener, Runnable, HasPriority {
        private final File compressedFile;
        private volatile boolean fetchAttempted;
        /* BUILD 9.107 F3: stale-expiry completion must
         * not cooldown the redraw re-fetch. */
        private volatile boolean staleExpired;
        /* BUILD 9.99: refresh epoch at request creation; a
         * fetch that started before a manual refresh must
         * not commit its pre-refresh .jp2 after the refresh
         * deleted it, nor cooldown the refresh re-fetch. */
        private final long fetchEpoch;
        private volatile SLTextureFetchRequest fetchRequest;
        private volatile Future<?> fetchTask;
        /* BUILD 9.112: new-bytes delta of the HTTP jp2
         * commit (rename-over a pre-existing entry is
         * not new inflow); -1 = no HTTP commit measured
         * (UDP completions count full length, erring
         * toward earlier latch). */
        private volatile long committedDeltaBytes = -1L;
        private final SLTextureFetcher fetcher;
        final /* synthetic */ TextureCompressedCache this$0;

        /* JADX INFO: compiled from: TextureCompressedCache.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[TextureClass.values().length];
                try {
                    iArr[TextureClass.Baked.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[TextureClass.Sculpt.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TextureFetchRequest(TextureCompressedCache this$0, DrawableTextureParams params, ResourceManager<DrawableTextureParams, File> manager, File compressedFile, SLTextureFetcher fetcher) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            Intrinsics.checkNotNullParameter(compressedFile, "compressedFile");
            this.this$0 = this$0;
            this.compressedFile = compressedFile;
            this.fetcher = fetcher;
            this.fetchEpoch = TextureCache.refreshEpoch(
                    params.getUuid());
        }

        @Override // com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetchRequest.TextureFetchCompleteListener
        public void OnTextureFetchComplete(SLTextureFetchRequest request) {
            Intrinsics.checkNotNullParameter(request, "request");
            completeRequest(request.outputFile);
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            SLTextureFetchRequest sLTextureFetchRequest;
            SLTextureFetcher sLTextureFetcher;
            Future<?> future;
            Debug.Printf("TextureFetchRequest: cancelled (%s)", getParams$app_debug().getUuid().toString());
            synchronized (this) {
                sLTextureFetchRequest = this.fetchRequest;
                sLTextureFetcher = this.fetcher;
                future = this.fetchTask;
                Unit unit = Unit.INSTANCE;
            }
            if (sLTextureFetcher != null && sLTextureFetchRequest != null) {
                sLTextureFetcher.CancelFetch(sLTextureFetchRequest);
            }
            if (future != null) {
                future.cancel(true);
            }
            this.this$0.removeDeferred(this);
            this.this$0.downloadExecutor.cancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void completeRequest(File result) {
            /* BUILD 9.99: never deliver an unusable entry as
             * success (zero-byte / error-page / torn commit
             * from any producer); evict it and fail so the
             * holder re-requests and re-fetches. */
            if (result != null && result.exists()
                    && !TextureCache.isUsableCompressedFile(result)) {
                TextureCache.deleteQuietly(result,
                        "unusable-compressed");
                result = null;
            }
            if (result == null || !result.exists()) {
                /* A pre-refresh completion must not cooldown
                 * the refresh's own re-fetch. */
                if (!this.staleExpired
                        && TextureCache.refreshEpoch(
                        getParams$app_debug().getUuid())
                        == this.fetchEpoch) {
                    this.this$0.recordFailure(
                            getParams$app_debug().getUuid(),
                            this.fetchAttempted);
                }
            } else {
                this.this$0.fetchCooldownUntil.remove(getParams$app_debug().getUuid().toString());
                this.this$0.fetchFailureStreak.remove(getParams$app_debug().getUuid().toString());
                this.this$0.settledFailed.remove(getParams$app_debug().getUuid().toString());
                TextureCache.touchCacheFile(result);
                /* BUILD 9.113 (desk D): refetch-after-
                 * evict counter (commit itself untouched,
                 * never blocked). */
                TextureCache.noteJp2Commit(
                        getParams$app_debug().getUuid());
                TextureCache.INSTANCE.getInstance()
                        .maybeEvictDiskCache(false,
                                this.committedDeltaBytes >= 0L
                                        ? this.committedDeltaBytes
                                        : result.length());
            }
            this.this$0.downloadExecutor.completeRequest(this);
            this.this$0.applyDownloadBackpressure();
            super.completeRequest(result);
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            /* BUILD 9.112: fetch-start admission. Parked
             * requests stay in the requestMap (holders
             * joined, cancel/stale still reach them) and
             * drain on latch clear / pass end /
             * completion. */
            if (!this.this$0.admitFetchNow(this)
                    && !this.this$0.stallFloorNow(true)) {
                this.this$0.parkDeferred(this, true);
            } else if (!this.this$0
                    .admitWithinBoundNow(this)) {
                /* BUILD 9.119: bound park, not pool
                 * flood; drain releases by live
                 * priority / stale-drops. */
                this.this$0.parkDeferred(this, true, true);
            } else {
                this.this$0.submitHttpFetch(this);
            }
        }

        /* BUILD 9.105: StartingExecutor start() throw
         * (BeginFetch) completes the ordinary failure and
         * releases the download slot (completeRequest). */
        @Override
        public void onStartFailed(Throwable t) {
            Debug.Warning(t);
            completeRequest((File) null);
        }

        @Override
        public boolean isStaleDemand() {
            DrawableTextureParams params = getParams$app_debug();
            return params.getTextureClass()
                    == com.lumiyaviewer.lumiya.render.tex
                            .TextureClass.Prim
                    && TexturePriorityHints.staleDemandFor(
                            params.getUuid(),
                            startedAtMs > 0L
                                    ? System.currentTimeMillis()
                                            - startedAtMs
                                    : 0L,
                            false);
        }

        @Override
        public void onStaleDemand() {
            this.staleExpired = true;
            completeRequest((File) null);
        }

        @Override // com.lumiyaviewer.lumiya.utils.HasPriority
        public int getPriority() {
            switch (WhenMappings.$EnumSwitchMapping$0[getParams$app_debug().getTextureClass().ordinal()]) {
                case 1:
                    return 1;
                case 2:
                    return 0;
                default:
                    /* BUILD 9.106: Prim priority from the
                     * visible-distance/selected hint
                     * (was a flat bucket for everything). */
                    if (getParams$app_debug().getTextureClass()
                            == TextureClass.Prim) {
                        return TexturePriorityHints.primPriority(
                                getParams$app_debug().getUuid());
                    }
                    return 3;
            }
        }

        /* JADX WARN: Code duplicated, block: B:135:0x0237 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:140:0x0259 A[SYNTHETIC] */
        /* JADX WARN: Code duplicated, block: B:83:0x0221  */
        /* JADX WARN: Code duplicated, block: B:85:0x0229  */
        /* JADX WARN: Code duplicated, block: B:91:0x023d  */
        /* JADX WARN: Unreachable blocks removed: 2, instructions: 4 */
        @Override // java.lang.Runnable
        public void run() {
            /* BUILD 9.105: catch-all completion. run() caught
             * IOException per attempt but any other escape
             * (null body check, OkHttp runtime, cap getter,
             * commit path, OOM) was captured in a Future
             * nobody reads: requestMap entry, download slot
             * and every joined holder stranded forever.
             * Mirror decode/load run(): complete null. */
            try {
                runFetch();
            } catch (Throwable t) {
                Debug.Warning(t);
                try {
                    completeRequest((File) null);
                } catch (Throwable ignored) {
                }
            }
        }

        private void runFetch() {
            int sampleToken9136 = com.lumiyaviewer.lumiya
                    .render.Perf9136.begin(
                    com.lumiyaviewer.lumiya.render.Perf9136
                            .CAT_TEXTURE_FETCH);
            try {
                runFetchBody9136();
            } finally {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .end(sampleToken9136);
            }
        }

        private void runFetchBody9136() {
            SLTextureFetcher currentFetcher = this.fetcher;
            if (currentFetcher == null) {
                completeRequest((File) null);
                return;
            }
            String capURL = currentFetcher.getCapURL();
            String appearanceService =
                    currentFetcher.getAgentAppearanceService();
            DrawableTextureParams params = getParams$app_debug();
            ArrayList<URL> httpUrls = new ArrayList<>(2);
            UUID avatarUUID = params.getAvatarUUID();
            AvatarTextureFaceIndex faceIndex =
                    params.getAvatarFaceIndex();
            if (appearanceService != null && avatarUUID != null
                    && faceIndex != null) {
                String serviceBase = KtTextDefaults
                        .endsWith$default(appearanceService, "/",
                                false, 2, (Object) null)
                        ? appearanceService
                        : appearanceService + '/';
                try {
                    httpUrls.add(new URL(serviceBase + "texture/"
                            + avatarUUID + '/'
                            + faceIndex.getBakedTextureName() + '/'
                            + params.getUuid()));
                } catch (MalformedURLException e) {
                    Debug.Warning(e);
                }
            }
            if (capURL != null) {
                try {
                    httpUrls.add(new URL(capURL
                            + "/?texture_id=" + params.getUuid()));
                } catch (MalformedURLException e2) {
                    Debug.Warning(e2);
                }
            }
            if (httpUrls.isEmpty()) {
                this.this$0.queueUdpOrDefer(this);
                return;
            }
            this.fetchAttempted = true;
            /* BUILD 9.99: unique .part per request. The shared
             * fixed ".part" let concurrent requests for one
             * UUID under different params (and the UDP path,
             * same name) interleave writes and commit the
             * mixture as a plausible-header corrupt .jp2. */
            File partFile = new File(
                    this.compressedFile.getAbsolutePath() + ".part-"
                            + TextureCache.uniqueTmpSuffix());
            File tempOutputDir = partFile.getParentFile();
            if (tempOutputDir != null) {
                tempOutputDir.mkdirs();
            }
            for (URL url : httpUrls) {
                for (int attempt = 0; attempt < 2; attempt++) {
                    if (Thread.currentThread().isInterrupted()) {
                        break;
                    }
                    Debug.Log("TextureFetchRequest: Fetching texture "
                            + params.getUuid() + ", url = " + url);
                    try {
                        OkHttpClient okHttpClient =
                                SLHTTPSConnection.INSTANCE
                                        .getOkHttpClient();
                        Response response = okHttpClient.newCall(
                                new Request.Builder().url(url)
                                        .header(HttpHeaders.ACCEPT,
                                                "image/x-j2c")
                                        .build()).execute();
                        try {
                            if (!response.isSuccessful()) {
                                throw new IOException(
                                        "Response code "
                                                + response.code());
                            }
                            ResponseBody body = response.body();
                            Intrinsics.checkNotNull(body);
                            long contentLength = body.contentLength();
                            InputStream input = body.byteStream();
                            BufferedOutputStream output =
                                    new BufferedOutputStream(
                                            new FileOutputStream(
                                                    partFile));
                            try {
                                ByteStreams.copy(input, output);
                            } finally {
                                output.close();
                            }
                            /* BUILD 9.109: part-reject split
                             * into sub-reasons (invalid /
                             * epoch / rename / io) -- one
                             * reason covered four events and
                             * full-size bodies were thrown
                             * away unattributably (cache
                             * desk C5). Counters ride
                             * cacheDeleteReasons in the
                             * dev scan. */
                            /* BUILD 9.99: validate before commit.
                             * A 200 error page, an empty body, or
                             * a truncated chunked body used to be
                             * renamed into the cache as-is and
                             * served on every later request. */
                            if (partFile.length() <= 0
                                    || (contentLength > 0
                                        && partFile.length()
                                                != contentLength)
                                    || !TextureCache.isPlausibleJpeg2000(partFile)) {
                                Debug.Log("TextureFetchRequest: "
                                        + "rejecting unusable "
                                        + "texture body for "
                                        + params.getUuid());
                                TextureCache.deleteQuietly(partFile, "part-reject-invalid");
                                continue;
                            }
                        } finally {
                            response.close();
                        }
                        if (TextureCache.refreshEpoch(
                                params.getUuid()) != this.fetchEpoch) {
                            /* Refresh deleted the entry while
                             * this fetch ran; do not resurrect
                             * the pre-refresh .jp2. */
                            TextureCache.deleteQuietly(partFile, "part-reject-epoch");
                            completeRequest((File) null);
                            return;
                        }
                        boolean committed;
                        synchronized (this.this$0.lock) {
                            long priorLength = this.compressedFile
                                    .exists()
                                    ? this.compressedFile.length()
                                    : 0L;
                            committed = partFile.renameTo(
                                    this.compressedFile);
                            if (committed) {
                                this.committedDeltaBytes = Math.max(
                                        0L, this.compressedFile
                                                .length()
                                                - priorLength);
                            }
                        }
                        if (committed) {
                            completeRequest(this.compressedFile);
                            return;
                        }
                        Debug.Log("TextureFetchRequest: cannot "
                                + "commit texture cache file "
                                + this.compressedFile);
                        TextureCache.deleteQuietly(partFile, "part-reject-rename");
                    } catch (IOException e) {
                        Debug.Warning(e);
                        TextureCache.deleteQuietly(partFile, "part-reject-io");
                        /* A full disk is one cause; recycle
                         * oldest entries so the retry / UDP
                         * fallback has room. */
                        TextureCache.INSTANCE.getInstance()
                                .maybeEvictDiskCache(false);
                    }
                }
                if (Thread.currentThread().isInterrupted()) {
                    break;
                }
            }
            Future<?> future = this.fetchTask;
            if (!(future != null && future.isCancelled())) {
                Debug.Log("TextureFetchRequest: HTTP fetch "
                        + "unsuccessful. Trying UDP.");
                this.this$0.queueUdpOrDefer(this);
            } else {
                /* BUILD 9.105: cancelled outside holder
                 * cleanup neither queued UDP nor completed;
                 * complete null (once-only; a cancelRequest
                 * race cannot double-deliver). */
                completeRequest((File) null);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.executors.Startable
        public void start() {
            SLTextureFetchRequest sLTextureFetchRequest;
            SLTextureFetcher currentFetcher = this.fetcher;
            if (currentFetcher == null) {
                TextureFetchRequest $this$start_u24lambda_u243 = this;
                $this$start_u24lambda_u243.completeRequest((File) null);
                return;
            }
            DrawableTextureParams params = getParams$app_debug();
            synchronized (this) {
                sLTextureFetchRequest = new SLTextureFetchRequest(params.getUuid(), 0, params.getTextureClass(), params.getAvatarFaceIndex(), params.getAvatarUUID(), this.compressedFile);
                /* BUILD 9.106: wire the visible bucket
                 * (selected = close) into the UDP queue. */
                sLTextureFetchRequest.setVisibleRangeCategory(
                        TexturePriorityHints.isSelected(params.getUuid())
                                ? 0
                                : TexturePriorityHints.bucketFor(
                                        params.getUuid()));
                sLTextureFetchRequest.setOnFetchComplete(this);
                this.fetchRequest = sLTextureFetchRequest;
                Unit unit = Unit.INSTANCE;
            }
            this.fetchAttempted = true;
            try {
                currentFetcher.BeginFetch(sLTextureFetchRequest);
            } catch (Throwable t) {
                /* BUILD 9.105: see onStartFailed; completing
                 * here also covers direct start() callers. */
                Debug.Warning(t);
                completeRequest((File) null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public ResourceRequest<DrawableTextureParams, File> CreateNewRequest(DrawableTextureParams params, ResourceManager<DrawableTextureParams, File> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new TextureFetchRequest(this, params, manager, TextureCache.INSTANCE.getInstance().getTextureCompressedFile(params), this.fetcher);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceManager
    public void RequestResource(DrawableTextureParams params, ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        File oldFile = TextureCache.INSTANCE.getInstance().getTextureCompressedFileOld(params);
        File newFile = TextureCache.INSTANCE.getInstance().getTextureCompressedFile(params);
        /* BUILD 9.99: validate before serving, sharded path
         * first. Existence alone used to be enough, and the
         * legacy path shadowed the sharded one, so a
         * zero-byte / error-page / torn legacy entry was
         * served forever and hid any good sharded entry.
         * Unusable entries are deleted here so this request
         * re-fetches instead of failing on poison. */
        File existingFile = null;
        synchronized (this.lock) {
            if (TextureCache.isUsableCompressedFile(newFile)) {
                existingFile = newFile;
            } else {
                if (newFile.exists()) {
                    TextureCache.deleteQuietly(newFile,
                            "unusable-compressed");
                }
                if (TextureCache.isUsableCompressedFile(oldFile)) {
                    existingFile = oldFile;
                } else if (oldFile.exists()) {
                    TextureCache.deleteQuietly(oldFile,
                            "unusable-compressed");
                }
            }
        }
        if (existingFile != null) {
            TextureCache.touchCacheFile(existingFile);
            consumer.OnResourceReady(existingFile, false);
            return;
        }
        Long settledUntil = this.settledFailed.get(params.getUuid().toString());
        if (settledUntil != null) {
            if (System.currentTimeMillis() < settledUntil.longValue()) {
                consumer.OnResourceReady(null, false);
                return;
            }
            this.settledFailed.remove(params.getUuid().toString());
        }
        Long cooldownUntil = this.fetchCooldownUntil.get(params.getUuid().toString());
        if (cooldownUntil != null) {
            if (System.currentTimeMillis() < cooldownUntil.longValue()) {
                consumer.OnResourceReady(null, false);
                return;
            }
            this.fetchCooldownUntil.remove(params.getUuid().toString());
        }
        super.RequestResource(params, consumer);
    }

    /* BUILD 9.99: shared failure bookkeeping (10 s cooldown;
     * settled-failure 60 s after 3 counted failures).
     * In-memory only and cleared on session change, so it
     * can never stick across logins. */
    private void recordFailure(java.util.UUID uuid,
            boolean countStreak) {
        String key = uuid.toString();
        this.fetchCooldownUntil.put(key, Long.valueOf(
                System.currentTimeMillis()
                        + MinimapFragment.MAP_LOAD_TIMEOUT_MS));
        if (countStreak) {
            Integer num = this.fetchFailureStreak.get(key);
            int streak = (num == null ? 0 : num.intValue()) + 1;
            this.fetchFailureStreak.put(key,
                    Integer.valueOf(streak));
            if (streak >= 3) {
                this.settledFailed.put(key, Long.valueOf(
                        System.currentTimeMillis() + 60000));
                Debug.Printf("TextureCompressedCache: %s "
                        + "settled-failed after %d failures",
                        key, Integer.valueOf(streak));
            }
        }
    }

    /* BUILD 9.99: a decode failure of a freshly fetched
     * entry feeds the same cooldown as a fetch failure, so
     * evict-and-refetch self-heal cannot hammer the network
     * on a genuinely bad asset. */
    public final void noteDecodeFailure(java.util.UUID uuid) {
        if (uuid != null) {
            recordFailure(uuid, true);
        }
    }

    /* BUILD 39 (release line): drop the fetch-failure bookkeeping for one
       texture so a manual texture refresh re-fetches it immediately instead
       of being suppressed by a cooldown / settled-failure window. */
    public final void clearFetchState(java.util.UUID uuid) {
        if (uuid == null) {
            return;
        }
        String key = uuid.toString();
        this.fetchCooldownUntil.remove(key);
        this.fetchFailureStreak.remove(key);
        this.settledFailed.remove(key);
    }

    /* BUILD 9.75: texture-cache clear drops all fetch
       failure bookkeeping so cleared textures refetch. */
    public final void clearAllFetchState() {
        this.fetchCooldownUntil.clear();
        this.fetchFailureStreak.clear();
        this.settledFailed.clear();
    }

    public final void setFetcher(SLTextureFetcher textureFetcher) {
        if (textureFetcher != null && textureFetcher != this.fetcher) {
            this.fetchCooldownUntil.clear();
            this.fetchFailureStreak.clear();
            this.settledFailed.clear();
        }
        this.fetcher = textureFetcher;
    }

    /* BUILD 9.105 dev-scan diagnostics: fetch failure
     * state for one UUID (read-only). */
    public final String fetchStateFor(java.util.UUID uuid) {
        if (uuid == null) return "uuid=null";
        String key = uuid.toString();
        long now = System.currentTimeMillis();
        Long cd = this.fetchCooldownUntil.get(key);
        Long settled = this.settledFailed.get(key);
        Integer streak = this.fetchFailureStreak.get(key);
        /* BUILD 9.106: per-UUID fields only. Global queue
         * state repeated under every texture read as if
         * every texture had N pending requests; it now
         * prints once via fetchQueueSummary(). */
        return "cooldownRemainingMs="
                + (cd == null ? 0 : Math.max(0, cd - now))
                + " settledRemainingMs="
                + (settled == null ? 0
                        : Math.max(0, settled - now))
                + " failureStreak="
                + (streak == null ? 0 : streak)
                + " priorityBucket="
                + TexturePriorityHints.bucketFor(uuid)
                + " selected="
                + TexturePriorityHints.isSelected(uuid);
    }
    public final String fetchQueueSummary() {
        long now = System.currentTimeMillis();
        return "pending=" + pendingRequestCount()
                + " oldestPendingAgeMs="
                + oldestPendingAgeMs(now)
                + " stuckRecoveries=" + stuckRecoveryCount()
                + " downloadGateWaiting="
                + this.downloadExecutor.waitingCount()
                + " downloadGateActive="
                + this.downloadExecutor.activeCount()
                + " downloadGateStaleExpired="
                + this.downloadExecutor.staleExpiredCount()
                + " downloadCapEffective="
                + this.downloadExecutor.maxConcurrentTasks()
                + " downloadCapUser=" + this.userDownloadCap
                + " httpPoolCore=" + httpPoolCore()
                + " httpPoolMax=" + httpPoolMax()
                + " httpPoolActive=" + httpPoolActive()
                + " httpPoolQueued=" + httpPoolQueued()
                + " emergencyLatched="
                + TextureCache.emergencyLatched()
                + " cachePressureUntilMs="
                + TextureCache.cachePressureUntilMs
                + " cachePressureActive="
                + TextureCache.cachePressureActive()
                + " deferredFetchCount=" + deferredFetchCount()
                + " deferredParkedTotal="
                + this.deferredParkedTotal.get()
                + " deferredAdmittedTotal="
                + this.deferredAdmittedTotal.get()
                + " deferredStaleDropped="
                + this.deferredStaleDropped.get()
                + " deferredAgedAdmittedTotal="
                + this.deferredAgedAdmittedTotal.get()
                + " deferredOldestAgeMs="
                + deferredOldestAgeMs()
                + " httpInSystem=" + httpInSystem()
                + " fetchInSystemBound="
                + fetchInSystemBound(
                        this.downloadExecutor
                                .maxConcurrentTasks())
                + " boundParkedTotal="
                + this.boundParkedTotal.get()
                + " stallFloorAdmittedTotal="
                + this.stallFloorAdmittedTotal.get()
                + " stallFloorSlots="
                + stallFloorSlots(httpInSystem(),
                        this.downloadExecutor
                                .maxConcurrentTasks());
    }
    private static int httpPoolCore() {
        try {
            return HTTPFetchExecutor.INSTANCE.getInstance()
                    .getCorePoolSize();
        } catch (Throwable t) {
            return -1;
        }
    }
    /* BUILD 9.117: HTTP execution visibility. Scan
     * _33 read downloadGateActive=0 as a download
     * stall, but that gate is the UDP path; HTTP
     * fetches run on this pool and its active/queued
     * counts were not printed, so a real HTTP stall
     * and a healthy HTTP drain were indistinguishable
     * in the scan. */
    private static int httpPoolActive() {
        try {
            return HTTPFetchExecutor.INSTANCE.getInstance()
                    .getActiveCount();
        } catch (Throwable t) {
            return -1;
        }
    }
    private static int httpPoolQueued() {
        try {
            return HTTPFetchExecutor.INSTANCE.getInstance()
                    .getQueue().size();
        } catch (Throwable t) {
            return -1;
        }
    }
    private static int httpPoolMax() {
        try {
            return HTTPFetchExecutor.INSTANCE.getInstance()
                    .getMaximumPoolSize();
        } catch (Throwable t) {
            return -1;
        }
    }

    /* BUILD 9.108: download backpressure by decode
     * depth. Downloads at 128 against a handful of
     * decode threads only pile .jp2s into the disk cache
     * (evictor churn) ahead of decode. Squeeze the gate
     * as decode depth grows; selected/sculpt/baked
     * bypass in StartingExecutor. Recomputed on every
     * fetch completion and cap change. */
    public static int effectiveDownloadCap(int userCap,
            int decodeDepth) { return effectiveDownloadCap(userCap, decodeDepth, TextureCache.emergencyLatched(), TextureCache.cachePressureActive(), TextureCache.thermalShedLevel(), TextureCache.estimatedCacheBytes(), TextureCache.diskCapBytes(), TextureCache.churnGuardEnabled()); }
    public static int effectiveDownloadCap(int userCap,
            int decodeDepth, boolean latched) {
        return effectiveDownloadCap(userCap, decodeDepth,
                latched, false);
    }
    /* BUILD 9.113 (desk C): pressure squeeze <=16
     * through refill; latched <=4 wins. Recomputed on
     * pass end / estimate crossing (pressure set) and
     * on fetch completion (pressure expiry) via the
     * existing applyDownloadBackpressure funnel -- no
     * new timer. Selected/sculpt/baked keep priority
     * ahead of bulk in both queues. */
    public static int effectiveDownloadCap(int userCap,
            int decodeDepth, boolean latched,
            boolean pressure) {
        return effectiveDownloadCap(userCap, decodeDepth,
                latched, pressure, 0);
    }
    /* BUILD 9.116 thermal fetch shed: severe floor
     * (>=3) caps inflow at 8, critical (4) at 4 --
     * same shape as the latched/pressure squeezes,
     * selected/baked/sculpt keep bypass priority in
     * the gate. Shed never blocks commits or cache
     * hits; recovery recomputes through the existing
     * applyDownloadBackpressure funnel. */
    public static int effectiveDownloadCap(int userCap,
            int decodeDepth, boolean latched,
            boolean pressure, int thermalShedLevel) {
        return effectiveDownloadCap(userCap, decodeDepth,
                latched, pressure, thermalShedLevel, 0L, 0L);
    }
    /* BUILD 9.118: download cap <=8 while the cache
     * estimate is above 0.90xcap, whatever the latch/
     * pressure state -- refill inflow is bounded by
     * cache headroom, not only by brake state. */
    public static int effectiveDownloadCap(int userCap,
            int decodeDepth, boolean latched,
            boolean pressure, int thermalShedLevel,
            long estimatedBytes, long capBytes) {
        return effectiveDownloadCap(userCap, decodeDepth,
                latched, pressure, thermalShedLevel,
                estimatedBytes, capBytes, false);
    }
    /* BUILD 9.130 churn-guard inflow brake. ElvenMyst
     * 9.129-dev: estimate ~1.79 GB vs 1.61 GB cap,
     * download still squeezed only to 8 while decode
     * pending sat at 1142 (oldest ~95 s) -- inflow
     * outran decode+eviction, pushed the estimate
     * past the protected ceiling, and the evictor
     * deleted live/queued bundles that then
     * refetched (708). Guard ON: materially over cap
     * with a deep decode backlog brakes inflow to 4,
     * past cap+128 MiB to 2. Never zero: the 9.120
     * stall floor still fills the (smaller) pool in
     * live priority order, so selected/close work
     * keeps moving; commits/cache hits unblocked.
     * Guard OFF: exact 9.129 arithmetic. */
    public static int effectiveDownloadCap(int userCap,
            int decodeDepth, boolean latched,
            boolean pressure, int thermalShedLevel,
            long estimatedBytes, long capBytes,
            boolean churnGuard) {
        /* BUILD 9.119: hard concurrency ceiling.
         * User cap 128 constructed a 128-thread pool;
         * Firestorm non-pipelined high water is 40 on
         * desktop, Phoenix sync-OkHttp mobile form 32.
         * Lower user caps still win; squeezes below
         * unchanged. */
        int cap = Math.min(userCap,
                MAX_HTTP_CONCURRENCY);
        /* BUILD 9.120 throughput under pressure:
         * cache-full is steady state (scans _40/_41
         * pinned at the scaled cap, download squeezed
         * to 8 = quarter of the 32 ceiling, Firestorm
         * non-pipelined low water 20). Latched /
         * headroom squeeze is 16 (half ceiling, the
         * pressure value); decode-depth and thermal
         * squeezes below still win. Admission floor
         * + in-system bound + eviction bound bytes. */
        if (capBytes > 0L && estimatedBytes > (long) (
                capBytes * TextureDiskCacheEvictor
                        .EMERGENCY_TARGET_FRACTION)) {
            cap = Math.min(cap, 16);
        }
        /* BUILD 9.117 throughput floor: latched cap
         * 4 -> 8 and decode-depth>128 cap 4 -> 8.
         * Scan _33: admission drained (aged admits
         * 1254) but 270 compressed fetches sat pending,
         * oldest 107 s, behind a 4-16 squeezed cap --
         * admission without execution throughput is
         * grey time. 8 is still a 16x squeeze from the
         * 128 user cap; admission deferral, the cache
         * cap and eviction still bound total bytes.
         * Thermal critical (4) keeps 4: heat wins. */
        if (latched) cap = Math.min(cap, 16);
        else if (pressure) cap = Math.min(cap, 16);
        if (thermalShedLevel >= 4) cap = Math.min(cap, 4);
        else if (thermalShedLevel >= 3) {
            cap = Math.min(cap, 8);
        }
        if (decodeDepth > 128) cap = Math.min(cap, 8);
        else if (decodeDepth > 64) cap = Math.min(cap, 8);
        else if (decodeDepth > 32) cap = Math.min(cap, 16);
        else if (decodeDepth > 16) cap = Math.min(cap, 32);
        if (churnGuard && capBytes > 0L) {
            if (estimatedBytes > capBytes
                    + 128L * 1024L * 1024L) {
                cap = Math.min(cap, 2);
            } else if (decodeDepth > 64
                    && estimatedBytes > capBytes
                            + 64L * 1024L * 1024L) {
                cap = Math.min(cap, 4);
            } else if (decodeDepth > 256
                    && estimatedBytes > capBytes) {
                cap = Math.min(cap, 4);
            }
        }
        return Math.max(1, cap);
    }

    /* BUILD 9.112: resize the HTTP pool (the dominant
     * inflow). 9.111 squeezed only the UDP
     * StartingExecutor gate, so downloadCapEffective
     * 4 was cosmetic for HTTP. Order matters:
     * core <= max at every step. Shrinking does not
     * kill running fetches; excess threads exit after
     * their current fetch (allowCoreThreadTimeOut),
     * queued work drains at squeezed concurrency in
     * priority order. */
    public static void resizeHttpPool(int effective) {
        /* BUILD 9.119: no caller can re-expand the
         * pool past the ceiling (settings touch). */
        int size = Math.max(1, Math.min(effective,
                MAX_HTTP_CONCURRENCY));
        HTTPFetchExecutor pool = HTTPFetchExecutor.INSTANCE
                .getInstance();
        if (size > pool.getMaximumPoolSize()) {
            pool.setMaximumPoolSize(size);
            pool.setCorePoolSize(size);
        } else if (size < pool.getCorePoolSize()
                || size != pool.getMaximumPoolSize()) {
            pool.setCorePoolSize(size);
            pool.setMaximumPoolSize(size);
        }
    }

    public final void applyDownloadBackpressure() {
        int depth;
        try {
            depth = TextureCache.INSTANCE.getInstance()
                    .decodeQueueDepth();
        } catch (Throwable t) {
            return;
        }
        int effective = effectiveDownloadCap(
                this.userDownloadCap, depth);
        if (effective != this.downloadExecutor
                .maxConcurrentTasks()) {
            this.downloadExecutor
                    .setMaxConcurrentTasks(effective);
        }
        /* BUILD 9.112: HTTP pool gets the same effective
         * cap, every recompute, so the squeeze persists
         * (a settings touch used to unsqueeze HTTP to
         * the raw user cap outright). */
        try {
            resizeHttpPool(effective);
        } catch (Throwable ignored) {
        }
        drainDeferred();
    }

    public final void setMaxTextureDownloads(int maxTextureDownloads) {
        if (maxTextureDownloads > 0) {
            this.userDownloadCap = maxTextureDownloads;
            /* BUILD 9.112: both gates get the EFFECTIVE
             * cap (latched/decode-squeezed), never the
             * raw user cap. */
            int effective = effectiveDownloadCap(
                    maxTextureDownloads,
                    TextureCache.INSTANCE.getInstance()
                            .decodeQueueDepth());
            this.downloadExecutor
                    .setMaxConcurrentTasks(effective);
            resizeHttpPool(effective);
            drainDeferred();
        }
    }
}
