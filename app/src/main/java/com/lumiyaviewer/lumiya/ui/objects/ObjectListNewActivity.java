package com.lumiyaviewer.lumiya.ui.objects;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectListNewActivity.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001:\u0001\u0012B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0014J\u0018\u0010\u0005\u001a\u00020\u00062\u000e\u0010\u0007\u001a\n\u0012\u0006\b\u0001\u0012\u00020\t0\bH\u0014J\u0012\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0014J\u001a\u0010\u000e\u001a\u00020\t2\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\rH\u0014¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectListNewActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/MasterDetailsActivity;", "()V", "getDetailsFragmentFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "isRootDetailsFragment", "", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "onCreateMasterFragment", "intent", "Landroid/content/Intent;", "bundle", "ObjectDetailsActivityFactory", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectListNewActivity extends MasterDetailsActivity {

    /* JADX INFO: compiled from: ObjectListNewActivity.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \f2\u00020\u0001:\u0001\fB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\nH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectListNewActivity$ObjectDetailsActivityFactory;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "()V", "createIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "bundle", "Landroid/os/Bundle;", "getFragmentClass", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ObjectDetailsActivityFactory implements FragmentActivityFactory {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        private static final ObjectDetailsActivityFactory instance = new ObjectDetailsActivityFactory();

        public static final ObjectDetailsActivityFactory getInstance() {
            return INSTANCE.getInstance();
        }

        private ObjectDetailsActivityFactory() {
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Intent createIntent(Context context, Bundle bundle) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            Intent intent = new Intent(context, (Class<?>) ObjectListNewActivity.class);
            intent.putExtra(MasterDetailsActivity.INTENT_SELECTION_KEY, bundle);
            ActivityUtils.setActiveAgentID(intent, ActivityUtils.getActiveAgentID(bundle));
            return intent;
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
        public Class<? extends Fragment> getFragmentClass() {
            return ObjectDetailsFragment.class;
        }

        /* JADX INFO: compiled from: ObjectListNewActivity.kt */
        @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u001c\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u0005\u0010\u0002\u001a\u0004\b\u0006\u0010\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectListNewActivity$ObjectDetailsActivityFactory$Companion;", "", "()V", "instance", "Lcom/lumiyaviewer/lumiya/ui/objects/ObjectListNewActivity$ObjectDetailsActivityFactory;", "getInstance$annotations", "getInstance", "()Lcom/lumiyaviewer/lumiya/ui/objects/ObjectListNewActivity$ObjectDetailsActivityFactory;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            @JvmStatic
            public static /* synthetic */ void getInstance$annotations() {
            }

            private Companion() {
            }

            public final ObjectDetailsActivityFactory getInstance() {
                return ObjectDetailsActivityFactory.instance;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    /* JADX INFO: renamed from: getDetailsFragmentFactory */
    protected FragmentActivityFactory getInventoryDetailsFragmentFactory() {
        return ObjectDetailsActivityFactory.INSTANCE.getInstance();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean isRootDetailsFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        if (Intrinsics.areEqual(cls, UserProfileFragment.class)) {
            return true;
        }
        return super.isRootDetailsFragment(cls);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setDefaultTitle(getString(R.string.objects_activity_caption), null);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Fragment onCreateMasterFragment(Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        return ObjectSelectorFragment.INSTANCE.newInstance(ActivityUtils.makeFragmentArguments(ActivityUtils.getActiveAgentID(intent), null));
    }
}
