package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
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
public final class UserProfileTabMainBinding implements ViewBinding {
    public final Button aboutEditButton;
    public final Button buttonCopyAgentKey;
    public final Button buttonEditNotes;
    public final Button changePicButton;
    public final CardView friendPermissionsCardView;
    public final CheckBox friendPermEditCheckbox;
    public final ImageView friendPermEditIcon;
    public final CheckBox friendPermMapCheckbox;
    public final ImageView friendPermMapIcon;
    public final CheckBox friendPermOnlineCheckbox;
    public final ImageView friendPermOnlineIcon;
    public final LoadingLayout loadingLayout;
    public final LinearLayout profileMinorDetails;
    public final NestedScrollView profileScroll;
    private final LoadingLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;
    public final TextView textProfileAge;
    public final TextView textProfileAgentKey;
    public final TextView textProfileNotesText;
    public final TextView textProfileOnline;
    public final TextView textProfilePrimaryName;
    public final TextView textProfileSecondaryName;
    public final CardView userAgentKeyCardView;
    public final CardView userMainCardView;
    public final CardView userPartnerCardView;
    public final ImageAssetView userPicView;
    public final CardView userProfileAboutCardView;
    public final TextView userProfileAboutText;
    public final LinearLayout userProfileDetails;
    public final TextView userProfileNotesCaption;
    public final CardView userProfileNotesCardView;
    public final TextView userProfilePartnerName;
    public final ChatterPicView userProfilePartnerPic;
    public final Button userProfileViewPartnerButton;
    public final CardView userWebProfileCardView;
    public final TextView userWebProfileLink;

    private UserProfileTabMainBinding(LoadingLayout rootView, Button aboutEditButton, Button buttonCopyAgentKey, Button buttonEditNotes, Button changePicButton, CardView friendPermissionsCardView, CheckBox friendPermEditCheckbox, ImageView friendPermEditIcon, CheckBox friendPermMapCheckbox, ImageView friendPermMapIcon, CheckBox friendPermOnlineCheckbox, ImageView friendPermOnlineIcon, LoadingLayout loadingLayout, LinearLayout profileMinorDetails, NestedScrollView profileScroll, SwipeRefreshLayout swipeRefreshLayout, TextView textProfileAge, TextView textProfileAgentKey, TextView textProfileNotesText, TextView textProfileOnline, TextView textProfilePrimaryName, TextView textProfileSecondaryName, CardView userAgentKeyCardView, CardView userMainCardView, CardView userPartnerCardView, ImageAssetView userPicView, CardView userProfileAboutCardView, TextView userProfileAboutText, LinearLayout userProfileDetails, TextView userProfileNotesCaption, CardView userProfileNotesCardView, TextView userProfilePartnerName, ChatterPicView userProfilePartnerPic, Button userProfileViewPartnerButton, CardView userWebProfileCardView, TextView userWebProfileLink) {
        this.rootView = rootView;
        this.aboutEditButton = aboutEditButton;
        this.buttonCopyAgentKey = buttonCopyAgentKey;
        this.buttonEditNotes = buttonEditNotes;
        this.changePicButton = changePicButton;
        this.friendPermissionsCardView = friendPermissionsCardView;
        this.friendPermEditCheckbox = friendPermEditCheckbox;
        this.friendPermEditIcon = friendPermEditIcon;
        this.friendPermMapCheckbox = friendPermMapCheckbox;
        this.friendPermMapIcon = friendPermMapIcon;
        this.friendPermOnlineCheckbox = friendPermOnlineCheckbox;
        this.friendPermOnlineIcon = friendPermOnlineIcon;
        this.loadingLayout = loadingLayout;
        this.profileMinorDetails = profileMinorDetails;
        this.profileScroll = profileScroll;
        this.swipeRefreshLayout = swipeRefreshLayout;
        this.textProfileAge = textProfileAge;
        this.textProfileAgentKey = textProfileAgentKey;
        this.textProfileNotesText = textProfileNotesText;
        this.textProfileOnline = textProfileOnline;
        this.textProfilePrimaryName = textProfilePrimaryName;
        this.textProfileSecondaryName = textProfileSecondaryName;
        this.userAgentKeyCardView = userAgentKeyCardView;
        this.userMainCardView = userMainCardView;
        this.userPartnerCardView = userPartnerCardView;
        this.userPicView = userPicView;
        this.userProfileAboutCardView = userProfileAboutCardView;
        this.userProfileAboutText = userProfileAboutText;
        this.userProfileDetails = userProfileDetails;
        this.userProfileNotesCaption = userProfileNotesCaption;
        this.userProfileNotesCardView = userProfileNotesCardView;
        this.userProfilePartnerName = userProfilePartnerName;
        this.userProfilePartnerPic = userProfilePartnerPic;
        this.userProfileViewPartnerButton = userProfileViewPartnerButton;
        this.userWebProfileCardView = userWebProfileCardView;
        this.userWebProfileLink = userWebProfileLink;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LoadingLayout getRoot() {
        return this.rootView;
    }

    public static UserProfileTabMainBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserProfileTabMainBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_profile_tab_main, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserProfileTabMainBinding bind(View rootView) {
        int id = R.id.about_edit_button;
        Button aboutEditButton = (Button) ViewBindings.findChildViewById(rootView, R.id.about_edit_button);
        if (aboutEditButton != null) {
            id = R.id.button_copy_agent_key;
            Button buttonCopyAgentKey = (Button) ViewBindings.findChildViewById(rootView, R.id.button_copy_agent_key);
            if (buttonCopyAgentKey != null) {
                id = R.id.button_edit_notes;
                Button buttonEditNotes = (Button) ViewBindings.findChildViewById(rootView, R.id.button_edit_notes);
                if (buttonEditNotes != null) {
                    id = R.id.change_pic_button;
                    Button changePicButton = (Button) ViewBindings.findChildViewById(rootView, R.id.change_pic_button);
                    if (changePicButton != null) {
                        id = R.id.friend_permissions_card_view;
                        CardView friendPermissionsCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.friend_permissions_card_view);
                        if (friendPermissionsCardView != null) {
                            id = R.id.friend_perm_edit_checkbox;
                            CheckBox friendPermEditCheckbox = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.friend_perm_edit_checkbox);
                            if (friendPermEditCheckbox != null) {
                                id = R.id.friend_perm_edit_icon;
                                ImageView friendPermEditIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.friend_perm_edit_icon);
                                if (friendPermEditIcon != null) {
                                    id = R.id.friend_perm_map_checkbox;
                                    CheckBox friendPermMapCheckbox = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.friend_perm_map_checkbox);
                                    if (friendPermMapCheckbox != null) {
                                        id = R.id.friend_perm_map_icon;
                                        ImageView friendPermMapIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.friend_perm_map_icon);
                                        if (friendPermMapIcon != null) {
                                            id = R.id.friend_perm_online_checkbox;
                                            CheckBox friendPermOnlineCheckbox = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.friend_perm_online_checkbox);
                                            if (friendPermOnlineCheckbox != null) {
                                                id = R.id.friend_perm_online_icon;
                                                ImageView friendPermOnlineIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.friend_perm_online_icon);
                                                if (friendPermOnlineIcon != null) {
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
                                    id = R.id.text_profile_age;
                                    TextView textProfileAge = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_age);
                                    if (textProfileAge != null) {
                                        id = R.id.text_profile_agent_key;
                                        TextView textProfileAgentKey = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_agent_key);
                                        if (textProfileAgentKey != null) {
                                            id = R.id.text_profile_notes_text;
                                            TextView textProfileNotesText = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_notes_text);
                                            if (textProfileNotesText != null) {
                                                id = R.id.text_profile_online;
                                                TextView textProfileOnline = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_online);
                                                if (textProfileOnline != null) {
                                                    id = R.id.text_profile_primary_name;
                                                    TextView textProfilePrimaryName = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_primary_name);
                                                    if (textProfilePrimaryName != null) {
                                                        id = R.id.text_profile_secondary_name;
                                                        TextView textProfileSecondaryName = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_profile_secondary_name);
                                                        if (textProfileSecondaryName != null) {
                                                            id = R.id.user_agent_key_card_view;
                                                            CardView userAgentKeyCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_agent_key_card_view);
                                                            if (userAgentKeyCardView != null) {
                                                                id = R.id.user_main_card_view;
                                                                CardView userMainCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_main_card_view);
                                                                if (userMainCardView != null) {
                                                                    id = R.id.user_partner_card_view;
                                                                    CardView userPartnerCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_partner_card_view);
                                                                    if (userPartnerCardView != null) {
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
                                                                                        id = R.id.user_profile_notes_caption;
                                                                                        TextView userProfileNotesCaption = (TextView) ViewBindings.findChildViewById(rootView, R.id.user_profile_notes_caption);
                                                                                        if (userProfileNotesCaption != null) {
                                                                                            id = R.id.user_profile_notes_card_view;
                                                                                            CardView userProfileNotesCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_profile_notes_card_view);
                                                                                            if (userProfileNotesCardView != null) {
                                                                                                id = R.id.user_profile_partner_name;
                                                                                                TextView userProfilePartnerName = (TextView) ViewBindings.findChildViewById(rootView, R.id.user_profile_partner_name);
                                                                                                if (userProfilePartnerName != null) {
                                                                                                    id = R.id.user_profile_partner_pic;
                                                                                                    ChatterPicView userProfilePartnerPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.user_profile_partner_pic);
                                                                                                    if (userProfilePartnerPic != null) {
                                                                                                        id = R.id.user_profile_view_partner_button;
                                                                                                        Button userProfileViewPartnerButton = (Button) ViewBindings.findChildViewById(rootView, R.id.user_profile_view_partner_button);
                                                                                                        if (userProfileViewPartnerButton != null) {
                                                                                                            id = R.id.user_web_profile_card_view;
                                                                                                            CardView userWebProfileCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_web_profile_card_view);
                                                                                                            if (userWebProfileCardView != null) {
                                                                                                                id = R.id.user_web_profile_link;
                                                                                                                TextView userWebProfileLink = (TextView) ViewBindings.findChildViewById(rootView, R.id.user_web_profile_link);
                                                                                                                if (userWebProfileLink != null) {
                                                                                                                    return new UserProfileTabMainBinding((LoadingLayout) rootView, aboutEditButton, buttonCopyAgentKey, buttonEditNotes, changePicButton, friendPermissionsCardView, friendPermEditCheckbox, friendPermEditIcon, friendPermMapCheckbox, friendPermMapIcon, friendPermOnlineCheckbox, friendPermOnlineIcon, loadingLayout, profileMinorDetails, profileScroll, swipeRefreshLayout, textProfileAge, textProfileAgentKey, textProfileNotesText, textProfileOnline, textProfilePrimaryName, textProfileSecondaryName, userAgentKeyCardView, userMainCardView, userPartnerCardView, userPicView, userProfileAboutCardView, userProfileAboutText, userProfileDetails, userProfileNotesCaption, userProfileNotesCardView, userProfilePartnerName, userProfilePartnerPic, userProfileViewPartnerButton, userWebProfileCardView, userWebProfileLink);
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
                                }
                            }
                        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
