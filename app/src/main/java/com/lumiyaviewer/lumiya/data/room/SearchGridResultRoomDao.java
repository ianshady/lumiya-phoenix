package com.lumiyaviewer.lumiya.data.room;

import java.util.List;
import java.util.UUID;
import kotlin.Metadata;

/* JADX INFO: compiled from: SearchGridResultRoomDao.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\bg\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H'J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH'J\u0016\u0010\n\u001a\b\u0012\u0004\u0012\u00020\t0\u000b2\u0006\u0010\u0004\u001a\u00020\u0005H'¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/room/SearchGridResultRoomDao;", "", "deleteOtherQueries", "", "searchUUID", "Ljava/util/UUID;", "insert", "", "entity", "Lcom/lumiyaviewer/lumiya/data/room/SearchGridResultEntity;", "loadBySearch", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface SearchGridResultRoomDao {
    void deleteOtherQueries(UUID searchUUID);

    long insert(SearchGridResultEntity entity);

    List<SearchGridResultEntity> loadBySearch(UUID searchUUID);
}
