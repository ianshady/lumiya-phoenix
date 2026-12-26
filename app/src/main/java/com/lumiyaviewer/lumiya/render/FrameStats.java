package com.lumiyaviewer.lumiya.render;

import java.util.Arrays;
import java.util.Locale;

/* BUILD 9.114: always-on, bounded frame timing for the
 * slow-degradation hunt (Adaptive floored yet FPS fell
 * over a session with heap stable and queues drained;
 * suspects thermals vs accumulated session state vs
 * alpha draw). The dev scan alone cannot show a
 * degradation curve -- history must be recorded while
 * it happens -- so the renderer stamps three points
 * per frame here: pace start (before the frame-cap
 * sleep), render start (after it) and frame end
 * (onFinishFrame). Everything is preallocated: a
 * 600-frame ring (~20 s at 30 FPS) for avg/p95 and
 * 5-minute session buckets (48 = 4 h, then one
 * overflow bucket) for the FPS-over-session curve.
 * No per-frame allocation, no locking on the stamp
 * path beyond one uncontended monitor in frameEnd
 * (the scan snapshot takes the same monitor).
 *
 * Definitions printed by the scan:
 *  interval = renderStart to next renderStart
 *             (presented cadence; FPS = 1/interval)
 *  render   = renderStart to frameEnd (prepare tail
 *             + draw + presenter sink + finish work)
 *  paceWait = frame-cap sleep inside onPrepareFrame
 *  waitOutside = interval - render - paceWait
 *             (vsync/present/idle outside our code;
 *             large waitOutside with small render at
 *             floored Adaptive points at display/
 *             thermal throttling, not scene cost)
 * Draw counts are last-frame draw-list sizes (objects/
 * avatars/stubs/terrain); there is no per-face or
 * per-draw-call counter in the renderer, so none is
 * invented here. */
public final class FrameStats {
    public static final FrameStats INSTANCE = new FrameStats();

    static final int RING = 600;
    static final int BUCKETS = 49; /* 48 x 5min + overflow */
    static final long BUCKET_MS = 5L * 60L * 1000L;

    private final int[] ringIntervalUs = new int[RING];
    private final int[] ringRenderUs = new int[RING];
    private final int[] ringPaceUs = new int[RING];
    private int ringHead;
    private int ringCount;

    private final long[] bucketFrames = new long[BUCKETS];
    private final long[] bucketIntervalUs = new long[BUCKETS];
    private final long[] bucketRenderUs = new long[BUCKETS];
    private final long[] bucketPaceUs = new long[BUCKETS];
    private final int[] bucketMaxRenderUs = new int[BUCKETS];

    private volatile long sessionStartMs;
    private volatile long totalFrames;
    private volatile long lastFrameEndMs;
    private volatile int lastObjects = -1;
    private volatile int lastAvatars = -1;
    private volatile int lastStubs = -1;
    private volatile int lastTerrain = -1;
    private volatile int lastRenderUs;
    private volatile int lastIntervalUs;

    private long paceStartNs;
    private long renderStartNs;
    private long prevRenderStartNs;

    private FrameStats() {}

    /* Pure seams (rig-tested). */
    public static int bucketIndex(long elapsedMs) {
        if (elapsedMs < 0L) return 0;
        long idx = elapsedMs / BUCKET_MS;
        return idx >= BUCKETS - 1 ? BUCKETS - 1 : (int) idx;
    }

    public static int percentileUs(int[] sorted, int count,
                                   int pct) {
        if (count <= 0) return 0;
        int rank = (int) Math.ceil(pct / 100.0 * count);
        if (rank < 1) rank = 1;
        if (rank > count) rank = count;
        return sorted[rank - 1];
    }

    public static float fpsFromAvgIntervalUs(double avgUs) {
        return avgUs <= 0.0 ? 0.0f
                : (float) (1000000.0 / avgUs);
    }

    /* Render thread: just before the frame-cap sleep. */
    public void paceStart(long nowNs) {
        this.paceStartNs = nowNs;
    }

    /* Render thread: after the sleep, frame work begins. */
    public void renderStart(long nowNs) {
        this.renderStartNs = nowNs;
        if (this.sessionStartMs == 0L) {
            this.sessionStartMs = System.currentTimeMillis();
        }
    }

    /* Render thread: onFinishFrame. objects/avatars/
     * stubs/terrain are draw-list sizes, -1 if unknown. */
    public synchronized void frameEnd(long nowNs, int objects,
            int avatars, int stubs, int terrain) {
        long renderNs = this.renderStartNs;
        if (renderNs == 0L) return;
        int renderUs = clampUs(nowNs - renderNs);
        int paceUs = this.paceStartNs == 0L ? 0
                : clampUs(renderNs - this.paceStartNs);
        int intervalUs = this.prevRenderStartNs == 0L ? 0
                : clampUs(renderNs - this.prevRenderStartNs);
        this.prevRenderStartNs = renderNs;
        this.paceStartNs = 0L;
        this.renderStartNs = 0L;

        this.ringIntervalUs[this.ringHead] = intervalUs;
        this.ringRenderUs[this.ringHead] = renderUs;
        this.ringPaceUs[this.ringHead] = paceUs;
        this.ringHead = (this.ringHead + 1) % RING;
        if (this.ringCount < RING) this.ringCount++;

        long nowMs = System.currentTimeMillis();
        this.lastFrameEndMs = nowMs;
        int b = bucketIndex(nowMs - this.sessionStartMs);
        this.bucketFrames[b]++;
        this.bucketIntervalUs[b] += intervalUs;
        this.bucketRenderUs[b] += renderUs;
        this.bucketPaceUs[b] += paceUs;
        if (renderUs > this.bucketMaxRenderUs[b]) {
            this.bucketMaxRenderUs[b] = renderUs;
        }
        this.totalFrames++;
        this.lastObjects = objects;
        this.lastAvatars = avatars;
        this.lastStubs = stubs;
        this.lastTerrain = terrain;
        this.lastRenderUs = renderUs;
        this.lastIntervalUs = intervalUs;
        /* BUILD 9.150: frame stall counters +
         * impostor capture period floor input. */
        Perf9150.noteFrame9150(intervalUs, renderUs);
        /* BUILD 9.151: smoothed interval grading
         * capture/upload aggregate rates. */
        Perf9151.noteFrame9151(intervalUs);
    }

    private static int clampUs(long ns) {
        if (ns <= 0L) return 0;
        long us = ns / 1000L;
        return us > Integer.MAX_VALUE
                ? Integer.MAX_VALUE : (int) us;
    }

    public long sessionUptimeMs(long nowMs) {
        long start = this.sessionStartMs;
        return start == 0L ? 0L : Math.max(0L, nowMs - start);
    }

    /* Scan-time summary (bounded: header + recent ring
     * stats + one line per non-empty bucket). */
    public synchronized void appendSummary(StringBuilder sb) {
        long nowMs = System.currentTimeMillis();
        sb.append("frameStats sessionUptimeMs=")
          .append(sessionUptimeMs(nowMs))
          .append(" totalFrames=").append(this.totalFrames)
          .append(" lastFrameAgeMs=")
          .append(this.lastFrameEndMs == 0L ? -1L
                  : nowMs - this.lastFrameEndMs)
          .append(" lastIntervalMs=")
          .append(fmtMs(this.lastIntervalUs))
          .append(" lastRenderMs=")
          .append(fmtMs(this.lastRenderUs))
          .append("\n");
        sb.append("frameStats lastDrawList objects=")
          .append(this.lastObjects)
          .append(" avatars=").append(this.lastAvatars)
          .append(" stubs=").append(this.lastStubs)
          .append(" terrain=").append(this.lastTerrain)
          .append(" (draw-list sizes; no per-face/draw-call"
                  + " counter exists)\n");
        int n = this.ringCount;
        if (n > 0) {
            int[] interval = new int[n];
            int[] render = new int[n];
            long sumI = 0L, sumR = 0L, sumP = 0L;
            int validI = 0;
            for (int i = 0; i < n; i++) {
                interval[i] = this.ringIntervalUs[i];
                render[i] = this.ringRenderUs[i];
                sumR += render[i];
                sumP += this.ringPaceUs[i];
                if (interval[i] > 0) {
                    sumI += interval[i];
                    validI++;
                }
            }
            Arrays.sort(interval);
            Arrays.sort(render);
            double avgI = validI == 0 ? 0.0
                    : (double) sumI / validI;
            double avgR = (double) sumR / n;
            double avgP = (double) sumP / n;
            sb.append("frameStats recent frames=").append(n)
              .append(" fpsAvg=")
              .append(String.format(Locale.US, "%.1f",
                      fpsFromAvgIntervalUs(avgI)))
              .append(" intervalMs avg=").append(fmtMs(avgI))
              .append(" p50=")
              .append(fmtMs(percentileUs(interval, n, 50)))
              .append(" p95=")
              .append(fmtMs(percentileUs(interval, n, 95)))
              .append(" renderMs avg=").append(fmtMs(avgR))
              .append(" p50=")
              .append(fmtMs(percentileUs(render, n, 50)))
              .append(" p95=")
              .append(fmtMs(percentileUs(render, n, 95)))
              .append(" max=").append(fmtMs(render[n - 1]))
              .append(" paceWaitMs avg=").append(fmtMs(avgP))
              .append(" waitOutsideMs avg=")
              .append(fmtMs(Math.max(0.0,
                      avgI - avgR - avgP)))
              .append("\n");
        } else {
            sb.append("frameStats recent frames=0"
                    + " (no frame finished yet)\n");
        }
        for (int b = 0; b < BUCKETS; b++) {
            long frames = this.bucketFrames[b];
            if (frames == 0L) continue;
            double avgI = (double) this.bucketIntervalUs[b]
                    / frames;
            sb.append("frameBucket ");
            if (b == BUCKETS - 1) {
                sb.append("240m+");
            } else {
                sb.append(b * 5).append("-")
                  .append(b * 5 + 5).append("m");
            }
            sb.append(" frames=").append(frames)
              .append(" fpsAvg=")
              .append(String.format(Locale.US, "%.1f",
                      fpsFromAvgIntervalUs(avgI)))
              .append(" intervalMs avg=").append(fmtMs(avgI))
              .append(" renderMs avg=")
              .append(fmtMs((double) this.bucketRenderUs[b]
                      / frames))
              .append(" renderMs max=")
              .append(fmtMs(this.bucketMaxRenderUs[b]))
              .append(" paceWaitMs avg=")
              .append(fmtMs((double) this.bucketPaceUs[b]
                      / frames))
              .append("\n");
        }
    }

    private static String fmtMs(double us) {
        return String.format(Locale.US, "%.2f", us / 1000.0);
    }
}
