package com.lumiyaviewer.lumiya.render.avatar;

import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.BakesOnMesh;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarTextures.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u00142\u00020\u0001:\u0001\u0014B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\u0016\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\bJ\u000e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0006J\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0013\u001a\u00020\u0005R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarTextures;", "", "()V", "avatarTextures", "Ljava/util/EnumMap;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "Ljava/util/UUID;", "ApplyAvatarAppearance", "", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "ApplyTextures", "textureEntry", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "keepExisting", "getBakes", "Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "avatarUUID", "getTexture", "avatarTextureFaceIndex", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarTextures {
    public static final UUID DEFAULT_AVATAR_TEXTURE;
    private final EnumMap<AvatarTextureFaceIndex, UUID> avatarTextures = new EnumMap<>(AvatarTextureFaceIndex.class);

    public final synchronized boolean ApplyAvatarAppearance(AvatarAppearance avatarAppearance) {
        byte[] textureEntry;
        SLTextureEntry.Companion companion;
        ByteBuffer byteBufferWrap;
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        textureEntry = avatarAppearance.ObjectData_Field.TextureEntry;
        Intrinsics.checkNotNull(textureEntry);
        companion = SLTextureEntry.INSTANCE;
        byteBufferWrap = ByteBuffer.wrap(textureEntry);
        Intrinsics.checkNotNullExpressionValue(byteBufferWrap, "wrap(...)");
        return ApplyTextures(companion.create(byteBufferWrap, textureEntry.length), false);
    }

    public final synchronized boolean ApplyTextures(SLTextureEntry textureEntry, boolean keepExisting) {
        SLTextureEntryFace face;
        UUID textureID;
        Intrinsics.checkNotNullParameter(textureEntry, "textureEntry");
        if (textureEntry.getFaceMask() == 0) {
            return false;
        }
        SLTextureEntryFace defaultTexture = textureEntry.getDefaultTexture();
        boolean changed = false;
        for (AvatarTextureFaceIndex faceIndex : AvatarTextureFaceIndex.values()) {
            int ordinal = faceIndex.ordinal();
            if (ordinal < 32 && (textureEntry.getFaceMask() & (1 << ordinal)) != 0 && (face = textureEntry.GetFace(ordinal)) != null && (textureID = face.getTextureID(defaultTexture)) != null) {
                UUID existing = this.avatarTextures.get(faceIndex);
                if ((!keepExisting || existing == null) && (existing == null || !Intrinsics.areEqual(textureID, existing))) {
                    this.avatarTextures.put(faceIndex, textureID);
                    changed = true;
                }
            }
        }
        return changed;
    }

    public final synchronized AvatarBakes getBakes(UUID avatarUUID) {
        EnumMap bakes;
        Intrinsics.checkNotNullParameter(avatarUUID, "avatarUUID");
        bakes = new EnumMap(AvatarTextureFaceIndex.class);
        for (AvatarTextureFaceIndex faceIndex : BakesOnMesh.INSTANCE.bakedFaces()) {
            UUID bake = this.avatarTextures.get(faceIndex);
            if (bake != null) {
                bakes.put(faceIndex, bake);
            }
        }
        return new AvatarBakes(avatarUUID, bakes);
    }

    public final synchronized UUID getTexture(AvatarTextureFaceIndex avatarTextureFaceIndex) {
        Intrinsics.checkNotNullParameter(avatarTextureFaceIndex, "avatarTextureFaceIndex");
        return this.avatarTextures.get(avatarTextureFaceIndex);
    }

    static {
        UUID uuidFromString = UUID.fromString("c228d1cf-4b5d-4ba8-84f4-899a0796aa97");
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        DEFAULT_AVATAR_TEXTURE = uuidFromString;
    }
}
