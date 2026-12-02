package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class ParcelInfoBinding implements ViewBinding {
    public final CardView groupFounderCardView;
    public final LoadingLayout loadingLayout;
    public final TextView parcelDetailsDesc;
    public final TextView parcelDetailsName;
    public final ImageAssetView parcelImageView;
    public final TextView parcelLocation;
    public final LinearLayout parcelMinorDetails;
    public final CardView parcelNameCardView;
    public final TextView parcelOwnerName;
    public final ChatterPicView parcelOwnerPic;
    public final Button parcelOwnerProfileButton;
    public final TextView parcelSimName;
    public final Button parcelTeleportButton;
    public final ScrollView profileScroll;
    private final SwipeRefreshLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;
    public final CardView userPickCardView;
    public final LinearLayout userPickDetails;

    private ParcelInfoBinding(SwipeRefreshLayout rootView, CardView groupFounderCardView, LoadingLayout loadingLayout, TextView parcelDetailsDesc, TextView parcelDetailsName, ImageAssetView parcelImageView, TextView parcelLocation, LinearLayout parcelMinorDetails, CardView parcelNameCardView, TextView parcelOwnerName, ChatterPicView parcelOwnerPic, Button parcelOwnerProfileButton, TextView parcelSimName, Button parcelTeleportButton, ScrollView profileScroll, SwipeRefreshLayout swipeRefreshLayout, CardView userPickCardView, LinearLayout userPickDetails) {
        this.rootView = rootView;
        this.groupFounderCardView = groupFounderCardView;
        this.loadingLayout = loadingLayout;
        this.parcelDetailsDesc = parcelDetailsDesc;
        this.parcelDetailsName = parcelDetailsName;
        this.parcelImageView = parcelImageView;
        this.parcelLocation = parcelLocation;
        this.parcelMinorDetails = parcelMinorDetails;
        this.parcelNameCardView = parcelNameCardView;
        this.parcelOwnerName = parcelOwnerName;
        this.parcelOwnerPic = parcelOwnerPic;
        this.parcelOwnerProfileButton = parcelOwnerProfileButton;
        this.parcelSimName = parcelSimName;
        this.parcelTeleportButton = parcelTeleportButton;
        this.profileScroll = profileScroll;
        this.swipeRefreshLayout = swipeRefreshLayout;
        this.userPickCardView = userPickCardView;
        this.userPickDetails = userPickDetails;
    }

    @Override // androidx.viewbinding.ViewBinding
    public SwipeRefreshLayout getRoot() {
        return this.rootView;
    }

    public static ParcelInfoBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ParcelInfoBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.parcel_info, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ParcelInfoBinding bind(View rootView) {
        int id = R.id.group_founder_card_view;
        CardView groupFounderCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_founder_card_view);
        if (groupFounderCardView != null) {
            id = R.id.loading_layout;
            LoadingLayout loadingLayout = (LoadingLayout) ViewBindings.findChildViewById(rootView, R.id.loading_layout);
            if (loadingLayout != null) {
                id = R.id.parcel_details_desc;
                TextView parcelDetailsDesc = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_details_desc);
                if (parcelDetailsDesc != null) {
                    id = R.id.parcel_details_name;
                    TextView parcelDetailsName = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_details_name);
                    if (parcelDetailsName != null) {
                        id = R.id.parcel_image_view;
                        ImageAssetView parcelImageView = (ImageAssetView) ViewBindings.findChildViewById(rootView, R.id.parcel_image_view);
                        if (parcelImageView != null) {
                            id = R.id.parcel_location;
                            TextView parcelLocation = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_location);
                            if (parcelLocation != null) {
                                id = R.id.parcel_minor_details;
                                LinearLayout parcelMinorDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.parcel_minor_details);
                                if (parcelMinorDetails != null) {
                                    id = R.id.parcel_name_card_view;
                                    CardView parcelNameCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.parcel_name_card_view);
                                    if (parcelNameCardView != null) {
                                        id = R.id.parcel_owner_name;
                                        TextView parcelOwnerName = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_owner_name);
                                        if (parcelOwnerName != null) {
                                            id = R.id.parcel_owner_pic;
                                            ChatterPicView parcelOwnerPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.parcel_owner_pic);
                                            if (parcelOwnerPic != null) {
                                                id = R.id.parcel_owner_profile_button;
                                                Button parcelOwnerProfileButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_owner_profile_button);
                                                if (parcelOwnerProfileButton != null) {
                                                    id = R.id.parcel_sim_name;
                                                    TextView parcelSimName = (TextView) ViewBindings.findChildViewById(rootView, R.id.parcel_sim_name);
                                                    if (parcelSimName != null) {
                                                        id = R.id.parcel_teleport_button;
                                                        Button parcelTeleportButton = (Button) ViewBindings.findChildViewById(rootView, R.id.parcel_teleport_button);
                                                        if (parcelTeleportButton != null) {
                                                            id = R.id.profile_scroll;
                                                            ScrollView profileScroll = (ScrollView) ViewBindings.findChildViewById(rootView, R.id.profile_scroll);
                                                            if (profileScroll != null) {
                                                                SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) rootView;
                                                                id = R.id.user_pick_card_view;
                                                                CardView userPickCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_pick_card_view);
                                                                if (userPickCardView != null) {
                                                                    id = R.id.user_pick_details;
                                                                    LinearLayout userPickDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.user_pick_details);
                                                                    if (userPickDetails != null) {
                                                                        return new ParcelInfoBinding((SwipeRefreshLayout) rootView, groupFounderCardView, loadingLayout, parcelDetailsDesc, parcelDetailsName, parcelImageView, parcelLocation, parcelMinorDetails, parcelNameCardView, parcelOwnerName, parcelOwnerPic, parcelOwnerProfileButton, parcelSimName, parcelTeleportButton, profileScroll, swipeRefreshLayout, userPickCardView, userPickDetails);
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
