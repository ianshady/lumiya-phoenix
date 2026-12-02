package com.lumiyaviewer.lumiya.data.migration;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.preference.PreferenceManager;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.dao.CachedResponseDao;
import com.lumiyaviewer.lumiya.dao.SearchGridResultDao;
import com.lumiyaviewer.lumiya.dao.UserPicDao;
import com.lumiyaviewer.lumiya.data.room.CachedResponseEntity;
import com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao;
import com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase;
import com.lumiyaviewer.lumiya.data.room.SearchGridResultEntity;
import com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao;
import com.lumiyaviewer.lumiya.data.room.UserPicEntity;
import com.lumiyaviewer.lumiya.data.room.UserPicRoomDao;
import java.io.File;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RoomMigrationCoordinator.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0007\b\u0002¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/migration/RoomMigrationCoordinator;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RoomMigrationCoordinator {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final void migrateIfNeeded(UUID uuid, File file, LumiyaRoomDatabase lumiyaRoomDatabase) {
        INSTANCE.migrateIfNeeded(uuid, file, lumiyaRoomDatabase);
    }

    /* JADX INFO: compiled from: RoomMigrationCoordinator.kt */
    @Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002J \u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u0007\u001a\u00020\bH\u0007J\u0018\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002J\u0018\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002J\u0018\u0010\u0010\u001a\u00020\u00042\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002J(\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014H\u0002J\u0016\u0010\u0016\u001a\u0004\u0018\u00010\u0017*\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0002J\f\u0010\u001b\u001a\u00020\u001c*\u00020\u0018H\u0002J\u001b\u0010\u001d\u001a\u0004\u0018\u00010\u001a*\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0002¢\u0006\u0002\u0010\u001eJ\u001b\u0010\u001f\u001a\u0004\u0018\u00010\u001c*\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0002¢\u0006\u0002\u0010 J\u0014\u0010!\u001a\u00020\u001c*\u00020\u00062\u0006\u0010\"\u001a\u00020\u0014H\u0002J\u0014\u0010!\u001a\u00020\u001c*\u00020#2\u0006\u0010\"\u001a\u00020\u0014H\u0002J\u0016\u0010$\u001a\u0004\u0018\u00010\u0014*\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0002¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/migration/RoomMigrationCoordinator$Companion;", "", "()V", "migrateCachedResponses", "", "db", "Landroid/database/sqlite/SQLiteDatabase;", "roomDb", "Lcom/lumiyaviewer/lumiya/data/room/LumiyaRoomDatabase;", "migrateIfNeeded", "userId", "Ljava/util/UUID;", "greenDbFile", "Ljava/io/File;", "migrateSearchGridResults", "migrateUserPics", "validateParity", "greenDb", "validateTable", "table", "", "hashExpression", "blobOrNull", "", "Landroid/database/Cursor;", "column", "", "firstLongOrZero", "", "intOrNull", "(Landroid/database/Cursor;I)Ljava/lang/Integer;", "longOrNull", "(Landroid/database/Cursor;I)Ljava/lang/Long;", "singleLong", "query", "Landroidx/sqlite/db/SupportSQLiteDatabase;", "stringOrNull", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void migrateIfNeeded(UUID userId, File greenDbFile, LumiyaRoomDatabase roomDb) {
            Intrinsics.checkNotNullParameter(userId, "userId");
            Intrinsics.checkNotNullParameter(greenDbFile, "greenDbFile");
            Intrinsics.checkNotNullParameter(roomDb, "roomDb");
            String preferenceKey = "room_migrated_v1_" + userId;
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(LumiyaApp.INSTANCE.getContext());
            if (preferences.getBoolean(preferenceKey, false)) {
                return;
            }
            SQLiteDatabase sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(greenDbFile.getAbsolutePath(), null, 1);
            try {
                SQLiteDatabase greenDb = sQLiteDatabaseOpenDatabase;
                Companion companion = RoomMigrationCoordinator.INSTANCE;
                Intrinsics.checkNotNull(greenDb);
                companion.migrateCachedResponses(greenDb, roomDb);
                RoomMigrationCoordinator.INSTANCE.migrateUserPics(greenDb, roomDb);
                RoomMigrationCoordinator.INSTANCE.migrateSearchGridResults(greenDb, roomDb);
                RoomMigrationCoordinator.INSTANCE.validateParity(greenDb, roomDb);
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(sQLiteDatabaseOpenDatabase, null);
                preferences.edit().putBoolean(preferenceKey, true).apply();
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(sQLiteDatabaseOpenDatabase, th);
                    throw th2;
                }
            }
        }

        private final void migrateCachedResponses(SQLiteDatabase db, LumiyaRoomDatabase roomDb) {
            Cursor cursorRawQuery = db.rawQuery("SELECT KEY, DATA, MUST_REVALIDATE FROM CachedResponses", null);
            try {
                Cursor cursor = cursorRawQuery;
                while (cursor.moveToNext()) {
                    CachedResponseRoomDao cachedResponseRoomDaoCachedResponseDao = roomDb.cachedResponseDao();
                    CachedResponseEntity entity = new CachedResponseEntity();
                    boolean z = false;
                    String string = cursor.getString(0);
                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                    entity.key = string;
                    Companion companion = RoomMigrationCoordinator.INSTANCE;
                    Intrinsics.checkNotNull(cursor);
                    entity.data = companion.blobOrNull(cursor, 1);
                    if (cursor.getInt(2) != 0) {
                        z = true;
                    }
                    entity.mustRevalidate = z;
                    cachedResponseRoomDaoCachedResponseDao.insertOrReplace(entity);
                }
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(cursorRawQuery, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(cursorRawQuery, th);
                    throw th2;
                }
            }
        }

        private final void migrateUserPics(SQLiteDatabase db, LumiyaRoomDatabase roomDb) {
            Cursor cursorRawQuery = db.rawQuery("SELECT _id, UUID, BITMAP FROM USER_PIC", null);
            try {
                Cursor cursor = cursorRawQuery;
                while (cursor.moveToNext()) {
                    UserPicRoomDao userPicRoomDaoUserPicDao = roomDb.userPicDao();
                    UserPicEntity entity = new UserPicEntity();
                    Companion companion = RoomMigrationCoordinator.INSTANCE;
                    Intrinsics.checkNotNull(cursor);
                    entity.id = companion.longOrNull(cursor, 0);
                    entity.uuid = RoomMigrationCoordinator.INSTANCE.stringOrNull(cursor, 1);
                    entity.bitmap = RoomMigrationCoordinator.INSTANCE.blobOrNull(cursor, 2);
                    userPicRoomDaoUserPicDao.insertOrReplace(entity);
                }
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(cursorRawQuery, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(cursorRawQuery, th);
                    throw th2;
                }
            }
        }

        private final void migrateSearchGridResults(SQLiteDatabase db, LumiyaRoomDatabase roomDb) {
            Cursor cursorRawQuery = db.rawQuery("SELECT _id, SEARCH_UUID, ITEM_TYPE, ITEM_UUID, ITEM_NAME, LEVENSTEIN_DISTANCE, MEMBER_COUNT FROM SearchGridResults", null);
            try {
                Cursor cursor = cursorRawQuery;
                while (cursor.moveToNext()) {
                    SearchGridResultRoomDao searchGridResultRoomDaoSearchGridResultDao = roomDb.searchGridResultDao();
                    SearchGridResultEntity entity = new SearchGridResultEntity();
                    Companion companion = RoomMigrationCoordinator.INSTANCE;
                    Intrinsics.checkNotNull(cursor);
                    entity.id = companion.longOrNull(cursor, 0);
                    entity.searchUUID = UUID.fromString(cursor.getString(1));
                    entity.itemType = cursor.getInt(2);
                    entity.itemUUID = UUID.fromString(cursor.getString(3));
                    entity.itemName = cursor.getString(4);
                    entity.levensteinDistance = cursor.getInt(5);
                    entity.memberCount = RoomMigrationCoordinator.INSTANCE.intOrNull(cursor, 6);
                    searchGridResultRoomDaoSearchGridResultDao.insert(entity);
                }
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(cursorRawQuery, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(cursorRawQuery, th);
                    throw th2;
                }
            }
        }

        private final void validateParity(SQLiteDatabase greenDb, LumiyaRoomDatabase roomDb) {
            validateTable(greenDb, roomDb, CachedResponseDao.TABLENAME, "KEY || ':' || LENGTH(COALESCE(DATA, x'')) || ':' || MUST_REVALIDATE");
            validateTable(greenDb, roomDb, UserPicDao.TABLENAME, "COALESCE(UUID,'') || ':' || LENGTH(COALESCE(BITMAP, x''))");
            validateTable(greenDb, roomDb, SearchGridResultDao.TABLENAME, "SEARCH_UUID || ':' || ITEM_TYPE || ':' || ITEM_UUID || ':' || ITEM_NAME || ':' || LEVENSTEIN_DISTANCE || ':' || COALESCE(MEMBER_COUNT,-1)");
        }

        private final void validateTable(SQLiteDatabase greenDb, LumiyaRoomDatabase roomDb, String table, String hashExpression) {
            SupportSQLiteDatabase roomDatabase = roomDb.getOpenHelper().getWritableDatabase();
            long greenCount = singleLong(greenDb, "SELECT COUNT(*) FROM " + table);
            long roomCount = singleLong(roomDatabase, "SELECT COUNT(*) FROM " + table);
            long greenHash = singleLong(greenDb, "SELECT abs(sum(length(" + hashExpression + "))) FROM " + table);
            long roomHash = singleLong(roomDatabase, "SELECT abs(sum(length(" + hashExpression + "))) FROM " + table);
            Debug.Printf("Room parity table=%s greenCount=%d roomCount=%d greenHash=%d roomHash=%d", table, Long.valueOf(greenCount), Long.valueOf(roomCount), Long.valueOf(greenHash), Long.valueOf(roomHash));
        }

        private final long singleLong(SQLiteDatabase $this$singleLong, String query) {
            Cursor cursorRawQuery = $this$singleLong.rawQuery(query, null);
            try {
                Cursor it = cursorRawQuery;
                Companion companion = RoomMigrationCoordinator.INSTANCE;
                Intrinsics.checkNotNull(it);
                long jFirstLongOrZero = companion.firstLongOrZero(it);
                CloseableKt.closeFinally(cursorRawQuery, null);
                return jFirstLongOrZero;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(cursorRawQuery, th);
                    throw th2;
                }
            }
        }

        private final long singleLong(SupportSQLiteDatabase $this$singleLong, String query) {
            Cursor cursorQuery = $this$singleLong.query(query);
            try {
                Cursor it = cursorQuery;
                long jFirstLongOrZero = RoomMigrationCoordinator.INSTANCE.firstLongOrZero(it);
                CloseableKt.closeFinally(cursorQuery, null);
                return jFirstLongOrZero;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(cursorQuery, th);
                    throw th2;
                }
            }
        }

        private final long firstLongOrZero(Cursor $this$firstLongOrZero) {
            if ($this$firstLongOrZero.moveToFirst()) {
                return $this$firstLongOrZero.getLong(0);
            }
            return 0L;
        }

        private final Long longOrNull(Cursor $this$longOrNull, int column) {
            if ($this$longOrNull.isNull(column)) {
                return null;
            }
            return Long.valueOf($this$longOrNull.getLong(column));
        }

        private final Integer intOrNull(Cursor $this$intOrNull, int column) {
            if ($this$intOrNull.isNull(column)) {
                return null;
            }
            return Integer.valueOf($this$intOrNull.getInt(column));
        }

        private final String stringOrNull(Cursor $this$stringOrNull, int column) {
            if ($this$stringOrNull.isNull(column)) {
                return null;
            }
            return $this$stringOrNull.getString(column);
        }

        private final byte[] blobOrNull(Cursor $this$blobOrNull, int column) {
            if ($this$blobOrNull.isNull(column)) {
                return null;
            }
            return $this$blobOrNull.getBlob(column);
        }
    }

    private RoomMigrationCoordinator() {
    }
}
