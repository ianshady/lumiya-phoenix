package com.lumiyaviewer.lumiya.slproto.mesh;

import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: MeshJointTranslations.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0007\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001c\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u00060\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "", "()V", "jointTranslations", "Ljava/util/EnumMap;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "", "pelvisOffset", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MeshJointTranslations {
    // UNIFIED10 (Fix 1 -- override provenance alignment): this accumulator
    // used to be a flat last-writer-wins merge -- MeshData.ApplyJointTranslations
    // put each mesh's entries into the single map below (and SUMMED the pelvis
    // offsets), so the live override for a contested joint was whichever mesh
    // the riggedMeshes iteration happened to visit last, and provenance was
    // destroyed at merge time. The reference viewer (Linden lljoint.cpp /
    // llavatarappearance.cpp, LLVector3OverrideMap) keeps, per joint, a map
    // keyed by MESH UUID and resolves the active override as the entry with
    // the GREATEST mesh UUID (std::max_element over the UUID-ordered map),
    // recomputed on every add/remove; pelvis fixups are the same map type
    // storing (0,0,pelvis_offset), winner-take-all, never summed.
    //
    // This class now keeps that per-mesh provenance and maintains the two
    // public fields below as the RESOLVED view (winner per joint, winning
    // pelvis fixup), so existing consumers (SLSkeleton.applyJointTranslations,
    // AvatarSkeleton) are unchanged. Lumiya rebuilds this accumulator from
    // the currently worn rigged-mesh set on every shape-params update, so a
    // mesh removal is expressed by its absence from the next rebuild;
    // removeMeshOverrides() provides the reference's incremental removal
    // semantics on a live accumulator (winner falls back to the remaining
    // meshes, last removal restores the un-overridden state).
    //
    // UUID ordering: LLUUID::operator< (lluuid.cpp) compares the 16 bytes
    // as UNSIGNED bytes, lexicographically -- NOT java.util.UUID.compareTo,
    // which compares the two 64-bit halves as SIGNED longs and inverts the
    // order whenever the first differing byte straddles 0x80. MESH_UUID_ORDER
    // reproduces the Linden order exactly (unsigned compare of the most-,
    // then least-significant halves == unsigned byte-lexicographic order).
    public static final Comparator<UUID> MESH_UUID_ORDER = new Comparator<UUID>() {
        @Override
        public int compare(UUID a, UUID b) {
            int c = Long.compareUnsigned(a.getMostSignificantBits(), b.getMostSignificantBits());
            if (c != 0) {
                return c;
            }
            return Long.compareUnsigned(a.getLeastSignificantBits(), b.getLeastSignificantBits());
        }
    };
    private static final UUID NULL_MESH_ID = new UUID(0L, 0L);

    public final EnumMap<SLSkeletonBoneID, float[]> jointTranslations = new EnumMap<>(SLSkeletonBoneID.class);
    public float pelvisOffset;

    // BUILD 9.70 (Holly Solarian ears/brows): resolved
    // attachment-point palette overrides, keyed by palette
    // slot (SLSkeletonBoneID.VALUES.length + nonHUDindex,
    // always >= 159). Each value is float[4]
    // {localX, localY, localZ, basisDivisor}: the authored
    // attachment-joint position in parent-bone local space
    // (derived from the mesh IBM by MeshData, or the
    // admitted alt-bind local position), and the divisor
    // AvatarSkeleton uses for the palette basis norm
    // (parentScale / basisDivisor; basisDivisor <= 0 means
    // basis norm 1, the alt-bind case). Provenance mirrors
    // jointOverrides exactly: per slot, mesh UUID -> value,
    // greatest UUID (MESH_UUID_ORDER) wins, removal falls
    // back to the remaining meshes. Palette-only scope:
    // the rigid attachment matrix never reads this map.
    public final Map<Integer, float[]> attachmentOverrides = new HashMap<>();
    private final Map<Integer, TreeMap<UUID, float[]>> attachmentOverrideProvenance = new HashMap<>();

    // Provenance: per joint, mesh UUID -> that mesh's override value.
    private final EnumMap<SLSkeletonBoneID, TreeMap<UUID, float[]>> jointOverrides = new EnumMap<>(SLSkeletonBoneID.class);
    // Provenance: mesh UUID -> that mesh's pelvis fixup (non-zero offsets only,
    // mirroring Linden's addPelvisFixup call site, which adds only when the
    // mesh's pelvisZOffset != 0).
    private final TreeMap<UUID, Float> pelvisFixups = new TreeMap<>(MESH_UUID_ORDER);

    // BUILD 47 (F1 -- lock-scale joint overrides, census-vs-build46-audit.md):
    // a mesh whose skin block carries lock_scale_if_joint_position locks the
    // scale of every joint it position-overrides to that joint's DEFAULT
    // scale (Firestorm addAttachmentOverridesForObject calls
    // LLJoint::addAttachmentScaleOverride(getDefaultScale(), mesh_id) for
    // each admitted joint of a flagged mesh, llvoavatar.cpp ~7890; in
    // LLJoint::updateScale any active scale override REPLACES the
    // shape-driven scale). The override value is always the joint default,
    // so the resolved view is a per-joint boolean; the per-mesh provenance
    // is still kept so removal of one flagged mesh cannot unlock a joint
    // another flagged mesh still holds -- the same winner bookkeeping as
    // the position map (a joint is locked while ANY registered flagged
    // mesh holds it; the scale-override map's winner is by mesh UUID,
    // and every entry carries the identical default-scale value).
    private final EnumMap<SLSkeletonBoneID, TreeMap<UUID, Boolean>> jointScaleLocks = new EnumMap<>(SLSkeletonBoneID.class);
    private final java.util.Set<SLSkeletonBoneID> scaleLockedJoints = java.util.EnumSet.noneOf(SLSkeletonBoneID.class);

    /**
     * BUILD 47 (F1): is this joint's scale currently locked to its
     * default by a lock-scale-flagged mesh's position override?
     * AvatarSkeleton consults this at deform time and substitutes the
     * unit scale for the shape-accumulated scale on locked joints
     * (Lumiya bones carry no authored non-unit default scale, so the
     * default scale IS (1,1,1) for every joint here).
     */
    public final boolean isScaleLocked(SLSkeletonBoneID joint) {
        return joint != null && this.scaleLockedJoints.contains(joint);
    }

    /**
     * Records one mesh's joint-position overrides and pelvis fixup under its
     * mesh UUID and refreshes the resolved view. Mirrors
     * LLJoint::addAttachmentPosOverride (per joint) and
     * LLVOAvatar::addPelvisFixup. A null meshId degrades to the null UUID,
     * which sorts below every real mesh UUID and so only wins uncontested
     * (production always supplies the real asset UUID via MeshCache).
     */
    public final void addMeshOverrides(UUID meshId, Map<SLSkeletonBoneID, float[]> translations, float meshPelvisOffset) {
        addMeshOverrides(meshId, translations, meshPelvisOffset, false);
    }

    /**
     * BUILD 47 (F1): as the 3-arg form, plus the mesh's lock-scale flag.
     * When the flag is set, every joint this mesh position-overrides is
     * also registered as scale-locked under the mesh's UUID (Firestorm
     * adds the scale override inside the same per-joint admission as the
     * position override, so the lock set is exactly the admitted
     * translation set -- which, after build 47's F3, is the mesh's
     * per-mesh threshold-admitted entries).
     */
    public final void addMeshOverrides(UUID meshId, Map<SLSkeletonBoneID, float[]> translations, float meshPelvisOffset, boolean lockScaleIfJointPosition) {
        addMeshOverrides(meshId, translations, meshPelvisOffset,
                lockScaleIfJointPosition, null);
    }

    /**
     * BUILD 9.70: as the 4-arg form, plus this mesh's
     * attachment-point palette overrides (slot -> float[4],
     * see attachmentOverrides). Registered under the same
     * mesh UUID with the same greatest-UUID winner rule as
     * the bone overrides, so the fold membership is
     * identical: whichever meshes contribute bone overrides
     * to a skeleton contribute their attachment overrides
     * to the same skeleton (the control-avatar fold then
     * strips them again -- see
     * removeCollisionVolumeOverrides).
     */
    public final void addMeshOverrides(UUID meshId, Map<SLSkeletonBoneID, float[]> translations, float meshPelvisOffset, boolean lockScaleIfJointPosition, Map<Integer, float[]> meshAttachmentOverrides) {
        UUID key = meshId != null ? meshId : NULL_MESH_ID;
        if (meshAttachmentOverrides != null) {
            for (Map.Entry<Integer, float[]> entry : meshAttachmentOverrides.entrySet()) {
                Integer slot = entry.getKey();
                float[] value = entry.getValue();
                if (slot == null || value == null || value.length < 4
                        || slot.intValue() < SLSkeletonBoneID.VALUES.length) {
                    continue;
                }
                TreeMap<UUID, float[]> perMesh = this.attachmentOverrideProvenance.get(slot);
                if (perMesh == null) {
                    perMesh = new TreeMap<>(MESH_UUID_ORDER);
                    this.attachmentOverrideProvenance.put(slot, perMesh);
                }
                perMesh.put(key, value);
                this.attachmentOverrides.put(slot, perMesh.lastEntry().getValue());
            }
        }
        if (translations != null) {
            for (Map.Entry<SLSkeletonBoneID, float[]> entry : translations.entrySet()) {
                SLSkeletonBoneID joint = entry.getKey();
                float[] value = entry.getValue();
                if (joint == null || value == null) {
                    continue;
                }
                TreeMap<UUID, float[]> perMesh = this.jointOverrides.get(joint);
                if (perMesh == null) {
                    perMesh = new TreeMap<>(MESH_UUID_ORDER);
                    this.jointOverrides.put(joint, perMesh);
                }
                perMesh.put(key, value);
                this.jointTranslations.put(joint, perMesh.lastEntry().getValue());
                if (lockScaleIfJointPosition) {
                    TreeMap<UUID, Boolean> lockPerMesh = this.jointScaleLocks.get(joint);
                    if (lockPerMesh == null) {
                        lockPerMesh = new TreeMap<>(MESH_UUID_ORDER);
                        this.jointScaleLocks.put(joint, lockPerMesh);
                    }
                    lockPerMesh.put(key, Boolean.TRUE);
                    this.scaleLockedJoints.add(joint);
                }
            }
        }
        if (meshPelvisOffset != 0.0f) {
            this.pelvisFixups.put(key, Float.valueOf(meshPelvisOffset));
            this.pelvisOffset = this.pelvisFixups.lastEntry().getValue().floatValue();
        }
    }

    /**
     * BUILD 9.16: drop every collision-volume entry from this
     * fold (resolved view, provenance and scale locks), leaving
     * true-joint entries -- mPelvis included -- and the pelvis
     * fixup untouched. Called ONLY by the control-avatar fold
     * (ControlAvatar.reconcileSkeleton): build 9.14 made CV
     * overrides live for the first time (they had been written
     * to a field composition never read), which fixed deformer
     * bodies on the wearer fold but displaced a worn animesh
     * tail whose segments blend to BUTT/PELVIS -- the tail
     * floated detached on 9.14 and still floated on 9.15, whose
     * admission gate only rejects zero/global-frame entries, so
     * a legitimate-looking local CV entry within the gate still
     * moved every CV-weighted segment. The CAV composition
     * (build-68 pelvis placement included) was tuned and
     * device-verified with CVs inert in the control skeleton;
     * this restores exactly that state for control avatars
     * only. Deliberate deviation, stated plainly: Firestorm
     * admits CV entries into a CAV through the same getJoint
     * path as true joints (llvoavatar.cpp
     * addAttachmentOverridesForObject, llvovolume.cpp CAV
     * routing) -- there is no CV exclusion there. The wearer
     * fold never calls this, so the 9.14 deformer fix stands.
     *
     * BUILD 9.70: this strip ALSO clears every
     * attachment-point palette override (resolved view and
     * provenance). The control-avatar skeleton is an
     * AvatarSkeleton and would otherwise apply them; a
     * worn animated linkset weighted to attachment points
     * is rare, and the CAV composition (build-68 pelvis
     * placement included) was tuned and device-verified
     * with attachment palette slots at their LAD offsets,
     * so the CAV fold keeps exactly that state. Same
     * deliberate-deviation family as the CV strip above;
     * the wearer fold never calls this, so the 9.70
     * attachment fix stands there.
     */
    public final void removeCollisionVolumeOverrides() {
        this.attachmentOverrides.clear();
        this.attachmentOverrideProvenance.clear();
        Iterator<SLSkeletonBoneID> it =
                this.jointTranslations.keySet().iterator();
        while (it.hasNext()) {
            if (!it.next().getIsJoint()) {
                it.remove();
            }
        }
        Iterator<SLSkeletonBoneID> pit =
                this.jointOverrides.keySet().iterator();
        while (pit.hasNext()) {
            if (!pit.next().getIsJoint()) {
                pit.remove();
            }
        }
        Iterator<SLSkeletonBoneID> lit =
                this.jointScaleLocks.keySet().iterator();
        while (lit.hasNext()) {
            SLSkeletonBoneID joint = lit.next();
            if (!joint.getIsJoint()) {
                lit.remove();
                this.scaleLockedJoints.remove(joint);
            }
        }
    }

    /**
     * Removes one mesh's overrides everywhere and refreshes the resolved
     * view: each affected joint falls back to the greatest remaining mesh
     * UUID, and a joint (or the pelvis fixup) with no remaining candidate
     * returns to the un-overridden state. Mirrors
     * LLJoint::removeAttachmentPosOverride / LLVOAvatar::removePelvisFixup
     * followed by updatePos.
     */
    public final void removeMeshOverrides(UUID meshId) {
        UUID key = meshId != null ? meshId : NULL_MESH_ID;
        // BUILD 9.70: attachment overrides fall back the
        // same way as bone overrides.
        Iterator<Map.Entry<Integer, TreeMap<UUID, float[]>>> ait = this.attachmentOverrideProvenance.entrySet().iterator();
        while (ait.hasNext()) {
            Map.Entry<Integer, TreeMap<UUID, float[]>> entry = ait.next();
            TreeMap<UUID, float[]> perMesh = entry.getValue();
            if (perMesh.remove(key) != null) {
                if (perMesh.isEmpty()) {
                    ait.remove();
                    this.attachmentOverrides.remove(entry.getKey());
                } else {
                    this.attachmentOverrides.put(entry.getKey(), perMesh.lastEntry().getValue());
                }
            }
        }
        Iterator<Map.Entry<SLSkeletonBoneID, TreeMap<UUID, float[]>>> it = this.jointOverrides.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<SLSkeletonBoneID, TreeMap<UUID, float[]>> entry = it.next();
            SLSkeletonBoneID joint = entry.getKey();
            TreeMap<UUID, float[]> perMesh = entry.getValue();
            if (perMesh.remove(key) != null) {
                if (perMesh.isEmpty()) {
                    it.remove();
                    this.jointTranslations.remove(joint);
                } else {
                    this.jointTranslations.put(joint, perMesh.lastEntry().getValue());
                }
            }
        }
        if (this.pelvisFixups.remove(key) != null) {
            this.pelvisOffset = this.pelvisFixups.isEmpty() ? 0.0f : this.pelvisFixups.lastEntry().getValue().floatValue();
        }
        // BUILD 47 (F1): drop this mesh's scale locks; a joint stays
        // locked while another flagged mesh still holds it.
        Iterator<Map.Entry<SLSkeletonBoneID, TreeMap<UUID, Boolean>>> lit = this.jointScaleLocks.entrySet().iterator();
        while (lit.hasNext()) {
            Map.Entry<SLSkeletonBoneID, TreeMap<UUID, Boolean>> entry = lit.next();
            SLSkeletonBoneID lockJoint = entry.getKey();
            TreeMap<UUID, Boolean> lockPerMesh = entry.getValue();
            if (lockPerMesh.remove(key) != null && lockPerMesh.isEmpty()) {
                lit.remove();
                this.scaleLockedJoints.remove(lockJoint);
            }
        }
    }
}
