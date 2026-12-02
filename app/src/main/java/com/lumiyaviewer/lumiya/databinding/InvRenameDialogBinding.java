package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class InvRenameDialogBinding implements ViewBinding {
    public final Button cancelButton;
    public final EditText itemNameText;
    public final LinearLayout layoutRoot;
    public final Button okButton;
    private final LinearLayout rootView;

    private InvRenameDialogBinding(LinearLayout rootView, Button cancelButton, EditText itemNameText, LinearLayout layoutRoot, Button okButton) {
        this.rootView = rootView;
        this.cancelButton = cancelButton;
        this.itemNameText = itemNameText;
        this.layoutRoot = layoutRoot;
        this.okButton = okButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static InvRenameDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static InvRenameDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.inv_rename_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static InvRenameDialogBinding bind(View rootView) {
        int id = R.id.cancelButton;
        Button cancelButton = (Button) ViewBindings.findChildViewById(rootView, R.id.cancelButton);
        if (cancelButton != null) {
            id = R.id.itemNameText;
            EditText itemNameText = (EditText) ViewBindings.findChildViewById(rootView, R.id.itemNameText);
            if (itemNameText != null) {
                LinearLayout layoutRoot = (LinearLayout) rootView;
                id = R.id.okButton;
                Button okButton = (Button) ViewBindings.findChildViewById(rootView, R.id.okButton);
                if (okButton != null) {
                    return new InvRenameDialogBinding((LinearLayout) rootView, cancelButton, itemNameText, layoutRoot, okButton);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
