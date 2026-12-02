package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.slproto.modules.groups.AvatarGroupList;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupDisplayDataList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH\u0014¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/GroupDisplayDataList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;)V", "getChatters", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupDisplayDataList extends ChatterDisplayDataList {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GroupDisplayDataList(UserManager userManager, OnListUpdated onListUpdated) {
        super(userManager, onListUpdated, null);
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onListUpdated, "onListUpdated");
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayDataList
    protected List<ChatterID> getChatters() {
        AvatarGroupList avatarGroupList = getUserManager().getChatterList().getGroupManager().getAvatarGroupList();
        if (avatarGroupList == null) {
            ImmutableList immutableListOf = ImmutableList.of();
            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
            return immutableListOf;
        }
        ImmutableList.Builder builder = ImmutableList.builder();
        UnmodifiableIterator it = ((ImmutableCollection) avatarGroupList.Groups.values()).iterator();
        while (it.hasNext()) {
            AvatarGroupList.AvatarGroupEntry entry = (AvatarGroupList.AvatarGroupEntry) it.next();
            builder.add(ChatterID.INSTANCE.getGroupChatterID(getUserManager().getUserID(), entry.GroupID));
        }
        ImmutableList immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        return immutableListBuild;
    }
}
