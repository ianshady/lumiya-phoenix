package com.lumiyaviewer.lumiya.slproto.avatar;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: BakedTextureIndex.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\b\u0086\u0081\u0002\u0018\u0000 \f2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\fB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000b¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "", "faceIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "(Ljava/lang/String;ILcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;)V", "getFaceIndex", "BAKED_HEAD", "BAKED_UPPER", "BAKED_LOWER", "BAKED_EYES", "BAKED_SKIRT", "BAKED_HAIR", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum BakedTextureIndex {
    BAKED_HEAD(AvatarTextureFaceIndex.TEX_HEAD_BAKED),
    BAKED_UPPER(AvatarTextureFaceIndex.TEX_UPPER_BAKED),
    BAKED_LOWER(AvatarTextureFaceIndex.TEX_LOWER_BAKED),
    BAKED_EYES(AvatarTextureFaceIndex.TEX_EYES_BAKED),
    BAKED_SKIRT(AvatarTextureFaceIndex.TEX_SKIRT_BAKED),
    BAKED_HAIR(AvatarTextureFaceIndex.TEX_HAIR_BAKED),
    // Build 9.18: BoM-only channels (left arm/leg, aux1-3; EvoX
    // skin rides AUX1). Firestorm/Linden carry all eleven bakes;
    // Phoenix produced only six, so own-avatar aux bakes could
    // never be produced on the local-baker path.
    BAKED_LEFT_ARM(AvatarTextureFaceIndex.TEX_LEFT_ARM_BAKED),
    BAKED_LEFT_LEG(AvatarTextureFaceIndex.TEX_LEFT_LEG_BAKED),
    BAKED_AUX1(AvatarTextureFaceIndex.TEX_AUX1_BAKED),
    BAKED_AUX2(AvatarTextureFaceIndex.TEX_AUX2_BAKED),
    BAKED_AUX3(AvatarTextureFaceIndex.TEX_AUX3_BAKED);

    private final AvatarTextureFaceIndex faceIndex;
    private static final /* synthetic */ BakedTextureIndex[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<BakedTextureIndex> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final BakedTextureIndex[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    BakedTextureIndex(AvatarTextureFaceIndex faceIndex) {
        this.faceIndex = faceIndex;
    }

    public final AvatarTextureFaceIndex getFaceIndex() {
        return this.faceIndex;
    }

    /* JADX INFO: compiled from: BakedTextureIndex.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "()[Lcom/lumiyaviewer/lumiya/slproto/avatar/BakedTextureIndex;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final BakedTextureIndex[] valuesCustom() {
            return BakedTextureIndex.values();
        }
    }
}
