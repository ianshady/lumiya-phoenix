package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: GroupMemberList.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0011\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005B\u001b\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0007J\b\u0010\t\u001a\u0004\u0018\u00010\u0004J\b\u0010\n\u001a\u0004\u0018\u00010\u0004J\u0010\u0010\u000b\u001a\u00020\f2\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004J\u0010\u0010\r\u001a\u00020\f2\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupMemberList;", "", "()V", "uuid", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "requestID", "(Ljava/util/UUID;Ljava/util/UUID;)V", "groupID", "getGroupID", "getRequestID", "setGroupID", "", "setRequestID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GroupMemberList {
    private UUID groupID;
    private UUID requestID;

    public GroupMemberList() {
    }

    public GroupMemberList(UUID uuid) {
        this.groupID = uuid;
    }

    public GroupMemberList(UUID uuid, UUID requestID) {
        this.groupID = uuid;
        this.requestID = requestID;
    }

    public final UUID getGroupID() {
        return this.groupID;
    }

    public final UUID getRequestID() {
        return this.requestID;
    }

    public final void setGroupID(UUID uuid) {
        this.groupID = uuid;
    }

    public final void setRequestID(UUID uuid) {
        this.requestID = uuid;
    }
}
