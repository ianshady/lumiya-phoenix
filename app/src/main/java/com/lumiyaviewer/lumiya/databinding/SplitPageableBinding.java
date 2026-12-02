package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import androidx.viewpager.widget.ViewPager;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class SplitPageableBinding implements ViewBinding {
    public final ViewPager pager;
    private final FrameLayout rootView;

    private SplitPageableBinding(FrameLayout rootView, ViewPager pager) {
        this.rootView = rootView;
        this.pager = pager;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static SplitPageableBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SplitPageableBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.split_pageable, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SplitPageableBinding bind(View rootView) {
        ViewPager pager = (ViewPager) ViewBindings.findChildViewById(rootView, R.id.pager);
        if (pager == null) {
            String missingId = rootView.getResources().getResourceName(R.id.pager);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new SplitPageableBinding((FrameLayout) rootView, pager);
    }
}
