package com.lumiyaviewer.lumiya.ui.inventory;

import android.os.Parcel;
import android.os.Parcelable;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventorySaveInfo.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\b\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u001c2\u00020\u0001:\u0002\u001c\u001dB\u000f\b\u0014\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B=\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r\u0012\u0006\u0010\u000e\u001a\u00020\u000f¢\u0006\u0002\u0010\u0010J\b\u0010\u0017\u001a\u00020\u0018H\u0016J\u0018\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u001b\u001a\u00020\u0018H\u0016R\u0012\u0010\u0011\u001a\u0004\u0018\u00010\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u00020\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo;", "Landroid/os/Parcelable;", "parcel", "Landroid/os/Parcel;", "(Landroid/os/Parcel;)V", "inventorySaveType", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo$InventorySaveType;", "uuid", "Ljava/util/UUID;", "str", "", "uuid2", "sLAssetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "j", "", "(Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo$InventorySaveType;Ljava/util/UUID;Ljava/lang/String;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;J)V", "assetType", "inventoryOfferMessageId", "notecardUUID", "saveItemName", "saveItemUUID", "saveType", "describeContents", "", "writeToParcel", "", "i", "Companion", "InventorySaveType", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventorySaveInfo implements Parcelable {
    public final SLAssetType assetType;
    public final long inventoryOfferMessageId;
    public final UUID notecardUUID;
    public final String saveItemName;
    public final UUID saveItemUUID;
    public final InventorySaveType saveType;
    public static final Parcelable.Creator<InventorySaveInfo> CREATOR = new Parcelable.Creator<InventorySaveInfo>() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventorySaveInfo$Companion$CREATOR$1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InventorySaveInfo createFromParcel(Parcel parcel) {
            Intrinsics.checkNotNullParameter(parcel, "parcel");
            return new InventorySaveInfo(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public InventorySaveInfo[] newArray(int i) {
            return new InventorySaveInfo[i];
        }
    };

    /* JADX INFO: compiled from: InventorySaveInfo.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u0000 \u00052\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0005B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo$InventorySaveType;", "", "(Ljava/lang/String;I)V", "NotecardItem", "InventoryOffer", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum InventorySaveType {
        NotecardItem,
        InventoryOffer;

        private static final /* synthetic */ InventorySaveType[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<InventorySaveType> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final InventorySaveType[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: InventorySaveInfo.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo$InventorySaveType$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo$InventorySaveType;", "()[Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo$InventorySaveType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final InventorySaveType[] valuesCustom() {
                return InventorySaveType.values();
            }
        }
    }

    protected InventorySaveInfo(Parcel parcel) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        this.saveType = InventorySaveType.INSTANCE.valuesCustom()[parcel.readInt()];
        if (parcel.readByte() != 0) {
            this.saveItemUUID = UUID.fromString(parcel.readString());
        } else {
            this.saveItemUUID = null;
        }
        String string = parcel.readString();
        this.saveItemName = string == null ? "" : string;
        if (parcel.readByte() != 0) {
            this.notecardUUID = UUID.fromString(parcel.readString());
        } else {
            this.notecardUUID = null;
        }
        if (parcel.readByte() != 0) {
            this.assetType = SLAssetType.INSTANCE.getByType(parcel.readInt());
        } else {
            this.assetType = null;
        }
        this.inventoryOfferMessageId = parcel.readLong();
    }

    public InventorySaveInfo(InventorySaveType inventorySaveType, UUID uuid, String str, UUID uuid2, SLAssetType sLAssetType, long j) {
        Intrinsics.checkNotNullParameter(inventorySaveType, "inventorySaveType");
        Intrinsics.checkNotNullParameter(str, "str");
        this.saveType = inventorySaveType;
        this.saveItemUUID = uuid;
        this.saveItemName = str;
        this.notecardUUID = uuid2;
        this.assetType = sLAssetType;
        this.inventoryOfferMessageId = j;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Intrinsics.checkNotNullParameter(parcel, "parcel");
        parcel.writeInt(this.saveType.ordinal());
        if (this.saveItemUUID != null) {
            parcel.writeByte((byte) 1);
            parcel.writeString(this.saveItemUUID.toString());
        } else {
            parcel.writeByte((byte) 0);
        }
        parcel.writeString(this.saveItemName);
        if (this.notecardUUID != null) {
            parcel.writeByte((byte) 1);
            parcel.writeString(this.notecardUUID.toString());
        } else {
            parcel.writeByte((byte) 0);
        }
        if (this.assetType != null) {
            parcel.writeByte((byte) 1);
            parcel.writeInt(this.assetType.getTypeCode());
        } else {
            parcel.writeByte((byte) 0);
        }
        parcel.writeLong(this.inventoryOfferMessageId);
    }
}
