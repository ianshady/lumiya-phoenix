package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class AccountListItemBinding implements ViewBinding {
    public final LinearLayout accountListItemLayout;
    public final TextView accountNameTextView;
    public final TextView gridNameTextView;
    private final LinearLayout rootView;

    private AccountListItemBinding(LinearLayout rootView, LinearLayout accountListItemLayout, TextView accountNameTextView, TextView gridNameTextView) {
        this.rootView = rootView;
        this.accountListItemLayout = accountListItemLayout;
        this.accountNameTextView = accountNameTextView;
        this.gridNameTextView = gridNameTextView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static AccountListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static AccountListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.account_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static AccountListItemBinding bind(View rootView) {
        LinearLayout accountListItemLayout = (LinearLayout) rootView;
        int id = R.id.accountNameTextView;
        TextView accountNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.accountNameTextView);
        if (accountNameTextView != null) {
            id = R.id.gridNameTextView;
            TextView gridNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.gridNameTextView);
            if (gridNameTextView != null) {
                return new AccountListItemBinding((LinearLayout) rootView, accountListItemLayout, accountNameTextView, gridNameTextView);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
