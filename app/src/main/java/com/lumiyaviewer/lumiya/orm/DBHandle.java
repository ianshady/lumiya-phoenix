package com.lumiyaviewer.lumiya.orm;

import android.database.Cursor;
import android.database.sqlite.SQLiteCursor;
import android.database.sqlite.SQLiteCursorDriver;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQuery;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DBHandle.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\u000fB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J*\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandle;", "Landroid/database/sqlite/SQLiteDatabase$CursorFactory;", "sqliteDB", "Landroid/database/sqlite/SQLiteDatabase;", "(Landroid/database/sqlite/SQLiteDatabase;)V", "getDB", "newCursor", "Landroid/database/Cursor;", "db", "driver", "Landroid/database/sqlite/SQLiteCursorDriver;", "editTable", "", "query", "Landroid/database/sqlite/SQLiteQuery;", "DBHandleCursor", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DBHandle implements SQLiteDatabase.CursorFactory {
    private final SQLiteDatabase sqliteDB;

    public DBHandle(SQLiteDatabase sqliteDB) {
        Intrinsics.checkNotNullParameter(sqliteDB, "sqliteDB");
        this.sqliteDB = sqliteDB;
    }

    /* JADX INFO: compiled from: DBHandle.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0082\u0004\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandle$DBHandleCursor;", "Landroid/database/sqlite/SQLiteCursor;", "db", "Landroid/database/sqlite/SQLiteDatabase;", "driver", "Landroid/database/sqlite/SQLiteCursorDriver;", "editTable", "", "query", "Landroid/database/sqlite/SQLiteQuery;", "(Lcom/lumiyaviewer/lumiya/orm/DBHandle;Landroid/database/sqlite/SQLiteDatabase;Landroid/database/sqlite/SQLiteCursorDriver;Ljava/lang/String;Landroid/database/sqlite/SQLiteQuery;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class DBHandleCursor extends SQLiteCursor {
        final /* synthetic */ DBHandle this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DBHandleCursor(DBHandle this$0, SQLiteDatabase db, SQLiteCursorDriver driver, String editTable, SQLiteQuery query) {
            super(db, driver, editTable, query);
            Intrinsics.checkNotNullParameter(db, "db");
            Intrinsics.checkNotNullParameter(driver, "driver");
            Intrinsics.checkNotNullParameter(query, "query");
            this.this$0 = this$0;
        }
    }

    /* JADX INFO: renamed from: getDB, reason: from getter */
    public final SQLiteDatabase getSqliteDB() {
        return this.sqliteDB;
    }

    @Override // android.database.sqlite.SQLiteDatabase.CursorFactory
    public Cursor newCursor(SQLiteDatabase db, SQLiteCursorDriver driver, String editTable, SQLiteQuery query) {
        Intrinsics.checkNotNullParameter(db, "db");
        Intrinsics.checkNotNullParameter(driver, "driver");
        Intrinsics.checkNotNullParameter(query, "query");
        return new DBHandleCursor(this, db, driver, editTable, query);
    }
}
