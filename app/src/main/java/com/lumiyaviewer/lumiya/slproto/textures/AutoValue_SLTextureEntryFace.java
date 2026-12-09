package com.lumiyaviewer.lumiya.slproto.textures;

import androidx.constraintlayout.motion.widget.Key;
import com.lumiyaviewer.lumiya.render.tex.AutoValue_DrawableTextureParams;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AutoValue_SLTextureEntryFace.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0010\u0005\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001Ba\b\u0016\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\u0006\u0010\u000b\u001a\u00020\u0007\u0012\u0006\u0010\f\u001a\u00020\u0007\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u000e\u0012\u0006\u0010\u0010\u001a\u00020\u0005¢\u0006\u0002\u0010\u0011J\u0013\u0010\u001d\u001a\u00020\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0096\u0002J\b\u0010\f\u001a\u00020\u0007H\u0016J\b\u0010\u0010\u001a\u00020\u0005H\u0016J\b\u0010!\u001a\u00020\u0005H\u0016J\b\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u000eH\u0016J\b\u0010\t\u001a\u00020\u0007H\u0016J\b\u0010\n\u001a\u00020\u0007H\u0016J\b\u0010\u0006\u001a\u00020\u0007H\u0016J\b\u0010\b\u001a\u00020\u0007H\u0016J\b\u0010\u0004\u001a\u00020\u0005H\u0016J\b\u0010\u000b\u001a\u00020\u0007H\u0016J\n\u0010\"\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010#\u001a\u00020$H\u0016R\u000e\u0010\u0012\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/textures/AutoValue_SLTextureEntryFace;", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "uuid", "Ljava/util/UUID;", "rgba", "", "repeatU", "", "repeatV", "offsetU", "offsetV", Key.ROTATION, "glow", "materialb", "", "mediab", "hasAttribute", "(Ljava/util/UUID;IFFFFFFBBI)V", "glowValue", "hasAttributeValue", "materialbValue", "mediabValue", "offsetUValue", "offsetVValue", "repeatUValue", "repeatVValue", "rgbaValue", "rotationValue", "textureIDValue", "equals", "", "obj", "", "hashCode", "textureID", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AutoValue_SLTextureEntryFace extends SLTextureEntryFace {

    /* JADX INFO: renamed from: glowValue, reason: from kotlin metadata and from toString */
    private final float glow;

    /* JADX INFO: renamed from: hasAttributeValue, reason: from kotlin metadata and from toString */
    private final int hasAttribute;

    /* JADX INFO: renamed from: materialbValue, reason: from kotlin metadata and from toString */
    private final byte materialb;

    /* BUILD 7.1: legacy material ID (TE field 11). */
    private final UUID materialIDValue;

    /* JADX INFO: renamed from: mediabValue, reason: from kotlin metadata and from toString */
    private final byte mediab;

    /* JADX INFO: renamed from: offsetUValue, reason: from kotlin metadata and from toString */
    private final float offsetU;

    /* JADX INFO: renamed from: offsetVValue, reason: from kotlin metadata and from toString */
    private final float offsetV;

    /* JADX INFO: renamed from: repeatUValue, reason: from kotlin metadata and from toString */
    private final float repeatU;

    /* JADX INFO: renamed from: repeatVValue, reason: from kotlin metadata and from toString */
    private final float repeatV;

    /* JADX INFO: renamed from: rgbaValue, reason: from kotlin metadata and from toString */
    private final int rgba;

    /* JADX INFO: renamed from: rotationValue, reason: from kotlin metadata and from toString */
    private final float rotation;
    private final UUID textureIDValue;

    public AutoValue_SLTextureEntryFace(UUID uuid, int rgba, float repeatU, float repeatV, float offsetU, float offsetV, float rotation, float glow, byte materialb, byte mediab, int hasAttribute) {
        this(uuid, rgba, repeatU, repeatV, offsetU, offsetV, rotation, glow, materialb, mediab, hasAttribute, null);
    }

    public AutoValue_SLTextureEntryFace(UUID uuid, int rgba, float repeatU, float repeatV, float offsetU, float offsetV, float rotation, float glow, byte materialb, byte mediab, int hasAttribute, UUID materialID) {
        this.textureIDValue = uuid;
        this.rgba = rgba;
        this.repeatU = repeatU;
        this.repeatV = repeatV;
        this.offsetU = offsetU;
        this.offsetV = offsetV;
        this.rotation = rotation;
        this.glow = glow;
        this.materialb = materialb;
        this.mediab = mediab;
        this.hasAttribute = hasAttribute;
        this.materialIDValue = materialID;
    }

    public boolean equals(Object obj) {
        boolean zAreEqual;
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof SLTextureEntryFace)) {
            return false;
        }
        if (this.textureIDValue != null) {
            zAreEqual = Intrinsics.areEqual(this.textureIDValue, ((SLTextureEntryFace) obj).getTextureIDValue());
        } else {
            zAreEqual = ((SLTextureEntryFace) obj).getTextureIDValue() == null;
        }
        return zAreEqual && this.rgba == ((SLTextureEntryFace) obj).getRgba() && Float.floatToIntBits(this.repeatU) == Float.floatToIntBits(((SLTextureEntryFace) obj).getRepeatU()) && Float.floatToIntBits(this.repeatV) == Float.floatToIntBits(((SLTextureEntryFace) obj).getRepeatV()) && Float.floatToIntBits(this.offsetU) == Float.floatToIntBits(((SLTextureEntryFace) obj).getOffsetU()) && Float.floatToIntBits(this.offsetV) == Float.floatToIntBits(((SLTextureEntryFace) obj).getOffsetV()) && Float.floatToIntBits(this.rotation) == Float.floatToIntBits(((SLTextureEntryFace) obj).getRotation()) && Float.floatToIntBits(this.glow) == Float.floatToIntBits(((SLTextureEntryFace) obj).getGlow()) && this.materialb == ((SLTextureEntryFace) obj).getMaterialb() && this.mediab == ((SLTextureEntryFace) obj).getMediab() && this.hasAttribute == ((SLTextureEntryFace) obj).getHasAttribute() && Intrinsics.areEqual(this.materialIDValue, ((SLTextureEntryFace) obj).getMaterialIDValue());
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: glow, reason: from getter */
    public float getGlow() {
        return this.glow;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: hasAttribute, reason: from getter */
    public int getHasAttribute() {
        return this.hasAttribute;
    }

    public int hashCode() {
        // BUILD 7.1: rewritten in expanded form when the
        // materialID property was added; mixes exactly the
        // fields equals() compares, in the same order, with
        // the same seed discipline as the generated original.
        int h = this.textureIDValue == null ? 0 : this.textureIDValue.hashCode();
        h = (h ^ AutoValue_DrawableTextureParams.HASH_SEED) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ this.rgba) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ Float.floatToIntBits(this.repeatU)) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ Float.floatToIntBits(this.repeatV)) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ Float.floatToIntBits(this.offsetU)) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ Float.floatToIntBits(this.offsetV)) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ Float.floatToIntBits(this.rotation)) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ Float.floatToIntBits(this.glow)) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ this.materialb) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ this.mediab) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = (h ^ this.hasAttribute) * AutoValue_DrawableTextureParams.HASH_SEED;
        h = h ^ (this.materialIDValue == null ? 0 : this.materialIDValue.hashCode());
        return h;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    public UUID getMaterialIDValue() {
        return this.materialIDValue;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: materialb, reason: from getter */
    public byte getMaterialb() {
        return this.materialb;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: mediab, reason: from getter */
    public byte getMediab() {
        return this.mediab;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: offsetU, reason: from getter */
    public float getOffsetU() {
        return this.offsetU;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: offsetV, reason: from getter */
    public float getOffsetV() {
        return this.offsetV;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: repeatU, reason: from getter */
    public float getRepeatU() {
        return this.repeatU;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: repeatV, reason: from getter */
    public float getRepeatV() {
        return this.repeatV;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: rgba, reason: from getter */
    public int getRgba() {
        return this.rgba;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: rotation, reason: from getter */
    public float getRotation() {
        return this.rotation;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace
    /* JADX INFO: renamed from: textureID, reason: from getter */
    public UUID getTextureIDValue() {
        return this.textureIDValue;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SLTextureEntryFace{textureID=").append(this.textureIDValue).append(", rgba=").append(this.rgba).append(", repeatU=").append(this.repeatU).append(", repeatV=").append(this.repeatV).append(", offsetU=").append(this.offsetU).append(", offsetV=").append(this.offsetV).append(", rotation=").append(this.rotation).append(", glow=").append(this.glow).append(", materialb=").append((int) this.materialb).append(", mediab=").append((int) this.mediab).append(", hasAttribute=").append(this.hasAttribute).append(", materialID=").append(this.materialIDValue).append('}');
        return sb.toString();
    }
}
