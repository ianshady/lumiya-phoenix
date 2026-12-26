package com.lumiyaviewer.lumiya.render;

/* BUILD 9.133 allocation hunt counters. Same
 * honesty rule as Perf9131: every counter counts
 * a distinct allocation actually avoided (an entry
 * that would have been a HashSet node + boxed
 * Integer, a GroupKey that was never constructed,
 * a list taken from a pool instead of allocated,
 * a world matrix that needed no new array) --
 * never a consultation. All sites are gated by
 * the existing gl_gc_reduction toggle
 * (Perf9131.gcEnabled, default ON, live); OFF is
 * the exact 9.132 allocation path at gated sites.
 * Session totals; render/network thread writes,
 * dev scan reads. */
public final class Perf9133 {
    private Perf9133() {
    }

    /* Particle visible-ID primitive set (per frame,
     * one entry per draw-list object/avatar). */
    public static volatile long visibleIdFrames;
    public static volatile long visibleIdEntries;

    /* Particle renderer grouping: GroupKey objects
     * never constructed (probe key hit), group
     * lists and range arrays taken from pools. */
    public static volatile long particleKeysAvoided;
    public static volatile long particleListsPooled;
    public static volatile long particleRangesPooled;

    /* Particle sim: reconcile seen-set entries in
     * the primitive set, shuffled order list reused
     * for a non-empty source set. */
    public static volatile long simSeenEntries;
    public static volatile long simOrderReused;

    /* Worn-attachment partition/cav lists reused
     * across draws of the same avatar. */
    public static volatile long attachListsReused;

    /* Cross-object instancing: candidate indices
     * stored primitive (no Integer boxing), group
     * lists pooled, drawn-flag scratch reused. */
    public static volatile long instanceBoxingAvoided;
    public static volatile long instanceListsPooled;
    public static volatile long drawnScratchReused;

    /* Object updates: world matrix recomputed into
     * scratch and found unchanged (zero allocation,
     * was two float[16]) or changed (one retained
     * copy, was two); child visits without a
     * LinkedTreeIterator; LLVector3 parse results
     * written straight into objectCoords. */
    public static volatile long worldMatrixUnchanged;
    public static volatile long worldMatrixChanged;
    public static volatile long treeIteratorsAvoided;
    public static volatile long parseVectorsAvoided;

    /* Environment apply: per-frame lerp/bracket
     * arrays replaced by scratch; applied-key
     * string reused while its parts are unchanged. */
    public static volatile long envScratchFrames;
    public static volatile long envKeyReused;

    public static long totalAvoided() {
        return visibleIdEntries + particleKeysAvoided
                + particleListsPooled
                + particleRangesPooled + simSeenEntries
                + simOrderReused + attachListsReused
                + instanceBoxingAvoided
                + instanceListsPooled
                + drawnScratchReused
                + worldMatrixUnchanged
                + worldMatrixChanged
                + treeIteratorsAvoided
                + parseVectorsAvoided
                + envScratchFrames + envKeyReused;
    }

    public static void resetForTest() {
        visibleIdFrames = 0L;
        visibleIdEntries = 0L;
        particleKeysAvoided = 0L;
        particleListsPooled = 0L;
        particleRangesPooled = 0L;
        simSeenEntries = 0L;
        simOrderReused = 0L;
        attachListsReused = 0L;
        instanceBoxingAvoided = 0L;
        instanceListsPooled = 0L;
        drawnScratchReused = 0L;
        worldMatrixUnchanged = 0L;
        worldMatrixChanged = 0L;
        treeIteratorsAvoided = 0L;
        parseVectorsAvoided = 0L;
        envScratchFrames = 0L;
        envKeyReused = 0L;
    }

    public static String summary() {
        return "alloc9133 enabled=" + Perf9131.gcEnabled()
                + " visibleIdFrames=" + visibleIdFrames
                + " visibleIdEntries=" + visibleIdEntries
                + " particleKeysAvoided="
                + particleKeysAvoided
                + " particleListsPooled="
                + particleListsPooled
                + " particleRangesPooled="
                + particleRangesPooled
                + " simSeenEntries=" + simSeenEntries
                + " simOrderReused=" + simOrderReused
                + " attachListsReused=" + attachListsReused
                + " instanceBoxingAvoided="
                + instanceBoxingAvoided
                + " instanceListsPooled="
                + instanceListsPooled
                + " drawnScratchReused="
                + drawnScratchReused
                + " worldMatrixUnchanged="
                + worldMatrixUnchanged
                + " worldMatrixChanged="
                + worldMatrixChanged
                + " treeIteratorsAvoided="
                + treeIteratorsAvoided
                + " parseVectorsAvoided="
                + parseVectorsAvoided
                + " envScratchFrames=" + envScratchFrames
                + " envKeyReused=" + envKeyReused
                + " totalAvoided=" + totalAvoided();
    }
}
