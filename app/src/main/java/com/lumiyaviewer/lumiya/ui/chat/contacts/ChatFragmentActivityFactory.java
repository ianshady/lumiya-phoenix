package com.lumiyaviewer.lumiya.ui.chat.contacts;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import androidx.fragment.app.Fragment;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.ChatNewActivity;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatFragmentActivityFactory.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \f2\u00020\u0001:\u0001\fB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\nH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatFragmentActivityFactory;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "()V", "createIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "bundle", "Landroid/os/Bundle;", "getFragmentClass", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatFragmentActivityFactory implements FragmentActivityFactory {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final ChatFragmentActivityFactory Instance = new ChatFragmentActivityFactory();

    @JvmStatic
    public static final ChatFragmentActivityFactory getInstance() {
        return INSTANCE.getInstance();
    }

    private ChatFragmentActivityFactory() {
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
    public Intent createIntent(Context context, Bundle bundle) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        Intent intent = new Intent(context, (Class<?>) ChatNewActivity.class);
        intent.putExtra(MasterDetailsActivity.INTENT_SELECTION_KEY, bundle);
        if (bundle.containsKey(ChatterFragment.CHATTER_ID_KEY)) {
            Parcelable parcelable = bundle.getParcelable(ChatterFragment.CHATTER_ID_KEY);
            ChatterID chatterID = parcelable instanceof ChatterID ? (ChatterID) parcelable : null;
            if (chatterID != null) {
                ActivityUtils.setActiveAgentID(intent, chatterID.getAgentUUID());
            }
        }
        return intent;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory
    public Class<? extends Fragment> getFragmentClass() {
        return ChatFragment.class;
    }

    /* JADX INFO: compiled from: ChatFragmentActivityFactory.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatFragmentActivityFactory$Companion;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatFragmentActivityFactory;", "getInstance", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final ChatFragmentActivityFactory getInstance() {
            return ChatFragmentActivityFactory.Instance;
        }
    }
}
