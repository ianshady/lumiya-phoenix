package com.lumiyaviewer.lumiya.slproto.inventory;

import androidx.core.os.EnvironmentCompat;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SLInventoryType.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u001b\b\u0086\u0081\u0002\u0018\u0000 \u001f2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u001fB\u001f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001e¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType;", "", "typeCode", "", "stringCode", "", "readableName", "(Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;)V", "getReadableName", "()Ljava/lang/String;", "getStringCode", "getTypeCode", "()I", "IT_TEXTURE", "IT_SOUND", "IT_CALLINGCARD", "IT_LANDMARK", "IT_OBJECT", "IT_NOTECARD", "IT_CATEGORY", "IT_ROOT_CATEGORY", "IT_LSL", "IT_TRASH", "IT_SNAPSHOT", "IT_ATTACHMENT", "IT_WEARABLE", "IT_ANIMATION", "IT_GESTURE", "IT_MESH", "IT_WIDGET", "IT_UNKNOWN", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLInventoryType {
    IT_TEXTURE(0, "texture", "Texture"),
    IT_SOUND(1, "sound", "Sound"),
    IT_CALLINGCARD(2, "callcard", "Calling card"),
    IT_LANDMARK(3, "landmark", "Landmark"),
    IT_OBJECT(6, "object", "Object"),
    IT_NOTECARD(7, "notecard", "Note card"),
    IT_CATEGORY(8, "category", "Folder"),
    IT_ROOT_CATEGORY(9, "root", "Root folder"),
    IT_LSL(10, "script", "Script"),
    IT_TRASH(14, "trash", "Trash"),
    IT_SNAPSHOT(15, "snapshot", "Snapshot"),
    IT_ATTACHMENT(17, "attach", "Attachment"),
    IT_WEARABLE(18, "wearable", "Wearable"),
    IT_ANIMATION(19, "animation", "Animation"),
    IT_GESTURE(20, "gesture", "Gesture"),
    IT_MESH(22, "mesh", "Mesh"),
    IT_WIDGET(23, "widget", "Widget"),
    IT_UNKNOWN(-1, EnvironmentCompat.MEDIA_UNKNOWN, "Unknown");

    private static final Map<String, SLInventoryType> tagMap;
    private final String readableName;
    private final String stringCode;
    private final int typeCode;
    private static final /* synthetic */ SLInventoryType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final SLInventoryType getByString(String str) {
        return INSTANCE.getByString(str);
    }

    @JvmStatic
    public static final SLInventoryType getByType(int i) {
        return INSTANCE.getByType(i);
    }

    public static EnumEntries<SLInventoryType> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final SLInventoryType[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    SLInventoryType(int typeCode, String stringCode, String readableName) {
        this.typeCode = typeCode;
        this.stringCode = stringCode;
        this.readableName = readableName;
    }

    public final String getReadableName() {
        return this.readableName;
    }

    public final String getStringCode() {
        return this.stringCode;
    }

    public final int getTypeCode() {
        return this.typeCode;
    }

    static {
        SLInventoryType[] sLInventoryTypeArrValues = values();
        int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(sLInventoryTypeArrValues.length), 16);
        Map destination$iv$iv = new LinkedHashMap(capacity$iv);
        for (SLInventoryType sLInventoryType : sLInventoryTypeArrValues) {
            destination$iv$iv.put(sLInventoryType.stringCode, sLInventoryType);
        }
        tagMap = destination$iv$iv;
    }

    /* JADX INFO: compiled from: SLInventoryType.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0005H\u0007J\u0010\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u000bH\u0007J\u0013\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00060\rH\u0007¢\u0006\u0002\u0010\u000eR\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType;", "getByString", "str", "getByType", "i", "", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLInventoryType getByString(String str) {
            Intrinsics.checkNotNullParameter(str, "str");
            SLInventoryType sLInventoryType = (SLInventoryType) SLInventoryType.tagMap.get(str);
            return sLInventoryType == null ? SLInventoryType.IT_UNKNOWN : sLInventoryType;
        }

        @JvmStatic
        public final SLInventoryType getByType(int i) {
            for (SLInventoryType inventoryType : SLInventoryType.values()) {
                if (inventoryType.getTypeCode() == i) {
                    return inventoryType;
                }
            }
            return SLInventoryType.IT_UNKNOWN;
        }

        @JvmStatic
        public final SLInventoryType[] valuesCustom() {
            return SLInventoryType.values();
        }
    }
}
