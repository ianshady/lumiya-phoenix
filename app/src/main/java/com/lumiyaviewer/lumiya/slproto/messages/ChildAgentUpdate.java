package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChildAgentUpdate.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\n\b\u0016\u0018\u00002\u00020\u0001:\b\u001e\u001f !\"#$%B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0014\u001a\u00020\u0015H\u0016J\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\u00172\u0006\u0010\u001b\u001a\u00020\u001cH\u0016J\u0010\u0010\u001d\u001a\u00020\u00172\u0006\u0010\u001b\u001a\u00020\u001cH\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\b\u0012\u0004\u0012\u00020\r0\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00130\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgentAccess_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AgentAccess;", "AgentData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AgentData;", "AgentInfo_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AgentInfo;", "AnimationData_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AnimationData;", "GranterBlock_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$GranterBlock;", "GroupData_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$GroupData;", "NVPairData_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$NVPairData;", "VisualParam_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$VisualParam;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgentAccess", "AgentData", "AgentInfo", "AnimationData", "GranterBlock", "GroupData", "NVPairData", "VisualParam", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChildAgentUpdate extends SLMessage {
    public AgentData AgentData_Field;
    public final ArrayList<GroupData> GroupData_Fields = new ArrayList<>();
    public final ArrayList<AnimationData> AnimationData_Fields = new ArrayList<>();
    public final ArrayList<GranterBlock> GranterBlock_Fields = new ArrayList<>();
    public final ArrayList<NVPairData> NVPairData_Fields = new ArrayList<>();
    public final ArrayList<VisualParam> VisualParam_Fields = new ArrayList<>();
    public final ArrayList<AgentAccess> AgentAccess_Fields = new ArrayList<>();
    public final ArrayList<AgentInfo> AgentInfo_Fields = new ArrayList<>();

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AgentAccess;", "", "()V", "AgentLegacyAccess", "", "AgentMaxAccess", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentAccess {
        public int AgentLegacyAccess;
        public int AgentMaxAccess;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\t\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00138\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\u0004\u0018\u00010\u00138\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001b\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001d\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u001f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010!\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\"\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010#\u001a\u0004\u0018\u00010\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010$\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AgentData;", "", "()V", "ActiveGroupID", "Ljava/util/UUID;", "AgentAccess", "", "AgentID", "AgentPos", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "AgentTextures", "", "AgentVel", "AlwaysRun", "", "Aspect", "", "AtAxis", "BodyRotation", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "Center", "ChangedGrid", "ControlFlags", "EnergyLevel", "Far", "GodLevel", "HeadRotation", "LeftAxis", "LocomotionState", "PreyAgent", "RegionHandle", "", "SessionID", "Size", "Throttles", "UpAxis", "ViewerCircuitCode", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentData {
        public UUID ActiveGroupID;
        public int AgentAccess;
        public UUID AgentID;
        public LLVector3 AgentPos;
        public byte[] AgentTextures;
        public LLVector3 AgentVel;
        public boolean AlwaysRun;
        public float Aspect;
        public LLVector3 AtAxis;
        public LLQuaternion BodyRotation;
        public LLVector3 Center;
        public boolean ChangedGrid;
        public int ControlFlags;
        public float EnergyLevel;
        public float Far;
        public int GodLevel;
        public LLQuaternion HeadRotation;
        public LLVector3 LeftAxis;
        public int LocomotionState;
        public UUID PreyAgent;
        public long RegionHandle;
        public UUID SessionID;
        public LLVector3 Size;
        public byte[] Throttles;
        public LLVector3 UpAxis;
        public int ViewerCircuitCode;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AgentInfo;", "", "()V", "Flags", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgentInfo {
        public int Flags;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$AnimationData;", "", "()V", "Animation", "Ljava/util/UUID;", "ObjectID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AnimationData {
        public UUID Animation;
        public UUID ObjectID;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$GranterBlock;", "", "()V", "GranterID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class GranterBlock {
        public UUID GranterID;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$GroupData;", "", "()V", "AcceptNotices", "", "GroupID", "Ljava/util/UUID;", "GroupPowers", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class GroupData {
        public boolean AcceptNotices;
        public UUID GroupID;
        public long GroupPowers;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$NVPairData;", "", "()V", "NVPairs", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NVPairData {
        public byte[] NVPairs;
    }

    /* JADX INFO: compiled from: ChildAgentUpdate.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ChildAgentUpdate$VisualParam;", "", "()V", "ParamValue", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class VisualParam {
        public int ParamValue;
    }

    public ChildAgentUpdate() {
        this.AgentData_Field = new AgentData();
        setZeroCoded(true);
        this.AgentData_Field = new AgentData();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.AgentData_Field.Throttles;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 138 + 4 + 12 + 12 + 4 + 4 + 1 + 1 + 16 + 1 + 2;
        byte[] bArr2 = this.AgentData_Field.AgentTextures;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 16 + 1 + 1 + (this.GroupData_Fields.size() * 25) + 1 + (this.AnimationData_Fields.size() * 32) + 1 + (this.GranterBlock_Fields.size() * 16) + 1;
        for (NVPairData entry : this.NVPairData_Fields) {
            byte[] bArr3 = entry.NVPairs;
            Intrinsics.checkNotNull(bArr3);
            length2 += bArr3.length + 2;
        }
        return length2 + 1 + (this.VisualParam_Fields.size() * 1) + 1 + (this.AgentAccess_Fields.size() * 2) + 1 + (this.AgentInfo_Fields.size() * 4);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleChildAgentUpdate(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put(Ascii.EM);
        packLong(byteBuffer, this.AgentData_Field.RegionHandle);
        packInt(byteBuffer, this.AgentData_Field.ViewerCircuitCode);
        packUUID(byteBuffer, this.AgentData_Field.AgentID);
        packUUID(byteBuffer, this.AgentData_Field.SessionID);
        packLLVector3(byteBuffer, this.AgentData_Field.AgentPos);
        packLLVector3(byteBuffer, this.AgentData_Field.AgentVel);
        packLLVector3(byteBuffer, this.AgentData_Field.Center);
        packLLVector3(byteBuffer, this.AgentData_Field.Size);
        packLLVector3(byteBuffer, this.AgentData_Field.AtAxis);
        packLLVector3(byteBuffer, this.AgentData_Field.LeftAxis);
        packLLVector3(byteBuffer, this.AgentData_Field.UpAxis);
        packBoolean(byteBuffer, this.AgentData_Field.ChangedGrid);
        packFloat(byteBuffer, this.AgentData_Field.Far);
        packFloat(byteBuffer, this.AgentData_Field.Aspect);
        packVariable(byteBuffer, this.AgentData_Field.Throttles, 1);
        packInt(byteBuffer, this.AgentData_Field.LocomotionState);
        packLLQuaternion(byteBuffer, this.AgentData_Field.HeadRotation);
        packLLQuaternion(byteBuffer, this.AgentData_Field.BodyRotation);
        packInt(byteBuffer, this.AgentData_Field.ControlFlags);
        packFloat(byteBuffer, this.AgentData_Field.EnergyLevel);
        packByte(byteBuffer, (byte) this.AgentData_Field.GodLevel);
        packBoolean(byteBuffer, this.AgentData_Field.AlwaysRun);
        packUUID(byteBuffer, this.AgentData_Field.PreyAgent);
        packByte(byteBuffer, (byte) this.AgentData_Field.AgentAccess);
        packVariable(byteBuffer, this.AgentData_Field.AgentTextures, 2);
        packUUID(byteBuffer, this.AgentData_Field.ActiveGroupID);
        byteBuffer.put((byte) this.GroupData_Fields.size());
        for (GroupData groupData : this.GroupData_Fields) {
            packUUID(byteBuffer, groupData.GroupID);
            packLong(byteBuffer, groupData.GroupPowers);
            packBoolean(byteBuffer, groupData.AcceptNotices);
        }
        byteBuffer.put((byte) this.AnimationData_Fields.size());
        for (AnimationData animationData : this.AnimationData_Fields) {
            packUUID(byteBuffer, animationData.Animation);
            packUUID(byteBuffer, animationData.ObjectID);
        }
        byteBuffer.put((byte) this.GranterBlock_Fields.size());
        for (GranterBlock entry : this.GranterBlock_Fields) {
            packUUID(byteBuffer, entry.GranterID);
        }
        byteBuffer.put((byte) this.NVPairData_Fields.size());
        for (NVPairData entry2 : this.NVPairData_Fields) {
            packVariable(byteBuffer, entry2.NVPairs, 2);
        }
        byteBuffer.put((byte) this.VisualParam_Fields.size());
        for (VisualParam entry3 : this.VisualParam_Fields) {
            packByte(byteBuffer, (byte) entry3.ParamValue);
        }
        byteBuffer.put((byte) this.AgentAccess_Fields.size());
        for (AgentAccess agentAccess : this.AgentAccess_Fields) {
            packByte(byteBuffer, (byte) agentAccess.AgentLegacyAccess);
            packByte(byteBuffer, (byte) agentAccess.AgentMaxAccess);
        }
        byteBuffer.put((byte) this.AgentInfo_Fields.size());
        for (AgentInfo entry4 : this.AgentInfo_Fields) {
            packInt(byteBuffer, entry4.Flags);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.AgentData_Field.RegionHandle = unpackLong(byteBuffer);
        this.AgentData_Field.ViewerCircuitCode = unpackInt(byteBuffer);
        this.AgentData_Field.AgentID = unpackUUID(byteBuffer);
        this.AgentData_Field.SessionID = unpackUUID(byteBuffer);
        this.AgentData_Field.AgentPos = unpackLLVector3(byteBuffer);
        this.AgentData_Field.AgentVel = unpackLLVector3(byteBuffer);
        this.AgentData_Field.Center = unpackLLVector3(byteBuffer);
        this.AgentData_Field.Size = unpackLLVector3(byteBuffer);
        this.AgentData_Field.AtAxis = unpackLLVector3(byteBuffer);
        this.AgentData_Field.LeftAxis = unpackLLVector3(byteBuffer);
        this.AgentData_Field.UpAxis = unpackLLVector3(byteBuffer);
        this.AgentData_Field.ChangedGrid = unpackBoolean(byteBuffer);
        this.AgentData_Field.Far = unpackFloat(byteBuffer);
        this.AgentData_Field.Aspect = unpackFloat(byteBuffer);
        this.AgentData_Field.Throttles = unpackVariable(byteBuffer, 1);
        this.AgentData_Field.LocomotionState = unpackInt(byteBuffer);
        this.AgentData_Field.HeadRotation = unpackLLQuaternion(byteBuffer);
        this.AgentData_Field.BodyRotation = unpackLLQuaternion(byteBuffer);
        this.AgentData_Field.ControlFlags = unpackInt(byteBuffer);
        this.AgentData_Field.EnergyLevel = unpackFloat(byteBuffer);
        this.AgentData_Field.GodLevel = unpackByte(byteBuffer) & 255;
        this.AgentData_Field.AlwaysRun = unpackBoolean(byteBuffer);
        this.AgentData_Field.PreyAgent = unpackUUID(byteBuffer);
        this.AgentData_Field.AgentAccess = unpackByte(byteBuffer) & 255;
        this.AgentData_Field.AgentTextures = unpackVariable(byteBuffer, 2);
        this.AgentData_Field.ActiveGroupID = unpackUUID(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            GroupData groupData = new GroupData();
            groupData.GroupID = unpackUUID(byteBuffer);
            groupData.GroupPowers = unpackLong(byteBuffer);
            groupData.AcceptNotices = unpackBoolean(byteBuffer);
            this.GroupData_Fields.add(groupData);
        }
        int i3 = byteBuffer.get() & 255;
        for (int i4 = 0; i4 < i3; i4++) {
            AnimationData animationData = new AnimationData();
            animationData.Animation = unpackUUID(byteBuffer);
            animationData.ObjectID = unpackUUID(byteBuffer);
            this.AnimationData_Fields.add(animationData);
        }
        int i5 = byteBuffer.get() & 255;
        for (int i6 = 0; i6 < i5; i6++) {
            GranterBlock granterBlock = new GranterBlock();
            granterBlock.GranterID = unpackUUID(byteBuffer);
            this.GranterBlock_Fields.add(granterBlock);
        }
        int i7 = byteBuffer.get() & 255;
        for (int i8 = 0; i8 < i7; i8++) {
            NVPairData nvPairData = new NVPairData();
            nvPairData.NVPairs = unpackVariable(byteBuffer, 2);
            this.NVPairData_Fields.add(nvPairData);
        }
        int i9 = byteBuffer.get() & 255;
        for (int i10 = 0; i10 < i9; i10++) {
            VisualParam visualParam = new VisualParam();
            visualParam.ParamValue = unpackByte(byteBuffer) & 255;
            this.VisualParam_Fields.add(visualParam);
        }
        int i11 = byteBuffer.get() & 255;
        for (int i12 = 0; i12 < i11; i12++) {
            AgentAccess agentAccess = new AgentAccess();
            agentAccess.AgentLegacyAccess = unpackByte(byteBuffer) & 255;
            agentAccess.AgentMaxAccess = unpackByte(byteBuffer) & 255;
            this.AgentAccess_Fields.add(agentAccess);
        }
        int i13 = byteBuffer.get() & 255;
        for (int i14 = 0; i14 < i13; i14++) {
            AgentInfo agentInfo = new AgentInfo();
            agentInfo.Flags = unpackInt(byteBuffer);
            this.AgentInfo_Fields.add(agentInfo);
        }
    }
}
