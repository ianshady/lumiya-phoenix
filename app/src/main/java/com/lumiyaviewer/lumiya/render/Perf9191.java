package com.lumiyaviewer.lumiya.render;

/* BUILD 9.191 Phase 2: outfit compilation.
 *
 * Phase 1 (9.190) left palette binds/uploads at
 * draw granularity: Nessa's scan 56 showed ~110
 * palette binds/frame, 57 recomputes and 168.6
 * KiB/frame of palette upload, with avatar CPU
 * submission dominant. Phase 2 compiles one
 * avatar's ordinary rigged outfit (GL30, scene
 * pass 1 only) into mega vertex/index buffers:
 *
 * - Faces from every ordinary rigged prim of the
 *   avatar partition into material groups by the
 *   exact static submission state the 9.125/9.164
 *   batch plan groups on (colour, glow, fullbright,
 *   diffuse texture params, UV matrix, identical
 *   material record + map holders), now across
 *   prims. Per frame each group re-verifies
 *   classification exactly as grouped rigged does
 *   (mask agreement, auto-mask agreement, no
 *   placeholder suppression, no live media,
 *   material-map loaded agreement, material groups
 *   under the 9.164 wide toggle); a group that
 *   disagrees falls back to per-face range draws
 *   over the compiled buffers with each face's own
 *   state staged, and a homogeneous blended-only
 *   group is skipped in pass 1. Blended pass 2
 *   (alpha order + scoped LEQUAL, LaraX sheer) is
 *   the exact prior per-prim path, untouched.
 * - Packed interleaved vertex, 32 B (was 52 B
 *   across four buffers): float3 position with the
 *   mesh bind-shape baked in (float precision kept;
 *   no local-origin quantisation), snorm8x4 normal
 *   with the bind-shape inverse-transpose baked in,
 *   float2 UV (float kept: the 9.29 high-repeat UV
 *   fence forbids half UVs, whose error at repeat
 *   256 would reach a quarter tile), ubyte4 joint
 *   indices into the chunk palette, ubyte4
 *   normalised weights quantised by largest
 *   remainder so the weight sum is preserved to
 *   1/255 (never renormalised to 1: a vertex whose
 *   weights sum to 0.98 keeps summing to 0.98).
 *   A vertex with a weight outside [0,1] or a
 *   non-finite component makes its whole prim
 *   ineligible; that prim draws exact per-face.
 * - One skinning palette per chunk instead of per
 *   mesh: palette entries are (skeleton joint,
 *   inverse-bind matrix) pairs deduplicated by
 *   exact float equality across the outfit, so
 *   pieces rigged to the same rest pose share
 *   entries. Chunks cap at 256 entries (the
 *   declared SkinPaletteData block; no shader
 *   change, ubyte joint indices stay valid) and
 *   pack prims greedily in attachment order.
 *   Palette math is Perf9190.computePalette9190
 *   exactly, once per chunk per pose.
 * - Exact-duplicate vertex welding within each
 *   face (packed-byte identity) and degenerate
 *   triangle removal after welding. Face index
 *   ranges are retained, so every compiled range
 *   maps back to its prim/face; picking, edit,
 *   contents and colour/texture side apply run on
 *   the untouched per-prim path.
 * - Compilation runs on a background thread;
 *   while it runs (and on any disagreement) the
 *   exact 9.190 path draws. The compiled outfit is
 *   keyed on the identity list of ordinary
 *   DrawablePrims: a TE/material/LOD change builds
 *   a fresh DrawablePrim, an outfit change changes
 *   the list, so either invalidates by construction.
 *   Texture/material loaded-state changes do not
 *   rebuild geometry; they flow through the
 *   per-frame group verification, as grouped rigged
 *   already handles them. Shape/deformer changes
 *   only move the pose, which the per-chunk palette
 *   recomputes from, exactly as 9.190 did per mesh.
 *
 * Gating: no new toggle. Compiled submission rides
 * the existing Grouped rigged draw toggle
 * (gl_rigged_group_draw, default ON, Graphics and
 * performance -> Performance optimisations -> Fast
 * draw); OFF is the exact 9.190 submission, which
 * is the A/B. GL20/basic (Galaxy A54 tier) never
 * enters: the exact prior path there is untouched.
 * Shadow-caster and glow-source passes, HUD pass 3
 * (9.29 fence), worn animated linksets (control
 * avatar route), placed animesh, flexi, particles
 * and media faces (per-face fallback) keep their
 * exact prior submission. Impostor capture draws
 * through the same DrawableAttachments pass, so a
 * compiled outfit also cheapens capture; the
 * snapshot content and cadence are pure 9.144.
 *
 * Counters are plain longs (Perf9190 pattern); the
 * outfit9191 summary string is read only by the
 * dev tool and is absent from clean dex. */
public final class Perf9191 {
    private Perf9191() {
    }

    /* Dev tool only; clean builds never set it. */
    public static volatile boolean dumpEnabled9191;

    /* BUILD 9.192: 44 B (float4 weights restored;
     * ubyte quantisation could z-fight coplanar
     * alpha layers -- Perf9192). Layout offsets
     * unchanged: pos 0, normal 12, UV 16, joints
     * 24, weights 28 (float4 to 44). */
    public static final int BYTES_PER_VERTEX_9191 = 44;
    public static final int MAX_PALETTE_9191 = 256;
    public static final int MAX_CHUNK_VERTS_9191 =
            262144;

    /* Group outcomes (groupOutcome9191). */
    public static final int GROUP_DRAW_9191 = 0;
    public static final int GROUP_SKIP_9191 = 1;
    public static final int GROUP_FALLBACK_9191 = 2;

    /* Fallback / bypass reasons. */
    public static final int FB_MASK_9191 = 0;
    public static final int FB_AUTO_9191 = 1;
    public static final int FB_SUPPRESSED_9191 = 2;
    public static final int FB_MEDIA_9191 = 3;
    public static final int FB_MAPS_9191 = 4;
    public static final int FB_WIDE_9191 = 5;
    public static final int FB_MIXED_9191 = 6;
    public static final int FB_EXCLUDED_9191 = 7;

    public static long compiledDraws9191;
    public static long compiledGroups9191;
    public static long compiledFaces9191;
    public static long groupDraws9191;
    public static long groupFaces9191;
    public static long faceFallbackDraws9191;
    public static long skippedGroups9191;
    public static long skippedFaces9191;
    public static long paletteBinds9191;
    public static long paletteUploads9191;
    public static long paletteUploadBytes9191;
    public static long rebuilds9191;
    public static long rebuildMs9191;
    public static long lastRebuildMs9191;
    public static long compileFails9191;
    public static long bypassCompiling9191;
    public static long bypassToggle9191;
    public static long bypassPass9191;
    public static long bypassBudget9191;
    public static long excludedPrims9191;
    public static long exactExcludedDraws9191;
    public static long packedVerts9191;
    public static long weldedVerts9191;
    public static long degenerateTris9191;
    public static long chunks9191;
    public static long paletteEntries9191;
    public static final long[] fallbackReasons9191 =
            new long[8];

    /* Pure seam: may the compiled outfit submit at
     * all this frame? GL30 scene pass 1 only, under
     * the grouped-rigged toggle; shadow/glow keep
     * exact submission. */
    public static boolean outfitEligible9191(
            boolean groupedEnabled, boolean hasGL30,
            boolean shadowCasterPass,
            boolean glowSourcePass, int ordinaryCount) {
        return groupedEnabled && hasGL30
                && !shadowCasterPass && !glowSourcePass
                && ordinaryCount > 0;
    }

    /* Pure seam: one compiled group's fate this
     * frame. DRAW only when every face classifies
     * into pass 1 with the head's mask and auto-mask
     * verdict, none is placeholder-suppressed or
     * live media, material maps agree on loaded
     * state, and material groups have the wide
     * toggle. SKIP when no face classifies into
     * pass 1 (homogeneous blended group: pass 2
     * owns it, exact path). Anything else falls
     * back to per-face range draws. */
    public static int groupOutcome9191(
            boolean allPass1, boolean anyPass1,
            boolean masksAgree, boolean autoAgree,
            boolean anySuppressed, boolean anyLiveMedia,
            boolean mapsAgree, boolean materialGroup,
            boolean wideEnabled) {
        if (!anyPass1) {
            return GROUP_SKIP_9191;
        }
        if (allPass1 && masksAgree && autoAgree
                && !anySuppressed && !anyLiveMedia
                && mapsAgree
                && (!materialGroup || wideEnabled)) {
            return GROUP_DRAW_9191;
        }
        return GROUP_FALLBACK_9191;
    }

    /* Pure seam: chunk packing bound. A prim alone
     * in a chunk may exceed the vertex cap (it must
     * go somewhere) but never the palette cap: a
     * single mesh's used joints are capped at 256
     * by the mesh parser, and deduplication only
     * shrinks that. */
    public static boolean chunkFits9191(
            int paletteEntriesAfter, int vertsAfter,
            boolean primAlone) {
        if (paletteEntriesAfter > MAX_PALETTE_9191) {
            return false;
        }
        return primAlone
                || vertsAfter <= MAX_CHUNK_VERTS_9191;
    }

    /* Quantise four skin weights to ubyte4 by
     * largest remainder, preserving the sum to
     * 1/255. Returns false (prim ineligible, exact
     * path) when any weight is non-finite or
     * outside [0,1]: packed normalised bytes cannot
     * represent it and silently clamping would move
     * vertices. Zero weights stay zero, so the
     * shader's zero-weight palette reads behave
     * exactly as 9.190. */
    public static boolean packWeights9191(
            float w0, float w1, float w2, float w3,
            byte[] out, int off) {
        float[] w = {w0, w1, w2, w3};
        int[] q = new int[4];
        float[] rem = new float[4];
        float sum = 0.0f;
        int qsum = 0;
        for (int i = 0; i < 4; i++) {
            if (!(w[i] >= 0.0f && w[i] <= 1.0f)) {
                return false;
            }
            sum += w[i];
            float scaled = w[i] * 255.0f;
            q[i] = (int) scaled;
            rem[i] = scaled - q[i];
            qsum += q[i];
        }
        int target = Math.round(sum * 255.0f);
        if (target > 255) {
            target = 255;
        }
        while (qsum < target) {
            int best = -1;
            for (int i = 0; i < 4; i++) {
                if (q[i] < 255 && (best < 0
                        || rem[i] > rem[best])) {
                    best = i;
                }
            }
            if (best < 0) {
                break;
            }
            q[best]++;
            rem[best] = -1.0f;
            qsum++;
        }
        for (int i = 0; i < 4; i++) {
            out[off + i] = (byte) q[i];
        }
        return true;
    }

    /* Pack a normal as snorm8x3 (+0 pad). The input
     * is the bind-normal-transformed normal; it is
     * normalised here so quantisation error is
     * angular only (<= ~0.6 degrees). A zero or
     * non-finite normal packs as +Z, matching the
     * fail-open identity-normal spirit of 9.190
     * (never a NaN normal). */
    public static void packNormal9191(
            float nx, float ny, float nz,
            byte[] out, int off) {
        float len = (float) Math.sqrt(
                nx * nx + ny * ny + nz * nz);
        if (!(len > 0.0f)
                || Float.isInfinite(len)) {
            nx = 0.0f;
            ny = 0.0f;
            nz = 1.0f;
            len = 1.0f;
        }
        out[off] = snorm9191(nx / len);
        out[off + 1] = snorm9191(ny / len);
        out[off + 2] = snorm9191(nz / len);
        out[off + 3] = 0;
    }

    private static byte snorm9191(float v) {
        int q = Math.round(v * 127.0f);
        if (q > 127) q = 127;
        if (q < -127) q = -127;
        return (byte) q;
    }

    public static String summary9191() {
        StringBuilder sb = new StringBuilder();
        sb.append("compiledDraws=").append(compiledDraws9191)
            .append(" groups=").append(compiledGroups9191)
            .append(" faces=").append(compiledFaces9191)
            .append(" groupDraws=").append(groupDraws9191)
            .append(" groupFaces=").append(groupFaces9191)
            .append(" drawsSaved=").append(Math.max(0L,
                    groupFaces9191 - groupDraws9191))
            .append(" faceFallbackDraws=")
            .append(faceFallbackDraws9191)
            .append(" skippedGroups=")
            .append(skippedGroups9191)
            .append(" skippedFaces=")
            .append(skippedFaces9191)
            .append(" paletteBinds=")
            .append(paletteBinds9191)
            .append(" paletteUploads=")
            .append(paletteUploads9191)
            .append(" paletteUploadBytes=")
            .append(paletteUploadBytes9191)
            .append(" rebuilds=").append(rebuilds9191)
            .append(" rebuildMs=").append(rebuildMs9191)
            .append(" lastRebuildMs=")
            .append(lastRebuildMs9191)
            .append(" compileFails=")
            .append(compileFails9191)
            .append(" bypassCompiling=")
            .append(bypassCompiling9191)
            .append(" bypassToggle=")
            .append(bypassToggle9191)
            .append(" bypassPass=")
            .append(bypassPass9191)
            .append(" bypassBudget=")
            .append(bypassBudget9191)
            .append(" excludedPrims=")
            .append(excludedPrims9191)
            .append(" exactExcludedDraws=")
            .append(exactExcludedDraws9191)
            .append(" packedVerts=")
            .append(packedVerts9191)
            .append(" weldedVerts=")
            .append(weldedVerts9191)
            .append(" degenerateTris=")
            .append(degenerateTris9191)
            .append(" chunks=").append(chunks9191)
            .append(" paletteEntries=")
            .append(paletteEntries9191)
            .append(" bytesPerVertex=")
            .append(BYTES_PER_VERTEX_9191)
            .append(" fbMask=")
            .append(fallbackReasons9191[FB_MASK_9191])
            .append(" fbAuto=")
            .append(fallbackReasons9191[FB_AUTO_9191])
            .append(" fbSuppressed=")
            .append(fallbackReasons9191[FB_SUPPRESSED_9191])
            .append(" fbMedia=")
            .append(fallbackReasons9191[FB_MEDIA_9191])
            .append(" fbMaps=")
            .append(fallbackReasons9191[FB_MAPS_9191])
            .append(" fbWide=")
            .append(fallbackReasons9191[FB_WIDE_9191])
            .append(" fbMixed=")
            .append(fallbackReasons9191[FB_MIXED_9191])
            .append(" fbExcluded=")
            .append(fallbackReasons9191[FB_EXCLUDED_9191]);
        return sb.toString();
    }
}
