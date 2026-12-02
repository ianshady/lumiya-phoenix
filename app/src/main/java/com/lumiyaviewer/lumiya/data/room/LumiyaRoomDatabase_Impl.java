package com.lumiyaviewer.lumiya.data.room;

import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomMasterTable;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.lumiyaviewer.lumiya.dao.CachedResponseDao;
import com.lumiyaviewer.lumiya.dao.SearchGridResultDao;
import com.lumiyaviewer.lumiya.dao.UserPicDao;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes15.dex */
public final class LumiyaRoomDatabase_Impl extends LumiyaRoomDatabase {
    private volatile CachedResponseRoomDao _cachedResponseRoomDao;
    private volatile SearchGridResultRoomDao _searchGridResultRoomDao;
    private volatile UserPicRoomDao _userPicRoomDao;

    @Override // androidx.room.RoomDatabase
    protected SupportSQLiteOpenHelper createOpenHelper(final DatabaseConfiguration config) {
        SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) { // from class: com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase_Impl.1
            @Override // androidx.room.RoomOpenHelper.Delegate
            public void createAllTables(final SupportSQLiteDatabase db) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `CachedResponses` (`KEY` TEXT NOT NULL, `DATA` BLOB, `MUST_REVALIDATE` INTEGER NOT NULL, PRIMARY KEY(`KEY`))");
                db.execSQL("CREATE TABLE IF NOT EXISTS `USER_PIC` (`_id` INTEGER PRIMARY KEY AUTOINCREMENT, `UUID` TEXT, `BITMAP` BLOB)");
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_USER_PIC_UUID` ON `USER_PIC` (`UUID`)");
                db.execSQL("CREATE TABLE IF NOT EXISTS `SearchGridResults` (`_id` INTEGER PRIMARY KEY AUTOINCREMENT, `SEARCH_UUID` TEXT, `ITEM_TYPE` INTEGER NOT NULL, `ITEM_UUID` TEXT, `ITEM_NAME` TEXT, `LEVENSTEIN_DISTANCE` INTEGER NOT NULL, `MEMBER_COUNT` INTEGER)");
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_SearchGridResults_SEARCH_UUID` ON `SearchGridResults` (`SEARCH_UUID`)");
                db.execSQL(RoomMasterTable.CREATE_QUERY);
                db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'a5a97dfbddfcd4dc6449a12fccfa900b')");
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void dropAllTables(final SupportSQLiteDatabase db) {
                db.execSQL("DROP TABLE IF EXISTS `CachedResponses`");
                db.execSQL("DROP TABLE IF EXISTS `USER_PIC`");
                db.execSQL("DROP TABLE IF EXISTS `SearchGridResults`");
                List<? extends RoomDatabase.Callback> _callbacks = LumiyaRoomDatabase_Impl.this.mCallbacks;
                if (_callbacks != null) {
                    for (RoomDatabase.Callback _callback : _callbacks) {
                        _callback.onDestructiveMigration(db);
                    }
                }
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onCreate(final SupportSQLiteDatabase db) {
                List<? extends RoomDatabase.Callback> _callbacks = LumiyaRoomDatabase_Impl.this.mCallbacks;
                if (_callbacks != null) {
                    for (RoomDatabase.Callback _callback : _callbacks) {
                        _callback.onCreate(db);
                    }
                }
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onOpen(final SupportSQLiteDatabase db) {
                LumiyaRoomDatabase_Impl.this.mDatabase = db;
                LumiyaRoomDatabase_Impl.this.internalInitInvalidationTracker(db);
                List<? extends RoomDatabase.Callback> _callbacks = LumiyaRoomDatabase_Impl.this.mCallbacks;
                if (_callbacks != null) {
                    for (RoomDatabase.Callback _callback : _callbacks) {
                        _callback.onOpen(db);
                    }
                }
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onPreMigrate(final SupportSQLiteDatabase db) {
                DBUtil.dropFtsSyncTriggers(db);
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public void onPostMigrate(final SupportSQLiteDatabase db) {
            }

            @Override // androidx.room.RoomOpenHelper.Delegate
            public RoomOpenHelper.ValidationResult onValidateSchema(final SupportSQLiteDatabase db) {
                HashMap<String, TableInfo.Column> _columnsCachedResponses = new HashMap<>(3);
                _columnsCachedResponses.put("KEY", new TableInfo.Column("KEY", "TEXT", true, 1, null, 1));
                _columnsCachedResponses.put("DATA", new TableInfo.Column("DATA", "BLOB", false, 0, null, 1));
                _columnsCachedResponses.put("MUST_REVALIDATE", new TableInfo.Column("MUST_REVALIDATE", "INTEGER", true, 0, null, 1));
                HashSet<TableInfo.ForeignKey> _foreignKeysCachedResponses = new HashSet<>(0);
                HashSet<TableInfo.Index> _indicesCachedResponses = new HashSet<>(0);
                TableInfo _infoCachedResponses = new TableInfo(CachedResponseDao.TABLENAME, _columnsCachedResponses, _foreignKeysCachedResponses, _indicesCachedResponses);
                TableInfo _existingCachedResponses = TableInfo.read(db, CachedResponseDao.TABLENAME);
                if (!_infoCachedResponses.equals(_existingCachedResponses)) {
                    return new RoomOpenHelper.ValidationResult(false, "CachedResponses(com.lumiyaviewer.lumiya.data.room.CachedResponseEntity).\n Expected:\n" + _infoCachedResponses + "\n Found:\n" + _existingCachedResponses);
                }
                HashMap<String, TableInfo.Column> _columnsUSERPIC = new HashMap<>(3);
                _columnsUSERPIC.put("_id", new TableInfo.Column("_id", "INTEGER", false, 1, null, 1));
                _columnsUSERPIC.put("UUID", new TableInfo.Column("UUID", "TEXT", false, 0, null, 1));
                _columnsUSERPIC.put("BITMAP", new TableInfo.Column("BITMAP", "BLOB", false, 0, null, 1));
                HashSet<TableInfo.ForeignKey> _foreignKeysUSERPIC = new HashSet<>(0);
                HashSet<TableInfo.Index> _indicesUSERPIC = new HashSet<>(1);
                _indicesUSERPIC.add(new TableInfo.Index("index_USER_PIC_UUID", false, Arrays.asList("UUID"), Arrays.asList("ASC")));
                TableInfo _infoUSERPIC = new TableInfo(UserPicDao.TABLENAME, _columnsUSERPIC, _foreignKeysUSERPIC, _indicesUSERPIC);
                TableInfo _existingUSERPIC = TableInfo.read(db, UserPicDao.TABLENAME);
                if (!_infoUSERPIC.equals(_existingUSERPIC)) {
                    return new RoomOpenHelper.ValidationResult(false, "USER_PIC(com.lumiyaviewer.lumiya.data.room.UserPicEntity).\n Expected:\n" + _infoUSERPIC + "\n Found:\n" + _existingUSERPIC);
                }
                HashMap<String, TableInfo.Column> _columnsSearchGridResults = new HashMap<>(7);
                _columnsSearchGridResults.put("_id", new TableInfo.Column("_id", "INTEGER", false, 1, null, 1));
                _columnsSearchGridResults.put("SEARCH_UUID", new TableInfo.Column("SEARCH_UUID", "TEXT", false, 0, null, 1));
                _columnsSearchGridResults.put("ITEM_TYPE", new TableInfo.Column("ITEM_TYPE", "INTEGER", true, 0, null, 1));
                _columnsSearchGridResults.put("ITEM_UUID", new TableInfo.Column("ITEM_UUID", "TEXT", false, 0, null, 1));
                _columnsSearchGridResults.put("ITEM_NAME", new TableInfo.Column("ITEM_NAME", "TEXT", false, 0, null, 1));
                _columnsSearchGridResults.put("LEVENSTEIN_DISTANCE", new TableInfo.Column("LEVENSTEIN_DISTANCE", "INTEGER", true, 0, null, 1));
                _columnsSearchGridResults.put("MEMBER_COUNT", new TableInfo.Column("MEMBER_COUNT", "INTEGER", false, 0, null, 1));
                HashSet<TableInfo.ForeignKey> _foreignKeysSearchGridResults = new HashSet<>(0);
                HashSet<TableInfo.Index> _indicesSearchGridResults = new HashSet<>(1);
                _indicesSearchGridResults.add(new TableInfo.Index("index_SearchGridResults_SEARCH_UUID", false, Arrays.asList("SEARCH_UUID"), Arrays.asList("ASC")));
                TableInfo _infoSearchGridResults = new TableInfo(SearchGridResultDao.TABLENAME, _columnsSearchGridResults, _foreignKeysSearchGridResults, _indicesSearchGridResults);
                TableInfo _existingSearchGridResults = TableInfo.read(db, SearchGridResultDao.TABLENAME);
                if (!_infoSearchGridResults.equals(_existingSearchGridResults)) {
                    return new RoomOpenHelper.ValidationResult(false, "SearchGridResults(com.lumiyaviewer.lumiya.data.room.SearchGridResultEntity).\n Expected:\n" + _infoSearchGridResults + "\n Found:\n" + _existingSearchGridResults);
                }
                return new RoomOpenHelper.ValidationResult(true, null);
            }
        }, "a5a97dfbddfcd4dc6449a12fccfa900b", "4fb91ea226b9c99fcc9ce47fea0e88d8");
        SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
        SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
        return _helper;
    }

    @Override // androidx.room.RoomDatabase
    protected InvalidationTracker createInvalidationTracker() {
        HashMap<String, String> _shadowTablesMap = new HashMap<>(0);
        HashMap<String, Set<String>> _viewTables = new HashMap<>(0);
        return new InvalidationTracker(this, _shadowTablesMap, _viewTables, CachedResponseDao.TABLENAME, UserPicDao.TABLENAME, SearchGridResultDao.TABLENAME);
    }

    @Override // androidx.room.RoomDatabase
    public void clearAllTables() {
        super.assertNotMainThread();
        SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
        try {
            super.beginTransaction();
            _db.execSQL("DELETE FROM `CachedResponses`");
            _db.execSQL("DELETE FROM `USER_PIC`");
            _db.execSQL("DELETE FROM `SearchGridResults`");
            super.setTransactionSuccessful();
        } finally {
            super.endTransaction();
            _db.query("PRAGMA wal_checkpoint(FULL)").close();
            if (!_db.inTransaction()) {
                _db.execSQL("VACUUM");
            }
        }
    }

    @Override // androidx.room.RoomDatabase
    protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
        HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<>();
        _typeConvertersMap.put(CachedResponseRoomDao.class, CachedResponseRoomDao_Impl.getRequiredConverters());
        _typeConvertersMap.put(UserPicRoomDao.class, UserPicRoomDao_Impl.getRequiredConverters());
        _typeConvertersMap.put(SearchGridResultRoomDao.class, SearchGridResultRoomDao_Impl.getRequiredConverters());
        return _typeConvertersMap;
    }

    @Override // androidx.room.RoomDatabase
    public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
        HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<>();
        return _autoMigrationSpecsSet;
    }

    @Override // androidx.room.RoomDatabase
    public List<Migration> getAutoMigrations(final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
        List<Migration> _autoMigrations = new ArrayList<>();
        return _autoMigrations;
    }

    @Override // com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase
    public CachedResponseRoomDao cachedResponseDao() {
        CachedResponseRoomDao cachedResponseRoomDao;
        if (this._cachedResponseRoomDao != null) {
            return this._cachedResponseRoomDao;
        }
        synchronized (this) {
            if (this._cachedResponseRoomDao == null) {
                this._cachedResponseRoomDao = new CachedResponseRoomDao_Impl(this);
            }
            cachedResponseRoomDao = this._cachedResponseRoomDao;
        }
        return cachedResponseRoomDao;
    }

    @Override // com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase
    public UserPicRoomDao userPicDao() {
        UserPicRoomDao userPicRoomDao;
        if (this._userPicRoomDao != null) {
            return this._userPicRoomDao;
        }
        synchronized (this) {
            if (this._userPicRoomDao == null) {
                this._userPicRoomDao = new UserPicRoomDao_Impl(this);
            }
            userPicRoomDao = this._userPicRoomDao;
        }
        return userPicRoomDao;
    }

    @Override // com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase
    public SearchGridResultRoomDao searchGridResultDao() {
        SearchGridResultRoomDao searchGridResultRoomDao;
        if (this._searchGridResultRoomDao != null) {
            return this._searchGridResultRoomDao;
        }
        synchronized (this) {
            if (this._searchGridResultRoomDao == null) {
                this._searchGridResultRoomDao = new SearchGridResultRoomDao_Impl(this);
            }
            searchGridResultRoomDao = this._searchGridResultRoomDao;
        }
        return searchGridResultRoomDao;
    }
}
