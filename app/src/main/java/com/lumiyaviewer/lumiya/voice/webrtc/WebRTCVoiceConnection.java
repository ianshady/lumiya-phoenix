package com.lumiyaviewer.lumiya.voice.webrtc;

import android.os.Handler;
import android.os.Looper;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBoolean;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DPosition;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.AudioTrack;
import org.webrtc.DataChannel;
import org.webrtc.IceCandidate;
import org.webrtc.MediaConstraints;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.RtpReceiver;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;

/* JADX INFO: compiled from: WebRTCVoiceConnection.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000\u008c\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0007\n\u0000*\u0004\u0017!'*\u0018\u00002\u00020\u0001BU\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0007\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u0010¢\u0006\u0002\u0010\u0011J\b\u00106\u001a\u000207H\u0002J\u0006\u00108\u001a\u000207J\u0006\u00109\u001a\u000207J\u0010\u0010:\u001a\u0002072\u0006\u0010;\u001a\u00020\u0007H\u0002J\u0012\u0010<\u001a\u0002072\b\u0010=\u001a\u0004\u0018\u00010>H\u0002J\u0010\u0010?\u001a\u0002072\u0006\u0010;\u001a\u00020\u0007H\u0002J\b\u0010@\u001a\u000207H\u0002J\u0006\u0010A\u001a\u000207J\u0016\u0010B\u001a\u0002072\u0006\u0010C\u001a\u00020D2\u0006\u0010E\u001a\u00020\u000eJ\u000e\u0010F\u001a\u0002072\u0006\u0010G\u001a\u00020HJ\u0010\u0010I\u001a\u0002072\u0006\u0010J\u001a\u00020\u0007H\u0002J\u0016\u0010K\u001a\u0002072\u0006\u0010C\u001a\u00020D2\u0006\u0010L\u001a\u00020MR\u0010\u0010\t\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\n\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0018R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u001aR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0015\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\n\n\u0002\u0010\u001d\u001a\u0004\b\u001b\u0010\u001cR\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u00020!X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\"R\u0014\u0010#\u001a\b\u0012\u0004\u0012\u00020%0$X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010&\u001a\u00020'X\u0082\u0004¢\u0006\u0004\n\u0002\u0010(R\u0010\u0010)\u001a\u00020*X\u0082\u0004¢\u0006\u0004\n\u0002\u0010+R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R$\u0010.\u001a\u00020-2\u0006\u0010,\u001a\u00020-@BX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b/\u00100\"\u0004\b1\u00102R\"\u00104\u001a\u0004\u0018\u00010\u00072\b\u00103\u001a\u0004\u0018\u00010\u0007@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b5\u0010\u0013¨\u0006N"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection;", "", "factory", "Lorg/webrtc/PeerConnectionFactory;", "localAudioTrack", "Lorg/webrtc/AudioTrack;", "provisionCapURL", "", "signalingCapURL", "channelCredentials", "channelType", "parcelLocalId", "", "isSpatial", "", "listener", "Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionListener;", "(Lorg/webrtc/PeerConnectionFactory;Lorg/webrtc/AudioTrack;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;ZLcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionListener;)V", "getChannelType", "()Ljava/lang/String;", "dataChannel", "Lorg/webrtc/DataChannel;", "dataChannelObserver", "com/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$dataChannelObserver$1", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$dataChannelObserver$1;", "iceGatheringComplete", "()Z", "getParcelLocalId", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "peerConnection", "Lorg/webrtc/PeerConnection;", "peerConnectionObserver", "com/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$peerConnectionObserver$1", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$peerConnectionObserver$1;", "pendingIceCandidates", "Ljava/util/concurrent/CopyOnWriteArrayList;", "Lorg/webrtc/IceCandidate;", "sdpAnswerObserver", "com/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$sdpAnswerObserver$1", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$sdpAnswerObserver$1;", "sdpOfferObserver", "com/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$sdpOfferObserver$1", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection$sdpOfferObserver$1;", VrSettingsProviderContract.SETTING_VALUE_KEY, "Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionState;", "state", "getState", "()Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionState;", "setState", "(Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionState;)V", "<set-?>", "viewerSession", "getViewerSession", "checkReadyState", "", "connect", "disconnect", "onDataChannelMessage", "json", "onProvisionResult", "result", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "sendDataChannelMessage", "sendIceCandidatesToServer", "sendJoin", "sendMuteUser", "agentId", "Ljava/util/UUID;", "muted", "sendPositionUpdate", "position", "Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DPosition;", "sendSdpOfferToServer", "sdp", "sendUserVolume", "gain", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WebRTCVoiceConnection {
    private final String channelCredentials;
    private final String channelType;
    /* BUILD 9.162: the multiagent channel id (channel_uri from
       ChatSessionRequest voice_credentials / the voice
       invitation). Firestorm's adhoc provision body carries it
       as "channel" beside "credentials" with channel_type
       "multiagent" (llvoicewebrtc.cpp
       LLVoiceWebRTCAdHocConnection::requestVoiceConnection);
       Phoenix sent channel_type "adhoc" + "channel_credentials"
       and no channel at all, so no IM/group call could ever
       land in the peer's channel. Null for spatial. */
    private String channelId9162;
    private DataChannel dataChannel;
    private final DataChannel.Observer dataChannelObserver;
    private DataChannel serverDataChannel;
    private final DataChannel.Observer serverDataChannelObserver;
    /* Build 8.7-diag (voice round 3): the bounded wait for a
       server-delivered data channel. The reference waits in
       VOICE_STATE_WAIT_FOR_DATA_CHANNEL indefinitely -- it has no
       fallback, because its library always delivers. Phoenix
       keeps a local in-band channel as the carrier of last
       resort; if no adopted channel is open within this window of
       the wait beginning (answer applied / ICE connected), the
       join proceeds on the local channel, staged as a fallback
       event. 10 s is ~20x the observed answer->DC-open latency
       (~0.45 s in the 8.5 device sessions) while not leaving the
       user voiceless for a whole conversation if delivery never
       comes.
       Build 8.8-diag (voice round 4): log _43 falsified the
       wait's premise on device. Delivery is not on a server
       timer: in all four staged 8.7 sessions it followed the
       self-channel join by 50-57 ms, while the fallback fired
       at exactly window-start + 10.000 s -- the 10 s is
       Phoenix's own window, and the join it released is what
       prods the server to deliver (8.5's six sessions, whose
       joins rode a negotiated channel the server never reads,
       got no delivery at all, ever). The timer therefore no
       longer gates anything in 8.8: readiness completes on the
       local channel as soon as ICE + it are up, and the timer
       survives only as the no-delivery STAGING marker -- if it
       expires with no adopted channel open, the event is staged
       (same line format) and the session rides the local
       channel. DATA_CHANNEL_FALLBACK_MS keeps its name and
       value for that marker. */
    public static final long DATA_CHANNEL_FALLBACK_MS = 10000L;
    private boolean dataChannelFallbackArmed;
    private boolean dataChannelFallbackFired;
    /* Build 8.8-diag (voice round 4): the last position this
       connection sent, cached so adoption can re-send it on the
       delivered channel (see onServerDataChannelOpen). */
    private Voice3DPosition lastPositionUpdate;
    private Handler dataChannelFallbackHandler;
    private final Runnable dataChannelFallbackRunnable = new Runnable() {
        @Override
        public void run() {
            WebRTCVoiceConnection.this.onDataChannelFallbackTimeout();
        }
    };
    private final PeerConnectionFactory factory;
    private boolean iceGatheringComplete;
    private final boolean isSpatial;
    private final VoiceConnectionListener listener;
    private final AudioTrack localAudioTrack;
    private final Integer parcelLocalId;
    private PeerConnection peerConnection;
    private final PeerConnection.Observer peerConnectionObserver;
    private final CopyOnWriteArrayList<IceCandidate> pendingIceCandidates;
    private final String provisionCapURL;
    private final SdpObserver sdpAnswerObserver;
    private final SdpObserver sdpOfferObserver;
    private final String signalingCapURL;
    private volatile VoiceConnectionState state;
    private volatile String viewerSession;

    /* JADX WARN: Type inference failed for: r0v6, types: [com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$peerConnectionObserver$1] */
    /* JADX WARN: Type inference failed for: r0v7, types: [com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$dataChannelObserver$1] */
    /* JADX WARN: Type inference failed for: r0v8, types: [com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$sdpOfferObserver$1] */
    /* JADX WARN: Type inference failed for: r0v9, types: [com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$sdpAnswerObserver$1] */
    public WebRTCVoiceConnection(PeerConnectionFactory factory, AudioTrack localAudioTrack, String provisionCapURL, String signalingCapURL, String channelCredentials, String channelType, Integer parcelLocalId, boolean isSpatial, VoiceConnectionListener listener) {
        Intrinsics.checkNotNullParameter(factory, "factory");
        Intrinsics.checkNotNullParameter(provisionCapURL, "provisionCapURL");
        Intrinsics.checkNotNullParameter(channelType, "channelType");
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.factory = factory;
        this.localAudioTrack = localAudioTrack;
        this.provisionCapURL = provisionCapURL;
        this.signalingCapURL = signalingCapURL;
        this.channelCredentials = channelCredentials;
        this.channelType = channelType;
        this.parcelLocalId = parcelLocalId;
        this.isSpatial = isSpatial;
        this.listener = listener;
        this.state = VoiceConnectionState.IDLE;
        this.pendingIceCandidates = new CopyOnWriteArrayList<>();
        this.peerConnectionObserver = new PeerConnection.Observer() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$peerConnectionObserver$1

            /* JADX INFO: compiled from: WebRTCVoiceConnection.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[PeerConnection.IceConnectionState.values().length];
                    try {
                        iArr[PeerConnection.IceConnectionState.CONNECTED.ordinal()] = 1;
                    } catch (NoSuchFieldError e) {
                    }
                    try {
                        iArr[PeerConnection.IceConnectionState.COMPLETED.ordinal()] = 2;
                    } catch (NoSuchFieldError e2) {
                    }
                    try {
                        iArr[PeerConnection.IceConnectionState.FAILED.ordinal()] = 3;
                    } catch (NoSuchFieldError e3) {
                    }
                    try {
                        iArr[PeerConnection.IceConnectionState.DISCONNECTED.ordinal()] = 4;
                    } catch (NoSuchFieldError e4) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onSignalingChange(PeerConnection.SignalingState newState) {
                // Build 7.9-diag (M7): signaling state transition.
                Debug.Printf("WebRTCVoice: signaling state: %s", newState);
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceConnectionChange(PeerConnection.IceConnectionState newState) {
                // Build 7.9-diag (M7): ICE connection state transition.
                Debug.Printf("WebRTCVoice: ICE connection state: %s", newState);
                switch (newState == null ? -1 : WhenMappings.$EnumSwitchMapping$0[newState.ordinal()]) {
                    case 1:
                    case 2:
                        if (WebRTCVoiceConnection.this.getState() == VoiceConnectionState.WAITING_FOR_DATA_CHANNEL || WebRTCVoiceConnection.this.getState() == VoiceConnectionState.SETTING_ANSWER) {
                            // Build 8.7-diag: ICE is up inside the
                            // wait -- the fallback window runs from
                            // here at the latest.
                            WebRTCVoiceConnection.this.armDataChannelFallback();
                            WebRTCVoiceConnection.this.checkReadyState();
                        }
                        break;
                    case 3:
                        WebRTCVoiceConnection.this.setState(VoiceConnectionState.ERROR);
                        break;
                    case 4:
                        if (WebRTCVoiceConnection.this.getState() == VoiceConnectionState.CONNECTED) {
                            WebRTCVoiceConnection.this.setState(VoiceConnectionState.ERROR);
                        }
                        break;
                }
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceConnectionReceivingChange(boolean receiving) {
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceGatheringChange(PeerConnection.IceGatheringState newState) {
                if (newState == PeerConnection.IceGatheringState.COMPLETE) {
                    // Build 7.9-diag (M5): final local candidate census.
                    WebRTCVoiceConnection.this.iceGatheringComplete = true;
                    WebRTCVoiceConnection.this.sendIceCandidatesToServer();
                }
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceCandidate(IceCandidate candidate) {
                if (candidate == null) {
                    return;
                }
                // Build 7.9-diag (M5): local candidate, typed.
                WebRTCVoiceConnection.this.pendingIceCandidates.add(candidate);
                if (WebRTCVoiceConnection.this.getViewerSession() != null) {
                    WebRTCVoiceConnection.this.sendIceCandidatesToServer();
                }
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceCandidatesRemoved(IceCandidate[] candidates) {
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onAddStream(MediaStream stream) {
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onRemoveStream(MediaStream stream) {
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onDataChannel(DataChannel channel) {
                // Build 8.5-diag: the reference's data channel is
                // DELIVERED by the llwebrtc library (the
                // OnDataChannelReady callback, llvoicewebrtc.cpp
                // :3672) and adopted by the connection; the
                // pre-8.5 body was an empty stub, so a
                // server-delivered channel was ignored and the
                // join went out on the locally created channel.
                WebRTCVoiceConnection.this.adoptServerDataChannel(channel);
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onRenegotiationNeeded() {
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onAddTrack(RtpReceiver receiver, MediaStream[] streams) {
                // Build 7.9-diag (M9): a remote track arrived. The
                // pre-7.9-diag body was an empty stub; staging only.
                org.webrtc.MediaStreamTrack track = receiver != null ? receiver.track() : null;
            }
        };
        this.dataChannelObserver = new DataChannel.Observer() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$dataChannelObserver$1
            @Override // org.webrtc.DataChannel.Observer
            public void onBufferedAmountChange(long previousAmount) {
            }

            @Override // org.webrtc.DataChannel.Observer
            public void onStateChange() {
                // Build 7.9-diag (M7): data channel state transition.
                DataChannel dc = WebRTCVoiceConnection.this.dataChannel;
                if (dc == null) {
                    return;
                }
                Debug.Printf("WebRTCVoice: data channel state: %s", dc.state());
                if (dc.state() == DataChannel.State.OPEN) {
                    WebRTCVoiceConnection.this.checkReadyState();
                }
            }

            @Override // org.webrtc.DataChannel.Observer
            public void onMessage(DataChannel.Buffer buffer) {
                if (buffer == null) {
                    return;
                }
                byte[] data = new byte[buffer.data.remaining()];
                buffer.data.get(data);
                Charset UTF_8 = StandardCharsets.UTF_8;
                Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
                String json = new String(data, UTF_8);
                WebRTCVoiceConnection.this.onDataChannelMessage(json);
            }
        };
        this.serverDataChannelObserver = new DataChannel.Observer() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$serverDataChannelObserver$1
            @Override // org.webrtc.DataChannel.Observer
            public void onBufferedAmountChange(long previousAmount) {
            }

            @Override // org.webrtc.DataChannel.Observer
            public void onStateChange() {
                // Build 8.5-diag (M7): adopted (server-delivered)
                // data channel state transition.
                DataChannel dc = WebRTCVoiceConnection.this.serverDataChannel;
                if (dc == null) {
                    return;
                }
                Debug.Printf("WebRTCVoice: server data channel state: %s", dc.state());
                if (dc.state() == DataChannel.State.OPEN) {
                    WebRTCVoiceConnection.this.onServerDataChannelOpen();
                }
            }

            @Override // org.webrtc.DataChannel.Observer
            public void onMessage(DataChannel.Buffer buffer) {
                if (buffer == null) {
                    return;
                }
                byte[] data = new byte[buffer.data.remaining()];
                buffer.data.get(data);
                Charset UTF_8 = StandardCharsets.UTF_8;
                Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
                String json = new String(data, UTF_8);
                WebRTCVoiceConnection.this.onDataChannelMessage(json);
            }
        };
        this.sdpOfferObserver = new SdpObserver() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$sdpOfferObserver$1
            @Override // org.webrtc.SdpObserver
            public void onCreateSuccess(final SessionDescription sdp) {
                PeerConnection peerConnection;
                if (sdp != null && (peerConnection = WebRTCVoiceConnection.this.peerConnection) != null) {
                    final WebRTCVoiceConnection webRTCVoiceConnection = WebRTCVoiceConnection.this;
                    peerConnection.setLocalDescription(new SdpObserver() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$sdpOfferObserver$1$onCreateSuccess$1
                        @Override // org.webrtc.SdpObserver
                        public void onCreateSuccess(SessionDescription p0) {
                        }

                        @Override // org.webrtc.SdpObserver
                        public void onSetSuccess() {
                            WebRTCVoiceConnection webRTCVoiceConnection2 = webRTCVoiceConnection;
                            String description = sdp.description;
                            Intrinsics.checkNotNullExpressionValue(description, "description");
                            webRTCVoiceConnection2.sendSdpOfferToServer(description);
                        }

                        @Override // org.webrtc.SdpObserver
                        public void onCreateFailure(String error) {
                        }

                        @Override // org.webrtc.SdpObserver
                        public void onSetFailure(String error) {
                            Debug.Printf("WebRTCVoice: failed to set local description: %s", error);
                            webRTCVoiceConnection.setState(VoiceConnectionState.ERROR);
                        }
                    }, sdp);
                }
            }

            @Override // org.webrtc.SdpObserver
            public void onSetSuccess() {
            }

            @Override // org.webrtc.SdpObserver
            public void onCreateFailure(String error) {
                Debug.Printf("WebRTCVoice: failed to create offer: %s", error);
                WebRTCVoiceConnection.this.setState(VoiceConnectionState.ERROR);
            }

            @Override // org.webrtc.SdpObserver
            public void onSetFailure(String error) {
            }
        };
        this.sdpAnswerObserver = new SdpObserver() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$sdpAnswerObserver$1
            @Override // org.webrtc.SdpObserver
            public void onCreateSuccess(SessionDescription sdp) {
            }

            @Override // org.webrtc.SdpObserver
            public void onSetSuccess() {
                Debug.Printf("WebRTCVoice: remote description set successfully", new Object[0]);
                WebRTCVoiceConnection.this.setState(VoiceConnectionState.WAITING_FOR_DATA_CHANNEL);
                // Build 8.7-diag: the wait for a delivered channel
                // begins -- start the fallback window.
                WebRTCVoiceConnection.this.armDataChannelFallback();
                if (!WebRTCVoiceConnection.this.pendingIceCandidates.isEmpty()) {
                    WebRTCVoiceConnection.this.sendIceCandidatesToServer();
                }
                WebRTCVoiceConnection.this.checkReadyState();
            }

            @Override // org.webrtc.SdpObserver
            public void onCreateFailure(String error) {
            }

            @Override // org.webrtc.SdpObserver
            public void onSetFailure(String error) {
                Debug.Printf("WebRTCVoice: failed to set remote description: %s", error);
                WebRTCVoiceConnection.this.setState(VoiceConnectionState.ERROR);
            }
        };
    }

    public final String getChannelType() {
        return this.channelType;
    }

    public final Integer getParcelLocalId() {
        return this.parcelLocalId;
    }

    /* JADX INFO: renamed from: isSpatial, reason: from getter */
    public final boolean getIsSpatial() {
        return this.isSpatial;
    }

    public final VoiceConnectionState getState() {
        return this.state;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setState(VoiceConnectionState value) {
        // Build 7.9-diag (M7): connection state transition.
        this.state = value;
        this.listener.onStateChanged(this, value);
    }

    public final String getViewerSession() {
        return this.viewerSession;
    }

    /* Build 7.9 (voice parity audit rank 3): the reference populates
       the RTCConfiguration with the grid's STUN servers
       (llvoicewebrtc.cpp getConnectionOptions): stun:stun<i>.<grid>
       .secondlife.io:3478 for i = 1..num_servers, num_servers = 2,
       or 3 on the main grid ("agni"). The reference takes <grid> from
       LLGridManager::getGridLoginID() lowercased; Phoenix has no grid
       login ID, so the closest equivalent is used: the grid label of
       the simulator host in the provision cap URL (cap hosts are
       simNNNN.<grid>.lindenlab.com -- the same derivation SLCaps
       already applies to the login host). Anything unparseable falls
       back to "agni", Phoenix's home grid (SLCaps repairs unknown cap
       hosts onto .agni.lindenlab.com the same way). Before 7.9 the
       configuration carried an EMPTY server list, so no STUN binding
       requests were ever sent and host candidates behind NAT never
       gathered. */
    public static List<PeerConnection.IceServer> buildIceServers(String provisionCapURL) {
        String grid = "agni";
        try {
            String host = new URL(provisionCapURL).getHost();
            if (host != null) {
                String[] labels = host.split("\\.");
                for (int i = 1; i < labels.length; i++) {
                    if ("lindenlab".equals(labels[i]) && labels[i - 1].length() != 0) {
                        grid = labels[i - 1].toLowerCase();
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Debug.Printf("WebRTCVoice: could not derive grid from provision URL (%s); using agni STUN set", e.getMessage());
        }
        int numServers = "agni".equals(grid) ? 3 : 2;
        List<PeerConnection.IceServer> servers = new ArrayList<>();
        for (int i = 1; i <= numServers; i++) {
            servers.add(PeerConnection.IceServer.builder("stun:stun" + i + "." + grid + ".secondlife.io:3478").createIceServer());
        }
        return servers;
    }

    /* Build 8.7-diag (voice round 3 -- the offer shape): the
       parameters of the locally created data channel, factored out
       as a static builder (the buildProvisionBody pattern) so the
       rig can assert them. Pre-8.7 the channel was created
       negotiated=true with id=0 BEFORE createOffer, so the offer
       SDP declared the channel in-band via a=dcmap:0
       label="voice" -- terms the SL provision protocol never
       negotiates out-of-band (its body is {jsep, channel_type,
       voice_server_type, parcel_local_id} only), and the server
       neither delivered its own channel nor read Phoenix's in six
       device sessions (log _42: zero dcserver lines, joins on
       channel=self, zero server messages, zero inbound RTP; the
       reference's channel is DELIVERED via OnDataChannelReady and
       its client creates none). The channel object itself must
       still exist before the offer -- with no channel at offer
       time libwebrtc emits no m=application section at all, and
       per RFC 3264 the answer cannot add one, so the session
       would die at setRemoteDescription. What changes is the
       negotiation mode: negotiated=false makes the channel
       in-band (DCEP-opened), so the offer carries only the bare
       application section (a=sctp-port, a=max-message-size, NO
       dcmap) -- the wire contract the reference's delivery model
       assumes. The id must stay unset: libwebrtc requires it for
       negotiated channels only and rejects/ignores it otherwise.
       This local channel is now only the fallback carrier (see
       DATA_CHANNEL_FALLBACK_MS); the session's primary route is
       the server-delivered channel adopted in 8.5. */
    public static DataChannel.Init buildLocalChannelInit() {
        DataChannel.Init dcInit = new DataChannel.Init();
        dcInit.ordered = true;
        dcInit.negotiated = false;
        return dcInit;
    }

    /* Build 8.7-diag: the join-readiness route decision, factored
       out so the rig can assert the truth table. Ready when the
       adopted (server-delivered) channel is open -- the
       reference's route, which completes the moment delivery
       opens -- or, only after the no-delivery fallback has fired,
       when the local channel is open. Before the fallback the
       local channel opening alone does NOT complete readiness:
       that is the gate that gives the server its window to
       deliver, mirroring VOICE_STATE_WAIT_FOR_DATA_CHANNEL.
       Build 8.8-diag (voice round 4): log _43 showed the gate
       itself was the dead air -- delivery follows the
       self-channel join by ~50 ms (four of four sessions), so
       waiting for delivery before joining waits for the one
       event the join itself causes. Readiness is back to the
       pre-8.7 shape: either channel open completes it. The
       first join rides the local channel and prods delivery;
       adoption then re-runs the post-join sequence on the
       delivered channel (onServerDataChannelOpen). */
    public static boolean isRouteReady(boolean adoptedOpen, boolean selfOpen) {
        return adoptedOpen || selfOpen;
    }

    public final void connect() {
        PeerConnection peerConnection;
        if (this.state == VoiceConnectionState.IDLE || this.state == VoiceConnectionState.ERROR) {
            setState(VoiceConnectionState.CREATING_OFFER);
            PeerConnection.RTCConfiguration rtcConfig = new PeerConnection.RTCConfiguration(buildIceServers(this.provisionCapURL));
            rtcConfig.sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN;
            rtcConfig.continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY;
            this.peerConnection = this.factory.createPeerConnection(rtcConfig, this.peerConnectionObserver);
            if (this.peerConnection == null) {
                Debug.Printf("WebRTCVoice: failed to create PeerConnection", new Object[0]);
                setState(VoiceConnectionState.ERROR);
                return;
            }
            if (this.localAudioTrack != null && (peerConnection = this.peerConnection) != null) {
                peerConnection.addTrack(this.localAudioTrack, CollectionsKt.listOf("lumiya-voice"));
            }
            // Build 8.7-diag: the local channel is created IN-BAND
            // (see buildLocalChannelInit) -- the offer carries the
            // bare application section and no a=dcmap, leaving the
            // server room to deliver its own channel.
            DataChannel.Init dcInit = buildLocalChannelInit();
            PeerConnection peerConnection2 = this.peerConnection;
            this.dataChannel = peerConnection2 != null ? peerConnection2.createDataChannel("voice", dcInit) : null;
            DataChannel dataChannel = this.dataChannel;
            if (dataChannel != null) {
                dataChannel.registerObserver(this.dataChannelObserver);
            }
            MediaConstraints constraints = new MediaConstraints();
            constraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"));
            constraints.mandatory.add(new MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"));
            PeerConnection peerConnection3 = this.peerConnection;
            if (peerConnection3 != null) {
                peerConnection3.createOffer(this.sdpOfferObserver, constraints);
            }
        }
    }

    public final void disconnect() {
        setState(VoiceConnectionState.DISCONNECTING);
        DataChannel dataChannel = this.dataChannel;
        if (dataChannel != null) {
            dataChannel.unregisterObserver();
        }
        DataChannel dataChannel2 = this.dataChannel;
        if (dataChannel2 != null) {
            dataChannel2.close();
        }
        DataChannel dataChannel3 = this.dataChannel;
        if (dataChannel3 != null) {
            dataChannel3.dispose();
        }
        this.dataChannel = null;
        // Build 8.5-diag: tear down the adopted channel the same
        // way as the locally created one.
        DataChannel serverDataChannel = this.serverDataChannel;
        if (serverDataChannel != null) {
            serverDataChannel.unregisterObserver();
        }
        DataChannel serverDataChannel2 = this.serverDataChannel;
        if (serverDataChannel2 != null) {
            serverDataChannel2.close();
        }
        DataChannel serverDataChannel3 = this.serverDataChannel;
        if (serverDataChannel3 != null) {
            serverDataChannel3.dispose();
        }
        this.serverDataChannel = null;
        // Build 8.7-diag: cancel any pending fallback and reset
        // its flags for the next connection.
        cancelDataChannelFallback();
        this.dataChannelFallbackFired = false;
        // Build 8.8-diag: the cached position belongs to the
        // torn-down session; the next connection re-caches from
        // its own first position send.
        this.lastPositionUpdate = null;
        PeerConnection peerConnection = this.peerConnection;
        if (peerConnection != null) {
            peerConnection.close();
        }
        PeerConnection peerConnection2 = this.peerConnection;
        if (peerConnection2 != null) {
            peerConnection2.dispose();
        }
        this.peerConnection = null;
        this.pendingIceCandidates.clear();
        this.iceGatheringComplete = false;
        this.viewerSession = null;
        setState(VoiceConnectionState.IDLE);
    }

    /* Build 7.9 (voice parity audit rank 4): the reference's sendJoin
       sends the OBJECT form (llvoicewebrtc.cpp sendJoin):
       {"j":{"p":true}} on the primary connection and {"j":{}}
       otherwise, where "p" tells the voice server (and, relayed, the
       other participants) that this join is on the speaker's own
       region -- the flag OnDataReceivedImpl keys participant
       admission on for spatial channels. Every spatial connection
       Phoenix makes is to the agent's current region (Phoenix has no
       cross-region neighbour connections), so spatial == primary
       here. The pre-7.9 code sent {"j":true}, which the server's
       participant handling does not recognise as a join at all. */
    public static String buildJoinMessage(boolean primary) {
        try {
            JSONObject joinObj = new JSONObject();
            if (primary) {
                joinObj.put("p", true);
            }
            return new JSONObject().put("j", joinObj).toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public final void sendJoin() {
        // Build 7.9-diag (M8): the join JSON, verbatim, as sent
        // (same string, computed once -- behaviour unchanged).
        // Build 8.5-diag: the staged state is the effective
        // channel's (the adopted one when present), and the line
        // names which channel the send uses.
        String joinMessage = buildJoinMessage(this.isSpatial);
        DataChannel effective = this.serverDataChannel != null
                ? this.serverDataChannel : this.dataChannel;
        sendDataChannelMessage(joinMessage);
    }

    /* Build 8.5-diag: adopt a server-delivered data channel.
       The reference never creates a data channel: the llwebrtc
       library delivers one via OnDataChannelReady
       (llvoicewebrtc.cpp:3672), the connection stores it and
       registers itself as its data observer (:3685-3686), gates
       sendJoin on it existing (VOICE_STATE_WAIT_FOR_DATA_CHANNEL,
       :3289-3303), and sends everything through it (:2961, :2971,
       :2984, :3658, :3712). Phoenix creates its own channel in
       connect() and, before 8.5, ignored deliveries entirely
       (the onDataChannel stub). Adoption here mirrors the
       reference: store the delivered channel, register the
       message/state observer on it, and prefer it for outbound
       traffic once open (sendChannel). The locally created
       channel remains as the pre-adoption carrier/fallback --
       the library's own channel parameters are in neither
       reference clone, so whether the server delivers a channel
       to a client whose offer already declares a negotiated
       channel is exactly what the 8.5 device run observes. */
    public final void adoptServerDataChannel(DataChannel channel) {
        if (channel == null) {
            return;
        }
        String label = "null";
        int id = -1;
        String state = "null";
        try {
            label = String.valueOf(channel.label());
            id = channel.id();
            state = String.valueOf(channel.state());
        } catch (Throwable ignored) {
        }
        if (this.serverDataChannel == channel) {
            return;
        }
        DataChannel previous = this.serverDataChannel;
        if (previous != null) {
            try {
                previous.unregisterObserver();
            } catch (Throwable ignored) {
            }
        }
        this.serverDataChannel = channel;
        channel.registerObserver(this.serverDataChannelObserver);
        if (channel.state() == DataChannel.State.OPEN) {
            onServerDataChannelOpen();
        }
    }

    /* Build 8.5-diag: the adopted channel reached OPEN. If the
       session already connected, the join went out on the locally
       created fallback -- re-send it so the join rides the
       server-delivered channel (the only channel the reference's
       join ever uses). Otherwise the adopted channel may be the
       one that completes readiness.
       Build 8.8-diag (voice round 4): the re-send is now the
       reference's full post-join sequence, not the join alone.
       In VOICE_STATE_WAIT_FOR_DATA_CHANNEL the reference sends
       the join and then, for spatial connections, a FORCED
       position update (llvoicewebrtc.cpp :3298-3304) -- the
       payload that carries "lp", the listener position the
       server computes the per-listener mix from (:1383-1389).
       Log _43's signature (registered -- own-entry "V" received
       -- yet no roster, no speaking traffic, inbound RTP 0,
       while her mic was heard by others) is a participant the
       server never established as a listener: in the 8.7
       sequence the one guaranteed position send fired at the
       CONNECTED transition, ~60 ms BEFORE delivery, on the self
       route, and adoption re-sent only the join; a stationary
       avatar generates no further position sends, so the
       delivered channel could carry a bare join for the whole
       session. Re-send the cached position right after the
       join, both on the adopted route (sendPositionUpdate
       funnels through sendChannel). */
    public final void onServerDataChannelOpen() {
        if (this.state == VoiceConnectionState.CONNECTED) {
            sendJoin();
            Voice3DPosition last = this.lastPositionUpdate;
            if (last != null) {
                sendPositionUpdate(last);
            }
        } else {
            checkReadyState();
        }
    }

    /* Build 8.7-diag: arm the no-delivery fallback window.
       Idempotent; called when the wait for a delivered channel
       begins (the answer is applied -- sdpAnswerObserver) and
       again when ICE reaches CONNECTED/COMPLETED inside that
       wait, whichever comes first starts the window.
       Build 8.8-diag: the window is now only the no-delivery
       staging marker's window (see DATA_CHANNEL_FALLBACK_MS);
       the arm sites and idempotence are unchanged. */
    public final void armDataChannelFallback() {
        if (this.dataChannelFallbackArmed || this.dataChannelFallbackFired) {
            return;
        }
        if (this.state != VoiceConnectionState.WAITING_FOR_DATA_CHANNEL
                && this.state != VoiceConnectionState.SETTING_ANSWER) {
            return;
        }
        this.dataChannelFallbackArmed = true;
        if (this.dataChannelFallbackHandler == null) {
            this.dataChannelFallbackHandler = new Handler(Looper.getMainLooper());
        }
        this.dataChannelFallbackHandler.postDelayed(this.dataChannelFallbackRunnable, DATA_CHANNEL_FALLBACK_MS);
    }

    /* Build 8.7-diag: the fallback window expired. Fire only if
       the session is still waiting and no adopted channel is open
       (a delivered channel opening later still re-routes the join
       via onServerDataChannelOpen). Stages the fallback event,
       then lets readiness complete on the local channel.
       Build 8.8-diag (voice round 4): the timeout no longer
       completes readiness -- readiness no longer waits for
       delivery at all (see DATA_CHANNEL_FALLBACK_MS). It only
       STAGES the no-delivery event, once, when the window
       expires on a live session (waiting or connected) with no
       adopted channel open; the session rides the local channel
       either way. A delivered channel opening later still
       re-routes everything via onServerDataChannelOpen. */
    public final void onDataChannelFallbackTimeout() {
        this.dataChannelFallbackArmed = false;
        if (this.dataChannelFallbackFired) {
            return;
        }
        if (this.state != VoiceConnectionState.WAITING_FOR_DATA_CHANNEL
                && this.state != VoiceConnectionState.SETTING_ANSWER
                && this.state != VoiceConnectionState.CONNECTED) {
            return;
        }
        if (isChannelOpen(this.serverDataChannel)) {
            return;
        }
        this.dataChannelFallbackFired = true;
    }

    private void cancelDataChannelFallback() {
        if (this.dataChannelFallbackHandler != null) {
            this.dataChannelFallbackHandler.removeCallbacks(this.dataChannelFallbackRunnable);
        }
        this.dataChannelFallbackArmed = false;
    }

    /* Build 8.7-diag (rig seam): whether the fallback has fired. */
    public final boolean isDataChannelFallbackFired() {
        return this.dataChannelFallbackFired;
    }

    private boolean isChannelOpen(DataChannel dc) {
        return dc != null && dc.state() == DataChannel.State.OPEN;
    }

    /* Build 8.5-diag: the channel outbound data-channel traffic
       uses -- the adopted server-delivered channel once it is
       open, else the locally created channel while it is open,
       else nothing (the send is dropped, as before). */
    private DataChannel sendChannel() {
        if (isChannelOpen(this.serverDataChannel)) {
            return this.serverDataChannel;
        }
        if (isChannelOpen(this.dataChannel)) {
            return this.dataChannel;
        }
        return null;
    }

    private String sendChannelName() {
        if (isChannelOpen(this.serverDataChannel)) {
            return "adopted";
        }
        if (isChannelOpen(this.dataChannel)) {
            return "self";
        }
        return "none";
    }

    /* BUILD 8.9-diag (voice round 5): the position payload,
       built to the reference's shape exactly (Firestorm
       llvoicewebrtc.cpp sendPositionUpdate :1390-1429).
       "sp" is the position's RAW LL global components x100
       -- no axis permutation, no negation (SLVoice builds
       the Voice3DPosition in the raw frame now; the
       pre-8.9 fromLLCoords conversion put the height in
       "y" and the negated north coordinate in "z", and the
       server read the speaker ~315 km from the parcel).
       "sh" is the avatar rotation as a QUATERNION x100
       with a real w: Phoenix's avatar world rotation is a
       pure heading rotation about +Z (the rotation
       SendAgentUpdate ships as BodyRotation,
       LLQuaternion.mayaQ(0, 0, heading)), so the quaternion
       is (0, 0, sin(h/2), cos(h/2)) with h recovered from
       the at-orientation vector; the pre-8.9 code sent the
       heading unit vector itself with w hardcoded to 0.
       "lp"/"lh" duplicate the speaker values -- the
       reference's earLocAvatar listener source
       (updatePosition :1259-1310); Phoenix models no
       camera ear position. Static and public for the rig,
       like buildUserVolumeMessage. */
    public static String buildPositionMessage(Voice3DPosition position) {
        int spX = (int) (position.getPosition().getX() * 100);
        int spY = (int) (position.getPosition().getY() * 100);
        int spZ = (int) (position.getPosition().getZ() * 100);
        double halfHeading = Math.atan2(position.getAtOrientation().getY(),
                position.getAtOrientation().getX()) / 2.0;
        int shZ = (int) (Math.sin(halfHeading) * 100);
        int shW = (int) (Math.cos(halfHeading) * 100);
        JSONObject msg = new JSONObject();
        try {
            msg.put("sp", new JSONObject().put("x", spX).put("y", spY).put("z", spZ));
            msg.put("sh", new JSONObject().put("x", 0).put("y", 0).put("z", shZ).put("w", shW));
            msg.put("lp", new JSONObject().put("x", spX).put("y", spY).put("z", spZ));
            msg.put("lh", new JSONObject().put("x", 0).put("y", 0).put("z", shZ).put("w", shW));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        String string = msg.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    public final void sendPositionUpdate(Voice3DPosition position) {
        Intrinsics.checkNotNullParameter(position, "position");
        // Build 8.8-diag: cache for the adoption re-send (see
        // onServerDataChannelOpen).
        this.lastPositionUpdate = position;
        sendDataChannelMessage(buildPositionMessage(position));
    }

    public final void sendMuteUser(UUID agentId, boolean muted) {
        Intrinsics.checkNotNullParameter(agentId, "agentId");
        String string;
        try {
            string = new JSONObject().put("m", new JSONObject().put(agentId.toString(), muted)).toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        sendDataChannelMessage(string);
    }

    /* Build 7.9 (voice parity audit rank 6): the reference sends
       per-user gain as an INTEGER, (uint32)(volume * 200)
       (llvoicewebrtc.cpp setUserVolume's gain conversion and the
       join-time user_gain in OnDataReceivedImpl) -- the server's
       gain handling is built around that scale. The pre-7.9 code
       sent the raw float (typically 0.0-1.0), which the server
       reads as effectively silent. */
    public static String buildUserVolumeMessage(UUID agentId, float gain) {
        try {
            return new JSONObject().put("ug", new JSONObject().put(agentId.toString(), (int) (gain * 200.0f))).toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public final void sendUserVolume(UUID agentId, float gain) {
        Intrinsics.checkNotNullParameter(agentId, "agentId");
        sendDataChannelMessage(buildUserVolumeMessage(agentId, gain));
    }

    private final void sendDataChannelMessage(String json) {
        // Build 8.5-diag: sends route over the adopted
        // server-delivered channel once it is open; the locally
        // created channel is the pre-adoption carrier/fallback.
        // Build 8.8-diag (M8 send): every post-join send is staged
        // at this single funnel (type + route + payload tag,
        // rate-capped inside DiagVoice), so the device log proves
        // what flowed where -- round 4's question.
        DataChannel dc = sendChannel();
        if (dc != null) {
            Charset UTF_8 = StandardCharsets.UTF_8;
            Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
            byte[] bytes = json.getBytes(UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            dc.send(new DataChannel.Buffer(ByteBuffer.wrap(bytes), false));
        }
    }

    /* Build 8.2-diag: the ProvisionVoiceAccountRequest body,
       factored out as a static builder (the buildSignalingBody
       pattern) so the rig can assert it field-for-field against
       the reference's spatial body (llvoicewebrtc.cpp :3091-3099):
       {jsep:{type:"offer", sdp}, channel_type, voice_server_type:
       "webrtc"}, plus parcel_local_id IFF the session is a parcel
       session, plus channel_credentials iff non-empty (never for
       spatial joins -- SLVoice passes null credentials there).
       The reference's body carries no channel field and no URI:
       the server places the agent from the cap's region plus the
       parcel field. Body construction only; sendSdpOfferToServer
       below is otherwise unchanged. */
    public void setChannelId9162(String channelId) {
        this.channelId9162 = channelId;
    }

    public static LLSDMap buildProvisionBody(String sdp, String channelType, String channelCredentials, Integer parcelLocalId) {
        return buildProvisionBody(sdp, channelType, channelCredentials, parcelLocalId, null);
    }

    /* BUILD 9.162: multiagent (IM P2P / group / conference)
       body, Firestorm adhoc shape: {jsep, credentials,
       channel, channel_type:"multiagent", voice_server_type}.
       Spatial ("local") is byte-identical to before: no
       channel, no credentials, parcel_local_id iff parcel. */
    public static LLSDMap buildProvisionBody(String sdp, String channelType, String channelCredentials, Integer parcelLocalId, String channelId) {
        LLSDMap jsep = new LLSDMap(new LLSDMap.LLSDMapEntry("type", new LLSDString("offer")), new LLSDMap.LLSDMapEntry("sdp", new LLSDString(sdp)));
        List bodyEntries = CollectionsKt.mutableListOf(new LLSDMap.LLSDMapEntry("jsep", jsep), new LLSDMap.LLSDMapEntry("voice_server_type", new LLSDString("webrtc")), new LLSDMap.LLSDMapEntry("channel_type", new LLSDString(channelType)));
        if (channelCredentials != null && channelCredentials.length() != 0) {
            bodyEntries.add(new LLSDMap.LLSDMapEntry("credentials", new LLSDString(channelCredentials)));
        }
        if (channelId != null && channelId.length() != 0) {
            bodyEntries.add(new LLSDMap.LLSDMapEntry("channel", new LLSDString(channelId)));
        }
        if (parcelLocalId != null) {
            bodyEntries.add(new LLSDMap.LLSDMapEntry("parcel_local_id", new LLSDInt(parcelLocalId.intValue())));
        }
        List $this$toTypedArray$iv = bodyEntries;
        LLSDMap.LLSDMapEntry[] lLSDMapEntryArr = (LLSDMap.LLSDMapEntry[]) $this$toTypedArray$iv.toArray(new LLSDMap.LLSDMapEntry[0]);
        return new LLSDMap((LLSDMap.LLSDMapEntry[]) Arrays.copyOf(lLSDMapEntryArr, lLSDMapEntryArr.length));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void sendSdpOfferToServer(String sdp) {
        setState(VoiceConnectionState.WAITING_FOR_ANSWER);
        LLSDMap body = buildProvisionBody(sdp, this.channelType, this.channelCredentials, this.parcelLocalId, this.channelId9162);
        // Build 7.9-diag (M4): provision request fired (SDP as type
        // + length only; never the body).
        // Build 8.7-diag (M4, round 3): the offer's application
        // section verbatim -- the data-channel terms Phoenix is
        // declaring to the server in this offer.
        new LLSDXMLAsyncRequest(this.provisionCapURL, body, new LLSDXMLAsyncRequest.LLSDXMLResultListener() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest.LLSDXMLResultListener
            public final void onLLSDXMLResult(LLSDNode lLSDNode) {
                WebRTCVoiceConnection.sendSdpOfferToServer$lambda$3(WebRTCVoiceConnection.this, lLSDNode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void sendSdpOfferToServer$lambda$3(WebRTCVoiceConnection this$0, LLSDNode result) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onProvisionResult(result);
    }

    private final void onProvisionResult(LLSDNode result) {
        if (result == null) {
            Debug.Printf("WebRTCVoice: null provision result", new Object[0]);
            // Build 7.9-diag (M4): provision failed (null covers the
            // HTTP error statuses too -- LLSDXMLRequest throws on
            // !isSuccessful and the async layer delivers null).
            setState(VoiceConnectionState.ERROR);
            return;
        }
        try {
            String jsepType = result.byKey("jsep").byKey("type").asString();
            String jsepSdp = result.byKey("jsep").byKey("sdp").asString();
            if (!Intrinsics.areEqual(jsepType, "answer")) {
                Debug.Printf("WebRTCVoice: unexpected jsep type '%s'", jsepType);
                setState(VoiceConnectionState.ERROR);
                return;
            }
            try {
                this.viewerSession = result.byKey("viewer_session").asString();
            } catch (Exception e) {
                Debug.Printf("WebRTCVoice: no viewer_session in response", new Object[0]);
            }
            // Build 7.9-diag (M4): provision answered (fields only).
            // Build 8.7-diag (M4, round 3): the answer's
            // application section verbatim -- the data-channel
            // terms the server answered with.
            setState(VoiceConnectionState.SETTING_ANSWER);
            SessionDescription answer = new SessionDescription(SessionDescription.Type.ANSWER, jsepSdp);
            PeerConnection peerConnection = this.peerConnection;
            if (peerConnection != null) {
                peerConnection.setRemoteDescription(this.sdpAnswerObserver, answer);
            }
        } catch (Exception e2) {
            Debug.Warning(e2);
            // Build 7.9-diag (M4): provision answer unparseable.
            setState(VoiceConnectionState.ERROR);
        }
    }

    /* Build 7.9 (voice parity audit rank 3): the reference's trickle
       body (llvoicewebrtc.cpp processIceUpdatesCoro) carries
       "candidates" as a true LLSD ARRAY of maps {sdpMid (string),
       sdpMLineIndex (int), candidate (string)}, and on completion a
       "candidate" map whose "completed" is a boolean true. The
       pre-7.9 code sent "candidates" as an LLSD STRING containing
       JSON text and "completed" as the string "true" -- shapes the
       voice server does not recognise, so no remote candidates were
       ever installed and no media path formed. Factored out as a
       static builder so the rig can assert the body structurally. */
    public static LLSDMap buildSignalingBody(String viewerSession, List<IceCandidate> candidates, boolean gatheringComplete) {
        List<LLSDMap.LLSDMapEntry> bodyEntries = CollectionsKt.mutableListOf(new LLSDMap.LLSDMapEntry("viewer_session", new LLSDString(viewerSession)), new LLSDMap.LLSDMapEntry("voice_server_type", new LLSDString("webrtc")));
        if (!candidates.isEmpty()) {
            LLSDArray candidatesArray = new LLSDArray();
            for (IceCandidate candidate : candidates) {
                candidatesArray.add(new LLSDMap(new LLSDMap.LLSDMapEntry("sdpMid", new LLSDString(candidate.sdpMid)), new LLSDMap.LLSDMapEntry("sdpMLineIndex", new LLSDInt(candidate.sdpMLineIndex)), new LLSDMap.LLSDMapEntry("candidate", new LLSDString(candidate.sdp))));
            }
            bodyEntries.add(new LLSDMap.LLSDMapEntry("candidates", candidatesArray));
        } else if (gatheringComplete) {
            LLSDMap completedCandidate = new LLSDMap(new LLSDMap.LLSDMapEntry("completed", new LLSDBoolean(true)));
            bodyEntries.add(new LLSDMap.LLSDMapEntry("candidate", completedCandidate));
        }
        List $this$toTypedArray$iv = bodyEntries;
        LLSDMap.LLSDMapEntry[] lLSDMapEntryArr = (LLSDMap.LLSDMapEntry[]) $this$toTypedArray$iv.toArray(new LLSDMap.LLSDMapEntry[0]);
        return new LLSDMap((LLSDMap.LLSDMapEntry[]) Arrays.copyOf(lLSDMapEntryArr, lLSDMapEntryArr.length));
    }

    private final void sendSignalingBody(String url, LLSDMap body) {
        // Build 7.9-diag (M6): signaling request fired.
        new LLSDXMLAsyncRequest(url, body, new LLSDXMLAsyncRequest.LLSDXMLResultListener() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest.LLSDXMLResultListener
            public final void onLLSDXMLResult(LLSDNode lLSDNode) {
                WebRTCVoiceConnection.sendIceCandidatesToServer$lambda$5(lLSDNode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void sendIceCandidatesToServer() {
        String session;
        String url = this.signalingCapURL;
        if (url == null || (session = this.viewerSession) == null) {
            return;
        }
        List<IceCandidate> candidates = CollectionsKt.toList(this.pendingIceCandidates);
        this.pendingIceCandidates.clear();
        if (!candidates.isEmpty()) {
            sendSignalingBody(url, buildSignalingBody(session, candidates, false));
        }
        if (this.iceGatheringComplete) {
            /* Reference behaviour: the completion marker goes as its
               own request once the candidate list has drained (the
               pre-7.9 code only sent it when the final batch happened
               to be empty, so a busy gathering never signalled
               completion at all). */
            this.iceGatheringComplete = false;
            sendSignalingBody(url, buildSignalingBody(session, CollectionsKt.emptyList(), true));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void sendIceCandidatesToServer$lambda$5(LLSDNode lLSDNode) {
        /* Build 7.9 (rank 3): the reference CHECKS the signaling
           response status and treats failure as a failed trickle
           (llvoicewebrtc.cpp processIceUpdatesCoro). Phoenix's
           LLSDXMLAsyncRequest delivers null on any failure, HTTP
           error statuses included (LLSDXMLRequest throws on
           !isSuccessful), so null IS the failed status here; log it
           on the existing voice debug channel instead of the pre-7.9
           unconditional success line. */
        if (lLSDNode == null) {
            Debug.Printf("WebRTCVoice: ICE candidate signaling failed (no result from VoiceSignalingRequest)", new Object[0]);
            // Build 7.9-diag (M6): signaling outcome, as checked.
        } else {
            Debug.Printf("WebRTCVoice: ICE candidates sent", new Object[0]);
            // Build 7.9-diag (M6): signaling outcome, as checked.
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void checkReadyState() {
        PeerConnection pc = this.peerConnection;
        if (pc == null) {
            return;
        }
        boolean iceConnected = pc.iceConnectionState() == PeerConnection.IceConnectionState.CONNECTED || pc.iceConnectionState() == PeerConnection.IceConnectionState.COMPLETED;
        // Build 8.5-diag: either channel opening completes
        // readiness -- the adopted server-delivered channel, or
        // the locally created fallback (pre-8.5 behaviour).
        // Build 8.7-diag: the local channel completes readiness
        // only once the no-delivery fallback has fired; until then
        // the join waits for the delivered channel, as the
        // reference's sendJoin waits in
        // VOICE_STATE_WAIT_FOR_DATA_CHANNEL (isRouteReady).
        // Build 8.8-diag: that wait is removed (see isRouteReady)
        // -- either channel opening completes readiness again.
        boolean dcOpen = isRouteReady(isChannelOpen(this.serverDataChannel), isChannelOpen(this.dataChannel));
        if (iceConnected && dcOpen && this.state != VoiceConnectionState.CONNECTED) {
            setState(VoiceConnectionState.CONNECTED);
            sendJoin();
        }
    }

    /* Build 7.9 (voice parity audit rank 6): the reference's
       OnDataReceivedImpl parses data-channel messages as a top-level
       object keyed by participant UUID; each value is an object with
       fields "j" (join object, its "p" bool marks the participant's
       primary connection), "p" (speaking power, an integer = level *
       128), "v" (speaking bool), "m" (moderator-mute bool) and "l"
       (leave bool); the agent's own entry may carry "V" (server
       version string -- Phoenix has no consumer for it). The pre-7.9
       parser looked for a top-level "p" OBJECT of {m, e} entries --
       a shape the server never sends (the key came from an unrelated
       cardboard constant) -- so no participant or speaking state ever
       registered. Factored static so the rig can drive it with a fake
       listener. */
    public static void dispatchParticipantMessage(VoiceConnectionListener listener, WebRTCVoiceConnection connection, String json) {
        try {
            JSONObject obj = new JSONObject(json);
            Iterator<String> itKeys = obj.keys();
            while (itKeys.hasNext()) {
                String key = itKeys.next();
                UUID uuid;
                try {
                    uuid = UUID.fromString(key);
                } catch (Exception e) {
                    // Not a participant entry (the reference skips
                    // keys that do not parse as a UUID the same way).
                    continue;
                }
                JSONObject info = obj.optJSONObject(key);
                if (info == null) {
                    continue;
                }
                try {
                    if (info.optJSONObject("j") != null) {
                        listener.onParticipantJoined(connection, uuid);
                    }
                    if (info.optBoolean("l", false)) {
                        listener.onParticipantLeft(connection, uuid);
                        continue;
                    }
                    boolean hasPower = info.has("p") && !info.isNull("p");
                    boolean hasVoice = info.has("v") && !info.isNull("v");
                    boolean moderatorMuted = info.optBoolean("m", false);
                    if (hasVoice || hasPower || info.has("m")) {
                        float energy = hasPower ? (float) (info.optDouble("p", 0.0d) / 128.0d) : 0.0f;
                        boolean speaking = info.optBoolean("v", false);
                        if (!hasPower) {
                            energy = speaking ? 1.0f : 0.0f;
                        }
                        listener.onParticipantSpeaking(connection, uuid, speaking && !moderatorMuted, energy);
                    }
                } catch (Exception e) {
                    Debug.Printf("WebRTCVoice: error parsing participant %s", key);
                }
            }
        } catch (Exception e2) {
            Debug.Printf("WebRTCVoice: error parsing data channel message: %s", e2.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onDataChannelMessage(String json) {
        dispatchParticipantMessage(this.listener, this, json);
    }

}
