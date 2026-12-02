package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ListView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class SplitDetailsBinding implements ViewBinding {
    public final FrameLayout details;
    public final DrawerLayout drawerLayout;
    public final ListView leftDrawer;
    private final FrameLayout rootView;

    private SplitDetailsBinding(FrameLayout rootView, FrameLayout details, DrawerLayout drawerLayout, ListView leftDrawer) {
        this.rootView = rootView;
        this.details = details;
        this.drawerLayout = drawerLayout;
        this.leftDrawer = leftDrawer;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static SplitDetailsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SplitDetailsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.split_details, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SplitDetailsBinding bind(View rootView) {
        int id = R.id.details;
        FrameLayout details = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.details);
        if (details != null) {
            id = R.id.drawer_layout;
            DrawerLayout drawerLayout = (DrawerLayout) ViewBindings.findChildViewById(rootView, R.id.drawer_layout);
            if (drawerLayout != null) {
                id = R.id.left_drawer;
                ListView leftDrawer = (ListView) ViewBindings.findChildViewById(rootView, R.id.left_drawer);
                if (leftDrawer != null) {
                    return new SplitDetailsBinding((FrameLayout) rootView, details, drawerLayout, leftDrawer);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
