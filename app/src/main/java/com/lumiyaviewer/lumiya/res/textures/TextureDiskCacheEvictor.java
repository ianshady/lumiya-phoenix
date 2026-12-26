package com.lumiyaviewer.lumiya.res.textures;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * BUILD 9.99: bounded on-disk texture cache with
 * oldest-first recycling.
 *
 * Before this the disk cache (tex2 raw + ETC2/ASTC
 * sidecars, textures .jp2) had no bound at all: it grew
 * until the user cleared it manually or the OS purged the
 * app cache, and on a full disk new textures simply could
 * not be cached (partial writes, re-download every login).
 * The in-memory caches were already bounded LRU
 * (ResourceMemoryCache/CachePolicy, 9.73); this is the
 * disk counterpart, mirroring Firestorm's texture-cache
 * purge (over the limit, purge a fraction oldest-first;
 * TEXTURE_CACHE_PURGE_AMOUNT).
 *
 * Order is last-modified, and serve paths touch entries
 * (TextureCache.touchCacheFile, throttled) so mtime tracks
 * last use, not just creation. Deleting a disk entry can
 * never flicker a displayed texture: the GL texture and
 * decoded image live in memory, eviction there drops only
 * the cache reference (9.74 fence, no glDelete of in-use
 * handles), and a disk delete only means a later
 * re-decode/re-fetch if the memory entry is also evicted.
 * Files inside the grace window are still protected --
 * they may be mid-write (unique .part-/.tmpdec-/.tmp-
 * temps commit by rename) or just loaded -- unless the
 * cache is still over cap after every older file is gone,
 * in which case the oldest beyond a short hard floor go
 * too so the cap is actually enforced. Stale temp files
 * (orphaned by a process kill) are reaped on every pass.
 *
 * Pure java.io so the rig can prove order/cap directly.
 */
public final class TextureDiskCacheEvictor {

    /** Total tex2 + textures budget. Raw entries dominate
     * (~1 MiB per 512px texture at tier 512, plus .jp2 and
     * sidecar), so this holds on the order of several
     * hundred textures -- a working set, not an archive. */
    public static final long DEFAULT_CAP_BYTES =
            768L * 1024L * 1024L;
    /** Recycle down to this fraction of cap (hysteresis so
     * a pass frees room for a batch of new textures, the
     * Firestorm purge-amount shape). */
    public static final double TARGET_FRACTION = 0.85;
    /** Files younger than this are in-use/mid-write. */
    public static final long DEFAULT_GRACE_MS = 15L * 60L * 1000L;
    /** Hard floor: never delete anything this fresh, even
     * to enforce the cap (actively being written). */
    /* BUILD 9.109: hard floor 60 s -> 5 min (cache
     * desk C3: pass 2 was deleting files 61 s old,
     * gutting the fresh working set every pass). */
    public static final long HARD_FLOOR_MS = 5L * 60L * 1000L;
    /* BUILD 9.110 (cache desk E1/E3): emergency pass 3.
     * The touched working set cycles age 0-~2 min under
     * touchCacheFile, so it can never cross the 5 min
     * pass-2 floor: five zero-delete passes ran 197-236
     * MiB over cap. When a pass starts materially over
     * cap, pass 3 deletes oldest non-temp files past a
     * 60 s floor (the pre-9.109 value) down to 0.95xcap
     * (severe) or cap. Ordinary overages keep the C3
     * fresh-set protection untouched. */
    /* BUILD 9.117: 60 s -> 150 s. touchCacheFile's
     * age gate is 120 s, so an actively-used file's
     * mtime age cycles 0-120 s; a 60 s emergency
     * floor made the on-screen working set pass-3
     * eligible for half of every touch cycle --
     * refetch-after-evict by construction (scan _33:
     * refetch 117, 3630 files/856 MB churned in one
     * session). 150 s puts the floor past the touch
     * gate plus margin: a file must go genuinely
     * unused for 150 s before emergency deletion.
     * Cap stays enforceable -- eligibility is
     * delayed, not exempted, and nextEligible/retry
     * own convergence. */
    public static final long EMERGENCY_FLOOR_MS = 150_000L;
    /* BUILD 9.113 (cache desk A): emergency target
     * 0.95 -> 0.90xcap. The 9.112 scan settled at
     * 0.95xcap every pass (pass 1 starved, pass 3
     * stopped at its floor), so the real hysteresis
     * band was cap-0.95xcap = 40 MB, crossed in
     * 3-18 s of refill: a full walk every few
     * seconds. 0.90 doubles the band. Single
     * constant read by the evictor floors AND
     * TextureCache.nextEmergencyLatched's clear
     * threshold -- the two literals drifting apart
     * is how a latch sticks or flaps. Pass 1 target
     * stays TARGET_FRACTION (0.85). */
    public static final double EMERGENCY_TARGET_FRACTION = 0.90;
    /* BUILD 9.118 (Firestorm cache comparison):
     * protected/live stems are exempt in passes 1-2;
     * pass 3 may delete protected non-selected only
     * while the total is above this hard ceiling
     * (cap + 128 MiB), oldest/rank order. Selected
     * stems are exempt in every pass. Only-copy
     * deletions stop at cap in every pass (never
     * down to the 0.85 target): deleting the last
     * form to buy hysteresis is refetch churn. */
    public static final long PROTECTED_CEILING_EXTRA_BYTES =
            128L * 1024L * 1024L;
    /* BUILD 9.130 churn guard: protected pass-3
     * deletions need cap + 256 MiB. At +128 MiB the
     * ElvenMyst estimate (~1.79 GB vs 1.61 GB cap)
     * sat past the ceiling for whole sessions, so
     * every pass deleted oldest live/queued bundles
     * and inflow refetched them -- the ceiling was
     * the churn engine, not a safety valve. The
     * scaled cap already reserves free-2 GiB, so the
     * extra 128 MiB cannot fill the volume. */
    public static final long
            GUARD_PROTECTED_CEILING_EXTRA_BYTES =
            256L * 1024L * 1024L;
    /* BUILD 9.118 eviction rank, all passes (Firestorm
     * keeps one form per texture; Phoenix keeps up to
     * three, so redundant derived forms go first and
     * the canonical jp2 last): 0 redundant sidecar,
     * 1 redundant raw, 2 redundant jp2, 3 only-copy
     * derived (raw/sidecar), 4 only-copy jp2. Rank is
     * re-evaluated with the live form count as a pass
     * deletes, so a jp2 whose derived forms were just
     * deleted demotes to rank 4 in the same pass.
     * cls is evictionClass: 0 jp2, 1 raw, 2 sidecar. */
    public static int evictionRank(int cls, int formCount) {
        if (formCount >= 2) {
            if (cls == 2) return 0;
            if (cls == 1) return 1;
            return 2;
        }
        return cls == 0 ? 4 : 3;
    }
    /* BUILD 9.118 cap scaling (Firestorm 2048 MB cap,
     * purge to 0.80; Phoenix was a flat 768 MiB for
     * all forms): min(1536 MiB, max(768 MiB, free/8)),
     * reserving free-2 GiB. The reserve can pull the
     * cap below 768 MiB on a nearly-full volume
     * (floor 256 MiB) -- a full disk greys more than
     * a smaller cache. Unknown free (<=0) keeps the
     * 768 MiB base. Pure seam; TextureCache supplies
     * measured free space and logs it in the scan. */
    public static final long MAX_CAP_BYTES =
            1536L * 1024L * 1024L;
    /* BUILD 9.132 refetch guard: cap ceiling
     * 1536 -> 2048 MiB (Firestorm's texture-cache
     * size). Scaling is unchanged -- min(ceiling,
     * max(768 MiB, free/8)) reserving free-2 GiB --
     * so the larger cap only appears on devices
     * with >12 GiB free and can never fill the
     * volume. Dacham 9.131-dev had 170 GB free and
     * a 1.875 GB working set thrashing against the
     * 1.611 GB ceiling (refetch-after-evict 1813);
     * at 2048 MiB that working set fits under cap.
     * Tradeoff: up to +512 MiB of disk cache on
     * roomy devices. */
    public static final long GUARD_MAX_CAP_BYTES =
            2048L * 1024L * 1024L;
    /* BUILD 9.132 refetch guard: a bundle's only
     * cached form is never deleted while younger
     * than this (mtime = last commit/draw touch).
     * Passes 2/3 deleted fresh only-copy jp2s
     * (150 s / 5 min floors) down to 0.90xcap;
     * with derived writes gated off over cap most
     * bundles ARE only-copy, so each deletion was
     * a guaranteed refetch on re-request. 15 min
     * aligns with the pass-1 grace: truly stale
     * only-copy entries still delete and the cap
     * is eventually enforced (nextEligible wakes
     * the retry); redundant forms are unaffected. */
    public static final long ONLY_COPY_MIN_AGE_MS =
            15L * 60L * 1000L;
    public static final long MIN_CAP_BYTES =
            256L * 1024L * 1024L;
    public static long scaledCapBytes(long freeBytes) {
        return scaledCapBytes(freeBytes, false);
    }
    /* BUILD 9.132: guard form raises only the
     * ceiling (see GUARD_MAX_CAP_BYTES); OFF is
     * the exact 9.131 scaling. */
    public static long scaledCapBytes(long freeBytes,
            boolean refetchGuard) {
        if (freeBytes <= 0L) return DEFAULT_CAP_BYTES;
        long maxCap = refetchGuard
                ? GUARD_MAX_CAP_BYTES : MAX_CAP_BYTES;
        long cap = Math.min(maxCap,
                Math.max(DEFAULT_CAP_BYTES, freeBytes / 8L));
        cap = Math.min(cap,
                freeBytes - 2L * 1024L * 1024L * 1024L);
        return Math.max(MIN_CAP_BYTES,
                Math.min(maxCap, cap));
    }

    /* Severity gate: materially over cap, not 1 byte. */
    public static boolean emergencyPass3Applies(
            long bytesBefore, long capBytes) {
        return emergencyPass3Applies(bytesBefore, capBytes, false);
    }
    /* BUILD 9.111: latch. Pass 4 emergency ended 1.5MiB
     * over cap, gate disarmed, passes 5-6 zero-delete. */
    public static boolean emergencyPass3Applies(
            long bytesBefore, long capBytes, boolean latched) {
        if (capBytes <= 0L) return false;
        if (latched) return bytesBefore > capBytes;
        return bytesBefore - capBytes
                > Math.max(32L * 1024L * 1024L,
                        capBytes / 20L);
    }
    public static int classifyDeleteResult(boolean deleted, boolean existsAfter) {
        return deleted ? 0 : (existsAfter ? 2 : 1); //0 deleted 1 gone 2 failed
    }

    /* BUILD 9.112: cumulative eligibility. nextEligible
     * was the earliest single blocked file crossing its
     * floor, so the retry woke when a sliver was
     * deletable and re-walked into another zero/near-zero
     * pass. Accumulate (eligibleAt, length) in time
     * order until the blocked overage is covered; that
     * eligibleAt is when a pass can actually converge.
     * Unreachable need falls back to the last eligibleAt
     * (0 for an empty list). */
    public static long cumulativeEligibleMs(
            List<long[]> eligibleAtAndLength, long needBytes) {
        if (eligibleAtAndLength == null
                || eligibleAtAndLength.isEmpty()) {
            return 0L;
        }
        List<long[]> sorted = new ArrayList<>(
                eligibleAtAndLength);
        Collections.sort(sorted, new Comparator<long[]>() {
            @Override
            public int compare(long[] a, long[] b) {
                return a[0] < b[0] ? -1 : (a[0] == b[0] ? 0 : 1);
            }
        });
        long acc = 0L;
        for (long[] e : sorted) {
            acc += Math.max(0L, e[1]);
            if (acc >= needBytes) {
                return e[0];
            }
        }
        return sorted.get(sorted.size() - 1)[0];
    }

    /* BUILD 9.113: always headroom to
     * EMERGENCY_TARGET_FRACTION x cap (0.90). */
    public static long emergencyTargetBytes(
            long bytesBefore, long capBytes) {
        return (long) (capBytes * EMERGENCY_TARGET_FRACTION);
    }

    /* BUILD 9.113 (cache desk D): baked/sculpt raw is
     * path-identifiable (storePath + "-raw" segment,
     * DrawableTextureParams.getTextureRawPath) and is
     * protected class directly -- sculpt discard-0 raw
     * is geometry input (9.31 fence), baked volume is
     * small. Their jp2 stems are class-free by name
     * and arrive via the protectedStems registry. */
    public static boolean isProtectedClassRaw(File file) {
        if (file == null) return false;
        String path = file.getPath().replace('\\', '/')
                .toLowerCase(java.util.Locale.US);
        return path.contains("/baked-raw/")
                || path.contains("/sculpt2-raw/");
    }

    /* BUILD 9.118: superseded by evictionRank +
     * protected exemption (kept as a seam for the
     * 9.113 pin; production no longer tiers by it).
     * BUILD 9.113 fresh-pool tier (desk D): 1 redundant
     * forms of unprotected bundles, 2 only-copy
     * unprotected, 3 redundant protected, 4 only-copy
     * protected / baked/sculpt raw. Tiers demote, never
     * exempt: if 1-2 cannot reach the floor, 3-4 delete
     * oldest-first, so the cap stays enforceable even
     * if the protected set exceeds it. */
    public static int freshTier(boolean protectedStem,
            boolean protectedClassRaw, int formCount) {
        if (protectedClassRaw) return 4;
        if (protectedStem) return formCount >= 2 ? 3 : 4;
        return formCount >= 2 ? 1 : 2;
    }

    private TextureDiskCacheEvictor() {
    }

    public static final class Result {
        public final long bytesBefore;
        public final long bytesAfter;
        public final int filesDeleted;
        public final int filesScanned;
        /* BUILD 9.107: bytes actually deleted + failed
         * deletes (were silent; a deleting pass followed
         * by a quiet pass read as deleted=0). */
        public final long bytesDeleted;
        public final int failedDeletes;
        /* BUILD 9.109: deleted-by-class (jp2/raw/
         * sidecar) + pass1/pass2 split, so the next
         * crowd scan can prove which class/pass is
         * churning (cache desk seam). */
        public final int[] deletedByClass;
        public final long[] bytesDeletedByClass;
        public final int pass1Deleted;
        public final long pass1BytesDeleted;
        public final int pass2Deleted;
        public final long pass2BytesDeleted;
        /* BUILD 9.110: pass-3 split + why a pass ended
         * over cap (blockedBytes over cap that was
         * floor/temp-blocked, nextEligibleMs the earliest
         * time a blocked file crosses its floor, 0 if
         * none / not over cap). */
        public final int pass3Deleted;
        public final long pass3BytesDeleted;
        public final long blockedBytes;
        public final long nextEligibleMs;
        /* BUILD 9.112: delete classification split.
         * goneDeletes vanished under us (counted as
         * deleted, bytes subtracted); failedBytes is the
         * distinct-file failed total (no double count
         * across reap/pass1/pass2/pass3 retries). */
        public final int goneDeletes;
        public final long failedBytes;
        /* BUILD 9.113 (cache desk D seams): deletions
         * that hit a protected stem / baked-sculpt raw,
         * deletions of a bundle's only cached form, and
         * in-flight temp bytes counted in bytesBefore
         * (temps inflate the total the evictor
         * compensates for; size before blaming them).
         * deletedStems feeds TextureCache's bounded
         * evicted-stem set for the refetch counter. */
        public final int protectedDeleted;
        public final int onlyCopyDeleted;
        public final long tempBytesBefore;
        /* BUILD 9.132: only-copy files a pass wanted
         * but the refetch-guard age floor held. */
        public final int onlyCopyAgeBlocked;
        public final java.util.List<String> deletedStems;

        Result(long bytesBefore, long bytesAfter,
                int filesDeleted, int filesScanned) {
            this(bytesBefore, bytesAfter, filesDeleted,
                    filesScanned, 0L, 0);
        }
        Result(long bytesBefore, long bytesAfter,
                int filesDeleted, int filesScanned,
                long bytesDeleted, int failedDeletes) {
            this.bytesBefore = bytesBefore;
            this.bytesAfter = bytesAfter;
            this.filesDeleted = filesDeleted;
            this.filesScanned = filesScanned;
            this.bytesDeleted = bytesDeleted;
            this.failedDeletes = failedDeletes;
            this.deletedByClass = new int[3];
            this.bytesDeletedByClass = new long[3];
            this.pass1Deleted = 0;
            this.pass1BytesDeleted = 0L;
            this.pass2Deleted = 0;
            this.pass2BytesDeleted = 0L;
            this.pass3Deleted = 0;
            this.pass3BytesDeleted = 0L;
            this.blockedBytes = 0L;
            this.nextEligibleMs = 0L;
            this.goneDeletes = 0;
            this.failedBytes = 0L;
            this.protectedDeleted = 0;
            this.onlyCopyDeleted = 0;
            this.tempBytesBefore = 0L;
            this.onlyCopyAgeBlocked = 0;
            this.deletedStems =
                    java.util.Collections.emptyList();
        }
        Result(long bytesBefore, long bytesAfter,
                int filesDeleted, int filesScanned,
                long bytesDeleted, int failedDeletes,
                int[] deletedByClass,
                long[] bytesDeletedByClass,
                int pass1Deleted, long pass1BytesDeleted,
                int pass2Deleted, long pass2BytesDeleted,
                int pass3Deleted, long pass3BytesDeleted,
                long blockedBytes, long nextEligibleMs,
                int goneDeletes, long failedBytes,
                int protectedDeleted, int onlyCopyDeleted,
                long tempBytesBefore,
                java.util.List<String> deletedStems) {
            this(bytesBefore, bytesAfter, filesDeleted,
                    filesScanned, bytesDeleted,
                    failedDeletes, deletedByClass,
                    bytesDeletedByClass, pass1Deleted,
                    pass1BytesDeleted, pass2Deleted,
                    pass2BytesDeleted, pass3Deleted,
                    pass3BytesDeleted, blockedBytes,
                    nextEligibleMs, goneDeletes,
                    failedBytes, protectedDeleted,
                    onlyCopyDeleted, tempBytesBefore,
                    deletedStems, 0);
        }
        Result(long bytesBefore, long bytesAfter,
                int filesDeleted, int filesScanned,
                long bytesDeleted, int failedDeletes,
                int[] deletedByClass,
                long[] bytesDeletedByClass,
                int pass1Deleted, long pass1BytesDeleted,
                int pass2Deleted, long pass2BytesDeleted,
                int pass3Deleted, long pass3BytesDeleted,
                long blockedBytes, long nextEligibleMs,
                int goneDeletes, long failedBytes,
                int protectedDeleted, int onlyCopyDeleted,
                long tempBytesBefore,
                java.util.List<String> deletedStems,
                int onlyCopyAgeBlocked) {
            this.bytesBefore = bytesBefore;
            this.bytesAfter = bytesAfter;
            this.filesDeleted = filesDeleted;
            this.filesScanned = filesScanned;
            this.bytesDeleted = bytesDeleted;
            this.failedDeletes = failedDeletes;
            this.deletedByClass = deletedByClass;
            this.bytesDeletedByClass = bytesDeletedByClass;
            this.pass1Deleted = pass1Deleted;
            this.pass1BytesDeleted = pass1BytesDeleted;
            this.pass2Deleted = pass2Deleted;
            this.pass2BytesDeleted = pass2BytesDeleted;
            this.pass3Deleted = pass3Deleted;
            this.pass3BytesDeleted = pass3BytesDeleted;
            this.blockedBytes = blockedBytes;
            this.nextEligibleMs = nextEligibleMs;
            this.goneDeletes = goneDeletes;
            this.failedBytes = failedBytes;
            this.protectedDeleted = protectedDeleted;
            this.onlyCopyDeleted = onlyCopyDeleted;
            this.tempBytesBefore = tempBytesBefore;
            this.deletedStems = deletedStems;
            this.onlyCopyAgeBlocked = onlyCopyAgeBlocked;
        }
    }

    /* BUILD 9.109: bundle stem = UUID prefix of the
     * cache filename (jp2 "<uuid>.jp2", raw
     * "<uuid>.raw", sidecar "<uuid>-<w>x<h>.etc2"). */
    public static String bundleStem(String name) {
        if (name == null) return "";
        int cut = name.length();
        int dot = name.indexOf('.');
        if (dot >= 0) cut = Math.min(cut, dot);
        /* Sidecar dims suffix: uuid itself contains
         * dashes, so only strip a "-<digit>" tail. */
        for (int i = 0; i + 1 < name.length(); i++) {
            if (name.charAt(i) == '-'
                    && Character.isDigit(name.charAt(i + 1))
                    && i > 30) {
                cut = Math.min(cut, i);
                break;
            }
        }
        return name.substring(0, cut)
                .toLowerCase(java.util.Locale.US);
    }

    /* BUILD 9.108: bundle-aware eviction class.
     * .jp2 codestreams are ~78% of cache bytes and the
     * only copy that is re-downloadable without losing
     * the decoded working set; raw serves warm logins,
     * sidecars serve compressed uploads. Evict jp2
     * first (oldest within class), then raw, then
     * sidecars -- effective capacity at tier 256
     * roughly triples. Sculpt/baked jp2s follow the
     * same rule: raw regeneration re-downloads, and
     * sculpt raw (discard-0, 9.31 fence) is kept. */
    public static int evictionClass(String name) {
        if (name == null) return 1;
        String n = name.toLowerCase(java.util.Locale.US);
        if (n.endsWith(".jp2")) return 0;
        if (n.endsWith(".etc2") || n.endsWith(".astc")) {
            return 2;
        }
        return 1;
    }

    private static boolean isTempName(String name) {
        return name.contains(".part-") || name.contains(".tmpdec-")
                || name.contains(".tmp-") || name.endsWith(".part")
                || name.endsWith(".tmpdec") || name.endsWith(".tmp");
    }

    private static void collect(File dir, List<File> out) {
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                collect(child, out);
            } else if (child.isFile()) {
                out.add(child);
            }
        }
    }

    private static int formCountOf(
            java.util.Map<String, Integer> formCounts,
            File file) {
        Integer c = formCounts.get(
                bundleStem(file.getName()));
        return c == null ? 1 : c;
    }

    /**
     * Recycle oldest entries across {@code roots} until the
     * total is at most {@code capBytes * TARGET_FRACTION}
     * (only entered when over {@code capBytes}), reaping
     * stale temps regardless. Returns what happened; never
     * throws on IO trouble (a failed delete just stays).
     */
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs) {
        return evictIfNeeded(roots, capBytes, nowMs, graceMs, false);
    }
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs, boolean latched) {
        return evictIfNeeded(roots, capBytes, nowMs, graceMs,
                latched, null);
    }
    /* BUILD 9.113 (cache desk D): protectedStems =
     * live selected/close + baked/sculpt jp2 stems
     * (TexturePriorityHints.protectedStems); rig calls
     * with explicit sets. Null = none protected.
     * BUILD 9.118: protectedStems is every live hint
     * (buckets 0/1/2, selected, HUD) + baked/sculpt;
     * selectedStems is the selected subset, exempt
     * even above the pass-3 hard ceiling. */
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs,
            boolean latched,
            java.util.Set<String> protectedStems) {
        return evictIfNeeded(roots, capBytes, nowMs, graceMs,
                latched, protectedStems, null);
    }
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs,
            boolean latched,
            java.util.Set<String> protectedStems,
            java.util.Set<String> selectedStems) {
        return evictIfNeeded(roots, capBytes, nowMs,
                graceMs, latched, protectedStems,
                selectedStems, null,
                PROTECTED_CEILING_EXTRA_BYTES);
    }
    /* BUILD 9.130: exemptStems (pending fetch/decode)
     * are never deleted in any pass, like selected;
     * protectedCeilingExtraBytes is the pass-3
     * protected-deletion ceiling above cap. */
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs,
            boolean latched,
            java.util.Set<String> protectedStems,
            java.util.Set<String> selectedStems,
            java.util.Set<String> exemptStems,
            long protectedCeilingExtraBytes) {
        return evictIfNeeded(roots, capBytes, nowMs,
                graceMs, latched, protectedStems,
                selectedStems, exemptStems,
                protectedCeilingExtraBytes, 0L);
    }
    /* BUILD 9.132: onlyCopyMinAgeMs > 0 holds a
     * bundle's only cached form until that age
     * (refetch guard); 0 is the exact 9.131 path. */
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs,
            boolean latched,
            java.util.Set<String> protectedStems,
            java.util.Set<String> selectedStems,
            java.util.Set<String> exemptStems,
            long protectedCeilingExtraBytes,
            long onlyCopyMinAgeMs) {
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_CACHE_SCAN);
        try {
            return evictIfNeededBody9136(roots, capBytes,
                    nowMs, graceMs, latched,
                    protectedStems, selectedStems,
                    exemptStems,
                    protectedCeilingExtraBytes,
                    onlyCopyMinAgeMs);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private static Result evictIfNeededBody9136(List<File> roots,
            long capBytes, long nowMs, long graceMs,
            boolean latched,
            java.util.Set<String> protectedStems,
            java.util.Set<String> selectedStems,
            java.util.Set<String> exemptStems,
            long protectedCeilingExtraBytes,
            long onlyCopyMinAgeMs) {
        List<File> files = new ArrayList<>();
        if (roots != null) {
            java.util.Set<String> seenRoots =
                    new java.util.HashSet<>();
            for (File root : roots) {
                if (root != null && root.isDirectory()) {
                    String key;
                    try {
                        key = root.getCanonicalPath();
                    } catch (Exception e) {
                        key = root.getAbsolutePath();
                    }
                    if (seenRoots.add(key)) {
                        collect(root, files);
                    }
                }
            }
            /* BUILD 9.139: dedupe on File objects
             * (File.equals/hashCode are path-based,
             * same result) instead of allocating a
             * getAbsolutePath() String per cached
             * file per pass. OFF = exact 9.138. */
            List<File> deduped = new ArrayList<>();
            if (com.lumiyaviewer.lumiya.render.Perf9131
                    .gcEnabled()) {
                java.util.Set<File> seenFiles9139 =
                        new java.util.HashSet<>();
                for (File file : files) {
                    com.lumiyaviewer.lumiya.render.Perf9139
                            .cachePathStringsAvoided9139++;
                    if (seenFiles9139.add(file)) {
                        deduped.add(file);
                    }
                }
            } else {
                java.util.Set<String> seenFiles =
                        new java.util.HashSet<>();
                for (File file : files) {
                    if (seenFiles.add(file.getAbsolutePath())) {
                        deduped.add(file);
                    }
                }
            }
            files = deduped;
            for (File file : files) {
                if (file.lastModified() > nowMs) {
                    try {
                        file.setLastModified(nowMs);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        /* BUILD 9.118: snapshot true class (jp2/raw/
         * sidecar) -- the 9.109 demotion of an only-copy
         * jp2 into the raw class is replaced by
         * evictionRank's live form count, and
         * deletedByClass now reports the true form. */
        final java.util.Map<File, long[]> snapshot =
                new java.util.IdentityHashMap<>();
        final java.util.Map<String, Integer> formCounts =
                new java.util.HashMap<>();
        long total = 0;
        long tempBytesBefore = 0L;
        for (File file : files) {
            long length = Math.max(0L, file.length());
            int cls = evictionClass(file.getName());
            snapshot.put(file, new long[]{
                    file.lastModified(), length, cls});
            total += length;
            if (isTempName(file.getName())) {
                tempBytesBefore += length;
            } else {
                String stem = bundleStem(file.getName());
                Integer c = formCounts.get(stem);
                formCounts.put(stem,
                        c == null ? 1 : c + 1);
            }
        }
        final java.util.Set<String> protectedSet =
                protectedStems == null
                        ? java.util.Collections.<String>emptySet()
                        : protectedStems;
        final java.util.Set<String> selectedSet =
                selectedStems == null
                        ? java.util.Collections.<String>emptySet()
                        : selectedStems;
        final java.util.Set<String> exemptSet =
                exemptStems == null
                        ? java.util.Collections.<String>emptySet()
                        : exemptStems;
        final long protectedCeiling = capBytes
                + Math.max(0L, protectedCeilingExtraBytes);
        long bytesBefore = total;
        PassState st = new PassState();
        st.total = total;
        // Oldest-first within every rank phase.
        Collections.sort(files, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                long ma = snapshot.get(a)[0];
                long mb = snapshot.get(b)[0];
                return ma < mb ? -1 : (ma == mb ? 0 : 1);
            }
        });
        // Reap orphaned temps past grace even under cap.
        List<File> remaining = new ArrayList<>();
        for (File file : files) {
            if (isTempName(file.getName())
                    && nowMs - snapshot.get(file)[0] > graceMs) {
                if (st.delete(file, snapshot, formCounts,
                        protectedSet, 0)) {
                    continue;
                }
            }
            remaining.add(file);
        }
        long emergencyTarget = emergencyTargetBytes(
                bytesBefore, capBytes);
        if (st.total > capBytes
                || (latched && st.total > emergencyTarget)) {
            long target = (long) (capBytes * TARGET_FRACTION);
            List<File> graceEligible = new ArrayList<>();
            List<File> fresh = new ArrayList<>();
            for (File file : remaining) {
                if (nowMs - snapshot.get(file)[0] > graceMs) {
                    graceEligible.add(file);
                } else {
                    fresh.add(file);
                }
            }
            /* BUILD 9.120 purge floor (scans _40/_41:
             * cache pinned at/over the scaled cap,
             * latch never clearing, passes deleting a
             * few MB to ~cap). Latch clears only at
             * <=0.90xcap, but only-copy deletions
             * stopped at cap in every pass (9.118), so
             * a cache whose bytes are mostly only-copy
             * could never reach the clear threshold --
             * permanent latch, permanent admission
             * denial. Firestorm purgeTextures deletes
             * LRU entries (its only form) down to 0.80
             * of max (TEXTURE_CACHE_PURGE_AMOUNT 0.20).
             * Phoenix form, latched only: only-copy
             * unprotected floor is the emergency target
             * 0.90xcap (rank order still redundant
             * first, oldest first; protected exempt to
             * cap+128MiB, selected always exempt,
             * grace/hard/emergency age floors
             * unchanged). Unlatched passes keep the
             * 9.118 only-copy-to-cap floor. */
            long onlyCopyFloor = latched
                    ? emergencyTarget : capBytes;
            /* Pass 1: grace-eligible. Redundant forms to
             * the 0.85 target, only-copy to its floor,
             * protected/selected exempt. */
            st.runPass(graceEligible, snapshot, formCounts,
                    protectedSet, selectedSet, exemptSet, 1,
                    target, onlyCopyFloor, Long.MAX_VALUE,
                    nowMs, onlyCopyMinAgeMs);
            /* Pass 2: fresh pool past the 5 min hard
             * floor. Redundant to cap (latched: to the
             * emergency target so >5 min files alone can
             * clear the latch), only-copy to cap,
             * protected/selected exempt. */
            List<File> pass2 = new ArrayList<>();
            for (File file : fresh) {
                if (!isTempName(file.getName())
                        && nowMs - snapshot.get(file)[0]
                                > HARD_FLOOR_MS) {
                    pass2.add(file);
                }
            }
            st.runPass(pass2, snapshot, formCounts,
                    protectedSet, selectedSet, exemptSet, 2,
                    latched ? emergencyTarget : capBytes,
                    onlyCopyFloor, Long.MAX_VALUE,
                    nowMs, onlyCopyMinAgeMs);
            /* Pass 3: emergency pool past the 150 s
             * floor, materially over cap at pass start
             * (or latched above the emergency target).
             * Redundant to the emergency target,
             * only-copy to cap, protected non-selected
             * only above the cap+128 MiB hard ceiling,
             * selected exempt. */
            if ((st.total > capBytes && emergencyPass3Applies(
                    bytesBefore, capBytes, latched))
                    || (latched
                            && st.total > emergencyTarget)) {
                List<File> pass3 = new ArrayList<>();
                for (File file : fresh) {
                    if (!isTempName(file.getName())
                            && nowMs - snapshot.get(file)[0]
                                    > EMERGENCY_FLOOR_MS) {
                        pass3.add(file);
                    }
                }
                st.runPass(pass3, snapshot, formCounts,
                        protectedSet, selectedSet, exemptSet, 3,
                        emergencyTarget, onlyCopyFloor,
                        protectedCeiling,
                        nowMs, onlyCopyMinAgeMs);
            }
        }
        total = st.total;
        /* Blocked accounting: ending over cap (or
         * latched over the emergency target) reports
         * the overage and when enough age-blocked
         * files cross their floor to cover it.
         * Protected/selected/only-copy-floor residue
         * is not age-blocked and stays out of the
         * cumulative sum (time alone will not free
         * it; admission/pressure own that brake). */
        long blockedBytes = 0L;
        long nextEligibleMs = 0L;
        if (total > capBytes
                || (latched && total > emergencyTarget)) {
            blockedBytes = total - (latched
                    ? emergencyTarget : capBytes);
            boolean severe = latched
                    || emergencyPass3Applies(
                            bytesBefore, capBytes, latched);
            List<long[]> eligible = new ArrayList<>();
            for (File file : remaining) {
                if (st.deletedFiles.contains(file)
                        || isTempName(file.getName())) {
                    continue;
                }
                String stem = bundleStem(file.getName());
                if (selectedSet.contains(stem)
                        || exemptSet.contains(stem)) {
                    continue;
                }
                boolean prot = protectedSet.contains(stem)
                        || isProtectedClassRaw(file);
                if (prot && total <= protectedCeiling) {
                    continue;
                }
                if (formCountOf(formCounts, file) <= 1
                        && total <= (latched
                                ? emergencyTarget
                                : capBytes)) {
                    continue;
                }
                long floorMs = severe ? EMERGENCY_FLOOR_MS
                        : HARD_FLOOR_MS;
                /* BUILD 9.132: an age-held only copy
                 * becomes eligible at its guard age,
                 * so the retry wakes when a pass can
                 * actually delete it. */
                if (formCountOf(formCounts, file) <= 1
                        && onlyCopyMinAgeMs > floorMs) {
                    floorMs = onlyCopyMinAgeMs;
                }
                long eligibleAt = snapshot.get(file)[0]
                        + floorMs;
                if (eligibleAt > nowMs) {
                    eligible.add(new long[]{eligibleAt,
                            snapshot.get(file)[1]});
                }
            }
            nextEligibleMs = cumulativeEligibleMs(
                    eligible, blockedBytes);
        }
        return new Result(bytesBefore, total, st.deleted,
                files.size(), st.bytesDeleted,
                st.failedDeletes, st.deletedByClass,
                st.bytesDeletedByClass, st.pass1Deleted,
                st.pass1BytesDeleted, st.pass2Deleted,
                st.pass2BytesDeleted, st.pass3Deleted,
                st.pass3BytesDeleted, blockedBytes,
                nextEligibleMs, st.goneDeletes,
                st.failedBytes, st.protectedDeleted,
                st.onlyCopyDeleted, tempBytesBefore,
                st.deletedStems,
                st.onlyCopyAgeBlocked.size());
    }

    /* BUILD 9.118: mutable pass accounting shared by
     * the temp reap and passes 1-3 (one delete path,
     * one classification, live form-count decrement
     * so rank/floor decisions see deletions made
     * earlier in the same pass). */
    private static final class PassState {
        long total;
        int deleted;
        long bytesDeleted;
        int failedDeletes;
        final int[] deletedByClass = new int[3];
        final long[] bytesDeletedByClass = new long[3];
        int pass1Deleted;
        long pass1BytesDeleted;
        int pass2Deleted;
        long pass2BytesDeleted;
        int pass3Deleted;
        long pass3BytesDeleted;
        int goneDeletes;
        long failedBytes;
        int protectedDeleted;
        int onlyCopyDeleted;
        final java.util.Set<File> onlyCopyAgeBlocked =
                java.util.Collections.newSetFromMap(
                        new java.util.IdentityHashMap<>());
        final java.util.List<String> deletedStems =
                new ArrayList<>();
        final java.util.Set<File> deletedFiles =
                java.util.Collections.newSetFromMap(
                        new java.util.IdentityHashMap<>());
        final java.util.Set<File> deleteAttemptedFailed =
                java.util.Collections.newSetFromMap(
                        new java.util.IdentityHashMap<>());

        /* Returns true when the file is gone (deleted
         * or vanished under us). pass 0 = temp reap. */
        boolean delete(File file,
                java.util.Map<File, long[]> snapshot,
                java.util.Map<String, Integer> formCounts,
                java.util.Set<String> protectedSet,
                int pass) {
            long length = snapshot.get(file)[1];
            boolean del = file.delete();
            int cls = classifyDeleteResult(del,
                    !del && file.exists());
            if (cls == 2) {
                if (deleteAttemptedFailed.add(file)) {
                    failedDeletes++;
                    failedBytes += length;
                }
                return false;
            }
            if (cls == 1) goneDeletes++;
            total -= length;
            deleted++;
            bytesDeleted += length;
            deletedFiles.add(file);
            int formCls = (int) snapshot.get(file)[2];
            deletedByClass[formCls]++;
            bytesDeletedByClass[formCls] += length;
            if (pass == 1) {
                pass1Deleted++;
                pass1BytesDeleted += length;
            } else if (pass == 2) {
                pass2Deleted++;
                pass2BytesDeleted += length;
            } else if (pass == 3) {
                pass3Deleted++;
                pass3BytesDeleted += length;
            }
            if (pass != 0) {
                String stem = bundleStem(file.getName());
                deletedStems.add(stem);
                Integer fc = formCounts.get(stem);
                if (protectedSet.contains(stem)
                        || isProtectedClassRaw(file)) {
                    protectedDeleted++;
                }
                if (fc == null || fc <= 1) {
                    onlyCopyDeleted++;
                }
                if (fc != null) {
                    formCounts.put(stem,
                            Math.max(0, fc - 1));
                }
            }
            return true;
        }

        /* Rank phases 0..4, oldest-first within rank.
         * A file deletes only while total is above its
         * floor: redundantFloor for redundant forms,
         * onlyCopyFloor for a bundle's last form,
         * protectedFloor for protected non-selected
         * (Long.MAX_VALUE = exempt). Selected never
         * deletes. */
        void runPass(List<File> candidates,
                java.util.Map<File, long[]> snapshot,
                java.util.Map<String, Integer> formCounts,
                java.util.Set<String> protectedSet,
                java.util.Set<String> selectedSet,
                java.util.Set<String> exemptSet,
                int pass, long redundantFloor,
                long onlyCopyFloor, long protectedFloor,
                long nowMs, long onlyCopyMinAgeMs) {
            for (int rank = 0; rank <= 4; rank++) {
                for (File file : candidates) {
                    if (deletedFiles.contains(file)) {
                        continue;
                    }
                    String stem = bundleStem(file.getName());
                    if (selectedSet.contains(stem)
                            || exemptSet.contains(stem)) {
                        continue;
                    }
                    int formCount = formCountOf(
                            formCounts, file);
                    int cls = (int) snapshot.get(file)[2];
                    if (evictionRank(cls, formCount) != rank) {
                        continue;
                    }
                    boolean prot = protectedSet.contains(stem)
                            || isProtectedClassRaw(file);
                    long floor = prot ? protectedFloor
                            : (formCount <= 1 ? onlyCopyFloor
                                    : redundantFloor);
                    if (total <= floor) {
                        continue;
                    }
                    /* BUILD 9.132 refetch guard: never
                     * delete a bundle's only cached
                     * form while it is younger than
                     * the guard age, protected or not
                     * (selected/exempt already skip
                     * above). It ages into eligibility;
                     * blocked accounting wakes the
                     * retry then. */
                    if (formCount <= 1
                            && onlyCopyMinAgeMs > 0L
                            && nowMs - snapshot.get(file)[0]
                                    <= onlyCopyMinAgeMs) {
                        onlyCopyAgeBlocked.add(file);
                        continue;
                    }
                    delete(file, snapshot, formCounts,
                            protectedSet, pass);
                }
            }
        }
    }
}
