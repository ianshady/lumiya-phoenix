package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.TypingIndicatorView;
import com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatBinding implements ViewBinding {
    public final RecyclerView chatLogView;
    public final Button chatSpeakButton;
    public final Button chatVoiceCallButton;
    public final LinearLayout chatVrModeControls;
    private final LinearLayout rootView;
    public final FloatingActionButton scrollToBottomBtn;
    public final ImageButton sendMessageButton;
    public final EditText sendMessageText;
    public final TypingIndicatorView typingIndicator;
    public final VoiceStatusView voiceStatusView;

    private ChatBinding(LinearLayout rootView, RecyclerView chatLogView, Button chatSpeakButton, Button chatVoiceCallButton, LinearLayout chatVrModeControls, FloatingActionButton scrollToBottomBtn, ImageButton sendMessageButton, EditText sendMessageText, TypingIndicatorView typingIndicator, VoiceStatusView voiceStatusView) {
        this.rootView = rootView;
        this.chatLogView = chatLogView;
        this.chatSpeakButton = chatSpeakButton;
        this.chatVoiceCallButton = chatVoiceCallButton;
        this.chatVrModeControls = chatVrModeControls;
        this.scrollToBottomBtn = scrollToBottomBtn;
        this.sendMessageButton = sendMessageButton;
        this.sendMessageText = sendMessageText;
        this.typingIndicator = typingIndicator;
        this.voiceStatusView = voiceStatusView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ChatBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatBinding bind(View rootView) {
        int id = R.id.chatLogView;
        RecyclerView chatLogView = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.chatLogView);
        if (chatLogView != null) {
            id = R.id.chat_speak_button;
            Button chatSpeakButton = (Button) ViewBindings.findChildViewById(rootView, R.id.chat_speak_button);
            if (chatSpeakButton != null) {
                id = R.id.chat_voice_call_button;
                Button chatVoiceCallButton = (Button) ViewBindings.findChildViewById(rootView, R.id.chat_voice_call_button);
                if (chatVoiceCallButton != null) {
                    id = R.id.chat_vr_mode_controls;
                    LinearLayout chatVrModeControls = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.chat_vr_mode_controls);
                    if (chatVrModeControls != null) {
                        id = R.id.scroll_to_bottom_btn;
                        FloatingActionButton scrollToBottomBtn = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.scroll_to_bottom_btn);
                        if (scrollToBottomBtn != null) {
                            id = R.id.sendMessageButton;
                            ImageButton sendMessageButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.sendMessageButton);
                            if (sendMessageButton != null) {
                                id = R.id.sendMessageText;
                                EditText sendMessageText = (EditText) ViewBindings.findChildViewById(rootView, R.id.sendMessageText);
                                if (sendMessageText != null) {
                                    id = R.id.typing_indicator;
                                    TypingIndicatorView typingIndicator = (TypingIndicatorView) ViewBindings.findChildViewById(rootView, R.id.typing_indicator);
                                    if (typingIndicator != null) {
                                        id = R.id.voice_status_view;
                                        VoiceStatusView voiceStatusView = (VoiceStatusView) ViewBindings.findChildViewById(rootView, R.id.voice_status_view);
                                        if (voiceStatusView != null) {
                                            return new ChatBinding((LinearLayout) rootView, chatLogView, chatSpeakButton, chatVoiceCallButton, chatVrModeControls, scrollToBottomBtn, sendMessageButton, sendMessageText, typingIndicator, voiceStatusView);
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
