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
public final class WhatsNewBinding implements ViewBinding {
    public final ScrollView newsScrollView;
    private final ScrollView rootView;
    public final TextView whatsnewCaption;
    public final TextView whatsnewText;

    private WhatsNewBinding(ScrollView rootView, ScrollView newsScrollView, TextView whatsnewCaption, TextView whatsnewText) {
        this.rootView = rootView;
        this.newsScrollView = newsScrollView;
        this.whatsnewCaption = whatsnewCaption;
        this.whatsnewText = whatsnewText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static WhatsNewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static WhatsNewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.whats_new, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static WhatsNewBinding bind(View rootView) {
        ScrollView newsScrollView = (ScrollView) rootView;
        int id = R.id.whatsnewCaption;
        TextView whatsnewCaption = (TextView) ViewBindings.findChildViewById(rootView, R.id.whatsnewCaption);
        if (whatsnewCaption != null) {
            id = R.id.whatsnewText;
            TextView whatsnewText = (TextView) ViewBindings.findChildViewById(rootView, R.id.whatsnewText);
            if (whatsnewText != null) {
                return new WhatsNewBinding((ScrollView) rootView, newsScrollView, whatsnewCaption, whatsnewText);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
