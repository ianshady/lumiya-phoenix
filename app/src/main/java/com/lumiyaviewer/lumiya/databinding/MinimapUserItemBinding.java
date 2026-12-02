package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class MinimapUserItemBinding implements ViewBinding {
    private final CardView rootView;
    public final CardView userCardView;
    public final Button userItemChatButton;
    public final LinearLayout userItemSelectedLayout;
    public final FrameLayout userItemViewHolder;

    private MinimapUserItemBinding(CardView rootView, CardView userCardView, Button userItemChatButton, LinearLayout userItemSelectedLayout, FrameLayout userItemViewHolder) {
        this.rootView = rootView;
        this.userCardView = userCardView;
        this.userItemChatButton = userItemChatButton;
        this.userItemSelectedLayout = userItemSelectedLayout;
        this.userItemViewHolder = userItemViewHolder;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static MinimapUserItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MinimapUserItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.minimap_user_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MinimapUserItemBinding bind(View rootView) {
        CardView userCardView = (CardView) rootView;
        int id = R.id.user_item_chat_button;
        Button userItemChatButton = (Button) ViewBindings.findChildViewById(rootView, R.id.user_item_chat_button);
        if (userItemChatButton != null) {
            id = R.id.user_item_selected_layout;
            LinearLayout userItemSelectedLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.user_item_selected_layout);
            if (userItemSelectedLayout != null) {
                FrameLayout userItemViewHolder = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.user_item_view_holder);
                if (userItemViewHolder == null) {
                    id = R.id.user_item_view_holder;
                } else {
                    return new MinimapUserItemBinding((CardView) rootView, userCardView, userItemChatButton, userItemSelectedLayout, userItemViewHolder);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
