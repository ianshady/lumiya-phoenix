package com.lumiyaviewer.lumiya.ui.render;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: MoveControl.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0007\b\u0086\u0081\u0002\u0018\u0000 \u00072\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0007B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/MoveControl;", "", "(Ljava/lang/String;I)V", "Forward", "Backward", "Left", "Right", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum MoveControl {
    Forward,
    Backward,
    Left,
    Right;

    private static final /* synthetic */ MoveControl[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<MoveControl> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final MoveControl[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    /* JADX INFO: compiled from: MoveControl.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/MoveControl$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/ui/render/MoveControl;", "()[Lcom/lumiyaviewer/lumiya/ui/render/MoveControl;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final MoveControl[] valuesCustom() {
            return MoveControl.values();
        }
    }
}
