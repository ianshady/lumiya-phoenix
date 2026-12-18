package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.lumiyaviewer.lumiya.dao.DaoManager;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.dao.SearchGridResultDao;
import com.lumiyaviewer.lumiya.data.repository.SearchGridResultRepositoryAdapter;
import com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase;
import com.lumiyaviewer.lumiya.react.DisposeHandler;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import com.lumiyaviewer.lumiya.slproto.messages.ClassifiedInfoReply;
import com.lumiyaviewer.lumiya.slproto.messages.EventInfoReply;
import java.util.UUID;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import de.greenrobot.dao.query.LazyList;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SearchManager.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0012\u001a\u00020\nJ\u0006\u0010\u0013\u001a\u00020\fJ\u0018\u0010\r\u001a\u0014\u0012\u0004\u0012\u00020\u000f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00110\u00100\u000eR\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\r\u001a\u0014\u0012\u0004\u0012\u00020\u000f\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00110\u00100\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/SearchManager;", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "dbExecutor", "Ljava/util/concurrent/Executor;", "searchGridResultDao", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResultDao;", "searchRepository", "Lcom/lumiyaviewer/lumiya/data/repository/SearchGridResultRepositoryAdapter;", "searchResults", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/slproto/modules/search/SearchGridQuery;", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "getSearchGridResultDao", "getSearchRepository", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SearchManager {
    private final Executor dbExecutor;
    private final SearchGridResultDao searchGridResultDao;
    private final SearchGridResultRepositoryAdapter searchRepository;
    private final SubscriptionPool<SearchGridQuery, LazyList<SearchGridResult>> searchResults;
    // Build 9.58: event detail replies by event ID.
    private final SubscriptionPool<Integer, EventInfoReply> eventInfo;
    // Build 9.63: classified detail replies by ID.
    private final SubscriptionPool<UUID, ClassifiedInfoReply> classifiedInfo;

    public SearchManager(UserManager userManager, DaoSession daoSession) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        this.dbExecutor = userManager.getDatabaseExecutor();
        this.searchGridResultDao = daoSession.getSearchGridResultDao();
        this.searchResults = new SubscriptionPool<>(null, 1, null);
        this.eventInfo = new SubscriptionPool<>(null, 1, null);
        this.classifiedInfo = new SubscriptionPool<>(null, 1, null);
        LumiyaRoomDatabase roomDatabase = DaoManager.getRoomDatabase(daoSession);
        this.searchRepository = new SearchGridResultRepositoryAdapter(this.searchGridResultDao, roomDatabase != null ? roomDatabase.searchGridResultDao() : null);
        this.searchResults.setDisposeHandler(new DisposeHandler() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SearchManager$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.DisposeHandler
            public final void onDispose(Object obj) {
                SearchManager._init_$lambda$0((LazyList) obj);
            }
        }, this.dbExecutor);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(LazyList results) {
        Intrinsics.checkNotNullParameter(results, "results");
        if (!results.isClosed()) {
            results.close();
        }
    }

    public final SearchGridResultDao getSearchGridResultDao() {
        return this.searchGridResultDao;
    }

    public final SearchGridResultRepositoryAdapter getSearchRepository() {
        return this.searchRepository;
    }

    public final SubscriptionPool<SearchGridQuery, LazyList<SearchGridResult>> searchResults() {
        return this.searchResults;
    }

    public final SubscriptionPool<Integer, EventInfoReply> eventInfo() {
        return this.eventInfo;
    }

    public final SubscriptionPool<UUID, ClassifiedInfoReply> classifiedInfo() {
        return this.classifiedInfo;
    }
}
