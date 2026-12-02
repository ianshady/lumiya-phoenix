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
public final class GroupMemberRolesBinding implements ViewBinding {
    public final LoadingLayout loadingLayout;
    public final ListView memberRolesList;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private GroupMemberRolesBinding(LoadingLayout rootView, LoadingLayout loadingLayout, ListView memberRolesList, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.loadingLayout = loadingLayout;
        this.memberRolesList = memberRolesList;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static GroupMemberRolesBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupMemberRolesBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_member_roles, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupMemberRolesBinding bind(View rootView) {
        LoadingLayout loadingLayout = (LoadingLayout) rootView;
        int id = R.id.member_roles_list;
        ListView memberRolesList = (ListView) ViewBindings.findChildViewById(rootView, R.id.member_roles_list);
        if (memberRolesList != null) {
            id = R.id.swipe_refresh_layout;
            SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
            if (swipeRefreshLayout != null) {
                return new GroupMemberRolesBinding((LoadingLayout) rootView, loadingLayout, memberRolesList, swipeRefreshLayout);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
