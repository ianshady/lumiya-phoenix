package com.lumiyaviewer.lumiya.ui.common;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListEntry;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteType;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.SLGroupInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.ChatNewActivity;
import com.lumiyaviewer.lumiya.ui.chat.GroupNoticeFragment;
import com.lumiyaviewer.lumiya.ui.chat.PayUserFragment;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.chat.profiles.GroupProfileFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: UserFunctionsFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000r\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\t\b&\u0018\u0000 >2\u00020\u00012\u00020\u0002:\u0001>B\u0005¢\u0006\u0002\u0010\u0003J\b\u0010\f\u001a\u00020\rH\u0002J\b\u0010\u000e\u001a\u00020\rH\u0002J\u0012\u0010\u000f\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0004J\u001a\u0010\u0012\u001a\u00020\r2\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0018\u0010\u0017\u001a\u00020\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u001a\u0010\u0018\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0019\u001a\u00020\u000bH\u0002J\u0012\u0010\u001a\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0002J \u0010\u001b\u001a\u00020\r2\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0012\u0010\u001e\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0002J\u0010\u0010\u001f\u001a\u00020\r2\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0018\u0010 \u001a\u00020\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0018\u0010!\u001a\u00020\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0010\u0010\"\u001a\u00020\r2\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0012\u0010#\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0002J\u0012\u0010$\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0002J\u0012\u0010%\u001a\u00020\r2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0004J\b\u0010&\u001a\u00020\rH\u0002J\b\u0010'\u001a\u00020\u000bH\u0004J\u0012\u0010(\u001a\u00020\r2\b\u0010)\u001a\u0004\u0018\u00010*H\u0016J\u0018\u0010+\u001a\u00020\r2\u0006\u0010,\u001a\u00020-2\u0006\u0010.\u001a\u00020/H\u0016J\u0012\u00100\u001a\u00020\r2\b\u0010\u0004\u001a\u0004\u0018\u00010\u0007H\u0017J\u0010\u00101\u001a\u00020\r2\u0006\u00102\u001a\u000203H\u0007J\u0010\u00104\u001a\u00020\u000b2\u0006\u00105\u001a\u000206H\u0016J\u0010\u00107\u001a\u00020\r2\u0006\u0010,\u001a\u00020-H\u0016J\b\u00108\u001a\u00020\rH\u0016J\b\u00109\u001a\u00020\rH\u0016J\u0017\u0010:\u001a\u00020\r2\b\u0010;\u001a\u0004\u0018\u00010\u000bH\u0017¢\u0006\u0002\u0010<J\u001a\u0010=\u001a\u00020\r2\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0002R \u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u000b0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006?"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/UserFunctionsFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "()V", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "getCurrentLocationInfo", "()Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "voiceLoggedIn", "", "handleEnableVoice", "", "handlePlayParcelMedia", "handleStartVoice", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "handleTeleportTo", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "chatterIDUser", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "handleUserAddFriend", "handleUserCloseChat", "z", "handleUserMute", "handleUserOfferTeleport", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "handleUserOpenChat", "handleUserPayUser", "handleUserRemoveFriend", "handleUserRequestTeleport", "handleUserShareObject", "handleUserUnblock", "handleUserUnmute", "handleUserViewProfile", "handleViewLocationDetails", "isVoiceLoggedIn", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCurrentLocationChanged", "onGlobalOptionsChanged", "globalOptionsChangedEvent", "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "onOptionsItemSelected", "menuItem", "Landroid/view/MenuItem;", "onPrepareOptionsMenu", "onStart", "onStop", "onVoiceLoginStatusChanged", "bool", "(Ljava/lang/Boolean;)V", "performTeleportTo", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class UserFunctionsFragment extends ChatterReloadableFragment implements ReloadableFragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final SubscriptionData<SubscriptionSingleKey, Boolean> voiceLoggedIn = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda7
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            UserFunctionsFragment.voiceLoggedIn$lambda$0(UserFunctionsFragment.this, ((Boolean) obj).booleanValue());
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda8
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            UserFunctionsFragment.currentLocationInfo$lambda$1(UserFunctionsFragment.this, (CurrentLocationInfo) obj);
        }
    }, null, 4, null);

    /* JADX INFO: compiled from: UserFunctionsFragment.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ChatterID.ChatterType.values().length];
            try {
                iArr[ChatterID.ChatterType.Group.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ChatterID.ChatterType.User.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID) {
        return INSTANCE.makeSelection(chatterID);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceLoggedIn$lambda$0(UserFunctionsFragment this$0, boolean obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceLoginStatusChanged(Boolean.valueOf(obj));
    }

    protected final SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> getCurrentLocationInfo() {
        return this.currentLocationInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void currentLocationInfo$lambda$1(UserFunctionsFragment this$0, CurrentLocationInfo obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onCurrentLocationChanged(obj);
    }

    private final void handleEnableVoice() {
        new AlertDialog.Builder(requireContext()).setMessage(getString(R.string.enable_voice_question)).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda9
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserFunctionsFragment.handleEnableVoice$lambda$2(dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda10
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).setCancelable(true).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleEnableVoice$lambda$2(DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        GlobalOptions.INSTANCE.getInstance().enableVoice();
    }

    private final void handlePlayParcelMedia() {
        StreamingMediaService.Companion companion = StreamingMediaService.INSTANCE;
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        companion.startStreamingMediaService(contextRequireContext, getUserManager());
    }

    private final void handleTeleportTo(final SLAgentCircuit agentCircuit, final ChatterID.ChatterIDUser chatterIDUser) {
        if (agentCircuit != null) {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getActivity());
            builder.setMessage(getString(R.string.teleport_to_user_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    UserFunctionsFragment.handleTeleportTo$lambda$4(UserFunctionsFragment.this, agentCircuit, chatterIDUser, dialogInterface, i);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            });
            builder.create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleTeleportTo$lambda$4(UserFunctionsFragment this$0, SLAgentCircuit $agentCircuit, ChatterID.ChatterIDUser chatterIDUser, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterIDUser, "$chatterIDUser");
        dialogInterface.dismiss();
        this$0.performTeleportTo($agentCircuit, chatterIDUser);
    }

    private final void handleUserAddFriend(final SLAgentCircuit agentCircuit, final ChatterID.ChatterIDUser chatterIDUser) {
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        TextFieldDialogBuilder textFieldDialogBuilder = new TextFieldDialogBuilder(contextRequireContext);
        String string = getString(R.string.offer_friendship_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        textFieldDialogBuilder.setTitle(string);
        String string2 = getString(R.string.default_friendship_message);
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        textFieldDialogBuilder.setDefaultText(string2);
        textFieldDialogBuilder.setOnTextEnteredListener(new TextFieldDialogBuilder.OnTextEnteredListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment.handleUserAddFriend.1
            @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder.OnTextEnteredListener
            public void onTextEntered(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                agentCircuit.AddFriend(chatterIDUser.getUuid(), str);
            }
        });
        textFieldDialogBuilder.show();
    }

    private final void handleUserCloseChat(ChatterID chatterID, boolean z) {
        UserManager userManager;
        if (chatterID == null || (userManager = chatterID.getUserManager()) == null) {
            return;
        }
        ActiveChattersManager activeChattersManager = userManager.getChatterList().getActiveChattersManager();
        boolean z2 = z || chatterID.getChatterType() == ChatterID.ChatterType.Group;
        activeChattersManager.markChatterInactive(chatterID, z2);
        if (this instanceof ChatFragment) {
            FragmentActivity activity = ((ChatFragment) this).getActivity();
            if ((activity instanceof DetailsActivity) && !((DetailsActivity) activity).closeDetailsFragment(this) && (activity instanceof ChatNewActivity)) {
                DetailsActivity.INSTANCE.showDetails(activity, ChatFragmentActivityFactory.INSTANCE.getInstance(), ChatFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getLocalChatterID(userManager.getUserID())));
            }
        }
    }

    private final void handleUserMute(final ChatterID chatterID) {
        final String resolvedName;
        CharSequence[] charSequenceArr;
        final UserManager userManager = getUserManager();
        if (chatterID == null || userManager == null) {
            return;
        }
        ChatterNameRetriever nameRetriever = getNameRetriever();
        String retrievedName = nameRetriever != null ? nameRetriever.getResolvedName() : null;
        if (retrievedName == null) {
            String string = getString(R.string.name_loading_title);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            resolvedName = string;
        } else {
            resolvedName = retrievedName;
        }
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle(getString(R.string.block_confirm_message, resolvedName)).setCancelable(true);
        if (userManager.getActiveAgentCircuit() != null) {
            String string2 = getString(R.string.mute_action_description);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            String string3 = getString(R.string.block_action_description);
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            charSequenceArr = new CharSequence[]{string2, string3};
        } else {
            String string4 = getString(R.string.mute_action_description);
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            charSequenceArr = new CharSequence[]{string4};
        }
        CharSequence[] charSequenceArr2 = charSequenceArr;
        final AtomicInteger choice = new AtomicInteger(0);
        builder.setSingleChoiceItems(charSequenceArr2, 0, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda11
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserFunctionsFragment.handleUserMute$lambda$6(choice, dialogInterface, i);
            }
        });
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda12
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserFunctionsFragment.handleUserMute$lambda$7(choice, UserFunctionsFragment.this, chatterID, userManager, resolvedName, dialogInterface, i);
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleUserMute$lambda$6(AtomicInteger choice, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(choice, "$choice");
        choice.set(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleUserMute$lambda$7(AtomicInteger choice, UserFunctionsFragment this$0, ChatterID $chatterID, UserManager $userManager, String resolvedName, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(choice, "$choice");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(resolvedName, "$resolvedName");
        if (choice.get() == 0) {
            this$0.handleUserCloseChat($chatterID, true);
            return;
        }
        if (choice.get() == 1) {
            SLAgentCircuit activeAgentCircuit = $userManager.getActiveAgentCircuit();
            if (activeAgentCircuit != null) {
                if ($chatterID instanceof ChatterID.ChatterIDUser) {
                    SLModules modules = activeAgentCircuit.getModules();
                    Intrinsics.checkNotNull(modules);
                    modules.getMuteList().Block(new MuteListEntry(MuteType.AGENT, ((ChatterID.ChatterIDUser) $chatterID).getUuid(), resolvedName, 15));
                } else if ($chatterID instanceof ChatterID.ChatterIDGroup) {
                    SLModules modules2 = activeAgentCircuit.getModules();
                    Intrinsics.checkNotNull(modules2);
                    modules2.getMuteList().Block(new MuteListEntry(MuteType.GROUP, ((ChatterID.ChatterIDGroup) $chatterID).getUuid(), resolvedName, 15));
                }
            }
            this$0.handleUserCloseChat($chatterID, true);
        }
    }

    private final void handleUserOfferTeleport(UserManager userManager, final SLAgentCircuit agentCircuit, final ChatterID.ChatterIDUser chatterIDUser) {
        ParcelData parcelData;
        CurrentLocationInfo currentLocationInfoSnapshot = userManager.getCurrentLocationInfoSnapshot();
        String str = "";
        if (currentLocationInfoSnapshot != null && (parcelData = currentLocationInfoSnapshot.getParcelDataValue()) != null) {
            String strNullToEmpty = Strings.nullToEmpty(parcelData.getName());
            Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
            str = strNullToEmpty;
        }
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        TextFieldDialogBuilder textFieldDialogBuilder = new TextFieldDialogBuilder(contextRequireContext);
        String string = getString(R.string.offer_teleport_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        textFieldDialogBuilder.setTitle(string);
        textFieldDialogBuilder.setDefaultText("Join me in " + str);
        textFieldDialogBuilder.setOnTextEnteredListener(new TextFieldDialogBuilder.OnTextEnteredListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment.handleUserOfferTeleport.1
            @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder.OnTextEnteredListener
            public void onTextEntered(String str2) {
                Intrinsics.checkNotNullParameter(str2, "str2");
                agentCircuit.OfferTeleport(chatterIDUser.getUuid(), str2);
            }
        });
        textFieldDialogBuilder.show();
    }

    private final void handleUserOpenChat(ChatterID chatterID) {
        DetailsActivity.INSTANCE.showDetails(getActivity(), ChatFragmentActivityFactory.INSTANCE.getInstance(), ChatFragment.INSTANCE.makeSelection(chatterID));
    }

    private final void handleUserPayUser(ChatterID.ChatterIDUser chatterIDUser) {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, PayUserFragment.class, ChatterFragment.INSTANCE.makeSelection(chatterIDUser));
    }

    private final void handleUserRemoveFriend(final SLAgentCircuit agentCircuit, final ChatterID.ChatterIDUser chatterIDUser) {
        String resolvedName;
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        ChatterNameRetriever nameRetriever = getNameRetriever();
        if (nameRetriever == null || (resolvedName = nameRetriever.getResolvedName()) == null) {
            resolvedName = getString(R.string.name_loading_title);
            Intrinsics.checkNotNullExpressionValue(resolvedName, "getString(...)");
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String string = getString(R.string.delete_friend_title_format);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String str = String.format(string, Arrays.copyOf(new Object[]{resolvedName}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        builder.setMessage(str).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserFunctionsFragment.handleUserRemoveFriend$lambda$9(agentCircuit, chatterIDUser, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleUserRemoveFriend$lambda$9(SLAgentCircuit agentCircuit, ChatterID.ChatterIDUser chatterIDUser, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(agentCircuit, "$agentCircuit");
        Intrinsics.checkNotNullParameter(chatterIDUser, "$chatterIDUser");
        dialogInterface.dismiss();
        agentCircuit.RemoveFriend(chatterIDUser.getUuid());
    }

    private final void handleUserRequestTeleport(final SLAgentCircuit agentCircuit, final ChatterID.ChatterIDUser chatterIDUser) {
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        TextFieldDialogBuilder textFieldDialogBuilder = new TextFieldDialogBuilder(contextRequireContext);
        String string = getString(R.string.request_teleport_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        textFieldDialogBuilder.setTitle(string);
        textFieldDialogBuilder.setOnTextEnteredListener(new TextFieldDialogBuilder.OnTextEnteredListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment.handleUserRequestTeleport.1
            @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder.OnTextEnteredListener
            public void onTextEntered(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                agentCircuit.RequestTeleport(chatterIDUser.getUuid(), str);
            }
        });
        textFieldDialogBuilder.show();
    }

    private final void handleUserShareObject(ChatterID.ChatterIDUser chatterIDUser) {
        InventoryActivity.Companion companion = InventoryActivity.INSTANCE;
        Context context = getContext();
        UUID agentUUID = chatterIDUser.getAgentUUID();
        UUID chatterUUID = chatterIDUser.getUuid();
        ChatterNameRetriever nameRetriever = getNameRetriever();
        startActivity(companion.makeTransferIntent(context, agentUUID, chatterUUID, nameRetriever != null ? nameRetriever.getResolvedName() : null));
    }

    private final void handleUserUnblock(final ChatterID chatterID) {
        final String resolvedName;
        final UserManager userManager = getUserManager();
        if (chatterID == null || userManager == null) {
            return;
        }
        ChatterNameRetriever nameRetriever = getNameRetriever();
        String retrievedName = nameRetriever != null ? nameRetriever.getResolvedName() : null;
        if (retrievedName == null) {
            resolvedName = getString(R.string.name_loading_title);
            Intrinsics.checkNotNullExpressionValue(resolvedName, "getString(...)");
        } else {
            resolvedName = retrievedName;
        }
        new android.app.AlertDialog.Builder(requireContext()).setMessage(getString(R.string.unblock_confirm_message, resolvedName)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserFunctionsFragment.handleUserUnblock$lambda$11(userManager, chatterID, resolvedName, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserFunctionsFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleUserUnblock$lambda$11(UserManager $userManager, ChatterID $chatterID, String resolvedName, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(resolvedName, "$resolvedName");
        dialogInterface.dismiss();
        $userManager.getChatterList().getActiveChattersManager().unmuteChatter($chatterID);
        SLAgentCircuit activeAgentCircuit = $userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            if ($chatterID instanceof ChatterID.ChatterIDUser) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                modules.getMuteList().Unblock(new MuteListEntry(MuteType.AGENT, ((ChatterID.ChatterIDUser) $chatterID).getUuid(), resolvedName, 15));
            } else if ($chatterID instanceof ChatterID.ChatterIDGroup) {
                SLModules modules2 = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules2);
                modules2.getMuteList().Unblock(new MuteListEntry(MuteType.GROUP, ((ChatterID.ChatterIDGroup) $chatterID).getUuid(), resolvedName, 15));
            }
        }
    }

    private final void handleUserUnmute(ChatterID chatterID) {
        UserManager userManager = getUserManager();
        if (chatterID == null || userManager == null) {
            return;
        }
        userManager.getChatterList().getActiveChattersManager().unmuteChatter(chatterID);
    }

    private final void handleViewLocationDetails() {
        CurrentLocationInfo currentLocationInfoSnapshot;
        ParcelData parcelData;
        FragmentActivity activity;
        UserManager userManager = getUserManager();
        if (userManager == null || (currentLocationInfoSnapshot = userManager.getCurrentLocationInfoSnapshot()) == null || (parcelData = currentLocationInfoSnapshot.getParcelDataValue()) == null || (activity = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, ParcelPropertiesFragment.class, ParcelPropertiesFragment.INSTANCE.makeSelection(userManager.getUserID(), parcelData));
    }

    private final void performTeleportTo(SLAgentCircuit agentCircuit, ChatterID.ChatterIDUser chatterIDUser) {
        if (agentCircuit != null) {
            SLModules modules = agentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            LLVector3 nearbyAgentLocation = modules.getMinimap().getNearbyAgentLocation(chatterIDUser.getUuid());
            if (nearbyAgentLocation != null) {
                if (agentCircuit.TeleportToLocalPosition(nearbyAgentLocation)) {
                    Context contextRequireContext = requireContext();
                    Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
                    new TeleportProgressDialog(contextRequireContext, getUserManager(), R.string.teleporting_progress_message).show();
                    return;
                }
                return;
            }
            SLModules modules2 = agentCircuit.getModules();
            Intrinsics.checkNotNull(modules2);
            if (modules2.getWorldMap().TeleportToAgent(chatterIDUser.getUuid())) {
                Context contextRequireContext2 = requireContext();
                Intrinsics.checkNotNullExpressionValue(contextRequireContext2, "requireContext(...)");
                new TeleportProgressDialog(contextRequireContext2, getUserManager(), R.string.teleporting_progress_message).show();
            }
        }
    }

    protected final void handleStartVoice(ChatterID chatterID) {
        CurrentLocationInfo currentLocationInfoSnapshot;
        VoiceChannelInfo parcelVoiceChannel;
        UserManager userManager = chatterID != null ? chatterID.getUserManager() : null;
        SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
        if (chatterID == null || userManager == null || activeAgentCircuit == null) {
            return;
        }
        if (chatterID.getChatterType() == ChatterID.ChatterType.User) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            SLVoice voice = modules.getVoice();
            UUID optionalChatterUUID = chatterID.getOptionalChatterUUID();
            Intrinsics.checkNotNull(optionalChatterUUID);
            voice.userVoiceChatRequest(optionalChatterUUID);
            return;
        }
        if (chatterID.getChatterType() == ChatterID.ChatterType.Group) {
            SLModules modules2 = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules2);
            SLVoice voice2 = modules2.getVoice();
            UUID optionalChatterUUID2 = chatterID.getOptionalChatterUUID();
            Intrinsics.checkNotNull(optionalChatterUUID2);
            voice2.groupVoiceChatRequest(optionalChatterUUID2);
            return;
        }
        if (chatterID.getChatterType() != ChatterID.ChatterType.Local || (currentLocationInfoSnapshot = userManager.getCurrentLocationInfoSnapshot()) == null || (parcelVoiceChannel = currentLocationInfoSnapshot.getParcelVoiceChannel()) == null) {
            return;
        }
        SLModules modules3 = activeAgentCircuit.getModules();
        Intrinsics.checkNotNull(modules3);
        modules3.getVoice().nearbyVoiceChatRequest(parcelVoiceChannel);
    }

    protected final void handleUserViewProfile(ChatterID chatterID) {
        FragmentActivity activity;
        if (chatterID == null || !chatterID.isValidUUID() || (activity = getActivity()) == null) {
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[chatterID.getChatterType().ordinal()]) {
            case 1:
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupProfileFragment.class, ChatterReloadableFragment.INSTANCE.makeSelection(chatterID));
                break;
            case 2:
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(chatterID));
                break;
        }
    }

    protected final boolean isVoiceLoggedIn() {
        Boolean data = this.voiceLoggedIn.getData();
        if (data != null) {
            return data.booleanValue();
        }
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        menuInflater.inflate(R.menu.user_list_context_menu, menu);
    }

    public void onCurrentLocationChanged(CurrentLocationInfo currentLocationInfo) {
        FragmentActivity activity = getActivity();
        if (activity != null) {
            activity.supportInvalidateOptionsMenu();
        }
    }

    @EventHandler
    public final void onGlobalOptionsChanged(GlobalOptions.GlobalOptionsChangedEvent globalOptionsChangedEvent) {
        Intrinsics.checkNotNullParameter(globalOptionsChangedEvent, "globalOptionsChangedEvent");
        FragmentActivity activity = getActivity();
        if (activity != null) {
            activity.supportInvalidateOptionsMenu();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        ChatterID chatterID = getChatterID();
        UserManager userManager = chatterID != null ? chatterID.getUserManager() : null;
        if (chatterID != null && userManager != null) {
            SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
            switch (menuItem.getItemId()) {
                case R.id.item_add_friend /* com.lumiyaviewer.lumiya.R.id.item_add_friend */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleUserAddFriend(activeAgentCircuit, (ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_close /* com.lumiyaviewer.lumiya.R.id.item_close */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) || (chatterID instanceof ChatterID.ChatterIDGroup)) {
                        handleUserCloseChat(chatterID, false);
                    }
                    return true;
                case R.id.item_close_and_mute /* com.lumiyaviewer.lumiya.R.id.item_close_and_mute */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) || (chatterID instanceof ChatterID.ChatterIDGroup)) {
                        handleUserMute(chatterID);
                    }
                    return true;
                case R.id.item_enable_voice /* com.lumiyaviewer.lumiya.R.id.item_enable_voice */:
                    handleEnableVoice();
                    return true;
                case R.id.item_location_details /* com.lumiyaviewer.lumiya.R.id.item_location_details */:
                    handleViewLocationDetails();
                    return true;
                case R.id.item_offer_teleport /* com.lumiyaviewer.lumiya.R.id.item_offer_teleport */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleUserOfferTeleport(userManager, activeAgentCircuit, (ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_open_chat /* com.lumiyaviewer.lumiya.R.id.item_open_chat */:
                    handleUserOpenChat(chatterID);
                    return true;
                case R.id.item_pay_user /* com.lumiyaviewer.lumiya.R.id.item_pay_user */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleUserPayUser((ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_play_parcel_media /* com.lumiyaviewer.lumiya.R.id.item_play_parcel_media */:
                    handlePlayParcelMedia();
                    return true;
                case R.id.item_remove_friend /* com.lumiyaviewer.lumiya.R.id.item_remove_friend */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleUserRemoveFriend(activeAgentCircuit, (ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_request_teleport /* com.lumiyaviewer.lumiya.R.id.item_request_teleport */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleUserRequestTeleport(activeAgentCircuit, (ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_send_group_notice /* com.lumiyaviewer.lumiya.R.id.item_send_group_notice */:
                    FragmentActivity activity = getActivity();
                    if (activity != null) {
                        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupNoticeFragment.class, GroupNoticeFragment.INSTANCE.makeSelection(chatterID));
                    }
                    return true;
                case R.id.item_share_object /* com.lumiyaviewer.lumiya.R.id.item_share_object */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleUserShareObject((ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_start_voice /* com.lumiyaviewer.lumiya.R.id.item_start_voice */:
                    handleStartVoice(chatterID);
                    return true;
                case R.id.item_teleport_to /* com.lumiyaviewer.lumiya.R.id.item_teleport_to */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) && activeAgentCircuit != null) {
                        handleTeleportTo(activeAgentCircuit, (ChatterID.ChatterIDUser) chatterID);
                    }
                    return true;
                case R.id.item_unblock /* com.lumiyaviewer.lumiya.R.id.item_unblock */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) || (chatterID instanceof ChatterID.ChatterIDGroup)) {
                        handleUserUnblock(chatterID);
                    }
                    return true;
                case R.id.item_unmute /* com.lumiyaviewer.lumiya.R.id.item_unmute */:
                    if ((chatterID instanceof ChatterID.ChatterIDUser) || (chatterID instanceof ChatterID.ChatterIDGroup)) {
                        handleUserUnmute(chatterID);
                    }
                    return true;
                case R.id.item_view_profile /* com.lumiyaviewer.lumiya.R.id.item_view_profile */:
                    handleUserViewProfile(chatterID);
                    return true;
            }
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX WARN: Code duplicated, block: B:212:0x0304  */
    @Override // androidx.fragment.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
        boolean z2;
        boolean z;
        Friend friend;
        boolean z8;
        boolean z3;
        boolean z13;
        boolean z14;
        boolean canTeleportToLocation;
        boolean z15;
        boolean z4;
        ImmutableMap<UUID, AvatarGroupList.AvatarGroupEntry> immutableMap;
        Intrinsics.checkNotNullParameter(menu, "menu");
        super.onPrepareOptionsMenu(menu);
        int[] iArr = {R.id.item_open_chat, R.id.item_view_profile, R.id.item_location_details, R.id.item_play_parcel_media, R.id.item_send_group_notice, R.id.item_offer_teleport, R.id.item_request_teleport, R.id.item_teleport_to, R.id.item_pay_user, R.id.item_share_object, R.id.item_add_friend, R.id.item_remove_friend, R.id.item_close, R.id.item_close_and_mute, R.id.item_unmute, R.id.item_unblock, R.id.item_start_voice, R.id.item_enable_voice};
        ChatterID chatterID = getChatterID();
        UserManager userManager = chatterID != null ? chatterID.getUserManager() : null;
        if (chatterID == null || userManager == null) {
            for (int i : iArr) {
                MenuItem menuItemFindItem = menu.findItem(i);
                if (menuItemFindItem != null) {
                    menuItemFindItem.setVisible(false);
                }
            }
            return;
        }
        Debug.Printf("UserMenu: item type %s", chatterID.getChatterType());
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        CurrentLocationInfo data = this.currentLocationInfo.getData();
        boolean z5 = activeAgentCircuit != null;
        boolean z6 = chatterID instanceof ChatterID.ChatterIDLocal;
        boolean z7 = chatterID instanceof ChatterID.ChatterIDUser;
        boolean z9 = chatterID instanceof ChatterID.ChatterIDGroup;
        boolean z10 = false;
        boolean z11 = false;
        boolean voiceEnabled = GlobalOptions.INSTANCE.getInstance().getVoiceEnabled();
        boolean isVoiceLoggedIn = isVoiceLoggedIn();
        boolean z12 = false;
        boolean showEnableVoice = !voiceEnabled;
        if (!z6 || data == null) {
            z2 = false;
            z = showEnableVoice;
        } else {
            ParcelData parcelData = data.getParcelDataValue();
            if (parcelData != null) {
                z10 = true;
                z11 = !Strings.isNullOrEmpty(parcelData.getMediaURL());
            }
            z12 = voiceEnabled && isVoiceLoggedIn && data.getParcelVoiceChannel() != null;
            if (!showEnableVoice || data.getParcelVoiceChannel() == null) {
                z2 = z10;
                z = false;
            } else {
                z2 = z10;
                z = true;
            }
        }
        if (z9 || z7) {
            z12 = voiceEnabled ? isVoiceLoggedIn : false;
        }
        if (z7) {
            FriendManager friendManager = userManager.getChatterList().getFriendManager();
            UUID optionalChatterUUID = chatterID.getOptionalChatterUUID();
            Intrinsics.checkNotNull(optionalChatterUUID);
            friend = friendManager.getFriend(optionalChatterUUID);
        } else {
            friend = null;
        }
        boolean z16 = false;
        if (z7 || z9) {
            Chatter chatter = userManager.getChatterList().getActiveChattersManager().getChatter(chatterID);
            z16 = chatter != null ? chatter.getActive() : false;
            boolean muted = chatter != null ? chatter.getMuted() : false;
            if (activeAgentCircuit != null) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                z8 = modules.getMuteList().isMuted(chatterID.getOptionalChatterUUID(), z9 ? MuteType.GROUP : MuteType.AGENT);
                z3 = muted;
                z16 = z16;
            } else {
                z8 = false;
                z3 = muted;
            }
        } else {
            z8 = false;
            z3 = false;
        }
        boolean z17 = z7 && friend != null;
        boolean z18 = this instanceof ChatFragment;
        if (z7) {
            z13 = z17;
            z14 = this instanceof UserProfileFragment;
        } else {
            z13 = z17;
            z14 = z9 ? (Object) this instanceof GroupProfileFragment : false;
        }
        if (z7 && z5) {
            Intrinsics.checkNotNull(activeAgentCircuit);
            SLModules modules2 = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules2);
            canTeleportToLocation = modules2.getRlvController().canTeleportToLocation();
        } else {
            canTeleportToLocation = false;
        }
        boolean z19 = false;
        if (z7 && z5 && canTeleportToLocation) {
            Intrinsics.checkNotNull(activeAgentCircuit);
            SLModules modules3 = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules3);
            z19 = modules3.getMinimap().getNearbyAgentLocation(chatterID.getOptionalChatterUUID()) != null;
            if (friend != null) {
                z19 = z19 || (friend.getRightsHas() & 2) != 0;
            }
        }
        if (z9 && z5) {
            AvatarGroupList avatarGroupList = userManager.getChatterList().getGroupManager().getAvatarGroupList();
            AvatarGroupList.AvatarGroupEntry avatarGroupEntry = (avatarGroupList == null || (immutableMap = avatarGroupList.Groups) == null) ? null : immutableMap.get(chatterID.getOptionalChatterUUID());
            z15 = (avatarGroupEntry == null || (avatarGroupEntry.GroupPowers & SLGroupInfo.GP_NOTICES_SEND) == 0) ? false : true;
        } else {
            z15 = false;
        }
        int length = iArr.length;
        int i2 = 0;
        while (i2 < length) {
            boolean z110 = z15;
            int i4 = iArr[i2];
            ChatterID chatterID2 = chatterID;
            MenuItem findItem2 = menu.findItem(i4);
            if (findItem2 != null) {
                switch (i4) {
                    case R.id.item_add_friend /* com.lumiyaviewer.lumiya.R.id.item_add_friend */:
                        findItem2.setVisible(z7 && z5 && !z13);
                        break;
                    case R.id.item_close /* com.lumiyaviewer.lumiya.R.id.item_close */:
                        findItem2.setVisible(((z7 || z9) && z18) ? z16 : false);
                        break;
                    case R.id.item_close_and_mute /* com.lumiyaviewer.lumiya.R.id.item_close_and_mute */:
                        if ((!z7 && !z9) || !z18 || !z16) {
                            z4 = false;
                        } else if (z3 ? z8 : false) {
                            z4 = false;
                        } else {
                            z4 = true;
                        }
                        findItem2.setVisible(z4);
                        break;
                    case R.id.item_enable_voice /* com.lumiyaviewer.lumiya.R.id.item_enable_voice */:
                        findItem2.setVisible(z);
                        break;
                    case R.id.item_location_details /* com.lumiyaviewer.lumiya.R.id.item_location_details */:
                        findItem2.setVisible(z6 ? z2 : false);
                        break;
                    case R.id.item_offer_teleport /* com.lumiyaviewer.lumiya.R.id.item_offer_teleport */:
                        findItem2.setVisible(z7 ? z5 : false);
                        break;
                    case R.id.item_open_chat /* com.lumiyaviewer.lumiya.R.id.item_open_chat */:
                        findItem2.setVisible((z7 || z9) && !z18);
                        break;
                    case R.id.item_pay_user /* com.lumiyaviewer.lumiya.R.id.item_pay_user */:
                        findItem2.setVisible(z7 ? z5 : false);
                        break;
                    case R.id.item_play_parcel_media /* com.lumiyaviewer.lumiya.R.id.item_play_parcel_media */:
                        findItem2.setVisible((z6 && z2) ? z11 : false);
                        break;
                    case R.id.item_remove_friend /* com.lumiyaviewer.lumiya.R.id.item_remove_friend */:
                        findItem2.setVisible((z7 && z5) ? z13 : false);
                        break;
                    case R.id.item_request_teleport /* com.lumiyaviewer.lumiya.R.id.item_request_teleport */:
                        findItem2.setVisible(z7 ? z5 : false);
                        break;
                    case R.id.item_send_group_notice /* com.lumiyaviewer.lumiya.R.id.item_send_group_notice */:
                        findItem2.setVisible((z9 && z5) ? z110 : false);
                        break;
                    case R.id.item_share_object /* com.lumiyaviewer.lumiya.R.id.item_share_object */:
                        findItem2.setVisible(z7 ? z5 : false);
                        break;
                    case R.id.item_start_voice /* com.lumiyaviewer.lumiya.R.id.item_start_voice */:
                        findItem2.setVisible(z5 ? z12 : false);
                        break;
                    case R.id.item_teleport_to /* com.lumiyaviewer.lumiya.R.id.item_teleport_to */:
                        findItem2.setVisible((z7 && z5 && canTeleportToLocation) ? z19 : false);
                        break;
                    case R.id.item_unblock /* com.lumiyaviewer.lumiya.R.id.item_unblock */:
                        findItem2.setVisible(((z7 || z9) && z8) ? z5 : false);
                        break;
                    case R.id.item_unmute /* com.lumiyaviewer.lumiya.R.id.item_unmute */:
                        findItem2.setVisible((z7 || z9) && z3 && !z8);
                        break;
                    case R.id.item_view_profile /* com.lumiyaviewer.lumiya.R.id.item_view_profile */:
                        findItem2.setVisible((z7 || z9) && !z14);
                        break;
                }
            }
            i2++;
            z15 = z110;
            chatterID = chatterID2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment, com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        ChatterID chatterID = getChatterID();
        UserManager userManager = chatterID != null ? chatterID.getUserManager() : null;
        if (userManager != null) {
            this.voiceLoggedIn.subscribe(userManager.getVoiceLoggedIn(), SubscriptionSingleKey.Value);
            this.currentLocationInfo.subscribe(userManager.getCurrentLocationInfo(), SubscriptionSingleKey.Value);
        } else {
            this.voiceLoggedIn.unsubscribe();
            this.currentLocationInfo.unsubscribe();
        }
        EventBus.INSTANCE.getInstance().subscribe(this);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        this.voiceLoggedIn.unsubscribe();
        this.currentLocationInfo.unsubscribe();
        EventBus.INSTANCE.getInstance().unsubscribe(this);
        super.onStop();
    }

    public void onVoiceLoginStatusChanged(Boolean bool) {
        FragmentActivity activity = getActivity();
        if (activity != null) {
            activity.supportInvalidateOptionsMenu();
        }
    }

    /* JADX INFO: compiled from: UserFunctionsFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/UserFunctionsFragment$Companion;", "", "()V", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(ChatterID chatterID) {
            return ChatterFragment.INSTANCE.makeSelection(chatterID);
        }
    }
}
