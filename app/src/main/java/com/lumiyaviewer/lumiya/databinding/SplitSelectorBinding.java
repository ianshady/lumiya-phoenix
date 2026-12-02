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
public final class SplitSelectorBinding implements ViewBinding {
    public final DrawerLayout drawerLayout;
    public final ListView leftDrawer;
    private final FrameLayout rootView;
    public final FrameLayout selector;

    private SplitSelectorBinding(FrameLayout rootView, DrawerLayout drawerLayout, ListView leftDrawer, FrameLayout selector) {
        this.rootView = rootView;
        this.drawerLayout = drawerLayout;
        this.leftDrawer = leftDrawer;
        this.selector = selector;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static SplitSelectorBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SplitSelectorBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.split_selector, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SplitSelectorBinding bind(View rootView) {
        int id = R.id.drawer_layout;
        DrawerLayout drawerLayout = (DrawerLayout) ViewBindings.findChildViewById(rootView, R.id.drawer_layout);
        if (drawerLayout != null) {
            id = R.id.left_drawer;
            ListView leftDrawer = (ListView) ViewBindings.findChildViewById(rootView, R.id.left_drawer);
            if (leftDrawer != null) {
                id = R.id.selector;
                FrameLayout selector = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.selector);
                if (selector != null) {
                    return new SplitSelectorBinding((FrameLayout) rootView, drawerLayout, leftDrawer, selector);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
