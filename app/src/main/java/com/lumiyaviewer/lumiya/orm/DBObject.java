package com.lumiyaviewer.lumiya.orm;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteStatement;
import android.os.Parcelable;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DBObject.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\u000f\b&\u0018\u00002\u00020\u0001:\u0001)B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u0019\b\u0016\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0004J\u0010\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\rH\u0004J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015H&J\u0012\u0010\u0016\u001a\u00020\u00132\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007H\u0016J\b\u0010\u0017\u001a\u00020\u0018H&J\u0013\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001aH$¢\u0006\u0002\u0010\u001cJ\u0006\u0010\u001d\u001a\u00020\tJ\b\u0010\u001e\u001a\u00020\u001bH$J\u0010\u0010\u001f\u001a\u00020\u00132\u0006\u0010\u0003\u001a\u00020\u0004H&J\u0010\u0010 \u001a\u00020\u00132\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007J\u0006\u0010!\u001a\u00020\u0013J\u0012\u0010\"\u001a\u00020\u00132\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007H\u0016J-\u0010#\u001a\u00020\u00132\b\u0010\u0006\u001a\u0004\u0018\u00010\u00072\u0006\u0010$\u001a\u00020\u001b2\f\u0010%\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001aH\u0014¢\u0006\u0002\u0010&J\u0018\u0010#\u001a\u00020\u00132\u0006\u0010'\u001a\u00020\u00152\u0006\u0010(\u001a\u00020\u0015H\u0014R\u0012\u0010\u000b\u001a\u00020\t8\u0004@\u0004X\u0085\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBObject;", "Landroid/os/Parcelable;", "()V", "cursor", "Landroid/database/Cursor;", "(Landroid/database/Cursor;)V", "db", "Landroid/database/sqlite/SQLiteDatabase;", "id", "", "(Landroid/database/sqlite/SQLiteDatabase;J)V", "_id", "UUIDfromBlob", "Ljava/util/UUID;", "bytes", "", "UUIDtoBlob", "uuid", "bindInsertOrUpdate", "", "statement", "Landroid/database/sqlite/SQLiteStatement;", "delete", "getContentValues", "Landroid/content/ContentValues;", "getFieldNames", "", "", "()[Ljava/lang/String;", "getId", "getTableName", "loadFromCursor", "reload", "resetId", "save", "updateOrInsert", "whereClause", "whereArgs", "(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;[Ljava/lang/String;)V", "updateStatement", "insertStatement", "DatabaseBindingException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class DBObject implements Parcelable {
    protected long _id;

    public abstract void bindInsertOrUpdate(SQLiteStatement statement);

    public abstract ContentValues getContentValues();

    protected abstract String[] getFieldNames();

    protected abstract String getTableName();

    public abstract void loadFromCursor(Cursor cursor);

    /* JADX INFO: compiled from: DBObject.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u00002\u00060\u0001j\u0002`\u0002B\u001b\b\u0016\u0012\n\u0010\u0003\u001a\u0006\u0012\u0002\b\u00030\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007B\u000f\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\b¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBObject$DatabaseBindingException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "cls", "Ljava/lang/Class;", "str", "", "(Ljava/lang/Class;Ljava/lang/String;)V", "(Ljava/lang/String;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class DatabaseBindingException extends Exception {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DatabaseBindingException(Class<?> cls, String str) {
            super("Failed to bind " + cls.getSimpleName() + ": " + str);
            Intrinsics.checkNotNullParameter(cls, "cls");
            Intrinsics.checkNotNullParameter(str, "str");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DatabaseBindingException(String str) {
            super(str);
            Intrinsics.checkNotNullParameter(str, "str");
        }
    }

    public DBObject() {
        this._id = 0L;
    }

    public DBObject(Cursor cursor) {
        Intrinsics.checkNotNullParameter(cursor, "cursor");
        loadFromCursor(cursor);
    }

    public DBObject(SQLiteDatabase db, long id) throws DatabaseBindingException {
        if (db == null) {
            throw new DatabaseBindingException(getClass(), "database not opened.");
        }
        Cursor query = db.query(getTableName(), getFieldNames(), "_id = ?", new String[]{String.valueOf(id)}, null, null, null);
        if (!query.moveToFirst()) {
            query.close();
            throw new DatabaseBindingException(getClass(), "not found: _id = " + id);
        }
        Intrinsics.checkNotNull(query);
        loadFromCursor(query);
        query.close();
    }

    protected final UUID UUIDfromBlob(byte[] bytes) {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        ByteBuffer bb = ByteBuffer.wrap(bytes);
        return new UUID(bb.getLong(), bb.getLong());
    }

    protected final byte[] UUIDtoBlob(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
        bb.putLong(uuid.getMostSignificantBits());
        bb.putLong(uuid.getLeastSignificantBits());
        byte[] bArrArray = bb.array();
        Intrinsics.checkNotNullExpressionValue(bArrArray, "array(...)");
        return bArrArray;
    }

    public void delete(SQLiteDatabase db) throws DatabaseBindingException {
        if (db == null) {
            throw new DatabaseBindingException(getClass(), "database not opened.");
        }
        if (this._id != 0) {
            db.delete(getTableName(), "_id = ?", new String[]{String.valueOf(this._id)});
        }
    }

    /* JADX INFO: renamed from: getId, reason: from getter */
    public final long get_id() {
        return this._id;
    }

    public final void reload(SQLiteDatabase db) throws DatabaseBindingException {
        if (db == null) {
            throw new DatabaseBindingException(getClass(), "database not opened.");
        }
        if (this._id != 0) {
            Cursor query = db.query(getTableName(), getFieldNames(), "_id = ?", new String[]{String.valueOf(this._id)}, null, null, null);
            if (query.moveToFirst()) {
                Intrinsics.checkNotNull(query);
                loadFromCursor(query);
            }
            query.close();
        }
    }

    public final void resetId() {
        this._id = 0L;
    }

    public void save(SQLiteDatabase db) throws DatabaseBindingException {
        if (db == null) {
            throw new DatabaseBindingException(getClass(), "database not opened.");
        }
        String tableName = getTableName();
        ContentValues contentValues = getContentValues();
        try {
            if (this._id != 0) {
                db.update(tableName, contentValues, "_id = ?", new String[]{String.valueOf(this._id)});
            } else {
                this._id = db.insert(tableName, null, contentValues);
            }
        } catch (SQLiteException e) {
            DatabaseBindingException ex = new DatabaseBindingException(getClass(), "insert or update failed");
            ex.initCause(e);
            throw ex;
        }
    }

    protected void updateOrInsert(SQLiteDatabase db, String whereClause, String[] whereArgs) throws DatabaseBindingException {
        Intrinsics.checkNotNullParameter(whereClause, "whereClause");
        Intrinsics.checkNotNullParameter(whereArgs, "whereArgs");
        if (db == null) {
            throw new DatabaseBindingException(getClass(), "database not opened.");
        }
        String tableName = getTableName();
        ContentValues contentValues = getContentValues();
        try {
            if (db.update(tableName, contentValues, whereClause, whereArgs) == 0) {
                this._id = db.insert(tableName, null, contentValues);
            }
        } catch (SQLiteException e) {
            DatabaseBindingException ex = new DatabaseBindingException(getClass(), "insert or update failed");
            ex.initCause(e);
            throw ex;
        }
    }

    protected void updateOrInsert(SQLiteStatement updateStatement, SQLiteStatement insertStatement) throws DatabaseBindingException {
        Intrinsics.checkNotNullParameter(updateStatement, "updateStatement");
        Intrinsics.checkNotNullParameter(insertStatement, "insertStatement");
        try {
            bindInsertOrUpdate(updateStatement);
            if (updateStatement.executeUpdateDelete() == 0) {
                bindInsertOrUpdate(insertStatement);
                this._id = insertStatement.executeInsert();
            }
        } catch (SQLiteException e) {
            DatabaseBindingException ex = new DatabaseBindingException(getClass(), "insert or update failed");
            ex.initCause(e);
            throw ex;
        }
    }
}
