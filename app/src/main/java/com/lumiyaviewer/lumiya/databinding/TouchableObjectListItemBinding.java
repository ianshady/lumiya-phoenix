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
public final class TouchableObjectListItemBinding implements ViewBinding {
    private final LinearLayout rootView;
    public final LinearLayout touchableObjectListItem;
    public final TextView touchableObjectNameTextView;
    public final ImageView touchableTouchIconView;

    private TouchableObjectListItemBinding(LinearLayout rootView, LinearLayout touchableObjectListItem, TextView touchableObjectNameTextView, ImageView touchableTouchIconView) {
        this.rootView = rootView;
        this.touchableObjectListItem = touchableObjectListItem;
        this.touchableObjectNameTextView = touchableObjectNameTextView;
        this.touchableTouchIconView = touchableTouchIconView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static TouchableObjectListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TouchableObjectListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.touchable_object_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TouchableObjectListItemBinding bind(View rootView) {
        LinearLayout touchableObjectListItem = (LinearLayout) rootView;
        int id = R.id.touchable_objectNameTextView;
        TextView touchableObjectNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.touchable_objectNameTextView);
        if (touchableObjectNameTextView != null) {
            id = R.id.touchable_touchIconView;
            ImageView touchableTouchIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.touchable_touchIconView);
            if (touchableTouchIconView != null) {
                return new TouchableObjectListItemBinding((LinearLayout) rootView, touchableObjectListItem, touchableObjectNameTextView, touchableTouchIconView);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
