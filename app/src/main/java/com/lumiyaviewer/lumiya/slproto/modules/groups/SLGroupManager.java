package com.lumiyaviewer.lumiya.slproto.modules.groups;

import kotlin.text.KtTextDefaults;

import com.google.common.base.Strings;
import com.google.common.primitives.UnsignedLong;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.GroupMember;
import com.lumiyaviewer.lumiya.dao.GroupMemberDao;
import com.lumiyaviewer.lumiya.dao.GroupRoleMember;
import com.lumiyaviewer.lumiya.dao.GroupRoleMemberDao;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.react.AsyncCancellableRequestHandler;
import com.lumiyaviewer.lumiya.react.AsyncLimitsRequestHandler;
import com.lumiyaviewer.lumiya.react.RequestHandler;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.ResultHandler;
import com.lumiyaviewer.lumiya.react.SimpleRequestHandler;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.SLMessageEventListener;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatGroupInvitationSentEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLJoinLeaveGroupEvent;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.https.GenericHTTPExecutor;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.messages.ActivateGroup;
import com.lumiyaviewer.lumiya.slproto.messages.AgentDataUpdateRequest;
import com.lumiyaviewer.lumiya.slproto.messages.EjectGroupMemberReply;
import com.lumiyaviewer.lumiya.slproto.messages.EjectGroupMemberRequest;
import com.lumiyaviewer.lumiya.slproto.messages.GroupMembersReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupMembersRequest;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileRequest;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleChanges;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataRequest;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleMembersReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleMembersRequest;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitleUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesRequest;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedInstantMessage;
import com.lumiyaviewer.lumiya.slproto.messages.InviteGroupRequest;
import com.lumiyaviewer.lumiya.slproto.messages.JoinGroupReply;
import com.lumiyaviewer.lumiya.slproto.messages.JoinGroupRequest;
import com.lumiyaviewer.lumiya.slproto.messages.LeaveGroupReply;
import com.lumiyaviewer.lumiya.slproto.messages.LeaveGroupRequest;
import com.lumiyaviewer.lumiya.slproto.messages.SetGroupAcceptNotices;
import com.lumiyaviewer.lumiya.slproto.messages.SetGroupContribution;
import com.lumiyaviewer.lumiya.slproto.modules.SLModule;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceUser;
import com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLGroupManager.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000®\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u001e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\t\n\u0002\b\u0004\b\u0016\u0018\u0000 \\2\u00020\u0001:\u0001\\B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001e\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\u0006\u0010#\u001a\u00020$J\u000e\u0010%\u001a\u00020 2\u0006\u0010!\u001a\u00020\u0006J\u001e\u0010&\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\u0006\u0010'\u001a\u00020\u0006J\u0016\u0010(\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u0006J\b\u0010)\u001a\u00020 H\u0016J\b\u0010*\u001a\u00020 H\u0016J\u0010\u0010+\u001a\u00020 2\u0006\u0010,\u001a\u00020-H\u0007J\u0010\u0010.\u001a\u00020 2\u0006\u0010/\u001a\u000200H\u0007J\u0010\u00101\u001a\u00020 2\u0006\u00102\u001a\u00020\u0012H\u0007J\u0010\u00103\u001a\u00020 2\u0006\u00104\u001a\u00020\u0019H\u0007J\u0010\u00105\u001a\u00020 2\u0006\u00106\u001a\u000207H\u0007J\u0010\u00108\u001a\u00020 2\u0006\u00109\u001a\u00020\u001cH\u0007J\u0010\u0010:\u001a\u00020 2\u0006\u0010;\u001a\u00020<H\u0007J\u0010\u0010=\u001a\u00020 2\u0006\u0010>\u001a\u00020?H\u0007J\u001e\u0010@\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\u0006\u0010'\u001a\u00020\u0006J\u0016\u0010A\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u0006J\u0010\u0010B\u001a\u00020 2\u0006\u0010!\u001a\u00020\u0006H\u0002J\u000e\u0010C\u001a\u00020 2\u0006\u0010!\u001a\u00020\u0006J\u000e\u0010D\u001a\u00020 2\u0006\u0010!\u001a\u00020\u0006J2\u0010E\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\f\u0010F\u001a\b\u0012\u0004\u0012\u00020\u00060G2\f\u0010H\u001a\b\u0012\u0004\u0012\u00020\u00060GJ(\u0010I\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\u0006\u0010'\u001a\u00020\u00062\u0006\u0010J\u001a\u00020KH\u0002J \u0010L\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\b\u0010'\u001a\u0004\u0018\u00010\u0006J(\u0010M\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010N\u001a\u00020\n2\u0006\u0010O\u001a\u00020\n2\b\u0010P\u001a\u0004\u0018\u00010QJ\u0016\u0010R\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010J\u001a\u00020KJ\u001e\u0010S\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010#\u001a\u00020$2\u0006\u0010T\u001a\u00020$J\u0016\u0010U\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u0006J8\u0010V\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00062\b\u0010\"\u001a\u0004\u0018\u00010\u00062\u0006\u0010N\u001a\u00020\n2\u0006\u0010O\u001a\u00020\n2\u0006\u0010W\u001a\u00020\n2\u0006\u0010X\u001a\u00020YJ\b\u0010Z\u001a\u0004\u0018\u00010\u0006J\u0010\u0010[\u001a\u00020 2\u0006\u0010!\u001a\u00020\u0006H\u0002R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u000e\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0011\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0012\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0016\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u0018\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0019\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u001b\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u001c\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001d\u001a\u0004\u0018\u00010\u001eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006]"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/SLGroupManager;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;)V", "activeGroupID", "Ljava/util/UUID;", "groupMemberDao", "Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao;", "groupMemberDataURL", "", "groupMemberListHTTPRequestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "groupMemberListRequestHandler", "groupMemberListResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "groupProfileRequestHandler", "groupProfileResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoleMemberDao", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberDao;", "groupRoleMemberListRequestHandler", "groupRoleMemberListResultHandler", "groupRolesRequestHandler", "groupRolesResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "groupTitlesRequestHandler", "groupTitlesResultHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "AcceptGroupInvite", "", "uuid", "uuid2", "z", "", "ActivateGroup", "AddMemberToRole", "uuid3", "DeleteRole", "HandleCircuitReady", "HandleCloseCircuit", "HandleEjectGroupMemberReply", "ejectGroupMemberReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/EjectGroupMemberReply;", "HandleGroupMembersReply", "groupMembersReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupMembersReply;", "HandleGroupProfileReply", "groupProfileReply", "HandleGroupRoleDataReply", "groupRoleDataReply", "HandleGroupRoleMembersReply", "groupRoleMembersReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleMembersReply;", "HandleGroupTitlesReply", "groupTitlesReply", "HandleJoinGroupReply", "joinGroupReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/JoinGroupReply;", "HandleLeaveGroupReply", "leaveGroupReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/LeaveGroupReply;", "RemoveMemberFromRole", "RequestEjectFromGroup", "RequestGroupProfileData", "RequestJoinGroup", "RequestLeaveGroup", "RequestMemberRoleChanges", "collection", "", "collection2", "RequestRoleMemberChange", "i", "", "SendGroupInvite", "SendGroupNotice", "str", "str2", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "SetGroupContribution", "SetGroupOptions", "z2", "SetGroupRole", "SetRoleProperties", "str3", "j", "", "getActiveGroupID", "requestGroupTitles", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLGroupManager extends SLModule {
    private static final int RoleMemberChange_Add = 0;
    private static final int RoleMemberChange_Remove = 1;
    private static final int Role_Update_All = 3;
    private static final int Role_Update_Create = 4;
    private static final int Role_Update_Delete = 5;
    private volatile UUID activeGroupID;
    private final GroupMemberDao groupMemberDao;
    private final String groupMemberDataURL;
    private final RequestHandler<UUID> groupMemberListHTTPRequestHandler;
    private final RequestHandler<UUID> groupMemberListRequestHandler;
    private ResultHandler<UUID, UUID> groupMemberListResultHandler;
    private final RequestHandler<UUID> groupProfileRequestHandler;
    private ResultHandler<UUID, GroupProfileReply> groupProfileResultHandler;
    private final GroupRoleMemberDao groupRoleMemberDao;
    private final RequestHandler<UUID> groupRoleMemberListRequestHandler;
    private ResultHandler<UUID, UUID> groupRoleMemberListResultHandler;
    private final RequestHandler<UUID> groupRolesRequestHandler;
    private ResultHandler<UUID, GroupRoleDataReply> groupRolesResultHandler;
    private final RequestHandler<UUID> groupTitlesRequestHandler;
    private ResultHandler<UUID, GroupTitlesReply> groupTitlesResultHandler;
    private final UserManager userManager;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLGroupManager(SLAgentCircuit sLAgentCircuit) {
        super(sLAgentCircuit);
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        SLCaps caps = sLAgentCircuit.getCaps();
        this.groupMemberDataURL = caps != null ? caps.getCapability(SLCaps.SLCapability.GroupMemberData) : null;
        this.userManager = UserManager.INSTANCE.getUserManager(sLAgentCircuit.getCircuitInfo().agentID);
        if (this.userManager != null) {
            this.groupMemberDao = this.userManager.getDaoSession().getGroupMemberDao();
            this.groupRoleMemberDao = this.userManager.getDaoSession().getGroupRoleMemberDao();
        } else {
            this.groupMemberDao = null;
            this.groupRoleMemberDao = null;
        }
        this.groupProfileRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.1
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                Debug.Printf("GroupManager: [%s] network requesting for group %s", Thread.currentThread().getName(), key.toString());
                SLGroupManager.this.RequestGroupProfileData(key);
            }
        }, false, 3, 15000L);
        this.groupTitlesRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.2
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                Debug.Printf("GroupTitles: [%s] network requesting for group %s", Thread.currentThread().getName(), key.toString());
                SLGroupManager.this.requestGroupTitles(key);
            }
        }, false, 3, 15000L);
        this.groupRolesRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.3
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                Debug.Printf("GroupRoles: [%s] network requesting for group %s", Thread.currentThread().getName(), key.toString());
                GroupRoleDataRequest groupRoleDataRequest = new GroupRoleDataRequest();
                groupRoleDataRequest.AgentData_Field.AgentID = SLGroupManager.this.getCircuitInfoField().agentID;
                groupRoleDataRequest.AgentData_Field.SessionID = SLGroupManager.this.getCircuitInfoField().sessionID;
                groupRoleDataRequest.GroupData_Field.GroupID = key;
                groupRoleDataRequest.GroupData_Field.RequestID = UUID.randomUUID();
                groupRoleDataRequest.setReliable(true);
                SLGroupManager.this.SendMessage(groupRoleDataRequest);
            }
        }, false, 3, 15000L);
        this.groupRoleMemberListRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.4
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                Debug.Printf("GroupRoleMemberList: [%s] network requesting for %s", Thread.currentThread().getName(), key.toString());
                GroupRoleMembersRequest groupRoleMembersRequest = new GroupRoleMembersRequest();
                groupRoleMembersRequest.AgentData_Field.AgentID = SLGroupManager.this.getCircuitInfoField().agentID;
                groupRoleMembersRequest.AgentData_Field.SessionID = SLGroupManager.this.getCircuitInfoField().sessionID;
                groupRoleMembersRequest.GroupData_Field.GroupID = key;
                groupRoleMembersRequest.GroupData_Field.RequestID = UUID.randomUUID();
                groupRoleMembersRequest.setReliable(true);
                SLGroupManager.this.SendMessage(groupRoleMembersRequest);
            }
        }, false, 3, 15000L);
        this.groupMemberListRequestHandler = new AsyncLimitsRequestHandler(getAgentCircuit(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.5
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                Debug.Printf("GroupMemberList: [%s] network requesting for group %s", Thread.currentThread().getName(), key.toString());
                GroupMembersRequest groupMembersRequest = new GroupMembersRequest();
                groupMembersRequest.AgentData_Field.AgentID = SLGroupManager.this.getCircuitInfoField().agentID;
                groupMembersRequest.AgentData_Field.SessionID = SLGroupManager.this.getCircuitInfoField().sessionID;
                groupMembersRequest.GroupData_Field.GroupID = key;
                groupMembersRequest.GroupData_Field.RequestID = UUID.randomUUID();
                groupMembersRequest.setReliable(true);
                SLGroupManager.this.SendMessage(groupMembersRequest);
            }
        }, false, 3, 15000L);
        this.groupMemberListHTTPRequestHandler = new AsyncCancellableRequestHandler(GenericHTTPExecutor.INSTANCE.getInstance(), new SimpleRequestHandler<UUID>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.6
            /* JADX WARN: Code duplicated, block: B:107:? A[RETURN, SYNTHETIC] */
            /* JADX WARN: Code duplicated, block: B:89:0x026b  */
            @Override // com.lumiyaviewer.lumiya.react.RequestHandler
            public void onRequest(UUID key) {
                UUID uuid;
                ResultHandler resultHandler;
                long jLongValue = 0;
                UUID randomUUID = null;
                String value;
                long jLongValue2;
                String value2;
                int value3;
                String str;
                UUID randomUUID2;
                String str2 = "donated_square_meters";
                String str3 = "title";
                String str4 = "owner";
                Intrinsics.checkNotNullParameter(key, "key");
                Debug.Printf("GroupMemberList: [%s] network requesting for group %s", Thread.currentThread().getName(), key.toString());
                Exception eShared = null;
                try {
                    UUID randomUUID3 = UUID.randomUUID();
                    LLSDXMLRequest lLSDXMLRequest = new LLSDXMLRequest();
                    String str5 = SLGroupManager.this.groupMemberDataURL;
                    Intrinsics.checkNotNull(str5);
                    int i = 0;
                    LLSDNode performRequest = lLSDXMLRequest.PerformRequest(str5, new LLSDMap(new LLSDMap.LLSDMapEntry("group_id", new LLSDUUID(key))));
                    if (performRequest == null) {
                        ResultHandler resultHandler2 = SLGroupManager.this.groupMemberListResultHandler;
                        if (resultHandler2 != null) {
                            resultHandler2.onResultError(key, new LLSDException("No data"));
                            return;
                        }
                        return;
                    }
                    LLSDNode byKey = performRequest.byKey("titles");
                    LLSDNode byKey2 = performRequest.byKey("defaults");
                    LLSDNode byKey3 = performRequest.byKey("members");
                    long j = 0;
                    if (byKey2.keyExists("default_powers")) {
                        try {
                            String asString = byKey2.byKey("default_powers").asString();
                            try {
                                if (KtTextDefaults.startsWith$default(asString, "0x", false, 2, (Object) null)) {
                                    Long lDecode = Long.decode(asString);
                                    Intrinsics.checkNotNull(lDecode);
                                    jLongValue = lDecode.longValue();
                                } else {
                                    try {
                                        jLongValue = UnsignedLong.valueOf(asString, 16).longValue();
                                    } catch (NumberFormatException e) {
                                        e = e;
                                        Debug.Warning(e);
                                    }
                                }
                                j = jLongValue;
                            } catch (NumberFormatException e2) {
                                eShared = e2;
                            }
                        } catch (NumberFormatException e3) {
                            eShared = e3;
                        }
                    }
                    int i2 = 0;
                    if (byKey3 instanceof LLSDMap) {
                        try {
                            int i3 = 0;
                            for (Map.Entry<String, LLSDNode> entry : ((LLSDMap) byKey3).entrySet()) {
                                UUID uuid2 = UUIDPool.INSTANCE.getUUID(entry.getKey());
                                LLSDNode lLSDNode = entry.getValue();
                                boolean z = false;
                                if (lLSDNode.keyExists(str3)) {
                                    value = byKey.byIndex(lLSDNode.byKey(str3).asInt()).asString();
                                } else {
                                    value = byKey.byIndex(i).asString();
                                }
                                int i4 = i2;
                                String asString2 = value;
                                if (lLSDNode.keyExists("powers")) {
                                    jLongValue2 = UnsignedLong.valueOf(lLSDNode.byKey("powers").asString(), 16).longValue();
                                } else {
                                    jLongValue2 = j;
                                }
                                LLSDNode byKey4 = byKey2;
                                LLSDNode byKey5 = byKey3;
                                long longValue = jLongValue2;
                                if (lLSDNode.keyExists("last_login")) {
                                    value2 = lLSDNode.byKey("last_login").asString();
                                } else {
                                    value2 = "Unknown";
                                }
                                int i5 = i;
                                String asString3 = value2;
                                if (lLSDNode.keyExists(str2)) {
                                    value3 = lLSDNode.byKey(str2).asInt();
                                } else {
                                    value3 = i5;
                                }
                                LLSDNode byKey6 = byKey;
                                int asInt = value3;
                                if (!lLSDNode.keyExists(str4)) {
                                    str = str2;
                                } else if (lLSDNode.byKey(str4).isString()) {
                                    String asString4 = lLSDNode.byKey(str4).asString();
                                    str = str2;
                                    if (StringsKt.equals(asString4, "y", true) || StringsKt.equals(asString4, "yes", true) || StringsKt.equals(asString4, "true", true) || StringsKt.equals(asString4, "1", true)) {
                                        z = true;
                                    }
                                } else {
                                    str = str2;
                                    if (lLSDNode.byKey(str4).isBoolean()) {
                                        z = lLSDNode.byKey(str4).asBoolean();
                                    }
                                }
                                i3++;
                                if (SLGroupManager.this.groupMemberDao == null) {
                                    randomUUID2 = randomUUID3;
                                } else {
                                    randomUUID2 = randomUUID3;
                                    SLGroupManager.this.groupMemberDao.insert(new GroupMember(key, randomUUID2, uuid2, asInt, asString3, longValue, asString2, z));
                                }
                                i = i5;
                                i2 = i4;
                                byKey = byKey6;
                                byKey2 = byKey4;
                                byKey3 = byKey5;
                                str2 = str;
                                randomUUID3 = randomUUID2;
                                str4 = str4;
                                str3 = str3;
                            }
                            randomUUID = randomUUID3;
                            i2 = i3;
                        } catch (Exception e4) {
                            eShared = e4;
                            uuid = key;
                            Debug.Warning(eShared);
                            resultHandler = SLGroupManager.this.groupMemberListResultHandler;
                            if (resultHandler != null) {
                                resultHandler.onResultError(uuid, eShared);
                            }
                        }
                    } else {
                        randomUUID = randomUUID3;
                    }
                    uuid = key;
                    UUID randomUUID4 = randomUUID;
                    try {
                        Debug.Printf("GroupMemberList: parsed list for group: %s requestID %s memberCount %d", uuid, randomUUID4, Integer.valueOf(i2));
                        ResultHandler resultHandler3 = SLGroupManager.this.groupMemberListResultHandler;
                        if (resultHandler3 != null) {
                            Intrinsics.checkNotNull(randomUUID4);
                            resultHandler3.onResultData(uuid, randomUUID4);
                        }
                    } catch (Exception e5) {
                        eShared = e5;
                        Debug.Warning(eShared);
                        resultHandler = SLGroupManager.this.groupMemberListResultHandler;
                        if (resultHandler != null) {
                            resultHandler.onResultError(uuid, eShared);
                        }
                    }
                } catch (Exception e6) {
                    eShared = e6;
                    uuid = key;
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void RequestGroupProfileData(UUID uuid) {
        GroupProfileRequest groupProfileRequest = new GroupProfileRequest();
        groupProfileRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupProfileRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupProfileRequest.GroupData_Field.GroupID = uuid;
        groupProfileRequest.setReliable(true);
        SendMessage(groupProfileRequest);
    }

    private final void RequestRoleMemberChange(final UUID uuid, UUID uuid2, UUID uuid3, int i) {
        GroupRoleChanges groupRoleChanges = new GroupRoleChanges();
        groupRoleChanges.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupRoleChanges.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupRoleChanges.AgentData_Field.GroupID = uuid;
        GroupRoleChanges.RoleChange roleChange = new GroupRoleChanges.RoleChange();
        roleChange.RoleID = uuid2;
        roleChange.MemberID = uuid3;
        roleChange.Change = i;
        groupRoleChanges.RoleChange_Fields.add(roleChange);
        groupRoleChanges.setReliable(true);
        groupRoleChanges.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.RequestRoleMemberChange.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLGroupManager.this.userManager;
                Intrinsics.checkNotNull(userManager);
                userManager.getChatterList().getGroupManager().requestGroupRoleMembersRefresh(uuid);
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }
        });
        SendMessage(groupRoleChanges);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void requestGroupTitles(UUID uuid) {
        GroupTitlesRequest groupTitlesRequest = new GroupTitlesRequest();
        groupTitlesRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupTitlesRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupTitlesRequest.AgentData_Field.GroupID = uuid;
        groupTitlesRequest.AgentData_Field.RequestID = UUID.randomUUID();
        groupTitlesRequest.setReliable(true);
        SendMessage(groupTitlesRequest);
    }

    public final void AcceptGroupInvite(UUID uuid, UUID uuid2, boolean z) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = new UUID(0L, 0L);
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = z ? 35 : 36;
        improvedInstantMessage.MessageBlock_Field.ID = uuid2;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF("todo");
        improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[0];
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
    }

    public final void ActivateGroup(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        /* BUILD 9.201: @setgroup=n (force bypass). */
        try {
            if (!com.lumiyaviewer.lumiya.slproto.modules
                    .rlv.Perf9199.forceGroup9201
                    && !getAgentCircuit().getModules()
                            .getRlvController()
                            .canSetGroup9201()) {
                return;
            }
        } catch (Exception ignored) {
        }
        ActivateGroup activateGroup = new ActivateGroup();
        activateGroup.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        activateGroup.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        activateGroup.AgentData_Field.GroupID = uuid;
        activateGroup.setReliable(true);
        SendMessage(activateGroup);
    }

    public final void AddMemberToRole(UUID uuid, UUID uuid2, UUID uuid3) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(uuid3, "uuid3");
        RequestRoleMemberChange(uuid, uuid2, uuid3, 0);
    }

    public final void DeleteRole(final UUID uuid, UUID uuid2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        GroupRoleUpdate groupRoleUpdate = new GroupRoleUpdate();
        groupRoleUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupRoleUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupRoleUpdate.AgentData_Field.GroupID = uuid;
        GroupRoleUpdate.RoleData roleData = new GroupRoleUpdate.RoleData();
        roleData.RoleID = uuid2;
        roleData.Name = SLMessage.INSTANCE.stringToVariableOEM("");
        roleData.Title = SLMessage.INSTANCE.stringToVariableOEM("");
        roleData.Description = SLMessage.INSTANCE.stringToVariableOEM("");
        roleData.Powers = 0L;
        roleData.UpdateType = 5;
        groupRoleUpdate.RoleData_Fields.add(roleData);
        groupRoleUpdate.setReliable(true);
        groupRoleUpdate.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.DeleteRole.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLGroupManager.this.userManager;
                Intrinsics.checkNotNull(userManager);
                userManager.getGroupRoles().requestUpdate(uuid);
            }
        });
        SendMessage(groupRoleUpdate);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        RequestHandler<UUID> requestHandler;
        if (this.userManager != null) {
            this.groupProfileResultHandler = this.userManager.getCachedGroupProfiles().getRequestSource().attachRequestHandler(this.groupProfileRequestHandler);
            this.groupTitlesResultHandler = this.userManager.getGroupTitles().getRequestSource().attachRequestHandler(this.groupTitlesRequestHandler);
            this.groupRolesResultHandler = this.userManager.getGroupRoles().getRequestSource().attachRequestHandler(this.groupRolesRequestHandler);
            RequestSource<UUID, UUID> groupMemberDataSetRequestSource = this.userManager.getChatterList().getGroupManager().getGroupMemberDataSetRequestSource();
            if (Strings.isNullOrEmpty(this.groupMemberDataURL)) {
                requestHandler = this.groupMemberListRequestHandler;
            } else {
                requestHandler = this.groupMemberListHTTPRequestHandler;
            }
            this.groupMemberListResultHandler = groupMemberDataSetRequestSource.attachRequestHandler(requestHandler);
            this.groupRoleMemberListResultHandler = this.userManager.getChatterList().getGroupManager().getGroupRoleMemberDataSetRequestSource().attachRequestHandler(this.groupRoleMemberListRequestHandler);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        if (this.userManager != null) {
            this.userManager.getCachedGroupProfiles().getRequestSource().detachRequestHandler(this.groupProfileRequestHandler);
            this.userManager.getGroupTitles().getRequestSource().detachRequestHandler(this.groupTitlesRequestHandler);
            this.userManager.getGroupRoles().getRequestSource().detachRequestHandler(this.groupRolesRequestHandler);
            this.userManager.getChatterList().getGroupManager().getGroupMemberDataSetRequestSource().detachRequestHandler(this.groupMemberListRequestHandler);
        }
    }

    @SLMessageHandler
    public final void HandleEjectGroupMemberReply(EjectGroupMemberReply ejectGroupMemberReply) {
        Intrinsics.checkNotNullParameter(ejectGroupMemberReply, "ejectGroupMemberReply");
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        GroupManager groupManager = userManager.getChatterList().getGroupManager();
        UUID uuid = ejectGroupMemberReply.GroupData_Field.GroupID;
        Intrinsics.checkNotNull(uuid);
        groupManager.requestRefreshMemberList(uuid);
    }

    @SLMessageHandler
    public final void HandleGroupMembersReply(GroupMembersReply groupMembersReply) {
        ResultHandler<UUID, UUID> resultHandler;
        Intrinsics.checkNotNullParameter(groupMembersReply, "groupMembersReply");
        Debug.Printf("GroupMember: got reply, %d members, memberCount %d", Integer.valueOf(groupMembersReply.MemberData_Fields.size()), Integer.valueOf(groupMembersReply.GroupData_Field.MemberCount));
        for (GroupMembersReply.MemberData memberData : groupMembersReply.MemberData_Fields) {
            GroupMemberDao groupMemberDao = this.groupMemberDao;
            Intrinsics.checkNotNull(groupMemberDao);
            UUID uuid = groupMembersReply.GroupData_Field.GroupID;
            UUID uuid2 = groupMembersReply.GroupData_Field.RequestID;
            UUID uuid3 = memberData.AgentID;
            int i = memberData.Contribution;
            SLMessage.Companion companion = SLMessage.INSTANCE;
            byte[] bArr = memberData.OnlineStatus;
            Intrinsics.checkNotNull(bArr);
            String strStringFromVariableOEM = companion.stringFromVariableOEM(bArr);
            long j = memberData.AgentPowers;
            SLMessage.Companion companion2 = SLMessage.INSTANCE;
            byte[] bArr2 = memberData.Title;
            Intrinsics.checkNotNull(bArr2);
            groupMemberDao.insert(new GroupMember(uuid, uuid2, uuid3, i, strStringFromVariableOEM, j, companion2.stringFromVariableOEM(bArr2), memberData.IsOwner));
            Debug.Printf("GroupMember: userID = %s", memberData.AgentID);
        }
        GroupMemberDao groupMemberDao2 = this.groupMemberDao;
        Intrinsics.checkNotNull(groupMemberDao2);
        long count = groupMemberDao2.queryBuilder().where(GroupMemberDao.Properties.GroupID.eq(groupMembersReply.GroupData_Field.GroupID), GroupMemberDao.Properties.RequestID.eq(groupMembersReply.GroupData_Field.RequestID)).count();
        Debug.Printf("GroupMemberList: count = %d", Long.valueOf(count));
        if (count >= groupMembersReply.GroupData_Field.MemberCount && (resultHandler = this.groupMemberListResultHandler) != null) {
            UUID uuid4 = groupMembersReply.GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid4);
            UUID uuid5 = groupMembersReply.GroupData_Field.RequestID;
            Intrinsics.checkNotNull(uuid5);
            resultHandler.onResultData(uuid4, uuid5);
        }
    }

    @SLMessageHandler
    public final void HandleGroupProfileReply(GroupProfileReply groupProfileReply) {
        Intrinsics.checkNotNullParameter(groupProfileReply, "groupProfileReply");
        if (this.groupProfileResultHandler != null) {
            ResultHandler<UUID, GroupProfileReply> resultHandler = this.groupProfileResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = groupProfileReply.GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, groupProfileReply);
        }
    }

    @SLMessageHandler
    public final void HandleGroupRoleDataReply(GroupRoleDataReply groupRoleDataReply) {
        Intrinsics.checkNotNullParameter(groupRoleDataReply, "groupRoleDataReply");
        if (this.groupRolesResultHandler != null) {
            ResultHandler<UUID, GroupRoleDataReply> resultHandler = this.groupRolesResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = groupRoleDataReply.GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, groupRoleDataReply);
        }
    }

    @SLMessageHandler
    public final void HandleGroupRoleMembersReply(GroupRoleMembersReply groupRoleMembersReply) {
        ResultHandler<UUID, UUID> resultHandler;
        Intrinsics.checkNotNullParameter(groupRoleMembersReply, "groupRoleMembersReply");
        Debug.Printf("GroupRoleMember: got reply, %d members, total pairs %d", Integer.valueOf(groupRoleMembersReply.MemberData_Fields.size()), Integer.valueOf(groupRoleMembersReply.AgentData_Field.TotalPairs));
        for (GroupRoleMembersReply.MemberData memberData : groupRoleMembersReply.MemberData_Fields) {
            GroupRoleMemberDao groupRoleMemberDao = this.groupRoleMemberDao;
            Intrinsics.checkNotNull(groupRoleMemberDao);
            groupRoleMemberDao.insert(new GroupRoleMember(groupRoleMembersReply.AgentData_Field.GroupID, groupRoleMembersReply.AgentData_Field.RequestID, memberData.RoleID, memberData.MemberID));
        }
        GroupRoleMemberDao groupRoleMemberDao2 = this.groupRoleMemberDao;
        Intrinsics.checkNotNull(groupRoleMemberDao2);
        long count = groupRoleMemberDao2.queryBuilder().where(GroupRoleMemberDao.Properties.GroupID.eq(groupRoleMembersReply.AgentData_Field.GroupID), GroupRoleMemberDao.Properties.RequestID.eq(groupRoleMembersReply.AgentData_Field.RequestID)).count();
        Debug.Printf("GroupRoleMemberList: count = %d", Long.valueOf(count));
        if (count >= groupRoleMembersReply.AgentData_Field.TotalPairs && (resultHandler = this.groupRoleMemberListResultHandler) != null) {
            UUID uuid = groupRoleMembersReply.AgentData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            UUID uuid2 = groupRoleMembersReply.AgentData_Field.RequestID;
            Intrinsics.checkNotNull(uuid2);
            resultHandler.onResultData(uuid, uuid2);
        }
    }

    @SLMessageHandler
    public final void HandleGroupTitlesReply(GroupTitlesReply groupTitlesReply) {
        Intrinsics.checkNotNullParameter(groupTitlesReply, "groupTitlesReply");
        if (this.groupTitlesResultHandler != null) {
            ResultHandler<UUID, GroupTitlesReply> resultHandler = this.groupTitlesResultHandler;
            Intrinsics.checkNotNull(resultHandler);
            UUID uuid = groupTitlesReply.AgentData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            resultHandler.onResultData(uuid, groupTitlesReply);
        }
    }

    @SLMessageHandler
    public final void HandleJoinGroupReply(JoinGroupReply joinGroupReply) {
        Intrinsics.checkNotNullParameter(joinGroupReply, "joinGroupReply");
        AgentDataUpdateRequest agentDataUpdateRequest = new AgentDataUpdateRequest();
        agentDataUpdateRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentDataUpdateRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        agentDataUpdateRequest.setReliable(true);
        SendMessage(agentDataUpdateRequest);
        EventBus eventBus = getEventBus();
        UUID uuid = joinGroupReply.GroupData_Field.GroupID;
        Intrinsics.checkNotNull(uuid);
        eventBus.publish(new SLJoinLeaveGroupEvent(uuid, true, joinGroupReply.GroupData_Field.Success));
    }

    @SLMessageHandler
    public final void HandleLeaveGroupReply(LeaveGroupReply leaveGroupReply) {
        Intrinsics.checkNotNullParameter(leaveGroupReply, "leaveGroupReply");
        AgentDataUpdateRequest agentDataUpdateRequest = new AgentDataUpdateRequest();
        agentDataUpdateRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        agentDataUpdateRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        agentDataUpdateRequest.setReliable(true);
        SendMessage(agentDataUpdateRequest);
        EventBus eventBus = getEventBus();
        UUID uuid = leaveGroupReply.GroupData_Field.GroupID;
        Intrinsics.checkNotNull(uuid);
        eventBus.publish(new SLJoinLeaveGroupEvent(uuid, false, leaveGroupReply.GroupData_Field.Success));
    }

    public final void RemoveMemberFromRole(UUID uuid, UUID uuid2, UUID uuid3) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(uuid3, "uuid3");
        RequestRoleMemberChange(uuid, uuid2, uuid3, 1);
    }

    public final void RequestEjectFromGroup(UUID uuid, UUID uuid2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        EjectGroupMemberRequest ejectGroupMemberRequest = new EjectGroupMemberRequest();
        ejectGroupMemberRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        ejectGroupMemberRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        ejectGroupMemberRequest.GroupData_Field.GroupID = uuid;
        EjectGroupMemberRequest.EjectData ejectData = new EjectGroupMemberRequest.EjectData();
        ejectData.EjecteeID = uuid2;
        ejectGroupMemberRequest.EjectData_Fields.add(ejectData);
        ejectGroupMemberRequest.setReliable(true);
        SendMessage(ejectGroupMemberRequest);
    }

    public final void RequestJoinGroup(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        JoinGroupRequest joinGroupRequest = new JoinGroupRequest();
        joinGroupRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        joinGroupRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        joinGroupRequest.GroupData_Field.GroupID = uuid;
        joinGroupRequest.setReliable(true);
        SendMessage(joinGroupRequest);
    }

    public final void RequestLeaveGroup(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        LeaveGroupRequest leaveGroupRequest = new LeaveGroupRequest();
        leaveGroupRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        leaveGroupRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        leaveGroupRequest.GroupData_Field.GroupID = uuid;
        leaveGroupRequest.setReliable(true);
        SendMessage(leaveGroupRequest);
    }

    public final void RequestMemberRoleChanges(final UUID uuid, final UUID uuid2, Collection<UUID> collection, Collection<UUID> collection2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        Intrinsics.checkNotNullParameter(collection, "collection");
        Intrinsics.checkNotNullParameter(collection2, "collection2");
        final boolean equals = Intrinsics.areEqual(getCircuitInfoField().agentID, uuid2);
        GroupRoleChanges groupRoleChanges = new GroupRoleChanges();
        groupRoleChanges.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupRoleChanges.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupRoleChanges.AgentData_Field.GroupID = uuid;
        for (UUID uuid3 : collection) {
            Debug.Printf("GroupRoleChange: groupID %s memberID %s add %s", uuid, uuid2, uuid3);
            GroupRoleChanges.RoleChange roleChange = new GroupRoleChanges.RoleChange();
            roleChange.RoleID = uuid3;
            roleChange.MemberID = uuid2;
            roleChange.Change = 0;
            groupRoleChanges.RoleChange_Fields.add(roleChange);
        }
        for (UUID uuid4 : collection2) {
            Debug.Printf("GroupRoleChange: groupID %s memberID %s remove %s", uuid, uuid2, uuid4);
            GroupRoleChanges.RoleChange roleChange2 = new GroupRoleChanges.RoleChange();
            roleChange2.RoleID = uuid4;
            roleChange2.MemberID = uuid2;
            roleChange2.Change = 1;
            groupRoleChanges.RoleChange_Fields.add(roleChange2);
        }
        groupRoleChanges.setReliable(true);
        groupRoleChanges.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.RequestMemberRoleChanges.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                UserManager userManager = SLGroupManager.this.userManager;
                Intrinsics.checkNotNull(userManager);
                userManager.getChatterList().getGroupManager().requestGroupRoleMembersRefresh(uuid);
                if (equals) {
                    SLGroupManager.this.userManager.getCachedGroupProfiles().requestUpdate(uuid);
                    SLGroupManager.this.userManager.getGroupTitles().requestUpdate(uuid);
                    SLGroupManager.this.userManager.getAvatarGroupLists().requestUpdate(uuid2);
                }
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }
        });
        SendMessage(groupRoleChanges);
    }

    public final void SendGroupInvite(UUID uuid, UUID uuid2, UUID uuid3) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        InviteGroupRequest inviteGroupRequest = new InviteGroupRequest();
        inviteGroupRequest.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        inviteGroupRequest.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        inviteGroupRequest.GroupData_Field.GroupID = uuid2;
        InviteGroupRequest.InviteData inviteData = new InviteGroupRequest.InviteData();
        inviteData.InviteeID = uuid;
        inviteData.RoleID = uuid3;
        inviteGroupRequest.InviteData_Fields.add(inviteData);
        inviteGroupRequest.setReliable(true);
        SendMessage(inviteGroupRequest);
        getAgentCircuit().HandleChatEvent(ChatterID.INSTANCE.getGroupChatterID(getAgentCircuit().getAgentUUID(), uuid2), new SLChatGroupInvitationSentEvent(new ChatMessageSourceUser(uuid), getAgentCircuit().getAgentUUID()), true);
    }

    public final void SendGroupNotice(UUID uuid, String str, String str2, SLInventoryEntry sLInventoryEntry) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(str2, "str2");
        ImprovedInstantMessage improvedInstantMessage = new ImprovedInstantMessage();
        improvedInstantMessage.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        improvedInstantMessage.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        improvedInstantMessage.MessageBlock_Field.FromGroup = false;
        improvedInstantMessage.MessageBlock_Field.ToAgentID = uuid;
        improvedInstantMessage.MessageBlock_Field.ParentEstateID = 0;
        improvedInstantMessage.MessageBlock_Field.RegionID = UUIDPool.ZeroUUID;
        improvedInstantMessage.MessageBlock_Field.Position = new LLVector3();
        improvedInstantMessage.MessageBlock_Field.Offline = 0;
        improvedInstantMessage.MessageBlock_Field.Dialog = 32;
        improvedInstantMessage.MessageBlock_Field.ID = UUIDPool.ZeroUUID;
        improvedInstantMessage.MessageBlock_Field.Timestamp = 0;
        improvedInstantMessage.MessageBlock_Field.FromAgentName = SLMessage.INSTANCE.stringToVariableOEM("todo");
        improvedInstantMessage.MessageBlock_Field.Message = SLMessage.INSTANCE.stringToVariableUTF(str + '|' + str2);
        if (sLInventoryEntry != null) {
            try {
                ImprovedInstantMessage.MessageBlock messageBlock = improvedInstantMessage.MessageBlock_Field;
                SLMessage.Companion companion = SLMessage.INSTANCE;
                UUID uuid2 = sLInventoryEntry.uuid;
                Intrinsics.checkNotNull(uuid2);
                UUID uuid3 = sLInventoryEntry.ownerUUID;
                Intrinsics.checkNotNull(uuid3);
                messageBlock.BinaryBucket = companion.stringToVariableOEM(new LLSDMap(new LLSDMap.LLSDMapEntry("item_id", new LLSDUUID(uuid2)), new LLSDMap.LLSDMapEntry("owner_id", new LLSDUUID(uuid3))).serializeToXML());
            } catch (IOException e) {
                e.printStackTrace();
                improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[0];
            }
        } else {
            improvedInstantMessage.MessageBlock_Field.BinaryBucket = new byte[0];
        }
        improvedInstantMessage.setReliable(true);
        SendMessage(improvedInstantMessage);
    }

    public final void SetGroupContribution(UUID uuid, int i) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SetGroupContribution setGroupContribution = new SetGroupContribution();
        setGroupContribution.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        setGroupContribution.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        setGroupContribution.Data_Field.GroupID = uuid;
        setGroupContribution.Data_Field.Contribution = i;
        setGroupContribution.setReliable(true);
        setGroupContribution.setEventListener(new SLMessageEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.SetGroupContribution.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                AgentDataUpdateRequest agentDataUpdateRequest = new AgentDataUpdateRequest();
                agentDataUpdateRequest.AgentData_Field.AgentID = SLGroupManager.this.getCircuitInfoField().agentID;
                agentDataUpdateRequest.AgentData_Field.SessionID = SLGroupManager.this.getCircuitInfoField().sessionID;
                agentDataUpdateRequest.setReliable(true);
                SLGroupManager.this.SendMessage(agentDataUpdateRequest);
            }

            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageTimeout(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
            }
        });
        SendMessage(setGroupContribution);
    }

    public final void SetGroupOptions(UUID uuid, boolean z, boolean z2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SetGroupAcceptNotices setGroupAcceptNotices = new SetGroupAcceptNotices();
        setGroupAcceptNotices.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        setGroupAcceptNotices.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        setGroupAcceptNotices.Data_Field.GroupID = uuid;
        setGroupAcceptNotices.Data_Field.AcceptNotices = z;
        setGroupAcceptNotices.NewData_Field.ListInProfile = z2;
        setGroupAcceptNotices.setReliable(true);
        SendMessage(setGroupAcceptNotices);
        SLModules modules = getAgentCircuit().getModules();
        Intrinsics.checkNotNull(modules);
        modules.getUserProfiles().requestAgentDataUpdate();
    }

    public final void SetGroupRole(UUID uuid, UUID uuid2) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(uuid2, "uuid2");
        GroupTitleUpdate groupTitleUpdate = new GroupTitleUpdate();
        groupTitleUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupTitleUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupTitleUpdate.AgentData_Field.GroupID = uuid;
        groupTitleUpdate.AgentData_Field.TitleRoleID = uuid2;
        groupTitleUpdate.setReliable(true);
        SendMessage(groupTitleUpdate);
        requestGroupTitles(uuid);
    }

    public final void SetRoleProperties(final UUID uuid, final UUID uuid2, String str, String str2, String str3, long j) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(str2, "str2");
        Intrinsics.checkNotNullParameter(str3, "str3");
        Debug.Printf("GroupRole: setting role properties for role %s", uuid2);
        GroupRoleUpdate groupRoleUpdate = new GroupRoleUpdate();
        groupRoleUpdate.AgentData_Field.AgentID = getCircuitInfoField().agentID;
        groupRoleUpdate.AgentData_Field.SessionID = getCircuitInfoField().sessionID;
        groupRoleUpdate.AgentData_Field.GroupID = uuid;
        GroupRoleUpdate.RoleData roleData = new GroupRoleUpdate.RoleData();
        roleData.RoleID = uuid2 == null ? UUID.randomUUID() : uuid2;
        roleData.Name = SLMessage.INSTANCE.stringToVariableOEM(str);
        roleData.Title = SLMessage.INSTANCE.stringToVariableOEM(str2);
        roleData.Description = SLMessage.INSTANCE.stringToVariableOEM(str3);
        roleData.Powers = j;
        roleData.UpdateType = uuid2 != null ? 3 : 4;
        groupRoleUpdate.RoleData_Fields.add(roleData);
        groupRoleUpdate.setReliable(true);
        groupRoleUpdate.setEventListener(new SLMessageEventListener.SLMessageBaseEventListener() { // from class: com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager.SetRoleProperties.1
            @Override // com.lumiyaviewer.lumiya.slproto.SLMessageEventListener.SLMessageBaseEventListener, com.lumiyaviewer.lumiya.slproto.SLMessageEventListener
            public void onMessageAcknowledged(SLMessage sLMessage) {
                Intrinsics.checkNotNullParameter(sLMessage, "sLMessage");
                Debug.Printf("GroupRole: ack set properties for role %s", uuid2);
                UserManager userManager = SLGroupManager.this.userManager;
                Intrinsics.checkNotNull(userManager);
                userManager.getGroupRoles().requestUpdate(uuid);
            }
        });
        SendMessage(groupRoleUpdate);
    }

    public final UUID getActiveGroupID() {
        return this.activeGroupID;
    }
}
