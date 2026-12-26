package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDStreamingParser;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import java.io.ByteArrayInputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import kotlin.Metadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;

/* JADX INFO: compiled from: GLTFMaterialStore.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000r\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0010\u001e\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001:\u00012B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J$\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001d2\u0014\u0010\u001e\u001a\u0010\u0012\u0004\u0012\u00020\b\u0012\u0006\u0012\u0004\u0018\u00010\u00100\u001fJ\"\u0010 \u001a\u0004\u0018\u00010\u00132\u0006\u0010!\u001a\u00020\b2\u0006\u0010\"\u001a\u00020\u00042\b\u0010#\u001a\u0004\u0018\u00010\bJ\u0010\u0010$\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\bH\u0002J\u0010\u0010&\u001a\u00020\u001b2\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019J\u000e\u0010'\u001a\u00020\n2\u0006\u0010%\u001a\u00020\bJ\u0010\u0010(\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\bH\u0002J\u0018\u0010)\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\b2\u0006\u0010*\u001a\u00020+H\u0002J,\u0010,\u001a\u00020\u001b2\u0006\u0010-\u001a\u00020\u00042\u0006\u0010!\u001a\u00020\b2\u0006\u0010.\u001a\u00020\u00102\f\u0010/\u001a\b\u0012\u0004\u0012\u00020\b00J\u0010\u00101\u001a\u0004\u0018\u00010\b2\u0006\u0010-\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000RN\u0010\u0006\u001aB\u0012\f\u0012\n \t*\u0004\u0018\u00010\b0\b\u0012\f\u0012\n \t*\u0004\u0018\u00010\n0\n \t* \u0012\f\u0012\n \t*\u0004\u0018\u00010\b0\b\u0012\f\u0012\n \t*\u0004\u0018\u00010\n0\n\u0018\u00010\u00070\u0007X\u0082\u0004¢\u0006\u0002\n\u0000RN\u0010\u000b\u001aB\u0012\f\u0012\n \t*\u0004\u0018\u00010\b0\b\u0012\f\u0012\n \t*\u0004\u0018\u00010\n0\n \t* \u0012\f\u0012\n \t*\u0004\u0018\u00010\b0\b\u0012\f\u0012\n \t*\u0004\u0018\u00010\n0\n\u0018\u00010\u00070\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\f\u001a\u001a\u0012\u0004\u0012\u00020\b\u0012\u0010\u0012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000f0\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\b0\rX\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\u0012\u001a\u001a\u0012\u0004\u0012\u00020\b\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00130\r0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0014\u001a\n \t*\u0004\u0018\u00010\u00150\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\u0016\u001a\u001a\u0012\u0004\u0012\u00020\u0004\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00130\r0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00130\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterialStore;", "", "()V", "ASSET_STATUS_DONE", "", "ASSET_TYPE_MATERIAL", "failed", "Ljava/util/concurrent/ConcurrentHashMap$KeySetView;", "Ljava/util/UUID;", "kotlin.jvm.PlatformType", "", "inFlight", "listeners", "Ljava/util/concurrent/ConcurrentHashMap;", "", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterialStore$MaterialListener;", "localToUUID", "overrides", "Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial;", "parseExecutor", "Ljava/util/concurrent/ExecutorService;", "pendingOverrides", "resolved", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "applyOverrideLLSD", "", "data", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "listenerFor", "Lkotlin/Function1;", "effectiveMaterial", "objectUUID", "face", "baseAssetID", "ensureFetch", "assetID", "install", "isFailed", "notifyListeners", "onAssetBytes", "bytes", "", "registerObject", "localID", "listener", "materialIDs", "", "uuidForLocalID", "MaterialListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLTFMaterialStore {
    private static final int ASSET_STATUS_DONE = 1;
    public static final int ASSET_TYPE_MATERIAL = 24;
    private static volatile UserManager userManager;
    public static final GLTFMaterialStore INSTANCE = new GLTFMaterialStore();
    private static final ConcurrentHashMap<UUID, GLTFMaterial> resolved = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap.KeySetView<UUID, Boolean> failed = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap.KeySetView<UUID, Boolean> inFlight = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<UUID, ConcurrentHashMap<Integer, GLTFMaterial>> overrides = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, GLTFMaterial>> pendingOverrides = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, UUID> localToUUID = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Set<WeakReference<MaterialListener>>> listeners = new ConcurrentHashMap<>();
    /* BUILD 9.80: failed-material cap (FIFO). The resolved
     * map is deliberately NOT capped: resolved materials
     * are needed by live faces, are small, and evicting one
     * would force a refetch/reparse; the proven unbounded
     * term was listener refs (below), not resolved entries.
     * Failed entries are only a negative cache, so the
     * eldest may be forgotten and retried later. */
    public static final int MAX_FAILED_MATERIALS = 512;
    private static final ArrayDeque<UUID> failedOrder =
        new ArrayDeque<>();
    /* BUILD 9.106: glTF fetch retry/timeout (mirror of
     * the legacy store's 9.103 D6 discipline). Transport/
     * status/empty failures retry with backoff instead of
     * session-failing the placeholder forever; parse
     * failures stay failed; a silent asset pool is
     * bounded by an in-flight age watchdog checked on
     * re-ask. Firestorm evicts unreferenced materials
     * after 30 s inactive (flushMaterials); referenced
     * ones here get the retry route instead. */
    private static final int MAX_RETRIES = 5;
    private static final long IN_FLIGHT_TIMEOUT_MS = 120_000L;
    private static final ConcurrentHashMap<UUID, Integer>
            retries = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long>
            inFlightSince = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, String>
            failedReason = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID,Long> failedAt=new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID,Integer> reaskCycles=new ConcurrentHashMap<>();
    public static long failedTtlMs(int cycle){return Math.min(600000L,60000L<<Math.min(Math.max(cycle,0),4));}
    public static boolean failedReaskDue(long failedAtMs,int cycle,long now){return failedAtMs>0 && now-failedAtMs>=failedTtlMs(cycle);}
    /* BUILD 9.112: glTF TTL re-ask timer (legacy
     * SLMaterialStore.scheduleTtlReask twin). 9.111
     * shipped only the ensureFetch gate; nothing ever
     * called it after expiry for a static worn linkset
     * (green tail), so the TTL was cosmetic. The timer
     * only calls ensureFetch -- ensureFetch stays the
     * sole reaskCycles incrementer, so backoff cannot
     * double-count. Jitter is positive-only: a timer
     * firing before the gate opens would be lost. */
    private static volatile long circuitGeneration;
    /* BUILD 9.114: bounded terminal clear on selection /
     * new delivery. A status-exhausted material could
     * sit failed for the whole session when its re-ask
     * timer was lost (below); a pick or a delivery that
     * newly registers the ID is fresh demand and clears
     * the terminal state at once, at most once per
     * interval per ID so pick/redelivery churn cannot
     * hammer the asset pool. reaskCycles is kept, so
     * the TTL backoff memory survives the clear. */
    public static final long SELECTION_CLEAR_MIN_MS = 15000L;
    private static final ConcurrentHashMap<UUID,Long>
            lastBoundedClearAt = new ConcurrentHashMap<>();
    public static boolean selectionClearAllowed(
            long lastClearMs, long nowMs) {
        return lastClearMs <= 0L
                || nowMs - lastClearMs
                        >= SELECTION_CLEAR_MIN_MS;
    }
    /* BUILD 9.116: the bounded-clear interval scales
     * with re-ask cycles. A status-exhausted material
     * (9.115-dev: failed=1 status-exhausted while 154
     * resolved) re-exhausted on every fresh delivery:
     * clear every 15 s reset retries to zero, so each
     * clear bought a full 6-attempt cycle against an
     * asset the pool keeps refusing. Now the clear
     * interval doubles per cycle (15 s -> 240 s cap)
     * and a clear seeds retries at MAX_RETRIES, so it
     * buys exactly one probe attempt; a refusal goes
     * terminal at once and the TTL re-ask (already
     * exponential) owns the long cadence. First-cycle
     * behaviour is unchanged. */
    public static long selectionClearMinMs(int cycle) {
        int shift = Math.min(Math.max(cycle, 0), 4);
        return SELECTION_CLEAR_MIN_MS << shift;
    }
    public static boolean selectionClearAllowed(
            long lastClearMs, long nowMs, int cycle) {
        return lastClearMs <= 0L
                || nowMs - lastClearMs
                        >= selectionClearMinMs(cycle);
    }
    public static int retriesAfterBoundedClear() {
        return MAX_RETRIES;
    }
    /* BUILD 9.114 re-ask timer fire decision. The
     * 9.112 timer returned silently when the TTL gate
     * was not yet due at fire time (failedAt refreshed
     * by a re-failure after the timer was armed), and
     * nothing ever re-armed it: the material stayed
     * status-exhausted until a new delivery happened
     * to call ensureFetch after expiry. Now a not-due
     * fire reschedules for the remaining TTL; a fire
     * with no live listeners still drops (a later
     * delivery/selection re-asks through the bounded
     * clear above). 0=drop, 1=fetch, 2=reschedule. */
    public static int reaskFireAction(boolean stillFailed,
            boolean hasLiveListeners, boolean due) {
        if (!stillFailed || !hasLiveListeners) return 0;
        return due ? 1 : 2;
    }
    public static long reaskRemainingMs(long failedAtMs,
            int cycle, long nowMs) {
        if (failedAtMs <= 0L) return 0L;
        return Math.max(0L,
                failedTtlMs(cycle) - (nowMs - failedAtMs));
    }
    /* Clear terminal failure for IDs under fresh
     * demand (selection pick / newly registered
     * delivery), bounded per ID; refetches cleared
     * IDs. Returns how many were cleared. */
    public final int clearFailedBounded(
            Collection<UUID> assetIDs) {
        if (assetIDs == null) return 0;
        int cleared = 0;
        long now = System.currentTimeMillis();
        for (UUID id : assetIDs) {
            if (isZeroOrOverrideNull(id)
                    || resolved.containsKey(id)
                    || !failed.contains(id)) {
                continue;
            }
            Long last = lastBoundedClearAt.get(id);
            if (!selectionClearAllowed(
                    last == null ? 0L : last.longValue(),
                    now,
                    reaskCycles.getOrDefault(id, 0))) {
                continue;
            }
            lastBoundedClearAt.put(id, Long.valueOf(now));
            failed.remove(id);
            failedReason.remove(id);
            failedAt.remove(id);
            /* BUILD 9.116: one probe, not a fresh
             * 6-attempt cycle (see above). */
            retries.put(id, Integer.valueOf(
                    retriesAfterBoundedClear()));
            synchronized (failedOrder) {
                failedOrder.remove(id);
            }
            cleared++;
            ensureFetch(id);
        }
        return cleared;
    }
    public static long reaskDelayMs(int cycle,double jitterFraction){
        long ttl=failedTtlMs(cycle);
        double j=Math.max(0.0,Math.min(1.0,jitterFraction));
        return ttl+(long)(ttl*0.2*j)+50L;
    }
    /* Notify only on first terminal failure / resolve;
     * a re-failure after a re-ask changes nothing the
     * faces have not already applied (placeholder). */
    public static boolean shouldNotifyOnFailure(int cycle){
        return cycle<=0;
    }
    private static int pruneListeners(UUID id,
            Set<WeakReference<MaterialListener>> set){
        if(set==null) return 0;
        synchronized(set){
            Iterator<WeakReference<MaterialListener>> it=set.iterator();
            int live=0;
            while(it.hasNext()){
                if(it.next().get()==null) it.remove();
                else live++;
            }
            if(live==0) listeners.remove(id,set);
            return live;
        }
    }
    public final int liveListenerCountFor(UUID id){
        return id==null?0:pruneListeners(id,listeners.get(id));
    }
    private boolean hasLiveListeners(UUID id){
        return liveListenerCountFor(id)>0;
    }
    static void scheduleFailedReask(final UUID assetID){
        int cycle=reaskCycles.getOrDefault(assetID,0);
        double jitter=java.util.concurrent.ThreadLocalRandom
                .current().nextDouble();
        scheduleFailedReaskIn(assetID,
                reaskDelayMs(cycle,jitter));
    }
    static void scheduleFailedReaskIn(final UUID assetID,
            long delayMs){
        final long gen=circuitGeneration;
        try{
            retryExecutor.schedule(new Runnable(){
                @Override public void run(){
                    if(gen!=circuitGeneration) return;
                    Long at=failedAt.get(assetID);
                    int cycle=reaskCycles
                            .getOrDefault(assetID,0);
                    long now=System.currentTimeMillis();
                    boolean due=at==null
                            || failedReaskDue(
                                    at.longValue(),cycle,now);
                    int action=reaskFireAction(
                            failed.contains(assetID),
                            INSTANCE.hasLiveListeners(assetID),
                            due);
                    if(action==1){
                        INSTANCE.ensureFetch(assetID);
                    }else if(action==2){
                        /* BUILD 9.114: not due yet (a
                         * re-failure refreshed failedAt
                         * after this timer was armed) --
                         * reschedule for the remainder
                         * instead of losing the re-ask. */
                        scheduleFailedReaskIn(assetID,
                                reaskRemainingMs(
                                        at==null?0L
                                                :at.longValue(),
                                        cycle,now)+50L);
                    }
                }
            },Math.max(0L,delayMs),
                    java.util.concurrent.TimeUnit.MILLISECONDS);
        }catch(Exception ignored){
            // ensureFetch gate remains as backstop.
        }
    }
    /* Terminal-failure notify gate (9.112): first
     * failure notifies, re-failures stay silent. */
    final void notifyListenersOnFailure(UUID assetID){
        if(shouldNotifyOnFailure(
                reaskCycles.getOrDefault(assetID,0))){
            notifyListeners(assetID);
        }
    }
    private static final java.util.concurrent
            .ScheduledExecutorService retryExecutor =
            java.util.concurrent.Executors
                    .newSingleThreadScheduledExecutor(
                            new ThreadFactory() {
                @Override public Thread newThread(Runnable r) {
                    Thread t = new Thread(r,
                            "gltf-material-retry");
                    t.setDaemon(true);
                    return t;
                }
            });
    /* BUILD 9.108: periodic in-flight watchdog. The 9.106
     * watchdog only fired on re-ask; a scan showed
     * inFlight=27 stuck with the retry thread WAITING
     * (nothing re-asked). Each fetch now arms a timer:
     * still in flight after the window with the same
     * start stamp -> claim cleared, retry scheduled
     * (bounded by MAX_RETRIES, then failed+notify). */
    public static long inFlightWatchdogMs() {
        return 45_000L;
    }
    static void scheduleInFlightWatchdog(
            final UUID assetID, final long startedAt) {
        try {
            retryExecutor.schedule(new Runnable() {
                @Override public void run() {
                    Long since = inFlightSince.get(assetID);
                    if (since == null
                            || since.longValue() != startedAt
                            || resolved.containsKey(assetID)
                            || failed.contains(assetID)) {
                        return;
                    }
                    inFlight.remove(assetID);
                    inFlightSince.remove(assetID);
                    Debug.Printf("GLTF: material asset %s"
                            + " in-flight watchdog, retrying",
                            assetID);
                    if (scheduleRetry(assetID,
                            "inflight-watchdog-exhausted")) {
                        INSTANCE.notifyListenersOnFailure(assetID);
                    }
                }
            }, inFlightWatchdogMs(),
                    java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (Exception ignored) {
            // Re-ask watchdog remains as backstop.
        }
    }

    static boolean isZeroOrOverrideNull(UUID id) {
        return id == null
                || (id.getMostSignificantBits() == 0
                    && id.getLeastSignificantBits() == 0)
                || Intrinsics.areEqual(id,
                    GLTFMaterial.INSTANCE
                            .getOVERRIDE_NULL_UUID());
    }

    /** BUILD 9.80: record a failed material, forgetting
     * the eldest failures beyond MAX_FAILED_MATERIALS. */
    public static void addFailedMaterial(UUID assetID) {
        addFailedMaterial(assetID, "failed");
    }
    public static void addFailedMaterial(UUID assetID,
            String reason) {
        boolean firstAdd;
        synchronized (failedOrder) {
            failedReason.put(assetID, reason); failedAt.put(assetID,System.currentTimeMillis());
            firstAdd = failed.add(assetID);
            if (!firstAdd) {
                return;
            }
            failedOrder.addLast(assetID);
            while (failedOrder.size() > MAX_FAILED_MATERIALS) {
                UUID evicted = failedOrder.pollFirst();
                failed.remove(evicted);
                failedReason.remove(evicted); failedAt.remove(evicted); reaskCycles.remove(evicted);
            }
        }
        /* BUILD 9.112: arm the TTL re-ask on first add;
         * a re-failure re-enters here as a first add
         * (ensureFetch cleared the entry), so it
         * re-arms with the next cycle's delay.
         * BUILD 9.114: arm on EVERY add, not only the
         * first. A re-add while already failed (late
         * callback / watchdog double-failure) refreshed
         * failedAt above but armed no timer, and the
         * previously armed timer then fired into a
         * not-due gate and was lost -- status-exhausted
         * for the session. Duplicate timers are safe:
         * the fire decision re-checks failed/due/
         * listeners, and ensureFetch is in-flight
         * guarded. */
        if (failed.contains(assetID)) {
            scheduleFailedReask(assetID);
        }
    }
    /* BUILD 9.106: retryable failure path. Returns true
     * when the ID went terminal (caller notifies). */
    static boolean scheduleRetry(UUID assetID,
            String exhaustedReason) {
        int attempt = retries.getOrDefault(assetID, 0) + 1;
        if (attempt > MAX_RETRIES) {
            retries.remove(assetID);
            addFailedMaterial(assetID, exhaustedReason);
            return true;
        }
        retries.put(assetID, attempt);
        long delayMs = Math.min(60000L,
                2000L << Math.min(attempt, 5));
        try {
            retryExecutor.schedule(new Runnable() {
                @Override public void run() {
                    INSTANCE.ensureFetch(assetID);
                }
            }, delayMs,
                    java.util.concurrent.TimeUnit.MILLISECONDS);
            return false;
        } catch (Exception scheduleError) {
            retries.remove(assetID);
            addFailedMaterial(assetID, "schedule-rejected");
            return true;
        }
    }

    /** BUILD 9.80 seam: add a listener ref only if that
     * exact listener is not already registered, pruning
     * dead refs in the same pass. Before, every
     * registration appended a fresh WeakReference with no
     * dedup, and refs for already-resolved materials were
     * never pruned (no future notify), so the sets grew
     * per object/attachment registration all session.
     * Returns true if the listener was newly added. */
    public static boolean addListenerDedup(
            Set<WeakReference<MaterialListener>> set,
            MaterialListener listener) {
        boolean present = false;
        Iterator<WeakReference<MaterialListener>> it =
            set.iterator();
        while (it.hasNext()) {
            MaterialListener existing = it.next().get();
            if (existing == null) {
                it.remove();
            } else if (existing == listener) {
                present = true;
            }
        }
        if (present) {
            return false;
        }
        set.add(new WeakReference<>(listener));
        return true;
    }

    private static final ExecutorService parseExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore$$ExternalSyntheticLambda0
        @Override // java.util.concurrent.ThreadFactory
        public final Thread newThread(Runnable runnable) {
            return GLTFMaterialStore.parseExecutor$lambda$1(runnable);
        }
    });

    /* JADX INFO: compiled from: GLTFMaterialStore.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterialStore$MaterialListener;", "", "onGLTFMaterialChanged", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface MaterialListener {
        void onGLTFMaterialChanged();
    }

    private GLTFMaterialStore() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread parseExecutor$lambda$1(Runnable r) {
        Thread $this$parseExecutor_u24lambda_u241_u24lambda_u240 = new Thread(r, "gltf-material-parse");
        $this$parseExecutor_u24lambda_u241_u24lambda_u240.setDaemon(true);
        return $this$parseExecutor_u24lambda_u241_u24lambda_u240;
    }

    public final void install(UserManager userManager2) {
        userManager = userManager2;
        /* BUILD 9.106: new circuit = new region context;
         * localID bindings and parked overrides from the
         * previous region must not resolve overrides for
         * recycled localIDs here. Resolved/overrides by
         * UUID persist (Firestorm caches per region; UUID
         * keying is safe). */
        clearLocalBindings();
        /* BUILD 9.112: new circuit clears the failed
         * negative cache + re-ask cycles (legacy twin)
         * and generation-guards armed re-ask timers
         * from the previous circuit. inFlight is not
         * cleared: a fetch still running owns it. */
        synchronized (failedOrder) {
            failed.clear();
            failedOrder.clear();
            failedAt.clear();
            failedReason.clear();
        }
        retries.clear();
        reaskCycles.clear();
        lastBoundedClearAt.clear();
        for (UUID id : new ArrayList<>(listeners.keySet())) {
            hasLiveListeners(id);
        }
        circuitGeneration++;
    }
    public final void clearLocalBindings() {
        localToUUID.clear();
        pendingOverrides.clear();
    }

    /* BUILD 9.112 diff-register (legacy twin): binding
     * + pending-override adoption runs every pass
     * (correctness); listener registration runs only
     * for added IDs (registerAddedObject); unchanged
     * sets pay only requestMaterials (fetch gate, no
     * dedup scan); removed IDs unregister so
     * hasLiveListeners cannot keep a re-ask alive for
     * an ID nothing uses. */
    public final void bindObject(int localID, UUID objectUUID) {
        if (localID != 0 && objectUUID != null) {
            localToUUID.put(Integer.valueOf(localID), objectUUID);
            ConcurrentHashMap<Integer, GLTFMaterial> parked =
                    pendingOverrides.remove(Integer.valueOf(localID));
            if (parked != null && !parked.isEmpty()) {
                overrides.put(objectUUID, parked);
            } else if (parked != null) {
                overrides.remove(objectUUID);
            }
        }
    }
    public final void registerAddedObject(int localID,
            UUID objectUUID, MaterialListener listener,
            Collection<UUID> addedIDs) {
        bindObject(localID, objectUUID);
        if (listener == null || addedIDs == null) return;
        /* BUILD 9.114: a delivery that newly registers
         * an ID is fresh demand -- clear a terminal
         * failure for it at once (bounded per ID)
         * instead of waiting out the TTL gate in
         * ensureFetch below. Unchanged sets keep the
         * TTL gate via requestMaterials. */
        clearFailedBounded(addedIDs);
        for (UUID id : addedIDs) {
            if (!isZeroOrOverrideNull(id)) {
                if (!resolved.containsKey(id)) {
                    Set<WeakReference<MaterialListener>> set =
                        listeners.computeIfAbsent(id,
                            k -> ConcurrentHashMap.newKeySet());
                    addListenerDedup(set, listener);
                }
                ensureFetch(id);
            }
        }
    }
    public final void requestMaterials(Collection<UUID> materialIDs) {
        if (materialIDs == null) return;
        for (UUID id : materialIDs) {
            if (!isZeroOrOverrideNull(id)) {
                ensureFetch(id);
            }
        }
    }
    public final void unregisterObject(MaterialListener listener,
            Collection<UUID> materialIDs) {
        if (listener == null || materialIDs == null) return;
        for (UUID id : materialIDs) {
            if (id == null) continue;
            Set<WeakReference<MaterialListener>> set =
                    listeners.get(id);
            if (set == null) continue;
            synchronized (set) {
                Iterator<WeakReference<MaterialListener>> it =
                        set.iterator();
                while (it.hasNext()) {
                    MaterialListener existing = it.next().get();
                    if (existing == null || existing == listener) {
                        it.remove();
                    }
                }
                if (set.isEmpty()) {
                    listeners.remove(id, set);
                }
            }
        }
    }

    public final void registerObject(int localID, UUID objectUUID, MaterialListener listener, Collection<UUID> materialIDs) {
        Intrinsics.checkNotNullParameter(objectUUID, "objectUUID");
        Intrinsics.checkNotNullParameter(listener, "listener");
        Intrinsics.checkNotNullParameter(materialIDs, "materialIDs");
        if (localID != 0) {
            localToUUID.put(Integer.valueOf(localID), objectUUID);
            ConcurrentHashMap<Integer, GLTFMaterial> concurrentHashMapRemove = pendingOverrides.remove(Integer.valueOf(localID));
            if (concurrentHashMapRemove != null
                    && !concurrentHashMapRemove.isEmpty()) {
                overrides.put(objectUUID, concurrentHashMapRemove);
            } else if (concurrentHashMapRemove != null) {
                /* BUILD 9.106: empty parked override is a
                 * clear, not an empty map to adopt. */
                overrides.remove(objectUUID);
            }
        }
        for (UUID id : materialIDs) {
            /* BUILD 9.106: zero UUID = no material
             * (Firestorm null UUID clears); never fetch it. */
            if (!isZeroOrOverrideNull(id)) {
                // BUILD 9.80: an already-resolved material
                // never notifies again (overrides notify via
                // listenerFor directly), so registering a
                // listener for it only accumulates a ref no
                // future notify will prune. Unresolved/failed
                // materials keep deduped registration (a
                // forgotten failure may refetch and notify).
                if (!resolved.containsKey(id)) {
                    Set<WeakReference<MaterialListener>> setComputeIfAbsent =
                        listeners.computeIfAbsent(id,
                            k -> ConcurrentHashMap.newKeySet());
                    addListenerDedup(setComputeIfAbsent, listener);
                }
                ensureFetch(id);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Set registerObject$lambda$2(Function1 tmp0, Object p0) {
        Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
        return (Set) tmp0.invoke(p0);
    }

    public final UUID uuidForLocalID(int localID) {
        return localToUUID.get(Integer.valueOf(localID));
    }

    /* BUILD 9.103 (D1/D3): Firestorm shades a default
     * PBR material from first sight and keeps shading
     * PBR if the fetch fails (llgltfmateriallist
     * getMaterial/materialComplete); pre-9.103 an
     * unresolved or failed base returned null, so the
     * face fell to classic diffuse forever and any
     * override was discarded with it. The placeholder
     * is glTF defaults (metallic 1, roughness 1,
     * opaque, no maps, base factor 1 -- Firestorm
     * asset.h defaults), merged under any override;
     * the listener poke replaces it when the real
     * asset lands. Applies to every prim class --
     * placed objects, worn linksets, animesh, HUD --
     * because application is the universal
     * SLObjectInfo.withMaterials path. */
    public final GLTFMaterial effectiveMaterial(UUID objectUUID, int face, UUID baseAssetID) {
        Intrinsics.checkNotNullParameter(objectUUID, "objectUUID");
        ConcurrentHashMap<Integer, GLTFMaterial> concurrentHashMap = overrides.get(objectUUID);
        GLTFMaterial override = concurrentHashMap != null ? concurrentHashMap.get(Integer.valueOf(face)) : null;
        if (isZeroOrOverrideNull(baseAssetID)) {
            return override;
        }
        GLTFMaterial base = resolved.get(baseAssetID);
        if (base != null) {
            return override != null ? base.mergedWith(override) : base;
        }
        ensureFetch(baseAssetID);
        GLTFMaterial placeholder = new GLTFMaterial();
        return override != null
                ? placeholder.mergedWith(override)
                : placeholder;
    }

    /* BUILD 9.103 (D7): registration clearing. When an
     * object's ID set empties, drop its localID binding
     * so a recycled localID cannot hit a stale UUID in
     * applyOverrideLLSD. Overrides themselves are kept
     * (Firestorm caches them per region). */
    public final void unregisterObject(int localID,
                                       UUID objectUUID) {
        if (localID != 0 && objectUUID != null) {
            localToUUID.remove(Integer.valueOf(localID),
                    objectUUID);
        }
    }

    /* BUILD 9.103: read-only store state for the Dev
     * scan. None of these trigger a fetch. */
    public final String stateSummary() {
        java.util.TreeMap<String, Integer> reasons =
                new java.util.TreeMap<>();
        for (String r : failedReason.values()) {
            Integer n = reasons.get(r);
            reasons.put(r, n == null ? 1 : n + 1);
        }
        return "resolved=" + resolved.size()
                + " failed=" + failed.size()
                + " inFlight=" + inFlight.size()
                + " retries=" + retries.size()
                + " reaskCycleIDs=" + reaskCycles.size()
                + " failedReasons=" + reasons
                + " localBindings=" + localToUUID.size()
                + " listeners=" + listeners.size()
                + " overrides=" + overrides.size()
                + " pendingOverrides="
                + pendingOverrides.size();
    }
    /* BUILD 9.106: per-ID state for the Dev scan. */
    public final String gltfStateFor(UUID assetID) {
        if (assetID == null) return "id=null";
        if (isZeroOrOverrideNull(assetID)) {
            return "noPbrMaterial";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("resolved=")
                .append(resolved.containsKey(assetID));
        sb.append(" failed=").append(failed.contains(assetID));
        if (failed.contains(assetID)) {
            sb.append(" failedReason=")
                    .append(failedReason.get(assetID));
            /* BUILD 9.112: age/cycle/next-due separate
             * not-yet-due from never-fired in the scan. */
            Long at = failedAt.get(assetID);
            int cycle = reaskCycles.getOrDefault(assetID, 0);
            long age = at == null ? -1L
                    : System.currentTimeMillis() - at;
            sb.append(" failedAgeMs=").append(age);
            sb.append(" reaskCycle=").append(cycle);
            sb.append(" nextReaskInMs=").append(at == null
                    ? 0L : Math.max(0L,
                            failedTtlMs(cycle) - age));
        }
        sb.append(" inFlight=")
                .append(inFlight.contains(assetID));
        Long since = inFlightSince.get(assetID);
        if (since != null) {
            sb.append(" inFlightAgeMs=")
                    .append(System.currentTimeMillis() - since);
        }
        Integer attempt = retries.get(assetID);
        if (attempt != null) {
            sb.append(" retryAttempt=").append(attempt);
        }
        return sb.toString();
    }
    public final boolean isResolved(UUID assetID) {
        return assetID != null && resolved.containsKey(assetID);
    }
    public final boolean isInFlight(UUID assetID) {
        return assetID != null && inFlight.contains(assetID);
    }
    public final String overrideFaces(UUID objectUUID) {
        ConcurrentHashMap<Integer, GLTFMaterial> m =
                objectUUID != null ? overrides.get(objectUUID)
                        : null;
        return m == null ? "none" : m.keySet().toString();
    }
    public final String pendingOverrideFaces(int localID) {
        ConcurrentHashMap<Integer, GLTFMaterial> m =
                pendingOverrides.get(Integer.valueOf(localID));
        return m == null ? "none" : m.keySet().toString();
    }

    /** BUILD 9.103 rig seam (SLMaterialStore twin):
     * clear all state. Production never calls this. */
    public final void installForTest() {
        resolved.clear();
        failed.clear();
        inFlight.clear();
        retries.clear();
        inFlightSince.clear();
        failedReason.clear();
        /* BUILD 9.112: rig state must not leak between
         * boards; generation bump kills armed timers. */
        failedAt.clear();
        reaskCycles.clear();
        lastBoundedClearAt.clear();
        circuitGeneration++;
        overrides.clear();
        pendingOverrides.clear();
        localToUUID.clear();
        listeners.clear();
        synchronized (failedOrder) {
            failedOrder.clear();
        }
    }

    public final boolean isFailed(UUID assetID) {
        Intrinsics.checkNotNullParameter(assetID, "assetID");
        return failed.contains(assetID);
    }

    /* FIX1-1 face classification (register FS-C-21; same net rule as fs-full A7): base-material lookup by asset ID alone, for callers
       (DrawablePrim's face classification) that hold a face's render
       material ID from the prim's own volume params but have no object
       UUID to consult per-object overrides with. Returns the resolved
       base material, or null while the asset is unresolved; an
       unresolved asset is fetch-triggered exactly as effectiveMaterial
       triggers it, so a later params rebuild sees the resolved state. */
    public final void applyOverrideLLSD(LLSDNode data, Function1<? super UUID, ? extends MaterialListener> listenerFor) {
        Intrinsics.checkNotNullParameter(data, "data");
        Intrinsics.checkNotNullParameter(listenerFor, "listenerFor");
        if (!(data instanceof LLSDMap) || !data.keyExists("id")) {
            return;
        }
        int localID = data.byKey("id").asInt();
        LLSDNode tes = data.keyExists("te") ? data.byKey("te") : null;
        LLSDNode ods = data.keyExists("od") ? data.byKey("od") : null;
        if (!(tes instanceof LLSDArray) || !(ods instanceof LLSDArray)) {
            return;
        }
        ConcurrentHashMap<Integer, GLTFMaterial> concurrentHashMap = new ConcurrentHashMap<>();
        int count = Math.min(((LLSDArray) tes).getCount(), ((LLSDArray) ods).getCount());
        for (int i = 0; i < count; i++) {
            int face = ((LLSDArray) tes).byIndex(i).asInt();
            concurrentHashMap.put(Integer.valueOf(face), GLTFMaterial.INSTANCE.fromOverrideLLSD(((LLSDArray) ods).byIndex(i)));
        }
        UUID objectUUID = localToUUID.get(Integer.valueOf(localID));
        if (objectUUID == null) {
            if (concurrentHashMap.isEmpty()) {
                /* BUILD 9.106: empty override for an
                 * unknown object clears any parked state
                 * instead of parking an empty map. */
                pendingOverrides.remove(Integer.valueOf(localID));
                return;
            }
            pendingOverrides.put(Integer.valueOf(localID), concurrentHashMap);
            Debug.Printf("GLTF: override cached for unknown object local %d (%d faces)", Integer.valueOf(localID), Integer.valueOf(count));
            return;
        }
        if (concurrentHashMap.isEmpty()) {
            overrides.remove(objectUUID);
        } else {
            overrides.put(objectUUID, concurrentHashMap);
        }
        Debug.Printf("GLTF: override applied to %s (%d faces)", objectUUID, Integer.valueOf(count));
        MaterialListener listener = listenerFor.invoke(objectUUID);
        if (listener != null) {
            listener.onGLTFMaterialChanged();
        }
    }

    private final void ensureFetch(final UUID assetID) {
        if (isZeroOrOverrideNull(assetID)
                || resolved.containsKey(assetID)) return;
        if (failed.contains(assetID)) {
            /* 9.111 TTL re-ask (green tail un-stick) */
            Long at=failedAt.get(assetID); int cyc=reaskCycles.getOrDefault(assetID,0);
            /* BUILD 9.112: missing failedAt is due, not a
             * permanent stick. */
            if (at!=null && !failedReaskDue(at,cyc,System.currentTimeMillis())) return;
            failed.remove(assetID); failedReason.remove(assetID); failedAt.remove(assetID);
            reaskCycles.put(assetID,cyc+1); retries.remove(assetID);
            synchronized(failedOrder){failedOrder.remove(assetID);}
        }
        if (!inFlight.add(assetID)) {
            /* BUILD 9.106 watchdog: a silent asset pool
             * held inFlight forever. A re-ask after the
             * timeout clears the stale claim and refetches
             * (the late callback, if it ever lands, still
             * resolves/notifies harmlessly). */
            Long since = inFlightSince.get(assetID);
            long now = System.currentTimeMillis();
            if (since == null || now - since
                    <= IN_FLIGHT_TIMEOUT_MS) {
                return;
            }
            inFlightSince.put(assetID, now);
            Debug.Printf("GLTF: material asset %s in-flight timeout, refetching", assetID);
        } else {
            inFlightSince.put(assetID,
                    System.currentTimeMillis());
        }
        UserManager manager = userManager;
        if (manager == null) {
            inFlight.remove(assetID);
            inFlightSince.remove(assetID);
            if (scheduleRetry(assetID,
                    "no-manager-exhausted")) {
                notifyListenersOnFailure(assetID);
            }
            return;
        }
        AssetKey key = AssetKey.INSTANCE.createAssetKey(null, null, assetID, 24);
        Debug.Printf("GLTF: fetching material asset %s", assetID);
        try {
            manager.getAssetResponseCacher().getPool().subscribe(key, null, new AnonymousClass1(assetID), new Subscription.OnError() {
                @Override
                public void onError(Throwable error) {
                    Intrinsics.checkNotNullParameter(error, "error");
                    GLTFMaterialStore.inFlight.remove(assetID);
                    GLTFMaterialStore.inFlightSince.remove(assetID);
                    Debug.Printf("GLTF: material asset %s fetch error: %s", assetID, error.toString());
                    /* BUILD 9.106: transport error retries
                     * with backoff, not session-failed. */
                    if (GLTFMaterialStore.scheduleRetry(
                            assetID, "transport-exhausted")) {
                        GLTFMaterialStore.INSTANCE.notifyListenersOnFailure(assetID);
                    }
                }
            });
            Long startedAt = inFlightSince.get(assetID);
            scheduleInFlightWatchdog(assetID,
                    startedAt != null
                            ? startedAt.longValue()
                            : System.currentTimeMillis());
        } catch (Exception e) {
            inFlight.remove(assetID);
            inFlightSince.remove(assetID);
            Debug.Warning(e);
            if (scheduleRetry(assetID, "subscribe-exhausted")) {
                notifyListenersOnFailure(assetID);
            }
        }
    }

    /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore$ensureFetch$1, reason: invalid class name */
    /* JADX INFO: compiled from: GLTFMaterialStore.kt */
    @Metadata(d1 = {"\u0000\u0017\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002*\u0001\u0000\b\n\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0002H\u0016¨\u0006\u0006"}, d2 = {"com/lumiyaviewer/lumiya/slproto/prims/GLTFMaterialStore$ensureFetch$1", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "onData", "", "data", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnonymousClass1 implements Subscription.OnData<AssetData> {
        final /* synthetic */ UUID $assetID;

        AnonymousClass1(UUID $assetID) {
            this.$assetID = $assetID;
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public void onData(AssetData data) {
            Intrinsics.checkNotNullParameter(data, "data");
            GLTFMaterialStore.inFlight.remove(this.$assetID);
            GLTFMaterialStore.inFlightSince.remove(this.$assetID);
            final byte[] bytes = data.getData();
            if (data.getStatus() == 1 && bytes != null) {
                if (!(bytes.length == 0)) {
                    ExecutorService executorService = GLTFMaterialStore.parseExecutor;
                    final UUID uuid = this.$assetID;
                    executorService.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore$ensureFetch$1$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            GLTFMaterialStore.AnonymousClass1.onData$lambda$0(uuid, bytes);
                        }
                    });
                    return;
                }
            }
            Debug.Printf("GLTF: material asset %s failed (status %d)", this.$assetID, Integer.valueOf(data.getStatus()));
            /* BUILD 9.106: bad status / empty bytes retry
             * with backoff; only parse failure and retry
             * exhaustion are terminal. */
            if (GLTFMaterialStore.scheduleRetry(
                    this.$assetID, "status-exhausted")) {
                GLTFMaterialStore.INSTANCE.notifyListenersOnFailure(this.$assetID);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onData$lambda$0(UUID assetID, byte[] $bytes) {
            Intrinsics.checkNotNullParameter(assetID, "$assetID");
            GLTFMaterialStore.INSTANCE.onAssetBytes(assetID, $bytes);
        }
    }

    /* Correction 15: material assets arrive from the ViewerAsset CDN wrapped in an
       LLSD envelope (Content-Type: application/vnd.ll.material) — a binary LLSD map
       {"data": "<glTF JSON>", "type": "GLTF 2.0", "version": "1.1"} — not raw JSON.
       Feeding the raw bytes to the JSON parser failed on the "<? LLSD/Binary ?>"
       header, so no PBR material ever parsed (0 resolved across all diag sessions).
       Unwrap the envelope when present; plain JSON passes through untouched, and
       anything unparseable falls back to the raw text so fromAssetJSON's own
       catch still handles it. Only the LLSD/Binary envelope is unwrapped —
       other "<?" bodies (e.g. an XML error document) are left alone rather
       than fed to the XML parser. */
    private static final String extractGLTFJson(byte[] bytes) {
        String text = new String(bytes, Charsets.UTF_8);
        if (!text.startsWith("<? LLSD/Binary ?>") && !text.startsWith("<?llsd/binary")) {
            return text;
        }
        final String[] data = new String[1];
        try {
            LLSDStreamingParser.parseAny(new ByteArrayInputStream(bytes), "UTF-8",
                    new LLSDStreamingParser.LLSDDefaultContentHandler() {
                        @Override
                        public LLSDStreamingParser.LLSDContentHandler onMapBegin(String key) {
                            return new LLSDStreamingParser.LLSDDefaultContentHandler() {
                                @Override
                                public void onPrimitiveValue(String k, LLSDNode node) {
                                    if ("data".equals(k) && node != null) {
                                        try {
                                            data[0] = node.asString();
                                        } catch (Exception ignored) {
                                        }
                                    }
                                }
                            };
                        }
                    });
        } catch (Exception e) {
            Debug.Warning(e);
        }
        return data[0] != null ? data[0] : text;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onAssetBytes(UUID assetID, byte[] bytes) {
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_MATERIAL_PARSE);
        try {
            onAssetBytesBody9136(assetID, bytes);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private final void onAssetBytesBody9136(UUID assetID, byte[] bytes) {
        GLTFMaterial material = GLTFMaterial.INSTANCE.fromAssetJSON(extractGLTFJson(bytes));
        if (material == null) {
            Debug.Printf("GLTF: material asset %s did not parse as glTF JSON", assetID);
            retries.remove(assetID);
            addFailedMaterial(assetID, "parse");
            notifyListenersOnFailure(assetID);
        } else {
            retries.remove(assetID);
            reaskCycles.remove(assetID);
            Debug.Printf("GLTF: material %s resolved: baseColorTex=%s alphaMode=%d doubleSided=%s", assetID, material.getBaseColorTexture(), Integer.valueOf(material.getAlphaMode()), Boolean.valueOf(material.getDoubleSided()));
            resolved.put(assetID, material);
            notifyListeners(assetID, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void notifyListeners(UUID assetID) {
        notifyListeners(assetID, false);
    }

    /* BUILD 9.114 degradation hunt (legacy twin):
     * clearAfterNotify on the resolved path -- a
     * resolved material never re-notifies (overrides
     * notify via listenerFor directly), so retaining
     * refs only grows the session-long census.
     * Failure notify retains refs for re-ask. */
    private void notifyListeners(UUID assetID,
            boolean clearAfterNotify) {
        Set<WeakReference<MaterialListener>> set = listeners.get(assetID);
        if (set == null) {
            return;
        }
        ArrayList dead = new ArrayList();
        for (WeakReference<MaterialListener> weakReference : set) {
            MaterialListener listener = weakReference.get();
            if (listener == null || clearAfterNotify) {
                dead.add(weakReference);
            }
            if (listener != null) {
                try {
                    listener.onGLTFMaterialChanged();
                } catch (Exception e) {
                    Debug.Warning(e);
                }
            }
        }
        set.removeAll(dead);
        // BUILD 9.80: do not retain empty listener sets per
        // material for the process lifetime.
        if (set.isEmpty()) {
            listeners.remove(assetID, set);
        }
    }
}
