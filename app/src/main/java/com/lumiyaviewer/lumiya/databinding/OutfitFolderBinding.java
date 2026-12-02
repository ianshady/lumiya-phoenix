package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class OutfitFolderBinding implements ViewBinding {
    public final ListView itemList;
    public final LoadingLayout loadingLayout;
    public final Button outfitFolderAddButton;
    public final Button outfitFolderWearButton;
    private final LoadingLayout rootView;
    public final LinearLayout wearButtonsLayout;

    private OutfitFolderBinding(LoadingLayout rootView, ListView itemList, LoadingLayout loadingLayout, Button outfitFolderAddButton, Button outfitFolderWearButton, LinearLayout wearButtonsLayout) {
        this.rootView = rootView;
        this.itemList = itemList;
        this.loadingLayout = loadingLayout;
        this.outfitFolderAddButton = outfitFolderAddButton;
        this.outfitFolderWearButton = outfitFolderWearButton;
        this.wearButtonsLayout = wearButtonsLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static OutfitFolderBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static OutfitFolderBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.outfit_folder, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static OutfitFolderBinding bind(View rootView) {
        int id = R.id.item_list;
        ListView itemList = (ListView) ViewBindings.findChildViewById(rootView, R.id.item_list);
        if (itemList != null) {
            LoadingLayout loadingLayout = (LoadingLayout) rootView;
            id = R.id.outfit_folder_add_button;
            Button outfitFolderAddButton = (Button) ViewBindings.findChildViewById(rootView, R.id.outfit_folder_add_button);
            if (outfitFolderAddButton != null) {
                id = R.id.outfit_folder_wear_button;
                Button outfitFolderWearButton = (Button) ViewBindings.findChildViewById(rootView, R.id.outfit_folder_wear_button);
                if (outfitFolderWearButton != null) {
                    id = R.id.wear_buttons_layout;
                    LinearLayout wearButtonsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.wear_buttons_layout);
                    if (wearButtonsLayout != null) {
                        return new OutfitFolderBinding((LoadingLayout) rootView, itemList, loadingLayout, outfitFolderAddButton, outfitFolderWearButton, wearButtonsLayout);
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
