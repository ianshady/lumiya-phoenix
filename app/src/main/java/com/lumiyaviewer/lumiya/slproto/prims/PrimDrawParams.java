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
    // FIX2 (hud-plate-discriminator-audit.md, candidate #1): true when the
    // prim's ROOT attachment point is a HUD point (attachment IDs 31-38).
    // Threaded in by SLObjectInfo, which holds the attachment state, at
    // every construction site. Part of equals/hashCode below: params are
    // pooled (PrimParamsPool) and DrawableObject caches by them, so the
    // flag must be part of params identity -- which is also what makes
    // attach/detach transitions reclassify correctly, since object
    // updates rebuild params. Consumed by exactly one rule:
    // DrawablePrim.applyNoidMeshAlphaRule keeps the stored TE alpha
    // byte's legacy authority for HUD-rooted prims (deliberately-hidden
    // HUD faces -- backing/touch plates -- stay culled), while body-point
    // and in-world prims keep FIX1's classification unchanged. HUD-point
    // prims render only as the user's own HUD, so the exemption's set is
    // disjoint from the world-pass population FIX1 item 1 serves.
    private final boolean rootAttachmentIsHUD;
    private final SLTextureEntry textures;
    private final PrimVolumeParams volumeParams;

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry) {
        this(primVolumeParams, sLTextureEntry, null);
    }

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry, AvatarBakes bakes) {
        this(primVolumeParams, sLTextureEntry, bakes, false);
    }

    public PrimDrawParams(PrimVolumeParams primVolumeParams, SLTextureEntry sLTextureEntry, AvatarBakes bakes, boolean rootAttachmentIsHUD) {
        this.volumeParams = primVolumeParams;
        this.textures = sLTextureEntry;
        this.bakes = bakes;
        this.rootAttachmentIsHUD = rootAttachmentIsHUD;
    }

    public final boolean getRootAttachmentIsHUD() {
        return this.rootAttachmentIsHUD;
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
        return new PrimDrawParams(this.volumeParams, this.textures, effective, this.rootAttachmentIsHUD);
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
        // FIX2: the HUD-root flag is part of params identity (see the
        // field comment) -- params differing only in it must not intern
        // to the same pooled instance or cache entry.
        if (this.rootAttachmentIsHUD != ((PrimDrawParams) other).rootAttachmentIsHUD) {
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
        // FIX2: keep hashCode consistent with equals for the HUD-root flag
        // (1231/1237 are Kotlin's Boolean hash codes).
        hashCode += this.rootAttachmentIsHUD ? 1231 : 1237;
        return this.textures != null ? this.textures.getHashValue() + hashCode : hashCode;
    }
}
