package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class MuteListItemBinding implements ViewBinding {
    public final LinearLayout muteListItem;
    public final TextView muteName;
    public final ImageView muteTypeIcon;
    private final LinearLayout rootView;

    private MuteListItemBinding(LinearLayout rootView, LinearLayout muteListItem, TextView muteName, ImageView muteTypeIcon) {
        this.rootView = rootView;
        this.muteListItem = muteListItem;
        this.muteName = muteName;
        this.muteTypeIcon = muteTypeIcon;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static MuteListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MuteListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.mute_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MuteListItemBinding bind(View rootView) {
        LinearLayout muteListItem = (LinearLayout) rootView;
        int id = R.id.muteName;
        TextView muteName = (TextView) ViewBindings.findChildViewById(rootView, R.id.muteName);
        if (muteName != null) {
            id = R.id.muteTypeIcon;
            ImageView muteTypeIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.muteTypeIcon);
            if (muteTypeIcon != null) {
                return new MuteListItemBinding((LinearLayout) rootView, muteListItem, muteName, muteTypeIcon);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
