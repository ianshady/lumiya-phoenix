package com.lumiyaviewer.lumiya.slproto.inventory;

import com.lumiyaviewer.lumiya.orm.InventoryDB;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLInventoryFetchRequest.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\b&\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u0018\u001a\u00020\u0019H&J\u0018\u0010\u001a\u001a\u00020\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001cH\u0004J\b\u0010\u001e\u001a\u00020\u0019H&R\u0014\u0010\u0007\u001a\u00020\bX\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0014\u0010\u000b\u001a\u00020\fX\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0014\u0010\u000f\u001a\u00020\u0010X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0014\u0010\u0013\u001a\u00020\u0005X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0014\u0010\u0002\u001a\u00020\u0003X\u0084\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryFetchRequest;", "", "inventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;Ljava/util/UUID;)V", "db", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "getDb", "()Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "folderEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "getFolderEntry", "()Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "folderId", "", "getFolderId", "()J", "folderUUID", "getFolderUUID", "()Ljava/util/UUID;", "getInventory", "()Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "cancel", "", "completeFetch", "z", "", "z2", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLInventoryFetchRequest {
    private final InventoryDB db;
    private final SLInventoryEntry folderEntry;
    private final long folderId;
    private final UUID folderUUID;
    private final SLInventory inventory;

    public abstract void cancel();

    public abstract void start();

    protected final InventoryDB getDb() {
        return this.db;
    }

    protected final SLInventoryEntry getFolderEntry() {
        return this.folderEntry;
    }

    protected final long getFolderId() {
        return this.folderId;
    }

    protected final UUID getFolderUUID() {
        return this.folderUUID;
    }

    protected final SLInventory getInventory() {
        return this.inventory;
    }

    public SLInventoryFetchRequest(SLInventory inventory, UUID uuid) throws SLInventory.NoInventoryItemException {
        Intrinsics.checkNotNullParameter(inventory, "inventory");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.inventory = inventory;
        this.db = inventory.getDatabase();
        this.folderUUID = uuid;
        SLInventoryEntry findEntry = this.db.findEntry(uuid);
        if (findEntry == null) {
            throw new SLInventory.NoInventoryItemException(uuid);
        }
        this.folderEntry = findEntry;
        this.folderId = findEntry.get_id();
    }

    protected final void completeFetch(boolean z, boolean z2) {
        this.inventory.onFetchComplete(this, this.folderUUID, this.folderId, z, z2);
    }
}
