package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.core.widget.NestedScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class UserProfileTabFirstBinding implements ViewBinding {
    public final Button aboutEditButton;
    public final Button changePicButton;
    public final LoadingLayout loadingLayout;
    public final LinearLayout profileMinorDetails;
    public final NestedScrollView profileScroll;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;
    public final TextView textProfilePaymentInfo;
    public final CardView userMainCardView;
    public final ImageAssetView userPicView;
    public final CardView userProfileAboutCardView;
    public final TextView userProfileAboutText;
    public final LinearLayout userProfileDetails;

    private UserProfileTabFirstBinding(LoadingLayout rootView, Button aboutEditButton, Button changePicButton, LoadingLayout loadingLayout, LinearLayout profileMinorDetails, NestedScrollView profileScroll, SwipeRefreshLayout swipeRefreshLayout, TextView textProfilePaymentInfo, CardView userMainCardView, ImageAssetView userPicView, CardView userProfileAboutCardView, TextView userProfileAboutText, LinearLayout userProfileDetails) {
        this.rootView = rootView;
        this.aboutEditButton = aboutEditButton;
        this.changePicButton = changePicButton;
        this.loadingLayout = loadingLayout;
        this.profileMinorDetails = profileMinorDetails;
        this.profileScroll = profileScroll;
        this.swipeRefreshLayout = swipeRefreshLayout;
        this.textProfilePaymentInfo = textProfilePaymentInfo;
        this.userMainCardView = userMainCardView;
        this.userPicView = userPicView;
        this.userProfileAboutCardView = userProfileAboutCardView;
        this.userProfileAboutText = userProfileAboutText;
        this.userProfileDetails = userProfileDetails;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static UserProfileTabFirstBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserProfileTabFirstBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_profile_tab_first, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserProfileTabFirstBinding bind(View rootView) {
        int id = R.id.about_edit_button;
        Button aboutEditButton = (Button) ViewBindings.findChildViewById(rootView, R.id.about_edit_button);
        if (aboutEditButton != null) {
            id = R.id.change_pic_button;
            Button changePicButton = (Button) ViewBindings.findChildViewById(rootView, R.id.change_pic_button);
            if (changePicButton != null) {
                LoadingLayout loadingLayout = (LoadingLayout) rootView;
                id = R.id.profile_minor_details;
                LinearLayout profileMinorDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.profile_minor_details);
                if (profileMinorDetails != null) {
                    id = R.id.profile_scroll;
                    NestedScrollView profileScroll = (NestedScrollView) ViewBindings.findChildViewById(rootView, R.id.profile_scroll);
                    if (profileScroll != null) {
                        id = R.id.swipe_refresh_layout;
                        SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) ViewBindings.findChildViewById(rootView, R.id.swipe_refresh_layout);
                        if (swipeRefreshLayout != null) {
                            id = R.id.text_profile_payment_info;
                            TextView textProfilePaymentInfo = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_payment_info);
                            if (textProfilePaymentInfo != null) {
                                id = R.id.user_main_card_view;
                                CardView userMainCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_main_card_view);
                                if (userMainCardView != null) {
                                    id = R.id.user_pic_view;
                                    ImageAssetView userPicView = (ImageAssetView) ViewBindings.findChildViewById(rootView, R.id.user_pic_view);
                                    if (userPicView != null) {
                                        id = R.id.user_profile_about_card_view;
                                        CardView userProfileAboutCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_profile_about_card_view);
                                        if (userProfileAboutCardView != null) {
                                            id = R.id.user_profile_about_text;
                                            TextView userProfileAboutText = (TextView) ViewBindings.findChildViewById(rootView, R.id.user_profile_about_text);
                                            if (userProfileAboutText != null) {
                                                id = R.id.user_profile_details;
                                                LinearLayout userProfileDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.user_profile_details);
                                                if (userProfileDetails != null) {
                                                    return new UserProfileTabFirstBinding((LoadingLayout) rootView, aboutEditButton, changePicButton, loadingLayout, profileMinorDetails, profileScroll, swipeRefreshLayout, textProfilePaymentInfo, userMainCardView, userPicView, userProfileAboutCardView, userProfileAboutText, userProfileDetails);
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
