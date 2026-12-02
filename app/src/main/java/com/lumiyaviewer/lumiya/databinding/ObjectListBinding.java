package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ExpandableListView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ObjectListBinding implements ViewBinding {
    public final RelativeLayout emptyObjectList;
    public final TextView emptyObjectListMessage;
    public final ProgressBar emptyObjectListProgress;
    public final CardView filterPanel;
    public final LinearLayout filterPanelOptions;
    public final LinearLayout filterPanelRange;
    public final CheckBox includeAttachments;
    public final CheckBox includeNonTouchable;
    public final CheckBox includeStubs;
    public final TextView objectListRangeDisplay;
    public final FrameLayout objectListRootLayout;
    public final SeekBar objectListSeekBar;
    public final ExpandableListView objectListView;
    private final FrameLayout rootView;

    private ObjectListBinding(FrameLayout rootView, RelativeLayout emptyObjectList, TextView emptyObjectListMessage, ProgressBar emptyObjectListProgress, CardView filterPanel, LinearLayout filterPanelOptions, LinearLayout filterPanelRange, CheckBox includeAttachments, CheckBox includeNonTouchable, CheckBox includeStubs, TextView objectListRangeDisplay, FrameLayout objectListRootLayout, SeekBar objectListSeekBar, ExpandableListView objectListView) {
        this.rootView = rootView;
        this.emptyObjectList = emptyObjectList;
        this.emptyObjectListMessage = emptyObjectListMessage;
        this.emptyObjectListProgress = emptyObjectListProgress;
        this.filterPanel = filterPanel;
        this.filterPanelOptions = filterPanelOptions;
        this.filterPanelRange = filterPanelRange;
        this.includeAttachments = includeAttachments;
        this.includeNonTouchable = includeNonTouchable;
        this.includeStubs = includeStubs;
        this.objectListRangeDisplay = objectListRangeDisplay;
        this.objectListRootLayout = objectListRootLayout;
        this.objectListSeekBar = objectListSeekBar;
        this.objectListView = objectListView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static ObjectListBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectListBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_list, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectListBinding bind(View rootView) {
        int id = R.id.empty_object_list;
        RelativeLayout emptyObjectList = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.empty_object_list);
        if (emptyObjectList != null) {
            id = R.id.empty_object_list_message;
            TextView emptyObjectListMessage = (TextView) ViewBindings.findChildViewById(rootView, R.id.empty_object_list_message);
            if (emptyObjectListMessage != null) {
                id = R.id.empty_object_list_progress;
                ProgressBar emptyObjectListProgress = (ProgressBar) ViewBindings.findChildViewById(rootView, R.id.empty_object_list_progress);
                if (emptyObjectListProgress != null) {
                    id = R.id.filterPanel;
                    CardView filterPanel = (CardView) ViewBindings.findChildViewById(rootView, R.id.filterPanel);
                    if (filterPanel != null) {
                        id = R.id.filterPanelOptions;
                        LinearLayout filterPanelOptions = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.filterPanelOptions);
                        if (filterPanelOptions != null) {
                            id = R.id.filterPanelRange;
                            LinearLayout filterPanelRange = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.filterPanelRange);
                            if (filterPanelRange != null) {
                                id = R.id.includeAttachments;
                                CheckBox includeAttachments = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.includeAttachments);
                                if (includeAttachments != null) {
                                    id = R.id.includeNonTouchable;
                                    CheckBox includeNonTouchable = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.includeNonTouchable);
                                    if (includeNonTouchable != null) {
                                        id = R.id.includeStubs;
                                        CheckBox includeStubs = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.includeStubs);
                                        if (includeStubs != null) {
                                            id = R.id.objectListRangeDisplay;
                                            TextView objectListRangeDisplay = (TextView) ViewBindings.findChildViewById(rootView, R.id.objectListRangeDisplay);
                                            if (objectListRangeDisplay != null) {
                                                FrameLayout objectListRootLayout = (FrameLayout) rootView;
                                                id = R.id.objectListSeekBar;
                                                SeekBar objectListSeekBar = (SeekBar) ViewBindings.findChildViewById(rootView, R.id.objectListSeekBar);
                                                if (objectListSeekBar != null) {
                                                    id = R.id.objectListView;
                                                    ExpandableListView objectListView = (ExpandableListView) ViewBindings.findChildViewById(rootView, R.id.objectListView);
                                                    if (objectListView != null) {
                                                        return new ObjectListBinding((FrameLayout) rootView, emptyObjectList, emptyObjectListMessage, emptyObjectListProgress, filterPanel, filterPanelOptions, filterPanelRange, includeAttachments, includeNonTouchable, includeStubs, objectListRangeDisplay, objectListRootLayout, objectListSeekBar, objectListView);
                                                    }
                                                }
                                            }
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
