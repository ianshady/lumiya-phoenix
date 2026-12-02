package com.lumiyaviewer.lumiya.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserDao.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\b\u0018\u0000 \u001d2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001d\u001eB\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0002H\u0014J\u0019\u0010\u000f\u001a\u0004\u0018\u00010\u00032\b\u0010\u000e\u001a\u0004\u0018\u00010\u0002H\u0014¢\u0006\u0002\u0010\u0010J\b\u0010\u0011\u001a\u00020\u0012H\u0014J \u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u0018\u0010\u0013\u001a\u00020\u00022\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u001f\u0010\u0018\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0014¢\u0006\u0002\u0010\u0019J\u001d\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u001b\u001a\u00020\u0003H\u0014¢\u0006\u0002\u0010\u001c¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserDao;", "Lde/greenrobot/dao/AbstractDao;", "Lcom/lumiyaviewer/lumiya/dao/User;", "", "daoConfig", "Lde/greenrobot/dao/internal/DaoConfig;", "(Lde/greenrobot/dao/internal/DaoConfig;)V", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lde/greenrobot/dao/internal/DaoConfig;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "bindValues", "", "sqLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "user", "getKey", "(Lcom/lumiyaviewer/lumiya/dao/User;)Ljava/lang/Long;", "isEntityUpdateable", "", "readEntity", "cursor", "Landroid/database/Cursor;", TypedValues.CycleType.S_WAVE_OFFSET, "", "readKey", "(Landroid/database/Cursor;I)Ljava/lang/Long;", "updateKeyAfterInsert", "rowId", "(Lcom/lumiyaviewer/lumiya/dao/User;J)Ljava/lang/Long;", "Companion", "Properties", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserDao extends AbstractDao<User, Long> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String TABLENAME = "Users";

    @JvmStatic
    public static final void createTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.createTable(sQLiteDatabase, z);
    }

    @JvmStatic
    public static final void dropTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.dropTable(sQLiteDatabase, z);
    }

    /* JADX INFO: compiled from: UserDao.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserDao$Properties;", "", "()V", "BadUUID", "Lde/greenrobot/dao/Property;", "DisplayName", "Id", "IsFriend", "RightsGiven", "RightsHas", "UserName", "Uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Properties {
        public static final Properties INSTANCE = new Properties();
        public static final Property Id = new Property(0, Long.class, "id", true, "_id");
        public static final Property Uuid = new Property(1, UUID.class, "uuid", false, "UUID");
        public static final Property UserName = new Property(2, String.class, "userName", false, "USER_NAME");
        public static final Property DisplayName = new Property(3, String.class, "displayName", false, "DISPLAY_NAME");
        public static final Property BadUUID = new Property(4, Boolean.TYPE, "badUUID", false, "BAD_UUID");
        public static final Property IsFriend = new Property(5, Boolean.TYPE, "isFriend", false, "IS_FRIEND");
        public static final Property RightsGiven = new Property(6, Integer.TYPE, "rightsGiven", false, "RIGHTS_GIVEN");
        public static final Property RightsHas = new Property(7, Integer.TYPE, "rightsHas", false, "RIGHTS_HAS");

        private Properties() {
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public UserDao(DaoConfig daoConfig) {
        super(daoConfig);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public UserDao(DaoConfig daoConfig, DaoSession daoSession) {
        super(daoConfig, daoSession);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement sqLiteStatement, User user) {
        Intrinsics.checkNotNullParameter(sqLiteStatement, "sqLiteStatement");
        Intrinsics.checkNotNullParameter(user, "user");
        sqLiteStatement.clearBindings();
        Long id = user.getId();
        if (id != null) {
            sqLiteStatement.bindLong(1, id.longValue());
        }
        UUID uuid = user.getUuid();
        if (uuid != null) {
            sqLiteStatement.bindString(2, uuid.toString());
        }
        String userName = user.getUserName();
        if (userName != null) {
            sqLiteStatement.bindString(3, userName);
        }
        String displayName = user.getDisplayName();
        if (displayName != null) {
            sqLiteStatement.bindString(4, displayName);
        }
        sqLiteStatement.bindLong(5, user.getBadUUIDField() ? 1L : 0L);
        sqLiteStatement.bindLong(6, user.isFriend() ? 1L : 0L);
        sqLiteStatement.bindLong(7, user.getRightsGiven());
        sqLiteStatement.bindLong(8, user.getRightsHas());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(User user) {
        if (user != null) {
            return user.getId();
        }
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    protected boolean isEntityUpdateable() {
        return true;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public User readEntity(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return new User(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.isNull(offset + 1) ? null : UUID.fromString(cursor.getString(offset + 1)), cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2), cursor.isNull(offset + 3) ? null : cursor.getString(offset + 3), cursor.getShort(offset + 4) != 0, cursor.getShort(offset + 5) != 0, cursor.getInt(offset + 6), cursor.getInt(offset + 7));
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, User user, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        Intrinsics.checkNotNullParameter(user, "user");
        user.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        user.setUuid(cursor.isNull(offset + 1) ? null : UUID.fromString(cursor.getString(offset + 1)));
        user.setUserName(cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2));
        user.setDisplayName(cursor.isNull(offset + 3) ? null : cursor.getString(offset + 3));
        user.setBadUUID(cursor.getShort(offset + 4) != 0);
        user.setFriend(cursor.getShort(offset + 5) != 0);
        user.setRightsGiven(cursor.getInt(offset + 6));
        user.setRightsHas(cursor.getInt(offset + 7));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Long readKey(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        if (cursor.isNull(offset + 0)) {
            return null;
        }
        return Long.valueOf(cursor.getLong(offset + 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(User user, long rowId) {
        Intrinsics.checkNotNullParameter(user, "user");
        user.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    /* JADX INFO: compiled from: UserDao.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserDao$Companion;", "", "()V", "TABLENAME", "", "createTable", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "ifNotExists", "", "dropTable", "ifExists", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void createTable(SQLiteDatabase sqLiteDatabase, boolean ifNotExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String str = ifNotExists ? "IF NOT EXISTS " : "";
            sqLiteDatabase.execSQL("CREATE TABLE " + str + "'Users' ('_id' INTEGER PRIMARY KEY ,'UUID' TEXT,'USER_NAME' TEXT,'DISPLAY_NAME' TEXT,'BAD_UUID' INTEGER NOT NULL ,'IS_FRIEND' INTEGER NOT NULL ,'RIGHTS_GIVEN' INTEGER NOT NULL ,'RIGHTS_HAS' INTEGER NOT NULL );");
            sqLiteDatabase.execSQL("CREATE INDEX " + str + "IDX_Users_UUID ON Users (UUID);");
        }

        @JvmStatic
        public final void dropTable(SQLiteDatabase sqLiteDatabase, boolean ifExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String str = ifExists ? "IF EXISTS " : "";
            sqLiteDatabase.execSQL("DROP TABLE " + str + "'Users'");
        }
    }
}
