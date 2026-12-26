package com.lumiyaviewer.lumiya.render;

import java.util.concurrent.atomic.AtomicLong;

/* BUILD 9.136: allocation sampling + round-4 fix
 * counters.
 *
 * Why: 9.135-dev Sunshine Bay scans (2026-12-25
 * 16:36-16:37 MST) showed the 9.135 encoder
 * workspace engaged (ETC2 3.27M blocks, ASTC 49.5k,
 * TE reuse 6082) yet process allocation still ran
 * +1.34GB/106s (~12.7MB/s) with media master off.
 * Rounds 9.133-9.135 fixed convicted sites by audit;
 * the remaining dominant allocator was not convicted
 * by counters alone, so this build measures it.
 *
 * Sampling design (dev only in practice):
 *  - samplingEnabled defaults false and nothing in
 *    the clean build enables it; the dev tool's
 *    Feature-checks scan enables it (and calls
 *    Debug.startAllocCounting) so a scan, a wait, and
 *    a second scan rank the subsystems. Clean cost is
 *    one volatile read per instrumented unit.
 *  - Each category wraps one unit of work (a render
 *    frame, an object update, a texture decode...).
 *    1-in-N units are sampled (N per category below,
 *    chosen so sampled units stay rare: render 1/60,
 *    object update 1/32, texture decode 1/2, sidecar
 *    encode 1/1 on its single worker, fetch 1/4,
 *    spatial rebuild 1/16, cache scan 1/1, geometry
 *    build 1/8, material parse 1/4). A sampled unit
 *    reads the current thread's ART allocation size
 *    and count before/after (Debug.getThreadAllocSize
 *    /Count, cumulative since startAllocCounting, so
 *    the delta is this thread's allocation inside the
 *    unit, unpolluted by other threads).
 *  - Nested units: only the outermost sampled unit
 *    on a thread is measured; inner units still count
 *    as units but are not sampled, so categories do
 *    not double-count the same bytes. Work nested
 *    inside a sampled render frame (GL load queue,
 *    sidecar read) is attributed to renderFrame; the
 *    exact siteBytes counters below still separate
 *    the big known arrays inside it.
 *  - siteBytes: exact bytes of the big arrays at
 *    instrumented sites (sidecar file read, pixel
 *    copy), counted for every unit while sampling,
 *    sampled or not. If the thread-alloc API returns
 *    zero on this ART (deprecated API), sampledBytes
 *    stays 0 while units move -- that itself is
 *    printed (allocApiLive) and siteBytes + units
 *    still rank the texture pipeline.
 *  - Extrapolation: sampledBytes * units / samples
 *    per category, summed against the process
 *    bytesAllocated delta since sampling started;
 *    coveragePct says how much of the process total
 *    the instrumented categories explain. The
 *    remainder is uninstrumented (network/LLSD
 *    parsing, WebView JS, UI, ...).
 *  - Rate cap: sampling auto-stops after 30 minutes
 *    or 200k samples in any category, whichever
 *    first, so a forgotten dev session cannot keep
 *    alloc counting on forever. It never allocates
 *    per unit beyond the frame holder on sampled
 *    units, and never logs.
 *
 * Fix counters (gated by gl_gc_reduction, default
 * ON; OFF = exact 9.135 at gated sites) count
 * distinct allocations/bytes actually avoided:
 * double sidecar encode, sidecar read/write copies,
 * downsample buffers, withMaterials short-circuit
 * widening, plus miss reasons for that short-circuit
 * (it read 0 in every 9.135 scan while TE reuse
 * moved -- the reasons say which key field failed).
 */
public final class Perf9136 {
    private Perf9136() {
    }

    public static final int CAT_RENDER_FRAME = 0;
    public static final int CAT_OBJECT_UPDATE = 1;
    public static final int CAT_TEXTURE_DECODE = 2;
    public static final int CAT_TEXTURE_FETCH = 3;
    public static final int CAT_SIDECAR = 4;
    public static final int CAT_SPATIAL_REBUILD = 5;
    public static final int CAT_CACHE_SCAN = 6;
    public static final int CAT_GEOMETRY_BUILD = 7;
    public static final int CAT_MATERIAL_PARSE = 8;
    /* BUILD 9.137: widened into the uninstrumented
     * remainder (her 9.136 scans: coverage ~11%).
     * Same outermost-sampled nesting guard, so a
     * sampled messageHandle containing objectUpdate
     * work is counted once, at the outer category;
     * unsampled outer units let inner categories
     * sample normally. */
    public static final int CAT_PACKET_DECODE = 9;
    public static final int CAT_MESSAGE_HANDLE = 10;
    public static final int CAT_LLSD_PARSE = 11;
    public static final int CAT_CAPS_EVENT = 12;
    public static final int CAT_AVATAR_ANIM = 13;
    public static final int CAT_CHAT = 14;
    public static final int CAT_GL_LOAD_QUEUE = 15;
    public static final int CAT_SPATIAL_OBJECTS = 16;
    public static final int CAT_PARTICLE_DRAW = 17;
    public static final int CAT_COUNT = 18;

    private static final String[] CAT_NAMES = {
        "renderFrame", "objectUpdate", "textureDecode",
        "textureFetch", "sidecarEncode", "spatialRebuild",
        "cacheScan", "geometryBuild", "materialParse",
        "packetDecode", "messageHandle", "llsdParse",
        "capsEvent", "avatarAnim", "chat",
        "glLoadQueue", "spatialObjects", "particleDraw"
    };
    private static final int[] SAMPLE_EVERY = {
        60, 32, 2, 4, 1, 16, 1, 8, 4,
        8, 8, 2, 2, 4, 2, 4, 8, 16
    };
    private static final long MAX_SAMPLING_MS =
            30L * 60L * 1000L;
    private static final long MAX_SAMPLES_PER_CAT =
            200000L;

    private static final AtomicLong[] UNITS =
            new AtomicLong[CAT_COUNT];
    private static final AtomicLong[] SAMPLES =
            new AtomicLong[CAT_COUNT];
    private static final AtomicLong[] SAMPLED_BYTES =
            new AtomicLong[CAT_COUNT];
    private static final AtomicLong[] SAMPLED_COUNT =
            new AtomicLong[CAT_COUNT];
    private static final AtomicLong[] SITE_BYTES =
            new AtomicLong[CAT_COUNT];
    static {
        for (int i = 0; i < CAT_COUNT; i++) {
            UNITS[i] = new AtomicLong();
            SAMPLES[i] = new AtomicLong();
            SAMPLED_BYTES[i] = new AtomicLong();
            SAMPLED_COUNT[i] = new AtomicLong();
            SITE_BYTES[i] = new AtomicLong();
        }
    }

    /* Fix counters: distinct avoided allocations/bytes. */
    public static volatile long doubleSidecarAvoided;
    public static volatile long doubleSidecarPixelBytesAvoided;
    public static volatile long sidecarReadCopyBytesAvoided;
    public static volatile long sidecarWriteCopyBytesAvoided;
    public static volatile long downsampleBytesAvoided;
    public static volatile long pixelCopyAvoidedOnDrop;
    public static volatile long shortCircuitEquals9136;
    public static volatile long shortCircuitKindIgnored9136;
    /* withMaterials short-circuit miss reasons. */
    public static volatile long missFirstDelivery;
    public static volatile long missRawIdentity;
    public static volatile long missMaterialsToggle;
    public static volatile long missMediaState;
    public static volatile long missDeliveryKind;

    public static long totalAvoided() {
        return doubleSidecarAvoided
                + shortCircuitEquals9136
                + shortCircuitKindIgnored9136
                + pixelCopyAvoidedOnDrop;
    }

    /* ---- sampling core ---- */

    public interface AllocProbe {
        int threadAllocSize();
        int threadAllocCount();
    }

    private static volatile AllocProbe probe =
            new AllocProbe() {
                @Override public int threadAllocSize() {
                    return android.os.Debug
                            .getThreadAllocSize();
                }
                @Override public int threadAllocCount() {
                    return android.os.Debug
                            .getThreadAllocCount();
                }
            };

    public static void setProbeForTest(AllocProbe p) {
        probe = p;
    }

    private static volatile boolean samplingEnabled;
    private static volatile boolean allocCountingStarted;
    private static volatile long samplingStartMs;
    private static volatile long startBytesAllocated = -1L;
    private static volatile boolean samplingCapped;

    private static final class Frame {
        int cat;
        int startSize;
        int startCount;
    }

    private static final ThreadLocal<Frame> ACTIVE =
            new ThreadLocal<Frame>();

    public static boolean samplingEnabled() {
        return samplingEnabled;
    }

    /* Called only by the dev tool. Idempotent; a
     * second call after the cap re-arms a fresh
     * window (counters reset) so scan-wait-scan can
     * be repeated deliberately. */
    public static synchronized void enableSampling() {
        if (samplingEnabled) return;
        resetSamplingCounters();
        try {
            android.os.Debug.startAllocCounting();
            allocCountingStarted = true;
        } catch (Throwable t) {
            allocCountingStarted = false;
        }
        samplingStartMs = System.currentTimeMillis();
        startBytesAllocated = processBytesAllocated();
        samplingCapped = false;
        samplingEnabled = true;
    }

    public static synchronized void disableSampling() {
        samplingEnabled = false;
        try {
            android.os.Debug.stopAllocCounting();
        } catch (Throwable t) {
            // counting state is best-effort dev tooling
        }
    }

    private static long processBytesAllocated() {
        try {
            String v = android.os.Debug.getRuntimeStat(
                    "art.gc.bytes-allocated");
            return v == null ? -1L : Long.parseLong(v);
        } catch (Throwable t) {
            return -1L;
        }
    }

    /* Begin one unit. Returns the category as token
     * when this unit is sampled, else -1. Cheap when
     * sampling is off (one volatile read). */
    public static int begin(int cat) {
        if (!samplingEnabled) return -1;
        if (cat < 0 || cat >= CAT_COUNT) return -1;
        long unit = UNITS[cat].incrementAndGet();
        if (unit % SAMPLE_EVERY[cat] != 0L) return -1;
        if (ACTIVE.get() != null) return -1;
        if (SAMPLES[cat].get() >= MAX_SAMPLES_PER_CAT
                || System.currentTimeMillis()
                        - samplingStartMs
                        > MAX_SAMPLING_MS) {
            samplingCapped = true;
            samplingEnabled = false;
            return -1;
        }
        try {
            Frame f = new Frame();
            f.cat = cat;
            f.startSize = probe.threadAllocSize();
            f.startCount = probe.threadAllocCount();
            ACTIVE.set(f);
            return cat;
        } catch (Throwable t) {
            return -1;
        }
    }

    public static void end(int token) {
        if (token < 0) return;
        Frame f = ACTIVE.get();
        if (f == null || f.cat != token) return;
        ACTIVE.set(null);
        try {
            int sizeDelta = probe.threadAllocSize()
                    - f.startSize;
            int countDelta = probe.threadAllocCount()
                    - f.startCount;
            SAMPLES[token].incrementAndGet();
            if (sizeDelta > 0) {
                SAMPLED_BYTES[token]
                        .addAndGet(sizeDelta);
            }
            if (countDelta > 0) {
                SAMPLED_COUNT[token]
                        .addAndGet(countDelta);
            }
        } catch (Throwable t) {
            // dev tooling must never break the unit
        }
    }

    /* Exact big-array bytes at an instrumented site,
     * counted for every unit while sampling. */
    public static void siteBytes(int cat, long bytes) {
        if (!samplingEnabled || bytes <= 0L) return;
        if (cat < 0 || cat >= CAT_COUNT) return;
        SITE_BYTES[cat].addAndGet(bytes);
    }

    public static long units(int cat) {
        return UNITS[cat].get();
    }

    public static long samples(int cat) {
        return SAMPLES[cat].get();
    }

    public static long sampledBytes(int cat) {
        return SAMPLED_BYTES[cat].get();
    }

    public static long extrapolatedBytes(int cat) {
        long s = SAMPLES[cat].get();
        if (s <= 0L) return 0L;
        return SAMPLED_BYTES[cat].get()
                * UNITS[cat].get() / s;
    }

    private static void resetSamplingCounters() {
        for (int i = 0; i < CAT_COUNT; i++) {
            UNITS[i].set(0L);
            SAMPLES[i].set(0L);
            SAMPLED_BYTES[i].set(0L);
            SAMPLED_COUNT[i].set(0L);
            SITE_BYTES[i].set(0L);
        }
    }

    public static void resetForTest() {
        resetSamplingCounters();
        samplingEnabled = false;
        samplingCapped = false;
        allocCountingStarted = false;
        startBytesAllocated = -1L;
        doubleSidecarAvoided = 0L;
        doubleSidecarPixelBytesAvoided = 0L;
        sidecarReadCopyBytesAvoided = 0L;
        sidecarWriteCopyBytesAvoided = 0L;
        downsampleBytesAvoided = 0L;
        pixelCopyAvoidedOnDrop = 0L;
        shortCircuitEquals9136 = 0L;
        shortCircuitKindIgnored9136 = 0L;
        missFirstDelivery = 0L;
        missRawIdentity = 0L;
        missMaterialsToggle = 0L;
        missMediaState = 0L;
        missDeliveryKind = 0L;
    }

    /* Test seam: force-enable without Android Debug
     * (rig probe supplies the numbers). */
    public static synchronized void enableSamplingForTest() {
        resetSamplingCounters();
        samplingStartMs = System.currentTimeMillis();
        startBytesAllocated = -1L;
        samplingCapped = false;
        allocCountingStarted = true;
        samplingEnabled = true;
    }

    public static String fixSummary() {
        return "alloc9136 enabled=" + Perf9131.gcEnabled()
                + " doubleSidecarAvoided="
                + doubleSidecarAvoided
                + " doubleSidecarPixelBytesAvoided="
                + doubleSidecarPixelBytesAvoided
                + " sidecarReadCopyBytesAvoided="
                + sidecarReadCopyBytesAvoided
                + " sidecarWriteCopyBytesAvoided="
                + sidecarWriteCopyBytesAvoided
                + " downsampleBytesAvoided="
                + downsampleBytesAvoided
                + " pixelCopyAvoidedOnDrop="
                + pixelCopyAvoidedOnDrop
                + " shortCircuitEquals="
                + shortCircuitEquals9136
                + " shortCircuitKindIgnored="
                + shortCircuitKindIgnored9136
                + " miss[first/rawIdentity/materials/"
                + "media/kind]=" + missFirstDelivery
                + "/" + missRawIdentity
                + "/" + missMaterialsToggle
                + "/" + missMediaState
                + "/" + missDeliveryKind
                + " totalAvoided=" + totalAvoided();
    }

    /* Multi-line sampling report for the dev scan.
     * First line is the window/process context; one
     * line per category follows, ranked as printed
     * (fixed order, extrapolatedBytes is the rank
     * key). allocApiLive=false means sampled units
     * moved but the thread-alloc API returned zero
     * bytes -- siteBytes/units are then the evidence. */
    public static String samplingSummary() {
        long now = System.currentTimeMillis();
        long elapsedMs = samplingStartMs > 0L
                ? Math.max(0L, now - samplingStartMs) : 0L;
        long procNow = processBytesAllocated();
        long procDelta = (startBytesAllocated >= 0L
                && procNow >= startBytesAllocated)
                ? procNow - startBytesAllocated : -1L;
        long extrapolatedTotal = 0L;
        long sampledTotal = 0L;
        for (int i = 0; i < CAT_COUNT; i++) {
            extrapolatedTotal += extrapolatedBytes(i);
            sampledTotal += SAMPLED_BYTES[i].get();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("allocSample9136 sampling=")
          .append(samplingEnabled)
          .append(" capped=").append(samplingCapped)
          .append(" allocCounting=")
          .append(allocCountingStarted)
          .append(" allocApiLive=")
          .append(sampledTotal > 0L)
          .append(" elapsedMs=").append(elapsedMs)
          .append(" processBytesDelta=")
          .append(procDelta)
          .append(" processMBps=")
          .append(elapsedMs > 0L && procDelta >= 0L
                  ? (procDelta * 1000L / elapsedMs
                          / 1048576L) : -1L)
          .append(" extrapolatedTotal=")
          .append(extrapolatedTotal)
          .append(" coveragePct=")
          .append(procDelta > 0L
                  ? (extrapolatedTotal * 100L
                          / procDelta) : -1L)
          /* BUILD 9.137: the uninstrumented remainder
           * in the same units, so coverage is
           * interpretable without arithmetic. */
          .append(" remainderBytes=")
          .append(procDelta > 0L
                  ? Math.max(0L,
                          procDelta - extrapolatedTotal)
                  : -1L)
          .append(" remainderKBps=")
          .append(elapsedMs > 0L && procDelta > 0L
                  ? (Math.max(0L,
                          procDelta - extrapolatedTotal)
                          * 1000L / elapsedMs / 1024L)
                  : -1L)
          .append(" categories9137=18");
        for (int i = 0; i < CAT_COUNT; i++) {
            long u = UNITS[i].get();
            long s = SAMPLES[i].get();
            sb.append("\nallocSample9136 cat=")
              .append(CAT_NAMES[i])
              .append(" units=").append(u)
              .append(" samples=").append(s)
              .append(" sampledBytes=")
              .append(SAMPLED_BYTES[i].get())
              .append(" sampledCount=")
              .append(SAMPLED_COUNT[i].get())
              .append(" bytesPerUnit=")
              .append(s > 0L
                      ? SAMPLED_BYTES[i].get() / s : 0L)
              .append(" extrapolatedBytes=")
              .append(extrapolatedBytes(i))
              .append(" extrapolatedMBps=")
              .append(elapsedMs > 0L
                      ? (extrapolatedBytes(i) * 1000L
                              / elapsedMs / 1048576L)
                      : 0L)
              /* BUILD 9.137: MBps integer-truncated
               * every sub-1MB/s category to 0 in her
               * 9.136 scans; KBps ranks them. */
              .append(" extrapolatedKBps=")
              .append(elapsedMs > 0L
                      ? (extrapolatedBytes(i) * 1000L
                              / elapsedMs / 1024L)
                      : 0L)
              .append(" siteBytes=")
              .append(SITE_BYTES[i].get());
        }
        return sb.toString();
    }
}
