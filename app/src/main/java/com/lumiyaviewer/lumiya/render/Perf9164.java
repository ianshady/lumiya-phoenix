package com.lumiyaviewer.lumiya.render;

import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import java.util.Arrays;
import java.util.Objects;

/* BUILD 9.164: wide draw submission. Scans showed
 * ~3,400-4,650 draws/frame for 290-490 objects with
 * 9.125 batching saving only ~4-11% and instancing
 * near zero. Audit found why: (1) any face carrying
 * a material record -- PBR, legacy, or the shiny-byte
 * synthesis -- was excluded from batching AND
 * instancing, so a prim with one shiny face never
 * batched its other faces as a group with it and
 * never instanced at all; (2) one grouped face
 * disagreeing that frame (async texture verdict)
 * fell the WHOLE prim back to per-face; (3) glow /
 * hover-text / particle objects were excluded from
 * instancing by the reused occlusion exemption even
 * though those features draw in separate loops and
 * the prim's pass-1 submission is identical;
 * (4) geometry over 65,536 vertices was excluded
 * from both paths by the 16-bit auxiliary index.
 *
 * Widenings, each provably identical state and
 * fail-open per group/face (never invisible):
 * material faces batch/instance when their records
 * are field-for-field identical (sameMaterial9164)
 * plus identical colour/glow/fullbright/diffuse/UV
 * (the existing static-state check) and per-frame
 * classification/auto-mask/map-loaded agreement;
 * a disagreeing group falls back alone; glow/hover/
 * particle objects instance; >64k-vertex geometry
 * uses 32-bit auxiliary indices on the GL30 tier.
 * Pass 2 (blended ordering), pass 3/HUD (9.29
 * fence), rigged, flexi, TextureAnim, live media,
 * picked, worn, animated linksets, glow-source and
 * shadow-caster passes are untouched.
 *
 * Toggle gl_wide_batching (default ON, 3D
 * performance options). OFF is the exact 9.163
 * submission: classic-only groups, whole-prim
 * fallback, classic/no-glow instancing candidates,
 * 16-bit index space only. Plans are built widened
 * either way (classic groups are the same partition
 * classes), so flipping the toggle live needs no
 * rebuild; only submission eligibility changes. */
public final class Perf9164 {
    private Perf9164() {
    }

    public static volatile long matGroups9164;
    public static volatile long matGroupFaces9164;
    public static volatile long groupFallbacks9164;
    public static volatile long instWideGroups9164;
    public static volatile long instWideInstances9164;
    public static volatile long wideIndexDraws9164;

    public static boolean enabled9164() {
        try {
            return com.lumiyaviewer.lumiya.GlobalOptions
                    .INSTANCE.getInstance()
                    .wideBatchingEnabled;
        } catch (Throwable t) {
            return true;
        }
    }

    /* Field-for-field material-record equality: every
     * quantity applyFaceMaterial stages, cullOffFace
     * and legacyEmissive read, classification reads,
     * plus identity fields. Arrays elementwise
     * (Float.compare via Arrays.equals), UUIDs by
     * equals. Null equals only null (classic). */
    public static boolean sameMaterial9164(
            FaceMaterial a, FaceMaterial b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.pbr == b.pbr
                && a.fromLegacy == b.fromLegacy
                && a.metallicFactor == b.metallicFactor
                && a.roughnessFactor == b.roughnessFactor
                && Objects.equals(a.metallicRoughnessTexture,
                        b.metallicRoughnessTexture)
                && Arrays.equals(a.metallicRoughnessMatrix,
                        b.metallicRoughnessMatrix)
                && Objects.equals(a.emissiveTexture,
                        b.emissiveTexture)
                && Arrays.equals(a.emissiveMatrix,
                        b.emissiveMatrix)
                && Arrays.equals(a.emissiveFactor,
                        b.emissiveFactor)
                && a.alphaMode == b.alphaMode
                && a.alphaCutoff == b.alphaCutoff
                && a.doubleSided == b.doubleSided
                && Objects.equals(a.normalTexture,
                        b.normalTexture)
                && Arrays.equals(a.normalMatrix,
                        b.normalMatrix)
                && a.normalScale == b.normalScale
                && Objects.equals(a.specularTexture,
                        b.specularTexture)
                && Arrays.equals(a.specularMatrix,
                        b.specularMatrix)
                && Arrays.equals(a.specularColor,
                        b.specularColor)
                && a.specularExponent == b.specularExponent
                && a.envIntensity == b.envIntensity
                && a.specularIntensity == b.specularIntensity
                && Arrays.equals(a.baseColorFactor,
                        b.baseColorFactor)
                && Objects.equals(a.baseColorTexture,
                        b.baseColorTexture)
                && Objects.equals(a.pbrMaterialID,
                        b.pbrMaterialID)
                && a.pbrResolved == b.pbrResolved;
    }

    /* Auxiliary index type for a prim: 5123
     * (UNSIGNED_SHORT) inside 16-bit space, 5125
     * (UNSIGNED_INT) beyond it, 0 = not submittable
     * grouped (wide geometry without the toggle, or
     * on the GL20 tier where 32-bit indices are an
     * extension this build does not assume). */
    public static int indexType9164(int vertexCount,
            boolean hasGL30, boolean wideEnabled) {
        if (vertexCount <= 0) {
            return 0;
        }
        if (vertexCount <= 65536) {
            return 5123;
        }
        return wideEnabled && hasGL30 ? 5125 : 0;
    }

    /* Pure object-level instancing gate for the wide
     * path: the exclusions that change the prim's own
     * pass-1 submission stay (picked, worn, animated
     * linkset/true animesh, media, flexi,
     * TextureAnim); glow/hover/particles draw in
     * separate loops and no longer exclude. */
    public static boolean instanceObjectWide9164(
            boolean invisible, boolean picked,
            boolean attachment, boolean animatedLinkset,
            boolean mediaFace, boolean textureAnimOn,
            boolean flexible) {
        return !invisible && !picked && !attachment
                && !animatedLinkset && !mediaFace
                && !textureAnimOn && !flexible;
    }

    public static String summary9164() {
        return "wide=" + (enabled9164() ? 1 : 0)
                + " matGroups=" + matGroups9164
                + " matGroupFaces=" + matGroupFaces9164
                + " groupFallbacks=" + groupFallbacks9164
                + " instWideGroups=" + instWideGroups9164
                + " instWideInstances="
                + instWideInstances9164
                + " wideIndexDraws=" + wideIndexDraws9164
                + " batchDrawsLast="
                + com.lumiyaviewer.lumiya.render.drawable
                        .DrawBatching.lastFrameDraws
                + " batchFacesLast="
                + com.lumiyaviewer.lumiya.render.drawable
                        .DrawBatching.lastFrameFaces
                + " batchSavedLast="
                + com.lumiyaviewer.lumiya.render.drawable
                        .DrawBatching.lastFrameSaved()
                + " instGroupsLast="
                + com.lumiyaviewer.lumiya.render.drawable
                        .CrossObjectInstancing.lastGroups
                + " instSavedLast="
                + com.lumiyaviewer.lumiya.render.drawable
                        .CrossObjectInstancing.lastSaved;
    }

    public static void resetForTest() {
        matGroups9164 = 0L;
        matGroupFaces9164 = 0L;
        groupFallbacks9164 = 0L;
        instWideGroups9164 = 0L;
        instWideInstances9164 = 0L;
        wideIndexDraws9164 = 0L;
    }
}
