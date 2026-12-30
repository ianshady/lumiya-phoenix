package com.lumiyaviewer.lumiya.render;

/* BUILD 9.195: fix the 9.194 black avatar +
 * memory collapse (scans 62/63, ElvenMyst crowd).
 *
 * Convicted carriers, from the scan counters
 * joined to the code:
 *
 *  1. BOGUS MULTI-DRAW. The 9.193 native probe
 *     trusted eglGetProcAddress(
 *     "glMultiDrawElementsIndirectEXT") alone.
 *     On Nessa's S24 Ultra that returns a non-null
 *     stub even though the extension is absent:
 *     scan 62/63 show check=mdraw9193 multiExt=1
 *     and multiDraws=8595 while the independent
 *     Phase 5 census (GL_EXTENSIONS string) shows
 *     multiDraw=0. In 9.193 only small 2-draw
 *     opaque batches took that path; 9.194 sent
 *     8,595 of 8,769 alpha draws through it, so
 *     the alpha/cutoff surface of the outfit was
 *     submitted to an entry point the device does
 *     not implement -- the all-black avatar.
 *     Fix: multi-draw is allowed only when the
 *     GL_EXTENSIONS string advertises
 *     GL_EXT_multi_draw_indirect AND the entry
 *     point resolves. Alpha packets additionally
 *     draw through the exact Java loop in this
 *     build (never native), so the device-
 *     confirmed 9.192 alpha look cannot depend on
 *     any native executor behaviour; opaque
 *     packets keep ES 3.1 indirect (core API,
 *     version-string gated) with the existing
 *     fail-open latch.
 *
 *  2. UNBOUNDED COMPILED RETENTION. The 9.191
 *     budget only gated SCHEDULING (total < 96 MB
 *     at schedule time, own bytes subtracted):
 *     installs were uncapped per outfit, several
 *     avatars could schedule before any install
 *     registered, the compile queue was
 *     unbounded, replaced/evicted outfits were
 *     never GL-released (buffers freed only by
 *     phantom reference after GC), CPU vertex/
 *     index copies were retained beside the GL
 *     buffers, and nothing evicted stale outfits.
 *     Scan 63: 99 rebuilds, 250 chunks, 16.1M
 *     packed vertices compiled, then compiled
 *     counters froze (budget full, keys churned)
 *     while bypassBudget/compiling kept rising --
 *     every avatar fell back to the exact path
 *     under memory pressure and native/PSS
 *     ballooned (1.66 -> 4.37 GB native).
 *     Fix: hard bounds everywhere -- 64 MB total
 *     retained budget, 16 MB per outfit (larger
 *     stays exact), at most 2 compiles in flight,
 *     per-avatar compile throttle, LRU eviction
 *     of idle compiled outfits with explicit GL
 *     release on the render thread, replaced
 *     outfits queued for explicit GL release,
 *     CPU vertex/index copies freed after GL
 *     upload, and a compiled outfit whose GL
 *     context died fails open to exact +
 *     recompile instead of drawing stale state.
 *
 * No new toggle: everything rides Grouped rigged
 * draw (Settings -> Graphics and performance ->
 * Performance optimisations -> Fast draw,
 * default ON, live; OFF is exact 9.190).
 * Alpha exact staging autoMask=false (9.192,
 * device-confirmed), blended pass 2 + LEQUAL,
 * HUD pass 3 / 9.29 mipmap fence, pure 9.144
 * impostors and GL20/basic are untouched.
 * Counters are plain longs; the summary is read
 * only by the dev tool. */
public final class Perf9195 {
    private Perf9195() {
    }

    public static volatile boolean dumpEnabled9195;

    /* Hard bounds. */
    public static final long BUDGET_BYTES_9195 =
            64L * 1024 * 1024;
    public static final long MAX_OUTFIT_BYTES_9195 =
            16L * 1024 * 1024;
    public static final int MAX_IN_FLIGHT_9195 = 2;
    public static final long COMPILE_THROTTLE_MS_9195 =
            2500L;
    public static final long EVICT_IDLE_MS_9195 =
            10000L;

    /* ---- counters ---- */
    public static long multiBlocked9195;
    public static long alphaJavaForced9195;
    public static long evictions9195;
    public static long evictedBytes9195;
    public static long releases9195;
    public static long releasedBytes9195;
    public static long compileThrottled9195;
    public static long compileQueueFull9195;
    public static long outfitTooBig9195;
    public static long cpuBytesFreed9195;
    public static long contextDead9195;
    public static long budgetBytesNow9195;
    public static long budgetStates9195;

    /* Pure seam: multi-draw only when the
     * extension is ADVERTISED in GL_EXTENSIONS
     * and the entry point resolved. A resolved
     * pointer alone is the 9.193/9.194 stub trap. */
    public static boolean multiDrawAllowed9195(
            boolean extAdvertised,
            boolean procResolved) {
        return extAdvertised && procResolved;
    }

    /* Pure seam: alpha packets never take the
     * native executor in 9.195; exact Java loop
     * only, until a device verdict proves a
     * native alpha path. */
    public static boolean alphaNativeAllowed9195() {
        return false;
    }

    /* Pure seam: retained-byte accounting for one
     * compiled outfit: vertex bytes + index bytes
     * + per-palette-entry state (palette floats,
     * previous palette, inverse-bind, joints and
     * the GL uniform buffer, rounded up). */
    public static long retainedBytes9195(
            long vertexBytes, long indexCount,
            long paletteEntries) {
        if (vertexBytes < 0 || indexCount < 0
                || paletteEntries < 0) {
            return Long.MAX_VALUE;
        }
        return vertexBytes + indexCount * 4L
                + paletteEntries * 512L + 65536L;
    }

    /* Pure seam: one outfit may install only
     * inside the per-outfit cap. */
    public static boolean outfitFits9195(long bytes) {
        return bytes > 0
                && bytes <= MAX_OUTFIT_BYTES_9195;
    }

    /* Pure seam: scheduling a compile requires
     * budget headroom (other avatars' retained
     * bytes below the total budget), a free
     * in-flight slot, and the per-avatar throttle
     * since the last scheduled compile. */
    public static boolean canSchedule9195(
            long othersBytes, int inFlight,
            long nowMs, long lastScheduleMs) {
        return othersBytes < BUDGET_BYTES_9195
                && inFlight < MAX_IN_FLIGHT_9195
                && (lastScheduleMs <= 0
                        || nowMs - lastScheduleMs
                                >= COMPILE_THROTTLE_MS_9195);
    }

    /* Pure seam: an idle compiled outfit may be
     * evicted to make budget room only when it
     * has not drawn compiled for the idle window
     * (departed avatar or stale key). Actively
     * drawing outfits are never evicted. */
    public static boolean evictable9195(
            long nowMs, long lastUsedMs) {
        return lastUsedMs > 0
                && nowMs - lastUsedMs
                        >= EVICT_IDLE_MS_9195;
    }

    public static String summary9195() {
        return "multiBlocked=" + multiBlocked9195
                + " alphaJavaForced="
                + alphaJavaForced9195
                + " evictions=" + evictions9195
                + " evictedBytes=" + evictedBytes9195
                + " releases=" + releases9195
                + " releasedBytes="
                + releasedBytes9195
                + " compileThrottled="
                + compileThrottled9195
                + " compileQueueFull="
                + compileQueueFull9195
                + " outfitTooBig=" + outfitTooBig9195
                + " cpuBytesFreed=" + cpuBytesFreed9195
                + " contextDead=" + contextDead9195
                + " budgetBytesNow="
                + budgetBytesNow9195
                + " budgetStates=" + budgetStates9195
                + " budgetCap=" + BUDGET_BYTES_9195
                + " outfitCap=" + MAX_OUTFIT_BYTES_9195;
    }
}
