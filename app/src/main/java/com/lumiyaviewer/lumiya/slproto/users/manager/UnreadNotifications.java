package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UnreadNotifications.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 \r2\u00020\u0001:\u0001\rB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\u0014\u0010\u0005\u001a\u00020\u00002\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007J\u0006\u0010\t\u001a\u00020\nJ\u0014\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\n0\fH&¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotifications;", "", "()V", "agentUUID", "Ljava/util/UUID;", "filter", "immutableSet", "Lcom/google/common/collect/ImmutableSet;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "merge", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "notificationGroups", "Lcom/google/common/collect/ImmutableMap;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class UnreadNotifications {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    /* JADX INFO: renamed from: agentUUID */
    public abstract UUID getAgentUUIDValue();

    public abstract ImmutableMap<NotificationType, UnreadNotificationInfo> notificationGroups();

    public final UnreadNotifications filter(ImmutableSet<NotificationType> immutableSet) {
        Intrinsics.checkNotNullParameter(immutableSet, "immutableSet");
        Set setKeySet = notificationGroups().keySet();
        Intrinsics.checkNotNullExpressionValue(setKeySet, "<get-keys>(...)");
        if (immutableSet.containsAll(setKeySet)) {
            return this;
        }
        ImmutableMap.Builder builder = ImmutableMap.builder();
        UnmodifiableIterator it = ((ImmutableSet) notificationGroups().entrySet()).iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            if (immutableSet.contains(entry.getKey())) {
                builder.put(entry.getKey(), entry.getValue());
            }
        }
        Companion companion = INSTANCE;
        UUID agentUUIDValue = getAgentUUIDValue();
        ImmutableMap<NotificationType, UnreadNotificationInfo> immutableMapBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        return companion.create(agentUUIDValue, immutableMapBuild);
    }

    public final UnreadNotificationInfo merge() {
        UnreadNotificationInfo.ObjectPopupNotification objectPopupNotificationCreate;
        ImmutableMap<NotificationType, UnreadNotificationInfo> immutableMapNotificationGroups = notificationGroups();
        if (immutableMapNotificationGroups.isEmpty()) {
            return UnreadNotificationInfo.INSTANCE.create(getAgentUUIDValue(), 0, null, null, 0, null, null, UnreadNotificationInfo.ObjectPopupNotification.INSTANCE.create(0, 0, null));
        }
        if (immutableMapNotificationGroups.size() == 1) {
            Object value = ((Map.Entry) ((ImmutableSet) immutableMapNotificationGroups.entrySet()).iterator().next()).getValue();
            Intrinsics.checkNotNullExpressionValue(value, "<get-value>(...)");
            return (UnreadNotificationInfo) value;
        }
        int totalUnread = 0;
        int freshCount = 0;
        NotificationType mostImportantType = null;
        NotificationType mostImportantFreshType = null;
        UnreadNotificationInfo.UnreadMessageSource singleFreshSource = null;
        boolean seenFreshSource = false;
        UnreadNotificationInfo.ObjectPopupNotification objectPopupNotification = null;
        ImmutableList.Builder builder = null;
        UnmodifiableIterator<NotificationType> it = NotificationType.VALUES_BY_DESCENDING_PRIORITY.iterator();
        while (it.hasNext()) {
            NotificationType notificationType = it.next();
            UnreadNotificationInfo unreadNotificationInfo = immutableMapNotificationGroups.get(notificationType);
            if (unreadNotificationInfo != null) {
                totalUnread += unreadNotificationInfo.getTotalUnreadCount();
                if (!unreadNotificationInfo.unreadSources().isEmpty()) {
                    if (builder == null) {
                        builder = ImmutableList.builder();
                    }
                    Intrinsics.checkNotNull(builder);
                    builder.addAll((Iterable) unreadNotificationInfo.unreadSources());
                }
                NotificationType infoMostImportant = unreadNotificationInfo.mostImportantType().orNull();
                if (infoMostImportant != null && (mostImportantType == null || infoMostImportant.compareTo(mostImportantType) > 0)) {
                    mostImportantType = infoMostImportant;
                }
                NotificationType infoMostImportantFresh = unreadNotificationInfo.mostImportantFreshType().orNull();
                if (infoMostImportantFresh != null && (mostImportantFreshType == null || infoMostImportantFresh.compareTo(mostImportantFreshType) > 0)) {
                    mostImportantFreshType = infoMostImportantFresh;
                }
                freshCount += unreadNotificationInfo.getFreshMessagesCount();
                UnreadNotificationInfo.UnreadMessageSource infoSingleFresh = unreadNotificationInfo.singleFreshSource().orNull();
                if (infoSingleFresh != null) {
                    if (singleFreshSource != null || seenFreshSource) {
                        infoSingleFresh = null;
                    }
                    seenFreshSource = true;
                } else {
                    infoSingleFresh = singleFreshSource;
                }
                singleFreshSource = infoSingleFresh;
                UnreadNotificationInfo.ObjectPopupNotification objectPopupInfo = unreadNotificationInfo.getObjectPopupInfo();
                if (!objectPopupInfo.isEmpty()) {
                    objectPopupNotification = objectPopupInfo;
                }
            }
        }
        UnreadNotificationInfo.Companion companion = UnreadNotificationInfo.INSTANCE;
        UUID agentUUIDValue = getAgentUUIDValue();
        ImmutableList immutableListBuild = builder != null ? builder.build() : null;
        if (objectPopupNotification != null) {
            objectPopupNotificationCreate = objectPopupNotification;
        } else {
            objectPopupNotificationCreate = UnreadNotificationInfo.ObjectPopupNotification.INSTANCE.create(0, 0, null);
        }
        return companion.create(agentUUIDValue, totalUnread, immutableListBuild, mostImportantType, freshCount, mostImportantFreshType, singleFreshSource, objectPopupNotificationCreate);
    }

    /* JADX INFO: compiled from: UnreadNotifications.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\b¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotifications$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotifications;", "uuid", "Ljava/util/UUID;", "immutableMap", "Lcom/google/common/collect/ImmutableMap;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final UnreadNotifications create(UUID uuid, ImmutableMap<NotificationType, UnreadNotificationInfo> immutableMap) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(immutableMap, "immutableMap");
            return new AutoValue_UnreadNotifications(uuid, immutableMap);
        }
    }
}
