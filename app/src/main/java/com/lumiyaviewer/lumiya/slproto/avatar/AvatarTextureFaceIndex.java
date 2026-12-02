package com.lumiyaviewer.lumiya.slproto.avatar;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: AvatarTextureFaceIndex.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b/\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0003J\u0011\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00000\u0007¢\u0006\u0002\u0010\bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%j\u0002\b&j\u0002\b'j\u0002\b(j\u0002\b)j\u0002\b*j\u0002\b+j\u0002\b,j\u0002\b-j\u0002\b.j\u0002\b/j\u0002\b0j\u0002\b1j\u0002\b2j\u0002\b3j\u0002\b4j\u0002\b5¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "", "bakedTextureName", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getBakedTextureName", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "TEX_HEAD_BODYPAINT", "TEX_UPPER_SHIRT", "TEX_LOWER_PANTS", "TEX_EYES_IRIS", "TEX_HAIR", "TEX_UPPER_BODYPAINT", "TEX_LOWER_BODYPAINT", "TEX_LOWER_SHOES", "TEX_HEAD_BAKED", "TEX_UPPER_BAKED", "TEX_LOWER_BAKED", "TEX_EYES_BAKED", "TEX_LOWER_SOCKS", "TEX_UPPER_JACKET", "TEX_LOWER_JACKET", "TEX_UPPER_GLOVES", "TEX_UPPER_UNDERSHIRT", "TEX_LOWER_UNDERPANTS", "TEX_SKIRT", "TEX_SKIRT_BAKED", "TEX_HAIR_BAKED", "TEX_LOWER_ALPHA", "TEX_UPPER_ALPHA", "TEX_HEAD_ALPHA", "TEX_EYES_ALPHA", "TEX_HAIR_ALPHA", "TEX_HEAD_TATTOO", "TEX_UPPER_TATTOO", "TEX_LOWER_TATTOO", "TEX_HEAD_UNIVERSAL_TATTOO", "TEX_UPPER_UNIVERSAL_TATTOO", "TEX_LOWER_UNIVERSAL_TATTOO", "TEX_SKIRT_TATTOO", "TEX_HAIR_TATTOO", "TEX_EYES_TATTOO", "TEX_LEFT_ARM_TATTOO", "TEX_LEFT_LEG_TATTOO", "TEX_AUX1_TATTOO", "TEX_AUX2_TATTOO", "TEX_AUX3_TATTOO", "TEX_LEFT_ARM_BAKED", "TEX_LEFT_LEG_BAKED", "TEX_AUX1_BAKED", "TEX_AUX2_BAKED", "TEX_AUX3_BAKED", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum AvatarTextureFaceIndex {
    TEX_HEAD_BODYPAINT("head"),
    TEX_UPPER_SHIRT("upper"),
    TEX_LOWER_PANTS("lower"),
    TEX_EYES_IRIS("eyes"),
    TEX_HAIR("hair"),
    TEX_UPPER_BODYPAINT("upper"),
    TEX_LOWER_BODYPAINT("lower"),
    TEX_LOWER_SHOES("lower"),
    TEX_HEAD_BAKED("head"),
    TEX_UPPER_BAKED("upper"),
    TEX_LOWER_BAKED("lower"),
    TEX_EYES_BAKED("eyes"),
    TEX_LOWER_SOCKS("lower"),
    TEX_UPPER_JACKET("upper"),
    TEX_LOWER_JACKET("lower"),
    TEX_UPPER_GLOVES("upper"),
    TEX_UPPER_UNDERSHIRT("upper"),
    TEX_LOWER_UNDERPANTS("lower"),
    TEX_SKIRT("skirt"),
    TEX_SKIRT_BAKED("skirt"),
    TEX_HAIR_BAKED("hair"),
    TEX_LOWER_ALPHA("lower"),
    TEX_UPPER_ALPHA("upper"),
    TEX_HEAD_ALPHA("head"),
    TEX_EYES_ALPHA("eyes"),
    TEX_HAIR_ALPHA("hair"),
    TEX_HEAD_TATTOO("head"),
    TEX_UPPER_TATTOO("upper"),
    TEX_LOWER_TATTOO("lower"),
    TEX_HEAD_UNIVERSAL_TATTOO("head"),
    TEX_UPPER_UNIVERSAL_TATTOO("upper"),
    TEX_LOWER_UNIVERSAL_TATTOO("lower"),
    TEX_SKIRT_TATTOO("skirt"),
    TEX_HAIR_TATTOO("hair"),
    TEX_EYES_TATTOO("eyes"),
    TEX_LEFT_ARM_TATTOO("leftarm"),
    TEX_LEFT_LEG_TATTOO("leftleg"),
    TEX_AUX1_TATTOO("aux1"),
    TEX_AUX2_TATTOO("aux2"),
    TEX_AUX3_TATTOO("aux3"),
    TEX_LEFT_ARM_BAKED("leftarm"),
    TEX_LEFT_LEG_BAKED("leftleg"),
    TEX_AUX1_BAKED("aux1"),
    TEX_AUX2_BAKED("aux2"),
    TEX_AUX3_BAKED("aux3");

    private final String bakedTextureName;
    private static final /* synthetic */ AvatarTextureFaceIndex[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<AvatarTextureFaceIndex> getEntries() {
        return $ENTRIES;
    }

    AvatarTextureFaceIndex(String bakedTextureName) {
        this.bakedTextureName = bakedTextureName;
    }

    public final AvatarTextureFaceIndex[] valuesCustom() {
        return values();
    }

    public final String getBakedTextureName() {
        return this.bakedTextureName;
    }
}
