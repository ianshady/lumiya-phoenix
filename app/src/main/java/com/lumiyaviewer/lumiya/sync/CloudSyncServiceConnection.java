package com.lumiyaviewer.lumiya.sync;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import androidx.core.app.NotificationCompat;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.cloud.common.Bundleable;
import com.lumiyaviewer.lumiya.cloud.common.CloudSyncMessenger;
import com.lumiyaviewer.lumiya.cloud.common.LogMessagesCompleted;
import com.lumiyaviewer.lumiya.cloud.common.LogMessagesFlushed;
import com.lumiyaviewer.lumiya.cloud.common.LogSyncStart;
import com.lumiyaviewer.lumiya.cloud.common.LogSyncStatus;
import com.lumiyaviewer.lumiya.cloud.common.MessageType;
import com.lumiyaviewer.lumiya.compat.PlatformCompat;
import com.lumiyaviewer.lumiya.licensing.LicenseChecker;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CloudSyncServiceConnection.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000\u0085\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003*\u0001\b\u0018\u0000 /2\u00020\u0001:\u0001/B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0011\u001a\u00020\u0012J\u000e\u0010\u0013\u001a\u00020\u00122\u0006\u0010\u0014\u001a\u00020\u0015J\u000e\u0010\u0016\u001a\u00020\u00122\u0006\u0010\u0017\u001a\u00020\u0018J\u000e\u0010\u0019\u001a\u00020\u00122\u0006\u0010\u001a\u001a\u00020\u001bJ\u0018\u0010\u001c\u001a\u00020\u00122\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0016J\u0010\u0010!\u001a\u00020\u00122\u0006\u0010\u001d\u001a\u00020\u001eH\u0016J\u0016\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'J\u001e\u0010(\u001a\u00020\u00122\u0006\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020*2\u0006\u0010,\u001a\u00020-J\u0006\u0010.\u001a\u00020\u0012R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\tR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00060"}, d2 = {"Lcom/lumiyaviewer/lumiya/sync/CloudSyncServiceConnection;", "Landroid/content/ServiceConnection;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "fromPluginHandler", "com/lumiyaviewer/lumiya/sync/CloudSyncServiceConnection$fromPluginHandler$1", "Lcom/lumiyaviewer/lumiya/sync/CloudSyncServiceConnection$fromPluginHandler$1;", "fromPluginMessenger", "Landroid/os/Messenger;", "mainThreadHandler", "Landroid/os/Handler;", "syncingStarted", "Ljava/util/concurrent/atomic/AtomicBoolean;", "toPluginMessenger", "disconnect", "", "onLogMessagesCompleted", "logMessagesCompleted", "Lcom/lumiyaviewer/lumiya/cloud/common/LogMessagesCompleted;", "onLogMessagesFlushed", "logMessagesFlushed", "Lcom/lumiyaviewer/lumiya/cloud/common/LogMessagesFlushed;", "onLogSyncStatus", "logSyncStatus", "Lcom/lumiyaviewer/lumiya/cloud/common/LogSyncStatus;", "onServiceConnected", "componentName", "Landroid/content/ComponentName;", "iBinder", "Landroid/os/IBinder;", "onServiceDisconnected", "sendMessage", "", "messageType", "Lcom/lumiyaviewer/lumiya/cloud/common/MessageType;", "bundleable", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "showSyncingError", "title", "", "message", "intent", "Landroid/content/Intent;", "stopSyncing", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CloudSyncServiceConnection implements ServiceConnection {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int REQUIRED_PLUGIN_VERSION = 1;
    private final Context context;
    private final Handler fromPluginHandler;
    private final Messenger fromPluginMessenger;
    private final Handler mainThreadHandler;
    private final AtomicBoolean syncingStarted;
    private Messenger toPluginMessenger;
    private final UserManager userManager;

    /* JADX INFO: compiled from: CloudSyncServiceConnection.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[LogSyncStatus.Status.values().length];
            try {
                iArr[LogSyncStatus.Status.AppVersionRejected.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[LogSyncStatus.Status.GoogleDriveError.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[LogSyncStatus.Status.Ready.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static final boolean checkPluginInstalled(Context context) {
        return INSTANCE.checkPluginInstalled(context);
    }

    /* JADX WARN: Type inference failed for: r1v2, types: [com.lumiyaviewer.lumiya.sync.CloudSyncServiceConnection$fromPluginHandler$1] */
    public CloudSyncServiceConnection(Context context, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.context = context;
        this.userManager = userManager;
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
        this.syncingStarted = new AtomicBoolean(false);
        final Looper mainLooper = Looper.getMainLooper();
        this.fromPluginHandler = new Handler(mainLooper) { // from class: com.lumiyaviewer.lumiya.sync.CloudSyncServiceConnection$fromPluginHandler$1

            /* JADX INFO: compiled from: CloudSyncServiceConnection.kt */
            @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
            public /* synthetic */ class WhenMappings {
                public static final /* synthetic */ int[] $EnumSwitchMapping$0;

                static {
                    int[] iArr = new int[MessageType.values().length];
                    try {
                        iArr[MessageType.LogMessagesCompleted.ordinal()] = 1;
                    } catch (NoSuchFieldError e) {
                    }
                    try {
                        iArr[MessageType.LogMessagesFlushed.ordinal()] = 2;
                    } catch (NoSuchFieldError e2) {
                    }
                    try {
                        iArr[MessageType.LogSyncStatus.ordinal()] = 3;
                    } catch (NoSuchFieldError e3) {
                    }
                    $EnumSwitchMapping$0 = iArr;
                }
            }

            @Override // android.os.Handler
            public void handleMessage(Message message) {
                Intrinsics.checkNotNullParameter(message, "message");
                if (message.what == 100 && (message.obj instanceof Bundle)) {
                    Object obj = message.obj;
                    Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type android.os.Bundle");
                    Bundle bundle = (Bundle) obj;
                    if (bundle.containsKey("message") && bundle.containsKey("messageType")) {
                        try {
                            String string = bundle.getString("messageType");
                            Intrinsics.checkNotNull(string);
                            switch (WhenMappings.$EnumSwitchMapping$0[MessageType.valueOf(string).ordinal()]) {
                                case 1:
                                    CloudSyncServiceConnection cloudSyncServiceConnection = CloudSyncServiceConnection.this;
                                    Bundle bundle2 = bundle.getBundle("message");
                                    Intrinsics.checkNotNull(bundle2);
                                    cloudSyncServiceConnection.onLogMessagesCompleted(new LogMessagesCompleted(bundle2));
                                    break;
                                case 2:
                                    CloudSyncServiceConnection cloudSyncServiceConnection2 = CloudSyncServiceConnection.this;
                                    Bundle bundle3 = bundle.getBundle("message");
                                    Intrinsics.checkNotNull(bundle3);
                                    cloudSyncServiceConnection2.onLogMessagesFlushed(new LogMessagesFlushed(bundle3));
                                    break;
                                case 3:
                                    CloudSyncServiceConnection cloudSyncServiceConnection3 = CloudSyncServiceConnection.this;
                                    Bundle bundle4 = bundle.getBundle("message");
                                    Intrinsics.checkNotNull(bundle4);
                                    cloudSyncServiceConnection3.onLogSyncStatus(new LogSyncStatus(bundle4));
                                    break;
                            }
                        } catch (Exception e) {
                            Debug.Warning(e);
                        }
                    }
                }
            }
        };
        this.fromPluginMessenger = new Messenger(this.fromPluginHandler);
    }

    public final void onLogMessagesCompleted(LogMessagesCompleted logMessagesCompleted) {
        Intrinsics.checkNotNullParameter(logMessagesCompleted, "logMessagesCompleted");
        Debug.Printf("LumiyaCloud: written messages until %d for agent %s", Long.valueOf(logMessagesCompleted.lastWrittenMessageID), logMessagesCompleted.agentUUID);
        if (Intrinsics.areEqual(this.userManager.getUserID(), logMessagesCompleted.agentUUID)) {
            this.userManager.getSyncManager().onMessagesWritten(logMessagesCompleted.lastWrittenMessageID);
        }
    }

    public final void onLogMessagesFlushed(LogMessagesFlushed logMessagesFlushed) {
        Intrinsics.checkNotNullParameter(logMessagesFlushed, "logMessagesFlushed");
        Debug.Printf("LumiyaCloud: flushed some messages for agent %s", logMessagesFlushed.agentUUID);
        if (Intrinsics.areEqual(this.userManager.getUserID(), logMessagesFlushed.agentUUID)) {
            this.userManager.getSyncManager().onMessagesFlushed(logMessagesFlushed.messageIDs);
        }
    }

    public final void onLogSyncStatus(LogSyncStatus logSyncStatus) {
        String string;
        Intrinsics.checkNotNullParameter(logSyncStatus, "logSyncStatus");
        Debug.Printf("LumiyaCloud: got logSyncStatus %s, plugin version %d", logSyncStatus.status, Integer.valueOf(logSyncStatus.pluginVersionCode));
        if (this.toPluginMessenger != null) {
            switch (WhenMappings.$EnumSwitchMapping$0[logSyncStatus.status.ordinal()]) {
                case 1:
                    Intent intent = new Intent("android.intent.action.VIEW");
                    intent.setData(Uri.parse(LicenseChecker.APP_STORE_URL));
                    String string2 = this.context.getString(R.string.cloud_sync_app_outdated);
                    Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                    String string3 = this.context.getString(R.string.cloud_sync_app_outdated_long);
                    Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
                    showSyncingError(string2, string3, intent);
                    break;
                case 2:
                    Intent intent2 = new Intent("android.intent.action.VIEW");
                    intent2.setData(Uri.parse("https://drive.google.com/"));
                    String string4 = this.context.getString(R.string.cloud_sync_drive_error);
                    Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
                    if (Strings.isNullOrEmpty(logSyncStatus.errorMessage)) {
                        string = this.context.getString(R.string.cloud_sync_drive_error_long);
                    } else {
                        string = this.context.getString(R.string.cloud_sync_drive_error_message, logSyncStatus.errorMessage);
                    }
                    Intrinsics.checkNotNull(string);
                    showSyncingError(string4, string, intent2);
                    break;
                case 3:
                    if (logSyncStatus.pluginVersionCode < 1) {
                        Intent intent3 = new Intent("android.intent.action.VIEW");
                        intent3.setData(Uri.parse(LicenseChecker.CLOUD_PLUGIN_URL));
                        String string5 = this.context.getString(R.string.cloud_sync_plugin_outdated);
                        Intrinsics.checkNotNullExpressionValue(string5, "getString(...)");
                        String string6 = this.context.getString(R.string.cloud_sync_plugin_outdated_long);
                        Intrinsics.checkNotNullExpressionValue(string6, "getString(...)");
                        showSyncingError(string5, string6, intent3);
                    } else {
                        this.syncingStarted.set(true);
                        this.userManager.getSyncManager().startSyncing(this);
                    }
                    break;
            }
        }
    }

    public final void disconnect() {
        this.mainThreadHandler.post(new Runnable() { // from class: com.lumiyaviewer.lumiya.sync.CloudSyncServiceConnection$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                CloudSyncServiceConnection.disconnect$lambda$0(CloudSyncServiceConnection.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void disconnect$lambda$0(CloudSyncServiceConnection this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Debug.Printf("LumiyaCloud: disconnecting from sync service", new Object[0]);
        this$0.context.unbindService(this$0);
    }

    @Override // android.content.ServiceConnection
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        Intrinsics.checkNotNullParameter(componentName, "componentName");
        Intrinsics.checkNotNullParameter(iBinder, "iBinder");
        Debug.Printf("LumiyaCloud: service connected", new Object[0]);
        this.toPluginMessenger = new Messenger(iBinder);
        try {
            sendMessage(MessageType.LogSyncStart, new LogSyncStart(this.context.getPackageManager().getPackageInfo(this.context.getPackageName(), 0).versionCode, this.userManager.getUserID()));
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceDisconnected(ComponentName componentName) {
        Intrinsics.checkNotNullParameter(componentName, "componentName");
        Debug.Printf("LumiyaCloud: service disconnected", new Object[0]);
    }

    public final boolean sendMessage(MessageType messageType, Bundleable bundleable) {
        Intrinsics.checkNotNullParameter(messageType, "messageType");
        Intrinsics.checkNotNullParameter(bundleable, "bundleable");
        Messenger messenger = this.toPluginMessenger;
        if (messenger == null) {
            return false;
        }
        return CloudSyncMessenger.sendMessage(messenger, messageType, bundleable, this.fromPluginMessenger);
    }

    public final void showSyncingError(String title, String message, Intent intent) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(message, "message");
        Intrinsics.checkNotNullParameter(intent, "intent");
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this.context);
        builder.setSmallIcon(R.drawable.ic_cloud_sync_notify).setContentTitle(title).setContentText(message).setDefaults(0).setOngoing(false).setAutoCancel(true).setContentIntent(PlatformCompat.getActivity(this.context, 0, intent, SLMoveEvents.AGENT_CONTROL_AWAY)).setOnlyAlertOnce(true);
        Object systemService = this.context.getSystemService("notification");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
        ((NotificationManager) systemService).notify(R.id.google_drive_problem_notify, builder.build());
    }

    public final void stopSyncing() {
        if (!this.syncingStarted.getAndSet(false)) {
            disconnect();
        } else if (this.toPluginMessenger != null) {
            this.userManager.getSyncManager().stopSyncing();
        }
    }

    /* JADX INFO: compiled from: CloudSyncServiceConnection.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/sync/CloudSyncServiceConnection$Companion;", "", "()V", "REQUIRED_PLUGIN_VERSION", "", "checkPluginInstalled", "", "context", "Landroid/content/Context;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final boolean checkPluginInstalled(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.lumiyaviewer.lumiya.cloud", "com.lumiyaviewer.lumiya.cloud.DriveSyncService"));
            List<ResolveInfo> listQueryIntentServices = context.getPackageManager().queryIntentServices(intent, 0);
            Intrinsics.checkNotNullExpressionValue(listQueryIntentServices, "queryIntentServices(...)");
            return listQueryIntentServices.size() > 0;
        }
    }
}
