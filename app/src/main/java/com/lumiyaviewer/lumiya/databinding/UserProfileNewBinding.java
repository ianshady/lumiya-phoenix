package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class UserProfileNewBinding implements ViewBinding {
    private final LinearLayout rootView;
    public final ViewPager userProfilePager;
    public final TabLayout userProfileTabs;

    private UserProfileNewBinding(LinearLayout rootView, ViewPager userProfilePager, TabLayout userProfileTabs) {
        this.rootView = rootView;
        this.userProfilePager = userProfilePager;
        this.userProfileTabs = userProfileTabs;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static UserProfileNewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserProfileNewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_profile_new, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserProfileNewBinding bind(View rootView) {
        int id = R.id.user_profile_pager;
        ViewPager userProfilePager = (ViewPager) ViewBindings.findChildViewById(rootView, R.id.user_profile_pager);
        if (userProfilePager != null) {
            id = R.id.user_profile_tabs;
            TabLayout userProfileTabs = (TabLayout) ViewBindings.findChildViewById(rootView, R.id.user_profile_tabs);
            if (userProfileTabs != null) {
                return new UserProfileNewBinding((LinearLayout) rootView, userProfilePager, userProfileTabs);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
