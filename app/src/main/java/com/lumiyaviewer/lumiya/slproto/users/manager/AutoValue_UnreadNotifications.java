package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableMap;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_UnreadNotifications.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\u0003H\u0016J\u0013\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0096\u0002J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\u0014\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005H\u0016J\b\u0010\u0011\u001a\u00020\u0012H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_UnreadNotifications;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotifications;", "agentUUIDValue", "Ljava/util/UUID;", "notificationGroupsValue", "Lcom/google/common/collect/ImmutableMap;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "(Ljava/util/UUID;Lcom/google/common/collect/ImmutableMap;)V", "agentUUID", "equals", "", "other", "", "hashCode", "", "notificationGroups", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_UnreadNotifications extends UnreadNotifications {
    private final UUID agentUUIDValue;

    /* JADX INFO: renamed from: notificationGroupsValue, reason: from kotlin metadata and from toString */
    private final ImmutableMap<NotificationType, UnreadNotificationInfo> notificationGroups;

    public AutoValue_UnreadNotifications(UUID agentUUIDValue, ImmutableMap<NotificationType, UnreadNotificationInfo> notificationGroupsValue) {
        Intrinsics.checkNotNullParameter(agentUUIDValue, "agentUUIDValue");
        Intrinsics.checkNotNullParameter(notificationGroupsValue, "notificationGroupsValue");
        this.agentUUIDValue = agentUUIDValue;
        this.notificationGroups = notificationGroupsValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotifications
    /* JADX INFO: renamed from: agentUUID, reason: from getter */
    public UUID getAgentUUIDValue() {
        return this.agentUUIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotifications
    public ImmutableMap<NotificationType, UnreadNotificationInfo> notificationGroups() {
        return this.notificationGroups;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof UnreadNotifications) {
            return Intrinsics.areEqual(this.agentUUIDValue, ((UnreadNotifications) other).getAgentUUIDValue()) && Intrinsics.areEqual(this.notificationGroups, ((UnreadNotifications) other).notificationGroups());
        }
        return false;
    }

    public int hashCode() {
        return ((this.agentUUIDValue.hashCode() ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.notificationGroups.hashCode();
    }

    public String toString() {
        return "UnreadNotifications{agentUUID=" + this.agentUUIDValue + ", notificationGroups=" + this.notificationGroups + '}';
    }
}
