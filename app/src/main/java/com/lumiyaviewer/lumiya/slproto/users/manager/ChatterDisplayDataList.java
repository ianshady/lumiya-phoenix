package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterDisplayDataList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b&\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u001e\u0010\u0006\u001a\u001a\u0012\u0006\b\u0000\u0012\u00020\b\u0018\u00010\u0007j\f\u0012\u0006\b\u0000\u0012\u00020\b\u0018\u0001`\t¢\u0006\u0002\u0010\nJ\u0006\u0010\u0017\u001a\u00020\u0018J\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\b0\u001aJ\u000e\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\r0\u001cH$J\b\u0010\u001d\u001a\u00020\u0018H\u0002J\u0010\u0010\u001e\u001a\u00020\u00182\b\u0010\u001f\u001a\u0004\u0018\u00010 R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u000e0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0002\u001a\u00020\u0003X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "comparator", "Ljava/util/Comparator;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "Lkotlin/Comparator;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;Ljava/util/Comparator;)V", "chatterSubscriptions", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterSubscription;", "chatters", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;", "needsRefresh", "Ljava/util/concurrent/atomic/AtomicBoolean;", "refreshRunnable", "Ljava/lang/Runnable;", "getUserManager", "()Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "dispose", "", "getChatterList", "Lcom/google/common/collect/ImmutableList;", "getChatters", "", "refreshList", "requestRefresh", "executor", "Ljava/util/concurrent/Executor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ChatterDisplayDataList {
    private final Map<ChatterID, ChatterSubscription> chatterSubscriptions;
    private final SortedChatterList chatters;
    private final AtomicBoolean needsRefresh;
    private final Runnable refreshRunnable;
    private final UserManager userManager;

    protected abstract List<ChatterID> getChatters();

    public ChatterDisplayDataList(UserManager userManager, OnListUpdated onListUpdated, Comparator<? super ChatterDisplayData> comparator) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onListUpdated, "onListUpdated");
        this.userManager = userManager;
        this.chatters = new SortedChatterList(onListUpdated, comparator);
        this.chatterSubscriptions = new HashMap();
        this.needsRefresh = new AtomicBoolean(false);
        this.refreshRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayDataList$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ChatterDisplayDataList.refreshRunnable$lambda$0(ChatterDisplayDataList.this);
            }
        };
    }

    protected final UserManager getUserManager() {
        return this.userManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshRunnable$lambda$0(ChatterDisplayDataList this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.needsRefresh.set(false);
        this$0.refreshList();
    }

    private final void refreshList() {
        ChatterSubscription chatterGroupSubscription;
        Iterator<ChatterSubscription> it = this.chatterSubscriptions.values().iterator();
        while (it.hasNext()) {
            it.next().setValid(false);
        }
        for (ChatterID chatterID : getChatters()) {
            ChatterSubscription subscription = this.chatterSubscriptions.get(chatterID);
            if (subscription == null) {
                if (chatterID instanceof ChatterID.ChatterIDUser) {
                    chatterGroupSubscription = new ChatterUserSubscription(this.chatters, (ChatterID.ChatterIDUser) chatterID, this.userManager);
                } else if (chatterID instanceof ChatterID.ChatterIDGroup) {
                    chatterGroupSubscription = new ChatterGroupSubscription(this.chatters, (ChatterID.ChatterIDGroup) chatterID, this.userManager);
                } else if (chatterID instanceof ChatterID.ChatterIDConference) {
                    // BUILD 9.8-diag
                    chatterGroupSubscription = new ChatterConferenceSubscription(this.chatters, (ChatterID.ChatterIDConference) chatterID, this.userManager);
                } else {
                    chatterGroupSubscription = null;
                }
                subscription = chatterGroupSubscription;
                if (subscription != null) {
                    this.chatterSubscriptions.put(chatterID, subscription);
                }
            }
            if (subscription != null) {
                subscription.setValid(true);
            }
        }
        Iterator<Map.Entry<ChatterID, ChatterSubscription>> it2 = this.chatterSubscriptions.entrySet().iterator();
        while (it2.hasNext()) {
            ChatterSubscription value = it2.next().getValue();
            if (!value.getIsValid()) {
                it2.remove();
                value.dispose();
            }
        }
        Debug.Printf("FriendList: refreshList: %d subscriptions", Integer.valueOf(this.chatterSubscriptions.size()));
    }

    public final void dispose() {
        for (ChatterSubscription subscription : this.chatterSubscriptions.values()) {
            subscription.unsubscribe();
        }
    }

    public final ImmutableList<ChatterDisplayData> getChatterList() {
        return this.chatters.getChatterList();
    }

    public final void requestRefresh(Executor executor) {
        Debug.Printf("FriendList: requestRefresh: needsRefresh = %s", String.valueOf(this.needsRefresh.get()));
        if (this.needsRefresh.getAndSet(true)) {
            return;
        }
        if (executor != null) {
            executor.execute(this.refreshRunnable);
        } else {
            this.refreshRunnable.run();
        }
    }
}
