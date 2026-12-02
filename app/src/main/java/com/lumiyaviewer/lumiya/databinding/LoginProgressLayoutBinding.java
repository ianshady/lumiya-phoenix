package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class LoginProgressLayoutBinding implements ViewBinding {
    public final ProgressBar connectProgressIndicator;
    public final TextView connectStatusText;
    public final Button loginCancelButton;
    public final RelativeLayout loginProgressLayout;
    private final RelativeLayout rootView;

    private LoginProgressLayoutBinding(RelativeLayout rootView, ProgressBar connectProgressIndicator, TextView connectStatusText, Button loginCancelButton, RelativeLayout loginProgressLayout) {
        this.rootView = rootView;
        this.connectProgressIndicator = connectProgressIndicator;
        this.connectStatusText = connectStatusText;
        this.loginCancelButton = loginCancelButton;
        this.loginProgressLayout = loginProgressLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static LoginProgressLayoutBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static LoginProgressLayoutBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.login_progress_layout, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static LoginProgressLayoutBinding bind(View rootView) {
        int id = R.id.connect_progress_indicator;
        ProgressBar connectProgressIndicator = (ProgressBar) ViewBindings.findChildViewById(rootView, R.id.connect_progress_indicator);
        if (connectProgressIndicator != null) {
            id = R.id.connect_status_text;
            TextView connectStatusText = (TextView) ViewBindings.findChildViewById(rootView, R.id.connect_status_text);
            if (connectStatusText != null) {
                id = R.id.loginCancelButton;
                Button loginCancelButton = (Button) ViewBindings.findChildViewById(rootView, R.id.loginCancelButton);
                if (loginCancelButton != null) {
                    RelativeLayout loginProgressLayout = (RelativeLayout) rootView;
                    return new LoginProgressLayoutBinding((RelativeLayout) rootView, connectProgressIndicator, connectStatusText, loginCancelButton, loginProgressLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
