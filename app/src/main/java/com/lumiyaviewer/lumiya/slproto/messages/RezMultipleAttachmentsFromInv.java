package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RezMultipleAttachmentsFromInv.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0014\u0015\u0016B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv$AgentData;", "HeaderData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv$HeaderData;", "ObjectData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv$ObjectData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "HeaderData", "ObjectData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RezMultipleAttachmentsFromInv extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public HeaderData HeaderData_Field = new HeaderData();
    public final ArrayList<ObjectData> ObjectData_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: RezMultipleAttachmentsFromInv.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "SessionID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public UUID SessionID;
    }

    /* JADX INFO: compiled from: RezMultipleAttachmentsFromInv.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv$HeaderData;", "", "()V", "CompoundMsgID", "Ljava/util/UUID;", "FirstDetachAll", "", "TotalObjects", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class HeaderData {
        public UUID CompoundMsgID;
        public boolean FirstDetachAll;
        public int TotalObjects;
    }

    /* JADX INFO: compiled from: RezMultipleAttachmentsFromInv.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RezMultipleAttachmentsFromInv$ObjectData;", "", "()V", "AttachmentPt", "", "Description", "", "EveryoneMask", "GroupMask", "ItemFlags", "ItemID", "Ljava/util/UUID;", "Name", "NextOwnerMask", "OwnerID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ObjectData {
        public int AttachmentPt;
        public byte[] Description;
        public int EveryoneMask;
        public int GroupMask;
        public int ItemFlags;
        public UUID ItemID;
        public byte[] Name;
        public int NextOwnerMask;
        public UUID OwnerID;
    }

    public RezMultipleAttachmentsFromInv() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 55;
        Iterator<ObjectData> it = this.ObjectData_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int i2 = i;
            if (!it.hasNext()) {
                return i2;
            }
            ObjectData next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            ObjectData objectData = next;
            byte[] bArr = objectData.Description;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = objectData.Name;
            Intrinsics.checkNotNull(bArr2);
            i = length + bArr2.length + 50 + 1 + i2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleRezMultipleAttachmentsFromInv(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) -116);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packUUID(byteBuffer, this.HeaderData_Field.CompoundMsgID);
        packByte(byteBuffer, (byte) this.HeaderData_Field.TotalObjects);
        packBoolean(byteBuffer, this.HeaderData_Field.FirstDetachAll);
        byteBuffer.put((byte) this.ObjectData_Fields.size());
        for (ObjectData objectData : this.ObjectData_Fields) {
            packUUID(byteBuffer, objectData.ItemID);
            packUUID(byteBuffer, objectData.OwnerID);
            packByte(byteBuffer, (byte) objectData.AttachmentPt);
            packInt(byteBuffer, objectData.ItemFlags);
            packInt(byteBuffer, objectData.GroupMask);
            packInt(byteBuffer, objectData.EveryoneMask);
            packInt(byteBuffer, objectData.NextOwnerMask);
            packVariable(byteBuffer, objectData.Name, 1);
            packVariable(byteBuffer, objectData.Description, 1);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.HeaderData_Field.CompoundMsgID = unpackUUID(byteBuffer);
        this.HeaderData_Field.TotalObjects = unpackByte(byteBuffer) & 255;
        this.HeaderData_Field.FirstDetachAll = unpackBoolean(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            ObjectData objectData = new ObjectData();
            objectData.ItemID = unpackUUID(byteBuffer);
            objectData.OwnerID = unpackUUID(byteBuffer);
            objectData.AttachmentPt = unpackByte(byteBuffer) & 255;
            objectData.ItemFlags = unpackInt(byteBuffer);
            objectData.GroupMask = unpackInt(byteBuffer);
            objectData.EveryoneMask = unpackInt(byteBuffer);
            objectData.NextOwnerMask = unpackInt(byteBuffer);
            objectData.Name = unpackVariable(byteBuffer, 1);
            objectData.Description = unpackVariable(byteBuffer, 1);
            this.ObjectData_Fields.add(objectData);
        }
    }
}
