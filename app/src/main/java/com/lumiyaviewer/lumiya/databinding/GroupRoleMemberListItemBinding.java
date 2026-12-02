package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupRoleMemberListItemBinding implements ViewBinding {
    public final ImageButton roleMemberRemoveButton;
    private final LinearLayout rootView;
    public final TextView userNameTextView;
    public final ChatterPicView userPicView;

    private GroupRoleMemberListItemBinding(LinearLayout rootView, ImageButton roleMemberRemoveButton, TextView userNameTextView, ChatterPicView userPicView) {
        this.rootView = rootView;
        this.roleMemberRemoveButton = roleMemberRemoveButton;
        this.userNameTextView = userNameTextView;
        this.userPicView = userPicView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static GroupRoleMemberListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupRoleMemberListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_role_member_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupRoleMemberListItemBinding bind(View rootView) {
        int id = R.id.role_member_remove_button;
        ImageButton roleMemberRemoveButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.role_member_remove_button);
        if (roleMemberRemoveButton != null) {
            id = R.id.userNameTextView;
            TextView userNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.userNameTextView);
            if (userNameTextView != null) {
                id = R.id.userPicView;
                ChatterPicView userPicView = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.userPicView);
                if (userPicView != null) {
                    return new GroupRoleMemberListItemBinding((LinearLayout) rootView, roleMemberRemoveButton, userNameTextView, userPicView);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
