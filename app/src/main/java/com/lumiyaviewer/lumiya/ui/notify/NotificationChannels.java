package com.lumiyaviewer.lumiya.ui.notify;

import android.content.Context;
import androidx.fragment.app.Fragment;
import com.google.common.collect.ImmutableSet;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NotificationChannels.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00182\u00020\u0001:\u0003\u0017\u0018\u0019B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\bH\u0016J\u0016\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\n0\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u001a\u0010\u0012\u001a\u0004\u0018\u00010\f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\r\u001a\u00020\bH\u0016J\"\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\u00112\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\u0006\u0010\r\u001a\u00020\bH\u0016J\b\u0010\u0016\u001a\u00020\u0006H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels;", "", "()V", "channelManager", "Lcom/lumiyaviewer/lumiya/ui/notify/OreoNotificationChannelManager;", "areNotificationsSystemControlled", "", "getChannelByType", "Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels$Channel;", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "getChannelName", "", "channel", "getEnabledTypes", "Lcom/google/common/collect/ImmutableSet;", "context", "Landroid/content/Context;", "getNotificationSummary", "showSystemNotificationSettings", "fragment", "Landroidx/fragment/app/Fragment;", "useNotificationGroups", "Channel", "Companion", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NotificationChannels {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String MESSAGE_NOTIFICATION_GROUP = "messageNotifications";
    private final OreoNotificationChannelManager channelManager;

    /* JADX INFO: compiled from: NotificationChannels.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[NotificationType.values().length];
            try {
                iArr[NotificationType.Group.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[NotificationType.LocalChat.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[NotificationType.Private.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public /* synthetic */ NotificationChannels(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final NotificationChannels getInstance() {
        return INSTANCE.getInstance();
    }

    private NotificationChannels() {
        this.channelManager = new OreoNotificationChannelManager();
    }

    /* JADX INFO: compiled from: NotificationChannels.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0010\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B1\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\u0006\u0010\t\u001a\u00020\u0005¢\u0006\u0002\u0010\nR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000eR\u0013\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels$Channel;", "", "channelId", "", "nameStringId", "", "descriptionStringId", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "notificationId", "(Ljava/lang/String;ILjava/lang/String;IILcom/lumiyaviewer/lumiya/ui/settings/NotificationType;I)V", "getChannelId", "()Ljava/lang/String;", "getDescriptionStringId", "()I", "getNameStringId", "getNotificationId", "getNotificationType", "()Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "OnlineStatus", "MediaPlayback", "Local", "Group", "IM", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Channel {
        OnlineStatus("onlineStatus", R.string.notify_online_status_name, R.string.notify_online_status_desc, null, R.id.online_notify_id),
        MediaPlayback("mediaPlayback", R.string.notify_media_playback_name, R.string.notify_media_playback_desc, null, R.id.media_notify_id),
        Local("localChat", R.string.notify_local_chat_name, R.string.notify_local_chat_desc, NotificationType.LocalChat, R.id.unread_notify_local_id),
        Group("groupChat", R.string.notify_group_chat_name, R.string.notify_group_chat_desc, NotificationType.Group, R.id.unread_notify_group_id),
        IM("privateIM", R.string.notify_im_name, R.string.notify_im_desc, NotificationType.Private, R.id.unread_notify_im_id);

        private final String channelId;
        private final int descriptionStringId;
        private final int nameStringId;
        private final int notificationId;
        private final NotificationType notificationType;
        private static final /* synthetic */ Channel[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<Channel> getEntries() {
            return $ENTRIES;
        }

        Channel(String channelId, int nameStringId, int descriptionStringId, NotificationType notificationType, int notificationId) {
            this.channelId = channelId;
            this.nameStringId = nameStringId;
            this.descriptionStringId = descriptionStringId;
            this.notificationType = notificationType;
            this.notificationId = notificationId;
        }

        public final String getChannelId() {
            return this.channelId;
        }

        public final int getNameStringId() {
            return this.nameStringId;
        }

        public final int getDescriptionStringId() {
            return this.descriptionStringId;
        }

        public final NotificationType getNotificationType() {
            return this.notificationType;
        }

        public final int getNotificationId() {
            return this.notificationId;
        }
    }

    /* JADX INFO: compiled from: NotificationChannels.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels;", "getInstance", "()Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final NotificationChannels Instance = new NotificationChannels(null);

        private InstanceHolder() {
        }

        public final NotificationChannels getInstance() {
            return Instance;
        }
    }

    /* JADX INFO: compiled from: NotificationChannels.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels$Companion;", "", "()V", "MESSAGE_NOTIFICATION_GROUP", "", "getInstance", "Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final NotificationChannels getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }
    }

    public boolean areNotificationsSystemControlled() {
        return this.channelManager.areNotificationsSystemControlled();
    }

    public Channel getChannelByType(NotificationType notificationType) {
        Intrinsics.checkNotNullParameter(notificationType, "notificationType");
        switch (WhenMappings.$EnumSwitchMapping$0[notificationType.ordinal()]) {
            case 1:
                return Channel.Group;
            case 2:
                return Channel.Local;
            case 3:
                return Channel.IM;
            default:
                return null;
        }
    }

    public String getChannelName(Channel channel) {
        Intrinsics.checkNotNullParameter(channel, "channel");
        return this.channelManager.getNotificationChannelName(channel);
    }

    public ImmutableSet<NotificationType> getEnabledTypes(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return this.channelManager.getEnabledTypes(context);
    }

    public String getNotificationSummary(Context context, Channel channel) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(channel, "channel");
        return this.channelManager.getNotificationSummary(context, channel);
    }

    public boolean showSystemNotificationSettings(Context context, Fragment fragment, Channel channel) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(channel, "channel");
        return this.channelManager.showSystemNotificationSettings(context, fragment, channel);
    }

    public boolean useNotificationGroups() {
        return this.channelManager.useNotificationGroups();
    }
}
