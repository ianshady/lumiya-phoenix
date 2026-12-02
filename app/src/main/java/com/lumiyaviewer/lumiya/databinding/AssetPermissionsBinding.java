package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class AssetPermissionsBinding implements ViewBinding {
    public final CheckBox assetPermissionCbEveryoneCopy;
    public final CheckBox assetPermissionCbEveryoneModify;
    public final CheckBox assetPermissionCbEveryoneTransfer;
    public final CheckBox assetPermissionCbGroupCopy;
    public final CheckBox assetPermissionCbGroupModify;
    public final CheckBox assetPermissionCbGroupTransfer;
    public final CheckBox assetPermissionCbNextOwnerCopy;
    public final CheckBox assetPermissionCbNextOwnerModify;
    public final CheckBox assetPermissionCbNextOwnerTransfer;
    public final CheckBox assetPermissionCbOwnerCopy;
    public final CheckBox assetPermissionCbOwnerModify;
    public final CheckBox assetPermissionCbOwnerTransfer;
    public final Button cancelButton;
    public final Button okButton;
    private final LinearLayout rootView;

    private AssetPermissionsBinding(LinearLayout rootView, CheckBox assetPermissionCbEveryoneCopy, CheckBox assetPermissionCbEveryoneModify, CheckBox assetPermissionCbEveryoneTransfer, CheckBox assetPermissionCbGroupCopy, CheckBox assetPermissionCbGroupModify, CheckBox assetPermissionCbGroupTransfer, CheckBox assetPermissionCbNextOwnerCopy, CheckBox assetPermissionCbNextOwnerModify, CheckBox assetPermissionCbNextOwnerTransfer, CheckBox assetPermissionCbOwnerCopy, CheckBox assetPermissionCbOwnerModify, CheckBox assetPermissionCbOwnerTransfer, Button cancelButton, Button okButton) {
        this.rootView = rootView;
        this.assetPermissionCbEveryoneCopy = assetPermissionCbEveryoneCopy;
        this.assetPermissionCbEveryoneModify = assetPermissionCbEveryoneModify;
        this.assetPermissionCbEveryoneTransfer = assetPermissionCbEveryoneTransfer;
        this.assetPermissionCbGroupCopy = assetPermissionCbGroupCopy;
        this.assetPermissionCbGroupModify = assetPermissionCbGroupModify;
        this.assetPermissionCbGroupTransfer = assetPermissionCbGroupTransfer;
        this.assetPermissionCbNextOwnerCopy = assetPermissionCbNextOwnerCopy;
        this.assetPermissionCbNextOwnerModify = assetPermissionCbNextOwnerModify;
        this.assetPermissionCbNextOwnerTransfer = assetPermissionCbNextOwnerTransfer;
        this.assetPermissionCbOwnerCopy = assetPermissionCbOwnerCopy;
        this.assetPermissionCbOwnerModify = assetPermissionCbOwnerModify;
        this.assetPermissionCbOwnerTransfer = assetPermissionCbOwnerTransfer;
        this.cancelButton = cancelButton;
        this.okButton = okButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static AssetPermissionsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static AssetPermissionsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.asset_permissions, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static AssetPermissionsBinding bind(View rootView) {
        int id = R.id.asset_permission_cb_everyone_copy;
        CheckBox assetPermissionCbEveryoneCopy = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_everyone_copy);
        if (assetPermissionCbEveryoneCopy != null) {
            id = R.id.asset_permission_cb_everyone_modify;
            CheckBox assetPermissionCbEveryoneModify = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_everyone_modify);
            if (assetPermissionCbEveryoneModify != null) {
                id = R.id.asset_permission_cb_everyone_transfer;
                CheckBox assetPermissionCbEveryoneTransfer = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_everyone_transfer);
                if (assetPermissionCbEveryoneTransfer != null) {
                    id = R.id.asset_permission_cb_group_copy;
                    CheckBox assetPermissionCbGroupCopy = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_group_copy);
                    if (assetPermissionCbGroupCopy != null) {
                        id = R.id.asset_permission_cb_group_modify;
                        CheckBox assetPermissionCbGroupModify = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_group_modify);
                        if (assetPermissionCbGroupModify != null) {
                            id = R.id.asset_permission_cb_group_transfer;
                            CheckBox assetPermissionCbGroupTransfer = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_group_transfer);
                            if (assetPermissionCbGroupTransfer != null) {
                                id = R.id.asset_permission_cb_next_owner_copy;
                                CheckBox assetPermissionCbNextOwnerCopy = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_next_owner_copy);
                                if (assetPermissionCbNextOwnerCopy != null) {
                                    id = R.id.asset_permission_cb_next_owner_modify;
                                    CheckBox assetPermissionCbNextOwnerModify = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_next_owner_modify);
                                    if (assetPermissionCbNextOwnerModify != null) {
                                        id = R.id.asset_permission_cb_next_owner_transfer;
                                        CheckBox assetPermissionCbNextOwnerTransfer = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_next_owner_transfer);
                                        if (assetPermissionCbNextOwnerTransfer != null) {
                                            id = R.id.asset_permission_cb_owner_copy;
                                            CheckBox assetPermissionCbOwnerCopy = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_owner_copy);
                                            if (assetPermissionCbOwnerCopy != null) {
                                                id = R.id.asset_permission_cb_owner_modify;
                                                CheckBox assetPermissionCbOwnerModify = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_owner_modify);
                                                if (assetPermissionCbOwnerModify != null) {
                                                    id = R.id.asset_permission_cb_owner_transfer;
                                                    CheckBox assetPermissionCbOwnerTransfer = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.asset_permission_cb_owner_transfer);
                                                    if (assetPermissionCbOwnerTransfer != null) {
                                                        id = R.id.cancelButton;
                                                        Button cancelButton = (Button) ViewBindings.findChildViewById(rootView, R.id.cancelButton);
                                                        if (cancelButton != null) {
                                                            id = R.id.okButton;
                                                            Button okButton = (Button) ViewBindings.findChildViewById(rootView, R.id.okButton);
                                                            if (okButton != null) {
                                                                return new AssetPermissionsBinding((LinearLayout) rootView, assetPermissionCbEveryoneCopy, assetPermissionCbEveryoneModify, assetPermissionCbEveryoneTransfer, assetPermissionCbGroupCopy, assetPermissionCbGroupModify, assetPermissionCbGroupTransfer, assetPermissionCbNextOwnerCopy, assetPermissionCbNextOwnerModify, assetPermissionCbNextOwnerTransfer, assetPermissionCbOwnerCopy, assetPermissionCbOwnerModify, assetPermissionCbOwnerTransfer, cancelButton, okButton);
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
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
