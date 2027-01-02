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
    /* BUILD 9.116: raw-hit loads get their own gate.
     * They run on LoaderExecutor (file read, no J2K),
     * but queued in the decode gate behind cold
     * decodes: the 9.115-dev login scan held 641
     * gate-waiting / 973 decoded-pending with the
     * oldest ageing 59 s -> 191 s, warm-cache faces
     * grey behind work they never use. Same priority/
     * stale discipline, separate slots; the raw-load
     * fallthrough decompress phase re-queues to the
     * decode gate as before. Memory pause pauses both. */
    private final StartingExecutor rawLoadExecutor;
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
        deleteQuietly(file, "other");
    }
    /* BUILD 9.107: every cache deleter counted by reason
     * (evictor / unusable-compressed / decode-fail-evict
     * / raw-invalid / part-reject / refresh / other),
     * files+bytes, so a disappearance is attributable --
     * previously only the evictor's last pass was counted
     * and ~110 MB could vanish with deleted=0. */
    private static final java.util.concurrent.ConcurrentHashMap<
            String, long[]> CACHE_DELETE_REASONS =
            new java.util.concurrent.ConcurrentHashMap<>();
    /* BUILD 9.130 cache churn guard switch (live). */
    public static boolean churnGuardEnabled() {
        return TexturePriorityHints.churnGuardEnabled();
    }
    /* BUILD 9.131 cache scan backoff switch (live,
     * gl_cache_scan_backoff, default ON). */
    public static boolean scanBackoffEnabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .cacheScanBackoffEnabled;
        } catch (Throwable t) {
            return true;
        }
    }
    /* BUILD 9.132 cache refetch guard switch (live,
     * gl_cache_refetch_guard, default ON). */
    public static boolean refetchGuardEnabled() {
        return TexturePriorityHints.refetchGuardEnabled();
    }

    /* BUILD 9.131 zero-yield cache scanning.
     * Convicted cadence: zero-delete suppression
     * (9.110) only applied when the last pass ended
     * OVER CAP. A pass ending above the 0.85 target
     * but under cap -- the common settled state,
     * everything left protected/fresh/only-copy --
     * deleted nothing, then the above-target
     * trigger (9.117) re-walked the whole cache
     * (~4-5k files) every ~30 s, deleting nothing
     * again (7 passes, 0 deleted in the 9.130
     * scan; noted since 9.122). Fix: a zero-yield
     * pass above target backs the next walk off
     * exponentially (60 s, 120 s, 240 s, cap
     * 5 min). Wake promptly on material new writes
     * (>=32 MiB committed since the pass), on a
     * severe estimate (>cap+32 MiB, the existing
     * severe escape), and always on force/retry
     * triggers. A deleting pass or a pass ending
     * at/below target resets the streak. Protection
     * changes alone do not wake it; the 5 min cap
     * bounds that delay, and eligibility wakes
     * still apply (the later of the two owns the
     * scheduled wake). Toggle OFF is the exact
     * 9.130 cadence. Churn guard and cap behaviour
     * are untouched: this only spaces walks that
     * provably deleted nothing. */
    public static volatile int zeroYieldStreak;
    public static volatile long zeroYieldPassesTotal;
    public static volatile long filesScannedTotal;
    public static volatile int lastPassFilesScanned;
    public static volatile long scansAvoidedTotal;
    public static volatile long scanBackoffUntilMs;
    public static final long SCAN_BACKOFF_WAKE_BYTES =
            32L * 1024L * 1024L;
    public static long cacheScanBackoffMs(int streak) {
        if (streak <= 0) return 0L;
        if (streak == 1) return 60_000L;
        if (streak == 2) return 120_000L;
        if (streak == 3) return 240_000L;
        return 300_000L;
    }
    public static boolean isZeroYieldPass(int deleted,
            long bytesAfter, long capBytes) {
        return deleted == 0 && capBytes > 0L
                && bytesAfter > (long) (capBytes
                        * TextureDiskCacheEvictor
                                .TARGET_FRACTION);
    }
    /* 9.131 suppression decision. Pure seam.
     * bytesSinceEvict = committed bytes since the
     * last pass (new writes); estimatedBytes is
     * the live cache estimate. */
    public static boolean shouldRunEvict9131(
            String trigger, boolean backoffEnabled,
            int lastDeleted, long lastBytesAfter,
            long capBytes, long nowMs,
            long backoffUntilMs, long bytesSinceEvict,
            long estimatedBytes,
            boolean lastOverCap, long nextEligibleMs,
            long lastEvictMs, boolean latched) {
        boolean softTrigger = "byte".equals(trigger)
                || "pending".equals(trigger)
                || "timer".equals(trigger);
        if (softTrigger && backoffEnabled
                && isZeroYieldPass(lastDeleted,
                        lastBytesAfter, capBytes)
                && nowMs < backoffUntilMs) {
            if (bytesSinceEvict
                    >= SCAN_BACKOFF_WAKE_BYTES) {
                return true;
            }
            if (capBytes > 0L && estimatedBytes
                    > capBytes + 32L * 1024L * 1024L) {
                return true;
            }
            return false;
        }
        return shouldRunEvict(trigger, lastOverCap,
                lastDeleted, nowMs, nextEligibleMs,
                lastEvictMs, latched);
    }
    /* Wake time for a suppressed soft trigger: the
     * later of eligibility and backoff expiry, so
     * the scheduled pass is one that can delete. */
    public static long evictWakeAtMs9131(
            long nextEligibleMs, long lastEvictMs,
            boolean latched, long backoffUntilMs) {
        return Math.max(evictEligibleAtMs(
                nextEligibleMs, lastEvictMs, latched),
                backoffUntilMs);
    }

    /* BUILD 9.132 zero-yield backoff over cap.
     * Dacham 9.131-dev (2026-12-25 02:17): estimate
     * 1.875 GB vs 1.611 GB cap, last 8 passes
     * back-to-back ~1/s, each scanning 4652 files
     * deleting 0, ~425 MB blocked, zeroYieldStreak
     * 17, backoffRemaining ~290 s -- yet passes
     * ran, because shouldRunEvict9131 woke on ANY
     * estimate > cap+32 MiB, which is the settled
     * over-cap state itself. The pending re-walk
     * in the evict thread then looped at pass
     * duration. Fix: inside the backoff window a
     * soft trigger (byte/pending/timer) runs only
     * on material change --
     *   writes: >=32 MiB committed since the pass
     *     (teleport / new scene inflow);
     *   eligibility: the blocked set's
     *     nextEligibleMs has arrived (age floors /
     *     protection expiry can now delete);
     *   ceiling: estimate crossed the protected
     *     ceiling (cap+256 MiB guard) since the
     *     zero-yield pass, so protected bundles
     *     just became pass-3 deletable;
     *   band: estimate grew >=128 MiB past the
     *     zero-yield pass end (materially higher
     *     band, not merely over cap).
     * Force/retry are never suppressed, expiry
     * always runs, and the ladder stays bounded
     * (60/120/240/300 s), so the cache is never
     * trapped over cap: eligibility, writes, or
     * at most 5 min wakes a pass, and a deleting
     * pass resets the streak. Toggle OFF is the
     * exact 9.131 decision (shouldRunEvict9131,
     * severe-estimate wake included).
     * Counters distinguish suppressed decisions
     * from each wake reason; a soft run inside
     * the window with no wake reason counts as
     * bypassed, and the dev feature check must
     * not say WORKING while bypassed > 0 (the
     * 9.131 check said WORKING through the 1/s
     * loop because scansAvoided had moved). */
    public static final int EVICT_SUPPRESSED = 0;
    public static final int EVICT_RUN_NORMAL = 1;
    public static final int EVICT_WAKE_WRITES = 2;
    public static final int EVICT_WAKE_ELIGIBILITY = 3;
    public static final int EVICT_WAKE_CEILING = 4;
    public static final int EVICT_WAKE_BAND = 5;
    public static final int EVICT_WAKE_FORCE_RETRY = 6;
    public static final int EVICT_RUN_OFF = 7;
    public static final long SCAN_BACKOFF_WAKE_BAND_BYTES =
            128L * 1024L * 1024L;
    public static volatile long backoffSuppressedTotal;
    public static volatile long backoffWakeWritesTotal;
    public static volatile long
            backoffWakeEligibilityTotal;
    public static volatile long backoffWakeCeilingTotal;
    public static volatile long backoffWakeBandTotal;
    public static volatile long
            backoffWakeForceRetryTotal;
    public static volatile long backoffBypassedTotal;
    public static volatile String lastBackoffWakeReason =
            "none";
    public static String evictDecisionName(int decision) {
        switch (decision) {
            case EVICT_SUPPRESSED: return "suppressed";
            case EVICT_RUN_NORMAL: return "normal";
            case EVICT_WAKE_WRITES: return "writes";
            case EVICT_WAKE_ELIGIBILITY:
                return "eligibility";
            case EVICT_WAKE_CEILING: return "ceiling";
            case EVICT_WAKE_BAND: return "band";
            case EVICT_WAKE_FORCE_RETRY:
                return "force-retry";
            case EVICT_RUN_OFF: return "off";
            default: return "unknown";
        }
    }
    /* Pure 9.132 decision seam. */
    public static int evictDecision9132(
            String trigger, boolean backoffEnabled,
            int lastDeleted, long lastBytesAfter,
            long capBytes, long nowMs,
            long backoffUntilMs, long bytesSinceEvict,
            long estimatedBytes,
            boolean lastOverCap, long nextEligibleMs,
            long lastEvictMs, boolean latched,
            long protectedCeilingExtraBytes) {
        boolean softTrigger = "byte".equals(trigger)
                || "pending".equals(trigger)
                || "timer".equals(trigger);
        if (!backoffEnabled) {
            return shouldRunEvict9131(trigger, false,
                    lastDeleted, lastBytesAfter, capBytes,
                    nowMs, backoffUntilMs, bytesSinceEvict,
                    estimatedBytes, lastOverCap,
                    nextEligibleMs, lastEvictMs, latched)
                    ? EVICT_RUN_OFF : EVICT_SUPPRESSED;
        }
        if (!softTrigger) {
            return EVICT_WAKE_FORCE_RETRY;
        }
        boolean inWindow = isZeroYieldPass(lastDeleted,
                lastBytesAfter, capBytes)
                && nowMs < backoffUntilMs;
        if (!inWindow) {
            return shouldRunEvict(trigger, lastOverCap,
                    lastDeleted, nowMs, nextEligibleMs,
                    lastEvictMs, latched)
                    ? EVICT_RUN_NORMAL : EVICT_SUPPRESSED;
        }
        if (bytesSinceEvict
                >= SCAN_BACKOFF_WAKE_BYTES) {
            return EVICT_WAKE_WRITES;
        }
        if (nextEligibleMs > lastEvictMs
                && nextEligibleMs > 0L
                && nowMs >= nextEligibleMs) {
            return EVICT_WAKE_ELIGIBILITY;
        }
        long ceiling = capBytes
                + Math.max(0L,
                        protectedCeilingExtraBytes);
        if (capBytes > 0L && estimatedBytes > ceiling
                && lastBytesAfter <= ceiling) {
            return EVICT_WAKE_CEILING;
        }
        if (estimatedBytes >= lastBytesAfter
                + SCAN_BACKOFF_WAKE_BAND_BYTES) {
            return EVICT_WAKE_BAND;
        }
        return EVICT_SUPPRESSED;
    }
    public static boolean shouldRunEvict9132(
            String trigger, boolean backoffEnabled,
            int lastDeleted, long lastBytesAfter,
            long capBytes, long nowMs,
            long backoffUntilMs, long bytesSinceEvict,
            long estimatedBytes,
            boolean lastOverCap, long nextEligibleMs,
            long lastEvictMs, boolean latched,
            long protectedCeilingExtraBytes) {
        return evictDecision9132(trigger,
                backoffEnabled, lastDeleted,
                lastBytesAfter, capBytes, nowMs,
                backoffUntilMs, bytesSinceEvict,
                estimatedBytes, lastOverCap,
                nextEligibleMs, lastEvictMs, latched,
                protectedCeilingExtraBytes)
                != EVICT_SUPPRESSED;
    }
    /* Counting wrapper used by production call
     * sites: one suppressed/wake/bypass count per
     * decision, scansAvoided keeps its 9.131
     * meaning (suppressed soft walks). */
    public static boolean decideEvict9132(
            String trigger, boolean backoffEnabled,
            int lastDeleted, long lastBytesAfter,
            long capBytes, long nowMs,
            long backoffUntilMs, long bytesSinceEvict,
            long estimatedBytes,
            boolean lastOverCap, long nextEligibleMs,
            long lastEvictMs, boolean latched,
            long protectedCeilingExtraBytes) {
        int decision = evictDecision9132(trigger,
                backoffEnabled, lastDeleted,
                lastBytesAfter, capBytes, nowMs,
                backoffUntilMs, bytesSinceEvict,
                estimatedBytes, lastOverCap,
                nextEligibleMs, lastEvictMs, latched,
                protectedCeilingExtraBytes);
        boolean softTrigger = "byte".equals(trigger)
                || "pending".equals(trigger)
                || "timer".equals(trigger);
        boolean inWindow = backoffEnabled
                && isZeroYieldPass(lastDeleted,
                        lastBytesAfter, capBytes)
                && nowMs < backoffUntilMs;
        switch (decision) {
            case EVICT_SUPPRESSED:
                scansAvoidedTotal++;
                backoffSuppressedTotal++;
                break;
            case EVICT_WAKE_WRITES:
                backoffWakeWritesTotal++;
                lastBackoffWakeReason = "writes";
                break;
            case EVICT_WAKE_ELIGIBILITY:
                backoffWakeEligibilityTotal++;
                lastBackoffWakeReason = "eligibility";
                break;
            case EVICT_WAKE_CEILING:
                backoffWakeCeilingTotal++;
                lastBackoffWakeReason = "ceiling";
                break;
            case EVICT_WAKE_BAND:
                backoffWakeBandTotal++;
                lastBackoffWakeReason = "band";
                break;
            case EVICT_WAKE_FORCE_RETRY:
                if (inWindow) {
                    backoffWakeForceRetryTotal++;
                    lastBackoffWakeReason =
                            "force-retry";
                }
                break;
            default:
                /* A soft run inside the window with
                 * no wake reason is a bypass; the
                 * decision above cannot produce one,
                 * so this counter staying 0 is the
                 * honesty proof, and any future
                 * regression moves it. */
                if (inWindow && softTrigger) {
                    backoffBypassedTotal++;
                    lastBackoffWakeReason = "bypassed";
                }
                break;
        }
        return decision != EVICT_SUPPRESSED;
    }
    /* Honest dev-check verdict: WORKING only when
     * suppression actually happened and nothing
     * bypassed the window. */
    public static String cacheScanBackoffVerdict(
            boolean enabled, long zeroYieldPasses,
            long suppressed, long bypassed) {
        if (!enabled) return "OFF";
        if (bypassed > 0L) return "BYPASSED";
        if (zeroYieldPasses <= 0L) return "NOT-ENGAGED";
        return suppressed > 0L ? "WORKING"
                : "NOT-ENGAGED";
    }
    /* Scheduled wake for a suppressed soft trigger:
     * eligibility if it lands inside the window
     * (material change), else backoff expiry. */
    public static long evictWakeAtMs9132(
            long nextEligibleMs, long lastEvictMs,
            boolean latched, long backoffUntilMs) {
        if (backoffUntilMs <= 0L) {
            return evictWakeAtMs9131(nextEligibleMs,
                    lastEvictMs, latched, backoffUntilMs);
        }
        if (nextEligibleMs > lastEvictMs
                && nextEligibleMs > 0L
                && nextEligibleMs < backoffUntilMs) {
            return nextEligibleMs;
        }
        return backoffUntilMs;
    }
    /* Internal retry delay: eligibility owns the
     * wake when the blocked set ages into deletion;
     * with no eligibility (protected residue) the
     * retry must not re-walk inside the backoff
     * window on the fixed 61 s cadence. Explicit
     * force/retry triggers still never suppress --
     * this only spaces the scheduled retry. */
    public static long evictRetryDelayMs9132(
            long nextEligibleMs, long nowMs,
            boolean latched, long backoffUntilMs,
            boolean backoffEnabled) {
        long base = evictRetryDelayMs(nextEligibleMs,
                nowMs, latched);
        if (!backoffEnabled
                || backoffUntilMs <= nowMs
                || nextEligibleMs > nowMs) {
            return base;
        }
        return Math.max(base, backoffUntilMs - nowMs);
    }
    /* BUILD 9.130: deletions of files the estimate
     * counted (committed jp2/raw/sidecar) net out of
     * bytes-since-evict under the guard, so refresh /
     * decode-fail / unusable deletions stop leaving
     * the estimate (and latch/pressure brakes) stuck
     * high after the bytes are gone. Temp/part
     * rejects were never counted as inflow and must
     * not subtract. */
    public static boolean deleteNetsEstimate(
            String reason) {
        return "refresh".equals(reason)
                || "raw-invalid".equals(reason)
                || "sidecar".equals(reason)
                || "decode-fail-evict".equals(reason)
                || "unusable-compressed".equals(reason);
    }
    public static void noteCacheDelete(String reason,
            long bytes) {
        long[] cell = CACHE_DELETE_REASONS.computeIfAbsent(
                reason == null ? "other" : reason,
                k -> new long[2]);
        synchronized (cell) {
            cell[0]++;
            cell[1] += Math.max(0L, bytes);
        }
        if (churnGuardEnabled()
                && deleteNetsEstimate(reason)) {
            DISK_BYTES_SINCE_EVICT.addAndGet(
                    -Math.max(0L, bytes));
        }
    }
    static void deleteQuietly(File file, String reason) {
        if (file != null) {
            try {
                long len = file.exists()
                        ? Math.max(0L, file.length()) : 0L;
                if (file.delete()) {
                    noteCacheDelete(reason, len);
                }
            } catch (Exception ignored) {
            }
        }
    }
    public static String cacheDeleteReasonSummary() {
        StringBuilder sb = new StringBuilder(
                "cacheDeletesByReason:");
        java.util.TreeMap<String, long[]> sorted =
                new java.util.TreeMap<>(CACHE_DELETE_REASONS);
        for (java.util.Map.Entry<String, long[]> e
                : sorted.entrySet()) {
            long[] cell = e.getValue();
            synchronized (cell) {
                sb.append(" ").append(e.getKey())
                  .append(" files=").append(cell[0])
                  .append(" bytes=").append(cell[1])
                  .append(";");
            }
        }
        sb.append(" evictor files=")
          .append(DISK_EVICT_CUMULATIVE_DELETED.get())
          .append(" bytes=")
          .append(DISK_EVICT_CUMULATIVE_BYTES.get())
          .append(";");
        return sb.toString();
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
        deleteQuietly(getTextureCompressedFile(params),
                "decode-fail-evict");
        deleteQuietly(getTextureCompressedFileOld(params),
                "decode-fail-evict");
        deleteEtc2CacheFiles(params);
        deleteAstcCacheFiles(params);
    }

    /* BUILD 9.99: last-use touch for disk LRU order
     * (TextureDiskCacheEvictor sorts by mtime).
     * BUILD 9.105: throttle 1 h -> 10 min, below the 15 min
     * eviction grace (a file used 50 min ago kept its old
     * mtime, was grace-eligible, and evicted despite recent
     * use); future mtimes clamp to now. */
    public static final long TOUCH_AGE_GATE_MS = 30_000L;
    public static void touchCacheFile(File file) {
        if (file == null) {
            return;
        }
        try {
            long now = System.currentTimeMillis();
            long mtime = file.lastModified();
            /* BUILD 9.109: touch age-gate 10 min -> 2 min.
             * BUILD 9.118: 120 s -> 30 s. The holder
             * throttle was also 120 s (DrawableFaceTexture),
             * so a drawn file's mtime age cycled up to
             * ~240 s and crossed the 150 s emergency
             * floor mid-cycle -- the double throttle
             * defeated the floor. Holder 30 s + gate
             * 30 s + 10 s draw-check cadence bounds a
             * drawn file's mtime age under 75 s. */
            if (mtime > now || now - mtime
                    > TOUCH_AGE_GATE_MS) {
                file.setLastModified(now);
            }
        } catch (Exception ignored) {
        }
    }

    /* BUILD 9.105: visible/selected disk-bundle touch
     * (jp2 both paths + raw low/HQ). Sidecars touch on
     * their own serve path. Age-gated writes only. */
    public final void touchDiskBundle(
            DrawableTextureParams params) {
        if (params == null) {
            return;
        }
        try {
            touchCacheFile(getTextureCompressedFile(params));
            touchCacheFile(getTextureCompressedFileOld(params));
            touchCacheFile(getResourceFile(params, false));
            touchCacheFile(getResourceFile(params, true));
        } catch (Throwable ignored) {
        }
    }

    private static final java.util.concurrent.atomic.AtomicLong
            LAST_DISK_EVICT_MS =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicBoolean
            DISK_EVICT_RUNNING =
            new java.util.concurrent.atomic.AtomicBoolean();
    /* BUILD 9.105 eviction triggering: the cap was periodic
     * in name only -- one pass per 5 min, the login force
     * pass started that suppression exactly when bulk
     * download began, sidecar writes never triggered, a
     * pass dropped on the running-CAS was forgotten, and a
     * seated user got no further trigger at all (823 MiB
     * vs 768 cap on device). Now: committed-byte accounting
     * (+32 MiB triggers regardless of throttle), 60 s
     * throttle, pending-rerun flag, over-cap delayed retry
     * (hard-floor residue ages out), and a 5-min timer
     * backstop that only scans when writes/over-cap say
     * there is something to converge. Throttle stamps at
     * pass END; bytes written during a pass stay counted. */
    private static final java.util.concurrent.atomic.AtomicBoolean
            DISK_EVICT_PENDING =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicLong
            DISK_BYTES_SINCE_EVICT =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicBoolean
            DISK_EVICT_TIMER_STARTED =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean
            DISK_EVICT_RETRY_SCHEDULED =
            new java.util.concurrent.atomic.AtomicBoolean();
    /* BUILD 9.122 cache churn (Moore: 49 passes,
     * 5472 files / ~1.40 GB deleted, refetch only
     * 28 -- victims were right, pass frequency was
     * the cost: each pass walks the whole cache).
     * Byte trigger 32 -> 96 MiB and longer floors
     * below batch the same deletions into ~1/3 the
     * walks. Severe escape (estimate > cap+32 MiB)
     * and latched purge floor unchanged, so
     * convergence/stall fences hold; overshoot
     * between passes grows by design. */
    static final long DISK_EVICT_BYTE_TRIGGER =
            96L * 1024L * 1024L;
    static final long DISK_EVICT_THROTTLE_MS = 60_000L;
    /* BUILD 9.107: floor interval even for byte-triggered
     * passes (unless last pass ended over cap): the byte
     * trigger bypassing the 60 s throttle meant a full
     * walk per 32 MiB written during bulk load. */
    static final long DISK_EVICT_MIN_INTERVAL_MS = 30_000L;
    /* Dev-scan diagnostics (read-only). Legacy single-slot
     * fields kept in sync from the atomic snapshot. */
    public static volatile long lastDiskEvictMs;
    public static volatile long lastDiskEvictBytesBefore;
    public static volatile long lastDiskEvictBytesAfter;
    public static volatile int lastDiskEvictDeleted;
    public static volatile boolean lastDiskEvictOverCap;
    /* BUILD 9.110: earliest eligibility from the last
     * pass (0 = none reported); drives retry delay and
     * zero-delete trigger suppression. */
    public static volatile long lastDiskEvictNextEligibleMs;
    public static volatile boolean emergencyLatched;
    public static boolean shouldWriteDerived(boolean latched){return !latched;}
    public static boolean emergencyLatched(){return emergencyLatched;}

    /* BUILD 9.113 (cache desk C): pressure dwell.
     * The latch lives ~one pass (set on estimate
     * crossing, cleared at pass end <=0.90xcap), so
     * every inflow brake keyed on it -- admission
     * deferral, download squeeze, derived-write gate
     * -- was OFF during refill, the only time it
     * could slow refill (9.112 scan: pool 128 and
     * deferredFetchCount=0 at every scan instant,
     * deferral a turnstile). Pressure is distinct
     * state: refreshed on any pass-3 deletion and on
     * estimate re-latch, expiring by time only
     * (~90 s after crossings stop, normal behaviour
     * resumes with no pass required). In a sustained
     * crowd it stays on -- that is the point. */
    public static final long CACHE_PRESSURE_DWELL_MS =
            90_000L;
    public static volatile long cachePressureUntilMs;
    public static boolean cachePressureActive(
            long nowMs, long untilMs) {
        return untilMs > nowMs;
    }
    public static boolean cachePressureActive() {
        return cachePressureActive(
                System.currentTimeMillis(),
                cachePressureUntilMs);
    }
    static void refreshCachePressure(long nowMs) {
        long until = nowMs + CACHE_PRESSURE_DWELL_MS;
        if (until > cachePressureUntilMs) {
            cachePressureUntilMs = until;
        }
    }

    /* BUILD 9.118 pressure refresh (brakes released
     * during refill): refresh the dwell on any pass
     * deleting >32 MiB, and on any pass ending at or
     * below the 0.85 target after starting over cap
     * (the refill that follows is exactly when the
     * brakes must stay on). Pass-3 deletion refresh
     * (9.113) is kept in recordDiskEvictPass. */
    public static boolean pressureRefreshDue(
            long bytesBefore, long bytesAfter,
            long bytesDeleted, long capBytes) {
        if (bytesDeleted > 32L * 1024L * 1024L) {
            return true;
        }
        return capBytes > 0L && bytesBefore > capBytes
                && bytesAfter <= (long) (capBytes
                        * TextureDiskCacheEvictor
                                .TARGET_FRACTION);
    }

    /* BUILD 9.118 cap scaling: measured free space
     * (minimum usable across cache roots, cached
     * 30 s so per-commit triggers never stat) feeds
     * TextureDiskCacheEvictor.scaledCapBytes. Logged
     * in diskEvictHistorySummary. Any failure keeps
     * the 768 MiB base. */
    private static volatile long capFreeBytes;
    private static volatile long capComputedMs;
    private static volatile long capCachedBytes =
            TextureDiskCacheEvictor.DEFAULT_CAP_BYTES;
    public static long diskCapBytes() {
        long now = System.currentTimeMillis();
        if (now - capComputedMs < 30_000L
                && capComputedMs > 0L) {
            return capCachedBytes;
        }
        try {
            long free = Long.MAX_VALUE;
            for (File root : INSTANCE.getInstance()
                    .diskCacheRoots()) {
                File dir = root;
                while (dir != null && !dir.exists()) {
                    dir = dir.getParentFile();
                }
                if (dir != null) {
                    long usable = dir.getUsableSpace();
                    if (usable > 0L) {
                        free = Math.min(free, usable);
                    }
                }
            }
            if (free != Long.MAX_VALUE) {
                capFreeBytes = free;
                /* BUILD 9.132: refetch guard raises
                 * the cap ceiling to 2048 MiB on
                 * roomy devices (same reserve). */
                capCachedBytes = TextureDiskCacheEvictor
                        .scaledCapBytes(free,
                                refetchGuardEnabled());
            }
        } catch (Throwable ignored) {
        }
        capComputedMs = now;
        return capCachedBytes;
    }
    public static long diskCapFreeBytes() {
        return capFreeBytes;
    }

    /* BUILD 9.118 scan seams: when the pending flag
     * was first set, and when the next delayed/retry
     * wake is scheduled (0 = none). Suppression is
     * derived in the summary from the eligibility
     * seam, not stored. */
    public static volatile long diskEvictPendingSinceMs;
    public static volatile long diskEvictNextWakeMs;
    static void noteDiskEvictPending() {
        if (!DISK_EVICT_PENDING.getAndSet(true)) {
            diskEvictPendingSinceMs =
                    System.currentTimeMillis();
        }
    }

    /* BUILD 9.113 derived-write gate (desk C):
     * latched -> off for every class (9.112 behaviour,
     * kept); pressure -> off for Prim only.
     * Baked/Sculpt raw always writes under pressure
     * (sculpt discard-0 raw is geometry input, 9.31
     * fence; baked volume is small). Skipping derived
     * never greys a face: image is in memory, GL
     * uploads uncompressed, later load re-decodes
     * from jp2 / re-encodes. Commits never blocked. */
    public static boolean shouldWriteDerived(
            boolean latched, boolean pressure,
            TextureClass textureClass) {
        if (latched) return false;
        return !(pressure
                && textureClass == TextureClass.Prim);
    }

    /* BUILD 9.113 (cache desk B): batching floor
     * applies while latched. 9.112 bypassed the 20 s
     * floor exactly when latched, so the estimate
     * re-latch at cap fired a full walk (4,200-5,500
     * files) on every 40 MB band crossing, 3-5 s
     * apart. Latched floor is 10 s; severe escape
     * (estimate > cap+32 MiB -> 0) and the caller's
     * lastDiskEvictOverCap retry path keep
     * convergence. Overshoot grows by design, churn
     * falls. */
    public static long evictMinIntervalMs(
            boolean latched, long estimatedBytes,
            long capBytes) {
        if (capBytes > 0L && estimatedBytes
                > capBytes + 32L * 1024L * 1024L) {
            return 0L;
        }
        return latched ? 20_000L
                : DISK_EVICT_MIN_INTERVAL_MS;
    }

    /* BUILD 9.113 refetch counter (desk D): bounded
     * set of stems evicted this session; a jp2 commit
     * whose stem is in it (noted from
     * TextureCompressedCache.completeRequest) counts
     * once and removes the stem. This is the number
     * that proves/disproves the refetch share of
     * refill next scan. */
    private static final int EVICTED_STEM_CAP = 8192;
    private static final java.util.LinkedHashSet<String>
            EVICTED_STEMS = new java.util.LinkedHashSet<>();
    private static final java.util.concurrent.atomic.AtomicLong
            REFETCH_AFTER_EVICT_TOTAL =
            new java.util.concurrent.atomic.AtomicLong();
    static void noteEvictedStems(
            java.util.Collection<String> stems) {
        if (stems == null || stems.isEmpty()) return;
        synchronized (EVICTED_STEMS) {
            for (String stem : stems) {
                if (stem != null) EVICTED_STEMS.add(stem);
            }
            while (EVICTED_STEMS.size() > EVICTED_STEM_CAP) {
                java.util.Iterator<String> it =
                        EVICTED_STEMS.iterator();
                it.next();
                it.remove();
            }
        }
    }
    public static void noteJp2Commit(java.util.UUID uuid) {
        if (uuid == null) return;
        String stem = uuid.toString()
                .toLowerCase(java.util.Locale.US);
        synchronized (EVICTED_STEMS) {
            if (EVICTED_STEMS.remove(stem)) {
                REFETCH_AFTER_EVICT_TOTAL.incrementAndGet();
            }
        }
    }
    public static long refetchAfterEvictTotal() {
        return REFETCH_AFTER_EVICT_TOTAL.get();
    }

    /* BUILD 9.112 latch state machine (cache desk A).
     * 9.111 set only on a pass ending over cap with
     * emergency applied and cleared on ANY pass ending
     * under cap: passes ending a hair under cap (the
     * normal pass-2 outcome) cleared it through the
     * whole emergency, and a moderate-overage
     * zero-delete pass could never set it -- the latch
     * was false at every instant of the 9.111 scan.
     * Now: clear only at <=emergency target (0.95xcap
     * in 9.112, 0.90xcap since 9.113 desk A); set on
     * ending over
     * cap, on any pass-3 deletion, or on crossing the
     * emergency gate at pass start; between 0.95xcap
     * and cap with no emergency, keep the prior state. */
    public static boolean nextEmergencyLatched(
            boolean prev, long bytesBefore, long bytesAfter,
            int pass3Deleted, long capBytes) {
        if (capBytes <= 0L) return prev;
        if (bytesAfter <= (long) (capBytes
                * TextureDiskCacheEvictor
                        .EMERGENCY_TARGET_FRACTION)) {
            return false;
        }
        return prev || bytesAfter > capBytes
                || pass3Deleted > 0
                || TextureDiskCacheEvictor
                        .emergencyPass3Applies(
                                bytesBefore, capBytes, false);
    }

    /* BUILD 9.112: estimate-based re-latch between
     * passes. A pass ending at the emergency target
     * clears
     * the latch; without this the next excursion runs
     * a full pass interval (~60 MB at scan inflow)
     * before anything squeezes again. Estimate is the
     * last pass's arithmetic bytesAfter plus committed
     * bytes since (commits during a pass stay counted);
     * overcounted accounting errs toward earlier latch.
     * Clearing is pass-end only, never by estimate. */
    public static boolean latchOnEstimate(boolean prev,
            long estimatedBytes, long capBytes) {
        return prev || (capBytes > 0L
                && estimatedBytes >= capBytes);
    }
    public static long estimatedCacheBytes() {
        long est = lastDiskEvictBytesAfter
                + DISK_BYTES_SINCE_EVICT.get();
        /* BUILD 9.130: delete-netting can take the
         * estimate below zero after a big refresh;
         * floor it (guard only, OFF exact 9.129). */
        return churnGuardEnabled()
                ? Math.max(0L, est) : est;
    }

    /* BUILD 9.122: derived (raw/sidecar) writes also
     * stop for Prim while the estimate sits above
     * the 0.85 target, not only under latch/pressure
     * -- Moore cache hovered ~1.58 GB vs 1.37 GB
     * target, so redundant forms kept being written
     * and then evicted. Admission/download brakes
     * are NOT widened (9.120 stall floor fence);
     * skipping derived never greys a face. */
    public static boolean aboveEvictTarget(
            long estimatedBytes, long capBytes) {
        return capBytes > 0L && estimatedBytes
                > (long) (capBytes
                        * TextureDiskCacheEvictor
                                .TARGET_FRACTION);
    }
    public static boolean derivedGatePressure() {
        return cachePressureActive()
                || aboveEvictTarget(
                        estimatedCacheBytes(),
                        diskCapBytes());
    }

    /* BUILD 9.112: sidecar derived-write gate (epoch
     * AND not latched); raw uses shouldWriteDerived. */
    public static boolean mayWriteSidecar(
            boolean epochOk, boolean latched) {
        return epochOk && shouldWriteDerived(latched);
    }
    /* BUILD 9.113: sidecars are Prim-only upload
     * paths, so pressure gates them like Prim raw. */
    public static boolean mayWriteSidecar(
            boolean epochOk, boolean latched,
            boolean pressure) {
        return epochOk && shouldWriteDerived(
                latched, pressure, TextureClass.Prim);
    }

    /* BUILD 9.112: derived-write accounting counts
     * only bytes actually committed by rename -- a
     * gated/failed/pre-existing raw file must not
     * inflate bytesSinceEvict (and the estimate). */
    /* BUILD 9.130: raw rename-over counts net new
     * bytes under the guard (sidecars already did,
     * 9.112; raw counted the full file on every
     * re-decode, inflating the estimate). */
    public static long derivedNetBytes(boolean committed,
            long fileLength, long priorLength,
            boolean guard) {
        if (!committed) return 0L;
        if (!guard) {
            return derivedCommittedBytes(true, fileLength);
        }
        return Math.max(0L, fileLength
                - Math.max(0L, priorLength));
    }
    public static long derivedCommittedBytes(
            boolean committed, long fileLength) {
        return committed ? Math.max(0L, fileLength) : 0L;
    }

    /* BUILD 9.107: atomic eviction history. Five
     * independent volatiles overwritten per pass could not
     * represent a deleting pass followed by a quiet one
     * (~110 MB vanished, deleted=0) and could tear across
     * passes. Immutable snapshot in an AtomicReference,
     * ring of last 8 passes, cumulative totals. */
    public static final class DiskEvictSnapshot {
        public final long sequence;
        public final String trigger;
        public final long startedMs;
        public final long endedMs;
        public final int roots;
        public final int filesScanned;
        public final long bytesBefore;
        public final long bytesAfter;
        public final int deleted;
        public final long bytesDeleted;
        public final int failedDeletes;
        public final boolean overCap;
        /* BUILD 9.109: deleted-by-class + pass split. */
        public final int[] deletedByClass;
        public final long[] bytesDeletedByClass;
        public final int pass1Deleted;
        public final int pass2Deleted;
        /* BUILD 9.110: emergency pass + blocked seam. */
        public final int pass3Deleted;
        public final long blockedBytes;
        public final long nextEligibleMs;
        /* BUILD 9.112: latch transition + delete
         * classification, printed so a scan never has
         * to reconstruct latch state from the rule. */
        public final boolean latchBefore;
        public final boolean latchAfter;
        public final int goneDeletes;
        public final long failedBytes;
        /* BUILD 9.113 (cache desk D seams). */
        public final int protectedDeleted;
        public final int onlyCopyDeleted;
        public final long tempBytesBefore;
        /* BUILD 9.132 refetch-guard age holds. */
        public final int onlyCopyAgeBlocked;
        DiskEvictSnapshot(long seq, String trigger,
                long started, long ended, int roots,
                TextureDiskCacheEvictor.Result r,
                long capBytes, boolean latchBefore,
                boolean latchAfter) {
            this.sequence = seq;
            this.trigger = trigger;
            this.startedMs = started;
            this.endedMs = ended;
            this.roots = roots;
            this.filesScanned = r.filesScanned;
            this.bytesBefore = r.bytesBefore;
            this.bytesAfter = r.bytesAfter;
            this.deleted = r.filesDeleted;
            this.bytesDeleted = r.bytesDeleted;
            this.failedDeletes = r.failedDeletes;
            this.overCap = r.bytesAfter > capBytes;
            this.deletedByClass = r.deletedByClass;
            this.bytesDeletedByClass = r.bytesDeletedByClass;
            this.pass1Deleted = r.pass1Deleted;
            this.pass2Deleted = r.pass2Deleted;
            this.pass3Deleted = r.pass3Deleted;
            this.blockedBytes = r.blockedBytes;
            this.nextEligibleMs = r.nextEligibleMs;
            this.latchBefore = latchBefore;
            this.latchAfter = latchAfter;
            this.goneDeletes = r.goneDeletes;
            this.failedBytes = r.failedBytes;
            this.protectedDeleted = r.protectedDeleted;
            this.onlyCopyDeleted = r.onlyCopyDeleted;
            this.tempBytesBefore = r.tempBytesBefore;
            this.onlyCopyAgeBlocked =
                    r.onlyCopyAgeBlocked;
        }
        public String summary() {
            return "seq=" + sequence + " trigger=" + trigger
                    + " startedMs=" + startedMs
                    + " endedMs=" + endedMs
                    + " roots=" + roots
                    + " filesScanned=" + filesScanned
                    + " bytesBefore=" + bytesBefore
                    + " bytesAfter(arithmetic)=" + bytesAfter
                    + " deleted=" + deleted
                    + " bytesDeleted=" + bytesDeleted
                    + " failedDeletes=" + failedDeletes
                    + " overCap=" + overCap
                    + " deletedByClass[jp2/raw/sidecar]="
                    + deletedByClass[0] + "/"
                    + deletedByClass[1] + "/"
                    + deletedByClass[2]
                    + " bytesByClass="
                    + bytesDeletedByClass[0] + "/"
                    + bytesDeletedByClass[1] + "/"
                    + bytesDeletedByClass[2]
                    + " pass1Deleted=" + pass1Deleted
                    + " pass2Deleted=" + pass2Deleted
                    + " pass3Deleted=" + pass3Deleted
                    + " blockedBytes=" + blockedBytes
                    + " nextEligibleMs=" + nextEligibleMs
                    + " emergencyLatchedBefore=" + latchBefore
                    + " emergencyLatchedAfter=" + latchAfter
                    + " goneDeletes=" + goneDeletes
                    + " failedBytes=" + failedBytes
                    + " protectedDeleted=" + protectedDeleted
                    + " onlyCopyDeleted=" + onlyCopyDeleted
                    + " onlyCopyAgeBlocked="
                    + onlyCopyAgeBlocked
                    + " tempBytesBefore=" + tempBytesBefore;
        }
    }
    private static final java.util.concurrent.atomic.AtomicReference<
            DiskEvictSnapshot> LAST_DISK_EVICT =
            new java.util.concurrent.atomic.AtomicReference<>();
    private static final java.util.ArrayDeque<DiskEvictSnapshot>
            DISK_EVICT_RING = new java.util.ArrayDeque<>();
    private static final java.util.concurrent.atomic.AtomicLong
            DISK_EVICT_SEQUENCE =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicLong
            DISK_EVICT_PASSES =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicLong
            DISK_EVICT_CUMULATIVE_DELETED =
            new java.util.concurrent.atomic.AtomicLong();
    private static final java.util.concurrent.atomic.AtomicLong
            DISK_EVICT_CUMULATIVE_BYTES =
            new java.util.concurrent.atomic.AtomicLong();

    public static DiskEvictSnapshot lastDiskEvictSnapshot() {
        return LAST_DISK_EVICT.get();
    }
    static DiskEvictSnapshot recordDiskEvictPass(
            String trigger, TextureDiskCacheEvictor.Result r,
            int roots, long startedMs, long endedMs) {
        return recordDiskEvictPass(trigger, r, roots,
                startedMs, endedMs, diskCapBytes());
    }
    static DiskEvictSnapshot recordDiskEvictPass(
            String trigger, TextureDiskCacheEvictor.Result r,
            int roots, long startedMs, long endedMs,
            long capBytes) {
        boolean latchBefore = emergencyLatched;
        boolean latchAfter = nextEmergencyLatched(
                latchBefore, r.bytesBefore, r.bytesAfter,
                r.pass3Deleted, capBytes);
        DiskEvictSnapshot snap = new DiskEvictSnapshot(
                DISK_EVICT_SEQUENCE.incrementAndGet(),
                trigger, startedMs, endedMs, roots, r,
                capBytes, latchBefore, latchAfter);
        LAST_DISK_EVICT.set(snap);
        synchronized (DISK_EVICT_RING) {
            DISK_EVICT_RING.addLast(snap);
            while (DISK_EVICT_RING.size() > 8) {
                DISK_EVICT_RING.pollFirst();
            }
        }
        DISK_EVICT_PASSES.incrementAndGet();
        /* BUILD 9.131: scan-cost accounting. Every
         * pass records files actually walked; a
         * zero-yield pass above target extends the
         * backoff streak, any other pass resets it. */
        filesScannedTotal += r.filesScanned;
        lastPassFilesScanned = r.filesScanned;
        if (isZeroYieldPass(r.filesDeleted,
                r.bytesAfter, capBytes)) {
            zeroYieldStreak++;
            zeroYieldPassesTotal++;
            scanBackoffUntilMs = endedMs
                    + cacheScanBackoffMs(zeroYieldStreak);
        } else {
            zeroYieldStreak = 0;
            scanBackoffUntilMs = 0L;
        }
        DISK_EVICT_CUMULATIVE_DELETED.addAndGet(r.filesDeleted);
        DISK_EVICT_CUMULATIVE_BYTES.addAndGet(r.bytesDeleted);
        lastDiskEvictMs = endedMs;
        lastDiskEvictBytesBefore = r.bytesBefore;
        lastDiskEvictBytesAfter = r.bytesAfter;
        lastDiskEvictDeleted = r.filesDeleted;
        lastDiskEvictOverCap = snap.overCap;
        lastDiskEvictNextEligibleMs = r.nextEligibleMs;
        /* BUILD 9.112: set/clear per nextEmergencyLatched
         * (clear only at the emergency target). */
        emergencyLatched = latchAfter;
        /* BUILD 9.113 (desk C/D): any pass-3 deletion
         * refreshes the pressure dwell so brakes stay
         * on through refill; deleted stems feed the
         * refetch counter. BUILD 9.118: also any
         * >32 MiB pass and any pass ending <=target
         * after starting over cap. */
        if (r.pass3Deleted > 0 || pressureRefreshDue(
                r.bytesBefore, r.bytesAfter,
                r.bytesDeleted, capBytes)) {
            refreshCachePressure(endedMs);
        }
        noteEvictedStems(r.deletedStems);
        return snap;
    }
    public static void recordDiskEvictPassForTest(
            String trigger, TextureDiskCacheEvictor.Result r,
            int roots, long nowMs) {
        recordDiskEvictPass(trigger, r, roots, nowMs, nowMs);
    }
    /* BUILD 9.131: cap-explicit form so the rig can
     * prove zero-yield streak/backoff accounting at
     * a fixture cap, not the device-scaled cap. */
    public static void recordDiskEvictPassForTest(
            String trigger, TextureDiskCacheEvictor.Result r,
            int roots, long nowMs, long capBytes) {
        recordDiskEvictPass(trigger, r, roots, nowMs,
                nowMs, capBytes);
    }

    /* BUILD 9.112: the evict-thread body, extracted so
     * the rig proves the WIRING (latch passed into the
     * evictor), not just the seam -- 9.111's rig called
     * the 5-arg evictor directly while production used
     * the 4-arg latched=false overload. */
    /* BUILD 9.130: stems with a fetch or decode
     * request still pending (age-bounded). Their
     * on-disk jp2/raw is the input to queued work:
     * deleting it before first decode (backlog
     * oldest ~95 s in the ElvenMyst scan, past the
     * 150 s emergency floor once fetch wait is
     * included) forces a refetch of the same texture
     * -- the churn loop. Exempt in every pass. */
    public static final long PENDING_EXEMPT_MAX_AGE_MS =
            10L * 60L * 1000L;
    public static volatile int lastPendingProtectedCount;
    public final java.util.Set<String> pendingStems(
            long nowMs) {
        java.util.Set<String> out =
                new java.util.HashSet<>();
        try {
            for (DrawableTextureParams params
                    : pendingParams(
                            PENDING_EXEMPT_MAX_AGE_MS,
                            nowMs)) {
                if (params != null
                        && params.getUuid() != null) {
                    out.add(params.getUuid().toString()
                            .toLowerCase(
                                    java.util.Locale.US));
                }
            }
            for (DrawableTextureParams params
                    : this.textureCompressedCache
                            .pendingParams(
                                    PENDING_EXEMPT_MAX_AGE_MS,
                                    nowMs)) {
                if (params != null
                        && params.getUuid() != null) {
                    out.add(params.getUuid().toString()
                            .toLowerCase(
                                    java.util.Locale.US));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }
    public static TextureDiskCacheEvictor.Result runEvictPass(
            java.util.List<File> roots, String trigger,
            long capBytes, long graceMs, long nowMs) {
        /* BUILD 9.200 emergency floor (Perf9200):
         * while emergency-latched, guard protections
         * apply even if the guard toggles are off --
         * scans 67/68 deleted working-set only-copies
         * and refetched them in a loop. Unlatched or
         * guards-on is exact prior. Cap not raised. */
        boolean latched9200 = emergencyLatched;
        boolean churn9200 = churnGuardEnabled();
        boolean refetch9200 = refetchGuardEnabled();
        boolean floor9200 = Perf9200.floorActive9200(
                latched9200, churn9200, refetch9200);
        boolean guard = Perf9200.effectiveGuard9200(
                latched9200, churn9200);
        /* Only-copy age hold stays toggle-owned
         * (see Perf9200); floor is working-set
         * protection only. */
        boolean refetchGuard = refetch9200;
        Perf9200.lastLatched9200 = latched9200 ? 1 : 0;
        Perf9200.lastChurnGuard9200 = churn9200 ? 1 : 0;
        Perf9200.lastRefetchGuard9200 =
                refetch9200 ? 1 : 0;
        java.util.Set<String> exempt = guard
                ? INSTANCE.getInstance()
                        .pendingStems(nowMs)
                : null;
        lastPendingProtectedCount = exempt == null
                ? 0 : exempt.size();
        if (floor9200) {
            Perf9200.floorPasses9200++;
            Perf9200.floorPendingProtected9200 +=
                    lastPendingProtectedCount;
        }
        TextureDiskCacheEvictor.Result result =
                TextureDiskCacheEvictor.evictIfNeeded(
                        roots, capBytes, nowMs, graceMs,
                        emergencyLatched,
                        TexturePriorityHints.protectedStems(),
                        TexturePriorityHints.selectedStems(),
                        exempt,
                        guard ? TextureDiskCacheEvictor
                                .GUARD_PROTECTED_CEILING_EXTRA_BYTES
                                : TextureDiskCacheEvictor
                                .PROTECTED_CEILING_EXTRA_BYTES,
                        /* BUILD 9.132 refetch guard:
                         * hold fresh only-copy bundles
                         * 15 min; OFF exact 9.131.
                         * BUILD 9.200: floor does not
                         * change this hold. */
                        refetchGuard
                                ? TextureDiskCacheEvictor
                                        .ONLY_COPY_MIN_AGE_MS
                                : 0L);
        if (floor9200 && result != null) {
            /* Protected stems present in this pass
             * (recently-seen honoured by the floor). */
            Perf9200.floorOnlyCopyHeld9200 +=
                    TexturePriorityHints
                            .recentSeenCount();
        }
        recordDiskEvictPass(trigger, result,
                roots == null ? 0 : roots.size(), nowMs,
                System.currentTimeMillis(), capBytes);
        return result;
    }
    public static void clearDiskEvictHistoryForTest() {
        LAST_DISK_EVICT.set(null);
        synchronized (DISK_EVICT_RING) {
            DISK_EVICT_RING.clear();
        }
        DISK_EVICT_SEQUENCE.set(0L);
        DISK_EVICT_PASSES.set(0L);
        DISK_EVICT_CUMULATIVE_DELETED.set(0L);
        DISK_EVICT_CUMULATIVE_BYTES.set(0L);
        CACHE_DELETE_REASONS.clear();
        lastDiskEvictMs = 0L;
        lastDiskEvictBytesBefore = 0L;
        lastDiskEvictBytesAfter = 0L;
        lastDiskEvictDeleted = 0;
        lastDiskEvictOverCap = false;
        lastDiskEvictNextEligibleMs = 0L;
        /* BUILD 9.112: latch leaked across rig cases. */
        emergencyLatched = false;
        /* BUILD 9.113: pressure + refetch state too. */
        cachePressureUntilMs = 0L;
        /* BUILD 9.118: pending/nextWake + cap cache. */
        diskEvictPendingSinceMs = 0L;
        diskEvictNextWakeMs = 0L;
        capComputedMs = 0L;
        capFreeBytes = 0L;
        capCachedBytes =
                TextureDiskCacheEvictor.DEFAULT_CAP_BYTES;
        zeroYieldStreak = 0;
        zeroYieldPassesTotal = 0L;
        filesScannedTotal = 0L;
        lastPassFilesScanned = 0;
        scansAvoidedTotal = 0L;
        scanBackoffUntilMs = 0L;
        backoffSuppressedTotal = 0L;
        backoffWakeWritesTotal = 0L;
        backoffWakeEligibilityTotal = 0L;
        backoffWakeCeilingTotal = 0L;
        backoffWakeBandTotal = 0L;
        backoffWakeForceRetryTotal = 0L;
        backoffBypassedTotal = 0L;
        lastBackoffWakeReason = "none";
        synchronized (EVICTED_STEMS) {
            EVICTED_STEMS.clear();
        }
        REFETCH_AFTER_EVICT_TOTAL.set(0L);
    }
    public static String diskEvictHistorySummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("diskEvictHistory passes=")
          .append(DISK_EVICT_PASSES.get())
          .append(" cumulativeDeleted=")
          .append(DISK_EVICT_CUMULATIVE_DELETED.get())
          .append(" cumulativeBytesDeleted=")
          .append(DISK_EVICT_CUMULATIVE_BYTES.get())
          .append(" capBytes=")
          .append(diskCapBytes())
          .append(" capBaseBytes=")
          .append(TextureDiskCacheEvictor.DEFAULT_CAP_BYTES)
          .append(" capFreeBytes=")
          .append(diskCapFreeBytes())
          .append(" targetBytes=")
          .append((long) (diskCapBytes()
                  * TextureDiskCacheEvictor.TARGET_FRACTION))
          .append(" emergencyLatched=")
          .append(emergencyLatched)
          .append(" cachePressureUntilMs=")
          .append(cachePressureUntilMs)
          .append(" cachePressureActive=")
          .append(cachePressureActive())
          .append(" refetchAfterEvictTotal=")
          .append(REFETCH_AFTER_EVICT_TOTAL.get())
          /* BUILD 9.131 scan-backoff seams. */
          .append(" scanBackoff=")
          .append(scanBackoffEnabled())
          .append(" zeroYieldPasses=")
          .append(zeroYieldPassesTotal)
          .append(" zeroYieldStreak=")
          .append(zeroYieldStreak)
          .append(" filesScannedTotal=")
          .append(filesScannedTotal)
          .append(" lastPassFilesScanned=")
          .append(lastPassFilesScanned)
          .append(" scansAvoided=")
          .append(scansAvoidedTotal)
          .append(" backoffUntilMs=")
          .append(scanBackoffUntilMs)
          .append(" backoffRemainingMs=")
          .append(scanBackoffUntilMs > 0L
                  ? Math.max(0L, scanBackoffUntilMs
                          - System.currentTimeMillis())
                  : 0L)
          /* BUILD 9.132 suppressed/wake/bypass
           * accounting + refetch guard state. */
          .append(" backoffSuppressed=")
          .append(backoffSuppressedTotal)
          .append(" backoffBypassed=")
          .append(backoffBypassedTotal)
          .append(" backoffWakes[writes/eligibility"
                  + "/ceiling/band/force-retry]=")
          .append(backoffWakeWritesTotal).append("/")
          .append(backoffWakeEligibilityTotal)
          .append("/")
          .append(backoffWakeCeilingTotal).append("/")
          .append(backoffWakeBandTotal).append("/")
          .append(backoffWakeForceRetryTotal)
          .append(" lastWakeReason=")
          .append(lastBackoffWakeReason)
          .append(" refetchGuard=")
          .append(refetchGuardEnabled())
          /* BUILD 9.130 churn-guard scan seams. */
          .append(" churnGuard=")
          .append(churnGuardEnabled())
          .append(" pendingProtected=")
          .append(lastPendingProtectedCount)
          .append(" estimatedCacheBytes=")
          .append(estimatedCacheBytes())
          .append(" bytesSinceEvict=")
          .append(DISK_BYTES_SINCE_EVICT.get())
          .append(" pending=").append(DISK_EVICT_PENDING.get())
          .append(" running=").append(DISK_EVICT_RUNNING.get())
          /* BUILD 9.118: pendingSince/nextWake/
           * suppression so a stuck-looking cache state
           * is diagnosable from one scan. */
          .append(" pendingSinceMs=")
          .append(diskEvictPendingSinceMs)
          .append(" pendingAgeMs=")
          .append(DISK_EVICT_PENDING.get()
                  && diskEvictPendingSinceMs > 0L
                  ? System.currentTimeMillis()
                          - diskEvictPendingSinceMs
                  : 0L)
          .append(" nextWakeMs=").append(diskEvictNextWakeMs)
          .append(" nextWakeInMs=")
          .append(diskEvictNextWakeMs > 0L
                  ? diskEvictNextWakeMs
                          - System.currentTimeMillis()
                  : 0L)
          .append(" suppressionEligibleAtMs=")
          .append(evictEligibleAtMs(
                  lastDiskEvictNextEligibleMs,
                  LAST_DISK_EVICT_MS.get(),
                  emergencyLatched))
          .append(" suppressionActive=")
          .append(lastDiskEvictOverCap
                  && lastDiskEvictDeleted == 0
                  && System.currentTimeMillis()
                          < evictEligibleAtMs(
                                  lastDiskEvictNextEligibleMs,
                                  LAST_DISK_EVICT_MS.get(),
                                  emergencyLatched))
          .append("\n");
        synchronized (DISK_EVICT_RING) {
            for (DiskEvictSnapshot snap : DISK_EVICT_RING) {
                sb.append("  diskEvictPass ")
                  .append(snap.summary()).append("\n");
            }
        }
        return sb.toString();
    }

    /* BUILD 9.110 caller backoff seams (cache desk E2):
     * retry when the blocked set becomes eligible, not
     * on the fixed 61 s cadence that predated the 5 min
     * floor; and a zero-delete over-cap pass suppresses
     * byte/pending/timer re-walks until eligibility.
     * Retry/force triggers are never suppressed. */
    public static long evictRetryDelayMs(
            long nextEligibleMs, long nowMs) {
        return evictRetryDelayMs(nextEligibleMs, nowMs,
                false);
    }
    /* BUILD 9.112: latched retry clamp [5 s, 65 s].
     * With the 60 s emergency floor wired, a latched
     * zero-delete pass means everything left is <60 s
     * old / temp / failed, so eligibility is at most
     * ~60 s out; the 300 s clamp parked the 9.111
     * scan's next walk 214 s while inflow ran. */
    public static long evictRetryDelayMs(
            long nextEligibleMs, long nowMs,
            boolean latched) {
        if (nextEligibleMs <= 0L) {
            return 61_000L;
        }
        long delay = nextEligibleMs - nowMs;
        if (delay < 5_000L) {
            return 5_000L;
        }
        /* BUILD 9.117: latched clamp 65 s -> 160 s,
         * matching the 150 s emergency floor; waking
         * at 65 s re-walked into files that cannot be
         * eligible yet. */
        return Math.min(delay, latched ? 160_000L : 300_000L);
    }

    /* BUILD 9.112: zero-delete suppression expiry,
     * clamped to lastEvict+60 s while latched. */
    public static long evictEligibleAtMs(
            long nextEligibleMs, long lastEvictMs,
            boolean latched) {
        long eligibleAt = nextEligibleMs > 0L
                ? nextEligibleMs : lastEvictMs + 61_000L;
        if (latched) {
            /* BUILD 9.117: clamp follows the 150 s
             * emergency floor (was 60 s). */
            eligibleAt = Math.min(eligibleAt,
                    lastEvictMs + 160_000L);
        }
        return eligibleAt;
    }

    public static boolean shouldRunEvict(String trigger,
            boolean lastOverCap, int lastDeleted,
            long nowMs, long nextEligibleMs,
            long lastEvictMs) {
        return shouldRunEvict(trigger, lastOverCap,
                lastDeleted, nowMs, nextEligibleMs,
                lastEvictMs, false);
    }
    public static boolean shouldRunEvict(String trigger,
            boolean lastOverCap, int lastDeleted,
            long nowMs, long nextEligibleMs,
            long lastEvictMs, boolean latched) {
        if (!lastOverCap || lastDeleted > 0) {
            return true;
        }
        if (!("byte".equals(trigger)
                || "pending".equals(trigger)
                || "timer".equals(trigger))) {
            return true;
        }
        return nowMs >= evictEligibleAtMs(nextEligibleMs,
                lastEvictMs, latched);
    }

    /* BUILD 9.107: the evictor's exact root list, shared
     * with the dev scanner so both measure the same
     * trees (scanner walked one external base while the
     * evictor walked all bases -- incomparable numbers). */
    public final java.util.List<File> diskCacheRoots() {
        java.util.List<File> roots = new java.util.ArrayList<>();
        try {
            for (File base : GlobalOptions.INSTANCE
                    .getInstance().getAvailableCacheDirs()) {
                if (base != null) {
                    roots.add(new File(base, "tex2"));
                    roots.add(new File(base, "textures"));
                }
            }
        } catch (Throwable ignored) {
        }
        roots.add(getBaseDir());
        roots.add(getTextureTempDir());
        /* BUILD 9.108: dedupe roots here (scanner printed
         * all 6 roots; a naive sum double-counted to
         * ~1.65 GB). Evictor deduped already; now the
         * shared list itself is unique. */
        java.util.List<File> deduped =
                new java.util.ArrayList<>();
        java.util.Set<String> seenRoots9108 =
                new java.util.HashSet<>();
        for (File root : roots) {
            if (root == null) continue;
            String key;
            try {
                key = root.getCanonicalPath();
            } catch (Exception e) {
                key = root.getAbsolutePath();
            }
            if (seenRoots9108.add(key)) {
                deduped.add(root);
            }
        }
        return deduped;
    }

    /* BUILD 9.107 F0/F2: decode queue depth + summary.
     * Phase split is labelled approximate: gate-active
     * work also sits on the decompressor/loader, so
     * gateWaiting + decompressorQueued + fetchPending
     * overlaps decoded pending rather than summing to it. */
    /* BUILD 9.108 seams (rig-proven). */
    public static int decodeThreadsForCores(int cores) {
        /* BUILD 9.116: cores/3 gave the 8-core S24 two
         * decode threads against a 973-deep login
         * backlog at 100%/1024 (oldest 191 s). Firestorm
         * runs a multi-thread image-decode pool; mobile
         * form is cores/2 capped at 4 (8->4, 6->3,
         * 4->2), gate slots matching. Heat is the
         * device verdict; the cap bounds it. */
        int n = cores / 2;
        if (n < 2) n = 2;
        if (n > 4) n = 4;
        return n;
    }

    /* BUILD 9.108: skip the low-quality first decode
     * when HQ is on and the local tier is <=256: the
     * .jp2 is already local when this runs, the HQ
     * decode is capped small, and the intermediate only
     * doubled J2K work on the bottleneck thread. HQ
     * off keeps the low decode (it is the only one);
     * larger tiers keep low+high for grey-time. */
    public static boolean shouldSkipLowPhase(
            boolean highQualityTextures, int textureSizeCap) {
        return highQualityTextures
                && textureSizeCap > 0
                && textureSizeCap <= 256;
    }

    /* BUILD 9.116: under a deep decode backlog the
     * low-quality first phase is a second full J2K
     * decode per texture (low through the gate, HQ
     * straight to the decompressor) -- at cap 1024
     * with hundreds waiting, grey-time doubles the
     * queue it is meant to shorten. Skip low and
     * decode HQ once when HQ is on and the gate
     * backlog is deep; shallow queues keep the
     * progressive low->HQ behaviour exactly. HQ off
     * never skips (low is the only decode). */
    public static final int LOW_PHASE_SKIP_BACKLOG = 64;
    public static boolean shouldSkipLowPhase(
            boolean highQualityTextures, int textureSizeCap,
            int gateBacklog) {
        return shouldSkipLowPhase(highQualityTextures,
                textureSizeCap)
                || (highQualityTextures
                    && gateBacklog
                        > LOW_PHASE_SKIP_BACKLOG);
    }

    public final int decodeQueueDepth() {
        int depth = this.memoryAwareExecutor.waitingCount()
                + this.memoryAwareExecutor.activeCount();
        if (this.decompressorExecutor instanceof
                java.util.concurrent.ThreadPoolExecutor) {
            depth += ((java.util.concurrent.ThreadPoolExecutor)
                    this.decompressorExecutor).getQueue().size();
        }
        return depth;
    }
    public final String decodeQueueSummary() {
        int decompQueued = -1;
        int decompActive = -1;
        if (this.decompressorExecutor instanceof
                java.util.concurrent.ThreadPoolExecutor) {
            java.util.concurrent.ThreadPoolExecutor tpe =
                    (java.util.concurrent.ThreadPoolExecutor)
                            this.decompressorExecutor;
            decompQueued = tpe.getQueue().size();
            decompActive = tpe.getActiveCount();
        }
        long now = System.currentTimeMillis();
        return "decodeQueue gateWaiting="
                + this.memoryAwareExecutor.waitingCount()
                + " gateActive="
                + this.memoryAwareExecutor.activeCount()
                + " gatePaused="
                + this.memoryAwareExecutor.isPaused()
                + " gateOldestWaitingAgeMs="
                + this.memoryAwareExecutor
                        .oldestWaitingAgeMs(now)
                + " gateStaleExpired="
                + this.memoryAwareExecutor.staleExpiredCount()
                + " decompressorQueued=" + decompQueued
                + " decompressorActive=" + decompActive
                + " decodedPending=" + pendingRequestCount()
                + " fetchPending=" + this.textureCompressedCache
                        .pendingRequestCount()
                + " rawGateWaiting=" + this.rawLoadExecutor.waitingCount()
                + " rawGateActive=" + this.rawLoadExecutor.activeCount()
                + " decodeThreads=" + decodeThreadsForCores(Runtime.getRuntime().availableProcessors()) + " phaseSplit=approximate-overlap";
    }
    /* BUILD 9.174: deferred-fetch bookkeeping
     * peaks (identity index + one snapshot per
     * drain in StartingExecutor; admission
     * identical). Dev scan check line reads this. */
    public final String fetchQueueSummary9174() {
        return "decodePeakWaiting="
                + this.memoryAwareExecutor
                        .peakWaiting9174()
                + " decodePeakActive="
                + this.memoryAwareExecutor
                        .peakActive9174()
                + " decodeQueued="
                + this.memoryAwareExecutor
                        .totalQueued9174()
                + " decodeAdmitted="
                + this.memoryAwareExecutor
                        .totalAdmitted9174()
                + " decodeDrainScans="
                + this.memoryAwareExecutor
                        .drainScans9174()
                + " rawPeakWaiting="
                + this.rawLoadExecutor
                        .peakWaiting9174()
                + " rawPeakActive="
                + this.rawLoadExecutor
                        .peakActive9174()
                + " rawQueued="
                + this.rawLoadExecutor
                        .totalQueued9174()
                + " rawAdmitted="
                + this.rawLoadExecutor
                        .totalAdmitted9174()
                + " rawDrainScans="
                + this.rawLoadExecutor
                        .drainScans9174();
    }
    /* BUILD 9.206: HUD/selected admission during
     * the memory decode pause, both gates. Read by
     * the dev tool (check=hud9206): hudWaiting is
     * qualifying textures still queued, hudAdmitted
     * the cumulative count let through the pause. */
    public final String summary9206() {
        return "paused=" + this.memoryAwareExecutor
                        .isPaused()
                + " hudWaiting="
                + (this.memoryAwareExecutor
                        .pausedWaiting9206()
                    + this.rawLoadExecutor
                        .pausedWaiting9206())
                + " hudAdmitted="
                + (this.memoryAwareExecutor
                        .pausedAdmitted9206()
                    + this.rawLoadExecutor
                        .pausedAdmitted9206())
                + " hudActive="
                + (this.memoryAwareExecutor
                        .pausedActive9206()
                    + this.rawLoadExecutor
                        .pausedActive9206())
                + " pausedCapPerGate="
                + StartingExecutor.PAUSED_CAP9206;
    }
    public final String oldestPendingSummary(int cap) {
        StringBuilder sb = new StringBuilder(
                "oldestDecodedPending:");
        for (String line : pendingSnapshot(cap,
                System.currentTimeMillis())) {
            sb.append("\n  ").append(line);
        }
        return sb.toString();
    }

    /* BUILD 9.117 eviction trigger seam. Scan _32/_33:
     * cache above target with eviction pending but not
     * running. Two holes: (1) the 60 s throttle return
     * forgot the request entirely (no pending flag, no
     * scheduled pass) when writes slowed below the
     * 32 MiB byte trigger -- exactly when downloads
     * are squeezed; (2) nothing triggered on the
     * estimate being above target, so convergence
     * waited for writes or the 5 min timer. Now an
     * above-target estimate is itself a trigger once
     * the min interval has passed, and a throttled
     * above-target request is parked pending with a
     * scheduled delayed pass instead of forgotten.
     * shouldRunEvict zero-delete suppression and the
     * min-interval floor still bound walk frequency;
     * cap/emergency rules are untouched. */
    public static boolean evictAboveTarget(
            long estimatedBytes, long capBytes) {
        return capBytes > 0L && estimatedBytes
                > (long) (capBytes
                        * TextureDiskCacheEvictor
                                .TARGET_FRACTION);
    }
    public static boolean evictTriggerDue(boolean force,
            boolean byteTrigger, long estimatedBytes,
            long capBytes, long nowMs, long lastEvictMs) {
        if (force || byteTrigger) return true;
        if (lastEvictMs <= 0L) return true;
        if (nowMs - lastEvictMs >= DISK_EVICT_THROTTLE_MS) {
            return true;
        }
        return evictAboveTarget(estimatedBytes, capBytes)
                && nowMs - lastEvictMs
                        >= DISK_EVICT_MIN_INTERVAL_MS;
    }

    public final void maybeEvictDiskCache(boolean force) {
        maybeEvictDiskCache(force, 0L);
    }

    public final void maybeEvictDiskCache(boolean force,
            long bytesWritten) {
        maybeEvictDiskCache(force, bytesWritten,
                force ? "force" : "byte");
    }

    private void maybeEvictDiskCache(boolean force,
            long bytesWritten, final String trigger) {
        if (bytesWritten > 0L) {
            DISK_BYTES_SINCE_EVICT.addAndGet(bytesWritten);
        }
        /* BUILD 9.112: estimate-based re-latch. Bounds
         * the clear-at-target excursion to ~one commit
         * past cap instead of a full pass interval of
         * unsqueezed inflow. Squeeze + deferred drain
         * ride applyDownloadBackpressure. */
        if (!emergencyLatched && lastDiskEvictMs > 0L
                && latchOnEstimate(false,
                        estimatedCacheBytes(),
                        diskCapBytes())) {
            emergencyLatched = true;
            /* BUILD 9.113 (desk C): crossing also starts
             * the pressure dwell. */
            refreshCachePressure(System.currentTimeMillis());
            try {
                this.textureCompressedCache
                        .applyDownloadBackpressure();
            } catch (Throwable ignored) {
            }
        }
        startDiskEvictTimer();
        long now = System.currentTimeMillis();
        boolean byteTrigger = DISK_BYTES_SINCE_EVICT.get()
                >= DISK_EVICT_BYTE_TRIGGER;
        if (!evictTriggerDue(force, byteTrigger,
                estimatedCacheBytes(), diskCapBytes(),
                now, LAST_DISK_EVICT_MS.get())) {
            /* BUILD 9.117: above target but inside the
             * min interval -- park pending + schedule,
             * never forget (pending-not-running hole). */
            if (evictAboveTarget(estimatedCacheBytes(),
                    diskCapBytes())) {
                noteDiskEvictPending();
                long waitMs = DISK_EVICT_MIN_INTERVAL_MS
                        - (now - LAST_DISK_EVICT_MS.get())
                        + 100L;
                scheduleDiskEvictDelayed(
                        Math.max(100L, waitMs));
            }
            return;
        }
        /* BUILD 9.110: zero-delete over-cap suppression
         * (one walk per eligibility change, not per
         * trigger). The deferred pass is scheduled at
         * eligibility; an already-scheduled retry covers
         * it via the shared CAS. */
        /* BUILD 9.132: over-cap zero-yield backoff
         * (decideEvict9132 counts suppressed/wake/
         * bypass; OFF is the exact 9.131 decision). */
        if (!decideEvict9132(trigger,
                scanBackoffEnabled(),
                lastDiskEvictDeleted,
                lastDiskEvictBytesAfter, diskCapBytes(),
                now, scanBackoffUntilMs,
                DISK_BYTES_SINCE_EVICT.get(),
                estimatedCacheBytes(),
                lastDiskEvictOverCap,
                lastDiskEvictNextEligibleMs,
                LAST_DISK_EVICT_MS.get(),
                emergencyLatched,
                churnGuardEnabled()
                        ? TextureDiskCacheEvictor
                                .GUARD_PROTECTED_CEILING_EXTRA_BYTES
                        : TextureDiskCacheEvictor
                                .PROTECTED_CEILING_EXTRA_BYTES)) {
            noteDiskEvictPending();
            long eligibleAt = scanBackoffEnabled()
                    ? evictWakeAtMs9132(
                            lastDiskEvictNextEligibleMs,
                            LAST_DISK_EVICT_MS.get(),
                            emergencyLatched,
                            scanBackoffUntilMs)
                    : evictWakeAtMs9131(
                            lastDiskEvictNextEligibleMs,
                            LAST_DISK_EVICT_MS.get(),
                            emergencyLatched, 0L);
            scheduleDiskEvictDelayed(
                    Math.max(100L, eligibleAt - now + 100L));
            return;
        }
        /* BUILD 9.107 floor: byte/pending passes at most
         * one walk per interval unless over cap;
         * deferred pass is scheduled, not forgotten.
         * BUILD 9.113 (desk B): floor applies while
         * latched too (10 s; severe escape in
         * evictMinIntervalMs, blocked convergence via
         * lastDiskEvictOverCap above). */
        long minIntervalMs = evictMinIntervalMs(
                emergencyLatched, estimatedCacheBytes(),
                diskCapBytes());
        if (("byte".equals(trigger)
                || "pending".equals(trigger))
                && !lastDiskEvictOverCap
                && LAST_DISK_EVICT_MS.get() > 0L
                && now - LAST_DISK_EVICT_MS.get()
                        < minIntervalMs) {
            noteDiskEvictPending();
            scheduleDiskEvictDelayed(
                    minIntervalMs
                            - (now - LAST_DISK_EVICT_MS.get())
                            + 100L);
            return;
        }
        if (!DISK_EVICT_RUNNING.compareAndSet(false, true)) {
            /* Dropped pass is no longer forgotten. */
            noteDiskEvictPending();
            return;
        }
        final long bytesAtSnapshot =
                DISK_BYTES_SINCE_EVICT.get();
        final java.util.List<File> roots;
        try {
            roots = diskCacheRoots();
        } catch (Exception e) {
            DISK_EVICT_RUNNING.set(false);
            noteDiskEvictPending();
            return;
        }
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                long startedMs = System.currentTimeMillis();
                try {
                    /* BUILD 9.112: latch wired into the
                     * evictor via runEvictPass (9.111
                     * called the latched=false overload). */
                    TextureDiskCacheEvictor.Result result =
                            runEvictPass(roots, trigger,
                                    diskCapBytes(),
                                    TextureDiskCacheEvictor
                                            .DEFAULT_GRACE_MS,
                                    startedMs);
                    /* BUILD 9.112: every pass end (and so
                     * every latch transition) recomputes
                     * the download squeeze incl. the HTTP
                     * pool and drains deferred admission;
                     * 9.111 recomputed only on fetch
                     * completion / cap change. */
                    try {
                        textureCompressedCache
                                .applyDownloadBackpressure();
                    } catch (Throwable ignored) {
                    }
                    if (result.filesDeleted > 0
                            || lastDiskEvictOverCap) {
                        Debug.Printf("TextureDiskCache: recycled "
                                + "%d files, %d -> %d bytes"
                                + " overCap=%b",
                                Integer.valueOf(result.filesDeleted),
                                Long.valueOf(result.bytesBefore),
                                Long.valueOf(result.bytesAfter),
                                Boolean.valueOf(
                                        lastDiskEvictOverCap));
                    }
                    /* BUILD 9.112: latched-but-under-cap
                     * must still converge to the
                     * emergency target. */
                    if (lastDiskEvictOverCap
                            || emergencyLatched) {
                        scheduleDiskEvictRetry();
                    }
                } catch (Throwable ignored) {
                } finally {
                    LAST_DISK_EVICT_MS.set(
                            System.currentTimeMillis());
                    DISK_BYTES_SINCE_EVICT.addAndGet(
                            -bytesAtSnapshot);
                    if (DISK_BYTES_SINCE_EVICT.get() < 0L) {
                        DISK_BYTES_SINCE_EVICT.set(0L);
                    }
                    DISK_EVICT_RUNNING.set(false);
                    boolean wantPending = DISK_EVICT_PENDING
                            .getAndSet(false)
                            || DISK_BYTES_SINCE_EVICT.get()
                                    >= DISK_EVICT_BYTE_TRIGGER;
                    if (wantPending) {
                        /* BUILD 9.110: no immediate re-walk
                         * after a zero-delete over-cap
                         * pass; the eligibility retry (or
                         * delayed pass) owns the next walk
                         * and pending stays set for it. */
                        if (decideEvict9132("pending",
                                scanBackoffEnabled(),
                                lastDiskEvictDeleted,
                                lastDiskEvictBytesAfter,
                                diskCapBytes(),
                                System.currentTimeMillis(),
                                scanBackoffUntilMs,
                                DISK_BYTES_SINCE_EVICT.get(),
                                estimatedCacheBytes(),
                                lastDiskEvictOverCap,
                                lastDiskEvictNextEligibleMs,
                                LAST_DISK_EVICT_MS.get(),
                                emergencyLatched,
                                churnGuardEnabled()
                                        ? TextureDiskCacheEvictor
                                                .GUARD_PROTECTED_CEILING_EXTRA_BYTES
                                        : TextureDiskCacheEvictor
                                                .PROTECTED_CEILING_EXTRA_BYTES)) {
                            maybeEvictDiskCache(true, 0L,
                                    "pending");
                        } else {
                            noteDiskEvictPending();
                            /* BUILD 9.117: schedule the
                             * eligibility wake here too;
                             * relying on the retry thread
                             * alone left pending set with
                             * nothing running when the
                             * shared CAS was held by a
                             * delayed pass that woke to a
                             * cleared flag. BUILD 9.132:
                             * wake at eligibility inside
                             * the window, else backoff
                             * expiry -- never immediate
                             * re-walk over cap. */
                            long eligibleAt =
                                    scanBackoffEnabled()
                                            ? evictWakeAtMs9132(
                                                    lastDiskEvictNextEligibleMs,
                                                    LAST_DISK_EVICT_MS.get(),
                                                    emergencyLatched,
                                                    scanBackoffUntilMs)
                                            : evictWakeAtMs9131(
                                                    lastDiskEvictNextEligibleMs,
                                                    LAST_DISK_EVICT_MS.get(),
                                                    emergencyLatched,
                                                    0L);
                            scheduleDiskEvictDelayed(
                                    Math.max(100L,
                                            eligibleAt
                                                    - System.currentTimeMillis()
                                                    + 100L));
                        }
                    }
                }
            }
        }, "TextureDiskEvict");
        thread.setDaemon(true);
        thread.start();
    }

    /* Deferred re-pass (min-interval floor or BUILD
     * 9.110 zero-delete eligibility suppression). */
    private void scheduleDiskEvictDelayed(
            final long delayMs) {
        if (!DISK_EVICT_RETRY_SCHEDULED
                .compareAndSet(false, true)) {
            return;
        }
        diskEvictNextWakeMs = System.currentTimeMillis()
                + Math.max(100L, delayMs);
        Thread retry = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(Math.max(100L, delayMs));
                } catch (InterruptedException ignored) {
                }
                DISK_EVICT_RETRY_SCHEDULED.set(false);
                if (DISK_EVICT_PENDING.getAndSet(false)
                        || DISK_BYTES_SINCE_EVICT.get()
                                >= DISK_EVICT_BYTE_TRIGGER) {
                    maybeEvictDiskCache(true, 0L, "pending");
                }
            }
        }, "TextureDiskEvictDelayed");
        retry.setDaemon(true);
        retry.start();
    }

    private void scheduleDiskEvictRetry() {
        if (!DISK_EVICT_RETRY_SCHEDULED
                .compareAndSet(false, true)) {
            return;
        }
        /* BUILD 9.110: sleep until the blocked set is
         * eligible (clamped 5 s..5 min), not fixed 61 s. */
        /* BUILD 9.132: with no eligibility the
         * scheduled retry waits out the backoff
         * instead of re-walking every 61 s. */
        final long delayMs = evictRetryDelayMs9132(
                lastDiskEvictNextEligibleMs,
                System.currentTimeMillis(),
                emergencyLatched, scanBackoffUntilMs,
                scanBackoffEnabled());
        diskEvictNextWakeMs = System.currentTimeMillis()
                + delayMs;
        Thread retry = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ignored) {
                }
                DISK_EVICT_RETRY_SCHEDULED.set(false);
                /* The retry pass satisfies any pending
                 * intent kept by zero-delete suppression. */
                DISK_EVICT_PENDING.set(false);
                maybeEvictDiskCache(true, 0L, "retry");
            }
        }, "TextureDiskEvictRetry");
        retry.setDaemon(true);
        retry.start();
    }

    /* Timer backstop: a seated user with no new commits
     * still converges. Scans only when writes since the
     * last pass or an over-cap end state say so. */
    private void startDiskEvictTimer() {
        if (!DISK_EVICT_TIMER_STARTED
                .compareAndSet(false, true)) {
            return;
        }
        java.util.concurrent.ScheduledExecutorService timer =
                java.util.concurrent.Executors
                        .newSingleThreadScheduledExecutor(
                                new java.util.concurrent
                                        .ThreadFactory() {
                                    @Override
                                    public Thread newThread(
                                            Runnable r) {
                                        Thread t = new Thread(r,
                                                "TextureDiskEvictTimer");
                                        t.setDaemon(true);
                                        return t;
                                    }
                                });
        timer.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                try {
                    /* BUILD 9.117: above-target estimate
                     * also wakes the backstop, and the
                     * backstop ticks every 60 s (the
                     * walk itself stays gated by
                     * shouldRunEvict/min-interval). */
                    if (DISK_BYTES_SINCE_EVICT.get() > 0L
                            || lastDiskEvictOverCap
                            || emergencyLatched
                            || DISK_EVICT_PENDING.get()
                            || evictAboveTarget(
                                    estimatedCacheBytes(),
                                    diskCapBytes())) {
                        /* Non-force: evictTriggerDue
                         * bounds walk frequency. */
                        maybeEvictDiskCache(false, 0L, "timer");
                    }
                } catch (Throwable ignored) {
                }
            }
        }, 60L, 60L, java.util.concurrent.TimeUnit.SECONDS);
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
        /* BUILD 9.108: decode parallelised (Firestorm
         * image-decode pool shape, mobile-scaled).
         * Was 1 decompressor thread + 1-slot Prim gate
         * against up to 128 download threads: queue age
         * was decode-bound (176 pending, oldest 12.8 s in
         * the 9.107 scan). Gate slots match threads so
         * priority ordering still decides who runs;
         * memory pause (setTextureMemoryState) still
         * gates admission. Each request owns its OpenJPEG
         * instance; no shared native state. */
        int decodeThreads = decodeThreadsForCores(
                Runtime.getRuntime().availableProcessors());
        this.decompressorExecutor = new WeakExecutor(
                "TextureDecompressor", decodeThreads,
                new PriorityBlockingQueue());
        this.memoryAwareExecutor =
                new StartingExecutor(decodeThreads);
        this.rawLoadExecutor =
                new StartingExecutor(decodeThreads);
        /* BUILD 9.127/9.128: texture streaming policy
         * on both Prim gates (decode + raw read):
         * work-conserving far cap, explicit pressure
         * total cap. Fetch gate untouched; toggle OFF
         * is the exact 9.126 path. */
        this.memoryAwareExecutor.setAdmissionHook(
                TextureStreaming.GATE_HOOK);
        this.rawLoadExecutor.setAdmissionHook(
                TextureStreaming.GATE_HOOK);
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
    public final StartingExecutor getRawLoadExecutor() {
        return this.rawLoadExecutor;
    }

    /* BUILD 9.116 thermal load shed (Serena: severe
     * thermals + decode backlog + cache thrash).
     * Level mirrors AdaptiveGraphics thermal floor
     * 0..4, set from the 1 s adaptive tick. Decode/raw
     * gate slots shrink (floor>=3 half, floor 4 one),
     * low phase is skipped from floor 2, and fetch
     * admission caps ride TextureCompressedCache's
     * thermal term. Recovery restores full slots;
     * raising a gate admits waiting work at once
     * (StartingExecutor.setMaxConcurrentTasks).
     * Cache cap/eviction rules are unchanged -- shed
     * slows inflow, it never deletes. */
    private static volatile int thermalShedLevel;
    public static int thermalShedLevel() {
        return thermalShedLevel;
    }
    public static int thermalGateSlots(int decodeThreads,
            int shedLevel) {
        if (shedLevel >= 4) return 1;
        if (shedLevel >= 3) {
            return Math.max(1, decodeThreads / 2);
        }
        return Math.max(1, decodeThreads);
    }
    /* BUILD 9.116: periodic deferred-admission drain
     * from the 1 s adaptive tick, so parked fetches
     * re-check/age-admit even when nothing completes. */
    public final void drainDeferredFetches() {
        try {
            this.textureCompressedCache.drainDeferred();
        } catch (Throwable ignored) {
        }
    }
    public final void setThermalShedLevel(int level) {
        int clamped = Math.max(0, Math.min(4, level));
        if (clamped == thermalShedLevel) return;
        thermalShedLevel = clamped;
        int slots = thermalGateSlots(
                decodeThreadsForCores(Runtime.getRuntime()
                        .availableProcessors()), clamped);
        this.memoryAwareExecutor.setMaxConcurrentTasks(slots);
        this.rawLoadExecutor.setMaxConcurrentTasks(slots);
        try {
            this.textureCompressedCache
                    .applyDownloadBackpressure();
        } catch (Throwable ignored) {
        }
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
                try {
                    if (getParams$app_debug().getTextureClass() == TextureClass.Prim) {
                        TextureStreaming.noteQueued();
                        this.this$0.getMemoryAwareExecutor().queueRequest(this);
                    } else {
                        this.decompressorFuture = this.this$0.getDecompressorExecutor().submit(this);
                    }
                } catch (Throwable t) {
                    /* BUILD 9.105: submit/queue escape stranded
                     * the decode request + holders. */
                    Debug.Warning(t);
                    completeRequest(null);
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
            /* BUILD 9.107 F1: Prim by live hint bucket
             * (selected 3 .. unseen 7); HQ phase inherits
             * its texture's bucket instead of flat-lowest.
             * Sculpt 1 / Baked 2 ahead; other classes
             * (Terrain/Asset) at medium standing 5. */
            DrawableTextureParams params = getParams$app_debug();
            switch (WhenMappings.$EnumSwitchMapping$0[params.getTextureClass().ordinal()]) {
                case 1:
                    return 2;
                case 2:
                    return 1;
                default:
                    if (params.getTextureClass()
                            == TextureClass.Prim) {
                        return TexturePriorityHints
                                .decodePriority(
                                        params.getUuid());
                    }
                    return 5;
            }
        }

        /* BUILD 9.206: HUD/selected-flagged Prim
         * textures load during the memory pause. */
        @Override
        public boolean admitWhilePaused9206() {
            DrawableTextureParams params =
                    getParams$app_debug();
            return params.getTextureClass()
                    == TextureClass.Prim
                    && TexturePriorityHints
                            .pausedAdmission9206(
                                    params.getUuid());
        }

        @Override
        public boolean isStaleDemand() {
            DrawableTextureParams params = getParams$app_debug();
            return params.getTextureClass()
                    == TextureClass.Prim
                    && TexturePriorityHints.staleDemandFor(
                            params.getUuid(),
                            startedAtMs > 0L
                                    ? System.currentTimeMillis()
                                            - startedAtMs
                                    : 0L,
                            this.lowQualityDone);
        }

        @Override
        public void onStaleDemand() {
            completeRequest(null);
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
            if (params.getTextureClass() != TextureClass.Sculpt && params.getTextureClass() != TextureClass.Baked && this.this$0.canBeLowQuality(params) && !this.lowQualityDone && !shouldSkipLowPhase(GlobalOptions.INSTANCE.getInstance().highQualityTextures, GlobalOptions.INSTANCE.getInstance().textureSizeCap, this.this$0.getMemoryAwareExecutor().waitingCount() + (thermalShedLevel() >= 2 ? LOW_PHASE_SKIP_BACKLOG + 1 : 0))) {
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
                /* BUILD 9.127: progressive upgrade landed
                 * (low intermediate was on screen). */
                if (result != null && this.lowQualityDone) {
                    TextureStreaming.noteUpgraded();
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

        /* BUILD 9.105: gate start() throw completes the
         * request (slot already freed by the executor). */
        @Override
        public void onStartFailed(Throwable t) {
            Debug.Warning(t);
            this.this$0.getMemoryAwareExecutor()
                    .completeRequest(this);
            completeRequest(null);
        }
    }

    /* JADX INFO: compiled from: TextureCache.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u00042\u00020\u0005B)\u0012\u0006\u0010\u0006\u001a\u00020\u0002\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\b\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\rH\u0016J\b\u0010\u000f\u001a\u00020\rH\u0016J\b\u0010\u0010\u001a\u00020\rH\u0016R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/textures/TextureCache$TextureLoadRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "params", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "rawFile", "Ljava/io/File;", "(Lcom/lumiyaviewer/lumiya/res/textures/TextureCache;Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/io/File;)V", "cancelRequest", "", "execute", "run", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class TextureLoadRequest extends ResourceRequest<DrawableTextureParams, OpenJPEG> implements Runnable, Startable, ResourceConsumer, HasPriority {
        private final File rawFile;
        /* BUILD 9.99: set when the raw entry failed and this
         * request fell through to the compressed source;
         * run() then decompresses instead of re-reading raw. */
        private volatile File compressedFile;
        private volatile boolean retriedAfterEvict;
        /* BUILD 9.116: which gate admitted the current
         * phase (raw gate for the raw read, decode gate
         * for the fallthrough decompress); run()'s
         * finally releases exactly that gate. */
        private volatile StartingExecutor admittedGate;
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
            this.this$0.getRawLoadExecutor().cancelRequest(this);
            LoaderExecutor.INSTANCE.getInstance().remove(this);
            this.this$0.getTextureCompressedCache().CancelRequest(this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            try {
                if (getParams$app_debug().getTextureClass() == TextureClass.Prim) {
                    TextureStreaming.noteQueued();
                    /* BUILD 9.116: raw read queues on the
                     * raw gate, not behind J2K decodes. */
                    this.admittedGate =
                            this.this$0.getRawLoadExecutor();
                    this.admittedGate.queueRequest(this);
                } else {
                    LoaderExecutor.INSTANCE.getInstance().execute(this);
                }
            } catch (Throwable t) {
                Debug.Warning(t);
                completeRequest(null);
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
                try {
                    if (getParams$app_debug().getTextureClass()
                            == TextureClass.Prim) {
                        TextureStreaming.noteQueued();
                        this.admittedGate = this.this$0
                                .getMemoryAwareExecutor();
                        this.admittedGate.queueRequest(this);
                    } else {
                        this.this$0.getDecompressorExecutor()
                                .submit(this);
                    }
                } catch (Throwable t) {
                    Debug.Warning(t);
                    completeRequest(null);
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
            /* BUILD 9.116: capture the admitting gate at
             * phase entry; a fallthrough re-queue inside
             * the body replaces admittedGate for the next
             * phase and must not make this phase release
             * the decode gate's slot. */
            StartingExecutor phaseGate = this.admittedGate;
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
                    /* BUILD 9.105: raw-hit serve touches mtime.
                     * This is the warm-cache path every login;
                     * without it the hottest raw entries carried
                     * the oldest mtimes and disk LRU evicted
                     * them first. */
                    touchCacheFile(this.rawFile);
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
                deleteQuietly(this.rawFile, "raw-invalid");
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
                if (phaseGate != null) {
                    phaseGate.completeRequest(this);
                }
            }
        }

        @Override // com.lumiyaviewer.lumiya.res.executors.Startable
        public void start() {
            LoaderExecutor.INSTANCE.getInstance().execute(this);
        }

        @Override
        public void onStartFailed(Throwable t) {
            Debug.Warning(t);
            StartingExecutor gate = this.admittedGate;
            if (gate != null) {
                gate.completeRequest(this);
            }
            completeRequest(null);
        }

        /* BUILD 9.107 F1/F3: raw-hit loads carry the same
         * hint priority + stale expiry as decompress. */
        @Override
        public int getPriority() {
            DrawableTextureParams params = getParams$app_debug();
            if (params.getTextureClass()
                    == TextureClass.Prim) {
                return TexturePriorityHints.decodePriority(
                        params.getUuid());
            }
            if (params.getTextureClass()
                    == TextureClass.Sculpt) return 1;
            if (params.getTextureClass()
                    == TextureClass.Baked) return 2;
            return 5;
        }

        /* BUILD 9.206: HUD/selected-flagged Prim
         * textures load during the memory pause. */
        @Override
        public boolean admitWhilePaused9206() {
            DrawableTextureParams params =
                    getParams$app_debug();
            return params.getTextureClass()
                    == TextureClass.Prim
                    && TexturePriorityHints
                            .pausedAdmission9206(
                                    params.getUuid());
        }

        @Override
        public boolean isStaleDemand() {
            DrawableTextureParams params = getParams$app_debug();
            return params.getTextureClass()
                    == TextureClass.Prim
                    && this.compressedFile == null
                    && TexturePriorityHints.staleDemandFor(
                            params.getUuid(),
                            startedAtMs > 0L
                                    ? System.currentTimeMillis()
                                            - startedAtMs
                                    : 0L,
                            false);
        }

        @Override
        public void onStaleDemand() {
            completeRequest(null);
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
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_TEXTURE_DECODE);
        try {
            return decompressTextureBody9136(params,
                    source, rawFile, highQuality);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private OpenJPEG decompressTextureBody9136(DrawableTextureParams params,
            File source, File rawFile, boolean highQuality) {
        /* BUILD 9.113 (desk D): baked/sculpt jp2 stems
         * are class-free by filename; register for
         * eviction-tier protection (60 s TTL, refreshed
         * on each decode/admit). */
        if (params.getTextureClass() == TextureClass.Baked
                || params.getTextureClass()
                        == TextureClass.Sculpt) {
            TexturePriorityHints.noteProtectedClass(
                    params.getUuid());
        }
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
            if (shouldWriteDerived(emergencyLatched,
                    derivedGatePressure(),
                    params.getTextureClass())) jpeg.SaveRaw(tmpFile);
            boolean rawCommitted = false;
            long rawPriorLength = rawFile.isFile()
                    ? rawFile.length() : 0L;
            if (tmpFile.isFile() && tmpFile.length() > 0
                    && refreshEpoch(params.getUuid()) == epoch) {
                rawCommitted = tmpFile.renameTo(rawFile);
                if (!rawCommitted) {
                    deleteQuietly(tmpFile);
                }
            } else {
                deleteQuietly(tmpFile);
            }
            /* BUILD 9.127: streaming decoded counter
             * (the one J2K decode funnel). */
            TextureStreaming.noteDecoded();
            Debug.Log("Decompressed texture "
                    + rawFile.getAbsolutePath());
            /* BUILD 9.112: count only a committed rename;
             * gated/failed/pre-existing raw inflated the
             * byte accounting (and the latch estimate). */
            maybeEvictDiskCache(false,
                    derivedNetBytes(rawCommitted,
                            rawFile.isFile()
                                    ? rawFile.length() : 0L,
                            rawPriorLength,
                            churnGuardEnabled()));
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
                    deleteQuietly(file, "sidecar");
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
                    deleteQuietly(file, "sidecar");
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
                this.rawLoadExecutor.pause();
            } else {
                this.memoryAwareExecutor.unpause();
                this.rawLoadExecutor.unpause();
            }
        }
    }
}
