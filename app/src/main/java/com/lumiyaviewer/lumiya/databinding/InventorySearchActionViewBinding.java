package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class InventorySearchActionViewBinding implements ViewBinding {
    public final EditText inventorySearchText;
    private final EditText rootView;

    private InventorySearchActionViewBinding(EditText rootView, EditText inventorySearchText) {
        this.rootView = rootView;
        this.inventorySearchText = inventorySearchText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public EditText getRoot() {
        return this.rootView;
    }

    public static InventorySearchActionViewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static InventorySearchActionViewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.inventory_search_action_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static InventorySearchActionViewBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        EditText inventorySearchText = (EditText) rootView;
        return new InventorySearchActionViewBinding((EditText) rootView, inventorySearchText);
    }
}
