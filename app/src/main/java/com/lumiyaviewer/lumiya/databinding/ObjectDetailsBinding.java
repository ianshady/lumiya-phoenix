package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;

/* JADX INFO: loaded from: classes19.dex */
public final class ObjectDetailsBinding implements ViewBinding {
    public final CardView buyObjectCardView;
    public final CardView floatingTextCardView;
    public final TextView noObjectSelected;
    public final Button objectButtonBuy;
    public final TextView objectBuyDetails;
    public final TextView objectBuyDetailsBalance;
    public final Button objectContentsButton;
    public final LinearLayout objectDetails;
    public final TextView objectDetailsDesc;
    public final TextView objectDetailsName;
    public final TextView objectDetailsOwner;
    public final TextView objectFailToLoad;
    public final TextView objectHoverText;
    public final CardView objectNameCardView;
    public final LinearLayout objectNormalPayLayout;
    public final TextView objectOtherAmount;
    public final Button objectOwnerButton;
    public final CardView objectOwnerCardView;
    public final EditText objectPayAmount;
    public final Button objectPayButton;
    public final Button objectPayButton1;
    public final Button objectPayButton2;
    public final Button objectPayButton3;
    public final Button objectPayButton4;
    public final TextView objectPayDetailsBalance;
    public final LinearLayout objectQuickPayLayout;
    public final Button objectSitButton;
    public final Button objectStandButton;
    public final Button objectTouchButton;
    public final CardView payObjectCardView;
    public final ScrollView profileScroll;
    private final ScrollView rootView;
    public final ChatterPicView userPicView;

    private ObjectDetailsBinding(ScrollView rootView, CardView buyObjectCardView, CardView floatingTextCardView, TextView noObjectSelected, Button objectButtonBuy, TextView objectBuyDetails, TextView objectBuyDetailsBalance, Button objectContentsButton, LinearLayout objectDetails, TextView objectDetailsDesc, TextView objectDetailsName, TextView objectDetailsOwner, TextView objectFailToLoad, TextView objectHoverText, CardView objectNameCardView, LinearLayout objectNormalPayLayout, TextView objectOtherAmount, Button objectOwnerButton, CardView objectOwnerCardView, EditText objectPayAmount, Button objectPayButton, Button objectPayButton1, Button objectPayButton2, Button objectPayButton3, Button objectPayButton4, TextView objectPayDetailsBalance, LinearLayout objectQuickPayLayout, Button objectSitButton, Button objectStandButton, Button objectTouchButton, CardView payObjectCardView, ScrollView profileScroll, ChatterPicView userPicView) {
        this.rootView = rootView;
        this.buyObjectCardView = buyObjectCardView;
        this.floatingTextCardView = floatingTextCardView;
        this.noObjectSelected = noObjectSelected;
        this.objectButtonBuy = objectButtonBuy;
        this.objectBuyDetails = objectBuyDetails;
        this.objectBuyDetailsBalance = objectBuyDetailsBalance;
        this.objectContentsButton = objectContentsButton;
        this.objectDetails = objectDetails;
        this.objectDetailsDesc = objectDetailsDesc;
        this.objectDetailsName = objectDetailsName;
        this.objectDetailsOwner = objectDetailsOwner;
        this.objectFailToLoad = objectFailToLoad;
        this.objectHoverText = objectHoverText;
        this.objectNameCardView = objectNameCardView;
        this.objectNormalPayLayout = objectNormalPayLayout;
        this.objectOtherAmount = objectOtherAmount;
        this.objectOwnerButton = objectOwnerButton;
        this.objectOwnerCardView = objectOwnerCardView;
        this.objectPayAmount = objectPayAmount;
        this.objectPayButton = objectPayButton;
        this.objectPayButton1 = objectPayButton1;
        this.objectPayButton2 = objectPayButton2;
        this.objectPayButton3 = objectPayButton3;
        this.objectPayButton4 = objectPayButton4;
        this.objectPayDetailsBalance = objectPayDetailsBalance;
        this.objectQuickPayLayout = objectQuickPayLayout;
        this.objectSitButton = objectSitButton;
        this.objectStandButton = objectStandButton;
        this.objectTouchButton = objectTouchButton;
        this.payObjectCardView = payObjectCardView;
        this.profileScroll = profileScroll;
        this.userPicView = userPicView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static ObjectDetailsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectDetailsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_details, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectDetailsBinding bind(View rootView) {
        int id = R.id.buy_object_card_view;
        CardView buyObjectCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.buy_object_card_view);
        if (buyObjectCardView != null) {
            id = R.id.floating_text_card_view;
            CardView floatingTextCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.floating_text_card_view);
            if (floatingTextCardView != null) {
                id = R.id.no_object_selected;
                TextView noObjectSelected = (TextView) ViewBindings.findChildViewById(rootView, R.id.no_object_selected);
                if (noObjectSelected != null) {
                    id = R.id.object_button_buy;
                    Button objectButtonBuy = (Button) ViewBindings.findChildViewById(rootView, R.id.object_button_buy);
                    if (objectButtonBuy != null) {
                        id = R.id.object_buy_details;
                        TextView objectBuyDetails = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_buy_details);
                        if (objectBuyDetails != null) {
                            id = R.id.object_buy_details_balance;
                            TextView objectBuyDetailsBalance = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_buy_details_balance);
                            if (objectBuyDetailsBalance != null) {
                                id = R.id.object_contents_button;
                                Button objectContentsButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_contents_button);
                                if (objectContentsButton != null) {
                                    id = R.id.object_details;
                                    LinearLayout objectDetails = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.object_details);
                                    if (objectDetails != null) {
                                        id = R.id.object_details_desc;
                                        TextView objectDetailsDesc = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_details_desc);
                                        if (objectDetailsDesc != null) {
                                            id = R.id.object_details_name;
                                            TextView objectDetailsName = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_details_name);
                                            if (objectDetailsName != null) {
                                                id = R.id.object_details_owner;
                                                TextView objectDetailsOwner = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_details_owner);
                                                if (objectDetailsOwner != null) {
                                                    id = R.id.object_fail_to_load;
                                                    TextView objectFailToLoad = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_fail_to_load);
                                                    if (objectFailToLoad != null) {
                                                        id = R.id.object_hover_text;
                                                        TextView objectHoverText = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_hover_text);
                                                        if (objectHoverText != null) {
                                                            id = R.id.object_name_card_view;
                                                            CardView objectNameCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.object_name_card_view);
                                                            if (objectNameCardView != null) {
                                                                id = R.id.object_normal_pay_layout;
                                                                LinearLayout objectNormalPayLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.object_normal_pay_layout);
                                                                if (objectNormalPayLayout != null) {
                                                                    id = R.id.object_other_amount;
                                                                    TextView objectOtherAmount = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_other_amount);
                                                                    if (objectOtherAmount != null) {
                                                                        id = R.id.object_owner_button;
                                                                        Button objectOwnerButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_owner_button);
                                                                        if (objectOwnerButton != null) {
                                                                            id = R.id.object_owner_card_view;
                                                                            CardView objectOwnerCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.object_owner_card_view);
                                                                            if (objectOwnerCardView != null) {
                                                                                id = R.id.object_pay_amount;
                                                                                EditText objectPayAmount = (EditText) ViewBindings.findChildViewById(rootView, R.id.object_pay_amount);
                                                                                if (objectPayAmount != null) {
                                                                                    id = R.id.object_pay_button;
                                                                                    Button objectPayButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button);
                                                                                    if (objectPayButton != null) {
                                                                                        id = R.id.object_pay_button1;
                                                                                        Button objectPayButton1 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button1);
                                                                                        if (objectPayButton1 != null) {
                                                                                            id = R.id.object_pay_button2;
                                                                                            Button objectPayButton2 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button2);
                                                                                            if (objectPayButton2 != null) {
                                                                                                id = R.id.object_pay_button3;
                                                                                                Button objectPayButton3 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button3);
                                                                                                if (objectPayButton3 != null) {
                                                                                                    id = R.id.object_pay_button4;
                                                                                                    Button objectPayButton4 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button4);
                                                                                                    if (objectPayButton4 != null) {
                                                                                                        id = R.id.object_pay_details_balance;
                                                                                                        TextView objectPayDetailsBalance = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_pay_details_balance);
                                                                                                        if (objectPayDetailsBalance != null) {
                                                                                                            id = R.id.object_quick_pay_layout;
                                                                                                            LinearLayout objectQuickPayLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.object_quick_pay_layout);
                                                                                                            if (objectQuickPayLayout != null) {
                                                                                                                id = R.id.object_sit_button;
                                                                                                                Button objectSitButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_sit_button);
                                                                                                                if (objectSitButton != null) {
                                                                                                                    id = R.id.object_stand_button;
                                                                                                                    Button objectStandButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_stand_button);
                                                                                                                    if (objectStandButton != null) {
                                                                                                                        id = R.id.object_touch_button;
                                                                                                                        Button objectTouchButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_touch_button);
                                                                                                                        if (objectTouchButton != null) {
                                                                                                                            id = R.id.pay_object_card_view;
                                                                                                                            CardView payObjectCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.pay_object_card_view);
                                                                                                                            if (payObjectCardView != null) {
                                                                                                                                ScrollView profileScroll = (ScrollView) rootView;
                                                                                                                                id = R.id.userPicView;
                                                                                                                                ChatterPicView userPicView = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.userPicView);
                                                                                                                                if (userPicView != null) {
                                                                                                                                    return new ObjectDetailsBinding((ScrollView) rootView, buyObjectCardView, floatingTextCardView, noObjectSelected, objectButtonBuy, objectBuyDetails, objectBuyDetailsBalance, objectContentsButton, objectDetails, objectDetailsDesc, objectDetailsName, objectDetailsOwner, objectFailToLoad, objectHoverText, objectNameCardView, objectNormalPayLayout, objectOtherAmount, objectOwnerButton, objectOwnerCardView, objectPayAmount, objectPayButton, objectPayButton1, objectPayButton2, objectPayButton3, objectPayButton4, objectPayDetailsBalance, objectQuickPayLayout, objectSitButton, objectStandButton, objectTouchButton, payObjectCardView, profileScroll, userPicView);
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
