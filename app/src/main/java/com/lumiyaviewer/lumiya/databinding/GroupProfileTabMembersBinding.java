package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupProfileTabMembersBinding implements ViewBinding {
    public final RecyclerView groupProfileMembersList;
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private GroupProfileTabMembersBinding(LoadingLayout rootView, RecyclerView groupProfileMembersList, LoadingLayout loadingLayout, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.groupProfileMembersList = groupProfileMembersList;
        this.loadingLayout = loadingLayout;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static GroupProfileTabMembersBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupProfileTabMembersBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_profile_tab_members, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupProfileTabMembersBinding bind(View rootView) {
        int id = R.id.group_profile_members_list;
        RecyclerView groupProfileMembersList = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.group_profile_members_list);
        if (groupProfileMembersList != null) {
            LoadingLayout loadingLayout = (LoadingLayout) rootView;
            id = R.id.swipe_refresh_layout;
            SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
            if (swipeRefreshLayout != null) {
                return new GroupProfileTabMembersBinding((LoadingLayout) rootView, groupProfileMembersList, loadingLayout, swipeRefreshLayout);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
