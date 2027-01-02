package com.lumiyaviewer.lumiya.render;

import android.opengl.GLES10;
import android.opengl.Matrix;
import androidx.core.view.InputDeviceCompat;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableHoverText;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.glres.GLQuery;
import com.lumiyaviewer.lumiya.render.picking.CollisionBox;
import com.lumiyaviewer.lumiya.render.picking.GLRayTrace;
import com.lumiyaviewer.lumiya.render.picking.IntersectInfo;
import com.lumiyaviewer.lumiya.render.picking.IntersectPickable;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.render.spatial.LodTier;
import com.lumiyaviewer.lumiya.res.geometry.GeometryCache;
import com.lumiyaviewer.lumiya.res.geometry.PrimCache;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.objects.HoverText;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimFlexibleInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimFlexibleParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableObject.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u009c\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\r\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u0000 E2\u00020\u00012\u00020\u0002:\u0001EB\u001f\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u000e\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!J\u0016\u0010\"\u001a\u00020\u00132\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\u0013J\u0016\u0010&\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$2\u0006\u0010'\u001a\u00020\u0016J\u0016\u0010(\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$2\u0006\u0010)\u001a\u00020\u0006J\u001e\u0010*\u001a\u00020\u00132\u0006\u0010#\u001a\u00020$2\u0006\u0010+\u001a\u00020,2\u0006\u0010%\u001a\u00020\u0013J\u0016\u0010-\u001a\u00020\u00132\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\u0013J\u001a\u0010.\u001a\u00020\u001f2\b\u0010/\u001a\u0004\u0018\u0001002\u0006\u0010'\u001a\u00020\u0016H\u0016J*\u00101\u001a\u0004\u0018\u0001022\u0006\u0010#\u001a\u00020$2\u0006\u00103\u001a\u0002042\u0006\u00105\u001a\u0002042\u0006\u00106\u001a\u000204H\u0016J\u0016\u00107\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020$2\u0006\u00108\u001a\u00020\u0018J\u0006\u00109\u001a\u00020\u0006J\u0006\u0010:\u001a\u00020\u0016J\u0006\u0010;\u001a\u00020\u0016J\u0006\u0010<\u001a\u00020\u001fJ\n\u0010=\u001a\u0004\u0018\u00010\u001dH\u0002J\u0006\u0010>\u001a\u00020\u001fJ\u0012\u0010?\u001a\u00020\u001f2\n\b\u0001\u0010\u0010\u001a\u0004\u0018\u00010\u0011J\u001a\u0010@\u001a\u00020\u001f2\b\u0010A\u001a\u0004\u0018\u00010B2\b\b\u0002\u0010C\u001a\u00020DR\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006F"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "Lcom/lumiyaviewer/lumiya/render/picking/IntersectPickable;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "objInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "attachedTo", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "(Lcom/lumiyaviewer/lumiya/render/DrawableStore;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;)V", "drawableHoverText", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHoverText;", "drawablePrim", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawablePrim;", "flexibleInfo", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimFlexibleInfo;", "hoverText", "Lcom/lumiyaviewer/lumiya/slproto/objects/HoverText;", "invisibleCount", "", "invisibleFrames", "isInvisible", "", "objCoordsData", "", "objCoordsScale", "occlusionQuery", "Lcom/lumiyaviewer/lumiya/render/glres/GLQuery;", "resolvedBakes", "Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "ApplyJointTranslations", "", "meshJointTranslations", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "Draw", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "i", "DrawHoverText", "z", "DrawIfPicked", "objectInfo", "DrawRigged", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "DrawRigged30", "OnResourceReady", "obj", "", "PickObject", "Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "f", "", "f2", "f3", "TestOcclusion", "floats", "getObjectInfo", "hasExtendedBones", "isRiggedMesh", "refreshBakesOnMesh", "resolveWearerBakes", "rewearBakes", "setHoverText", "setPrimDrawParams", "primDrawParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "callerTag", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableObject implements IntersectPickable, ResourceConsumer {
    private static final int INVISIBLE_FRAMES_APPEAR = 10;
    private static final int INVISIBLE_FRAMES_DISAPPEAR = 10;
    // BUILD 9.14: not final -- a drawable first created by the
    // world draw list has attachedTo=null; when the attachment
    // path later claims it, the wearer must be recorded or
    // OnResourceReady never registers its rigged overrides.
    private volatile DrawableAvatar attachedTo;
    private volatile DrawablePrim foldNotifiedPrim;
    private volatile DrawableHoverText drawableHoverText;
    private volatile DrawablePrim drawablePrim;
    /* BUILD 9.175: params of the latest prim
     * request (bakes-applied, exactly the PrimCache
     * key form). A landing DrawablePrim built from
     * superseded params -- an older TE/alpha state
     * completing after a newer one, the HUD
     * sections-stacked shape -- is dropped instead
     * of overwriting the current prim. Material /
     * media records are excluded from
     * PrimDrawParams.equals, so a material-only
     * redelivery still lands (its params equal the
     * latest request); only a genuinely older
     * volume/TE/bakes state is rejected. */
    private volatile PrimDrawParams latestPrimParams9175;
    private volatile long stalePrimLandings9175;
    public final long stalePrimLandings9175() {
        return this.stalePrimLandings9175;
    }
    public static boolean primLandingCurrent9175(
            PrimDrawParams latest, PrimDrawParams landed) {
        return latest == null || landed == null
                || latest == landed
                || latest.equals(landed);
    }
    private final DrawableStore drawableStore;
    private volatile PrimFlexibleInfo flexibleInfo;
    private volatile HoverText hoverText;
    private int invisibleCount;
    private int invisibleFrames;
    private boolean isInvisible;
    private final float[] objCoordsData;
    private final int objCoordsScale;
    private final SLObjectInfo objInfo;
    private GLQuery occlusionQuery;
    private volatile AvatarBakes resolvedBakes;
    /* BUILD 9.45: dynamic LOD hysteresis state for this
     * prim (LodTier.State). Transitions are serialised on
     * lodLock; the geometry re-request happens outside it
     * (a cache hit delivers synchronously into
     * OnResourceReady). The applied tier only ever changes
     * the PrimCache wrapper key -- params identity, and
     * every consumer keying on it, is untouched. */
    private final LodTier.State lodState = new LodTier.State();
    private final Object lodLock = new Object();

    public DrawableObject(DrawableStore drawableStore, SLObjectInfo objInfo, DrawableAvatar attachedTo) {
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        Intrinsics.checkNotNullParameter(objInfo, "objInfo");
        this.drawableStore = drawableStore;
        this.objInfo = objInfo;
        this.attachedTo = attachedTo;
        this.objCoordsData = this.objInfo.getObjectCoords().getData();
        this.objCoordsScale = this.objInfo.getObjectCoords().getElementOffset(1);
        setPrimDrawParams(this.objInfo.getPrimDrawParams(), "create");
        setHoverText(this.objInfo.getHoverText());
    }

    public final void refreshBakesOnMesh() {
        PrimDrawParams primDrawParams = this.objInfo.getPrimDrawParams();
        if (primDrawParams != null && primDrawParams.usesBakesOnMesh()) {
            setPrimDrawParams(primDrawParams, "bakes");
        }
    }

    public final void rewearBakes() {
        PrimDrawParams primDrawParams;
        AvatarBakes bakes = resolveWearerBakes();
        if (bakes == null || Intrinsics.areEqual(bakes, this.resolvedBakes) || (primDrawParams = this.objInfo.getPrimDrawParams()) == null || !primDrawParams.usesBakesOnMesh()) {
            return;
        }
        setPrimDrawParams(primDrawParams, "rewear");
    }

    private final AvatarBakes resolveWearerBakes() {
        AvatarBakes it;
        DrawableAvatar drawableAvatar = this.attachedTo;
        if (drawableAvatar != null && (it = drawableAvatar.getAvatarBakes()) != null) {
            return it;
        }
        SLObjectInfo attachedTo = this.objInfo.getAttachedTo();
        SLObjectAvatarInfo wearer = attachedTo instanceof SLObjectAvatarInfo ? (SLObjectAvatarInfo) attachedTo : null;
        if (wearer == null) {
            return null;
        }
        AvatarVisualState visualState = wearer.getAvatarVisualState();
        return visualState.getTextures().getBakes(visualState.getAvatarUUID());
    }

    public final void ApplyJointTranslations(MeshJointTranslations meshJointTranslations) {
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        DrawablePrim drawablePrim = this.drawablePrim;
        if (drawablePrim != null) {
            drawablePrim.ApplyJointTranslations(meshJointTranslations);
        }
    }

    /* BUILD 9.192 Phase 4 attachment-budget
     * census class (Perf9192.shedClass9192):
     * rigged mesh = core/clothing, kept; uncertain
     * kept; particles, then flexi, then tiny
     * (<5 cm every axis). Census only. */
    public final int budgetClass9192() {
        try {
            DrawablePrim prim = this.drawablePrim;
            boolean core = prim != null
                    && prim.getIsRiggedMesh();
            float sx = Math.abs(this.objCoordsData[
                    this.objCoordsScale]);
            float sy = Math.abs(this.objCoordsData[
                    this.objCoordsScale + 1]);
            float sz = Math.abs(this.objCoordsData[
                    this.objCoordsScale + 2]);
            boolean tiny = sx > 0.0f && sx < 0.05f
                    && sy > 0.0f && sy < 0.05f
                    && sz > 0.0f && sz < 0.05f;
            return Perf9192.shedClass9192(
                    this.objInfo != null
                            && this.objInfo.particleData
                                    != null,
                    this.flexibleInfo != null, tiny,
                    core, this.objInfo == null);
        } catch (Throwable t) {
            return 0;
        }
    }

    /* BUILD 9.77 halo early-out (see GlowPass). */
    public final boolean hasGlowFace() {
        DrawablePrim prim = this.drawablePrim;
        return prim != null && !this.isInvisible && prim.hasGlowFace();
    }

    /* BUILD 9.126 occlusion culling (OcclusionCull).
     * Exempt = never culled and never an occluder:
     * picked/selected, worn/HUD attachment, animated
     * linkset / true animesh, rigged mesh, flexible,
     * media face, TextureAnim running, glow face,
     * hover text, particle emitter. Avatars/impostors,
     * terrain, sky and water are not DrawableObjects
     * in the world list and are untouched by
     * construction. Read live every frame, so a prim
     * that becomes exempt (picked, media arrives,
     * alpha/glow changes) draws on the next frame. */
    public final boolean occlusionExempt(
            SLObjectInfo pickedObject) {
        try {
            if (this.objInfo == pickedObject
                    || this.attachedTo != null
                    || this.objInfo.getIsAttachment()
                    || this.objInfo.isAnimatedLinkset()
                    || this.objInfo.hasMediaFace()
                    || this.objInfo.getHoverText() != null
                    || this.objInfo.particleData != null) {
                return true;
            }
            com.lumiyaviewer.lumiya.slproto.prims
                    .TextureAnimState anim =
                    this.objInfo.getTextureAnim();
            if (anim != null && (anim.mode
                    & com.lumiyaviewer.lumiya.slproto.prims
                            .TextureAnimState.MODE_ON) != 0) {
                return true;
            }
            if (this.flexibleInfo != null
                    || hasGlowFace()) {
                return true;
            }
            DrawablePrim prim = this.drawablePrim;
            return prim == null || prim.getIsRiggedMesh();
        } catch (Throwable t) {
            return true;
        }
    }

    /* BUILD 9.129 cross-object instancing candidate:
     * every occlusion exemption is an instancing
     * exclusion (picked, worn/HUD attachment,
     * animated linkset / true animesh, rigged,
     * flexi, media, TextureAnim, glow, hover,
     * particles), plus visible, a classic prim
     * (DrawablePrim.instanceStaticCandidate: no
     * material/PBR, no glow), a world matrix and
     * positive finite scale. Anything else takes
     * the exact per-object path. */
    public final boolean instanceCandidate(
            SLObjectInfo pickedObject) {
        try {
            /* BUILD 9.164 wide gate: glow/hover/particle
             * objects instance (separate loops draw those
             * features); every exclusion that changes the
             * prim's own submission stays. Toggle OFF is
             * the exact 9.163 gate, including rejecting
             * the material/glow/>64k prims the widened
             * static candidate now admits. */
            boolean wide9164 = com.lumiyaviewer.lumiya
                    .render.Perf9164.enabled9164();
            if (wide9164) {
                com.lumiyaviewer.lumiya.slproto.prims
                        .TextureAnimState anim9164 =
                        this.objInfo.getTextureAnim();
                if (!com.lumiyaviewer.lumiya.render
                        .Perf9164.instanceObjectWide9164(
                                this.isInvisible,
                                this.objInfo == pickedObject,
                                this.attachedTo != null
                                        || this.objInfo
                                                .getIsAttachment(),
                                this.objInfo
                                        .isAnimatedLinkset(),
                                this.objInfo.hasMediaFace(),
                                anim9164 != null && (anim9164.mode
                                        & com.lumiyaviewer.lumiya
                                                .slproto.prims
                                                .TextureAnimState
                                                .MODE_ON) != 0,
                                this.flexibleInfo != null)) {
                    return false;
                }
            } else if (this.isInvisible
                    || occlusionExempt(pickedObject)) {
                return false;
            }
            DrawablePrim prim = this.drawablePrim;
            float[] wm = this.objInfo.getWorldMatrix();
            if (prim == null || wm == null
                    || wm.length < 16
                    || !prim.instanceStaticCandidate()) {
                return false;
            }
            if (!wide9164 && (prim.hasGlowFace()
                    || prim.hasMaterialFace9164()
                    || prim.vertexCount9164() > 65536)) {
                return false;
            }
            float sx = this.objCoordsData[this.objCoordsScale];
            float sy = this.objCoordsData[this.objCoordsScale + 1];
            float sz = this.objCoordsData[this.objCoordsScale + 2];
            return sx > 0.0f && sy > 0.0f && sz > 0.0f
                    && Float.isFinite(sx)
                    && Float.isFinite(sy)
                    && Float.isFinite(sz);
        } catch (Throwable t) {
            return false;
        }
    }

    public final DrawablePrim getDrawablePrim() {
        return this.drawablePrim;
    }

    /* BUILD 9.129: pack this object's instance data
     * (world matrix 16 + scale vec4) at out[off..].
     * World pass base objWorldMatrix is identity,
     * so the object world matrix is the instance
     * matrix exactly as Draw stages it. */
    public final void packInstanceData(float[] out,
            int off) {
        float[] wm = this.objInfo.getWorldMatrix();
        System.arraycopy(wm, 0, out, off, 16);
        out[off + 16] =
                this.objCoordsData[this.objCoordsScale];
        out[off + 17] =
                this.objCoordsData[this.objCoordsScale + 1];
        out[off + 18] =
                this.objCoordsData[this.objCoordsScale + 2];
        out[off + 19] = 1.0f;
    }

    /* BUILD 9.126: may this prim occlude others?
     * Classic prim only (never mesh/sculpt/flexible),
     * no hollow/cut/taper/twist/shear/skew/revolve
     * shaping that would make its AABB lie about its
     * silhouette, and every face provably opaque
     * (DrawablePrim.solidOpaqueFaces). Anything else
     * still draws normally; it just never hides
     * anything behind it. */
    /* BUILD 9.134 occlusion rejection reasons at
     * object level (face reasons live on
     * DrawablePrim.SOLID_*_9134, offset by 100 in
     * the OcclusionCull histogram). */
    public static final int OCC_OK_9134 = 0;
    public static final int OCC_NO_PRIM_9134 = 1;
    public static final int OCC_NO_PARAMS_9134 = 2;
    public static final int OCC_MESH_SCULPT_FLEXI_9134 = 3;
    public static final int OCC_SHAPE_9134 = 4;
    public static final int OCC_SHAPING_9134 = 5;
    public static final int OCC_EXCEPTION_9134 = 6;

    public final boolean occlusionSolid() {
        return occlusionSolidReason9134() == OCC_OK_9134;
    }

    /* BUILD 9.134: occlusionSolid with the reason,
     * plus the box-shape gate 9.126 lacked: only a
     * square profile on a linear path has an AABB
     * silhouette that cannot lie (a sphere/cylinder/
     * torus AABB rect has empty corners the 8% shrink
     * does not cover). That gate was latent while
     * occluders never engaged; with the alpha-proof
     * carrier fixed it is load-bearing. Mesh/sculpt
     * architecture still never occludes -- its bounds
     * do not prove a solid silhouette. */
    public final int occlusionSolidReason9134() {
        try {
            DrawablePrim prim = this.drawablePrim;
            if (prim == null) {
                return OCC_NO_PRIM_9134;
            }
            int faceReason = prim.solidRejectReason9134();
            if (faceReason
                    != com.lumiyaviewer.lumiya.render
                            .drawable.DrawablePrim
                            .SOLID_OK_9134) {
                return 100 + faceReason;
            }
            PrimDrawParams params =
                    this.objInfo.getPrimDrawParams();
            if (params == null
                    || params.getVolumeParams() == null) {
                return OCC_NO_PARAMS_9134;
            }
            PrimVolumeParams volume =
                    params.getVolumeParams();
            if (volume.isMesh() || volume.isSculpt()
                    || volume.isFlexible()) {
                return OCC_MESH_SCULPT_FLEXI_9134;
            }
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimProfileParams profile =
                    volume.ProfileParams;
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimPathParams path =
                    volume.PathParams;
            if (profile == null || path == null) {
                return OCC_NO_PARAMS_9134;
            }
            /* BUILD 9.134 box gate: square profile
             * (low nibble 1) + linear path (16). */
            if ((profile.CurveType & 15) != 1
                    || (path.CurveType & -16) != 16) {
                return OCC_SHAPE_9134;
            }
            /* Unshaped profile/path only: full begin/end,
             * no hollow. Defaults are Begin 0 / End 1;
             * a small epsilon absorbs quantisation. */
            if (profile.Hollow > 0.001f
                    || profile.Begin > 0.001f
                    || profile.End < 0.999f
                    || path.Begin > 0.001f
                    || path.End < 0.999f) {
                return OCC_SHAPING_9134;
            }
            if (Math.abs(path.TaperX) > 0.001f
                    || Math.abs(path.TaperY) > 0.001f
                    || Math.abs(path.TwistBegin) > 0.001f
                    || Math.abs(path.TwistEnd) > 0.001f
                    || Math.abs(path.ShearX) > 0.001f
                    || Math.abs(path.ShearY) > 0.001f
                    || Math.abs(path.Skew) > 0.001f
                    || Math.abs(path.RadiusOffset) > 0.001f
                    || Math.abs(path.Revolutions - 1.0f)
                            > 0.001f
                    || Math.abs(path.ScaleX - 1.0f) > 0.001f
                    || Math.abs(path.ScaleY - 1.0f) > 0.001f) {
                return OCC_SHAPING_9134;
            }
            return OCC_OK_9134;
        } catch (Throwable t) {
            return OCC_EXCEPTION_9134;
        }
    }

    /* BUILD 9.126: world AABB (min xyz, max xyz) into
     * out[0..5], same rotation/scale arithmetic as
     * DrawListObjectEntry.updateBoundingBox but
     * unclamped (the entry box clamps to the region;
     * an occluder at a region edge must not gain a
     * false wall). Returns false when no world matrix
     * or scale is unavailable -- caller draws. */
    public final boolean occlusionBox(float[] out) {
        try {
            float[] wm = this.objInfo.getWorldMatrix();
            if (wm == null || wm.length < 16
                    || out == null || out.length < 6) {
                return false;
            }
            float sx = this.objCoordsData[this.objCoordsScale];
            float sy = this.objCoordsData[this.objCoordsScale + 1];
            float sz = this.objCoordsData[this.objCoordsScale + 2];
            if (!(sx > 0.0f) || !(sy > 0.0f)
                    || !(sz > 0.0f)) {
                return false;
            }
            /* BUILD 9.133: half-extents inlined --
             * was a float[3] per object per frame
             * with occlusion on. Identical
             * arithmetic (ungated conversion). */
            float hx = sx * 0.5f;
            float hy = sy * 0.5f;
            float hz = sz * 0.5f;
            for (int j = 0; j < 3; j++) {
                float centre = wm[j + 12];
                float extent =
                        Math.abs(wm[j * 4]) * hx
                        + Math.abs(wm[j * 4 + 1]) * hy
                        + Math.abs(wm[j * 4 + 2]) * hz;
                out[j] = centre - extent;
                out[j + 3] = centre + extent;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /* BUILD 9.161 far proxy state: hysteresis
     * latch so orbiting the rule boundary cannot
     * flap merged/full. */
    private boolean wasProxy9161;
    private final float[] proxyBox9161 = new float[6];

    /* Would this object draw merged right now?
     * Fail-open: disabled, basic tier, picked /
     * worn / animated / media / glow / hover /
     * particles / TextureAnim / flexi / rigged /
     * alpha / material, or no bounds = full draw
     * exactly as 9.156. Nearest-bounds distance,
     * never centre, so a large building with a
     * wall near the camera stays full. */
    public final boolean farProxyWould9161(
            RenderContext rc) {
        try {
            com.lumiyaviewer.lumiya.GlobalOptions o =
                    com.lumiyaviewer.lumiya.GlobalOptions
                            .INSTANCE.getInstance();
            if (!o.farProxyEnabled || rc == null
                    || !rc.getHasGL20()
                    || this.isInvisible
                    || this.attachedTo != null
                    || this.flexibleInfo != null) {
                this.wasProxy9161 = false;
                return false;
            }
            DrawablePrim prim = this.drawablePrim;
            if (prim == null
                    || !prim.proxyEligible9161()) {
                this.wasProxy9161 = false;
                return false;
            }
            Object picked = Perf9161.pickedRoot9161;
            if (picked != null
                    && this.objInfo.getRootPrim()
                            == picked) {
                this.wasProxy9161 = false;
                return false;
            }
            if (occlusionExempt(null)) {
                this.wasProxy9161 = false;
                return false;
            }
            if (!occlusionBox(this.proxyBox9161)) {
                this.wasProxy9161 = false;
                return false;
            }
            float dist = Perf9161.aabbDistance9161(
                    this.proxyBox9161,
                    rc.frameCamera.getX(),
                    rc.frameCamera.getY(),
                    rc.frameCamera.getZ());
            boolean proxy = Perf9161.shouldProxy9161(
                    true, dist, o.farProxyDistance,
                    this.wasProxy9161);
            this.wasProxy9161 = proxy;
            if (proxy) {
                Perf9161.eligible9161++;
            }
            return proxy;
        } catch (Throwable t) {
            this.wasProxy9161 = false;
            return false;
        }
    }


    /* BUILD 9.179: static merged-batch skip mask
     * for this object (StaticCellMerge9179).
     * Set only for faces actually submitted in a
     * merged batch this frame; cleared at the
     * next grouping frame or when the toggle
     * turns OFF. */
    private boolean[] mergedSkip9179;

    public final boolean setMergedSkip9179(int face) {
        DrawablePrim prim = this.drawablePrim;
        if (prim == null || face < 0) {
            return false;
        }
        if (this.mergedSkip9179 == null) {
            this.mergedSkip9179 = new boolean[
                    Math.max(1,
                            prim.mergeFaceCount9179())];
        }
        if (face >= this.mergedSkip9179.length) {
            return false;
        }
        boolean first = true;
        for (boolean b : this.mergedSkip9179) {
            if (b) {
                first = false;
                break;
            }
        }
        this.mergedSkip9179[face] = true;
        return first;
    }

    public final void clearMergedSkip9179() {
        this.mergedSkip9179 = null;
    }

    public final float[] mergeScale9179() {
        return new float[]{
                this.objCoordsData[this.objCoordsScale],
                this.objCoordsData[this.objCoordsScale + 1],
                this.objCoordsData[this.objCoordsScale + 2]};
    }

    /* BUILD 9.179: static merged-batch object
     * candidate. Static world objects only:
     * worn, animated linksets / true animesh,
     * rigged, flexi, TextureAnim, live media,
     * picked and far-proxy candidates keep the
     * exact per-object path. Hover/particles/
     * glow draw in separate loops/passes and do
     * not exclude; glow faces exclude per face. */
    public final boolean mergeCandidate9179(
            SLObjectInfo pickedObject) {
        try {
            if (this.isInvisible
                    || this.objInfo == pickedObject
                    || this.attachedTo != null
                    || this.objInfo.getIsAttachment()
                    || this.objInfo.isAnimatedLinkset()
                    || this.objInfo.hasMediaFace()
                    || this.flexibleInfo != null) {
                return false;
            }
            com.lumiyaviewer.lumiya.slproto.prims
                    .TextureAnimState anim =
                    this.objInfo.getTextureAnim();
            if (anim != null && (anim.mode
                    & com.lumiyaviewer.lumiya.slproto
                            .prims.TextureAnimState
                            .MODE_ON) != 0) {
                return false;
            }
            DrawablePrim prim = this.drawablePrim;
            float[] wm = this.objInfo.getWorldMatrix();
            if (prim == null || prim.getIsRiggedMesh()
                    || wm == null || wm.length < 16) {
                return false;
            }
            com.lumiyaviewer.lumiya.GlobalOptions o =
                    com.lumiyaviewer.lumiya.GlobalOptions
                            .INSTANCE.getInstance();
            if (o.farProxyEnabled
                    && prim.proxyEligible9161()) {
                return false;
            }
            float sx = this.objCoordsData[
                    this.objCoordsScale];
            float sy = this.objCoordsData[
                    this.objCoordsScale + 1];
            float sz = this.objCoordsData[
                    this.objCoordsScale + 2];
            return sx > 0.0f && sy > 0.0f && sz > 0.0f
                    && Float.isFinite(sx)
                    && Float.isFinite(sy)
                    && Float.isFinite(sz)
                    && Float.isFinite(wm[12])
                    && Float.isFinite(wm[13])
                    && Float.isFinite(wm[14]);
        } catch (Throwable t) {
            return false;
        }
    }

    /* BUILD 9.203 (media intended-face-only): worn
     * state for the parcel-media gate. A drawable is
     * worn when an attachment path claimed it
     * (attachedTo), the object is flagged attachment,
     * or its ancestor chain reaches an avatar.
     * Standalone animesh linksets and rezzed prims
     * are not worn. The flag is OR-nested and always
     * restored, so shadow/glow/impostor-capture
     * passes through these choke points carry it. */
    public final boolean isWorn9203() {
        return this.attachedTo != null
                || this.objInfo.getIsAttachment()
                || this.objInfo.getAttachedTo() != null;
    }

    public final int Draw(RenderContext renderContext, int i) {
        boolean prev9203 = renderContext.wornAttachmentPass9203;
        renderContext.wornAttachmentPass9203 = prev9203 || isWorn9203();
        try {
            return drawImpl9203(renderContext, i);
        } finally {
            renderContext.wornAttachmentPass9203 = prev9203;
        }
    }

    private final int drawImpl9203(RenderContext renderContext, int i) {
        int DrawFast20;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DrawablePrim drawablePrim = this.drawablePrim;
        float[] worldMatrix = this.objInfo.getWorldMatrix();
        PrimFlexibleInfo primFlexibleInfo = this.flexibleInfo;
        if (drawablePrim == null || worldMatrix == null || this.isInvisible) {
            return 0;
        }
        /* BUILD 9.161 far proxy: merged in pass 1,
         * nothing in pass 2 (all faces opaque by
         * eligibility, so no blended remainder). */
        boolean proxy9161 = farProxyWould9161(
                renderContext);
        if (proxy9161 && i == 2) {
            return 0;
        }
        drawablePrim.proxy9161 = proxy9161 && i == 1;
        // ANIMESH (unified4): a rigged prim of a standalone animesh
        // linkset skins against the linkset's control skeleton, not
        // against bind pose. Only the world draw path reaches this
        // method for rigged prims (worn attachments are drawn by
        // DrawableAttachments -- BUILD 37: through the same control
        // avatar, resolved there -- and HUDs have attachedTo set),
        // so the worn path is untouched. The isStandalone() check
        // keeps this branch rezzed-only even though
        // ControlAvatars.forObject (build 37) also resolves control
        // avatars for worn linksets.
        if (this.attachedTo == null && drawablePrim.getIsRiggedMesh()) {
            ControlAvatar controlAvatar = ControlAvatars.forObject(this.objInfo);
            if (controlAvatar != null && controlAvatar.isStandalone()) {
                int controlFlags = controlAvatar.drawPrim(renderContext, this, i);
                if (controlFlags >= 0) {
                    return controlFlags;
                }
                // Control skeleton not built yet: fall through to
                // the normal path (bind pose, as on build 31).
            }
        }
        float f = this.objCoordsData[this.objCoordsScale];
        float f2 = this.objCoordsData[this.objCoordsScale + 1];
        float f3 = this.objCoordsData[this.objCoordsScale + 2];
        renderContext.glObjWorldPushAndMultMatrixf(worldMatrix, 0);
        renderContext.glPushObjectScale$app_debug(f, f2, f3);
        if (primFlexibleInfo != null) {
            PrimDrawParams primDrawParams = this.objInfo.getPrimDrawParams();
            Intrinsics.checkNotNull(primDrawParams);
            PrimVolumeParams volumeParams = primDrawParams.getVolumeParams();
            Intrinsics.checkNotNull(volumeParams);
            PrimFlexibleParams primFlexibleParams = volumeParams.FlexiParams;
            Intrinsics.checkNotNull(primFlexibleParams);
            primFlexibleInfo.doFlexibleUpdate(primFlexibleParams, renderContext.objWorldMatrix.getMMatrix(), renderContext.objWorldMatrix.getMTop(), f, f2, f3);
        }
        /* BUILD 9.179: merged-batch skip applies
         * to the scene pass-1 draw only; shadow,
         * glow and blended passes submit every
         * face exactly as before. */
        drawablePrim.mergedSkip9179 =
                i == 1 && !renderContext.shadowCasterPass
                        && !renderContext.glowSourcePass
                        ? this.mergedSkip9179 : null;
        if (renderContext.getHasGL20()) {
            DrawFast20 = drawablePrim.DrawFast20(renderContext, false, primFlexibleInfo, i, this.objInfo.getTextureAnim());
        } else {
            DrawFast20 = drawablePrim.Draw(renderContext, false, primFlexibleInfo, i, this.objInfo.getTextureAnim());
        }
        drawablePrim.mergedSkip9179 = null;
        drawablePrim.proxy9161 = false;
        renderContext.glPopObjectScale$app_debug();
        renderContext.glObjWorldPopMatrix();
        return DrawFast20;
    }

    public final void DrawHoverText(RenderContext renderContext, boolean z) {
        float f2;
        float f3;
        float f4;
        float f;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.201: @showhovertext* gates. */
        {
            boolean hud9201 = this.objInfo != null
                    && this.objInfo.getAttachmentID()
                            >= 31
                    && this.objInfo.getAttachmentID()
                            <= 38;
            if (hud9201 && !com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Perf9199
                    .showHoverHud9201) {
                return;
            }
            if (!hud9201 && !com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Perf9199
                    .showHoverWorld9201) {
                return;
            }
        }
        /* BUILD 9.174: live hover sync. If the
         * object's current hover text differs from
         * the drawable's copy (change/clear delivered
         * while this drawable was absent or reused),
         * adopt it now; setHoverText equality-guards,
         * so the steady state is one identity check. */
        if (this.hoverText != this.objInfo.getHoverText()) {
            setHoverText(this.objInfo.getHoverText());
        }
        DrawableHoverText drawableHoverText = this.drawableHoverText;
        HoverText hoverText = this.hoverText;
        float[] worldMatrix = this.objInfo.getWorldMatrix();
        if (drawableHoverText == null || worldMatrix == null || hoverText == null) {
            return;
        }
        float f5 = worldMatrix[12];
        float f6 = worldMatrix[13];
        float f7 = worldMatrix[14];
        /* BUILD 9.179: worn hover placement. A
         * worn prim's worldMatrix is the local
         * chain under the avatar (avatar parent =
         * identity), so the raw translation sits
         * near the region origin. Compose
         * attachment-point world x local, the
         * 9.41 worn-particle composition, so the
         * text sits where the prim is drawn.
         * HUD points stay on the HUD path;
         * unresolved worn hover is skipped rather
         * than drawn at the origin. World-object
         * and HUD (z) paths are unchanged. */
        if (!z) {
            SLObjectInfo cur9179 = this.objInfo;
            SLObjectInfo root9179 = null;
            SLObjectInfo avatar9179 = null;
            int guard9179 = 0;
            while (cur9179 != null && guard9179 < 64) {
                SLObjectInfo parent9179 =
                        cur9179.getParentObject();
                if (parent9179 == null) {
                    break;
                }
                if (parent9179.isAvatar()) {
                    avatar9179 = parent9179;
                    root9179 = cur9179;
                    break;
                }
                cur9179 = parent9179;
                guard9179++;
            }
            int point9179 = root9179 == null ? -1
                    : root9179.getAttachmentID();
            boolean hudPoint9179 = point9179 >= 1
                    && point9179 < 56
                    && com.lumiyaviewer.lumiya.slproto
                            .avatar.SLAttachmentPoint
                            .attachmentPoints[point9179]
                            != null
                    && com.lumiyaviewer.lumiya.slproto
                            .avatar.SLAttachmentPoint
                            .attachmentPoints[point9179]
                            .getIsHUD();
            if (com.lumiyaviewer.lumiya.render
                    .Perf9179.wornHover9179(z,
                            avatar9179 != null,
                            hudPoint9179)) {
                com.lumiyaviewer.lumiya.render
                        .Perf9179.wornHoverSeen9179++;
                com.lumiyaviewer.lumiya.render.avatar
                        .DrawableAvatar wearer9179 =
                        this.attachedTo;
                if (wearer9179 == null) {
                    wearer9179 = com.lumiyaviewer.lumiya
                            .render.spatial.SpatialIndex
                            .INSTANCE.getInstance()
                            .getDrawableAvatar(
                                    avatar9179);
                }
                float[] base9179 = new float[16];
                float[] out9179 = new float[3];
                if (wearer9179 == null
                        || !wearer9179
                                .getAttachmentPointWorldMatrix(
                                        point9179,
                                        renderContext
                                                .myAviPosition,
                                        base9179)) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9179
                            .wornHoverUnresolved9179++;
                    return;
                }
                com.lumiyaviewer.lumiya.render
                        .Perf9179.composeHover9179(
                                base9179, worldMatrix,
                                out9179);
                f5 = out9179[0];
                f6 = out9179[1];
                f7 = out9179[2];
                com.lumiyaviewer.lumiya.render
                        .Perf9179.wornHoverDrawn9179++;
            } else if (avatar9179 != null
                    && hudPoint9179) {
                /* HUD attachment hover belongs to
                 * the HUD path, never the world
                 * hover loop. */
                return;
            }
        }
        if (z) {
            f2 = f5;
            f3 = f6;
            f4 = f7;
            f = 0.0f;
        } else {
            float f8 = this.objCoordsData[this.objCoordsScale];
            float f9 = this.objCoordsData[this.objCoordsScale + 1];
            float f10 = this.objCoordsData[this.objCoordsScale + 2];
            float max = (Math.max(Math.max(f8, f9), f10) + 0.01f) / 2.0f;
            float f11;
            float f12;
            float f13;
            if (com.lumiyaviewer.lumiya.render.Perf9131
                    .gcEnabled()) {
                /* BUILD 9.134 allocation: hover offset
                 * inlined (identical normVec/mul math,
                 * incl. the <=1e-7 no-normalise arm);
                 * was one LLVector3 per hover prim per
                 * frame. */
                float dx = renderContext.frameCamera.getX() - f5;
                float dy = renderContext.frameCamera.getY() - f6;
                float dz = renderContext.frameCamera.getZ() - f7;
                float len = (float) Math.sqrt(
                        dx * dx + dy * dy + dz * dz);
                if (len > 1.0E-7f) {
                    float inv = 1.0f / len;
                    dx *= inv;
                    dy *= inv;
                    dz *= inv;
                }
                f11 = f5 + dx * max;
                f12 = f6 + dy * max;
                f13 = f7 + dz * max;
                com.lumiyaviewer.lumiya.render.Perf9134
                        .hoverVectorsAvoided++;
            } else {
                LLVector3 vector3 = new LLVector3(renderContext.frameCamera.getX() - f5, renderContext.frameCamera.getY() - f6, renderContext.frameCamera.getZ() - f7);
                vector3.normVec();
                vector3.mul(max);
                f11 = f5 + vector3.getX();
                f12 = f6 + vector3.getY();
                f13 = f7 + vector3.getZ();
            }
            float f14 = f10 / 2.0f;
            f2 = f11;
            f3 = f12;
            f4 = f13;
            f = f14;
        }
        /* BUILD 9.206: HUD hover text that actually
         * reaches the draw (z = HUD path), counted
         * against Perf9206 presence. */
        if (z) {
            com.lumiyaviewer.lumiya.render.Perf9206
                    .hudHoverDrawn9206++;
        }
        drawableHoverText.DrawAtWorld(renderContext, f2, f3, f4, f, z ? renderContext.projectionHUDMatrix : renderContext.projectionMatrix, true, hoverText.getColor());
    }

    public final void DrawIfPicked(RenderContext renderContext, SLObjectInfo objectInfo) {
        boolean prev9203 = renderContext.wornAttachmentPass9203;
        renderContext.wornAttachmentPass9203 = prev9203 || isWorn9203();
        try {
            drawIfPickedImpl9203(renderContext, objectInfo);
        } finally {
            renderContext.wornAttachmentPass9203 = prev9203;
        }
    }

    private final void drawIfPickedImpl9203(RenderContext renderContext, SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        if (this.objInfo == objectInfo) {
            DrawablePrim drawablePrim = this.drawablePrim;
            float[] worldMatrix = this.objInfo.getWorldMatrix();
            PrimFlexibleInfo primFlexibleInfo = this.flexibleInfo;
            if (drawablePrim == null || worldMatrix == null) {
                return;
            }
            float f = this.objCoordsData[this.objCoordsScale];
            float f2 = this.objCoordsData[this.objCoordsScale + 1];
            float f3 = this.objCoordsData[this.objCoordsScale + 2];
            renderContext.glObjWorldPushAndMultMatrixf(worldMatrix, 0);
            if (primFlexibleInfo != null) {
                PrimDrawParams primDrawParams = this.objInfo.getPrimDrawParams();
                Intrinsics.checkNotNull(primDrawParams);
                PrimVolumeParams volumeParams = primDrawParams.getVolumeParams();
                Intrinsics.checkNotNull(volumeParams);
                PrimFlexibleParams primFlexibleParams = volumeParams.FlexiParams;
                Intrinsics.checkNotNull(primFlexibleParams);
                primFlexibleInfo.doFlexibleUpdate(primFlexibleParams, renderContext.objWorldMatrix.getMMatrix(), renderContext.objWorldMatrix.getMTop(), f, f2, f3);
            }
            renderContext.glPushObjectScale$app_debug(f, f2, f3);
            GLES10.glDepthFunc(515);
            drawablePrim.Draw(renderContext, true, primFlexibleInfo, 3, this.objInfo.getTextureAnim());
            GLES10.glDepthFunc(InputDeviceCompat.SOURCE_DPAD);
            renderContext.glPopObjectScale$app_debug();
            renderContext.glObjWorldPopMatrix();
        }
    }

    public final int DrawRigged(RenderContext renderContext, AvatarSkeleton avatarSkeleton, int i) {
        boolean prev9203 = renderContext.wornAttachmentPass9203;
        renderContext.wornAttachmentPass9203 = prev9203 || isWorn9203();
        try {
            return drawRiggedImpl9203(renderContext, avatarSkeleton, i);
        } finally {
            renderContext.wornAttachmentPass9203 = prev9203;
        }
    }

    private final int drawRiggedImpl9203(RenderContext renderContext, AvatarSkeleton avatarSkeleton, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        DrawablePrim drawablePrim = this.drawablePrim;
        if (drawablePrim == null) {
            return 0;
        }
        if ((i & 1) != 0) {
            drawablePrim.UpdateRigged(renderContext, avatarSkeleton);
        }
        if (renderContext.getHasGL20()) {
            return drawablePrim.DrawFast20(renderContext, false, null, i, this.objInfo.getTextureAnim());
        }
        return drawablePrim.Draw(renderContext, false, null, i, this.objInfo.getTextureAnim());
    }

    public final int DrawRigged30(RenderContext renderContext, int i) {
        boolean prev9203 = renderContext.wornAttachmentPass9203;
        renderContext.wornAttachmentPass9203 = prev9203 || isWorn9203();
        try {
            return drawRigged30Impl9203(renderContext, i);
        } finally {
            renderContext.wornAttachmentPass9203 = prev9203;
        }
    }

    private final int drawRigged30Impl9203(RenderContext renderContext, int i) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DrawablePrim drawablePrim = this.drawablePrim;
        if (drawablePrim == null || !drawablePrim.getIsRiggedMesh()) {
            return 0;
        }
        return drawablePrim.DrawRigged30(renderContext, i, this.objInfo.getTextureAnim());
    }

    // BUILD 9.14: record (or move) the wearer claiming this
    // drawable as an attachment. If its rigged prim is already
    // loaded, register with the new wearer immediately -- the
    // resource-ready callback already fired, possibly while
    // attachedTo was null or a previous wearer.
    public final void setAttachedTo(DrawableAvatar wearer) {
        if (this.attachedTo == wearer) {
            return;
        }
        this.attachedTo = wearer;
        if (wearer != null) {
            // BUILD 9.45: worn/HUD prims are LOD-exempt; a
            // drawable tiered down in the world list returns
            // to FULL the moment an attachment path claims
            // it, not at the next draw-list rebuild.
            boolean lodChanged;
            synchronized (this.lodLock) {
                lodChanged = this.lodState.forceFull();
            }
            if (lodChanged) {
                PrimDrawParams params = this.objInfo.getPrimDrawParams();
                if (params != null) {
                    setPrimDrawParams(params, "lod-attach");
                }
            }
        }
        DrawablePrim prim = this.drawablePrim;
        if (wearer != null && prim != null && prim.getIsRiggedMesh()) {
            this.foldNotifiedPrim = prim;
            wearer.onRiggedMeshReady(this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object obj, boolean z) {
        if (obj instanceof DrawablePrim) {
            /* BUILD 9.175: drop a superseded landing
             * (see latestPrimParams9175). The prim
             * carries the params it was built from;
             * a null params stamp (rig-built prims)
             * always lands. */
            if (!primLandingCurrent9175(
                    this.latestPrimParams9175,
                    ((DrawablePrim) obj)
                            .primParams9175())) {
                this.stalePrimLandings9175++;
                Perf9175.stalePrimLandings9175++;
                return;
            }
            /* BUILD 9.109: holder continuity -- the new
             * prim inherits loaded textures + alpha
             * verdicts (equal params) from the prim it
             * replaces, closing the suppressPlaceholder
             * vanish window on material/TE rebuilds. */
            DrawablePrim previous = this.drawablePrim;
            if (previous != null && previous != obj) {
                try {
                    ((DrawablePrim) obj)
                            .inheritHoldersFrom(previous);
                } catch (Throwable ignored) {
                }
            }
            this.drawablePrim = (DrawablePrim) obj;
            DrawableAvatar wearer = this.attachedTo;
            if (wearer == null) {
                return;
            }
            // BUILD 9.14: notify on prim identity change, rigged
            // or not -- a mesh swap under the same drawable
            // changes the fold inputs (overrides/lock/pelvis)
            // without changing set membership, and a swap away
            // from rigged must also refold. Same-prim re-ready
            // (texture/material churn) does not notify.
            if (this.foldNotifiedPrim != obj) {
                this.foldNotifiedPrim = (DrawablePrim) obj;
                wearer.onRiggedMeshReady(this);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.picking.IntersectPickable
    public ObjectIntersectInfo PickObject(RenderContext renderContext, float f, float f2, float f3) {
        char c;
        float[] floats2;
        float[] floats;
        IntersectInfo IntersectRay;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        DrawablePrim drawablePrim = this.drawablePrim;
        float[] worldMatrix = this.objInfo.getWorldMatrix();
        if (drawablePrim == null || worldMatrix == null) {
            return null;
        }
        int[] viewportRect = renderContext.viewportRect;
        float[] floats3 = new float[32];
        float[] floats4 = new float[6];
        float f4 = viewportRect[3] - f2;
        float f5 = this.objCoordsData[this.objCoordsScale];
        float f6 = this.objCoordsData[this.objCoordsScale + 1];
        float f7 = this.objCoordsData[this.objCoordsScale + 2];
        renderContext.glObjWorldPushAndMultMatrixf(worldMatrix, 0);
        if (renderContext.getHasGL20()) {
            Matrix.scaleM(floats3, 0, renderContext.objWorldMatrix.getMMatrix(), renderContext.objWorldMatrix.getMTop(), f5, f6, f7);
            c = 0;
            floats2 = floats4;
            floats = floats3;
            RenderContext.INSTANCE.gluUnProject(f, f4, 0.0f, floats3, 0, renderContext.modelViewMatrix.getMMatrix(), renderContext.modelViewMatrix.getMTop(), viewportRect, 0, floats2, 0);
            RenderContext.INSTANCE.gluUnProject(f, f4, 1.0f, floats, 0, renderContext.modelViewMatrix.getMMatrix(), renderContext.modelViewMatrix.getMTop(), viewportRect, 0, floats2, 3);
        } else {
            c = 0;
            floats2 = floats4;
            floats = floats3;
            Matrix.scaleM(floats, 16, renderContext.objWorldMatrix.getMMatrix(), renderContext.objWorldMatrix.getMTop(), f5, f6, f7);
            Matrix.multiplyMM(floats, 0, renderContext.modelViewMatrix.getMMatrix(), renderContext.modelViewMatrix.getMTop(), floats, 16);
            MatrixStack activeProjectionMatrix = renderContext.getActiveProjectionMatrix();
            if (activeProjectionMatrix != null) {
                RenderContext.INSTANCE.gluUnProject(f, f4, 0.0f, floats, 0, activeProjectionMatrix.getMMatrix(), activeProjectionMatrix.getMTop(), viewportRect, 0, floats2, 0);
                RenderContext.INSTANCE.gluUnProject(f, f4, 1.0f, floats, 0, activeProjectionMatrix.getMMatrix(), activeProjectionMatrix.getMTop(), viewportRect, 0, floats2, 3);
            }
        }
        renderContext.glObjWorldPopMatrix();
        LLVector3 vector3 = new LLVector3(floats2[c], floats2[1], floats2[2]);
        LLVector3 vector33 = new LLVector3(floats2[3], floats2[4], floats2[5]);
        boolean z = false;
        LLVector3[] vertices = CollisionBox.INSTANCE.getInstance().vertices;
        for (int i = 0; i < 12; i++) {
            if (GLRayTrace.INSTANCE.intersect_RayTriangle(vector3, vector33, vertices, i * 3) != null) {
                z = true;
                break;
            }
        }
        if (!z || (IntersectRay = drawablePrim.IntersectRay(vector3, vector33)) == null) {
            return null;
        }
        float intersectionDepth = GLRayTrace.INSTANCE.getIntersectionDepth(renderContext, IntersectRay.intersectPoint, floats);
        if (intersectionDepth < f3) {
            return null;
        }
        return new ObjectIntersectInfo(IntersectRay, this.objInfo, intersectionDepth);
    }

    public final void TestOcclusion(RenderContext renderContext, float[] floats) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(floats, "floats");
        float[] worldMatrix = this.objInfo.getWorldMatrix();
        if (worldMatrix == null) {
            return;
        }
        if (this.occlusionQuery == null) {
            this.occlusionQuery = new GLQuery(renderContext.getGlResourceManager());
        }
        if (this.isInvisible && this.invisibleFrames <= 10) {
            this.invisibleFrames++;
            return;
        }
        GLQuery gLQuery = this.occlusionQuery;
        Intrinsics.checkNotNull(gLQuery);
        GLQuery.OcclusionQueryResult occlusionQueryResult = gLQuery.getQueryResultState();
        if (occlusionQueryResult == GLQuery.OcclusionQueryResult.Invisible) {
            this.invisibleFrames = 0;
            if (!this.isInvisible) {
                this.invisibleCount++;
                if (this.invisibleCount > 10) {
                    int checkFrustrumOcclusion = OpenJPEG.INSTANCE.checkFrustrumOcclusion(floats, worldMatrix, this.objCoordsData[this.objCoordsScale], this.objCoordsData[this.objCoordsScale + 1], this.objCoordsData[this.objCoordsScale + 2]);
                    if (checkFrustrumOcclusion == 0) {
                        this.invisibleCount = 0;
                    } else {
                        Debug.Printf("Occlusion: object seriously invisible %s (frustrumTest %d)", this, Integer.valueOf(checkFrustrumOcclusion));
                        this.isInvisible = true;
                    }
                }
            }
        } else if (occlusionQueryResult == GLQuery.OcclusionQueryResult.Visible) {
            this.invisibleCount = 0;
            if (this.isInvisible) {
                Debug.Printf("Occlusion: object visible again %s", this);
                this.isInvisible = false;
            }
        }
        GLQuery gLQuery2 = this.occlusionQuery;
        Intrinsics.checkNotNull(gLQuery2);
        if (gLQuery2.getIsQueryRunningState()) {
            return;
        }
        float f = this.objCoordsData[this.objCoordsScale] * 1.001f;
        float f2 = this.objCoordsData[this.objCoordsScale + 1] * 1.001f;
        float f3 = this.objCoordsData[this.objCoordsScale + 2] * 1.001f;
        renderContext.glObjWorldPushAndMultMatrixf(worldMatrix, 0);
        renderContext.glPushObjectScale$app_debug(f, f2, f3);
        BoundingBox boundingBox = renderContext.getBoundingBox();
        Intrinsics.checkNotNull(boundingBox);
        GLQuery gLQuery3 = this.occlusionQuery;
        Intrinsics.checkNotNull(gLQuery3);
        boundingBox.OcclusionQuery(renderContext, gLQuery3);
        renderContext.glPopObjectScale$app_debug();
        renderContext.glObjWorldPopMatrix();
    }

    /* JADX INFO: renamed from: getObjectInfo, reason: from getter */
    public final SLObjectInfo getObjInfo() {
        return this.objInfo;
    }

    public final boolean hasExtendedBones() {
        DrawablePrim drawablePrim = this.drawablePrim;
        if (drawablePrim != null) {
            return drawablePrim.hasExtendedBones();
        }
        return false;
    }

    // ANIMESH (unified4): bind-shape matrix of this object's mesh, or
    // null when unrigged / not loaded yet.
    public final float[] getBindShapeMatrix() {
        DrawablePrim drawablePrim = this.drawablePrim;
        if (drawablePrim != null) {
            return drawablePrim.getBindShapeMatrix();
        }
        return null;
    }



    public final boolean isRiggedMesh() {
        DrawablePrim drawablePrim = this.drawablePrim;
        if (drawablePrim != null) {
            return drawablePrim.getIsRiggedMesh();
        }
        return false;
    }

    public final void setHoverText(@Nullable HoverText hoverText) {
        if (Objects.equal(this.hoverText, hoverText)) {
            return;
        }
        if (hoverText == null) {
            this.drawableHoverText = null;
        } else if (!hoverText.sameText(this.hoverText)) {
            this.drawableHoverText = new DrawableHoverText(this.drawableStore.textTextureCache, hoverText.getTextValue(), 0);
        }
        this.hoverText = hoverText;
    }

    /* BUILD 9.45: the tier guard -- every exemption in one
     * place, re-checked on both the draw-list decision
     * path and the params-change path, so a prim that
     * becomes exempt (media arrives, flexi set, linkset
     * flagged animated, mesh asset turns out rigged) can
     * never be requested below FULL. Rigged-ness is never
     * guessed: a mesh tiers only once GeometryCache has
     * recorded its asset as known non-rigged. */
    private int guardTier(int tier, PrimDrawParams params) {
        if (tier == LodTier.FULL || params == null) {
            return LodTier.FULL;
        }
        if (!GlobalOptions.INSTANCE.getInstance().dynamicLodEnabled) {
            return LodTier.FULL;
        }
        if (this.attachedTo != null
                || this.objInfo.getIsAttachment()
                || this.objInfo.isAnimatedLinkset()
                || this.objInfo.hasMediaFace()
                || this.objInfo.getHoverText() != null
                || this.objInfo.particleData != null) {
            return LodTier.FULL;
        }
        PrimVolumeParams volume = params.getVolumeParams();
        if (volume == null || volume.isFlexible()) {
            return LodTier.FULL;
        }
        if (volume.isMesh()
                && !GeometryCache.isKnownNonRiggedMesh(volume.SculptID)) {
            return LodTier.FULL;
        }
        return tier;
    }

    /* BUILD 9.45: feed the draw-list rebuild's raw tier
     * decision through hysteresis; on an applied-tier
     * change, re-request the current params under the new
     * wrapper key. Requesting never nulls drawablePrim,
     * so the old tier keeps drawing until the new one
     * lands, and ResourceMemoryCache's stale-landing
     * guards order rapid tier changes. */
    public final void applyLodTier(int rawTier, float tan, long nowMs) {
        PrimDrawParams params = this.objInfo.getPrimDrawParams();
        int effective = guardTier(rawTier, params);
        boolean initialDirect = false;
        if (params != null && params.getVolumeParams() != null) {
            PrimVolumeParams volume = params.getVolumeParams();
            initialDirect = !volume.isMesh()
                    || GeometryCache.isKnownNonRiggedMesh(volume.SculptID);
        }
        boolean changed;
        synchronized (this.lodLock) {
            changed = this.lodState.update(effective, tan, nowMs,
                    initialDirect);
        }
        if (changed && params != null) {
            setPrimDrawParams(params, "lod");
        }
    }

    public static /* synthetic */ void setPrimDrawParams$default(DrawableObject drawableObject, PrimDrawParams primDrawParams, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            str = "full";
        }
        drawableObject.setPrimDrawParams(primDrawParams, str);
    }

    public final void setPrimDrawParams(PrimDrawParams primDrawParams, String callerTag) {
        Intrinsics.checkNotNullParameter(callerTag, "callerTag");
        PrimDrawParams params = primDrawParams;
        if (params != null) {
            AvatarBakes bakes = resolveWearerBakes();
            this.resolvedBakes = bakes;
            if (bakes != null) {
                params = params.withBakes(bakes);
            }
        }
        PrimCache primCache = this.drawableStore.primCache;
        Intrinsics.checkNotNull(params);
        // BUILD 9.45: request under the applied tier's
        // wrapper key. The guard re-runs here so a params
        // change that makes this prim exempt syncs the
        // state back to FULL instead of requesting low.
        int tier;
        synchronized (this.lodLock) {
            tier = guardTier(this.lodState.tier(), params);
            if (tier != this.lodState.tier()) {
                this.lodState.forceFull();
            }
        }
        this.latestPrimParams9175 = params;
        primCache.RequestResource(new PrimCache.Key(params, tier), this);
        PrimVolumeParams volumeParams = params.getVolumeParams();
        Intrinsics.checkNotNull(volumeParams);
        if (volumeParams.isFlexible()) {
            this.flexibleInfo = new PrimFlexibleInfo();
        } else {
            this.flexibleInfo = null;
        }
    }

    /* BUILD 7.6 (F1): drop this object's cached DrawablePrim for
     * the given params, under exactly the bakes-applied key
     * setPrimDrawParams requests with, so the next request
     * rebuilds the drawable instead of serving the stale one.
     * Used by SLObjectInfo when a material-only params change
     * arrives: PrimDrawParams.equals ignores faceMaterials, so
     * the cached entry is keyed equal to the new params and
     * would otherwise be served forever. */
    public final void invalidatePrimCacheEntry(PrimDrawParams primDrawParams) {
        if (primDrawParams == null) {
            return;
        }
        PrimDrawParams params = primDrawParams;
        AvatarBakes bakes = resolveWearerBakes();
        if (bakes != null) {
            params = params.withBakes(bakes);
        }
        // BUILD 9.45: drop every tier's cached prim, or a
        // later tier switch would resurrect the stale
        // material state this invalidation exists to kill.
        for (int tier = LodTier.FULL; tier <= LodTier.LOW; tier++) {
            this.drawableStore.primCache.InvalidateCachedResult(
                    new PrimCache.Key(params, tier));
        }
    }

}
