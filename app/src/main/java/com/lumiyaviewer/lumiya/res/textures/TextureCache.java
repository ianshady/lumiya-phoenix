package com.lumiyaviewer.lumiya.res.textures;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.LoaderExecutor;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.res.executors.WeakExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.texfetcher.SLTextureFetcher;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: TextureCache.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0007\u0018\u0000 02\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u00040123B\u0007\b\u0002¢\u0006\u0002\u0010\u0004J0\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00192\u0006\u0010\u001a\u001a\u00020\u00022\u0012\u0010\u001b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u001cH\u0014J\u000e\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001a\u001a\u00020\u0002J\b\u0010\u001f\u001a\u00020\u0006H\u0004J\u0006\u0010 \u001a\u00020\u0006J\u0016\u0010!\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u00022\u0006\u0010\"\u001a\u00020\u001eJ\u000e\u0010#\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u0002J\u000e\u0010$\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u0002J\b\u0010%\u001a\u00020\u0006H\u0004J\u0006\u0010&\u001a\u00020'J\u0010\u0010(\u001a\u00020'2\b\u0010)\u001a\u0004\u0018\u00010*J\u000e\u0010+\u001a\u00020'2\u0006\u0010,\u001a\u00020-J\u000e\u0010.\u001a\u00020'2\u0006\u0010/\u001a\u00020\u001eR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\u0013\u001a\u00020\u0014¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "()V", "baseDir", "Ljava/io/File;", "cacheDirLock", "", "decompressorExecutor", "Ljava/util/concurrent/ExecutorService;", "getDecompressorExecutor", "()Ljava/util/concurrent/ExecutorService;", "isLowMemory", "Ljava/util/concurrent/atomic/AtomicBoolean;", "memoryAwareExecutor", "Lcom/lumiyaviewer/lumiya/res/executors/StartingExecutor;", "getMemoryAwareExecutor", "()Lcom/lumiyaviewer/lumiya/res/executors/StartingExecutor;", "textureCompressedCache", "Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache;", "getTextureCompressedCache", "()Lcom/lumiyaviewer/lumiya/res/textures/TextureCompressedCache;", "textureTempDir", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "canBeLowQuality", "", "getBaseDir", "getBitmapsBaseDir", "getResourceFile", "highQuality", "getTextureCompressedFile", "getTextureCompressedFileOld", "getTextureTempDir", "onCacheDirChanged", "", "setFetcher", "textureFetcher", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetcher;", "setMaxTextureDownloads", "maxTextureDownloads", "", "setTextureMemoryState", "isLow", "Companion", "InstanceHolder", "TextureDecompressRequest", "TextureLoadRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TextureCache extends ResourceMemoryCache<DrawableTextureParams, OpenJPEG> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private File baseDir;
    private volatile SLTextureFetcher lastFetcher;
    private final Object cacheDirLock;
    private final ExecutorService decompressorExecutor;
    private final AtomicBoolean isLowMemory;
    private final StartingExecutor memoryAwareExecutor;
    private final TextureCompressedCache textureCompressedCache;
    private File textureTempDir;

    /* BUILD 9.77: per-texture refresh epochs. A manual
     * refresh bumps the epoch before deleting the
     * ETC2/ASTC sidecars; an encode already in flight
     * (seconds, CPU) captures the epoch at load start
     * and must not rewrite the sidecar from pre-refresh
     * pixels after the delete. Bounded like the
     * ResourceMemoryCache epoch map. */
    private static final java.util.concurrent.ConcurrentHashMap<java.util.UUID, Long>
            REFRESH_EPOCHS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.atomic.AtomicLong
            REFRESH_EPOCH_COUNTER = new java.util.concurrent.atomic.AtomicLong();

    public static void bumpRefreshEpoch(java.util.UUID uuid) {
        if (uuid == null) {
            return;
        }
        if (REFRESH_EPOCHS.size() > 4096) {
            REFRESH_EPOCHS.clear();
        }
        REFRESH_EPOCHS.put(uuid, REFRESH_EPOCH_COUNTER.incrementAndGet());
    }

    /* BUILD 9.99: global generation added to every
     * per-texture epoch, so a whole-cache clear can
     * invalidate every in-flight load at once (its commit
     * and delivery are epoch-guarded) without enumerating
     * textures. Equality is the only comparison, and both
     * terms only increase, so a captured epoch can never
     * become current again. */
    private static final java.util.concurrent.atomic.AtomicLong
            GLOBAL_REFRESH_EPOCH =
            new java.util.concurrent.atomic.AtomicLong();

    public static void bumpAllRefreshEpochs() {
        GLOBAL_REFRESH_EPOCH.incrementAndGet();
    }

    public static long refreshEpoch(java.util.UUID uuid) {
        long global = GLOBAL_REFRESH_EPOCH.get();
        if (uuid == null) {
            return global;
        }
        Long epoch = REFRESH_EPOCHS.get(uuid);
        return global + (epoch != null ? epoch.longValue() : 0L);
    }

    public /* synthetic */ TextureCache(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final TextureCache getInstance() {
        return INSTANCE.getInstance();
    }

    /* BUILD 9.31 (sculpt-tree round 7): the decode cap for
     * one texture class at one texture-size tier; 0 means
     * uncapped (native maxW/maxH 0,0 -> cp_reduce 0,
     * discard-0). Sculpt maps are GEOMETRY input, not GL
     * textures: Firestorm forces sculpt discard 0
     * (forceToSaveRawImage(0, F32_MAX) + setForSculpt) and
     * the user's texture-size preference never discards
     * sculpt geometry data. Phoenix's build-62 tier gate
     * capped sculpt too, and the native cap loop halves
     * BOTH axes symmetrically, so an 8x512 / 16x1024 sculpt
     * source at tier 256 decoded to 4x256 -- four position
     * columns across the whole card -- and that decode was
     * baked into the unversioned sculpt-raw cache with
     * geometry never regenerated. Sculpt is therefore
     * exempt at every tier; every other class (Prim face
     * textures above all -- the 9.29 HUD mipmap fence)
     * keeps the tier cap exactly as build 62 set it. */
    /* BUILD 9.74 disk self-heal gate: is this file even
     * plausibly JPEG 2000? J2C codestream starts
     * FF 4F FF 51; JP2 starts with the 12-byte signature
     * box. A decompress failure on a file failing this
     * check is poison (error page, torn write) and the
     * entry is deleted for re-fetch; a failure on a
     * plausible file may be transient native OOM, so the
     * good entry is kept. */
    public static boolean isPlausibleJpeg2000(File file) {
        byte[] head = new byte[12];
        int read = 0;
        try (java.io.FileInputStream in =
                new java.io.FileInputStream(file)) {
            while (read < head.length) {
                int n = in.read(head, read, head.length - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
        } catch (Exception e) {
            return false;
        }
        if (read >= 4
                && (head[0] & 0xff) == 0xff
                && (head[1] & 0xff) == 0x4f
                && (head[2] & 0xff) == 0xff
                && (head[3] & 0xff) == 0x51) {
            return true;
        }
        return read >= 12
                && head[0] == 0 && head[1] == 0
                && head[2] == 0 && head[3] == 0x0c
                && head[4] == 'j' && head[5] == 'P'
                && head[6] == ' ' && head[7] == ' '
                && (head[8] & 0xff) == 0x0d
                && (head[9] & 0xff) == 0x0a
                && (head[10] & 0xff) == 0x87
                && (head[11] & 0xff) == 0x0a;
    }

    public static int decodeCapFor(TextureClass textureClass, int tierCap) {
        return textureClass == TextureClass.Sculpt ? 0 : tierCap;
    }

    /* BUILD 9.99: a decoded image is only cacheable /
     * deliverable if it is sane. A corrupt raw or codestream
     * whose native read returns a buffer with zero/absurd
     * dimensions or component counts was previously accepted
     * as a successful (blank) texture, strong-cached in
     * memory, and its raw entry preferred on every login.
     * Firestorm likewise refuses to cache a decode-failed /
     * buffer-invalid image (LLTextureCacheRemoteWorker). */
    public static boolean isValidDecoded(OpenJPEG jpeg) {
        return jpeg != null
                && jpeg.width > 0 && jpeg.width <= 16384
                && jpeg.height > 0 && jpeg.height <= 16384
                && jpeg.num_components >= 1
                && jpeg.num_components <= 8
                && jpeg.num_extra_components >= 0
                && jpeg.num_extra_components <= 8
                && ((jpeg.bytes_per_pixel >= 1
                        && jpeg.bytes_per_pixel <= 4)
                    || jpeg.bytes_per_pixel == 888)
                && jpeg.getLoadedSize() > 0;
    }

    /* BUILD 9.99: an on-disk compressed entry is usable
     * only if it is non-empty and plausibly JPEG 2000.
     * Existence alone used to be enough, so a zero-byte or
     * error-page entry was served on every request. */
    public static boolean isUsableCompressedFile(File file) {
        return file != null && file.isFile() && file.length() > 0
                && isPlausibleJpeg2000(file);
    }

    static void deleteQuietly(File file) {
        if (file != null) {
            try {
                file.delete();
            } catch (Exception ignored) {
            }
        }
    }

    /* BUILD 9.99: unique temp suffix per writer. Shared
     * fixed temp names (.part/.tmpdec/.tmp) let concurrent
     * requests for one UUID under different params (Prim /
     * Baked / Sculpt / Asset, avatar variants) interleave
     * writes into one file and commit the mixture. */
    static String uniqueTmpSuffix() {
        return System.nanoTime() + "-"
                + Thread.currentThread().getId();
    }

    /* BUILD 9.99: evict every derived/on-disk form of a
     * texture whose compressed source failed to decode:
     * both .jp2 paths (the legacy path shadowed the sharded
     * one, so a poisoned legacy entry hid a good sharded
     * entry forever) and the ETC2/ASTC sidecars (possibly
     * encoded from corrupt-but-decodable pixels at the same
     * dimensions; keeping them would re-serve the garble
     * after the source heals). The caller re-fetches. */
    public final void evictCompressedAndSidecars(
            DrawableTextureParams params) {
        deleteQuietly(getTextureCompressedFile(params));
        deleteQuietly(getTextureCompressedFileOld(params));
        deleteEtc2CacheFiles(params);
        deleteAstcCacheFiles(params);
    }

    /* BUILD 9.99: last-use touch for disk LRU order
     * (TextureDiskCacheEvictor sorts by mtime). Throttled
     * by age so a hot texture costs at most one metadata
     * write per hour, not one per load. */
    public static void touchCacheFile(File file) {
        if (file == null) {
            return;
        }
        try {
            long now = System.currentTimeMillis();
            if (now - file.lastModified() > 3600_000L) {
                file.setLastModified(now);
            }
        } catch (Exception ignored) {
        }
    }

    private static final java.util.concurrent.atomic.AtomicLong
            LAST_DISK_EVICT_MS =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicBoolean
            DISK_EVICT_RUNNING =
            new java.util.concurrent.atomic.AtomicBoolean();

    /* BUILD 9.99: recycle oldest disk entries when the
     * texture disk cache is over its cap, so new textures
     * can always be cached (see TextureDiskCacheEvictor).
     * Throttled and off-thread: the scan stats every cached
     * file, which must never block a decode/fetch thread.
     * Called after disk commits and on session change. */
    public final void maybeEvictDiskCache(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && now - LAST_DISK_EVICT_MS.get()
                < 5L * 60L * 1000L) {
            return;
        }
        if (!DISK_EVICT_RUNNING.compareAndSet(false, true)) {
            return;
        }
        LAST_DISK_EVICT_MS.set(now);
        final java.util.List<File> roots =
                new java.util.ArrayList<>();
        try {
            roots.add(getBaseDir());
            roots.add(getTextureTempDir());
        } catch (Exception e) {
            DISK_EVICT_RUNNING.set(false);
            return;
        }
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    TextureDiskCacheEvictor.Result result =
                            TextureDiskCacheEvictor.evictIfNeeded(
                                    roots,
                                    TextureDiskCacheEvictor
                                            .DEFAULT_CAP_BYTES,
                                    System.currentTimeMillis(),
                                    TextureDiskCacheEvictor
                                            .DEFAULT_GRACE_MS);
                    if (result.filesDeleted > 0) {
                        Debug.Printf("TextureDiskCache: recycled "
                                + "%d files, %d -> %d bytes",
                                Integer.valueOf(result.filesDeleted),
                                Long.valueOf(result.bytesBefore),
                                Long.valueOf(result.bytesAfter));
                    }
                } catch (Throwable ignored) {
                } finally {
                    DISK_EVICT_RUNNING.set(false);
                }
            }
        }, "TextureDiskEvict");
        thread.setDaemon(true);
        thread.start();
    }

    private TextureCache() {
        super(com.lumiyaviewer.lumiya.res.CachePolicy.scaledTierBytes("TextureCache", 64, 512, 8,
                new com.google.common.cache.Weigher<DrawableTextureParams, OpenJPEG>() {
                    @Override
                    public int weigh(DrawableTextureParams k, OpenJPEG v) {
                        return v == null ? 1
                                : Math.max(1, v.getLoadedSize());
                    }
                }));
        this.cacheDirLock = new Object();
        this.isLowMemory = new AtomicBoolean(false);
        this.textureCompressedCache = new TextureCompressedCache();
        this.decompressorExecutor = new WeakExecutor("TextureDecompressor", 1, new PriorityBlockingQueue());
        this.memoryAwareExecutor = new StartingExecutor(0, 1, null);
    }


    public final TextureCompressedCache getTextureCompressedCache() {
        return this.textureCompressedCache;
    }

    public final ExecutorService getDecompressorExecutor() {
        return this.decompressorExecutor;
    }

    public final StartingExecutor getMemoryAwareExecutor() {
        return this.memoryAwareExecutor;
    }

    /* JADX INFO: compiled from: TextureCache.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCache$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/res/textures/TextureCache;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        public static final TextureCache Instance = new TextureCache(null);

        private InstanceHolder() {
        }
    }

    /* JADX INFO: compiled from: TextureCache.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCache$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/res/textures/TextureCache;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final TextureCache getInstance() {
            return InstanceHolder.Instance;
        }
    }

    /* JADX INFO: compiled from: TextureCache.kt */
    @Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\n\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u00052\u00020\u00062\u00020\u0007B!\u0012\u0006\u0010\b\u001a\u00020\u0002\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\n¢\u0006\u0002\u0010\u000bJ\u001a\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u0011H\u0016J\b\u0010\u001b\u001a\u00020\u0017H\u0016J\"\u0010\u001c\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\r2\u0006\u0010\u001f\u001a\u00020\u0011H\u0002J\b\u0010 \u001a\u00020\u0017H\u0016J\b\u0010!\u001a\u00020\u0017H\u0016J\b\u0010\"\u001a\u00020\u0017H\u0016R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u00020\u00138VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0014\u0010\u0015¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCache$TextureDecompressRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/utils/HasPriority;", "Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/res/textures/TextureCache;Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "compressedFile", "Ljava/io/File;", "decompressorFuture", "Ljava/util/concurrent/Future;", "lowQualityDone", "", "priority", "", "getPriority", "()I", "OnResourceReady", "", "resource", "", "success", "cancelRequest", "decompress", "source", "rawFile", "highQuality", "execute", "run", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class TextureDecompressRequest extends ResourceRequest<DrawableTextureParams, OpenJPEG> implements ResourceConsumer, Runnable, HasPriority, Startable {
        private volatile File compressedFile;
        private volatile Future<?> decompressorFuture;
        private volatile boolean lowQualityDone;
        /* BUILD 9.99: one in-request re-fetch after a
         * poisoned entry was evicted (see run()). */
        private volatile boolean retriedAfterEvict;
        final /* synthetic */ TextureCache this$0;

        /* JADX INFO: compiled from: TextureCache.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[TextureClass.values().length];
                try {
                    iArr[TextureClass.Baked.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[TextureClass.Sculpt.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TextureDecompressRequest(TextureCache this$0, DrawableTextureParams params, ResourceManager<DrawableTextureParams, OpenJPEG> manager) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            this.this$0 = this$0;
        }

        private final OpenJPEG decompress(File source, File rawFile, boolean highQuality) {
            return this.this$0.decompressTexture(
                    getParams$app_debug(), source, rawFile,
                    highQuality);
        }

        /* BUILD 9.99: after decompressTexture evicted a
         * poisoned compressed entry, re-fetch once inside
         * this same request instead of completing null and
         * depending on the holder to re-request (terrain /
         * sculpt / asset holders do not all retry). A second
         * decode failure is final for this request and feeds
         * the fetch cooldown, so a genuinely bad asset or a
         * transient native OOM cannot hammer the network:
         * the holder's next request is cooldown-bound, then
         * retries. Returns true if the re-fetch was issued. */
        private final boolean maybeRetryAfterEvict() {
            DrawableTextureParams params = getParams$app_debug();
            if (this.retriedAfterEvict
                    || this.this$0.getTextureCompressedFile(params)
                            .exists()
                    || this.this$0.getTextureCompressedFileOld(params)
                            .exists()) {
                this.this$0.getTextureCompressedCache()
                        .noteDecodeFailure(params.getUuid());
                return false;
            }
            this.retriedAfterEvict = true;
            this.compressedFile = null;
            execute();
            return true;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            if (!(resource instanceof File)) {
                /* BUILD 9.99: any non-file delivery is the
                 * ordinary failure; ignoring it left this
                 * request (and its holders) stuck forever. */
                completeRequest(null);
            } else {
                this.compressedFile = (File) resource;
                if (getParams$app_debug().getTextureClass() == TextureClass.Prim) {
                    this.this$0.getMemoryAwareExecutor().queueRequest(this);
                } else {
                    this.decompressorFuture = this.this$0.getDecompressorExecutor().submit(this);
                }
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            Debug.Printf("DecompressRequest: cancelled (%s)", getParams$app_debug().getUuid().toString());
            Future<?> future = this.decompressorFuture;
            if (future != null) {
                future.cancel(false);
            }
            this.this$0.getTextureCompressedCache().CancelRequest(this);
            this.this$0.getMemoryAwareExecutor().cancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            TextureCompressedCache textureCompressedCache = this.this$0.getTextureCompressedCache();
            DrawableTextureParams params$app_debug = getParams$app_debug();
            Intrinsics.checkNotNull(this, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.res.ResourceConsumer");
            textureCompressedCache.RequestResource(params$app_debug, (ResourceConsumer) this);
        }

        @Override // com.lumiyaviewer.lumiya.utils.HasPriority
        public int getPriority() {
            DrawableTextureParams params = getParams$app_debug();
            if (this.this$0.canBeLowQuality(params) && this.lowQualityDone) {
                return 4;
            }
            switch (WhenMappings.$EnumSwitchMapping$0[params.getTextureClass().ordinal()]) {
                case 1:
                    return 2;
                case 2:
                    return 1;
                default:
                    return 3;
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            /* BUILD 9.91: gate release in finally -- a
             * null file / throw leaked the single Prim
             * slot and no Prim texture loaded again. */
            try {
            DrawableTextureParams params = getParams$app_debug();
            File file = this.compressedFile;
            if (file == null) {
                completeRequest(null);
                return;
            }
            if (params.getTextureClass() != TextureClass.Sculpt && params.getTextureClass() != TextureClass.Baked && this.this$0.canBeLowQuality(params) && !this.lowQualityDone) {
                OpenJPEG result = decompress(file, this.this$0.getResourceFile(params, false), false);
                if (result == null) {
                    if (!maybeRetryAfterEvict()) {
                        completeRequest(null);
                    }
                } else if (GlobalOptions.INSTANCE.getInstance().highQualityTextures) {
                    this.lowQualityDone = true;
                    intermediateResult(result);
                    this.decompressorFuture = this.this$0.getDecompressorExecutor().submit(this);
                } else {
                    completeRequest(result);
                }
            } else {
                OpenJPEG result = decompress(file, this.this$0.getResourceFile(params, true), true);
                if (result == null && maybeRetryAfterEvict()) {
                    return;
                }
                completeRequest(result);
            }
            } catch (Throwable t) {
                try { completeRequest(null); } catch (Throwable ignored) {}
            } finally {
                this.this$0.getMemoryAwareExecutor().completeRequest(this);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.executors.Startable
        public void start() {
            this.decompressorFuture = this.this$0.getDecompressorExecutor().submit(this);
        }
    }

    /* JADX INFO: compiled from: TextureCache.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u0005B)\u0012\u0006\u0010\u0006\u001a\u00020\u0002\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\b\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\rH\u0016J\b\u0010\u000f\u001a\u00020\rH\u0016J\b\u0010\u0010\u001a\u00020\rH\u0016R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCache$TextureLoadRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "rawFile", "Ljava/io/File;", "(Lcom/lumiyaviewer/lumiya/res/textures/TextureCache;Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;)V", "cancelRequest", "", "execute", "run", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class TextureLoadRequest extends ResourceRequest<DrawableTextureParams, OpenJPEG> implements Runnable, Startable, ResourceConsumer {
        private final File rawFile;
        /* BUILD 9.99: set when the raw entry failed and this
         * request fell through to the compressed source;
         * run() then decompresses instead of re-reading raw. */
        private volatile File compressedFile;
        private volatile boolean retriedAfterEvict;
        final /* synthetic */ TextureCache this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TextureLoadRequest(TextureCache this$0, DrawableTextureParams params, ResourceManager<DrawableTextureParams, OpenJPEG> manager, File rawFile) {
            super(params, manager);
            Intrinsics.checkNotNullParameter(params, "params");
            Intrinsics.checkNotNullParameter(manager, "manager");
            Intrinsics.checkNotNullParameter(rawFile, "rawFile");
            this.this$0 = this$0;
            this.rawFile = rawFile;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            this.this$0.getMemoryAwareExecutor().cancelRequest(this);
            LoaderExecutor.INSTANCE.getInstance().remove(this);
            this.this$0.getTextureCompressedCache().CancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            if (getParams$app_debug().getTextureClass() == TextureClass.Prim) {
                this.this$0.getMemoryAwareExecutor().queueRequest(this);
            } else {
                LoaderExecutor.INSTANCE.getInstance().execute(this);
            }
        }

        /* BUILD 9.99: compressed source for the fallthrough
         * below (cache hit delivers synchronously on this
         * thread; queueing then waits for the gate release in
         * run()'s finally, exactly as the decompress request
         * queues its Prim phase). */
        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object resource, boolean success) {
            if (resource instanceof File) {
                this.compressedFile = (File) resource;
                if (getParams$app_debug().getTextureClass()
                        == TextureClass.Prim) {
                    this.this$0.getMemoryAwareExecutor()
                            .queueRequest(this);
                } else {
                    this.this$0.getDecompressorExecutor().submit(this);
                }
            } else {
                completeRequest(null);
            }
        }

        private final boolean maybeRetryAfterEvict() {
            DrawableTextureParams params = getParams$app_debug();
            if (this.retriedAfterEvict
                    || this.this$0.getTextureCompressedFile(params)
                            .exists()
                    || this.this$0.getTextureCompressedFileOld(params)
                            .exists()) {
                this.this$0.getTextureCompressedCache()
                        .noteDecodeFailure(params.getUuid());
                return false;
            }
            this.retriedAfterEvict = true;
            this.compressedFile = null;
            this.this$0.getTextureCompressedCache()
                    .RequestResource(params, this);
            return true;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                File source = this.compressedFile;
                if (source != null) {
                    /* Fallthrough phase: decompress the
                     * compressed source (which re-caches raw). */
                    OpenJPEG result = this.this$0.decompressTexture(
                            getParams$app_debug(), source,
                            this.rawFile, true);
                    if (result == null && maybeRetryAfterEvict()) {
                        return;
                    }
                    completeRequest(result);
                    return;
                }
                OpenJPEG jpeg = new OpenJPEG(
                        this.rawFile.getAbsoluteFile(),
                        getParams$app_debug().getTextureClass(),
                        OpenJPEG.ImageFormat.Raw, true);
                if (isValidDecoded(jpeg)) {
                    completeRequest(jpeg);
                    return;
                }
                throw new IOException(
                        "Invalid raw texture " + this.rawFile);
            } catch (IOException e) {
                Debug.Warning(e);
                /* BUILD 9.74/9.99 disk self-heal: an
                 * undecodable or invalid raw entry would be
                 * preferred on every future request. Delete it
                 * and fall through to the compressed source in
                 * this same request (re-fetching once if that
                 * entry is poisoned too) instead of completing
                 * null and depending on the holder to retry. */
                this.rawFile.delete();
                try {
                    this.this$0.getTextureCompressedCache()
                            .RequestResource(
                                    getParams$app_debug(), this);
                } catch (Throwable t) {
                    completeRequest(null);
                }
            } catch (Throwable t) {
                try { completeRequest(null); } catch (Throwable ignored) {}
            } finally {
                this.this$0.getMemoryAwareExecutor().completeRequest(this);
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.executors.Startable
        public void start() {
            LoaderExecutor.INSTANCE.getInstance().execute(this);
        }
    }

    /* BUILD 9.99: the one decode funnel (decompress request
     * and raw-load fallthrough). Self-heal contract:
     *  - a raw entry that fails to read or is invalid is
     *    deleted and the compressed source is decoded in
     *    the same call (raw entry failed; re-decompressing);
     *  - a compressed source that fails to decode or yields
     *    an invalid image is evicted with its sidecars,
     *    WHATEVER its header looks like. The 9.74 gate kept
     *    a plausibly-JPEG2000 source on decode failure
     *    (transient native OOM theory), so a truncated /
     *    torn / interleaved codestream with a valid header
     *    failed every login forever and was never
     *    re-downloaded. Evicting a good entry on a transient
     *    failure costs one re-download; the caller's
     *    retry-once + decode-failure cooldown bound the
     *    cost. Firestorm removes the cache entry on a failed
     *    cache read/write the same way;
     *  - the raw cache write is best-effort and never fails
     *    a good decode: unique tmp name, non-empty check,
     *    checked rename, and no commit if a texture refresh
     *    bumped the epoch while decoding (the refresh delete
     *    must not be undone by an in-flight decode; the
     *    epoch guard already drops its delivery). SaveRaw
     *    is native void with no error channel, so a partial
     *    tmp can still commit -- the raw read above now
     *    heals that on next use instead of sticking. */
    private OpenJPEG decompressTexture(DrawableTextureParams params,
            File source, File rawFile, boolean highQuality) {
        /* Refresh epoch at decode start; the raw commit
         * below is skipped if a refresh/clear bumped it
         * while decoding. (Not ResourceRequest.epochStamp:
         * that is the cache-invalidation epoch, a different
         * counter.) */
        long epoch = refreshEpoch(params.getUuid());
        if (rawFile.exists()) {
            try {
                OpenJPEG raw = new OpenJPEG(rawFile,
                        params.getTextureClass(),
                        OpenJPEG.ImageFormat.Raw, highQuality);
                if (isValidDecoded(raw)) {
                    touchCacheFile(rawFile);
                    return raw;
                }
                Debug.Log("Invalid raw texture "
                        + rawFile.getAbsolutePath());
            } catch (Exception e) {
                Debug.Log("Failed to read raw texture "
                        + rawFile.getAbsolutePath());
            }
            Debug.Log("TextureCache: raw entry failed; "
                    + "re-decompressing " + params.getUuid());
            deleteQuietly(rawFile);
        }
        if (source == null || !source.exists()) {
            return null;
        }
        OpenJPEG jpeg;
        try {
            Debug.Printf("Decompressing (%s) %s texture %s to %s",
                    highQuality ? "high" : "low",
                    params.getTextureClass().toString(),
                    params.getUuid().toString(),
                    rawFile.getAbsolutePath());
            if (highQuality) {
                /* BUILD 62: THE texture-size gate -- the one
                 * decision point for the whole 3D texture
                 * pipeline (every TextureCache decode for the
                 * 3D view funnels through this method). The
                 * full decode goes through the native
                 * max-dimension constructor with the control's
                 * tier (GlobalOptions.textureSizeCap, key
                 * gl_texture_size; 256 / 512 / 1024, default
                 * 512) as both axis caps, so an asset is never
                 * decoded -- or carried -- above the tier on
                 * either axis. The low-quality first phase
                 * keeps the original discard decode untouched.
                 * The Raw branch above is already-decoded
                 * pixels and is not re-capped.
                 * BUILD 9.31: Sculpt exempt (decodeCapFor
                 * above), Firestorm discard-0 parity; the
                 * sculpt raw storePath bumped to sculpt2 in
                 * the same build so cap-reduced raws
                 * regenerate. */
                int cap = decodeCapFor(params.getTextureClass(),
                        GlobalOptions.INSTANCE.getInstance()
                                .textureSizeCap);
                if (cap == 0) {
                    jpeg = new OpenJPEG(source, params.getTextureClass(),
                            OpenJPEG.ImageFormat.JPEG2000, true);
                } else {
                    jpeg = new OpenJPEG(source, cap, cap, params.getTextureClass() == TextureClass.Prim);
                }
            } else {
                jpeg = new OpenJPEG(source,
                        params.getTextureClass(),
                        OpenJPEG.ImageFormat.JPEG2000, highQuality);
            }
            if (!isValidDecoded(jpeg)) {
                throw new IOException("Invalid decoded texture "
                        + source.getAbsolutePath());
            }
            touchCacheFile(source);
        } catch (Exception e) {
            Debug.Log("Failed to decompress texture "
                    + source.getAbsolutePath());
            e.printStackTrace();
            evictCompressedAndSidecars(params);
            deleteQuietly(rawFile);
            return null;
        }
        try {
            if (params.getTextureClass() == TextureClass.Prim && GlobalOptions.INSTANCE.getInstance().compressedTextures) {
                try {
                    jpeg.CompressETC1();
                } catch (Exception ignored) {
                    /* ETC1 is an optimisation; the uncompressed
                     * decode is still valid and cacheable. */
                }
            }
            File parentFile = rawFile.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            File tmpFile = new File(rawFile.getAbsolutePath()
                    + ".tmpdec-" + uniqueTmpSuffix());
            jpeg.SaveRaw(tmpFile);
            if (tmpFile.isFile() && tmpFile.length() > 0
                    && refreshEpoch(params.getUuid()) == epoch) {
                if (!tmpFile.renameTo(rawFile)) {
                    deleteQuietly(tmpFile);
                }
            } else {
                deleteQuietly(tmpFile);
            }
            Debug.Log("Decompressed texture "
                    + rawFile.getAbsolutePath());
            maybeEvictDiskCache(false);
        } catch (Exception e) {
            Debug.Warning(e);
        }
        return jpeg;
    }

    public final boolean canBeLowQuality(DrawableTextureParams params) {
        Intrinsics.checkNotNullParameter(params, "params");
        return params.getTextureClass() == TextureClass.Prim;
    }

    protected ResourceRequest<DrawableTextureParams, OpenJPEG> CreateNewRequest(DrawableTextureParams params, ResourceManager<DrawableTextureParams, OpenJPEG> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        if (GlobalOptions.INSTANCE.getInstance().highQualityTextures || !canBeLowQuality(params)) {
            File resourceFile = getResourceFile(params, true);
            if (resourceFile.exists()) {
                return new TextureLoadRequest(this, params, manager, resourceFile);
            }
        }
        if (canBeLowQuality(params) && !GlobalOptions.INSTANCE.getInstance().highQualityTextures) {
            File resourceFile2 = getResourceFile(params, false);
            if (resourceFile2.exists()) {
                return new TextureLoadRequest(this, params, manager, resourceFile2);
            }
            /* BUILD 9.93: HQ-off must not re-decode a
             * texture whose HQ raw is already cached.
             * The quality switch changed the disk key and
             * forced a full J2K decode through the
             * single-slot Prim gate for every such
             * texture. Serve the cached HQ raw instead;
             * never-seen textures still decode low. */
            File hqResourceFile = getResourceFile(params, true);
            if (hqResourceFile.exists()) {
                return new TextureLoadRequest(this, params, manager, hqResourceFile);
            }
        }
        return new TextureDecompressRequest(this, params, manager);
    }

    protected final File getBaseDir() {
        File file;
        synchronized (this.cacheDirLock) {
            if (this.baseDir == null) {
                this.baseDir = GlobalOptions.INSTANCE.getInstance().getCacheDir("tex2");
            }
            file = this.baseDir;
            Intrinsics.checkNotNull(file);
        }
        return file;
    }

    public final File getBitmapsBaseDir() {
        return GlobalOptions.INSTANCE.getInstance().getCacheDir("bitmaps");
    }

    public final synchronized File getResourceFile(DrawableTextureParams params, boolean highQuality) {
        Intrinsics.checkNotNullParameter(params, "params");
        return params.getTextureRawPath(getBaseDir(), highQuality);
    }

    /**
     * BUILD 9.47: ETC2 sidecar cache file for a Prim alpha
     * texture at one decoded size. Versioned directory
     * (etc2v2 since 9.79's alpha gate; etc2v1 chains were
     * gated without alpha terms): bumping it is the
     * cache-version lever if
     * the encoder or its error gate changes, so an old
     * artifact is never served. The raw cache is untouched
     * and remains decodable by every path (basic ES1
     * included); only the ES3 immutable upload reads this.
     * Dimensions are part of the key because the texture
     * tier decides the decoded size.
     */
    public final File getEtc2CacheFile(DrawableTextureParams params, int width, int height) {
        Intrinsics.checkNotNullParameter(params, "params");
        UUID uuid = params.getUuid();
        int hash = uuid.hashCode();
        int bucket = ((((hash >> 8) ^ hash) ^ (hash >> 16)) ^ (hash >> 24)) & 255;
        String str = String.format("etc2v2/%02x/%s-%dx%d.etc2",
                Arrays.copyOf(new Object[]{Integer.valueOf(bucket), uuid.toString(),
                        Integer.valueOf(width), Integer.valueOf(height)}, 4));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return new File(getBaseDir(), str);
    }

    /**
     * BUILD 9.47: drop every ETC2 sidecar entry for a
     * texture (all decoded sizes), for texture refresh --
     * a re-fetched texture must never be served the old
     * encoded chain.
     */
    public final void deleteEtc2CacheFiles(DrawableTextureParams params) {
        Intrinsics.checkNotNullParameter(params, "params");
        UUID uuid = params.getUuid();
        int hash = uuid.hashCode();
        int bucket = ((((hash >> 8) ^ hash) ^ (hash >> 16)) ^ (hash >> 24)) & 255;
        String prefix = uuid.toString() + "-";
        /* BUILD 9.79: delete both generations -- a refresh
         * must not leave a pre-gate etc2v1 chain behind
         * for any reader that still knows the old path. */
        for (String version : new String[]{"etc2v1", "etc2v2"}) {
            File dir = new File(getBaseDir(),
                    String.format(version + "/%02x", Arrays.copyOf(
                            new Object[]{Integer.valueOf(bucket)}, 1)));
            File[] files = dir.listFiles();
            if (files == null) {
                continue;
            }
            for (File file : files) {
                if (file.getName().startsWith(prefix)) {
                    try {
                        file.delete();
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                }
            }
        }
    }

    /** BUILD 9.75: ASTC sidecar (astc6v2 since 9.79
     * narrowed ASTC to alphaOpaque/no-alpha-layer; astc6v1
     * chains may encode sheer alpha), same keying as
     * the ETC2 sidecar; separate directory so switching the
     * selector never serves the other format's chain. */
    public final File getAstcCacheFile(DrawableTextureParams params, int width, int height) {
        Intrinsics.checkNotNullParameter(params, "params");
        UUID uuid = params.getUuid();
        int hash = uuid.hashCode();
        int bucket = ((((hash >> 8) ^ hash) ^ (hash >> 16)) ^ (hash >> 24)) & 255;
        String str = String.format("astc6v2/%02x/%s-%dx%d.astc",
                Arrays.copyOf(new Object[]{Integer.valueOf(bucket), uuid.toString(),
                        Integer.valueOf(width), Integer.valueOf(height)}, 4));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return new File(getBaseDir(), str);
    }

    /** BUILD 9.75: drop every ASTC sidecar entry for a
     * texture (texture refresh parity with ETC2). */
    public final void deleteAstcCacheFiles(DrawableTextureParams params) {
        Intrinsics.checkNotNullParameter(params, "params");
        UUID uuid = params.getUuid();
        int hash = uuid.hashCode();
        int bucket = ((((hash >> 8) ^ hash) ^ (hash >> 16)) ^ (hash >> 24)) & 255;
        String prefix = uuid.toString() + "-";
        /* BUILD 9.79: both generations, as ETC2 above. */
        for (String version : new String[]{"astc6v1", "astc6v2"}) {
            File dir = new File(getBaseDir(),
                    String.format(version + "/%02x", Arrays.copyOf(
                            new Object[]{Integer.valueOf(bucket)}, 1)));
            File[] files = dir.listFiles();
            if (files == null) {
                continue;
            }
            for (File file : files) {
                if (file.getName().startsWith(prefix)) {
                    try {
                        file.delete();
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                }
            }
        }
    }

    public final File getTextureCompressedFile(DrawableTextureParams params) {
        Intrinsics.checkNotNullParameter(params, "params");
        UUID uuid = params.getUuid();
        int hashCode = uuid.hashCode();
        File textureTempDir = getTextureTempDir();
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%02x/%s.jp2", Arrays.copyOf(new Object[]{Integer.valueOf(((hashCode >> 24) ^ (((hashCode >> 8) ^ hashCode) ^ (hashCode >> 16))) & 255), uuid.toString()}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return new File(textureTempDir, str);
    }

    public final File getTextureCompressedFileOld(DrawableTextureParams params) {
        Intrinsics.checkNotNullParameter(params, "params");
        return new File(getTextureTempDir(), params.getUuid() + ".jp2");
    }

    protected final File getTextureTempDir() {
        File file;
        synchronized (this.cacheDirLock) {
            if (this.textureTempDir == null) {
                this.textureTempDir = GlobalOptions.INSTANCE.getInstance().getCacheDir("textures");
            }
            file = this.textureTempDir;
            Intrinsics.checkNotNull(file);
        }
        return file;
    }

    public final void onCacheDirChanged() {
        synchronized (this.cacheDirLock) {
            this.baseDir = null;
            this.textureTempDir = null;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setFetcher(SLTextureFetcher textureFetcher) {
        /* BUILD 9.99: a fetcher change is a session change
         * (login / logout / relogin in the same process).
         * Pending requests from the old session may never
         * complete -- their producer died with the old
         * circuit -- and requestMap would keep joining new
         * requests onto them, so those textures never loaded
         * again until the app process died. Purge them with
         * the ordinary failure; holders re-request against
         * the new session. Failure bookkeeping is cleared
         * after the purge so the purge's own null completions
         * cannot cooldown the new session. Decoded-image
         * results are content-keyed and stay cached. */
        if (textureFetcher != this.lastFetcher) {
            this.lastFetcher = textureFetcher;
            cancelAllPending();
            this.textureCompressedCache.cancelAllPending();
        }
        this.textureCompressedCache.setFetcher(textureFetcher);
        this.textureCompressedCache.clearAllFetchState();
        maybeEvictDiskCache(true);
    }

    public final void setMaxTextureDownloads(int maxTextureDownloads) {
        this.textureCompressedCache.setMaxTextureDownloads(maxTextureDownloads);
    }

    public final void setTextureMemoryState(boolean isLow) {
        if (this.isLowMemory.getAndSet(isLow) != isLow) {
            if (isLow) {
                this.memoryAwareExecutor.pause();
            } else {
                this.memoryAwareExecutor.unpause();
            }
        }
    }
}
