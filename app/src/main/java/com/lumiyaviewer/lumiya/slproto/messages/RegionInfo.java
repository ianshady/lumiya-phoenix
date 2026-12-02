package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RegionInfo.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0004\u0016\u0017\u0018\u0019B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$AgentData;", "RegionInfo2_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$RegionInfo2;", "RegionInfo3_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$RegionInfo3;", "RegionInfoData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$RegionInfoData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "RegionInfo2", "RegionInfo3", "RegionInfoData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class RegionInfo extends SLMessage {
    public AgentData AgentData_Field;
    public RegionInfo2 RegionInfo2_Field;
    public final ArrayList<RegionInfo3> RegionInfo3_Fields = new ArrayList<>();
    public RegionInfoData RegionInfoData_Field;

    /* JADX INFO: compiled from: RegionInfo.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "SessionID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public UUID SessionID;
    }

    /* JADX INFO: compiled from: RegionInfo.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$RegionInfo2;", "", "()V", "HardMaxAgents", "", "HardMaxObjects", "MaxAgents32", "ProductName", "", "ProductSKU", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo2 {
        public int HardMaxAgents;
        public int HardMaxObjects;
        public int MaxAgents32;
        public byte[] ProductName;
        public byte[] ProductSKU;
    }

    /* JADX INFO: compiled from: RegionInfo.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$RegionInfo3;", "", "()V", "RegionFlagsExtended", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo3 {
        public long RegionFlagsExtended;
    }

    /* JADX INFO: compiled from: RegionInfo.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00158\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/RegionInfo$RegionInfoData;", "", "()V", "BillableFactor", "", "EstateID", "", "MaxAgents", "ObjectBonusFactor", "ParentEstateID", "PricePerMeter", "RedirectGridX", "RedirectGridY", "RegionFlags", "SimAccess", "SimName", "", "SunHour", "TerrainLowerLimit", "TerrainRaiseLimit", "UseEstateSun", "", "WaterHeight", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfoData {
        public float BillableFactor;
        public int EstateID;
        public int MaxAgents;
        public float ObjectBonusFactor;
        public int ParentEstateID;
        public int PricePerMeter;
        public int RedirectGridX;
        public int RedirectGridY;
        public int RegionFlags;
        public int SimAccess;
        public byte[] SimName;
        public float SunHour;
        public float TerrainLowerLimit;
        public float TerrainRaiseLimit;
        public boolean UseEstateSun;
        public float WaterHeight;
    }

    public RegionInfo() {
        this.AgentData_Field = new AgentData();
        this.RegionInfo2_Field = new RegionInfo2();
        this.RegionInfoData_Field = new RegionInfoData();
        setZeroCoded(true);
        this.AgentData_Field = new AgentData();
        this.RegionInfoData_Field = new RegionInfoData();
        this.RegionInfo2_Field = new RegionInfo2();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.RegionInfoData_Field.SimName;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 1 + 4 + 4 + 4 + 1 + 1 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 1 + 4 + 36;
        byte[] bArr2 = this.RegionInfo2_Field.ProductSKU;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1 + 1;
        byte[] bArr3 = this.RegionInfo2_Field.ProductName;
        Intrinsics.checkNotNull(bArr3);
        return length2 + bArr3.length + 4 + 4 + 4 + 1 + (this.RegionInfo3_Fields.size() * 8);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleRegionInfo(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -114);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packVariable(byteBuffer, this.RegionInfoData_Field.SimName, 1);
        packInt(byteBuffer, this.RegionInfoData_Field.EstateID);
        packInt(byteBuffer, this.RegionInfoData_Field.ParentEstateID);
        packInt(byteBuffer, this.RegionInfoData_Field.RegionFlags);
        packByte(byteBuffer, (byte) this.RegionInfoData_Field.SimAccess);
        packByte(byteBuffer, (byte) this.RegionInfoData_Field.MaxAgents);
        packFloat(byteBuffer, this.RegionInfoData_Field.BillableFactor);
        packFloat(byteBuffer, this.RegionInfoData_Field.ObjectBonusFactor);
        packFloat(byteBuffer, this.RegionInfoData_Field.WaterHeight);
        packFloat(byteBuffer, this.RegionInfoData_Field.TerrainRaiseLimit);
        packFloat(byteBuffer, this.RegionInfoData_Field.TerrainLowerLimit);
        packInt(byteBuffer, this.RegionInfoData_Field.PricePerMeter);
        packInt(byteBuffer, this.RegionInfoData_Field.RedirectGridX);
        packInt(byteBuffer, this.RegionInfoData_Field.RedirectGridY);
        packBoolean(byteBuffer, this.RegionInfoData_Field.UseEstateSun);
        packFloat(byteBuffer, this.RegionInfoData_Field.SunHour);
        packVariable(byteBuffer, this.RegionInfo2_Field.ProductSKU, 1);
        packVariable(byteBuffer, this.RegionInfo2_Field.ProductName, 1);
        packInt(byteBuffer, this.RegionInfo2_Field.MaxAgents32);
        packInt(byteBuffer, this.RegionInfo2_Field.HardMaxAgents);
        packInt(byteBuffer, this.RegionInfo2_Field.HardMaxObjects);
        byteBuffer.put((byte) this.RegionInfo3_Fields.size());
        for (RegionInfo3 entry : this.RegionInfo3_Fields) {
            packLong(byteBuffer, entry.RegionFlagsExtended);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.RegionInfoData_Field.SimName = unpackVariable(byteBuffer, 1);
        this.RegionInfoData_Field.EstateID = unpackInt(byteBuffer);
        this.RegionInfoData_Field.ParentEstateID = unpackInt(byteBuffer);
        this.RegionInfoData_Field.RegionFlags = unpackInt(byteBuffer);
        this.RegionInfoData_Field.SimAccess = unpackByte(byteBuffer) & 255;
        this.RegionInfoData_Field.MaxAgents = unpackByte(byteBuffer) & 255;
        this.RegionInfoData_Field.BillableFactor = unpackFloat(byteBuffer);
        this.RegionInfoData_Field.ObjectBonusFactor = unpackFloat(byteBuffer);
        this.RegionInfoData_Field.WaterHeight = unpackFloat(byteBuffer);
        this.RegionInfoData_Field.TerrainRaiseLimit = unpackFloat(byteBuffer);
        this.RegionInfoData_Field.TerrainLowerLimit = unpackFloat(byteBuffer);
        this.RegionInfoData_Field.PricePerMeter = unpackInt(byteBuffer);
        this.RegionInfoData_Field.RedirectGridX = unpackInt(byteBuffer);
        this.RegionInfoData_Field.RedirectGridY = unpackInt(byteBuffer);
        this.RegionInfoData_Field.UseEstateSun = unpackBoolean(byteBuffer);
        this.RegionInfoData_Field.SunHour = unpackFloat(byteBuffer);
        this.RegionInfo2_Field.ProductSKU = unpackVariable(byteBuffer, 1);
        this.RegionInfo2_Field.ProductName = unpackVariable(byteBuffer, 1);
        this.RegionInfo2_Field.MaxAgents32 = unpackInt(byteBuffer);
        this.RegionInfo2_Field.HardMaxAgents = unpackInt(byteBuffer);
        this.RegionInfo2_Field.HardMaxObjects = unpackInt(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            RegionInfo3 regionInfo3 = new RegionInfo3();
            regionInfo3.RegionFlagsExtended = unpackLong(byteBuffer);
            this.RegionInfo3_Fields.add(regionInfo3);
        }
    }
}
