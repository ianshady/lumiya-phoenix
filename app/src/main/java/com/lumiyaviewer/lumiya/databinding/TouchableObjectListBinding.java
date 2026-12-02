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
public final class TouchableObjectListBinding implements ViewBinding {
    public final TextView empty;
    private final LinearLayout rootView;
    public final ListView touchableObjectListView;

    private TouchableObjectListBinding(LinearLayout rootView, TextView empty, ListView touchableObjectListView) {
        this.rootView = rootView;
        this.empty = empty;
        this.touchableObjectListView = touchableObjectListView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static TouchableObjectListBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TouchableObjectListBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.touchable_object_list, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TouchableObjectListBinding bind(View rootView) {
        int id = android.R.id.empty;
        TextView empty = (TextView) ViewBindings.findChildViewById(rootView, android.R.id.empty);
        if (empty != null) {
            id = R.id.touchableObjectListView;
            ListView touchableObjectListView = (ListView) ViewBindings.findChildViewById(rootView, R.id.touchableObjectListView);
            if (touchableObjectListView != null) {
                return new TouchableObjectListBinding((LinearLayout) rootView, empty, touchableObjectListView);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
