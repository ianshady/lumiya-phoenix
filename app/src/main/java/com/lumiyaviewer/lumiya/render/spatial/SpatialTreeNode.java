package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.utils.InlineList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SpatialTreeNode.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0014\n\u0002\b\b\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 <2\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0001<B'\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006¢\u0006\u0002\u0010\tB\u0017\b\u0016\u0012\u0006\u0010\n\u001a\u00020\u0000\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u000e\u0010'\u001a\u00020(2\u0006\u0010)\u001a\u00020*J\u0010\u0010+\u001a\u00020(2\u0006\u0010,\u001a\u00020\u0002H\u0016J\u0018\u0010-\u001a\u00020(2\u0006\u0010.\u001a\u00020\u00172\u0006\u0010/\u001a\u00020\u001fH\u0002J\u0015\u00100\u001a\u00020\u00002\u0006\u0010/\u001a\u00020\u001fH\u0000¢\u0006\u0002\b1J\b\u00102\u001a\u00020\u0017H\u0002J\b\u00103\u001a\u00020\fH\u0002J\u0010\u00104\u001a\u00020(2\u0006\u0010,\u001a\u00020\u0002H\u0016J\b\u00105\u001a\u00020(H\u0002J\u0010\u00106\u001a\u00020(2\u0006\u0010,\u001a\u00020\u0002H\u0016J\b\u00107\u001a\u00020(H\u0002J\u001e\u00108\u001a\u00020\f2\u0006\u00109\u001a\u00020:2\u0006\u0010;\u001a\u00020\f2\u0006\u0010/\u001a\u00020\u001fR\u001a\u0010\u000e\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0000\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0010R\u001a\u0010\u0011\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0018\u001a\u0004\u0018\u00010\u0000X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u0010\u0010\u001d\u001a\u0004\u0018\u00010\u0000X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u001e\u001a\u00020\u001f¢\u0006\b\n\u0000\u001a\u0004\b \u0010!R\u001c\u0010\"\u001a\u0004\u0018\u00010\u0000X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b#\u0010\u001a\"\u0004\b$\u0010\u001cR\u0010\u0010%\u001a\u0004\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006="}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;", "Lcom/lumiyaviewer/lumiya/utils/InlineList;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "spatialTree", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTree;", "f", "", "f2", "f3", "(Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTree;FFF)V", "spatialTreeNode", "indexInParent", "", "(Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;I)V", "children", "", "[Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;", "depthBin", "getDepthBin", "()I", "setDepthBin", "(I)V", "leaf", "", "nextDepth", "getNextDepth", "()Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;", "setNextDepth", "(Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;)V", "parent", "position", "", "getPosition", "()[F", "prevDepth", "getPrevDepth", "setPrevDepth", "singleChild", "splitAxis", "addDrawables", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "addEntry", "drawListEntry", "enlargeForBoundingBox", "z", "floats", "findNode", "findNode$app_debug", "isEmpty", "longestAxis", "removeEntry", "removeFromParent", "requestEntryRemoval", "shrinkBoundingBox", "walkTree", "frustrumPlanes", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumPlanes;", "i", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SpatialTreeNode extends InlineList<DrawListEntry> {
    private static final float MIN_SIZE = 2.0f;
    private SpatialTreeNode[] children;
    private int depthBin;
    private final int indexInParent;
    private final boolean leaf;
    private SpatialTreeNode nextDepth;
    private final SpatialTreeNode parent;
    private final float[] position;
    private SpatialTreeNode prevDepth;
    private SpatialTreeNode singleChild;
    private final SpatialTree spatialTree;
    private final int splitAxis;
    /* BUILD 9.129 incremental segment cache: this
     * node's contribution to the last draw list
     * (objects / avatar candidates / terrain, plus
     * the entries actually included, for inListGen
     * refresh on reuse), captured under
     * segStamp (SpatialTree cull-context stamp).
     * Reused only when the node is not dirty and
     * the stamp still matches; any doubt rebuilds
     * the segment through addDrawables exactly as
     * 9.128. Spatial-thread confined. */
    public java.util.ArrayList<com.lumiyaviewer.lumiya
            .render.DrawableObject> segObjects;
    public java.util.ArrayList<DrawListAvatarEntry>
            segAvatars;
    public java.util.ArrayList<com.lumiyaviewer.lumiya
            .render.terrain.DrawableTerrainPatch>
            segTerrain;
    public java.util.ArrayList<DrawListEntry> segEntries;
    public boolean segValid;
    public int segStamp = -1;

    public final int getDepthBin() {
        return this.depthBin;
    }

    public final void setDepthBin(int i) {
        this.depthBin = i;
    }

    public final SpatialTreeNode getNextDepth() {
        return this.nextDepth;
    }

    public final void setNextDepth(SpatialTreeNode spatialTreeNode) {
        this.nextDepth = spatialTreeNode;
    }

    public final float[] getPosition() {
        return this.position;
    }

    public final SpatialTreeNode getPrevDepth() {
        return this.prevDepth;
    }

    public final void setPrevDepth(SpatialTreeNode spatialTreeNode) {
        this.prevDepth = spatialTreeNode;
    }

    public SpatialTreeNode(SpatialTree spatialTree, float f, float f2, float f3) {
        Intrinsics.checkNotNullParameter(spatialTree, "spatialTree");
        this.depthBin = -1;
        this.spatialTree = spatialTree;
        this.position = new float[]{0.0f, 0.0f, 0.0f, f, f2, f3, 0.0f, 0.0f, 0.0f, f, f2, f3};
        this.leaf = false;
        this.parent = null;
        this.indexInParent = 0;
        this.splitAxis = longestAxis();
    }

    public SpatialTreeNode(SpatialTreeNode spatialTreeNode, int indexInParent) {
        Intrinsics.checkNotNullParameter(spatialTreeNode, "spatialTreeNode");
        this.depthBin = -1;
        this.spatialTree = spatialTreeNode.spatialTree;
        this.position = new float[12];
        this.parent = spatialTreeNode;
        this.indexInParent = indexInParent;
        boolean z = true;
        for (int i2 = 0; i2 < 3; i2++) {
            float f = spatialTreeNode.position[i2 + 6];
            float f2 = spatialTreeNode.position[i2 + 9] - f;
            if (i2 == spatialTreeNode.splitAxis) {
                f2 /= MIN_SIZE;
                f += (f2 / MIN_SIZE) * indexInParent;
            }
            this.position[i2 + 6] = f;
            this.position[i2 + 9] = f + f2;
            this.position[i2] = (f2 / MIN_SIZE) + f;
            this.position[i2 + 3] = (f2 / MIN_SIZE) + f;
            if (f2 > MIN_SIZE) {
                z = false;
            }
        }
        this.leaf = z;
        this.splitAxis = longestAxis();
    }

    private final void enlargeForBoundingBox(boolean z, float[] floats) {
        if (this.parent != null) {
            boolean z2 = false;
            for (int i = 0; i < 3; i++) {
                if (z || floats[i] < this.position[i]) {
                    this.position[i] = floats[i];
                    z2 = true;
                }
                if (z || floats[i + 3] > this.position[i + 3]) {
                    this.position[i + 3] = floats[i + 3];
                    z2 = true;
                }
            }
            if (z2) {
                this.spatialTree.setTreeWalkNeeded();
                /* BUILD 9.129: bbox growth dirties this
                 * node (and, by recursion, ancestors)
                 * for the dirty-node walk. */
                this.spatialTree.markDirty(this);
                this.parent.enlargeForBoundingBox(false, this.position);
            }
        }
    }

    private final boolean isEmpty() {
        return getFirst() == null && this.children == null;
    }

    private final int longestAxis() {
        int i = 0;
        float f = 0.0f;
        int i2 = 0;
        while (i < 3) {
            float f2 = this.position[i + 9] - this.position[i + 6];
            if (f2 > f) {
                i2 = i;
            } else {
                f2 = f;
            }
            i++;
            f = f2;
        }
        return i2;
    }

    private final void removeFromParent() {
        this.spatialTree.removeEntry(this);
        if (this.parent == null || this.parent.children == null) {
            return;
        }
        SpatialTreeNode[] spatialTreeNodeArr = this.parent.children;
        Intrinsics.checkNotNull(spatialTreeNodeArr);
        spatialTreeNodeArr[this.indexInParent] = null;
        if (this.parent.singleChild == this) {
            this.parent.singleChild = null;
            this.parent.children = null;
            if (this.parent.isEmpty()) {
                this.parent.removeFromParent();
                return;
            } else {
                this.parent.shrinkBoundingBox();
                return;
            }
        }
        SpatialTreeNode spatialTreeNode = null;
        for (int i = 0; i < 3; i++) {
            SpatialTreeNode[] spatialTreeNodeArr2 = this.parent.children;
            Intrinsics.checkNotNull(spatialTreeNodeArr2);
            if (spatialTreeNodeArr2[i] != null) {
                if (spatialTreeNode != null) {
                    spatialTreeNode = null;
                    break;
                } else {
                    SpatialTreeNode[] spatialTreeNodeArr3 = this.parent.children;
                    Intrinsics.checkNotNull(spatialTreeNodeArr3);
                    spatialTreeNode = spatialTreeNodeArr3[i];
                }
            }
        }
        this.parent.singleChild = spatialTreeNode;
        if (this.parent.getFirst() == null) {
            this.spatialTree.removeEntry(this.parent);
        }
        this.parent.shrinkBoundingBox();
    }

    /* BUILD 9.138: distinct-entry count of an
     * entry list with zero allocation (Floyd
     * tortoise-hare). Returns exactly the number
     * of entries the 9.107 IdentityHashMap cycle
     * guard would admit: every entry of an acyclic
     * list, or mu+lambda (tail + cycle) of a
     * cyclic one -- the walk stops before the
     * first repeat either way. Pure; rig-tested
     * against the map reference. */
    public static int distinctEntryCount9138(
            DrawListEntry first) {
        if (first == null) {
            return 0;
        }
        DrawListEntry slow = first;
        DrawListEntry fast = first;
        while (fast != null && fast.getNext() != null) {
            slow = slow.getNext();
            fast = fast.getNext().getNext();
            if (slow == fast) {
                int mu = 0;
                slow = first;
                while (slow != fast) {
                    slow = slow.getNext();
                    fast = fast.getNext();
                    mu++;
                }
                int lambda = 1;
                fast = slow.getNext();
                while (fast != slow) {
                    fast = fast.getNext();
                    lambda++;
                }
                return mu + lambda;
            }
        }
        int count = 0;
        for (DrawListEntry e = first; e != null;
                e = e.getNext()) {
            count++;
        }
        return count;
    }

    /* BUILD 9.138: allocation-free shrink union.
     * Identical result to the 9.137 body below:
     * entry boxes in list order (distinct entries
     * only, cycle guard above), then child node
     * positions in array order, Math.min/max
     * folding (NaN propagates and counts as
     * changed), no copy when nothing accumulated
     * or the union already equals position.
     * Returns packed (entriesWalked << 1) |
     * (changed ? 1 : 0); position is updated in
     * place exactly when changed. */
    public static long applyShrink9138(
            DrawListEntry first,
            SpatialTreeNode[] children,
            float[] position) {
        int limit = distinctEntryCount9138(first);
        float f0 = 0.0f;
        float f1 = 0.0f;
        float f2 = 0.0f;
        float f3 = 0.0f;
        float f4 = 0.0f;
        float f5 = 0.0f;
        boolean has = false;
        int walked = 0;
        DrawListEntry e = first;
        while (e != null && walked < limit) {
            float[] bb = e.boundingBox;
            if (!has) {
                f0 = bb[0];
                f1 = bb[1];
                f2 = bb[2];
                f3 = bb[3];
                f4 = bb[4];
                f5 = bb[5];
                has = true;
            } else {
                f0 = Math.min(f0, bb[0]);
                f1 = Math.min(f1, bb[1]);
                f2 = Math.min(f2, bb[2]);
                f3 = Math.max(f3, bb[3]);
                f4 = Math.max(f4, bb[4]);
                f5 = Math.max(f5, bb[5]);
            }
            e = e.getNext();
            walked++;
        }
        if (children != null) {
            for (SpatialTreeNode child : children) {
                if (child != null) {
                    float[] p = child.position;
                    if (!has) {
                        f0 = p[0];
                        f1 = p[1];
                        f2 = p[2];
                        f3 = p[3];
                        f4 = p[4];
                        f5 = p[5];
                        has = true;
                    } else {
                        f0 = Math.min(f0, p[0]);
                        f1 = Math.min(f1, p[1]);
                        f2 = Math.min(f2, p[2]);
                        f3 = Math.max(f3, p[3]);
                        f4 = Math.max(f4, p[4]);
                        f5 = Math.max(f5, p[5]);
                    }
                }
            }
        }
        if (!has) {
            return ((long) walked) << 1;
        }
        boolean changed = !(position[0] == f0
                && position[1] == f1
                && position[2] == f2
                && position[3] == f3
                && position[4] == f4
                && position[5] == f5);
        if (changed) {
            position[0] = f0;
            position[1] = f1;
            position[2] = f2;
            position[3] = f3;
            position[4] = f4;
            position[5] = f5;
        }
        return (((long) walked) << 1)
                | (changed ? 1L : 0L);
    }

    private final void shrinkBoundingBox() {
        if (this.parent != null) {
            /* BUILD 9.138 spatialObjects allocation:
             * gated allocation-free shrink (see
             * Perf9138). OFF falls through to the
             * exact 9.137 body. Copy happens inside
             * applyShrink9138; markDirty, parent
             * recursion and setTreeWalkNeeded keep
             * the 9.137 order. */
            if (com.lumiyaviewer.lumiya.render
                    .Perf9131.gcEnabled()) {
                long packed = applyShrink9138(
                        getFirst(), this.children,
                        this.position);
                com.lumiyaviewer.lumiya.render
                        .Perf9138
                        .shrinkAllocAvoided9138++;
                com.lumiyaviewer.lumiya.render
                        .Perf9138.shrinkEntries9138
                        += packed >> 1;
                if ((packed & 1L) != 0L) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9138
                            .shrinkChanged9138++;
                    this.spatialTree.markDirty(this);
                    this.parent.shrinkBoundingBox();
                    this.spatialTree.setTreeWalkNeeded();
                }
                return;
            }
            float[] floats = new float[6];
            DrawListEntry first = getFirst();
            boolean z3 = false;
            /* BUILD 9.107 cycleGuard: a corrupt/cyclic
             * entry list must never spin PrimCompute
             * forever (vanishing conviction). */
            java.util.Set<DrawListEntry> cycleGuard =
                    java.util.Collections.newSetFromMap(
                            new java.util.IdentityHashMap<>());
            while (first != null && cycleGuard.add(first)) {
                for (int i = 0; i < 3; i++) {
                    floats[i] = z3 ? Math.min(floats[i], first.boundingBox[i]) : first.boundingBox[i];
                    floats[i + 3] = z3 ? Math.max(floats[i + 3], first.boundingBox[i + 3]) : first.boundingBox[i + 3];
                }
                first = first.getNext();
                z3 = true;
            }
            if (this.children != null) {
                SpatialTreeNode[] spatialTreeNodeArr = this.children;
                Intrinsics.checkNotNull(spatialTreeNodeArr);
                for (SpatialTreeNode spatialTreeNode : spatialTreeNodeArr) {
                    if (spatialTreeNode != null) {
                        for (int j = 0; j < 3; j++) {
                            floats[j] = z3 ? Math.min(floats[j], spatialTreeNode.position[j]) : spatialTreeNode.position[j];
                            floats[j + 3] = z3 ? Math.max(floats[j + 3], spatialTreeNode.position[j + 3]) : spatialTreeNode.position[j + 3];
                        }
                        z3 = true;
                    }
                }
            }
            if (z3) {
                boolean z2 = true;
                int i4 = 0;
                while (true) {
                    if (i4 >= 6) {
                        z2 = false;
                        break;
                    } else if (!(this.position[i4] == floats[i4])) {
                        break;
                    } else {
                        i4++;
                    }
                }
                if (z2) {
                    System.arraycopy(floats, 0, this.position, 0, 6);
                    this.spatialTree.markDirty(this);
                    this.parent.shrinkBoundingBox();
                    this.spatialTree.setTreeWalkNeeded();
                }
            }
        }
    }

    public final void addDrawables(DrawList drawList) {
        addDrawables(drawList, null, 0.0f, 0.0f, 0.0f, null);
    }

    /* BUILD 9.44 (FPS audit #3): per-object frustum +
     * angular cull at draw-list build (DrawCull). Only prim
     * entries are candidates -- avatar entries (own avatar
     * rides MyAvatarTreeNode, never culled; other avatars
     * carry name tags/voice dots and attachments past their
     * box) and terrain patches always enter the list exactly
     * as before. Prim exemptions, each load-bearing:
     *  - pickedObject: DrawIfPicked iterates the draw list
     *    for the selection outline;
     *  - getIsAttachment(): every worn prim, HUD included --
     *    HUD boxes are not world boxes, worn rigged geometry
     *    follows joints past the prim box, and the 9.29 HUD
     *    wheel fence is not put at risk for submission cost
     *    the avatar path pays anyway;
     *  - isAnimatedLinkset(): animesh roots and their
     *    children skin against a control skeleton past the
     *    prim box (pelvis placement fence);
     *  - hover text: drawn from the draw list, offset above
     *    the prim;
     *  - media faces: a live surface must never leave the
     *    list (media fence);
     *  - particleData: the particle sim's visible set is
     *    built from drawList.objects -- culling an emitter
     *    would kill its particles, which extend past the box.
     * Everything else is decided by DrawCull on the entry's
     * own bounding box. */
    public final void addDrawables(DrawList drawList,
                                   FrustrumPlanes cullPlanes,
                                   float camX, float camY, float camZ,
                                   SLObjectInfo pickedObject) {
        addDrawables(drawList, cullPlanes, camX, camY,
                camZ, pickedObject, null);
    }

    /* BUILD 9.129: includedOut (when non-null)
     * collects every entry actually added to the
     * list, for the node's segment cache. The
     * submission/cull logic is unchanged. */
    public final void addDrawables(DrawList drawList,
                                   FrustrumPlanes cullPlanes,
                                   float camX, float camY, float camZ,
                                   SLObjectInfo pickedObject,
                                   java.util.List<DrawListEntry>
                                           includedOut) {
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        /* BUILD 9.122 GC: shared scratch + generation
         * cycle guard; was float[6] + IdentityHashMap
         * set allocated per node per rebuild. */
        float[] scratch = this.spatialTree.cullScratch;
        int gen = this.spatialTree.addGen;
        /* BUILD 9.45: one timestamp + kill-switch read per
         * node walk; the tier decision itself is per prim,
         * beside the cull, on the same box/camera/exemptions
         * plus flexi. Rigged/unknown mesh is gated again in
         * DrawableObject (asset knowledge lives there). */
        long nowMs = System.currentTimeMillis();
        boolean lodEnabled = GlobalOptions.INSTANCE.getInstance()
                .dynamicLodEnabled;
        for (DrawListEntry first = getFirst();
                first != null && first.cycleGen != gen;
                first = first.getNext()) {
            first.cycleGen = gen;
            if (cullPlanes != null
                    && first instanceof DrawListPrimEntry) {
                SLObjectInfo obj =
                        ((DrawListPrimEntry) first).getObjectInfo();
                boolean exempt = obj == pickedObject
                        || obj.getIsAttachment()
                        || obj.isAnimatedLinkset()
                        || obj.getHoverText() != null
                        || obj.hasMediaFace()
                        || obj.particleData != null;
                if (DrawCull.shouldCull(first.boundingBox, cullPlanes,
                        camX, camY, camZ, exempt, scratch)) {
                    continue;
                }
                boolean lodExempt = exempt;
                if (!lodExempt) {
                    PrimDrawParams params = obj.getPrimDrawParams();
                    lodExempt = params != null
                            && params.getVolumeParams() != null
                            && params.getVolumeParams().isFlexible();
                }
                int rawTier = LodTier.rawTier(first.boundingBox,
                        camX, camY, camZ, lodExempt, lodEnabled);
                float tan = LodTier.tanForBox(first.boundingBox,
                        camX, camY, camZ);
                first.inListGen = gen;
                if (includedOut != null) {
                    includedOut.add(first);
                }
                ((DrawListPrimEntry) first).addToDrawList(drawList,
                        rawTier, tan, nowMs);
                continue;
            }
            first.inListGen = gen;
            if (includedOut != null) {
                includedOut.add(first);
            }
            first.addToDrawList(drawList);
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void addEntry(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        /* BUILD 9.129: any entry add/move dirties
         * this node for segment rebuild. */
        this.spatialTree.markDirty(this);
        boolean z = getFirst() == null && this.children == null;
        boolean z2 = this.singleChild != null;
        if (drawListEntry.getList() == this) {
            shrinkBoundingBox();
            /* BUILD 9.97: moved within node (culled->visible)
             * must request rebuild/walk, else stays excluded
             * while camera still. */
            if (this.depthBin != -1) {
                this.spatialTree.setDrawListChanged();
            } else {
                this.spatialTree.setTreeWalkNeeded();
            }
            return;
        }
        super.addEntry(drawListEntry);
        enlargeForBoundingBox(z, drawListEntry.boundingBox);
        if (z || z2 || this.depthBin == -1) {
            /* BUILD 9.97: entry in unbinned node is excluded
             * from every rebuild until a walk re-bins it;
             * always request that walk. */
            this.spatialTree.setTreeWalkNeeded();
        }
        if (this.depthBin != -1) {
            this.spatialTree.setDrawListChanged();
        }
    }

    public final SpatialTreeNode findNode$app_debug(float[] floats) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        if (this.leaf) {
            return this;
        }
        float f2 = Float.POSITIVE_INFINITY;
        int i3 = -1;
        for (int i2 = 0; i2 < 3; i2++) {
            float f3 = (this.position[(this.splitAxis + 6) + 3] - this.position[this.splitAxis + 6]) / MIN_SIZE;
            float f4 = this.position[this.splitAxis + 6] + ((f3 / MIN_SIZE) * i2);
            if (floats[this.splitAxis] >= f4 && floats[this.splitAxis + 3] <= f4 + f3) {
                float f = Math.abs(((f3 / MIN_SIZE) + f4) - ((floats[this.splitAxis] + floats[this.splitAxis + 3]) / MIN_SIZE));
                if (f < f2) {
                    f2 = f;
                    i3 = i2;
                }
            }
        }
        if (i3 == -1) {
            return this;
        }
        boolean z = false;
        if (this.children == null) {
            this.children = new SpatialTreeNode[3];
            z = true;
        }
        SpatialTreeNode[] spatialTreeNodeArr = this.children;
        Intrinsics.checkNotNull(spatialTreeNodeArr);
        if (spatialTreeNodeArr[i3] == null) {
            SpatialTreeNode[] spatialTreeNodeArr2 = this.children;
            Intrinsics.checkNotNull(spatialTreeNodeArr2);
            spatialTreeNodeArr2[i3] = new SpatialTreeNode(this, i3);
            if (z) {
                SpatialTreeNode[] spatialTreeNodeArr3 = this.children;
                Intrinsics.checkNotNull(spatialTreeNodeArr3);
                this.singleChild = spatialTreeNodeArr3[i3];
            } else {
                this.singleChild = null;
            }
        }
        SpatialTreeNode[] spatialTreeNodeArr4 = this.children;
        Intrinsics.checkNotNull(spatialTreeNodeArr4);
        SpatialTreeNode spatialTreeNode = spatialTreeNodeArr4[i3];
        Intrinsics.checkNotNull(spatialTreeNode);
        return spatialTreeNode.findNode$app_debug(floats);
    }

    /* BUILD 9.118: findNode without creating
     * children -- same descent arithmetic, but a
     * missing child stops at this node instead of
     * allocating it. Used only to test whether an
     * entry is already indexed in the node it would
     * move to (no-op suppression). */
    public final SpatialTreeNode peekNode(float[] floats) {
        if (this.leaf) {
            return this;
        }
        float f2 = Float.POSITIVE_INFINITY;
        int i3 = -1;
        for (int i2 = 0; i2 < 3; i2++) {
            float f3 = (this.position[(this.splitAxis + 6) + 3] - this.position[this.splitAxis + 6]) / MIN_SIZE;
            float f4 = this.position[this.splitAxis + 6] + ((f3 / MIN_SIZE) * i2);
            if (floats[this.splitAxis] >= f4 && floats[this.splitAxis + 3] <= f4 + f3) {
                float f = Math.abs(((f3 / MIN_SIZE) + f4) - ((floats[this.splitAxis] + floats[this.splitAxis + 3]) / MIN_SIZE));
                if (f < f2) {
                    f2 = f;
                    i3 = i2;
                }
            }
        }
        if (i3 == -1 || this.children == null
                || this.children[i3] == null) {
            return this;
        }
        return this.children[i3].peekNode(floats);
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void removeEntry(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        this.spatialTree.markDirty(this);
        super.removeEntry(drawListEntry);
        if (this.depthBin != -1) {
            this.spatialTree.setDrawListChanged();
        }
        if (getFirst() == null) {
            this.spatialTree.removeEntry(this);
            if (isEmpty()) {
                removeFromParent();
                return;
            }
        }
        shrinkBoundingBox();
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void requestEntryRemoval(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        this.spatialTree.getSpatialObjectIndex().requestEntryRemoval(drawListEntry);
    }

    public final int walkTree(FrustrumPlanes frustrumPlanes, int i, float[] floats) {
        int i2;
        Intrinsics.checkNotNullParameter(frustrumPlanes, "frustrumPlanes");
        Intrinsics.checkNotNullParameter(floats, "floats");
        if (this.singleChild != null && getFirst() == null) {
            SpatialTreeNode spatialTreeNode = this.singleChild;
            Intrinsics.checkNotNull(spatialTreeNode);
            return spatialTreeNode.walkTree(frustrumPlanes, i, floats);
        }
        int testResult = i;
        if (testResult != -1) {
            testResult = frustrumPlanes.testBoundingBox(this.position, floats);
        }
        if (testResult == -1) {
            this.spatialTree.removeEntry(this);
            i2 = 0;
        } else {
            i2 = 1;
            if (getFirst() != null) {
                this.spatialTree.setEntryDepth(this, floats[0]);
            } else {
                this.spatialTree.removeEntry(this);
            }
        }
        int count = i2;
        if (this.children != null) {
            SpatialTreeNode[] spatialTreeNodeArr = this.children;
            Intrinsics.checkNotNull(spatialTreeNodeArr);
            for (SpatialTreeNode spatialTreeNode2 : spatialTreeNodeArr) {
                if (spatialTreeNode2 != null) {
                    count += spatialTreeNode2.walkTree(frustrumPlanes, testResult, floats);
                }
            }
        }
        return count;
    }
}
