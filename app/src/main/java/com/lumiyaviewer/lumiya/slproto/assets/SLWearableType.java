package com.lumiyaviewer.lumiya.slproto.assets;

import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLWearableType.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0019\b\u0086\u0081\u0002\u0018\u0000 !2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001!B'\b\u0012\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0006\u0010\f\u001a\u00020\u0005J\u0006\u0010\r\u001a\u00020\u0007J\u0006\u0010\u000e\u001a\u00020\tJ\u0006\u0010\u000f\u001a\u00020\u0003J\u0006\u0010\u0010\u001a\u00020\u0007R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b ¨\u0006\""}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "", "typeCode", "", "assetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "isCritical", "", "name", "", "(Ljava/lang/String;IILcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;ZLjava/lang/String;)V", "nameValue", "getAssetType", "getIsCritical", "getName", "getTypeCode", "isBodyPart", "WT_SHAPE", "WT_SKIN", "WT_HAIR", "WT_EYES", "WT_SHIRT", "WT_PANTS", "WT_SHOES", "WT_SOCKS", "WT_JACKET", "WT_GLOVES", "WT_UNDERSHIRT", "WT_UNDERPANTS", "WT_SKIRT", "WT_ALPHA", "WT_TATTOO", "WT_PHYSICS", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLWearableType {
    WT_SHAPE(0, SLAssetType.AT_BODYPART, true, "Shape"),
    WT_SKIN(1, SLAssetType.AT_BODYPART, true, "Skin"),
    WT_HAIR(2, SLAssetType.AT_BODYPART, false, "Hair"),
    WT_EYES(3, SLAssetType.AT_BODYPART, false, "Eyes"),
    WT_SHIRT(4, SLAssetType.AT_CLOTHING, false, "Shirt"),
    WT_PANTS(5, SLAssetType.AT_CLOTHING, false, "Pants"),
    WT_SHOES(6, SLAssetType.AT_CLOTHING, false, "Shoes"),
    WT_SOCKS(7, SLAssetType.AT_CLOTHING, false, "Socks"),
    WT_JACKET(8, SLAssetType.AT_CLOTHING, false, "Jacket"),
    WT_GLOVES(9, SLAssetType.AT_CLOTHING, false, "Gloves"),
    WT_UNDERSHIRT(10, SLAssetType.AT_CLOTHING, false, "Undershirt"),
    WT_UNDERPANTS(11, SLAssetType.AT_CLOTHING, false, "Underpants"),
    WT_SKIRT(12, SLAssetType.AT_CLOTHING, false, "Skirt"),
    WT_ALPHA(13, SLAssetType.AT_CLOTHING, false, "Alpha"),
    WT_TATTOO(14, SLAssetType.AT_CLOTHING, false, "Tattoo"),
    WT_PHYSICS(15, SLAssetType.AT_CLOTHING, false, "Physics");

    private SLAssetType assetType;
    private boolean isCritical;
    private String nameValue;
    private int typeCode;
    private static final /* synthetic */ SLWearableType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final SLWearableType getByCode(int i) {
        return INSTANCE.getByCode(i);
    }

    public static EnumEntries<SLWearableType> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final SLWearableType[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    SLWearableType(int typeCode, SLAssetType assetType, boolean isCritical, String name) {
        this.nameValue = "";
        this.typeCode = typeCode;
        this.assetType = assetType;
        this.isCritical = isCritical;
        this.nameValue = name;
    }

    public final SLAssetType getAssetType() {
        SLAssetType sLAssetType = this.assetType;
        Intrinsics.checkNotNull(sLAssetType);
        return sLAssetType;
    }

    public final boolean getIsCritical() {
        return this.isCritical;
    }

    /* JADX INFO: renamed from: getName, reason: from getter */
    public final String getNameValue() {
        return this.nameValue;
    }

    public final int getTypeCode() {
        return this.typeCode;
    }

    public final boolean isBodyPart() {
        return this.assetType == SLAssetType.AT_BODYPART;
    }

    /* JADX INFO: compiled from: SLWearableType.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0013\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00040\bH\u0007¢\u0006\u0002\u0010\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType$Companion;", "", "()V", "getByCode", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "i", "", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLWearableType getByCode(int i) {
            for (SLWearableType wearableType : valuesCustom()) {
                if (wearableType.typeCode == i) {
                    return wearableType;
                }
            }
            return null;
        }

        @JvmStatic
        public final SLWearableType[] valuesCustom() {
            return SLWearableType.values();
        }
    }
}
