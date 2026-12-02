package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class LumiyaTopBinding implements ViewBinding {
    public final LinearLayout lumiaLogoLayout;
    public final LinearLayout lumiyaTopText;
    private final LinearLayout rootView;
    public final ImageView secondLifeLogo;
    public final TextView textView1;
    public final TextView textView2;
    public final TextView whatsnewText;

    private LumiyaTopBinding(LinearLayout rootView, LinearLayout lumiaLogoLayout, LinearLayout lumiyaTopText, ImageView secondLifeLogo, TextView textView1, TextView textView2, TextView whatsnewText) {
        this.rootView = rootView;
        this.lumiaLogoLayout = lumiaLogoLayout;
        this.lumiyaTopText = lumiyaTopText;
        this.secondLifeLogo = secondLifeLogo;
        this.textView1 = textView1;
        this.textView2 = textView2;
        this.whatsnewText = whatsnewText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static LumiyaTopBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static LumiyaTopBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.lumiya_top, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static LumiyaTopBinding bind(View rootView) {
        LinearLayout lumiaLogoLayout = (LinearLayout) rootView;
        int id = R.id.lumiya_top_text;
        LinearLayout lumiyaTopText = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.lumiya_top_text);
        if (lumiyaTopText != null) {
            id = R.id.secondLifeLogo;
            ImageView secondLifeLogo = (ImageView) ViewBindings.findChildViewById(rootView, R.id.secondLifeLogo);
            if (secondLifeLogo != null) {
                id = R.id.textView1;
                TextView textView1 = (TextView) ViewBindings.findChildViewById(rootView, R.id.textView1);
                if (textView1 != null) {
                    id = R.id.textView2;
                    TextView textView2 = (TextView) ViewBindings.findChildViewById(rootView, R.id.textView2);
                    if (textView2 != null) {
                        TextView whatsnewText = (TextView) ViewBindings.findChildViewById(rootView, R.id.whatsnewText);
                        if (whatsnewText == null) {
                            id = R.id.whatsnewText;
                        } else {
                            return new LumiyaTopBinding((LinearLayout) rootView, lumiaLogoLayout, lumiyaTopText, secondLifeLogo, textView1, textView2, whatsnewText);
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
