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

/* JADX INFO: loaded from: classes19.dex */
public final class InventoryBinding implements ViewBinding {
    public final View Separator;
    public final TextView contentsEmptyText;
    public final Button inventorySaveToButton;
    public final LinearLayout inventorySaveToLayout;
    public final TextView inventorySaveToTitle;
    public final ListView itemList;
    private final LinearLayout rootView;

    private InventoryBinding(LinearLayout rootView, View Separator, TextView contentsEmptyText, Button inventorySaveToButton, LinearLayout inventorySaveToLayout, TextView inventorySaveToTitle, ListView itemList) {
        this.rootView = rootView;
        this.Separator = Separator;
        this.contentsEmptyText = contentsEmptyText;
        this.inventorySaveToButton = inventorySaveToButton;
        this.inventorySaveToLayout = inventorySaveToLayout;
        this.inventorySaveToTitle = inventorySaveToTitle;
        this.itemList = itemList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static InventoryBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static InventoryBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.inventory, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static InventoryBinding bind(View rootView) {
        int id = R.id.Separator;
        View Separator = ViewBindings.findChildViewById(rootView, R.id.Separator);
        if (Separator != null) {
            id = R.id.contents_empty_text;
            TextView contentsEmptyText = (TextView) ViewBindings.findChildViewById(rootView, R.id.contents_empty_text);
            if (contentsEmptyText != null) {
                id = R.id.inventorySaveToButton;
                Button inventorySaveToButton = (Button) ViewBindings.findChildViewById(rootView, R.id.inventorySaveToButton);
                if (inventorySaveToButton != null) {
                    id = R.id.inventorySaveToLayout;
                    LinearLayout inventorySaveToLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.inventorySaveToLayout);
                    if (inventorySaveToLayout != null) {
                        id = R.id.inventorySaveToTitle;
                        TextView inventorySaveToTitle = (TextView) ViewBindings.findChildViewById(rootView, R.id.inventorySaveToTitle);
                        if (inventorySaveToTitle != null) {
                            id = R.id.itemList;
                            ListView itemList = (ListView) ViewBindings.findChildViewById(rootView, R.id.itemList);
                            if (itemList != null) {
                                return new InventoryBinding((LinearLayout) rootView, Separator, contentsEmptyText, inventorySaveToButton, inventorySaveToLayout, inventorySaveToTitle, itemList);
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
