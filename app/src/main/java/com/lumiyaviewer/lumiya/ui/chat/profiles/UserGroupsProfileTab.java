package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.R;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserGroupsProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u0001\u0019B\u0005¢\u0006\u0002\u0010\u0003J&\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J\b\u0010\u0014\u001a\u00020\u0015H\u0016J\u0012\u0010\u0016\u001a\u00020\u00152\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0014R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserGroupsProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "avatarGroups", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "groupsAdapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserGroupsProfileTab$GroupsAdapter;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onLoadableDataChanged", "", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "GroupsAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserGroupsProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private GroupsAdapter groupsAdapter;
    private final SubscriptionData<UUID, AvatarGroupList> avatarGroups = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.avatarGroups).withDataChangedListener(this);

    /* JADX INFO: compiled from: UserGroupsProfileTab.kt */
    @Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0012\u0010\f\u001a\u0004\u0018\u00010\u00072\u0006\u0010\r\u001a\u00020\u000bH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\r\u001a\u00020\u000bH\u0016J\"\u0010\u0010\u001a\u00020\u00112\u0006\u0010\r\u001a\u00020\u000b2\b\u0010\u0012\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0005\u001a\u00020\u0019R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserGroupsProfileTab$GroupsAdapter;", "Landroid/widget/BaseAdapter;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "avatarGroupList", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "inflater", "Landroid/view/LayoutInflater;", "getCount", "", "getItem", "i", "getItemId", "", "getView", "Landroid/view/View;", "view", "viewGroup", "Landroid/view/ViewGroup;", "hasStableIds", "", "setData", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class GroupsAdapter extends BaseAdapter {
        private ImmutableList<AvatarGroupList.AvatarGroupEntry> avatarGroupList;
        private final LayoutInflater inflater;

        public GroupsAdapter(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
            Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
            this.inflater = layoutInflaterFrom;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            ImmutableList<AvatarGroupList.AvatarGroupEntry> immutableList = this.avatarGroupList;
            if (immutableList != null) {
                return immutableList.size();
            }
            return 0;
        }

        @Override // android.widget.Adapter
        public AvatarGroupList.AvatarGroupEntry getItem(int i) {
            ImmutableList<AvatarGroupList.AvatarGroupEntry> immutableList = this.avatarGroupList;
            if (immutableList == null || i < 0 || i >= immutableList.size()) {
                return null;
            }
            return immutableList.get(i);
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            View view2 = view;
            if (view2 == null) {
                view2 = this.inflater.inflate(com.lumiyaviewer.lumiya.phoenix.R.layout.profile_pick_list_item, viewGroup, false);
            }
            AvatarGroupList.AvatarGroupEntry item = getItem(i);
            if (item != null) {
                Intrinsics.checkNotNull(view2);
                ((TextView) view2.findViewById(R.id.text1)).setText(item.GroupName);
            }
            Intrinsics.checkNotNull(view2);
            return view2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return false;
        }

        public final void setData(AvatarGroupList avatarGroupList) {
            Intrinsics.checkNotNullParameter(avatarGroupList, "avatarGroupList");
            ImmutableList.Builder builder = ImmutableList.builder();
            builder.addAll((Iterable) avatarGroupList.Groups.values());
            this.avatarGroupList = builder.build();
            notifyDataSetChanged();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(com.lumiyaviewer.lumiya.phoenix.R.layout.user_profile_tab_groups, viewGroup, false);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        this.groupsAdapter = new GroupsAdapter(context);
        ((ListView) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.groups_list_view)).setAdapter((ListAdapter) this.groupsAdapter);
        ((ListView) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.groups_list_view)).setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserGroupsProfileTab$$ExternalSyntheticLambda0
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                UserGroupsProfileTab.onCreateView$lambda$0(UserGroupsProfileTab.this, adapterView, view, i, j);
            }
        });
        ((LoadingLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.swipe_refresh_layout));
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout), getString(com.lumiyaviewer.lumiya.phoenix.R.string.no_user_selected), getString(com.lumiyaviewer.lumiya.phoenix.R.string.user_picks_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.swipe_refresh_layout));
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$0(UserGroupsProfileTab this$0, AdapterView adapterView, View view, int i, long j) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Object item = adapterView.getAdapter().getItem(i);
        ChatterID chatterID = this$0.getChatterID();
        if ((item instanceof AvatarGroupList.AvatarGroupEntry) && (chatterID instanceof ChatterID.ChatterIDUser) && (activity = this$0.getActivity()) != null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupProfileFragment.class, ChatterReloadableFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getGroupChatterID(((ChatterID.ChatterIDUser) chatterID).getAgentUUID(), ((AvatarGroupList.AvatarGroupEntry) item).GroupID)));
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        try {
            this.loadableMonitor.setEmptyMessage(this.avatarGroups.get().Groups.isEmpty(), getString(com.lumiyaviewer.lumiya.phoenix.R.string.no_groups));
            if (this.groupsAdapter != null) {
                GroupsAdapter groupsAdapter = this.groupsAdapter;
                Intrinsics.checkNotNull(groupsAdapter);
                AvatarGroupList data = this.avatarGroups.getData();
                Intrinsics.checkNotNull(data);
                groupsAdapter.setData(data);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        UserManager userManager;
        this.loadableMonitor.unsubscribeAll();
        if ((chatterID instanceof ChatterID.ChatterIDUser) && (userManager = ((ChatterID.ChatterIDUser) chatterID).getUserManager()) != null) {
            this.avatarGroups.subscribe(userManager.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDUser) chatterID).getUuid());
        }
    }
}
