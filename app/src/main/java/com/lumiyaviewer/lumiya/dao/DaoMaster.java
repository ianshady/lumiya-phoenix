package com.lumiyaviewer.lumiya.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.AbstractDaoMaster;
import de.greenrobot.dao.identityscope.IdentityScopeType;
import de.greenrobot.dao.internal.DaoConfig;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DaoMaster.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \t2\u00020\u0001:\u0003\t\n\u000bB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/DaoMaster;", "Lde/greenrobot/dao/AbstractDaoMaster;", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "(Landroid/database/sqlite/SQLiteDatabase;)V", "newSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "identityScopeType", "Lde/greenrobot/dao/identityscope/IdentityScopeType;", "Companion", "DevOpenHelper", "OpenHelper", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DaoMaster extends AbstractDaoMaster {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int SCHEMA_VERSION = 71;

    @JvmStatic
    public static final void createAllTables(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.createAllTables(sQLiteDatabase, z);
    }

    @JvmStatic
    public static final void dropAllTables(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.dropAllTables(sQLiteDatabase, z);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DaoMaster(SQLiteDatabase sqLiteDatabase) {
        super(sqLiteDatabase, 71);
        Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
        registerDaoClass(CachedResponseDao.class);
        registerDaoClass(CachedAssetDao.class);
        registerDaoClass(MoneyTransactionDao.class);
        registerDaoClass(MuteListCachedDataDao.class);
        registerDaoClass(SearchGridResultDao.class);
        registerDaoClass(GroupMemberDao.class);
        registerDaoClass(GroupMemberListDao.class);
        registerDaoClass(GroupRoleMemberDao.class);
        registerDaoClass(GroupRoleMemberListDao.class);
        registerDaoClass(UserDao.class);
        registerDaoClass(FriendDao.class);
        registerDaoClass(UserNameDao.class);
        registerDaoClass(UserPicDao.class);
        registerDaoClass(ChatMessageDao.class);
        registerDaoClass(ChatterDao.class);
    }

    @Override // de.greenrobot.dao.AbstractDaoMaster
    public DaoSession newSession() {
        SQLiteDatabase db = this.db;
        Intrinsics.checkNotNullExpressionValue(db, "db");
        IdentityScopeType identityScopeType = IdentityScopeType.Session;
        Map<Class<? extends AbstractDao<?, ?>>, DaoConfig> daoConfigMap = this.daoConfigMap;
        Intrinsics.checkNotNullExpressionValue(daoConfigMap, "daoConfigMap");
        return new DaoSession(db, identityScopeType, daoConfigMap);
    }

    @Override // de.greenrobot.dao.AbstractDaoMaster
    public DaoSession newSession(IdentityScopeType identityScopeType) {
        Intrinsics.checkNotNullParameter(identityScopeType, "identityScopeType");
        SQLiteDatabase db = this.db;
        Intrinsics.checkNotNullExpressionValue(db, "db");
        Map<Class<? extends AbstractDao<?, ?>>, DaoConfig> daoConfigMap = this.daoConfigMap;
        Intrinsics.checkNotNullExpressionValue(daoConfigMap, "daoConfigMap");
        return new DaoSession(db, identityScopeType, daoConfigMap);
    }

    /* JADX INFO: compiled from: DaoMaster.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b&\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/DaoMaster$OpenHelper;", "Landroid/database/sqlite/SQLiteOpenHelper;", "context", "Landroid/content/Context;", "name", "", "factory", "Landroid/database/sqlite/SQLiteDatabase$CursorFactory;", "(Landroid/content/Context;Ljava/lang/String;Landroid/database/sqlite/SQLiteDatabase$CursorFactory;)V", "onCreate", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class OpenHelper extends SQLiteOpenHelper {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public OpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory) {
            super(context, name, factory, 71);
            Intrinsics.checkNotNullParameter(context, "context");
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase sqLiteDatabase) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            Log.i("greenDAO", "Creating tables for schema version 71");
            DaoMaster.INSTANCE.createAllTables(sqLiteDatabase, false);
        }
    }

    /* JADX INFO: compiled from: DaoMaster.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ \u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000eH\u0016¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/DaoMaster$DevOpenHelper;", "Lcom/lumiyaviewer/lumiya/dao/DaoMaster$OpenHelper;", "context", "Landroid/content/Context;", "name", "", "factory", "Landroid/database/sqlite/SQLiteDatabase$CursorFactory;", "(Landroid/content/Context;Ljava/lang/String;Landroid/database/sqlite/SQLiteDatabase$CursorFactory;)V", "onUpgrade", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "oldVersion", "", "newVersion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class DevOpenHelper extends OpenHelper {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DevOpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory) {
            super(context, name, factory);
            Intrinsics.checkNotNullParameter(context, "context");
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            Log.i("greenDAO", "Upgrading schema from version " + oldVersion + " to " + newVersion + " by dropping all tables");
            DaoMaster.INSTANCE.dropAllTables(sqLiteDatabase, true);
            onCreate(sqLiteDatabase);
        }
    }

    /* JADX INFO: compiled from: DaoMaster.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/DaoMaster$Companion;", "", "()V", "SCHEMA_VERSION", "", "createAllTables", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "ifNotExists", "", "dropAllTables", "ifExists", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void createAllTables(SQLiteDatabase sqLiteDatabase, boolean ifNotExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            CachedResponseDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            CachedAssetDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            MoneyTransactionDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            MuteListCachedDataDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            SearchGridResultDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            GroupMemberDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            GroupMemberListDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            GroupRoleMemberDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            GroupRoleMemberListDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            UserDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            FriendDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            UserNameDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            UserPicDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            ChatMessageDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
            ChatterDao.INSTANCE.createTable(sqLiteDatabase, ifNotExists);
        }

        @JvmStatic
        public final void dropAllTables(SQLiteDatabase sqLiteDatabase, boolean ifExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            CachedResponseDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            CachedAssetDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            MoneyTransactionDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            MuteListCachedDataDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            SearchGridResultDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            GroupMemberDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            GroupMemberListDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            GroupRoleMemberDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            GroupRoleMemberListDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            UserDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            FriendDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            UserNameDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            UserPicDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            ChatMessageDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
            ChatterDao.INSTANCE.dropTable(sqLiteDatabase, ifExists);
        }
    }
}
