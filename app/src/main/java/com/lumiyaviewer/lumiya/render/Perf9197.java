package com.lumiyaviewer.lumiya.render;

/* BUILD 9.197: frozen draw-list recovery (scan 66,
 * 9.196-dev vc467 ElvenMyst). Governor engaged and
 * released correctly, but draw-list rebuilds froze
 * at 112: lastDrawListRebuildAgeMs 5.2 s -> 18.6 s
 * -> 65.6 s, heartbeat requests 21 -> 52 -> 85 with
 * no rebuild, watchdog capped yet staleness grew,
 * spatial executor pool=1 active=1 queue=2
 * completed frozen at 1314, object updates kept
 * arriving (~33k coalesced), walkThrow=2.
 *
 * Root cause, in code: every spatial task (object
 * updates, terrain, draw-list rebuild) is
 * serialised on ONE spatial thread. The objects
 * drain loop (9.129) repeats while producers keep
 * adding, with no time bound, and one snapshot
 * batch can itself take seconds under an update
 * storm + GC pressure. While that one task runs,
 * the high-priority draw-list task cannot preempt
 * it: heartbeat/watchdog dispatches consume the
 * request flag and execute() the same task
 * instance into the WeakQueue set, where repeat
 * dispatches dedupe to the single queued entry
 * (queue stays 2). The requests were firing; the
 * rebuild simply never got the thread. The
 * watchdog interval cap could not help because
 * dispatch was never the blocked step.
 *
 * ONE bounded change: the objects and terrain
 * drain loops yield the spatial thread after
 * DRAIN_YIELD_MS_9197 of continuous draining IF a
 * draw-list rebuild is waiting (requested or
 * already dispatched/queued). Unprocessed entries
 * are re-queued, never dropped (vanishing fence),
 * and the drain task re-schedules itself, so the
 * queued high-priority rebuild runs next and the
 * drain resumes after it. With no rebuild waiting
 * the drain runs exactly as before. No new
 * toggle; governor thresholds, compile/capture
 * budgets, queues, palette, alpha, native helper,
 * impostors and all fences untouched.
 *
 * Counters are plain longs; the summary is read
 * only by the dev tool. */
public final class Perf9197 {
    private Perf9197() {
    }

    public static volatile boolean dumpEnabled9197;

    /* Max continuous drain time before yielding to
     * a waiting draw-list rebuild. */
    public static final long DRAIN_YIELD_MS_9197 = 50L;
    /* A completed rebuild after at least this much
     * staleness counts as a stale recovery. */
    public static final long STALE_RECOVERY_MS_9197
            = 3_000L;

    public static volatile long objectsYields9197;
    public static volatile long terrainYields9197;
    public static volatile long entriesRequeued9197;
    public static volatile long staleRecoveries9197;
    public static volatile long dispatchWhileQueued9197;
    public static volatile long rebuildsAfterYield9197;

    /* Pure yield seam (rig-tested): yield only when
     * a rebuild is actually waiting and this drain
     * has already held the thread for the full
     * budget. Unknown/zero start fails open to the
     * prior unbounded drain. */
    public static boolean drainYieldDue9197(
            long drainStartMs, long nowMs,
            boolean rebuildWaiting) {
        return rebuildWaiting
                && drainStartMs > 0L
                && nowMs - drainStartMs
                        >= DRAIN_YIELD_MS_9197;
    }

    /* Pure stale-recovery seam (rig-tested). */
    public static boolean staleRecovery9197(
            long previousRebuildMs, long nowMs) {
        return previousRebuildMs > 0L
                && nowMs - previousRebuildMs
                        >= STALE_RECOVERY_MS_9197;
    }

    public static String summary9197() {
        return "objectsYields=" + objectsYields9197
                + " terrainYields=" + terrainYields9197
                + " entriesRequeued="
                + entriesRequeued9197
                + " staleRecoveries="
                + staleRecoveries9197
                + " dispatchWhileQueued="
                + dispatchWhileQueued9197
                + " rebuildsAfterYield="
                + rebuildsAfterYield9197;
    }
}
