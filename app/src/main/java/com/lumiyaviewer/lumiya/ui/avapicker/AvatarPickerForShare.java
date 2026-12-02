package com.lumiyaviewer.lumiya.ui.avapicker;

import android.os.Bundle;
import androidx.core.os.BundleCompat;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarPickerForShare.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \f2\u00020\u0001:\u0001\fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u001a\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\u0006H\u0014R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerForShare;", "Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment;", "()V", "inventoryFragmentHelper", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragmentHelper;", "getTitle", "", "onAvatarSelected", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "message", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarPickerForShare extends AvatarPickerFragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String INVENTORY_ENTRY_KEY = "inventoryEntry";
    private final InventoryFragmentHelper inventoryFragmentHelper = new InventoryFragmentHelper(this);

    @JvmStatic
    public static final Bundle makeArguments(UUID uuid, SLInventoryEntry sLInventoryEntry) {
        return INSTANCE.makeArguments(uuid, sLInventoryEntry);
    }

    @Override // com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerFragment, com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle
    /* JADX INFO: renamed from: getTitle */
    public String getTitle() {
        String string = getString(R.string.share_with_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerFragment
    protected void onAvatarSelected(ChatterID chatterID, String message) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        Bundle args = getArguments();
        if (args == null || !args.containsKey(INVENTORY_ENTRY_KEY)) {
            return;
        }
        this.inventoryFragmentHelper.ConfirmShareInventoryEntry((SLInventoryEntry) BundleCompat.getParcelable(args, INVENTORY_ENTRY_KEY, SLInventoryEntry.class), chatterID, message, new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerForShare$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AvatarPickerForShare.onAvatarSelected$lambda$0(AvatarPickerForShare.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onAvatarSelected$lambda$0(AvatarPickerForShare this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        FragmentActivity currentActivity = this$0.getActivity();
        if (currentActivity instanceof DetailsActivity) {
            ((DetailsActivity) currentActivity).closeDetailsFragment(this$0);
        }
    }

    /* JADX INFO: compiled from: AvatarPickerForShare.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerForShare$Companion;", "", "()V", "INVENTORY_ENTRY_KEY", "", "makeArguments", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", AvatarPickerForShare.INVENTORY_ENTRY_KEY, "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeArguments(UUID uuid, SLInventoryEntry inventoryEntry) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
            Bundle bundle = new Bundle();
            bundle.putString("activeAgentUUID", uuid.toString());
            bundle.putParcelable(AvatarPickerForShare.INVENTORY_ENTRY_KEY, inventoryEntry);
            return bundle;
        }
    }
}
