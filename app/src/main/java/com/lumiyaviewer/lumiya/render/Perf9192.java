package com.lumiyaviewer.lumiya.render;

/* BUILD 9.192: alpha-layer fix + Phase 3 packet
 * submission + measured-safe Phase 4/5 subsets.
 *
 * ALPHA (convicted in code): the 9.191 compiled
 * path staged every face through
 * stageRiggedFaceState9173, which passes the
 * face's auto-mask verdict into applyFaceMaterial
 * and therefore stages uAlphaCutoff=0.33 for
 * auto-mask faces. The exact rigged loop
 * (DrawRigged30, the 9.190 OFF path) deliberately
 * passes autoMask=false: rigged staging stages
 * the classification cutoff alone (9.170 note in
 * the loop). A sheer/lace face classified pass 1
 * by auto-mask therefore discarded every texel
 * below 0.33 in the compiled path where the exact
 * path drew it, and drew the rest solid in the
 * opaque program: blotchy grey/black patches near,
 * mip-averaged patches far -- Nessa's Belmont
 * screenshot. Grouped rigged (9.173) shares the
 * staging helper, but a sheer prim whose faces do
 * not form a same-state group never took it in
 * 9.190; outfit compilation grouped/fell back
 * EVERY face through it, across prims. Fix, three
 * layers, all fail-open:
 *  1. Compiled staging is now exact: autoMask
 *     false, identical to DrawRigged30.
 *  2. Any prim with an alpha-sensitive face
 *     (auto-mask pass 1, classification cutoff
 *     >= 0, or any blended face) is excluded from
 *     compiled submission per frame and drawn by
 *     the exact per-prim path after the compiled
 *     opaque packets (body depth first, then the
 *     layer; blended pass 2 + LEQUAL untouched).
 *     Group order, weld and packed-normal effects
 *     therefore cannot touch alpha layers at all.
 *  3. Packed weights are float4 again (44 B
 *     vertex, was 32 B): ubyte weight quantisation
 *     could shift a compiled body surface by
 *     sub-millimetres against a coplanar exact
 *     sheer layer and z-fight it in patches.
 *     Compiled geometry is now position-exact
 *     against the exact path (float position/UV/
 *     weights, exact joints; only the snorm8
 *     normal remains, lighting-only, <= ~0.6 deg).
 *     The outfit CPU win (groups, one palette per
 *     chunk, packets) is unchanged; vertex fetch
 *     rises 32->44 B, still under the exact 52 B.
 *
 * PHASE 3 PACKETS: compiled pass-1 groups and
 * per-face fallbacks become draw packets
 * (chunk/VAO + palette, index range, head-face
 * state, cull state, 64-bit sort key). Per avatar
 * draw, packets are verified first (mask/auto/
 * suppression/media/maps, exactly as 9.191), then
 * sorted by key (chunk, state hash, index offset)
 * and submitted by a Java packet executor over
 * primitive arrays: no per-draw allocation,
 * iterators or boxing in the executor; chunk
 * VAO/palette binds and face-state staging are
 * skipped when the sorted neighbour already holds
 * them (state shadow). Sorting is confined to
 * pass-1 opaque packets (alpha-sensitive prims
 * are exact, blended pass 2 is exact and ordered,
 * so no alpha order can change). Native JNI
 * executor: DEFERRED, honestly -- the Java
 * executor removes the same redundant GL calls;
 * a native command buffer cannot be verified
 * against Adreno driver behaviour in this build
 * and would add an unverifiable failure mode to
 * the alpha fix's A/B. Indirect/multi-draw: not
 * used (no capability-gated path shipped; census
 * counter only, Phase 5). Rides Grouped rigged
 * draw; OFF is exact 9.190 submission.
 *
 * PHASE 4 (measured-safe subset, default OFF):
 * tier policy (other avatars only; self, picked
 * via distance-tier protection, and everyone
 * inside 20 m stay FULL; MID 20-40 m, LOW beyond,
 * hysteresis on downgrade) + census counters +
 * live material grading only (LOW tier other
 * avatars draw worn linksets with Materials
 * shading off, restored after; never sheds body
 * or clothing, never naked). Worn creator-LOD
 * geometry swap is CENSUS-ONLY in this build:
 * rigged mesh is LOD-identity-exempt by fence
 * (LodTier: no LOD-driven MeshData identity for
 * anything rigged -- LaraX/joint-fold), and
 * untangling that beside the alpha fix is not
 * measured-safe. Attachment-budget shedding is
 * census/classification only (particles/flexi/
 * tiny counted, core never shed, uncertain =
 * keep); no live shedding ships. Cluster culling
 * census only (packets counted as clusters;
 * animated-joint bounds are not rig-proven
 * conservative, so no live culling). Adaptive
 * does not control any of this.
 *
 * PHASE 5 (capability census, default OFF):
 * ES 3.1/compute/timer/multi-draw capability
 * census counters; dual-quaternion rigid-gate
 * census at outfit compile; simplification
 * candidate census (large prims; alpha/hair/lace
 * exclusion is in the seam, no live simplifier);
 * skin-once multi-pass census. No live compute,
 * transform-feedback, dual-quaternion or Vulkan
 * path ships: none can be device-verified inside
 * this build's A/B, and each would confound the
 * alpha/packet verdict. Vulkan assessment is in
 * the build notes only.
 *
 * New settings (all default OFF, live):
 * Graphics and performance -> Performance
 * optimisations -> Avatar detail (experimental):
 * "Avatar detail grading", "Attachment budget
 * census"; -> Advanced GPU (experimental):
 * "Advanced GPU census". Default 9.192 behaviour
 * is therefore alpha fix + packets only.
 *
 * Counters are plain longs; summary strings are
 * read only by the dev tool (check=alpha9192 /
 * packet9192 / phase4_9192 / phase5_9192) and are
 * absent from clean dex. */
public final class Perf9192 {
    private Perf9192() {
    }

    public static volatile boolean dumpEnabled9192;

    /* ---- alpha counters ---- */
    public static long alphaFaces9192;
    public static long alphaPrimsExact9192;
    public static long alphaAutoMaskFaces9192;
    public static long alphaCutoffFaces9192;
    public static long alphaBlendedFaces9192;
    public static long alphaCompiledFaces9192;

    /* ---- packet counters ---- */
    public static long packets9192;
    public static long packetSorts9192;
    public static long packetDraws9192;
    public static long packetStateStaged9192;
    public static long packetStateSkipped9192;
    public static long packetChunkBinds9192;
    public static long packetChunkBindsSaved9192;
    public static long packetGlCalls9192;
    public static long packetGlCallsSaved9192;

    /* ---- phase 4 counters ---- */
    public static long p4Avatars9192;
    public static long p4Full9192;
    public static long p4Mid9192;
    public static long p4Low9192;
    public static long p4Protected9192;
    public static long p4MaterialGraded9192;
    public static long p4LodCandidates9192;
    public static long p4ShedParticles9192;
    public static long p4ShedFlexi9192;
    public static long p4ShedTiny9192;
    public static long p4KeptCore9192;
    public static long p4Clusters9192;

    /* ---- phase 5 counters ---- */
    public static long p5Probes9192;
    public static long p5Es319192;
    public static long p5Compute9192;
    public static long p5TimerQuery9192;
    public static long p5MultiDraw9192;
    public static long p5RigidChunks9192;
    public static long p5NonRigidChunks9192;
    public static long p5SimplifyCandidates9192;
    public static long p5MultiPassDraws9192;

    public static boolean detailGradingEnabled9192() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .avatarDetailGradingEnabled9192;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean budgetCensusEnabled9192() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .attachmentBudgetCensusEnabled9192;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean gpuCensusEnabled9192() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .advancedGpuCensusEnabled9192;
        } catch (Throwable t) {
            return false;
        }
    }

    /* Pure seam: is a face alpha-sensitive, i.e.
     * must its prim stay on the exact path? Any
     * blended face, any auto-mask pass-1 face, or
     * any pass-1 face with a classification cutoff.
     * Opaque-material body faces (mask 1, no auto,
     * cutoff -1) are not sensitive and stay
     * compiled, preserving the outfit win. */
    public static boolean alphaSensitive9192(
            int mask, boolean autoMask, float cutoff) {
        if ((mask & 2) != 0) {
            return true;
        }
        return (mask & 1) != 0
                && (autoMask || cutoff >= 0.0f);
    }

    /* Pure seam: 64-bit packet sort key. Chunk
     * major (VAO/palette locality), then state hash
     * (staging locality), then index offset
     * (deterministic). Pass is fixed 1 by
     * construction: blended packets never exist. */
    public static long packetKey9192(int chunk,
            int stateHash, int indexOffset) {
        return ((long) (chunk & 0xFF) << 56)
                | ((long) (stateHash & 0xFFFFFF) << 32)
                | (indexOffset & 0xFFFFFFFFL);
    }

    /* FNV-1a style state hash over the exact
     * static-state identity words the caller
     * supplies (colour, glow bits, texture params
     * hash, material hash). Collisions only cost a
     * staging check: the executor verifies exact
     * same-static state before skipping staging. */
    public static int stateHash9192(int a, int b,
            int c, int d) {
        int h = 0x811c9dc5;
        h = (h ^ a) * 0x01000193;
        h = (h ^ b) * 0x01000193;
        h = (h ^ c) * 0x01000193;
        h = (h ^ d) * 0x01000193;
        return h;
    }

    /* ---- Phase 4 tier policy ---- */
    public static final int TIER_FULL_9192 = 0;
    public static final int TIER_MID_9192 = 1;
    public static final int TIER_LOW_9192 = 2;
    public static final float NEAR_PROTECT_M_9192 =
            20.0f;
    public static final float MID_MAX_M_9192 = 40.0f;

    /* Raw tier: self/picked/protected and inside
     * 20 m always FULL (never naked, conversation
     * distance untouched); MID to 40 m; LOW beyond.
     * Non-finite distance fails open to FULL. */
    public static int rawTier9192(boolean isSelf,
            boolean isProtected, float distanceM) {
        if (isSelf || isProtected
                || !(distanceM >= NEAR_PROTECT_M_9192)) {
            return TIER_FULL_9192;
        }
        return distanceM < MID_MAX_M_9192
                ? TIER_MID_9192 : TIER_LOW_9192;
    }

    /* Hysteresis: upgrades immediate, downgrades
     * only after the candidate tier has held for
     * dwellMs. Returns the applied tier. */
    public static int hysteresis9192(int applied,
            int raw, long candidateHeldMs,
            long dwellMs) {
        if (raw <= applied) {
            return raw;
        }
        return candidateHeldMs >= dwellMs
                ? raw : applied;
    }

    /* Attachment-budget classification order:
     * particles first, then flexi, then tiny
     * accessories; core body/clothing and anything
     * uncertain are kept. Returns shed class
     * 0=keep,1=particles,2=flexi,3=tiny. Census
     * only in 9.192; no live shedding. */
    public static int shedClass9192(
            boolean particleEmitter, boolean flexi,
            boolean tinyAccessory, boolean coreOrClothing,
            boolean uncertain) {
        if (coreOrClothing || uncertain) {
            return 0;
        }
        if (particleEmitter) {
            return 1;
        }
        if (flexi) {
            return 2;
        }
        if (tinyAccessory) {
            return 3;
        }
        return 0;
    }

    /* ---- Phase 5 gates (census seams) ---- */

    /* Dual-quaternion admission: every palette
     * matrix must be rigid within tolerance
     * (unit column lengths, orthogonal columns).
     * Deformer/scale/shear meshes stay on the
     * matrix palette. matrices are column-major
     * 4x4, count entries. */
    public static boolean rigidPalette9192(
            float[] matrices, int count, float tol) {
        if (matrices == null || count <= 0
                || matrices.length < count * 16) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            int o = i * 16;
            for (int c = 0; c < 3; c++) {
                float x = matrices[o + c * 4];
                float y = matrices[o + c * 4 + 1];
                float z = matrices[o + c * 4 + 2];
                float len2 = x * x + y * y + z * z;
                if (!(Math.abs(len2 - 1.0f) <= tol)) {
                    return false;
                }
                for (int d = c + 1; d < 3; d++) {
                    float dot = x * matrices[o + d * 4]
                            + y * matrices[o + d * 4 + 1]
                            + z * matrices[o + d * 4 + 2];
                    if (!(Math.abs(dot) <= tol)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /* Generated-simplification candidate: large,
     * opaque, no alpha/hair/lace. Census only. */
    public static boolean simplifyCandidate9192(
            int vertexCount, boolean alphaSensitive,
            boolean hairOrLace) {
        return vertexCount >= 20000
                && !alphaSensitive && !hairOrLace;
    }

    /* Capability gate seam: a Phase 5 live path
     * may run only when explicitly enabled AND
     * the capability is present; otherwise exact
     * fallback. No live path ships in 9.192. */
    public static boolean gpuPathAllowed9192(
            boolean enabled, boolean capability) {
        return enabled && capability;
    }

    public static String summaryAlpha9192() {
        return "alphaFaces=" + alphaFaces9192
                + " alphaPrimsExact="
                + alphaPrimsExact9192
                + " autoMaskFaces="
                + alphaAutoMaskFaces9192
                + " cutoffFaces=" + alphaCutoffFaces9192
                + " blendedFaces=" + alphaBlendedFaces9192
                + " compiledFaces="
                + alphaCompiledFaces9192
                + " bytesPerVertex="
                + Perf9191.BYTES_PER_VERTEX_9191;
    }

    public static String summaryPacket9192() {
        return "packets=" + packets9192
                + " sorts=" + packetSorts9192
                + " draws=" + packetDraws9192
                + " stateStaged=" + packetStateStaged9192
                + " stateSkipped="
                + packetStateSkipped9192
                + " chunkBinds=" + packetChunkBinds9192
                + " chunkBindsSaved="
                + packetChunkBindsSaved9192
                + " glCalls=" + packetGlCalls9192
                + " glCallsSaved=" + packetGlCallsSaved9192
                + " native=deferred";
    }

    public static String summaryPhase4_9192() {
        return "avatars=" + p4Avatars9192
                + " full=" + p4Full9192
                + " mid=" + p4Mid9192
                + " low=" + p4Low9192
                + " protected=" + p4Protected9192
                + " materialGraded="
                + p4MaterialGraded9192
                + " lodCandidates=" + p4LodCandidates9192
                + " shedParticles=" + p4ShedParticles9192
                + " shedFlexi=" + p4ShedFlexi9192
                + " shedTiny=" + p4ShedTiny9192
                + " keptCore=" + p4KeptCore9192
                + " clusters=" + p4Clusters9192
                + " grading="
                + (detailGradingEnabled9192()
                        ? "on" : "off")
                + " budgetCensus="
                + (budgetCensusEnabled9192()
                        ? "on" : "off");
    }

    public static String summaryPhase5_9192() {
        return "probes=" + p5Probes9192
                + " es31=" + p5Es319192
                + " compute=" + p5Compute9192
                + " timerQuery=" + p5TimerQuery9192
                + " multiDraw=" + p5MultiDraw9192
                + " rigidChunks=" + p5RigidChunks9192
                + " nonRigidChunks="
                + p5NonRigidChunks9192
                + " simplifyCandidates="
                + p5SimplifyCandidates9192
                + " multiPassDraws="
                + p5MultiPassDraws9192
                + " census="
                + (gpuCensusEnabled9192() ? "on" : "off")
                + " live=none";
    }
}
