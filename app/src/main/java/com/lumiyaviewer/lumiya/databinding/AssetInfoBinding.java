package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class AssetInfoBinding implements ViewBinding {
    public final Button assetActionButton;
    public final Button assetAttachButton;
    public final Button assetCreatorButton;
    public final CardView assetCreatorCardView;
    public final TextView assetCreatorName;
    public final ChatterPicView assetCreatorPic;
    public final CardView assetDescriptionCardView;
    public final Button assetDetachButton;
    public final TextView assetInfoDescription;
    public final ImageView assetInfoIcon;
    public final TextView assetInfoName;
    public final TextView assetInfoType;
    public final Button assetLastOwnerButton;
    public final CardView assetLastOwnerCardView;
    public final TextView assetLastOwnerName;
    public final ChatterPicView assetLastOwnerPic;
    public final CardView assetNameTypeCardView;
    public final Button assetOwnerButton;
    public final CardView assetOwnerCardView;
    public final TextView assetOwnerName;
    public final ChatterPicView assetOwnerPic;
    public final TextView assetPermissionEveryoneCopy;
    public final TextView assetPermissionEveryoneModify;
    public final TextView assetPermissionEveryoneTransfer;
    public final TextView assetPermissionGroupCopy;
    public final TextView assetPermissionGroupModify;
    public final TextView assetPermissionGroupTransfer;
    public final TextView assetPermissionNextOwnerCopy;
    public final TextView assetPermissionNextOwnerModify;
    public final TextView assetPermissionNextOwnerTransfer;
    public final TextView assetPermissionOwnerCopy;
    public final TextView assetPermissionOwnerModify;
    public final TextView assetPermissionOwnerTransfer;
    public final CardView assetPermissionsCardView;
    public final Button assetPlayAnimButton;
    public final Button assetPlayGestureButton;
    public final Button assetStopAnimButton;
    public final Button assetTakeOffButton;
    public final Button assetWearButton;
    public final TextView assetWornText;
    public final Button editPermissionsButton;
    public final LoadingLayout loadingLayout;
    public final ScrollView profileScroll;
    private final SwipeRefreshLayout rootView;
    public final SwipeRefreshLayout swipeRefreshLayout;

    private AssetInfoBinding(SwipeRefreshLayout rootView, Button assetActionButton, Button assetAttachButton, Button assetCreatorButton, CardView assetCreatorCardView, TextView assetCreatorName, ChatterPicView assetCreatorPic, CardView assetDescriptionCardView, Button assetDetachButton, TextView assetInfoDescription, ImageView assetInfoIcon, TextView assetInfoName, TextView assetInfoType, Button assetLastOwnerButton, CardView assetLastOwnerCardView, TextView assetLastOwnerName, ChatterPicView assetLastOwnerPic, CardView assetNameTypeCardView, Button assetOwnerButton, CardView assetOwnerCardView, TextView assetOwnerName, ChatterPicView assetOwnerPic, TextView assetPermissionEveryoneCopy, TextView assetPermissionEveryoneModify, TextView assetPermissionEveryoneTransfer, TextView assetPermissionGroupCopy, TextView assetPermissionGroupModify, TextView assetPermissionGroupTransfer, TextView assetPermissionNextOwnerCopy, TextView assetPermissionNextOwnerModify, TextView assetPermissionNextOwnerTransfer, TextView assetPermissionOwnerCopy, TextView assetPermissionOwnerModify, TextView assetPermissionOwnerTransfer, CardView assetPermissionsCardView, Button assetPlayAnimButton, Button assetPlayGestureButton, Button assetStopAnimButton, Button assetTakeOffButton, Button assetWearButton, TextView assetWornText, Button editPermissionsButton, LoadingLayout loadingLayout, ScrollView profileScroll, SwipeRefreshLayout swipeRefreshLayout) {
        this.rootView = rootView;
        this.assetActionButton = assetActionButton;
        this.assetAttachButton = assetAttachButton;
        this.assetCreatorButton = assetCreatorButton;
        this.assetCreatorCardView = assetCreatorCardView;
        this.assetCreatorName = assetCreatorName;
        this.assetCreatorPic = assetCreatorPic;
        this.assetDescriptionCardView = assetDescriptionCardView;
        this.assetDetachButton = assetDetachButton;
        this.assetInfoDescription = assetInfoDescription;
        this.assetInfoIcon = assetInfoIcon;
        this.assetInfoName = assetInfoName;
        this.assetInfoType = assetInfoType;
        this.assetLastOwnerButton = assetLastOwnerButton;
        this.assetLastOwnerCardView = assetLastOwnerCardView;
        this.assetLastOwnerName = assetLastOwnerName;
        this.assetLastOwnerPic = assetLastOwnerPic;
        this.assetNameTypeCardView = assetNameTypeCardView;
        this.assetOwnerButton = assetOwnerButton;
        this.assetOwnerCardView = assetOwnerCardView;
        this.assetOwnerName = assetOwnerName;
        this.assetOwnerPic = assetOwnerPic;
        this.assetPermissionEveryoneCopy = assetPermissionEveryoneCopy;
        this.assetPermissionEveryoneModify = assetPermissionEveryoneModify;
        this.assetPermissionEveryoneTransfer = assetPermissionEveryoneTransfer;
        this.assetPermissionGroupCopy = assetPermissionGroupCopy;
        this.assetPermissionGroupModify = assetPermissionGroupModify;
        this.assetPermissionGroupTransfer = assetPermissionGroupTransfer;
        this.assetPermissionNextOwnerCopy = assetPermissionNextOwnerCopy;
        this.assetPermissionNextOwnerModify = assetPermissionNextOwnerModify;
        this.assetPermissionNextOwnerTransfer = assetPermissionNextOwnerTransfer;
        this.assetPermissionOwnerCopy = assetPermissionOwnerCopy;
        this.assetPermissionOwnerModify = assetPermissionOwnerModify;
        this.assetPermissionOwnerTransfer = assetPermissionOwnerTransfer;
        this.assetPermissionsCardView = assetPermissionsCardView;
        this.assetPlayAnimButton = assetPlayAnimButton;
        this.assetPlayGestureButton = assetPlayGestureButton;
        this.assetStopAnimButton = assetStopAnimButton;
        this.assetTakeOffButton = assetTakeOffButton;
        this.assetWearButton = assetWearButton;
        this.assetWornText = assetWornText;
        this.editPermissionsButton = editPermissionsButton;
        this.loadingLayout = loadingLayout;
        this.profileScroll = profileScroll;
        this.swipeRefreshLayout = swipeRefreshLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public SwipeRefreshLayout getRoot() {
        return this.rootView;
    }

    public static AssetInfoBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static AssetInfoBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.asset_info, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static AssetInfoBinding bind(View rootView) {
        int id = R.id.asset_action_button;
        Button assetActionButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_action_button);
        if (assetActionButton != null) {
            id = R.id.asset_attach_button;
            Button assetAttachButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_attach_button);
            if (assetAttachButton != null) {
                id = R.id.asset_creator_button;
                Button assetCreatorButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_creator_button);
                if (assetCreatorButton != null) {
                    id = R.id.asset_creator_card_view;
                    CardView assetCreatorCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.asset_creator_card_view);
                    if (assetCreatorCardView != null) {
                        id = R.id.asset_creator_name;
                        TextView assetCreatorName = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_creator_name);
                        if (assetCreatorName != null) {
                            id = R.id.asset_creator_pic;
                            ChatterPicView assetCreatorPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.asset_creator_pic);
                            if (assetCreatorPic != null) {
                                id = R.id.asset_description_card_view;
                                CardView assetDescriptionCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.asset_description_card_view);
                                if (assetDescriptionCardView != null) {
                                    id = R.id.asset_detach_button;
                                    Button assetDetachButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_detach_button);
                                    if (assetDetachButton != null) {
                                        id = R.id.asset_info_description;
                                        TextView assetInfoDescription = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_info_description);
                                        if (assetInfoDescription != null) {
                                            id = R.id.asset_info_icon;
                                            ImageView assetInfoIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.asset_info_icon);
                                            if (assetInfoIcon != null) {
                                                id = R.id.asset_info_name;
                                                TextView assetInfoName = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_info_name);
                                                if (assetInfoName != null) {
                                                    id = R.id.asset_info_type;
                                                    TextView assetInfoType = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_info_type);
                                                    if (assetInfoType != null) {
                                                        id = R.id.asset_last_owner_button;
                                                        Button assetLastOwnerButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_last_owner_button);
                                                        if (assetLastOwnerButton != null) {
                                                            id = R.id.asset_last_owner_card_view;
                                                            CardView assetLastOwnerCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.asset_last_owner_card_view);
                                                            if (assetLastOwnerCardView != null) {
                                                                id = R.id.asset_last_owner_name;
                                                                TextView assetLastOwnerName = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_last_owner_name);
                                                                if (assetLastOwnerName != null) {
                                                                    id = R.id.asset_last_owner_pic;
                                                                    ChatterPicView assetLastOwnerPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.asset_last_owner_pic);
                                                                    if (assetLastOwnerPic != null) {
                                                                        id = R.id.asset_name_type_card_view;
                                                                        CardView assetNameTypeCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.asset_name_type_card_view);
                                                                        if (assetNameTypeCardView != null) {
                                                                            id = R.id.asset_owner_button;
                                                                            Button assetOwnerButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_owner_button);
                                                                            if (assetOwnerButton != null) {
                                                                                id = R.id.asset_owner_card_view;
                                                                                CardView assetOwnerCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.asset_owner_card_view);
                                                                                if (assetOwnerCardView != null) {
                                                                                    id = R.id.asset_owner_name;
                                                                                    TextView assetOwnerName = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_owner_name);
                                                                                    if (assetOwnerName != null) {
                                                                                        id = R.id.asset_owner_pic;
                                                                                        ChatterPicView assetOwnerPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.asset_owner_pic);
                                                                                        if (assetOwnerPic != null) {
                                                                                            id = R.id.asset_permission_everyone_copy;
                                                                                            TextView assetPermissionEveryoneCopy = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_everyone_copy);
                                                                                            if (assetPermissionEveryoneCopy != null) {
                                                                                                id = R.id.asset_permission_everyone_modify;
                                                                                                TextView assetPermissionEveryoneModify = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_everyone_modify);
                                                                                                if (assetPermissionEveryoneModify != null) {
                                                                                                    id = R.id.asset_permission_everyone_transfer;
                                                                                                    TextView assetPermissionEveryoneTransfer = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_everyone_transfer);
                                                                                                    if (assetPermissionEveryoneTransfer != null) {
                                                                                                        id = R.id.asset_permission_group_copy;
                                                                                                        TextView assetPermissionGroupCopy = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_group_copy);
                                                                                                        if (assetPermissionGroupCopy != null) {
                                                                                                            id = R.id.asset_permission_group_modify;
                                                                                                            TextView assetPermissionGroupModify = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_group_modify);
                                                                                                            if (assetPermissionGroupModify != null) {
                                                                                                                id = R.id.asset_permission_group_transfer;
                                                                                                                TextView assetPermissionGroupTransfer = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_group_transfer);
                                                                                                                if (assetPermissionGroupTransfer != null) {
                                                                                                                    id = R.id.asset_permission_next_owner_copy;
                                                                                                                    TextView assetPermissionNextOwnerCopy = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_next_owner_copy);
                                                                                                                    if (assetPermissionNextOwnerCopy != null) {
                                                                                                                        id = R.id.asset_permission_next_owner_modify;
                                                                                                                        TextView assetPermissionNextOwnerModify = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_next_owner_modify);
                                                                                                                        if (assetPermissionNextOwnerModify != null) {
                                                                                                                            id = R.id.asset_permission_next_owner_transfer;
                                                                                                                            TextView assetPermissionNextOwnerTransfer = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_next_owner_transfer);
                                                                                                                            if (assetPermissionNextOwnerTransfer != null) {
                                                                                                                                id = R.id.asset_permission_owner_copy;
                                                                                                                                TextView assetPermissionOwnerCopy = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_owner_copy);
                                                                                                                                if (assetPermissionOwnerCopy != null) {
                                                                                                                                    id = R.id.asset_permission_owner_modify;
                                                                                                                                    TextView assetPermissionOwnerModify = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_owner_modify);
                                                                                                                                    if (assetPermissionOwnerModify != null) {
                                                                                                                                        id = R.id.asset_permission_owner_transfer;
                                                                                                                                        TextView assetPermissionOwnerTransfer = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_permission_owner_transfer);
                                                                                                                                        if (assetPermissionOwnerTransfer != null) {
                                                                                                                                            id = R.id.asset_permissions_card_view;
                                                                                                                                            CardView assetPermissionsCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.asset_permissions_card_view);
                                                                                                                                            if (assetPermissionsCardView != null) {
                                                                                                                                                id = R.id.asset_play_anim_button;
                                                                                                                                                Button assetPlayAnimButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_play_anim_button);
                                                                                                                                                if (assetPlayAnimButton != null) {
                                                                                                                                                    id = R.id.asset_play_gesture_button;
                                                                                                                                                    Button assetPlayGestureButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_play_gesture_button);
                                                                                                                                                    if (assetPlayGestureButton != null) {
                                                                                                                                                        id = R.id.asset_stop_anim_button;
                                                                                                                                                        Button assetStopAnimButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_stop_anim_button);
                                                                                                                                                        if (assetStopAnimButton != null) {
                                                                                                                                                            id = R.id.asset_take_off_button;
                                                                                                                                                            Button assetTakeOffButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_take_off_button);
                                                                                                                                                            if (assetTakeOffButton != null) {
                                                                                                                                                                id = R.id.asset_wear_button;
                                                                                                                                                                Button assetWearButton = (Button) ViewBindings.findChildViewById(rootView, R.id.asset_wear_button);
                                                                                                                                                                if (assetWearButton != null) {
                                                                                                                                                                    id = R.id.asset_worn_text;
                                                                                                                                                                    TextView assetWornText = (TextView) ViewBindings.findChildViewById(rootView, R.id.asset_worn_text);
                                                                                                                                                                    if (assetWornText != null) {
                                                                                                                                                                        id = R.id.edit_permissions_button;
                                                                                                                                                                        Button editPermissionsButton = (Button) ViewBindings.findChildViewById(rootView, R.id.edit_permissions_button);
                                                                                                                                                                        if (editPermissionsButton != null) {
                                                                                                                                                                            id = R.id.loading_layout;
                                                                                                                                                                            LoadingLayout loadingLayout = (LoadingLayout) ViewBindings.findChildViewById(rootView, R.id.loading_layout);
                                                                                                                                                                            if (loadingLayout != null) {
                                                                                                                                                                                id = R.id.profile_scroll;
                                                                                                                                                                                ScrollView profileScroll = (ScrollView) ViewBindings.findChildViewById(rootView, R.id.profile_scroll);
                                                                                                                                                                                if (profileScroll != null) {
                                                                                                                                                                                    SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) rootView;
                                                                                                                                                                                    return new AssetInfoBinding((SwipeRefreshLayout) rootView, assetActionButton, assetAttachButton, assetCreatorButton, assetCreatorCardView, assetCreatorName, assetCreatorPic, assetDescriptionCardView, assetDetachButton, assetInfoDescription, assetInfoIcon, assetInfoName, assetInfoType, assetLastOwnerButton, assetLastOwnerCardView, assetLastOwnerName, assetLastOwnerPic, assetNameTypeCardView, assetOwnerButton, assetOwnerCardView, assetOwnerName, assetOwnerPic, assetPermissionEveryoneCopy, assetPermissionEveryoneModify, assetPermissionEveryoneTransfer, assetPermissionGroupCopy, assetPermissionGroupModify, assetPermissionGroupTransfer, assetPermissionNextOwnerCopy, assetPermissionNextOwnerModify, assetPermissionNextOwnerTransfer, assetPermissionOwnerCopy, assetPermissionOwnerModify, assetPermissionOwnerTransfer, assetPermissionsCardView, assetPlayAnimButton, assetPlayGestureButton, assetStopAnimButton, assetTakeOffButton, assetWearButton, assetWornText, editPermissionsButton, loadingLayout, profileScroll, swipeRefreshLayout);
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
