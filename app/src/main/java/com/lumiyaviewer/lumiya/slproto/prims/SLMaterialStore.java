package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * BUILD 7.1 (materials-specular-audit.md S5 step 3): the
 * legacy-material store, modelled on GLTFMaterialStore --
 * objects register the TE field-11 material IDs their faces
 * carry, the store resolves each ID once through the
 * region's RenderMaterials capability, and listeners are
 * notified so the object re-runs its application pass.
 *
 * The wire protocol is Linden's (llmaterialmgr.cpp
 * getQueue / onGetResponse): POST a map {"Zipped": binary}
 * whose binary is the zlib compression of the binary-LLSD
 * array of requested material IDs (each a 16-byte binary);
 * the response is the same envelope around an array of
 * {"ID": binary, "Material": {...}} maps. Batches are
 * capped at 50 IDs (MATERIALS_GET_MAX_ENTRIES). The
 * capability URL is resolved from the active circuit at
 * fetch time, never cached -- it is per-region.
 *
 * BUILD 9.106: terminal failure is a 300 s TTL negative
 * cache (Firestorm MATERIALS_POST_TIMEOUT parity), never
 * session poison; malformed envelopes and unanswered IDs
 * are retryable with backoff, POSTs throttle to ~1/s
 * (Firestorm RenderMaterials rate), and every terminal
 * transition notifies listeners so faces pick up the
 * shiny fallback promptly. Region-keyed fetching is
 * deferred; clearing failed on circuit install covers
 * the neighbour-region poison route meanwhile.
 */
public final class SLMaterialStore {
    public static final SLMaterialStore INSTANCE = new SLMaterialStore();

    private static final int MAX_IDS_PER_REQUEST = 50;

    public interface MaterialListener {
        void onLegacyMaterialChanged();
    }

    /** The cap POST, behind an interface so the rig can
     *  drive the store hermetically. */
    public interface CapFetcher {
        LLSDNode post(String capURL, LLSDNode request) throws Exception;
    }

    /* BUILD 9.119 legacy drain: Firestorm GET queue
     * posts one 50-ID batch per region per idle frame
     * over async HTTP (llmaterialmgr.cpp processGetQueue
     * / onIdle); the 1 s throttle there is PUT-only
     * (MATERIALS_PUT_THROTTLE_SECS). Phoenix had a
     * single thread + synchronous POST + 1 s spacing
     * = 50 IDs/s ceiling (699 inFlight in scan, >=14 s
     * of batches plus serial latency). Bounded form:
     * 4 fetch threads, 250 ms POST spacing (<=4 POST/s,
     * <=200 IDs/s), claim/coalesce discipline unchanged. */
    public static final int LEGACY_FETCH_THREADS = 4;
    public static final long LEGACY_POST_SPACING_MS = 250L;
    public static boolean coalesceNeeded(
            int unclaimedCount) {
        return unclaimedCount < MAX_IDS_PER_REQUEST;
    }
    private static final ExecutorService fetchExecutor =
            Executors.newFixedThreadPool(
                    LEGACY_FETCH_THREADS, new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "legacy-material-fetch");
                    t.setDaemon(true);
                    return t;
                }
            });

    private volatile UserManager userManager;
    private volatile CapFetcher capFetcherOverride;
    private final ConcurrentHashMap<UUID, SLMaterial> resolved = new ConcurrentHashMap<>();
    private final Set<UUID> failed = ConcurrentHashMap.newKeySet();
    private final Set<UUID> inFlight = ConcurrentHashMap.newKeySet();
    /* BUILD 9.103 (D6): claim set (one POST per batch;
     * pre-9.103 every drained ID's own runnable also
     * POSTed), FIFO-capped failed set (was unbounded),
     * and retry scheduling for transport/cap failures
     * (was session-poisoning: a cap URL unavailable at
     * region entry marked every batched ID failed for
     * the session). Sim-answered-unknown IDs still
     * mark failed; transport failures retry with
     * backoff and never poison. */
    private final Set<UUID> claimed =
            ConcurrentHashMap.newKeySet();
    private final java.util.ArrayDeque<UUID> failedOrder =
            new java.util.ArrayDeque<>();
    private final ConcurrentHashMap<UUID, Integer> retries =
            new ConcurrentHashMap<>();
    private static final int MAX_FAILED = 512;
    private static final int MAX_RETRIES = 5;
    /* BUILD 9.106: failed TTL + reason + POST throttle. */
    static final long FAILED_TTL_MS = 300_000L;
    /* BUILD 9.107: TTL is a field so the rig can prove
     * re-ask without waiting 300 s; production 300 s
     * (Firestorm MATERIALS_POST_TIMEOUT parity). */
    private volatile long failedTtlMs = FAILED_TTL_MS;
    private final java.util.concurrent.atomic.AtomicLong
            postCount = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            unansweredCount = new java.util.concurrent.atomic.AtomicLong();
    private final java.util.concurrent.atomic.AtomicLong
            parseDroppedCount = new java.util.concurrent.atomic.AtomicLong();
    private volatile int lastBatchSize;
    /* BUILD 9.109: legacy coalesce + re-ask backoff
     * (cache/legacy desk L1/L2). Batches averaged 4.7
     * IDs because the first runnable claimed whatever
     * had registered at that instant; the fetch thread
     * now waits a short coalesce window (or a full
     * batch) before claiming. TTL re-asks back off
     * per consecutive failure with jitter instead of
     * a 5-min thundering herd, and a re-failure that
     * changes nothing does not notify listeners. */
    static final long COALESCE_WINDOW_MS = 200L;
    static final long REASK_CAP_MS = 1_800_000L;
    private volatile long coalesceWindowMs =
            COALESCE_WINDOW_MS;
    private final ConcurrentHashMap<UUID, Integer>
            reaskCycles = new ConcurrentHashMap<>();
    private final java.util.concurrent.atomic.AtomicLong
            batchIdTotal =
            new java.util.concurrent.atomic.AtomicLong();

    /* Pure re-ask delay: base TTL doubling per cycle,
     * capped, jitter fraction in [-0.2, 0.2]. */
    public static long reaskDelayMs(long baseTtlMs,
            int cycle, double jitterFraction) {
        long base = Math.max(1L, baseTtlMs);
        int shift = Math.min(Math.max(0, cycle), 3);
        long delay = Math.min(REASK_CAP_MS, base << shift);
        double j = Math.max(-0.2,
                Math.min(0.2, jitterFraction));
        return Math.max(1L, (long) (delay * (1.0 + j)));
    }

    /* Notify only on first failure / resolution; a
     * re-failure after a re-ask changes nothing the
     * faces have not already applied (shiny fallback). */
    public static boolean shouldNotifyOnFailure(int cycle) {
        return cycle <= 0;
    }

    public final int reaskCycleFor(UUID id) {
        Integer c = id == null ? null : reaskCycles.get(id);
        return c == null ? 0 : c.intValue();
    }
    /* Circuit generation: retry/re-ask runnables from a
     * previous circuit must not fire against the new
     * region's cap with reset attempts. */
    private volatile long circuitGeneration;
    private final ConcurrentHashMap<UUID, Long> failedAt =
            new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, String> failedReason =
            new ConcurrentHashMap<>();
    private volatile long postThrottleMs =
            LEGACY_POST_SPACING_MS;
    private long lastPostAtMs = 0L;
    private final Object postThrottleLock = new Object();
    private final java.util.concurrent.ScheduledExecutorService
            retryExecutor =
            java.util.concurrent.Executors
                    .newSingleThreadScheduledExecutor(
                            new ThreadFactory() {
                @Override public Thread newThread(Runnable r) {
                    Thread t = new Thread(r,
                            "legacy-material-retry");
                    t.setDaemon(true);
                    return t;
                }
            });
    private boolean addFailed(UUID id, String reason) {
        synchronized (failedOrder) {
            boolean added = failed.add(id);
            failedAt.put(id, System.currentTimeMillis());
            failedReason.put(id, reason);
            if (!added) {
                return false;
            }
            failedOrder.addLast(id);
            while (failedOrder.size() > MAX_FAILED) {
                UUID evicted = failedOrder.pollFirst();
                failed.remove(evicted);
                failedAt.remove(evicted);
                failedReason.remove(evicted);
                /* BUILD 9.110 re-ask hygiene: FIFO
                 * eviction also clears the evicted ID's
                 * re-ask cycle / retry attempt (leaked
                 * before, and a stale cycle would back
                 * off a fresh failure). */
                reaskCycles.remove(evicted);
                retries.remove(evicted);
            }
            return true;
        }
    }
    private boolean failedExpired(UUID id) {
        Long at = failedAt.get(id);
        return at != null && System.currentTimeMillis() - at
                > this.failedTtlMs;
    }
    /* BUILD 9.110: prune dead refs and drop the map
     * key when the set empties (keys grew monotonically
     * for the session before); returns the live count.
     * Shared by liveness, notify and the metrics so
     * every count is a live count. */
    private int pruneListeners(UUID id,
            Set<WeakReference<MaterialListener>> set) {
        if (set == null) return 0;
        synchronized (set) {
            java.util.Iterator<WeakReference<MaterialListener>>
                    it = set.iterator();
            int live = 0;
            while (it.hasNext()) {
                if (it.next().get() == null) it.remove();
                else live++;
            }
            if (live == 0) {
                listeners.remove(id, set);
            }
            return live;
        }
    }
    public final int liveListenerCountFor(UUID id) {
        return id == null ? 0
                : pruneListeners(id, listeners.get(id));
    }
    private boolean hasLiveListeners(UUID id) {
        return liveListenerCountFor(id) > 0;
    }
    /* BUILD 9.107: TTL re-ask. Terminal failure notified
     * listeners inside the TTL; for a static object no
     * application pass ever ran again, so the TTL was
     * cosmetic and failed ~= session-poisoned. Firestorm:
     * one POST, 300 s pending, re-ask on next demand --
     * here the scheduled re-ask is that demand for IDs
     * still holding live listeners. */
    private void scheduleTtlReask(final UUID id) {
        final long gen = this.circuitGeneration;
        int cycle = reaskCycleFor(id);
        this.reaskCycles.put(id, cycle + 1);
        double jitter = (java.util.concurrent
                .ThreadLocalRandom.current().nextDouble()
                * 0.4) - 0.2;
        long delay = reaskDelayMs(this.failedTtlMs,
                cycle, jitter) + 50L;
        try {
            retryExecutor.schedule(new Runnable() {
                @Override public void run() {
                    if (gen != circuitGeneration) return;
                    if (!failed.contains(id)) return;
                    if (!hasLiveListeners(id)) return;
                    ensureFetch(id);
                }
            }, delay,
                    java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (Exception ignored) {
        }
    }
    private void clearFailed(UUID id) {
        synchronized (failedOrder) {
            failed.remove(id);
            failedOrder.remove(id);
            failedAt.remove(id);
            failedReason.remove(id);
        }
    }
    /* BUILD 9.103: read-only state for the Dev scan;
     * never triggers a fetch. */
    public final String stateSummary() {
        java.util.TreeMap<String, Integer> reasons =
                new java.util.TreeMap<>();
        for (String r : failedReason.values()) {
            Integer n = reasons.get(r);
            reasons.put(r, n == null ? 1 : n + 1);
        }
        /* BUILD 9.110 honest metrics: listenerIDs =
         * distinct material IDs with a live listener,
         * liveListeners = live registrations (the old
         * listeners= was the raw key count, stale keys
         * included); retryIDs/reaskCycleIDs are map
         * sizes, not event counts. Pruning here also
         * drops dead keys the scan would otherwise
         * report forever. */
        int listenerIDs = 0;
        int liveListeners = 0;
        for (java.util.Map.Entry<UUID,
                Set<WeakReference<MaterialListener>>> e
                : listeners.entrySet()) {
            int live = pruneListeners(
                    e.getKey(), e.getValue());
            if (live > 0) {
                listenerIDs++;
                liveListeners += live;
            }
        }
        return "resolved=" + resolved.size()
                + " failed=" + failed.size()
                + " inFlight=" + inFlight.size()
                + " claimed=" + claimed.size()
                + " retryIDs=" + retries.size()
                + " failedReasons=" + reasons
                + " listenerIDs=" + listenerIDs
                + " liveListeners=" + liveListeners
                + " posts=" + postCount.get()
                + " lastBatchSize=" + lastBatchSize
                + " avgBatchSize=" + (postCount.get() == 0
                        ? 0.0
                        : (double) batchIdTotal.get()
                                / (double) postCount.get())
                + " coalesceWindowMs=" + coalesceWindowMs
                + " reaskCycleIDs=" + reaskCycles.size()
                + " unansweredTotal=" + unansweredCount.get()
                + " parseDroppedTotal="
                + parseDroppedCount.get();
    }
    /* BUILD 9.107: failed IDs (capped) with age/reason/
     * listener count for the dev scan. */
    public final String failedIdSummary(int cap) {
        StringBuilder sb = new StringBuilder("failedIds:");
        int shown = 0;
        long now = System.currentTimeMillis();
        synchronized (failedOrder) {
            for (UUID id : failedOrder) {
                if (shown++ >= cap) {
                    sb.append(" ...truncated");
                    break;
                }
                Long at = failedAt.get(id);
                sb.append(" ").append(id)
                  .append(" ageMs=").append(at == null ? -1
                          : now - at)
                  .append(" reason=")
                  .append(failedReason.get(id))
                  .append(" liveListeners=")
                  .append(liveListenerCountFor(id))
                  .append(";");
            }
        }
        if (shown == 0) sb.append(" none");
        return sb.toString();
    }
    /* BUILD 9.106: per-ID state for the Dev scan; a
     * backing-off ID is distinguishable from a stranded
     * one (retryAttempt present, no timer = stranded). */
    public final String legacyStateFor(UUID id) {
        if (id == null) return "id=null";
        if (id.getMostSignificantBits() == 0
                && id.getLeastSignificantBits() == 0) {
            return "noLegacyMaterial";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("resolved=").append(resolved.containsKey(id));
        boolean f = failed.contains(id);
        sb.append(" failed=").append(f);
        if (f) {
            Long at = failedAt.get(id);
            sb.append(" failedAgeMs=").append(at == null ? -1
                    : System.currentTimeMillis() - at);
            sb.append(" failedReason=")
                    .append(failedReason.get(id));
            sb.append(" failedExpired=").append(failedExpired(id));
        }
        sb.append(" inFlight=").append(inFlight.contains(id));
        sb.append(" claimed=").append(claimed.contains(id));
        Integer attempt = retries.get(id);
        if (attempt != null) {
            sb.append(" retryAttempt=").append(attempt);
        }
        return sb.toString();
    }
    public final int retryAttemptFor(UUID id) {
        Integer a = id == null ? null : retries.get(id);
        return a == null ? 0 : a;
    }
    public final boolean isResolved(UUID id) {
        return id != null && resolved.containsKey(id);
    }
    public final boolean isInFlight(UUID id) {
        return id != null && inFlight.contains(id);
    }
    private final ConcurrentHashMap<UUID, Set<WeakReference<MaterialListener>>> listeners =
            new ConcurrentHashMap<>();

    private SLMaterialStore() {
    }

    public final void install(UserManager userManager) {
        this.userManager = userManager;
        /* BUILD 9.106: a new circuit (login / region
         * change / reconnect) clears the failed negative
         * cache -- IDs the previous region's sim did not
         * know may resolve here (region-keyed fetching
         * deferred; this is the interim parity cover). */
        synchronized (failedOrder) {
            failed.clear();
            failedOrder.clear();
            failedAt.clear();
            failedReason.clear();
        }
        retries.clear();
        reaskCycles.clear();
        /* BUILD 9.110: prune dead listener keys on
         * install (live registrations survive -- the
         * objects persist across a region change). */
        for (UUID id : new ArrayList<>(listeners.keySet())) {
            hasLiveListeners(id);
        }
        /* BUILD 9.107: generation-guard pending retry /
         * TTL re-ask runnables from the old circuit.
         * claimed/inFlight are NOT cleared: a batch still
         * running owns them and clearing would double-POST;
         * fetchBatch removes them on completion. */
        this.circuitGeneration++;
    }

    /** Rig seam: substitute the cap transport (and clear
     *  all state). Production code never calls this. */
    public final void installForTest(CapFetcher fetcher) {
        this.capFetcherOverride = fetcher;
        this.resolved.clear();
        this.failed.clear();
        this.inFlight.clear();
        this.claimed.clear();
        this.retries.clear();
        this.failedAt.clear();
        this.failedReason.clear();
        this.postThrottleMs = 1000L;
        synchronized (this.postThrottleLock) {
            this.lastPostAtMs = 0L;
        }
        synchronized (this.failedOrder) {
            this.failedOrder.clear();
        }
        this.listeners.clear();
        this.failedTtlMs = FAILED_TTL_MS;
        this.reaskCycles.clear();
        this.batchIdTotal.set(0L);
        this.coalesceWindowMs = COALESCE_WINDOW_MS;
        this.postCount.set(0L);
        this.unansweredCount.set(0L);
        this.parseDroppedCount.set(0L);
        this.lastBatchSize = 0;
        this.circuitGeneration++;
    }
    public final void failedTtlMsForTest(long ms) {
        this.failedTtlMs = ms;
    }
    public final void scheduleTtlReaskForTest(UUID id) {
        scheduleTtlReask(id);
    }

    /* BUILD 9.106 rig seams. Production never calls. */
    public final void postThrottleMsForTest(long ms) {
        this.postThrottleMs = ms;
    }
    public final void coalesceWindowMsForTest(long ms) {
        this.coalesceWindowMs = ms;
    }
    public final void markFailedForTest(UUID id) {
        addFailed(id, "test");
    }
    public final void backdateFailedForTest(UUID id,
            long ageMs) {
        failedAt.put(id, System.currentTimeMillis() - ageMs);
    }

    /* BUILD 9.114 degradation hunt (convicted): legacy
     * registration added a listener ref even for an
     * already-resolved material, and resolve-notify
     * kept the refs -- resolved materials are never
     * evicted and never re-notify, so liveListeners
     * grew session-long (10-12k in scans) and every
     * liveness/prune/notify pass walked them. Mirror
     * the glTF store's 9.80 rule: no listener for a
     * resolved ID (fetch gate still runs), and
     * resolve-notify drops the set (failure notify
     * retains it: a TTL re-ask may still resolve). */
    public final void registerAddedObject(
            MaterialListener listener, Collection<UUID> ids) {
        if (listener == null || ids == null) return;
        for (UUID id : ids) {
            if (id == null) continue;
            if (!resolved.containsKey(id)) {
                Set<WeakReference<MaterialListener>> set =
                        listeners.computeIfAbsent(id,
                                k -> ConcurrentHashMap
                                        .newKeySet());
                synchronized (set) {
                    set.add(new WeakReference<>(listener));
                }
            }
            ensureFetch(id);
        }
    }
    public final void registerObject(MaterialListener listener, Collection<UUID> materialIDs) {
        if (listener == null || materialIDs == null) {
            return;
        }
        for (UUID id : materialIDs) {
            if (id == null || (id.getMostSignificantBits() == 0
                    && id.getLeastSignificantBits() == 0)) {
                continue;
            }
            /* BUILD 9.114: resolved-skip (see
             * registerAddedObject). */
            if (resolved.containsKey(id)) {
                ensureFetch(id);
                continue;
            }
            Set<WeakReference<MaterialListener>> set = listeners.computeIfAbsent(id,
                    k -> ConcurrentHashMap.newKeySet());
            synchronized (set) {
                boolean present = false;
                java.util.Iterator<
                        WeakReference<MaterialListener>> it =
                        set.iterator();
                while (it.hasNext()) {
                    MaterialListener existing =
                            it.next().get();
                    if (existing == null) {
                        it.remove();
                    } else if (existing == listener) {
                        present = true;
                    }
                }
                if (!present) {
                    set.add(new WeakReference<>(listener));
                }
            }
            ensureFetch(id);
        }
    }

    /* BUILD 9.110: mirror of registerObject (there was
     * no unregister at all -- stale/dead listeners
     * accumulated, notify re-ran objects that no longer
     * used the ID, and hasLiveListeners kept TTL re-ask
     * alive for IDs nothing on screen used). Removes
     * the listener's ref (and dead refs); drops the key
     * when the set empties. */
    public final void unregisterObject(
            MaterialListener listener,
            Collection<UUID> materialIDs) {
        if (listener == null || materialIDs == null) {
            return;
        }
        for (UUID id : materialIDs) {
            if (id == null) {
                continue;
            }
            Set<WeakReference<MaterialListener>> set =
                    listeners.get(id);
            if (set == null) {
                continue;
            }
            synchronized (set) {
                java.util.Iterator<
                        WeakReference<MaterialListener>> it =
                        set.iterator();
                while (it.hasNext()) {
                    MaterialListener existing =
                            it.next().get();
                    if (existing == null
                            || existing == listener) {
                        it.remove();
                    }
                }
                if (set.isEmpty()) {
                    listeners.remove(id, set);
                }
            }
        }
    }

    /* BUILD 9.110: fetch re-ask without listener
     * registration, so diff registration in
     * SLObjectInfo can skip the per-pass identity scan
     * for unchanged ID sets while preserving the 9.106
     * same-set re-ask after failure TTL/eviction
     * (ensureFetch itself gates resolved/failed/
     * in-flight). */
    public final void requestMaterials(
            Collection<UUID> materialIDs) {
        if (materialIDs == null) {
            return;
        }
        for (UUID id : materialIDs) {
            if (id == null || (id.getMostSignificantBits() == 0
                    && id.getLeastSignificantBits() == 0)) {
                continue;
            }
            ensureFetch(id);
        }
    }

    /** The resolved material, or null (fetch triggered). */
    public final SLMaterial material(UUID id) {
        if (id == null) {
            return null;
        }
        SLMaterial m = resolved.get(id);
        if (m == null) {
            ensureFetch(id);
        }
        return m;
    }

    public final boolean isFailed(UUID id) {
        return id != null && failed.contains(id)
                && !failedExpired(id);
    }

    private void ensureFetch(final UUID id) {
        if (resolved.containsKey(id)) {
            return;
        }
        if (failed.contains(id)) {
            if (!failedExpired(id)) {
                return;
            }
            clearFailed(id);
        }
        if (!inFlight.add(id)) {
            return;
        }
        try {
        fetchExecutor.execute(new Runnable() {
            @Override
            public void run() {
                /* BUILD 9.109 coalesce window: registration
                 * arrives per-object on PrimCompute; claim
                 * immediately and the batch is 1-few IDs
                 * (avg 4.7, throttle-bound at 1 POST/s).
                 * Wait briefly for siblings, or a full
                 * batch, before claiming. */
                long window = coalesceWindowMs;
                /* BUILD 9.119: coalesce only while fewer
                 * than a full batch is unclaimed; with a
                 * burst backlog every runnable sleeping
                 * the window serialised the tail. */
                if (window > 0 && coalesceNeeded(
                        inFlight.size() - claimed.size())) {
                    long deadline = System.currentTimeMillis()
                            + window;
                    while (System.currentTimeMillis()
                            < deadline
                            && coalesceNeeded(
                                    inFlight.size()
                                            - claimed.size())) {
                        try {
                            Thread.sleep(10L);
                        } catch (InterruptedException e) {
                            Thread.currentThread()
                                    .interrupt();
                            break;
                        }
                    }
                }
                /* BUILD 9.109: coalesce wait means this
                 * runnable may wake after an earlier batch
                 * already drained AND completed this ID
                 * (claimed/inFlight removed on completion),
                 * so the claim check alone would re-POST
                 * it. Completion removes inFlight; a
                 * drained ID is no longer ours to post. */
                if (!inFlight.contains(id)
                        || resolved.containsKey(id)) {
                    return;
                }
                // BUILD 9.103 (D6): claim discipline --
                // an ID drained into an earlier batch
                // does not POST again from its own
                // runnable.
                if (!claimed.add(id)) {
                    return;
                }
                List<UUID> batch = new ArrayList<>();
                batch.add(id);
                Iterator<UUID> it = inFlight.iterator();
                while (it.hasNext()
                        && batch.size() < MAX_IDS_PER_REQUEST) {
                    UUID other = it.next();
                    if (!other.equals(id)
                            && !resolved.containsKey(other)
                            && !failed.contains(other)
                            && claimed.add(other)) {
                        batch.add(other);
                    }
                }
                fetchBatch(batch);
            }
        });
        } catch (Exception e) {
            /* BUILD 9.106: executor rejection used to
             * strand inFlight=true forever and propagate
             * into the application pass. Visible terminal
             * instead, listeners notified. */
            inFlight.remove(id);
            if (addFailed(id, "executor-rejected")) {
                notifyListeners(
                        Collections.singleton(id), false);
                scheduleTtlReask(id);
            }
        }
    }

    private String capURL() {
        CapFetcher override = this.capFetcherOverride;
        if (override != null) {
            return "test://RenderMaterials";
        }
        UserManager um = this.userManager;
        if (um == null) {
            return null;
        }
        SLAgentCircuit circuit = um.getActiveAgentCircuit();
        if (circuit == null || circuit.getCaps() == null) {
            return null;
        }
        return circuit.getCaps().getCapability(SLCaps.SLCapability.RenderMaterials);
    }

    /* BUILD 9.106: ~1 POST/s throttle (Firestorm
     * RenderMaterialsCapability rate). The single fetch
     * thread serialises batches, so waiting here bounds
     * the burst at region entry without a queue. */
    private void throttlePost() {
        long throttle = this.postThrottleMs;
        if (throttle <= 0) {
            return;
        }
        synchronized (postThrottleLock) {
            long now = System.currentTimeMillis();
            long wait = lastPostAtMs + throttle - now;
            if (wait > 0) {
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            lastPostAtMs = System.currentTimeMillis();
        }
    }

    private void fetchBatch(List<UUID> batch) {
        Set<UUID> got = new HashSet<>();
        try {
            String url = capURL();
            if (url == null) {
                // BUILD 9.103 (D6): cap not ready yet is
                // retryable, never session-failed.
                throw new RetryableFetchException(
                        "RenderMaterials capability unavailable");
            }
            LLSDNode request = buildRequest(batch);
            this.lastBatchSize = batch.size();
            this.batchIdTotal.addAndGet(batch.size());
            this.postCount.incrementAndGet();
            throttlePost();
            LLSDNode response;
            CapFetcher override = this.capFetcherOverride;
            if (override != null) {
                response = override.post(url, request);
            } else {
                response = new LLSDXMLRequest().PerformRequest(url, request);
            }
            /* BUILD 9.106: malformed envelope throws
             * retryable (parseResponse validates);
             * got fills incrementally so a partial parse
             * still notifies below. */
            parseResponse(response, got);
            Set<UUID> unanswered = new HashSet<>();
            for (UUID id : batch) {
                inFlight.remove(id);
                claimed.remove(id);
                if (got.contains(id)) {
                    retries.remove(id);
                    reaskCycles.remove(id);
                    clearFailed(id);
                } else {
                    unanswered.add(id);
                }
            }
            notifyListeners(got, true);
            if (!unanswered.isEmpty()) {
                /* BUILD 9.110: a valid envelope that omits
                 * IDs is the sim's answer ("I don't know
                 * this ID") whether siblings answered or
                 * not -- terminal at once in both cases
                 * (TTL re-ask kept below; Firestorm does
                 * not retry unknown IDs). The 9.107 split
                 * retried all-unanswered 5x by batch
                 * composition alone (11 IDs x 6 POSTs in
                 * the scan, none recovered). Malformed
                 * envelopes and transport/cap failures
                 * still throw into the retryable path.
                 * Reason names kept for scan continuity.
                 * Parse-dropped entries counted separately
                 * in parseResponse, not as unanswered. */
                this.unansweredCount.addAndGet(
                        unanswered.size());
                boolean allUnanswered = got.isEmpty();
                scheduleRetryOrFail(unanswered,
                        allUnanswered
                                ? "unanswered-all-exhausted"
                                : "unanswered-partial-exhausted",
                        validEnvelopeUnansweredMaxRetries());
            }
        } catch (Exception e) {
            // BUILD 9.103 (D6): transport/cap failure is
            // retryable with backoff, not poison.
            // BUILD 9.106: partial-parse resolves are
            // notified even when the envelope then threw.
            Debug.Printf("LegacyMaterial: fetch retryable failure: %s", e.toString());
            for (UUID id : batch) {
                inFlight.remove(id);
                claimed.remove(id);
                if (got.contains(id)) {
                    retries.remove(id);
                    reaskCycles.remove(id);
                    clearFailed(id);
                }
            }
            if (!got.isEmpty()) {
                notifyListeners(got, true);
            }
            Set<UUID> retry = new HashSet<>(batch);
            retry.removeAll(got);
            scheduleRetryOrFail(retry, "transport-exhausted");
        }
    }

    /* BUILD 9.106: shared retry/backoff/terminal path.
     * Schedule rejection is a visible terminal failure
     * (addFailed + notify), never a silent strand. */
    /* BUILD 9.110 seam: valid-envelope unanswered
     * retries (all- and partial-unanswered alike). */
    public static int validEnvelopeUnansweredMaxRetries() {
        return 0;
    }
    /* BUILD 9.108 seam, kept for rig compat. */
    public static int partialUnansweredMaxRetries() {
        return validEnvelopeUnansweredMaxRetries();
    }

    private void scheduleRetryOrFail(Set<UUID> ids,
            String exhaustedReason) {
        scheduleRetryOrFail(ids, exhaustedReason,
                MAX_RETRIES);
    }
    private void scheduleRetryOrFail(Set<UUID> ids,
            String exhaustedReason, int maxRetries) {
        Set<UUID> newlyFailed = new HashSet<>();
        final long gen = this.circuitGeneration;
        for (final UUID id : ids) {
            int attempt = retries.getOrDefault(id, 0) + 1;
            if (attempt > maxRetries) {
                retries.remove(id);
                if (addFailed(id, exhaustedReason)) {
                    newlyFailed.add(id);
                }
                continue;
            }
            retries.put(id, attempt);
            long delayMs = Math.min(60000L,
                    2000L << Math.min(attempt, 5));
            try {
                retryExecutor.schedule(new Runnable() {
                    @Override public void run() {
                        if (gen == circuitGeneration) {
                            ensureFetch(id);
                        }
                    }
                }, delayMs,
                        java.util.concurrent.TimeUnit.MILLISECONDS);
            } catch (Exception scheduleError) {
                retries.remove(id);
                if (addFailed(id, "schedule-rejected")) {
                    newlyFailed.add(id);
                }
            }
        }
        if (!newlyFailed.isEmpty()) {
            /* BUILD 9.109: notify only first failures;
             * a re-ask that fails again changes nothing
             * (shiny fallback already applied) and the
             * notify storm fed PrimCompute churn. Every
             * failure still schedules its backed-off
             * re-ask. */
            Set<UUID> toNotify = new HashSet<>();
            for (UUID id : newlyFailed) {
                if (shouldNotifyOnFailure(
                        reaskCycleFor(id))) {
                    toNotify.add(id);
                }
            }
            if (!toNotify.isEmpty()) {
                notifyListeners(toNotify, false);
            }
            for (UUID id : newlyFailed) {
                scheduleTtlReask(id);
            }
        }
    }

    private static final class RetryableFetchException
            extends Exception {
        RetryableFetchException(String msg) {
            super(msg);
        }
    }

    /* BUILD 9.114: clearAfterNotify on the resolved
     * path -- a resolved material never re-notifies,
     * so retaining refs only grows the session-long
     * listener census. Failure notify retains refs
     * for the TTL re-ask resolve. */
    private void notifyListeners(Set<UUID> ids,
            boolean clearAfterNotify) {
        Set<MaterialListener> toNotify = new HashSet<>();
        for (UUID id : ids) {
            Set<WeakReference<MaterialListener>> set = listeners.get(id);
            if (set == null) {
                continue;
            }
            synchronized (set) {
                Iterator<WeakReference<MaterialListener>> it = set.iterator();
                while (it.hasNext()) {
                    MaterialListener l = it.next().get();
                    if (l == null || clearAfterNotify) {
                        it.remove();
                    }
                    if (l != null) {
                        toNotify.add(l);
                    }
                }
                /* BUILD 9.110: drop the key once empty. */
                if (set.isEmpty()) {
                    listeners.remove(id, set);
                }
            }
        }
        for (MaterialListener l : toNotify) {
            try {
                l.onLegacyMaterialChanged();
            } catch (Exception ignored) {
            }
        }
    }

    // ---- the Linden wire form ----

    public static byte[] uuidBytes(UUID id) {
        ByteBuffer buf = ByteBuffer.allocate(16);
        buf.putLong(id.getMostSignificantBits());
        buf.putLong(id.getLeastSignificantBits());
        return buf.array();
    }

    public static UUID uuidFromBytes(byte[] bytes) {
        if (bytes == null || bytes.length < 16) {
            return null;
        }
        ByteBuffer buf = ByteBuffer.wrap(bytes);
        return new UUID(buf.getLong(), buf.getLong());
    }

    public static byte[] zip(byte[] raw) throws Exception {
        Deflater deflater = new Deflater();
        deflater.setInput(raw);
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream(raw.length);
        byte[] chunk = new byte[4096];
        while (!deflater.finished()) {
            int n = deflater.deflate(chunk);
            out.write(chunk, 0, n);
        }
        deflater.end();
        return out.toByteArray();
    }

    public static byte[] unzip(byte[] zipped) throws Exception {
        Inflater inflater = new Inflater();
        inflater.setInput(zipped);
        ByteArrayOutputStream out = new ByteArrayOutputStream(zipped.length * 4);
        byte[] chunk = new byte[4096];
        while (!inflater.finished()) {
            int n = inflater.inflate(chunk);
            if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                break;
            }
            out.write(chunk, 0, n);
        }
        inflater.end();
        return out.toByteArray();
    }

    static LLSDNode buildRequest(List<UUID> ids) throws Exception {
        LLSDArray array = new LLSDArray();
        for (UUID id : ids) {
            array.add(new LLSDBinary(uuidBytes(id)));
        }
        ByteArrayOutputStream rawOut = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(rawOut);
        array.toBinary(dos);
        dos.flush();
        LLSDMap map = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                new LLSDMap.LLSDMapEntry("Zipped", new LLSDBinary(zip(rawOut.toByteArray())))});
        return map;
    }

    /** Parse a response envelope into got (IDs resolved,
     *  materials stored). BUILD 9.106: a malformed
     *  envelope (non-map / missing or non-binary Zipped /
     *  non-array payload) throws retryable -- envelope
     *  garbage is transport-class, not sim-unknown, and
     *  must not session-fail the whole batch. Entries
     *  resolve incrementally into got so a throw after a
     *  partial resolve still notifies those listeners. */
    final void parseResponse(LLSDNode response,
            Set<UUID> got) throws Exception {
        if (!(response instanceof LLSDMap)) {
            throw new RetryableFetchException(
                    "malformed RenderMaterials envelope: not a map");
        }
        LLSDMap map = (LLSDMap) response;
        if (!map.keyExists("Zipped")
                || !map.byKey("Zipped").isBinary()) {
            throw new RetryableFetchException(
                    "malformed RenderMaterials envelope: no Zipped binary");
        }
        byte[] raw = unzip(map.byKey("Zipped").asBinary());
        LLSDNode data = LLSDNode.fromBinary(new DataInputStream(new ByteArrayInputStream(raw)));
        if (!(data instanceof LLSDArray)) {
            throw new RetryableFetchException(
                    "malformed RenderMaterials envelope: payload not an array");
        }
        LLSDArray array = (LLSDArray) data;
        for (int i = 0; i < array.getCount(); i++) {
            LLSDNode entry = array.byIndex(i);
            if (!(entry instanceof LLSDMap)) {
                continue;
            }
            LLSDMap entryMap = (LLSDMap) entry;
            if (!entryMap.keyExists("ID") || !entryMap.keyExists("Material")) {
                continue;
            }
            LLSDNode idNode = entryMap.byKey("ID");
            UUID id = idNode.isBinary() ? uuidFromBytes(idNode.asBinary())
                    : idNode.isUUID() ? idNode.asUUID() : null;
            if (id == null) {
                this.parseDroppedCount.incrementAndGet();
                continue;
            }
            SLMaterial material = SLMaterial.fromLLSD(entryMap.byKey("Material"));
            if (material != null) {
                resolved.put(id, material);
                got.add(id);
            } else {
                /* BUILD 9.107: parse-dropped is its own
                 * class, not sim-unanswered. It still
                 * counts as not-got for this batch (retry
                 * path), but the counter separates it. */
                this.parseDroppedCount.incrementAndGet();
            }
        }
    }
}
