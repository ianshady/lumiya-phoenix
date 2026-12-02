package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TableLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView;

/* JADX INFO: loaded from: classes19.dex */
public final class CardboardControlsBinding implements ViewBinding {
    public final ImageButton buttonChat;
    public final ImageButton buttonMoveBackward;
    public final ImageButton buttonMoveForward;
    public final ImageButton buttonSpeak;
    public final ImageButton buttonSpeechSend;
    public final ImageButton buttonStandUp;
    public final ImageButton buttonTouch;
    public final ImageButton buttonTurnLeft;
    public final ImageButton buttonTurnRight;
    public final FrameLayout cardboardAimControls;
    public final FrameLayout cardboardDetailsPage;
    public final LinearLayout cardboardIms;
    public final ImageButton cardboardNoButton;
    public final LinearLayout cardboardObjectButtons;
    public final RelativeLayout cardboardObjectControls;
    public final TextView cardboardObjectName;
    public final RelativeLayout cardboardPrimaryControls;
    public final FrameLayout cardboardScriptDialog;
    public final RelativeLayout cardboardSpeakControls;
    public final VoiceStatusView cardboardVoiceStatusView;
    public final ImageButton cardboardYesButton;
    public final LinearLayout cardboardYesnoButtons;
    public final RelativeLayout cardboardYesnoDialog;
    public final TextView cardboardYesnoText;
    public final FrameLayout details;
    public final TableLayout moveButtonsLayout;
    public final ImageButton objectChatButton;
    public final ImageButton objectSitButton;
    public final ImageButton objectTouchButton;
    private final FrameLayout rootView;
    public final ProgressBar speakLevelIndicator;
    public final TextView speakNowText;
    public final TextView speechRecognitionResults;

    private CardboardControlsBinding(FrameLayout rootView, ImageButton buttonChat, ImageButton buttonMoveBackward, ImageButton buttonMoveForward, ImageButton buttonSpeak, ImageButton buttonSpeechSend, ImageButton buttonStandUp, ImageButton buttonTouch, ImageButton buttonTurnLeft, ImageButton buttonTurnRight, FrameLayout cardboardAimControls, FrameLayout cardboardDetailsPage, LinearLayout cardboardIms, ImageButton cardboardNoButton, LinearLayout cardboardObjectButtons, RelativeLayout cardboardObjectControls, TextView cardboardObjectName, RelativeLayout cardboardPrimaryControls, FrameLayout cardboardScriptDialog, RelativeLayout cardboardSpeakControls, VoiceStatusView cardboardVoiceStatusView, ImageButton cardboardYesButton, LinearLayout cardboardYesnoButtons, RelativeLayout cardboardYesnoDialog, TextView cardboardYesnoText, FrameLayout details, TableLayout moveButtonsLayout, ImageButton objectChatButton, ImageButton objectSitButton, ImageButton objectTouchButton, ProgressBar speakLevelIndicator, TextView speakNowText, TextView speechRecognitionResults) {
        this.rootView = rootView;
        this.buttonChat = buttonChat;
        this.buttonMoveBackward = buttonMoveBackward;
        this.buttonMoveForward = buttonMoveForward;
        this.buttonSpeak = buttonSpeak;
        this.buttonSpeechSend = buttonSpeechSend;
        this.buttonStandUp = buttonStandUp;
        this.buttonTouch = buttonTouch;
        this.buttonTurnLeft = buttonTurnLeft;
        this.buttonTurnRight = buttonTurnRight;
        this.cardboardAimControls = cardboardAimControls;
        this.cardboardDetailsPage = cardboardDetailsPage;
        this.cardboardIms = cardboardIms;
        this.cardboardNoButton = cardboardNoButton;
        this.cardboardObjectButtons = cardboardObjectButtons;
        this.cardboardObjectControls = cardboardObjectControls;
        this.cardboardObjectName = cardboardObjectName;
        this.cardboardPrimaryControls = cardboardPrimaryControls;
        this.cardboardScriptDialog = cardboardScriptDialog;
        this.cardboardSpeakControls = cardboardSpeakControls;
        this.cardboardVoiceStatusView = cardboardVoiceStatusView;
        this.cardboardYesButton = cardboardYesButton;
        this.cardboardYesnoButtons = cardboardYesnoButtons;
        this.cardboardYesnoDialog = cardboardYesnoDialog;
        this.cardboardYesnoText = cardboardYesnoText;
        this.details = details;
        this.moveButtonsLayout = moveButtonsLayout;
        this.objectChatButton = objectChatButton;
        this.objectSitButton = objectSitButton;
        this.objectTouchButton = objectTouchButton;
        this.speakLevelIndicator = speakLevelIndicator;
        this.speakNowText = speakNowText;
        this.speechRecognitionResults = speechRecognitionResults;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static CardboardControlsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static CardboardControlsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.cardboard_controls, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static CardboardControlsBinding bind(View rootView) {
        int id = R.id.button_chat;
        ImageButton buttonChat = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_chat);
        if (buttonChat != null) {
            id = R.id.button_move_backward;
            ImageButton buttonMoveBackward = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_move_backward);
            if (buttonMoveBackward != null) {
                id = R.id.button_move_forward;
                ImageButton buttonMoveForward = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_move_forward);
                if (buttonMoveForward != null) {
                    id = R.id.button_speak;
                    ImageButton buttonSpeak = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_speak);
                    if (buttonSpeak != null) {
                        id = R.id.button_speech_send;
                        ImageButton buttonSpeechSend = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_speech_send);
                        if (buttonSpeechSend != null) {
                            id = R.id.button_stand_up;
                            ImageButton buttonStandUp = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_stand_up);
                            if (buttonStandUp != null) {
                                id = R.id.button_touch;
                                ImageButton buttonTouch = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_touch);
                                if (buttonTouch != null) {
                                    id = R.id.button_turn_left;
                                    ImageButton buttonTurnLeft = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_turn_left);
                                    if (buttonTurnLeft != null) {
                                        id = R.id.button_turn_right;
                                        ImageButton buttonTurnRight = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_turn_right);
                                        if (buttonTurnRight != null) {
                                            id = R.id.cardboard_aim_controls;
                                            FrameLayout cardboardAimControls = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_aim_controls);
                                            if (cardboardAimControls != null) {
                                                id = R.id.cardboard_details_page;
                                                FrameLayout cardboardDetailsPage = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_details_page);
                                                if (cardboardDetailsPage != null) {
                                                    id = R.id.cardboard_ims;
                                                    LinearLayout cardboardIms = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_ims);
                                                    if (cardboardIms != null) {
                                                        id = R.id.cardboard_no_button;
                                                        ImageButton cardboardNoButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.cardboard_no_button);
                                                        if (cardboardNoButton != null) {
                                                            id = R.id.cardboard_object_buttons;
                                                            LinearLayout cardboardObjectButtons = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_object_buttons);
                                                            if (cardboardObjectButtons != null) {
                                                                id = R.id.cardboard_object_controls;
                                                                RelativeLayout cardboardObjectControls = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_object_controls);
                                                                if (cardboardObjectControls != null) {
                                                                    id = R.id.cardboard_object_name;
                                                                    TextView cardboardObjectName = (TextView) ViewBindings.findChildViewById(rootView, R.id.cardboard_object_name);
                                                                    if (cardboardObjectName != null) {
                                                                        id = R.id.cardboard_primary_controls;
                                                                        RelativeLayout cardboardPrimaryControls = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_primary_controls);
                                                                        if (cardboardPrimaryControls != null) {
                                                                            id = R.id.cardboard_script_dialog;
                                                                            FrameLayout cardboardScriptDialog = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_script_dialog);
                                                                            if (cardboardScriptDialog != null) {
                                                                                id = R.id.cardboard_speak_controls;
                                                                                RelativeLayout cardboardSpeakControls = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_speak_controls);
                                                                                if (cardboardSpeakControls != null) {
                                                                                    id = R.id.cardboard_voice_status_view;
                                                                                    VoiceStatusView cardboardVoiceStatusView = (VoiceStatusView) ViewBindings.findChildViewById(rootView, R.id.cardboard_voice_status_view);
                                                                                    if (cardboardVoiceStatusView != null) {
                                                                                        id = R.id.cardboard_yes_button;
                                                                                        ImageButton cardboardYesButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.cardboard_yes_button);
                                                                                        if (cardboardYesButton != null) {
                                                                                            id = R.id.cardboard_yesno_buttons;
                                                                                            LinearLayout cardboardYesnoButtons = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_yesno_buttons);
                                                                                            if (cardboardYesnoButtons != null) {
                                                                                                id = R.id.cardboard_yesno_dialog;
                                                                                                RelativeLayout cardboardYesnoDialog = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.cardboard_yesno_dialog);
                                                                                                if (cardboardYesnoDialog != null) {
                                                                                                    id = R.id.cardboard_yesno_text;
                                                                                                    TextView cardboardYesnoText = (TextView) ViewBindings.findChildViewById(rootView, R.id.cardboard_yesno_text);
                                                                                                    if (cardboardYesnoText != null) {
                                                                                                        id = R.id.details;
                                                                                                        FrameLayout details = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.details);
                                                                                                        if (details != null) {
                                                                                                            id = R.id.move_buttons_layout;
                                                                                                            TableLayout moveButtonsLayout = (TableLayout) ViewBindings.findChildViewById(rootView, R.id.move_buttons_layout);
                                                                                                            if (moveButtonsLayout != null) {
                                                                                                                id = R.id.object_chat_button;
                                                                                                                ImageButton objectChatButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_chat_button);
                                                                                                                if (objectChatButton != null) {
                                                                                                                    id = R.id.object_sit_button;
                                                                                                                    ImageButton objectSitButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_sit_button);
                                                                                                                    if (objectSitButton != null) {
                                                                                                                        id = R.id.object_touch_button;
                                                                                                                        ImageButton objectTouchButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_touch_button);
                                                                                                                        if (objectTouchButton != null) {
                                                                                                                            id = R.id.speak_level_indicator;
                                                                                                                            ProgressBar speakLevelIndicator = (ProgressBar) ViewBindings.findChildViewById(rootView, R.id.speak_level_indicator);
                                                                                                                            if (speakLevelIndicator != null) {
                                                                                                                                id = R.id.speak_now_text;
                                                                                                                                TextView speakNowText = (TextView) ViewBindings.findChildViewById(rootView, R.id.speak_now_text);
                                                                                                                                if (speakNowText != null) {
                                                                                                                                    id = R.id.speech_recognition_results;
                                                                                                                                    TextView speechRecognitionResults = (TextView) ViewBindings.findChildViewById(rootView, R.id.speech_recognition_results);
                                                                                                                                    if (speechRecognitionResults != null) {
                                                                                                                                        return new CardboardControlsBinding((FrameLayout) rootView, buttonChat, buttonMoveBackward, buttonMoveForward, buttonSpeak, buttonSpeechSend, buttonStandUp, buttonTouch, buttonTurnLeft, buttonTurnRight, cardboardAimControls, cardboardDetailsPage, cardboardIms, cardboardNoButton, cardboardObjectButtons, cardboardObjectControls, cardboardObjectName, cardboardPrimaryControls, cardboardScriptDialog, cardboardSpeakControls, cardboardVoiceStatusView, cardboardYesButton, cardboardYesnoButtons, cardboardYesnoDialog, cardboardYesnoText, details, moveButtonsLayout, objectChatButton, objectSitButton, objectTouchButton, speakLevelIndicator, speakNowText, speechRecognitionResults);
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
