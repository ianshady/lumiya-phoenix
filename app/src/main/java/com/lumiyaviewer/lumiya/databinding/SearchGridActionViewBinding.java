package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class SearchGridActionViewBinding implements ViewBinding {
    private final LinearLayout rootView;
    public final EditText searchPeopleText;
    public final Spinner searchTypeSpinner;

    private SearchGridActionViewBinding(LinearLayout rootView, EditText searchPeopleText, Spinner searchTypeSpinner) {
        this.rootView = rootView;
        this.searchPeopleText = searchPeopleText;
        this.searchTypeSpinner = searchTypeSpinner;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static SearchGridActionViewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SearchGridActionViewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.search_grid_action_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SearchGridActionViewBinding bind(View rootView) {
        int id = R.id.search_people_text;
        EditText searchPeopleText = (EditText) ViewBindings.findChildViewById(rootView, R.id.search_people_text);
        if (searchPeopleText != null) {
            id = R.id.search_type_spinner;
            Spinner searchTypeSpinner = (Spinner) ViewBindings.findChildViewById(rootView, R.id.search_type_spinner);
            if (searchTypeSpinner != null) {
                return new SearchGridActionViewBinding((LinearLayout) rootView, searchPeopleText, searchTypeSpinner);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
