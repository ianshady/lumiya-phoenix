package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SetSimPresenceInDatabase.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SetSimPresenceInDatabase;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "SimData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/SetSimPresenceInDatabase$SimData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "SimData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SetSimPresenceInDatabase extends SLMessage {
    public SimData SimData_Field = new SimData();

    /* JADX INFO: compiled from: SetSimPresenceInDatabase.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SetSimPresenceInDatabase$SimData;", "", "()V", "AgentCount", "", "GridX", "GridY", "HostName", "", "PID", "RegionID", "Ljava/util/UUID;", "Status", "TimeToLive", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class SimData {
        public int AgentCount;
        public int GridX;
        public int GridY;
        public byte[] HostName;
        public int PID;
        public UUID RegionID;
        public byte[] Status;
        public int TimeToLive;
    }

    public SetSimPresenceInDatabase() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.SimData_Field.HostName;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 17 + 4 + 4 + 4 + 4 + 4 + 1;
        byte[] bArr2 = this.SimData_Field.Status;
        Intrinsics.checkNotNull(bArr2);
        return length + bArr2.length + 4;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleSetSimPresenceInDatabase(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put(Ascii.ETB);
        packUUID(byteBuffer, this.SimData_Field.RegionID);
        packVariable(byteBuffer, this.SimData_Field.HostName, 1);
        packInt(byteBuffer, this.SimData_Field.GridX);
        packInt(byteBuffer, this.SimData_Field.GridY);
        packInt(byteBuffer, this.SimData_Field.PID);
        packInt(byteBuffer, this.SimData_Field.AgentCount);
        packInt(byteBuffer, this.SimData_Field.TimeToLive);
        packVariable(byteBuffer, this.SimData_Field.Status, 1);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.SimData_Field.RegionID = unpackUUID(byteBuffer);
        this.SimData_Field.HostName = unpackVariable(byteBuffer, 1);
        this.SimData_Field.GridX = unpackInt(byteBuffer);
        this.SimData_Field.GridY = unpackInt(byteBuffer);
        this.SimData_Field.PID = unpackInt(byteBuffer);
        this.SimData_Field.AgentCount = unpackInt(byteBuffer);
        this.SimData_Field.TimeToLive = unpackInt(byteBuffer);
        this.SimData_Field.Status = unpackVariable(byteBuffer, 1);
    }
}
