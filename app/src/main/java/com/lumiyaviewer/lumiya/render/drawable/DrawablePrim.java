package com.lumiyaviewer.lumiya.render.drawable;

import android.opengl.GLES10;
import android.opengl.GLES11;
import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.core.view.ViewCompat;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.AvatarTextures;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.render.picking.IntersectInfo;
import com.lumiyaviewer.lumiya.render.shaders.FlexiPrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.BakesOnMesh;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimFlexibleInfo;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawablePrim.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u0082\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u000b\n\u0002\b\n\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 A2\u00020\u0001:\u0001AB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fJ(\u0010 \u001a\u00020\n2\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020\u00122\b\u0010$\u001a\u0004\u0018\u00010%2\u0006\u0010&\u001a\u00020\nJ\\\u0010'\u001a\u00020\n2\u0006\u0010!\u001a\u00020\"2\u0006\u0010\u0004\u001a\u00020\u00052\b\u0010(\u001a\u0004\u0018\u00010)2\u0006\u0010#\u001a\u00020\u00122\u0006\u0010&\u001a\u00020\n2\u0006\u0010*\u001a\u00020\n2\b\u0010+\u001a\u0004\u0018\u00010\r2\u0006\u0010,\u001a\u00020\u00102\u0006\u0010-\u001a\u00020\n2\u0006\u0010.\u001a\u00020\nH\u0002JJ\u0010/\u001a\u00020\n2\u0006\u0010!\u001a\u00020\"2\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010&\u001a\u00020\n2\u0006\u0010*\u001a\u00020\n2\b\u0010+\u001a\u0004\u0018\u00010\r2\u0006\u0010,\u001a\u00020\u00102\u0006\u0010-\u001a\u00020\n2\u0006\u0010.\u001a\u00020\nH\u0002J(\u00100\u001a\u00020\n2\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020\u00122\b\u0010$\u001a\u0004\u0018\u00010%2\u0006\u0010&\u001a\u00020\nJ\u0016\u00101\u001a\u00020\n2\u0006\u0010!\u001a\u00020\"2\u0006\u0010&\u001a\u00020\nJ\u0018\u00102\u001a\u0004\u0018\u0001032\u0006\u00104\u001a\u0002052\u0006\u00106\u001a\u000205J\u0016\u00107\u001a\u00020\u00122\u0006\u0010!\u001a\u00020\"2\u0006\u00108\u001a\u000209J\u001a\u0010:\u001a\u00020\n2\u0006\u0010&\u001a\u00020\n2\b\u0010+\u001a\u0004\u0018\u00010\rH\u0002J\u0006\u0010;\u001a\u00020\u0012J(\u0010<\u001a\u00020\u001d2\u0006\u0010=\u001a\u00020>2\u0006\u0010?\u001a\u00020>2\u0006\u0010@\u001a\u00020\u00102\u0006\u0010&\u001a\u00020\nH\u0002R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\r\u0018\u00010\fX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000eR\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u0014\u001a\u00020\u0012¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u000e\u0010\u0016\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006B"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/drawable/DrawablePrim;", "", "primDrawParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "drawableGeometry", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "(Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;)V", "FaceColorsIDs", "", "FaceCount", "", "FaceTextures", "", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture;", "[Lcom/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture;", "FaceUVMatrices", "", "drawingTextureEnabled", "", "firstFace", "isRiggedMesh", "()Z", "isSingleFace", "riggingFitsGL20", "singleFaceColor", "singleFaceMatrix", "singleFaceTexture", "volumeGeometry", "ApplyJointTranslations", "", "meshJointTranslations", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "Draw", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "z", "primFlexibleInfo", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo;", "i", "DrawFace", "glLoadableBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "i2", "drawableFaceTexture", "floats", "i3", "i4", "DrawFaceFast20", "DrawFast20", "DrawRigged30", "IntersectRay", "Lcom/lumiyaviewer/lumiya/render/picking/IntersectInfo;", "vector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "vector33", "UpdateRigged", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "getFaceRenderMask", "hasExtendedBones", "initFaceUVMatrix", "textureEntryFace", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "textureEntryFace2", "floats2", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawablePrim {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int RENDER_PASS_ALL = 3;
    public static final int RENDER_PASS_OPAQUE = 1;
    public static final int RENDER_PASS_TRANSPARENT = 2;
    private final int[] FaceColorsIDs;
    private final int FaceCount;
    private final DrawableFaceTexture[] FaceTextures;
    private final float[] FaceUVMatrices;
    private boolean drawingTextureEnabled;
    private boolean firstFace;
    private final boolean isRiggedMesh;
    private final boolean isSingleFace;
    private final boolean riggingFitsGL20;
    private final int singleFaceColor;
    /* BUILD 9.30: single-face TE glow, for the Firestorm
     * auto alpha-mask qualification (glow must be 0).
     * Multi-face glow rides FaceColorsIDs' second slot,
     * previously written 0 and never read. */
    private final float singleFaceGlow;
    /* BUILD 9.71: TE fullbright bit per face (parsed
     * since recovery, never consumed until now). */
    private final boolean singleFaceFullbright;
    private final boolean[] faceFullbright;
    private final float[] singleFaceMatrix;
    private final DrawableFaceTexture singleFaceTexture;
    private final DrawableGeometry volumeGeometry;
    /* BUILD 7.1 (materials): per-geometry-face material draw
     * state built from PrimDrawParams.faceMaterial(faceID);
     * null array (and null entries) where the prim carries no
     * material records -- the pre-7.1 state of every prim. */
    private final FaceMaterialDraw[] faceMaterialDraws;
    private final FaceMaterialDraw singleFaceMaterialDraw;
    /* BUILD 9.44 (FPS audit #4): per-DrawFast20 uniform
     * submission cache (passes 1/2 only; HUD pass 3 stages
     * exactly as before). Reset at every DrawFast20 entry, so
     * no state can leak across prims or programs: within one
     * prim draw the program is fixed, and each cache entry is
     * recorded only at the point the upload actually happens
     * (a placeholder-suppressed face returns before the
     * tex-matrix/material staging and must not claim it). */
    private boolean uniformCacheEnabled;
    private boolean cachedColorValid;
    private int cachedColor;
    private boolean cachedTexMatrixValid;
    private final float[] cachedTexMatrix = new float[16];
    private int cachedClassicAutoMask;
    private boolean cachedClassicFullbright;
    private float cachedClassicGlow;

    /* BUILD 7.1 (materials): one face's material record plus
     * the texture holders for its maps. Unit assignment in the
     * shader stage: unit 1 = metallic-roughness (PBR) or the
     * legacy specular map, unit 2 = normal map, unit 3 =
     * emissive map; unit 0 stays the diffuse face texture. */
    private static final class FaceMaterialDraw {
        final FaceMaterial material;
        final DrawableFaceTexture mapUnit1;
        final DrawableFaceTexture normalMap;
        final DrawableFaceTexture emissiveMap;

        FaceMaterialDraw(FaceMaterial material, AvatarBakes bakes) {
            this.material = material;
            UUID map1 = material.pbr ? material.metallicRoughnessTexture : material.specularTexture;
            this.mapUnit1 = map1 != null ? new DrawableFaceTexture(faceTextureParams(map1, bakes)) : null;
            this.normalMap = material.normalTexture != null ? new DrawableFaceTexture(faceTextureParams(material.normalTexture, bakes)) : null;
            this.emissiveMap = material.emissiveTexture != null ? new DrawableFaceTexture(faceTextureParams(material.emissiveTexture, bakes)) : null;
        }
    }
    public static final DrawableTextureParams faceTextureParams(UUID uuid, AvatarBakes avatarBakes) {
        return INSTANCE.faceTextureParams(uuid, avatarBakes);
    }

    public DrawablePrim(PrimDrawParams primDrawParams, DrawableGeometry drawableGeometry) {
        DrawableFaceTexture drawableFaceTexture;
        Intrinsics.checkNotNullParameter(primDrawParams, "primDrawParams");
        Intrinsics.checkNotNullParameter(drawableGeometry, "drawableGeometry");
        this.volumeGeometry = drawableGeometry;
        boolean isFacesCombined = drawableGeometry.getFacesCombined();
        this.isRiggedMesh = drawableGeometry.getIsRiggedMesh();
        this.riggingFitsGL20 = this.isRiggedMesh ? drawableGeometry.riggingFitsGL20() : false;
        this.FaceCount = drawableGeometry.getFaceCount();
        SLTextureEntry textures = primDrawParams.getTextures();
        if (textures == null) {
            this.isSingleFace = false;
            this.singleFaceColor = 0;
            this.singleFaceGlow = 0.0f;
            this.singleFaceFullbright = false;
            this.faceFullbright = new boolean[this.FaceCount];
            this.singleFaceTexture = null;
            this.singleFaceMatrix = null;
            this.FaceColorsIDs = new int[this.FaceCount * 2];
            this.FaceTextures = new DrawableFaceTexture[this.FaceCount];
            this.FaceUVMatrices = new float[this.FaceCount * 16];
            this.faceMaterialDraws = null;
            this.singleFaceMaterialDraw = null;
            return;
        }
        SLTextureEntryFace textureEntryFace = textures.getDefaultTexture();
        if (textures.isSingleFace() && isFacesCombined) {
            this.isSingleFace = true;
            this.singleFaceMatrix = new float[16];
            SLTextureEntryFace textureEntryFace2 = textures.GetFace(0);
            if (textureEntryFace2 != null) {
                this.singleFaceColor = textureEntryFace2.getRGBA(textureEntryFace);
                this.singleFaceGlow = textureEntryFace2.getGlow(textureEntryFace);
                this.singleFaceFullbright = (textureEntryFace2.getMaterial(textureEntryFace)
                        & MutableSLTextureEntryFace.FULLBRIGHT_MASK) != 0;
                UUID textureID = textureEntryFace2.getTextureID(textureEntryFace);
                if (textureID != null) {
                    drawableFaceTexture = new DrawableFaceTexture(INSTANCE.faceTextureParams(textureID, primDrawParams.getBakes()));
                } else {
                    drawableFaceTexture = null;
                }
                this.singleFaceTexture = drawableFaceTexture;
                initFaceUVMatrix(textureEntryFace, textureEntryFace2, this.singleFaceMatrix, 0);
            } else {
                this.singleFaceColor = 0;
                this.singleFaceGlow = 0.0f;
                this.singleFaceFullbright = false;
                this.singleFaceTexture = null;
            }
            this.faceFullbright = null;
            this.FaceColorsIDs = null;
            this.FaceTextures = null;
            this.FaceUVMatrices = null;
            FaceMaterial singleMaterial = primDrawParams.faceMaterial(0);
            this.singleFaceMaterialDraw = singleMaterial != null ? new FaceMaterialDraw(singleMaterial, primDrawParams.getBakes()) : null;
            this.faceMaterialDraws = null;
            return;
        }
        this.isSingleFace = false;
        this.singleFaceColor = 0;
        this.singleFaceGlow = 0.0f;
        this.singleFaceFullbright = false;
        this.faceFullbright = new boolean[this.FaceCount];
        this.singleFaceTexture = null;
        this.singleFaceMatrix = null;
        this.FaceColorsIDs = new int[this.FaceCount * 2];
        this.FaceTextures = new DrawableFaceTexture[this.FaceCount];
        this.FaceUVMatrices = new float[this.FaceCount * 16];
        this.faceMaterialDraws = new FaceMaterialDraw[this.FaceCount];
        this.singleFaceMaterialDraw = null;
        int i = 0;
        int i2 = this.FaceCount;
        for (int j = 0; j < i2; j++) {
            SLTextureEntryFace textureEntryFace3 = textures.GetFace(drawableGeometry.getFaceID(j));
            if (textureEntryFace3 != null) {
                this.FaceColorsIDs[i] = textureEntryFace3.getRGBA(textureEntryFace);
                this.FaceColorsIDs[i + 1] = Float.floatToIntBits(textureEntryFace3.getGlow(textureEntryFace));
                this.faceFullbright[j] = (textureEntryFace3.getMaterial(textureEntryFace)
                        & MutableSLTextureEntryFace.FULLBRIGHT_MASK) != 0;
                UUID textureID2 = textureEntryFace3.getTextureID(textureEntryFace);
                if (textureID2 != null) {
                    this.FaceTextures[j] = new DrawableFaceTexture(INSTANCE.faceTextureParams(textureID2, primDrawParams.getBakes()));
                }
                initFaceUVMatrix(textureEntryFace, textureEntryFace3, this.FaceUVMatrices, j * 16);
            }
            FaceMaterial faceMaterial = primDrawParams.faceMaterial(drawableGeometry.getFaceID(j));
            if (faceMaterial != null) {
                this.faceMaterialDraws[j] = new FaceMaterialDraw(faceMaterial, primDrawParams.getBakes());
            }
            i += 2;
        }
    }

    /* BUILD 39 (release line): enumerate this prim's face texture holders
       (single-face and per-face forms) for TextureRefresher. */
    public final void collectFaceTextures(java.util.Collection<DrawableFaceTexture> out) {
        Intrinsics.checkNotNullParameter(out, "out");
        DrawableFaceTexture single = this.singleFaceTexture;
        if (single != null) {
            out.add(single);
        }
        DrawableFaceTexture[] faces = this.FaceTextures;
        if (faces != null) {
            for (DrawableFaceTexture face : faces) {
                if (face != null) {
                    out.add(face);
                }
            }
        }
        FaceMaterialDraw singleMat = this.singleFaceMaterialDraw;
        if (singleMat != null) {
            collectMaterialTextures(out, singleMat);
        }
        FaceMaterialDraw[] matFaces = this.faceMaterialDraws;
        if (matFaces != null) {
            for (FaceMaterialDraw matFace : matFaces) {
                if (matFace != null) {
                    collectMaterialTextures(out, matFace);
                }
            }
        }
    }

    private static void collectMaterialTextures(java.util.Collection<DrawableFaceTexture> out, FaceMaterialDraw draw) {
        if (draw.mapUnit1 != null) {
            out.add(draw.mapUnit1);
        }
        if (draw.normalMap != null) {
            out.add(draw.normalMap);
        }
        if (draw.emissiveMap != null) {
            out.add(draw.emissiveMap);
        }
    }

    /* BUILD 7.1 (materials): bind one material map on its
     * texture unit, leaving unit 0 (the diffuse face texture
     * and RenderContext's binding bookkeeping) untouched.
     * Returns false when the texture is not loaded yet -- the
     * holder has requested it and the face shades factor-only
     * until it lands. */
    private static boolean bindMaterialTexture(RenderContext renderContext, int unit, DrawableFaceTexture holder) {
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0 + unit);
        boolean bound = holder.GLDraw(renderContext);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        return bound;
    }

    /* BUILD 7.1 (materials): stage one face's material state
     * into the current prim program before its draw. Called
     * for EVERY face in the GL20 draw paths, so the program
     * never carries a previous face's mode: a null draw, the
     * highlight pass, or the gl_materials toggle being off all
     * reset uMatMode to 0 -- the pre-7.1 diffuse-only path,
     * which the classic shader branch reproduces verbatim. */
    /* BUILD 9.63: tint alpha 1 is the inverted-alpha top
     * byte being zero (vColor alpha = (255-top)/255). */
    /* BUILD 9.79: glTF doubleSided face draws with cull
     * off (AlphaMaskPolicy.doubleSidedCullOff). Callers
     * save the exact cull state via glIsEnabled(2884)
     * and restore it after the face -- never blindly
     * re-enable: the glow source pass and sky draw with
     * cull already off, and a double-sided face there
     * must leave it off. Non-double-sided faces (the
     * overwhelming majority) issue no GL state calls. */
    private static boolean cullOffFace(FaceMaterialDraw draw) {
        return AlphaMaskPolicy.doubleSidedCullOff(draw != null,
                draw != null && draw.material.pbr,
                draw != null && draw.material.doubleSided);
    }

    private static boolean legacyEmissive(FaceMaterialDraw draw, int color,
            int passMask, boolean highlight) {
        return AlphaMaskPolicy.legacyEmissiveEligible(draw != null,
                draw != null && draw.material.pbr,
                draw != null && draw.material.fromLegacy,
                draw != null ? draw.material.alphaMode : 0,
                ((-16777216) & color) == 0, passMask, highlight);
    }

    /* BUILD 9.77 halo early-out: any face with TE
     * glow > 0. Read from the same storage the draw
     * stages from (singleFaceGlow / FaceColorsIDs
     * second slot), so the scan can never disagree
     * with the source pass. */
    public final boolean hasGlowFace() {
        if (this.isSingleFace) {
            return this.singleFaceGlow > 0.0f;
        }
        int[] colors = this.FaceColorsIDs;
        if (colors == null) {
            return false;
        }
        for (int i = 1; i < colors.length; i += 2) {
            if (Float.intBitsToFloat(colors[i]) > 0.0f) {
                return true;
            }
        }
        return false;
    }

    private final void applyFaceMaterial(RenderContext renderContext, FaceMaterialDraw draw, boolean highlight, boolean autoMask, int passMask, boolean legacyEmissive, boolean fullbright, float glow) {
        PrimProgram prog = renderContext.getCurPrimProgram();
        if (prog == null) {
            return;
        }
        /* BUILD 7.3 (safe harbour): a program linked from
         * shaders without the material stage (the restored
         * pre-7.1 shader set) has NO material uniforms --
         * uMatMode and every sibling location are -1. Skip
         * ALL staging in that case: the glUniform calls would
         * be inert, but the unit 1-3 texture binds in
         * bindMaterialTexture are real GL state and must not
         * happen when the program has no such samplers.
         * With no staging at all, the draw is exactly the
         * pre-7.1 path. (When the material shaders return,
         * uMatMode != -1 and this guard is transparent.) */
        if (prog.uMatMode == -1) {
            return;
        }
        /* BUILD 9.63: staged for EVERY face before any arm
         * returns, like uAlphaCutoff -- no face may inherit a
         * previous face's emissive mask. prim_30.fsh has no
         * such uniform (location -1, inert: LaraX sheer). */
        GLES20.glUniform1f(prog.uLegacyEmissive, legacyEmissive ? 1.0f : 0.0f);
        /* BUILD 9.79: blended discard floor staged for
         * EVERY face beside uLegacyEmissive, before any
         * early return -- pass 2 gets Firestorm's 0.004,
         * pass 3/HUD/highlight keep 0.1 exactly
         * (AlphaMaskPolicy.blendedAlphaFloor). prim_30 and
         * the opaque pair have no such uniform (location
         * -1, inert: LaraX/Holly fences). The DrawFaceFast20
         * classic cache may skip this staging on a repeat
         * face, but the floor depends only on the pass and
         * the cache is reset per DrawFast20 (single pass),
         * so a skipped repeat inherits the same floor. */
        GLES20.glUniform1f(prog.uAlphaFloor,
                AlphaMaskPolicy.blendedAlphaFloor(passMask, highlight));
        /* BUILD 9.95: dynamic-light/shadow receivers are
         * world pass 1/2 only. Pass 3 (HUD, non-rigged
         * worn, highlight) and the selection outline
         * stage count 0 / shadow off per face, so no
         * face inherits another pass's receiver state. */
        prog.stageDynamicLighting(renderContext,
                passMask != 3 && !highlight);
        if (renderContext.shadowCasterPass) {
            /* BUILD 9.95 caster: uMatMode 5 packs depth,
             * diffuse-alpha cutoff discard only. */
            GLES20.glUniform1f(prog.uFullbright, 0.0f);
            GLES20.glUniform1f(prog.uGlow, 0.0f);
            GLES20.glUniform1i(prog.uMatMode, 5);
            GLES20.glUniform1f(prog.uAlphaCutoff,
                    autoMask ? AlphaMaskPolicy.CUTOFF
                            : classificationCutoff(draw, passMask));
            return;
        }
        if (renderContext.glowSourcePass) {
            /* BUILD 9.77 halo source: raw TE glow (the
             * selector scales the composite, not the
             * source -- Firestorm parity), fullbright off,
             * uMatMode 4 emits diffuse x texel.a x glow in
             * the opaque fragments and discards in the
             * alpha-pool fragments. Mask cutoff staged as
             * the classic arm; no material maps bind. */
            GLES20.glUniform1f(prog.uFullbright, 0.0f);
            GLES20.glUniform1f(prog.uGlow,
                    highlight ? 0.0f : Math.min(Math.max(glow, 0.0f), 1.0f));
            GLES20.glUniform1i(prog.uMatMode, 4);
            GLES20.glUniform1f(prog.uAlphaCutoff,
                    autoMask ? AlphaMaskPolicy.CUTOFF
                            : classificationCutoff(draw, passMask));
            return;
        }
        /* BUILD 9.71: fullbright + glow staged for EVERY
         * face beside uLegacyEmissive, before any early
         * return, so no face inherits a previous face's
         * state. Highlight stages both 0. */
        GLES20.glUniform1f(prog.uFullbright,
                AlphaMaskPolicy.fullbrightStaged(renderContext.fullbrightEnabled,
                        fullbright, draw != null && draw.material.pbr,
                        highlight) ? 1.0f : 0.0f);
        GLES20.glUniform1f(prog.uGlow,
                AlphaMaskPolicy.glowStaged(glow,
                        renderContext.glowGain, highlight));
        if (draw == null || highlight || !renderContext.materialsEnabled) {
            /* BUILD 9.32: highlight stages the selection
             * outline rim (uMatMode 3, SelectionOutline)
             * instead of the red fill, with the camera
             * position the rim needs. */
            GLES20.glUniform1i(prog.uMatMode, highlight ? 3 : 0);
            if (highlight) {
                LLVector3 cam = renderContext.frameCamera;
                GLES20.glUniform3f(prog.uCameraPosition, cam.getX(), cam.getY(), cam.getZ());
            }
            /* BUILD 9.30: stage the auto alpha-mask cutoff
             * for mask-routed faces (opaque pass, Firestorm
             * 0.33); -1 restores the classic branch exactly
             * (prim_opaque no discard, prim discard < 0.1).
             * Highlight never masks. Staged for every face
             * so no face inherits a previous face's cutoff.
             * BUILD 9.34: with Materials shading off, a MASK
             * record retained for classification still stages
             * its cutoff (classificationCutoff) -- the face
             * classified opaque by alphaMode must cut its
             * alpha-cut texels there, not draw them solid.
             * Shading stays mode 0; no material maps bind.
             * BUILD 9.35: that cutoff stages in pass 1 ONLY.
             * 9.34 staged it in the blended pass too, where a
             * tint-partial MASK face (tint < 1 forces pass 2)
             * discarded t*a below the cutoff -- a sheer
             * applier layer at cutoff 0.5 vanished entirely.
             * Firestorm stages the mask cutoff only in its
             * alpha-mask pass; the alpha pool discards only
             * below MINIMUM_ALPHA 0.004. HUD pass 3 stages -1
             * exactly as before (subsumed by the pass-1 gate). */
            GLES20.glUniform1f(prog.uAlphaCutoff,
                    autoMask && !highlight ? AlphaMaskPolicy.CUTOFF
                            : !highlight
                                    ? classificationCutoff(draw, passMask) : -1.0f);
            return;
        }
        FaceMaterial m = draw.material;
        GLES20.glUniform1i(prog.uMatMode, m.pbr ? 1 : 2);
        LLVector3 cam = renderContext.frameCamera;
        GLES20.glUniform3f(prog.uCameraPosition, cam.getX(), cam.getY(), cam.getZ());
        GLES20.glUniform1i(prog.sMRTexture, 1);
        GLES20.glUniform1i(prog.sNormalTexture, 2);
        GLES20.glUniform1i(prog.sEmissiveTexture, 3);
        boolean useMR = false;
        boolean useSpec = false;
        if (m.pbr) {
            GLES20.glUniform1f(prog.uMetallic, m.metallicFactor);
            GLES20.glUniform1f(prog.uRoughness, m.roughnessFactor);
            GLES20.glUniform3f(prog.uEmissiveFactor, m.emissiveFactor[0], m.emissiveFactor[1], m.emissiveFactor[2]);
            /* BUILD 9.35: MASK cutoff in pass 1 only, as in
             * the Materials-off arm above -- a tint-partial
             * MASK face in blended pass 2 blends at the
             * 0.004 floor (Firestorm alpha pool), it is not
             * cut at the mask cutoff. */
            GLES20.glUniform1f(prog.uAlphaCutoff, classificationCutoff(draw, passMask));
            if (draw.mapUnit1 != null) {
                useMR = bindMaterialTexture(renderContext, 1, draw.mapUnit1);
                if (m.metallicRoughnessMatrix != null) {
                    GLES20.glUniformMatrix4fv(prog.uTexMatrixMR, 1, false, m.metallicRoughnessMatrix, 0);
                }
            }
        } else {
            GLES20.glUniform3f(prog.uSpecColor, m.specularColor[0], m.specularColor[1], m.specularColor[2]);
            GLES20.glUniform1f(prog.uSpecExponent, m.specularExponent);
            GLES20.glUniform1f(prog.uEnvIntensity, m.envIntensity);
            GLES20.glUniform3f(prog.uEmissiveFactor, 0.0f, 0.0f, 0.0f);
            /* Legacy alphaMode carries Linden's
             * DiffuseAlphaMode enum (MASK == 2), not glTF's.
             * BUILD 9.31: a shiny/legacy-NONE/MASK face can
             * now be auto-mask-routed (Firestorm parity);
             * stage max(material cutoff, mask floor) for it
             * or it would draw transparent texels solid in
             * the opaque pass. Highlight never reaches this
             * branch (early return above).
             * BUILD 9.35: the material cutoff inside is
             * pass-1-gated (classificationCutoff), as in the
             * other arms; auto-mask routing is pass 1 by
             * construction, so its floor is unaffected. */
            GLES20.glUniform1f(prog.uAlphaCutoff, AlphaMaskPolicy.stagedCutoff(autoMask,
                    classificationCutoff(draw, passMask)));
            if (draw.mapUnit1 != null) {
                useSpec = bindMaterialTexture(renderContext, 1, draw.mapUnit1);
                if (m.specularMatrix != null) {
                    GLES20.glUniformMatrix4fv(prog.uTexMatrixMR, 1, false, m.specularMatrix, 0);
                }
            }
        }
        GLES20.glUniform1i(prog.uUseMRTexture, useMR ? 1 : 0);
        GLES20.glUniform1i(prog.uUseSpecTexture, useSpec ? 1 : 0);
        boolean useNormal = false;
        if (draw.normalMap != null) {
            useNormal = bindMaterialTexture(renderContext, 2, draw.normalMap);
            if (m.normalMatrix != null) {
                GLES20.glUniformMatrix4fv(prog.uTexMatrixNormal, 1, false, m.normalMatrix, 0);
            }
        }
        GLES20.glUniform1i(prog.uUseNormalTexture, useNormal ? 1 : 0);
        GLES20.glUniform1f(prog.uNormalScale, m.normalScale);
        boolean useEmissive = false;
        if (draw.emissiveMap != null) {
            useEmissive = bindMaterialTexture(renderContext, 3, draw.emissiveMap);
            if (m.emissiveMatrix != null) {
                GLES20.glUniformMatrix4fv(prog.uTexMatrixEmissive, 1, false, m.emissiveMatrix, 0);
            }
        }
        GLES20.glUniform1i(prog.uUseEmissiveTexture, useEmissive ? 1 : 0);
    }

    /* JADX INFO: renamed from: isRiggedMesh, reason: from getter */
    public final boolean getIsRiggedMesh() {
        return this.isRiggedMesh;
    }

    // ANIMESH (unified4): bind-shape matrix of this prim's mesh, or
    // null when unrigged / not a mesh.
    public final float[] getBindShapeMatrix() {
        return this.volumeGeometry.getBindShapeMatrix();
    }


    private final int DrawFace(RenderContext renderContext, DrawableGeometry drawableGeometry, GLLoadableBuffer glLoadableBuffer, boolean z, int i, int i2, DrawableFaceTexture drawableFaceTexture, float[] floats, int i3, int i4, FaceMaterialDraw matDraw, float glow, boolean fullbright) {
        int faceRenderMask = getFaceRenderMask(i2, drawableFaceTexture, matDraw, glow, i4, renderContext.getHasGL20());
        if ((faceRenderMask & i4) == 0) {
            return faceRenderMask;
        }
        boolean z2 = false;
        if (!z) {
            if (renderContext.getHasGL20()) {
                PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram);
                GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f);
            } else {
                GLES10.glColor4f((255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f);
            }
            if (drawableFaceTexture != null && drawableFaceTexture.GLDraw(renderContext)) {
                z2 = true;
            }
        } else {
            /* BUILD 9.27 (sculpt-tree highlight): bind the face
             * texture in the selection highlight too, so the
             * existing alpha cut (prim.fsh discard below 0.1;
             * basic-path glAlphaFunc GREATER 0.4) shapes the red
             * fill. Without it, alpha-cut sculpt shells (plane
             * tree prims, torus hair) filled every stretched
             * shell triangle in red -- the exploded-triangle
             * highlight. Firestorm never fills the shell in
             * selection (silhouette ribbons only); alpha-shaped
             * fill is the mobile equivalent that keeps the
             * selection readable. No texture loaded yet: fall
             * back to the plain red fill as before. */
            if (renderContext.getHasGL20()) {
                PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram2);
                GLES20.glUniform4f(curPrimProgram2.vColor, 1.0f, 0.0f, 0.0f, 0.6f);
            } else {
                GLES10.glColor4f(1.0f, 0.0f, 0.0f, 0.6f);
            }
            if (drawableFaceTexture != null && drawableFaceTexture.GLDraw(renderContext)) {
                z2 = true;
            }
        }
        /* BUILD 9.36: known-alpha face whose texture is
         * reloading draws no placeholder geometry (solid
         * white shell over the skin beneath -- the LaraX
         * vanish). Checked after the GLDraw bind attempt
         * above, which is what re-requests the texture, and
         * gated off the selection highlight, HUD pass 3 and
         * the ES1 path, which draw exactly as before. The
         * render mask is still returned so pass scheduling
         * is unaffected. */
        if (!z2 && !z && i4 != 3 && renderContext.getHasGL20()
                && drawableFaceTexture != null
                && drawableFaceTexture.suppressPlaceholderDraw()) {
            return faceRenderMask;
        }
        if (z2 != this.drawingTextureEnabled || this.firstFace) {
            if (renderContext.getHasGL20()) {
                if (z2) {
                    PrimProgram curPrimProgram3 = renderContext.getCurPrimProgram();
                    Intrinsics.checkNotNull(curPrimProgram3);
                    curPrimProgram3.setTextureEnabled(true);
                } else {
                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
                    PrimProgram curPrimProgram4 = renderContext.getCurPrimProgram();
                    Intrinsics.checkNotNull(curPrimProgram4);
                    curPrimProgram4.setTextureEnabled(false);
                }
            } else if (z2) {
                GLES10.glEnable(LegacyGlesBackend.GL_TEXTURE_2D);
                GLES10.glEnableClientState(LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY);
            } else {
                GLES10.glDisable(LegacyGlesBackend.GL_TEXTURE_2D);
                GLES10.glDisableClientState(LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY);
            }
            this.drawingTextureEnabled = z2;
            this.firstFace = false;
        }
        if (renderContext.getHasGL20()) {
            applyFaceMaterial(renderContext, matDraw, z, isAutoMaskFace(i2, drawableFaceTexture, matDraw, glow, i4, renderContext.getHasGL20()), i4, legacyEmissive(matDraw, i2, i4, z), fullbright, glow);
            PrimProgram curPrimProgram5 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram5);
            GLES20.glUniformMatrix4fv(curPrimProgram5.uTexMatrix, 1, false, floats, i3);
            boolean cullOff20 = cullOffFace(matDraw);
            boolean cullWasOn20 = cullOff20
                    && GLES20.glIsEnabled(2884);
            if (cullWasOn20) {
                GLES20.glDisable(2884);
            }
            try {
                if (i == -1) {
                    drawableGeometry.GLDrawAll20(renderContext);
                } else {
                    drawableGeometry.GLDrawFace20(renderContext, i);
                }
            } finally {
                if (cullWasOn20) {
                    GLES20.glEnable(2884);
                }
            }
        } else {
            // BUILD 9.53 (basic ES1 parity for 9.52): an
            // opaque-classified material face (legacy
            // NONE/MASK/EMISSIVE, glTF OPAQUE/MASK --
            // materialAlphaClass 0) at tint alpha 1 must
            // not be alpha-tested/blended by its diffuse
            // alpha, which for EMISSIVE/NONE is a mask,
            // not opacity (Holly Solarian skin ~0 alpha,
            // markings 255: GREATER 0.4 discarded the
            // skin, blend would erase it anyway). The
            // ES1 equivalent of the opaque shader's
            // alpha 1.0: blend off, alpha test off --
            // except MASK, which keeps the test at its
            // authored cutoff (Firestorm alpha-mask
            // pool; disabling it would draw cut texels
            // as solid rectangles). BLEND records, no
            // record, shiny synthesis, tint-partial and
            // the selection highlight (z) are untouched.
            // State is saved/restored via glIsEnabled,
            // never blindly re-enabled: pass 3 also
            // draws in world pass 1, where blend/test
            // are off and this must be a no-op. A HUD
            // face carrying a NONE/EMISSIVE/MASK record
            // now draws opaque/masked in basic --
            // Firestorm parity; GL20 HUD pass 3 is
            // unchanged (9.29 fence).
            boolean es1OpaqueClass = !z && ((-16777216) & i2) == 0
                    && matDraw != null
                    && AlphaMaskPolicy.materialAlphaClass(
                            matDraw.material.pbr,
                            matDraw.material.fromLegacy,
                            matDraw.material.alphaMode) == 0;
            float es1MaskCutoff = es1OpaqueClass
                    ? classificationCutoff(matDraw, 1) : -1.0f;
            /* BUILD 9.79: basic blended pass 2 lowers the
             * alpha test from GREATER 0.4 to the 0.004
             * parity floor for this face only, restored to
             * GREATER 0.4 exactly after (the invariant every
             * ES1 caller stages: WorldViewRenderer sets
             * 516/0.4, the 9.53 arm restores it). Pass 3
             * (HUD, non-rigged/basic-rigged worn) and the
             * highlight keep 0.4 -- es1BlendedAlphaTestRef
             * returns -1 there, and for opaque-class faces,
             * whose 9.53 handling above takes precedence.
             * If the test is somehow off, it stays off. */
            float es1BlendRef = AlphaMaskPolicy.es1BlendedAlphaTestRef(
                    i4, z, es1OpaqueClass);
            boolean blendWasOn = false;
            boolean testWasOn = false;
            if (es1OpaqueClass) {
                blendWasOn = GLES11.glIsEnabled(3042);
                testWasOn = GLES11.glIsEnabled(3008);
                if (blendWasOn) {
                    GLES10.glDisable(3042);
                }
                if (es1MaskCutoff >= 0.0f) {
                    if (testWasOn) {
                        GLES10.glAlphaFunc(518,
                                Math.max(0.0f, Math.min(1.0f, es1MaskCutoff)));
                    }
                } else if (testWasOn) {
                    GLES10.glDisable(3008);
                }
            } else if (es1BlendRef >= 0.0f) {
                testWasOn = GLES11.glIsEnabled(3008);
                if (testWasOn) {
                    GLES10.glAlphaFunc(516, es1BlendRef);
                }
            }
            boolean cullOff10 = cullOffFace(matDraw);
            boolean cullWasOn10 = cullOff10
                    && GLES11.glIsEnabled(2884);
            if (cullWasOn10) {
                GLES10.glDisable(2884);
            }
            GLES11.glMatrixMode(LegacyGlesBackend.GL_TEXTURE);
            GLES11.glPushMatrix();
            GLES11.glLoadMatrixf(floats, i3);
            if (i == -1) {
                drawableGeometry.GLDrawAll10(renderContext);
            } else {
                Intrinsics.checkNotNull(glLoadableBuffer);
                drawableGeometry.GLDrawFace10(renderContext, i, glLoadableBuffer);
            }
            GLES11.glPopMatrix();
            GLES11.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
            if (cullWasOn10) {
                GLES10.glEnable(2884);
            }
            if (es1OpaqueClass) {
                if (es1MaskCutoff >= 0.0f) {
                    if (testWasOn) {
                        GLES10.glAlphaFunc(516, 0.4f);
                    }
                } else if (testWasOn) {
                    GLES10.glEnable(3008);
                }
                if (blendWasOn) {
                    GLES10.glEnable(3042);
                }
            } else if (es1BlendRef >= 0.0f && testWasOn) {
                GLES10.glAlphaFunc(516, 0.4f);
            }
        }
        return faceRenderMask;
    }

    /* BUILD 9.44: lastFace > i submits the merged run
     * [i, lastFace] (identical submission state, verified by
     * the caller) as one index-range draw; lastFace == i is
     * the historical single-face draw. */
    private final int DrawFaceFast20(RenderContext renderContext, DrawableGeometry drawableGeometry, int i, int i2, DrawableFaceTexture drawableFaceTexture, float[] floats, int i3, int i4, FaceMaterialDraw matDraw, float glow, int lastFace, boolean fullbright) {
        int faceRenderMask = getFaceRenderMask(i2, drawableFaceTexture, matDraw, glow, i4, true);
        if ((faceRenderMask & i4) == 0) {
            return faceRenderMask;
        }
        PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(curPrimProgram);
        if (!this.uniformCacheEnabled || !this.cachedColorValid
                || this.cachedColor != i2) {
            GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f);
            this.cachedColor = i2;
            this.cachedColorValid = true;
        }
        renderContext.bindFaceTexture(drawableFaceTexture);
        /* BUILD 9.36: no placeholder geometry for a
         * known-alpha face while its texture reloads (see
         * DrawFace); HUD pass 3 draws exactly as before.
         * The bind above already re-requested the texture. */
        if (i4 != 3 && drawableFaceTexture != null
                && drawableFaceTexture.suppressPlaceholderDraw()) {
            return faceRenderMask;
        }
        PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(curPrimProgram2);
        if (!this.uniformCacheEnabled || !this.cachedTexMatrixValid
                || !texMatrixEquals(floats, i3)) {
            GLES20.glUniformMatrix4fv(curPrimProgram2.uTexMatrix, 1, false, floats, i3);
            System.arraycopy(floats, i3, this.cachedTexMatrix, 0, 16);
            this.cachedTexMatrixValid = true;
        }
        boolean autoMask = isAutoMaskFace(i2, drawableFaceTexture, matDraw, glow, i4, true);
        /* Classic staging (no material record) uploads only
         * uMatMode=0 and the auto-mask/classification cutoff;
         * with matDraw null the cutoff is decided by autoMask
         * alone, so an identical repeat upload is skippable.
         * A material record always stages in full (its
         * classification cutoff and maps are per-face) and
         * invalidates the classic cache entry. */
        /* BUILD 9.71: classic cache key also carries
         * fullbright + glow, which classic staging now
         * uploads; otherwise they would leak across faces. */
        if (this.uniformCacheEnabled && matDraw == null
                && this.cachedClassicAutoMask == (autoMask ? 1 : 0)
                && this.cachedClassicFullbright == fullbright
                && this.cachedClassicGlow == glow) {
            // identical classic staging already in the program
        } else {
            applyFaceMaterial(renderContext, matDraw, false, autoMask, i4, legacyEmissive(matDraw, i2, i4, false), fullbright, glow);
            this.cachedClassicAutoMask = matDraw == null
                    ? (autoMask ? 1 : 0) : -1;
            this.cachedClassicFullbright = fullbright;
            this.cachedClassicGlow = glow;
        }
        /* BUILD 9.79: double-sided cull-off. A merged face
         * run never carries a material record
         * (sameFaceSubmissionState), so a run head is never
         * double-sided; the state wrap is per submission. */
        boolean cullOffFast = cullOffFace(matDraw);
        boolean cullWasOnFast = cullOffFast
                && GLES20.glIsEnabled(2884);
        if (cullWasOnFast) {
            GLES20.glDisable(2884);
        }
        try {
            if (i == -1) {
                drawableGeometry.GLDrawAll20(renderContext);
            } else if (lastFace > i) {
                drawableGeometry.GLDrawFaceRange20(renderContext, i, lastFace);
            } else {
                drawableGeometry.GLDrawFace20(renderContext, i);
            }
        } finally {
            if (cullWasOnFast) {
                GLES20.glEnable(2884);
            }
        }
        return faceRenderMask;
    }

    private final boolean texMatrixEquals(float[] floats, int offset) {
        for (int k = 0; k < 16; k++) {
            if (floats[offset + k] != this.cachedTexMatrix[k]) {
                return false;
            }
        }
        return true;
    }

    /* BUILD 9.44: may faces a and b (consecutive geometry
     * faces of this prim) share one submission? Every piece
     * of per-face state DrawFaceFast20 stages must be
     * identical: colour, glow, diffuse texture (by params --
     * same static texture and same media substitution key),
     * UV matrix, classification mask, auto-mask verdict and
     * placeholder suppression; and neither face may carry a
     * material record (per-face maps/cutoffs stage in full).
     * Geometry contiguity is DrawableGeometry's check. */
    private final boolean sameFaceSubmissionState(int a, int b, int passMask) {
        int[] colors = this.FaceColorsIDs;
        DrawableFaceTexture[] textures = this.FaceTextures;
        float[] uv = this.FaceUVMatrices;
        if (colors == null || textures == null || uv == null) {
            return false;
        }
        if (this.faceMaterialDraws != null
                && (this.faceMaterialDraws[a] != null
                        || this.faceMaterialDraws[b] != null)) {
            return false;
        }
        int colorA = colors[a * 2];
        int colorB = colors[b * 2];
        if (colorA != colorB || colors[a * 2 + 1] != colors[b * 2 + 1]) {
            return false;
        }
        if (this.faceFullbright != null
                && this.faceFullbright[a] != this.faceFullbright[b]) {
            return false;
        }
        DrawableFaceTexture texA = textures[a];
        DrawableFaceTexture texB = textures[b];
        if (texA == null || texB == null) {
            if (texA != texB) {
                return false;
            }
        } else if (!texA.sameTextureAs(texB)
                || !texA.sameSuppressionAs(texB)) {
            return false;
        }
        for (int k = 0; k < 16; k++) {
            if (uv[a * 16 + k] != uv[b * 16 + k]) {
                return false;
            }
        }
        float glowA = Float.intBitsToFloat(colors[a * 2 + 1]);
        float glowB = Float.intBitsToFloat(colors[b * 2 + 1]);
        return getFaceRenderMask(colorA, texA, null, glowA, passMask, true)
                == getFaceRenderMask(colorB, texB, null, glowB, passMask, true)
                && isAutoMaskFace(colorA, texA, null, glowA, passMask, true)
                == isAutoMaskFace(colorB, texB, null, glowB, passMask, true);
    }

    /* BUILD 9.30: Firestorm auto alpha-mask routing. A
     * qualifying alpha face (AlphaMaskPolicy.qualifies:
     * histogram mask, tint alpha 1, glow 0, unrigged, no
     * disqualifying material, not the HUD pass, GL20)
     * draws in the opaque pass with the 0.33 cutoff staged
     * by applyFaceMaterial, exactly Firestorm's alpha-mask
     * pool. Everything else classifies as before 9.30 --
     * in particular HUD faces (pass mask 3) and basic ES1,
     * so the 9.29 mipmap HUD fix cannot regress through
     * classification. A mask verdict also counts as an
     * alpha layer for 2-component textures, which
     * hasAlphaLayer excludes.
     * BUILD 9.31: "no material" narrowed to Firestorm's
     * actual rule (AlphaMaskPolicy.materialDisqualifies):
     * only glTF/PBR and legacy BLEND disqualify. A
     * shiny-synthesised record or a legacy NONE/MASK
     * record no longer shuts the face out of the pool. */
    private final boolean isAutoMaskFace(int i, DrawableFaceTexture drawableFaceTexture,
                                         FaceMaterialDraw matDraw, float glow,
                                         int passMask, boolean gl20) {
        boolean materialDisqualifies = matDraw != null
                && AlphaMaskPolicy.materialDisqualifies(
                        matDraw.material.pbr, matDraw.material.fromLegacy,
                        matDraw.material.alphaMode);
        return drawableFaceTexture != null && AlphaMaskPolicy.qualifies(
                drawableFaceTexture.isAlphaMask(),
                ((-16777216) & i) == 0,
                glow, this.isRiggedMesh, materialDisqualifies, passMask, gl20);
    }

    /* BUILD 9.34 (LaraX sheer-layer skin erasure):
     * Firestorm classification parity
     * (LLPipeline::getPoolTypeFromTE). Material alphaMode
     * decides the pool -- legacy NONE/MASK/EMISSIVE and glTF
     * OPAQUE/MASK faces are opaque/mask even when the
     * texture has an alpha channel; legacy/glTF BLEND is
     * blended even without one; tint alpha < 1 forces
     * blended whatever the mode; with no material (or the
     * shiny synthesis) texture alpha decides, except an
     * alpha channel that is 255 at every texel carries no
     * transparency and does not make an alpha layer.
     * Before this, a mesh body's 4-component skin texture
     * put the body in the same blended pass as a sheer
     * clothing layer; the layer, drawn first in unsorted
     * attachment order, blended over the floor and wrote
     * depth, and the skin behind it was depth-rejected --
     * floor visible through the legs under the stockings.
     * Opaque-before-blended is the guarantee; rigged
     * blended depth-write stays on (Firestorm parity).
     * Material records are retained for classification
     * even with the Materials shading toggle off
     * (SLObjectInfo.withMaterials); shading still honours
     * the toggle in applyFaceMaterial.
     * HUD pass 3 and basic ES1 keep the pre-9.34 rule
     * exactly -- the 9.29 mipmap HUD fence and the ES1
     * alpha test are untouched. */
    private final int getFaceRenderMask(int i, DrawableFaceTexture drawableFaceTexture,
                                        FaceMaterialDraw matDraw, float glow,
                                        int passMask, boolean gl20) {
        if ((i & ViewCompat.MEASURED_STATE_MASK) == -16777216) {
            return 0;
        }
        boolean tintPartial = ((-16777216) & i) != 0;
        boolean texAlpha = drawableFaceTexture != null
                && (drawableFaceTexture.getHasAlphaLayer()
                        || drawableFaceTexture.isAlphaMask());
        if (passMask == 3 || !gl20) {
            if (!tintPartial && !texAlpha) {
                return 1;
            }
            return isAutoMaskFace(i, drawableFaceTexture, matDraw, glow, passMask, gl20) ? 1 : 2;
        }
        if (tintPartial) {
            return 2;
        }
        int materialClass = matDraw != null
                ? AlphaMaskPolicy.materialAlphaClass(
                        matDraw.material.pbr, matDraw.material.fromLegacy,
                        matDraw.material.alphaMode)
                : -1;
        if (materialClass >= 0) {
            return materialClass == 1 ? 2 : 1;
        }
        if (!texAlpha || drawableFaceTexture.isAlphaOpaque()) {
            return 1;
        }
        return isAutoMaskFace(i, drawableFaceTexture, matDraw, glow, passMask, gl20) ? 1 : 2;
    }

    /* BUILD 9.34: the alpha cutoff a MASK material stages
     * for classification alone, when Materials shading is
     * off: legacy MASK (DiffuseAlphaMode 2) and glTF MASK
     * (ALPHA_MODE_MASK 1) carry their cutoff into the
     * opaque pass, or alpha-cut texels of a body classified
     * opaque would draw solid. -1 for every other record
     * (and for the shiny synthesis).
     * BUILD 9.35: pass 1 ONLY, in every staging arm
     * (Materials off classification, Materials on glTF and
     * legacy). A MASK face reaches blended pass 2 only via
     * tint alpha < 1, and Firestorm's alpha pool stages no
     * mask cutoff there -- its shader discards only below
     * MINIMUM_ALPHA 0.004. Staging the cutoff in pass 2
     * (9.34) discarded t*a below it and erased a sheer
     * applier layer whole. Tint-1 MASK faces still cut at
     * their authored cutoff in pass 1, Firestorm parity.
     * HUD pass 3 stages -1, as it did with Materials off
     * before; classification there is untouched. */
    private static float classificationCutoff(FaceMaterialDraw draw, int passMask) {
        if (draw == null || passMask != 1) {
            return -1.0f;
        }
        FaceMaterial m = draw.material;
        if (m.pbr) {
            return m.alphaMode == 1 ? m.alphaCutoff : -1.0f;
        }
        if (m.fromLegacy) {
            return m.alphaMode == 2 ? m.alphaCutoff : -1.0f;
        }
        return -1.0f;
    }

    private final void initFaceUVMatrix(SLTextureEntryFace textureEntryFace, SLTextureEntryFace textureEntryFace2, float[] floats2, int i) {
        float[] floats = new float[16];
        Matrix.setIdentityM(floats, 0);
        Matrix.translateM(floats, 0, textureEntryFace2.getOffsetU(textureEntryFace) + 0.5f, textureEntryFace2.getOffsetV(textureEntryFace) + 0.5f, 0.0f);
        Matrix.scaleM(floats, 0, textureEntryFace2.getRepeatU(textureEntryFace), textureEntryFace2.getRepeatV(textureEntryFace), 1.0f);
        Matrix.rotateM(floats2, i, floats, 0, textureEntryFace2.getRotation(textureEntryFace) / 0.017453292f, 0.0f, 0.0f, -1.0f);
        Matrix.translateM(floats2, i, -0.5f, -0.5f, 0.0f);
    }

    public final void ApplyJointTranslations(MeshJointTranslations meshJointTranslations) {
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        if (this.isRiggedMesh) {
            this.volumeGeometry.ApplyJointTranslations(meshJointTranslations);
        }
    }

    public final int Draw(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i) {
        GLLoadableBuffer glLoadableBuffer;
        PrimProgram curPrimProgram;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DrawableGeometry drawableGeometry = this.volumeGeometry;
        this.firstFace = true;
        if (renderContext.getHasGL20()) {
            float[] matrices = primFlexibleInfo != null ? primFlexibleInfo.getSectionMatrices() : null;
            if (this.isRiggedMesh && this.riggingFitsGL20) {
                curPrimProgram = renderContext.getRiggedMeshProgram();
            } else {
                curPrimProgram = matrices != null ? renderContext.getFlexiPrimProgram() : renderContext.getPrimProgram();
            }
            renderContext.setCurPrimProgram(curPrimProgram);
            Intrinsics.checkNotNull(curPrimProgram);
            GLES20.glUseProgram(curPrimProgram.getHandle());
            renderContext.glModelApplyMatrix(curPrimProgram.uMVPMatrix);
            renderContext.glObjWorldApplyMatrix(curPrimProgram.uObjWorldMatrix);
            renderContext.glObjScaleApplyVector(curPrimProgram.uObjCoordScale);
            if (matrices != null && (curPrimProgram instanceof FlexiPrimProgram)) {
                PrimProgram flexiPrimProgram = curPrimProgram;
                GLES20.glUniform1i(((FlexiPrimProgram) flexiPrimProgram).uNumSectionMatrices, matrices.length / 16);
                GLES20.glUniformMatrix4fv(((FlexiPrimProgram) flexiPrimProgram).uSectionMatrices, matrices.length / 16, false, matrices, 0);
            }
            GLLoadableBuffer glLoadableBuffer2 = drawableGeometry.GLBindBuffers20(renderContext);
            glLoadableBuffer = glLoadableBuffer2;
        } else {
            GLLoadableBuffer glLoadableBuffer3 = drawableGeometry.GLBindBuffers10(renderContext, primFlexibleInfo);
            glLoadableBuffer = glLoadableBuffer3;
        }
        this.drawingTextureEnabled = false;
        if (this.isSingleFace) {
            int i2 = this.singleFaceColor;
            DrawableFaceTexture drawableFaceTexture = this.singleFaceTexture;
            float[] fArr = this.singleFaceMatrix;
            Intrinsics.checkNotNull(fArr);
            return DrawFace(renderContext, drawableGeometry, glLoadableBuffer, z, -1, i2, drawableFaceTexture, fArr, 0, i, this.singleFaceMaterialDraw, this.singleFaceGlow, this.singleFaceFullbright);
        }
        int drawFace = 0;
        int i3 = 0;
        for (int i4 = this.FaceCount; i3 < i4; i4 = i4) {
            int[] iArr = this.FaceColorsIDs;
            Intrinsics.checkNotNull(iArr);
            int i5 = iArr[i3 * 2];
            DrawableFaceTexture[] drawableFaceTextureArr = this.FaceTextures;
            Intrinsics.checkNotNull(drawableFaceTextureArr);
            DrawableFaceTexture drawableFaceTexture2 = drawableFaceTextureArr[i3];
            float[] fArr2 = this.FaceUVMatrices;
            Intrinsics.checkNotNull(fArr2);
            drawFace |= DrawFace(renderContext, drawableGeometry, glLoadableBuffer, z, i3, i5, drawableFaceTexture2, fArr2, i3 * 16, i, this.faceMaterialDraws != null ? this.faceMaterialDraws[i3] : null, Float.intBitsToFloat(iArr[i3 * 2 + 1]), this.faceFullbright != null && this.faceFullbright[i3]);
            i3++;
        }
        return drawFace;
    }

    /* BUILD 9.73: pass-2 alpha-pool depth-write scope
     * (AlphaMaskPolicy.alphaPoolDepthWrite). Non-rigged
     * blended faces depth-test without writing, Firestorm
     * parity; rigged pass 2 (LaraX sheer) and passes 1/3
     * keep depth-write exactly as before. Restored in
     * finally so no later pass inherits the mask. */
    public final int DrawFast20(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i) {
        boolean depthOff = !AlphaMaskPolicy.alphaPoolDepthWrite(i, this.isRiggedMesh);
        if (depthOff) {
            GLES20.glDepthMask(false);
        }
        try {
            return DrawFast20Inner(renderContext, z, primFlexibleInfo, i);
        } finally {
            if (depthOff) {
                GLES20.glDepthMask(true);
            }
        }
    }

    private final int DrawFast20Inner(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i) {
        PrimProgram primOpaqueProgram;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DrawableGeometry drawableGeometry = this.volumeGeometry;
        float[] matrices = primFlexibleInfo != null ? primFlexibleInfo.getSectionMatrices() : null;
        boolean z2 = i == 1;
        if (this.isRiggedMesh && this.riggingFitsGL20) {
            // BUILD 9.53: pass 1 rigged draws through the
            // opaque program (prim_opaque.fsh, alpha 1.0
            // since 9.52), exactly as non-rigged/flexi
            // already did and as GL30 rigged pass 1 does.
            // Before this, every GL20 rigged draw bound
            // the blended program: EMISSIVE/NONE/MASK
            // faces classified opaque pass 1 still hit
            // prim.fsh's discard and vanished (Holly
            // Solarian skin, GL20-only tier). Pass 2 and
            // pass 3 (HUD/highlight, z2 false) keep the
            // blended program byte-identical -- the 9.29
            // fence. Null opaque program (never on a
            // GL20 context) falls back to blended, never
            // worse than before.
            RiggedMeshProgram riggedOpaqueProgram =
                    z2 ? renderContext.getRiggedMeshOpaqueProgram() : null;
            RiggedMeshProgram riggedMeshProgram = riggedOpaqueProgram != null
                    ? riggedOpaqueProgram
                    : renderContext.getRiggedMeshProgram();
            Intrinsics.checkNotNull(riggedMeshProgram);
            primOpaqueProgram = riggedMeshProgram;
        } else if (matrices != null) {
            FlexiPrimProgram flexiPrimOpaqueProgram = z2 ? renderContext.getFlexiPrimOpaqueProgram() : renderContext.getFlexiPrimProgram();
            Intrinsics.checkNotNull(flexiPrimOpaqueProgram);
            primOpaqueProgram = flexiPrimOpaqueProgram;
        } else {
            primOpaqueProgram = z2 ? renderContext.getPrimOpaqueProgram() : renderContext.getPrimProgram();
            Intrinsics.checkNotNull(primOpaqueProgram);
        }
        PrimProgram primProgram = primOpaqueProgram;
        if (renderContext.getCurPrimProgram() != primProgram) {
            renderContext.setCurPrimProgram(primProgram);
            GLES20.glUseProgram(primProgram.getHandle());
            renderContext.glModelApplyMatrix(primProgram.uMVPMatrix);
        }
        renderContext.glObjWorldApplyMatrix(primProgram.uObjWorldMatrix);
        renderContext.glObjScaleApplyVector(primProgram.uObjCoordScale);
        if (matrices != null) {
            FlexiPrimProgram flexiPrimProgram = renderContext.getFlexiPrimProgram();
            Intrinsics.checkNotNull(flexiPrimProgram);
            GLES20.glUniform1i(flexiPrimProgram.uNumSectionMatrices, matrices.length / 16);
            FlexiPrimProgram flexiPrimProgram2 = renderContext.getFlexiPrimProgram();
            Intrinsics.checkNotNull(flexiPrimProgram2);
            GLES20.glUniformMatrix4fv(flexiPrimProgram2.uSectionMatrices, matrices.length / 16, false, matrices, 0);
        }
        drawableGeometry.GLBindBuffers20(renderContext);
        /* BUILD 9.44 (FPS audit #4): uniform cache + face-run
         * merge, passes 1/2 only. Pass 3 (HUD attachments,
         * the 9.29 wheel fence) submits exactly as before:
         * no cache, no merge. */
        this.uniformCacheEnabled = i == 1 || i == 2;
        this.cachedColorValid = false;
        this.cachedTexMatrixValid = false;
        this.cachedClassicAutoMask = -1;
        if (this.isSingleFace) {
            int i2 = this.singleFaceColor;
            DrawableFaceTexture drawableFaceTexture = this.singleFaceTexture;
            float[] fArr = this.singleFaceMatrix;
            Intrinsics.checkNotNull(fArr);
            return DrawFaceFast20(renderContext, drawableGeometry, -1, i2, drawableFaceTexture, fArr, 0, i, this.singleFaceMaterialDraw, this.singleFaceGlow, -1, this.singleFaceFullbright);
        }
        int drawFaceFast = 0;
        int i3 = 0;
        for (int i4 = this.FaceCount; i3 < i4; i4 = i4) {
            int[] iArr = this.FaceColorsIDs;
            Intrinsics.checkNotNull(iArr);
            int i5 = iArr[i3 * 2];
            DrawableFaceTexture[] drawableFaceTextureArr = this.FaceTextures;
            Intrinsics.checkNotNull(drawableFaceTextureArr);
            DrawableFaceTexture drawableFaceTexture2 = drawableFaceTextureArr[i3];
            float[] fArr2 = this.FaceUVMatrices;
            Intrinsics.checkNotNull(fArr2);
            /* Extend a run of consecutive faces with identical
             * submission state over contiguous indices
             * (facesCombined prim/sculpt geometry only; mesh
             * and rigged geometry never merge). The run head
             * stages state once and submits one draw; the
             * returned mask is the head's, which every run
             * face shares by construction. */
            int lastFace = i3;
            if (this.uniformCacheEnabled) {
                while (lastFace + 1 < i4
                        && drawableGeometry.canMergeFaceRange(i3, lastFace + 1)
                        && sameFaceSubmissionState(i3, lastFace + 1, i)) {
                    lastFace++;
                }
            }
            drawFaceFast |= DrawFaceFast20(renderContext, drawableGeometry, i3, i5, drawableFaceTexture2, fArr2, i3 * 16, i, this.faceMaterialDraws != null ? this.faceMaterialDraws[i3] : null, Float.intBitsToFloat(iArr[i3 * 2 + 1]), lastFace, this.faceFullbright != null && this.faceFullbright[i3]);
            i3 = lastFace + 1;
        }
        return drawFaceFast;
    }

    public final int DrawRigged30(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.95: rigged-30 faces stage no material
         * mode elsewhere (classic default 0); stage the
         * caster mode / receiver gate explicitly here so
         * a caster pass cannot leak mode 5 into the
         * scene, and pass 3 never receives. */
        PrimProgram riggedProg = renderContext.getCurPrimProgram();
        if (riggedProg != null && riggedProg.uMatMode != -1) {
            GLES20.glUniform1i(riggedProg.uMatMode,
                    renderContext.shadowCasterPass ? 5 : 0);
            if (renderContext.shadowCasterPass) {
                GLES20.glUniform1f(riggedProg.uAlphaCutoff, -1.0f);
                GLES20.glUniform1f(riggedProg.uFullbright, 0.0f);
                GLES20.glUniform1f(riggedProg.uGlow, 0.0f);
            }
            riggedProg.stageDynamicLighting(renderContext, i != 3);
        }
        DrawableGeometry drawableGeometry = this.volumeGeometry;
        boolean z = false;
        int i2 = 0;
        int i3 = this.FaceCount;
        for (int j = 0; j < i3; j++) {
            int[] iArr = this.FaceColorsIDs;
            Intrinsics.checkNotNull(iArr);
            int i4 = iArr[j * 2];
            DrawableFaceTexture[] drawableFaceTextureArr = this.FaceTextures;
            Intrinsics.checkNotNull(drawableFaceTextureArr);
            DrawableFaceTexture drawableFaceTexture = drawableFaceTextureArr[j];
            int faceRenderMask = getFaceRenderMask(i4, drawableFaceTexture, this.faceMaterialDraws != null ? this.faceMaterialDraws[j] : null, Float.intBitsToFloat(iArr[j * 2 + 1]), i, true);
            i2 |= faceRenderMask;
            if ((faceRenderMask & i) != 0) {
                if (!z) {
                    drawableGeometry.GLBindBuffersRigged30(renderContext);
                    z = true;
                }
                PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram);
                GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i4 & 255)) / 255.0f, (255 - ((i4 >> 8) & 255)) / 255.0f, (255 - ((i4 >> 16) & 255)) / 255.0f, (255 - ((i4 >> 24) & 255)) / 255.0f);
                renderContext.bindFaceTexture(drawableFaceTexture);
                /* BUILD 9.36: no placeholder geometry for a
                 * known-alpha rigged face while its texture
                 * reloads (see DrawFace) -- the LaraX sheer
                 * layer must fade out/in over the skin, never
                 * draw as a solid shell. HUD pass 3 draws
                 * exactly as before; the mask above is still
                 * reported for pass scheduling. */
                if (i != 3 && drawableFaceTexture != null
                        && drawableFaceTexture.suppressPlaceholderDraw()) {
                    continue;
                }
                PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram2);
                int i5 = curPrimProgram2.uTexMatrix;
                float[] fArr = this.FaceUVMatrices;
                Intrinsics.checkNotNull(fArr);
                GLES20.glUniformMatrix4fv(i5, 1, false, fArr, j * 16);
                applyFaceMaterial(renderContext, this.faceMaterialDraws != null ? this.faceMaterialDraws[j] : null, false, false, i, legacyEmissive(this.faceMaterialDraws != null ? this.faceMaterialDraws[j] : null, i4, i, false), this.faceFullbright != null && this.faceFullbright[j], Float.intBitsToFloat(iArr[j * 2 + 1]));
                boolean cullOff30 = cullOffFace(
                        this.faceMaterialDraws != null
                                ? this.faceMaterialDraws[j] : null);
                boolean cullWasOn30 = cullOff30
                        && GLES20.glIsEnabled(2884);
                if (cullWasOn30) {
                    GLES20.glDisable(2884);
                }
                try {
                    drawableGeometry.GLDrawRiggedFace30(renderContext, j);
                } finally {
                    if (cullWasOn30) {
                        GLES20.glEnable(2884);
                    }
                }
            } else {
            }
        }
        return i2;
    }

    public final IntersectInfo IntersectRay(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        IntersectInfo intersectInfo = this.volumeGeometry.IntersectRay(vector3, vector33);
        if (intersectInfo == null) {
            return null;
        }
        if (!intersectInfo.faceKnown) {
            return intersectInfo;
        }
        if (!this.isSingleFace || this.singleFaceMatrix == null) {
            return (this.isSingleFace || this.FaceUVMatrices == null) ? intersectInfo : new IntersectInfo(intersectInfo, this.FaceUVMatrices, intersectInfo.faceID * 16);
        }
        return new IntersectInfo(intersectInfo, this.singleFaceMatrix, 0);
    }

    public final boolean UpdateRigged(RenderContext renderContext, AvatarSkeleton avatarSkeleton) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        if (this.isRiggedMesh) {
            return this.volumeGeometry.UpdateRigged(renderContext, avatarSkeleton);
        }
        return false;
    }

    public final boolean hasExtendedBones() {
        return this.volumeGeometry.hasExtendedBones();
    }

    /* JADX INFO: compiled from: DrawablePrim.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/drawable/DrawablePrim$Companion;", "", "()V", "RENDER_PASS_ALL", "", "RENDER_PASS_OPAQUE", "RENDER_PASS_TRANSPARENT", "faceTextureParams", "Lcom/lumiyaviewer/lumiya/render/tex/DrawableTextureParams;", "textureID", "Ljava/util/UUID;", "bakes", "Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final DrawableTextureParams faceTextureParams(UUID textureID, AvatarBakes bakes) {
            AvatarTextureFaceIndex bakedFace;
            UUID bake;
            Intrinsics.checkNotNullParameter(textureID, "textureID");
            if (bakes != null && (bakedFace = BakesOnMesh.INSTANCE.getBakedFace(textureID)) != null && (bake = bakes.getBake(bakedFace)) != null && !Intrinsics.areEqual(bake, UUIDPool.ZeroUUID) && !Intrinsics.areEqual(bake, AvatarTextures.DEFAULT_AVATAR_TEXTURE)) {
                return DrawableTextureParams.INSTANCE.create(bake, bakedFace, bakes.getAvatarUUID());
            }
            return DrawableTextureParams.INSTANCE.create(textureID, TextureClass.Prim);
        }
    }

}
