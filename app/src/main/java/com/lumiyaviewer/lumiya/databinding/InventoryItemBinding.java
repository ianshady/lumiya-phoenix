package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class InventoryItemBinding implements ViewBinding {
    public final LinearLayout inventoryItemLayout;
    public final TextView itemNameTextView;
    public final ImageView itemSubTypeIconView;
    public final ImageView itemTypeIconView;
    public final CheckBox itemWornCheckbox;
    public final ImageView itemWornIcon;
    private final LinearLayout rootView;

    private InventoryItemBinding(LinearLayout rootView, LinearLayout inventoryItemLayout, TextView itemNameTextView, ImageView itemSubTypeIconView, ImageView itemTypeIconView, CheckBox itemWornCheckbox, ImageView itemWornIcon) {
        this.rootView = rootView;
        this.inventoryItemLayout = inventoryItemLayout;
        this.itemNameTextView = itemNameTextView;
        this.itemSubTypeIconView = itemSubTypeIconView;
        this.itemTypeIconView = itemTypeIconView;
        this.itemWornCheckbox = itemWornCheckbox;
        this.itemWornIcon = itemWornIcon;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static InventoryItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static InventoryItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.inventory_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static InventoryItemBinding bind(View rootView) {
        LinearLayout inventoryItemLayout = (LinearLayout) rootView;
        int id = R.id.itemNameTextView;
        TextView itemNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.itemNameTextView);
        if (itemNameTextView != null) {
            id = R.id.itemSubTypeIconView;
            ImageView itemSubTypeIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.itemSubTypeIconView);
            if (itemSubTypeIconView != null) {
                id = R.id.itemTypeIconView;
                ImageView itemTypeIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.itemTypeIconView);
                if (itemTypeIconView != null) {
                    id = R.id.item_worn_checkbox;
                    CheckBox itemWornCheckbox = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.item_worn_checkbox);
                    if (itemWornCheckbox != null) {
                        ImageView itemWornIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.itemWornIcon);
                        if (itemWornIcon == null) {
                            id = R.id.itemWornIcon;
                        } else {
                            return new InventoryItemBinding((LinearLayout) rootView, inventoryItemLayout, itemNameTextView, itemSubTypeIconView, itemTypeIconView, itemWornCheckbox, itemWornIcon);
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
