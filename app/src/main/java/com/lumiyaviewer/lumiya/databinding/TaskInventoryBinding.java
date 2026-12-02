package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class TaskInventoryBinding implements ViewBinding {
    public final LinearLayout empty;
    private final FrameLayout rootView;
    public final TextView taskInventoryEmptyText;
    public final ListView taskInventoryListView;
    public final ProgressBar taskInventoryLoading;

    private TaskInventoryBinding(FrameLayout rootView, LinearLayout empty, TextView taskInventoryEmptyText, ListView taskInventoryListView, ProgressBar taskInventoryLoading) {
        this.rootView = rootView;
        this.empty = empty;
        this.taskInventoryEmptyText = taskInventoryEmptyText;
        this.taskInventoryListView = taskInventoryListView;
        this.taskInventoryLoading = taskInventoryLoading;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static TaskInventoryBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TaskInventoryBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.task_inventory, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TaskInventoryBinding bind(View rootView) {
        int id = android.R.id.empty;
        LinearLayout empty = (LinearLayout) ViewBindings.findChildViewById(rootView, android.R.id.empty);
        if (empty != null) {
            id = R.id.taskInventoryEmptyText;
            TextView taskInventoryEmptyText = (TextView) ViewBindings.findChildViewById(rootView, R.id.taskInventoryEmptyText);
            if (taskInventoryEmptyText != null) {
                id = R.id.taskInventoryListView;
                ListView taskInventoryListView = (ListView) ViewBindings.findChildViewById(rootView, R.id.taskInventoryListView);
                if (taskInventoryListView != null) {
                    id = R.id.taskInventoryLoading;
                    ProgressBar taskInventoryLoading = (ProgressBar) ViewBindings.findChildViewById(rootView, R.id.taskInventoryLoading);
                    if (taskInventoryLoading != null) {
                        return new TaskInventoryBinding((FrameLayout) rootView, empty, taskInventoryEmptyText, taskInventoryListView, taskInventoryLoading);
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
