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
public final class ObjectListItemBinding implements ViewBinding {
    public final ImageView avatarIconView;
    public final ImageView groupIndicatorCollapsed;
    public final ImageView groupIndicatorExpanded;
    public final TextView objectDistanceTextView;
    public final View objectHierarchyPadding;
    public final TextView objectNameTextView;
    public final ImageView payIconView;
    private final LinearLayout rootView;
    public final ImageView touchIconView;

    private ObjectListItemBinding(LinearLayout rootView, ImageView avatarIconView, ImageView groupIndicatorCollapsed, ImageView groupIndicatorExpanded, TextView objectDistanceTextView, View objectHierarchyPadding, TextView objectNameTextView, ImageView payIconView, ImageView touchIconView) {
        this.rootView = rootView;
        this.avatarIconView = avatarIconView;
        this.groupIndicatorCollapsed = groupIndicatorCollapsed;
        this.groupIndicatorExpanded = groupIndicatorExpanded;
        this.objectDistanceTextView = objectDistanceTextView;
        this.objectHierarchyPadding = objectHierarchyPadding;
        this.objectNameTextView = objectNameTextView;
        this.payIconView = payIconView;
        this.touchIconView = touchIconView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ObjectListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectListItemBinding bind(View rootView) {
        int id = R.id.avatarIconView;
        ImageView avatarIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.avatarIconView);
        if (avatarIconView != null) {
            id = R.id.groupIndicatorCollapsed;
            ImageView groupIndicatorCollapsed = (ImageView) ViewBindings.findChildViewById(rootView, R.id.groupIndicatorCollapsed);
            if (groupIndicatorCollapsed != null) {
                id = R.id.groupIndicatorExpanded;
                ImageView groupIndicatorExpanded = (ImageView) ViewBindings.findChildViewById(rootView, R.id.groupIndicatorExpanded);
                if (groupIndicatorExpanded != null) {
                    id = R.id.objectDistanceTextView;
                    TextView objectDistanceTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.objectDistanceTextView);
                    if (objectDistanceTextView != null) {
                        id = R.id.object_hierarchy_padding;
                        View objectHierarchyPadding = ViewBindings.findChildViewById(rootView, R.id.object_hierarchy_padding);
                        if (objectHierarchyPadding != null) {
                            id = R.id.objectNameTextView;
                            TextView objectNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.objectNameTextView);
                            if (objectNameTextView != null) {
                                id = R.id.payIconView;
                                ImageView payIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.payIconView);
                                if (payIconView != null) {
                                    id = R.id.touchIconView;
                                    ImageView touchIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.touchIconView);
                                    if (touchIconView != null) {
                                        return new ObjectListItemBinding((LinearLayout) rootView, avatarIconView, groupIndicatorCollapsed, groupIndicatorExpanded, objectDistanceTextView, objectHierarchyPadding, objectNameTextView, payIconView, touchIconView);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
