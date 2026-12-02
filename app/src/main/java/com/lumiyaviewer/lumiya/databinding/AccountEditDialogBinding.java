package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class AccountEditDialogBinding implements ViewBinding {
    public final TextView accountGridLabel;
    public final TextView accountPasswordLabel;
    public final TextView accountUserNameLabel;
    public final Button cancelButton;
    public final LinearLayout layoutRoot;
    public final EditText loginNameText;
    public final EditText loginPasswordText;
    public final Button okButton;
    private final LinearLayout rootView;
    public final Spinner spinnerGrid;

    private AccountEditDialogBinding(LinearLayout rootView, TextView accountGridLabel, TextView accountPasswordLabel, TextView accountUserNameLabel, Button cancelButton, LinearLayout layoutRoot, EditText loginNameText, EditText loginPasswordText, Button okButton, Spinner spinnerGrid) {
        this.rootView = rootView;
        this.accountGridLabel = accountGridLabel;
        this.accountPasswordLabel = accountPasswordLabel;
        this.accountUserNameLabel = accountUserNameLabel;
        this.cancelButton = cancelButton;
        this.layoutRoot = layoutRoot;
        this.loginNameText = loginNameText;
        this.loginPasswordText = loginPasswordText;
        this.okButton = okButton;
        this.spinnerGrid = spinnerGrid;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static AccountEditDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static AccountEditDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.account_edit_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static AccountEditDialogBinding bind(View rootView) {
        int id = R.id.accountGridLabel;
        TextView accountGridLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.accountGridLabel);
        if (accountGridLabel != null) {
            id = R.id.accountPasswordLabel;
            TextView accountPasswordLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.accountPasswordLabel);
            if (accountPasswordLabel != null) {
                id = R.id.accountUserNameLabel;
                TextView accountUserNameLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.accountUserNameLabel);
                if (accountUserNameLabel != null) {
                    id = R.id.cancelButton;
                    Button cancelButton = (Button) ViewBindings.findChildViewById(rootView, R.id.cancelButton);
                    if (cancelButton != null) {
                        LinearLayout layoutRoot = (LinearLayout) rootView;
                        id = R.id.loginNameText;
                        EditText loginNameText = (EditText) ViewBindings.findChildViewById(rootView, R.id.loginNameText);
                        if (loginNameText != null) {
                            id = R.id.loginPasswordText;
                            EditText loginPasswordText = (EditText) ViewBindings.findChildViewById(rootView, R.id.loginPasswordText);
                            if (loginPasswordText != null) {
                                id = R.id.okButton;
                                Button okButton = (Button) ViewBindings.findChildViewById(rootView, R.id.okButton);
                                if (okButton != null) {
                                    id = R.id.spinnerGrid;
                                    Spinner spinnerGrid = (Spinner) ViewBindings.findChildViewById(rootView, R.id.spinnerGrid);
                                    if (spinnerGrid != null) {
                                        return new AccountEditDialogBinding((LinearLayout) rootView, accountGridLabel, accountPasswordLabel, accountUserNameLabel, cancelButton, layoutRoot, loginNameText, loginPasswordText, okButton, spinnerGrid);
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
