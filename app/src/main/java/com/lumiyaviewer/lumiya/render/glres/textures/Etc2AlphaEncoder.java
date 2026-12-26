package com.lumiyaviewer.lumiya.render.glres.textures;

import com.lumiyaviewer.lumiya.render.Perf9131;
import com.lumiyaviewer.lumiya.render.Perf9135;
import java.util.Arrays;

/**
 * BUILD 9.47 (FPS audit #10): ETC2 RGBA encoder for alpha
 * Prim textures -- GL_COMPRESSED_RGBA8_ETC2_EAC, 8 bits per
 * texel against uncompressed RGBA8's 32.
 *
 * Why upload-time, not decode/cache-time like ETC1: ETC1 is
 * safe in the on-disk raw cache because every path (basic
 * ES1 included) can decode it. ETC2 exists only in ES3, and
 * the raw cache is shared across rendering modes -- an ETC2
 * raw entry would poison the basic path (the Marcus A54
 * class) and any ES2 context, with no source pixels left to
 * fall back to. So the raw cache and the decoded pixels are
 * untouched (no cache artifact changes, nothing to version-
 * bump; the alpha-mask histogram keeps running on source
 * pixels exactly as in 9.30), and encoding happens in the
 * GLLoadedTexture funnel only when the context takes the
 * ES3 immutable-storage path. Every other path uploads the
 * identical bytes it uploaded in 9.46.
 *
 * Scope (eligible()): Prim class only, plain 4-component
 * RGBA8, no extra components, the existing Compressed
 * textures setting on, both dimensions >= 16. Baked avatar
 * textures (skin/EvoX quality), sculpt maps (geometry,
 * never a GL face texture here and uncapped since 9.31),
 * terrain, asset and Bitmap uploads (particle sprite,
 * crosshair) never reach this encoder; media surfaces are
 * dynamic textures on a separate path entirely. HUD
 * attachments share the Prim class and the same texture
 * UUIDs as world faces, so they cannot be excluded by
 * class -- instead the error-bound gate below rejects
 * sharp, high-contrast textures (text-like strokes, hard
 * segment edges: the Hug & Kiss wheel shape) back to the
 * uncompressed upload, while smooth alpha (foliage cutout,
 * sheer layers, gradients) encodes. The 9.29 mipmap fence
 * is preserved by construction: compressed data cannot
 * glGenerateMipmap, so the full mip chain is box-filtered
 * on CPU (alpha-weighted RGB, so transparent-texel garbage
 * cannot bleed dark fringes into minified levels) and each
 * level is encoded and uploaded; sampling state (trilinear
 * + anisotropy cap 4) is the 9.29 state unchanged.
 *
 * Encoder: per 4x4 block, EAC alpha (base/multiplier/table
 * search with base refinement) + ETC2 RGB restricted to the
 * individual/differential modes (the T/H/planar modes are
 * never emitted; differential candidates whose base+diff
 * would leave [0..31] -- which a decoder would read as
 * T/H/planar -- are discarded). RGB fitting is alpha-
 * weighted so invisible RGB under transparent texels does
 * not distort visible paint colors. Block layout, modifier
 * tables and pixel order follow the Khronos ETC2 spec
 * (alpha block first, then color; RGB pixel indices
 * column-major a..p with a in the low bits, alpha indices
 * a-first from the high bits).
 *
 * Cost and caching: encoding is CPU work on the async GL
 * load queue, never the render thread, and the result is
 * kept in a versioned sidecar cache (etc2v1/, keyed by
 * UUID + dimensions, written tmp-then-rename, deleted by
 * texture refresh alongside the raw/jp2 entries) so each
 * texture encodes once, not per upload; a rejected
 * texture stores a marker so it is not re-encoded either.
 * The sidecar is only ever read on the ES3 immutable path
 * -- basic/ES2 never touch it and keep using the raw
 * pixels. Bumping the sidecar directory version is the
 * cache-version lever if the encoder or gate changes.
 */
public final class Etc2AlphaEncoder {

    /** GL_COMPRESSED_RGBA8_ETC2_EAC. */
    public static final int GL_COMPRESSED_RGBA8_ETC2_EAC = 37496;

    /** Smallest dimension worth compressing. */
    public static final int MIN_DIMENSION = 16;

    /**
     * Error-bound gate, evaluated on the base level with
     * visible error = (|alpha err| + alpha-weighted RGB
     * |err|) / 4 per texel. A texture is accepted only if
     * its mean visible error and its fraction of badly-wrong
     * texels (visible error > 40) both stay under these
     * bounds; otherwise the caller uploads uncompressed,
     * byte-identical to 9.46.
     */
    public static final double MAX_MEAN_ABS_ERROR = 9.0;
    public static final double MAX_BAD_TEXEL_FRACTION = 0.01;
    public static final double BAD_TEXEL_ERROR = 40.0;

    /**
     * BUILD 9.79: alpha-specific gate terms (transparency
     * desk D). The visible-error gate above dilutes alpha
     * error /4 and averages over the whole texture, so a
     * mostly-transparent makeup texture could lose its
     * strokes under both bounds; mip levels were ungated.
     * AlphaGate is evaluated on levels 0, 1 and 2 (the
     * levels minified views actually sample) and must
     * pass on every gated level. Thresholds are calibrated
     * on the desk synthetics: ETC2 makeup/lace measured
     * alpha MAE 0.19-0.25 base / <=0.71 mip2, alpha-err>40
     * <=0.006%, cutoff crossing <=0.39%; ASTC-style damage
     * on the same images measured alpha MAE 1.6-3.0,
     * alpha-err>40 1.5-2.3%, crossing 0.56-1.24% -- the
     * bounds below pass the former with headroom and
     * reject the latter on several terms at once
     * (conditional visible-MAE: ETC2 makeup measures
     * 2.5 base / 5.5 mip2 against ASTC-class ~17-30;
     * conditional crossing: ETC2 <=2.4% against the
     * ASTC multihue 4.35% visible-below-0.33). A
     * rejection falls back to the uncompressed upload,
     * never to a damaged chain. Cutoffs are the staged
     * discard floors classification uses: 0.1 (26/255)
     * and the 0.33 auto-mask cutoff (84/255).
     */
    public static final double MAX_ALPHA_MAE = 1.0;
    /* Mip alpha is a box-averaged gradient: EAC paint
     * quantization error grows relative to feature scale
     * (9.47 foliage synthetic: alpha MAE 0 base / 0.36
     * mip1 / 1.59 mip2 at 256 base). The MAE bound scales
     * by level; ASTC-class mip damage measured 3.9-9.7,
     * still rejected. Every other term is level-flat. */
    public static final double MAX_ALPHA_MAE_MIP1 = 1.5;
    public static final double MAX_ALPHA_MAE_MIP2 = 2.0;
    public static final double MAX_ALPHA_ERR40_FRACTION = 0.002;
    public static final double MAX_ALPHA_CROSS_FRACTION = 0.005;
    public static final double MAX_VISIBLE_ALPHA_MAE = 8.0;
    public static final double MAX_INVISIBLE_ALPHA_MAE = 1.0;
    public static final double MAX_CONDITIONAL_ERR40_FRACTION = 0.01;
    public static final double MAX_CONDITIONAL_CROSS_FRACTION = 0.03;
    /** Highest mip level the alpha gate evaluates. */
    public static final int ALPHA_GATE_MAX_LEVEL = 2;

    /**
     * BUILD 9.79: per-level alpha error accumulator for
     * the gate above. Visible = source alpha >= 26 (the
     * 0.1 discard floor); conditional terms keep a
     * small-area catastrophe (makeup strokes are ~10% of
     * texels) from diluting under the global bounds.
     */
    public static final class AlphaGate {
        private final int level;
        private long n;
        private long errSum;
        private long err40;
        private long cross26;
        private long cross84;
        private long visN, visErrSum, visErr40, visCrossDown26;
        private long invN, invErrSum, invErr40, invCrossUp26;
        private long above84N, crossDown84;
        private long below84N, crossUp84;

        public AlphaGate() {
            this(0);
        }

        public AlphaGate(int level) {
            this.level = level;
        }

        public void add(int srcAlpha, int decodedAlpha) {
            int err = Math.abs(srcAlpha - decodedAlpha);
            n++;
            errSum += err;
            if (err > 40) err40++;
            if ((srcAlpha >= 26) != (decodedAlpha >= 26)) cross26++;
            if ((srcAlpha >= 84) != (decodedAlpha >= 84)) cross84++;
            if (srcAlpha >= 26) {
                visN++;
                visErrSum += err;
                if (err > 40) visErr40++;
                if (decodedAlpha < 26) visCrossDown26++;
            } else {
                invN++;
                invErrSum += err;
                if (err > 40) invErr40++;
                if (decodedAlpha >= 26) invCrossUp26++;
            }
            if (srcAlpha >= 84) {
                above84N++;
                if (decodedAlpha < 84) crossDown84++;
            } else {
                below84N++;
                if (decodedAlpha >= 84) crossUp84++;
            }
        }

        private static boolean fracOk(long num, long den,
                                      double max) {
            return den == 0 || (double) num / den <= max;
        }

        public boolean passes() {
            if (n == 0) return true;
            double maxMae = level <= 0 ? MAX_ALPHA_MAE
                    : level == 1 ? MAX_ALPHA_MAE_MIP1
                    : MAX_ALPHA_MAE_MIP2;
            return (double) errSum / n <= maxMae
                    && fracOk(err40, n, MAX_ALPHA_ERR40_FRACTION)
                    && fracOk(cross26, n, MAX_ALPHA_CROSS_FRACTION)
                    && fracOk(cross84, n, MAX_ALPHA_CROSS_FRACTION)
                    && (visN == 0 || (double) visErrSum / visN
                            <= MAX_VISIBLE_ALPHA_MAE)
                    && (invN == 0 || (double) invErrSum / invN
                            <= MAX_INVISIBLE_ALPHA_MAE)
                    && fracOk(visErr40, visN,
                            MAX_CONDITIONAL_ERR40_FRACTION)
                    && fracOk(invErr40, invN,
                            MAX_CONDITIONAL_ERR40_FRACTION)
                    && fracOk(visCrossDown26, visN,
                            MAX_CONDITIONAL_CROSS_FRACTION)
                    && fracOk(invCrossUp26, invN,
                            MAX_CONDITIONAL_CROSS_FRACTION)
                    && fracOk(crossDown84, above84N,
                            MAX_CONDITIONAL_CROSS_FRACTION)
                    && fracOk(crossUp84, below84N,
                            MAX_CONDITIONAL_CROSS_FRACTION);
        }
    }

    private static final int[][] EAC_TABLES = {
        {-3, -6, -9, -15, 2, 5, 8, 14},
        {-3, -7, -10, -13, 2, 6, 9, 12},
        {-2, -5, -8, -13, 1, 4, 7, 12},
        {-2, -4, -6, -13, 1, 3, 5, 12},
        {-3, -6, -8, -12, 2, 5, 7, 11},
        {-3, -7, -9, -11, 2, 6, 8, 10},
        {-4, -7, -8, -11, 3, 6, 7, 10},
        {-3, -5, -8, -11, 2, 4, 7, 10},
        {-2, -6, -8, -10, 1, 5, 7, 9},
        {-2, -5, -8, -10, 1, 4, 7, 9},
        {-2, -4, -8, -10, 1, 3, 7, 9},
        {-2, -5, -7, -10, 1, 4, 6, 9},
        {-3, -4, -7, -10, 2, 3, 6, 9},
        {-1, -2, -3, -10, 0, 1, 2, 9},
        {-4, -6, -8, -9, 3, 5, 7, 8},
        {-3, -5, -7, -9, 2, 4, 6, 8}};

    /** ETC intensity modifiers {a, b}: paint = base +a/+b/-a/-b. */
    private static final int[] ALPHA_TABLE_SUBSET =
            {0, 1, 3, 5, 7, 9, 11, 13, 15};

    private static final int[][] MODIFIERS = {
        {2, 8}, {5, 17}, {9, 29}, {13, 42},
        {18, 60}, {24, 80}, {33, 106}, {47, 183}};

    private Etc2AlphaEncoder() {
    }

    public static final class Result {
        public final byte[][] levels;
        public final int[] levelWidths;
        public final int[] levelHeights;
        public final double meanAbsError;
        public final double badTexelFraction;
        /* BUILD 9.79: alpha-specific gate verdict over
         * levels 0..2 (AlphaGate). True where the gate
         * does not apply (ASTC opaque-only path, sidecar
         * deserialize -- the etc2v2/astc6v2 directory bump
         * is what keeps pre-gate chains from being served). */
        public final boolean alphaGatePassed;
        public final boolean accepted;

        Result(byte[][] levels, int[] levelWidths, int[] levelHeights,
               double meanAbsError, double badTexelFraction) {
            this(levels, levelWidths, levelHeights,
                    meanAbsError, badTexelFraction, true);
        }

        Result(byte[][] levels, int[] levelWidths, int[] levelHeights,
               double meanAbsError, double badTexelFraction,
               boolean alphaGatePassed) {
            this.levels = levels;
            this.levelWidths = levelWidths;
            this.levelHeights = levelHeights;
            this.meanAbsError = meanAbsError;
            this.badTexelFraction = badTexelFraction;
            this.alphaGatePassed = alphaGatePassed;
            this.accepted = meanAbsError <= MAX_MEAN_ABS_ERROR
                    && badTexelFraction <= MAX_BAD_TEXEL_FRACTION
                    && alphaGatePassed;
        }
    }

    /**
     * Whether a decoded texture may be ETC2-encoded at
     * upload. primClass / compressedSetting are decided by
     * the caller (GLTextureCache: TextureClass.Prim and the
     * Compressed textures setting, ETC1 parity);
     * es3Immutable is the context truth that the immutable
     * storage path will run (hasGL30). False anywhere means
     * the pre-9.47 upload, unchanged.
     */
    public static boolean eligible(int width, int height, int numComponents,
                                   int numExtraComponents, int bytesPerPixel,
                                   boolean primClass, boolean compressedSetting,
                                   boolean es3Immutable) {
        return primClass && compressedSetting && es3Immutable
                && numComponents == 4 && numExtraComponents == 0
                && bytesPerPixel == 4
                && width >= MIN_DIMENSION && height >= MIN_DIMENSION;
    }

    /** Encoded byte size of one level (16 bytes per 4x4 block). */
    public static int encodedSize(int width, int height) {
        return ((width + 3) / 4) * ((height + 3) / 4) * 16;
    }

    /**
     * Encode the full mip chain of an RGBA8 image
     * (width*height*4 bytes, row-major). The error gate is
     * evaluated on the base level; Result.accepted says
     * whether the caller may upload the chain or must fall
     * back to uncompressed.
     */
    public static Result encodeMipChain(byte[] rgba, int width, int height) {
        int levels = MipmapPolicy.mipLevels(width, height);
        byte[][] out = new byte[levels][];
        int[] widths = new int[levels];
        int[] heights = new int[levels];
        byte[] level = rgba;
        int w = width, h = height;
        double meanAbsError = 0, badFraction = 0;
        boolean alphaGatePassed = true;
        for (int l = 0; l < levels; l++) {
            widths[l] = w;
            heights[l] = h;
            double[] err = new double[2];
            /* BUILD 9.79: alpha gate on levels 0..2, not
             * just the base -- minified views sample mip1/
             * mip2, whose alpha the old gate never saw. */
            AlphaGate gate = l <= ALPHA_GATE_MAX_LEVEL
                    ? new AlphaGate(l) : null;
            out[l] = encodeLevel(level, w, h,
                    l == 0 ? err : null, gate);
            if (gate != null && !gate.passes()) {
                alphaGatePassed = false;
            }
            if (l == 0) {
                meanAbsError = err[0];
                badFraction = err[1];
            }
            if (l + 1 < levels) {
                int nw = Math.max(1, w / 2), nh = Math.max(1, h / 2);
                level = downsample9136(level, w, h, nw, nh, l);
                w = nw;
                h = nh;
            }
        }
        return new Result(out, widths, heights, meanAbsError,
                badFraction, alphaGatePassed);
    }

    /**
     * Box-filter downsample with alpha-weighted RGB: a
     * transparent texel contributes its alpha (0) to the
     * average alpha but none of its (invisible, often
     * garbage) RGB, so minified foliage/sheer edges keep
     * the visible color instead of darkening -- at least as
     * faithful as the glGenerateMipmap average it replaces.
     */
    /* BUILD 9.136 allocation: downsample ping-pong
     * buffers. encodeMipChain allocated a fresh
     * nw*nh*4 array per mip level (a 512 chain:
     * 256K+64K+16K+... ~349KB per encode, on top of
     * the pixel copy and the encoded output). The
     * two ThreadLocal buffers alternate per level;
     * encodeLevel/downsample read only the first
     * w*h*4 bytes, so an oversized retained buffer
     * is exact. Gated by gl_gc_reduction: OFF
     * allocates exactly as 9.135. Output bytes
     * identical either way (rig-proven). */
    private static final ThreadLocal<byte[][]>
            DOWNSAMPLE_BUFFERS_9136 =
            new ThreadLocal<byte[][]>();

    static byte[] downsample9136(byte[] src, int w, int h,
            int nw, int nh, int levelIndex) {
        if (!com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            return downsample(src, w, h, nw, nh);
        }
        byte[][] bufs = DOWNSAMPLE_BUFFERS_9136.get();
        if (bufs == null) {
            bufs = new byte[2][];
            DOWNSAMPLE_BUFFERS_9136.set(bufs);
        }
        int slot = levelIndex & 1;
        int need = nw * nh * 4;
        if (bufs[slot] == null
                || bufs[slot].length < need) {
            bufs[slot] = new byte[need];
        } else {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .downsampleBytesAvoided += need;
        }
        return downsampleInto9136(src, w, h, nw, nh,
                bufs[slot]);
    }

    static byte[] downsample(byte[] src, int w, int h, int nw, int nh) {
        return downsampleInto9136(src, w, h, nw, nh,
                new byte[nw * nh * 4]);
    }

    private static byte[] downsampleInto9136(byte[] src,
            int w, int h, int nw, int nh, byte[] out) {
        for (int y = 0; y < nh; y++) {
            int y0 = y * 2, y1 = Math.min(y0 + 1, h - 1);
            for (int x = 0; x < nw; x++) {
                int x0 = x * 2, x1 = Math.min(x0 + 1, w - 1);
                int aSum = 0, n = 0;
                double rSum = 0, gSum = 0, bSum = 0;
                int rPlain = 0, gPlain = 0, bPlain = 0;
                for (int yy = y0; yy <= y1; yy++) {
                    for (int xx = x0; xx <= x1; xx++) {
                        int o = (yy * w + xx) * 4;
                        int a = src[o + 3] & 255;
                        aSum += a;
                        rSum += (src[o] & 255) * (double) a;
                        gSum += (src[o + 1] & 255) * (double) a;
                        bSum += (src[o + 2] & 255) * (double) a;
                        rPlain += src[o] & 255;
                        gPlain += src[o + 1] & 255;
                        bPlain += src[o + 2] & 255;
                        n++;
                    }
                }
                int o = (y * nw + x) * 4;
                if (aSum > 0) {
                    out[o] = (byte) Math.round(rSum / aSum);
                    out[o + 1] = (byte) Math.round(gSum / aSum);
                    out[o + 2] = (byte) Math.round(bSum / aSum);
                } else {
                    out[o] = (byte) (rPlain / n);
                    out[o + 1] = (byte) (gPlain / n);
                    out[o + 2] = (byte) (bPlain / n);
                }
                out[o + 3] = (byte) Math.round(aSum / (double) n);
            }
        }
        return out;
    }


    /* BUILD 9.135: ThreadLocal encode workspace,
     * twin of AstcEncoder's. The 9.134 encoder
     * allocated ~15 scratch arrays per 4x4 block
     * (alpha sorted/vals/counts/idx, RGB means/q0/
     * qs/idxs/clones per flip/table/iteration) --
     * a 512x512 mip chain is ~21,800 blocks, tens
     * of MB of short-lived allocation per texture
     * on the encode worker. Gated by
     * gl_gc_reduction: ON reuses this workspace,
     * OFF passes null and every site allocates
     * exactly as 9.134. Output bytes identical
     * either way (rig-proven). */
    private static final class Workspace {
        final int[] alphaPaint = new int[16];
        final int[] rgbPaint = new int[16 * 3];
        final int[] sorted = new int[16];
        final int[] bestIdxA = new int[16];
        final int[] vals = new int[16];
        final int[] counts = new int[16];
        final int[] idxA = new int[16];
        final int[] paints = new int[8];
        final int[] bestQ1 = new int[3];
        final int[] bestQ2 = new int[3];
        final int[] bestIdxR = new int[16];
        final double[][] means = new double[2][3];
        final int[][] q0 = new int[2][3];
        final int[] tables = new int[2];
        final int[][] idxs = new int[2][8];
        final int[][] qs = new int[2][3];
        final double[] mean = new double[3];
        final int[] qq = new int[3];
        final int[] idx = new int[8];
        final int[] base = new int[3];
        final int[] next = new int[3];
        final int[] bases1 = new int[3];
        final int[] bases2 = new int[3];
        final long[] sum = new long[3];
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

    private static byte[] encodeLevel(byte[] rgba, int w, int h,
                                      double[] errOut, AlphaGate gate) {
        byte[] out = new byte[encodedSize(w, h)];
        int blocksX = (w + 3) / 4, blocksY = (h + 3) / 4;
        int[] px = new int[16 * 4];
        Workspace ws = workspace9135();
        double errSum = 0;
        int bad = 0;
        for (int by = 0; by < blocksY; by++) {
            for (int bx = 0; bx < blocksX; bx++) {
                for (int y = 0; y < 4; y++) {
                    int sy = Math.min(by * 4 + y, h - 1);
                    for (int x = 0; x < 4; x++) {
                        int sx = Math.min(bx * 4 + x, w - 1);
                        int so = (sy * w + sx) * 4;
                        int i = (x * 4 + y) * 4; // a..p column-major
                        px[i] = rgba[so] & 255;
                        px[i + 1] = rgba[so + 1] & 255;
                        px[i + 2] = rgba[so + 2] & 255;
                        px[i + 3] = rgba[so + 3] & 255;
                    }
                }
                int off = (by * blocksX + bx) * 16;
                int[] alphaPaint = ws != null ? ws.alphaPaint
                        : new int[16];
                encodeAlphaBlock(px, out, off, alphaPaint, ws);
                int[] rgbPaint = ws != null ? ws.rgbPaint
                        : new int[16 * 3];
                encodeRgbBlock(px, out, off + 8, rgbPaint, ws);
                if (ws != null) {
                    Perf9135.etc2BlocksReused++;
                }
                if (errOut != null || gate != null) {
                    for (int y = 0; y < 4; y++) {
                        for (int x = 0; x < 4; x++) {
                            if (bx * 4 + x >= w || by * 4 + y >= h) continue;
                            int i = x * 4 + y;
                            if (gate != null) {
                                gate.add(px[i * 4 + 3], alphaPaint[i]);
                            }
                            if (errOut != null) {
                                double wgt = 0.03 + 0.97 * px[i * 4 + 3] / 255.0;
                                double e = Math.abs(px[i * 4 + 3] - alphaPaint[i]);
                                for (int k = 0; k < 3; k++) {
                                    e += wgt * Math.abs(px[i * 4 + k] - rgbPaint[i * 3 + k]);
                                }
                                e /= 4.0;
                                errSum += e;
                                if (e > BAD_TEXEL_ERROR) bad++;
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

    private static int clamp255(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }

    // ---- EAC alpha ----

    private static void encodeAlphaBlock(int[] px, byte[] out, int off,
                                         int[] paintOut,
                                         Workspace ws) {
        int min = 255, max = 0, sum = 0;
        int[] sorted = ws != null ? ws.sorted : new int[16];
        for (int i = 0; i < 16; i++) {
            int a = px[i * 4 + 3];
            sorted[i] = a;
            min = Math.min(min, a);
            max = Math.max(max, a);
            sum += a;
        }
        int bestBase = min, bestMult = 0, bestTable = 0;
        int[] bestIdx = ws != null ? ws.bestIdxA : new int[16];
        if (ws != null) Arrays.fill(bestIdx, 0);
        if (min == max) {
            for (int i = 0; i < 16; i++) paintOut[i] = min;
        } else {
            // Distinct alpha values with counts: assignment
            // runs over these, not all 16 texels.
            java.util.Arrays.sort(sorted);
            int[] vals = ws != null ? ws.vals : new int[16];
            int[] counts = ws != null ? ws.counts : new int[16];
            int distinct = 0;
            for (int i = 0; i < 16; i++) {
                if (distinct > 0 && vals[distinct - 1] == sorted[i]) {
                    counts[distinct - 1]++;
                } else {
                    vals[distinct] = sorted[i];
                    counts[distinct] = 1;
                    distinct++;
                }
            }
            int range = max - min;
            int mean = sum / 16;
            long bestErr = Long.MAX_VALUE;
            int[] idx = ws != null ? ws.idxA : new int[16];
            int[] paints = ws != null ? ws.paints : new int[8];
            // 9 of 16 tables: the modifier shapes are
            // near-duplicates in pairs; the subset keeps
            // the distinct shapes (incl. table 13's exact
            // 0 modifier for sheer/flat alpha).
            for (int table : ALPHA_TABLE_SUBSET) {
                int[] mods = EAC_TABLES[table];
                int span = mods[7] - mods[3];
                int mult0 = Math.max(1, Math.min(15,
                        Math.round(range / (float) span)));
                // One multiplier estimate per table, plus the
                // clamping extreme for cutout-range blocks
                // (0/255 in one block needs mult 15 to reach
                // both clamps from a mid base).
                for (int cand = 0; cand < 2; cand++) {
                    int mult = cand == 0 ? mult0 : 15;
                    if (cand == 1 && (range < 200 || mult0 == 15)) continue;
                    int base = mean;
                    for (int iter = 0; iter < 3; iter++) {
                        for (int j = 0; j < 8; j++) {
                            paints[j] = clamp255(base + mods[j] * mult);
                        }
                        long err = 0;
                        int resid = 0;
                        for (int d = 0; d < distinct; d++) {
                            int a = vals[d];
                            int bi = 0, be = Integer.MAX_VALUE;
                            for (int j = 0; j < 8; j++) {
                                int e = a - paints[j];
                                e *= e;
                                if (e < be) { be = e; bi = j; }
                            }
                            idx[d] = bi;
                            err += (long) be * counts[d];
                            resid += counts[d] * (a - (base + mods[bi] * mult));
                        }
                        if (err < bestErr) {
                            bestErr = err;
                            bestBase = base;
                            bestMult = mult;
                            bestTable = table;
                            // Expand distinct assignment to texels.
                            for (int i = 0; i < 16; i++) {
                                int a = px[i * 4 + 3];
                                for (int d = 0; d < distinct; d++) {
                                    if (vals[d] == a) { bestIdx[i] = idx[d]; break; }
                                }
                            }
                            if (err == 0) break;
                        }
                        int next = clamp255(base + Math.round(resid / 16.0f));
                        if (next == base) break;
                        base = next;
                    }
                }
            }
            int[] mods = EAC_TABLES[bestTable];
            for (int i = 0; i < 16; i++) {
                paintOut[i] = clamp255(bestBase + mods[bestIdx[i]] * bestMult);
            }
        }
        out[off] = (byte) bestBase;
        out[off + 1] = (byte) ((bestMult << 4) | bestTable);
        long bits = 0;
        for (int i = 0; i < 16; i++) {
            bits = (bits << 3) | bestIdx[i];
        }
        for (int i = 0; i < 6; i++) {
            out[off + 2 + i] = (byte) (bits >>> (40 - 8 * i));
        }
    }

    // ---- ETC2 RGB (individual / differential only) ----

    private static int ext4(int v) { return (v << 4) | v; }
    private static int ext5(int v) { return (v << 3) | (v >> 2); }

    /** Subblock members by [flip][second], pixel index x*4+y. */
    private static final int[][][] MEMBERS = buildMembers();

    private static int[][][] buildMembers() {
        int[][][] all = new int[2][2][8];
        for (int flip = 0; flip < 2; flip++) {
            int[] n = new int[2];
            for (int i = 0; i < 16; i++) {
                int x = i / 4, y = i % 4;
                int second = (flip == 1 ? y >= 2 : x >= 2) ? 1 : 0;
                all[flip][second][n[second]++] = i;
            }
        }
        return all;
    }

    /**
     * Assign each subblock texel its best modifier for a base
     * color. The modifier is a scalar added to all channels,
     * so with d = pixel - base the squared error of modifier
     * m is Q - 2mS + 3m*m where S = sum(d), Q = sum(d*d)
     * (clamping ignored during assignment; the error gate
     * scores clamped paints). Returns alpha-weighted SSE.
     */
    private static long assignSubblock(int[] px, int[] members, int[] base,
                                       int table, int[] idxOut) {
        int a = MODIFIERS[table][0], b = MODIFIERS[table][1];
        long err = 0;
        for (int m = 0; m < 8; m++) {
            int i = members[m];
            int dr = px[i * 4] - base[0];
            int dg = px[i * 4 + 1] - base[1];
            int db = px[i * 4 + 2] - base[2];
            int s = dr + dg + db;
            int q = dr * dr + dg * dg + db * db;
            int bi = 0;
            int be = q - 2 * a * s + 3 * a * a;
            int e = q - 2 * b * s + 3 * b * b;
            if (e < be) { be = e; bi = 1; }
            e = q + 2 * a * s + 3 * a * a;
            if (e < be) { be = e; bi = 2; }
            e = q + 2 * b * s + 3 * b * b;
            if (e < be) { be = e; bi = 3; }
            idxOut[m] = bi;
            err += (long) (8 + px[i * 4 + 3]) * be;
        }
        return err;
    }

    private static int modifierOf(int table, int idx) {
        int a = MODIFIERS[table][0], b = MODIFIERS[table][1];
        return idx == 0 ? a : idx == 1 ? b : idx == 2 ? -a : -b;
    }

    /** Alpha-weighted mean color of a subblock (modifier 0). */
    private static void subblockMean(int[] px, int[] members, int table,
                                     int[] idx, double[] meanOut,
                                     Workspace ws) {
        long[] sum = ws != null ? ws.sum : new long[3];
        if (ws != null) Arrays.fill(sum, 0);
        long wSum = 0;
        for (int m = 0; m < 8; m++) {
            int i = members[m];
            long wgt = 8 + px[i * 4 + 3];
            int mod = idx == null ? 0 : modifierOf(table, idx[m]);
            wSum += wgt;
            for (int k = 0; k < 3; k++) {
                sum[k] += wgt * (px[i * 4 + k] - mod);
            }
        }
        for (int k = 0; k < 3; k++) meanOut[k] = sum[k] / (double) wSum;
    }

    private static int quantize(double v, boolean diff) {
        return diff
                ? Math.max(0, Math.min(31, (int) Math.round(v * 31 / 255)))
                : Math.max(0, Math.min(15, (int) Math.round(v / 17)));
    }

    private static void encodeRgbBlock(int[] px, byte[] out, int off,
                                       int[] paintOut,
                                       Workspace ws) {
        double bestErr = Double.MAX_VALUE;
        boolean bestFlip = false, bestDiff = false;
        int[] bestQ1 = ws != null ? ws.bestQ1 : new int[3];
        int[] bestQ2 = ws != null ? ws.bestQ2 : new int[3];
        int bestT1 = 0, bestT2 = 0;
        int[] bestIdx = ws != null ? ws.bestIdxR : new int[16];
        if (ws != null) {
            Arrays.fill(bestQ1, 0);
            Arrays.fill(bestQ2, 0);
            Arrays.fill(bestIdx, 0);
        }
        double[][] means = ws != null ? ws.means
                : new double[2][3];

        for (int flipI = 0; flipI < 2; flipI++) {
            int[][] subs = MEMBERS[flipI];
            for (int s = 0; s < 2; s++) {
                subblockMean(px, subs[s], 0, null, means[s], ws);
            }
            // Differential (5-bit bases) whenever the subblock
            // means are close enough to represent; individual
            // (4-bit, far-apart bases) otherwise. Differential
            // candidates that would leave [0..31] are never
            // emitted -- a decoder reads those as T/H/planar.
            boolean diff = true;
            int[][] q0 = ws != null ? ws.q0 : new int[2][3];
            for (int s = 0; s < 2; s++) {
                for (int k = 0; k < 3; k++) q0[s][k] = quantize(means[s][k], true);
            }
            for (int k = 0; k < 3; k++) {
                int d = q0[1][k] - q0[0][k];
                if (d < -4 || d > 3) diff = false;
            }
            if (!diff) {
                for (int s = 0; s < 2; s++) {
                    for (int k = 0; k < 3; k++) {
                        q0[s][k] = quantize(means[s][k], false);
                    }
                }
            }
            long totalErr = 0;
            int[] tables = ws != null ? ws.tables : new int[2];
            int[][] idxs = ws != null ? ws.idxs : new int[2][8];
            int[][] qs;
            if (ws != null) {
                qs = ws.qs;
                System.arraycopy(q0[0], 0, qs[0], 0, 3);
                System.arraycopy(q0[1], 0, qs[1], 0, 3);
            } else {
                qs = new int[][]{q0[0].clone(), q0[1].clone()};
            }
            for (int s = 0; s < 2; s++) {
                // Modifier-table candidates around the table
                // whose large modifier covers the subblock's
                // luminance spread.
                int lumMin = 765, lumMax = 0;
                for (int m = 0; m < 8; m++) {
                    int i = subs[s][m];
                    int lum = px[i * 4] + px[i * 4 + 1] + px[i * 4 + 2];
                    lumMin = Math.min(lumMin, lum);
                    lumMax = Math.max(lumMax, lum);
                }
                int need = (lumMax - lumMin) / 6; // per-channel half-range
                int tCenter = 0;
                while (tCenter < 7 && MODIFIERS[tCenter][1] < need) tCenter++;
                long subBest = Long.MAX_VALUE;
                double[] mean = ws != null ? ws.mean
                        : new double[3];
                for (int tc = Math.max(0, tCenter - 1);
                     tc <= Math.min(7, tCenter + 1); tc++) {
                    int[] qq;
                    if (ws != null) {
                        qq = ws.qq;
                        System.arraycopy(q0[s], 0, qq, 0, 3);
                    } else {
                        qq = q0[s].clone();
                    }
                    int[] idx = ws != null ? ws.idx : new int[8];
                    for (int iter = 0; iter < 3; iter++) {
                        int[] base = ws != null ? ws.base
                                : new int[3];
                        for (int k = 0; k < 3; k++) {
                            base[k] = diff ? ext5(qq[k]) : ext4(qq[k]);
                        }
                        long err = assignSubblock(px, subs[s], base, tc, idx);
                        boolean ok = true;
                        if (diff) {
                            int[] other = qs[1 - s];
                            for (int k = 0; k < 3; k++) {
                                int d = s == 0 ? other[k] - qq[k]
                                               : qq[k] - other[k];
                                if (d < -4 || d > 3) ok = false;
                            }
                        }
                        if (ok && err < subBest) {
                            subBest = err;
                            tables[s] = tc;
                            if (ws != null) {
                                System.arraycopy(qq, 0, qs[s], 0, 3);
                                System.arraycopy(idx, 0, idxs[s],
                                        0, 8);
                            } else {
                                qs[s] = qq.clone();
                                idxs[s] = idx.clone();
                            }
                        }
                        subblockMean(px, subs[s], tc, idx, mean, ws);
                        int[] next = ws != null ? ws.next
                                : new int[3];
                        for (int k = 0; k < 3; k++) next[k] = quantize(mean[k], diff);
                        if (next[0] == qq[0] && next[1] == qq[1]
                                && next[2] == qq[2]) break;
                        if (ws != null) {
                            System.arraycopy(next, 0, qq, 0, 3);
                        } else {
                            qq = next;
                        }
                    }
                }
                totalErr += subBest;
            }
            if (diff) {
                boolean bad = false;
                for (int k = 0; k < 3; k++) {
                    int d = qs[1][k] - qs[0][k];
                    if (d < -4 || d > 3) bad = true;
                }
                if (bad) continue;
            }
            if (totalErr < bestErr) {
                bestErr = totalErr;
                bestFlip = flipI == 1;
                bestDiff = diff;
                if (ws != null) {
                    System.arraycopy(qs[0], 0, bestQ1, 0, 3);
                    System.arraycopy(qs[1], 0, bestQ2, 0, 3);
                } else {
                    bestQ1 = qs[0].clone();
                    bestQ2 = qs[1].clone();
                }
                bestT1 = tables[0];
                bestT2 = tables[1];
                for (int s = 0; s < 2; s++) {
                    for (int m = 0; m < 8; m++) {
                        bestIdx[subs[s][m]] = idxs[s][m];
                    }
                }
            }
        }

        if (!bestDiff) {
            out[off] = (byte) ((bestQ1[0] << 4) | bestQ2[0]);
            out[off + 1] = (byte) ((bestQ1[1] << 4) | bestQ2[1]);
            out[off + 2] = (byte) ((bestQ1[2] << 4) | bestQ2[2]);
        } else {
            for (int k = 0; k < 3; k++) {
                out[off + k] = (byte) ((bestQ1[k] << 3)
                        | ((bestQ2[k] - bestQ1[k]) & 7));
            }
        }
        out[off + 3] = (byte) ((bestT1 << 5) | (bestT2 << 2)
                | (bestDiff ? 2 : 0) | (bestFlip ? 1 : 0));
        int msb = 0, lsb = 0;
        int[] bases1 = ws != null ? ws.bases1 : new int[3];
        int[] bases2 = ws != null ? ws.bases2 : new int[3];
        for (int k = 0; k < 3; k++) {
            bases1[k] = bestDiff ? ext5(bestQ1[k]) : ext4(bestQ1[k]);
            bases2[k] = bestDiff ? ext5(bestQ2[k]) : ext4(bestQ2[k]);
        }
        for (int i = 0; i < 16; i++) {
            int idx = bestIdx[i]; // 0:+a 1:+b 2:-a 3:-b
            if (idx >= 2) msb |= 1 << i;
            if ((idx & 1) != 0) lsb |= 1 << i;
            int x = i / 4, y = i % 4;
            boolean second = bestFlip ? y >= 2 : x >= 2;
            int[] base = second ? bases2 : bases1;
            int mod = modifierOf(second ? bestT2 : bestT1, idx);
            for (int k = 0; k < 3; k++) {
                paintOut[i * 3 + k] = clamp255(base[k] + mod);
            }
        }
        out[off + 4] = (byte) (msb >>> 8);
        out[off + 5] = (byte) msb;
        out[off + 6] = (byte) (lsb >>> 8);
        out[off + 7] = (byte) lsb;
    }

    // ---- sidecar cache serialization (etc2v2) ----

    private static final int SIDECAR_MAGIC = 0x45324131; // "E2A1"
    /* BUILD 9.79: version 2 -- the alpha gate changed;
     * a v1 chain must never be served under the new gate
     * (the etc2v2 directory bump is the primary lever,
     * this rejects a copied/misplaced v1 file too). */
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

    /**
     * Serialize an encode result for the sidecar cache.
     * Accepted results carry the full mip chain; rejected
     * results serialize as a header-only marker so the
     * texture is not re-encoded on every upload.
     */
    public static byte[] serialize(Result result, int width, int height) {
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

    /**
     * Parse a sidecar entry for exactly this width/height.
     * Returns null on any mismatch (magic, version,
     * dimensions, level count, exact length) -- the caller
     * then re-encodes from source pixels. A rejected marker
     * returns a Result with accepted == false and no levels.
     */
    public static Result deserialize(byte[] data, int width, int height) {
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
            return new Result(new byte[0][], new int[0], new int[0],
                    Double.MAX_VALUE, 1.0);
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
        return new Result(out, widths, heights, 0, 0);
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
    public static Result deserializeStream9136(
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
                return new Result(new byte[0][], new int[0], new int[0],
                        Double.MAX_VALUE, 1.0);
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
            return new Result(out, widths, heights, 0, 0);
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
