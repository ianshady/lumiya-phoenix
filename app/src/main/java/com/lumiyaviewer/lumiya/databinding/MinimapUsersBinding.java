package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class MinimapUsersBinding implements ViewBinding {
    public final TextView empty;
    public final RecyclerView minimapUsersList;
    private final FrameLayout rootView;

    private MinimapUsersBinding(FrameLayout rootView, TextView empty, RecyclerView minimapUsersList) {
        this.rootView = rootView;
        this.empty = empty;
        this.minimapUsersList = minimapUsersList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static MinimapUsersBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MinimapUsersBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.minimap_users, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MinimapUsersBinding bind(View rootView) {
        int id = android.R.id.empty;
        TextView empty = (TextView) ViewBindings.findChildViewById(rootView, android.R.id.empty);
        if (empty != null) {
            id = R.id.minimap_users_list;
            RecyclerView minimapUsersList = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.minimap_users_list);
            if (minimapUsersList != null) {
                return new MinimapUsersBinding((FrameLayout) rootView, empty, minimapUsersList);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
