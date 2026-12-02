package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class SearchActionViewBinding implements ViewBinding {
    private final EditText rootView;
    public final EditText searchPeopleText;

    private SearchActionViewBinding(EditText rootView, EditText searchPeopleText) {
        this.rootView = rootView;
        this.searchPeopleText = searchPeopleText;
    }

    @Override // androidx.viewbinding.ViewBinding
    public EditText getRoot() {
        return this.rootView;
    }

    public static SearchActionViewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SearchActionViewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.search_action_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SearchActionViewBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        EditText searchPeopleText = (EditText) rootView;
        return new SearchActionViewBinding((EditText) rootView, searchPeopleText);
    }
}
