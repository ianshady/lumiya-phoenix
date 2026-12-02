package com.lumiyaviewer.lumiya.data.room;

import android.database.Cursor;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes15.dex */
public final class UserPicRoomDao_Impl implements UserPicRoomDao {
    private final RoomDatabase __db;
    private final EntityInsertionAdapter<UserPicEntity> __insertionAdapterOfUserPicEntity;

    public UserPicRoomDao_Impl(final RoomDatabase __db) {
        this.__db = __db;
        this.__insertionAdapterOfUserPicEntity = new EntityInsertionAdapter<UserPicEntity>(__db) { // from class: com.lumiyaviewer.lumiya.data.room.UserPicRoomDao_Impl.1
            @Override // androidx.room.SharedSQLiteStatement
            protected String createQuery() {
                return "INSERT OR REPLACE INTO `USER_PIC` (`_id`,`UUID`,`BITMAP`) VALUES (?,?,?)";
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // androidx.room.EntityInsertionAdapter
            public void bind(final SupportSQLiteStatement statement, final UserPicEntity entity) {
                if (entity.id == null) {
                    statement.bindNull(1);
                } else {
                    statement.bindLong(1, entity.id.longValue());
                }
                if (entity.uuid == null) {
                    statement.bindNull(2);
                } else {
                    statement.bindString(2, entity.uuid);
                }
                if (entity.bitmap == null) {
                    statement.bindNull(3);
                } else {
                    statement.bindBlob(3, entity.bitmap);
                }
            }
        };
    }

    @Override // com.lumiyaviewer.lumiya.data.room.UserPicRoomDao
    public long insertOrReplace(final UserPicEntity entity) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            long _result = this.__insertionAdapterOfUserPicEntity.insertAndReturnId(entity);
            this.__db.setTransactionSuccessful();
            return _result;
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.lumiyaviewer.lumiya.data.room.UserPicRoomDao
    public UserPicEntity loadByUuid(final String uuid) {
        UserPicEntity _result;
        RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire("SELECT * FROM USER_PIC WHERE UUID = ? LIMIT 1", 1);
        if (uuid == null) {
            _statement.bindNull(1);
        } else {
            _statement.bindString(1, uuid);
        }
        this.__db.assertNotSuspendingTransaction();
        Cursor _cursor = DBUtil.query(this.__db, _statement, false, null);
        try {
            int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "_id");
            int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "UUID");
            int _cursorIndexOfBitmap = CursorUtil.getColumnIndexOrThrow(_cursor, "BITMAP");
            if (_cursor.moveToFirst()) {
                _result = new UserPicEntity();
                if (_cursor.isNull(_cursorIndexOfId)) {
                    _result.id = null;
                } else {
                    _result.id = Long.valueOf(_cursor.getLong(_cursorIndexOfId));
                }
                if (_cursor.isNull(_cursorIndexOfUuid)) {
                    _result.uuid = null;
                } else {
                    _result.uuid = _cursor.getString(_cursorIndexOfUuid);
                }
                if (_cursor.isNull(_cursorIndexOfBitmap)) {
                    _result.bitmap = null;
                } else {
                    _result.bitmap = _cursor.getBlob(_cursorIndexOfBitmap);
                }
            } else {
                _result = null;
            }
            return _result;
        } finally {
            _cursor.close();
            _statement.release();
        }
    }

    public static List<Class<?>> getRequiredConverters() {
        return Collections.emptyList();
    }
}
