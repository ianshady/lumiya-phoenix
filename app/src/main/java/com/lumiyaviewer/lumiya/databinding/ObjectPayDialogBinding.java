package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ObjectPayDialogBinding implements ViewBinding {
    public final LinearLayout objectNormalPayLayout;
    public final TextView objectOtherAmount;
    public final EditText objectPayAmount;
    public final Button objectPayButton;
    public final Button objectPayButton1;
    public final Button objectPayButton2;
    public final Button objectPayButton3;
    public final Button objectPayButton4;
    public final Button objectPayCancel;
    public final LinearLayout objectQuickPayLayout;
    private final RelativeLayout rootView;

    private ObjectPayDialogBinding(RelativeLayout rootView, LinearLayout objectNormalPayLayout, TextView objectOtherAmount, EditText objectPayAmount, Button objectPayButton, Button objectPayButton1, Button objectPayButton2, Button objectPayButton3, Button objectPayButton4, Button objectPayCancel, LinearLayout objectQuickPayLayout) {
        this.rootView = rootView;
        this.objectNormalPayLayout = objectNormalPayLayout;
        this.objectOtherAmount = objectOtherAmount;
        this.objectPayAmount = objectPayAmount;
        this.objectPayButton = objectPayButton;
        this.objectPayButton1 = objectPayButton1;
        this.objectPayButton2 = objectPayButton2;
        this.objectPayButton3 = objectPayButton3;
        this.objectPayButton4 = objectPayButton4;
        this.objectPayCancel = objectPayCancel;
        this.objectQuickPayLayout = objectQuickPayLayout;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static ObjectPayDialogBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ObjectPayDialogBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.object_pay_dialog, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ObjectPayDialogBinding bind(View rootView) {
        int id = R.id.object_normal_pay_layout;
        LinearLayout objectNormalPayLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.object_normal_pay_layout);
        if (objectNormalPayLayout != null) {
            id = R.id.object_other_amount;
            TextView objectOtherAmount = (TextView) ViewBindings.findChildViewById(rootView, R.id.object_other_amount);
            if (objectOtherAmount != null) {
                id = R.id.object_pay_amount;
                EditText objectPayAmount = (EditText) ViewBindings.findChildViewById(rootView, R.id.object_pay_amount);
                if (objectPayAmount != null) {
                    id = R.id.object_pay_button;
                    Button objectPayButton = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button);
                    if (objectPayButton != null) {
                        id = R.id.object_pay_button1;
                        Button objectPayButton1 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button1);
                        if (objectPayButton1 != null) {
                            id = R.id.object_pay_button2;
                            Button objectPayButton2 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button2);
                            if (objectPayButton2 != null) {
                                id = R.id.object_pay_button3;
                                Button objectPayButton3 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button3);
                                if (objectPayButton3 != null) {
                                    id = R.id.object_pay_button4;
                                    Button objectPayButton4 = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_button4);
                                    if (objectPayButton4 != null) {
                                        id = R.id.object_pay_cancel;
                                        Button objectPayCancel = (Button) ViewBindings.findChildViewById(rootView, R.id.object_pay_cancel);
                                        if (objectPayCancel != null) {
                                            id = R.id.object_quick_pay_layout;
                                            LinearLayout objectQuickPayLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.object_quick_pay_layout);
                                            if (objectQuickPayLayout != null) {
                                                return new ObjectPayDialogBinding((RelativeLayout) rootView, objectNormalPayLayout, objectOtherAmount, objectPayAmount, objectPayButton, objectPayButton1, objectPayButton2, objectPayButton3, objectPayButton4, objectPayCancel, objectQuickPayLayout);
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
