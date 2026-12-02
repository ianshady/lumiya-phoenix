package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ParcelMediaUpdate.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0011\u0012B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelMediaUpdate;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "DataBlockExtended_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelMediaUpdate$DataBlockExtended;", "DataBlock_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelMediaUpdate$DataBlock;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "DataBlock", "DataBlockExtended", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ParcelMediaUpdate extends SLMessage {
    public DataBlockExtended DataBlockExtended_Field = new DataBlockExtended();
    public DataBlock DataBlock_Field = new DataBlock();

    /* JADX INFO: compiled from: ParcelMediaUpdate.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelMediaUpdate$DataBlock;", "", "()V", "MediaAutoScale", "", "MediaID", "Ljava/util/UUID;", "MediaURL", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class DataBlock {
        public int MediaAutoScale;
        public UUID MediaID;
        public byte[] MediaURL;
    }

    /* JADX INFO: compiled from: ParcelMediaUpdate.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelMediaUpdate$DataBlockExtended;", "", "()V", "MediaDesc", "", "MediaHeight", "", "MediaLoop", "MediaType", "MediaWidth", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class DataBlockExtended {
        public byte[] MediaDesc;
        public int MediaHeight;
        public int MediaLoop;
        public byte[] MediaType;
        public int MediaWidth;
    }

    public ParcelMediaUpdate() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.DataBlock_Field.MediaURL;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 1 + 16 + 1 + 4;
        byte[] bArr2 = this.DataBlockExtended_Field.MediaType;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1 + 1;
        byte[] bArr3 = this.DataBlockExtended_Field.MediaDesc;
        Intrinsics.checkNotNull(bArr3);
        return length2 + bArr3.length + 4 + 4 + 1;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleParcelMediaUpdate(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) -92);
        packVariable(byteBuffer, this.DataBlock_Field.MediaURL, 1);
        packUUID(byteBuffer, this.DataBlock_Field.MediaID);
        packByte(byteBuffer, (byte) this.DataBlock_Field.MediaAutoScale);
        packVariable(byteBuffer, this.DataBlockExtended_Field.MediaType, 1);
        packVariable(byteBuffer, this.DataBlockExtended_Field.MediaDesc, 1);
        packInt(byteBuffer, this.DataBlockExtended_Field.MediaWidth);
        packInt(byteBuffer, this.DataBlockExtended_Field.MediaHeight);
        packByte(byteBuffer, (byte) this.DataBlockExtended_Field.MediaLoop);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.DataBlock_Field.MediaURL = unpackVariable(byteBuffer, 1);
        this.DataBlock_Field.MediaID = unpackUUID(byteBuffer);
        this.DataBlock_Field.MediaAutoScale = unpackByte(byteBuffer) & 255;
        this.DataBlockExtended_Field.MediaType = unpackVariable(byteBuffer, 1);
        this.DataBlockExtended_Field.MediaDesc = unpackVariable(byteBuffer, 1);
        this.DataBlockExtended_Field.MediaWidth = unpackInt(byteBuffer);
        this.DataBlockExtended_Field.MediaHeight = unpackInt(byteBuffer);
        this.DataBlockExtended_Field.MediaLoop = unpackByte(byteBuffer) & 255;
    }
}
