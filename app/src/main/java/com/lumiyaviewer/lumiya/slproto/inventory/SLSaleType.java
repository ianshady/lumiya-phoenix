package com.lumiyaviewer.lumiya.slproto.inventory;

import androidx.core.os.EnvironmentCompat;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLSaleType.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\n\b\u0086\u0081\u0002\u0018\u0000 \u000e2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000eB\u0017\b\u0012\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0007\u001a\u00020\u0005J\u0006\u0010\b\u001a\u00020\u0003R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000j\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\r¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLSaleType;", "", "typeCode", "", "stringCode", "", "(Ljava/lang/String;IILjava/lang/String;)V", "getStringCode", "getTypeCode", "FS_NOT", "FS_ORIGINAL", "FS_COPY", "FS_CONTENTS", "FS_UNKNOWN", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLSaleType {
    FS_NOT(0, "not"),
    FS_ORIGINAL(1, "orig"),
    FS_COPY(2, "copy"),
    FS_CONTENTS(3, "cntn"),
    FS_UNKNOWN(-1, EnvironmentCompat.MEDIA_UNKNOWN);

    private String stringCode;
    private int typeCode;
    private static final /* synthetic */ SLSaleType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final SLSaleType getByString(String str) {
        return INSTANCE.getByString(str);
    }

    @JvmStatic
    public static final SLSaleType getByType(int i) {
        return INSTANCE.getByType(i);
    }

    public static EnumEntries<SLSaleType> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final SLSaleType[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    SLSaleType(int typeCode, String stringCode) {
        this.stringCode = "";
        this.typeCode = typeCode;
        this.stringCode = stringCode;
    }

    public final String getStringCode() {
        return this.stringCode;
    }

    public final int getTypeCode() {
        return this.typeCode;
    }

    /* JADX INFO: compiled from: SLSaleType.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tH\u0007J\u0013\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00040\u000bH\u0007¢\u0006\u0002\u0010\f¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLSaleType$Companion;", "", "()V", "getByString", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLSaleType;", "str", "", "getByType", "i", "", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/inventory/SLSaleType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLSaleType getByString(String str) {
            Intrinsics.checkNotNullParameter(str, "str");
            for (SLSaleType saleType : valuesCustom()) {
                if (StringsKt.equals(saleType.stringCode, str, true)) {
                    return saleType;
                }
            }
            return SLSaleType.FS_UNKNOWN;
        }

        @JvmStatic
        public final SLSaleType getByType(int i) {
            for (SLSaleType saleType : valuesCustom()) {
                if (saleType.typeCode == i) {
                    return saleType;
                }
            }
            return SLSaleType.FS_UNKNOWN;
        }

        @JvmStatic
        public final SLSaleType[] valuesCustom() {
            return SLSaleType.values();
        }
    }
}
