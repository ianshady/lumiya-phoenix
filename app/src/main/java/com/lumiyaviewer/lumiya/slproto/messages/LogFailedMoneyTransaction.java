package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.net.Inet4Address;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogFailedMoneyTransaction.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LogFailedMoneyTransaction;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "TransactionData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/LogFailedMoneyTransaction$TransactionData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "TransactionData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LogFailedMoneyTransaction extends SLMessage {
    public TransactionData TransactionData_Field = new TransactionData();

    /* JADX INFO: compiled from: LogFailedMoneyTransaction.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/LogFailedMoneyTransaction$TransactionData;", "", "()V", "Amount", "", "DestID", "Ljava/util/UUID;", "FailureType", "Flags", "GridX", "GridY", "SimulatorIP", "Ljava/net/Inet4Address;", "SourceID", "TransactionID", "TransactionTime", "TransactionType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TransactionData {
        public int Amount;
        public UUID DestID;
        public int FailureType;
        public int Flags;
        public int GridX;
        public int GridY;
        public Inet4Address SimulatorIP;
        public UUID SourceID;
        public UUID TransactionID;
        public int TransactionTime;
        public int TransactionType;
    }

    public LogFailedMoneyTransaction() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return 78;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleLogFailedMoneyTransaction(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put(Ascii.DC4);
        packUUID(byteBuffer, this.TransactionData_Field.TransactionID);
        packInt(byteBuffer, this.TransactionData_Field.TransactionTime);
        packInt(byteBuffer, this.TransactionData_Field.TransactionType);
        packUUID(byteBuffer, this.TransactionData_Field.SourceID);
        packUUID(byteBuffer, this.TransactionData_Field.DestID);
        packByte(byteBuffer, (byte) this.TransactionData_Field.Flags);
        packInt(byteBuffer, this.TransactionData_Field.Amount);
        packIPAddress(byteBuffer, this.TransactionData_Field.SimulatorIP);
        packInt(byteBuffer, this.TransactionData_Field.GridX);
        packInt(byteBuffer, this.TransactionData_Field.GridY);
        packByte(byteBuffer, (byte) this.TransactionData_Field.FailureType);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.TransactionData_Field.TransactionID = unpackUUID(byteBuffer);
        this.TransactionData_Field.TransactionTime = unpackInt(byteBuffer);
        this.TransactionData_Field.TransactionType = unpackInt(byteBuffer);
        this.TransactionData_Field.SourceID = unpackUUID(byteBuffer);
        this.TransactionData_Field.DestID = unpackUUID(byteBuffer);
        this.TransactionData_Field.Flags = unpackByte(byteBuffer) & 255;
        this.TransactionData_Field.Amount = unpackInt(byteBuffer);
        this.TransactionData_Field.SimulatorIP = unpackIPAddress(byteBuffer);
        this.TransactionData_Field.GridX = unpackInt(byteBuffer);
        this.TransactionData_Field.GridY = unpackInt(byteBuffer);
        this.TransactionData_Field.FailureType = unpackByte(byteBuffer) & 255;
    }
}
