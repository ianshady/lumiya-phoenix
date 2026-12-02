package com.lumiyaviewer.lumiya.slproto.inventory;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.DBHandle;
import com.lumiyaviewer.lumiya.orm.DBHandleCache;
import com.lumiyaviewer.lumiya.orm.InventoryEntryDBObject;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLInventoryOpenHelper.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\b\u0016\u0018\u0000 \u000e2\u00020\u0001:\u0002\u000e\u000fB\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0005\u001a\u00020\u0006H\u0002J\u0010\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\fJ\u0010\u0010\r\u001a\u00020\u00062\u0006\u0010\u000b\u001a\u00020\fH\u0016¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryOpenHelper;", "Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$DBOpenHelper;", "()V", "enableWriteAheadLogging", "", "sQLiteDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "initTables", "", "openDB", "Lcom/lumiyaviewer/lumiya/orm/DBHandle;", "str", "", "openOrCreateDatabase", "Companion", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLInventoryOpenHelper implements DBHandleCache.DBOpenHelper {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int DB_VERSION = 21;

    @JvmStatic
    public static final SLInventoryOpenHelper getInstance() {
        return INSTANCE.getInstance();
    }

    /* JADX INFO: compiled from: SLInventoryOpenHelper.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryOpenHelper$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryOpenHelper;", "getInstance", "()Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryOpenHelper;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final SLInventoryOpenHelper Instance = new SLInventoryOpenHelper();

        private InstanceHolder() {
        }

        public final SLInventoryOpenHelper getInstance() {
            return Instance;
        }
    }

    private final void enableWriteAheadLogging(SQLiteDatabase sQLiteDatabase) {
        try {
            Method method = sQLiteDatabase.getClass().getMethod("enableWriteAheadLogging", new Class[0]);
            method.invoke(sQLiteDatabase, new Object[0]);
            Debug.Printf("Write-ahead logging is supported.", new Object[0]);
        } catch (IllegalAccessException e) {
            Debug.Printf("Write-ahead logging not supported.", new Object[0]);
            e.printStackTrace();
        } catch (IllegalArgumentException e2) {
            Debug.Printf("Write-ahead logging not supported.", new Object[0]);
            e2.printStackTrace();
        } catch (NoSuchMethodException e3) {
            Debug.Printf("Write-ahead logging not supported.", new Object[0]);
        } catch (InvocationTargetException e4) {
            Debug.Printf("Write-ahead logging not supported.", new Object[0]);
            e4.printStackTrace();
        }
    }

    private final boolean initTables(SQLiteDatabase sQLiteDatabase) throws SQLiteException {
        boolean z;
        boolean z2;
        sQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS DBVersion (Version INTEGER);");
        Cursor query = sQLiteDatabase.query("DBVersion", new String[]{"Version"}, null, null, null, null, null);
        if (!query.moveToFirst()) {
            z = true;
            z2 = true;
        } else if (query.getInt(0) != 21) {
            z = false;
            z2 = true;
        } else {
            z = false;
            z2 = false;
        }
        query.close();
        if (!z2) {
            Debug.Printf("Database does not need upgrade.", new Object[0]);
            return false;
        }
        Debug.Printf("Database needs upgrade.", new Object[0]);
        try {
            for (String str : InventoryEntryDBObject.INSTANCE.getCreateTableStatements()) {
                Debug.Printf("Inventory init: %s", str);
                sQLiteDatabase.execSQL(str);
            }
            ContentValues contentValues = new ContentValues();
            contentValues.put("Version", (Integer) 21);
            if (z) {
                sQLiteDatabase.insert("DBVersion", null, contentValues);
            } else {
                sQLiteDatabase.update("DBVersion", contentValues, null, null);
            }
            Debug.Printf("Upgraded database to version %d", 21);
            return true;
        } catch (Exception e) {
            SQLiteException sQLiteException = new SQLiteException(e.getMessage());
            sQLiteException.initCause(e);
            throw sQLiteException;
        }
    }

    public final synchronized DBHandle openDB(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        try {
            Debug.Printf("Opening inventory DB '%s'", str);
        } catch (SQLiteException e) {
            Debug.Warning(e);
            return null;
        }
        return DBHandleCache.INSTANCE.getInstance().OpenDB(str, this);
    }

    @Override // com.lumiyaviewer.lumiya.orm.DBHandleCache.DBOpenHelper
    public SQLiteDatabase openOrCreateDatabase(String str) throws SQLiteException {
        Intrinsics.checkNotNullParameter(str, "str");
        SQLiteDatabase openOrCreateDatabase = SQLiteDatabase.openOrCreateDatabase(str, (SQLiteDatabase.CursorFactory) null);
        if (openOrCreateDatabase == null) {
            throw new SQLiteException("DB was null");
        }
        Debug.Printf("DB file '%s' opened", str);
        enableWriteAheadLogging(openOrCreateDatabase);
        if (initTables(openOrCreateDatabase)) {
            Debug.Printf("Reopening DB file '%s'", str);
            openOrCreateDatabase.close();
            SQLiteDatabase openOrCreateDatabase2 = SQLiteDatabase.openOrCreateDatabase(str, (SQLiteDatabase.CursorFactory) null);
            if (openOrCreateDatabase2 == null) {
                throw new SQLiteException("DB was null");
            }
            enableWriteAheadLogging(openOrCreateDatabase2);
            return openOrCreateDatabase2;
        }
        return openOrCreateDatabase;
    }

    /* JADX INFO: compiled from: SLInventoryOpenHelper.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryOpenHelper$Companion;", "", "()V", "DB_VERSION", "", "getInstance", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryOpenHelper;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLInventoryOpenHelper getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }
    }
}
