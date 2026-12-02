package com.lumiyaviewer.lumiya.dao;

import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: GroupRoleMemberList.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0011\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005B#\b\u0016\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0004\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\b\u0010\n\u001a\u0004\u0018\u00010\u0004J\u0006\u0010\u000b\u001a\u00020\bJ\b\u0010\f\u001a\u0004\u0018\u00010\u0004J\u0010\u0010\r\u001a\u00020\u000e2\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004J\u000e\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0007\u001a\u00020\bJ\u0010\u0010\u0010\u001a\u00020\u000e2\b\u0010\u0006\u001a\u0004\u0018\u00010\u0004R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupRoleMemberList;", "", "()V", "groupID", "Ljava/util/UUID;", "(Ljava/util/UUID;)V", "requestID", "mustRevalidate", "", "(Ljava/util/UUID;Ljava/util/UUID;Z)V", "getGroupID", "getMustRevalidate", "getRequestID", "setGroupID", "", "setMustRevalidate", "setRequestID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GroupRoleMemberList {
    private UUID groupID;
    private boolean mustRevalidate;
    private UUID requestID;

    public GroupRoleMemberList() {
    }

    public GroupRoleMemberList(UUID groupID) {
        this.groupID = groupID;
    }

    public GroupRoleMemberList(UUID groupID, UUID requestID, boolean mustRevalidate) {
        this.groupID = groupID;
        this.requestID = requestID;
        this.mustRevalidate = mustRevalidate;
    }

    public final UUID getGroupID() {
        return this.groupID;
    }

    public final boolean getMustRevalidate() {
        return this.mustRevalidate;
    }

    public final UUID getRequestID() {
        return this.requestID;
    }

    public final void setGroupID(UUID groupID) {
        this.groupID = groupID;
    }

    public final void setMustRevalidate(boolean mustRevalidate) {
        this.mustRevalidate = mustRevalidate;
    }

    public final void setRequestID(UUID requestID) {
        this.requestID = requestID;
    }
}
