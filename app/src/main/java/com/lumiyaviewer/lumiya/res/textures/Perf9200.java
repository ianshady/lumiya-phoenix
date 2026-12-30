package com.lumiyaviewer.lumiya.res.textures;

/* BUILD 9.200: crowd-memory emergency floor.
 *
 * Scans 67/68 (ElvenMyst crowd): the texture cache sat
 * over its cap with the emergency latch on, while the
 * churn/refetch guards read OFF in the stored set
 * (recentSeen=0, pendingProtected=0). Eviction then
 * deleted working-set only-copies (760 in one pass,
 * scan 68), each deletion forcing a refetch + decode
 * -- refetchAfterEvict 195 -> 866+, ~100 MB/s
 * allocation, GC tens of seconds, native/PSS in GB.
 *
 * The floor is automatic safety only, like the 9.196
 * governor: while the emergency latch is on (cache
 * materially over cap), the eviction pass uses the
 * existing guard protections even if the guard
 * toggles are off -- pending-work exemption, the
 * cap+256 MiB protected ceiling, and the
 * recently-seen registry (stamped always, honoured
 * while latched). The blunt 15 min only-copy age
 * hold stays refetch-toggle-owned: flooring it
 * could stop the latched purge reaching its clear
 * threshold (9112/9113 rig pins). Protection here
 * is working-set-shaped, not age-shaped. Not
 * latched, or guards already on, is exact prior
 * behaviour. The disk cap itself is NOT raised
 * and admission brakes are untouched, so the
 * volume stays protected; unprotected only-copies
 * still delete and protected stems still delete
 * above cap+256 MiB.
 * No new toggle. Counters only here; summary is
 * read by the dev tool. */
public final class Perf9200 {
    private Perf9200() {
    }

    public static volatile boolean dumpEnabled9200;
    public static volatile long floorPasses9200;
    public static volatile long floorOnlyCopyHeld9200;
    public static volatile long floorPendingProtected9200;
    public static volatile long recentSeenStamped9200;
    public static volatile long registryPruned9200;
    public static volatile int lastLatched9200 = -1;
    public static volatile int lastChurnGuard9200 = -1;
    public static volatile int lastRefetchGuard9200 = -1;

    /* Pure seam: the floor engages only in the
     * emergency state and only where a guard is off.
     * Both guards on = nothing to floor. */
    public static boolean floorActive9200(
            boolean latched, boolean churnGuard,
            boolean refetchGuard) {
        return latched && (!churnGuard || !refetchGuard);
    }

    /* Effective eviction inputs under the floor:
     * latched raises each guard input to its guard
     * value; unlatched returns the toggle value
     * unchanged (exact prior). */
    public static boolean effectiveGuard9200(
            boolean latched, boolean guard) {
        return guard || latched;
    }

    public static String summary9200() {
        return "floorPasses=" + floorPasses9200
                + " floorOnlyCopyHeld="
                + floorOnlyCopyHeld9200
                + " floorPendingProtected="
                + floorPendingProtected9200
                + " recentSeenStamped="
                + recentSeenStamped9200
                + " registryPruned=" + registryPruned9200
                + " lastLatched=" + lastLatched9200
                + " lastChurnGuard=" + lastChurnGuard9200
                + " lastRefetchGuard="
                + lastRefetchGuard9200
                + " recentSeenNow="
                + TexturePriorityHints.recentSeenCount()
                + " emergencyLatched="
                + TextureCache.emergencyLatched
                + " refetchAfterEvictTotal="
                + TextureCache.refetchAfterEvictTotal();
    }
}
