package com.lumiyaviewer.lumiya.ui.inventory;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Table;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AssetInfoFragment.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000Ä\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\f\b\u0016\u0018\u0000 _2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004:\u0001_B\u0005¢\u0006\u0002\u0010\u0005J\u0010\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020)H\u0002J\u0010\u0010*\u001a\u00020'2\u0006\u0010+\u001a\u00020\rH\u0002J\u0010\u0010,\u001a\u00020'2\u0006\u0010+\u001a\u00020\rH\u0002J(\u0010-\u001a\u00020.2\u0006\u0010(\u001a\u00020)2\u0006\u0010/\u001a\u00020.2\u0006\u00100\u001a\u00020.2\u0006\u00101\u001a\u00020.H\u0002J\u0010\u00102\u001a\u00020'2\u0006\u00103\u001a\u00020\u000bH\u0002J\u0010\u00104\u001a\u00020'2\u0006\u00105\u001a\u000206H\u0016J\u0012\u00107\u001a\u00020'2\b\u00108\u001a\u0004\u0018\u000109H\u0016J\u0018\u0010:\u001a\u00020'2\u0006\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020>H\u0016J$\u0010?\u001a\u0002062\u0006\u0010@\u001a\u00020A2\b\u0010B\u001a\u0004\u0018\u00010C2\b\u00108\u001a\u0004\u0018\u000109H\u0016J\b\u0010D\u001a\u00020'H\u0002J\b\u0010E\u001a\u00020'H\u0016J\u0010\u0010F\u001a\u00020G2\u0006\u0010H\u001a\u00020\u0014H\u0016J\u0010\u0010I\u001a\u00020'2\u0006\u0010;\u001a\u00020<H\u0016J\b\u0010J\u001a\u00020'H\u0016J\b\u0010K\u001a\u00020'H\u0016J\u0018\u0010L\u001a\u00020'2\u0006\u0010+\u001a\u00020\r2\u0006\u0010M\u001a\u00020GH\u0002J\u0010\u0010N\u001a\u00020'2\u0006\u0010+\u001a\u00020\rH\u0002J@\u0010O\u001a\u00020'2\u0006\u0010(\u001a\u00020)2\u0006\u0010/\u001a\u00020.2\u0006\u00100\u001a\u00020.2\u0006\u00101\u001a\u00020.2\u0006\u0010P\u001a\u00020.2\u0006\u0010Q\u001a\u00020.2\u0006\u0010M\u001a\u00020GH\u0002J\u001c\u0010R\u001a\u00020'2\b\u0010S\u001a\u0004\u0018\u00010T2\b\u00108\u001a\u0004\u0018\u000109H\u0016J\b\u0010U\u001a\u00020'H\u0002J\u0012\u0010V\u001a\u00020'2\b\u0010W\u001a\u0004\u0018\u00010\bH\u0002J\u0010\u0010X\u001a\u00020'2\u0006\u0010+\u001a\u00020\rH\u0002J(\u0010Y\u001a\u00020'2\u0006\u0010/\u001a\u00020.2\u0006\u00100\u001a\u00020.2\u0006\u00101\u001a\u00020.2\u0006\u0010P\u001a\u00020.H\u0002J\u0012\u0010Z\u001a\u00020'2\b\u0010W\u001a\u0004\u0018\u00010\bH\u0002J4\u0010[\u001a\u00020'2\b\u0010W\u001a\u0004\u0018\u00010\b2\b\u00103\u001a\u0004\u0018\u00010\u000b2\u0006\u0010/\u001a\u00020.2\u0006\u00100\u001a\u00020.2\u0006\u00101\u001a\u00020.H\u0002J\u0010\u0010\\\u001a\u00020'2\u0006\u0010+\u001a\u00020\rH\u0002J\b\u0010]\u001a\u00020'H\u0002J\u0010\u0010^\u001a\u00020'2\u0006\u0010+\u001a\u00020\rH\u0002R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\r0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\u001c\u001a\u0014\u0012\u0004\u0012\u00020\u001d\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u001e0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\u001f\u001a\u001a\u0012\u0004\u0012\u00020\u001d\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020!0 0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R,\u0010\"\u001a \u0012\u0004\u0012\u00020\u001d\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020$\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020%0#0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006`"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/AssetInfoFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "Landroid/view/View$OnClickListener;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "creatorNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "entrySubscription", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "inventoryFragmentHelper", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragmentHelper;", "lastOwnerNameRetriever", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "menuItemCopy", "Landroid/view/MenuItem;", "menuItemCut", "menuItemDelete", "menuItemRename", "menuItemShare", "onNameUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "ownerNameRetriever", "runningAnimations", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/google/common/collect/ImmutableSet;", "wornAttachments", "Lcom/google/common/collect/ImmutableMap;", "", "wornWearables", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "applyEditedPermissions", "", "dialog", "Landroid/app/Dialog;", "attachObject", "sLInventoryEntry", "detachObject", "getCheckboxes", "", "i", "i2", "i3", "onChatterNameUpdatedImpl", "chatterNameRetriever", "onClick", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onDeleteConfirmed", "onLoadableDataChanged", "onOptionsItemSelected", "", "menuItem", "onPrepareOptionsMenu", "onStart", "onStop", "playAnimation", "z", "playGesture", "setCheckboxes", "i4", "i5", "setFragmentArgs", "intent", "Landroid/content/Intent;", "showEditPermissionsDialog", "showEntry", "uuid", "showEntryInfo", "showPermissions", "showProfile", "showUserInfo", "takeOffObject", "updateMenuItems", "wearObject", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AssetInfoFragment extends FragmentWithTitle implements ReloadableFragment, View.OnClickListener, LoadableMonitor.OnLoadableDataChangedListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String ITEM_UUID_KEY = "itemUUID";
    private ChatterNameRetriever creatorNameRetriever;
    private ChatterNameRetriever lastOwnerNameRetriever;
    private MenuItem menuItemCopy;
    private MenuItem menuItemCut;
    private MenuItem menuItemDelete;
    private MenuItem menuItemRename;
    private MenuItem menuItemShare;
    // Build 9.26: gesture activate/deactivate toggle on the
    // inventory gesture detail page (same persisted set as panel).
    private Switch gestureActiveSwitch;
    private View gestureActiveRow;
    private ChatterNameRetriever ownerNameRetriever;
    private final InventoryFragmentHelper inventoryFragmentHelper = new InventoryFragmentHelper(this);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, SLInventoryEntry> entrySubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<SubscriptionSingleKey, ImmutableMap<UUID, String>> wornAttachments = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<SubscriptionSingleKey, Table<SLWearableType, UUID, SLWearable>> wornWearables = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<SubscriptionSingleKey, ImmutableSet<UUID>> runningAnimations = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.entrySubscription).withOptionalLoadables(this.wornAttachments, this.wornWearables, this.agentCircuit, this.runningAnimations).withDataChangedListener(this);
    private final ChatterNameRetriever.OnChatterNameUpdated onNameUpdated = new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.inventory.AssetInfoFragment$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
        public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            AssetInfoFragment.onNameUpdated$lambda$0(AssetInfoFragment.this, chatterNameRetriever);
        }
    };

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, UUID uuid2) {
        return INSTANCE.makeSelection(uuid, uuid2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onNameUpdated$lambda$0(AssetInfoFragment this$0, ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        this$0.onChatterNameUpdatedImpl(chatterNameRetriever);
    }

    private final void onChatterNameUpdatedImpl(ChatterNameRetriever chatterNameRetriever) {
        SLInventoryEntry data = this.entrySubscription.getData();
        if (data != null) {
            showUserInfo(data.ownerUUID, this.ownerNameRetriever, R.id.asset_owner_card_view, R.id.asset_owner_name, R.id.asset_owner_pic);
            showUserInfo(data.creatorUUID, this.creatorNameRetriever, R.id.asset_creator_card_view, R.id.asset_creator_name, R.id.asset_creator_pic);
            showUserInfo(data.lastOwnerUUID, this.lastOwnerNameRetriever, R.id.asset_last_owner_card_view, R.id.asset_last_owner_name, R.id.asset_last_owner_pic);
        }
    }

    private final void applyEditedPermissions(Dialog dialog) {
        SLInventory inventory;
        SLInventoryEntry data = this.entrySubscription.getData();
        if (data == null || (inventory = this.inventoryFragmentHelper.getInventory$app_debug()) == null) {
            return;
        }
        data.nextOwnerMask = data.ownerMask & getCheckboxes(dialog, R.id.asset_permission_cb_next_owner_copy, R.id.asset_permission_cb_next_owner_modify, R.id.asset_permission_cb_next_owner_transfer);
        data.groupMask = data.ownerMask & getCheckboxes(dialog, R.id.asset_permission_cb_group_copy, R.id.asset_permission_cb_group_modify, R.id.asset_permission_cb_group_transfer);
        data.everyoneMask = data.ownerMask & getCheckboxes(dialog, R.id.asset_permission_cb_everyone_copy, R.id.asset_permission_cb_everyone_modify, R.id.asset_permission_cb_everyone_transfer);
        inventory.UpdateStoreInventoryItem(data);
        showEntryInfo(data);
    }

    private final void attachObject(SLInventoryEntry sLInventoryEntry) {
        try {
            SLModules modules = this.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarAppearance().AttachInventoryItem(sLInventoryEntry, 0, false);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    private final void detachObject(SLInventoryEntry sLInventoryEntry) {
        try {
            SLModules modules = this.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarAppearance().DetachInventoryItem(sLInventoryEntry);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    private final int getCheckboxes(Dialog dialog, int i, int i2, int i3) {
        View viewFindViewById = dialog.findViewById(i);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.CheckBox");
        int i4 = ((CheckBox) viewFindViewById).isChecked() ? 32768 : 0;
        View viewFindViewById2 = dialog.findViewById(i2);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.CheckBox");
        if (((CheckBox) viewFindViewById2).isChecked()) {
            i4 |= 16384;
        }
        View viewFindViewById3 = dialog.findViewById(i3);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.CheckBox");
        return ((CheckBox) viewFindViewById3).isChecked() ? i4 | 8192 : i4;
    }

    private final void playAnimation(SLInventoryEntry sLInventoryEntry, boolean z) {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null) {
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            SLAvatarControl avatarControl = modules.getAvatarControl();
            UUID uuid = sLInventoryEntry.assetUUID;
            Intrinsics.checkNotNull(uuid);
            avatarControl.playAnimation(uuid, z);
        }
    }

    // Build 9.26: "Gesture active" switch row under the action
    // buttons on the gesture detail page, for all gestures.
    private final void insertGestureActiveToggle(View root) {
        View playButton = root.findViewById(R.id.asset_play_gesture_button);
        if (playButton == null || !(playButton.getParent() instanceof ViewGroup)) return;
        ViewGroup buttonsRow = (ViewGroup) playButton.getParent();
        if (!(buttonsRow.getParent() instanceof LinearLayout)) return;
        LinearLayout card = (LinearLayout) buttonsRow.getParent();
        LinearLayout row = new LinearLayout(root.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16);
        TextView label = new TextView(root.getContext());
        label.setText("Gesture active");
        label.setTextAppearance(R.style.CardLargeDetails);
        int pad = (int) (16 * root.getResources().getDisplayMetrics().density);
        label.setPadding(pad, pad / 2, pad, pad / 2);
        label.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.gestureActiveSwitch = new Switch(root.getContext());
        this.gestureActiveSwitch.setContentDescription("Gesture active");
        this.gestureActiveSwitch.setPadding(0, 0, pad, 0);
        row.addView(label);
        row.addView(this.gestureActiveSwitch);
        row.setVisibility(8);
        this.gestureActiveRow = row;
        card.addView(row, card.indexOfChild(buttonsRow) + 1);
    }

    private final void updateGestureActiveToggle(final SLInventoryEntry entry) {
        if (this.gestureActiveRow == null || this.gestureActiveSwitch == null) return;
        boolean isGesture = entry != null
                && entry.assetType == SLAssetType.AT_GESTURE.getTypeCode()
                && entry.assetUUID != null;
        this.gestureActiveRow.setVisibility(isGesture ? 0 : 8);
        if (!isGesture) return;
        final UUID assetID = entry.assetUUID;
        this.gestureActiveSwitch.setOnCheckedChangeListener(null);
        this.gestureActiveSwitch.setChecked(SLGesturePlayer.isGestureActive(assetID));
        this.gestureActiveSwitch.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                        SLGesturePlayer.setGestureActive(assetID, checked);
                    }
                });
    }

    private final void playGesture(SLInventoryEntry sLInventoryEntry) {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null) {
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            modules.getGesturePlayer().playGesture(sLInventoryEntry);
        }
    }

    private final void setCheckboxes(Dialog dialog, int i, int i2, int i3, int i4, int i5, boolean z) {
        View viewFindViewById = dialog.findViewById(i3);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.CheckBox");
        ((CheckBox) viewFindViewById).setChecked((i & 32768) != 0);
        View viewFindViewById2 = dialog.findViewById(i4);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.CheckBox");
        ((CheckBox) viewFindViewById2).setChecked((i & 16384) != 0);
        View viewFindViewById3 = dialog.findViewById(i5);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.CheckBox");
        ((CheckBox) viewFindViewById3).setChecked((i & 8192) != 0);
        dialog.findViewById(i3).setEnabled(z && (i2 & 32768) != 0);
        dialog.findViewById(i4).setEnabled(z && (i2 & 16384) != 0);
        dialog.findViewById(i5).setEnabled(z && (i2 & 8192) != 0);
    }

    private final void showEditPermissionsDialog() {
        SLInventoryEntry data = this.entrySubscription.getData();
        if (data != null) {
            final Dialog dialog = new Dialog(requireActivity());
            dialog.setContentView(R.layout.asset_permissions);
            dialog.setTitle(R.string.edit_permissions_title);
            setCheckboxes(dialog, data.ownerMask, data.ownerMask, R.id.asset_permission_cb_owner_copy, R.id.asset_permission_cb_owner_modify, R.id.asset_permission_cb_owner_transfer, false);
            setCheckboxes(dialog, data.nextOwnerMask, data.ownerMask, R.id.asset_permission_cb_next_owner_copy, R.id.asset_permission_cb_next_owner_modify, R.id.asset_permission_cb_next_owner_transfer, true);
            setCheckboxes(dialog, data.groupMask, data.ownerMask, R.id.asset_permission_cb_group_copy, R.id.asset_permission_cb_group_modify, R.id.asset_permission_cb_group_transfer, true);
            setCheckboxes(dialog, data.everyoneMask, data.ownerMask, R.id.asset_permission_cb_everyone_copy, R.id.asset_permission_cb_everyone_modify, R.id.asset_permission_cb_everyone_transfer, true);
            View viewFindViewById = dialog.findViewById(R.id.asset_permission_cb_everyone_modify);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.CheckBox");
            ((CheckBox) viewFindViewById).setChecked(false);
            dialog.findViewById(R.id.asset_permission_cb_everyone_modify).setEnabled(false);
            dialog.findViewById(R.id.okButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.AssetInfoFragment$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    AssetInfoFragment.showEditPermissionsDialog$lambda$1(AssetInfoFragment.this, dialog, view);
                }
            });
            dialog.findViewById(R.id.cancelButton).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.AssetInfoFragment$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    AssetInfoFragment.showEditPermissionsDialog$lambda$2(dialog, view);
                }
            });
            dialog.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showEditPermissionsDialog$lambda$1(AssetInfoFragment this$0, Dialog dialog, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        this$0.applyEditedPermissions(dialog);
        dialog.dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showEditPermissionsDialog$lambda$2(Dialog dialog, View view) {
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        dialog.dismiss();
    }

    private final void showEntry(UUID uuid) {
        this.loadableMonitor.unsubscribeAll();
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (uuid != null && userManager != null) {
            this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), userManager.getUserID());
            this.entrySubscription.subscribe(userManager.getInventoryManager().getFolderEntryPool(), uuid);
            this.wornAttachments.subscribe(userManager.getWornAttachmentsPool(), SubscriptionSingleKey.Value);
            this.wornWearables.subscribe(userManager.getWornWearablesPool(), SubscriptionSingleKey.Value);
            this.runningAnimations.subscribe(userManager.getObjectsManager().runningAnimations(), SubscriptionSingleKey.Value);
            return;
        }
        ChatterNameRetriever chatterNameRetriever = this.creatorNameRetriever;
        if (chatterNameRetriever != null) {
            chatterNameRetriever.dispose();
        }
        ChatterNameRetriever chatterNameRetriever2 = this.ownerNameRetriever;
        if (chatterNameRetriever2 != null) {
            chatterNameRetriever2.dispose();
        }
        ChatterNameRetriever chatterNameRetriever3 = this.lastOwnerNameRetriever;
        if (chatterNameRetriever3 != null) {
            chatterNameRetriever3.dispose();
        }
    }

    private final void showEntryInfo(SLInventoryEntry sLInventoryEntry) {
        boolean canDetachItem;
        View view = getView();
        if (view != null) {
            View viewFindViewById = view.findViewById(R.id.asset_info_name);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById).setText(sLInventoryEntry.name);
            View viewFindViewById2 = view.findViewById(R.id.asset_info_description);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById2).setText(!Strings.isNullOrEmpty(sLInventoryEntry.description) ? sLInventoryEntry.description : getResources().getString(R.string.asset_no_description));
            View viewFindViewById3 = view.findViewById(R.id.asset_info_type);
            Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById3).setText(sLInventoryEntry.getTypeDescriptionResId());
            int drawableResource = sLInventoryEntry.getDrawableResource();
            if (drawableResource >= 0) {
                View viewFindViewById4 = view.findViewById(R.id.asset_info_icon);
                Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.ImageView");
                ((ImageView) viewFindViewById4).setImageResource(drawableResource);
            } else {
                View viewFindViewById5 = view.findViewById(R.id.asset_info_icon);
                Intrinsics.checkNotNull(viewFindViewById5, "null cannot be cast to non-null type android.widget.ImageView");
                ((ImageView) viewFindViewById5).setImageBitmap(null);
            }
            int actionDescriptionResId = sLInventoryEntry.getActionDescriptionResId();
            if (actionDescriptionResId >= 0) {
                View viewFindViewById6 = view.findViewById(R.id.asset_action_button);
                Intrinsics.checkNotNull(viewFindViewById6, "null cannot be cast to non-null type android.widget.Button");
                ((Button) viewFindViewById6).setText(actionDescriptionResId);
                view.findViewById(R.id.asset_action_button).setVisibility(0);
                view.findViewById(R.id.asset_action_button).setEnabled(this.inventoryFragmentHelper.isActionAllowed$app_debug(sLInventoryEntry, actionDescriptionResId));
            } else {
                view.findViewById(R.id.asset_action_button).setVisibility(8);
            }
            view.findViewById(R.id.edit_permissions_button).setVisibility((sLInventoryEntry.ownerMask & 16384) != 0 ? 0 : 8);
            showPermissions(sLInventoryEntry.ownerMask, R.id.asset_permission_owner_copy, R.id.asset_permission_owner_modify, R.id.asset_permission_owner_transfer);
            showPermissions(sLInventoryEntry.groupMask, R.id.asset_permission_group_copy, R.id.asset_permission_group_modify, R.id.asset_permission_group_transfer);
            showPermissions(sLInventoryEntry.everyoneMask, R.id.asset_permission_everyone_copy, R.id.asset_permission_everyone_modify, R.id.asset_permission_everyone_transfer);
            showPermissions(sLInventoryEntry.nextOwnerMask, R.id.asset_permission_next_owner_copy, R.id.asset_permission_next_owner_modify, R.id.asset_permission_next_owner_transfer);
            SLAgentCircuit data = this.agentCircuit.getData();
            boolean z = data != null;
            if (z && (sLInventoryEntry.assetType == SLAssetType.AT_OBJECT.getTypeCode() || (sLInventoryEntry.assetType == SLAssetType.AT_LINK.getTypeCode() && sLInventoryEntry.invType == SLInventoryType.IT_OBJECT.getTypeCode()))) {
                boolean z2 = sLInventoryEntry.whatIsItemWornOn(this.wornAttachments.getData(), this.wornWearables.getData(), false) != null;
                if (z2) {
                    Intrinsics.checkNotNull(data);
                    SLModules modules = data.getModules();
                    Intrinsics.checkNotNull(modules);
                    canDetachItem = modules.getAvatarAppearance().canDetachItem(sLInventoryEntry);
                } else {
                    canDetachItem = false;
                }
                view.findViewById(R.id.asset_attach_button).setVisibility(z2 ? 8 : 0);
                view.findViewById(R.id.asset_detach_button).setVisibility(canDetachItem ? 0 : 8);
            } else {
                view.findViewById(R.id.asset_attach_button).setVisibility(8);
                view.findViewById(R.id.asset_detach_button).setVisibility(8);
            }
            if (z && sLInventoryEntry.isAnimation()) {
                ImmutableSet<UUID> data2 = this.runningAnimations.getData();
                view.findViewById(R.id.asset_play_anim_button).setVisibility((data2 == null || data2.contains(sLInventoryEntry.assetUUID)) ? 8 : 0);
                view.findViewById(R.id.asset_stop_anim_button).setVisibility((data2 == null || !data2.contains(sLInventoryEntry.assetUUID)) ? 8 : 0);
            } else {
                view.findViewById(R.id.asset_play_anim_button).setVisibility(8);
                view.findViewById(R.id.asset_stop_anim_button).setVisibility(8);
            }
            view.findViewById(R.id.asset_play_gesture_button).setVisibility((z && sLInventoryEntry.assetType == SLAssetType.AT_GESTURE.getTypeCode()) ? 0 : 8);
            updateGestureActiveToggle(sLInventoryEntry);
            if (z && sLInventoryEntry.isWearable()) {
                Object whatIsItemWornOn = sLInventoryEntry.whatIsItemWornOn(this.wornAttachments.getData(), this.wornWearables.getData(), false);
                if (whatIsItemWornOn instanceof SLWearableType) {
                    view.findViewById(R.id.asset_wear_button).setVisibility(8);
                    if (((SLWearableType) whatIsItemWornOn).isBodyPart()) {
                        view.findViewById(R.id.asset_take_off_button).setVisibility(8);
                    } else {
                        View viewFindViewById7 = view.findViewById(R.id.asset_take_off_button);
                        Intrinsics.checkNotNull(data);
                        SLModules modules2 = data.getModules();
                        Intrinsics.checkNotNull(modules2);
                        viewFindViewById7.setVisibility(modules2.getAvatarAppearance().canTakeItemOff((SLWearableType) whatIsItemWornOn) ? 0 : 8);
                    }
                    view.findViewById(R.id.asset_worn_text).setVisibility(view.findViewById(R.id.asset_take_off_button).getVisibility() == 0 ? 8 : 0);
                } else {
                    view.findViewById(R.id.asset_take_off_button).setVisibility(8);
                    View viewFindViewById8 = view.findViewById(R.id.asset_wear_button);
                    Intrinsics.checkNotNull(data);
                    SLModules modules3 = data.getModules();
                    Intrinsics.checkNotNull(modules3);
                    viewFindViewById8.setVisibility(modules3.getAvatarAppearance().canWearItem(sLInventoryEntry) ? 0 : 8);
                    view.findViewById(R.id.asset_worn_text).setVisibility(8);
                }
            } else {
                view.findViewById(R.id.asset_wear_button).setVisibility(8);
                view.findViewById(R.id.asset_take_off_button).setVisibility(8);
                view.findViewById(R.id.asset_worn_text).setVisibility(8);
            }
        }
        updateMenuItems();
    }

    private final void showPermissions(int i, int i2, int i3, int i4) {
        View view = getView();
        if (view != null) {
            View viewFindViewById = view.findViewById(i2);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            TextView textView = (TextView) viewFindViewById;
            View viewFindViewById2 = view.findViewById(i3);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
            TextView textView2 = (TextView) viewFindViewById2;
            View viewFindViewById3 = view.findViewById(i4);
            Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.TextView");
            TextView textView3 = (TextView) viewFindViewById3;
            if ((32768 & i) != 0) {
                textView.setPaintFlags(textView.getPaintFlags() & (-17));
            } else {
                textView.setPaintFlags(textView.getPaintFlags() | 16);
            }
            if ((i & 16384) != 0) {
                textView2.setPaintFlags(textView2.getPaintFlags() & (-17));
            } else {
                textView2.setPaintFlags(textView2.getPaintFlags() | 16);
            }
            if ((i & 8192) != 0) {
                textView3.setPaintFlags(textView3.getPaintFlags() & (-17));
            } else {
                textView3.setPaintFlags(textView3.getPaintFlags() | 16);
            }
        }
    }

    private final void showProfile(UUID uuid) {
        FragmentActivity act;
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (uuid == null || Objects.equal(uuid, UUIDPool.ZeroUUID) || userManager == null || (act = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(act, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), uuid)));
    }

    private final void showUserInfo(UUID uuid, ChatterNameRetriever chatterNameRetriever, int i, int i2, int i3) {
        View view = getView();
        if (view != null) {
            if (uuid == null || Objects.equal(uuid, UUIDPool.ZeroUUID) || chatterNameRetriever == null) {
                view.findViewById(i).setVisibility(8);
                return;
            }
            view.findViewById(i).setVisibility(0);
            String resolvedName = chatterNameRetriever.getResolvedName();
            View viewFindViewById = view.findViewById(i2);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById).setText(resolvedName != null ? resolvedName : getString(R.string.name_loading_title));
            View viewFindViewById2 = view.findViewById(i3);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.chat.ChatterPicView");
            ((ChatterPicView) viewFindViewById2).setChatterID(chatterNameRetriever.getChatterID(), resolvedName);
        }
    }

    private final void takeOffObject(SLInventoryEntry sLInventoryEntry) {
        try {
            SLModules modules = this.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarAppearance().TakeItemOff(sLInventoryEntry);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    private final void updateMenuItems() {
        if (this.menuItemCopy == null || this.menuItemCut == null || this.menuItemShare == null || this.menuItemRename == null || this.menuItemDelete == null) {
            return;
        }
        try {
            this.agentCircuit.assertHasData();
            SLInventoryEntry sLInventoryEntry = this.entrySubscription.get();
            MenuItem menuItem = this.menuItemDelete;
            Intrinsics.checkNotNull(menuItem);
            menuItem.setVisible(true);
            MenuItem menuItem2 = this.menuItemRename;
            Intrinsics.checkNotNull(menuItem2);
            menuItem2.setVisible(((sLInventoryEntry.baseMask & sLInventoryEntry.ownerMask) & 16384) != 0);
            MenuItem menuItem3 = this.menuItemShare;
            Intrinsics.checkNotNull(menuItem3);
            menuItem3.setVisible(((sLInventoryEntry.ownerMask & sLInventoryEntry.baseMask) & 8192) != 0);
            MenuItem menuItem4 = this.menuItemCut;
            Intrinsics.checkNotNull(menuItem4);
            menuItem4.setVisible(true);
            MenuItem menuItem5 = this.menuItemCopy;
            Intrinsics.checkNotNull(menuItem5);
            menuItem5.setVisible(true);
        } catch (SubscriptionData.DataNotReadyException e) {
            MenuItem menuItem6 = this.menuItemDelete;
            Intrinsics.checkNotNull(menuItem6);
            menuItem6.setVisible(false);
            MenuItem menuItem7 = this.menuItemRename;
            Intrinsics.checkNotNull(menuItem7);
            menuItem7.setVisible(false);
            MenuItem menuItem8 = this.menuItemShare;
            Intrinsics.checkNotNull(menuItem8);
            menuItem8.setVisible(false);
            MenuItem menuItem9 = this.menuItemCut;
            Intrinsics.checkNotNull(menuItem9);
            menuItem9.setVisible(false);
            MenuItem menuItem10 = this.menuItemCopy;
            Intrinsics.checkNotNull(menuItem10);
            menuItem10.setVisible(false);
        }
    }

    private final void wearObject(SLInventoryEntry sLInventoryEntry) {
        try {
            SLModules modules = this.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarAppearance().WearItem(sLInventoryEntry, false);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    private final void onDeleteConfirmed() {
        FragmentActivity act = getActivity();
        if (act instanceof DetailsActivity) {
            ((DetailsActivity) act).closeDetailsFragment(this);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        SLInventoryEntry data = this.entrySubscription.getData();
        if (data != null) {
            switch (view.getId()) {
                case R.id.asset_action_button /* com.lumiyaviewer.lumiya.R.id.asset_action_button */:
                    int actionDescriptionResId = data.getActionDescriptionResId();
                    if (actionDescriptionResId >= 0 && this.inventoryFragmentHelper.isActionAllowed$app_debug(data, actionDescriptionResId)) {
                        this.inventoryFragmentHelper.PerformInventoryAction$app_debug(data, actionDescriptionResId);
                        break;
                    }
                    break;
                case R.id.asset_attach_button /* com.lumiyaviewer.lumiya.R.id.asset_attach_button */:
                    attachObject(data);
                    break;
                case R.id.asset_creator_button /* com.lumiyaviewer.lumiya.R.id.asset_creator_button */:
                    showProfile(data.creatorUUID);
                    break;
                case R.id.asset_detach_button /* com.lumiyaviewer.lumiya.R.id.asset_detach_button */:
                    detachObject(data);
                    break;
                case R.id.asset_last_owner_button /* com.lumiyaviewer.lumiya.R.id.asset_last_owner_button */:
                    showProfile(data.lastOwnerUUID);
                    break;
                case R.id.asset_owner_button /* com.lumiyaviewer.lumiya.R.id.asset_owner_button */:
                    showProfile(data.ownerUUID);
                    break;
                case R.id.asset_play_anim_button /* com.lumiyaviewer.lumiya.R.id.asset_play_anim_button */:
                    playAnimation(data, true);
                    break;
                case R.id.asset_play_gesture_button /* com.lumiyaviewer.lumiya.R.id.asset_play_gesture_button */:
                    playGesture(data);
                    break;
                case R.id.asset_stop_anim_button /* com.lumiyaviewer.lumiya.R.id.asset_stop_anim_button */:
                    playAnimation(data, false);
                    break;
                case R.id.asset_take_off_button /* com.lumiyaviewer.lumiya.R.id.asset_take_off_button */:
                    takeOffObject(data);
                    break;
                case R.id.asset_wear_button /* com.lumiyaviewer.lumiya.R.id.asset_wear_button */:
                    wearObject(data);
                    break;
                case R.id.edit_permissions_button /* com.lumiyaviewer.lumiya.R.id.edit_permissions_button */:
                    showEditPermissionsDialog();
                    break;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        menuInflater.inflate(R.menu.inventory_item_menu, menu);
        this.menuItemDelete = menu.findItem(R.id.inventory_item_delete_item);
        this.menuItemRename = menu.findItem(R.id.inventory_item_rename_item);
        this.menuItemShare = menu.findItem(R.id.inventory_item_share_item);
        this.menuItemCut = menu.findItem(R.id.inventory_item_cut_item);
        this.menuItemCopy = menu.findItem(R.id.inventory_item_copy_item);
        updateMenuItems();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        View inflate = layoutInflater.inflate(R.layout.asset_info, viewGroup, false);
        View viewFindViewById = inflate.findViewById(R.id.loading_layout);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.common.LoadingLayout");
        View viewFindViewById2 = inflate.findViewById(R.id.swipe_refresh_layout);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
        ((LoadingLayout) viewFindViewById).setSwipeRefreshLayout((SwipeRefreshLayout) viewFindViewById2);
        LoadableMonitor loadableMonitor = this.loadableMonitor;
        View viewFindViewById3 = inflate.findViewById(R.id.loading_layout);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.common.LoadingLayout");
        loadableMonitor.setLoadingLayout((LoadingLayout) viewFindViewById3, getString(R.string.no_item_selected), getString(R.string.inventorY_item_loading_fail));
        LoadableMonitor loadableMonitor2 = this.loadableMonitor;
        View viewFindViewById4 = inflate.findViewById(R.id.swipe_refresh_layout);
        Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
        loadableMonitor2.setSwipeRefreshLayout((SwipeRefreshLayout) viewFindViewById4);
        inflate.findViewById(R.id.asset_creator_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_owner_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_last_owner_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_action_button).setOnClickListener(this);
        inflate.findViewById(R.id.edit_permissions_button).setOnClickListener(this);
        inflate.findViewById(R.id.edit_permissions_button).setVisibility(8);
        inflate.findViewById(R.id.asset_attach_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_detach_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_wear_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_take_off_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_play_anim_button).setOnClickListener(this);
        inflate.findViewById(R.id.asset_play_gesture_button).setOnClickListener(this);
        insertGestureActiveToggle(inflate);
        inflate.findViewById(R.id.asset_stop_anim_button).setOnClickListener(this);
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        try {
            showEntryInfo(this.entrySubscription.get());
            if (userManager != null) {
                this.creatorNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), this.entrySubscription.get().creatorUUID), this.onNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
                this.ownerNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), this.entrySubscription.get().ownerUUID), this.onNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
                this.lastOwnerNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), this.entrySubscription.get().lastOwnerUUID), this.onNameUpdated, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            try {
                SLInventoryEntry sLInventoryEntry = this.entrySubscription.get();
                switch (menuItem.getItemId()) {
                    case R.id.inventory_item_copy_item /* com.lumiyaviewer.lumiya.R.id.inventory_item_copy_item */:
                        userManager.getInventoryManager().copyToClipboard(new InventoryManager.InventoryClipboardEntry(false, sLInventoryEntry));
                        Toast.makeText(getContext(), R.string.copied_to_clipboard, 1).show();
                        return true;
                    case R.id.inventory_item_cut_item /* com.lumiyaviewer.lumiya.R.id.inventory_item_cut_item */:
                        userManager.getInventoryManager().copyToClipboard(new InventoryManager.InventoryClipboardEntry(true, sLInventoryEntry));
                        Toast.makeText(getContext(), R.string.copied_to_clipboard, 1).show();
                        return true;
                    case R.id.inventory_item_delete_item /* com.lumiyaviewer.lumiya.R.id.inventory_item_delete_item */:
                        this.inventoryFragmentHelper.DeleteInventoryEntry$app_debug(sLInventoryEntry, new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.inventory.AssetInfoFragment$$ExternalSyntheticLambda0
                            @Override // java.lang.Runnable
                            public final void run() {
                                AssetInfoFragment.onOptionsItemSelected$lambda$3(AssetInfoFragment.this);
                            }
                        });
                        return true;
                    case R.id.inventory_item_rename_item /* com.lumiyaviewer.lumiya.R.id.inventory_item_rename_item */:
                        this.inventoryFragmentHelper.RenameInventoryEntry$app_debug(sLInventoryEntry);
                        return true;
                    case R.id.inventory_item_share_item /* com.lumiyaviewer.lumiya.R.id.inventory_item_share_item */:
                        this.inventoryFragmentHelper.ShareInventoryEntry$app_debug(sLInventoryEntry);
                        return true;
                }
            } catch (SubscriptionData.DataNotReadyException e) {
                Debug.Warning(e);
            }
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onOptionsItemSelected$lambda$3(AssetInfoFragment this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onDeleteConfirmed();
    }

    @Override // androidx.fragment.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        super.onPrepareOptionsMenu(menu);
        updateMenuItems();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        showEntry(companion.getUUID(arguments != null ? arguments.getString(ITEM_UUID_KEY) : null));
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        showEntry(null);
        super.onStop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ReloadableFragment
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        Bundle arguments;
        Bundle arguments2;
        UUID activeAgentID = ActivityUtils.getActiveAgentID(intent);
        if (activeAgentID != null && (arguments2 = getArguments()) != null) {
            arguments2.putString("activeAgentUUID", activeAgentID.toString());
        }
        if (bundle != null && (arguments = getArguments()) != null) {
            arguments.putAll(bundle);
        }
        if (getFragmentStarted()) {
            UUIDPool.Companion companion = UUIDPool.INSTANCE;
            Bundle arguments3 = getArguments();
            showEntry(companion.getUUID(arguments3 != null ? arguments3.getString(ITEM_UUID_KEY) : null));
        }
    }

    /* JADX INFO: compiled from: AssetInfoFragment.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/AssetInfoFragment$Companion;", "", "()V", "ITEM_UUID_KEY", "", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "uuid2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, UUID uuid2) {
            Bundle bundle = new Bundle();
            if (uuid != null) {
                bundle.putString("activeAgentUUID", uuid.toString());
            }
            if (uuid2 != null) {
                bundle.putString(AssetInfoFragment.ITEM_UUID_KEY, uuid2.toString());
            }
            return bundle;
        }
    }
}
