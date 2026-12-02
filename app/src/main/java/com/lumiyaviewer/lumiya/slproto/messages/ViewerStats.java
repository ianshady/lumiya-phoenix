package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.net.Inet4Address;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ViewerStats.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001:\u0005\u001a\u001b\u001c\u001d\u001eB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\u0010\u0010\u0016\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\u0010\u0010\u0019\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\u0018H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\r8\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u000f¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$AgentData;", "DownloadTotals_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$DownloadTotals;", "FailStats_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$FailStats;", "MiscStats_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$MiscStats;", "NetStats_Fields", "", "Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$NetStats;", "[Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$NetStats;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "DownloadTotals", "FailStats", "MiscStats", "NetStats", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ViewerStats extends SLMessage {
    public AgentData AgentData_Field;
    public DownloadTotals DownloadTotals_Field;
    public FailStats FailStats_Field;
    public final ArrayList<MiscStats> MiscStats_Fields;
    public final NetStats[] NetStats_Fields;

    /* JADX INFO: compiled from: ViewerStats.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0007\n\u0002\u0010\u0012\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u0004\u0018\u00010\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0004\u0018\u00010\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "AgentsInView", "", "FPS", "", "IP", "Ljava/net/Inet4Address;", "MetersTraveled", "", "Ping", "RegionsVisited", "RunTime", "SessionID", "SimFPS", "StartTime", "SysCPU", "", "SysGPU", "SysOS", "SysRAM", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public int AgentsInView;
        public float FPS;
        public Inet4Address IP;
        public double MetersTraveled;
        public float Ping;
        public int RegionsVisited;
        public float RunTime;
        public UUID SessionID;
        public float SimFPS;
        public int StartTime;
        public byte[] SysCPU;
        public byte[] SysGPU;
        public byte[] SysOS;
        public int SysRAM;
    }

    /* JADX INFO: compiled from: ViewerStats.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$DownloadTotals;", "", "()V", "Objects", "", "Textures", "World", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class DownloadTotals {
        public int Objects;
        public int Textures;
        public int World;
    }

    /* JADX INFO: compiled from: ViewerStats.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$FailStats;", "", "()V", "Dropped", "", "FailedResends", "Invalid", "OffCircuit", "Resent", "SendPacket", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class FailStats {
        public int Dropped;
        public int FailedResends;
        public int Invalid;
        public int OffCircuit;
        public int Resent;
        public int SendPacket;
    }

    /* JADX INFO: compiled from: ViewerStats.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0006\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$MiscStats;", "", "()V", "Type", "", "Value", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class MiscStats {
        public int Type;
        public double Value;
    }

    /* JADX INFO: compiled from: ViewerStats.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ViewerStats$NetStats;", "", "()V", "Bytes", "", "Compressed", "Packets", "Savings", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NetStats {
        public int Bytes;
        public int Compressed;
        public int Packets;
        public int Savings;
    }

    public ViewerStats() {
        this.AgentData_Field = new AgentData();
        this.DownloadTotals_Field = new DownloadTotals();
        this.FailStats_Field = new FailStats();
        NetStats[] netStatsArr = new NetStats[2];
        for (int i = 0; i < 2; i++) {
            netStatsArr[i] = new NetStats();
        }
        this.NetStats_Fields = netStatsArr;
        this.MiscStats_Fields = new ArrayList<>();
        setZeroCoded(true);
        this.AgentData_Field = new AgentData();
        this.DownloadTotals_Field = new DownloadTotals();
        this.FailStats_Field = new FailStats();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.AgentData_Field.SysOS;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 74 + 1;
        byte[] bArr2 = this.AgentData_Field.SysCPU;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1;
        byte[] bArr3 = this.AgentData_Field.SysGPU;
        Intrinsics.checkNotNull(bArr3);
        return length2 + bArr3.length + 4 + 12 + 32 + 24 + 1 + (this.MiscStats_Fields.size() * 12);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleViewerStats(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -125);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packIPAddress(byteBuffer, this.AgentData_Field.IP);
        packInt(byteBuffer, this.AgentData_Field.StartTime);
        packFloat(byteBuffer, this.AgentData_Field.RunTime);
        packFloat(byteBuffer, this.AgentData_Field.SimFPS);
        packFloat(byteBuffer, this.AgentData_Field.FPS);
        packByte(byteBuffer, (byte) this.AgentData_Field.AgentsInView);
        packFloat(byteBuffer, this.AgentData_Field.Ping);
        packDouble(byteBuffer, this.AgentData_Field.MetersTraveled);
        packInt(byteBuffer, this.AgentData_Field.RegionsVisited);
        packInt(byteBuffer, this.AgentData_Field.SysRAM);
        packVariable(byteBuffer, this.AgentData_Field.SysOS, 1);
        packVariable(byteBuffer, this.AgentData_Field.SysCPU, 1);
        packVariable(byteBuffer, this.AgentData_Field.SysGPU, 1);
        packInt(byteBuffer, this.DownloadTotals_Field.World);
        packInt(byteBuffer, this.DownloadTotals_Field.Objects);
        packInt(byteBuffer, this.DownloadTotals_Field.Textures);
        for (int i = 0; i < 2; i++) {
            packInt(byteBuffer, this.NetStats_Fields[i].Bytes);
            packInt(byteBuffer, this.NetStats_Fields[i].Packets);
            packInt(byteBuffer, this.NetStats_Fields[i].Compressed);
            packInt(byteBuffer, this.NetStats_Fields[i].Savings);
        }
        packInt(byteBuffer, this.FailStats_Field.SendPacket);
        packInt(byteBuffer, this.FailStats_Field.Dropped);
        packInt(byteBuffer, this.FailStats_Field.Resent);
        packInt(byteBuffer, this.FailStats_Field.FailedResends);
        packInt(byteBuffer, this.FailStats_Field.OffCircuit);
        packInt(byteBuffer, this.FailStats_Field.Invalid);
        byteBuffer.put((byte) this.MiscStats_Fields.size());
        for (MiscStats miscStats : this.MiscStats_Fields) {
            packInt(byteBuffer, miscStats.Type);
            packDouble(byteBuffer, miscStats.Value);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.AgentData_Field.IP = unpackIPAddress(byteBuffer);
        this.AgentData_Field.StartTime = unpackInt(byteBuffer);
        this.AgentData_Field.RunTime = unpackFloat(byteBuffer);
        this.AgentData_Field.SimFPS = unpackFloat(byteBuffer);
        this.AgentData_Field.FPS = unpackFloat(byteBuffer);
        this.AgentData_Field.AgentsInView = unpackByte(byteBuffer) & 255;
        this.AgentData_Field.Ping = unpackFloat(byteBuffer);
        this.AgentData_Field.MetersTraveled = unpackDouble(byteBuffer);
        this.AgentData_Field.RegionsVisited = unpackInt(byteBuffer);
        this.AgentData_Field.SysRAM = unpackInt(byteBuffer);
        this.AgentData_Field.SysOS = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.SysCPU = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.SysGPU = unpackVariable(byteBuffer, 1);
        this.DownloadTotals_Field.World = unpackInt(byteBuffer);
        this.DownloadTotals_Field.Objects = unpackInt(byteBuffer);
        this.DownloadTotals_Field.Textures = unpackInt(byteBuffer);
        for (int i = 0; i < 2; i++) {
            this.NetStats_Fields[i].Bytes = unpackInt(byteBuffer);
            this.NetStats_Fields[i].Packets = unpackInt(byteBuffer);
            this.NetStats_Fields[i].Compressed = unpackInt(byteBuffer);
            this.NetStats_Fields[i].Savings = unpackInt(byteBuffer);
        }
        this.FailStats_Field.SendPacket = unpackInt(byteBuffer);
        this.FailStats_Field.Dropped = unpackInt(byteBuffer);
        this.FailStats_Field.Resent = unpackInt(byteBuffer);
        this.FailStats_Field.FailedResends = unpackInt(byteBuffer);
        this.FailStats_Field.OffCircuit = unpackInt(byteBuffer);
        this.FailStats_Field.Invalid = unpackInt(byteBuffer);
        int i2 = byteBuffer.get() & 255;
        for (int i3 = 0; i3 < i2; i3++) {
            MiscStats miscStats = new MiscStats();
            miscStats.Type = unpackInt(byteBuffer);
            miscStats.Value = unpackDouble(byteBuffer);
            this.MiscStats_Fields.add(miscStats);
        }
    }
}
