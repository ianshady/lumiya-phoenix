package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.net.Inet4Address;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: NeighborList.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u0011B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/NeighborList;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "NeighborBlock_Fields", "", "Lcom/lumiyaviewer/lumiya/slproto/messages/NeighborList$NeighborBlock;", "[Lcom/lumiyaviewer/lumiya/slproto/messages/NeighborList$NeighborBlock;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "NeighborBlock", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NeighborList extends SLMessage {
    public final NeighborBlock[] NeighborBlock_Fields;

    /* JADX INFO: compiled from: NeighborList.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/NeighborList$NeighborBlock;", "", "()V", "IP", "Ljava/net/Inet4Address;", "Name", "", "Port", "", "PublicIP", "PublicPort", "RegionID", "Ljava/util/UUID;", "SimAccess", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NeighborBlock {
        public Inet4Address IP;
        public byte[] Name;
        public int Port;
        public Inet4Address PublicIP;
        public int PublicPort;
        public UUID RegionID;
        public int SimAccess;
    }

    public NeighborList() {
        NeighborBlock[] neighborBlockArr = new NeighborBlock[4];
        for (int i = 0; i < 4; i++) {
            neighborBlockArr[i] = new NeighborBlock();
        }
        this.NeighborBlock_Fields = neighborBlockArr;
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 1;
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            byte[] bArr = this.NeighborBlock_Fields[element$iv].Name;
            Intrinsics.checkNotNull(bArr);
            i += bArr.length + 29 + 1;
        }
        return i;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleNeighborList(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put((byte) 3);
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            packIPAddress(byteBuffer, this.NeighborBlock_Fields[element$iv].IP);
            packShort(byteBuffer, (short) this.NeighborBlock_Fields[element$iv].Port);
            packIPAddress(byteBuffer, this.NeighborBlock_Fields[element$iv].PublicIP);
            packShort(byteBuffer, (short) this.NeighborBlock_Fields[element$iv].PublicPort);
            packUUID(byteBuffer, this.NeighborBlock_Fields[element$iv].RegionID);
            packVariable(byteBuffer, this.NeighborBlock_Fields[element$iv].Name, 1);
            packByte(byteBuffer, (byte) this.NeighborBlock_Fields[element$iv].SimAccess);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        Iterable $this$forEach$iv = RangesKt.until(0, 4);
        Iterator<Integer> it = $this$forEach$iv.iterator();
        while (it.hasNext()) {
            int element$iv = ((IntIterator) it).nextInt();
            this.NeighborBlock_Fields[element$iv].IP = unpackIPAddress(byteBuffer);
            this.NeighborBlock_Fields[element$iv].Port = unpackShort(byteBuffer) & 0xFFFF;
            this.NeighborBlock_Fields[element$iv].PublicIP = unpackIPAddress(byteBuffer);
            this.NeighborBlock_Fields[element$iv].PublicPort = unpackShort(byteBuffer) & 0xFFFF;
            this.NeighborBlock_Fields[element$iv].RegionID = unpackUUID(byteBuffer);
            this.NeighborBlock_Fields[element$iv].Name = unpackVariable(byteBuffer, 1);
            this.NeighborBlock_Fields[element$iv].SimAccess = unpackByte(byteBuffer) & 255;
        }
    }
}
