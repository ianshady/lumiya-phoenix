package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: CurrentLocationInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 \n2\u00020\u0001:\u0001\nB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0004H&J\n\u0010\u0006\u001a\u0004\u0018\u00010\u0007H&J\n\u0010\b\u001a\u0004\u0018\u00010\tH&¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "", "()V", "inChatRangeUsers", "", "nearbyUsers", ParcelPropertiesFragment.PARCEL_DATA_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "parcelVoiceChannel", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class CurrentLocationInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final CurrentLocationInfo create(ParcelData parcelData, int i, int i2, VoiceChannelInfo voiceChannelInfo) {
        return INSTANCE.create(parcelData, i, i2, voiceChannelInfo);
    }

    /* JADX INFO: renamed from: inChatRangeUsers */
    public abstract int getInChatRangeUsers();

    /* JADX INFO: renamed from: nearbyUsers */
    public abstract int getNearbyUsers();

    /* JADX INFO: renamed from: parcelData */
    public abstract ParcelData getParcelDataValue();

    /* JADX INFO: renamed from: parcelVoiceChannel */
    public abstract VoiceChannelInfo getParcelVoiceChannel();

    /* JADX INFO: compiled from: CurrentLocationInfo.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J,\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0007¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", ParcelPropertiesFragment.PARCEL_DATA_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "nearbyUsers", "", "inChatRangeUsers", "voiceChannelInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final CurrentLocationInfo create(ParcelData parcelData, int nearbyUsers, int inChatRangeUsers, VoiceChannelInfo voiceChannelInfo) {
            return new AutoValue_CurrentLocationInfo(parcelData, nearbyUsers, inChatRangeUsers, voiceChannelInfo);
        }
    }
}
