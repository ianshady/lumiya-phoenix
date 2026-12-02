package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.viewbinding.ViewBinding;
import com.google.android.material.internal.CheckableImageButton;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class DesignTextInputPasswordIconBinding implements ViewBinding {
    private final CheckableImageButton rootView;
    public final CheckableImageButton textInputPasswordToggle;

    private DesignTextInputPasswordIconBinding(CheckableImageButton rootView, CheckableImageButton textInputPasswordToggle) {
        this.rootView = rootView;
        this.textInputPasswordToggle = textInputPasswordToggle;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CheckableImageButton getRoot() {
        return this.rootView;
    }

    public static DesignTextInputPasswordIconBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static DesignTextInputPasswordIconBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.design_text_input_password_icon, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static DesignTextInputPasswordIconBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        CheckableImageButton textInputPasswordToggle = (CheckableImageButton) rootView;
        return new DesignTextInputPasswordIconBinding((CheckableImageButton) rootView, textInputPasswordToggle);
    }
}
