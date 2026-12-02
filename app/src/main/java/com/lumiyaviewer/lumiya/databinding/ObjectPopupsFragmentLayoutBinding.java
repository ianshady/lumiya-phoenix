package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ObjectPopupsFragmentLayoutBinding implements ViewBinding {
    public final RecyclerView objectPopupsList;
    private final FrameLayout rootView;

    private ObjectPopupsFragmentLayoutBinding(FrameLayout rootView, RecyclerView objectPopupsList) {
        this.rootView = rootView;
        this.objectPopupsList = objectPopupsList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static ObjectPopupsFragmentLayoutBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectPopupsFragmentLayoutBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_popups_fragment_layout, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectPopupsFragmentLayoutBinding bind(View rootView) {
        RecyclerView objectPopupsList = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.objectPopupsList);
        if (objectPopupsList == null) {
            String missingId = rootView.getResources().getResourceName(R.id.objectPopupsList);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new ObjectPopupsFragmentLayoutBinding((FrameLayout) rootView, objectPopupsList);
    }
}
