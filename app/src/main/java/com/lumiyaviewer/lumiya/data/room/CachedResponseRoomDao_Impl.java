package com.lumiyaviewer.lumiya.data.room;

import android.database.Cursor;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes15.dex */
public final class CachedResponseRoomDao_Impl implements CachedResponseRoomDao {
    private final RoomDatabase __db;
    private final EntityInsertionAdapter<CachedResponseEntity> __insertionAdapterOfCachedResponseEntity;
    private final EntityDeletionOrUpdateAdapter<CachedResponseEntity> __updateAdapterOfCachedResponseEntity;

    public CachedResponseRoomDao_Impl(final RoomDatabase __db) {
        this.__db = __db;
        this.__insertionAdapterOfCachedResponseEntity = new EntityInsertionAdapter<CachedResponseEntity>(__db) { // from class: com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao_Impl.1
            @Override // androidx.room.SharedSQLiteStatement
            protected String createQuery() {
                return "INSERT OR REPLACE INTO `CachedResponses` (`KEY`,`DATA`,`MUST_REVALIDATE`) VALUES (?,?,?)";
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // androidx.room.EntityInsertionAdapter
            public void bind(SupportSQLiteStatement supportSQLiteStatement, CachedResponseEntity cachedResponseEntity) {
                if (cachedResponseEntity.key == null) {
                    supportSQLiteStatement.bindNull(1);
                } else {
                    supportSQLiteStatement.bindString(1, cachedResponseEntity.key);
                }
                if (cachedResponseEntity.data == null) {
                    supportSQLiteStatement.bindNull(2);
                } else {
                    supportSQLiteStatement.bindBlob(2, cachedResponseEntity.data);
                }
                supportSQLiteStatement.bindLong(3, cachedResponseEntity.mustRevalidate ? 1L : 0L);
            }
        };
        this.__updateAdapterOfCachedResponseEntity = new EntityDeletionOrUpdateAdapter<CachedResponseEntity>(__db) { // from class: com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao_Impl.2
            @Override // androidx.room.EntityDeletionOrUpdateAdapter, androidx.room.SharedSQLiteStatement
            protected String createQuery() {
                return "UPDATE OR ABORT `CachedResponses` SET `KEY` = ?,`DATA` = ?,`MUST_REVALIDATE` = ? WHERE `KEY` = ?";
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // androidx.room.EntityDeletionOrUpdateAdapter
            public void bind(SupportSQLiteStatement supportSQLiteStatement, CachedResponseEntity cachedResponseEntity) {
                if (cachedResponseEntity.key == null) {
                    supportSQLiteStatement.bindNull(1);
                } else {
                    supportSQLiteStatement.bindString(1, cachedResponseEntity.key);
                }
                if (cachedResponseEntity.data == null) {
                    supportSQLiteStatement.bindNull(2);
                } else {
                    supportSQLiteStatement.bindBlob(2, cachedResponseEntity.data);
                }
                supportSQLiteStatement.bindLong(3, cachedResponseEntity.mustRevalidate ? 1L : 0L);
                if (cachedResponseEntity.key == null) {
                    supportSQLiteStatement.bindNull(4);
                } else {
                    supportSQLiteStatement.bindString(4, cachedResponseEntity.key);
                }
            }
        };
    }

    @Override // com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao
    public void insertOrReplace(final CachedResponseEntity entity) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__insertionAdapterOfCachedResponseEntity.insert(entity);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao
    public void update(final CachedResponseEntity entity) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            this.__updateAdapterOfCachedResponseEntity.handle(entity);
            this.__db.setTransactionSuccessful();
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.lumiyaviewer.lumiya.data.room.CachedResponseRoomDao
    public CachedResponseEntity load(final String key) {
        CachedResponseEntity _result;
        boolean z = true;
        RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire("SELECT * FROM CachedResponses WHERE `KEY` = ? LIMIT 1", 1);
        if (key == null) {
            _statement.bindNull(1);
        } else {
            _statement.bindString(1, key);
        }
        this.__db.assertNotSuspendingTransaction();
        Cursor _cursor = DBUtil.query(this.__db, _statement, false, null);
        try {
            int _cursorIndexOfKey = CursorUtil.getColumnIndexOrThrow(_cursor, "KEY");
            int _cursorIndexOfData = CursorUtil.getColumnIndexOrThrow(_cursor, "DATA");
            int _cursorIndexOfMustRevalidate = CursorUtil.getColumnIndexOrThrow(_cursor, "MUST_REVALIDATE");
            if (_cursor.moveToFirst()) {
                _result = new CachedResponseEntity();
                if (_cursor.isNull(_cursorIndexOfKey)) {
                    _result.key = null;
                } else {
                    _result.key = _cursor.getString(_cursorIndexOfKey);
                }
                if (_cursor.isNull(_cursorIndexOfData)) {
                    _result.data = null;
                } else {
                    _result.data = _cursor.getBlob(_cursorIndexOfData);
                }
                int _tmp = _cursor.getInt(_cursorIndexOfMustRevalidate);
                if (_tmp == 0) {
                    z = false;
                }
                _result.mustRevalidate = z;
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
