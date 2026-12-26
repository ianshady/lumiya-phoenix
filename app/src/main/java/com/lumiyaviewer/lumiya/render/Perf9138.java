package com.lumiyaviewer.lumiya.render;

/* BUILD 9.138: spatialObjects allocation fix
 * counters.
 *
 * Her 9.137-dev widened sampling convicted
 * spatialObjects (SpatialObjectIndex
 * .ObjectsUpdateTask) at ~100.6 KB/unit,
 * ~4.86 MiB/s settled, ~37% of total allocation,
 * with ~47% still uninstrumented. Audit of the
 * task's transitive closure: per non-suppressed
 * entry, handleUpdateObject/handleRemoveObject
 * reach SpatialTreeNode.addEntry/removeEntry,
 * and every such call runs shrinkBoundingBox --
 * same-node addEntry shrinks, removeEntry
 * shrinks, and a changed bbox recurses the
 * shrink up every ancestor. That method was the
 * only per-entry allocator in the closure: a
 * fresh float[6] plus a fresh IdentityHashMap
 * cycle guard (Collections.newSetFromMap) per
 * call, the map's table growing with the node's
 * entry count and re-allocating on every resize
 * -- so a large node's shrink allocated tens of
 * KB, per entry update, per ancestor. Everything
 * else in the closure is allocation-free per
 * entry (bbox update, exemption flags, findNode
 * descent, dirty marking, snapshot lists reused
 * since 9.137) or retained (tree node creation).
 *
 * Fix, gated by the existing GC-reduction toggle
 * (default ON, live; OFF = exact 9.137 shrink):
 * SpatialTreeNode.applyShrink9138 computes the
 * identical union in local floats (no float[6])
 * and bounds the entry walk with a Floyd
 * tortoise-hare distinct-entry count (no
 * IdentityHashMap), preserving the 9.107 cycle
 * guard semantics exactly: each distinct entry
 * accumulates once, the walk stops before the
 * first repeat, children positions fold in the
 * same order, NaN still counts as changed, and
 * copy/markDirty/parent-recurse/treeWalkNeeded
 * keep their order. No shared stamp state, so
 * concurrent shrinks on one node (spatial thread
 * vs PrimCompute attachment moves) stay as safe
 * as the per-call map was.
 *
 * Counters count real gated shrink calls (each
 * one an IdentityHashMap + float[6] actually
 * avoided), entries walked and bbox changes --
 * never evaluations. */
public final class Perf9138 {
    private Perf9138() {
    }

    public static volatile long shrinkAllocAvoided9138;
    public static volatile long shrinkEntries9138;
    public static volatile long shrinkChanged9138;

    public static long totalAvoided() {
        return shrinkAllocAvoided9138;
    }

    public static void resetForTest() {
        shrinkAllocAvoided9138 = 0L;
        shrinkEntries9138 = 0L;
        shrinkChanged9138 = 0L;
    }

    public static String fixSummary() {
        return "alloc9138 enabled=" + Perf9131.gcEnabled()
                + " shrinkAllocAvoided="
                + shrinkAllocAvoided9138
                + " shrinkEntries=" + shrinkEntries9138
                + " shrinkChanged=" + shrinkChanged9138
                + " totalAvoided=" + totalAvoided();
    }
}
