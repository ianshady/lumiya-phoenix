package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class SettingsPageSelectorBinding implements ViewBinding {
    private final LinearLayout rootView;
    public final ListView settingsPageList;

    private SettingsPageSelectorBinding(LinearLayout rootView, ListView settingsPageList) {
        this.rootView = rootView;
        this.settingsPageList = settingsPageList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static SettingsPageSelectorBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SettingsPageSelectorBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.settings_page_selector, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SettingsPageSelectorBinding bind(View rootView) {
        ListView settingsPageList = (ListView) ViewBindings.findChildViewById(rootView, R.id.settings_page_list);
        if (settingsPageList == null) {
            String missingId = rootView.getResources().getResourceName(R.id.settings_page_list);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new SettingsPageSelectorBinding((LinearLayout) rootView, settingsPageList);
    }
}
