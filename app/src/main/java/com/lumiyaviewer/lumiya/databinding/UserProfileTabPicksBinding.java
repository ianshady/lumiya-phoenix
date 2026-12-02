package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class UserProfileTabPicksBinding implements ViewBinding {
    public final FloatingActionButton addNewPickButton;
    public final LoadingLayout loadingLayout;
    public final ListView picksListView;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private UserProfileTabPicksBinding(LoadingLayout rootView, FloatingActionButton addNewPickButton, LoadingLayout loadingLayout, ListView picksListView, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.addNewPickButton = addNewPickButton;
        this.loadingLayout = loadingLayout;
        this.picksListView = picksListView;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static UserProfileTabPicksBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserProfileTabPicksBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_profile_tab_picks, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserProfileTabPicksBinding bind(View rootView) {
        int id = R.id.add_new_pick_button;
        FloatingActionButton addNewPickButton = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.add_new_pick_button);
        if (addNewPickButton != null) {
            LoadingLayout loadingLayout = (LoadingLayout) rootView;
            id = R.id.picks_list_view;
            ListView picksListView = (ListView) ViewBindings.findChildViewById(rootView, R.id.picks_list_view);
            if (picksListView != null) {
                id = R.id.swipe_refresh_layout;
                SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
                if (swipeRefreshLayout != null) {
                    return new UserProfileTabPicksBinding((LoadingLayout) rootView, addNewPickButton, loadingLayout, picksListView, swipeRefreshLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
