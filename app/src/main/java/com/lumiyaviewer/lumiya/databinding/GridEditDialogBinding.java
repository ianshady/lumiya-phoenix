package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GridEditDialogBinding implements ViewBinding {
    public final Button cancelButton;
    public final Button deleteButton;
    public final CheckBox gridAllowUntrustedCerts;
    public final TextView gridAllowUntrustedCertsHint;
    public final TextView gridLoginURILabel;
    public final EditText gridLoginURIText;
    public final TextView gridNameLabel;
    public final EditText gridNameText;
    public final RelativeLayout layoutRoot;
    public final Button okButton;
    private final RelativeLayout rootView;

    private GridEditDialogBinding(RelativeLayout rootView, Button cancelButton, Button deleteButton, CheckBox gridAllowUntrustedCerts, TextView gridAllowUntrustedCertsHint, TextView gridLoginURILabel, EditText gridLoginURIText, TextView gridNameLabel, EditText gridNameText, RelativeLayout layoutRoot, Button okButton) {
        this.rootView = rootView;
        this.cancelButton = cancelButton;
        this.deleteButton = deleteButton;
        this.gridAllowUntrustedCerts = gridAllowUntrustedCerts;
        this.gridAllowUntrustedCertsHint = gridAllowUntrustedCertsHint;
        this.gridLoginURILabel = gridLoginURILabel;
        this.gridLoginURIText = gridLoginURIText;
        this.gridNameLabel = gridNameLabel;
        this.gridNameText = gridNameText;
        this.layoutRoot = layoutRoot;
        this.okButton = okButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static GridEditDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GridEditDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.grid_edit_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GridEditDialogBinding bind(View rootView) {
        int id = R.id.cancelButton;
        Button cancelButton = (Button) ViewBindings.findChildViewById(rootView, R.id.cancelButton);
        if (cancelButton != null) {
            id = R.id.deleteButton;
            Button deleteButton = (Button) ViewBindings.findChildViewById(rootView, R.id.deleteButton);
            if (deleteButton != null) {
                id = R.id.gridAllowUntrustedCerts;
                CheckBox gridAllowUntrustedCerts = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.gridAllowUntrustedCerts);
                if (gridAllowUntrustedCerts != null) {
                    id = R.id.gridAllowUntrustedCertsHint;
                    TextView gridAllowUntrustedCertsHint = (TextView) ViewBindings.findChildViewById(rootView, R.id.gridAllowUntrustedCertsHint);
                    if (gridAllowUntrustedCertsHint != null) {
                        id = R.id.gridLoginURILabel;
                        TextView gridLoginURILabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.gridLoginURILabel);
                        if (gridLoginURILabel != null) {
                            id = R.id.gridLoginURIText;
                            EditText gridLoginURIText = (EditText) ViewBindings.findChildViewById(rootView, R.id.gridLoginURIText);
                            if (gridLoginURIText != null) {
                                id = R.id.gridNameLabel;
                                TextView gridNameLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.gridNameLabel);
                                if (gridNameLabel != null) {
                                    id = R.id.gridNameText;
                                    EditText gridNameText = (EditText) ViewBindings.findChildViewById(rootView, R.id.gridNameText);
                                    if (gridNameText != null) {
                                        RelativeLayout layoutRoot = (RelativeLayout) rootView;
                                        id = R.id.okButton;
                                        Button okButton = (Button) ViewBindings.findChildViewById(rootView, R.id.okButton);
                                        if (okButton != null) {
                                            return new GridEditDialogBinding((RelativeLayout) rootView, cancelButton, deleteButton, gridAllowUntrustedCerts, gridAllowUntrustedCertsHint, gridLoginURILabel, gridLoginURIText, gridNameLabel, gridNameText, layoutRoot, okButton);
                                        }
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
