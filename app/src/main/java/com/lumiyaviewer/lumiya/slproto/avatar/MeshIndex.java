package com.lumiyaviewer.lumiya.slproto.avatar;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: MeshIndex.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u000b\b\u0086\u0081\u0002\u0018\u0000 \u000b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000bB\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\n¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "", "(Ljava/lang/String;I)V", "MESH_ID_HAIR", "MESH_ID_HEAD", "MESH_ID_EYELASH", "MESH_ID_UPPER_BODY", "MESH_ID_LOWER_BODY", "MESH_ID_EYEBALL_LEFT", "MESH_ID_EYEBALL_RIGHT", "MESH_ID_SKIRT", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum MeshIndex {
    MESH_ID_HAIR,
    MESH_ID_HEAD,
    MESH_ID_EYELASH,
    MESH_ID_UPPER_BODY,
    MESH_ID_LOWER_BODY,
    MESH_ID_EYEBALL_LEFT,
    MESH_ID_EYEBALL_RIGHT,
    MESH_ID_SKIRT;

    private static final /* synthetic */ MeshIndex[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final MeshIndex[] VALUES = values();

    public static EnumEntries<MeshIndex> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final MeshIndex[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    /* JADX INFO: compiled from: MeshIndex.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\bR\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex$Companion;", "", "()V", "VALUES", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "[Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "valuesCustom", "()[Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final MeshIndex[] valuesCustom() {
            return MeshIndex.values();
        }
    }
}
