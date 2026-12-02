package com.lumiyaviewer.lumiya.slproto.baker;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SLAvatarGlobalColor.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0007\b\u0086\u0081\u0002\u0018\u0000 \t2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\tB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/SLAvatarGlobalColor;", "", "paramIDs", "", "(Ljava/lang/String;I[I)V", "getParamIDs", "skin_color", "hair_color", "eye_color", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLAvatarGlobalColor {
    skin_color(new int[]{111, 110, 108}),
    hair_color(new int[]{114, 113, 115, 112}),
    eye_color(new int[]{99, 98});

    private final int[] paramIDs;
    private static final /* synthetic */ SLAvatarGlobalColor[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<SLAvatarGlobalColor> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final SLAvatarGlobalColor[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    SLAvatarGlobalColor(int[] paramIDs) {
        this.paramIDs = paramIDs;
    }

    public final int[] getParamIDs() {
        return this.paramIDs;
    }

    /* JADX INFO: compiled from: SLAvatarGlobalColor.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/SLAvatarGlobalColor$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/baker/SLAvatarGlobalColor;", "()[Lcom/lumiyaviewer/lumiya/slproto/baker/SLAvatarGlobalColor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLAvatarGlobalColor[] valuesCustom() {
            return SLAvatarGlobalColor.values();
        }
    }
}
