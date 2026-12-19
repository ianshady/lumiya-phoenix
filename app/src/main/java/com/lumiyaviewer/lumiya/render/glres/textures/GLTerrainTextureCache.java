package com.lumiyaviewer.lumiya.render.glres.textures;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.GLResourceCache;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.terrain.TerrainTextureCache;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchInfo;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLTerrainTextureCache.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u0014\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00040\u0001B\u0015\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0014J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0003H\u0014J \u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0012\u001a\u00020\u00022\u0006\u0010\u0010\u001a\u00020\u00032\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\u0018\u0010\u0015\u001a\u00020\u000b2\u0006\u0010\u0012\u001a\u00020\u00022\u0006\u0010\f\u001a\u00020\rH\u0014R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTerrainTextureCache;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceCache;", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "glLoadQueue", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "terrainTextureCache", "Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;Lcom/lumiyaviewer/lumiya/res/terrain/TerrainTextureCache;)V", "CancelRawResource", "", "resourceConsumer", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "GetResourceSize", "", "openJPEG", "LoadResource", "terrainPatchInfo", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "RequestRawResource", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLTerrainTextureCache extends GLResourceCache<TerrainPatchInfo, OpenJPEG, GLLoadedTexture> {
    private final TerrainTextureCache terrainTextureCache;

    /* BUILD 9.73: for DrawableStore.clearAllCaches. */
    public final TerrainTextureCache terrainTextureCache() {
        return this.terrainTextureCache;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLTerrainTextureCache(GLLoadQueue glLoadQueue, TerrainTextureCache terrainTextureCache) {
        super(glLoadQueue, glPolicy("GLTerrainTextureCache", 24, 64, 0, false, true));
        Intrinsics.checkNotNullParameter(glLoadQueue, "glLoadQueue");
        Intrinsics.checkNotNullParameter(terrainTextureCache, "terrainTextureCache");
        this.terrainTextureCache = terrainTextureCache;
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    protected void CancelRawResource(ResourceConsumer resourceConsumer) {
        Intrinsics.checkNotNullParameter(resourceConsumer, "resourceConsumer");
        this.terrainTextureCache.CancelRequest(resourceConsumer);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public int GetResourceSize(OpenJPEG openJPEG) {
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        return openJPEG.getLoadedSize();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public GLLoadedTexture LoadResource(TerrainPatchInfo terrainPatchInfo, OpenJPEG openJPEG, RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(terrainPatchInfo, "terrainPatchInfo");
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Debug.Printf("Terrain: Loading baked texture into GL", new Object[0]);
        return new GLLoadedTexture(renderContext, openJPEG);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public void RequestRawResource(TerrainPatchInfo terrainPatchInfo, ResourceConsumer resourceConsumer) {
        Intrinsics.checkNotNullParameter(terrainPatchInfo, "terrainPatchInfo");
        Intrinsics.checkNotNullParameter(resourceConsumer, "resourceConsumer");
        this.terrainTextureCache.RequestResource(terrainPatchInfo, resourceConsumer);
    }
}
