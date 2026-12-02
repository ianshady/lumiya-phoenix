package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CoarseLocationUpdate.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0014\u0015\u0016B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate$AgentData;", "Index_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate$Index;", "Location_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate$Location;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "Index", HttpHeaders.LOCATION, "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CoarseLocationUpdate extends SLMessage {
    public Index Index_Field = new Index();
    public final ArrayList<Location> Location_Fields = new ArrayList<>();
    public final ArrayList<AgentData> AgentData_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: CoarseLocationUpdate.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
    }

    /* JADX INFO: compiled from: CoarseLocationUpdate.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate$Index;", "", "()V", "Prey", "", "You", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Index {
        public int Prey;
        public int You;
    }

    /* JADX INFO: compiled from: CoarseLocationUpdate.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/CoarseLocationUpdate$Location;", "", "()V", "X", "", "Y", "Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Location {
        public int X;
        public int Y;
        public int Z;
    }

    public CoarseLocationUpdate() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return (this.Location_Fields.size() * 3) + 3 + 4 + 1 + (this.AgentData_Fields.size() * 16);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleCoarseLocationUpdate(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put((byte) -1);
        byteBuffer.put((byte) 6);
        byteBuffer.put((byte) this.Location_Fields.size());
        for (Location location : this.Location_Fields) {
            packByte(byteBuffer, (byte) location.X);
            packByte(byteBuffer, (byte) location.Y);
            packByte(byteBuffer, (byte) location.Z);
        }
        packShort(byteBuffer, (short) this.Index_Field.You);
        packShort(byteBuffer, (short) this.Index_Field.Prey);
        byteBuffer.put((byte) this.AgentData_Fields.size());
        for (AgentData entry : this.AgentData_Fields) {
            packUUID(byteBuffer, entry.AgentID);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            Location location = new Location();
            location.X = unpackByte(byteBuffer) & 255;
            location.Y = unpackByte(byteBuffer) & 255;
            location.Z = unpackByte(byteBuffer) & 255;
            this.Location_Fields.add(location);
        }
        this.Index_Field.You = unpackShort(byteBuffer);
        this.Index_Field.Prey = unpackShort(byteBuffer);
        int i3 = byteBuffer.get() & 255;
        for (int i4 = 0; i4 < i3; i4++) {
            AgentData agentData = new AgentData();
            agentData.AgentID = unpackUUID(byteBuffer);
            this.AgentData_Fields.add(agentData);
        }
    }
}
