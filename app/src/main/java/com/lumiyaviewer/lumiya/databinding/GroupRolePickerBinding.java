package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupRolePickerBinding implements ViewBinding {
    public final LinearLayout rolePickerEmpty;
    public final LinearLayout rolePickerLayout;
    public final ListView rolePickerList;
    private final LinearLayout rootView;

    private GroupRolePickerBinding(LinearLayout rootView, LinearLayout rolePickerEmpty, LinearLayout rolePickerLayout, ListView rolePickerList) {
        this.rootView = rootView;
        this.rolePickerEmpty = rolePickerEmpty;
        this.rolePickerLayout = rolePickerLayout;
        this.rolePickerList = rolePickerList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static GroupRolePickerBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupRolePickerBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_role_picker, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupRolePickerBinding bind(View rootView) {
        int id = R.id.role_picker_empty;
        LinearLayout rolePickerEmpty = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.role_picker_empty);
        if (rolePickerEmpty != null) {
            LinearLayout rolePickerLayout = (LinearLayout) rootView;
            id = R.id.role_picker_list;
            ListView rolePickerList = (ListView) ViewBindings.findChildViewById(rootView, R.id.role_picker_list);
            if (rolePickerList != null) {
                return new GroupRolePickerBinding((LinearLayout) rootView, rolePickerEmpty, rolePickerLayout, rolePickerList);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
