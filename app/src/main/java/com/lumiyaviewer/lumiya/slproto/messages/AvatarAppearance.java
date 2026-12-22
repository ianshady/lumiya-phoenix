package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarAppearance.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001:\u0004\u0016\u0017\u0018\u0019B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AppearanceData_Fields", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$AppearanceData;", "ObjectData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$ObjectData;", "Sender_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$Sender;", "VisualParam_Fields", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$VisualParam;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AppearanceData", "ObjectData", "Sender", "VisualParam", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AvatarAppearance extends SLMessage {
    public ObjectData ObjectData_Field = new ObjectData();
    public Sender Sender_Field = new Sender();
    public final ArrayList<VisualParam> VisualParam_Fields = new ArrayList<>();
    public final ArrayList<AppearanceData> AppearanceData_Fields = new ArrayList<>();
    /* BUILD 9.99: AppearanceHover block (variable,
     * HoverHeight LLVector3), the block after
     * AppearanceData in the template -- Firestorm parses
     * it at llvoavatar.cpp:10885-10894. Null when the
     * sender omitted it (region without hover-height
     * support); the AttachmentBlock after it stays
     * unparsed, as before. */
    public final ArrayList<AppearanceHover> AppearanceHover_Fields = new ArrayList<>();

    public static class AppearanceHover {
        public float HoverHeightX;
        public float HoverHeightY;
        public float HoverHeightZ;
    }

    /* JADX INFO: compiled from: AvatarAppearance.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$AppearanceData;", "", "()V", "AppearanceVersion", "", "CofVersion", "Flags", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AppearanceData {
        public int AppearanceVersion;
        public int CofVersion;
        public int Flags;
    }

    /* JADX INFO: compiled from: AvatarAppearance.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$ObjectData;", "", "()V", "TextureEntry", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ObjectData {
        public byte[] TextureEntry;
    }

    /* JADX INFO: compiled from: AvatarAppearance.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$Sender;", "", "()V", "ID", "Ljava/util/UUID;", "IsTrial", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Sender {
        public UUID ID;
        public boolean IsTrial;
    }

    /* JADX INFO: compiled from: AvatarAppearance.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance$VisualParam;", "", "()V", "ParamValue", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class VisualParam {
        public int ParamValue;
    }

    public AvatarAppearance() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.ObjectData_Field.TextureEntry;
        Intrinsics.checkNotNull(bArr);
        return bArr.length + 2 + 21 + 1 + (this.VisualParam_Fields.size() * 1) + 1 + (this.AppearanceData_Fields.size() * 9) + 1 + (this.AppearanceHover_Fields.size() * 12);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleAvatarAppearance(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -98);
        packUUID(byteBuffer, this.Sender_Field.ID);
        packBoolean(byteBuffer, this.Sender_Field.IsTrial);
        packVariable(byteBuffer, this.ObjectData_Field.TextureEntry, 2);
        byteBuffer.put((byte) this.VisualParam_Fields.size());
        for (VisualParam entry : this.VisualParam_Fields) {
            packByte(byteBuffer, (byte) entry.ParamValue);
        }
        byteBuffer.put((byte) this.AppearanceData_Fields.size());
        for (AppearanceData appearanceData : this.AppearanceData_Fields) {
            packByte(byteBuffer, (byte) appearanceData.AppearanceVersion);
            packInt(byteBuffer, appearanceData.CofVersion);
            packInt(byteBuffer, appearanceData.Flags);
        }
        byteBuffer.put((byte) this.AppearanceHover_Fields.size());
        for (AppearanceHover appearanceHover : this.AppearanceHover_Fields) {
            packFloat(byteBuffer, appearanceHover.HoverHeightX);
            packFloat(byteBuffer, appearanceHover.HoverHeightY);
            packFloat(byteBuffer, appearanceHover.HoverHeightZ);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.Sender_Field.ID = unpackUUID(byteBuffer);
        this.Sender_Field.IsTrial = unpackBoolean(byteBuffer);
        this.ObjectData_Field.TextureEntry = unpackVariable(byteBuffer, 2);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            VisualParam visualParam = new VisualParam();
            visualParam.ParamValue = unpackByte(byteBuffer) & 255;
            this.VisualParam_Fields.add(visualParam);
        }
        int i3 = byteBuffer.get() & 255;
        for (int i4 = 0; i4 < i3; i4++) {
            AppearanceData appearanceData = new AppearanceData();
            appearanceData.AppearanceVersion = unpackByte(byteBuffer) & 255;
            appearanceData.CofVersion = unpackInt(byteBuffer);
            appearanceData.Flags = unpackInt(byteBuffer);
            this.AppearanceData_Fields.add(appearanceData);
        }
        /* BUILD 9.99: AppearanceHover, when present. A
         * short/truncated tail leaves the list empty,
         * which the consumer reads as "not sent". */
        if (byteBuffer.remaining() >= 1) {
            int i5 = byteBuffer.get() & 255;
            for (int i6 = 0; i6 < i5
                    && byteBuffer.remaining() >= 12; i6++) {
                AppearanceHover appearanceHover =
                        new AppearanceHover();
                appearanceHover.HoverHeightX =
                        unpackFloat(byteBuffer);
                appearanceHover.HoverHeightY =
                        unpackFloat(byteBuffer);
                appearanceHover.HoverHeightZ =
                        unpackFloat(byteBuffer);
                this.AppearanceHover_Fields.add(appearanceHover);
            }
        }
    }
}
