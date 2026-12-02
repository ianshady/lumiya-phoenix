package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LandStatReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LandStatReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "ReportData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/LandStatReply$ReportData;", "RequestData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/LandStatReply$RequestData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "ReportData", "RequestData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LandStatReply extends SLMessage {
    public final ArrayList<ReportData> ReportData_Fields = new ArrayList<>();
    public RequestData RequestData_Field = new RequestData();

    /* JADX INFO: compiled from: LandStatReply.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LandStatReply$ReportData;", "", "()V", "LocationX", "", "LocationY", "LocationZ", "OwnerName", "", "Score", "TaskID", "Ljava/util/UUID;", "TaskLocalID", "", "TaskName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ReportData {
        public float LocationX;
        public float LocationY;
        public float LocationZ;
        public byte[] OwnerName;
        public float Score;
        public UUID TaskID;
        public int TaskLocalID;
        public byte[] TaskName;
    }

    /* JADX INFO: compiled from: LandStatReply.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LandStatReply$RequestData;", "", "()V", "ReportType", "", "RequestFlags", "TotalObjectCount", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RequestData {
        public int ReportType;
        public int RequestFlags;
        public int TotalObjectCount;
    }

    public LandStatReply() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 17;
        Iterator<ReportData> it = this.ReportData_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int i2 = i;
            if (!it.hasNext()) {
                return i2;
            }
            ReportData next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            ReportData reportData = next;
            byte[] bArr = reportData.OwnerName;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = reportData.TaskName;
            Intrinsics.checkNotNull(bArr2);
            i = length + bArr2.length + 37 + 1 + i2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleLandStatReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) -90);
        packInt(byteBuffer, this.RequestData_Field.ReportType);
        packInt(byteBuffer, this.RequestData_Field.RequestFlags);
        packInt(byteBuffer, this.RequestData_Field.TotalObjectCount);
        byteBuffer.put((byte) this.ReportData_Fields.size());
        for (ReportData reportData : this.ReportData_Fields) {
            packInt(byteBuffer, reportData.TaskLocalID);
            packUUID(byteBuffer, reportData.TaskID);
            packFloat(byteBuffer, reportData.LocationX);
            packFloat(byteBuffer, reportData.LocationY);
            packFloat(byteBuffer, reportData.LocationZ);
            packFloat(byteBuffer, reportData.Score);
            packVariable(byteBuffer, reportData.TaskName, 1);
            packVariable(byteBuffer, reportData.OwnerName, 1);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.RequestData_Field.ReportType = unpackInt(byteBuffer);
        this.RequestData_Field.RequestFlags = unpackInt(byteBuffer);
        this.RequestData_Field.TotalObjectCount = unpackInt(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            ReportData reportData = new ReportData();
            reportData.TaskLocalID = unpackInt(byteBuffer);
            reportData.TaskID = unpackUUID(byteBuffer);
            reportData.LocationX = unpackFloat(byteBuffer);
            reportData.LocationY = unpackFloat(byteBuffer);
            reportData.LocationZ = unpackFloat(byteBuffer);
            reportData.Score = unpackFloat(byteBuffer);
            reportData.TaskName = unpackVariable(byteBuffer, 1);
            reportData.OwnerName = unpackVariable(byteBuffer, 1);
            this.ReportData_Fields.add(reportData);
        }
    }
}
