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
public final class GridListItemBinding implements ViewBinding {
    public final LinearLayout gridListItemLayout;
    public final ImageView gridLockedIcon;
    public final TextView gridNameTextView;
    public final TextView gridURLTextView;
    private final LinearLayout rootView;

    private GridListItemBinding(LinearLayout rootView, LinearLayout gridListItemLayout, ImageView gridLockedIcon, TextView gridNameTextView, TextView gridURLTextView) {
        this.rootView = rootView;
        this.gridListItemLayout = gridListItemLayout;
        this.gridLockedIcon = gridLockedIcon;
        this.gridNameTextView = gridNameTextView;
        this.gridURLTextView = gridURLTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static GridListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GridListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.grid_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GridListItemBinding bind(View rootView) {
        LinearLayout gridListItemLayout = (LinearLayout) rootView;
        int id = R.id.gridLockedIcon;
        ImageView gridLockedIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.gridLockedIcon);
        if (gridLockedIcon != null) {
            id = R.id.gridNameTextView;
            TextView gridNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.gridNameTextView);
            if (gridNameTextView != null) {
                TextView gridURLTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.gridURLTextView);
                if (gridURLTextView == null) {
                    id = R.id.gridURLTextView;
                } else {
                    return new GridListItemBinding((LinearLayout) rootView, gridListItemLayout, gridLockedIcon, gridNameTextView, gridURLTextView);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
