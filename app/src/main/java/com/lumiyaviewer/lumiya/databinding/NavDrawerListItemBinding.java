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
public final class NavDrawerListItemBinding implements ViewBinding {
    public final LinearLayout muteListItem;
    public final ImageView navDrawerItemIcon;
    public final TextView navDrawerItemName;
    private final LinearLayout rootView;

    private NavDrawerListItemBinding(LinearLayout rootView, LinearLayout muteListItem, ImageView navDrawerItemIcon, TextView navDrawerItemName) {
        this.rootView = rootView;
        this.muteListItem = muteListItem;
        this.navDrawerItemIcon = navDrawerItemIcon;
        this.navDrawerItemName = navDrawerItemName;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static NavDrawerListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NavDrawerListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.nav_drawer_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static NavDrawerListItemBinding bind(View rootView) {
        LinearLayout muteListItem = (LinearLayout) rootView;
        int id = R.id.navDrawerItemIcon;
        ImageView navDrawerItemIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.navDrawerItemIcon);
        if (navDrawerItemIcon != null) {
            id = R.id.navDrawerItemName;
            TextView navDrawerItemName = (TextView) ViewBindings.findChildViewById(rootView, R.id.navDrawerItemName);
            if (navDrawerItemName != null) {
                return new NavDrawerListItemBinding((LinearLayout) rootView, muteListItem, navDrawerItemIcon, navDrawerItemName);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
