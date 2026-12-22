package com.lumiyaviewer.lumiya.render.drawable;

import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLCleanable;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextureCache;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
    /* BUILD 9.34: loaded texture's alpha channel is 255
     * at every texel (no transparency information). */
    private volatile boolean alphaOpaque;
    /* BUILD 9.36: the alpha verdicts above are sticky --
     * overwritten only when a new texture lands, never
     * cleared on unload (GLCleanup / null delivery).
     * Classification reads them per frame; zeroing them on
     * unload flipped a sheer applier layer from the blended
     * pass to opaque mid-reload, where its unloaded
     * placeholder geometry drew solid white over the skin
     * (LaraX layer vanishing seconds after re-wear).
     * Firestorm's pool comes from TE + image components,
     * assigned at drawable update and never reset by
     * discard; sticky verdicts are the equivalent.
     * everLoaded records that a verdict was ever observed
     * (landed here, or seeded from the cache below), which
     * is what licenses suppressing the placeholder. */
    private volatile boolean everLoaded;
    /* BUILD 9.93: max dimension of the decode that
     * produced the sticky verdicts. A ~128px HQ-off
     * decode averages alpha edges and can flip an
     * alpha-mask texture to blended pass 2 (sustained
     * overdraw); it must not overwrite a verdict from
     * a larger decode. */
    private volatile int verdictDimension;
    private volatile GLLoadedTexture loadedTexture;
    /* BUILD 9.78: refresh-epoch stamps. requestedEpoch is
     * captured when GLDraw issues the request;
     * loadedRefreshEpoch copies it when a texture lands.
     * A manual texture refresh bumps the per-texture epoch
     * (TextureCache.bumpRefreshEpoch); a landed texture
     * whose stamp no longer matches was requested before
     * that refresh and is dropped on the next draw
     * (dropStaleLoadedTexture), however the refresh raced
     * the render frame. */
    private volatile long requestedEpoch;
    private volatile long loadedRefreshEpoch;
    private volatile boolean textureRequested; // BUILD 9.96: cross-thread
    /* BUILD 9.73: last cache-recency touch (spec 5). */
    private long lastTouchMs;

    /* BUILD 9.36: bounded verdict cache keyed by texture
     * UUID, written when a texture lands and read when a
     * holder is constructed, so a fresh holder (TE rebuild,
     * detach/re-wear) classifies correctly before its first
     * load instead of drawing the opaque placeholder for
     * that window. The verdict is a property of the texture
     * image; a landing always overwrites the seeded value.
     * Clear-on-overflow keeps it bounded without eviction
     * bookkeeping. */
    private static final int VERDICT_CACHE_CAP = 4096;
    private static final ConcurrentHashMap<UUID, Integer> verdictCache =
            new ConcurrentHashMap<>();

    public DrawableFaceTexture(DrawableTextureParams drawableTextureParams) {
        Intrinsics.checkNotNullParameter(drawableTextureParams, "drawableTextureParams");
        this.drawableTextureParams = drawableTextureParams;
        UUID uuid = drawableTextureParams.getUuid();
        if (uuid != null && (uuid.getMostSignificantBits() != 0
                || uuid.getLeastSignificantBits() != 0)) {
            Integer verdict = verdictCache.get(uuid);
            if (verdict != null) {
                this.hasAlphaLayer = (verdict & 1) != 0;
                this.alphaMask = (verdict & 2) != 0;
                this.alphaOpaque = (verdict & 4) != 0;
                this.verdictDimension = verdict >>> 3;
                this.everLoaded = true;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLCleanable
    public void GLCleanup() {
        GLTextureCache gLTextureCache = this.glTextureCache;
        if (gLTextureCache != null) {
            gLTextureCache.CancelRequest(this);
        }
        this.textureRequested = false;
        this.loadedTexture = null;
        /* BUILD 9.36: alpha verdicts and everLoaded are
         * deliberately retained (sticky, see field comment):
         * classification must not change because the texture
         * is reloading. */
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
        /* BUILD 9.78: a texture landed from a pre-refresh
         * request (the 9.77 holder-cleanup/cache-invalidate
         * race served the old texture straight back) drops
         * here and re-requests below in the same frame. */
        dropStaleLoadedTexture();
        GLLoadedTexture loadedTexture = this.loadedTexture;
        if (loadedTexture != null) {
            /* BUILD 9.73: throttled recency touch so a
             * HUD/worn/visible texture drawn every frame
             * but requested once stays MRU in the bounded
             * strong GL cache (at most one get per face
             * per 10 s). */
            GLTextureCache touchCache = this.glTextureCache;
            if (touchCache != null) {
                long now = System.currentTimeMillis();
                if (now - this.lastTouchMs > 10000L) {
                    this.lastTouchMs = now;
                    touchCache.touch(this.drawableTextureParams);
                }
            }
            loadedTexture.GLDraw();
            return true;
        }
        if (this.textureRequested) {
            return false;
        }
        this.textureRequested = true;
        /* BUILD 9.78: stamp the request with the current
         * refresh epoch before issuing it; a synchronous
         * cache-hit delivery inside RequestResource then
         * already carries this stamp. */
        this.requestedEpoch = TextureCache.refreshEpoch(
                this.drawableTextureParams.getUuid());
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
            /* BUILD 9.78: the landing inherits the epoch of
             * the request that produced it, not the epoch at
             * delivery time. */
            this.loadedRefreshEpoch = this.requestedEpoch;
            int landedDimension = Math.max(
                    ((GLLoadedTexture) resource).getWidth(),
                    ((GLLoadedTexture) resource).getHeight());
            if (!this.everLoaded
                    || landedDimension >= this.verdictDimension) {
                this.hasAlphaLayer = ((GLLoadedTexture) resource).getHasAlphaLayer();
                this.alphaMask = ((GLLoadedTexture) resource).isAlphaMask();
                this.alphaOpaque = ((GLLoadedTexture) resource).isAlphaOpaque();
                this.verdictDimension = landedDimension;
            }
            this.everLoaded = true;
            UUID uuid = this.drawableTextureParams.getUuid();
            if (uuid != null && (uuid.getMostSignificantBits() != 0
                    || uuid.getLeastSignificantBits() != 0)) {
                Integer cached = verdictCache.get(uuid);
                if (cached == null
                        || this.verdictDimension >= (cached >>> 3)) {
                    if (verdictCache.size() >= VERDICT_CACHE_CAP) {
                        verdictCache.clear();
                    }
                    verdictCache.put(uuid, (this.hasAlphaLayer ? 1 : 0)
                            | (this.alphaMask ? 2 : 0)
                            | (this.alphaOpaque ? 4 : 0)
                            | (this.verdictDimension << 3));
                }
            }
        } else if (resource == null) {
            this.loadedTexture = null;
            /* BUILD 9.36: verdicts retained on null delivery
             * too (sticky); only a landing overwrites them.
             * BUILD 9.77: requested clears on ANY null
             * delivery, not only failure: an intermediate
             * null whose final never lands left the face
             * textureless forever, while clearing is safe
             * because the re-request coalesces onto a
             * still-pending final for the same params
             * (CancelRequestUnlessParams, 9.33). */
            this.textureRequested = false;
        }
    }

    /* BUILD 9.78: drop a landed texture that was
     * requested before the latest manual refresh of its
     * UUID. Returns true when a stale texture was
     * dropped; the holder is then re-requestable
     * (GLCleanup semantics: sticky alpha verdicts kept).
     * Current-epoch and unloaded holders are untouched. */
    public final boolean dropStaleLoadedTexture() {
        if (this.loadedTexture == null) {
            return false;
        }
        if (this.loadedRefreshEpoch == TextureCache.refreshEpoch(
                this.drawableTextureParams.getUuid())) {
            return false;
        }
        GLCleanup();
        return true;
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
        return !hasLiveMediaSurface();
    }

    /* BUILD 9.34: whether this face's texture alpha is
     * 255 everywhere. A live media surface substituting
     * for the placeholder disqualifies, exactly as for
     * isAlphaMask: the placeholder's alpha says nothing
     * about the media frame. */
    public final boolean isAlphaOpaque() {
        if (!this.alphaOpaque) {
            return false;
        }
        return !hasLiveMediaSurface();
    }

    /* A live media surface substituting for this face's
     * texture: the placeholder texture's verdicts say
     * nothing about the media frame. */
    private boolean hasLiveMediaSurface() {
        return this.drawableTextureParams.getTextureClass() == TextureClass.Prim
                && this.drawableTextureParams.getAvatarUUID() == null
                && MediaSurfaceManager.INSTANCE.hasLiveSurface(
                        this.drawableTextureParams.getUuid());
    }

    /* BUILD 9.36: whether the draw paths should skip this
     * face's geometry while its texture is unloaded. An
     * unloaded face otherwise draws solid placeholder
     * geometry (useTexture=false, texel alpha 1) -- for a
     * known-alpha sheer layer that is a white shell writing
     * depth over the skin beneath, in whichever pass
     * classification put it. Firestorm binds the default
     * image in the alpha pool instead; drawing nothing
     * until the texture lands is strictly closer. Only
     * ever-loaded (or cache-seeded) known-alpha non-opaque
     * faces suppress: never-loaded faces keep today's grey
     * loading placeholder, opaque/skin faces keep theirs,
     * and a live media surface always draws. Callers gate
     * this off HUD pass 3 and the ES1 path, and check it
     * only after the bind attempt that (re-)requests the
     * texture, so suppression can never starve the reload. */
    public final boolean suppressPlaceholderDraw() {
        return this.everLoaded
                && this.loadedTexture == null
                && (this.hasAlphaLayer || this.alphaMask)
                && !this.alphaOpaque
                && !hasLiveMediaSurface();
    }

    /* BUILD 39 (release line): params accessor for TextureRefresher. */
    public final DrawableTextureParams getDrawableTextureParams() {
        return this.drawableTextureParams;
    }

    /* BUILD 9.44 (FPS audit #4): two holders name the same
     * texture when their params are equal (AutoValue equality
     * over uuid/class/bake identity). Every geometry face gets
     * its own holder even for one shared texture, so identity
     * comparison alone never sees the sharing. Same params
     * means the same static texture AND the same media
     * substitution key (GLDraw substitutes by uuid), so a
     * merged/bound-once run of such faces binds exactly what
     * each face would have bound alone. Load state can still
     * differ per holder; callers that merge must also require
     * equal placeholder suppression (suppressPlaceholderDraw)
     * and equal classification verdicts. */
    public final boolean sameTextureAs(DrawableFaceTexture other) {
        return other != null
                && this.drawableTextureParams.equals(
                        other.drawableTextureParams);
    }

    /* BUILD 9.44: placeholder-suppression equality for the
     * face-run merge -- a run must not mix a suppressed face
     * with a drawn one. */
    public final boolean sameSuppressionAs(DrawableFaceTexture other) {
        return other != null
                && suppressPlaceholderDraw()
                        == other.suppressPlaceholderDraw();
    }

}
