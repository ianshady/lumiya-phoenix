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
 * A failed fetch marks the ID failed for the session (the
 * GLTF store's discipline): no retry storm, the face keeps
 * rendering without its legacy material.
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

    private static final ExecutorService fetchExecutor =
            Executors.newSingleThreadExecutor(new ThreadFactory() {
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
    private void addFailed(UUID id) {
        synchronized (failedOrder) {
            if (!failed.add(id)) {
                return;
            }
            failedOrder.addLast(id);
            while (failedOrder.size() > MAX_FAILED) {
                failed.remove(failedOrder.pollFirst());
            }
        }
    }
    /* BUILD 9.103: read-only state for the Dev scan;
     * never triggers a fetch. */
    public final String stateSummary() {
        return "resolved=" + resolved.size()
                + " failed=" + failed.size()
                + " inFlight=" + inFlight.size()
                + " listeners=" + listeners.size();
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
        synchronized (this.failedOrder) {
            this.failedOrder.clear();
        }
        this.listeners.clear();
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
            Set<WeakReference<MaterialListener>> set = listeners.computeIfAbsent(id,
                    k -> ConcurrentHashMap.newKeySet());
            synchronized (set) {
                boolean present = false;
                for (WeakReference<MaterialListener> ref : set) {
                    if (ref.get() == listener) {
                        present = true;
                        break;
                    }
                }
                if (!present) {
                    set.add(new WeakReference<>(listener));
                }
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
        return id != null && failed.contains(id);
    }

    private void ensureFetch(final UUID id) {
        if (resolved.containsKey(id) || failed.contains(id)
                || !inFlight.add(id)) {
            return;
        }
        fetchExecutor.execute(new Runnable() {
            @Override
            public void run() {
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

    private void fetchBatch(List<UUID> batch) {
        try {
            String url = capURL();
            if (url == null) {
                // BUILD 9.103 (D6): cap not ready yet is
                // retryable, never session-failed.
                throw new RetryableFetchException(
                        "RenderMaterials capability unavailable");
            }
            LLSDNode request = buildRequest(batch);
            LLSDNode response;
            CapFetcher override = this.capFetcherOverride;
            if (override != null) {
                response = override.post(url, request);
            } else {
                response = new LLSDXMLRequest().PerformRequest(url, request);
            }
            Set<UUID> got = parseResponse(response);
            for (UUID id : batch) {
                inFlight.remove(id);
                claimed.remove(id);
                retries.remove(id);
                if (!got.contains(id)) {
                    // The sim answers only for IDs it
                    // knows; an unanswered ID is failed.
                    addFailed(id);
                }
            }
            notifyListeners(got);
        } catch (Exception e) {
            // BUILD 9.103 (D6): transport/cap failure is
            // retryable with backoff, not poison. The
            // legacy-material-fetch thread serialising
            // behind one slow POST also no longer
            // strands every queued ID as failed.
            Debug.Printf("LegacyMaterial: fetch retryable failure: %s", e.toString());
            for (final UUID id : batch) {
                inFlight.remove(id);
                claimed.remove(id);
                int attempt = retries.getOrDefault(id, 0) + 1;
                if (attempt > MAX_RETRIES) {
                    retries.remove(id);
                    addFailed(id);
                    continue;
                }
                retries.put(id, attempt);
                long delayMs = Math.min(60000L,
                        2000L << Math.min(attempt, 5));
                try {
                    retryExecutor.schedule(new Runnable() {
                        @Override public void run() {
                            ensureFetch(id);
                        }
                    }, delayMs,
                            java.util.concurrent.TimeUnit.MILLISECONDS);
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static final class RetryableFetchException
            extends Exception {
        RetryableFetchException(String msg) {
            super(msg);
        }
    }

    private void notifyListeners(Set<UUID> ids) {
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
                    if (l == null) {
                        it.remove();
                    } else {
                        toNotify.add(l);
                    }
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

    /** Parse a response envelope; returns the IDs resolved
     *  (and stores their materials). */
    final Set<UUID> parseResponse(LLSDNode response) throws Exception {
        Set<UUID> got = new HashSet<>();
        if (!(response instanceof LLSDMap)) {
            return got;
        }
        LLSDMap map = (LLSDMap) response;
        if (!map.keyExists("Zipped")) {
            return got;
        }
        byte[] raw = unzip(map.byKey("Zipped").asBinary());
        LLSDNode data = LLSDNode.fromBinary(new DataInputStream(new ByteArrayInputStream(raw)));
        if (!(data instanceof LLSDArray)) {
            return got;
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
                continue;
            }
            SLMaterial material = SLMaterial.fromLLSD(entryMap.byKey("Material"));
            if (material != null) {
                resolved.put(id, material);
                got.add(id);
            }
        }
        return got;
    }
}
