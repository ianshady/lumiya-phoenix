package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TelehubInfo.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/TelehubInfo;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "SpawnPointBlock_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/TelehubInfo$SpawnPointBlock;", "TelehubBlock_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/TelehubInfo$TelehubBlock;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "SpawnPointBlock", "TelehubBlock", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TelehubInfo extends SLMessage {
    public final ArrayList<SpawnPointBlock> SpawnPointBlock_Fields = new ArrayList<>();
    public TelehubBlock TelehubBlock_Field = new TelehubBlock();

    /* JADX INFO: compiled from: TelehubInfo.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/TelehubInfo$SpawnPointBlock;", "", "()V", "SpawnPointPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class SpawnPointBlock {
        public LLVector3 SpawnPointPos;
    }

    /* JADX INFO: compiled from: TelehubInfo.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/TelehubInfo$TelehubBlock;", "", "()V", "ObjectID", "Ljava/util/UUID;", "ObjectName", "", "TelehubPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "TelehubRot", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TelehubBlock {
        public UUID ObjectID;
        public byte[] ObjectName;
        public LLVector3 TelehubPos;
        public LLQuaternion TelehubRot;
    }

    public TelehubInfo() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.TelehubBlock_Field.ObjectName;
        Intrinsics.checkNotNull(bArr);
        return bArr.length + 17 + 12 + 12 + 4 + 1 + (this.SpawnPointBlock_Fields.size() * 12);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleTelehubInfo(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) 10);
        packUUID(byteBuffer, this.TelehubBlock_Field.ObjectID);
        packVariable(byteBuffer, this.TelehubBlock_Field.ObjectName, 1);
        packLLVector3(byteBuffer, this.TelehubBlock_Field.TelehubPos);
        packLLQuaternion(byteBuffer, this.TelehubBlock_Field.TelehubRot);
        byteBuffer.put((byte) this.SpawnPointBlock_Fields.size());
        for (SpawnPointBlock entry : this.SpawnPointBlock_Fields) {
            packLLVector3(byteBuffer, entry.SpawnPointPos);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.TelehubBlock_Field.ObjectID = unpackUUID(byteBuffer);
        this.TelehubBlock_Field.ObjectName = unpackVariable(byteBuffer, 1);
        this.TelehubBlock_Field.TelehubPos = unpackLLVector3(byteBuffer);
        this.TelehubBlock_Field.TelehubRot = unpackLLQuaternion(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            SpawnPointBlock spawnPointBlock = new SpawnPointBlock();
            spawnPointBlock.SpawnPointPos = unpackLLVector3(byteBuffer);
            this.SpawnPointBlock_Fields.add(spawnPointBlock);
        }
    }
}
