package com.lumiyaviewer.lumiya.render;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.slproto.users.SLGroupInfo;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TextureMemoryTracker.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0012\n\u0002\u0010\t\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u001b\u001a\u00020\u00042\u0006\u0010\u001c\u001a\u00020\u0004H\u0007J\u0010\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001c\u001a\u00020\u0004H\u0007J\u0018\u0010\u001f\u001a\u00020\u001e2\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010 \u001a\u00020!H\u0007J\u0010\u0010\"\u001a\u00020\u001e2\u0006\u0010\u001c\u001a\u00020\u0004H\u0007J\u0010\u0010#\u001a\u00020!2\u0006\u0010\u001c\u001a\u00020\u0004H\u0007J\u0010\u0010$\u001a\u00020\u001e2\u0006\u0010%\u001a\u00020\u0001H\u0007J\b\u0010&\u001a\u00020!H\u0007J\b\u0010'\u001a\u00020\u001eH\u0002J\b\u0010(\u001a\u00020\u001eH\u0007J\b\u0010)\u001a\u00020\u001eH\u0007J\u0010\u0010*\u001a\u00020\u001e2\u0006\u0010\u001c\u001a\u00020\u0004H\u0007J\b\u0010+\u001a\u00020\u001eH\u0007J\u0018\u0010,\u001a\u00020\u001e2\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010 \u001a\u00020!H\u0007J\u0010\u0010-\u001a\u00020\u001e2\u0006\u0010\u001c\u001a\u00020\u0004H\u0007J\u0010\u0010.\u001a\u00020\u001e2\u0006\u0010/\u001a\u00020\u0001H\u0007J\u0010\u00100\u001a\u00020\u001e2\u0006\u00101\u001a\u00020!H\u0002J\u0010\u00102\u001a\u00020\u001e2\u0006\u00103\u001a\u000204H\u0007J\b\u00105\u001a\u00020\u001eH\u0007J\b\u00106\u001a\u00020\u001eH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R \u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\u0001\u0018\u00010\b8\u0002@\u0002X\u0083\u000e¢\u0006\b\n\u0000\u0012\u0004\b\t\u0010\u0002R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\rX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u0016\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u000b0\rX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u000e\u0010\u0010\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00067"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/TextureMemoryTracker;", "", "()V", "PAGE_SIZE", "", "RELEASE_DELAY_FRAMES", "TEXTURE_MAX_RESERVED_MEMORY", "activeRendererRef", "Ljava/lang/ref/WeakReference;", "getActiveRendererRef$annotations", "bufMemory", "Ljava/util/concurrent/atomic/AtomicInteger;", "delayedRelease", "", "[Ljava/util/concurrent/atomic/AtomicInteger;", "delayedReleaseBuf", "delayedReleaseIndex", "inflightLowMemory", "Ljava/util/concurrent/atomic/AtomicBoolean;", "openJpegMemoryMmapped", "openJpegMemoryUsed", "rendererLock", "stalled", "textureMemoryLimit", "Ljava/util/concurrent/atomic/AtomicLong;", "textureMemoryReserved", "textureMemoryUsed", "actualSize", "i", "allocBufferMemory", "", "allocOpenJpegMemory", "isMmapped", "", "allocTextureMemory", "canAllocateMemory", "clearActiveRenderer", "obj", "hasActiveRenderer", "printStats", "releaseAllFrameMemory", "releaseAllGLMemory", "releaseBufferMemory", "releaseFrameMemory", "releaseOpenJpegMemory", "releaseTextureMemory", "setActiveRenderer", "activeRenderer", "setInflightMemoryLow", "inflightMemoryLow", "setMemoryLimit", "memoryLimit", "", "stall", "updateInflightMemoryLow", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TextureMemoryTracker {
    private static final int PAGE_SIZE = 4096;
    private static final int RELEASE_DELAY_FRAMES = 4;
    private static final int TEXTURE_MAX_RESERVED_MEMORY = 33554432;
    private static WeakReference<Object> activeRendererRef;
    private static final AtomicInteger[] delayedRelease;
    private static final AtomicInteger[] delayedReleaseBuf;
    private static final AtomicInteger delayedReleaseIndex;
    private static final Object rendererLock;
    private static final AtomicBoolean stalled;
    public static final TextureMemoryTracker INSTANCE = new TextureMemoryTracker();
    private static volatile int textureMemoryReserved = 33554432;
    private static final AtomicInteger textureMemoryUsed = new AtomicInteger(0);
    private static final AtomicInteger openJpegMemoryUsed = new AtomicInteger(0);
    private static final AtomicInteger openJpegMemoryMmapped = new AtomicInteger(0);
    private static final AtomicLong textureMemoryLimit = new AtomicLong(SLGroupInfo.GP_LAND_MANAGE_ALLOWED);
    private static final AtomicBoolean inflightLowMemory = new AtomicBoolean(false);
    private static final AtomicInteger bufMemory = new AtomicInteger(0);

    @Nullable
    private static /* synthetic */ void getActiveRendererRef$annotations() {
    }

    private TextureMemoryTracker() {
    }

    static {
        AtomicInteger[] atomicIntegerArr = new AtomicInteger[4];
        for (int i = 0; i < 4; i++) {
            atomicIntegerArr[i] = new AtomicInteger(0);
        }
        delayedRelease = atomicIntegerArr;
        AtomicInteger[] atomicIntegerArr2 = new AtomicInteger[4];
        for (int i2 = 0; i2 < 4; i2++) {
            atomicIntegerArr2[i2] = new AtomicInteger(0);
        }
        delayedReleaseBuf = atomicIntegerArr2;
        delayedReleaseIndex = new AtomicInteger(0);
        stalled = new AtomicBoolean(false);
        rendererLock = new Object();
    }

    @JvmStatic
    public static final int actualSize(int i) {
        return (((i + 4096) - 1) / 4096) * 4096;
    }

    @JvmStatic
    public static final void allocBufferMemory(int i) {
        bufMemory.addAndGet(actualSize(i));
        INSTANCE.printStats();
    }

    @JvmStatic
    public static final void allocOpenJpegMemory(int i, boolean isMmapped) {
        int size = actualSize(i);
        if (isMmapped) {
            openJpegMemoryMmapped.addAndGet(size);
        }
        openJpegMemoryUsed.addAndGet(size);
        INSTANCE.updateInflightMemoryLow();
        INSTANCE.printStats();
    }

    @JvmStatic
    public static final void allocTextureMemory(int i) {
        textureMemoryUsed.addAndGet(actualSize(i));
        INSTANCE.updateInflightMemoryLow();
        INSTANCE.printStats();
    }

    @JvmStatic
    public static final boolean canAllocateMemory(int i) {
        return !stalled.get() && ((((long) textureMemoryUsed.get()) + ((long) bufMemory.get())) + ((long) actualSize(i))) + ((long) textureMemoryReserved) < textureMemoryLimit.get();
    }

    @JvmStatic
    public static final void clearActiveRenderer(Object obj) {
        Intrinsics.checkNotNullParameter(obj, "obj");
        synchronized (rendererLock) {
            WeakReference<Object> weakReference = activeRendererRef;
            Object current = weakReference != null ? weakReference.get() : null;
            if (current == obj || current == null) {
                activeRendererRef = null;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @JvmStatic
    public static final boolean hasActiveRenderer() {
        boolean z;
        synchronized (rendererLock) {
            WeakReference<Object> weakReference = activeRendererRef;
            z = (weakReference != null ? weakReference.get() : null) != null;
        }
        return z;
    }

    private final void printStats() {
        if (Debug.isDebugBuild()) {
            Debug.Printf("Texture mem used: %d Mb oj %d mmap %d tot %d limit %d Mb buf %dk", Integer.valueOf(textureMemoryUsed.get() / 1048576), Integer.valueOf(openJpegMemoryUsed.get() / 1048576), Integer.valueOf(openJpegMemoryMmapped.get() / 1048576), Integer.valueOf((textureMemoryUsed.get() + openJpegMemoryUsed.get()) / 1048576), Long.valueOf(textureMemoryLimit.get() / ((long) 1048576)), Integer.valueOf(bufMemory.get() / 1024));
        }
    }

    @JvmStatic
    public static final void releaseAllFrameMemory() {
        for (int i = 0; i < 4; i++) {
            delayedRelease[i].set(0);
            delayedReleaseBuf[i].set(0);
        }
        delayedReleaseIndex.set(0);
    }

    @JvmStatic
    public static final void releaseAllGLMemory() {
        textureMemoryUsed.set(0);
        bufMemory.set(0);
        stalled.set(false);
        /* BUILD 9.205: context teardown must not leave
         * the decode pause latched on stale counts. */
        INSTANCE.updateInflightMemoryLow();
        INSTANCE.printStats();
    }

    @JvmStatic
    public static final void releaseBufferMemory(int i) {
        delayedReleaseBuf[delayedReleaseIndex.get()].addAndGet(actualSize(i));
    }

    @JvmStatic
    public static final void releaseFrameMemory() {
        boolean z;
        int incrementAndGet = delayedReleaseIndex.incrementAndGet();
        if (incrementAndGet >= 4) {
            delayedReleaseIndex.set(0);
            incrementAndGet = 0;
        }
        int andSet = delayedRelease[incrementAndGet].getAndSet(0);
        int andSet2 = delayedReleaseBuf[incrementAndGet].getAndSet(0);
        if (andSet != 0) {
            textureMemoryUsed.addAndGet(-andSet);
            z = true;
        } else {
            z = false;
        }
        boolean changed = z;
        if (andSet2 != 0) {
            bufMemory.addAndGet(-andSet2);
            changed = true;
        }
        if (changed) {
            INSTANCE.updateInflightMemoryLow();
            INSTANCE.printStats();
            stalled.set(false);
        }
    }

    @JvmStatic
    public static final void releaseOpenJpegMemory(int i, boolean isMmapped) {
        int size = actualSize(i);
        if (isMmapped) {
            openJpegMemoryMmapped.addAndGet(-size);
        }
        openJpegMemoryUsed.addAndGet(-size);
        INSTANCE.updateInflightMemoryLow();
    }

    @JvmStatic
    public static final void releaseTextureMemory(int i) {
        delayedRelease[delayedReleaseIndex.get()].addAndGet(actualSize(i));
    }

    @JvmStatic
    public static final void setActiveRenderer(Object activeRenderer) {
        Intrinsics.checkNotNullParameter(activeRenderer, "activeRenderer");
        synchronized (rendererLock) {
            activeRendererRef = new WeakReference<>(activeRenderer);
            Unit unit = Unit.INSTANCE;
        }
    }

    /* BUILD 9.205 crowd native/texture memory (scan0:
     * PSS 5.4 GB, nativeAlloc 3.0 GB, heap only
     * 308/512 MB, decode gate 556 waiting oldest
     * 84 s, 560 decoded pending, cache emergency-
     * latched, black screen then login). The decode/
     * raw pause (setTextureMemoryState) only engaged
     * when GL texture + decoded OpenJPEG memory
     * reached 150% of the user's texture memory
     * limit -- genuine original code, same in Redux
     * -- so at the default 1024 MB limit decoding
     * kept producing native raw images until counted
     * texture+decoded passed 1.5 GB, on top of mesh/
     * geometry/outfit native memory this tracker
     * does not count. Now the pause engages at the
     * limit itself and releases at 7/8 of it
     * (hysteresis, so it cannot flap per alloc), and
     * changing the limit re-evaluates at once.
     * canAllocateMemory still excludes decoded raw
     * deliberately: GL uploads are what let decoded
     * images leave the raw cache, so blocking uploads
     * on decoded memory would trap it. No new
     * toggle; the existing texture_memory_limit
     * setting (Settings, default 1024 MB) is the
     * bound, and the unlimited value never engages,
     * exactly as before. */
    private static final AtomicLong inflightEngagements9205 =
            new AtomicLong();
    private static final AtomicLong inflightReleases9205 =
            new AtomicLong();
    private static final AtomicLong peakCombined9205 =
            new AtomicLong();

    public static boolean inflightLow9205(boolean wasLow,
            long combinedBytes, long limitBytes) {
        if (limitBytes <= 0L) {
            return false;
        }
        if (wasLow) {
            return combinedBytes > (limitBytes * 7L) / 8L;
        }
        return combinedBytes >= limitBytes;
    }

    public static long engagements9205() {
        return inflightEngagements9205.get();
    }

    public static String summary9205() {
        long texture = textureMemoryUsed.get();
        long decoded = openJpegMemoryUsed.get();
        return "limitMB=" + (textureMemoryLimit.get() >> 20)
                + " textureMB=" + (texture >> 20)
                + " decodedMB=" + (decoded >> 20)
                + " bufMB=" + (bufMemory.get() >> 20)
                + " combinedMB=" + ((texture + decoded) >> 20)
                + " peakCombinedMB="
                + (peakCombined9205.get() >> 20)
                + " low=" + (inflightLowMemory.get() ? 1 : 0)
                + " engagements=" + inflightEngagements9205.get()
                + " releases=" + inflightReleases9205.get();
    }

    private final void setInflightMemoryLow(boolean inflightMemoryLow) {
        if (inflightLowMemory.getAndSet(inflightMemoryLow) != inflightMemoryLow) {
            if (inflightMemoryLow) {
                inflightEngagements9205.incrementAndGet();
            } else {
                inflightReleases9205.incrementAndGet();
            }
            TextureCache.INSTANCE.getInstance().setTextureMemoryState(inflightMemoryLow);
        }
    }

    @JvmStatic
    public static final void setMemoryLimit(long memoryLimit) {
        textureMemoryLimit.set(memoryLimit);
        long quarter = memoryLimit / ((long) 4);
        textureMemoryReserved = quarter <= SLGroupInfo.GP_LAND_ALLOW_CREATE ? (int) quarter : 33554432;
        /* BUILD 9.205: a limit change takes effect now,
         * not at the next alloc/release. */
        INSTANCE.updateInflightMemoryLow();
    }

    @JvmStatic
    public static final void stall() {
        stalled.set(true);
    }

    private final void updateInflightMemoryLow() {
        long combined = ((long) textureMemoryUsed.get())
                + ((long) openJpegMemoryUsed.get());
        long peak = peakCombined9205.get();
        while (combined > peak
                && !peakCombined9205.compareAndSet(peak, combined)) {
            peak = peakCombined9205.get();
        }
        setInflightMemoryLow(inflightLow9205(
                inflightLowMemory.get(), combined,
                textureMemoryLimit.get()));
    }
}
