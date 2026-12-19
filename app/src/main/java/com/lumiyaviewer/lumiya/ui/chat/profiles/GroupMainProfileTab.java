package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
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
import com.lumiyaviewer.lumiya.slproto.messages.AgentDataUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.AvatarPickerForInvite;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupMainProfileTab.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u000e\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\u0010\u0010\u001c\u001a\u00020\u00192\u0006\u0010\u001d\u001a\u00020\u0007H\u0002J\u000e\u0010\u001e\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010\u001f\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010 \u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ&\u0010!\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010%2\b\u0010&\u001a\u0004\u0018\u00010'H\u0016J\u0010\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u000bH\u0002J\u000e\u0010*\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010+\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010,\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\b\u0010-\u001a\u00020\u0019H\u0016J\u000e\u0010.\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bJ\u0012\u0010/\u001a\u00020\u00192\b\u00100\u001a\u0004\u0018\u000101H\u0014J\u000e\u00102\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bR\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\t0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\r0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u000f0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00110\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00150\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupMainProfileTab;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterReloadableFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "agentDataUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/AgentDataUpdate;", "founderNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "groupProfile", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "groupTitles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myGroupList", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "onFounderNameReady", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "onActiveGroupCheckboxClicked", "", "view", "Landroid/view/View;", "onAgentCircuit", "sLAgentCircuit", "onChangeRoleClicked", "onContributeLandClicked", "onCopyGroupKeyClicked", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onFounderNameUpdated", "chatterNameRetriever", "onInviteClicked", "onJoinClicked", "onLeaveClicked", "onLoadableDataChanged", "onShowInProfileCheckboxClicked", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "onViewProfileClicked", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupMainProfileTab extends ChatterReloadableFragment implements LoadableMonitor.OnLoadableDataChangedListener {
    private ChatterNameRetriever founderNameRetriever;
    private final SubscriptionData<UUID, GroupProfileReply> groupProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupTitlesReply> groupTitles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AgentDataUpdate> agentDataUpdate = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupRoleDataReply> groupRoles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda13
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            GroupMainProfileTab.agentCircuit$lambda$0(GroupMainProfileTab.this, (SLAgentCircuit) obj);
        }
    }, null, 4, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.groupProfile, this.myGroupList, this.agentDataUpdate, this.groupRoles).withDataChangedListener(this).withOptionalLoadables(this.groupTitles);
    private final ChatterNameRetriever.OnChatterNameUpdated onFounderNameReady = new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda14
        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
        public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            GroupMainProfileTab.onFounderNameReady$lambda$1(GroupMainProfileTab.this, chatterNameRetriever);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$0(GroupMainProfileTab this$0, SLAgentCircuit sLAgentCircuit) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this$0.onAgentCircuit(sLAgentCircuit);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onFounderNameReady$lambda$1(GroupMainProfileTab this$0, ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        this$0.onFounderNameUpdated(chatterNameRetriever);
    }

    private final void onFounderNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        View view = getView();
        if (view != null) {
            ((TextView) view.findViewById(R.id.group_founder_name)).setText(chatterNameRetriever.getResolvedName());
            ((ChatterPicView) view.findViewById(R.id.group_founder_pic)).setChatterID(chatterNameRetriever.getChatterID(), chatterNameRetriever.getResolvedName());
        }
    }

    public final void onActiveGroupCheckboxClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            if (((CheckBox) view).isChecked()) {
                SLModules modules = this.agentCircuit.get().getModules();
                Intrinsics.checkNotNull(modules);
                SLGroupManager groupManager = modules.getGroupManager();
                UUID uuid = this.groupProfile.get().GroupData_Field.GroupID;
                Intrinsics.checkNotNull(uuid);
                groupManager.ActivateGroup(uuid);
            } else {
                SLModules modules2 = this.agentCircuit.get().getModules();
                Intrinsics.checkNotNull(modules2);
                modules2.getGroupManager().ActivateGroup(UUIDPool.ZeroUUID);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    private final void onAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        View view = getView();
        if (view != null) {
            int[] iArr = {R.id.show_in_profile_checkbox, R.id.active_group_checkbox, R.id.group_profile_contribution_button, R.id.group_join_button, R.id.group_leave_button, R.id.group_invite_button, R.id.group_change_role_button};
            for (int i = 0; i < 7; i++) {
                int i2 = iArr[i];
                view.findViewById(i2).setEnabled(this.agentCircuit.hasData());
            }
        }
    }

    public final void onChangeRoleClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            this.agentCircuit.assertHasData();
            final UUID uuid = this.groupProfile.get().GroupData_Field.GroupID;
            CharSequence[] charSequenceArr = new CharSequence[this.groupTitles.get().GroupData_Fields.size()];
            int i = 0;
            int i2 = 0;
            while (i < this.groupTitles.get().GroupData_Fields.size()) {
                charSequenceArr[i] = SLMessage.INSTANCE.stringFromVariableOEM(this.groupTitles.get().GroupData_Fields.get(i).Title);
                int i3 = this.groupTitles.get().GroupData_Fields.get(i).Selected ? i : i2;
                i++;
                i2 = i3;
            }
            final AtomicInteger atomicInteger = new AtomicInteger(i2);
            AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
            builder.setTitle(R.string.select_group_role_title).setSingleChoiceItems(charSequenceArr, i2, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i4) {
                    GroupMainProfileTab.onChangeRoleClicked$lambda$2(atomicInteger, dialogInterface, i4);
                }
            }).setPositiveButton(R.string.set_role_dialog_ok, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda9
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i4) {
                    GroupMainProfileTab.onChangeRoleClicked$lambda$3(atomicInteger, GroupMainProfileTab.this, uuid, dialogInterface, i4);
                }
            });
            builder.create().show();
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onChangeRoleClicked$lambda$2(AtomicInteger atomicInteger, DialogInterface dialogInterface, int i4) {
        Intrinsics.checkNotNullParameter(atomicInteger, "$atomicInteger");
        atomicInteger.set(i4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onChangeRoleClicked$lambda$3(AtomicInteger atomicInteger, GroupMainProfileTab this$0, UUID $uuid, DialogInterface dialogInterface, int i4) {
        Intrinsics.checkNotNullParameter(atomicInteger, "$atomicInteger");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        int i5 = atomicInteger.get();
        if (i5 >= 0) {
            try {
                if (i5 < this$0.groupTitles.get().GroupData_Fields.size()) {
                    SLModules modules = this$0.agentCircuit.get().getModules();
                    Intrinsics.checkNotNull(modules);
                    SLGroupManager groupManager = modules.getGroupManager();
                    Intrinsics.checkNotNull($uuid);
                    UUID uuid = this$0.groupTitles.get().GroupData_Fields.get(i5).RoleID;
                    Intrinsics.checkNotNull(uuid);
                    groupManager.SetGroupRole($uuid, uuid);
                }
            } catch (SubscriptionData.DataNotReadyException e) {
                Debug.Warning(e);
            }
        }
    }

    public final void onContributeLandClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            this.agentCircuit.assertHasData();
            AvatarGroupList.AvatarGroupEntry avatarGroupEntry = this.myGroupList.get().Groups.get(this.groupProfile.get().GroupData_Field.GroupID);
            if (avatarGroupEntry != null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
                builder.setTitle(R.string.set_land_contribution_title);
                final View inflate = LayoutInflater.from(getContext()).inflate(R.layout.contribute_land_dialog_box_layout, (ViewGroup) getView(), false);
                builder.setView(inflate);
                ((EditText) inflate.findViewById(R.id.land_contribution_value)).setText(getString(R.string.generic_int_format, Integer.valueOf(avatarGroupEntry.Contribution)));
                builder.setPositiveButton(R.string.set_land_contribution_ok_button, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda10
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        GroupMainProfileTab.onContributeLandClicked$lambda$4(GroupMainProfileTab.this, inflate, dialogInterface, i);
                    }
                });
                builder.create().show();
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onContributeLandClicked$lambda$4(GroupMainProfileTab this$0, View $inflate, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            SLModules modules = this$0.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            SLGroupManager groupManager = modules.getGroupManager();
            UUID uuid = this$0.groupProfile.get().GroupData_Field.GroupID;
            Intrinsics.checkNotNull(uuid);
            groupManager.SetGroupContribution(uuid, Integer.parseInt(((EditText) $inflate.findViewById(R.id.land_contribution_value)).getText().toString()));
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    public final void onCopyGroupKeyClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        ChatterID chatterID = getChatterID();
        if (chatterID instanceof ChatterID.ChatterIDGroup) {
            String uuid = ((ChatterID.ChatterIDGroup) chatterID).getUuid().toString();
            Intrinsics.checkNotNullExpressionValue(uuid, "toString(...)");
            Object systemService = requireActivity().getSystemService("clipboard");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.content.ClipboardManager");
            ((ClipboardManager) systemService).setPrimaryClip(ClipData.newPlainText("Group key", uuid));
            Toast.makeText(requireActivity(), "Group key copied to clipboard", 0).show();
        }
    }

    public final void onInviteClicked(View view) {
        UUID uuid;
        AvatarGroupList.AvatarGroupEntry avatarGroupEntry;
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            ChatterID chatterID = getChatterID();
            if (chatterID == null || !this.agentCircuit.hasData() || (avatarGroupEntry = this.myGroupList.get().Groups.get((uuid = this.groupProfile.get().GroupData_Field.GroupID))) == null || (avatarGroupEntry.GroupPowers & 2) == 0 || (activity = getActivity()) == null) {
                return;
            }
            DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
            FragmentActivity fragmentActivity = activity;
            AvatarPickerForInvite.Companion companion2 = AvatarPickerForInvite.INSTANCE;
            UUID agentUUID = chatterID.getAgentUUID();
            Intrinsics.checkNotNull(uuid);
            companion.showEmbeddedDetails(fragmentActivity, AvatarPickerForInvite.class, companion2.makeArguments(agentUUID, uuid, this.groupProfile.get(), this.myGroupList.get(), this.groupTitles.get(), this.groupRoles.get()));
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    public final void onJoinClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            this.agentCircuit.assertHasData();
            final UUID uuid = this.groupProfile.get().GroupData_Field.GroupID;
            if (this.myGroupList.get().Groups.get(uuid) == null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
                builder.setTitle(R.string.join_group_dialog_title);
                if (this.groupProfile.get().GroupData_Field.MembershipFee == 0) {
                    builder.setMessage(R.string.join_group_question_message_free);
                } else {
                    builder.setMessage(getString(R.string.join_group_question_message_not_free, Integer.valueOf(this.groupProfile.get().GroupData_Field.MembershipFee)));
                }
                builder.setPositiveButton(R.string.yes_join_button, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda15
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        GroupMainProfileTab.onJoinClicked$lambda$5(GroupMainProfileTab.this, uuid, dialogInterface, i);
                    }
                });
                builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda16
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                });
                builder.create().show();
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onJoinClicked$lambda$5(GroupMainProfileTab this$0, UUID $uuid, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            SLModules modules = this$0.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            SLGroupManager groupManager = modules.getGroupManager();
            Intrinsics.checkNotNull($uuid);
            groupManager.RequestJoinGroup($uuid);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
        dialogInterface.dismiss();
    }

    public final void onLeaveClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            this.agentCircuit.assertHasData();
            final UUID uuid = this.groupProfile.get().GroupData_Field.GroupID;
            if (this.myGroupList.get().Groups.get(uuid) != null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
                builder.setTitle(R.string.leave_group_confirm);
                builder.setPositiveButton(R.string.yes_leave_button, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda11
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        GroupMainProfileTab.onLeaveClicked$lambda$7(GroupMainProfileTab.this, uuid, dialogInterface, i);
                    }
                });
                builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda12
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                });
                builder.create().show();
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onLeaveClicked$lambda$7(GroupMainProfileTab this$0, UUID $uuid, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            SLModules modules = this$0.agentCircuit.get().getModules();
            Intrinsics.checkNotNull(modules);
            SLGroupManager groupManager = modules.getGroupManager();
            Intrinsics.checkNotNull($uuid);
            groupManager.RequestLeaveGroup($uuid);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
        dialogInterface.dismiss();
    }

    public final void onShowInProfileCheckboxClicked(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        try {
            AvatarGroupList.AvatarGroupEntry avatarGroupEntry = this.myGroupList.get().Groups.get(this.groupProfile.get().GroupData_Field.GroupID);
            if (avatarGroupEntry != null) {
                SLModules modules = this.agentCircuit.get().getModules();
                Intrinsics.checkNotNull(modules);
                SLGroupManager groupManager = modules.getGroupManager();
                UUID uuid = this.groupProfile.get().GroupData_Field.GroupID;
                Intrinsics.checkNotNull(uuid);
                groupManager.SetGroupOptions(uuid, avatarGroupEntry.AcceptNotices, ((CheckBox) view).isChecked());
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    public final void onViewProfileClicked(View view) {
        UUID uuid;
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(view, "view");
        GroupProfileReply data = this.groupProfile.getData();
        ChatterID chatterID = getChatterID();
        if (data == null || chatterID == null || (uuid = data.GroupData_Field.FounderID) == null || uuid.equals(UUIDPool.ZeroUUID) || (activity = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(activity, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(chatterID.getAgentUUID(), uuid)));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.group_profile_tab_main, viewGroup, false);
        ((ImageAssetView) inflate.findViewById(R.id.group_pic_view)).setAlignTop(true);
        ((ImageAssetView) inflate.findViewById(R.id.group_pic_view)).setVerticalFit(true);
        /* BUILD 9.60: group insignia tap = full screen; founder
         * picture tap opens the founder profile. */
        com.lumiyaviewer.lumiya.ui.common.ProfileImageViewer.attach(
                (ImageAssetView) inflate.findViewById(R.id.group_pic_view));
        View founderPic = inflate.findViewById(R.id.group_founder_pic);
        founderPic.setClickable(true);
        founderPic.setContentDescription(getString(R.string.button_view_profile));
        founderPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onViewProfileClicked(view);
            }
        });
        inflate.findViewById(R.id.group_profile_view_founder_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$9(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.button_copy_group_key).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$10(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.active_group_checkbox).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$11(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.show_in_profile_checkbox).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$12(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.group_change_role_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$13(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.group_profile_contribution_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$14(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.group_join_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$15(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.group_leave_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$16(GroupMainProfileTab.this, view);
            }
        });
        inflate.findViewById(R.id.group_invite_button).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupMainProfileTab$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupMainProfileTab.onCreateView$lambda$17(GroupMainProfileTab.this, view);
            }
        });
        ((LoadingLayout) inflate.findViewById(R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$9(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onViewProfileClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$10(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onCopyGroupKeyClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$11(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onActiveGroupCheckboxClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$12(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onShowInProfileCheckboxClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$13(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onChangeRoleClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$14(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onContributeLandClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$15(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onJoinClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$16(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onLeaveClicked(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$17(GroupMainProfileTab this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onInviteClicked(view);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        View view = getView();
        try {
            AvatarGroupList.AvatarGroupEntry avatarGroupEntry = this.myGroupList.get().Groups.get(this.groupProfile.get().GroupData_Field.GroupID);
            if (avatarGroupEntry != null && Strings.isNullOrEmpty(avatarGroupEntry.GroupTitle) && !this.groupTitles.isSubscribed()) {
                SubscriptionData<UUID, GroupTitlesReply> subscriptionData = this.groupTitles;
                UserManager userManager = getUserManager();
                Intrinsics.checkNotNull(userManager);
                Subscribable<UUID, GroupTitlesReply> pool = userManager.getGroupTitles().getPool();
                UUID uuid = this.groupProfile.get().GroupData_Field.GroupID;
                Intrinsics.checkNotNull(uuid);
                subscriptionData.subscribe(pool, uuid);
            }
            if (view != null) {
                ((ImageAssetView) view.findViewById(R.id.group_pic_view)).setAssetID(this.groupProfile.get().GroupData_Field.InsigniaID);
                /* BUILD 9.69: hero hides on known zero
                 * insignia; charter test is trim-empty. */
                view.findViewById(R.id.group_pic_view).setVisibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.visibility(
                                com.lumiyaviewer.lumiya.ui
                                        .common.ProfileCards
                                        .heroVisible(
                                        this.groupProfile.get()
                                                .GroupData_Field
                                                .InsigniaID)));
                String stringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(this.groupProfile.get().GroupData_Field.Charter);
                int i = 0;
                view.findViewById(R.id.group_profile_charter_card_view).setVisibility(com.lumiyaviewer.lumiya.ui.common.ProfileCards.textCardVisible(stringFromVariableUTF) ? 0 : 8);
                ProfileTextLinkifier.applyTo((TextView) view.findViewById(R.id.group_profile_charter_text), stringFromVariableUTF, getChatterID() != null ? getChatterID().getAgentUUID() : null, getUserManager());
                ((TextView) view.findViewById(R.id.text_profile_member_count)).setText(getString(R.string.group_member_count_format, Integer.valueOf(this.groupProfile.get().GroupData_Field.GroupMembershipCount)));
                ((TextView) view.findViewById(R.id.text_profile_join_fee)).setText(this.groupProfile.get().GroupData_Field.MembershipFee == 0 ? getString(R.string.group_free_to_join) : getString(R.string.group_join_fee_format, Integer.valueOf(this.groupProfile.get().GroupData_Field.MembershipFee)));
                ((TextView) view.findViewById(R.id.text_profile_open_enrollment)).setText(this.groupProfile.get().GroupData_Field.OpenEnrollment ? getString(R.string.group_open_enrollment) : getString(R.string.group_closed_enrollment));
                ((TextView) view.findViewById(R.id.text_profile_show_in_search)).setText(this.groupProfile.get().GroupData_Field.AllowPublish ? this.groupProfile.get().GroupData_Field.MaturePublish ? getString(R.string.group_visible_mature) : getString(R.string.group_visible_public) : getString(R.string.group_visible_none));
                if (this.founderNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever = this.founderNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever);
                    chatterNameRetriever.dispose();
                    this.founderNameRetriever = null;
                }
                UUID uuid2 = this.groupProfile.get().GroupData_Field.FounderID;
                Debug.Printf("GroupProfile: founderID = %s", uuid2);
                if (uuid2 == null || uuid2.equals(UUIDPool.ZeroUUID) || getChatterID() == null) {
                    view.findViewById(R.id.group_founder_card_view).setVisibility(8);
                    ((ChatterPicView) view.findViewById(R.id.group_founder_pic)).setChatterID(null, null);
                } else {
                    ChatterID.Companion companion = ChatterID.INSTANCE;
                    ChatterID chatterID = getChatterID();
                    Intrinsics.checkNotNull(chatterID);
                    ChatterID.ChatterIDUser userChatterID = companion.getUserChatterID(chatterID.getAgentUUID(), uuid2);
                    view.findViewById(R.id.group_founder_card_view).setVisibility(0);
                    this.founderNameRetriever = new ChatterNameRetriever(userChatterID, this.onFounderNameReady, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
                }
                if (avatarGroupEntry == null) {
                    ((TextView) view.findViewById(R.id.group_membership_caption)).setText(R.string.membership_no_member_caption);
                    View viewFindViewById = view.findViewById(R.id.group_join_button);
                    if (!this.groupProfile.get().GroupData_Field.OpenEnrollment) {
                        i = 8;
                    }
                    viewFindViewById.setVisibility(i);
                    view.findViewById(R.id.group_leave_button).setVisibility(8);
                    view.findViewById(R.id.group_invite_button).setVisibility(8);
                    view.findViewById(R.id.group_change_role_button).setVisibility(8);
                    view.findViewById(R.id.group_membership_role).setVisibility(8);
                    view.findViewById(R.id.membership_settings_card_view).setVisibility(8);
                    return;
                }
                ((TextView) view.findViewById(R.id.group_membership_caption)).setText(R.string.membership_caption);
                view.findViewById(R.id.group_join_button).setVisibility(8);
                view.findViewById(R.id.group_leave_button).setVisibility(0);
                view.findViewById(R.id.group_invite_button).setVisibility((avatarGroupEntry.GroupPowers & 2) != 0 ? 0 : 8);
                view.findViewById(R.id.group_change_role_button).setVisibility(0);
                view.findViewById(R.id.group_membership_role).setVisibility(0);
                String str = avatarGroupEntry.GroupTitle;
                if (Strings.isNullOrEmpty(str) && this.groupTitles.hasData()) {
                    for (GroupTitlesReply.GroupData groupData : this.groupTitles.get().GroupData_Fields) {
                        if (groupData.Selected) {
                            str = SLMessage.INSTANCE.stringFromVariableOEM(groupData.Title);
                            break;
                        }
                    }
                }
                ((TextView) view.findViewById(R.id.group_membership_role)).setText(str);
                view.findViewById(R.id.group_membership_role).setVisibility(com.lumiyaviewer.lumiya.ui.common.ProfileCards.isBlank(str) ? 8 : 0);
                view.findViewById(R.id.membership_settings_card_view).setVisibility(0);
                ((TextView) view.findViewById(R.id.land_contribution_text)).setText(avatarGroupEntry.Contribution != 0 ? getString(R.string.format_land_contribution, Integer.valueOf(avatarGroupEntry.Contribution)) : getString(R.string.no_land_contributed));
                ((CheckBox) view.findViewById(R.id.show_in_profile_checkbox)).setChecked(avatarGroupEntry.ListInProfile);
                CheckBox checkBox = (CheckBox) view.findViewById(R.id.active_group_checkbox);
                UUID uuid3 = this.agentDataUpdate.get().AgentData_Field.ActiveGroupID;
                Intrinsics.checkNotNull(uuid3);
                checkBox.setChecked(uuid3.equals(this.groupProfile.get().GroupData_Field.GroupID));
            }
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        View view = getView();
        this.loadableMonitor.unsubscribeAll();
        this.agentCircuit.unsubscribe();
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDGroup)) {
            if (view != null) {
                ((TextView) view.findViewById(R.id.text_profile_group_key)).setText("");
                return;
            }
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        if (view != null) {
            ((TextView) view.findViewById(R.id.text_profile_group_key)).setText(chatterUUID.toString());
        }
        this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, GroupProfileReply> subscriptionData = this.groupProfile;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getCachedGroupProfiles().getPool(), chatterUUID);
        SubscriptionData<UUID, AvatarGroupList> subscriptionData2 = this.myGroupList;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData2.subscribe(userManager2.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, AgentDataUpdate> subscriptionData3 = this.agentDataUpdate;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData3.subscribe(userManager3.getAgentDataUpdates().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, GroupRoleDataReply> subscriptionData4 = this.groupRoles;
        UserManager userManager4 = getUserManager();
        Intrinsics.checkNotNull(userManager4);
        subscriptionData4.subscribe(userManager4.getGroupRoles().getPool(), chatterUUID);
    }
}
