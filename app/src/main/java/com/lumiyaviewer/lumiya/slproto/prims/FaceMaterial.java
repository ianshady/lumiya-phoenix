package com.lumiyaviewer.lumiya.slproto.prims;

import android.opengl.Matrix;
import java.util.UUID;

/**
 * BUILD 7.1 (materials-specular-audit.md S5 step 1): the
 * per-face material record that carries a face's material
 * quantities past application to the draw.
 *
 * Until 7.1 a material died at application: SLObjectInfo's
 * gltfFace forwarded only the glTF base colour (texture +
 * tint) into the effective TE face, and the legacy
 * LLMaterial was never ingested at all, so nothing
 * downstream of application could shade specular, normal,
 * metallic or emissive terms -- the shaders have none. A
 * PrimDrawParams now carries one of these per TE face
 * (sparse: null where the face has no material), built by
 * SLObjectInfo's application pass from exactly one of three
 * sources, in Firestorm's precedence:
 *
 *   1. a glTF PBR material (the RenderMaterialIDs volume
 *      field) -- pbr == true;
 *   2. a legacy LLMaterial (the TE field-11 material ID,
 *      fetched through the RenderMaterials capability) --
 *      pbr == false, fromLegacy == true;
 *   3. the TE shiny byte, synthesised per Firestorm's
 *      fallback (llvovolume.cpp, the draw-info fill: shiny
 *      level {0,1,2,3} -> specular intensity
 *      {0, 0.25, 0.5, 0.75} in a grey specular colour, and
 *      mEnvIntensity = the same value) -- pbr == false,
 *      fromLegacy == false. BUILD 9.102: the Blinn
 *      exponent follows Firestorm's specular LUT,
 *      368 * intensity^2 (23/92/207), not the fixed
 *      LLMaterial default 51, and the grey tint is
 *      linearized (pow(intensity, 2.2)); the broad, hot
 *      fixed-51 lobe amplified facet contrast on dark
 *      shiny fronts (kitchen cabinets).
 *
 * The per-map UV matrices are composed at application time
 * (the draw uploads them verbatim): for PBR, each map's own
 * glTF texture transform in the same convention gltfFace
 * applies to the base map; for legacy, the material's
 * transform composed over the TE face's own transform, as
 * Firestorm composes them. A null matrix means the map is
 * absent; the base map keeps the face's own matrix.
 */
public final class FaceMaterial {
    public final boolean pbr;
    public final boolean fromLegacy;

    // PBR quantities (pbr == true).
    public final float metallicFactor;
    public final float roughnessFactor;
    public final UUID metallicRoughnessTexture;
    public final float[] metallicRoughnessMatrix;
    public final UUID emissiveTexture;
    public final float[] emissiveMatrix;
    public final float[] emissiveFactor; // rgb, linear
    public final int alphaMode;          // GLTFMaterial.ALPHA_MODE_*
    public final float alphaCutoff;
    public final boolean doubleSided;
    /* BUILD 9.110: base-colour identity for the dev
     * scanner (and any future draw need): the effective
     * baseColorFactor (rgba, linear), its texture, the
     * RenderMaterialIDs asset ID the record came from,
     * and whether that asset had resolved when the
     * record was built (false = 9.103 placeholder /
     * override-over-placeholder). Null/zero on legacy
     * and shiny records. The 19:18 Yoshidino scan could
     * not tell a resolved MASK material from a
     * placeholder, nor print the factor whose flat
     * green was on screen. */
    public final float[] baseColorFactor;
    public final UUID baseColorTexture;
    public final UUID pbrMaterialID;
    public final boolean pbrResolved;

    // Shared by both models: the tangent-space normal map.
    public final UUID normalTexture;
    public final float[] normalMatrix;
    public final float normalScale;

    // Legacy quantities (pbr == false).
    public final UUID specularTexture;
    public final float[] specularMatrix;
    public final float[] specularColor;  // rgb, linear (LLColor4 specular light colour)
    public final float specularExponent; // 0..255 wire value, as a float
    public final float envIntensity;     // 0..1 (wire U8 / 255 for legacy materials;
                                         // the shiny synthesis stores its intensity here too)
    public final float specularIntensity; // shiny-byte synthesis only: {0, .25, .5, .75}

    private FaceMaterial(boolean pbr, boolean fromLegacy,
                         float metallicFactor, float roughnessFactor,
                         UUID metallicRoughnessTexture, float[] metallicRoughnessMatrix,
                         UUID emissiveTexture, float[] emissiveMatrix, float[] emissiveFactor,
                         int alphaMode, float alphaCutoff, boolean doubleSided,
                         UUID normalTexture, float[] normalMatrix, float normalScale,
                         UUID specularTexture, float[] specularMatrix, float[] specularColor,
                         float specularExponent, float envIntensity, float specularIntensity,
                         float[] baseColorFactor, UUID baseColorTexture,
                         UUID pbrMaterialID, boolean pbrResolved) {
        this.pbr = pbr;
        this.fromLegacy = fromLegacy;
        this.metallicFactor = metallicFactor;
        this.roughnessFactor = roughnessFactor;
        this.metallicRoughnessTexture = metallicRoughnessTexture;
        this.metallicRoughnessMatrix = metallicRoughnessMatrix;
        this.emissiveTexture = emissiveTexture;
        this.emissiveMatrix = emissiveMatrix;
        this.emissiveFactor = emissiveFactor;
        this.alphaMode = alphaMode;
        this.alphaCutoff = alphaCutoff;
        this.doubleSided = doubleSided;
        this.normalTexture = normalTexture;
        this.normalMatrix = normalMatrix;
        this.normalScale = normalScale;
        this.specularTexture = specularTexture;
        this.specularMatrix = specularMatrix;
        this.specularColor = specularColor;
        this.specularExponent = specularExponent;
        this.envIntensity = envIntensity;
        this.specularIntensity = specularIntensity;
        this.baseColorFactor = baseColorFactor;
        this.baseColorTexture = baseColorTexture;
        this.pbrMaterialID = pbrMaterialID;
        this.pbrResolved = pbrResolved;
    }

    /**
     * The UV matrix for one (repeat, offset, rotation) triple,
     * built with exactly DrawablePrim.initFaceUVMatrix's
     * operations: T(offset + 0.5) * S(repeat), rotated by
     * -rotation about z, then T(-0.5). Rotation is in
     * radians, as TE faces store it.
     */
    public static float[] uvMatrix(float repeatU, float repeatV,
                                   float offsetU, float offsetV, float rotation) {
        float[] inner = new float[16];
        Matrix.setIdentityM(inner, 0);
        Matrix.translateM(inner, 0, offsetU + 0.5f, offsetV + 0.5f, 0.0f);
        Matrix.scaleM(inner, 0, repeatU, repeatV, 1.0f);
        float[] out = new float[16];
        Matrix.rotateM(out, 0, inner, 0, rotation / 0.017453292f, 0.0f, 0.0f, -1.0f);
        Matrix.translateM(out, 0, -0.5f, -0.5f, 0.0f);
        return out;
    }

    /** A glTF texture transform in gltfFace's convention. */
    public static float[] uvMatrixForGLTF(GLTFMaterial.TextureTransform t) {
        if (t == null) {
            return uvMatrix(1.0f, 1.0f, 0.0f, 0.0f, 0.0f);
        }
        return uvMatrix(t.getScaleU(), t.getScaleV(),
                t.getOffsetU(), (1.0f - t.getOffsetV()) - t.getScaleV(),
                -t.getRotation());
    }

    /** outer composed over inner: uv' = outer * (inner * uv). */
    public static float[] composeUV(float[] outer, float[] inner) {
        float[] out = new float[16];
        Matrix.multiplyMM(out, 0, outer, 0, inner, 0);
        return out;
    }

    public static FaceMaterial fromPBR(GLTFMaterial m) {
        return fromPBR(m, null, false);
    }

    /* BUILD 9.110: asset identity + resolved state
     * travel with the record (see fields). */
    public static FaceMaterial fromPBR(GLTFMaterial m,
            UUID pbrMaterialID, boolean pbrResolved) {
        return new FaceMaterial(true, false,
                m.getMetallicFactor(), m.getRoughnessFactor(),
                m.getMetallicRoughnessTexture(),
                m.getMetallicRoughnessTexture() != null
                        ? uvMatrixForGLTF(m.getMetallicRoughnessTransform()) : null,
                m.getEmissiveTexture(),
                m.getEmissiveTexture() != null
                        ? uvMatrixForGLTF(m.getEmissiveTransform()) : null,
                m.getEmissiveFactor().clone(),
                m.getAlphaMode(), m.getAlphaCutoff(), m.getDoubleSided(),
                m.getNormalTexture(),
                m.getNormalTexture() != null
                        ? uvMatrixForGLTF(m.getNormalTransform()) : null,
                m.getNormalScale(),
                null, null, null, 0.0f, 0.0f, 0.0f,
                m.getBaseColorFactor().clone(),
                m.getBaseColorTexture(),
                pbrMaterialID, pbrResolved);
    }

    /**
     * A legacy LLMaterial composed over its TE face.
     * faceMatrix is the TE face's own UV matrix; the
     * material's per-map transforms compose over it.
     */
    public static FaceMaterial fromLegacy(SLMaterial m, int shinyLevel) {
        /* BUILD 9.100: Firestorm llface.cpp generates
         * diffuse/normal/specular UV channels from
         * independent transforms -- the TE diffuse
         * transform is NOT composed into legacy map
         * matrices. Composing it tiled/rotated normal
         * and specular maps into a regular grid on
         * non-identity TE faces (kitchen cabinets). */
        float[] normalMatrix = null;
        if (m.normalID != null) {
            normalMatrix = uvMatrix(m.normalRepeatX,
                    m.normalRepeatY, m.normalOffsetX,
                    m.normalOffsetY, m.normalRotation);
        }
        float[] specularMatrix = null;
        float[] specColor;
        float specExponent;
        float envIntensity;
        if (m.specularID != null) {
            specularMatrix = uvMatrix(m.specularRepeatX,
                    m.specularRepeatY, m.specularOffsetX,
                    m.specularOffsetY, m.specularRotation);
            specColor = new float[]{m.specularColorR,
                    m.specularColorG, m.specularColorB};
            specExponent = m.specularExponent;
            envIntensity = m.envIntensity / 255.0f;
        } else {
            /* Firestorm llvovolume.cpp: shiny synthesis
             * stands unless a specular map exists;
             * normal-only legacy materials keep it
             * (often zero) instead of authored/default
             * white specular + env. */
            float intensity = 0.25f
                    * Math.max(0, Math.min(3, shinyLevel));
            /* BUILD 9.102: same Firestorm-LUT synthesis
             * as fromShiny (was exponent intensity*255
             * with a raw tint). Legacy materials WITH a
             * specular map above are untouched. */
            float lin = (float) Math.pow(intensity, 2.2);
            specColor = new float[]{lin, lin, lin};
            specExponent = 368.0f * intensity * intensity;
            envIntensity = intensity;
        }
        return new FaceMaterial(false, true,
                0.0f, 1.0f,
                null, null,
                null, null, null,
                m.diffuseAlphaMode, m.alphaMaskCutoff / 255.0f, false,
                m.normalID, normalMatrix, 1.0f,
                m.specularID, specularMatrix,
                specColor, specExponent, envIntensity, 0.0f,
                null, null, null, false);
    }

    /**
     * The shiny-byte synthesis (Firestorm's fallback for a
     * face with no material at all): specular intensity from
     * the {0, 0.25, 0.5, 0.75} table in a grey specular
     * colour, envIntensity = the same value. BUILD 9.102:
     * exponent = Firestorm's specular LUT value
     * 368 * intensity^2 (shiny 1/2/3 -> 23/92/207; was a
     * fixed 51 for all levels, much broader than Firestorm
     * at shiny 2/3) and the tint is linearized with
     * pow(intensity, 2.2) (Firestorm linearizes spec.rgb;
     * the raw tint was hotter). Callers pass shinyLevel in
     * 0..3; level 0 yields null (no specular at all,
     * Firestorm's rule).
     */
    public static FaceMaterial fromShiny(int shinyLevel) {
        if (shinyLevel <= 0) {
            return null;
        }
        float intensity = 0.25f * shinyLevel;
        float lin = (float) Math.pow(intensity, 2.2);
        return new FaceMaterial(false, false,
                0.0f, 1.0f,
                null, null,
                null, null, null,
                GLTFMaterial.ALPHA_MODE_OPAQUE, 0.5f, false,
                null, null, 1.0f,
                null, null, new float[]{lin, lin, lin},
                368.0f * intensity * intensity,
                intensity, intensity,
                null, null, null, false);
    }
}
