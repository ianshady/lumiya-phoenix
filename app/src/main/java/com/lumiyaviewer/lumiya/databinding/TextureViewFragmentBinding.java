package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.github.chrisbanes.photoview.PhotoView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class TextureViewFragmentBinding implements ViewBinding {
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final PhotoView textureImageView;

    private TextureViewFragmentBinding(LoadingLayout rootView, LoadingLayout loadingLayout, PhotoView textureImageView) {
        this.rootView = rootView;
        this.loadingLayout = loadingLayout;
        this.textureImageView = textureImageView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static TextureViewFragmentBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TextureViewFragmentBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.texture_view_fragment, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TextureViewFragmentBinding bind(View rootView) {
        LoadingLayout loadingLayout = (LoadingLayout) rootView;
        PhotoView textureImageView = (PhotoView) ViewBindings.findChildViewById(rootView, R.id.texture_image_view);
        if (textureImageView == null) {
            String missingId = rootView.getResources().getResourceName(R.id.texture_image_view);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new TextureViewFragmentBinding((LoadingLayout) rootView, loadingLayout, textureImageView);
    }
}
