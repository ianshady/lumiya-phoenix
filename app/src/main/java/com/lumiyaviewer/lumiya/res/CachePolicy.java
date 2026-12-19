package com.lumiyaviewer.lumiya.res;

import com.google.common.cache.Weigher;

/**
 * BUILD 9.73: bounded strong-cache policy (cache-fix-spec).
 * One explicit policy per ResourceMemoryCache subclass:
 * byte budget + entry cap for final results, a smaller
 * expiring budget for intermediate results, and a pure
 * weigher. Guava forbids maximumSize + maximumWeight
 * together, so ResourceMemoryCache folds the entry cap
 * into the weigher as a per-entry floor
 * (budget / maxEntries): count is bounded arithmetically
 * and byte-heavy entries charge their real weight.
 */
public final class CachePolicy<ResourceParams, ResourceType> {

    public final String name;
    public final long finalMaxWeightBytes;
    public final int finalMaxEntries;
    public final long intermediateMaxWeightBytes;
    public final int intermediateMaxEntries;
    public final long intermediateExpireAfterAccessSeconds;
    public final Weigher<ResourceParams, ResourceType> weigher;
    /** Cheap-to-rebuild finals (text/userpic/terrain
     * texture) also clear on TRIM_MEMORY_UI_HIDDEN. */
    public final boolean clearFinalOnUiHidden;

    private CachePolicy(String name, long finalBytes, int finalEntries,
            long intermediateBytes, int intermediateEntries,
            long intermediateExpireSeconds,
            Weigher<ResourceParams, ResourceType> weigher,
            boolean clearFinalOnUiHidden) {
        this.name = name;
        this.finalMaxWeightBytes = Math.max(1L, finalBytes);
        this.finalMaxEntries = Math.max(1, finalEntries);
        this.intermediateMaxWeightBytes = Math.max(1L, intermediateBytes);
        this.intermediateMaxEntries = Math.max(1, intermediateEntries);
        this.intermediateExpireAfterAccessSeconds = intermediateExpireSeconds;
        this.weigher = weigher;
        this.clearFinalOnUiHidden = clearFinalOnUiHidden;
    }

    /** Heap-class scale S (spec section 3). */
    public static double heapScale(long maxMemory) {
        if (maxMemory < 512L * 1024 * 1024) {
            return 0.5;
        }
        if (maxMemory < 1536L * 1024 * 1024) {
            return 1.0;
        }
        return 1.5;
    }

    /** Texture-tier factor for GL + decoded budgets. */
    public static double tierScale(int textureSizeCap) {
        if (textureSizeCap <= 256) {
            return 0.5;
        }
        if (textureSizeCap >= 1024) {
            return 1.5;
        }
        return 1.0;
    }

    private static double heapScaleNow() {
        return heapScale(Runtime.getRuntime().maxMemory());
    }

    private static double tierScaleNow() {
        try {
            return tierScale(com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance().textureSizeCap);
        } catch (Throwable t) {
            return 1.0;
        }
    }

    /** Byte-budget policy, unscaled (tests, small caches). */
    public static <P, T> CachePolicy<P, T> bytes(String name,
            long finalBytes, int finalEntries, Weigher<P, T> weigher) {
        return new CachePolicy<P, T>(name, finalBytes, finalEntries,
                Math.max(1L, finalBytes / 8), 128, 60L, weigher, false);
    }

    /** Byte budget scaled by heap class S only. */
    public static <P, T> CachePolicy<P, T> scaledBytes(String name,
            long baseMiB, int finalEntries, Weigher<P, T> weigher) {
        long bytes = (long) (baseMiB * 1024L * 1024L * heapScaleNow());
        return new CachePolicy<P, T>(name, bytes, finalEntries,
                Math.max(1L, bytes / 8), 128, 60L, weigher, false);
    }

    /** Byte budget scaled by heap class S and texture tier
     * (GL + decoded texture caches), with explicit
     * intermediate budget in MiB (0 = default eighth). */
    public static <P, T> CachePolicy<P, T> scaledTierBytes(String name,
            long baseMiB, int finalEntries, long intermediateMiB,
            Weigher<P, T> weigher) {
        double scale = heapScaleNow() * tierScaleNow();
        long bytes = (long) (baseMiB * 1024L * 1024L * scale);
        long intermediate = intermediateMiB > 0
                ? (long) (intermediateMiB * 1024L * 1024L * scale)
                : Math.max(1L, bytes / 8);
        return new CachePolicy<P, T>(name, bytes, finalEntries,
                intermediate, 128, 60L, weigher, false);
    }

    /** Unscaled byte budget with explicit intermediate. */
    public static <P, T> CachePolicy<P, T> fixedBytes(String name,
            long baseMiB, int finalEntries, Weigher<P, T> weigher,
            boolean clearFinalOnUiHidden) {
        long bytes = baseMiB * 1024L * 1024L;
        return new CachePolicy<P, T>(name, bytes, finalEntries,
                Math.max(1L, bytes / 8), 128, 60L, weigher,
                clearFinalOnUiHidden);
    }

    /** BUILD 9.74: entry cap scaled by heap class S.
     * Entry-bounded caches pin byte-budgeted resources
     * transitively (a retained prim pins its geometry +
     * face textures), so an unscaled cap defeats the leaf
     * budgets on low-heap devices. */
    public static int scaledEntryCount(int baseEntries,
            long maxMemory) {
        return Math.max(1,
                (int) Math.round(baseEntries * heapScale(maxMemory)));
    }

    public static <P, T> CachePolicy<P, T> scaledEntries(
            String name, int baseEntries) {
        return entries(name, scaledEntryCount(baseEntries,
                Runtime.getRuntime().maxMemory()));
    }

    /** Entry-bound-only policy: budget = entries, weight 1. */
    public static <P, T> CachePolicy<P, T> entries(String name,
            int finalEntries) {
        return new CachePolicy<P, T>(name, finalEntries, finalEntries,
                128L, 128, 60L, new Weigher<P, T>() {
                    @Override
                    public int weigh(P key, T value) {
                        return 1;
                    }
                }, false);
    }

    /** Per-entry weight floor folding the entry cap in. */
    public long finalWeightFloor() {
        return Math.max(1L,
                (finalMaxWeightBytes + finalMaxEntries - 1)
                        / finalMaxEntries);
    }

    public long intermediateWeightFloor() {
        return Math.max(1L,
                (intermediateMaxWeightBytes + intermediateMaxEntries - 1)
                        / intermediateMaxEntries);
    }
}
