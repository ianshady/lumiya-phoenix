package com.lumiyaviewer.lumiya.render;

/* BUILD 9.139: next allocation carriers counters.
 *
 * Her 9.138-dev ElvenMyst scans ranked renderFrame
 * (~1,947 KB/s, ~41 KB/frame) and spatialRebuild
 * (~827 KB/s, ~94.8 KB/rebuild) next, with
 * cacheScan ~6.62 MB/pass.
 *
 * spatialRebuild audit: DrawListUpdateTask walks
 * the tree then SpatialTree.addDrawables rebuilds
 * the list. Every rebuilt (dirty/full-walk) node
 * recaptured its 9.129 segment with four fresh
 * ArrayLists -- segObjects/segAvatars/segTerrain
 * as subList copies plus a fresh included list --
 * so a full rebuild allocated four list objects
 * (plus backing arrays) per binned node and copied
 * every object reference a second time, on top of
 * the fresh DrawList lists/renderPasses/opaqueOrder
 * (those stay fresh: the renderer may still hold
 * the previous list). walkDirtyNodes also copied
 * the dirty set into a fresh snapshot list.
 * Fix (GC toggle gated, OFF = exact 9.138): segment
 * lists are cleared and refilled in place (same
 * contents, same order; a throw mid-rebuild leaves
 * the node dirty so the next rebuild refills), and
 * the dirty snapshot list is reused.
 *
 * renderFrame audit: per-frame iterators and small
 * objects in the avatar/attachment/animation draw
 * path -- AvatarAnimationList.animate/needAnimate
 * allocated an ImmutableList iterator per avatar
 * per call, DrawableAttachments partition allocated
 * a rigged-list iterator per avatar draw, and
 * TextureAnimState.evaluate allocated a Frame per
 * animated prim per pass. Fix (gated): index loops
 * over the immutable lists (identical order) and a
 * per-thread reusable anim Frame (evaluateInto,
 * identical values; the frame is read only inside
 * the prim draw that evaluated it).
 *
 * cacheScan audit: evictIfNeeded deduped files via
 * a HashSet of getAbsolutePath() strings -- one new
 * String (plus set node) per cached file per pass.
 * Fix (gated): dedupe on the File objects
 * themselves (File.equals is path equality, same
 * dedupe result, no path strings). The snapshot
 * map/long[3] per file and form-count boxing stay:
 * eviction correctness fences own that code and
 * passes are backoff-paced.
 *
 * Counters count real gated reuses/avoids, never
 * evaluations. */
public final class Perf9139 {
    private Perf9139() {
    }

    public static volatile long segListReuse9139;
    public static volatile long segEntriesRefilled9139;
    public static volatile long dirtySnapshotReuse9139;
    public static volatile long animFrameReuse9139;
    public static volatile long avatarIterAvoided9139;
    public static volatile long attachIterAvoided9139;
    public static volatile long cachePathStringsAvoided9139;

    public static long totalAvoided() {
        return segListReuse9139
                + dirtySnapshotReuse9139
                + animFrameReuse9139
                + avatarIterAvoided9139
                + attachIterAvoided9139
                + cachePathStringsAvoided9139;
    }

    public static void resetForTest() {
        segListReuse9139 = 0L;
        segEntriesRefilled9139 = 0L;
        dirtySnapshotReuse9139 = 0L;
        animFrameReuse9139 = 0L;
        avatarIterAvoided9139 = 0L;
        attachIterAvoided9139 = 0L;
        cachePathStringsAvoided9139 = 0L;
    }

    public static String fixSummary() {
        return "alloc9139 enabled=" + Perf9131.gcEnabled()
                + " segListReuse=" + segListReuse9139
                + " segEntriesRefilled="
                + segEntriesRefilled9139
                + " dirtySnapshotReuse="
                + dirtySnapshotReuse9139
                + " animFrameReuse=" + animFrameReuse9139
                + " avatarIterAvoided="
                + avatarIterAvoided9139
                + " attachIterAvoided="
                + attachIterAvoided9139
                + " cachePathStringsAvoided="
                + cachePathStringsAvoided9139
                + " totalAvoided=" + totalAvoided();
    }
}
