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
public final class ChatMessageSessionMarkBinding implements ViewBinding {
    public final TextView chatMessageTextView;
    private final LinearLayout rootView;

    private ChatMessageSessionMarkBinding(LinearLayout rootView, TextView chatMessageTextView) {
        this.rootView = rootView;
        this.chatMessageTextView = chatMessageTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ChatMessageSessionMarkBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatMessageSessionMarkBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_message_session_mark, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatMessageSessionMarkBinding bind(View rootView) {
        TextView chatMessageTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.chatMessageTextView);
        if (chatMessageTextView == null) {
            String missingId = rootView.getResources().getResourceName(R.id.chatMessageTextView);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new ChatMessageSessionMarkBinding((LinearLayout) rootView, chatMessageTextView);
    }
}
