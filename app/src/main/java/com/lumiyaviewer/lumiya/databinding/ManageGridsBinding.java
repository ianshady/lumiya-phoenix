package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.RelativeLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ManageGridsBinding implements ViewBinding {
    public final FloatingActionButton addNewGridButton;
    public final ListView gridList;
    private final RelativeLayout rootView;

    private ManageGridsBinding(RelativeLayout rootView, FloatingActionButton addNewGridButton, ListView gridList) {
        this.rootView = rootView;
        this.addNewGridButton = addNewGridButton;
        this.gridList = gridList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ManageGridsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ManageGridsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.manage_grids, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ManageGridsBinding bind(View rootView) {
        int id = R.id.add_new_grid_button;
        FloatingActionButton addNewGridButton = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.add_new_grid_button);
        if (addNewGridButton != null) {
            id = R.id.gridList;
            ListView gridList = (ListView) ViewBindings.findChildViewById(rootView, R.id.gridList);
            if (gridList != null) {
                return new ManageGridsBinding((RelativeLayout) rootView, addNewGridButton, gridList);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
