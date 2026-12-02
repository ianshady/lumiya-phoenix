package com.lumiyaviewer.lumiya.slproto.template;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: MessageTemplateSchema.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0016\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/template/FieldType;", "", "(Ljava/lang/String;I)V", "U8", "U16", "U32", "U64", "S8", "S16", "S32", "S64", "F32", "F64", "LLUUID", "BOOL", "LLVECTOR3", "LLVECTOR3D", "LLVECTOR4", "LLQUATERNION", "IPADDR", "IPPORT", "VARIABLE", "FIXED", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum FieldType {
    U8,
    U16,
    U32,
    U64,
    S8,
    S16,
    S32,
    S64,
    F32,
    F64,
    LLUUID,
    BOOL,
    LLVECTOR3,
    LLVECTOR3D,
    LLVECTOR4,
    LLQUATERNION,
    IPADDR,
    IPPORT,
    VARIABLE,
    FIXED;

    private static final /* synthetic */ FieldType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<FieldType> getEntries() {
        return $ENTRIES;
    }
}
