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

/* JADX INFO: compiled from: UserNameDao.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\u0018\u0000 \u001b2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001b\u001cB\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0002H\u0014J\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00032\b\u0010\u000e\u001a\u0004\u0018\u00010\u0002H\u0014J\b\u0010\u0010\u001a\u00020\u0011H\u0014J \u0010\u0012\u001a\u00020\u000b2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0018\u0010\u0012\u001a\u00020\u00022\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u001a\u0010\u0017\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0014J\u001a\u0010\u0018\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0019\u001a\u00020\u001aH\u0014¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserNameDao;", "Lde/greenrobot/dao/AbstractDao;", "Lcom/lumiyaviewer/lumiya/dao/UserName;", "Ljava/util/UUID;", "daoConfig", "Lde/greenrobot/dao/internal/DaoConfig;", "(Lde/greenrobot/dao/internal/DaoConfig;)V", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lde/greenrobot/dao/internal/DaoConfig;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "bindValues", "", "sqLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "userName", "getKey", "isEntityUpdateable", "", "readEntity", "cursor", "Landroid/database/Cursor;", TypedValues.CycleType.S_WAVE_OFFSET, "", "readKey", "updateKeyAfterInsert", "rowId", "", "Companion", "Properties", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserNameDao extends AbstractDao<UserName, UUID> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String TABLENAME = "UserNames";

    @JvmStatic
    public static final void createTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.createTable(sQLiteDatabase, z);
    }

    @JvmStatic
    public static final void dropTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.dropTable(sQLiteDatabase, z);
    }

    /* JADX INFO: compiled from: UserNameDao.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserNameDao$Properties;", "", "()V", "DisplayName", "Lde/greenrobot/dao/Property;", "IsBadUUID", "UserName", "Uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Properties {
        public static final Properties INSTANCE = new Properties();
        public static final Property Uuid = new Property(0, UUID.class, "uuid", true, "UUID");
        public static final Property UserName = new Property(1, String.class, "userName", false, "USER_NAME");
        public static final Property DisplayName = new Property(2, String.class, "displayName", false, "DISPLAY_NAME");
        public static final Property IsBadUUID = new Property(3, Boolean.TYPE, "isBadUUID", false, "IS_BAD_UUID");

        private Properties() {
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public UserNameDao(DaoConfig daoConfig) {
        super(daoConfig);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public UserNameDao(DaoConfig daoConfig, DaoSession daoSession) {
        super(daoConfig, daoSession);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement sqLiteStatement, UserName userName) {
        Intrinsics.checkNotNullParameter(sqLiteStatement, "sqLiteStatement");
        Intrinsics.checkNotNullParameter(userName, "userName");
        sqLiteStatement.clearBindings();
        UUID uuid = userName.getUuid();
        if (uuid != null) {
            sqLiteStatement.bindString(1, uuid.toString());
        }
        String un = userName.getUserName();
        if (un != null) {
            sqLiteStatement.bindString(2, un);
        }
        String displayName = userName.getDisplayName();
        if (displayName != null) {
            sqLiteStatement.bindString(3, displayName);
        }
        sqLiteStatement.bindLong(4, userName.isBadUUID ? 1L : 0L);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public UUID getKey(UserName userName) {
        if (userName != null) {
            return userName.getUuid();
        }
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    protected boolean isEntityUpdateable() {
        return true;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public UserName readEntity(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return new UserName(cursor.isNull(offset + 0) ? null : UUID.fromString(cursor.getString(offset + 0)), cursor.isNull(offset + 1) ? null : cursor.getString(offset + 1), cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2), cursor.getShort(offset + 3) != 0);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, UserName userName, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        Intrinsics.checkNotNullParameter(userName, "userName");
        userName.setUuid(cursor.isNull(offset + 0) ? null : UUID.fromString(cursor.getString(offset + 0)));
        userName.setUserName(cursor.isNull(offset + 1) ? null : cursor.getString(offset + 1));
        userName.setDisplayName(cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2));
        userName.isBadUUID = cursor.getShort(offset + 3) != 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public UUID readKey(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        if (cursor.isNull(offset + 0)) {
            return null;
        }
        return UUID.fromString(cursor.getString(offset + 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public UUID updateKeyAfterInsert(UserName userName, long rowId) {
        Intrinsics.checkNotNullParameter(userName, "userName");
        return userName.getUuid();
    }

    /* JADX INFO: compiled from: UserNameDao.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/UserNameDao$Companion;", "", "()V", "TABLENAME", "", "createTable", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "ifNotExists", "", "dropTable", "ifExists", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void createTable(SQLiteDatabase sqLiteDatabase, boolean ifNotExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String ifStr = ifNotExists ? "IF NOT EXISTS " : "";
            sqLiteDatabase.execSQL("CREATE TABLE " + ifStr + "'UserNames' ('UUID' TEXT PRIMARY KEY ,'USER_NAME' TEXT,'DISPLAY_NAME' TEXT,'IS_BAD_UUID' INTEGER NOT NULL );");
        }

        @JvmStatic
        public final void dropTable(SQLiteDatabase sqLiteDatabase, boolean ifExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String ifStr = ifExists ? "IF EXISTS " : "";
            sqLiteDatabase.execSQL("DROP TABLE " + ifStr + "'UserNames'");
        }
    }
}
