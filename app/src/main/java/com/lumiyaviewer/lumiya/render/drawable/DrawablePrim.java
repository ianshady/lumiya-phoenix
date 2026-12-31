package com.lumiyaviewer.lumiya.render.drawable;

import android.opengl.GLES10;
import android.opengl.GLES11;
import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.core.view.ViewCompat;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import com.lumiyaviewer.lumiya.render.StagedMaterialCache;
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
import com.lumiyaviewer.lumiya.slproto.prims.FaceMedia;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimFlexibleInfo;
import com.lumiyaviewer.lumiya.slproto.prims.TextureAnimState;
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
    /* BUILD 9.110: per-face TE UV components
     * (offsetU, offsetV, repeatU, repeatV, rotation)
     * + TE face id, retained so a TextureAnim frame
     * can build its override matrix with TE fallback
     * for non-animated components without mutating
     * the pooled TE or the static FaceUVMatrices.
     * faceTexParams is null in single-face form
     * (singleTexParams instead) and vice versa. */
    private final float[] faceTexParams;
    private final int[] faceTeIds;
    private final float[] singleTexParams;
    private final float[] animUvScratch = new float[16];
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
    /* BUILD 9.112 (F5): lazy geometry bind for
     * DrawFast20 passes 1/2 -- bound on the first face
     * that actually draws, not unconditionally per prim
     * per pass. Pass 3 binds at entry exactly as before
     * (9.29 HUD fence). */
    private boolean fastGeometryBound;
    private boolean cachedClassicFullbright;
    private float cachedClassicGlow;
    /* BUILD 9.169: repeat material-staging skip
     * state (Perf9169), per DrawFast20 like the
     * classic cache above: last applyFaceMaterial
     * staging in this prim draw (record identity,
     * null classic included, plus auto-mask/
     * fullbright/glow/legacy-emissive). Reset at
     * DrawFast20 entry, invalidated by depth-only
     * and masked-caster staging, recorded only
     * where applyFaceMaterial actually ran. */
    private boolean fastOpaque9169;
    private FaceMaterialDraw cachedMat9169;
    private boolean cachedMatValid9169;
    private boolean cachedMatAuto9169;
    private boolean cachedMatFullbright9169;
    private float cachedMatGlow9169;
    private boolean cachedMatLegacy9169;
    /* BUILD 9.170: glow/avatar fast-draw state
     * (Perf9170). fast9170 is read once per prim
     * draw entry (DrawFast20 / DrawRigged30).
     * classicOutcome* records the last classic-arm
     * staging outcome in this prim draw (legacy /
     * cutoff / fullbright-staged / glow-staged),
     * reset at entry and invalidated by masked /
     * depth-only / glow-cheap / material-arm
     * staging. faceMask9170 is the frame-keyed
     * rigged pass-1 mask scratch for pass-2 reuse
     * (-1 = not recorded this frame). */
    private boolean fast9170;
    private boolean classicOutcomeValid9170;
    private boolean classicLegacy9170;
    private float classicCutoff9170;
    private boolean classicFullbright9170;
    private float classicGlow9170;
    private int[] faceMask9170;
    private int faceMaskFrame9170 = -1;
    /* BUILD 9.174: per-face verdict cache
     * (Perf9174). Four context slots per face
     * (scene pass 1 / scene pass 2 / pass 3 /
     * other: shadow, glow, highlight, ES1), each
     * storing mask + auto-mask + pass-1
     * classification cutoff keyed by holder
     * texture epoch + settings epoch + packed
     * context plus the exact face colour, glow
     * bits and material class/cutoff key: script
     * section toggles (llSetLinkAlpha on HUD
     * panels) and live material resolution change
     * classification without touching the holder
     * epoch, and a stale mask kept hidden HUD
     * sections showing full. Every classification
     * input is in the key;
     * live-media holders and unknown face
     * indices fail open to exact 9.173
     * classification. Read once per prim draw
     * like fast9170; solid/verify entry points
     * outside a draw read the toggle live. */
    private boolean verdictCacheOn9174;
    private long verdictSettings9174;
    private long[] verdictTexEpoch9174;
    private long[] verdictSetEpoch9174;
    private int[] verdictContext9174;
    private int[] verdictMask9174;
    private boolean[] verdictAuto9174;
    private float[] verdictCutoff9174;
    private int[] verdictColor9174;
    private int[] verdictGlow9174;
    private long[] verdictMat9174;
    /* BUILD 9.174: batch-group verification cache:
     * exact per-group epoch snapshot (diffuse +
     * material-map holder epochs per face) plus
     * settings epoch and path/context flags. */
    private long[][] groupEpochs9174;
    private long[] groupSettings9174;
    private int[] groupFlags9174;
    private boolean[] groupGood9174;
    private int[] groupOrMask9174;
    private int[] groupHeadMask9174;
    /* BUILD 9.174: solidity cache (exact epoch
     * snapshot over every face holder). */
    private boolean solidValid9174;
    private int solidReason9174;
    private long solidSettings9174;
    private long[] solidEpochs9174;
    private long[] solidFaceKeys9174;

    private void verdictSnapshot9174() {
        this.verdictCacheOn9174 =
                com.lumiyaviewer.lumiya.render.Perf9174
                        .enabled9174();
        this.verdictSettings9174 =
                com.lumiyaviewer.lumiya.render.Perf9174
                        .settingsEpoch9174();
    }

    private static int verdictSlot9174(int passMask,
            boolean gl20, boolean highlight,
            boolean glowSource, boolean shadowCaster) {
        if (gl20 && !highlight && !glowSource
                && !shadowCaster) {
            if (passMask == 1) return 0;
            if (passMask == 2) return 1;
            if (passMask == 3) return 2;
        }
        return 3;
    }

    /* Resolve face index to a cache slot base, or
     * -1 fail-open. Single-face prims use face 0;
     * the far-proxy merged call (face -1 on a
     * multi-face prim) and live-media holders
     * recompute exactly as 9.173. */
    private int verdictBase9174(int face,
            DrawableFaceTexture tex) {
        if (!this.verdictCacheOn9174) {
            return -1;
        }
        int f = face;
        if (f < 0) {
            if (!this.isSingleFace) {
                com.lumiyaviewer.lumiya.render.Perf9174
                        .verdictFailOpen9174++;
                return -1;
            }
            f = 0;
        }
        int faces = this.isSingleFace
                ? 1 : this.FaceCount;
        if (f >= faces) {
            com.lumiyaviewer.lumiya.render.Perf9174
                    .verdictFailOpen9174++;
            return -1;
        }
        if (tex != null && tex.liveMedia9175()) {
            com.lumiyaviewer.lumiya.render.Perf9174
                    .verdictFailOpen9174++;
            com.lumiyaviewer.lumiya.render.Perf9175
                    .liveMediaFailOpen9175++;
            return -1;
        }
        if (this.verdictTexEpoch9174 == null
                || this.verdictTexEpoch9174.length
                        < faces * 4) {
            int slots = Math.max(4, faces * 4);
            this.verdictTexEpoch9174 = new long[slots];
            java.util.Arrays.fill(
                    this.verdictTexEpoch9174, -2L);
            this.verdictSetEpoch9174 = new long[slots];
            this.verdictContext9174 = new int[slots];
            java.util.Arrays.fill(
                    this.verdictContext9174, -1);
            this.verdictMask9174 = new int[slots];
            this.verdictAuto9174 = new boolean[slots];
            this.verdictCutoff9174 = new float[slots];
            this.verdictColor9174 = new int[slots];
            this.verdictGlow9174 = new int[slots];
            this.verdictMat9174 = new long[slots];
            java.util.Arrays.fill(
                    this.verdictMat9174, Long.MIN_VALUE);
        }
        return f * 4;
    }

    /* Exact material classification key: the only
     * FaceMaterial fields getFaceRenderMask /
     * isAutoMaskFace / classificationCutoff read. */
    private static long verdictMatKey9174(
            FaceMaterialDraw mat) {
        if (mat == null || mat.material == null) {
            return -1L;
        }
        long k = mat.material.alphaMode & 0xffL;
        if (mat.material.pbr) k |= 0x100L;
        if (mat.material.fromLegacy) k |= 0x200L;
        k |= ((long) Float.floatToIntBits(
                mat.material.alphaCutoff)) << 16;
        return k;
    }

    /* Fill/validate one slot; returns slot index
     * or -1 fail-open (caller computes directly). */
    private int verdictSlotFill9174(int face,
            int color, DrawableFaceTexture tex,
            FaceMaterialDraw mat, float glow,
            int passMask, boolean gl20,
            boolean highlight, boolean glowSource,
            boolean shadowCaster) {
        int base = verdictBase9174(face, tex);
        if (base < 0) {
            return -1;
        }
        int slot = base + verdictSlot9174(passMask,
                gl20, highlight, glowSource,
                shadowCaster);
        int context = com.lumiyaviewer.lumiya.render
                .Perf9174.verdictContext9174(passMask,
                        gl20, highlight, glowSource,
                        shadowCaster);
        long texEpoch = tex == null ? -1L
                : tex.verdictEpoch9174();
        long matKey = verdictMatKey9174(mat);
        int glowBits = Float.floatToIntBits(glow);
        if (this.verdictColor9174[slot] == color
                && this.verdictGlow9174[slot] == glowBits
                && this.verdictMat9174[slot] == matKey
                && com.lumiyaviewer.lumiya.render.Perf9174
                .verdictReuse9174(true, true, false,
                        this.verdictTexEpoch9174[slot],
                        texEpoch,
                        this.verdictSetEpoch9174[slot],
                        this.verdictSettings9174,
                        this.verdictContext9174[slot],
                        context)) {
            com.lumiyaviewer.lumiya.render.Perf9174
                    .verdictHits9174++;
            return slot;
        }
        com.lumiyaviewer.lumiya.render.Perf9174
                .verdictMisses9174++;
        this.verdictMask9174[slot] = getFaceRenderMask(
                color, tex, mat, glow, passMask, gl20,
                highlight, glowSource, shadowCaster);
        this.verdictAuto9174[slot] = isAutoMaskFace(
                color, tex, mat, glow, passMask, gl20);
        this.verdictCutoff9174[slot] =
                classificationCutoff(mat, 1);
        this.verdictTexEpoch9174[slot] = texEpoch;
        this.verdictSetEpoch9174[slot] =
                this.verdictSettings9174;
        this.verdictContext9174[slot] = context;
        this.verdictColor9174[slot] = color;
        this.verdictGlow9174[slot] = glowBits;
        this.verdictMat9174[slot] = matKey;
        return slot;
    }

    private int faceMask9174(int face, int color,
            DrawableFaceTexture tex,
            FaceMaterialDraw mat, float glow,
            int passMask, boolean gl20,
            boolean highlight, boolean glowSource,
            boolean shadowCaster) {
        int slot = verdictSlotFill9174(face, color,
                tex, mat, glow, passMask, gl20,
                highlight, glowSource, shadowCaster);
        if (slot < 0) {
            return getFaceRenderMask(color, tex, mat,
                    glow, passMask, gl20, highlight,
                    glowSource, shadowCaster);
        }
        return this.verdictMask9174[slot];
    }

    private boolean faceAuto9174(int face, int color,
            DrawableFaceTexture tex,
            FaceMaterialDraw mat, float glow,
            int passMask, boolean gl20) {
        int slot = verdictSlotFill9174(face, color,
                tex, mat, glow, passMask, gl20,
                false, false, false);
        if (slot < 0) {
            return isAutoMaskFace(color, tex, mat,
                    glow, passMask, gl20);
        }
        return this.verdictAuto9174[slot];
    }

    /* Classification cutoff: -1 outside pass 1
     * exactly as classificationCutoff; pass 1
     * reads the memoised bundle. */
    private float faceCutoff9174(int face, int color,
            DrawableFaceTexture tex,
            FaceMaterialDraw mat, float glow,
            int passMask) {
        if (passMask != 1) {
            return -1.0f;
        }
        int slot = verdictSlotFill9174(face, color,
                tex, mat, glow, 1, true,
                false, false, false);
        if (slot < 0) {
            return classificationCutoff(mat, 1);
        }
        return this.verdictCutoff9174[slot];
    }

    /* BUILD 9.174 batch-verify cache helpers.
     * flags: path/context bits chosen by caller
     * (wide, shadow, glow, grouped-rigged path).
     * Returns true on an exact epoch-snapshot hit;
     * groupGood9174/groupOrMask9174/
     * groupHeadMask9174 then hold the verdict. */
    private boolean groupVerifyHit9174(int gi,
            int[] g, int flags) {
        if (!this.verdictCacheOn9174
                || this.groupEpochs9174 == null
                || gi >= this.groupEpochs9174.length
                || this.groupEpochs9174[gi] == null
                || this.groupSettings9174[gi]
                        != this.verdictSettings9174
                || this.groupFlags9174[gi] != flags) {
            return false;
        }
        long[] snap = this.groupEpochs9174[gi];
        if (snap.length != g.length * 7) {
            return false;
        }
        for (int i = 0; i < g.length; i++) {
            DrawableFaceTexture tex =
                    this.FaceTextures[g[i]];
            if (tex != null
                    && tex.liveMedia9175()) {
                return false;
            }
            if (snap[i * 7] != (tex == null ? -1L
                    : tex.verdictEpoch9174())) {
                return false;
            }
            FaceMaterialDraw mat = matDrawAt9164(g[i]);
            if (snap[i * 7 + 1] != holderEpoch9174(
                    mat == null ? null : mat.mapUnit1)
                    || snap[i * 7 + 2]
                            != holderEpoch9174(
                                    mat == null ? null
                                            : mat.normalMap)
                    || snap[i * 7 + 3]
                            != holderEpoch9174(
                                    mat == null ? null
                                            : mat.emissiveMap)
                    || this.FaceColorsIDs == null
                    || snap[i * 7 + 4]
                            != this.FaceColorsIDs[g[i] * 2]
                    || snap[i * 7 + 5]
                            != this.FaceColorsIDs[g[i] * 2 + 1]
                    || snap[i * 7 + 6]
                            != verdictMatKey9174(mat)) {
                return false;
            }
        }
        com.lumiyaviewer.lumiya.render.Perf9174
                .batchVerifyHits9174++;
        return true;
    }

    private static long holderEpoch9174(
            DrawableFaceTexture tex) {
        return tex == null ? -1L
                : tex.verdictEpoch9174();
    }

    private void groupVerifyStore9174(int gi,
            int[] g, int flags, boolean good,
            int orMask, int headMask) {
        if (!this.verdictCacheOn9174) {
            return;
        }
        for (int f : g) {
            DrawableFaceTexture tex =
                    this.FaceTextures[f];
            if (tex != null
                    && tex.liveMedia9175()) {
                com.lumiyaviewer.lumiya.render.Perf9174
                        .verdictFailOpen9174++;
                return;
            }
        }
        com.lumiyaviewer.lumiya.render.Perf9174
                .batchVerifyMisses9174++;
        if (this.groupEpochs9174 == null
                || this.groupEpochs9174.length
                        < this.batchGroups.length) {
            int n = this.batchGroups.length;
            this.groupEpochs9174 = new long[n][];
            this.groupSettings9174 = new long[n];
            this.groupFlags9174 = new int[n];
            this.groupGood9174 = new boolean[n];
            this.groupOrMask9174 = new int[n];
            this.groupHeadMask9174 = new int[n];
        }
        long[] snap = new long[g.length * 7];
        for (int i = 0; i < g.length; i++) {
            DrawableFaceTexture tex =
                    this.FaceTextures[g[i]];
            FaceMaterialDraw mat = matDrawAt9164(g[i]);
            snap[i * 7] = holderEpoch9174(tex);
            snap[i * 7 + 1] = holderEpoch9174(
                    mat == null ? null : mat.mapUnit1);
            snap[i * 7 + 2] = holderEpoch9174(
                    mat == null ? null : mat.normalMap);
            snap[i * 7 + 3] = holderEpoch9174(
                    mat == null ? null : mat.emissiveMap);
            snap[i * 7 + 4] = this.FaceColorsIDs == null
                    ? 0 : this.FaceColorsIDs[g[i] * 2];
            snap[i * 7 + 5] = this.FaceColorsIDs == null
                    ? 0 : this.FaceColorsIDs[g[i] * 2 + 1];
            snap[i * 7 + 6] = verdictMatKey9174(mat);
        }
        this.groupEpochs9174[gi] = snap;
        this.groupSettings9174[gi] =
                this.verdictSettings9174;
        this.groupFlags9174[gi] = flags;
        this.groupGood9174[gi] = good;
        this.groupOrMask9174[gi] = orMask;
        this.groupHeadMask9174[gi] = headMask;
    }

    /* BUILD 9.174 census probe (dev only, see
     * Perf9174): one scene pass-1 prim draw.
     * Static-eligible faces feed a Firestorm-style
     * merge key (diffuse params, colour, glow,
     * fullbright, UV matrix, material class,
     * rigged bit). Counts only; no decision reads
     * them. Capture redraws also pass through
     * here; shadow/glow passes are excluded by
     * the caller. */
    private void censusProbe9174(boolean eligible) {
        if (this.isSingleFace) {
            com.lumiyaviewer.lumiya.render.Perf9174
                    .noteCensusPrim9174(1,
                            this.isRiggedMesh,
                            eligible ? 1 : 0);
            if (eligible) {
                com.lumiyaviewer.lumiya.render.Perf9174
                        .noteCensusKey9174(
                                censusKey9174(
                                        this.singleFaceTexture,
                                        this.singleFaceColor,
                                        this.singleFaceGlow,
                                        this.singleFaceFullbright,
                                        this.singleFaceMatrix,
                                        0,
                                        this.singleFaceMaterialDraw));
            }
            return;
        }
        int n = Math.max(0, this.FaceCount);
        boolean canKey = eligible
                && this.FaceTextures != null
                && this.FaceColorsIDs != null
                && this.FaceUVMatrices != null;
        com.lumiyaviewer.lumiya.render.Perf9174
                .noteCensusPrim9174(n,
                        this.isRiggedMesh,
                        canKey ? n : 0);
        if (!canKey) {
            return;
        }
        for (int f = 0; f < n; f++) {
            com.lumiyaviewer.lumiya.render.Perf9174
                    .noteCensusKey9174(censusKey9174(
                            this.FaceTextures[f],
                            this.FaceColorsIDs[f * 2],
                            Float.intBitsToFloat(
                                    this.FaceColorsIDs
                                            [f * 2 + 1]),
                            this.faceFullbright != null
                                    && this.faceFullbright[f],
                            this.FaceUVMatrices, f * 16,
                            matDrawAt9164(f)));
        }
    }

    private long censusKey9174(
            DrawableFaceTexture tex, int color,
            float glow, boolean fullbright,
            float[] uv, int uvOff,
            FaceMaterialDraw mat) {
        long h = 1469598103934665603L;
        h = (h ^ (tex == null ? 0
                : tex.getDrawableTextureParams()
                        .hashCode())) * 1099511628211L;
        h = (h ^ color) * 1099511628211L;
        h = (h ^ Float.floatToIntBits(glow))
                * 1099511628211L;
        h = (h ^ (fullbright ? 1 : 0))
                * 1099511628211L;
        h = (h ^ (this.isRiggedMesh ? 1 : 0))
                * 1099511628211L;
        if (uv != null) {
            for (int k = 0; k < 16
                    && uvOff + k < uv.length; k++) {
                h = (h ^ Float.floatToIntBits(
                        uv[uvOff + k]))
                        * 1099511628211L;
            }
        }
        if (mat != null) {
            com.lumiyaviewer.lumiya.slproto.prims
                    .FaceMaterial m = mat.material;
            h = (h ^ (m.pbr ? 1 : 0))
                    * 1099511628211L;
            h = (h ^ (m.fromLegacy ? 1 : 0))
                    * 1099511628211L;
            h = (h ^ m.alphaMode) * 1099511628211L;
            h = (h ^ Float.floatToIntBits(
                    m.alphaCutoff)) * 1099511628211L;
            h = (h ^ holderKey9174(mat.mapUnit1))
                    * 1099511628211L;
            h = (h ^ holderKey9174(mat.normalMap))
                    * 1099511628211L;
            h = (h ^ holderKey9174(mat.emissiveMap))
                    * 1099511628211L;
        }
        return h;
    }

    private static int holderKey9174(
            DrawableFaceTexture tex) {
        return tex == null ? 0
                : tex.getDrawableTextureParams()
                        .hashCode();
    }
    /* BUILD 9.125 draw-call batching plan, built lazily
     * on the first eligible pass-1 draw and immutable
     * for this prim instance (face state is constructor
     * state; a TE/material/LOD change builds a fresh
     * DrawablePrim). batchGroups holds only groups of
     * >= 2 classic faces; every other face submits
     * per-face exactly as before. batchBuffers are the
     * per-group auxiliary index buffers (GLLoadableBuffer
     * lifecycle = the geometry buffers': GLCleanup via
     * the resource manager, re-upload on next bind). */
    private boolean batchPlanBuilt;
    private int[][] batchGroups;
    /* BUILD 9.140: per-thread grouped-face scratch
     * for drawBatchedFast20 (was boolean[FaceCount]
     * per batched prim draw). ThreadLocal because
     * DrawablePrim instances are shared via the prim
     * cache across objects; the array is cleared
     * over [0,n) before use, read only inside the
     * draw that filled it, and DrawFaceFast20 never
     * re-enters drawBatchedFast20. GC toggle gated;
     * OFF allocates exactly as 9.139. */
    private static final ThreadLocal<boolean[]>
            groupedScratch9140 = new ThreadLocal<>();

    /* BUILD 9.140 seam: grouped scratch sized >= n,
     * cleared over [0,n). */
    public static boolean[] groupedScratch9140(int n) {
        boolean[] grouped = groupedScratch9140.get();
        if (grouped == null || grouped.length < n) {
            grouped = new boolean[Math.max(n, 16)];
            groupedScratch9140.set(grouped);
        } else {
            com.lumiyaviewer.lumiya.render.Perf9140
                    .batchedGroupedReuse9140++;
        }
        java.util.Arrays.fill(grouped, 0, n, false);
        return grouped;
    }
    private GLLoadableBuffer[] batchBuffers;
    private int[] batchIndexCounts;
    /* BUILD 9.164: per-group material flag (toggle OFF
     * submits classic groups only, exact 9.163) and
     * the plan's auxiliary index type (5123, or 5125
     * beyond 65,536 vertices). */
    private boolean[] batchGroupMaterial9164;
    private int batchIndexType9164 = 5123;
    /* BUILD 9.189: subset auxiliary index buffers
     * for grouped-rigged groups that fail whole-
     * group verification (Perf9189). Keyed by
     * (group index, exact face list); capped per
     * prim, fail-open per face beyond the cap.
     * Same GLLoadableBuffer lifecycle as
     * batchBuffers (self-registers cleanable on
     * first bind). */
    private int[][] subsetFaces9189;
    private int[] subsetGroup9189;
    private GLLoadableBuffer[] subsetBuffers9189;
    private int[] subsetCounts9189;
    private int subsetCacheSize9189;
    private static final int SUBSET_CACHE_CAP9189 = 16;

    /* BUILD 9.189: per-thread group/subset scratch,
     * unconditional (was boolean[int] allocations
     * per batched/grouped prim draw, and the
     * grouped-face scratch was gated behind
     * gl_gc_reduction -- OFF in Nessa's scanned
     * good set, so none of it engaged). Draws run
     * on the render thread (capture included) and
     * never re-enter a batched/grouped draw, so
     * cleared-over-[0,n) ThreadLocal scratch is
     * exact. */
    private static final ThreadLocal<boolean[]>
            groupGoodScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            groupMaskScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetKeyScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetFaceScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetHeadScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetMaskScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetOffScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetLenScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<int[]>
            subsetCntScratch9189 = new ThreadLocal<>();
    private static final ThreadLocal<
            GLLoadableBuffer[]> subsetBufScratch9189 =
            new ThreadLocal<>();

    private static boolean[] boolScratch9189(
            ThreadLocal<boolean[]> tl, int n) {
        boolean[] a = tl.get();
        if (a == null || a.length < n) {
            a = new boolean[Math.max(n, 16)];
            tl.set(a);
        } else {
            com.lumiyaviewer.lumiya.render.Perf9189
                    .groupScratchReuse9189++;
        }
        java.util.Arrays.fill(a, 0, n, false);
        return a;
    }

    private static int[] intScratch9189(
            ThreadLocal<int[]> tl, int n) {
        int[] a = tl.get();
        if (a == null || a.length < n) {
            a = new int[Math.max(n, 16)];
            tl.set(a);
        } else {
            com.lumiyaviewer.lumiya.render.Perf9189
                    .groupScratchReuse9189++;
        }
        return a;
    }

    private static GLLoadableBuffer[]
            bufScratch9189(int n) {
        GLLoadableBuffer[] a =
                subsetBufScratch9189.get();
        if (a == null || a.length < n) {
            a = new GLLoadableBuffer[
                    Math.max(n, 16)];
            subsetBufScratch9189.set(a);
        } else {
            com.lumiyaviewer.lumiya.render.Perf9189
                    .groupScratchReuse9189++;
        }
        return a;
    }

    /* BUILD 9.189: cached auxiliary index buffer
     * for one subset of group gi, or null when
     * the per-prim cache is full (caller submits
     * those faces per-face). countOut[0] = index
     * count. Faces must be ascending plan order. */
    private final GLLoadableBuffer subsetBuffer9189(
            int gi, int[] faces, int faceOff,
            int faceCount, int[] countOut) {
        for (int i = 0;
                i < this.subsetCacheSize9189; i++) {
            if (this.subsetGroup9189[i] != gi
                    || this.subsetFaces9189[i].length
                            != faceCount) {
                continue;
            }
            boolean same = true;
            for (int j = 0; j < faceCount; j++) {
                if (this.subsetFaces9189[i][j]
                        != faces[faceOff + j]) {
                    same = false;
                    break;
                }
            }
            if (same) {
                countOut[0] =
                        this.subsetCounts9189[i];
                return this.subsetBuffers9189[i];
            }
        }
        if (this.subsetCacheSize9189
                >= SUBSET_CACHE_CAP9189) {
            com.lumiyaviewer.lumiya.render.Perf9189
                    .subsetCacheFull9189++;
            return null;
        }
        int[] exact = new int[faceCount];
        System.arraycopy(faces, faceOff, exact, 0,
                faceCount);
        GLLoadableBuffer buf =
                auxBuffer9164(exact, countOut);
        if (this.subsetFaces9189 == null) {
            this.subsetFaces9189 =
                    new int[SUBSET_CACHE_CAP9189][];
            this.subsetGroup9189 =
                    new int[SUBSET_CACHE_CAP9189];
            this.subsetBuffers9189 =
                    new GLLoadableBuffer[
                            SUBSET_CACHE_CAP9189];
            this.subsetCounts9189 =
                    new int[SUBSET_CACHE_CAP9189];
        }
        int slot = this.subsetCacheSize9189++;
        this.subsetFaces9189[slot] = exact;
        this.subsetGroup9189[slot] = gi;
        this.subsetBuffers9189[slot] = buf;
        this.subsetCounts9189[slot] = countOut[0];
        com.lumiyaviewer.lumiya.render.Perf9189
                .subsetBuffersBuilt9189++;
        return buf;
    }
    /* BUILD 9.129 cross-object instancing plan:
     * submission units covering EVERY face (9.125
     * batch groups + each ungrouped face as its
     * own unit; single-face prim = one unit over
     * the whole index buffer). Built lazily only
     * when this prim repeats in a frame; immutable
     * for this prim instance like the batch plan.
     * instanceBuffers[i] null = whole-geometry
     * indices. */
    private boolean instancePlanBuilt;
    private boolean instancePlanEligible;
    private int[][] instanceUnits;
    private GLLoadableBuffer[] instanceBuffers;
    private int[] instanceIndexCounts;
    private int[] instanceIndexTypes9164;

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
            /* BUILD 9.203: material maps are never a
             * media face, even when a map texture is
             * the blank texture a media screen uses
             * (scan123 face*-specular roles). */
            if (this.mapUnit1 != null) this.mapUnit1.markMaterialMap9203();
            if (this.normalMap != null) this.normalMap.markMaterialMap9203();
            if (this.emissiveMap != null) this.emissiveMap.markMaterialMap9203();
        }
    }
    public static final DrawableTextureParams faceTextureParams(UUID uuid, AvatarBakes avatarBakes) {
        return INSTANCE.faceTextureParams(uuid, avatarBakes);
    }

    /* BUILD 9.175: params this prim was built
     * from, for DrawableObject's stale-landing
     * guard. */
    private final PrimDrawParams primParams9175;
    public final PrimDrawParams primParams9175() {
        return this.primParams9175;
    }

    /* BUILD 9.203: is this TE face the intended MOAP
     * face for textureID? The FaceMedia record built
     * by SLObjectInfo's media pass (entry + the face's
     * diffuse texture ID) is the authority, exactly
     * Firestorm's per-object mMediaImplList[face] /
     * addMediaToFace(face). A diffuse face with no
     * record is never an MOAP face, whatever texture
     * it shares with the screen. */
    static boolean intendedMediaFace9203(
            PrimDrawParams params, int teFace, UUID textureID) {
        if (params == null || textureID == null) {
            return false;
        }
        FaceMedia fm = params.faceMedia(teFace);
        return fm != null && textureID.equals(fm.mediaTextureID);
    }

    /* BUILD 9.203: single-face (combined) prims draw
     * every TE face through one holder; intended when
     * any TE face carries a FaceMedia record naming
     * this texture (all faces share the one TE). */
    static boolean intendedMediaSingleFace9203(
            PrimDrawParams params, UUID textureID) {
        if (params == null || textureID == null
                || params.getFaceMedia() == null) {
            return false;
        }
        for (FaceMedia fm : params.getFaceMedia()) {
            if (fm != null && textureID.equals(fm.mediaTextureID)) {
                return true;
            }
        }
        return false;
    }

    public DrawablePrim(PrimDrawParams primDrawParams, DrawableGeometry drawableGeometry) {
        this.primParams9175 = primDrawParams;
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
            this.faceTexParams = null;
            this.faceTeIds = null;
            this.singleTexParams = null;
            return;
        }
        SLTextureEntryFace textureEntryFace = textures.getDefaultTexture();
        if (textures.isSingleFace() && isFacesCombined) {
            this.isSingleFace = true;
            this.singleFaceMatrix = new float[16];
            this.singleTexParams = new float[5];
            this.faceTexParams = null;
            this.faceTeIds = null;
            SLTextureEntryFace textureEntryFace2 = textures.GetFace(0);
            if (textureEntryFace2 != null) {
                this.singleFaceColor = textureEntryFace2.getRGBA(textureEntryFace);
                this.singleFaceGlow = textureEntryFace2.getGlow(textureEntryFace);
                this.singleFaceFullbright = (textureEntryFace2.getMaterial(textureEntryFace)
                        & MutableSLTextureEntryFace.FULLBRIGHT_MASK) != 0;
                UUID textureID = textureEntryFace2.getTextureID(textureEntryFace);
                if (textureID != null) {
                    drawableFaceTexture = new DrawableFaceTexture(INSTANCE.faceTextureParams(textureID, primDrawParams.getBakes()));
                    drawableFaceTexture.markDiffuse9203(
                            intendedMediaSingleFace9203(
                                    primDrawParams, textureID));
                } else {
                    drawableFaceTexture = null;
                }
                this.singleFaceTexture = drawableFaceTexture;
                initFaceUVMatrix(textureEntryFace, textureEntryFace2, this.singleFaceMatrix, 0);
                recordTexParams(textureEntryFace,
                        textureEntryFace2,
                        this.singleTexParams, 0);
            } else {
                this.singleFaceColor = 0;
                this.singleFaceGlow = 0.0f;
                this.singleFaceFullbright = false;
                this.singleFaceTexture = null;
                this.singleTexParams[0] = Float.NaN;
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
        this.faceTexParams = new float[this.FaceCount * 5];
        this.faceTeIds = new int[this.FaceCount];
        this.singleTexParams = null;
        for (int q = 0; q < this.FaceCount; q++) {
            this.faceTexParams[q * 5] = Float.NaN;
            this.faceTeIds[q] = drawableGeometry.getFaceID(q);
        }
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
                    this.FaceTextures[j].markDiffuse9203(
                            intendedMediaFace9203(primDrawParams,
                                    drawableGeometry.getFaceID(j),
                                    textureID2));
                }
                initFaceUVMatrix(textureEntryFace, textureEntryFace3, this.FaceUVMatrices, j * 16);
                recordTexParams(textureEntryFace,
                        textureEntryFace3,
                        this.faceTexParams, j * 5);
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

    /* BUILD 9.109: holder continuity across rebuild
     * (see DrawableFaceTexture.inheritFrom). Called by
     * DrawableObject before the prim swap so a material
     * poke / TE redelivery never blanks a drawing
     * known-alpha layer for the reload window. */
    public final int inheritHoldersFrom(DrawablePrim old) {
        if (old == null || old == this) return 0;
        java.util.ArrayList<DrawableFaceTexture> oldHolders =
                new java.util.ArrayList<>();
        java.util.ArrayList<DrawableFaceTexture> newHolders =
                new java.util.ArrayList<>();
        old.collectFaceTextures(oldHolders);
        collectFaceTextures(newHolders);
        return DrawableFaceTexture.transferHolders(
                oldHolders, newHolders);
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
    private static boolean bindMaterialTexture(RenderContext renderContext, int unit, DrawableFaceTexture holder, boolean useCache) {
        /* BUILD 9.112 (F1): same holder already bound on
         * this unit this frame -- its GLDraw side effects
         * (request/touch/media) already ran and the unit
         * still holds it; reuse the recorded result. */
        if (useCache) {
            int hit = renderContext.stagedMaterialCache
                    .bindLookup(unit, holder,
                            renderContext.frameCount);
            if (hit >= 0) return hit == 1;
        }
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0 + unit);
        boolean bound = holder.GLDraw(renderContext);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        if (useCache) {
            renderContext.stagedMaterialCache.bindRecord(
                    unit, holder, renderContext.frameCount,
                    bound);
        }
        return bound;
    }

    /* BUILD 9.112 (F1 narrowed): staged-state helpers.
     * useCache is false for pass 3 (HUD, 9.29 fence) and
     * highlight: those stage every uniform exactly as
     * before and invalidate the cache, so a bypass write
     * can never poison a later hit. Callers begin() the
     * cache for the current program before the first
     * staged value of a face. */
    private static void stage1f(RenderContext rc, int loc,
            int slot, float value, boolean useCache) {
        if (!useCache || rc.stagedMaterialCache
                .stage1f(slot, value)) {
            GLES20.glUniform1f(loc, value);
        }
    }
    private static void stage1i(RenderContext rc, int loc,
            int slot, int value, boolean useCache) {
        if (!useCache || rc.stagedMaterialCache
                .stage1i(slot, value)) {
            GLES20.glUniform1i(loc, value);
        }
    }
    private static void stage3f(RenderContext rc, int loc,
            int slot, float x, float y, float z,
            boolean useCache) {
        if (!useCache || rc.stagedMaterialCache
                .stage3f(slot, x, y, z)) {
            GLES20.glUniform3f(loc, x, y, z);
        }
    }
    private static void stageMatrix(RenderContext rc, int loc,
            int slot, float[] values, int offset,
            boolean useCache) {
        if (!useCache || rc.stagedMaterialCache
                .stageMatrix(slot, values, offset)) {
            GLES20.glUniformMatrix4fv(loc, 1, false,
                    values, offset);
        }
    }
    /* Dynamic lighting: only count-0/shadow-off is
     * cacheable; anything else stages in full (arrays /
     * shadow matrix included) via the program. The
     * count/shadow derivation mirrors
     * BasicPrimProgram.stageDynamicLighting exactly. */
    private static void stageDynamic(RenderContext rc,
            PrimProgram prog, boolean world,
            boolean useCache) {
        boolean active = world && !rc.shadowCasterPass
                && !rc.glowSourcePass;
        int count = active ? rc.lightCount : 0;
        boolean shadow = active && rc.shadowEnabledThisFrame;
        /* BUILD 9.168: pair-cached dynamic staging
         * (Perf9168); OFF is the exact 9.167
         * stageDynamic contract. Counters count
         * only the count>0 / shadow-on restages
         * 9.167 paid per face. Pass 3 / highlight
         * (useCache false) stage exactly as before
         * and are never counted. */
        if (useCache && !rc.stagedMaterialCache
                .stageDynamic9168(count, shadow,
                        com.lumiyaviewer.lumiya.render
                                .Perf9168.enabled9168())) {
            if (count > 0 || shadow) {
                com.lumiyaviewer.lumiya.render.Perf9168
                        .noteDynamicSaved9168();
            }
            return;
        }
        if (useCache && (count > 0 || shadow)) {
            com.lumiyaviewer.lumiya.render.Perf9168
                    .noteDynamicStaged9168();
        }
        prog.stageDynamicLighting(rc, world);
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
     * save the exact cull state (BUILD 9.190: via
     * the RenderContext cull shadow, query only when
     * unknown) and restore it after the face --
     * never blindly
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
    /* BUILD 9.109: memoised -- GlowPass walks every
     * draw-list object + worn prim per frame, and
     * FaceColorsIDs/singleFaceGlow are constructor-
     * fixed, so the answer cannot change for this
     * prim instance. */
    private volatile int glowFaceCache = -1;

    public final boolean hasGlowFace() {
        int cached = this.glowFaceCache;
        if (cached >= 0) return cached == 1;
        boolean found;
        if (this.isSingleFace) {
            found = this.singleFaceGlow > 0.0f;
        } else {
            found = false;
            int[] colors = this.FaceColorsIDs;
            if (colors != null) {
                for (int i = 1; i < colors.length; i += 2) {
                    if (Float.intBitsToFloat(colors[i])
                            > 0.0f) {
                        found = true;
                        break;
                    }
                }
            }
        }
        this.glowFaceCache = found ? 1 : 0;
        return found;
    }

    /* BUILD 9.126: occlusion-occluder solidity proof.
     * True only when EVERY face is provably opaque
     * right now: tint alpha byte 0 (fully opaque),
     * glow 0, no material record (legacy BLEND / glTF
     * alpha modes never occlude), and the face texture
     * holder carries an alpha-opaque verdict (alpha
     * 255 at every texel; an unloaded/unverdicted or
     * alpha-mask/blended texture disqualifies, as does
     * a live media surface via isAlphaOpaque). A null
     * holder (no texture ID) disqualifies: doubt draws
     * and never occludes. Rigged mesh never occludes.
     * Read live per frame from the same storage the
     * draw stages from, so a script alpha change
     * un-occludes on the next frame. */
    /* BUILD 9.134 occlusion rejection reasons
     * (DrawableObject/OcclusionCull counters). */
    public static final int SOLID_OK_9134 = 0;
    public static final int SOLID_RIGGED_9134 = 1;
    public static final int SOLID_NO_FACES_9134 = 2;
    public static final int SOLID_TINT_GLOW_9134 = 3;
    public static final int SOLID_MATERIAL_9134 = 4;
    public static final int SOLID_TEX_UNKNOWN_9134 = 5;
    public static final int SOLID_TEX_ALPHA_9134 = 6;

    /* BUILD 9.134: may a material record still
     * occlude? Only provably-opaque alpha modes:
     * legacy diffuse-alpha NONE (0; blend/mask/
     * emissive reject -- emissive alpha is the Holly
     * class) and resolved PBR alphaMode OPAQUE with
     * base-colour factor alpha ~1. The diffuse
     * texture + tint checks still apply on top.
     * Unresolved PBR placeholder rejects (its real
     * alphaMode is unknown). */
    public static boolean materialOpaque9134(
            com.lumiyaviewer.lumiya.slproto.prims
                    .FaceMaterial m) {
        if (m == null) {
            return true;
        }
        if (m.pbr) {
            return m.pbrResolved && m.alphaMode == 0
                    && (m.baseColorFactor == null
                    || m.baseColorFactor.length < 4
                    || m.baseColorFactor[3] >= 0.999f);
        }
        return m.alphaMode == 0;
    }

    public final boolean solidOpaqueFaces() {
        return solidRejectReason9134() == SOLID_OK_9134;
    }

    /* BUILD 9.134: solidOpaqueFaces with the reason.
     * Two widenings over 9.126, both fail-open:
     * (1) texture proof is isProvablyOpaque9134
     * (no-alpha textures count; unknown verdicts do
     * not) -- the convicted occluders=0 carrier;
     * (2) provably-opaque material records no longer
     * disqualify the whole prim. */
    public final int solidRejectReason9134() {
        /* BUILD 9.174: solidity memoised on an exact
         * holder-epoch snapshot + settings epoch;
         * live-media holders fail open (live
         * media decides isProvablyOpaque9134 outside
         * the epoch). Toggle read live: this entry
         * point runs outside a prim draw. */
        verdictSnapshot9174();
        if (this.verdictCacheOn9174
                && !this.isRiggedMesh) {
            int faces = this.isSingleFace
                    ? 1 : this.FaceCount;
            boolean media = false;
            long[] epochs = new long[Math.max(1, faces)];
            /* Colour/glow/material keys: solidity
             * reads tint alpha + glow + material
             * opacity, none of which move the holder
             * epoch (HUD section alpha toggles). */
            long[] faceKeys =
                    new long[Math.max(1, faces) * 3];
            if (this.isSingleFace) {
                DrawableFaceTexture t =
                        this.singleFaceTexture;
                media = t != null
                        && t.liveMedia9175();
                epochs[0] = holderEpoch9174(t);
                faceKeys[0] = this.singleFaceColor;
                faceKeys[1] = Float.floatToIntBits(
                        this.singleFaceGlow);
                faceKeys[2] = verdictMatKey9174(
                        this.singleFaceMaterialDraw);
            } else if (this.FaceTextures != null) {
                for (int f = 0; f < faces
                        && f < this.FaceTextures.length;
                        f++) {
                    DrawableFaceTexture t =
                            this.FaceTextures[f];
                    if (t != null
                            && t.liveMedia9175()) {
                        media = true;
                    }
                    epochs[f] = holderEpoch9174(t);
                    if (this.FaceColorsIDs != null
                            && f * 2 + 1
                            < this.FaceColorsIDs.length) {
                        faceKeys[f * 3] =
                                this.FaceColorsIDs[f * 2];
                        faceKeys[f * 3 + 1] =
                                this.FaceColorsIDs[f * 2 + 1];
                    }
                    faceKeys[f * 3 + 2] =
                            verdictMatKey9174(
                                    matDrawAt9164(f));
                }
            }
            if (!media && this.solidValid9174
                    && this.solidSettings9174
                            == this.verdictSettings9174
                    && java.util.Arrays.equals(
                            this.solidEpochs9174,
                            epochs)
                    && java.util.Arrays.equals(
                            this.solidFaceKeys9174,
                            faceKeys)) {
                com.lumiyaviewer.lumiya.render.Perf9174
                        .solidHits9174++;
                return this.solidReason9174;
            }
            if (!media) {
                com.lumiyaviewer.lumiya.render.Perf9174
                        .solidMisses9174++;
                int reason = solidRejectReason9174();
                this.solidValid9174 = true;
                this.solidReason9174 = reason;
                this.solidSettings9174 =
                        this.verdictSettings9174;
                this.solidEpochs9174 = epochs;
                this.solidFaceKeys9174 = faceKeys;
                return reason;
            }
            com.lumiyaviewer.lumiya.render.Perf9174
                    .verdictFailOpen9174++;
        }
        return solidRejectReason9174();
    }

    private final int solidRejectReason9174() {
        if (this.isRiggedMesh) {
            return SOLID_RIGGED_9134;
        }
        if (this.isSingleFace) {
            if ((this.singleFaceColor & 0xff000000) != 0
                    || this.singleFaceGlow > 0.0f) {
                return SOLID_TINT_GLOW_9134;
            }
            if (this.singleFaceMaterialDraw != null
                    && !materialOpaque9134(
                            this.singleFaceMaterialDraw
                                    .material)) {
                return SOLID_MATERIAL_9134;
            }
            if (this.singleFaceTexture == null
                    || !this.singleFaceTexture
                            .alphaVerdictKnown9134()) {
                return SOLID_TEX_UNKNOWN_9134;
            }
            return this.singleFaceTexture
                    .isProvablyOpaque9134()
                    ? SOLID_OK_9134 : SOLID_TEX_ALPHA_9134;
        }
        int[] colors = this.FaceColorsIDs;
        DrawableFaceTexture[] textures = this.FaceTextures;
        if (colors == null || textures == null
                || this.FaceCount <= 0) {
            return SOLID_NO_FACES_9134;
        }
        for (int f = 0; f < this.FaceCount; f++) {
            if ((colors[f * 2] & 0xff000000) != 0
                    || Float.intBitsToFloat(
                            colors[f * 2 + 1]) > 0.0f) {
                return SOLID_TINT_GLOW_9134;
            }
            if (this.faceMaterialDraws != null
                    && f < this.faceMaterialDraws.length
                    && this.faceMaterialDraws[f] != null
                    && !materialOpaque9134(
                            this.faceMaterialDraws[f]
                                    .material)) {
                return SOLID_MATERIAL_9134;
            }
            DrawableFaceTexture tex = textures[f];
            if (tex == null
                    || !tex.alphaVerdictKnown9134()) {
                return SOLID_TEX_UNKNOWN_9134;
            }
            if (!tex.isProvablyOpaque9134()) {
                return SOLID_TEX_ALPHA_9134;
            }
        }
        return SOLID_OK_9134;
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
        /* BUILD 9.112 (F1): pass 3 / highlight bypass the
         * cache entirely (byte-identical staging, 9.29
         * fence) and invalidate it; passes 1/2 stage
         * through it. passMask in the staged values
         * themselves (alpha floor/cutoff differ per pass)
         * plus program+frame keying prevents a stale
         * cutoff/floor crossing the pass boundary. */
        boolean useCache = passMask != 3 && !highlight;
        if (useCache) {
            renderContext.stagedMaterialCache.begin(prog,
                    renderContext.frameCount);
        } else {
            renderContext.stagedMaterialCache.invalidate();
        }
        /* BUILD 9.63: staged for EVERY face before any arm
         * returns, like uAlphaCutoff -- no face may inherit a
         * previous face's emissive mask. prim_30.fsh has no
         * such uniform (location -1, inert: LaraX sheer). */
        stage1f(renderContext, prog.uLegacyEmissive,
                StagedMaterialCache.F_LEGACY_EMISSIVE,
                legacyEmissive ? 1.0f : 0.0f, useCache);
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
        stage1f(renderContext, prog.uAlphaFloor,
                StagedMaterialCache.F_ALPHA_FLOOR,
                AlphaMaskPolicy.blendedAlphaFloor(passMask, highlight),
                useCache);
        /* BUILD 9.95: dynamic-light/shadow receivers are
         * world pass 1/2 only. Pass 3 (HUD, non-rigged
         * worn, highlight) and the selection outline
         * stage count 0 / shadow off per face, so no
         * face inherits another pass's receiver state. */
        stageDynamic(renderContext, prog,
                passMask != 3 && !highlight, useCache);
        if (renderContext.shadowCasterPass) {
            /* BUILD 9.95 caster: uMatMode 5 packs depth,
             * diffuse-alpha cutoff discard only. */
            stage1f(renderContext, prog.uFullbright,
                    StagedMaterialCache.F_FULLBRIGHT, 0.0f, useCache);
            stage1f(renderContext, prog.uGlow,
                    StagedMaterialCache.F_GLOW, 0.0f, useCache);
            stage1i(renderContext, prog.uMatMode,
                    StagedMaterialCache.I_MAT_MODE, 5, useCache);
            stage1f(renderContext, prog.uAlphaCutoff,
                    StagedMaterialCache.F_ALPHA_CUTOFF,
                    autoMask ? AlphaMaskPolicy.CUTOFF
                            : classificationCutoff(draw, passMask),
                    useCache);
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
            stage1f(renderContext, prog.uFullbright,
                    StagedMaterialCache.F_FULLBRIGHT, 0.0f, useCache);
            stage1f(renderContext, prog.uGlow,
                    StagedMaterialCache.F_GLOW,
                    highlight ? 0.0f : Math.min(Math.max(glow, 0.0f), 1.0f),
                    useCache);
            stage1i(renderContext, prog.uMatMode,
                    StagedMaterialCache.I_MAT_MODE, 4, useCache);
            stage1f(renderContext, prog.uAlphaCutoff,
                    StagedMaterialCache.F_ALPHA_CUTOFF,
                    autoMask ? AlphaMaskPolicy.CUTOFF
                            : classificationCutoff(draw, passMask),
                    useCache);
            return;
        }
        /* BUILD 9.142: HUD material shading,
         * Firestorm parity (Perf9142). A genuine HUD
         * attachment face (hudAttachmentPass9142,
         * set only by DrawableHUD -- pass 3 alone is
         * overloaded: CAV fallback / glow source /
         * highlight keep lit shading) never takes
         * the lit legacy material arm: non-PBR HUD
         * stages classic mode 0 + fullbright below
         * (Firestorm FULLBRIGHT state, legacy
         * material suppressed), PBR HUD keeps mode 1
         * with fullbright 1 mixing fully to base
         * colour (its dedicated HUD PBR program
         * outcome). Shadow-caster / glow-source arms
         * above already returned, so HUD glow faces
         * are untouched. Alpha floor / cutoff /
         * legacy-emissive staging above and below is
         * unchanged: HUD alpha shape is 9.141's,
         * only material RGB shading changes. */
        int hudMode9142 =
                com.lumiyaviewer.lumiya.render.Perf9142
                        .hudMaterialMode9142(
                                renderContext
                                        .hudAttachmentPass9142,
                                passMask, highlight,
                                renderContext.materialsEnabled,
                                draw != null,
                                draw != null
                                        && draw.material.pbr);
        if (hudMode9142 != com.lumiyaviewer.lumiya
                .render.Perf9142.MODE_EXISTING9142) {
            com.lumiyaviewer.lumiya.render.Perf9142
                    .hudFaces9142++;
            if (hudMode9142 == com.lumiyaviewer.lumiya
                    .render.Perf9142.MODE_PBR_HUD9142) {
                com.lumiyaviewer.lumiya.render.Perf9142
                        .hudPbr9142++;
            } else if (draw != null
                    && renderContext.materialsEnabled) {
                com.lumiyaviewer.lumiya.render.Perf9142
                        .hudLegacySuppressed9142++;
            } else {
                com.lumiyaviewer.lumiya.render.Perf9142
                        .hudClassic9142++;
            }
        }
        /* BUILD 9.71: fullbright + glow staged for EVERY
         * face beside uLegacyEmissive, before any early
         * return, so no face inherits a previous face's
         * state. Highlight stages both 0. BUILD 9.142:
         * HUD faces stage fullbright 1 from the HUD
         * rule (hudFullbright9142), PBR included --
         * fullbrightStaged's PBR exclusion is a world
         * rule and would re-grey PBR HUD pieces. */
        stage1f(renderContext, prog.uFullbright,
                StagedMaterialCache.F_FULLBRIGHT,
                com.lumiyaviewer.lumiya.render.Perf9142
                        .hudFullbright9142(
                                renderContext
                                        .hudAttachmentPass9142,
                                passMask, highlight)
                        || AlphaMaskPolicy.fullbrightStaged(renderContext.fullbrightEnabled,
                        fullbright, draw != null && draw.material.pbr,
                        highlight) ? 1.0f : 0.0f, useCache);
        stage1f(renderContext, prog.uGlow,
                StagedMaterialCache.F_GLOW,
                AlphaMaskPolicy.glowStaged(glow,
                        renderContext.glowGain, highlight), useCache);
        if (draw == null || highlight || !renderContext.materialsEnabled
                || hudMode9142 == com.lumiyaviewer.lumiya
                        .render.Perf9142.MODE_CLASSIC9142) {
            /* BUILD 9.32: highlight stages the selection
             * outline rim (uMatMode 3, SelectionOutline)
             * instead of the red fill, with the camera
             * position the rim needs. */
            stage1i(renderContext, prog.uMatMode,
                    StagedMaterialCache.I_MAT_MODE,
                    highlight ? 3 : 0, useCache);
            if (highlight) {
                LLVector3 cam = renderContext.frameCamera;
                stage3f(renderContext, prog.uCameraPosition,
                        StagedMaterialCache.V3_CAMERA,
                        cam.getX(), cam.getY(), cam.getZ(), useCache);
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
            stage1f(renderContext, prog.uAlphaCutoff,
                    StagedMaterialCache.F_ALPHA_CUTOFF,
                    autoMask && !highlight ? AlphaMaskPolicy.CUTOFF
                            : !highlight
                                    ? classificationCutoff(draw, passMask) : -1.0f,
                    useCache);
            return;
        }
        FaceMaterial m = draw.material;
        stage1i(renderContext, prog.uMatMode,
                StagedMaterialCache.I_MAT_MODE,
                m.pbr ? 1 : 2, useCache);
        LLVector3 cam = renderContext.frameCamera;
        stage3f(renderContext, prog.uCameraPosition,
                StagedMaterialCache.V3_CAMERA,
                cam.getX(), cam.getY(), cam.getZ(), useCache);
        stage1i(renderContext, prog.sMRTexture,
                StagedMaterialCache.I_S_MR, 1, useCache);
        stage1i(renderContext, prog.sNormalTexture,
                StagedMaterialCache.I_S_NORMAL, 2, useCache);
        stage1i(renderContext, prog.sEmissiveTexture,
                StagedMaterialCache.I_S_EMISSIVE, 3, useCache);
        boolean useMR = false;
        boolean useSpec = false;
        if (m.pbr) {
            stage1f(renderContext, prog.uMetallic,
                    StagedMaterialCache.F_METALLIC,
                    m.metallicFactor, useCache);
            stage1f(renderContext, prog.uRoughness,
                    StagedMaterialCache.F_ROUGHNESS,
                    m.roughnessFactor, useCache);
            stage3f(renderContext, prog.uEmissiveFactor,
                    StagedMaterialCache.V3_EMISSIVE_FACTOR,
                    m.emissiveFactor[0], m.emissiveFactor[1], m.emissiveFactor[2],
                    useCache);
            /* BUILD 9.35: MASK cutoff in pass 1 only, as in
             * the Materials-off arm above -- a tint-partial
             * MASK face in blended pass 2 blends at the
             * 0.004 floor (Firestorm alpha pool), it is not
             * cut at the mask cutoff. */
            stage1f(renderContext, prog.uAlphaCutoff,
                    StagedMaterialCache.F_ALPHA_CUTOFF,
                    classificationCutoff(draw, passMask), useCache);
            if (draw.mapUnit1 != null) {
                useMR = bindMaterialTexture(renderContext, 1, draw.mapUnit1, useCache);
                if (m.metallicRoughnessMatrix != null) {
                    stageMatrix(renderContext, prog.uTexMatrixMR,
                            StagedMaterialCache.M_MR,
                            m.metallicRoughnessMatrix, 0, useCache);
                }
            }
        } else {
            stage3f(renderContext, prog.uSpecColor,
                    StagedMaterialCache.V3_SPEC_COLOR,
                    m.specularColor[0], m.specularColor[1], m.specularColor[2],
                    useCache);
            stage1f(renderContext, prog.uSpecExponent,
                    StagedMaterialCache.F_SPEC_EXPONENT,
                    m.specularExponent, useCache);
            stage1f(renderContext, prog.uEnvIntensity,
                    StagedMaterialCache.F_ENV_INTENSITY,
                    m.envIntensity, useCache);
            stage3f(renderContext, prog.uEmissiveFactor,
                    StagedMaterialCache.V3_EMISSIVE_FACTOR,
                    0.0f, 0.0f, 0.0f, useCache);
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
            stage1f(renderContext, prog.uAlphaCutoff,
                    StagedMaterialCache.F_ALPHA_CUTOFF,
                    AlphaMaskPolicy.stagedCutoff(autoMask,
                    classificationCutoff(draw, passMask)), useCache);
            if (draw.mapUnit1 != null) {
                useSpec = bindMaterialTexture(renderContext, 1, draw.mapUnit1, useCache);
                if (m.specularMatrix != null) {
                    stageMatrix(renderContext, prog.uTexMatrixMR,
                            StagedMaterialCache.M_MR,
                            m.specularMatrix, 0, useCache);
                }
            }
        }
        stage1i(renderContext, prog.uUseMRTexture,
                StagedMaterialCache.I_USE_MR,
                useMR ? 1 : 0, useCache);
        stage1i(renderContext, prog.uUseSpecTexture,
                StagedMaterialCache.I_USE_SPEC,
                useSpec ? 1 : 0, useCache);
        boolean useNormal = false;
        if (draw.normalMap != null) {
            useNormal = bindMaterialTexture(renderContext, 2, draw.normalMap, useCache);
            if (m.normalMatrix != null) {
                stageMatrix(renderContext, prog.uTexMatrixNormal,
                        StagedMaterialCache.M_NORMAL,
                        m.normalMatrix, 0, useCache);
            }
        }
        stage1i(renderContext, prog.uUseNormalTexture,
                StagedMaterialCache.I_USE_NORMAL,
                useNormal ? 1 : 0, useCache);
        stage1f(renderContext, prog.uNormalScale,
                StagedMaterialCache.F_NORMAL_SCALE,
                m.normalScale, useCache);
        boolean useEmissive = false;
        if (draw.emissiveMap != null) {
            useEmissive = bindMaterialTexture(renderContext, 3, draw.emissiveMap, useCache);
            if (m.emissiveMatrix != null) {
                stageMatrix(renderContext, prog.uTexMatrixEmissive,
                        StagedMaterialCache.M_EMISSIVE,
                        m.emissiveMatrix, 0, useCache);
            }
        }
        stage1i(renderContext, prog.uUseEmissiveTexture,
                StagedMaterialCache.I_USE_EMISSIVE,
                useEmissive ? 1 : 0, useCache);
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
        int faceRenderMask = getFaceRenderMask(i2, drawableFaceTexture, matDraw, glow, i4, renderContext.getHasGL20(), z, renderContext.glowSourcePass, renderContext.shadowCasterPass);
        if ((faceRenderMask & i4) == 0) {
            return faceRenderMask;
        }
        /* BUILD 9.175 counter: a HUD face the script
         * hid with TE alpha 0 must never classify
         * drawable in pass 3. */
        if (i4 == 3 && (i2 & 0xff000000) == 0xff000000) {
            com.lumiyaviewer.lumiya.render.Perf9175
                    .hudAlphaZeroDrawn9175++;
        }
        boolean z2 = false;
        if (!z) {
            if (renderContext.getHasGL20()) {
                PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram);
                /* BUILD 9.112 (F1): vColor repeat-skip in
                 * passes 1/2; pass 3 stages exactly as
                 * before (entry already invalidated). */
                if (i4 == 3 || renderContext.stagedMaterialCache
                        .beginVColor(curPrimProgram,
                                renderContext.frameCount,
                                (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f)) {
                    GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f);
                }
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
            /* BUILD 9.112 (F1): uTexMatrix repeat-skip,
             * passes 1/2 non-highlight only; the staged
             * matrix incl. any TextureAnim override is
             * what is compared. */
            stageMatrix(renderContext, curPrimProgram5.uTexMatrix,
                    StagedMaterialCache.M_TEX, floats, i3,
                    i4 != 3 && !z);
            boolean cullOff20 = cullOffFace(matDraw);
            boolean cullWasOn20 = cullOff20
                    && renderContext.cullWasOn9190(false);
            if (cullWasOn20) {
                GLES20.glDisable(2884);
                renderContext.noteCullSet9190(false);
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
                    renderContext.noteCullSet9190(true);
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
                    && renderContext.cullWasOn9190(true);
            if (cullWasOn10) {
                GLES10.glDisable(2884);
                renderContext.noteCullSet9190(false);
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
                renderContext.noteCullSet9190(true);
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

    /* BUILD 9.167: depth-only caster state (see
     * Perf9167). True only for a pass-1 caster face
     * whose staged cutoff would be -1, not
     * placeholder-suppressed, not live media, with
     * Shadow culling on. Such a face's depth does
     * not read its texture, colour or UV matrix. */
    private final boolean casterDepthOnly9167(
            RenderContext renderContext, int pass,
            int color, DrawableFaceTexture tex,
            FaceMaterialDraw mat, float glow) {
        if (!renderContext.shadowCasterPass
                || pass != 1
                || !com.lumiyaviewer.lumiya.render
                        .Perf9166.enabled9166()) {
            return false;
        }
        return com.lumiyaviewer.lumiya.render.Perf9167
                .depthOnly9167(true, true, pass,
                        classificationCutoff(mat, 1),
                        isAutoMaskFace(color, tex, mat,
                                glow, 1, true),
                        tex != null
                                && tex.suppressPlaceholderDraw(),
                        tex != null
                                && tex.isLiveMediaFace());
    }

    /* Stage only uMatMode 6 (packed depth, no
     * diffuse sample) + cutoff -1, through the
     * staged cache so a following exact face
     * restages whatever it needs. Per-prim classic
     * caches are invalidated by the caller. */
    private final void stageCasterDepthOnly9167(
            RenderContext renderContext) {
        PrimProgram prog =
                renderContext.getCurPrimProgram();
        if (prog == null || prog.uMatMode == -1) {
            return;
        }
        renderContext.stagedMaterialCache.begin(prog,
                renderContext.frameCount);
        stage1i(renderContext, prog.uMatMode,
                StagedMaterialCache.I_MAT_MODE, 6, true);
        stage1f(renderContext, prog.uAlphaCutoff,
                StagedMaterialCache.F_ALPHA_CUTOFF,
                -1.0f, true);
    }

    /* BUILD 9.169: masked-caster cheap staging
     * (Perf9169): stage only uMatMode 5 + the exact
     * cutoff applyFaceMaterial's caster arm would
     * stage, through the staged cache. Mode 5 reads
     * tint alpha, texel alpha, useTexture and the
     * cutoff only; the caller has already staged
     * vColor, bound the diffuse (media substitution
     * and placeholder re-request included) and
     * staged the UV matrix, in the exact order. */
    private final void stageCasterMasked9169(
            RenderContext renderContext, float cutoff) {
        PrimProgram prog =
                renderContext.getCurPrimProgram();
        if (prog == null || prog.uMatMode == -1) {
            return;
        }
        renderContext.stagedMaterialCache.begin(prog,
                renderContext.frameCount);
        stage1i(renderContext, prog.uMatMode,
                StagedMaterialCache.I_MAT_MODE, 5, true);
        stage1f(renderContext, prog.uAlphaCutoff,
                StagedMaterialCache.F_ALPHA_CUTOFF,
                cutoff, true);
    }

    /* BUILD 9.170: glow-face cheap staging
     * (Perf9170): stage only uMatMode 4 + clamped
     * TE glow + the exact cutoff applyFaceMaterial's
     * glow arm would stage, through the staged
     * cache. Mode 4 in the opaque fragment shaders
     * reads vBaseColor (vColor), texel (diffuse
     * bind + UV matrix), uGlow, uAlphaCutoff and
     * useTexture only; the caller has already
     * staged vColor, bound the diffuse and staged
     * the UV matrix in the exact order. Passes 1/2
     * only -- pass 3 glow discards and skips
     * before staging, so no cache is consulted on
     * the 9.29 HUD-fence pass. */
    private final void stageGlowCheap9170(
            RenderContext renderContext, float glow,
            float cutoff) {
        PrimProgram prog =
                renderContext.getCurPrimProgram();
        if (prog == null || prog.uMatMode == -1) {
            return;
        }
        renderContext.stagedMaterialCache.begin(prog,
                renderContext.frameCount);
        stage1i(renderContext, prog.uMatMode,
                StagedMaterialCache.I_MAT_MODE, 4, true);
        stage1f(renderContext, prog.uGlow,
                StagedMaterialCache.F_GLOW,
                Math.min(Math.max(glow, 0.0f), 1.0f),
                true);
        stage1f(renderContext, prog.uAlphaCutoff,
                StagedMaterialCache.F_ALPHA_CUTOFF,
                cutoff, true);
    }

    /* BUILD 9.170: record a rigged face's scene
     * pass-1 mask for pass-2 reuse (Perf9170).
     * Frame-keyed prim scratch; a new frame fills
     * -1 so a stale mask can never be consumed. */
    private final void recordFaceMask9170(
            RenderContext renderContext, int face,
            int mask) {
        if (face < 0 || face >= this.FaceCount) {
            return;
        }
        if (this.faceMask9170 == null
                || this.faceMask9170.length
                        < this.FaceCount) {
            this.faceMask9170 =
                    new int[this.FaceCount];
            this.faceMaskFrame9170 = -1;
        }
        if (this.faceMaskFrame9170
                != renderContext.frameCount) {
            java.util.Arrays.fill(this.faceMask9170,
                    -1);
            this.faceMaskFrame9170 =
                    renderContext.frameCount;
        }
        this.faceMask9170[face] = mask;
    }

    private final int recordedMask9170(
            RenderContext renderContext, int face) {
        if (this.faceMask9170 == null || face < 0
                || face >= this.faceMask9170.length
                || this.faceMaskFrame9170
                        != renderContext.frameCount) {
            return -1;
        }
        return this.faceMask9170[face];
    }

    /* BUILD 9.44: lastFace > i submits the merged run
     * [i, lastFace] (identical submission state, verified by
     * the caller) as one index-range draw; lastFace == i is
     * the historical single-face draw. */
    private final int DrawFaceFast20(RenderContext renderContext, DrawableGeometry drawableGeometry, int i, int i2, DrawableFaceTexture drawableFaceTexture, float[] floats, int i3, int i4, FaceMaterialDraw matDraw, float glow, int lastFace, boolean fullbright) {
        /* BUILD 9.170 (Perf9170): glow-source guards.
         * Pass-3 glow discards in the blended program
         * (writes nothing today); a non-glow face
         * stages uGlow 0 and adds exactly zero RGB.
         * Both skip before classification; the face
         * loops normally skip first, this guard
         * covers single-face prims and the CAV rigid
         * fallback. Return 0: glow pass-2 scheduling
         * is gated off, so no caller needs the mask. */
        if (com.lumiyaviewer.lumiya.render.Perf9170
                .glowDiscardSkip9170(this.fast9170,
                        renderContext.glowSourcePass,
                        i4)) {
            com.lumiyaviewer.lumiya.render.Perf9170
                    .noteGlowPass3FaceSkipped9170();
            return 0;
        }
        if (com.lumiyaviewer.lumiya.render.Perf9170
                .glowFaceSkip9170(this.fast9170,
                        renderContext.glowSourcePass,
                        glow)) {
            com.lumiyaviewer.lumiya.render.Perf9170
                    .noteGlowNonGlowSkipped9170();
            return 0;
        }
        int faceRenderMask = faceMask9174(i, i2,
                drawableFaceTexture, matDraw, glow, i4,
                true, false, renderContext.glowSourcePass,
                renderContext.shadowCasterPass);
        /* BUILD 9.170: record rigged scene pass-1
         * masks for pass-2 reuse (Perf9170). */
        if (this.fast9170 && this.isRiggedMesh
                && i >= 0 && i4 == 1
                && !renderContext.glowSourcePass
                && !renderContext.shadowCasterPass) {
            recordFaceMask9170(renderContext, i,
                    faceRenderMask);
        }
        if ((faceRenderMask & i4) == 0) {
            return faceRenderMask;
        }
        if (i4 == 3 && (i2 & 0xff000000) == 0xff000000) {
            com.lumiyaviewer.lumiya.render.Perf9175
                    .hudAlphaZeroDrawn9175++;
        }
        /* BUILD 9.167: depth-only caster face/group
         * run -- stage mode 6 + cutoff -1 only, skip
         * vColor / texture bind / UV matrix /
         * material staging (Perf9167). Exact faces
         * in the caster pass are counted as the
         * denominator. */
        boolean depthOnly9167 = casterDepthOnly9167(
                renderContext, i4, i2,
                drawableFaceTexture, matDraw, glow);
        boolean masked9169 = false;
        float maskedCutoff9169 = -1.0f;
        if (depthOnly9167) {
            stageCasterDepthOnly9167(renderContext);
            this.cachedColorValid = false;
            this.cachedTexMatrixValid = false;
            this.cachedClassicAutoMask = -1;
            this.cachedMatValid9169 = false;
            this.classicOutcomeValid9170 = false;
            com.lumiyaviewer.lumiya.render.Perf9167
                    .noteDepthOnly9167();
        } else {
            /* BUILD 9.169: decide masked-cheap here
             * so it is not counted as an exact
             * submission; the staging below reuses
             * this verdict and cutoff. */
            if (renderContext.shadowCasterPass
                    && i4 == 1
                    && com.lumiyaviewer.lumiya.render
                            .Perf9166.enabled9166()) {
                if (this.fastOpaque9169) {
                    float cut9169 = faceAuto9174(i, i2,
                            drawableFaceTexture, matDraw,
                            glow, 1, true)
                            ? AlphaMaskPolicy.CUTOFF
                            : faceCutoff9174(i, i2,
                                    drawableFaceTexture,
                                    matDraw, glow, 1);
                    masked9169 = com.lumiyaviewer.lumiya
                            .render.Perf9169
                            .maskedCaster9169(
                                    true, true, true, 1,
                                    cut9169);
                    maskedCutoff9169 = cut9169;
                }
                if (!masked9169) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9167.noteExact9167();
                }
            }
        PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(curPrimProgram);
        if (!this.uniformCacheEnabled || !this.cachedColorValid
                || this.cachedColor != i2) {
            /* BUILD 9.112 (F1): the per-prim 9.44 cache
             * still decides; the staged cache additionally
             * skips a cross-prim repeat of the same colour
             * in the same program/frame. Pass 3
             * (uniformCacheEnabled false) stages exactly
             * as before. */
            if (!this.uniformCacheEnabled
                    || renderContext.stagedMaterialCache
                            .beginVColor(curPrimProgram,
                                    renderContext.frameCount,
                                    (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f)) {
                GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i2 & 255)) / 255.0f, (255 - ((i2 >> 8) & 255)) / 255.0f, (255 - ((i2 >> 16) & 255)) / 255.0f, (255 - ((i2 >> 24) & 255)) / 255.0f);
            }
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
            stageMatrix(renderContext, curPrimProgram2.uTexMatrix,
                    StagedMaterialCache.M_TEX, floats, i3,
                    this.uniformCacheEnabled);
            System.arraycopy(floats, i3, this.cachedTexMatrix, 0, 16);
            this.cachedTexMatrixValid = true;
        }
        boolean autoMask = faceAuto9174(i, i2,
                drawableFaceTexture, matDraw, glow, i4,
                true);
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
        /* BUILD 9.169 (Perf9169): masked-caster
         * cheap staging first (mode 5 + exact
         * cutoff only), then the repeat material-
         * staging skip; OFF falls through to the
         * exact 9.168 classic/apply staging below. */
        boolean legacy9169 = legacyEmissive(matDraw,
                i2, i4, false);
        /* BUILD 9.170 (Perf9170): classic-outcome key
         * for this face -- exactly what
         * applyFaceMaterial's classic arm stages
         * beyond the pass/frame-fixed floor and
         * dynamic pair. HUD terms are pass-3 only
         * and this skip never runs there. */
        boolean classicArm9170 = matDraw == null
                || !renderContext.materialsEnabled;
        float outcomeCutoff9170 = autoMask
                ? AlphaMaskPolicy.CUTOFF
                : faceCutoff9174(i, i2,
                        drawableFaceTexture, matDraw,
                        glow, i4);
        boolean outcomeFb9170 =
                AlphaMaskPolicy.fullbrightStaged(
                        renderContext.fullbrightEnabled,
                        fullbright,
                        matDraw != null
                                && matDraw.material.pbr,
                        false);
        float outcomeGlow9170 =
                AlphaMaskPolicy.glowStaged(glow,
                        renderContext.glowGain, false);
        boolean sameOutcome9170 =
                this.classicOutcomeValid9170
                && legacy9169 == this.classicLegacy9170
                && outcomeCutoff9170
                        == this.classicCutoff9170
                && outcomeFb9170
                        == this.classicFullbright9170
                && outcomeGlow9170
                        == this.classicGlow9170;
        if (masked9169) {
            stageCasterMasked9169(renderContext,
                    maskedCutoff9169);
            this.cachedClassicAutoMask = -1;
            this.cachedMatValid9169 = false;
            this.classicOutcomeValid9170 = false;
            com.lumiyaviewer.lumiya.render.Perf9169
                    .noteMaskedCheap9169();
        } else if (com.lumiyaviewer.lumiya.render
                .Perf9170.glowCheap9170(this.fast9170,
                        renderContext.glowSourcePass,
                        i4)) {
            /* BUILD 9.170: glow face stages mode 4 +
             * glow + cutoff only (Perf9170). */
            stageGlowCheap9170(renderContext, glow,
                    outcomeCutoff9170);
            this.cachedClassicAutoMask = -1;
            this.cachedMatValid9169 = false;
            this.classicOutcomeValid9170 = false;
            com.lumiyaviewer.lumiya.render.Perf9170
                    .noteGlowCheapStaged9170();
        } else if (this.uniformCacheEnabled
                && com.lumiyaviewer.lumiya.render
                        .Perf9169
                        .repeatStagingSkip9169(
                                this.fastOpaque9169,
                                renderContext
                                        .shadowCasterPass,
                                !renderContext
                                        .shadowCasterPass
                                        || com.lumiyaviewer
                                                .lumiya.render
                                                .Perf9166
                                                .enabled9166(),
                                i4,
                                this.cachedMatValid9169
                                        && matDraw
                                                == this.cachedMat9169,
                                autoMask
                                        == this.cachedMatAuto9169
                                        && fullbright
                                                == this.cachedMatFullbright9169
                                        && glow
                                                == this.cachedMatGlow9169
                                        && legacy9169
                                                == this.cachedMatLegacy9169)) {
            com.lumiyaviewer.lumiya.render.Perf9169
                    .noteRepeatSkipped9169();
        } else if (this.uniformCacheEnabled
                && com.lumiyaviewer.lumiya.render
                        .Perf9170
                        .classicOutcomeSkip9170(
                                this.fast9170, i4,
                                renderContext
                                        .glowSourcePass,
                                renderContext
                                        .shadowCasterPass,
                                classicArm9170,
                                sameOutcome9170)) {
            /* BUILD 9.170: distinct record, identical
             * classic staging already in the program
             * (Perf9170). */
            com.lumiyaviewer.lumiya.render.Perf9170
                    .noteClassicOutcomeSkipped9170();
        } else if (this.uniformCacheEnabled && matDraw == null
                && this.cachedClassicAutoMask == (autoMask ? 1 : 0)
                && this.cachedClassicFullbright == fullbright
                && this.cachedClassicGlow == glow) {
            // identical classic staging already in the program;
            // BUILD 9.112: the skip changes no GL state, so
            // the staged-material cache entries recorded by
            // the first face stay truthful.
            /* BUILD 9.170: record the outcome so a
             * following distinct-record classic face
             * can skip against this staging. */
            if (this.fast9170
                    && !renderContext.glowSourcePass
                    && !renderContext.shadowCasterPass) {
                this.classicLegacy9170 = legacy9169;
                this.classicCutoff9170 =
                        outcomeCutoff9170;
                this.classicFullbright9170 =
                        outcomeFb9170;
                this.classicGlow9170 = outcomeGlow9170;
                this.classicOutcomeValid9170 = true;
            }
        } else {
            applyFaceMaterial(renderContext, matDraw, false, autoMask, i4, legacy9169, fullbright, glow);
            this.cachedClassicAutoMask = matDraw == null
                    ? (autoMask ? 1 : 0) : -1;
            this.cachedClassicFullbright = fullbright;
            this.cachedClassicGlow = glow;
            if (this.fastOpaque9169
                    && this.uniformCacheEnabled) {
                this.cachedMat9169 = matDraw;
                this.cachedMatValid9169 = true;
                this.cachedMatAuto9169 = autoMask;
                this.cachedMatFullbright9169 =
                        fullbright;
                this.cachedMatGlow9169 = glow;
                this.cachedMatLegacy9169 = legacy9169;
            }
            /* BUILD 9.170: record the classic outcome
             * only where applyFaceMaterial took the
             * classic arm in a scene pass; material,
             * glow and shadow staging invalidate it. */
            if (this.fast9170
                    && this.uniformCacheEnabled
                    && classicArm9170
                    && !renderContext.glowSourcePass
                    && !renderContext.shadowCasterPass) {
                this.classicLegacy9170 = legacy9169;
                this.classicCutoff9170 =
                        outcomeCutoff9170;
                this.classicFullbright9170 =
                        outcomeFb9170;
                this.classicGlow9170 = outcomeGlow9170;
                this.classicOutcomeValid9170 = true;
            } else {
                this.classicOutcomeValid9170 = false;
            }
        }
        /* BUILD 9.79: double-sided cull-off. A merged face
         * run never carries a material record
         * (sameFaceSubmissionState), so a run head is never
         * double-sided; the state wrap is per submission. */
        }
        /* BUILD 9.112 (F5): first drawn face binds the
         * geometry (passes 1/2; pass 3 bound at entry). */
        if (!this.fastGeometryBound) {
            drawableGeometry.GLBindBuffers20(renderContext);
            this.fastGeometryBound = true;
        }
        boolean cullOffFast = cullOffFace(matDraw);
        boolean cullWasOnFast = cullOffFast
                && renderContext.cullWasOn9190(false);
        if (cullWasOnFast) {
            GLES20.glDisable(2884);
            renderContext.noteCullSet9190(false);
        }
        try {
            if (i == -1) {
                drawableGeometry.GLDrawAll20(renderContext);
            } else if (lastFace > i) {
                drawableGeometry.GLDrawFaceRange20(renderContext, i, lastFace);
            } else {
                drawableGeometry.GLDrawFace20(renderContext, i);
            }
            /* BUILD 9.125: draw-call counter (dev scan). */
            DrawBatching.noteDraw(i == -1 ? 1
                    : lastFace - i + 1);
        } finally {
            if (cullWasOnFast) {
                GLES20.glEnable(2884);
                renderContext.noteCullSet9190(true);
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
    /* BUILD 9.125: the constructor-state half of
     * sameFaceSubmissionState -- everything that cannot
     * change for this prim instance. The 9.125 batch
     * plan groups on this; classification mask,
     * auto-mask verdict and placeholder suppression
     * (texture verdicts settle asynchronously) are
     * re-verified per frame before a group submits. */
    private final boolean sameStaticFaceState(int a, int b) {
        int[] colors = this.FaceColorsIDs;
        DrawableFaceTexture[] textures = this.FaceTextures;
        float[] uv = this.FaceUVMatrices;
        if (colors == null || textures == null || uv == null) {
            return false;
        }
        /* BUILD 9.164: material faces may group when
         * their records are field-for-field identical
         * and every map holder names the same texture
         * (per-frame map-loaded agreement is verified
         * before submission). Classic-vs-material
         * never groups. */
        FaceMaterialDraw matA = this.faceMaterialDraws != null
                ? this.faceMaterialDraws[a] : null;
        FaceMaterialDraw matB = this.faceMaterialDraws != null
                ? this.faceMaterialDraws[b] : null;
        if ((matA == null) != (matB == null)) {
            return false;
        }
        if (matA != null && (!com.lumiyaviewer.lumiya
                        .render.Perf9164.sameMaterial9164(
                                matA.material, matB.material)
                || !sameMapHolder9164(matA.mapUnit1,
                        matB.mapUnit1)
                || !sameMapHolder9164(matA.normalMap,
                        matB.normalMap)
                || !sameMapHolder9164(matA.emissiveMap,
                        matB.emissiveMap))) {
            return false;
        }
        if (colors[a * 2] != colors[b * 2]
                || colors[a * 2 + 1] != colors[b * 2 + 1]) {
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
        } else if (!texA.sameTextureAs(texB)) {
            return false;
        }
        for (int k = 0; k < 16; k++) {
            if (uv[a * 16 + k] != uv[b * 16 + k]) {
                return false;
            }
        }
        return true;
    }

    /* BUILD 9.164 helpers. */
    private static boolean sameMapHolder9164(
            DrawableFaceTexture a, DrawableFaceTexture b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.sameTextureAs(b);
    }

    private final FaceMaterialDraw matDrawAt9164(int f) {
        return this.faceMaterialDraws != null
                && f < this.faceMaterialDraws.length
                ? this.faceMaterialDraws[f] : null;
    }

    /* Per-frame: every material-map holder of face f
     * agrees with the head's on loaded state, so the
     * head's useMR/useSpec/useNormal/useEmissive
     * staging is exactly what f would stage. */
    private final boolean mapLoadedAgree9164(
            int head, int f) {
        FaceMaterialDraw h = matDrawAt9164(head);
        FaceMaterialDraw d = matDrawAt9164(f);
        if (h == null || d == null) {
            return h == d;
        }
        return loadedEq9164(h.mapUnit1, d.mapUnit1)
                && loadedEq9164(h.normalMap, d.normalMap)
                && loadedEq9164(h.emissiveMap,
                        d.emissiveMap);
    }

    private static boolean loadedEq9164(
            DrawableFaceTexture a, DrawableFaceTexture b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.isLoaded() == b.isLoaded();
    }

    public final boolean hasMaterialFace9164() {
        if (this.isSingleFace) {
            return this.singleFaceMaterialDraw != null;
        }
        if (this.faceMaterialDraws != null) {
            for (FaceMaterialDraw d
                    : this.faceMaterialDraws) {
                if (d != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public final int vertexCount9164() {
        return this.volumeGeometry.getVertexCount();
    }

    /* Auxiliary index buffer for a face set at this
     * prim's index width; countOut[0] = index count. */
    private final GLLoadableBuffer auxBuffer9164(
            int[] faces, int[] countOut) {
        if (this.volumeGeometry.getVertexCount()
                > 65536) {
            int[] data = this.volumeGeometry
                    .groupedIndexData32(faces);
            DirectByteBuffer raw =
                    new DirectByteBuffer(data.length * 4);
            raw.asIntBuffer().put(data);
            raw.position(0);
            countOut[0] = data.length;
            return new GLLoadableBuffer(raw);
        }
        short[] data = this.volumeGeometry
                .groupedIndexData(faces);
        DirectByteBuffer raw =
                new DirectByteBuffer(data.length * 2);
        raw.loadFromShortArray(0, data, 0, data.length);
        raw.position(0);
        countOut[0] = data.length;
        return new GLLoadableBuffer(raw);
    }

    private final boolean sameFaceSubmissionState(int a, int b, int passMask) {
        if (!sameStaticFaceState(a, b)) {
            return false;
        }
        /* BUILD 9.164: material run-merge (consecutive
         * faces, contiguous indices, triangle order
         * preserved exactly) only under the wide
         * toggle; OFF keeps the 9.163 classic-only
         * merge. Map-loaded agreement is per-frame. */
        FaceMaterialDraw matA = matDrawAt9164(a);
        if (matA != null && (!com.lumiyaviewer.lumiya
                        .render.Perf9164.enabled9164()
                || !mapLoadedAgree9164(a, b))) {
            return false;
        }
        int[] colors = this.FaceColorsIDs;
        DrawableFaceTexture texA = this.FaceTextures[a];
        DrawableFaceTexture texB = this.FaceTextures[b];
        if (texA != null && texB != null
                && !texA.sameSuppressionAs(texB)) {
            return false;
        }
        int colorA = colors[a * 2];
        int colorB = colors[b * 2];
        float glowA = Float.intBitsToFloat(colors[a * 2 + 1]);
        float glowB = Float.intBitsToFloat(colors[b * 2 + 1]);
        FaceMaterialDraw matB = matDrawAt9164(b);
        return faceMask9174(a, colorA, texA, matA,
                        glowA, passMask, true, false,
                        false, false)
                == faceMask9174(b, colorB, texB, matB,
                        glowB, passMask, true, false,
                        false, false)
                && faceAuto9174(a, colorA, texA, matA,
                        glowA, passMask, true)
                == faceAuto9174(b, colorB, texB, matB,
                        glowB, passMask, true)
                && legacyEmissive(matA, colorA, passMask, false)
                        == legacyEmissive(matB, colorB,
                                passMask, false)
                && cullOffFace(matA) == cullOffFace(matB);
    }

    /* BUILD 9.125: build the batch plan once. Only
     * classic faces (no material record) group, only
     * groups of >= 2 keep an auxiliary buffer; a prim
     * with no such group records an empty plan and
     * never re-checks. */
    private final void buildBatchPlan() {
        this.batchPlanBuilt = true;
        int n = this.FaceCount;
        /* BUILD 9.164: every face partitions; classic
         * faces keep their exact 9.163 classes (the
         * relation restricted to classic faces is
         * unchanged), identical-material faces form
         * their own groups, flagged for the toggle. */
        boolean[] all = new boolean[n];
        java.util.Arrays.fill(all, true);
        boolean[][] same = new boolean[n][n];
        for (int a = 0; a < n; a++) {
            for (int b = a + 1; b < n; b++) {
                if (sameStaticFaceState(a, b)) {
                    same[a][b] = true;
                    same[b][a] = true;
                }
            }
        }
        int[][] groups = DrawBatching.partition(all, same);
        int keep = 0;
        for (int[] g : groups) {
            if (g.length >= 2) {
                keep++;
            }
        }
        this.batchGroups = new int[keep][];
        this.batchBuffers = new GLLoadableBuffer[keep];
        this.batchIndexCounts = new int[keep];
        this.batchGroupMaterial9164 = new boolean[keep];
        this.batchIndexType9164 =
                this.volumeGeometry.getVertexCount() > 65536
                        ? 5125 : 5123;
        int w = 0;
        int[] countOut = new int[1];
        for (int[] g : groups) {
            if (g.length < 2) {
                continue;
            }
            this.batchGroups[w] = g;
            this.batchBuffers[w] =
                    auxBuffer9164(g, countOut);
            this.batchIndexCounts[w] = countOut[0];
            this.batchGroupMaterial9164[w] =
                    matDrawAt9164(g[0]) != null;
            w++;
        }
    }

    /* BUILD 9.129: cheap static instancing
     * candidate check (no buffers built): classic
     * faces only -- no material/PBR record on any
     * face, no glow face, not rigged, geometry in
     * 16-bit index space. Object-level exclusions
     * (attachment/linkset/media/hover/particles/
     * flexi/TextureAnim/picked) live in
     * DrawableObject.instanceCandidate. */
    public final boolean instanceStaticCandidate() {
        /* BUILD 9.164: material/glow faces and
         * >65,536-vertex multi-face geometry are
         * candidates (32-bit auxiliary indices);
         * DrawableObject.instanceCandidate rejects
         * them again when the wide toggle is OFF, so
         * OFF submission is exact 9.163. Single-face
         * prims draw the whole 16-bit geometry buffer
         * and stay size-gated. */
        if (this.isRiggedMesh) {
            return false;
        }
        int vc = this.volumeGeometry.getVertexCount();
        if (vc <= 0
                || this.volumeGeometry.getIndexCount()
                        <= 0) {
            return false;
        }
        if (this.isSingleFace) {
            return vc <= 65536
                    && this.singleFaceTexture != null;
        }
        return this.FaceCount > 0
                && this.FaceTextures != null
                && this.FaceColorsIDs != null
                && this.FaceUVMatrices != null;
    }

    private final void buildInstancePlan() {
        this.instancePlanBuilt = true;
        this.instancePlanEligible = false;
        if (!instanceStaticCandidate()) {
            return;
        }
        if (this.isSingleFace) {
            this.instanceUnits = new int[][]{{-1}};
            this.instanceBuffers =
                    new GLLoadableBuffer[1];
            this.instanceIndexCounts = new int[]{
                    this.volumeGeometry.getIndexCount()};
            this.instanceIndexTypes9164 =
                    new int[]{5123};
            this.instancePlanEligible = true;
            return;
        }
        if (!this.batchPlanBuilt) {
            buildBatchPlan();
        }
        int n = this.FaceCount;
        boolean[] grouped = new boolean[n];
        int units = 0;
        if (this.batchGroups != null) {
            for (int[] g : this.batchGroups) {
                units++;
                for (int f : g) {
                    grouped[f] = true;
                }
            }
        }
        for (int f = 0; f < n; f++) {
            if (!grouped[f]) {
                units++;
            }
        }
        this.instanceUnits = new int[units][];
        this.instanceBuffers = new GLLoadableBuffer[units];
        this.instanceIndexCounts = new int[units];
        this.instanceIndexTypes9164 = new int[units];
        int w = 0;
        if (this.batchGroups != null) {
            for (int gi = 0;
                    gi < this.batchGroups.length; gi++) {
                this.instanceUnits[w] = this.batchGroups[gi];
                this.instanceBuffers[w] =
                        this.batchBuffers[gi];
                this.instanceIndexCounts[w] =
                        this.batchIndexCounts[gi];
                this.instanceIndexTypes9164[w] =
                        this.batchIndexType9164;
                w++;
            }
        }
        for (int f = 0; f < n; f++) {
            if (grouped[f]) {
                continue;
            }
            int[] unit = new int[]{f};
            int[] countOut = new int[1];
            GLLoadableBuffer buf =
                    auxBuffer9164(unit, countOut);
            if (countOut[0] == 0) {
                continue;
            }
            this.instanceUnits[w] = unit;
            this.instanceBuffers[w] = buf;
            this.instanceIndexCounts[w] = countOut[0];
            this.instanceIndexTypes9164[w] =
                    this.batchIndexType9164;
            w++;
        }
        if (w < units) {
            /* Empty-index faces dropped: shrink so
             * unit count is exact. A dropped face
             * draws nothing per-object either (zero
             * indices), so coverage is identical. */
            this.instanceUnits = java.util.Arrays
                    .copyOf(this.instanceUnits, w);
            this.instanceBuffers = java.util.Arrays
                    .copyOf(this.instanceBuffers, w);
            this.instanceIndexCounts = java.util.Arrays
                    .copyOf(this.instanceIndexCounts, w);
            this.instanceIndexTypes9164 = java.util.Arrays
                    .copyOf(this.instanceIndexTypes9164, w);
        }
        this.instancePlanEligible = w > 0;
    }

    public final int instanceUnitCount() {
        if (!this.instancePlanBuilt) {
            buildInstancePlan();
        }
        return this.instancePlanEligible
                ? this.instanceUnits.length : 0;
    }

    /* BUILD 9.129 per-frame verification, decided
     * BEFORE any instanced submission: every face
     * must classify pass-1 only (no blended
     * component -- the instanced group never
     * enters pass 2), no placeholder suppression,
     * no live media, auto-mask uniform within
     * each unit. Grouped objects share this prim,
     * so one verdict covers the group. False =
     * exact per-object fallback. */
    public final boolean verifyInstanceFrame() {
        verdictSnapshot9174();
        if (!this.instancePlanBuilt) {
            buildInstancePlan();
        }
        if (!this.instancePlanEligible) {
            return false;
        }
        if (this.isSingleFace) {
            DrawableFaceTexture tex =
                    this.singleFaceTexture;
            return faceMask9174(0,
                    this.singleFaceColor, tex,
                    this.singleFaceMaterialDraw,
                    this.singleFaceGlow, 1, true, false,
                    false, false) == 1
                    && !tex.suppressPlaceholderDraw()
                    && !tex.isLiveMediaFace();
        }
        for (int[] unit : this.instanceUnits) {
            int head = unit[0];
            FaceMaterialDraw headMat =
                    matDrawAt9164(head);
            boolean headAuto = faceAuto9174(head,
                    this.FaceColorsIDs[head * 2],
                    this.FaceTextures[head], headMat,
                    Float.intBitsToFloat(
                            this.FaceColorsIDs[head * 2 + 1]),
                    1, true);
            for (int f : unit) {
                int color = this.FaceColorsIDs[f * 2];
                float glow = Float.intBitsToFloat(
                        this.FaceColorsIDs[f * 2 + 1]);
                DrawableFaceTexture tex =
                        this.FaceTextures[f];
                FaceMaterialDraw mat = matDrawAt9164(f);
                if (faceMask9174(f, color, tex, mat,
                        glow, 1, true, false, false,
                        false) != 1
                        || faceAuto9174(f, color, tex, mat,
                                glow, 1, true) != headAuto
                        || !mapLoadedAgree9164(head, f)
                        || (tex != null
                                && (tex.suppressPlaceholderDraw()
                                        || tex.isLiveMediaFace()))) {
                    return false;
                }
            }
        }
        return true;
    }

    /* BUILD 9.129: stage one unit's state on the
     * instanced program and submit it instanced.
     * Colour/UV matrix write directly (the prim's
     * own caches describe the scene program's
     * uniforms, not this program's) and those
     * caches are invalidated so the next normal
     * draw restages exactly. Classic material
     * staging goes through applyFaceMaterial,
     * whose staged cache is program-keyed. */
    public final void drawInstancedUnit(
            RenderContext renderContext, int unit,
            int instanceBufferId, int instanceCount) {
        verdictSnapshot9174();
        com.lumiyaviewer.lumiya.render.shaders
                .InstancedPrimProgram prog =
                renderContext.getInstancedPrimProgram();
        int head = this.instanceUnits[unit][0];
        int color;
        float glow;
        DrawableFaceTexture tex;
        float[] uv;
        int uvOff;
        boolean fullbright;
        FaceMaterialDraw matDraw9164 = null;
        if (this.isSingleFace) {
            color = this.singleFaceColor;
            glow = this.singleFaceGlow;
            tex = this.singleFaceTexture;
            uv = this.singleFaceMatrix;
            uvOff = 0;
            fullbright = this.singleFaceFullbright;
            matDraw9164 = this.singleFaceMaterialDraw;
        } else {
            color = this.FaceColorsIDs[head * 2];
            glow = Float.intBitsToFloat(
                    this.FaceColorsIDs[head * 2 + 1]);
            tex = this.FaceTextures[head];
            uv = this.FaceUVMatrices;
            uvOff = head * 16;
            fullbright = this.faceFullbright != null
                    && this.faceFullbright[head];
            matDraw9164 = matDrawAt9164(head);
        }
        GLES20.glUniform4f(prog.vColor,
                (255 - (color & 255)) / 255.0f,
                (255 - ((color >> 8) & 255)) / 255.0f,
                (255 - ((color >> 16) & 255)) / 255.0f,
                (255 - ((color >> 24) & 255)) / 255.0f);
        renderContext.bindFaceTexture(tex);
        if (uv != null) {
            GLES20.glUniformMatrix4fv(prog.uTexMatrix,
                    1, false, uv, uvOff);
        }
        boolean autoMask = faceAuto9174(head, color,
                tex, matDraw9164, glow, 1, true);
        /* BUILD 9.164: stage the unit head's material
         * record in full on the instanced program
         * (same prim_opaque fragment stage); verified
         * identical for every face in the unit. */
        applyFaceMaterial(renderContext, matDraw9164,
                false, autoMask, 1,
                legacyEmissive(matDraw9164, color, 1,
                        false),
                fullbright, glow);
        this.cachedColorValid = false;
        this.cachedTexMatrixValid = false;
        this.cachedClassicAutoMask = -1;
        boolean cullOff9164 = cullOffFace(matDraw9164);
        boolean cullWasOn9164 = cullOff9164
                && renderContext.cullWasOn9190(false);
        if (cullWasOn9164) {
            GLES20.glDisable(2884);
            renderContext.noteCullSet9190(false);
        }
        try {
            int type9164 = this.instanceIndexTypes9164
                    != null
                    && unit < this.instanceIndexTypes9164
                            .length
                    ? this.instanceIndexTypes9164[unit]
                    : 5123;
            if (type9164 == 5125) {
                com.lumiyaviewer.lumiya.render.Perf9164
                        .wideIndexDraws9164++;
            }
            this.volumeGeometry.GLDrawInstanced30(
                    renderContext, prog,
                    this.instanceBuffers[unit],
                    this.instanceIndexCounts[unit],
                    instanceBufferId, instanceCount,
                    type9164);
        } finally {
            if (cullWasOn9164) {
                GLES20.glEnable(2884);
                renderContext.noteCullSet9190(true);
            }
        }
    }

    /* BUILD 9.125: batched pass-1 submission. Returns
     * the OR of every face's render mask (the value
     * the per-face loop returns, so pass-2 scheduling
     * is identical), or -1 to fall back to the exact
     * per-face loop. Fallback is decided BEFORE any
     * GL submission: every grouped face must currently
     * classify into pass 1 with the group head's
     * auto-mask verdict, no placeholder suppression,
     * and no live media. Material faces and ungrouped
     * classic faces submit through DrawFaceFast20
     * unchanged, after the groups (pass 1 is
     * depth-tested opaque/masked; intra-prim order is
     * state-safe, the 9.106 opaque-sort argument). */
    private final int drawBatchedFast20(
            RenderContext renderContext) {
        if (!this.batchPlanBuilt) {
            buildBatchPlan();
        }
        if (this.batchGroups == null
                || this.batchGroups.length == 0) {
            return -1;
        }
        /* BUILD 9.164: wide ON verifies and falls back
         * PER GROUP (one async texture verdict no
         * longer un-batches the whole prim) and admits
         * identical-material groups. Wide OFF is the
         * exact 9.163 path: classic groups only, any
         * disagreement falls the whole prim back. */
        boolean wide9164 = com.lumiyaviewer.lumiya
                .render.Perf9164.enabled9164();
        int n = this.FaceCount;
        /* BUILD 9.189: unconditional scratch (was
         * GC-toggle-gated grouped scratch + fresh
         * group arrays per prim draw; toggle OFF in
         * Nessa's scanned set). */
        boolean[] grouped = groupedScratch9140(n);
        boolean[] groupGood = boolScratch9189(
                groupGoodScratch9189,
                this.batchGroups.length);
        /* BUILD 9.173: per-group classification mask
         * (rigged grouped faces record it for the
         * 9.170 pass-2 reuse, exactly as the per-face
         * loop records each face). */
        int[] groupMask9173 = intScratch9189(
                groupMaskScratch9189,
                this.batchGroups.length);
        int goodGroups = 0;
        int mask = 0;
        for (int gi = 0; gi < this.batchGroups.length;
                gi++) {
            int[] g = this.batchGroups[gi];
            if (!wide9164
                    && this.batchGroupMaterial9164[gi]) {
                continue;
            }
            /* BUILD 9.174: batch-verification verdict
             * cache (Perf9174). Exact epoch snapshot;
             * hit replicates the verified outcome and
             * its fallback counters, miss verifies
             * exactly as 9.173 and stores. */
            int flags9174 = (wide9164 ? 1 : 0)
                    | (renderContext.shadowCasterPass
                            ? 2 : 0)
                    | (renderContext.glowSourcePass
                            ? 4 : 0);
            if (groupVerifyHit9174(gi, g, flags9174)) {
                mask |= this.groupOrMask9174[gi];
                if (this.groupGood9174[gi]) {
                    groupGood[gi] = true;
                    groupMask9173[gi] =
                            this.groupHeadMask9174[gi];
                    goodGroups++;
                    for (int f : g) {
                        grouped[f] = true;
                    }
                } else if (!wide9164) {
                    DrawBatching.noteFallback();
                    return -1;
                } else {
                    DrawBatching.noteFallback();
                    com.lumiyaviewer.lumiya.render
                            .Perf9164
                            .groupFallbacks9164++;
                }
                continue;
            }
            int groupOr9174 = 0;
            int head = g[0];
            int headColor = this.FaceColorsIDs[head * 2];
            float headGlow = Float.intBitsToFloat(
                    this.FaceColorsIDs[head * 2 + 1]);
            DrawableFaceTexture headTex =
                    this.FaceTextures[head];
            FaceMaterialDraw headMat =
                    matDrawAt9164(head);
            boolean headAuto = faceAuto9174(head,
                    headColor, headTex, headMat,
                    headGlow, 1, true);
            /* BUILD 9.169: verification verdict reuse
             * (Perf9169). Grouped faces share static
             * state by plan construction; equal holder
             * verdicts make the head's classification
             * this face's. OFF classifies every face
             * exactly as 9.168. */
            boolean verify9169 = this.fastOpaque9169;
            int headMask9169 = verify9169
                    ? faceMask9174(head, headColor,
                            headTex, headMat, headGlow,
                            1, true, false,
                            renderContext.glowSourcePass,
                            renderContext.shadowCasterPass)
                    : 0;
            boolean headBadTex9169 = verify9169
                    && headTex != null
                    && (headTex.suppressPlaceholderDraw()
                            || headTex.isLiveMediaFace());
            boolean good = true;
            for (int f : g) {
                int color = this.FaceColorsIDs[f * 2];
                float glow = Float.intBitsToFloat(
                        this.FaceColorsIDs[f * 2 + 1]);
                DrawableFaceTexture tex = this.FaceTextures[f];
                FaceMaterialDraw mat = matDrawAt9164(f);
                boolean reuse9169 = f != head
                        && com.lumiyaviewer.lumiya.render
                                .Perf9169.verifyReuse9169(
                                        verify9169,
                                        renderContext
                                                .shadowCasterPass,
                                        !renderContext
                                                .shadowCasterPass
                                                || com.lumiyaviewer
                                                        .lumiya
                                                        .render
                                                        .Perf9166
                                                        .enabled9166(),
                                        (headTex == null
                                                && tex == null)
                                                || (headTex != null
                                                        && headTex
                                                                .sameVerdictAs9169(tex)));
                int faceMask;
                boolean autoF9169;
                boolean badTex9169;
                if (f == head && verify9169) {
                    faceMask = headMask9169;
                    autoF9169 = headAuto;
                    badTex9169 = headBadTex9169;
                } else if (reuse9169) {
                    faceMask = headMask9169;
                    autoF9169 = headAuto;
                    badTex9169 = headBadTex9169;
                    com.lumiyaviewer.lumiya.render
                            .Perf9169
                            .noteVerifyReused9169();
                } else {
                    /* BUILD 9.166: classify with the
                     * live pass context -- in the shadow
                     * caster pass authored-hidden
                     * tint-alpha-0 faces mask 0 and must
                     * fall back per-face (cast nothing),
                     * never group-submit into the map.
                     * Scene pass values are unchanged
                     * (both flags false there). */
                    faceMask = faceMask9174(f, color,
                            tex, mat, glow, 1, true,
                            false,
                            renderContext.glowSourcePass,
                            renderContext.shadowCasterPass);
                    autoF9169 = faceAuto9174(f, color,
                            tex, mat, glow, 1, true);
                    badTex9169 = tex != null
                            && (tex.suppressPlaceholderDraw()
                                    || tex.isLiveMediaFace());
                    if (verify9169 && f != head) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9169
                                .noteVerifyClassified9169();
                    }
                }
                mask |= faceMask;
                groupOr9174 |= faceMask;
                if ((faceMask & 1) == 0
                        || autoF9169 != headAuto
                        || !mapLoadedAgree9164(head, f)
                        || badTex9169) {
                    good = false;
                    if (!wide9164) {
                        groupVerifyStore9174(gi, g,
                                flags9174, false,
                                groupOr9174,
                                headMask9169);
                        DrawBatching.noteFallback();
                        return -1;
                    }
                }
            }
            if (good) {
                groupGood[gi] = true;
                groupMask9173[gi] = headMask9169 != 0
                        || verify9169 ? headMask9169
                        : faceMask9174(head, headColor,
                                headTex, headMat,
                                headGlow, 1, true,
                                false,
                                renderContext
                                        .glowSourcePass,
                                renderContext
                                        .shadowCasterPass);
                goodGroups++;
                for (int f : g) {
                    grouped[f] = true;
                }
                groupVerifyStore9174(gi, g, flags9174,
                        true, groupOr9174,
                        groupMask9173[gi]);
            } else {
                groupVerifyStore9174(gi, g, flags9174,
                        false, groupOr9174,
                        headMask9169);
                DrawBatching.noteFallback();
                com.lumiyaviewer.lumiya.render.Perf9164
                        .groupFallbacks9164++;
            }
        }
        if (goodGroups == 0) {
            return -1;
        }
        /* Verified groups submit, then every other face
         * per-face (ungrouped, material when OFF, and
         * fallen-back group faces). Pass 1 is
         * depth-tested opaque/masked; intra-prim order
         * is state-safe (9.106 opaque-sort argument). */
        for (int gi = 0; gi < this.batchGroups.length; gi++) {
            if (!groupGood[gi]) {
                continue;
            }
            int head = this.batchGroups[gi][0];
            int color = this.FaceColorsIDs[head * 2];
            float glow = Float.intBitsToFloat(
                    this.FaceColorsIDs[head * 2 + 1]);
            int groupStage9169 =
                    stageGroupStateFast20(renderContext,
                            head, color, glow);
            if (renderContext.shadowCasterPass
                    && com.lumiyaviewer.lumiya.render
                            .Perf9166.enabled9166()) {
                if (groupStage9169 == 1) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9167.noteDepthOnly9167();
                } else if (groupStage9169 == 0) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9167.noteExact9167();
                }
                /* 2 = 9.169 masked-cheap group,
                 * counted in Perf9169. */
            }
            boolean cullOff9164 = cullOffFace(
                    matDrawAt9164(head));
            boolean cullWasOn9164 = cullOff9164
                    && renderContext.cullWasOn9190(false);
            if (cullWasOn9164) {
                GLES20.glDisable(2884);
                renderContext.noteCullSet9190(false);
            }
            try {
                if (this.batchIndexType9164 == 5125) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9164.wideIndexDraws9164++;
                }
                this.volumeGeometry.GLDrawGrouped20(
                        renderContext, this.batchBuffers[gi],
                        this.batchIndexCounts[gi],
                        this.batchIndexType9164);
            } finally {
                if (cullWasOn9164) {
                    GLES20.glEnable(2884);
                    renderContext.noteCullSet9190(true);
                }
            }
            /* BUILD 9.173: the auxiliary element
             * buffer is bound, not the geometry's;
             * the next ungrouped face must rebind
             * geometry (GL20 has no VAO to restore
             * the captured element buffer). */
            this.fastGeometryBound = false;
            DrawBatching.noteGroup(
                    this.batchGroups[gi].length);
            if (this.isRiggedMesh) {
                com.lumiyaviewer.lumiya.render.Perf9173
                        .noteGroup9173(
                                this.batchGroups[gi]
                                        .length);
                if (this.fast9170) {
                    for (int gf : this.batchGroups[gi]) {
                        recordFaceMask9170(
                                renderContext, gf,
                                groupMask9173[gi]);
                    }
                }
            }
            if (renderContext.shadowCasterPass) {
                com.lumiyaviewer.lumiya.render.Perf9166
                        .noteShadowBatch9166(
                                this.batchGroups[gi]
                                        .length);
            }
            if (this.batchGroupMaterial9164[gi]) {
                com.lumiyaviewer.lumiya.render.Perf9164
                        .matGroups9164++;
                com.lumiyaviewer.lumiya.render.Perf9164
                        .matGroupFaces9164 +=
                        this.batchGroups[gi].length;
            }
        }
        if (this.isRiggedMesh) {
            com.lumiyaviewer.lumiya.render.Perf9173
                    .noteGroupedPrim9173();
        }
        for (int f = 0; f < n; f++) {
            if (grouped[f]) {
                continue;
            }
            mask |= DrawFaceFast20(renderContext,
                    this.volumeGeometry, f,
                    this.FaceColorsIDs[f * 2],
                    this.FaceTextures[f], this.FaceUVMatrices,
                    f * 16, 1,
                    this.faceMaterialDraws != null
                            ? this.faceMaterialDraws[f] : null,
                    Float.intBitsToFloat(
                            this.FaceColorsIDs[f * 2 + 1]),
                    f,
                    this.faceFullbright != null
                            && this.faceFullbright[f]);
        }
        return mask;
    }

    /* BUILD 9.125: stage a group head's state exactly
     * as DrawFaceFast20 stages that face. BUILD
     * 9.164: a material group stages its head record
     * in full (verified identical across the group)
     * and invalidates the classic cache, exactly as
     * a material face does per-face. */
    /* BUILD 9.169: returns 1 depth-only (9.167),
     * 2 masked-cheap (Perf9169), 0 exact/other. */
    private final int stageGroupStateFast20(
            RenderContext renderContext, int head,
            int color, float glow) {
        /* BUILD 9.167: depth-only batch group --
         * verified identical state, cutoff -1, so
         * the head's texture/colour/UV/material
         * staging is skipped exactly as a depth-only
         * face (Perf9167). */
        if (casterDepthOnly9167(renderContext, 1,
                color, this.FaceTextures[head],
                matDrawAt9164(head), glow)) {
            stageCasterDepthOnly9167(renderContext);
            this.cachedColorValid = false;
            this.cachedTexMatrixValid = false;
            this.cachedClassicAutoMask = -1;
            this.cachedMatValid9169 = false;
            return 1;
        }
        PrimProgram prog = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(prog);
        if (!this.cachedColorValid
                || this.cachedColor != color) {
            if (renderContext.stagedMaterialCache
                    .beginVColor(prog,
                            renderContext.frameCount,
                            (255 - (color & 255)) / 255.0f,
                            (255 - ((color >> 8) & 255)) / 255.0f,
                            (255 - ((color >> 16) & 255)) / 255.0f,
                            (255 - ((color >> 24) & 255)) / 255.0f)) {
                GLES20.glUniform4f(prog.vColor,
                        (255 - (color & 255)) / 255.0f,
                        (255 - ((color >> 8) & 255)) / 255.0f,
                        (255 - ((color >> 16) & 255)) / 255.0f,
                        (255 - ((color >> 24) & 255)) / 255.0f);
            }
            this.cachedColor = color;
            this.cachedColorValid = true;
        }
        DrawableFaceTexture tex = this.FaceTextures[head];
        renderContext.bindFaceTexture(tex);
        if (!this.cachedTexMatrixValid
                || !texMatrixEquals(this.FaceUVMatrices,
                        head * 16)) {
            stageMatrix(renderContext, prog.uTexMatrix,
                    StagedMaterialCache.M_TEX,
                    this.FaceUVMatrices, head * 16, true);
            System.arraycopy(this.FaceUVMatrices, head * 16,
                    this.cachedTexMatrix, 0, 16);
            this.cachedTexMatrixValid = true;
        }
        boolean fullbright = this.faceFullbright != null
                && this.faceFullbright[head];
        FaceMaterialDraw mat = matDrawAt9164(head);
        boolean autoMask = faceAuto9174(head, color,
                tex, mat, glow, 1, true);
        /* BUILD 9.169 (Perf9169): masked-cheap group
         * staging, then repeat-staging skip; OFF is
         * the exact 9.168 classic/apply staging. */
        float casterCutoff9169 =
                renderContext.shadowCasterPass
                ? (autoMask ? AlphaMaskPolicy.CUTOFF
                        : faceCutoff9174(head, color,
                                tex, mat, glow, 1))
                : -1.0f;
        boolean legacy9169 = legacyEmissive(mat,
                color, 1, false);
        if (com.lumiyaviewer.lumiya.render.Perf9169
                .maskedCaster9169(this.fastOpaque9169,
                        com.lumiyaviewer.lumiya.render
                                .Perf9166.enabled9166(),
                        renderContext.shadowCasterPass,
                        1, casterCutoff9169)) {
            stageCasterMasked9169(renderContext,
                    casterCutoff9169);
            this.cachedClassicAutoMask = -1;
            this.cachedMatValid9169 = false;
            com.lumiyaviewer.lumiya.render.Perf9169
                    .noteMaskedCheap9169();
            return 2;
        }
        if (com.lumiyaviewer.lumiya.render.Perf9169
                .repeatStagingSkip9169(
                        this.fastOpaque9169,
                        renderContext.shadowCasterPass,
                        !renderContext.shadowCasterPass
                                || com.lumiyaviewer.lumiya
                                        .render.Perf9166
                                        .enabled9166(),
                        1,
                        this.cachedMatValid9169
                                && mat == this.cachedMat9169,
                        autoMask == this.cachedMatAuto9169
                                && fullbright
                                        == this.cachedMatFullbright9169
                                && glow
                                        == this.cachedMatGlow9169
                                && legacy9169
                                        == this.cachedMatLegacy9169)) {
            com.lumiyaviewer.lumiya.render.Perf9169
                    .noteRepeatSkipped9169();
            return 0;
        }
        if (mat == null
                && this.cachedClassicAutoMask == (autoMask ? 1 : 0)
                && this.cachedClassicFullbright == fullbright
                && this.cachedClassicGlow == glow) {
            return 0;
        }
        applyFaceMaterial(renderContext, mat, false,
                autoMask, 1, legacy9169,
                fullbright, glow);
        this.cachedClassicAutoMask = mat == null
                ? (autoMask ? 1 : 0) : -1;
        this.cachedClassicFullbright = fullbright;
        this.cachedClassicGlow = glow;
        if (this.fastOpaque9169) {
            this.cachedMat9169 = mat;
            this.cachedMatValid9169 = true;
            this.cachedMatAuto9169 = autoMask;
            this.cachedMatFullbright9169 = fullbright;
            this.cachedMatGlow9169 = glow;
            this.cachedMatLegacy9169 = legacy9169;
        }
        return 0;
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
    /* BUILD 9.105: historical 6-arg seam (classification
     * board pins): no highlight/glow-source/shadow context. */
    private final int getFaceRenderMask(int i, DrawableFaceTexture drawableFaceTexture,
                                        FaceMaterialDraw matDraw, float glow,
                                        int passMask, boolean gl20) {
        return getFaceRenderMask(i, drawableFaceTexture, matDraw,
                glow, passMask, gl20, false, false, false);
    }

    private final int getFaceRenderMask(int i, DrawableFaceTexture drawableFaceTexture,
                                        FaceMaterialDraw matDraw, float glow,
                                        int passMask, boolean gl20,
                                        boolean highlight,
                                        boolean glowSource,
                                        boolean shadowCaster) {
        /* BUILD 9.174 census (dev only): count
         * classification calls per pass. */
        if (com.lumiyaviewer.lumiya.render.Perf9174
                .censusEnabled9174) {
            com.lumiyaviewer.lumiya.render.Perf9174
                    .noteCensusClassify9174(passMask);
        }
        if ((i & ViewCompat.MEASURED_STATE_MASK) == -16777216) {
            /* BUILD 9.105: tint alpha 0. Authored-hidden
             * faces (seat faces 0,2,3,4,5; HUD alpha cuts)
             * stay mask 0 and unfetched -- Firestorm parity.
             * Glow > 0 and selection outline are the parity
             * exceptions (AlphaMaskPolicy.tintAlphaZeroMask).
             * BUILD 9.110: a glTF/PBR record is the other
             * exception -- TE alpha 0 under PBR is the
             * authored hide-the-legacy-diffuse shape, and
             * Firestorm pools by alphaMode alone
             * (AlphaMaskPolicy.pbrTintAlphaZeroMask). This
             * also covers Materials OFF, where the raw TE
             * (tint 0) is retained but the PBR record is
             * kept for classification (9.34). */
            if (matDraw != null && matDraw.material.pbr) {
                return AlphaMaskPolicy.pbrTintAlphaZeroMask(
                        matDraw.material.alphaMode, glow,
                        passMask, gl20, glowSource, highlight,
                        shadowCaster);
            }
            return AlphaMaskPolicy.tintAlphaZeroMask(glow,
                    passMask, gl20, glowSource, highlight,
                    shadowCaster);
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
            /* BUILD 9.115: legacy BLEND with no alpha to
             * blend (tint 1 here, diffuse no-alpha or
             * alpha-opaque) is Firestorm POOL_MATERIALS,
             * not POOL_ALPHA -- opaque pass, depth-write
             * on (AlphaMaskPolicy.legacyBlendOpaque).
             * glTF BLEND stays blended unconditionally. */
            if (materialClass == 1
                    && AlphaMaskPolicy.legacyBlendOpaque(
                            matDraw.material.pbr,
                            matDraw.material.fromLegacy,
                            matDraw.material.alphaMode,
                            texAlpha,
                            drawableFaceTexture != null
                                    && drawableFaceTexture
                                            .isAlphaOpaque())) {
                return 1;
            }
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

    /* BUILD 9.131 GC: per-thread UV scratch (prim
     * builds run on update threads; a shared static
     * would race). Contents fully rewritten by
     * setIdentityM below before any read. */
    private static final ThreadLocal<float[]>
            UV_SCRATCH_9131 = new ThreadLocal<>();
    private final void initFaceUVMatrix(SLTextureEntryFace textureEntryFace, SLTextureEntryFace textureEntryFace2, float[] floats2, int i) {
        float[] floats;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            floats = UV_SCRATCH_9131.get();
            if (floats == null) {
                floats = new float[16];
                UV_SCRATCH_9131.set(floats);
                com.lumiyaviewer.lumiya.render.Perf9131
                        .gcScratchAlloc++;
            } else {
                com.lumiyaviewer.lumiya.render.Perf9131
                        .gcScratchReuse++;
            }
        } else {
            floats = new float[16];
        }
        Matrix.setIdentityM(floats, 0);
        Matrix.translateM(floats, 0, textureEntryFace2.getOffsetU(textureEntryFace) + 0.5f, textureEntryFace2.getOffsetV(textureEntryFace) + 0.5f, 0.0f);
        Matrix.scaleM(floats, 0, textureEntryFace2.getRepeatU(textureEntryFace), textureEntryFace2.getRepeatV(textureEntryFace), 1.0f);
        Matrix.rotateM(floats2, i, floats, 0, textureEntryFace2.getRotation(textureEntryFace) / 0.017453292f, 0.0f, 0.0f, -1.0f);
        Matrix.translateM(floats2, i, -0.5f, -0.5f, 0.0f);
    }

    private static void recordTexParams(
            SLTextureEntryFace def,
            SLTextureEntryFace face, float[] out, int off) {
        out[off] = face.getOffsetU(def);
        out[off + 1] = face.getOffsetV(def);
        out[off + 2] = face.getRepeatU(def);
        out[off + 3] = face.getRepeatV(def);
        out[off + 4] = face.getRotation(def);
    }

    /* BUILD 9.110: animated UV matrix for one face,
     * or null to draw the static TE matrix. Evaluated
     * once per prim draw by the caller (frame), built
     * per face here because TE fallback differs.
     * NaN offsetU marks a face with no TE record --
     * never override those (their static matrix is
     * the authored zero state). */
    private float[] animMatrixFor(
            TextureAnimState anim,
            TextureAnimState.Frame frame, int teFaceId,
            float[] texParams, int paramsOff) {
        if (anim == null || frame == null
                || frame.result == 0 || texParams == null
                || Float.isNaN(texParams[paramsOff])
                || !anim.appliesToFace(teFaceId,
                        this.FaceCount)) {
            return null;
        }
        TextureAnimState.buildUvMatrix(frame,
                texParams[paramsOff],
                texParams[paramsOff + 1],
                texParams[paramsOff + 2],
                texParams[paramsOff + 3],
                texParams[paramsOff + 4],
                this.animUvScratch, 0);
        return this.animUvScratch;
    }

    /* BUILD 9.139: per-thread reusable anim Frame.
     * Every caller reads the frame only inside the
     * prim draw that evaluated it (face loop /
     * animMatrixFor), never retains it, and no
     * nested prim draw intervenes -- so one scratch
     * per thread is exact. OFF = fresh Frame. */
    private static final ThreadLocal<TextureAnimState.Frame>
            ANIM_FRAME_9139 = new ThreadLocal<>();

    private static TextureAnimState.Frame evalAnim(
            TextureAnimState anim) {
        if (anim == null) {
            return null;
        }
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            TextureAnimState.Frame frame =
                    ANIM_FRAME_9139.get();
            if (frame == null) {
                frame = new TextureAnimState.Frame();
                ANIM_FRAME_9139.set(frame);
            } else {
                com.lumiyaviewer.lumiya.render.Perf9139
                        .animFrameReuse9139++;
            }
            return anim.evaluateInto(
                    System.nanoTime(), frame);
        }
        return anim.evaluate(System.nanoTime());
    }

    public final void ApplyJointTranslations(MeshJointTranslations meshJointTranslations) {
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        if (this.isRiggedMesh) {
            this.volumeGeometry.ApplyJointTranslations(meshJointTranslations);
        }
    }

    /* BUILD 9.109: Draw() depth-mask scope parity with
     * DrawFast20 (alpha desk: the ES1/HUD/highlight
     * path had no scope, so a non-rigged blended face
     * drawn through Draw() wrote depth and clashed
     * with later blended faces -- cabinets). Same
     * AlphaMaskPolicy rule: only pass 2 non-rigged
     * drops depth-write; rigged pass 2 (LaraX sheer,
     * LEQUAL) and passes 1/3 unchanged. GL20 only:
     * the ES1 arm inside DrawInner never sees a
     * GLES20 state call. */
    public final int Draw(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i) {
        return Draw(renderContext, z, primFlexibleInfo,
                i, null);
    }

    /* BUILD 9.110: anim-carrying form; every draw
     * path (world, rigged, CAV, non-rigged worn, HUD
     * pass 3, ES1) funnels through DrawableObject,
     * which passes the object's TextureAnimState. */
    public final int Draw(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i, TextureAnimState anim) {
        /* BUILD 9.110: the alpha-pool depth-write scope
         * now also covers ES1 (GLES10 depth mask), so
         * the new non-rigged worn pass 2 and world
         * blended pass 2 depth-test without writing on
         * the basic tier too. Rigged pass 2 and passes
         * 1/3 keep depth-write on every tier. */
        boolean depthOff = !AlphaMaskPolicy
                .alphaPoolDepthWrite(i, this.isRiggedMesh);
        if (depthOff) {
            if (renderContext.getHasGL20()) {
                GLES20.glDepthMask(false);
            } else {
                GLES10.glDepthMask(false);
            }
        }
        try {
            return DrawInner(renderContext, z,
                    primFlexibleInfo, i, anim);
        } finally {
            if (depthOff) {
                if (renderContext.getHasGL20()) {
                    GLES20.glDepthMask(true);
                } else {
                    GLES10.glDepthMask(true);
                }
            }
        }
    }

    private final int DrawInner(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i, TextureAnimState anim) {
        GLLoadableBuffer glLoadableBuffer;
        PrimProgram curPrimProgram;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.112: HUD pass 3 / highlight stage
         * unconditionally (9.29 fence); invalidate the
         * staged cache so their writes cannot poison it. */
        if (renderContext.getHasGL20() && (z || i == 3)) {
            renderContext.stagedMaterialCache.invalidate();
        }
        DrawableGeometry drawableGeometry = this.volumeGeometry;
        this.firstFace = true;
        if (renderContext.getHasGL20()) {
            float[] matrices = primFlexibleInfo != null ? primFlexibleInfo.getSectionMatrices() : null;
            if (this.isRiggedMesh && this.riggingFitsGL20) {
                curPrimProgram = renderContext.getRiggedMeshProgram();
            } else {
                curPrimProgram = matrices != null ? renderContext.getFlexiPrimProgram() : renderContext.getPrimProgram();
            }
            Intrinsics.checkNotNull(curPrimProgram);
            /* BUILD 9.131: cached bind/MVP/scale on
             * passes 1/2; pass 3 / highlight (z) and
             * toggle OFF submit exactly as 9.130
             * (always bind). */
            renderContext.applyPrimProgram9131(
                    curPrimProgram, i, z, true);
            renderContext.glObjWorldApplyMatrix(curPrimProgram.uObjWorldMatrix);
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
            float[] animM = animMatrixFor(anim,
                    evalAnim(anim), 0,
                    this.singleTexParams, 0);
            return DrawFace(renderContext, drawableGeometry, glLoadableBuffer, z, -1, i2, drawableFaceTexture, animM != null ? animM : fArr, 0, i, this.singleFaceMaterialDraw, this.singleFaceGlow, this.singleFaceFullbright);
        }
        int drawFace = 0;
        TextureAnimState.Frame animFrame = evalAnim(anim);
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
            float[] animM2 = animMatrixFor(anim,
                    animFrame, this.faceTeIds != null
                            ? this.faceTeIds[i3] : i3,
                    this.faceTexParams, i3 * 5);
            drawFace |= DrawFace(renderContext, drawableGeometry, glLoadableBuffer, z, i3, i5, drawableFaceTexture2, animM2 != null ? animM2 : fArr2, animM2 != null ? 0 : i3 * 16, i, this.faceMaterialDraws != null ? this.faceMaterialDraws[i3] : null, Float.intBitsToFloat(iArr[i3 * 2 + 1]), this.faceFullbright != null && this.faceFullbright[i3]);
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
    /* BUILD 9.161 far proxy: set by DrawableObject
     * for one Draw call when the user rule says
     * this prim is far; consumed in DrawFast20Inner
     * pass 1 only. Merged submission = whole index
     * buffer once with first-face state (real
     * geometry: exact depth/rotation/silhouette).
     * Eligible only when every face is provably
     * opaque classic (solidOpaqueFaces: no alpha,
     * no material record, no glow) and multi-face
     * (single-face already draws once). Anything
     * else fails open to the exact per-face path. */
    public boolean proxy9161;

    /* BUILD 9.179: static merged-batch face skip
     * (StaticCellMerge9179). Set by DrawableObject
     * for one scene pass-1 draw only, cleared
     * after; null = exact prior submission. */
    public boolean[] mergedSkip9179;

    private boolean mergedSkipped9179(int face) {
        boolean[] skip = this.mergedSkip9179;
        return skip != null && face >= 0
                && face < skip.length && skip[face];
    }

    public final int mergeFaceCount9179() {
        return this.isSingleFace ? 1
                : Math.max(0, this.FaceCount);
    }

    private int mergeColor9179(int face) {
        return this.isSingleFace ? this.singleFaceColor
                : this.FaceColorsIDs[face * 2];
    }

    private float mergeGlow9179(int face) {
        return this.isSingleFace ? this.singleFaceGlow
                : Float.intBitsToFloat(
                        this.FaceColorsIDs[face * 2 + 1]);
    }

    private boolean mergeFullbright9179(int face) {
        return this.isSingleFace
                ? this.singleFaceFullbright
                : this.faceFullbright != null
                        && this.faceFullbright[face];
    }

    private DrawableFaceTexture mergeTex9179(int face) {
        return this.isSingleFace
                ? this.singleFaceTexture
                : this.FaceTextures[face];
    }

    private float[] mergeUv9179(int face) {
        return this.isSingleFace
                ? this.singleFaceMatrix
                : this.FaceUVMatrices;
    }

    private int mergeUvOff9179(int face) {
        return this.isSingleFace ? 0 : face * 16;
    }

    /* BUILD 9.179: merged eligibility + state
     * hash for one face. Classic, glow-free,
     * textured, no live media, not placeholder
     * suppressed, mask exactly pass-1 only
     * (Perf9179.faceGate9179). keyOut[0] is the
     * grouping hash; exact equality is verified
     * separately (sameMergeState9179), so a hash
     * collision can only separate groups. */
    public final boolean mergeFaceKey9179(
            RenderContext rc, int face,
            long[] keyOut) {
        try {
            if (this.isRiggedMesh
                    || (!this.isSingleFace
                            && (this.FaceColorsIDs == null
                                    || this.FaceTextures == null
                                    || this.FaceUVMatrices == null))) {
                return false;
            }
            verdictSnapshot9174();
            int color = mergeColor9179(face);
            float glow = mergeGlow9179(face);
            DrawableFaceTexture tex = mergeTex9179(face);
            FaceMaterialDraw mat = this.isSingleFace
                    ? this.singleFaceMaterialDraw
                    : matDrawAt9164(face);
            int mask = faceMask9174(
                    this.isSingleFace ? -1 : face,
                    color, tex, mat, glow, 1, true,
                    false, false, false);
            if (!com.lumiyaviewer.lumiya.render
                    .Perf9179.faceGate9179(mask,
                            mat != null, glow == 0.0f,
                            tex == null,
                            tex != null
                                    && tex.liveMedia9175(),
                            tex != null
                                    && tex.suppressPlaceholderDraw())) {
                return false;
            }
            long h = censusKey9174(tex, color, glow,
                    mergeFullbright9179(face),
                    mergeUv9179(face),
                    mergeUvOff9179(face), mat);
            boolean auto = faceAuto9174(
                    this.isSingleFace ? -1 : face,
                    color, tex, mat, glow, 1, true);
            float cutoff = faceCutoff9174(
                    this.isSingleFace ? -1 : face,
                    color, tex, mat, glow, 1);
            h = (h ^ (auto ? 1 : 0)) * 1099511628211L;
            h = (h ^ Float.floatToIntBits(cutoff))
                    * 1099511628211L;
            keyOut[0] = h;
            keyOut[1] = tex.verdictEpoch9174();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public final long mergeTexEpoch9179(int face) {
        DrawableFaceTexture tex = mergeTex9179(face);
        return tex == null ? -1L
                : tex.verdictEpoch9174();
    }

    public final long mergeSettingsEpoch9179() {
        verdictSnapshot9174();
        return this.verdictSettings9174;
    }

    /* BUILD 9.179: exact merged-state equality
     * against a group representative: same
     * texture params and holder verdict, colour,
     * glow, fullbright, UV matrix, auto-mask and
     * cutoff. Both faces already passed
     * mergeFaceKey9179 this frame. */
    public final boolean sameMergeState9179(int face,
            DrawablePrim other, int otherFace) {
        try {
            DrawableFaceTexture tex = mergeTex9179(face);
            DrawableFaceTexture otex =
                    other.mergeTex9179(otherFace);
            if (tex == null || otex == null
                    || !tex.sameTextureAs(otex)
                    || !tex.sameVerdictAs9169(otex)
                    || mergeColor9179(face)
                            != other.mergeColor9179(
                                    otherFace)
                    || Float.floatToIntBits(
                            mergeGlow9179(face))
                            != Float.floatToIntBits(
                                    other.mergeGlow9179(
                                            otherFace))
                    || mergeFullbright9179(face)
                            != other.mergeFullbright9179(
                                    otherFace)) {
                return false;
            }
            float[] uv = mergeUv9179(face);
            float[] ouv = other.mergeUv9179(otherFace);
            int off = mergeUvOff9179(face);
            int ooff = other.mergeUvOff9179(otherFace);
            if (uv == null || ouv == null) {
                return uv == ouv;
            }
            for (int k = 0; k < 16; k++) {
                if (Float.floatToIntBits(uv[off + k])
                        != Float.floatToIntBits(
                                ouv[ooff + k])) {
                    return false;
                }
            }
            verdictSnapshot9174();
            other.verdictSnapshot9174();
            int color = mergeColor9179(face);
            float glow = mergeGlow9179(face);
            boolean auto = faceAuto9174(
                    this.isSingleFace ? -1 : face,
                    color, tex, null, glow, 1, true);
            boolean oauto = other.faceAuto9174(
                    other.isSingleFace ? -1 : otherFace,
                    color, otex, null, glow, 1, true);
            float cutoff = faceCutoff9174(
                    this.isSingleFace ? -1 : face,
                    color, tex, null, glow, 1);
            float ocutoff = other.faceCutoff9174(
                    other.isSingleFace ? -1 : otherFace,
                    color, otex, null, glow, 1);
            return auto == oauto
                    && Float.floatToIntBits(cutoff)
                            == Float.floatToIntBits(
                                    ocutoff);
        } catch (Throwable t) {
            return false;
        }
    }

    /* BUILD 9.179: stage the representative
     * face's exact classic state for a merged
     * batch (colour, diffuse bind, UV matrix,
     * classic material staging with auto-mask /
     * fullbright / glow). Caller staged the
     * opaque program + identity object matrix. */
    public final boolean stageMergedFace9179(
            RenderContext rc, int face) {
        try {
            verdictSnapshot9174();
            this.fastOpaque9169 =
                    com.lumiyaviewer.lumiya.render
                            .Perf9169.enabled9169();
            this.fast9170 =
                    com.lumiyaviewer.lumiya.render
                            .Perf9170.enabled9170();
            this.uniformCacheEnabled = true;
            this.cachedColorValid = false;
            this.cachedTexMatrixValid = false;
            this.cachedClassicAutoMask = -1;
            this.cachedMatValid9169 = false;
            this.classicOutcomeValid9170 = false;
            PrimProgram prog = rc.getCurPrimProgram();
            if (prog == null) {
                return false;
            }
            int color = mergeColor9179(face);
            float glow = mergeGlow9179(face);
            DrawableFaceTexture tex = mergeTex9179(face);
            if (rc.stagedMaterialCache.beginVColor(
                    prog, rc.frameCount,
                    (255 - (color & 255)) / 255.0f,
                    (255 - ((color >> 8) & 255))
                            / 255.0f,
                    (255 - ((color >> 16) & 255))
                            / 255.0f,
                    (255 - ((color >> 24) & 255))
                            / 255.0f)) {
                GLES20.glUniform4f(prog.vColor,
                        (255 - (color & 255)) / 255.0f,
                        (255 - ((color >> 8) & 255))
                                / 255.0f,
                        (255 - ((color >> 16) & 255))
                                / 255.0f,
                        (255 - ((color >> 24) & 255))
                                / 255.0f);
            }
            rc.bindFaceTexture(tex);
            float[] uv = mergeUv9179(face);
            if (uv != null) {
                stageMatrix(rc, prog.uTexMatrix,
                        StagedMaterialCache.M_TEX, uv,
                        mergeUvOff9179(face), true);
            }
            boolean auto = faceAuto9174(
                    this.isSingleFace ? -1 : face,
                    color, tex, null, glow, 1, true);
            applyFaceMaterial(rc, null, false, auto,
                    1, false,
                    mergeFullbright9179(face), glow);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /* BUILD 9.179: bake one face to world space
     * for a merged batch. Position =
     * worldMatrix * (v * scale); normal =
     * normalize(worldMatrix rotation *
     * (n / scale)) -- exactly prim.vsh under
     * identity object matrix / unit scale.
     * Returns vertices added, or -1 to fail the
     * group open. */
    public final int bakeMergedFace9179(int face,
            float[] wm, float sx, float sy, float sz,
            java.util.List<Float> verts,
            java.util.List<Float> tex,
            java.util.List<Integer> indices,
            int baseVertex) {
        try {
            DrawableGeometry g = this.volumeGeometry;
            int vs;
            int vc;
            int is;
            int ic;
            if (this.isSingleFace) {
                vs = 0;
                vc = g.getVertexCount();
                is = 0;
                ic = g.getIndexCount();
            } else {
                vs = g.faceVertexStart9179(face);
                vc = g.faceVertexCount9179(face);
                is = g.faceIndexStart9179(face);
                ic = g.faceIndexCount9179(face);
            }
            if (vc <= 0 || ic <= 0) {
                return -1;
            }
            for (int v = 0; v < vc; v++) {
                int src = (vs + v) * 6;
                float px = g.vertexFloat9179(src) * sx;
                float py = g.vertexFloat9179(src + 1)
                        * sy;
                float pz = g.vertexFloat9179(src + 2)
                        * sz;
                verts.add(wm[0] * px + wm[4] * py
                        + wm[8] * pz + wm[12]);
                verts.add(wm[1] * px + wm[5] * py
                        + wm[9] * pz + wm[13]);
                verts.add(wm[2] * px + wm[6] * py
                        + wm[10] * pz + wm[14]);
                float nx = g.vertexFloat9179(src + 3)
                        / Math.max(sx, 0.0001f);
                float ny = g.vertexFloat9179(src + 4)
                        / Math.max(sy, 0.0001f);
                float nz = g.vertexFloat9179(src + 5)
                        / Math.max(sz, 0.0001f);
                float ox = wm[0] * nx + wm[4] * ny
                        + wm[8] * nz;
                float oy = wm[1] * nx + wm[5] * ny
                        + wm[9] * nz;
                float oz = wm[2] * nx + wm[6] * ny
                        + wm[10] * nz;
                float len = (float) Math.sqrt(
                        ox * ox + oy * oy + oz * oz);
                if (len > 1.0E-7f) {
                    ox /= len;
                    oy /= len;
                    oz /= len;
                }
                verts.add(ox);
                verts.add(oy);
                verts.add(oz);
                int tsrc = (vs + v) * 2;
                tex.add(g.texFloat9179(tsrc));
                tex.add(g.texFloat9179(tsrc + 1));
            }
            for (int k = 0; k < ic; k++) {
                int idx = g.indexShort9179(is + k);
                int rebased = this.isSingleFace
                        || g.getFacesCombined()
                        ? idx - vs : idx;
                if (rebased < 0 || rebased >= vc) {
                    return -1;
                }
                indices.add(baseVertex + rebased);
            }
            return vc;
        } catch (Throwable t) {
            return -1;
        }
    }


    /* BUILD 9.167: no face needs cull disabled,
     * so a merged caster draw under the caster
     * pass's cull-on state writes exactly the
     * depth the per-face path wrote. */
    private final boolean noCullOffFace9167() {
        if (this.faceMaterialDraws == null) {
            return true;
        }
        for (FaceMaterialDraw d
                : this.faceMaterialDraws) {
            if (cullOffFace(d)) {
                return false;
            }
        }
        return true;
    }

    public final boolean proxyEligible9161() {
        try {
            return !this.isSingleFace
                    && !this.isRiggedMesh
                    && this.FaceCount > 1
                    && this.FaceColorsIDs != null
                    && this.FaceTextures != null
                    && this.FaceUVMatrices != null
                    && solidOpaqueFaces();
        } catch (Throwable t) {
            return false;
        }
    }

    public final int DrawFast20(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i) {
        return DrawFast20(renderContext, z,
                primFlexibleInfo, i, null);
    }

    public final int DrawFast20(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i, TextureAnimState anim) {
        boolean depthOff = !AlphaMaskPolicy.alphaPoolDepthWrite(i, this.isRiggedMesh);
        if (depthOff) {
            GLES20.glDepthMask(false);
        }
        try {
            return DrawFast20Inner(renderContext, z, primFlexibleInfo, i, anim);
        } finally {
            if (depthOff) {
                GLES20.glDepthMask(true);
            }
        }
    }

    private final int DrawFast20Inner(RenderContext renderContext, boolean z, PrimFlexibleInfo primFlexibleInfo, int i, TextureAnimState anim) {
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
        /* BUILD 9.131: cached bind/MVP/scale on
         * passes 1/2; pass 3 and toggle OFF submit
         * exactly as 9.130 (bind+MVP on program
         * change, scale always). */
        renderContext.applyPrimProgram9131(
                primProgram, i, false, false);
        renderContext.glObjWorldApplyMatrix(primProgram.uObjWorldMatrix);
        if (matrices != null) {
            FlexiPrimProgram flexiPrimProgram = renderContext.getFlexiPrimProgram();
            Intrinsics.checkNotNull(flexiPrimProgram);
            GLES20.glUniform1i(flexiPrimProgram.uNumSectionMatrices, matrices.length / 16);
            FlexiPrimProgram flexiPrimProgram2 = renderContext.getFlexiPrimProgram();
            Intrinsics.checkNotNull(flexiPrimProgram2);
            GLES20.glUniformMatrix4fv(flexiPrimProgram2.uSectionMatrices, matrices.length / 16, false, matrices, 0);
        }
        /* BUILD 9.112 (F5): passes 1/2 bind geometry
         * lazily on the first drawn face (an empty-pass
         * prim pays no bind); pass 3 binds here exactly
         * as before and invalidates the staged cache
         * (9.29 HUD fence). */
        if (i == 3) {
            renderContext.stagedMaterialCache.invalidate();
            drawableGeometry.GLBindBuffers20(renderContext);
            this.fastGeometryBound = true;
        } else {
            this.fastGeometryBound = false;
        }
        /* BUILD 9.44 (FPS audit #4): uniform cache + face-run
         * merge, passes 1/2 only. Pass 3 (HUD attachments,
         * the 9.29 wheel fence) submits exactly as before:
         * no cache, no merge. */
        this.uniformCacheEnabled = i == 1 || i == 2;
        this.cachedColorValid = false;
        this.cachedTexMatrixValid = false;
        this.cachedClassicAutoMask = -1;
        /* BUILD 9.169: read once per prim draw (live
         * toggle; Perf9169). */
        this.fastOpaque9169 = com.lumiyaviewer.lumiya
                .render.Perf9169.enabled9169();
        this.cachedMatValid9169 = false;
        /* BUILD 9.170: read once per prim draw (live
         * toggle; Perf9170). */
        this.fast9170 = com.lumiyaviewer.lumiya
                .render.Perf9170.enabled9170();
        this.classicOutcomeValid9170 = false;
        /* BUILD 9.174: verdict-cache snapshot +
         * dev census (scene pass 1 only). */
        verdictSnapshot9174();
        if (i == 1 && !renderContext.shadowCasterPass
                && !renderContext.glowSourcePass
                && com.lumiyaviewer.lumiya.render
                        .Perf9174.censusEnabled9174) {
            censusProbe9174(matrices == null
                    && (anim == null || !anim.isOn()));
        }
        if (this.isSingleFace) {
            /* BUILD 9.179: merged-batch skip; the
             * face was submitted in a static merged
             * batch, mask 1 exactly as drawn. */
            if (i == 1 && mergedSkipped9179(0)) {
                return 1;
            }
            int i2 = this.singleFaceColor;
            DrawableFaceTexture drawableFaceTexture = this.singleFaceTexture;
            float[] fArr = this.singleFaceMatrix;
            Intrinsics.checkNotNull(fArr);
            float[] animM = animMatrixFor(anim,
                    evalAnim(anim), 0,
                    this.singleTexParams, 0);
            return DrawFaceFast20(renderContext, drawableGeometry, -1, i2, drawableFaceTexture, animM != null ? animM : fArr, 0, i, this.singleFaceMaterialDraw, this.singleFaceGlow, -1, this.singleFaceFullbright);
        }
        /* BUILD 9.167 whole-prim merged caster:
         * provably solid multi-face prim, no
         * double-sided face, submits its whole
         * index buffer once with depth-only state
         * (Perf9167) instead of batch verification
         * + per-group draws. Every face classified
         * pass-1 / cutoff -1 in 9.166, so depth is
         * identical; anything unproven falls
         * through to the exact 9.166 path below. */
        if (renderContext.shadowCasterPass && i == 1
                && matrices == null
                && (anim == null || !anim.isOn())
                && !this.isSingleFace
                && !this.isRiggedMesh
                && this.FaceCount > 1
                && com.lumiyaviewer.lumiya.render
                        .Perf9166.enabled9166()
                && solidOpaqueFaces()
                && noCullOffFace9167()
                && com.lumiyaviewer.lumiya.render
                        .Perf9167.mergedCaster9167(
                                true, true, i, false,
                                false, false, true,
                                true, true)) {
            stageCasterDepthOnly9167(renderContext);
            this.cachedColorValid = false;
            this.cachedTexMatrixValid = false;
            this.cachedClassicAutoMask = -1;
            if (!this.fastGeometryBound) {
                drawableGeometry
                        .GLBindBuffers20(renderContext);
                this.fastGeometryBound = true;
            }
            drawableGeometry.GLDrawAll20(renderContext);
            DrawBatching.noteDraw(this.FaceCount);
            com.lumiyaviewer.lumiya.render.Perf9167
                    .noteMerged9167(this.FaceCount);
            return 1;
        }
        /* BUILD 9.161 far proxy merged submission:
         * pass 1, classic opaque multi-face only;
         * one draw for the whole geometry. */
        if (this.mergedSkip9179 == null
                && this.proxy9161 && i == 1
                && matrices == null
                && (anim == null || !anim.isOn())
                && proxyEligible9161()) {
            com.lumiyaviewer.lumiya.render.Perf9161
                    .proxied9161++;
            return DrawFaceFast20(renderContext,
                    drawableGeometry, -1,
                    this.FaceColorsIDs[0],
                    this.FaceTextures[0],
                    this.FaceUVMatrices, 0, i, null,
                    Float.intBitsToFloat(
                            this.FaceColorsIDs[1]),
                    -1,
                    this.faceFullbright != null
                            && this.faceFullbright[0]);
        }
        /* BUILD 9.173: grouped rigged draw, GL20
         * tier (Perf9173). Same batch plan and
         * per-group verification as 9.125 scene
         * batching; GLDrawGrouped20 binds the
         * joint/weight influences at offset 0.
         * Scene pass 1 only -- pass 2 alpha order /
         * LEQUAL, shadow, glow and pass 3/HUD keep
         * exact per-face submission. -1 (no verified
         * group) falls back to the exact loop below;
         * nothing was submitted. */
        if (this.mergedSkip9179 == null
                && matrices == null
                && this.riggingFitsGL20
                && !renderContext.getHasGL30()
                && drawableGeometry
                        .hasInfluenceBuffers9173()
                && com.lumiyaviewer.lumiya.render
                        .Perf9173.groupedRigged9173(
                                com.lumiyaviewer.lumiya
                                        .render.Perf9173
                                        .enabled9173(),
                                i, this.isRiggedMesh,
                                this.isSingleFace,
                                this.FaceCount,
                                anim != null
                                        && anim.isOn(),
                                renderContext
                                        .glowSourcePass,
                                renderContext
                                        .shadowCasterPass,
                                false,
                                drawableGeometry
                                        .getVertexCount())) {
            int grouped9173 =
                    drawBatchedFast20(renderContext);
            if (grouped9173 >= 0) {
                return grouped9173;
            }
        }
        /* BUILD 9.125 draw-call batching (see
         * DrawBatching): pass 1 classic-face groups as
         * one draw each; -1 falls back to the exact
         * per-face loop below. */
        if (this.mergedSkip9179 == null
                && DrawBatching.eligible9164(
                GlobalOptions.INSTANCE.getInstance()
                        .drawBatchingEnabled,
                i, this.isRiggedMesh, matrices != null,
                anim != null && anim.isOn(),
                renderContext.glowSourcePass,
                /* BUILD 9.166: batching admitted in
                 * the shadow caster pass when shadow
                 * culling is on (Perf9166); OFF keeps
                 * the exact 9.165 per-face caster. */
                com.lumiyaviewer.lumiya.render.Perf9166
                        .batchShadowFlag9166(
                                renderContext
                                        .shadowCasterPass,
                                com.lumiyaviewer.lumiya
                                        .render.Perf9166
                                        .enabled9166()),
                this.isSingleFace, this.FaceCount,
                drawableGeometry.getVertexCount(),
                com.lumiyaviewer.lumiya.render.Perf9164
                        .indexType9164(
                                drawableGeometry
                                        .getVertexCount(),
                                renderContext.getHasGL30(),
                                com.lumiyaviewer.lumiya
                                        .render.Perf9164
                                        .enabled9164()) == 5125)) {
            int batched = drawBatchedFast20(renderContext);
            if (batched >= 0) {
                return batched;
            }
        }
        int drawFaceFast = 0;
        TextureAnimState.Frame animFrameFast =
                evalAnim(anim);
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
            /* BUILD 9.170 (Perf9170): face-loop skips
             * before run-merge/classification. Pass-3
             * glow discards in the blended program;
             * non-glow faces add zero to the glow
             * source; rigged pass 2 reuses the pass-1
             * mask recorded this frame (OR-ed back so
             * the return mask is exact). A run never
             * mixes glow values (sameStaticFaceState
             * keys glow bits), so skipping heads is
             * exact. */
            float faceGlow9170 = Float.intBitsToFloat(
                    iArr[i3 * 2 + 1]);
            /* BUILD 9.179: merged-batch skip; OR
             * mask 1 exactly as the submitted face
             * would return. */
            if (i == 1 && mergedSkipped9179(i3)) {
                drawFaceFast |= 1;
                i3++;
                continue;
            }
            if (com.lumiyaviewer.lumiya.render.Perf9170
                    .glowDiscardSkip9170(this.fast9170,
                            renderContext
                                    .glowSourcePass,
                            i)) {
                com.lumiyaviewer.lumiya.render.Perf9170
                        .noteGlowPass3FaceSkipped9170();
                i3++;
                continue;
            }
            if (com.lumiyaviewer.lumiya.render.Perf9170
                    .glowFaceSkip9170(this.fast9170,
                            renderContext
                                    .glowSourcePass,
                            faceGlow9170)) {
                com.lumiyaviewer.lumiya.render.Perf9170
                        .noteGlowNonGlowSkipped9170();
                i3++;
                continue;
            }
            int recorded9170 = this.fast9170
                    && this.isRiggedMesh && i == 2
                    && !renderContext.glowSourcePass
                    && !renderContext.shadowCasterPass
                    ? recordedMask9170(renderContext, i3)
                    : -1;
            if (com.lumiyaviewer.lumiya.render.Perf9170
                    .pass2MaskReuse9170(this.fast9170, i,
                            renderContext
                                    .glowSourcePass,
                            renderContext
                                    .shadowCasterPass,
                            recorded9170)) {
                drawFaceFast |= recorded9170;
                com.lumiyaviewer.lumiya.render.Perf9170
                        .notePass2MaskReused9170();
                i3++;
                continue;
            }
            /* Extend a run of consecutive faces with identical
             * submission state over contiguous indices
             * (facesCombined prim/sculpt geometry only; mesh
             * and rigged geometry never merge). The run head
             * stages state once and submits one draw; the
             * returned mask is the head's, which every run
             * face shares by construction. */
            int lastFace = i3;
            /* BUILD 9.110: no face-run merge under a
             * texture animation -- the override matrix
             * is per-face (TE fallback / face scope)
             * and the run head's matrix must not stage
             * for the whole run. */
            if (this.uniformCacheEnabled
                    && (anim == null || !anim.isOn())) {
                while (lastFace + 1 < i4
                        && !mergedSkipped9179(lastFace + 1)
                        && drawableGeometry.canMergeFaceRange(i3, lastFace + 1)
                        && sameFaceSubmissionState(i3, lastFace + 1, i)) {
                    lastFace++;
                }
            }
            float[] animM2 = animMatrixFor(anim,
                    animFrameFast, this.faceTeIds != null
                            ? this.faceTeIds[i3] : i3,
                    this.faceTexParams, i3 * 5);
            drawFaceFast |= DrawFaceFast20(renderContext, drawableGeometry, i3, i5, drawableFaceTexture2, animM2 != null ? animM2 : fArr2, animM2 != null ? 0 : i3 * 16, i, this.faceMaterialDraws != null ? this.faceMaterialDraws[i3] : null, Float.intBitsToFloat(iArr[i3 * 2 + 1]), lastFace, this.faceFullbright != null && this.faceFullbright[i3]);
            i3 = lastFace + 1;
        }
        return drawFaceFast;
    }


    /* BUILD 9.173: grouped rigged pass-1 submission
     * (GL30; Perf9173). Returns the OR of every
     * face's render mask (the value the per-face
     * loop returns, so pass-2 scheduling is
     * identical), or -1 to fall back to the exact
     * per-face loop with nothing submitted.
     * Verification is decided BEFORE any GL
     * submission, per group: every grouped face
     * must classify into pass 1 with the head's
     * mask, no placeholder suppression, no live
     * media, material maps loaded-agreeing;
     * material groups follow the 9.164 wide toggle
     * exactly as scene batching. Verified groups
     * stage the head's state once (full
     * applyFaceMaterial staging -- the same GL
     * state the per-face loop stages, without its
     * repeat-skip caches) and draw once over the
     * combined VAO slot. Ungrouped faces stage and
     * draw per-face in full. Pass 1 is
     * depth-tested opaque/masked, so intra-prim
     * submission order is state-safe (the 9.125
     * argument); pass 2 never enters here.
     *
     * BUILD 9.189 (Perf9189): a group that fails
     * whole-group verification no longer falls
     * back whole. Its faces partition by verdict
     * key (mask, auto-mask, diffuse loaded,
     * material-map loaded pattern; suppressed /
     * live-media / non-pass-1 faces key -1 and
     * stay per-face); each agreeing subset of
     * >= 2 submits as one grouped draw over a
     * cached auxiliary index buffer, only the
     * remainder submits per-face. One async
     * texture verdict no longer un-batches the
     * whole group (scan 54: 172 fallback groups
     * vs 163 grouped draws per frame). */
    private final int drawGroupedRigged30(
            RenderContext renderContext) {
        if (!this.batchPlanBuilt) {
            buildBatchPlan();
        }
        if (this.batchGroups == null
                || this.batchGroups.length == 0
                || this.FaceColorsIDs == null
                || this.FaceTextures == null
                || this.FaceUVMatrices == null) {
            return -1;
        }
        boolean wide9164 = com.lumiyaviewer.lumiya
                .render.Perf9164.enabled9164();
        boolean verify9169 = com.lumiyaviewer.lumiya
                .render.Perf9169.enabled9169();
        int n = this.FaceCount;
        /* BUILD 9.189: unconditional scratch (see
         * groupGoodScratch9189); identical values,
         * no per-prim-draw allocation. */
        boolean[] grouped = groupedScratch9140(n);
        boolean[] groupGood = boolScratch9189(
                groupGoodScratch9189,
                this.batchGroups.length);
        int[] groupMask = intScratch9189(
                groupMaskScratch9189,
                this.batchGroups.length);
        int[] subsetKeys = intScratch9189(
                subsetKeyScratch9189, n);
        int[] subsetFaces = intScratch9189(
                subsetFaceScratch9189, n);
        int[] subsetHeads = intScratch9189(
                subsetHeadScratch9189, n);
        int[] subsetMasks = intScratch9189(
                subsetMaskScratch9189, n);
        int[] subsetOffs = intScratch9189(
                subsetOffScratch9189, n);
        int[] subsetLens = intScratch9189(
                subsetLenScratch9189, n);
        int[] subsetCnts = intScratch9189(
                subsetCntScratch9189, n);
        GLLoadableBuffer[] subsetBufs =
                bufScratch9189(n);
        int subsets = 0;
        int subsetFaceTotal = 0;
        int goodGroups = 0;
        int mask = 0;
        int[] countOut9189 = new int[1];
        for (int gi = 0; gi < this.batchGroups.length;
                gi++) {
            int[] g = this.batchGroups[gi];
            /* BUILD 9.174: batch-verification cache,
             * grouped-rigged path flag 8. BUILD
             * 9.189: a cached-good hit submits as
             * before; a cached-bad hit falls through
             * to verification so subsets can still
             * submit (the cache stores no per-face
             * verdicts to partition by). */
            int flags9174 = 8 | (wide9164 ? 1 : 0);
            if (groupVerifyHit9174(gi, g, flags9174)
                    && this.groupGood9174[gi]) {
                mask |= this.groupOrMask9174[gi];
                groupGood[gi] = true;
                groupMask[gi] =
                        this.groupHeadMask9174[gi];
                goodGroups++;
                for (int f : g) {
                    grouped[f] = true;
                }
                continue;
            }
            int groupOr9174 = 0;
            int head = g[0];
            int headColor = this.FaceColorsIDs[head * 2];
            float headGlow = Float.intBitsToFloat(
                    this.FaceColorsIDs[head * 2 + 1]);
            DrawableFaceTexture headTex =
                    this.FaceTextures[head];
            FaceMaterialDraw headMat =
                    matDrawAt9164(head);
            int headMask = faceMask9174(head, headColor,
                    headTex, headMat, headGlow, 1, true,
                    false, false, false);
            boolean allPass1 = (headMask & 1) != 0;
            boolean masksAgree = true;
            boolean anySuppressed = headTex != null
                    && headTex.suppressPlaceholderDraw();
            boolean anyLiveMedia = headTex != null
                    && headTex.isLiveMediaFace();
            boolean mapsAgree = true;
            /* Per-face masks for the 9.189 subset
             * partition, indexed by face. */
            subsetKeys[head] = headMask;
            for (int f : g) {
                if (f == head) {
                    mask |= headMask;
                    groupOr9174 |= headMask;
                    continue;
                }
                int color = this.FaceColorsIDs[f * 2];
                float glow = Float.intBitsToFloat(
                        this.FaceColorsIDs[f * 2 + 1]);
                DrawableFaceTexture tex =
                        this.FaceTextures[f];
                /* 9.169 verdict reuse: grouped faces
                 * share static state by plan
                 * construction; equal holder verdicts
                 * make the head's classification this
                 * face's. */
                boolean reuse = verify9169
                        && ((headTex == null
                                && tex == null)
                            || (headTex != null
                                && headTex
                                    .sameVerdictAs9169(
                                            tex)));
                int faceMask = reuse ? headMask
                        : faceMask9174(f, color, tex,
                                matDrawAt9164(f), glow,
                                1, true, false, false,
                                false);
                subsetKeys[f] = faceMask;
                mask |= faceMask;
                groupOr9174 |= faceMask;
                if ((faceMask & 1) == 0) {
                    allPass1 = false;
                }
                if (faceMask != headMask) {
                    masksAgree = false;
                }
                if (tex != null
                        && tex.suppressPlaceholderDraw()) {
                    anySuppressed = true;
                }
                if (tex != null
                        && tex.isLiveMediaFace()) {
                    anyLiveMedia = true;
                }
                if (!mapLoadedAgree9164(head, f)) {
                    mapsAgree = false;
                }
            }
            if (com.lumiyaviewer.lumiya.render.Perf9173
                    .groupSubmits9173(
                            this.batchGroupMaterial9164[gi],
                            wide9164, allPass1, masksAgree,
                            anySuppressed, anyLiveMedia,
                            mapsAgree)) {
                groupGood[gi] = true;
                groupMask[gi] = headMask;
                goodGroups++;
                for (int f : g) {
                    grouped[f] = true;
                }
                groupVerifyStore9174(gi, g, flags9174,
                        true, groupOr9174, headMask);
                continue;
            }
            groupVerifyStore9174(gi, g, flags9174,
                    false, groupOr9174, headMask);
            com.lumiyaviewer.lumiya.render.Perf9173
                    .noteFallbackGroup9173();
            DrawBatching.noteFallback();
            /* BUILD 9.189 subset partition: convert
             * per-face masks to verdict keys, then
             * collect agreeing subsets. Material
             * subsets follow the wide toggle exactly
             * as whole groups. */
            int remainder = g.length;
            if (com.lumiyaviewer.lumiya.render
                    .Perf9189.subsetSubmits9189(2,
                            this.batchGroupMaterial9164[gi],
                            wide9164)) {
                for (int f : g) {
                    DrawableFaceTexture tex =
                            this.FaceTextures[f];
                    FaceMaterialDraw mat =
                            matDrawAt9164(f);
                    int color =
                            this.FaceColorsIDs[f * 2];
                    float glow = Float.intBitsToFloat(
                            this.FaceColorsIDs
                                    [f * 2 + 1]);
                    subsetKeys[f] =
                            com.lumiyaviewer.lumiya
                                    .render.Perf9189
                                    .subsetKey9189(
                                            subsetKeys[f],
                                            tex != null
                                                    && tex.suppressPlaceholderDraw(),
                                            tex != null
                                                    && tex.isLiveMediaFace(),
                                            faceAuto9174(f,
                                                    color,
                                                    tex, mat,
                                                    glow, 1,
                                                    true),
                                            tex != null
                                                    && tex.isLoaded(),
                                            com.lumiyaviewer
                                                    .lumiya
                                                    .render
                                                    .Perf9189
                                                    .mapsPattern9189(
                                                            mat != null,
                                                            mat != null
                                                                    && mat.mapUnit1 != null
                                                                    && mat.mapUnit1.isLoaded(),
                                                            mat != null
                                                                    && mat.normalMap != null
                                                                    && mat.normalMap.isLoaded(),
                                                            mat != null
                                                                    && mat.emissiveMap != null
                                                                    && mat.emissiveMap.isLoaded()));
                }
                for (int i = 0; i < g.length; i++) {
                    int key = subsetKeys[g[i]];
                    if (key < 0 || grouped[g[i]]) {
                        continue;
                    }
                    int cnt = 0;
                    for (int j = i; j < g.length;
                            j++) {
                        if (subsetKeys[g[j]] == key
                                && !grouped[g[j]]) {
                            subsetFaces[subsetFaceTotal
                                    + cnt] = g[j];
                            cnt++;
                        }
                    }
                    if (cnt < 2) {
                        continue;
                    }
                    GLLoadableBuffer buf =
                            subsetBuffer9189(gi,
                                    subsetFaces,
                                    subsetFaceTotal, cnt,
                                    countOut9189);
                    if (buf == null) {
                        continue;
                    }
                    subsetHeads[subsets] =
                            subsetFaces[subsetFaceTotal];
                    subsetMasks[subsets] =
                            key >> 6;
                    subsetOffs[subsets] =
                            subsetFaceTotal;
                    subsetLens[subsets] = cnt;
                    subsetCnts[subsets] =
                            countOut9189[0];
                    subsetBufs[subsets] = buf;
                    subsets++;
                    subsetFaceTotal += cnt;
                    remainder -= cnt;
                    for (int j = 0; j < cnt; j++) {
                        grouped[subsetFaces[
                                subsetOffs[subsets - 1]
                                        + j]] = true;
                    }
                    com.lumiyaviewer.lumiya.render
                            .Perf9189
                            .noteSubset9189(cnt);
                }
            }
            com.lumiyaviewer.lumiya.render.Perf9189
                    .noteFallbackReason9189(
                            this.batchGroupMaterial9164[gi]
                                    && !wide9164,
                            allPass1, masksAgree,
                            anySuppressed, anyLiveMedia,
                            mapsAgree, remainder);
        }
        if (goodGroups == 0 && subsets == 0) {
            return -1;
        }
        com.lumiyaviewer.lumiya.render.Perf9173
                .noteGroupedPrim9173();
        DrawableGeometry geometry = this.volumeGeometry;
        geometry.GLBindBuffersRigged30(renderContext);
        PrimProgram prog = renderContext.getCurPrimProgram();
        Intrinsics.checkNotNull(prog);
        for (int gi = 0; gi < this.batchGroups.length;
                gi++) {
            if (!groupGood[gi]) {
                continue;
            }
            int head = this.batchGroups[gi][0];
            stageRiggedFaceState9173(renderContext,
                    prog, head);
            boolean cullOff = cullOffFace(
                    matDrawAt9164(head));
            boolean cullWasOn = cullOff
                    && renderContext.cullWasOn9190(false);
            if (cullWasOn) {
                GLES20.glDisable(2884);
                renderContext.noteCullSet9190(false);
            }
            try {
                geometry.GLDrawGroupedRigged30(
                        renderContext,
                        this.batchBuffers[gi],
                        this.batchIndexCounts[gi],
                        this.batchIndexType9164);
            } finally {
                if (cullWasOn) {
                    GLES20.glEnable(2884);
                    renderContext.noteCullSet9190(true);
                }
            }
            DrawBatching.noteGroup(
                    this.batchGroups[gi].length);
            com.lumiyaviewer.lumiya.render.Perf9173
                    .noteGroup9173(
                            this.batchGroups[gi].length);
            if (this.fast9170) {
                for (int gf : this.batchGroups[gi]) {
                    recordFaceMask9170(renderContext,
                            gf, groupMask[gi]);
                }
            }
        }
        /* BUILD 9.189: subset draws, head state
         * staged once per subset exactly as a
         * verified group. */
        for (int si = 0; si < subsets; si++) {
            int head = subsetHeads[si];
            stageRiggedFaceState9173(renderContext,
                    prog, head);
            boolean cullOff = cullOffFace(
                    matDrawAt9164(head));
            boolean cullWasOn = cullOff
                    && renderContext.cullWasOn9190(false);
            if (cullWasOn) {
                GLES20.glDisable(2884);
                renderContext.noteCullSet9190(false);
            }
            try {
                geometry.GLDrawGroupedRigged30(
                        renderContext, subsetBufs[si],
                        subsetCnts[si],
                        this.batchIndexType9164);
            } finally {
                if (cullWasOn) {
                    GLES20.glEnable(2884);
                    renderContext.noteCullSet9190(true);
                }
            }
            DrawBatching.noteGroup(subsetLens[si]);
            com.lumiyaviewer.lumiya.render.Perf9173
                    .noteGroup9173(subsetLens[si]);
            if (this.fast9170) {
                for (int j = 0; j < subsetLens[si];
                        j++) {
                    recordFaceMask9170(renderContext,
                            subsetFaces[subsetOffs[si]
                                    + j],
                            subsetMasks[si]);
                }
            }
        }
        for (int f = 0; f < n; f++) {
            if (grouped[f]) {
                continue;
            }
            int color = this.FaceColorsIDs[f * 2];
            float glow = Float.intBitsToFloat(
                    this.FaceColorsIDs[f * 2 + 1]);
            DrawableFaceTexture tex = this.FaceTextures[f];
            int faceMask = faceMask9174(f, color, tex,
                    matDrawAt9164(f), glow, 1, true,
                    false, false, false);
            mask |= faceMask;
            if (this.fast9170) {
                recordFaceMask9170(renderContext, f,
                        faceMask);
            }
            if ((faceMask & 1) == 0) {
                continue;
            }
            if (stageRiggedFaceState9173(
                    renderContext, prog, f)) {
                continue;
            }
            boolean cullOff = cullOffFace(
                    matDrawAt9164(f));
            boolean cullWasOn = cullOff
                    && renderContext.cullWasOn9190(false);
            if (cullWasOn) {
                GLES20.glDisable(2884);
                renderContext.noteCullSet9190(false);
            }
            try {
                geometry.GLDrawRiggedFace30(
                        renderContext, f);
            } finally {
                if (cullWasOn) {
                    GLES20.glEnable(2884);
                    renderContext.noteCullSet9190(true);
                }
            }
        }
        return mask;
    }

    /* BUILD 9.173: stage one rigged face's full
     * pass-1 state exactly as the DrawRigged30
     * per-face loop stages it (vColor through the
     * staged cache, diffuse bind, UV matrix,
     * applyFaceMaterial in full). The loop's
     * 9.168/9.170 repeat-skip caches only ever skip
     * restaging identical values, so full staging
     * lands the identical GL state. */
    private final boolean stageRiggedFaceState9173(
            RenderContext renderContext,
            PrimProgram prog, int face) {
        return stageRiggedFaceState9192(renderContext,
                prog, face, true);
    }

    /* BUILD 9.192 alpha fix: useAutoMask=true is
     * the 9.173 grouped-rigged staging (unchanged,
     * OFF path identical). The compiled outfit path
     * passes false: the exact DrawRigged30 loop
     * stages autoMask=false (classification cutoff
     * alone), and staging the 0.33 auto-mask cutoff
     * for sheer/lace faces discarded their texels
     * in blotches (Perf9192). */
    private final boolean stageRiggedFaceState9192(
            RenderContext renderContext,
            PrimProgram prog, int face,
            boolean useAutoMask) {
        int color = this.FaceColorsIDs[face * 2];
        float glow = Float.intBitsToFloat(
                this.FaceColorsIDs[face * 2 + 1]);
        if (renderContext.stagedMaterialCache
                .beginVColor(prog,
                        renderContext.frameCount,
                        (255 - (color & 255)) / 255.0f,
                        (255 - ((color >> 8) & 255))
                                / 255.0f,
                        (255 - ((color >> 16) & 255))
                                / 255.0f,
                        (255 - ((color >> 24) & 255))
                                / 255.0f)) {
            GLES20.glUniform4f(prog.vColor,
                    (255 - (color & 255)) / 255.0f,
                    (255 - ((color >> 8) & 255)) / 255.0f,
                    (255 - ((color >> 16) & 255))
                            / 255.0f,
                    (255 - ((color >> 24) & 255))
                            / 255.0f);
        }
        DrawableFaceTexture tex = this.FaceTextures[face];
        renderContext.bindFaceTexture(tex);
        /* Placeholder suppression in the loop's
         * exact position: after the diffuse bind,
         * before UV/material staging (9.36 LaraX
         * sheer must never draw as a solid shell).
         * Group heads are verified unsuppressed. */
        if (tex != null
                && tex.suppressPlaceholderDraw()) {
            return true;
        }
        stageMatrix(renderContext, prog.uTexMatrix,
                StagedMaterialCache.M_TEX,
                this.FaceUVMatrices, face * 16, true);
        FaceMaterialDraw mat = matDrawAt9164(face);
        boolean fullbright = this.faceFullbright != null
                && this.faceFullbright[face];
        applyFaceMaterial(renderContext, mat, false,
                useAutoMask && faceAuto9174(face, color,
                        tex, mat, glow, 1, true),
                1, legacyEmissive(mat, color, 1, false),
                fullbright, glow);
        return false;
    }

    /* BUILD 9.191 outfit compilation accessors
     * (Perf9191 / OutfitCompile9191). Face state is
     * constructor state, so these read exactly what
     * the per-prim draw stages; classification and
     * staging reuse the grouped-rigged helpers so a
     * compiled group can never stage different state
     * than the exact path would. Rigged mesh prims
     * are never single-face form (that form requires
     * facesCombined prim/sculpt geometry); the
     * outfit compiler excludes single-face prims
     * regardless, and these accessors fail closed
     * for them. */
    public final boolean outfitEligiblePrim9191() {
        return this.isRiggedMesh && !this.isSingleFace
                && this.FaceCount > 0
                && this.FaceColorsIDs != null
                && this.FaceTextures != null
                && this.FaceUVMatrices != null
                && this.volumeGeometry != null;
    }

    public final int outfitFaceCount9191() {
        return this.FaceCount;
    }

    public final DrawableGeometry outfitGeometry9191() {
        return this.volumeGeometry;
    }

    public final boolean outfitFaceMaterial9191(
            int face) {
        return matDrawAt9164(face) != null;
    }

    public final DrawableFaceTexture outfitFaceTex9191(
            int face) {
        return this.FaceTextures == null ? null
                : this.FaceTextures[face];
    }

    /* Cross-prim twin of sameStaticFaceState: every
     * piece of static per-face submission state
     * identical between this prim's face a and the
     * other prim's face b (colour, glow, fullbright,
     * diffuse texture params, UV matrix, identical
     * material record and map holders). Per-frame
     * verdicts are verified separately, exactly as
     * the batch plan does. */
    public final boolean outfitSameStatic9191(
            DrawablePrim other, int a, int b) {
        if (other == null
                || this.FaceColorsIDs == null
                || other.FaceColorsIDs == null
                || this.FaceTextures == null
                || other.FaceTextures == null
                || this.FaceUVMatrices == null
                || other.FaceUVMatrices == null) {
            return false;
        }
        FaceMaterialDraw matA = matDrawAt9164(a);
        FaceMaterialDraw matB = other.matDrawAt9164(b);
        if ((matA == null) != (matB == null)) {
            return false;
        }
        if (matA != null && (!com.lumiyaviewer.lumiya
                        .render.Perf9164.sameMaterial9164(
                                matA.material, matB.material)
                || !sameMapHolder9164(matA.mapUnit1,
                        matB.mapUnit1)
                || !sameMapHolder9164(matA.normalMap,
                        matB.normalMap)
                || !sameMapHolder9164(matA.emissiveMap,
                        matB.emissiveMap))) {
            return false;
        }
        if (this.FaceColorsIDs[a * 2]
                        != other.FaceColorsIDs[b * 2]
                || this.FaceColorsIDs[a * 2 + 1]
                        != other.FaceColorsIDs[b * 2 + 1]) {
            return false;
        }
        boolean fbA = this.faceFullbright != null
                && this.faceFullbright[a];
        boolean fbB = other.faceFullbright != null
                && other.faceFullbright[b];
        if (fbA != fbB) {
            return false;
        }
        DrawableFaceTexture texA = this.FaceTextures[a];
        DrawableFaceTexture texB =
                other.FaceTextures[b];
        if (texA == null || texB == null) {
            if (texA != texB) {
                return false;
            }
        } else if (!texA.sameTextureAs(texB)) {
            return false;
        }
        for (int k = 0; k < 16; k++) {
            if (this.FaceUVMatrices[a * 16 + k]
                    != other.FaceUVMatrices[b * 16 + k]) {
                return false;
            }
        }
        return true;
    }

    /* Per-prim draw-entry snapshot for compiled
     * verification: the same reads DrawRigged30
     * makes at entry (fast9170, verdict snapshot). */
    public final void outfitBegin9191() {
        this.fast9170 = com.lumiyaviewer.lumiya
                .render.Perf9170.enabled9170();
        this.classicOutcomeValid9170 = false;
        verdictSnapshot9174();
    }

    public final int outfitFaceMask9191(int face) {
        int color = this.FaceColorsIDs[face * 2];
        float glow = Float.intBitsToFloat(
                this.FaceColorsIDs[face * 2 + 1]);
        return faceMask9174(face, color,
                this.FaceTextures[face],
                matDrawAt9164(face), glow, 1, true,
                false, false, false);
    }

    public final boolean outfitFaceAuto9191(int face) {
        int color = this.FaceColorsIDs[face * 2];
        float glow = Float.intBitsToFloat(
                this.FaceColorsIDs[face * 2 + 1]);
        return faceAuto9174(face, color,
                this.FaceTextures[face],
                matDrawAt9164(face), glow, 1, true);
    }

    /* Material-map loaded agreement between this
     * prim's head face and the other prim's face,
     * the cross-prim form of mapLoadedAgree9164. */
    public final boolean outfitMapsAgree9191(
            int head, DrawablePrim other, int face) {
        FaceMaterialDraw h = matDrawAt9164(head);
        FaceMaterialDraw d = other == null ? null
                : other.matDrawAt9164(face);
        if (h == null || d == null) {
            return h == d;
        }
        return loadedEq9164(h.mapUnit1, d.mapUnit1)
                && loadedEq9164(h.normalMap, d.normalMap)
                && loadedEq9164(h.emissiveMap,
                        d.emissiveMap);
    }

    public final boolean outfitCullOff9191(int face) {
        return cullOffFace(matDrawAt9164(face));
    }

    /* Stage one face's full pass-1 state exactly as
     * grouped rigged stages its head; returns true
     * when placeholder suppression forbids drawing. */
    public final boolean outfitStageFace9191(
            RenderContext renderContext,
            PrimProgram prog, int face) {
        /* BUILD 9.192: exact rigged staging
         * (autoMask false), not grouped staging. */
        return stageRiggedFaceState9192(renderContext,
                prog, face, false);
    }

    /* BUILD 9.192: alpha-sensitive face test for
     * compiled-submission exclusion (Perf9192).
     * Returns 0 = compiled-safe opaque, 1 =
     * auto-mask, 2 = classification cutoff,
     * 3 = blended. Classification reads are the
     * same verdict-cached helpers the draw uses. */
    public final int outfitFaceAlphaClass9192(
            int face) {
        int color = this.FaceColorsIDs[face * 2];
        float glow = Float.intBitsToFloat(
                this.FaceColorsIDs[face * 2 + 1]);
        DrawableFaceTexture tex =
                this.FaceTextures[face];
        FaceMaterialDraw mat = matDrawAt9164(face);
        int mask = faceMask9174(face, color, tex,
                mat, glow, 1, true, false, false,
                false);
        if ((mask & 2) != 0) {
            return 3;
        }
        if ((mask & 1) == 0) {
            return 0;
        }
        if (faceAuto9174(face, color, tex, mat,
                glow, 1, true)) {
            return 1;
        }
        return classificationCutoff(mat, 1) >= 0.0f
                ? 2 : 0;
    }

    /* BUILD 9.192 packet state shadow: diffuse
     * loaded-state agreement for staging skip. */
    public final boolean outfitDiffuseLoaded9192(
            int face) {
        DrawableFaceTexture tex =
                this.FaceTextures == null ? null
                        : this.FaceTextures[face];
        return tex != null && tex.isLoaded();
    }

    /* BUILD 9.192 packet sort state hash words:
     * colour, glow bits, texture holder identity,
     * material identity. Exact same-static
     * verification still gates any staging skip. */
    /* BUILD 9.193: value-based packet sort hash.
     * 9.192 hashed texture/material OBJECT
     * IDENTITY, so same-state fallback faces of
     * one group (different prims/holders) sorted
     * apart and stateSkipped stayed frozen in
     * scan 59. This hashes values: colour, glow,
     * texture params, material identity fields.
     * Exact same-static verification still gates
     * every merge/staging skip; collisions only
     * cost a check. */
    public final int outfitStateHash9193(int face) {
        DrawableFaceTexture tex =
                this.FaceTextures == null ? null
                        : this.FaceTextures[face];
        FaceMaterialDraw mat = matDrawAt9164(face);
        int matHash = 0;
        if (mat != null && mat.material != null) {
            com.lumiyaviewer.lumiya.slproto.prims
                    .FaceMaterial m = mat.material;
            matHash = com.lumiyaviewer.lumiya.render
                    .Perf9192.stateHash9192(
                            (m.pbr ? 1 : 0)
                                    | (m.doubleSided
                                            ? 2 : 0)
                                    | (m.alphaMode << 2),
                            Float.floatToIntBits(
                                    m.alphaCutoff),
                            m.baseColorTexture == null
                                    ? 0
                                    : m.baseColorTexture
                                            .hashCode(),
                            m.normalTexture == null
                                    ? 0
                                    : m.normalTexture
                                            .hashCode());
            matHash = com.lumiyaviewer.lumiya.render
                    .Perf9192.stateHash9192(matHash,
                            m.specularTexture == null
                                    ? 0
                                    : m.specularTexture
                                            .hashCode(),
                            m.emissiveTexture == null
                                    ? 0
                                    : m.emissiveTexture
                                            .hashCode(),
                            Float.floatToIntBits(
                                    m.metallicFactor)
                                    ^ Float
                                    .floatToIntBits(
                                            m.roughnessFactor));
        }
        return com.lumiyaviewer.lumiya.render
                .Perf9192.stateHash9192(
                        this.FaceColorsIDs[face * 2],
                        this.FaceColorsIDs[face * 2 + 1],
                        tex == null ? 0
                                : tex.paramsHash9193(),
                        matHash);
    }

    public final int outfitStateHash9192(int face) {
        DrawableFaceTexture tex =
                this.FaceTextures == null ? null
                        : this.FaceTextures[face];
        FaceMaterialDraw mat = matDrawAt9164(face);
        return com.lumiyaviewer.lumiya.render
                .Perf9192.stateHash9192(
                        this.FaceColorsIDs[face * 2],
                        this.FaceColorsIDs[face * 2 + 1],
                        System.identityHashCode(tex),
                        System.identityHashCode(mat));
    }

    /* Compiled-outfit pass-1 entry staging: the
     * exact DrawRigged30 entry state for scene
     * pass 1 (staged-cache begin, material mode 0,
     * dynamic lighting), staged once per avatar
     * instead of once per prim. Shadow/glow never
     * enter the compiled path. */
    public static void outfitEntryStage9191(
            RenderContext renderContext) {
        PrimProgram prog =
                renderContext.getCurPrimProgram();
        if (prog == null) {
            return;
        }
        renderContext.stagedMaterialCache.begin(
                prog, renderContext.frameCount);
        if (prog.uMatMode != -1) {
            stage1i(renderContext, prog.uMatMode,
                    StagedMaterialCache.I_MAT_MODE,
                    0, true);
            stageDynamic(renderContext, prog, true,
                    true);
        }
    }

    public final void outfitRecordMask9191(
            RenderContext renderContext, int face,
            int mask) {
        if (this.fast9170) {
            recordFaceMask9170(renderContext, face,
                    mask);
        }
    }

    public final int DrawRigged30(RenderContext renderContext, int i) {
        return DrawRigged30(renderContext, i, null);
    }

    public final int DrawRigged30(RenderContext renderContext, int i, TextureAnimState anim) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.95: rigged-30 faces stage no material
         * mode elsewhere (classic default 0); stage the
         * caster mode / receiver gate explicitly here so
         * a caster pass cannot leak mode 5 into the
         * scene, and pass 3 never receives. */
        PrimProgram riggedProg = renderContext.getCurPrimProgram();
        /* BUILD 9.112 (F1): entry staging writes through
         * the staged cache (passes 1/2) so it cannot
         * overwrite a value the cache believes staged;
         * pass 3 invalidates and stages as before. */
        boolean riggedUseCache = i != 3;
        if (riggedUseCache && riggedProg != null) {
            renderContext.stagedMaterialCache.begin(
                    riggedProg, renderContext.frameCount);
        } else if (!riggedUseCache) {
            renderContext.stagedMaterialCache.invalidate();
        }
        if (riggedProg != null && riggedProg.uMatMode != -1) {
            stage1i(renderContext, riggedProg.uMatMode,
                    StagedMaterialCache.I_MAT_MODE,
                    renderContext.shadowCasterPass ? 5 : 0,
                    riggedUseCache);
            if (renderContext.shadowCasterPass) {
                stage1f(renderContext, riggedProg.uAlphaCutoff,
                        StagedMaterialCache.F_ALPHA_CUTOFF,
                        -1.0f, riggedUseCache);
                stage1f(renderContext, riggedProg.uFullbright,
                        StagedMaterialCache.F_FULLBRIGHT,
                        0.0f, riggedUseCache);
                stage1f(renderContext, riggedProg.uGlow,
                        StagedMaterialCache.F_GLOW,
                        0.0f, riggedUseCache);
            }
            stageDynamic(renderContext, riggedProg, i != 3,
                    riggedUseCache);
        }
        DrawableGeometry drawableGeometry = this.volumeGeometry;
        TextureAnimState.Frame animFrame30 =
                evalAnim(anim);
        /* BUILD 9.168: repeat-staging skip state
         * (Perf9168) -- previous drawn face in this
         * prim/pass. A placeholder-suppressed face
         * continues before staging and leaves this
         * untouched, so the recorded staging is
         * still what the program holds. */
        boolean fast9168 = com.lumiyaviewer.lumiya
                .render.Perf9168.enabled9168();
        /* BUILD 9.170: read once per prim draw (live
         * toggle; Perf9170). */
        this.fast9170 = com.lumiyaviewer.lumiya
                .render.Perf9170.enabled9170();
        this.classicOutcomeValid9170 = false;
        verdictSnapshot9174();
        if (i == 1 && !renderContext.shadowCasterPass
                && !renderContext.glowSourcePass
                && com.lumiyaviewer.lumiya.render
                        .Perf9174.censusEnabled9174) {
            censusProbe9174(anim == null || !anim.isOn());
        }
        /* BUILD 9.173: grouped rigged draw, GL30
         * tier (Perf9173) -- same-state faces as one
         * draw over the combined VAO slot. Scene
         * pass 1 only; pass 2 alpha order / LEQUAL,
         * shadow, glow, TextureAnim and toggle OFF
         * keep the exact per-face loop below. -1
         * (no verified group) submits nothing and
         * falls through to that loop. */
        if (com.lumiyaviewer.lumiya.render.Perf9173
                        .groupedRigged9173(
                                com.lumiyaviewer.lumiya
                                        .render.Perf9173
                                        .enabled9173(),
                                i, this.isRiggedMesh,
                                this.isSingleFace,
                                this.FaceCount,
                                anim != null
                                        && anim.isOn(),
                                renderContext
                                        .glowSourcePass,
                                renderContext
                                        .shadowCasterPass,
                                true,
                                drawableGeometry
                                        .getVertexCount())
                && drawableGeometry
                        .hasInfluenceBuffers9173()) {
            int grouped9173 =
                    drawGroupedRigged30(renderContext);
            if (grouped9173 >= 0) {
                return grouped9173;
            }
        }
        Object lastMat9168 = null;
        boolean lastMatValid9168 = false;
        boolean lastFullbright9168 = false;
        float lastGlow9168 = 0.0f;
        boolean lastLegacy9168 = false;
        boolean z = false;
        int i2 = 0;
        int i3 = this.FaceCount;
        for (int j = 0; j < i3; j++) {
            int[] iArr = this.FaceColorsIDs;
            Intrinsics.checkNotNull(iArr);
            int i4 = iArr[j * 2];
            /* BUILD 9.170 (Perf9170): face-loop skips
             * before classification -- pass-3 glow
             * discard, non-glow glow-source faces, and
             * rigged pass-2 mask reuse (recorded mask
             * OR-ed back, return exact). */
            float loopGlow9170 = Float.intBitsToFloat(
                    iArr[j * 2 + 1]);
            if (com.lumiyaviewer.lumiya.render.Perf9170
                    .glowDiscardSkip9170(this.fast9170,
                            renderContext
                                    .glowSourcePass,
                            i)) {
                com.lumiyaviewer.lumiya.render.Perf9170
                        .noteGlowPass3FaceSkipped9170();
                continue;
            }
            if (com.lumiyaviewer.lumiya.render.Perf9170
                    .glowFaceSkip9170(this.fast9170,
                            renderContext
                                    .glowSourcePass,
                            loopGlow9170)) {
                com.lumiyaviewer.lumiya.render.Perf9170
                        .noteGlowNonGlowSkipped9170();
                continue;
            }
            int recorded9170 = this.fast9170 && i == 2
                    && !renderContext.glowSourcePass
                    && !renderContext.shadowCasterPass
                    ? recordedMask9170(renderContext, j)
                    : -1;
            if (com.lumiyaviewer.lumiya.render.Perf9170
                    .pass2MaskReuse9170(this.fast9170, i,
                            renderContext
                                    .glowSourcePass,
                            renderContext
                                    .shadowCasterPass,
                            recorded9170)) {
                i2 |= recorded9170;
                com.lumiyaviewer.lumiya.render.Perf9170
                        .notePass2MaskReused9170();
                continue;
            }
            DrawableFaceTexture[] drawableFaceTextureArr = this.FaceTextures;
            Intrinsics.checkNotNull(drawableFaceTextureArr);
            DrawableFaceTexture drawableFaceTexture = drawableFaceTextureArr[j];
            int faceRenderMask = faceMask9174(j, i4,
                    drawableFaceTexture,
                    this.faceMaterialDraws != null
                            ? this.faceMaterialDraws[j]
                            : null,
                    Float.intBitsToFloat(
                            iArr[j * 2 + 1]),
                    i, true, false,
                    renderContext.glowSourcePass,
                    renderContext.shadowCasterPass);
            /* BUILD 9.170: record scene pass-1 masks
             * for pass-2 reuse (Perf9170). */
            if (this.fast9170 && i == 1
                    && !renderContext.glowSourcePass
                    && !renderContext.shadowCasterPass) {
                recordFaceMask9170(renderContext, j,
                        faceRenderMask);
            }
            i2 |= faceRenderMask;
            if ((faceRenderMask & i) != 0) {
                if (!z) {
                    drawableGeometry.GLBindBuffersRigged30(renderContext);
                    z = true;
                }
                PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
                Intrinsics.checkNotNull(curPrimProgram);
                /* BUILD 9.112 (F1): vColor repeat-skip
                 * mirroring DrawFaceFast20 (passes 1/2). */
                if (i == 3 || renderContext.stagedMaterialCache
                        .beginVColor(curPrimProgram,
                                renderContext.frameCount,
                                (255 - (i4 & 255)) / 255.0f, (255 - ((i4 >> 8) & 255)) / 255.0f, (255 - ((i4 >> 16) & 255)) / 255.0f, (255 - ((i4 >> 24) & 255)) / 255.0f)) {
                    GLES20.glUniform4f(curPrimProgram.vColor, (255 - (i4 & 255)) / 255.0f, (255 - ((i4 >> 8) & 255)) / 255.0f, (255 - ((i4 >> 16) & 255)) / 255.0f, (255 - ((i4 >> 24) & 255)) / 255.0f);
                }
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
                float[] animM = animMatrixFor(anim,
                        animFrame30, this.faceTeIds != null
                                ? this.faceTeIds[j] : j,
                        this.faceTexParams, j * 5);
                stageMatrix(renderContext, i5,
                        StagedMaterialCache.M_TEX,
                        animM != null ? animM : fArr,
                        animM != null ? 0 : j * 16, i != 3);
                FaceMaterialDraw mat9168 =
                        this.faceMaterialDraws != null
                        ? this.faceMaterialDraws[j] : null;
                boolean fb9168 = this.faceFullbright
                        != null && this.faceFullbright[j];
                float glow9168 = Float.intBitsToFloat(
                        iArr[j * 2 + 1]);
                boolean legacy9168 = legacyEmissive(
                        mat9168, i4, i, false);
                /* BUILD 9.170 (Perf9170): classic-
                 * outcome key (rigged staging passes
                 * autoMask false, so the cutoff is the
                 * classification cutoff alone). */
                boolean classicArm9170 = mat9168 == null
                        || !renderContext
                                .materialsEnabled;
                float outcomeCutoff9170 =
                        faceCutoff9174(j, i4,
                                drawableFaceTexture,
                                mat9168, glow9168, i);
                boolean outcomeFb9170 =
                        AlphaMaskPolicy.fullbrightStaged(
                                renderContext
                                        .fullbrightEnabled,
                                fb9168,
                                mat9168 != null
                                        && mat9168.material
                                                .pbr,
                                false);
                float outcomeGlow9170 =
                        AlphaMaskPolicy.glowStaged(
                                glow9168,
                                renderContext.glowGain,
                                false);
                boolean sameOutcome9170 =
                        this.classicOutcomeValid9170
                        && legacy9168
                                == this.classicLegacy9170
                        && outcomeCutoff9170
                                == this.classicCutoff9170
                        && outcomeFb9170
                                == this
                                        .classicFullbright9170
                        && outcomeGlow9170
                                == this.classicGlow9170;
                if (com.lumiyaviewer.lumiya.render
                        .Perf9168
                        .riggedStagingSkip9168(fast9168, i,
                                lastMatValid9168
                                        && mat9168
                                                == lastMat9168,
                                fb9168 == lastFullbright9168
                                        && glow9168
                                                == lastGlow9168
                                        && legacy9168
                                                == lastLegacy9168)) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9168
                            .noteRiggedStagingSkipped9168();
                } else if (com.lumiyaviewer.lumiya.render
                        .Perf9170.glowCheap9170(
                                this.fast9170,
                                renderContext
                                        .glowSourcePass,
                                i)) {
                    /* BUILD 9.170: glow face stages
                     * mode 4 + glow + cutoff only. */
                    stageGlowCheap9170(renderContext,
                            glow9168, outcomeCutoff9170);
                    lastMatValid9168 = false;
                    this.classicOutcomeValid9170 = false;
                    com.lumiyaviewer.lumiya.render
                            .Perf9170
                            .noteGlowCheapStaged9170();
                } else if (com.lumiyaviewer.lumiya.render
                        .Perf9170
                        .classicOutcomeSkip9170(
                                this.fast9170, i,
                                renderContext
                                        .glowSourcePass,
                                renderContext
                                        .shadowCasterPass,
                                classicArm9170,
                                sameOutcome9170)) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9170
                            .noteClassicOutcomeSkipped9170();
                } else {
                    applyFaceMaterial(renderContext,
                            mat9168, false, false, i,
                            legacy9168, fb9168, glow9168);
                    lastMat9168 = mat9168;
                    lastMatValid9168 = true;
                    lastFullbright9168 = fb9168;
                    lastGlow9168 = glow9168;
                    lastLegacy9168 = legacy9168;
                    /* BUILD 9.170: record the classic
                     * outcome only where the classic
                     * arm staged in a scene pass. */
                    if (this.fast9170 && classicArm9170
                            && (i == 1 || i == 2)
                            && !renderContext
                                    .glowSourcePass
                            && !renderContext
                                    .shadowCasterPass) {
                        this.classicLegacy9170 =
                                legacy9168;
                        this.classicCutoff9170 =
                                outcomeCutoff9170;
                        this.classicFullbright9170 =
                                outcomeFb9170;
                        this.classicGlow9170 =
                                outcomeGlow9170;
                        this.classicOutcomeValid9170 =
                                true;
                    } else {
                        this.classicOutcomeValid9170 =
                                false;
                    }
                }
                boolean cullOff30 = cullOffFace(
                        this.faceMaterialDraws != null
                                ? this.faceMaterialDraws[j] : null);
                boolean cullWasOn30 = cullOff30
                        && renderContext.cullWasOn9190(false);
                if (cullWasOn30) {
                    GLES20.glDisable(2884);
                    renderContext.noteCullSet9190(false);
                }
                try {
                    drawableGeometry.GLDrawRiggedFace30(renderContext, j);
                } finally {
                    if (cullWasOn30) {
                        GLES20.glEnable(2884);
                        renderContext.noteCullSet9190(true);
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
