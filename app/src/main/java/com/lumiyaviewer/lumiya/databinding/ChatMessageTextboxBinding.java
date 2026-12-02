package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatMessageTextboxBinding implements ViewBinding {
    public final Button buttonDialogIgnore;
    public final Button buttonTextBoxSend;
    public final CardView chatMessageCardView;
    public final TextView chatMessageTextView;
    public final LinearLayout dialogButtonsLayout;
    public final TextView dialogResultTextView;
    public final EditText llTextBoxEdit;
    public final LinearLayout lureMessageLayout;
    private final CardView rootView;

    private ChatMessageTextboxBinding(CardView rootView, Button buttonDialogIgnore, Button buttonTextBoxSend, CardView chatMessageCardView, TextView chatMessageTextView, LinearLayout dialogButtonsLayout, TextView dialogResultTextView, EditText llTextBoxEdit, LinearLayout lureMessageLayout) {
        this.rootView = rootView;
        this.buttonDialogIgnore = buttonDialogIgnore;
        this.buttonTextBoxSend = buttonTextBoxSend;
        this.chatMessageCardView = chatMessageCardView;
        this.chatMessageTextView = chatMessageTextView;
        this.dialogButtonsLayout = dialogButtonsLayout;
        this.dialogResultTextView = dialogResultTextView;
        this.llTextBoxEdit = llTextBoxEdit;
        this.lureMessageLayout = lureMessageLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static ChatMessageTextboxBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatMessageTextboxBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_message_textbox, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatMessageTextboxBinding bind(View rootView) {
        int id = R.id.buttonDialogIgnore;
        Button buttonDialogIgnore = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialogIgnore);
        if (buttonDialogIgnore != null) {
            id = R.id.buttonTextBoxSend;
            Button buttonTextBoxSend = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonTextBoxSend);
            if (buttonTextBoxSend != null) {
                CardView chatMessageCardView = (CardView) rootView;
                id = R.id.chatMessageTextView;
                TextView chatMessageTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.chatMessageTextView);
                if (chatMessageTextView != null) {
                    id = R.id.dialogButtonsLayout;
                    LinearLayout dialogButtonsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.dialogButtonsLayout);
                    if (dialogButtonsLayout != null) {
                        id = R.id.dialogResultTextView;
                        TextView dialogResultTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.dialogResultTextView);
                        if (dialogResultTextView != null) {
                            id = R.id.llTextBoxEdit;
                            EditText llTextBoxEdit = (EditText) ViewBindings.findChildViewById(rootView, R.id.llTextBoxEdit);
                            if (llTextBoxEdit != null) {
                                id = R.id.lureMessageLayout;
                                LinearLayout lureMessageLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.lureMessageLayout);
                                if (lureMessageLayout != null) {
                                    return new ChatMessageTextboxBinding((CardView) rootView, buttonDialogIgnore, buttonTextBoxSend, chatMessageCardView, chatMessageTextView, dialogButtonsLayout, dialogResultTextView, llTextBoxEdit, lureMessageLayout);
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
