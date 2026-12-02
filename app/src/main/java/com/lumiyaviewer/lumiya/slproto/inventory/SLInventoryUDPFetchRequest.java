package com.lumiyaviewer.lumiya.slproto.inventory;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.orm.DBObject;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.messages.FetchInventoryDescendents;
import com.lumiyaviewer.lumiya.slproto.messages.InventoryDescendents;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLInventoryUDPFetchRequest.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eJ\b\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\u0010H\u0016R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryUDPFetchRequest;", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryFetchRequest;", "sLInventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventory;Ljava/util/UUID;)V", "existingChildren", "", "receivedCount", "", "HandleInventoryDescendents", "", "inventoryDescendents", "Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents;", "cancel", "", "start", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLInventoryUDPFetchRequest extends SLInventoryFetchRequest {
    private final Set<UUID> existingChildren;
    private int receivedCount;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLInventoryUDPFetchRequest(SLInventory sLInventory, UUID uuid) throws SLInventory.NoInventoryItemException {
        super(sLInventory, uuid);
        Intrinsics.checkNotNullParameter(sLInventory, "sLInventory");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        this.existingChildren = new HashSet();
    }

    /* JADX WARN: Code duplicated, block: B:19:0x00f5 A[Catch: DatabaseBindingException -> 0x0108, all -> 0x0233, TryCatch #0 {all -> 0x0233, blocks: (B:3:0x0056, B:5:0x0062, B:6:0x0077, B:7:0x007d, B:9:0x0087, B:11:0x009b, B:13:0x00a8, B:17:0x00b6, B:19:0x00f5, B:20:0x00fd, B:23:0x0109, B:24:0x010f, B:25:0x0116, B:26:0x011c, B:28:0x0122, B:30:0x0135, B:51:0x0224, B:34:0x0143, B:36:0x0174, B:42:0x019e, B:44:0x01fc, B:45:0x0204, B:47:0x0212, B:37:0x0183, B:39:0x0192, B:41:0x0198, B:50:0x021e, B:52:0x022b, B:57:0x0236), top: B:65:0x0056, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:36:0x0174 A[Catch: DatabaseBindingException -> 0x021d, all -> 0x0233, TryCatch #0 {all -> 0x0233, blocks: (B:3:0x0056, B:5:0x0062, B:6:0x0077, B:7:0x007d, B:9:0x0087, B:11:0x009b, B:13:0x00a8, B:17:0x00b6, B:19:0x00f5, B:20:0x00fd, B:23:0x0109, B:24:0x010f, B:25:0x0116, B:26:0x011c, B:28:0x0122, B:30:0x0135, B:51:0x0224, B:34:0x0143, B:36:0x0174, B:42:0x019e, B:44:0x01fc, B:45:0x0204, B:47:0x0212, B:37:0x0183, B:39:0x0192, B:41:0x0198, B:50:0x021e, B:52:0x022b, B:57:0x0236), top: B:65:0x0056, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:37:0x0183 A[Catch: DatabaseBindingException -> 0x021d, all -> 0x0233, TryCatch #0 {all -> 0x0233, blocks: (B:3:0x0056, B:5:0x0062, B:6:0x0077, B:7:0x007d, B:9:0x0087, B:11:0x009b, B:13:0x00a8, B:17:0x00b6, B:19:0x00f5, B:20:0x00fd, B:23:0x0109, B:24:0x010f, B:25:0x0116, B:26:0x011c, B:28:0x0122, B:30:0x0135, B:51:0x0224, B:34:0x0143, B:36:0x0174, B:42:0x019e, B:44:0x01fc, B:45:0x0204, B:47:0x0212, B:37:0x0183, B:39:0x0192, B:41:0x0198, B:50:0x021e, B:52:0x022b, B:57:0x0236), top: B:65:0x0056, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x0192 A[Catch: DatabaseBindingException -> 0x021d, all -> 0x0233, TryCatch #0 {all -> 0x0233, blocks: (B:3:0x0056, B:5:0x0062, B:6:0x0077, B:7:0x007d, B:9:0x0087, B:11:0x009b, B:13:0x00a8, B:17:0x00b6, B:19:0x00f5, B:20:0x00fd, B:23:0x0109, B:24:0x010f, B:25:0x0116, B:26:0x011c, B:28:0x0122, B:30:0x0135, B:51:0x0224, B:34:0x0143, B:36:0x0174, B:42:0x019e, B:44:0x01fc, B:45:0x0204, B:47:0x0212, B:37:0x0183, B:39:0x0192, B:41:0x0198, B:50:0x021e, B:52:0x022b, B:57:0x0236), top: B:65:0x0056, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:40:0x0197  */
    /* JADX WARN: Code duplicated, block: B:44:0x01fc A[Catch: DatabaseBindingException -> 0x021d, all -> 0x0233, TryCatch #0 {all -> 0x0233, blocks: (B:3:0x0056, B:5:0x0062, B:6:0x0077, B:7:0x007d, B:9:0x0087, B:11:0x009b, B:13:0x00a8, B:17:0x00b6, B:19:0x00f5, B:20:0x00fd, B:23:0x0109, B:24:0x010f, B:25:0x0116, B:26:0x011c, B:28:0x0122, B:30:0x0135, B:51:0x0224, B:34:0x0143, B:36:0x0174, B:42:0x019e, B:44:0x01fc, B:45:0x0204, B:47:0x0212, B:37:0x0183, B:39:0x0192, B:41:0x0198, B:50:0x021e, B:52:0x022b, B:57:0x0236), top: B:65:0x0056, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:47:0x0212 A[Catch: DatabaseBindingException -> 0x021d, all -> 0x0233, TRY_LEAVE, TryCatch #0 {all -> 0x0233, blocks: (B:3:0x0056, B:5:0x0062, B:6:0x0077, B:7:0x007d, B:9:0x0087, B:11:0x009b, B:13:0x00a8, B:17:0x00b6, B:19:0x00f5, B:20:0x00fd, B:23:0x0109, B:24:0x010f, B:25:0x0116, B:26:0x011c, B:28:0x0122, B:30:0x0135, B:51:0x0224, B:34:0x0143, B:36:0x0174, B:42:0x019e, B:44:0x01fc, B:45:0x0204, B:47:0x0212, B:37:0x0183, B:39:0x0192, B:41:0x0198, B:50:0x021e, B:52:0x022b, B:57:0x0236), top: B:65:0x0056, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:67:0x00b6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:69:0x0143 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:79:0x0224 A[SYNTHETIC] */
    public final boolean HandleInventoryDescendents(InventoryDescendents inventoryDescendents) throws Throwable {
        SLInventoryEntry entry;
        SLInventoryEntry findEntry;
        long id;
        Intrinsics.checkNotNullParameter(inventoryDescendents, "inventoryDescendents");
        Debug.Log("Inventory: UDP fetch: exp count " + inventoryDescendents.AgentData_Field.Descendents + ", recv count " + this.receivedCount + ",  with this: " + (this.receivedCount + inventoryDescendents.FolderData_Fields.size() + inventoryDescendents.ItemData_Fields.size()));
        int expectedCount = inventoryDescendents.AgentData_Field.Descendents;
        int yieldCounter = 0;
        getDb().beginTransaction();
        try {
            try {
                if (getFolderEntry().version != inventoryDescendents.AgentData_Field.Version) {
                    getFolderEntry().version = inventoryDescendents.AgentData_Field.Version;
                    getDb().saveEntry(getFolderEntry());
                }
                for (InventoryDescendents.FolderData folderData : inventoryDescendents.FolderData_Fields) {
                    if (Intrinsics.areEqual(folderData.ParentID, getFolderEntry().uuid)) {
                        UUID uuid = folderData.FolderID;
                        Intrinsics.checkNotNull(uuid);
                        if (uuid.getLeastSignificantBits() == 0) {
                            UUID uuid2 = folderData.FolderID;
                            Intrinsics.checkNotNull(uuid2);
                            if (uuid2.getMostSignificantBits() != 0) {
                                try {
                                    SLInventoryEntry entry2 = new SLInventoryEntry();
                                    entry2.uuid = folderData.FolderID;
                                    entry2.parent_id = getFolderEntry().get_id();
                                    SLMessage.Companion companion = SLMessage.INSTANCE;
                                    byte[] bArr = folderData.Name;
                                    Intrinsics.checkNotNull(bArr);
                                    entry2.name = companion.stringFromVariableOEM(bArr);
                                    entry2.typeDefault = folderData.Type;
                                    entry2.parentUUID = folderData.ParentID;
                                    entry2.agentUUID = inventoryDescendents.AgentData_Field.AgentID;
                                    entry2.isFolder = true;
                                    entry2.updateOrInsert(getDb().getDb());
                                    yieldCounter++;
                                    if (yieldCounter > 16) {
                                        getDb().yieldIfContendedSafely();
                                        yieldCounter = 0;
                                    }
                                    Set<UUID> set = this.existingChildren;
                                    UUID uuid3 = entry2.uuid;
                                    Intrinsics.checkNotNull(uuid3);
                                    set.add(uuid3);
                                } catch (DBObject.DatabaseBindingException e) {
                                    Debug.Warning(e);
                                }
                            }
                        } else {
                            SLInventoryEntry entry3 = new SLInventoryEntry();
                            entry3.uuid = folderData.FolderID;
                            entry3.parent_id = getFolderEntry().get_id();
                            SLMessage.Companion companion2 = SLMessage.INSTANCE;
                            byte[] bArr2 = folderData.Name;
                            Intrinsics.checkNotNull(bArr2);
                            entry3.name = companion2.stringFromVariableOEM(bArr2);
                            entry3.typeDefault = folderData.Type;
                            entry3.parentUUID = folderData.ParentID;
                            entry3.agentUUID = inventoryDescendents.AgentData_Field.AgentID;
                            entry3.isFolder = true;
                            entry3.updateOrInsert(getDb().getDb());
                            yieldCounter++;
                            if (yieldCounter > 16) {
                                getDb().yieldIfContendedSafely();
                                yieldCounter = 0;
                            }
                            Set<UUID> set2 = this.existingChildren;
                            UUID uuid4 = entry3.uuid;
                            Intrinsics.checkNotNull(uuid4);
                            set2.add(uuid4);
                        }
                    }
                    this.receivedCount++;
                }
                for (InventoryDescendents.ItemData itemData : inventoryDescendents.ItemData_Fields) {
                    UUID uuid5 = itemData.ItemID;
                    Intrinsics.checkNotNull(uuid5);
                    if (uuid5.getLeastSignificantBits() == 0) {
                        UUID uuid6 = itemData.ItemID;
                        Intrinsics.checkNotNull(uuid6);
                        if (uuid6.getMostSignificantBits() != 0) {
                            try {
                                entry = new SLInventoryEntry();
                                entry.uuid = itemData.ItemID;
                                SLMessage.Companion companion3 = SLMessage.INSTANCE;
                                byte[] bArr3 = itemData.Name;
                                Intrinsics.checkNotNull(bArr3);
                                entry.name = companion3.stringFromVariableOEM(bArr3);
                                SLMessage.Companion companion4 = SLMessage.INSTANCE;
                                byte[] bArr4 = itemData.Description;
                                Intrinsics.checkNotNull(bArr4);
                                entry.description = companion4.stringFromVariableUTF(bArr4);
                                if (Intrinsics.areEqual(itemData.FolderID, getFolderEntry().uuid)) {
                                    entry.parent_id = getFolderEntry().get_id();
                                    entry.parentUUID = itemData.FolderID;
                                } else {
                                    InventoryDB db = getDb();
                                    UUID uuid7 = itemData.FolderID;
                                    Intrinsics.checkNotNull(uuid7);
                                    findEntry = db.findEntry(uuid7);
                                    if (findEntry != null) {
                                        id = findEntry.get_id();
                                    } else {
                                        id = 0;
                                    }
                                    entry.parent_id = id;
                                    entry.parentUUID = itemData.FolderID;
                                }
                                entry.agentUUID = inventoryDescendents.AgentData_Field.AgentID;
                                entry.isFolder = false;
                                entry.assetType = itemData.Type;
                                entry.assetUUID = itemData.AssetID;
                                entry.invType = itemData.InvType;
                                entry.flags = itemData.Flags;
                                entry.creationDate = itemData.CreationDate;
                                entry.creatorUUID = itemData.CreatorID;
                                entry.groupUUID = itemData.GroupID;
                                entry.lastOwnerUUID = new UUID(0L, 0L);
                                entry.ownerUUID = itemData.OwnerID;
                                entry.isGroupOwned = itemData.GroupOwned;
                                entry.baseMask = itemData.BaseMask;
                                entry.ownerMask = itemData.OwnerMask;
                                entry.groupMask = itemData.GroupMask;
                                entry.everyoneMask = itemData.EveryoneMask;
                                entry.nextOwnerMask = itemData.NextOwnerMask;
                                entry.salePrice = itemData.SalePrice;
                                entry.saleType = itemData.SaleType;
                                entry.updateOrInsert(getDb().getDb());
                                yieldCounter++;
                                if (yieldCounter > 16) {
                                    getDb().yieldIfContendedSafely();
                                    yieldCounter = 0;
                                }
                                if (entry.parent_id == getFolderEntry().get_id()) {
                                    Set<UUID> set3 = this.existingChildren;
                                    UUID uuid8 = entry.uuid;
                                    Intrinsics.checkNotNull(uuid8);
                                    set3.add(uuid8);
                                }
                            } catch (DBObject.DatabaseBindingException e2) {
                                Debug.Warning(e2);
                            }
                        }
                    } else {
                        entry = new SLInventoryEntry();
                        entry.uuid = itemData.ItemID;
                        SLMessage.Companion companion5 = SLMessage.INSTANCE;
                        byte[] bArr5 = itemData.Name;
                        Intrinsics.checkNotNull(bArr5);
                        entry.name = companion5.stringFromVariableOEM(bArr5);
                        SLMessage.Companion companion6 = SLMessage.INSTANCE;
                        byte[] bArr6 = itemData.Description;
                        Intrinsics.checkNotNull(bArr6);
                        entry.description = companion6.stringFromVariableUTF(bArr6);
                        if (Intrinsics.areEqual(itemData.FolderID, getFolderEntry().uuid)) {
                            entry.parent_id = getFolderEntry().get_id();
                            entry.parentUUID = itemData.FolderID;
                        } else {
                            InventoryDB db2 = getDb();
                            UUID uuid9 = itemData.FolderID;
                            Intrinsics.checkNotNull(uuid9);
                            findEntry = db2.findEntry(uuid9);
                            if (findEntry != null) {
                                id = findEntry.get_id();
                            } else {
                                id = 0;
                            }
                            entry.parent_id = id;
                            entry.parentUUID = itemData.FolderID;
                        }
                        entry.agentUUID = inventoryDescendents.AgentData_Field.AgentID;
                        entry.isFolder = false;
                        entry.assetType = itemData.Type;
                        entry.assetUUID = itemData.AssetID;
                        entry.invType = itemData.InvType;
                        entry.flags = itemData.Flags;
                        entry.creationDate = itemData.CreationDate;
                        entry.creatorUUID = itemData.CreatorID;
                        entry.groupUUID = itemData.GroupID;
                        entry.lastOwnerUUID = new UUID(0L, 0L);
                        entry.ownerUUID = itemData.OwnerID;
                        entry.isGroupOwned = itemData.GroupOwned;
                        entry.baseMask = itemData.BaseMask;
                        entry.ownerMask = itemData.OwnerMask;
                        entry.groupMask = itemData.GroupMask;
                        entry.everyoneMask = itemData.EveryoneMask;
                        entry.nextOwnerMask = itemData.NextOwnerMask;
                        entry.salePrice = itemData.SalePrice;
                        entry.saleType = itemData.SaleType;
                        entry.updateOrInsert(getDb().getDb());
                        yieldCounter++;
                        if (yieldCounter > 16) {
                            getDb().yieldIfContendedSafely();
                            yieldCounter = 0;
                        }
                        if (entry.parent_id == getFolderEntry().get_id()) {
                            Set<UUID> set4 = this.existingChildren;
                            UUID uuid10 = entry.uuid;
                            Intrinsics.checkNotNull(uuid10);
                            set4.add(uuid10);
                        }
                    }
                    this.receivedCount++;
                }
                getDb().setTransactionSuccessful();
            } catch (DBObject.DatabaseBindingException e3) {
                Debug.Warning(e3);
            }
            getDb().endTransaction();
            if (this.receivedCount < expectedCount) {
                return false;
            }
            getDb().retainChildren(getFolderEntry().get_id(), this.existingChildren);
            completeFetch(true, false);
            return true;
        } catch (Throwable th) {
            getDb().endTransaction();
            throw th;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryFetchRequest
    public void cancel() {
    }

    @Override // com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryFetchRequest
    public void start() {
        Debug.Log("Inventory: UDP fetching folder " + getFolderUUID());
        FetchInventoryDescendents fetchInventoryDescendents = new FetchInventoryDescendents();
        fetchInventoryDescendents.AgentData_Field.AgentID = getInventory().getCircuitInfo().agentID;
        fetchInventoryDescendents.AgentData_Field.SessionID = getInventory().getCircuitInfo().sessionID;
        fetchInventoryDescendents.InventoryData_Field.FolderID = getFolderUUID();
        fetchInventoryDescendents.InventoryData_Field.OwnerID = getInventory().getCircuitInfo().agentID;
        fetchInventoryDescendents.InventoryData_Field.FetchFolders = true;
        fetchInventoryDescendents.InventoryData_Field.FetchItems = true;
        fetchInventoryDescendents.setReliable(true);
        getInventory().SendMessage(fetchInventoryDescendents);
    }
}
