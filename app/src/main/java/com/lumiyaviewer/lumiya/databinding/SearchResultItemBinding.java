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
public final class SearchResultItemBinding implements ViewBinding {
    public final TextView resultItemName;
    public final TextView resultMemberCount;
    private final LinearLayout rootView;
    public final ChatterPicView userPicView;

    private SearchResultItemBinding(LinearLayout rootView, TextView resultItemName, TextView resultMemberCount, ChatterPicView userPicView) {
        this.rootView = rootView;
        this.resultItemName = resultItemName;
        this.resultMemberCount = resultMemberCount;
        this.userPicView = userPicView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static SearchResultItemBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SearchResultItemBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.search_result_item, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SearchResultItemBinding bind(View rootView) {
        int id = R.id.result_item_name;
        TextView resultItemName = (TextView) ViewBindings.findChildViewById(rootView, R.id.result_item_name);
        if (resultItemName != null) {
            id = R.id.result_member_count;
            TextView resultMemberCount = (TextView) ViewBindings.findChildViewById(rootView, R.id.result_member_count);
            if (resultMemberCount != null) {
                id = R.id.userPicView;
                ChatterPicView userPicView = (ChatterPicView) ViewBindings.findChildViewById(rootView, R.id.userPicView);
                if (userPicView != null) {
                    return new SearchResultItemBinding((LinearLayout) rootView, resultItemName, resultMemberCount, userPicView);
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
