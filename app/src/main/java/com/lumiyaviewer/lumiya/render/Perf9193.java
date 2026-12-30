package com.lumiyaviewer.lumiya.render;

/* BUILD 9.193: multi-draw workaround. The
 * EXT_multi_draw_indirect extension is absent on
 * Nessa's S24 Ultra (9.192 Phase 5 census:
 * ES 3.1 yes, compute yes, timer yes, multi-draw
 * NO); a missing GPU extension cannot be added
 * in software. This build therefore attacks the
 * same submission cost by the routes that do
 * exist on the device, all fail-open and riding
 * Grouped rigged draw (default ON; OFF is exact
 * 9.190 submission, the A/B):
 *
 *  1. MERGE FURTHER. 9.192's stateSkipped stayed
 *     frozen in scan 59: the packet sort hash
 *     used texture/material OBJECT IDENTITY, so
 *     same-state fallback faces of one group
 *     sorted apart and never met. The sort hash
 *     is now value-based (colour, glow, texture
 *     params, material values), and adjacent
 *     sorted packets with identical exact state,
 *     same chunk/VAO/palette, same cull and
 *     CONTIGUOUS index ranges merge into one
 *     range draw. Exact same-static verification
 *     still gates every merge/skip; hash
 *     collisions only cost a check. Pass-1 opaque
 *     only; alpha-sensitive prims exact, blended
 *     pass 2 exact/ordered, so alpha order
 *     cannot change.
 *  2. NATIVE EXECUTOR + INDIRECT. Consecutive
 *     merged packets sharing chunk, staged state
 *     and cull form a batch. A validated
 *     primitive command buffer (DrawElements-
 *     IndirectCommand layout) is executed by a
 *     small JNI executor (liblumiyadrawexec, all
 *     shipped ABIs) in one JNI call: ES 3.1
 *     glDrawElementsIndirect per command where
 *     available, a single
 *     glMultiDrawElementsIndirectEXT where that
 *     extension IS present (resolved at runtime,
 *     census-probed), otherwise a native
 *     glDrawElements loop. Any load failure,
 *     validation failure or native error latches
 *     native off and the batch draws by the exact
 *     9.192 Java loop, counted. Single-draw
 *     batches stay Java (JNI would cost more).
 *     No compute shader ships: preparing 20-byte
 *     commands on GPU would add a dispatch +
 *     barrier per batch to save CPU writes of a
 *     few dozen bytes, and cannot be verified
 *     against Adreno sync behaviour in this A/B.
 *  3. PALETTE DIRTY RANGES. Scan 59: palette
 *     upload ~338 KB/frame (~35 MB/s at 103 FPS),
 *     the clearest remaining avatar cost. Each
 *     chunk now keeps its last uploaded palette;
 *     on pose change only the dirty joint range
 *     uploads (glBufferSubData, no orphan) when
 *     it is at most half the palette, otherwise
 *     the exact 9.192 orphan+full upload (AO
 *     poses move most joints, so full uploads
 *     remain common and are counted, not hidden).
 *     Pose-unchanged chunks already skipped
 *     upload entirely (9.191). Palette entry
 *     stays exact 112 B/joint; deriving the
 *     normal in shader was rejected (lighting
 *     approximation change beside this A/B).
 *
 * GL20/basic (A54) untouched: compiled packets
 * are GL30-only and native/indirect never runs
 * there. Impostors pure 9.144, HUD pass 3 and
 * the 9.29 mipmap fence untouched. Counters are
 * plain longs; the summary is read only by the
 * dev tool. */
public final class Perf9193 {
    private Perf9193() {
    }

    public static volatile boolean dumpEnabled9193;

    /* ---- merge / batch counters ---- */
    public static long packetsBefore9193;
    public static long packetsAfter9193;
    public static long mergeDrawsSaved9193;
    public static long batches9193;
    public static long batchDraws9193;
    public static long stateStaged9193;
    public static long stateSkipped9193;

    /* ---- executor counters ---- */
    public static long nativeBatches9193;
    public static long nativeDraws9193;
    public static long indirectDraws9193;
    public static long multiDraws9193;
    public static long javaDraws9193;
    public static long nativeFallbacks9193;
    public static long nativeLoadFail9193;
    public static long probes9193;
    public static long es31_9193;
    public static long multiExt9193;

    /* ---- palette counters ---- */
    public static long paletteBinds9193;
    public static long paletteUploads9193;
    public static long paletteFullUploads9193;
    public static long paletteDirtyUploads9193;
    public static long paletteUploadBytes9193;
    public static long paletteBytesSaved9193;
    public static long paletteDirtyJoints9193;
    public static long palettePoseSkips9193;

    public static final int MODE_JAVA_9193 = 0;
    public static final int MODE_NATIVE_9193 = 1;
    public static final int MODE_INDIRECT_9193 = 2;
    public static final int MODE_MULTI_9193 = 3;

    /* Pure seam: may two adjacent sorted packets
     * merge into one range draw? Only same chunk
     * (VAO+palette identity), value-hash equal AND
     * exact same state verified, same cull,
     * contiguous index ranges, neither suppressed.
     * Anything else keeps both draws. */
    public static boolean mergeable9193(
            boolean sameChunk, boolean hashEqual,
            boolean exactSameState, boolean sameCull,
            boolean contiguous,
            boolean anySuppressed) {
        return sameChunk && hashEqual
                && exactSameState && sameCull
                && contiguous && !anySuppressed;
    }

    /* Pure seam: batch submission mode. Native
     * only when loaded and not latched off;
     * multi-draw only when the extension entry
     * point resolved; indirect only on ES 3.1. */
    public static int batchMode9193(
            boolean nativeOk, boolean es31,
            boolean multiExt) {
        if (!nativeOk) {
            return MODE_JAVA_9193;
        }
        if (multiExt && es31) {
            return MODE_MULTI_9193;
        }
        if (es31) {
            return MODE_INDIRECT_9193;
        }
        return MODE_NATIVE_9193;
    }

    /* Write one DrawElementsIndirectCommand
     * (count, instanceCount=1, firstIndex,
     * baseVertex=0, baseInstance=0) into out. */
    public static void indirectCmd9193(int[] out,
            int off, int count, int firstIndex) {
        out[off] = count;
        out[off + 1] = 1;
        out[off + 2] = firstIndex;
        out[off + 3] = 0;
        out[off + 4] = 0;
    }

    /* Pure seam: validate a command buffer before
     * native/indirect submission. Every command
     * must be a single-instance range inside the
     * chunk index buffer. */
    public static boolean validateCmds9193(
            int[] cmds, int n, int maxIndexCount) {
        if (cmds == null || n <= 0
                || cmds.length < n * 5
                || maxIndexCount <= 0) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            int o = i * 5;
            int count = cmds[o];
            int first = cmds[o + 2];
            if (count <= 0 || cmds[o + 1] != 1
                    || first < 0
                    || cmds[o + 3] != 0
                    || cmds[o + 4] != 0
                    || (long) first + count
                            > maxIndexCount) {
                return false;
            }
        }
        return true;
    }

    /* Pure seam: dirty joint range between the
     * last uploaded palette and the new one.
     * Returns (first<<32)|last inclusive, or -1
     * when identical. Exact float comparison:
     * NaN counts dirty, -0.0 vs 0.0 counts clean
     * (same uploaded effect). */
    public static long dirtyRange9193(float[] prev,
            float[] cur, int entries,
            int floatsPerJoint) {
        if (prev == null || cur == null
                || entries <= 0
                || prev.length
                        < entries * floatsPerJoint
                || cur.length
                        < entries * floatsPerJoint) {
            return entries <= 0 ? -1L
                    : ((long) 0 << 32)
                            | (entries - 1);
        }
        int first = -1;
        int last = -1;
        for (int j = 0; j < entries; j++) {
            int o = j * floatsPerJoint;
            for (int k = 0; k < floatsPerJoint; k++) {
                if (prev[o + k] != cur[o + k]) {
                    if (first < 0) {
                        first = j;
                    }
                    last = j;
                    break;
                }
            }
        }
        if (first < 0) {
            return -1L;
        }
        return ((long) first << 32)
                | (last & 0xFFFFFFFFL);
    }

    /* Pure seam: dirty-range upload only when the
     * buffer already holds this skeleton's palette
     * (no orphan needed) and the dirty span is at
     * most half the palette; larger spans keep the
     * orphan+full upload so the driver never syncs
     * against in-flight draws for a small saving. */
    public static boolean useDirtyUpload9193(
            long dirtyBytes, long totalBytes,
            boolean bufferValid,
            boolean sameSkeleton) {
        return bufferValid && sameSkeleton
                && dirtyBytes > 0
                && totalBytes > 0
                && dirtyBytes * 2 <= totalBytes;
    }

    public static String summary9193() {
        return "packetsBefore=" + packetsBefore9193
                + " packetsAfter=" + packetsAfter9193
                + " mergeSaved="
                + mergeDrawsSaved9193
                + " batches=" + batches9193
                + " batchDraws=" + batchDraws9193
                + " stateStaged=" + stateStaged9193
                + " stateSkipped="
                + stateSkipped9193
                + " nativeBatches="
                + nativeBatches9193
                + " nativeDraws=" + nativeDraws9193
                + " indirectDraws="
                + indirectDraws9193
                + " multiDraws=" + multiDraws9193
                + " multiExt=" + multiExt9193
                + " es31=" + es31_9193
                + " javaDraws=" + javaDraws9193
                + " nativeFallbacks="
                + nativeFallbacks9193
                + " nativeLoadFail="
                + nativeLoadFail9193
                + " paletteBinds="
                + paletteBinds9193
                + " paletteUploads="
                + paletteUploads9193
                + " paletteFull="
                + paletteFullUploads9193
                + " paletteDirty="
                + paletteDirtyUploads9193
                + " paletteBytes="
                + paletteUploadBytes9193
                + " paletteBytesSaved="
                + paletteBytesSaved9193
                + " paletteDirtyJoints="
                + paletteDirtyJoints9193
                + " palettePoseSkips="
                + palettePoseSkips9193;
    }
}
