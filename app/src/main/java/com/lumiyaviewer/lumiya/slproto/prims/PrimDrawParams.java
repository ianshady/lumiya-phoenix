package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.BakesOnMesh;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.util.HashSet;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimDrawParams.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u001b\b\u0016\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006B%\b\u0016\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u0013\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u000f\u001a\u0004\u0018\u00010\bJ\b\u0010\u0010\u001a\u0004\u0018\u00010\u0005J\b\u0010\u0011\u001a\u0004\u0018\u00010\u0003J\b\u0010\u0012\u001a\u00020\u0013H\u0016J\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015J\u0006\u0010\u0017\u001a\u00020\rJ\u0010\u0010\u0018\u001a\u00020\u00002\b\u0010\u0019\u001a\u0004\u0018\u00010\bR\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "", "primVolumeParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;", "sLTextureEntry", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;)V", "bakes", "Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimVolumeParams;Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;)V", "textures", "volumeParams", "equals", "", "other", "getBakes", "getTextures", "getVolumeParams", "hashCode", "", "usedBakedFaces", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "usesBakesOnMesh", "withBakes", "avatarBakes", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimDrawParams {
    private final AvatarBakes bakes;
    private final SLTextureEntry textures;
    private final PrimVolumeParams volumeParams;
    /* BUILD 7.1 (materials-specular-audit.md S5 step 1):
     * the per-TE-face material records, parallel to the
     * texture entry's faces (null array = no face has a
     * material; null entries = that face has none). Built
     * only by SLObjectInfo's application pass; pooled raw
     * params never carry it. */
    private final FaceMaterial[] faceMaterials;

    /* BUILD 8.0-diag (web-media-parity-study.md Phase 0/1):
     * the per-TE-face media records, parallel to
     * faceMaterials (null array = no face has media; null
     * entries = that face has none). Built only by
     * SLObjectInfo's media application pass; pooled raw
     * params never carry it. Like faceMaterials it is
     * excluded from equals/hashCode -- a media record landing
     * must not change the params' identity, and delivery
     * gates on the record comparison instead (the F1
     * lesson). */
    private final FaceMedia[] faceMedia;

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry) {
        this(primVolumeParams, sLTextureEntry, null);
    }

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry, AvatarBakes bakes) {
        this(primVolumeParams, sLTextureEntry, bakes, null);
    }

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry, AvatarBakes bakes, FaceMaterial[] faceMaterials) {
        this(primVolumeParams, sLTextureEntry, bakes, faceMaterials, null);
    }

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry, AvatarBakes bakes, FaceMaterial[] faceMaterials, FaceMedia[] faceMedia) {
        this.volumeParams = primVolumeParams;
        this.textures = sLTextureEntry;
        this.bakes = bakes;
        this.faceMaterials = faceMaterials;
        this.faceMedia = faceMedia;
    }

    public final FaceMedia[] getFaceMedia() {
        return this.faceMedia;
    }

    /** The media record for one TE face, or null. */
    public final FaceMedia faceMedia(int faceIndex) {
        FaceMedia[] fm = this.faceMedia;
        if (fm == null || faceIndex < 0 || faceIndex >= fm.length) {
            return null;
        }
        return fm[faceIndex];
    }

    public final PrimDrawParams withFaceMedia(FaceMedia[] faceMedia) {
        if (this.faceMedia == faceMedia) {
            return this;
        }
        return new PrimDrawParams(this.volumeParams, this.textures, this.bakes, this.faceMaterials, faceMedia);
    }

    public final FaceMaterial[] getFaceMaterials() {
        return this.faceMaterials;
    }

    /** The material record for one TE face, or null. */
    public final FaceMaterial faceMaterial(int faceIndex) {
        FaceMaterial[] fm = this.faceMaterials;
        if (fm == null || faceIndex < 0 || faceIndex >= fm.length) {
            return null;
        }
        return fm[faceIndex];
    }

    public final PrimDrawParams withFaceMaterials(FaceMaterial[] faceMaterials) {
        if (this.faceMaterials == faceMaterials) {
            return this;
        }
        return new PrimDrawParams(this.volumeParams, this.textures, this.bakes, faceMaterials, this.faceMedia);
    }

    public final boolean usesBakesOnMesh() {
        SLTextureEntry textures = this.textures;
        if (textures == null) {
            return false;
        }
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        if (BakesOnMesh.INSTANCE.isBakedImageId(defaultFace.getTextureID(defaultFace))) {
            return true;
        }
        for (int i = 0; i < 32; i++) {
            SLTextureEntryFace face = textures.GetFace(i);
            if (face != null && BakesOnMesh.INSTANCE.isBakedImageId(face.getTextureID(defaultFace))) {
                return true;
            }
        }
        return false;
    }

    public final Set<AvatarTextureFaceIndex> usedBakedFaces() {
        AvatarTextureFaceIndex it;
        SLTextureEntry textures = this.textures;
        if (textures == null) {
            return SetsKt.emptySet();
        }
        HashSet out = new HashSet();
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        AvatarTextureFaceIndex it2 = BakesOnMesh.INSTANCE.getBakedFace(defaultFace.getTextureID(defaultFace));
        if (it2 != null) {
            out.add(it2);
        }
        for (int i = 0; i < 32; i++) {
            SLTextureEntryFace face = textures.GetFace(i);
            if (face != null && (it = BakesOnMesh.INSTANCE.getBakedFace(face.getTextureID(defaultFace))) != null) {
                out.add(it);
            }
        }
        return out;
    }

    public final PrimDrawParams withBakes(AvatarBakes avatarBakes) {
        AvatarBakes effective = (avatarBakes == null || !usesBakesOnMesh()) ? null : avatarBakes;
        if (Intrinsics.areEqual(effective, this.bakes)) {
            return this;
        }
        // BUILD 7.1: preserve the face materials across a
        // bakes change (DrawableObject applies bakes to the
        // already-material-applied params).
        // BUILD 8.0-diag: preserve the face media records the
        // same way.
        return new PrimDrawParams(this.volumeParams, this.textures, effective, this.faceMaterials, this.faceMedia);
    }

    public final AvatarBakes getBakes() {
        return this.bakes;
    }

    public boolean equals(Object other) {
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        if (other == this) {
            return true;
        }
        if (other == null || !(other instanceof PrimDrawParams)) {
            return false;
        }
        if (this.volumeParams == null) {
            z = true;
        } else {
            z = false;
        }
        if (((PrimDrawParams) other).volumeParams == null) {
            z2 = true;
        } else {
            z2 = false;
        }
        if (z != z2) {
            return false;
        }
        if (this.volumeParams != null && !this.volumeParams.equals(((PrimDrawParams) other).volumeParams)) {
            return false;
        }
        if (this.textures == null) {
            z3 = true;
        } else {
            z3 = false;
        }
        if (((PrimDrawParams) other).textures == null) {
            z4 = true;
        } else {
            z4 = false;
        }
        if (z3 != z4 || !Intrinsics.areEqual(this.bakes, ((PrimDrawParams) other).bakes)) {
            return false;
        }
        if (this.textures == null || this.textures.equals(((PrimDrawParams) other).textures)) {
            return true;
        }
        return false;
    }

    public final SLTextureEntry getTextures() {
        return this.textures;
    }

    public final PrimVolumeParams getVolumeParams() {
        return this.volumeParams;
    }

    public int hashCode() {
        int hashCode = this.volumeParams != null ? 0 + this.volumeParams.hashCode() : 0;
        if (this.bakes != null) {
            hashCode += this.bakes.hashCode();
        }
        return this.textures != null ? this.textures.getHashValue() + hashCode : hashCode;
    }
}
