package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class NotecardEditBinding implements ViewBinding {
    public final Button notecardDiscardButton;
    public final Button notecardEditButton;
    public final EditText notecardEditContents;
    public final TextView notecardEditContentsLabel;
    public final TextView notecardEditDescLabel;
    public final EditText notecardEditDescription;
    public final EditText notecardEditTitle;
    public final TextView notecardEditTitleLabel;
    public final Button notecardErrorDiscard;
    public final LinearLayout notecardErrorLayout;
    public final TextView notecardErrorMessage;
    public final ProgressBar notecardProgressIndicator;
    public final TextView notecardProgressText;
    public final Button notecardSaveButton;
    private final LinearLayout rootView;

    private NotecardEditBinding(LinearLayout rootView, Button notecardDiscardButton, Button notecardEditButton, EditText notecardEditContents, TextView notecardEditContentsLabel, TextView notecardEditDescLabel, EditText notecardEditDescription, EditText notecardEditTitle, TextView notecardEditTitleLabel, Button notecardErrorDiscard, LinearLayout notecardErrorLayout, TextView notecardErrorMessage, ProgressBar notecardProgressIndicator, TextView notecardProgressText, Button notecardSaveButton) {
        this.rootView = rootView;
        this.notecardDiscardButton = notecardDiscardButton;
        this.notecardEditButton = notecardEditButton;
        this.notecardEditContents = notecardEditContents;
        this.notecardEditContentsLabel = notecardEditContentsLabel;
        this.notecardEditDescLabel = notecardEditDescLabel;
        this.notecardEditDescription = notecardEditDescription;
        this.notecardEditTitle = notecardEditTitle;
        this.notecardEditTitleLabel = notecardEditTitleLabel;
        this.notecardErrorDiscard = notecardErrorDiscard;
        this.notecardErrorLayout = notecardErrorLayout;
        this.notecardErrorMessage = notecardErrorMessage;
        this.notecardProgressIndicator = notecardProgressIndicator;
        this.notecardProgressText = notecardProgressText;
        this.notecardSaveButton = notecardSaveButton;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static NotecardEditBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static NotecardEditBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.notecard_edit, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static NotecardEditBinding bind(View rootView) {
        int id = R.id.notecardDiscardButton;
        Button notecardDiscardButton = (Button) ViewBindings.findChildViewById(rootView, R.id.notecardDiscardButton);
        if (notecardDiscardButton != null) {
            id = R.id.notecardEditButton;
            Button notecardEditButton = (Button) ViewBindings.findChildViewById(rootView, R.id.notecardEditButton);
            if (notecardEditButton != null) {
                id = R.id.notecardEditContents;
                EditText notecardEditContents = (EditText) ViewBindings.findChildViewById(rootView, R.id.notecardEditContents);
                if (notecardEditContents != null) {
                    id = R.id.notecard_edit_contents_label;
                    TextView notecardEditContentsLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.notecard_edit_contents_label);
                    if (notecardEditContentsLabel != null) {
                        id = R.id.notecard_edit_desc_label;
                        TextView notecardEditDescLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.notecard_edit_desc_label);
                        if (notecardEditDescLabel != null) {
                            id = R.id.notecardEditDescription;
                            EditText notecardEditDescription = (EditText) ViewBindings.findChildViewById(rootView, R.id.notecardEditDescription);
                            if (notecardEditDescription != null) {
                                id = R.id.notecardEditTitle;
                                EditText notecardEditTitle = (EditText) ViewBindings.findChildViewById(rootView, R.id.notecardEditTitle);
                                if (notecardEditTitle != null) {
                                    id = R.id.notecard_edit_title_label;
                                    TextView notecardEditTitleLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.notecard_edit_title_label);
                                    if (notecardEditTitleLabel != null) {
                                        id = R.id.notecardErrorDiscard;
                                        Button notecardErrorDiscard = (Button) ViewBindings.findChildViewById(rootView, R.id.notecardErrorDiscard);
                                        if (notecardErrorDiscard != null) {
                                            id = R.id.notecard_error_layout;
                                            LinearLayout notecardErrorLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.notecard_error_layout);
                                            if (notecardErrorLayout != null) {
                                                id = R.id.notecardErrorMessage;
                                                TextView notecardErrorMessage = (TextView) ViewBindings.findChildViewById(rootView, R.id.notecardErrorMessage);
                                                if (notecardErrorMessage != null) {
                                                    id = R.id.notecardProgressIndicator;
                                                    ProgressBar notecardProgressIndicator = (ProgressBar) ViewBindings.findChildViewById(rootView, R.id.notecardProgressIndicator);
                                                    if (notecardProgressIndicator != null) {
                                                        id = R.id.notecardProgressText;
                                                        TextView notecardProgressText = (TextView) ViewBindings.findChildViewById(rootView, R.id.notecardProgressText);
                                                        if (notecardProgressText != null) {
                                                            id = R.id.notecardSaveButton;
                                                            Button notecardSaveButton = (Button) ViewBindings.findChildViewById(rootView, R.id.notecardSaveButton);
                                                            if (notecardSaveButton != null) {
                                                                return new NotecardEditBinding((LinearLayout) rootView, notecardDiscardButton, notecardEditButton, notecardEditContents, notecardEditContentsLabel, notecardEditDescLabel, notecardEditDescription, notecardEditTitle, notecardEditTitleLabel, notecardErrorDiscard, notecardErrorLayout, notecardErrorMessage, notecardProgressIndicator, notecardProgressText, notecardSaveButton);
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
