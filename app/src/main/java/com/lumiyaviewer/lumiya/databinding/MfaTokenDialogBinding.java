package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class MfaTokenDialogBinding implements ViewBinding {
    public final TextView mfaTokenMessage;
    public final EditText mfaTokenText;
    private final LinearLayout rootView;

    private MfaTokenDialogBinding(LinearLayout rootView, TextView mfaTokenMessage, EditText mfaTokenText) {
        this.rootView = rootView;
        this.mfaTokenMessage = mfaTokenMessage;
        this.mfaTokenText = mfaTokenText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static MfaTokenDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static MfaTokenDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.mfa_token_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static MfaTokenDialogBinding bind(View rootView) {
        int id = R.id.mfaTokenMessage;
        TextView mfaTokenMessage = (TextView) ViewBindings.findChildViewById(rootView, R.id.mfaTokenMessage);
        if (mfaTokenMessage != null) {
            id = R.id.mfaTokenText;
            EditText mfaTokenText = (EditText) ViewBindings.findChildViewById(rootView, R.id.mfaTokenText);
            if (mfaTokenText != null) {
                return new MfaTokenDialogBinding((LinearLayout) rootView, mfaTokenMessage, mfaTokenText);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
