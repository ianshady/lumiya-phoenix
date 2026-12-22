package com.lumiyaviewer.lumiya.orm;

import android.database.Cursor;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import java.util.AbstractList;
import java.util.concurrent.ExecutionException;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryEntryList.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u00002\n\u0012\u0006\u0012\u0004\u0018\u00010\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0003B%\b\u0010\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0002\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u0014\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u00020\u000bH\u0002J\u0006\u0010\u0016\u001a\u00020\u0017J\u0013\u0010\u0018\u001a\u0004\u0018\u00010\u00022\u0006\u0010\u0019\u001a\u00020\fH\u0096\u0002J\b\u0010\u001a\u001a\u0004\u0018\u00010\u0002R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u0002X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u00020\fX\u0096\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "Ljava/util/AbstractList;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "()V", "title", "", "folder", "cursor", "Landroid/database/Cursor;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;Landroid/database/Cursor;)V", "entryCache", "Lcom/google/common/cache/LoadingCache;", "", "folderField", "lock", "", "size", "getSize", "()I", "getTitle", "()Ljava/lang/String;", "buildCache", "close", "", "get", "index", "getFolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class InventoryEntryList extends AbstractList<SLInventoryEntry> {
    private final Cursor cursor;
    private final LoadingCache<Integer, SLInventoryEntry> entryCache;
    private final SLInventoryEntry folderField;
    private final Object lock;
    private final int size;
    private final String title;

    public /* bridge */ boolean contains(SLInventoryEntry element) {
        return super.contains((Object) element);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ boolean contains(Object element) {
        if (element == null ? true : element instanceof SLInventoryEntry) {
            return contains((SLInventoryEntry) element);
        }
        return false;
    }

    public /* bridge */ int indexOf(SLInventoryEntry element) {
        return super.indexOf((Object) element);
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ int indexOf(Object element) {
        if (element == null ? true : element instanceof SLInventoryEntry) {
            return indexOf((SLInventoryEntry) element);
        }
        return -1;
    }

    public /* bridge */ int lastIndexOf(SLInventoryEntry element) {
        return super.lastIndexOf((Object) element);
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ int lastIndexOf(Object element) {
        if (element == null ? true : element instanceof SLInventoryEntry) {
            return lastIndexOf((SLInventoryEntry) element);
        }
        return -1;
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ SLInventoryEntry remove(int index) {
        return removeAt(index);
    }

    public /* bridge */ boolean remove(SLInventoryEntry element) {
        return super.remove((Object) element);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ boolean remove(Object element) {
        if (element == null ? true : element instanceof SLInventoryEntry) {
            return remove((SLInventoryEntry) element);
        }
        return false;
    }

    public /* bridge */ SLInventoryEntry removeAt(int p0) {
        return (SLInventoryEntry) super.remove(p0);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ int size() {
        return getSize();
    }

    public int getSize() {
        /* BUILD 9.96: a closed cursor reports size 0
         * (was: cached size, so adapters kept binding
         * recycled rows from get()==null). */
        Cursor cursor = this.cursor;
        if (cursor != null && cursor.isClosed()) {
            return 0;
        }
        return this.size;
    }

    public final String getTitle() {
        return this.title;
    }

    public InventoryEntryList() {
        this.lock = new Object();
        this.entryCache = buildCache();
        this.title = null;
        this.cursor = null;
        this.folderField = null;
        this.size = 0;
    }

    public InventoryEntryList(String title, SLInventoryEntry folder, Cursor cursor) {
        this.lock = new Object();
        this.entryCache = buildCache();
        this.title = title;
        this.folderField = folder;
        this.cursor = cursor;
        this.size = cursor != null ? cursor.getCount() : 0;
    }

    private final LoadingCache<Integer, SLInventoryEntry> buildCache() {
        LoadingCache loadingCacheBuild = CacheBuilder.newBuilder().maximumSize(1000L).weakValues().build(new CacheLoader<Integer, SLInventoryEntry>() { // from class: com.lumiyaviewer.lumiya.orm.InventoryEntryList.buildCache.1
            @Override // com.google.common.cache.CacheLoader
            public /* bridge */ /* synthetic */ SLInventoryEntry load(Integer num) {
                return load(num.intValue());
            }

            public SLInventoryEntry load(int num) {
                Cursor c = InventoryEntryList.this.cursor;
                SLInventoryEntry sLInventoryEntry = null;
                if (c == null) {
                    sLInventoryEntry = null;
                } else if (!c.isClosed()) {
                    synchronized (InventoryEntryList.this.lock) {
                        try {
                            c.moveToPosition(num);
                            sLInventoryEntry = new SLInventoryEntry(c);
                        } catch (Exception e) {
                            Debug.Warning(e);
                            sLInventoryEntry = null;
                        }
                        Unit unit = Unit.INSTANCE;
                    }
                }
                return sLInventoryEntry == null ? new SLInventoryEntry() : sLInventoryEntry;
            }
        });
        Intrinsics.checkNotNullExpressionValue(loadingCacheBuild, "build(...)");
        return loadingCacheBuild;
    }

    /* JADX INFO: renamed from: getFolder, reason: from getter */
    public final SLInventoryEntry getFolderField() {
        return this.folderField;
    }

    public final void close() {
        synchronized (this.lock) {
            if (this.cursor != null && !this.cursor.isClosed()) {
                this.cursor.close();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // java.util.AbstractList, java.util.List
    public SLInventoryEntry get(int index) {
        if (this.cursor != null && !this.cursor.isClosed()) {
            try {
                return this.entryCache.get(Integer.valueOf(index));
            } catch (ExecutionException e) {
                Debug.Warning(e);
                return null;
            }
        }
        Debug.Printf("InventoryEntryList: returning null for %d because cursor is %s", Integer.valueOf(index), this.cursor == null ? "null" : "closed");
        return null;
    }
}
