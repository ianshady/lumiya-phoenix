package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class UserTextFieldEditBinding implements ViewBinding {
    public final EditText fieldEditText;
    private final LinearLayout rootView;

    private UserTextFieldEditBinding(LinearLayout rootView, EditText fieldEditText) {
        this.rootView = rootView;
        this.fieldEditText = fieldEditText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static UserTextFieldEditBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static UserTextFieldEditBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.user_text_field_edit, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static UserTextFieldEditBinding bind(View rootView) {
        EditText fieldEditText = (EditText) ViewBindings.findChildViewById(rootView, R.id.field_edit_text);
        if (fieldEditText == null) {
            String missingId = rootView.getResources().getResourceName(R.id.field_edit_text);
            throw new NullPointerException("Missing required view with ID: ".concat(missingId));
        }
        return new UserTextFieldEditBinding((LinearLayout) rootView, fieldEditText);
    }
}
