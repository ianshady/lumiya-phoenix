package com.lumiyaviewer.lumiya.slproto.mesh;

import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import java.util.Comparator;
import java.util.EnumMap;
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

    // Provenance: per joint, mesh UUID -> that mesh's override value.
    private final EnumMap<SLSkeletonBoneID, TreeMap<UUID, float[]>> jointOverrides = new EnumMap<>(SLSkeletonBoneID.class);
    // Provenance: mesh UUID -> that mesh's pelvis fixup (non-zero offsets only,
    // mirroring Linden's addPelvisFixup call site, which adds only when the
    // mesh's pelvisZOffset != 0).
    private final TreeMap<UUID, Float> pelvisFixups = new TreeMap<>(MESH_UUID_ORDER);

    /**
     * Records one mesh's joint-position overrides and pelvis fixup under its
     * mesh UUID and refreshes the resolved view. Mirrors
     * LLJoint::addAttachmentPosOverride (per joint) and
     * LLVOAvatar::addPelvisFixup. A null meshId degrades to the null UUID,
     * which sorts below every real mesh UUID and so only wins uncontested
     * (production always supplies the real asset UUID via MeshCache).
     */
    public final void addMeshOverrides(UUID meshId, Map<SLSkeletonBoneID, float[]> translations, float meshPelvisOffset) {
        UUID key = meshId != null ? meshId : NULL_MESH_ID;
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
            }
        }
        if (meshPelvisOffset != 0.0f) {
            this.pelvisFixups.put(key, Float.valueOf(meshPelvisOffset));
            this.pelvisOffset = this.pelvisFixups.lastEntry().getValue().floatValue();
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
    }
}
