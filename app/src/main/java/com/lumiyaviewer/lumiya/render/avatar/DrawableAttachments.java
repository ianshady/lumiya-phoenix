package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.GLES20;
import android.opengl.GLES30;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.Perf9131;
import com.lumiyaviewer.lumiya.render.Perf9133;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableAttachments.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u001f\b\u0016\u0012\u0016\b\u0001\u0010\u0003\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u0004¢\u0006\u0002\u0010\u0007B\u0011\b\u0016\u0012\b\b\u0001\u0010\b\u001a\u00020\u0000¢\u0006\u0002\u0010\tJ \u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0013H\u0007J\u0014\u0010\u0019\u001a\u00020\u001a2\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00060\u001cR\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\r8\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u000e\u0010\u0002R\u001c\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00060\u00108\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0011\u0010\u0002¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAttachments;", "", "()V", "multimap", "Lcom/google/common/collect/Multimap;", "", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "(Lcom/google/common/collect/Multimap;)V", "drawableAttachments", "(Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAttachments;)V", "glAnimationDataBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "nonRigged", "Lcom/google/common/collect/ImmutableMultimap;", "getNonRigged$annotations", "rigged", "Lcom/google/common/collect/ImmutableList;", "getRigged$annotations", "Draw", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "skeletonChanged", "forEachObject", "", "action", "Ljava/util/function/Consumer;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableAttachments {
    /* BUILD 9.109: rigged blended pass-2 submission
     * order -- descending attachment-list index,
     * Firestorm CompareRenderOrder parity (alpha
     * desk: pass 2 submitted in insertion order, so
     * layered BLEND onion layers composited in
     * whichever order attachments arrived). Pass 1
     * order, depth-write and the scoped LEQUAL
     * (9.37 LaraX sheer) are unchanged; only the
     * blended submission sequence reverses. */
    public static int[] riggedPass2Order(int count) {
        int[] order = new int[Math.max(0, count)];
        for (int i = 0; i < order.length; i++) {
            order[i] = order.length - 1 - i;
        }
        return order;
    }

    /* BUILD 9.110: Firestorm rigged-alpha order is
     * descending per-root render order
     * (CompareRenderOrder; draw_order assigned per
     * attached root), NOT reverse-whole-prim-list.
     * 9.109 reversed a list built from HashMap key
     * order + DFS interleaving, so within-linkset
     * child order flipped and root order was hash
     * order. Now: attachment-point keys iterate
     * sorted, each root gets a render-order sequence
     * by first appearance in that deterministic
     * traversal, and blended pass 2 submits roots
     * descending with stable within-root order.
     * Depth-write + scoped LEQUAL (LaraX fence)
     * unchanged. Pure seam for the test board. */
    public static int[] pass2OrderByRoot(
            int[] rootOrders) {
        /* BUILD 9.112 (F3-lite): primitive packed-key
         * sort, output identical to the boxed stable
         * sort: root descending, index ascending within
         * a root. (~root ascending == root descending;
         * index in the low word breaks ties.) */
        int n = rootOrders.length;
        long[] keys = new long[n];
        for (int i = 0; i < n; i++) {
            keys[i] = ((long) ~rootOrders[i] << 32)
                    | (i & 0xffffffffL);
        }
        java.util.Arrays.sort(keys);
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = (int) keys[i];
        }
        return order;
    }

    private static List<Integer> sortedKeys(
            Multimap<Integer, DrawableObject> multimap) {
        List<Integer> keys =
                new ArrayList<>(multimap.keySet());
        Collections.sort(keys);
        return keys;
    }

    private GLLoadableBuffer glAnimationDataBuffer;
    /* BUILD 9.191: compiled-outfit state for this
     * avatar's ordinary rigged prims (Perf9191).
     * Carried across the copy constructor like
     * glAnimationDataBuffer; keyed internally on
     * DrawablePrim identity, so a stale carry
     * simply recompiles. */
    private com.lumiyaviewer.lumiya.render
            .OutfitCompile9191.State9191 outfitState9191 =
            new com.lumiyaviewer.lumiya.render
                    .OutfitCompile9191.State9191();
    /* BUILD 9.110: root render order per worn prim
     * (identity-keyed; see pass2OrderByRoot) and the
     * non-rigged worn list in deterministic
     * traversal order with its attachment points,
     * for the two-pass non-rigged draw. */
    private final Map<DrawableObject, Integer>
            rootOrder = new IdentityHashMap<>();
    private final List<DrawableObject> nonRiggedOrdered =
            new ArrayList<>();
    private final Map<DrawableObject, Integer>
            nonRiggedPoint = new IdentityHashMap<>();

    public int rootRenderOrderOf(DrawableObject obj) {
        Integer v = this.rootOrder.get(obj);
        return v == null ? -1 : v;
    }

    public List<DrawableObject> riggedList() {
        return this.rigged;
    }

    public List<DrawableObject> nonRiggedOrderedList() {
        return this.nonRiggedOrdered;
    }

    /* BUILD 9.112 (F3-lite): three slots by subset kind
     * (ordinary rigged / control-avatar / non-rigged).
     * The 9.111 single slot alternated between subsets
     * within one Draw and missed almost every call,
     * reallocating roots + boxed-sorting each time.
     * A hit now allocates nothing: roots are compared
     * elementwise against the slot before any array is
     * built. Output is pass2OrderByRoot exactly --
     * alpha layer order and the scoped LEQUAL are
     * untouched. */
    private static final int PASS2_SLOT_ORDINARY = 0;
    private static final int PASS2_SLOT_CAV = 1;
    private static final int PASS2_SLOT_NONRIGGED = 2;
    private final int[][] cachedPass2Roots = new int[3][];
    private final int[][] cachedPass2Order = new int[3][];
    /* BUILD 9.133 allocation hunt: Draw partitioned
     * the rigged list into four fresh ArrayLists
     * (plus two cav-drawn lists) per avatar per
     * pass per frame, backing arrays included.
     * ON (gl_gc_reduction) the same lists are
     * instance scratch, cleared at Draw start;
     * contents, routing and order are identical
     * (partition decision point untouched). A
     * re-entrancy guard falls back to fresh lists
     * if Draw ever nests on this instance. OFF
     * allocates exactly as 9.132. Lists are cleared
     * again on exit so no prim references are
     * retained between frames. */
    private final List<DrawableObject> wornAnimesh9133 =
            new ArrayList<>();
    private final List<ControlAvatar> wornCavs9133 =
            new ArrayList<>();
    private final List<ControlAvatar> partitionCavs9133 =
            new ArrayList<>();
    private final List<DrawableObject> ordinary9133 =
            new ArrayList<>();
    private final List<DrawableObject> cavDrawn9133 =
            new ArrayList<>();
    private final List<ControlAvatar> cavDrawnCavs9133 =
            new ArrayList<>();
    private boolean partitionScratchInUse9133;
    /* BUILD 9.168: per-prim pass-1 mask scratch
     * for the pass-2 skip (Perf9168). Instance
     * scratch, grown as needed, filled with the
     * -1 not-walked sentinel on acquire; a
     * re-entrancy guard falls back to a fresh
     * array if Draw nests on this instance
     * (fail-safe, like the 9.133 partition
     * scratch). Recording runs in both toggle
     * states (int writes only); skipping is
     * gated on the toggle at the pass-2 loop. */
    private int[] pass1Flags9168;
    private boolean passFlagsInUse9168;
    private int[] acquirePassFlags9168(int n) {
        if (this.passFlagsInUse9168) {
            int[] fresh = new int[n];
            java.util.Arrays.fill(fresh, -1);
            return fresh;
        }
        this.passFlagsInUse9168 = true;
        if (this.pass1Flags9168 == null
                || this.pass1Flags9168.length < n) {
            this.pass1Flags9168 = new int[n];
        }
        java.util.Arrays.fill(this.pass1Flags9168,
                0, n, -1);
        return this.pass1Flags9168;
    }
    private void releasePassFlags9168(int[] flags) {
        if (flags != null
                && flags == this.pass1Flags9168) {
            this.passFlagsInUse9168 = false;
        }
    }
    private int[] pass2Order(List<DrawableObject> subset,
            int slot) {
        int n = subset.size();
        int[] cachedRoots = this.cachedPass2Roots[slot];
        if (cachedRoots != null && cachedRoots.length == n) {
            boolean equal = true;
            for (int i = 0; i < n; i++) {
                Integer v = this.rootOrder.get(subset.get(i));
                if (cachedRoots[i] != (v == null ? i : v)) {
                    equal = false;
                    break;
                }
            }
            if (equal) return this.cachedPass2Order[slot];
        }
        int[] roots = new int[n];
        for (int i = 0; i < n; i++) {
            Integer v = this.rootOrder.get(subset.get(i));
            roots[i] = v == null ? i : v;
        }
        this.cachedPass2Roots[slot] = roots;
        this.cachedPass2Order[slot] = pass2OrderByRoot(roots);
        return this.cachedPass2Order[slot];
    }

    /* Assign root sequences by first appearance over
     * the combined traversal, so rigged and
     * non-rigged prims of one root share its order. */
    private void assignRootOrders(
            List<DrawableObject> traversal) {
        Map<Object, Integer> seq = new IdentityHashMap<>();
        for (DrawableObject obj : traversal) {
            SLObjectInfo info = obj.getObjInfo();
            Object root = info == null ? obj
                    : info.getRootPrim();
            if (root == null) root = obj;
            Integer v = seq.get(root);
            if (v == null) {
                v = seq.size();
                seq.put(root, v);
            }
            this.rootOrder.put(obj, v);
        }
    }
    private final ImmutableMultimap<Integer, DrawableObject> nonRigged;
    private final ImmutableList<DrawableObject> rigged;

    @Nonnull
    private static /* synthetic */ void getNonRigged$annotations() {
    }

    @Nonnull
    private static /* synthetic */ void getRigged$annotations() {
    }

    public DrawableAttachments() {
        this.glAnimationDataBuffer = null;
        ImmutableMultimap<Integer, DrawableObject> immutableMultimapOf = ImmutableMultimap.of();
        Intrinsics.checkNotNullExpressionValue(immutableMultimapOf, "of(...)");
        this.nonRigged = immutableMultimapOf;
        ImmutableList<DrawableObject> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.rigged = immutableListOf;
    }

    public DrawableAttachments(@Nullable Multimap<Integer, DrawableObject> multimap) {
        this.glAnimationDataBuffer = null;
        ImmutableMultimap.Builder builder = ImmutableMultimap.builder();
        ImmutableList.Builder builder2 = ImmutableList.builder();
        List<DrawableObject> traversal =
                new ArrayList<>();
        if (multimap != null) {
            for (Integer num : sortedKeys(multimap)) {
                for (DrawableObject drawableObject : multimap.get(num)) {
                    traversal.add(drawableObject);
                    if (drawableObject.isRiggedMesh()) {
                        builder2.add(drawableObject);
                    } else {
                        builder.put(num, drawableObject);
                        this.nonRiggedOrdered
                                .add(drawableObject);
                        this.nonRiggedPoint.put(
                                drawableObject, num);
                    }
                }
            }
        }
        assignRootOrders(traversal);
        ImmutableMultimap<Integer, DrawableObject> immutableMultimapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMultimapBuild, "build(...)");
        this.nonRigged = immutableMultimapBuild;
        ImmutableList<DrawableObject> immutableListBuild = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.rigged = immutableListBuild;
        Debug.Printf("Created drawableAttachments: %d rigged, %d non-rigged", Integer.valueOf(this.rigged.size()), Integer.valueOf(this.nonRigged.size()));
    }

    public DrawableAttachments(@Nonnull DrawableAttachments drawableAttachments) {
        Intrinsics.checkNotNullParameter(drawableAttachments, "drawableAttachments");
        this.glAnimationDataBuffer = null;
        ImmutableMultimap.Builder builder = ImmutableMultimap.builder();
        ImmutableList.Builder builder2 = ImmutableList.builder();
        builder2.addAll((Iterable) drawableAttachments.rigged);
        List<DrawableObject> traversal =
                new ArrayList<>(drawableAttachments.rigged);
        List<Integer> copyKeys = new ArrayList<>(
                drawableAttachments.nonRigged.keySet());
        Collections.sort(copyKeys);
        for (Integer num : copyKeys) {
            UnmodifiableIterator<DrawableObject> it2 = drawableAttachments.nonRigged.get(num).iterator();
            while (it2.hasNext()) {
                DrawableObject drawableObject = it2.next();
                traversal.add(drawableObject);
                if (drawableObject.isRiggedMesh()) {
                    builder2.add(drawableObject);
                } else {
                    builder.put(num, drawableObject);
                    this.nonRiggedOrdered
                            .add(drawableObject);
                    this.nonRiggedPoint.put(
                            drawableObject, num);
                }
            }
        }
        assignRootOrders(traversal);
        ImmutableMultimap<Integer, DrawableObject> immutableMultimapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMultimapBuild, "build(...)");
        this.nonRigged = immutableMultimapBuild;
        ImmutableList<DrawableObject> immutableListBuild = builder2.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.rigged = immutableListBuild;
        this.glAnimationDataBuffer = drawableAttachments.glAnimationDataBuffer;
        this.outfitState9191 = drawableAttachments.outfitState9191;
        Debug.Printf("Updated drawableAttachments: %d rigged, %d non-rigged", Integer.valueOf(this.rigged.size()), Integer.valueOf(this.nonRigged.size()));
    }

    // BUILD 37 (worn animesh, reference-faithful; supersedes build
    // 36's wearer-skeleton routing and the UNIFIED6 skip before it):
    // a worn animesh is SELF-CONTAINED. Its rigged prims are
    // collected into this class's rigged list like any other rigged
    // attachment, but they must NOT draw against the wearer's
    // skeleton: an animesh's skin weights belong to its own
    // character, and resolving them against the wearer's joint
    // palette drags the mesh onto the wearer's pelvis/head/limbs --
    // the merge Nessa reported on build 36, whose routing did
    // exactly that. Firestorm/Linden skin every rigged volume of an
    // animated linkset to the linkset's control avatar
    // (LLVOVolume::rebuildGeom: avatar = isAnimatedObject() ?
    // getControlAvatar() : getAvatar()), worn or not; the wearer
    // contributes only the attachment point's world transform that
    // anchors the control avatar's root (inside
    // ControlAvatar.composeModelMatrix). So the passes below
    // partition the rigged list: ordinary rigged attachments draw
    // against the wearer skeleton exactly as before, and each
    // worn-animesh prim draws through its linkset's control avatar
    // (ControlAvatar.drawPrim, with its own joint buffer, skeleton
    // and model matrix). When the control skeleton is not built yet
    // drawPrim returns -1 and the prim falls back to the normal
    // rigid draw for this frame -- the same documented fallback the
    // standalone path uses. Non-rigged prims of the linkset are
    // unaffected (they draw rigid at the attachment point, as on
    // every build). The animesh's joint translations never enter
    // the wearer's skeleton build either: the doShapeParamsUpdate
    // exclusion in DrawableAvatar stays, and the translations fold
    // into the CONTROL skeleton (ControlAvatar.buildSkeleton).
    //
    // BUILD 51: builds 45/46 interposed a wearer-skeleton fallback
    // for unbuilt control skeletons (see the Draw comments); build
    // 51 removes it and restores the routing described above
    // exactly -- an unbuilt CAV prim waits rigid through drawPrim,
    // never on the wearer palette.
    static boolean isWornAnimesh(DrawableObject drawableObject) {
        SLObjectInfo objInfo = drawableObject.getObjInfo();
        // BUILD 53 (change 1 -- live root-level classification):
        // the answer is the LINKSET's, read live from the root's
        // own flag data at ask time (SLObjectInfo.
        // isAnimatedLinkset) -- not the prim's own flag, and never
        // pooled draw params. One answer per linkset at every
        // instant, so the partition below can never split a
        // linkset between the two skeletons (invariant A).
        return objInfo != null && objInfo.isAnimatedLinkset();
    }

    /**
     * BUILD 37: the control avatar a rigged prim must draw with, or
     * null when the prim takes the wearer-skeleton path. Resolution
     * is linkset-wide, as in Firestorm's rebuildGeom: the prim
     * belongs to an animesh linkset when its ROOT carries the
     * animated flag (the flag is a linkset property), and the
     * control avatar is resolved from the root — the root always
     * belongs to its control avatar, so a rigged child draws with
     * it whether or not the child carries the flag itself.
     * Package-private as the harness seam for the routing decision.
     */
    static ControlAvatar controlAvatarFor(DrawableObject drawableObject) {
        if (!isWornAnimesh(drawableObject)) {
            return null;
        }
        SLObjectInfo objInfo = drawableObject.getObjInfo();
        SLObjectInfo root = objInfo != null ? objInfo.getRootPrim() : null;
        return root != null ? ControlAvatars.forObject(root) : null;
    }

    // BUILD 51: the Draw partition's routing decision, named so the
    // rig can assert it directly. A rigged prim takes the CAV route
    // iff it belongs to an animesh linkset (controlAvatarFor
    // non-null) -- built state no longer enters the decision (that
    // was build 45's fallback gate; see the partition comment in
    // Draw). Everything else takes the ordinary wearer-skeleton
    // route. Package-private as the harness seam, like
    // controlAvatarFor.
    static final int DRAW_ROUTE_WEARER = 0;
    static final int DRAW_ROUTE_CAV = 1;

    static int drawRouteFor(DrawableObject drawableObject) {
        return controlAvatarFor(drawableObject) != null ? DRAW_ROUTE_CAV : DRAW_ROUTE_WEARER;
    }


    public final void forEachObject(Consumer<DrawableObject> action) {
        Intrinsics.checkNotNullParameter(action, "action");
        /* BUILD 9.140: index loops when the GC toggle
         * is on. nonRiggedOrdered is built in sorted-
         * key traversal order, which is exactly
         * nonRigged.values() order (ImmutableMultimap
         * preserves key insertion -- sorted here --
         * and per-key value insertion), so the visit
         * sequence is identical. OFF keeps the exact
         * 9.139 iterators. */
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            com.lumiyaviewer.lumiya.render.Perf9140
                    .attachIterAvoided9140 += 2;
            for (int i = 0; i < this.rigged.size(); i++) {
                action.accept(this.rigged.get(i));
            }
            for (int i = 0;
                    i < this.nonRiggedOrdered.size(); i++) {
                action.accept(this.nonRiggedOrdered.get(i));
            }
            return;
        }
        UnmodifiableIterator<DrawableObject> it = this.rigged.iterator();
        while (it.hasNext()) {
            DrawableObject drawableObject = it.next();
            action.accept(drawableObject);
        }
        UnmodifiableIterator<DrawableObject> it2 = this.nonRigged.values().iterator();
        while (it2.hasNext()) {
            DrawableObject drawableObject2 = it2.next();
            action.accept(drawableObject2);
        }
    }

    public final boolean Draw(RenderContext renderContext, AvatarSkeleton avatarSkeleton, boolean skeletonChanged) {
        boolean z;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        /* BUILD 9.168: read once per Draw (live
         * toggle; Perf9168). */
        final boolean fast9168 = com.lumiyaviewer
                .lumiya.render.Perf9168.enabled9168();
        /* BUILD 9.170: read once per Draw (live
         * toggle; Perf9170). */
        final boolean fast9170 = com.lumiyaviewer
                .lumiya.render.Perf9170.enabled9170();
        /* BUILD 9.192 Phase 4 attachment-budget
         * census (default OFF, counters only;
         * nothing is shed). */
        if (com.lumiyaviewer.lumiya.render.Perf9192
                .budgetCensusEnabled9192()) {
            forEachObject(obj9192 -> {
                int cls9192 = obj9192.budgetClass9192();
                if (cls9192 == 1) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9192
                            .p4ShedParticles9192++;
                } else if (cls9192 == 2) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9192.p4ShedFlexi9192++;
                } else if (cls9192 == 3) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9192.p4ShedTiny9192++;
                } else {
                    com.lumiyaviewer.lumiya.render
                            .Perf9192.p4KeptCore9192++;
                }
            });
        }
        if (!this.rigged.isEmpty()) {
            // BUILD 37: partition the rigged list once per draw.
            // Ordinary rigged attachments take the wearer-skeleton
            // passes below; worn-animesh prims (controlAvatarFor
            // non-null) are held out and drawn through their control
            // avatar afterwards, so the two skeletons' programs and
            // joint buffers never interleave.
            final boolean gc9133 = Perf9131.gcEnabled()
                    && !this.partitionScratchInUse9133;
            if (gc9133) {
                this.partitionScratchInUse9133 = true;
                this.wornAnimesh9133.clear();
                this.wornCavs9133.clear();
                this.partitionCavs9133.clear();
                this.ordinary9133.clear();
                this.cavDrawn9133.clear();
                this.cavDrawnCavs9133.clear();
                Perf9133.attachListsReused += 4;
            }
            List<DrawableObject> wornAnimesh = gc9133
                    ? this.wornAnimesh9133
                    : new ArrayList<>();
            // BUILD 9.46: the partition's control-avatar
            // resolution, kept aligned with wornAnimesh so the
            // GL30 passes below reuse it instead of resolving
            // again per prim per pass (root walk + registry
            // lookup each time). One routing answer per prim
            // for the whole Draw -- invariant A's single
            // decision point, now also a single lookup.
            List<ControlAvatar> wornCavs = gc9133
                    ? this.wornCavs9133 : new ArrayList<>();
            List<ControlAvatar> partitionCavs = gc9133
                    ? this.partitionCavs9133
                    : new ArrayList<>();
            List<DrawableObject> ordinary = gc9133
                    ? this.ordinary9133 : new ArrayList<>();
            boolean hasOrdinary = false;
            /* BUILD 9.139: index loop over the
             * immutable rigged list when the GC
             * toggle is on (identical order, no
             * iterator per avatar draw). The loop
             * bound re-reads size each iteration,
             * as the iterator's hasNext did. */
            if (gc9133) {
                com.lumiyaviewer.lumiya.render.Perf9139
                        .attachIterAvoided9139++;
            }
            UnmodifiableIterator<DrawableObject> partition =
                    gc9133 ? null : this.rigged.iterator();
            for (int partitionIdx9139 = 0;
                    gc9133 ? partitionIdx9139
                            < this.rigged.size()
                            : partition.hasNext();
                    partitionIdx9139++) {
                DrawableObject obj = gc9133
                        ? this.rigged.get(partitionIdx9139)
                        : partition.next();
                /* BUILD 9.81: glow-source redraw only
                 * needs glow attachments; one worn glow
                 * face used to redraw the whole outfit. */
                if (renderContext.glowSourcePass
                        && !obj.hasGlowFace()) {
                    continue;
                }
                ControlAvatar partitionCav = controlAvatarFor(obj);
                // BUILD 51 (the wrong-skeleton fallback fix;
                // f1-regression-audit.md): a CAV-classified prim
                // takes the control-avatar passes BUILT OR NOT --
                // build 37's routing, restored. Build 45 gated this
                // on isSkeletonBuilt and sent unbuilt CAV prims to
                // the ordinary wearer-skeleton passes "for this
                // frame", skinning animesh vertices with the WRONG
                // skeleton's palette; build 46 kept those pixels and
                // only re-scheduled the build. For a remote avatar
                // whose control skeleton never builds in the
                // session, "this frame" never ends: the wrong-
                // skeleton draw is permanent and smears the piece
                // into sheets (the Kathryn screenshots; the
                // whole-body form is the full-body animesh case).
                // Now an unbuilt CAV prim goes through drawPrim
                // like build 37: drawPrim returns -1, the prim
                // takes the rigid draw for the frame, and the call
                // itself drives runAnimations, which builds the
                // skeleton. The accepted trade: during the build
                // window a genuine animesh piece draws rigid
                // instead of wrong-skeleton. The build-45 freeze
                // cannot return through this path: classification
                // is parse-time-stable (zero flips proven on
                // device), and wearer items are cav=0 -- they never
                // enter this partition branch at all.
                // BUILD 53: build 46's liveness trigger
                // (ensureSkeletonBuild) is GONE with the gated
                // build lifecycle it served: a control avatar's
                // skeleton exists from its construction (change
                // 2), so there is no unbuilt state for the
                // partition to trigger out of, and drawPrim's
                // runAnimations poll keeps the fold reconciled
                // continuously (change 3).
                partitionCavs.add(partitionCav);
                if (partitionCav != null) {
                    wornAnimesh.add(obj);
                    wornCavs.add(partitionCav);
                } else {
                    ordinary.add(obj);
                    hasOrdinary = true;
                }
            }
            if (renderContext.getHasGL30()) {
                if (hasOrdinary) {
                    /* BUILD 9.190: no AnimationData UBO;
                     * the palette is computed per mesh
                     * against this skeleton (pose stamp
                     * on AvatarSkeleton). */
                    renderContext.skinSkeleton9190 =
                            avatarSkeleton;
                    renderContext.setupRiggedMeshProgram(true);
                    int drawFlags = 0;
                    // BUILD 37: worn-animesh prims are NOT drawn here
                    // -- they skin to their own control skeleton,
                    // never the wearer's (see the controlAvatarFor
                    // doc); the ordinary list is exactly the prims
                    // this loop used to filter for.
                    /* BUILD 9.140: index loop when gated
                     * (ordinary is an ArrayList; identical
                     * order; OFF exact 9.139 iterator). */
                    int[] ordFlags9168 =
                            acquirePassFlags9168(
                                    ordinary.size());
                    /* BUILD 9.191 outfit compilation:
                     * compiled mega-buffer pass 1 for
                     * the whole ordinary outfit (GL30,
                     * grouped-rigged toggle; Perf9191).
                     * False = nothing submitted (toggle
                     * OFF, shadow/glow pass, compile in
                     * flight, key changed) and the exact
                     * 9.190 loop below runs. Pass 2
                     * blended order/LEQUAL below is
                     * untouched either way. */
                    boolean outfitDrawn9191 =
                            com.lumiyaviewer.lumiya.render
                                    .OutfitCompile9191
                                    .tryDrawPass1_9191(
                                            renderContext,
                                            avatarSkeleton,
                                            ordinary,
                                            this.outfitState9191,
                                            ordFlags9168);
                    if (outfitDrawn9191) {
                        for (int oi9191 = 0;
                                oi9191 < ordinary.size();
                                oi9191++) {
                            drawFlags |=
                                    ordFlags9168[oi9191];
                        }
                    } else if (gc9133) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9140
                                .attachIterAvoided9140++;
                        for (int oi9140 = 0;
                                oi9140 < ordinary.size();
                                oi9140++) {
                            int f9168 = ordinary
                                    .get(oi9140)
                                    .DrawRigged30(
                                            renderContext, 1);
                            ordFlags9168[oi9140] = f9168;
                            drawFlags |= f9168;
                        }
                    } else {
                        int oi9168 = 0;
                        for (DrawableObject obj : ordinary) {
                            int f9168 = obj.DrawRigged30(renderContext, 1);
                            ordFlags9168[oi9168++] = f9168;
                            drawFlags |= f9168;
                        }
                    }
                    if ((drawFlags & 2) != 0 && !renderContext.glowSourcePass
                        && !renderContext.shadowCasterPass) {
                        renderContext.setupRiggedMeshProgram(false);
                        // BUILD 9.37 (LaraX sheer onion layer,
                        // round-8 audits): Firestorm runs the
                        // whole frame at GL_LEQUAL with depth
                        // write on, so a sheer rigged layer
                        // authored coplanar with the opaque body
                        // surface passes at equal depth and blends
                        // over the skin. Phoenix never set a depth
                        // func here, inheriting the GL default
                        // GL_LESS (513): the layer's fragments
                        // failed strict LESS against the pass-1
                        // skin depth and were rejected wholesale
                        // (visible only while a body alpha toggle
                        // removed the skin depth). Scope LEQUAL
                        // (515) to this blended rigged pass and
                        // restore LESS immediately after; depth
                        // write stays on, Firestorm parity --
                        // rigged alpha writes depth there too.
                        // Pass 1, HUD pass 3 and list order are
                        // untouched.
                        GLES30.glDepthFunc(515);
                        for (int oi : pass2Order(ordinary, PASS2_SLOT_ORDINARY)) {
                            if (com.lumiyaviewer.lumiya
                                    .render.Perf9168
                                    .pass2Skip9168(fast9168,
                                            ordFlags9168[oi])) {
                                com.lumiyaviewer.lumiya
                                        .render.Perf9168
                                        .notePass2Skipped9168();
                                continue;
                            }
                            com.lumiyaviewer.lumiya.render
                                    .Perf9168
                                    .notePass2Walked9168();
                            DrawableObject obj2 =
                                    ordinary.get(oi);
                            obj2.DrawRigged30(renderContext, 2);
                        }
                        GLES30.glDepthFunc(513);
                    }
                    releasePassFlags9168(ordFlags9168);
                    renderContext.clearRiggedMeshProgram();
                }
                // BUILD 37: worn-animesh passes, through each prim's
                // control avatar (its own program setup, joint buffer
                // and model matrix; the wearer passes above have fully
                // completed and cleared, so nothing interleaves).
                if (!wornAnimesh.isEmpty()) {
                    int cavFlags = 0;
                    List<DrawableObject> cavDrawn = gc9133
                            ? this.cavDrawn9133
                            : new ArrayList<>();
                    List<ControlAvatar> cavDrawnCavs =
                            gc9133 ? this.cavDrawnCavs9133
                            : new ArrayList<>();
                    if (gc9133) {
                        Perf9133.attachListsReused += 2;
                    }
                    int[] cavFlagsArr9168 =
                            acquirePassFlags9168(
                                    wornAnimesh.size());
                    for (int wi = 0; wi < wornAnimesh.size(); wi++) {
                        DrawableObject obj = wornAnimesh.get(wi);
                        ControlAvatar cav = wornCavs.get(wi);
                        int flags = cav.drawPrim(renderContext, obj, 1);
                        if (flags < 0) {
                            // Control skeleton not built yet: rigid
                            // bind-pose draw for this frame, as on
                            // the standalone path and on build 37 --
                            // NEVER the wearer palette (build 51).
                            // The prim is NOT added to cavDrawn, so
                            // pass 2 cannot draw it a second time.
                            obj.Draw(renderContext, renderContext.shadowCasterPass ? 1 : 3);
                        } else {
                            cavFlags |= flags;
                            cavFlagsArr9168[cavDrawn
                                    .size()] = flags;
                            cavDrawn.add(obj);
                            cavDrawnCavs.add(cav);
                        }
                    }
                    if ((cavFlags & 2) != 0 && !renderContext.glowSourcePass
                        && !renderContext.shadowCasterPass) {
                        for (int ci : pass2Order(cavDrawn, PASS2_SLOT_CAV)) {
                            if (com.lumiyaviewer.lumiya
                                    .render.Perf9168
                                    .pass2Skip9168(fast9168,
                                            cavFlagsArr9168[ci])) {
                                com.lumiyaviewer.lumiya
                                        .render.Perf9168
                                        .notePass2Skipped9168();
                                continue;
                            }
                            com.lumiyaviewer.lumiya.render
                                    .Perf9168
                                    .notePass2Walked9168();
                            cavDrawnCavs.get(ci).drawPrim(renderContext, cavDrawn.get(ci), 2);
                        }
                    }
                    releasePassFlags9168(cavFlagsArr9168);
                }
            } else if (renderContext.getHasGL20()) {
                // BUILD 9.53: GL20-only tier mirrors the GL30
                // two-pass structure above. Before this,
                // every worn rigged attachment drew once,
                // pass 3, through the blended rigged
                // program: pass 3 bypasses the 9.34
                // material classification and prim.fsh
                // discards alpha < 0.1, so EMISSIVE/NONE
                // skin (diffuse alpha = markings mask)
                // vanished -- Holly Solarian with Advanced
                // rendering off, the tier 9.52's shader fix
                // never reached. Now ordinary rigged draws
                // pass 1 (opaque program, classification +
                // MASK cutoff staging apply), then pass 2
                // (blended) only if a face reported bit 2,
                // under LEQUAL scoped exactly as GL30
                // (9.37 LaraX sheer layer over pass-1 skin;
                // this also ends the latent GL20 sheer-
                // first depth-rejection). UpdateRigged
                // runs in pass 1 only via DrawRigged's
                // (pass & 1) gate. Worn linkset prims take
                // drawPrim 1/2 after the ordinary passes,
                // rigid Draw(3) fallback excluded from
                // pass 2. BUILD 9.79: CAV pass 2 scopes
                // LEQUAL inside drawPrim itself (both
                // tiers), parity with ordinary worn.
                // HUD pass 3 and non-rigged pass 3 below
                // are untouched (9.29 fence).
                int drawFlags20 = 0;
                int[] ordFlags20_9168 =
                        acquirePassFlags9168(
                                ordinary.size());
                if (gc9133) {
                    com.lumiyaviewer.lumiya.render.Perf9140
                            .attachIterAvoided9140++;
                    for (int oi9140 = 0;
                            oi9140 < ordinary.size();
                            oi9140++) {
                        int f9168 = ordinary.get(oi9140)
                                .DrawRigged(renderContext,
                                        avatarSkeleton, 1);
                        ordFlags20_9168[oi9140] = f9168;
                        drawFlags20 |= f9168;
                    }
                } else {
                    int oi9168 = 0;
                    for (DrawableObject obj20 : ordinary) {
                        int f9168 = obj20.DrawRigged(renderContext, avatarSkeleton, 1);
                        ordFlags20_9168[oi9168++] = f9168;
                        drawFlags20 |= f9168;
                    }
                }
                if ((drawFlags20 & 2) != 0 && !renderContext.glowSourcePass
                        && !renderContext.shadowCasterPass) {
                    GLES20.glDepthFunc(515);
                    for (int oi20 : pass2Order(ordinary, PASS2_SLOT_ORDINARY)) {
                        if (com.lumiyaviewer.lumiya
                                .render.Perf9168
                                .pass2Skip9168(fast9168,
                                        ordFlags20_9168[oi20])) {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9168
                                    .notePass2Skipped9168();
                            continue;
                        }
                        com.lumiyaviewer.lumiya.render
                                .Perf9168
                                .notePass2Walked9168();
                        DrawableObject obj20b =
                                ordinary.get(oi20);
                        obj20b.DrawRigged(renderContext, avatarSkeleton, 2);
                    }
                    GLES20.glDepthFunc(513);
                }
                releasePassFlags9168(ordFlags20_9168);
                if (!wornAnimesh.isEmpty()) {
                    int cavFlags20 = 0;
                    List<DrawableObject> cavDrawn20 =
                            gc9133 ? this.cavDrawn9133
                            : new ArrayList<>();
                    List<ControlAvatar> cavDrawnCavs20 =
                            gc9133 ? this.cavDrawnCavs9133
                            : new ArrayList<>();
                    if (gc9133) {
                        Perf9133.attachListsReused += 2;
                    }
                    int[] cavFlags20Arr9168 =
                            acquirePassFlags9168(
                                    wornAnimesh.size());
                    for (int wi20 = 0; wi20 < wornAnimesh.size(); wi20++) {
                        DrawableObject obj20c = wornAnimesh.get(wi20);
                        ControlAvatar cav20 = wornCavs.get(wi20);
                        int flags20 = cav20.drawPrim(renderContext, obj20c, 1);
                        if (flags20 < 0) {
                            obj20c.Draw(renderContext, renderContext.shadowCasterPass ? 1 : 3);
                        } else {
                            cavFlags20 |= flags20;
                            cavFlags20Arr9168[cavDrawn20
                                    .size()] = flags20;
                            cavDrawn20.add(obj20c);
                            cavDrawnCavs20.add(cav20);
                        }
                    }
                    if ((cavFlags20 & 2) != 0 && !renderContext.glowSourcePass
                        && !renderContext.shadowCasterPass) {
                        for (int ci20 : pass2Order(cavDrawn20, PASS2_SLOT_CAV)) {
                            if (com.lumiyaviewer.lumiya
                                    .render.Perf9168
                                    .pass2Skip9168(fast9168,
                                            cavFlags20Arr9168[ci20])) {
                                com.lumiyaviewer.lumiya
                                        .render.Perf9168
                                        .notePass2Skipped9168();
                                continue;
                            }
                            com.lumiyaviewer.lumiya.render
                                    .Perf9168
                                    .notePass2Walked9168();
                            cavDrawnCavs20.get(ci20).drawPrim(renderContext, cavDrawn20.get(ci20), 2);
                        }
                    }
                    releasePassFlags9168(cavFlags20Arr9168);
                }
            } else {
                // BUILD 9.46: reuse the partition resolution
                // (partitionCavs, aligned with this.rigged);
                // draw order is the original rigged order,
                // exactly as the re-resolving loop drew it.
                for (int ri = 0; ri < this.rigged.size(); ri++) {
                    DrawableObject obj3 = this.rigged.get(ri);
                    // BUILD 37: ordinary attachments skin to the
                    // wearer; worn-animesh prims go through their
                    // control avatar (drawPrim handles GL20 itself),
                    // with the rigid draw while its skeleton is not
                    // built yet.
                    ControlAvatar cav = partitionCavs.get(ri);
                    // BUILD 51: same fix as the GL30 partition --
                    // build 45's wearer-skeleton fallback for unbuilt
                    // CAVs is removed here too. An unbuilt CAV prim
                    // goes through drawPrim (which drives the build),
                    // drawPrim returns -1, and the prim takes the
                    // rigid draw -- never DrawRigged on the wearer's
                    // skeleton. The wearer draw below is reachable
                    // only with cav == null (ordinary rigged
                    // attachments), the same single decision point
                    // the GL30 partition uses. BUILD 53: build 46's
                    // liveness trigger is removed with the gated
                    // build lifecycle (see the GL30 partition).
                    if (cav != null) {
                        if (cav.drawPrim(renderContext, obj3, 1) < 0) {
                            obj3.Draw(renderContext, renderContext.shadowCasterPass ? 1 : 3);
                        } else {
                        }
                    } else {
                        obj3.DrawRigged(renderContext, avatarSkeleton, 3);
                    }
                }
            }
            if (gc9133) {
                /* BUILD 9.133: release partition
                 * scratch (drop prim references). If
                 * Draw threw, the in-use guard stays
                 * set and later draws allocate fresh
                 * -- fail-safe, never wrong routing. */
                this.wornAnimesh9133.clear();
                this.wornCavs9133.clear();
                this.partitionCavs9133.clear();
                this.ordinary9133.clear();
                this.cavDrawn9133.clear();
                this.cavDrawnCavs9133.clear();
                this.partitionScratchInUse9133 = false;
            }
        }
        /* BUILD 9.110: non-rigged worn alpha gets a
         * real two-pass draw. Before, every non-rigged
         * worn prim drew once in pass 3 in HashMap key
         * order with depth-write on: alpha layers
         * composited in arrival order and wrote depth
         * against each other. Now pass 1 (opaque/mask
         * classification) in traversal order, then
         * pass 2 (blended, depth-write off via
         * DrawablePrim's alpha-pool scope, LEQUAL
         * scoped like rigged pass 2) in descending
         * root render order, stable within root.
         * HUD attachments never enter this list
         * (DrawableAvatar routes them to DrawableHUD),
         * so the 9.29 HUD pass-3 fence is untouched.
         * Shadow-caster (pass 1) and glow-source
         * (pass 3, glow faces only) keep their exact
         * previous single-pass shape. */
        boolean hasNewRigged = false;
        /* BUILD 9.140: index loops over
         * nonRiggedOrdered (ArrayList) when the GC
         * toggle is on; OFF exact 9.139 iterators.
         * Bound re-reads size, as hasNext did. */
        final boolean gc9140 = com.lumiyaviewer.lumiya
                .render.Perf9131.gcEnabled();
        if (renderContext.shadowCasterPass
                || renderContext.glowSourcePass) {
            if (gc9140) {
                com.lumiyaviewer.lumiya.render.Perf9140
                        .attachIterAvoided9140++;
            }
            java.util.Iterator<DrawableObject> nrIt9140 =
                    gc9140 ? null
                    : this.nonRiggedOrdered.iterator();
            for (int nrIdx9140 = 0;
                    gc9140 ? nrIdx9140
                            < this.nonRiggedOrdered.size()
                            : nrIt9140.hasNext();
                    nrIdx9140++) {
                DrawableObject drawableObject = gc9140
                        ? this.nonRiggedOrdered
                                .get(nrIdx9140)
                        : nrIt9140.next();
                if (drawableObject.isRiggedMesh()) {
                    hasNewRigged = true;
                    continue;
                }
                if (renderContext.glowSourcePass
                        && !drawableObject.hasGlowFace()) {
                    continue;
                }
                /* BUILD 9.170 (Perf9170): non-rigged
                 * worn glow drew pass 3 through the
                 * blended program, whose mode 4
                 * discards unconditionally -- the
                 * redraw wrote nothing. Skip it;
                 * the halo is exactly today's. */
                if (com.lumiyaviewer.lumiya.render
                        .Perf9170.glowDiscardSkip9170(
                                fast9170,
                                renderContext
                                        .glowSourcePass,
                                3)) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9170
                            .noteGlowPass3PrimSkipped9170();
                    continue;
                }
                Integer num = this.nonRiggedPoint
                        .get(drawableObject);
                float[] attachmentMatrix = num == null
                        ? null : avatarSkeleton
                        .getAttachmentMatrix$app_debug(
                                num.intValue());
                if (attachmentMatrix == null) {
                    continue;
                }
                renderContext.glObjWorldPushAndMultMatrixf(
                        attachmentMatrix, 0);
                drawableObject.Draw(renderContext,
                        renderContext.shadowCasterPass
                                ? 1 : 3);
                renderContext.glObjWorldPopMatrix();
            }
            return hasNewRigged;
        }
        int nonRiggedFlags = 0;
        int[] nrFlags9168 = acquirePassFlags9168(
                this.nonRiggedOrdered.size());
        if (gc9140) {
            com.lumiyaviewer.lumiya.render.Perf9140
                    .attachIterAvoided9140++;
        }
        java.util.Iterator<DrawableObject> nrIt2_9140 =
                gc9140 ? null
                : this.nonRiggedOrdered.iterator();
        for (int nrIdx2_9140 = 0;
                gc9140 ? nrIdx2_9140
                        < this.nonRiggedOrdered.size()
                        : nrIt2_9140.hasNext();
                nrIdx2_9140++) {
            DrawableObject drawableObject = gc9140
                    ? this.nonRiggedOrdered
                            .get(nrIdx2_9140)
                    : nrIt2_9140.next();
            if (drawableObject.isRiggedMesh()) {
                hasNewRigged = true;
                continue;
            }
            Integer num = this.nonRiggedPoint
                    .get(drawableObject);
            float[] attachmentMatrix = num == null
                    ? null : avatarSkeleton
                    .getAttachmentMatrix$app_debug(
                            num.intValue());
            if (attachmentMatrix == null) {
                continue;
            }
            renderContext.glObjWorldPushAndMultMatrixf(
                    attachmentMatrix, 0);
            int nrF9168 = drawableObject.Draw(
                    renderContext, 1);
            nrFlags9168[nrIdx2_9140] = nrF9168;
            nonRiggedFlags |= nrF9168;
            renderContext.glObjWorldPopMatrix();
        }
        if ((nonRiggedFlags & 2) != 0) {
            if (renderContext.getHasGL20()) {
                GLES20.glDepthFunc(515);
            } else {
                android.opengl.GLES10.glDepthFunc(515);
            }
            try {
                for (int oi : pass2Order(this.nonRiggedOrdered, PASS2_SLOT_NONRIGGED)) {
                    if (com.lumiyaviewer.lumiya.render
                            .Perf9168.pass2Skip9168(
                                    fast9168,
                                    nrFlags9168[oi])) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9168
                                .notePass2Skipped9168();
                        continue;
                    }
                    DrawableObject drawableObject =
                            this.nonRiggedOrdered.get(oi);
                    if (drawableObject.isRiggedMesh()) {
                        continue;
                    }
                    com.lumiyaviewer.lumiya.render
                            .Perf9168
                            .notePass2Walked9168();
                    Integer num = this.nonRiggedPoint
                            .get(drawableObject);
                    float[] attachmentMatrix =
                            num == null ? null
                            : avatarSkeleton
                            .getAttachmentMatrix$app_debug(
                                    num.intValue());
                    if (attachmentMatrix == null) {
                        continue;
                    }
                    renderContext
                        .glObjWorldPushAndMultMatrixf(
                                attachmentMatrix, 0);
                    drawableObject.Draw(renderContext, 2);
                    renderContext.glObjWorldPopMatrix();
                }
            } finally {
                if (renderContext.getHasGL20()) {
                    GLES20.glDepthFunc(513);
                } else {
                    android.opengl.GLES10
                            .glDepthFunc(513);
                }
            }
        }
        releasePassFlags9168(nrFlags9168);
        return hasNewRigged;
    }
}
