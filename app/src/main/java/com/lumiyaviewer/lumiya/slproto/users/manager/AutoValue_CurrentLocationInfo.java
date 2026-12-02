package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_CurrentLocationInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B)\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u0013\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0096\u0002J\b\u0010\u000e\u001a\u00020\u0005H\u0016J\b\u0010\u000f\u001a\u00020\u0005H\u0016J\b\u0010\u0010\u001a\u00020\u0005H\u0016J\n\u0010\u0011\u001a\u0004\u0018\u00010\u0003H\u0016J\n\u0010\u0012\u001a\u0004\u0018\u00010\bH\u0016J\b\u0010\u0013\u001a\u00020\u0014H\u0016R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_CurrentLocationInfo;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "parcelDataValue", "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "nearbyUsersValue", "", "inChatRangeUsersValue", "parcelVoiceChannelValue", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;IILcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;)V", "equals", "", "other", "", "hashCode", "inChatRangeUsers", "nearbyUsers", ParcelPropertiesFragment.PARCEL_DATA_KEY, "parcelVoiceChannel", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_CurrentLocationInfo extends CurrentLocationInfo {

    /* JADX INFO: renamed from: inChatRangeUsersValue, reason: from kotlin metadata and from toString */
    private final int inChatRangeUsers;

    /* JADX INFO: renamed from: nearbyUsersValue, reason: from kotlin metadata and from toString */
    private final int nearbyUsers;
    private final ParcelData parcelDataValue;

    /* JADX INFO: renamed from: parcelVoiceChannelValue, reason: from kotlin metadata and from toString */
    private final VoiceChannelInfo parcelVoiceChannel;

    public AutoValue_CurrentLocationInfo(ParcelData parcelDataValue, int nearbyUsersValue, int inChatRangeUsersValue, VoiceChannelInfo parcelVoiceChannelValue) {
        this.parcelDataValue = parcelDataValue;
        this.nearbyUsers = nearbyUsersValue;
        this.inChatRangeUsers = inChatRangeUsersValue;
        this.parcelVoiceChannel = parcelVoiceChannelValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo
    /* JADX INFO: renamed from: inChatRangeUsers, reason: from getter */
    public int getInChatRangeUsers() {
        return this.inChatRangeUsers;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo
    /* JADX INFO: renamed from: nearbyUsers, reason: from getter */
    public int getNearbyUsers() {
        return this.nearbyUsers;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo
    /* JADX INFO: renamed from: parcelData, reason: from getter */
    public ParcelData getParcelDataValue() {
        return this.parcelDataValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo
    /* JADX INFO: renamed from: parcelVoiceChannel, reason: from getter */
    public VoiceChannelInfo getParcelVoiceChannel() {
        return this.parcelVoiceChannel;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof CurrentLocationInfo) {
            return Intrinsics.areEqual(this.parcelDataValue, ((CurrentLocationInfo) other).getParcelDataValue()) && this.nearbyUsers == ((CurrentLocationInfo) other).getNearbyUsers() && this.inChatRangeUsers == ((CurrentLocationInfo) other).getInChatRangeUsers() && Intrinsics.areEqual(this.parcelVoiceChannel, ((CurrentLocationInfo) other).getParcelVoiceChannel());
        }
        return false;
    }

    public int hashCode() {
        ParcelData parcelData = this.parcelDataValue;
        int result = parcelData != null ? parcelData.hashCode() : 0;
        int i = AutoValue_DrawableTextureParams.HASH_SEED * (((((result ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.nearbyUsers) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.inChatRangeUsers);
        VoiceChannelInfo voiceChannelInfo = this.parcelVoiceChannel;
        int result2 = i ^ (voiceChannelInfo != null ? voiceChannelInfo.hashCode() : 0);
        return result2;
    }

    public String toString() {
        return "CurrentLocationInfo{parcelData=" + this.parcelDataValue + ", nearbyUsers=" + this.nearbyUsers + ", inChatRangeUsers=" + this.inChatRangeUsers + ", parcelVoiceChannel=" + this.parcelVoiceChannel + '}';
    }
}
