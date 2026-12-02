package com.lumiyaviewer.lumiya.voice.common.model;

import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VoiceLoginInfo.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B3\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0001\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0001\u0010\u0006\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0001\u0010\u0007\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\bJ\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0012\u001a\u00020\u0013H\u0016J\u0006\u0010\u0014\u001a\u00020\u0010R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\fR\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\f¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceLoginInfo;", "", "agentUUID", "Ljava/util/UUID;", "voiceServerType", "", "provisionCapURL", "signalingCapURL", "(Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getAgentUUID", "()Ljava/util/UUID;", "getProvisionCapURL", "()Ljava/lang/String;", "getSignalingCapURL", "getVoiceServerType", "equals", "", "other", "hashCode", "", "isWebRTC", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VoiceLoginInfo {
    private final UUID agentUUID;
    private final String provisionCapURL;
    private final String signalingCapURL;
    private final String voiceServerType;

    public VoiceLoginInfo(@Nonnull UUID agentUUID, @Nullable String voiceServerType, @Nullable String provisionCapURL, @Nullable String signalingCapURL) {
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        this.agentUUID = agentUUID;
        this.voiceServerType = voiceServerType;
        this.provisionCapURL = provisionCapURL;
        this.signalingCapURL = signalingCapURL;
    }

    public final UUID getAgentUUID() {
        return this.agentUUID;
    }

    public final String getVoiceServerType() {
        return this.voiceServerType;
    }

    public final String getProvisionCapURL() {
        return this.provisionCapURL;
    }

    public final String getSignalingCapURL() {
        return this.signalingCapURL;
    }

    public final boolean isWebRTC() {
        return Intrinsics.areEqual("webrtc", this.voiceServerType);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || !Intrinsics.areEqual(getClass(), other.getClass())) {
            return false;
        }
        if (!Intrinsics.areEqual(this.agentUUID, ((VoiceLoginInfo) other).agentUUID) || !Intrinsics.areEqual(this.voiceServerType, ((VoiceLoginInfo) other).voiceServerType) || !Intrinsics.areEqual(this.provisionCapURL, ((VoiceLoginInfo) other).provisionCapURL)) {
            return false;
        }
        return Intrinsics.areEqual(this.signalingCapURL, ((VoiceLoginInfo) other).signalingCapURL);
    }

    public int hashCode() {
        int result = this.agentUUID.hashCode();
        int i = result * 31;
        String str = this.voiceServerType;
        int result2 = i + (str != null ? str.hashCode() : 0);
        int result3 = result2 * 31;
        String str2 = this.provisionCapURL;
        int result4 = (result3 + (str2 != null ? str2.hashCode() : 0)) * 31;
        String str3 = this.signalingCapURL;
        return result4 + (str3 != null ? str3.hashCode() : 0);
    }
}
