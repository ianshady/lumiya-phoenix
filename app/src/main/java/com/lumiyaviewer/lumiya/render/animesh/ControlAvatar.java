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
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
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

    // Skeleton, built asynchronously on PrimComputeExecutor exactly
    // like DrawableAvatar's shape-params update.
    private volatile AvatarSkeleton skeleton;
    private final AtomicReference<AvatarSkeleton> updatedSkeleton = new AtomicReference<>();
    private final AtomicBoolean skeletonBuildPending = new AtomicBoolean(false);
    private volatile List<DrawableObject> riggedMeshes = Collections.emptyList();
    private final AtomicInteger riggedMeshesVersion = new AtomicInteger(0);
    private volatile int lastBuiltRiggedVersion = -1;

    // Per-volume signaled-animation versions last consumed by
    // updateAnimations(), keyed by the volume's local ID.
    private final Map<Integer, Integer> seenSignaledVersions = new HashMap<>();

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

    public ControlAvatar(SLObjectInfo rootObject) {
        this.rootObject = rootObject;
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
     * Firestorm LLControlAvatar::getAnimatedVolumes membership: the
     * root volume always belongs to its control avatar; a child
     * volume belongs only when it carries the animated flag itself.
     */
    public boolean managesPrim(SLObjectInfo obj) {
        return obj == this.rootObject || obj.isAnimatedObject();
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
        List<SLObjectInfo> out = new ArrayList<>();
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
        List<SLObjectInfo> out = new ArrayList<>();
        for (SLObjectInfo obj : collectLinkset()) {
            if (obj == this.rootObject || obj.isAnimatedObject()) {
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
     * version and schedule a skeleton rebuild (Firestorm's
     * updateVolumeGeom trigger, discovered by polling because world
     * drawables have no ready-callback into us).
     */
    public void refreshRiggedMeshes() {
        if (this.dead) {
            return;
        }
        List<DrawableObject> found = new ArrayList<>();
        for (SLObjectInfo obj : collectLinkset()) {
            if (!managesPrim(obj)) {
                continue;
            }
            DrawableObject drawable = drawableOf(obj);
            if (drawable != null && drawable.isRiggedMesh()) {
                found.add(drawable);
            }
        }
        List<DrawableObject> current = this.riggedMeshes;
        if (found.size() != current.size() || !new HashSet<>(found).equals(new HashSet<>(current))) {
            this.riggedMeshes = found;
            this.riggedMeshesVersion.incrementAndGet();
            requestSkeletonBuild();
        }
    }

    private void requestSkeletonBuild() {
        if (this.dead) {
            return;
        }
        if (this.skeletonBuildPending.compareAndSet(false, true)) {
            PrimComputeExecutor.INSTANCE.getInstance().execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        buildSkeleton();
                    } finally {
                        skeletonBuildPending.set(false);
                    }
                }
            });
        }
    }

    /** Mirrors DrawableAvatar.doShapeParamsUpdate. */
    private void buildSkeleton() {
        int version = this.riggedMeshesVersion.get();
        if (version == this.lastBuiltRiggedVersion && this.skeleton != null) {
            return;
        }
        MeshJointTranslations translations = new MeshJointTranslations();
        boolean hasExtended = false;
        for (DrawableObject drawable : this.riggedMeshes) {
            drawable.ApplyJointTranslations(translations);
            hasExtended |= drawable.hasExtendedBones();
        }
        AvatarSkeleton built = new AvatarSkeleton(defaultShapeParams(), translations, hasExtended);
        this.updatedSkeleton.set(built);
        this.lastBuiltRiggedVersion = version;
        Debug.Printf("Animesh: control skeleton built for %s (%d rigged meshes)",
                String.valueOf(this.rootObject.getId()), Integer.valueOf(this.riggedMeshes.size()));
    }

    public AvatarSkeleton getSkeleton() {
        AvatarSkeleton updated = this.updatedSkeleton.get();
        return updated != null ? updated : this.skeleton;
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
     * running sequence infos, applying the same start / resequence /
     * restart / stop transitions AvatarVisualState applies for real
     * avatars (minus the avatar-only stand suppression and default
     * standing animation). Anything no longer signaled is stopped —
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
                    AnimationSequenceInfo info = existing.sequenceID != 0
                            ? AnimationSequenceInfo.resequence(existing, seqID)
                            : AnimationSequenceInfo.restartSequence(now, seqID, existing);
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
            refreshRiggedMeshes();
            requestSkeletonBuild();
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
    private void maybeUpdateAnimations() {
        boolean changed = false;
        for (SLObjectInfo volume : getAnimatedVolumes()) {
            int version = volume.getObjectAnimationVersion();
            Integer seen = this.seenSignaledVersions.get(Integer.valueOf(volume.getLocalID()));
            if (seen == null || seen.intValue() != version) {
                this.seenSignaledVersions.put(Integer.valueOf(volume.getLocalID()), Integer.valueOf(version));
                changed = true;
            }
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
    private void composeSkeleton(AvatarSkeleton skel, AvatarAnimationList animList) {
        if (animList != null) {
            animList.needAnimate(System.currentTimeMillis());
        }
        this.animationSkeletonData.animate(skel, animList != null ? animList : NO_ANIMATIONS);
        skel.UpdateGlobalPositions(this.animationSkeletonData);
        this.jointMatrixUpdated = true;
        this.composedSkeleton = skel;
    }

    private void runAnimations(RenderContext renderContext) {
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
        maybeUpdateAnimations();
        if (this.riggedMeshes.isEmpty()) {
            refreshRiggedMeshes();
        } else if (this.skeleton == null && this.updatedSkeleton.get() == null) {
            requestSkeletonBuild();
        }
        AvatarSkeleton skel = this.skeleton;
        if (skel == null) {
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
                        float[] unshift = new float[]{
                                ext[0] - this.fixupPosX, ext[1] - this.fixupPosY, ext[2] - this.fixupPosZ,
                                ext[3] - this.fixupPosX, ext[4] - this.fixupPosY, ext[5] - this.fixupPosZ};
                        float[] off = pointToBoxOffset(world[12], world[13], world[14], unshift);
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
     *
     * @param renderContext may be null off the render thread (the
     *                      attached branch then cannot resolve and
     *                      the standalone composition is used).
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
                Matrix.translateM(out, 0,
                        -rootBone.getPositionX(),
                        -rootBone.getPositionY(),
                        -rootBone.getPositionZ() + pelvisTerm);
                Matrix.multiplyMM(this.scratchMatrix, 0, out, 0, attachMatrix, 0);
                System.arraycopy(this.scratchMatrix, 0, out, 0, 16);
                Matrix.multiplyMM(this.scratchMatrix, 0, out, 0, rootLocal, 0);
                System.arraycopy(this.scratchMatrix, 0, out, 0, 16);
                Matrix.scaleM(out, 0, this.scaleFixup, this.scaleFixup, this.scaleFixup);
                return;
            }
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
        float[] rotM = new float[16];
        System.arraycopy(world, 0, rotM, 0, 16);
        rotM[12] = 0.0f;
        rotM[13] = 0.0f;
        rotM[14] = 0.0f;
        DrawableObject rootDrawable = drawableOf(root);
        float[] bindShape = rootDrawable != null ? rootDrawable.getBindShapeMatrix() : null;
        if (bindShape != null) {
            LLQuaternion bindRot = getUnscaledQuaternion(bindShape);
            float[] bindM = new float[16];
            bindRot.getInverseMatrix(bindM, 0);
            float[] composed = new float[16];
            Matrix.multiplyMM(composed, 0, rotM, 0, bindM, 0);
            rotM = composed;
        }
        Matrix.translateM(out, 0, world[12] + this.fixupPosX, world[13] + this.fixupPosY, world[14] + this.fixupPosZ);
        Matrix.multiplyMM(this.scratchMatrix, 0, out, 0, rotM, 0);
        System.arraycopy(this.scratchMatrix, 0, out, 0, 16);
        Matrix.scaleM(out, 0, this.scaleFixup, this.scaleFixup, this.scaleFixup);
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
    // Returns the prim's draw flags (>= 0), or -1 when the control
    // skeleton is not built yet — the caller then falls through to
    // the normal draw path (bind pose), so an animesh object renders
    // exactly as on build 31 until its skeleton lands.
    // ------------------------------------------------------------------

    public int drawPrim(RenderContext renderContext, DrawableObject drawable, int pass) {
        if (this.dead) {
            return -1;
        }
        // BUILD 37: no attached kill switch (see isAttached()).
        runAnimations(renderContext);
        AvatarSkeleton skel = this.skeleton;
        if (skel == null) {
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
                int flags = drawable.DrawRigged30(renderContext, 2);
                renderContext.glObjWorldPopMatrix();
                renderContext.clearRiggedMeshProgram();
                return flags;
            }
            return 0;
        }
        // GL20 fallback, mirroring DrawableAttachments: a single
        // combined call on pass 1.
        if (pass == 1) {
            renderContext.glObjWorldPushAndLoadMatrixf(this.modelMatrix, 0);
            drawable.DrawRigged(renderContext, skel, 3);
            renderContext.glObjWorldPopMatrix();
        }
        return 0;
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
