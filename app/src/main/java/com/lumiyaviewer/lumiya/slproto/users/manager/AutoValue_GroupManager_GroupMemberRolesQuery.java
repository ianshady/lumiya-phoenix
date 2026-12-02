package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_GroupManager_GroupMemberRolesQuery.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0096\u0002J\b\u0010\u000b\u001a\u00020\u0003H\u0016J\b\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\u0003H\u0016J\b\u0010\u000f\u001a\u00020\u0003H\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_GroupManager_GroupMemberRolesQuery;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMemberRolesQuery;", "groupIDValue", "Ljava/util/UUID;", "memberIDValue", "requestIDValue", "(Ljava/util/UUID;Ljava/util/UUID;Ljava/util/UUID;)V", "equals", "", "other", "", "groupID", "hashCode", "", "memberID", "requestID", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_GroupManager_GroupMemberRolesQuery extends GroupManager.GroupMemberRolesQuery {
    private final UUID groupIDValue;

    /* JADX INFO: renamed from: memberIDValue, reason: from kotlin metadata and from toString */
    private final UUID memberID;

    /* JADX INFO: renamed from: requestIDValue, reason: from kotlin metadata and from toString */
    private final UUID requestID;

    public AutoValue_GroupManager_GroupMemberRolesQuery(UUID groupIDValue, UUID memberIDValue, UUID requestIDValue) {
        Intrinsics.checkNotNullParameter(groupIDValue, "groupIDValue");
        Intrinsics.checkNotNullParameter(memberIDValue, "memberIDValue");
        Intrinsics.checkNotNullParameter(requestIDValue, "requestIDValue");
        this.groupIDValue = groupIDValue;
        this.memberID = memberIDValue;
        this.requestID = requestIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupMemberRolesQuery
    /* JADX INFO: renamed from: groupID, reason: from getter */
    public UUID getGroupIDValue() {
        return this.groupIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupMemberRolesQuery
    /* JADX INFO: renamed from: memberID, reason: from getter */
    public UUID getMemberID() {
        return this.memberID;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupMemberRolesQuery
    /* JADX INFO: renamed from: requestID, reason: from getter */
    public UUID getRequestID() {
        return this.requestID;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof GroupManager.GroupMemberRolesQuery) {
            return Intrinsics.areEqual(this.groupIDValue, ((GroupManager.GroupMemberRolesQuery) other).getGroupIDValue()) && Intrinsics.areEqual(this.memberID, ((GroupManager.GroupMemberRolesQuery) other).getMemberID()) && Intrinsics.areEqual(this.requestID, ((GroupManager.GroupMemberRolesQuery) other).getRequestID());
        }
        return false;
    }

    public int hashCode() {
        int result = this.groupIDValue.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED;
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((result * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.memberID.hashCode())) ^ this.requestID.hashCode();
    }

    public String toString() {
        return "GroupMemberRolesQuery{groupID=" + this.groupIDValue + ", memberID=" + this.memberID + ", requestID=" + this.requestID + '}';
    }
}
