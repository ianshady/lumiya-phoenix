package com.lumiyaviewer.lumiya.data.room;

import android.database.Cursor;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/* JADX INFO: loaded from: classes15.dex */
public final class SearchGridResultRoomDao_Impl implements SearchGridResultRoomDao {
    private final RoomDatabase __db;
    private final EntityInsertionAdapter<SearchGridResultEntity> __insertionAdapterOfSearchGridResultEntity;
    private final SharedSQLiteStatement __preparedStmtOfDeleteOtherQueries;

    public SearchGridResultRoomDao_Impl(final RoomDatabase __db) {
        this.__db = __db;
        this.__insertionAdapterOfSearchGridResultEntity = new EntityInsertionAdapter<SearchGridResultEntity>(__db) { // from class: com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao_Impl.1
            @Override // androidx.room.SharedSQLiteStatement
            protected String createQuery() {
                return "INSERT OR REPLACE INTO `SearchGridResults` (`_id`,`SEARCH_UUID`,`ITEM_TYPE`,`ITEM_UUID`,`ITEM_NAME`,`LEVENSTEIN_DISTANCE`,`MEMBER_COUNT`) VALUES (?,?,?,?,?,?,?)";
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // androidx.room.EntityInsertionAdapter
            public void bind(final SupportSQLiteStatement statement, final SearchGridResultEntity entity) {
                if (entity.id == null) {
                    statement.bindNull(1);
                } else {
                    statement.bindLong(1, entity.id.longValue());
                }
                String _tmp = RoomConverters.fromUuid(entity.searchUUID);
                if (_tmp == null) {
                    statement.bindNull(2);
                } else {
                    statement.bindString(2, _tmp);
                }
                statement.bindLong(3, entity.itemType);
                String _tmp_1 = RoomConverters.fromUuid(entity.itemUUID);
                if (_tmp_1 == null) {
                    statement.bindNull(4);
                } else {
                    statement.bindString(4, _tmp_1);
                }
                if (entity.itemName == null) {
                    statement.bindNull(5);
                } else {
                    statement.bindString(5, entity.itemName);
                }
                statement.bindLong(6, entity.levensteinDistance);
                if (entity.memberCount == null) {
                    statement.bindNull(7);
                } else {
                    statement.bindLong(7, entity.memberCount.intValue());
                }
            }
        };
        this.__preparedStmtOfDeleteOtherQueries = new SharedSQLiteStatement(__db) { // from class: com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao_Impl.2
            @Override // androidx.room.SharedSQLiteStatement
            public String createQuery() {
                return "DELETE FROM SearchGridResults WHERE SEARCH_UUID <> ?";
            }
        };
    }

    @Override // com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao
    public long insert(final SearchGridResultEntity entity) {
        this.__db.assertNotSuspendingTransaction();
        this.__db.beginTransaction();
        try {
            long _result = this.__insertionAdapterOfSearchGridResultEntity.insertAndReturnId(entity);
            this.__db.setTransactionSuccessful();
            return _result;
        } finally {
            this.__db.endTransaction();
        }
    }

    @Override // com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao
    public void deleteOtherQueries(final UUID searchUUID) {
        this.__db.assertNotSuspendingTransaction();
        SupportSQLiteStatement _stmt = this.__preparedStmtOfDeleteOtherQueries.acquire();
        String _tmp = RoomConverters.fromUuid(searchUUID);
        if (_tmp == null) {
            _stmt.bindNull(1);
        } else {
            _stmt.bindString(1, _tmp);
        }
        try {
            this.__db.beginTransaction();
            try {
                _stmt.executeUpdateDelete();
                this.__db.setTransactionSuccessful();
                this.__db.endTransaction();
                this.__preparedStmtOfDeleteOtherQueries.release(_stmt);
            } catch (Throwable th) {
                this.__db.endTransaction();
                throw th;
            }
        } catch (Throwable th2) {
            this.__preparedStmtOfDeleteOtherQueries.release(_stmt);
            throw th2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.data.room.SearchGridResultRoomDao
    public List<SearchGridResultEntity> loadBySearch(final UUID searchUUID) {
        String _tmp_1;
        String _tmp_2;
        RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire("SELECT * FROM SearchGridResults WHERE SEARCH_UUID = ? ORDER BY LEVENSTEIN_DISTANCE ASC", 1);
        String _tmp = RoomConverters.fromUuid(searchUUID);
        if (_tmp == null) {
            _statement.bindNull(1);
        } else {
            _statement.bindString(1, _tmp);
        }
        this.__db.assertNotSuspendingTransaction();
        Long l = null;
        Cursor _cursor = DBUtil.query(this.__db, _statement, false, null);
        try {
            int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "_id");
            int _cursorIndexOfSearchUUID = CursorUtil.getColumnIndexOrThrow(_cursor, "SEARCH_UUID");
            int _cursorIndexOfItemType = CursorUtil.getColumnIndexOrThrow(_cursor, "ITEM_TYPE");
            int _cursorIndexOfItemUUID = CursorUtil.getColumnIndexOrThrow(_cursor, "ITEM_UUID");
            int _cursorIndexOfItemName = CursorUtil.getColumnIndexOrThrow(_cursor, "ITEM_NAME");
            int _cursorIndexOfLevensteinDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "LEVENSTEIN_DISTANCE");
            int _cursorIndexOfMemberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "MEMBER_COUNT");
            List<SearchGridResultEntity> _result = new ArrayList<>(_cursor.getCount());
            while (_cursor.moveToNext()) {
                SearchGridResultEntity _item = new SearchGridResultEntity();
                if (_cursor.isNull(_cursorIndexOfId)) {
                    _item.id = l;
                } else {
                    _item.id = Long.valueOf(_cursor.getLong(_cursorIndexOfId));
                }
                if (_cursor.isNull(_cursorIndexOfSearchUUID)) {
                    _tmp_1 = null;
                } else {
                    _tmp_1 = _cursor.getString(_cursorIndexOfSearchUUID);
                }
                int _cursorIndexOfId2 = _cursorIndexOfId;
                _item.searchUUID = RoomConverters.toUuid(_tmp_1);
                _item.itemType = _cursor.getInt(_cursorIndexOfItemType);
                if (_cursor.isNull(_cursorIndexOfItemUUID)) {
                    _tmp_2 = null;
                } else {
                    _tmp_2 = _cursor.getString(_cursorIndexOfItemUUID);
                }
                _item.itemUUID = RoomConverters.toUuid(_tmp_2);
                if (_cursor.isNull(_cursorIndexOfItemName)) {
                    _item.itemName = null;
                } else {
                    _item.itemName = _cursor.getString(_cursorIndexOfItemName);
                }
                _item.levensteinDistance = _cursor.getInt(_cursorIndexOfLevensteinDistance);
                if (_cursor.isNull(_cursorIndexOfMemberCount)) {
                    _item.memberCount = null;
                } else {
                    _item.memberCount = Integer.valueOf(_cursor.getInt(_cursorIndexOfMemberCount));
                }
                _result.add(_item);
                l = null;
                _cursorIndexOfId = _cursorIndexOfId2;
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
