package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class TeleportSlurlBinding implements ViewBinding {
    public final Button buttonTeleport;
    public final Button buttonTeleportCancel;
    private final FrameLayout rootView;
    public final TextView teleportTargetCoords;
    public final TextView teleportTargetName;

    private TeleportSlurlBinding(FrameLayout rootView, Button buttonTeleport, Button buttonTeleportCancel, TextView teleportTargetCoords, TextView teleportTargetName) {
        this.rootView = rootView;
        this.buttonTeleport = buttonTeleport;
        this.buttonTeleportCancel = buttonTeleportCancel;
        this.teleportTargetCoords = teleportTargetCoords;
        this.teleportTargetName = teleportTargetName;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static TeleportSlurlBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TeleportSlurlBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.teleport_slurl, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TeleportSlurlBinding bind(View rootView) {
        int id = R.id.buttonTeleport;
        Button buttonTeleport = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonTeleport);
        if (buttonTeleport != null) {
            id = R.id.buttonTeleportCancel;
            Button buttonTeleportCancel = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonTeleportCancel);
            if (buttonTeleportCancel != null) {
                id = R.id.teleportTargetCoords;
                TextView teleportTargetCoords = (TextView) ViewBindings.findChildViewById(rootView, R.id.teleportTargetCoords);
                if (teleportTargetCoords != null) {
                    id = R.id.teleportTargetName;
                    TextView teleportTargetName = (TextView) ViewBindings.findChildViewById(rootView, R.id.teleportTargetName);
                    if (teleportTargetName != null) {
                        return new TeleportSlurlBinding((FrameLayout) rootView, buttonTeleport, buttonTeleportCancel, teleportTargetCoords, teleportTargetName);
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
