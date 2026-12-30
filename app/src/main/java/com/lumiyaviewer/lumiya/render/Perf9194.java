package com.lumiyaviewer.lumiya.render;

/* BUILD 9.194: crowd submission round 2, from
 * scan 61 (9.193-dev, ElvenMyst crowd): the
 * native helper ran clean but covered only a
 * small share of avatar drawing -- most went
 * through the older Java path, mainly the
 * alpha-sensitive / exact-path pieces that
 * 9.192 excluded whole-prim to protect the
 * device-confirmed alpha fix. Palette uploads
 * stayed large (most full: one dirty SPAN
 * covers nearly the whole palette when an AO
 * pose moves joints at both ends), and
 * allocation churn stayed high in the avatar
 * path. This build, all riding Grouped rigged
 * draw (Settings -> Graphics and performance
 * -> Performance optimisations -> Fast draw,
 * default ON, live; OFF is exact 9.190, the
 * A/B -- no new toggle):
 *
 *  1. ALPHA PIECES AS ORDERED PACKETS. Alpha
 *     exclusion is per FACE, not per prim: the
 *     opaque faces of an alpha prim join the
 *     compiled opaque packets, and each
 *     alpha-sensitive pass-1 face becomes an
 *     ordered packet drawn after the compiled
 *     opaque packets (body depth first, then
 *     layer -- the 9.192 order) in exact
 *     prim order then face order, never
 *     sorted, never merged across a state
 *     change. Staging is the exact compiled
 *     staging (autoMask=false, Perf9192) over
 *     the position-exact 44 B compiled
 *     geometry, so sheer/lace/LaraX identity
 *     is the device-confirmed 9.192 look;
 *     consecutive same-chunk/same-state/
 *     same-cull alpha packets batch through
 *     the 9.193 native/indirect executor.
 *     Blended pass 2 + scoped LEQUAL, HUD
 *     pass 3, shadow/glow bypass and the 9.29
 *     mipmap fence are untouched. A prim with
 *     texture animation, a live-media face, or
 *     no compiled chunk still draws whole-prim
 *     exact, as in 9.193.
 *  2. PALETTE DIRTY RUNS. Instead of one dirty
 *     span, the upload is the set of dirty
 *     joint RUNS (clean gaps skipped), gated
 *     to total dirty bytes at most half the
 *     palette -- the same no-orphan safety
 *     gate as 9.193, now reachable when dirty
 *     joints are sparse across a wide span.
 *     Larger dirty totals keep the exact
 *     orphan + full upload. Pose-unchanged
 *     chunks still upload nothing, and an
 *     identical palette still uploads nothing.
 *  3. ALLOCATION REUSE in the avatar path:
 *     per-avatar prim/object arrays, the
 *     excluded/alpha face flags and the group
 *     verify masks are reusable scratch, not
 *     per-frame allocations. Unconditional
 *     reuse of this build's own arrays only;
 *     no GC-toggle default changes.
 *
 * GL20/basic (A54) untouched: compiled packets
 * are GL30-only. Impostors pure 9.144 (clothed,
 * never naked), far-object billboards never
 * reintroduced, Face verdict cache / Fast
 * opaque / static merge defaults untouched.
 * Counters are plain longs; the summary is
 * read only by the dev tool. */
public final class Perf9194 {
    private Perf9194() {
    }

    public static volatile boolean dumpEnabled9194;

    /* ---- alpha packet counters ---- */
    public static long alphaPackets9194;
    public static long alphaPacketDraws9194;
    public static long alphaNativeDraws9194;
    public static long alphaJavaDraws9194;
    public static long alphaBatches9194;
    public static long alphaStateStaged9194;
    public static long alphaStateSkipped9194;
    public static long alphaSuppressed9194;
    public static long alphaPrimsPacketised9194;
    public static long alphaOpaqueFacesCompiled9194;
    public static long alphaExactFallbackPrims9194;

    /* ---- palette run counters ---- */
    public static long paletteRunUploads9194;
    public static long paletteRuns9194;
    public static long paletteRunBytes9194;
    public static long paletteRunBytesSaved9194;
    public static long paletteDirtyJoints9194;
    public static long paletteIdenticalSkips9194;

    /* ---- allocation reuse counters ---- */
    public static long scratchReuse9194;
    public static long scratchGrow9194;

    /* Pure seam: may an alpha-sensitive pass-1
     * face ride the ordered packet path? Only
     * when its prim is compiled (chunk exists),
     * not texture-animated, no live-media face
     * on the prim, and the face is pass-1
     * alpha-sensitive (class 1 auto-mask or 2
     * classification cutoff). Blended faces
     * (class 3) are pass 2 and never packetise;
     * opaque faces (class 0) take the normal
     * compiled opaque path, not this one. */
    public static boolean alphaPacket9194(
            boolean primCompiled,
            boolean primAnimated,
            boolean primLiveMedia,
            int alphaClass) {
        return primCompiled && !primAnimated
                && !primLiveMedia
                && (alphaClass == 1
                        || alphaClass == 2);
    }

    /* Pure seam: may two consecutive ordered
     * alpha packets share one native batch?
     * Only same chunk (VAO+palette identity),
     * exact same state verified, same cull,
     * neither suppressed -- and adjacency in
     * exact order is preserved by construction
     * (the caller never reorders). Ranges need
     * not be contiguous: each packet keeps its
     * own indirect command. */
    public static boolean alphaBatchable9194(
            boolean sameChunk,
            boolean exactSameState,
            boolean sameCull,
            boolean anySuppressed) {
        return sameChunk && exactSameState
                && sameCull && !anySuppressed;
    }

    /* Pure seam: dirty joint runs between the
     * last uploaded palette and the new one.
     * Writes (firstJoint, jointCount) pairs into
     * out (capacity 2*entries) and returns the
     * run count, or -1 when identical, or -2
     * when the inputs cannot be trusted (caller
     * full-uploads). Exact float comparison:
     * NaN counts dirty, -0.0 vs 0.0 counts clean
     * (same uploaded effect), matching 9.193. */
    public static int dirtyRuns9194(float[] prev,
            float[] cur, int entries,
            int floatsPerJoint, int[] out) {
        if (entries <= 0) {
            return -1;
        }
        if (prev == null || cur == null
                || out == null
                || prev.length
                        < entries * floatsPerJoint
                || cur.length
                        < entries * floatsPerJoint
                || out.length < entries * 2) {
            return -2;
        }
        int runs = 0;
        int runStart = -1;
        for (int j = 0; j < entries; j++) {
            int o = j * floatsPerJoint;
            boolean dirty = false;
            for (int k = 0; k < floatsPerJoint; k++) {
                if (prev[o + k] != cur[o + k]) {
                    dirty = true;
                    break;
                }
            }
            if (dirty && runStart < 0) {
                runStart = j;
            } else if (!dirty && runStart >= 0) {
                out[runs * 2] = runStart;
                out[runs * 2 + 1] = j - runStart;
                runs++;
                runStart = -1;
            }
        }
        if (runStart >= 0) {
            out[runs * 2] = runStart;
            out[runs * 2 + 1] = entries - runStart;
            runs++;
        }
        return runs == 0 ? -1 : runs;
    }

    /* Total dirty joints across runs. */
    public static int dirtyJointTotal9194(
            int[] runs, int runCount) {
        int total = 0;
        for (int i = 0; i < runCount; i++) {
            total += runs[i * 2 + 1];
        }
        return total;
    }

    /* Pure seam: run upload only when the buffer
     * already holds this skeleton's palette (no
     * orphan needed) and total dirty bytes are
     * at most half the palette -- the 9.193
     * no-sync safety gate, applied to the run
     * total instead of the span. */
    public static boolean useRunUpload9194(
            long dirtyBytes, long totalBytes,
            boolean bufferValid,
            boolean sameSkeleton) {
        return bufferValid && sameSkeleton
                && dirtyBytes > 0
                && totalBytes > 0
                && dirtyBytes * 2 <= totalBytes;
    }

    public static String summary9194() {
        return "alphaPackets=" + alphaPackets9194
                + " alphaDraws="
                + alphaPacketDraws9194
                + " alphaNative="
                + alphaNativeDraws9194
                + " alphaJava="
                + alphaJavaDraws9194
                + " alphaBatches="
                + alphaBatches9194
                + " alphaStaged="
                + alphaStateStaged9194
                + " alphaSkipped="
                + alphaStateSkipped9194
                + " alphaSuppressed="
                + alphaSuppressed9194
                + " alphaPrims="
                + alphaPrimsPacketised9194
                + " alphaOpaqueCompiled="
                + alphaOpaqueFacesCompiled9194
                + " alphaExactFallback="
                + alphaExactFallbackPrims9194
                + " paletteRunUploads="
                + paletteRunUploads9194
                + " paletteRuns=" + paletteRuns9194
                + " paletteRunBytes="
                + paletteRunBytes9194
                + " paletteRunSaved="
                + paletteRunBytesSaved9194
                + " paletteDirtyJoints="
                + paletteDirtyJoints9194
                + " paletteIdentical="
                + paletteIdenticalSkips9194
                + " scratchReuse="
                + scratchReuse9194
                + " scratchGrow=" + scratchGrow9194;
    }
}
