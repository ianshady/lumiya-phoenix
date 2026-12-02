package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class InventoryFolderBinding implements ViewBinding {
    public final ListView itemList;
    public final LoadingLayout loadingLayout;
    private final LinearLayout rootView;
    public final Button saveAsButton;
    public final LinearLayout saveAsLayout;
    public final TextView saveAsMessage;

    private InventoryFolderBinding(LinearLayout rootView, ListView itemList, LoadingLayout loadingLayout, Button saveAsButton, LinearLayout saveAsLayout, TextView saveAsMessage) {
        this.rootView = rootView;
        this.itemList = itemList;
        this.loadingLayout = loadingLayout;
        this.saveAsButton = saveAsButton;
        this.saveAsLayout = saveAsLayout;
        this.saveAsMessage = saveAsMessage;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static InventoryFolderBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static InventoryFolderBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.inventory_folder, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static InventoryFolderBinding bind(View rootView) {
        int id = R.id.item_list;
        ListView itemList = (ListView) ViewBindings.findChildViewById(rootView, R.id.item_list);
        if (itemList != null) {
            id = R.id.loading_layout;
            LoadingLayout loadingLayout = (LoadingLayout) ViewBindings.findChildViewById(rootView, R.id.loading_layout);
            if (loadingLayout != null) {
                id = R.id.save_as_button;
                Button saveAsButton = (Button) ViewBindings.findChildViewById(rootView, R.id.save_as_button);
                if (saveAsButton != null) {
                    id = R.id.save_as_layout;
                    LinearLayout saveAsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.save_as_layout);
                    if (saveAsLayout != null) {
                        id = R.id.save_as_message;
                        TextView saveAsMessage = (TextView) ViewBindings.findChildViewById(rootView, R.id.save_as_message);
                        if (saveAsMessage != null) {
                            return new InventoryFolderBinding((LinearLayout) rootView, itemList, loadingLayout, saveAsButton, saveAsLayout, saveAsMessage);
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
