package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.databinding.GroupNoticeBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupNoticeFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 !2\u00020\u0001:\u0001!B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bH\u0014J\"\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\r2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0016J$\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0016J\b\u0010\u0019\u001a\u00020\u000bH\u0016J\u0006\u0010\u001a\u001a\u00020\u000bJ\u0006\u0010\u001b\u001a\u00020\u000bJ\u0010\u0010\u001c\u001a\u00020\u000b2\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\u0012\u0010\u001d\u001a\u00020\u000b2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0014J\b\u0010 \u001a\u00020\u000bH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/GroupNoticeFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "()V", GroupNoticeFragment.ATTACHED_ENTRY_KEY, "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/GroupNoticeBinding;", "decorateFragmentTitle", "", "str", "onActivityResult", "", "i", "", "i2", "intent", "Landroid/content/Intent;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroyView", "onGroupNoticeAttachmentButton", "onGroupNoticeSendButton", "onSaveInstanceState", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "updateAttachedEntry", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GroupNoticeFragment extends ChatterFragment {
    public static final String ATTACHED_ENTRY_KEY = "attachedEntry";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int ITEM_FOR_ATTACH_REQUEST = 1;
    private SLInventoryEntry attachedEntry;
    private GroupNoticeBinding binding;

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID) {
        return INSTANCE.makeSelection(chatterID);
    }

    /* JADX INFO: compiled from: GroupNoticeFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/GroupNoticeFragment$Companion;", "", "()V", "ATTACHED_ENTRY_KEY", "", "ITEM_FOR_ATTACH_REQUEST", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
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

    private final void updateAttachedEntry() {
        Debug.Printf("GroupNotice: current attached entry %s", this.attachedEntry);
        GroupNoticeBinding binding = this.binding;
        if (binding != null) {
            SLInventoryEntry attachedEntry = this.attachedEntry;
            if (attachedEntry == null) {
                binding.groupNoticeAttachmentText.setText(R.string.group_notice_no_attachment);
                binding.groupNoticeAttachmentButton.setText(R.string.group_notice_attach);
            } else {
                binding.groupNoticeAttachmentText.setText(attachedEntry.name);
                binding.groupNoticeAttachmentButton.setText(R.string.group_notice_remove_attachment);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected String decorateFragmentTitle(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        String string = getString(R.string.group_notice_title_format, str);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 1) {
            if (i2 == -1 && intent != null && intent.hasExtra(InventoryFragment.SELECTED_INVENTORY_ENTRY)) {
                this.attachedEntry = (SLInventoryEntry) intent.getParcelableExtra(InventoryFragment.SELECTED_INVENTORY_ENTRY);
                Debug.Printf("GroupNotice: new attached entry %s", this.attachedEntry);
                updateAttachedEntry();
                return;
            }
            return;
        }
        super.onActivityResult(i, i2, intent);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        GroupNoticeBinding binding = GroupNoticeBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(binding, "inflate(...)");
        this.binding = binding;
        if (bundle != null) {
            if (bundle.containsKey(ATTACHED_ENTRY_KEY)) {
                this.attachedEntry = (SLInventoryEntry) bundle.getParcelable(ATTACHED_ENTRY_KEY);
                Debug.Printf("GroupNotice: restored state attached entry %s", this.attachedEntry);
            } else {
                Debug.Printf("GroupNotice: restored state no entry", new Object[0]);
            }
        }
        binding.groupNoticeAttachmentButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.GroupNoticeFragment$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupNoticeFragment.onCreateView$lambda$0(GroupNoticeFragment.this, view);
            }
        });
        binding.groupNoticeSendButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.GroupNoticeFragment$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupNoticeFragment.onCreateView$lambda$1(GroupNoticeFragment.this, view);
            }
        });
        updateAttachedEntry();
        LinearLayout root = binding.getRoot();
        Intrinsics.checkNotNullExpressionValue(root, "getRoot(...)");
        return root;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$0(GroupNoticeFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onGroupNoticeAttachmentButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$1(GroupNoticeFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onGroupNoticeSendButton();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    public final void onGroupNoticeAttachmentButton() {
        Debug.Printf("GroupNotice: current attached entry %s", this.attachedEntry);
        if (this.attachedEntry != null) {
            this.attachedEntry = null;
            updateAttachedEntry();
        } else if (getUserManager() != null) {
            InventoryActivity.Companion companion = InventoryActivity.INSTANCE;
            Context context = getContext();
            UserManager userManager = getUserManager();
            Intrinsics.checkNotNull(userManager);
            startActivityForResult(companion.makeSelectIntent(context, userManager.getUserID()), 1);
        }
    }

    public final void onGroupNoticeSendButton() {
        SLAgentCircuit activeAgentCircuit;
        GroupNoticeBinding binding;
        UserManager userManager = getUserManager();
        ChatterID chatterID = getChatterID();
        if (userManager == null || !(chatterID instanceof ChatterID.ChatterIDGroup) || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null || (binding = this.binding) == null) {
            return;
        }
        SLModules modules = activeAgentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        modules.getGroupManager().SendGroupNotice(((ChatterID.ChatterIDGroup) chatterID).getUuid(), binding.groupNoticeSubject.getText().toString(), binding.groupNoticeEditText.getText().toString(), this.attachedEntry);
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        Debug.Printf("GroupNotice: saved state attached entry %s", this.attachedEntry);
        bundle.putParcelable(ATTACHED_ENTRY_KEY, this.attachedEntry);
        super.onSaveInstanceState(bundle);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
    }
}
