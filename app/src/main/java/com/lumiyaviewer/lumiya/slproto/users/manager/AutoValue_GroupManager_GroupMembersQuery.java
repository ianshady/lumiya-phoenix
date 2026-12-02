package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_GroupManager_GroupMembersQuery.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0013\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0096\u0002J\b\u0010\n\u001a\u00020\u0003H\u0016J\b\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\u0003H\u0016J\b\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_GroupManager_GroupMembersQuery;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMembersQuery;", "groupIDValue", "Ljava/util/UUID;", "requestIDValue", "(Ljava/util/UUID;Ljava/util/UUID;)V", "equals", "", "other", "", "groupID", "hashCode", "", "requestID", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_GroupManager_GroupMembersQuery extends GroupManager.GroupMembersQuery {
    private final UUID groupIDValue;

    /* JADX INFO: renamed from: requestIDValue, reason: from kotlin metadata and from toString */
    private final UUID requestID;

    public AutoValue_GroupManager_GroupMembersQuery(UUID groupIDValue, UUID requestIDValue) {
        Intrinsics.checkNotNullParameter(groupIDValue, "groupIDValue");
        Intrinsics.checkNotNullParameter(requestIDValue, "requestIDValue");
        this.groupIDValue = groupIDValue;
        this.requestID = requestIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupMembersQuery
    /* JADX INFO: renamed from: groupID, reason: from getter */
    public UUID getGroupIDValue() {
        return this.groupIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager.GroupMembersQuery
    /* JADX INFO: renamed from: requestID, reason: from getter */
    public UUID getRequestID() {
        return this.requestID;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof GroupManager.GroupMembersQuery) {
            return Intrinsics.areEqual(this.groupIDValue, ((GroupManager.GroupMembersQuery) other).getGroupIDValue()) && Intrinsics.areEqual(this.requestID, ((GroupManager.GroupMembersQuery) other).getRequestID());
        }
        return false;
    }

    public int hashCode() {
        return ((this.groupIDValue.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.requestID.hashCode();
    }

    public String toString() {
        return "GroupMembersQuery{groupID=" + this.groupIDValue + ", requestID=" + this.requestID + '}';
    }
}
