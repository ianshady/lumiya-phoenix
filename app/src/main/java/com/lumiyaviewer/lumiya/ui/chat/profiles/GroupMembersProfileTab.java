package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.GroupMember;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.GroupManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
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

/* JADX INFO: compiled from: GroupMembersProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000|\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 *2\u00020\u00012\u00020\u0002:\u0003*+,B\u0005¢\u0006\u0002\u0010\u0003J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018J\u000e\u0010\u0019\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018J\n\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0002J&\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\u0006\u0010\u001e\u001a\u00020\u001f2\b\u0010 \u001a\u0004\u0018\u00010!2\b\u0010\"\u001a\u0004\u0018\u00010#H\u0016J\u0010\u0010$\u001a\u00020\u00162\u0006\u0010%\u001a\u00020\bH\u0002J\b\u0010&\u001a\u00020\u0016H\u0016J\u0012\u0010'\u001a\u00020\u00162\b\u0010(\u001a\u0004\u0018\u00010)H\u0014R\u0014\u0010\u0004\u001a\b\u0018\u00010\u0005R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u000b\u001a\u0014\u0012\u0004\u0012\u00020\f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000e0\r0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00100\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00140\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab$GroupMemberListRecyclerAdapter;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "groupMemberList", "groupMembers", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupManager$GroupMembersQuery;", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/GroupMember;", "groupProfile", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myGroupList", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "addGroupRoleMember", "", "chatterIDUser", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "ejectGroupMember", "getMyGroupEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onGroupMemberList", "uuid", "onLoadableDataChanged", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "Companion", "GroupMemberListRecyclerAdapter", "GroupMemberViewHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupMembersProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String ROLE_TO_ADD_KEY = "roleToAdd";
    private GroupMemberListRecyclerAdapter adapter;
    private final SubscriptionData<UUID, UUID> groupMemberList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMembersProfileTab$$ExternalSyntheticLambda4
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            GroupMembersProfileTab.groupMemberList$lambda$0(GroupMembersProfileTab.this, (UUID) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<GroupManager.GroupMembersQuery, LazyList<GroupMember>> groupMembers = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupProfileReply> groupProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.groupMemberList, this.myGroupList, this.groupProfile, this.groupMembers).withOptionalLoadables(this.agentCircuit).withDataChangedListener(this);

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID, UUID uuid) {
        return INSTANCE.makeSelection(chatterID, uuid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void groupMemberList$lambda$0(GroupMembersProfileTab this$0, UUID uuid) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this$0.onGroupMemberList(uuid);
    }

    /* JADX INFO: compiled from: GroupMembersProfileTab.kt */
    @Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00030\u0001B\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u000f\u001a\u00020\bH\u0016J\u001c\u0010\u0010\u001a\u00020\u00112\n\u0010\u0012\u001a\u00060\u0002R\u00020\u00032\u0006\u0010\u0013\u001a\u00020\bH\u0016J\u001c\u0010\u0014\u001a\u00060\u0002R\u00020\u00032\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0013\u001a\u00020\bH\u0016J\u0014\u0010\u0017\u001a\u00020\u00112\n\u0010\u0012\u001a\u00060\u0002R\u00020\u0003H\u0016J\u0016\u0010\u0018\u001a\u00020\u00112\u000e\u0010\u0019\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nJ\u000e\u0010\u001a\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\bR\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab$GroupMemberListRecyclerAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab$GroupMemberViewHolder;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab;", "context", "Landroid/content/Context;", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab;Landroid/content/Context;)V", "cardSelectedColor", "", "data", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/GroupMember;", "layoutInflater", "Landroid/view/LayoutInflater;", "selectedPosition", "getItemCount", "onBindViewHolder", "", "groupMemberViewHolder", "i", "onCreateViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "onViewRecycled", "setData", "lazyList", "setSelectedPosition", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class GroupMemberListRecyclerAdapter extends RecyclerView.Adapter<GroupMemberViewHolder> {
        private final int cardSelectedColor;
        private LazyList<GroupMember> data;
        private final LayoutInflater layoutInflater;
        private int selectedPosition;
        final /* synthetic */ GroupMembersProfileTab this$0;

        public GroupMemberListRecyclerAdapter(GroupMembersProfileTab this$0, Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            this.this$0 = this$0;
            LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
            Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
            this.layoutInflater = layoutInflaterFrom;
            this.selectedPosition = -1;
            TypedValue typedValue = new TypedValue();
            context.getTheme().resolveAttribute(R.attr.CardViewDetailsBackground, typedValue, true);
            this.cardSelectedColor = typedValue.data;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            LazyList<GroupMember> lazyList = this.data;
            if (lazyList != null) {
                return lazyList.size();
            }
            return 0;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(GroupMemberViewHolder groupMemberViewHolder, int i) {
            Intrinsics.checkNotNullParameter(groupMemberViewHolder, "groupMemberViewHolder");
            LazyList<GroupMember> lazyList = this.data;
            if (lazyList == null || lazyList.isClosed() || i < 0 || i >= lazyList.size()) {
                return;
            }
            groupMemberViewHolder.bindToData(lazyList.get(i), i == this.selectedPosition);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public GroupMemberViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            GroupMembersProfileTab groupMembersProfileTab = this.this$0;
            View viewInflate = this.layoutInflater.inflate(R.layout.group_member_list_item, viewGroup, false);
            Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
            UserManager userManager = this.this$0.getUserManager();
            Intrinsics.checkNotNull(userManager);
            return new GroupMemberViewHolder(groupMembersProfileTab, viewInflate, userManager.getUserID(), this.cardSelectedColor);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onViewRecycled(GroupMemberViewHolder groupMemberViewHolder) {
            Intrinsics.checkNotNullParameter(groupMemberViewHolder, "groupMemberViewHolder");
            groupMemberViewHolder.recycle();
        }

        public final void setData(LazyList<GroupMember> lazyList) {
            this.data = lazyList;
            this.selectedPosition = -1;
            notifyDataSetChanged();
        }

        public final void setSelectedPosition(int i) {
            if (i != this.selectedPosition) {
                int i2 = this.selectedPosition;
                this.selectedPosition = i;
                if (i2 != -1) {
                    notifyItemChanged(i2);
                }
                if (i != -1) {
                    notifyItemChanged(i);
                }
            }
        }
    }

    /* JADX INFO: compiled from: GroupMembersProfileTab.kt */
    @Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0082\u0004\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003B\u001d\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0018\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010#2\u0006\u0010$\u001a\u00020%J\u0010\u0010&\u001a\u00020!2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010'\u001a\u00020!2\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\u0006\u0010(\u001a\u00020!R\u000e\u0010\u000b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006)"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab$GroupMemberViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "uuid", "Ljava/util/UUID;", "cardSelectedColor", "", "(Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab;Landroid/view/View;Ljava/util/UUID;I)V", "agentUUID", "boundChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "cardSelectedElevation", "", "cardView", "Landroidx/cardview/widget/CardView;", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "groupMemberChatButton", "Landroid/widget/Button;", "groupMemberEjectButton", "groupMemberProfileButton", "groupMemberRolesButton", "selectedLayout", "userNameTextView", "Landroid/widget/TextView;", "userOnlineStatusText", "userPicView", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "userTitleText", "bindToData", "", "groupMember", "Lcom/lumiyaviewer/lumiya/dao/GroupMember;", "z", "", "onChatterNameUpdated", "onClick", "recycle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class GroupMemberViewHolder extends RecyclerView.ViewHolder implements ChatterNameRetriever.OnChatterNameUpdated, View.OnClickListener {
        private final UUID agentUUID;
        private ChatterID.ChatterIDUser boundChatterID;
        private final int cardSelectedColor;
        private final float cardSelectedElevation;
        private final CardView cardView;
        private ChatterNameRetriever chatterNameRetriever;
        private final Button groupMemberChatButton;
        private final Button groupMemberEjectButton;
        private final Button groupMemberProfileButton;
        private final Button groupMemberRolesButton;
        private final View selectedLayout;
        final /* synthetic */ GroupMembersProfileTab this$0;
        private final TextView userNameTextView;
        private final TextView userOnlineStatusText;
        private final ChatterPicView userPicView;
        private final TextView userTitleText;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GroupMemberViewHolder(GroupMembersProfileTab this$0, View view, UUID uuid, int cardSelectedColor) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            this.this$0 = this$0;
            this.agentUUID = uuid;
            View viewFindViewById = view.findViewById(R.id.group_member_card_view);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.cardView = (CardView) viewFindViewById;
            View viewFindViewById2 = view.findViewById(R.id.group_member_chat_button);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.groupMemberChatButton = (Button) viewFindViewById2;
            View viewFindViewById3 = view.findViewById(R.id.group_member_eject_button);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.groupMemberEjectButton = (Button) viewFindViewById3;
            View viewFindViewById4 = view.findViewById(R.id.group_member_profile_button);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
            this.groupMemberProfileButton = (Button) viewFindViewById4;
            View viewFindViewById5 = view.findViewById(R.id.group_member_roles_button);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
            this.groupMemberRolesButton = (Button) viewFindViewById5;
            View viewFindViewById6 = view.findViewById(R.id.group_member_selected_layout);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
            this.selectedLayout = viewFindViewById6;
            View viewFindViewById7 = view.findViewById(R.id.userNameTextView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
            this.userNameTextView = (TextView) viewFindViewById7;
            View viewFindViewById8 = view.findViewById(R.id.userOnlineStatusText);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById8, "findViewById(...)");
            this.userOnlineStatusText = (TextView) viewFindViewById8;
            View viewFindViewById9 = view.findViewById(R.id.userPicView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById9, "findViewById(...)");
            this.userPicView = (ChatterPicView) viewFindViewById9;
            View viewFindViewById10 = view.findViewById(R.id.userTitleText);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById10, "findViewById(...)");
            this.userTitleText = (TextView) viewFindViewById10;
            this.cardSelectedElevation = this.cardView.getCardElevation();
            this.cardSelectedColor = cardSelectedColor;
            this.cardView.setOnClickListener(this);
            this.groupMemberChatButton.setOnClickListener(this);
            this.groupMemberProfileButton.setOnClickListener(this);
            this.groupMemberRolesButton.setOnClickListener(this);
            this.groupMemberEjectButton.setOnClickListener(this);
        }

        public final void bindToData(GroupMember groupMember, boolean z) {
            ChatterID.ChatterIDUser userChatterID = groupMember != null ? ChatterID.INSTANCE.getUserChatterID(this.agentUUID, groupMember.getUserID()) : null;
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
            this.userTitleText.setText(groupMember != null ? groupMember.getTitle() : null);
            this.userOnlineStatusText.setText(groupMember != null ? groupMember.getOnlineStatus() : null);
            if (z) {
                this.cardView.setCardElevation(this.cardSelectedElevation);
                this.cardView.setCardBackgroundColor(this.cardSelectedColor);
            } else {
                this.cardView.setCardElevation(0.0f);
                this.cardView.setCardBackgroundColor(0);
            }
            this.selectedLayout.setVisibility(z ? 0 : 8);
            AvatarGroupList.AvatarGroupEntry myGroupEntry = this.this$0.getMyGroupEntry();
            this.groupMemberEjectButton.setVisibility((myGroupEntry == null || (myGroupEntry.GroupPowers & 4) == 0) ? 8 : 0);
            this.groupMemberRolesButton.setVisibility(myGroupEntry == null ? 8 : 0);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
        public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
            this.userNameTextView.setText(chatterNameRetriever.getResolvedName());
            this.userPicView.setChatterID(chatterNameRetriever.getChatterID(), chatterNameRetriever.getResolvedName());
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            FragmentActivity activity;
            Intrinsics.checkNotNullParameter(view, "view");
            switch (view.getId()) {
                case R.id.group_member_card_view /* com.lumiyaviewer.lumiya.R.id.group_member_card_view */:
                    Bundle arguments = this.this$0.getArguments();
                    Intrinsics.checkNotNull(arguments);
                    if (!arguments.containsKey(GroupMembersProfileTab.ROLE_TO_ADD_KEY)) {
                        if (this.this$0.adapter != null) {
                            GroupMemberListRecyclerAdapter groupMemberListRecyclerAdapter = this.this$0.adapter;
                            Intrinsics.checkNotNull(groupMemberListRecyclerAdapter);
                            groupMemberListRecyclerAdapter.setSelectedPosition(getAdapterPosition());
                        }
                    } else if (this.boundChatterID != null) {
                        GroupMembersProfileTab groupMembersProfileTab = this.this$0;
                        ChatterID.ChatterIDUser chatterIDUser = this.boundChatterID;
                        Intrinsics.checkNotNull(chatterIDUser);
                        groupMembersProfileTab.addGroupRoleMember(chatterIDUser);
                    }
                    break;
                case R.id.group_member_chat_button /* com.lumiyaviewer.lumiya.R.id.group_member_chat_button */:
                    if (this.boundChatterID != null) {
                        DetailsActivity.INSTANCE.showDetails(this.this$0.getActivity(), ChatFragmentActivityFactory.INSTANCE.getInstance(), ChatFragment.INSTANCE.makeSelection(this.boundChatterID));
                    }
                    break;
                case R.id.group_member_eject_button /* com.lumiyaviewer.lumiya.R.id.group_member_eject_button */:
                    if (this.boundChatterID != null) {
                        GroupMembersProfileTab groupMembersProfileTab2 = this.this$0;
                        ChatterID.ChatterIDUser chatterIDUser2 = this.boundChatterID;
                        Intrinsics.checkNotNull(chatterIDUser2);
                        groupMembersProfileTab2.ejectGroupMember(chatterIDUser2);
                    }
                    break;
                case R.id.group_member_profile_button /* com.lumiyaviewer.lumiya.R.id.group_member_profile_button */:
                    FragmentActivity activity2 = this.this$0.getActivity();
                    if (activity2 != null) {
                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity2, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(this.boundChatterID));
                    }
                    break;
                case R.id.group_member_roles_button /* com.lumiyaviewer.lumiya.R.id.group_member_roles_button */:
                    if (this.boundChatterID != null && (activity = this.this$0.getActivity()) != null) {
                        GroupMemberRolesFragment.Companion companion = GroupMemberRolesFragment.INSTANCE;
                        ChatterID chatterID = this.this$0.getChatterID();
                        ChatterID.ChatterIDUser chatterIDUser3 = this.boundChatterID;
                        Intrinsics.checkNotNull(chatterIDUser3);
                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupMemberRolesFragment.class, companion.makeSelection(chatterID, chatterIDUser3.getUuid()));
                        break;
                    }
                    break;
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

    public final void addGroupRoleMember(final ChatterID.ChatterIDUser chatterIDUser) {
        Intrinsics.checkNotNullParameter(chatterIDUser, "chatterIDUser");
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        final UUID uuid = companion.getUUID(arguments.getString(ROLE_TO_ADD_KEY));
        if (uuid != null) {
            new AlertDialog.Builder(requireContext()).setTitle(R.string.add_role_member_confirm).setPositiveButton(R.string.yes_add_button, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMembersProfileTab$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    GroupMembersProfileTab.addGroupRoleMember$lambda$1(GroupMembersProfileTab.this, uuid, chatterIDUser, dialogInterface, i);
                }
            }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMembersProfileTab$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            }).create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void addGroupRoleMember$lambda$1(GroupMembersProfileTab this$0, UUID $uuid, ChatterID.ChatterIDUser chatterIDUser, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterIDUser, "$chatterIDUser");
        try {
            SLModules modules = this$0.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            SLGroupManager groupManager = modules.getGroupManager();
            UUID uuid = this$0.groupProfile.get().GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            groupManager.AddMemberToRole(uuid, $uuid, chatterIDUser.getUuid());
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
        dialogInterface.dismiss();
        FragmentActivity activity = this$0.getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this$0);
        }
    }

    public final void ejectGroupMember(final ChatterID.ChatterIDUser chatterIDUser) {
        Intrinsics.checkNotNullParameter(chatterIDUser, "chatterIDUser");
        new AlertDialog.Builder(requireContext()).setTitle(R.string.eject_member_confirm).setPositiveButton(R.string.yes_eject_button, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMembersProfileTab$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GroupMembersProfileTab.ejectGroupMember$lambda$3(GroupMembersProfileTab.this, chatterIDUser, dialogInterface, i);
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMembersProfileTab$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void ejectGroupMember$lambda$3(GroupMembersProfileTab this$0, ChatterID.ChatterIDUser chatterIDUser, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterIDUser, "$chatterIDUser");
        try {
            SLModules modules = this$0.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            SLGroupManager groupManager = modules.getGroupManager();
            UUID uuid = this$0.groupProfile.get().GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            groupManager.RequestEjectFromGroup(uuid, chatterIDUser.getUuid());
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
        dialogInterface.dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final AvatarGroupList.AvatarGroupEntry getMyGroupEntry() {
        try {
            return this.myGroupList.get().Groups.get(this.groupProfile.get().GroupData_Field.GroupID);
        } catch (SubscriptionData.DataNotReadyException e) {
            return null;
        }
    }

    private final void onGroupMemberList(UUID uuid) {
        Debug.Printf("GroupMemberList: got dataset ID = %s", uuid);
        if (getUserManager() == null || !(getChatterID() instanceof ChatterID.ChatterIDGroup)) {
            return;
        }
        SubscriptionData<GroupManager.GroupMembersQuery, LazyList<GroupMember>> subscriptionData = this.groupMembers;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        Subscribable<GroupManager.GroupMembersQuery, LazyList<GroupMember>> groupMembersList = userManager.getChatterList().getGroupManager().getGroupMembersList();
        GroupManager.GroupMembersQuery.Companion companion = GroupManager.GroupMembersQuery.INSTANCE;
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
        subscriptionData.subscribe(groupMembersList, companion.create(((ChatterID.ChatterIDGroup) chatterID).getUuid(), uuid));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.group_profile_tab_members, viewGroup, false);
        ((LoadingLayout) inflate.findViewById(R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        this.adapter = new GroupMemberListRecyclerAdapter(this, contextRequireContext);
        ((RecyclerView) inflate.findViewById(R.id.group_profile_members_list)).setAdapter(this.adapter);
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_member_list_error));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        return inflate;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        if (this.adapter != null) {
            GroupMemberListRecyclerAdapter groupMemberListRecyclerAdapter = this.adapter;
            Intrinsics.checkNotNull(groupMemberListRecyclerAdapter);
            groupMemberListRecyclerAdapter.setData(this.groupMembers.getData());
            GroupMemberListRecyclerAdapter groupMemberListRecyclerAdapter2 = this.adapter;
            Intrinsics.checkNotNull(groupMemberListRecyclerAdapter2);
            groupMemberListRecyclerAdapter2.notifyDataSetChanged();
        }
        LazyList<GroupMember> data = this.groupMembers.getData();
        this.loadableMonitor.setEmptyMessage(data != null && data.isEmpty(), getString(R.string.no_public_group_members));
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        this.loadableMonitor.unsubscribeAll();
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDGroup)) {
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        Debug.Printf("GroupMemberList: subscribing for group %s", chatterUUID);
        this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, GroupProfileReply> subscriptionData = this.groupProfile;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getCachedGroupProfiles().getPool(), chatterUUID);
        SubscriptionData<UUID, AvatarGroupList> subscriptionData2 = this.myGroupList;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData2.subscribe(userManager2.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, UUID> subscriptionData3 = this.groupMemberList;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData3.subscribe(userManager3.getChatterList().getGroupManager().getGroupMembers(), chatterUUID);
    }

    /* JADX INFO: compiled from: GroupMembersProfileTab.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMembersProfileTab$Companion;", "", "()V", "ROLE_TO_ADD_KEY", "", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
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
                makeSelection.putString(GroupMembersProfileTab.ROLE_TO_ADD_KEY, uuid.toString());
            }
            return makeSelection;
        }
    }
}
