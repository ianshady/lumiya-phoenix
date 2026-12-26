package com.lumiyaviewer.lumiya.render;

/* BUILD 9.142: HUD material shading, Firestorm
 * parity. Symptom: Maitreya HUD alpha body pieces
 * grey/purple instead of white with Materials ON.
 *
 * Carrier: DrawablePrim.applyFaceMaterial staged
 * the lit material modes (uMatMode 2 legacy /
 * 1 PBR) in HUD pass 3 exactly as in the world.
 * HUD lighting is ambient 1 / diffuse 0
 * (initAllPrimPrograms(false)), so classic faces
 * already draw diffuse x tint exactly -- but the
 * material arms re-light from the face normal:
 * hemisphere ambient mix(0.55, 1.08, N.y) plus
 * specular/env terms (legacy) and sky-probe IBL
 * through the 0.8-scale tonemap (PBR). A white
 * HUD piece therefore shades grey, and the env
 * term tints it, depending only on its normal.
 *
 * Firestorm parity: a HUD attachment face that is
 * not PBR is forced FULLBRIGHT and its legacy
 * material never shades it (llvovolume.cpp:
 * isHUDAttachment() && !is_pbr sets
 * LLFace::FULLBRIGHT); PBR HUD faces draw through
 * dedicated HUD PBR programs
 * (gHUDPBROpaqueProgram / gHUDPBRAlphaProgram,
 * IS_HUD permutation), never the world deferred
 * PBR lighting. Phoenix has one prim program
 * family, so the equivalent staging is:
 * non-PBR HUD face -> classic uMatMode 0 with
 * uFullbright 1 (diffuse x tint, the exact
 * pre-materials HUD outcome); PBR HUD face ->
 * uMatMode 1 with uFullbright 1, which mixes the
 * lit result fully to base colour in every prim
 * shader (the dedicated-HUD-program outcome:
 * base colour, no world lighting, no tonemap
 * grey). Alpha floor (pass 3 = 0.1), staged
 * cutoff (-1 in pass 3), legacy-emissive staging
 * and glow staging are untouched, so HUD alpha
 * shape is byte-identical to 9.141 -- only the
 * RGB shading of material faces changes. The
 * 9.29 HUD mipmap/anisotropy fence is not in
 * this path at all.
 *
 * The gate is an explicit HUD flag
 * (RenderContext.hudAttachmentPass9142, set only
 * by DrawableHUD around its pass-3 draw), not
 * passMask 3 alone: pass 3 is overloaded (CAV
 * rigid fallback, glow-source non-rigged,
 * selection highlight) and those world faces
 * keep their lit material shading exactly.
 *
 * Counters count staged HUD faces by class, so
 * her scan separates "fix never engaged" (all
 * zero with the HUD open) from "engaged but
 * still wrong" (legacySuppressed climbing,
 * pieces still grey). Rig proof only; device
 * verdict is Nessa's. */
public final class Perf9142 {
    private Perf9142() {
    }

    /* hudMaterialMode9142 answers: EXISTING = the
     * pre-9.142 staging decides (world, highlight,
     * glow/caster arms upstream); CLASSIC = HUD
     * non-PBR, suppress legacy material; PBR_HUD =
     * HUD PBR through the fullbright-to-base
     * staging. Values match uMatMode where a mode
     * is forced. */
    public static final int MODE_EXISTING9142 = -1;
    public static final int MODE_CLASSIC9142 = 0;
    public static final int MODE_PBR_HUD9142 = 1;

    public static volatile long hudFaces9142;
    public static volatile long hudLegacySuppressed9142;
    public static volatile long hudPbr9142;
    public static volatile long hudClassic9142;

    /* BUILD 9.142 impostor quality (same build,
     * Nessa: incremental distance steps, full user
     * control of resolution/distances, 2 selectable
     * rules for the close/far range). Rule 1
     * (distance steps, default): snapshot width cap
     * is the close resolution at/inside the close
     * distance, the far resolution at/beyond the
     * far distance, and steps down/up in 32 px
     * increments between them. Rule 2 (fixed): one
     * fixed resolution cap at every distance.
     * Defaults (close 20 m / 256 px, far 80 m /
     * 64 px, fixed 128 px) approximate the old
     * screen-size sizing: the effective width is
     * the rule cap bounded by twice the on-screen
     * width (supersampling headroom, never an
     * unbounded FBO for a tiny distant billboard),
     * height follows the billboard aspect. This
     * only sizes the clothed snapshot: who is
     * full/impostor (cap, Adaptive grading,
     * simplified/names-only overflow, 20 m rule)
     * and the snapshot-failure fallback to the
     * full draw are untouched. Settings are read
     * live at capture; a signature change forces
     * recapture on the next impostor draw. */
    public static final int IMPOSTOR_RULE_STEPS9142 = 0;
    public static final int IMPOSTOR_RULE_FIXED9142 = 1;
    public static final int IMPOSTOR_BAND_CLOSE9142 = 0;
    public static final int IMPOSTOR_BAND_STEP9142 = 1;
    public static final int IMPOSTOR_BAND_FAR9142 = 2;
    public static final int IMPOSTOR_BAND_FIXED9142 = 3;
    public static final int IMPOSTOR_DEFAULT_CLOSE_DIST9142 = 20;
    public static final int IMPOSTOR_DEFAULT_CLOSE_RES9142 = 256;
    public static final int IMPOSTOR_DEFAULT_FAR_DIST9142 = 80;
    public static final int IMPOSTOR_DEFAULT_FAR_RES9142 = 64;
    public static final int IMPOSTOR_DEFAULT_FIXED_RES9142 = 128;

    public static volatile long impostorQualityCaptures9142;
    public static volatile long impostorClose9142;
    public static volatile long impostorStep9142;
    public static volatile long impostorFar9142;
    public static volatile long impostorFixed9142;
    public static volatile int impostorLastWidth9142;
    public static volatile int impostorLastHeight9142;
    public static volatile int impostorLastDist9142;
    public static volatile int impostorLastBand9142 = -1;

    /* Resolution clamp: 32..512 px in 32 px steps
     * (the FBO realloc quantum; 512x1024 worst
     * case per impostor bounds memory). */
    public static int clampImpostorResolution9142(int px) {
        int v = Math.max(32, Math.min(512, px));
        return Math.max(32, (v + 31) / 32 * 32);
    }

    public static int clampImpostorDistance9142(int m) {
        return Math.max(1, Math.min(512, m));
    }

    /* Which band a capture at this distance falls
     * in, for counters/scan. Fixed rule is its own
     * band at every distance. */
    public static int impostorBand9142(
            boolean stepsEnabled, float distM,
            int closeDistM, int farDistM) {
        if (!stepsEnabled) {
            return IMPOSTOR_BAND_FIXED9142;
        }
        int close = clampImpostorDistance9142(closeDistM);
        int far = clampImpostorDistance9142(farDistM);
        float d = Float.isNaN(distM) ? far : distM;
        if (d <= close) return IMPOSTOR_BAND_CLOSE9142;
        if (far <= close || d >= far) {
            return IMPOSTOR_BAND_FAR9142;
        }
        return IMPOSTOR_BAND_STEP9142;
    }

    /* Rule width cap before the on-screen bound.
     * Between close and far the cap interpolates
     * linearly and quantises to 32 px increments,
     * so quality steps gradually with distance
     * instead of jumping close->far. A far
     * distance at/inside the close distance is a
     * single step at the close distance (user
     * values are honoured, never a divide by
     * zero); inverted resolutions interpolate
     * upward just as faithfully. */
    public static int impostorRuleWidth9142(
            boolean stepsEnabled, float distM,
            int closeDistM, int closeResPx,
            int farDistM, int farResPx,
            int fixedResPx) {
        int closeRes = clampImpostorResolution9142(closeResPx);
        int farRes = clampImpostorResolution9142(farResPx);
        if (!stepsEnabled) {
            return clampImpostorResolution9142(fixedResPx);
        }
        int band = impostorBand9142(true, distM,
                closeDistM, farDistM);
        if (band == IMPOSTOR_BAND_CLOSE9142) return closeRes;
        if (band == IMPOSTOR_BAND_FAR9142) return farRes;
        int close = clampImpostorDistance9142(closeDistM);
        int far = clampImpostorDistance9142(farDistM);
        float t = (distM - close) / (float) (far - close);
        float w = closeRes + (farRes - closeRes) * t;
        return clampImpostorResolution9142(Math.round(w));
    }

    /* Effective snapshot width: rule cap bounded
     * by twice the on-screen width (min 64), so
     * defaults track the old screen-size sizing
     * while a raised cap still sharpens any
     * impostor large enough on screen to show
     * it. Never below 32, never above 512. */
    public static int impostorTargetWidth9142(
            boolean stepsEnabled, float distM,
            int closeDistM, int closeResPx,
            int farDistM, int farResPx,
            int fixedResPx, float rectWpx) {
        int rule = impostorRuleWidth9142(stepsEnabled,
                distM, closeDistM, closeResPx,
                farDistM, farResPx, fixedResPx);
        float screen = Float.isNaN(rectWpx) ? 32.0f : rectWpx;
        int bound = Math.max(64,
                (int) Math.ceil(screen * 2.0f / 32.0f) * 32);
        return Math.max(32, Math.min(rule, bound));
    }

    /* Height from the billboard aspect, 32 px
     * steps, 32..1024 (old cap was 512 tall at
     * 256 wide; 512 wide needs the taller cap to
     * keep the same aspect headroom). */
    public static int impostorTargetHeight9142(
            int texW, float rectWpx, float rectHpx) {
        float aspect = (rectWpx > 0.0f && rectHpx > 0.0f
                && !Float.isNaN(rectWpx)
                && !Float.isNaN(rectHpx))
                ? rectHpx / rectWpx : 2.0f;
        int h = Math.round(texW * aspect);
        h = Math.max(32, Math.min(1024, h));
        return Math.max(32, (h + 31) / 32 * 32);
    }

    /* Settings signature: any quality change
     * flips it, and DrawableAvatar forces a
     * recapture when it differs from the one the
     * live snapshot was captured under (live
     * where possible, no relog). */
    public static int impostorSettingsSignature9142(
            boolean stepsEnabled,
            int closeDistM, int closeResPx,
            int farDistM, int farResPx,
            int fixedResPx) {
        int sig = stepsEnabled ? 1 : 0;
        sig = sig * 31 + clampImpostorDistance9142(closeDistM);
        sig = sig * 31 + clampImpostorResolution9142(closeResPx);
        sig = sig * 31 + clampImpostorDistance9142(farDistM);
        sig = sig * 31 + clampImpostorResolution9142(farResPx);
        sig = sig * 31 + clampImpostorResolution9142(fixedResPx);
        return sig;
    }

    public static void noteImpostorCapture9142(
            int band, int texW, int texH, float distM) {
        impostorQualityCaptures9142++;
        if (band == IMPOSTOR_BAND_CLOSE9142) {
            impostorClose9142++;
        } else if (band == IMPOSTOR_BAND_STEP9142) {
            impostorStep9142++;
        } else if (band == IMPOSTOR_BAND_FAR9142) {
            impostorFar9142++;
        } else {
            impostorFixed9142++;
        }
        impostorLastWidth9142 = texW;
        impostorLastHeight9142 = texH;
        impostorLastDist9142 = Math.round(distM);
        impostorLastBand9142 = band;
    }

    /* Decision seam: which material staging a face
     * gets. Only a genuine HUD attachment draw
     * (hudFlag, pass 3, not highlight) is forced;
     * every other pass-3 user (CAV fallback, glow
     * source, highlight) and every world pass
     * keeps the existing staging. PBR keeps its
     * mode only while Materials shading is on --
     * with Materials off it already staged classic
     * and still does. Legacy/shiny/no-record HUD
     * faces are classic either way. */
    public static int hudMaterialMode9142(
            boolean hudFlag, int passMask,
            boolean highlight,
            boolean materialsEnabled,
            boolean hasDraw, boolean pbr) {
        if (!hudFlag || passMask != 3 || highlight) {
            return MODE_EXISTING9142;
        }
        if (hasDraw && pbr && materialsEnabled) {
            return MODE_PBR_HUD9142;
        }
        return MODE_CLASSIC9142;
    }

    /* Whether the face stages uFullbright 1 from
     * the HUD rule alone (Firestorm FULLBRIGHT
     * state is unconditional for non-PBR HUD; the
     * PBR HUD program is likewise unlit by world
     * lighting). Not gated on the gl_fullbright
     * toggle: classic HUD faces already drew
     * unlit under ambient 1 / diffuse 0 whatever
     * that toggle said, and gating would bring
     * the grey back for toggle-off users. */
    public static boolean hudFullbright9142(
            boolean hudFlag, int passMask,
            boolean highlight) {
        return hudFlag && passMask == 3 && !highlight;
    }

    public static long totalEvents() {
        return hudFaces9142;
    }

    public static void resetForTest() {
        hudFaces9142 = 0L;
        hudLegacySuppressed9142 = 0L;
        hudPbr9142 = 0L;
        hudClassic9142 = 0L;
        impostorQualityCaptures9142 = 0L;
        impostorClose9142 = 0L;
        impostorStep9142 = 0L;
        impostorFar9142 = 0L;
        impostorFixed9142 = 0L;
        impostorLastWidth9142 = 0;
        impostorLastHeight9142 = 0;
        impostorLastDist9142 = 0;
        impostorLastBand9142 = -1;
    }

    public static long totalImpostorQualityEvents() {
        return impostorQualityCaptures9142;
    }

    public static String impostorQualitySummary() {
        String band = impostorLastBand9142
                == IMPOSTOR_BAND_CLOSE9142 ? "close"
                : impostorLastBand9142
                == IMPOSTOR_BAND_STEP9142 ? "step"
                : impostorLastBand9142
                == IMPOSTOR_BAND_FAR9142 ? "far"
                : impostorLastBand9142
                == IMPOSTOR_BAND_FIXED9142 ? "fixed"
                : "none";
        return "impostorQuality9142 captures="
                + impostorQualityCaptures9142
                + " close=" + impostorClose9142
                + " step=" + impostorStep9142
                + " far=" + impostorFar9142
                + " fixed=" + impostorFixed9142
                + " last=" + impostorLastWidth9142
                + "x" + impostorLastHeight9142
                + " band=" + band
                + " dist=" + impostorLastDist9142 + "m";
    }

    public static String fixSummary() {
        return "hudMaterial9142 hudFaces="
                + hudFaces9142
                + " legacySuppressed="
                + hudLegacySuppressed9142
                + " pbrHud=" + hudPbr9142
                + " classic=" + hudClassic9142;
    }
}
