package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectProperties.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u0010B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0006\u001a\u00020\u0007H\u0016J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0010\u0010\u000f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectProperties;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "ObjectData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectProperties$ObjectData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "ObjectData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectProperties extends SLMessage {
    public final ArrayList<ObjectData> ObjectData_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: ObjectProperties.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0014\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001f\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010!\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectProperties$ObjectData;", "", "()V", "AggregatePermTextures", "", "AggregatePermTexturesOwner", "AggregatePerms", "BaseMask", "Category", "CreationDate", "", "CreatorID", "Ljava/util/UUID;", "Description", "", "EveryoneMask", "FolderID", "FromTaskID", "GroupID", "GroupMask", "InventorySerial", "ItemID", "LastOwnerID", "Name", "NextOwnerMask", "ObjectID", "OwnerID", "OwnerMask", "OwnershipCost", "SalePrice", "SaleType", "SitName", "TextureID", "TouchName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ObjectData {
        public int AggregatePermTextures;
        public int AggregatePermTexturesOwner;
        public int AggregatePerms;
        public int BaseMask;
        public int Category;
        public long CreationDate;
        public UUID CreatorID;
        public byte[] Description;
        public int EveryoneMask;
        public UUID FolderID;
        public UUID FromTaskID;
        public UUID GroupID;
        public int GroupMask;
        public int InventorySerial;
        public UUID ItemID;
        public UUID LastOwnerID;
        public byte[] Name;
        public int NextOwnerMask;
        public UUID ObjectID;
        public UUID OwnerID;
        public int OwnerMask;
        public int OwnershipCost;
        public int SalePrice;
        public int SaleType;
        public byte[] SitName;
        public byte[] TextureID;
        public byte[] TouchName;
    }

    public ObjectProperties() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 3;
        for (ObjectData entry : this.ObjectData_Fields) {
            byte[] bArr = entry.TextureID;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = entry.Name;
            Intrinsics.checkNotNull(bArr2);
            int length2 = length + bArr2.length + 175 + 1;
            byte[] bArr3 = entry.Description;
            Intrinsics.checkNotNull(bArr3);
            int length3 = length2 + bArr3.length + 1;
            byte[] bArr4 = entry.TouchName;
            Intrinsics.checkNotNull(bArr4);
            int length4 = length3 + bArr4.length + 1;
            byte[] bArr5 = entry.SitName;
            Intrinsics.checkNotNull(bArr5);
            i += length4 + bArr5.length + 1;
        }
        return i;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleObjectProperties(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put((byte) -1);
        byteBuffer.put((byte) 9);
        byteBuffer.put((byte) this.ObjectData_Fields.size());
        for (ObjectData objectData : this.ObjectData_Fields) {
            packUUID(byteBuffer, objectData.ObjectID);
            packUUID(byteBuffer, objectData.CreatorID);
            packUUID(byteBuffer, objectData.OwnerID);
            packUUID(byteBuffer, objectData.GroupID);
            packLong(byteBuffer, objectData.CreationDate);
            packInt(byteBuffer, objectData.BaseMask);
            packInt(byteBuffer, objectData.OwnerMask);
            packInt(byteBuffer, objectData.GroupMask);
            packInt(byteBuffer, objectData.EveryoneMask);
            packInt(byteBuffer, objectData.NextOwnerMask);
            packInt(byteBuffer, objectData.OwnershipCost);
            packByte(byteBuffer, (byte) objectData.SaleType);
            packInt(byteBuffer, objectData.SalePrice);
            packByte(byteBuffer, (byte) objectData.AggregatePerms);
            packByte(byteBuffer, (byte) objectData.AggregatePermTextures);
            packByte(byteBuffer, (byte) objectData.AggregatePermTexturesOwner);
            packInt(byteBuffer, objectData.Category);
            packShort(byteBuffer, (short) objectData.InventorySerial);
            packUUID(byteBuffer, objectData.ItemID);
            packUUID(byteBuffer, objectData.FolderID);
            packUUID(byteBuffer, objectData.FromTaskID);
            packUUID(byteBuffer, objectData.LastOwnerID);
            packVariable(byteBuffer, objectData.Name, 1);
            packVariable(byteBuffer, objectData.Description, 1);
            packVariable(byteBuffer, objectData.TouchName, 1);
            packVariable(byteBuffer, objectData.SitName, 1);
            packVariable(byteBuffer, objectData.TextureID, 1);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            ObjectData objectData = new ObjectData();
            objectData.ObjectID = unpackUUID(byteBuffer);
            objectData.CreatorID = unpackUUID(byteBuffer);
            objectData.OwnerID = unpackUUID(byteBuffer);
            objectData.GroupID = unpackUUID(byteBuffer);
            objectData.CreationDate = unpackLong(byteBuffer);
            objectData.BaseMask = unpackInt(byteBuffer);
            objectData.OwnerMask = unpackInt(byteBuffer);
            objectData.GroupMask = unpackInt(byteBuffer);
            objectData.EveryoneMask = unpackInt(byteBuffer);
            objectData.NextOwnerMask = unpackInt(byteBuffer);
            objectData.OwnershipCost = unpackInt(byteBuffer);
            objectData.SaleType = unpackByte(byteBuffer) & 255;
            objectData.SalePrice = unpackInt(byteBuffer);
            objectData.AggregatePerms = unpackByte(byteBuffer) & 255;
            objectData.AggregatePermTextures = unpackByte(byteBuffer) & 255;
            objectData.AggregatePermTexturesOwner = unpackByte(byteBuffer) & 255;
            objectData.Category = unpackInt(byteBuffer);
            objectData.InventorySerial = unpackShort(byteBuffer);
            objectData.ItemID = unpackUUID(byteBuffer);
            objectData.FolderID = unpackUUID(byteBuffer);
            objectData.FromTaskID = unpackUUID(byteBuffer);
            objectData.LastOwnerID = unpackUUID(byteBuffer);
            objectData.Name = unpackVariable(byteBuffer, 1);
            objectData.Description = unpackVariable(byteBuffer, 1);
            objectData.TouchName = unpackVariable(byteBuffer, 1);
            objectData.SitName = unpackVariable(byteBuffer, 1);
            objectData.TextureID = unpackVariable(byteBuffer, 1);
            this.ObjectData_Fields.add(objectData);
        }
    }
}
