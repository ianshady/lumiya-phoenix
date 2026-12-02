package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class TooltipBinding implements ViewBinding {
    public final TextView message;
    private final LinearLayout rootView;

    private TooltipBinding(LinearLayout rootView, TextView message) {
        this.rootView = rootView;
        this.message = message;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static TooltipBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TooltipBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.tooltip, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TooltipBinding bind(View rootView) {
        TextView message = (TextView) ViewBindings.findChildViewById(rootView, R.id.message);
        if (message == null) {
            String missingId = rootView.getResources().getResourceName(R.id.message);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new TooltipBinding((LinearLayout) rootView, message);
    }
}
