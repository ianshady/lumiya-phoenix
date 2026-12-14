package com.lumiyaviewer.lumiya.render.drawable;

import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLCleanable;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextureCache;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableFaceTexture.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\b\u0010\r\u001a\u00020\u000eH\u0016J\u000e\u0010\u000f\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0011J\u001a\u0010\u0012\u001a\u00020\u000e2\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\tH\u0016J\u0006\u0010\b\u001a\u00020\tR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "Lcom/lumiyaviewer/lumiya/render/glres/GLCleanable;", "drawableTextureParams", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "(Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;)V", "glTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextureCache;", "hasAlphaLayer", "", "loadedTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "textureRequested", "GLCleanup", "", "GLDraw", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "OnResourceReady", "resource", "", "success", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableFaceTexture implements ResourceConsumer, GLCleanable {
    private final DrawableTextureParams drawableTextureParams;
    private GLTextureCache glTextureCache;
    private volatile boolean hasAlphaLayer;
    /* BUILD 9.30: Firestorm alpha-mask histogram verdict
     * of the loaded texture (AlphaMaskPolicy). */
    private volatile boolean alphaMask;
    private volatile GLLoadedTexture loadedTexture;
    private boolean textureRequested;

    public DrawableFaceTexture(DrawableTextureParams drawableTextureParams) {
        Intrinsics.checkNotNullParameter(drawableTextureParams, "drawableTextureParams");
        this.drawableTextureParams = drawableTextureParams;
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLCleanable
    public void GLCleanup() {
        GLTextureCache gLTextureCache = this.glTextureCache;
        if (gLTextureCache != null) {
            gLTextureCache.CancelRequest(this);
        }
        this.textureRequested = false;
        this.loadedTexture = null;
        this.hasAlphaLayer = false;
        this.alphaMask = false;
    }

    public final boolean GLDraw(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        // BUILD 8.0-diag (web media, Phase 1): texture-ID
        // substitution. If a live media surface owns this
        // face's diffuse texture ID (a MOAP face, or any face
        // showing the parcel MediaID), the surface's dynamic
        // texture binds instead of the static one -- the
        // reference's own keying. No live surface, a blocked
        // (DRM/black) surface, or the master media toggle off
        // all fall through to the static texture below, which
        // is the face's placeholder.
        if (this.drawableTextureParams.getTextureClass() == TextureClass.Prim
                && this.drawableTextureParams.getAvatarUUID() == null
                && MediaSurfaceManager.INSTANCE.bindMediaTexture(
                        renderContext, this.drawableTextureParams.getUuid())) {
            return true;
        }
        GLLoadedTexture loadedTexture = this.loadedTexture;
        if (loadedTexture != null) {
            loadedTexture.GLDraw();
            return true;
        }
        if (this.textureRequested) {
            return false;
        }
        this.textureRequested = true;
        this.glTextureCache = renderContext.getDrawableStore().glTextureCache;
        renderContext.getGlResourceManager().addCleanable(this);
        GLTextureCache gLTextureCache = this.glTextureCache;
        Intrinsics.checkNotNull(gLTextureCache);
        gLTextureCache.RequestResource(this.drawableTextureParams, this);
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object resource, boolean success) {
        if (resource instanceof GLLoadedTexture) {
            this.loadedTexture = (GLLoadedTexture) resource;
            this.hasAlphaLayer = ((GLLoadedTexture) resource).getHasAlphaLayer();
            this.alphaMask = ((GLLoadedTexture) resource).isAlphaMask();
        } else if (resource == null) {
            this.loadedTexture = null;
            this.hasAlphaLayer = false;
            this.alphaMask = false;
            if (!success) {
                this.textureRequested = false;
            }
        }
    }

    /* JADX INFO: renamed from: hasAlphaLayer, reason: from getter */
    public final boolean getHasAlphaLayer() {
        return this.hasAlphaLayer;
    }

    /* BUILD 9.30: whether this face's texture qualifies for
     * Firestorm auto alpha-mask routing. A live media
     * surface substituting for the placeholder texture
     * disqualifies: the placeholder's histogram says
     * nothing about the media frame. */
    public final boolean isAlphaMask() {
        if (!this.alphaMask) {
            return false;
        }
        return !(this.drawableTextureParams.getTextureClass() == TextureClass.Prim
                && this.drawableTextureParams.getAvatarUUID() == null
                && MediaSurfaceManager.INSTANCE.hasLiveSurface(
                        this.drawableTextureParams.getUuid()));
    }

    /* BUILD 39 (release line): params accessor for TextureRefresher. */
    public final DrawableTextureParams getDrawableTextureParams() {
        return this.drawableTextureParams;
    }

}
