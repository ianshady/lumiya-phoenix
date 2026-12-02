package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class LoginBinding implements ViewBinding {
    public final Button buttonLogin;
    public final EditText editPassword;
    public final EditText editUserName;
    public final LinearLayout linearLayout1;
    public final LinearLayout linearLayout2;
    public final TextView loginGridLabel;
    public final TextView loginPasswordLabel;
    public final LinearLayout loginRootView;
    public final View loginSpacer;
    public final TextView loginUserNameLabel;
    private final FrameLayout rootView;
    public final CheckBox savePassword;
    public final Spinner spinnerGrid;
    public final TextView textView3;
    public final TextView whatsnewText;

    private LoginBinding(FrameLayout rootView, Button buttonLogin, EditText editPassword, EditText editUserName, LinearLayout linearLayout1, LinearLayout linearLayout2, TextView loginGridLabel, TextView loginPasswordLabel, LinearLayout loginRootView, View loginSpacer, TextView loginUserNameLabel, CheckBox savePassword, Spinner spinnerGrid, TextView textView3, TextView whatsnewText) {
        this.rootView = rootView;
        this.buttonLogin = buttonLogin;
        this.editPassword = editPassword;
        this.editUserName = editUserName;
        this.linearLayout1 = linearLayout1;
        this.linearLayout2 = linearLayout2;
        this.loginGridLabel = loginGridLabel;
        this.loginPasswordLabel = loginPasswordLabel;
        this.loginRootView = loginRootView;
        this.loginSpacer = loginSpacer;
        this.loginUserNameLabel = loginUserNameLabel;
        this.savePassword = savePassword;
        this.spinnerGrid = spinnerGrid;
        this.textView3 = textView3;
        this.whatsnewText = whatsnewText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static LoginBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static LoginBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.login, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static LoginBinding bind(View rootView) {
        int id = R.id.buttonLogin;
        Button buttonLogin = (Button) ViewBindings.findChildViewById(rootView, R.id.buttonLogin);
        if (buttonLogin != null) {
            id = R.id.editPassword;
            EditText editPassword = (EditText) ViewBindings.findChildViewById(rootView, R.id.editPassword);
            if (editPassword != null) {
                id = R.id.editUserName;
                EditText editUserName = (EditText) ViewBindings.findChildViewById(rootView, R.id.editUserName);
                if (editUserName != null) {
                    LinearLayout linearLayout1 = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.linearLayout1);
                    LinearLayout linearLayout2 = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.linearLayout2);
                    TextView loginGridLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.loginGridLabel);
                    id = R.id.loginPasswordLabel;
                    TextView loginPasswordLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.loginPasswordLabel);
                    if (loginPasswordLabel != null) {
                        id = R.id.login_root_view;
                        LinearLayout loginRootView = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.login_root_view);
                        if (loginRootView != null) {
                            id = R.id.login_spacer;
                            View loginSpacer = ViewBindings.findChildViewById(rootView, R.id.login_spacer);
                            if (loginSpacer != null) {
                                id = R.id.loginUserNameLabel;
                                TextView loginUserNameLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.loginUserNameLabel);
                                if (loginUserNameLabel != null) {
                                    id = R.id.savePassword;
                                    CheckBox savePassword = (CheckBox) ViewBindings.findChildViewById(rootView, R.id.savePassword);
                                    if (savePassword != null) {
                                        id = R.id.spinnerGrid;
                                        Spinner spinnerGrid = (Spinner) ViewBindings.findChildViewById(rootView, R.id.spinnerGrid);
                                        if (spinnerGrid != null) {
                                            id = R.id.textView3;
                                            TextView textView3 = (TextView) ViewBindings.findChildViewById(rootView, R.id.textView3);
                                            if (textView3 != null) {
                                                id = R.id.whatsnewText;
                                                TextView whatsnewText = (TextView) ViewBindings.findChildViewById(rootView, R.id.whatsnewText);
                                                if (whatsnewText != null) {
                                                    return new LoginBinding((FrameLayout) rootView, buttonLogin, editPassword, editUserName, linearLayout1, linearLayout2, loginGridLabel, loginPasswordLabel, loginRootView, loginSpacer, loginUserNameLabel, savePassword, spinnerGrid, textView3, whatsnewText);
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
