package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import java.util.UUID;

/**
 * BUILD 7.1 (materials-specular-audit.md S5 step 3): a
 * legacy LLMaterial, parsed from the LLSD the RenderMaterials
 * capability returns.
 *
 * Field-for-field Linden's LLMaterial::fromLLSD
 * (llprimitive/llmaterial.cpp): the wire integers for
 * offsets, repeats and rotations are scaled by
 * MATERIALS_MULTIPLIER (10000) and de-scaled here, exactly
 * as Linden de-scales them; SpecColor is an LLSD array of
 * four reals (the specular light colour); SpecExp and
 * EnvIntensity are bytes carried as ints; DiffuseAlphaMode
 * and AlphaMaskCutoff likewise. Defaults are LLMaterial's
 * own (specular exponent 51 = 0.2 * 255, white specular
 * colour, alpha mode BLEND, cutoff 0).
 */
public final class SLMaterial {
    public static final int DIFFUSE_ALPHA_MODE_NONE = 0;
    public static final int DIFFUSE_ALPHA_MODE_BLEND = 1;
    public static final int DIFFUSE_ALPHA_MODE_MASK = 2;
    public static final int DIFFUSE_ALPHA_MODE_EMISSIVE = 3;

    private static final float MATERIALS_MULTIPLIER = 10000.0f;

    public final UUID normalID;
    public final float normalOffsetX;
    public final float normalOffsetY;
    public final float normalRepeatX;
    public final float normalRepeatY;
    public final float normalRotation;
    public final UUID specularID;
    public final float specularOffsetX;
    public final float specularOffsetY;
    public final float specularRepeatX;
    public final float specularRepeatY;
    public final float specularRotation;
    public final float specularColorR;
    public final float specularColorG;
    public final float specularColorB;
    public final float specularColorA;
    public final int specularExponent;
    public final int envIntensity;
    public final int diffuseAlphaMode;
    public final int alphaMaskCutoff;

    private SLMaterial(UUID normalID, float normalOffsetX, float normalOffsetY,
                       float normalRepeatX, float normalRepeatY, float normalRotation,
                       UUID specularID, float specularOffsetX, float specularOffsetY,
                       float specularRepeatX, float specularRepeatY, float specularRotation,
                       float specularColorR, float specularColorG, float specularColorB,
                       float specularColorA, int specularExponent, int envIntensity,
                       int diffuseAlphaMode, int alphaMaskCutoff) {
        this.normalID = normalID;
        this.normalOffsetX = normalOffsetX;
        this.normalOffsetY = normalOffsetY;
        this.normalRepeatX = normalRepeatX;
        this.normalRepeatY = normalRepeatY;
        this.normalRotation = normalRotation;
        this.specularID = specularID;
        this.specularOffsetX = specularOffsetX;
        this.specularOffsetY = specularOffsetY;
        this.specularRepeatX = specularRepeatX;
        this.specularRepeatY = specularRepeatY;
        this.specularRotation = specularRotation;
        this.specularColorR = specularColorR;
        this.specularColorG = specularColorG;
        this.specularColorB = specularColorB;
        this.specularColorA = specularColorA;
        this.specularExponent = specularExponent;
        this.envIntensity = envIntensity;
        this.diffuseAlphaMode = diffuseAlphaMode;
        this.alphaMaskCutoff = alphaMaskCutoff;
    }

    private static int intField(LLSDMap map, String key, int fallback) {
        try {
            return map.keyExists(key) ? map.byKey(key).asInt() : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private static UUID uuidField(LLSDMap map, String key) {
        try {
            if (!map.keyExists(key)) {
                return null;
            }
            UUID id = map.byKey(key).asUUID();
            return (id == null || (id.getMostSignificantBits() == 0
                    && id.getLeastSignificantBits() == 0)) ? null : id;
        } catch (Exception e) {
            return null;
        }
    }

    private static float scaledField(LLSDMap map, String key, float fallback) {
        return intField(map, key, Math.round(fallback * MATERIALS_MULTIPLIER)) / MATERIALS_MULTIPLIER;
    }

    /** Parse one material map (the value of a "Material" key). */
    public static SLMaterial fromLLSD(LLSDNode node) {
        if (!(node instanceof LLSDMap)) {
            return null;
        }
        LLSDMap map = (LLSDMap) node;
        float specR = 1.0f, specG = 1.0f, specB = 1.0f, specA = 1.0f;
        try {
            if (map.keyExists("SpecColor")) {
                LLSDNode color = map.byKey("SpecColor");
                if (color != null && color.getCount() >= 3) {
                    specR = (float) color.byIndex(0).asDouble();
                    specG = (float) color.byIndex(1).asDouble();
                    specB = (float) color.byIndex(2).asDouble();
                    if (color.getCount() >= 4) {
                        specA = (float) color.byIndex(3).asDouble();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return new SLMaterial(
                uuidField(map, "NormMap"),
                scaledField(map, "NormOffsetX", 0.0f),
                scaledField(map, "NormOffsetY", 0.0f),
                scaledField(map, "NormRepeatX", 1.0f),
                scaledField(map, "NormRepeatY", 1.0f),
                scaledField(map, "NormRotation", 0.0f),
                uuidField(map, "SpecMap"),
                scaledField(map, "SpecOffsetX", 0.0f),
                scaledField(map, "SpecOffsetY", 0.0f),
                scaledField(map, "SpecRepeatX", 1.0f),
                scaledField(map, "SpecRepeatY", 1.0f),
                scaledField(map, "SpecRotation", 0.0f),
                specR, specG, specB, specA,
                intField(map, "SpecExp", 51),
                intField(map, "EnvIntensity", 0),
                intField(map, "DiffuseAlphaMode", DIFFUSE_ALPHA_MODE_BLEND),
                intField(map, "AlphaMaskCutoff", 0));
    }
}
