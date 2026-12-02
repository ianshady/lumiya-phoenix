package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupMemberListItemBinding implements ViewBinding {
    public final CardView groupMemberCardView;
    public final Button groupMemberChatButton;
    public final Button groupMemberEjectButton;
    public final Button groupMemberProfileButton;
    public final Button groupMemberRolesButton;
    public final LinearLayout groupMemberSelectedLayout;
    private final CardView rootView;
    public final TextView userNameTextView;
    public final TextView userOnlineStatusText;
    public final ChatterPicView userPicView;
    public final TextView userTitleText;

    private GroupMemberListItemBinding(CardView rootView, CardView groupMemberCardView, Button groupMemberChatButton, Button groupMemberEjectButton, Button groupMemberProfileButton, Button groupMemberRolesButton, LinearLayout groupMemberSelectedLayout, TextView userNameTextView, TextView userOnlineStatusText, ChatterPicView userPicView, TextView userTitleText) {
        this.rootView = rootView;
        this.groupMemberCardView = groupMemberCardView;
        this.groupMemberChatButton = groupMemberChatButton;
        this.groupMemberEjectButton = groupMemberEjectButton;
        this.groupMemberProfileButton = groupMemberProfileButton;
        this.groupMemberRolesButton = groupMemberRolesButton;
        this.groupMemberSelectedLayout = groupMemberSelectedLayout;
        this.userNameTextView = userNameTextView;
        this.userOnlineStatusText = userOnlineStatusText;
        this.userPicView = userPicView;
        this.userTitleText = userTitleText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static GroupMemberListItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupMemberListItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_member_list_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupMemberListItemBinding bind(View rootView) {
        CardView groupMemberCardView = (CardView) rootView;
        int id = R.id.group_member_chat_button;
        Button groupMemberChatButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_member_chat_button);
        if (groupMemberChatButton != null) {
            id = R.id.group_member_eject_button;
            Button groupMemberEjectButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_member_eject_button);
            if (groupMemberEjectButton != null) {
                id = R.id.group_member_profile_button;
                Button groupMemberProfileButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_member_profile_button);
                if (groupMemberProfileButton != null) {
                    id = R.id.group_member_roles_button;
                    Button groupMemberRolesButton = (Button) ViewBindings.findChildViewById(rootView, R.id.group_member_roles_button);
                    if (groupMemberRolesButton != null) {
                        id = R.id.group_member_selected_layout;
                        LinearLayout groupMemberSelectedLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.group_member_selected_layout);
                        if (groupMemberSelectedLayout != null) {
                            id = R.id.userNameTextView;
                            TextView userNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.userNameTextView);
                            if (userNameTextView != null) {
                                id = R.id.userOnlineStatusText;
                                TextView userOnlineStatusText = (TextView) ViewBindings.findChildViewById(rootView, R.id.userOnlineStatusText);
                                if (userOnlineStatusText != null) {
                                    id = R.id.userPicView;
                                    ChatterPicView userPicView = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.userPicView);
                                    if (userPicView != null) {
                                        TextView userTitleText = (TextView) ViewBindings.findChildViewById(rootView, R.id.userTitleText);
                                        if (userTitleText == null) {
                                            id = R.id.userTitleText;
                                        } else {
                                            return new GroupMemberListItemBinding((CardView) rootView, groupMemberCardView, groupMemberChatButton, groupMemberEjectButton, groupMemberProfileButton, groupMemberRolesButton, groupMemberSelectedLayout, userNameTextView, userOnlineStatusText, userPicView, userTitleText);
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
