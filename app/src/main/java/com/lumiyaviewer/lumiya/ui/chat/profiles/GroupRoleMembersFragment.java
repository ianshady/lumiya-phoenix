package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.GroupRoleMember;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import de.greenrobot.dao.query.LazyList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupRoleMembersFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0090\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 02\u00020\u00012\u00020\u0002:\u0003012B\u0005¢\u0006\u0002\u0010\u0003J\n\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0002J\b\u0010\u001c\u001a\u00020\u001dH\u0002J&\u0010\u001e\u001a\u0004\u0018\u00010\u001f2\u0006\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010#2\b\u0010$\u001a\u0004\u0018\u00010%H\u0016J\u0010\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020\u0005H\u0002J\b\u0010)\u001a\u00020'H\u0016J\u0012\u0010*\u001a\u00020'2\b\u0010+\u001a\u0004\u0018\u00010,H\u0014J\u000e\u0010-\u001a\u00020'2\u0006\u0010.\u001a\u00020/R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0018\u00010\u0007R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u000e0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00110\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00150\tX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0016\u001a\u0014\u0012\u0004\u0012\u00020\u0017\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00190\u00180\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "RoleID", "Ljava/util/UUID;", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment$MemberListAdapter;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "canAddMembers", "", "groupProfile", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoleMemberList", "groupTitles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myGroupList", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "roleMembers", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupRoleMembersQuery;", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMember;", "getMyGroupEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "getMyGroupPowers", "", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onGroupRoleMemberList", "", "uuid", "onLoadableDataChanged", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "removeMemberFromRole", "chatterIDUser", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "Companion", "MemberListAdapter", "MemberViewHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupRoleMembersFragment extends ChatterFragment implements LoadableMonitor.OnLoadableDataChangedListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String ROLE_ID_KEY = "role_id";
    private UUID RoleID;
    private MemberListAdapter adapter;
    private boolean canAddMembers;
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupProfileReply> groupProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupTitlesReply> groupTitles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, UUID> groupRoleMemberList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleMembersFragment$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            GroupRoleMembersFragment.groupRoleMemberList$lambda$0(GroupRoleMembersFragment.this, (UUID) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<GroupManager.GroupRoleMembersQuery, LazyList<GroupRoleMember>> roleMembers = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.groupRoleMemberList, this.myGroupList, this.groupProfile, this.roleMembers).withOptionalLoadables(this.agentCircuit, this.groupTitles).withDataChangedListener(this);

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID, UUID uuid) {
        return INSTANCE.makeSelection(chatterID, uuid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void groupRoleMemberList$lambda$0(GroupRoleMembersFragment this$0, UUID uuid) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this$0.onGroupRoleMemberList(uuid);
    }

    /* JADX INFO: compiled from: GroupRoleMembersFragment.kt */
    @Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0082\u0004\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00030\u0001B\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\u001c\u0010\u0011\u001a\u00020\u00122\n\u0010\u0013\u001a\u00060\u0002R\u00020\u00032\u0006\u0010\u0014\u001a\u00020\u0010H\u0016J\u001c\u0010\u0015\u001a\u00060\u0002R\u00020\u00032\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0014\u001a\u00020\u0010H\u0016J\u0014\u0010\u0018\u001a\u00020\u00122\n\u0010\u0013\u001a\u00060\u0002R\u00020\u0003H\u0016J&\u0010\u0019\u001a\u00020\u00122\u000e\u0010\u001a\u001a\n\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b2\u0006\u0010\u001b\u001a\u00020\b2\u0006\u0010\u001c\u001a\u00020\bR\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment$MemberListAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment$MemberViewHolder;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment;", "context", "Landroid/content/Context;", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment;Landroid/content/Context;)V", "canDeleteMembers", "", "canDeleteMyself", "data", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMember;", "layoutInflater", "Landroid/view/LayoutInflater;", "getItemCount", "", "onBindViewHolder", "", "memberViewHolder", "i", "onCreateViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "onViewRecycled", "setData", "lazyList", "z", "z2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class MemberListAdapter extends RecyclerView.Adapter<MemberViewHolder> {
        private boolean canDeleteMembers;
        private boolean canDeleteMyself;
        private LazyList<GroupRoleMember> data;
        private final LayoutInflater layoutInflater;
        final /* synthetic */ GroupRoleMembersFragment this$0;

        public MemberListAdapter(GroupRoleMembersFragment this$0, Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            this.this$0 = this$0;
            LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
            Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
            this.layoutInflater = layoutInflaterFrom;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            LazyList<GroupRoleMember> lazyList = this.data;
            if (lazyList != null) {
                return lazyList.size();
            }
            return 0;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(MemberViewHolder memberViewHolder, int i) {
            Intrinsics.checkNotNullParameter(memberViewHolder, "memberViewHolder");
            LazyList<GroupRoleMember> lazyList = this.data;
            if (lazyList == null || i < 0 || i >= lazyList.size()) {
                return;
            }
            memberViewHolder.bindToData(lazyList.get(i), this.canDeleteMembers, this.canDeleteMyself);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public MemberViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            GroupRoleMembersFragment groupRoleMembersFragment = this.this$0;
            View viewInflate = this.layoutInflater.inflate(R.layout.group_role_member_list_item, viewGroup, false);
            Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
            UserManager userManager = this.this$0.getUserManager();
            Intrinsics.checkNotNull(userManager);
            return new MemberViewHolder(groupRoleMembersFragment, viewInflate, userManager.getUserID());
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onViewRecycled(MemberViewHolder memberViewHolder) {
            Intrinsics.checkNotNullParameter(memberViewHolder, "memberViewHolder");
            memberViewHolder.recycle();
        }

        public final void setData(LazyList<GroupRoleMember> lazyList, boolean z, boolean z2) {
            this.data = lazyList;
            this.canDeleteMembers = z;
            this.canDeleteMyself = z2;
            notifyDataSetChanged();
        }
    }

    /* JADX INFO: compiled from: GroupRoleMembersFragment.kt */
    @Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0082\u0004\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003B\u0015\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ \u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\r2\u0006\u0010\u001b\u001a\u00020\rJ\u0010\u0010\u001c\u001a\u00020\u00172\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u001d\u001a\u00020\u00172\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\u0006\u0010\u001e\u001a\u00020\u0017R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment$MemberViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment;Landroid/view/View;Ljava/util/UUID;)V", "agentUUID", "boundChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "canDelete", "", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "roleMemberRemoveButton", "Landroid/widget/ImageButton;", "userNameTextView", "Landroid/widget/TextView;", "userPicView", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "bindToData", "", "groupRoleMember", "Lcom/lumiyaviewer/lumiya/dao/GroupRoleMember;", "z", "z2param", "onChatterNameUpdated", "onClick", "recycle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class MemberViewHolder extends RecyclerView.ViewHolder implements ChatterNameRetriever.OnChatterNameUpdated, View.OnClickListener {
        private final UUID agentUUID;
        private ChatterID.ChatterIDUser boundChatterID;
        private boolean canDelete;
        private ChatterNameRetriever chatterNameRetriever;
        private final ImageButton roleMemberRemoveButton;
        final /* synthetic */ GroupRoleMembersFragment this$0;
        private final TextView userNameTextView;
        private final ChatterPicView userPicView;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public MemberViewHolder(GroupRoleMembersFragment this$0, View view, UUID uuid) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            this.this$0 = this$0;
            this.agentUUID = uuid;
            View viewFindViewById = view.findViewById(R.id.role_member_remove_button);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.roleMemberRemoveButton = (ImageButton) viewFindViewById;
            View viewFindViewById2 = view.findViewById(R.id.userNameTextView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.userNameTextView = (TextView) viewFindViewById2;
            View viewFindViewById3 = view.findViewById(R.id.userPicView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.userPicView = (ChatterPicView) viewFindViewById3;
            this.roleMemberRemoveButton.setOnClickListener(this);
        }

        public final void bindToData(GroupRoleMember groupRoleMember, boolean z, boolean z2param) {
            boolean z2 = z2param;
            ChatterID.ChatterIDUser userChatterID = groupRoleMember != null ? ChatterID.INSTANCE.getUserChatterID(this.agentUUID, groupRoleMember.getUserID()) : null;
            if (!Objects.equal(userChatterID, this.boundChatterID)) {
                if (this.chatterNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever = this.chatterNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever);
                    chatterNameRetriever.dispose();
                    this.chatterNameRetriever = null;
                }
                this.userNameTextView.setText((CharSequence) null);
                this.boundChatterID = userChatterID;
                if (userChatterID == null) {
                    this.userPicView.setChatterID(null, null);
                } else {
                    this.chatterNameRetriever = new ChatterNameRetriever(this.boundChatterID, this, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
                    ChatterNameRetriever chatterNameRetriever2 = this.chatterNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever2);
                    this.userPicView.setChatterID(userChatterID, chatterNameRetriever2.getResolvedName());
                }
            }
            if (z) {
                z2 = true;
            } else {
                UUID uuid = this.agentUUID;
                ChatterID.ChatterIDUser chatterIDUser = this.boundChatterID;
                Intrinsics.checkNotNull(chatterIDUser);
                if (!uuid.equals(chatterIDUser.getUuid())) {
                    z2 = false;
                }
            }
            this.canDelete = z2;
            this.roleMemberRemoveButton.setVisibility(this.canDelete ? 0 : 8);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
        public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
            this.userNameTextView.setText(chatterNameRetriever.getResolvedName());
            this.userPicView.setChatterID(chatterNameRetriever.getChatterID(), chatterNameRetriever.getResolvedName());
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            if (view.getId() == R.id.role_member_remove_button && this.boundChatterID != null && this.canDelete) {
                GroupRoleMembersFragment groupRoleMembersFragment = this.this$0;
                ChatterID.ChatterIDUser chatterIDUser = this.boundChatterID;
                Intrinsics.checkNotNull(chatterIDUser);
                groupRoleMembersFragment.removeMemberFromRole(chatterIDUser);
            }
        }

        public final void recycle() {
            if (this.chatterNameRetriever != null) {
                ChatterNameRetriever chatterNameRetriever = this.chatterNameRetriever;
                Intrinsics.checkNotNull(chatterNameRetriever);
                chatterNameRetriever.dispose();
                this.chatterNameRetriever = null;
            }
            this.boundChatterID = null;
            this.userPicView.setChatterID(null, null);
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

    private final long getMyGroupPowers() {
        AvatarGroupList.AvatarGroupEntry myGroupEntry = getMyGroupEntry();
        if (myGroupEntry != null) {
            return myGroupEntry.GroupPowers;
        }
        return 0L;
    }

    private final void onGroupRoleMemberList(UUID uuid) {
        if (getUserManager() == null || !(getChatterID() instanceof ChatterID.ChatterIDGroup) || this.RoleID == null) {
            return;
        }
        SubscriptionData<GroupManager.GroupRoleMembersQuery, LazyList<GroupRoleMember>> subscriptionData = this.roleMembers;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        Subscribable<GroupManager.GroupRoleMembersQuery, LazyList<GroupRoleMember>> groupRoleMemberList = userManager.getChatterList().getGroupManager().getGroupRoleMemberList();
        GroupManager.GroupRoleMembersQuery.Companion companion = GroupManager.GroupRoleMembersQuery.INSTANCE;
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        UUID uuid2 = this.RoleID;
        Intrinsics.checkNotNull(uuid2);
        subscriptionData.subscribe(groupRoleMemberList, companion.create(chatterUUID, uuid2, uuid));
    }

    public final void removeMemberFromRole(final ChatterID.ChatterIDUser chatterIDUser) {
        Intrinsics.checkNotNullParameter(chatterIDUser, "chatterIDUser");
        new AlertDialog.Builder(requireContext()).setTitle(R.string.remove_member_from_role_confirm).setPositiveButton(R.string.yes_remove, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleMembersFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GroupRoleMembersFragment.removeMemberFromRole$lambda$1(GroupRoleMembersFragment.this, chatterIDUser, dialogInterface, i);
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleMembersFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void removeMemberFromRole$lambda$1(GroupRoleMembersFragment this$0, ChatterID.ChatterIDUser chatterIDUser, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterIDUser, "$chatterIDUser");
        try {
            SLModules modules = this$0.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            SLGroupManager groupManager = modules.getGroupManager();
            UUID uuid = this$0.groupProfile.get().GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            UUID uuid2 = this$0.RoleID;
            Intrinsics.checkNotNull(uuid2);
            groupManager.RemoveMemberFromRole(uuid, uuid2, chatterIDUser.getUuid());
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
        dialogInterface.dismiss();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.group_profile_role_members, viewGroup, false);
        ((LoadingLayout) inflate.findViewById(R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        inflate.findViewById(R.id.add_role_member_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleMembersFragment$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupRoleMembersFragment.onCreateView$lambda$3(GroupRoleMembersFragment.this, view);
            }
        });
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        this.adapter = new MemberListAdapter(this, contextRequireContext);
        ((RecyclerView) inflate.findViewById(R.id.group_profile_role_members_list)).setAdapter(this.adapter);
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$3(GroupRoleMembersFragment this$0, View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.canAddMembers && (activity = this$0.getActivity()) != null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupMembersProfileTab.class, GroupMembersProfileTab.INSTANCE.makeSelection(this$0.getChatterID(), this$0.RoleID));
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        GroupTitlesReply data;
        boolean z2;
        boolean zEquals;
        boolean z3 = true;
        UserManager userManager = getUserManager();
        AvatarGroupList.AvatarGroupEntry myGroupEntry = getMyGroupEntry();
        if (userManager != null && myGroupEntry != null && !this.groupTitles.isSubscribed()) {
            SubscriptionData<UUID, GroupTitlesReply> subscriptionData = this.groupTitles;
            Subscribable<UUID, GroupTitlesReply> pool = userManager.getGroupTitles().getPool();
            UUID uuid = myGroupEntry.GroupID;
            Intrinsics.checkNotNull(uuid);
            subscriptionData.subscribe(pool, uuid);
        }
        this.canAddMembers = false;
        long myGroupPowers = getMyGroupPowers();
        if ((256 & myGroupPowers) != 0) {
            this.canAddMembers = true;
        } else if ((128 & myGroupPowers) != 0 && (data = this.groupTitles.getData()) != null) {
            boolean z = false;
            for (GroupTitlesReply.GroupData groupData : data.GroupData_Fields) {
                UUID uuid2 = groupData.RoleID;
                Intrinsics.checkNotNull(uuid2);
                if (uuid2.equals(this.RoleID)) {
                    z = true;
                    break;
                }
            }
            if (z) {
                this.canAddMembers = true;
            }
        }
        if ((512 & myGroupPowers) != 0) {
            GroupProfileReply data2 = this.groupProfile.getData();
            if (data2 == null || this.RoleID == null) {
                zEquals = false;
            } else {
                UUID uuid3 = this.RoleID;
                Intrinsics.checkNotNull(uuid3);
                zEquals = uuid3.equals(data2.GroupData_Field.OwnerRole);
            }
            if (zEquals) {
                z2 = false;
            } else {
                z2 = true;
                z3 = false;
            }
        } else {
            z3 = false;
            z2 = false;
        }
        View view = getView();
        if (view != null) {
            view.findViewById(R.id.add_role_member_button).setVisibility(this.canAddMembers ? 0 : 8);
        }
        if (this.adapter != null) {
            MemberListAdapter memberListAdapter = this.adapter;
            Intrinsics.checkNotNull(memberListAdapter);
            memberListAdapter.setData(this.roleMembers.getData(), z2, z3);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        this.loadableMonitor.unsubscribeAll();
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        this.RoleID = companion.getUUID(arguments.getString(ROLE_ID_KEY));
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDGroup)) {
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        Debug.Printf("GroupRoleMemberList: subscribing for group %s", chatterUUID);
        this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, GroupProfileReply> subscriptionData = this.groupProfile;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getCachedGroupProfiles().getPool(), chatterUUID);
        SubscriptionData<UUID, AvatarGroupList> subscriptionData2 = this.myGroupList;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData2.subscribe(userManager2.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, UUID> subscriptionData3 = this.groupRoleMemberList;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData3.subscribe(userManager3.getChatterList().getGroupManager().getGroupRoleMembers(), chatterUUID);
    }

    /* JADX INFO: compiled from: GroupRoleMembersFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleMembersFragment$Companion;", "", "()V", "ROLE_ID_KEY", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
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
                makeSelection.putString(GroupRoleMembersFragment.ROLE_ID_KEY, uuid.toString());
            }
            return makeSelection;
        }
    }
}
