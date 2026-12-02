package com.lumiyaviewer.lumiya.slproto.avatar;

import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BakesOnMesh.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001c\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\bJ\u0012\u0010\t\u001a\u0004\u0018\u00010\u00062\b\u0010\n\u001a\u0004\u0018\u00010\u0005J\u001a\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00060\fJ\u0010\u0010\u000f\u001a\u00020\u00102\b\u0010\n\u001a\u0004\u0018\u00010\u0005R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/BakesOnMesh;", "", "()V", "BAKED_FACES", "Lcom/google/common/collect/ImmutableMap;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "bakedFaces", "", "getBakedFace", "textureID", "hiddenMeshParts", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "usedFaces", "isBakedImageId", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BakesOnMesh {
    private static final ImmutableMap<UUID, AvatarTextureFaceIndex> BAKED_FACES;
    public static final BakesOnMesh INSTANCE = new BakesOnMesh();

    private BakesOnMesh() {
    }

    static {
        ImmutableMap<UUID, AvatarTextureFaceIndex> immutableMapBuild = ImmutableMap.<UUID, AvatarTextureFaceIndex>builder().put(UUID.fromString("5a9f4a74-30f2-821c-b88d-70499d3e7183"), AvatarTextureFaceIndex.TEX_HEAD_BAKED).put(UUID.fromString("ae2de45c-d252-50b8-5c6e-19f39ce79317"), AvatarTextureFaceIndex.TEX_UPPER_BAKED).put(UUID.fromString("24daea5f-0539-cfcf-047f-fbc40b2786ba"), AvatarTextureFaceIndex.TEX_LOWER_BAKED).put(UUID.fromString("52cc6bb6-2ee5-e632-d3ad-50197b1dcb8a"), AvatarTextureFaceIndex.TEX_EYES_BAKED).put(UUID.fromString("43529ce8-7faa-ad92-165a-bc4078371687"), AvatarTextureFaceIndex.TEX_SKIRT_BAKED).put(UUID.fromString("09aac1fb-6bce-0bee-7d44-caac6dbb6c63"), AvatarTextureFaceIndex.TEX_HAIR_BAKED).put(UUID.fromString("ff62763f-d60a-9855-890b-0c96f8f8cd98"), AvatarTextureFaceIndex.TEX_LEFT_ARM_BAKED).put(UUID.fromString("8e915e25-31d1-cc95-ae08-d58a47488251"), AvatarTextureFaceIndex.TEX_LEFT_LEG_BAKED).put(UUID.fromString("9742065b-19b5-297c-858a-29711d539043"), AvatarTextureFaceIndex.TEX_AUX1_BAKED).put(UUID.fromString("03642e83-2bd1-4eb9-34b4-4c47ed586d2d"), AvatarTextureFaceIndex.TEX_AUX2_BAKED).put(UUID.fromString("edd51b77-fc10-ce7a-4b3d-011dfc349e4f"), AvatarTextureFaceIndex.TEX_AUX3_BAKED).build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        BAKED_FACES = immutableMapBuild;
    }

    public final boolean isBakedImageId(UUID textureID) {
        return textureID != null && BAKED_FACES.containsKey(textureID);
    }

    public final AvatarTextureFaceIndex getBakedFace(UUID textureID) {
        if (textureID != null) {
            return BAKED_FACES.get(textureID);
        }
        return null;
    }

    public final Iterable<AvatarTextureFaceIndex> bakedFaces() {
        Collection collectionValues = BAKED_FACES.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        return collectionValues;
    }

    public final Set<MeshIndex> hiddenMeshParts(Set<? extends AvatarTextureFaceIndex> usedFaces) {
        Intrinsics.checkNotNullParameter(usedFaces, "usedFaces");
        if (usedFaces.isEmpty()) {
            return SetsKt.emptySet();
        }
        HashSet out = new HashSet();
        if (usedFaces.contains(AvatarTextureFaceIndex.TEX_HAIR_BAKED)) {
            out.add(MeshIndex.MESH_ID_HAIR);
        }
        if (usedFaces.contains(AvatarTextureFaceIndex.TEX_HEAD_BAKED)) {
            out.add(MeshIndex.MESH_ID_HEAD);
            out.add(MeshIndex.MESH_ID_EYELASH);
        }
        if (usedFaces.contains(AvatarTextureFaceIndex.TEX_UPPER_BAKED)) {
            out.add(MeshIndex.MESH_ID_UPPER_BODY);
        }
        if (usedFaces.contains(AvatarTextureFaceIndex.TEX_LOWER_BAKED)) {
            out.add(MeshIndex.MESH_ID_LOWER_BODY);
        }
        if (usedFaces.contains(AvatarTextureFaceIndex.TEX_EYES_BAKED)) {
            out.add(MeshIndex.MESH_ID_EYEBALL_LEFT);
            out.add(MeshIndex.MESH_ID_EYEBALL_RIGHT);
        }
        if (usedFaces.contains(AvatarTextureFaceIndex.TEX_SKIRT_BAKED)) {
            out.add(MeshIndex.MESH_ID_SKIRT);
        }
        return out;
    }
}
