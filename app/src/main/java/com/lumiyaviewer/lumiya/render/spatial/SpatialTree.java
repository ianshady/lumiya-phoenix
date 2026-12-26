package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.utils.InlineList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SpatialTree.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 12\u00020\u0001:\u00011B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u000e\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u0016\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020 0\u001f2\u0006\u0010!\u001a\u00020 H\u0002J\u0006\u0010\"\u001a\u00020\u0013J\u0006\u0010#\u001a\u00020\u0013J\u000e\u0010$\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\rJ\u000e\u0010&\u001a\u00020\u001b2\u0006\u0010!\u001a\u00020 J\u0006\u0010'\u001a\u00020\u001bJ\u0018\u0010(\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\r2\u0006\u0010)\u001a\u00020\u0003H\u0002J\u0016\u0010*\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\r2\u0006\u0010+\u001a\u00020\u0005J\u0006\u0010,\u001a\u00020\u001bJ\u000e\u0010-\u001a\u00020\u001b2\u0006\u0010!\u001a\u00020 J\u0016\u0010.\u001a\u00020\u001b2\u0006\u0010/\u001a\u0002002\u0006\u0010\u0011\u001a\u00020\u0005R\u0018\u0010\u000b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\r0\fX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u000e\u0010\u0019\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTree;", "", "numBins", "", "sizeX", "", "sizeY", "sizeZ", "spatialObjectIndex", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;", "(IFFFLcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;)V", "bins", "", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;", "[Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;", "depthBuf", "", "drawDistance", "drawListChanged", "", "myAvatarTreeNode", "Lcom/lumiyaviewer/lumiya/render/spatial/MyAvatarTreeNode;", "rootNode", "getSpatialObjectIndex", "()Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;", "treeWalkNeeded", "addDrawables", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "getNodeForObject", "Lcom/lumiyaviewer/lumiya/utils/InlineList;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "drawListEntry", "isDrawListChanged", "isTreeWalkNeeded", "removeEntry", "spatialTreeNode", "removeObject", "setDrawListChanged", "setEntryBin", "newBin", "setEntryDepth", "distance", "setTreeWalkNeeded", "updateObject", "walkTree", "frustrumPlanes", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumPlanes;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SpatialTree {
    public static final int INVALID_BIN = -1;
    private final SpatialTreeNode[] bins;
    private final float[] depthBuf;
    private float drawDistance;
    private boolean drawListChanged;
    private final MyAvatarTreeNode myAvatarTreeNode;
    private final int numBins;
    private final SpatialTreeNode rootNode;
    private final SpatialObjectIndex spatialObjectIndex;
    private boolean treeWalkNeeded;
    /* BUILD 9.44 (FPS audit #3): cull context of the most
     * recent walk -- planes + camera for the per-object
     * DrawCull decision in SpatialTreeNode.addDrawables, and
     * the picked prim, which is exempt so DrawIfPicked (it
     * iterates the draw list) always finds it. */
    private FrustrumPlanes cullPlanes;
    private float cullCamX;
    private float cullCamY;
    private float cullCamZ;
    private volatile SLObjectInfo pickedObject;
    /* BUILD 9.108: last avatar pixel-area resort time
     * (1 Hz throttle, Firestorm cullAvatarsByPixelArea). */
    private long lastAvatarResortMs;
    /* BUILD 9.112: limit / picked avatar at the last
     * resort. A change to either forces a resort, so
     * the hard avatar limit (Adaptive grade-down,
     * manual change) and picked priority bite on the
     * next rebuild instead of up to 1 s later.
     * lastAvatarBudgetDemotedCount carries the scan
     * counter across the throttle window. */
    /* BUILD 9.122: addDrawables generation + shared
     * cull scratch (was: IdentityHashMap + float[6]
     * allocated per node per rebuild). lastAddGen is
     * the last COMPLETED generation; addGen is the
     * in-progress one. Spatial-thread confined. */
    public int addGen;
    public int lastAddGen;
    public final float[] cullScratch = new float[6];
    private int lastAvatarLimit = -1;
    /* BUILD 9.129 incremental rebuild: dirty-node
     * set (entry add/remove/move, bbox enlarge/
     * shrink, bin change) + cull-context stamp.
     * A clean node's captured segment is reused
     * only under the identical stamp (cull planes
     * identity, cull camera, picked object, LOD
     * toggle); a frustum walk changes the planes
     * and therefore the stamp, so camera moves
     * always recapture every binned segment.
     * Spatial-thread confined (markDirty is called
     * from tree mutation, which is spatial-thread
     * work; the set is identity-keyed). */
    private final java.util.Set<SpatialTreeNode>
            dirtyNodes = java.util.Collections
                    .newSetFromMap(
                            new java.util.IdentityHashMap<>());
    private int segStampId;
    private FrustrumPlanes segStampPlanes;
    private float segStampCamX;
    private float segStampCamY;
    private float segStampCamZ;
    private SLObjectInfo segStampPicked;
    private boolean segStampLod;
    private boolean segStampInit;

    public final void markDirty(SpatialTreeNode node) {
        if (node != null) {
            this.dirtyNodes.add(node);
        }
    }

    public final int dirtyNodeCount() {
        return this.dirtyNodes.size();
    }

    /* Pure segment-reuse seam (rig-tested): reuse
     * only an incremental rebuild, a clean node, a
     * captured segment, and the identical cull
     * stamp. Any doubt rebuilds the segment. */
    public static boolean canReuseSegment(
            boolean incremental, boolean dirty,
            boolean segValid, int segStamp,
            int currentStamp) {
        return incremental && !dirty && segValid
                && segStamp == currentStamp;
    }

    private int currentSegStamp(boolean lodEnabled) {
        if (!this.segStampInit
                || this.segStampPlanes != this.cullPlanes
                || this.segStampCamX != this.cullCamX
                || this.segStampCamY != this.cullCamY
                || this.segStampCamZ != this.cullCamZ
                || this.segStampPicked != this.pickedObject
                || this.segStampLod != lodEnabled) {
            this.segStampId++;
            this.segStampPlanes = this.cullPlanes;
            this.segStampCamX = this.cullCamX;
            this.segStampCamY = this.cullCamY;
            this.segStampCamZ = this.cullCamZ;
            this.segStampPicked = this.pickedObject;
            this.segStampLod = lodEnabled;
            this.segStampInit = true;
        }
        return this.segStampId;
    }

    /* BUILD 9.129: re-bin only dirty nodes (and
     * their subtrees) against the current cull
     * planes. A dirty unbinned node whose bbox now
     * intersects the frustum re-enters its bin
     * here, so invisible->visible stays immediate
     * without a whole-tree walk; ancestors are in
     * the dirty set via enlarge/shrink marking.
     * Returns nodes walked. Caller guarantees
     * cullPlanes/cull camera are the last walked
     * frustum (no frustum change pending). */
    public final int walkDirtyNodes() {
        if (this.cullPlanes == null
                || this.dirtyNodes.isEmpty()) {
            this.treeWalkNeeded = false;
            return 0;
        }
        /* BUILD 9.139: reuse the snapshot list
         * (spatial-thread confined; walkTree may
         * dirty nodes, so the snapshot copy itself
         * is still required). OFF = exact 9.138. */
        java.util.ArrayList<SpatialTreeNode> snapshot;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.dirtySnapshot9139 == null) {
                this.dirtySnapshot9139 =
                        new java.util.ArrayList<>();
            } else {
                com.lumiyaviewer.lumiya.render.Perf9139
                        .dirtySnapshotReuse9139++;
            }
            snapshot = this.dirtySnapshot9139;
            snapshot.clear();
            snapshot.addAll(this.dirtyNodes);
        } else {
            snapshot =
                    new java.util.ArrayList<>(this.dirtyNodes);
        }
        for (int i = 0; i < snapshot.size(); i++) {
            snapshot.get(i).walkTree(this.cullPlanes, 1,
                    this.depthBuf);
        }
        this.treeWalkNeeded = false;
        return snapshot.size();
    }
    private java.util.ArrayList<SpatialTreeNode>
            dirtySnapshot9139;

    /* BUILD 9.139: refill a segment list in place
     * with source[from..size) -- identical contents
     * and order to new ArrayList(source.subList(..)),
     * without the list/backing-array allocation or
     * the subList view. Null list allocates (first
     * capture). Pure seam for the rig. */
    public static <T> java.util.ArrayList<T>
            refillSegment9139(
                    java.util.ArrayList<T> list,
                    java.util.List<T> source, int from) {
        if (list == null) {
            list = new java.util.ArrayList<>();
        } else {
            list.clear();
            com.lumiyaviewer.lumiya.render.Perf9139
                    .segListReuse9139++;
        }
        for (int i = from; i < source.size(); i++) {
            list.add(source.get(i));
        }
        com.lumiyaviewer.lumiya.render.Perf9139
                .segEntriesRefilled9139 +=
                Math.max(0, source.size() - from);
        return list;
    }
    private SLObjectInfo lastPickedForAvatars;
    private int lastAvatarBudgetDemotedCount;

    public SpatialTree(int numBins, float sizeX, float sizeY, float sizeZ, SpatialObjectIndex spatialObjectIndex) {
        Intrinsics.checkNotNullParameter(spatialObjectIndex, "spatialObjectIndex");
        this.numBins = numBins;
        this.spatialObjectIndex = spatialObjectIndex;
        this.bins = new SpatialTreeNode[this.numBins];
        this.rootNode = new SpatialTreeNode(this, sizeX, sizeY, sizeZ);
        this.drawDistance = 1.0f;
        this.depthBuf = new float[1];
        this.myAvatarTreeNode = new MyAvatarTreeNode(this);
    }

    public final SpatialObjectIndex getSpatialObjectIndex() {
        return this.spatialObjectIndex;
    }

    private final InlineList<DrawListEntry> getNodeForObject(DrawListEntry drawListEntry) {
        if ((drawListEntry instanceof DrawListAvatarEntry) && ((DrawListAvatarEntry) drawListEntry).getObjectAvatarInfo().getIsMyAvatarField()) {
            return this.myAvatarTreeNode;
        }
        return this.rootNode.findNode$app_debug(drawListEntry.boundingBox);
    }

    /* BUILD 9.118: node an entry would index into,
     * without creating nodes (findNode creates
     * children as a side effect; a no-op check must
     * not mutate the tree). Null when the entry is
     * not currently in that node. MyAvatar entries
     * resolve to the MyAvatar node, same guard. */
    public final InlineList<DrawListEntry>
            peekNodeForObject(DrawListEntry drawListEntry) {
        if ((drawListEntry instanceof DrawListAvatarEntry)
                && ((DrawListAvatarEntry) drawListEntry)
                        .getObjectAvatarInfo()
                        .getIsMyAvatarField()) {
            return this.myAvatarTreeNode;
        }
        return this.rootNode.peekNode(
                drawListEntry.boundingBox);
    }
    public final MyAvatarTreeNode getMyAvatarTreeNode() {
        return this.myAvatarTreeNode;
    }

    private final void setEntryBin(SpatialTreeNode spatialTreeNode, int newBin) {
        if (newBin != spatialTreeNode.getDepthBin()) {
            if (spatialTreeNode.getDepthBin() != -1) {
                if (spatialTreeNode.getPrevDepth() != null) {
                    SpatialTreeNode prevDepth = spatialTreeNode.getPrevDepth();
                    Intrinsics.checkNotNull(prevDepth);
                    prevDepth.setNextDepth(spatialTreeNode.getNextDepth());
                } else {
                    this.bins[spatialTreeNode.getDepthBin()] = spatialTreeNode.getNextDepth();
                }
                if (spatialTreeNode.getNextDepth() != null) {
                    SpatialTreeNode nextDepth = spatialTreeNode.getNextDepth();
                    Intrinsics.checkNotNull(nextDepth);
                    nextDepth.setPrevDepth(spatialTreeNode.getPrevDepth());
                }
                spatialTreeNode.setPrevDepth(null);
                spatialTreeNode.setNextDepth(null);
            }
            if (newBin != -1) {
                spatialTreeNode.setNextDepth(this.bins[newBin]);
                spatialTreeNode.setPrevDepth(null);
                if (spatialTreeNode.getNextDepth() != null) {
                    SpatialTreeNode nextDepth2 = spatialTreeNode.getNextDepth();
                    Intrinsics.checkNotNull(nextDepth2);
                    nextDepth2.setPrevDepth(spatialTreeNode);
                }
                this.bins[newBin] = spatialTreeNode;
            }
            spatialTreeNode.setDepthBin(newBin);
            /* BUILD 9.129: bin membership/order change
             * dirties the node segment. */
            markDirty(spatialTreeNode);
            if (spatialTreeNode.getFirst() != null) {
                setDrawListChanged();
            }
        }
    }

    public final void addDrawables(DrawList drawList) {
        addDrawables(drawList, false);
    }

    /* BUILD 9.129: incremental form. Clean nodes
     * under the identical cull stamp append their
     * captured segment (objects / avatar
     * candidates / terrain in the same bin order
     * the full path would produce) and refresh
     * inListGen; dirty or stamp-mismatched nodes
     * rebuild through the exact 9.128 node path
     * and recapture. Avatar finalize, opaque
     * ordering (DrawList.initRenderPasses) and
     * every draw-time decision run unchanged on
     * the resulting list. Counters land on the
     * index for the dev scan. */
    public final void addDrawables(DrawList drawList,
            boolean incremental) {
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        this.addGen++;
        if (this.addGen == Integer.MAX_VALUE) {
            this.addGen = 1;
        }
        boolean lodEnabled = com.lumiyaviewer.lumiya
                .GlobalOptions.INSTANCE.getInstance()
                .dynamicLodEnabled;
        int stamp = currentSegStamp(lodEnabled);
        this.myAvatarTreeNode.addDrawables(drawList);
        for (SpatialTreeNode bin : this.bins) {
            for (SpatialTreeNode node = bin; node != null; node = node.getNextDepth()) {
                if (canReuseSegment(incremental,
                        this.dirtyNodes.contains(node),
                        node.segValid, node.segStamp,
                        stamp)) {
                    drawList.objects.addAll(node.segObjects);
                    for (DrawListAvatarEntry e
                            : node.segAvatars) {
                        drawList.enqueueAvatar(e);
                    }
                    drawList.terrain.addAll(node.segTerrain);
                    for (DrawListEntry e : node.segEntries) {
                        e.inListGen = this.addGen;
                    }
                    this.spatialObjectIndex.nodesReused++;
                    this.spatialObjectIndex.entriesReused
                            += node.segEntries.size();
                    continue;
                }
                int objFrom = drawList.objects.size();
                int avFrom = drawList.avatarCandidates
                        .size();
                int terFrom = drawList.terrain.size();
                /* BUILD 9.139: segment capture reuses
                 * the node's four lists in place when
                 * the GC toggle is on (was four fresh
                 * ArrayLists + subList copies per
                 * rebuilt node). Contents/order are
                 * identical; a throw mid-rebuild leaves
                 * the node dirty (dirtyNodes clears
                 * only after the whole pass), so a
                 * partially refilled segment is never
                 * reused. OFF = exact 9.138. */
                boolean segReuse9139 =
                        com.lumiyaviewer.lumiya.render
                                .Perf9131.gcEnabled();
                java.util.ArrayList<DrawListEntry>
                        included;
                if (segReuse9139
                        && node.segEntries != null) {
                    included = node.segEntries;
                    included.clear();
                    com.lumiyaviewer.lumiya.render
                            .Perf9139.segListReuse9139++;
                } else {
                    included = new java.util.ArrayList<>();
                }
                node.addDrawables(drawList, this.cullPlanes,
                        this.cullCamX, this.cullCamY, this.cullCamZ,
                        this.pickedObject, included);
                if (segReuse9139) {
                    node.segObjects = refillSegment9139(
                            node.segObjects,
                            drawList.objects, objFrom);
                    node.segAvatars = refillSegment9139(
                            node.segAvatars,
                            drawList.avatarCandidates,
                            avFrom);
                    node.segTerrain = refillSegment9139(
                            node.segTerrain,
                            drawList.terrain, terFrom);
                } else {
                    node.segObjects = new java.util.ArrayList<>(
                            drawList.objects.subList(objFrom,
                                    drawList.objects.size()));
                    node.segAvatars = new java.util.ArrayList<>(
                            drawList.avatarCandidates.subList(
                                    avFrom, drawList
                                            .avatarCandidates
                                            .size()));
                    node.segTerrain = new java.util.ArrayList<>(
                            drawList.terrain.subList(terFrom,
                                    drawList.terrain.size()));
                }
                node.segEntries = included;
                node.segStamp = stamp;
                node.segValid = true;
                this.spatialObjectIndex.nodesRebuilt++;
            }
        }
        /* BUILD 9.108: rank avatar candidates by pixel
         * area and materialize tiers. Camera is the cull
         * camera of the last walk; before the first walk
         * it is origin and self still ranks first. */
        long nowMs = System.currentTimeMillis();
        SLObjectInfo picked = this.pickedObject;
        boolean forceResort =
                drawList.avatarCountLimit
                        != this.lastAvatarLimit
                || picked != this.lastPickedForAvatars;
        if (drawList.finalizeAvatars(this.cullCamX,
                this.cullCamY, this.cullCamZ,
                picked, this.lastAvatarResortMs,
                nowMs, forceResort)) {
            this.lastAvatarResortMs = nowMs;
            this.lastAvatarLimit = drawList.avatarCountLimit;
            this.lastPickedForAvatars = picked;
            this.lastAvatarBudgetDemotedCount =
                    drawList.avatarBudgetDemotedCount;
        } else {
            drawList.avatarBudgetDemotedCount =
                    this.lastAvatarBudgetDemotedCount;
        }
        this.lastAddGen = this.addGen;
        this.drawListChanged = false;
        /* BUILD 9.129: every binned dirty node was
         * rebuilt above; unbinned dirty nodes keep
         * a stale segment that can never be reused
         * (re-binning dirties them again, and the
         * stamp guards context). Clearing here is
         * what makes the next object-cause rebuild
         * incremental. On a throw above, dirty
         * survives and the next rebuild redoes it. */
        this.dirtyNodes.clear();
    }

    /* JADX INFO: renamed from: isDrawListChanged, reason: from getter */
    public final boolean getDrawListChanged() {
        return this.drawListChanged;
    }

    /* JADX INFO: renamed from: isTreeWalkNeeded, reason: from getter */
    public final boolean getTreeWalkNeeded() {
        return this.treeWalkNeeded;
    }

    public final void removeEntry(SpatialTreeNode spatialTreeNode) {
        Intrinsics.checkNotNullParameter(spatialTreeNode, "spatialTreeNode");
        setEntryBin(spatialTreeNode, -1);
    }

    public final void removeObject(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        InlineList<DrawListEntry> list = drawListEntry.getList();
        if (list != null) {
            list.removeEntry(drawListEntry);
        }
    }

    public final void setDrawListChanged() {
        this.drawListChanged = true;
    }

    /* BUILD 9.120 restore fix: forget the last
     * avatar resort so the next finalizeAvatars
     * re-assigns every tier at the restored limit,
     * even when the limit value equals the last
     * resort's (Adaptive/thermal grade-down then
     * toggle-off left >5 avatars names-only until
     * restart; entry lastTier state must not
     * outlive the grading that produced it). */
    public final void invalidateAvatarTiers() {
        this.lastAvatarLimit = -1;
        this.lastAvatarResortMs = 0L;
        this.lastPickedForAvatars = null;
        setDrawListChanged();
    }

    public final void setEntryDepth(SpatialTreeNode spatialTreeNode, float distance) {
        int i;
        Intrinsics.checkNotNullParameter(spatialTreeNode, "spatialTreeNode");
        int round = Math.round((this.numBins * distance) / this.drawDistance);
        if (round < 0) {
            i = 0;
        } else {
            i = round >= this.numBins ? this.numBins - 1 : round;
        }
        setEntryBin(spatialTreeNode, i);
    }

    public final void setTreeWalkNeeded() {
        this.treeWalkNeeded = true;
    }

    public final void updateObject(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        InlineList<DrawListEntry> nodeForObject = getNodeForObject(drawListEntry);
        InlineList<DrawListEntry> list = drawListEntry.getList();
        if (nodeForObject != list && list != null) {
            list.removeEntry(drawListEntry);
        }
        nodeForObject.addEntry(drawListEntry);
    }

    public final void walkTree(FrustrumPlanes frustrumPlanes, float drawDistance) {
        Intrinsics.checkNotNullParameter(frustrumPlanes, "frustrumPlanes");
        Debug.Printf("SpatialTree: walkTree: starting to walk.", new Object[0]);
        this.drawDistance = drawDistance;
        this.cullPlanes = frustrumPlanes;
        this.rootNode.walkTree(frustrumPlanes, 1, this.depthBuf);
        this.treeWalkNeeded = false;
    }

    /* BUILD 9.44: walk with the full frustum info so the
     * per-object cull gets the camera position (viewX/Y/Z is
     * frameCamera) alongside the planes. */
    public final void walkTree(FrustrumPlanes frustrumPlanes,
                               FrustrumInfo frustrumInfo) {
        Intrinsics.checkNotNullParameter(frustrumInfo, "frustrumInfo");
        this.cullCamX = frustrumInfo.viewX;
        this.cullCamY = frustrumInfo.viewY;
        this.cullCamZ = frustrumInfo.viewZ;
        walkTree(frustrumPlanes, frustrumInfo.viewDistance);
    }

    /* BUILD 9.44: record the picked prim for the cull
     * exemption. Returns true when it changed, so the caller
     * can force a draw-list rebuild -- a prim culled before
     * it was picked must re-enter the list or its selection
     * outline (DrawIfPicked over drawList.objects) is lost. */
    public final boolean setPickedObject(SLObjectInfo objectInfo) {
        if (this.pickedObject == objectInfo) {
            return false;
        }
        this.pickedObject = objectInfo;
        setDrawListChanged();
        return true;
    }
}
