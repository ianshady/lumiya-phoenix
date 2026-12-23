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

    /* BUILD 9.113 fresh-pool tier (desk D): 1 redundant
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
     * with explicit sets. Null = none protected. */
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs,
            boolean latched,
            java.util.Set<String> protectedStems) {
        List<File> files = new ArrayList<>();
        if (roots != null) {
            /* BUILD 9.105: dedupe roots/files by canonical
             * path -- overlapping roots (same base listed
             * twice, tex2 nested under another root) double-
             * counted bytes and could evict to a phantom
             * total. Both trees (tex2 + textures, every
             * cache base) share the one cap. */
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
            /* BUILD 9.107: dedupe files by absolute path
             * (roots already canonical-deduped; per-file
             * canonicalisation of ~2,200 files per pass
             * competed with decode/download IO). */
            java.util.Set<String> seenFiles =
                    new java.util.HashSet<>();
            List<File> deduped = new ArrayList<>();
            for (File file : files) {
                if (seenFiles.add(file.getAbsolutePath())) {
                    deduped.add(file);
                }
            }
            files = deduped;
            /* BUILD 9.105: future mtimes (clock skew, restored
             * cache) were hard-floor-exempt forever. Clamp to
             * now so they age normally and a later pass can
             * recycle them. */
            for (File file : files) {
                if (file.lastModified() > nowMs) {
                    try {
                        file.setLastModified(nowMs);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        /* BUILD 9.108: snapshot (mtime, length, class)
         * once. BUILD 9.109 (cache desk C2): jp2-first
         * no longer overrides LRU globally -- it applies
         * only within an LRU age band (grace-sized), so
         * a fresh jp2 is never evicted ahead of a much
         * older raw, and a jp2 with no raw sibling in
         * the cache (its only copy; deleting it forces
         * a full re-download) is demoted out of class 0.
         * Pass 2 (fresh pool) sorts pure mtime. */
        final java.util.Map<File, long[]> snapshot =
                new java.util.IdentityHashMap<>();
        java.util.Set<String> rawStems =
                new java.util.HashSet<>();
        for (File file : files) {
            if (evictionClass(file.getName()) == 1
                    && !isTempName(file.getName())) {
                rawStems.add(bundleStem(file.getName()));
            }
        }
        long total = 0;
        /* BUILD 9.113: bundle form-count per stem
         * (non-temp files) + temp bytes, from the same
         * snapshot the passes delete from. */
        final java.util.Map<String, Integer> formCounts =
                new java.util.HashMap<>();
        long tempBytesBefore = 0L;
        for (File file : files) {
            long length = Math.max(0L, file.length());
            int cls = evictionClass(file.getName());
            if (cls == 0 && !rawStems.contains(
                    bundleStem(file.getName()))) {
                cls = 1;
            }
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
        long bytesBefore = total;
        int deleted = 0;
        long bytesDeleted = 0L;
        int failedDeletes = 0;
        int[] deletedByClass = new int[3];
        long[] bytesDeletedByClass = new long[3];
        int pass1Deleted = 0;
        long pass1BytesDeleted = 0L;
        int pass2Deleted = 0;
        long pass2BytesDeleted = 0L;
        int pass3Deleted = 0;
        long pass3BytesDeleted = 0L;
        int goneDeletes = 0;
        long failedBytes = 0L;
        int protectedDeleted = 0;
        int onlyCopyDeleted = 0;
        java.util.List<String> deletedStems =
                new ArrayList<>();
        /* BUILD 9.112: files whose delete already failed
         * once this pass; a later pass retrying the same
         * file must not double-count the failure. */
        java.util.Set<File> deleteAttemptedFailed =
                java.util.Collections.newSetFromMap(
                        new java.util.IdentityHashMap<>());
        /* BUILD 9.110: identity set of deleted files so
         * pass 3 / blocked accounting never recounts a
         * pass-1/2 deletion. */
        java.util.Set<File> deletedFiles =
                java.util.Collections.newSetFromMap(
                        new java.util.IdentityHashMap<>());
        final long bandMs = Math.max(1L, graceMs);

        Collections.sort(files, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                long[] sa = snapshot.get(a);
                long[] sb = snapshot.get(b);
                long bandA = sa[0] / bandMs;
                long bandB = sb[0] / bandMs;
                if (bandA != bandB) {
                    return bandA < bandB ? -1 : 1;
                }
                if (sa[2] != sb[2]) {
                    return sa[2] < sb[2] ? -1 : 1;
                }
                return sa[0] < sb[0] ? -1
                        : (sa[0] == sb[0] ? 0 : 1);
            }
        });

        // Reap orphaned temps past the grace window even
        // when under cap.
        List<File> remaining = new ArrayList<>();
        for (File file : files) {
            if (isTempName(file.getName())
                    && nowMs - snapshot.get(file)[0] > graceMs) {
                long length = snapshot.get(file)[1];
                boolean reaped = file.delete();
                int reapCls = classifyDeleteResult(reaped,
                        !reaped && file.exists());
                if (reapCls != 2) {
                    if (reapCls == 1) goneDeletes++;
                    total -= length;
                    deleted++;
                    bytesDeleted += length;
                    deletedFiles.add(file);
                    int cls = (int) snapshot.get(file)[2];
                    deletedByClass[cls]++;
                    bytesDeletedByClass[cls] += length;
                    continue;
                } else if (deleteAttemptedFailed.add(file)) {
                    failedDeletes++;
                    failedBytes += length;
                }
            }
            remaining.add(file);
        }

        /* BUILD 9.112: latched outer gate. A latched
         * pass starting between the emergency target
         * (0.90xcap since 9.113) and cap must still
         * converge to it, or the squeeze
         * (cap 4, derived off, admission deferral)
         * sticks until growth crosses cap -- forever
         * for a seated user. */
        long emergencyTarget = emergencyTargetBytes(
                bytesBefore, capBytes);
        if (total > capBytes
                || (latched && total > emergencyTarget)) {
            long target = (long) (capBytes * TARGET_FRACTION);
            // Pass 1: grace-eligible, age-banded jp2-first.
            List<File> fresh = new ArrayList<>();
            for (File file : remaining) {
                if (total <= target) {
                    break;
                }
                if (nowMs - snapshot.get(file)[0] <= graceMs) {
                    fresh.add(file);
                    continue;
                }
                long length = snapshot.get(file)[1];
                boolean del1 = file.delete();
                int cls1 = classifyDeleteResult(del1,
                        !del1 && file.exists());
                if (cls1 != 2) {
                    if (cls1 == 1) goneDeletes++;
                    total -= length;
                    deleted++;
                    bytesDeleted += length;
                    pass1Deleted++;
                    pass1BytesDeleted += length;
                    deletedFiles.add(file);
                    { String stem1 = bundleStem(file.getName());
                      deletedStems.add(stem1);
                      Integer fc1 = formCounts.get(stem1);
                      if (protectedSet.contains(stem1)
                              || isProtectedClassRaw(file)) {
                          protectedDeleted++;
                      }
                      if (fc1 == null || fc1 <= 1) {
                          onlyCopyDeleted++;
                      } }
                    int cls = (int) snapshot.get(file)[2];
                    deletedByClass[cls]++;
                    bytesDeletedByClass[cls] += length;
                } else if (deleteAttemptedFailed.add(file)) {
                    failedDeletes++;
                    failedBytes += length;
                }
            }
            /* BUILD 9.109 pass 2 (cache desk C3): still
             * over cap -- delete fresh files only down
             * TO CAP, not to target (1 byte over cap used
             * to authorise gutting ~121 MB of fresh
             * working set), pure mtime order (no jp2
             * override in the fresh pool), hard floor
             * 5 min. Ending over cap is handled by the
             * retry timer, as before. */
            /* BUILD 9.112: latched pass 2 breaks at the
             * emergency target so >5 min files alone can
             * clear the latch without touching the 60 s
             * pool. Unlatched floor stays cap (C3 fence). */
            long pass2Floor = latched ? emergencyTarget
                    : capBytes;
            /* BUILD 9.113 (cache desk D): fresh pool is
             * tier-ordered (protected/only-copy demoted),
             * mtime within tier -- pure mtime deleted
             * in-use bundles whole (jp2 oldest, raw
             * seconds later, sidecar last) and converted
             * the next memory eviction into re-download
             * + re-decode + derived rewrite. Sorted
             * unconditionally so pass 3 never depends on
             * pass 2 having entered. Eligibility stays
             * age-based; tiers only reorder. */
            Collections.sort(fresh, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    int ta = freshTier(
                            protectedSet.contains(
                                    bundleStem(a.getName())),
                            isProtectedClassRaw(a),
                            formCountOf(formCounts, a));
                    int tb = freshTier(
                            protectedSet.contains(
                                    bundleStem(b.getName())),
                            isProtectedClassRaw(b),
                            formCountOf(formCounts, b));
                    if (ta != tb) return ta < tb ? -1 : 1;
                    long ma = snapshot.get(a)[0];
                    long mb = snapshot.get(b)[0];
                    return ma < mb ? -1
                            : (ma == mb ? 0 : 1);
                }
            });
            if (total > pass2Floor) {
                for (File file : fresh) {
                    if (total <= pass2Floor) {
                        break;
                    }
                    if (isTempName(file.getName())
                            || nowMs - snapshot.get(file)[0]
                            <= HARD_FLOOR_MS) {
                        continue;
                    }
                    long length = snapshot.get(file)[1];
                    boolean del2 = file.delete();
                    int cls2 = classifyDeleteResult(del2,
                            !del2 && file.exists());
                    if (cls2 != 2) {
                        if (cls2 == 1) goneDeletes++;
                        total -= length;
                        deleted++;
                        bytesDeleted += length;
                        pass2Deleted++;
                        pass2BytesDeleted += length;
                        deletedFiles.add(file);
                        { String stem2 = bundleStem(file.getName());
                          deletedStems.add(stem2);
                          Integer fc2 = formCounts.get(stem2);
                          if (protectedSet.contains(stem2)
                                  || isProtectedClassRaw(file)) {
                              protectedDeleted++;
                          }
                          if (fc2 == null || fc2 <= 1) {
                              onlyCopyDeleted++;
                          } }
                        int cls = (int) snapshot.get(file)[2];
                        deletedByClass[cls]++;
                        bytesDeletedByClass[cls] += length;
                    } else if (deleteAttemptedFailed
                            .add(file)) {
                        failedDeletes++;
                        failedBytes += length;
                    }
                }
            }
            /* BUILD 9.110 emergency pass 3 (see
             * EMERGENCY_FLOOR_MS): still over cap after
             * pass 2 and materially over at pass start --
             * delete oldest non-temp fresh files past the
             * 60 s floor to the emergency target. The
             * fresh list is mtime-sorted by pass 2 above
             * (entered whenever pass 1 ends over cap) and
             * complete for the same reason. */
            /* BUILD 9.112: latched pass 3 also enters
             * under cap (above the emergency target)
             * -- pass 2 may
             * have ended there with only 60 s-pool files
             * left. */
            if ((total > capBytes && emergencyPass3Applies(
                    bytesBefore, capBytes, latched))
                    || (latched
                            && total > emergencyTarget)) {
                for (File file : fresh) {
                    if (total <= emergencyTarget) {
                        break;
                    }
                    if (deletedFiles.contains(file)
                            || isTempName(file.getName())) {
                        continue;
                    }
                    if (nowMs - snapshot.get(file)[0]
                            <= EMERGENCY_FLOOR_MS) {
                        continue;
                    }
                    long length = snapshot.get(file)[1];
                    boolean del3 = file.delete();
                    int cls3 = classifyDeleteResult(del3,
                            !del3 && file.exists());
                    if (cls3 != 2) {
                        if (cls3 == 1) goneDeletes++;
                        total -= length;
                        deleted++;
                        bytesDeleted += length;
                        pass3Deleted++;
                        pass3BytesDeleted += length;
                        deletedFiles.add(file);
                        { String stem3 = bundleStem(file.getName());
                          deletedStems.add(stem3);
                          Integer fc3 = formCounts.get(stem3);
                          if (protectedSet.contains(stem3)
                                  || isProtectedClassRaw(file)) {
                              protectedDeleted++;
                          }
                          if (fc3 == null || fc3 <= 1) {
                              onlyCopyDeleted++;
                          } }
                        int cls = (int) snapshot.get(file)[2];
                        deletedByClass[cls]++;
                        bytesDeletedByClass[cls] += length;
                    } else if (deleteAttemptedFailed
                            .add(file)) {
                        failedDeletes++;
                        failedBytes += length;
                    }
                }
            }
        }
        /* BUILD 9.110: blocked accounting. Ending over
         * cap means every eligible file was tried, so
         * the overage is floor/temp-blocked (or failed
         * deletes); report the earliest eligibility so
         * the caller retries then, not on a fixed timer. */
        long blockedBytes = 0L;
        long nextEligibleMs = 0L;
        /* BUILD 9.112: blocked is measured against the
         * latched target too (a latched pass ending
         * above it is blocked, not done), the floor is
         * the 60 s emergency floor whenever latched,
         * and nextEligible is cumulative (enough files
         * eligible to cover blockedBytes), not the
         * earliest single file. Temps keep the grace
         * floor and stay out of the cumulative sum:
         * their reap does not reliably free overage. */
        if (total > capBytes
                || (latched && total > emergencyTarget)) {
            blockedBytes = total - (latched
                    ? emergencyTarget : capBytes);
            boolean severe = latched
                    || emergencyPass3Applies(
                            bytesBefore, capBytes, latched);
            List<long[]> eligible = new ArrayList<>();
            for (File file : remaining) {
                if (deletedFiles.contains(file)
                        || isTempName(file.getName())) {
                    continue;
                }
                long floorMs = severe ? EMERGENCY_FLOOR_MS
                        : HARD_FLOOR_MS;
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
        return new Result(bytesBefore, total, deleted,
                files.size(), bytesDeleted, failedDeletes,
                deletedByClass, bytesDeletedByClass,
                pass1Deleted, pass1BytesDeleted,
                pass2Deleted, pass2BytesDeleted,
                pass3Deleted, pass3BytesDeleted,
                blockedBytes, nextEligibleMs,
                goneDeletes, failedBytes,
                protectedDeleted, onlyCopyDeleted,
                tempBytesBefore, deletedStems);
    }
}
