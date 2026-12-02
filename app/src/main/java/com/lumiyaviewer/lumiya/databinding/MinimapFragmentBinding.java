package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.minimap.EmptyStateView;
import com.lumiyaviewer.lumiya.ui.minimap.MinimapView;
import com.lumiyaviewer.lumiya.ui.minimap.SkeletonTileGridView;

/* JADX INFO: loaded from: classes19.dex */
public final class MinimapFragmentBinding implements ViewBinding {
    public final EmptyStateView emptyStateView;
    public final MinimapView minimapView;
    private final FrameLayout rootView;
    public final SkeletonTileGridView skeletonTileGridView;

    private MinimapFragmentBinding(FrameLayout rootView, EmptyStateView emptyStateView, MinimapView minimapView, SkeletonTileGridView skeletonTileGridView) {
        this.rootView = rootView;
        this.emptyStateView = emptyStateView;
        this.minimapView = minimapView;
        this.skeletonTileGridView = skeletonTileGridView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static MinimapFragmentBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MinimapFragmentBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.minimap_fragment, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MinimapFragmentBinding bind(View rootView) {
        int id = R.id.emptyStateView;
        EmptyStateView emptyStateView = (EmptyStateView) ViewBindings.findChildViewById(rootView, R.id.emptyStateView);
        if (emptyStateView != null) {
            id = R.id.minimapView;
            MinimapView minimapView = (MinimapView) ViewBindings.findChildViewById(rootView, R.id.minimapView);
            if (minimapView != null) {
                id = R.id.skeletonTileGridView;
                SkeletonTileGridView skeletonTileGridView = (SkeletonTileGridView) ViewBindings.findChildViewById(rootView, R.id.skeletonTileGridView);
                if (skeletonTileGridView != null) {
                    return new MinimapFragmentBinding((FrameLayout) rootView, emptyStateView, minimapView, skeletonTileGridView);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
