package com.lumiyaviewer.lumiya.slproto.messages;

import com.google.common.base.Ascii;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ParcelProperties.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0011\u0012B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelProperties;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "AgeVerificationBlock_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelProperties$AgeVerificationBlock;", "ParcelData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelProperties$ParcelData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "AgeVerificationBlock", "ParcelData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ParcelProperties extends SLMessage {
    public AgeVerificationBlock AgeVerificationBlock_Field;
    public ParcelData ParcelData_Field;

    /* JADX INFO: compiled from: ParcelProperties.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelProperties$AgeVerificationBlock;", "", "()V", "RegionDenyAgeUnverified", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class AgeVerificationBlock {
        public boolean RegionDenyAgeUnverified;
    }

    /* JADX INFO: compiled from: ParcelProperties.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0002\b\u000f\n\u0002\u0010\u0007\n\u0002\b\u0016\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0017\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0019\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001b\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001c\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001d\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001e\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010 \u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\"\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010#\u001a\u00020$8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010%\u001a\u00020$8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010&\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010'\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010(\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010)\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010*\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010+\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010,\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010-\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010.\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010/\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00100\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00101\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00102\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00103\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00104\u001a\u00020\u00148\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00105\u001a\u0004\u0018\u00010\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00106\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u00107\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00108\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u00109\u001a\u0004\u0018\u00010\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006:"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/ParcelProperties$ParcelData;", "", "()V", "AABBMax", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "AABBMin", "Area", "", "AuctionID", "AuthBuyerID", "Ljava/util/UUID;", "Bitmap", "", "Category", "ClaimDate", "ClaimPrice", "Desc", "GroupID", "GroupPrims", "IsGroupOwned", "", "LandingType", "LocalID", "MaxPrims", "MediaAutoScale", "MediaID", "MediaURL", "MusicURL", "Name", "OtherCleanTime", "OtherCount", "OtherPrims", "OwnerID", "OwnerPrims", "ParcelFlags", "ParcelPrimBonus", "", "PassHours", "PassPrice", "PublicCount", "RegionDenyAnonymous", "RegionDenyIdentified", "RegionDenyTransacted", "RegionPushOverride", "RentPrice", "RequestResult", "SalePrice", "SelectedPrims", "SelfCount", "SequenceID", "SimWideMaxPrims", "SimWideTotalPrims", "SnapSelection", "SnapshotID", "Status", "TotalPrims", "UserLocation", "UserLookAt", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ParcelData {
        public LLVector3 AABBMax;
        public LLVector3 AABBMin;
        public int Area;
        public int AuctionID;
        public UUID AuthBuyerID;
        public byte[] Bitmap;
        public int Category;
        public int ClaimDate;
        public int ClaimPrice;
        public byte[] Desc;
        public UUID GroupID;
        public int GroupPrims;
        public boolean IsGroupOwned;
        public int LandingType;
        public int LocalID;
        public int MaxPrims;
        public int MediaAutoScale;
        public UUID MediaID;
        public byte[] MediaURL;
        public byte[] MusicURL;
        public byte[] Name;
        public int OtherCleanTime;
        public int OtherCount;
        public int OtherPrims;
        public UUID OwnerID;
        public int OwnerPrims;
        public int ParcelFlags;
        public float ParcelPrimBonus;
        public float PassHours;
        public int PassPrice;
        public int PublicCount;
        public boolean RegionDenyAnonymous;
        public boolean RegionDenyIdentified;
        public boolean RegionDenyTransacted;
        public boolean RegionPushOverride;
        public int RentPrice;
        public int RequestResult;
        public int SalePrice;
        public int SelectedPrims;
        public int SelfCount;
        public int SequenceID;
        public int SimWideMaxPrims;
        public int SimWideTotalPrims;
        public boolean SnapSelection;
        public UUID SnapshotID;
        public int Status;
        public int TotalPrims;
        public LLVector3 UserLocation;
        public LLVector3 UserLookAt;
    }

    public ParcelProperties() {
        this.AgeVerificationBlock_Field = new AgeVerificationBlock();
        this.ParcelData_Field = new ParcelData();
        setZeroCoded(true);
        this.ParcelData_Field = new ParcelData();
        this.AgeVerificationBlock_Field = new AgeVerificationBlock();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.ParcelData_Field.Bitmap;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 84 + 4 + 1 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 4 + 1;
        byte[] bArr2 = this.ParcelData_Field.Name;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1;
        byte[] bArr3 = this.ParcelData_Field.Desc;
        Intrinsics.checkNotNull(bArr3);
        int length3 = length2 + bArr3.length + 1;
        byte[] bArr4 = this.ParcelData_Field.MusicURL;
        Intrinsics.checkNotNull(bArr4);
        int length4 = length3 + bArr4.length + 1;
        byte[] bArr5 = this.ParcelData_Field.MediaURL;
        Intrinsics.checkNotNull(bArr5);
        return length4 + bArr5.length + 16 + 1 + 16 + 4 + 4 + 1 + 16 + 16 + 12 + 12 + 1 + 1 + 1 + 1 + 1 + 1 + 1;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleParcelProperties(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put(Ascii.ETB);
        packInt(byteBuffer, this.ParcelData_Field.RequestResult);
        packInt(byteBuffer, this.ParcelData_Field.SequenceID);
        packBoolean(byteBuffer, this.ParcelData_Field.SnapSelection);
        packInt(byteBuffer, this.ParcelData_Field.SelfCount);
        packInt(byteBuffer, this.ParcelData_Field.OtherCount);
        packInt(byteBuffer, this.ParcelData_Field.PublicCount);
        packInt(byteBuffer, this.ParcelData_Field.LocalID);
        packUUID(byteBuffer, this.ParcelData_Field.OwnerID);
        packBoolean(byteBuffer, this.ParcelData_Field.IsGroupOwned);
        packInt(byteBuffer, this.ParcelData_Field.AuctionID);
        packInt(byteBuffer, this.ParcelData_Field.ClaimDate);
        packInt(byteBuffer, this.ParcelData_Field.ClaimPrice);
        packInt(byteBuffer, this.ParcelData_Field.RentPrice);
        packLLVector3(byteBuffer, this.ParcelData_Field.AABBMin);
        packLLVector3(byteBuffer, this.ParcelData_Field.AABBMax);
        packVariable(byteBuffer, this.ParcelData_Field.Bitmap, 2);
        packInt(byteBuffer, this.ParcelData_Field.Area);
        packByte(byteBuffer, (byte) this.ParcelData_Field.Status);
        packInt(byteBuffer, this.ParcelData_Field.SimWideMaxPrims);
        packInt(byteBuffer, this.ParcelData_Field.SimWideTotalPrims);
        packInt(byteBuffer, this.ParcelData_Field.MaxPrims);
        packInt(byteBuffer, this.ParcelData_Field.TotalPrims);
        packInt(byteBuffer, this.ParcelData_Field.OwnerPrims);
        packInt(byteBuffer, this.ParcelData_Field.GroupPrims);
        packInt(byteBuffer, this.ParcelData_Field.OtherPrims);
        packInt(byteBuffer, this.ParcelData_Field.SelectedPrims);
        packFloat(byteBuffer, this.ParcelData_Field.ParcelPrimBonus);
        packInt(byteBuffer, this.ParcelData_Field.OtherCleanTime);
        packInt(byteBuffer, this.ParcelData_Field.ParcelFlags);
        packInt(byteBuffer, this.ParcelData_Field.SalePrice);
        packVariable(byteBuffer, this.ParcelData_Field.Name, 1);
        packVariable(byteBuffer, this.ParcelData_Field.Desc, 1);
        packVariable(byteBuffer, this.ParcelData_Field.MusicURL, 1);
        packVariable(byteBuffer, this.ParcelData_Field.MediaURL, 1);
        packUUID(byteBuffer, this.ParcelData_Field.MediaID);
        packByte(byteBuffer, (byte) this.ParcelData_Field.MediaAutoScale);
        packUUID(byteBuffer, this.ParcelData_Field.GroupID);
        packInt(byteBuffer, this.ParcelData_Field.PassPrice);
        packFloat(byteBuffer, this.ParcelData_Field.PassHours);
        packByte(byteBuffer, (byte) this.ParcelData_Field.Category);
        packUUID(byteBuffer, this.ParcelData_Field.AuthBuyerID);
        packUUID(byteBuffer, this.ParcelData_Field.SnapshotID);
        packLLVector3(byteBuffer, this.ParcelData_Field.UserLocation);
        packLLVector3(byteBuffer, this.ParcelData_Field.UserLookAt);
        packByte(byteBuffer, (byte) this.ParcelData_Field.LandingType);
        packBoolean(byteBuffer, this.ParcelData_Field.RegionPushOverride);
        packBoolean(byteBuffer, this.ParcelData_Field.RegionDenyAnonymous);
        packBoolean(byteBuffer, this.ParcelData_Field.RegionDenyIdentified);
        packBoolean(byteBuffer, this.ParcelData_Field.RegionDenyTransacted);
        packBoolean(byteBuffer, this.AgeVerificationBlock_Field.RegionDenyAgeUnverified);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.ParcelData_Field.RequestResult = unpackInt(byteBuffer);
        this.ParcelData_Field.SequenceID = unpackInt(byteBuffer);
        this.ParcelData_Field.SnapSelection = unpackBoolean(byteBuffer);
        this.ParcelData_Field.SelfCount = unpackInt(byteBuffer);
        this.ParcelData_Field.OtherCount = unpackInt(byteBuffer);
        this.ParcelData_Field.PublicCount = unpackInt(byteBuffer);
        this.ParcelData_Field.LocalID = unpackInt(byteBuffer);
        this.ParcelData_Field.OwnerID = unpackUUID(byteBuffer);
        this.ParcelData_Field.IsGroupOwned = unpackBoolean(byteBuffer);
        this.ParcelData_Field.AuctionID = unpackInt(byteBuffer);
        this.ParcelData_Field.ClaimDate = unpackInt(byteBuffer);
        this.ParcelData_Field.ClaimPrice = unpackInt(byteBuffer);
        this.ParcelData_Field.RentPrice = unpackInt(byteBuffer);
        this.ParcelData_Field.AABBMin = unpackLLVector3(byteBuffer);
        this.ParcelData_Field.AABBMax = unpackLLVector3(byteBuffer);
        this.ParcelData_Field.Bitmap = unpackVariable(byteBuffer, 2);
        this.ParcelData_Field.Area = unpackInt(byteBuffer);
        this.ParcelData_Field.Status = unpackByte(byteBuffer) & 255;
        this.ParcelData_Field.SimWideMaxPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.SimWideTotalPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.MaxPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.TotalPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.OwnerPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.GroupPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.OtherPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.SelectedPrims = unpackInt(byteBuffer);
        this.ParcelData_Field.ParcelPrimBonus = unpackFloat(byteBuffer);
        this.ParcelData_Field.OtherCleanTime = unpackInt(byteBuffer);
        this.ParcelData_Field.ParcelFlags = unpackInt(byteBuffer);
        this.ParcelData_Field.SalePrice = unpackInt(byteBuffer);
        this.ParcelData_Field.Name = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.Desc = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.MusicURL = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.MediaURL = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.MediaID = unpackUUID(byteBuffer);
        this.ParcelData_Field.MediaAutoScale = unpackByte(byteBuffer) & 255;
        this.ParcelData_Field.GroupID = unpackUUID(byteBuffer);
        this.ParcelData_Field.PassPrice = unpackInt(byteBuffer);
        this.ParcelData_Field.PassHours = unpackFloat(byteBuffer);
        this.ParcelData_Field.Category = unpackByte(byteBuffer) & 255;
        this.ParcelData_Field.AuthBuyerID = unpackUUID(byteBuffer);
        this.ParcelData_Field.SnapshotID = unpackUUID(byteBuffer);
        this.ParcelData_Field.UserLocation = unpackLLVector3(byteBuffer);
        this.ParcelData_Field.UserLookAt = unpackLLVector3(byteBuffer);
        this.ParcelData_Field.LandingType = unpackByte(byteBuffer) & 255;
        this.ParcelData_Field.RegionPushOverride = unpackBoolean(byteBuffer);
        this.ParcelData_Field.RegionDenyAnonymous = unpackBoolean(byteBuffer);
        this.ParcelData_Field.RegionDenyIdentified = unpackBoolean(byteBuffer);
        this.ParcelData_Field.RegionDenyTransacted = unpackBoolean(byteBuffer);
        this.AgeVerificationBlock_Field.RegionDenyAgeUnverified = unpackBoolean(byteBuffer);
    }
}
