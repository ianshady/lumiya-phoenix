package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectFlagUpdate.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectFlagUpdate;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectFlagUpdate$AgentData;", "ExtraPhysics_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectFlagUpdate$ExtraPhysics;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "ExtraPhysics", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectFlagUpdate extends SLMessage {
    public AgentData AgentData_Field = new AgentData();
    public final ArrayList<ExtraPhysics> ExtraPhysics_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: ObjectFlagUpdate.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectFlagUpdate$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "CastsShadows", "", "IsPhantom", "IsTemporary", "ObjectLocalID", "", "SessionID", "UsePhysics", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public boolean CastsShadows;
        public boolean IsPhantom;
        public boolean IsTemporary;
        public int ObjectLocalID;
        public UUID SessionID;
        public boolean UsePhysics;
    }

    /* JADX INFO: compiled from: ObjectFlagUpdate.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectFlagUpdate$ExtraPhysics;", "", "()V", "Density", "", "Friction", "GravityMultiplier", "PhysicsShapeType", "", "Restitution", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ExtraPhysics {
        public float Density;
        public float Friction;
        public float GravityMultiplier;
        public int PhysicsShapeType;
        public float Restitution;
    }

    public ObjectFlagUpdate() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return (this.ExtraPhysics_Fields.size() * 17) + 45;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleObjectFlagUpdate(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) 94);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packInt(byteBuffer, this.AgentData_Field.ObjectLocalID);
        packBoolean(byteBuffer, this.AgentData_Field.UsePhysics);
        packBoolean(byteBuffer, this.AgentData_Field.IsTemporary);
        packBoolean(byteBuffer, this.AgentData_Field.IsPhantom);
        packBoolean(byteBuffer, this.AgentData_Field.CastsShadows);
        byteBuffer.put((byte) this.ExtraPhysics_Fields.size());
        for (ExtraPhysics extraPhysics : this.ExtraPhysics_Fields) {
            packByte(byteBuffer, (byte) extraPhysics.PhysicsShapeType);
            packFloat(byteBuffer, extraPhysics.Density);
            packFloat(byteBuffer, extraPhysics.Friction);
            packFloat(byteBuffer, extraPhysics.Restitution);
            packFloat(byteBuffer, extraPhysics.GravityMultiplier);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.AgentData_Field.ObjectLocalID = unpackInt(byteBuffer);
        this.AgentData_Field.UsePhysics = unpackBoolean(byteBuffer);
        this.AgentData_Field.IsTemporary = unpackBoolean(byteBuffer);
        this.AgentData_Field.IsPhantom = unpackBoolean(byteBuffer);
        this.AgentData_Field.CastsShadows = unpackBoolean(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            ExtraPhysics extraPhysics = new ExtraPhysics();
            extraPhysics.PhysicsShapeType = unpackByte(byteBuffer) & 255;
            extraPhysics.Density = unpackFloat(byteBuffer);
            extraPhysics.Friction = unpackFloat(byteBuffer);
            extraPhysics.Restitution = unpackFloat(byteBuffer);
            extraPhysics.GravityMultiplier = unpackFloat(byteBuffer);
            this.ExtraPhysics_Fields.add(extraPhysics);
        }
    }
}
