package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SimStats.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0004\u0016\u0017\u0018\u0019B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "PidStat_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$PidStat;", "RegionInfo_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$RegionInfo;", "Region_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$Region;", "Stat_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$Stat;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "PidStat", "Region", "RegionInfo", "Stat", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SimStats extends SLMessage {
    public PidStat PidStat_Field = new PidStat();
    public Region Region_Field = new Region();
    public final ArrayList<Stat> Stat_Fields = new ArrayList<>();
    public final ArrayList<RegionInfo> RegionInfo_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: SimStats.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$PidStat;", "", "()V", "PID", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class PidStat {
        public int PID;
    }

    /* JADX INFO: compiled from: SimStats.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$Region;", "", "()V", "ObjectCapacity", "", "RegionFlags", "RegionX", "RegionY", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Region {
        public int ObjectCapacity;
        public int RegionFlags;
        public int RegionX;
        public int RegionY;
    }

    /* JADX INFO: compiled from: SimStats.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$RegionInfo;", "", "()V", "RegionFlagsExtended", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionInfo {
        public long RegionFlagsExtended;
    }

    /* JADX INFO: compiled from: SimStats.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/SimStats$Stat;", "", "()V", "StatID", "", "StatValue", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Stat {
        public int StatID;
        public float StatValue;
    }

    public SimStats() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return (this.Stat_Fields.size() * 8) + 21 + 4 + 1 + (this.RegionInfo_Fields.size() * 8);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleSimStats(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -116);
        packInt(byteBuffer, this.Region_Field.RegionX);
        packInt(byteBuffer, this.Region_Field.RegionY);
        packInt(byteBuffer, this.Region_Field.RegionFlags);
        packInt(byteBuffer, this.Region_Field.ObjectCapacity);
        byteBuffer.put((byte) this.Stat_Fields.size());
        for (Stat stat : this.Stat_Fields) {
            packInt(byteBuffer, stat.StatID);
            packFloat(byteBuffer, stat.StatValue);
        }
        packInt(byteBuffer, this.PidStat_Field.PID);
        byteBuffer.put((byte) this.RegionInfo_Fields.size());
        for (RegionInfo entry : this.RegionInfo_Fields) {
            packLong(byteBuffer, entry.RegionFlagsExtended);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.Region_Field.RegionX = unpackInt(byteBuffer);
        this.Region_Field.RegionY = unpackInt(byteBuffer);
        this.Region_Field.RegionFlags = unpackInt(byteBuffer);
        this.Region_Field.ObjectCapacity = unpackInt(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            Stat stat = new Stat();
            stat.StatID = unpackInt(byteBuffer);
            stat.StatValue = unpackFloat(byteBuffer);
            this.Stat_Fields.add(stat);
        }
        this.PidStat_Field.PID = unpackInt(byteBuffer);
        int i3 = byteBuffer.get() & 255;
        for (int i4 = 0; i4 < i3; i4++) {
            RegionInfo regionInfo = new RegionInfo();
            regionInfo.RegionFlagsExtended = unpackLong(byteBuffer);
            this.RegionInfo_Fields.add(regionInfo);
        }
    }
}
