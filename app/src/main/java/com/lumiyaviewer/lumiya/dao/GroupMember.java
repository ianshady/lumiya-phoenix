package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: GroupMember.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0018\u0018\u00002\u00020\u0001Ba\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\t\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\t\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e¢\u0006\u0002\u0010\u000fR\u001a\u0010\n\u001a\u00020\u000bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R\u001a\u0010\u0006\u001a\u00020\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017R\u001c\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0018\u0010\u0019\"\u0004\b\u001a\u0010\u001bR\u0012\u0010\r\u001a\u00020\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\b\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\u001d\"\u0004\b\u001e\u0010\u001fR\u001c\u0010\u0004\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b \u0010\u0019\"\u0004\b!\u0010\u001bR\u001c\u0010\f\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\"\u0010\u001d\"\u0004\b#\u0010\u001fR\u001c\u0010\u0005\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b$\u0010\u0019\"\u0004\b%\u0010\u001b¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupMember;", "", "groupID", "Ljava/util/UUID;", "requestID", "userID", "contribution", "", "onlineStatus", "", "agentPowers", "", "title", "isOwner", "", "(Ljava/util/UUID;Ljava/util/UUID;Ljava/util/UUID;ILjava/lang/String;JLjava/lang/String;Z)V", "getAgentPowers", "()J", "setAgentPowers", "(J)V", "getContribution", "()I", "setContribution", "(I)V", "getGroupID", "()Ljava/util/UUID;", "setGroupID", "(Ljava/util/UUID;)V", "getOnlineStatus", "()Ljava/lang/String;", "setOnlineStatus", "(Ljava/lang/String;)V", "getRequestID", "setRequestID", "getTitle", "setTitle", "getUserID", "setUserID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GroupMember {
    private long agentPowers;
    private int contribution;
    private UUID groupID;
    public boolean isOwner;
    private String onlineStatus;
    private UUID requestID;
    private String title;
    private UUID userID;

    public GroupMember() {
        this(null, null, null, 0, null, 0L, null, false, 255, null);
    }

    public GroupMember(UUID uuid) {
        this(uuid, null, null, 0, null, 0L, null, false, 254, null);
    }

    public GroupMember(UUID uuid, UUID uuid2) {
        this(uuid, uuid2, null, 0, null, 0L, null, false, 252, null);
    }

    public GroupMember(UUID uuid, UUID uuid2, UUID uuid3) {
        this(uuid, uuid2, uuid3, 0, null, 0L, null, false, 248, null);
    }

    public GroupMember(UUID uuid, UUID uuid2, UUID uuid3, int i) {
        this(uuid, uuid2, uuid3, i, null, 0L, null, false, 240, null);
    }

    public GroupMember(UUID uuid, UUID uuid2, UUID uuid3, int i, String str) {
        this(uuid, uuid2, uuid3, i, str, 0L, null, false, 224, null);
    }

    public GroupMember(UUID uuid, UUID uuid2, UUID uuid3, int i, String str, long j) {
        this(uuid, uuid2, uuid3, i, str, j, null, false, 192, null);
    }

    public GroupMember(UUID uuid, UUID uuid2, UUID uuid3, int i, String str, long j, String str2) {
        this(uuid, uuid2, uuid3, i, str, j, str2, false, 128, null);
    }

    public GroupMember(UUID groupID, UUID requestID, UUID userID, int contribution, String onlineStatus, long agentPowers, String title, boolean isOwner) {
        this.groupID = groupID;
        this.requestID = requestID;
        this.userID = userID;
        this.contribution = contribution;
        this.onlineStatus = onlineStatus;
        this.agentPowers = agentPowers;
        this.title = title;
        this.isOwner = isOwner;
    }

    public /* synthetic */ GroupMember(UUID uuid, UUID uuid2, UUID uuid3, int i, String str, long j, String str2, boolean z, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? null : uuid, (i2 & 2) != 0 ? null : uuid2, (i2 & 4) != 0 ? null : uuid3, (i2 & 8) != 0 ? 0 : i, (i2 & 16) != 0 ? null : str, (i2 & 32) != 0 ? 0L : j, (i2 & 64) == 0 ? str2 : null, (i2 & 128) == 0 ? z : false);
    }

    public final UUID getGroupID() {
        return this.groupID;
    }

    public final void setGroupID(UUID uuid) {
        this.groupID = uuid;
    }

    public final UUID getRequestID() {
        return this.requestID;
    }

    public final void setRequestID(UUID uuid) {
        this.requestID = uuid;
    }

    public final UUID getUserID() {
        return this.userID;
    }

    public final void setUserID(UUID uuid) {
        this.userID = uuid;
    }

    public final int getContribution() {
        return this.contribution;
    }

    public final void setContribution(int i) {
        this.contribution = i;
    }

    public final String getOnlineStatus() {
        return this.onlineStatus;
    }

    public final void setOnlineStatus(String str) {
        this.onlineStatus = str;
    }

    public final long getAgentPowers() {
        return this.agentPowers;
    }

    public final void setAgentPowers(long j) {
        this.agentPowers = j;
    }

    public final String getTitle() {
        return this.title;
    }

    public final void setTitle(String str) {
        this.title = str;
    }
}
