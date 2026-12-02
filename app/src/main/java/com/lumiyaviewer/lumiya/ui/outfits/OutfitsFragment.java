package com.lumiyaviewer.lumiya.ui.outfits;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Table;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.orm.InventoryQuery;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFolderAdapter;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryFragmentHelper;
import com.lumiyaviewer.lumiya.ui.inventory.InventorySortOrderChangedEvent;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OutfitsFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000È\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 V2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004:\u0001VB\u0005¢\u0006\u0002\u0010\u0005J\u0010\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020\u0010H\u0002J\n\u0010'\u001a\u0004\u0018\u00010\nH\u0002J\u0012\u0010(\u001a\u00020\r2\b\u0010)\u001a\u0004\u0018\u00010\nH\u0002J\n\u0010*\u001a\u0004\u0018\u00010+H\u0002J\u0010\u0010,\u001a\u00020%2\u0006\u0010)\u001a\u00020\nH\u0002J\u000e\u0010-\u001a\u00020%2\u0006\u0010.\u001a\u00020\u000bJ\u0010\u0010/\u001a\u00020%2\u0006\u00100\u001a\u000201H\u0016J&\u00102\u001a\u0004\u0018\u0001012\u0006\u00103\u001a\u0002042\b\u00105\u001a\u0004\u0018\u00010\u00142\b\u00106\u001a\u0004\u0018\u000107H\u0016J\u000e\u00108\u001a\u00020%2\u0006\u00109\u001a\u00020\u000eJ\u0010\u0010:\u001a\u00020%2\u0006\u0010;\u001a\u00020<H\u0007J\u0010\u0010=\u001a\u00020%2\u0006\u0010>\u001a\u00020?H\u0016J,\u0010@\u001a\u00020%2\n\u0010A\u001a\u0006\u0012\u0002\b\u00030B2\u0006\u00100\u001a\u0002012\u0006\u0010C\u001a\u00020D2\u0006\u0010E\u001a\u00020FH\u0002J\u000e\u0010G\u001a\u00020%2\u0006\u0010H\u001a\u00020\u0010J\u000e\u0010I\u001a\u00020%2\u0006\u00109\u001a\u00020\u000eJ\b\u0010J\u001a\u00020%H\u0016J\b\u0010K\u001a\u00020%H\u0016J\u001a\u0010L\u001a\u00020%2\u0012\u0010M\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u001e0\u001dJ\u000e\u0010N\u001a\u00020%2\u0006\u0010)\u001a\u00020\nJ \u0010O\u001a\u00020%2\u0018\u0010P\u001a\u0014\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020#0!J\u001c\u0010Q\u001a\u00020%2\b\u0010R\u001a\u0004\u0018\u00010S2\b\u00106\u001a\u0004\u0018\u000107H\u0016J\u0012\u0010T\u001a\u00020%2\b\u0010)\u001a\u0004\u0018\u00010\nH\u0002J\b\u0010U\u001a\u00020%H\u0002R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000b0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u000e0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00100\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u000e0\tX\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\u001b\u001a\u001a\u0012\u0004\u0012\u00020\u001c\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u001e0\u001d0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001f\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R,\u0010 \u001a \u0012\u0004\u0012\u00020\u001c\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020#0!0\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006W"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/outfits/OutfitsFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "Landroid/view/View$OnClickListener;", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFolderAdapter$OnItemCheckboxClickListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFolderAdapter;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "entryList", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "folderLoading", "", "itemClickListener", "Landroid/widget/AdapterView$OnItemClickListener;", "listHeader", "Landroid/view/ViewGroup;", "listHeaderData", "", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myOutfitsFolderUUID", "rootFolderEntryList", "wornAttachments", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/google/common/collect/ImmutableMap;", "", "wornOutfitFolder", "wornWearables", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "changeOutfit", "", "z", "getFolderUUID", "getInventoryQuery", "uuid", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "navigateToFolder", "onAgentCircuit", "sLAgentCircuit", "onClick", "view", "Landroid/view/View;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "bundle", "Landroid/os/Bundle;", "onInventoryEntryList", "inventoryEntryList", "onInventorySortOrderChanged", "inventorySortOrderChangedEvent", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySortOrderChangedEvent;", "onItemCheckboxClicked", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "onItemClicked", "adapterView", "Landroid/widget/AdapterView;", "i", "", "j", "", "onLoadingStatusChanged", "bool", "onRootFolderEntryList", "onStart", "onStop", "onWornAttachmentsChanged", "immutableMap", "onWornOutfitFolder", "onWornWearablesChanged", "table", "setFragmentArgs", "intent", "Landroid/content/Intent;", "showInventoryList", "updateLoadingStatus", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class OutfitsFragment extends FragmentWithTitle implements ReloadableFragment, View.OnClickListener, InventoryFolderAdapter.OnItemCheckboxClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String FOLDER_ID_KEY = "folderID";
    private InventoryFolderAdapter adapter;
    private ViewGroup listHeader;
    private UUID myOutfitsFolderUUID;
    private final SubscriptionData<InventoryQuery, InventoryEntryList> entryList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.entryList$lambda$0(OutfitsFragment.this, (InventoryEntryList) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda1
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.agentCircuit$lambda$1(OutfitsFragment.this, (SLAgentCircuit) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<UUID, Boolean> folderLoading = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda2
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.folderLoading$lambda$2(OutfitsFragment.this, ((Boolean) obj).booleanValue());
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, ImmutableMap<UUID, String>> wornAttachments = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.wornAttachments$lambda$3(OutfitsFragment.this, (ImmutableMap) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, Table<SLWearableType, UUID, SLWearable>> wornWearables = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda4
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.wornWearables$lambda$4(OutfitsFragment.this, (Table) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<InventoryQuery, InventoryEntryList> rootFolderEntryList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda5
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.rootFolderEntryList$lambda$5(OutfitsFragment.this, (InventoryEntryList) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, UUID> wornOutfitFolder = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda6
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            OutfitsFragment.wornOutfitFolder$lambda$6(OutfitsFragment.this, (UUID) obj);
        }
    }, null, 4, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.entryList);
    private final Object listHeaderData = new Object();
    private final AdapterView.OnItemClickListener itemClickListener = new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment$$ExternalSyntheticLambda7
        @Override // android.widget.AdapterView.OnItemClickListener
        public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
            OutfitsFragment.itemClickListener$lambda$7(OutfitsFragment.this, adapterView, view, i, j);
        }
    };

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, UUID uuid2) {
        return INSTANCE.makeSelection(uuid, uuid2);
    }

    /* JADX INFO: compiled from: OutfitsFragment.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/outfits/OutfitsFragment$Companion;", "", "()V", "FOLDER_ID_KEY", "", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "uuid2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, UUID uuid2) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            if (uuid2 != null) {
                bundle.putString(OutfitsFragment.FOLDER_ID_KEY, uuid2.toString());
            }
            return bundle;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void entryList$lambda$0(OutfitsFragment this$0, InventoryEntryList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onInventoryEntryList(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$1(OutfitsFragment this$0, SLAgentCircuit data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onAgentCircuit(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void folderLoading$lambda$2(OutfitsFragment this$0, boolean data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onLoadingStatusChanged(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void wornAttachments$lambda$3(OutfitsFragment this$0, ImmutableMap data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onWornAttachmentsChanged(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void wornWearables$lambda$4(OutfitsFragment this$0, Table data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onWornWearablesChanged(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void rootFolderEntryList$lambda$5(OutfitsFragment this$0, InventoryEntryList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onRootFolderEntryList(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void wornOutfitFolder$lambda$6(OutfitsFragment this$0, UUID data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onWornOutfitFolder(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void itemClickListener$lambda$7(OutfitsFragment this$0, AdapterView adapterView, View view, int i, long j) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(adapterView);
        Intrinsics.checkNotNull(view);
        this$0.onItemClicked(adapterView, view, i, j);
    }

    private final void changeOutfit(boolean z) {
        InventoryEntryList data = this.entryList.getData();
        SLAgentCircuit data2 = this.agentCircuit.getData();
        if (data == null || data2 == null) {
            return;
        }
        ImmutableList.Builder builder = ImmutableList.builder();
        for (SLInventoryEntry entry : data) {
            if (entry != null && !entry.isFolderOrFolderLink()) {
                builder.add(entry);
            }
        }
        SLModules modules = data2.getModules();
        Intrinsics.checkNotNull(modules);
        SLAvatarAppearance avatarAppearance = modules.getAvatarAppearance();
        ImmutableList immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        avatarAppearance.ChangeOutfit(immutableListBuild, z, data.getFolderField());
    }

    private final UUID getFolderUUID() {
        Bundle arguments = getArguments();
        return UUIDPool.INSTANCE.getUUID(arguments != null ? arguments.getString(FOLDER_ID_KEY) : null);
    }

    private final InventoryQuery getInventoryQuery(UUID uuid) {
        InventoryQuery.Companion companion = InventoryQuery.INSTANCE;
        InventoryFragmentHelper.Companion companion2 = InventoryFragmentHelper.INSTANCE;
        Context context = getContext();
        Intrinsics.checkNotNull(context);
        return companion.create(uuid, (String) null, true, true, companion2.getSortOrder(context) == 0, (SLAssetType) null);
    }

    private final UserManager getUserManager() {
        return ActivityUtils.getUserManager(getArguments());
    }

    private final void navigateToFolder(UUID uuid) {
        Bundle arguments = getArguments();
        if (arguments != null) {
            arguments.putString(FOLDER_ID_KEY, uuid.toString());
        }
        showInventoryList(uuid);
    }

    public final void onAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        InventoryFolderAdapter inventoryFolderAdapter;
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        if (this.adapter != null && (inventoryFolderAdapter = this.adapter) != null) {
            SLModules modules = sLAgentCircuit.getModules();
            inventoryFolderAdapter.setAvatarAppearance(modules != null ? modules.getAvatarAppearance() : null);
        }
    }

    public final void onInventoryEntryList(InventoryEntryList inventoryEntryList) {
        InventoryFolderAdapter inventoryFolderAdapter;
        Intrinsics.checkNotNullParameter(inventoryEntryList, "inventoryEntryList");
        Debug.Printf("InventoryFragment (%s): onInventoryEntryList: %d entries", this, Integer.valueOf(inventoryEntryList.size()));
        setTitle(inventoryEntryList.getTitle(), null);
        if (this.adapter != null && (inventoryFolderAdapter = this.adapter) != null) {
            inventoryFolderAdapter.setData(inventoryEntryList);
        }
        updateLoadingStatus();
    }

    public final void onLoadingStatusChanged(boolean bool) {
        updateLoadingStatus();
    }

    public final void onRootFolderEntryList(InventoryEntryList inventoryEntryList) {
        Intrinsics.checkNotNullParameter(inventoryEntryList, "inventoryEntryList");
        for (SLInventoryEntry entry : inventoryEntryList) {
            if (entry != null && entry.isFolder && entry.typeDefault == 48) {
                this.myOutfitsFolderUUID = entry.uuid;
                this.rootFolderEntryList.unsubscribe();
                if (getFolderUUID() == null) {
                    showInventoryList(getFolderUUID());
                    return;
                }
                return;
            }
        }
    }

    public final void onWornAttachmentsChanged(ImmutableMap<UUID, String> immutableMap) {
        InventoryFolderAdapter inventoryFolderAdapter;
        Intrinsics.checkNotNullParameter(immutableMap, "immutableMap");
        if (this.adapter == null || (inventoryFolderAdapter = this.adapter) == null) {
            return;
        }
        inventoryFolderAdapter.setWornAttachments(immutableMap);
    }

    public final void onWornOutfitFolder(UUID uuid) {
        InventoryFolderAdapter inventoryFolderAdapter;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (this.adapter == null || (inventoryFolderAdapter = this.adapter) == null) {
            return;
        }
        inventoryFolderAdapter.setWornOutfitFolder(uuid);
    }

    public final void onWornWearablesChanged(Table<SLWearableType, UUID, SLWearable> table) {
        InventoryFolderAdapter inventoryFolderAdapter;
        Intrinsics.checkNotNullParameter(table, "table");
        if (this.adapter == null || (inventoryFolderAdapter = this.adapter) == null) {
            return;
        }
        inventoryFolderAdapter.setWornWearables(table);
    }

    private final void showInventoryList(UUID uuid) {
        ViewGroup viewGroup;
        InventoryFolderAdapter inventoryFolderAdapter;
        UUID rootFolder;
        UUID currentUuid = uuid;
        Debug.Printf("OutfitsNewFragment (%s): showInventoryList '%s'", this, currentUuid);
        View view = getView();
        this.entryList.unsubscribe();
        this.agentCircuit.unsubscribe();
        this.folderLoading.unsubscribe();
        this.rootFolderEntryList.unsubscribe();
        UserManager userManager = getUserManager();
        if (userManager != null) {
            InventoryDB database = userManager.getInventoryManager().getDatabase();
            this.wornAttachments.subscribe(userManager.getWornAttachmentsPool(), SubscriptionSingleKey.Value);
            this.wornWearables.subscribe(userManager.getWornWearablesPool(), SubscriptionSingleKey.Value);
            this.wornOutfitFolder.subscribe(userManager.wornOutfitLink(), SubscriptionSingleKey.Value);
            this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), userManager.getUserID());
            if (currentUuid == null) {
                currentUuid = this.myOutfitsFolderUUID;
            }
            Debug.Printf("After checking myoutfits: %s", currentUuid);
            if (currentUuid == null && (rootFolder = userManager.getInventoryManager().getRootFolder()) != null) {
                SLInventoryEntry findSpecialFolder = database.findSpecialFolder(rootFolder, 48);
                if (findSpecialFolder != null) {
                    this.myOutfitsFolderUUID = findSpecialFolder.uuid;
                    currentUuid = findSpecialFolder.uuid;
                    Debug.Printf("Found special folder: %s", currentUuid);
                } else {
                    Debug.Printf("Special folder not found", new Object[0]);
                }
            }
            if (currentUuid != null) {
                this.folderLoading.subscribe(userManager.getInventoryManager().getFolderLoading(), currentUuid);
                this.entryList.subscribe(userManager.getInventoryManager().getInventoryEntries(), getInventoryQuery(currentUuid));
                ViewGroup header = this.listHeader;
                if (view != null && header != null) {
                    if (Objects.equal(currentUuid, this.myOutfitsFolderUUID)) {
                        ((TextView) header.findViewById(R.id.itemNameTextView)).setText(R.string.current_outfit);
                        ((ImageView) header.findViewById(R.id.itemTypeIconView)).setImageResource(R.drawable.inv_folder);
                        view.findViewById(R.id.wear_buttons_layout).setVisibility(8);
                    } else {
                        ((TextView) header.findViewById(R.id.itemNameTextView)).setText(R.string.inventory_go_up);
                        ((ImageView) header.findViewById(R.id.itemTypeIconView)).setImageResource(R.drawable.inv_up);
                        view.findViewById(R.id.wear_buttons_layout).setVisibility(0);
                    }
                    header.findViewById(R.id.itemSubTypeIconView).setVisibility(8);
                    header.setVisibility(0);
                }
            } else {
                this.rootFolderEntryList.subscribe(userManager.getInventoryManager().getInventoryEntries(), InventoryQuery.INSTANCE.create((UUID) null, (String) null, true, false, false, (SLAssetType) null));
                if (this.listHeader != null && (viewGroup = this.listHeader) != null) {
                    viewGroup.setVisibility(8);
                }
                if (view != null) {
                    view.findViewById(R.id.wear_buttons_layout).setVisibility(8);
                }
            }
            if (this.adapter != null && (inventoryFolderAdapter = this.adapter) != null) {
                inventoryFolderAdapter.setDatabase(database);
            }
        } else {
            this.wornAttachments.unsubscribe();
            this.wornWearables.unsubscribe();
            this.rootFolderEntryList.unsubscribe();
            InventoryFolderAdapter inventoryFolderAdapter2 = this.adapter;
            if (inventoryFolderAdapter2 != null) {
                inventoryFolderAdapter2.setDatabase(null);
            }
            this.wornOutfitFolder.unsubscribe();
        }
        updateLoadingStatus();
    }

    private final void updateLoadingStatus() {
        Boolean data;
        Context context = getContext();
        if (context != null) {
            boolean z = (!this.folderLoading.isSubscribed() || (data = this.folderLoading.getData()) == null) ? false : data.booleanValue();
            InventoryFolderAdapter inventoryFolderAdapter = this.adapter;
            boolean isEmpty = inventoryFolderAdapter != null ? inventoryFolderAdapter.isEmpty() : true;
            this.loadableMonitor.setExtraLoading(isEmpty ? z : false);
            if (isEmpty) {
                z = false;
            }
            this.loadableMonitor.setButteryProgressBar(z);
            this.loadableMonitor.setEmptyMessage(isEmpty, context.getString(R.string.no_inventory_subentries));
        }
    }

    private final void onItemClicked(AdapterView<?> adapterView, View view, int i, long j) {
        SLInventoryEntry folder;
        UUID uuid;
        UserManager userManager = getUserManager();
        if (userManager != null) {
            Object item = adapterView.getAdapter().getItem(i);
            if (item != this.listHeaderData) {
                if (item instanceof SLInventoryEntry) {
                    Debug.Printf("Inventory: Item click: item isFolder %b invType %d typeDefault %d assetType %d", Boolean.valueOf(((SLInventoryEntry) item).isFolder), Integer.valueOf(((SLInventoryEntry) item).invType), Integer.valueOf(((SLInventoryEntry) item).typeDefault), Integer.valueOf(((SLInventoryEntry) item).assetType));
                    if (!((SLInventoryEntry) item).isFolder || ((SLInventoryEntry) item).uuid == null) {
                        uuid = (((SLInventoryEntry) item).isLink() && ((SLInventoryEntry) item).invType == 8) ? ((SLInventoryEntry) item).assetUUID : null;
                    } else {
                        uuid = ((SLInventoryEntry) item).uuid;
                    }
                    if (uuid != null) {
                        navigateToFolder(uuid);
                        return;
                    }
                    return;
                }
                return;
            }
            UUID folderUUID = getFolderUUID();
            if (folderUUID == null || Objects.equal(folderUUID, this.myOutfitsFolderUUID)) {
                FragmentActivity activity = getActivity();
                if (activity != null) {
                    DetailsActivity.INSTANCE.showEmbeddedDetails(activity, CurrentOutfitFragment.class, CurrentOutfitFragment.INSTANCE.makeSelection(userManager.getUserID()));
                    return;
                }
                return;
            }
            InventoryEntryList data = this.entryList.getData();
            if (data == null || (folder = data.getFolderField()) == null) {
                return;
            }
            UUID uuid2 = folder.parentUUID;
            Intrinsics.checkNotNull(uuid2);
            navigateToFolder(uuid2);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        switch (view.getId()) {
            case R.id.outfit_folder_add_button /* com.lumiyaviewer.lumiya.R.id.outfit_folder_add_button */:
                changeOutfit(false);
                break;
            case R.id.outfit_folder_wear_button /* com.lumiyaviewer.lumiya.R.id.outfit_folder_wear_button */:
                changeOutfit(true);
                break;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        Debug.Printf("InventoryFragment: onCreateView", new Object[0]);
        View inflate = layoutInflater.inflate(R.layout.outfit_folder, viewGroup, false);
        LoadableMonitor loadableMonitor = this.loadableMonitor;
        View viewFindViewById = inflate.findViewById(R.id.loading_layout);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.common.LoadingLayout");
        loadableMonitor.setLoadingLayout((LoadingLayout) viewFindViewById, getString(R.string.no_folder_selected), getString(R.string.inventory_folder_fail));
        View viewFindViewById2 = inflate.findViewById(R.id.item_list);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.view.ViewGroup");
        View viewInflate = layoutInflater.inflate(R.layout.inventory_item, (ViewGroup) viewFindViewById2, false);
        Intrinsics.checkNotNull(viewInflate, "null cannot be cast to non-null type android.view.ViewGroup");
        ViewGroup header = (ViewGroup) viewInflate;
        this.listHeader = header;
        InventoryFolderAdapter newAdapter = new InventoryFolderAdapter(layoutInflater, true);
        this.adapter = newAdapter;
        newAdapter.setOnItemCheckboxClickListener(this);
        View viewFindViewById3 = inflate.findViewById(R.id.item_list);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.ListView");
        ListView listView = (ListView) viewFindViewById3;
        listView.addHeaderView(header, this.listHeaderData, true);
        listView.setAdapter((ListAdapter) newAdapter);
        listView.setOnItemClickListener(this.itemClickListener);
        inflate.findViewById(R.id.outfit_folder_wear_button).setOnClickListener(this);
        inflate.findViewById(R.id.outfit_folder_add_button).setOnClickListener(this);
        return inflate;
    }

    @EventHandler
    public final void onInventorySortOrderChanged(InventorySortOrderChangedEvent inventorySortOrderChangedEvent) {
        Intrinsics.checkNotNullParameter(inventorySortOrderChangedEvent, "inventorySortOrderChangedEvent");
        if (getFragmentStarted()) {
            showInventoryList(getFolderUUID());
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.inventory.InventoryFolderAdapter.OnItemCheckboxClickListener
    public void onItemCheckboxClicked(SLInventoryEntry inventoryEntry) {
        Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
        SLInventoryEntry entry = inventoryEntry;
        UserManager userManager = getUserManager();
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data == null || userManager == null) {
            return;
        }
        SLModules modules = data.getModules();
        Intrinsics.checkNotNull(modules);
        SLAvatarAppearance avatarAppearance = modules.getAvatarAppearance();
        InventoryDB database = userManager.getInventoryManager().getDatabase();
        SLInventoryEntry resolveLink = database.resolveLink(entry);
        if (resolveLink != null) {
            entry = resolveLink;
        }
        if (avatarAppearance.isItemWorn(entry)) {
            if (entry.isWearable()) {
                avatarAppearance.TakeItemOff(entry);
                return;
            } else {
                avatarAppearance.DetachInventoryItem(entry);
                return;
            }
        }
        if (entry.isWearable()) {
            avatarAppearance.WearItem(entry, false);
        } else {
            avatarAppearance.AttachInventoryItem(entry, 0, false);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        EventBus.INSTANCE.getInstance().subscribe(this);
        showInventoryList(getFolderUUID());
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        showInventoryList(null);
        EventBus.INSTANCE.getInstance().unsubscribe(this);
        super.onStop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ReloadableFragment
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        Bundle arguments;
        Debug.Printf("InventoryFragment: setFragmentArgs '%s'", bundle);
        if (bundle != null && (arguments = getArguments()) != null) {
            arguments.putAll(bundle);
        }
        if (getFragmentStarted()) {
            showInventoryList(getFolderUUID());
        }
    }
}
