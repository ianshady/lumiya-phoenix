package com.lumiyaviewer.lumiya.render.animesh;

import android.opengl.GLES30;
import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSequenceInfo;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.render.avatar.AvatarAnimationList;
import com.lumiyaviewer.lumiya.render.avatar.AvatarAnimationState;
import com.lumiyaviewer.lumiya.render.avatar.AvatarShapeParams;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParams;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * ANIMESH (unified4): a 1:1 port of Firestorm's LLControlAvatar design
 * (indra/newview/llcontrolavatar.cpp) onto Lumiya's avatar machinery.
 *
 * One ControlAvatar exists per animesh linkset, keyed by the root
 * prim. It is a dummy character: it owns an {@link AvatarSkeleton}
 * built from the NEUTRAL (LAD default) shape — Firestorm's control
 * avatar has default motions disabled and no shape/appearance of its
 * own — plus the linkset's joint-position overrides collected from its
 * rigged meshes, exactly as {@code DrawableAvatar.doShapeParamsUpdate}
 * builds a wearer's skeleton. The object's own animations, signaled
 * by the simulator through the ObjectAnimation message and stored per
 * volume on {@link SLObjectInfo}, are evaluated through the same
 * {@link AvatarAnimationState} / {@link AvatarAnimationList} /
 * {@link AnimationSkeletonData} stack real avatars use (including the
 * FIX1 blend-unit discipline and unified3's D1+D6 composition fix,
 * which live inside that stack).
 *
 * Draw: rigged volumes of the linkset skin against this skeleton
 * through the existing rigged draw path (DrawableObject.DrawRigged30
 * / DrawRigged), with the model matrix composed by
 * {@link #composeModelMatrix} — the port of Firestorm's
 * matchVolumeTransform, including the MAINT-8671 bind-shape rotation
 * composition and the MAX_LEGAL_OFFSET / MAX_LEGAL_SIZE constraint
 * fixups of getNewConstraintFixups.
 */
public final class ControlAvatar {
    // Firestorm llcontrolavatar.h: MAX_LEGAL_OFFSET / MAX_LEGAL_SIZE.
    public static final float MAX_LEGAL_OFFSET = 3.0f;
    public static final float MAX_LEGAL_SIZE = 64.0f;

    private final SLObjectInfo rootObject;
    private volatile boolean dead;
    private volatile boolean playing;

    // Animation state, mirroring DrawableAvatar's bookkeeping.
    private final Object animationLock = new Object();
    private final Map<UUID, AnimationSequenceInfo> sequenceInfos = new HashMap<>();
    private final Map<UUID, AvatarAnimationState> animations = new HashMap<>();
    private volatile AvatarAnimationList runningAnimations;
    private final AnimationSkeletonData animationSkeletonData = new AnimationSkeletonData();
    private final Runnable animationDataReady = new Runnable() {
        @Override
        public void run() {
            updateRunningAnimations();
            AvatarSkeleton skel = skeleton;
            if (skel != null) {
                skel.setForceAnimate();
            }
        }
    };

    // Skeleton. BUILD 53 (structural rebuild, changes 2+3): the
    // skeleton EXISTS FROM CONSTRUCTION -- the constructor builds
    // the complete default skeleton (standard avatar skeleton,
    // neutral shape, no overrides) synchronously, exactly as
    // Firestorm's LLControlAvatar is a full LLVOAvatar from
    // creation. There is no "unbuilt" state and no build state
    // machine: no triggers, no pending latch gating anything.
    // Joint overrides are layered by CONTINUOUS RECONCILIATION:
    // whenever the collected rigged set changes, a reconciliation
    // pass on PrimComputeExecutor recomputes the fold (the same
    // composition the old buildSkeleton computed) and hands the
    // replacement skeleton over through updatedSkeleton; the swap
    // in runAnimations composes it before any draw can consume
    // it. Reconciliation is advisory refinement -- a pass that is
    // delayed, coalesced or lost changes WHEN overrides land,
    // never WHETHER the prims have their own skeleton to draw
    // against. The pass's Runnable is held in a field
    // (reconcileTask) for its whole life: the build-request audit
    // (build-request-audit.md) convicted build 52's unretained
    // inline Runnable, GC-collected from PrimComputeExecutor's
    // weak queue while its pending latch stayed set, as the
    // never-build mechanism.
    private volatile AvatarSkeleton skeleton;
    private final AtomicReference<AvatarSkeleton> updatedSkeleton = new AtomicReference<>();
    private final AtomicBoolean reconcilePending = new AtomicBoolean(false);
    private volatile List<DrawableObject> riggedMeshes = Collections.emptyList();
    private final AtomicInteger riggedMeshesVersion = new AtomicInteger(0);
    // The fold version the current skeleton state reflects. The
    // construction skeleton IS the reconciliation of version 0
    // (the empty fold), so this starts at 0, not -1.
    private volatile int lastReconciledVersion = 0;
    // Joint-override count of the last applied reconciliation.
    private volatile int lastReconciledJointCount = 0;
    // BUILD 9.17: attachment point the last applied
    // reconciliation was computed for. The pelvis-zero parity
    // rule (below) is gated on attachment state, so a point
    // change (re-wear at another point, standalone ->
    // attached) must re-reconcile even when the rigged set is
    // unchanged; refreshRiggedMeshes polls for it.
    // Integer.MIN_VALUE = no reconciliation yet.
    private volatile int lastReconciledAttachmentID = Integer.MIN_VALUE;
    // BUILD 9.98: standalone-placed state the last applied
    // reconciliation was computed for (pelvis-zero parity now
    // engages there too, so a placed<->nested/attached flip
    // must re-reconcile even at an unchanged attachmentID).
    private volatile boolean lastReconciledStandalonePlaced;
    // BUILD 9.17: whether the last applied reconciliation
    // engaged the pelvis-zero parity rule (rig view).
    private volatile boolean pelvisZeroEngaged;
    // Per-volume signaled-animation versions last consumed by
    // updateAnimations(), keyed by the volume's UUID.
    // BUILD 9.98: was keyed by local ID -- a replacement volume
    // reusing the local ID at the same version (both commonly
    // 1) was never diffed. UUID identity cannot collide that
    // way; entries are pruned to the live linkset each poll.
    private final Map<UUID, Integer> seenSignaledVersions = new HashMap<>();

    // GL state (render thread only).
    private GLLoadableBuffer jointMatrixBuffer;
    private boolean jointMatrixUpdated;
    private long lastAnimationUpdateTimeMs;

    // Constraint fixups (Firestorm mPositionConstraintFixup /
    // mScaleConstraintFixup). The position fixup is applied in world
    // axes; the scale fixup is applied as a uniform scale in skeleton
    // space inside the model matrix — the documented substitution for
    // Firestorm's recursive joint scaling, which Lumiya's skeleton
    // API (read-only bone scales) does not admit.
    private float fixupPosX;
    private float fixupPosY;
    private float fixupPosZ;
    private float scaleFixup = 1.0f;
    // World-space extents of the posed skeleton (Firestorm's
    // mLastAnimExtents), approximated by the joint positions — see
    // updateConstraintFixups().
    private final float[] lastAnimExtents = new float[6];
    private boolean lastAnimExtentsValid;

    private final float[] modelMatrix = new float[16];
    private final float[] scratchMatrix = new float[16];

    /* BUILD 9.140 allocation scratch (render thread,
     * same confinement as modelMatrix/rootWorldState;
     * GC toggle gated, OFF allocates exactly as
     * 9.139). Standalone/HUD compose ran per prim per
     * pass allocating rotM/bindM/composed plus
     * getUnscaledQuaternion's n/out/LLQuaternion;
     * the per-frame polls allocated the linkset /
     * volumes / found lists and a HashSet of live
     * volume UUIDs. Poll scratch carries an in-use
     * guard: a nested poll (updateAnimations ->
     * refreshRiggedMeshes, re-entrant drawPrim)
     * allocates fresh exactly as 9.139 instead of
     * clobbering the outer poll's lists. The found
     * scratch is never retained as riggedMeshes
     * (reconcile reads that list on PrimCompute):
     * on change it is copied, episodic only. */
    private final float[] composeRot9140 = new float[16];
    private final float[] composeBind9140 = new float[16];
    private final float[] composeComposed9140 =
            new float[16];
    private final float[] unscaledN9140 = new float[16];
    private final float[] unscaledOut9140 = new float[16];
    private final LLQuaternion unscaledQuat9140 =
            new LLQuaternion();
    private final float[] fixupUnshift9140 = new float[6];
    private final float[] fixupOff9140 = new float[3];
    private final ArrayList<SLObjectInfo> linkset9140 =
            new ArrayList<>();
    private final ArrayList<SLObjectInfo> volumes9140 =
            new ArrayList<>();
    private final ArrayList<UUID> liveIds9140 =
            new ArrayList<>();
    private final ArrayList<DrawableObject> found9140 =
            new ArrayList<>();
    private boolean pollScratchInUse9140;
    private static final ThreadLocal<float[]>
            applyTop9140 = new ThreadLocal<>();


    // PHASE 1 (build 60; firestorm-fitting-port-study.md S3 state
    // 1, S4.4 Phase 1): the control avatar's ROOT TRANSFORM as
    // persistent state -- Firestorm's mRoot, written by
    // matchVolumeTransform and kept between calls
    // (llcontrolavatar.cpp:159-204). In Lumiya's factored algebra
    // the root transform is the attached placement WITHOUT the
    // scale fixup: hostWorld o pelvisTranslate o attachMatrix o
    // rootLocal -- the first three factors are Lumiya's route to
    // the attachment point's region-space world (attachWorld) and
    // rootLocal is Firestorm's obj_pos/obj_rot factor. The state
    // is written at the end of every successful attached
    // composition in composeModelMatrix and read when a later
    // composition cannot resolve its host: Firestorm, failing to
    // find the attached avatar, warns once and KEEPS THE PREVIOUS
    // ROOT TRANSFORM (llcontrolavatar.cpp:201-204) -- it has no
    // fallback composition. Builds 53-59 instead fell through to
    // the standalone composition for a worn linkset, reading the
    // root's attachment-relative local matrix as a region
    // placement: a ~114 m teleport on every unresolved frame
    // (port-phase0-report.md S2.5). The state starts as identity
    // -- the placement of a control avatar whose host has never
    // resolved, Firestorm's un-written mRoot -- and the scale
    // fixup stays OUT of the state (applied over it at compose
    // time, as before; moving it into the joint scales is
    // Phase 2). Render-thread confined, like modelMatrix.
    private final float[] rootWorldState = new float[16];
    private boolean rootStateValid;
    private boolean rootStateWarned;

    public ControlAvatar(SLObjectInfo rootObject) {
        this.rootObject = rootObject;
        // BUILD 60 (Phase 1): the root state starts as identity --
        // the placement of a control avatar whose host has never
        // resolved (Firestorm's un-written mRoot).
        Matrix.setIdentityM(this.rootWorldState, 0);
        // BUILD 53 (change 2 -- skeleton exists at creation): the
        // complete default skeleton is constructed NOW,
        // synchronously -- the standard avatar skeleton at neutral
        // shape with no joint overrides, the state Firestorm's
        // LLControlAvatar is born in. From this moment every prim
        // of the linkset has its own determined skeleton to draw
        // against; joint overrides layer onto it by continuous
        // reconciliation (change 3) as mesh data arrives. Builds
        // 45-52 manufactured the skeleton out of a trigger-gated
        // fold, so "classified but no skeleton exists" was a
        // durable state -- the freeze's fallback, Kathryn's
        // wrong-skeleton deformation and the never-build floating
        // all lived in it. That state no longer exists.
        this.skeleton = createDefaultSkeleton();
    }

    /**
     * The construction-time default skeleton: neutral shape, empty
     * joint translations, no extended bones -- the same
     * construction the old buildSkeleton performed for an empty
     * fold, now performed unconditionally at creation.
     *
     * The catch is an environment guard, not a lifecycle state: on
     * device the avatar asset set is bundled with the app and this
     * very constructor builds every wearer skeleton, so a failure
     * here would mean no skeleton in the app could exist at all.
     * It fires only in asset-less environments (the rig's standard
     * board), where it leaves the skeleton to reconciliation --
     * which re-attempts construction on every pass while the
     * skeleton is null -- instead of throwing out of a draw-time
     * registry lookup and breaking classification/routing, the
     * properties the asset-less suites exist to prove. No latch
     * records the failure and nothing waits on it.
     */
    private static AvatarSkeleton createDefaultSkeleton() {
        try {
            return new AvatarSkeleton(defaultShapeParams(), new MeshJointTranslations(), false);
        } catch (Throwable t) {
            Debug.Printf("Animesh: default control skeleton construction failed (%s)", String.valueOf(t));
            return null;
        }
    }

    public SLObjectInfo getRootObject() {
        return this.rootObject;
    }

    public boolean isDead() {
        return this.dead;
    }

    public boolean isPlaying() {
        return this.playing;
    }

    /** Firestorm LLControlAvatar::markDead. */
    public void markDead() {
        this.dead = true;
        this.playing = false;
        synchronized (this.animationLock) {
            this.animations.clear();
            this.sequenceInfos.clear();
        }
        this.runningAnimations = null;
    }

    /**
     * Firestorm LLControlAvatar::getAnimatedVolumes membership.
     * BUILD 9.98: Firestorm's test is child_volp->isAnimatedObject()
     * (llcontrolavatar.cpp) and LLVOVolume::isAnimatedObject()
     * ROOT-WALKS to the root volume's extended-mesh flags
     * (llvovolume.cpp) -- so with a flagged root EVERY linkset
     * child is an animated volume, flagged itself or not. The
     * pre-9.98 own-flag read missed ObjectAnimation whose sender
     * is an unflagged child prim (script in a child): stored,
     * never polled, T-pose forever. Device shape confirmed in
     * Nessa's 9.97 scans: Dungeon Monsters - Hellbeast,
     * placed root extendedMeshFlags=1, all 5 mesh children
     * flags=0.
     * Scope: this governs ONLY the animation-signal set
     * (getAnimatedVolumes / maybeUpdateAnimations /
     * updateAnimations union). Skinning routing
     * (ControlAvatars.forObject, DrawableAttachments,
     * DrawableObject) and the override fold
     * (refreshRiggedMeshes) were already linkset-wide since
     * build 53 and do not consult managesPrim -- widening here
     * does not widen skinning routing beyond Firestorm.
     * Membership is scoped to THIS linkset (root-prim identity),
     * so an unrelated flagged prim is not admitted.
     */
    public boolean managesPrim(SLObjectInfo obj) {
        if (obj == null) {
            return false;
        }
        if (obj == this.rootObject) {
            return true;
        }
        if (obj.getRootPrim() != this.rootObject) {
            return false;
        }
        return this.rootObject.isAnimatedObject()
                || obj.isAnimatedObject();
    }

    /** BUILD 9.98: placed/standalone for pelvis-zero parity:
     * root parentID 0 AND no avatar ancestor. Distinct from
     * isStandalone() alone (parentID 0 but tree-parented under
     * an avatar is worn, not placed) and from nested-under-a-
     * prim (parentID != 0, no avatar: neither). */
    public boolean isStandalonePlaced() {
        return isStandalone() && !isAttached();
    }

    /** BUILD 9.99: winning pelvis_offset for placed placement
     * (see composeModelMatrix standalone tail). Zero unless
     * standalone and the current skeleton carries a finite
     * fold winner. */
    private float placedPelvisOffset() {
        if (!isStandalone()) {
            return 0.0f;
        }
        AvatarSkeleton skel = this.skeleton;
        if (skel == null) {
            skel = getSkeleton();
        }
        if (skel == null) {
            return 0.0f;
        }
        float p = skel.getPelvisOffset();
        return Float.isFinite(p) ? p : 0.0f;
    }

    /** Standalone = the root volume is not attached to an avatar. */
    public boolean isStandalone() {
        return this.rootObject.getParentID() == 0;
    }

    /**
     * Is the root currently attached (worn)? BUILD 37: a factual
     * query only — it gates NOTHING. A control avatar drives its
     * linkset identically rezzed or worn (Firestorm creates and
     * keeps the LLControlAvatar across attach/detach; the animesh
     * is self-contained and the wearer contributes only the
     * attachment point's world transform, inside
     * {@link #composeModelMatrix}). The unified6/build-36 kill
     * switches that used to consult this in updateAnimations() and
     * drawPrim() are removed: they were half of the routing that
     * left worn prims to be skinned against the wearer's skeleton.
     * {@link #isStandalone} remains the branch selector for the
     * model matrix, as in Firestorm's matchVolumeTransform.
     */
    public boolean isAttached() {
        return ControlAvatars.isAttachedRoot(this.rootObject);
    }

    // ------------------------------------------------------------------
    // Linkset traversal
    // ------------------------------------------------------------------

    private static void collectSubtree(LinkedTreeNode<SLObjectInfo> node, List<SLObjectInfo> out) {
        SLObjectInfo data = node.getDataObject();
        if (data != null) {
            out.add(data);
        }
        for (LinkedTreeNode<SLObjectInfo> child = node.getFirstChild(); child != null; child = child.getNextChild()) {
            collectSubtree(child, out);
        }
    }

    private List<SLObjectInfo> collectLinkset() {
        return collectLinkset9140(false);
    }

    /* BUILD 9.140: scratch variant for the
     * runAnimations poll chain only. Public/nested
     * callers keep the fresh list (a returned
     * scratch list could be retained or clobbered);
     * contents and order are identical either way. */
    private List<SLObjectInfo> collectLinkset9140(
            boolean scratch) {
        List<SLObjectInfo> out;
        if (scratch) {
            out = this.linkset9140;
            out.clear();
            com.lumiyaviewer.lumiya.render.Perf9140
                    .cavPollReuse9140++;
        } else {
            out = new ArrayList<>();
        }
        LinkedTreeNode<SLObjectInfo> node = this.rootObject.getTreeNode();
        if (node != null) {
            collectSubtree(node, out);
        } else {
            out.add(this.rootObject);
        }
        return out;
    }

    /** Firestorm LLControlAvatar::getAnimatedVolumes. */
    public List<SLObjectInfo> getAnimatedVolumes() {
        return getAnimatedVolumes(collectLinkset());
    }

    // BUILD 9.46: same membership over an already-collected
    // linkset, so one evaluation walks the tree once (see
    // runAnimations) instead of once per poll.
    private List<SLObjectInfo> getAnimatedVolumes(List<SLObjectInfo> linkset) {
        return getAnimatedVolumes9140(linkset, false);
    }

    /* BUILD 9.140: scratch + index-loop variant for
     * the poll chain (identical membership/order). */
    private List<SLObjectInfo> getAnimatedVolumes9140(
            List<SLObjectInfo> linkset, boolean scratch) {
        List<SLObjectInfo> out;
        if (scratch) {
            out = this.volumes9140;
            out.clear();
            com.lumiyaviewer.lumiya.render.Perf9140
                    .cavPollReuse9140++;
        } else {
            out = new ArrayList<>();
        }
        Iterator<SLObjectInfo> vit9140 = scratch
                ? null : linkset.iterator();
        for (int vi9140 = 0;
                scratch ? vi9140 < linkset.size()
                        : vit9140.hasNext();
                vi9140++) {
            SLObjectInfo obj = scratch
                    ? linkset.get(vi9140) : vit9140.next();
            // BUILD 9.98: root-flagged => all linkset children
            // (see managesPrim). Linkset is collected from this
            // root, so membership needs no per-prim root walk.
            if (obj == this.rootObject
                    || this.rootObject.isAnimatedObject()
                    || obj.isAnimatedObject()) {
                out.add(obj);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Skeleton construction (Firestorm: the dummy LLCharacter with
    // default motions disabled; Lumiya: neutral shape + the linkset's
    // joint translations, via DrawableAvatar's proven build pattern)
    // ------------------------------------------------------------------

    private static volatile AvatarShapeParams neutralShapeParams;

    /**
     * The neutral shape: every visual param at its LAD default value,
     * encoded exactly as the shape harness encodes defaults. A
     * control avatar has no appearance of its own (Firestorm:
     * mEnableDefaultMotions = false, no shape/appearance assets).
     */
    public static AvatarShapeParams defaultShapeParams() {
        AvatarShapeParams cached = neutralShapeParams;
        if (cached != null) {
            return cached;
        }
        synchronized (ControlAvatar.class) {
            if (neutralShapeParams != null) {
                return neutralShapeParams;
            }
            int[] bytes = new int[SLAvatarParams.paramDefs.length];
            for (int j = 0; j < bytes.length; j++) {
                SLAvatarParams.ParamSet ps = SLAvatarParams.paramDefs[j];
                if (ps == null || ps.params.isEmpty()) {
                    bytes[j] = 0;
                } else {
                    SLAvatarParams.AvatarParam p = ps.params.get(0);
                    float f = (p.defValue - p.minValue) / (p.maxValue - p.minValue);
                    int b = Math.round(f * 255.0f);
                    bytes[j] = Math.max(0, Math.min(255, b));
                }
            }
            neutralShapeParams = AvatarShapeParams.create(null, bytes);
            return neutralShapeParams;
        }
    }

    /**
     * Re-collect the linkset's rigged meshes; on any change, bump the
     * version and request a reconciliation (Firestorm's
     * updateVolumeGeom trigger, discovered by polling because world
     * drawables have no ready-callback into us).
     * BUILD 53 (change 3 -- continuous reconciliation): collection
     * membership is the WHOLE linkset: every rigged prim of the
     * linkset contributes its overrides to the control skeleton,
     * as Firestorm's addAttachmentOverridesForObject walks all the
     * object's prims. The pre-53 managesPrim filter admitted only
     * the root and self-flagged children, so a flagged root's
     * unflagged rigged children were never collected -- the
     * leading explanation for the never-build pelvis linkset's
     * empty fold polls across the build-51/52 captures (26 rig=1
     * prims, members=0 at every check). This poll runs on every
     * runAnimations (every drawn frame) and on animation first
     * play, so a mesh whose data lands late is collected at the
     * next frame and starts contributing then -- Firestorm's
     * mesh-loaded re-offer, in poll form.
     */
    public void refreshRiggedMeshes() {
        if (this.dead) {
            return;
        }
        refreshRiggedMeshes(collectLinkset());
    }

    // BUILD 9.46: the fold poll over an already-collected
    // linkset (runAnimations collects once for both polls).
    // The change test keeps the exact set semantics of the
    // old HashSet comparison -- same members in any order is
    // no change -- but as an allocation-free identity scan:
    // linksets are small, and this ran per prim per pass.
    private void refreshRiggedMeshes(List<SLObjectInfo> linkset) {
        refreshRiggedMeshes9140(linkset, false);
    }

    /* BUILD 9.140: scratch found list + index loops
     * for the poll chain. On change the retained
     * riggedMeshes is a copy (reconcile reads it on
     * another thread; the scratch is refilled next
     * poll) -- episodic, change-only allocation.
     * Membership, order and the change verdict are
     * identical. */
    private void refreshRiggedMeshes9140(
            List<SLObjectInfo> linkset, boolean scratch) {
        if (this.dead) {
            return;
        }
        List<DrawableObject> found;
        if (scratch) {
            found = this.found9140;
            found.clear();
            com.lumiyaviewer.lumiya.render.Perf9140
                    .cavPollReuse9140++;
        } else {
            found = new ArrayList<>();
        }
        Iterator<SLObjectInfo> fit9140 = scratch
                ? null : linkset.iterator();
        for (int fi9140 = 0;
                scratch ? fi9140 < linkset.size()
                        : fit9140.hasNext();
                fi9140++) {
            SLObjectInfo obj = scratch
                    ? linkset.get(fi9140) : fit9140.next();
            DrawableObject drawable = drawableOf(obj);
            if (drawable != null && drawable.isRiggedMesh()) {
                found.add(drawable);
            }
        }
        List<DrawableObject> current = this.riggedMeshes;
        if (!sameIdentitySet(found, current)) {
            this.riggedMeshes = scratch
                    ? new ArrayList<>(found) : found;
            this.riggedMeshesVersion.incrementAndGet();
            requestReconcile();
        } else if ((this.rootObject.getAttachmentID() != this.lastReconciledAttachmentID
                || isStandalonePlaced() != this.lastReconciledStandalonePlaced)
                && this.riggedMeshesVersion.get() == this.lastReconciledVersion) {
            // BUILD 9.17: the attachment point changed under an
            // unchanged rigged set (re-worn at another point, or
            // standalone -> attached). The pelvis-zero parity
            // rule is gated on attachment state, so reconcile
            // again; for override-carrying linksets the rebuilt
            // skeleton is identical (the rule is a strict no-op
            // there), so this costs one advisory pass.
            // The version guard keeps a failed pass (asset-less
            // environment) from re-bumping every frame.
            this.riggedMeshesVersion.incrementAndGet();
            requestReconcile();
        }
    }

    // Identity set equality without allocating: every member
    // of each list appears (by reference) in the other.
    // Duplicates, should a drawable ever be collected twice,
    // behave as they did under the HashSet comparison.
    private static boolean sameIdentitySet(List<DrawableObject> a,
                                           List<DrawableObject> b) {
        if (a.size() != b.size()) {
            return false;
        }
        /* BUILD 9.140: index loops when the GC toggle
         * is on (the enhanced-for recreated the inner
         * iterator per element); OFF keeps the exact
         * 9.139 iterator form. Verdict identical. */
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            for (int i = 0; i < a.size(); i++) {
                DrawableObject x = a.get(i);
                boolean seen = false;
                for (int j = 0; j < b.size(); j++) {
                    if (x == b.get(j)) {
                        seen = true;
                        break;
                    }
                }
                if (!seen) {
                    return false;
                }
            }
            return true;
        }
        for (DrawableObject x : a) {
            boolean seen = false;
            for (DrawableObject y : b) {
                if (x == y) {
                    seen = true;
                    break;
                }
            }
            if (!seen) {
                return false;
            }
        }
        return true;
    }

    // BUILD 53 (change 3): ask for a reconciliation pass. Advisory
    // only: the pending flag coalesces requests, it gates NOTHING
    // -- the skeleton exists whether or not a pass is in flight,
    // and a request whose task were somehow lost is re-issued by
    // the next fold change or first play, because refreshRiggedMeshes
    // re-polls the collection on every drawn frame. The task itself
    // is the field-held reconcileTask below, never an inline
    // allocation: PrimComputeExecutor's queue holds tasks WEAKLY,
    // and build 52's unretained inline Runnable could be GC-
    // collected while queued, stranding its pending latch forever
    // (build-request-audit.md). A field-held Runnable cannot be
    // collected while its owner lives.
    private void requestReconcile() {
        if (this.dead) {
            return;
        }
        if (this.reconcilePending.compareAndSet(false, true)) {
            PrimComputeExecutor.INSTANCE.getInstance().execute(this.reconcileTask);
        }
    }

    private final Runnable reconcileTask = new Runnable() {
        @Override
        public void run() {
            try {
                reconcileSkeleton();
            } finally {
                reconcilePending.set(false);
                // A fold change that landed while this pass ran
                // had its own request CAS-swallowed (pending was
                // true); if the applied version is behind the fold
                // version, request again so the newer fold is
                // applied too. The re-request submits the same
                // field-held task, so it cannot be lost the way
                // build 52's inline task was.
                if (!dead && riggedMeshesVersion.get() != lastReconciledVersion) {
                    requestReconcile();
                }
            }
        }
    };

    /**
     * One reconciliation pass: recompute the fold's joint
     * translations from the currently collected rigged set and
     * hand a replacement skeleton over through updatedSkeleton.
     * The composition is EXACTLY the old buildSkeleton's -- a fresh
     * MeshJointTranslations accumulated over the set (per-mesh-UUID
     * winners, F1 lock-scale provenance, F3 per-mesh threshold
     * admission, F4 pelvis alt-bind gate all live inside the
     * accumulator and AvatarSkeleton, untouched) -- build 53
     * changes WHEN and HOW OFTEN it runs, not WHAT it computes.
     * Mirrors DrawableAvatar.doShapeParamsUpdate.
     */
    private void reconcileSkeleton() {
        int version = this.riggedMeshesVersion.get();
        List<DrawableObject> members = this.riggedMeshes;
        if (this.skeleton != null && version == this.lastReconciledVersion) {
            // Already applied: reconciliation is current. (When
            // the skeleton is null -- the asset-less construction
            // failure -- a pass always attempts construction.)
            return;
        }
        MeshJointTranslations translations = new MeshJointTranslations();
        boolean hasExtended = false;
        for (DrawableObject drawable : members) {
            drawable.ApplyJointTranslations(translations);
            hasExtended |= drawable.hasExtendedBones();
        }
        // BUILD 9.16: collision-volume entries do not enter
        // the control skeleton (see
        // MeshJointTranslations.removeCollisionVolumeOverrides
        // for the conviction and the stated Firestorm
        // deviation). True-joint entries -- mPelvis and the
        // tail chain included -- and the pelvis fixup fold
        // exactly as before; composeModelMatrix and its
        // pelvis term are untouched (build-68 fence).
        translations.removeCollisionVolumeOverrides();
        // BUILD 9.17: pelvis-zero parity (see
        // applyPelvisZeroParity). Per-linkset isolation: any
        // failure leaves the fold exactly as 9.16 built it.
        boolean pelvisZero = false;
        try {
            // BUILD 9.98: caller distinguishes placed/standalone
            // (parentID 0, no avatar ancestor) from worn HUD /
            // Avatar Center (attached, point-checked inside) and
            // from nested-under-a-prim (neither: no engage).
            pelvisZero = applyPelvisZeroParity(translations,
                    this.rootObject.getAttachmentID(),
                    isAttached(), isStandalonePlaced(), members.size());
        } catch (Throwable t) {
            Debug.Printf("Animesh: pelvis-zero parity skipped (%s)",
                    String.valueOf(t));
        }
        AvatarSkeleton built;
        try {
            built = new AvatarSkeleton(defaultShapeParams(), translations, hasExtended);
        } catch (Throwable t) {
            // Asset-less environment only (see
            // createDefaultSkeleton): keep the current skeleton;
            // the next fold change re-requests a pass.
            Debug.Printf("Animesh: control skeleton reconciliation failed (%s)", String.valueOf(t));
            return;
        }
        this.updatedSkeleton.set(built);
        this.lastReconciledVersion = version;
        this.lastReconciledAttachmentID = this.rootObject.getAttachmentID();
        this.lastReconciledStandalonePlaced = isStandalonePlaced();
        this.pelvisZeroEngaged = pelvisZero;
        this.lastReconciledJointCount = translations.jointTranslations.size();
        Debug.Printf("Animesh: control skeleton reconciled for %s (%d rigged meshes, %d joint overrides)",
                String.valueOf(this.rootObject.getId()), Integer.valueOf(members.size()),
                Integer.valueOf(this.lastReconciledJointCount));
    }

    /**
     * BUILD 9.17 -- pelvis-zero parity. Conviction: a
     * pelvis-attached animesh tail floated above the wearer's
     * head on 9.14-9.16 (other pelvis animesh fine, tail
     * wagging) and seats fine in Firestorm (Nessa's decider,
     * 2026-12-11). The desk first read it as the un-rebased-
     * root class (no admittable mPelvis alt-bind override, so
     * the CAV palette root stays template bind z = 1.067 and
     * the attached composition adds it un-cancelled, +0.94 m).
     * The Firestorm-seats decider falsified the class-only
     * reading and convicted a parity divergence in skeleton
     * construction: Linden/Firestorm initialise the pelvis
     * joint position to (0,0,0) -- SL-315,
     * LLAvatarAppearance::buildCharacter
     * (llavatarappearance.cpp:878), repeated in
     * clearAttachmentOverrides and
     * removeAttachmentOverridesForObject
     * (llvoavatar.cpp:8088) -- because mRoot above mPelvis
     * carries placement and the pelvis local is the override
     * value or zero, never the template bind height. Lumiya's
     * CAV skeleton instead kept the template local
     * (0,0,1.067) whenever the fold carried no mPelvis entry.
     * Override-carrying linksets (Kathryn, gender parts) were
     * identical in both viewers, which is why only this tail
     * floated. Winner ordering is NOT the divergence:
     * LLVector3OverrideMap::findActiveOverride is max_element
     * by mesh UUID (llcharacter/lljoint.cpp:46-62), the rule
     * MeshJointTranslations already implements; admission
     * gates (count equality, 0.1 mm threshold, whole-linkset
     * recursive collection, fullRig >= 1) likewise match.
     *
     * Fix: when the CAV fold has NO mPelvis entry, write the
     * Firestorm value (0,0,0) into the resolved fold -- the
     * exact state Firestorm's skeleton is born in. This is a
     * parity restoration, not the synthesised re-base first
     * commissioned for 9.17; no seating value is invented.
     *
     * Gates (section-24 discipline): attached bone-point
     * animesh (9.17) and, since BUILD 9.98, placed/standalone
     * animesh -- root parentID 0 with no avatar ancestor,
     * distinguished by the caller (isStandalonePlaced). The
     * standalone widening is the placed-float route: without
     * it a no-mPelvis fold seats +1.067 m above its Firestorm
     * placement, coherently, forever. Avatar Center (point
     * 40, parked) and HUD points stay excluded even though
     * Firestorm zeroes there too, as does a linkset nested
     * under another prim (neither attached nor standalone).
     * Override-present is a strict no-op (Kathryn
     * byte-for-byte unaffected). Every carried joint entry is
     * verified finite before engaging; an unverifiable fold
     * does not engage. The write lands only in this pass's
     * fresh accumulator -- shared MeshRiggingData and the
     * per-mesh provenance are never mutated, and
     * composeModelMatrix / build-68 pelvis placement are
     * untouched. Animation composes through the re-based
     * root unchanged: only the root local translation
     * changes, joint animation channels are not consulted or
     * altered (the tail wags; rig-proven).
     *
     * @return true when the zero was written.
     */
    /** Legacy 4-arg form: standalone not asserted, so only
     * the attached bone-point gate can engage (9.17 shape,
     * kept for the fence tests). Production uses the 5-arg
     * form with the caller's placed/standalone verdict. */
    public static boolean applyPelvisZeroParity(
            MeshJointTranslations translations,
            int attachmentID, boolean attached, int memberCount) {
        return applyPelvisZeroParity(translations, attachmentID,
                attached, false, memberCount);
    }

    public static boolean applyPelvisZeroParity(
            MeshJointTranslations translations,
            int attachmentID, boolean attached,
            boolean standalonePlaced, int memberCount) {
        if (memberCount <= 0 || (!attached && !standalonePlaced)) {
            return false;
        }
        if (attached) {
            if (attachmentID < 0
                    || attachmentID >= SLAttachmentPoint.attachmentPoints.length) {
                return false;
            }
            SLAttachmentPoint point =
                    SLAttachmentPoint.attachmentPoints[attachmentID];
            if (point == null || point.getIsHUD()
                    || point.getBone() == null) {
                // HUD points and the boneless Avatar Center are
                // excluded (centre parked).
                return false;
            }
        } else if (attachmentID == 40
                || (attachmentID >= 0
                    && attachmentID < SLAttachmentPoint.attachmentPoints.length
                    && SLAttachmentPoint.attachmentPoints[attachmentID] != null
                    && SLAttachmentPoint.attachmentPoints[attachmentID].getIsHUD())) {
            // Belt: a standalone claim carrying a HUD/Centre
            // point id is inconsistent state; centre stays
            // parked and HUD stays excluded regardless.
            return false;
        }
        if (translations.jointTranslations.containsKey(
                SLSkeletonBoneID.mPelvis)) {
            // Override present: strict no-op.
            return false;
        }
        if (!Float.isFinite(translations.pelvisOffset)) {
            return false;
        }
        for (float[] value : translations.jointTranslations.values()) {
            if (value == null || value.length < 3
                    || !Float.isFinite(value[0])
                    || !Float.isFinite(value[1])
                    || !Float.isFinite(value[2])) {
                // Verify every carried joint or don't engage.
                return false;
            }
        }
        translations.jointTranslations.put(
                SLSkeletonBoneID.mPelvis, new float[]{0f, 0f, 0f});
        return true;
    }

    /** Rig view: pelvis-zero parity engaged at last reconcile. */
    public boolean isPelvisZeroEngaged() {
        return this.pelvisZeroEngaged;
    }

    public AvatarSkeleton getSkeleton() {
        AvatarSkeleton updated = this.updatedSkeleton.get();
        return updated != null ? updated : this.skeleton;
    }

    // Is a control skeleton available to draw with? BUILD 53: the
    // skeleton exists from construction, so for a live control
    // avatar this is true from the first ask -- the predicate
    // survives as the draw paths' factual query (and the probes'
    // built= field), not as a gate anything waits on. It is false
    // only for a dead control avatar, or in the asset-less
    // construction-failure environment (see createDefaultSkeleton).
    public boolean isSkeletonBuilt() {
        return !this.dead && getSkeleton() != null;
    }

    // ------------------------------------------------------------------
    // Animation feed (Firestorm LLControlAvatar::updateAnimations)
    // ------------------------------------------------------------------

    /**
     * Firestorm's union semantics: across all animated volumes of the
     * linkset, an animation is signaled if ANY volume signals it, and
     * the highest sequence ID wins.
     */
    public static Map<UUID, Integer> resolveSignaledAnimations(Collection<Map<UUID, Integer>> perVolume) {
        Map<UUID, Integer> out = new HashMap<>();
        for (Map<UUID, Integer> volumeMap : perVolume) {
            if (volumeMap == null) {
                continue;
            }
            for (Map.Entry<UUID, Integer> e : volumeMap.entrySet()) {
                Integer existing = out.get(e.getKey());
                if (existing == null || e.getValue().intValue() > existing.intValue()) {
                    out.put(e.getKey(), e.getValue());
                }
            }
        }
        return out;
    }

    /**
     * Diff the linkset's currently-signaled animation set against the
     * running sequence infos. BUILD 9.98: a sequence-ID change
     * while tracked/live RESTARTS the clock (Firestorm
     * processAnimationStateChanges: "signaled but not playing, or
     * different sequence id, start motion", llvoavatar.cpp).
     * The pre-9.98 resequence kept runningSince forever: a
     * script-cycled non-looping asset played once, eased out to
     * bind (T-pose + float), and every later restart arrived
     * already past its length -- never contributing again. This
     * is CAV-scoped: AvatarVisualState/avatar resequence
     * semantics are deliberately unchanged. Same-seq resend is
     * no restart (finished + still signaled stays bind; the
     * viewer does not invent looping), and a stop+start
     * coalesced between draw polls is a seq diff, so it
     * restarts too. Anything no longer signaled is stopped —
     * the ObjectAnimation message carries the full current set, as in
     * Firestorm's mSignaledAnimations handling.
     */
    public void updateAnimations() {
        if (this.dead) {
            return;
        }
        // BUILD 37: no attached kill switch. A worn linkset consumes
        // its own ObjectAnimation stream exactly like a rezzed one
        // (Firestorm routes ObjectAnimation to the LLControlAvatar
        // regardless of attachment; mPlaying starts at link time).
        List<SLObjectInfo> volumes = getAnimatedVolumes();
        List<Map<UUID, Integer>> perVolume = new ArrayList<>(volumes.size());
        for (SLObjectInfo volume : volumes) {
            perVolume.add(volume.getSignaledObjectAnimations());
        }
        Map<UUID, Integer> signaled = resolveSignaledAnimations(perVolume);
        long now = System.currentTimeMillis();
        boolean changed = false;
        boolean firstPlay = false;
        synchronized (this.animationLock) {
            for (Map.Entry<UUID, Integer> e : signaled.entrySet()) {
                UUID uuid = e.getKey();
                int seqID = e.getValue().intValue();
                AnimationSequenceInfo existing = this.sequenceInfos.get(uuid);
                if (existing == null) {
                    AnimationSequenceInfo info = AnimationSequenceInfo.newSequence(uuid, now, seqID);
                    this.sequenceInfos.put(uuid, info);
                    this.animations.put(uuid, new AvatarAnimationState(info, this.animationDataReady));
                    changed = true;
                } else if (seqID != existing.sequenceID) {
                    // BUILD 9.98: restart on any seq diff, live
                    // or stopping (restartSequence eases the
                    // previous live sequence out from now).
                    AnimationSequenceInfo info =
                            AnimationSequenceInfo.restartSequence(now, seqID, existing);
                    this.sequenceInfos.put(uuid, info);
                    AvatarAnimationState state = this.animations.get(uuid);
                    if (state != null) {
                        state.updateSequenceInfo$app_debug(info);
                    } else {
                        this.animations.put(uuid, new AvatarAnimationState(info, this.animationDataReady));
                    }
                    changed = true;
                }
            }
            Iterator<Map.Entry<UUID, AnimationSequenceInfo>> it = this.sequenceInfos.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, AnimationSequenceInfo> entry = it.next();
                UUID uuid = entry.getKey();
                AnimationSequenceInfo info = entry.getValue();
                if (!signaled.containsKey(uuid)) {
                    if (info.sequenceID != 0) {
                        AnimationSequenceInfo stopped = AnimationSequenceInfo.stopSequence(now, info);
                        if (stopped == null) {
                            it.remove();
                            this.animations.remove(uuid);
                        } else {
                            entry.setValue(stopped);
                            AvatarAnimationState state = this.animations.get(uuid);
                            if (state != null) {
                                state.updateSequenceInfo$app_debug(stopped);
                            }
                        }
                        changed = true;
                    } else if (info.hasStopped(now)) {
                        it.remove();
                        this.animations.remove(uuid);
                        changed = true;
                    }
                }
            }
            if (!signaled.isEmpty() && !this.playing) {
                this.playing = true;
                firstPlay = true;
            } else if (signaled.isEmpty()) {
                this.playing = false;
            }
        }
        if (changed) {
            updateRunningAnimations();
        }
        if (firstPlay) {
            // Firestorm: the first play makes the volumes active and
            // rebuilds their geometry against the control skeleton.
            // BUILD 53: animation consumption never depended on a
            // build event and now cannot -- the skeleton exists
            // from creation (invariant C); the fold poll and the
            // reconciliation request below merely layer whatever
            // overrides the newly active volumes carry.
            refreshRiggedMeshes();
            requestReconcile();
            AvatarSkeleton skel = this.skeleton;
            if (skel != null) {
                skel.setForceAnimate();
            }
        }
    }

    /** Mirrors DrawableAvatar.updateRunningAnimations. */
    private void updateRunningAnimations() {
        synchronized (this.animationLock) {
            this.runningAnimations = this.animations.isEmpty()
                    ? null
                    : new AvatarAnimationList(new ArrayList<>(this.animations.values()));
        }
        AvatarSkeleton skel = this.skeleton;
        if (skel != null) {
            skel.setForceAnimate();
        }
    }

    /** Test/diagnostic view of the currently tracked sequence infos. */
    public Map<UUID, AnimationSequenceInfo> getSequenceInfos() {
        synchronized (this.animationLock) {
            return new HashMap<>(this.sequenceInfos);
        }
    }

    /** Consume any per-volume signaled-set changes. */
    private void maybeUpdateAnimations(List<SLObjectInfo> linkset) {
        maybeUpdateAnimations9140(linkset, false);
    }

    /* BUILD 9.140: scratch volumes + live-id list for
     * the poll chain. The prune keeps exactly the
     * seenSignaledVersions keys that are live (the
     * retainAll result), via one keySet iterator and
     * linear membership over the small live list --
     * no HashSet, no per-volume set node. Version
     * diffing, first-play and updateAnimations
     * triggering are unchanged; updateAnimations
     * itself collects fresh lists, so it cannot
     * clobber the scratch held here. */
    private void maybeUpdateAnimations9140(
            List<SLObjectInfo> linkset, boolean scratch) {
        boolean changed = false;
        List<SLObjectInfo> volumes = scratch
                ? getAnimatedVolumes9140(linkset, true)
                : getAnimatedVolumes(linkset);
        Set<UUID> live = scratch ? null : new HashSet<>();
        ArrayList<UUID> liveList = null;
        if (scratch) {
            liveList = this.liveIds9140;
            liveList.clear();
            com.lumiyaviewer.lumiya.render.Perf9140
                    .cavPollReuse9140++;
        }
        Iterator<SLObjectInfo> mit9140 = scratch
                ? null : volumes.iterator();
        for (int vi9140 = 0;
                scratch ? vi9140 < volumes.size()
                        : mit9140.hasNext();
                vi9140++) {
            SLObjectInfo volume = scratch
                    ? volumes.get(vi9140) : mit9140.next();
            UUID id = volume.getId();
            if (id == null) {
                changed = true;
                continue;
            }
            if (scratch) {
                if (!liveList.contains(id)) {
                    liveList.add(id);
                }
            } else {
                live.add(id);
            }
            int version = volume.getObjectAnimationVersion();
            Integer seen = this.seenSignaledVersions.get(id);
            if (seen == null || seen.intValue() != version) {
                this.seenSignaledVersions.put(id, Integer.valueOf(version));
                changed = true;
            }
        }
        // Prune departed volumes so the map stays linkset-sized.
        if (scratch) {
            Iterator<UUID> kit = this.seenSignaledVersions
                    .keySet().iterator();
            while (kit.hasNext()) {
                if (!liveList.contains(kit.next())) {
                    kit.remove();
                }
            }
        } else {
            this.seenSignaledVersions.keySet().retainAll(live);
        }
        if (changed) {
            updateAnimations();
        }
    }

    // ------------------------------------------------------------------
    // Per-frame evaluation (mirrors DrawableAvatar.RunAnimations with
    // its 16 ms near / 66 ms far throttle)
    // ------------------------------------------------------------------

    // BUILD 37 (flat-fold fix): the identity animation list, used to
    // compose a skeleton to bind pose when no animation stream is
    // running yet. AnimationSkeletonData.animate with an empty list
    // writes identity rotations and zero offsets for every joint --
    // bind pose, the same worst case DrawableAvatar reaches with a
    // permanently empty animation list.
    private static final AvatarAnimationList NO_ANIMATIONS =
            new AvatarAnimationList(Collections.<AvatarAnimationState>emptyList());

    // BUILD 37 (flat-fold fix): the skeleton instance that has been
    // composed at least once since its construction. A fresh
    // AvatarSkeleton's palette arrays are all zero until its first
    // composition; drawPrim refuses to upload a skeleton that is not
    // this one (see the defence there).
    private volatile AvatarSkeleton composedSkeleton;

    /**
     * Compose {@code skel} NOW (with {@code animList}, or bind pose
     * when the list is null) and arm the palette upload. This is the
     * ONLY place jointMatrixUpdated is set: the flag means "a real
     * composition happened", never "a skeleton was swapped in".
     * The list is primed with needAnimate(now) first, exactly as
     * DrawableAvatar.animate and the pre-fix path here did:
     * needAnimate is what starts/advances the running sequences, so
     * an unprimed animate() samples nothing and would silently
     * produce bind pose even with a live stream.
     */
    /**
     * BUILD 9.99 -- animation pelvis POS key replace parity,
     * CAV-scoped. Firestorm's blender treats joint position as
     * one value: while a pelvis POS channel is claimed, the
     * pelvis local IS the blended key (no pelvis_fix motion
     * runs on a control avatar, llcontrolavatar.cpp:56).
     * Phoenix's inherited producer exempts mPelvis from the
     * base subtraction every other joint gets
     * (AnimationData.animate: key - basePosition, mPelvis
     * skipped), so animPos carries the absolute key; root
     * composition then adds it on top of usePosition
     * (SLSkeletonBone.updateGlobalPos root branch). On a
     * wearer the model pelvisTerm absorbs that; on a CAV
     * nothing does: pelvis-zero (machine, 9.98) seats at
     * 0 + key, but an admitted mPelvis override P (full-rig
     * character, pelvis-zero strict no-op) renders at P + key
     * -- a coherent ~P float while the idle claims pelvis,
     * device-reported 2026-12-21. Correction, exactly the
     * producer algebra non-pelvis joints already get:
     * animPos -= W * basePosition, where W is the stored
     * claim weight (sum of posFactors). Full claim then
     * composes local = base + (key - base) = key; pelvis-zero
     * base is (0,0,0), so that path is bit-identical; no
     * claim is a no-op. Applied only here, in CAV
     * composeSkeleton -- the avatar producer and wearer
     * pelvisTerm algebra are untouched.
     *
     * @return true when a claimed pelvis channel was corrected.
     */
    public static boolean applyCavPelvisKeyParity(float[] animOffsets,
            int pelvisAnimatedIndex,
            float baseX, float baseY, float baseZ) {
        if (animOffsets == null || pelvisAnimatedIndex < 0
                || (pelvisAnimatedIndex * 4) + 3 >= animOffsets.length) {
            return false;
        }
        int i = pelvisAnimatedIndex * 4;
        float w = animOffsets[i + 3];
        if (!(w > 0.0f) || !Float.isFinite(w)
                || !Float.isFinite(baseX) || !Float.isFinite(baseY)
                || !Float.isFinite(baseZ)) {
            return false;
        }
        animOffsets[i] -= w * baseX;
        animOffsets[i + 1] -= w * baseY;
        animOffsets[i + 2] -= w * baseZ;
        return true;
    }

    private void composeSkeleton(AvatarSkeleton skel, AvatarAnimationList animList) {
        if (animList != null) {
            animList.needAnimate(System.currentTimeMillis());
        }
        this.animationSkeletonData.animate(skel, animList != null ? animList : NO_ANIMATIONS);
        // BUILD 9.99: pelvis key replace parity (above). Base
        // position is the fold's mPelvis override, pelvis-zero,
        // or template -- whichever this skeleton carries.
        try {
            SLSkeletonBone pelvis = skel.getBones()
                    .get(SLSkeletonBoneID.mPelvis);
            if (pelvis != null) {
                LLVector3 base = pelvis.getBasePosition();
                applyCavPelvisKeyParity(
                        this.animationSkeletonData.getAnimOffsets(),
                        SLSkeletonBoneID.mPelvis.getAnimatedIndex(),
                        base.getX(), base.getY(), base.getZ());
            }
        } catch (Throwable t) {
            Debug.Printf("Animesh: pelvis key parity skipped (%s)",
                    String.valueOf(t));
        }
        skel.UpdateGlobalPositions(this.animationSkeletonData);
        this.jointMatrixUpdated = true;
        this.composedSkeleton = skel;
    }

    // BUILD 9.46 (FPS audit #8): evaluate once per frame per
    // linkset. drawPrim reaches runAnimations per prim per
    // pass (and per eye in VR), and each call re-ran both
    // polls -- two recursive linkset walks plus the fold
    // comparison -- before the throttle decision. The first
    // prim drawn in a frame now evaluates; the rest of the
    // frame reuses that evaluation (same skeleton, same
    // pose, same fold). RenderContext.frameCount advances in
    // WorldViewRenderer.onPrepareFrame before every draw, so
    // it is the frame identity; the context identity is part
    // of the key so a fresh surface/session re-evaluates. A
    // null context (off-render-thread callers, the rig)
    // always evaluates, exactly as before. Mid-frame
    // arrivals -- a late mesh, a signaled-set change, a
    // reconciled skeleton swap, a force-animate -- land on
    // the next frame's first prim instead of mid-frame; the
    // reconciliation contract (build 53) already allows
    // that delay, and the skeleton exists from construction
    // either way, so no fence state can reappear. The
    // drawPrim composed-skeleton defence is per prim and
    // untouched. Render-thread confined, like modelMatrix.
    private RenderContext lastEvaluatedContext;
    private int lastEvaluatedFrame;
    private boolean hasEvaluatedFrame;
    private int evaluationCount;

    /** Evaluations actually run (rig view of the 9.46 memo). */
    public int evaluationCount() {
        return this.evaluationCount;
    }

    private void runAnimations(RenderContext renderContext) {
        if (renderContext != null) {
            if (this.hasEvaluatedFrame
                    && this.lastEvaluatedContext == renderContext
                    && this.lastEvaluatedFrame == renderContext.frameCount) {
                return;
            }
            this.hasEvaluatedFrame = true;
            this.lastEvaluatedContext = renderContext;
            this.lastEvaluatedFrame = renderContext.frameCount;
        }
        this.evaluationCount++;
        AvatarSkeleton updated = this.updatedSkeleton.getAndSet(null);
        boolean swapped = false;
        if (updated != null) {
            this.skeleton = updated;
            swapped = true;
            // BUILD 37 (flat-fold fix): the swap does NOT arm
            // jointMatrixUpdated. The pre-fix code set it here and
            // then returned without composing whenever the animation
            // list was null (stream not yet signaled) or the throttle
            // declined -- drawPrim uploaded the fresh skeleton's
            // all-zero palette and the animesh rendered folded flat
            // at its root until the first real composition landed
            // (flat-fold-audit.md). The fresh skeleton is composed
            // unconditionally below, in this same call.
        }
        // BUILD 9.46: one linkset walk serves both polls.
        // BUILD 9.140: scratch poll lists when the GC
        // toggle is on and no outer poll holds them;
        // OFF / nested allocates exactly as 9.139.
        final boolean pollScratch9140 =
                com.lumiyaviewer.lumiya.render.Perf9131
                        .gcEnabled()
                && !this.pollScratchInUse9140;
        if (pollScratch9140) {
            this.pollScratchInUse9140 = true;
        }
        List<SLObjectInfo> linkset;
        try {
            linkset = collectLinkset9140(
                    pollScratch9140);
            maybeUpdateAnimations9140(linkset,
                    pollScratch9140);
        // BUILD 47 (F2 -- CAV fold collects late prims, census-vs-
        // build46-audit.md): refreshRiggedMeshes used to run only while
        // the collected set was EMPTY (or on an animation's first play),
        // so a control avatar whose first collection was partial kept
        // that set forever -- a prim whose mesh data landed after the
        // first collection never folded into the control skeleton and
        // its joint overrides never applied. Firestorm's retry is
        // load-bearing here (14,015 "mesh asset not loaded" tries in
        // the census session later convert): the fold must re-collect
        // continuously. refreshRiggedMeshes is already change-gated
        // internally (it bumps the version and schedules a rebuild
        // only when the found set actually differs), so calling it
        // every runAnimations is a no-op in the steady state.
        // BUILD 53: this per-frame poll IS the continuous
        // reconciliation walk (change 3) -- a set change requests
        // a reconciliation pass. There is no build request here
        // any more, because there is no build: the skeleton
        // exists from construction (change 2).
            refreshRiggedMeshes9140(linkset,
                    pollScratch9140);
        } finally {
            if (pollScratch9140) {
                this.linkset9140.clear();
                this.volumes9140.clear();
                this.liveIds9140.clear();
                this.found9140.clear();
                this.pollScratchInUse9140 = false;
            }
        }
        AvatarSkeleton skel = this.skeleton;
        if (skel == null) {
            // The asset-less construction-failure environment
            // only (see createDefaultSkeleton): nothing exists to
            // compose; reconciliation re-attempts construction on
            // its next pass.
            return;
        }
        AvatarAnimationList animList = this.runningAnimations;
        if (swapped) {
            // BUILD 37 (flat-fold fix): compose-on-swap. Compose the
            // fresh skeleton before any draw can upload it -- with
            // the current animation list if one exists, otherwise
            // bind pose via the identity list. This mirrors the
            // guarantee DrawableAvatar has structurally (its list is
            // never null and the first post-swap animate consumes
            // forceAnimate in the swap's own call), and it is the
            // reference behaviour: a not-yet-animated animesh renders
            // in bind pose for its first frames; a zero palette is
            // not a representable state in Firestorm/Linden, whose
            // joints are persistent objects born at their bind
            // transforms.
            composeSkeleton(skel, animList);
            this.lastAnimationUpdateTimeMs = System.currentTimeMillis();
            updateConstraintFixups(renderContext, skel);
            return;
        }
        if (this.composedSkeleton != skel) {
            // BUILD 53: compose-on-first-use. The construction
            // skeleton is never swapped in, so compose-on-swap
            // never fires for it; without this clause a linkset
            // with no animation stream would reach its first draw
            // with the creation skeleton still uncomposed (the
            // drawPrim defence would catch it, but the palette
            // would be composed by the draw path instead of the
            // evaluation path). Compose it here -- with the
            // current animation list if one exists, otherwise bind
            // pose -- so the flat-fold guarantee covers the
            // creation skeleton exactly as it covers swapped ones.
            composeSkeleton(skel, animList);
            this.lastAnimationUpdateTimeMs = System.currentTimeMillis();
            updateConstraintFixups(renderContext, skel);
            return;
        }
        if (animList == null) {
            return;
        }
        long now = System.currentTimeMillis();
        // Peek for the throttle decision; the flag itself is consumed
        // at the animate decision below, mirroring how
        // DrawableAvatar.RunAnimationsThrottled peeks isForceAnimate()
        // and DrawableAvatar.animate() consumes needForceAnimate().
        boolean force = skel.isForceAnimate();
        if (!force) {
            float[] world = this.rootObject.getWorldMatrix();
            float distSq = Float.MAX_VALUE;
            if (world != null) {
                LLVector3 cam = renderContext.frameCamera;
                float dx = world[12] - cam.getX();
                float dy = world[13] - cam.getY();
                float dz = world[14] - cam.getZ();
                distSq = (dx * dx) + (dy * dy) + (dz * dz);
            }
            long minIntervalMs = distSq <= 400.0f ? 16L : 66L;
            if (now - this.lastAnimationUpdateTimeMs < minIntervalMs) {
                return;
            }
        }
        this.lastAnimationUpdateTimeMs = now;
        boolean timingsChanged = animList.needAnimate(now);
        if (!timingsChanged && !skel.needForceAnimate()) {
            return;
        }
        composeSkeleton(skel, animList);
        updateConstraintFixups(renderContext, skel);
    }

    // ------------------------------------------------------------------
    // Constraint fixups (Firestorm LLControlAvatar::
    // getNewConstraintFixups). The "last anim extents" are the world
    // extents of the posed joint positions under the current model
    // matrix; Firestorm tracks geometry extents instead — the joint
    // box is the closest quantity Lumiya's skeleton exposes, and it
    // underestimates the true box, so fixups engage conservatively.
    // ------------------------------------------------------------------

    private static float[] pointToBoxOffset(float px, float py, float pz, float[] box) {
        float ox = px < box[0] ? box[0] - px : (px > box[3] ? box[3] - px : 0.0f);
        float oy = py < box[1] ? box[1] - py : (py > box[4] ? box[4] - py : 0.0f);
        float oz = pz < box[2] ? box[2] - pz : (pz > box[5] ? box[5] - pz : 0.0f);
        return new float[]{ox, oy, oz};
    }

    private void updateConstraintFixups(RenderContext renderContext, AvatarSkeleton skel) {
        // Refresh the world-space joint extents under the current
        // model matrix (which still carries the previous fixups).
        float[] joints = skel.getJointWorldMatrix();
        int jointCount = SLSkeletonBoneID.VALUES.length;
        if (joints != null && joints.length >= jointCount * 16) {
            composeModelMatrix(renderContext, this.modelMatrix);
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
            for (int j = 0; j < jointCount; j++) {
                int base = j * 16;
                float x = joints[base + 12];
                float y = joints[base + 13];
                float z = joints[base + 14];
                float wx = this.modelMatrix[0] * x + this.modelMatrix[4] * y + this.modelMatrix[8] * z + this.modelMatrix[12];
                float wy = this.modelMatrix[1] * x + this.modelMatrix[5] * y + this.modelMatrix[9] * z + this.modelMatrix[13];
                float wz = this.modelMatrix[2] * x + this.modelMatrix[6] * y + this.modelMatrix[10] * z + this.modelMatrix[14];
                if (wx < minX) minX = wx;
                if (wy < minY) minY = wy;
                if (wz < minZ) minZ = wz;
                if (wx > maxX) maxX = wx;
                if (wy > maxY) maxY = wy;
                if (wz > maxZ) maxZ = wz;
            }
            this.lastAnimExtents[0] = minX;
            this.lastAnimExtents[1] = minY;
            this.lastAnimExtents[2] = minZ;
            this.lastAnimExtents[3] = maxX;
            this.lastAnimExtents[4] = maxY;
            this.lastAnimExtents[5] = maxZ;
            this.lastAnimExtentsValid = true;
        }

        float newPosX = 0.0f, newPosY = 0.0f, newPosZ = 0.0f;
        float newScale = 1.0f;
        if (this.lastAnimExtentsValid) {
            float[] ext = this.lastAnimExtents;
            float dimX = ext[3] - ext[0];
            float dimY = ext[4] - ext[1];
            float dimZ = ext[5] - ext[2];
            boolean nonZero = dimX > 0.0f || dimY > 0.0f || dimZ > 0.0f;
            if (nonZero) {
                float boxSize = Math.max(dimX, Math.max(dimY, dimZ));
                if (isStandalone()) {
                    float[] world = this.rootObject.getWorldMatrix();
                    if (world != null) {
                        // Un-shift by the CURRENT fixup before
                        // measuring, exactly as Firestorm does.
                        /* BUILD 9.140: instance scratch
                         * when the GC toggle is on; OFF
                         * allocates exactly as 9.139. */
                        final boolean fixupScratch9140 =
                                com.lumiyaviewer.lumiya.render
                                        .Perf9131.gcEnabled();
                        float[] unshift;
                        if (fixupScratch9140) {
                            unshift = this.fixupUnshift9140;
                            unshift[0] = ext[0] - this.fixupPosX;
                            unshift[1] = ext[1] - this.fixupPosY;
                            unshift[2] = ext[2] - this.fixupPosZ;
                            unshift[3] = ext[3] - this.fixupPosX;
                            unshift[4] = ext[4] - this.fixupPosY;
                            unshift[5] = ext[5] - this.fixupPosZ;
                            com.lumiyaviewer.lumiya.render
                                    .Perf9140
                                    .cavComposeReuse9140++;
                        } else {
                            unshift = new float[]{
                                    ext[0] - this.fixupPosX, ext[1] - this.fixupPosY, ext[2] - this.fixupPosZ,
                                    ext[3] - this.fixupPosX, ext[4] - this.fixupPosY, ext[5] - this.fixupPosZ};
                        }
                        // BUILD 9.99: Firestorm's vol_pos is
                        // getRenderPosition, which carries the
                        // pelvis fixup; measure against the same
                        // point the model is placed at.
                        float[] off;
                        if (fixupScratch9140) {
                            off = this.fixupOff9140;
                            float px9140 = world[12];
                            float py9140 = world[13];
                            float pz9140 = world[14]
                                    + placedPelvisOffset();
                            off[0] = px9140 < unshift[0]
                                    ? unshift[0] - px9140
                                    : (px9140 > unshift[3]
                                            ? unshift[3] - px9140
                                            : 0.0f);
                            off[1] = py9140 < unshift[1]
                                    ? unshift[1] - py9140
                                    : (py9140 > unshift[4]
                                            ? unshift[4] - py9140
                                            : 0.0f);
                            off[2] = pz9140 < unshift[2]
                                    ? unshift[2] - pz9140
                                    : (pz9140 > unshift[5]
                                            ? unshift[5] - pz9140
                                            : 0.0f);
                        } else {
                            off = pointToBoxOffset(world[12], world[13],
                                    world[14] + placedPelvisOffset(), unshift);
                        }
                        float dist = (float) Math.sqrt(off[0] * off[0] + off[1] * off[1] + off[2] * off[2]);
                        if (dist > MAX_LEGAL_OFFSET && dist > 0.0f) {
                            float t = (dist - MAX_LEGAL_OFFSET) / dist;
                            newPosX = off[0] * t;
                            newPosY = off[1] * t;
                            newPosZ = off[2] * t;
                        }
                    }
                }
                if (boxSize / this.scaleFixup > MAX_LEGAL_SIZE) {
                    newScale = this.scaleFixup * MAX_LEGAL_SIZE / boxSize;
                }
                // Otherwise newScale stays 1.0: Firestorm's fixup is
                // recomputed from scratch each pass, not sticky.
            }
        }
        this.fixupPosX = newPosX;
        this.fixupPosY = newPosY;
        this.fixupPosZ = newPosZ;
        this.scaleFixup = newScale;
    }

    // ------------------------------------------------------------------
    // Model matrix (Firestorm LLControlAvatar::matchVolumeTransform)
    // ------------------------------------------------------------------

    /**
     * LLSkinningUtil::getUnscaledQuaternion, ported literally: take
     * the 3x3 (in LL's m[r][c] order, floats[r*4+c]), normalize each
     * ROW, invert the matrix, and convert to a quaternion. The
     * row-normalize + invert pairing is Firestorm's own algorithm
     * for "extracting rotation from a bind shape matrix that already
     * has scales baked in" — exact for uniform baked scale, the
     * algorithm's own small approximation otherwise, as in Firestorm.
     */
    public static LLQuaternion getUnscaledQuaternion(float[] m) {
        float[] n = new float[16];
        for (int r = 0; r < 3; r++) {
            float x = m[r * 4];
            float y = m[r * 4 + 1];
            float z = m[r * 4 + 2];
            float len = (float) Math.sqrt(x * x + y * y + z * z);
            if (len > 0.0f) {
                x /= len;
                y /= len;
                z /= len;
            }
            n[r * 4] = x;
            n[r * 4 + 1] = y;
            n[r * 4 + 2] = z;
        }
        n[15] = 1.0f;
        // LLMatrix3::invert() (full 3x3 inverse).
        float a = n[0], b = n[1], c = n[2];
        float d = n[4], e = n[5], f = n[6];
        float g = n[8], h = n[9], i = n[10];
        float det = a * (e * i - f * h) - b * (d * i - f * g) + c * (d * h - e * g);
        if (det != 0.0f) {
            float inv = 1.0f / det;
            float[] out = new float[16];
            out[0] = (e * i - f * h) * inv;
            out[1] = (c * h - b * i) * inv;
            out[2] = (b * f - c * e) * inv;
            out[4] = (f * g - d * i) * inv;
            out[5] = (a * i - c * g) * inv;
            out[6] = (c * d - a * f) * inv;
            out[8] = (d * h - e * g) * inv;
            out[9] = (b * g - a * h) * inv;
            out[10] = (a * e - b * d) * inv;
            out[15] = 1.0f;
            return new LLQuaternion(out);
        }
        return new LLQuaternion(n);
    }

    /* BUILD 9.140: getUnscaledQuaternion into caller
     * scratch -- identical arithmetic and branch
     * structure (row-normalize, 3x3 inverse, matrix
     * to quaternion replicating LLQuaternion(float[])
     * exactly, including its zero-fill assumption:
     * n/out are fully rewritten here because scratch
     * is reused, where the fresh arrays were
     * zero-filled; every element the original read
     * holds the same value). Rig parity-tested
     * against getUnscaledQuaternion. */
    public static LLQuaternion getUnscaledQuaternionInto9140(
            float[] m, float[] n, float[] out,
            LLQuaternion quat) {
        for (int r = 0; r < 3; r++) {
            float x = m[r * 4];
            float y = m[r * 4 + 1];
            float z = m[r * 4 + 2];
            float len = (float) Math.sqrt(x * x + y * y + z * z);
            if (len > 0.0f) {
                x /= len;
                y /= len;
                z /= len;
            }
            n[r * 4] = x;
            n[r * 4 + 1] = y;
            n[r * 4 + 2] = z;
            n[r * 4 + 3] = 0.0f;
        }
        n[12] = 0.0f;
        n[13] = 0.0f;
        n[14] = 0.0f;
        n[15] = 1.0f;
        float a = n[0], b = n[1], c = n[2];
        float d = n[4], e = n[5], f = n[6];
        float g = n[8], h = n[9], i = n[10];
        float det = a * (e * i - f * h) - b * (d * i - f * g) + c * (d * h - e * g);
        float[] src = n;
        if (det != 0.0f) {
            float inv = 1.0f / det;
            out[0] = (e * i - f * h) * inv;
            out[1] = (c * h - b * i) * inv;
            out[2] = (b * f - c * e) * inv;
            out[3] = 0.0f;
            out[4] = (f * g - d * i) * inv;
            out[5] = (a * i - c * g) * inv;
            out[6] = (c * d - a * f) * inv;
            out[7] = 0.0f;
            out[8] = (d * h - e * g) * inv;
            out[9] = (b * g - a * h) * inv;
            out[10] = (a * e - b * d) * inv;
            out[11] = 0.0f;
            out[12] = 0.0f;
            out[13] = 0.0f;
            out[14] = 0.0f;
            out[15] = 1.0f;
            src = out;
        }
        float trace = src[0] + 1.0f + src[5] + src[10];
        if (trace > 0.5f) {
            float sqrt = (float) (Math.sqrt(trace) * 2.0d);
            quat.setComponents9134((src[9] - src[6]) / sqrt,
                    (src[2] - src[8]) / sqrt,
                    (src[4] - src[1]) / sqrt,
                    0.25f * sqrt);
        } else if (src[0] > src[5] && src[0] > src[10]) {
            float sqrt2 = (float) (Math.sqrt(((src[0] + 1.0f) - src[5]) - src[10]) * 2.0d);
            quat.setComponents9134(0.25f * sqrt2,
                    (src[4] + src[1]) / sqrt2,
                    (src[2] + src[8]) / sqrt2,
                    (src[9] - src[6]) / sqrt2);
        } else if (src[5] > src[10]) {
            float sqrt3 = (float) (Math.sqrt(((src[5] + 1.0f) - src[0]) - src[10]) * 2.0d);
            quat.setComponents9134((src[4] + src[1]) / sqrt3,
                    0.25f * sqrt3,
                    (src[9] + src[6]) / sqrt3,
                    (src[2] - src[8]) / sqrt3);
        } else {
            float sqrt4 = (float) (Math.sqrt(((src[10] + 1.0f) - src[0]) - src[5]) * 2.0d);
            quat.setComponents9134((src[2] + src[8]) / sqrt4,
                    (src[9] + src[6]) / sqrt4,
                    0.25f * sqrt4,
                    (src[4] - src[1]) / sqrt4);
        }
        return quat;
    }

    /**
     * Is this attachment point a HUD point? HUD points have no
     * skeleton-space transform in this layer (AvatarSkeleton
     * creates attachment points only for non-HUD ids), which is
     * what keeps HUD-worn linksets out of the Phase 1 keep-last
     * gate in composeModelMatrix.
     */
    private static boolean isHudAttachmentPoint(int attachmentID) {
        if (attachmentID < 0 || attachmentID >= SLAttachmentPoint.attachmentPoints.length) {
            return false;
        }
        SLAttachmentPoint point = SLAttachmentPoint.attachmentPoints[attachmentID];
        return point != null && point.getIsHUD();
    }

    // BUILD 7.1 (pelvis-anchor-audit.md S18): a boneless
    // non-HUD attachment point -- in practice exactly one,
    // Avatar Center (point 40). Its attachment matrix is
    // built by AvatarSkeleton.updateAttachmentMatrix's
    // bone-null branch from the root bone's bind position;
    // see the correction in composeModelMatrix.
    private static boolean isBonelessAttachmentPoint(int attachmentID) {
        if (attachmentID < 0 || attachmentID >= SLAttachmentPoint.attachmentPoints.length) {
            return false;
        }
        SLAttachmentPoint point = SLAttachmentPoint.attachmentPoints[attachmentID];
        return point != null && !point.getIsHUD() && point.getBone() == null;
    }

    /**
     * Compose the model matrix mapping control-skeleton space to
     * world space, following matchVolumeTransform:
     *
     * Standalone: position = root volume world position + position
     * fixup (world axes); rotation = bind_rot * obj_rot, where
     * bind_rot is the unscaled rotation of the ROOT volume's bind
     * shape matrix (MAINT-8671) and obj_rot the root's world
     * rotation; the scale fixup is applied in skeleton space.
     * No pelvis translate: at bind pose palette * bindShape is the
     * identity, so skeleton space coincides with the root volume's
     * frame — unlike avatars, whose shape offsets the pelvis.
     *
     * Attached: host world * host pelvis translate * attachment
     * point matrix * root local transform (no bind_rot, as in
     * Firestorm), scale fixup in skeleton space.
     * BUILD 55: this is Firestorm's composition, restored after
     * build 54 removed the attach * rootLocal factor on the
     * draw-consumption audit's premise that the control palette
     * lives in avatar space. The same-room paired capture
     * (moose-cross-comparison.md) overturned that premise: the
     * audit's "avatar-space" sample was the creation skeleton
     * before the first fold applied; the CONVERGED palettes of
     * the floating class are attachment-frame-authored (pelvis
     * at the skeleton origin, z 0.167 / 0.083), and Firestorm
     * composes those identical values (five-decimal match) and
     * places them by the attachment frame -- mRoot at
     * attachWorld * rootLocal (llcontrolavatar.cpp:182).
     * rootLocal is authored placement data (the offset between
     * the attachment point and the linkset's skeleton origin),
     * not a double application; build 54 discarded it and the
     * class's offsets stayed at 0.467-1.081 m on device.
     * Firestorm uses this one composition for every worn
     * linkset; a palette's space is carried by its bind data
     * (palette * invBind), not by a per-class placement switch.
     *
     * BUILD 60 (Phase 1 of the fitting port): the attached
     * composition's placement -- everything but the scale fixup
     * -- is additionally written to the persistent root state
     * (see rootWorldState), and a worn linkset whose host cannot
     * be resolved at compose time KEEPS that state instead of
     * falling through to the standalone composition below
     * (Firestorm warns once and keeps the previous root
     * transform, llcontrolavatar.cpp:201-204; the fall-through
     * was build 53's guard, restored in build 55 with the
     * composition, and is the one placement state Firestorm
     * cannot express). Two paths still reach the standalone
     * composition exactly as before: genuinely standalone
     * linksets, and linksets worn on HUD attachment points --
     * AvatarSkeleton creates no attachment matrix for HUD
     * points, so no root placement was ever written for them in
     * this layer (the port study's Phase 3 item); the keep-last
     * gate deliberately does not cover them, and their
     * behaviour is build 56's, unchanged.
     *
     * @param renderContext may be null off the render thread (the
     *                      attached branch then cannot resolve;
     *                      a worn non-HUD linkset keeps its last
     *                      root state, per above).
     */

    public void composeModelMatrix(RenderContext renderContext, float[] out) {
        SLObjectInfo root = this.rootObject;
        if (!isStandalone() && renderContext != null) {
            SLObjectInfo hostInfo = root.getParentObject();
            DrawableAvatar host = hostInfo != null
                    ? SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(hostInfo)
                    : null;
            AvatarSkeleton hostSkeleton = host != null ? host.getSkeleton() : null;
            float[] hostWorld = host != null ? host.getWorldMatrix(renderContext) : null;
            float[] attachMatrix = hostSkeleton != null
                    ? hostSkeleton.getAttachmentMatrix$app_debug(root.getAttachmentID())
                    : null;
            float[] rootLocal = root.getWorldMatrix();
            // BUILD 55: build 53's guard restored with the
            // composition (build 54's simplified guard -- host
            // world + host skeleton only -- cannot be kept: with
            // the attach * rootLocal factor back in the product,
            // an unresolved attachment matrix or root local would
            // have to be skipped or would NPE, either of which
            // alters the restored composition's behaviour; build
            // 53 fell through to the standalone composition in
            // that case, and so does this branch again.)
            if (hostWorld != null && attachMatrix != null && rootLocal != null) {
                System.arraycopy(hostWorld, 0, out, 0, 16);
                // Host pelvis translate, recomputed exactly as
                // DrawableAvatar.drawParts computes it.
                float pelvisTerm = 0.0f;
                if (host.avatarObject.getParentID() == 0) {
                    pelvisTerm = (-hostSkeleton.getBodySize() / 2.0f)
                            + hostSkeleton.getPelvisToFoot()
                            + hostSkeleton.getPelvisOffset();
                }
                SLSkeletonBone rootBone = hostSkeleton.getRootBone();
                // BUILD 7.1 (pelvis-anchor-audit.md S18): for a
                // boneless point (Avatar Center), the attachment
                // matrix carries the root bone's bind position,
                // but the frame it must express is the avatar's
                // own: in skeleton space the position agent sits
                // at rootBone.z - pelvisTerm, not rootBone.z, so
                // composing the matrix under the translate above
                // Firestorm's term lifts a centre-attached
                // animesh by exactly pelvisTerm (z only --
                // rootBone.x/y are 0, x/y already match).
                // Dropping pelvisTerm from the translate for
                // boneless points makes the composed model
                // hostWorld * rootLocal: Firestorm's
                // matchVolumeTransform placement for mRoot
                // (joint_pos = getPositionAgent()), exactly.
                // The correction subtracts pelvisTerm itself,
                // so a seated host (pelvisTerm == 0 in the block
                // above) keeps today's already-exact value, and
                // bone-bearing points are bit-identical.
                float attachTranslateZ = -rootBone.getPositionZ() + pelvisTerm;
                if (isBonelessAttachmentPoint(root.getAttachmentID())) {
                    attachTranslateZ -= pelvisTerm;
                }
                Matrix.translateM(out, 0,
                        -rootBone.getPositionX(),
                        -rootBone.getPositionY(),
                        attachTranslateZ);
                Matrix.multiplyMM(this.scratchMatrix, 0, out, 0, attachMatrix, 0);
                System.arraycopy(this.scratchMatrix, 0, out, 0, 16);
                Matrix.multiplyMM(this.scratchMatrix, 0, out, 0, rootLocal, 0);
                System.arraycopy(this.scratchMatrix, 0, out, 0, 16);
                // BUILD 60 (Phase 1): out now holds the attached
                // placement without the scale fixup -- the root
                // transform. Write it to the persistent root state
                // before the fixup is applied over it, so a later
                // composition whose host fails to resolve keeps
                // exactly this placement.
                System.arraycopy(out, 0, this.rootWorldState, 0, 16);
                this.rootStateValid = true;
                this.rootStateWarned = false;
                Matrix.scaleM(out, 0, this.scaleFixup, this.scaleFixup, this.scaleFixup);
                return;
            }
        }
        // BUILD 60 (Phase 1): a WORN linkset whose host could not
        // be resolved above keeps its last root transform
        // (Firestorm llcontrolavatar.cpp:201-204: warn once, keep
        // the previous root transform -- no fallback composition
        // exists there). Before this build the composition fell
        // through to the standalone branch below, which reads the
        // root's attachment-relative local matrix as a region
        // placement: the piece teleported by roughly the wearer's
        // whole region position on every unresolved frame
        // (port-phase0-report.md S2.5: 113.64 m in the rig).
        // HUD-worn linksets are NOT covered: no attachment matrix
        // exists for HUD points in this layer, so they never had
        // a root placement to keep -- they continue to the
        // standalone composition exactly as in build 56 (the port
        // study's Phase 3 carries their transform source).
        if (!isStandalone() && !isHudAttachmentPoint(root.getAttachmentID())) {
            if (!this.rootStateWarned) {
                this.rootStateWarned = true;
            }
            System.arraycopy(this.rootWorldState, 0, out, 0, 16);
            Matrix.scaleM(out, 0, this.scaleFixup, this.scaleFixup, this.scaleFixup);
            return;
        }
        float[] world = root.getWorldMatrix();
        Matrix.setIdentityM(out, 0);
        if (world == null) {
            return;
        }
        // Rotation: Firestorm's bind_rot * obj_rot, composed in
        // matrix space. The world matrix's rotation part is used
        // verbatim — exact, with no quaternion round trip (extracting
        // a quaternion from the world matrix and converting back does
        // NOT round-trip in this codebase's LL matrix conventions;
        // measured in AnimeshControlAvatarTest). The bind correction
        // multiplies on the right, which is the GL-map form of
        // bind_rot * obj_rot under those conventions; for the common
        // identity bind shape the model rotation is exactly the
        // object's world rotation.
        /* BUILD 9.140: instance scratch when the GC
         * toggle is on (this tail runs per prim per
         * pass); OFF allocates exactly as 9.139.
         * Same confinement as scratchMatrix above;
         * composed values identical. */
        final boolean composeScratch9140 =
                com.lumiyaviewer.lumiya.render.Perf9131
                        .gcEnabled();
        float[] rotM = composeScratch9140
                ? this.composeRot9140 : new float[16];
        if (composeScratch9140) {
            com.lumiyaviewer.lumiya.render.Perf9140
                    .cavComposeReuse9140++;
        }
        System.arraycopy(world, 0, rotM, 0, 16);
        rotM[12] = 0.0f;
        rotM[13] = 0.0f;
        rotM[14] = 0.0f;
        DrawableObject rootDrawable = drawableOf(root);
        float[] bindShape = rootDrawable != null ? rootDrawable.getBindShapeMatrix() : null;
        if (bindShape != null) {
            LLQuaternion bindRot = composeScratch9140
                    ? getUnscaledQuaternionInto9140(
                            bindShape, this.unscaledN9140,
                            this.unscaledOut9140,
                            this.unscaledQuat9140)
                    : getUnscaledQuaternion(bindShape);
            float[] bindM = composeScratch9140
                    ? this.composeBind9140
                    : new float[16];
            bindRot.getInverseMatrix(bindM, 0);
            float[] composed = composeScratch9140
                    ? this.composeComposed9140
                    : new float[16];
            Matrix.multiplyMM(composed, 0, rotM, 0, bindM, 0);
            rotM = composed;
        }
        // BUILD 9.99: placed pelvis_offset parity. Firestorm
        // places a standalone CAV at getRenderPosition, which
        // adds the winning mesh pelvis_offset to the skeleton
        // origin z (llviewerobject.cpp:4963-4973 ->
        // llcontrolavatar.cpp:207,246). Phoenix folded the
        // winner correctly and never applied it to its own
        // CAV: float = -pelvis_offset, static and animated.
        // Gated isStandalone() so the HUD-worn fall-through
        // to this tail keeps its exact prior placement
        // (Firestorm's attached branch carries no fixup).
        Matrix.translateM(out, 0, world[12] + this.fixupPosX, world[13] + this.fixupPosY,
                world[14] + this.fixupPosZ + placedPelvisOffset());
        Matrix.multiplyMM(this.scratchMatrix, 0, out, 0, rotM, 0);
        System.arraycopy(this.scratchMatrix, 0, out, 0, 16);
        Matrix.scaleM(out, 0, this.scaleFixup, this.scaleFixup, this.scaleFixup);
    }

    // ------------------------------------------------------------------
    // BUILD 68 (pelvis-anchor-audit.md S17): deliver the composed
    // model matrix to the rigged program.
    //
    // The conviction: RenderContext.setupRiggedMeshProgram uploads
    // uObjWorldMatrix from the objWorld stack top AT SETUP TIME, and
    // DrawablePrim.DrawRigged30 never re-applies it. Every other
    // GL30 rigged consumer is safe under that discipline because
    // its model IS the setup-time top and never changes between
    // setup and draw (the wearer passes run under the frame
    // DrawableAvatar.drawParts leaves on the stack, and that frame
    // is their model). drawPrim is the one caller that changes the
    // stack top between setup and draw: it composes this.modelMatrix
    // (host world * pelvis translate * attachment matrix * root
    // local * scale fixup -- Firestorm's matchVolumeTransform
    // composition) and pushes it, but until this build nothing
    // uploaded the pushed value, so the shader skinned the control
    // skeleton's palette under the SETUP-TIME frame instead. For a
    // worn animesh that frame is the wearer's pelvis-translated
    // placement (host world * pelvis translate -- the frame the
    // attachments draw runs under), and the composed model differs
    // from it by exactly the attachment matrix * root local: the
    // attachment placement. Dropping that factor roots the
    // animesh's skeleton at the wearer's ground point instead of
    // hanging it on the attachment point ~0.92 m above: the whole
    // body sits on the ground between the wearer's feet, its
    // pelvis ~0.9 m below the anchor, however correct its pose and
    // its composed placement were. The GEOM probe reads
    // this.modelMatrix directly, which is why three sessions of
    // probe readings said "seated" while the pixels sat on the
    // floor (audit S14/S16).
    // Firestorm has no such split to lose the term in: its
    // placement is written into the control avatar's skeleton root
    // itself (LLControlAvatar::matchVolumeTransform,
    // llcontrolavatar.cpp:197-198), so its palette carries the
    // attachment frame natively. This re-apply is the Phoenix-side
    // equivalent: it makes the submitted data carry the same
    // placement, at the one point where the composed model becomes
    // the stack top. The GL20 path never had the fault --
    // DrawablePrim.DrawFast20 applies uObjWorldMatrix at draw time,
    // after the push.
    //
    // Called from drawPrim's GL30 passes immediately after the
    // model push, before DrawRigged30. Returns the stack-top
    // matrix it applied (the rig reads it; production ignores it).
    // ------------------------------------------------------------------
    public static float[] applyComposedModelToProgram$app_debug(RenderContext renderContext) {
        /* BUILD 9.140: per-thread scratch top when the
         * GC toggle is on (production ignores the
         * return; the rig reads it immediately);
         * OFF allocates exactly as 9.139. */
        float[] top;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            top = applyTop9140.get();
            if (top == null) {
                top = new float[16];
                applyTop9140.set(top);
            } else {
                com.lumiyaviewer.lumiya.render.Perf9140
                        .cavApplyReuse9140++;
            }
        } else {
            top = new float[16];
        }
        renderContext.objWorldMatrix.getMatrix(top, 0);
        RiggedMeshProgram30 program = renderContext.currentRiggedMeshProgram;
        if (program != null) {
            renderContext.glObjWorldApplyMatrix(program.uObjWorldMatrix);
        }
        return top;
    }

    // ------------------------------------------------------------------
    // Draw integration. Called from DrawableObject.Draw for rigged
    // prims of a standalone animesh linkset, and from
    // DrawableAttachments.Draw for rigged prims of a WORN one (build
    // 37: same control skeleton either way; only the model matrix
    // branch differs). Mirrors DrawableAttachments.Draw's rigged
    // passes with this control skeleton's joint buffer and the
    // composed model matrix.
    //
    // Returns the prim's draw flags (>= 0), or -1 when this control
    // avatar is dead (or, in the asset-less construction-failure
    // environment only, when no skeleton could be constructed) —
    // the caller then falls through to the normal draw path (bind
    // pose). BUILD 53: the skeleton exists from construction, so
    // the -1 "until its skeleton lands" wait of builds 31-52 is
    // not a state this method can report for a live control avatar.
    // ------------------------------------------------------------------

    public int drawPrim(RenderContext renderContext, DrawableObject drawable, int pass) {
        if (this.dead) {
            return -1;
        }
        // BUILD 37: no attached kill switch (see isAttached()).
        runAnimations(renderContext);
        AvatarSkeleton skel = this.skeleton;
        if (skel == null) {
            // BUILD 53: reachable only for a dead control avatar
            // (handled above) or the asset-less construction-
            // failure environment (see createDefaultSkeleton) --
            // there is no "skeleton not built yet" state in the
            // lifecycle any more; the skeleton exists from
            // construction. The rigid fall-through the caller takes
            // on -1 is the build-37 wait state, retained for this
            // impossible-on-device case only.
            return -1;
        }
        if (this.composedSkeleton != skel) {
            // BUILD 37 (flat-fold fix, defence in depth): never
            // upload a skeleton that has not been composed since its
            // construction — its palette is all zeros and the mesh
            // would fold flat at the root. runAnimations composes on
            // swap, so this is unreachable in the normal flow; if
            // some future path reaches a draw with an uncomposed
            // skeleton, compose bind pose on the spot.
            composeSkeleton(skel, this.runningAnimations);
        }
        composeModelMatrix(renderContext, this.modelMatrix);
        if (renderContext.getHasGL30()) {
            if (pass == 1) {
                renderContext.setupRiggedMeshProgram(true);
                boolean created = false;
                if (this.jointMatrixBuffer == null && renderContext.currentRiggedMeshProgram != null) {
                    this.jointMatrixBuffer = new GLLoadableBuffer(
                            new DirectByteBuffer(renderContext.currentRiggedMeshProgram.uAnimationDataBlockSize));
                    created = true;
                }
                if (this.jointMatrixBuffer != null) {
                    if (this.jointMatrixUpdated || created) {
                        this.jointMatrixBuffer.getRawBuffer().loadFromFloatArray(0,
                                skel.getJointWorldMatrix(), 0,
                                (SLSkeletonBoneID.VALUES.length + 47) * 16);
                    }
                    this.jointMatrixBuffer.BindUniformDynamic(renderContext, 1,
                            this.jointMatrixUpdated || created);
                }
                this.jointMatrixUpdated = false;
                renderContext.glObjWorldPushAndLoadMatrixf(this.modelMatrix, 0);
                // BUILD 68: deliver the composed model to the
                // program (see applyComposedModelToProgram$app_debug).
                applyComposedModelToProgram$app_debug(renderContext);
                int flags = drawable.DrawRigged30(renderContext, 1);
                renderContext.glObjWorldPopMatrix();
                renderContext.clearRiggedMeshProgram();
                return flags;
            } else if (pass == 2) {
                renderContext.setupRiggedMeshProgram(false);
                if (this.jointMatrixBuffer != null) {
                    // Avatars draw between the world passes and rebind
                    // slot 1 with their own joint buffer; rebind ours
                    // (contents unchanged, no re-upload).
                    this.jointMatrixBuffer.BindUniformDynamic(renderContext, 1, false);
                }
                renderContext.glObjWorldPushAndLoadMatrixf(this.modelMatrix, 0);
                // BUILD 68: as pass 1 -- the setup for this pass
                // likewise snapshotted the pre-push stack top.
                applyComposedModelToProgram$app_debug(renderContext);
                // BUILD 9.79: CAV rigged pass 2 at LEQUAL,
                // parity with ordinary worn rigged pass 2
                // (9.37 LaraX scope in DrawableAttachments;
                // Firestorm runs the whole frame LEQUAL).
                // A coplanar sheer CAV layer previously
                // depth-rejected against its own pass-1
                // surface under the inherited LESS. Scoped
                // here so worn and world CAV both get it;
                // LESS restored exactly, depth-write stays
                // on (rigged alpha parity).
                boolean lequal30 = com.lumiyaviewer.lumiya.render
                        .glres.textures.AlphaMaskPolicy
                        .riggedPass2Lequal(pass);
                if (lequal30) {
                    android.opengl.GLES30.glDepthFunc(515);
                }
                int flags;
                try {
                    flags = drawable.DrawRigged30(renderContext, 2);
                } finally {
                    if (lequal30) {
                        android.opengl.GLES30.glDepthFunc(513);
                    }
                }
                renderContext.glObjWorldPopMatrix();
                renderContext.clearRiggedMeshProgram();
                return flags;
            }
            return 0;
        }
        // BUILD 9.53: GL20 mirrors the GL30 passes above --
        // DrawRigged(pass) with real flags returned, so
        // callers can schedule the blended pass 2 and
        // EMISSIVE/NONE/MASK faces draw in opaque pass 1
        // instead of vanishing through the blended
        // program's discard in a combined pass 3. Passes
        // other than 1/2 draw nothing and return 0, as GL30.
        // BUILD 9.79: pass 2 scopes LEQUAL exactly as the
        // GL30 arm above (CAV parity with worn rigged).
        if (renderContext.getHasGL20()) {
            if (pass == 1 || pass == 2) {
                renderContext.glObjWorldPushAndLoadMatrixf(this.modelMatrix, 0);
                boolean lequal20 = com.lumiyaviewer.lumiya.render
                        .glres.textures.AlphaMaskPolicy
                        .riggedPass2Lequal(pass);
                if (lequal20) {
                    android.opengl.GLES20.glDepthFunc(515);
                }
                int flags20;
                try {
                    flags20 = drawable.DrawRigged(renderContext, skel, pass);
                } finally {
                    if (lequal20) {
                        android.opengl.GLES20.glDepthFunc(513);
                    }
                }
                renderContext.glObjWorldPopMatrix();
                return flags20;
            }
            return 0;
        }
        // Basic ES1: a single combined call on pass 1, as
        // before; the per-face ES1 state handling in
        // DrawablePrim.DrawFace covers opaque-classified
        // material faces there.
        if (pass == 1) {
            renderContext.glObjWorldPushAndLoadMatrixf(this.modelMatrix, 0);
            drawable.DrawRigged(renderContext, skel, 3);
            renderContext.glObjWorldPopMatrix();
        }
        return 0;
    }

    // Root state (Phase 1), exposed for the rig tests: the
    // retained root transform (identity until the first
    // successful attached composition writes it).
    public float[] getRootWorldState() {
        float[] copy = new float[16];
        System.arraycopy(this.rootWorldState, 0, copy, 0, 16);
        return copy;
    }

    public boolean hasRootWorldState() {
        return this.rootStateValid;
    }

    // Constraint fixup state, exposed for the rig tests.
    public float getScaleFixup() {
        return this.scaleFixup;
    }

    public float[] getPositionFixup() {
        return new float[]{this.fixupPosX, this.fixupPosY, this.fixupPosZ};
    }

    /** Signaled-set versions view, for tests/diagnostics. */
    public Set<Integer> getAnimatedVolumeIDs() {
        Set<Integer> out = new HashSet<>();
        for (SLObjectInfo volume : getAnimatedVolumes()) {
            out.add(Integer.valueOf(volume.getLocalID()));
        }
        return out;
    }

    /** The live drawable for an object, via its existing draw-list entry. */
    public static DrawableObject drawableOf(SLObjectInfo obj) {
        DrawListObjectEntry entry = obj.getExistingDrawListEntry();
        if (entry instanceof DrawListPrimEntry) {
            return ((DrawListPrimEntry) entry).getDrawableObject();
        }
        return null;
    }
}
