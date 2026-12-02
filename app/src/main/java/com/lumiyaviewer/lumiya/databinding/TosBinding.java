package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class TosBinding implements ViewBinding {
    public final LinearLayout linearLayout1;
    private final FrameLayout rootView;
    public final Button tosAcceptButton;
    public final Button tosDeclineButton;
    public final WebView tosView;

    private TosBinding(FrameLayout rootView, LinearLayout linearLayout1, Button tosAcceptButton, Button tosDeclineButton, WebView tosView) {
        this.rootView = rootView;
        this.linearLayout1 = linearLayout1;
        this.tosAcceptButton = tosAcceptButton;
        this.tosDeclineButton = tosDeclineButton;
        this.tosView = tosView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static TosBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TosBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.tos, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TosBinding bind(View rootView) {
        int id = R.id.linearLayout1;
        LinearLayout linearLayout1 = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.linearLayout1);
        if (linearLayout1 != null) {
            id = R.id.tos_accept_button;
            Button tosAcceptButton = (Button) ViewBindings.findChildViewById(rootView, R.id.tos_accept_button);
            if (tosAcceptButton != null) {
                id = R.id.tos_decline_button;
                Button tosDeclineButton = (Button) ViewBindings.findChildViewById(rootView, R.id.tos_decline_button);
                if (tosDeclineButton != null) {
                    id = R.id.tos_view;
                    WebView tosView = (WebView) ViewBindings.findChildViewById(rootView, R.id.tos_view);
                    if (tosView != null) {
                        return new TosBinding((FrameLayout) rootView, linearLayout1, tosAcceptButton, tosDeclineButton, tosView);
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
