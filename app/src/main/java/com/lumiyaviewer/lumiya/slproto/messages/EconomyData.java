package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: EconomyData.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/EconomyData;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "Info_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/EconomyData$Info;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "Info", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class EconomyData extends SLMessage {
    public Info Info_Field = new Info();

    /* JADX INFO: compiled from: EconomyData.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0010\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/EconomyData$Info;", "", "()V", "EnergyEfficiency", "", "ObjectCapacity", "", "ObjectCount", "PriceEnergyUnit", "PriceGroupCreate", "PriceObjectClaim", "PriceObjectRent", "PriceObjectScaleFactor", "PriceParcelClaim", "PriceParcelClaimFactor", "PriceParcelRent", "PricePublicObjectDecay", "PricePublicObjectDelete", "PriceRentLight", "PriceUpload", "TeleportMinPrice", "TeleportPriceExponent", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Info {
        public float EnergyEfficiency;
        public int ObjectCapacity;
        public int ObjectCount;
        public int PriceEnergyUnit;
        public int PriceGroupCreate;
        public int PriceObjectClaim;
        public float PriceObjectRent;
        public float PriceObjectScaleFactor;
        public int PriceParcelClaim;
        public float PriceParcelClaimFactor;
        public int PriceParcelRent;
        public int PricePublicObjectDecay;
        public int PricePublicObjectDelete;
        public int PriceRentLight;
        public int PriceUpload;
        public int TeleportMinPrice;
        public float TeleportPriceExponent;
    }

    public EconomyData() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return 72;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleEconomyData(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put(Ascii.EM);
        packInt(byteBuffer, this.Info_Field.ObjectCapacity);
        packInt(byteBuffer, this.Info_Field.ObjectCount);
        packInt(byteBuffer, this.Info_Field.PriceEnergyUnit);
        packInt(byteBuffer, this.Info_Field.PriceObjectClaim);
        packInt(byteBuffer, this.Info_Field.PricePublicObjectDecay);
        packInt(byteBuffer, this.Info_Field.PricePublicObjectDelete);
        packInt(byteBuffer, this.Info_Field.PriceParcelClaim);
        packFloat(byteBuffer, this.Info_Field.PriceParcelClaimFactor);
        packInt(byteBuffer, this.Info_Field.PriceUpload);
        packInt(byteBuffer, this.Info_Field.PriceRentLight);
        packInt(byteBuffer, this.Info_Field.TeleportMinPrice);
        packFloat(byteBuffer, this.Info_Field.TeleportPriceExponent);
        packFloat(byteBuffer, this.Info_Field.EnergyEfficiency);
        packFloat(byteBuffer, this.Info_Field.PriceObjectRent);
        packFloat(byteBuffer, this.Info_Field.PriceObjectScaleFactor);
        packInt(byteBuffer, this.Info_Field.PriceParcelRent);
        packInt(byteBuffer, this.Info_Field.PriceGroupCreate);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.Info_Field.ObjectCapacity = unpackInt(byteBuffer);
        this.Info_Field.ObjectCount = unpackInt(byteBuffer);
        this.Info_Field.PriceEnergyUnit = unpackInt(byteBuffer);
        this.Info_Field.PriceObjectClaim = unpackInt(byteBuffer);
        this.Info_Field.PricePublicObjectDecay = unpackInt(byteBuffer);
        this.Info_Field.PricePublicObjectDelete = unpackInt(byteBuffer);
        this.Info_Field.PriceParcelClaim = unpackInt(byteBuffer);
        this.Info_Field.PriceParcelClaimFactor = unpackFloat(byteBuffer);
        this.Info_Field.PriceUpload = unpackInt(byteBuffer);
        this.Info_Field.PriceRentLight = unpackInt(byteBuffer);
        this.Info_Field.TeleportMinPrice = unpackInt(byteBuffer);
        this.Info_Field.TeleportPriceExponent = unpackFloat(byteBuffer);
        this.Info_Field.EnergyEfficiency = unpackFloat(byteBuffer);
        this.Info_Field.PriceObjectRent = unpackFloat(byteBuffer);
        this.Info_Field.PriceObjectScaleFactor = unpackFloat(byteBuffer);
        this.Info_Field.PriceParcelRent = unpackInt(byteBuffer);
        this.Info_Field.PriceGroupCreate = unpackInt(byteBuffer);
    }
}
