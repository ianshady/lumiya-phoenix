package com.lumiyaviewer.lumiya.voice.webrtc;

import com.google.vr.cardboard.ConfigUtils;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DPosition;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONArray;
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
    private DataChannel dataChannel;
    private final DataChannel.Observer dataChannelObserver;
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
                Debug.Printf("WebRTCVoice: signaling state: %s", newState);
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceConnectionChange(PeerConnection.IceConnectionState newState) {
                Debug.Printf("WebRTCVoice: ICE connection state: %s", newState);
                switch (newState == null ? -1 : WhenMappings.$EnumSwitchMapping$0[newState.ordinal()]) {
                    case 1:
                    case 2:
                        if (WebRTCVoiceConnection.this.getState() == VoiceConnectionState.WAITING_FOR_DATA_CHANNEL || WebRTCVoiceConnection.this.getState() == VoiceConnectionState.SETTING_ANSWER) {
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
                    WebRTCVoiceConnection.this.iceGatheringComplete = true;
                    WebRTCVoiceConnection.this.sendIceCandidatesToServer();
                }
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onIceCandidate(IceCandidate candidate) {
                if (candidate == null) {
                    return;
                }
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
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onRenegotiationNeeded() {
            }

            @Override // org.webrtc.PeerConnection.Observer
            public void onAddTrack(RtpReceiver receiver, MediaStream[] streams) {
            }
        };
        this.dataChannelObserver = new DataChannel.Observer() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$dataChannelObserver$1
            @Override // org.webrtc.DataChannel.Observer
            public void onBufferedAmountChange(long previousAmount) {
            }

            @Override // org.webrtc.DataChannel.Observer
            public void onStateChange() {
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
        this.state = value;
        this.listener.onStateChanged(this, value);
    }

    public final String getViewerSession() {
        return this.viewerSession;
    }

    public final void connect() {
        PeerConnection peerConnection;
        if (this.state == VoiceConnectionState.IDLE || this.state == VoiceConnectionState.ERROR) {
            setState(VoiceConnectionState.CREATING_OFFER);
            PeerConnection.RTCConfiguration rtcConfig = new PeerConnection.RTCConfiguration(CollectionsKt.emptyList());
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
            DataChannel.Init dcInit = new DataChannel.Init();
            dcInit.ordered = true;
            dcInit.negotiated = true;
            dcInit.id = 0;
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

    public final void sendJoin() {
        String string;
        try {
            string = new JSONObject().put("j", true).toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        sendDataChannelMessage(string);
    }

    public final void sendPositionUpdate(Voice3DPosition position) {
        Intrinsics.checkNotNullParameter(position, "position");
        float f = 100;
        int spX = (int) (position.getPosition().getX() * f);
        int spY = (int) (position.getPosition().getY() * f);
        int spZ = (int) (position.getPosition().getZ() * f);
        int atX = (int) (position.getAtOrientation().getX() * f);
        int atY = (int) (position.getAtOrientation().getY() * f);
        int atZ = (int) (position.getAtOrientation().getZ() * f);
        JSONObject msg = new JSONObject();
        try {
            msg.put("sp", new JSONObject().put("x", spX).put("y", spY).put("z", spZ));
            msg.put("sh", new JSONObject().put("x", atX).put("y", atY).put("z", atZ).put("w", 0));
            msg.put("lp", new JSONObject().put("x", spX).put("y", spY).put("z", spZ));
            msg.put("lh", new JSONObject().put("x", atX).put("y", atY).put("z", atZ).put("w", 0));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        String string = msg.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        sendDataChannelMessage(string);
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

    public final void sendUserVolume(UUID agentId, float gain) {
        Intrinsics.checkNotNullParameter(agentId, "agentId");
        String string;
        try {
            string = new JSONObject().put("ug", new JSONObject().put(agentId.toString(), Float.valueOf(gain))).toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        sendDataChannelMessage(string);
    }

    private final void sendDataChannelMessage(String json) {
        DataChannel dc = this.dataChannel;
        if (dc != null && dc.state() == DataChannel.State.OPEN) {
            Charset UTF_8 = StandardCharsets.UTF_8;
            Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
            byte[] bytes = json.getBytes(UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            dc.send(new DataChannel.Buffer(ByteBuffer.wrap(bytes), false));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void sendSdpOfferToServer(String sdp) {
        setState(VoiceConnectionState.WAITING_FOR_ANSWER);
        boolean z = true;
        LLSDMap jsep = new LLSDMap(new LLSDMap.LLSDMapEntry("type", new LLSDString("offer")), new LLSDMap.LLSDMapEntry("sdp", new LLSDString(sdp)));
        List bodyEntries = CollectionsKt.mutableListOf(new LLSDMap.LLSDMapEntry("jsep", jsep), new LLSDMap.LLSDMapEntry("voice_server_type", new LLSDString("webrtc")), new LLSDMap.LLSDMapEntry("channel_type", new LLSDString(this.channelType)));
        String str = this.channelCredentials;
        if (str != null && str.length() != 0) {
            z = false;
        }
        if (!z) {
            bodyEntries.add(new LLSDMap.LLSDMapEntry("channel_credentials", new LLSDString(this.channelCredentials)));
        }
        if (this.parcelLocalId != null) {
            bodyEntries.add(new LLSDMap.LLSDMapEntry("parcel_local_id", new LLSDInt(this.parcelLocalId.intValue())));
        }
        List $this$toTypedArray$iv = bodyEntries;
        LLSDMap.LLSDMapEntry[] lLSDMapEntryArr = (LLSDMap.LLSDMapEntry[]) $this$toTypedArray$iv.toArray(new LLSDMap.LLSDMapEntry[0]);
        LLSDMap body = new LLSDMap((LLSDMap.LLSDMapEntry[]) Arrays.copyOf(lLSDMapEntryArr, lLSDMapEntryArr.length));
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
            setState(VoiceConnectionState.SETTING_ANSWER);
            SessionDescription answer = new SessionDescription(SessionDescription.Type.ANSWER, jsepSdp);
            PeerConnection peerConnection = this.peerConnection;
            if (peerConnection != null) {
                peerConnection.setRemoteDescription(this.sdpAnswerObserver, answer);
            }
        } catch (Exception e2) {
            Debug.Warning(e2);
            setState(VoiceConnectionState.ERROR);
        }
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
        if (!candidates.isEmpty() || this.iceGatheringComplete) {
            JSONArray candidatesArray = new JSONArray();
            for (IceCandidate candidate : candidates) {
                JSONObject $this$sendIceCandidatesToServer_u24lambda_u244 = new JSONObject();
                try {
                    $this$sendIceCandidatesToServer_u24lambda_u244.put("sdpMid", candidate.sdpMid);
                    $this$sendIceCandidatesToServer_u24lambda_u244.put("sdpMLineIndex", candidate.sdpMLineIndex);
                    $this$sendIceCandidatesToServer_u24lambda_u244.put("candidate", candidate.sdp);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                candidatesArray.put($this$sendIceCandidatesToServer_u24lambda_u244);
            }
            List bodyEntries = CollectionsKt.mutableListOf(new LLSDMap.LLSDMapEntry("viewer_session", new LLSDString(session)), new LLSDMap.LLSDMapEntry("voice_server_type", new LLSDString("webrtc")));
            if (this.iceGatheringComplete && candidates.isEmpty()) {
                LLSDMap completedCandidate = new LLSDMap(new LLSDMap.LLSDMapEntry("completed", new LLSDString("true")));
                bodyEntries.add(new LLSDMap.LLSDMapEntry("candidate", completedCandidate));
            } else {
                String string = candidatesArray.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                bodyEntries.add(new LLSDMap.LLSDMapEntry("candidates", new LLSDString(string)));
            }
            List $this$toTypedArray$iv = bodyEntries;
            LLSDMap.LLSDMapEntry[] lLSDMapEntryArr = (LLSDMap.LLSDMapEntry[]) $this$toTypedArray$iv.toArray(new LLSDMap.LLSDMapEntry[0]);
            LLSDMap body = new LLSDMap((LLSDMap.LLSDMapEntry[]) Arrays.copyOf(lLSDMapEntryArr, lLSDMapEntryArr.length));
            new LLSDXMLAsyncRequest(url, body, new LLSDXMLAsyncRequest.LLSDXMLResultListener() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceConnection$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest.LLSDXMLResultListener
                public final void onLLSDXMLResult(LLSDNode lLSDNode) {
                    WebRTCVoiceConnection.sendIceCandidatesToServer$lambda$5(lLSDNode);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void sendIceCandidatesToServer$lambda$5(LLSDNode lLSDNode) {
        Debug.Printf("WebRTCVoice: ICE candidates sent", new Object[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void checkReadyState() {
        DataChannel dc;
        PeerConnection pc = this.peerConnection;
        if (pc == null || (dc = this.dataChannel) == null) {
            return;
        }
        boolean iceConnected = pc.iceConnectionState() == PeerConnection.IceConnectionState.CONNECTED || pc.iceConnectionState() == PeerConnection.IceConnectionState.COMPLETED;
        boolean dcOpen = dc.state() == DataChannel.State.OPEN;
        if (iceConnected && dcOpen && this.state != VoiceConnectionState.CONNECTED) {
            setState(VoiceConnectionState.CONNECTED);
            sendJoin();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onDataChannelMessage(String json) {
        try {
            JSONObject obj = new JSONObject(json);
            if (obj.has(ConfigUtils.URI_KEY_PARAMS)) {
                JSONObject participants = obj.getJSONObject(ConfigUtils.URI_KEY_PARAMS);
                Iterator<String> itKeys = participants.keys();
                while (itKeys.hasNext()) {
                    String key = itKeys.next();
                    try {
                        UUID uuid = UUID.fromString(key);
                        JSONObject info = participants.getJSONObject(key);
                        boolean z = false;
                        boolean isMuted = info.optBoolean("m", false);
                        float energy = (float) info.optDouble("e", 0.0d);
                        VoiceConnectionListener voiceConnectionListener = this.listener;
                        Intrinsics.checkNotNull(uuid);
                        if (!isMuted && energy > 0.01f) {
                            z = true;
                        }
                        voiceConnectionListener.onParticipantSpeaking(this, uuid, z, energy);
                    } catch (Exception e) {
                        Debug.Printf("WebRTCVoice: error parsing participant %s", key);
                    }
                }
            }
        } catch (Exception e2) {
            Debug.Printf("WebRTCVoice: error parsing data channel message: %s", e2.getMessage());
        }
    }
}
