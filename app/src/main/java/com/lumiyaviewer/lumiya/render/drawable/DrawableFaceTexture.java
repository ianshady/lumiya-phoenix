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
    /* BUILD 9.203 (media intended-face-only, scan123):
     * what this holder is. DrawablePrim marks every
     * diffuse holder (intendedMediaFace9203 only when
     * that TE face carries a FaceMedia record naming
     * this texture) and every material-map holder
     * (normal/specular/emissive/PBR maps). Media
     * substitution used to key on texture ID alone,
     * so a media screen using the common blank
     * texture painted every worn part and material
     * map sharing that texture. Unmarked holders
     * (avatar parts etc.) keep the old diffuse
     * treatment; their avatarUUID gate already
     * excludes baked faces. */
    public static final int MEDIA_ROLE_UNKNOWN9203 = 0;
    public static final int MEDIA_ROLE_DIFFUSE9203 = 1;
    public static final int MEDIA_ROLE_MAP9203 = 2;
    private volatile int mediaRole9203;
    private volatile boolean intendedMediaFace9203;
    public final void markDiffuse9203(boolean intended) {
        this.mediaRole9203 = MEDIA_ROLE_DIFFUSE9203;
        this.intendedMediaFace9203 = intended;
    }
    public final void markMaterialMap9203() {
        this.mediaRole9203 = MEDIA_ROLE_MAP9203;
        this.intendedMediaFace9203 = false;
    }
    public final int mediaRole9203() {
        return this.mediaRole9203;
    }
    public final boolean intendedMediaFace9203() {
        return this.intendedMediaFace9203;
    }
    /* BUILD 9.78: refresh-epoch stamps. requestedEpoch is
     * captured when GLDraw issues the request;
     * loadedRefreshEpoch copies it when a texture lands.
     * A manual texture refresh bumps the per-texture epoch
     * (TextureCache.bumpRefreshEpoch); a landed texture
     * whose stamp no longer matches was requested before
     * that refresh and is dropped on the next draw
     * (dropStaleLoadedTexture), however the refresh raced
     * the render frame. */
    /* BUILD 9.174: texture epoch for the per-face
     * verdict cache (Perf9174). Bumped on every
     * change to the classification inputs this
     * holder owns: alpha verdicts, everLoaded, and
     * loaded-null-ness (placeholder suppression /
     * material-map loaded agreement). Live media
     * substitutes outside this epoch, so
     * media-eligible holders fail open instead. */
    private volatile long verdictEpoch9174;
    public final long verdictEpoch9174() {
        return this.verdictEpoch9174;
    }
    /* BUILD 9.175: verdict-cache media bypass,
     * narrowed. 9.174 failed open for every
     * TextureClass.Prim holder with no avatar UUID
     * (mediaEligible9174) -- scan failOpen
     * ~8,480/frame, only ~3% served, because that
     * is nearly every ordinary prim face. Only a
     * face a live media surface is substituting
     * for right now can classify outside the
     * holder epoch (isAlphaMask / isAlphaOpaque /
     * isProvablyOpaque9134 all key on the same
     * hasLiveSurface check), so only that face
     * fails open. The check runs on every cache
     * lookup, so a surface starting after a verdict
     * was stored bypasses it from the next lookup,
     * and a surface stopping returns to the stored
     * verdict, whose key (colour/glow/material/
     * epochs) still has to match exactly. Ordinary
     * prim and HUD faces now cache; HUD section
     * alpha is in the key, so a script toggle
     * misses and reclassifies. hasLiveSurface
     * fast-rejects on the bindings map for faces
     * with no media binding. */
    public final boolean liveMedia9175() {
        return isLiveMediaFace();
    }
    private volatile long requestedEpoch;
    private volatile long loadedRefreshEpoch;
    private volatile boolean textureRequested; // BUILD 9.96: cross-thread
    /* BUILD 9.73: last cache-recency touch (spec 5). */
    private long lastTouchMs;
    /* BUILD 9.105: stuck-request WATCHDOG + retry backoff.
     * textureRequested used to clear only on null delivery
     * or GLCleanup, so any producer that neither completed
     * nor cancelled stranded this holder (and, via
     * requestMap coalescing, the params) forever. A visible
     * holder whose request exceeds WATCHDOG_MS cancels the
     * stuck producer chain (ResourceManager
     * .cancelStuckRequest) and re-requests after backoff.
     * Null/failure deliveries also arm backoff instead of
     * re-requesting every drawn frame into a cooldown. */
    static final long WATCHDOG_MS = 120_000L;
    /* BUILD 9.107 F2: saturation guard. Queueing delay
     * under saturation (~224 s oldest at 1178 pending)
     * exceeded the flat 120 s watchdog, so visible faces
     * cancelled their own legitimately-queued producer
     * (null to every joined holder), backed off, and
     * rejoined the unordered gate -- livelock for exactly
     * the textures being looked at. Now the bound scales
     * with decode queue depth; a shallow queue keeps the
     * 9.105 stranded-producer recovery at 120 s, and an
     * absolute bound still recovers a genuinely dead
     * chain under permanent saturation. Firestorm
     * reprioritises visible work instead of cancelling
     * it; F1 ordering is that half. */
    static final long WATCHDOG_ABSOLUTE_MS = 600_000L;
    public static boolean watchdogShouldCancel(
            long ageMs, int decodeQueueDepth) {
        if (ageMs <= WATCHDOG_MS) return false;
        if (ageMs > WATCHDOG_ABSOLUTE_MS) return true;
        long scaled = WATCHDOG_MS
                + Math.max(0, decodeQueueDepth) * 250L;
        return ageMs > Math.min(scaled,
                WATCHDOG_ABSOLUTE_MS);
    }
    private volatile int watchdogDeferred;
    public final int watchdogDeferred() {
        return this.watchdogDeferred;
    }
    private boolean watchdogDue(long nowMs) {
        if (this.requestedAtMs <= 0L) return false;
        long age = nowMs - this.requestedAtMs;
        if (age <= WATCHDOG_MS) return false;
        int depth = 0;
        try {
            depth = TextureCache.INSTANCE.getInstance()
                    .decodeQueueDepth();
        } catch (Throwable ignored) {
        }
        if (watchdogShouldCancel(age, depth)) return true;
        this.watchdogDeferred++;
        return false;
    }
    private volatile long requestedAtMs;
    private volatile long nextRetryMs;
    private volatile int failureStreak;
    private volatile int watchdogFirings;
    private volatile boolean loadedIntermediate;
    private long lastDiskTouchMs;
    public static final long DISK_TOUCH_THROTTLE_MS =
            30_000L;

    public final boolean isTextureRequested() {
        return this.textureRequested;
    }
    public final boolean isLoaded() {
        return this.loadedTexture != null;
    }
    public final boolean isEverLoaded() {
        return this.everLoaded;
    }
    public final boolean isLoadedIntermediate() {
        return this.loadedIntermediate;
    }
    public final int failureStreak() {
        return this.failureStreak;
    }
    public final int watchdogFirings() {
        return this.watchdogFirings;
    }
    public final long requestAgeMs(long nowMs) {
        long at = this.requestedAtMs;
        return this.textureRequested && at > 0L
                ? Math.max(0L, nowMs - at) : 0L;
    }
    public final long retryBackoffRemainingMs(long nowMs) {
        return Math.max(0L, this.nextRetryMs - nowMs);
    }
    private void armBackoff(long nowMs) {
        int streak = Math.min(this.failureStreak + 1, 6);
        this.failureStreak = streak;
        long delay = Math.min(1000L << (streak - 1), 30_000L);
        this.nextRetryMs = nowMs + delay;
    }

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
        this.requestedAtMs = 0L;
        this.nextRetryMs = 0L;
        if (this.loadedTexture != null) {
            this.verdictEpoch9174++;
        }
        this.loadedTexture = null;
        this.loadedIntermediate = false;
        /* BUILD 9.36: alpha verdicts and everLoaded are
         * deliberately retained (sticky, see field comment):
         * classification must not change because the texture
         * is reloading. */
    }

    private volatile long lastPriorityNoteMs;
    /* BUILD 9.106: view-space distance from the current
     * model-view translation (object origin) buckets the
     * fetch priority. HUD/attachment matrices are not
     * world distances; their textures are Baked/Prim at
     * close range by construction, and a wrong bucket
     * only reorders the queue. */
    private void notePriorityHint(RenderContext renderContext) {
        try {
            this.lastPriorityNoteMs = System.currentTimeMillis();
            float[] mv = renderContext.modelViewMatrix.getMMatrix();
            int off = renderContext.modelViewMatrix.getMTop();
            float x = mv[off + 12];
            float y = mv[off + 13];
            float z = mv[off + 14];
            float dist = (float) Math.sqrt(x * x + y * y + z * z);
            /* BUILD 9.118: HUD pass (active projection
             * is the HUD matrix) notes the HUD flag;
             * material maps are DrawableFaceTextures too,
             * so drawn maps re-note/touch on this same
             * path as diffuse. */
            if (renderContext.getActiveProjectionMatrix()
                    == renderContext.projectionHUDMatrix) {
                com.lumiyaviewer.lumiya.res.textures
                        .TexturePriorityHints.noteHud(
                                this.drawableTextureParams
                                        .getUuid());
            } else {
                com.lumiyaviewer.lumiya.res.textures
                        .TexturePriorityHints.noteVisible(
                                this.drawableTextureParams
                                        .getUuid(), dist);
            }
            /* BUILD 9.118: baked/sculpt re-note while
             * drawn (registration was admit/decode only,
             * 60 s TTL, so a long-drawn baked/sculpt
             * bundle lost protection mid-session). */
            if (this.drawableTextureParams.getTextureClass()
                    == TextureClass.Baked
                    || this.drawableTextureParams
                            .getTextureClass()
                            == TextureClass.Sculpt) {
                com.lumiyaviewer.lumiya.res.textures
                        .TexturePriorityHints
                        .noteProtectedClass(
                                this.drawableTextureParams
                                        .getUuid());
            }
        } catch (Throwable ignored) {
        }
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
                        renderContext, this.drawableTextureParams.getUuid(),
                        this.intendedMediaFace9203,
                        this.mediaRole9203 != MEDIA_ROLE_MAP9203,
                        renderContext.wornAttachmentPass9203
                                || renderContext.hudAttachmentPass9142)) {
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
                    /* BUILD 9.113 (cache desk D): a drawn
                     * texture re-notes its priority hint
                     * on the same 10 s cadence. Hints were
                     * noted only while requesting/waiting
                     * and expired 60 s after landing, so a
                     * loaded, drawn (even selected)
                     * texture carried no live recency
                     * signal and pass-3 pure-mtime order
                     * deleted its bundle in use. */
                    notePriorityHint(renderContext);
                    /* BUILD 9.105: visible/selected texture
                     * disk protection -- a texture drawn all
                     * session from memory touched no disk file
                     * and disk LRU evicted it first. Bundle
                     * touch throttled per holder;
                     * touchCacheFile age-gates the write.
                     * BUILD 9.113 (desk D): throttle
                     * 600 s -> 120 s to match
                     * touchCacheFile's 120 s age gate --
                     * at 600 s a continuously drawn
                     * bundle was pass-3-eligible (60 s
                     * floor) for ~90% of its cycle. */
                    /* BUILD 9.118: holder throttle
                     * 120 s -> 30 s (double throttle with
                     * touchCacheFile's gate defeated the
                     * 150 s emergency floor; drawn mtime
                     * age now bounded under 75 s). */
                    if (now - this.lastDiskTouchMs
                            > DISK_TOUCH_THROTTLE_MS) {
                        this.lastDiskTouchMs = now;
                        try {
                            TextureCache.INSTANCE.getInstance()
                                    .touchDiskBundle(
                                            this.drawableTextureParams);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            loadedTexture.GLDraw();
            /* BUILD 9.105 WATCHDOG (intermediate form): the
             * low-quality texture is drawn but its final
             * request stranded; recover it without dropping
             * the intermediate from the screen. */
            long nowW = System.currentTimeMillis();
            if (this.loadedIntermediate && this.textureRequested
                    && watchdogDue(nowW)) {
                this.watchdogFirings++;
                GLTextureCache stuckCache = this.glTextureCache;
                this.textureRequested = false;
                this.requestedAtMs = 0L;
                if (stuckCache != null) {
                    try {
                        stuckCache.cancelStuckRequest(this);
                    } catch (Throwable ignored) {
                    }
                }
                if (this.nextRetryMs <= nowW) {
                    armBackoff(nowW);
                }
            } else if (this.loadedIntermediate
                    && !this.textureRequested
                    && nowW >= this.nextRetryMs) {
                /* Final failed earlier and backoff elapsed:
                 * re-request the final while the intermediate
                 * keeps drawing (coalesces in the caches). */
                this.textureRequested = true;
                this.requestedAtMs = nowW;
                notePriorityHint(renderContext);
                this.requestedEpoch = TextureCache.refreshEpoch(
                        this.drawableTextureParams.getUuid());
                GLTextureCache cache = this.glTextureCache;
                if (cache != null) {
                    cache.RequestResource(
                            this.drawableTextureParams, this);
                } else {
                    this.textureRequested = false;
                    this.requestedAtMs = 0L;
                }
            }
            return true;
        }
        long nowMs = System.currentTimeMillis();
        if (this.textureRequested
                && nowMs - this.lastPriorityNoteMs > 2000L) {
            /* BUILD 9.106: walking up to a queued grey
             * face raises its bucket (HTTP comparator
             * reads priority live). */
            notePriorityHint(renderContext);
        }
        if (this.textureRequested) {
            if (watchdogDue(nowMs)) {
                /* BUILD 9.105 WATCHDOG: visible face, request
                 * older than any legit HTTP+UDP+decode chain
                 * leg. Cancel the stuck producer + requestMap
                 * entry; the null completion arms backoff and
                 * the next drawn frame after it re-requests
                 * fresh. Intermediate texture (if any) stays
                 * drawn -- see OnResourceReady. */
                this.watchdogFirings++;
                GLTextureCache stuckCache = this.glTextureCache;
                this.textureRequested = false;
                this.requestedAtMs = 0L;
                if (stuckCache != null) {
                    try {
                        stuckCache.cancelStuckRequest(this);
                    } catch (Throwable ignored) {
                    }
                }
                if (this.nextRetryMs <= nowMs) {
                    armBackoff(nowMs);
                }
            }
            return false;
        }
        if (nowMs < this.nextRetryMs) {
            return false;
        }
        this.textureRequested = true;
        this.requestedAtMs = nowMs;
        notePriorityHint(renderContext);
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
        /* BUILD 9.105: second arg is isIntermediate
         * (ResourceManager: true=intermediate, false=final),
         * despite the historical name. */
        boolean intermediate = success;
        if (resource instanceof GLLoadedTexture) {
            boolean wasLoaded9174 =
                    this.loadedTexture != null;
            boolean oldAlpha9174 = this.hasAlphaLayer;
            boolean oldMask9174 = this.alphaMask;
            boolean oldOpaque9174 = this.alphaOpaque;
            boolean oldEver9174 = this.everLoaded;
            this.loadedTexture = (GLLoadedTexture) resource;
            this.loadedIntermediate = intermediate;
            if (!intermediate) {
                this.textureRequested = false;
                this.requestedAtMs = 0L;
                this.failureStreak = 0;
                this.nextRetryMs = 0L;
            }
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
            if (!wasLoaded9174
                    || oldAlpha9174 != this.hasAlphaLayer
                    || oldMask9174 != this.alphaMask
                    || oldOpaque9174 != this.alphaOpaque
                    || oldEver9174 != this.everLoaded) {
                this.verdictEpoch9174++;
            }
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
        } else {
            /* BUILD 9.105: null AND non-GL deliveries are the
             * ordinary failure. A non-null foreign object
             * used to strand textureRequested forever. An
             * intermediate already drawn is KEPT on final
             * failure (was: nulled, face vanished/greyed for
             * the whole re-request); backoff bounds retry. */
            if (!(this.loadedTexture != null
                    && this.loadedIntermediate)) {
                if (this.loadedTexture != null) {
                    this.verdictEpoch9174++;
                }
                this.loadedTexture = null;
                this.loadedIntermediate = false;
            }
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
            this.requestedAtMs = 0L;
            armBackoff(System.currentTimeMillis());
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

    /* BUILD 9.134 (occlusion never engaged, carrier):
     * isAlphaOpaque is true ONLY when an alpha channel
     * is present and 255 everywhere (OpenJPEG verdict
     * requires 2/4+ components). A texture with NO
     * alpha channel -- the common opaque wall/floor
     * texture -- reads alphaOpaque=false, so
     * DrawablePrim.solidOpaqueFaces rejected nearly
     * every classic prim and occluders stayed 0 in
     * every scan since 9.126. Provably opaque is:
     * a verdict was actually observed (everLoaded,
     * incl. the verdict-cache seed) AND (no alpha
     * layer OR alpha 255 everywhere) AND not
     * alpha-mask AND no live media substituting.
     * Unknown verdict (never loaded) is NOT opaque:
     * fail-open, the prim draws and never occludes. */
    public final boolean isProvablyOpaque9134() {
        return this.everLoaded
                && (!this.hasAlphaLayer || this.alphaOpaque)
                && !this.alphaMask
                && !hasLiveMediaSurface();
    }

    /* BUILD 9.134: whether any alpha verdict was
     * observed for this holder (dev/rejection
     * accounting: unknown vs known-not-opaque). */
    public final boolean alphaVerdictKnown9134() {
        return this.everLoaded;
    }

    /* A live media surface substituting for this face's
     * texture: the placeholder texture's verdicts say
     * nothing about the media frame. */
    /* BUILD 9.125: batching exclusion -- a live-media
     * face always submits per-face (its frame, not the
     * placeholder texture, is what binds). */
    public final boolean isLiveMediaFace() {
        return hasLiveMediaSurface();
    }

    private boolean hasLiveMediaSurface() {
        /* BUILD 9.203: classification follows the same
         * intended-face rule as the bind (material maps
         * and unrelated diffuse faces are not live
         * media). Worn state is not known here (no
         * RenderContext); a worn parcel-texture face
         * may still classify as live media, which only
         * costs batching/alpha-routing exactness --
         * the bind itself is worn-gated in GLDraw. */
        return this.drawableTextureParams.getTextureClass() == TextureClass.Prim
                && this.drawableTextureParams.getAvatarUUID() == null
                && MediaSurfaceManager.INSTANCE.hasLiveSurface(
                        this.drawableTextureParams.getUuid(),
                        this.intendedMediaFace9203,
                        this.mediaRole9203 != MEDIA_ROLE_MAP9203);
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

    /* BUILD 9.109: holder continuity across a
     * DrawablePrim rebuild (flashing-avatar desk).
     * A material poke / TE delivery / LOD change swaps
     * in a fresh DrawablePrim whose holders start
     * unloaded; a known-alpha face then suppresses its
     * placeholder draw for the whole reload window and
     * the layer beneath shows through repeatedly.
     * Firestorm never blanks a classified face for a
     * material arrival. Transfer the loaded texture +
     * sticky verdicts from an old holder with equal
     * params (diffuse and material-map holders alike);
     * unequal params start cold, and a genuinely
     * never-loaded face keeps 9.36 suppression. The
     * refresh epoch travels with the texture so a
     * pre-refresh landing still drops as stale. */
    public final boolean inheritFrom(
            DrawableFaceTexture old) {
        if (old == null || old == this
                || !sameTextureAs(old)) {
            return false;
        }
        boolean inherited = false;
        if (old.verdictDimension >= this.verdictDimension
                && old.everLoaded) {
            this.hasAlphaLayer = old.hasAlphaLayer;
            this.alphaMask = old.alphaMask;
            this.alphaOpaque = old.alphaOpaque;
            this.verdictDimension = old.verdictDimension;
            this.everLoaded = true;
            inherited = true;
        }
        if (this.loadedTexture == null
                && old.loadedTexture != null) {
            this.loadedTexture = old.loadedTexture;
            this.loadedIntermediate =
                    old.loadedIntermediate;
            this.loadedRefreshEpoch =
                    old.loadedRefreshEpoch;
            this.requestedEpoch = old.requestedEpoch;
            if (this.glTextureCache == null) {
                this.glTextureCache = old.glTextureCache;
            }
            this.everLoaded = true;
            inherited = true;
        }
        if (inherited) {
            this.verdictEpoch9174++;
        }
        return inherited;
    }

    /* BUILD 9.109: transfer loaded state old->new by
     * params equality; returns how many new holders
     * inherited a loaded texture (the vanish window
     * closed). One old holder may seed several new
     * holders of the same texture (shared GL texture,
     * as separate holders already share it). */
    public static int transferHolders(
            java.util.Collection<DrawableFaceTexture> oldHolders,
            java.util.Collection<DrawableFaceTexture> newHolders) {
        if (oldHolders == null || newHolders == null) {
            return 0;
        }
        int loaded = 0;
        for (DrawableFaceTexture fresh : newHolders) {
            if (fresh == null) continue;
            for (DrawableFaceTexture old : oldHolders) {
                if (old != null && fresh.inheritFrom(old)
                        && fresh.loadedTexture != null) {
                    loaded++;
                    break;
                }
            }
        }
        return loaded;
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

    /* BUILD 9.193: value hash of the texture
     * params (AutoValue equals/hashCode), for the
     * packet sort key. Equal params hash equal
     * across holders/prims, unlike the 9.192
     * identity hash that kept same-state packets
     * apart (Perf9193). */
    public final int paramsHash9193() {
        return this.drawableTextureParams.hashCode();
    }

    /* BUILD 9.169: holder verdict equality for
     * batch-verification reuse (Perf9169). Caller
     * guarantees equal texture params and identical
     * static face state (the batch plan's grouping
     * construction), so classification, auto-mask,
     * placeholder suppression and live-media answers
     * are decided by exactly these fields plus the
     * shared params: hasAlphaLayer/alphaMask/
     * alphaOpaque/everLoaded and loaded-null-ness
     * (suppression). Equal here means the head's
     * answers are this face's answers. */
    public final boolean sameVerdictAs9169(
            DrawableFaceTexture other) {
        return other != null
                && this.hasAlphaLayer
                        == other.hasAlphaLayer
                && this.alphaMask == other.alphaMask
                && this.alphaOpaque
                        == other.alphaOpaque
                && this.everLoaded == other.everLoaded
                && (this.loadedTexture == null)
                        == (other.loadedTexture == null);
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
