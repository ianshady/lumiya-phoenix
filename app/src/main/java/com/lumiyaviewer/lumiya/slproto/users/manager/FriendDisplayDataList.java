package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.dao.Friend;
import com.lumiyaviewer.lumiya.dao.FriendDao;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import de.greenrobot.dao.query.WhereCondition;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FriendDisplayDataList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nH\u0014R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/FriendDisplayDataList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "onlineFriends", "", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;Z)V", "getChatters", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FriendDisplayDataList extends ChatterDisplayDataList {
    private final boolean onlineFriends;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public FriendDisplayDataList(UserManager userManager, OnListUpdated onListUpdated, boolean onlineFriends) {
        super(userManager, onListUpdated, null);
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onListUpdated, "onListUpdated");
        this.onlineFriends = onlineFriends;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayDataList
    protected List<ChatterID> getChatters() {
        List<Friend> listLoadAll;
        FriendDao friendDao = getUserManager().getDaoSession().getFriendDao();
        if (this.onlineFriends) {
            listLoadAll = friendDao.queryBuilder().where(FriendDao.Properties.IsOnline.eq(true), new WhereCondition[0]).list();
            Intrinsics.checkNotNull(listLoadAll);
        } else {
            listLoadAll = friendDao.loadAll();
            Intrinsics.checkNotNull(listLoadAll);
        }
        ArrayList result = new ArrayList(listLoadAll.size());
        for (Friend friend : listLoadAll) {
            result.add(ChatterID.INSTANCE.getUserChatterID(getUserManager().getUserID(), friend.getUuid()));
        }
        return result;
    }
}
