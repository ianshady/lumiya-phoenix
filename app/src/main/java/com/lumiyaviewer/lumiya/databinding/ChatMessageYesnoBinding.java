package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatMessageYesnoBinding implements ViewBinding {
    public final Button buttonYesNoAccept;
    public final Button buttonYesNoDecline;
    public final CardView chatMessageCardView;
    public final TextView chatMessageTextView;
    public final LinearLayout lureMessageLayout;
    private final CardView rootView;
    public final LinearLayout yesNoButtonsLayout;
    public final TextView yesNoMessageTextView;

    private ChatMessageYesnoBinding(CardView rootView, Button buttonYesNoAccept, Button buttonYesNoDecline, CardView chatMessageCardView, TextView chatMessageTextView, LinearLayout lureMessageLayout, LinearLayout yesNoButtonsLayout, TextView yesNoMessageTextView) {
        this.rootView = rootView;
        this.buttonYesNoAccept = buttonYesNoAccept;
        this.buttonYesNoDecline = buttonYesNoDecline;
        this.chatMessageCardView = chatMessageCardView;
        this.chatMessageTextView = chatMessageTextView;
        this.lureMessageLayout = lureMessageLayout;
        this.yesNoButtonsLayout = yesNoButtonsLayout;
        this.yesNoMessageTextView = yesNoMessageTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static ChatMessageYesnoBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatMessageYesnoBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_message_yesno, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatMessageYesnoBinding bind(View rootView) {
        int id = R.id.buttonYesNoAccept;
        Button buttonYesNoAccept = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonYesNoAccept);
        if (buttonYesNoAccept != null) {
            id = R.id.buttonYesNoDecline;
            Button buttonYesNoDecline = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonYesNoDecline);
            if (buttonYesNoDecline != null) {
                CardView chatMessageCardView = (CardView) rootView;
                id = R.id.chatMessageTextView;
                TextView chatMessageTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.chatMessageTextView);
                if (chatMessageTextView != null) {
                    id = R.id.lureMessageLayout;
                    LinearLayout lureMessageLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.lureMessageLayout);
                    if (lureMessageLayout != null) {
                        id = R.id.yesNoButtonsLayout;
                        LinearLayout yesNoButtonsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.yesNoButtonsLayout);
                        if (yesNoButtonsLayout != null) {
                            id = R.id.yesNoMessageTextView;
                            TextView yesNoMessageTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.yesNoMessageTextView);
                            if (yesNoMessageTextView != null) {
                                return new ChatMessageYesnoBinding((CardView) rootView, buttonYesNoAccept, buttonYesNoDecline, chatMessageCardView, chatMessageTextView, lureMessageLayout, yesNoButtonsLayout, yesNoMessageTextView);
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
