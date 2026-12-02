package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupInfoBinding implements ViewBinding {
    public final Button buttonGroupJoin;
    public final Button buttonGroupLeave;
    public final LinearLayout groupDescWithImage;
    public final ImageAssetView groupInsignia;
    public final ScrollView groupMain;
    public final TextView groupMemberCount;
    private final ScrollView rootView;
    public final TextView textGroupCharter;
    public final TextView textGroupMembership;

    private GroupInfoBinding(ScrollView rootView, Button buttonGroupJoin, Button buttonGroupLeave, LinearLayout groupDescWithImage, ImageAssetView groupInsignia, ScrollView groupMain, TextView groupMemberCount, TextView textGroupCharter, TextView textGroupMembership) {
        this.rootView = rootView;
        this.buttonGroupJoin = buttonGroupJoin;
        this.buttonGroupLeave = buttonGroupLeave;
        this.groupDescWithImage = groupDescWithImage;
        this.groupInsignia = groupInsignia;
        this.groupMain = groupMain;
        this.groupMemberCount = groupMemberCount;
        this.textGroupCharter = textGroupCharter;
        this.textGroupMembership = textGroupMembership;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ScrollView getRoot() {
        return this.rootView;
    }

    public static GroupInfoBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupInfoBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_info, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupInfoBinding bind(View rootView) {
        int id = R.id.button_group_join;
        Button buttonGroupJoin = (Button) ViewBindings.findChildViewById(rootView, R.id.button_group_join);
        if (buttonGroupJoin != null) {
            id = R.id.button_group_leave;
            Button buttonGroupLeave = (Button) ViewBindings.findChildViewById(rootView, R.id.button_group_leave);
            if (buttonGroupLeave != null) {
                id = R.id.group_desc_with_image;
                LinearLayout groupDescWithImage = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.group_desc_with_image);
                if (groupDescWithImage != null) {
                    id = R.id.group_insignia;
                    ImageAssetView groupInsignia = (ImageAssetView) ViewBindings.findChildViewById(rootView, R.id.group_insignia);
                    if (groupInsignia != null) {
                        ScrollView groupMain = (ScrollView) rootView;
                        id = R.id.group_member_count;
                        TextView groupMemberCount = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_member_count);
                        if (groupMemberCount != null) {
                            id = R.id.text_group_charter;
                            TextView textGroupCharter = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_group_charter);
                            if (textGroupCharter != null) {
                                id = R.id.text_group_membership;
                                TextView textGroupMembership = (TextView) ViewBindings.findChildViewById(rootView, R.id.text_group_membership);
                                if (textGroupMembership != null) {
                                    return new GroupInfoBinding((ScrollView) rootView, buttonGroupJoin, buttonGroupLeave, groupDescWithImage, groupInsignia, groupMain, groupMemberCount, textGroupCharter, textGroupMembership);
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
