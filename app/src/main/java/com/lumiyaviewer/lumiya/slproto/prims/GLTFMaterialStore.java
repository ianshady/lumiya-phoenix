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

    /** BUILD 9.80: record a failed material, forgetting
     * the eldest failures beyond MAX_FAILED_MATERIALS. */
    public static void addFailedMaterial(UUID assetID) {
        synchronized (failedOrder) {
            if (!failed.add(assetID)) {
                return;
            }
            failedOrder.addLast(assetID);
            while (failedOrder.size() > MAX_FAILED_MATERIALS) {
                failed.remove(failedOrder.pollFirst());
            }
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
    }

    public final void registerObject(int localID, UUID objectUUID, MaterialListener listener, Collection<UUID> materialIDs) {
        Intrinsics.checkNotNullParameter(objectUUID, "objectUUID");
        Intrinsics.checkNotNullParameter(listener, "listener");
        Intrinsics.checkNotNullParameter(materialIDs, "materialIDs");
        if (localID != 0) {
            localToUUID.put(Integer.valueOf(localID), objectUUID);
            ConcurrentHashMap<Integer, GLTFMaterial> concurrentHashMapRemove = pendingOverrides.remove(Integer.valueOf(localID));
            if (concurrentHashMapRemove != null) {
                overrides.put(objectUUID, concurrentHashMapRemove);
            }
        }
        for (UUID id : materialIDs) {
            if (!Intrinsics.areEqual(id, GLTFMaterial.INSTANCE.getOVERRIDE_NULL_UUID())) {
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
        if (baseAssetID == null || Intrinsics.areEqual(baseAssetID, GLTFMaterial.INSTANCE.getOVERRIDE_NULL_UUID())) {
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
        return "resolved=" + resolved.size()
                + " failed=" + failed.size()
                + " inFlight=" + inFlight.size()
                + " listeners=" + listeners.size()
                + " overrides=" + overrides.size()
                + " pendingOverrides="
                + pendingOverrides.size();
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
        if (resolved.containsKey(assetID) || failed.contains(assetID) || !inFlight.add(assetID)) {
            return;
        }
        UserManager manager = userManager;
        if (manager == null) {
            inFlight.remove(assetID);
            return;
        }
        AssetKey key = AssetKey.INSTANCE.createAssetKey(null, null, assetID, 24);
        Debug.Printf("GLTF: fetching material asset %s", assetID);
        try {
            manager.getAssetResponseCacher().getPool().subscribe(key, null, new AnonymousClass1(assetID), new Subscription.OnError() { // from class: com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore.ensureFetch.2
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
                public void onError(Throwable error) {
                    Intrinsics.checkNotNullParameter(error, "error");
                    GLTFMaterialStore.inFlight.remove(assetID);
                    Debug.Printf("GLTF: material asset %s fetch error: %s", assetID, error.toString());
                    GLTFMaterialStore.addFailedMaterial(assetID);
                    GLTFMaterialStore.INSTANCE.notifyListeners(assetID);
                }
            });
        } catch (Exception e) {
            inFlight.remove(assetID);
            Debug.Warning(e);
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
            GLTFMaterialStore.addFailedMaterial(this.$assetID);
            GLTFMaterialStore.INSTANCE.notifyListeners(this.$assetID);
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
        GLTFMaterial material = GLTFMaterial.INSTANCE.fromAssetJSON(extractGLTFJson(bytes));
        if (material == null) {
            Debug.Printf("GLTF: material asset %s did not parse as glTF JSON", assetID);
            addFailedMaterial(assetID);
        } else {
            Debug.Printf("GLTF: material %s resolved: baseColorTex=%s alphaMode=%d doubleSided=%s", assetID, material.getBaseColorTexture(), Integer.valueOf(material.getAlphaMode()), Boolean.valueOf(material.getDoubleSided()));
            resolved.put(assetID, material);
        }
        notifyListeners(assetID);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void notifyListeners(UUID assetID) {
        Set<WeakReference<MaterialListener>> set = listeners.get(assetID);
        if (set == null) {
            return;
        }
        ArrayList dead = new ArrayList();
        for (WeakReference<MaterialListener> weakReference : set) {
            MaterialListener listener = weakReference.get();
            if (listener == null) {
                dead.add(weakReference);
            } else {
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
