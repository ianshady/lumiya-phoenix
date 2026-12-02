package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class AvatarPickerBinding implements ViewBinding {
    public final FrameLayout avatarPickerExtraContent;
    public final ViewPager avatarPickerPager;
    public final TabLayout avatarPickerTabs;
    private final LinearLayout rootView;

    private AvatarPickerBinding(LinearLayout rootView, FrameLayout avatarPickerExtraContent, ViewPager avatarPickerPager, TabLayout avatarPickerTabs) {
        this.rootView = rootView;
        this.avatarPickerExtraContent = avatarPickerExtraContent;
        this.avatarPickerPager = avatarPickerPager;
        this.avatarPickerTabs = avatarPickerTabs;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static AvatarPickerBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static AvatarPickerBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.avatar_picker, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static AvatarPickerBinding bind(View rootView) {
        int id = R.id.avatar_picker_extra_content;
        FrameLayout avatarPickerExtraContent = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.avatar_picker_extra_content);
        if (avatarPickerExtraContent != null) {
            id = R.id.avatar_picker_pager;
            ViewPager avatarPickerPager = (ViewPager) ViewBindings.findChildViewById(rootView, R.id.avatar_picker_pager);
            if (avatarPickerPager != null) {
                id = R.id.avatar_picker_tabs;
                TabLayout avatarPickerTabs = (TabLayout) ViewBindings.findChildViewById(rootView, R.id.avatar_picker_tabs);
                if (avatarPickerTabs != null) {
                    return new AvatarPickerBinding((LinearLayout) rootView, avatarPickerExtraContent, avatarPickerPager, avatarPickerTabs);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
