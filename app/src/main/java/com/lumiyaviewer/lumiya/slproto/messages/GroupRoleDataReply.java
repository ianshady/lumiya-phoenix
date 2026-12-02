package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GroupRoleDataReply.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0003\u0014\u0015\u0016B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0010\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$AgentData;", "GroupData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$GroupData;", "RoleData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$RoleData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "GroupData", "RoleData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GroupRoleDataReply extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public GroupData GroupData_Field = new GroupData();
    public final ArrayList<RoleData> RoleData_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: GroupRoleDataReply.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
    }

    /* JADX INFO: compiled from: GroupRoleDataReply.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$GroupData;", "", "()V", "GroupID", "Ljava/util/UUID;", "RequestID", "RoleCount", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class GroupData {
        public UUID GroupID;
        public UUID RequestID;
        public int RoleCount;
    }

    /* JADX INFO: compiled from: GroupRoleDataReply.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/GroupRoleDataReply$RoleData;", "", "()V", "Description", "", "Members", "", "Name", "Powers", "", "RoleID", "Ljava/util/UUID;", "Title", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RoleData {
        public byte[] Description;
        public int Members;
        public byte[] Name;
        public long Powers;
        public UUID RoleID;
        public byte[] Title;
    }

    public GroupRoleDataReply() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 57;
        Iterator<RoleData> it = this.RoleData_Fields.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (true) {
            int i2 = i;
            if (!it.hasNext()) {
                return i2;
            }
            RoleData next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            RoleData roleData = next;
            byte[] bArr = roleData.Description;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = roleData.Name;
            Intrinsics.checkNotNull(bArr2);
            int length2 = length + bArr2.length + 17 + 1;
            byte[] bArr3 = roleData.Title;
            Intrinsics.checkNotNull(bArr3);
            i = length2 + bArr3.length + 1 + 8 + 4 + i2;
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleGroupRoleDataReply(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 1);
        byteBuffer.put((byte) 116);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.GroupData_Field.GroupID);
        packUUID(byteBuffer, this.GroupData_Field.RequestID);
        packInt(byteBuffer, this.GroupData_Field.RoleCount);
        byteBuffer.put((byte) this.RoleData_Fields.size());
        for (RoleData roleData : this.RoleData_Fields) {
            packUUID(byteBuffer, roleData.RoleID);
            packVariable(byteBuffer, roleData.Name, 1);
            packVariable(byteBuffer, roleData.Title, 1);
            packVariable(byteBuffer, roleData.Description, 1);
            packLong(byteBuffer, roleData.Powers);
            packInt(byteBuffer, roleData.Members);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.GroupData_Field.GroupID = unpackUUID(byteBuffer);
        this.GroupData_Field.RequestID = unpackUUID(byteBuffer);
        this.GroupData_Field.RoleCount = unpackInt(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            RoleData roleData = new RoleData();
            roleData.RoleID = unpackUUID(byteBuffer);
            roleData.Name = unpackVariable(byteBuffer, 1);
            roleData.Title = unpackVariable(byteBuffer, 1);
            roleData.Description = unpackVariable(byteBuffer, 1);
            roleData.Powers = unpackLong(byteBuffer);
            roleData.Members = unpackInt(byteBuffer);
            this.RoleData_Fields.add(roleData);
        }
    }
}
