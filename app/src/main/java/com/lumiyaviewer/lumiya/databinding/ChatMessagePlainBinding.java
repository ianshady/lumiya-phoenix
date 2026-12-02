package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatMessagePlainBinding implements ViewBinding {
    public final TextView chatMessageTextView;
    private final LinearLayout rootView;

    private ChatMessagePlainBinding(LinearLayout rootView, TextView chatMessageTextView) {
        this.rootView = rootView;
        this.chatMessageTextView = chatMessageTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ChatMessagePlainBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatMessagePlainBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_message_plain, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatMessagePlainBinding bind(View rootView) {
        TextView chatMessageTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.chatMessageTextView);
        if (chatMessageTextView == null) {
            String missingId = rootView.getResources().getResourceName(R.id.chatMessageTextView);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new ChatMessagePlainBinding((LinearLayout) rootView, chatMessageTextView);
    }
}
