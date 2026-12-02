package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ScriptSensorRequest.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorRequest;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "Requester_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorRequest$Requester;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "Requester", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ScriptSensorRequest extends SLMessage {
    public Requester Requester_Field = new Requester();

    /* JADX INFO: compiled from: ScriptSensorRequest.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00128\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ScriptSensorRequest$Requester;", "", "()V", "Arc", "", HttpHeaders.RANGE, "RegionHandle", "", "RequestID", "Ljava/util/UUID;", "SearchDir", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "SearchID", "SearchName", "", "SearchPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "SearchRegions", "", "SourceID", "Type", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Requester {
        public float Arc;
        public float Range;
        public long RegionHandle;
        public UUID RequestID;
        public LLQuaternion SearchDir;
        public UUID SearchID;
        public byte[] SearchName;
        public LLVector3 SearchPos;
        public int SearchRegions;
        public UUID SourceID;
        public int Type;
    }

    public ScriptSensorRequest() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.Requester_Field.SearchName;
        Intrinsics.checkNotNull(bArr);
        return bArr.length + 73 + 4 + 4 + 4 + 8 + 1 + 4;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleScriptSensorRequest(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -9);
        packUUID(byteBuffer, this.Requester_Field.SourceID);
        packUUID(byteBuffer, this.Requester_Field.RequestID);
        packUUID(byteBuffer, this.Requester_Field.SearchID);
        packLLVector3(byteBuffer, this.Requester_Field.SearchPos);
        packLLQuaternion(byteBuffer, this.Requester_Field.SearchDir);
        packVariable(byteBuffer, this.Requester_Field.SearchName, 1);
        packInt(byteBuffer, this.Requester_Field.Type);
        packFloat(byteBuffer, this.Requester_Field.Range);
        packFloat(byteBuffer, this.Requester_Field.Arc);
        packLong(byteBuffer, this.Requester_Field.RegionHandle);
        packByte(byteBuffer, (byte) this.Requester_Field.SearchRegions);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.Requester_Field.SourceID = unpackUUID(byteBuffer);
        this.Requester_Field.RequestID = unpackUUID(byteBuffer);
        this.Requester_Field.SearchID = unpackUUID(byteBuffer);
        this.Requester_Field.SearchPos = unpackLLVector3(byteBuffer);
        this.Requester_Field.SearchDir = unpackLLQuaternion(byteBuffer);
        this.Requester_Field.SearchName = unpackVariable(byteBuffer, 1);
        this.Requester_Field.Type = unpackInt(byteBuffer);
        this.Requester_Field.Range = unpackFloat(byteBuffer);
        this.Requester_Field.Arc = unpackFloat(byteBuffer);
        this.Requester_Field.RegionHandle = unpackLong(byteBuffer);
        this.Requester_Field.SearchRegions = unpackByte(byteBuffer) & 255;
    }
}
