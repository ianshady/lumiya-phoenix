package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EventInfoReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0011\u0012B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/EventInfoReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/EventInfoReply$AgentData;", "EventData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/EventInfoReply$EventData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "EventData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class EventInfoReply extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public EventData EventData_Field = new EventData();

    /* JADX INFO: compiled from: EventInfoReply.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/EventInfoReply$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
    }

    /* JADX INFO: compiled from: EventInfoReply.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/EventInfoReply$EventData;", "", "()V", "Amount", "", "Category", "", "Cover", "Creator", HttpHeaders.DATE, "DateUTC", "Desc", "Duration", "EventFlags", "EventID", "GlobalPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3d;", "Name", "SimName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class EventData {
        public int Amount;
        public byte[] Category;
        public int Cover;
        public byte[] Creator;
        public byte[] Date;
        public int DateUTC;
        public byte[] Desc;
        public int Duration;
        public int EventFlags;
        public int EventID;
        public LLVector3d GlobalPos;
        public byte[] Name;
        public byte[] SimName;
    }

    public EventInfoReply() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.EventData_Field.Creator;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 5 + 1;
        byte[] bArr2 = this.EventData_Field.Name;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1;
        byte[] bArr3 = this.EventData_Field.Category;
        Intrinsics.checkNotNull(bArr3);
        int length3 = length2 + bArr3.length + 2;
        byte[] bArr4 = this.EventData_Field.Desc;
        Intrinsics.checkNotNull(bArr4);
        int length4 = length3 + bArr4.length + 1;
        byte[] bArr5 = this.EventData_Field.Date;
        Intrinsics.checkNotNull(bArr5);
        int length5 = length4 + bArr5.length + 4 + 4 + 4 + 4 + 1;
        byte[] bArr6 = this.EventData_Field.SimName;
        Intrinsics.checkNotNull(bArr6);
        return length5 + bArr6.length + 24 + 4 + 20;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleEventInfoReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -76);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packInt(byteBuffer, this.EventData_Field.EventID);
        packVariable(byteBuffer, this.EventData_Field.Creator, 1);
        packVariable(byteBuffer, this.EventData_Field.Name, 1);
        packVariable(byteBuffer, this.EventData_Field.Category, 1);
        packVariable(byteBuffer, this.EventData_Field.Desc, 2);
        packVariable(byteBuffer, this.EventData_Field.Date, 1);
        packInt(byteBuffer, this.EventData_Field.DateUTC);
        packInt(byteBuffer, this.EventData_Field.Duration);
        packInt(byteBuffer, this.EventData_Field.Cover);
        packInt(byteBuffer, this.EventData_Field.Amount);
        packVariable(byteBuffer, this.EventData_Field.SimName, 1);
        packLLVector3d(byteBuffer, this.EventData_Field.GlobalPos);
        packInt(byteBuffer, this.EventData_Field.EventFlags);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.EventData_Field.EventID = unpackInt(byteBuffer);
        this.EventData_Field.Creator = unpackVariable(byteBuffer, 1);
        this.EventData_Field.Name = unpackVariable(byteBuffer, 1);
        this.EventData_Field.Category = unpackVariable(byteBuffer, 1);
        this.EventData_Field.Desc = unpackVariable(byteBuffer, 2);
        this.EventData_Field.Date = unpackVariable(byteBuffer, 1);
        this.EventData_Field.DateUTC = unpackInt(byteBuffer);
        this.EventData_Field.Duration = unpackInt(byteBuffer);
        this.EventData_Field.Cover = unpackInt(byteBuffer);
        this.EventData_Field.Amount = unpackInt(byteBuffer);
        this.EventData_Field.SimName = unpackVariable(byteBuffer, 1);
        this.EventData_Field.GlobalPos = unpackLLVector3d(byteBuffer);
        this.EventData_Field.EventFlags = unpackInt(byteBuffer);
    }
}
