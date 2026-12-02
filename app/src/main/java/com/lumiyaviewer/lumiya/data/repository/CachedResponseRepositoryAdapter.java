package com.lumiyaviewer.lumiya.data.repository;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.dao.CachedResponse;
import com.lumiyaviewer.lumiya.dao.CachedResponseDao;
import com.lumiyaviewer.lumiya.data.room.CachedResponseEntity;
import com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CachedResponseRepositoryAdapter.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\u0010\u0010\u000b\u001a\u0004\u0018\u00010\n2\u0006\u0010\f\u001a\u00020\rJ\u000e\u0010\u000e\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\f\u0010\u000f\u001a\u00020\u0010*\u00020\nH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/repository/CachedResponseRepositoryAdapter;", "", "greenDao", "Lcom/lumiyaviewer/lumiya/dao/CachedResponseDao;", "roomDao", "Lcom/lumiyaviewer/lumiya/data/room/CachedResponseRoomDao;", "(Lcom/lumiyaviewer/lumiya/dao/CachedResponseDao;Lcom/lumiyaviewer/lumiya/data/room/CachedResponseRoomDao;)V", "insertOrReplace", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "Lcom/lumiyaviewer/lumiya/dao/CachedResponse;", "load", "key", "", "update", "toRoomEntity", "Lcom/lumiyaviewer/lumiya/data/room/CachedResponseEntity;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CachedResponseRepositoryAdapter {
    private final CachedResponseDao greenDao;
    private final CachedResponseRoomDao roomDao;

    public CachedResponseRepositoryAdapter(CachedResponseDao greenDao, CachedResponseRoomDao roomDao) {
        Intrinsics.checkNotNullParameter(greenDao, "greenDao");
        this.greenDao = greenDao;
        this.roomDao = roomDao;
    }

    public final CachedResponse load(String key) {
        Intrinsics.checkNotNullParameter(key, "key");
        return this.greenDao.load(key);
    }

    public final void insertOrReplace(CachedResponse value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.greenDao.insertOrReplace(value);
        CachedResponseRoomDao cachedResponseRoomDao = this.roomDao;
        if (cachedResponseRoomDao != null) {
            cachedResponseRoomDao.insertOrReplace(toRoomEntity(value));
        }
    }

    public final void update(CachedResponse value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.greenDao.update(value);
        CachedResponseRoomDao cachedResponseRoomDao = this.roomDao;
        if (cachedResponseRoomDao != null) {
            cachedResponseRoomDao.update(toRoomEntity(value));
        }
    }

    private final CachedResponseEntity toRoomEntity(CachedResponse $this$toRoomEntity) {
        CachedResponseEntity entity = new CachedResponseEntity();
        String key = $this$toRoomEntity.getKey();
        if (key == null) {
            key = "";
        }
        entity.key = key;
        entity.data = $this$toRoomEntity.getData();
        entity.mustRevalidate = $this$toRoomEntity.getMustRevalidate();
        return entity;
    }
}
