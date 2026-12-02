package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ProfileGroupListItemBinding implements ViewBinding {
    public final LinearLayout contactListItemLayout;
    public final TextView groupNameTextView;
    public final TextView groupTitleTextView;
    private final LinearLayout rootView;

    private ProfileGroupListItemBinding(LinearLayout rootView, LinearLayout contactListItemLayout, TextView groupNameTextView, TextView groupTitleTextView) {
        this.rootView = rootView;
        this.contactListItemLayout = contactListItemLayout;
        this.groupNameTextView = groupNameTextView;
        this.groupTitleTextView = groupTitleTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ProfileGroupListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ProfileGroupListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.profile_group_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ProfileGroupListItemBinding bind(View rootView) {
        LinearLayout contactListItemLayout = (LinearLayout) rootView;
        int id = R.id.groupNameTextView;
        TextView groupNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.groupNameTextView);
        if (groupNameTextView != null) {
            id = R.id.groupTitleTextView;
            TextView groupTitleTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.groupTitleTextView);
            if (groupTitleTextView != null) {
                return new ProfileGroupListItemBinding((LinearLayout) rootView, contactListItemLayout, groupNameTextView, groupTitleTextView);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
