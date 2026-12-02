package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.net.Inet4Address;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SimulatorPresentAtLocation.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0004\u0018\u0019\u001a\u001bB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u0016H\u0016R\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "NeighborBlock_Fields", "", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$NeighborBlock;", "[Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$NeighborBlock;", "SimulatorBlock_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$SimulatorBlock;", "SimulatorPublicHostBlock_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$SimulatorPublicHostBlock;", "TelehubBlock_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$TelehubBlock;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "NeighborBlock", "SimulatorBlock", "SimulatorPublicHostBlock", "TelehubBlock", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SimulatorPresentAtLocation extends SLMessage {
    public final NeighborBlock[] NeighborBlock_Fields;
    public SimulatorBlock SimulatorBlock_Field = new SimulatorBlock();
    public SimulatorPublicHostBlock SimulatorPublicHostBlock_Field = new SimulatorPublicHostBlock();
    public final ArrayList<TelehubBlock> TelehubBlock_Fields;

    /* JADX INFO: compiled from: SimulatorPresentAtLocation.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$NeighborBlock;", "", "()V", "IP", "Ljava/net/Inet4Address;", "Port", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NeighborBlock {
        public Inet4Address IP;
        public int Port;
    }

    /* JADX INFO: compiled from: SimulatorPresentAtLocation.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$SimulatorBlock;", "", "()V", "EstateID", "", "ParentEstateID", "RegionFlags", "RegionID", "Ljava/util/UUID;", "SimAccess", "SimName", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class SimulatorBlock {
        public int EstateID;
        public int ParentEstateID;
        public int RegionFlags;
        public UUID RegionID;
        public int SimAccess;
        public byte[] SimName;
    }

    /* JADX INFO: compiled from: SimulatorPresentAtLocation.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$SimulatorPublicHostBlock;", "", "()V", "GridX", "", "GridY", "Port", "SimulatorIP", "Ljava/net/Inet4Address;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class SimulatorPublicHostBlock {
        public int GridX;
        public int GridY;
        public int Port;
        public Inet4Address SimulatorIP;
    }

    /* JADX INFO: compiled from: SimulatorPresentAtLocation.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimulatorPresentAtLocation$TelehubBlock;", "", "()V", "HasTelehub", "", "TelehubPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class TelehubBlock {
        public boolean HasTelehub;
        public LLVector3 TelehubPos;
    }

    public SimulatorPresentAtLocation() {
        NeighborBlock[] neighborBlockArr = new NeighborBlock[4];
        for (int i = 0; i < 4; i++) {
            neighborBlockArr[i] = new NeighborBlock();
        }
        this.NeighborBlock_Fields = neighborBlockArr;
        this.TelehubBlock_Fields = new ArrayList<>();
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.SimulatorBlock_Field.SimName;
        Intrinsics.checkNotNull(bArr);
        return bArr.length + 1 + 1 + 4 + 16 + 4 + 4 + 42 + 1 + (this.TelehubBlock_Fields.size() * 13);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleSimulatorPresentAtLocation(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put(Ascii.VT);
        packShort(byteBuffer, (short) this.SimulatorPublicHostBlock_Field.Port);
        packIPAddress(byteBuffer, this.SimulatorPublicHostBlock_Field.SimulatorIP);
        packInt(byteBuffer, this.SimulatorPublicHostBlock_Field.GridX);
        packInt(byteBuffer, this.SimulatorPublicHostBlock_Field.GridY);
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            packIPAddress(byteBuffer, this.NeighborBlock_Fields[element$iv].IP);
            packShort(byteBuffer, (short) this.NeighborBlock_Fields[element$iv].Port);
        }
        packVariable(byteBuffer, this.SimulatorBlock_Field.SimName, 1);
        packByte(byteBuffer, (byte) this.SimulatorBlock_Field.SimAccess);
        packInt(byteBuffer, this.SimulatorBlock_Field.RegionFlags);
        packUUID(byteBuffer, this.SimulatorBlock_Field.RegionID);
        packInt(byteBuffer, this.SimulatorBlock_Field.EstateID);
        packInt(byteBuffer, this.SimulatorBlock_Field.ParentEstateID);
        byteBuffer.put((byte) this.TelehubBlock_Fields.size());
        for (TelehubBlock telehubBlock : this.TelehubBlock_Fields) {
            packBoolean(byteBuffer, telehubBlock.HasTelehub);
            packLLVector3(byteBuffer, telehubBlock.TelehubPos);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.SimulatorPublicHostBlock_Field.Port = unpackShort(byteBuffer) & 0xFFFF;
        this.SimulatorPublicHostBlock_Field.SimulatorIP = unpackIPAddress(byteBuffer);
        this.SimulatorPublicHostBlock_Field.GridX = unpackInt(byteBuffer);
        this.SimulatorPublicHostBlock_Field.GridY = unpackInt(byteBuffer);
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            this.NeighborBlock_Fields[element$iv].IP = unpackIPAddress(byteBuffer);
            this.NeighborBlock_Fields[element$iv].Port = unpackShort(byteBuffer) & 0xFFFF;
        }
        this.SimulatorBlock_Field.SimName = unpackVariable(byteBuffer, 1);
        this.SimulatorBlock_Field.SimAccess = unpackByte(byteBuffer) & 255;
        this.SimulatorBlock_Field.RegionFlags = unpackInt(byteBuffer);
        this.SimulatorBlock_Field.RegionID = unpackUUID(byteBuffer);
        this.SimulatorBlock_Field.EstateID = unpackInt(byteBuffer);
        this.SimulatorBlock_Field.ParentEstateID = unpackInt(byteBuffer);
        int i2 = byteBuffer.get() & 255;
        for (int i = 0; i < i2; i++) {
            TelehubBlock telehubBlock = new TelehubBlock();
            telehubBlock.HasTelehub = unpackBoolean(byteBuffer);
            telehubBlock.TelehubPos = unpackLLVector3(byteBuffer);
            this.TelehubBlock_Fields.add(telehubBlock);
        }
    }
}
