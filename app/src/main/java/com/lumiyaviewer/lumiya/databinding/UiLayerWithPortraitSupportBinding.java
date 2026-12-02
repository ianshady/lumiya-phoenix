package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class UiLayerWithPortraitSupportBinding implements ViewBinding {
    private final RelativeLayout rootView;
    public final RelativeLayout uiAlignmentMarker;
    public final BackButtonBinding uiBackButton;
    public final SettingsButtonBinding uiSettingsButton;

    private UiLayerWithPortraitSupportBinding(RelativeLayout rootView, RelativeLayout uiAlignmentMarker, BackButtonBinding uiBackButton, SettingsButtonBinding uiSettingsButton) {
        this.rootView = rootView;
        this.uiAlignmentMarker = uiAlignmentMarker;
        this.uiBackButton = uiBackButton;
        this.uiSettingsButton = uiSettingsButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static UiLayerWithPortraitSupportBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UiLayerWithPortraitSupportBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.ui_layer_with_portrait_support, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UiLayerWithPortraitSupportBinding bind(View rootView) {
        int id = R.id.ui_alignment_marker;
        RelativeLayout uiAlignmentMarker = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.ui_alignment_marker);
        if (uiAlignmentMarker != null) {
            id = R.id.ui_back_button;
            View uiBackButton = ViewBindings.findChildViewById(rootView, R.id.ui_back_button);
            if (uiBackButton != null) {
                BackButtonBinding binding_uiBackButton = BackButtonBinding.bind(uiBackButton);
                id = R.id.ui_settings_button;
                View uiSettingsButton = ViewBindings.findChildViewById(rootView, R.id.ui_settings_button);
                if (uiSettingsButton != null) {
                    SettingsButtonBinding binding_uiSettingsButton = SettingsButtonBinding.bind(uiSettingsButton);
                    return new UiLayerWithPortraitSupportBinding((RelativeLayout) rootView, uiAlignmentMarker, binding_uiBackButton, binding_uiSettingsButton);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
