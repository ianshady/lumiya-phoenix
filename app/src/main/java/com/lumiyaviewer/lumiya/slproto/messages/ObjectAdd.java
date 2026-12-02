package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectAdd.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0011\u0012B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectAdd;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectAdd$AgentData;", "ObjectData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectAdd$ObjectData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentData", "ObjectData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectAdd extends SLMessage {
    public AgentData AgentData_Field;
    public ObjectData ObjectData_Field;

    /* JADX INFO: compiled from: ObjectAdd.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectAdd$AgentData;", "", "()V", "AgentID", "Ljava/util/UUID;", "GroupID", "SessionID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID AgentID;
        public UUID GroupID;
        public UUID SessionID;
    }

    /* JADX INFO: compiled from: ObjectAdd.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0016\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\u0004\u0018\u00010\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001d\u001a\u0004\u0018\u00010\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001e\u001a\u0004\u0018\u00010\u001f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\u0004\u0018\u00010!8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\"\u001a\u0004\u0018\u00010\u001b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010#\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectAdd$ObjectData;", "", "()V", "AddFlags", "", "BypassRaycast", "Material", "PCode", "PathBegin", "PathCurve", "PathEnd", "PathRadiusOffset", "PathRevolutions", "PathScaleX", "PathScaleY", "PathShearX", "PathShearY", "PathSkew", "PathTaperX", "PathTaperY", "PathTwist", "PathTwistBegin", "ProfileBegin", "ProfileCurve", "ProfileEnd", "ProfileHollow", "RayEnd", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "RayEndIsIntersection", "RayStart", "RayTargetID", "Ljava/util/UUID;", "Rotation", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "Scale", "State", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ObjectData {
        public int AddFlags;
        public int BypassRaycast;
        public int Material;
        public int PCode;
        public int PathBegin;
        public int PathCurve;
        public int PathEnd;
        public int PathRadiusOffset;
        public int PathRevolutions;
        public int PathScaleX;
        public int PathScaleY;
        public int PathShearX;
        public int PathShearY;
        public int PathSkew;
        public int PathTaperX;
        public int PathTaperY;
        public int PathTwist;
        public int PathTwistBegin;
        public int ProfileBegin;
        public int ProfileCurve;
        public int ProfileEnd;
        public int ProfileHollow;
        public LLVector3 RayEnd;
        public int RayEndIsIntersection;
        public LLVector3 RayStart;
        public UUID RayTargetID;
        public LLQuaternion Rotation;
        public LLVector3 Scale;
        public int State;
    }

    public ObjectAdd() {
        this.AgentData_Field = new AgentData();
        this.ObjectData_Field = new ObjectData();
        setZeroCoded(true);
        this.AgentData_Field = new AgentData();
        this.ObjectData_Field = new ObjectData();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return 146;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleObjectAdd(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put((byte) -1);
        byteBuffer.put((byte) 1);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packUUID(byteBuffer, this.AgentData_Field.GroupID);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PCode);
        packByte(byteBuffer, (byte) this.ObjectData_Field.Material);
        packInt(byteBuffer, this.ObjectData_Field.AddFlags);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathCurve);
        packByte(byteBuffer, (byte) this.ObjectData_Field.ProfileCurve);
        packShort(byteBuffer, (short) this.ObjectData_Field.PathBegin);
        packShort(byteBuffer, (short) this.ObjectData_Field.PathEnd);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathScaleX);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathScaleY);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathShearX);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathShearY);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathTwist);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathTwistBegin);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathRadiusOffset);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathTaperX);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathTaperY);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathRevolutions);
        packByte(byteBuffer, (byte) this.ObjectData_Field.PathSkew);
        packShort(byteBuffer, (short) this.ObjectData_Field.ProfileBegin);
        packShort(byteBuffer, (short) this.ObjectData_Field.ProfileEnd);
        packShort(byteBuffer, (short) this.ObjectData_Field.ProfileHollow);
        packByte(byteBuffer, (byte) this.ObjectData_Field.BypassRaycast);
        packLLVector3(byteBuffer, this.ObjectData_Field.RayStart);
        packLLVector3(byteBuffer, this.ObjectData_Field.RayEnd);
        packUUID(byteBuffer, this.ObjectData_Field.RayTargetID);
        packByte(byteBuffer, (byte) this.ObjectData_Field.RayEndIsIntersection);
        packLLVector3(byteBuffer, this.ObjectData_Field.Scale);
        packLLQuaternion(byteBuffer, this.ObjectData_Field.Rotation);
        packByte(byteBuffer, (byte) this.ObjectData_Field.State);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.AgentData_Field.GroupID = unpackUUID(byteBuffer);
        this.ObjectData_Field.PCode = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.Material = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.AddFlags = unpackInt(byteBuffer);
        this.ObjectData_Field.PathCurve = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.ProfileCurve = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.PathBegin = unpackShort(byteBuffer) & 0xFFFF;
        this.ObjectData_Field.PathEnd = unpackShort(byteBuffer) & 0xFFFF;
        this.ObjectData_Field.PathScaleX = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.PathScaleY = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.PathShearX = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.PathShearY = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.PathTwist = unpackByte(byteBuffer);
        this.ObjectData_Field.PathTwistBegin = unpackByte(byteBuffer);
        this.ObjectData_Field.PathRadiusOffset = unpackByte(byteBuffer);
        this.ObjectData_Field.PathTaperX = unpackByte(byteBuffer);
        this.ObjectData_Field.PathTaperY = unpackByte(byteBuffer);
        this.ObjectData_Field.PathRevolutions = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.PathSkew = unpackByte(byteBuffer);
        this.ObjectData_Field.ProfileBegin = unpackShort(byteBuffer) & 0xFFFF;
        this.ObjectData_Field.ProfileEnd = unpackShort(byteBuffer) & 0xFFFF;
        this.ObjectData_Field.ProfileHollow = unpackShort(byteBuffer) & 0xFFFF;
        this.ObjectData_Field.BypassRaycast = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.RayStart = unpackLLVector3(byteBuffer);
        this.ObjectData_Field.RayEnd = unpackLLVector3(byteBuffer);
        this.ObjectData_Field.RayTargetID = unpackUUID(byteBuffer);
        this.ObjectData_Field.RayEndIsIntersection = unpackByte(byteBuffer) & 255;
        this.ObjectData_Field.Scale = unpackLLVector3(byteBuffer);
        this.ObjectData_Field.Rotation = unpackLLQuaternion(byteBuffer);
        this.ObjectData_Field.State = unpackByte(byteBuffer) & 255;
    }
}
