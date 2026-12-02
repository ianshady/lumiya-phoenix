package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupProfileTabRolesBinding implements ViewBinding {
    public final FloatingActionButton addNewRoleButton;
    public final ListView groupProfileRolesList;
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private GroupProfileTabRolesBinding(LoadingLayout rootView, FloatingActionButton addNewRoleButton, ListView groupProfileRolesList, LoadingLayout loadingLayout, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.addNewRoleButton = addNewRoleButton;
        this.groupProfileRolesList = groupProfileRolesList;
        this.loadingLayout = loadingLayout;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static GroupProfileTabRolesBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupProfileTabRolesBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_profile_tab_roles, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupProfileTabRolesBinding bind(View rootView) {
        int id = R.id.add_new_role_button;
        FloatingActionButton addNewRoleButton = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.add_new_role_button);
        if (addNewRoleButton != null) {
            id = R.id.group_profile_roles_list;
            ListView groupProfileRolesList = (ListView) ViewBindings.findChildViewById(rootView, R.id.group_profile_roles_list);
            if (groupProfileRolesList != null) {
                LoadingLayout loadingLayout = (LoadingLayout) rootView;
                id = R.id.swipe_refresh_layout;
                SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
                if (swipeRefreshLayout != null) {
                    return new GroupProfileTabRolesBinding((LoadingLayout) rootView, addNewRoleButton, groupProfileRolesList, loadingLayout, swipeRefreshLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
