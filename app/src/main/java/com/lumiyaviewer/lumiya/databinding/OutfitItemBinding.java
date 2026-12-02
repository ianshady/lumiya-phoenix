package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class OutfitItemBinding implements ViewBinding {
    public final TextView itemNameTextView;
    public final ImageView itemTouchableIcon;
    public final ImageView itemTypeIconView;
    public final LinearLayout outfitItemLayout;
    private final LinearLayout rootView;

    private OutfitItemBinding(LinearLayout rootView, TextView itemNameTextView, ImageView itemTouchableIcon, ImageView itemTypeIconView, LinearLayout outfitItemLayout) {
        this.rootView = rootView;
        this.itemNameTextView = itemNameTextView;
        this.itemTouchableIcon = itemTouchableIcon;
        this.itemTypeIconView = itemTypeIconView;
        this.outfitItemLayout = outfitItemLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static OutfitItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static OutfitItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.outfit_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static OutfitItemBinding bind(View rootView) {
        int id = R.id.itemNameTextView;
        TextView itemNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.itemNameTextView);
        if (itemNameTextView != null) {
            id = R.id.itemTouchableIcon;
            ImageView itemTouchableIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.itemTouchableIcon);
            if (itemTouchableIcon != null) {
                id = R.id.itemTypeIconView;
                ImageView itemTypeIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.itemTypeIconView);
                if (itemTypeIconView != null) {
                    LinearLayout outfitItemLayout = (LinearLayout) rootView;
                    return new OutfitItemBinding((LinearLayout) rootView, itemNameTextView, itemTouchableIcon, itemTypeIconView, outfitItemLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
