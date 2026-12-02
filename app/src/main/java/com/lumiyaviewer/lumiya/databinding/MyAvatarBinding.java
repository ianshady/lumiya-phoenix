package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;

/* JADX INFO: loaded from: classes19.dex */
public final class MyAvatarBinding implements ViewBinding {
    public final ListView myAvaOptionsList;
    public final CardView myAvatarCardView;
    public final TextView myAvatarName;
    public final ChatterPicView myAvatarPic;
    private final LinearLayout rootView;

    private MyAvatarBinding(LinearLayout rootView, ListView myAvaOptionsList, CardView myAvatarCardView, TextView myAvatarName, ChatterPicView myAvatarPic) {
        this.rootView = rootView;
        this.myAvaOptionsList = myAvaOptionsList;
        this.myAvatarCardView = myAvatarCardView;
        this.myAvatarName = myAvatarName;
        this.myAvatarPic = myAvatarPic;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static MyAvatarBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MyAvatarBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.my_avatar, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MyAvatarBinding bind(View rootView) {
        int id = R.id.my_ava_options_list;
        ListView myAvaOptionsList = (ListView) ViewBindings.findChildViewById(rootView, R.id.my_ava_options_list);
        if (myAvaOptionsList != null) {
            id = R.id.my_avatar_card_view;
            CardView myAvatarCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.my_avatar_card_view);
            if (myAvatarCardView != null) {
                id = R.id.my_avatar_name;
                TextView myAvatarName = (TextView) ViewBindings.findChildViewById(rootView, R.id.my_avatar_name);
                if (myAvatarName != null) {
                    id = R.id.my_avatar_pic;
                    ChatterPicView myAvatarPic = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.my_avatar_pic);
                    if (myAvatarPic != null) {
                        return new MyAvatarBinding((LinearLayout) rootView, myAvaOptionsList, myAvatarCardView, myAvatarName, myAvatarPic);
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
