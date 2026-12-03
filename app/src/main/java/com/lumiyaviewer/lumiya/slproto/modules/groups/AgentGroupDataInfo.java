package com.lumiyaviewer.lumiya.slproto.modules.groups;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDSerialized;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AgentGroupDataInfo.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0012\u0013\u0014B\u0005¢\u0006\u0002\u0010\u0002R$\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006@\u0006X\u0087.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0006\u0010\u0007\"\u0004\b\b\u0010\tR$\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00048\u0006@\u0006X\u0087.¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\u0007\"\u0004\b\r\u0010\tR&\u0010\u000e\u001a\n\u0012\u0004\u0012\u00020\u000f\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0007\"\u0004\b\u0011\u0010\t¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo;", "", "()V", "AgentData", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$AgentDataEntry;", "getAgentData", "()Ljava/util/List;", "setAgentData", "(Ljava/util/List;)V", "GroupData", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$GroupDataEntry;", "getGroupData", "setGroupData", "NewGroupData", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$NewGroupDataEntry;", "getNewGroupData", "setNewGroupData", "AgentDataEntry", "GroupDataEntry", "NewGroupDataEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AgentGroupDataInfo {

    @LLSDSerialized
    public List<? extends AgentDataEntry> AgentData;

    @LLSDSerialized
    public List<? extends GroupDataEntry> GroupData;

    @LLSDSerialized
    private List<? extends NewGroupDataEntry> NewGroupData;

    public final List<AgentDataEntry> getAgentData() {
        List list = this.AgentData;
        if (list != null) {
            return list;
        }
        Intrinsics.throwUninitializedPropertyAccessException("AgentData");
        return null;
    }

    public final void setAgentData(List<? extends AgentDataEntry> list) {
        Intrinsics.checkNotNullParameter(list, "<set-?>");
        this.AgentData = list;
    }

    public final List<GroupDataEntry> getGroupData() {
        List list = this.GroupData;
        if (list != null) {
            return list;
        }
        Intrinsics.throwUninitializedPropertyAccessException("GroupData");
        return null;
    }

    public final void setGroupData(List<? extends GroupDataEntry> list) {
        Intrinsics.checkNotNullParameter(list, "<set-?>");
        this.GroupData = list;
    }

    public final List<NewGroupDataEntry> getNewGroupData() {
        return (List<NewGroupDataEntry>) (List) this.NewGroupData;
    }

    public final void setNewGroupData(List<? extends NewGroupDataEntry> list) {
        this.NewGroupData = list;
    }

    /* JADX INFO: compiled from: AgentGroupDataInfo.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R \u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR \u0010\t\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u0006\"\u0004\b\u000b\u0010\b¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$AgentDataEntry;", "", "()V", "AgentID", "Ljava/util/UUID;", "getAgentID", "()Ljava/util/UUID;", "setAgentID", "(Ljava/util/UUID;)V", "AvatarID", "getAvatarID", "setAvatarID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentDataEntry {

        @LLSDSerialized
        private UUID AgentID;

        @LLSDSerialized
        private UUID AvatarID;

        public final UUID getAgentID() {
            return this.AgentID;
        }

        public final void setAgentID(UUID uuid) {
            this.AgentID = uuid;
        }

        public final UUID getAvatarID() {
            return this.AvatarID;
        }

        public final void setAvatarID(UUID uuid) {
            this.AvatarID = uuid;
        }
    }

    /* JADX INFO: compiled from: AgentGroupDataInfo.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\u000b\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001e\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001e\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR \u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R \u0010\u0015\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0012\"\u0004\b\u0017\u0010\u0014R\u001e\u0010\u0018\u001a\u00020\u00198\u0006@\u0006X\u0087.¢\u0006\u000e\n\u0000\u001a\u0004\b\u001a\u0010\u001b\"\u0004\b\u001c\u0010\u001dR\u001e\u0010\u001e\u001a\u00020\u001f8\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b \u0010!\"\u0004\b\"\u0010#R\u001e\u0010$\u001a\u00020\u00198\u0006@\u0006X\u0087.¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010\u001b\"\u0004\b&\u0010\u001dR\u001e\u0010'\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010\u0006\"\u0004\b)\u0010\b¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$GroupDataEntry;", "", "()V", "AcceptNotices", "", "getAcceptNotices", "()Z", "setAcceptNotices", "(Z)V", "Contribution", "", "getContribution", "()I", "setContribution", "(I)V", "GroupID", "Ljava/util/UUID;", "getGroupID", "()Ljava/util/UUID;", "setGroupID", "(Ljava/util/UUID;)V", "GroupInsigniaID", "getGroupInsigniaID", "setGroupInsigniaID", "GroupName", "", "getGroupName", "()Ljava/lang/String;", "setGroupName", "(Ljava/lang/String;)V", "GroupPowers", "", "getGroupPowers", "()J", "setGroupPowers", "(J)V", "GroupTitle", "getGroupTitle", "setGroupTitle", "ListInProfile", "getListInProfile", "setListInProfile", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class GroupDataEntry {

        @LLSDSerialized
        private boolean AcceptNotices;

        @LLSDSerialized
        private int Contribution;

        @LLSDSerialized
        private UUID GroupID;

        @LLSDSerialized
        private UUID GroupInsigniaID;

        @LLSDSerialized
        public String GroupName;

        @LLSDSerialized
        private long GroupPowers;

        @LLSDSerialized
        public String GroupTitle = ""; // Correction 27: genuine lateinit in the original, but the AgentGroupDataUpdate body carries no GroupTitle key (Firestorm key list) — default to "" so an absent key yields an empty title instead of UninitializedPropertyAccessException in AvatarGroupEntry.<init>.

        @LLSDSerialized
        private boolean ListInProfile;

        public final boolean getAcceptNotices() {
            return this.AcceptNotices;
        }

        public final void setAcceptNotices(boolean z) {
            this.AcceptNotices = z;
        }

        public final int getContribution() {
            return this.Contribution;
        }

        public final void setContribution(int i) {
            this.Contribution = i;
        }

        public final UUID getGroupID() {
            return this.GroupID;
        }

        public final void setGroupID(UUID uuid) {
            this.GroupID = uuid;
        }

        public final UUID getGroupInsigniaID() {
            return this.GroupInsigniaID;
        }

        public final void setGroupInsigniaID(UUID uuid) {
            this.GroupInsigniaID = uuid;
        }

        public final String getGroupName() {
            String str = this.GroupName;
            if (str != null) {
                return str;
            }
            Intrinsics.throwUninitializedPropertyAccessException("GroupName");
            return null;
        }

        public final void setGroupName(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.GroupName = str;
        }

        public final long getGroupPowers() {
            return this.GroupPowers;
        }

        public final void setGroupPowers(long j) {
            this.GroupPowers = j;
        }

        public final String getGroupTitle() {
            String str = this.GroupTitle;
            if (str != null) {
                return str;
            }
            Intrinsics.throwUninitializedPropertyAccessException("GroupTitle");
            return null;
        }

        public final void setGroupTitle(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.GroupTitle = str;
        }

        public final boolean getListInProfile() {
            return this.ListInProfile;
        }

        public final void setListInProfile(boolean z) {
            this.ListInProfile = z;
        }
    }

    /* JADX INFO: compiled from: AgentGroupDataInfo.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001e\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\b¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AgentGroupDataInfo$NewGroupDataEntry;", "", "()V", "ListInProfile", "", "getListInProfile", "()Z", "setListInProfile", "(Z)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NewGroupDataEntry {

        @LLSDSerialized
        private boolean ListInProfile;

        public final boolean getListInProfile() {
            return this.ListInProfile;
        }

        public final void setListInProfile(boolean z) {
            this.ListInProfile = z;
        }
    }
}
