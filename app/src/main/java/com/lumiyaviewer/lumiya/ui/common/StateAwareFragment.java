package com.lumiyaviewer.lumiya.ui.common;

import androidx.fragment.app.Fragment;
import kotlin.Metadata;

/* JADX INFO: compiled from: StateAwareFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0006\u001a\u00020\u0004J\u0006\u0010\u0007\u001a\u00020\u0004J\b\u0010\b\u001a\u00020\tH\u0016J\b\u0010\n\u001a\u00020\tH\u0016J\b\u0010\u000b\u001a\u00020\tH\u0016J\b\u0010\f\u001a\u00020\tH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/StateAwareFragment;", "Landroidx/fragment/app/Fragment;", "()V", "fragmentStarted", "", "fragmentVisible", "isFragmentStarted", "isFragmentVisible", "onPause", "", "onResume", "onStart", "onStop", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class StateAwareFragment extends Fragment {
    private boolean fragmentStarted;
    private boolean fragmentVisible;

    /* JADX INFO: renamed from: isFragmentStarted, reason: from getter */
    public final boolean getFragmentStarted() {
        return this.fragmentStarted;
    }

    /* JADX INFO: renamed from: isFragmentVisible, reason: from getter */
    public final boolean getFragmentVisible() {
        return this.fragmentVisible;
    }

    @Override // androidx.fragment.app.Fragment
    public void onPause() {
        this.fragmentVisible = false;
        super.onPause();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        this.fragmentVisible = true;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        this.fragmentStarted = true;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        this.fragmentStarted = false;
        super.onStop();
    }
}
