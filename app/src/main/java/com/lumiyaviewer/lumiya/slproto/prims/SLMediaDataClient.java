package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.media.MediaPolicy;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 0): the
 * ObjectMedia data client, the media twin of SLMaterialStore
 * shaped on the reference's LLMediaDataClient
 * (llmediadataclient.cpp).
 *
 * Objects whose TE carries the media flag ask for their media
 * entries here. Requests go out on one daemon executor,
 * ordered by the object's distance to the agent (nearest
 * first, re-scored when the pump picks the next request) and
 * rate-limited to the reference's 5 requests per 5 seconds
 * per agent. The GET payload is the reference's:
 * {"verb":"GET", "object_id":&lt;uuid&gt;} to the region's
 * ObjectMedia capability; the response's object_media_data
 * array is parsed into one SLMediaEntry per face (an empty
 * map on a face means no media there) and delivered to the
 * object's listener, which re-runs its application pass.
 *
 * Failure discipline follows the material stores plus the
 * reference's retry cap: a failed request is requeued up to
 * 4 times, then the object is marked failed for the session
 * (no retry storm; the faces keep their placeholder
 * textures). Capability URLs are resolved from the active
 * circuit at fetch time, never cached -- they are
 * per-region.
 *
 * ObjectMediaNavigate reporting (Phase 2's seam, included
 * here so the client is whole): a user-initiated navigation
 * on a face is reported with {"object_id", "current_url",
 * "texture_index"} to the ObjectMediaNavigate capability,
 * gated on the master media toggle exactly as the reference
 * gates its navigate client on its media master setting.
 */
public final class SLMediaDataClient {
    public static final SLMediaDataClient INSTANCE = new SLMediaDataClient();

    static final int MAX_REQUESTS_PER_WINDOW = 5;
    static final long WINDOW_MS = 5000;
    static final int MAX_ATTEMPTS = 4;

    public interface MediaDataListener {
        void onObjectMediaData(UUID objectID, SLMediaEntry[] entries, String mediaVersion);
    }

    /** The cap POST, behind an interface so the rig can drive
     *  the client hermetically. */
    public interface CapFetcher {
        LLSDNode post(String capURL, LLSDNode request) throws Exception;
    }

    /** Clock seam for the rig's rate-limit cases. */
    public interface Clock {
        long nowMillis();
    }

    private static final class QueuedRequest {
        final UUID objectID;
        int attempts;

        QueuedRequest(UUID objectID) {
            this.objectID = objectID;
        }
    }

    private static final ExecutorService fetchExecutor =
            Executors.newSingleThreadExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "media-data-client");
                    t.setDaemon(true);
                    return t;
                }
            });

    private volatile UserManager userManager;
    private volatile CapFetcher capFetcherOverride;
    private volatile Clock clock = new Clock() {
        @Override
        public long nowMillis() {
            return System.currentTimeMillis();
        }
    };

    private final ConcurrentHashMap<UUID, QueuedRequest> queue = new ConcurrentHashMap<>();
    private final Set<UUID> inFlight = ConcurrentHashMap.newKeySet();
    private final Set<UUID> failed = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<UUID, Set<WeakReference<MediaDataListener>>> listeners =
            new ConcurrentHashMap<>();
    private final ArrayDeque<Long> requestTimes = new ArrayDeque<>();
    private final AtomicBoolean pumpRunning = new AtomicBoolean(false);

    private SLMediaDataClient() {
    }

    public final void install(UserManager userManager) {
        this.userManager = userManager;
    }

    /** Rig seam: substitute the cap transport and the clock
     *  (and clear all state). Production code never calls
     *  this. */
    public final void installForTest(CapFetcher fetcher, Clock testClock) {
        this.capFetcherOverride = fetcher;
        if (testClock != null) {
            this.clock = testClock;
        }
        this.queue.clear();
        this.inFlight.clear();
        this.failed.clear();
        this.listeners.clear();
        synchronized (this.requestTimes) {
            this.requestTimes.clear();
        }
    }

    /** Ask for an object's media entries. The listener is
     *  held weakly (the material stores' discipline); repeat
     *  asks for an object already queued, in flight or failed
     *  only refresh the listener set. */
    public final void fetchMedia(MediaDataListener listener, UUID objectID) {
        if (objectID == null
                || (objectID.getMostSignificantBits() == 0
                && objectID.getLeastSignificantBits() == 0)) {
            return;
        }
        if (listener != null) {
            Set<WeakReference<MediaDataListener>> set = listeners.computeIfAbsent(objectID,
                    k -> ConcurrentHashMap.newKeySet());
            synchronized (set) {
                boolean present = false;
                for (WeakReference<MediaDataListener> ref : set) {
                    if (ref.get() == listener) {
                        present = true;
                        break;
                    }
                }
                if (!present) {
                    set.add(new WeakReference<>(listener));
                }
            }
        }
        if (this.failed.contains(objectID) || this.inFlight.contains(objectID)) {
            return;
        }
        this.queue.putIfAbsent(objectID, new QueuedRequest(objectID));
        schedulePump();
    }

    /** Report a user-initiated navigation (ObjectMediaNavigate).
     *  Fire-and-forget; gated on the master media toggle. */
    public final void navigate(final UUID objectID, final int faceIndex, final String url) {
        if (objectID == null || url == null || !MediaPolicy.masterEnabled()) {
            return;
        }
        fetchExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String capURL = capURL(SLCaps.SLCapability.ObjectMediaNavigate);
                    if (capURL == null) {
                        return;
                    }
                    LLSDNode payload = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                            new LLSDMap.LLSDMapEntry("object_id", new LLSDUUID(objectID)),
                            new LLSDMap.LLSDMapEntry("current_url", new LLSDString(url)),
                            new LLSDMap.LLSDMapEntry("texture_index", new LLSDInt(faceIndex)),
                    });
                    post(capURL, payload);
                } catch (Exception e) {
                    Debug.Warning(e);
                }
            }
        });
    }

    private void schedulePump() {
        if (this.pumpRunning.compareAndSet(false, true)) {
            fetchExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    pumpLoop();
                }
            });
        }
    }

    private void pumpLoop() {
        try {
            while (true) {
                QueuedRequest next = takeNextAllowed();
                if (next == null) {
                    if (this.queue.isEmpty()) {
                        return;
                    }
                    // Rate window full: wait for the oldest
                    // in-window request to age out.
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        return;
                    }
                    continue;
                }
                doFetch(next);
            }
        } finally {
            this.pumpRunning.set(false);
            if (!this.queue.isEmpty()) {
                schedulePump();
            }
        }
    }

    /** The nearest queued request the rate window currently
     *  admits, or null. Records the admission time. */
    private synchronized QueuedRequest takeNextAllowed() {
        long now = this.clock.nowMillis();
        synchronized (this.requestTimes) {
            while (!this.requestTimes.isEmpty()
                    && now - this.requestTimes.peekFirst() >= WINDOW_MS) {
                this.requestTimes.pollFirst();
            }
            if (this.requestTimes.size() >= MAX_REQUESTS_PER_WINDOW) {
                return null;
            }
        }
        if (this.queue.isEmpty()) {
            return null;
        }
        ArrayList<QueuedRequest> snapshot = new ArrayList<>(this.queue.values());
        snapshot.sort(new Comparator<QueuedRequest>() {
            @Override
            public int compare(QueuedRequest a, QueuedRequest b) {
                return Float.compare(distanceToAgent(a.objectID), distanceToAgent(b.objectID));
            }
        });
        QueuedRequest next = snapshot.get(0);
        if (!this.queue.remove(next.objectID, next)) {
            return null; // lost a race; the loop re-takes
        }
        synchronized (this.requestTimes) {
            this.requestTimes.addLast(now);
        }
        return next;
    }

    private void doFetch(QueuedRequest request) {
        this.inFlight.add(request.objectID);
        try {
            String capURL = capURL(SLCaps.SLCapability.ObjectMedia);
            if (capURL == null) {
                throw new IllegalStateException("ObjectMedia capability unavailable");
            }
            LLSDNode payload = new LLSDMap(new LLSDMap.LLSDMapEntry[]{
                    new LLSDMap.LLSDMapEntry("verb", new LLSDString("GET")),
                    new LLSDMap.LLSDMapEntry("object_id", new LLSDUUID(request.objectID)),
            });
            LLSDNode response = post(capURL, payload);
            if (response == null || response.keyExists("error")) {
                throw new IllegalStateException("ObjectMedia GET failed for " + request.objectID);
            }
            if (response.keyExists("object_id")) {
                UUID responded = response.byKey("object_id").asUUID();
                if (responded != null && !responded.equals(request.objectID)) {
                    throw new IllegalStateException("ObjectMedia response for wrong object");
                }
            }
            String version = response.keyExists("media_version")
                    ? response.byKey("media_version").asString() : null;
            SLMediaEntry[] entries = new SLMediaEntry[32];
            if (response.keyExists("object_media_data")) {
                LLSDNode data = response.byKey("object_media_data");
                int count = Math.min(32, data.getCount());
                for (int i = 0; i < count; i++) {
                    LLSDNode faceNode = data.byIndex(i);
                    // NB: LLSDNode.getCount() only works on
                    // arrays in this LLSD stack -- a face entry
                    // is a map, and an empty map means no media
                    // on that face.
                    if (faceNode instanceof LLSDMap
                            && !((LLSDMap) faceNode).entrySet().isEmpty()) {
                        entries[i] = SLMediaEntry.fromLLSD(faceNode);
                    }
                }
            }
            int mediaFaces = 0;
            for (SLMediaEntry e : entries) {
                if (e != null) {
                    mediaFaces++;
                }
            }
            // Delivery first: the diag line must never gate
            // it (DiagLog's writer touches storage, which is
            // exactly the kind of thing that can fail in odd
            // environments).
            notifyListeners(request.objectID, entries, version);
            try {
            } catch (Exception ignored) {
            }
        } catch (Exception e) {
            Debug.Warning(e);
            request.attempts++;
            if (request.attempts < MAX_ATTEMPTS) {
                this.queue.putIfAbsent(request.objectID, request);
            } else {
                this.failed.add(request.objectID);
            }
        } finally {
            this.inFlight.remove(request.objectID);
        }
    }

    private void notifyListeners(UUID objectID, SLMediaEntry[] entries, String version) {
        Set<WeakReference<MediaDataListener>> set = this.listeners.get(objectID);
        if (set == null) {
            return;
        }
        HashSet<MediaDataListener> live = new HashSet<>();
        synchronized (set) {
            for (WeakReference<MediaDataListener> ref : set) {
                MediaDataListener listener = ref.get();
                if (listener != null) {
                    live.add(listener);
                }
            }
        }
        for (MediaDataListener listener : live) {
            try {
                listener.onObjectMediaData(objectID, entries, version);
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    private LLSDNode post(String capURL, LLSDNode payload) throws Exception {
        CapFetcher fetcher = this.capFetcherOverride;
        if (fetcher != null) {
            return fetcher.post(capURL, payload);
        }
        return new LLSDXMLRequest().PerformRequest(capURL, payload);
    }

    private String capURL(SLCaps.SLCapability capability) {
        if (this.capFetcherOverride != null) {
            return "test://" + capability.name();
        }
        UserManager um = this.userManager;
        if (um == null) {
            return null;
        }
        SLAgentCircuit circuit = um.getActiveAgentCircuit();
        if (circuit == null || circuit.getCaps() == null) {
            return null;
        }
        return circuit.getCaps().getCapability(capability);
    }

    /** Distance from the agent's avatar to an object, via the
     *  circuit's object table; Float.MAX_VALUE when either
     *  end is unknown (such requests sort last). Public: the
     *  media surface manager shares the measure for its
     *  priority and audio-focus decisions. */
    public float distanceToAgent(UUID objectID) {
        try {
            UserManager um = this.userManager;
            if (um == null) {
                return Float.MAX_VALUE;
            }
            SLAgentCircuit circuit = um.getActiveAgentCircuit();
            if (circuit == null || circuit.getGridConnection() == null) {
                return Float.MAX_VALUE;
            }
            SLParcelInfo info = circuit.getGridConnection().parcelInfo;
            if (info == null) {
                return Float.MAX_VALUE;
            }
            SLObjectInfo object = info.allObjectsNearby.get(objectID);
            SLObjectInfo agent = info.getAgentAvatar();
            if (object == null || agent == null) {
                return Float.MAX_VALUE;
            }
            LLVector3 a = object.getAbsolutePosition();
            LLVector3 b = agent.getAbsolutePosition();
            if (a == null || b == null) {
                return Float.MAX_VALUE;
            }
            float dx = a.getX() - b.getX();
            float dy = a.getY() - b.getY();
            float dz = a.getZ() - b.getZ();
            return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        } catch (Exception e) {
            return Float.MAX_VALUE;
        }
    }

    // ---- rig-visible state ----
    public final boolean isFailedForTest(UUID objectID) {
        return this.failed.contains(objectID);
    }

    public final int queuedCountForTest() {
        return this.queue.size();
    }
}
