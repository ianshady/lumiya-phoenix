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

/* JADX INFO: compiled from: ChatterDao.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\b\u0018\u0000 \u001d2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001d\u001eB\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0002H\u0014J\u0019\u0010\u000f\u001a\u0004\u0018\u00010\u00032\b\u0010\u000e\u001a\u0004\u0018\u00010\u0002H\u0014¢\u0006\u0002\u0010\u0010J\b\u0010\u0011\u001a\u00020\u0012H\u0014J \u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u0018\u0010\u0013\u001a\u00020\u00022\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u001f\u0010\u0018\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0014¢\u0006\u0002\u0010\u0019J\u001d\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u001b\u001a\u00020\u0003H\u0014¢\u0006\u0002\u0010\u001c¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatterDao;", "Lde/greenrobot/dao/AbstractDao;", "Lcom/lumiyaviewer/lumiya/dao/Chatter;", "", "daoConfig", "Lde/greenrobot/dao/internal/DaoConfig;", "(Lde/greenrobot/dao/internal/DaoConfig;)V", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lde/greenrobot/dao/internal/DaoConfig;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "bindValues", "", "sqLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "chatter", "getKey", "(Lcom/lumiyaviewer/lumiya/dao/Chatter;)Ljava/lang/Long;", "isEntityUpdateable", "", "readEntity", "cursor", "Landroid/database/Cursor;", TypedValues.CycleType.S_WAVE_OFFSET, "", "readKey", "(Landroid/database/Cursor;I)Ljava/lang/Long;", "updateKeyAfterInsert", "rowId", "(Lcom/lumiyaviewer/lumiya/dao/Chatter;J)Ljava/lang/Long;", "Companion", "Properties", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatterDao extends AbstractDao<Chatter, Long> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String TABLENAME = "CHATTER";

    @JvmStatic
    public static final void createTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.createTable(sQLiteDatabase, z);
    }

    @JvmStatic
    public static final void dropTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.dropTable(sQLiteDatabase, z);
    }

    /* JADX INFO: compiled from: ChatterDao.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatterDao$Properties;", "", "()V", "Active", "Lde/greenrobot/dao/Property;", "Id", "LastMessageID", "LastSessionID", "Muted", "Type", "UnreadCount", "Uuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Properties {
        public static final Properties INSTANCE = new Properties();
        public static final Property Id = new Property(0, Long.class, "id", true, "_id");
        public static final Property Type = new Property(1, Integer.TYPE, "type", false, "TYPE");
        public static final Property Uuid = new Property(2, UUID.class, "uuid", false, "UUID");
        public static final Property Active = new Property(3, Boolean.TYPE, "active", false, "ACTIVE");
        public static final Property Muted = new Property(4, Boolean.TYPE, "muted", false, "MUTED");
        public static final Property UnreadCount = new Property(5, Integer.TYPE, "unreadCount", false, "UNREAD_COUNT");
        public static final Property LastMessageID = new Property(6, Long.class, "lastMessageID", false, "LAST_MESSAGE_ID");
        public static final Property LastSessionID = new Property(7, UUID.class, "lastSessionID", false, "LAST_SESSION_ID");

        private Properties() {
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatterDao(DaoConfig daoConfig) {
        super(daoConfig);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChatterDao(DaoConfig daoConfig, DaoSession daoSession) {
        super(daoConfig, daoSession);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement sqLiteStatement, Chatter chatter) {
        Intrinsics.checkNotNullParameter(sqLiteStatement, "sqLiteStatement");
        Intrinsics.checkNotNullParameter(chatter, "chatter");
        sqLiteStatement.clearBindings();
        Long id = chatter.getId();
        if (id != null) {
            sqLiteStatement.bindLong(1, id.longValue());
        }
        sqLiteStatement.bindLong(2, chatter.getType());
        UUID uuid = chatter.getUuid();
        if (uuid != null) {
            sqLiteStatement.bindString(3, uuid.toString());
        }
        sqLiteStatement.bindLong(4, chatter.getActiveField() ? 1L : 0L);
        sqLiteStatement.bindLong(5, chatter.getMutedField() ? 1L : 0L);
        sqLiteStatement.bindLong(6, chatter.getUnreadCount());
        Long lastMessageID = chatter.getLastMessageID();
        if (lastMessageID != null) {
            sqLiteStatement.bindLong(7, lastMessageID.longValue());
        }
        UUID lastSessionID = chatter.getLastSessionID();
        if (lastSessionID != null) {
            sqLiteStatement.bindString(8, lastSessionID.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(Chatter chatter) {
        if (chatter != null) {
            return chatter.getId();
        }
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    protected boolean isEntityUpdateable() {
        return true;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Chatter readEntity(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return new Chatter(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getInt(offset + 1), cursor.isNull(offset + 2) ? null : UUID.fromString(cursor.getString(offset + 2)), cursor.getShort(offset + 3) != 0, cursor.getShort(offset + 4) != 0, cursor.getInt(offset + 5), cursor.isNull(offset + 6) ? null : Long.valueOf(cursor.getLong(offset + 6)), cursor.isNull(offset + 7) ? null : UUID.fromString(cursor.getString(offset + 7)));
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, Chatter chatter, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        Intrinsics.checkNotNullParameter(chatter, "chatter");
        chatter.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        chatter.setType(cursor.getInt(offset + 1));
        chatter.setUuid(cursor.isNull(offset + 2) ? null : UUID.fromString(cursor.getString(offset + 2)));
        chatter.setActive(cursor.getShort(offset + 3) != 0);
        chatter.setMuted(cursor.getShort(offset + 4) != 0);
        chatter.setUnreadCount(cursor.getInt(offset + 5));
        chatter.setLastMessageID(cursor.isNull(offset + 6) ? null : Long.valueOf(cursor.getLong(offset + 6)));
        chatter.setLastSessionID(cursor.isNull(offset + 7) ? null : UUID.fromString(cursor.getString(offset + 7)));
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
    public Long updateKeyAfterInsert(Chatter chatter, long rowId) {
        Intrinsics.checkNotNullParameter(chatter, "chatter");
        chatter.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    /* JADX INFO: compiled from: ChatterDao.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/ChatterDao$Companion;", "", "()V", "TABLENAME", "", "createTable", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "ifNotExists", "", "dropTable", "ifExists", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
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
            sqLiteDatabase.execSQL("CREATE TABLE " + str + "'CHATTER' ('_id' INTEGER PRIMARY KEY ,'TYPE' INTEGER NOT NULL ,'UUID' TEXT,'ACTIVE' INTEGER NOT NULL ,'MUTED' INTEGER NOT NULL ,'UNREAD_COUNT' INTEGER NOT NULL ,'LAST_MESSAGE_ID' INTEGER,'LAST_SESSION_ID' TEXT);");
            sqLiteDatabase.execSQL("CREATE INDEX " + str + "IDX_CHATTER_TYPE_UUID ON CHATTER (TYPE,UUID);");
        }

        @JvmStatic
        public final void dropTable(SQLiteDatabase sqLiteDatabase, boolean ifExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String str = ifExists ? "IF EXISTS " : "";
            sqLiteDatabase.execSQL("DROP TABLE " + str + "'CHATTER'");
        }
    }
}
