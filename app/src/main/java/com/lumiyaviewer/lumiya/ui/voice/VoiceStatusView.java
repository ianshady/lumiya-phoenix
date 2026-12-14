package com.lumiyaviewer.lumiya.ui.voice;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import androidx.core.content.ContextCompat;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.databinding.VoiceStatusBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.render.OnHoverListenerCompat;
import com.lumiyaviewer.lumiya.voice.common.messages.VoiceAudioProperties;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceAudioDevice;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceBluetoothState;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VoiceStatusView.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000p\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0018*\u0002\u0015$\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\u0006\u0010&\u001a\u00020'J\u000e\u0010(\u001a\u00020'2\u0006\u0010)\u001a\u00020*J\u0006\u0010+\u001a\u00020'J\b\u0010,\u001a\u00020'H\u0002J\b\u0010-\u001a\u00020'H\u0002J\b\u0010.\u001a\u00020'H\u0002J\u000e\u0010/\u001a\u00020'2\u0006\u00100\u001a\u00020 J\b\u00101\u001a\u00020'H\u0002J\u000e\u00102\u001a\u00020'2\u0006\u00103\u001a\u00020\"J\b\u00104\u001a\u00020'H\u0002J\b\u00105\u001a\u00020'H\u0002J\b\u00106\u001a\u00020'H\u0002J\b\u00107\u001a\u00020'H\u0002J\u000e\u00108\u001a\u00020'2\u0006\u0010\u0010\u001a\u00020\u0011J\u0010\u00109\u001a\u00020'2\b\u0010\u0012\u001a\u0004\u0018\u00010\u000bJ\u0006\u0010:\u001a\u00020'J\u0010\u0010;\u001a\u00020'2\b\u0010<\u001a\u0004\u0018\u00010\u0018J\u000e\u0010=\u001a\u00020'2\u0006\u0010>\u001a\u00020\u0011J\u000e\u0010?\u001a\u00020'2\u0006\u0010>\u001a\u00020\u0011J\u0014\u0010@\u001a\u00020'2\n\b\u0002\u0010A\u001a\u0004\u0018\u00010\"H\u0002R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0016R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00020\u001f\u0012\u0004\u0012\u00020 0\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010!\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\"0\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010#\u001a\u00020$X\u0082\u0004¢\u0006\u0004\n\u0002\u0010%¨\u0006B"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/voice/VoiceStatusView;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "activeChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "activeChatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/VoiceStatusBinding;", "canConnect", "", ChatterFragment.CHATTER_ID_KEY, "hoverEnabled", "onActiveSpeakerNameUpdated", "com/lumiyaviewer/lumiya/ui/voice/VoiceStatusView$onActiveSpeakerNameUpdated$1", "Lcom/lumiyaviewer/lumiya/ui/voice/VoiceStatusView$onActiveSpeakerNameUpdated$1;", "onCallButtonListener", "Landroid/view/View$OnClickListener;", "showActiveChatterName", "showWhenInactive", "speakerNameRetriever", "updatingAudioVolume", "voiceAudioProperties", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/voice/common/messages/VoiceAudioProperties;", "voiceChatInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "volumeChangeListener", "com/lumiyaviewer/lumiya/ui/voice/VoiceStatusView$volumeChangeListener$1", "Lcom/lumiyaviewer/lumiya/ui/voice/VoiceStatusView$volumeChangeListener$1;", "disableMic", "", "enableHover", "hoverListenerCompat", "Lcom/lumiyaviewer/lumiya/ui/render/OnHoverListenerCompat;", "hideBackground", "initializeControls", "onLoudspeakerButton", "onVoiceAnswerButton", "onVoiceAudioProperties", "props", "onVoiceBluetoothButton", "onVoiceChatInfo", "info", "onVoiceMicOffButton", "onVoiceMicOnButton", "onVoiceStatusCardClick", "onVoiceTerminateButton", "setCanConnect", "setChatterID", "setLightTheme", "setOnCallButtonListener", "listener", "setShowActiveChatterName", "show", "setShowWhenInactive", "updateVoiceState", "data", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VoiceStatusView extends FrameLayout {
    private ChatterID activeChatterID;
    private ChatterNameRetriever activeChatterNameRetriever;
    private VoiceStatusBinding binding;
    private boolean canConnect;
    private ChatterID chatterID;
    private boolean hoverEnabled;
    private final ChatterNameRetriever.OnChatterNameUpdated onActiveSpeakerNameUpdated;
    private View.OnClickListener onCallButtonListener;
    private boolean showActiveChatterName;
    private boolean showWhenInactive;
    private ChatterNameRetriever speakerNameRetriever;
    private boolean updatingAudioVolume;
    private final SubscriptionData<SubscriptionSingleKey, VoiceAudioProperties> voiceAudioProperties;
    private final SubscriptionData<ChatterID, VoiceChatInfo> voiceChatInfo;
    private final SeekBar.OnSeekBarChangeListener volumeChangeListener;

    /* JADX INFO: compiled from: VoiceStatusView.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;

        static {
            int[] iArr = new int[VoiceChatInfo.VoiceChatState.values().length];
            try {
                iArr[VoiceChatInfo.VoiceChatState.Active.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[VoiceChatInfo.VoiceChatState.Connecting.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[VoiceChatInfo.VoiceChatState.Ringing.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[VoiceBluetoothState.values().length];
            try {
                iArr2[VoiceBluetoothState.Active.ordinal()] = 1;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr2[VoiceBluetoothState.Connecting.ordinal()] = 2;
            } catch (NoSuchFieldError e5) {
            }
            $EnumSwitchMapping$1 = iArr2;
        }
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public VoiceStatusView(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public VoiceStatusView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public VoiceStatusView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ VoiceStatusView(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? 0 : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Type inference failed for: r1v3, types: [com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$onActiveSpeakerNameUpdated$1] */
    /* JADX WARN: Type inference failed for: r1v4, types: [com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$volumeChangeListener$1] */
    public VoiceStatusView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
        this.voiceAudioProperties = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                VoiceStatusView.voiceAudioProperties$lambda$0(VoiceStatusView.this, (VoiceAudioProperties) obj);
            }
        }, null, 4, null);
        this.voiceChatInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                VoiceStatusView.voiceChatInfo$lambda$1(VoiceStatusView.this, (VoiceChatInfo) obj);
            }
        }, null, 4, null);
        this.onActiveSpeakerNameUpdated = new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$onActiveSpeakerNameUpdated$1
            @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
            public void onChatterNameUpdated(ChatterNameRetriever retriever) {
                Intrinsics.checkNotNullParameter(retriever, "retriever");
                Debug.Printf("Voice: chatter name updated: %s", retriever.getResolvedName());
                VoiceStatusView.updateVoiceState$default(VoiceStatusView.this, null, 1, null);
            }
        };
        this.volumeChangeListener = new SeekBar.OnSeekBarChangeListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$volumeChangeListener$1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                WebRTCVoiceClient client;
                Intrinsics.checkNotNullParameter(seekBar, "seekBar");
                if (fromUser && !VoiceStatusView.this.updatingAudioVolume) {
                    // BUILD 9.23: float division (see
                    // VolumePanelView) -- int division sent 0
                    // below full scale.
                    float volume = progress / (float) seekBar.getMax();
                    GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
                    if (serviceInstance == null || (client = serviceInstance.getWebRTCVoiceClient()) == null) {
                        return;
                    }
                    client.setSpeakerVolume(volume);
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
        LayoutInflater.from(context).inflate(R.layout.voice_status, (ViewGroup) this, true);
        initializeControls();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceAudioProperties$lambda$0(VoiceStatusView this$0, VoiceAudioProperties data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceAudioProperties(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceChatInfo$lambda$1(VoiceStatusView this$0, VoiceChatInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceChatInfo(data);
    }

    private final void initializeControls() {
        VoiceStatusBinding voiceStatusBindingBind = VoiceStatusBinding.bind(getChildAt(0));
        Intrinsics.checkNotNullExpressionValue(voiceStatusBindingBind, "bind(...)");
        this.binding = voiceStatusBindingBind;
        VoiceStatusBinding voiceStatusBinding = this.binding;
        VoiceStatusBinding voiceStatusBinding2 = null;
        if (voiceStatusBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding = null;
        }
        voiceStatusBinding.voiceAnswerButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$2(VoiceStatusView.this, view);
            }
        });
        VoiceStatusBinding voiceStatusBinding3 = this.binding;
        if (voiceStatusBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding3 = null;
        }
        voiceStatusBinding3.voiceBluetoothButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$3(VoiceStatusView.this, view);
            }
        });
        VoiceStatusBinding voiceStatusBinding4 = this.binding;
        if (voiceStatusBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding4 = null;
        }
        voiceStatusBinding4.voiceLoudspeakerButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$4(VoiceStatusView.this, view);
            }
        });
        VoiceStatusBinding voiceStatusBinding5 = this.binding;
        if (voiceStatusBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding5 = null;
        }
        voiceStatusBinding5.voiceMicOffButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$5(VoiceStatusView.this, view);
            }
        });
        VoiceStatusBinding voiceStatusBinding6 = this.binding;
        if (voiceStatusBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding6 = null;
        }
        voiceStatusBinding6.voiceMicOnButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$6(VoiceStatusView.this, view);
            }
        });
        VoiceStatusBinding voiceStatusBinding7 = this.binding;
        if (voiceStatusBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding7 = null;
        }
        voiceStatusBinding7.voiceStatusCardView.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$7(VoiceStatusView.this, view);
            }
        });
        VoiceStatusBinding voiceStatusBinding8 = this.binding;
        if (voiceStatusBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding8 = null;
        }
        voiceStatusBinding8.voiceTerminateButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                VoiceStatusView.initializeControls$lambda$8(VoiceStatusView.this, view);
            }
        });
        updateVoiceState$default(this, null, 1, null);
        VoiceStatusBinding voiceStatusBinding9 = this.binding;
        if (voiceStatusBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            voiceStatusBinding2 = voiceStatusBinding9;
        }
        voiceStatusBinding2.voiceSpeakerVolumeControl.setOnSeekBarChangeListener(this.volumeChangeListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$2(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceAnswerButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$3(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceBluetoothButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$4(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onLoudspeakerButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$5(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceMicOffButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$6(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceMicOnButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$7(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceStatusCardClick();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initializeControls$lambda$8(VoiceStatusView this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceTerminateButton();
    }

    public final void onVoiceAudioProperties(VoiceAudioProperties props) {
        Intrinsics.checkNotNullParameter(props, "props");
        Debug.Printf("Voice: voice audio properties updated, bluetooth state %s", props.bluetoothState);
        updateVoiceState$default(this, null, 1, null);
    }

    public final void onVoiceChatInfo(VoiceChatInfo info) {
        Intrinsics.checkNotNullParameter(info, "info");
        updateVoiceState(info);
    }

    static /* synthetic */ void updateVoiceState$default(VoiceStatusView voiceStatusView, VoiceChatInfo voiceChatInfo, int i, Object obj) {
        if ((i & 1) != 0) {
            voiceChatInfo = voiceStatusView.voiceChatInfo.getData();
        }
        voiceStatusView.updateVoiceState(voiceChatInfo);
    }

    /* JADX WARN: Code duplicated, block: B:211:0x036a  */
    /* JADX WARN: Code duplicated, block: B:213:0x036e  */
    /* JADX WARN: Code duplicated, block: B:53:0x00b0  */
    /* JADX WARN: Code duplicated, block: B:55:0x00b4  */
    /* JADX WARN: Code duplicated, block: B:58:0x00c1  */
    /* JADX WARN: Code duplicated, block: B:61:0x00ce  */
    /* JADX WARN: Code duplicated, block: B:64:0x00dc  */
    /* JADX WARN: Code duplicated, block: B:65:0x00df  */
    /* JADX WARN: Code duplicated, block: B:67:0x00e2  */
    /* JADX WARN: Code duplicated, block: B:70:0x00e9  */
    /* JADX WARN: Code duplicated, block: B:73:0x00f7  */
    /* JADX WARN: Code duplicated, block: B:74:0x00fa  */
    /* JADX WARN: Code duplicated, block: B:76:0x00fd  */
    /* JADX WARN: Code duplicated, block: B:88:0x0143  */
    private final void updateVoiceState(VoiceChatInfo data) {
        int btUnderline;
        ChatterNameRetriever chatterNameRetriever;
        ChatterNameRetriever chatterNameRetriever2;
        String string;
        VoiceStatusBinding voiceStatusBinding;
        VoiceStatusBinding voiceStatusBinding2;
        VoiceStatusBinding voiceStatusBinding3;
        Drawable drawable;
        AnimationDrawable animationDrawable;
        VoiceStatusBinding voiceStatusBinding4;
        Drawable drawable2;
        AnimationDrawable animationDrawable2;
        String resolvedName;
        Debug.Printf("VoiceStatusView: voice state %s", data);
        ChatterID.ChatterIDUser newActiveChatterID = null;
        VoiceStatusBinding voiceStatusBinding5 = null;
        if (data == null || data.getState() == VoiceChatInfo.VoiceChatState.None) {
            VoiceStatusBinding voiceStatusBinding6 = this.binding;
            if (voiceStatusBinding6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding6 = null;
            }
            voiceStatusBinding6.voiceStatusControls.setVisibility(8);
            if (this.showWhenInactive) {
                setVisibility(0);
                VoiceStatusBinding voiceStatusBinding7 = this.binding;
                if (voiceStatusBinding7 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding7 = null;
                }
                voiceStatusBinding7.voiceStatusText.setText(R.string.voice_not_connected);
                if (this.canConnect) {
                    VoiceStatusBinding voiceStatusBinding8 = this.binding;
                    if (voiceStatusBinding8 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding8 = null;
                    }
                    voiceStatusBinding8.voiceStatusSmallText.setText(R.string.voice_tap_to_connect);
                    VoiceStatusBinding voiceStatusBinding9 = this.binding;
                    if (voiceStatusBinding9 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding9 = null;
                    }
                    voiceStatusBinding9.voiceStatusSmallText.setVisibility(0);
                } else {
                    VoiceStatusBinding voiceStatusBinding10 = this.binding;
                    if (voiceStatusBinding10 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding10 = null;
                    }
                    voiceStatusBinding10.voiceStatusSmallText.setVisibility(8);
                }
                VoiceStatusBinding voiceStatusBinding11 = this.binding;
                if (voiceStatusBinding11 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding11 = null;
                }
                voiceStatusBinding11.voiceSpeakIndicatorLeft.setVisibility(4);
                VoiceStatusBinding voiceStatusBinding12 = this.binding;
                if (voiceStatusBinding12 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding12 = null;
                }
                voiceStatusBinding12.voiceSpeakIndicatorRight.setVisibility(4);
                VoiceStatusBinding voiceStatusBinding13 = this.binding;
                if (voiceStatusBinding13 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding13 = null;
                }
                voiceStatusBinding13.voiceTerminateButton.setVisibility(4);
                VoiceStatusBinding voiceStatusBinding14 = this.binding;
                if (voiceStatusBinding14 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding14 = null;
                }
                voiceStatusBinding14.voiceMicOnButton.setVisibility(4);
                VoiceStatusBinding voiceStatusBinding15 = this.binding;
                if (voiceStatusBinding15 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding15 = null;
                }
                voiceStatusBinding15.voiceMicOffButton.setVisibility(4);
                VoiceStatusBinding voiceStatusBinding16 = this.binding;
                if (voiceStatusBinding16 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding16 = null;
                }
                voiceStatusBinding16.voiceAnswerButton.setVisibility(this.canConnect ? 0 : 4);
            } else {
                setVisibility(8);
            }
        } else {
            setVisibility(0);
            VoiceStatusBinding voiceStatusBinding17 = this.binding;
            if (voiceStatusBinding17 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding17 = null;
            }
            voiceStatusBinding17.voiceTerminateButton.setVisibility(0);
            boolean isActive = data.getState() == VoiceChatInfo.VoiceChatState.Active;
            VoiceStatusBinding voiceStatusBinding18 = this.binding;
            if (voiceStatusBinding18 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding18 = null;
            }
            voiceStatusBinding18.voiceMicOnButton.setVisibility((isActive && data.getLocalMicActive()) ? 0 : 4);
            VoiceStatusBinding voiceStatusBinding19 = this.binding;
            if (voiceStatusBinding19 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding19 = null;
            }
            voiceStatusBinding19.voiceMicOffButton.setVisibility((!isActive || data.getLocalMicActive()) ? 4 : 0);
            VoiceStatusBinding voiceStatusBinding20 = this.binding;
            if (voiceStatusBinding20 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding20 = null;
            }
            voiceStatusBinding20.voiceAnswerButton.setVisibility(data.getState() == VoiceChatInfo.VoiceChatState.Ringing ? 0 : 4);
            String statusText = null;
            if (data.getState() == VoiceChatInfo.VoiceChatState.Active && data.getNumActiveSpeakers() != 0) {
                VoiceStatusBinding voiceStatusBinding21 = this.binding;
                if (voiceStatusBinding21 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding21 = null;
                }
                if (voiceStatusBinding21.voiceSpeakIndicatorLeft.getVisibility() != 0) {
                    voiceStatusBinding = this.binding;
                    if (voiceStatusBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding = null;
                    }
                    voiceStatusBinding.voiceSpeakIndicatorLeft.setVisibility(0);
                    voiceStatusBinding2 = this.binding;
                    if (voiceStatusBinding2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding2 = null;
                    }
                    voiceStatusBinding2.voiceSpeakIndicatorRight.setVisibility(0);
                    voiceStatusBinding3 = this.binding;
                    if (voiceStatusBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding3 = null;
                    }
                    drawable = voiceStatusBinding3.voiceSpeakIndicatorLeft.getDrawable();
                    if (drawable instanceof AnimationDrawable) {
                        animationDrawable = (AnimationDrawable) drawable;
                    } else {
                        animationDrawable = null;
                    }
                    if (animationDrawable != null) {
                        animationDrawable.start();
                    }
                    voiceStatusBinding4 = this.binding;
                    if (voiceStatusBinding4 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding4 = null;
                    }
                    drawable2 = voiceStatusBinding4.voiceSpeakIndicatorRight.getDrawable();
                    if (drawable2 instanceof AnimationDrawable) {
                        animationDrawable2 = (AnimationDrawable) drawable2;
                    } else {
                        animationDrawable2 = null;
                    }
                    if (animationDrawable2 != null) {
                        animationDrawable2.start();
                    }
                } else {
                    VoiceStatusBinding voiceStatusBinding22 = this.binding;
                    if (voiceStatusBinding22 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding22 = null;
                    }
                    if (voiceStatusBinding22.voiceSpeakIndicatorRight.getVisibility() != 0) {
                        voiceStatusBinding = this.binding;
                        if (voiceStatusBinding == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            voiceStatusBinding = null;
                        }
                        voiceStatusBinding.voiceSpeakIndicatorLeft.setVisibility(0);
                        voiceStatusBinding2 = this.binding;
                        if (voiceStatusBinding2 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            voiceStatusBinding2 = null;
                        }
                        voiceStatusBinding2.voiceSpeakIndicatorRight.setVisibility(0);
                        voiceStatusBinding3 = this.binding;
                        if (voiceStatusBinding3 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            voiceStatusBinding3 = null;
                        }
                        drawable = voiceStatusBinding3.voiceSpeakIndicatorLeft.getDrawable();
                        if (drawable instanceof AnimationDrawable) {
                            animationDrawable = (AnimationDrawable) drawable;
                        } else {
                            animationDrawable = null;
                        }
                        if (animationDrawable != null) {
                            animationDrawable.start();
                        }
                        voiceStatusBinding4 = this.binding;
                        if (voiceStatusBinding4 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("binding");
                            voiceStatusBinding4 = null;
                        }
                        drawable2 = voiceStatusBinding4.voiceSpeakIndicatorRight.getDrawable();
                        if (drawable2 instanceof AnimationDrawable) {
                            animationDrawable2 = (AnimationDrawable) drawable2;
                        } else {
                            animationDrawable2 = null;
                        }
                        if (animationDrawable2 != null) {
                            animationDrawable2.start();
                        }
                    }
                }
                if (data.getNumActiveSpeakers() == 1 && data.getActiveSpeakerID() != null && this.chatterID != null) {
                    ChatterID.Companion companion = ChatterID.INSTANCE;
                    ChatterID chatterID = this.chatterID;
                    Intrinsics.checkNotNull(chatterID);
                    UUID agentUUID = chatterID.getAgentUUID();
                    UUID activeSpeakerID = data.getActiveSpeakerID();
                    Intrinsics.checkNotNull(activeSpeakerID);
                    newActiveChatterID = companion.getUserChatterID(agentUUID, activeSpeakerID);
                    if (this.speakerNameRetriever != null) {
                        ChatterNameRetriever chatterNameRetriever3 = this.speakerNameRetriever;
                        Intrinsics.checkNotNull(chatterNameRetriever3);
                        if (Objects.equal(newActiveChatterID, chatterNameRetriever3.getChatterID())) {
                            ChatterNameRetriever chatterNameRetriever4 = this.speakerNameRetriever;
                            Intrinsics.checkNotNull(chatterNameRetriever4);
                            resolvedName = chatterNameRetriever4.getResolvedName();
                        } else {
                            resolvedName = null;
                        }
                    } else {
                        resolvedName = null;
                    }
                    statusText = resolvedName;
                }
                Debug.Printf("Voice: numActiveSpeakers %d, speakerName %s, activeChatterID %s (view chatterID %s)", Integer.valueOf(data.getNumActiveSpeakers()), statusText, newActiveChatterID, this.chatterID);
                if (statusText == null && data.getNumActiveSpeakers() != 1) {
                    statusText = getContext().getString(R.string.speakers_speaking, Integer.valueOf(data.getNumActiveSpeakers()));
                }
            } else if (data.getState() == VoiceChatInfo.VoiceChatState.Ringing) {
                VoiceStatusBinding voiceStatusBinding23 = this.binding;
                if (voiceStatusBinding23 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding23 = null;
                }
                voiceStatusBinding23.voiceSpeakIndicatorLeft.setVisibility(0);
                VoiceStatusBinding voiceStatusBinding24 = this.binding;
                if (voiceStatusBinding24 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding24 = null;
                }
                voiceStatusBinding24.voiceSpeakIndicatorRight.setVisibility(0);
            } else {
                VoiceStatusBinding voiceStatusBinding25 = this.binding;
                if (voiceStatusBinding25 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding25 = null;
                }
                voiceStatusBinding25.voiceSpeakIndicatorLeft.setVisibility(4);
                VoiceStatusBinding voiceStatusBinding26 = this.binding;
                if (voiceStatusBinding26 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding26 = null;
                }
                voiceStatusBinding26.voiceSpeakIndicatorRight.setVisibility(4);
            }
            if (statusText == null) {
                switch (WhenMappings.$EnumSwitchMapping$0[data.getState().ordinal()]) {
                    case 1:
                        string = !data.getLocalMicActive() ? getContext().getString(R.string.voice_status_tap_mic) : getContext().getString(R.string.voice_status_speak_now);
                        break;
                    case 2:
                        string = getContext().getString(R.string.voice_status_connecting);
                        break;
                    case 3:
                        string = getContext().getString(R.string.voice_status_ringing);
                        break;
                    default:
                        string = null;
                        break;
                }
                statusText = string;
            }
            String resolvedName2 = (!this.showActiveChatterName || (chatterNameRetriever2 = this.activeChatterNameRetriever) == null) ? null : chatterNameRetriever2.getResolvedName();
            if (resolvedName2 != null) {
                VoiceStatusBinding voiceStatusBinding27 = this.binding;
                if (voiceStatusBinding27 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding27 = null;
                }
                voiceStatusBinding27.voiceStatusSmallText.setVisibility(0);
                VoiceStatusBinding voiceStatusBinding28 = this.binding;
                if (voiceStatusBinding28 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding28 = null;
                }
                voiceStatusBinding28.voiceStatusText.setText(resolvedName2);
                VoiceStatusBinding voiceStatusBinding29 = this.binding;
                if (voiceStatusBinding29 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding29 = null;
                }
                voiceStatusBinding29.voiceStatusSmallText.setText(statusText);
            } else {
                VoiceStatusBinding voiceStatusBinding30 = this.binding;
                if (voiceStatusBinding30 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding30 = null;
                }
                voiceStatusBinding30.voiceStatusSmallText.setText((CharSequence) null);
                VoiceStatusBinding voiceStatusBinding31 = this.binding;
                if (voiceStatusBinding31 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding31 = null;
                }
                voiceStatusBinding31.voiceStatusText.setText(statusText);
                VoiceStatusBinding voiceStatusBinding32 = this.binding;
                if (voiceStatusBinding32 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    voiceStatusBinding32 = null;
                }
                voiceStatusBinding32.voiceStatusSmallText.setVisibility(8);
                if (data.getState() == VoiceChatInfo.VoiceChatState.Active && data.getLocalMicActive()) {
                    VoiceStatusBinding voiceStatusBinding33 = this.binding;
                    if (voiceStatusBinding33 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding33 = null;
                    }
                    voiceStatusBinding33.voiceStatusSmallText.setText(R.string.tap_for_audio_controls);
                    VoiceStatusBinding voiceStatusBinding34 = this.binding;
                    if (voiceStatusBinding34 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        voiceStatusBinding34 = null;
                    }
                    voiceStatusBinding34.voiceStatusSmallText.setVisibility(0);
                }
            }
        }
        if (!Objects.equal(this.activeChatterID, newActiveChatterID)) {
            Debug.Printf("Voice: new activeChatterID %s", newActiveChatterID);
            this.activeChatterID = newActiveChatterID;
            if (newActiveChatterID != null) {
                if (this.speakerNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever5 = this.speakerNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever5);
                    if (!Objects.equal(chatterNameRetriever5.getChatterID(), newActiveChatterID)) {
                        chatterNameRetriever = this.speakerNameRetriever;
                        if (chatterNameRetriever != null) {
                            chatterNameRetriever.dispose();
                        }
                        this.speakerNameRetriever = new ChatterNameRetriever(newActiveChatterID, this.onActiveSpeakerNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false);
                        ChatterNameRetriever chatterNameRetriever6 = this.speakerNameRetriever;
                        Intrinsics.checkNotNull(chatterNameRetriever6);
                        chatterNameRetriever6.subscribe();
                    }
                } else {
                    chatterNameRetriever = this.speakerNameRetriever;
                    if (chatterNameRetriever != null) {
                        chatterNameRetriever.dispose();
                    }
                    this.speakerNameRetriever = new ChatterNameRetriever(newActiveChatterID, this.onActiveSpeakerNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false);
                    ChatterNameRetriever chatterNameRetriever7 = this.speakerNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever7);
                    chatterNameRetriever7.subscribe();
                }
            } else {
                ChatterNameRetriever chatterNameRetriever8 = this.speakerNameRetriever;
                if (chatterNameRetriever8 != null) {
                    chatterNameRetriever8.dispose();
                }
                this.speakerNameRetriever = null;
            }
        }
        VoiceAudioProperties audioProps = this.voiceAudioProperties.getData();
        if (audioProps != null) {
            VoiceStatusBinding voiceStatusBinding35 = this.binding;
            if (voiceStatusBinding35 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding35 = null;
            }
            Drawable[] compoundDrawables = voiceStatusBinding35.voiceBluetoothButton.getCompoundDrawables();
            Intrinsics.checkNotNullExpressionValue(compoundDrawables, "getCompoundDrawables(...)");
            int i = WhenMappings.$EnumSwitchMapping$1[audioProps.bluetoothState.ordinal()];
            int i2 = R.drawable.inactive_button_underline;
            switch (i) {
                case 1:
                    btUnderline = R.drawable.active_button_underline;
                    break;
                case 2:
                    btUnderline = R.drawable.yellow_button_underline;
                    break;
                default:
                    btUnderline = R.drawable.inactive_button_underline;
                    break;
            }
            VoiceStatusBinding voiceStatusBinding36 = this.binding;
            if (voiceStatusBinding36 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding36 = null;
            }
            voiceStatusBinding36.voiceBluetoothButton.setCompoundDrawablesWithIntrinsicBounds(compoundDrawables[0], (Drawable) null, (Drawable) null, ContextCompat.getDrawable(getContext(), btUnderline));
            VoiceStatusBinding voiceStatusBinding37 = this.binding;
            if (voiceStatusBinding37 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding37 = null;
            }
            Button button = voiceStatusBinding37.voiceLoudspeakerButton;
            VoiceStatusBinding voiceStatusBinding38 = this.binding;
            if (voiceStatusBinding38 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding38 = null;
            }
            Drawable drawable3 = voiceStatusBinding38.voiceLoudspeakerButton.getCompoundDrawables()[0];
            Context context = getContext();
            if (audioProps.speakerphoneOn) {
                i2 = R.drawable.active_button_underline;
            }
            button.setCompoundDrawablesWithIntrinsicBounds(drawable3, (Drawable) null, (Drawable) null, ContextCompat.getDrawable(context, i2));
            this.updatingAudioVolume = true;
            VoiceStatusBinding voiceStatusBinding39 = this.binding;
            if (voiceStatusBinding39 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding39 = null;
            }
            SeekBar seekBar = voiceStatusBinding39.voiceSpeakerVolumeControl;
            float f = audioProps.speakerVolume;
            VoiceStatusBinding voiceStatusBinding40 = this.binding;
            if (voiceStatusBinding40 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                voiceStatusBinding5 = voiceStatusBinding40;
            }
            seekBar.setProgress(Math.round(f * voiceStatusBinding5.voiceSpeakerVolumeControl.getMax()));
            this.updatingAudioVolume = false;
        }
    }

    public final void disableMic() {
        GridConnectionService serviceInstance;
        VoiceChatInfo data = this.voiceChatInfo.getData();
        if (data != null && this.chatterID != null && data.getState() == VoiceChatInfo.VoiceChatState.Active && (serviceInstance = GridConnectionService.INSTANCE.getServiceInstance()) != null) {
            serviceInstance.enableVoiceMic(false);
        }
    }

    public final void enableHover(final OnHoverListenerCompat hoverListenerCompat) {
        Drawable drawable;
        Intrinsics.checkNotNullParameter(hoverListenerCompat, "hoverListenerCompat");
        this.hoverEnabled = true;
        View.OnHoverListener onHoverListener = new View.OnHoverListener() { // from class: com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView$$ExternalSyntheticLambda9
            @Override // android.view.View.OnHoverListener
            public final boolean onHover(View view, MotionEvent motionEvent) {
                return VoiceStatusView.enableHover$lambda$9(hoverListenerCompat, view, motionEvent);
            }
        };
        int pad = (int) TypedValue.applyDimension(1, 14.0f, getResources().getDisplayMetrics());
        TypedArray styledAttrs = getContext().obtainStyledAttributes(new int[]{R.attr.buttonShapeMoveControl});
        Intrinsics.checkNotNullExpressionValue(styledAttrs, "obtainStyledAttributes(...)");
        ImageButton[] imageButtonArr = new ImageButton[4];
        VoiceStatusBinding voiceStatusBinding = this.binding;
        if (voiceStatusBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding = null;
        }
        imageButtonArr[0] = voiceStatusBinding.voiceAnswerButton;
        VoiceStatusBinding voiceStatusBinding2 = this.binding;
        if (voiceStatusBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding2 = null;
        }
        imageButtonArr[1] = voiceStatusBinding2.voiceTerminateButton;
        VoiceStatusBinding voiceStatusBinding3 = this.binding;
        if (voiceStatusBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding3 = null;
        }
        imageButtonArr[2] = voiceStatusBinding3.voiceMicOnButton;
        VoiceStatusBinding voiceStatusBinding4 = this.binding;
        if (voiceStatusBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding4 = null;
        }
        imageButtonArr[3] = voiceStatusBinding4.voiceMicOffButton;
        for (int i = 0; i < 4; i++) {
            ImageButton btn = imageButtonArr[i];
            btn.setOnHoverListener(onHoverListener);
            VoiceStatusBinding voiceStatusBinding5 = this.binding;
            if (voiceStatusBinding5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding5 = null;
            }
            if (Intrinsics.areEqual(btn, voiceStatusBinding5.voiceMicOnButton)) {
                drawable = ContextCompat.getDrawable(getContext(), R.drawable.fab_shape_move_control_green);
            } else {
                drawable = styledAttrs.getDrawable(0);
            }
            btn.setBackground(drawable);
            btn.setPadding(pad, pad, pad, pad);
            btn.setAlpha(0.5f);
        }
        styledAttrs.recycle();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static final boolean enableHover$lambda$9(OnHoverListenerCompat hoverListenerCompat, View view, MotionEvent event) {
        Intrinsics.checkNotNullParameter(hoverListenerCompat, "$hoverListenerCompat");
        if (!(view instanceof ImageButton)) {
            return false;
        }
        switch (event.getActionMasked()) {
            case 9:
                hoverListenerCompat.onHoverEnter(view);
                return false;
            case 10:
                hoverListenerCompat.onHoverExit(view);
                return false;
            default:
                return false;
        }
    }

    public final void hideBackground() {
        VoiceStatusBinding voiceStatusBinding = this.binding;
        VoiceStatusBinding voiceStatusBinding2 = null;
        if (voiceStatusBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding = null;
        }
        voiceStatusBinding.voiceStatusCardView.setCardBackgroundColor(0);
        VoiceStatusBinding voiceStatusBinding3 = this.binding;
        if (voiceStatusBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            voiceStatusBinding2 = voiceStatusBinding3;
        }
        voiceStatusBinding2.voiceStatusCardView.setCardElevation(0.0f);
    }

    private final void onLoudspeakerButton() {
        GridConnectionService serviceInstance;
        WebRTCVoiceClient client;
        VoiceAudioProperties data = this.voiceAudioProperties.getData();
        if (data == null || (serviceInstance = GridConnectionService.INSTANCE.getServiceInstance()) == null || (client = serviceInstance.getWebRTCVoiceClient()) == null) {
            return;
        }
        client.setAudioDevice(data.speakerphoneOn ? VoiceAudioDevice.Default : VoiceAudioDevice.Loudspeaker);
    }

    private final void onVoiceAnswerButton() {
        GridConnectionService serviceInstance;
        VoiceChatInfo data = this.voiceChatInfo.getData();
        if (this.onCallButtonListener != null && (this.chatterID == null || data == null || data.getState() == VoiceChatInfo.VoiceChatState.None)) {
            View.OnClickListener onClickListener = this.onCallButtonListener;
            Intrinsics.checkNotNull(onClickListener);
            VoiceStatusBinding voiceStatusBinding = this.binding;
            if (voiceStatusBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                voiceStatusBinding = null;
            }
            onClickListener.onClick(voiceStatusBinding.voiceAnswerButton);
        }
        ChatterID id = this.chatterID;
        if (id != null && (serviceInstance = GridConnectionService.INSTANCE.getServiceInstance()) != null) {
            serviceInstance.acceptVoiceCall(id);
        }
    }

    private final void onVoiceBluetoothButton() {
        GridConnectionService serviceInstance;
        WebRTCVoiceClient client;
        VoiceAudioProperties data = this.voiceAudioProperties.getData();
        if (data == null || (serviceInstance = GridConnectionService.INSTANCE.getServiceInstance()) == null || (client = serviceInstance.getWebRTCVoiceClient()) == null) {
            return;
        }
        client.setAudioDevice(data.bluetoothState == VoiceBluetoothState.Active ? VoiceAudioDevice.Default : VoiceAudioDevice.Bluetooth);
    }

    private final void onVoiceMicOffButton() {
        GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
        if (serviceInstance != null) {
            serviceInstance.enableVoiceMic(true);
        }
    }

    private final void onVoiceMicOnButton() {
        GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
        if (serviceInstance != null) {
            serviceInstance.enableVoiceMic(false);
        }
    }

    private final void onVoiceStatusCardClick() {
        VoiceStatusBinding voiceStatusBinding = this.binding;
        if (voiceStatusBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding = null;
        }
        LinearLayout voiceStatusControls = voiceStatusBinding.voiceStatusControls;
        Intrinsics.checkNotNullExpressionValue(voiceStatusControls, "voiceStatusControls");
        if (voiceStatusControls.getVisibility() == 0) {
            voiceStatusControls.setVisibility(8);
        } else {
            voiceStatusControls.setVisibility(0);
            voiceStatusControls.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.expand_vertically));
        }
    }

    private final void onVoiceTerminateButton() {
        GridConnectionService serviceInstance;
        ChatterID id = this.chatterID;
        if (id != null && (serviceInstance = GridConnectionService.INSTANCE.getServiceInstance()) != null) {
            serviceInstance.terminateVoiceCall(id);
        }
    }

    public final void setCanConnect(boolean canConnect) {
        this.canConnect = canConnect;
        updateVoiceState$default(this, null, 1, null);
    }

    public final void setChatterID(ChatterID chatterID) {
        this.chatterID = chatterID;
        if (chatterID != null) {
            UserManager userManager = chatterID.getUserManager();
            if (userManager != null) {
                this.voiceAudioProperties.subscribe(userManager.getVoiceAudioProperties(), SubscriptionSingleKey.Value);
                this.voiceChatInfo.subscribe(userManager.getVoiceChatInfo(), chatterID);
                if (this.activeChatterNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever = this.activeChatterNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever);
                    if (!Objects.equal(chatterNameRetriever.getChatterID(), chatterID)) {
                        ChatterNameRetriever chatterNameRetriever2 = this.activeChatterNameRetriever;
                        Intrinsics.checkNotNull(chatterNameRetriever2);
                        chatterNameRetriever2.dispose();
                        this.activeChatterNameRetriever = null;
                    }
                }
                if (this.showActiveChatterName) {
                    this.activeChatterNameRetriever = new ChatterNameRetriever(chatterID, this.onActiveSpeakerNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false);
                    ChatterNameRetriever chatterNameRetriever3 = this.activeChatterNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever3);
                    chatterNameRetriever3.subscribe();
                }
            }
        } else {
            this.voiceAudioProperties.unsubscribe();
            this.voiceChatInfo.unsubscribe();
            ChatterNameRetriever chatterNameRetriever4 = this.speakerNameRetriever;
            if (chatterNameRetriever4 != null) {
                chatterNameRetriever4.dispose();
            }
            this.speakerNameRetriever = null;
            ChatterNameRetriever chatterNameRetriever5 = this.activeChatterNameRetriever;
            if (chatterNameRetriever5 != null) {
                chatterNameRetriever5.dispose();
            }
            this.activeChatterNameRetriever = null;
            GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
            if (serviceInstance != null) {
                serviceInstance.enableVoiceMic(false);
            }
        }
        updateVoiceState$default(this, null, 1, null);
    }

    public final void setLightTheme() {
        VoiceStatusBinding voiceStatusBinding = this.binding;
        VoiceStatusBinding voiceStatusBinding2 = null;
        if (voiceStatusBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding = null;
        }
        voiceStatusBinding.voiceStatusText.setTextColor(-1);
        VoiceStatusBinding voiceStatusBinding3 = this.binding;
        if (voiceStatusBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding3 = null;
        }
        voiceStatusBinding3.voiceStatusSmallText.setTextColor(-1);
        VoiceStatusBinding voiceStatusBinding4 = this.binding;
        if (voiceStatusBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding4 = null;
        }
        voiceStatusBinding4.voiceAnswerButton.setImageResource(R.drawable.icon_material_voice_call);
        VoiceStatusBinding voiceStatusBinding5 = this.binding;
        if (voiceStatusBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding5 = null;
        }
        voiceStatusBinding5.voiceMicOnButton.setImageResource(R.drawable.icon_material_mic);
        VoiceStatusBinding voiceStatusBinding6 = this.binding;
        if (voiceStatusBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            voiceStatusBinding6 = null;
        }
        voiceStatusBinding6.voiceMicOffButton.setImageResource(R.drawable.icon_material_mic_off);
        VoiceStatusBinding voiceStatusBinding7 = this.binding;
        if (voiceStatusBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            voiceStatusBinding2 = voiceStatusBinding7;
        }
        voiceStatusBinding2.voiceTerminateButton.setImageResource(R.drawable.menu_close_light);
    }

    public final void setOnCallButtonListener(View.OnClickListener listener) {
        this.onCallButtonListener = listener;
    }

    public final void setShowActiveChatterName(boolean show) {
        this.showActiveChatterName = show;
        updateVoiceState$default(this, null, 1, null);
    }

    public final void setShowWhenInactive(boolean show) {
        this.showWhenInactive = show;
        updateVoiceState$default(this, null, 1, null);
    }
}
