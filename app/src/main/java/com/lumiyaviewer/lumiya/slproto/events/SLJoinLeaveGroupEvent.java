package com.lumiyaviewer.lumiya.slproto.events;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLJoinLeaveGroupEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\t\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007J\t\u0010\b\u001a\u00020\u0003HÆ\u0003J\t\u0010\t\u001a\u00020\u0005HÆ\u0003J\t\u0010\n\u001a\u00020\u0005HÆ\u0003J'\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\f\u001a\u00020\u00052\b\u0010\r\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000e\u001a\u00020\u000fHÖ\u0001J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLJoinLeaveGroupEvent;", "", "groupID", "Ljava/util/UUID;", "isJoin", "", "success", "(Ljava/util/UUID;ZZ)V", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLJoinLeaveGroupEvent {
    public final UUID groupID;
    public final boolean isJoin;
    public final boolean success;

    public static /* synthetic */ SLJoinLeaveGroupEvent copy$default(SLJoinLeaveGroupEvent sLJoinLeaveGroupEvent, UUID uuid, boolean z, boolean z2, int i, Object obj) {
        if ((i & 1) != 0) {
            uuid = sLJoinLeaveGroupEvent.groupID;
        }
        if ((i & 2) != 0) {
            z = sLJoinLeaveGroupEvent.isJoin;
        }
        if ((i & 4) != 0) {
            z2 = sLJoinLeaveGroupEvent.success;
        }
        return sLJoinLeaveGroupEvent.copy(uuid, z, z2);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final UUID component1() {
        return this.groupID;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final boolean component2() {
        return this.isJoin;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final boolean component3() {
        return this.success;
    }

    public final SLJoinLeaveGroupEvent copy(UUID groupID, boolean isJoin, boolean success) {
        Intrinsics.checkNotNullParameter(groupID, "groupID");
        return new SLJoinLeaveGroupEvent(groupID, isJoin, success);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SLJoinLeaveGroupEvent)) {
            return false;
        }
        SLJoinLeaveGroupEvent sLJoinLeaveGroupEvent = (SLJoinLeaveGroupEvent) other;
        return Intrinsics.areEqual(this.groupID, sLJoinLeaveGroupEvent.groupID) && this.isJoin == sLJoinLeaveGroupEvent.isJoin && this.success == sLJoinLeaveGroupEvent.success;
    }

    public int hashCode() {
        return (((this.groupID.hashCode() * 31) + Boolean.hashCode(this.isJoin)) * 31) + Boolean.hashCode(this.success);
    }

    public String toString() {
        return "SLJoinLeaveGroupEvent(groupID=" + this.groupID + ", isJoin=" + this.isJoin + ", success=" + this.success + ')';
    }

    public SLJoinLeaveGroupEvent(UUID groupID, boolean isJoin, boolean success) {
        Intrinsics.checkNotNullParameter(groupID, "groupID");
        this.groupID = groupID;
        this.isJoin = isJoin;
        this.success = success;
    }
}
