package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupProfileRoleListItemBinding implements ViewBinding {
    public final TextView roleMemberCount;
    public final ImageView roleMineCheckMark;
    public final TextView roleName;
    private final LinearLayout rootView;

    private GroupProfileRoleListItemBinding(LinearLayout rootView, TextView roleMemberCount, ImageView roleMineCheckMark, TextView roleName) {
        this.rootView = rootView;
        this.roleMemberCount = roleMemberCount;
        this.roleMineCheckMark = roleMineCheckMark;
        this.roleName = roleName;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static GroupProfileRoleListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupProfileRoleListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_profile_role_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupProfileRoleListItemBinding bind(View rootView) {
        int id = R.id.role_member_count;
        TextView roleMemberCount = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_member_count);
        if (roleMemberCount != null) {
            id = R.id.role_mine_check_mark;
            ImageView roleMineCheckMark = (ImageView) ViewBindings.findChildViewById(rootView, R.id.role_mine_check_mark);
            if (roleMineCheckMark != null) {
                id = R.id.role_name;
                TextView roleName = (TextView) ViewBindings.findChildViewById(rootView, R.id.role_name);
                if (roleName != null) {
                    return new GroupProfileRoleListItemBinding((LinearLayout) rootView, roleMemberCount, roleMineCheckMark, roleName);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
