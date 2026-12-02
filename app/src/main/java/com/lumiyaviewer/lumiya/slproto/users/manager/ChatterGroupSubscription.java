package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.GroupProfileReply;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterGroupSubscription.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0017\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\fJ\b\u0010\u0010\u001a\u00020\u000eH\u0016R\u001c\u0010\t\u001a\u0010\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterGroupSubscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterSubscription;", "sortedChatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;", "chatterIDGroup", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDGroup;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDGroup;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "groupProfileSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupProfileReply;", "onGroupProfile", "", "groupProfileReply", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterGroupSubscription extends ChatterSubscription {
    private Subscription<UUID, GroupProfileReply> groupProfileSubscription;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatterGroupSubscription(SortedChatterList sortedChatterList, ChatterID.ChatterIDGroup chatterIDGroup, UserManager userManager) {
        super(sortedChatterList, chatterIDGroup, userManager);
        Intrinsics.checkNotNullParameter(sortedChatterList, "sortedChatterList");
        Intrinsics.checkNotNullParameter(chatterIDGroup, "chatterIDGroup");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.groupProfileSubscription = userManager.getCachedGroupProfiles().getPool().subscribe(chatterIDGroup.getUuid(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterGroupSubscription$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterGroupSubscription._init_$lambda$0(ChatterGroupSubscription.this, (GroupProfileReply) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ChatterGroupSubscription this$0, GroupProfileReply groupProfile) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(groupProfile, "groupProfile");
        this$0.onGroupProfile(groupProfile);
    }

    public final void onGroupProfile(GroupProfileReply groupProfileReply) {
        Intrinsics.checkNotNullParameter(groupProfileReply, "groupProfileReply");
        String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(groupProfileReply.GroupData_Field.Name);
        if (Intrinsics.areEqual(stringFromVariableOEM, getDisplayData().displayName)) {
            return;
        }
        setChatterDisplayData(getDisplayData().withDisplayName(stringFromVariableOEM));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ChatterSubscription
    public void unsubscribe() {
        Subscription<UUID, GroupProfileReply> subscription = this.groupProfileSubscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        super.unsubscribe();
    }
}
