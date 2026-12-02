package com.lumiyaviewer.lumiya.voice.webrtc;

import androidx.core.app.NotificationCompat;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceChannelStatus;
import kotlin.Metadata;

/* JADX INFO: compiled from: WebRTCVoiceClient.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0018\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH&¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClientListener;", "", "onVoiceChannelStatus", "", NotificationCompat.CATEGORY_STATUS, "Lcom/lumiyaviewer/lumiya/voice/common/messages/VoiceChannelStatus;", "onVoiceLoggedIn", "client", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient;", "loggedIn", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface WebRTCVoiceClientListener {
    void onVoiceChannelStatus(VoiceChannelStatus status);

    void onVoiceLoggedIn(WebRTCVoiceClient client, boolean loggedIn);
}
