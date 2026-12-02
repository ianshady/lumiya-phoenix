package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_GroupManager_GroupRoleMembersQuery.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0096\u0002J\b\u0010\u000b\u001a\u00020\u0003H\u0016J\b\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\u0003H\u0016J\b\u0010\u000f\u001a\u00020\u0003H\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_GroupManager_GroupRoleMembersQuery;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupRoleMembersQuery;", "groupIDValue", "Ljava/util/UUID;", "roleIDValue", "requestIDValue", "(Ljava/util/UUID;Ljava/util/UUID;Ljava/util/UUID;)V", "equals", "", "other", "", "groupID", "hashCode", "", "requestID", "roleID", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_GroupManager_GroupRoleMembersQuery extends GroupManager.GroupRoleMembersQuery {
    private final UUID groupIDValue;

    /* JADX INFO: renamed from: requestIDValue, reason: from kotlin metadata and from toString */
    private final UUID requestID;

    /* JADX INFO: renamed from: roleIDValue, reason: from kotlin metadata and from toString */
    private final UUID roleID;

    public AutoValue_GroupManager_GroupRoleMembersQuery(UUID groupIDValue, UUID roleIDValue, UUID requestIDValue) {
        Intrinsics.checkNotNullParameter(groupIDValue, "groupIDValue");
        Intrinsics.checkNotNullParameter(roleIDValue, "roleIDValue");
        Intrinsics.checkNotNullParameter(requestIDValue, "requestIDValue");
        this.groupIDValue = groupIDValue;
        this.roleID = roleIDValue;
        this.requestID = requestIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupRoleMembersQuery
    /* JADX INFO: renamed from: groupID, reason: from getter */
    public UUID getGroupIDValue() {
        return this.groupIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupRoleMembersQuery
    /* JADX INFO: renamed from: requestID, reason: from getter */
    public UUID getRequestID() {
        return this.requestID;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupRoleMembersQuery
    /* JADX INFO: renamed from: roleID, reason: from getter */
    public UUID getRoleID() {
        return this.roleID;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof GroupManager.GroupRoleMembersQuery) {
            return Intrinsics.areEqual(this.groupIDValue, ((GroupManager.GroupRoleMembersQuery) other).getGroupIDValue()) && Intrinsics.areEqual(this.requestID, ((GroupManager.GroupRoleMembersQuery) other).getRequestID()) && Intrinsics.areEqual(this.roleID, ((GroupManager.GroupRoleMembersQuery) other).getRoleID());
        }
        return false;
    }

    public int hashCode() {
        int result = this.groupIDValue.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED;
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((result * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.requestID.hashCode())) ^ this.roleID.hashCode();
    }

    public String toString() {
        return "GroupRoleMembersQuery{groupID=" + this.groupIDValue + ", requestID=" + this.requestID + ", roleID=" + this.roleID + '}';
    }
}
