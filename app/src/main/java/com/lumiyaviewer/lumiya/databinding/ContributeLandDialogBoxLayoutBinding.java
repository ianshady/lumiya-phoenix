package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ContributeLandDialogBoxLayoutBinding implements ViewBinding {
    public final EditText landContributionValue;
    private final EditText rootView;

    private ContributeLandDialogBoxLayoutBinding(EditText rootView, EditText landContributionValue) {
        this.rootView = rootView;
        this.landContributionValue = landContributionValue;
    }

    @Override // androidx.viewbinding.ViewBinding
    public EditText getRoot() {
        return this.rootView;
    }

    public static ContributeLandDialogBoxLayoutBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ContributeLandDialogBoxLayoutBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.contribute_land_dialog_box_layout, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ContributeLandDialogBoxLayoutBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        EditText landContributionValue = (EditText) rootView;
        return new ContributeLandDialogBoxLayoutBinding((EditText) rootView, landContributionValue);
    }
}
