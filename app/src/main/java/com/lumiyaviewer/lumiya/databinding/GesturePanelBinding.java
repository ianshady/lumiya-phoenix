package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GesturePanelBinding implements ViewBinding {
    public final TextView gestureEmpty;
    public final LinearLayout gestureList;
    public final CardView gesturePanelCardView;
    public final ScrollView gestureScroll;
    private final CardView rootView;

    private GesturePanelBinding(CardView rootView, TextView gestureEmpty, LinearLayout gestureList, CardView gesturePanelCardView, ScrollView gestureScroll) {
        this.rootView = rootView;
        this.gestureEmpty = gestureEmpty;
        this.gestureList = gestureList;
        this.gesturePanelCardView = gesturePanelCardView;
        this.gestureScroll = gestureScroll;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static GesturePanelBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GesturePanelBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.gesture_panel, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GesturePanelBinding bind(View rootView) {
        int id = R.id.gesture_empty;
        TextView gestureEmpty = (TextView) ViewBindings.findChildViewById(rootView, R.id.gesture_empty);
        if (gestureEmpty != null) {
            id = R.id.gesture_list;
            LinearLayout gestureList = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.gesture_list);
            if (gestureList != null) {
                CardView gesturePanelCardView = (CardView) rootView;
                id = R.id.gesture_scroll;
                ScrollView gestureScroll = (ScrollView) ViewBindings.findChildViewById(rootView, R.id.gesture_scroll);
                if (gestureScroll != null) {
                    return new GesturePanelBinding((CardView) rootView, gestureEmpty, gestureList, gesturePanelCardView, gestureScroll);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
