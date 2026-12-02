package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PlacesReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0014\u0015\u0016B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply$AgentData;", "QueryData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply$QueryData;", "TransactionData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply$TransactionData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "QueryData", "TransactionData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PlacesReply extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public final ArrayList<QueryData> QueryData_Fields = new ArrayList<>();
    public TransactionData TransactionData_Field = new TransactionData();

    /* JADX INFO: compiled from: PlacesReply.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "QueryID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public UUID QueryID;
    }

    /* JADX INFO: compiled from: PlacesReply.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply$QueryData;", "", "()V", "ActualArea", "", "BillableArea", "Desc", "", "Dwell", "", "Flags", "GlobalX", "GlobalY", "GlobalZ", "Name", "OwnerID", "Ljava/util/UUID;", "Price", "SimName", "SnapshotID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class QueryData {
        public int ActualArea;
        public int BillableArea;
        public byte[] Desc;
        public float Dwell;
        public int Flags;
        public float GlobalX;
        public float GlobalY;
        public float GlobalZ;
        public byte[] Name;
        public UUID OwnerID;
        public int Price;
        public byte[] SimName;
        public UUID SnapshotID;
    }

    /* JADX INFO: compiled from: PlacesReply.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/PlacesReply$TransactionData;", "", "()V", "TransactionID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TransactionData {
        public UUID TransactionID;
    }

    public PlacesReply() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 53;
        Iterator<QueryData> it = this.QueryData_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int i2 = i;
            if (!it.hasNext()) {
                return i2;
            }
            QueryData next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            QueryData queryData = next;
            byte[] bArr = queryData.SimName;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = queryData.Name;
            Intrinsics.checkNotNull(bArr2);
            int length2 = length + bArr2.length + 17 + 1;
            byte[] bArr3 = queryData.Desc;
            Intrinsics.checkNotNull(bArr3);
            i = length2 + bArr3.length + 4 + 4 + 1 + 4 + 4 + 4 + 1 + 16 + 4 + 4 + i2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandlePlacesReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put(Ascii.RS);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.QueryID);
        packUUID(byteBuffer, this.TransactionData_Field.TransactionID);
        byteBuffer.put((byte) this.QueryData_Fields.size());
        for (QueryData queryData : this.QueryData_Fields) {
            packUUID(byteBuffer, queryData.OwnerID);
            packVariable(byteBuffer, queryData.Name, 1);
            packVariable(byteBuffer, queryData.Desc, 1);
            packInt(byteBuffer, queryData.ActualArea);
            packInt(byteBuffer, queryData.BillableArea);
            packByte(byteBuffer, (byte) queryData.Flags);
            packFloat(byteBuffer, queryData.GlobalX);
            packFloat(byteBuffer, queryData.GlobalY);
            packFloat(byteBuffer, queryData.GlobalZ);
            packVariable(byteBuffer, queryData.SimName, 1);
            packUUID(byteBuffer, queryData.SnapshotID);
            packFloat(byteBuffer, queryData.Dwell);
            packInt(byteBuffer, queryData.Price);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.QueryID = unpackUUID(byteBuffer);
        this.TransactionData_Field.TransactionID = unpackUUID(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            QueryData queryData = new QueryData();
            queryData.OwnerID = unpackUUID(byteBuffer);
            queryData.Name = unpackVariable(byteBuffer, 1);
            queryData.Desc = unpackVariable(byteBuffer, 1);
            queryData.ActualArea = unpackInt(byteBuffer);
            queryData.BillableArea = unpackInt(byteBuffer);
            queryData.Flags = unpackByte(byteBuffer) & 255;
            queryData.GlobalX = unpackFloat(byteBuffer);
            queryData.GlobalY = unpackFloat(byteBuffer);
            queryData.GlobalZ = unpackFloat(byteBuffer);
            queryData.SimName = unpackVariable(byteBuffer, 1);
            queryData.SnapshotID = unpackUUID(byteBuffer);
            queryData.Dwell = unpackFloat(byteBuffer);
            queryData.Price = unpackInt(byteBuffer);
            this.QueryData_Fields.add(queryData);
        }
    }
}
