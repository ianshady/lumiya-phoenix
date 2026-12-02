package com.lumiyaviewer.lumiya.ui.common;

import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.Debug;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FragmentWithTitle.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00142\u00020\u00012\u00020\u0002:\u0001\u0014B\u0005¢\u0006\u0002\u0010\u0003J\n\u0010\u0007\u001a\u0004\u0018\u00010\u0005H\u0016J\n\u0010\b\u001a\u0004\u0018\u00010\u0005H\u0016J\u0012\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0016J\b\u0010\r\u001a\u00020\nH\u0016J\u0010\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\u0012\u001a\u00020\nH\u0016J\u001c\u0010\u0013\u001a\u00020\n2\b\u0010\u0006\u001a\u0004\u0018\u00010\u00052\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/StateAwareFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentHasTitle;", "()V", "fragmentSubTitle", "", "fragmentTitle", "getSubTitle", "getTitle", "onCreate", "", "bundle", "Landroid/os/Bundle;", "onDetach", "onHiddenChanged", "z", "", "onSaveInstanceState", "onStart", "setTitle", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class FragmentWithTitle extends StateAwareFragment implements FragmentHasTitle {
    private static final String FRAGMENT_SUBTITLE_TAG = "FragmentWithTitle:fragmentSubTitle";
    private static final String FRAGMENT_TITLE_TAG = "FragmentWithTitle:fragmentTitle";
    private String fragmentSubTitle;
    private String fragmentTitle;

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle
    /* JADX INFO: renamed from: getSubTitle, reason: from getter */
    public String getSubTitle() {
        return this.fragmentSubTitle;
    }

    /* JADX INFO: renamed from: getTitle, reason: from getter */
    public String getTitle() {
        return this.fragmentTitle;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (bundle != null) {
            this.fragmentTitle = bundle.getString(FRAGMENT_TITLE_TAG);
            this.fragmentSubTitle = bundle.getString(FRAGMENT_SUBTITLE_TAG);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        super.onHiddenChanged(z);
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        super.onSaveInstanceState(bundle);
        bundle.putString(FRAGMENT_TITLE_TAG, this.fragmentTitle);
        bundle.putString(FRAGMENT_SUBTITLE_TAG, this.fragmentSubTitle);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
    }

    public void setTitle(String fragmentTitle, String fragmentSubTitle) {
        this.fragmentTitle = fragmentTitle;
        this.fragmentSubTitle = fragmentSubTitle;
        FragmentActivity activity = getActivity();
        Debug.Printf("updateTitle: title '%s', subTitle '%s', activity %s, fragment %s", fragmentTitle, fragmentSubTitle, activity, this);
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
    }
}
