package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.util.Linkify;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.databinding.UserProfileTabMainBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarNotesReply;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.ProfileImageViewer;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: UserMainProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000t\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\tH\u0002J\u0010\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0014J\u0010\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0014J\u0010\u0010\u001c\u001a\u00020\u00182\u0006\u0010\u001d\u001a\u00020\u0013H\u0016J\u0010\u0010\u001e\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0014J&\u0010\u001f\u001a\u0004\u0018\u00010\u001a2\u0006\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010#2\b\u0010$\u001a\u0004\u0018\u00010%H\u0016J\b\u0010&\u001a\u00020\u0018H\u0016J\u0010\u0010'\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0014J\b\u0010(\u001a\u00020\u0018H\u0016J\u0010\u0010)\u001a\u00020\u00182\u0006\u0010\u001d\u001a\u00020\u0013H\u0002J\u0012\u0010*\u001a\u00020\u00182\b\u0010+\u001a\u0004\u0018\u00010,H\u0014J\u0010\u0010-\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0014R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\t0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00110\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006."}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserMainProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "avatarNotes", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarNotesReply;", "avatarProperties", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/UserProfileTabMainBinding;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "onPartnerNameReady", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "onlineStatus", "", "partnerNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "getAge", "", "avatarPropertiesReply", "onAboutEditClicked", "", "view", "Landroid/view/View;", "onChangePicClicked", "onChatterNameUpdated", "chatterNameRetriever", "onCopyAgentKeyClicked", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroyView", "onEditNotesClicked", "onLoadableDataChanged", "onPartnerNameUpdated", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "onViewProfileClicked", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserMainProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private UserProfileTabMainBinding binding;
    private ChatterNameRetriever partnerNameRetriever;
    private final SubscriptionData<UUID, AvatarPropertiesReply> avatarProperties = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarNotesReply> avatarNotes = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, Boolean> onlineStatus = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    /* BUILD 9.57: friend rights for the permissions card.
     * Kept out of loadableMonitor so profile loading never
     * waits on it; refreshes the card live on echo / a
     * friend's own change / friendship add-remove. */
    private final SubscriptionData<UUID, Integer> friendRights = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData<Integer>() {
        @Override
        public void onData(Integer data) {
            refreshFriendPermissionsCard();
        }
    }, null);
    public static final int PERM_ACTION_APPLY = 0;
    public static final int PERM_ACTION_CONFIRM_MODIFY = 1;
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.avatarProperties, this.avatarNotes, this.onlineStatus).withDataChangedListener(this);
    private final ChatterNameRetriever.OnChatterNameUpdated onPartnerNameReady = new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab$$ExternalSyntheticLambda5
        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
        public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            UserMainProfileTab.onPartnerNameReady$lambda$0(UserMainProfileTab.this, chatterNameRetriever);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onPartnerNameReady$lambda$0(UserMainProfileTab this$0, ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        this$0.onPartnerNameUpdated(chatterNameRetriever);
    }

    private final String getAge(AvatarPropertiesReply avatarPropertiesReply) {
        String trim = StringsKt.trim((CharSequence) SLMessage.INSTANCE.stringFromVariableOEM(avatarPropertiesReply.PropertiesData_Field.BornOn)).toString();
        if (Intrinsics.areEqual(trim, "")) {
            return trim;
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String string = getString(R.string.born_since);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String format = String.format(string, Arrays.copyOf(new Object[]{trim}, 1));
        Intrinsics.checkNotNullExpressionValue(format, "format(...)");
        try {
            StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
            String string2 = getString(R.string.age_days);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            long time = new Date().getTime();
            Date date = new SimpleDateFormat("MM/dd/yyyy").parse(trim);
            Intrinsics.checkNotNull(date);
            String str = String.format(string2, Arrays.copyOf(new Object[]{Long.valueOf((time - date.getTime()) / ((long) 86400000))}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        } catch (ParseException e) {
            return format;
        }
    }

    private final void onPartnerNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        UserProfileTabMainBinding binding = this.binding;
        if (getView() != null && binding != null) {
            binding.userProfilePartnerName.setText(chatterNameRetriever.getResolvedName());
            binding.userProfilePartnerPic.setChatterID(chatterNameRetriever.getChatterID(), chatterNameRetriever.getResolvedName());
        }
    }

    protected void onAboutEditClicked(View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        if (getChatterID() == null || (activity = getActivity()) == null) {
            return;
        }
        UserAboutTextEditFragment.Companion companion = UserAboutTextEditFragment.INSTANCE;
        ChatterID chatterID = getChatterID();
        Intrinsics.checkNotNull(chatterID);
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserAboutTextEditFragment.class, companion.makeSelection(chatterID, false));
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
        context.startActivity(companion.makeSelectActionIntent(context, chatterID.getAgentUUID(), InventoryActivity.SelectAction.applyUserProfile, bundle, SLAssetType.AT_TEXTURE));
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment, com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        super.onChatterNameUpdated(chatterNameRetriever);
        View view = getView();
        UserProfileTabMainBinding binding = this.binding;
        if (getChatterID() == null || !Objects.equal(chatterNameRetriever.getChatterID(), getChatterID()) || view == null || binding == null) {
            return;
        }
        binding.textProfilePrimaryName.setText(chatterNameRetriever.getResolvedName());
        binding.textProfileSecondaryName.setText(chatterNameRetriever.getResolvedSecondaryName());
        binding.textProfileSecondaryName.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        !com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.isBlank(
                                chatterNameRetriever
                                        .getResolvedSecondaryName())));
    }

    protected void onCopyAgentKeyClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        ChatterID chatterID = getChatterID();
        if (chatterID instanceof ChatterID.ChatterIDUser) {
            String uuid = ((ChatterID.ChatterIDUser) chatterID).getUuid().toString();
            Intrinsics.checkNotNullExpressionValue(uuid, "toString(...)");
            Object systemService = requireActivity().getSystemService("clipboard");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.content.ClipboardManager");
            ((ClipboardManager) systemService).setPrimaryClip(ClipData.newPlainText("Agent key", uuid));
            Toast.makeText(requireActivity(), "Agent key copied to clipboard", 0).show();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        UserProfileTabMainBinding binding = UserProfileTabMainBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(binding, "inflate(...)");
        this.binding = binding;
        binding.aboutEditButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserMainProfileTab.onCreateView$lambda$1(UserMainProfileTab.this, view);
            }
        });
        binding.changePicButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserMainProfileTab.onCreateView$lambda$2(UserMainProfileTab.this, view);
            }
        });
        binding.buttonCopyAgentKey.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserMainProfileTab.onCreateView$lambda$3(UserMainProfileTab.this, view);
            }
        });
        binding.buttonEditNotes.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserMainProfileTab.onCreateView$lambda$4(UserMainProfileTab.this, view);
            }
        });
        binding.userProfileViewPartnerButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserMainProfileTab$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserMainProfileTab.onCreateView$lambda$5(UserMainProfileTab.this, view);
            }
        });
        binding.friendPermOnlineCheckbox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onFriendPermissionClicked(Friend.GRANT_ONLINE_STATUS, binding.friendPermOnlineCheckbox);
            }
        });
        binding.friendPermMapCheckbox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onFriendPermissionClicked(Friend.GRANT_MAP_LOCATION, binding.friendPermMapCheckbox);
            }
        });
        binding.friendPermEditCheckbox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onFriendPermissionClicked(Friend.GRANT_MODIFY_OBJECTS, binding.friendPermEditCheckbox);
            }
        });
        binding.userPicView.setAlignTop(true);
        binding.userPicView.setVerticalFit(true);
        /* BUILD 9.60: tap the profile image for full screen;
         * tap the partner picture to open their profile. */
        ProfileImageViewer.attach(binding.userPicView);
        /* BUILD 9.63: long About/notes scroll in ProfileTextScrollBox (layout). */
        binding.userProfilePartnerPic.setClickable(true);
        binding.userProfilePartnerPic.setContentDescription(getString(R.string.button_view_profile));
        binding.userProfilePartnerPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onViewProfileClicked(view);
            }
        });
        binding.loadingLayout.setSwipeRefreshLayout(binding.swipeRefreshLayout);
        this.loadableMonitor.setLoadingLayout(binding.loadingLayout, getString(R.string.no_user_selected), getString(R.string.user_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout(binding.swipeRefreshLayout);
        return binding.getRoot();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$1(UserMainProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onAboutEditClicked(v);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$2(UserMainProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onChangePicClicked(v);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$3(UserMainProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onCopyAgentKeyClicked(v);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$4(UserMainProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onEditNotesClicked(v);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$5(UserMainProfileTab this$0, View v) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        this$0.onViewProfileClicked(v);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.friendRights.unsubscribe();
        this.binding = null;
        super.onDestroyView();
    }

    protected void onEditNotesClicked(View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        if (getChatterID() == null || (activity = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserNotesEditFragment.class, ChatterFragment.INSTANCE.makeSelection(getChatterID()));
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        UserProfileTabMainBinding binding = this.binding;
        if (getView() != null && binding != null) {
            try {
                AvatarPropertiesReply avatarPropertiesReply = this.avatarProperties.get();
                binding.userPicView.setAssetID(avatarPropertiesReply.PropertiesData_Field.ImageID);
                /* BUILD 9.69: empty About card hides
                 * (self keeps it - Edit lives inside);
                 * hero hides on known zero image. */
                binding.userPicView.setVisibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.visibility(
                                com.lumiyaviewer.lumiya.ui
                                        .common.ProfileCards
                                        .heroVisible(
                                        avatarPropertiesReply
                                                .PropertiesData_Field
                                                .ImageID)));
                String aboutText = SLMessage.INSTANCE.stringFromVariableUTF(avatarPropertiesReply.PropertiesData_Field.AboutText);
                boolean selfProfile = getChatterID() instanceof ChatterID.ChatterIDUser
                        && getUserManager() != null
                        && ((ChatterID.ChatterIDUser) getChatterID()).getUuid().equals(getUserManager().getUserID());
                binding.userProfileAboutCardView.setVisibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.visibility(
                                com.lumiyaviewer.lumiya.ui
                                        .common.ProfileCards
                                        .aboutVisible(aboutText,
                                                selfProfile)));
                ProfileTextLinkifier.applyTo(binding.userProfileAboutText, aboutText, getChatterID() != null ? getChatterID().getAgentUUID() : null, getUserManager());
                String ageText = getAge(avatarPropertiesReply);
                binding.textProfileAge.setText(ageText);
                binding.textProfileAge.setVisibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.visibility(
                                !com.lumiyaviewer.lumiya.ui
                                        .common.ProfileCards
                                        .isBlank(ageText)));
                if (this.partnerNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever = this.partnerNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever);
                    chatterNameRetriever.dispose();
                    this.partnerNameRetriever = null;
                }
                UUID uuid = avatarPropertiesReply.PropertiesData_Field.PartnerID;
                if (uuid == null || uuid.equals(UUIDPool.ZeroUUID) || getChatterID() == null) {
                    binding.userPartnerCardView.setVisibility(8);
                    binding.userProfilePartnerPic.setChatterID(null, null);
                } else {
                    ChatterID.Companion companion = ChatterID.INSTANCE;
                    ChatterID chatterID = getChatterID();
                    Intrinsics.checkNotNull(chatterID);
                    ChatterID.ChatterIDUser userChatterID = companion.getUserChatterID(chatterID.getAgentUUID(), uuid);
                    binding.userPartnerCardView.setVisibility(0);
                    this.partnerNameRetriever = new ChatterNameRetriever(userChatterID, this.onPartnerNameReady, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
                }
                String trim = StringsKt.trim((CharSequence) SLMessage.INSTANCE.stringFromVariableOEM(avatarPropertiesReply.PropertiesData_Field.ProfileURL)).toString();
                boolean z = true;
                if (trim.length() == 0) {
                    binding.userWebProfileCardView.setVisibility(8);
                } else {
                    binding.userWebProfileLink.setText(trim);
                    Linkify.addLinks(binding.userWebProfileLink, 15);
                    binding.userWebProfileCardView.setVisibility(0);
                }
                String trim2 = StringsKt.trim((CharSequence) SLMessage.INSTANCE.stringFromVariableUTF(this.avatarNotes.get().Data_Field.Notes)).toString();
                if (trim2.length() != 0) {
                    z = false;
                }
                if (z) {
                    binding.textProfileNotesText.setText(R.string.user_notes_no_notes);
                    binding.textProfileNotesText.setMovementMethod(null);
                    binding.textProfileNotesText.setTypeface(null, 2);
                    binding.userProfileNotesCaption.setVisibility(8);
                } else {
                    ProfileTextLinkifier.applyTo(binding.textProfileNotesText, trim2, getChatterID() != null ? getChatterID().getAgentUUID() : null, getUserManager());
                    binding.textProfileNotesText.setTypeface(null, 0);
                    binding.userProfileNotesCaption.setVisibility(0);
                }
                binding.textProfileOnline.setText(getString(this.onlineStatus.get().booleanValue() ? R.string.profile_user_online : R.string.profile_user_offline));
            } catch (SubscriptionData.DataNotReadyException e) {
                Debug.Warning(e);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        View view = getView();
        UserProfileTabMainBinding binding = this.binding;
        this.loadableMonitor.unsubscribeAll();
        if (this.partnerNameRetriever != null) {
            ChatterNameRetriever chatterNameRetriever = this.partnerNameRetriever;
            Intrinsics.checkNotNull(chatterNameRetriever);
            chatterNameRetriever.dispose();
            this.partnerNameRetriever = null;
        }
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDUser)) {
            this.friendRights.unsubscribe();
            if (view != null && binding != null) {
                binding.textProfileAgentKey.setText("");
                binding.aboutEditButton.setVisibility(8);
                binding.changePicButton.setVisibility(8);
                binding.friendPermissionsCardView.setVisibility(8);
                return;
            }
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDUser) chatterID).getUuid();
        SubscriptionData<UUID, AvatarPropertiesReply> subscriptionData = this.avatarProperties;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getAvatarProperties().getPool(), chatterUUID);
        SubscriptionData<UUID, Boolean> subscriptionData2 = this.onlineStatus;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData2.subscribe(userManager2.getChatterList().getFriendManager().getOnlineStatus(), chatterUUID);
        UserManager userManagerRights = getUserManager();
        Intrinsics.checkNotNull(userManagerRights);
        this.friendRights.subscribe(userManagerRights.getChatterList().getFriendManager().getFriendRights(), chatterUUID);
        SubscriptionData<UUID, AvatarNotesReply> subscriptionData3 = this.avatarNotes;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData3.subscribe(userManager3.getAvatarNotes().getPool(), chatterUUID);
        if (view != null && binding != null) {
            binding.textProfileAgentKey.setText(chatterUUID.toString());
            UserManager userManager4 = getUserManager();
            Intrinsics.checkNotNull(userManager4);
            boolean equals = chatterUUID.equals(userManager4.getUserID());
            binding.aboutEditButton.setVisibility(equals ? 0 : 8);
            binding.changePicButton.setVisibility(equals ? 0 : 8);
            refreshFriendPermissionsCard();
        }
    }

    /* BUILD 9.57 friend permissions card. */

    /* Decision for a checkbox toggle: granting
     * edit-my-things confirms first (Firestorm); every
     * other toggle, including revoking it, applies now. */
    public static int friendPermissionAction(int currentMask,
            int bit, boolean grant) {
        int newMask = FriendManager.mergeFriendRights(
                currentMask, bit, grant);
        return FriendManager.needsModifyConfirmation(
                currentMask, newMask)
                ? PERM_ACTION_CONFIRM_MODIFY : PERM_ACTION_APPLY;
    }

    /* Card state from encoded rights: visible only for a
     * friend who is not self; checkboxes mirror
     * rightsGiven; map is disabled (and shown unchecked)
     * while online is off, the Firestorm profile
     * coupling. */
    public static void applyFriendPermissionsState(View card,
            CheckBox online, CheckBox map, CheckBox edit,
            int encodedRights, boolean isSelf) {
        if (isSelf || encodedRights
                == FriendManager.NO_FRIEND_RIGHTS) {
            card.setVisibility(View.GONE);
            return;
        }
        int given = FriendManager.decodeRightsGiven(encodedRights);
        boolean onlineGranted =
                (given & Friend.GRANT_ONLINE_STATUS) != 0;
        card.setVisibility(View.VISIBLE);
        online.setChecked(onlineGranted);
        map.setChecked(onlineGranted
                && (given & Friend.GRANT_MAP_LOCATION) != 0);
        map.setEnabled(onlineGranted);
        edit.setChecked(
                (given & Friend.GRANT_MODIFY_OBJECTS) != 0);
    }

    private void refreshFriendPermissionsCard() {
        UserProfileTabMainBinding binding = this.binding;
        if (getView() == null || binding == null
                || !(getChatterID()
                        instanceof ChatterID.ChatterIDUser)) {
            return;
        }
        UUID chatterUUID =
                ((ChatterID.ChatterIDUser) getChatterID()).getUuid();
        UserManager userManager = getUserManager();
        boolean isSelf = userManager != null
                && chatterUUID.equals(userManager.getUserID());
        /* The pool is the change notification; the row is
         * the state. Reading it directly keeps the card
         * correct on first paint and immediately after an
         * optimistic toggle, before the pool redelivers. */
        Friend friend = userManager != null
                ? userManager.getChatterList()
                        .getFriendManager()
                        .getFriend(chatterUUID)
                : null;
        Integer encoded = Integer.valueOf(friend != null
                ? FriendManager.encodeRights(
                        friend.getRightsGiven(),
                        friend.getRightsHas())
                : FriendManager.NO_FRIEND_RIGHTS);
        applyFriendPermissionsState(
                binding.friendPermissionsCardView,
                binding.friendPermOnlineCheckbox,
                binding.friendPermMapCheckbox,
                binding.friendPermEditCheckbox,
                encoded.intValue(), isSelf);
    }

    private void onFriendPermissionClicked(final int bit,
            CheckBox checkBox) {
        UserManager userManager = getUserManager();
        if (userManager == null
                || !(getChatterID()
                        instanceof ChatterID.ChatterIDUser)) {
            refreshFriendPermissionsCard();
            return;
        }
        final UUID chatterUUID =
                ((ChatterID.ChatterIDUser) getChatterID()).getUuid();
        Friend friend = userManager.getChatterList()
                .getFriendManager().getFriend(chatterUUID);
        if (friend == null
                || chatterUUID.equals(userManager.getUserID())) {
            refreshFriendPermissionsCard();
            return;
        }
        final int currentMask = friend.getRightsGiven();
        final boolean grant = checkBox.isChecked();
        final int newMask = FriendManager.mergeFriendRights(
                currentMask, bit, grant);
        if (friendPermissionAction(currentMask, bit, grant)
                == PERM_ACTION_CONFIRM_MODIFY) {
            /* Revert until confirmed; cancelling leaves the
             * permission ungranted, as in Firestorm. */
            refreshFriendPermissionsCard();
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.friend_perm_edit_confirm_title)
                    .setMessage(R.string.friend_perm_edit_confirm_message)
                    .setPositiveButton(
                            R.string.friend_perm_edit_confirm_grant,
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(
                                        DialogInterface dialog,
                                        int which) {
                                    applyFriendPermission(
                                            chatterUUID, newMask);
                                }
                            })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return;
        }
        applyFriendPermission(chatterUUID, newMask);
    }

    private void applyFriendPermission(UUID chatterUUID,
            int newMask) {
        UserManager userManager = getUserManager();
        SLAgentCircuit circuit = userManager != null
                ? userManager.getActiveAgentCircuit() : null;
        if (circuit == null) {
            refreshFriendPermissionsCard();
            return;
        }
        /* Sends GrantUserRights (complete mask) and applies
         * it optimistically + persisted; the pool update
         * refreshes this card, the echo reconciles. */
        circuit.GrantFriendRights(chatterUUID, newMask);
        refreshFriendPermissionsCard();
    }

    protected void onViewProfileClicked(View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        if (getChatterID() != null) {
            try {
                UUID uuid = this.avatarProperties.get().PropertiesData_Field.PartnerID;
                if (uuid == null || uuid.equals(UUIDPool.ZeroUUID) || getChatterID() == null || (activity = getActivity()) == null) {
                    return;
                }
                UserProfileFragment.Companion companion = UserProfileFragment.INSTANCE;
                ChatterID.Companion companion2 = ChatterID.INSTANCE;
                ChatterID chatterID = getChatterID();
                Intrinsics.checkNotNull(chatterID);
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserProfileFragment.class, companion.makeSelection(companion2.getUserChatterID(chatterID.getAgentUUID(), uuid)));
            } catch (SubscriptionData.DataNotReadyException e) {
                Debug.Warning(e);
            }
        }
    }
}
