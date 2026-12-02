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
public final class MuteListBinding implements ViewBinding {
    public final FloatingActionButton addMuteListButton;
    public final ListView muteList;
    private final RelativeLayout rootView;

    private MuteListBinding(RelativeLayout rootView, FloatingActionButton addMuteListButton, ListView muteList) {
        this.rootView = rootView;
        this.addMuteListButton = addMuteListButton;
        this.muteList = muteList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static MuteListBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MuteListBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.mute_list, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MuteListBinding bind(View rootView) {
        int id = R.id.add_mute_list_button;
        FloatingActionButton addMuteListButton = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.add_mute_list_button);
        if (addMuteListButton != null) {
            id = R.id.muteList;
            ListView muteList = (ListView) ViewBindings.findChildViewById(rootView, R.id.muteList);
            if (muteList != null) {
                return new MuteListBinding((RelativeLayout) rootView, addMuteListButton, muteList);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
