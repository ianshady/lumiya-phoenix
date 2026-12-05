package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.modules.groups.SLGroupManager;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.SLGroupInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.BackButtonHandler;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupRoleDetailsFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000°\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u0000 G2\u00020\u00012\u00020\u00022\u00020\u0003:\u0002GHB\u0005¢\u0006\u0002\u0010\u0004J\b\u0010\u001b\u001a\u00020\u0011H\u0002J\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\b\u0010 \u001a\u00020\u001dH\u0002J\u0018\u0010!\u001a\u00020\u001d2\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%H\u0002J\b\u0010&\u001a\u00020'H\u0002J\b\u0010(\u001a\u00020)H\u0002J\n\u0010*\u001a\u0004\u0018\u00010+H\u0002J\b\u0010,\u001a\u00020'H\u0002J\u0018\u0010-\u001a\u00020'2\u0006\u0010.\u001a\u00020'2\u0006\u0010$\u001a\u00020%H\u0002J\n\u0010/\u001a\u0004\u0018\u000100H\u0002J\b\u00101\u001a\u00020\u0011H\u0016J\u0012\u00102\u001a\u00020\u001d2\b\u00103\u001a\u0004\u0018\u000104H\u0016J\u0018\u00105\u001a\u00020\u001d2\u0006\u00106\u001a\u0002072\u0006\u00108\u001a\u000209H\u0016J&\u0010:\u001a\u0004\u0018\u00010;2\u0006\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010%2\b\u00103\u001a\u0004\u0018\u000104H\u0016J\b\u0010<\u001a\u00020\u001dH\u0016J\u0010\u0010=\u001a\u00020\u00112\u0006\u0010>\u001a\u00020\u000bH\u0016J\u0010\u0010?\u001a\u00020\u001d2\u0006\u0010@\u001a\u00020;H\u0002J\u0012\u0010A\u001a\u00020\u001d2\b\u0010B\u001a\u0004\u0018\u00010CH\u0014J\b\u0010D\u001a\u00020\u001dH\u0002J\u0018\u0010E\u001a\u00020\u001d2\u0006\u0010.\u001a\u00020'2\u0006\u0010$\u001a\u00020%H\u0002J\u0006\u0010F\u001a\u00020\u001dR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\r0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u000f0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00150\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006I"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleDetailsFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "Lcom/lumiyaviewer/lumiya/ui/common/BackButtonHandler;", "()V", "RoleID", "Ljava/util/UUID;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "deleteMenuItem", "Landroid/view/MenuItem;", "groupProfile", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "groupRoles", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "hasChanged", "", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "myGroupList", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "permCheckboxClickListener", "Landroid/view/View$OnClickListener;", "textChangedListener", "Landroid/text/TextWatcher;", "undoMenuItem", "anyChanges", "askForSavingChanges", "", "runnable", "Ljava/lang/Runnable;", "confirmDeleteRole", "createPermEntries", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "getDefaultPowers", "", "getMemberCount", "", "getMyGroupEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList$AvatarGroupEntry;", "getMyGroupPowers", "getSelectedPowers", "j", "getSelectedRoleData", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$RoleData;", "onBackButtonPressed", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "onLoadableDataChanged", "onOptionsItemSelected", "menuItem", "onPermCheckboxClicked", "view", "onShowUser", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "setLoadedValues", "setPermissionCheckboxes", "updateUnsavedChanges", "Companion", "RolePermission", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupRoleDetailsFragment extends ChatterFragment implements LoadableMonitor.OnLoadableDataChangedListener, BackButtonHandler {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String ROLE_ID_KEY = "role_id";
    private static final ImmutableList<RolePermission> rolePermissions;
    private UUID RoleID;
    private MenuItem deleteMenuItem;
    private boolean hasChanged;
    private MenuItem undoMenuItem;
    private final SubscriptionData<UUID, GroupRoleDataReply> groupRoles = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, GroupProfileReply> groupProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<UUID, AvatarGroupList> myGroupList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.groupRoles, this.groupProfile, this.myGroupList).withOptionalLoadables(this.agentCircuit).withDataChangedListener(this);
    private final TextWatcher textChangedListener = new TextWatcher() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$textChangedListener$1
        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            Intrinsics.checkNotNullParameter(editable, "editable");
            GroupRoleDetailsFragment.this.updateUnsavedChanges();
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            Intrinsics.checkNotNullParameter(charSequence, "charSequence");
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            Intrinsics.checkNotNullParameter(charSequence, "charSequence");
        }
    };
    private final View.OnClickListener permCheckboxClickListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda4
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            GroupRoleDetailsFragment.permCheckboxClickListener$lambda$0(GroupRoleDetailsFragment.this, view);
        }
    };

    @JvmStatic
    public static Bundle makeSelection(ChatterID chatterID, UUID uuid) {
        return INSTANCE.makeSelection(chatterID, uuid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void permCheckboxClickListener$lambda$0(GroupRoleDetailsFragment this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onPermCheckboxClicked(view);
    }

    /* JADX INFO: compiled from: GroupRoleDetailsFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleDetailsFragment$RolePermission;", "", "permMask", "", "permName", "", "(JI)V", "getPermMask", "()J", "getPermName", "()I", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class RolePermission {
        private final long permMask;
        private final int permName;

        public RolePermission(long permMask, int permName) {
            this.permMask = permMask;
            this.permName = permName;
        }

        public final long getPermMask() {
            return this.permMask;
        }

        public final int getPermName() {
            return this.permName;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final void onPermCheckboxClicked(View view) {
        GroupProfileReply data = this.groupProfile.getData();
        if ((getMyGroupPowers() & 1024) != 0) {
            if (data == null || !Objects.equal(data.GroupData_Field.OwnerRole, this.RoleID)) {
                if (view instanceof Checkable) {
                    ((Checkable) view).toggle();
                }
                updateUnsavedChanges();
            }
        }
    }

    private final boolean anyChanges() {
        String str;
        String str2;
        String str3;
        long j;
        View view = getView();
        if (view == null) {
            return false;
        }
        if (this.RoleID == null) {
            str = "";
            str2 = "";
            j = getDefaultPowers();
            str3 = "";
        } else {
            GroupRoleDataReply.RoleData selectedRoleData = getSelectedRoleData();
            if (selectedRoleData == null) {
                return false;
            }
            str = SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Name);
            str2 = SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Title);
            str3 = SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Description);
            j = selectedRoleData.Powers;
        }
        if (Objects.equal(str, ((TextView) view.findViewById(R.id.role_name_edit)).getText().toString()) && Objects.equal(str2, ((TextView) view.findViewById(R.id.role_title_edit)).getText().toString()) && Objects.equal(str3, ((TextView) view.findViewById(R.id.role_description_edit)).getText().toString())) {
            View viewFindViewById = view.findViewById(R.id.role_permission_list_layout);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            if (j == getSelectedPowers(j, (ViewGroup) viewFindViewById)) {
                return false;
            }
        }
        return true;
    }

    private final void askForSavingChanges(final Runnable runnable) {
        View view = getView();
        if (view == null) {
            runnable.run();
            return;
        }
        GroupRoleDataReply.RoleData selectedRoleData = getSelectedRoleData();
        long defaultPowers = selectedRoleData == null ? getDefaultPowers() : selectedRoleData.Powers;
        final String charSequence = ((TextView) view.findViewById(R.id.role_name_edit)).getText().toString();
        final String charSequence2 = ((TextView) view.findViewById(R.id.role_title_edit)).getText().toString();
        final String charSequence3 = ((TextView) view.findViewById(R.id.role_description_edit)).getText().toString();
        View viewFindViewById = view.findViewById(R.id.role_permission_list_layout);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        final long selectedPowers = getSelectedPowers(defaultPowers, (ViewGroup) viewFindViewById);
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setMessage(getString(R.string.save_changes_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GroupRoleDetailsFragment.askForSavingChanges$lambda$1(GroupRoleDetailsFragment.this, charSequence, charSequence2, charSequence3, selectedPowers, runnable, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GroupRoleDetailsFragment.askForSavingChanges$lambda$2(runnable, dialogInterface, i);
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void askForSavingChanges$lambda$1(GroupRoleDetailsFragment this$0, String charSequence, String charSequence2, String charSequence3, long $selectedPowers, Runnable runnable, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(charSequence, "$charSequence");
        Intrinsics.checkNotNullParameter(charSequence2, "$charSequence2");
        Intrinsics.checkNotNullParameter(charSequence3, "$charSequence3");
        Intrinsics.checkNotNullParameter(runnable, "$runnable");
        dialogInterface.dismiss();
        try {
            if (this$0.getChatterID() instanceof ChatterID.ChatterIDGroup) {
                SLModules modules = this$0.agentCircuit.get().getModules();
                Intrinsics.checkNotNull(modules);
                SLGroupManager groupManager = modules.getGroupManager();
                ChatterID chatterID = this$0.getChatterID();
                Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
                groupManager.SetRoleProperties(((ChatterID.ChatterIDGroup) chatterID).getUuid(), this$0.RoleID, charSequence, charSequence2, charSequence3, $selectedPowers);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
        }
        runnable.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void askForSavingChanges$lambda$2(Runnable runnable, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(runnable, "$runnable");
        dialogInterface.cancel();
        runnable.run();
    }

    private final void confirmDeleteRole() {
        if ((getMyGroupPowers() & 32) != 0) {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setMessage(getString(R.string.delete_role_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda5
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    GroupRoleDetailsFragment.confirmDeleteRole$lambda$3(GroupRoleDetailsFragment.this, dialogInterface, i);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda6
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            });
            builder.create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void confirmDeleteRole$lambda$3(GroupRoleDetailsFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        try {
            if ((this$0.getChatterID() instanceof ChatterID.ChatterIDGroup) && this$0.RoleID != null) {
                SLModules modules = this$0.agentCircuit.get().getModules();
                Intrinsics.checkNotNull(modules);
                SLGroupManager groupManager = modules.getGroupManager();
                ChatterID chatterID = this$0.getChatterID();
                Intrinsics.checkNotNull(chatterID, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.users.ChatterID.ChatterIDGroup");
                UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
                UUID uuid = this$0.RoleID;
                Intrinsics.checkNotNull(uuid);
                groupManager.DeleteRole(chatterUUID, uuid);
            }
        } catch (SubscriptionData.DataNotReadyException e) {
        }
        FragmentActivity activity = this$0.getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this$0);
        }
    }

    private final void createPermEntries(LayoutInflater layoutInflater, ViewGroup viewGroup) {
        UnmodifiableIterator<RolePermission> it = rolePermissions.iterator();
        while (it.hasNext()) {
            RolePermission rolePermission = it.next();
            View inflate = layoutInflater.inflate(R.layout.group_role_perm_item, viewGroup, false);
            Intrinsics.checkNotNull(inflate, "null cannot be cast to non-null type android.widget.CheckedTextView");
            ((CheckedTextView) inflate).setText(rolePermission.getPermName());
            inflate.setTag(R.id.perm_checkbox_mask, Long.valueOf(rolePermission.getPermMask()));
            ((CheckedTextView) inflate).setEnabled(true);
            ((CheckedTextView) inflate).setClickable(true);
            inflate.setOnClickListener(this.permCheckboxClickListener);
            viewGroup.addView(inflate);
        }
    }

    private final long getDefaultPowers() {
        return 134283266L;
    }

    private final int getMemberCount() {
        GroupRoleDataReply.RoleData selectedRoleData = getSelectedRoleData();
        if (selectedRoleData == null) {
            return 0;
        }
        UUID uuid = selectedRoleData.RoleID;
        Intrinsics.checkNotNull(uuid);
        if (!uuid.equals(UUIDPool.ZeroUUID)) {
            return selectedRoleData.Members;
        }
        GroupProfileReply data = this.groupProfile.getData();
        if (data != null) {
            return data.GroupData_Field.GroupMembershipCount;
        }
        return 0;
    }

    private final AvatarGroupList.AvatarGroupEntry getMyGroupEntry() {
        try {
            return this.myGroupList.get().Groups.get(this.groupProfile.get().GroupData_Field.GroupID);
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

    private final long getSelectedPowers(long j, ViewGroup viewGroup) {
        long j3 = j;
        int childCount = viewGroup.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt instanceof CheckedTextView) {
                Object tag = childAt.getTag(R.id.perm_checkbox_mask);
                if (tag instanceof Long) {
                    j3 = ((CheckedTextView) childAt).isChecked() ? ((Number) tag).longValue() | j3 : (~((Number) tag).longValue()) & j3;
                }
            }
        }
        return j3;
    }

    private final GroupRoleDataReply.RoleData getSelectedRoleData() {
        if (this.RoleID == null) {
            return null;
        }
        try {
            for (GroupRoleDataReply.RoleData roleData : this.groupRoles.get().RoleData_Fields) {
                if (Objects.equal(roleData.RoleID, this.RoleID)) {
                    return roleData;
                }
            }
            return null;
        } catch (SubscriptionData.DataNotReadyException e) {
            return null;
        }
    }

    private final void setLoadedValues() {
        int i;
        int i2;
        GroupRoleDataReply.RoleData selectedRoleData = getSelectedRoleData();
        long myGroupPowers = getMyGroupPowers();
        boolean z = (64 & myGroupPowers) != 0;
        boolean equal = Objects.equal(this.RoleID, UUIDPool.ZeroUUID);
        GroupProfileReply data = this.groupProfile.getData();
        boolean equal2 = data != null ? Objects.equal(data.GroupData_Field.OwnerRole, this.RoleID) : false;
        if (this.deleteMenuItem != null) {
            MenuItem menuItem = this.deleteMenuItem;
            Intrinsics.checkNotNull(menuItem);
            menuItem.setVisible((this.RoleID == null || (32 & myGroupPowers) == 0 || equal2 || equal) ? false : true);
        }
        View view = getView();
        if (view != null) {
            if (selectedRoleData != null) {
                int memberCount = getMemberCount();
                ((EditText) view.findViewById(R.id.role_name_edit)).setText(SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Name));
                ((TextView) view.findViewById(R.id.role_name_view)).setText(SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Name));
                ((EditText) view.findViewById(R.id.role_title_edit)).setText(SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Title));
                ((TextView) view.findViewById(R.id.role_title_view)).setText(SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Title));
                ((EditText) view.findViewById(R.id.role_description_edit)).setText(SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Description));
                ProfileTextLinkifier.applyTo((TextView) view.findViewById(R.id.role_description_view), SLMessage.INSTANCE.stringFromVariableOEM(selectedRoleData.Description), getChatterID() != null ? getChatterID().getAgentUUID() : null, getUserManager());
                ((TextView) view.findViewById(R.id.role_member_count)).setText(getResources().getQuantityString(R.plurals.members, memberCount, Integer.valueOf(memberCount)));
                long j = selectedRoleData.Powers;
                View viewFindViewById = view.findViewById(R.id.role_permission_list_layout);
                Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
                setPermissionCheckboxes(j, (ViewGroup) viewFindViewById);
                i = 0;
                view.findViewById(R.id.group_role_members_card_view).setVisibility(0);
                i2 = 8;
            } else {
                i = 0;
                i2 = 8;
                view.findViewById(R.id.group_role_members_card_view).setVisibility(8);
                ((EditText) view.findViewById(R.id.role_name_edit)).setText("");
                ((EditText) view.findViewById(R.id.role_title_edit)).setText("");
                ((EditText) view.findViewById(R.id.role_description_edit)).setText("");
                ((TextView) view.findViewById(R.id.role_name_view)).setText("");
                ((TextView) view.findViewById(R.id.role_title_view)).setText("");
                ((TextView) view.findViewById(R.id.role_description_view)).setText("");
                ((TextView) view.findViewById(R.id.role_member_count)).setText("");
                long defaultPowers = getDefaultPowers();
                View viewFindViewById2 = view.findViewById(R.id.role_permission_list_layout);
                Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
                setPermissionCheckboxes(defaultPowers, (ViewGroup) viewFindViewById2);
            }
            view.findViewById(R.id.role_name_edit).setVisibility(z ? i : i2);
            view.findViewById(R.id.role_name_view).setVisibility(!z ? i : i2);
            view.findViewById(R.id.role_title_edit).setVisibility(z ? i : i2);
            view.findViewById(R.id.role_title_view).setVisibility(!z ? i : i2);
            view.findViewById(R.id.role_description_edit).setVisibility(z ? i : i2);
            view.findViewById(R.id.role_description_view).setVisibility(z ? i2 : i);
        }
        updateUnsavedChanges();
    }

    private final void setPermissionCheckboxes(long j, ViewGroup viewGroup) {
        int childCount = viewGroup.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt instanceof CheckedTextView) {
                Object tag = childAt.getTag(R.id.perm_checkbox_mask);
                if (tag instanceof Long) {
                    ((CheckedTextView) childAt).setChecked((((Number) tag).longValue() & j) != 0);
                }
            }
        }
    }

    public final void updateUnsavedChanges() {
        boolean anyChanges = anyChanges();
        if (anyChanges != this.hasChanged) {
            this.hasChanged = anyChanges;
            if (this.undoMenuItem != null) {
                MenuItem menuItem = this.undoMenuItem;
                Intrinsics.checkNotNull(menuItem);
                menuItem.setVisible(this.hasChanged);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.BackButtonHandler
    public boolean onBackButtonPressed() {
        if (!anyChanges()) {
            return false;
        }
        askForSavingChanges(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                GroupRoleDetailsFragment.onBackButtonPressed$lambda$5(GroupRoleDetailsFragment.this);
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onBackButtonPressed$lambda$5(GroupRoleDetailsFragment this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        FragmentActivity activity = this$0.getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this$0);
        }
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
        menuInflater.inflate(R.menu.group_role_edit_menu, menu);
        this.undoMenuItem = menu.findItem(R.id.item_undo);
        MenuItem menuItem = this.undoMenuItem;
        Intrinsics.checkNotNull(menuItem);
        menuItem.setVisible(this.hasChanged);
        this.deleteMenuItem = menu.findItem(R.id.item_delete_role);
        MenuItem menuItem2 = this.deleteMenuItem;
        Intrinsics.checkNotNull(menuItem2);
        menuItem2.setVisible(false);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.group_role_details_layout, viewGroup, false);
        ((LoadingLayout) inflate.findViewById(R.id.loading_layout)).setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        this.loadableMonitor.setLoadingLayout((LoadingLayout) inflate.findViewById(R.id.loading_layout), getString(R.string.no_group_selected), getString(R.string.group_profile_fail));
        this.loadableMonitor.setSwipeRefreshLayout((SwipeRefreshLayout) inflate.findViewById(R.id.swipe_refresh_layout));
        ((TextView) inflate.findViewById(R.id.role_name_edit)).addTextChangedListener(this.textChangedListener);
        ((TextView) inflate.findViewById(R.id.role_title_edit)).addTextChangedListener(this.textChangedListener);
        ((TextView) inflate.findViewById(R.id.role_description_edit)).addTextChangedListener(this.textChangedListener);
        View viewFindViewById = inflate.findViewById(R.id.role_permission_list_layout);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        createPermEntries(layoutInflater, (ViewGroup) viewFindViewById);
        inflate.findViewById(R.id.button_view_role_members).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.GroupRoleDetailsFragment$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GroupRoleDetailsFragment.onCreateView$lambda$6(GroupRoleDetailsFragment.this, view);
            }
        });
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$6(GroupRoleDetailsFragment this$0, View view) {
        FragmentActivity activity;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.RoleID != null && (activity = this$0.getActivity()) != null) {
            UUID uuid = this$0.RoleID;
            Intrinsics.checkNotNull(uuid);
            if (uuid.equals(UUIDPool.ZeroUUID)) {
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupMembersProfileTab.class, GroupMembersProfileTab.INSTANCE.makeSelection(this$0.getChatterID(), null));
            } else {
                DetailsActivity.INSTANCE.showEmbeddedDetails(activity, GroupRoleMembersFragment.class, GroupRoleMembersFragment.INSTANCE.makeSelection(this$0.getChatterID(), this$0.RoleID));
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        setLoadedValues();
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        switch (menuItem.getItemId()) {
            case R.id.item_delete_role /* com.lumiyaviewer.lumiya.R.id.item_delete_role */:
                confirmDeleteRole();
                return true;
            case R.id.item_undo /* com.lumiyaviewer.lumiya.R.id.item_undo */:
                setLoadedValues();
                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ChatterFragment
    protected void onShowUser(ChatterID chatterID) {
        this.loadableMonitor.unsubscribeAll();
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        if (arguments.containsKey(ROLE_ID_KEY)) {
            UUIDPool.Companion companion = UUIDPool.INSTANCE;
            Bundle arguments2 = getArguments();
            Intrinsics.checkNotNull(arguments2);
            this.RoleID = companion.getUUID(arguments2.getString(ROLE_ID_KEY));
        } else {
            this.RoleID = null;
        }
        Debug.Printf("Group role details: new role = %s", this.RoleID);
        if (getUserManager() == null || !(chatterID instanceof ChatterID.ChatterIDGroup)) {
            return;
        }
        UUID chatterUUID = ((ChatterID.ChatterIDGroup) chatterID).getUuid();
        SubscriptionData<UUID, GroupRoleDataReply> subscriptionData = this.groupRoles;
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getGroupRoles().getPool(), chatterUUID);
        SubscriptionData<UUID, AvatarGroupList> subscriptionData2 = this.myGroupList;
        UserManager userManager2 = getUserManager();
        Intrinsics.checkNotNull(userManager2);
        subscriptionData2.subscribe(userManager2.getAvatarGroupLists().getPool(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
        SubscriptionData<UUID, GroupProfileReply> subscriptionData3 = this.groupProfile;
        UserManager userManager3 = getUserManager();
        Intrinsics.checkNotNull(userManager3);
        subscriptionData3.subscribe(userManager3.getCachedGroupProfiles().getPool(), chatterUUID);
        this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), ((ChatterID.ChatterIDGroup) chatterID).getAgentUUID());
    }

    /* JADX INFO: compiled from: GroupRoleDetailsFragment.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleDetailsFragment$Companion;", "", "()V", "ROLE_ID_KEY", "", "rolePermissions", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/ui/chat/profiles/GroupRoleDetailsFragment$RolePermission;", "makeSelection", "Landroid/os/Bundle;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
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
                makeSelection.putString(GroupRoleDetailsFragment.ROLE_ID_KEY, uuid.toString());
            }
            return makeSelection;
        }
    }

    static {
        ImmutableList<RolePermission> immutableListOf = ImmutableList.of(new RolePermission(2L, R.string.role_gp_member_invite), new RolePermission(4L, R.string.role_gp_member_eject), new RolePermission(8L, R.string.role_gp_member_options), new RolePermission(16L, R.string.role_gp_role_create), new RolePermission(32L, R.string.role_gp_role_delete), new RolePermission(64L, R.string.role_gp_role_properties), new RolePermission(128L, R.string.role_gp_role_assign_member_limited), new RolePermission(256L, R.string.role_gp_role_assign_member), new RolePermission(512L, R.string.role_gp_role_remove_member), new RolePermission(1024L, R.string.role_gp_role_change_actions), new RolePermission(SLGroupInfo.GP_GROUP_CHANGE_IDENTITY, R.string.role_gp_group_change_identity), new RolePermission(SLGroupInfo.GP_LAND_DEED, R.string.role_gp_land_deed), new RolePermission(SLGroupInfo.GP_LAND_RELEASE, R.string.role_gp_land_release), new RolePermission(16384L, R.string.role_gp_land_set_sale_info), new RolePermission(SLGroupInfo.GP_LAND_DIVIDE_JOIN, R.string.role_gp_land_divide_join), new RolePermission(SLGroupInfo.GP_LAND_FIND_PLACES, R.string.role_gp_land_find_places), new RolePermission(SLGroupInfo.GP_LAND_CHANGE_IDENTITY, R.string.role_gp_land_change_identity), new RolePermission(SLGroupInfo.GP_LAND_SET_LANDING_POINT, R.string.role_gp_land_set_landing_point), new RolePermission(SLGroupInfo.GP_LAND_CHANGE_MEDIA, R.string.role_gp_land_change_media), new RolePermission(SLGroupInfo.GP_LAND_EDIT, R.string.role_gp_land_edit), new RolePermission(SLGroupInfo.GP_LAND_OPTIONS, R.string.role_gp_land_options), new RolePermission(SLGroupInfo.GP_LAND_ALLOW_EDIT_LAND, R.string.role_gp_land_allow_edit_land), new RolePermission(SLGroupInfo.GP_LAND_ALLOW_FLY, R.string.role_gp_land_allow_fly), new RolePermission(SLGroupInfo.GP_LAND_ALLOW_CREATE, R.string.role_gp_land_allow_create), new RolePermission(SLGroupInfo.GP_LAND_ALLOW_LANDMARK, R.string.role_gp_land_allow_landmark), new RolePermission(SLGroupInfo.GP_LAND_ALLOW_SET_HOME, R.string.role_gp_land_allow_set_home), new RolePermission(SLGroupInfo.GP_LAND_ALLOW_HOLD_EVENT, R.string.role_gp_land_allow_hold_event), new RolePermission(SLGroupInfo.GP_LAND_MANAGE_ALLOWED, R.string.role_gp_land_manage_allowed), new RolePermission(SLGroupInfo.GP_LAND_MANAGE_BANNED, R.string.role_gp_land_manage_banned), new RolePermission(2147483648L, R.string.role_gp_land_manage_passes), new RolePermission(SLGroupInfo.GP_LAND_ADMIN, R.string.role_gp_land_admin), new RolePermission(SLGroupInfo.GP_LAND_RETURN_GROUP_SET, R.string.role_gp_land_return_group_set), new RolePermission(SLGroupInfo.GP_LAND_RETURN_NON_GROUP, R.string.role_gp_land_return_non_group), new RolePermission(SLGroupInfo.GP_LAND_RETURN_GROUP_OWNED, R.string.role_gp_land_return_group_owned), new RolePermission(SLGroupInfo.GP_LAND_GARDENING, R.string.role_gp_land_gardening), new RolePermission(68719476736L, R.string.role_gp_object_deed), new RolePermission(SLGroupInfo.GP_OBJECT_MANIPULATE, R.string.role_gp_object_manipulate), new RolePermission(SLGroupInfo.GP_OBJECT_SET_SALE, R.string.role_gp_object_set_sale), new RolePermission(SLGroupInfo.GP_ACCOUNTING_ACCOUNTABLE, R.string.role_gp_accounting_accountable), new RolePermission(SLGroupInfo.GP_NOTICES_SEND, R.string.role_gp_notices_send), new RolePermission(SLGroupInfo.GP_NOTICES_RECEIVE, R.string.role_gp_notices_receive), new RolePermission(SLGroupInfo.GP_PROPOSAL_START, R.string.role_gp_proposal_start), new RolePermission(SLGroupInfo.GP_PROPOSAL_VOTE, R.string.role_gp_proposal_vote), new RolePermission(SLGroupInfo.GP_SESSION_JOIN, R.string.role_gp_session_join), new RolePermission(SLGroupInfo.GP_SESSION_VOICE, R.string.role_gp_session_voice), new RolePermission(SLGroupInfo.GP_SESSION_MODERATOR, R.string.role_gp_session_moderator));
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        rolePermissions = immutableListOf;
    }
}
