package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupProfileNewBinding implements ViewBinding {
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final ViewPager userProfilePager;
    public final TabLayout userProfileTabs;

    private GroupProfileNewBinding(LoadingLayout rootView, LoadingLayout loadingLayout, ViewPager userProfilePager, TabLayout userProfileTabs) {
        this.rootView = rootView;
        this.loadingLayout = loadingLayout;
        this.userProfilePager = userProfilePager;
        this.userProfileTabs = userProfileTabs;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static GroupProfileNewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupProfileNewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_profile_new, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupProfileNewBinding bind(View rootView) {
        LoadingLayout loadingLayout = (LoadingLayout) rootView;
        int id = R.id.user_profile_pager;
        ViewPager userProfilePager = (ViewPager) ViewBindings.findChildViewById(rootView, R.id.user_profile_pager);
        if (userProfilePager != null) {
            id = R.id.user_profile_tabs;
            TabLayout userProfileTabs = (TabLayout) ViewBindings.findChildViewById(rootView, R.id.user_profile_tabs);
            if (userProfileTabs != null) {
                return new GroupProfileNewBinding((LoadingLayout) rootView, loadingLayout, userProfilePager, userProfileTabs);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
