package com.lumiyaviewer.lumiya.res.geometry;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.spatial.LodTier;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.res.mesh.MeshCache;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GeometryCache.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0003\f\r\u000eB\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J0\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b2\u0006\u0010\t\u001a\u00020\u00022\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u000bH\u0014R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "meshCache", "Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;", "(Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;)V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "MeshGeometryRequest", "SculptGeometryRequest", "SimpleGeometryRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GeometryCache extends ResourceMemoryCache<GeometryCache.Key, DrawableGeometry> {

    /* BUILD 9.45: wrapper cache key -- volume params plus
     * LOD tier. Detail deliberately does NOT enter
     * PrimVolumeParams.equals (material invalidation, bakes
     * rewear and TE churn key on that identity); mixed
     * tiers of one asset coexist here and weak values
     * release a tier when nothing references it. */
    public static final class Key {
        public final PrimVolumeParams volumeParams;
        public final int lodTier;

        public Key(PrimVolumeParams volumeParams, int lodTier) {
            this.volumeParams = volumeParams;
            this.lodTier = lodTier;
        }

        @Override
        public boolean equals(Object other) {
            if (other == this) {
                return true;
            }
            if (!(other instanceof Key)) {
                return false;
            }
            Key that = (Key) other;
            return this.lodTier == that.lodTier
                    && (this.volumeParams == null
                            ? that.volumeParams == null
                            : this.volumeParams.equals(that.volumeParams));
        }

        @Override
        public int hashCode() {
            return (this.volumeParams == null ? 0
                    : this.volumeParams.hashCode()) * 31 + this.lodTier;
        }
    }

    /* BUILD 9.45: rigged-ness registry, keyed by mesh
     * asset UUID, recorded when a MeshData lands here.
     * Dynamic LOD may tier a mesh prim only once its asset
     * is KNOWN non-rigged: until then (and forever for
     * rigged assets) the tier guard pins FULL, so no
     * LOD-driven MeshData identity ever reaches the
     * joint-override fold, animesh or LaraX paths.
     * Bounded LRU; an evicted asset simply re-proves
     * itself at FULL on next sight. */
    private static final java.util.Map<UUID, Boolean> RIGGED_BY_MESH =
            java.util.Collections.synchronizedMap(
                    new java.util.LinkedHashMap<UUID, Boolean>(256, 0.75f, true) {
                        @Override
                        protected boolean removeEldestEntry(
                                java.util.Map.Entry<UUID, Boolean> eldest) {
                            return size() > 4096;
                        }
                    });

    public static boolean isKnownNonRiggedMesh(UUID meshId) {
        if (meshId == null) {
            return false;
        }
        Boolean rigged = RIGGED_BY_MESH.get(meshId);
        return rigged != null && !rigged.booleanValue();
    }

    static void recordMeshRigged(UUID meshId, boolean rigged) {
        if (meshId != null) {
            RIGGED_BY_MESH.put(meshId, Boolean.valueOf(rigged));
        }
    }
    private final MeshCache meshCache;

    public GeometryCache(MeshCache meshCache) {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.scaledBytes("GeometryCache", 64, 2048,
                new com.google.common.cache.Weigher<Key, DrawableGeometry>() {
                    @Override
                    public int weigh(Key k, DrawableGeometry v) {
                        return v == null ? 1 : v.retainedBytes();
                    }
                }));
        Intrinsics.checkNotNullParameter(meshCache, "meshCache");
        this.meshCache = meshCache;
    }


    /* JADX INFO: compiled from: GeometryCache.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u0005B)\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0002\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\n¢\u0006\u0002\u0010\u000bJ\u001a\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\b\u0010\u0014\u001a\u00020\u000fH\u0016J\b\u0010\u0015\u001a\u00020\u000fH\u0016J\b\u0010\u0016\u001a\u00020\u000fH\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache$MeshGeometryRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "meshCache", "Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "meshData", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshData;", "OnResourceReady", "", "resource", "", "success", "", "cancelRequest", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class MeshGeometryRequest extends ResourceRequest<GeometryCache.Key, DrawableGeometry> implements Runnable, ResourceConsumer {
        private final MeshCache meshCache;
        private volatile MeshData meshData;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MeshGeometryRequest(MeshCache meshCache, GeometryCache.Key params, ResourceManager<GeometryCache.Key, DrawableGeometry> manager) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(meshCache, "meshCache");
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            this.meshCache = meshCache;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            if (!(resource instanceof MeshData)) {
                completeRequest(null);
            } else {
                this.meshData = (MeshData) resource;
                recordMeshRigged(getParams$app_debug().volumeParams.SculptID,
                        this.meshData.isRiggedMesh());
                PrimComputeExecutor.INSTANCE.getInstance().execute(this);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            PrimComputeExecutor.INSTANCE.getInstance().remove(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            MeshCache meshCache = this.meshCache;
            UUID uuid = getParams$app_debug().volumeParams.SculptID;
            Intrinsics.checkNotNull(uuid);
            int ceiling = GlobalOptions.INSTANCE.getInstance()
                    .meshRendering.ordinal();
            meshCache.RequestResource(new MeshCache.Key(uuid,
                    LodTier.meshOrdinal(ceiling,
                            getParams$app_debug().lodTier)), this);
        }

        @Override // java.lang.Runnable
        public void run() {
            int sampleToken9136 = com.lumiyaviewer.lumiya
                    .render.Perf9136.begin(
                    com.lumiyaviewer.lumiya.render.Perf9136
                            .CAT_GEOMETRY_BUILD);
            try {
                MeshData meshData = this.meshData;
                Intrinsics.checkNotNull(meshData);
                completeRequest(new DrawableGeometry(meshData));
            } catch (Exception e) {
                completeRequest(null);
            } finally {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .end(sampleToken9136);
            }
        }
    }

    /* JADX INFO: compiled from: GeometryCache.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u0005B!\u0012\u0006\u0010\u0006\u001a\u00020\u0002\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b¢\u0006\u0002\u0010\tJ\u001a\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\b\u0010\u0014\u001a\u00020\u000fH\u0016J\b\u0010\u0015\u001a\u00020\u000fH\u0016J\b\u0010\u0016\u001a\u00020\u000fH\u0016R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache$SculptGeometryRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "sculptData", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "sculptTextureParams", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "OnResourceReady", "", "resource", "", "success", "", "cancelRequest", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SculptGeometryRequest extends ResourceRequest<GeometryCache.Key, DrawableGeometry> implements Runnable, ResourceConsumer {
        private volatile OpenJPEG sculptData;
        private final DrawableTextureParams sculptTextureParams;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SculptGeometryRequest(GeometryCache.Key params, ResourceManager<GeometryCache.Key, DrawableGeometry> manager) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            DrawableTextureParams.Companion companion = DrawableTextureParams.INSTANCE;
            UUID uuid = getParams$app_debug().volumeParams.SculptID;
            Intrinsics.checkNotNull(uuid);
            this.sculptTextureParams = companion.create(uuid, TextureClass.Sculpt);
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            if (!(resource instanceof OpenJPEG)) {
                completeRequest(null);
            } else {
                this.sculptData = (OpenJPEG) resource;
                PrimComputeExecutor.INSTANCE.getInstance().execute(this);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            PrimComputeExecutor.INSTANCE.getInstance().remove(this);
            TextureCache.INSTANCE.getInstance().CancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            TextureCache.INSTANCE.getInstance().RequestResource(this.sculptTextureParams, this);
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                GeometryCache.Key key = getParams$app_debug();
                OpenJPEG openJPEG = this.sculptData;
                Intrinsics.checkNotNull(openJPEG);
                completeRequest(new DrawableGeometry(key.volumeParams,
                        openJPEG, key.lodTier));
            } catch (Exception e) {
                completeRequest(null);
            }
        }
    }

    /* JADX INFO: compiled from: GeometryCache.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u0004B!\u0012\u0006\u0010\u0005\u001a\u00020\u0002\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\nH\u0016J\b\u0010\f\u001a\u00020\nH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache$SimpleGeometryRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "Ljava/lang/Runnable;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "cancelRequest", "", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SimpleGeometryRequest extends ResourceRequest<GeometryCache.Key, DrawableGeometry> implements Runnable {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SimpleGeometryRequest(GeometryCache.Key params, ResourceManager<GeometryCache.Key, DrawableGeometry> manager) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            PrimComputeExecutor.INSTANCE.getInstance().remove(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            PrimComputeExecutor.INSTANCE.getInstance().execute(this);
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                completeRequest(new DrawableGeometry(getParams$app_debug().volumeParams, null, getParams$app_debug().lodTier));
            } catch (Exception e) {
                completeRequest(null);
            }
        }
    }

    protected ResourceRequest<GeometryCache.Key, DrawableGeometry> CreateNewRequest(GeometryCache.Key params, ResourceManager<GeometryCache.Key, DrawableGeometry> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        if (params.volumeParams.isMesh()) {
            return new MeshGeometryRequest(this.meshCache, params, manager);
        }
        return params.volumeParams.isSculpt() ? new SculptGeometryRequest(params, manager) : new SimpleGeometryRequest(params, manager);
    }
}
