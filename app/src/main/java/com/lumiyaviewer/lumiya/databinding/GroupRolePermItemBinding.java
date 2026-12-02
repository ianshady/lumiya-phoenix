package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupRolePermItemBinding implements ViewBinding {
    public final CheckedTextView rolePermissionName;
    private final CheckedTextView rootView;

    private GroupRolePermItemBinding(CheckedTextView rootView, CheckedTextView rolePermissionName) {
        this.rootView = rootView;
        this.rolePermissionName = rolePermissionName;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CheckedTextView getRoot() {
        return this.rootView;
    }

    public static GroupRolePermItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupRolePermItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_role_perm_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupRolePermItemBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        CheckedTextView rolePermissionName = (CheckedTextView) rootView;
        return new GroupRolePermItemBinding((CheckedTextView) rootView, rolePermissionName);
    }
}
