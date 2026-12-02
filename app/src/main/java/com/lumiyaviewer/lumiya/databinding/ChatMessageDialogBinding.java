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
public final class ChatMessageDialogBinding implements ViewBinding {
    public final Button buttonDialog1;
    public final Button buttonDialog10;
    public final Button buttonDialog11;
    public final Button buttonDialog12;
    public final Button buttonDialog2;
    public final Button buttonDialog3;
    public final Button buttonDialog4;
    public final Button buttonDialog5;
    public final Button buttonDialog6;
    public final Button buttonDialog7;
    public final Button buttonDialog8;
    public final Button buttonDialog9;
    public final Button buttonDialogIgnore;
    public final CardView chatMessageCardView;
    public final TextView chatMessageTextView;
    public final LinearLayout dialogButtonsLayout;
    public final TextView dialogResultTextView;
    public final LinearLayout lureMessageLayout;
    private final CardView rootView;

    private ChatMessageDialogBinding(CardView rootView, Button buttonDialog1, Button buttonDialog10, Button buttonDialog11, Button buttonDialog12, Button buttonDialog2, Button buttonDialog3, Button buttonDialog4, Button buttonDialog5, Button buttonDialog6, Button buttonDialog7, Button buttonDialog8, Button buttonDialog9, Button buttonDialogIgnore, CardView chatMessageCardView, TextView chatMessageTextView, LinearLayout dialogButtonsLayout, TextView dialogResultTextView, LinearLayout lureMessageLayout) {
        this.rootView = rootView;
        this.buttonDialog1 = buttonDialog1;
        this.buttonDialog10 = buttonDialog10;
        this.buttonDialog11 = buttonDialog11;
        this.buttonDialog12 = buttonDialog12;
        this.buttonDialog2 = buttonDialog2;
        this.buttonDialog3 = buttonDialog3;
        this.buttonDialog4 = buttonDialog4;
        this.buttonDialog5 = buttonDialog5;
        this.buttonDialog6 = buttonDialog6;
        this.buttonDialog7 = buttonDialog7;
        this.buttonDialog8 = buttonDialog8;
        this.buttonDialog9 = buttonDialog9;
        this.buttonDialogIgnore = buttonDialogIgnore;
        this.chatMessageCardView = chatMessageCardView;
        this.chatMessageTextView = chatMessageTextView;
        this.dialogButtonsLayout = dialogButtonsLayout;
        this.dialogResultTextView = dialogResultTextView;
        this.lureMessageLayout = lureMessageLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static ChatMessageDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatMessageDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_message_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatMessageDialogBinding bind(View rootView) {
        int id = R.id.buttonDialog1;
        Button buttonDialog1 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog1);
        if (buttonDialog1 != null) {
            id = R.id.buttonDialog10;
            Button buttonDialog10 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog10);
            if (buttonDialog10 != null) {
                id = R.id.buttonDialog11;
                Button buttonDialog11 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog11);
                if (buttonDialog11 != null) {
                    id = R.id.buttonDialog12;
                    Button buttonDialog12 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog12);
                    if (buttonDialog12 != null) {
                        id = R.id.buttonDialog2;
                        Button buttonDialog2 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog2);
                        if (buttonDialog2 != null) {
                            id = R.id.buttonDialog3;
                            Button buttonDialog3 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog3);
                            if (buttonDialog3 != null) {
                                id = R.id.buttonDialog4;
                                Button buttonDialog4 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog4);
                                if (buttonDialog4 != null) {
                                    id = R.id.buttonDialog5;
                                    Button buttonDialog5 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog5);
                                    if (buttonDialog5 != null) {
                                        id = R.id.buttonDialog6;
                                        Button buttonDialog6 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog6);
                                        if (buttonDialog6 != null) {
                                            id = R.id.buttonDialog7;
                                            Button buttonDialog7 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog7);
                                            if (buttonDialog7 != null) {
                                                id = R.id.buttonDialog8;
                                                Button buttonDialog8 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog8);
                                                if (buttonDialog8 != null) {
                                                    id = R.id.buttonDialog9;
                                                    Button buttonDialog9 = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialog9);
                                                    if (buttonDialog9 != null) {
                                                        id = R.id.buttonDialogIgnore;
                                                        Button buttonDialogIgnore = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonDialogIgnore);
                                                        if (buttonDialogIgnore != null) {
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
                                                                        id = R.id.lureMessageLayout;
                                                                        LinearLayout lureMessageLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.lureMessageLayout);
                                                                        if (lureMessageLayout != null) {
                                                                            return new ChatMessageDialogBinding((CardView) rootView, buttonDialog1, buttonDialog10, buttonDialog11, buttonDialog12, buttonDialog2, buttonDialog3, buttonDialog4, buttonDialog5, buttonDialog6, buttonDialog7, buttonDialog8, buttonDialog9, buttonDialogIgnore, chatMessageCardView, chatMessageTextView, dialogButtonsLayout, dialogResultTextView, lureMessageLayout);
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
