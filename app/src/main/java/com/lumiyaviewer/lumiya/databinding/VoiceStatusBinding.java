package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class VoiceStatusBinding implements ViewBinding {
    private final CardView rootView;
    public final ImageButton voiceAnswerButton;
    public final Button voiceBluetoothButton;
    public final Button voiceLoudspeakerButton;
    public final ImageButton voiceMicOffButton;
    public final ImageButton voiceMicOnButton;
    public final ImageView voiceSpeakIndicatorLeft;
    public final ImageView voiceSpeakIndicatorRight;
    public final SeekBar voiceSpeakerVolumeControl;
    public final CardView voiceStatusCardView;
    public final LinearLayout voiceStatusControls;
    public final TextView voiceStatusSmallText;
    public final TextView voiceStatusText;
    public final ImageButton voiceTerminateButton;

    private VoiceStatusBinding(CardView rootView, ImageButton voiceAnswerButton, Button voiceBluetoothButton, Button voiceLoudspeakerButton, ImageButton voiceMicOffButton, ImageButton voiceMicOnButton, ImageView voiceSpeakIndicatorLeft, ImageView voiceSpeakIndicatorRight, SeekBar voiceSpeakerVolumeControl, CardView voiceStatusCardView, LinearLayout voiceStatusControls, TextView voiceStatusSmallText, TextView voiceStatusText, ImageButton voiceTerminateButton) {
        this.rootView = rootView;
        this.voiceAnswerButton = voiceAnswerButton;
        this.voiceBluetoothButton = voiceBluetoothButton;
        this.voiceLoudspeakerButton = voiceLoudspeakerButton;
        this.voiceMicOffButton = voiceMicOffButton;
        this.voiceMicOnButton = voiceMicOnButton;
        this.voiceSpeakIndicatorLeft = voiceSpeakIndicatorLeft;
        this.voiceSpeakIndicatorRight = voiceSpeakIndicatorRight;
        this.voiceSpeakerVolumeControl = voiceSpeakerVolumeControl;
        this.voiceStatusCardView = voiceStatusCardView;
        this.voiceStatusControls = voiceStatusControls;
        this.voiceStatusSmallText = voiceStatusSmallText;
        this.voiceStatusText = voiceStatusText;
        this.voiceTerminateButton = voiceTerminateButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static VoiceStatusBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static VoiceStatusBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.voice_status, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static VoiceStatusBinding bind(View rootView) {
        int id = R.id.voice_answer_button;
        ImageButton voiceAnswerButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.voice_answer_button);
        if (voiceAnswerButton != null) {
            id = R.id.voice_bluetooth_button;
            Button voiceBluetoothButton = (Button) ViewBindings.findChildViewById(rootView, R.id.voice_bluetooth_button);
            if (voiceBluetoothButton != null) {
                id = R.id.voice_loudspeaker_button;
                Button voiceLoudspeakerButton = (Button) ViewBindings.findChildViewById(rootView, R.id.voice_loudspeaker_button);
                if (voiceLoudspeakerButton != null) {
                    id = R.id.voice_mic_off_button;
                    ImageButton voiceMicOffButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.voice_mic_off_button);
                    if (voiceMicOffButton != null) {
                        id = R.id.voice_mic_on_button;
                        ImageButton voiceMicOnButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.voice_mic_on_button);
                        if (voiceMicOnButton != null) {
                            id = R.id.voice_speak_indicator_left;
                            ImageView voiceSpeakIndicatorLeft = (ImageView) ViewBindings.findChildViewById(rootView, R.id.voice_speak_indicator_left);
                            if (voiceSpeakIndicatorLeft != null) {
                                id = R.id.voice_speak_indicator_right;
                                ImageView voiceSpeakIndicatorRight = (ImageView) ViewBindings.findChildViewById(rootView, R.id.voice_speak_indicator_right);
                                if (voiceSpeakIndicatorRight != null) {
                                    id = R.id.voice_speaker_volume_control;
                                    SeekBar voiceSpeakerVolumeControl = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.voice_speaker_volume_control);
                                    if (voiceSpeakerVolumeControl != null) {
                                        CardView voiceStatusCardView = (CardView) rootView;
                                        id = R.id.voice_status_controls;
                                        LinearLayout voiceStatusControls = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.voice_status_controls);
                                        if (voiceStatusControls != null) {
                                            id = R.id.voice_status_small_text;
                                            TextView voiceStatusSmallText = (TextView) ViewBindings.findChildViewById(rootView, R.id.voice_status_small_text);
                                            if (voiceStatusSmallText != null) {
                                                id = R.id.voice_status_text;
                                                TextView voiceStatusText = (TextView) ViewBindings.findChildViewById(rootView, R.id.voice_status_text);
                                                if (voiceStatusText != null) {
                                                    id = R.id.voice_terminate_button;
                                                    ImageButton voiceTerminateButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.voice_terminate_button);
                                                    if (voiceTerminateButton != null) {
                                                        return new VoiceStatusBinding((CardView) rootView, voiceAnswerButton, voiceBluetoothButton, voiceLoudspeakerButton, voiceMicOffButton, voiceMicOnButton, voiceSpeakIndicatorLeft, voiceSpeakIndicatorRight, voiceSpeakerVolumeControl, voiceStatusCardView, voiceStatusControls, voiceStatusSmallText, voiceStatusText, voiceTerminateButton);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
