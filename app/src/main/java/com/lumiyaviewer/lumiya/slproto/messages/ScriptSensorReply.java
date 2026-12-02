package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ScriptSensorReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "Requester_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorReply$Requester;", "SensedData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorReply$SensedData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "Requester", "SensedData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ScriptSensorReply extends SLMessage {
    public Requester Requester_Field = new Requester();
    public final ArrayList<SensedData> SensedData_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: ScriptSensorReply.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorReply$Requester;", "", "()V", "SourceID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Requester {
        public UUID SourceID;
    }

    /* JADX INFO: compiled from: ScriptSensorReply.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorReply$SensedData;", "", "()V", "GroupID", "Ljava/util/UUID;", "Name", "", "ObjectID", "OwnerID", "Position", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", HttpHeaders.RANGE, "", "Rotation", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "Type", "", "Velocity", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class SensedData {
        public UUID GroupID;
        public byte[] Name;
        public UUID ObjectID;
        public UUID OwnerID;
        public LLVector3 Position;
        public float Range;
        public LLQuaternion Rotation;
        public int Type;
        public LLVector3 Velocity;
    }

    public ScriptSensorReply() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 21;
        Iterator<SensedData> it = this.SensedData_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int i2 = i;
            if (!it.hasNext()) {
                return i2;
            }
            byte[] bArr = it.next().Name;
            Intrinsics.checkNotNull(bArr);
            i = bArr.length + 85 + 4 + 4 + i2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleScriptSensorReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -8);
        packUUID(byteBuffer, this.Requester_Field.SourceID);
        byteBuffer.put((byte) this.SensedData_Fields.size());
        for (SensedData sensedData : this.SensedData_Fields) {
            packUUID(byteBuffer, sensedData.ObjectID);
            packUUID(byteBuffer, sensedData.OwnerID);
            packUUID(byteBuffer, sensedData.GroupID);
            packLLVector3(byteBuffer, sensedData.Position);
            packLLVector3(byteBuffer, sensedData.Velocity);
            packLLQuaternion(byteBuffer, sensedData.Rotation);
            packVariable(byteBuffer, sensedData.Name, 1);
            packInt(byteBuffer, sensedData.Type);
            packFloat(byteBuffer, sensedData.Range);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.Requester_Field.SourceID = unpackUUID(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            SensedData sensedData = new SensedData();
            sensedData.ObjectID = unpackUUID(byteBuffer);
            sensedData.OwnerID = unpackUUID(byteBuffer);
            sensedData.GroupID = unpackUUID(byteBuffer);
            sensedData.Position = unpackLLVector3(byteBuffer);
            sensedData.Velocity = unpackLLVector3(byteBuffer);
            sensedData.Rotation = unpackLLQuaternion(byteBuffer);
            sensedData.Name = unpackVariable(byteBuffer, 1);
            sensedData.Type = unpackInt(byteBuffer);
            sensedData.Range = unpackFloat(byteBuffer);
            this.SensedData_Fields.add(sensedData);
        }
    }
}
