package com.lumiyaviewer.lumiya.ui.common;

import android.content.Intent;
import android.os.Bundle;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterReloadableFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 \n2\u00020\u00012\u00020\u0002:\u0001\nB\u0005¢\u0006\u0002\u0010\u0003J\u001c\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0016¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "()V", "setFragmentArgs", "", "intent", "Landroid/content/Intent;", "bundle", "Landroid/os/Bundle;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ChatterReloadableFragment extends ChatterFragment implements ReloadableFragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID) {
        return INSTANCE.makeSelection(chatterID);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ReloadableFragment
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        UUID activeAgentID;
        ChatterID chatterID = bundle != null ? (ChatterID) bundle.getParcelable(ChatterFragment.CHATTER_ID_KEY) : null;
        ChatterID chatterID2 = chatterID instanceof ChatterID ? chatterID : null;
        if (chatterID2 == null && (activeAgentID = ActivityUtils.getActiveAgentID(intent)) != null) {
            chatterID2 = ChatterID.INSTANCE.getLocalChatterID(activeAgentID);
        }
        if (bundle != null) {
            Bundle arguments = getArguments();
            Intrinsics.checkNotNull(arguments);
            arguments.putAll(bundle);
        }
        if (getFragmentStarted()) {
            setNewUser(chatterID2);
        }
    }

    /* JADX INFO: compiled from: ChatterReloadableFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment$Companion;", "", "()V", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID) {
            return ChatterFragment.INSTANCE.makeSelection(chatterID);
        }
    }
}
