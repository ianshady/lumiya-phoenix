package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupProfileRoleMembersBinding implements ViewBinding {
    public final FloatingActionButton addRoleMemberButton;
    public final RecyclerView groupProfileRoleMembersList;
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private GroupProfileRoleMembersBinding(LoadingLayout rootView, FloatingActionButton addRoleMemberButton, RecyclerView groupProfileRoleMembersList, LoadingLayout loadingLayout, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.addRoleMemberButton = addRoleMemberButton;
        this.groupProfileRoleMembersList = groupProfileRoleMembersList;
        this.loadingLayout = loadingLayout;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static GroupProfileRoleMembersBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupProfileRoleMembersBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_profile_role_members, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupProfileRoleMembersBinding bind(View rootView) {
        int id = R.id.add_role_member_button;
        FloatingActionButton addRoleMemberButton = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.add_role_member_button);
        if (addRoleMemberButton != null) {
            id = R.id.group_profile_role_members_list;
            RecyclerView groupProfileRoleMembersList = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.group_profile_role_members_list);
            if (groupProfileRoleMembersList != null) {
                LoadingLayout loadingLayout = (LoadingLayout) rootView;
                id = R.id.swipe_refresh_layout;
                SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
                if (swipeRefreshLayout != null) {
                    return new GroupProfileRoleMembersBinding((LoadingLayout) rootView, addRoleMemberButton, groupProfileRoleMembersList, loadingLayout, swipeRefreshLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
