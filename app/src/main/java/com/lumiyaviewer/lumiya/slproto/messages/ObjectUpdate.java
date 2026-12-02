package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectUpdate.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0012\u0013B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "ObjectData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "RegionData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$RegionData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "ObjectData", "RegionData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectUpdate extends SLMessage {
    public final ArrayList<ObjectData> ObjectData_Fields = new ArrayList<>();
    public RegionData RegionData_Field;

    /* JADX INFO: compiled from: ObjectUpdate.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b&\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010 \u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\"\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010#\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010$\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010%\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010&\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010'\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010(\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010)\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010*\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010+\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010,\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010-\u001a\u00020\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010.\u001a\u0004\u0018\u00010\u00108\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010/\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00100\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00101\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00102\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00103\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00104\u001a\u0004\u0018\u00010\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00105\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "", "()V", "CRC", "", "ClickAction", "Data", "", "ExtraParams", "Flags", "FullID", "Ljava/util/UUID;", "Gain", "", "ID", "JointAxisOrAnchor", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "JointPivot", "JointType", "Material", "MediaURL", "NameValue", "ObjectData", "OwnerID", "PCode", "PSBlock", "ParentID", "PathBegin", "PathCurve", "PathEnd", "PathRadiusOffset", "PathRevolutions", "PathScaleX", "PathScaleY", "PathShearX", "PathShearY", "PathSkew", "PathTaperX", "PathTaperY", "PathTwist", "PathTwistBegin", "ProfileBegin", "ProfileCurve", "ProfileEnd", "ProfileHollow", "Radius", "Scale", "Sound", "State", "Text", "TextColor", "TextureAnim", "TextureEntry", "UpdateFlags", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ObjectData {
        public int CRC;
        public int ClickAction;
        public byte[] Data;
        public byte[] ExtraParams;
        public int Flags;
        public UUID FullID;
        public float Gain;
        public int ID;
        public LLVector3 JointAxisOrAnchor;
        public LLVector3 JointPivot;
        public int JointType;
        public int Material;
        public byte[] MediaURL;
        public byte[] NameValue;
        public byte[] ObjectData;
        public UUID OwnerID;
        public int PCode;
        public byte[] PSBlock;
        public int ParentID;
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
        public float Radius;
        public LLVector3 Scale;
        public UUID Sound;
        public int State;
        public byte[] Text;
        public byte[] TextColor;
        public byte[] TextureAnim;
        public byte[] TextureEntry;
        public int UpdateFlags;
    }

    /* JADX INFO: compiled from: ObjectUpdate.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$RegionData;", "", "()V", "RegionHandle", "", "TimeDilation", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class RegionData {
        public long RegionHandle;
        public int TimeDilation;
    }

    public ObjectUpdate() {
        this.RegionData_Field = new RegionData();
        setZeroCoded(true);
        this.RegionData_Field = new RegionData();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        int i = 12;
        for (ObjectData entry : this.ObjectData_Fields) {
            byte[] bArr = entry.ExtraParams;
            Intrinsics.checkNotNull(bArr);
            int length = bArr.length;
            byte[] bArr2 = entry.ObjectData;
            Intrinsics.checkNotNull(bArr2);
            int length2 = length + bArr2.length + 41 + 4 + 4 + 1 + 1 + 2 + 2 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 1 + 2 + 2 + 2 + 2;
            byte[] bArr3 = entry.TextureEntry;
            Intrinsics.checkNotNull(bArr3);
            int length3 = length2 + bArr3.length + 1;
            byte[] bArr4 = entry.TextureAnim;
            Intrinsics.checkNotNull(bArr4);
            int length4 = length3 + bArr4.length + 2;
            byte[] bArr5 = entry.NameValue;
            Intrinsics.checkNotNull(bArr5);
            int length5 = length4 + bArr5.length + 2;
            byte[] bArr6 = entry.Data;
            Intrinsics.checkNotNull(bArr6);
            int length6 = length5 + bArr6.length + 1;
            byte[] bArr7 = entry.Text;
            Intrinsics.checkNotNull(bArr7);
            int length7 = length6 + bArr7.length + 4 + 1;
            byte[] bArr8 = entry.MediaURL;
            Intrinsics.checkNotNull(bArr8);
            int length8 = length7 + bArr8.length + 1;
            byte[] bArr9 = entry.PSBlock;
            Intrinsics.checkNotNull(bArr9);
            i += length8 + bArr9.length + 1 + 16 + 16 + 4 + 1 + 4 + 1 + 12 + 12;
        }
        return i;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleObjectUpdate(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put(Ascii.FF);
        packLong(byteBuffer, this.RegionData_Field.RegionHandle);
        packShort(byteBuffer, (short) this.RegionData_Field.TimeDilation);
        byteBuffer.put((byte) this.ObjectData_Fields.size());
        for (ObjectData objectData : this.ObjectData_Fields) {
            packInt(byteBuffer, objectData.ID);
            packByte(byteBuffer, (byte) objectData.State);
            packUUID(byteBuffer, objectData.FullID);
            packInt(byteBuffer, objectData.CRC);
            packByte(byteBuffer, (byte) objectData.PCode);
            packByte(byteBuffer, (byte) objectData.Material);
            packByte(byteBuffer, (byte) objectData.ClickAction);
            packLLVector3(byteBuffer, objectData.Scale);
            packVariable(byteBuffer, objectData.ObjectData, 1);
            packInt(byteBuffer, objectData.ParentID);
            packInt(byteBuffer, objectData.UpdateFlags);
            packByte(byteBuffer, (byte) objectData.PathCurve);
            packByte(byteBuffer, (byte) objectData.ProfileCurve);
            packShort(byteBuffer, (short) objectData.PathBegin);
            packShort(byteBuffer, (short) objectData.PathEnd);
            packByte(byteBuffer, (byte) objectData.PathScaleX);
            packByte(byteBuffer, (byte) objectData.PathScaleY);
            packByte(byteBuffer, (byte) objectData.PathShearX);
            packByte(byteBuffer, (byte) objectData.PathShearY);
            packByte(byteBuffer, (byte) objectData.PathTwist);
            packByte(byteBuffer, (byte) objectData.PathTwistBegin);
            packByte(byteBuffer, (byte) objectData.PathRadiusOffset);
            packByte(byteBuffer, (byte) objectData.PathTaperX);
            packByte(byteBuffer, (byte) objectData.PathTaperY);
            packByte(byteBuffer, (byte) objectData.PathRevolutions);
            packByte(byteBuffer, (byte) objectData.PathSkew);
            packShort(byteBuffer, (short) objectData.ProfileBegin);
            packShort(byteBuffer, (short) objectData.ProfileEnd);
            packShort(byteBuffer, (short) objectData.ProfileHollow);
            packVariable(byteBuffer, objectData.TextureEntry, 2);
            packVariable(byteBuffer, objectData.TextureAnim, 1);
            packVariable(byteBuffer, objectData.NameValue, 2);
            packVariable(byteBuffer, objectData.Data, 2);
            packVariable(byteBuffer, objectData.Text, 1);
            packFixed(byteBuffer, objectData.TextColor, 4);
            packVariable(byteBuffer, objectData.MediaURL, 1);
            packVariable(byteBuffer, objectData.PSBlock, 1);
            packVariable(byteBuffer, objectData.ExtraParams, 1);
            packUUID(byteBuffer, objectData.Sound);
            packUUID(byteBuffer, objectData.OwnerID);
            packFloat(byteBuffer, objectData.Gain);
            packByte(byteBuffer, (byte) objectData.Flags);
            packFloat(byteBuffer, objectData.Radius);
            packByte(byteBuffer, (byte) objectData.JointType);
            packLLVector3(byteBuffer, objectData.JointPivot);
            packLLVector3(byteBuffer, objectData.JointAxisOrAnchor);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.RegionData_Field.RegionHandle = unpackLong(byteBuffer);
        this.RegionData_Field.TimeDilation = unpackShort(byteBuffer) & 0xFFFF;
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            ObjectData objectData = new ObjectData();
            objectData.ID = unpackInt(byteBuffer);
            objectData.State = unpackByte(byteBuffer) & 255;
            objectData.FullID = unpackUUID(byteBuffer);
            objectData.CRC = unpackInt(byteBuffer);
            objectData.PCode = unpackByte(byteBuffer) & 255;
            objectData.Material = unpackByte(byteBuffer) & 255;
            objectData.ClickAction = unpackByte(byteBuffer) & 255;
            objectData.Scale = unpackLLVector3(byteBuffer);
            objectData.ObjectData = unpackVariable(byteBuffer, 1);
            objectData.ParentID = unpackInt(byteBuffer);
            objectData.UpdateFlags = unpackInt(byteBuffer);
            objectData.PathCurve = unpackByte(byteBuffer) & 255;
            objectData.ProfileCurve = unpackByte(byteBuffer) & 255;
            objectData.PathBegin = unpackShort(byteBuffer) & 0xFFFF;
            objectData.PathEnd = unpackShort(byteBuffer) & 0xFFFF;
            objectData.PathScaleX = unpackByte(byteBuffer) & 255;
            objectData.PathScaleY = unpackByte(byteBuffer) & 255;
            objectData.PathShearX = unpackByte(byteBuffer) & 255;
            objectData.PathShearY = unpackByte(byteBuffer) & 255;
            objectData.PathTwist = unpackByte(byteBuffer);
            objectData.PathTwistBegin = unpackByte(byteBuffer);
            objectData.PathRadiusOffset = unpackByte(byteBuffer);
            objectData.PathTaperX = unpackByte(byteBuffer);
            objectData.PathTaperY = unpackByte(byteBuffer);
            objectData.PathRevolutions = unpackByte(byteBuffer) & 255;
            objectData.PathSkew = unpackByte(byteBuffer);
            objectData.ProfileBegin = unpackShort(byteBuffer) & 0xFFFF;
            objectData.ProfileEnd = unpackShort(byteBuffer) & 0xFFFF;
            objectData.ProfileHollow = unpackShort(byteBuffer) & 0xFFFF;
            objectData.TextureEntry = unpackVariable(byteBuffer, 2);
            objectData.TextureAnim = unpackVariable(byteBuffer, 1);
            objectData.NameValue = unpackVariable(byteBuffer, 2);
            objectData.Data = unpackVariable(byteBuffer, 2);
            objectData.Text = unpackVariable(byteBuffer, 1);
            objectData.TextColor = unpackFixed(byteBuffer, 4);
            objectData.MediaURL = unpackVariable(byteBuffer, 1);
            objectData.PSBlock = unpackVariable(byteBuffer, 1);
            objectData.ExtraParams = unpackVariable(byteBuffer, 1);
            objectData.Sound = unpackUUID(byteBuffer);
            objectData.OwnerID = unpackUUID(byteBuffer);
            objectData.Gain = unpackFloat(byteBuffer);
            objectData.Flags = unpackByte(byteBuffer) & 255;
            objectData.Radius = unpackFloat(byteBuffer);
            objectData.JointType = unpackByte(byteBuffer) & 255;
            objectData.JointPivot = unpackLLVector3(byteBuffer);
            objectData.JointAxisOrAnchor = unpackLLVector3(byteBuffer);
            this.ObjectData_Fields.add(objectData);
        }
    }
}
