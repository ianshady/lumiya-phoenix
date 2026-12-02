package com.lumiyaviewer.lumiya.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SettingsActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000A\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000*\u0001\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0006\u001a\u00020\u0007H\u0014J\u001c\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\t2\b\u0010\u000b\u001a\u0004\u0018\u00010\tH\u0014J\b\u0010\f\u001a\u00020\rH\u0014J\u0018\u0010\u000e\u001a\u00020\r2\u000e\u0010\u000f\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00110\u0010H\u0014J\u0012\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\tH\u0014J\u001a\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\n\u001a\u0004\u0018\u00010\tH\u0014R\u0010\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0005¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/SettingsActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/MasterDetailsActivity;", "()V", "detailsFragmentFactory", "com/lumiyaviewer/lumiya/ui/settings/SettingsActivity$detailsFragmentFactory$1", "Lcom/lumiyaviewer/lumiya/ui/settings/SettingsActivity$detailsFragmentFactory$1;", "getDetailsFragmentFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "getNewDetailsFragmentArguments", "Landroid/os/Bundle;", "bundle", "bundle2", "handleConnectionEvents", "", "isRootDetailsFragment", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "onCreate", "", "savedInstanceState", "onCreateMasterFragment", "intent", "Landroid/content/Intent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SettingsActivity extends MasterDetailsActivity {
    private final FragmentActivityFactory detailsFragmentFactory = new FragmentActivityFactory() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsActivity$detailsFragmentFactory$1
        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Intent createIntent(Context context, Bundle bundle) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            throw new IllegalStateException("SettingsActivity's details factory does not create standalone intents".toString());
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Class<? extends Fragment> getFragmentClass() {
            return SettingsFragment.class;
        }
    };

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    /* JADX INFO: renamed from: getDetailsFragmentFactory */
    protected FragmentActivityFactory getInventoryDetailsFragmentFactory() {
        return this.detailsFragmentFactory;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Bundle getNewDetailsFragmentArguments(Bundle bundle, Bundle bundle2) {
        if (bundle == null) {
            return SettingsFragment.INSTANCE.makeSelection(SettingsPage.PageConnection.getPageResourceId());
        }
        Bundle newDetailsFragmentArguments = super.getNewDetailsFragmentArguments(bundle, bundle2);
        return newDetailsFragmentArguments == null ? new Bundle() : newDetailsFragmentArguments;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity
    protected boolean handleConnectionEvents() {
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean isRootDetailsFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return Intrinsics.areEqual(cls, SettingsFragment.class);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setDefaultTitle(getString(R.string.settings_title), null);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Fragment onCreateMasterFragment(Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        return new SettingsSelectionFragment();
    }
}
