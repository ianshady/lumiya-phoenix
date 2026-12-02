package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class UiLayerBinding implements ViewBinding {
    private final RelativeLayout rootView;
    public final RelativeLayout uiAlignmentMarker;
    public final ImageButton uiBackButton;
    public final ImageButton uiSettingsButton;

    private UiLayerBinding(RelativeLayout rootView, RelativeLayout uiAlignmentMarker, ImageButton uiBackButton, ImageButton uiSettingsButton) {
        this.rootView = rootView;
        this.uiAlignmentMarker = uiAlignmentMarker;
        this.uiBackButton = uiBackButton;
        this.uiSettingsButton = uiSettingsButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static UiLayerBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UiLayerBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.ui_layer, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UiLayerBinding bind(View rootView) {
        int id = R.id.ui_alignment_marker;
        RelativeLayout uiAlignmentMarker = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.ui_alignment_marker);
        if (uiAlignmentMarker != null) {
            id = R.id.ui_back_button;
            ImageButton uiBackButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.ui_back_button);
            if (uiBackButton != null) {
                id = R.id.ui_settings_button;
                ImageButton uiSettingsButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.ui_settings_button);
                if (uiSettingsButton != null) {
                    return new UiLayerBinding((RelativeLayout) rootView, uiAlignmentMarker, uiBackButton, uiSettingsButton);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
