package com.lumiyaviewer.lumiya.data.repository;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.dao.SearchGridResultDao;
import com.lumiyaviewer.lumiya.data.room.SearchGridResultEntity;
import com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao;
import de.greenrobot.dao.query.WhereCondition;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SearchGridResultRepositoryAdapter.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\u000e\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rJ\f\u0010\u000e\u001a\u00020\u000f*\u00020\rH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/repository/SearchGridResultRepositoryAdapter;", "", "greenDao", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResultDao;", "roomDao", "Lcom/lumiyaviewer/lumiya/data/room/SearchGridResultRoomDao;", "(Lcom/lumiyaviewer/lumiya/dao/SearchGridResultDao;Lcom/lumiyaviewer/lumiya/data/room/SearchGridResultRoomDao;)V", "deleteOtherQueries", "", "searchUUID", "Ljava/util/UUID;", "insert", VrSettingsProviderContract.SETTING_VALUE_KEY, "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "toRoomEntity", "Lcom/lumiyaviewer/lumiya/data/room/SearchGridResultEntity;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SearchGridResultRepositoryAdapter {
    private final SearchGridResultDao greenDao;
    private final SearchGridResultRoomDao roomDao;

    public SearchGridResultRepositoryAdapter(SearchGridResultDao greenDao, SearchGridResultRoomDao roomDao) {
        Intrinsics.checkNotNullParameter(greenDao, "greenDao");
        this.greenDao = greenDao;
        this.roomDao = roomDao;
    }

    public final void insert(SearchGridResult value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.greenDao.insert(value);
        SearchGridResultRoomDao searchGridResultRoomDao = this.roomDao;
        if (searchGridResultRoomDao != null) {
            searchGridResultRoomDao.insert(toRoomEntity(value));
        }
    }

    public final void deleteOtherQueries(UUID searchUUID) {
        Intrinsics.checkNotNullParameter(searchUUID, "searchUUID");
        this.greenDao.queryBuilder().where(SearchGridResultDao.Properties.SearchUUID.notEq(searchUUID), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        SearchGridResultRoomDao searchGridResultRoomDao = this.roomDao;
        if (searchGridResultRoomDao != null) {
            searchGridResultRoomDao.deleteOtherQueries(searchUUID);
        }
    }

    private final SearchGridResultEntity toRoomEntity(SearchGridResult $this$toRoomEntity) {
        SearchGridResultEntity entity = new SearchGridResultEntity();
        entity.id = $this$toRoomEntity.getId();
        entity.searchUUID = $this$toRoomEntity.getSearchUUID();
        entity.itemType = $this$toRoomEntity.getItemType();
        entity.itemUUID = $this$toRoomEntity.getItemUUID();
        entity.itemName = $this$toRoomEntity.getItemName();
        entity.levensteinDistance = $this$toRoomEntity.getLevensteinDistance();
        entity.memberCount = $this$toRoomEntity.getMemberCount();
        return entity;
    }
}
