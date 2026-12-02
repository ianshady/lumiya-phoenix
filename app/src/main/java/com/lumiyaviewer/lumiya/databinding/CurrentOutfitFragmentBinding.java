package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class CurrentOutfitFragmentBinding implements ViewBinding {
    public final ListView currentOutfitListView;
    public final TextView empty;
    private final LinearLayout rootView;

    private CurrentOutfitFragmentBinding(LinearLayout rootView, ListView currentOutfitListView, TextView empty) {
        this.rootView = rootView;
        this.currentOutfitListView = currentOutfitListView;
        this.empty = empty;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static CurrentOutfitFragmentBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static CurrentOutfitFragmentBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.current_outfit_fragment, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static CurrentOutfitFragmentBinding bind(View rootView) {
        int id = R.id.currentOutfitListView;
        ListView currentOutfitListView = (ListView) ViewBindings.findChildViewById(rootView, R.id.currentOutfitListView);
        if (currentOutfitListView != null) {
            id = android.R.id.empty;
            TextView empty = (TextView) ViewBindings.findChildViewById(rootView, android.R.id.empty);
            if (empty != null) {
                return new CurrentOutfitFragmentBinding((LinearLayout) rootView, currentOutfitListView, empty);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
