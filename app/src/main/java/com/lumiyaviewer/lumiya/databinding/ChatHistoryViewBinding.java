package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatHistoryViewBinding implements ViewBinding {
    public final TextView chatHistory;
    private final ScrollView rootView;

    private ChatHistoryViewBinding(ScrollView rootView, TextView chatHistory) {
        this.rootView = rootView;
        this.chatHistory = chatHistory;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static ChatHistoryViewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatHistoryViewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_history_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatHistoryViewBinding bind(View rootView) {
        TextView chatHistory = (TextView) ViewBindings.findChildViewById(rootView, R.id.chat_history);
        if (chatHistory == null) {
            String missingId = rootView.getResources().getResourceName(R.id.chat_history);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new ChatHistoryViewBinding((ScrollView) rootView, chatHistory);
    }
}
