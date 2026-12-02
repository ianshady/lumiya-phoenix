package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupMemberRoleListItemBinding implements ViewBinding {
    public final CheckedTextView roleNameCheckedText;
    private final CheckedTextView rootView;

    private GroupMemberRoleListItemBinding(CheckedTextView rootView, CheckedTextView roleNameCheckedText) {
        this.rootView = rootView;
        this.roleNameCheckedText = roleNameCheckedText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CheckedTextView getRoot() {
        return this.rootView;
    }

    public static GroupMemberRoleListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupMemberRoleListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_member_role_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupMemberRoleListItemBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        CheckedTextView roleNameCheckedText = (CheckedTextView) rootView;
        return new GroupMemberRoleListItemBinding((CheckedTextView) rootView, roleNameCheckedText);
    }
}
