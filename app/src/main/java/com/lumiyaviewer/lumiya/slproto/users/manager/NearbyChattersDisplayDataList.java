package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import java.util.Comparator;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NearbyChattersDisplayDataList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH\u0014¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/NearbyChattersDisplayDataList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;)V", "getChatters", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NearbyChattersDisplayDataList extends ChatterDisplayDataList {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public NearbyChattersDisplayDataList(UserManager userManager, OnListUpdated onListUpdated) {
        super(userManager, onListUpdated, new Comparator() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.NearbyChattersDisplayDataList$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return NearbyChattersDisplayDataList._init_$lambda$0((ChatterDisplayData) obj, (ChatterDisplayData) obj2);
            }
        });
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onListUpdated, "onListUpdated");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int _init_$lambda$0(ChatterDisplayData first, ChatterDisplayData second) {
        Intrinsics.checkNotNullParameter(first, "first");
        Intrinsics.checkNotNullParameter(second, "second");
        int compare = Float.compare(first.getDistanceToUser(), second.getDistanceToUser());
        return compare != 0 ? compare : first.compareTo(second);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayDataList
    protected List<ChatterID> getChatters() {
        SLModules modules;
        SLAgentCircuit activeAgentCircuit = getUserManager().getActiveAgentCircuit();
        if (activeAgentCircuit != null && (modules = activeAgentCircuit.getModules()) != null) {
            return modules.getMinimap().getNearbyChatterList();
        }
        ImmutableList immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        return immutableListOf;
    }
}
