package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.SafeDrawerLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class SplitOnePanelBinding implements ViewBinding {
    public final FrameLayout details;
    public final LinearLayout detailsWithOnlineStatus;
    public final SafeDrawerLayout drawerLayout;
    public final ListView leftDrawer;
    public final FrameLayout objectPopupsContainer;
    private final FrameLayout rootView;
    public final FrameLayout selector;
    public final FrameLayout splitMainLayout;

    private SplitOnePanelBinding(FrameLayout rootView, FrameLayout details, LinearLayout detailsWithOnlineStatus, SafeDrawerLayout drawerLayout, ListView leftDrawer, FrameLayout objectPopupsContainer, FrameLayout selector, FrameLayout splitMainLayout) {
        this.rootView = rootView;
        this.details = details;
        this.detailsWithOnlineStatus = detailsWithOnlineStatus;
        this.drawerLayout = drawerLayout;
        this.leftDrawer = leftDrawer;
        this.objectPopupsContainer = objectPopupsContainer;
        this.selector = selector;
        this.splitMainLayout = splitMainLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static SplitOnePanelBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SplitOnePanelBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.split_one_panel, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SplitOnePanelBinding bind(View rootView) {
        int id = R.id.details;
        FrameLayout details = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.details);
        if (details != null) {
            id = R.id.detailsWithOnlineStatus;
            LinearLayout detailsWithOnlineStatus = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.detailsWithOnlineStatus);
            if (detailsWithOnlineStatus != null) {
                id = R.id.drawer_layout;
                SafeDrawerLayout drawerLayout = (SafeDrawerLayout) ViewBindings.findChildViewById(rootView, R.id.drawer_layout);
                if (drawerLayout != null) {
                    id = R.id.left_drawer;
                    ListView leftDrawer = (ListView) ViewBindings.findChildViewById(rootView, R.id.left_drawer);
                    if (leftDrawer != null) {
                        id = R.id.object_popups_container;
                        FrameLayout objectPopupsContainer = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.object_popups_container);
                        if (objectPopupsContainer != null) {
                            id = R.id.selector;
                            FrameLayout selector = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.selector);
                            if (selector != null) {
                                id = R.id.splitMainLayout;
                                FrameLayout splitMainLayout = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.splitMainLayout);
                                if (splitMainLayout != null) {
                                    return new SplitOnePanelBinding((FrameLayout) rootView, details, detailsWithOnlineStatus, drawerLayout, leftDrawer, objectPopupsContainer, selector, splitMainLayout);
                                }
                            }
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
