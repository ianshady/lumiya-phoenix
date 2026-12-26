package com.lumiyaviewer.lumiya.utils;

import java.util.Arrays;

/* BUILD 9.133 allocation hunt: reusable primitive
 * open-addressing int set. Replaces per-frame
 * HashSet<Integer> rebuilds (particle visible IDs,
 * particle-sim seen IDs) where every add allocated
 * a HashMap node plus a boxed Integer and clear()
 * discarded the nodes: at ~2,000 visible objects
 * and 30-50 fps that alone is several MB/s of
 * garbage in a busy scene (9.131 Dacham scan:
 * ~313 GB allocated / 10,080 GCs in ~49 min, heap
 * small, ~12 MB/s settled after the 9.131 scratch
 * sites). Contents semantics are exactly a set of
 * ints: duplicates collapse, 0 and negatives are
 * ordinary members (separate used[] bitmap, no
 * sentinel), clear() keeps capacity. Not thread
 * safe: render-thread confined at both call sites,
 * like the HashSets it replaces. */
public final class IntSet9133 {
    private int[] table;
    private boolean[] used;
    private int size;
    private int mask;

    public IntSet9133() {
        this(64);
    }

    public IntSet9133(int capacityHint) {
        int cap = 16;
        while (cap < capacityHint * 2) {
            cap <<= 1;
        }
        this.table = new int[cap];
        this.used = new boolean[cap];
        this.mask = cap - 1;
    }

    public int size() {
        return this.size;
    }

    public int capacity() {
        return this.table.length;
    }

    public void clear() {
        Arrays.fill(this.used, false);
        this.size = 0;
    }

    private static int hash(int v) {
        int h = v * 0x9E3779B1;
        h ^= h >>> 16;
        return h;
    }

    public boolean contains(int v) {
        int i = hash(v) & this.mask;
        while (this.used[i]) {
            if (this.table[i] == v) {
                return true;
            }
            i = (i + 1) & this.mask;
        }
        return false;
    }

    /* Returns true if the value was newly added. */
    public boolean add(int v) {
        if ((this.size + 1) * 2 > this.table.length) {
            grow();
        }
        int i = hash(v) & this.mask;
        while (this.used[i]) {
            if (this.table[i] == v) {
                return false;
            }
            i = (i + 1) & this.mask;
        }
        this.used[i] = true;
        this.table[i] = v;
        this.size++;
        return true;
    }

    private void grow() {
        int[] oldTable = this.table;
        boolean[] oldUsed = this.used;
        int cap = oldTable.length << 1;
        this.table = new int[cap];
        this.used = new boolean[cap];
        this.mask = cap - 1;
        this.size = 0;
        for (int i = 0; i < oldTable.length; i++) {
            if (oldUsed[i]) {
                add(oldTable[i]);
            }
        }
    }
}
