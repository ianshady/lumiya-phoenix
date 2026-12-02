package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;

/* JADX INFO: loaded from: classes19.dex */
public final class ParcelPropertiesFragmentBinding implements ViewBinding {
    public final CardView groupFounderCardView;
    public final TextView parcelArea;
    public final CardView parcelDescriptionCardView;
    public final TextView parcelDetailsDesc;
    public final ImageAssetView parcelImageView;
    public final CardView parcelMediaCardView;
    public final Button parcelMediaPlayButton;
    public final Button parcelMediaStopButton;
    public final TextView parcelMediaUrl;
    public final LinearLayout parcelMinorDetails;
    public final TextView parcelName;
    public final TextView parcelOwnerName;
    public final ChatterPicView parcelOwnerPic;
    public final Button parcelOwnerProfileButton;
    public final Button parcelSetHomeButton;
    public final ScrollView profileScroll;
    private final ScrollView rootView;
    public final Button simRestartButton;
    public final CardView simRestartCardView;
    public final CardView userPickCardView;
    public final LinearLayout userPickDetails;

    private ParcelPropertiesFragmentBinding(ScrollView rootView, CardView groupFounderCardView, TextView parcelArea, CardView parcelDescriptionCardView, TextView parcelDetailsDesc, ImageAssetView parcelImageView, CardView parcelMediaCardView, Button parcelMediaPlayButton, Button parcelMediaStopButton, TextView parcelMediaUrl, LinearLayout parcelMinorDetails, TextView parcelName, TextView parcelOwnerName, ChatterPicView parcelOwnerPic, Button parcelOwnerProfileButton, Button parcelSetHomeButton, ScrollView profileScroll, Button simRestartButton, CardView simRestartCardView, CardView userPickCardView, LinearLayout userPickDetails) {
        this.rootView = rootView;
        this.groupFounderCardView = groupFounderCardView;
        this.parcelArea = parcelArea;
        this.parcelDescriptionCardView = parcelDescriptionCardView;
        this.parcelDetailsDesc = parcelDetailsDesc;
        this.parcelImageView = parcelImageView;
        this.parcelMediaCardView = parcelMediaCardView;
        this.parcelMediaPlayButton = parcelMediaPlayButton;
        this.parcelMediaStopButton = parcelMediaStopButton;
        this.parcelMediaUrl = parcelMediaUrl;
        this.parcelMinorDetails = parcelMinorDetails;
        this.parcelName = parcelName;
        this.parcelOwnerName = parcelOwnerName;
        this.parcelOwnerPic = parcelOwnerPic;
        this.parcelOwnerProfileButton = parcelOwnerProfileButton;
        this.parcelSetHomeButton = parcelSetHomeButton;
        this.profileScroll = profileScroll;
        this.simRestartButton = simRestartButton;
        this.simRestartCardView = simRestartCardView;
        this.userPickCardView = userPickCardView;
        this.userPickDetails = userPickDetails;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static ParcelPropertiesFragmentBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ParcelPropertiesFragmentBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.parcel_properties_fragment, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ParcelPropertiesFragmentBinding bind(View rootView) {
        int id = R.id.group_founder_card_view;
        CardView groupFounderCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_founder_card_view);
        if (groupFounderCardView != null) {
            id = R.id.parcel_area;
            TextView parcelArea = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_area);
            if (parcelArea != null) {
                id = R.id.parcel_description_card_view;
                CardView parcelDescriptionCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.parcel_description_card_view);
                if (parcelDescriptionCardView != null) {
                    id = R.id.parcel_details_desc;
                    TextView parcelDetailsDesc = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_details_desc);
                    if (parcelDetailsDesc != null) {
                        id = R.id.parcel_image_view;
                        ImageAssetView parcelImageView = (ImageAssetView) ViewBindings.findChildViewById(rootView, R.id.parcel_image_view);
                        if (parcelImageView != null) {
                            id = R.id.parcel_media_card_view;
                            CardView parcelMediaCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.parcel_media_card_view);
                            if (parcelMediaCardView != null) {
                                id = R.id.parcel_media_play_button;
                                Button parcelMediaPlayButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_media_play_button);
                                if (parcelMediaPlayButton != null) {
                                    id = R.id.parcel_media_stop_button;
                                    Button parcelMediaStopButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_media_stop_button);
                                    if (parcelMediaStopButton != null) {
                                        id = R.id.parcel_media_url;
                                        TextView parcelMediaUrl = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_media_url);
                                        if (parcelMediaUrl != null) {
                                            id = R.id.parcel_minor_details;
                                            LinearLayout parcelMinorDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.parcel_minor_details);
                                            if (parcelMinorDetails != null) {
                                                id = R.id.parcel_name;
                                                TextView parcelName = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_name);
                                                if (parcelName != null) {
                                                    id = R.id.parcel_owner_name;
                                                    TextView parcelOwnerName = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_owner_name);
                                                    if (parcelOwnerName != null) {
                                                        id = R.id.parcel_owner_pic;
                                                        ChatterPicView parcelOwnerPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.parcel_owner_pic);
                                                        if (parcelOwnerPic != null) {
                                                            id = R.id.parcel_owner_profile_button;
                                                            Button parcelOwnerProfileButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_owner_profile_button);
                                                            if (parcelOwnerProfileButton != null) {
                                                                id = R.id.parcel_set_home_button;
                                                                Button parcelSetHomeButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_set_home_button);
                                                                if (parcelSetHomeButton != null) {
                                                                    ScrollView profileScroll = (ScrollView) rootView;
                                                                    id = R.id.sim_restart_button;
                                                                    Button simRestartButton = (Button) ViewBindings.findChildViewById(rootView, R.id.sim_restart_button);
                                                                    if (simRestartButton != null) {
                                                                        id = R.id.sim_restart_card_view;
                                                                        CardView simRestartCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.sim_restart_card_view);
                                                                        if (simRestartCardView != null) {
                                                                            id = R.id.user_pick_card_view;
                                                                            CardView userPickCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_pick_card_view);
                                                                            if (userPickCardView != null) {
                                                                                id = R.id.user_pick_details;
                                                                                LinearLayout userPickDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.user_pick_details);
                                                                                if (userPickDetails != null) {
                                                                                    return new ParcelPropertiesFragmentBinding((ScrollView) rootView, groupFounderCardView, parcelArea, parcelDescriptionCardView, parcelDetailsDesc, parcelImageView, parcelMediaCardView, parcelMediaPlayButton, parcelMediaStopButton, parcelMediaUrl, parcelMinorDetails, parcelName, parcelOwnerName, parcelOwnerPic, parcelOwnerProfileButton, parcelSetHomeButton, profileScroll, simRestartButton, simRestartCardView, userPickCardView, userPickDetails);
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
