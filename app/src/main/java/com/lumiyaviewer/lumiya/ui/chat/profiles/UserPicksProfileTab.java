package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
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
import com.google.common.base.Optional;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPicksReply;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoReply;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.AvatarPickKey;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserPicksProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0082\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u0001,B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J&\u0010\u0010\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0016H\u0016J\b\u0010\u0017\u001a\u00020\rH\u0016J8\u0010\u0018\u001a\u00020\r2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020 H\u0002J,\u0010$\u001a\u00020\r2\n\u0010%\u001a\u0006\u0012\u0002\b\u00030&2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010'\u001a\u00020(H\u0002J\u0012\u0010)\u001a\u00020\r2\b\u0010*\u001a\u0004\u0018\u00010+H\u0014R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserPicksProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "avatarPicks", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPicksReply;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "picksAdapter", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserPicksProfileTab$PicksAdapter;", "onAddNewPick", "", "view", "Landroid/view/View;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onLoadableDataChanged", "onPickCreated", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "str", "", ParcelPropertiesFragment.PARCEL_DATA_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "i", "", "dialogInterface", "Landroid/content/DialogInterface;", "i2", "onPickItemClick", "adapterView", "Landroid/widget/AdapterView;", "j", "", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "PicksAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserPicksProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private final SubscriptionData<UUID, AvatarPicksReply> avatarPicks = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.avatarPicks).withDataChangedListener(this);
    private PicksAdapter picksAdapter;

    /* JADX INFO: compiled from: UserPicksProfileTab.kt */
    @Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\t\u001a\u00020\nH\u0016J\u0012\u0010\u000b\u001a\u0004\u0018\u00010\f2\u0006\u0010\r\u001a\u00020\nH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\r\u001a\u00020\nH\u0016J\"\u0010\u0010\u001a\u00020\u00112\u0006\u0010\r\u001a\u00020\n2\b\u0010\u0012\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\bR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserPicksProfileTab$PicksAdapter;", "Landroid/widget/BaseAdapter;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "inflater", "Landroid/view/LayoutInflater;", "picksReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPicksReply;", "getCount", "", "getItem", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPicksReply$Data;", "i", "getItemId", "", "getView", "Landroid/view/View;", "view", "viewGroup", "Landroid/view/ViewGroup;", "hasStableIds", "", "setData", "", "avatarPicksReply", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class PicksAdapter extends BaseAdapter {
        private final LayoutInflater inflater;
        private AvatarPicksReply picksReply;
        /* BUILD 9.69: per-pick info subscriptions for
         * thumbnails. The list reply carries no
         * SnapshotID; pickinforequest per pick is the
         * only route (Firestorm does the same). The
         * pool caches persistently and rate-limits to
         * 3 in flight, so subscribing all picks up
         * front is safe; texture fetch happens only
         * on row bind. */
        private UserManager userManager;
        private UUID ownerUUID;
        private final Map<AvatarPickKey,
                SubscriptionData<AvatarPickKey,
                        PickInfoReply>> pickInfos =
                new HashMap<>();
        private final Map<UUID, UUID> snapshots =
                new HashMap<>();

        public final void setOwner(UserManager um,
                UUID owner) {
            if (um != this.userManager
                    || (owner == null
                            ? this.ownerUUID != null
                            : !owner.equals(
                                    this.ownerUUID))) {
                unsubscribeAll();
                this.snapshots.clear();
            }
            this.userManager = um;
            this.ownerUUID = owner;
            syncSubscriptions();
        }

        public final void unsubscribeAll() {
            for (SubscriptionData<AvatarPickKey,
                    PickInfoReply> sub
                    : this.pickInfos.values()) {
                sub.unsubscribe();
            }
            this.pickInfos.clear();
        }

        public final void revalidateAll() {
            if (this.userManager == null) {
                return;
            }
            for (AvatarPickKey key
                    : this.pickInfos.keySet()) {
                this.userManager.getAvatarPickInfos()
                        .requestUpdate(key);
            }
        }

        private void syncSubscriptions() {
            if (this.userManager == null
                    || this.ownerUUID == null
                    || this.picksReply == null) {
                return;
            }
            Set<AvatarPickKey> wanted = new HashSet<>();
            for (AvatarPicksReply.Data data
                    : this.picksReply.Data_Fields) {
                if (data.PickID != null) {
                    wanted.add(new AvatarPickKey(
                            this.ownerUUID, data.PickID));
                }
            }
            /* Deleted picks: unsubscribe. */
            Set<AvatarPickKey> stale =
                    new HashSet<>(this.pickInfos.keySet());
            stale.removeAll(wanted);
            for (AvatarPickKey key : stale) {
                this.pickInfos.remove(key).unsubscribe();
                this.snapshots.remove(key.pickID);
            }
            for (final AvatarPickKey key : wanted) {
                if (this.pickInfos.containsKey(key)) {
                    continue;
                }
                SubscriptionData<AvatarPickKey,
                        PickInfoReply> sub =
                        new SubscriptionData<>(
                                UIThreadExecutor.INSTANCE
                                        .getInstance(),
                                new Subscription.OnData<
                                        PickInfoReply>() {
                    @Override public void onData(
                            PickInfoReply reply) {
                        if (reply != null
                                && reply.Data_Field != null) {
                            snapshots.put(key.pickID,
                                    reply.Data_Field
                                            .SnapshotID);
                            notifyDataSetChanged();
                        }
                    }
                });
                this.pickInfos.put(key, sub);
                sub.subscribe(this.userManager
                        .getAvatarPickInfos().getPool(),
                        key);
            }
        }

        public PicksAdapter(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
            Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
            this.inflater = layoutInflaterFrom;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            AvatarPicksReply reply = this.picksReply;
            if (reply != null) {
                return reply.Data_Fields.size();
            }
            return 0;
        }

        @Override // android.widget.Adapter
        public AvatarPicksReply.Data getItem(int i) {
            AvatarPicksReply reply = this.picksReply;
            if (reply == null || i < 0 || i >= reply.Data_Fields.size()) {
                return null;
            }
            return reply.Data_Fields.get(i);
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            View convertView;
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            if (view == null) {
                convertView = this.inflater.inflate(com.lumiyaviewer.lumiya.phoenix.R.layout.profile_pick_list_item, viewGroup, false);
                Intrinsics.checkNotNullExpressionValue(convertView, "inflate(...)");
            } else {
                convertView = view;
            }
            AvatarPicksReply.Data item = getItem(i);
            if (item != null) {
                View viewFindViewById = convertView.findViewById(R.id.text1);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById).setText(SLMessage.INSTANCE.stringFromVariableUTF(item.PickName));
            }
            /* BUILD 9.69 recycling discipline: bind the
             * thumbnail every call, unconditionally.
             * Unknown/zero snapshot = setAssetID(null),
             * which cancels the previous row's load, so
             * a recycled row can never show the
             * previous pick's image. */
            View thumbView = convertView.findViewById(
                    com.lumiyaviewer.lumiya.phoenix.R.id
                            .pick_thumbnail);
            if (thumbView instanceof ImageAssetView) {
                ImageAssetView thumb =
                        (ImageAssetView) thumbView;
                thumb.setShowPlaceholderText(false);
                UUID snapshot = item != null
                        ? this.snapshots.get(item.PickID)
                        : null;
                thumb.setAssetID(snapshot);
            }
            return convertView;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return false;
        }

        public final void setData(AvatarPicksReply avatarPicksReply) {
            this.picksReply = avatarPicksReply;
            syncSubscriptions();
            notifyDataSetChanged();
        }
    }

    public void onAddNewPick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        UserManager um = getUserManager();
        if (um == null || !(getChatterID() instanceof ChatterID.ChatterIDUser)) {
            return;
        }
        CurrentLocationInfo currentLocationInfoSnapshot = um.getCurrentLocationInfoSnapshot();
        final ParcelData parcelData = currentLocationInfoSnapshot != null ? currentLocationInfoSnapshot.getParcelDataValue() : null;
        final SLAgentCircuit activeAgentCircuit = um.getActiveAgentCircuit();
        if (parcelData == null || activeAgentCircuit == null) {
            return;
        }
        PicksAdapter picksAdapter = this.picksAdapter;
        final int count = picksAdapter != null ? picksAdapter.getCount() : 0;
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        final String str = (String) Optional.fromNullable(Strings.emptyToNull(parcelData.getName())).or(getString(com.lumiyaviewer.lumiya.phoenix.R.string.name_loading_title));
        builder.setMessage(getString(com.lumiyaviewer.lumiya.phoenix.R.string.create_pick_question, str)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPicksProfileTab$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserPicksProfileTab.onAddNewPick$lambda$0(UserPicksProfileTab.this, activeAgentCircuit, str, parcelData, count, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPicksProfileTab$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onAddNewPick$lambda$0(UserPicksProfileTab this$0, SLAgentCircuit $activeAgentCircuit, String $str, ParcelData $parcelData, int $count, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull($str);
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onPickCreated($activeAgentCircuit, $str, $parcelData, $count, dialogInterface, i);
    }

    private final void onPickItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        Object item = adapterView.getAdapter().getItem(i);
        ChatterID cid = getChatterID();
        if ((item instanceof AvatarPicksReply.Data) && (cid instanceof ChatterID.ChatterIDUser)) {
            DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
            FragmentActivity fragmentActivityRequireActivity = requireActivity();
            Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
            UserPickFragment.Companion companion2 = UserPickFragment.INSTANCE;
            UUID agentUUID = ((ChatterID.ChatterIDUser) cid).getAgentUUID();
            UUID chatterUUID = ((ChatterID.ChatterIDUser) cid).getUuid();
            UUID uuid = ((AvatarPicksReply.Data) item).PickID;
            Intrinsics.checkNotNull(uuid);
            companion.showEmbeddedDetails(fragmentActivityRequireActivity, UserPickFragment.class, companion2.makeSelection(agentUUID, new AvatarPickKey(chatterUUID, uuid)));
        }
    }

    private final void onPickCreated(SLAgentCircuit sLAgentCircuit, String str, ParcelData parcelData, int i, DialogInterface dialogInterface, int i2) {
        UUID randomUUID = UUID.randomUUID();
        SLModules modules = sLAgentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        SLUserProfiles userProfiles = modules.getUserProfiles();
        Intrinsics.checkNotNull(randomUUID);
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        UUID userID = userManager.getUserID();
        UUID uuid = UUIDPool.ZeroUUID;
        String strNullToEmpty = Strings.nullToEmpty(parcelData.getDescription());
        Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
        Object objOr = Optional.fromNullable(parcelData.getSnapshotUUID()).or(UUIDPool.ZeroUUID);
        Intrinsics.checkNotNullExpressionValue(objOr, "or(...)");
        LLVector3d agentGlobalPosition = sLAgentCircuit.getAgentGlobalPosition();
        Intrinsics.checkNotNull(agentGlobalPosition);
        userProfiles.UpdatePickInfo(randomUUID, userID, uuid, str, strNullToEmpty, (UUID) objOr, agentGlobalPosition, i, true);
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDUser");
        ChatterID.ChatterIDUser cid = (ChatterID.ChatterIDUser) chatterID;
        DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
        FragmentActivity fragmentActivityRequireActivity = requireActivity();
        Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
        companion.showEmbeddedDetails(fragmentActivityRequireActivity, UserPickFragment.class, UserPickFragment.INSTANCE.makeSelection(cid.getAgentUUID(), new AvatarPickKey(cid.getUuid(), randomUUID)));
        dialogInterface.dismiss();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(com.lumiyaviewer.lumiya.phoenix.R.layout.user_profile_tab_picks, viewGroup, false);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        this.picksAdapter = new PicksAdapter(context);
        inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.add_new_pick_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPicksProfileTab$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserPicksProfileTab.onCreateView$lambda$2(UserPicksProfileTab.this, view);
            }
        });
        ((ListView) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.picks_list_view)).setAdapter((ListAdapter) this.picksAdapter);
        ((ListView) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.picks_list_view)).setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPicksProfileTab$$ExternalSyntheticLambda3
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                UserPicksProfileTab.onCreateView$lambda$3(UserPicksProfileTab.this, adapterView, view, i, j);
            }
        });
        ((LoadingLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.swipe_refresh_layout));
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.loading_layout), getString(com.lumiyaviewer.lumiya.phoenix.R.string.no_user_selected), getString(com.lumiyaviewer.lumiya.phoenix.R.string.user_picks_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.swipe_refresh_layout));
        /* BUILD 9.69: refresh also revalidates pick
         * thumbnails (desk scope fix). */
        ((SwipeRefreshLayout) inflate.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.swipe_refresh_layout))
                .setOnRefreshListener(
                        new SwipeRefreshLayout
                                .OnRefreshListener() {
                    @Override public void onRefresh() {
                        loadableMonitor.onRefresh();
                        revalidatePickThumbnails();
                    }
                });
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$2(UserPicksProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onAddNewPick(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$3(UserPicksProfileTab this$0, AdapterView adapterView, View view, int i, long j) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(adapterView);
        Intrinsics.checkNotNull(view);
        this$0.onPickItemClick(adapterView, view, i, j);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        try {
            if (this.picksAdapter != null) {
                PicksAdapter picksAdapter = this.picksAdapter;
                Intrinsics.checkNotNull(picksAdapter);
                picksAdapter.setData(this.avatarPicks.getData());
            }
            this.loadableMonitor.setEmptyMessage(this.avatarPicks.get().Data_Fields.isEmpty(), getString(com.lumiyaviewer.lumiya.phoenix.R.string.no_picks));
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        if (this.picksAdapter != null) {
            this.picksAdapter.unsubscribeAll();
        }
        super.onDestroyView();
    }

    /* BUILD 9.69: swipe-refresh also revalidates
     * each listed pick (cached thumb stays up). */
    public final void revalidatePickThumbnails() {
        if (this.picksAdapter != null) {
            this.picksAdapter.revalidateAll();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        UserManager um;
        boolean z = false;
        this.loadableMonitor.unsubscribeAll();
        if (this.picksAdapter != null
                && chatterID instanceof ChatterID.ChatterIDUser) {
            this.picksAdapter.setOwner(
                    ((ChatterID.ChatterIDUser) chatterID)
                            .getUserManager(),
                    ((ChatterID.ChatterIDUser) chatterID)
                            .getUuid());
        } else if (this.picksAdapter != null) {
            this.picksAdapter.setOwner(null, null);
        }
        if ((chatterID instanceof ChatterID.ChatterIDUser) && (um = ((ChatterID.ChatterIDUser) chatterID).getUserManager()) != null) {
            z = Intrinsics.areEqual(um.getUserID(), ((ChatterID.ChatterIDUser) chatterID).getUuid());
            this.avatarPicks.subscribe(um.getAvatarPicks().getPool(), ((ChatterID.ChatterIDUser) chatterID).getUuid());
        }
        View currentView = getView();
        if (currentView != null) {
            currentView.findViewById(com.lumiyaviewer.lumiya.phoenix.R.id.add_new_pick_button).setVisibility(z ? 0 : 8);
        }
    }
}
