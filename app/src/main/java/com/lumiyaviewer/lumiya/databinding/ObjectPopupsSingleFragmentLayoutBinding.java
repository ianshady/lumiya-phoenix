package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ObjectPopupsSingleFragmentLayoutBinding implements ViewBinding {
    private final CoordinatorLayout rootView;
    public final CoordinatorLayout singleObjectPopupContainer;
    public final View touchCaptureView;

    private ObjectPopupsSingleFragmentLayoutBinding(CoordinatorLayout rootView, CoordinatorLayout singleObjectPopupContainer, View touchCaptureView) {
        this.rootView = rootView;
        this.singleObjectPopupContainer = singleObjectPopupContainer;
        this.touchCaptureView = touchCaptureView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CoordinatorLayout getRoot() {
        return this.rootView;
    }

    public static ObjectPopupsSingleFragmentLayoutBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectPopupsSingleFragmentLayoutBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_popups_single_fragment_layout, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectPopupsSingleFragmentLayoutBinding bind(View rootView) {
        CoordinatorLayout singleObjectPopupContainer = (CoordinatorLayout) rootView;
        View touchCaptureView = ViewBindings.findChildViewById(rootView, R.id.touch_capture_view);
        if (touchCaptureView == null) {
            String missingId = rootView.getResources().getResourceName(R.id.touch_capture_view);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new ObjectPopupsSingleFragmentLayoutBinding((CoordinatorLayout) rootView, singleObjectPopupContainer, touchCaptureView);
    }
}
