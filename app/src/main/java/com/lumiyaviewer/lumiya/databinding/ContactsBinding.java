package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ContactsBinding implements ViewBinding {
    public final ViewPager contactListPager;
    public final TabLayout contactListTabs;
    private final LinearLayout rootView;

    private ContactsBinding(LinearLayout rootView, ViewPager contactListPager, TabLayout contactListTabs) {
        this.rootView = rootView;
        this.contactListPager = contactListPager;
        this.contactListTabs = contactListTabs;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ContactsBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ContactsBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.contacts, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ContactsBinding bind(View rootView) {
        int id = R.id.contact_list_pager;
        ViewPager contactListPager = (ViewPager) ViewBindings.findChildViewById(rootView, R.id.contact_list_pager);
        if (contactListPager != null) {
            id = R.id.contact_list_tabs;
            TabLayout contactListTabs = (TabLayout) ViewBindings.findChildViewById(rootView, R.id.contact_list_tabs);
            if (contactListTabs != null) {
                return new ContactsBinding((LinearLayout) rootView, contactListPager, contactListTabs);
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
