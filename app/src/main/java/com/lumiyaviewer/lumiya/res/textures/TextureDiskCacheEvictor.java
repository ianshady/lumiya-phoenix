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
    public static final long HARD_FLOOR_MS = 60L * 1000L;

    private TextureDiskCacheEvictor() {
    }

    public static final class Result {
        public final long bytesBefore;
        public final long bytesAfter;
        public final int filesDeleted;
        public final int filesScanned;

        Result(long bytesBefore, long bytesAfter,
                int filesDeleted, int filesScanned) {
            this.bytesBefore = bytesBefore;
            this.bytesAfter = bytesAfter;
            this.filesDeleted = filesDeleted;
            this.filesScanned = filesScanned;
        }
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

    /**
     * Recycle oldest entries across {@code roots} until the
     * total is at most {@code capBytes * TARGET_FRACTION}
     * (only entered when over {@code capBytes}), reaping
     * stale temps regardless. Returns what happened; never
     * throws on IO trouble (a failed delete just stays).
     */
    public static Result evictIfNeeded(List<File> roots,
            long capBytes, long nowMs, long graceMs) {
        List<File> files = new ArrayList<>();
        if (roots != null) {
            for (File root : roots) {
                if (root != null && root.isDirectory()) {
                    collect(root, files);
                }
            }
        }
        long total = 0;
        for (File file : files) {
            total += Math.max(0L, file.length());
        }
        long bytesBefore = total;
        int deleted = 0;

        // Oldest first: mtime is last use (serve paths touch).
        Collections.sort(files, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                long am = a.lastModified();
                long bm = b.lastModified();
                return am < bm ? -1 : (am == bm ? 0 : 1);
            }
        });

        // Reap orphaned temps past the grace window even
        // when under cap: a killed process leaves them and
        // nothing else ever removes them.
        List<File> remaining = new ArrayList<>();
        for (File file : files) {
            if (isTempName(file.getName())
                    && nowMs - file.lastModified() > graceMs) {
                long length = Math.max(0L, file.length());
                if (file.delete()) {
                    total -= length;
                    deleted++;
                    continue;
                }
            }
            remaining.add(file);
        }

        if (total > capBytes) {
            long target = (long) (capBytes * TARGET_FRACTION);
            // Pass 1: grace-eligible, oldest first.
            List<File> fresh = new ArrayList<>();
            for (File file : remaining) {
                if (total <= target) {
                    break;
                }
                if (nowMs - file.lastModified() <= graceMs) {
                    fresh.add(file);
                    continue;
                }
                long length = Math.max(0L, file.length());
                if (file.delete()) {
                    total -= length;
                    deleted++;
                }
            }
            // Pass 2: still over cap -- the working set alone
            // exceeds the budget. Recycle oldest beyond the
            // hard floor so new textures can be cached; disk
            // deletion cannot flicker what is displayed (see
            // class comment).
            if (total > capBytes) {
                for (File file : fresh) {
                    if (total <= target) {
                        break;
                    }
                    if (nowMs - file.lastModified()
                            <= HARD_FLOOR_MS) {
                        continue;
                    }
                    long length = Math.max(0L, file.length());
                    if (file.delete()) {
                        total -= length;
                        deleted++;
                    }
                }
            }
        }
        return new Result(bytesBefore, total, deleted, files.size());
    }
}
