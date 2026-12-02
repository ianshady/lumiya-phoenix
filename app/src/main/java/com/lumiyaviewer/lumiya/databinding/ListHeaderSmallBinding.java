package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ListHeaderSmallBinding implements ViewBinding {
    public final TextView listHeaderSmallTitle;
    private final TextView rootView;

    private ListHeaderSmallBinding(TextView rootView, TextView listHeaderSmallTitle) {
        this.rootView = rootView;
        this.listHeaderSmallTitle = listHeaderSmallTitle;
    }

    @Override // androidx.viewbinding.ViewBinding
    public TextView getRoot() {
        return this.rootView;
    }

    public static ListHeaderSmallBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ListHeaderSmallBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.list_header_small, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ListHeaderSmallBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        TextView listHeaderSmallTitle = (TextView) rootView;
        return new ListHeaderSmallBinding((TextView) rootView, listHeaderSmallTitle);
    }
}
