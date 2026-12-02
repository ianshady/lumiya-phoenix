package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.base.Optional;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_UnreadNotificationInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B]\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n\u0012\u0006\u0010\f\u001a\u00020\u0005\u0012\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000b0\n\u0012\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\b0\n\u0012\u0006\u0010\u000f\u001a\u00020\u0010¢\u0006\u0002\u0010\u0011J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0096\u0002J\b\u0010\f\u001a\u00020\u0005H\u0016J\b\u0010\u0016\u001a\u00020\u0005H\u0016J\u000e\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000b0\nH\u0016J\u000e\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nH\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\u000e\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\b0\nH\u0016J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\b\u0010\u0004\u001a\u00020\u0005H\u0016J\u000e\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/AutoValue_UnreadNotificationInfo;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "agentUUID", "Ljava/util/UUID;", "totalUnreadCount", "", "unreadSources", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$UnreadMessageSource;", "mostImportantType", "Lcom/google/common/base/Optional;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "freshMessagesCount", "mostImportantFreshType", "singleFreshSource", "objectPopupInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;", "(Ljava/util/UUID;ILcom/google/common/collect/ImmutableList;Lcom/google/common/base/Optional;ILcom/google/common/base/Optional;Lcom/google/common/base/Optional;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo$ObjectPopupNotification;)V", "equals", "", "other", "", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_UnreadNotificationInfo extends UnreadNotificationInfo {
    private final UUID agentUUID;
    private final int freshMessagesCount;
    private final Optional<NotificationType> mostImportantFreshType;
    private final Optional<NotificationType> mostImportantType;
    private final UnreadNotificationInfo.ObjectPopupNotification objectPopupInfo;
    private final Optional<UnreadNotificationInfo.UnreadMessageSource> singleFreshSource;
    private final int totalUnreadCount;
    private final ImmutableList<UnreadNotificationInfo.UnreadMessageSource> unreadSources;

    public AutoValue_UnreadNotificationInfo(UUID agentUUID, int totalUnreadCount, ImmutableList<UnreadNotificationInfo.UnreadMessageSource> unreadSources, Optional<NotificationType> mostImportantType, int freshMessagesCount, Optional<NotificationType> mostImportantFreshType, Optional<UnreadNotificationInfo.UnreadMessageSource> singleFreshSource, UnreadNotificationInfo.ObjectPopupNotification objectPopupInfo) {
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        Intrinsics.checkNotNullParameter(unreadSources, "unreadSources");
        Intrinsics.checkNotNullParameter(mostImportantType, "mostImportantType");
        Intrinsics.checkNotNullParameter(mostImportantFreshType, "mostImportantFreshType");
        Intrinsics.checkNotNullParameter(singleFreshSource, "singleFreshSource");
        Intrinsics.checkNotNullParameter(objectPopupInfo, "objectPopupInfo");
        this.agentUUID = agentUUID;
        this.totalUnreadCount = totalUnreadCount;
        this.unreadSources = unreadSources;
        this.mostImportantType = mostImportantType;
        this.freshMessagesCount = freshMessagesCount;
        this.mostImportantFreshType = mostImportantFreshType;
        this.singleFreshSource = singleFreshSource;
        this.objectPopupInfo = objectPopupInfo;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    /* JADX INFO: renamed from: agentUUID, reason: from getter */
    public UUID getAgentUUID() {
        return this.agentUUID;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    /* JADX INFO: renamed from: freshMessagesCount, reason: from getter */
    public int getFreshMessagesCount() {
        return this.freshMessagesCount;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    public Optional<NotificationType> mostImportantFreshType() {
        return this.mostImportantFreshType;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    public Optional<NotificationType> mostImportantType() {
        return this.mostImportantType;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    /* JADX INFO: renamed from: objectPopupInfo, reason: from getter */
    public UnreadNotificationInfo.ObjectPopupNotification getObjectPopupInfo() {
        return this.objectPopupInfo;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    public Optional<UnreadNotificationInfo.UnreadMessageSource> singleFreshSource() {
        return this.singleFreshSource;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    /* JADX INFO: renamed from: totalUnreadCount, reason: from getter */
    public int getTotalUnreadCount() {
        return this.totalUnreadCount;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo
    public ImmutableList<UnreadNotificationInfo.UnreadMessageSource> unreadSources() {
        return this.unreadSources;
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof UnreadNotificationInfo) {
            return Intrinsics.areEqual(this.agentUUID, ((UnreadNotificationInfo) other).getAgentUUID()) && this.totalUnreadCount == ((UnreadNotificationInfo) other).getTotalUnreadCount() && Intrinsics.areEqual(this.unreadSources, ((UnreadNotificationInfo) other).unreadSources()) && Intrinsics.areEqual(this.mostImportantType, ((UnreadNotificationInfo) other).mostImportantType()) && this.freshMessagesCount == ((UnreadNotificationInfo) other).getFreshMessagesCount() && Intrinsics.areEqual(this.mostImportantFreshType, ((UnreadNotificationInfo) other).mostImportantFreshType()) && Intrinsics.areEqual(this.singleFreshSource, ((UnreadNotificationInfo) other).singleFreshSource()) && Intrinsics.areEqual(this.objectPopupInfo, ((UnreadNotificationInfo) other).getObjectPopupInfo());
        }
        return false;
    }

    public int hashCode() {
        int result = this.agentUUID.hashCode();
        return (AutoValue_DrawableTextureParams.HASH_SEED * ((((((((((((result * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.totalUnreadCount) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.unreadSources.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.mostImportantType.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.freshMessagesCount) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.mostImportantFreshType.hashCode()) * AutoValue_DrawableTextureParams.HASH_SEED) ^ this.singleFreshSource.hashCode())) ^ this.objectPopupInfo.hashCode();
    }

    public String toString() {
        return "UnreadNotificationInfo{agentUUID=" + this.agentUUID + ", totalUnreadCount=" + this.totalUnreadCount + ", unreadSources=" + this.unreadSources + ", mostImportantType=" + this.mostImportantType + ", freshMessagesCount=" + this.freshMessagesCount + ", mostImportantFreshType=" + this.mostImportantFreshType + ", singleFreshSource=" + this.singleFreshSource + ", objectPopupInfo=" + this.objectPopupInfo + '}';
    }
}
