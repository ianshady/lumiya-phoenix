package com.lumiyaviewer.lumiya.data.repository;

import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.dao.UserPic;
import com.lumiyaviewer.lumiya.dao.UserPicDao;
import com.lumiyaviewer.lumiya.data.room.UserPicEntity;
import com.lumiyaviewer.lumiya.data.room.UserPicRoomDao;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserPicRepositoryAdapter.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\f\u0010\u000b\u001a\u00020\f*\u00020\nH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/repository/UserPicRepositoryAdapter;", "", "greenDao", "Lcom/lumiyaviewer/lumiya/dao/UserPicDao;", "roomDao", "Lcom/lumiyaviewer/lumiya/data/room/UserPicRoomDao;", "(Lcom/lumiyaviewer/lumiya/dao/UserPicDao;Lcom/lumiyaviewer/lumiya/data/room/UserPicRoomDao;)V", "insertOrReplace", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "Lcom/lumiyaviewer/lumiya/dao/UserPic;", "toRoomEntity", "Lcom/lumiyaviewer/lumiya/data/room/UserPicEntity;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserPicRepositoryAdapter {
    private final UserPicDao greenDao;
    private final UserPicRoomDao roomDao;

    public UserPicRepositoryAdapter(UserPicDao greenDao, UserPicRoomDao roomDao) {
        Intrinsics.checkNotNullParameter(greenDao, "greenDao");
        this.greenDao = greenDao;
        this.roomDao = roomDao;
    }

    public final void insertOrReplace(UserPic value) {
        Intrinsics.checkNotNullParameter(value, "value");
        this.greenDao.insertOrReplace(value);
        UserPicRoomDao userPicRoomDao = this.roomDao;
        if (userPicRoomDao != null) {
            userPicRoomDao.insertOrReplace(toRoomEntity(value));
        }
    }

    private final UserPicEntity toRoomEntity(UserPic $this$toRoomEntity) {
        UserPicEntity entity = new UserPicEntity();
        entity.id = $this$toRoomEntity.getId();
        entity.uuid = $this$toRoomEntity.getUuid();
        entity.bitmap = $this$toRoomEntity.getBitmap();
        return entity;
    }
}
