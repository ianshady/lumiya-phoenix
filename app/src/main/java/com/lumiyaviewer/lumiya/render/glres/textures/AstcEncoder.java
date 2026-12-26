package com.lumiyaviewer.lumiya.render.glres.textures;

import com.lumiyaviewer.lumiya.render.Perf9131;
import com.lumiyaviewer.lumiya.render.Perf9135;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * BUILD 9.75: ASTC 6x6 encoder (GL_COMPRESSED_RGBA_ASTC_6x6_KHR,
 * 3.56 bits/texel) for the texture-compression selector.
 *
 * Single partition, single weight plane, CEM 12 (RGBA direct)
 * blocks only. Several weight-grid layouts are tried per block
 * and the one with the lowest decoded error (evaluated with
 * the format's own infill + unquantization rules) is kept.
 * Endpoints come from the block's principal colour axis and
 * are refined by least squares against the quantized weights.
 *
 * The pre-existing render/tex/AstcTranscoder block writer is
 * NOT used: its endpoint packing puts colour bits where the
 * CEM field lives (bits 13..16), so its blocks do not decode
 * as written. This encoder writes the physical layout
 * directly: block mode 0..10, partitions-1 11..12 (=0),
 * CEM 13..16 (=12), colour BISE stream from bit 17 upward,
 * weight BISE stream from bit 127 downward.
 *
 * Same contract as Etc2AlphaEncoder: mip chain + error gate
 * on the base level; a rejected texture must fall back
 * (ETC2, then uncompressed), never upload a bad chain.
 * Sidecar serialization mirrors the ETC2 one with its own
 * magic; the astc6v1 directory is the cache-version lever.
 */
public final class AstcEncoder {

    /** GL_COMPRESSED_RGBA_ASTC_6x6_KHR. */
    public static final int GL_COMPRESSED_RGBA_ASTC_6X6_KHR = 37812;

    public static final int BLOCK = 6;

    private AstcEncoder() {
    }

    /** Encoded byte size of one level (16 bytes per 6x6 block). */
    public static int encodedSize(int width, int height) {
        return ((width + BLOCK - 1) / BLOCK)
                * ((height + BLOCK - 1) / BLOCK) * 16;
    }

    /**
     * Encode the full mip chain of an RGBA8 image. Result is
     * the shared Etc2AlphaEncoder.Result shape (levels,
     * dimensions, error gate verdict) so the upload path and
     * sidecar handling stay common.
     */
    public static Etc2AlphaEncoder.Result encodeMipChain(
            byte[] rgba, int width, int height) {
        int levels = MipmapPolicy.mipLevels(width, height);
        byte[][] out = new byte[levels][];
        int[] widths = new int[levels];
        int[] heights = new int[levels];
        byte[] level = rgba;
        int w = width, h = height;
        double meanAbsError = 0, badFraction = 0;
        for (int l = 0; l < levels; l++) {
            widths[l] = w;
            heights[l] = h;
            double[] err = new double[2];
            out[l] = encodeLevel(level, w, h, l == 0 ? err : null);
            if (l == 0) {
                meanAbsError = err[0];
                badFraction = err[1];
            }
            if (l + 1 < levels) {
                int nw = Math.max(1, w / 2), nh = Math.max(1, h / 2);
                level = Etc2AlphaEncoder.downsample9136(
                        level, w, h, nw, nh, l);
                w = nw;
                h = nh;
            }
        }
        return new Etc2AlphaEncoder.Result(
                out, widths, heights, meanAbsError, badFraction);
    }

    // ---- layouts: {gridW, gridH, weightMax, blockMode} ----
    // Block modes derived from the format's block-mode decode;
    // colour range is whatever the leftover bits give (the
    // decoder derives it, the encoder must match).
    private static final int[][] LAYOUTS = {
        {4, 4, 7, 0x053},
        {5, 5, 3, 0x0E2},
        {6, 6, 3, 0x108},
        {3, 3, 15, 0x3AE},
    };

    private static final int[] COLOR_RANGES = {
        5, 7, 9, 11, 15, 19, 23, 31, 39, 47, 63, 79, 95, 127,
        159, 191, 255
    };

    static int iseBits(int count, int max) {
        int x = max + 1;
        for (int n = 0; n < 9; n++) {
            if (x == (1 << n)) return count * n;
            if (x == (3 << n)) return count * n + (8 * count + 4) / 5;
            if (x == (5 << n)) return count * n + (7 * count + 2) / 3;
        }
        throw new IllegalArgumentException("bad range " + max);
    }

    static int colorRange(int weightBits) {
        int room = 128 - 17 - weightBits;
        int best = -1;
        for (int r : COLOR_RANGES) {
            if (iseBits(8, r) <= room) best = r;
        }
        return best;
    }

    // ---- BISE (bounded integer sequence encoding) ----

    // kind: 0 = plain bits, 1 = trits (5/group), 2 = quints (3/group)
    private static int[] iseParams(int max) {
        int x = max + 1;
        for (int n = 0; n < 9; n++) {
            if (x == (1 << n)) return new int[]{0, n};
            if (x == (3 << n)) return new int[]{1, n};
            if (x == (5 << n)) return new int[]{2, n};
        }
        throw new IllegalArgumentException("bad range " + max);
    }

    private static int bit(int v, int i) {
        return (v >> i) & 1;
    }

    // Trit/quint unpacking, per the format specification.
    static int[] decodeTrits(int t) {
        int t0, t1, t2, t3, t4, c;
        if (((t >> 2) & 7) == 7) {
            c = (((t >> 5) & 7) << 2) | (t & 3);
            t4 = 2;
            t3 = 2;
        } else {
            c = t & 31;
            if (((t >> 5) & 3) == 3) {
                t4 = 2;
                t3 = bit(t, 7);
            } else {
                t4 = bit(t, 7);
                t3 = (t >> 5) & 3;
            }
        }
        if ((c & 3) == 3) {
            t2 = 2;
            t1 = bit(c, 4);
            t0 = (bit(c, 3) << 1) | (bit(c, 2) & (1 - bit(c, 3)));
        } else if (((c >> 2) & 3) == 3) {
            t2 = 2;
            t1 = 2;
            t0 = c & 3;
        } else {
            t2 = bit(c, 4);
            t1 = (c >> 2) & 3;
            t0 = (bit(c, 1) << 1) | (bit(c, 0) & (1 - bit(c, 1)));
        }
        return new int[]{t0, t1, t2, t3, t4};
    }

    static int[] decodeQuints(int q) {
        int q0, q1, q2, c;
        if (((q >> 1) & 3) == 3 && ((q >> 5) & 3) == 0) {
            int nq0 = 1 - bit(q, 0);
            q2 = (bit(q, 0) << 2) | ((bit(q, 4) & nq0) << 1)
                    | (bit(q, 3) & nq0);
            return new int[]{4, 4, q2};
        }
        if (((q >> 1) & 3) == 3) {
            q2 = 4;
            c = (((q >> 3) & 3) << 3) | ((3 - ((q >> 5) & 3)) << 1)
                    | bit(q, 0);
        } else {
            q2 = (q >> 5) & 3;
            c = q & 31;
        }
        if ((c & 7) == 5) {
            q1 = 4;
            q0 = (c >> 3) & 3;
        } else {
            q1 = (c >> 3) & 3;
            q0 = c & 7;
        }
        return new int[]{q0, q1, q2};
    }

    // Smallest packed code per high-part tuple, built once by
    // inverting the decode tables above.
    private static final Map<Integer, Integer> TRIT_ENCODE = new HashMap<>();
    private static final Map<Integer, Integer> QUINT_ENCODE = new HashMap<>();

    static {
        for (int code = 0; code < 256; code++) {
            int[] t = decodeTrits(code);
            int key = t[0] | t[1] << 2 | t[2] << 4 | t[3] << 6 | t[4] << 8;
            if (!TRIT_ENCODE.containsKey(key)) TRIT_ENCODE.put(key, code);
        }
        for (int code = 0; code < 128; code++) {
            int[] t = decodeQuints(code);
            int key = t[0] | t[1] << 3 | t[2] << 6;
            if (!QUINT_ENCODE.containsKey(key)) QUINT_ENCODE.put(key, code);
        }
    }

    private static final int[][] GROUP_SPLIT = {
        {0}, {2, 2, 1, 2, 1}, {3, 2, 2}
    };

    /** Encode values into a bit stream (returned as two longs). */
    static long[] iseEncode(int[] values, int max) {
        int[] params = iseParams(max);
        int kind = params[0], n = params[1];
        int size = kind == 0 ? 1 : kind == 1 ? 5 : 3;
        int[] split = GROUP_SPLIT[kind];
        long lo = 0, hi = 0;
        int pos = 0;
        for (int g = 0; g < values.length; g += size) {
            int[] group = new int[size];
            for (int j = 0; j < size; j++) {
                group[j] = g + j < values.length ? values[g + j] : 0;
            }
            int code = 0;
            if (kind == 1) {
                int key = 0;
                for (int j = 0; j < 5; j++) {
                    key |= (group[j] >> n) << (2 * j);
                }
                code = TRIT_ENCODE.get(key);
            } else if (kind == 2) {
                int key = 0;
                for (int j = 0; j < 3; j++) {
                    key |= (group[j] >> n) << (3 * j);
                }
                code = QUINT_ENCODE.get(key);
            }
            int used = 0;
            for (int j = 0; j < size; j++) {
                int low = n == 0 ? 0 : group[j] & ((1 << n) - 1);
                lo = putBits(lo, hi, pos, low, n)[0];
                hi = putBits(lo, hi, pos, low, n)[1];
                pos += n;
                int s = split[j];
                int chunk = s == 0 ? 0 : (code >> used) & ((1 << s) - 1);
                long[] r = putBits(lo, hi, pos, chunk, s);
                lo = r[0];
                hi = r[1];
                pos += s;
                used += s;
            }
        }
        return new long[]{lo, hi};
    }

    private static long[] putBits(long lo, long hi, int pos, int v, int bits) {
        if (bits == 0) return new long[]{lo, hi};
        if (pos < 64) {
            lo |= ((long) v) << pos;
            if (pos + bits > 64) hi |= ((long) v) >>> (64 - pos);
        } else {
            hi |= ((long) v) << (pos - 64);
        }
        return new long[]{lo, hi};
    }

    // ---- unquantization (decoder rules, for error evaluation) ----

    private static int replicate(int value, int n, int width) {
        int out = 0, filled = 0;
        while (filled < width) {
            out = (out << n) | value;
            filled += n;
        }
        return out >> (filled - width);
    }

    // max -> {pattern (bit8..bit0, letters = low bits a..), C}
    private static final Map<Integer, Object[]> COLOR_TQ = new HashMap<>();
    private static final Map<Integer, Object[]> WEIGHT_TQ = new HashMap<>();

    static {
        COLOR_TQ.put(5, new Object[]{"000000000", 204});
        COLOR_TQ.put(9, new Object[]{"000000000", 113});
        COLOR_TQ.put(11, new Object[]{"b000b0bb0", 93});
        COLOR_TQ.put(19, new Object[]{"b0000bb00", 54});
        COLOR_TQ.put(23, new Object[]{"cb000cbcb", 44});
        COLOR_TQ.put(39, new Object[]{"cb0000cbc", 26});
        COLOR_TQ.put(47, new Object[]{"dcb000dcb", 22});
        COLOR_TQ.put(79, new Object[]{"dcb0000dc", 13});
        COLOR_TQ.put(95, new Object[]{"edcb000ed", 11});
        COLOR_TQ.put(159, new Object[]{"edcb0000e", 6});
        COLOR_TQ.put(191, new Object[]{"fedcb000f", 5});
        WEIGHT_TQ.put(5, new Object[]{"0000000", 50});
        WEIGHT_TQ.put(9, new Object[]{"0000000", 28});
        WEIGHT_TQ.put(11, new Object[]{"b000b0b", 23});
        WEIGHT_TQ.put(19, new Object[]{"b0000b0", 13});
        WEIGHT_TQ.put(23, new Object[]{"cb000cb", 11});
    }

    private static int patternValue(String pattern, int low) {
        int v = 0;
        for (int i = 0; i < pattern.length(); i++) {
            char ch = pattern.charAt(i);
            v = (v << 1) | (ch == '0' ? 0 : bit(low, ch - 'a'));
        }
        return v;
    }

    static int unquantColor(int value, int max) {
        int[] params = iseParams(max);
        if (params[0] == 0) return replicate(value, params[1], 8);
        int d = value >> params[1];
        int low = value & ((1 << params[1]) - 1);
        int a = (low & 1) != 0 ? 0x1FF : 0;
        Object[] tq = COLOR_TQ.get(max);
        int t = (d * (Integer) tq[1] + patternValue((String) tq[0], low)) ^ a;
        return (a & 0x80) | (t >> 2);
    }

    static int unquantWeight(int value, int max) {
        int[] params = iseParams(max);
        int t;
        if (params[0] == 0) {
            t = replicate(value, params[1], 6);
        } else if (max == 2) {
            t = new int[]{0, 32, 63}[value];
        } else if (max == 4) {
            t = new int[]{0, 16, 32, 47, 63}[value];
        } else {
            int d = value >> params[1];
            int low = value & ((1 << params[1]) - 1);
            int a = (low & 1) != 0 ? 0x7F : 0;
            Object[] tq = WEIGHT_TQ.get(max);
            t = (d * (Integer) tq[1] + patternValue((String) tq[0], low)) ^ a;
            t = (a & 0x20) | (t >> 2);
        }
        return t > 32 ? t + 1 : t;
    }

    // Nearest raw value for a target, per range (cached tables).
    private static final Map<Integer, int[]> COLOR_QUANT = new HashMap<>();
    private static final Map<Integer, int[]> WEIGHT_QUANT = new HashMap<>();

    private static int quantizeColor(int target, int max) {
        int[] table;
        synchronized (COLOR_QUANT) {
            table = COLOR_QUANT.get(max);
            if (table == null) {
                table = new int[256];
                for (int t = 0; t < 256; t++) {
                    int best = 0, bestErr = Integer.MAX_VALUE;
                    for (int v = 0; v <= max; v++) {
                        int e = Math.abs(unquantColor(v, max) - t);
                        if (e < bestErr) {
                            bestErr = e;
                            best = v;
                        }
                    }
                    table[t] = best;
                }
                COLOR_QUANT.put(max, table);
            }
        }
        return table[Math.max(0, Math.min(255, target))];
    }

    private static int quantizeWeight(double target01, int max) {
        int[] table;
        synchronized (WEIGHT_QUANT) {
            table = WEIGHT_QUANT.get(max);
            if (table == null) {
                table = new int[65];
                for (int t = 0; t <= 64; t++) {
                    int best = 0, bestErr = Integer.MAX_VALUE;
                    for (int v = 0; v <= max; v++) {
                        int e = Math.abs(unquantWeight(v, max) - t);
                        if (e < bestErr) {
                            bestErr = e;
                            best = v;
                        }
                    }
                    table[t] = best;
                }
                WEIGHT_QUANT.put(max, table);
            }
        }
        int t = (int) Math.round(target01 * 64.0);
        return table[Math.max(0, Math.min(64, t))];
    }

    // ---- block encode ----

    /* BUILD 9.135: ThreadLocal encode workspace. The
     * 9.134 encoder allocated ~20 scratch arrays per
     * 6x6 block (decoded/mean/cov/proj/weights/
     * endpoints/ISE streams) plus a synchronised
     * HashMap lookup with boxing per quantised
     * weight -- tens of MB of short-lived allocation
     * per 512x512 mip chain on the encode worker, a
     * convicted MB/s-class carrier in the 9.134-dev
     * allocation scans. Gated by gl_gc_reduction:
     * ON reuses this workspace, OFF passes null and
     * every site allocates exactly as 9.134. Output
     * bytes are identical either way (rig-proven:
     * Build9135SeamsTest + allocated-bytes harness).
     * Encode runs on one worker thread; ThreadLocal
     * keeps any other caller safe too. */
    private static final class Workspace {
        final int[] decoded = new int[BLOCK * BLOCK * 4];
        final double[] mean = new double[4];
        final double[][] cov = new double[4][4];
        final double[] d = new double[4];
        final double[] axis = new double[4];
        final double[] next = new double[4];
        final double[] proj = new double[BLOCK * BLOCK];
        final double[] e0 = new double[4];
        final double[] e1 = new double[4];
        final double[] le0 = new double[4];
        final double[] le1 = new double[4];
        final double[] solved0 = new double[4];
        final double[] solved1 = new double[4];
        final double[] b0 = new double[4];
        final double[] b1 = new double[4];
        final int[] qe0 = new int[4];
        final int[] qe1 = new int[4];
        final int[] de0 = new int[4];
        final int[] de1 = new int[4];
        final int[] rawWeights = new int[BLOCK * BLOCK];
        final int[] grid = new int[BLOCK * BLOCK];
        final int[] weights = new int[BLOCK * BLOCK];
        final int[] decodedBlock = new int[BLOCK * BLOCK * 4];
        final int[] bestDecoded = new int[BLOCK * BLOCK * 4];
        final int[] bestQe0 = new int[4];
        final int[] bestQe1 = new int[4];
        final int[] bestRaw = new int[BLOCK * BLOCK];
        int bestRawLen;
        int bestCmax;
        int bestWmax;
        int bestMode;
        final int[] colors = new int[8];
        final int[] group = new int[5];
        final long[] cStream = new long[2];
        final long[] wStream = new long[2];
        final long[] putResult = new long[2];
        final int[][] colorQuant = new int[256][];
        final int[][] weightQuant = new int[256][];
        final Object[][] colorTq = new Object[256][];
        final Object[][] weightTq = new Object[256][];
    }

    private static final ThreadLocal<Workspace> WORKSPACE =
            new ThreadLocal<Workspace>() {
                @Override protected Workspace initialValue() {
                    return new Workspace();
                }
            };

    private static Workspace workspace9135() {
        return Perf9131.gcEnabled() ? WORKSPACE.get() : null;
    }

    private static int quantizeColor9135(int target, int max,
                                         Workspace ws) {
        if (ws == null) return quantizeColor(target, max);
        int[] table = ws.colorQuant[max];
        if (table == null) {
            table = new int[256];
            for (int t = 0; t < 256; t++) {
                int best = 0, bestErr = Integer.MAX_VALUE;
                for (int v = 0; v <= max; v++) {
                    int e = Math.abs(unquantColor(v, max) - t);
                    if (e < bestErr) {
                        bestErr = e;
                        best = v;
                    }
                }
                table[t] = best;
            }
            ws.colorQuant[max] = table;
        }
        return table[Math.max(0, Math.min(255, target))];
    }

    private static int quantizeWeight9135(double target01, int max,
                                          Workspace ws) {
        if (ws == null) return quantizeWeight(target01, max);
        int[] table = ws.weightQuant[max];
        if (table == null) {
            table = new int[65];
            for (int t = 0; t <= 64; t++) {
                int best = 0, bestErr = Integer.MAX_VALUE;
                for (int v = 0; v <= max; v++) {
                    int e = Math.abs(unquantWeight(v, max) - t);
                    if (e < bestErr) {
                        bestErr = e;
                        best = v;
                    }
                }
                table[t] = best;
            }
            ws.weightQuant[max] = table;
        }
        int t = (int) Math.round(target01 * 64.0);
        return table[Math.max(0, Math.min(64, t))];
    }

    /* iseParams without the int[2]: kind in high
     * byte, n in low byte; same scan order. */
    private static int iseParams9135(int max) {
        int x = max + 1;
        for (int n = 0; n < 9; n++) {
            if (x == (1 << n)) return n;
            if (x == (3 << n)) return 256 + n;
            if (x == (5 << n)) return 512 + n;
        }
        throw new IllegalArgumentException("bad range " + max);
    }

    private static int unquantColor9135(int value, int max,
                                        Workspace ws) {
        if (ws == null) return unquantColor(value, max);
        int params = iseParams9135(max);
        int kind = params >> 8, n = params & 255;
        if (kind == 0) return replicate(value, n, 8);
        int d = value >> n;
        int low = value & ((1 << n) - 1);
        int a = (low & 1) != 0 ? 0x1FF : 0;
        Object[] tq = ws.colorTq[max];
        if (tq == null) {
            tq = COLOR_TQ.get(max);
            ws.colorTq[max] = tq;
        }
        int t = (d * (Integer) tq[1]
                + patternValue((String) tq[0], low)) ^ a;
        return (a & 0x80) | (t >> 2);
    }

    private static int unquantWeight9135(int value, int max,
                                         Workspace ws) {
        if (ws == null) return unquantWeight(value, max);
        int params = iseParams9135(max);
        int kind = params >> 8, n = params & 255;
        int t;
        if (kind == 0) {
            t = replicate(value, n, 6);
        } else if (max == 2) {
            t = value == 0 ? 0 : value == 1 ? 32 : 63;
        } else if (max == 4) {
            t = value == 0 ? 0 : value == 1 ? 16
                    : value == 2 ? 32 : value == 3 ? 47 : 63;
        } else {
            int d = value >> n;
            int low = value & ((1 << n) - 1);
            int a = (low & 1) != 0 ? 0x7F : 0;
            Object[] tq = ws.weightTq[max];
            if (tq == null) {
                tq = WEIGHT_TQ.get(max);
                ws.weightTq[max] = tq;
            }
            t = (d * (Integer) tq[1]
                    + patternValue((String) tq[0], low)) ^ a;
            t = (a & 0x20) | (t >> 2);
        }
        return t > 32 ? t + 1 : t;
    }

    /* iseEncode into caller streams; identical bit
     * placement, no group/stream/putBits arrays. */
    private static void iseEncode9135(int[] values, int len,
                                      int max, Workspace ws,
                                      long[] streamOut) {
        int params = iseParams9135(max);
        int kind = params >> 8, n = params & 255;
        int size = kind == 0 ? 1 : kind == 1 ? 5 : 3;
        int[] split = GROUP_SPLIT[kind];
        long lo = 0, hi = 0;
        int pos = 0;
        int[] group = ws.group;
        for (int g = 0; g < len; g += size) {
            for (int j = 0; j < size; j++) {
                group[j] = g + j < len ? values[g + j] : 0;
            }
            int code = 0;
            if (kind == 1) {
                int key = 0;
                for (int j = 0; j < 5; j++) {
                    key |= (group[j] >> n) << (2 * j);
                }
                code = TRIT_ENCODE.get(key);
            } else if (kind == 2) {
                int key = 0;
                for (int j = 0; j < 3; j++) {
                    key |= (group[j] >> n) << (3 * j);
                }
                code = QUINT_ENCODE.get(key);
            }
            int used = 0;
            for (int j = 0; j < size; j++) {
                int low = n == 0 ? 0 : group[j] & ((1 << n) - 1);
                long[] r = putBits9135(lo, hi, pos, low, n, ws);
                lo = r[0];
                hi = r[1];
                pos += n;
                int s = split[j];
                int chunk = s == 0 ? 0
                        : (code >> used) & ((1 << s) - 1);
                r = putBits9135(lo, hi, pos, chunk, s, ws);
                lo = r[0];
                hi = r[1];
                pos += s;
                used += s;
            }
        }
        streamOut[0] = lo;
        streamOut[1] = hi;
    }

    private static long[] putBits9135(long lo, long hi, int pos,
                                      int v, int bits,
                                      Workspace ws) {
        if (bits != 0) {
            if (pos < 64) {
                lo |= ((long) v) << pos;
                if (pos + bits > 64) {
                    hi |= ((long) v) >>> (64 - pos);
                }
            } else {
                hi |= ((long) v) << (pos - 64);
            }
        }
        ws.putResult[0] = lo;
        ws.putResult[1] = hi;
        return ws.putResult;
    }

    private static void packBlock9135(int blockMode, int[] qe0,
                                      int[] qe1, int cmax,
                                      int[] rawWeights, int rawLen,
                                      int wmax, Workspace ws,
                                      byte[] out, int off) {
        int[] colors = ws.colors;
        colors[0] = qe0[0];
        colors[1] = qe1[0];
        colors[2] = qe0[1];
        colors[3] = qe1[1];
        colors[4] = qe0[2];
        colors[5] = qe1[2];
        colors[6] = qe0[3];
        colors[7] = qe1[3];
        iseEncode9135(colors, 8, cmax, ws, ws.cStream);
        iseEncode9135(rawWeights, rawLen, wmax, ws, ws.wStream);
        int wbits = iseBits(rawLen, wmax);
        long lo = blockMode | (12L << 13);
        long hi = 0;
        lo |= ws.cStream[0] << 17;
        hi |= (ws.cStream[0] >>> 47) | (ws.cStream[1] << 17);
        for (int k = 0; k < wbits; k++) {
            long bit = k < 64
                    ? (ws.wStream[0] >>> k) & 1
                    : (ws.wStream[1] >>> (k - 64)) & 1;
            if (bit != 0) {
                int pos = 127 - k;
                if (pos < 64) lo |= 1L << pos;
                else hi |= 1L << (pos - 64);
            }
        }
        for (int i = 0; i < 8; i++) {
            out[off + i] = (byte) (lo >>> (8 * i));
            out[off + 8 + i] = (byte) (hi >>> (8 * i));
        }
    }


    private static byte[] encodeLevel(byte[] rgba, int w, int h,
                                      double[] errOut) {
        byte[] out = new byte[encodedSize(w, h)];
        int blocksX = (w + BLOCK - 1) / BLOCK;
        int blocksY = (h + BLOCK - 1) / BLOCK;
        int[] px = new int[BLOCK * BLOCK * 4];
        Workspace ws = workspace9135();
        double errSum = 0;
        int bad = 0;
        for (int by = 0; by < blocksY; by++) {
            for (int bx = 0; bx < blocksX; bx++) {
                for (int y = 0; y < BLOCK; y++) {
                    int sy = Math.min(by * BLOCK + y, h - 1);
                    for (int x = 0; x < BLOCK; x++) {
                        int sx = Math.min(bx * BLOCK + x, w - 1);
                        int so = (sy * w + sx) * 4;
                        int i = (y * BLOCK + x) * 4;
                        px[i] = rgba[so] & 255;
                        px[i + 1] = rgba[so + 1] & 255;
                        px[i + 2] = rgba[so + 2] & 255;
                        px[i + 3] = rgba[so + 3] & 255;
                    }
                }
                int[] decoded = ws != null ? ws.decoded
                        : new int[BLOCK * BLOCK * 4];
                encodeBlock(px, out, (by * blocksX + bx) * 16,
                        decoded, ws);
                if (ws != null) {
                    Perf9135.astcBlocksReused++;
                }
                if (errOut != null) {
                    for (int y = 0; y < BLOCK; y++) {
                        int sy = by * BLOCK + y;
                        if (sy >= h) break;
                        for (int x = 0; x < BLOCK; x++) {
                            int sx = bx * BLOCK + x;
                            if (sx >= w) break;
                            int i = (y * BLOCK + x) * 4;
                            double aErr = Math.abs(px[i + 3] - decoded[i + 3]);
                            double aW = px[i + 3] / 255.0;
                            double rgbErr = (Math.abs(px[i] - decoded[i])
                                    + Math.abs(px[i + 1] - decoded[i + 1])
                                    + Math.abs(px[i + 2] - decoded[i + 2]))
                                    / 3.0;
                            double visible = (aErr + aW * rgbErr) / 2.0;
                            errSum += visible;
                            if (visible > Etc2AlphaEncoder.BAD_TEXEL_ERROR) {
                                bad++;
                            }
                        }
                    }
                }
            }
        }
        if (errOut != null) {
            errOut[0] = errSum / (w * h);
            errOut[1] = (double) bad / (w * h);
        }
        return out;
    }

    /** Weight infill: grid weight (0..64) at texel (s,t). */
    static int infill(int[] grid, int n, int m, int s, int t) {
        int ds = (1024 + BLOCK / 2) / (BLOCK - 1);
        int gs = (ds * s * (n - 1) + 32) >> 6;
        int gt = (ds * t * (m - 1) + 32) >> 6;
        int js = gs >> 4, fs = gs & 15, jt = gt >> 4, ft = gt & 15;
        int v0 = js + jt * n;
        int w11 = (fs * ft + 8) >> 4;
        int w10 = ft - w11, w01 = fs - w11;
        int w00 = 16 - fs - ft + w11;
        return (at(grid, v0) * w00 + at(grid, v0 + 1) * w01
                + at(grid, v0 + n) * w10 + at(grid, v0 + n + 1) * w11
                + 8) >> 4;
    }

    private static int at(int[] grid, int k) {
        return k < grid.length ? grid[k] : 0;
    }

    private static void encodeBlock(int[] px, byte[] out, int off,
                                    int[] decodedOut,
                                    Workspace ws) {
        // Principal axis of the RGBA cloud (alpha included so
        // alpha edges get endpoint range too).
        double[] mean = ws != null ? ws.mean : new double[4];
        if (ws != null) Arrays.fill(mean, 0);
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            for (int c = 0; c < 4; c++) mean[c] += px[i * 4 + c];
        }
        for (int c = 0; c < 4; c++) mean[c] /= (BLOCK * BLOCK);
        double[][] cov = ws != null ? ws.cov : new double[4][4];
        if (ws != null) {
            for (double[] row : cov) Arrays.fill(row, 0);
        }
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            double[] d = ws != null ? ws.d : new double[4];
            for (int c = 0; c < 4; c++) d[c] = px[i * 4 + c] - mean[c];
            for (int a = 0; a < 4; a++) {
                for (int b = 0; b < 4; b++) cov[a][b] += d[a] * d[b];
            }
        }
        double[] axis = ws != null ? ws.axis
                : new double[]{1, 1, 1, 0};
        if (ws != null) {
            axis[0] = 1;
            axis[1] = 1;
            axis[2] = 1;
            axis[3] = 0;
        }
        for (int iter = 0; iter < 24; iter++) {
            double[] next = ws != null ? ws.next : new double[4];
            if (ws != null) Arrays.fill(next, 0);
            for (int a = 0; a < 4; a++) {
                for (int b = 0; b < 4; b++) next[a] += cov[a][b] * axis[b];
            }
            double len = 0;
            for (int c = 0; c < 4; c++) len += next[c] * next[c];
            len = Math.sqrt(len);
            if (len < 1e-9) {
                if (ws != null) {
                    axis[0] = 1;
                    axis[1] = 0;
                    axis[2] = 0;
                    axis[3] = 0;
                } else {
                    axis = new double[]{1, 0, 0, 0};
                }
                break;
            }
            for (int c = 0; c < 4; c++) axis[c] = next[c] / len;
        }
        double tMin = Double.MAX_VALUE, tMax = -Double.MAX_VALUE;
        double[] proj = ws != null ? ws.proj
                : new double[BLOCK * BLOCK];
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            double t = 0;
            for (int c = 0; c < 4; c++) {
                t += (px[i * 4 + c] - mean[c]) * axis[c];
            }
            proj[i] = t;
            tMin = Math.min(tMin, t);
            tMax = Math.max(tMax, t);
        }
        double[] e0 = ws != null ? ws.e0 : new double[4];
        double[] e1 = ws != null ? ws.e1 : new double[4];
        for (int c = 0; c < 4; c++) {
            e0[c] = mean[c] + axis[c] * tMin;
            e1[c] = mean[c] + axis[c] * tMax;
        }
        // Decoder swaps + blue-contracts when sum(E1) < sum(E0)
        // over RGB; keep the uncontracted order by construction.
        if (e1[0] + e1[1] + e1[2] < e0[0] + e0[1] + e0[2]) {
            double[] tmp = e0;
            e0 = e1;
            e1 = tmp;
            double tt = tMin;
            tMin = -tMax;
            tMax = -tt;
            for (int i = 0; i < proj.length; i++) proj[i] = -proj[i];
        }
        double range = Math.max(1e-9, tMax - tMin);

        byte[] bestBlock = null;
        int[] bestDecoded = null;
        double bestErr = Double.MAX_VALUE;
        for (int[] layout : LAYOUTS) {
            int n = layout[0], m = layout[1], wmax = layout[2];
            int cmax = colorRange(iseBits(n * m, wmax));
            if (cmax < 0) continue;
            double[] le0;
            double[] le1;
            if (ws != null) {
                le0 = ws.le0;
                le1 = ws.le1;
                System.arraycopy(e0, 0, le0, 0, 4);
                System.arraycopy(e1, 0, le1, 0, 4);
            } else {
                le0 = e0.clone();
                le1 = e1.clone();
            }
            int[] rawWeights = null;
            int[] qe0 = null, qe1 = null;
            int[] decoded = null;
            double err = Double.MAX_VALUE;
            for (int refine = 0; refine < 2; refine++) {
                if (ws != null) {
                    qe0 = ws.qe0;
                    qe1 = ws.qe1;
                    quantizeEndpoint9135(le0, cmax, qe0, ws);
                    quantizeEndpoint9135(le1, cmax, qe1, ws);
                } else {
                    qe0 = quantizeEndpoint(le0, cmax);
                    qe1 = quantizeEndpoint(le1, cmax);
                }
                int[] de0;
                int[] de1;
                if (ws != null) {
                    de0 = ws.de0;
                    de1 = ws.de1;
                    unquantEndpoint9135(qe0, cmax, de0, ws);
                    unquantEndpoint9135(qe1, cmax, de1, ws);
                } else {
                    de0 = unquantEndpoint(qe0, cmax);
                    de1 = unquantEndpoint(qe1, cmax);
                }
                rawWeights = ws != null ? ws.rawWeights
                        : new int[n * m];
                for (int gy = 0; gy < m; gy++) {
                    for (int gx = 0; gx < n; gx++) {
                        double fx = n == 1 ? 0 : gx * (BLOCK - 1.0) / (n - 1);
                        double fy = m == 1 ? 0 : gy * (BLOCK - 1.0) / (m - 1);
                        double t = sampleProj(proj, fx, fy);
                        rawWeights[gy * n + gx] =
                                quantizeWeight9135(
                                        (t - tMin) / range, wmax, ws);
                    }
                }
                if (ws != null) {
                    decoded = ws.decodedBlock;
                    decodeBlock9135(de0, de1, rawWeights, n, m,
                            wmax, ws, decoded);
                } else {
                    decoded = decodeBlock(de0, de1, rawWeights,
                            n, m, wmax);
                }
                err = blockError(px, decoded);
                if (refine == 1) break;
                // Least-squares endpoint refinement against the
                // decoded per-texel weights.
                if (ws != null) {
                    decodedWeights9135(rawWeights, n, m, wmax, ws);
                    if (!solveEndpoints9135(px, ws.weights, ws)) {
                        break;
                    }
                    if (ws.solved1[0] + ws.solved1[1]
                            + ws.solved1[2]
                            < ws.solved0[0] + ws.solved0[1]
                            + ws.solved0[2]) {
                        break;
                    }
                    System.arraycopy(ws.solved0, 0, le0, 0, 4);
                    System.arraycopy(ws.solved1, 0, le1, 0, 4);
                } else {
                    double[][] solved = solveEndpoints(px,
                            decodedWeights(rawWeights, n, m, wmax));
                    if (solved == null) break;
                    if (solved[1][0] + solved[1][1] + solved[1][2]
                            < solved[0][0] + solved[0][1]
                            + solved[0][2]) {
                        break;
                    }
                    le0 = solved[0];
                    le1 = solved[1];
                }
            }
            if (err < bestErr) {
                bestErr = err;
                if (ws != null) {
                    System.arraycopy(decoded, 0, ws.bestDecoded,
                            0, decoded.length);
                    System.arraycopy(qe0, 0, ws.bestQe0, 0, 4);
                    System.arraycopy(qe1, 0, ws.bestQe1, 0, 4);
                    System.arraycopy(rawWeights, 0, ws.bestRaw,
                            0, n * m);
                    ws.bestRawLen = n * m;
                    ws.bestCmax = cmax;
                    ws.bestWmax = wmax;
                    ws.bestMode = layout[3];
                } else {
                    bestDecoded = decoded;
                    bestBlock = packBlock(layout[3], qe0, qe1, cmax,
                            rawWeights, wmax);
                }
            }
        }
        if (ws != null) {
            packBlock9135(ws.bestMode, ws.bestQe0, ws.bestQe1,
                    ws.bestCmax, ws.bestRaw, ws.bestRawLen,
                    ws.bestWmax, ws, out, off);
            System.arraycopy(ws.bestDecoded, 0, decodedOut, 0,
                    decodedOut.length);
        } else {
            System.arraycopy(bestBlock, 0, out, off, 16);
            System.arraycopy(bestDecoded, 0, decodedOut, 0,
                    decodedOut.length);
        }
    }

    private static double sampleProj(double[] proj, double fx, double fy) {
        int x0 = (int) Math.floor(fx), y0 = (int) Math.floor(fy);
        int x1 = Math.min(x0 + 1, BLOCK - 1), y1 = Math.min(y0 + 1, BLOCK - 1);
        double tx = fx - x0, ty = fy - y0;
        double top = proj[y0 * BLOCK + x0] * (1 - tx)
                + proj[y0 * BLOCK + x1] * tx;
        double bot = proj[y1 * BLOCK + x0] * (1 - tx)
                + proj[y1 * BLOCK + x1] * tx;
        return top * (1 - ty) + bot * ty;
    }

    private static int[] quantizeEndpoint(double[] e, int cmax) {
        int[] q = new int[4];
        for (int c = 0; c < 4; c++) {
            q[c] = quantizeColor((int) Math.round(e[c]), cmax);
        }
        return q;
    }

    private static int[] unquantEndpoint(int[] q, int cmax) {
        int[] e = new int[4];
        for (int c = 0; c < 4; c++) e[c] = unquantColor(q[c], cmax);
        return e;
    }

    private static int[] decodedWeights(int[] rawWeights, int n, int m,
                                        int wmax) {
        int[] grid = new int[rawWeights.length];
        for (int i = 0; i < grid.length; i++) {
            grid[i] = unquantWeight(rawWeights[i], wmax);
        }
        int[] w = new int[BLOCK * BLOCK];
        for (int y = 0; y < BLOCK; y++) {
            for (int x = 0; x < BLOCK; x++) {
                w[y * BLOCK + x] = infill(grid, n, m, x, y);
            }
        }
        return w;
    }

    private static int[] decodeBlock(int[] e0, int[] e1, int[] rawWeights,
                                     int n, int m, int wmax) {
        int[] w = decodedWeights(rawWeights, n, m, wmax);
        int[] out = new int[BLOCK * BLOCK * 4];
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            int iw = w[i];
            for (int c = 0; c < 4; c++) {
                int c0 = (e0[c] << 8) | e0[c];
                int c1 = (e1[c] << 8) | e1[c];
                int v = (c0 * (64 - iw) + c1 * iw + 32) >> 6;
                out[i * 4 + c] = Math.max(0, Math.min(255, (v + 128) >> 8));
            }
        }
        return out;
    }

    private static double blockError(int[] px, int[] decoded) {
        double err = 0;
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            double aW = px[i * 4 + 3] / 255.0;
            for (int c = 0; c < 3; c++) {
                double d = px[i * 4 + c] - decoded[i * 4 + c];
                err += aW * d * d;
            }
            double da = px[i * 4 + 3] - decoded[i * 4 + 3];
            err += 2.0 * da * da;
        }
        return err;
    }

    private static double[][] solveEndpoints(int[] px, int[] weights) {
        double s00 = 0, s01 = 0, s11 = 0;
        double[] b0 = new double[4], b1 = new double[4];
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            double w = weights[i] / 64.0;
            double u = 1.0 - w;
            s00 += u * u;
            s01 += u * w;
            s11 += w * w;
            for (int c = 0; c < 4; c++) {
                b0[c] += u * px[i * 4 + c];
                b1[c] += w * px[i * 4 + c];
            }
        }
        double det = s00 * s11 - s01 * s01;
        if (Math.abs(det) < 1e-9) return null;
        double[][] out = new double[2][4];
        for (int c = 0; c < 4; c++) {
            out[0][c] = clamp((b0[c] * s11 - b1[c] * s01) / det);
            out[1][c] = clamp((b1[c] * s00 - b0[c] * s01) / det);
        }
        return out;
    }


    /* BUILD 9.135 workspace twins of the helpers
     * above: identical arithmetic, caller scratch. */
    private static void quantizeEndpoint9135(double[] e, int cmax,
                                             int[] q,
                                             Workspace ws) {
        for (int c = 0; c < 4; c++) {
            q[c] = quantizeColor9135(
                    (int) Math.round(e[c]), cmax, ws);
        }
    }

    private static void unquantEndpoint9135(int[] q, int cmax,
                                            int[] e,
                                            Workspace ws) {
        for (int c = 0; c < 4; c++) {
            e[c] = unquantColor9135(q[c], cmax, ws);
        }
    }

    private static void decodedWeights9135(int[] rawWeights,
                                           int n, int m,
                                           int wmax,
                                           Workspace ws) {
        int[] grid = ws.grid;
        for (int i = 0; i < n * m; i++) {
            grid[i] = unquantWeight9135(rawWeights[i], wmax, ws);
        }
        /* infill reads grid[k] for k up to the grid
         * length and treats out-of-range as 0 (at());
         * the workspace grid is full-size, so zero the
         * tail the old exact-size array left absent. */
        Arrays.fill(grid, n * m, grid.length, 0);
        int[] w = ws.weights;
        for (int y = 0; y < BLOCK; y++) {
            for (int x = 0; x < BLOCK; x++) {
                w[y * BLOCK + x] = infill(grid, n, m, x, y);
            }
        }
    }

    private static void decodeBlock9135(int[] e0, int[] e1,
                                        int[] rawWeights,
                                        int n, int m, int wmax,
                                        Workspace ws,
                                        int[] out) {
        decodedWeights9135(rawWeights, n, m, wmax, ws);
        int[] w = ws.weights;
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            int iw = w[i];
            for (int c = 0; c < 4; c++) {
                int c0 = (e0[c] << 8) | e0[c];
                int c1 = (e1[c] << 8) | e1[c];
                int v = (c0 * (64 - iw) + c1 * iw + 32) >> 6;
                out[i * 4 + c] = Math.max(0,
                        Math.min(255, (v + 128) >> 8));
            }
        }
    }

    private static boolean solveEndpoints9135(int[] px,
                                              int[] weights,
                                              Workspace ws) {
        double s00 = 0, s01 = 0, s11 = 0;
        double[] b0 = ws.b0, b1 = ws.b1;
        Arrays.fill(b0, 0);
        Arrays.fill(b1, 0);
        for (int i = 0; i < BLOCK * BLOCK; i++) {
            double w = weights[i] / 64.0;
            double u = 1.0 - w;
            s00 += u * u;
            s01 += u * w;
            s11 += w * w;
            for (int c = 0; c < 4; c++) {
                b0[c] += u * px[i * 4 + c];
                b1[c] += w * px[i * 4 + c];
            }
        }
        double det = s00 * s11 - s01 * s01;
        if (Math.abs(det) < 1e-9) return false;
        for (int c = 0; c < 4; c++) {
            ws.solved0[c] = clamp((b0[c] * s11 - b1[c] * s01) / det);
            ws.solved1[c] = clamp((b1[c] * s00 - b0[c] * s01) / det);
        }
        return true;
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(255, v));
    }

    static byte[] packBlock(int blockMode, int[] qe0, int[] qe1, int cmax,
                            int[] rawWeights, int wmax) {
        int[] colors = {
            qe0[0], qe1[0], qe0[1], qe1[1],
            qe0[2], qe1[2], qe0[3], qe1[3]
        };
        long[] cStream = iseEncode(colors, cmax);
        long[] wStream = iseEncode(rawWeights, wmax);
        int wbits = iseBits(rawWeights.length, wmax);
        long lo = blockMode | (12L << 13);
        long hi = 0;
        // Colour stream from bit 17 upward.
        lo |= cStream[0] << 17;
        hi |= (cStream[0] >>> 47) | (cStream[1] << 17);
        // Weight stream from bit 127 downward: stream bit k
        // lands at block bit 127-k.
        for (int k = 0; k < wbits; k++) {
            long bit = k < 64
                    ? (wStream[0] >>> k) & 1
                    : (wStream[1] >>> (k - 64)) & 1;
            if (bit != 0) {
                int pos = 127 - k;
                if (pos < 64) lo |= 1L << pos;
                else hi |= 1L << (pos - 64);
            }
        }
        byte[] out = new byte[16];
        for (int i = 0; i < 8; i++) {
            out[i] = (byte) (lo >>> (8 * i));
            out[8 + i] = (byte) (hi >>> (8 * i));
        }
        return out;
    }

    // ---- sidecar cache serialization (astc6v2) ----

    private static final int SIDECAR_MAGIC = 0x41535431; // "AST1"
    /* BUILD 9.79: version 2 -- ASTC scope narrowed to
     * alphaOpaque/no-alpha-layer; v1 chains (encoded
     * from sheer alpha) must never be served. */
    private static final int SIDECAR_VERSION = 2;
    private static final int SIDECAR_HEADER = 16;
    /* BUILD 9.99: header bytes 12-15 carry a CRC32 of
     * header bytes 0-11 plus the payload (SIDECAR_CRC).
     * Before this a structurally valid but garbled chain
     * (torn/interleaved .tmp write, bit rot) was served
     * forever -- deserialize checked shape only. Legacy
     * entries have zeroes there, fail the check, and are
     * re-encoded + overwritten on first use; no directory
     * bump and no manual clear needed. */
    private static final int SIDECAR_CRC = 12;

    private static int sidecarCrc(byte[] data) {
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(data, 0, SIDECAR_CRC);
        if (data.length > SIDECAR_HEADER) {
            crc.update(data, SIDECAR_HEADER,
                    data.length - SIDECAR_HEADER);
        }
        return (int) crc.getValue();
    }

    public static byte[] serialize(Etc2AlphaEncoder.Result result,
                                   int width, int height) {
        int total = SIDECAR_HEADER;
        if (result.accepted) {
            for (byte[] level : result.levels) total += level.length;
        }
        byte[] out = new byte[total];
        putInt(out, 0, SIDECAR_MAGIC);
        out[4] = SIDECAR_VERSION;
        out[5] = (byte) (result.accepted ? 1 : 0);
        putShort(out, 6, width);
        putShort(out, 8, height);
        out[10] = (byte) (result.accepted ? result.levels.length : 0);
        int off = SIDECAR_HEADER;
        if (result.accepted) {
            for (byte[] level : result.levels) {
                System.arraycopy(level, 0, out, off, level.length);
                off += level.length;
            }
        }
        putInt(out, SIDECAR_CRC, sidecarCrc(out));
        return out;
    }

    public static Etc2AlphaEncoder.Result deserialize(byte[] data,
                                                      int width, int height) {
        if (data == null || data.length < SIDECAR_HEADER) return null;
        if (getInt(data, 0) != SIDECAR_MAGIC) return null;
        if (data[4] != SIDECAR_VERSION) return null;
        if (getShort(data, 6) != width || getShort(data, 8) != height) {
            return null;
        }
        if (getInt(data, SIDECAR_CRC) != sidecarCrc(data)) return null;
        if (data[5] == 0) {
            /* BUILD 9.99: a rejected marker is exactly one
             * header; anything else is torn/corrupt and must
             * re-encode rather than negative-cache forever. */
            if (data.length != SIDECAR_HEADER || data[10] != 0) {
                return null;
            }
            return new Etc2AlphaEncoder.Result(new byte[0][], new int[0],
                    new int[0], Double.MAX_VALUE, 1.0);
        }
        if (data[5] != 1) return null;
        int levels = MipmapPolicy.mipLevels(width, height);
        if (data[10] != levels) return null;
        byte[][] out = new byte[levels][];
        int[] widths = new int[levels];
        int[] heights = new int[levels];
        int w = width, h = height, off = SIDECAR_HEADER;
        for (int l = 0; l < levels; l++) {
            widths[l] = w;
            heights[l] = h;
            int size = encodedSize(w, h);
            if (off + size > data.length) return null;
            out[l] = new byte[size];
            System.arraycopy(data, off, out[l], 0, size);
            off += size;
            w = Math.max(1, w / 2);
            h = Math.max(1, h / 2);
        }
        if (off != data.length) return null;
        return new Etc2AlphaEncoder.Result(out, widths, heights, 0, 0);
    }


    /* BUILD 9.136 allocation: streaming sidecar IO.
     * The 9.135 read allocated byte[fileLength] and
     * deserialize then copied every level out of it
     * (2x file size per sidecar hit, ~682KB for a
     * 512 ETC2 chain, on the GL load thread per
     * upload); the write allocated byte[total] in
     * serialize and copied every level into it.
     * These stream header+levels directly: read
     * allocates only the retained Result levels,
     * write allocates only the 16-byte header.
     * Validation is deserialize's exact contract
     * (magic/version/dims/level count/exact length/
     * CRC/marker shape) and the written bytes are
     * serialize's exact bytes (rig-proven). Gated
     * by gl_gc_reduction at the caller; OFF is the
     * exact 9.135 copy path. */
    public static Etc2AlphaEncoder.Result deserializeStream9136(
            java.io.InputStream in, int width, int height,
            long fileLength) {
        try {
            if (in == null || fileLength < SIDECAR_HEADER
                    || fileLength > 64L * 1024L * 1024L) {
                return null;
            }
            byte[] header = new byte[SIDECAR_HEADER];
            if (!readFully9136(in, header)) return null;
            if (getInt(header, 0) != SIDECAR_MAGIC) {
                return null;
            }
            if (header[4] != SIDECAR_VERSION) return null;
            if (getShort(header, 6) != width
                    || getShort(header, 8) != height) {
                return null;
            }
            java.util.zip.CRC32 crc =
                    new java.util.zip.CRC32();
            crc.update(header, 0, SIDECAR_CRC);
            if (header[5] == 0) {
                if (fileLength != SIDECAR_HEADER
                        || header[10] != 0) {
                    return null;
                }
                if (getInt(header, SIDECAR_CRC)
                        != (int) crc.getValue()) {
                    return null;
                }
                return new Etc2AlphaEncoder.Result(new byte[0][], new int[0],
                        new int[0], Double.MAX_VALUE, 1.0);
            }
            if (header[5] != 1) return null;
            int levels = MipmapPolicy.mipLevels(width, height);
            if (header[10] != levels) return null;
            long expected = SIDECAR_HEADER;
            int ew = width, eh = height;
            for (int l = 0; l < levels; l++) {
                expected += encodedSize(ew, eh);
                ew = Math.max(1, ew / 2);
                eh = Math.max(1, eh / 2);
            }
            if (fileLength != expected) return null;
            byte[][] out = new byte[levels][];
            int[] widths = new int[levels];
            int[] heights = new int[levels];
            int w = width, h = height;
            for (int l = 0; l < levels; l++) {
                widths[l] = w;
                heights[l] = h;
                out[l] = new byte[encodedSize(w, h)];
                if (!readFully9136(in, out[l])) return null;
                crc.update(out[l]);
                w = Math.max(1, w / 2);
                h = Math.max(1, h / 2);
            }
            if (getInt(header, SIDECAR_CRC)
                    != (int) crc.getValue()) {
                return null;
            }
            return new Etc2AlphaEncoder.Result(out, widths, heights, 0, 0);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean readFully9136(
            java.io.InputStream in, byte[] dst)
            throws java.io.IOException {
        int read = 0;
        while (read < dst.length) {
            int n = in.read(dst, read, dst.length - read);
            if (n < 0) return false;
            read += n;
        }
        return true;
    }

    /* Writes serialize()'s exact bytes; returns the
     * total byte count (the copy array avoided). */
    public static int writeSerialized9136(
            java.io.OutputStream out,
            Etc2AlphaEncoder.Result result,
            int width, int height)
            throws java.io.IOException {
        byte[] header = new byte[SIDECAR_HEADER];
        putInt(header, 0, SIDECAR_MAGIC);
        header[4] = SIDECAR_VERSION;
        header[5] = (byte) (result.accepted ? 1 : 0);
        putShort(header, 6, width);
        putShort(header, 8, height);
        header[10] = (byte) (result.accepted
                ? result.levels.length : 0);
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(header, 0, SIDECAR_CRC);
        int total = SIDECAR_HEADER;
        if (result.accepted) {
            for (byte[] level : result.levels) {
                crc.update(level);
                total += level.length;
            }
        }
        putInt(header, SIDECAR_CRC, (int) crc.getValue());
        out.write(header);
        if (result.accepted) {
            for (byte[] level : result.levels) {
                out.write(level);
            }
        }
        return total;
    }

    private static void putInt(byte[] out, int off, int v) {
        out[off] = (byte) (v >>> 24);
        out[off + 1] = (byte) (v >>> 16);
        out[off + 2] = (byte) (v >>> 8);
        out[off + 3] = (byte) v;
    }

    private static int getInt(byte[] in, int off) {
        return ((in[off] & 255) << 24) | ((in[off + 1] & 255) << 16)
                | ((in[off + 2] & 255) << 8) | (in[off + 3] & 255);
    }

    private static void putShort(byte[] out, int off, int v) {
        out[off] = (byte) (v >>> 8);
        out[off + 1] = (byte) v;
    }

    private static int getShort(byte[] in, int off) {
        return ((in[off] & 255) << 8) | (in[off + 1] & 255);
    }
}
