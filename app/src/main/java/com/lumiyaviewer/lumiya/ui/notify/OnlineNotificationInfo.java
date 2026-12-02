package com.lumiyaviewer.lumiya.ui.notify;

import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;
import com.lumiyaviewer.lumiya.compat.PlatformCompat;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.ui.login.LoginActivity;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OnlineNotificationInfo.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u0000 \u00192\u00020\u0001:\u0001\u0019B;\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\u0002\u0010\u000eJ\u0013\u0010\u0013\u001a\u00020\u00032\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u00162\u0006\u0010\u0004\u001a\u00020\u0005J\b\u0010\u0017\u001a\u00020\u0018H\u0016R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/OnlineNotificationInfo;", "", "showNotification", "", "context", "Landroid/content/Context;", "userName", "", "connection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "nameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "currentLocation", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "(ZLandroid/content/Context;Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;)V", "contentText", "hasProgress", "titleText", "visible", "equals", "other", "getNotification", "Landroid/app/Notification;", "hashCode", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OnlineNotificationInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String contentText;
    private final boolean hasProgress;
    private final String titleText;
    private final boolean visible;

    @JvmStatic
    public static final Notification getStartingNotification(Context context, String str) {
        return INSTANCE.getStartingNotification(context, str);
    }

    public OnlineNotificationInfo(boolean showNotification, Context context, String userName, SLGridConnection connection, ChatterNameRetriever nameRetriever, CurrentLocationInfo currentLocation) {
        int template;
        String string;
        ParcelData parcelDataValue;
        String it;
        String it2;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userName, "userName");
        String parcelName = null;
        if (!showNotification || connection == null) {
            this.visible = false;
            this.titleText = null;
            this.contentText = null;
            this.hasProgress = false;
            return;
        }
        if (connection.getConnectionState() == SLGridConnection.ConnectionState.Connected) {
            this.visible = true;
            this.titleText = (nameRetriever == null || (it = nameRetriever.getResolvedName()) == null || (it2 = new StringBuilder().append(userName).append(": ").append(it).toString()) == null) ? userName : it2;
            if (currentLocation != null && (parcelDataValue = currentLocation.getParcelDataValue()) != null) {
                parcelName = parcelDataValue.getName();
            }
            int nearby = currentLocation != null ? currentLocation.getNearbyUsers() : 0;
            if (parcelName != null && !Intrinsics.areEqual(parcelName, "(loading)")) {
                string = context.getString(R.string.grid_status_connected_details, parcelName, Integer.valueOf(nearby));
            } else {
                string = context.getString(R.string.grid_status_connected, userName);
            }
            this.contentText = string;
            this.hasProgress = false;
            return;
        }
        if (connection.getConnectionState() == SLGridConnection.ConnectionState.Connecting) {
            this.visible = true;
            this.titleText = userName;
            if (connection.getIsReconnecting()) {
                template = R.string.grid_status_reconnecting;
            } else {
                template = R.string.grid_status_connecting;
            }
            this.contentText = context.getString(template, userName);
            this.hasProgress = true;
            return;
        }
        this.visible = false;
        this.titleText = null;
        this.contentText = null;
        this.hasProgress = false;
    }

    public final Notification getNotification(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        if (!this.visible) {
            return null;
        }
        NotificationCompat.Builder $this$getNotification_u24lambda_u241 = INSTANCE.createBuilder(context).setContentTitle(this.titleText).setContentText(this.contentText);
        if (this.hasProgress) {
            $this$getNotification_u24lambda_u241.setProgress(0, 0, true);
        }
        return $this$getNotification_u24lambda_u241.build();
    }

    public boolean equals(Object other) {
        return (other instanceof OnlineNotificationInfo) && Intrinsics.areEqual(this.titleText, ((OnlineNotificationInfo) other).titleText) && Intrinsics.areEqual(this.contentText, ((OnlineNotificationInfo) other).contentText) && this.visible == ((OnlineNotificationInfo) other).visible && this.hasProgress == ((OnlineNotificationInfo) other).hasProgress;
    }

    public int hashCode() {
        String str = this.titleText;
        int result = str != null ? str.hashCode() : 0;
        int i = result * 31;
        String str2 = this.contentText;
        int result2 = i + (str2 != null ? str2.hashCode() : 0);
        return (((result2 * 31) + Boolean.hashCode(this.visible)) * 31) + Boolean.hashCode(this.hasProgress);
    }

    /* JADX INFO: compiled from: OnlineNotificationInfo.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002J\u0018\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\nH\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/notify/OnlineNotificationInfo$Companion;", "", "()V", "createBuilder", "Landroidx/core/app/NotificationCompat$Builder;", "context", "Landroid/content/Context;", "getStartingNotification", "Landroid/app/Notification;", "gridName", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Notification getStartingNotification(Context context, String gridName) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(gridName, "gridName");
            Notification notificationBuild = createBuilder(context).setContentTitle(gridName).setContentText(context.getString(R.string.grid_status_connecting, gridName)).setProgress(0, 0, true).build();
            Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
            return notificationBuild;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final NotificationCompat.Builder createBuilder(Context context) {
            NotificationCompat.Builder onlyAlertOnce = new NotificationCompat.Builder(context, NotificationChannels.INSTANCE.getInstance().getChannelName(NotificationChannels.Channel.OnlineStatus)).setSmallIcon(R.drawable.ic_online_notify).setDefaults(0).setOngoing(true).setContentIntent(PlatformCompat.getActivity(context, 0, new Intent(context, (Class<?>) LoginActivity.class), SLMoveEvents.AGENT_CONTROL_AWAY)).setOnlyAlertOnce(true);
            Intrinsics.checkNotNullExpressionValue(onlyAlertOnce, "setOnlyAlertOnce(...)");
            return onlyAlertOnce;
        }
    }
}
