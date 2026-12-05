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
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimFlexibleInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.HashMap;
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
    // FIX1-1 face classification (register FS-C-21; same net rule as fs-full A7): per-geometry-face glTF material classification,
    // computed once at construction from the prim's own volume params
    // (see classifyFaceMaterialOpaque). faceMaterialOpaque[j] is true
    // when geometry face j's TE face carries a render material whose
    // evidence classifies the face opaque; such a face's placeholder TE
    // colour alpha must not cull it in getFaceRenderMask.
    private final boolean[] faceMaterialOpaque;
    private final boolean singleFaceMaterialOpaque;
    private final float[] FaceUVMatrices;
    private boolean drawingTextureEnabled;
    private boolean firstFace;
    private final boolean isRiggedMesh;
    private final boolean isSingleFace;
    private final boolean riggingFitsGL20;
    private final int singleFaceColor;
    private final float[] singleFaceMatrix;
    private final DrawableFaceTexture singleFaceTexture;
    private final DrawableGeometry volumeGeometry;

    @JvmStatic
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
            this.singleFaceTexture = null;
            this.singleFaceMatrix = null;
            this.FaceColorsIDs = new int[this.FaceCount * 2];
            this.FaceTextures = new DrawableFaceTexture[this.FaceCount];
            this.FaceUVMatrices = new float[this.FaceCount * 16];
            this.faceMaterialOpaque = null;
            this.singleFaceMaterialOpaque = false;
            return;
        }
        SLTextureEntryFace textureEntryFace = textures.getDefaultTexture();
        if (textures.isSingleFace() && isFacesCombined) {
            this.isSingleFace = true;
            this.singleFaceMatrix = new float[16];
            SLTextureEntryFace textureEntryFace2 = textures.GetFace(0);
            if (textureEntryFace2 != null) {
                UUID textureID = textureEntryFace2.getTextureID(textureEntryFace);
                this.singleFaceColor = applyNoidMeshAlphaRule(primDrawParams, 0, textureEntryFace2.getRGBA(textureEntryFace), this.isRiggedMesh, textureID);
                if (textureID != null) {
                    drawableFaceTexture = new DrawableFaceTexture(INSTANCE.faceTextureParams(textureID, primDrawParams.getBakes()));
                } else {
                    drawableFaceTexture = null;
                }
                this.singleFaceTexture = drawableFaceTexture;
                initFaceUVMatrix(textureEntryFace, textureEntryFace2, this.singleFaceMatrix, 0);
            } else {
                this.singleFaceColor = 0;
                this.singleFaceTexture = null;
            }
            this.FaceColorsIDs = null;
            this.FaceTextures = null;
            this.FaceUVMatrices = null;
            this.faceMaterialOpaque = null;
            this.singleFaceMaterialOpaque = classifyFaceMaterialOpaque(primDrawParams, 0);
            return;
        }
        this.isSingleFace = false;
        this.singleFaceColor = 0;
        this.singleFaceTexture = null;
        this.singleFaceMatrix = null;
        this.FaceColorsIDs = new int[this.FaceCount * 2];
        this.FaceTextures = new DrawableFaceTexture[this.FaceCount];
        this.FaceUVMatrices = new float[this.FaceCount * 16];
        this.singleFaceMaterialOpaque = false;
        this.faceMaterialOpaque = new boolean[this.FaceCount];
        int i = 0;
        int i2 = this.FaceCount;
        for (int j = 0; j < i2; j++) {
            this.faceMaterialOpaque[j] = classifyFaceMaterialOpaque(primDrawParams, drawableGeometry.getFaceID(j));
            SLTextureEntryFace textureEntryFace3 = textures.GetFace(drawableGeometry.getFaceID(j));
            if (textureEntryFace3 != null) {
                UUID textureID2 = textureEntryFace3.getTextureID(textureEntryFace);
                this.FaceColorsIDs[i] = applyNoidMeshAlphaRule(primDrawParams, drawableGeometry.getFaceID(j), textureEntryFace3.getRGBA(textureEntryFace), this.isRiggedMesh, textureID2);
                this.FaceColorsIDs[i + 1] = 0;
                if (textureID2 != null) {
                    this.FaceTextures[j] = new DrawableFaceTexture(INSTANCE.faceTextureParams(textureID2, primDrawParams.getBakes()));
                }
                initFaceUVMatrix(textureEntryFace, textureEntryFace3, this.FaceUVMatrices, j * 16);
            }
            i += 2;
        }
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

    private final int DrawFace(RenderContext renderContext, DrawableGeometry drawableGeometry, GLLoadableBuffer glLoadableBuffer, boolean z, int i, int i2, DrawableFaceTexture drawableFaceTexture, float[] floats, int i3, int i4) {
        int faceRenderMask = getFaceRenderMask(i2, drawableFaceTexture, i == -1 ? this.singleFaceMaterialOpaque : materialOpaqueForFace(i));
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
        } else if (renderContext.getHasGL20()) {
            PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram2);
            GLES20.glUniform4f(curPrimProgram2.vColor, 1.0f, 0.0f, 0.0f, 0.6f);
        } else {
            GLES10.glColor4f(1.0f, 0.0f, 0.0f, 0.6f);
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
            PrimProgram curPrimProgram5 = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram5);
            GLES20.glUniformMatrix4fv(curPrimProgram5.uTexMatrix, 1, false, floats, i3);
            if (i == -1) {
                drawableGeometry.GLDrawAll20(renderContext);
            } else {
                drawableGeometry.GLDrawFace20(renderContext, i);
            }
        } else {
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
        }
        return faceRenderMask;
    }

    private final int DrawFaceFast20(RenderContext renderContext, DrawableGeometry drawableGeometry, int i, int i2, DrawableFaceTexture drawableFaceTexture, float[] floats, int i3, int i4) {
        int faceRenderMask = getFaceRenderMask(i2, drawableFaceTexture, i == -1 ? this.singleFaceMaterialOpaque : materialOpaqueForFace(i));
        if ((faceRenderMask & i4) == 0) {
            return faceRenderMask;
        }
        PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(curPrimProgram);
        GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f);
        renderContext.bindFaceTexture(drawableFaceTexture);
        PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(curPrimProgram2);
        GLES20.glUniformMatrix4fv(curPrimProgram2.uTexMatrix, 1, false, floats, i3);
        if (i == -1) {
            drawableGeometry.GLDrawAll20(renderContext);
        } else {
            drawableGeometry.GLDrawFace20(renderContext, i);
        }
        return faceRenderMask;
    }

    private final int getFaceRenderMask(int i, DrawableFaceTexture drawableFaceTexture) {
        if ((i & ViewCompat.MEASURED_STATE_MASK) == -16777216) {
            return 0;
        }
        boolean hasAlphaLayer = ((-16777216) & i) != 0;
        if (!hasAlphaLayer && drawableFaceTexture != null) {
            hasAlphaLayer = drawableFaceTexture.getHasAlphaLayer();
        }
        return hasAlphaLayer ? 2 : 1;
    }

    // FIX1-1 face classification (register FS-C-21; same net rule as fs-full A7) (Linden rule -- llface.cpp canRenderAsMask,
    // llvovolume.cpp genDrawInfo): when the
    // face's glTF material classification says the face is opaque, the
    // TE colour alpha must not cull it: a mask of 0 (effective alpha
    // exactly 0) is promoted to the opaque pass. Masks 1 and 2 are
    // returned exactly as the legacy computation produced them, so the
    // only behaviour change is that a material-opaque face whose
    // placeholder TE alpha is 0 now binds and draws.
    private final int getFaceRenderMask(int i, DrawableFaceTexture drawableFaceTexture, boolean z) {
        int faceRenderMask = getFaceRenderMask(i, drawableFaceTexture);
        if (faceRenderMask == 0 && z) {
            return 1;
        }
        return faceRenderMask;
    }

    // FIX1-1 face classification (register FS-C-21; same net rule as fs-full A7): classify one TE face from the prim's own render
    // material evidence. LL/Firestorm classifies a face carrying a glTF
    // render material by that material (LLFace consults
    // te->getGLTFRenderMaterial() ahead of any TE-alpha test, and the
    // avatar draw pools split faces by material/texture alpha
    // properties); the legacy TE of a material face is a placeholder
    // whose colour alpha has no authority over visibility. The material
    // IDs are wire data in the prim's own volume params
    // (PrimVolumeParams.RenderMaterialIDs, extra-param block 128) and
    // ride in the draw params whether or not the material asset has
    // resolved -- in log_19 no material ever applied to Karasu's
    // objects in-session, so neither the tint path nor Correction 30
    // ever ran for them, but the IDs were on the prim all along.
    // Resolved OPAQUE -> opaque. Resolved MASK or BLEND -> no rescue
    // (the TE classification stands: a MASK face under its cutoff is
    // discarded by spec renderers too, and a BLEND face at alpha 0 is
    // invisible either way). Present but unresolved -> opaque: OPAQUE
    // is the glTF default alpha mode, and resolution notifies the
    // object, whose rebuilt params reclassify with the true mode.
    // No ID (or the override-null placeholder, which names no base
    // material) -> no rescue: the TE alpha keeps its exact legacy
    // meaning and intentional alpha-0 faces stay culled as before.
    private static boolean classifyFaceMaterialOpaque(PrimDrawParams primDrawParams, int i) {
        PrimVolumeParams primVolumeParams = primDrawParams.getVolumeParams();
        if (primVolumeParams == null) {
            return false;
        }
        HashMap<Integer, UUID> map = primVolumeParams.RenderMaterialIDs;
        if (map == null || map.isEmpty()) {
            return false;
        }
        UUID uuid = map.get(Integer.valueOf(i));
        if (uuid == null || Intrinsics.areEqual(uuid, GLTFMaterial.INSTANCE.getOVERRIDE_NULL_UUID())) {
            return false;
        }
        GLTFMaterial resolvedMaterial = GLTFMaterialStore.INSTANCE.resolvedMaterial(uuid);
        if (resolvedMaterial == null) {
            return true;
        }
        return resolvedMaterial.getAlphaMode() == GLTFMaterial.ALPHA_MODE_OPAQUE;
    }

    // FIX1-1 face classification (register FS-C-21; same net rule as fs-full A7), second rung (params-side audit candidate
    // (c); extends the material-ID rule one rung down the evidence ladder):
    // for a face of a MESH prim (PrimVolumeParams.isMesh) whose TE face
    // carries NO render-material ID, the TE colour alpha byte has no
    // authority. On a mesh prim the per-face TE colour is
    // upload-generated placeholder data -- the object's appearance
    // lives in its textures -- and the sim sends the render-material
    // block (extra-param block 128) only for objects whose materials
    // were assigned at object level, so for the legacy TE/upload
    // authoring channel no ID ever arrives (log_23: Karasu's hair
    // prim is [ff,0,NOID,0,0] on all six faces; the parser is faithful
    // and the block is simply absent). When such a face's stored
    // colour alpha is exactly 0 (top byte 0xFF -- the exact population
    // the legacy gate culls outright, before buffer setup), the stored
    // alpha byte is cleared here at construction: the tint alpha
    // becomes 1 (the stored RGB tint is preserved bit for bit) and
    // the untouched legacy mask computation then classifies the face
    // from its texture alone, live at every draw -- no alpha layer ->
    // opaque pass (1); alpha layer -> alpha pass (2), tint alpha 1 x
    // texture alpha -- exactly as it already does for every face
    // whose tint alpha is opaque. DrawableFaceTexture.hasAlphaLayer
    // is false until the texture resource arrives and is set from the
    // loaded texture in OnResourceReady, so the classification
    // follows the texture's real state once loaded rather than a
    // construction-time guess. Untouched, bit for bit: faces carrying
    // a material ID (the material-ID rule's population -- the two rules are
    // disjoint by construction), every non-mesh prim (on a regular
    // prim the per-face colour IS the authored surface, so a
    // deliberately transparent regular-prim face keeps its exact
    // legacy cull), and any face whose TE alpha is not exactly 0.
    // Priced in the audit: a mesh face deliberately hidden by TE
    // colour alpha 0 with no material ID will become visible; the
    // blast radius is exactly the mesh-prim [ff,0,NOID,0,0] census
    // population.
    //
    // FIX3 scope restriction (log30-desk-followups.md verdict 4;
    // Nessa confirmed the item and mechanism 2026-12-04): the
    // normalization now applies ONLY to RIGGED mesh prims. The
    // log_29/log_30 C33MASK census proved the flipped population
    // included prims that are not rigged at all -- Nessa's MishMish
    // bug companion is built from prims recording rig=-1, mesh=null,
    // md=-1 in every template line, whose animation is layered
    // scripted TE colour alpha: a layer is hidden by setting its TE
    // alpha to 0, shown by restoring it. Erasing the byte at
    // construction destroyed that mechanism outright (all layers
    // drawn at once, on every prim of the linkset). Karasu's
    // must-draw population, by contrast, is rigged mesh (the hair
    // asset carries a 39-joint rig; sleeves/arm likewise), so
    // rigged-ness separates the two observed populations cleanly:
    // unrigged mesh prims and plain prims keep their stored colour
    // byte-for-byte and scripted TE transparency works exactly as
    // on build 31. Priced residue after FIX3 (follow-ups SS4, the
    // population the discriminator audit already priced as
    // unresolvable at face level): deliberately-hidden faces on
    // RIGGED meshes (garment hide-faces) still promote -- they are
    // byte-identical to Karasu's faces and no observed separator
    // covers them.
    //
    // The rigged predicate is the construction geometry's own flag:
    // DrawableGeometry.getIsRiggedMesh(), set from
    // MeshData.isRiggedMesh() (MeshData.riggingData != null -- the
    // mesh asset carries a skin section), passed in by the
    // constructor as this.isRiggedMesh -- the identical flag the
    // draw path branches on (DrawRigged30, UpdateRigged,
    // ApplyJointTranslations), so classification and draw can never
    // disagree about whether the prim is rigged. It is deliberately
    // NOT threaded through PrimDrawParams identity (unlike FIX2's
    // rootAttachmentIsHUD): rigged-ness is a property of the mesh
    // asset named by PrimVolumeParams.SculptID, and
    // PrimVolumeParams.equals/hashCode already cover SculptID and
    // SculptType; GeometryCache is keyed by PrimVolumeParams and
    // PrimCache by PrimDrawParams, so equal params always pair with
    // the same cached geometry and hence the same rigged-ness --
    // pooled params cannot mix rigged and unrigged variants.
    // SLObjectInfo, which builds the params, never holds the loaded
    // MeshData and cannot state this predicate; the geometry at
    // DrawablePrim construction is its only authoritative source.
    //
    // FIX4 exemption (unified8; bom-route-audit.md Case A, CONVICTED
    // by log42-texid-analysis.md): a face whose TE texture is a
    // BakesOnMesh placeholder (the wearer's baked-texture channel ID,
    // e.g. TEX_HEAD_BAKED) keeps its stored alpha byte -- the rule
    // returns before the clear below. BOM fitted meshes are authored
    // with the placeholder on every face and tint alpha 0 on all but
    // the "live" faces; the placeholder is not a texture, it is an
    // instruction to substitute the wearer's bake (faceTextureParams
    // performs that substitution, and refuses it while the channel
    // bake is absent or still DEFAULT_AVATAR_TEXTURE). Promoting
    // such a face draws it sampling the raw placeholder UUID as an
    // ordinary texture -- the flat generic placeholder in the opaque
    // pass (log_42: her head prim carries 4 of 5 faces
    // [ff,0,NOID,tex=5a9f4a74..,BAKE=TEX_HEAD_BAKED]; 104 ff+BAKE
    // faces on 15 rigged prims session-wide). The test is the
    // identical one faceTextureParams already performs --
    // BakesOnMesh.INSTANCE.getBakedFace(textureID) != null -- over
    // the face's stored TE texture ID, threaded in by the
    // constructor exactly as the rigged flag is. Disjoint from the
    // served population by construction: Karasu's faces carry real
    // texture IDs (log_42's 234 ff+real-texture faces), so the
    // promotion that restored his accessories is untouched; and the
    // exemption can only restore release behaviour for a placeholder
    // face (a BOM face whose tint alpha is 0 stays culled even once
    // its bake has been substituted -- exactly as on the release
    // build), never regress below it. Composes with FIX2/FIX3:
    // HUD-point and unrigged prims have already returned unchanged
    // above, and material-ID faces above that.
    private static int applyNoidMeshAlphaRule(PrimDrawParams primDrawParams, int i, int i2, boolean primIsRiggedMesh, UUID textureID) {
        if ((i2 & ViewCompat.MEASURED_STATE_MASK) != -16777216) {
            return i2;
        }
        // FIX2 (hud-plate-discriminator-audit.md, candidate #1): HUD-point
        // exemption. When the prim's ROOT attachment point is a HUD point
        // (IDs 31-38, threaded into the params by SLObjectInfo), the
        // stored TE alpha byte keeps its legacy authority -- no
        // normalization, no promotion. Rationale: at face level an
        // authored hide and a toolchain placeholder are the same bytes,
        // but context separates the observed populations: mesh HUDs hide
        // backing/touch plates with exactly this alpha, and FIX1's rule
        // promoted them into flat opaque plates over the HUD's textured
        // faces (Nessa, 2026-12-04: HUD textures present on build 31,
        // covered on FIX1, fine again on 31). HUD-point prims render
        // only as the user's own HUD (other avatars' HUD-point prims
        // never render at all), so the exemption is provably disjoint
        // from this rule's served population -- body-point worn mesh in
        // the world pass (Karasu's accessories included). Priced
        // residue, stated in fix2-notes.md: deliberately-hidden mesh
        // faces OUTSIDE HUD points still promote, as in FIX1; no
        // face-level discriminator exists for them.
        if (primDrawParams.getRootAttachmentIsHUD()) {
            return i2;
        }
        // FIX3: rigged-mesh scope (see the method comment). An
        // unrigged prim -- plain prim or unrigged mesh -- keeps the
        // stored TE alpha byte's legacy authority, so scripted
        // transparency (the layered-alpha pet) works as on build 31.
        // Composes with the FIX2 exemption above: a rigged mesh on a
        // HUD point is already returned unchanged before this gate.
        if (!primIsRiggedMesh) {
            return i2;
        }
        PrimVolumeParams primVolumeParams = primDrawParams.getVolumeParams();
        if (primVolumeParams == null || !primVolumeParams.isMesh()) {
            return i2;
        }
        HashMap<Integer, UUID> map = primVolumeParams.RenderMaterialIDs;
        if (map != null && !map.isEmpty()) {
            UUID uuid = map.get(Integer.valueOf(i));
            if (uuid != null && !Intrinsics.areEqual(uuid, GLTFMaterial.INSTANCE.getOVERRIDE_NULL_UUID())) {
                // UNIFIED12 (ordered Fix 4): a face carrying a real
                // render-material ID is classified by its material, not
                // by the placeholder TE colour -- see
                // restoreMaterialFaceAlpha below. Every other ID face
                // keeps the stored byte exactly as before.
                return restoreMaterialFaceAlpha(uuid, i2);
            }
        }
        // FIX4: bake-placeholder faces are exempt (see the method
        // comment). The stored byte keeps its legacy authority: the
        // face stays culled until substitution has delivered a real
        // bake for it, exactly as on the release build.
        // getBakedFace null-checks its argument, so a face with no
        // texture ID falls through to the promotion as before.
        if (BakesOnMesh.INSTANCE.getBakedFace(textureID) != null) {
            return i2;
        }
        return i2 & 16777215;
    }

    // UNIFIED12 (ordered Fix 4 -- the ears / small rigged attachment
    // draw fault): restore the material's own alpha on a rigged mesh
    // face whose stored TE colour alpha is exactly 0 and whose render
    // material has resolved to MASK or BLEND.
    //
    // Conviction: FIX1-1's classification rescues an alpha-0 material
    // face only while its material is unresolved (OPAQUE is the glTF
    // default) or resolved OPAQUE; a face whose material resolves MASK
    // or BLEND gets no rescue, so the placeholder TE alpha culls it in
    // getFaceRenderMask in every pass. The reference never lets TE
    // colour alpha gate a material face at all (rendering-reference
    // 4.1: glTF present -> classification by the material's alphaMode,
    // TE alpha ignored; LLFace::canRenderAsMask additionally refuses
    // to auto-mask rigged faces). The stored colour of a material face
    // is wireAlpha x factorAlpha (tintRGBA, or the raw wire colour
    // before the tint path runs); fitted-mesh wire TE alpha is
    // upload-generated placeholder data and is routinely exactly 0, so
    // the product is 0 whatever the material says. The visible
    // consequence is timed to material resolution: the face is
    // promoted while its material is in flight and culled the moment
    // the material lands -- a worn rigged attachment that is present
    // at attach and vanishes in-session. Population, photographed by
    // the log_42 C33MASK census: whole rigged prims at
    // [ff,1,MASK,0,0] on every face (16 rigged-prim lines session-
    // wide), including ear-class meshes fd8bf015 / af61a531 (the
    // Bento ear meshes of Firestorm log 3) in exactly this state.
    //
    // The fix runs at the same construction point and under the same
    // gates as the NOID rule (rigged mesh prim only, non-HUD root,
    // exact alpha 0): the stored alpha byte is recomputed from the
    // resolved material's own baseColorFactor alpha -- the only alpha
    // the reference consults for such a face -- with the RGB tint
    // preserved bit for bit. The untouched legacy mask computation
    // then classifies the face from its texture, exactly as it
    // already does for a MASK/BLEND face whose tint alpha is non-zero
    // (log_42: [0d,1,MASK,2,2] -- a MASK face in the alpha pass):
    // factor alpha 1 -> byte cleared, texture decides pass 1 vs 2;
    // 0 < factor alpha < 1 -> byte restored to the factor value, the
    // face lands in the alpha pass with the material's translucency.
    // Guards, all returning the stored colour unchanged:
    //  - material unresolved: FIX1-1's mask promotion already covers
    //    that generation, and resolution notifies the object, whose
    //    rebuilt params reclassify with the true mode;
    //  - resolved OPAQUE: FIX1-1's population, untouched (C30
    //    governs its tint);
    //  - factor alpha exactly 0: the material itself is fully
    //    transparent -- the cull is correct and stands.
    // The classification source is GLTFMaterialStore.resolvedMaterial,
    // the identical source classifyFaceMaterialOpaque consults, so
    // the two rules can never disagree about a face's material;
    // per-object LLSD overrides are not merged into either (the same
    // bound FIX1-1 already carries). Deliberately NOT extended to
    // unrigged prims: FIX3's rigged-only discipline stands (the
    // MishMish lesson -- unrigged TE alpha is authored data), and the
    // convicted symptom is worn rigged attachments.
    private static int restoreMaterialFaceAlpha(UUID materialID, int storedColor) {
        GLTFMaterial resolved = GLTFMaterialStore.INSTANCE.resolvedMaterial(materialID);
        if (resolved == null) {
            return storedColor;
        }
        int alphaMode = resolved.getAlphaMode();
        if (alphaMode != GLTFMaterial.ALPHA_MODE_MASK && alphaMode != GLTFMaterial.ALPHA_MODE_BLEND) {
            return storedColor;
        }
        float[] factor = resolved.getBaseColorFactor();
        float factorAlpha = (factor != null && factor.length > 3) ? factor[3] : 1.0f;
        if (!(factorAlpha > 0.0f)) {
            return storedColor;
        }
        if (factorAlpha > 1.0f) {
            factorAlpha = 1.0f;
        }
        int storedAlphaByte = 255 - (int) (255.0f * factorAlpha + 0.5f);
        return (storedColor & 16777215) | (storedAlphaByte << 24);
    }

    private final boolean materialOpaqueForFace(int i) {
        boolean[] zArr = this.faceMaterialOpaque;
        return zArr != null && i >= 0 && i < zArr.length && zArr[i];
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
            return DrawFace(renderContext, drawableGeometry, glLoadableBuffer, z, -1, i2, drawableFaceTexture, fArr, 0, i);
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
            drawFace |= DrawFace(renderContext, drawableGeometry, glLoadableBuffer, z, i3, i5, drawableFaceTexture2, fArr2, i3 * 16, i);
            i3++;
        }
        return drawFace;
    }

    public final int DrawFast20(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i) {
        PrimProgram primOpaqueProgram;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DrawableGeometry drawableGeometry = this.volumeGeometry;
        float[] matrices = primFlexibleInfo != null ? primFlexibleInfo.getSectionMatrices() : null;
        boolean z2 = i == 1;
        if (this.isRiggedMesh && this.riggingFitsGL20) {
            RiggedMeshProgram riggedMeshProgram = renderContext.getRiggedMeshProgram();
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
        if (this.isSingleFace) {
            int i2 = this.singleFaceColor;
            DrawableFaceTexture drawableFaceTexture = this.singleFaceTexture;
            float[] fArr = this.singleFaceMatrix;
            Intrinsics.checkNotNull(fArr);
            return DrawFaceFast20(renderContext, drawableGeometry, -1, i2, drawableFaceTexture, fArr, 0, i);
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
            drawFaceFast |= DrawFaceFast20(renderContext, drawableGeometry, i3, i5, drawableFaceTexture2, fArr2, i3 * 16, i);
            i3++;
        }
        return drawFaceFast;
    }

    public final int DrawRigged30(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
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
            int faceRenderMask = getFaceRenderMask(i4, drawableFaceTexture, materialOpaqueForFace(j));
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
                PrimProgram curPrimProgram2 = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram2);
                int i5 = curPrimProgram2.uTexMatrix;
                float[] fArr = this.FaceUVMatrices;
                Intrinsics.checkNotNull(fArr);
                GLES20.glUniformMatrix4fv(i5, 1, false, fArr, j * 16);
                drawableGeometry.GLDrawRiggedFace30(renderContext, j);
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
