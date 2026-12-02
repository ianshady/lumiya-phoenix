package com.lumiyaviewer.lumiya.slproto.objects;

import com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState;
import com.lumiyaviewer.lumiya.render.spatial.DrawListAvatarEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLObjectAvatarInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u000e\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eJ\u000e\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\u0011J\u0016\u0010\u0012\u001a\u00020\f2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0006J\u000e\u0010\u0016\u001a\u00020\f2\u0006\u0010\u0017\u001a\u00020\u0018J\b\u0010\u0019\u001a\u00020\u001aH\u0014J\u0006\u0010\u001b\u001a\u00020\tJ\b\u0010\u001c\u001a\u00020\u001dH\u0016J\b\u0010\u001e\u001a\u00020\u0006H\u0016J\u0006\u0010\u0005\u001a\u00020\u0006J\u0012\u0010\u001f\u001a\u00020\f2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0014R\u000e\u0010\b\u001a\u00020\tX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "uuid", "Ljava/util/UUID;", "uuid2", "isMyAvatar", "", "(Ljava/util/UUID;Ljava/util/UUID;Z)V", "avatarVisualState", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarVisualState;", "isMyAvatarField", "ApplyAvatarAnimation", "", "avatarAnimation", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAnimation;", "ApplyAvatarAppearance", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "ApplyAvatarTextures", "textureEntry", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "z", "ApplyAvatarVisualParams", "ints", "", "createDrawListEntry", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "getAvatarVisualState", "getName", "", "isAvatar", "onTexturesUpdate", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLObjectAvatarInfo extends SLObjectInfo {
    private AvatarVisualState avatarVisualState;
    private boolean isMyAvatarField;

    public SLObjectAvatarInfo(UUID uuid, UUID uuid2, boolean isMyAvatar) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        this.isMyAvatarField = isMyAvatar;
        this.avatarVisualState = new AvatarVisualState(uuid, this, uuid2);
    }

    public final void ApplyAvatarAnimation(AvatarAnimation avatarAnimation) {
        Intrinsics.checkNotNullParameter(avatarAnimation, "avatarAnimation");
        AvatarVisualState avatarVisualState = this.avatarVisualState;
        if (avatarVisualState == null) {
            Intrinsics.throwUninitializedPropertyAccessException("avatarVisualState");
            avatarVisualState = null;
        }
        avatarVisualState.ApplyAvatarAnimation(avatarAnimation);
    }

    public final void ApplyAvatarAppearance(AvatarAppearance avatarAppearance) {
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        AvatarVisualState avatarVisualState = this.avatarVisualState;
        if (avatarVisualState == null) {
            Intrinsics.throwUninitializedPropertyAccessException("avatarVisualState");
            avatarVisualState = null;
        }
        avatarVisualState.ApplyAvatarAppearance(avatarAppearance);
    }

    public final void ApplyAvatarTextures(SLTextureEntry textureEntry, boolean z) {
        Intrinsics.checkNotNullParameter(textureEntry, "textureEntry");
        AvatarVisualState avatarVisualState = this.avatarVisualState;
        if (avatarVisualState == null) {
            Intrinsics.throwUninitializedPropertyAccessException("avatarVisualState");
            avatarVisualState = null;
        }
        avatarVisualState.ApplyTextures(textureEntry, z);
    }

    public final void ApplyAvatarVisualParams(int[] ints) {
        Intrinsics.checkNotNullParameter(ints, "ints");
        AvatarVisualState avatarVisualState = this.avatarVisualState;
        if (avatarVisualState == null) {
            Intrinsics.throwUninitializedPropertyAccessException("avatarVisualState");
            avatarVisualState = null;
        }
        avatarVisualState.ApplyVisualParams(ints);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo
    protected DrawListObjectEntry createDrawListEntry() {
        return new DrawListAvatarEntry(this);
    }

    public final AvatarVisualState getAvatarVisualState() {
        AvatarVisualState avatarVisualState = this.avatarVisualState;
        if (avatarVisualState != null) {
            return avatarVisualState;
        }
        Intrinsics.throwUninitializedPropertyAccessException("avatarVisualState");
        return null;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo
    public String getName() {
        return this.isMyAvatarField ? "(my avatar)" : "(avatar)";
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo
    public boolean isAvatar() {
        return true;
    }

    /* JADX INFO: renamed from: isMyAvatar, reason: from getter */
    public final boolean getIsMyAvatarField() {
        return this.isMyAvatarField;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo
    protected void onTexturesUpdate(SLTextureEntry textureEntry) {
        if (textureEntry == null) {
            return;
        }
        AvatarVisualState avatarVisualState = this.avatarVisualState;
        if (avatarVisualState == null) {
            Intrinsics.throwUninitializedPropertyAccessException("avatarVisualState");
            avatarVisualState = null;
        }
        avatarVisualState.ApplyTextures(textureEntry, false);
    }
}
