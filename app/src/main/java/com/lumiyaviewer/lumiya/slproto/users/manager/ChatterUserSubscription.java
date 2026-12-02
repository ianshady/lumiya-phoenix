package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.UserName;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterUserSubscription.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\b\u0017\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0015\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\u0014J\u0015\u0010\u0015\u001a\u00020\u00122\b\u0010\u0016\u001a\u0004\u0018\u00010\u0010¢\u0006\u0002\u0010\u0017J\u000e\u0010\u0018\u001a\u00020\u00122\u0006\u0010\u0019\u001a\u00020\u000eJ\b\u0010\u001a\u001a\u00020\u0012H\u0016R\u001c\u0010\t\u001a\u0010\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u0010\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000e\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u000f\u001a\u0010\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u0010\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterUserSubscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterSubscription;", "sortedChatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;", "chatterIDUser", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID$ChatterIDUser;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "distanceSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Ljava/util/UUID;", "", "nameSubscription", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "onlineStatusSubscription", "", "onDistance", "", "f", "(Ljava/lang/Float;)V", "onOnlineStatus", "bool", "(Ljava/lang/Boolean;)V", "onUserName", "userName", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterUserSubscription extends ChatterSubscription {
    private Subscription<UUID, Float> distanceSubscription;
    private Subscription<UUID, UserName> nameSubscription;
    private Subscription<UUID, Boolean> onlineStatusSubscription;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatterUserSubscription(SortedChatterList sortedChatterList, ChatterID.ChatterIDUser chatterIDUser, UserManager userManager) {
        super(sortedChatterList, chatterIDUser, userManager);
        Intrinsics.checkNotNullParameter(sortedChatterList, "sortedChatterList");
        Intrinsics.checkNotNullParameter(chatterIDUser, "chatterIDUser");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.nameSubscription = userManager.getUserNames().subscribe(chatterIDUser.getUuid(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterUserSubscription$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterUserSubscription._init_$lambda$0(ChatterUserSubscription.this, (UserName) obj);
            }
        });
        this.onlineStatusSubscription = userManager.getChatterList().getFriendManager().getOnlineStatus().subscribe(chatterIDUser.getUuid(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterUserSubscription$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterUserSubscription._init_$lambda$1(ChatterUserSubscription.this, (Boolean) obj);
            }
        });
        this.distanceSubscription = userManager.getChatterList().getDistanceToUser().subscribe(chatterIDUser.getUuid(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterUserSubscription$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ChatterUserSubscription._init_$lambda$2(ChatterUserSubscription.this, (Float) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ChatterUserSubscription this$0, UserName userName) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(userName, "userName");
        this$0.onUserName(userName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(ChatterUserSubscription this$0, Boolean online) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onOnlineStatus(online);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$2(ChatterUserSubscription this$0, Float distance) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onDistance(distance);
    }

    public final void onDistance(Float f) {
        if (f != null && Float.compare(f.floatValue(), getDisplayData().getDistanceToUser()) != 0) {
            setChatterDisplayData(getDisplayData().withDistanceToUser(f.floatValue()));
        }
    }

    public final void onOnlineStatus(Boolean bool) {
        if (bool == null || Intrinsics.areEqual(Boolean.valueOf(getDisplayData().getIsOnline()), bool)) {
            return;
        }
        setChatterDisplayData(getDisplayData().withOnlineStatus(bool.booleanValue()));
    }

    public final void onUserName(UserName userName) {
        String userName2;
        Intrinsics.checkNotNullParameter(userName, "userName");
        if (GlobalOptions.INSTANCE.getInstance().getLegacyUserNames()) {
            userName2 = userName.getUserName();
        } else {
            userName2 = userName.getDisplayName();
        }
        if (Intrinsics.areEqual(userName2, getDisplayData().displayName)) {
            return;
        }
        setChatterDisplayData(getDisplayData().withDisplayName(userName2));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ChatterSubscription
    public void unsubscribe() {
        Subscription<UUID, UserName> subscription = this.nameSubscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        Subscription<UUID, Boolean> subscription2 = this.onlineStatusSubscription;
        if (subscription2 != null) {
            subscription2.unsubscribe();
        }
        Subscription<UUID, Float> subscription3 = this.distanceSubscription;
        if (subscription3 != null) {
            subscription3.unsubscribe();
        }
        super.unsubscribe();
    }
}
