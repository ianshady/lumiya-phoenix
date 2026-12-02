package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;

/* JADX INFO: loaded from: classes19.dex */
public final class SearchFragmentBinding implements ViewBinding {
    public final LoadingLayout loadingLayout;
    public final RadioButton radioGroups;
    public final RadioButton radioPeople;
    public final RadioButton radioPlaces;
    public final RadioGroup radiogroupSearchType;
    private final LinearLayout rootView;
    public final RecyclerView searchResultsList;
    public final EditText searchString;
    public final ImageButton startSearchButton;
    public final CardView userMainCardView;

    private SearchFragmentBinding(LinearLayout rootView, LoadingLayout loadingLayout, RadioButton radioGroups, RadioButton radioPeople, RadioButton radioPlaces, RadioGroup radiogroupSearchType, RecyclerView searchResultsList, EditText searchString, ImageButton startSearchButton, CardView userMainCardView) {
        this.rootView = rootView;
        this.loadingLayout = loadingLayout;
        this.radioGroups = radioGroups;
        this.radioPeople = radioPeople;
        this.radioPlaces = radioPlaces;
        this.radiogroupSearchType = radiogroupSearchType;
        this.searchResultsList = searchResultsList;
        this.searchString = searchString;
        this.startSearchButton = startSearchButton;
        this.userMainCardView = userMainCardView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static SearchFragmentBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static SearchFragmentBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.search_fragment, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static SearchFragmentBinding bind(View rootView) {
        int id = R.id.loading_layout;
        LoadingLayout loadingLayout = (LoadingLayout) ViewBindings.findChildViewById(rootView, R.id.loading_layout);
        if (loadingLayout != null) {
            id = R.id.radio_groups;
            RadioButton radioGroups = (RadioButton) ViewBindings.findChildViewById(rootView, R.id.radio_groups);
            if (radioGroups != null) {
                id = R.id.radio_people;
                RadioButton radioPeople = (RadioButton) ViewBindings.findChildViewById(rootView, R.id.radio_people);
                if (radioPeople != null) {
                    id = R.id.radio_places;
                    RadioButton radioPlaces = (RadioButton) ViewBindings.findChildViewById(rootView, R.id.radio_places);
                    if (radioPlaces != null) {
                        id = R.id.radiogroup_search_type;
                        RadioGroup radiogroupSearchType = (RadioGroup) ViewBindings.findChildViewById(rootView, R.id.radiogroup_search_type);
                        if (radiogroupSearchType != null) {
                            id = R.id.search_results_list;
                            RecyclerView searchResultsList = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.search_results_list);
                            if (searchResultsList != null) {
                                id = R.id.search_string;
                                EditText searchString = (EditText) ViewBindings.findChildViewById(rootView, R.id.search_string);
                                if (searchString != null) {
                                    id = R.id.start_search_button;
                                    ImageButton startSearchButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.start_search_button);
                                    if (startSearchButton != null) {
                                        id = R.id.user_main_card_view;
                                        CardView userMainCardView = (CardView) ViewBindings.findChildViewById(rootView, R.id.user_main_card_view);
                                        if (userMainCardView != null) {
                                            return new SearchFragmentBinding((LinearLayout) rootView, loadingLayout, radioGroups, radioPeople, radioPlaces, radiogroupSearchType, searchResultsList, searchString, startSearchButton, userMainCardView);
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
