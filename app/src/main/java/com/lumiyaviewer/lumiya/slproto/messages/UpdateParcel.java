package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.nio.ByteBuffer;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UpdateParcel.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u000fB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/UpdateParcel;", "Lcom/lumiyaviewer/lumiya/slproto/SLMessage;", "()V", "ParcelData_Field", "Lcom/lumiyaviewer/lumiya/slproto/messages/UpdateParcel$ParcelData;", "CalcPayloadSize", "", "Handle", "", "messageHandler", "Lcom/lumiyaviewer/lumiya/slproto/messages/SLMessageHandler;", "PackPayload", "byteBuffer", "Ljava/nio/ByteBuffer;", "UnpackPayload", "ParcelData", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UpdateParcel extends SLMessage {
    public ParcelData ParcelData_Field = new ParcelData();

    /* JADX INFO: compiled from: UpdateParcel.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\b\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\u0004\u0018\u00010\f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00158\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001a\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001b\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u001d\u001a\u0004\u0018\u00010\u001e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/messages/UpdateParcel$ParcelData;", "", "()V", "ActualArea", "", "AllowPublish", "", "AuthorizedBuyerID", "Ljava/util/UUID;", "BillableArea", "Category", "Description", "", "GroupOwned", "IsForSale", "MaturePublish", "MusicURL", "Name", "OwnerID", "ParcelID", "RegionHandle", "", "RegionX", "", "RegionY", "SalePrice", "ShowDir", "SnapshotID", "Status", "UserLocation", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class ParcelData {
        public int ActualArea;
        public boolean AllowPublish;
        public UUID AuthorizedBuyerID;
        public int BillableArea;
        public int Category;
        public byte[] Description;
        public boolean GroupOwned;
        public boolean IsForSale;
        public boolean MaturePublish;
        public byte[] MusicURL;
        public byte[] Name;
        public UUID OwnerID;
        public UUID ParcelID;
        public long RegionHandle;
        public float RegionX;
        public float RegionY;
        public int SalePrice;
        public boolean ShowDir;
        public UUID SnapshotID;
        public int Status;
        public LLVector3 UserLocation;
    }

    public UpdateParcel() {
        setZeroCoded(true);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        byte[] bArr = this.ParcelData_Field.Name;
        Intrinsics.checkNotNull(bArr);
        int length = bArr.length + 43 + 1;
        byte[] bArr2 = this.ParcelData_Field.Description;
        Intrinsics.checkNotNull(bArr2);
        int length2 = length + bArr2.length + 1;
        byte[] bArr3 = this.ParcelData_Field.MusicURL;
        Intrinsics.checkNotNull(bArr3);
        return length2 + bArr3.length + 4 + 4 + 4 + 4 + 1 + 1 + 1 + 16 + 12 + 4 + 16 + 1 + 1 + 4;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleUpdateParcel(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.putShort((short) -1);
        byteBuffer.put((byte) 0);
        byteBuffer.put((byte) -35);
        packUUID(byteBuffer, this.ParcelData_Field.ParcelID);
        packLong(byteBuffer, this.ParcelData_Field.RegionHandle);
        packUUID(byteBuffer, this.ParcelData_Field.OwnerID);
        packBoolean(byteBuffer, this.ParcelData_Field.GroupOwned);
        packByte(byteBuffer, (byte) this.ParcelData_Field.Status);
        packVariable(byteBuffer, this.ParcelData_Field.Name, 1);
        packVariable(byteBuffer, this.ParcelData_Field.Description, 1);
        packVariable(byteBuffer, this.ParcelData_Field.MusicURL, 1);
        packFloat(byteBuffer, this.ParcelData_Field.RegionX);
        packFloat(byteBuffer, this.ParcelData_Field.RegionY);
        packInt(byteBuffer, this.ParcelData_Field.ActualArea);
        packInt(byteBuffer, this.ParcelData_Field.BillableArea);
        packBoolean(byteBuffer, this.ParcelData_Field.ShowDir);
        packBoolean(byteBuffer, this.ParcelData_Field.IsForSale);
        packByte(byteBuffer, (byte) this.ParcelData_Field.Category);
        packUUID(byteBuffer, this.ParcelData_Field.SnapshotID);
        packLLVector3(byteBuffer, this.ParcelData_Field.UserLocation);
        packInt(byteBuffer, this.ParcelData_Field.SalePrice);
        packUUID(byteBuffer, this.ParcelData_Field.AuthorizedBuyerID);
        packBoolean(byteBuffer, this.ParcelData_Field.AllowPublish);
        packBoolean(byteBuffer, this.ParcelData_Field.MaturePublish);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.ParcelData_Field.ParcelID = unpackUUID(byteBuffer);
        this.ParcelData_Field.RegionHandle = unpackLong(byteBuffer);
        this.ParcelData_Field.OwnerID = unpackUUID(byteBuffer);
        this.ParcelData_Field.GroupOwned = unpackBoolean(byteBuffer);
        this.ParcelData_Field.Status = unpackByte(byteBuffer) & 255;
        this.ParcelData_Field.Name = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.Description = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.MusicURL = unpackVariable(byteBuffer, 1);
        this.ParcelData_Field.RegionX = unpackFloat(byteBuffer);
        this.ParcelData_Field.RegionY = unpackFloat(byteBuffer);
        this.ParcelData_Field.ActualArea = unpackInt(byteBuffer);
        this.ParcelData_Field.BillableArea = unpackInt(byteBuffer);
        this.ParcelData_Field.ShowDir = unpackBoolean(byteBuffer);
        this.ParcelData_Field.IsForSale = unpackBoolean(byteBuffer);
        this.ParcelData_Field.Category = unpackByte(byteBuffer) & 255;
        this.ParcelData_Field.SnapshotID = unpackUUID(byteBuffer);
        this.ParcelData_Field.UserLocation = unpackLLVector3(byteBuffer);
        this.ParcelData_Field.SalePrice = unpackInt(byteBuffer);
        this.ParcelData_Field.AuthorizedBuyerID = unpackUUID(byteBuffer);
        this.ParcelData_Field.AllowPublish = unpackBoolean(byteBuffer);
        this.ParcelData_Field.MaturePublish = unpackBoolean(byteBuffer);
    }
}
