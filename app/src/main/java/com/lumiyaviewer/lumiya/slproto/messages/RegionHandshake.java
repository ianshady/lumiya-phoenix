package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RegionHandshake.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0004\u0016\u0017\u0018\u0019B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "RegionInfo2_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo2;", "RegionInfo3_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo3;", "RegionInfo4_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo4;", "RegionInfo_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "RegionInfo", "RegionInfo2", "RegionInfo3", "RegionInfo4", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RegionHandshake extends SLMessage {
    public RegionInfo2 RegionInfo2_Field;
    public RegionInfo3 RegionInfo3_Field;
    public final ArrayList<RegionInfo4> RegionInfo4_Fields = new ArrayList<>();
    public RegionInfo RegionInfo_Field;

    /* JADX INFO: compiled from: RegionHandshake.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0013\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000e\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo;", "", "()V", "BillableFactor", "", "CacheID", "Ljava/util/UUID;", "IsEstateManager", "", "RegionFlags", "", "SimAccess", "SimName", "", "SimOwner", "TerrainBase0", "TerrainBase1", "TerrainBase2", "TerrainBase3", "TerrainDetail0", "TerrainDetail1", "TerrainDetail2", "TerrainDetail3", "TerrainHeightRange00", "TerrainHeightRange01", "TerrainHeightRange10", "TerrainHeightRange11", "TerrainStartHeight00", "TerrainStartHeight01", "TerrainStartHeight10", "TerrainStartHeight11", "WaterHeight", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo {
        public float BillableFactor;
        public UUID CacheID;
        public boolean IsEstateManager;
        public int RegionFlags;
        public int SimAccess;
        public byte[] SimName;
        public UUID SimOwner;
        public UUID TerrainBase0;
        public UUID TerrainBase1;
        public UUID TerrainBase2;
        public UUID TerrainBase3;
        public UUID TerrainDetail0;
        public UUID TerrainDetail1;
        public UUID TerrainDetail2;
        public UUID TerrainDetail3;
        public float TerrainHeightRange00;
        public float TerrainHeightRange01;
        public float TerrainHeightRange10;
        public float TerrainHeightRange11;
        public float TerrainStartHeight00;
        public float TerrainStartHeight01;
        public float TerrainStartHeight10;
        public float TerrainStartHeight11;
        public float WaterHeight;
    }

    /* JADX INFO: compiled from: RegionHandshake.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo2;", "", "()V", "RegionID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo2 {
        public UUID RegionID;
    }

    /* JADX INFO: compiled from: RegionHandshake.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo3;", "", "()V", "CPUClassID", "", "CPURatio", "ColoName", "", "ProductName", "ProductSKU", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo3 {
        public int CPUClassID;
        public int CPURatio;
        public byte[] ColoName;
        public byte[] ProductName;
        public byte[] ProductSKU;
    }

    /* JADX INFO: compiled from: RegionHandshake.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo4;", "", "()V", "RegionFlagsExtended", "", "RegionProtocols", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo4 {
        public long RegionFlagsExtended;
        public long RegionProtocols;
    }

    public RegionHandshake() {
        this.RegionInfo2_Field = new RegionInfo2();
        this.RegionInfo3_Field = new RegionInfo3();
        this.RegionInfo_Field = new RegionInfo();
        setZeroCoded(true);
        this.RegionInfo_Field = new RegionInfo();
        this.RegionInfo2_Field = new RegionInfo2();
        this.RegionInfo3_Field = new RegionInfo3();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.RegionInfo_Field.SimName;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 6 + 16 + 1 + 4 + 4 + 16 + 16 + 16 + 16 + 16 + 16 + 16 + 16 + 16 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 16;
        byte[] bArr2 = this.RegionInfo3_Field.ColoName;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 9 + 1;
        byte[] bArr3 = this.RegionInfo3_Field.ProductSKU;
        Intrinsics.checkNotNull(bArr3);
        int length3 = length2 + bArr3.length + 1;
        byte[] bArr4 = this.RegionInfo3_Field.ProductName;
        Intrinsics.checkNotNull(bArr4);
        return length3 + bArr4.length + 1 + (this.RegionInfo4_Fields.size() * 16);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleRegionHandshake(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -108);
        packInt(byteBuffer, this.RegionInfo_Field.RegionFlags);
        packByte(byteBuffer, (byte) this.RegionInfo_Field.SimAccess);
        packVariable(byteBuffer, this.RegionInfo_Field.SimName, 1);
        packUUID(byteBuffer, this.RegionInfo_Field.SimOwner);
        packBoolean(byteBuffer, this.RegionInfo_Field.IsEstateManager);
        packFloat(byteBuffer, this.RegionInfo_Field.WaterHeight);
        packFloat(byteBuffer, this.RegionInfo_Field.BillableFactor);
        packUUID(byteBuffer, this.RegionInfo_Field.CacheID);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainBase0);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainBase1);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainBase2);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainBase3);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainDetail0);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainDetail1);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainDetail2);
        packUUID(byteBuffer, this.RegionInfo_Field.TerrainDetail3);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainStartHeight00);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainStartHeight01);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainStartHeight10);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainStartHeight11);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainHeightRange00);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainHeightRange01);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainHeightRange10);
        packFloat(byteBuffer, this.RegionInfo_Field.TerrainHeightRange11);
        packUUID(byteBuffer, this.RegionInfo2_Field.RegionID);
        packInt(byteBuffer, this.RegionInfo3_Field.CPUClassID);
        packInt(byteBuffer, this.RegionInfo3_Field.CPURatio);
        packVariable(byteBuffer, this.RegionInfo3_Field.ColoName, 1);
        packVariable(byteBuffer, this.RegionInfo3_Field.ProductSKU, 1);
        packVariable(byteBuffer, this.RegionInfo3_Field.ProductName, 1);
        byteBuffer.put((byte) this.RegionInfo4_Fields.size());
        for (RegionInfo4 regionInfo4 : this.RegionInfo4_Fields) {
            packLong(byteBuffer, regionInfo4.RegionFlagsExtended);
            packLong(byteBuffer, regionInfo4.RegionProtocols);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.RegionInfo_Field.RegionFlags = unpackInt(byteBuffer);
        this.RegionInfo_Field.SimAccess = unpackByte(byteBuffer) & 255;
        this.RegionInfo_Field.SimName = unpackVariable(byteBuffer, 1);
        this.RegionInfo_Field.SimOwner = unpackUUID(byteBuffer);
        this.RegionInfo_Field.IsEstateManager = unpackBoolean(byteBuffer);
        this.RegionInfo_Field.WaterHeight = unpackFloat(byteBuffer);
        this.RegionInfo_Field.BillableFactor = unpackFloat(byteBuffer);
        this.RegionInfo_Field.CacheID = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainBase0 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainBase1 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainBase2 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainBase3 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainDetail0 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainDetail1 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainDetail2 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainDetail3 = unpackUUID(byteBuffer);
        this.RegionInfo_Field.TerrainStartHeight00 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainStartHeight01 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainStartHeight10 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainStartHeight11 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainHeightRange00 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainHeightRange01 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainHeightRange10 = unpackFloat(byteBuffer);
        this.RegionInfo_Field.TerrainHeightRange11 = unpackFloat(byteBuffer);
        this.RegionInfo2_Field.RegionID = unpackUUID(byteBuffer);
        this.RegionInfo3_Field.CPUClassID = unpackInt(byteBuffer);
        this.RegionInfo3_Field.CPURatio = unpackInt(byteBuffer);
        this.RegionInfo3_Field.ColoName = unpackVariable(byteBuffer, 1);
        this.RegionInfo3_Field.ProductSKU = unpackVariable(byteBuffer, 1);
        this.RegionInfo3_Field.ProductName = unpackVariable(byteBuffer, 1);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            RegionInfo4 regionInfo4 = new RegionInfo4();
            regionInfo4.RegionFlagsExtended = unpackLong(byteBuffer);
            regionInfo4.RegionProtocols = unpackLong(byteBuffer);
            this.RegionInfo4_Fields.add(regionInfo4);
        }
    }
}
