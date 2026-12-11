package com.lumiyaviewer.lumiya.voice.common.model;

import android.net.Uri;
import android.os.Bundle;
import com.google.common.base.Objects;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VoiceChannelInfo.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u0000 \u001c2\u00020\u0001:\u0001\u001cB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007B!\b\u0016\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u000b¢\u0006\u0002\u0010\rJ\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014J\u0013\u0010\u0015\u001a\u00020\u000b2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\n\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0007J\b\u0010\u0019\u001a\u00020\u001aH\u0016J\u0006\u0010\u001b\u001a\u00020\u0006R\u0011\u0010\f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000eR\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000eR\u0013\u0010\b\u001a\u0004\u0018\u00010\t¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "", "uri", "Landroid/net/Uri;", "(Landroid/net/Uri;)V", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "voiceChannelURI", "", "isSpatial", "", "isConference", "(Ljava/lang/String;ZZ)V", "()Z", "getVoiceChannelURI", "()Ljava/lang/String;", "appendToUri", "", "builder", "Landroid/net/Uri$Builder;", "equals", "other", "getAgentUUID", "Ljava/util/UUID;", "hashCode", "", "toBundle", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VoiceChannelInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final boolean isConference;
    private final boolean isSpatial;
    private final String voiceChannelURI;
    /* Build 7.9 (voice parity audit rank 2): the parcel local ID for
       spatial parcel channels, carried as data -- never parsed back
       out of the channel URI. WebRTCVoiceClient.connectChannel hands
       it to the connection, which puts it in the ProvisionVoiceAccount
       body as parcel_local_id, the way the reference viewer's parcel
       sessions do (llvoicewebrtc.cpp startParcelSession /
       sendSdpOffer). It is transport data for the provision request,
       not channel identity, so equals/hashCode/toBundle are unchanged:
       two infos naming the same channel URI are the same channel.
       Null for estate, user and group channels. */
    private final Integer parcelLocalId;

    @JvmStatic
    public static final VoiceChannelInfo forEstate() {
        return INSTANCE.forEstate();
    }

    @JvmStatic
    public static final VoiceChannelInfo forParcel(@Nonnull UUID uuid, int i) {
        return INSTANCE.forParcel(uuid, i);
    }

    @JvmStatic
    public static final VoiceChannelInfo forUser(@Nonnull UUID uuid) {
        return INSTANCE.forUser(uuid);
    }

    /* JADX INFO: renamed from: isConference, reason: from getter */
    public final boolean getIsConference() {
        return this.isConference;
    }

    /* JADX INFO: renamed from: isSpatial, reason: from getter */
    public final boolean getIsSpatial() {
        return this.isSpatial;
    }

    public final String getVoiceChannelURI() {
        return this.voiceChannelURI;
    }

    /* Build 7.9: see the field comment. Null unless built by forParcel. */
    @Nullable
    public final Integer getParcelLocalId() {
        return this.parcelLocalId;
    }

    public VoiceChannelInfo(Uri uri) {
        Intrinsics.checkNotNullParameter(uri, "uri");
        this.voiceChannelURI = uri.getQueryParameter("voiceChannelURI");
        this.isSpatial = Objects.equal(uri.getQueryParameter("isSpatial"), "true");
        this.isConference = Objects.equal(uri.getQueryParameter("isConference"), "true");
        this.parcelLocalId = null;
    }

    public VoiceChannelInfo(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        this.voiceChannelURI = bundle.getString("voiceChannelURI");
        this.isSpatial = bundle.getBoolean("isSpatial");
        this.isConference = bundle.getBoolean("isConference");
        this.parcelLocalId = null;
    }

    public VoiceChannelInfo(String voiceChannelURI, boolean isSpatial, boolean isConference) {
        this.voiceChannelURI = voiceChannelURI;
        this.isSpatial = isSpatial;
        this.isConference = isConference;
        this.parcelLocalId = null;
    }

    public VoiceChannelInfo(String voiceChannelURI, boolean isSpatial, boolean isConference, @Nullable Integer parcelLocalId) {
        this.voiceChannelURI = voiceChannelURI;
        this.isSpatial = isSpatial;
        this.isConference = isConference;
        this.parcelLocalId = parcelLocalId;
    }

    @Nullable
    public final UUID getAgentUUID() {
        if (this.voiceChannelURI == null || this.isSpatial) {
            return null;
        }
        try {
            return UUID.fromString(this.voiceChannelURI);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public final void appendToUri(Uri.Builder builder) {
        Intrinsics.checkNotNullParameter(builder, "builder");
        builder.appendQueryParameter("voiceChannelURI", this.voiceChannelURI);
        builder.appendQueryParameter("isSpatial", this.isSpatial ? "true" : "false");
        builder.appendQueryParameter("isConference", this.isConference ? "true" : "false");
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || !Intrinsics.areEqual(getClass(), other.getClass())) {
            return false;
        }
        if (this.isSpatial != ((VoiceChannelInfo) other).isSpatial || this.isConference != ((VoiceChannelInfo) other).isConference) {
            return false;
        }
        if (this.voiceChannelURI != null) {
            return Intrinsics.areEqual(this.voiceChannelURI, ((VoiceChannelInfo) other).voiceChannelURI);
        }
        if (((VoiceChannelInfo) other).voiceChannelURI == null) {
            return true;
        }
        return false;
    }

    public int hashCode() {
        String str = this.voiceChannelURI;
        return ((((str != null ? str.hashCode() : 0) * 31) + (this.isSpatial ? 1 : 0)) * 31) + (this.isConference ? 1 : 0);
    }

    public final Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putString("voiceChannelURI", this.voiceChannelURI);
        $this$toBundle_u24lambda_u240.putBoolean("isSpatial", this.isSpatial);
        $this$toBundle_u24lambda_u240.putBoolean("isConference", this.isConference);
        return $this$toBundle_u24lambda_u240;
    }

    /* JADX INFO: compiled from: VoiceChannelInfo.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007J\u001a\u0010\u0005\u001a\u00020\u00042\b\b\u0001\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0007J\u0012\u0010\n\u001a\u00020\u00042\b\b\u0001\u0010\u000b\u001a\u00020\u0007H\u0007¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo$Companion;", "", "()V", "forEstate", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "forParcel", "regionUUID", "Ljava/util/UUID;", "parcelLocalId", "", "forUser", "agentUUID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final VoiceChannelInfo forParcel(@Nonnull UUID regionUUID, int parcelLocalId) {
            Intrinsics.checkNotNullParameter(regionUUID, "regionUUID");
            return new VoiceChannelInfo(new StringBuilder().append(regionUUID).append('-').append(parcelLocalId).toString(), true, true, Integer.valueOf(parcelLocalId));
        }

        @JvmStatic
        public final VoiceChannelInfo forUser(@Nonnull UUID agentUUID) {
            Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
            return new VoiceChannelInfo(agentUUID.toString(), false, false);
        }

        @JvmStatic
        public final VoiceChannelInfo forEstate() {
            return new VoiceChannelInfo("Estate", true, true);
        }
    }
}
