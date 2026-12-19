package com.lumiyaviewer.lumiya.render.glres.textures;

import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.GLResourceCache;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.text.DrawableTextBitmap;
import com.lumiyaviewer.lumiya.res.text.DrawableTextCache;
import com.lumiyaviewer.lumiya.res.text.DrawableTextParams;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLTextTextureCache.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u0014\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00040\u0001B\u0015\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0014J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0003H\u0014J \u0010\u0011\u001a\u00020\u00042\u0006\u0010\u0012\u001a\u00020\u00022\u0006\u0010\u0010\u001a\u00020\u00032\u0006\u0010\u0013\u001a\u00020\u0014H\u0014J\u0018\u0010\u0015\u001a\u00020\u000b2\u0006\u0010\u0012\u001a\u00020\u00022\u0006\u0010\f\u001a\u00020\rH\u0014R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextTextureCache;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceCache;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextParams;", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextBitmap;", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTextTexture;", "glLoadQueue", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "drawableTextCache", "Lcom/lumiyaviewer/lumiya/res/text/DrawableTextCache;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;Lcom/lumiyaviewer/lumiya/res/text/DrawableTextCache;)V", "CancelRawResource", "", "resourceConsumer", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "GetResourceSize", "", "drawableTextBitmap", "LoadResource", "drawableTextParams", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "RequestRawResource", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLTextTextureCache extends GLResourceCache<DrawableTextParams, DrawableTextBitmap, GLLoadedTextTexture> {
    private final DrawableTextCache drawableTextCache;

    /* BUILD 9.73: for DrawableStore.clearAllCaches. */
    public final DrawableTextCache drawableTextCache() {
        return this.drawableTextCache;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLTextTextureCache(GLLoadQueue glLoadQueue, DrawableTextCache drawableTextCache) {
        super(glLoadQueue, glPolicy("GLTextTextureCache", 8, 512, 0, false, true));
        Intrinsics.checkNotNullParameter(glLoadQueue, "glLoadQueue");
        Intrinsics.checkNotNullParameter(drawableTextCache, "drawableTextCache");
        this.drawableTextCache = drawableTextCache;
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    protected void CancelRawResource(ResourceConsumer resourceConsumer) {
        Intrinsics.checkNotNullParameter(resourceConsumer, "resourceConsumer");
        this.drawableTextCache.CancelRequest(resourceConsumer);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public int GetResourceSize(DrawableTextBitmap drawableTextBitmap) {
        Intrinsics.checkNotNullParameter(drawableTextBitmap, "drawableTextBitmap");
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public GLLoadedTextTexture LoadResource(DrawableTextParams drawableTextParams, DrawableTextBitmap drawableTextBitmap, RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(drawableTextParams, "drawableTextParams");
        Intrinsics.checkNotNullParameter(drawableTextBitmap, "drawableTextBitmap");
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        return new GLLoadedTextTexture(renderContext, drawableTextBitmap.getBitmap(), drawableTextBitmap.getBaselineOffset());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceCache
    public void RequestRawResource(DrawableTextParams drawableTextParams, ResourceConsumer resourceConsumer) {
        Intrinsics.checkNotNullParameter(drawableTextParams, "drawableTextParams");
        Intrinsics.checkNotNullParameter(resourceConsumer, "resourceConsumer");
        this.drawableTextCache.RequestResource(drawableTextParams, resourceConsumer);
    }
}
