package com.lumiyaviewer.lumiya.res.terrain;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.terrain.TerrainPatchGeometry;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchHeightMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainGeometryCache.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0001\nB\u0005¢\u0006\u0002\u0010\u0004J0\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00062\u0006\u0010\u0007\u001a\u00020\u00022\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\tH\u0014¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/terrain/TerrainGeometryCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;", "Lcom/lumiyaviewer/lumiya/render/terrain/TerrainPatchGeometry;", "()V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "TerrainGeometryRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TerrainGeometryCache extends ResourceMemoryCache<TerrainPatchHeightMap, TerrainPatchGeometry> {

    public TerrainGeometryCache() {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.fixedBytes("TerrainGeometryCache", 8, 256,
                new com.google.common.cache.Weigher<TerrainPatchHeightMap, TerrainPatchGeometry>() {
                    @Override
                    public int weigh(TerrainPatchHeightMap k,
                            TerrainPatchGeometry v) {
                        return v == null ? 1 : v.retainedBytes();
                    }
                }, false));
    }

    /* JADX INFO: compiled from: TerrainGeometryCache.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u0004B!\u0012\u0006\u0010\u0005\u001a\u00020\u0002\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\nH\u0016J\b\u0010\f\u001a\u00020\nH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/terrain/TerrainGeometryCache$TerrainGeometryRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;", "Lcom/lumiyaviewer/lumiya/render/terrain/TerrainPatchGeometry;", "Ljava/lang/Runnable;", "heightMap", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "cancelRequest", "", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class TerrainGeometryRequest extends ResourceRequest<TerrainPatchHeightMap, TerrainPatchGeometry> implements Runnable {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TerrainGeometryRequest(TerrainPatchHeightMap heightMap, ResourceManager<TerrainPatchHeightMap, TerrainPatchGeometry> manager) {
            super(heightMap, manager);
            Intrinsics.checkNotNullParameter(heightMap, "heightMap");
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
                completeRequest(new TerrainPatchGeometry(getParams$app_debug()));
            } catch (Exception e) {
                Debug.Warning(e);
                completeRequest(null);
            }
        }
    }

    protected ResourceRequest<TerrainPatchHeightMap, TerrainPatchGeometry> CreateNewRequest(TerrainPatchHeightMap params, ResourceManager<TerrainPatchHeightMap, TerrainPatchGeometry> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new TerrainGeometryRequest(params, manager);
    }
}
