package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SendPostcard.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SendPostcard;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/SendPostcard$AgentData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SendPostcard extends SLMessage {
    public AgentData AgentData_Field = new AgentData();

    /* JADX INFO: compiled from: SendPostcard.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SendPostcard$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "AllowPublish", "", "AssetID", HttpHeaders.FROM, "", "MaturePublish", "Msg", "Name", "PosGlobal", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3d;", "SessionID", "Subject", "To", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public boolean AllowPublish;
        public UUID AssetID;
        public byte[] From;
        public boolean MaturePublish;
        public byte[] Msg;
        public byte[] Name;
        public LLVector3d PosGlobal;
        public UUID SessionID;
        public byte[] Subject;
        public byte[] To;
    }

    public SendPostcard() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.AgentData_Field.To;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 73 + 1;
        byte[] bArr2 = this.AgentData_Field.From;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1;
        byte[] bArr3 = this.AgentData_Field.Name;
        Intrinsics.checkNotNull(bArr3);
        int length3 = length2 + bArr3.length + 1;
        byte[] bArr4 = this.AgentData_Field.Subject;
        Intrinsics.checkNotNull(bArr4);
        int length4 = length3 + bArr4.length + 2;
        byte[] bArr5 = this.AgentData_Field.Msg;
        Intrinsics.checkNotNull(bArr5);
        return length4 + bArr5.length + 1 + 1 + 4;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleSendPostcard(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) -100);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packUUID(byteBuffer, this.AgentData_Field.AssetID);
        packLLVector3d(byteBuffer, this.AgentData_Field.PosGlobal);
        packVariable(byteBuffer, this.AgentData_Field.To, 1);
        packVariable(byteBuffer, this.AgentData_Field.From, 1);
        packVariable(byteBuffer, this.AgentData_Field.Name, 1);
        packVariable(byteBuffer, this.AgentData_Field.Subject, 1);
        packVariable(byteBuffer, this.AgentData_Field.Msg, 2);
        packBoolean(byteBuffer, this.AgentData_Field.AllowPublish);
        packBoolean(byteBuffer, this.AgentData_Field.MaturePublish);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.AgentData_Field.AssetID = unpackUUID(byteBuffer);
        this.AgentData_Field.PosGlobal = unpackLLVector3d(byteBuffer);
        this.AgentData_Field.To = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.From = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.Name = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.Subject = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.Msg = unpackVariable(byteBuffer, 2);
        this.AgentData_Field.AllowPublish = unpackBoolean(byteBuffer);
        this.AgentData_Field.MaturePublish = unpackBoolean(byteBuffer);
    }
}
