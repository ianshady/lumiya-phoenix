package com.lumiyaviewer.lumiya.ui.myava;

import android.R;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.databinding.MyAvatarBinding;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MyAvatarFragment.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0007\b\u0016\u0018\u0000 &2\u00020\u00012\u00020\u00022\u00020\u0003:\u0002&'B\u0005¢\u0006\u0002\u0010\u0004J\n\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0002J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\bH\u0016J&\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016J\b\u0010\u001a\u001a\u00020\u0010H\u0016J,\u0010\u001b\u001a\u00020\u00102\n\u0010\u001c\u001a\u0006\u0012\u0002\b\u00030\u001d2\u0006\u0010\u001e\u001a\u00020\u00132\u0006\u0010\u001f\u001a\u00020\f2\u0006\u0010 \u001a\u00020!H\u0016J\u000e\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\fJ\b\u0010$\u001a\u00020\u0010H\u0016J\b\u0010%\u001a\u00020\u0010H\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Landroid/widget/AdapterView$OnItemClickListener;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "()V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/MyAvatarBinding;", "myAvatarNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "myBalance", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "", "getAgentUUID", "Ljava/util/UUID;", "onChatterNameUpdated", "", "chatterNameRetriever", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroyView", "onItemClick", "adapterView", "Landroid/widget/AdapterView;", "view", "i", "j", "", "onMyBalance", "num", "onStart", "onStop", "Companion", "MyAvatarPagesAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MyAvatarFragment extends FragmentWithTitle implements AdapterView.OnItemClickListener, ChatterNameRetriever.OnChatterNameUpdated {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private MyAvatarBinding binding;
    private ChatterNameRetriever myAvatarNameRetriever;
    private final SubscriptionData<SubscriptionSingleKey, Integer> myBalance = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.myava.MyAvatarFragment$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            MyAvatarFragment.myBalance$lambda$0(MyAvatarFragment.this, ((Integer) obj).intValue());
        }
    }, null, 4, null);

    /* JADX INFO: compiled from: MyAvatarFragment.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[MyAvatarDetailsPages.values().length];
            try {
                iArr[MyAvatarDetailsPages.pageBalance.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[MyAvatarDetailsPages.pageBlockList.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[MyAvatarDetailsPages.pageOutfits.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[MyAvatarDetailsPages.pageProfile.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static Bundle makeSelection(UUID uuid) {
        return INSTANCE.makeSelection(uuid);
    }

    @JvmStatic
    public static final MyAvatarFragment newInstance(UUID uuid) {
        return INSTANCE.newInstance(uuid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void myBalance$lambda$0(MyAvatarFragment this$0, int num) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onMyBalance(num);
    }

    /* JADX INFO: compiled from: MyAvatarFragment.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\"\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u000b\u001a\u00020\fH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarFragment$MyAvatarPagesAdapter;", "Landroid/widget/ArrayAdapter;", "Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarDetailsPages;", "context", "Landroid/content/Context;", "(Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarFragment;Landroid/content/Context;)V", "getView", "Landroid/view/View;", "i", "", "view", "viewGroup", "Landroid/view/ViewGroup;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class MyAvatarPagesAdapter extends ArrayAdapter<MyAvatarDetailsPages> {
        final /* synthetic */ MyAvatarFragment this$0;

        /* JADX INFO: compiled from: MyAvatarFragment.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[MyAvatarDetailsPages.values().length];
                try {
                    iArr[MyAvatarDetailsPages.pageBalance.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        /* JADX WARN: Illegal instructions before constructor call */
        public MyAvatarPagesAdapter(MyAvatarFragment this$0, Context context) {
            super(Objects.requireNonNull(context), R.layout.simple_list_item_1, MyAvatarDetailsPages.getEntries().toArray(new MyAvatarDetailsPages[0]));
            this.this$0 = this$0;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            String string;
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            View view2 = super.getView(i, view, viewGroup);
            Intrinsics.checkNotNullExpressionValue(view2, "getView(...)");
            MyAvatarDetailsPages item = getItem(i);
            if ((view2 instanceof TextView) && item != null) {
                if (WhenMappings.$EnumSwitchMapping$0[item.ordinal()] == 1) {
                    Integer num = (Integer) this.this$0.myBalance.getData();
                    TextView textView = (TextView) view2;
                    if (num != null) {
                        string = this.this$0.getString(com.lumiyaviewer.lumiya.phoenix.R.string.my_ava_balance_title, num);
                    } else {
                        string = this.this$0.getString(com.lumiyaviewer.lumiya.phoenix.R.string.my_ava_balance_unknown);
                    }
                    textView.setText(string);
                } else {
                    ((TextView) view2).setText(this.this$0.getString(item.getTitleResource()));
                }
            }
            return view2;
        }
    }

    private final UUID getAgentUUID() {
        return ActivityUtils.getActiveAgentID(getArguments());
    }

    public final void onMyBalance(int num) {
        MyAvatarBinding currentBinding = this.binding;
        if (currentBinding == null) {
            return;
        }
        ListAdapter adapter = currentBinding.myAvaOptionsList.getAdapter();
        if (adapter instanceof MyAvatarPagesAdapter) {
            ((MyAvatarPagesAdapter) adapter).notifyDataSetChanged();
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        String resolvedName = chatterNameRetriever.getResolvedName();
        MyAvatarBinding currentBinding = this.binding;
        if (currentBinding != null) {
            currentBinding.myAvatarName.setText(resolvedName != null ? resolvedName : getString(com.lumiyaviewer.lumiya.phoenix.R.string.name_loading_title));
            currentBinding.myAvatarPic.setChatterID(chatterNameRetriever.getChatterID(), resolvedName);
        }
        setTitle(resolvedName, null);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        MyAvatarBinding currentBinding = MyAvatarBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(currentBinding, "inflate(...)");
        this.binding = currentBinding;
        ListView listView = currentBinding.myAvaOptionsList;
        Context context = viewGroup != null ? viewGroup.getContext() : null;
        if (context == null) {
            context = requireContext();
            Intrinsics.checkNotNullExpressionValue(context, "requireContext(...)");
        }
        listView.setAdapter((ListAdapter) new MyAvatarPagesAdapter(this, context));
        currentBinding.myAvaOptionsList.setOnItemClickListener(this);
        return currentBinding.getRoot();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(adapterView, "adapterView");
        Intrinsics.checkNotNullParameter(view, "view");
        UUID agentUUID = getAgentUUID();
        Object itemAtPosition = adapterView.getItemAtPosition(i);
        if (!(itemAtPosition instanceof MyAvatarDetailsPages) || agentUUID == null || (activity = getActivity()) == null) {
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[((MyAvatarDetailsPages) itemAtPosition).ordinal()]) {
            case 1:
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, TransactionLogFragment.class, TransactionLogFragment.INSTANCE.makeSelection(agentUUID));
                break;
            case 2:
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, MuteListFragment.class, MuteListFragment.INSTANCE.makeSelection(agentUUID));
                break;
            case 3:
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, OutfitsFragment.class, OutfitsFragment.INSTANCE.makeSelection(agentUUID, null));
                break;
            case 4:
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, MyProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(agentUUID, agentUUID)));
                break;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UUID agentUUID = getAgentUUID();
        UserManager userManager = UserManager.INSTANCE.getUserManager(agentUUID);
        if (userManager != null) {
            this.myBalance.subscribe(userManager.getBalanceManager().getBalance(), SubscriptionSingleKey.Value);
        }
        if (agentUUID != null) {
            this.myAvatarNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(agentUUID, agentUUID), this, UIThreadExecutor.INSTANCE.getSerialInstance(), false, 8, null);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        if (this.myAvatarNameRetriever != null) {
            ChatterNameRetriever chatterNameRetriever = this.myAvatarNameRetriever;
            Intrinsics.checkNotNull(chatterNameRetriever);
            chatterNameRetriever.dispose();
            this.myAvatarNameRetriever = null;
        }
        this.myBalance.unsubscribe();
        super.onStop();
    }

    /* JADX INFO: compiled from: MyAvatarFragment.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007J\u0012\u0010\u0007\u001a\u00020\b2\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarFragment$Companion;", "", "()V", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "newInstance", "Lcom/lumiyaviewer/lumiya/ui/myava/MyAvatarFragment;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid) {
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            return bundle;
        }

        @JvmStatic
        public final MyAvatarFragment newInstance(UUID uuid) {
            MyAvatarFragment myAvatarFragment = new MyAvatarFragment();
            myAvatarFragment.setArguments(makeSelection(uuid));
            return myAvatarFragment;
        }
    }
}
