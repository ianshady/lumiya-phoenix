package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.dao.ChatterDao;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import de.greenrobot.dao.query.WhereCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ActiveChattersDisplayDataList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH\u0014¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersDisplayDataList;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayDataList;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;)V", "getChatters", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ActiveChattersDisplayDataList extends ChatterDisplayDataList {
    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ActiveChattersDisplayDataList(UserManager userManager, OnListUpdated onListUpdated) {
        super(userManager, onListUpdated, null);
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(onListUpdated, "onListUpdated");
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.ChatterDisplayDataList
    protected List<ChatterID> getChatters() {
        UserManager userManager = getUserManager();
        Intrinsics.checkNotNull(userManager);
        List<Chatter> list = userManager.getDaoSession().getChatterDao().queryBuilder().where(ChatterDao.Properties.Active.notEq(false), new WhereCondition[0]).list();
        ArrayList arrayList = new ArrayList(list.size());
        for (Chatter chatter : list) {
            ChatterID.Companion companion = ChatterID.INSTANCE;
            UserManager userManager2 = getUserManager();
            Intrinsics.checkNotNull(userManager2);
            UUID userID = userManager2.getUserID();
            Intrinsics.checkNotNull(chatter);
            ChatterID chatterIDFromDatabaseObject = companion.fromDatabaseObject(userID, chatter);
            Intrinsics.checkNotNull(chatterIDFromDatabaseObject);
            arrayList.add(chatterIDFromDatabaseObject);
        }
        return arrayList;
    }
}
