package com.lumiyaviewer.lumiya.ui.chat.profiles;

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
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupRolesProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000r\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u0001%B\u0005¢\u0006\u0002\u0010\u0003J\n\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0002J\b\u0010\u0014\u001a\u00020\u0015H\u0002J\u000e\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019J&\u0010\u001a\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0016J\b\u0010!\u001a\u00020\u0017H\u0016J\u0012\u0010\"\u001a\u00020\u00172\b\u0010#\u001a\u0004\u0018\u00010$H\u0014R\u0014\u0010\u0004\u001a\b\u0018\u00010\u0005R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u000b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\r0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00110\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRolesProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRolesProfileTab$GroupRoleAdapter;", "groupProfile", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "groupTitles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myGroupList", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "getMyGroupEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "getMyGroupPowers", "", "onAddNewRoleButton", "", "view", "Landroid/view/View;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onLoadableDataChanged", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "GroupRoleAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupRolesProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private GroupRoleAdapter adapter;
    private final SubscriptionData<UUID, GroupProfileReply> groupProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupRoleDataReply> groupRoles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupTitlesReply> groupTitles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.groupProfile, this.groupRoles, this.myGroupList).withOptionalLoadables(this.groupTitles).withDataChangedListener(this);

    /* JADX INFO: compiled from: GroupRolesProfileTab.kt */
    @Metadata(d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u000b\u001a\u00020\fH\u0016J\u0012\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u000f\u001a\u00020\fH\u0016J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u000f\u001a\u00020\fH\u0016J\"\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u000f\u001a\u00020\f2\b\u0010\u0014\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\b\u0010\u0017\u001a\u00020\u0018H\u0016J$\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u00042\b\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0006R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0007\u001a\u0010\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRolesProfileTab$GroupRoleAdapter;", "Landroid/widget/BaseAdapter;", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRolesProfileTab;)V", "data", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "groupProfile", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "titlesByRole", "", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply$GroupData;", "getCount", "", "getItem", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$RoleData;", "i", "getItemId", "", "getView", "Landroid/view/View;", "view", "viewGroup", "Landroid/view/ViewGroup;", "hasStableIds", "", "setData", "", "groupRoleDataReply", "groupTitlesReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "groupProfileReply", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class GroupRoleAdapter extends BaseAdapter {
        private GroupRoleDataReply data;
        private GroupProfileReply groupProfile;
        private Map<UUID, GroupTitlesReply.GroupData> titlesByRole;

        public GroupRoleAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            GroupRoleDataReply data = this.data;
            if (data != null) {
                return data.RoleData_Fields.size();
            }
            return 0;
        }

        @Override // android.widget.Adapter
        public GroupRoleDataReply.RoleData getItem(int i) {
            GroupRoleDataReply data = this.data;
            if (data == null || i < 0 || i >= data.RoleData_Fields.size()) {
                return null;
            }
            return data.RoleData_Fields.get(i);
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r5v5 */
        /* JADX WARN: Type inference failed for: r5v7, types: [boolean] */
        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            int i2;
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            View view2 = view;
            if (view2 == null) {
                view2 = LayoutInflater.from(GroupRolesProfileTab.this.getContext()).inflate(R.layout.group_profile_role_list_item, viewGroup, false);
            }
            GroupRoleDataReply.RoleData item = getItem(i);
            if (item != null) {
                UUID uuid = item.RoleID;
                Intrinsics.checkNotNull(uuid);
                if (!uuid.equals(UUIDPool.ZeroUUID) || this.groupProfile == null) {
                    i2 = item.Members;
                } else {
                    GroupProfileReply groupProfileReply = this.groupProfile;
                    Intrinsics.checkNotNull(groupProfileReply);
                    i2 = groupProfileReply.GroupData_Field.GroupMembershipCount;
                }
                Intrinsics.checkNotNull(view2);
                ((TextView) view2.findViewById(R.id.role_name)).setText(SLMessage.INSTANCE.stringFromVariableOEM(item.Name));
                ((TextView) view2.findViewById(R.id.role_member_count)).setText(GroupRolesProfileTab.this.getResources().getQuantityString(R.plurals.members, i2, Integer.valueOf(i2)));
                int i3 = 0;
                boolean z2 = false;
                Map<UUID, GroupTitlesReply.GroupData> map = this.titlesByRole;
                GroupTitlesReply.GroupData groupData = map == null ? null : map.get(item.RoleID);
                if (groupData != null) {
                    i3 = groupData.Selected ? 1 : 0;
                    z2 = true;
                }
                view2.findViewById(R.id.role_mine_check_mark).setVisibility(z2 ? 0 : 4);
                ((TextView) view2.findViewById(R.id.role_name)).setTypeface(null, i3);
            }
            Intrinsics.checkNotNull(view2);
            return view2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return false;
        }

        public final void setData(GroupRoleDataReply groupRoleDataReply, GroupTitlesReply groupTitlesReply, GroupProfileReply groupProfileReply) {
            this.data = groupRoleDataReply;
            if (groupTitlesReply != null) {
                this.titlesByRole = new HashMap();
                for (GroupTitlesReply.GroupData groupData : groupTitlesReply.GroupData_Fields) {
                    Map<UUID, GroupTitlesReply.GroupData> map = this.titlesByRole;
                    Intrinsics.checkNotNull(map);
                    UUID uuid = groupData.RoleID;
                    Intrinsics.checkNotNull(uuid);
                    Intrinsics.checkNotNull(groupData);
                    map.put(uuid, groupData);
                }
            } else {
                this.titlesByRole = null;
            }
            this.groupProfile = groupProfileReply;
            notifyDataSetInvalidated();
        }
    }

    private final AvatarGroupList.AvatarGroupEntry getMyGroupEntry() {
        try {
            return this.myGroupList.get().Groups.get(this.groupProfile.get().GroupData_Field.GroupID);
        } catch (SubscriptionData.DataNotReadyException e) {
            return null;
        }
    }

    private final long getMyGroupPowers() {
        AvatarGroupList.AvatarGroupEntry myGroupEntry = getMyGroupEntry();
        if (myGroupEntry != null) {
            return myGroupEntry.GroupPowers;
        }
        return 0L;
    }

    public final void onAddNewRoleButton(View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        if ((getMyGroupPowers() & 16) == 0 || (activity = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupRoleDetailsFragment.class, GroupRoleDetailsFragment.INSTANCE.makeSelection(getChatterID(), null));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.group_profile_tab_roles, viewGroup, false);
        if (this.adapter == null) {
            this.adapter = new GroupRoleAdapter();
        }
        ((ListView) inflate.findViewById(R.id.group_profile_roles_list)).setAdapter((ListAdapter) this.adapter);
        ((ListView) inflate.findViewById(R.id.group_profile_roles_list)).setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRolesProfileTab$$ExternalSyntheticLambda0
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                GroupRolesProfileTab.onCreateView$lambda$0(GroupRolesProfileTab.this, adapterView, view, i, j);
            }
        });
        inflate.findViewById(R.id.add_new_role_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRolesProfileTab$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupRolesProfileTab.onCreateView$lambda$1(GroupRolesProfileTab.this, view);
            }
        });
        ((LoadingLayout) inflate.findViewById(R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$0(GroupRolesProfileTab this$0, AdapterView adapterView, View view, int i, long j) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        GroupRoleAdapter groupRoleAdapter = this$0.adapter;
        GroupRoleDataReply.RoleData item = groupRoleAdapter != null ? groupRoleAdapter.getItem(i) : null;
        if (item != null && (activity = this$0.getActivity()) != null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupRoleDetailsFragment.class, GroupRoleDetailsFragment.INSTANCE.makeSelection(this$0.getChatterID(), item.RoleID));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$1(GroupRolesProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onAddNewRoleButton(view);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        try {
            if (this.myGroupList.get().Groups.get(this.groupRoles.get().GroupData_Field.GroupID) != null && !this.groupTitles.isSubscribed()) {
                SubscriptionData<UUID, GroupTitlesReply> subscriptionData = this.groupTitles;
                UserManager userManager = getUserManager();
                Intrinsics.checkNotNull(userManager);
                Subscribable<UUID, GroupTitlesReply> pool = userManager.getGroupTitles().getPool();
                UUID uuid = this.groupRoles.get().GroupData_Field.GroupID;
                Intrinsics.checkNotNull(uuid);
                subscriptionData.subscribe(pool, uuid);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
        }
        long myGroupPowers = getMyGroupPowers();
        View view = getView();
        if (view != null) {
            view.findViewById(R.id.add_new_role_button).setVisibility((16 & myGroupPowers) != 0 ? 0 : 8);
        }
        if (this.adapter != null) {
            GroupRoleAdapter groupRoleAdapter = this.adapter;
            Intrinsics.checkNotNull(groupRoleAdapter);
            groupRoleAdapter.setData(this.groupRoles.getData(), this.groupTitles.getData(), this.groupProfile.getData());
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        this.loadableMonitor.unsubscribeAll();
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDGroup)) {
            if (this.adapter != null) {
                GroupRoleAdapter groupRoleAdapter = this.adapter;
                Intrinsics.checkNotNull(groupRoleAdapter);
                groupRoleAdapter.setData(null, null, null);
                return;
            }
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        SubscriptionData<UUID, GroupRoleDataReply> subscriptionData = this.groupRoles;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getGroupRoles().getPool(), chatterUUID);
        SubscriptionData<UUID, GroupProfileReply> subscriptionData2 = this.groupProfile;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData2.subscribe(userManager2.getCachedGroupProfiles().getPool(), chatterUUID);
        SubscriptionData<UUID, AvatarGroupList> subscriptionData3 = this.myGroupList;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData3.subscribe(userManager3.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
    }
}
