package com.lumiyaviewer.lumiya.render;

/* BUILD 9.140: renderFrame allocation carriers,
 * second round.
 *
 * Her 9.139-dev Dacham scans (2026-12-25
 * 20:39-20:42): occlusion culled 56,851
 * cumulatively (first device proof), spatialRebuild
 * halved to ~46.5 KB/rebuild (~438 KB/s), but
 * renderFrame stayed the dominant instrumented
 * category at ~1,435 KB/s / 16.4 KB/frame
 * cumulative (early interval 22.2 KB/frame),
 * particleDraw ~168 KB/s, total ~4.9 MB/s at 48%
 * instrumented coverage, FPS 52.8 -> 114-120.
 *
 * Audit of the sampled mono renderFrame body
 * (onPrepareFrame / load-queue completions /
 * particle sim / frustum / environment are OUTSIDE
 * the sample; backend begin, lighting prepare,
 * occlusion, instancing, pass 1, terrain, avatars,
 * sky, alpha pass 2, particle draw, glow, picked
 * redraw, name tags, hover, HUD are inside):
 * occlusion/instancing-grouping/alpha-order/prim
 * face draw/terrain/sky steady paths were already
 * scratch-based. The remaining per-frame
 * allocators, by modelled size:
 *
 * 1. ControlAvatar standalone/HUD compose, per
 *    prim per pass: rotM + bindM + composed
 *    float[16]s plus getUnscaledQuaternion's
 *    n/out float[16]s and LLQuaternion (~430 B),
 *    plus applyComposedModelToProgram's float[16]
 *    per GL30 prim-pass (~80 B). ~15-30 such
 *    prim-passes/frame would account for most of
 *    16.4 KB/frame on their own.
 * 2. ControlAvatar per-frame polls (first prim
 *    each frame): collectLinkset list + backing,
 *    getAnimatedVolumes list + iterator,
 *    maybeUpdateAnimations HashSet live + one node
 *    per animated volume + retainAll machinery,
 *    refreshRiggedMeshes found list + iterators
 *    (sameIdentitySet recreated the inner iterator
 *    per element). Hundreds of bytes per live
 *    drawn control avatar, scaling with linkset
 *    size.
 * 3. DrawablePrim.drawBatchedFast20: boolean[n]
 *    grouped array per batched prim draw (~25 B
 *    at typical face counts; hundreds of batched
 *    classic prims/frame sum to KB/frame).
 * 4. ParticleRenderer grouping: LinkedHashMap
 *    entry node + fresh stored GroupKey per group
 *    per frame, HashSet nodes per used texture
 *    slot, entrySet/keySet/values iterators,
 *    per-group list iterators (~150 B/group;
 *    bounded by the particleDraw sample to
 *    roughly 1.5 KB/frame at her FPS).
 * 5. Avatar/attachment smalls: ordinary +
 *    nonRiggedOrdered + forEachObject iterators,
 *    AvatarSkeleton attachment-override Integer
 *    boxing per attachment point per composition,
 *    own-avatar getWorldMatrix float[32] per call,
 *    hover/voice float[8] per drawn tag/indicator,
 *    glow/lighting iterators + wearer float[3] +
 *    capturing lambda, instanced-unit attribs
 *    int[5].
 *
 * Fix (all gated by the GC-reduction toggle,
 * default ON, live; OFF = exact 9.139 allocation
 * at every gated site): instance/ThreadLocal
 * scratch with in-use reentrancy guards where a
 * nested call can occur, index loops over
 * ArrayList/ImmutableList in identical order,
 * pre-boxed slot Integers, pooled particle group
 * keys in parallel arrays with linear lookup
 * (insertion order = submission order, unchanged),
 * list-based slot-use tracking. Submission order
 * and visuals are unchanged; the 9.29 HUD fence,
 * LaraX, clothed impostors, thermal, media,
 * batching/occlusion/streaming/spatial/
 * instancing/cache guards are untouched.
 *
 * Counters count real gated reuses/avoids, never
 * evaluations. Rig proof only; whether the
 * renderFrame KB/s actually drops is Nessa's
 * scan verdict. */
public final class Perf9140 {
    private Perf9140() {
    }

    public static volatile long cavComposeReuse9140;
    public static volatile long cavApplyReuse9140;
    public static volatile long cavPollReuse9140;
    public static volatile long batchedGroupedReuse9140;
    public static volatile long particleGroupReuse9140;
    public static volatile long particleSlotSetAvoided9140;
    public static volatile long attachIterAvoided9140;
    public static volatile long skeletonBoxAvoided9140;
    public static volatile long ownMatrixReuse9140;
    public static volatile long hoverScratchReuse9140;
    public static volatile long glowLightIterAvoided9140;
    public static volatile long instancedAttribsReuse9140;

    public static long totalAvoided() {
        return cavComposeReuse9140
                + cavApplyReuse9140
                + cavPollReuse9140
                + batchedGroupedReuse9140
                + particleGroupReuse9140
                + particleSlotSetAvoided9140
                + attachIterAvoided9140
                + skeletonBoxAvoided9140
                + ownMatrixReuse9140
                + hoverScratchReuse9140
                + glowLightIterAvoided9140
                + instancedAttribsReuse9140;
    }

    public static void resetForTest() {
        cavComposeReuse9140 = 0L;
        cavApplyReuse9140 = 0L;
        cavPollReuse9140 = 0L;
        batchedGroupedReuse9140 = 0L;
        particleGroupReuse9140 = 0L;
        particleSlotSetAvoided9140 = 0L;
        attachIterAvoided9140 = 0L;
        skeletonBoxAvoided9140 = 0L;
        ownMatrixReuse9140 = 0L;
        hoverScratchReuse9140 = 0L;
        glowLightIterAvoided9140 = 0L;
        instancedAttribsReuse9140 = 0L;
    }

    public static String fixSummary() {
        return "alloc9140 enabled=" + Perf9131.gcEnabled()
                + " cavComposeReuse=" + cavComposeReuse9140
                + " cavApplyReuse=" + cavApplyReuse9140
                + " cavPollReuse=" + cavPollReuse9140
                + " batchedGroupedReuse="
                + batchedGroupedReuse9140
                + " particleGroupReuse="
                + particleGroupReuse9140
                + " particleSlotSetAvoided="
                + particleSlotSetAvoided9140
                + " attachIterAvoided="
                + attachIterAvoided9140
                + " skeletonBoxAvoided="
                + skeletonBoxAvoided9140
                + " ownMatrixReuse=" + ownMatrixReuse9140
                + " hoverScratchReuse="
                + hoverScratchReuse9140
                + " glowLightIterAvoided="
                + glowLightIterAvoided9140
                + " instancedAttribsReuse="
                + instancedAttribsReuse9140
                + " totalAvoided=" + totalAvoided();
    }
}
