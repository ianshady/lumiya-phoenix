package com.lumiyaviewer.lumiya.ui.search;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.FragmentActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.databinding.ParcelInfoBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.ParcelInfoReply;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: ParcelInfoFragment.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 (2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004:\u0001(B\u0005¢\u0006\u0002\u0010\u0005J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000bH\u0016J$\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0016J\b\u0010\u001c\u001a\u00020\u0012H\u0016J\b\u0010\u001d\u001a\u00020\u0012H\u0016J\b\u0010\u001e\u001a\u00020\u0012H\u0016J\b\u0010\u001f\u001a\u00020\u0012H\u0016J\b\u0010 \u001a\u00020\u0012H\u0016J\b\u0010!\u001a\u00020\u0012H\u0016J\u001c\u0010\"\u001a\u00020\u00122\b\u0010#\u001a\u0004\u0018\u00010$2\b\u0010%\u001a\u0004\u0018\u00010\u001bH\u0016J\u0010\u0010&\u001a\u00020\u00122\u0006\u0010'\u001a\u00020\u000fH\u0002R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u00100\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006)"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/ParcelInfoFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "()V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/ParcelInfoBinding;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "ownerGroupNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "ownerNameRetriever", "parcelInfoReply", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelInfoReply;", "onChatterNameUpdated", "", "chatterNameRetriever", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onDestroyView", "onLoadableDataChanged", "onParcelOwnerProfileClick", "onParcelTeleportButton", "onStart", "onStop", "setFragmentArgs", "intent", "Landroid/content/Intent;", "bundle", "showParcelInfo", "uuid", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ParcelInfoFragment extends FragmentWithTitle implements ReloadableFragment, LoadableMonitor.OnLoadableDataChangedListener, ChatterNameRetriever.OnChatterNameUpdated {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String PARCEL_UUID_KEY = "parcelUUID";
    private ParcelInfoBinding binding;
    private ChatterNameRetriever ownerGroupNameRetriever;
    private ChatterNameRetriever ownerNameRetriever;
    private final SubscriptionData<UUID, ParcelInfoReply> parcelInfoReply = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.parcelInfoReply).withDataChangedListener(this);

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, UUID uuid2) {
        return INSTANCE.makeSelection(uuid, uuid2);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ReloadableFragment
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        UUID it;
        if (bundle == null) {
            return;
        }
        Bundle args = getArguments();
        if (args != null) {
            args.putAll(bundle);
        } else {
            setArguments(bundle);
        }
        if (getFragmentStarted() && (it = UUIDPool.INSTANCE.getUUID(bundle.getString(PARCEL_UUID_KEY))) != null) {
            showParcelInfo(it);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        UUID it = companion.getUUID(arguments != null ? arguments.getString(PARCEL_UUID_KEY) : null);
        if (it != null) {
            showParcelInfo(it);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        this.loadableMonitor.unsubscribeAll();
        ChatterNameRetriever it = this.ownerNameRetriever;
        if (it != null) {
            it.dispose();
            this.ownerNameRetriever = null;
        }
        ChatterNameRetriever it2 = this.ownerGroupNameRetriever;
        if (it2 != null) {
            it2.dispose();
            this.ownerGroupNameRetriever = null;
        }
        ParcelInfoBinding currentBinding = this.binding;
        if (currentBinding != null) {
            currentBinding.parcelOwnerPic.setChatterID(null, null);
            currentBinding.parcelImageView.setAssetID(null);
        }
        super.onStop();
    }

    private final void showParcelInfo(UUID uuid) {
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager == null) {
            return;
        }
        Debug.Printf("ParcelInfo: subscribing for UUID %s", uuid);
        this.parcelInfoReply.subscribe(userManager.parcelInfoData().getPool(), uuid);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        ChatterNameRetriever chatterNameRetriever2;
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        ParcelInfoBinding currentBinding = this.binding;
        if (currentBinding == null) {
            return;
        }
        ChatterNameRetriever gRetriever = this.ownerGroupNameRetriever;
        ChatterNameRetriever uRetriever = this.ownerNameRetriever;
        if (!Intrinsics.areEqual(chatterNameRetriever, uRetriever) && !Intrinsics.areEqual(chatterNameRetriever, gRetriever)) {
            return;
        }
        if ((gRetriever != null ? gRetriever.getResolvedName() : null) != null) {
            chatterNameRetriever2 = gRetriever;
        } else if (uRetriever == null) {
            return;
        } else {
            chatterNameRetriever2 = uRetriever;
        }
        String resolvedName = chatterNameRetriever2.getResolvedName();
        currentBinding.parcelOwnerName.setText(resolvedName != null ? resolvedName : getString(R.string.name_loading_title));
        currentBinding.parcelOwnerPic.setVisibility(0);
        currentBinding.parcelOwnerPic.setChatterID(chatterNameRetriever2.getChatterID(), resolvedName);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        super.onCreateView(inflater, container, savedInstanceState);
        ParcelInfoBinding currentBinding = ParcelInfoBinding.inflate(inflater, container, false);
        Intrinsics.checkNotNullExpressionValue(currentBinding, "inflate(...)");
        this.binding = currentBinding;
        this.loadableMonitor.setLoadingLayout((LoadingLayout) currentBinding.getRoot().findViewById(R.id.loading_layout), getString(R.string.no_parcel_selected), getString(R.string.failed_to_load_parcel_data));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) currentBinding.getRoot().findViewById(R.id.swipe_refresh_layout));
        currentBinding.parcelImageView.setAlignTop(true);
        currentBinding.parcelImageView.setVerticalFit(true);
        currentBinding.parcelOwnerProfileButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.search.ParcelInfoFragment$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelInfoFragment.onCreateView$lambda$4(ParcelInfoFragment.this, view);
            }
        });
        currentBinding.parcelTeleportButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.search.ParcelInfoFragment$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelInfoFragment.onCreateView$lambda$5(ParcelInfoFragment.this, view);
            }
        });
        SwipeRefreshLayout root = currentBinding.getRoot();
        Intrinsics.checkNotNullExpressionValue(root, "getRoot(...)");
        return root;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$4(ParcelInfoFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onParcelOwnerProfileClick();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$5(ParcelInfoFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onParcelTeleportButton();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        ParcelInfoReply data;
        UUID activeAgentID;
        ParcelInfoBinding currentBinding = this.binding;
        if (currentBinding == null || (data = this.parcelInfoReply.getData()) == null || (activeAgentID = ActivityUtils.getActiveAgentID(getArguments())) == null) {
            return;
        }
        ChatterNameRetriever chatterNameRetriever = this.ownerNameRetriever;
        if (chatterNameRetriever != null) {
            chatterNameRetriever.dispose();
        }
        this.ownerNameRetriever = null;
        ChatterNameRetriever chatterNameRetriever2 = this.ownerGroupNameRetriever;
        if (chatterNameRetriever2 != null) {
            chatterNameRetriever2.dispose();
        }
        this.ownerGroupNameRetriever = null;
        String name = SLMessage.INSTANCE.stringFromVariableOEM(data.Data_Field.Name);
        setTitle(name, null);
        currentBinding.parcelDetailsName.setText(name);
        String desc = StringsKt.trim((CharSequence) SLMessage.INSTANCE.stringFromVariableOEM(data.Data_Field.Desc)).toString();
        if (Strings.isNullOrEmpty(desc)) {
            String string = getString(R.string.asset_no_description);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            desc = string;
        }
        currentBinding.parcelDetailsDesc.setText(desc);
        if (!Intrinsics.areEqual(UUIDPool.ZeroUUID, data.Data_Field.OwnerID)) {
            this.ownerNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getUserChatterID(activeAgentID, data.Data_Field.OwnerID), this, UIThreadExecutor.INSTANCE.getSerialInstance(), false, 8, null);
            this.ownerGroupNameRetriever = new ChatterNameRetriever(ChatterID.INSTANCE.getGroupChatterID(activeAgentID, data.Data_Field.OwnerID), this, UIThreadExecutor.INSTANCE.getSerialInstance(), false, 8, null);
        } else {
            currentBinding.parcelOwnerName.setText(R.string.group_owned);
            currentBinding.parcelOwnerPic.setVisibility(8);
        }
        currentBinding.parcelImageView.setAssetID(data.Data_Field.SnapshotID);
        currentBinding.parcelSimName.setText(SLMessage.INSTANCE.stringFromVariableOEM(data.Data_Field.SimName));
        currentBinding.parcelLocation.setText(getString(R.string.parcel_location_format, Float.valueOf(data.Data_Field.GlobalX % 256.0f), Float.valueOf(data.Data_Field.GlobalY % 256.0f), Float.valueOf(data.Data_Field.GlobalZ)));
    }

    public void onParcelOwnerProfileClick() {
        ParcelInfoReply data;
        FragmentActivity currentActivity;
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getArguments());
        if (activeAgentID == null || (data = this.parcelInfoReply.getData()) == null || (currentActivity = getActivity()) == null) {
            return;
        }
        ChatterNameRetriever gRetriever = this.ownerGroupNameRetriever;
        ChatterNameRetriever uRetriever = this.ownerNameRetriever;
        if ((gRetriever != null ? gRetriever.getResolvedName() : null) != null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(currentActivity, GroupProfileFragment.class, ChatterReloadableFragment.INSTANCE.makeSelection(gRetriever.getChatterID()));
        } else if (uRetriever == null || uRetriever.getResolvedName() == null) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(currentActivity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(activeAgentID, data.Data_Field.OwnerID)));
        } else {
            DetailsActivity.INSTANCE.showEmbeddedDetails(currentActivity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(uRetriever.getChatterID()));
        }
    }

    public void onParcelTeleportButton() {
        final UserManager userManager = ActivityUtils.getUserManager(getArguments());
        ParcelInfoReply data = this.parcelInfoReply.getData();
        final FragmentActivity currentActivity = getActivity();
        if (data == null || userManager == null || currentActivity == null) {
            return;
        }
        final LLVector3 pos = new LLVector3(data.Data_Field.GlobalX, data.Data_Field.GlobalY, data.Data_Field.GlobalZ);
        new AlertDialog.Builder(currentActivity).setMessage(getString(R.string.teleport_parcel_confirm_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.search.ParcelInfoFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ParcelInfoFragment.onParcelTeleportButton$lambda$6(userManager, currentActivity, pos, dialogInterface, i);
            }
        }).setNegativeButton("No", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onParcelTeleportButton$lambda$6(UserManager $userManager, FragmentActivity $currentActivity, LLVector3 pos, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(pos, "$pos");
        dialogInterface.dismiss();
        SLAgentCircuit activeAgentCircuit = $userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            new TeleportProgressDialog($currentActivity, $userManager, R.string.teleporting_progress_message).show();
            activeAgentCircuit.TeleportToGlobalPosition(pos);
        }
    }

    /* JADX INFO: compiled from: ParcelInfoFragment.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/ParcelInfoFragment$Companion;", "", "()V", "PARCEL_UUID_KEY", "", "makeSelection", "Landroid/os/Bundle;", "agentId", "Ljava/util/UUID;", "parcelId", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID agentId, UUID parcelId) {
            Intrinsics.checkNotNullParameter(agentId, "agentId");
            Intrinsics.checkNotNullParameter(parcelId, "parcelId");
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, agentId);
            bundle.putString(ParcelInfoFragment.PARCEL_UUID_KEY, parcelId.toString());
            return bundle;
        }
    }
}
