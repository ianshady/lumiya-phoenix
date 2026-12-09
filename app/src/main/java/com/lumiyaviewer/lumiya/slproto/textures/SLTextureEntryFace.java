package com.lumiyaviewer.lumiya.slproto.textures;

import androidx.constraintlayout.motion.widget.Key;
import com.lumiyaviewer.lumiya.utils.InternPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTextureEntryFace.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u0005\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\r\b&\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\b\u001a\u00020\u00072\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\t\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\r\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0000J\u000e\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0000J\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0005\u001a\u00020\u0000J\b\u0010\u0012\u001a\u00020\u0004H&J\b\u0010\u0013\u001a\u00020\fH&J\b\u0010\u0014\u001a\u00020\u0007H&J\b\u0010\u0015\u001a\u00020\u0007H&J\b\u0010\u0016\u001a\u00020\u0004H&J\b\u0010\u0017\u001a\u00020\u0004H&J\b\u0010\u0018\u001a\u00020\u0004H&J\b\u0010\u0019\u001a\u00020\u0004H&J\b\u0010\u001a\u001a\u00020\fH&J\b\u0010\u001b\u001a\u00020\u0004H&J\n\u0010\u001c\u001a\u0004\u0018\u00010\u0011H&¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "", "()V", "getGlow", "", "defaultFace", "getMaterial", "", "getMedia", "getOffsetU", "getOffsetV", "getRGBA", "", "getRepeatU", "getRepeatV", "getRotation", "getTextureID", "Ljava/util/UUID;", "glow", "hasAttribute", "materialb", "mediab", "offsetU", "offsetV", "repeatU", "repeatV", "rgba", Key.ROTATION, "textureID", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLTextureEntryFace {
    public static final int AttributeAll = -1;
    public static final int AttributeGlow = 512;
    public static final int AttributeMaterial = 128;
    /* BUILD 7.1: the legacy material ID attribute (TE field
     * 11). The next free bit after AttributeGlow. */
    public static final int AttributeMaterialID = 1024;
    public static final int AttributeMedia = 256;
    public static final int AttributeOffsetU = 16;
    public static final int AttributeOffsetV = 32;
    public static final int AttributeRGBA = 2;
    public static final int AttributeRepeatU = 4;
    public static final int AttributeRepeatV = 8;
    public static final int AttributeRotation = 64;
    public static final int AttributeTextureID = 1;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final InternPool<SLTextureEntryFace> pool = new InternPool<>();

    @JvmStatic
    public static final SLTextureEntryFace create(MutableSLTextureEntryFace mutableSLTextureEntryFace) {
        return INSTANCE.create(mutableSLTextureEntryFace);
    }

    /* JADX INFO: renamed from: glow */
    public abstract float getGlow();

    /* JADX INFO: renamed from: hasAttribute */
    public abstract int getHasAttribute();

    /* JADX INFO: renamed from: materialb */
    public abstract byte getMaterialb();

    /* BUILD 7.1: the legacy LLMaterial ID value (TE field
     * 11), null when the face carries none. Distinct from
     * materialb (the bump/shiny byte). */
    public abstract UUID getMaterialIDValue();

    /* JADX INFO: renamed from: mediab */
    public abstract byte getMediab();

    /* JADX INFO: renamed from: offsetU */
    public abstract float getOffsetU();

    /* JADX INFO: renamed from: offsetV */
    public abstract float getOffsetV();

    /* JADX INFO: renamed from: repeatU */
    public abstract float getRepeatU();

    /* JADX INFO: renamed from: repeatV */
    public abstract float getRepeatV();

    /* JADX INFO: renamed from: rgba */
    public abstract int getRgba();

    /* JADX INFO: renamed from: rotation */
    public abstract float getRotation();

    /* JADX INFO: renamed from: textureID */
    public abstract UUID getTextureIDValue();

    public final float getGlow(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 512) != 0 ? getGlow() : defaultFace.getGlow();
    }

    public final byte getMaterial(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 128) != 0 ? getMaterialb() : defaultFace.getMaterialb();
    }

    /* BUILD 7.1: the face's legacy material ID, resolved
     * against the default face like every other attribute. */
    public final UUID getMaterialID(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 1024) != 0 ? getMaterialIDValue() : defaultFace.getMaterialIDValue();
    }

    public final byte getMedia(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 256) != 0 ? getMediab() : defaultFace.getMediab();
    }

    public final float getOffsetU(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 16) != 0 ? getOffsetU() : defaultFace.getOffsetU();
    }

    public final float getOffsetV(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 32) != 0 ? getOffsetV() : defaultFace.getOffsetV();
    }

    public final int getRGBA(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 2) != 0 ? getRgba() : defaultFace.getRgba();
    }

    public final float getRepeatU(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 4) != 0 ? getRepeatU() : defaultFace.getRepeatU();
    }

    public final float getRepeatV(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 8) != 0 ? getRepeatV() : defaultFace.getRepeatV();
    }

    public final float getRotation(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 64) != 0 ? getRotation() : defaultFace.getRotation();
    }

    public final UUID getTextureID(SLTextureEntryFace defaultFace) {
        Intrinsics.checkNotNullParameter(defaultFace, "defaultFace");
        return (getHasAttribute() & 1) != 0 ? getTextureIDValue() : defaultFace.getTextureIDValue();
    }

    /* JADX INFO: compiled from: SLTextureEntryFace.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00112\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace$Companion;", "", "()V", "AttributeAll", "", "AttributeGlow", "AttributeMaterial", "AttributeMedia", "AttributeOffsetU", "AttributeOffsetV", "AttributeRGBA", "AttributeRepeatU", "AttributeRepeatV", "AttributeRotation", "AttributeTextureID", "pool", "Lcom/lumiyaviewer/lumiya/utils/InternPool;", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "create", "mutableFace", "Lcom/lumiyaviewer/lumiya/slproto/textures/MutableSLTextureEntryFace;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLTextureEntryFace create(MutableSLTextureEntryFace mutableFace) {
            if (mutableFace == null) {
                return null;
            }
            return (SLTextureEntryFace) SLTextureEntryFace.pool.intern(new AutoValue_SLTextureEntryFace(mutableFace.getTextureID(), mutableFace.getRgba(), mutableFace.getRepeatU(), mutableFace.getRepeatV(), mutableFace.getOffsetU(), mutableFace.getOffsetV(), mutableFace.getRotation(), mutableFace.getGlow(), mutableFace.getMaterialb(), mutableFace.getMediab(), mutableFace.getHasAttribute(), mutableFace.getMaterialID()));
        }
    }
}
