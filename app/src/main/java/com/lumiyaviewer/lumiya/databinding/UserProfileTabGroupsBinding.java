package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class UserProfileTabGroupsBinding implements ViewBinding {
    public final ListView groupsListView;
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private UserProfileTabGroupsBinding(LoadingLayout rootView, ListView groupsListView, LoadingLayout loadingLayout, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.groupsListView = groupsListView;
        this.loadingLayout = loadingLayout;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static UserProfileTabGroupsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserProfileTabGroupsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_profile_tab_groups, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserProfileTabGroupsBinding bind(View rootView) {
        int id = R.id.groups_list_view;
        ListView groupsListView = (ListView) ViewBindings.findChildViewById(rootView, R.id.groups_list_view);
        if (groupsListView != null) {
            LoadingLayout loadingLayout = (LoadingLayout) rootView;
            id = R.id.swipe_refresh_layout;
            SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
            if (swipeRefreshLayout != null) {
                return new UserProfileTabGroupsBinding((LoadingLayout) rootView, groupsListView, loadingLayout, swipeRefreshLayout);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
