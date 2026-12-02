package com.lumiyaviewer.lumiya.ui.chat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupRoleDataReply;
import com.lumiyaviewer.lumiya.slproto.messages.GroupTitlesReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.HashSet;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarPickerForInvite.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00122\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0014J\b\u0010\t\u001a\u00020\nH\u0002J\b\u0010\u000b\u001a\u00020\fH\u0016J\u001a\u0010\r\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\fH\u0014J\b\u0010\u0011\u001a\u00020\u0004H\u0016¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/AvatarPickerForInvite;", "Lcom/lumiyaviewer/lumiya/ui/avapicker/AvatarPickerFragment;", "()V", "createExtraView", "", "layoutInflater", "Landroid/view/LayoutInflater;", "frameLayout", "Landroid/widget/FrameLayout;", "getGroupID", "Ljava/util/UUID;", "getTitle", "", "onAvatarSelected", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "str", "onStart", "Companion", "RoleEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AvatarPickerForInvite extends AvatarPickerFragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String GROUP_ID_KEY = "groupID";
    private static final String GROUP_LIST_KEY = "avatarGroupList";
    private static final String GROUP_PROFILE_KEY = "groupProfile";
    private static final String GROUP_ROLES = "groupRoles";
    private static final String GROUP_TITLES_KEY = "groupTitles";

    @JvmStatic
    public static final Bundle makeArguments(UUID uuid, UUID uuid2, GroupProfileReply groupProfileReply, AvatarGroupList avatarGroupList, GroupTitlesReply groupTitlesReply, GroupRoleDataReply groupRoleDataReply) {
        return INSTANCE.makeArguments(uuid, uuid2, groupProfileReply, avatarGroupList, groupTitlesReply, groupRoleDataReply);
    }

    /* JADX INFO: compiled from: AvatarPickerForInvite.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0002\u0018\u00002\u00020\u0001B\u0017\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\u0005H\u0016R\u0012\u0010\u0002\u001a\u0004\u0018\u00010\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/AvatarPickerForInvite$RoleEntry;", "", "roleID", "Ljava/util/UUID;", "roleTitle", "", "(Ljava/util/UUID;Ljava/lang/String;)V", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class RoleEntry {
        public final UUID roleID;
        public final String roleTitle;

        public RoleEntry(UUID roleID, String roleTitle) {
            Intrinsics.checkNotNullParameter(roleTitle, "roleTitle");
            this.roleID = roleID;
            this.roleTitle = roleTitle;
        }

        @Override
        public String toString() {
            return this.roleTitle;
        }
    }

    private final UUID getGroupID() {
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        UUID uuidFromString = UUID.fromString(arguments.getString(GROUP_ID_KEY));
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        return uuidFromString;
    }

    @Override // com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerFragment
    protected void createExtraView(LayoutInflater layoutInflater, FrameLayout frameLayout) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        Intrinsics.checkNotNullParameter(frameLayout, "frameLayout");
        layoutInflater.inflate(R.layout.invite_role_picker_extra, frameLayout);
    }

    @Override // com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerFragment, com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle
    /* JADX INFO: renamed from: getTitle */
    public String getTitle() {
        String string = getString(R.string.invite_selector_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.ui.avapicker.AvatarPickerFragment
    protected void onAvatarSelected(ChatterID chatterID, String str) {
        UserManager userManager;
        SLAgentCircuit activeAgentCircuit;
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        View view = getView();
        if (view == null) {
            return;
        }
        Object selectedItem = ((Spinner) view.findViewById(R.id.role_picker_spinner)).getSelectedItem();
        if ((selectedItem instanceof RoleEntry) && (userManager = chatterID.getUserManager()) != null && (chatterID instanceof ChatterID.ChatterIDUser) && (activeAgentCircuit = userManager.getActiveAgentCircuit()) != null) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            modules.getGroupManager().SendGroupInvite(((ChatterID.ChatterIDUser) chatterID).getUuid(), getGroupID(), ((RoleEntry) selectedItem).roleID);
            Toast.makeText(requireContext(), R.string.group_invitation_sent, 1).show();
            FragmentActivity activity = getActivity();
            if (activity instanceof DetailsActivity) {
                ((DetailsActivity) activity).closeDetailsFragment(this);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        boolean z;
        boolean z5;
        boolean z2;
        super.onStart();
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        GroupProfileReply groupProfileReply = (GroupProfileReply) arguments.getParcelable(GROUP_PROFILE_KEY);
        Bundle arguments2 = getArguments();
        Intrinsics.checkNotNull(arguments2);
        GroupTitlesReply groupTitlesReply = (GroupTitlesReply) arguments2.getParcelable(GROUP_TITLES_KEY);
        Bundle arguments3 = getArguments();
        Intrinsics.checkNotNull(arguments3);
        AvatarGroupList avatarGroupList = (AvatarGroupList) arguments3.getSerializable(GROUP_LIST_KEY);
        Bundle arguments4 = getArguments();
        Intrinsics.checkNotNull(arguments4);
        GroupRoleDataReply groupRoleDataReply = (GroupRoleDataReply) arguments4.getParcelable(GROUP_ROLES);
        boolean z4 = false;
        HashSet hashSet = new HashSet();
        if (groupTitlesReply == null || groupProfileReply == null) {
            z = false;
        } else {
            for (GroupTitlesReply.GroupData groupData : groupTitlesReply.GroupData_Fields) {
                hashSet.add(groupData.RoleID);
                z4 = Intrinsics.areEqual(groupData.RoleID, groupProfileReply.GroupData_Field.OwnerRole) ? true : z4;
            }
            z = z4;
        }
        AvatarGroupList.AvatarGroupEntry avatarGroupEntry = avatarGroupList == null ? null : avatarGroupList.Groups.get(getGroupID());
        if (avatarGroupEntry == null) {
            z5 = false;
            z2 = false;
        } else {
            boolean z6 = (avatarGroupEntry.GroupPowers & 256) != 0;
            if ((avatarGroupEntry.GroupPowers & 128) != 0) {
                boolean z3 = z6;
                z5 = true;
                z2 = z3;
            } else {
                boolean z7 = z6;
                z5 = false;
                z2 = z7;
            }
        }
        ImmutableList.Builder builder = ImmutableList.builder();
        if (groupRoleDataReply != null && groupProfileReply != null) {
            for (GroupRoleDataReply.RoleData roleData : groupRoleDataReply.RoleData_Fields) {
                if (z || ((z2 && !Intrinsics.areEqual(roleData.RoleID, groupProfileReply.GroupData_Field.OwnerRole)) || Intrinsics.areEqual(roleData.RoleID, UUIDPool.ZeroUUID) || (z5 && hashSet.contains(roleData.RoleID)))) {
                    builder.add(new RoleEntry(roleData.RoleID, SLMessage.INSTANCE.stringFromVariableOEM(roleData.Title)));
                    groupProfileReply = groupProfileReply;
                }
            }
        }
        ImmutableList build = builder.build();
        View view = getView();
        if (view != null) {
            ((Spinner) view.findViewById(R.id.role_picker_spinner)).setAdapter((SpinnerAdapter) new ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, build));
        }
    }

    /* JADX INFO: compiled from: AvatarPickerForInvite.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J@\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\f2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/AvatarPickerForInvite$Companion;", "", "()V", "GROUP_ID_KEY", "", "GROUP_LIST_KEY", "GROUP_PROFILE_KEY", "GROUP_ROLES", "GROUP_TITLES_KEY", "makeArguments", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "uuid2", "groupProfileReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", AvatarPickerForInvite.GROUP_LIST_KEY, "Lcom/lumiyaviewer/lumiya/slproto/modules/groups/AvatarGroupList;", "groupTitlesReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupTitlesReply;", "groupRoleDataReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeArguments(UUID uuid, UUID uuid2, GroupProfileReply groupProfileReply, AvatarGroupList avatarGroupList, GroupTitlesReply groupTitlesReply, GroupRoleDataReply groupRoleDataReply) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(uuid2, "uuid2");
            Bundle makeFragmentArguments = ActivityUtils.makeFragmentArguments(uuid, null);
            makeFragmentArguments.putString(AvatarPickerForInvite.GROUP_ID_KEY, uuid2.toString());
            makeFragmentArguments.putParcelable(AvatarPickerForInvite.GROUP_PROFILE_KEY, groupProfileReply);
            makeFragmentArguments.putSerializable(AvatarPickerForInvite.GROUP_LIST_KEY, avatarGroupList);
            makeFragmentArguments.putParcelable(AvatarPickerForInvite.GROUP_TITLES_KEY, groupTitlesReply);
            makeFragmentArguments.putParcelable(AvatarPickerForInvite.GROUP_ROLES, groupRoleDataReply);
            return makeFragmentArguments;
        }
    }
}
