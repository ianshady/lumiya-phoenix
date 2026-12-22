package com.lumiyaviewer.lumiya.render.glres.textures;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.GLResourceCache;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import java.io.File;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLTextureCache.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u0014\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00040\u0001B\r\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0014J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0003H\u0014J \u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\u00022\u0006\u0010\u000e\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u0012H\u0014J\u0018\u0010\u0013\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u00022\u0006\u0010\n\u001a\u00020\u000bH\u0014¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceCache;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "glLoadQueue", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;)V", "CancelRawResource", "", "resourceConsumer", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "GetResourceSize", "", "openJPEG", "LoadResource", "drawableTextureParams", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "RequestRawResource", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLTextureCache extends GLResourceCache<DrawableTextureParams, OpenJPEG, GLLoadedTexture> {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLTextureCache(GLLoadQueue glLoadQueue) {
        super(glLoadQueue, glPolicy("GLTextureCache", 192, 1024, 16, true, false));
        Intrinsics.checkNotNullParameter(glLoadQueue, "glLoadQueue");
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    protected void CancelRawResource(ResourceConsumer resourceConsumer) {
        Intrinsics.checkNotNullParameter(resourceConsumer, "resourceConsumer");
        TextureCache.INSTANCE.getInstance().CancelRequest(resourceConsumer);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public int GetResourceSize(OpenJPEG openJPEG) {
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        return openJPEG.getLoadedSize();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public GLLoadedTexture LoadResource(DrawableTextureParams drawableTextureParams, OpenJPEG openJPEG, RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(drawableTextureParams, "drawableTextureParams");
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.99: never upload/cache an invalid decoded
         * image as a blank success; a null load completes
         * as the ordinary failure and holders re-request
         * (TextureCache eviction heals the disk entry). */
        if (!TextureCache.isValidDecoded(openJPEG)) {
            return null;
        }
        // BUILD 9.47: ETC2 alpha candidate = Prim class
        // with the Compressed textures setting on (ETC1
        // parity). Baked/Sculpt/Terrain/Asset params take
        // the same funnel but are never candidates; the
        // ES3-immutable and error-bound gates live in
        // GLLoadedTexture / Etc2AlphaEncoder.
        /* BUILD 9.93: no ETC2/ASTC sidecar encode at
         * <=128 px. HQ-off decodes Prim textures to ~128,
         * and every alpha texture then paid a fresh CPU
         * mip-chain encode + sidecar write (the sidecar
         * key embeds dimensions, so the warm HQ sidecar
         * was useless) through the single load thread --
         * the HQ-off FPS drop. At this size an
         * uncompressed upload is <=64 KiB and
         * glGenerateMipmap fills the chain; the encode
         * cost far exceeds the memory saved, and alpha
         * stays exact. */
        boolean etc2Candidate = drawableTextureParams.getTextureClass() == TextureClass.Prim
                && GlobalOptions.INSTANCE.getInstance().compressedTextures
                && Math.max(openJPEG.width, openJPEG.height) > 128;
        File etc2CacheFile = etc2Candidate
                ? TextureCache.INSTANCE.getInstance().getEtc2CacheFile(
                        drawableTextureParams, openJPEG.width, openJPEG.height)
                : null;
        // BUILD 9.75: ASTC selector. GLLoadedTexture tries
        // ASTC 6x6 first when selected and the GPU exposes
        // it, and falls back to the ETC2 chain above on any
        // miss (no extension, error-gate rejection).
        boolean astcSelected = etc2Candidate
                && GlobalOptions.INSTANCE.getInstance().textureCompressionAstc;
        File astcCacheFile = astcSelected
                ? TextureCache.INSTANCE.getInstance().getAstcCacheFile(
                        drawableTextureParams, openJPEG.width, openJPEG.height)
                : null;
        return new GLLoadedTexture(renderContext, openJPEG, etc2Candidate,
                etc2CacheFile, astcSelected, astcCacheFile,
                drawableTextureParams.getUuid(),
                TextureCache.refreshEpoch(drawableTextureParams.getUuid()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public void RequestRawResource(DrawableTextureParams drawableTextureParams, ResourceConsumer resourceConsumer) {
        Intrinsics.checkNotNullParameter(drawableTextureParams, "drawableTextureParams");
        Intrinsics.checkNotNullParameter(resourceConsumer, "resourceConsumer");
        TextureCache.INSTANCE.getInstance().RequestResource(drawableTextureParams, resourceConsumer);
    }
}
