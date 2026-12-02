package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.viewbinding.ViewBinding;
import com.lumiyaviewer.lumiya.phoenix.R;

/* JADX INFO: loaded from: classes19.dex */
public final class ContactsGroupBinding implements ViewBinding {
    public final ListView contactList;
    private final ListView rootView;

    private ContactsGroupBinding(ListView rootView, ListView contactList) {
        this.rootView = rootView;
        this.contactList = contactList;
    }

    @Override // androidx.viewbinding.ViewBinding
    public ListView getRoot() {
        return this.rootView;
    }

    public static ContactsGroupBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ContactsGroupBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.contacts_group, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ContactsGroupBinding bind(View rootView) {
        if (rootView == null) {
            throw new NullPointerException("rootView");
        }
        ListView contactList = (ListView) rootView;
        return new ContactsGroupBinding((ListView) rootView, contactList);
    }
}
