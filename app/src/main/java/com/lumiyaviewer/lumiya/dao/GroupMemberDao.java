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

/* JADX INFO: compiled from: GroupMemberDao.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\u0018\u0000 \u001b2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0002\u001b\u001cB\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0002H\u0014J\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00032\b\u0010\u000e\u001a\u0004\u0018\u00010\u0002H\u0014J\b\u0010\u0010\u001a\u00020\u0011H\u0014J \u0010\u0012\u001a\u00020\u000b2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0018\u0010\u0012\u001a\u00020\u00022\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u001a\u0010\u0017\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0014J\u001a\u0010\u0018\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u000e\u001a\u00020\u00022\u0006\u0010\u0019\u001a\u00020\u001aH\u0014¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao;", "Lde/greenrobot/dao/AbstractDao;", "Lcom/lumiyaviewer/lumiya/dao/GroupMember;", "Ljava/lang/Void;", "daoConfig", "Lde/greenrobot/dao/internal/DaoConfig;", "(Lde/greenrobot/dao/internal/DaoConfig;)V", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "(Lde/greenrobot/dao/internal/DaoConfig;Lcom/lumiyaviewer/lumiya/dao/DaoSession;)V", "bindValues", "", "sqLiteStatement", "Landroid/database/sqlite/SQLiteStatement;", "groupMember", "getKey", "isEntityUpdateable", "", "readEntity", "cursor", "Landroid/database/Cursor;", TypedValues.CycleType.S_WAVE_OFFSET, "", "readKey", "updateKeyAfterInsert", "rowId", "", "Companion", "Properties", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GroupMemberDao extends AbstractDao<GroupMember, Void> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String TABLENAME = "GroupMembers";

    @JvmStatic
    public static final void createTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.createTable(sQLiteDatabase, z);
    }

    @JvmStatic
    public static final void dropTable(SQLiteDatabase sQLiteDatabase, boolean z) {
        INSTANCE.dropTable(sQLiteDatabase, z);
    }

    /* JADX INFO: compiled from: GroupMemberDao.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao$Properties;", "", "()V", "AgentPowers", "Lde/greenrobot/dao/Property;", "Contribution", "GroupID", "IsOwner", "OnlineStatus", "RequestID", "Title", "UserID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Properties {
        public static final Properties INSTANCE = new Properties();
        public static final Property GroupID = new Property(0, UUID.class, "groupID", false, "GROUP_ID");
        public static final Property RequestID = new Property(1, UUID.class, "requestID", false, "REQUEST_ID");
        public static final Property UserID = new Property(2, UUID.class, "userID", false, "USER_ID");
        public static final Property Contribution = new Property(3, Integer.TYPE, "contribution", false, "CONTRIBUTION");
        public static final Property OnlineStatus = new Property(4, String.class, "onlineStatus", false, "ONLINE_STATUS");
        public static final Property AgentPowers = new Property(5, Long.TYPE, "agentPowers", false, "AGENT_POWERS");
        public static final Property Title = new Property(6, String.class, "title", false, "TITLE");
        public static final Property IsOwner = new Property(7, Boolean.TYPE, "isOwner", false, "IS_OWNER");

        private Properties() {
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GroupMemberDao(DaoConfig daoConfig) {
        super(daoConfig);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GroupMemberDao(DaoConfig daoConfig, DaoSession daoSession) {
        super(daoConfig, daoSession);
        Intrinsics.checkNotNullParameter(daoConfig, "daoConfig");
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement sqLiteStatement, GroupMember groupMember) {
        Intrinsics.checkNotNullParameter(sqLiteStatement, "sqLiteStatement");
        Intrinsics.checkNotNullParameter(groupMember, "groupMember");
        sqLiteStatement.clearBindings();
        sqLiteStatement.bindString(1, String.valueOf(groupMember.getGroupID()));
        sqLiteStatement.bindString(2, String.valueOf(groupMember.getRequestID()));
        sqLiteStatement.bindString(3, String.valueOf(groupMember.getUserID()));
        sqLiteStatement.bindLong(4, groupMember.getContribution());
        sqLiteStatement.bindString(5, groupMember.getOnlineStatus());
        sqLiteStatement.bindLong(6, groupMember.getAgentPowers());
        sqLiteStatement.bindString(7, groupMember.getTitle());
        sqLiteStatement.bindLong(8, groupMember.isOwner ? 1L : 0L);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(GroupMember groupMember) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    protected boolean isEntityUpdateable() {
        return true;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public GroupMember readEntity(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return new GroupMember(UUID.fromString(cursor.getString(offset + 0)), UUID.fromString(cursor.getString(offset + 1)), UUID.fromString(cursor.getString(offset + 2)), cursor.getInt(offset + 3), cursor.getString(offset + 4), cursor.getLong(offset + 5), cursor.getString(offset + 6), cursor.getShort(offset + 7) != 0);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, GroupMember groupMember, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        Intrinsics.checkNotNullParameter(groupMember, "groupMember");
        groupMember.setGroupID(UUID.fromString(cursor.getString(offset + 0)));
        groupMember.setRequestID(UUID.fromString(cursor.getString(offset + 1)));
        groupMember.setUserID(UUID.fromString(cursor.getString(offset + 2)));
        groupMember.setContribution(cursor.getInt(offset + 3));
        groupMember.setOnlineStatus(cursor.getString(offset + 4));
        groupMember.setAgentPowers(cursor.getLong(offset + 5));
        groupMember.setTitle(cursor.getString(offset + 6));
        groupMember.isOwner = cursor.getShort(offset + 7) != 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(GroupMember groupMember, long rowId) {
        Intrinsics.checkNotNullParameter(groupMember, "groupMember");
        return null;
    }

    /* JADX INFO: compiled from: GroupMemberDao.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/dao/GroupMemberDao$Companion;", "", "()V", "TABLENAME", "", "createTable", "", "sqLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "ifNotExists", "", "dropTable", "ifExists", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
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
            sqLiteDatabase.execSQL("CREATE TABLE " + str + "'GroupMembers' ('GROUP_ID' TEXT NOT NULL ,'REQUEST_ID' TEXT NOT NULL ,'USER_ID' TEXT NOT NULL ,'CONTRIBUTION' INTEGER NOT NULL ,'ONLINE_STATUS' TEXT NOT NULL ,'AGENT_POWERS' INTEGER NOT NULL ,'TITLE' TEXT NOT NULL ,'IS_OWNER' INTEGER NOT NULL );");
            sqLiteDatabase.execSQL("CREATE INDEX " + str + "IDX_GroupMembers_GROUP_ID_REQUEST_ID ON GroupMembers (GROUP_ID,REQUEST_ID);");
        }

        @JvmStatic
        public final void dropTable(SQLiteDatabase sqLiteDatabase, boolean ifExists) {
            Intrinsics.checkNotNullParameter(sqLiteDatabase, "sqLiteDatabase");
            String str = ifExists ? "IF EXISTS " : "";
            sqLiteDatabase.execSQL("DROP TABLE " + str + "'GroupMembers'");
        }
    }
}
