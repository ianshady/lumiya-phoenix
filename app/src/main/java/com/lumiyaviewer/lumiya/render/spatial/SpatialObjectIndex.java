package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.res.executors.WeakExecutor;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainData;
import com.lumiyaviewer.lumiya.slproto.terrain.TerrainPatchInfo;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;

/* JADX INFO: compiled from: SpatialObjectIndex.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0094\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u000b\u0018\u0000 C2\u00020\u0001:\u0003CDEB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010+\u001a\u00020,J\u0006\u0010-\u001a\u00020,J\u0010\u0010.\u001a\u0004\u0018\u00010/2\u0006\u00100\u001a\u000201J\u000e\u00102\u001a\u00020\u00162\u0006\u00103\u001a\u00020\u0005J\u0006\u00104\u001a\u00020\u0016J\u000e\u00105\u001a\u00020\u00112\u0006\u00106\u001a\u00020\u0019J\u000e\u00107\u001a\u00020\u00112\u0006\u00106\u001a\u00020\u0019J\u0010\u00108\u001a\u00020,2\u0006\u00106\u001a\u00020\u0019H\u0002J\u000e\u00109\u001a\u00020,2\u0006\u0010:\u001a\u00020;J\u000e\u0010<\u001a\u00020,2\u0006\u0010\u0004\u001a\u00020\u0005J\u0016\u0010=\u001a\u00020,2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fJ\u0006\u0010>\u001a\u00020\u0011J\u000e\u0010?\u001a\u00020,2\u0006\u00106\u001a\u00020\u0019J\u001e\u0010@\u001a\u00020,2\u0006\u00103\u001a\u00020\u00052\u0006\u0010A\u001a\u00020\u00052\u0006\u0010B\u001a\u00020'R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00060\nR\u00020\u0000X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00190\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00190\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00060\u001cR\u00020\u0000X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R$\u0010\u001f\u001a\u0010\u0012\f\u0012\n\u0012\u0006\u0012\u0004\u0018\u00010!0 0 X\u0082\u0004¢\u0006\n\n\u0002\u0010$\u0012\u0004\b\"\u0010#R\u001a\u0010%\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020'0&X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020*X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006F"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;", "", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "avatarCountLimit", "", "(Lcom/lumiyaviewer/lumiya/render/DrawableStore;I)V", "drawListUpdateRequested", "Ljava/util/concurrent/atomic/AtomicBoolean;", "drawListUpdateTask", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex$DrawListUpdateTask;", "frustrumChanged", "frustrumInfo", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumInfo;", "frustrumPlanes", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumPlanes;", "indexDisabled", "", "initialUpdateCompleted", "lock", "objectUpdateRemoveLock", "objectsInFrustrum", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "objectsToRemove", "", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "objectsToUpdate", "objectsUpdateTask", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex$ObjectsUpdateTask;", "spatialTree", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTree;", "terrain", "", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListTerrainEntry;", "getTerrain$annotations", "()V", "[[Lcom/lumiyaviewer/lumiya/render/spatial/DrawListTerrainEntry;", "terrainDirty", "", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainData;", "terrainLock", "terrainUpdate", "Ljava/lang/Runnable;", "completeInitialUpdate", "", "disableIndex", "getDrawableAvatar", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "getObjectsInCells", "i", "getObjectsInFrustrum", "handleRemoveObject", "drawListObjectEntry", "handleUpdateObject", "removeObject", "requestEntryRemoval", "drawListEntry", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "setAvatarCountLimit", "setViewport", "updateDrawListIfNeeded", "updateObject", "updateTerrainPatch", "i2", "terrainData", "Companion", "DrawListUpdateTask", "ObjectsUpdateTask", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SpatialObjectIndex {
    private static final int NUM_DEPTH_BINS = 16;
    private static final float REGION_SIZE_XY = 256.0f;
    private static final float REGION_SIZE_Z = 4096.0f;
    private volatile int avatarCountLimit;
    private final AtomicBoolean drawListUpdateRequested;
    private final DrawListUpdateTask drawListUpdateTask;
    private final DrawableStore drawableStore;
    private final AtomicBoolean frustrumChanged;
    private volatile FrustrumInfo frustrumInfo;
    private volatile FrustrumPlanes frustrumPlanes;
    private volatile boolean indexDisabled;
    private volatile boolean initialUpdateCompleted;
    private final Object lock;
    private final Object objectUpdateRemoveLock;
    private volatile DrawList objectsInFrustrum;
    private final Set<DrawListObjectEntry> objectsToRemove;
    private final Set<DrawListObjectEntry> objectsToUpdate;
    /* BUILD 9.137: reusable snapshot lists. */
    private java.util.List<DrawListObjectEntry>
            snapUpdate9137;
    private java.util.List<DrawListObjectEntry>
            snapRemove9137;
    private final ObjectsUpdateTask objectsUpdateTask;
    private final SpatialTree spatialTree;
    /* BUILD 9.81: dedicated spatial thread. Draw-list /
     * object / terrain tree tasks used to run on the
     * single PrimCompute thread, which responsive mode
     * PAUSES while interacting/flinging -- so rotating
     * the camera could not rebuild the frustum draw
     * list until the finger lifted, then everything
     * popped in at once (cached or not), behind queued
     * geometry work, with the draw-list task marked
     * LowPriority. Tree tasks stay serialized with
     * each other on this thread; geometry compute
     * remains pausable on PrimCompute. */
    private final WeakExecutor spatialExecutor =
            new WeakExecutor("SpatialIndex", 1);
    /* BUILD 9.114 degradation hunt: task-run counters
     * so a scan can separate "spatial thread busy
     * rebuilding in a quiet scene" (rebuilds/walks
     * climbing at frame rate = frustum churn) from
     * ordinary object-update throughput. The dev
     * scan's rendering-state dump prints every field
     * here; performance section repeats them. */
    public volatile long drawListRebuilds;
    public volatile long treeWalks;
    public volatile long objectsUpdateRuns;
    public volatile long terrainUpdateRuns;
    public volatile long lastDrawListRebuildMs;
    /* BUILD 9.116 spatial churn bound (Sandness:
     * rebuild churn + GC/native pressure under severe
     * thermals even at 50%/256). Frustum-only rebuild
     * dispatch coalesces to at most one per
     * REBUILD_MIN_INTERVAL_MS; the request flag stays
     * set while throttled so the next frame retries
     * (no lost rebuild, vanishing fences intact).
     * Forced rebuilds (watchdog, avatar-limit change,
     * picked-object change, initial update) bypass
     * the interval. Each rebuild allocates a fresh
     * DrawList, so bounding dispatch bounds that GC
     * churn directly. */
    public static final long REBUILD_MIN_INTERVAL_MS = 50L;
    /* BUILD 9.122 spatial rate (Moore: object-cause
     * ~12.6/s in static captures, 7,443 rebuilds /
     * 588 s; frustum suppression already works, the
     * object cause dominates). Firestorm culls per
     * frame but only dirty spatial groups rebuild
     * their draw pools (MOVED gating + slop);
     * Phoenix rebuilds the whole persistent list.
     * Object-cause dispatch now coalesces to one per
     * 100 ms (frustum stays 50 ms so camera turns
     * stay responsive; forced bypasses both). Draw
     * membership lag for a newly-visible object is
     * bounded by 100 ms; positions are read live at
     * draw, so nothing renders stale, only list
     * membership waits. */
    public static final long REBUILD_OBJECT_MIN_INTERVAL_MS
            = 100L;
    private volatile long lastRebuildDispatchMs;
    private volatile boolean forcedRebuildPending;
    public volatile long rebuildsCoalesced;
    public static boolean rebuildDue(long nowMs,
            long lastDispatchMs, boolean forced) {
        return rebuildDue(nowMs, lastDispatchMs,
                forced, 1);
    }
    public static boolean rebuildDue(long nowMs,
            long lastDispatchMs, boolean forced,
            int cause) {
        if (forced || lastDispatchMs <= 0L) return true;
        long interval = cause == 0
                ? REBUILD_OBJECT_MIN_INTERVAL_MS
                : REBUILD_MIN_INTERVAL_MS;
        return nowMs - lastDispatchMs >= interval;
    }
    /* BUILD 9.118 (Firestorm spatial comparison):
     * Firestorm culls per frame, dirties per group,
     * gates on MOVED with slop. Phoenix rebuilt the
     * persistent DrawList on every object update
     * (unconditional invalidation) and every frustum
     * change (exact equality). Three gates, forced
     * paths untouched, coalesce interval unchanged:
     * (A) object no-op suppression vs the indexed
     * snapshot (bbox epsilon 0.02 m, exemption flags
     * identical, already indexed in the same binned
     * node / MyAvatar node, matrix non-null);
     * (B) frustum epsilon vs the last WALKED frustum
     * (camera >0.05 m, any viewDistance change, or
     * MVP element delta >0.0005) -- freshest planes
     * always stored, lastWalked moves only on walk;
     * (C) 1 s heartbeat ordinary rebuild when no
     * rebuild happened and frustum/avatars differ
     * from the last rebuild. Cause counters for the
     * dev scan. */
    public static final float OBJECT_BBOX_EPSILON_M = 0.02f;
    public static final float FRUSTUM_CAMERA_EPSILON_M = 0.05f;
    public static final float FRUSTUM_MVP_EPSILON = 0.0005f;
    public static final long HEARTBEAT_MS = 1_000L;
    public volatile long frustumRequests;
    public volatile long frustumSuppressed;
    public volatile long objectUpdatesSeen;
    public volatile long objectNoOpSuppressed;
    /* BUILD 9.122: visible-moved suppressions (entry
     * already in the last draw list, moved within its
     * binned node -- membership unchanged, no rebuild). */
    public volatile long objectVisibleMovedSuppressed;
    public volatile long rebuildsForced;
    public volatile long rebuildsFrustum;
    public volatile long rebuildsObject;
    public volatile long rebuildsHeartbeat;
    public volatile long walkThrow;
    /* BUILD 9.129 incremental spatial rebuild
     * (ElvenMyst 9.128-dev: ~5.7 rebuilds/s,
     * 1,020/178 s, object-cause dominant, ~120k
     * object updates; every rebuild walked the
     * whole tree and recreated the whole visible
     * list). Object-cause rebuilds now re-walk
     * only dirty nodes and reuse clean node
     * segments; a full walk + full list still
     * runs on every frustum/forced/heartbeat
     * rebuild and at least once per
     * FULL_REBUILD_MAX_INTERVAL_MS (bounds LOD
     * downgrade dwell and any segment staleness:
     * self-healing). Toggle OFF
     * (gl_spatial_incremental) is the exact 9.128
     * path, task scheduling included. */
    public static final long FULL_REBUILD_MAX_INTERVAL_MS
            = 1_000L;
    public volatile long incrementalRebuilds;
    public volatile long fullRebuilds;
    public volatile long dirtyNodesWalked;
    public volatile long nodesReused;
    public volatile long nodesRebuilt;
    public volatile long entriesReused;
    public volatile long opaqueOrderReused;
    public volatile long objectsTasksCoalesced;
    public volatile long terrainTasksCoalesced;
    private volatile long lastFullRebuildMs;
    private final AtomicBoolean objectsTaskQueued
            = new AtomicBoolean(false);
    /* BUILD 9.197: a draw-list rebuild dispatched
     * but not yet started on the spatial thread.
     * updateDrawListIfNeeded consumes the request
     * flag before execute(), so without this the
     * drain loops could not tell a rebuild was
     * waiting behind them (scan 66: heartbeat and
     * watchdog dispatches deduped into the single
     * queued task while the objects drain held the
     * one spatial thread for over a minute). */
    private final AtomicBoolean drawListTaskQueued9197
            = new AtomicBoolean(false);
    private volatile long yieldsAtLastRebuild9197;
    private boolean rebuildWaiting9197() {
        return this.drawListUpdateRequested.get()
                || this.drawListTaskQueued9197.get();
    }
    /* BUILD 9.197: hand unprocessed drain entries
     * back to the pending sets (never dropped --
     * vanishing fence), request a rebuild if this
     * drain changed anything, re-schedule the
     * drain, and return so the queued high-
     * priority draw-list task runs next. */
    private void yieldObjectsDrain9197(
            java.util.List<DrawListObjectEntry> upd,
            int fromUpd,
            java.util.List<DrawListObjectEntry> rem,
            int fromRem, boolean changed) {
        long requeued = 0L;
        synchronized (this.objectUpdateRemoveLock) {
            for (int i = fromUpd; i < upd.size(); i++) {
                this.objectsToUpdate.add(upd.get(i));
                requeued++;
            }
            for (int i = fromRem; i < rem.size(); i++) {
                this.objectsToRemove.add(rem.get(i));
                requeued++;
            }
        }
        com.lumiyaviewer.lumiya.render.Perf9197
                .entriesRequeued9197 += requeued;
        com.lumiyaviewer.lumiya.render.Perf9197
                .objectsYields9197++;
        if (changed || this.spatialTree
                .getDrawListChanged()
                || this.spatialTree
                        .getTreeWalkNeeded()) {
            this.noteRebuildCause(0);
            this.drawListUpdateRequested.set(true);
        }
        upd.clear();
        rem.clear();
        this.scheduleObjectsUpdate();
    }
    private final AtomicBoolean terrainTaskQueued
            = new AtomicBoolean(false);

    public static boolean spatialIncrementalEnabled() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .spatialIncrementalEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Pure incremental decision (rig-tested):
     * object/forced cause only, no frustum walk
     * this task, a full rebuild inside the last
     * interval. Forced without a frustum change
     * is avatar-limit / picked / tier-refresh:
     * finalize reruns and the picked stamp
     * guards segments, so incremental is exact
     * there too (Adaptive grading must not force
     * full rebuilds). Watchdog/heartbeat set
     * frustumChanged and stay full, as do
     * frustum cause and the first rebuild. */
    public static boolean incrementalDue(
            boolean enabled, int cause,
            boolean frustumWalked, long lastFullMs,
            long nowMs) {
        return enabled && (cause == 0 || cause == 2)
                && !frustumWalked
                && lastFullMs > 0L
                && nowMs - lastFullMs
                        < FULL_REBUILD_MAX_INTERVAL_MS;
    }

    /* BUILD 9.129 task coalescing: one queued/
     * running drain task per kind; producers that
     * find it queued count coalesced and rely on
     * the drain loop's recheck (no lost wakeup:
     * the flag clears at each drain iteration,
     * before the empty check). Toggle OFF keeps
     * the exact 9.128 execute-per-add scheduling. */
    private void scheduleObjectsUpdate() {
        if (!spatialIncrementalEnabled()) {
            this.spatialExecutor.execute(
                    this.objectsUpdateTask);
            return;
        }
        if (this.objectsTaskQueued.getAndSet(true)) {
            this.objectsTasksCoalesced++;
            return;
        }
        this.spatialExecutor.execute(
                this.objectsUpdateTask);
    }

    private void scheduleTerrainUpdate() {
        if (!spatialIncrementalEnabled()) {
            this.spatialExecutor.execute(
                    this.terrainUpdate);
            return;
        }
        if (this.terrainTaskQueued.getAndSet(true)) {
            this.terrainTasksCoalesced++;
            return;
        }
        this.spatialExecutor.execute(this.terrainUpdate);
    }

    public volatile long heartbeatRequests;
    private volatile FrustrumInfo lastWalkedFrustrum;
    private volatile int avatarLimitAtLastRebuild = -1;
    private volatile boolean avatarMovedSinceRebuild;
    /* Rebuild cause of the pending request:
     * 0 object/terrain, 1 frustum, 2 forced,
     * 3 heartbeat. Forced always wins; others only
     * label an unlabelled pending request. */
    private volatile int pendingRebuildCause;
    private volatile int dispatchRebuildCause;
    private void noteRebuildCause(int cause) {
        if (cause == 2 || !this.drawListUpdateRequested
                .get()) {
            this.pendingRebuildCause = cause;
        }
    }
    public static boolean bboxWithinEpsilon(
            float[] snapshot, float[] current,
            float epsilon) {
        if (snapshot == null || current == null
                || snapshot.length < 6
                || current.length < 6) {
            return false;
        }
        for (int i = 0; i < 6; i++) {
            if (!(Math.abs(current[i] - snapshot[i])
                    <= epsilon)) {
                return false;
            }
        }
        return true;
    }
    /* Pure no-op seam: every condition is required;
     * any doubt takes today's path. */
    public static boolean objectNoOp(
            boolean snapshotValid, float[] snapshotBox,
            float[] currentBox, int snapshotFlags,
            int currentFlags, boolean sameNode,
            boolean nodeBinned, boolean matrixNonNull) {
        return snapshotValid && sameNode && nodeBinned
                && matrixNonNull
                && snapshotFlags == currentFlags
                && bboxWithinEpsilon(snapshotBox,
                        currentBox,
                        OBJECT_BBOX_EPSILON_M);
    }
    public static boolean frustumBeyondEpsilon(
            FrustrumInfo lastWalked, FrustrumInfo current) {
        if (current == null) return false;
        if (lastWalked == null) return true;
        if (current.viewDistance
                != lastWalked.viewDistance) {
            return true;
        }
        float dx = current.viewX - lastWalked.viewX;
        float dy = current.viewY - lastWalked.viewY;
        float dz = current.viewZ - lastWalked.viewZ;
        if (dx * dx + dy * dy + dz * dz
                > FRUSTUM_CAMERA_EPSILON_M
                        * FRUSTUM_CAMERA_EPSILON_M) {
            return true;
        }
        for (int i = 0; i < 16; i++) {
            if (!(Math.abs(current.mvpMatrix[i]
                    - lastWalked.mvpMatrix[i])
                    <= FRUSTUM_MVP_EPSILON)) {
                return true;
            }
        }
        return false;
    }
    /* BUILD 9.122 visible-moved seam (Firestorm
     * MOVED/slop shape): an entry that was IN the
     * last completed draw list, is still indexed in
     * the same binned node, exemption flags identical,
     * matrix non-null, and whose bbox centre moved at
     * most VISIBLE_MOVED_SLOP_M from the indexed
     * snapshot does not change list membership by
     * moving -- its world matrix is read live at
     * draw. Suppressing its rebuild is what stops a
     * standing crowd's avatar/attachment position
     * updates rebuilding the whole list at coalesce
     * rate. A culled entry (not in last list) never
     * suppresses: culled->visible must rebuild (9.97
     * fence). Snapshot refreshes on suppression, so
     * slow drift accumulates in slop-sized steps and
     * a genuinely travelling object rebuilds when it
     * crosses nodes or the heartbeat/frustum walk
     * re-culls. Avatar entries additionally set
     * avatarMovedSinceRebuild so the 1 Hz heartbeat
     * re-ranks tiers. */
    public static final float VISIBLE_MOVED_SLOP_M = 4.0f;
    public static boolean visibleMovedNoOp(
            boolean snapshotValid, float[] snapshotBox,
            float[] currentBox, int snapshotFlags,
            int currentFlags, boolean sameNode,
            boolean nodeBinned, boolean matrixNonNull,
            boolean inLastDrawList) {
        if (!snapshotValid || !sameNode || !nodeBinned
                || !matrixNonNull || !inLastDrawList
                || snapshotFlags != currentFlags
                || snapshotBox == null
                || currentBox == null
                || snapshotBox.length < 6
                || currentBox.length < 6) {
            return false;
        }
        float dx = (currentBox[0] + currentBox[3]
                - snapshotBox[0] - snapshotBox[3]) * 0.5f;
        float dy = (currentBox[1] + currentBox[4]
                - snapshotBox[1] - snapshotBox[4]) * 0.5f;
        float dz = (currentBox[2] + currentBox[5]
                - snapshotBox[2] - snapshotBox[5]) * 0.5f;
        return dx * dx + dy * dy + dz * dz
                <= VISIBLE_MOVED_SLOP_M
                        * VISIBLE_MOVED_SLOP_M;
    }

    public static boolean heartbeatDue(long nowMs,
            long lastRebuildMs, boolean frustumDiffers,
            boolean avatarsDiffer) {
        return lastRebuildMs > 0L
                && nowMs - lastRebuildMs >= HEARTBEAT_MS
                && (frustumDiffers || avatarsDiffer);
    }
    /* Exemption flags mirroring SpatialTreeNode
     * .addDrawables cull exemptions + flexi LOD
     * exemption: a flip in any of them must rebuild
     * even at an identical bbox. Picked is tree
     * state and forces its own rebuild. */
    public static int exemptionFlags(SLObjectInfo obj) {
        int flags = 0;
        try {
            if (obj.getIsAttachment()) flags |= 1;
            if (obj.isAnimatedLinkset()) flags |= 2;
            if (obj.getHoverText() != null) flags |= 4;
            if (obj.hasMediaFace()) flags |= 8;
            if (obj.particleData != null) flags |= 16;
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimDrawParams params =
                    obj.getPrimDrawParams();
            if (params != null
                    && params.getVolumeParams() != null
                    && params.getVolumeParams()
                            .isFlexible()) {
                flags |= 32;
            }
        } catch (Throwable ignored) {
            return -1;
        }
        return flags;
    }
    private final DrawListTerrainEntry[][] terrain;
    private final Map<Integer, TerrainData> terrainDirty;
    private final Object terrainLock;
    private final Runnable terrainUpdate;

    private static /* synthetic */ void getTerrain$annotations() {
    }

    public SpatialObjectIndex(DrawableStore drawableStore, int avatarCountLimit) {
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        this.drawableStore = drawableStore;
        this.avatarCountLimit = avatarCountLimit;
        this.frustrumChanged = new AtomicBoolean(false);
        this.drawListUpdateRequested = new AtomicBoolean(false);
        this.objectUpdateRemoveLock = new Object();
        Set<DrawListObjectEntry> setNewSetFromMap = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.objectsToUpdate = setNewSetFromMap;
        Set<DrawListObjectEntry> setNewSetFromMap2 = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap2, "newSetFromMap(...)");
        this.objectsToRemove = setNewSetFromMap2;
        this.terrainLock = new Object();
        Object objNewInstance = Array.newInstance((Class<?>) DrawListTerrainEntry.class, 16, 16);
        Intrinsics.checkNotNull(objNewInstance, "null cannot be cast to non-null type kotlin.Array<kotlin.Array<com.lumiyaviewer.lumiya.render.spatial.DrawListTerrainEntry?>>");
        this.terrain = (DrawListTerrainEntry[][]) objNewInstance;
        this.terrainDirty = new HashMap();
        this.lock = new Object();
        this.drawListUpdateTask = new DrawListUpdateTask();
        this.objectsUpdateTask = new ObjectsUpdateTask();
        this.terrainUpdate = new Runnable() { // from class: com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SpatialObjectIndex.terrainUpdate$lambda$4(SpatialObjectIndex.this);
            }
        };
        this.spatialTree = new SpatialTree(16, REGION_SIZE_XY, REGION_SIZE_XY, REGION_SIZE_Z, this);
        this.avatarCountLimit = avatarCountLimit;
        this.objectsInFrustrum = DrawList.INSTANCE.create(this.drawableStore, null, avatarCountLimit);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static final void terrainUpdate$lambda$4(SpatialObjectIndex this$0) {
        /* BUILD 9.129: drain-loop flag (see
         * scheduleTerrainUpdate). The while loop
         * below already drains until empty; clearing
         * first means a producer racing the tail
         * either lands in this drain or enqueues
         * the next one. */
        this$0.terrainTaskQueued.set(false);
        long drainStart9197 = System.currentTimeMillis();
        boolean yielded9197 = false;
        Object value;
        int iIntValue;
        boolean z;
        DrawListTerrainEntry drawListTerrainEntry;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        boolean z2 = false;
        this$0.terrainUpdateRuns++;
        while (this$0.initialUpdateCompleted && !this$0.indexDisabled) {
            synchronized (this$0.terrainLock) {
                Iterator<Map.Entry<Integer, TerrainData>> it = this$0.terrainDirty.entrySet().iterator();
                if (it.hasNext()) {
                    Map.Entry<Integer, TerrainData> next = it.next();
                    iIntValue = next.getKey().intValue();
                    value = next.getValue();
                    it.remove();
                    z = true;
                } else {
                    value = null;
                    iIntValue = -1;
                    z = false;
                }
                Unit unit = Unit.INSTANCE;
            }
            if (!z) {
                break;
            }
          /* BUILD 9.97: per-patch isolation; one throw must
           * not strand remaining dirty patches or skip the
           * rebuild request. */
          try {
            if (iIntValue >= 0 && value != null) {
                int i = iIntValue % 16;
                int i2 = iIntValue / 16;
                TerrainPatchInfo patchInfo = ((TerrainData) value).getPatchInfo(i, i2);
                if (patchInfo != null) {
                    Ref.ObjectRef objectRef = new Ref.ObjectRef();
                    synchronized (this$0.terrainLock) {
                        DrawListTerrainEntry drawListTerrainEntry2 = this$0.terrain[i][i2];
                        DrawListTerrainEntry t = drawListTerrainEntry2;
                        if (drawListTerrainEntry2 == null) {
                            DrawListTerrainEntry drawListTerrainEntry3 = new DrawListTerrainEntry(patchInfo, i, i2);
                            this$0.terrain[i][i2] = drawListTerrainEntry3;
                            t = drawListTerrainEntry3;
                        }
                        objectRef.element = t;
                        if (this$0.terrain[i][i2] == objectRef.element) {
                            ((DrawListTerrainEntry) objectRef.element).updatePatchInfo(patchInfo);
                        }
                        Unit unit2 = Unit.INSTANCE;
                    }
                    this$0.spatialTree.updateObject((DrawListEntry) objectRef.element);
                } else {
                    synchronized (this$0.terrainLock) {
                        drawListTerrainEntry = this$0.terrain[i][i2];
                        this$0.terrain[i][i2] = null;
                        Unit unit3 = Unit.INSTANCE;
                    }
                    if (drawListTerrainEntry != null) {
                        this$0.spatialTree.removeObject(drawListTerrainEntry);
                    }
                }
                z2 = true;
            }
          } catch (Throwable t) { z2 = true; }
          /* BUILD 9.197: yield the spatial thread
           * to a waiting draw-list rebuild; dirty
           * patches stay queued, never dropped. */
          if (com.lumiyaviewer.lumiya.render.Perf9197
                  .drainYieldDue9197(drainStart9197,
                          System.currentTimeMillis(),
                          this$0.rebuildWaiting9197())) {
              boolean more9197;
              synchronized (this$0.terrainLock) {
                  more9197 = !this$0.terrainDirty
                          .isEmpty();
              }
              if (more9197) {
                  com.lumiyaviewer.lumiya.render
                          .Perf9197.terrainYields9197++;
                  yielded9197 = true;
                  break;
              }
          }
        }
        if (z2) {
            this$0.noteRebuildCause(0);
            this$0.drawListUpdateRequested.set(true);
        }
        if (yielded9197) {
            this$0.scheduleTerrainUpdate();
        }
    }

    /* JADX INFO: compiled from: SpatialObjectIndex.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\b\u0010\u0004\u001a\u00020\u0005H\u0016¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex$DrawListUpdateTask;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue$LowPriority;", "(Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;)V", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class DrawListUpdateTask implements Runnable, WeakQueue.HighPriority { /* BUILD 9.81: was LowPriority */
        public DrawListUpdateTask() {
        }

        @Override // java.lang.Runnable
        public void run() {
            SpatialObjectIndex.this
                    .drawListTaskQueued9197.set(false);
            int sampleToken9136 = com.lumiyaviewer.lumiya
                    .render.Perf9136.begin(
                    com.lumiyaviewer.lumiya.render.Perf9136
                            .CAT_SPATIAL_REBUILD);
            try {
                runBody9136();
            } finally {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .end(sampleToken9136);
            }
        }

        private void runBody9136() {
            if (SpatialObjectIndex.this.initialUpdateCompleted && !SpatialObjectIndex.this.indexDisabled) {
                /* BUILD 9.91: rebuild whenever the frustum
                 * walked, not only on depth-bin change --
                 * bin-gating let per-object-culled prims
                 * stay culled after turning back (world
                 * drifted empty in stores). Throttle in
                 * onFinishFrame bounds rebuild rate.
                 * Exception-isolated: one throw must not
                 * freeze the list at the old frustum.
                 * BUILD 9.129: a frustum change still
                 * walks the whole tree and rebuilds the
                 * whole list (exact 9.128). An
                 * object-cause rebuild with no frustum
                 * change and a full rebuild inside the
                 * last second instead re-walks only
                 * dirty nodes against the last walked
                 * planes and reuses clean segments --
                 * membership for changed entries is
                 * recomputed immediately (dirty walk
                 * re-bins, dirty segments re-cull), so
                 * invisible->visible, teleport/relogin
                 * repopulation (initial/forced/frustum
                 * full) and picked/HUD/avatar entries
                 * (stamp + finalize) are preserved. */
                boolean walked = false;
                boolean frustumWalked = false;
                boolean incremental = false;
                boolean frustumChanged = SpatialObjectIndex
                        .this.frustrumChanged
                        .getAndSet(false);
                try {
                    if (frustumChanged) {
                        FrustrumPlanes fp = SpatialObjectIndex.this.frustrumPlanes;
                        FrustrumInfo fi = SpatialObjectIndex.this.frustrumInfo;
                        if (fp != null && fi != null) {
                            SpatialObjectIndex.this.treeWalks++;
                            SpatialObjectIndex.this.spatialTree.walkTree(fp, fi);
                            /* BUILD 9.118: lastWalked
                             * moves only on a completed
                             * walk. */
                            SpatialObjectIndex.this.lastWalkedFrustrum = fi;
                            walked = true;
                            frustumWalked = true;
                        } else {
                            /* BUILD 9.97: no viewport yet --
                             * re-request instead of consuming
                             * the rebuild silently. */
                            SpatialObjectIndex.this.frustrumChanged.set(true);
                            SpatialObjectIndex.this.drawListUpdateRequested.set(true);
                        }
                    }
                } catch (Throwable t) {
                    SpatialObjectIndex.this.walkThrow++;
                    /* BUILD 9.97: walk throw must not latch
                     * a partial tree while camera still. */
                    walked = true;
                    frustumWalked = true;
                    SpatialObjectIndex.this.frustrumChanged.set(true);
                    SpatialObjectIndex.this.drawListUpdateRequested.set(true);
                }
                if (!walked
                        && (SpatialObjectIndex.this.spatialTree.getTreeWalkNeeded()
                                || SpatialObjectIndex.this.spatialTree.getDrawListChanged())) {
                    long nowMs = System.currentTimeMillis();
                    incremental = incrementalDue(
                            spatialIncrementalEnabled(),
                            SpatialObjectIndex.this
                                    .dispatchRebuildCause,
                            frustumWalked || frustumChanged,
                            SpatialObjectIndex.this
                                    .lastFullRebuildMs,
                            nowMs);
                    if (incremental) {
                        try {
                            SpatialObjectIndex.this
                                    .dirtyNodesWalked +=
                                    SpatialObjectIndex.this
                                            .spatialTree
                                            .walkDirtyNodes();
                        } catch (Throwable t) {
                            /* Dirty-walk throw: fall
                             * back to the full 9.128
                             * walk below, never latch
                             * a partial tree. */
                            SpatialObjectIndex.this.walkThrow++;
                            incremental = false;
                        }
                    }
                    if (!incremental) {
                        /* BUILD 9.106: update-triggered
                         * rebuild re-walks with current
                         * planes instead of per-object
                         * culling against the previous
                         * camera pose's cullPlanes
                         * (vanishing suspect class). This
                         * remains the toggle-OFF, forced,
                         * heartbeat and 1 s-refresh path. */
                        try {
                            FrustrumPlanes fp2 = SpatialObjectIndex.this.frustrumPlanes;
                            FrustrumInfo fi2 = SpatialObjectIndex.this.frustrumInfo;
                            if (fp2 != null && fi2 != null) {
                                SpatialObjectIndex.this.treeWalks++;
                                SpatialObjectIndex.this.spatialTree.walkTree(fp2, fi2);
                                SpatialObjectIndex.this.lastWalkedFrustrum = fi2;
                                walked = true;
                            }
                        } catch (Throwable t) {
                            SpatialObjectIndex.this.walkThrow++;
                            SpatialObjectIndex.this.frustrumChanged.set(true);
                            SpatialObjectIndex.this.drawListUpdateRequested.set(true);
                        }
                    }
                }
                if (walked || incremental
                        || SpatialObjectIndex.this.spatialTree.getDrawListChanged()) {
                    try {
                        SpatialObjectIndex.this.objectsInFrustrum = SpatialObjectIndex.this.getObjectsInCells(SpatialObjectIndex.this.avatarCountLimit, incremental);
                    SpatialObjectIndex.this.drawListRebuilds++;
                    long rebuildMs = System.currentTimeMillis();
                    /* BUILD 9.197 recovery proof: a
                     * rebuild completing after long
                     * staleness, and whether a drain
                     * yield freed the thread for it. */
                    if (com.lumiyaviewer.lumiya.render
                            .Perf9197.staleRecovery9197(
                            SpatialObjectIndex.this
                                    .lastDrawListRebuildMs,
                            rebuildMs)) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9197
                                .staleRecoveries9197++;
                    }
                    long yieldsNow9197 =
                            com.lumiyaviewer.lumiya.render
                                    .Perf9197
                                    .objectsYields9197
                            + com.lumiyaviewer.lumiya.render
                                    .Perf9197
                                    .terrainYields9197;
                    if (yieldsNow9197
                            > SpatialObjectIndex.this
                                    .yieldsAtLastRebuild9197) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9197
                                .rebuildsAfterYield9197++;
                        SpatialObjectIndex.this
                                .yieldsAtLastRebuild9197
                                = yieldsNow9197;
                    }
                    SpatialObjectIndex.this.lastDrawListRebuildMs = rebuildMs;
                    if (incremental) {
                        SpatialObjectIndex.this
                                .incrementalRebuilds++;
                    } else {
                        SpatialObjectIndex.this
                                .fullRebuilds++;
                        SpatialObjectIndex.this
                                .lastFullRebuildMs = rebuildMs;
                    }
                    SpatialObjectIndex.this.avatarLimitAtLastRebuild = SpatialObjectIndex.this.avatarCountLimit;
                    SpatialObjectIndex.this.avatarMovedSinceRebuild = false;
                    switch (SpatialObjectIndex.this.dispatchRebuildCause) {
                        case 1: SpatialObjectIndex.this.rebuildsFrustum++; break;
                        case 2: SpatialObjectIndex.this.rebuildsForced++; break;
                        case 3: SpatialObjectIndex.this.rebuildsHeartbeat++; break;
                        default: SpatialObjectIndex.this.rebuildsObject++; break;
                    }
                    } catch (Throwable t) {
                        SpatialObjectIndex.this.drawListUpdateRequested.set(true);
                    }
                }
            }
        }
    }

    /* JADX INFO: compiled from: SpatialObjectIndex.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0016¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex$ObjectsUpdateTask;", "Ljava/lang/Runnable;", "(Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;)V", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class ObjectsUpdateTask implements Runnable {
        public ObjectsUpdateTask() {
        }

        @Override // java.lang.Runnable
        public void run() {
            /* BUILD 9.137 sampling: spatial objects-
             * update runs (outside the 9.136 rebuild
             * wrapper). */
            int sampleToken9137 =
                    com.lumiyaviewer.lumiya.render
                            .Perf9136.begin(
                            com.lumiyaviewer.lumiya.render
                                    .Perf9136
                                    .CAT_SPATIAL_OBJECTS);
            try {
                run9137();
            } finally {
                com.lumiyaviewer.lumiya.render
                        .Perf9136.end(sampleToken9137);
            }
        }

        private void run9137() {
            /* BUILD 9.129 drain loop: clear the queued
             * flag, drain, and repeat while producers
             * added more during processing. With the
             * toggle OFF each run still drains exactly
             * once per execute as 9.128 (the loop only
             * repeats when work arrived mid-drain,
             * which 9.128 handled by the next queued
             * run -- same entries, same order). */
            long drainStart9197 =
                    System.currentTimeMillis();
            while (true) {
            SpatialObjectIndex.this.objectsTaskQueued
                    .set(false);
            SpatialObjectIndex.this.objectsUpdateRuns++;
            if (SpatialObjectIndex.this.initialUpdateCompleted && !SpatialObjectIndex.this.indexDisabled) {
                /* BUILD 9.137 allocation: reusable
                 * snapshot lists (was toArray(new [0])
                 * twice per run). Same snapshot-under-
                 * lock, same order, cleared after use;
                 * OFF = exact 9.136 arrays. This task
                 * runs on the single spatial executor,
                 * so the lists cannot be re-entered. */
                /* BUILD 9.189: unconditional reuse
                 * (was gated behind gl_gc_reduction,
                 * OFF in Nessa's scanned good set so
                 * the toArray snapshots allocated
                 * every run; spatialObjects ~3.9
                 * MB/s in scan 54). Same snapshot-
                 * under-lock, same order, cleared
                 * after use, single spatial executor. */
                boolean reuse9137 = true;
                com.lumiyaviewer.lumiya.render.Perf9189
                        .spatialSnapshotReuse9189++;
                java.util.List<DrawListObjectEntry>
                        upd9137 = null;
                java.util.List<DrawListObjectEntry>
                        rem9137 = null;
                DrawListObjectEntry[] updArr9137 = null;
                DrawListObjectEntry[] remArr9137 = null;
                synchronized (SpatialObjectIndex.this
                        .objectUpdateRemoveLock) {
                    if (reuse9137) {
                        if (SpatialObjectIndex.this
                                .snapUpdate9137 == null) {
                            SpatialObjectIndex.this
                                    .snapUpdate9137 =
                                    new java.util
                                            .ArrayList<
                                            DrawListObjectEntry>();
                            SpatialObjectIndex.this
                                    .snapRemove9137 =
                                    new java.util
                                            .ArrayList<
                                            DrawListObjectEntry>();
                        }
                        upd9137 = SpatialObjectIndex.this
                                .snapUpdate9137;
                        rem9137 = SpatialObjectIndex.this
                                .snapRemove9137;
                        upd9137.clear();
                        rem9137.clear();
                        upd9137.addAll(SpatialObjectIndex
                                .this.objectsToUpdate);
                        rem9137.addAll(SpatialObjectIndex
                                .this.objectsToRemove);
                        com.lumiyaviewer.lumiya.render
                                .Perf9137
                                .spatialSnapshotReuse9137++;
                    } else {
                        updArr9137 = SpatialObjectIndex
                                .this.objectsToUpdate
                                .toArray(new
                                        DrawListObjectEntry[0]);
                        remArr9137 = SpatialObjectIndex
                                .this.objectsToRemove
                                .toArray(new
                                        DrawListObjectEntry[0]);
                    }
                    SpatialObjectIndex.this.objectsToUpdate.clear();
                    SpatialObjectIndex.this.objectsToRemove.clear();
                }
                boolean z = false;
                /* BUILD 9.91: per-entry isolation -- one
                 * throwing entry must not drop the batch
                 * tail (sim will not resend). */
                if (reuse9137) {
                    for (int ui = 0; ui < upd9137.size();
                            ui++) {
                        /* BUILD 9.197: mid-batch yield
                         * to a waiting rebuild; the
                         * unprocessed tail is re-queued
                         * whole, never dropped. */
                        if (ui > 0 && (ui & 127) == 0
                                && com.lumiyaviewer.lumiya
                                        .render.Perf9197
                                        .drainYieldDue9197(
                                        drainStart9197,
                                        System
                                        .currentTimeMillis(),
                                        SpatialObjectIndex
                                        .this
                                        .rebuildWaiting9197())) {
                            SpatialObjectIndex.this
                                    .yieldObjectsDrain9197(
                                    upd9137, ui,
                                    rem9137, 0, z);
                            return;
                        }
                        DrawListObjectEntry e =
                                upd9137.get(ui);
                        try {
                            z |= !e.getObjectInfo().getIsDead() ? SpatialObjectIndex.this.handleUpdateObject(e) : SpatialObjectIndex.this.handleRemoveObject(e);
                        } catch (Throwable t) {
                            z = true;
                        }
                    }
                    for (int ri = 0; ri < rem9137.size();
                            ri++) {
                        if (ri > 0 && (ri & 127) == 0
                                && com.lumiyaviewer.lumiya
                                        .render.Perf9197
                                        .drainYieldDue9197(
                                        drainStart9197,
                                        System
                                        .currentTimeMillis(),
                                        SpatialObjectIndex
                                        .this
                                        .rebuildWaiting9197())) {
                            SpatialObjectIndex.this
                                    .yieldObjectsDrain9197(
                                    upd9137,
                                    upd9137.size(),
                                    rem9137, ri, z);
                            return;
                        }
                        DrawListObjectEntry e =
                                rem9137.get(ri);
                        try {
                            z |= SpatialObjectIndex.this.handleRemoveObject(e);
                        } catch (Throwable t) {
                            z = true;
                        }
                    }
                    upd9137.clear();
                    rem9137.clear();
                } else {
                    for (DrawListObjectEntry drawListObjectEntry : updArr9137) {
                        try {
                            z |= !drawListObjectEntry.getObjectInfo().getIsDead() ? SpatialObjectIndex.this.handleUpdateObject(drawListObjectEntry) : SpatialObjectIndex.this.handleRemoveObject(drawListObjectEntry);
                        } catch (Throwable t) {
                            z = true;
                        }
                    }
                    for (DrawListObjectEntry drawListObjectEntry2 : remArr9137) {
                        try {
                            z |= SpatialObjectIndex.this.handleRemoveObject(drawListObjectEntry2);
                        } catch (Throwable t) {
                            z = true;
                        }
                    }
                }
                if (z || SpatialObjectIndex.this.spatialTree.getDrawListChanged() || SpatialObjectIndex.this.spatialTree.getTreeWalkNeeded()) {
                    SpatialObjectIndex.this.noteRebuildCause(0);
                    SpatialObjectIndex.this.drawListUpdateRequested.set(true);
                }
            }
            boolean empty9197;
            synchronized (SpatialObjectIndex.this
                    .objectUpdateRemoveLock) {
                empty9197 = SpatialObjectIndex.this
                                .objectsToUpdate.isEmpty()
                        && SpatialObjectIndex.this
                                .objectsToRemove.isEmpty();
            }
            if (empty9197) {
                break;
            }
            /* BUILD 9.197: producers kept the drain
             * alive past its budget while a rebuild
             * waits -- re-schedule and yield instead
             * of looping (scan 66 freeze). With no
             * rebuild waiting this never fires and
             * the drain is exact prior behaviour. */
            if (com.lumiyaviewer.lumiya.render.Perf9197
                    .drainYieldDue9197(drainStart9197,
                            System.currentTimeMillis(),
                            SpatialObjectIndex.this
                                    .rebuildWaiting9197())) {
                com.lumiyaviewer.lumiya.render.Perf9197
                        .objectsYields9197++;
                SpatialObjectIndex.this
                        .scheduleObjectsUpdate();
                return;
            }
            }
        }
    }

    public final DrawList getObjectsInCells(int i) {
        return getObjectsInCells(i, false);
    }

    public final DrawList getObjectsInCells(int i,
            boolean incremental) {
        DrawList previous = this.objectsInFrustrum;
        DrawList create = DrawList.INSTANCE.create(this.drawableStore, previous, i);
        this.spatialTree.addDrawables(create,
                incremental);
        if (create.initRenderPasses(previous)) {
            this.opaqueOrderReused++;
        }
        return create;
    }

    public final boolean handleRemoveObject(DrawListObjectEntry drawListObjectEntry) {
        Intrinsics.checkNotNullParameter(drawListObjectEntry, "drawListObjectEntry");
        /* BUILD 9.118: removal invalidates the indexed
         * snapshot -- a re-add is a first-add and must
         * take today's path. */
        drawListObjectEntry.clearIndexedSnapshot();
        this.spatialTree.removeObject(drawListObjectEntry);
        drawListObjectEntry.getObjectInfo().clearDrawListEntry();
        return false;
    }

    public final boolean handleUpdateObject(DrawListObjectEntry drawListObjectEntry) {
        Intrinsics.checkNotNullParameter(drawListObjectEntry, "drawListObjectEntry");
        this.objectUpdatesSeen++;
        drawListObjectEntry.updateBoundingBox();
        /* BUILD 9.118 no-op suppression (gate A):
         * identical exemption flags, bbox within
         * 0.02 m of the INDEXED snapshot (drift
         * accumulates against it), already indexed in
         * the same binned node (MyAvatar node counts
         * as binned -- it is always in the list), and
         * a non-null world matrix. Anything else --
         * first-add, unbinned, exemption flip, null
         * matrix, real move -- takes today's path
         * exactly, including addEntry invalidation. */
        SLObjectInfo obj = drawListObjectEntry.getObjectInfo();
        int flags = exemptionFlags(obj);
        com.lumiyaviewer.lumiya.utils.InlineList<DrawListEntry>
                list = drawListObjectEntry.getList();
        boolean sameNode = list != null
                && this.spatialTree.peekNodeForObject(
                        drawListObjectEntry) == list;
        boolean nodeBinned = list instanceof MyAvatarTreeNode
                || (list instanceof SpatialTreeNode
                        && ((SpatialTreeNode) list)
                                .getDepthBin() != -1);
        if (objectNoOp(
                drawListObjectEntry.indexedSnapshotValid,
                drawListObjectEntry.indexedBoundingBox,
                drawListObjectEntry.boundingBox,
                drawListObjectEntry.indexedExemptionFlags,
                flags, sameNode, nodeBinned,
                obj.getWorldMatrix() != null)) {
            this.objectNoOpSuppressed++;
            if (drawListObjectEntry
                    instanceof DrawListAvatarEntry) {
                this.avatarMovedSinceRebuild = true;
            }
            return false;
        }
        /* BUILD 9.122 visible-moved suppression. */
        if (visibleMovedNoOp(
                drawListObjectEntry.indexedSnapshotValid,
                drawListObjectEntry.indexedBoundingBox,
                drawListObjectEntry.boundingBox,
                drawListObjectEntry.indexedExemptionFlags,
                flags, sameNode, nodeBinned,
                obj.getWorldMatrix() != null,
                drawListObjectEntry.inListGen != 0
                        && drawListObjectEntry.inListGen
                                == this.spatialTree.lastAddGen)) {
            this.objectVisibleMovedSuppressed++;
            drawListObjectEntry.snapshotIndexed(flags);
            if (drawListObjectEntry
                    instanceof DrawListAvatarEntry) {
                this.avatarMovedSinceRebuild = true;
            }
            return false;
        }
        this.spatialTree.updateObject(drawListObjectEntry);
        drawListObjectEntry.snapshotIndexed(flags);
        return false;
    }

    private final void removeObject(DrawListObjectEntry drawListObjectEntry) {
        boolean remove;
        synchronized (this.objectUpdateRemoveLock) {
            remove = this.objectsToUpdate.remove(drawListObjectEntry) | this.objectsToRemove.add(drawListObjectEntry);
            Unit unit = Unit.INSTANCE;
        }
        if (remove && this.initialUpdateCompleted && !this.indexDisabled) {
            this.scheduleObjectsUpdate();
        }
    }

    /* BUILD 9.104: initial spatial init runs on this
     * index's own spatial thread, not the single pausable
     * PrimCompute geometry thread where it queued behind
     * the whole construction backlog (sky-only at 119 FPS
     * after relogin, chat alive). */
    public final void executeOnSpatialThread(Runnable runnable) {
        this.spatialExecutor.execute(runnable);
    }

    public final boolean isInitialUpdateCompleted() {
        return this.initialUpdateCompleted;
    }

    public final boolean isIndexDisabled() {
        return this.indexDisabled;
    }

    /* BUILD 9.104: watchdog rebuild request -- re-walk
     * the frustum even if a request was consumed while
     * gated or a walk latched a partial tree. */
    public final void requestDrawListRebuild() {
        if (this.initialUpdateCompleted && !this.indexDisabled) {
            /* BUILD 9.118: watchdog bypasses the
             * frustum epsilon gate entirely (it sets
             * frustrumChanged directly, never through
             * setViewport). */
            this.noteRebuildCause(2);
            this.forcedRebuildPending = true;
            this.frustrumChanged.set(true);
            this.drawListUpdateRequested.set(true);
        }
    }

    public final void completeInitialUpdate() {
        this.initialUpdateCompleted = true;
        if (this.indexDisabled) {
            return;
        }
        this.scheduleObjectsUpdate();
        this.scheduleTerrainUpdate();
        this.drawListUpdateRequested.set(true);
    }

    public final void disableIndex() {
        this.indexDisabled = true;
    }

    public final DrawableAvatar getDrawableAvatar(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        return this.drawableStore.drawableAvatarCache.getIfPresent(objectInfo);
    }

    public final DrawableAvatarStub getDrawableAvatarStub(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        return this.drawableStore.drawableAvatarStubCache.getIfPresent(objectInfo);
    }

    public final DrawList getObjectsInFrustrum() {
        return this.objectsInFrustrum;
    }

    /* BUILD 9.106: watchdog signature (identity). */
    public final FrustrumInfo getFrustrumInfo() {
        return this.frustrumInfo;
    }

    public final void requestEntryRemoval(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        if (drawListEntry instanceof DrawListObjectEntry) {
            removeObject((DrawListObjectEntry) drawListEntry);
        }
    }

    public final void setAvatarCountLimit(int avatarCountLimit) {
        /* BUILD 9.94: a limit change (Adaptive grading, manual
         * setting, restore) must rebuild the draw list, or
         * standing still it only bites on the next frustum
         * walk and the change is invisible. */
        if (avatarCountLimit == this.avatarCountLimit) return;
        this.avatarCountLimit = avatarCountLimit;
        this.noteRebuildCause(2);
        this.forcedRebuildPending = true;
        this.spatialTree.setDrawListChanged();
        if (this.initialUpdateCompleted && !this.indexDisabled) {
            this.drawListUpdateRequested.set(true);
        }
    }

    /* BUILD 9.120 restore fix: force a draw-list
     * rebuild with a fresh avatar tier resort at
     * the current limit, whether or not the limit
     * value changed (setAvatarCountLimit early-
     * returns on an unchanged value, which is how
     * a restored limit could leave graded tiers
     * standing). */
    public final void forceAvatarTierRefresh() {
        this.spatialTree.invalidateAvatarTiers();
        this.noteRebuildCause(2);
        this.forcedRebuildPending = true;
        if (this.initialUpdateCompleted
                && !this.indexDisabled) {
            this.drawListUpdateRequested.set(true);
        }
    }

    /* BUILD 9.44 (FPS audit #3): picked prim for the
     * per-object cull exemption; a change forces a draw-list
     * rebuild so the newly picked prim is in the list for
     * DrawIfPicked even if it was culled a moment before. */
    public final void setPickedObject(SLObjectInfo objectInfo) {
        if (this.spatialTree.setPickedObject(objectInfo)
                && this.initialUpdateCompleted && !this.indexDisabled) {
            this.noteRebuildCause(2);
            this.forcedRebuildPending = true;
            this.drawListUpdateRequested.set(true);
        }
    }

    public final void setViewport(FrustrumInfo frustrumInfo, FrustrumPlanes frustrumPlanes) {
        Intrinsics.checkNotNullParameter(frustrumInfo, "frustrumInfo");
        Intrinsics.checkNotNullParameter(frustrumPlanes, "frustrumPlanes");
        this.frustumRequests++;
        synchronized (this.lock) {
            /* BUILD 9.118 frustum epsilon (gate B):
             * freshest info/planes always stored (a
             * later forced/heartbeat walk uses the
             * current pose, never a stale one), but the
             * rebuild request fires only when the pose
             * moved beyond epsilon vs the last WALKED
             * frustum -- sub-epsilon jitter no longer
             * rebuilds, and slow drift accumulates
             * against lastWalked until it crosses.
             * Exact-equality suppression is subsumed.
             * Only setViewport is gated; watchdog and
             * other forced paths set frustrumChanged
             * directly and bypass this entirely. */
            this.frustrumInfo = frustrumInfo;
            this.frustrumPlanes = frustrumPlanes;
            if (frustumBeyondEpsilon(
                    this.lastWalkedFrustrum, frustrumInfo)) {
                this.frustrumChanged.set(true);
                if (this.initialUpdateCompleted && !this.indexDisabled) {
                    this.noteRebuildCause(1);
                    this.drawListUpdateRequested.set(true);
                }
            } else {
                this.frustumSuppressed++;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final boolean updateDrawListIfNeeded() {
        /* BUILD 9.118 heartbeat (gate C): no rebuild
         * for 1 s while the frustum drifted from the
         * last walked pose (sub-epsilon accumulation
         * that never crossed, e.g. a slow turn held
         * under the MVP epsilon per walk) or avatars
         * differ (limit changed without a rebuild, or
         * avatar updates were no-op suppressed) --
         * request an ORDINARY rebuild. It coalesces
         * through rebuildDue like any other; forced
         * paths are unchanged. */
        if (!this.drawListUpdateRequested.get()
                && this.initialUpdateCompleted
                && !this.indexDisabled) {
            boolean frustumDiffers = this.frustrumInfo != null
                    && this.lastWalkedFrustrum != null
                    && !Intrinsics.areEqual(
                            this.frustrumInfo,
                            this.lastWalkedFrustrum);
            boolean avatarsDiffer =
                    this.avatarMovedSinceRebuild
                    || (this.avatarLimitAtLastRebuild >= 0
                            && this.avatarCountLimit
                                    != this.avatarLimitAtLastRebuild);
            if (heartbeatDue(System.currentTimeMillis(),
                    this.lastDrawListRebuildMs,
                    frustumDiffers, avatarsDiffer)) {
                this.heartbeatRequests++;
                this.noteRebuildCause(3);
                this.frustrumChanged.set(true);
                this.drawListUpdateRequested.set(true);
            }
        }
        if (!this.drawListUpdateRequested.get()) {
            return false;
        }
        long nowMs = System.currentTimeMillis();
        if (!rebuildDue(nowMs, this.lastRebuildDispatchMs,
                this.forcedRebuildPending,
                this.pendingRebuildCause)) {
            this.rebuildsCoalesced++;
            return false;
        }
        if (!this.drawListUpdateRequested.getAndSet(false)) {
            return false;
        }
        this.forcedRebuildPending = false;
        this.dispatchRebuildCause = this.pendingRebuildCause;
        this.pendingRebuildCause = 0;
        this.lastRebuildDispatchMs = nowMs;
        if (this.drawListTaskQueued9197
                .getAndSet(true)) {
            /* BUILD 9.197: dispatch deduped into
             * the already-queued task (scan 66
             * heartbeat/watchdog pattern); the
             * queued task reads fresh state when
             * the drain yields it the thread. */
            com.lumiyaviewer.lumiya.render.Perf9197
                    .dispatchWhileQueued9197++;
        }
        this.spatialExecutor.execute(this.drawListUpdateTask);
        return true;
    }

    public final void updateObject(DrawListObjectEntry drawListObjectEntry) {
        boolean add;
        Intrinsics.checkNotNullParameter(drawListObjectEntry, "drawListObjectEntry");
        synchronized (this.objectUpdateRemoveLock) {
            add = (!drawListObjectEntry.getObjectInfo().getIsDead() ? this.objectsToUpdate : this.objectsToRemove).add(drawListObjectEntry);
            Unit unit = Unit.INSTANCE;
        }
        if (add && this.initialUpdateCompleted && !this.indexDisabled) {
            this.scheduleObjectsUpdate();
        }
    }

    public final void updateTerrainPatch(int i, int i2, TerrainData terrainData) {
        Intrinsics.checkNotNullParameter(terrainData, "terrainData");
        synchronized (this.terrainLock) {
            this.terrainDirty.put(Integer.valueOf((i2 * 16) + i), terrainData);
            Unit unit = Unit.INSTANCE;
        }
        if (this.initialUpdateCompleted && !this.indexDisabled) {
            this.scheduleTerrainUpdate();
        }
    }
}
