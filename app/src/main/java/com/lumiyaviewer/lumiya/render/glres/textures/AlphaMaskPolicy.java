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
     * BUILD 9.115: legacy BLEND with nothing to blend.
     * Firestorm getPoolTypeFromTE pools a legacy
     * DIFFUSE_ALPHA_MODE_BLEND face into POOL_ALPHA
     * only when alpha exists (tint alpha &lt; 1 or a
     * 4/2-component diffuse); with no alpha it falls
     * through to POOL_MATERIALS -- opaque, depth-write
     * on, normal/specular lit. Phoenix classified
     * every legacy BLEND face blended, so an opaque
     * cabinet face (alphaMode 1, normal/specular,
     * exponent 51) drew in pass 2 with depth-write
     * off and blend on: back/overlapping triangles
     * showed through in bin order -- the cabinet
     * triangle pattern. glTF BLEND is NOT covered:
     * Firestorm alpha-pools it unconditionally.
     * texAlpha/alphaOpaque are the holder verdicts
     * (alphaOpaque = alpha 255 at every texel, the
     * 9.34 no-transparency case). Tint-partial is
     * handled by the caller before this is consulted.
     */
    public static boolean legacyBlendOpaque(boolean pbr,
            boolean fromLegacy, int alphaMode,
            boolean texAlpha, boolean alphaOpaque) {
        return !pbr && fromLegacy && alphaMode == 1
                && (!texAlpha || alphaOpaque);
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
        /* BUILD 9.175: pass 3 (HUD) excluded. The
         * emissive arm forces fragment alpha 1 and
         * mixes by max(texel alpha, fullbright);
         * HUD staging forces fullbright 1 (9.142),
         * so a HUD section hidden by a transparent
         * texture drew solid. Classic HUD staging
         * (fullbright, alpha floor) already draws
         * visible HUD faces, Maitreya white pieces
         * included, and discards transparent texels.
         * Worn emissive skin is pass 1, unchanged. */
        return hasDraw && !pbr && fromLegacy && alphaMode == 3
                && tintAlphaIsOne && !highlight
                && passMask == 1;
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
     * BUILD 9.71, rescaled 9.77: uGlow staged for a face:
     * TE glow scaled by the selector's in-surface gain
     * (RenderSettings.glowSurfaceGain: Off 0 / Low 0.5 /
     * Default 1.0 / High 2.0), capped at 2.0 so the
     * shaders' additive term cannot exceed 2x diffuse
     * (the mix term already clamps to 1). Highlight
     * stages 0. This is the in-surface emissive boost
     * until the halo postprocess lands; the same
     * selector will drive halo strength there.
     */
    /**
     * BUILD 9.105: render mask for a tint-alpha-0 face.
     * Firestorm drops TE-alpha-0 faces from the alpha pool
     * unless glow > 0 (llvovolume alpha>0 || glow>0); the
     * seat prim's hidden faces and HUD alpha cuts are this
     * authored-hidden shape and must stay mask 0 / unfetched
     * (9.29 HUD fence). Glow faces route blended (2) in the
     * main passes -- the bind requests the diffuse and the
     * alpha floor discards the surface -- and opaque (1) in
     * the glow-source pass, whose uMatMode 4 emits
     * diffuse x texel.a x glow. Shadow casters never cast
     * for an invisible face; HUD pass 3 and ES1 (no halo)
     * keep mask 0. A selected alpha-0 face outlines in
     * pass 3 (highlight binds/requests, rim shaped by texel
     * alpha), bounded to the picked prim.
     */
    public static int tintAlphaZeroMask(float glow, int passMask,
            boolean gl20, boolean glowSource, boolean highlight,
            boolean shadowCaster) {
        if (highlight) {
            return 3;
        }
        if (shadowCaster || passMask == 3 || !gl20
                || !(glow > 0.0f)) {
            return 0;
        }
        return glowSource ? 1 : 2;
    }

    /**
     * BUILD 9.110: render mask for a tint-alpha-0 face
     * carrying a glTF/PBR record. Firestorm ignores TE
     * colour/alpha entirely when a glTF material is
     * present (llface.cpp colour = mBaseColor;
     * llvovolume.cpp "all other parameters ignored if
     * gltf material is present", pool by alphaMode
     * alone): creators author TE alpha 0 to hide the
     * legacy diffuse under PBR, so the 9.105
     * authored-hidden mask 0 must not apply -- it
     * starved the Yoshidino tail (23 worn MASK faces,
     * cutoff 1.0, tintAlpha 0, holder unloaded/
     * suppressed, maskApprox 0: never drawn, so the
     * bind that re-requests the base-colour texture
     * never ran and the flat baseColorFactor green
     * placeholder persisted). MASK/OPAQUE classify
     * opaque (1, cutoff staged in pass 1), BLEND
     * blended (2). Highlight keeps the outline (3);
     * shadow casters and the glow-source pass keep
     * the 9.105 tintAlphaZeroMask answers (an
     * invisible-by-factor face casts/emits nothing).
     * Non-PBR faces never reach here.
     */
    public static int pbrTintAlphaZeroMask(int alphaMode,
            float glow, int passMask, boolean gl20,
            boolean glowSource, boolean highlight,
            boolean shadowCaster) {
        if (highlight) {
            return 3;
        }
        if (shadowCaster || glowSource) {
            return tintAlphaZeroMask(glow, passMask, gl20,
                    glowSource, highlight, shadowCaster);
        }
        /* BUILD 9.175: HUD pass 3 keeps the
         * authored-hidden answer. A script hiding a
         * HUD section sets TE alpha 0; with Materials
         * off that raw alpha reaches classification
         * here and the PBR exception drew the section
         * (shader discard saved it only while the
         * classic arm staged the raw tint), and a
         * factor-alpha-0 BLEND/MASK record drew in
         * every mode. World passes 1/2 keep the
         * 9.110 hide-the-legacy-diffuse exception
         * exactly (Yoshidino tail); pass 3 is HUD /
         * highlight only and highlight returned
         * above. */
        if (passMask == 3) {
            return 0;
        }
        return alphaMode == 2 ? 2 : 1;
    }

    public static float glowStaged(float teGlow, float gain,
            boolean highlight) {
        if (highlight || teGlow <= 0.0f || gain <= 0.0f) {
            return 0.0f;
        }
        return Math.min(Math.min(teGlow, 1.0f) * gain, 2.0f);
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

    /**
     * BUILD 9.79: whether a texture may take the ASTC 6x6
     * encode. The single-partition/single-weight-plane
     * encoder couples alpha to RGB (transparency desk D:
     * accepted makeup/lace chains with alpha-err>40 on
     * 1.5-2.3% of texels, 4.35% of visible makeup texels
     * pushed below the 0.33 cutoff). 9.77 excluded only
     * histogram-mask textures, leaving precisely the
     * sheer makeup/lace class exposed. ASTC now requires
     * alpha that cannot be damaged: no alpha layer at
     * all, or an alpha channel that is 255 at every texel
     * (alphaOpaque -- endpoints stay at that alpha, the
     * axis has no alpha variance). Every other texture
     * falls to ETC2 EAC, whose dedicated alpha block the
     * desk measured exact-to-small on the same synthetics.
     */
    public static boolean astcEligible(boolean hasAlphaLayer,
                                       boolean alphaOpaque) {
        return !hasAlphaLayer || alphaOpaque;
    }

    /** Firestorm alpha-pool MINIMUM_ALPHA discard floor. */
    public static final float BLENDED_FLOOR = 0.004f;
    /** Historical Phoenix blended discard floor. */
    public static final float CLASSIC_FLOOR = 0.1f;

    /**
     * BUILD 9.79: the prim.fsh discard floor to stage for
     * a face (uAlphaFloor). Blended pass 2 gets Firestorm
     * parity 0.004 (lldrawpoolalpha MINIMUM_ALPHA; the
     * GL30 rigged prim_30 shader has always had it, every
     * other blended path discarded sheer/tattoo texels
     * below 0.1). Pass 3 (HUD attachments, non-rigged
     * worn, highlight) and pass 1 keep 0.1 exactly -- the
     * 9.29 HUD fence; the system avatar never stages the
     * uniform and the shader sentinel defaults it to 0.1.
     */
    public static float blendedAlphaFloor(int passMask,
                                          boolean highlight) {
        return passMask == 2 && !highlight
                ? BLENDED_FLOOR : CLASSIC_FLOOR;
    }

    /**
     * BUILD 9.79: basic ES1 alpha-test reference for a
     * blended face, or -1 to leave the staged state
     * untouched. Pass 2 (world blended pool) lowers the
     * historical GREATER 0.4 test to the 0.004 parity
     * floor; the caller restores GREATER 0.4 exactly
     * after the face. Pass 3 keeps 0.4 (HUD fence --
     * basic rigged/non-rigged worn share pass 3 and keep
     * the 0.4 sheer loss, documented residual), highlight
     * keeps 0.4 (selection shape), and opaque-classified
     * material faces keep the 9.53 state handling, which
     * takes precedence over this lowering.
     */
    public static float es1BlendedAlphaTestRef(int passMask,
            boolean highlight, boolean es1OpaqueClass) {
        return passMask == 2 && !highlight && !es1OpaqueClass
                ? BLENDED_FLOOR : -1.0f;
    }

    /**
     * BUILD 9.79: whether a face draws with backface
     * culling off -- glTF doubleSided, parsed since the
     * materials work (FaceMaterial.doubleSided) but never
     * consumed by the renderer, so double-sided
     * hair/clothing backfaces were culled on every tier
     * (Firestorm disables cull for them, lldrawpoolalpha).
     * Legacy/shiny records never carry it (false by
     * construction); the pbr term keeps that explicit.
     * The caller saves/restores the exact cull state.
     */
    public static boolean doubleSidedCullOff(boolean hasMaterial,
            boolean pbr, boolean doubleSided) {
        return hasMaterial && pbr && doubleSided;
    }

    /**
     * BUILD 9.79: rigged blended pass 2 runs at LEQUAL
     * (Firestorm ambient depth func; the 9.37 LaraX sheer
     * scope for ordinary worn rigged). Control-avatar
     * (animesh/linkset) pass 2 never got the scope, so a
     * coplanar sheer CAV layer depth-rejected against
     * its own pass-1 surface under LESS. Passes 1/3 and
     * basic ES1 are unchanged.
     */
    public static boolean riggedPass2Lequal(int passMask) {
        return passMask == 2;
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
