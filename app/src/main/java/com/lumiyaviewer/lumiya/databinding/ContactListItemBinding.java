package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.OnlineIndicatorView;
import com.lumiyaviewer.lumiya.ui.chat.TypingIndicatorView;

/* JADX INFO: loaded from: classes19.dex */
public final class ContactListItemBinding implements ViewBinding {
    public final ImageView activeGroupIcon;
    public final ImageView activeVoiceIcon;
    public final LinearLayout contactListItemLayout;
    public final TextView lastMessageText;
    public final OnlineIndicatorView onlineUserIcon;
    private final LinearLayout rootView;
    public final TypingIndicatorView typingIndicator;
    public final TextView unreadCountTextView;
    public final TextView userDistanceInlineTextView;
    public final TextView userDistanceTextView;
    public final TextView userNameTextView;
    public final ChatterPicView userPicView;

    private ContactListItemBinding(LinearLayout rootView, ImageView activeGroupIcon, ImageView activeVoiceIcon, LinearLayout contactListItemLayout, TextView lastMessageText, OnlineIndicatorView onlineUserIcon, TypingIndicatorView typingIndicator, TextView unreadCountTextView, TextView userDistanceInlineTextView, TextView userDistanceTextView, TextView userNameTextView, ChatterPicView userPicView) {
        this.rootView = rootView;
        this.activeGroupIcon = activeGroupIcon;
        this.activeVoiceIcon = activeVoiceIcon;
        this.contactListItemLayout = contactListItemLayout;
        this.lastMessageText = lastMessageText;
        this.onlineUserIcon = onlineUserIcon;
        this.typingIndicator = typingIndicator;
        this.unreadCountTextView = unreadCountTextView;
        this.userDistanceInlineTextView = userDistanceInlineTextView;
        this.userDistanceTextView = userDistanceTextView;
        this.userNameTextView = userNameTextView;
        this.userPicView = userPicView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ContactListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ContactListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.contact_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ContactListItemBinding bind(View rootView) {
        int id = R.id.activeGroupIcon;
        ImageView activeGroupIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.activeGroupIcon);
        if (activeGroupIcon != null) {
            id = R.id.activeVoiceIcon;
            ImageView activeVoiceIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.activeVoiceIcon);
            if (activeVoiceIcon != null) {
                LinearLayout contactListItemLayout = (LinearLayout) rootView;
                id = R.id.lastMessageText;
                TextView lastMessageText = (TextView) ViewBindings.findChildViewById(rootView, R.id.lastMessageText);
                if (lastMessageText != null) {
                    id = R.id.onlineUserIcon;
                    OnlineIndicatorView onlineUserIcon = (OnlineIndicatorView) ViewBindings.findChildViewById(rootView, R.id.onlineUserIcon);
                    if (onlineUserIcon != null) {
                        id = R.id.typing_indicator;
                        TypingIndicatorView typingIndicator = (TypingIndicatorView) ViewBindings.findChildViewById(rootView, R.id.typing_indicator);
                        if (typingIndicator != null) {
                            id = R.id.unreadCountTextView;
                            TextView unreadCountTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.unreadCountTextView);
                            if (unreadCountTextView != null) {
                                id = R.id.userDistanceInlineTextView;
                                TextView userDistanceInlineTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.userDistanceInlineTextView);
                                if (userDistanceInlineTextView != null) {
                                    id = R.id.userDistanceTextView;
                                    TextView userDistanceTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.userDistanceTextView);
                                    if (userDistanceTextView != null) {
                                        id = R.id.userNameTextView;
                                        TextView userNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.userNameTextView);
                                        if (userNameTextView != null) {
                                            id = R.id.userPicView;
                                            ChatterPicView userPicView = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.userPicView);
                                            if (userPicView != null) {
                                                return new ContactListItemBinding((LinearLayout) rootView, activeGroupIcon, activeVoiceIcon, contactListItemLayout, lastMessageText, onlineUserIcon, typingIndicator, unreadCountTextView, userDistanceInlineTextView, userDistanceTextView, userNameTextView, userPicView);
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
