package com.lumiyaviewer.lumiya.ui.search;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SearchGridActivity.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u00007\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000*\u0001\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0006\u001a\u00020\u0007H\u0014J\u0018\u0010\b\u001a\u00020\t2\u000e\u0010\n\u001a\n\u0012\u0006\b\u0001\u0012\u00020\f0\u000bH\u0014J\u001a\u0010\r\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0014R\u0010\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0005¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/MasterDetailsActivity;", "()V", "detailsFragmentFactory", "com/lumiyaviewer/lumiya/ui/search/SearchGridActivity$detailsFragmentFactory$1", "Lcom/lumiyaviewer/lumiya/ui/search/SearchGridActivity$detailsFragmentFactory$1;", "getDetailsFragmentFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "isRootDetailsFragment", "", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "onCreateMasterFragment", "intent", "Landroid/content/Intent;", "bundle", "Landroid/os/Bundle;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SearchGridActivity extends MasterDetailsActivity {
    private final FragmentActivityFactory detailsFragmentFactory = new FragmentActivityFactory() { // from class: com.lumiyaviewer.lumiya.ui.search.SearchGridActivity$detailsFragmentFactory$1
        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Intent createIntent(Context context, Bundle bundle) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            throw new IllegalStateException("SearchGridActivity's details factory does not create standalone intents".toString());
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Class<? extends Fragment> getFragmentClass() {
            return SearchGridFragment.class;
        }
    };

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    /* JADX INFO: renamed from: getDetailsFragmentFactory */
    protected FragmentActivityFactory getInventoryDetailsFragmentFactory() {
        return this.detailsFragmentFactory;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean isRootDetailsFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return Intrinsics.areEqual(cls, UserProfileFragment.class) || Intrinsics.areEqual(cls, GroupProfileFragment.class) || Intrinsics.areEqual(cls, ParcelInfoFragment.class) || Intrinsics.areEqual(cls, EventInfoFragment.class);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Fragment onCreateMasterFragment(Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        SearchGridFragment.Companion companion = SearchGridFragment.INSTANCE;
        UUID activeAgentID = ActivityUtils.getActiveAgentID(intent);
        if (activeAgentID != null) {
            return companion.newInstance(activeAgentID);
        }
        throw new IllegalStateException("Agent ID required".toString());
    }
}
