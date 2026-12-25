package com.lumiyaviewer.lumiya.render;

import com.lumiyaviewer.lumiya.GlobalOptions;

/* BUILD 9.131: counters + toggles for the GC /
 * shader-cost round, shared by clean code and the
 * dev scan's feature-checks section. Counters count
 * real events only (a saved bind is a glUseProgram
 * that was actually skipped, a scratch reuse is an
 * allocation that was actually avoided) -- never
 * evaluations (9.127 scanner-label lesson).
 * Session totals; render-thread writes, scan reads. */
public final class Perf9131 {
    private Perf9131() {
    }

    /* GC reduction kill switch (gl_gc_reduction,
     * default ON, live). OFF restores the exact
     * 9.130 allocation paths at the gated sites
     * (opaque-order keys, face UV matrix, voice
     * anchor). The renderer iterator-to-indexed
     * loop conversion is order-identical and stays
     * either way; it is counted separately. */
    public static boolean gcEnabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .gcReductionEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Shader state-cache kill switch
     * (gl_shader_state_cache, default ON, live).
     * OFF is the exact 9.130 bind/uniform path. */
    public static boolean shaderCacheEnabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance()
                    .shaderStateCacheEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* GC counters. */
    public static volatile long gcScratchReuse;
    public static volatile long gcScratchAlloc;
    public static volatile long gcIteratorLoops;

    /* Shader counters. */
    public static volatile long shaderBindRequests;
    public static volatile long shaderBindsIssued;
    public static volatile long shaderBindsSaved;
    public static volatile long shaderMvpRequests;
    public static volatile long shaderMvpIssued;
    public static volatile long shaderMvpSaved;
    public static volatile long shaderScaleRequests;
    public static volatile long shaderScaleIssued;
    public static volatile long shaderScaleSaved;
    public static volatile long shaderInvalidations;

    public static void resetForTest() {
        gcScratchReuse = 0L;
        gcScratchAlloc = 0L;
        gcIteratorLoops = 0L;
        shaderBindRequests = 0L;
        shaderBindsIssued = 0L;
        shaderBindsSaved = 0L;
        shaderMvpRequests = 0L;
        shaderMvpIssued = 0L;
        shaderMvpSaved = 0L;
        shaderScaleRequests = 0L;
        shaderScaleIssued = 0L;
        shaderScaleSaved = 0L;
        shaderInvalidations = 0L;
    }

    /* Feature-check verdict. Toggle state is always
     * printed beside the verdict by the caller, so
     * zero counters can no longer be mistaken for
     * toggle-off (the 9.125-9.130 ambiguity):
     * OFF = toggle off; WORKING = engaged counter
     * moved; NOT-ENGAGED = toggle on, counter still
     * zero (nothing qualified yet, or the feature
     * never fired -- the counters beside it say
     * which inputs it saw). */
    public static String verdict(boolean enabled,
            long engaged) {
        if (!enabled) return "OFF";
        return engaged > 0L ? "WORKING" : "NOT-ENGAGED";
    }

    public static String gcSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("gc9131 enabled=").append(gcEnabled())
          .append(" scratchReuse=").append(gcScratchReuse)
          .append(" scratchAlloc=").append(gcScratchAlloc)
          .append(" iteratorLoopsAvoided=")
          .append(gcIteratorLoops);
        try {
            Runtime rt = Runtime.getRuntime();
            sb.append(" heapUsedMB=")
              .append((rt.totalMemory() - rt.freeMemory())
                      / 1048576L)
              .append(" heapTotalMB=")
              .append(rt.totalMemory() / 1048576L)
              .append(" heapMaxMB=")
              .append(rt.maxMemory() / 1048576L)
              .append(" gcCount=")
              .append(android.os.Debug
                      .getRuntimeStat("art.gc.gc-count"))
              .append(" gcTimeMs=")
              .append(android.os.Debug
                      .getRuntimeStat("art.gc.gc-time"))
              .append(" blockingGcCount=")
              .append(android.os.Debug.getRuntimeStat(
                      "art.gc.blocking-gc-count"))
              .append(" blockingGcTimeMs=")
              .append(android.os.Debug.getRuntimeStat(
                      "art.gc.blocking-gc-time"))
              .append(" bytesAllocated=")
              .append(android.os.Debug.getRuntimeStat(
                      "art.gc.bytes-allocated"))
              .append(" bytesFreed=")
              .append(android.os.Debug.getRuntimeStat(
                      "art.gc.bytes-freed"));
        } catch (Throwable t) {
            sb.append(" gcStats=<unavailable>");
        }
        return sb.toString();
    }

    public static String shaderSummary() {
        return "shader9131 enabled=" + shaderCacheEnabled()
                + " programBindRequests="
                + shaderBindRequests
                + " programBindsIssued="
                + shaderBindsIssued
                + " programBindsSaved="
                + shaderBindsSaved
                + " mvpUploadRequests=" + shaderMvpRequests
                + " mvpUploadsIssued=" + shaderMvpIssued
                + " mvpUploadsSaved=" + shaderMvpSaved
                + " scaleUploadRequests="
                + shaderScaleRequests
                + " scaleUploadsIssued="
                + shaderScaleIssued
                + " scaleUploadsSaved=" + shaderScaleSaved
                + " invalidations=" + shaderInvalidations;
    }
}
