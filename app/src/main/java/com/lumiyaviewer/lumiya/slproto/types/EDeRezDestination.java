package com.lumiyaviewer.lumiya.slproto.types;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: EDeRezDestination.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u0010\b\u0086\u0081\u0002\u0018\u0000 \u00122\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0012B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;", "", "code", "", "(Ljava/lang/String;II)V", "getCode", "()I", "DRD_SAVE_INTO_AGENT_INVENTORY", "DRD_ACQUIRE_TO_AGENT_INVENTORY", "DRD_SAVE_INTO_TASK_INVENTORY", "DRD_ATTACHMENT", "DRD_TAKE_INTO_AGENT_INVENTORY", "DRD_FORCE_TO_GOD_INVENTORY", "DRD_TRASH", "DRD_ATTACHMENT_TO_INV", "DRD_ATTACHMENT_EXISTS", "DRD_RETURN_TO_OWNER", "DRD_RETURN_TO_LAST_OWNER", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum EDeRezDestination {
    DRD_SAVE_INTO_AGENT_INVENTORY(0),
    DRD_ACQUIRE_TO_AGENT_INVENTORY(1),
    DRD_SAVE_INTO_TASK_INVENTORY(2),
    DRD_ATTACHMENT(3),
    DRD_TAKE_INTO_AGENT_INVENTORY(4),
    DRD_FORCE_TO_GOD_INVENTORY(5),
    DRD_TRASH(6),
    DRD_ATTACHMENT_TO_INV(7),
    DRD_ATTACHMENT_EXISTS(8),
    DRD_RETURN_TO_OWNER(9),
    DRD_RETURN_TO_LAST_OWNER(10);

    private final int code;
    private static final /* synthetic */ EDeRezDestination[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<EDeRezDestination> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final EDeRezDestination[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    EDeRezDestination(int code) {
        this.code = code;
    }

    public final int getCode() {
        return this.code;
    }

    /* JADX INFO: compiled from: EDeRezDestination.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;", "()[Lcom/lumiyaviewer/lumiya/slproto/types/EDeRezDestination;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final EDeRezDestination[] valuesCustom() {
            return EDeRezDestination.values();
        }
    }
}
