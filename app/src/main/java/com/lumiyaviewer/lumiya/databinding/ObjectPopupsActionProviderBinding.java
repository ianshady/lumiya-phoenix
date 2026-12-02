package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ObjectPopupsActionProviderBinding implements ViewBinding {
    public final TextView popupCountTextView;
    private final FrameLayout rootView;

    private ObjectPopupsActionProviderBinding(FrameLayout rootView, TextView popupCountTextView) {
        this.rootView = rootView;
        this.popupCountTextView = popupCountTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static ObjectPopupsActionProviderBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectPopupsActionProviderBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_popups_action_provider, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectPopupsActionProviderBinding bind(View rootView) {
        TextView popupCountTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.popupCountTextView);
        if (popupCountTextView == null) {
            String missingId = rootView.getResources().getResourceName(R.id.popupCountTextView);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new ObjectPopupsActionProviderBinding((FrameLayout) rootView, popupCountTextView);
    }
}
