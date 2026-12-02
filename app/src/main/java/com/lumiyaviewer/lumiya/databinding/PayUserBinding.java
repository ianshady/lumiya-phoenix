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
public final class PayUserBinding implements ViewBinding {
    public final CardView groupFounderCardView;
    public final EditText payAmount;
    public final TextView payUserAmountLabel;
    public final LinearLayout payUserLayout;
    public final TextView payUserMessageLabel;
    public final TextView paymentDetailsBalance;
    public final TextView receivingUserName;
    public final ChatterPicView receivingUserPic;
    public final Button receivingUserProfileButton;
    private final ScrollView rootView;
    public final Button userPayButton;
    public final EditText userPayMessage;

    private PayUserBinding(ScrollView rootView, CardView groupFounderCardView, EditText payAmount, TextView payUserAmountLabel, LinearLayout payUserLayout, TextView payUserMessageLabel, TextView paymentDetailsBalance, TextView receivingUserName, ChatterPicView receivingUserPic, Button receivingUserProfileButton, Button userPayButton, EditText userPayMessage) {
        this.rootView = rootView;
        this.groupFounderCardView = groupFounderCardView;
        this.payAmount = payAmount;
        this.payUserAmountLabel = payUserAmountLabel;
        this.payUserLayout = payUserLayout;
        this.payUserMessageLabel = payUserMessageLabel;
        this.paymentDetailsBalance = paymentDetailsBalance;
        this.receivingUserName = receivingUserName;
        this.receivingUserPic = receivingUserPic;
        this.receivingUserProfileButton = receivingUserProfileButton;
        this.userPayButton = userPayButton;
        this.userPayMessage = userPayMessage;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static PayUserBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static PayUserBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.pay_user, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static PayUserBinding bind(View rootView) {
        int id = R.id.group_founder_card_view;
        CardView groupFounderCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.group_founder_card_view);
        if (groupFounderCardView != null) {
            id = R.id.pay_amount;
            EditText payAmount = (EditText) ViewBindings.findChildViewById(rootView, R.id.pay_amount);
            if (payAmount != null) {
                id = R.id.pay_user_amount_label;
                TextView payUserAmountLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.pay_user_amount_label);
                if (payUserAmountLabel != null) {
                    id = R.id.pay_user_layout;
                    LinearLayout payUserLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.pay_user_layout);
                    if (payUserLayout != null) {
                        id = R.id.pay_user_message_label;
                        TextView payUserMessageLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.pay_user_message_label);
                        if (payUserMessageLabel != null) {
                            id = R.id.payment_details_balance;
                            TextView paymentDetailsBalance = (TextView) ViewBindings.findChildViewById(rootView, R.id.payment_details_balance);
                            if (paymentDetailsBalance != null) {
                                id = R.id.receiving_user_name;
                                TextView receivingUserName = (TextView) ViewBindings.findChildViewById(rootView, R.id.receiving_user_name);
                                if (receivingUserName != null) {
                                    id = R.id.receiving_user_pic;
                                    ChatterPicView receivingUserPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.receiving_user_pic);
                                    if (receivingUserPic != null) {
                                        id = R.id.receiving_user_profile_button;
                                        Button receivingUserProfileButton = (Button) ViewBindings.findChildViewById(rootView, R.id.receiving_user_profile_button);
                                        if (receivingUserProfileButton != null) {
                                            id = R.id.user_pay_button;
                                            Button userPayButton = (Button) ViewBindings.findChildViewById(rootView, R.id.user_pay_button);
                                            if (userPayButton != null) {
                                                id = R.id.user_pay_message;
                                                EditText userPayMessage = (EditText) ViewBindings.findChildViewById(rootView, R.id.user_pay_message);
                                                if (userPayMessage != null) {
                                                    return new PayUserBinding((ScrollView) rootView, groupFounderCardView, payAmount, payUserAmountLabel, payUserLayout, payUserMessageLabel, paymentDetailsBalance, receivingUserName, receivingUserPic, receivingUserProfileButton, userPayButton, userPayMessage);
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
