package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.databinding.UserProfileTabFirstBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.ProfileImageViewer;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserFirstLifeProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0014J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0014J&\u0010\u0011\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\b\u0010\u0018\u001a\u00020\rH\u0016J\b\u0010\u0019\u001a\u00020\rH\u0016J\u0012\u0010\u001a\u001a\u00020\r2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cH\u0014R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserFirstLifeProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "avatarProperties", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/UserProfileTabFirstBinding;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "onAboutEditClicked", "", "view", "Landroid/view/View;", "onChangePicClicked", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroyView", "onLoadableDataChanged", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserFirstLifeProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private UserProfileTabFirstBinding binding;
    private final SubscriptionData<UUID, AvatarPropertiesReply> avatarProperties = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.avatarProperties).withDataChangedListener(this);

    protected void onAboutEditClicked(View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        if (getChatterID() == null || (activity = getActivity()) == null) {
            return;
        }
        UserAboutTextEditFragment.Companion companion = UserAboutTextEditFragment.INSTANCE;
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID);
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserAboutTextEditFragment.class, companion.makeSelection(chatterID, true));
    }

    protected void onChangePicClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        AvatarPropertiesReply data = this.avatarProperties.getData();
        if (getChatterID() == null || data == null) {
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putParcelable("oldProfileData", data);
        Context context = getContext();
        if (context == null) {
            return;
        }
        InventoryActivity.Companion companion = InventoryActivity.INSTANCE;
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID);
        context.startActivity(companion.makeSelectActionIntent(context, chatterID.getAgentUUID(), InventoryActivity.SelectAction.applyFirstLife, bundle, SLAssetType.AT_TEXTURE));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        UserProfileTabFirstBinding binding = UserProfileTabFirstBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(binding, "inflate(...)");
        this.binding = binding;
        binding.aboutEditButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserFirstLifeProfileTab$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserFirstLifeProfileTab.onCreateView$lambda$0(UserFirstLifeProfileTab.this, view);
            }
        });
        binding.changePicButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserFirstLifeProfileTab$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserFirstLifeProfileTab.onCreateView$lambda$1(UserFirstLifeProfileTab.this, view);
            }
        });
        /* BUILD 9.60: First Life image tap = full screen. */
        binding.userPicView.setAlignTop(true);
        binding.userPicView.setVerticalFit(true);
        ProfileImageViewer.attach(binding.userPicView);
        binding.loadingLayout.setSwipeRefreshLayout(binding.swipeRefreshLayout);
        this.loadableMonitor.setLoadingLayout(binding.loadingLayout, getString(R.string.no_user_selected), getString(R.string.user_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout(binding.swipeRefreshLayout);
        return binding.getRoot();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$0(UserFirstLifeProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onAboutEditClicked(v);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$1(UserFirstLifeProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onChangePicClicked(v);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        int i;
        UserProfileTabFirstBinding binding = this.binding;
        if (getView() != null && binding != null) {
            try {
                AvatarPropertiesReply avatarPropertiesReply = this.avatarProperties.get();
                boolean z2 = true;
                boolean z = (avatarPropertiesReply.PropertiesData_Field.Flags & 8) != 0;
                if ((avatarPropertiesReply.PropertiesData_Field.Flags & 4) == 0) {
                    z2 = false;
                }
                binding.userPicView.setAssetID(avatarPropertiesReply.PropertiesData_Field.FLImageID);
                /* BUILD 9.69: empty First Life card
                 * hides (self keeps Edit); hero hides
                 * on known zero image. */
                binding.userPicView.setVisibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.visibility(
                                com.lumiyaviewer.lumiya.ui
                                        .common.ProfileCards
                                        .heroVisible(
                                        avatarPropertiesReply
                                                .PropertiesData_Field
                                                .FLImageID)));
                String flAbout = SLMessage.INSTANCE.stringFromVariableUTF(avatarPropertiesReply.PropertiesData_Field.FLAboutText);
                boolean selfFl = getChatterID() instanceof ChatterID.ChatterIDUser
                        && getUserManager() != null
                        && ((ChatterID.ChatterIDUser) getChatterID()).getUuid().equals(getUserManager().getUserID());
                binding.userProfileAboutCardView.setVisibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.visibility(
                                com.lumiyaviewer.lumiya.ui
                                        .common.ProfileCards
                                        .aboutVisible(flAbout,
                                                selfFl)));
                ProfileTextLinkifier.applyTo(binding.userProfileAboutText, flAbout, getChatterID() != null ? getChatterID().getAgentUUID() : null, getUserManager());
                TextView textView = binding.textProfilePaymentInfo;
                if (z) {
                    i = R.string.payment_info_used;
                } else {
                    i = z2 ? R.string.payment_info_identified : R.string.payment_info_none;
                }
                textView.setText(i);
            } catch (SubscriptionData.DataNotReadyException e) {
                Debug.Warning(e);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        View view = getView();
        UserProfileTabFirstBinding binding = this.binding;
        this.loadableMonitor.unsubscribeAll();
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDUser)) {
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDUser) chatterID).getUuid();
        SubscriptionData<UUID, AvatarPropertiesReply> subscriptionData = this.avatarProperties;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getAvatarProperties().getPool(), chatterUUID);
        if (view != null && binding != null) {
            UserManager userManager2 = getUserManager();
            Intrinsics.checkNotNull(userManager2);
            boolean equals = chatterUUID.equals(userManager2.getUserID());
            binding.aboutEditButton.setVisibility(equals ? 0 : 8);
            binding.changePicButton.setVisibility(equals ? 0 : 8);
        }
    }
}
