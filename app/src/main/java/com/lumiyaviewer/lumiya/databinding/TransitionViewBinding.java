package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class TransitionViewBinding implements ViewBinding {
    public final ImageButton backButton;
    public final View divider;
    private final RelativeLayout rootView;
    public final LinearLayout transitionBottomFrame;
    public final RelativeLayout transitionFrame;
    public final ImageView transitionIcon;
    public final TextView transitionQuestionText;
    public final TextView transitionSwitchAction;
    public final TextView transitionText;
    public final RelativeLayout transitionTopFrame;

    private TransitionViewBinding(RelativeLayout rootView, ImageButton backButton, View divider, LinearLayout transitionBottomFrame, RelativeLayout transitionFrame, ImageView transitionIcon, TextView transitionQuestionText, TextView transitionSwitchAction, TextView transitionText, RelativeLayout transitionTopFrame) {
        this.rootView = rootView;
        this.backButton = backButton;
        this.divider = divider;
        this.transitionBottomFrame = transitionBottomFrame;
        this.transitionFrame = transitionFrame;
        this.transitionIcon = transitionIcon;
        this.transitionQuestionText = transitionQuestionText;
        this.transitionSwitchAction = transitionSwitchAction;
        this.transitionText = transitionText;
        this.transitionTopFrame = transitionTopFrame;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static TransitionViewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static TransitionViewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.transition_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static TransitionViewBinding bind(View rootView) {
        int id = R.id.back_button;
        ImageButton backButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.back_button);
        if (backButton != null) {
            id = R.id.divider;
            View divider = ViewBindings.findChildViewById(rootView, R.id.divider);
            if (divider != null) {
                id = R.id.transition_bottom_frame;
                LinearLayout transitionBottomFrame = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.transition_bottom_frame);
                if (transitionBottomFrame != null) {
                    RelativeLayout transitionFrame = (RelativeLayout) rootView;
                    id = R.id.transition_icon;
                    ImageView transitionIcon = (ImageView) ViewBindings.findChildViewById(rootView, R.id.transition_icon);
                    if (transitionIcon != null) {
                        id = R.id.transition_question_text;
                        TextView transitionQuestionText = (TextView) ViewBindings.findChildViewById(rootView, R.id.transition_question_text);
                        if (transitionQuestionText != null) {
                            id = R.id.transition_switch_action;
                            TextView transitionSwitchAction = (TextView) ViewBindings.findChildViewById(rootView, R.id.transition_switch_action);
                            if (transitionSwitchAction != null) {
                                id = R.id.transition_text;
                                TextView transitionText = (TextView) ViewBindings.findChildViewById(rootView, R.id.transition_text);
                                if (transitionText != null) {
                                    id = R.id.transition_top_frame;
                                    RelativeLayout transitionTopFrame = (RelativeLayout) ViewBindings.findChildViewById(rootView, R.id.transition_top_frame);
                                    if (transitionTopFrame != null) {
                                        return new TransitionViewBinding((RelativeLayout) rootView, backButton, divider, transitionBottomFrame, transitionFrame, transitionIcon, transitionQuestionText, transitionSwitchAction, transitionText, transitionTopFrame);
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
