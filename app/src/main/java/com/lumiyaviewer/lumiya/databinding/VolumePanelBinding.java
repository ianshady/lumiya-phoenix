package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class VolumePanelBinding implements ViewBinding {
    public final TextView ambientLabel;
    public final CheckBox ambientSoundCheck;
    public final SeekBar ambientVolumeSeek;
    public final TextView interfaceLabel;
    public final TextView interfaceNote;
    public final CheckBox interfaceSoundCheck;
    public final TextView masterLabel;
    public final CheckBox masterSoundCheck;
    public final SeekBar masterVolumeSeek;
    public final CheckBox musicEnabledCheck;
    public final TextView musicLabel;
    public final Button musicPlayButton;
    public final Button musicStopButton;
    public final SeekBar musicVolumeSeek;
    private final CardView rootView;
    public final CheckBox voiceEnabledCheck;
    public final TextView voiceLabel;
    public final TextView voiceNote;
    public final SeekBar voiceVolumeSeek;
    public final CardView volumePanelCardView;
    public final TextView worldLabel;
    public final CheckBox worldSoundCheck;
    public final SeekBar worldVolumeSeek;

    private VolumePanelBinding(CardView rootView, TextView ambientLabel, CheckBox ambientSoundCheck, SeekBar ambientVolumeSeek, TextView interfaceLabel, TextView interfaceNote, CheckBox interfaceSoundCheck, TextView masterLabel, CheckBox masterSoundCheck, SeekBar masterVolumeSeek, CheckBox musicEnabledCheck, TextView musicLabel, Button musicPlayButton, Button musicStopButton, SeekBar musicVolumeSeek, CheckBox voiceEnabledCheck, TextView voiceLabel, TextView voiceNote, SeekBar voiceVolumeSeek, CardView volumePanelCardView, TextView worldLabel, CheckBox worldSoundCheck, SeekBar worldVolumeSeek) {
        this.rootView = rootView;
        this.ambientLabel = ambientLabel;
        this.ambientSoundCheck = ambientSoundCheck;
        this.ambientVolumeSeek = ambientVolumeSeek;
        this.interfaceLabel = interfaceLabel;
        this.interfaceNote = interfaceNote;
        this.interfaceSoundCheck = interfaceSoundCheck;
        this.masterLabel = masterLabel;
        this.masterSoundCheck = masterSoundCheck;
        this.masterVolumeSeek = masterVolumeSeek;
        this.musicEnabledCheck = musicEnabledCheck;
        this.musicLabel = musicLabel;
        this.musicPlayButton = musicPlayButton;
        this.musicStopButton = musicStopButton;
        this.musicVolumeSeek = musicVolumeSeek;
        this.voiceEnabledCheck = voiceEnabledCheck;
        this.voiceLabel = voiceLabel;
        this.voiceNote = voiceNote;
        this.voiceVolumeSeek = voiceVolumeSeek;
        this.volumePanelCardView = volumePanelCardView;
        this.worldLabel = worldLabel;
        this.worldSoundCheck = worldSoundCheck;
        this.worldVolumeSeek = worldVolumeSeek;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static VolumePanelBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static VolumePanelBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.volume_panel, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static VolumePanelBinding bind(View rootView) {
        int id = R.id.ambient_label;
        TextView ambientLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.ambient_label);
        if (ambientLabel != null) {
            id = R.id.ambient_sound_check;
            CheckBox ambientSoundCheck = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.ambient_sound_check);
            if (ambientSoundCheck != null) {
                id = R.id.ambient_volume_seek;
                SeekBar ambientVolumeSeek = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.ambient_volume_seek);
                if (ambientVolumeSeek != null) {
                    id = R.id.interface_label;
                    TextView interfaceLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.interface_label);
                    if (interfaceLabel != null) {
                        id = R.id.interface_note;
                        TextView interfaceNote = (TextView) ViewBindings.findChildViewById(rootView, R.id.interface_note);
                        if (interfaceNote != null) {
                            id = R.id.interface_sound_check;
                            CheckBox interfaceSoundCheck = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.interface_sound_check);
                            if (interfaceSoundCheck != null) {
                                id = R.id.master_label;
                                TextView masterLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.master_label);
                                if (masterLabel != null) {
                                    id = R.id.master_sound_check;
                                    CheckBox masterSoundCheck = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.master_sound_check);
                                    if (masterSoundCheck != null) {
                                        id = R.id.master_volume_seek;
                                        SeekBar masterVolumeSeek = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.master_volume_seek);
                                        if (masterVolumeSeek != null) {
                                            id = R.id.music_enabled_check;
                                            CheckBox musicEnabledCheck = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.music_enabled_check);
                                            if (musicEnabledCheck != null) {
                                                id = R.id.music_label;
                                                TextView musicLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.music_label);
                                                if (musicLabel != null) {
                                                    id = R.id.music_play_button;
                                                    Button musicPlayButton = (Button) ViewBindings.findChildViewById(rootView, R.id.music_play_button);
                                                    if (musicPlayButton != null) {
                                                        id = R.id.music_stop_button;
                                                        Button musicStopButton = (Button) ViewBindings.findChildViewById(rootView, R.id.music_stop_button);
                                                        if (musicStopButton != null) {
                                                            id = R.id.music_volume_seek;
                                                            SeekBar musicVolumeSeek = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.music_volume_seek);
                                                            if (musicVolumeSeek != null) {
                                                                id = R.id.voice_enabled_check;
                                                                CheckBox voiceEnabledCheck = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.voice_enabled_check);
                                                                if (voiceEnabledCheck != null) {
                                                                    id = R.id.voice_label;
                                                                    TextView voiceLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.voice_label);
                                                                    if (voiceLabel != null) {
                                                                        id = R.id.voice_note;
                                                                        TextView voiceNote = (TextView) ViewBindings.findChildViewById(rootView, R.id.voice_note);
                                                                        if (voiceNote != null) {
                                                                            id = R.id.voice_volume_seek;
                                                                            SeekBar voiceVolumeSeek = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.voice_volume_seek);
                                                                            if (voiceVolumeSeek != null) {
                                                                                CardView volumePanelCardView = (CardView) rootView;
                                                                                id = R.id.world_label;
                                                                                TextView worldLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.world_label);
                                                                                if (worldLabel != null) {
                                                                                    id = R.id.world_sound_check;
                                                                                    CheckBox worldSoundCheck = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.world_sound_check);
                                                                                    if (worldSoundCheck != null) {
                                                                                        id = R.id.world_volume_seek;
                                                                                        SeekBar worldVolumeSeek = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.world_volume_seek);
                                                                                        if (worldVolumeSeek != null) {
                                                                                            return new VolumePanelBinding((CardView) rootView, ambientLabel, ambientSoundCheck, ambientVolumeSeek, interfaceLabel, interfaceNote, interfaceSoundCheck, masterLabel, masterSoundCheck, masterVolumeSeek, musicEnabledCheck, musicLabel, musicPlayButton, musicStopButton, musicVolumeSeek, voiceEnabledCheck, voiceLabel, voiceNote, voiceVolumeSeek, volumePanelCardView, worldLabel, worldSoundCheck, worldVolumeSeek);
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
