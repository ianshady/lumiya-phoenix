package com.lumiyaviewer.lumiya.ui.notify;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import androidx.fragment.app.Fragment;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.media.NotificationSounds;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import java.util.EnumMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OreoNotificationChannelManager.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u001bB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0016J\u0016\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0005H\u0016J\u001a\u0010\u0016\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0015\u001a\u00020\u0005H\u0016J\"\u0010\u0017\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u00122\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u0015\u001a\u00020\u0005H\u0016J\b\u0010\u001a\u001a\u00020\rH\u0016R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/OreoNotificationChannelManager;", "", "()V", "channelSettings", "Lcom/google/common/collect/ImmutableMap;", "Lcom/lumiyaviewer/lumiya/ui/notify/NotificationChannels$Channel;", "Lcom/lumiyaviewer/lumiya/ui/notify/OreoNotificationChannelManager$NotificationChannelSettings;", "channels", "", "Landroid/app/NotificationChannel;", "lock", "Ljava/lang/Object;", "areNotificationsSystemControlled", "", "getEnabledTypes", "Lcom/google/common/collect/ImmutableSet;", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "context", "Landroid/content/Context;", "getNotificationChannelName", "", "channel", "getNotificationSummary", "showSystemNotificationSettings", "fragment", "Landroidx/fragment/app/Fragment;", "useNotificationGroups", "NotificationChannelSettings", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class OreoNotificationChannelManager {
    private final ImmutableMap<NotificationChannels.Channel, NotificationChannelSettings> channelSettings;
    private final Object lock = new Object();
    private final Map<NotificationChannels.Channel, NotificationChannel> channels = new EnumMap(NotificationChannels.Channel.class);

    public OreoNotificationChannelManager() {
        ImmutableMap<NotificationChannels.Channel, NotificationChannelSettings> immutableMapOf = ImmutableMap.of(NotificationChannels.Channel.OnlineStatus, new NotificationChannelSettings(2, false, null), NotificationChannels.Channel.Local, new NotificationChannelSettings(3, true, NotificationType.LocalChat), NotificationChannels.Channel.Group, new NotificationChannelSettings(3, true, NotificationType.Group), NotificationChannels.Channel.IM, new NotificationChannelSettings(4, true, NotificationType.Private), NotificationChannels.Channel.MediaPlayback, new NotificationChannelSettings(2, false, null));
        Intrinsics.checkNotNullExpressionValue(immutableMapOf, "of(...)");
        this.channelSettings = immutableMapOf;
    }

    /* JADX INFO: compiled from: OreoNotificationChannelManager.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0002\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/OreoNotificationChannelManager$NotificationChannelSettings;", "", "importance", "", "showBadge", "", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "(IZLcom/lumiyaviewer/lumiya/ui/settings/NotificationType;)V", "getImportance", "()I", "getNotificationType", "()Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "getShowBadge", "()Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class NotificationChannelSettings {
        private final int importance;
        private final NotificationType notificationType;
        private final boolean showBadge;

        public NotificationChannelSettings(int importance, boolean showBadge, NotificationType notificationType) {
            this.importance = importance;
            this.showBadge = showBadge;
            this.notificationType = notificationType;
        }

        public final int getImportance() {
            return this.importance;
        }

        public final boolean getShowBadge() {
            return this.showBadge;
        }

        public final NotificationType getNotificationType() {
            return this.notificationType;
        }
    }

    public boolean areNotificationsSystemControlled() {
        return true;
    }

    public ImmutableSet<NotificationType> getEnabledTypes(Context context) {
        NotificationChannel notificationChannel;
        Intrinsics.checkNotNullParameter(context, "context");
        NotificationChannels notificationChannels = NotificationChannels.INSTANCE.getInstance();
        Object systemService = context.getSystemService("notification");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
        NotificationManager notificationManager = (NotificationManager) systemService;
        ImmutableSet.Builder builder = ImmutableSet.builder();
        UnmodifiableIterator<NotificationType> it = NotificationType.VALUES.iterator();
        while (it.hasNext()) {
            NotificationType notificationType = it.next();
            Intrinsics.checkNotNull(notificationType);
            NotificationChannels.Channel channel = notificationChannels.getChannelByType(notificationType);
            if (channel != null && (notificationChannel = notificationManager.getNotificationChannel(getNotificationChannelName(channel))) != null && notificationChannel.getImportance() > 0) {
                builder.add(notificationType);
            }
        }
        ImmutableSet<NotificationType> immutableSetBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableSetBuild, "build(...)");
        return immutableSetBuild;
    }

    public String getNotificationChannelName(NotificationChannels.Channel channel) {
        String channelId;
        Intrinsics.checkNotNullParameter(channel, "channel");
        synchronized (this.lock) {
            NotificationChannel notificationChannel = this.channels.get(channel);
            if (notificationChannel != null) {
                String id = notificationChannel.getId();
                Intrinsics.checkNotNullExpressionValue(id, "getId(...)");
                channelId = id;
            } else {
                Context context = LumiyaApp.INSTANCE.getContext();
                Object systemService = context.getSystemService("notification");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
                NotificationManager notificationManager = (NotificationManager) systemService;
                NotificationChannelSettings notificationChannelSettings = this.channelSettings.get(channel);
                Intrinsics.checkNotNull(notificationChannelSettings);
                NotificationChannelSettings notificationChannelSettings2 = notificationChannelSettings;
                NotificationChannel notificationChannel2 = new NotificationChannel(channel.getChannelId(), context.getString(channel.getNameStringId()), notificationChannelSettings2.getImportance());
                notificationChannel2.setDescription(context.getString(channel.getDescriptionStringId()));
                if (notificationChannelSettings2.getNotificationType() != null) {
                    AudioAttributes.Builder audioBuilder = new AudioAttributes.Builder();
                    audioBuilder.setContentType(4);
                    audioBuilder.setUsage(5);
                    NotificationSounds sound = NotificationSounds.defaultSounds.get(notificationChannelSettings2.getNotificationType());
                    notificationChannel2.setSound(sound != null ? sound.getUri() : null, audioBuilder.build());
                }
                notificationChannel2.setShowBadge(notificationChannelSettings2.getShowBadge());
                Debug.Printf("Notifications: Creating new notification channel with id '%s'", channel.getChannelId());
                notificationManager.createNotificationChannel(notificationChannel2);
                this.channels.put(channel, notificationChannel2);
                channelId = channel.getChannelId();
            }
            Unit unit = Unit.INSTANCE;
        }
        return channelId;
    }

    public String getNotificationSummary(Context context, NotificationChannels.Channel channel) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(channel, "channel");
        Object systemService = context.getSystemService("notification");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
        NotificationManager notificationManager = (NotificationManager) systemService;
        NotificationChannel notificationChannel = notificationManager.getNotificationChannel(getNotificationChannelName(channel));
        if (notificationChannel == null) {
            return null;
        }
        switch (notificationChannel.getImportance()) {
            case 0:
                return context.getString(R.string.notification_summary_importance_disabled);
            case 1:
                return context.getString(R.string.notification_summary_importance_min);
            case 2:
                return context.getString(R.string.notification_summary_importance_low);
            case 3:
            default:
                return context.getString(R.string.notification_summary_importance_default);
            case 4:
            case 5:
                return context.getString(R.string.notification_summary_importance_high);
        }
    }

    public boolean showSystemNotificationSettings(Context context, Fragment fragment, NotificationChannels.Channel channel) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(channel, "channel");
        Intent intent = new Intent("android.settings.CHANNEL_NOTIFICATION_SETTINGS");
        intent.putExtra("android.provider.extra.CHANNEL_ID", getNotificationChannelName(channel));
        intent.putExtra("android.provider.extra.APP_PACKAGE", context.getPackageName());
        if (fragment != null) {
            fragment.startActivityForResult(intent, 11);
            return true;
        }
        context.startActivity(intent);
        return true;
    }

    public boolean useNotificationGroups() {
        return true;
    }
}
