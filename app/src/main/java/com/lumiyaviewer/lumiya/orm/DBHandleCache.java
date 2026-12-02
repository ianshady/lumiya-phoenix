package com.lumiyaviewer.lumiya.orm;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import com.lumiyaviewer.lumiya.Debug;
import java.lang.ref.PhantomReference;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.util.HashMap;
import java.util.IdentityHashMap;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;

/* JADX INFO: compiled from: DBHandleCache.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\u0018\u0000 \u00162\u00020\u0001:\u0004\u0016\u0017\u0018\u0019B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\u000e\u001a\u00020\u000fJ\u0016\u0010\u0010\u001a\u00020\u000b2\u0006\u0010\u0011\u001a\u00020\u00052\u0006\u0010\u0012\u001a\u00020\u0013J\u0006\u0010\u0014\u001a\u00020\u0015R*\u0010\u0003\u001a\u001e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004j\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0006`\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\b\u001a\u0014\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\n\u0012\u0004\u0012\u00020\u00060\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\rX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandleCache;", "", "()V", "fileMap", "Ljava/util/HashMap;", "", "Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$DBOpenRef;", "Lkotlin/collections/HashMap;", "refMap", "Ljava/util/IdentityHashMap;", "Ljava/lang/ref/PhantomReference;", "Lcom/lumiyaviewer/lumiya/orm/DBHandle;", "refQueue", "Ljava/lang/ref/ReferenceQueue;", "Cleanup", "", "OpenDB", "str", "dbOpenHelper", "Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$DBOpenHelper;", "hasOpenHandles", "", "Companion", "DBOpenHelper", "DBOpenRef", "InstanceHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DBHandleCache {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final HashMap<String, DBOpenRef> fileMap;
    private final IdentityHashMap<PhantomReference<DBHandle>, DBOpenRef> refMap;
    private final ReferenceQueue<DBHandle> refQueue;

    /* JADX INFO: compiled from: DBHandleCache.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$DBOpenHelper;", "", "openOrCreateDatabase", "Landroid/database/sqlite/SQLiteDatabase;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface DBOpenHelper {
        SQLiteDatabase openOrCreateDatabase(String str) throws SQLiteException;
    }

    public /* synthetic */ DBHandleCache(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final DBHandleCache getInstance() {
        return INSTANCE.getInstance();
    }

    private DBHandleCache() {
        this.refQueue = new ReferenceQueue<>();
        this.refMap = new IdentityHashMap<>();
        this.fileMap = new HashMap<>();
        Debug.Printf("DBHandleCache: Initialized.", new Object[0]);
    }

    /* JADX INFO: compiled from: DBHandleCache.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u000b\u001a\u00020\fJ\u0006\u0010\r\u001a\u00020\u0005J\u0006\u0010\u000e\u001a\u00020\nR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$DBOpenRef;", "", "fileName", "", "sqliteDB", "Landroid/database/sqlite/SQLiteDatabase;", "(Ljava/lang/String;Landroid/database/sqlite/SQLiteDatabase;)V", "getFileName", "()Ljava/lang/String;", "handleCount", "", "acquireReference", "", "getDB", "releaseReference", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class DBOpenRef {
        private final String fileName;
        private int handleCount;
        private final SQLiteDatabase sqliteDB;

        public DBOpenRef(String fileName, SQLiteDatabase sqliteDB) {
            Intrinsics.checkNotNullParameter(fileName, "fileName");
            Intrinsics.checkNotNullParameter(sqliteDB, "sqliteDB");
            this.fileName = fileName;
            this.sqliteDB = sqliteDB;
        }

        public final String getFileName() {
            return this.fileName;
        }

        public final void acquireReference() {
            this.handleCount++;
        }

        /* JADX INFO: renamed from: getDB, reason: from getter */
        public final SQLiteDatabase getSqliteDB() {
            return this.sqliteDB;
        }

        public final int releaseReference() {
            this.handleCount--;
            return this.handleCount;
        }
    }

    /* JADX INFO: compiled from: DBHandleCache.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/orm/DBHandleCache;", "getInstance", "()Lcom/lumiyaviewer/lumiya/orm/DBHandleCache;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        private static final DBHandleCache Instance = new DBHandleCache(null);

        private InstanceHolder() {
        }

        public final DBHandleCache getInstance() {
            return Instance;
        }
    }

    public final synchronized void Cleanup() {
        while (true) {
            Reference<? extends DBHandle> referencePoll = this.refQueue.poll();
            if (referencePoll != null) {
                DBOpenRef ref = (DBOpenRef) TypeIntrinsics.asMutableMap(this.refMap).remove(referencePoll);
                if (ref != null && ref.releaseReference() <= 0) {
                    String fileName = ref.getFileName();
                    Debug.Printf("DBHandle: Closing db '%s'", fileName);
                    try {
                        SQLiteDatabase db = ref.getSqliteDB();
                        if (db.isOpen()) {
                            db.close();
                        }
                    } catch (SQLiteException e) {
                        Debug.Warning(e);
                    }
                    this.fileMap.remove(fileName);
                }
            }
        }
    }

    public final synchronized DBHandle OpenDB(String str, DBOpenHelper dbOpenHelper) throws SQLiteException {
        DBHandle dbHandle;
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(dbOpenHelper, "dbOpenHelper");
        DBOpenRef dbOpenRef = this.fileMap.get(str);
        if (dbOpenRef == null) {
            Debug.Printf("DBHandle: Opening db '%s'", str);
            dbOpenRef = new DBOpenRef(str, dbOpenHelper.openOrCreateDatabase(str));
            this.fileMap.put(str, dbOpenRef);
        }
        dbHandle = new DBHandle(dbOpenRef.getSqliteDB());
        dbOpenRef.acquireReference();
        this.refMap.put(new PhantomReference<>(dbHandle, this.refQueue), dbOpenRef);
        return dbHandle;
    }

    public final synchronized boolean hasOpenHandles() {
        return (this.fileMap.isEmpty() && this.refMap.isEmpty()) ? false : true;
    }

    /* JADX INFO: compiled from: DBHandleCache.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/DBHandleCache$Companion;", "", "()V", "getInstance", "Lcom/lumiyaviewer/lumiya/orm/DBHandleCache;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final DBHandleCache getInstance() {
            return InstanceHolder.INSTANCE.getInstance();
        }
    }
}
