package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatMessageBinding implements ViewBinding {
    public final RelativeLayout chatMessageBubble;
    public final ChatterPicView chatMessageSourceIcon;
    public final ChatterPicView chatMessageSourceIconRight;
    public final TextView chatMessageTextView;
    public final TextView chatMessageTimestamp;
    private final LinearLayout rootView;

    private ChatMessageBinding(LinearLayout rootView, RelativeLayout chatMessageBubble, ChatterPicView chatMessageSourceIcon, ChatterPicView chatMessageSourceIconRight, TextView chatMessageTextView, TextView chatMessageTimestamp) {
        this.rootView = rootView;
        this.chatMessageBubble = chatMessageBubble;
        this.chatMessageSourceIcon = chatMessageSourceIcon;
        this.chatMessageSourceIconRight = chatMessageSourceIconRight;
        this.chatMessageTextView = chatMessageTextView;
        this.chatMessageTimestamp = chatMessageTimestamp;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ChatMessageBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatMessageBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_message, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatMessageBinding bind(View rootView) {
        int id = R.id.chatMessageBubble;
        RelativeLayout chatMessageBubble = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.chatMessageBubble);
        if (chatMessageBubble != null) {
            id = R.id.chatMessageSourceIcon;
            ChatterPicView chatMessageSourceIcon = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.chatMessageSourceIcon);
            if (chatMessageSourceIcon != null) {
                id = R.id.chatMessageSourceIconRight;
                ChatterPicView chatMessageSourceIconRight = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.chatMessageSourceIconRight);
                if (chatMessageSourceIconRight != null) {
                    id = R.id.chatMessageTextView;
                    TextView chatMessageTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.chatMessageTextView);
                    if (chatMessageTextView != null) {
                        id = R.id.chatMessageTimestamp;
                        TextView chatMessageTimestamp = (TextView) ViewBindings.findChildViewById(rootView, R.id.chatMessageTimestamp);
                        if (chatMessageTimestamp != null) {
                            return new ChatMessageBinding((LinearLayout) rootView, chatMessageBubble, chatMessageSourceIcon, chatMessageSourceIconRight, chatMessageTextView, chatMessageTimestamp);
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
