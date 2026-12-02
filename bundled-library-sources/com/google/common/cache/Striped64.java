package com.google.common.cache;

import com.google.vr.cardboard.VrSettingsProviderContract;
import java.lang.reflect.Field;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.util.Random;
import javax.annotation.CheckForNull;
import sun.misc.Unsafe;

/* JADX INFO: loaded from: classes.dex */
@ElementTypesAreNonnullByDefault
abstract class Striped64 extends Number {
    private static final Unsafe UNSAFE;
    private static final long baseOffset;
    private static final long busyOffset;
    volatile transient long base;
    volatile transient int busy;

    @CheckForNull
    volatile transient Cell[] cells;
    static final ThreadLocal<int[]> threadHashCode = new ThreadLocal<>();
    static final Random rng = new Random();
    static final int NCPU = Runtime.getRuntime().availableProcessors();

    abstract long fn(long currentValue, long newValue);

    static final class Cell {
        private static final Unsafe UNSAFE;
        private static final long valueOffset;
        volatile long p0;
        volatile long p1;
        volatile long p2;
        volatile long p3;
        volatile long p4;
        volatile long p5;
        volatile long p6;
        volatile long q0;
        volatile long q1;
        volatile long q2;
        volatile long q3;
        volatile long q4;
        volatile long q5;
        volatile long q6;
        volatile long value;

        Cell(long x) {
            this.value = x;
        }

        final boolean cas(long cmp, long val) {
            return UNSAFE.compareAndSwapLong(this, valueOffset, cmp, val);
        }

        static {
            try {
                UNSAFE = Striped64.getUnsafe();
                valueOffset = UNSAFE.objectFieldOffset(Cell.class.getDeclaredField(VrSettingsProviderContract.SETTING_VALUE_KEY));
            } catch (Exception e) {
                throw new Error(e);
            }
        }
    }

    static {
        try {
            UNSAFE = getUnsafe();
            baseOffset = UNSAFE.objectFieldOffset(Striped64.class.getDeclaredField("base"));
            busyOffset = UNSAFE.objectFieldOffset(Striped64.class.getDeclaredField("busy"));
        } catch (Exception e) {
            throw new Error(e);
        }
    }

    Striped64() {
    }

    final boolean casBase(long cmp, long val) {
        return UNSAFE.compareAndSwapLong(this, baseOffset, cmp, val);
    }

    final boolean casBusy() {
        return UNSAFE.compareAndSwapInt(this, busyOffset, 0, 1);
    }

    final void retryUpdate(long x, @CheckForNull int[] hc, boolean wasUncontended) {
        int r;
        int[] hc2;
        int i;
        boolean wasUncontended2;
        int n;
        int m;
        int i2 = 0;
        if (hc == null) {
            int[] iArr = new int[1];
            hc2 = iArr;
            threadHashCode.set(iArr);
            int r2 = rng.nextInt();
            int i3 = r2 != 0 ? r2 : 1;
            hc2[0] = i3;
            r = i3;
        } else {
            r = hc[0];
            hc2 = hc;
        }
        int h = r;
        boolean collide = false;
        boolean wasUncontended3 = wasUncontended;
        while (true) {
            Cell[] as = this.cells;
            if (as != null && (n = as.length) > 0) {
                Cell a = as[(n - 1) & h];
                if (a == null) {
                    if (this.busy == 0) {
                        Cell r3 = new Cell(x);
                        if (this.busy == 0 && casBusy()) {
                            boolean created = false;
                            try {
                                Cell[] rs = this.cells;
                                if (rs != null && (m = rs.length) > 0) {
                                    int j = (m - 1) & h;
                                    if (rs[j] == null) {
                                        rs[j] = r3;
                                        created = true;
                                    }
                                }
                                this.busy = i2;
                                if (created) {
                                    return;
                                }
                            } catch (Throwable th) {
                                this.busy = i2;
                                throw th;
                            }
                        }
                    }
                    collide = false;
                    int h2 = (h << 13) ^ h;
                    int h3 = h2 ^ (h2 >>> 17);
                    int h4 = h3 ^ (h3 << 5);
                    hc2[0] = h4;
                    h = h4;
                    wasUncontended2 = wasUncontended3;
                    i = 0;
                } else {
                    if (!wasUncontended3) {
                        wasUncontended3 = true;
                    } else {
                        long v = a.value;
                        boolean wasUncontended4 = wasUncontended3;
                        if (!a.cas(v, fn(v, x))) {
                            if (n >= NCPU || this.cells != as) {
                                collide = false;
                                wasUncontended3 = wasUncontended4;
                            } else if (!collide) {
                                collide = true;
                                wasUncontended3 = wasUncontended4;
                            } else if (this.busy == 0 && casBusy()) {
                                try {
                                    if (this.cells == as) {
                                        Cell[] rs2 = new Cell[n << 1];
                                        for (int i4 = 0; i4 < n; i4++) {
                                            rs2[i4] = as[i4];
                                        }
                                        this.cells = rs2;
                                    }
                                    i2 = 0;
                                    this.busy = 0;
                                    collide = false;
                                    wasUncontended3 = wasUncontended4;
                                } catch (Throwable th2) {
                                    this.busy = 0;
                                    throw th2;
                                }
                            } else {
                                wasUncontended3 = wasUncontended4;
                            }
                        } else {
                            return;
                        }
                    }
                    int h5 = (h << 13) ^ h;
                    int h6 = h5 ^ (h5 >>> 17);
                    int h7 = h6 ^ (h6 << 5);
                    hc2[0] = h7;
                    h = h7;
                    wasUncontended2 = wasUncontended3;
                    i = 0;
                }
            } else {
                if (this.busy != 0 || this.cells != as || !casBusy()) {
                    i = 0;
                    long v2 = this.base;
                    if (casBase(v2, fn(v2, x))) {
                        return;
                    }
                } else {
                    boolean init = false;
                    try {
                        if (this.cells == as) {
                            Cell[] rs3 = new Cell[2];
                            rs3[h & 1] = new Cell(x);
                            this.cells = rs3;
                            init = true;
                        }
                        this.busy = 0;
                        if (!init) {
                            i = 0;
                        } else {
                            return;
                        }
                    } catch (Throwable th3) {
                        this.busy = 0;
                        throw th3;
                    }
                }
                wasUncontended2 = wasUncontended3;
            }
            i2 = i;
            wasUncontended3 = wasUncontended2;
        }
    }

    final void internalReset(long initialValue) {
        Cell[] as = this.cells;
        this.base = initialValue;
        if (as != null) {
            for (Cell a : as) {
                if (a != null) {
                    a.value = initialValue;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Unsafe getUnsafe() {
        try {
            return Unsafe.getUnsafe();
        } catch (SecurityException e) {
            try {
                return (Unsafe) AccessController.doPrivileged(new PrivilegedExceptionAction<Unsafe>() { // from class: com.google.common.cache.Striped64.1
                    @Override // java.security.PrivilegedExceptionAction
                    public Unsafe run() throws Exception {
                        for (Field f : Unsafe.class.getDeclaredFields()) {
                            f.setAccessible(true);
                            Object x = f.get(null);
                            if (Unsafe.class.isInstance(x)) {
                                return (Unsafe) Unsafe.class.cast(x);
                            }
                        }
                        throw new NoSuchFieldError("the Unsafe");
                    }
                });
            } catch (PrivilegedActionException e2) {
                throw new RuntimeException("Could not initialize intrinsics", e2.getCause());
            }
        }
    }
}
