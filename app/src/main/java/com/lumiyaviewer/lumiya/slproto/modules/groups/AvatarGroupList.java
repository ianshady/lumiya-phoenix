package com.lumiyaviewer.lumiya.slproto.modules.groups;

import com.google.common.collect.ImmutableMap;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.AgentGroupDataUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarGroupsReply;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarGroupList.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001\u0012B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007B\u000f\b\u0016\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nR\u001c\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u000e0\f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u0004\u0018\u00010\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u00020\u00118\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "Ljava/io/Serializable;", "agentGroupDataUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentGroupDataUpdate;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/AgentGroupDataUpdate;)V", "avatarGroupsReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply;)V", "agentGroupDataInfo", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo;)V", "Groups", "Lcom/google/common/collect/ImmutableMap;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "avatarID", "newGroupDataValid", "", "AvatarGroupEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AvatarGroupList implements Serializable {
    public final ImmutableMap<UUID, AvatarGroupEntry> Groups;
    public final UUID avatarID;
    public final boolean newGroupDataValid;

    /* JADX INFO: compiled from: AvatarGroupList.kt */
    @Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bB\u0019\b\u0016\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\rR\u0010\u0010\u000e\u001a\u00020\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u00020\u00118\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u0004\u0018\u00010\u00138\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u0004\u0018\u00010\u00138\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u00020\u00168\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u00020\u00188\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u0004\u0018\u00010\u00168\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u00020\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "Ljava/io/Serializable;", "groupData", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentGroupDataUpdate$GroupData;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/AgentGroupDataUpdate$GroupData;)V", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply$GroupData;", "newGroupData", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply$NewGroupData;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply$GroupData;Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarGroupsReply$NewGroupData;)V", "groupDataEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$GroupDataEntry;", "newGroupDataEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$NewGroupDataEntry;", "(Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$GroupDataEntry;Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$NewGroupDataEntry;)V", "AcceptNotices", "", "Contribution", "", "GroupID", "Ljava/util/UUID;", "GroupInsigniaID", "GroupName", "", "GroupPowers", "", "GroupTitle", "ListInProfile", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AvatarGroupEntry implements Serializable {
        public final boolean AcceptNotices;
        public final int Contribution;
        public final UUID GroupID;
        public final UUID GroupInsigniaID;
        public final String GroupName;
        public final long GroupPowers;
        public final String GroupTitle;
        public final boolean ListInProfile;

        public AvatarGroupEntry(AgentGroupDataUpdate.GroupData groupData) {
            Intrinsics.checkNotNullParameter(groupData, "groupData");
            SLMessage.Companion companion = SLMessage.INSTANCE;
            byte[] bArr = groupData.GroupName;
            Intrinsics.checkNotNull(bArr);
            this.GroupName = companion.stringFromVariableOEM(bArr);
            this.GroupTitle = null;
            this.AcceptNotices = groupData.AcceptNotices;
            this.GroupPowers = groupData.GroupPowers;
            this.GroupInsigniaID = groupData.GroupInsigniaID;
            this.ListInProfile = true;
            this.GroupID = groupData.GroupID;
            this.Contribution = groupData.Contribution;
        }

        public AvatarGroupEntry(AvatarGroupsReply.GroupData groupData, AvatarGroupsReply.NewGroupData newGroupData) {
            Intrinsics.checkNotNullParameter(groupData, "groupData");
            SLMessage.Companion companion = SLMessage.INSTANCE;
            byte[] bArr = groupData.GroupName;
            Intrinsics.checkNotNull(bArr);
            this.GroupName = companion.stringFromVariableOEM(bArr);
            SLMessage.Companion companion2 = SLMessage.INSTANCE;
            byte[] bArr2 = groupData.GroupTitle;
            Intrinsics.checkNotNull(bArr2);
            this.GroupTitle = companion2.stringFromVariableOEM(bArr2);
            this.AcceptNotices = groupData.AcceptNotices;
            this.GroupPowers = groupData.GroupPowers;
            this.GroupInsigniaID = groupData.GroupInsigniaID;
            this.ListInProfile = newGroupData != null ? newGroupData.ListInProfile : true;
            this.GroupID = groupData.GroupID;
            this.Contribution = 0;
        }

        public AvatarGroupEntry(AgentGroupDataInfo.GroupDataEntry groupDataEntry, AgentGroupDataInfo.NewGroupDataEntry newGroupDataEntry) {
            Intrinsics.checkNotNullParameter(groupDataEntry, "groupDataEntry");
            this.GroupName = groupDataEntry.getGroupName();
            this.GroupTitle = groupDataEntry.getGroupTitle();
            this.AcceptNotices = groupDataEntry.getAcceptNotices();
            this.GroupPowers = groupDataEntry.getGroupPowers();
            this.GroupInsigniaID = groupDataEntry.getGroupInsigniaID();
            this.ListInProfile = newGroupDataEntry != null ? newGroupDataEntry.getListInProfile() : groupDataEntry.getListInProfile();
            this.GroupID = groupDataEntry.getGroupID();
            this.Contribution = groupDataEntry.getContribution();
        }
    }

    public AvatarGroupList(AgentGroupDataUpdate agentGroupDataUpdate) {
        Intrinsics.checkNotNullParameter(agentGroupDataUpdate, "agentGroupDataUpdate");
        this.avatarID = agentGroupDataUpdate.AgentData_Field.AgentID;
        Debug.Printf("AvatarGroupList: created from AgentGroupDataUpdate (%s)", this.avatarID);
        ImmutableMap.Builder builder = ImmutableMap.builder();
        for (AgentGroupDataUpdate.GroupData groupData : agentGroupDataUpdate.GroupData_Fields) {
            if (!Intrinsics.areEqual(UUIDPool.ZeroUUID, groupData.GroupID)) {
                UUID uuid = groupData.GroupID;
                Intrinsics.checkNotNull(groupData);
                builder.put(uuid, new AvatarGroupEntry(groupData));
            }
        }
        ImmutableMap<UUID, AvatarGroupEntry> immutableMapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        this.Groups = immutableMapBuild;
        this.newGroupDataValid = true;
    }

    public AvatarGroupList(AvatarGroupsReply avatarGroupsReply) {
        Intrinsics.checkNotNullParameter(avatarGroupsReply, "avatarGroupsReply");
        this.avatarID = avatarGroupsReply.AgentData_Field.AvatarID;
        Debug.Printf("AvatarGroupList: created from AvatarGroupsReply (%s)", this.avatarID);
        ImmutableMap.Builder builder = ImmutableMap.builder();
        for (AvatarGroupsReply.GroupData groupData : avatarGroupsReply.GroupData_Fields) {
            if (!Intrinsics.areEqual(UUIDPool.ZeroUUID, groupData.GroupID)) {
                UUID uuid = groupData.GroupID;
                Intrinsics.checkNotNull(groupData);
                builder.put(uuid, new AvatarGroupEntry(groupData, avatarGroupsReply.NewGroupData_Field));
            }
        }
        ImmutableMap<UUID, AvatarGroupEntry> immutableMapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        this.Groups = immutableMapBuild;
        this.newGroupDataValid = true;
    }

    /* JADX WARN: Code duplicated, block: B:15:0x0074  */
    public AvatarGroupList(AgentGroupDataInfo agentGroupDataInfo) {
        UUID agentID;
        AgentGroupDataInfo.NewGroupDataEntry newGroupDataEntry;
        Intrinsics.checkNotNullParameter(agentGroupDataInfo, "agentGroupDataInfo");
        if (agentGroupDataInfo.getAgentData().get(0).getAvatarID() != null) {
            agentID = agentGroupDataInfo.getAgentData().get(0).getAvatarID();
        } else {
            agentID = agentGroupDataInfo.getAgentData().get(0).getAgentID();
        }
        this.avatarID = agentID;
        Debug.Printf("AvatarGroupList: created from AgentGroupDataInfo (%s)", this.avatarID);
        ImmutableMap.Builder builder = ImmutableMap.builder();
        for (int i = 0; i < agentGroupDataInfo.getGroupData().size(); i++) {
            if (agentGroupDataInfo.getNewGroupData() != null) {
                List<AgentGroupDataInfo.NewGroupDataEntry> newGroupData = agentGroupDataInfo.getNewGroupData();
                Intrinsics.checkNotNull(newGroupData);
                if (i >= newGroupData.size()) {
                    newGroupDataEntry = null;
                } else {
                    List<AgentGroupDataInfo.NewGroupDataEntry> newGroupData2 = agentGroupDataInfo.getNewGroupData();
                    Intrinsics.checkNotNull(newGroupData2);
                    newGroupDataEntry = newGroupData2.get(i);
                }
            } else {
                newGroupDataEntry = null;
            }
            UUID uuid = agentGroupDataInfo.getGroupData().get(i).getGroupID();
            if (!Intrinsics.areEqual(UUIDPool.ZeroUUID, uuid)) {
                Intrinsics.checkNotNull(uuid);
                builder.put(uuid, new AvatarGroupEntry(agentGroupDataInfo.getGroupData().get(i), newGroupDataEntry));
            }
        }
        ImmutableMap<UUID, AvatarGroupEntry> immutableMapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        this.Groups = immutableMapBuild;
        this.newGroupDataValid = agentGroupDataInfo.getNewGroupData() != null;
    }
}
