package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.core.widget.NestedScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;

/* JADX INFO: loaded from: classes19.dex */
public final class UserPickBinding implements ViewBinding {
    public final Button changePicButton;
    public final TextView pickDescription;
    /* BUILD 9.69 hand-added (layout id added). */
    public final CardView pickDescriptionCardView;
    private final NestedScrollView rootView;
    public final CardView userPickCardView;
    public final Button userPickDescEditButton;
    public final LinearLayout userPickDetails;
    public final ImageAssetView userPickImageView;
    public final NestedScrollView userPickMain;
    public final LinearLayout userPickMinorDetails;
    public final Button userPickSetLocationButton;
    public final Button userPickTeleportButton;

    private UserPickBinding(NestedScrollView rootView, Button changePicButton, TextView pickDescription, CardView pickDescriptionCardView, CardView userPickCardView, Button userPickDescEditButton, LinearLayout userPickDetails, ImageAssetView userPickImageView, NestedScrollView userPickMain, LinearLayout userPickMinorDetails, Button userPickSetLocationButton, Button userPickTeleportButton) {
        this.rootView = rootView;
        this.changePicButton = changePicButton;
        this.pickDescription = pickDescription;
        this.pickDescriptionCardView = pickDescriptionCardView;
        this.userPickCardView = userPickCardView;
        this.userPickDescEditButton = userPickDescEditButton;
        this.userPickDetails = userPickDetails;
        this.userPickImageView = userPickImageView;
        this.userPickMain = userPickMain;
        this.userPickMinorDetails = userPickMinorDetails;
        this.userPickSetLocationButton = userPickSetLocationButton;
        this.userPickTeleportButton = userPickTeleportButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public NestedScrollView getRoot() {
        return this.rootView;
    }

    public static UserPickBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserPickBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_pick, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserPickBinding bind(View rootView) {
        int id = R.id.change_pic_button;
        Button changePicButton = (Button) ViewBindings.findChildViewById(rootView, R.id.change_pic_button);
        if (changePicButton != null) {
            id = R.id.pick_description;
            TextView pickDescription = (TextView) ViewBindings.findChildViewById(rootView, R.id.pick_description);
            CardView pickDescriptionCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.pick_description_card_view);
            if (pickDescription != null && pickDescriptionCardView != null) {
                id = R.id.user_pick_card_view;
                CardView userPickCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_pick_card_view);
                if (userPickCardView != null) {
                    id = R.id.user_pick_desc_edit_button;
                    Button userPickDescEditButton = (Button) ViewBindings.findChildViewById(rootView, R.id.user_pick_desc_edit_button);
                    if (userPickDescEditButton != null) {
                        id = R.id.user_pick_details;
                        LinearLayout userPickDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.user_pick_details);
                        if (userPickDetails != null) {
                            id = R.id.user_pick_image_view;
                            ImageAssetView userPickImageView = (ImageAssetView) ViewBindings.findChildViewById(rootView, R.id.user_pick_image_view);
                            if (userPickImageView != null) {
                                NestedScrollView userPickMain = (NestedScrollView) rootView;
                                id = R.id.user_pick_minor_details;
                                LinearLayout userPickMinorDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.user_pick_minor_details);
                                if (userPickMinorDetails != null) {
                                    id = R.id.user_pick_set_location_button;
                                    Button userPickSetLocationButton = (Button) ViewBindings.findChildViewById(rootView, R.id.user_pick_set_location_button);
                                    if (userPickSetLocationButton != null) {
                                        id = R.id.user_pick_teleport_button;
                                        Button userPickTeleportButton = (Button) ViewBindings.findChildViewById(rootView, R.id.user_pick_teleport_button);
                                        if (userPickTeleportButton != null) {
                                            return new UserPickBinding((NestedScrollView) rootView, changePicButton, pickDescription, pickDescriptionCardView, userPickCardView, userPickDescEditButton, userPickDetails, userPickImageView, userPickMain, userPickMinorDetails, userPickSetLocationButton, userPickTeleportButton);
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
