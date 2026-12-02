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
public final class ManageAccountsBinding implements ViewBinding {
    public final ListView accountList;
    public final FloatingActionButton addNewAccountButton;
    private final RelativeLayout rootView;

    private ManageAccountsBinding(RelativeLayout rootView, ListView accountList, FloatingActionButton addNewAccountButton) {
        this.rootView = rootView;
        this.accountList = accountList;
        this.addNewAccountButton = addNewAccountButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ManageAccountsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ManageAccountsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.manage_accounts, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ManageAccountsBinding bind(View rootView) {
        int id = R.id.accountList;
        ListView accountList = (ListView) ViewBindings.findChildViewById(rootView, R.id.accountList);
        if (accountList != null) {
            id = R.id.add_new_account_button;
            FloatingActionButton addNewAccountButton = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.add_new_account_button);
            if (addNewAccountButton != null) {
                return new ManageAccountsBinding((RelativeLayout) rootView, accountList, addNewAccountButton);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
