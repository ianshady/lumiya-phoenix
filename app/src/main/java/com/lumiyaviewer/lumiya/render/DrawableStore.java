package com.lumiyaviewer.lumiya.render;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTerrainTextureCache;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextTextureCache;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextureCache;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.geometry.GeometryCache;
import com.lumiyaviewer.lumiya.res.geometry.PrimCache;
import com.lumiyaviewer.lumiya.res.mesh.MeshCache;
import com.lumiyaviewer.lumiya.res.terrain.TerrainGeometryCache;
import com.lumiyaviewer.lumiya.res.terrain.TerrainTextureCache;
import com.lumiyaviewer.lumiya.res.text.DrawableTextCache;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableStore.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u0001¢\u0006\u0002\u0010\u000bJ\u0010\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010%R\u001c\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000f0\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u00110\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\u00138\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u0004\u0018\u00010\u00158\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u00020\u00178\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u00020\u00198\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u00020\u001b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u00020\u001d8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u00020\u001f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u00020!8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "", "glLoadQueue", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "hasGL20", "", "avatarCountLimit", "", "hasTerrainTextureCache", "textTextureCacheSize", "spatialIndexToken", "(Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;ZIZILjava/lang/Object;)V", "drawableAvatarCache", "Lcom/google/common/cache/LoadingCache;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "drawableAvatarStubCache", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "geometryCache", "Lcom/lumiyaviewer/lumiya/res/geometry/GeometryCache;", "glTerrainTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTerrainTextureCache;", "glTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;", "meshCache", "Lcom/lumiyaviewer/lumiya/res/mesh/MeshCache;", "primCache", "Lcom/lumiyaviewer/lumiya/res/geometry/PrimCache;", "spatialObjectIndex", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;", "terrainGeometryCache", "Lcom/lumiyaviewer/lumiya/res/terrain/TerrainGeometryCache;", "textTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextTextureCache;", "setMeshCapURL", "", "meshCapURL", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableStore {
    public final LoadingCache<SLObjectAvatarInfo, DrawableAvatar> drawableAvatarCache;
    public final LoadingCache<SLObjectAvatarInfo, DrawableAvatarStub> drawableAvatarStubCache;
    public final GeometryCache geometryCache;
    public final GLTerrainTextureCache glTerrainTextureCache;
    public final GLTextureCache glTextureCache;
    public final boolean hasGL20;
    public final MeshCache meshCache;
    public final PrimCache primCache;
    public final SpatialObjectIndex spatialObjectIndex;
    public final TerrainGeometryCache terrainGeometryCache;
    public final GLTextTextureCache textTextureCache;

    public DrawableStore(GLLoadQueue glLoadQueue, boolean hasGL20, int avatarCountLimit, boolean hasTerrainTextureCache, int textTextureCacheSize, Object spatialIndexToken) {
        GLTerrainTextureCache gLTerrainTextureCache;
        Intrinsics.checkNotNullParameter(glLoadQueue, "glLoadQueue");
        this.hasGL20 = hasGL20;
        this.terrainGeometryCache = new TerrainGeometryCache();
        /* BUILD 9.73: strong values + maximumSize (spec
         * 3.2). Strong keys, not weakKeys: DrawableAvatar
         * strongly references its SLObjectAvatarInfo key,
         * so weakKeys+strongValues would retain departed
         * avatars until size eviction anyway. Full =
         * avatarCountLimit + 4 (tight: one avatar pins its
         * linksets transitively), stub = 32. Eviction is
         * the only exit; a new SLObjectAvatarInfo instance
         * is a new entry (identity semantics unchanged).
         * BUILD 9.74: gated on strong_cache_enabled so
         * the kill switch is a true revert. The capped
         * strong avatar cache
         * could evict the live own avatar -- the draw-list
         * entry holds it only weakly and never touched
         * recency -- forcing skeleton/attachment rebuild
         * mid-session. Off restores 9.71 weakKeys/
         * weakValues exactly. */
        /* BUILD 9.108: cap covers full limit + simplified
         * band (SIMPLIFIED_EXTRA_CAP=12) so simplified
         * bodies do not evict full avatars (or self) from
         * the strong cache; recency is touched per rebuild
         * for every drawn avatar. */
        CacheBuilder<Object, Object> avatarBuilder =
                ResourceMemoryCache.strongCacheEnabled()
                        ? CacheBuilder.newBuilder()
                                .maximumSize(Math.min(avatarCountLimit + 16L, 80L))
                        : CacheBuilder.newBuilder()
                                .weakKeys().weakValues();
        LoadingCache loadingCacheBuild = avatarBuilder.build(new CacheLoader<SLObjectAvatarInfo, DrawableAvatar>() { // from class: com.lumiyaviewer.lumiya.render.DrawableStore$drawableAvatarCache$1
            @Override // com.google.common.cache.CacheLoader
            public DrawableAvatar load(SLObjectAvatarInfo objectAvatarInfo) {
                Intrinsics.checkNotNullParameter(objectAvatarInfo, "objectAvatarInfo");
                return objectAvatarInfo.getAvatarVisualState().createDrawableAvatar(DrawableStore.this);
            }
        });
        Intrinsics.checkNotNullExpressionValue(loadingCacheBuild, "build(...)");
        this.drawableAvatarCache = loadingCacheBuild;
        CacheBuilder<Object, Object> stubBuilder =
                ResourceMemoryCache.strongCacheEnabled()
                        ? CacheBuilder.newBuilder().maximumSize(32L)
                        : CacheBuilder.newBuilder()
                                .weakKeys().weakValues();
        LoadingCache loadingCacheBuild2 = stubBuilder.build(new CacheLoader<SLObjectAvatarInfo, DrawableAvatarStub>() { // from class: com.lumiyaviewer.lumiya.render.DrawableStore$drawableAvatarStubCache$1
            @Override // com.google.common.cache.CacheLoader
            public DrawableAvatarStub load(SLObjectAvatarInfo objectAvatarInfo) {
                Intrinsics.checkNotNullParameter(objectAvatarInfo, "objectAvatarInfo");
                return objectAvatarInfo.getAvatarVisualState().createDrawableAvatarStub(DrawableStore.this);
            }
        });
        Intrinsics.checkNotNullExpressionValue(loadingCacheBuild2, "build(...)");
        this.drawableAvatarStubCache = loadingCacheBuild2;
        this.meshCache = new MeshCache();
        this.geometryCache = new GeometryCache(this.meshCache);
        this.glTextureCache = new GLTextureCache(glLoadQueue);
        this.textTextureCache = new GLTextTextureCache(glLoadQueue, new DrawableTextCache(textTextureCacheSize));
        this.primCache = new PrimCache(this.glTextureCache, this.geometryCache);
        this.spatialObjectIndex = new SpatialObjectIndex(this, avatarCountLimit);
        /* BUILD 9.93: always construct the terrain texture
         * cache. The terrain_textures setting is now live
         * (DrawableTerrainPatch gates request/draw on
         * GlobalOptions.terrainTextures), so turning it off
         * no longer needs a RenderContext recreation --
         * whose cold-start reload storm was the FPS drop
         * blamed on the toggle -- and turning it back on
         * (or Adaptive releasing) re-textures in place.
         * hasTerrainTextureCache is retained in the
         * signature for call-site compatibility. */
        gLTerrainTextureCache = new GLTerrainTextureCache(glLoadQueue, new TerrainTextureCache());
        this.glTerrainTextureCache = gLTerrainTextureCache;
        SpatialIndex.INSTANCE.getInstance().EnableObjectIndex(this.spatialObjectIndex, spatialIndexToken);
    }

    /* BUILD 9.73: drop every per-store retained result.
     * Called on renderer shutdown BEFORE GL Flush (spec
     * 4.2): with strong values a stray store reference
     * would otherwise pin dead-context GL handles, and a
     * later hit could deliver them. Clearing first drops
     * cache refs so phantom refs can fire against the
     * still-current context. Singleton TextureCache /
     * AnimationCache are context-free and not cleared. */
    public final void clearAllCaches() {
        this.drawableAvatarCache.invalidateAll();
        this.drawableAvatarStubCache.invalidateAll();
        this.primCache.clearAll();
        this.geometryCache.clearAll();
        this.meshCache.clearAll();
        this.glTextureCache.clearAll();
        this.textTextureCache.clearAll();
        this.textTextureCache.drawableTextCache().clearAll();
        this.terrainGeometryCache.clearAll();
        this.glTerrainTextureCache.clearAll();
        this.glTerrainTextureCache.terrainTextureCache().clearAll();
    }

    public final void setMeshCapURL(String meshCapURL) {
        this.meshCache.setCapURL(meshCapURL);
    }
}
