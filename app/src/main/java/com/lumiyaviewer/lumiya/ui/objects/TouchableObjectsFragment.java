package com.lumiyaviewer.lumiya.ui.objects;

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
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TouchableObjectsFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0006\b\u0016\u0018\u0000 !2\u00020\u00012\u00020\u0002:\u0001!B\u0007\b\u0016¢\u0006\u0002\u0010\u0003J\n\u0010\u000b\u001a\u0004\u0018\u00010\bH\u0002J$\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J0\u0010\u0014\u001a\u00020\u00152\f\u0010\u0016\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001cH\u0016J\b\u0010\u001d\u001a\u00020\u0015H\u0016J\b\u0010\u001e\u001a\u00020\u0015H\u0016J\u0016\u0010\u001f\u001a\u00020\u00152\f\u0010 \u001a\b\u0012\u0004\u0012\u00020\n0\tH\u0002R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\u0006\u001a\u0014\u0012\u0004\u0012\u00020\b\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/TouchableObjectsFragment;", "Landroidx/fragment/app/Fragment;", "Landroid/widget/AdapterView$OnItemClickListener;", "()V", "listAdapter", "Lcom/lumiyaviewer/lumiya/ui/objects/TouchableObjectListAdapter;", "touchableObjects", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "getObjectUUID", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onItemClick", "", "adapterView", "Landroid/widget/AdapterView;", "view", "i", "", "j", "", "onStart", "onStop", "onTouchableObjects", "immutableList", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TouchableObjectsFragment extends Fragment implements AdapterView.OnItemClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String OBJECT_UUID_KEY = "objectUUID";
    private TouchableObjectListAdapter listAdapter;
    private final SubscriptionData<UUID, ImmutableList<SLObjectInfo>> touchableObjects = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.objects.TouchableObjectsFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            TouchableObjectsFragment.touchableObjects$lambda$0(TouchableObjectsFragment.this, (ImmutableList) obj);
        }
    }, null, 4, null);

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, UUID uuid2) {
        return INSTANCE.makeSelection(uuid, uuid2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void touchableObjects$lambda$0(TouchableObjectsFragment this$0, ImmutableList obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onTouchableObjects(obj);
    }

    private final UUID getObjectUUID() {
        Bundle arguments = getArguments();
        if (arguments == null || !arguments.containsKey(OBJECT_UUID_KEY)) {
            return null;
        }
        return UUIDPool.INSTANCE.getUUID(arguments.getString(OBJECT_UUID_KEY));
    }

    private final void onTouchableObjects(ImmutableList<SLObjectInfo> immutableList) {
        if (this.listAdapter != null) {
            TouchableObjectListAdapter touchableObjectListAdapter = this.listAdapter;
            Intrinsics.checkNotNull(touchableObjectListAdapter);
            touchableObjectListAdapter.setData(immutableList);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        View inflate = layoutInflater.inflate(R.layout.touchable_object_list, viewGroup, false);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        this.listAdapter = new TouchableObjectListAdapter(context);
        View viewFindViewById = inflate.findViewById(R.id.touchableObjectListView);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.ListView");
        ((ListView) viewFindViewById).setAdapter((ListAdapter) this.listAdapter);
        View viewFindViewById2 = inflate.findViewById(R.id.touchableObjectListView);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.ListView");
        ((ListView) viewFindViewById2).setOnItemClickListener(this);
        View viewFindViewById3 = inflate.findViewById(R.id.touchableObjectListView);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.ListView");
        ((ListView) viewFindViewById3).setEmptyView(inflate.findViewById(android.R.id.empty));
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        if (this.listAdapter != null) {
            TouchableObjectListAdapter touchableObjectListAdapter = this.listAdapter;
            Intrinsics.checkNotNull(touchableObjectListAdapter);
            SLObjectInfo item = touchableObjectListAdapter.getItem(i);
            UserManager userManager = ActivityUtils.getUserManager(getArguments());
            SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
            if (item == null || activeAgentCircuit == null) {
                return;
            }
            activeAgentCircuit.TouchObject(item.getLocalID());
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        UUID objectUUID = getObjectUUID();
        if (userManager == null || objectUUID == null) {
            this.touchableObjects.unsubscribe();
        } else {
            this.touchableObjects.subscribe(userManager.getObjectsManager().touchableObjects(), objectUUID);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        this.touchableObjects.unsubscribe();
        super.onStop();
    }

    /* JADX INFO: compiled from: TouchableObjectsFragment.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/TouchableObjectsFragment$Companion;", "", "()V", "OBJECT_UUID_KEY", "", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "uuid2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, UUID uuid2) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(uuid2, "uuid2");
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            bundle.putString(TouchableObjectsFragment.OBJECT_UUID_KEY, uuid2.toString());
            return bundle;
        }
    }
}
