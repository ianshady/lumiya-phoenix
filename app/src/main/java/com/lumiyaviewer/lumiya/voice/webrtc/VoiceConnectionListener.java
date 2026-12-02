package com.lumiyaviewer.lumiya.voice.webrtc;

import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: WebRTCVoiceConnection.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0018\u0010\b\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J(\u0010\t\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH&J\u0018\u0010\u000e\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u000f\u001a\u00020\u0010H&¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionListener;", "", "onParticipantJoined", "", "connection", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection;", "participantId", "Ljava/util/UUID;", "onParticipantLeft", "onParticipantSpeaking", "isSpeaking", "", "energy", "", "onStateChanged", "state", "Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionState;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface VoiceConnectionListener {
    void onParticipantJoined(WebRTCVoiceConnection connection, UUID participantId);

    void onParticipantLeft(WebRTCVoiceConnection connection, UUID participantId);

    void onParticipantSpeaking(WebRTCVoiceConnection connection, UUID participantId, boolean isSpeaking, float energy);

    void onStateChanged(WebRTCVoiceConnection connection, VoiceConnectionState state);
}
