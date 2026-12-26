package com.lumiyaviewer.lumiya.utils;

import java.util.Arrays;

/* BUILD 9.133 allocation hunt: reusable primitive
 * int list. Replaces per-frame ArrayList<Integer>
 * grouping in cross-object instancing, where every
 * candidate index boxed an Integer and every
 * distinct prim allocated a list + backing array
 * that was discarded at frame end. Order is
 * insertion order, exactly as the ArrayList was.
 * Render-thread confined; clear() keeps capacity
 * so pooled instances allocate nothing steady
 * state. */
public final class IntList9133 {
    private int[] data = new int[8];
    private int size;

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    public int get(int i) {
        return this.data[i];
    }

    public void clear() {
        this.size = 0;
    }

    public void add(int v) {
        if (this.size == this.data.length) {
            this.data = Arrays.copyOf(this.data,
                    this.data.length << 1);
        }
        this.data[this.size++] = v;
    }
}
