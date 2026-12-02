package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class GroupNoticeBinding implements ViewBinding {
    public final Button groupNoticeAttachmentButton;
    public final TextView groupNoticeAttachmentText;
    public final EditText groupNoticeEditText;
    public final Button groupNoticeSendButton;
    public final EditText groupNoticeSubject;
    public final TextView groupNoticeSubjectLabel;
    public final TextView groupNoticeTextLabel;
    private final LinearLayout rootView;

    private GroupNoticeBinding(LinearLayout rootView, Button groupNoticeAttachmentButton, TextView groupNoticeAttachmentText, EditText groupNoticeEditText, Button groupNoticeSendButton, EditText groupNoticeSubject, TextView groupNoticeSubjectLabel, TextView groupNoticeTextLabel) {
        this.rootView = rootView;
        this.groupNoticeAttachmentButton = groupNoticeAttachmentButton;
        this.groupNoticeAttachmentText = groupNoticeAttachmentText;
        this.groupNoticeEditText = groupNoticeEditText;
        this.groupNoticeSendButton = groupNoticeSendButton;
        this.groupNoticeSubject = groupNoticeSubject;
        this.groupNoticeSubjectLabel = groupNoticeSubjectLabel;
        this.groupNoticeTextLabel = groupNoticeTextLabel;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static GroupNoticeBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static GroupNoticeBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.group_notice, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static GroupNoticeBinding bind(View rootView) {
        int id = R.id.groupNoticeAttachmentButton;
        Button groupNoticeAttachmentButton = (Button) ViewBindings.findChildViewById(rootView, R.id.groupNoticeAttachmentButton);
        if (groupNoticeAttachmentButton != null) {
            id = R.id.groupNoticeAttachmentText;
            TextView groupNoticeAttachmentText = (TextView) ViewBindings.findChildViewById(rootView, R.id.groupNoticeAttachmentText);
            if (groupNoticeAttachmentText != null) {
                id = R.id.groupNoticeEditText;
                EditText groupNoticeEditText = (EditText) ViewBindings.findChildViewById(rootView, R.id.groupNoticeEditText);
                if (groupNoticeEditText != null) {
                    id = R.id.groupNoticeSendButton;
                    Button groupNoticeSendButton = (Button) ViewBindings.findChildViewById(rootView, R.id.groupNoticeSendButton);
                    if (groupNoticeSendButton != null) {
                        id = R.id.groupNoticeSubject;
                        EditText groupNoticeSubject = (EditText) ViewBindings.findChildViewById(rootView, R.id.groupNoticeSubject);
                        if (groupNoticeSubject != null) {
                            id = R.id.group_notice_subject_label;
                            TextView groupNoticeSubjectLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_notice_subject_label);
                            if (groupNoticeSubjectLabel != null) {
                                id = R.id.group_notice_text_label;
                                TextView groupNoticeTextLabel = (TextView) ViewBindings.findChildViewById(rootView, R.id.group_notice_text_label);
                                if (groupNoticeTextLabel != null) {
                                    return new GroupNoticeBinding((LinearLayout) rootView, groupNoticeAttachmentButton, groupNoticeAttachmentText, groupNoticeEditText, groupNoticeSendButton, groupNoticeSubject, groupNoticeSubjectLabel, groupNoticeTextLabel);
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
