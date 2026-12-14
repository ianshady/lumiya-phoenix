package com.lumiyaviewer.lumiya;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.compat.PlatformCompat;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.media.AudioIntentReceiver;
import com.lumiyaviewer.lumiya.media.AudioManagerWrapper;
import com.lumiyaviewer.lumiya.media.MediaPlayerWrapper;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.media.StreamingMediaActivity;
import com.lumiyaviewer.lumiya.ui.notify.NotificationChannels;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: StreamingMediaService.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000p\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\n\u0018\u0000 /2\u00020\u0001:\u0002./B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0017\u001a\u00020\u0018H\u0002J\u000e\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001cJ\u0012\u0010\u001d\u001a\u00020\u001a2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0002J\u0014\u0010 \u001a\u0004\u0018\u00010!2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0016J\b\u0010\"\u001a\u00020\u001aH\u0016J\b\u0010#\u001a\u00020\u001aH\u0016J\u0010\u0010$\u001a\u00020\u001a2\u0006\u0010%\u001a\u00020&H\u0007J\"\u0010'\u001a\u00020\u001c2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001f2\u0006\u0010(\u001a\u00020\u001c2\u0006\u0010)\u001a\u00020\u001cH\u0016J\b\u0010*\u001a\u00020\u001aH\u0002J\b\u0010+\u001a\u00020\u001aH\u0002J\b\u0010,\u001a\u00020\u001aH\u0002J\b\u0010-\u001a\u00020\u001aH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00060"}, d2 = {"Lcom/lumiyaviewer/lumiya/StreamingMediaService;", "Landroid/app/Service;", "()V", "audioManagerWrapper", "Lcom/lumiyaviewer/lumiya/media/AudioManagerWrapper;", "isPausedForTransientLoss", "", "lastActiveAgentUUID", "Ljava/util/UUID;", "lastLocationDesc", "", "lastLocationName", "lastParcelData", "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "lastURL", "mHandler", "Lcom/lumiyaviewer/lumiya/StreamingMediaService$AudioFocusChangeHandler;", "mediaWrapper", "Lcom/lumiyaviewer/lumiya/media/MediaPlayerWrapper;", "noisyReceiver", "Lcom/lumiyaviewer/lumiya/media/AudioIntentReceiver;", "notify", "Landroid/app/Notification;", "effectiveMusicVolume", "", "handleAudioFocusChange", "", "focusChange", "", "handleStartService", "intent", "Landroid/content/Intent;", "onBind", "Landroid/os/IBinder;", "onCreate", "onDestroy", "onGlobalOptionsChanged", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "onStartCommand", "flags", "startId", "safeRegisterReceiver", "safeUnregisterReceiver", "showNotification", "stopServiceAndMedia", "AudioFocusChangeHandler", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class StreamingMediaService extends Service {
    public static final String LOCATION_DESC_KEY = "location_desc";
    public static final String LOCATION_NAME_KEY = "location_name";
    public static final String MEDIA_URL_KEY = "media_url";
    private static final int MSG_ON_AUDIO_FOCUS_CHANGE = 100;
    private AudioManagerWrapper audioManagerWrapper;
    private boolean isPausedForTransientLoss;
    // Build 9.24: steady-state duck tracking. Firestorm has no
    // voice ducking at all (music gain is independent of voice),
    // so a duck request while our own voice session is active is
    // ignored rather than applied. External duck requests (e.g.
    // a navigation prompt) still duck, once, relative to the
    // slider volume, until focus gain restores it.
    private boolean isDuckedForFocusLoss;
    private UUID lastActiveAgentUUID;
    private ParcelData lastParcelData;
    private Notification notify;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final SubscriptionSingleDataPool<Boolean> isPlayingMedia = new SubscriptionSingleDataPool<>();
    private AudioIntentReceiver noisyReceiver = new AudioIntentReceiver();
    private MediaPlayerWrapper mediaWrapper = new MediaPlayerWrapper();
    private String lastURL = "";
    private String lastLocationName = "";
    private String lastLocationDesc = "";
    private final AudioFocusChangeHandler mHandler = new AudioFocusChangeHandler(this);

    @JvmStatic
    public static final void startServiceCompat(Context context, Intent intent) {
        INSTANCE.startServiceCompat(context, intent);
    }

    @JvmStatic
    public static final void startStreamingMediaService(Context context, UserManager userManager) {
        INSTANCE.startStreamingMediaService(context, userManager);
    }

    @JvmStatic
    public static final void stopStreamingMediaService(Context context) {
        INSTANCE.stopStreamingMediaService(context);
    }

    /* JADX INFO: compiled from: StreamingMediaService.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016R\u001c\u0010\u0005\u001a\u0010\u0012\f\u0012\n \u0007*\u0004\u0018\u00010\u00030\u00030\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/StreamingMediaService$AudioFocusChangeHandler;", "Landroid/os/Handler;", NotificationCompat.CATEGORY_SERVICE, "Lcom/lumiyaviewer/lumiya/StreamingMediaService;", "(Lcom/lumiyaviewer/lumiya/StreamingMediaService;)V", "streamingMediaService", "Ljava/lang/ref/WeakReference;", "kotlin.jvm.PlatformType", "handleMessage", "", "message", "Landroid/os/Message;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AudioFocusChangeHandler extends Handler {
        private final WeakReference<StreamingMediaService> streamingMediaService;

        public AudioFocusChangeHandler(StreamingMediaService service) {
            Intrinsics.checkNotNullParameter(service, "service");
            this.streamingMediaService = new WeakReference<>(service);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            StreamingMediaService streamingMediaService;
            Intrinsics.checkNotNullParameter(message, "message");
            if (message.what == 100 && (streamingMediaService = this.streamingMediaService.get()) != null) {
                streamingMediaService.handleAudioFocusChange(message.arg1);
            }
        }
    }

    private final float effectiveMusicVolume() {
        GlobalOptions options = GlobalOptions.INSTANCE.getInstance();
        if (options.musicEnabled && options.masterSoundEnabled) {
            return RangesKt.coerceIn(options.mediaVolume * options.masterSoundVolume, 0.0f, 1.0f);
        }
        return 0.0f;
    }

    // The single volume every writer applies: slider volume,
    // ducked only by a tracked external focus loss and never
    // while voice is active. Routing options changes through
    // here stops a pref write from unducking mid-duck (one of
    // the writers that could fight the duck before 9.24).
    private final float appliedMusicVolume() {
        float volume = effectiveMusicVolume();
        if (this.isDuckedForFocusLoss
                && !GlobalOptions.INSTANCE.getInstance().voiceEnabled) {
            volume *= 0.2f;
        }
        return volume;
    }

    private final void applyMusicVolume() {
        this.mediaWrapper.setVolume(appliedMusicVolume());
    }

    @EventHandler
    public final void onGlobalOptionsChanged(GlobalOptions.GlobalOptionsChangedEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        if (!GlobalOptions.INSTANCE.getInstance().musicEnabled) {
            stopServiceAndMedia();
        } else {
            if (GlobalOptions.INSTANCE.getInstance().voiceEnabled) {
                // Voice just turned on (or is on): any duck in
                // force ends here, once, and stays ended.
                this.isDuckedForFocusLoss = false;
            }
            applyMusicVolume();
        }
    }

    public final void handleAudioFocusChange(int focusChange) {
        Debug.Log("StreamingMediaService: focusChange = " + focusChange);
        switch (focusChange) {
            case -3:
                if (GlobalOptions.INSTANCE.getInstance().voiceEnabled) {
                    // Own voice session: Firestorm parity is no
                    // duck. Repeated duck requests (voice
                    // activity cycling the system duck) must not
                    // move the stream volume at all.
                    this.isDuckedForFocusLoss = false;
                } else {
                    this.isDuckedForFocusLoss = true;
                }
                applyMusicVolume();
                break;
            case -2:
                this.isPausedForTransientLoss = true;
                this.mediaWrapper.pause();
                break;
            case -1:
                this.isPausedForTransientLoss = false;
                this.isDuckedForFocusLoss = false;
                isPlayingMedia.setData(SubscriptionSingleKey.Value, false);
                this.mediaWrapper.stop();
                AudioManagerWrapper audioManagerWrapper = this.audioManagerWrapper;
                if (audioManagerWrapper != null) {
                    audioManagerWrapper.abandonAudioFocus();
                }
                safeUnregisterReceiver();
                stopForeground(1);
                this.notify = null;
                stopSelf();
                break;
            case 1:
                this.isDuckedForFocusLoss = false;
                applyMusicVolume();
                if (this.isPausedForTransientLoss) {
                    this.mediaWrapper.resume();
                    this.isPausedForTransientLoss = false;
                }
                break;
        }
    }

    private final void stopServiceAndMedia() {
        this.isPausedForTransientLoss = false;
        this.isDuckedForFocusLoss = false;
        isPlayingMedia.setData(SubscriptionSingleKey.Value, false);
        this.mediaWrapper.stop();
        AudioManagerWrapper audioManagerWrapper = this.audioManagerWrapper;
        if (audioManagerWrapper != null) {
            audioManagerWrapper.abandonAudioFocus();
        }
        safeUnregisterReceiver();
        stopForeground(1);
        this.notify = null;
        stopSelf();
    }

    private final void handleStartService(Intent intent) {
        if (intent != null) {
            String stringExtra = intent.getStringExtra(MEDIA_URL_KEY);
            if (stringExtra == null) {
                stringExtra = "";
            }
            this.lastURL = stringExtra;
            String stringExtra2 = intent.getStringExtra(LOCATION_NAME_KEY);
            if (stringExtra2 == null) {
                stringExtra2 = "";
            }
            this.lastLocationName = stringExtra2;
            String stringExtra3 = intent.getStringExtra(LOCATION_DESC_KEY);
            if (stringExtra3 == null) {
                stringExtra3 = "";
            }
            this.lastLocationDesc = stringExtra3;
            ParcelData parcelData = null;
            if (intent.hasExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY)) {
                Serializable serializableExtra = intent.getSerializableExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY);
                if (serializableExtra instanceof ParcelData) {
                    parcelData = (ParcelData) serializableExtra;
                }
            }
            this.lastParcelData = parcelData;
            this.lastActiveAgentUUID = ActivityUtils.getActiveAgentID(intent);
        }
        showNotification();
        if (intent == null) {
            stopServiceAndMedia();
            return;
        }
        String action = intent.getAction();
        String action2 = action != null ? action : "";
        if (!Intrinsics.areEqual(action2, "com.lumiyaviewer.lumiya.ACTION_PLAY_MEDIA")) {
            stopServiceAndMedia();
            return;
        }
        if (!GlobalOptions.INSTANCE.getInstance().musicEnabled) {
            stopServiceAndMedia();
            return;
        }
        String url = this.lastURL;
        Debug.Log("StreamingMediaService: service is started, playing " + url);
        if (this.audioManagerWrapper != null) {
            AudioManagerWrapper audioManagerWrapper = this.audioManagerWrapper;
            Intrinsics.checkNotNull(audioManagerWrapper);
            if (!audioManagerWrapper.requestAudioFocus()) {
                stopServiceAndMedia();
                return;
            }
        }
        safeRegisterReceiver();
        isPlayingMedia.setData(SubscriptionSingleKey.Value, true);
        this.isDuckedForFocusLoss = false;
        applyMusicVolume();
        this.mediaWrapper.play(url);
    }

    private final void safeRegisterReceiver() {
        try {
            registerReceiver(this.noisyReceiver, new IntentFilter("android.media.AUDIO_BECOMING_NOISY"));
        } catch (Exception e) {
            Debug.Log("StreamingMediaService: Failed to register noisy receiver");
        }
    }

    private final void safeUnregisterReceiver() {
        try {
            unregisterReceiver(this.noisyReceiver);
        } catch (Exception e) {
            Debug.Log("StreamingMediaService: Failed to unregister noisy receiver");
        }
    }

    private final void showNotification() {
        PendingIntent stopIntent = PlatformCompat.getService(this, 0, new Intent(this, (Class<?>) StreamingMediaService.class), 1073741824);
        Intent openIntent = new Intent(this, (Class<?>) StreamingMediaActivity.class);
        ActivityUtils.setActiveAgentID(openIntent, this.lastActiveAgentUUID);
        openIntent.putExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY, this.lastParcelData);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, NotificationChannels.INSTANCE.getInstance().getChannelName(NotificationChannels.Channel.MediaPlayback));
        builder.setSmallIcon(com.lumiyaviewer.lumiya.phoenix.R.drawable.ic_playing_media).setContentTitle("Playing media").setContentText(this.lastLocationName).setDefaults(0).setOngoing(true).setContentIntent(PlatformCompat.getActivity(this, 0, openIntent, SLMoveEvents.AGENT_CONTROL_AWAY)).addAction(com.lumiyaviewer.lumiya.phoenix.R.drawable.icon_material_stop, "Stop", stopIntent).setDeleteIntent(stopIntent).setOnlyAlertOnce(true);
        Notification notification = builder.build();
        Intrinsics.checkNotNullExpressionValue(notification, "build(...)");
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(com.lumiyaviewer.lumiya.phoenix.R.id.media_notify_id, notification, 2);
        } else {
            startForeground(com.lumiyaviewer.lumiya.phoenix.R.id.media_notify_id, notification);
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.audioManagerWrapper = new AudioManagerWrapper(this);
        AudioManagerWrapper audioManagerWrapper = this.audioManagerWrapper;
        Intrinsics.checkNotNull(audioManagerWrapper);
        audioManagerWrapper.setHandler(this.mHandler, 100);
        EventBus.INSTANCE.getInstance().subscribe(this, null, this.mHandler);
    }

    @Override // android.app.Service
    public void onDestroy() {
        EventBus.INSTANCE.getInstance().unsubscribe(this);
        this.mediaWrapper.release();
        AudioManagerWrapper audioManagerWrapper = this.audioManagerWrapper;
        if (audioManagerWrapper != null) {
            audioManagerWrapper.abandonAudioFocus();
        }
        safeUnregisterReceiver();
        stopForeground(1);
        this.notify = null;
        isPlayingMedia.setData(SubscriptionSingleKey.Value, false);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        handleStartService(intent);
        return 2;
    }

    /* JADX INFO: compiled from: StreamingMediaService.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0007J\u001a\u0010\u0012\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0007J\u0010\u0010\u0015\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/StreamingMediaService$Companion;", "", "()V", "LOCATION_DESC_KEY", "", "LOCATION_NAME_KEY", "MEDIA_URL_KEY", "MSG_ON_AUDIO_FOCUS_CHANGE", "", "isPlayingMedia", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleDataPool;", "", "startServiceCompat", "", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "startStreamingMediaService", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "stopStreamingMediaService", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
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
        public final void stopStreamingMediaService(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            if (Intrinsics.areEqual((Object) StreamingMediaService.isPlayingMedia.getData(), (Object) true)) {
                Debug.Log("StreamingMediaService: stop requested (logout teardown)");
                Intent intent = new Intent(context, (Class<?>) StreamingMediaService.class);
                intent.setAction("com.lumiyaviewer.lumiya.ACTION_STOP_MEDIA");
                startServiceCompat(context, intent);
            }
        }

        @JvmStatic
        public final void startStreamingMediaService(Context context, UserManager userManager) {
            CurrentLocationInfo locationInfo;
            ParcelData parcelData;
            Intrinsics.checkNotNullParameter(context, "context");
            if (userManager == null || (locationInfo = userManager.getCurrentLocationInfoSnapshot()) == null || (parcelData = locationInfo.getParcelDataValue()) == null) {
                return;
            }
            String mediaURL = parcelData.getMediaURL();
            if (Strings.isNullOrEmpty(mediaURL)) {
                return;
            }
            Intent intent = new Intent(context, (Class<?>) StreamingMediaService.class);
            intent.setAction("com.lumiyaviewer.lumiya.ACTION_PLAY_MEDIA");
            ActivityUtils.setActiveAgentID(intent, userManager.getUserID());
            intent.putExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY, parcelData);
            intent.putExtra(StreamingMediaService.MEDIA_URL_KEY, mediaURL);
            intent.putExtra(StreamingMediaService.LOCATION_NAME_KEY, parcelData.getName());
            startServiceCompat(context, intent);
        }
    }
}
