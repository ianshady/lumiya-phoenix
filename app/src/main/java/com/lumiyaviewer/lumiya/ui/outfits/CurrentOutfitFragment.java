package com.lumiyaviewer.lumiya.ui.outfits;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DismissableAdapter;
import com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CurrentOutfitFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000p\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0005\b\u0016\u0018\u0000 %2\u00020\u00012\u00020\u00022\u00020\u0003:\u0001%B\u0005¢\u0006\u0002\u0010\u0004J&\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0016J0\u0010\u0019\u001a\u00020\u001a2\f\u0010\u001b\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!H\u0016J\b\u0010\"\u001a\u00020\u001aH\u0016J\b\u0010#\u001a\u00020\u001aH\u0016J\b\u0010$\u001a\u00020\u001aH\u0016R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\r\u001a\u0014\u0012\u0004\u0012\u00020\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000f0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/outfits/CurrentOutfitFragment;", "Landroidx/fragment/app/Fragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "Landroid/widget/AdapterView$OnItemClickListener;", "()V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "listAdapter", "Lcom/lumiyaviewer/lumiya/ui/outfits/CurrentOutfitAdapter;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "wornItems", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance$WornItem;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onItemClick", "", "adapterView", "Landroid/widget/AdapterView;", "view", "i", "", "j", "", "onLoadableDataChanged", "onStart", "onStop", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CurrentOutfitFragment extends Fragment implements LoadableMonitor.OnLoadableDataChangedListener, AdapterView.OnItemClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private CurrentOutfitAdapter listAdapter;
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<SubscriptionSingleKey, ImmutableList<SLAvatarAppearance.WornItem>> wornItems = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.wornItems).withOptionalLoadables(this.agentCircuit).withDataChangedListener(this);

    @JvmStatic
    public static Bundle makeSelection(UUID uuid) {
        return INSTANCE.makeSelection(uuid);
    }

    /* JADX INFO: compiled from: CurrentOutfitFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/outfits/CurrentOutfitFragment$Companion;", "", "()V", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            return bundle;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        View inflate = layoutInflater.inflate(R.layout.current_outfit_fragment, viewGroup, false);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        CurrentOutfitAdapter adapter = new CurrentOutfitAdapter(context);
        this.listAdapter = adapter;
        View viewFindViewById = inflate.findViewById(R.id.currentOutfitListView);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.ListView");
        ListView listView = (ListView) viewFindViewById;
        listView.setAdapter((ListAdapter) adapter);
        listView.setOnItemClickListener(this);
        listView.setEmptyView(inflate.findViewById(android.R.id.empty));
        SwipeDismissListViewTouchListener swipeDismissListViewTouchListener = new SwipeDismissListViewTouchListener(listView, new SwipeDismissListViewTouchListener.DismissCallbacks() { // from class: com.lumiyaviewer.lumiya.ui.outfits.CurrentOutfitFragment$onCreateView$swipeDismissListViewTouchListener$1
            @Override // com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener.DismissCallbacks
            public boolean canDismiss(ListView listView2, int i) {
                Intrinsics.checkNotNullParameter(listView2, "listView2");
                ListAdapter adapter2 = listView2.getAdapter();
                Intrinsics.checkNotNullExpressionValue(adapter2, "getAdapter(...)");
                if (adapter2 instanceof DismissableAdapter) {
                    return ((DismissableAdapter) adapter2).canDismiss(i);
                }
                return false;
            }

            @Override // com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener.DismissCallbacks
            public void onDismiss(ListView listView2, int i) {
                Intrinsics.checkNotNullParameter(listView2, "listView2");
                ListAdapter adapter2 = listView2.getAdapter();
                Intrinsics.checkNotNullExpressionValue(adapter2, "getAdapter(...)");
                if (adapter2 instanceof DismissableAdapter) {
                    ((DismissableAdapter) adapter2).onDismiss(i);
                }
            }
        });
        listView.setOnTouchListener(swipeDismissListViewTouchListener);
        listView.setOnScrollListener(swipeDismissListViewTouchListener.makeScrollListener());
        return inflate;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        SLAvatarAppearance.WornItem item;
        SLAgentCircuit data = this.agentCircuit.getData();
        CurrentOutfitAdapter adapter = this.listAdapter;
        if (adapter == null || data == null || (item = adapter.getItem(i)) == null || !item.getIsTouchableValue() || item.getWornOnValue() != null) {
            return;
        }
        data.TouchObject(item.getObjectLocalIDValue());
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        SLModules modules;
        CurrentOutfitAdapter adapter = this.listAdapter;
        if (adapter != null) {
            SLAgentCircuit data = this.agentCircuit.getData();
            adapter.setAvatarAppearance((data == null || (modules = data.getModules()) == null) ? null : modules.getAvatarAppearance());
            ImmutableList<SLAvatarAppearance.WornItem> data2 = this.wornItems.getData();
            if (data2 == null) {
                data2 = ImmutableList.of();
            }
            adapter.setData(data2);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager == null) {
            this.loadableMonitor.unsubscribeAll();
        } else {
            this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), userManager.getUserID());
            this.wornItems.subscribe(userManager.wornItems(), SubscriptionSingleKey.Value);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        this.loadableMonitor.unsubscribeAll();
        super.onStop();
    }
}
