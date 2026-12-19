package com.lumiyaviewer.lumiya.orm;

import kotlin.collections.KtCollectionsDefaults;


import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryDB.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\t\n\u0002\u0010\"\n\u0002\b\u0005\u0018\u0000 \"2\u00020\u0001:\u0001\"B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0006J\u000e\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010\n\u001a\u00020\u0006J\u0010\u0010\u000b\u001a\u0004\u0018\u00010\t2\u0006\u0010\f\u001a\u00020\rJ\u000e\u0010\u000e\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\rJ\u0018\u0010\u000f\u001a\u0004\u0018\u00010\t2\u0006\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012J\u0018\u0010\u000f\u001a\u0004\u0018\u00010\t2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0011\u001a\u00020\u0012J\u0006\u0010\u0015\u001a\u00020\u0003J\u0016\u0010\u0016\u001a\u00020\u00142\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0011\u001a\u00020\u0012J\u0018\u0010\u0017\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0011\u001a\u00020\u0012J\u000e\u0010\u0018\u001a\u00020\t2\u0006\u0010\u0019\u001a\u00020\u0014J\u0012\u0010\u001a\u001a\u0004\u0018\u00010\t2\b\u0010\u001b\u001a\u0004\u0018\u00010\tJ\u001c\u0010\u001c\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u00142\f\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\r0\u001eJ\u000e\u0010\u001f\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010 \u001a\u00020\u0006J\u0006\u0010!\u001a\u00020\u0006R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "", "db", "Landroid/database/sqlite/SQLiteDatabase;", "(Landroid/database/sqlite/SQLiteDatabase;)V", "beginTransaction", "", "deleteEntry", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "endTransaction", "findEntry", "uuid", "Ljava/util/UUID;", "findEntryOrCreate", "findSpecialFolder", "parentUUID", "typeDefault", "", "parentId", "", "getDatabase", "getSpecialFolderId", "getSpecialFolderUUID", "loadEntry", "id", "resolveLink", "entry", "retainChildren", "retainSet", "", "saveEntry", "setTransactionSuccessful", "yieldIfContendedSafely", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class InventoryDB {
    public static final int BATCH_CHUNK_SIZE = 500;
    public static final int MAX_UPDATES_PER_TRANSACTION = 16;
    private final SQLiteDatabase db;

    public InventoryDB(SQLiteDatabase db) {
        Intrinsics.checkNotNullParameter(db, "db");
        this.db = db;
    }

    public final void beginTransaction() {
        this.db.beginTransactionNonExclusive();
    }

    public final void deleteEntry(SLInventoryEntry inventoryEntry) throws DBObject.DatabaseBindingException {
        Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
        inventoryEntry.delete(this.db);
    }

    /* BUILD 9.75: inventory cache clear. Entries is a
       pure server cache; DBVersion is kept so the schema
       stays valid and root refetches on next sign-in.
       Call only on the inventory DB executor. */
    public final int clearAllEntries() {
        return this.db.delete("Entries", null, null);
    }

    public final void endTransaction() {
        this.db.endTransaction();
    }

    public final SLInventoryEntry findEntry(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        return SLInventoryEntry.INSTANCE.find(this.db, uuid);
    }

    public final SLInventoryEntry findEntryOrCreate(UUID uuid) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        SLInventoryEntry found = findEntry(uuid);
        if (found != null) {
            return found;
        }
        SLInventoryEntry entry = new SLInventoryEntry();
        entry.uuid = uuid;
        return entry;
    }

    public final SLInventoryEntry findSpecialFolder(long parentId, int typeDefault) {
        Cursor query = SLInventoryEntry.INSTANCE.query(this.db, "isFolder AND typeDefault = ? AND parent_id = ?", new String[]{String.valueOf(typeDefault), String.valueOf(parentId)}, (String) null);
        Intrinsics.checkNotNull(query);
        SLInventoryEntry entry = query.moveToNext() ? new SLInventoryEntry(query) : null;
        query.close();
        return entry;
    }

    public final SLInventoryEntry findSpecialFolder(UUID parentUUID, int typeDefault) {
        Intrinsics.checkNotNullParameter(parentUUID, "parentUUID");
        Cursor query = SLInventoryEntry.INSTANCE.query(this.db, "isFolder AND typeDefault = ? AND parentUUID_high = ? AND parentUUID_low = ?", new String[]{String.valueOf(typeDefault), String.valueOf(parentUUID.getMostSignificantBits()), String.valueOf(parentUUID.getLeastSignificantBits())}, (String) null);
        Intrinsics.checkNotNull(query);
        SLInventoryEntry entry = query.moveToNext() ? new SLInventoryEntry(query) : null;
        query.close();
        return entry;
    }

    /* JADX INFO: renamed from: getDatabase, reason: from getter */
    public final SQLiteDatabase getDb() {
        return this.db;
    }

    public final long getSpecialFolderId(long parentId, int typeDefault) {
        SLInventoryEntry sLInventoryEntryFindSpecialFolder = findSpecialFolder(parentId, typeDefault);
        if (sLInventoryEntryFindSpecialFolder != null) {
            return sLInventoryEntryFindSpecialFolder.get_id();
        }
        return 0L;
    }

    public final UUID getSpecialFolderUUID(long parentId, int typeDefault) {
        SLInventoryEntry sLInventoryEntryFindSpecialFolder = findSpecialFolder(parentId, typeDefault);
        if (sLInventoryEntryFindSpecialFolder != null) {
            return sLInventoryEntryFindSpecialFolder.uuid;
        }
        return null;
    }

    public final SLInventoryEntry loadEntry(long id) throws DBObject.DatabaseBindingException {
        return new SLInventoryEntry(this.db, id);
    }

    public final SLInventoryEntry resolveLink(SLInventoryEntry entry) {
        if (entry == null || !entry.isLink()) {
            return entry;
        }
        UUID it = entry.assetUUID;
        if (it != null) {
            return findEntry(it);
        }
        return null;
    }

    public final void retainChildren(long parentId, Set<UUID> retainSet) throws Throwable {
        Cursor query = null;
        ArrayList toDelete = null;
        Intrinsics.checkNotNullParameter(retainSet, "retainSet");
        Throwable thShared = null;
        Exception eShared = null;
        try {
            Cursor query2 = this.db.query(InventoryEntryDBObject.tableName, new String[]{"_id", "uuid_low", "uuid_high"}, "parent_id = ?", new String[]{String.valueOf(parentId)}, null, null, null);
            Debug.Log("retainChildren: parentId = " + parentId + ", count = " + query2.getCount());
            ArrayList toDelete2 = new ArrayList();
            while (query2.moveToNext()) {
                if (!retainSet.contains(new UUID(query2.getLong(2), query2.getLong(1)))) {
                    toDelete2.add(Long.valueOf(query2.getLong(0)));
                }
            }
            query2.close();
            int attempt = 0;
            int deleteCount = 0;
            for (int i = 2; attempt < i; i = 2) {
                try {
                    beginTransaction();
                    try {
                        try {
                            int i2 = 0;
                            int progressionLastElement = ProgressionUtilKt.getProgressionLastElement(0, toDelete2.size() - 1, 500);
                            if (0 <= progressionLastElement) {
                                while (true) {
                                    Iterable chunk = toDelete2.subList(i2, Math.min(i2 + 500, toDelete2.size()));
                                    Intrinsics.checkNotNullExpressionValue(chunk, "subList(...)");
                                    String placeholders = KtCollectionsDefaults.joinToString$default(chunk, ",", null, null, 0, null, new Function1<Long, CharSequence>() { // from class: com.lumiyaviewer.lumiya.orm.InventoryDB$retainChildren$placeholders$1
                                        @Override // kotlin.jvm.functions.Function1
                                        public final CharSequence invoke(Long it) {
                                            Intrinsics.checkNotNullParameter(it, "it");
                                            return "?";
                                        }
                                    }, 30, null);
                                    Iterable $this$map$iv = chunk;
                                    Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                                    for (Object item$iv$iv : $this$map$iv) {
                                        try {
                                            Long it = (Long) item$iv$iv;
                                            Cursor query3 = query2;
                                            try {
                                                destination$iv$iv.add(String.valueOf(it.longValue()));
                                                query2 = query3;
                                            } catch (Throwable th) {
                                                th = th;
                                                endTransaction();
                                                throw th;
                                            }
                                        } catch (Throwable th2) {
                                            thShared = th2;
                                        }
                                    }
                                    Cursor query4 = query2;
                                    try {
                                        Collection $this$toTypedArray$iv = (List) destination$iv$iv;
                                        String[] whereArgs = (String[]) $this$toTypedArray$iv.toArray(new String[0]);
                                        ArrayList toDelete3 = toDelete2;
                                        try {
                                            deleteCount += this.db.delete(InventoryEntryDBObject.tableName, "_id IN (" + placeholders + ')', whereArgs);
                                            this.db.yieldIfContendedSafely();
                                            if (i2 == progressionLastElement) {
                                                break;
                                            }
                                            i2 += 500;
                                            toDelete2 = toDelete3;
                                            query2 = query4;
                                        } catch (Throwable th3) {
                                            thShared = th3;
                                            endTransaction();
                                            throw thShared;
                                        }
                                    } catch (Throwable th4) {
                                        thShared = th4;
                                        endTransaction();
                                        throw thShared;
                                    }
                                }
                            }
                            setTransactionSuccessful();
                            endTransaction();
                            break;
                        } catch (Throwable th5) {
                            thShared = th5;
                        }
                    } catch (SQLiteException e) {
                        e = e;
                        Debug.Warning(e);
                        attempt++;
                        toDelete2 = toDelete;
                        query2 = query;
                    }
                } catch (SQLiteException e2) {
                    eShared = e2;
                    query = query2;
                    toDelete = toDelete2;
                }
            }
            Debug.Log("retainChildren: parentId = " + parentId + ", deleteCount = " + deleteCount);
        } catch (SQLiteException e3) {
            Debug.Warning(e3);
        }
    }

    public final void saveEntry(SLInventoryEntry inventoryEntry) throws DBObject.DatabaseBindingException {
        Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
        inventoryEntry.save(this.db);
    }

    public final void setTransactionSuccessful() {
        this.db.setTransactionSuccessful();
    }

    public final void yieldIfContendedSafely() {
        this.db.yieldIfContendedSafely();
    }
}
