package com.lumiyaviewer.lumiya.voice.webrtc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceAudioProperties;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceChannelStatus;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DPosition;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceAudioDevice;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceBluetoothState;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.MediaConstraints;
import org.webrtc.MediaStreamTrack;
import org.webrtc.PeerConnectionFactory;

/* JADX INFO: compiled from: WebRTCVoiceClient.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000«\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0010\b\n\u0002\b\u000e\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\u0002*\u0001 \u0018\u0000 ^2\u00020\u0001:\u0001^B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0016\u0010-\u001a\u00020.2\u0006\u0010/\u001a\u00020+2\u0006\u00100\u001a\u00020,J\u001a\u00101\u001a\u00020.2\u0006\u00100\u001a\u00020,2\n\b\u0001\u00102\u001a\u0004\u0018\u00010\u0012J\u0006\u00103\u001a\u00020.J\u000e\u00104\u001a\u00020.2\u0006\u00100\u001a\u00020,J\u0006\u00105\u001a\u00020.J\u000e\u00106\u001a\u00020.2\u0006\u00107\u001a\u00020#J\u0019\u00108\u001a\u0004\u0018\u0001092\b\u0010:\u001a\u0004\u0018\u00010\u0012H\u0002¢\u0006\u0002\u0010;J\u0006\u0010<\u001a\u00020.J\b\u0010=\u001a\u00020#H\u0002J\u0006\u0010>\u001a\u00020.J\u0006\u0010?\u001a\u00020.J\b\u0010@\u001a\u00020.H\u0002J\u0018\u0010A\u001a\u00020.2\u0006\u0010B\u001a\u00020\u00132\u0006\u0010C\u001a\u00020\u0006H\u0016J\u0018\u0010D\u001a\u00020.2\u0006\u0010B\u001a\u00020\u00132\u0006\u0010C\u001a\u00020\u0006H\u0016J(\u0010E\u001a\u00020.2\u0006\u0010B\u001a\u00020\u00132\u0006\u0010C\u001a\u00020\u00062\u0006\u0010F\u001a\u00020#2\u0006\u0010G\u001a\u00020HH\u0016J\u0018\u0010I\u001a\u00020.2\u0006\u0010B\u001a\u00020\u00132\u0006\u0010J\u001a\u00020KH\u0016J\b\u0010L\u001a\u00020.H\u0002J\u000e\u0010M\u001a\u00020.2\u0006\u0010N\u001a\u00020OJ \u0010P\u001a\u00020.2\u0006\u0010Q\u001a\u00020\u00122\b\u0010R\u001a\u0004\u0018\u00010\u00122\u0006\u0010S\u001a\u00020\u0006J\u0010\u0010T\u001a\u00020.2\u0006\u0010N\u001a\u00020OH\u0002J\u0010\u0010U\u001a\u00020.2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017J\u0010\u0010V\u001a\u00020.2\u0006\u0010N\u001a\u00020OH\u0002J\u000e\u0010W\u001a\u00020.2\u0006\u0010X\u001a\u00020HJ\u0010\u0010Y\u001a\u00020.2\b\u0010&\u001a\u0004\u0018\u00010(J\u000e\u0010Z\u001a\u00020.2\u0006\u0010/\u001a\u00020+J\u0016\u0010[\u001a\u00020.2\u0006\u00100\u001a\u00020,2\u0006\u0010\\\u001a\u00020]R\"\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u00130\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\u001c\u001a\u0004\u0018\u00010\u00122\b\u0010\u0005\u001a\u0004\u0018\u00010\u0012@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u0010\u0010\u001f\u001a\u00020 X\u0082\u0004¢\u0006\u0004\n\u0002\u0010!R\u000e\u0010\"\u001a\u00020#X\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010$\u001a\u0004\u0018\u00010\u00122\b\u0010\u0005\u001a\u0004\u0018\u00010\u0012@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b%\u0010\u001eR\u0014\u0010&\u001a\b\u0012\u0004\u0012\u00020(0'X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010)\u001a\u000e\u0012\u0004\u0012\u00020+\u0012\u0004\u0012\u00020,0*X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006_"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient;", "Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionListener;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "<set-?>", "Ljava/util/UUID;", "agentUUID", "getAgentUUID", "()Ljava/util/UUID;", "audioManager", "Landroid/media/AudioManager;", "audioSource", "Lorg/webrtc/AudioSource;", "bluetoothState", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceBluetoothState;", "connections", "Ljava/util/concurrent/ConcurrentHashMap;", "", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceConnection;", "initialized", "Ljava/util/concurrent/atomic/AtomicBoolean;", "listener", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClientListener;", "localAudioTrack", "Lorg/webrtc/AudioTrack;", "peerConnectionFactory", "Lorg/webrtc/PeerConnectionFactory;", "provisionCapURL", "getProvisionCapURL", "()Ljava/lang/String;", "scoReceiver", "com/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient$scoReceiver$1", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient$scoReceiver$1;", "scoReceiverRegistered", "", "signalingCapURL", "getSignalingCapURL", "userManager", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "voiceChannels", "Lcom/google/common/collect/BiMap;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "addChannel", "", ChatterFragment.CHATTER_ID_KEY, "channelInfo", "connectChannel", "credentials", "disconnectAll", "disconnectChannel", "dispose", "enableMic", "enabled", "extractParcelId", "", "channelURI", "(Ljava/lang/String;)Ljava/lang/Integer;", "initialize", "isSpeakerphoneActive", "login", "logout", "notifyAudioPropertiesChanged", "onParticipantJoined", "connection", "participantId", "onParticipantLeft", "onParticipantSpeaking", "isSpeaking", "energy", "", "onStateChanged", "state", "Lcom/lumiyaviewer/lumiya/voice/webrtc/VoiceConnectionState;", "resetAudioRouting", "setAudioDevice", "device", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceAudioDevice;", "setCredentials", "provisionURL", "signalingURL", "uuid", "setLegacyAudioDevice", "setListener", "setModernAudioDevice", "setSpeakerVolume", "volume", "setUserManager", "terminateCall", "updateSpatialPosition", "position", "Lcom/lumiyaviewer/lumiya/voice/common/model/Voice3DPosition;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WebRTCVoiceClient implements VoiceConnectionListener {
    private volatile UUID agentUUID;
    private final AudioManager audioManager;
    private AudioSource audioSource;
    private volatile VoiceBluetoothState bluetoothState;
    private final ConcurrentHashMap<String, WebRTCVoiceConnection> connections;
    private final Context context;
    private final AtomicBoolean initialized;
    private WebRTCVoiceClientListener listener;
    private AudioTrack localAudioTrack;
    /* Build 7.9 (Talk toggle): the held mic state, mirroring the
       reference client's client-level mic-mute flag
       (llvoiceclient/llvoicewebrtc hold the mute state on the client
       and every session honours it). Before 7.9 the mic state lived
       only in the local audio track's enabled flag, so a mute choice
       made before the track existed (or before a channel connected)
       was lost; enableMic now records the state here and applies it
       to the track, and initialize() applies the recorded state to
       the freshly created track. The track itself is client-level
       and is added to every new PeerConnection, so a Talk toggle
       latched before the parcel channel auto-joins takes effect the
       moment the connection is made. */
    private volatile boolean micEnabled;
    private PeerConnectionFactory peerConnectionFactory;
    private volatile String provisionCapURL;
    private final BroadcastReceiver scoReceiver;
    private boolean scoReceiverRegistered;
    private volatile String signalingCapURL;
    private final AtomicReference<UserManager> userManager;
    private final BiMap<ChatterID, VoiceChannelInfo> voiceChannels;
    /* BUILD 9.0-diag (voice-indicator-spec.md SS5.4): the
       spatial channel's participant registry, feeding the
       overhead voice indicator. Fed ONLY from the parser
       callbacks whose connection resolves to a spatial
       VoiceChannelInfo (the reference's inProximalChannel
       gate), cleared at every spatial teardown below.
       Nothing on the audio path reads it; the render thread
       reads it through the three getters at the end of this
       class. */
    private final VoiceParticipantRegistry participantRegistry = new VoiceParticipantRegistry();

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final Set<Integer> BLUETOOTH_DEVICE_TYPES = SetsKt.setOf(new Integer[]{7, 26, 27});

    /* JADX INFO: compiled from: WebRTCVoiceClient.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[VoiceAudioDevice.values().length];
            try {
                iArr[VoiceAudioDevice.Loudspeaker.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[VoiceAudioDevice.Bluetooth.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[VoiceConnectionState.values().length];
            try {
                iArr2[VoiceConnectionState.CONNECTED.ordinal()] = 1;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr2[VoiceConnectionState.CREATING_OFFER.ordinal()] = 2;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr2[VoiceConnectionState.WAITING_FOR_ANSWER.ordinal()] = 3;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr2[VoiceConnectionState.SETTING_ANSWER.ordinal()] = 4;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr2[VoiceConnectionState.WAITING_FOR_DATA_CHANNEL.ordinal()] = 5;
            } catch (NoSuchFieldError e7) {
            }
            try {
                iArr2[VoiceConnectionState.ERROR.ordinal()] = 6;
            } catch (NoSuchFieldError e8) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    @JvmStatic
    public static final boolean isSupported() {
        return INSTANCE.isSupported();
    }

    /* JADX WARN: Type inference failed for: r0v11, types: [com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient$scoReceiver$1] */
    public WebRTCVoiceClient(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.initialized = new AtomicBoolean(false);
        this.connections = new ConcurrentHashMap<>();
        BiMap<ChatterID, VoiceChannelInfo> biMapSynchronizedBiMap = Maps.synchronizedBiMap(HashBiMap.create());
        Intrinsics.checkNotNullExpressionValue(biMapSynchronizedBiMap, "synchronizedBiMap(...)");
        this.voiceChannels = biMapSynchronizedBiMap;
        this.userManager = new AtomicReference<>(null);
        Object systemService = this.context.getSystemService(MediaStreamTrack.AUDIO_TRACK_KIND);
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        this.audioManager = (AudioManager) systemService;
        this.bluetoothState = VoiceBluetoothState.Disconnected;
        this.scoReceiver = new BroadcastReceiver() { // from class: com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient$scoReceiver$1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context ctx, Intent intent) {
                VoiceBluetoothState voiceBluetoothState;
                if (intent == null) {
                    return;
                }
                int state = intent.getIntExtra("android.media.extra.SCO_AUDIO_STATE", -1);
                WebRTCVoiceClient webRTCVoiceClient = WebRTCVoiceClient.this;
                switch (state) {
                    case -1:
                        voiceBluetoothState = VoiceBluetoothState.Error;
                        break;
                    case 0:
                        voiceBluetoothState = VoiceBluetoothState.Disconnected;
                        break;
                    case 1:
                        voiceBluetoothState = VoiceBluetoothState.Active;
                        break;
                    case 2:
                        voiceBluetoothState = VoiceBluetoothState.Connecting;
                        break;
                    default:
                        voiceBluetoothState = VoiceBluetoothState.Disconnected;
                        break;
                }
                webRTCVoiceClient.bluetoothState = voiceBluetoothState;
                Debug.Printf("WebRTCVoice: Bluetooth SCO state changed to %s", WebRTCVoiceClient.this.bluetoothState);
                WebRTCVoiceClient.this.notifyAudioPropertiesChanged();
            }
        };
    }

    public final String getProvisionCapURL() {
        return this.provisionCapURL;
    }

    public final String getSignalingCapURL() {
        return this.signalingCapURL;
    }

    public final UUID getAgentUUID() {
        return this.agentUUID;
    }

    public final void initialize() {
        if (this.initialized.getAndSet(true)) {
            return;
        }
        PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(this.context).setFieldTrials("").createInitializationOptions());
        this.peerConnectionFactory = PeerConnectionFactory.builder().setOptions(new PeerConnectionFactory.Options()).createPeerConnectionFactory();
        MediaConstraints audioConstraints = new MediaConstraints();
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googEchoCancellation", "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googAutoGainControl", "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googNoiseSuppression", "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googHighpassFilter", "true"));
        PeerConnectionFactory peerConnectionFactory = this.peerConnectionFactory;
        this.audioSource = peerConnectionFactory != null ? peerConnectionFactory.createAudioSource(audioConstraints) : null;
        PeerConnectionFactory peerConnectionFactory2 = this.peerConnectionFactory;
        this.localAudioTrack = peerConnectionFactory2 != null ? peerConnectionFactory2.createAudioTrack("lumiya-mic", this.audioSource) : null;
        AudioTrack audioTrack = this.localAudioTrack;
        if (audioTrack != null) {
            // Build 7.9: honour the held mic state (default muted).
            audioTrack.setEnabled(this.micEnabled);
        }
        if (!this.scoReceiverRegistered) {
            this.context.registerReceiver(this.scoReceiver, new IntentFilter("android.media.ACTION_SCO_AUDIO_STATE_UPDATED"));
            this.scoReceiverRegistered = true;
        }
        Debug.Printf("WebRTCVoice: initialized PeerConnectionFactory", new Object[0]);
    }

    public final void setCredentials(String provisionURL, String signalingURL, UUID uuid) {
        Intrinsics.checkNotNullParameter(provisionURL, "provisionURL");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.provisionCapURL = provisionURL;
        this.signalingCapURL = signalingURL;
        this.agentUUID = uuid;
    }

    public final void setUserManager(UserManager userManager) {
        this.userManager.set(userManager);
    }

    public final void setListener(WebRTCVoiceClientListener listener) {
        this.listener = listener;
    }

    public final void login() {
        if (!this.initialized.get()) {
            initialize();
        }
        WebRTCVoiceClientListener webRTCVoiceClientListener = this.listener;
        // Build 7.9-diag (M1): the client fired its login callback.
        if (webRTCVoiceClientListener != null) {
            webRTCVoiceClientListener.onVoiceLoggedIn(this, true);
        }
    }

    public final void logout() {
        // BUILD 9.0-diag: the registry dies with the login;
        // staged here so the reason reads logout (the
        // disconnectAll below then clears an empty map,
        // silently).
        clearParticipantRegistry();
        disconnectAll();
        WebRTCVoiceClientListener webRTCVoiceClientListener = this.listener;
        if (webRTCVoiceClientListener != null) {
            webRTCVoiceClientListener.onVoiceLoggedIn(this, false);
        }
    }

    public final void addChannel(ChatterID chatterID, VoiceChannelInfo channelInfo) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Intrinsics.checkNotNullParameter(channelInfo, "channelInfo");
        this.voiceChannels.forcePut(chatterID, channelInfo);
    }

    public final void connectChannel(VoiceChannelInfo channelInfo, @Nullable String credentials) {
        PeerConnectionFactory factory;
        String key;
        UserManager um;
        Intrinsics.checkNotNullParameter(channelInfo, "channelInfo");
        String capURL = this.provisionCapURL;
        if (capURL == null || (factory = this.peerConnectionFactory) == null || (key = channelInfo.getVoiceChannelURI()) == null) {
            return;
        }
        if (this.connections.containsKey(key)) {
            Debug.Printf("WebRTCVoice: already connected to channel %s", key);
            return;
        }
        /* BUILD 9.162: Firestorm adhoc provision uses
           channel_type "multiagent" (never "adhoc"). */
        String channelType = channelInfo.getIsSpatial() ? "local" : "multiagent";
        /* Build 7.9 (voice parity audit rank 2): the parcel local ID
           arrives on the channel info itself (SLVoice builds spatial
           infos with VoiceChannelInfo.forParcel, threading its known
           currentParcelID). The pre-7.9 code string-parsed it out of
           the channel URI here -- for estate channels and any URI not
           shaped "<...>-<int>" that yielded null, and the provision
           request went out with no parcel_local_id. */
        Integer parcelLocalId = channelInfo.getIsSpatial() ? channelInfo.getParcelLocalId() : null;
        WebRTCVoiceConnection connection = new WebRTCVoiceConnection(factory, this.localAudioTrack, capURL, this.signalingCapURL, credentials, channelType, parcelLocalId, channelInfo.getIsSpatial(), this);
        if (!channelInfo.getIsSpatial()) {
            connection.setChannelId9162(key);
        }
        this.connections.put(key, connection);
        ChatterID chatterID = this.voiceChannels.inverse().get(channelInfo);
        if (chatterID != null && (um = this.userManager.get()) != null) {
            um.setVoiceChatInfo(chatterID, VoiceChatInfo.INSTANCE.create(VoiceChatInfo.VoiceChatState.Connecting, VoiceChatInfo.VoiceChatState.None, 0, null, channelInfo.getIsConference(), false));
        }
        connection.connect();
    }

    public final void disconnectChannel(VoiceChannelInfo channelInfo) {
        WebRTCVoiceConnection connection;
        UserManager um;
        Intrinsics.checkNotNullParameter(channelInfo, "channelInfo");
        String key = channelInfo.getVoiceChannelURI();
        if (key == null || (connection = this.connections.remove(key)) == null) {
            return;
        }
        connection.disconnect();
        // BUILD 9.0-diag: a spatial channel teardown (the
        // parcel-switch driver disconnects the old spatial
        // channel here) ends the registry's session; the
        // server re-sends joins on the next channel entry.
        if (channelInfo.getIsSpatial()) {
            clearParticipantRegistry();
        }
        ChatterID chatterID = this.voiceChannels.inverse().get(channelInfo);
        if (chatterID == null || (um = this.userManager.get()) == null) {
            return;
        }
        um.setVoiceChatInfo(chatterID, VoiceChatInfo.INSTANCE.empty());
    }

    public final void disconnectAll() {
        Object next;
        ChatterID chatterID;
        UserManager um;
        VoiceChannelInfo it;
        for (Map.Entry<String, WebRTCVoiceConnection> entry : this.connections.entrySet()) {
            String key = entry.getKey();
            WebRTCVoiceConnection connection = entry.getValue();
            connection.disconnect();
            Collection collectionValues = this.voiceChannels.values();
            Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
            Iterator it2 = collectionValues.iterator();
            do {
                if (!it2.hasNext()) {
                    next = null;
                    break;
                } else {
                    next = it2.next();
                    it = (VoiceChannelInfo) next;
                }
            } while (!Intrinsics.areEqual(it.getVoiceChannelURI(), key));
            VoiceChannelInfo channelInfo = (VoiceChannelInfo) next;
            if (channelInfo != null && (chatterID = this.voiceChannels.inverse().get(channelInfo)) != null && (um = this.userManager.get()) != null) {
                um.setVoiceChatInfo(chatterID, VoiceChatInfo.INSTANCE.empty());
            }
        }
        this.connections.clear();
        // BUILD 9.0-diag: every channel is down; the
        // registry's session is over.
        clearParticipantRegistry();
    }

    public final void enableMic(boolean enabled) {
        // Build 7.9: record the held state first (see the micEnabled
        // field comment), then apply it to the live track if any.
        this.micEnabled = enabled;
        AudioTrack audioTrack = this.localAudioTrack;
        if (audioTrack != null) {
            audioTrack.setEnabled(enabled);
        }
        // Build 7.9-diag (TALK): the mic state after application --
        // held state, live track presence and its enabled flag.
    }

    /* Build 7.9: the held mic state -- what the Talk toggle reads to
       draw its latched/selected state. */
    public final boolean isMicEnabled() {
        return this.micEnabled;
    }

    public final void setAudioDevice(VoiceAudioDevice device) {
        Intrinsics.checkNotNullParameter(device, "device");
        this.audioManager.setMode(3);
        if (Build.VERSION.SDK_INT >= 31) {
            setModernAudioDevice(device);
        } else {
            setLegacyAudioDevice(device);
        }
        notifyAudioPropertiesChanged();
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0093  */
    /* JADX WARN: Code duplicated, block: B:17:0x0099  */
    /* JADX WARN: Code duplicated, block: B:20:0x00a4  */
    /* JADX WARN: Code duplicated, block: B:23:0x00b2  */
    /* JADX WARN: Code duplicated, block: B:24:0x00b5  */
    private final void setModernAudioDevice(VoiceAudioDevice device) {
        Set preferredTypes;
        Object element$iv;
        AudioDeviceInfo route;
        VoiceBluetoothState voiceBluetoothState;
        AudioDeviceInfo it = null;
        switch (WhenMappings.$EnumSwitchMapping$0[device.ordinal()]) {
            case 1:
                preferredTypes = SetsKt.setOf(2);
                break;
            case 2:
                preferredTypes = SetsKt.setOf(new Integer[]{7, 26, 27});
                break;
            default:
                preferredTypes = SetsKt.setOf((Object[]) new Integer[]{1, 3, 4, 22});
                break;
        }
        Iterable availableCommunicationDevices = this.audioManager.getAvailableCommunicationDevices();
        Intrinsics.checkNotNullExpressionValue(availableCommunicationDevices, "getAvailableCommunicationDevices(...)");
        Iterable $this$firstOrNull$iv = availableCommunicationDevices;
        Iterator it2 = $this$firstOrNull$iv.iterator();
        do {
            if (it2.hasNext()) {
                element$iv = it2.next();
                it = (AudioDeviceInfo) element$iv;
            } else {
                element$iv = null;
            }
            route = (AudioDeviceInfo) element$iv;
            if (route != null) {
                this.audioManager.setCommunicationDevice(route);
            } else {
                this.audioManager.clearCommunicationDevice();
            }
            if (CollectionsKt.contains(BLUETOOTH_DEVICE_TYPES, route != null ? Integer.valueOf(route.getType()) : null)) {
                voiceBluetoothState = VoiceBluetoothState.Active;
            } else {
                voiceBluetoothState = VoiceBluetoothState.Disconnected;
            }
            this.bluetoothState = voiceBluetoothState;
        } while (it != null && !preferredTypes.contains(Integer.valueOf(it.getType())));
        route = (AudioDeviceInfo) element$iv;
        if (route != null) {
            this.audioManager.setCommunicationDevice(route);
        } else {
            this.audioManager.clearCommunicationDevice();
        }
        if (CollectionsKt.contains(BLUETOOTH_DEVICE_TYPES, route != null ? Integer.valueOf(route.getType()) : null)) {
            voiceBluetoothState = VoiceBluetoothState.Active;
        } else {
            voiceBluetoothState = VoiceBluetoothState.Disconnected;
        }
        this.bluetoothState = voiceBluetoothState;
    }

    private final void setLegacyAudioDevice(VoiceAudioDevice device) {
        switch (WhenMappings.$EnumSwitchMapping$0[device.ordinal()]) {
            case 1:
                this.audioManager.stopBluetoothSco();
                this.audioManager.setBluetoothScoOn(false);
                this.audioManager.setSpeakerphoneOn(true);
                break;
            case 2:
                this.audioManager.setSpeakerphoneOn(false);
                this.audioManager.startBluetoothSco();
                this.audioManager.setBluetoothScoOn(true);
                break;
            default:
                this.audioManager.setSpeakerphoneOn(false);
                this.audioManager.stopBluetoothSco();
                this.audioManager.setBluetoothScoOn(false);
                break;
        }
    }

    public final void setSpeakerVolume(float volume) {
        int maxVolume = this.audioManager.getStreamMaxVolume(0);
        this.audioManager.setStreamVolume(0, (int) (maxVolume * volume), 0);
        notifyAudioPropertiesChanged();
    }

    public final void updateSpatialPosition(VoiceChannelInfo channelInfo, Voice3DPosition position) {
        WebRTCVoiceConnection connection;
        Intrinsics.checkNotNullParameter(channelInfo, "channelInfo");
        Intrinsics.checkNotNullParameter(position, "position");
        String key = channelInfo.getVoiceChannelURI();
        if (key != null && (connection = this.connections.get(key)) != null && connection.getIsSpatial() && connection.getState() == VoiceConnectionState.CONNECTED) {
            connection.sendPositionUpdate(position);
        }
    }

    public final void terminateCall(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        VoiceChannelInfo channelInfo = this.voiceChannels.get(chatterID);
        if (channelInfo == null) {
            return;
        }
        disconnectChannel(channelInfo);
    }

    public final void dispose() {
        disconnectAll();
        if (this.scoReceiverRegistered) {
            this.context.unregisterReceiver(this.scoReceiver);
            this.scoReceiverRegistered = false;
        }
        resetAudioRouting();
        this.audioManager.setMode(0);
        AudioTrack audioTrack = this.localAudioTrack;
        if (audioTrack != null) {
            audioTrack.dispose();
        }
        this.localAudioTrack = null;
        AudioSource audioSource = this.audioSource;
        if (audioSource != null) {
            audioSource.dispose();
        }
        this.audioSource = null;
        PeerConnectionFactory peerConnectionFactory = this.peerConnectionFactory;
        if (peerConnectionFactory != null) {
            peerConnectionFactory.dispose();
        }
        this.peerConnectionFactory = null;
        this.initialized.set(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void notifyAudioPropertiesChanged() {
        UserManager um = this.userManager.get();
        if (um == null) {
            return;
        }
        float maxVolume = this.audioManager.getStreamMaxVolume(0);
        float currentVolume = this.audioManager.getStreamVolume(0);
        float volume = maxVolume > 0.0f ? currentVolume / maxVolume : 0.5f;
        um.setVoiceAudioProperties(new VoiceAudioProperties(volume, isSpeakerphoneActive(), this.bluetoothState));
    }

    private final boolean isSpeakerphoneActive() {
        if (Build.VERSION.SDK_INT >= 31) {
            AudioDeviceInfo communicationDevice = this.audioManager.getCommunicationDevice();
            return communicationDevice != null && communicationDevice.getType() == 2;
        }
        return this.audioManager.isSpeakerphoneOn();
    }

    private final void resetAudioRouting() {
        if (Build.VERSION.SDK_INT >= 31) {
            this.audioManager.clearCommunicationDevice();
        } else {
            this.audioManager.stopBluetoothSco();
            WebRTCVoiceClient $this$resetAudioRouting_u24lambda_u243 = this;
            $this$resetAudioRouting_u24lambda_u243.audioManager.setBluetoothScoOn(false);
            $this$resetAudioRouting_u24lambda_u243.audioManager.setSpeakerphoneOn(false);
        }
        this.bluetoothState = VoiceBluetoothState.Disconnected;
    }

    @Override // com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener
    public void onStateChanged(WebRTCVoiceConnection connection, VoiceConnectionState state) {
        Object next;
        String channelKey;
        Object next2;
        ChatterID chatterID;
        VoiceChatInfo.VoiceChatState chatState;
        VoiceChannelInfo it;
        Map.Entry it2;
        Intrinsics.checkNotNullParameter(connection, "connection");
        Intrinsics.checkNotNullParameter(state, "state");
        Set<Map.Entry<String, WebRTCVoiceConnection>> setEntrySet = this.connections.entrySet();
        Intrinsics.checkNotNullExpressionValue(setEntrySet, "<get-entries>(...)");
        Iterator<Map.Entry<String, WebRTCVoiceConnection>> it3 = setEntrySet.iterator();
        do {
            if (!it3.hasNext()) {
                next = null;
                break;
            } else {
                next = it3.next();
                it2 = (Map.Entry) next;
            }
        } while (!(it2.getValue() == connection));
        Map.Entry entry = (Map.Entry) next;
        if (entry == null || (channelKey = (String) entry.getKey()) == null) {
            return;
        }
        Collection collectionValues = this.voiceChannels.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        Iterator it4 = collectionValues.iterator();
        do {
            if (!it4.hasNext()) {
                next2 = null;
                break;
            } else {
                next2 = it4.next();
                it = (VoiceChannelInfo) next2;
            }
        } while (!Intrinsics.areEqual(it.getVoiceChannelURI(), channelKey));
        VoiceChannelInfo channelInfo = (VoiceChannelInfo) next2;
        if (channelInfo == null || (chatterID = this.voiceChannels.inverse().get(channelInfo)) == null) {
            return;
        }
        // BUILD 9.0-diag (voice-indicator-spec.md SS5.4):
        // registry lifecycle on the spatial connection's own
        // state edges. CONNECTED inserts SELF -- the wire
        // never sends our own "j" (log _49: self receives
        // only the "V" version entry and the "m" echo), so
        // the client's own join completion is the only place
        // self can enter the registry; the v1 draw skips
        // self regardless, the entry exists so the read API
        // is reference-true. ERROR ends the session.
        if (channelInfo.getIsSpatial()) {
            if (state == VoiceConnectionState.CONNECTED) {
                UUID self = this.agentUUID;
                if (self != null && this.participantRegistry.get(self) == null) {
                    this.participantRegistry.join(self);
                }
            } else if (state == VoiceConnectionState.ERROR) {
                clearParticipantRegistry();
            }
        }
        switch (WhenMappings.$EnumSwitchMapping$1[state.ordinal()]) {
            case 1:
                chatState = VoiceChatInfo.VoiceChatState.Active;
                break;
            case 2:
            case 3:
            case 4:
            case 5:
                chatState = VoiceChatInfo.VoiceChatState.Connecting;
                break;
            case 6:
                chatState = VoiceChatInfo.VoiceChatState.None;
                break;
            default:
                chatState = VoiceChatInfo.VoiceChatState.None;
                break;
        }
        AudioTrack audioTrack = this.localAudioTrack;
        boolean micActive = audioTrack != null ? audioTrack.enabled() : false;
        VoiceChatInfo chatInfo = VoiceChatInfo.INSTANCE.create(chatState, VoiceChatInfo.VoiceChatState.None, 0, null, channelInfo.getIsConference(), micActive);
        UserManager um = this.userManager.get();
        if (um != null) {
            um.setVoiceChatInfo(chatterID, chatInfo);
        }
        VoiceChannelStatus status = new VoiceChannelStatus(channelInfo, chatInfo, state == VoiceConnectionState.ERROR ? "WebRTC connection failed" : null);
        WebRTCVoiceClientListener webRTCVoiceClientListener = this.listener;
        if (webRTCVoiceClientListener != null) {
            webRTCVoiceClientListener.onVoiceChannelStatus(status);
        }
    }

    /* BUILD 9.0-diag (voice-indicator-spec.md SS5.4): the
       VoiceChannelInfo a connection belongs to, resolved
       exactly as onParticipantSpeaking resolves it below
       (connection -> its connections-map key -> the
       voiceChannels value carrying that channel URI), or
       null when the connection is unknown. The participant
       registry feed gates on the result's isSpatial -- the
       reference's inProximalChannel test. */
    private VoiceChannelInfo channelInfoForConnection(WebRTCVoiceConnection connection) {
        String channelKey = null;
        for (Map.Entry<String, WebRTCVoiceConnection> e : this.connections.entrySet()) {
            if (e.getValue() == connection) {
                channelKey = e.getKey();
                break;
            }
        }
        if (channelKey == null) {
            return null;
        }
        for (VoiceChannelInfo info : this.voiceChannels.values()) {
            if (Intrinsics.areEqual(info.getVoiceChannelURI(), channelKey)) {
                return info;
            }
        }
        return null;
    }

    private boolean isSpatialConnection(WebRTCVoiceConnection connection) {
        VoiceChannelInfo info = channelInfoForConnection(connection);
        return info != null && info.getIsSpatial();
    }

    /* BUILD 9.0: clear the participant registry at a
       spatial teardown. */
    private void clearParticipantRegistry() {
        this.participantRegistry.clear();
    }

    @Override // com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener
    public void onParticipantJoined(WebRTCVoiceConnection connection, UUID participantId) {
        Intrinsics.checkNotNullParameter(connection, "connection");
        Intrinsics.checkNotNullParameter(participantId, "participantId");
        Debug.Printf("WebRTCVoice: participant joined: %s", participantId);
        // BUILD 9.0-diag: registry feed (spatial only).
        if (isSpatialConnection(connection)) {
            this.participantRegistry.join(participantId);
        }
    }

    @Override // com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener
    public void onParticipantLeft(WebRTCVoiceConnection connection, UUID participantId) {
        Intrinsics.checkNotNullParameter(connection, "connection");
        Intrinsics.checkNotNullParameter(participantId, "participantId");
        Debug.Printf("WebRTCVoice: participant left: %s", participantId);
        // BUILD 9.0-diag: registry feed (spatial only).
        if (isSpatialConnection(connection)) {
            this.participantRegistry.leave(participantId);
        }
    }

    @Override // com.lumiyaviewer.lumiya.voice.webrtc.VoiceConnectionListener
    public void onParticipantSpeaking(WebRTCVoiceConnection connection, UUID participantId, boolean isSpeaking, float energy) {
        // BUILD 9.0: registry feed (spatial only), ahead of
        // the unchanged VoiceChatInfo publication below.
        if (isSpatialConnection(connection)) {
            this.participantRegistry.setSpeaking(participantId, isSpeaking, energy);
        }
        Object obj;
        Object next;
        String channelKey;
        ChatterID chatterID;
        UserManager um;
        Map.Entry it;
        Intrinsics.checkNotNullParameter(connection, "connection");
        Intrinsics.checkNotNullParameter(participantId, "participantId");
        Set<Map.Entry<String, WebRTCVoiceConnection>> setEntrySet = this.connections.entrySet();
        Intrinsics.checkNotNullExpressionValue(setEntrySet, "<get-entries>(...)");
        Iterator<Map.Entry<String, WebRTCVoiceConnection>> it2 = setEntrySet.iterator();
        do {
            obj = null;
            if (!it2.hasNext()) {
                next = null;
                break;
            } else {
                next = it2.next();
                it = (Map.Entry) next;
            }
        } while (!(it.getValue() == connection));
        Map.Entry entry = (Map.Entry) next;
        if (entry == null || (channelKey = (String) entry.getKey()) == null) {
            return;
        }
        Collection collectionValues = this.voiceChannels.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        for (Object obj2 : collectionValues) {
            VoiceChannelInfo it3 = (VoiceChannelInfo) obj2;
            if (Intrinsics.areEqual(it3.getVoiceChannelURI(), channelKey)) {
                obj = obj2;
                break;
            }
        }
        VoiceChannelInfo channelInfo = (VoiceChannelInfo) obj;
        if (channelInfo == null || (chatterID = this.voiceChannels.inverse().get(channelInfo)) == null || (um = this.userManager.get()) == null) {
            return;
        }
        AudioTrack audioTrack = this.localAudioTrack;
        boolean micActive = audioTrack != null ? audioTrack.enabled() : false;
        /* Build 7.9 (voice parity audit rank 6): the pre-7.9 code
           returned early unless isSpeaking, so a participant who
           stopped speaking left the speaking indicator stuck on
           forever -- the reference updates mIsSpeaking in both
           directions (llvoicewebrtc.cpp OnDataReceivedImpl). Publish
           the cleared state (no active speaker) on the stop edge. */
        if (isSpeaking) {
            um.setVoiceChatInfo(chatterID, VoiceChatInfo.INSTANCE.create(VoiceChatInfo.VoiceChatState.Active, VoiceChatInfo.VoiceChatState.Active, 1, participantId, channelInfo.getIsConference(), micActive));
        } else {
            um.setVoiceChatInfo(chatterID, VoiceChatInfo.INSTANCE.create(VoiceChatInfo.VoiceChatState.Active, VoiceChatInfo.VoiceChatState.Active, 0, null, channelInfo.getIsConference(), micActive));
        }
    }

    // BUILD 9.0-diag (voice-indicator-spec.md SS5.4): the
    // participant read API, mirroring LLVoiceClient's three
    // questions (getVoiceEnabled / getIsSpeaking /
    // getCurrentPower). Null-safe plain map reads -- the
    // render thread calls these per drawn avatar per frame.

    public final boolean isVoiceParticipant(UUID uuid) {
        return this.participantRegistry.get(uuid) != null;
    }

    public final boolean isParticipantSpeaking(UUID uuid) {
        VoiceParticipantRegistry.Participant p = this.participantRegistry.get(uuid);
        return p != null && p.speaking;
    }

    /** The participant's level while speaking, else 0 --
     *  the reference's getCurrentPower semantics. */
    public final float participantEnergy(UUID uuid) {
        VoiceParticipantRegistry.Participant p = this.participantRegistry.get(uuid);
        return p != null && p.speaking ? p.energy : 0.0f;
    }

    /** The registry itself (the rig reads it directly). */
    public final VoiceParticipantRegistry getParticipantRegistry() {
        return this.participantRegistry;
    }

    /* JADX INFO: compiled from: WebRTCVoiceClient.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0006\u001a\u00020\u0007H\u0007R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient$Companion;", "", "()V", "BLUETOOTH_DEVICE_TYPES", "", "", "isSupported", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final boolean isSupported() {
            return true;
        }
    }
}
