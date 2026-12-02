package com.lumiyaviewer.lumiya.ui.minimap;

import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.activity.result.ActivityResultCaller;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.databinding.MinimapUsersBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ChatterListType;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatterItemViewBuilder;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NearbyPeopleMinimapFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u001f2\u00020\u0001:\u0003\u001f !B\u0005¢\u0006\u0002\u0010\u0002J\u0016\u0010\u000e\u001a\u00020\u000f2\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\r0\fH\u0016J&\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0016J\b\u0010\u0019\u001a\u00020\u000fH\u0016J\b\u0010\u001a\u001a\u00020\u000fH\u0016J\b\u0010\u001b\u001a\u00020\u000fH\u0016J\u0012\u0010\u001c\u001a\u00020\u000f2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001eH\u0016R\u0014\u0010\u0003\u001a\b\u0018\u00010\u0004R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\t\u001a\u0014\u0012\u0004\u0012\u00020\u000b\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\f0\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment;", "Landroidx/fragment/app/Fragment;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment$NearbyUserRecyclerAdapter;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/MinimapUsersBinding;", "cardSelectedColor", "", "chatterList", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterListType;", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "onChatterList", "", "immutableList", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroyView", "onStart", "onStop", "setSelectedUser", "uuid", "Ljava/util/UUID;", "Companion", "NearbyUserRecyclerAdapter", "NearbyUserViewHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NearbyPeopleMinimapFragment extends Fragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private NearbyUserRecyclerAdapter adapter;
    private MinimapUsersBinding binding;
    private int cardSelectedColor;
    private final SubscriptionData<ChatterListType, ImmutableList<ChatterDisplayData>> chatterList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.minimap.NearbyPeopleMinimapFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            NearbyPeopleMinimapFragment.chatterList$lambda$0(NearbyPeopleMinimapFragment.this, (ImmutableList) obj);
        }
    }, null, 4, null);

    @JvmStatic
    public static final Fragment newInstance(UUID uuid) {
        return INSTANCE.newInstance(uuid);
    }

    /* JADX INFO: compiled from: NearbyPeopleMinimapFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment$Companion;", "", "()V", "newInstance", "Landroidx/fragment/app/Fragment;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Fragment newInstance(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            NearbyPeopleMinimapFragment nearbyPeopleMinimapFragment = new NearbyPeopleMinimapFragment();
            nearbyPeopleMinimapFragment.setArguments(ActivityUtils.makeFragmentArguments(uuid, null));
            return nearbyPeopleMinimapFragment;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void chatterList$lambda$0(NearbyPeopleMinimapFragment this$0, ImmutableList obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onChatterList(obj);
    }

    /* JADX INFO: compiled from: NearbyPeopleMinimapFragment.kt */
    @Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\f\u0012\b\u0012\u00060\u0002R\u00020\u00030\u0001B\u0017\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\b\u0010\u0016\u001a\u00020\u0011H\u0016J\u0010\u0010\u0017\u001a\u00020\u000f2\u0006\u0010\u0018\u001a\u00020\u0011H\u0016J\u001c\u0010\u0019\u001a\u00020\u001a2\n\u0010\u001b\u001a\u00060\u0002R\u00020\u00032\u0006\u0010\u0018\u001a\u00020\u0011H\u0016J\u001c\u0010\u001c\u001a\u00060\u0002R\u00020\u00032\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u0018\u001a\u00020\u0011H\u0016J\u0016\u0010\u001f\u001a\u00020\u001a2\u000e\u0010 \u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\nJ\u0010\u0010!\u001a\u00020\u001a2\b\u0010\"\u001a\u0004\u0018\u00010\u0013R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u000f0\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment$NearbyUserRecyclerAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment$NearbyUserViewHolder;", "Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment;", "context", "Landroid/content/Context;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment;Landroid/content/Context;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "chatters", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "layoutInflater", "Landroid/view/LayoutInflater;", "nextStableId", "", "selectedPosition", "", "selectedUUID", "Ljava/util/UUID;", "stableIds", "", "getItemCount", "getItemId", "i", "onBindViewHolder", "", "nearbyUserViewHolder", "onCreateViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "setChatters", "list", "setSelected", "uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class NearbyUserRecyclerAdapter extends RecyclerView.Adapter<NearbyUserViewHolder> {
        private ImmutableList<ChatterDisplayData> chatters;
        private final Context context;
        private final LayoutInflater layoutInflater;
        private long nextStableId;
        private int selectedPosition;
        private UUID selectedUUID;
        private final Map<UUID, Long> stableIds;
        final /* synthetic */ NearbyPeopleMinimapFragment this$0;
        private final UserManager userManager;

        public NearbyUserRecyclerAdapter(NearbyPeopleMinimapFragment this$0, Context context, UserManager userManager) {
            Intrinsics.checkNotNullParameter(context, "context");
            this.this$0 = this$0;
            this.context = context;
            this.userManager = userManager;
            LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.context);
            Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
            this.layoutInflater = layoutInflaterFrom;
            this.stableIds = new HashMap();
            this.nextStableId = 1L;
            ImmutableList<ChatterDisplayData> immutableListOf = ImmutableList.of();
            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
            this.chatters = immutableListOf;
            this.selectedPosition = -1;
            setHasStableIds(true);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.chatters.size();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public long getItemId(int i) {
            UUID optionalChatterUUID;
            Long l;
            if (i < 0 || i >= this.chatters.size() || (optionalChatterUUID = this.chatters.get(i).getChatterID().getOptionalChatterUUID()) == null || (l = this.stableIds.get(optionalChatterUUID)) == null) {
                return -1L;
            }
            long l2 = l.longValue();
            return l2;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(NearbyUserViewHolder nearbyUserViewHolder, int i) {
            Intrinsics.checkNotNullParameter(nearbyUserViewHolder, "nearbyUserViewHolder");
            if (i < 0 || i >= this.chatters.size()) {
                return;
            }
            Context context = this.context;
            LayoutInflater layoutInflater = this.layoutInflater;
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            ChatterDisplayData chatterDisplayData = this.chatters.get(i);
            Intrinsics.checkNotNullExpressionValue(chatterDisplayData, "get(...)");
            nearbyUserViewHolder.bindToData(context, layoutInflater, userManager, chatterDisplayData, i == this.selectedPosition);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public NearbyUserViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            NearbyPeopleMinimapFragment nearbyPeopleMinimapFragment = this.this$0;
            View viewInflate = this.layoutInflater.inflate(R.layout.minimap_user_item, viewGroup, false);
            Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
            return new NearbyUserViewHolder(nearbyPeopleMinimapFragment, viewInflate);
        }

        public final void setChatters(ImmutableList<ChatterDisplayData> list) {
            ImmutableList<ChatterDisplayData> immutableListOf = list == null ? ImmutableList.of() : list;
            Intrinsics.checkNotNull(immutableListOf);
            this.chatters = immutableListOf;
            this.selectedPosition = -1;
            HashSet hashSet = new HashSet();
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= this.chatters.size()) {
                    this.stableIds.keySet().retainAll(hashSet);
                    notifyDataSetChanged();
                    return;
                }
                UUID optionalChatterUUID = this.chatters.get(i2).getChatterID().getOptionalChatterUUID();
                if (optionalChatterUUID != null) {
                    hashSet.add(optionalChatterUUID);
                    if (!this.stableIds.containsKey(optionalChatterUUID)) {
                        this.stableIds.put(optionalChatterUUID, Long.valueOf(this.nextStableId));
                        this.nextStableId++;
                    }
                    if (Objects.equal(optionalChatterUUID, this.selectedUUID)) {
                        this.selectedPosition = i2;
                    }
                }
                i = i2 + 1;
            }
        }

        public final void setSelected(UUID uuid) {
            this.selectedUUID = uuid;
            int i = -1;
            if (uuid != null) {
                for (int i2 = 0; i2 < this.chatters.size(); i2++) {
                    UUID optionalChatterUUID = this.chatters.get(i2).getChatterID().getOptionalChatterUUID();
                    if (optionalChatterUUID != null && Objects.equal(uuid, optionalChatterUUID)) {
                        i = i2;
                        break;
                    }
                }
            }
            int i3 = this.selectedPosition;
            if (i != i3) {
                int oldSelectedPosition = this.selectedPosition;
                this.selectedPosition = i;
                notifyItemChanged(this.selectedPosition);
                notifyItemChanged(oldSelectedPosition);
            }
        }
    }

    /* JADX INFO: compiled from: NearbyPeopleMinimapFragment.kt */
    @Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0082\u0004\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J.\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0019\u001a\u00020\u001aJ\u0010\u0010\u001b\u001a\u00020\u00122\u0006\u0010\u0003\u001a\u00020\u0004H\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment$NearbyUserViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "(Lcom/lumiyaviewer/lumiya/ui/minimap/NearbyPeopleMinimapFragment;Landroid/view/View;)V", "cardSelectedElevation", "", "cardView", "Landroidx/cardview/widget/CardView;", "chatterDisplayData", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "selectedLayout", "userItemViewHolder", "Landroid/widget/FrameLayout;", "viewBuilder", "Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "bindToData", "", "context", "Landroid/content/Context;", "layoutInflater", "Landroid/view/LayoutInflater;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "z", "", "onClick", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class NearbyUserViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final float cardSelectedElevation;
        private final CardView cardView;
        private ChatterDisplayData chatterDisplayData;
        private final View selectedLayout;
        final /* synthetic */ NearbyPeopleMinimapFragment this$0;
        private final FrameLayout userItemViewHolder;
        private final ChatterItemViewBuilder viewBuilder;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public NearbyUserViewHolder(NearbyPeopleMinimapFragment this$0, View view) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            this.this$0 = this$0;
            this.viewBuilder = new ChatterItemViewBuilder();
            View viewFindViewById = view.findViewById(R.id.user_item_view_holder);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.userItemViewHolder = (FrameLayout) viewFindViewById;
            View viewFindViewById2 = view.findViewById(R.id.user_card_view);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.cardView = (CardView) viewFindViewById2;
            this.cardSelectedElevation = this.cardView.getCardElevation();
            View viewFindViewById3 = view.findViewById(R.id.user_item_selected_layout);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.selectedLayout = viewFindViewById3;
            this.userItemViewHolder.setOnClickListener(this);
            view.findViewById(R.id.user_item_chat_button).setOnClickListener(this);
        }

        public final void bindToData(Context context, LayoutInflater layoutInflater, UserManager userManager, ChatterDisplayData chatterDisplayData, boolean z) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(chatterDisplayData, "chatterDisplayData");
            this.viewBuilder.reset();
            chatterDisplayData.buildView(context, this.viewBuilder, userManager);
            View childAt = this.userItemViewHolder.getChildAt(0);
            View view = this.viewBuilder.getView(layoutInflater, childAt, this.userItemViewHolder, true);
            if (!Intrinsics.areEqual(view, childAt)) {
                if (childAt != null) {
                    this.userItemViewHolder.removeView(childAt);
                }
                this.userItemViewHolder.addView(view);
            }
            if (z) {
                this.cardView.setCardElevation(this.cardSelectedElevation);
                this.cardView.setCardBackgroundColor(this.this$0.cardSelectedColor);
                this.selectedLayout.setVisibility(0);
            } else {
                this.cardView.setCardElevation(0.0f);
                this.cardView.setCardBackgroundColor(0);
                this.selectedLayout.setVisibility(8);
            }
            this.chatterDisplayData = chatterDisplayData;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            switch (view.getId()) {
                case R.id.user_item_chat_button /* com.lumiyaviewer.lumiya.R.id.user_item_chat_button */:
                    if (this.chatterDisplayData != null) {
                        DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
                        FragmentActivity activity = this.this$0.getActivity();
                        ChatFragmentActivityFactory companion2 = ChatFragmentActivityFactory.INSTANCE.getInstance();
                        ChatFragment.Companion companion3 = ChatFragment.INSTANCE;
                        ChatterDisplayData chatterDisplayData = this.chatterDisplayData;
                        Intrinsics.checkNotNull(chatterDisplayData);
                        companion.showDetails(activity, companion2, companion3.makeSelection(chatterDisplayData.getChatterID()));
                    }
                    break;
                case R.id.user_item_view_holder /* com.lumiyaviewer.lumiya.R.id.user_item_view_holder */:
                    FragmentManager fragmentManager = this.this$0.getFragmentManager();
                    if (fragmentManager != null) {
                        ActivityResultCaller activityResultCallerFindFragmentById = fragmentManager.findFragmentById(R.id.selector);
                        if (activityResultCallerFindFragmentById instanceof MinimapView.OnUserClickListener) {
                            ChatterDisplayData chatterDisplayData2 = this.chatterDisplayData;
                            Intrinsics.checkNotNull(chatterDisplayData2);
                            ((MinimapView.OnUserClickListener) activityResultCallerFindFragmentById).onUserClick(chatterDisplayData2.getChatterID().getOptionalChatterUUID());
                        }
                    }
                    break;
            }
        }
    }

    public void onChatterList(ImmutableList<ChatterDisplayData> immutableList) {
        Intrinsics.checkNotNullParameter(immutableList, "immutableList");
        NearbyUserRecyclerAdapter nearbyUserRecyclerAdapter = this.adapter;
        if (nearbyUserRecyclerAdapter != null) {
            nearbyUserRecyclerAdapter.setChatters(immutableList);
        }
        if (getView() != null) {
            boolean isEmpty = immutableList.isEmpty();
            MinimapUsersBinding currentBinding = this.binding;
            if (currentBinding != null) {
                currentBinding.empty.setVisibility(isEmpty ? 0 : 8);
                currentBinding.minimapUsersList.setVisibility(isEmpty ? 8 : 0);
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        MinimapUsersBinding currentBinding = MinimapUsersBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(currentBinding, "inflate(...)");
        this.binding = currentBinding;
        TypedValue typedValue = new TypedValue();
        layoutInflater.getContext().getTheme().resolveAttribute(R.attr.CardViewDetailsBackground, typedValue, true);
        this.cardSelectedColor = typedValue.data;
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        this.adapter = new NearbyUserRecyclerAdapter(this, contextRequireContext, ActivityUtils.getUserManager(getArguments()));
        currentBinding.minimapUsersList.setAdapter(this.adapter);
        return currentBinding.getRoot();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            this.chatterList.subscribe(userManager.getChatterList().getChatterList(), ChatterListType.Nearby);
        } else {
            this.chatterList.unsubscribe();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        this.chatterList.unsubscribe();
        super.onStop();
    }

    public void setSelectedUser(UUID uuid) {
        NearbyUserRecyclerAdapter nearbyUserRecyclerAdapter = this.adapter;
        if (nearbyUserRecyclerAdapter != null) {
            nearbyUserRecyclerAdapter.setSelected(uuid);
        }
    }
}
