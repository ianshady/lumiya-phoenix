package com.lumiyaviewer.lumiya.slproto.modules.mutelist;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: MuteType.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\n\b\u0086\u0081\u0002\u0018\u0000 \f2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\fB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000b¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;", "", "viewOrder", "", "(Ljava/lang/String;II)V", "getViewOrder", "()I", "BY_NAME", "AGENT", "OBJECT", "GROUP", "EXTERNAL", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum MuteType {
    BY_NAME(2),
    AGENT(0),
    OBJECT(1),
    GROUP(3),
    EXTERNAL(4);

    private final int viewOrder;
    private static final /* synthetic */ MuteType[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<MuteType> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final MuteType[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    MuteType(int viewOrder) {
        this.viewOrder = viewOrder;
    }

    public final int getViewOrder() {
        return this.viewOrder;
    }

    /* JADX INFO: compiled from: MuteType.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;", "()[Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final MuteType[] valuesCustom() {
            return MuteType.values();
        }
    }
}
