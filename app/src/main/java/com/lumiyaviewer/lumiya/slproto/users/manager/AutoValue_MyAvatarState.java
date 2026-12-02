package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import kotlin.Metadata;

/* JADX INFO: compiled from: AutoValue_MyAvatarState.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0000\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0002\u0010\bJ\u0013\u0010\t\u001a\u00020\u00032\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0096\u0002J\b\u0010\f\u001a\u00020\u0003H\u0016J\b\u0010\r\u001a\u00020\u0005H\u0016J\b\u0010\u000e\u001a\u00020\u0003H\u0016J\b\u0010\u000f\u001a\u00020\u0003H\u0016J\b\u0010\u0010\u001a\u00020\u0005H\u0016J\b\u0010\u0011\u001a\u00020\u0012H\u0016R\u000e\u0010\u0007\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_MyAvatarState;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "isSittingValue", "", "sittingOnValue", "", "isFlyingValue", "hasHUDsValue", "(ZIZZ)V", "equals", "other", "", "hasHUDs", "hashCode", "isFlying", "isSitting", "sittingOn", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_MyAvatarState extends MyAvatarState {

    /* JADX INFO: renamed from: hasHUDsValue, reason: from kotlin metadata and from toString */
    private final boolean hasHUDs;

    /* JADX INFO: renamed from: isFlyingValue, reason: from kotlin metadata and from toString */
    private final boolean isFlying;
    private final boolean isSittingValue;

    /* JADX INFO: renamed from: sittingOnValue, reason: from kotlin metadata and from toString */
    private final int sittingOn;

    public AutoValue_MyAvatarState(boolean isSittingValue, int sittingOnValue, boolean isFlyingValue, boolean hasHUDsValue) {
        this.isSittingValue = isSittingValue;
        this.sittingOn = sittingOnValue;
        this.isFlying = isFlyingValue;
        this.hasHUDs = hasHUDsValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState
    /* JADX INFO: renamed from: hasHUDs, reason: from getter */
    public boolean getHasHUDs() {
        return this.hasHUDs;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState
    /* JADX INFO: renamed from: isFlying, reason: from getter */
    public boolean getIsFlying() {
        return this.isFlying;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState
    /* JADX INFO: renamed from: isSitting, reason: from getter */
    public boolean getIsSittingValue() {
        return this.isSittingValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState
    /* JADX INFO: renamed from: sittingOn, reason: from getter */
    public int getSittingOn() {
        return this.sittingOn;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof MyAvatarState) {
            return this.isSittingValue == ((MyAvatarState) other).getIsSittingValue() && this.sittingOn == ((MyAvatarState) other).getSittingOn() && this.isFlying == ((MyAvatarState) other).getIsFlying() && this.hasHUDs == ((MyAvatarState) other).getHasHUDs();
        }
        return false;
    }

    public int hashCode() {
        int result = this.isSittingValue ? 1231 : 1237;
        return (AutoValue_DrawableTextureParams.HASH_SEED * (((((result ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.sittingOn) * AutoValue_DrawableTextureParams.HASH_SEED) ^ (this.isFlying ? 1231 : 1237))) ^ (this.hasHUDs ? 1231 : 1237);
    }

    public String toString() {
        return "MyAvatarState{isSitting=" + this.isSittingValue + ", sittingOn=" + this.sittingOn + ", isFlying=" + this.isFlying + ", hasHUDs=" + this.hasHUDs + '}';
    }
}
