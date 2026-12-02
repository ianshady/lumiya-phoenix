package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class StreamingMediaBinding implements ViewBinding {
    public final TextView locationNameView;
    public final Button parcelMediaStopButton;
    public final LinearLayout playingMediaInfoLayout;
    private final RelativeLayout rootView;

    private StreamingMediaBinding(RelativeLayout rootView, TextView locationNameView, Button parcelMediaStopButton, LinearLayout playingMediaInfoLayout) {
        this.rootView = rootView;
        this.locationNameView = locationNameView;
        this.parcelMediaStopButton = parcelMediaStopButton;
        this.playingMediaInfoLayout = playingMediaInfoLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static StreamingMediaBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static StreamingMediaBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.streaming_media, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static StreamingMediaBinding bind(View rootView) {
        int id = R.id.locationNameView;
        TextView locationNameView = (TextView) ViewBindings.findChildViewById(rootView, R.id.locationNameView);
        if (locationNameView != null) {
            id = R.id.parcel_media_stop_button;
            Button parcelMediaStopButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_media_stop_button);
            if (parcelMediaStopButton != null) {
                id = R.id.playing_media_info_layout;
                LinearLayout playingMediaInfoLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.playing_media_info_layout);
                if (playingMediaInfoLayout != null) {
                    return new StreamingMediaBinding((RelativeLayout) rootView, locationNameView, parcelMediaStopButton, playingMediaInfoLayout);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
