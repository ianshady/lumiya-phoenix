package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import androidx.core.widget.NestedScrollView;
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
public final class GroupProfileTabMainBinding implements ViewBinding {
    public final CheckBox activeGroupCheckbox;
    public final Button buttonCopyGroupKey;
    public final Button groupChangeRoleButton;
    public final CardView groupFounderCardView;
    public final TextView groupFounderName;
    public final ChatterPicView groupFounderPic;
    public final Button groupInviteButton;
    public final Button groupJoinButton;
    public final CardView groupKeyCardView;
    public final Button groupLeaveButton;
    public final CardView groupMainCardView;
    public final TextView groupMembershipCaption;
    public final CardView groupMembershipCardView;
    public final TextView groupMembershipRole;
    public final ImageAssetView groupPicView;
    public final CardView groupProfileCharterCardView;
    public final TextView groupProfileCharterText;
    public final Button groupProfileContributionButton;
    public final LinearLayout groupProfileDetails;
    public final Button groupProfileViewFounderButton;
    public final TextView landContributionText;
    public final LoadingLayout loadingLayout;
    public final CardView membershipSettingsCardView;
    public final LinearLayout profileMinorDetails;
    public final NestedScrollView profileScroll;
    private final SwipeRefreshLayout rootView;
    public final CheckBox showInProfileCheckbox;
    public final SwipeRefreshLayout swipeRefreshLayout;
    public final TextView textProfileGroupKey;
    public final TextView textProfileJoinFee;
    public final TextView textProfileMemberCount;
    public final TextView textProfileOpenEnrollment;
    public final TextView textProfileShowInSearch;

    private GroupProfileTabMainBinding(SwipeRefreshLayout rootView, CheckBox activeGroupCheckbox, Button buttonCopyGroupKey, Button groupChangeRoleButton, CardView groupFounderCardView, TextView groupFounderName, ChatterPicView groupFounderPic, Button groupInviteButton, Button groupJoinButton, CardView groupKeyCardView, Button groupLeaveButton, CardView groupMainCardView, TextView groupMembershipCaption, CardView groupMembershipCardView, TextView groupMembershipRole, ImageAssetView groupPicView, CardView groupProfileCharterCardView, TextView groupProfileCharterText, Button groupProfileContributionButton, LinearLayout groupProfileDetails, Button groupProfileViewFounderButton, TextView landContributionText, LoadingLayout loadingLayout, CardView membershipSettingsCardView, LinearLayout profileMinorDetails, NestedScrollView profileScroll, CheckBox showInProfileCheckbox, SwipeRefreshLayout swipeRefreshLayout, TextView textProfileGroupKey, TextView textProfileJoinFee, TextView textProfileMemberCount, TextView textProfileOpenEnrollment, TextView textProfileShowInSearch) {
        this.rootView = rootView;
        this.activeGroupCheckbox = activeGroupCheckbox;
        this.buttonCopyGroupKey = buttonCopyGroupKey;
        this.groupChangeRoleButton = groupChangeRoleButton;
        this.groupFounderCardView = groupFounderCardView;
        this.groupFounderName = groupFounderName;
        this.groupFounderPic = groupFounderPic;
        this.groupInviteButton = groupInviteButton;
        this.groupJoinButton = groupJoinButton;
        this.groupKeyCardView = groupKeyCardView;
        this.groupLeaveButton = groupLeaveButton;
        this.groupMainCardView = groupMainCardView;
        this.groupMembershipCaption = groupMembershipCaption;
        this.groupMembershipCardView = groupMembershipCardView;
        this.groupMembershipRole = groupMembershipRole;
        this.groupPicView = groupPicView;
        this.groupProfileCharterCardView = groupProfileCharterCardView;
        this.groupProfileCharterText = groupProfileCharterText;
        this.groupProfileContributionButton = groupProfileContributionButton;
        this.groupProfileDetails = groupProfileDetails;
        this.groupProfileViewFounderButton = groupProfileViewFounderButton;
        this.landContributionText = landContributionText;
        this.loadingLayout = loadingLayout;
        this.membershipSettingsCardView = membershipSettingsCardView;
        this.profileMinorDetails = profileMinorDetails;
        this.profileScroll = profileScroll;
        this.showInProfileCheckbox = showInProfileCheckbox;
        this.swipeRefreshLayout = swipeRefreshLayout;
        this.textProfileGroupKey = textProfileGroupKey;
        this.textProfileJoinFee = textProfileJoinFee;
        this.textProfileMemberCount = textProfileMemberCount;
        this.textProfileOpenEnrollment = textProfileOpenEnrollment;
        this.textProfileShowInSearch = textProfileShowInSearch;
    }

    @Override // androidx.viewbinding.ViewBinding
    public SwipeRefreshLayout getRoot() {
        return this.rootView;
    }

    public static GroupProfileTabMainBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupProfileTabMainBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_profile_tab_main, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupProfileTabMainBinding bind(View rootView) {
        int id = R.id.active_group_checkbox;
        CheckBox activeGroupCheckbox = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.active_group_checkbox);
        if (activeGroupCheckbox != null) {
            id = R.id.button_copy_group_key;
            Button buttonCopyGroupKey = (Button) ViewBindings.findChildViewById(rootView, R.id.button_copy_group_key);
            if (buttonCopyGroupKey != null) {
                id = R.id.group_change_role_button;
                Button groupChangeRoleButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_change_role_button);
                if (groupChangeRoleButton != null) {
                    id = R.id.group_founder_card_view;
                    CardView groupFounderCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_founder_card_view);
                    if (groupFounderCardView != null) {
                        id = R.id.group_founder_name;
                        TextView groupFounderName = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_founder_name);
                        if (groupFounderName != null) {
                            id = R.id.group_founder_pic;
                            ChatterPicView groupFounderPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.group_founder_pic);
                            if (groupFounderPic != null) {
                                id = R.id.group_invite_button;
                                Button groupInviteButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_invite_button);
                                if (groupInviteButton != null) {
                                    id = R.id.group_join_button;
                                    Button groupJoinButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_join_button);
                                    if (groupJoinButton != null) {
                                        id = R.id.group_key_card_view;
                                        CardView groupKeyCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_key_card_view);
                                        if (groupKeyCardView != null) {
                                            id = R.id.group_leave_button;
                                            Button groupLeaveButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_leave_button);
                                            if (groupLeaveButton != null) {
                                                id = R.id.group_main_card_view;
                                                CardView groupMainCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_main_card_view);
                                                if (groupMainCardView != null) {
                                                    id = R.id.group_membership_caption;
                                                    TextView groupMembershipCaption = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_membership_caption);
                                                    if (groupMembershipCaption != null) {
                                                        id = R.id.group_membership_card_view;
                                                        CardView groupMembershipCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_membership_card_view);
                                                        if (groupMembershipCardView != null) {
                                                            id = R.id.group_membership_role;
                                                            TextView groupMembershipRole = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_membership_role);
                                                            if (groupMembershipRole != null) {
                                                                id = R.id.group_pic_view;
                                                                ImageAssetView groupPicView = (ImageAssetView) ViewBindings.findChildViewById(rootView, R.id.group_pic_view);
                                                                if (groupPicView != null) {
                                                                    id = R.id.group_profile_charter_card_view;
                                                                    CardView groupProfileCharterCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_profile_charter_card_view);
                                                                    if (groupProfileCharterCardView != null) {
                                                                        id = R.id.group_profile_charter_text;
                                                                        TextView groupProfileCharterText = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_profile_charter_text);
                                                                        if (groupProfileCharterText != null) {
                                                                            id = R.id.group_profile_contribution_button;
                                                                            Button groupProfileContributionButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_profile_contribution_button);
                                                                            if (groupProfileContributionButton != null) {
                                                                                id = R.id.group_profile_details;
                                                                                LinearLayout groupProfileDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.group_profile_details);
                                                                                if (groupProfileDetails != null) {
                                                                                    id = R.id.group_profile_view_founder_button;
                                                                                    Button groupProfileViewFounderButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_profile_view_founder_button);
                                                                                    if (groupProfileViewFounderButton != null) {
                                                                                        id = R.id.land_contribution_text;
                                                                                        TextView landContributionText = (TextView) ViewBindings.findChildViewById(rootView, R.id.land_contribution_text);
                                                                                        if (landContributionText != null) {
                                                                                            id = R.id.loading_layout;
                                                                                            LoadingLayout loadingLayout = (LoadingLayout) ViewBindings.findChildViewById(rootView, R.id.loading_layout);
                                                                                            if (loadingLayout != null) {
                                                                                                id = R.id.membership_settings_card_view;
                                                                                                CardView membershipSettingsCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.membership_settings_card_view);
                                                                                                if (membershipSettingsCardView != null) {
                                                                                                    id = R.id.profile_minor_details;
                                                                                                    LinearLayout profileMinorDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.profile_minor_details);
                                                                                                    if (profileMinorDetails != null) {
                                                                                                        id = R.id.profile_scroll;
                                                                                                        NestedScrollView profileScroll = (NestedScrollView) ViewBindings.findChildViewById(rootView, R.id.profile_scroll);
                                                                                                        if (profileScroll != null) {
                                                                                                            id = R.id.show_in_profile_checkbox;
                                                                                                            CheckBox showInProfileCheckbox = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.show_in_profile_checkbox);
                                                                                                            if (showInProfileCheckbox != null) {
                                                                                                                SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) rootView;
                                                                                                                id = R.id.text_profile_group_key;
                                                                                                                TextView textProfileGroupKey = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_group_key);
                                                                                                                if (textProfileGroupKey != null) {
                                                                                                                    id = R.id.text_profile_join_fee;
                                                                                                                    TextView textProfileJoinFee = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_join_fee);
                                                                                                                    if (textProfileJoinFee != null) {
                                                                                                                        id = R.id.text_profile_member_count;
                                                                                                                        TextView textProfileMemberCount = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_member_count);
                                                                                                                        if (textProfileMemberCount != null) {
                                                                                                                            id = R.id.text_profile_open_enrollment;
                                                                                                                            TextView textProfileOpenEnrollment = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_open_enrollment);
                                                                                                                            if (textProfileOpenEnrollment != null) {
                                                                                                                                id = R.id.text_profile_show_in_search;
                                                                                                                                TextView textProfileShowInSearch = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_show_in_search);
                                                                                                                                if (textProfileShowInSearch != null) {
                                                                                                                                    return new GroupProfileTabMainBinding((SwipeRefreshLayout) rootView, activeGroupCheckbox, buttonCopyGroupKey, groupChangeRoleButton, groupFounderCardView, groupFounderName, groupFounderPic, groupInviteButton, groupJoinButton, groupKeyCardView, groupLeaveButton, groupMainCardView, groupMembershipCaption, groupMembershipCardView, groupMembershipRole, groupPicView, groupProfileCharterCardView, groupProfileCharterText, groupProfileContributionButton, groupProfileDetails, groupProfileViewFounderButton, landContributionText, loadingLayout, membershipSettingsCardView, profileMinorDetails, profileScroll, showInProfileCheckbox, swipeRefreshLayout, textProfileGroupKey, textProfileJoinFee, textProfileMemberCount, textProfileOpenEnrollment, textProfileShowInSearch);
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
