package com.lumiyaviewer.lumiya.slproto.prims;

import kotlin.collections.KtCollectionsDefaults;


import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.constraintlayout.motion.widget.Key;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDInvalidKeyException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDValueTypeException;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUndefined;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: GLTFMaterial.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b.\n\u0002\u0010\u0002\n\u0002\b\u0005\u0018\u0000 R2\u00020\u0001:\u0002RSB\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010N\u001a\u00020O2\u0006\u0010P\u001a\u00020\u0000J\u000e\u0010Q\u001a\u00020\u00002\u0006\u0010P\u001a\u00020\u0000R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u001c\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u001c\u0010\u0019\u001a\u0004\u0018\u00010\u001aX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001b\u0010\u001c\"\u0004\b\u001d\u0010\u001eR\u001a\u0010\u001f\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u0011\u0010%\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b&\u0010\u0012R\u001c\u0010'\u001a\u0004\u0018\u00010\u0014X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010\u0016\"\u0004\b)\u0010\u0018R\u001a\u0010*\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b+\u0010\"\"\u0004\b,\u0010$R\u001a\u0010-\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b.\u0010\"\"\u0004\b/\u0010$R\u001a\u00100\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b1\u0010\"\"\u0004\b2\u0010$R\u001a\u00103\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b4\u0010\"\"\u0004\b5\u0010$R\u001a\u00106\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b7\u0010\"\"\u0004\b8\u0010$R\u001a\u00109\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b:\u0010\"\"\u0004\b;\u0010$R\u001a\u0010<\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b=\u0010\"\"\u0004\b>\u0010$R\u001a\u0010?\u001a\u00020 X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b@\u0010\"\"\u0004\bA\u0010$R\u001a\u0010B\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bC\u0010\u0006\"\u0004\bD\u0010\bR\u001c\u0010E\u001a\u0004\u0018\u00010\u0014X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bF\u0010\u0016\"\u0004\bG\u0010\u0018R\u001c\u0010H\u001a\u0004\u0018\u00010\u0014X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bI\u0010\u0016\"\u0004\bJ\u0010\u0018R\u001a\u0010K\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bL\u0010\u0006\"\u0004\bM\u0010\b¨\u0006T"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial;", "", "()V", "alphaCutoff", "", "getAlphaCutoff", "()F", "setAlphaCutoff", "(F)V", "alphaMode", "", "getAlphaMode", "()I", "setAlphaMode", "(I)V", "baseColorFactor", "", "getBaseColorFactor", "()[F", "baseColorTexture", "Ljava/util/UUID;", "getBaseColorTexture", "()Ljava/util/UUID;", "setBaseColorTexture", "(Ljava/util/UUID;)V", "baseColorTransform", "Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial$TextureTransform;", "getBaseColorTransform", "()Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial$TextureTransform;", "setBaseColorTransform", "(Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial$TextureTransform;)V", "doubleSided", "", "getDoubleSided", "()Z", "setDoubleSided", "(Z)V", "emissiveFactor", "getEmissiveFactor", "emissiveTexture", "getEmissiveTexture", "setEmissiveTexture", "hasAlphaCutoff", "getHasAlphaCutoff", "setHasAlphaCutoff", "hasAlphaMode", "getHasAlphaMode", "setHasAlphaMode", "hasBaseColorFactor", "getHasBaseColorFactor", "setHasBaseColorFactor", "hasBaseColorTexture", "getHasBaseColorTexture", "setHasBaseColorTexture", "hasDoubleSided", "getHasDoubleSided", "setHasDoubleSided", "hasEmissiveFactor", "getHasEmissiveFactor", "setHasEmissiveFactor", "hasMetallicFactor", "getHasMetallicFactor", "setHasMetallicFactor", "hasRoughnessFactor", "getHasRoughnessFactor", "setHasRoughnessFactor", "metallicFactor", "getMetallicFactor", "setMetallicFactor", "metallicRoughnessTexture", "getMetallicRoughnessTexture", "setMetallicRoughnessTexture", "normalTexture", "getNormalTexture", "setNormalTexture", "roughnessFactor", "getRoughnessFactor", "setRoughnessFactor", "copyFrom", "", "o", "mergedWith", "Companion", "TextureTransform", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLTFMaterial {
    public static final int ALPHA_MODE_BLEND = 2;
    public static final int ALPHA_MODE_MASK = 1;
    public static final int ALPHA_MODE_OPAQUE = 0;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final UUID OVERRIDE_NULL_UUID = new UUID(-1, -1);
    private static final int TEX_INFO_BASE_COLOR = 0;
    private static final int TEX_INFO_EMISSIVE = 3;
    private static final int TEX_INFO_METALLIC_ROUGHNESS = 1;
    private static final int TEX_INFO_NORMAL = 2;
    private int alphaMode;
    private UUID baseColorTexture;
    private TextureTransform baseColorTransform;
    private boolean doubleSided;
    private UUID emissiveTexture;
    private boolean hasAlphaCutoff;
    private boolean hasAlphaMode;
    private boolean hasBaseColorFactor;
    private boolean hasBaseColorTexture;
    private boolean hasDoubleSided;
    private boolean hasEmissiveFactor;
    private boolean hasMetallicFactor;
    /* BUILD 9.103 (D3): has-flags for the map slots so
     * an override OVERRIDE_NULL can CLEAR a base map
     * (pre-9.103 mergedWith copied only non-null, so a
     * cleared normal/MR/emissive map could never go
     * away). Base-colour already had its flag. */
    private boolean hasNormalTexture;
    private boolean hasMetallicRoughnessTexture;
    private boolean hasEmissiveTexture;
    public final boolean getHasNormalTexture() {
        return this.hasNormalTexture;
    }
    public final void setHasNormalTexture(boolean z) {
        this.hasNormalTexture = z;
    }
    public final boolean getHasMetallicRoughnessTexture() {
        return this.hasMetallicRoughnessTexture;
    }
    public final void setHasMetallicRoughnessTexture(boolean z) {
        this.hasMetallicRoughnessTexture = z;
    }
    public final boolean getHasEmissiveTexture() {
        return this.hasEmissiveTexture;
    }
    public final void setHasEmissiveTexture(boolean z) {
        this.hasEmissiveTexture = z;
    }
    private boolean hasRoughnessFactor;
    private UUID metallicRoughnessTexture;
    private UUID normalTexture;
    /* BUILD 7.1 (materials-specular-audit.md S5 step 1): the
     * normal scale (glTF normalTexture.scale, default 1) and
     * the per-map texture transforms for the metallic-
     * roughness, normal and emissive maps. Until 7.1 the
     * parser dropped all of these at the same point it
     * dropped the factors (see FaceMaterial). */
    private float normalScale = 1.0f;
    private boolean hasNormalScale;
    private TextureTransform metallicRoughnessTransform;
    private TextureTransform normalTransform;
    private TextureTransform emissiveTransform;
    private final float[] baseColorFactor = {1.0f, 1.0f, 1.0f, 1.0f};
    private final float[] emissiveFactor = {0.0f, 0.0f, 0.0f};
    private float metallicFactor = 1.0f;
    private float roughnessFactor = 1.0f;
    private float alphaCutoff = 0.5f;

    public final UUID getBaseColorTexture() {
        return this.baseColorTexture;
    }

    public final void setBaseColorTexture(UUID uuid) {
        this.baseColorTexture = uuid;
    }

    public final boolean getHasBaseColorTexture() {
        return this.hasBaseColorTexture;
    }

    public final void setHasBaseColorTexture(boolean z) {
        this.hasBaseColorTexture = z;
    }

    public final float[] getBaseColorFactor() {
        return this.baseColorFactor;
    }

    public final boolean getHasBaseColorFactor() {
        return this.hasBaseColorFactor;
    }

    public final void setHasBaseColorFactor(boolean z) {
        this.hasBaseColorFactor = z;
    }

    public final UUID getNormalTexture() {
        return this.normalTexture;
    }

    /* BUILD 7.1: normal scale + per-map transforms. */
    public final float getNormalScale() {
        return this.normalScale;
    }

    public final void setNormalScale(float f) {
        this.normalScale = f;
    }

    public final boolean getHasNormalScale() {
        return this.hasNormalScale;
    }

    public final void setHasNormalScale(boolean z) {
        this.hasNormalScale = z;
    }

    public final TextureTransform getMetallicRoughnessTransform() {
        return this.metallicRoughnessTransform;
    }

    public final void setMetallicRoughnessTransform(TextureTransform t) {
        this.metallicRoughnessTransform = t;
    }

    public final TextureTransform getNormalTransform() {
        return this.normalTransform;
    }

    public final void setNormalTransform(TextureTransform t) {
        this.normalTransform = t;
    }

    public final TextureTransform getEmissiveTransform() {
        return this.emissiveTransform;
    }

    public final void setEmissiveTransform(TextureTransform t) {
        this.emissiveTransform = t;
    }

    public final void setNormalTexture(UUID uuid) {
        this.normalTexture = uuid;
    }

    public final UUID getMetallicRoughnessTexture() {
        return this.metallicRoughnessTexture;
    }

    public final void setMetallicRoughnessTexture(UUID uuid) {
        this.metallicRoughnessTexture = uuid;
    }

    public final UUID getEmissiveTexture() {
        return this.emissiveTexture;
    }

    public final void setEmissiveTexture(UUID uuid) {
        this.emissiveTexture = uuid;
    }

    public final float[] getEmissiveFactor() {
        return this.emissiveFactor;
    }

    public final float getMetallicFactor() {
        return this.metallicFactor;
    }

    public final void setMetallicFactor(float f) {
        this.metallicFactor = f;
    }

    public final float getRoughnessFactor() {
        return this.roughnessFactor;
    }

    public final void setRoughnessFactor(float f) {
        this.roughnessFactor = f;
    }

    public final int getAlphaMode() {
        return this.alphaMode;
    }

    public final void setAlphaMode(int i) {
        this.alphaMode = i;
    }

    public final float getAlphaCutoff() {
        return this.alphaCutoff;
    }

    public final void setAlphaCutoff(float f) {
        this.alphaCutoff = f;
    }

    public final boolean getDoubleSided() {
        return this.doubleSided;
    }

    public final void setDoubleSided(boolean z) {
        this.doubleSided = z;
    }

    public final boolean getHasMetallicFactor() {
        return this.hasMetallicFactor;
    }

    public final void setHasMetallicFactor(boolean z) {
        this.hasMetallicFactor = z;
    }

    public final boolean getHasRoughnessFactor() {
        return this.hasRoughnessFactor;
    }

    public final void setHasRoughnessFactor(boolean z) {
        this.hasRoughnessFactor = z;
    }

    public final boolean getHasAlphaMode() {
        return this.hasAlphaMode;
    }

    public final void setHasAlphaMode(boolean z) {
        this.hasAlphaMode = z;
    }

    public final boolean getHasAlphaCutoff() {
        return this.hasAlphaCutoff;
    }

    public final void setHasAlphaCutoff(boolean z) {
        this.hasAlphaCutoff = z;
    }

    public final boolean getHasDoubleSided() {
        return this.hasDoubleSided;
    }

    public final void setHasDoubleSided(boolean z) {
        this.hasDoubleSided = z;
    }

    public final boolean getHasEmissiveFactor() {
        return this.hasEmissiveFactor;
    }

    public final void setHasEmissiveFactor(boolean z) {
        this.hasEmissiveFactor = z;
    }

    public final TextureTransform getBaseColorTransform() {
        return this.baseColorTransform;
    }

    public final void setBaseColorTransform(TextureTransform textureTransform) {
        this.baseColorTransform = textureTransform;
    }

    /* JADX INFO: compiled from: GLTFMaterial.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\f\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0002\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\nR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\nR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\n¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial$TextureTransform;", "", "offsetU", "", "offsetV", "scaleU", "scaleV", Key.ROTATION, "(FFFFF)V", "getOffsetU", "()F", "getOffsetV", "getRotation", "getScaleU", "getScaleV", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class TextureTransform {
        private final float offsetU;
        private final float offsetV;
        private final float rotation;
        private final float scaleU;
        private final float scaleV;

        public TextureTransform(float offsetU, float offsetV, float scaleU, float scaleV, float rotation) {
            this.offsetU = offsetU;
            this.offsetV = offsetV;
            this.scaleU = scaleU;
            this.scaleV = scaleV;
            this.rotation = rotation;
        }

        public final float getOffsetU() {
            return this.offsetU;
        }

        public final float getOffsetV() {
            return this.offsetV;
        }

        public final float getRotation() {
            return this.rotation;
        }

        public final float getScaleU() {
            return this.scaleU;
        }

        public final float getScaleV() {
            return this.scaleV;
        }
    }

    public final GLTFMaterial mergedWith(GLTFMaterial o) {
        Intrinsics.checkNotNullParameter(o, "o");
        GLTFMaterial out = new GLTFMaterial();
        out.copyFrom(this);
        boolean z = true;
        if (o.hasBaseColorTexture) {
            out.baseColorTexture = o.baseColorTexture;
            out.hasBaseColorTexture = true;
        }
        if (o.hasBaseColorFactor) {
            KtCollectionsDefaults.copyInto$default(o.baseColorFactor, out.baseColorFactor, 0, 0, 0, 14, (Object) null);
            out.hasBaseColorFactor = true;
        }
        if (o.hasNormalTexture || o.normalTexture != null) {
            out.normalTexture = o.normalTexture;
            out.hasNormalTexture = true;
        }
        if (o.hasNormalScale) {
            out.normalScale = o.normalScale;
            out.hasNormalScale = true;
        }
        if (o.metallicRoughnessTransform != null) {
            out.metallicRoughnessTransform = o.metallicRoughnessTransform;
        }
        if (o.normalTransform != null) {
            out.normalTransform = o.normalTransform;
        }
        if (o.emissiveTransform != null) {
            out.emissiveTransform = o.emissiveTransform;
        }
        if (o.hasMetallicRoughnessTexture
                || o.metallicRoughnessTexture != null) {
            out.metallicRoughnessTexture =
                    o.metallicRoughnessTexture;
            out.hasMetallicRoughnessTexture = true;
        }
        if (o.hasEmissiveTexture || o.emissiveTexture != null) {
            out.emissiveTexture = o.emissiveTexture;
            out.hasEmissiveTexture = true;
        }
        if (o.hasEmissiveFactor) {
            KtCollectionsDefaults.copyInto$default(o.emissiveFactor, out.emissiveFactor, 0, 0, 0, 14, (Object) null);
            out.hasEmissiveFactor = true;
        }
        if (o.hasMetallicFactor) {
            out.metallicFactor = o.metallicFactor;
        }
        if (o.hasRoughnessFactor) {
            out.roughnessFactor = o.roughnessFactor;
        }
        if (o.hasAlphaMode) {
            out.alphaMode = o.alphaMode;
        }
        if (o.hasAlphaCutoff) {
            out.alphaCutoff = o.alphaCutoff;
        }
        if (o.hasDoubleSided) {
            out.doubleSided = o.doubleSided;
        }
        out.hasMetallicFactor = out.hasMetallicFactor || o.hasMetallicFactor;
        out.hasRoughnessFactor = out.hasRoughnessFactor || o.hasRoughnessFactor;
        out.hasAlphaMode = out.hasAlphaMode || o.hasAlphaMode;
        out.hasAlphaCutoff = out.hasAlphaCutoff || o.hasAlphaCutoff;
        if (!out.hasDoubleSided && !o.hasDoubleSided) {
            z = false;
        }
        out.hasDoubleSided = z;
        if (o.baseColorTransform != null) {
            out.baseColorTransform = o.baseColorTransform;
        }
        return out;
    }

    public final void copyFrom(GLTFMaterial o) {
        Intrinsics.checkNotNullParameter(o, "o");
        this.baseColorTexture = o.baseColorTexture;
        this.hasBaseColorTexture = o.hasBaseColorTexture;
        KtCollectionsDefaults.copyInto$default(o.baseColorFactor, this.baseColorFactor, 0, 0, 0, 14, (Object) null);
        this.hasBaseColorFactor = o.hasBaseColorFactor;
        this.normalTexture = o.normalTexture;
        this.hasNormalTexture = o.hasNormalTexture;
        this.hasMetallicRoughnessTexture =
                o.hasMetallicRoughnessTexture;
        this.hasEmissiveTexture = o.hasEmissiveTexture;
        this.normalScale = o.normalScale;
        this.hasNormalScale = o.hasNormalScale;
        this.metallicRoughnessTransform = o.metallicRoughnessTransform;
        this.normalTransform = o.normalTransform;
        this.emissiveTransform = o.emissiveTransform;
        this.metallicRoughnessTexture = o.metallicRoughnessTexture;
        this.emissiveTexture = o.emissiveTexture;
        KtCollectionsDefaults.copyInto$default(o.emissiveFactor, this.emissiveFactor, 0, 0, 0, 14, (Object) null);
        this.metallicFactor = o.metallicFactor;
        this.roughnessFactor = o.roughnessFactor;
        this.alphaMode = o.alphaMode;
        this.alphaCutoff = o.alphaCutoff;
        this.doubleSided = o.doubleSided;
        this.hasMetallicFactor = o.hasMetallicFactor;
        this.hasRoughnessFactor = o.hasRoughnessFactor;
        this.hasAlphaMode = o.hasAlphaMode;
        this.hasAlphaCutoff = o.hasAlphaCutoff;
        this.hasDoubleSided = o.hasDoubleSided;
        this.hasEmissiveFactor = o.hasEmissiveFactor;
        this.baseColorTransform = o.baseColorTransform;
    }

    /* JADX INFO: compiled from: GLTFMaterial.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0011\u001a\u00020\u0012J\u0010\u0010\u0013\u001a\u00020\u00102\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial$Companion;", "", "()V", "ALPHA_MODE_BLEND", "", "ALPHA_MODE_MASK", "ALPHA_MODE_OPAQUE", "OVERRIDE_NULL_UUID", "Ljava/util/UUID;", "getOVERRIDE_NULL_UUID", "()Ljava/util/UUID;", "TEX_INFO_BASE_COLOR", "TEX_INFO_EMISSIVE", "TEX_INFO_METALLIC_ROUGHNESS", "TEX_INFO_NORMAL", "fromAssetJSON", "Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial;", "jsonText", "", "fromOverrideLLSD", "node", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final UUID getOVERRIDE_NULL_UUID() {
            return GLTFMaterial.OVERRIDE_NULL_UUID;
        }

        public final GLTFMaterial fromAssetJSON(String jsonText) {
            int i;
            Intrinsics.checkNotNullParameter(jsonText, "jsonText");
            try {
                JSONObject root = new JSONObject(jsonText);
                JSONArray materials = root.optJSONArray("materials");
                if (materials == null || materials.length() == 0) {
                    return null;
                }
                JSONObject mat = materials.getJSONObject(0);
                JSONArray textures = root.optJSONArray("textures");
                JSONArray images = root.optJSONArray("images");
                GLTFMaterial out = new GLTFMaterial();
                JSONObject pbr = mat.optJSONObject("pbrMetallicRoughness");
                if (pbr != null) {
                    JSONObject bcTex = pbr.optJSONObject("baseColorTexture");
                    out.setBaseColorTexture(fromAssetJSON$textureUUID(textures, images, bcTex));
                    out.setHasBaseColorTexture(bcTex != null);
                    out.setBaseColorTransform(fromAssetJSON$transformOf(bcTex));
                    JSONArray factor = pbr.optJSONArray("baseColorFactor");
                    if (factor != null) {
                        int i2 = 0;
                        int iMin = Math.min(4, factor.length());
                        while (i2 < iMin) {
                            out.getBaseColorFactor()[i2] = (float) factor.optDouble(i2, 1.0d);
                            i2++;
                            bcTex = bcTex;
                        }
                        out.setHasBaseColorFactor(true);
                    }
                    JSONObject mrTex = pbr.optJSONObject("metallicRoughnessTexture");
                    out.setMetallicRoughnessTexture(fromAssetJSON$textureUUID(textures, images, mrTex));
                    out.setMetallicRoughnessTransform(fromAssetJSON$transformOf(mrTex));
                    out.setMetallicFactor((float) pbr.optDouble("metallicFactor", 1.0d));
                    out.setRoughnessFactor((float) pbr.optDouble("roughnessFactor", 1.0d));
                    out.setHasMetallicFactor(true);
                    out.setHasRoughnessFactor(true);
                }
                JSONObject nTex = mat.optJSONObject("normalTexture");
                out.setNormalTexture(fromAssetJSON$textureUUID(textures, images, nTex));
                out.setNormalTransform(fromAssetJSON$transformOf(nTex));
                if (nTex != null && nTex.has("scale")) {
                    out.setNormalScale((float) nTex.optDouble("scale", 1.0d));
                    out.setHasNormalScale(true);
                }
                JSONObject eTex = mat.optJSONObject("emissiveTexture");
                out.setEmissiveTexture(fromAssetJSON$textureUUID(textures, images, eTex));
                out.setEmissiveTransform(fromAssetJSON$transformOf(eTex));
                JSONArray emissive = mat.optJSONArray("emissiveFactor");
                if (emissive != null) {
                    int iMin2 = Math.min(3, emissive.length());
                    for (int i3 = 0; i3 < iMin2; i3++) {
                        out.getEmissiveFactor()[i3] = (float) emissive.optDouble(i3, 0.0d);
                    }
                    out.setHasEmissiveFactor(true);
                }
                String strOptString = mat.optString("alphaMode", "OPAQUE");
                if (Intrinsics.areEqual(strOptString, "MASK")) {
                    i = 1;
                } else {
                    i = Intrinsics.areEqual(strOptString, "BLEND") ? 2 : 0;
                }
                out.setAlphaMode(i);
                out.setHasAlphaMode(true);
                out.setAlphaCutoff((float) mat.optDouble("alphaCutoff", 0.5d));
                out.setHasAlphaCutoff(true);
                out.setDoubleSided(mat.optBoolean("doubleSided", false));
                out.setHasDoubleSided(true);
                return out;
            } catch (Exception e) {
                Debug.Warning(e);
                return null;
            }
        }

        private static final UUID fromAssetJSON$textureUUID(JSONArray textures, JSONArray images, JSONObject texInfo) {
            int index;
            int source;
            try {
            if (texInfo == null || (index = texInfo.optInt("index", -1)) < 0 || textures == null || index >= textures.length() || (source = textures.getJSONObject(index).optInt("source", -1)) < 0 || images == null || source >= images.length()) {
                return null;
            }
            String uri = images.getJSONObject(source).optString("uri", "");
            Intrinsics.checkNotNull(uri);
            if (uri.length() == 0) {
                return null;
            }
            try {
                return UUID.fromString(uri);
            } catch (Exception e) {
                return null;
            }
            } catch (Exception e) {
                return null;
            }
        }

        private static final TextureTransform fromAssetJSON$transformOf(JSONObject texInfo) {
            JSONObject jSONObjectOptJSONObject;
            JSONObject jSONObjectOptJSONObject2 = (texInfo == null || (jSONObjectOptJSONObject = texInfo.optJSONObject("extensions")) == null) ? null : jSONObjectOptJSONObject.optJSONObject("KHR_texture_transform");
            if (jSONObjectOptJSONObject2 == null) {
                return null;
            }
            JSONObject ext = jSONObjectOptJSONObject2;
            JSONArray offset = ext.optJSONArray(TypedValues.CycleType.S_WAVE_OFFSET);
            JSONArray scale = ext.optJSONArray("scale");
            float fOptDouble = 0.0f;
            float fOptDouble2 = (offset == null || offset.length() <= 0) ? 0.0f : (float) offset.optDouble(0, 0.0d);
            if (offset != null && offset.length() > 1) {
                fOptDouble = (float) offset.optDouble(1, 0.0d);
            }
            return new TextureTransform(fOptDouble2, fOptDouble, (scale == null || scale.length() <= 0) ? 1.0f : (float) scale.optDouble(0, 1.0d), (scale == null || scale.length() <= 1) ? 1.0f : (float) scale.optDouble(1, 1.0d), (float) ext.optDouble(Key.ROTATION, 0.0d));
        }

        public final GLTFMaterial fromOverrideLLSD(LLSDNode node) throws LLSDInvalidKeyException, LLSDValueTypeException {
            GLTFMaterial out = new GLTFMaterial();
            if (node != null && (node instanceof LLSDMap)) {
                LLSDNode tex = fromOverrideLLSD$arrayOf(node, "tex");
                if (tex != null) {
                    int count = tex.getCount();
                    for (int i = 0; i < count; i++) {
                        UUID id = tex.byIndex(i).asUUID();
                        UUID value = Intrinsics.areEqual(id, getOVERRIDE_NULL_UUID()) ? null : id;
                        switch (i) {
                            case 0:
                                out.setBaseColorTexture(value);
                                out.setHasBaseColorTexture(true);
                                break;
                            case 1:
                                out.setMetallicRoughnessTexture(value);
                                out.setHasMetallicRoughnessTexture(true);
                                break;
                            case 2:
                                out.setNormalTexture(value);
                                out.setHasNormalTexture(true);
                                break;
                            case 3:
                                out.setEmissiveTexture(value);
                                out.setHasEmissiveTexture(true);
                                break;
                        }
                    }
                }
                LLSDNode bc = fromOverrideLLSD$arrayOf(node, "bc");
                if (bc != null) {
                    int iMin = Math.min(4, bc.getCount());
                    for (int i2 = 0; i2 < iMin; i2++) {
                        out.getBaseColorFactor()[i2] = fromOverrideLLSD$realAt(bc, i2, out.getBaseColorFactor()[i2]);
                    }
                    out.setHasBaseColorFactor(true);
                }
                LLSDNode ec = fromOverrideLLSD$arrayOf(node, "ec");
                if (ec != null) {
                    int iMin2 = Math.min(3, ec.getCount());
                    for (int i3 = 0; i3 < iMin2; i3++) {
                        out.getEmissiveFactor()[i3] = fromOverrideLLSD$realAt(ec, i3, out.getEmissiveFactor()[i3]);
                    }
                    out.setHasEmissiveFactor(true);
                }
                if (((LLSDMap) node).keyExists("ns")) {
                    // BUILD 9.103 (D3): normal-scale
                    // override key, previously unread.
                    out.setNormalScale((float) ((LLSDMap) node)
                            .byKey("ns").asDouble());
                    out.setHasNormalScale(true);
                }
                if (((LLSDMap) node).keyExists("mf")) {
                    out.setMetallicFactor((float) ((LLSDMap) node).byKey("mf").asDouble());
                    out.setHasMetallicFactor(true);
                }
                if (((LLSDMap) node).keyExists("rf")) {
                    out.setRoughnessFactor((float) ((LLSDMap) node).byKey("rf").asDouble());
                    out.setHasRoughnessFactor(true);
                }
                if (((LLSDMap) node).keyExists("am")) {
                    out.setAlphaMode(((LLSDMap) node).byKey("am").asInt());
                    out.setHasAlphaMode(true);
                }
                if (((LLSDMap) node).keyExists("ac")) {
                    out.setAlphaCutoff((float) ((LLSDMap) node).byKey("ac").asDouble());
                    out.setHasAlphaCutoff(true);
                }
                if (((LLSDMap) node).keyExists("ds")) {
                    out.setDoubleSided(((LLSDMap) node).byKey("ds").asBoolean());
                    out.setHasDoubleSided(true);
                }
                LLSDNode ti = fromOverrideLLSD$arrayOf(node, "ti");
                if (ti != null && ti.getCount() > 0) {
                    // BUILD 7.1: the ti array is parallel to
                    // the tex array (0 base, 1 metallic-
                    // roughness, 2 normal, 3 emissive); 7.0
                    // read only index 0.
                    int tiCount = Math.min(4, ti.getCount());
                    for (int tii = 0; tii < tiCount; tii++) {
                        LLSDNode info = ti.byIndex(tii);
                        if (info instanceof LLSDMap) {
                            Pair<Float, Float> pairFromOverrideLLSD$vec2 = fromOverrideLLSD$vec2(info, "o", 0.0f, 0.0f);
                            float ou = pairFromOverrideLLSD$vec2.component1().floatValue();
                            float ov = pairFromOverrideLLSD$vec2.component2().floatValue();
                            Pair<Float, Float> pairFromOverrideLLSD$vec3 = fromOverrideLLSD$vec2(info, "s", 1.0f, 1.0f);
                            float su = pairFromOverrideLLSD$vec3.component1().floatValue();
                            float sv = pairFromOverrideLLSD$vec3.component2().floatValue();
                            float r = info.keyExists("r") ? (float) info.byKey("r").asDouble() : 0.0f;
                            TextureTransform tt = new TextureTransform(ou, ov, su, sv, r);
                            switch (tii) {
                                case 0:
                                    out.setBaseColorTransform(tt);
                                    break;
                                case 1:
                                    out.setMetallicRoughnessTransform(tt);
                                    break;
                                case 2:
                                    out.setNormalTransform(tt);
                                    break;
                                case 3:
                                    out.setEmissiveTransform(tt);
                                    break;
                            }
                        }
                    }
                }
                return out;
            }
            return out;
        }

        private static final LLSDNode fromOverrideLLSD$arrayOf(LLSDNode $node, String key) throws LLSDInvalidKeyException {
            if (!((LLSDMap) $node).keyExists(key)) {
                return null;
            }
            LLSDNode child = ((LLSDMap) $node).byKey(key);
            if (child instanceof LLSDArray) {
                return child;
            }
            return null;
        }

        private static final float fromOverrideLLSD$realAt(LLSDNode arr, int i, float f) throws LLSDValueTypeException {
            if (i >= arr.getCount()) {
                return f;
            }
            LLSDNode v = arr.byIndex(i);
            return v instanceof LLSDUndefined ? f : (float) v.asDouble();
        }

        private static final Pair<Float, Float> fromOverrideLLSD$vec2(LLSDNode info, String key, float d0, float d1) throws LLSDValueTypeException {
            if (!info.keyExists(key)) {
                return new Pair<>(Float.valueOf(d0), Float.valueOf(d1));
            }
            LLSDNode v = info.byKey(key);
            if (!(v instanceof LLSDArray) || v.getCount() < 2) {
                return new Pair<>(Float.valueOf(d0), Float.valueOf(d1));
            }
            return new Pair<>(Float.valueOf(fromOverrideLLSD$realAt(v, 0, d0)), Float.valueOf(fromOverrideLLSD$realAt(v, 1, d1)));
        }
    }
}
