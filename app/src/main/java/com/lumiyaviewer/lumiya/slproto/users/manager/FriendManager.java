package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.dao.FriendDao;
import com.lumiyaviewer.lumiya.react.RequestFinalProcessor;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthReply;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FriendManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0010J\u0012\u0010\u0015\u001a\u0004\u0018\u00010\u00162\b\u0010\u0014\u001a\u0004\u0018\u00010\u0010J\u0006\u0010\u0017\u001a\u00020\u0018J\u0006\u0010\u0019\u001a\u00020\u0018J\u0012\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u001bJ\u000e\u0010\u001c\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0010J\u001c\u0010\u001d\u001a\u00020\u00132\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00100\u001f2\u0006\u0010 \u001a\u00020\u0011J\u0014\u0010!\u001a\u00020\u00132\f\u0010\"\u001a\b\u0012\u0004\u0012\u00020$0#R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/FriendManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "chatterList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/dao/DaoSession;Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterList;)V", "friendDao", "Lcom/lumiyaviewer/lumiya/dao/FriendDao;", "onFriendListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "onFriendsOnlineListUpdated", "onlineStatus", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Ljava/util/UUID;", "", "addFriend", "", "uuid", "getFriend", "Lcom/lumiyaviewer/lumiya/dao/Friend;", "getFriendList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "getFriendsOnlineList", "getOnlineStatus", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "removeFriend", "setUsersOnline", "list", "", "online", "updateFriendList", "friends", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/auth/SLAuthReply$Friend;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FriendManager {
    private final ChatterList chatterList;
    private final FriendDao friendDao;
    private final OnListUpdated onFriendListUpdated;
    private final OnListUpdated onFriendsOnlineListUpdated;
    private final SubscriptionPool<UUID, Boolean> onlineStatus;
    private final UserManager userManager;

    /* JADX WARN: Multi-variable type inference failed */
    public FriendManager(UserManager userManager, DaoSession daoSession, ChatterList chatterList) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(chatterList, "chatterList");
        this.userManager = userManager;
        this.chatterList = chatterList;
        this.friendDao = daoSession.getFriendDao();
        this.onlineStatus = new SubscriptionPool<>(null, 1, null);
        this.onFriendListUpdated = new OnListUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.slproto.users.manager.OnListUpdated
            public final void onListUpdated() {
                FriendManager.onFriendListUpdated$lambda$0(FriendManager.this);
            }
        };
        this.onFriendsOnlineListUpdated = new OnListUpdated() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.slproto.users.manager.OnListUpdated
            public final void onListUpdated() {
                FriendManager.onFriendsOnlineListUpdated$lambda$1(FriendManager.this);
            }
        };
        new RequestFinalProcessor<UUID, Boolean>(this.onlineStatus, this.userManager.getDatabaseExecutor()) { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.FriendManager.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestFinalProcessor
            public Boolean processRequest(UUID key) {
                Intrinsics.checkNotNullParameter(key, "key");
                Friend load = FriendManager.this.friendDao.load(key);
                return Boolean.valueOf(load != null ? load.isOnline : false);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onFriendListUpdated$lambda$0(FriendManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.chatterList.notifyListUpdated(ChatterListType.Friends);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onFriendsOnlineListUpdated$lambda$1(FriendManager this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.chatterList.notifyListUpdated(ChatterListType.FriendsOnline);
    }

    public final void addFriend(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        if (this.friendDao.load(uuid) == null) {
            this.friendDao.insert(new Friend(uuid, 1, 1, false));
        }
        this.chatterList.updateList(ChatterListType.Friends);
        this.chatterList.updateList(ChatterListType.FriendsOnline);
    }

    public final Friend getFriend(UUID uuid) {
        if (uuid != null) {
            return this.friendDao.load(uuid);
        }
        return null;
    }

    public final ChatterDisplayDataList getFriendList() {
        return new FriendDisplayDataList(this.userManager, this.onFriendListUpdated, false);
    }

    public final ChatterDisplayDataList getFriendsOnlineList() {
        return new FriendDisplayDataList(this.userManager, this.onFriendsOnlineListUpdated, true);
    }

    public final Subscribable<UUID, Boolean> getOnlineStatus() {
        return this.onlineStatus;
    }

    public final void removeFriend(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.friendDao.deleteByKey(uuid);
        this.chatterList.updateList(ChatterListType.Friends);
        this.chatterList.updateList(ChatterListType.FriendsOnline);
    }

    public final void setUsersOnline(List<UUID> list, boolean online) {
        Intrinsics.checkNotNullParameter(list, "list");
        for (UUID uuid : list) {
            Friend load = this.friendDao.load(uuid);
            if (load != null) {
                load.isOnline = online;
                this.friendDao.update(load);
            }
            this.onlineStatus.requestUpdate(uuid);
        }
        this.chatterList.updateList(ChatterListType.FriendsOnline);
    }

    public final void updateFriendList(ImmutableList<SLAuthReply.Friend> friends) {
        Intrinsics.checkNotNullParameter(friends, "friends");
        HashSet seen = new HashSet();
        UnmodifiableIterator<SLAuthReply.Friend> it = friends.iterator();
        while (it.hasNext()) {
            SLAuthReply.Friend friend = it.next();
            UUID uuid = friend.uuid;
            Friend load = this.friendDao.load(uuid);
            if (load == null) {
                this.friendDao.insertOrReplace(new Friend(uuid, friend.rightsGiven, friend.rightsHas, false));
            } else if (load.getRightsGiven() != friend.rightsGiven || load.getRightsHas() != friend.rightsHas || load.isOnline) {
                load.setRightsGiven(friend.rightsGiven);
                load.setRightsHas(friend.rightsHas);
                load.isOnline = false;
                this.friendDao.update(load);
            }
            seen.add(uuid);
        }
        List<Friend> listLoadAll = this.friendDao.loadAll();
        Debug.Printf("FriendList: update[1], got %d friends", Integer.valueOf(listLoadAll.size()));
        for (Friend existing : listLoadAll) {
            if (!CollectionsKt.contains(seen, existing.getUuid())) {
                this.friendDao.delete(existing);
            }
        }
        this.chatterList.updateList(ChatterListType.Friends);
        this.chatterList.updateList(ChatterListType.FriendsOnline);
    }
}
