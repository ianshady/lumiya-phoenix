package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class TransactionLogBinding implements ViewBinding {
    public final LoadingLayout loadingLayout;
    private final LoadingLayout rootView;
    public final RecyclerView transactionLogView;

    private TransactionLogBinding(LoadingLayout rootView, LoadingLayout loadingLayout, RecyclerView transactionLogView) {
        this.rootView = rootView;
        this.loadingLayout = loadingLayout;
        this.transactionLogView = transactionLogView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static TransactionLogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TransactionLogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.transaction_log, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TransactionLogBinding bind(View rootView) {
        LoadingLayout loadingLayout = (LoadingLayout) rootView;
        RecyclerView transactionLogView = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.transactionLogView);
        if (transactionLogView == null) {
            String missingId = rootView.getResources().getResourceName(R.id.transactionLogView);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new TransactionLogBinding((LoadingLayout) rootView, loadingLayout, transactionLogView);
    }
}
