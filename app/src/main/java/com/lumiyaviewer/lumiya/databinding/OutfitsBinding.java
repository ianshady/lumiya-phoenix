package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class OutfitsBinding implements ViewBinding {
    public final ListView outfitList;
    private final LinearLayout rootView;

    private OutfitsBinding(LinearLayout rootView, ListView outfitList) {
        this.rootView = rootView;
        this.outfitList = outfitList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static OutfitsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static OutfitsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.outfits, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static OutfitsBinding bind(View rootView) {
        ListView outfitList = (ListView) ViewBindings.findChildViewById(rootView, R.id.outfitList);
        if (outfitList == null) {
            String missingId = rootView.getResources().getResourceName(R.id.outfitList);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new OutfitsBinding((LinearLayout) rootView, outfitList);
    }
}
