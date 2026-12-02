package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;

/* JADX INFO: loaded from: classes19.dex */
public final class TransactionLogItemBinding implements ViewBinding {
    public final TextView amountTextView;
    public final TextView finalBalanceTextView;
    private final LinearLayout rootView;
    public final TextView timeStampTextView;
    public final TextView userName;
    public final ChatterPicView userPicView;

    private TransactionLogItemBinding(LinearLayout rootView, TextView amountTextView, TextView finalBalanceTextView, TextView timeStampTextView, TextView userName, ChatterPicView userPicView) {
        this.rootView = rootView;
        this.amountTextView = amountTextView;
        this.finalBalanceTextView = finalBalanceTextView;
        this.timeStampTextView = timeStampTextView;
        this.userName = userName;
        this.userPicView = userPicView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static TransactionLogItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TransactionLogItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.transaction_log_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TransactionLogItemBinding bind(View rootView) {
        int id = R.id.amountTextView;
        TextView amountTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.amountTextView);
        if (amountTextView != null) {
            id = R.id.finalBalanceTextView;
            TextView finalBalanceTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.finalBalanceTextView);
            if (finalBalanceTextView != null) {
                id = R.id.timeStampTextView;
                TextView timeStampTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.timeStampTextView);
                if (timeStampTextView != null) {
                    id = R.id.user_name;
                    TextView userName = (TextView) ViewBindings.findChildViewById(rootView, R.id.user_name);
                    if (userName != null) {
                        id = R.id.userPicView;
                        ChatterPicView userPicView = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.userPicView);
                        if (userPicView != null) {
                            return new TransactionLogItemBinding((LinearLayout) rootView, amountTextView, finalBalanceTextView, timeStampTextView, userName, userPicView);
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
