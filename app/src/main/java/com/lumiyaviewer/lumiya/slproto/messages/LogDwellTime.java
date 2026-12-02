package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogDwellTime.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LogDwellTime;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "DwellInfo_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/LogDwellTime$DwellInfo;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "DwellInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LogDwellTime extends SLMessage {
    public DwellInfo DwellInfo_Field = new DwellInfo();

    /* JADX INFO: compiled from: LogDwellTime.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LogDwellTime$DwellInfo;", "", "()V", "AgentID", "Ljava/util/UUID;", "AvgAgentsInView", "", "AvgViewerFPS", "Duration", "", "RegionX", "RegionY", "SessionID", "SimName", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class DwellInfo {
        public UUID AgentID;
        public int AvgAgentsInView;
        public int AvgViewerFPS;
        public float Duration;
        public int RegionX;
        public int RegionY;
        public UUID SessionID;
        public byte[] SimName;
    }

    public LogDwellTime() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.DwellInfo_Field.SimName;
        Intrinsics.checkNotNull(bArr);
        return bArr.length + 37 + 4 + 4 + 1 + 1 + 4;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleLogDwellTime(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put(Ascii.DC2);
        packUUID(byteBuffer, this.DwellInfo_Field.AgentID);
        packUUID(byteBuffer, this.DwellInfo_Field.SessionID);
        packFloat(byteBuffer, this.DwellInfo_Field.Duration);
        packVariable(byteBuffer, this.DwellInfo_Field.SimName, 1);
        packInt(byteBuffer, this.DwellInfo_Field.RegionX);
        packInt(byteBuffer, this.DwellInfo_Field.RegionY);
        packByte(byteBuffer, (byte) this.DwellInfo_Field.AvgAgentsInView);
        packByte(byteBuffer, (byte) this.DwellInfo_Field.AvgViewerFPS);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.DwellInfo_Field.AgentID = unpackUUID(byteBuffer);
        this.DwellInfo_Field.SessionID = unpackUUID(byteBuffer);
        this.DwellInfo_Field.Duration = unpackFloat(byteBuffer);
        this.DwellInfo_Field.SimName = unpackVariable(byteBuffer, 1);
        this.DwellInfo_Field.RegionX = unpackInt(byteBuffer);
        this.DwellInfo_Field.RegionY = unpackInt(byteBuffer);
        this.DwellInfo_Field.AvgAgentsInView = unpackByte(byteBuffer) & 255;
        this.DwellInfo_Field.AvgViewerFPS = unpackByte(byteBuffer) & 255;
    }
}
