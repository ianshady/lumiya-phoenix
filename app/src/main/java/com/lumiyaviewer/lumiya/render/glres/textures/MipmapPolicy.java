package com.lumiyaviewer.lumiya.render.glres.textures;

/**
 * BUILD 9.29 (sculpt trees round 5): mipmap eligibility and
 * filter selection for static face textures.
 *
 * Conviction (sculpt-r5-scratch/te-audit.md): Phoenix uploaded
 * every face texture single-level with a plain GL_LINEAR (or
 * basic-path GL_NEAREST) min filter -- no mipmaps, no
 * anisotropy anywhere -- while Firestorm generates a mip chain
 * and samples trilinear/anisotropic. On a face tiled
 * repeat=(4,-256) the V footprint is tens to hundreds of texels
 * per screen pixel, so base-level point sampling kept
 * unaveraged saturated-alpha texels that survived the discard
 * as coherent strands; Firestorm's footprint-averaged alpha
 * dissolves them.
 *
 * This policy is the pure decision core (no GL calls, rig-
 * testable); GLLoadedTexture and OpenJPEG.SetAsImmutableTexture
 * execute it. Scope is the GLLoadedTexture funnel only: Prim
 * face textures (attachments/HUD included -- magnified there,
 * so mips are inert, and the NPOT guard below is what keeps
 * HUD sprites from going black), baked avatar textures,
 * terrain baked textures, the particle sprite and the
 * crosshair asset. Dynamic/media textures (GLMediaTexture),
 * external textures, text textures, the sky cube faces and
 * FXAA buffers never pass through here and are unchanged:
 * regenerating mips on every media update would break the
 * media surface contract for no minification benefit.
 *
 * Guards, each load-bearing:
 *  - ETC1-compressed textures cannot glGenerateMipmap from
 *    compressed data (and the immutable path stores them as
 *    ETC2); they stay single-level with the pre-9.29 filter.
 *    ETC1 is opaque-only in this tree (CompressETC1 gates on
 *    3 components), so alpha textures -- the tree case -- are
 *    always uncompressed and eligible.
 *  - NPOT + mipmaps + GL_REPEAT wrap is an incomplete texture
 *    under ES2 (and ES1): it samples black. ES3 lifts the
 *    restriction. Eligibility therefore requires power-of-two
 *    dimensions unless the context is ES3. The caller passes
 *    the CONTEXT truth (GpuCapabilities.supportsEs3), not the
 *    shader tier: an ES3 context whose 3.0 shaders failed or
 *    were quirk-disabled still accepts NPOT mip chains through
 *    the mutable upload path.
 *  - Degenerate sizes (<= 0, or 1x1 where the chain is the
 *    base level alone) are ineligible, keeping their filter
 *    byte-identical to pre-9.29.
 *  - The mipmap min filter is selected ONLY when a chain was
 *    generated; ineligible textures keep exactly the old
 *    filter (GL_LINEAR advanced, GL_NEAREST basic). A mipmap
 *    filter on a single-level texture is incomplete/black --
 *    the basic ES1 path in particular must never get one
 *    without the GENERATE_MIPMAP chain behind it.
 */
public final class MipmapPolicy {

    /** GL_NEAREST. */
    public static final int FILTER_NEAREST = 9728;
    /** GL_LINEAR. */
    public static final int FILTER_LINEAR = 9729;
    /** GL_LINEAR_MIPMAP_LINEAR (trilinear). */
    public static final int FILTER_LINEAR_MIPMAP_LINEAR = 9987;

    /** GL_GENERATE_MIPMAP (ES 1.1 texture parameter). */
    public static final int PARAM_GENERATE_MIPMAP = 33169;
    /** GL_TEXTURE_MAX_ANISOTROPY_EXT. */
    public static final int PARAM_MAX_ANISOTROPY = 34046;
    /** GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT. */
    public static final int QUERY_MAX_ANISOTROPY = 34047;

    /**
     * Anisotropy cap. Firestorm's TFO_ANISOTROPIC intent at a
     * mobile-safe level: 4x already collapses most of the
     * 64:1 UV anisotropy of the convicted face into the mip
     * selection without paying desktop 16x tap costs.
     */
    public static final float ANISOTROPY_CAP = 4.0f;

    private MipmapPolicy() {
    }

    public static boolean isPowerOfTwo(int value) {
        return value > 0 && (value & (value - 1)) == 0;
    }

    /**
     * Full mip chain length for a texture: floor(log2(max)) + 1,
     * i.e. every level down to 1x1. Degenerate dimensions yield
     * 1 (base level only).
     */
    public static int mipLevels(int width, int height) {
        int max = Math.max(width, height);
        if (max <= 1) {
            return 1;
        }
        return 32 - Integer.numberOfLeadingZeros(max);
    }

    /**
     * Whether a static texture may carry a generated mip chain
     * in this context. See the class comment for the guards.
     *
     * @param etc1Compressed ETC1-compressed upload (never eligible)
     * @param es3Context     the GL context is ES3 (NPOT allowed);
     *                       false covers both ES2 and basic ES1
     */
    public static boolean eligible(int width, int height, boolean etc1Compressed, boolean es3Context) {
        if (etc1Compressed) {
            return false;
        }
        if (width <= 0 || height <= 0 || Math.max(width, height) < 2) {
            return false;
        }
        if (es3Context) {
            return true;
        }
        return isPowerOfTwo(width) && isPowerOfTwo(height);
    }

    /**
     * Immutable-storage level count: the full chain when
     * eligible (glGenerateMipmap fills pre-allocated levels),
     * otherwise the single base level exactly as pre-9.29.
     */
    public static int storageLevels(int width, int height, boolean etc1Compressed, boolean es3Context) {
        return eligible(width, height, etc1Compressed, es3Context) ? mipLevels(width, height) : 1;
    }

    /**
     * Minification filter. Trilinear only when a chain exists;
     * otherwise the pre-9.29 filter for the path (basic ES1
     * keeps GL_NEAREST, advanced keeps GL_LINEAR).
     */
    public static int minFilter(boolean mipChainGenerated, boolean basicEs1Path) {
        if (mipChainGenerated) {
            return FILTER_LINEAR_MIPMAP_LINEAR;
        }
        return basicEs1Path ? FILTER_NEAREST : FILTER_LINEAR;
    }

    /** Magnification filter: unchanged from pre-9.29 on both paths. */
    public static int magFilter(boolean basicEs1Path) {
        return basicEs1Path ? FILTER_NEAREST : FILTER_LINEAR;
    }

    /**
     * Anisotropy level to set given the driver's reported
     * maximum (GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT), or 0 when
     * the extension is absent / reports no headroom -- in
     * which case the parameter must not be touched at all.
     */
    public static float anisotropyLevel(float driverMax) {
        if (!(driverMax > 1.0f)) {
            return 0.0f;
        }
        return Math.min(ANISOTROPY_CAP, driverMax);
    }
}
