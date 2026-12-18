package com.lumiyaviewer.lumiya.slproto.modules;

import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.AsyncLimitsRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.SLMessageEventListener;
import com.lumiyaviewer.lumiya.slproto.caps.SLCapEventQueue;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.handler.SLEventQueueMessageHandler;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDInt;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.messages.AgentDataUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AgentDataUpdateRequest;
import com.lumiyaviewer.lumiya.slproto.messages.AgentGroupDataUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarGroupsReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarNotesReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarNotesUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPicksReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesRequest;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.PickDelete;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoReply;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoUpdate;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AgentGroupDataInfo;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.manager.AvatarPickKey;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLUserProfiles.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0094\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0017\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u0000 J2\u00020\u0001:\u0001JB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020\tJ\u0010\u0010%\u001a\u00020#2\u0006\u0010&\u001a\u00020\fH\u0007J\u0010\u0010'\u001a\u00020#2\u0006\u0010(\u001a\u00020)H\u0007J\u0010\u0010'\u001a\u00020#2\u0006\u0010*\u001a\u00020+H\u0007J\u0010\u0010,\u001a\u00020#2\u0006\u0010(\u001a\u00020)H\u0007J\u0010\u0010,\u001a\u00020#2\u0006\u0010-\u001a\u00020.H\u0007J\u0010\u0010/\u001a\u00020#2\u0006\u00100\u001a\u00020\u0011H\u0007J\u0010\u00101\u001a\u00020#2\u0006\u00102\u001a\u00020\u0018H\u0007J\u0010\u00103\u001a\u00020#2\u0006\u00104\u001a\u00020\u001bH\u0007J\b\u00105\u001a\u00020#H\u0016J\b\u00106\u001a\u00020#H\u0016J\u0010\u00107\u001a\u00020#2\u0006\u00108\u001a\u00020\u0015H\u0007J\u0016\u00109\u001a\u00020#2\u0006\u0010$\u001a\u00020\t2\u0006\u0010:\u001a\u00020\u001fJ\u0006\u0010;\u001a\u00020\u001dJ>\u0010<\u001a\u00020#2\u0006\u0010$\u001a\u00020\t2\u0006\u0010=\u001a\u00020\t2\u0006\u0010:\u001a\u00020\u001f2\u0006\u0010>\u001a\u00020\u001f2\u0006\u0010?\u001a\u00020\u001d2\u0006\u0010@\u001a\u00020\u001d2\u0006\u0010A\u001a\u00020\u001fJN\u0010B\u001a\u00020#2\u0006\u0010$\u001a\u00020\t2\u0006\u0010=\u001a\u00020\t2\u0006\u0010C\u001a\u00020\t2\u0006\u0010:\u001a\u00020\u001f2\u0006\u0010>\u001a\u00020\u001f2\u0006\u0010D\u001a\u00020\t2\u0006\u0010E\u001a\u00020F2\u0006\u0010G\u001a\u00020H2\u0006\u0010?\u001a\u00020\u001dJ\u0006\u0010I\u001a\u00020#R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\n\u001a\u0010\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u0010\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u000e\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0010\u001a\u0010\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u0011\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00130\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u0015\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0017\u001a\u0010\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u001a\u001a\u0010\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u001b\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006K"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLUserProfiles;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "caps", "Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/caps/SLCaps;)V", "agentDataUpdateRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Ljava/util/UUID;", "agentDataUpdateResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentDataUpdate;", "avatarGroupListsResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "avatarNotesRequestHandler", "avatarNotesResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarNotesReply;", "avatarPickInfosRequestHandler", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "avatarPickInfosResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/PickInfoReply;", "avatarPicksRequestHandler", "avatarPicksResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPicksReply;", "avatarPropertiesRequestHandler", "avatarPropertiesResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "requestedNewGroupData", "", "setHomeLocationCap", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "DeletePick", "", "uuid", "HandleAgentDataUpdate", "agentDataUpdate", "HandleAgentGroupDataUpdate", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "agentGroupDataUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentGroupDataUpdate;", "HandleAvatarGroupsReply", "avatarGroupsReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply;", "HandleAvatarNotesReply", "avatarNotesReply", "HandleAvatarPicksReply", "avatarPicksReply", "HandleAvatarPropertiesReply", "avatarPropertiesReply", "HandleCircuitReady", "HandleCloseCircuit", "HandlePickInfoReply", "pickInfoReply", "SaveUserNotes", "str", "SetHomeLocation", "UpdateAvatarProperties", "uuid2", "str2", "z", "z2", "str3", "UpdatePickInfo", "uuid3", "uuid4", "lLVector3d", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3d;", "i", "", "requestAgentDataUpdate", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLUserProfiles extends SLModule {
    public static final int AVATAR_AGEVERIFIED = 32;
    public static final int AVATAR_ALLOW_PUBLISH = 1;
    public static final int AVATAR_IDENTIFIED = 4;
    public static final int AVATAR_MATURE_PUBLISH = 2;
    public static final int AVATAR_ONLINE = 16;
    public static final int AVATAR_TRANSACTED = 8;
    private final RequestHandler<UUID> agentDataUpdateRequestHandler;
    private ResultHandler<UUID, AgentDataUpdate> agentDataUpdateResultHandler;
    private ResultHandler<UUID, AvatarGroupList> avatarGroupListsResultHandler;
    private final RequestHandler<UUID> avatarNotesRequestHandler;
    private ResultHandler<UUID, AvatarNotesReply> avatarNotesResultHandler;
    private final RequestHandler<AvatarPickKey> avatarPickInfosRequestHandler;
    private ResultHandler<AvatarPickKey, PickInfoReply> avatarPickInfosResultHandler;
    private final RequestHandler<UUID> avatarPicksRequestHandler;
    private ResultHandler<UUID, AvatarPicksReply> avatarPicksResultHandler;
    private final RequestHandler<UUID> avatarPropertiesRequestHandler;
    private ResultHandler<UUID, AvatarPropertiesReply> avatarPropertiesResultHandler;
    private boolean requestedNewGroupData;
    /* BUILD 9.63: AgentProfile cap overlay (see
     * AgentProfileOverlay). Caps may not be ready at module
     * construction, so the URL is looked up per request. */
    private final SLCaps caps;
    private static final long AGENT_PROFILE_TIMEOUT_MS = 5000L;
    private static final ScheduledExecutorService PROFILE_TIMEOUTS =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread th = new Thread(r, "AgentProfileTimeout");
                th.setDaemon(true);
                return th;
            });
    private final ConcurrentHashMap<UUID, PendingProfile> pendingProfiles =
            new ConcurrentHashMap<>();

    private static final class PendingProfile {
        AvatarPropertiesReply legacy;
        LLSDNode capNode;
        boolean capDone;
        boolean delivered;
        ScheduledFuture<?> timeout;
    }
    private final String setHomeLocationCap;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLUserProfiles(SLAgentCircuit agentCircuit, SLCaps caps) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(caps, "caps");
        this.agentDataUpdateRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles$agentDataUpdateRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                SLUserProfiles.this.requestAgentDataUpdate();
            }
        }, false, 3, 15000L);
        this.avatarNotesRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles$avatarNotesRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                SLAgentCircuit agentCircuit2 = SLUserProfiles.this.getAgentCircuit();
                String string = uuid.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                agentCircuit2.SendGenericMessage("avatarnotesrequest", new String[]{string});
            }
        }, false, 3, 15000L);
        this.avatarPickInfosRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<AvatarPickKey>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles$avatarPickInfosRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(AvatarPickKey avatarPickKey) {
                Intrinsics.checkNotNullParameter(avatarPickKey, "avatarPickKey");
                SLAgentCircuit agentCircuit2 = SLUserProfiles.this.getAgentCircuit();
                String string = avatarPickKey.avatarID.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                String string2 = avatarPickKey.pickID.toString();
                Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
                agentCircuit2.SendGenericMessage("pickinforequest", new String[]{string, string2});
            }
        }, false, 3, 15000L);
        this.avatarPicksRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles$avatarPicksRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                SLAgentCircuit agentCircuit2 = SLUserProfiles.this.getAgentCircuit();
                String string = uuid.toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                agentCircuit2.SendGenericMessage("avatarpicksrequest", new String[]{string});
            }
        }, false, 3, 15000L);
        this.avatarPropertiesRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles$avatarPropertiesRequestHandler$1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID uuid) {
                Intrinsics.checkNotNullParameter(uuid, "uuid");
                Debug.Printf("AvatarGroupList: Requesting avatar properties for %s", uuid.toString());
                AvatarPropertiesRequest avatarPropertiesRequest = new AvatarPropertiesRequest();
                avatarPropertiesRequest.AgentData_Field.AgentID = SLUserProfiles.this.getCircuitInfoField().agentID;
                avatarPropertiesRequest.AgentData_Field.SessionID = SLUserProfiles.this.getCircuitInfoField().sessionID;
                avatarPropertiesRequest.AgentData_Field.AvatarID = uuid;
                avatarPropertiesRequest.setReliable(true);
                SLUserProfiles.this.SendMessage(avatarPropertiesRequest);
                SLUserProfiles.this.fetchAgentProfile(uuid);
                if (Intrinsics.areEqual(uuid, SLUserProfiles.this.getCircuitInfoField().agentID)) {
                    SLUserProfiles.this.requestAgentDataUpdate();
                }
            }
        }, false, 3, 15000L);
        this.userManager = UserManager.INSTANCE.getUserManager(getCircuitInfoField().agentID);
        this.caps = caps;
        this.setHomeLocationCap = caps.getCapability(SLCaps.SLCapability.HomeLocation);
    }

    public final void DeletePick(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        PickDelete pickDelete = new PickDelete();
        pickDelete.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        pickDelete.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        pickDelete.Data_Field.PickID = uuid;
        pickDelete.setReliable(true);
        pickDelete.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles.DeletePick.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                super.onMessageAcknowledged(sLMessage);
                UserManager um = SLUserProfiles.this.userManager;
                if (um != null) {
                    um.getAvatarPicks().requestUpdate(um.getUserID());
                }
            }
        });
        SendMessage(pickDelete);
    }

    @SLMessageHandler
    public final void HandleAgentDataUpdate(AgentDataUpdate agentDataUpdate) {
        Intrinsics.checkNotNullParameter(agentDataUpdate, "agentDataUpdate");
        if (this.agentDataUpdateResultHandler != null) {
            ResultHandler<UUID, AgentDataUpdate> resultHandler = this.agentDataUpdateResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = agentDataUpdate.AgentData_Field.AgentID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, agentDataUpdate);
        }
    }

    @SLEventQueueMessageHandler(eventName = SLCapEventQueue.CapsEventType.AgentGroupDataUpdate)
    public final void HandleAgentGroupDataUpdate(LLSDNode lLSDNode) {
        Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        try {
            AgentGroupDataInfo agentGroupDataInfo = (AgentGroupDataInfo) lLSDNode.toObject(AgentGroupDataInfo.class);
            if (this.avatarGroupListsResultHandler != null) {
                AvatarGroupList avatarGroupList = new AvatarGroupList(agentGroupDataInfo);
                ResultHandler<UUID, AvatarGroupList> resultHandler = this.avatarGroupListsResultHandler;
                Intrinsics.checkNotNull(resultHandler);
                UUID uuid = avatarGroupList.avatarID;
                Intrinsics.checkNotNull(uuid);
                resultHandler.onResultData(uuid, avatarGroupList);
                if (!avatarGroupList.newGroupDataValid && !this.requestedNewGroupData) {
                    this.requestedNewGroupData = true;
                    requestAgentDataUpdate();
                }
            }
        } catch (LLSDException e) {
            Debug.Warning(e);
        }
    }

    @SLMessageHandler
    public final void HandleAgentGroupDataUpdate(AgentGroupDataUpdate agentGroupDataUpdate) {
        Intrinsics.checkNotNullParameter(agentGroupDataUpdate, "agentGroupDataUpdate");
        if (this.avatarGroupListsResultHandler != null) {
            AvatarGroupList avatarGroupList = new AvatarGroupList(agentGroupDataUpdate);
            ResultHandler<UUID, AvatarGroupList> resultHandler = this.avatarGroupListsResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = avatarGroupList.avatarID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, avatarGroupList);
        }
    }

    @SLEventQueueMessageHandler(eventName = SLCapEventQueue.CapsEventType.AvatarGroupsReply)
    public final void HandleAvatarGroupsReply(LLSDNode lLSDNode) {
        Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        try {
            AgentGroupDataInfo agentGroupDataInfo = (AgentGroupDataInfo) lLSDNode.toObject(AgentGroupDataInfo.class);
            if (this.avatarGroupListsResultHandler != null) {
                AvatarGroupList avatarGroupList = new AvatarGroupList(agentGroupDataInfo);
                if (Objects.equal(avatarGroupList.avatarID, getCircuitInfoField().agentID)) {
                    return;
                }
                ResultHandler<UUID, AvatarGroupList> resultHandler = this.avatarGroupListsResultHandler;
                Intrinsics.checkNotNull(resultHandler);
                UUID uuid = avatarGroupList.avatarID;
                Intrinsics.checkNotNull(uuid);
                resultHandler.onResultData(uuid, avatarGroupList);
            }
        } catch (LLSDException e) {
            e.printStackTrace();
        }
    }

    @SLMessageHandler
    public final void HandleAvatarGroupsReply(AvatarGroupsReply avatarGroupsReply) {
        Intrinsics.checkNotNullParameter(avatarGroupsReply, "avatarGroupsReply");
        if (Objects.equal(avatarGroupsReply.AgentData_Field.AvatarID, getCircuitInfoField().agentID) || this.avatarGroupListsResultHandler == null) {
            return;
        }
        AvatarGroupList avatarGroupList = new AvatarGroupList(avatarGroupsReply);
        ResultHandler<UUID, AvatarGroupList> resultHandler = this.avatarGroupListsResultHandler;
        Intrinsics.checkNotNull(resultHandler);
        UUID uuid = avatarGroupList.avatarID;
        Intrinsics.checkNotNull(uuid);
        resultHandler.onResultData(uuid, avatarGroupList);
    }

    @SLMessageHandler
    public final void HandleAvatarNotesReply(AvatarNotesReply avatarNotesReply) {
        Intrinsics.checkNotNullParameter(avatarNotesReply, "avatarNotesReply");
        if (this.avatarNotesResultHandler != null) {
            ResultHandler<UUID, AvatarNotesReply> resultHandler = this.avatarNotesResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = avatarNotesReply.Data_Field.TargetID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, avatarNotesReply);
        }
    }

    @SLMessageHandler
    public final void HandleAvatarPicksReply(AvatarPicksReply avatarPicksReply) {
        Intrinsics.checkNotNullParameter(avatarPicksReply, "avatarPicksReply");
        if (this.avatarPicksResultHandler != null) {
            ResultHandler<UUID, AvatarPicksReply> resultHandler = this.avatarPicksResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = avatarPicksReply.AgentData_Field.TargetID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, avatarPicksReply);
        }
    }

    @SLMessageHandler
    public final void HandleAvatarPropertiesReply(AvatarPropertiesReply avatarPropertiesReply) {
        Intrinsics.checkNotNullParameter(avatarPropertiesReply, "avatarPropertiesReply");
        UUID uuid = avatarPropertiesReply.AgentData_Field.AvatarID;
        Intrinsics.checkNotNull(uuid);
        PendingProfile pending = this.pendingProfiles.get(uuid);
        if (pending != null) {
            synchronized (pending) {
                if (!pending.delivered) {
                    pending.legacy = avatarPropertiesReply;
                    if (!pending.capDone) {
                        /* Merge-hold: wait for the cap (timeout
                         * fallback delivers legacy alone). */
                        return;
                    }
                }
            }
            deliverPendingProfile(uuid, pending);
            return;
        }
        deliverAvatarProperties(uuid, avatarPropertiesReply);
    }

    private void deliverAvatarProperties(UUID uuid, AvatarPropertiesReply reply) {
        if (this.avatarPropertiesResultHandler != null) {
            this.avatarPropertiesResultHandler.onResultData(uuid, reply);
        }
    }

    /* BUILD 9.63: GET AgentProfile cap/<uuid> on the HTTP
     * executor (never the circuit thread). No cap (OpenSim)
     * = legacy only, exactly as before. */
    private void fetchAgentProfile(final UUID uuid) {
        final String cap = this.caps == null ? null
                : this.caps.getCapability(SLCaps.SLCapability.AgentProfile);
        if (cap == null) {
            return;
        }
        final PendingProfile pending = new PendingProfile();
        if (this.pendingProfiles.putIfAbsent(uuid, pending) != null) {
            return; // fetch already in flight for this avatar
        }
        pending.timeout = PROFILE_TIMEOUTS.schedule(new Runnable() {
            @Override public void run() {
                deliverPendingProfile(uuid, pending);
            }
        }, AGENT_PROFILE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        GenericHTTPExecutor.getInstance().execute(new Runnable() {
            @Override public void run() {
                LLSDNode node = null;
                try {
                    node = new LLSDXMLRequest().PerformRequest(
                            cap + "/" + uuid.toString(), null);
                } catch (Exception e) {
                    Debug.Warning(e);
                }
                synchronized (pending) {
                    pending.capNode = node;
                    pending.capDone = true;
                    if (pending.legacy == null && !pending.delivered) {
                        return; // legacy (or timeout) delivers
                    }
                }
                deliverPendingProfile(uuid, pending);
            }
        });
    }

    private void deliverPendingProfile(UUID uuid, PendingProfile pending) {
        AvatarPropertiesReply reply;
        synchronized (pending) {
            if (pending.delivered) {
                return;
            }
            pending.delivered = true;
            reply = pending.legacy;
            if (reply != null && pending.capNode != null) {
                AgentProfileOverlay.applyCapTexts(reply, pending.capNode, uuid);
            }
        }
        this.pendingProfiles.remove(uuid, pending);
        if (pending.timeout != null) {
            pending.timeout.cancel(false);
        }
        if (reply != null) {
            deliverAvatarProperties(uuid, reply);
        }
    }

    public final String agentProfileCap() {
        return this.caps == null ? null
                : this.caps.getCapability(SLCaps.SLCapability.AgentProfile);
    }

    /* BUILD 9.63: single-field AgentProfile PUT save. Returns
     * false when the cap is absent (caller uses the UDP
     * fallback, which trims long text -- OpenSim only). */
    public final boolean PutAvatarAboutText(final boolean firstLife, String text) {
        final String cap = agentProfileCap();
        if (cap == null) {
            return false;
        }
        final UUID ownId = getCircuitInfoField().agentID;
        final LLSDMap body = AgentProfileOverlay.putTextMap(firstLife, text);
        GenericHTTPExecutor.getInstance().execute(new Runnable() {
            @Override public void run() {
                try {
                    new LLSDXMLRequest().PerformPutRequest(
                            cap + "/" + ownId.toString(), body);
                    UserManager um = SLUserProfiles.this.userManager;
                    if (um != null) {
                        um.getAvatarProperties().requestUpdate(um.getUserID());
                    }
                } catch (Exception e) {
                    Debug.Warning(e);
                }
            }
        });
        return true;
    }

    public final boolean PutAvatarProfileImage(final boolean firstLife, UUID imageId) {
        final String cap = agentProfileCap();
        if (cap == null) {
            return false;
        }
        final UUID ownId = getCircuitInfoField().agentID;
        final LLSDMap body = AgentProfileOverlay.putImageMap(firstLife, imageId);
        GenericHTTPExecutor.getInstance().execute(new Runnable() {
            @Override public void run() {
                try {
                    new LLSDXMLRequest().PerformPutRequest(
                            cap + "/" + ownId.toString(), body);
                    UserManager um = SLUserProfiles.this.userManager;
                    if (um != null) {
                        um.getAvatarProperties().requestUpdate(um.getUserID());
                    }
                } catch (Exception e) {
                    Debug.Warning(e);
                }
            }
        });
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        if (this.userManager != null) {
            this.avatarPropertiesResultHandler = this.userManager.getAvatarProperties().getRequestSource().attachRequestHandler(this.avatarPropertiesRequestHandler);
            this.avatarNotesResultHandler = this.userManager.getAvatarNotes().getRequestSource().attachRequestHandler(this.avatarNotesRequestHandler);
            this.avatarPicksResultHandler = this.userManager.getAvatarPicks().getRequestSource().attachRequestHandler(this.avatarPicksRequestHandler);
            this.avatarPickInfosResultHandler = this.userManager.getAvatarPickInfos().getRequestSource().attachRequestHandler(this.avatarPickInfosRequestHandler);
            this.avatarGroupListsResultHandler = this.userManager.getAvatarGroupLists().getRequestSource().attachRequestHandler(this.avatarPropertiesRequestHandler);
            this.agentDataUpdateResultHandler = this.userManager.getAgentDataUpdates().getRequestSource().attachRequestHandler(this.agentDataUpdateRequestHandler);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        for (PendingProfile pending : this.pendingProfiles.values()) {
            synchronized (pending) {
                pending.delivered = true;
            }
            if (pending.timeout != null) {
                pending.timeout.cancel(false);
            }
        }
        this.pendingProfiles.clear();
        if (this.userManager != null) {
            this.userManager.getAvatarProperties().getRequestSource().detachRequestHandler(this.avatarPropertiesRequestHandler);
            this.userManager.getAvatarNotes().getRequestSource().detachRequestHandler(this.avatarNotesRequestHandler);
            this.userManager.getAvatarPicks().getRequestSource().detachRequestHandler(this.avatarPicksRequestHandler);
            this.userManager.getAvatarPickInfos().getRequestSource().detachRequestHandler(this.avatarPickInfosRequestHandler);
        }
    }

    @SLMessageHandler
    public final void HandlePickInfoReply(PickInfoReply pickInfoReply) {
        Intrinsics.checkNotNullParameter(pickInfoReply, "pickInfoReply");
        if (this.avatarPickInfosResultHandler != null) {
            ResultHandler<AvatarPickKey, PickInfoReply> resultHandler = this.avatarPickInfosResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = pickInfoReply.Data_Field.CreatorID;
            Intrinsics.checkNotNull(uuid);
            UUID uuid2 = pickInfoReply.Data_Field.PickID;
            Intrinsics.checkNotNull(uuid2);
            resultHandler.onResultData(new AvatarPickKey(uuid, uuid2), pickInfoReply);
        }
    }

    public final void SaveUserNotes(UUID uuid, String str) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        AvatarNotesUpdate avatarNotesUpdate = new AvatarNotesUpdate();
        avatarNotesUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        avatarNotesUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        avatarNotesUpdate.Data_Field.TargetID = uuid;
        avatarNotesUpdate.Data_Field.Notes = SLMessage.INSTANCE.stringToVariableUTF(str);
        avatarNotesUpdate.setReliable(true);
        SendMessage(avatarNotesUpdate);
        if (this.avatarNotesResultHandler != null) {
            AvatarNotesReply avatarNotesReply = new AvatarNotesReply();
            avatarNotesReply.AgentData_Field.AgentID = getCircuitInfoField().agentID;
            avatarNotesReply.Data_Field.Notes = SLMessage.INSTANCE.stringToVariableUTF(str);
            avatarNotesReply.Data_Field.TargetID = uuid;
            ResultHandler<UUID, AvatarNotesReply> resultHandler = this.avatarNotesResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            resultHandler.onResultData(uuid, avatarNotesReply);
        }
    }

    public final boolean SetHomeLocation() {
        if (this.setHomeLocationCap == null) {
            return false;
        }
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        double agentHeading = (((double) modules.getAvatarControl().getAgentHeading()) * 3.141592653589793d) / 180.0d;
        try {
            LLSDXMLRequest lLSDXMLRequest = new LLSDXMLRequest();
            String str = this.setHomeLocationCap;
            SLModules modules2 = getAgentCircuit().getModules();
            Intrinsics.checkNotNull(modules2);
            LLSDNode performRequest = lLSDXMLRequest.PerformRequest(str, new LLSDMap(new LLSDMap.LLSDMapEntry("HomeLocation", new LLSDMap(new LLSDMap.LLSDMapEntry("LocationId", new LLSDInt(1)), new LLSDMap.LLSDMapEntry("LocationPos", modules2.getAvatarControl().getAgentPosition().getPosition().toLLSD()), new LLSDMap.LLSDMapEntry("LocationLookAt", new LLVector3((float) Math.cos(agentHeading), (float) Math.sin(agentHeading), 0.0f).toLLSD())))));
            Debug.Printf("SetHomeLocation: result %s", performRequest.serializeToXML());
            return performRequest.byKey("success").asBoolean();
        } catch (LLSDException e) {
            Debug.Warning(e);
            return false;
        } catch (IOException e2) {
            Debug.Warning(e2);
            return false;
        }
    }

    public final void UpdateAvatarProperties(UUID uuid, UUID uuid2, String str, String str2, boolean z, boolean z2, String str3) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(str2, "str2");
        Intrinsics.checkNotNullParameter(str3, "str3");
        AvatarPropertiesUpdate avatarPropertiesUpdate = new AvatarPropertiesUpdate();
        avatarPropertiesUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        avatarPropertiesUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        avatarPropertiesUpdate.PropertiesData_Field.ImageID = uuid;
        avatarPropertiesUpdate.PropertiesData_Field.FLImageID = uuid2;
        avatarPropertiesUpdate.PropertiesData_Field.AboutText = SLMessage.INSTANCE.stringToVariableUTF(str);
        avatarPropertiesUpdate.PropertiesData_Field.FLAboutText = SLMessage.INSTANCE.stringToVariableUTF(str2); // BUILD 9.63: FL is UTF everywhere
        avatarPropertiesUpdate.PropertiesData_Field.AllowPublish = z;
        avatarPropertiesUpdate.PropertiesData_Field.MaturePublish = z2;
        avatarPropertiesUpdate.PropertiesData_Field.ProfileURL = SLMessage.INSTANCE.stringToVariableOEM(str3);
        avatarPropertiesUpdate.setReliable(true);
        avatarPropertiesUpdate.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles.UpdateAvatarProperties.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                super.onMessageAcknowledged(sLMessage);
                UserManager um = SLUserProfiles.this.userManager;
                if (um != null) {
                    um.getAvatarProperties().requestUpdate(um.getUserID());
                }
            }
        });
        SendMessage(avatarPropertiesUpdate);
    }

    public final void UpdatePickInfo(final UUID uuid, UUID uuid2, UUID uuid3, String str, String str2, UUID uuid4, LLVector3d lLVector3d, int i, boolean z) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(uuid3, "uuid3");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(str2, "str2");
        Intrinsics.checkNotNullParameter(uuid4, "uuid4");
        Intrinsics.checkNotNullParameter(lLVector3d, "lLVector3d");
        PickInfoUpdate pickInfoUpdate = new PickInfoUpdate();
        pickInfoUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        pickInfoUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        pickInfoUpdate.Data_Field.PickID = uuid;
        pickInfoUpdate.Data_Field.CreatorID = uuid2;
        pickInfoUpdate.Data_Field.TopPick = false;
        pickInfoUpdate.Data_Field.ParcelID = uuid3;
        pickInfoUpdate.Data_Field.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        pickInfoUpdate.Data_Field.Desc = SLMessage.INSTANCE.stringToVariableUTF(str2);
        pickInfoUpdate.Data_Field.SnapshotID = uuid4;
        pickInfoUpdate.Data_Field.PosGlobal = lLVector3d;
        pickInfoUpdate.Data_Field.SortOrder = i;
        pickInfoUpdate.Data_Field.Enabled = z;
        pickInfoUpdate.setReliable(true);
        pickInfoUpdate.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles.UpdatePickInfo.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                super.onMessageAcknowledged(sLMessage);
                UserManager um = SLUserProfiles.this.userManager;
                if (um != null) {
                    um.getAvatarPickInfos().requestUpdate(new AvatarPickKey(um.getUserID(), uuid));
                    um.getAvatarPicks().requestUpdate(um.getUserID());
                }
            }
        });
        SendMessage(pickInfoUpdate);
    }

    public final void requestAgentDataUpdate() {
        AgentDataUpdateRequest agentDataUpdateRequest = new AgentDataUpdateRequest();
        agentDataUpdateRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentDataUpdateRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        agentDataUpdateRequest.setReliable(true);
        SendMessage(agentDataUpdateRequest);
    }
}
