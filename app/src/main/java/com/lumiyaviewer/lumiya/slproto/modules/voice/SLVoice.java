package com.lumiyaviewer.lumiya.slproto.modules.voice;

import androidx.core.app.NotificationCompat;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatSystemMessageEvent;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUndefined;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUnknown;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceChannelStatus;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DPosition;
import com.lumiyaviewer.lumiya.voice.common.model.Voice3DVector;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceLoginInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLVoice.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000\u0086\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0012\b\u0016\u0018\u0000 F2\u00020\u0001:\u0001FB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010$\u001a\u00020%H\u0016J\b\u0010&\u001a\u0004\u0018\u00010\u000bJ\b\u0010'\u001a\u0004\u0018\u00010!J\u000e\u0010(\u001a\u00020\u00172\u0006\u0010)\u001a\u00020\u0014J\u0010\u0010*\u001a\u00020%2\u0006\u0010+\u001a\u00020,H\u0002J\u000e\u0010-\u001a\u00020%2\u0006\u0010.\u001a\u00020\u000bJ\u0010\u0010/\u001a\u00020%2\u0006\u00100\u001a\u000201H\u0007J\u000e\u00102\u001a\u00020%2\u0006\u0010)\u001a\u00020\u0014J\u0010\u00103\u001a\u00020%2\b\u00104\u001a\u0004\u0018\u000105J\u001a\u00106\u001a\u00020%2\u0006\u00107\u001a\u00020\r2\b\u00104\u001a\u0004\u0018\u000105H\u0002J\u000e\u00108\u001a\u00020%2\u0006\u0010+\u001a\u00020,J\b\u00109\u001a\u00020%H\u0002J\u0016\u0010:\u001a\u00020%2\u0006\u0010;\u001a\u00020#2\u0006\u0010<\u001a\u00020\u0017J\u0015\u0010=\u001a\u00020%2\b\u0010>\u001a\u0004\u0018\u00010\u0017¢\u0006\u0002\u0010?J\u0006\u0010@\u001a\u00020\u0017J\u000e\u0010A\u001a\u00020%2\u0006\u0010B\u001a\u00020\rJ\u0006\u0010C\u001a\u00020%J\u0006\u0010D\u001a\u00020%J\u000e\u0010E\u001a\u00020\u00172\u0006\u0010)\u001a\u00020\u0014R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00140\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00020\u001f\u0012\u0004\u0012\u00020\u00170\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\"\u001a\u0004\u0018\u00010#X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006G"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/voice/SLVoice;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "caps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "capURL", "", "chatSessionRequestURL", "connectedVoiceChannel", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChannelInfo;", "currentParcelID", "", "currentParcelVoiceChannel", "parcelVoiceCapURL", "parcelVoiceChannelLock", "", "requestedGroupChats", "", "Ljava/util/UUID;", "requestedParcelID", "shutdown", "", "signalingCapURL", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "voiceEnabled", "voiceLoggedIn", "voiceLoggedInSubscription", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "voiceLoginInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceLoginInfo;", "webRTCVoiceClient", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient;", "HandleCloseCircuit", "", "getCurrentParcelVoiceChannel", "getVoiceLoginInfo", "groupVoiceChatRequest", "uuid", "handleVoiceChannelStatus", "voiceChannelStatus", "Lcom/lumiyaviewer/lumiya/voice/common/messages/VoiceChannelStatus;", "nearbyVoiceChatRequest", "voiceChannelInfo", "onGlobalOptionsChanged", "globalOptionsChangedEvent", "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "onGroupSessionReady", "onParcelVoiceInfoResult", "lsdNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "onParcelVoiceResult", "parcelId", "onVoiceChannelStatus", "onVoiceEnabled", "onVoiceLoggedIn", "client", "loggedIn", "onVoiceLoginStatusChanged", "bool", "(Ljava/lang/Boolean;)V", "requestParcelVoiceInfo", "setCurrentParcel", "i", "updateSpatialVoicePosition", "updateVoiceEnabledStatus", "userVoiceChatRequest", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLVoice extends SLModule {
    private static final int INVALID_PARCEL_ID = -1;
    private final String capURL;
    private final String chatSessionRequestURL;
    private volatile VoiceChannelInfo connectedVoiceChannel;
    private int currentParcelID;
    private VoiceChannelInfo currentParcelVoiceChannel;
    private final String parcelVoiceCapURL;
    private final Object parcelVoiceChannelLock;
    private final Set<UUID> requestedGroupChats;
    private int requestedParcelID;
    private volatile boolean shutdown;
    private final String signalingCapURL;
    private final UserManager userManager;
    private volatile boolean voiceEnabled;
    private volatile boolean voiceLoggedIn;
    private final SubscriptionData<SubscriptionSingleKey, Boolean> voiceLoggedInSubscription;
    private volatile VoiceLoginInfo voiceLoginInfo;
    private volatile WebRTCVoiceClient webRTCVoiceClient;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLVoice(SLAgentCircuit agentCircuit, SLCaps caps) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(caps, "caps");
        this.currentParcelID = -1;
        this.parcelVoiceChannelLock = new Object();
        Set<UUID> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        this.requestedGroupChats = setSynchronizedSet;
        this.requestedParcelID = -1;
        this.voiceLoggedInSubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLVoice.voiceLoggedInSubscription$lambda$0(SLVoice.this, ((Boolean) obj).booleanValue());
            }
        }, null, 4, null);
        this.userManager = UserManager.INSTANCE.getUserManager(agentCircuit.getAgentUUID());
        this.capURL = caps.getCapability(SLCaps.SLCapability.ProvisionVoiceAccountRequest);
        this.parcelVoiceCapURL = caps.getCapability(SLCaps.SLCapability.ParcelVoiceInfoRequest);
        this.chatSessionRequestURL = caps.getCapability(SLCaps.SLCapability.ChatSessionRequest);
        this.signalingCapURL = caps.getCapability(SLCaps.SLCapability.VoiceSignalingRequest);
        if (this.userManager != null) {
            this.voiceLoggedInSubscription.subscribe(this.userManager.getVoiceLoggedIn(), SubscriptionSingleKey.Value);
        }
        if (this.capURL != null) {
            Debug.Printf("Voice cap: '%s'", this.capURL);
        } else {
            Debug.Printf("Voice cap not supported", new Object[0]);
        }
        if (this.signalingCapURL != null) {
            Debug.Printf("Voice signaling cap: '%s'", this.signalingCapURL);
        }
        EventBus.INSTANCE.getInstance().subscribe(this);
        updateVoiceEnabledStatus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceLoggedInSubscription$lambda$0(SLVoice this$0, boolean data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceLoginStatusChanged(Boolean.valueOf(data));
    }

    public final void onParcelVoiceInfoResult(LLSDNode lsdNode) {
        if (lsdNode != null) {
            try {
                Debug.Printf("SLVoice: parcel voice info '%s'", lsdNode.serializeToXML());
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }

    public final void onVoiceLoginStatusChanged(Boolean bool) {
        this.voiceLoggedIn = bool != null ? bool.booleanValue() : false;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        this.shutdown = true;
        this.voiceLoggedInSubscription.unsubscribe();
        WebRTCVoiceClient client = this.webRTCVoiceClient;
        if (client != null) {
            client.logout();
        }
        super.HandleCloseCircuit();
    }

    public final VoiceChannelInfo getCurrentParcelVoiceChannel() {
        VoiceChannelInfo voiceChannelInfo;
        synchronized (this.parcelVoiceChannelLock) {
            voiceChannelInfo = this.currentParcelVoiceChannel;
        }
        return voiceChannelInfo;
    }

    public final VoiceLoginInfo getVoiceLoginInfo() {
        return this.voiceLoginInfo;
    }

    public final boolean groupVoiceChatRequest(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (!this.voiceEnabled || !this.voiceLoggedIn || this.chatSessionRequestURL == null) {
            return false;
        }
        this.requestedGroupChats.add(uuid);
        getAgentCircuit().StartGroupSessionForVoice(uuid);
        return true;
    }

    private final void onParcelVoiceResult(int parcelId, LLSDNode lsdNode) {
        boolean changed;
        VoiceChannelInfo voiceChannelInfo;
        this.currentParcelID = parcelId;
        if (lsdNode != null) {
            synchronized (this.parcelVoiceChannelLock) {
                try {
                    String channelUri = lsdNode.byKey("voice_credentials").byKey("channel_uri").asString();
                    voiceChannelInfo = new VoiceChannelInfo(channelUri, true, true);
                } catch (LLSDException e) {
                    Debug.Printf("Voice: error retrieving parcel voice info for %d (%s)", Integer.valueOf(parcelId), e.getMessage());
                    voiceChannelInfo = null;
                }
                VoiceChannelInfo voiceChannelInfo2 = voiceChannelInfo;
                if (Objects.equal(this.currentParcelVoiceChannel, voiceChannelInfo2)) {
                    changed = false;
                } else {
                    this.currentParcelVoiceChannel = voiceChannelInfo2;
                    changed = true;
                }
                Unit unit = Unit.INSTANCE;
            }
        } else {
            Debug.Printf("Voice: error retrieving parcel voice info for %d", Integer.valueOf(parcelId));
            changed = false;
        }
        if (changed) {
            SLModules modules = getAgentCircuit().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getMinimap().requestUpdateAvatarParcelData();
        }
    }

    private final void onVoiceEnabled() {
        this.voiceEnabled = GlobalOptions.INSTANCE.getInstance().getVoiceEnabled();
        if (!this.voiceEnabled) {
            GridConnectionService serviceInstance2 = GridConnectionService.INSTANCE.getServiceInstance();
            if (serviceInstance2 != null) {
                serviceInstance2.stopVoice();
                return;
            }
            return;
        }
        if (this.voiceLoginInfo == null && this.capURL != null) {
            VoiceLoginInfo loginInfo = new VoiceLoginInfo(getAgentCircuit().getAgentUUID(), "webrtc", this.capURL, this.signalingCapURL);
            this.voiceLoginInfo = loginInfo;
            GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
            if (serviceInstance != null) {
                UserManager userManager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getAgentUUID());
                Intrinsics.checkNotNull(userManager);
                serviceInstance.startVoice(loginInfo, userManager);
            }
        }
    }

    public final void nearbyVoiceChatRequest(VoiceChannelInfo voiceChannelInfo) {
        Intrinsics.checkNotNullParameter(voiceChannelInfo, "voiceChannelInfo");
        WebRTCVoiceClient client = this.webRTCVoiceClient;
        if (this.voiceEnabled && this.voiceLoggedIn && client != null) {
            ChatterID.Companion companion = ChatterID.INSTANCE;
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            client.addChannel(companion.getLocalChatterID(userManager.getUserID()), voiceChannelInfo);
            client.connectChannel(voiceChannelInfo, null);
        }
    }

    @EventHandler
    public final void onGlobalOptionsChanged(GlobalOptions.GlobalOptionsChangedEvent globalOptionsChangedEvent) {
        Intrinsics.checkNotNullParameter(globalOptionsChangedEvent, "globalOptionsChangedEvent");
        updateVoiceEnabledStatus();
    }

    public final void onGroupSessionReady(final UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (!this.requestedGroupChats.remove(uuid) || this.chatSessionRequestURL == null) {
            return;
        }
        String str = this.chatSessionRequestURL;
        Intrinsics.checkNotNull(str);
        new LLSDXMLAsyncRequest(str, new LLSDMap(new LLSDMap.LLSDMapEntry("method", new LLSDString(NotificationCompat.CATEGORY_CALL)), new LLSDMap.LLSDMapEntry("session-id", new LLSDUUID(uuid))), new LLSDXMLAsyncRequest.LLSDXMLResultListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda5
            @Override // com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest.LLSDXMLResultListener
            public final void onLLSDXMLResult(LLSDNode lLSDNode) {
                SLVoice.onGroupSessionReady$lambda$3(SLVoice.this, uuid, lLSDNode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onGroupSessionReady$lambda$3(SLVoice this$0, UUID uuid, LLSDNode lsdNode) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        ChatterID.Companion companion = ChatterID.INSTANCE;
        UserManager userManager = this$0.userManager;
        Intrinsics.checkNotNull(userManager);
        ChatterID.ChatterIDGroup groupChatterID = companion.getGroupChatterID(userManager.getUserID(), uuid);
        try {
            if (lsdNode == null) {
                throw new LLSDException("Null result");
            }
            String channelUri = lsdNode.byKey("voice_credentials").byKey("channel_uri").asString();
            String channelCredentials = lsdNode.byKey("voice_credentials").byKey("channel_credentials").asString();
            WebRTCVoiceClient client = this$0.webRTCVoiceClient;
            if (this$0.voiceEnabled && this$0.voiceLoggedIn && client != null) {
                VoiceChannelInfo voiceChannelInfo = new VoiceChannelInfo(channelUri, false, true);
                client.addChannel(groupChatterID, voiceChannelInfo);
                client.connectChannel(voiceChannelInfo, channelCredentials);
            }
        } catch (LLSDException e) {
            ChatMessageSourceUnknown companion2 = ChatMessageSourceUnknown.INSTANCE.getInstance();
            UserManager userManager2 = this$0.userManager;
            Intrinsics.checkNotNull(userManager2);
            UUID userID = userManager2.getUserID();
            String string = LumiyaApp.INSTANCE.getContext().getString(R.string.failed_to_connect_group_voice);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            this$0.getAgentCircuit().HandleChatEvent(groupChatterID, new SLChatSystemMessageEvent(companion2, userID, string), false);
            Debug.Warning(e);
        }
    }

    public final void onVoiceChannelStatus(final VoiceChannelStatus voiceChannelStatus) {
        Intrinsics.checkNotNullParameter(voiceChannelStatus, "voiceChannelStatus");
        getAgentCircuit().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SLVoice.onVoiceChannelStatus$lambda$4(SLVoice.this, voiceChannelStatus);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onVoiceChannelStatus$lambda$4(SLVoice this$0, VoiceChannelStatus voiceChannelStatus) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(voiceChannelStatus, "$voiceChannelStatus");
        this$0.handleVoiceChannelStatus(voiceChannelStatus);
    }

    private final void handleVoiceChannelStatus(VoiceChannelStatus voiceChannelStatus) {
        if (voiceChannelStatus.errorMessage != null) {
            if (this.connectedVoiceChannel != null) {
                VoiceChannelInfo voiceChannelInfo = this.connectedVoiceChannel;
                Intrinsics.checkNotNull(voiceChannelInfo);
                if (!Objects.equal(voiceChannelInfo.getVoiceChannelURI(), voiceChannelStatus.channelInfo.getVoiceChannelURI())) {
                    return;
                }
                this.connectedVoiceChannel = null;
                return;
            }
            return;
        }
        if (voiceChannelStatus.chatInfo.getState() == VoiceChatInfo.VoiceChatState.None) {
            if (this.connectedVoiceChannel != null) {
                VoiceChannelInfo voiceChannelInfo2 = this.connectedVoiceChannel;
                Intrinsics.checkNotNull(voiceChannelInfo2);
                if (!Objects.equal(voiceChannelInfo2.getVoiceChannelURI(), voiceChannelStatus.channelInfo.getVoiceChannelURI())) {
                    return;
                }
                this.connectedVoiceChannel = null;
                return;
            }
            return;
        }
        if (voiceChannelStatus.chatInfo.getState() == VoiceChatInfo.VoiceChatState.Active) {
            this.connectedVoiceChannel = voiceChannelStatus.channelInfo;
            if (this.voiceLoggedIn && voiceChannelStatus.channelInfo.getIsSpatial()) {
                updateSpatialVoicePosition();
            }
        }
    }

    public final void onVoiceLoggedIn(final WebRTCVoiceClient client, final boolean loggedIn) {
        Intrinsics.checkNotNullParameter(client, "client");
        getAgentCircuit().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                SLVoice.onVoiceLoggedIn$lambda$5(loggedIn, SLVoice.this, client);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onVoiceLoggedIn$lambda$5(boolean $loggedIn, SLVoice this$0, WebRTCVoiceClient client) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(client, "$client");
        if ($loggedIn) {
            this$0.webRTCVoiceClient = client;
        } else {
            this$0.webRTCVoiceClient = null;
            this$0.connectedVoiceChannel = null;
        }
    }

    public final boolean requestParcelVoiceInfo() {
        if (this.parcelVoiceCapURL == null) {
            return false;
        }
        new LLSDXMLAsyncRequest(this.parcelVoiceCapURL, new LLSDUndefined(), new LLSDXMLAsyncRequest.LLSDXMLResultListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda6
            @Override // com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest.LLSDXMLResultListener
            public final void onLLSDXMLResult(LLSDNode lLSDNode) {
                SLVoice.requestParcelVoiceInfo$lambda$6(SLVoice.this, lLSDNode);
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestParcelVoiceInfo$lambda$6(SLVoice this$0, LLSDNode lLSDNode) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onParcelVoiceInfoResult(lLSDNode);
    }

    public final void setCurrentParcel(final int i) {
        boolean z = false;
        synchronized (this.parcelVoiceChannelLock) {
            if (this.parcelVoiceCapURL != null && this.capURL != null && this.requestedParcelID != i) {
                this.requestedParcelID = i;
                z = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (z) {
            String str = this.parcelVoiceCapURL;
            Intrinsics.checkNotNull(str);
            new LLSDXMLAsyncRequest(str, new LLSDUndefined(), new LLSDXMLAsyncRequest.LLSDXMLResultListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda4
                @Override // com.lumiyaviewer.lumiya.slproto.https.LLSDXMLAsyncRequest.LLSDXMLResultListener
                public final void onLLSDXMLResult(LLSDNode lLSDNode) {
                    SLVoice.setCurrentParcel$lambda$8(SLVoice.this, i, lLSDNode);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setCurrentParcel$lambda$8(SLVoice this$0, int $i, LLSDNode lLSDNode) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onParcelVoiceResult($i, lLSDNode);
    }

    public final void updateSpatialVoicePosition() {
        WebRTCVoiceClient client = this.webRTCVoiceClient;
        VoiceChannelInfo voiceChannelInfo = this.connectedVoiceChannel;
        if (client == null || voiceChannelInfo == null || !voiceChannelInfo.getIsSpatial()) {
            return;
        }
        LLVector3d agentGlobalPosition = getAgentCircuit().getAgentGlobalPosition();
        SLModules modules = getAgentCircuit().getModules();
        if (agentGlobalPosition == null || modules == null) {
            return;
        }
        float agentHeading = modules.getAvatarControl().getAgentHeading() * 0.017453292f;
        float cos = (float) Math.cos(agentHeading);
        float sin = (float) Math.sin(agentHeading);
        Voice3DPosition voice3DPosition = new Voice3DPosition(Voice3DVector.INSTANCE.fromLLCoords((float) agentGlobalPosition.x, (float) agentGlobalPosition.y, (float) agentGlobalPosition.z), new Voice3DVector(0.0f, 0.0f, 0.0f), Voice3DVector.INSTANCE.fromLLCoords(cos, sin, 0.0f), Voice3DVector.INSTANCE.fromLLCoords(0.0f, 0.0f, 1.0f), Voice3DVector.INSTANCE.fromLLCoords(-sin, cos, 0.0f));
        client.updateSpatialPosition(voiceChannelInfo, voice3DPosition);
    }

    public final void updateVoiceEnabledStatus() {
        UIThreadExecutor.INSTANCE.getInstance().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                SLVoice.updateVoiceEnabledStatus$lambda$9(SLVoice.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateVoiceEnabledStatus$lambda$9(SLVoice this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceEnabled();
    }

    public final boolean userVoiceChatRequest(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        WebRTCVoiceClient client = this.webRTCVoiceClient;
        VoiceLoginInfo loginInfo = this.voiceLoginInfo;
        if (!this.voiceEnabled || !this.voiceLoggedIn || client == null || loginInfo == null || this.userManager == null) {
            return false;
        }
        VoiceChannelInfo voiceChannelInfo = VoiceChannelInfo.INSTANCE.forUser(uuid);
        client.addChannel(ChatterID.INSTANCE.getUserChatterID(this.userManager.getUserID(), uuid), voiceChannelInfo);
        client.connectChannel(voiceChannelInfo, null);
        return true;
    }
}
