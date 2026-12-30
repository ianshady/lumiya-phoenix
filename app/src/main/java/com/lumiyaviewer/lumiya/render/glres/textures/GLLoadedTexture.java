package com.lumiyaviewer.lumiya.render.glres.textures;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.GLES30;
import android.opengl.GLUtils;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.io.InputStream;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLLoadedTexture.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0006\u0010\u0014\u001a\u00020\u0015R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0012\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLResourceTexture;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bitmap", "Landroid/graphics/Bitmap;", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;Landroid/graphics/Bitmap;)V", "openJPEG", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;)V", "hasAlphaLayer", "", "getHasAlphaLayer", "()Z", "height", "", "getHeight", "()I", "width", "getWidth", "GLDraw", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GLLoadedTexture extends GLResourceTexture {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final boolean hasAlphaLayer;
    /* BUILD 9.30: Firestorm alpha-mask histogram verdict
     * (AlphaMaskPolicy); Bitmap uploads never mask. */
    private final boolean alphaMask;
    /* BUILD 9.34: alpha channel 255 at every texel
     * (AlphaMaskPolicy); Bitmap uploads never claim it. */
    private final boolean alphaOpaque;
    private final int height;
    private final int width;

    @JvmStatic
    @Nullable
    public static final GLLoadedTexture loadFromAssets(RenderContext renderContext, Context context, String str) {
        return INSTANCE.loadFromAssets(renderContext, context, str);
    }

    public final boolean getHasAlphaLayer() {
        return this.hasAlphaLayer;
    }

    public final boolean isAlphaMask() {
        return this.alphaMask;
    }

    public final boolean isAlphaOpaque() {
        return this.alphaOpaque;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getWidth() {
        return this.width;
    }

    /* BUILD 9.29: driver anisotropy maximum, queried once.
     * -1 = not yet queried; 0 = extension absent. Uploads can
     * race on the async load queue; the value is a device
     * constant, so a benign duplicate query is harmless. */
    private static volatile float cachedMaxAnisotropy = -1.0f;

    private static float maxAnisotropy(RenderContext renderContext) {
        float cached = cachedMaxAnisotropy;
        if (cached >= 0.0f) {
            return cached;
        }
        float result = 0.0f;
        String extensions = renderContext.getGpuCapabilities().getGlExtensions();
        // ES2 exposes the extension string; an ES3 context
        // returns none through glGetString(GL_EXTENSIONS), so an
        // empty string means "ask the driver directly" and let
        // the error check decide. A non-empty string without
        // the extension is a definite no -- do not query.
        if (extensions == null || extensions.isEmpty()
                || extensions.contains("GL_EXT_texture_filter_anisotropic")) {
            // Drain stale errors so the query's own outcome is
            // attributable; nothing else in this path checks them.
            for (int i = 0; i < 8 && GLES20.glGetError() != 0; i++) {
            }
            float[] value = new float[1];
            GLES20.glGetFloatv(MipmapPolicy.QUERY_MAX_ANISOTROPY, value, 0);
            if (GLES20.glGetError() == 0) {
                result = value[0];
            }
        }
        cachedMaxAnisotropy = result;
        return result;
    }

    /**
     * BUILD 9.29: whether this upload gets a generated mip
     * chain. Keyed on the context truth (supportsEs3), not the
     * shader tier -- see MipmapPolicy.
     */
    private static boolean mipEligible(RenderContext renderContext, int width, int height, boolean etc1Compressed) {
        return MipmapPolicy.eligible(width, height, etc1Compressed,
                renderContext.getGpuCapabilities().getSupportsEs3());
    }

    /**
     * BUILD 9.29: post-upload sampling state for a bound static
     * texture. The trilinear min filter is set only when a mip
     * chain was generated (MipmapPolicy.minFilter); ineligible
     * textures keep the exact pre-9.29 filters. Wrap stays
     * GL_REPEAT on both axes, as before. Anisotropy (cap 4) is
     * set only on mipmapped textures in the GL20 path where
     * EXT_texture_filter_anisotropic is exposed; the basic ES1
     * path is left without it deliberately.
     */
    private static void applySamplingParameters(RenderContext renderContext, boolean mipChainGenerated) {
        boolean basic = !renderContext.getHasGL20();
        int magFilter = MipmapPolicy.magFilter(basic);
        int minFilter = MipmapPolicy.minFilter(mipChainGenerated, basic);
        if (!basic) {
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, magFilter);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, minFilter);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497);
            if (mipChainGenerated) {
                float anisotropy = MipmapPolicy.anisotropyLevel(maxAnisotropy(renderContext));
                if (anisotropy > 1.0f) {
                    GLES20.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D,
                            MipmapPolicy.PARAM_MAX_ANISOTROPY, anisotropy);
                }
            }
        } else {
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10240, magFilter);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10241, minFilter);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497.0f);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497.0f);
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLLoadedTexture(RenderContext renderContext, Bitmap bitmap) {
        super(renderContext.getGlResourceManager(), bitmap.getHeight() * bitmap.getRowBytes());
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        }
        this.hasAlphaLayer = bitmap.hasAlpha();
        this.alphaMask = false;
        this.alphaOpaque = false;
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();
        renderContext.keepTexture(bitmap);
        boolean mips = mipEligible(renderContext, this.width, this.height, false);
        if (!renderContext.getHasGL20() && mips) {
            // Basic ES1 has no glGenerateMipmap; the ES 1.1
            // GENERATE_MIPMAP parameter must be set before the
            // base-level upload it derives the chain from.
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, MipmapPolicy.PARAM_GENERATE_MIPMAP, 1.0f);
        }
        GLUtils.texImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, bitmap, 0);
        if (renderContext.getHasGL20() && mips) {
            GLES20.glGenerateMipmap(LegacyGlesBackend.GL_TEXTURE_2D);
        }
        applySamplingParameters(renderContext, mips);
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        }
    }

    public GLLoadedTexture(RenderContext renderContext, OpenJPEG openJPEG) {
        this(renderContext, openJPEG, false, null);
    }

    /**
     * BUILD 9.47: etc2Candidate marks a Prim texture with
     * the Compressed setting on (GLTextureCache decides);
     * etc2CacheFile is its versioned sidecar entry. The
     * ETC2 upload below runs only on the ES3 immutable
     * path and only when the encoder's error gate accepts;
     * every other case is the pre-9.47 upload unchanged.
     */
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLLoadedTexture(RenderContext renderContext, OpenJPEG openJPEG,
                           boolean etc2Candidate, File etc2CacheFile) {
        this(renderContext, openJPEG, etc2Candidate, etc2CacheFile,
                false, null);
    }

    /* BUILD 9.75: ASTC selector. astcSelected tries ASTC 6x6
     * first (extension + error gate); any miss falls back to
     * the ETC2 chain, then to the uncompressed upload. */
    private static volatile int cachedAstcSupport = -1;

    /* BUILD 9.108: sidecar encode off the GL thread.
     * Was: ASTC/ETC2 mip-chain encode + file write
     * synchronously in this constructor on the GL load
     * queue -- one encode uninterruptible, blowing
     * several frames, re-armed by every cache eviction.
     * Now: cached sidecar loads as before; on a miss the
     * texture uploads uncompressed immediately and the
     * encode+write runs on a single bounded worker for
     * the next load. Epoch guard unchanged. First-load
     * memory is higher; steady state identical. */
    public static final int SIDECAR_QUEUE_CAP = 64;
    private static final java.util.Set<String>
            SIDECAR_IN_FLIGHT = java.util.Collections
                    .newSetFromMap(new java.util.concurrent
                            .ConcurrentHashMap<>());
    private static volatile java.util.concurrent
            .ExecutorService sidecarWorker;

    public static boolean sidecarEncodeOnGlThread() {
        return false;
    }

    public static boolean sidecarQueueAccept(int inFlight) {
        return inFlight < SIDECAR_QUEUE_CAP;
    }

    public static int sidecarInFlightCount() {
        return SIDECAR_IN_FLIGHT.size();
    }

    /* BUILD 9.109: sidecar queue-full drops were
     * silent (alpha desk: sidecar presence was
     * load-order luck and reloads were not pixel-
     * stable for alpha faces). Count drops + dedup
     * skips; the dev scan prints them. The encode
     * still never blocks the GL thread. */
    private static final java.util.concurrent.atomic
            .AtomicLong SIDECAR_QUEUE_DROPS =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic
            .AtomicLong SIDECAR_DEDUP_SKIPS =
            new java.util.concurrent.atomic.AtomicLong();

    public static long sidecarQueueDrops() {
        return SIDECAR_QUEUE_DROPS.get();
    }

    public static long sidecarDedupSkips() {
        return SIDECAR_DEDUP_SKIPS.get();
    }

    private static java.util.concurrent.ExecutorService
            sidecarWorker() {
        java.util.concurrent.ExecutorService w =
                sidecarWorker;
        if (w == null) {
            synchronized (GLLoadedTexture.class) {
                w = sidecarWorker;
                if (w == null) {
                    w = java.util.concurrent.Executors
                            .newSingleThreadExecutor(r -> {
                        Thread t = new Thread(r,
                                "SidecarEncode");
                        t.setDaemon(true);
                        t.setPriority(Math.max(
                                Thread.MIN_PRIORITY,
                                Thread.NORM_PRIORITY - 2));
                        return t;
                    });
                    sidecarWorker = w;
                }
            }
        }
        return w;
    }

    /* BUILD 9.136 allocation: returns whether the
     * encode was actually scheduled. The pixel copy
     * (w*h*4, up to 1MB at the 512 tier) is taken
     * only after the pressure/queue-cap/dedup gates
     * accept, instead of as a call argument before
     * them -- a dropped or duplicate schedule no
     * longer allocates the copy it throws away.
     * Gated: OFF copies first and discards on drop,
     * exact 9.135. */
    private static boolean scheduleSidecarEncode(
            final boolean astc, final OpenJPEG openJPEG,
            final int w, final int h, final File cacheFile,
            final java.util.function.BooleanSupplier
                    mayWriteSidecar) {
        if (cacheFile == null || openJPEG == null) {
            return false;
        }
        boolean gcOn = com.lumiyaviewer.lumiya.render
                .Perf9131.gcEnabled();
        final byte[] earlyPixels = gcOn ? null
                : openJPEG.rgbaPixelsCopy();
        if (!gcOn && earlyPixels == null) return false;
        /* BUILD 9.112: derived-write gate. While the
         * disk cache is emergency-latched, sidecar
         * encode CPU + tex2 writes are pure churn (the
         * image is in memory / uploads uncompressed;
         * a later load re-encodes). Skip scheduling,
         * not just the write. BUILD 9.113 (desk C):
         * pressure dwell gates Prim sidecars the same
         * way through refill. */
        if (com.lumiyaviewer.lumiya.res.textures
                .TextureCache.emergencyLatched()
                || com.lumiyaviewer.lumiya.res.textures
                        .TextureCache.cachePressureActive()) {
            if (gcOn) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .pixelCopyAvoidedOnDrop++;
            }
            return false;
        }
        /* BUILD 9.196 governor: defer sidecar
         * encode scheduling while overloaded. The
         * texture already uploaded uncompressed
         * and stays usable; a later load
         * re-encodes. Not engaged = exact prior. */
        if (!com.lumiyaviewer.lumiya.render.Perf9196
                .sidecarAllowed9196()) {
            if (gcOn) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .pixelCopyAvoidedOnDrop++;
            }
            return false;
        }
        final String key = cacheFile.getAbsolutePath();
        if (!sidecarQueueAccept(SIDECAR_IN_FLIGHT.size())) {
            SIDECAR_QUEUE_DROPS.incrementAndGet();
            if (gcOn) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .pixelCopyAvoidedOnDrop++;
            }
            return false;
        }
        if (!SIDECAR_IN_FLIGHT.add(key)) {
            SIDECAR_DEDUP_SKIPS.incrementAndGet();
            if (gcOn) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .pixelCopyAvoidedOnDrop++;
            }
            return false;
        }
        final byte[] pixels = gcOn
                ? openJPEG.rgbaPixelsCopy() : earlyPixels;
        if (pixels == null) {
            SIDECAR_IN_FLIGHT.remove(key);
            return false;
        }
        com.lumiyaviewer.lumiya.render.Perf9136.siteBytes(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_SIDECAR, pixels.length);
        try {
            sidecarWorker().execute(new Runnable() {
                @Override public void run() {
                    int sampleToken = com.lumiyaviewer
                            .lumiya.render.Perf9136.begin(
                            com.lumiyaviewer.lumiya.render
                                    .Perf9136.CAT_SIDECAR);
                    try {
                        Etc2AlphaEncoder.Result result = astc
                                ? AstcEncoder.encodeMipChain(
                                        pixels, w, h)
                                : Etc2AlphaEncoder
                                        .encodeMipChain(
                                                pixels, w, h);
                        if (mayWriteSidecar.getAsBoolean()) {
                            writeSidecar(astc, result, w, h,
                                    cacheFile);
                        }
                    } catch (Throwable t) {
                        Debug.Warning(t);
                    } finally {
                        com.lumiyaviewer.lumiya.render
                                .Perf9136.end(sampleToken);
                        SIDECAR_IN_FLIGHT.remove(key);
                    }
                }
            });
            return true;
        } catch (Throwable t) {
            SIDECAR_IN_FLIGHT.remove(key);
            return false;
        }
    }

    private static void writeSidecar(boolean astc,
            Etc2AlphaEncoder.Result result, int w, int h,
            File cacheFile) {
        try {
            File parent = cacheFile.getParentFile();
            if (parent != null) parent.mkdirs();
            File tmp = new File(cacheFile.getAbsolutePath()
                    + ".tmp-" + System.nanoTime() + "-"
                    + Thread.currentThread().getId());
            FileOutputStream out = new FileOutputStream(tmp);
            try {
                /* BUILD 9.136: stream header+levels
                 * instead of serialize()'s full-size
                 * copy array (bytes identical). OFF is
                 * the exact 9.135 serialize path. */
                if (com.lumiyaviewer.lumiya.render
                        .Perf9131.gcEnabled()) {
                    int total = astc
                            ? AstcEncoder
                                    .writeSerialized9136(
                                            out, result, w, h)
                            : Etc2AlphaEncoder
                                    .writeSerialized9136(
                                            out, result, w, h);
                    com.lumiyaviewer.lumiya.render
                            .Perf9136
                            .sidecarWriteCopyBytesAvoided
                            += total;
                } else {
                    out.write(astc
                            ? AstcEncoder.serialize(
                                    result, w, h)
                            : Etc2AlphaEncoder.serialize(
                                    result, w, h));
                }
            } finally {
                out.close();
            }
            long priorLength = cacheFile.exists()
                    ? cacheFile.length() : 0L;
            if (!tmp.renameTo(cacheFile)) {
                tmp.delete();
            } else {
                /* BUILD 9.112: count new bytes only
                 * (rename-over is not inflow). */
                com.lumiyaviewer.lumiya.res.textures
                        .TextureCache.INSTANCE.getInstance()
                        .maybeEvictDiskCache(false,
                                Math.max(0L, cacheFile.length()
                                        - priorLength));
            }
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    static boolean astcSupported() {
        int cached = cachedAstcSupport;
        if (cached >= 0) return cached == 1;
        boolean found = false;
        try {
            int[] count = new int[1];
            GLES30.glGetIntegerv(33309, count, 0); // NUM_EXTENSIONS
            for (int i = 0; i < count[0]; i++) {
                String ext = GLES30.glGetStringi(7939, i);
                if ("GL_KHR_texture_compression_astc_ldr".equals(ext)
                        || "GL_OES_texture_compression_astc".equals(ext)) {
                    found = true;
                    break;
                }
            }
        } catch (Throwable t) {
            found = false;
        }
        cachedAstcSupport = found ? 1 : 0;
        return found;
    }

    public GLLoadedTexture(RenderContext renderContext, OpenJPEG openJPEG,
                           boolean etc2Candidate, File etc2CacheFile,
                           boolean astcSelected, File astcCacheFile) {
        this(renderContext, openJPEG, etc2Candidate, etc2CacheFile,
                astcSelected, astcCacheFile, null, 0L);
    }

    /* BUILD 9.77: sidecar writes are epoch-guarded: if a
     * texture refresh bumped this UUID's epoch while the
     * encode ran, the encoded chain is still uploaded
     * (the epoch guard in ResourceRequest drops the
     * delivery) but the sidecar file the refresh just
     * deleted is not rewritten from old pixels. */
    public GLLoadedTexture(RenderContext renderContext, OpenJPEG openJPEG,
                           boolean etc2Candidate, File etc2CacheFile,
                           boolean astcSelected, File astcCacheFile,
                           final java.util.UUID sidecarUuid,
                           final long sidecarEpoch) {
        super(renderContext.getGlResourceManager(), openJPEG.getLoadedSize());
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        }
        this.hasAlphaLayer = openJPEG.hasAlphaLayer();
        this.alphaMask = openJPEG.isAlphaMask();
        this.alphaOpaque = openJPEG.isAlphaOpaque();
        this.width = openJPEG.width;
        this.height = openJPEG.height;
        renderContext.keepTexture(openJPEG);
        // BUILD 9.47: ETC2 RGBA for eligible alpha Prim
        // textures. hasAlphaLayer / alphaMask / alphaOpaque
        // above were read from the source pixels before any
        // compression (9.30 histogram fence). Basic/ES2
        // contexts (no hasGL30) never reach the encoder or
        // the sidecar file.
        Etc2AlphaEncoder.Result etc2 = null;
        int compressedFormat = Etc2AlphaEncoder.GL_COMPRESSED_RGBA8_ETC2_EAC;
        if (etc2Candidate && renderContext.getHasGL30()
                && Etc2AlphaEncoder.eligible(this.width, this.height,
                        openJPEG.num_components, openJPEG.num_extra_components,
                        openJPEG.bytes_per_pixel, true, true, true)) {
            // BUILD 9.79: ASTC 6x6 only where alpha cannot
            // be damaged -- no alpha layer, or alpha 255
            // at every texel (alphaOpaque). 9.77 excluded
            // only alpha-mask textures; the transparency
            // desk measured the sheer makeup/lace class
            // (not mask-qualified) taking accepted ASTC
            // chains with visible alpha erosion/ghosting,
            // because this encoder's single weight plane
            // couples alpha to RGB. Non-opaque alpha falls
            // to ETC2 EAC below (dedicated alpha block,
            // desk-measured small on the same synthetics,
            // now behind the alpha-specific gate).
            boolean astcScheduled9136 = false;
            if (astcSelected && astcSupported()
                    && AlphaMaskPolicy.astcEligible(this.hasAlphaLayer, this.alphaOpaque)) {
                boolean[] scheduled9136 = new boolean[1];
                etc2 = loadOrEncodeAstc(openJPEG, astcCacheFile, scheduled9136,
                        () -> com.lumiyaviewer.lumiya.res.textures.TextureCache
                                .mayWriteSidecar(
                                        com.lumiyaviewer.lumiya.res.textures.TextureCache
                                                .refreshEpoch(sidecarUuid) == sidecarEpoch,
                                        com.lumiyaviewer.lumiya.res.textures.TextureCache
                                                .emergencyLatched(),
                                        com.lumiyaviewer.lumiya.res.textures.TextureCache
                                                .derivedGatePressure()));
                if (etc2 != null && etc2.accepted) {
                    compressedFormat =
                            AstcEncoder.GL_COMPRESSED_RGBA_ASTC_6X6_KHR;
                } else {
                    etc2 = null;
                    astcScheduled9136 = scheduled9136[0];
                }
            }
            /* BUILD 9.136 allocation: an ASTC sidecar
             * miss scheduled the ASTC encode; 9.135
             * then ALSO ran the ETC2 load-or-encode,
             * taking a second w*h*4 pixel copy and
             * scheduling a second full mip-chain
             * encode for the same texture (the ETC2
             * chain was then never used once the ASTC
             * sidecar landed). Now the texture uploads
             * uncompressed this load and the next load
             * takes the ASTC sidecar. An ASTC rejected
             * marker (etc2 non-null, not accepted,
             * nothing scheduled) still falls through
             * to ETC2 exactly as 9.135, so a gate-
             * rejected texture still gets its ETC2
             * chain. Gated: OFF double-schedules
             * exactly as 9.135. */
            if (etc2 == null && astcScheduled9136
                    && com.lumiyaviewer.lumiya.render
                            .Perf9131.gcEnabled()) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .doubleSidecarAvoided++;
                com.lumiyaviewer.lumiya.render.Perf9136
                        .doubleSidecarPixelBytesAvoided
                        += (long) this.width * this.height
                                * 4L;
            } else if (etc2 == null) {
                etc2 = loadOrEncodeEtc2(openJPEG, etc2CacheFile,
                        () -> com.lumiyaviewer.lumiya.res.textures.TextureCache
                                .mayWriteSidecar(
                                        com.lumiyaviewer.lumiya.res.textures.TextureCache
                                                .refreshEpoch(sidecarUuid) == sidecarEpoch,
                                        com.lumiyaviewer.lumiya.res.textures.TextureCache
                                                .emergencyLatched(),
                                        com.lumiyaviewer.lumiya.res.textures.TextureCache
                                                .derivedGatePressure()));
                if (etc2 != null && !etc2.accepted) {
                    etc2 = null;
                }
            }
        }
        boolean mips = etc2 != null
                || mipEligible(renderContext, this.width, this.height, openJPEG.isETC1Compressed());
        if (!renderContext.getHasGL20() && mips) {
            // Basic ES1: GENERATE_MIPMAP before the upload (see
            // the Bitmap constructor). ETC1 and NPOT textures are
            // ineligible here, so this never arms generation on
            // a texture that cannot carry a chain.
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, MipmapPolicy.PARAM_GENERATE_MIPMAP, 1.0f);
        }
        if (etc2 != null) {
            // BUILD 9.47: immutable ETC2 storage with the
            // full CPU-encoded mip chain (compressed data
            // cannot glGenerateMipmap). Sampling state below
            // is the 9.29 trilinear/anisotropy state.
            GLES30.glTexStorage2D(LegacyGlesBackend.GL_TEXTURE_2D,
                    etc2.levels.length,
                    compressedFormat,
                    this.width, this.height);
            for (int level = 0; level < etc2.levels.length; level++) {
                GLES30.glCompressedTexSubImage2D(
                        LegacyGlesBackend.GL_TEXTURE_2D, level, 0, 0,
                        etc2.levelWidths[level], etc2.levelHeights[level],
                        compressedFormat,
                        etc2.levels[level].length,
                        ByteBuffer.wrap(etc2.levels[level]));
            }
        } else if (renderContext.getHasGL30()) {
            // Immutable storage allocates the full chain when
            // eligible (OpenJPEG.SetAsImmutableTexture); the
            // generate below fills it. ETC1 stays single-level
            // and ineligible, so no generate is issued for it.
            openJPEG.SetAsImmutableTexture();
        } else {
            openJPEG.SetAsTexture();
        }
        if (etc2 == null && renderContext.getHasGL20() && mips) {
            GLES20.glGenerateMipmap(LegacyGlesBackend.GL_TEXTURE_2D);
        }
        applySamplingParameters(renderContext, mips);
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        }
    }

    /**
     * BUILD 9.47: sidecar-first ETC2 chain. A valid cached
     * entry (accepted chain or rejected marker) is used
     * as-is; otherwise encode from the source pixels and
     * store the result tmp-then-rename so a torn write is
     * never served (deserialize also validates exactly).
     * Any IO failure degrades to encode-in-memory or, if
     * the pixels are unavailable, to the uncompressed
     * upload -- never to a failed texture.
     */
    /* BUILD 9.75: sidecar-first ASTC chain, same contract
     * as loadOrEncodeEtc2 below. */
    private static Etc2AlphaEncoder.Result loadOrEncodeAstc(
            OpenJPEG openJPEG, File cacheFile,
            boolean[] scheduledOut,
            java.util.function.BooleanSupplier mayWriteSidecar) {
        return loadOrEncodeSidecar9136(true, openJPEG,
                cacheFile, scheduledOut, mayWriteSidecar);
    }

    private static Etc2AlphaEncoder.Result loadOrEncodeEtc2(
            OpenJPEG openJPEG, File cacheFile,
            java.util.function.BooleanSupplier mayWriteSidecar) {
        return loadOrEncodeSidecar9136(false, openJPEG,
                cacheFile, null, mayWriteSidecar);
    }

    /* BUILD 9.136: one sidecar load-or-encode for
     * both codecs (the 9.135 pair were byte-for-byte
     * twins apart from codec calls). Read streams
     * header+levels into the retained Result arrays
     * only, instead of byte[fileLength] plus a
     * deserialize copy of every level. scheduledOut
     * (ASTC caller) reports a miss that actually
     * scheduled, for the double-encode guard above.
     * Gated: OFF reads byte[fileLength] and
     * deserializes exactly as 9.135. */
    private static Etc2AlphaEncoder.Result
            loadOrEncodeSidecar9136(boolean astc,
                    OpenJPEG openJPEG, File cacheFile,
                    boolean[] scheduledOut,
                    java.util.function.BooleanSupplier
                            mayWriteSidecar) {
        boolean gcOn = com.lumiyaviewer.lumiya.render
                .Perf9131.gcEnabled();
        if (cacheFile != null) {
            try {
                if (cacheFile.isFile() && cacheFile.length() > 0
                        && cacheFile.length() <= 64 * 1024 * 1024) {
                    long fileLength = cacheFile.length();
                    com.lumiyaviewer.lumiya.render.Perf9136
                            .siteBytes(
                            com.lumiyaviewer.lumiya.render
                                    .Perf9136.CAT_SIDECAR,
                            fileLength);
                    Etc2AlphaEncoder.Result cached = null;
                    FileInputStream in =
                            new FileInputStream(cacheFile);
                    try {
                        if (gcOn) {
                            cached = astc
                                    ? AstcEncoder
                                            .deserializeStream9136(
                                                    in,
                                                    openJPEG.width,
                                                    openJPEG.height,
                                                    fileLength)
                                    : Etc2AlphaEncoder
                                            .deserializeStream9136(
                                                    in,
                                                    openJPEG.width,
                                                    openJPEG.height,
                                                    fileLength);
                            if (cached != null) {
                                com.lumiyaviewer.lumiya
                                        .render.Perf9136
                                        .sidecarReadCopyBytesAvoided
                                        += fileLength;
                            }
                        } else {
                            byte[] data =
                                    new byte[(int) fileLength];
                            int read = 0;
                            while (read < data.length) {
                                int n = in.read(data, read,
                                        data.length - read);
                                if (n < 0) break;
                                read += n;
                            }
                            if (read == data.length) {
                                cached = astc
                                        ? AstcEncoder.deserialize(
                                                data,
                                                openJPEG.width,
                                                openJPEG.height)
                                        : Etc2AlphaEncoder
                                                .deserialize(
                                                        data,
                                                        openJPEG.width,
                                                        openJPEG.height);
                            }
                        }
                    } finally {
                        in.close();
                    }
                    if (cached != null) {
                        com.lumiyaviewer.lumiya.res.textures
                                .TextureCache
                                .touchCacheFile(cacheFile);
                        return cached;
                    }
                }
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
        /* BUILD 9.108: miss -> schedule encode off GL,
         * upload uncompressed this load. Also kills the
         * double-encode: ASTC rejection no longer runs a
         * second full ETC2 encode on the GL thread.
         * BUILD 9.112: latched -> no encode, no pixel
         * copy; upload uncompressed this load.
         * BUILD 9.113: pressure dwell likewise. */
        if (com.lumiyaviewer.lumiya.res.textures
                .TextureCache.emergencyLatched()
                || com.lumiyaviewer.lumiya.res.textures
                        .TextureCache.cachePressureActive()) {
            return null;
        }
        boolean scheduled = scheduleSidecarEncode(astc,
                openJPEG, openJPEG.width, openJPEG.height,
                cacheFile, mayWriteSidecar);
        if (scheduledOut != null) {
            scheduledOut[0] = scheduled;
        }
        return null;
    }

    public final void GLDraw() {
        GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
    }

    /* JADX INFO: compiled from: GLLoadedTexture.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture$Companion;", "", "()V", "loadFromAssets", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "context", "Landroid/content/Context;", "assetName", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        @Nullable
        public final GLLoadedTexture loadFromAssets(RenderContext renderContext, Context context, String assetName) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(assetName, "assetName");
            try {
                InputStream stream = context.getAssets().open(assetName);
                Intrinsics.checkNotNullExpressionValue(stream, "open(...)");
                Bitmap decodeStream = BitmapFactory.decodeStream(stream);
                stream.close();
                if (decodeStream != null) {
                    return new GLLoadedTexture(renderContext, decodeStream);
                }
                return null;
            } catch (IOException e) {
                Debug.Warning(e);
                return null;
            }
        }
    }
}
