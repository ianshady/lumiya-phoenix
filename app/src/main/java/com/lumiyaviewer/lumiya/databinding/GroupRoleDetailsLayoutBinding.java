package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupRoleDetailsLayoutBinding implements ViewBinding {
    public final Button buttonViewRoleMembers;
    public final CardView groupRoleMembersCardView;
    public final CardView groupRoleNameCardView;
    public final CardView groupRolePermCardView;
    public final LoadingLayout loadingLayout;
    public final ScrollView profileScroll;
    public final EditText roleDescriptionEdit;
    public final TextView roleDescriptionLabel;
    public final TextView roleDescriptionView;
    public final TextView roleMemberCount;
    public final EditText roleNameEdit;
    public final TextView roleNameLabel;
    public final TextView roleNameView;
    public final LinearLayout rolePermissionListLayout;
    public final EditText roleTitleEdit;
    public final TextView roleTitleLabel;
    public final TextView roleTitleView;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private GroupRoleDetailsLayoutBinding(LoadingLayout rootView, Button buttonViewRoleMembers, CardView groupRoleMembersCardView, CardView groupRoleNameCardView, CardView groupRolePermCardView, LoadingLayout loadingLayout, ScrollView profileScroll, EditText roleDescriptionEdit, TextView roleDescriptionLabel, TextView roleDescriptionView, TextView roleMemberCount, EditText roleNameEdit, TextView roleNameLabel, TextView roleNameView, LinearLayout rolePermissionListLayout, EditText roleTitleEdit, TextView roleTitleLabel, TextView roleTitleView, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.buttonViewRoleMembers = buttonViewRoleMembers;
        this.groupRoleMembersCardView = groupRoleMembersCardView;
        this.groupRoleNameCardView = groupRoleNameCardView;
        this.groupRolePermCardView = groupRolePermCardView;
        this.loadingLayout = loadingLayout;
        this.profileScroll = profileScroll;
        this.roleDescriptionEdit = roleDescriptionEdit;
        this.roleDescriptionLabel = roleDescriptionLabel;
        this.roleDescriptionView = roleDescriptionView;
        this.roleMemberCount = roleMemberCount;
        this.roleNameEdit = roleNameEdit;
        this.roleNameLabel = roleNameLabel;
        this.roleNameView = roleNameView;
        this.rolePermissionListLayout = rolePermissionListLayout;
        this.roleTitleEdit = roleTitleEdit;
        this.roleTitleLabel = roleTitleLabel;
        this.roleTitleView = roleTitleView;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static GroupRoleDetailsLayoutBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupRoleDetailsLayoutBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_role_details_layout, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupRoleDetailsLayoutBinding bind(View rootView) {
        int id = R.id.button_view_role_members;
        Button buttonViewRoleMembers = (Button) ViewBindings.findChildViewById(rootView, R.id.button_view_role_members);
        if (buttonViewRoleMembers != null) {
            id = R.id.group_role_members_card_view;
            CardView groupRoleMembersCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_role_members_card_view);
            if (groupRoleMembersCardView != null) {
                id = R.id.group_role_name_card_view;
                CardView groupRoleNameCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_role_name_card_view);
                if (groupRoleNameCardView != null) {
                    id = R.id.group_role_perm_card_view;
                    CardView groupRolePermCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_role_perm_card_view);
                    if (groupRolePermCardView != null) {
                        LoadingLayout loadingLayout = (LoadingLayout) rootView;
                        id = R.id.profile_scroll;
                        ScrollView profileScroll = (ScrollView) ViewBindings.findChildViewById(rootView, R.id.profile_scroll);
                        if (profileScroll != null) {
                            id = R.id.role_description_edit;
                            EditText roleDescriptionEdit = (EditText) ViewBindings.findChildViewById(rootView, R.id.role_description_edit);
                            if (roleDescriptionEdit != null) {
                                id = R.id.role_description_label;
                                TextView roleDescriptionLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_description_label);
                                if (roleDescriptionLabel != null) {
                                    id = R.id.role_description_view;
                                    TextView roleDescriptionView = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_description_view);
                                    if (roleDescriptionView != null) {
                                        id = R.id.role_member_count;
                                        TextView roleMemberCount = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_member_count);
                                        if (roleMemberCount != null) {
                                            id = R.id.role_name_edit;
                                            EditText roleNameEdit = (EditText) ViewBindings.findChildViewById(rootView, R.id.role_name_edit);
                                            if (roleNameEdit != null) {
                                                id = R.id.role_name_label;
                                                TextView roleNameLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_name_label);
                                                if (roleNameLabel != null) {
                                                    id = R.id.role_name_view;
                                                    TextView roleNameView = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_name_view);
                                                    if (roleNameView != null) {
                                                        id = R.id.role_permission_list_layout;
                                                        LinearLayout rolePermissionListLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.role_permission_list_layout);
                                                        if (rolePermissionListLayout != null) {
                                                            id = R.id.role_title_edit;
                                                            EditText roleTitleEdit = (EditText) ViewBindings.findChildViewById(rootView, R.id.role_title_edit);
                                                            if (roleTitleEdit != null) {
                                                                id = R.id.role_title_label;
                                                                TextView roleTitleLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_title_label);
                                                                if (roleTitleLabel != null) {
                                                                    id = R.id.role_title_view;
                                                                    TextView roleTitleView = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_title_view);
                                                                    if (roleTitleView != null) {
                                                                        id = R.id.swipe_refresh_layout;
                                                                        SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
                                                                        if (swipeRefreshLayout != null) {
                                                                            return new GroupRoleDetailsLayoutBinding((LoadingLayout) rootView, buttonViewRoleMembers, groupRoleMembersCardView, groupRoleNameCardView, groupRolePermCardView, loadingLayout, profileScroll, roleDescriptionEdit, roleDescriptionLabel, roleDescriptionView, roleMemberCount, roleNameEdit, roleNameLabel, roleNameView, rolePermissionListLayout, roleTitleEdit, roleTitleLabel, roleTitleView, swipeRefreshLayout);
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
