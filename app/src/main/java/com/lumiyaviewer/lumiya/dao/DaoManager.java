package com.lumiyaviewer.lumiya.dao;

import android.database.sqlite.SQLiteDatabase;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.data.migration.RoomMigrationCoordinator;
import com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase;
import java.io.File;
import java.util.HashMap;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DaoManager.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\f\u001a\u0004\u0018\u00010\u00072\b\u0010\r\u001a\u0004\u0018\u00010\u0006H\u0007J\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u00062\b\u0010\u000f\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0004\u001a\u001e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005j\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0007`\bX\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\t\u001a\u001e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00060\u0005j\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u0006`\bX\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u000b\u001a\u001e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00070\u0005j\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u0007`\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/DaoManager;", "", "()V", "lock", "roomBySession", "Ljava/util/HashMap;", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "Lcom/lumiyaviewer/lumiya/data/room/LumiyaRoomDatabase;", "Lkotlin/collections/HashMap;", "userDaoSessions", "Ljava/util/UUID;", "userRoomDatabases", "getRoomDatabase", "daoSession", "getUserDaoSession", "uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DaoManager {
    public static final DaoManager INSTANCE = new DaoManager();
    private static final Object lock = new Object();
    private static final HashMap<UUID, DaoSession> userDaoSessions = new HashMap<>();
    private static final HashMap<UUID, LumiyaRoomDatabase> userRoomDatabases = new HashMap<>();
    private static final HashMap<DaoSession, LumiyaRoomDatabase> roomBySession = new HashMap<>();

    private DaoManager() {
    }

    @JvmStatic
    public static final DaoSession getUserDaoSession(UUID uuid) {
        DaoSession daoSession;
        if (uuid == null) {
            return null;
        }
        synchronized (lock) {
            daoSession = userDaoSessions.get(uuid);
            if (daoSession == null) {
                File dbDir = GlobalOptions.INSTANCE.getInstance().getCacheDir("database");
                File greenDbFile = new File(dbDir, "userdb-" + uuid + ".db");
                SQLiteDatabase writableDatabase = new DBOpenHelper(LumiyaApp.INSTANCE.getContext(), greenDbFile.getAbsolutePath(), null).getWritableDatabase();
                Intrinsics.checkNotNullExpressionValue(writableDatabase, "getWritableDatabase(...)");
                daoSession = new DaoMaster(writableDatabase).newSession();
                LumiyaRoomDatabase roomDb = userRoomDatabases.get(uuid);
                if (roomDb == null) {
                    roomDb = LumiyaRoomDatabase.INSTANCE.open(LumiyaApp.INSTANCE.getContext(), new File(dbDir, "userdb-room-" + uuid + ".db"));
                    userRoomDatabases.put(uuid, roomDb);
                    RoomMigrationCoordinator.INSTANCE.migrateIfNeeded(uuid, greenDbFile, roomDb);
                }
                roomBySession.put(daoSession, roomDb);
                userDaoSessions.put(uuid, daoSession);
            }
        }
        return daoSession;
    }

    @JvmStatic
    public static final LumiyaRoomDatabase getRoomDatabase(DaoSession daoSession) {
        LumiyaRoomDatabase lumiyaRoomDatabase;
        synchronized (lock) {
            lumiyaRoomDatabase = roomBySession.get(daoSession);
        }
        return lumiyaRoomDatabase;
    }
}
