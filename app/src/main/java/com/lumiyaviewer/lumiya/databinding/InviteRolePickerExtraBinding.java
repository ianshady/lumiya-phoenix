package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;
import androidx.cardview.widget.CardView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class InviteRolePickerExtraBinding implements ViewBinding {
    public final Spinner rolePickerSpinner;
    private final CardView rootView;

    private InviteRolePickerExtraBinding(CardView rootView, Spinner rolePickerSpinner) {
        this.rootView = rootView;
        this.rolePickerSpinner = rolePickerSpinner;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static InviteRolePickerExtraBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static InviteRolePickerExtraBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.invite_role_picker_extra, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static InviteRolePickerExtraBinding bind(View rootView) {
        Spinner rolePickerSpinner = (Spinner) ViewBindings.findChildViewById(rootView, R.id.role_picker_spinner);
        if (rolePickerSpinner == null) {
            String missingId = rootView.getResources().getResourceName(R.id.role_picker_spinner);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new InviteRolePickerExtraBinding((CardView) rootView, rolePickerSpinner);
    }
}
