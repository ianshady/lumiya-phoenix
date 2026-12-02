package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class OfflineNotifyBinding implements ViewBinding {
    public final Button offlineConnectButton;
    public final TextView offlineNotifyMessage;
    public final ProgressBar offlineNotifyReconnect;
    public final LinearLayout offlineNotifyStatusLayout;
    private final LinearLayout rootView;

    private OfflineNotifyBinding(LinearLayout rootView, Button offlineConnectButton, TextView offlineNotifyMessage, ProgressBar offlineNotifyReconnect, LinearLayout offlineNotifyStatusLayout) {
        this.rootView = rootView;
        this.offlineConnectButton = offlineConnectButton;
        this.offlineNotifyMessage = offlineNotifyMessage;
        this.offlineNotifyReconnect = offlineNotifyReconnect;
        this.offlineNotifyStatusLayout = offlineNotifyStatusLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static OfflineNotifyBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static OfflineNotifyBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.offline_notify, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static OfflineNotifyBinding bind(View rootView) {
        int id = R.id.offline_connect_button;
        Button offlineConnectButton = (Button) ViewBindings.findChildViewById(rootView, R.id.offline_connect_button);
        if (offlineConnectButton != null) {
            id = R.id.offline_notify_message;
            TextView offlineNotifyMessage = (TextView) ViewBindings.findChildViewById(rootView, R.id.offline_notify_message);
            if (offlineNotifyMessage != null) {
                id = R.id.offline_notify_reconnect;
                ProgressBar offlineNotifyReconnect = (ProgressBar) ViewBindings.findChildViewById(rootView, R.id.offline_notify_reconnect);
                if (offlineNotifyReconnect != null) {
                    LinearLayout offlineNotifyStatusLayout = (LinearLayout) rootView;
                    return new OfflineNotifyBinding((LinearLayout) rootView, offlineConnectButton, offlineNotifyMessage, offlineNotifyReconnect, offlineNotifyStatusLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
