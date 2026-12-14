package com.lumiyaviewer.lumiya.ui.render;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.databinding.VolumePanelBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceAudioProperties;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: VolumePanelView.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000]\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010*\u0001\u001c\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\b\u0010$\u001a\u00020\u0015H\u0014J\b\u0010%\u001a\u00020\u0015H\u0014J\b\u0010&\u001a\u00020\u0015H\u0002J\b\u0010'\u001a\u00020\u0015H\u0002J\u0012\u0010(\u001a\u00020\u00152\b\u0010)\u001a\u0004\u0018\u00010\"H\u0002J\u0012\u0010*\u001a\u00020\u00072\b\u0010+\u001a\u0004\u0018\u00010\u0014H\u0002J\u0006\u0010,\u001a\u00020\u0015J\u0010\u0010-\u001a\u00020\u00152\b\u0010\u001f\u001a\u0004\u0018\u00010 J\b\u0010.\u001a\u00020\u0015H\u0002J\u0018\u0010/\u001a\u00020\u00152\u0006\u00100\u001a\u00020\u00142\u0006\u00101\u001a\u00020\u0007H\u0002R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R(\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u0015\u0018\u00010\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0017\"\u0004\b\u0018\u0010\u0019R\u000e\u0010\u001a\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u001dR\u000e\u0010\u001e\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001f\u001a\u0004\u0018\u00010 X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010!\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\"0\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/VolumePanelView;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/VolumePanelBinding;", "checkChangeListener", "Landroid/widget/CompoundButton$OnCheckedChangeListener;", "isPlayingMedia", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "", "musicPlayListener", "Lkotlin/Function1;", "", "", "getMusicPlayListener", "()Lkotlin/jvm/functions/Function1;", "setMusicPlayListener", "(Lkotlin/jvm/functions/Function1;)V", "playingSubscribed", "seekChangeListener", "com/lumiyaviewer/lumiya/ui/render/VolumePanelView$seekChangeListener$1", "Lcom/lumiyaviewer/lumiya/ui/render/VolumePanelView$seekChangeListener$1;", "updating", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "voiceAudioProperties", "Lcom/lumiyaviewer/lumiya/voice/common/messages/VoiceAudioProperties;", "voicePropsSubscribed", "onAttachedToWindow", "onDetachedFromWindow", "onMusicPlay", "onMusicStop", "onVoiceAudioProperties", "props", "percentOf", VrSettingsProviderContract.SETTING_VALUE_KEY, "refreshFromPreferences", "setUserManager", "updateMusicButtons", "writeVolume", "key", "percent", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VolumePanelView extends FrameLayout {
    private final VolumePanelBinding binding;
    private final CompoundButton.OnCheckedChangeListener checkChangeListener;
    private final SubscriptionData<SubscriptionSingleKey, Boolean> isPlayingMedia;
    private Function1<String, Unit> musicPlayListener;
    private boolean playingSubscribed;
    private final SeekBar.OnSeekBarChangeListener seekChangeListener;
    private boolean updating;
    private UserManager userManager;
    private final SubscriptionData<SubscriptionSingleKey, VoiceAudioProperties> voiceAudioProperties;
    private boolean voicePropsSubscribed;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public VolumePanelView(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public VolumePanelView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public VolumePanelView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ VolumePanelView(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Type inference failed for: r1v4, types: [com.lumiyaviewer.lumiya.ui.render.VolumePanelView$seekChangeListener$1] */
    public VolumePanelView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
        this.isPlayingMedia = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.VolumePanelView$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                VolumePanelView.isPlayingMedia$lambda$0(VolumePanelView.this, ((Boolean) obj).booleanValue());
            }
        }, null, 4, null);
        this.voiceAudioProperties = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.VolumePanelView$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                VolumePanelView.voiceAudioProperties$lambda$1(VolumePanelView.this, (VoiceAudioProperties) obj);
            }
        }, null, 4, null);
        this.checkChangeListener = new CompoundButton.OnCheckedChangeListener() { // from class: com.lumiyaviewer.lumiya.ui.render.VolumePanelView$$ExternalSyntheticLambda2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                VolumePanelView.checkChangeListener$lambda$2(VolumePanelView.this, compoundButton, z);
            }
        };
        this.seekChangeListener = new SeekBar.OnSeekBarChangeListener() { // from class: com.lumiyaviewer.lumiya.ui.render.VolumePanelView$seekChangeListener$1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                WebRTCVoiceClient client;
                Intrinsics.checkNotNullParameter(seekBar, "seekBar");
                if (fromUser && !VolumePanelView.this.updating) {
                    switch (seekBar.getId()) {
                        case R.id.ambient_volume_seek /* com.lumiyaviewer.lumiya.R.id.ambient_volume_seek */:
                            VolumePanelView.this.writeVolume("ambient_sound_volume", progress);
                            break;
                        case R.id.master_volume_seek /* com.lumiyaviewer.lumiya.R.id.master_volume_seek */:
                            VolumePanelView.this.writeVolume("master_sound_volume", progress);
                            break;
                        case R.id.music_volume_seek /* com.lumiyaviewer.lumiya.R.id.music_volume_seek */:
                            VolumePanelView.this.writeVolume("media_volume", progress);
                            break;
                        case R.id.voice_volume_seek /* com.lumiyaviewer.lumiya.R.id.voice_volume_seek */:
                            GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
                            if (serviceInstance != null && (client = serviceInstance.getWebRTCVoiceClient()) != null) {
                                // BUILD 9.23: float division -- int
                                // progress/max sent 0 for every
                                // position below full (voice slider
                                // dead, thumb snapped to 0 via the
                                // audio-properties callback).
                                client.setSpeakerVolume(progress / (float) seekBar.getMax());
                                break;
                            }
                            break;
                        case R.id.world_volume_seek /* com.lumiyaviewer.lumiya.R.id.world_volume_seek */:
                            VolumePanelView.this.writeVolume("world_sound_volume", progress);
                            break;
                    }
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                Intrinsics.checkNotNullParameter(seekBar, "seekBar");
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                Intrinsics.checkNotNullParameter(seekBar, "seekBar");
            }
        };
        LayoutInflater.from(context).inflate(R.layout.volume_panel, (ViewGroup) this, true);
        VolumePanelBinding volumePanelBindingBind = VolumePanelBinding.bind(getChildAt(0));
        Intrinsics.checkNotNullExpressionValue(volumePanelBindingBind, "bind(...)");
        this.binding = volumePanelBindingBind;
        this.binding.masterSoundCheck.setOnCheckedChangeListener(this.checkChangeListener);
        this.binding.worldSoundCheck.setOnCheckedChangeListener(this.checkChangeListener);
        this.binding.ambientSoundCheck.setOnCheckedChangeListener(this.checkChangeListener);
        this.binding.musicEnabledCheck.setOnCheckedChangeListener(this.checkChangeListener);
        this.binding.interfaceSoundCheck.setOnCheckedChangeListener(this.checkChangeListener);
        this.binding.voiceEnabledCheck.setOnCheckedChangeListener(this.checkChangeListener);
        if (this.binding.mediaEnabledCheck != null) {
            this.binding.mediaEnabledCheck.setOnCheckedChangeListener(this.checkChangeListener);
        }
        this.binding.masterVolumeSeek.setOnSeekBarChangeListener(this.seekChangeListener);
        this.binding.worldVolumeSeek.setOnSeekBarChangeListener(this.seekChangeListener);
        this.binding.ambientVolumeSeek.setOnSeekBarChangeListener(this.seekChangeListener);
        this.binding.musicVolumeSeek.setOnSeekBarChangeListener(this.seekChangeListener);
        this.binding.voiceVolumeSeek.setOnSeekBarChangeListener(this.seekChangeListener);
        this.binding.musicPlayButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.VolumePanelView$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VolumePanelView._init_$lambda$3(VolumePanelView.this, view);
            }
        });
        this.binding.musicStopButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.VolumePanelView$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VolumePanelView._init_$lambda$4(VolumePanelView.this, view);
            }
        });
        refreshFromPreferences();
    }

    public final Function1<String, Unit> getMusicPlayListener() {
        return this.musicPlayListener;
    }

    public final void setMusicPlayListener(Function1<String, Unit> function1) {
        this.musicPlayListener = function1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void isPlayingMedia$lambda$0(VolumePanelView this$0, boolean it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updateMusicButtons();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceAudioProperties$lambda$1(VolumePanelView this$0, VoiceAudioProperties data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceAudioProperties(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void checkChangeListener$lambda$2(VolumePanelView this$0, CompoundButton button, boolean checked) {
        String key;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.updating) {
            return;
        }
        switch (button.getId()) {
            case R.id.ambient_sound_check /* com.lumiyaviewer.lumiya.R.id.ambient_sound_check */:
                key = "ambient_sound_enabled";
                break;
            case R.id.interface_sound_check /* com.lumiyaviewer.lumiya.R.id.interface_sound_check */:
                key = "soundOnNotify";
                break;
            case R.id.master_sound_check /* com.lumiyaviewer.lumiya.R.id.master_sound_check */:
                key = "master_sound_enabled";
                break;
            case R.id.media_enabled_check /* com.lumiyaviewer.lumiya.R.id.media_enabled_check */:
                // BUILD 8.0-diag: the master web-media toggle
                // (Nessa's addendum) -- one preference, this
                // panel and the sound settings page.
                key = "enableMedia";
                break;
            case R.id.music_enabled_check /* com.lumiyaviewer.lumiya.R.id.music_enabled_check */:
                key = "music_enabled";
                break;
            case R.id.voice_enabled_check /* com.lumiyaviewer.lumiya.R.id.voice_enabled_check */:
                key = "enableVoice";
                break;
            case R.id.world_sound_check /* com.lumiyaviewer.lumiya.R.id.world_sound_check */:
                key = "world_sound_enabled";
                break;
            default:
                return;
        }
        LumiyaApp.INSTANCE.getDefaultSharedPreferences().edit().putBoolean(key, checked).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$3(VolumePanelView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onMusicPlay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$4(VolumePanelView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onMusicStop();
    }

    public final void setUserManager(UserManager userManager) {
        this.userManager = userManager;
        if (userManager != null && !this.voicePropsSubscribed) {
            this.voiceAudioProperties.subscribe(userManager.getVoiceAudioProperties(), SubscriptionSingleKey.Value);
            this.voicePropsSubscribed = true;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!this.playingSubscribed) {
            this.isPlayingMedia.subscribe(StreamingMediaService.isPlayingMedia, SubscriptionSingleKey.Value);
            this.playingSubscribed = true;
        }
        updateMusicButtons();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        if (this.playingSubscribed) {
            this.isPlayingMedia.unsubscribe();
            this.playingSubscribed = false;
        }
        if (this.voicePropsSubscribed) {
            this.voiceAudioProperties.unsubscribe();
            this.voicePropsSubscribed = false;
        }
        super.onDetachedFromWindow();
    }

    public final void refreshFromPreferences() {
        SharedPreferences prefs = LumiyaApp.INSTANCE.getDefaultSharedPreferences();
        // BUILD 9.23: finally-reset -- a throw mid-refresh
        // (e.g. a pref of the wrong type) used to leave
        // updating=true forever, silently deadening every
        // slider and checkbox in the panel.
        this.updating = true;
        try {
        this.binding.masterSoundCheck.setChecked(prefs.getBoolean("master_sound_enabled", true));
        this.binding.masterVolumeSeek.setProgress(percentOf(prefs.getString("master_sound_volume", "100")));
        this.binding.worldSoundCheck.setChecked(prefs.getBoolean("world_sound_enabled", true));
        this.binding.worldVolumeSeek.setProgress(percentOf(prefs.getString("world_sound_volume", "100")));
        this.binding.ambientSoundCheck.setChecked(prefs.getBoolean("ambient_sound_enabled", true));
        this.binding.ambientVolumeSeek.setProgress(percentOf(prefs.getString("ambient_sound_volume", "100")));
        this.binding.musicEnabledCheck.setChecked(prefs.getBoolean("music_enabled", true));
        this.binding.musicVolumeSeek.setProgress(percentOf(prefs.getString("media_volume", "100")));
        this.binding.interfaceSoundCheck.setChecked(prefs.getBoolean("soundOnNotify", true));
        this.binding.voiceEnabledCheck.setChecked(prefs.getBoolean("enableVoice", false));
        // BUILD 8.0-diag: the web-media toggle (default ON).
        // Null-guarded: resource sets older than this build
        // (the rig's) have no media row.
        if (this.binding.mediaEnabledCheck != null) {
            this.binding.mediaEnabledCheck.setChecked(prefs.getBoolean("enableMedia", true));
        }
        } finally {
            this.updating = false;
        }
        updateMusicButtons();
    }

    private final int percentOf(String value) {
        Integer intOrNull;
        return RangesKt.coerceIn((value == null || (intOrNull = StringsKt.toIntOrNull(value)) == null) ? 100 : intOrNull.intValue(), 0, 100);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void writeVolume(String key, int percent) {
        LumiyaApp.INSTANCE.getDefaultSharedPreferences().edit().putString(key, String.valueOf(RangesKt.coerceIn(percent, 0, 100))).apply();
    }

    private final void onVoiceAudioProperties(VoiceAudioProperties props) {
        if (props == null) {
            return;
        }
        this.updating = true;
        this.binding.voiceVolumeSeek.setProgress(RangesKt.coerceIn(Math.round(props.speakerVolume * this.binding.voiceVolumeSeek.getMax()), 0, this.binding.voiceVolumeSeek.getMax()));
        this.updating = false;
    }

    private final void updateMusicButtons() {
        boolean playing = Intrinsics.areEqual((Object) this.isPlayingMedia.getData(), (Object) true);
        this.binding.musicPlayButton.setVisibility(playing ? 8 : 0);
        this.binding.musicStopButton.setVisibility(playing ? 0 : 8);
    }

    private final void onMusicPlay() {
        String url;
        Function1<? super String, Unit> function1;
        ParcelData parcelDataValue;
        UserManager manager = this.userManager;
        if (manager == null) {
            return;
        }
        if (!this.binding.musicEnabledCheck.isChecked()) {
            LumiyaApp.INSTANCE.getDefaultSharedPreferences().edit().putBoolean("music_enabled", true).apply();
            this.updating = true;
            this.binding.musicEnabledCheck.setChecked(true);
            this.updating = false;
        }
        CurrentLocationInfo currentLocationInfoSnapshot = manager.getCurrentLocationInfoSnapshot();
        if (currentLocationInfoSnapshot == null || (parcelDataValue = currentLocationInfoSnapshot.getParcelDataValue()) == null || (url = parcelDataValue.getMediaURL()) == null) {
            url = "";
        }
        if ((url.length() > 0) && (function1 = this.musicPlayListener) != null) {
            function1.invoke(url);
        }
        StreamingMediaService.Companion companion = StreamingMediaService.INSTANCE;
        Context context = getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        companion.startStreamingMediaService(context, manager);
    }

    private final void onMusicStop() {
        Intent intent = new Intent(getContext(), (Class<?>) StreamingMediaService.class);
        intent.setAction("com.lumiyaviewer.lumiya.ACTION_STOP_MEDIA");
        StreamingMediaService.Companion companion = StreamingMediaService.INSTANCE;
        Context context = getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        companion.startServiceCompat(context, intent);
    }
}
