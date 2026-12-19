package com.lumiyaviewer.lumiya.res.geometry;

import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextureCache;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimCache.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0001\u000eB\u0015\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ0\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\n2\u0006\u0010\u000b\u001a\u00020\u00022\u0012\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\rH\u0014R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/geometry/PrimCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawablePrim;", "textureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;", "geometryCache", "Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache;", "(Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache;)V", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "PrimRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PrimCache extends ResourceMemoryCache<PrimCache.Key, DrawablePrim> {

    /* BUILD 9.45: wrapper cache key -- draw params plus
     * LOD tier. Detail deliberately does NOT enter
     * PrimDrawParams.equals (the 7.6 material-invalidation
     * dance and bakes rewear key on that identity); a tier
     * change is a new key, requested through the existing
     * stale-landing guards, old tier drawing until the new
     * DrawablePrim lands. */
    public static final class Key {
        public final PrimDrawParams drawParams;
        public final int lodTier;

        public Key(PrimDrawParams drawParams, int lodTier) {
            this.drawParams = drawParams;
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
                    && (this.drawParams == null
                            ? that.drawParams == null
                            : this.drawParams.equals(that.drawParams));
        }

        @Override
        public int hashCode() {
            return (this.drawParams == null ? 0
                    : this.drawParams.hashCode()) * 31 + this.lodTier;
        }
    }
    private final GeometryCache geometryCache;
    private final GLTextureCache textureCache;


    public PrimCache(GLTextureCache textureCache, GeometryCache geometryCache) {
        /* BUILD 9.74: 1536 unscaled -> 768 x heap scale S
         * (384/768/1152). Each retained prim pins its
         * geometry + face GL textures past their leaf
         * budgets; halving the base cap cuts that
         * transitive pinning while keeping a large
         * retained vicinity. */
        super(com.lumiyaviewer.lumiya.res.CachePolicy.scaledEntries("PrimCache", 768));
        Intrinsics.checkNotNullParameter(textureCache, "textureCache");
        Intrinsics.checkNotNullParameter(geometryCache, "geometryCache");
        this.textureCache = textureCache;
        this.geometryCache = geometryCache;
    }

    /* JADX INFO: compiled from: PrimCache.kt */
    @Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0002\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u0005B1\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u0002\u0012\u0012\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\f¢\u0006\u0002\u0010\rJ\u001a\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\b\u0010\u0016\u001a\u00020\u0011H\u0016J\b\u0010\u0017\u001a\u00020\u0011H\u0016J\b\u0010\u0018\u001a\u00020\u0011H\u0016R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/geometry/PrimCache$PrimRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawablePrim;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "glTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;", "geometryCache", "Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache;Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "geometry", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "OnResourceReady", "", "resource", "", "success", "", "cancelRequest", "execute", "run", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class PrimRequest extends ResourceRequest<PrimCache.Key, DrawablePrim> implements Runnable, ResourceConsumer {
        private volatile DrawableGeometry geometry;
        private final GeometryCache geometryCache;
        private final GLTextureCache glTextureCache;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PrimRequest(GLTextureCache glTextureCache, GeometryCache geometryCache, PrimCache.Key params, ResourceManager<PrimCache.Key, DrawablePrim> manager) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(glTextureCache, "glTextureCache");
            Intrinsics.checkNotNullParameter(geometryCache, "geometryCache");
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            this.glTextureCache = glTextureCache;
            this.geometryCache = geometryCache;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            if (!(resource instanceof DrawableGeometry)) {
                completeRequest(null);
            } else {
                this.geometry = (DrawableGeometry) resource;
                PrimComputeExecutor.INSTANCE.getInstance().execute(this);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            PrimComputeExecutor.INSTANCE.getInstance().remove(this);
            this.geometryCache.CancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            GeometryCache geometryCache = this.geometryCache;
            PrimVolumeParams volumeParams = getParams$app_debug().drawParams.getVolumeParams();
            Intrinsics.checkNotNull(volumeParams);
            geometryCache.RequestResource(new GeometryCache.Key(
                    volumeParams, getParams$app_debug().lodTier), this);
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                PrimDrawParams params$app_debug = getParams$app_debug().drawParams;
                DrawableGeometry drawableGeometry = this.geometry;
                Intrinsics.checkNotNull(drawableGeometry);
                completeRequest(new DrawablePrim(params$app_debug, drawableGeometry));
            } catch (Exception e) {
                completeRequest(null);
            }
        }
    }

    protected ResourceRequest<PrimCache.Key, DrawablePrim> CreateNewRequest(PrimCache.Key params, ResourceManager<PrimCache.Key, DrawablePrim> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        return new PrimRequest(this.textureCache, this.geometryCache, params, manager);
    }
}
