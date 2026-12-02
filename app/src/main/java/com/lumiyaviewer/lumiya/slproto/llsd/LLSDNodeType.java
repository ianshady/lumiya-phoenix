package com.lumiyaviewer.lumiya.slproto.llsd;

import androidx.constraintlayout.core.motion.utils.TypedValues;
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

/* JADX INFO: compiled from: LLSDNodeType.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0012\b\u0086\u0081\u0002\u0018\u0000 \u00142\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0014B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeType;", "", "tagName", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getTagName", "()Ljava/lang/String;", "llsdRoot", "llsdUndef", "llsdBoolean", "llsdInteger", "llsdDouble", "llsdUUID", "llsdString", "llsdDate", "llsdURI", "llsdBinary", "llsdArray", "llsdMap", "llsdKey", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum LLSDNodeType {
    llsdRoot("llsd"),
    llsdUndef("undef"),
    llsdBoolean(TypedValues.Custom.S_BOOLEAN),
    llsdInteger(TypedValues.Custom.S_INT),
    llsdDouble("real"),
    llsdUUID("uuid"),
    llsdString(TypedValues.Custom.S_STRING),
    llsdDate("date"),
    llsdURI("uri"),
    llsdBinary("binary"),
    llsdArray("array"),
    llsdMap("map"),
    llsdKey("key");

    private static final Map<String, LLSDNodeType> tagMap;
    private final String tagName;
    private static final /* synthetic */ LLSDNodeType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final LLSDNodeType byTag(String str) {
        return INSTANCE.byTag(str);
    }

    public static EnumEntries<LLSDNodeType> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final LLSDNodeType[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    LLSDNodeType(String tagName) {
        this.tagName = tagName;
    }

    public final String getTagName() {
        return this.tagName;
    }

    static {
        LLSDNodeType[] lLSDNodeTypeArrValues = values();
        int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(lLSDNodeTypeArrValues.length), 16);
        Map destination$iv$iv = new LinkedHashMap(capacity$iv);
        for (LLSDNodeType lLSDNodeType : lLSDNodeTypeArrValues) {
            destination$iv$iv.put(lLSDNodeType.tagName, lLSDNodeType);
        }
        tagMap = destination$iv$iv;
    }

    /* JADX INFO: compiled from: LLSDNodeType.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\u0005H\u0007J\u0013\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\nH\u0007¢\u0006\u0002\u0010\u000bR\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeType$Companion;", "", "()V", "tagMap", "", "", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeType;", "byTag", "str", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNodeType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LLSDNodeType byTag(String str) {
            Intrinsics.checkNotNullParameter(str, "str");
            return (LLSDNodeType) LLSDNodeType.tagMap.get(str);
        }

        @JvmStatic
        public final LLSDNodeType[] valuesCustom() {
            return LLSDNodeType.values();
        }
    }
}
