package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.CheckedTextView;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.fragment.app.FragmentActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.BackButtonHandler;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupMemberRolesFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000¬\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 A2\u00020\u00012\u00020\u00022\u00020\u0003:\u0002ABB\u0005¢\u0006\u0002\u0010\u0004J\b\u0010 \u001a\u00020\u0017H\u0002J\b\u0010!\u001a\u00020\"H\u0002J\n\u0010#\u001a\u0004\u0018\u00010$H\u0002J\u0006\u0010%\u001a\u00020&J\b\u0010'\u001a\u00020\u0017H\u0016J\u0012\u0010(\u001a\u00020\"2\b\u0010)\u001a\u0004\u0018\u00010*H\u0016J\u0018\u0010+\u001a\u00020\"2\u0006\u0010,\u001a\u00020-2\u0006\u0010.\u001a\u00020/H\u0016J&\u00100\u001a\u0004\u0018\u0001012\u0006\u00102\u001a\u0002032\b\u00104\u001a\u0004\u0018\u0001052\b\u0010)\u001a\u0004\u0018\u00010*H\u0016J\u0010\u00106\u001a\u00020\"2\u0006\u00107\u001a\u00020\u0006H\u0002J\b\u00108\u001a\u00020\"H\u0016J\u0010\u00109\u001a\u00020\"2\u0006\u0010:\u001a\u00020\u001bH\u0002J\u0010\u0010;\u001a\u00020\u00172\u0006\u0010<\u001a\u00020\u001fH\u0016J\u0012\u0010=\u001a\u00020\"2\b\u0010>\u001a\u0004\u0018\u00010?H\u0014J\u0006\u0010@\u001a\u00020\"R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\u0007\u001a\u0014\u0012\u0004\u0012\u00020\t\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00060\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0018\u00010\fR\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u000e0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00100\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00130\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00150\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u001d0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006C"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMemberRolesFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "Lcom/lumiyaviewer/lumiya/ui/common/BackButtonHandler;", "()V", "MemberID", "Ljava/util/UUID;", "activeRoles", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMemberRolesQuery;", "", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMemberRolesFragment$MemberRoleAdapter;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "groupProfile", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoleMemberList", "groupRoles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "groupTitles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "hasChanged", "", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "memberNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "myGroupList", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "undoMenuItem", "Landroid/view/MenuItem;", "anyChanges", "closeFragment", "", "getMyGroupEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "getMyGroupPowers", "", "onBackButtonPressed", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onGroupRoleMemberList", "uuid", "onLoadableDataChanged", "onMemberNameUpdated", "chatterNameRetriever", "onOptionsItemSelected", "menuItem", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "updateUnsavedChanges", "Companion", "MemberRoleAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupMemberRolesFragment extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener, BackButtonHandler {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String MEMBER_ID_KEY = "memberID";
    private UUID MemberID;
    private MemberRoleAdapter adapter;
    private boolean hasChanged;
    private ChatterNameRetriever memberNameRetriever;
    private MenuItem undoMenuItem;
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupProfileReply> groupProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupRoleDataReply> groupRoles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupTitlesReply> groupTitles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, UUID> groupRoleMemberList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMemberRolesFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            GroupMemberRolesFragment.groupRoleMemberList$lambda$0(GroupMemberRolesFragment.this, (UUID) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<GroupManager.GroupMemberRolesQuery, Set<UUID>> activeRoles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.groupRoles, this.groupProfile, this.myGroupList, this.groupRoleMemberList, this.activeRoles).withOptionalLoadables(this.agentCircuit, this.groupTitles).withDataChangedListener(this);

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID, UUID uuid) {
        return INSTANCE.makeSelection(chatterID, uuid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void groupRoleMemberList$lambda$0(GroupMemberRolesFragment this$0, UUID uuid) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this$0.onGroupRoleMemberList(uuid);
    }

    /* JADX INFO: compiled from: GroupMemberRolesFragment.kt */
    @Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0016J\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\tH\u0016J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\f\u001a\u00020\tH\u0016J\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00070\u0010J\"\u0010\u0011\u001a\u00020\u00122\u0006\u0010\f\u001a\u00020\t2\b\u0010\u0013\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\b\u0010\u0016\u001a\u00020\u0017H\u0016J \u0010\u0018\u001a\u00020\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u00042\u000e\u0010\u001b\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0010J\u0010\u0010\u001c\u001a\u00020\u00192\b\u0010\u001d\u001a\u0004\u0018\u00010\u0007R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMemberRolesFragment$MemberRoleAdapter;", "Landroid/widget/BaseAdapter;", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMemberRolesFragment;)V", "data", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "selectedRoles", "", "Ljava/util/UUID;", "getCount", "", "getItem", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$RoleData;", "i", "getItemId", "", "getSelectedRoles", "", "getView", "Landroid/view/View;", "view", "viewGroup", "Landroid/view/ViewGroup;", "hasStableIds", "", "setData", "", "groupRoleDataReply", "set", "toggleChecked", "uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class MemberRoleAdapter extends BaseAdapter {
        private GroupRoleDataReply data;
        private final Set<UUID> selectedRoles = new HashSet();

        public MemberRoleAdapter() {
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

        public final Set<UUID> getSelectedRoles() {
            return this.selectedRoles;
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            View view2 = view;
            if (view2 == null) {
                view2 = LayoutInflater.from(GroupMemberRolesFragment.this.getContext()).inflate(R.layout.group_member_role_list_item, viewGroup, false);
            }
            GroupRoleDataReply.RoleData item = getItem(i);
            if (item != null) {
                Intrinsics.checkNotNull(view2);
                ((CheckedTextView) view2.findViewById(R.id.role_name_checked_text)).setText(SLMessage.INSTANCE.stringFromVariableOEM(item.Name));
                CheckedTextView checkedTextView = (CheckedTextView) view2.findViewById(R.id.role_name_checked_text);
                UUID uuid = item.RoleID;
                Intrinsics.checkNotNull(uuid);
                checkedTextView.setChecked(!uuid.equals(UUIDPool.ZeroUUID) ? CollectionsKt.contains(this.selectedRoles, item.RoleID) : true);
            }
            Intrinsics.checkNotNull(view2);
            return view2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return false;
        }

        public final void setData(GroupRoleDataReply groupRoleDataReply, Set<UUID> set) {
            this.data = groupRoleDataReply;
            this.selectedRoles.clear();
            if (set != null) {
                this.selectedRoles.addAll(set);
            }
            GroupMemberRolesFragment.this.updateUnsavedChanges();
            notifyDataSetInvalidated();
        }

        public final void toggleChecked(UUID uuid) {
            GroupTitlesReply groupTitlesReply;
            if (uuid == null || uuid.equals(UUIDPool.ZeroUUID) || GroupMemberRolesFragment.this.getUserManager() == null || GroupMemberRolesFragment.this.MemberID == null) {
                return;
            }
            long myGroupPowers = GroupMemberRolesFragment.this.getMyGroupPowers();
            boolean z = false;
            try {
                boolean contains = ((Set) GroupMemberRolesFragment.this.activeRoles.get()).contains(uuid);
                boolean z3 = !this.selectedRoles.contains(uuid);
                if (contains == z3) {
                    if (z3) {
                        this.selectedRoles.add(uuid);
                    } else {
                        this.selectedRoles.remove(uuid);
                    }
                    z = true;
                } else if (z3) {
                    boolean z2 = false;
                    if ((256 & myGroupPowers) != 0) {
                        z2 = true;
                    } else if ((128 & myGroupPowers) != 0 && (groupTitlesReply = (GroupTitlesReply) GroupMemberRolesFragment.this.groupTitles.getData()) != null) {
                        for (GroupTitlesReply.GroupData groupData : groupTitlesReply.GroupData_Fields) {
                            UUID uuid2 = groupData.RoleID;
                            Intrinsics.checkNotNull(uuid2);
                            if (uuid2.equals(uuid)) {
                                z2 = true;
                                break;
                            }
                        }
                    }
                    if (z2) {
                        this.selectedRoles.add(uuid);
                        z = true;
                    }
                } else if ((512 & myGroupPowers) != 0) {
                    boolean equals = uuid.equals(((GroupProfileReply) GroupMemberRolesFragment.this.groupProfile.get()).GroupData_Field.OwnerRole);
                    UserManager userManager = GroupMemberRolesFragment.this.getUserManager();
                    Intrinsics.checkNotNull(userManager);
                    boolean equals2 = userManager.getUserID().equals(GroupMemberRolesFragment.this.MemberID);
                    if (!equals || equals2) {
                        this.selectedRoles.remove(uuid);
                        z = true;
                    }
                }
            } catch (SubscriptionData.DataNotReadyException e) {
                z = false;
            }
            if (z) {
                GroupMemberRolesFragment.this.updateUnsavedChanges();
                notifyDataSetChanged();
            }
        }
    }

    private final boolean anyChanges() {
        Set<UUID> data = this.activeRoles.getData();
        if (this.adapter == null || data == null) {
            return false;
        }
        MemberRoleAdapter memberRoleAdapter = this.adapter;
        Intrinsics.checkNotNull(memberRoleAdapter);
        return !Intrinsics.areEqual(data, memberRoleAdapter.getSelectedRoles());
    }

    private final void closeFragment() {
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this);
        }
    }

    private final AvatarGroupList.AvatarGroupEntry getMyGroupEntry() {
        ChatterID chatterID = getChatterID();
        if (!(chatterID instanceof ChatterID.ChatterIDGroup)) {
            return null;
        }
        try {
            return this.myGroupList.get().Groups.get(((ChatterID.ChatterIDGroup) chatterID).getUuid());
        } catch (SubscriptionData.DataNotReadyException e) {
            return null;
        }
    }

    public final long getMyGroupPowers() {
        AvatarGroupList.AvatarGroupEntry myGroupEntry = getMyGroupEntry();
        if (myGroupEntry != null) {
            return myGroupEntry.GroupPowers;
        }
        return 0L;
    }

    private final void onGroupRoleMemberList(UUID uuid) {
        if (getUserManager() == null || !(getChatterID() instanceof ChatterID.ChatterIDGroup) || this.MemberID == null) {
            return;
        }
        SubscriptionData<GroupManager.GroupMemberRolesQuery, Set<UUID>> subscriptionData = this.activeRoles;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        Subscribable<GroupManager.GroupMemberRolesQuery, Set<UUID>> groupMemberRoleList = userManager.getChatterList().getGroupManager().getGroupMemberRoleList();
        GroupManager.GroupMemberRolesQuery.Companion companion = GroupManager.GroupMemberRolesQuery.INSTANCE;
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        UUID uuid2 = this.MemberID;
        Intrinsics.checkNotNull(uuid2);
        subscriptionData.subscribe(groupMemberRoleList, companion.create(chatterUUID, uuid2, uuid));
    }

    private final void onMemberNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        String resolvedName = chatterNameRetriever.getResolvedName();
        if (Strings.isNullOrEmpty(resolvedName)) {
            setTitle(getString(R.string.name_loading_title), null);
        } else {
            setTitle(getString(R.string.member_roles_title_format, resolvedName), null);
        }
    }

    public final void updateUnsavedChanges() {
        boolean anyChanges = anyChanges();
        if (anyChanges != this.hasChanged) {
            this.hasChanged = anyChanges;
            if (this.undoMenuItem != null) {
                MenuItem menuItem = this.undoMenuItem;
                Intrinsics.checkNotNull(menuItem);
                menuItem.setVisible(this.hasChanged);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.BackButtonHandler
    public boolean onBackButtonPressed() {
        if (!anyChanges()) {
            return false;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setMessage(getString(R.string.save_changes_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMemberRolesFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GroupMemberRolesFragment.onBackButtonPressed$lambda$1(GroupMemberRolesFragment.this, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMemberRolesFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GroupMemberRolesFragment.onBackButtonPressed$lambda$2(GroupMemberRolesFragment.this, dialogInterface, i);
            }
        });
        builder.create().show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onBackButtonPressed$lambda$1(GroupMemberRolesFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        try {
            if (this$0.adapter != null && this$0.getUserManager() != null && (this$0.getChatterID() instanceof ChatterID.ChatterIDGroup)) {
                MemberRoleAdapter memberRoleAdapter = this$0.adapter;
                Intrinsics.checkNotNull(memberRoleAdapter);
                Set<UUID> selectedRoles = memberRoleAdapter.getSelectedRoles();
                Set<UUID> set = this$0.activeRoles.get();
                HashSet hashSet = new HashSet(selectedRoles);
                hashSet.removeAll(set);
                HashSet hashSet2 = new HashSet(set);
                hashSet2.removeAll(selectedRoles);
                SLModules modules = this$0.agentCircuit.get().getModules();
                Intrinsics.checkNotNull(modules);
                SLGroupManager groupManager = modules.getGroupManager();
                ChatterID chatterID = this$0.getChatterID();
                Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
                UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
                UUID uuid = this$0.MemberID;
                Intrinsics.checkNotNull(uuid);
                groupManager.RequestMemberRoleChanges(chatterUUID, uuid, hashSet, hashSet2);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
        }
        this$0.closeFragment();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onBackButtonPressed$lambda$2(GroupMemberRolesFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.cancel();
        this$0.closeFragment();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
        setShowChatterTitle(false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        menuInflater.inflate(R.menu.group_member_roles_menu, menu);
        this.undoMenuItem = menu.findItem(R.id.item_undo);
        MenuItem menuItem = this.undoMenuItem;
        Intrinsics.checkNotNull(menuItem);
        menuItem.setVisible(this.hasChanged);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.group_member_roles, viewGroup, false);
        if (this.adapter == null) {
            this.adapter = new MemberRoleAdapter();
        }
        ((ListView) inflate.findViewById(R.id.member_roles_list)).setAdapter((ListAdapter) this.adapter);
        ((ListView) inflate.findViewById(R.id.member_roles_list)).setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMemberRolesFragment$$ExternalSyntheticLambda2
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                GroupMemberRolesFragment.onCreateView$lambda$3(GroupMemberRolesFragment.this, adapterView, view, i, j);
            }
        });
        ((LoadingLayout) inflate.findViewById(R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$3(GroupMemberRolesFragment this$0, AdapterView adapterView, View view, int i, long j) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        MemberRoleAdapter memberRoleAdapter = this$0.adapter;
        GroupRoleDataReply.RoleData item = memberRoleAdapter != null ? memberRoleAdapter.getItem(i) : null;
        if (item != null) {
            MemberRoleAdapter memberRoleAdapter2 = this$0.adapter;
            Intrinsics.checkNotNull(memberRoleAdapter2);
            memberRoleAdapter2.toggleChecked(item.RoleID);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        if (this.adapter != null) {
            MemberRoleAdapter memberRoleAdapter = this.adapter;
            Intrinsics.checkNotNull(memberRoleAdapter);
            memberRoleAdapter.setData(this.groupRoles.getData(), this.activeRoles.getData());
        }
        try {
            if (getUserManager() != null) {
                AvatarGroupList.AvatarGroupEntry myGroupEntry = getMyGroupEntry();
                if (myGroupEntry == null) {
                    Debug.Printf("GroupMemberRoles: not my group", new Object[0]);
                    return;
                }
                Debug.Printf("GroupMemberRoles: my group powers are 0x%x", Long.valueOf(myGroupEntry.GroupPowers));
                if (this.groupTitles.isSubscribed()) {
                    return;
                }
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
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        if (menuItem.getItemId() == R.id.item_undo) {
            try {
                if (this.adapter != null) {
                    MemberRoleAdapter memberRoleAdapter = this.adapter;
                    Intrinsics.checkNotNull(memberRoleAdapter);
                    memberRoleAdapter.setData(this.groupRoles.get(), this.activeRoles.get());
                }
            } catch (SubscriptionData.DataNotReadyException e) {
            }
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        this.loadableMonitor.unsubscribeAll();
        if (this.memberNameRetriever != null) {
            ChatterNameRetriever chatterNameRetriever = this.memberNameRetriever;
            Intrinsics.checkNotNull(chatterNameRetriever);
            chatterNameRetriever.dispose();
            this.memberNameRetriever = null;
        }
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        this.MemberID = companion.getUUID(arguments.getString(MEMBER_ID_KEY));
        setTitle(getString(R.string.member_roles_title_default), null);
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDGroup)) {
            if (this.adapter != null) {
                MemberRoleAdapter memberRoleAdapter = this.adapter;
                Intrinsics.checkNotNull(memberRoleAdapter);
                memberRoleAdapter.setData(null, null);
                return;
            }
            return;
        }
        if (this.MemberID != null) {
            ChatterID.Companion companion2 = ChatterID.INSTANCE;
            UserManager userManager = getUserManager();
            Intrinsics.checkNotNull(userManager);
            this.memberNameRetriever = new ChatterNameRetriever(companion2.getUserChatterID(userManager.getUserID(), this.MemberID), new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMemberRolesFragment$$ExternalSyntheticLambda1
                @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever2) {
                    GroupMemberRolesFragment.onShowUser$lambda$4(GroupMemberRolesFragment.this, chatterNameRetriever2);
                }
            }, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        SubscriptionData<UUID, GroupRoleDataReply> subscriptionData = this.groupRoles;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData.subscribe(userManager2.getGroupRoles().getPool(), chatterUUID);
        SubscriptionData<UUID, GroupProfileReply> subscriptionData2 = this.groupProfile;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData2.subscribe(userManager3.getCachedGroupProfiles().getPool(), chatterUUID);
        SubscriptionData<UUID, AvatarGroupList> subscriptionData3 = this.myGroupList;
        UserManager userManager4 = getUserManager();
        Intrinsics.checkNotNull(userManager4);
        subscriptionData3.subscribe(userManager4.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, UUID> subscriptionData4 = this.groupRoleMemberList;
        UserManager userManager5 = getUserManager();
        Intrinsics.checkNotNull(userManager5);
        subscriptionData4.subscribe(userManager5.getChatterList().getGroupManager().getGroupRoleMembers(), chatterUUID);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onShowUser$lambda$4(GroupMemberRolesFragment this$0, ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        this$0.onMemberNameUpdated(chatterNameRetriever);
    }

    /* JADX INFO: compiled from: GroupMemberRolesFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMemberRolesFragment$Companion;", "", "()V", "MEMBER_ID_KEY", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID, UUID uuid) {
            Bundle makeSelection = ChatterFragment.INSTANCE.makeSelection(chatterID);
            if (uuid != null) {
                makeSelection.putString(GroupMemberRolesFragment.MEMBER_ID_KEY, uuid.toString());
            }
            return makeSelection;
        }
    }
}
