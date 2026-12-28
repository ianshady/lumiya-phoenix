package com.lumiyaviewer.lumiya;

import kotlin.text.KtTextDefaults;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;
import com.google.common.base.Strings;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.compat.PlatformCompat;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.licensing.LicenseChecker;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthParams;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLConnectionStateChangedEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLDisconnectEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLLoginResultEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotifications;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.sync.CloudSyncServiceConnection;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ConnectedActivity;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import com.lumiyaviewer.lumiya.ui.notify.NotificationChannels;
import com.lumiyaviewer.lumiya.ui.notify.OnlineNotificationInfo;
import com.lumiyaviewer.lumiya.ui.settings.NotificationSettings;
import com.lumiyaviewer.lumiya.ui.settings.NotificationType;
import com.lumiyaviewer.lumiya.utils.LEDAction;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceChannelStatus;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceLoginInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClientListener;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GridConnectionService.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\u0091\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0010#\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0010*\u0003\u0005\u001a-\u0018\u0000 \u0082\u00012\u00020\u00012\u00020\u0002:\u0004\u0082\u0001\u0083\u0001B\u0005¢\u0006\u0002\u0010\u0003J\u000e\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020>J\u0010\u0010?\u001a\u00020<2\b\b\u0002\u0010@\u001a\u00020AJ\u0018\u0010B\u001a\u00020<2\u0006\u0010C\u001a\u00020D2\u0006\u0010E\u001a\u00020\rH\u0002J\u000e\u0010F\u001a\u00020<2\u0006\u0010G\u001a\u00020\bJ\b\u0010H\u001a\u0004\u0018\u00010\u0011J\b\u0010I\u001a\u0004\u0018\u000107J\u0010\u0010J\u001a\u00020<2\u0006\u0010K\u001a\u00020LH\u0007J\u0010\u0010M\u001a\u00020<2\u0006\u0010N\u001a\u00020OH\u0007J\u0010\u0010P\u001a\u00020<2\u0006\u0010N\u001a\u00020QH\u0007J\u0018\u0010R\u001a\u00020<2\u0006\u0010S\u001a\u00020T2\u0006\u0010U\u001a\u00020\u0011H\u0002J\u0012\u0010V\u001a\u00020<2\b\u0010W\u001a\u0004\u0018\u00010XH\u0002J\u0010\u0010Y\u001a\u00020<2\u0006\u0010Z\u001a\u000201H\u0002J\u0010\u0010[\u001a\u00020\u001d2\u0006\u0010W\u001a\u00020XH\u0016J\b\u0010\\\u001a\u00020<H\u0016J\u000e\u0010]\u001a\u00020<2\u0006\u0010\u0012\u001a\u00020\u0015J\b\u0010^\u001a\u00020<H\u0016J\u0010\u0010_\u001a\u00020<2\u0006\u0010N\u001a\u00020`H\u0007J\u001a\u0010a\u001a\u00020<2\u0006\u0010b\u001a\u00020*2\b\u0010c\u001a\u0004\u0018\u00010dH\u0016J\"\u0010e\u001a\u0002012\b\u0010W\u001a\u0004\u0018\u00010X2\u0006\u0010f\u001a\u0002012\u0006\u0010g\u001a\u000201H\u0016J\u0010\u0010h\u001a\u00020\b2\u0006\u0010W\u001a\u00020XH\u0016J\u000e\u0010i\u001a\u00020<2\u0006\u0010j\u001a\u000205J\u000e\u0010k\u001a\u00020<2\u0006\u0010l\u001a\u00020mJ\u0010\u0010n\u001a\u00020<2\u0006\u0010b\u001a\u00020*H\u0002J\b\u0010o\u001a\u00020<H\u0002J\b\u0010p\u001a\u00020<H\u0002J\u0010\u0010q\u001a\u00020<2\u0006\u0010j\u001a\u000205H\u0002J>\u0010r\u001a\u00020<2\b\u0010s\u001a\u0004\u0018\u00010t2\u0006\u0010Z\u001a\u0002012\u0006\u0010u\u001a\u00020d2\b\u0010v\u001a\u0004\u0018\u00010d2\u0006\u0010w\u001a\u00020\b2\b\u0010x\u001a\u0004\u0018\u00010dH\u0002J\u000e\u0010y\u001a\u00020<2\u0006\u0010E\u001a\u00020\rJ\u0016\u0010z\u001a\u00020<2\u0006\u0010C\u001a\u00020D2\u0006\u0010E\u001a\u00020\rJ\b\u0010{\u001a\u00020<H\u0002J\u0006\u0010|\u001a\u00020<J\u000e\u0010}\u001a\u00020<2\u0006\u0010=\u001a\u00020>J\b\u0010~\u001a\u00020<H\u0002J\u0006\u0010\u007f\u001a\u00020<J\t\u0010\u0080\u0001\u001a\u00020<H\u0002J\t\u0010\u0081\u0001\u001a\u00020<H\u0002R\u0010\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0006R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\r8\u0002@\u0002X\u0083\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u00150\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u001bR\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020%X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010&\u001a\b\u0018\u00010'R\u00020(X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010)\u001a\u0004\u0018\u00010*X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010,\u001a\u00020-X\u0082\u0004¢\u0006\u0004\n\u0002\u0010.R\u0014\u0010/\u001a\b\u0012\u0004\u0012\u00020100X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u00103\u001a\u0010\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u000205\u0018\u000104X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u00106\u001a\u0004\u0018\u0001078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00108\u001a\b\u0018\u000109R\u00020:X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0084\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/GridConnectionService;", "Landroid/app/Service;", "Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;", "()V", "cloudPluginInstalledReceiver", "com/lumiyaviewer/lumiya/GridConnectionService$cloudPluginInstalledReceiver$1", "Lcom/lumiyaviewer/lumiya/GridConnectionService$cloudPluginInstalledReceiver$1;", "cloudPluginReceiverRegistered", "", "cloudSyncEnabled", "cloudSyncServiceConnection", "Lcom/lumiyaviewer/lumiya/sync/CloudSyncServiceConnection;", "cloudSyncUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "connectedAgentNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "currentActiveNetwork", "Landroid/net/Network;", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "eventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "isBackgroundState", "licenseCheckHandler", "com/lumiyaviewer/lumiya/GridConnectionService$licenseCheckHandler$1", "Lcom/lumiyaviewer/lumiya/GridConnectionService$licenseCheckHandler$1;", "mBinder", "Landroid/os/IBinder;", "mHandler", "Landroid/os/Handler;", "networkCallback", "Landroid/net/ConnectivityManager$NetworkCallback;", "onActiveAgentNameUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "onlineNotificationInfo", "Lcom/lumiyaviewer/lumiya/ui/notify/OnlineNotificationInfo;", "partialWakeLock", "Landroid/os/PowerManager$WakeLock;", "Landroid/os/PowerManager;", "prefs", "Landroid/content/SharedPreferences;", "screenOn", "screenReceiver", "com/lumiyaviewer/lumiya/GridConnectionService$screenReceiver$1", "Lcom/lumiyaviewer/lumiya/GridConnectionService$screenReceiver$1;", "shownNotificationIds", "", "", "startingNotificationVisible", "unreadNotifySubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotifications;", "webRTCVoiceClient", "Lcom/lumiyaviewer/lumiya/voice/webrtc/WebRTCVoiceClient;", "wifiLock", "Landroid/net/wifi/WifiManager$WifiLock;", "Landroid/net/wifi/WifiManager;", "acceptVoiceCall", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "acquirePartialWakeLock", "timeoutMs", "", "connectToWebRTC", "voiceLoginInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceLoginInfo;", "userManager", "enableVoiceMic", "enabled", "getCurrentActiveNetwork", "getWebRTCVoiceClient", "handleConnectEvent", "loginResultEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLLoginResultEvent;", "handleConnectionStateChangedEvent", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/slproto/events/SLConnectionStateChangedEvent;", "handleDisconnectEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLDisconnectEvent;", "handleNetworkRebind", "cm", "Landroid/net/ConnectivityManager;", "network", "handleStartService", "intent", "Landroid/content/Intent;", "hideUnreadNotificationSingle", "id", "onBind", "onCreate", "onCurrentLocationInfo", "onDestroy", "onGlobalPreferencesChanged", "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "onSharedPreferenceChanged", "sharedPreferences", "key", "", "onStartCommand", "flags", "startId", "onUnbind", "onUnreadNotification", "unreadNotifications", "performLogin", "authParams", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthParams;", "readPreferences", "registerNetworkCallback", "releaseWakeLocks", "showUnreadNotification", "showUnreadNotificationSingle", "unreadNotificationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "channelName", "groupKey", "isGroupSummary", "sortKey", "startCloudSync", "startVoice", "stopCloudSync", "stopVoice", "terminateVoiceCall", "unregisterNetworkCallback", "updateBackgroundState", "updateCloudSyncStatus", "updateOnlineNotification", "Companion", "GridServiceBinder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GridConnectionService extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
    public static final String LOGIN_ACTION = "com.lumiyaviewer.lumiya.ACTION_LOGIN";
    private static SLGridConnection gridConnection;
    private static boolean onlineNotify;
    private static WeakReference<GridConnectionService> serviceInstance;
    private static final Set<Activity> visibleActivities;
    private final BroadcastReceiver cloudPluginInstalledReceiver;
    private boolean cloudPluginReceiverRegistered;
    private boolean cloudSyncEnabled;
    private CloudSyncServiceConnection cloudSyncServiceConnection;
    private UserManager cloudSyncUserManager;
    private ChatterNameRetriever connectedAgentNameRetriever;
    private Network currentActiveNetwork;
    private boolean isBackgroundState;
    private final Handler licenseCheckHandler;
    private final IBinder mBinder;
    private ConnectivityManager.NetworkCallback networkCallback;
    private final ChatterNameRetriever.OnChatterNameUpdated onActiveAgentNameUpdated;
    private OnlineNotificationInfo onlineNotificationInfo;
    private PowerManager.WakeLock partialWakeLock;
    private SharedPreferences prefs;
    private boolean screenOn;
    private final BroadcastReceiver screenReceiver;
    private final Set<Integer> shownNotificationIds;
    private boolean startingNotificationVisible;
    private Subscription<Boolean, UnreadNotifications> unreadNotifySubscription;
    public WebRTCVoiceClient webRTCVoiceClient;
    private WifiManager.WifiLock wifiLock;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int REQUEST_CODE_UNREAD_NOTIFY = com.lumiyaviewer.lumiya.phoenix.R.id.unread_notify_request_code;
    private static boolean soundOnNotify = true;
    private static NotificationSettings notifyLocalChat = new NotificationSettings(NotificationType.LocalChat);
    private static NotificationSettings notifyPrivate = new NotificationSettings(NotificationType.Private);
    private static NotificationSettings notifyGroup = new NotificationSettings(NotificationType.Group);
    private static String gridName = "Second Life";
    private final EventBus eventBus = EventBus.INSTANCE.getInstance();
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.GridConnectionService$$ExternalSyntheticLambda1
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            GridConnectionService.currentLocationInfo$lambda$0(GridConnectionService.this, (CurrentLocationInfo) obj);
        }
    }, null, 4, null);

    /* JADX INFO: compiled from: GridConnectionService.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[ChatterID.ChatterType.values().length];
            try {
                iArr[ChatterID.ChatterType.Local.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ChatterID.ChatterType.Group.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[LEDAction.values().length];
            try {
                iArr2[LEDAction.Always.ordinal()] = 1;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr2[LEDAction.Fast.ordinal()] = 2;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr2[LEDAction.None.ordinal()] = 3;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr2[LEDAction.Slow.ordinal()] = 4;
            } catch (NoSuchFieldError e6) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    @JvmStatic
    public static final SLGridConnection getGridConnection() {
        return INSTANCE.getGridConnection();
    }

    @JvmStatic
    public static final GridConnectionService getServiceInstance() {
        return INSTANCE.getServiceInstance();
    }

    @JvmStatic
    public static final boolean hasVisibleActivities() {
        return INSTANCE.hasVisibleActivities();
    }

    @JvmStatic
    public static final void setActivityVisible(Activity activity, boolean z) {
        INSTANCE.setActivityVisible(activity, z);
    }

    @JvmStatic
    public static final void startServiceCompat(Context context, Intent intent) {
        INSTANCE.startServiceCompat(context, intent);
    }

    /* JADX WARN: Type inference failed for: r0v10, types: [com.lumiyaviewer.lumiya.GridConnectionService$screenReceiver$1] */
    /* JADX WARN: Type inference failed for: r0v14, types: [com.lumiyaviewer.lumiya.GridConnectionService$cloudPluginInstalledReceiver$1] */
    /* JADX WARN: Type inference failed for: r1v3, types: [com.lumiyaviewer.lumiya.GridConnectionService$licenseCheckHandler$1] */
    public GridConnectionService() {
        Set<Integer> setNewSetFromMap = Collections.newSetFromMap(Collections.synchronizedMap(new HashMap()));
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.shownNotificationIds = setNewSetFromMap;
        this.onlineNotificationInfo = new OnlineNotificationInfo(onlineNotify, this, gridName, gridConnection, this.connectedAgentNameRetriever, null);
        this.screenOn = true;
        this.screenReceiver = new BroadcastReceiver() { // from class: com.lumiyaviewer.lumiya.GridConnectionService$screenReceiver$1
            /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                Intrinsics.checkNotNullParameter(context, "context");
                Intrinsics.checkNotNullParameter(intent, "intent");
                String action = intent.getAction();
                if (action != null) {
                    switch (action.hashCode()) {
                        case -2128145023:
                            if (action.equals("android.intent.action.SCREEN_OFF")) {
                                GridConnectionService.this.screenOn = false;
                                GridConnectionService.this.updateBackgroundState();
                                break;
                            }
                            break;
                        case -1454123155:
                            if (action.equals("android.intent.action.SCREEN_ON")) {
                                GridConnectionService.this.screenOn = true;
                                GridConnectionService.this.updateBackgroundState();
                                break;
                            }
                            break;
                    }
                }
            }
        };
        this.mBinder = new GridServiceBinder();
        final Looper mainLooper = Looper.getMainLooper();
        this.licenseCheckHandler = new Handler(mainLooper) { // from class: com.lumiyaviewer.lumiya.GridConnectionService$licenseCheckHandler$1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                String str;
                Intrinsics.checkNotNullParameter(message, "message");
                switch (message.what) {
                    case com.lumiyaviewer.lumiya.phoenix.R.id.msg_licensing_allow /* com.lumiyaviewer.lumiya.R.id.msg_licensing_allow */:
                        Debug.Printf("License: License check ok.", new Object[0]);
                        if (message.obj instanceof SLAuthParams) {
                            GridConnectionService gridConnectionService = GridConnectionService.this;
                            Object obj = message.obj;
                            Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.auth.SLAuthParams");
                            gridConnectionService.performLogin((SLAuthParams) obj);
                        }
                        break;
                    case com.lumiyaviewer.lumiya.phoenix.R.id.msg_licensing_app_error /* com.lumiyaviewer.lumiya.R.id.msg_licensing_app_error */:
                        if (message.obj instanceof String) {
                            Object obj2 = message.obj;
                            Intrinsics.checkNotNull(obj2, "null cannot be cast to non-null type kotlin.String");
                            str = (String) obj2;
                        } else {
                            str = "Internal application error";
                        }
                        Debug.Printf("License: License check app error: %s", str);
                        GridConnectionService.this.eventBus.publish(new SLLoginResultEvent(false, "License check failed: " + str + '.', null));
                        break;
                    case com.lumiyaviewer.lumiya.phoenix.R.id.msg_licensing_dont_allow /* com.lumiyaviewer.lumiya.R.id.msg_licensing_dont_allow */:
                        Debug.Printf("License: License check failed.", new Object[0]);
                        GridConnectionService.this.eventBus.publish(new SLLoginResultEvent(false, "You don't have valid license to use this application.", null));
                        break;
                }
            }
        };
        this.cloudPluginInstalledReceiver = new BroadcastReceiver() { // from class: com.lumiyaviewer.lumiya.GridConnectionService$cloudPluginInstalledReceiver$1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                SLGridConnection conn;
                UUID agentUUID;
                UserManager userManager;
                Intrinsics.checkNotNullParameter(context, "context");
                Intrinsics.checkNotNullParameter(intent, "intent");
                Uri data = intent.getData();
                String pkg = Strings.nullToEmpty(data != null ? data.getSchemeSpecificPart() : null);
                if (!Intrinsics.areEqual(pkg, "com.lumiyaviewer.lumiya.cloud") || (conn = GridConnectionService.gridConnection) == null || conn.getConnectionState() != SLGridConnection.ConnectionState.Connected || (agentUUID = conn.getActiveAgentUUID()) == null || (userManager = UserManager.INSTANCE.getUserManager(agentUUID)) == null) {
                    return;
                }
                GridConnectionService.this.startCloudSync(userManager);
            }
        };
        this.onActiveAgentNameUpdated = new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.GridConnectionService$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
            public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
                GridConnectionService.onActiveAgentNameUpdated$lambda$1(GridConnectionService.this, chatterNameRetriever);
            }
        };
        INSTANCE.getGridConnection();
        this.eventBus.subscribe(this, null, this.mHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void currentLocationInfo$lambda$0(GridConnectionService this$0, CurrentLocationInfo info) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(info, "info");
        this$0.onCurrentLocationInfo(info);
    }

    public final Network getCurrentActiveNetwork() {
        return this.currentActiveNetwork;
    }

    private final void registerNetworkCallback() {
        if (this.networkCallback != null) {
            return;
        }
        Object systemService = getSystemService("connectivity");
        final ConnectivityManager cm = systemService instanceof ConnectivityManager ? (ConnectivityManager) systemService : null;
        if (cm == null) {
            return;
        }
        ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() { // from class: com.lumiyaviewer.lumiya.GridConnectionService$registerNetworkCallback$callback$1
            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onAvailable(Network network) {
                Intrinsics.checkNotNullParameter(network, "network");
                Debug.Printf("GridConnectionService: Network onAvailable: %s", network);
                GridConnectionService.this.handleNetworkRebind(cm, network);
            }

            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onLost(Network network) {
                Intrinsics.checkNotNullParameter(network, "network");
                Debug.Printf("GridConnectionService: Network onLost: %s", network);
                if (Intrinsics.areEqual(GridConnectionService.this.currentActiveNetwork, network)) {
                    GridConnectionService.this.currentActiveNetwork = null;
                    SLGridConnection sLGridConnection = GridConnectionService.gridConnection;
                    if (sLGridConnection != null) {
                        sLGridConnection.onNetworkLost();
                    }
                }
            }

            @Override // android.net.ConnectivityManager.NetworkCallback
            public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                Intrinsics.checkNotNullParameter(network, "network");
                Intrinsics.checkNotNullParameter(networkCapabilities, "networkCapabilities");
                boolean hasInternet = networkCapabilities.hasCapability(12);
                Debug.Printf("GridConnectionService: Network capabilities changed: %s (hasInternet=%b)", network, Boolean.valueOf(hasInternet));
                if (hasInternet && !Intrinsics.areEqual(GridConnectionService.this.currentActiveNetwork, network)) {
                    GridConnectionService.this.handleNetworkRebind(cm, network);
                }
            }
        };
        this.networkCallback = networkCallback;
        try {
            cm.registerDefaultNetworkCallback(networkCallback);
            Debug.Printf("GridConnectionService: Default network callback registered", new Object[0]);
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void handleNetworkRebind(ConnectivityManager cm, Network network) {
        if (Intrinsics.areEqual(this.currentActiveNetwork, network)) {
            return;
        }
        this.currentActiveNetwork = network;
        try {
            cm.bindProcessToNetwork(network);
            Debug.Printf("GridConnectionService: Process bound to network %s", network);
        } catch (Exception e) {
            Debug.Warning(e);
        }
        SLGridConnection sLGridConnection = gridConnection;
        if (sLGridConnection != null) {
            sLGridConnection.onNetworkRebound(network);
        }
    }

    private final void unregisterNetworkCallback() {
        ConnectivityManager.NetworkCallback callback = this.networkCallback;
        if (callback == null) {
            return;
        }
        this.networkCallback = null;
        this.currentActiveNetwork = null;
        Object systemService = getSystemService("connectivity");
        ConnectivityManager cm = systemService instanceof ConnectivityManager ? (ConnectivityManager) systemService : null;
        if (cm == null) {
            return;
        }
        try {
            cm.bindProcessToNetwork(null);
            cm.unregisterNetworkCallback(callback);
            Debug.Printf("GridConnectionService: Default network callback unregistered", new Object[0]);
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onActiveAgentNameUpdated$lambda$1(GridConnectionService this$0, ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "<anonymous parameter 0>");
        this$0.updateOnlineNotification();
    }

    /* JADX INFO: compiled from: GridConnectionService.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0003\u001a\u00020\u0004J\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/GridConnectionService$GridServiceBinder;", "Landroid/os/Binder;", "(Lcom/lumiyaviewer/lumiya/GridConnectionService;)V", "getEventBus", "Lcom/lumiyaviewer/lumiya/eventbus/EventBus;", "getGridConn", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class GridServiceBinder extends Binder {
        public GridServiceBinder() {
        }

        public final EventBus getEventBus() {
            return GridConnectionService.this.eventBus;
        }

        public final SLGridConnection getGridConn() {
            return GridConnectionService.gridConnection;
        }
    }

    /* Build 7.0: the listener bridge the original author never wrote.
       WebRTCVoiceClient reports its login result only to a registered
       WebRTCVoiceClientListener; in every build through 6.9 (and in the
       original APK) nothing ever registered one and nothing ever called
       UserManager.setVoiceLoggedIn, so SLVoice never learned that voice
       had logged in, never received the client reference, and every
       channel-join entry point early-returned forever. This bridge
       propagates both client callbacks: the logged-in flag goes to the
       UserManager (whose voiceLoggedIn pool SLVoice subscribes to), and
       both callbacks are forwarded to the ACTIVE circuit's voice module,
       resolved at callback time (not capture time) so region/circuit
       changes land on the live module. Null-safe throughout: with no
       active circuit the flag is still set and the forward is a no-op.
       On stopVoice, the client's logout() drives onVoiceLoggedIn(false)
       through this same bridge, unwinding both the flag and SLVoice's
       client reference. */
    public static final class VoiceListenerBridge implements WebRTCVoiceClientListener {
        private final UserManager userManager;

        public VoiceListenerBridge(UserManager userManager) {
            this.userManager = userManager;
        }

        private SLVoice resolveVoice() {
            SLAgentCircuit circuit = this.userManager.getActiveAgentCircuit();
            if (circuit == null) {
                return null;
            }
            SLModules modules = circuit.getModules();
            return modules != null ? modules.getVoice() : null;
        }

        @Override
        public void onVoiceLoggedIn(WebRTCVoiceClient client, boolean loggedIn) {
            this.userManager.setVoiceLoggedIn(loggedIn);
            SLVoice voice = resolveVoice();
            // Build 7.9-diag (M1): the bridge callback and whether
            // it propagated to the live circuit's voice module.
            if (voice != null) {
                voice.onVoiceLoggedIn(client, loggedIn);
            }
        }

        @Override
        public void onVoiceChannelStatus(VoiceChannelStatus status) {
            SLVoice voice = resolveVoice();
            if (voice != null) {
                voice.onVoiceChannelStatus(status);
            }
        }
    }

    private final void connectToWebRTC(VoiceLoginInfo voiceLoginInfo, UserManager userManager) {
        if (this.webRTCVoiceClient == null) {
            this.webRTCVoiceClient = new WebRTCVoiceClient(this);
        }
        if (voiceLoginInfo.getProvisionCapURL() != null) {
            WebRTCVoiceClient webRTCVoiceClient = this.webRTCVoiceClient;
            Intrinsics.checkNotNull(webRTCVoiceClient);
            webRTCVoiceClient.setCredentials(voiceLoginInfo.getProvisionCapURL(), voiceLoginInfo.getSignalingCapURL(), voiceLoginInfo.getAgentUUID());
        }
        WebRTCVoiceClient webRTCVoiceClient2 = this.webRTCVoiceClient;
        Intrinsics.checkNotNull(webRTCVoiceClient2);
        webRTCVoiceClient2.setUserManager(userManager);
        WebRTCVoiceClient webRTCVoiceClient4 = this.webRTCVoiceClient;
        Intrinsics.checkNotNull(webRTCVoiceClient4);
        webRTCVoiceClient4.setListener(new VoiceListenerBridge(userManager));
        WebRTCVoiceClient webRTCVoiceClient3 = this.webRTCVoiceClient;
        Intrinsics.checkNotNull(webRTCVoiceClient3);
        webRTCVoiceClient3.login();
    }

    private final void handleStartService(Intent intent) {
        Debug.Printf("GridConnectionService: service is now started, intent is %s", intent != null ? "not null" : "null");
        updateOnlineNotification();
        if (intent != null) {
            String action = Strings.nullToEmpty(intent.getAction());
            if (Intrinsics.areEqual(action, LOGIN_ACTION)) {
                Context applicationContext = getApplicationContext();
                Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
                new LicenseChecker(applicationContext, this.licenseCheckHandler, new SLAuthParams(intent));
            }
        }
    }

    private final void hideUnreadNotificationSingle(int id) {
        if (this.shownNotificationIds.contains(Integer.valueOf(id))) {
            this.shownNotificationIds.remove(Integer.valueOf(id));
            Object systemService = getSystemService("notification");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
            ((NotificationManager) systemService).cancel(id);
        }
    }

    public final void onCurrentLocationInfo(CurrentLocationInfo currentLocationInfo) {
        Intrinsics.checkNotNullParameter(currentLocationInfo, "currentLocationInfo");
        updateOnlineNotification();
    }

    public final void onUnreadNotification(UnreadNotifications unreadNotifications) {
        Intrinsics.checkNotNullParameter(unreadNotifications, "unreadNotifications");
        showUnreadNotification(unreadNotifications);
    }

    public final void performLogin(SLAuthParams authParams) {
        Intrinsics.checkNotNullParameter(authParams, "authParams");
        gridName = authParams.gridName;
        SLGridConnection sLGridConnection = gridConnection;
        Intrinsics.checkNotNull(sLGridConnection);
        sLGridConnection.Connect(authParams);
    }

    private final void readPreferences(SharedPreferences sharedPreferences) {
        onlineNotify = sharedPreferences.getBoolean("onlineNotify", true);
        soundOnNotify = sharedPreferences.getBoolean("soundOnNotify", true);
        this.cloudSyncEnabled = sharedPreferences.getBoolean("sync_to_gdrive", false);
        notifyLocalChat.Load(sharedPreferences);
        notifyPrivate.Load(sharedPreferences);
        notifyGroup.Load(sharedPreferences);
        SLGridConnection.Companion companion = SLGridConnection.INSTANCE;
        boolean z = sharedPreferences.getBoolean("autoresponse", false);
        String string = sharedPreferences.getString("autoresponseText", "(Autoresponse) I have auto-response feature enabled. I will respond shortly.");
        companion.setAutoresponseInfo(z, string != null ? string : "(Autoresponse) I have auto-response feature enabled. I will respond shortly.");
        Debug.Log("GridConnectionService: prefs: onlineNotify = " + onlineNotify);
        Debug.Log("GridConnectionService: prefs: soundOnNotify = " + soundOnNotify);
        if (gridConnection != null) {
            try {
                SLGridConnection sLGridConnection = gridConnection;
                Intrinsics.checkNotNull(sLGridConnection);
                sLGridConnection.getModules().HandleGlobalOptionsChange();
            } catch (SLGridConnection.NotConnectedException e) {
            }
        }
        updateOnlineNotification();
        updateCloudSyncStatus();
    }

    private final void showUnreadNotification(UnreadNotifications unreadNotifications) {
        NotificationChannels notificationChannels = NotificationChannels.INSTANCE.getInstance();
        if (!notificationChannels.useNotificationGroups()) {
            showUnreadNotificationSingle(unreadNotifications.merge(), com.lumiyaviewer.lumiya.phoenix.R.id.unread_notify_id, NotificationChannelCompat.DEFAULT_CHANNEL_ID, null, true, null);
            return;
        }
        UnreadNotifications filtered = unreadNotifications;
        if (notificationChannels.areNotificationsSystemControlled()) {
            filtered = unreadNotifications.filter(notificationChannels.getEnabledTypes(this));
        }
        if (filtered.notificationGroups().isEmpty()) {
            if (this.shownNotificationIds.isEmpty()) {
                return;
            }
            Object systemService = getSystemService("notification");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
            NotificationManager nm = (NotificationManager) systemService;
            Iterator<Integer> it = this.shownNotificationIds.iterator();
            while (it.hasNext()) {
                int id = it.next().intValue();
                nm.cancel(id);
            }
            this.shownNotificationIds.clear();
            return;
        }
        UnreadNotificationInfo merge = filtered.merge();
        NotificationType notificationTypeOr = merge.mostImportantFreshType().or(merge.mostImportantType().or(NotificationType.LocalChat));
        Intrinsics.checkNotNullExpressionValue(notificationTypeOr, "or(...)");
        NotificationChannels.Channel channelByType = notificationChannels.getChannelByType(notificationTypeOr);
        Intrinsics.checkNotNull(channelByType);
        showUnreadNotificationSingle(merge, com.lumiyaviewer.lumiya.phoenix.R.id.unread_notify_id, notificationChannels.getChannelName(channelByType), NotificationChannels.MESSAGE_NOTIFICATION_GROUP, true, null);
        UnmodifiableIterator<NotificationType> it2 = NotificationType.VALUES.iterator();
        while (it2.hasNext()) {
            NotificationType notificationType = it2.next();
            Intrinsics.checkNotNull(notificationType);
            NotificationChannels.Channel channelByType2 = notificationChannels.getChannelByType(notificationType);
            if (channelByType2 != null) {
                showUnreadNotificationSingle(filtered.notificationGroups().get(notificationType), channelByType2.getNotificationId(), notificationChannels.getChannelName(channelByType2), NotificationChannels.MESSAGE_NOTIFICATION_GROUP, false, String.valueOf(9 - notificationType.getPriority()));
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:127:0x0514  */
    /* JADX WARN: Code duplicated, block: B:129:0x0518  */
    /* JADX WARN: Code duplicated, block: B:131:0x0525  */
    /* JADX WARN: Code duplicated, block: B:133:0x0531  */
    /* JADX WARN: Code duplicated, block: B:134:0x055a  */
    /* JADX WARN: Code duplicated, block: B:150:0x0633  */
    /* JADX WARN: Code duplicated, block: B:152:0x0669  */
    /* JADX WARN: Code duplicated, block: B:153:0x0681  */
    /* JADX WARN: Code duplicated, block: B:155:0x068d  */
    /* JADX WARN: Code duplicated, block: B:156:0x06a5  */
    /* JADX WARN: Code duplicated, block: B:158:0x06af  */
    /* JADX WARN: Code duplicated, block: B:159:0x06d5  */
    /* JADX WARN: Code duplicated, block: B:162:0x06d9  */
    /* JADX WARN: Code duplicated, block: B:163:0x06f1  */
    /* JADX WARN: Code duplicated, block: B:165:0x06f5  */
    /* JADX WARN: Code duplicated, block: B:167:0x0701  */
    /* JADX WARN: Code duplicated, block: B:177:0x0779  */
    /* JADX WARN: Code duplicated, block: B:178:0x079d  */
    /* JADX WARN: Code duplicated, block: B:181:0x07bd  */
    /* JADX WARN: Code duplicated, block: B:185:0x07cb  */
    /* JADX WARN: Code duplicated, block: B:187:0x07d4  */
    /* JADX WARN: Code duplicated, block: B:188:0x07df  */
    /* JADX WARN: Code duplicated, block: B:191:0x07e3  */
    /* JADX WARN: Code duplicated, block: B:195:0x07f1  */
    /* JADX WARN: Code duplicated, block: B:198:0x0805  */
    /* JADX WARN: Code duplicated, block: B:199:0x0810  */
    /* JADX WARN: Code duplicated, block: B:202:0x0814  */
    /* JADX WARN: Code duplicated, block: B:206:0x0822  */
    /* JADX WARN: Code duplicated, block: B:207:0x0829  */
    /* JADX WARN: Code duplicated, block: B:210:0x083f  */
    /* JADX WARN: Code duplicated, block: B:213:0x084b  */
    /* JADX WARN: Code duplicated, block: B:214:0x0853  */
    /* JADX WARN: Code duplicated, block: B:215:0x0858  */
    /* JADX WARN: Code duplicated, block: B:216:0x0861  */
    /* JADX WARN: Code duplicated, block: B:219:0x086a A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:224:0x0880 A[ADDED_TO_REGION, REMOVE] */
    private final void showUnreadNotificationSingle(UnreadNotificationInfo unreadNotificationInfo, int id, String channelName, String groupKey, boolean isGroupSummary, String sortKey) {
        UnreadNotificationInfo.UnreadMessageSource best;
        Intent finalIntent;
        boolean shouldShow;
        String headline;
        String ticker;
        LEDAction ledAction;
        int ledColor;
        NotificationType notificationType;
        NotificationType freshType;
        NotificationSettings freshSettings;
        int i;
        UnreadNotificationInfo.UnreadMessageSource singleFresh;
        String count;
        String where;
        String str;
        String typeLabel;
        int i2;
        Object systemService = getSystemService("notification");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
        NotificationManager nm = (NotificationManager) systemService;
        boolean hasContent = (unreadNotificationInfo == null || (unreadNotificationInfo.getTotalUnreadCount() == 0 && unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount() == 0)) ? false : true;
        if (!hasContent) {
            hideUnreadNotificationSingle(id);
            return;
        }
        Intrinsics.checkNotNull(unreadNotificationInfo);
        Debug.Log("GridConnectionService: updateUnreadNotification: notification state changed.");
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelName);
        builder.setSmallIcon(com.lumiyaviewer.lumiya.phoenix.R.drawable.ic_unread_icon);
        if (groupKey != null) {
            builder.setGroup(groupKey);
            builder.setGroupSummary(isGroupSummary);
            builder.setGroupAlertBehavior(2);
            if (sortKey != null) {
                builder.setSortKey(sortKey);
            }
        }
        UserManager userManager = UserManager.INSTANCE.getUserManager(unreadNotificationInfo.getAgentUUID());
        UnreadNotificationInfo.UnreadMessageSource singleSource = unreadNotificationInfo.unreadSources().size() == 1 ? unreadNotificationInfo.unreadSources().get(0) : null;
        Intent createIntent = ChatFragmentActivityFactory.INSTANCE.getInstance().createIntent(this, singleSource != null ? ChatFragment.INSTANCE.makeSelection(singleSource.getChatterID()) : new Bundle());
        if (singleSource == null) {
            createIntent.removeExtra(MasterDetailsActivity.INTENT_SELECTION_KEY);
        }
        createIntent.addFlags(SLMoveEvents.AGENT_CONTROL_LBUTTON_UP);
        ActivityUtils.setActiveAgentID(createIntent, unreadNotificationInfo.getAgentUUID());
        if (unreadNotificationInfo.singleFreshSource().isPresent()) {
            best = unreadNotificationInfo.singleFreshSource().get();
        } else {
            best = null;
            UnmodifiableIterator<UnreadNotificationInfo.UnreadMessageSource> it = unreadNotificationInfo.unreadSources().iterator();
            while (it.hasNext()) {
                UnreadNotificationInfo.UnreadMessageSource src = it.next();
                if (best == null || src.getUnreadMessagesCount() > best.getUnreadMessagesCount()) {
                    best = src;
                }
            }
        }
        UnreadNotificationInfo.UnreadMessageSource freshSource = best;
        if (freshSource != null) {
            createIntent.putExtra(MasterDetailsActivity.WEAK_SELECTION_KEY, ChatFragment.INSTANCE.makeSelection(freshSource.getChatterID()));
        }
        if (userManager == null || (finalIntent = userManager.getNotificationManager().captureNotify(unreadNotificationInfo, createIntent)) == null) {
            finalIntent = createIntent;
        }
        boolean shouldShow2 = hasContent;
        if (singleSource != null && unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount() == 0) {
            String title = singleSource.chatterName().or(gridName);
            builder.setContentTitle(title);
            if (singleSource.getUnreadMessagesCount() == 1 && singleSource.unreadMessages().size() == 1) {
                UserManager userManager2 = singleSource.getChatterID().getUserManager();
                Intrinsics.checkNotNull(userManager2);
                builder.setContentText(singleSource.unreadMessages().get(0).getPlainTextMessage(this, userManager2, true));
                i2 = 1;
            } else {
                StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                String string = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                i2 = 1;
                String str2 = String.format(string, Arrays.copyOf(new Object[]{Integer.valueOf(singleSource.getUnreadMessagesCount())}, 1));
                Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                builder.setContentText(str2);
            }
            if (singleSource.unreadMessages().size() > i2) {
                NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
                UnmodifiableIterator<SLChatEvent> it2 = singleSource.unreadMessages().iterator();
                while (it2.hasNext()) {
                    SLChatEvent msg = it2.next();
                    GridConnectionService gridConnectionService = this;
                    UserManager userManager3 = singleSource.getChatterID().getUserManager();
                    Intrinsics.checkNotNull(userManager3);
                    UnmodifiableIterator<SLChatEvent> unmodifiableIterator = it2;
                    inboxStyle.addLine(msg.getPlainTextMessage(gridConnectionService, userManager3, singleSource.getChatterID().getChatterType() == ChatterID.ChatterType.User, "  ", " "));
                    it2 = unmodifiableIterator;
                }
                inboxStyle.setBigContentTitle(title);
                StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                String string2 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                String str3 = String.format(string2, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getTotalUnreadCount())}, 1));
                Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                inboxStyle.setSummaryText(str3);
                builder.setStyle(inboxStyle);
            }
        } else {
            shouldShow2 = shouldShow2;
            if (unreadNotificationInfo.getTotalUnreadCount() != 0) {
                String headline2 = getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_messages, unreadNotificationInfo.getTotalUnreadCount(), Integer.valueOf(unreadNotificationInfo.getTotalUnreadCount()));
                Intrinsics.checkNotNullExpressionValue(headline2, "getQuantityString(...)");
                if (unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount() != 0) {
                    headline2 = headline2 + getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.and_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount()));
                }
                builder.setContentTitle(headline2);
                if (unreadNotificationInfo.getTotalUnreadCount() != 0 || unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount() == 0) {
                    builder.setContentTitle(getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_messages, unreadNotificationInfo.getTotalUnreadCount(), Integer.valueOf(unreadNotificationInfo.getTotalUnreadCount())));
                } else {
                    builder.setContentTitle(getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount())));
                }
                String firstName = null;
                UnmodifiableIterator<UnreadNotificationInfo.UnreadMessageSource> it3 = unreadNotificationInfo.unreadSources().iterator();
                while (it3.hasNext()) {
                    UnreadNotificationInfo.UnreadMessageSource src2 = it3.next();
                    if (src2.chatterName().isPresent()) {
                        String firstName2 = src2.chatterName().orNull();
                        firstName = firstName2;
                        break;
                    }
                }
                int count2 = unreadNotificationInfo.unreadSources().size();
                if (firstName == null) {
                    StringCompanionObject stringCompanionObject3 = StringCompanionObject.INSTANCE;
                    String string3 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.chat_sessions);
                    Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
                    headline = String.format(string3, Arrays.copyOf(new Object[]{Integer.valueOf(count2)}, 1));
                    Intrinsics.checkNotNullExpressionValue(headline, "format(...)");
                } else if (count2 > 1) {
                    StringBuilder sbAppend = new StringBuilder().append(firstName).append(' ');
                    StringCompanionObject stringCompanionObject4 = StringCompanionObject.INSTANCE;
                    String string4 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.other_chatters);
                    Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
                    String str4 = String.format(string4, Arrays.copyOf(new Object[]{Integer.valueOf(count2 - 1)}, 1));
                    Intrinsics.checkNotNullExpressionValue(str4, "format(...)");
                    headline = sbAppend.append(str4).toString();
                } else {
                    headline = firstName;
                }
                builder.setContentText(headline);
                NotificationCompat.InboxStyle inboxStyle2 = new NotificationCompat.InboxStyle();
                UnmodifiableIterator<UnreadNotificationInfo.UnreadMessageSource> it4 = unreadNotificationInfo.unreadSources().iterator();
                while (it4.hasNext()) {
                    UnreadNotificationInfo.UnreadMessageSource src3 = it4.next();
                    UnmodifiableIterator<SLChatEvent> it5 = src3.unreadMessages().iterator();
                    while (it5.hasNext()) {
                        SLChatEvent msg2 = it5.next();
                        UserManager userManager4 = src3.getChatterID().getUserManager();
                        Intrinsics.checkNotNull(userManager4);
                        inboxStyle2.addLine(msg2.getPlainTextMessage(this, userManager4, false, "  ", " "));
                        count2 = count2;
                    }
                }
                StringCompanionObject stringCompanionObject5 = StringCompanionObject.INSTANCE;
                String string5 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                Intrinsics.checkNotNullExpressionValue(string5, "getString(...)");
                String str5 = String.format(string5, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getTotalUnreadCount())}, 1));
                Intrinsics.checkNotNullExpressionValue(str5, "format(...)");
                inboxStyle2.setBigContentTitle(str5);
                inboxStyle2.setSummaryText(headline);
                builder.setStyle(inboxStyle2);
            } else {
                if (unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount() != 0) {
                    finalIntent.putExtra(ConnectedActivity.OBJECT_POPUP_NOTIFICATION, true);
                    if (finalIntent.getBundleExtra(MasterDetailsActivity.INTENT_SELECTION_KEY) == null && finalIntent.getBundleExtra(MasterDetailsActivity.WEAK_SELECTION_KEY) == null) {
                        finalIntent.putExtra(MasterDetailsActivity.INTENT_SELECTION_KEY, ChatFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getLocalChatterID(unreadNotificationInfo.getAgentUUID())));
                    }
                    UnreadNotificationInfo.ObjectPopupMessage lastPopup = unreadNotificationInfo.getObjectPopupInfo().lastObjectPopup().orNull();
                    if (unreadNotificationInfo.getObjectPopupInfo().getFreshObjectPopupsCount() == 1 && lastPopup != null) {
                        builder.setContentTitle(lastPopup.getObjectName());
                        builder.setContentText(lastPopup.getMessage());
                    } else {
                        builder.setContentTitle(getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount())));
                        if (lastPopup != null) {
                            builder.setContentText(lastPopup.getObjectName() + ": " + lastPopup.getMessage());
                        } else {
                            builder.setContentText(getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount())));
                        }
                    }
                } else {
                    shouldShow = false;
                }
                shouldShow = shouldShow2;
                if (!shouldShow) {
                    hideUnreadNotificationSingle(id);
                    return;
                }
                if (unreadNotificationInfo.getFreshMessagesCount() > 0) {
                    singleFresh = unreadNotificationInfo.singleFreshSource().orNull();
                    if (singleFresh == null) {
                        StringCompanionObject stringCompanionObject6 = StringCompanionObject.INSTANCE;
                        String string6 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                        Intrinsics.checkNotNullExpressionValue(string6, "getString(...)");
                        String str6 = String.format(string6, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getFreshMessagesCount())}, 1));
                        Intrinsics.checkNotNullExpressionValue(str6, "format(...)");
                        ticker = str6;
                    } else if (unreadNotificationInfo.getFreshMessagesCount() != 1 && !singleFresh.unreadMessages().isEmpty()) {
                        switch (WhenMappings.$EnumSwitchMapping$0[singleFresh.getChatterID().getChatterType().ordinal()]) {
                            case 1:
                                typeLabel = getString(com.lumiyaviewer.lumiya.phoenix.R.string.chat_type_ticker_local);
                                break;
                            case 2:
                                typeLabel = getString(com.lumiyaviewer.lumiya.phoenix.R.string.chat_type_ticker_group);
                                break;
                            default:
                                typeLabel = getString(com.lumiyaviewer.lumiya.phoenix.R.string.chat_type_ticker_im);
                                break;
                        }
                        Intrinsics.checkNotNull(typeLabel);
                        StringBuilder sbAppend2 = new StringBuilder().append('[').append(typeLabel).append("] ");
                        UserManager userManager5 = singleFresh.getChatterID().getUserManager();
                        Intrinsics.checkNotNull(userManager5);
                        String t = sbAppend2.append(StringsKt.trim((CharSequence) singleFresh.unreadMessages().get(singleFresh.unreadMessages().size() - 1).getPlainTextMessage(this, userManager5, false).toString()).toString()).toString();
                        int nl = KtTextDefaults.indexOf$default((CharSequence) t, "\n", 0, false, 6, (Object) null);
                        if (nl >= 0) {
                            String strSubstring = t.substring(0, nl);
                            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                            t = strSubstring;
                        }
                        if (t.length() > 30) {
                            StringBuilder sb = new StringBuilder();
                            String strSubstring2 = t.substring(0, 30);
                            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
                            t = sb.append(strSubstring2).append("...").toString();
                        }
                        ticker = t;
                    } else {
                        StringCompanionObject stringCompanionObject7 = StringCompanionObject.INSTANCE;
                        String string7 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                        Intrinsics.checkNotNullExpressionValue(string7, "getString(...)");
                        count = String.format(string7, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getFreshMessagesCount())}, 1));
                        Intrinsics.checkNotNullExpressionValue(count, "format(...)");
                        if (singleFresh.getChatterID().getChatterType() == ChatterID.ChatterType.Local) {
                            where = getString(com.lumiyaviewer.lumiya.phoenix.R.string.messages_in_where, new Object[]{singleFresh.chatterName().or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.local_chat_title))});
                        } else if (singleFresh.getChatterID().getChatterType() == ChatterID.ChatterType.Group) {
                            where = getString(com.lumiyaviewer.lumiya.phoenix.R.string.messages_in_where, new Object[]{singleFresh.chatterName().or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.default_group_chat_title))});
                        } else if (singleFresh.chatterName().isPresent()) {
                            StringCompanionObject stringCompanionObject8 = StringCompanionObject.INSTANCE;
                            String string8 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.from_chatter);
                            Intrinsics.checkNotNullExpressionValue(string8, "getString(...)");
                            String str7 = String.format(string8, Arrays.copyOf(new Object[]{singleFresh.chatterName().orNull()}, 1));
                            Intrinsics.checkNotNullExpressionValue(str7, "format(...)");
                            where = str7;
                        } else {
                            where = null;
                        }
                        if (where != null) {
                            str = count + ' ' + where;
                        } else {
                            str = count;
                        }
                        ticker = str;
                    }
                } else if (unreadNotificationInfo.getObjectPopupInfo().getFreshObjectPopupsCount() != 0) {
                    ticker = null;
                } else {
                    UnreadNotificationInfo.ObjectPopupMessage lastPopup2 = unreadNotificationInfo.getObjectPopupInfo().lastObjectPopup().orNull();
                    if (unreadNotificationInfo.getObjectPopupInfo().getFreshObjectPopupsCount() != 1 && lastPopup2 != null) {
                        String t2 = lastPopup2.getObjectName() + ": " + lastPopup2.getMessage();
                        int nl2 = KtTextDefaults.indexOf$default((CharSequence) t2, "\n", 0, false, 6, (Object) null);
                        if (nl2 >= 0) {
                            String strSubstring3 = t2.substring(0, nl2);
                            Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
                            t2 = strSubstring3;
                        }
                        if (t2.length() > 30) {
                            StringBuilder sb2 = new StringBuilder();
                            String strSubstring4 = t2.substring(0, 30);
                            Intrinsics.checkNotNullExpressionValue(strSubstring4, "substring(...)");
                            t2 = sb2.append(strSubstring4).append("...").toString();
                        }
                        ticker = t2;
                    } else {
                        ticker = getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount()));
                    }
                }
                builder.setOngoing(false);
                builder.setNumber(unreadNotificationInfo.getTotalUnreadCount());
                builder.setContentIntent(PlatformCompat.getActivity(this, REQUEST_CODE_UNREAD_NOTIFY, finalIntent, SLMoveEvents.AGENT_CONTROL_AWAY));
                builder.setDefaults(0);
                if (ticker != null) {
                    builder.setTicker(ticker);
                }
                builder.setOnlyAlertOnce(true);
                if (groupKey != null || !isGroupSummary) {
                    ledAction = LEDAction.None;
                    ledColor = 0;
                    if (unreadNotificationInfo.getTotalUnreadCount() > 0) {
                        notificationType = unreadNotificationInfo.mostImportantType().orNull();
                    } else {
                        notificationType = null;
                    }
                    if (notificationType == null && unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount() != 0) {
                        notificationType = NotificationType.LocalChat;
                    }
                    if (notificationType != null) {
                        NotificationSettings settings = INSTANCE.notifySettingsByType(notificationType);
                        ledAction = settings.getBlinkAction();
                        ledColor = settings.getLEDColor();
                    }
                    if (unreadNotificationInfo.getFreshMessagesCount() != 0) {
                        freshType = unreadNotificationInfo.mostImportantFreshType().orNull();
                    } else {
                        freshType = null;
                    }
                    if (freshType == null && unreadNotificationInfo.getObjectPopupInfo().getFreshObjectPopupsCount() != 0) {
                        freshType = NotificationType.LocalChat;
                    }
                    if (freshType != null) {
                        freshSettings = INSTANCE.notifySettingsByType(freshType);
                    } else {
                        freshSettings = null;
                    }
                    Debug.Printf("GridConnectionService: updateUnreadNotification: ledAction = %s, color = %08x", ledAction.toString(), Integer.valueOf(ledColor));
                    if (ledAction != LEDAction.None) {
                        switch (WhenMappings.$EnumSwitchMapping$1[ledAction.ordinal()]) {
                            case 1:
                                builder.setLights(ledColor, 1, 0);
                                break;
                            case 2:
                                builder.setLights(ledColor, 500, 100);
                                break;
                            case 3:
                                builder.setLights(ledColor, 0, 0);
                                break;
                            case 4:
                                builder.setLights(ledColor, 1000, 500);
                                break;
                        }
                    }
                    if (soundOnNotify || freshSettings == null) {
                        i = 0;
                        Debug.Printf("GridConnectionService: will not emit sound.", new Object[i]);
                    } else {
                        String ringtone = freshSettings.getRingtone();
                        if (ringtone != null) {
                            builder.setSound(Uri.parse(ringtone));
                            builder.setOnlyAlertOnce(false);
                        }
                    }
                }
                this.shownNotificationIds.add(Integer.valueOf(id));
                nm.notify(id, builder.build());
            }
        }
        shouldShow = shouldShow2;
        if (!shouldShow) {
            hideUnreadNotificationSingle(id);
            return;
        }
        if (unreadNotificationInfo.getFreshMessagesCount() > 0) {
            singleFresh = unreadNotificationInfo.singleFreshSource().orNull();
            if (singleFresh == null) {
                StringCompanionObject stringCompanionObject9 = StringCompanionObject.INSTANCE;
                String string9 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                Intrinsics.checkNotNullExpressionValue(string9, "getString(...)");
                String str8 = String.format(string9, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getFreshMessagesCount())}, 1));
                Intrinsics.checkNotNullExpressionValue(str8, "format(...)");
                ticker = str8;
            } else if (unreadNotificationInfo.getFreshMessagesCount() != 1) {
                StringCompanionObject stringCompanionObject10 = StringCompanionObject.INSTANCE;
                String string10 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                Intrinsics.checkNotNullExpressionValue(string10, "getString(...)");
                count = String.format(string10, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getFreshMessagesCount())}, 1));
                Intrinsics.checkNotNullExpressionValue(count, "format(...)");
                if (singleFresh.getChatterID().getChatterType() == ChatterID.ChatterType.Local) {
                    where = getString(com.lumiyaviewer.lumiya.phoenix.R.string.messages_in_where, new Object[]{singleFresh.chatterName().or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.local_chat_title))});
                } else if (singleFresh.getChatterID().getChatterType() == ChatterID.ChatterType.Group) {
                    where = getString(com.lumiyaviewer.lumiya.phoenix.R.string.messages_in_where, new Object[]{singleFresh.chatterName().or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.default_group_chat_title))});
                } else if (singleFresh.chatterName().isPresent()) {
                    StringCompanionObject stringCompanionObject11 = StringCompanionObject.INSTANCE;
                    String string11 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.from_chatter);
                    Intrinsics.checkNotNullExpressionValue(string11, "getString(...)");
                    String str9 = String.format(string11, Arrays.copyOf(new Object[]{singleFresh.chatterName().orNull()}, 1));
                    Intrinsics.checkNotNullExpressionValue(str9, "format(...)");
                    where = str9;
                } else {
                    where = null;
                }
                if (where != null) {
                    str = count + ' ' + where;
                } else {
                    str = count;
                }
                ticker = str;
            } else {
                StringCompanionObject stringCompanionObject12 = StringCompanionObject.INSTANCE;
                String string12 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.unread_messages);
                Intrinsics.checkNotNullExpressionValue(string12, "getString(...)");
                count = String.format(string12, Arrays.copyOf(new Object[]{Integer.valueOf(unreadNotificationInfo.getFreshMessagesCount())}, 1));
                Intrinsics.checkNotNullExpressionValue(count, "format(...)");
                if (singleFresh.getChatterID().getChatterType() == ChatterID.ChatterType.Local) {
                    where = getString(com.lumiyaviewer.lumiya.phoenix.R.string.messages_in_where, new Object[]{singleFresh.chatterName().or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.local_chat_title))});
                } else if (singleFresh.getChatterID().getChatterType() == ChatterID.ChatterType.Group) {
                    where = getString(com.lumiyaviewer.lumiya.phoenix.R.string.messages_in_where, new Object[]{singleFresh.chatterName().or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.default_group_chat_title))});
                } else if (singleFresh.chatterName().isPresent()) {
                    StringCompanionObject stringCompanionObject13 = StringCompanionObject.INSTANCE;
                    String string13 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.from_chatter);
                    Intrinsics.checkNotNullExpressionValue(string13, "getString(...)");
                    String str10 = String.format(string13, Arrays.copyOf(new Object[]{singleFresh.chatterName().orNull()}, 1));
                    Intrinsics.checkNotNullExpressionValue(str10, "format(...)");
                    where = str10;
                } else {
                    where = null;
                }
                if (where != null) {
                    str = count + ' ' + where;
                } else {
                    str = count;
                }
                ticker = str;
            }
        } else if (unreadNotificationInfo.getObjectPopupInfo().getFreshObjectPopupsCount() != 0) {
            ticker = null;
        } else {
            UnreadNotificationInfo.ObjectPopupMessage lastPopup3 = unreadNotificationInfo.getObjectPopupInfo().lastObjectPopup().orNull();
            if (unreadNotificationInfo.getObjectPopupInfo().getFreshObjectPopupsCount() != 1) {
                ticker = getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount()));
            } else {
                ticker = getResources().getQuantityString(com.lumiyaviewer.lumiya.phoenix.R.plurals.new_questions, unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount(), Integer.valueOf(unreadNotificationInfo.getObjectPopupInfo().getObjectPopupsCount()));
            }
        }
        builder.setOngoing(false);
        builder.setNumber(unreadNotificationInfo.getTotalUnreadCount());
        builder.setContentIntent(PlatformCompat.getActivity(this, REQUEST_CODE_UNREAD_NOTIFY, finalIntent, SLMoveEvents.AGENT_CONTROL_AWAY));
        builder.setDefaults(0);
        if (ticker != null) {
            builder.setTicker(ticker);
        }
        builder.setOnlyAlertOnce(true);
        if (groupKey != null) {
            ledAction = LEDAction.None;
            ledColor = 0;
            if (unreadNotificationInfo.getTotalUnreadCount() > 0) {
                notificationType = unreadNotificationInfo.mostImportantType().orNull();
            } else {
                notificationType = null;
            }
            if (notificationType == null) {
                notificationType = NotificationType.LocalChat;
            }
            if (notificationType != null) {
                NotificationSettings settings2 = INSTANCE.notifySettingsByType(notificationType);
                ledAction = settings2.getBlinkAction();
                ledColor = settings2.getLEDColor();
            }
            if (unreadNotificationInfo.getFreshMessagesCount() != 0) {
                freshType = unreadNotificationInfo.mostImportantFreshType().orNull();
            } else {
                freshType = null;
            }
            if (freshType == null) {
                freshType = NotificationType.LocalChat;
            }
            if (freshType != null) {
                freshSettings = INSTANCE.notifySettingsByType(freshType);
            } else {
                freshSettings = null;
            }
            Debug.Printf("GridConnectionService: updateUnreadNotification: ledAction = %s, color = %08x", ledAction.toString(), Integer.valueOf(ledColor));
            if (ledAction != LEDAction.None) {
                switch (WhenMappings.$EnumSwitchMapping$1[ledAction.ordinal()]) {
                    case 1:
                        builder.setLights(ledColor, 1, 0);
                        break;
                    case 2:
                        builder.setLights(ledColor, 500, 100);
                        break;
                    case 3:
                        builder.setLights(ledColor, 0, 0);
                        break;
                    case 4:
                        builder.setLights(ledColor, 1000, 500);
                        break;
                }
            }
            if (soundOnNotify) {
                i = 0;
            } else {
                i = 0;
            }
            Debug.Printf("GridConnectionService: will not emit sound.", new Object[i]);
        } else {
            ledAction = LEDAction.None;
            ledColor = 0;
            if (unreadNotificationInfo.getTotalUnreadCount() > 0) {
                notificationType = unreadNotificationInfo.mostImportantType().orNull();
            } else {
                notificationType = null;
            }
            if (notificationType == null) {
                notificationType = NotificationType.LocalChat;
            }
            if (notificationType != null) {
                NotificationSettings settings3 = INSTANCE.notifySettingsByType(notificationType);
                ledAction = settings3.getBlinkAction();
                ledColor = settings3.getLEDColor();
            }
            if (unreadNotificationInfo.getFreshMessagesCount() != 0) {
                freshType = unreadNotificationInfo.mostImportantFreshType().orNull();
            } else {
                freshType = null;
            }
            if (freshType == null) {
                freshType = NotificationType.LocalChat;
            }
            if (freshType != null) {
                freshSettings = INSTANCE.notifySettingsByType(freshType);
            } else {
                freshSettings = null;
            }
            Debug.Printf("GridConnectionService: updateUnreadNotification: ledAction = %s, color = %08x", ledAction.toString(), Integer.valueOf(ledColor));
            if (ledAction != LEDAction.None) {
                switch (WhenMappings.$EnumSwitchMapping$1[ledAction.ordinal()]) {
                    case 1:
                        builder.setLights(ledColor, 1, 0);
                        break;
                    case 2:
                        builder.setLights(ledColor, 500, 100);
                        break;
                    case 3:
                        builder.setLights(ledColor, 0, 0);
                        break;
                    case 4:
                        builder.setLights(ledColor, 1000, 500);
                        break;
                }
            }
            if (soundOnNotify) {
                i = 0;
            } else {
                i = 0;
            }
            Debug.Printf("GridConnectionService: will not emit sound.", new Object[i]);
        }
        this.shownNotificationIds.add(Integer.valueOf(id));
        nm.notify(id, builder.build());
    }

    public final void startCloudSync(UserManager userManager) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.cloudSyncUserManager = userManager;
        updateCloudSyncStatus();
    }

    private final void stopCloudSync() {
        this.cloudSyncUserManager = null;
        updateCloudSyncStatus();
    }

    private final void updateCloudSyncStatus() {
        boolean bound;
        if (!this.cloudSyncEnabled || this.cloudSyncUserManager == null) {
            CloudSyncServiceConnection cloudSyncServiceConnection = this.cloudSyncServiceConnection;
            if (cloudSyncServiceConnection != null) {
                cloudSyncServiceConnection.stopSyncing();
            }
            this.cloudSyncServiceConnection = null;
            if (this.cloudPluginReceiverRegistered) {
                try {
                    unregisterReceiver(this.cloudPluginInstalledReceiver);
                } catch (IllegalArgumentException e) {
                    Debug.Warning(e);
                }
            }
            this.cloudPluginReceiverRegistered = false;
            return;
        }
        if (this.cloudSyncServiceConnection == null) {
            UserManager userManager = this.cloudSyncUserManager;
            Intrinsics.checkNotNull(userManager);
            this.cloudSyncServiceConnection = new CloudSyncServiceConnection(this, userManager);
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.lumiyaviewer.lumiya.cloud", "com.lumiyaviewer.lumiya.cloud.DriveSyncService"));
            try {
                CloudSyncServiceConnection cloudSyncServiceConnection2 = this.cloudSyncServiceConnection;
                Intrinsics.checkNotNull(cloudSyncServiceConnection2);
                bound = bindService(intent, cloudSyncServiceConnection2, 1);
            } catch (SecurityException e2) {
                Debug.Warning(e2);
                bound = false;
            }
            Debug.Printf("LumiyaCloud: bindService = %b", Boolean.valueOf(bound));
            if (bound) {
                return;
            }
            CloudSyncServiceConnection cloudSyncServiceConnection3 = this.cloudSyncServiceConnection;
            Intrinsics.checkNotNull(cloudSyncServiceConnection3);
            cloudSyncServiceConnection3.stopSyncing();
            Intent viewIntent = new Intent("android.intent.action.VIEW");
            viewIntent.setData(Uri.parse(LicenseChecker.CLOUD_PLUGIN_URL));
            CloudSyncServiceConnection cloudSyncServiceConnection4 = this.cloudSyncServiceConnection;
            Intrinsics.checkNotNull(cloudSyncServiceConnection4);
            String string = getString(com.lumiyaviewer.lumiya.phoenix.R.string.cloud_sync_not_installed);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = getString(com.lumiyaviewer.lumiya.phoenix.R.string.cloud_sync_not_installed_long);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            cloudSyncServiceConnection4.showSyncingError(string, string2, viewIntent);
            this.cloudSyncServiceConnection = null;
            IntentFilter filter = new IntentFilter();
            filter.addAction("android.intent.action.PACKAGE_ADDED");
            filter.addDataScheme("package");
            filter.addDataSchemeSpecificPart("com.lumiyaviewer.lumiya.cloud", 0);
            registerReceiver(this.cloudPluginInstalledReceiver, filter);
            this.cloudPluginReceiverRegistered = true;
        }
    }

    private final void updateOnlineNotification() {
        boolean needWifi = false;
        if (gridConnection != null) {
            SLGridConnection sLGridConnection = gridConnection;
            Intrinsics.checkNotNull(sLGridConnection);
            SLGridConnection.ConnectionState state = sLGridConnection.getConnectionState();
            needWifi = state != SLGridConnection.ConnectionState.Idle ? GlobalOptions.INSTANCE.getInstance().getKeepWifiOn() : false;
            SLGridConnection sLGridConnection2 = gridConnection;
            Intrinsics.checkNotNull(sLGridConnection2);
            UUID agentUUID = sLGridConnection2.getActiveAgentUUID();
            if (agentUUID == null || state == SLGridConnection.ConnectionState.Idle) {
                ChatterNameRetriever chatterNameRetriever = this.connectedAgentNameRetriever;
                if (chatterNameRetriever != null) {
                    chatterNameRetriever.dispose();
                }
                this.connectedAgentNameRetriever = null;
            } else if (this.connectedAgentNameRetriever == null) {
                this.connectedAgentNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(agentUUID, agentUUID), this.onActiveAgentNameUpdated, UIThreadExecutor.INSTANCE.getSerialInstance(), false, 8, null);
            }
        }
        if (needWifi && this.wifiLock == null) {
            Context appContext = getApplicationContext();
            if (appContext != null) {
                Object systemService = appContext.getSystemService("wifi");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.wifi.WifiManager");
                this.wifiLock = ((WifiManager) systemService).createWifiLock(1, "Lumiya");
                WifiManager.WifiLock wifiLock = this.wifiLock;
                Intrinsics.checkNotNull(wifiLock);
                wifiLock.acquire();
                Debug.Printf("WiFi lock acquired", new Object[0]);
            }
        } else if (this.wifiLock != null && !needWifi) {
            WifiManager.WifiLock wifiLock2 = this.wifiLock;
            Intrinsics.checkNotNull(wifiLock2);
            wifiLock2.release();
            this.wifiLock = null;
            Debug.Printf("WiFi lock released", new Object[0]);
        }
        OnlineNotificationInfo newInfo = new OnlineNotificationInfo(onlineNotify, this, gridName, gridConnection, this.connectedAgentNameRetriever, this.currentLocationInfo.getData());
        if (this.startingNotificationVisible || !Intrinsics.areEqual(newInfo, this.onlineNotificationInfo)) {
            this.startingNotificationVisible = false;
            this.onlineNotificationInfo = newInfo;
            Notification notification = newInfo.getNotification(this);
            if (notification != null) {
                if (Build.VERSION.SDK_INT >= 29) {
                    startForeground(com.lumiyaviewer.lumiya.phoenix.R.id.online_notify_id, notification, 512);
                    return;
                } else {
                    startForeground(com.lumiyaviewer.lumiya.phoenix.R.id.online_notify_id, notification);
                    return;
                }
            }
            stopForeground(true);
        }
    }

    public final void acceptVoiceCall(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        /* BUILD 9.162: was an empty stub -- the answer button
           did nothing. Accept the pending incoming IM call
           for this peer (SLVoice joins the invitation
           channel). */
        try {
            java.util.UUID peerID =
                    chatterID.getOptionalChatterUUID();
            com.lumiyaviewer.lumiya.slproto.users.manager
                    .UserManager userManager =
                    chatterID.getUserManager();
            com.lumiyaviewer.lumiya.slproto.SLAgentCircuit circuit =
                    userManager != null
                    ? userManager.getActiveAgentCircuit() : null;
            if (peerID != null && circuit != null
                    && circuit.getModules() != null
                    && circuit.getModules().getVoice() != null) {
                circuit.getModules().getVoice()
                        .acceptIncomingVoiceCallForPeer9162(peerID);
            }
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    public final void enableVoiceMic(boolean enabled) {
        WebRTCVoiceClient webRTCVoiceClient = this.webRTCVoiceClient;
        if (webRTCVoiceClient != null) {
            webRTCVoiceClient.enableMic(enabled);
        }
    }

    public final WebRTCVoiceClient getWebRTCVoiceClient() {
        return this.webRTCVoiceClient;
    }

    @EventHandler
    public final void handleConnectEvent(SLLoginResultEvent loginResultEvent) {
        Intrinsics.checkNotNullParameter(loginResultEvent, "loginResultEvent");
        UserManager userManager = UserManager.INSTANCE.getUserManager(loginResultEvent.activeAgentUUID);
        if (userManager != null) {
            this.unreadNotifySubscription = userManager.getNotificationManager().getUnreadNotifications().subscribe(Boolean.valueOf(UnreadNotificationManager.unreadNotificationKey), UIThreadExecutor.INSTANCE.getSerialInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.GridConnectionService$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    GridConnectionService.handleConnectEvent$lambda$2(GridConnectionService.this, (UnreadNotifications) obj);
                }
            });
            this.currentLocationInfo.subscribe(userManager.getCurrentLocationInfo(), SubscriptionSingleKey.Value);
        }
        updateOnlineNotification();
        if (loginResultEvent.success) {
            Intrinsics.checkNotNull(userManager);
            startCloudSync(userManager);
        } else {
            Debug.Log("GridConnectionService: stopping self because of connect failed.");
            stopCloudSync();
            stopSelf();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleConnectEvent$lambda$2(GridConnectionService this$0, UnreadNotifications data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onUnreadNotification(data);
    }

    @EventHandler
    public final void handleConnectionStateChangedEvent(SLConnectionStateChangedEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        updateOnlineNotification();
    }

    @EventHandler
    public final void handleDisconnectEvent(SLDisconnectEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        updateOnlineNotification();
        Debug.Log("GridConnectionService: stopping self because of disconnect.");
        stopCloudSync();
        stopVoice();
        stopSelf();
        this.currentLocationInfo.unsubscribe();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        return this.mBinder;
    }

    public final void updateBackgroundState() {
        boolean inBackground = !this.screenOn || visibleActivities.isEmpty();
        if (this.isBackgroundState != inBackground) {
            this.isBackgroundState = inBackground;
            Debug.Printf("GridConnectionService: background state updated to %b (screenOn=%b, visibleActivities=%d)", Boolean.valueOf(inBackground), Boolean.valueOf(this.screenOn), Integer.valueOf(visibleActivities.size()));
            if (inBackground) {
                releaseWakeLocks();
                SLGridConnection sLGridConnection = gridConnection;
                if (sLGridConnection != null) {
                    sLGridConnection.setBackgroundState(true);
                    return;
                }
                return;
            }
            SLGridConnection sLGridConnection2 = gridConnection;
            if (sLGridConnection2 != null) {
                sLGridConnection2.setBackgroundState(false);
            }
            updateOnlineNotification();
        }
    }

    private final void releaseWakeLocks() {
        WifiManager.WifiLock it = this.wifiLock;
        if (it != null && it.isHeld()) {
            it.release();
            Debug.Log("GridConnectionService: Released WifiLock for background idle");
        }
        this.wifiLock = null;
        PowerManager.WakeLock it2 = this.partialWakeLock;
        if (it2 != null && it2.isHeld()) {
            it2.release();
            Debug.Log("GridConnectionService: Released PartialWakeLock for background idle");
        }
        this.partialWakeLock = null;
    }

    public static /* synthetic */ void acquirePartialWakeLock$default(GridConnectionService gridConnectionService, long j, int i, Object obj) {
        if ((i & 1) != 0) {
            j = 5000;
        }
        gridConnectionService.acquirePartialWakeLock(j);
    }

    public final void acquirePartialWakeLock(long timeoutMs) {
        if (!this.isBackgroundState) {
            if (this.partialWakeLock == null) {
                Object systemService = getSystemService("power");
                Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
                PowerManager pm = (PowerManager) systemService;
                this.partialWakeLock = pm.newWakeLock(1, "Lumiya:PartialWakeLock");
                PowerManager.WakeLock wakeLock = this.partialWakeLock;
                if (wakeLock != null) {
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (this.partialWakeLock != null) {
                PowerManager.WakeLock wakeLock2 = this.partialWakeLock;
                Intrinsics.checkNotNull(wakeLock2);
                if (!wakeLock2.isHeld()) {
                    PowerManager.WakeLock wakeLock3 = this.partialWakeLock;
                    Intrinsics.checkNotNull(wakeLock3);
                    wakeLock3.acquire(timeoutMs);
                }
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        serviceInstance = new WeakReference<>(this);
        this.prefs = PreferenceManager.getDefaultSharedPreferences(getBaseContext());
        SharedPreferences sharedPreferences = this.prefs;
        Intrinsics.checkNotNull(sharedPreferences);
        sharedPreferences.registerOnSharedPreferenceChangeListener(this);
        SharedPreferences sharedPreferences2 = this.prefs;
        Intrinsics.checkNotNull(sharedPreferences2);
        readPreferences(sharedPreferences2);
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.SCREEN_OFF");
        filter.addAction("android.intent.action.SCREEN_ON");
        registerReceiver(this.screenReceiver, filter);
        registerNetworkCallback();
        updateOnlineNotification();
    }

    @Override // android.app.Service
    public void onDestroy() {
        try {
            unregisterReceiver(this.screenReceiver);
        } catch (Exception e) {
            Debug.Warning(e);
        }
        releaseWakeLocks();
        unregisterNetworkCallback();
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences != null) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
        }
        this.prefs = null;
        this.onlineNotificationInfo = new OnlineNotificationInfo(onlineNotify, this, gridName, gridConnection, this.connectedAgentNameRetriever, null);
        stopForeground(true);
        this.shownNotificationIds.clear();
        this.eventBus.unsubscribe(this);
        serviceInstance = null;
        super.onDestroy();
    }

    @EventHandler
    public final void onGlobalPreferencesChanged(GlobalOptions.GlobalOptionsChangedEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        readPreferences(event.preferences);
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
        readPreferences(sharedPreferences);
        updateOnlineNotification();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification startingNotification = OnlineNotificationInfo.INSTANCE.getStartingNotification(this, gridName);
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(com.lumiyaviewer.lumiya.phoenix.R.id.online_notify_id, startingNotification, 512);
        } else {
            startForeground(com.lumiyaviewer.lumiya.phoenix.R.id.online_notify_id, startingNotification);
        }
        this.startingNotificationVisible = true;
        Debug.Printf("onStartCommand: intent is %s, flags %08x", intent != null ? "not null" : "null", Integer.valueOf(flags));
        Intent effectiveIntent = (flags & 1) != 0 ? null : intent;
        handleStartService(effectiveIntent);
        return 2;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        StringBuilder sbAppend = new StringBuilder().append("GridConnectionService: onUnbind called, connection state = ");
        SLGridConnection sLGridConnection = gridConnection;
        Intrinsics.checkNotNull(sLGridConnection);
        Debug.Log(sbAppend.append(sLGridConnection.getConnectionState()).toString());
        SLGridConnection sLGridConnection2 = gridConnection;
        Intrinsics.checkNotNull(sLGridConnection2);
        if (sLGridConnection2.getConnectionState() == SLGridConnection.ConnectionState.Idle) {
            Debug.Log("GridConnectionService: Stopping self because unbind and no clients are bound");
            stopCloudSync();
            stopSelf();
        }
        return super.onUnbind(intent);
    }

    public final void startVoice(VoiceLoginInfo voiceLoginInfo, UserManager userManager) {
        Intrinsics.checkNotNullParameter(voiceLoginInfo, "voiceLoginInfo");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        connectToWebRTC(voiceLoginInfo, userManager);
    }

    public final void stopVoice() {
        WebRTCVoiceClient it = this.webRTCVoiceClient;
        if (it != null) {
            it.logout();
            it.dispose();
        }
        this.webRTCVoiceClient = null;
    }

    public final void terminateVoiceCall(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        /* BUILD 9.162: terminating while ringing declines the
           incoming IM call (decline p2p voice POST); an
           established call disconnects as before. */
        try {
            java.util.UUID peerID =
                    chatterID.getOptionalChatterUUID();
            com.lumiyaviewer.lumiya.slproto.users.manager
                    .UserManager userManager =
                    chatterID.getUserManager();
            com.lumiyaviewer.lumiya.slproto.SLAgentCircuit circuit =
                    userManager != null
                    ? userManager.getActiveAgentCircuit() : null;
            if (peerID != null && circuit != null
                    && circuit.getModules() != null
                    && circuit.getModules().getVoice() != null
                    && circuit.getModules().getVoice()
                            .declineIncomingVoiceCallForPeer9162(
                                    peerID)) {
                return;
            }
        } catch (Exception e) {
            Debug.Warning(e);
        }
        WebRTCVoiceClient webRTCVoiceClient = this.webRTCVoiceClient;
        if (webRTCVoiceClient != null) {
            webRTCVoiceClient.terminateCall(chatterID);
        }
    }

    /* JADX INFO: compiled from: GridConnectionService.kt */
    @Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0017\u001a\u00020\bH\u0007J\n\u0010\u0018\u001a\u0004\u0018\u00010\u0012H\u0007J\b\u0010\u0019\u001a\u00020\u000fH\u0007J\u0010\u0010\u001a\u001a\u00020\u000b2\u0006\u0010\u001b\u001a\u00020\u001cH\u0002J\u0018\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020\u00162\u0006\u0010 \u001a\u00020\u000fH\u0007J\u0018\u0010!\u001a\u00020\u001e2\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082D¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0010\u001a\n\u0012\u0004\u0012\u00020\u0012\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/GridConnectionService$Companion;", "", "()V", "LOGIN_ACTION", "", "REQUEST_CODE_UNREAD_NOTIFY", "", "gridConnection", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "gridName", "notifyGroup", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationSettings;", "notifyLocalChat", "notifyPrivate", "onlineNotify", "", "serviceInstance", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/GridConnectionService;", "soundOnNotify", "visibleActivities", "", "Landroid/app/Activity;", "getGridConnection", "getServiceInstance", "hasVisibleActivities", "notifySettingsByType", "type", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "setActivityVisible", "", "activity", "visible", "startServiceCompat", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {

        /* JADX INFO: compiled from: GridConnectionService.kt */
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
                    iArr[NotificationType.Private.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void startServiceCompat(Context context, Intent intent) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(intent, "intent");
            ContextCompat.startForegroundService(context, intent);
        }

        @JvmStatic
        public final SLGridConnection getGridConnection() {
            if (GridConnectionService.gridConnection == null) {
                GridConnectionService.gridConnection = new SLGridConnection();
            }
            SLGridConnection sLGridConnection = GridConnectionService.gridConnection;
            Intrinsics.checkNotNull(sLGridConnection);
            return sLGridConnection;
        }

        @JvmStatic
        public final GridConnectionService getServiceInstance() {
            WeakReference weakReference = GridConnectionService.serviceInstance;
            if (weakReference != null) {
                return (GridConnectionService) weakReference.get();
            }
            return null;
        }

        @JvmStatic
        public final boolean hasVisibleActivities() {
            return !GridConnectionService.visibleActivities.isEmpty();
        }

        @JvmStatic
        public final void setActivityVisible(Activity activity, boolean visible) {
            Intrinsics.checkNotNullParameter(activity, "activity");
            Set set = GridConnectionService.visibleActivities;
            if (visible) {
                set.add(activity);
            } else {
                set.remove(activity);
            }
            GridConnectionService serviceInstance = getServiceInstance();
            if (serviceInstance != null) {
                serviceInstance.updateBackgroundState();
            }
            if (!GridConnectionService.visibleActivities.isEmpty() && GridConnectionService.gridConnection != null) {
                try {
                    SLGridConnection sLGridConnection = GridConnectionService.gridConnection;
                    Intrinsics.checkNotNull(sLGridConnection);
                    if (sLGridConnection.getConnectionState() == SLGridConnection.ConnectionState.Connected) {
                        SLGridConnection sLGridConnection2 = GridConnectionService.gridConnection;
                        Intrinsics.checkNotNull(sLGridConnection2);
                        sLGridConnection2.getAgentCircuit().UnpauseAgent();
                    }
                } catch (SLGridConnection.NotConnectedException e) {
                    e.printStackTrace();
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final NotificationSettings notifySettingsByType(NotificationType type) {
            switch (WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
                case 1:
                    return GridConnectionService.notifyGroup;
                case 2:
                    return GridConnectionService.notifyPrivate;
                default:
                    return GridConnectionService.notifyLocalChat;
            }
        }
    }

    static {
        Set<Activity> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        visibleActivities = setSynchronizedSet;
    }
}
