package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: GroupRoleMember.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000f\u0018\u00002\u00020\u0001B7\b\u0007\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0007R\u001c\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u001c\u0010\u0004\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\t\"\u0004\b\r\u0010\u000bR\u001c\u0010\u0005\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\t\"\u0004\b\u000f\u0010\u000bR\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\t\"\u0004\b\u0011\u0010\u000b¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupRoleMember;", "", "groupID", "Ljava/util/UUID;", "requestID", "roleID", "userID", "(Ljava/util/UUID;Ljava/util/UUID;Ljava/util/UUID;Ljava/util/UUID;)V", "getGroupID", "()Ljava/util/UUID;", "setGroupID", "(Ljava/util/UUID;)V", "getRequestID", "setRequestID", "getRoleID", "setRoleID", "getUserID", "setUserID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GroupRoleMember {
    private UUID groupID;
    private UUID requestID;
    private UUID roleID;
    private UUID userID;

    public GroupRoleMember() {
        this(null, null, null, null, 15, null);
    }

    public GroupRoleMember(UUID uuid) {
        this(uuid, null, null, null, 14, null);
    }

    public GroupRoleMember(UUID uuid, UUID uuid2) {
        this(uuid, uuid2, null, null, 12, null);
    }

    public GroupRoleMember(UUID uuid, UUID uuid2, UUID uuid3) {
        this(uuid, uuid2, uuid3, null, 8, null);
    }

    public GroupRoleMember(UUID groupID, UUID requestID, UUID roleID, UUID userID) {
        this.groupID = groupID;
        this.requestID = requestID;
        this.roleID = roleID;
        this.userID = userID;
    }

    public /* synthetic */ GroupRoleMember(UUID uuid, UUID uuid2, UUID uuid3, UUID uuid4, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? null : uuid, (i & 2) != 0 ? null : uuid2, (i & 4) != 0 ? null : uuid3, (i & 8) != 0 ? null : uuid4);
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

    public final UUID getRoleID() {
        return this.roleID;
    }

    public final void setRoleID(UUID uuid) {
        this.roleID = uuid;
    }

    public final UUID getUserID() {
        return this.userID;
    }

    public final void setUserID(UUID uuid) {
        this.userID = uuid;
    }
}
