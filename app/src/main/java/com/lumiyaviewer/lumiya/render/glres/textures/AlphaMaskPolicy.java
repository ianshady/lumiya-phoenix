package com.lumiyaviewer.lumiya.render.glres.textures;

import java.nio.ByteBuffer;

/**
 * BUILD 9.30 (sculpt-tree round 6): Firestorm auto alpha-mask
 * parity. Firestorm routes a qualifying alpha face to its
 * opaque alpha-mask pool (LLFace::canRenderAsMask,
 * lldrawpoolalpha minimum alpha 0.33) instead of the blended
 * alpha pool; Phoenix had no such route, so alpha-cut foliage
 * cards (the North Pole winter trees: plane sculpts, face
 * repeat (4,-256)) blended their mip-averaged alpha wash in
 * the unsorted transparent pass and read as saturated strands
 * stretching past the canopy. Geometry, stitching, culling
 * and UV were all verified Firestorm-exact in rounds 2-6;
 * this classification was the remaining divergence.
 *
 * The histogram below is a faithful port of Firestorm
 * LLImageGL::analyzeAlphaData (llimagegl.cpp): 16 quantized
 * bins, the raw samples plus a 2x2 box-sampled copy counted
 * fourfold (length doubled), mid bins 2..12 must hold at most
 * length/48, and alpha clumped in one half without touching
 * the absolute extreme disqualifies.
 */
public final class AlphaMaskPolicy {

    /** Firestorm alpha-mask pool minimum alpha. */
    public static final float CUTOFF = 0.33f;

    /* BUILD 9.34: analyzeAlpha verdict bits. */
    public static final int ALPHA_MASK = 1;
    public static final int ALPHA_OPAQUE = 2;

    private AlphaMaskPolicy() {
    }

    /**
     * Whether the alpha channel of an interleaved decoded
     * buffer qualifies as a 1-bit mask. alphaOffset is the
     * byte offset of alpha within a pixel, stride the bytes
     * per pixel. Odd dimensions take Firestorm's linear path
     * (its 2x2 path asserts even); a short buffer never
     * qualifies.
     */
    public static boolean analyzeAlphaMask(ByteBuffer data, int width, int height,
                                           int alphaOffset, int stride) {
        return (analyzeAlpha(data, width, height, alphaOffset, stride)
                & ALPHA_MASK) != 0;
    }

    /**
     * BUILD 9.34: the histogram verdict plus whether the
     * alpha channel is 255 at every texel. An all-255 alpha
     * channel carries no transparency information: a skin /
     * bake texture that merely HAS a fourth component must
     * not classify its face into the blended pass, where a
     * sheer rigged layer drawn first writes depth and the
     * skin behind it is depth-rejected (the LaraX stocking
     * fault -- floor visible through the legs). Mip levels
     * of an all-255 channel stay 255, so the verdict is
     * sampling-stable. One sheer or alpha-cut texel defeats
     * it; those faces keep their existing routing.
     */
    public static int analyzeAlpha(ByteBuffer data, int width, int height,
                                   int alphaOffset, int stride) {
        if (data == null || width <= 0 || height <= 0 || stride <= 0
                || alphaOffset < 0 || alphaOffset >= stride) {
            return 0;
        }
        long pixels = (long) width * (long) height;
        ByteBuffer dup = data.duplicate();
        dup.clear();
        if (dup.remaining() < pixels * stride) {
            return 0;
        }
        // Bulk copy: absolute ByteBuffer.get in a megapixel
        // loop is needlessly slow on the GL load thread.
        byte[] buf = new byte[(int) (pixels * stride)];
        dup.get(buf);
        long[] sample = new long[16];
        long alphaTotal = 0;
        long length = pixels;
        if (width >= 2 && height >= 2 && (width % 2) == 0 && (height % 2) == 0) {
            for (int y = 0; y < height; y += 2) {
                int rowStart = y * width * stride + alphaOffset;
                for (int x = 0; x < width; x += 2) {
                    int current = rowStart + x * stride;
                    int s1 = buf[current] & 0xFF;
                    int s2 = buf[current + width * stride] & 0xFF;
                    int s3 = buf[current + stride] & 0xFF;
                    int s4 = buf[current + width * stride + stride] & 0xFF;
                    alphaTotal += s1 + s2 + s3 + s4;
                    sample[s1 / 16]++;
                    sample[s2 / 16]++;
                    sample[s3 / 16]++;
                    sample[s4 / 16]++;
                    int asum = s1 + s2 + s3 + s4;
                    alphaTotal += asum;
                    sample[asum / (16 * 4)] += 4;
                }
            }
            length *= 2;
        } else {
            for (long i = 0; i < pixels; i++) {
                int s1 = buf[(int) (i * stride) + alphaOffset] & 0xFF;
                alphaTotal += s1;
                sample[s1 / 16]++;
            }
        }
        long midRangeTotal = 0;
        for (int i = 2; i < 13; i++) {
            midRangeTotal += sample[i];
        }
        long lowerHalfTotal = 0;
        for (int i = 0; i < 8; i++) {
            lowerHalfTotal += sample[i];
        }
        long upperHalfTotal = 0;
        for (int i = 8; i < 16; i++) {
            upperHalfTotal += sample[i];
        }
        int verdict = 0;
        if (!(midRangeTotal > length / 48
                || (lowerHalfTotal == length && alphaTotal != 0)
                || (upperHalfTotal == length && alphaTotal != 255 * length))) {
            verdict |= ALPHA_MASK;
        }
        // alphaTotal counts every texel once on the linear
        // path and twice on the 2x2 path, where length is
        // likewise doubled -- 255*length is all-255 either way.
        if (alphaTotal == 255 * length) {
            verdict |= ALPHA_OPAQUE;
        }
        return verdict;
    }

    /**
     * BUILD 9.34: Firestorm pool classification by material
     * alphaMode (LLPipeline::getPoolTypeFromTE). Returns 1
     * for a blended face (legacy DIFFUSE_ALPHA_MODE_BLEND,
     * glTF ALPHA_MODE_BLEND), 0 for an opaque/mask face
     * (legacy NONE/MASK/EMISSIVE, glTF OPAQUE/MASK -- these
     * never enter the alpha pool on texture alpha alone),
     * and -1 where there is no material to classify by: no
     * record, or the shiny-byte synthesis, which Firestorm
     * has no material record for at all. Tint alpha < 1
     * still forces the blended pool in every case; that
     * half of the rule lives in DrawablePrim.
     */
    public static int materialAlphaClass(boolean pbr, boolean fromLegacy,
                                         int alphaMode) {
        if (pbr) {
            return alphaMode == 2 ? 1 : 0; // glTF BLEND
        }
        if (fromLegacy) {
            return alphaMode == 1 ? 1 : 0; // legacy BLEND
        }
        return -1;
    }

    /**
     * BUILD 9.31 (sculpt-tree round 7): whether a face's
     * material record disqualifies it from auto-masking,
     * Firestorm LLFace::canRenderAsMask exactly: a glTF/PBR
     * render material disqualifies, and a legacy LLMaterial
     * disqualifies only in DIFFUSE_ALPHA_MODE_BLEND (1).
     * Legacy NONE (0) and MASK (2) records do NOT, nor
     * does the shiny-byte synthesis
     * (pbr == false, fromLegacy == false -- Firestorm has
     * no material record for a shiny face at all; Phoenix
     * synthesises one for specular, and 9.30's blanket
     * "any material record" exclusion therefore shut
     * shiny foliage out of the mask pool whenever
     * materials were on). alphaMode is FaceMaterial's:
     * legacy DiffuseAlphaMode for fromLegacy records, the
     * glTF mode for pbr (unused here), 0 for shiny.
     */
    public static boolean materialDisqualifies(boolean pbr, boolean fromLegacy,
                                               int alphaMode) {
        if (pbr) {
            return true;
        }
        // BUILD 9.63: EMISSIVE (3) disqualifies too. Firestorm's
        // canRenderAsMask excludes only BLEND, but its caller
        // auto-masks material-free faces only; Phoenix invokes
        // this for material faces, where the 0.33 cutoff would
        // discard the skin the emissive mask is painted on
        // (alpha ~0 over skin, 255 on markings).
        return fromLegacy && (alphaMode == 1 || alphaMode == 3);
    }

    /**
     * BUILD 9.63: whether a face stages uLegacyEmissive = 1.
     * Legacy (not PBR, not shiny synthesis) alphaMode 3
     * (EMISSIVE), tint alpha 1, not highlight, pass 1 or 3.
     * Pass 2 (tint-partial / BLEND pool) never glows: Firestorm
     * compiles the alpha pool as BLEND, where getEmissive
     * returns only the fullbright flag. Future fullbright
     * plumbing enters here as max(texel.a, fullbright).
     */
    public static boolean legacyEmissiveEligible(boolean hasDraw, boolean pbr,
            boolean fromLegacy, int alphaMode, boolean tintAlphaIsOne,
            int passMask, boolean highlight) {
        return hasDraw && !pbr && fromLegacy && alphaMode == 3
                && tintAlphaIsOne && !highlight
                && (passMask == 1 || passMask == 3);
    }

    /**
     * BUILD 9.71: whether a face stages uFullbright = 1.
     * TE fullbright bit, gated by the Settings toggle
     * (gl_fullbright, default ON = Firestorm parity),
     * never on PBR faces (Firestorm disables the
     * fullbright checkbox for glTF) and never in the
     * selection highlight.
     */
    public static boolean fullbrightStaged(boolean settingEnabled,
            boolean faceFullbright, boolean pbr, boolean highlight) {
        return settingEnabled && faceFullbright && !pbr && !highlight;
    }

    /**
     * BUILD 9.71: uGlow staged for a face: TE glow scaled
     * by the Settings glow-strength selector value
     * (Firestorm RenderGlowStrength scale, default
     * 0.325). Highlight stages 0. This is the in-surface
     * emissive boost until the halo postprocess lands;
     * the same setting will drive halo strength.
     */
    public static float glowStaged(float teGlow, float strength,
            boolean highlight) {
        if (highlight || teGlow <= 0.0f || strength <= 0.0f) {
            return 0.0f;
        }
        return Math.min(teGlow, 1.0f) * strength;
    }

    /**
     * BUILD 9.31: the uAlphaCutoff to stage for a legacy /
     * shiny material face. materialCutoff is the record's
     * own staged value (legacy MASK cutoff, else -1 = no
     * discard). An auto-mask-routed face must additionally
     * cut at the mask-pool floor, so the staged value is
     * the max of the two; without this a qualifying
     * shiny/NONE face would enter the opaque pass with
     * cutoff -1 and draw its transparent texels solid.
     * Non-mask faces stage their material value unchanged.
     */
    public static float stagedCutoff(boolean autoMask, float materialCutoff) {
        return autoMask ? Math.max(materialCutoff, CUTOFF) : materialCutoff;
    }

    /**
     * Firestorm LLFace::canRenderAsMask qualifications, as
     * Phoenix can know them at classification time: texture
     * histogram qualifies, tint alpha is 1, glow is 0, not
     * rigged, no DISQUALIFYING material (materialDisqualifies
     * above: glTF/PBR or legacy BLEND/EMISSIVE -- shiny-only
     * and legacy NONE/MASK records qualify since 9.31),
     * and not the HUD pass (Firestorm: isHUDAttachment
     * never masks; Phoenix HUDs draw with pass mask 3, and
     * the 9.29 mipmap HUD fix is a hard fence -- HUD
     * classification is byte-identical to 9.29). Basic ES1
     * also never masks: its opaque pass disables the alpha
     * test, so a masked face would draw its transparent
     * texels solid; the ES1 transparent pass already
     * alpha-tests at 0.4, near Firestorm's 0.33.
     */
    /**
     * BUILD 9.73: whether a face in this pass writes depth.
     * Firestorm LLDrawPoolAlpha::forwardRender writes depth
     * only for the rigged alpha pass (and pre-water/impostor
     * special cases Phoenix has no equivalent of); the
     * regular non-rigged alpha pool depth-tests but does not
     * depth-write. Phoenix pass 2 wrote depth for every
     * blended face in reverse spatial order, so an authored
     * alpha-shell triangle (black RGB, mip-washed alpha)
     * submitted before the fixture's own alpha surface
     * occluded that surface by depth and read as a solid
     * black spike plane. Rigged faces keep depth-write
     * (LaraX sheer-layer fence, 9.34); opaque pass 1 and
     * HUD/highlight pass 3 are unchanged.
     */
    public static boolean alphaPoolDepthWrite(int passMask, boolean rigged) {
        return passMask != 2 || rigged;
    }

    public static boolean qualifies(boolean textureIsAlphaMask, boolean tintAlphaIsOne,
                                    float glow, boolean rigged, boolean materialDisqualifies,
                                    int passMask, boolean gl20) {
        return textureIsAlphaMask
                && tintAlphaIsOne
                && glow == 0.0f
                && !rigged
                && !materialDisqualifies
                && passMask != 3
                && gl20;
    }
}
