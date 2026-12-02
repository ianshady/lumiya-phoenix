package com.lumiyaviewer.lumiya.render.tex;

import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_DrawableTextureParams.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0000\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B)\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\tJ\n\u0010\u0006\u001a\u0004\u0018\u00010\u0007H\u0016J\n\u0010\b\u001a\u0004\u0018\u00010\u0003H\u0016J\u0013\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0096\u0002J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\b\u0010\u0004\u001a\u00020\u0005H\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0002\u001a\u00020\u0003H\u0016R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AutoValue_DrawableTextureParams;", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "uuid", "Ljava/util/UUID;", "textureClass", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "avatarFaceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "avatarUUID", "(Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;Ljava/util/UUID;)V", "equals", "", "other", "", "hashCode", "", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_DrawableTextureParams extends DrawableTextureParams {
    private static final Companion Companion = new Companion(null);

    @Deprecated
    public static final int HASH_SEED = 1000003;
    private final AvatarTextureFaceIndex avatarFaceIndex;
    private final UUID avatarUUID;
    private final TextureClass textureClass;
    private final UUID uuid;

    public AutoValue_DrawableTextureParams(UUID uuid, TextureClass textureClass, AvatarTextureFaceIndex avatarFaceIndex, UUID avatarUUID) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(textureClass, "textureClass");
        this.uuid = uuid;
        this.textureClass = textureClass;
        this.avatarFaceIndex = avatarFaceIndex;
        this.avatarUUID = avatarUUID;
    }

    @Override // com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams
    /* JADX INFO: renamed from: avatarFaceIndex, reason: from getter */
    public AvatarTextureFaceIndex getAvatarFaceIndex() {
        return this.avatarFaceIndex;
    }

    @Override // com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams
    /* JADX INFO: renamed from: avatarUUID, reason: from getter */
    public UUID getAvatarUUID() {
        return this.avatarUUID;
    }

    @Override // com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams
    /* JADX INFO: renamed from: textureClass, reason: from getter */
    public TextureClass getTextureClass() {
        return this.textureClass;
    }

    @Override // com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams
    /* JADX INFO: renamed from: uuid, reason: from getter */
    public UUID getUuid() {
        return this.uuid;
    }

    public boolean equals(Object other) {
        return other == this || ((other instanceof DrawableTextureParams) && Intrinsics.areEqual(this.uuid, ((DrawableTextureParams) other).getUuid()) && this.textureClass == ((DrawableTextureParams) other).getTextureClass() && this.avatarFaceIndex == ((DrawableTextureParams) other).getAvatarFaceIndex() && Intrinsics.areEqual(this.avatarUUID, ((DrawableTextureParams) other).getAvatarUUID()));
    }

    public int hashCode() {
        int hash = (this.uuid.hashCode() ^ HASH_SEED) * HASH_SEED;
        int hash2 = (this.textureClass.hashCode() ^ hash) * HASH_SEED;
        AvatarTextureFaceIndex avatarTextureFaceIndex = this.avatarFaceIndex;
        int hash3 = ((avatarTextureFaceIndex != null ? avatarTextureFaceIndex.hashCode() : 0) ^ hash2) * HASH_SEED;
        UUID uuid = this.avatarUUID;
        return hash3 ^ (uuid != null ? uuid.hashCode() : 0);
    }

    public String toString() {
        return "DrawableTextureParams{uuid=" + this.uuid + ", textureClass=" + this.textureClass + ", avatarFaceIndex=" + this.avatarFaceIndex + ", avatarUUID=" + this.avatarUUID + '}';
    }

    /* JADX INFO: compiled from: AutoValue_DrawableTextureParams.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AutoValue_DrawableTextureParams$Companion;", "", "()V", "HASH_SEED", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }
}
