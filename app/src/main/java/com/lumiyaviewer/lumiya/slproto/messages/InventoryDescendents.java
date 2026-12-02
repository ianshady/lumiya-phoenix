package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryDescendents.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0014\u0015\u0016B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents$AgentData;", "FolderData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents$FolderData;", "ItemData_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents$ItemData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "FolderData", "ItemData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryDescendents extends SLMessage {
    public AgentData AgentData_Field;
    public final ArrayList<FolderData> FolderData_Fields = new ArrayList<>();
    public final ArrayList<ItemData> ItemData_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: InventoryDescendents.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "Descendents", "", "FolderID", "OwnerID", "Version", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public int Descendents;
        public UUID FolderID;
        public UUID OwnerID;
        public int Version;
    }

    /* JADX INFO: compiled from: InventoryDescendents.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents$FolderData;", "", "()V", "FolderID", "Ljava/util/UUID;", "Name", "", "ParentID", "Type", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class FolderData {
        public UUID FolderID;
        public byte[] Name;
        public UUID ParentID;
        public int Type;
    }

    /* JADX INFO: compiled from: InventoryDescendents.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\n\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/InventoryDescendents$ItemData;", "", "()V", "AssetID", "Ljava/util/UUID;", "BaseMask", "", "CRC", "CreationDate", "CreatorID", "Description", "", "EveryoneMask", "Flags", "FolderID", "GroupID", "GroupMask", "GroupOwned", "", "InvType", "ItemID", "Name", "NextOwnerMask", "OwnerID", "OwnerMask", "SalePrice", "SaleType", "Type", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ItemData {
        public UUID AssetID;
        public int BaseMask;
        public int CRC;
        public int CreationDate;
        public UUID CreatorID;
        public byte[] Description;
        public int EveryoneMask;
        public int Flags;
        public UUID FolderID;
        public UUID GroupID;
        public int GroupMask;
        public boolean GroupOwned;
        public int InvType;
        public UUID ItemID;
        public byte[] Name;
        public int NextOwnerMask;
        public UUID OwnerID;
        public int OwnerMask;
        public int SalePrice;
        public int SaleType;
        public int Type;
    }

    public InventoryDescendents() {
        this.AgentData_Field = new AgentData();
        setZeroCoded(true);
        this.AgentData_Field = new AgentData();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i2 = 61;
        Iterator<FolderData> it = this.FolderData_Fields.iterator();
        while (it.hasNext()) {
            byte[] bArr = it.next().Name;
            Intrinsics.checkNotNull(bArr);
            i2 += bArr.length + 34;
        }
        int i = i2;
        int i3 = i + 1;
        for (ItemData entry : this.ItemData_Fields) {
            byte[] bArr2 = entry.Description;
            Intrinsics.checkNotNull(bArr2);
            int length = bArr2.length;
            byte[] bArr3 = entry.Name;
            Intrinsics.checkNotNull(bArr3);
            i3 += length + bArr3.length + 129 + 1 + 4 + 4;
        }
        return i3;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleInventoryDescendents(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put(Ascii.SYN);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.FolderID);
        packUUID(byteBuffer, this.AgentData_Field.OwnerID);
        packInt(byteBuffer, this.AgentData_Field.Version);
        packInt(byteBuffer, this.AgentData_Field.Descendents);
        byteBuffer.put((byte) this.FolderData_Fields.size());
        for (FolderData folderData : this.FolderData_Fields) {
            packUUID(byteBuffer, folderData.FolderID);
            packUUID(byteBuffer, folderData.ParentID);
            packByte(byteBuffer, (byte) folderData.Type);
            packVariable(byteBuffer, folderData.Name, 1);
        }
        byteBuffer.put((byte) this.ItemData_Fields.size());
        for (ItemData itemData : this.ItemData_Fields) {
            packUUID(byteBuffer, itemData.ItemID);
            packUUID(byteBuffer, itemData.FolderID);
            packUUID(byteBuffer, itemData.CreatorID);
            packUUID(byteBuffer, itemData.OwnerID);
            packUUID(byteBuffer, itemData.GroupID);
            packInt(byteBuffer, itemData.BaseMask);
            packInt(byteBuffer, itemData.OwnerMask);
            packInt(byteBuffer, itemData.GroupMask);
            packInt(byteBuffer, itemData.EveryoneMask);
            packInt(byteBuffer, itemData.NextOwnerMask);
            packBoolean(byteBuffer, itemData.GroupOwned);
            packUUID(byteBuffer, itemData.AssetID);
            packByte(byteBuffer, (byte) itemData.Type);
            packByte(byteBuffer, (byte) itemData.InvType);
            packInt(byteBuffer, itemData.Flags);
            packByte(byteBuffer, (byte) itemData.SaleType);
            packInt(byteBuffer, itemData.SalePrice);
            packVariable(byteBuffer, itemData.Name, 1);
            packVariable(byteBuffer, itemData.Description, 1);
            packInt(byteBuffer, itemData.CreationDate);
            packInt(byteBuffer, itemData.CRC);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.FolderID = unpackUUID(byteBuffer);
        this.AgentData_Field.OwnerID = unpackUUID(byteBuffer);
        this.AgentData_Field.Version = unpackInt(byteBuffer);
        this.AgentData_Field.Descendents = unpackInt(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            FolderData folderData = new FolderData();
            folderData.FolderID = unpackUUID(byteBuffer);
            folderData.ParentID = unpackUUID(byteBuffer);
            folderData.Type = unpackByte(byteBuffer);
            folderData.Name = unpackVariable(byteBuffer, 1);
            this.FolderData_Fields.add(folderData);
        }
        int i3 = byteBuffer.get() & 255;
        for (int i4 = 0; i4 < i3; i4++) {
            ItemData itemData = new ItemData();
            itemData.ItemID = unpackUUID(byteBuffer);
            itemData.FolderID = unpackUUID(byteBuffer);
            itemData.CreatorID = unpackUUID(byteBuffer);
            itemData.OwnerID = unpackUUID(byteBuffer);
            itemData.GroupID = unpackUUID(byteBuffer);
            itemData.BaseMask = unpackInt(byteBuffer);
            itemData.OwnerMask = unpackInt(byteBuffer);
            itemData.GroupMask = unpackInt(byteBuffer);
            itemData.EveryoneMask = unpackInt(byteBuffer);
            itemData.NextOwnerMask = unpackInt(byteBuffer);
            itemData.GroupOwned = unpackBoolean(byteBuffer);
            itemData.AssetID = unpackUUID(byteBuffer);
            itemData.Type = unpackByte(byteBuffer);
            itemData.InvType = unpackByte(byteBuffer);
            itemData.Flags = unpackInt(byteBuffer);
            itemData.SaleType = unpackByte(byteBuffer) & 255;
            itemData.SalePrice = unpackInt(byteBuffer);
            itemData.Name = unpackVariable(byteBuffer, 1);
            itemData.Description = unpackVariable(byteBuffer, 1);
            itemData.CreationDate = unpackInt(byteBuffer);
            itemData.CRC = unpackInt(byteBuffer);
            this.ItemData_Fields.add(itemData);
        }
    }
}
