package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.GLES11;
import android.opengl.GLES20;
import android.opengl.Matrix;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.picking.CollisionBox;
import com.lumiyaviewer.lumiya.render.picking.GLRayTrace;
import com.lumiyaviewer.lumiya.render.picking.IntersectInfo;
import com.lumiyaviewer.lumiya.render.picking.IntersectPickable;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.render.shaders.AvatarProgram;
import com.lumiyaviewer.lumiya.render.spatial.DrawEntryList;
import com.lumiyaviewer.lumiya.render.spatial.DrawListEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.render.spatial.FrustrumPlanes;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.BakesOnMesh;
import com.lumiyaviewer.lumiya.slproto.avatar.MeshIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarPhysics;
import com.lumiyaviewer.lumiya.slproto.avatar.HoverHeight;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLBaseAvatar;
import com.lumiyaviewer.lumiya.slproto.avatar.SLPolyMesh;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.AvatarBakes;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.utils.IdentityMatrix;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.ArrayIteratorKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableAvatar.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000ª\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u001e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003B=\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u0007\u0012\u0014\u0010\u000b\u001a\u0010\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\r\u0018\u00010\f¢\u0006\u0002\u0010\u000eJ\u000e\u0010T\u001a\u00020U2\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010V\u001a\u00020U2\u0006\u0010W\u001a\u00020\rJ\u000e\u0010X\u001a\u00020U2\u0006\u0010Y\u001a\u00020ZJ\u0010\u0010[\u001a\u00020U2\u0006\u0010Y\u001a\u00020ZH\u0016J\u000e\u0010\\\u001a\u00020\u00172\u0006\u0010\u0006\u001a\u00020\u0007J*\u0010]\u001a\u0004\u0018\u00010^2\u0006\u0010Y\u001a\u00020Z2\u0006\u0010_\u001a\u00020A2\u0006\u0010`\u001a\u00020A2\u0006\u0010a\u001a\u00020AH\u0016J\u0006\u0010b\u001a\u00020UJ8\u0010c\u001a\u00020U2\u0006\u0010Y\u001a\u00020Z2\b\u0010d\u001a\u0004\u0018\u00010e2\u0006\u0010f\u001a\u00020A2\u0006\u0010g\u001a\u00020A2\u0006\u0010h\u001a\u00020A2\u0006\u0010i\u001a\u00020\u0017J\u000e\u0010j\u001a\u00020U2\u0006\u0010k\u001a\u00020:J\u000e\u0010l\u001a\u00020U2\u0006\u0010m\u001a\u00020nJ\u0010\u0010o\u001a\u00020\u00172\u0006\u0010p\u001a\u00020OH\u0002J$\u0010q\u001a\u00020U2\f\u0010r\u001a\b\u0012\u0004\u0012\u00020t0s2\f\u0010u\u001a\b\u0012\u0004\u0012\u00020v0\u001eH\u0002J\b\u0010w\u001a\u00020UH\u0002J\u0010\u0010x\u001a\u00020U2\u0006\u0010Y\u001a\u00020ZH\u0002J\u0016\u0010y\u001a\u00020U2\u0006\u0010Y\u001a\u00020Z2\u0006\u0010z\u001a\u00020=J\b\u0010{\u001a\u00020HH\u0002J\u0018\u0010|\u001a\u00020U2\u0006\u0010Y\u001a\u00020Z2\u0006\u0010}\u001a\u00020=H\u0002J\u0010\u0010~\u001a\u00020U2\u0006\u0010\u007f\u001a\u00020\u001fH\u0016J\u0010\u0010\u0080\u0001\u001a\u00020U2\u0007\u0010\u0081\u0001\u001a\u00020EJ\t\u0010\u0082\u0001\u001a\u00020UH\u0002J\t\u0010\u0083\u0001\u001a\u00020UH\u0002J\t\u0010\u0084\u0001\u001a\u00020UH\u0002J \u0010\u0085\u0001\u001a\u0002082\u000e\u0010\u0086\u0001\u001a\t\u0012\u0004\u0012\u00020\r0\u0087\u00012\u0007\u0010\u0088\u0001\u001a\u00020\u0017J\u0010\u0010\u0089\u0001\u001a\u00020U2\u0007\u0010\u008a\u0001\u001a\u000208J1\u0010\u008b\u0001\u001a\u00020U2\u0007\u0010\u008c\u0001\u001a\u00020t2\u0014\u0010\u008d\u0001\u001a\u000f\u0012\u0004\u0012\u000208\u0012\u0004\u0012\u00020E0\u008e\u00012\u0007\u0010\u008f\u0001\u001a\u000208H\u0002J\u0007\u0010\u0090\u0001\u001a\u00020UJ\t\u0010\u0091\u0001\u001a\u00020UH\u0002J\u0007\u0010\u0092\u0001\u001a\u00020UR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00150\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\u001a\u001a\u0004\u0018\u00010\u00192\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0010\u0010\n\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001f0\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\"X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010(\u001a\u0004\u0018\u00010'2\b\u0010\u0018\u001a\u0004\u0018\u00010'@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b)\u0010*R\u0010\u0010+\u001a\u0004\u0018\u00010,X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010-\u001a\b\u0012\u0004\u0012\u00020/0.X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u00100\u001a\u00020\u0017X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b0\u00101\"\u0004\b2\u00103R\u000e\u00104\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u000206X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00107\u001a\u000208X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00109\u001a\u0004\u0018\u00010:X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010;\u001a\u000206X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010<\u001a\u00020=X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010>\u001a\u000e\u0012\u0004\u0012\u00020/\u0012\u0004\u0012\u00020?0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020AX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010B\u001a\u00020AX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010C\u001a\u00020AX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010D\u001a\b\u0012\u0004\u0012\u00020E0\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010F\u001a\u00020\"X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010G\u001a\u0004\u0018\u00010HX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010I\u001a\u0004\u0018\u00010:X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010J\u001a\u00020KX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010L\u001a\u00020MX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010N\u001a\u0004\u0018\u00010OX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010P\u001a\u00020KX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010Q\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010O0RX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010S\u001a\u00020\u0017X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0093\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "Lcom/lumiyaviewer/lumiya/render/picking/IntersectPickable;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList$EntryRemovalListener;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "uuid", "Ljava/util/UUID;", "objectAvatarInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "avatarUUID", "initialAnimations", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "(Lcom/lumiyaviewer/lumiya/render/DrawableStore;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;Ljava/util/UUID;Ljava/util/Map;)V", "animationLock", "", "animationSkeletonData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSkeletonData;", "animations", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationState;", "animationsInitialized", "", "<set-?>", "Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "avatarBakes", "getAvatarBakes", "()Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "deadAttachmentsList", "", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "deadAttachmentsLock", "displayedHUDid", "Ljava/util/concurrent/atomic/AtomicInteger;", "drawableAttachmentList", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAttachments;", "drawableAttachments", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList;", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHUD;", "drawableHUD", "getDrawableHUD", "()Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHUD;", "headPosition", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "hiddenParts", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "isFocalAvatar", "()Z", "setFocalAvatar", "(Z)V", "jointMatrixUpdated", "lastAnimationUpdateTimeMs", "", "lastBuiltRiggedVersion", "", "lastBuiltShapeParams", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams;", "lastWatchdogMs", "localAviWorldMatrix", "", "parts", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarPart;", "pelvisTranslateX", "", "pelvisTranslateY", "pelvisTranslateZ", "riggedMeshes", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "riggedMeshesVersion", "runningAnimations", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationList;", "shapeParams", "shapeParamsUpdate", "Ljava/lang/Runnable;", "shapeUpdatePending", "Ljava/util/concurrent/atomic/AtomicBoolean;", "skeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "updateAttachmentsRunnable", "updatedSkeleton", "Ljava/util/concurrent/atomic/AtomicReference;", "wasOffscreen", "AnimationRemove", "", "AnimationUpdate", "animationSequenceInfo", "Draw", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "DrawNameTag", "IsAnimationStopped", "PickObject", "Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "x", "y", "minDepth", "RunAnimations", "RunAnimationsThrottled", "frustrumPlanes", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumPlanes;", "cameraX", "cameraY", "cameraZ", "isFocal", "UpdateShapeParams", "avatarShapeParams", "UpdateTextures", "avatarTextures", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarTextures;", "animate", "avatarSkeleton", "collectUsedBakedFaces", "node", "Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "out", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "doShapeParamsUpdate", "drawParts", "getBoundingBox", "outBox", "getRunningAnimations", "glPrepare", "jointMatrix", "onEntryRemovalRequested", "drawListEntry", "onRiggedMeshReady", "drawableObject", "processUpdateAttachments", "refreshPartVisibility", "requestShapeParamsUpdate", "resyncAnimations", "infos", "", "forceRetry", "setDisplayedHUDid", "id", "updateAttachmentParts", "objectInfo", "multimap", "Lcom/google/common/collect/Multimap;", "attachmentPoint", "updateAttachments", "updateRiggedMeshes", "updateRunningAnimations", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableAvatar extends DrawableAvatarStub implements IntersectPickable, DrawEntryList.EntryRemovalListener {
    private final Object animationLock;
    private final AnimationSkeletonData animationSkeletonData;
    private final Map<UUID, AvatarAnimationState> animations;
    private volatile boolean animationsInitialized;
    private volatile AvatarBakes avatarBakes;
    private final UUID avatarUUID;
    private final Set<DrawListEntry> deadAttachmentsList;
    private final Object deadAttachmentsLock;
    private final AtomicInteger displayedHUDid;
    private volatile DrawableAttachments drawableAttachmentList;
    private final DrawEntryList drawableAttachments;
    private volatile DrawableHUD drawableHUD;
    private LLVector3 headPosition;
    private volatile Set<? extends MeshIndex> hiddenParts;
    private volatile boolean isFocalAvatar;
    /* BUILD 9.108: Firestorm distance tier assigned at
     * draw-list build (AvatarDistancePolicy). Simplified
     * draws system body only -- no worn linksets (mesh
     * body and clothes included), no glow/shadow
     * attachment passes -- at a throttled animation
     * period. BUILD 9.114: policy assigns simplified
     * only beyond 20 m from self (22 m incumbent exit),
     * so this naked-system-body tier never renders a
     * near avatar. Rank/distance/complexity are the
     * assignment inputs, kept for the dev scan. */
    private volatile int distanceTier =
            AvatarDistancePolicy.TIER_FULL;
    private volatile int distanceRank;
    /* BUILD 9.122: non-impostor cap at assignment
     * (refresh rank bands) + impostor snapshot state.
     * GL ids are render-thread confined; contextId
     * detects EGL recreation (stale ids are dropped,
     * never deleted into a dead context). */
    private volatile int distanceCap =
            AvatarDistancePolicy.DEFAULT_NON_IMPOSTORS;
    private int impostorFbo;
    private int impostorTex;
    private int impostorDepthRb;
    private int impostorTexW;
    private int impostorTexH;
    private long impostorLastCaptureFrame = -1L;
    private int impostorContextId;
    private boolean impostorFailed;
    private final float[] impostorCaptureDir =
            new float[3];
    private float impostorCaptureDist;
    /* BUILD 9.141: texture set changed -- force
     * the clothed impostor snapshot to recapture
     * on next draw instead of waiting out the
     * 32/48/64-frame cadence, so another avatar's
     * outfit/skin change shows at impostor
     * distance immediately. */
    public volatile boolean impostorTexStale9141;
    /* BUILD 9.142: quality-settings signature the
     * live snapshot was captured under; a change
     * forces recapture next draw (live settings). */
    private int impostorQualitySig9142 =
            Integer.MIN_VALUE;
    /* BUILD 9.143: refresh period chosen for the
     * pending capture (scan) + distance at which
     * the live snapshot size was chosen, for
     * size-change hysteresis (hovering on a
     * resolution-step boundary must not realloc
     * the FBO every fast close-range refresh). */
    private int impostorPeriod9143;
    private float impostorSizeDist9143;
    public volatile long impostorCaptures;
    public volatile long impostorBillboards;
    public volatile long impostorFallbacks;
    /* BUILD 9.172 change-gated capture state.
     * poseVersion9172 bumps on every skeleton
     * compose in RunAnimations (animating =
     * version moves = never skipped). The
     * captured* fields record every tracked
     * snapshot input at capture time; a due
     * recapture skips only when all still
     * match (Perf9172.decide9172). */
    private volatile long poseVersion9172;
    private long capturedPoseVersion9172 = -1L;
    private Object capturedSkeleton9172;
    private int capturedRiggedVersion9172 =
            Integer.MIN_VALUE;
    private Object capturedAttachList9172;
    private Object capturedHiddenParts9172;
    private Object capturedPreset9172;
    private int capturedLightCount9172 =
            Integer.MIN_VALUE;
    private boolean capturedShadow9172;
    private boolean capturedUnderWater9172;
    private float capturedRectW9172;
    private float capturedRectH9172;
    /* Next frame the gate re-evaluates after a
     * counted skip (one counted skip per period
     * window; between checks the billboard just
     * draws, unless an angle/quality/texture
     * trigger fires or the toggle goes OFF). */
    private long gateNextCheck9172;
    private volatile float distanceM;
    /* BUILD 9.192 Phase 4 tier hysteresis. */
    private int phase4Tier9192;
    private int phase4Candidate9192 = -1;
    private long phase4CandidateSince9192;
    private volatile double pixelArea;
    private volatile long complexityEstimate;
    private boolean jointMatrixUpdated;
    private long lastAnimationUpdateTimeMs;
    private int lastBuiltRiggedVersion;
    private AvatarShapeParams lastBuiltShapeParams;
    private long lastWatchdogMs;
    private final float[] localAviWorldMatrix;
    // BUILD 9.41: scratch for getAttachmentPointWorldMatrix
    // (render thread only, like the draw path).
    private float[] attachmentWorldScratch;
    private final Map<MeshIndex, DrawableAvatarPart> parts;
    private float pelvisTranslateX;
    private float pelvisTranslateY;
    private float pelvisTranslateZ;
    private final Set<DrawableObject> riggedMeshes;
    private final AtomicInteger riggedMeshesVersion;
    private volatile AvatarAnimationList runningAnimations;
    private volatile AvatarShapeParams shapeParams;
    private final Runnable shapeParamsUpdate;
    private final AtomicBoolean shapeUpdatePending;
    private volatile AvatarSkeleton skeleton;
    private final Runnable updateAttachmentsRunnable;
    // BUILD 9.14: field-held Reset Skeleton task + pending latch.
    // PrimComputeExecutor runs over WeakQueue (WeakHashMap sets);
    // the 9.7 inline anonymous Runnable had no strong owner and
    // could be GC-collected while queued behind a busy
    // PrimCompute thread -- Reset Skeleton silently never ran
    // (the build-52 never-build mechanism). Same pattern as
    // shapeParamsUpdate / updateAttachmentsRunnable above.
    private final Runnable resetSkeletonTask;
    private final AtomicBoolean resetSkeletonPending;
    private final AtomicReference<AvatarSkeleton> updatedSkeleton;
    private boolean wasOffscreen;
    /* BUILD 9.77: avatar physics integrator, owned here so
     * it survives skeleton swaps and never exists for
     * control avatars / animated linksets. physicsWorld is
     * the avatar world matrix captured in
     * RunAnimationsThrottled (RunAnimations has no
     * RenderContext); physicsWake marks world-transform
     * movement a settled remote avatar must step for;
     * physicsDiscontinuity (offscreen re-entry, seat/parent
     * change, skeleton swap) resets the integrator. */
    private final AvatarPhysics physics = new AvatarPhysics();
    private final float[] physicsWorld = new float[16];
    private boolean physicsWorldValid;
    private int physicsParentID;
    private boolean physicsWake;
    private boolean physicsDiscontinuity;
    private long physicsLastMs;
    private float physicsLastStrength = -1f;
    /* BUILD 9.81: physics scratch, reused per tick. */
    private final float[] physicsChestPos = new float[3];
    private final float[] physicsChestRot = new float[9];
    private final float[] physicsPelvisPos = new float[3];
    private final float[] physicsPelvisRot = new float[9];
    private final float[] physicsOffsetsBefore = new float[12];

    /* JADX INFO: compiled from: DrawableAvatar.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[MeshIndex.values().length];
            try {
                iArr[MeshIndex.MESH_ID_EYEBALL_LEFT.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[MeshIndex.MESH_ID_EYEBALL_RIGHT.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DrawableAvatar(DrawableStore drawableStore, UUID uuid, SLObjectAvatarInfo objectAvatarInfo, UUID avatarUUID, Map<UUID, AnimationSequenceInfo> map) {
        super(drawableStore, uuid, objectAvatarInfo);
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(objectAvatarInfo, "objectAvatarInfo");
        this.avatarUUID = avatarUUID;
        this.wasOffscreen = true;
        this.animationLock = new Object();
        this.hiddenParts = SetsKt.emptySet();
        this.animationSkeletonData = new AnimationSkeletonData();
        this.animations = new HashMap();
        Set<DrawListEntry> setNewSetFromMap = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.deadAttachmentsList = setNewSetFromMap;
        this.deadAttachmentsLock = new Object();
        this.displayedHUDid = new AtomicInteger();
        this.drawableAttachmentList = new DrawableAttachments();
        this.drawableAttachments = new DrawEntryList(this);
        this.localAviWorldMatrix = new float[16];
        Set<DrawableObject> setNewSetFromMap2 = Collections.newSetFromMap(new ConcurrentHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap2, "newSetFromMap(...)");
        this.riggedMeshes = setNewSetFromMap2;
        this.shapeParamsUpdate = new Runnable() { // from class: com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                DrawableAvatar.shapeParamsUpdate$lambda$0(DrawableAvatar.this);
            }
        };
        this.shapeUpdatePending = new AtomicBoolean(false);
        this.riggedMeshesVersion = new AtomicInteger(0);
        this.lastBuiltRiggedVersion = -1;
        this.updateAttachmentsRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                DrawableAvatar.updateAttachmentsRunnable$lambda$1(DrawableAvatar.this);
            }
        };
        this.resetSkeletonPending = new AtomicBoolean(false);
        this.resetSkeletonTask = new Runnable() {
            @Override // java.lang.Runnable
            public final void run() {
                DrawableAvatar.this.resetSkeletonPending.set(false);
                try {
                    DrawableAvatar.this.processUpdateAttachments();
                    DrawableAvatar.this.lastBuiltShapeParams = null;
                    DrawableAvatar.this.lastBuiltRiggedVersion = -1;
                    DrawableAvatar.this.doShapeParamsUpdate();
                } catch (Exception e) {
                    // BUILD 9.15: a reset failure must not kill
                    // the PrimCompute worker for every later
                    // shape/attachment update.
                    com.lumiyaviewer.lumiya.Debug.Warning(e);
                }
                AvatarSkeleton skel =
                        DrawableAvatar.this.updatedSkeleton.get();
                if (skel == null) {
                    skel = DrawableAvatar.this.skeleton;
                }
                if (skel != null) {
                    skel.setForceAnimate();
                }
            }
        };
        this.updatedSkeleton = new AtomicReference<>(null);
        SLBaseAvatar baseAvatar = SLBaseAvatar.INSTANCE.getInstance();
        EnumMap partsMap = new EnumMap(MeshIndex.class);
        for (MeshIndex meshIndex : MeshIndex.VALUES) {
            SLBaseAvatar.MeshEntry entry = baseAvatar.getMeshEntry(meshIndex);
            Intrinsics.checkNotNull(entry);
            UUID uuid2 = this.avatarUUID;
            Intrinsics.checkNotNull(uuid2);
            AvatarTextureFaceIndex avatarTextureFaceIndex = entry.textureFaceIndex;
            SLPolyMesh sLPolyMesh = entry.polyMesh;
            Intrinsics.checkNotNull(sLPolyMesh);
            partsMap.put(meshIndex, new DrawableAvatarPart(uuid2, avatarTextureFaceIndex, sLPolyMesh, drawableStore.hasGL20));
        }
        this.parts = partsMap;
        synchronized (this.animationLock) {
            if (map != null) {
                for (AnimationSequenceInfo seqInfo : map.values()) {
                    this.animations.put(seqInfo.animationID, new AvatarAnimationState(seqInfo, this));
                }
            }
            this.animationsInitialized = true;
            updateRunningAnimations();
            Unit unit = Unit.INSTANCE;
        }
        updateAttachments();
    }

    /* JADX INFO: renamed from: isFocalAvatar, reason: from getter */
    public final boolean getIsFocalAvatar() {
        return this.isFocalAvatar;
    }

    public final void setFocalAvatar(boolean z) {
        this.isFocalAvatar = z;
    }

    /* BUILD 9.108: distance-tier assignment from the
     * draw-list build. Self is pinned full by policy;
     * this setter also refuses to simplify self so no
     * caller bug can strip the own avatar. */
    public final void setDistanceTier(int tier, int rank,
            float distM, double area, long complexity) {
        this.distanceTier = this.avatarObject
                .getIsMyAvatarField()
                ? AvatarDistancePolicy.TIER_FULL : tier;
        this.distanceRank = rank;
        this.distanceM = distM;
        this.pixelArea = area;
        this.complexityEstimate = complexity;
    }

    public final int getDistanceTier() {
        return this.distanceTier;
    }

    public final void setDistanceCap(int cap) {
        this.distanceCap = Math.max(1, cap);
    }

    public final boolean isImpostorTier() {
        return this.distanceTier
                == AvatarDistancePolicy.TIER_IMPOSTOR
                && !this.avatarObject.getIsMyAvatarField();
    }

    public final boolean isSimplifiedTier() {
        return this.distanceTier
                == AvatarDistancePolicy.TIER_SIMPLIFIED
                && !this.avatarObject.getIsMyAvatarField();
    }

    public final int getDistanceRank() {
        return this.distanceRank;
    }

    public final float getDistanceM() {
        return this.distanceM;
    }

    public final double getPixelArea() {
        return this.pixelArea;
    }

    public final long getComplexityEstimate() {
        return this.complexityEstimate;
    }

    /* BUILD 9.108: worn submission counts for the
     * complexity estimate + dev scan. Cached by the
     * caller per rebuild; this walk is outfit-sized,
     * not per-frame. Faces from TE face masks. */
    public final int[] wornCounts() {
        final int[] counts = new int[3];
        this.drawableAttachmentList.forEachObject(obj -> {
            counts[0]++;
            try {
                PrimDrawParams params = obj.getObjInfo() == null
                        ? null
                        : obj.getObjInfo().getPrimDrawParams();
                if (params != null
                        && params.getTextures() != null) {
                    counts[1] += Long.bitCount(params
                            .getTextures().getFaceMask());
                }
            } catch (Throwable ignored) {
            }
        });
        counts[2] = this.riggedMeshes.size();
        return counts;
    }

    public final long computeComplexityEstimate() {
        int[] c = wornCounts();
        long est = AvatarDistancePolicy
                .complexityEstimate(c[0], c[1], c[2]);
        this.complexityEstimate = est;
        return est;
    }

    public final AvatarBakes getAvatarBakes() {
        return this.avatarBakes;
    }

    // ANIMESH (unified4): read-only access to the current skeleton,
    // used by a control avatar whose root volume is attached to this
    // avatar (Firestorm's attached matchVolumeTransform branch reads
    // the host's attachment point world transform). Additive only.
    public final AvatarSkeleton getSkeleton() {
        return this.skeleton;
    }

    /* BUILD 9.41: attachment point world matrix for particle
     * sources on worn emitters -- exactly the composition
     * drawParts + DrawableAttachments draw with:
     * avatarWorld x pelvisTranslate x attachmentMatrix.
     * avatarWorld mirrors DrawableAvatarStub.getWorldMatrix
     * without its per-call allocation: own avatar unseated
     * translates by myAviPosition and multiplies the rotation
     * inverse; otherwise the maintained avatarObject world
     * matrix is copied. Returns false (caller falls back) when
     * the skeleton or the point's attachment matrix is not
     * built yet, or no avatar world matrix exists. */
    public final boolean getAttachmentPointWorldMatrix(int pointID,
            LLVector3 myAviPosition, float[] out) {
        AvatarSkeleton avatarSkeleton = this.skeleton;
        if (avatarSkeleton == null || out == null || out.length < 16) {
            return false;
        }
        float[] attachmentMatrix =
                avatarSkeleton.getAttachmentMatrix$app_debug(pointID);
        if (attachmentMatrix == null
                || avatarSkeleton.getRootBone() == null) {
            return false;
        }
        if (this.attachmentWorldScratch == null) {
            this.attachmentWorldScratch = new float[16];
        }
        if (this.avatarObject.getIsMyAvatarField()
                && this.avatarObject.getParentID() == 0
                && myAviPosition != null) {
            LLQuaternion rotation = this.avatarObject.getRotation();
            if (rotation == null) {
                return false;
            }
            Matrix.setIdentityM(out, 0);
            Matrix.translateM(out, 0, myAviPosition.getX(),
                    myAviPosition.getY(), myAviPosition.getZ());
            Matrix.multiplyMM(this.attachmentWorldScratch, 0, out, 0,
                    rotation.getInverseMatrix(), 0);
            System.arraycopy(this.attachmentWorldScratch, 0, out, 0, 16);
        } else {
            float[] avatarWorld = this.avatarObject.getWorldMatrix();
            if (avatarWorld == null) {
                return false;
            }
            System.arraycopy(avatarWorld, 0, out, 0, 16);
        }
        computePelvisTranslate(avatarSkeleton);
        Matrix.translateM(out, 0, this.pelvisTranslateX,
                this.pelvisTranslateY, this.pelvisTranslateZ);
        Matrix.multiplyMM(this.attachmentWorldScratch, 0, out, 0,
                attachmentMatrix, 0);
        System.arraycopy(this.attachmentWorldScratch, 0, out, 0, 16);
        return true;
    }

    /* BUILD 9.41: pelvis translate shared by drawParts and
     * getAttachmentPointWorldMatrix -- one formula, so the
     * particle source sits where the attachment is drawn. */
    private void computePelvisTranslate(AvatarSkeleton avatarSkeleton) {
        float pelvisToFoot;
        boolean parented = this.avatarObject.getParentID() != 0;
        if (!parented) {
            pelvisToFoot = ((-avatarSkeleton.getBodySize()) / 2.0f) + avatarSkeleton.getPelvisToFoot() + avatarSkeleton.getPelvisOffset();
        } else {
            pelvisToFoot = 0.0f;
        }
        /* BUILD 9.99: Firestorm hover terms (shape Hover
         * weight + per-account hover offset, metres of
         * root Z; seated on an object, offset only).
         * Same number, same visual height. Worn
         * attachments and the name tag compose through
         * this translate, so they follow; control
         * avatars / animated linksets have their own
         * compose and never read the registry. */
        pelvisToFoot += HoverHeight.composeTermZ(
                this.avatarUUID, parented);
        SLSkeletonBone rootBone = avatarSkeleton.getRootBone();
        Intrinsics.checkNotNull(rootBone);
        this.pelvisTranslateX = -rootBone.getPositionX();
        SLSkeletonBone rootBone2 = avatarSkeleton.getRootBone();
        Intrinsics.checkNotNull(rootBone2);
        this.pelvisTranslateY = -rootBone2.getPositionY();
        SLSkeletonBone rootBone3 = avatarSkeleton.getRootBone();
        Intrinsics.checkNotNull(rootBone3);
        this.pelvisTranslateZ = (-rootBone3.getPositionZ()) + pelvisToFoot;
    }

    public final DrawableHUD getDrawableHUD() {
        return this.drawableHUD;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void shapeParamsUpdate$lambda$0(DrawableAvatar this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.shapeUpdatePending.set(false);
        this$0.doShapeParamsUpdate();
    }

    private final void requestShapeParamsUpdate() {
        if (this.shapeUpdatePending.compareAndSet(false, true)) {
            PrimComputeExecutor.INSTANCE.getInstance().execute(this.shapeParamsUpdate);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void updateAttachmentsRunnable$lambda$1(DrawableAvatar this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.processUpdateAttachments();
    }

    /* BUILD 39 (release line): enumerate the system body parts' face
       texture holders (baked avatar textures) for TextureRefresher. */
    public final void collectFaceTextures(java.util.Collection<DrawableFaceTexture> out) {
        Intrinsics.checkNotNullParameter(out, "out");
        for (DrawableAvatarPart part : this.parts.values()) {
            if (part != null) {
                part.collectFaceTexture(out);
            }
        }
    }

    private final void drawParts(RenderContext renderContext) {
        AvatarSkeleton avatarSkeleton = this.skeleton;
        if (avatarSkeleton == null) {
            return;
        }
        computePelvisTranslate(avatarSkeleton);
        renderContext.glObjWorldTranslatef(this.pelvisTranslateX, this.pelvisTranslateY, this.pelvisTranslateZ);
        renderContext.objWorldMatrix.getMatrix(this.localAviWorldMatrix, 0);
        /* BUILD 9.170 (Perf9170): skip the system-
         * body palette/lighting upload when every
         * part is hidden (mesh body worn) -- no part
         * draws, worn linksets stage their own
         * programs, and setCurPrimProgram(null)
         * after the parts loop still forces the next
         * bind. GL20 only; ES1 prepare is exact. */
        boolean anyVisiblePart9170 = false;
        boolean simplified9170 = isSimplifiedTier();
        for (MeshIndex partIndex9170
                : MeshIndex.VALUES) {
            if (simplified9170
                    || !this.hiddenParts
                            .contains(partIndex9170)) {
                anyVisiblePart9170 = true;
                break;
            }
        }
        if (com.lumiyaviewer.lumiya.render.Perf9170
                .bodyPrepareSkip9170(
                        com.lumiyaviewer.lumiya.render
                                .Perf9170.enabled9170(),
                        renderContext.getHasGL20(),
                        anyVisiblePart9170)) {
            com.lumiyaviewer.lumiya.render.Perf9170
                    .noteBodyPrepareSkipped9170();
        } else {
            glPrepare(renderContext, avatarSkeleton.getJointMatrix());
        }
        MeshIndex[] meshIndexArr = MeshIndex.VALUES;
        int length = meshIndexArr.length;
        int i = 0;
        while (true) {
            SLSkeletonBone bone = null;
            if (i < length) {
                MeshIndex meshIndex = meshIndexArr[i];
                /* BUILD 9.108 simplified tier: system body
                 * only, and hiddenParts (BOM alpha hiding
                 * for a mesh body that is not drawn here)
                 * must not make the simplified body
                 * invisible -- Firestorm jellydolls force
                 * baked parts visible the same way. Hair
                 * bake part follows hiddenParts as usual
                 * only in full tier. */
                boolean simplifiedTier = isSimplifiedTier();
                if (simplifiedTier
                        || !this.hiddenParts.contains(meshIndex)) {
                    DrawableAvatarPart drawableAvatarPart = this.parts.get(meshIndex);
                    Intrinsics.checkNotNull(drawableAvatarPart);
                    DrawableAvatarPart part = drawableAvatarPart;
                    switch (WhenMappings.$EnumSwitchMapping$0[meshIndex.ordinal()]) {
                        case 1:
                            bone = avatarSkeleton.getBones().get(SLSkeletonBoneID.mEyeLeft);
                            break;
                        case 2:
                            bone = avatarSkeleton.getBones().get(SLSkeletonBoneID.mEyeRight);
                            break;
                    }
                    if (bone != null) {
                        renderContext.glObjWorldPushAndMultMatrixf(bone.getGlobalMatrix(), 0);
                    }
                    try {
                        part.GLDraw(renderContext, avatarSkeleton.getJointMatrix(), this.jointMatrixUpdated);
                    } finally {
                        /* BUILD 9.96: pop in finally -- a draw
                         * throw left the matrix stack unbalanced
                         * for every later draw. */
                        if (bone != null) {
                            renderContext.glObjWorldPopMatrix();
                        }
                    }
                }
                i++;
            } else {
                SLSkeletonBone headBone = avatarSkeleton.getBones().get(SLSkeletonBoneID.mHead);
                if (headBone != null) {
                    renderContext.glObjWorldPushAndMultMatrixf(headBone.getGlobalMatrix(), 0);
                    try {
                        float[] matrixData = renderContext.objWorldMatrix.getMMatrix();
                        int offset = renderContext.objWorldMatrix.getMTop();
                        float x = matrixData[offset + 12];
                        float y = matrixData[offset + 13];
                        float z = matrixData[offset + 14];
                        if (this.headPosition == null) {
                            this.headPosition = new LLVector3();
                        }
                        LLVector3 lLVector3 = this.headPosition;
                        Intrinsics.checkNotNull(lLVector3);
                        lLVector3.set(x, y, z);
                    } finally {
                        renderContext.glObjWorldPopMatrix();
                    }
                }
                renderContext.setCurPrimProgram(null);
                /* BUILD 9.108: simplified tier skips every
                 * worn linkset (the unbounded per-avatar
                 * submission term). Routing/skeleton state
                 * is untouched -- promotion to full redraws
                 * the same list next rebuild. */
                /* BUILD 9.192 Phase 4 (default OFF):
                 * tier census + LOW-tier material
                 * grading for other avatars beyond
                 * 20 m. Self/focal/inside-20 m stay
                 * FULL; body/clothing never shed;
                 * Materials shading restored after. */
                boolean grade9192 = false;
                boolean savedMaterials9192 =
                        renderContext.materialsEnabled;
                if (!isSimplifiedTier()
                        && (com.lumiyaviewer.lumiya.render
                                .Perf9192
                                .detailGradingEnabled9192()
                            || com.lumiyaviewer.lumiya
                                .render.Perf9192
                                .dumpEnabled9192)) {
                    boolean self9192 = this.avatarObject
                            .getIsMyAvatarField();
                    int raw9192 = com.lumiyaviewer
                            .lumiya.render.Perf9192
                            .rawTier9192(self9192,
                                    this.isFocalAvatar,
                                    this.distanceM);
                    long now9192 =
                            System.currentTimeMillis();
                    if (raw9192
                            != this.phase4Candidate9192) {
                        this.phase4Candidate9192 =
                                raw9192;
                        this.phase4CandidateSince9192 =
                                now9192;
                    }
                    this.phase4Tier9192 =
                            com.lumiyaviewer.lumiya.render
                            .Perf9192.hysteresis9192(
                                    this.phase4Tier9192,
                                    raw9192,
                                    now9192 - this
                                        .phase4CandidateSince9192,
                                    750L);
                    com.lumiyaviewer.lumiya.render
                            .Perf9192.p4Avatars9192++;
                    if (self9192 || this.isFocalAvatar
                            || this.distanceM < 20.0f) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9192
                                .p4Protected9192++;
                    }
                    if (this.phase4Tier9192 == 0) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9192.p4Full9192++;
                    } else if (this.phase4Tier9192
                            == 1) {
                        com.lumiyaviewer.lumiya.render
                                .Perf9192.p4Mid9192++;
                        com.lumiyaviewer.lumiya.render
                                .Perf9192
                                .p4LodCandidates9192++;
                    } else {
                        com.lumiyaviewer.lumiya.render
                                .Perf9192.p4Low9192++;
                        com.lumiyaviewer.lumiya.render
                                .Perf9192
                                .p4LodCandidates9192++;
                        grade9192 = com.lumiyaviewer
                                .lumiya.render.Perf9192
                                .detailGradingEnabled9192()
                                && savedMaterials9192;
                    }
                    if (grade9192) {
                        renderContext.materialsEnabled =
                                false;
                        com.lumiyaviewer.lumiya.render
                                .Perf9192
                                .p4MaterialGraded9192++;
                    }
                }
                try {
                if (!isSimplifiedTier()
                        && this.drawableAttachmentList.Draw(renderContext, avatarSkeleton, this.jointMatrixUpdated)) {
                    this.drawableAttachmentList = new DrawableAttachments(this.drawableAttachmentList);
                }
                } finally {
                    if (grade9192) {
                        renderContext.materialsEnabled =
                                savedMaterials9192;
                    }
                }
                this.jointMatrixUpdated = false;
                return;
            }
        }
    }

    /* BUILD 9.77 halo: worn linksets redrawn into the
     * glow-source FBO. Skeleton/joint buffer already
     * uploaded by this frame's drawParts, so
     * skeletonChanged is false; body parts never glow
     * (no TE glow on system body). HUD attachments are
     * a separate list and never enter (Firestorm
     * parity). */
    /* BUILD 9.109: outfit glow walk throttled to
     * 2 Hz per avatar (was per frame, no early exit);
     * a newly-worn glow piece appears within 500 ms.
     * Simplified tier still short-circuits. */
    private volatile long glowAttachmentsCheckedMs;
    private volatile boolean glowAttachmentsCached;

    public final boolean hasGlowAttachments() {
        /* BUILD 9.108: simplified tier draws no worn
         * linksets, so it cannot glow; skip the outfit
         * walk GlowPass paid per avatar per frame. */
        if (isSimplifiedTier() || isImpostorTier()) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (now - this.glowAttachmentsCheckedMs < 500L) {
            return this.glowAttachmentsCached;
        }
        this.glowAttachmentsCheckedMs = now;
        boolean[] found = new boolean[1];
        this.drawableAttachmentList.forEachObject(obj -> {
            if (!found[0] && obj.hasGlowFace()) {
                found[0] = true;
            }
        });
        this.glowAttachmentsCached = found[0];
        return found[0];
    }

    /* BUILD 9.95: avatar as shadow caster. The joint-
     * matrix-updated flag is preserved so the scene draw
     * that follows re-uploads exactly as it would have
     * without the caster pass; headPosition is recomputed
     * to the same value by both draws. */
    public final void drawShadowCaster(RenderContext renderContext) {
        boolean saved = this.jointMatrixUpdated;
        try {
            Draw(renderContext);
        } finally {
            this.jointMatrixUpdated = saved;
        }
    }

    /* BUILD 9.95: worn (non-HUD) attachment objects for
     * local-light collection; HUD list never enters. */
    public final void forEachAttachmentObject(
            java.util.function.Consumer<com.lumiyaviewer.lumiya.render.DrawableObject> action) {
        this.drawableAttachmentList.forEachObject(action);
    }

    /* BUILD 9.179: worn hover text. Worn prims
     * live in the attachment list, never in the
     * spatial draw list the renderer hover loop
     * walks, so worn hover never drew. Enumerate
     * attachment objects with live hover text;
     * DrawableObject.DrawHoverText syncs the
     * text and composes the drawn placement.
     * HUD attachments are not in this list. */
    public final void drawAttachmentHoverText9179(
            RenderContext renderContext) {
        this.drawableAttachmentList.forEachObject(obj -> {
            if (obj.getObjInfo() != null
                    && obj.getObjInfo().getHoverText()
                            != null) {
                obj.DrawHoverText(renderContext, false);
            }
        });
    }

    /* BUILD 9.96: wearer world translation for worn
     * light prims / shadow-caster culling. Own avatar
     * unseated: myAviPosition (mirrors
     * getAttachmentPointWorldMatrix); otherwise the
     * maintained avatar world matrix translation. */
    public final boolean getWearerWorldTranslation(
            LLVector3 myAviPosition, float[] out) {
        if (out == null || out.length < 3) {
            return false;
        }
        if (this.avatarObject.getIsMyAvatarField()
                && this.avatarObject.getParentID() == 0
                && myAviPosition != null) {
            out[0] = myAviPosition.getX();
            out[1] = myAviPosition.getY();
            out[2] = myAviPosition.getZ();
            return true;
        }
        float[] world = this.avatarObject.getWorldMatrix();
        if (world == null) {
            return false;
        }
        out[0] = world[12];
        out[1] = world[13];
        out[2] = world[14];
        return true;
    }

    public final void drawGlowAttachments(RenderContext renderContext) {
        if (isSimplifiedTier() || isImpostorTier()) return;
        AvatarSkeleton avatarSkeleton = this.skeleton;
        if (avatarSkeleton == null) {
            return;
        }
        renderContext.setCurPrimProgram(null);
        if (this.drawableAttachmentList.Draw(renderContext, avatarSkeleton, false)) {
            this.drawableAttachmentList = new DrawableAttachments(this.drawableAttachmentList);
        }
    }

    private final void glPrepare(RenderContext renderContext, float[] jointMatrix) {
        if (!renderContext.getHasGL20()) {
            GLES11.glMatrixMode(LegacyGlesBackend.GL_TEXTURE);
            GLES11.glLoadMatrixf(IdentityMatrix.INSTANCE.getMatrix(), 0);
            GLES11.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
            return;
        }
        AvatarProgram avatarProgram = renderContext.getAvatarProgram();
        Intrinsics.checkNotNull(avatarProgram);
        GLES20.glUseProgram(avatarProgram.getHandle());
        /* BUILD 9.171: frame-fixed avatar-program
         * state (sTexture, uObjCoordScale, lighting)
         * restaged per avatar draw; skip identical
         * repeats in the same frame/pass (Perf9171).
         * MVP/mode/cutoff/joints below always upload. */
        boolean lightingStaged9171 = com.lumiyaviewer
                .lumiya.render.Perf9171
                .lightingStaged9171(renderContext);
        if (!lightingStaged9171) {
            GLES20.glUniform1i(renderContext.getAvatarProgram().sTexture, 0);
            GLES20.glUniform4f(renderContext.getAvatarProgram().uObjCoordScale, 1.0f, 1.0f, 1.0f, 1.0f);
        }
        renderContext.glModelApplyMatrix(renderContext.getAvatarProgram().uMVPMatrix);
        if (!lightingStaged9171) {
            renderContext.getAvatarProgram().SetupLighting(renderContext, renderContext.getWindlightPreset());
        }
        /* BUILD 9.95: system body caster mode 5 / scene
         * classic 0 (AvatarProgram stages no material
         * mode elsewhere; defaults restored each draw). */
        if (renderContext.getAvatarProgram().uMatModeBasic != -1) {
            /* BUILD 9.167: system body is a cutoff
             * -1 caster -- mode 6 (no diffuse sample)
             * with Shadow culling on, exact 9.166
             * mode 5 with it off (Perf9167). */
            GLES20.glUniform1i(renderContext.getAvatarProgram().uMatModeBasic,
                    com.lumiyaviewer.lumiya.render.Perf9167
                            .casterMode9167(
                                    renderContext.shadowCasterPass,
                                    com.lumiyaviewer.lumiya
                                            .render.Perf9166
                                            .enabled9166()));
        }
        if (renderContext.getAvatarProgram().uAlphaCutoffBasic != -1) {
            GLES20.glUniform1f(renderContext.getAvatarProgram().uAlphaCutoffBasic,
                    renderContext.shadowCasterPass ? -1.0f : 0.0f);
        }
        GLES20.glUniformMatrix4fv(renderContext.getAvatarProgram().uJointMatrix, 133, false, jointMatrix, 0);
    }

    private final boolean animate(AvatarSkeleton avatarSkeleton) {
        boolean needForce = avatarSkeleton.needForceAnimate();
        /* BUILD 9.77: physics-active term. A remote avatar
         * whose animations are static must keep composing
         * (and uploading its palette) while physics is
         * unsettled or its world transform moved, or the
         * bounce freezes mid-travel. Throttle/offscreen
         * rules in RunAnimationsThrottled still apply. */
        GlobalOptions options = GlobalOptions.getInstance();
        boolean physicsActive = options.avatarPhysicsEnabled
                && options.avatarPhysicsStrength > 0f
                && AvatarDistancePolicy.physicsAllowed(
                        this.distanceTier, this.distanceM,
                        this.avatarObject.getIsMyAvatarField())
                && (this.physics.isUnsettled() || this.physicsWake
                        || (this.physics.hasNonZeroOffsets()
                                && this.physicsDiscontinuity));
        AvatarAnimationList animList = this.runningAnimations;
        if (animList == null) {
            return physicsActive;
        }
        boolean timingsChanged = animList.needAnimate(System.currentTimeMillis());
        if (!timingsChanged && !needForce && !physicsActive
                && !this.avatarObject.getIsMyAvatarField()) {
            return false;
        }
        this.animationSkeletonData.animate(avatarSkeleton, animList);
        return true;
    }

    /* BUILD 9.77: write the integrator's collision-volume
     * offsets onto the current skeleton's CV bones. */
    private void applyPhysicsOffsets(AvatarSkeleton skel) {
        SLSkeletonBone leftPec =
                skel.getBones().get(SLSkeletonBoneID.LEFT_PEC);
        SLSkeletonBone rightPec =
                skel.getBones().get(SLSkeletonBoneID.RIGHT_PEC);
        SLSkeletonBone belly =
                skel.getBones().get(SLSkeletonBoneID.BELLY);
        SLSkeletonBone butt =
                skel.getBones().get(SLSkeletonBoneID.BUTT);
        if (leftPec != null) {
            leftPec.setPhysicsOffset(
                    this.physics.offsetX(AvatarPhysics.CV_LEFT_PEC),
                    this.physics.offsetY(AvatarPhysics.CV_LEFT_PEC),
                    this.physics.offsetZ(AvatarPhysics.CV_LEFT_PEC));
        }
        if (rightPec != null) {
            rightPec.setPhysicsOffset(
                    this.physics.offsetX(AvatarPhysics.CV_RIGHT_PEC),
                    this.physics.offsetY(AvatarPhysics.CV_RIGHT_PEC),
                    this.physics.offsetZ(AvatarPhysics.CV_RIGHT_PEC));
        }
        if (belly != null) {
            belly.setPhysicsOffset(
                    this.physics.offsetX(AvatarPhysics.CV_BELLY),
                    this.physics.offsetY(AvatarPhysics.CV_BELLY),
                    this.physics.offsetZ(AvatarPhysics.CV_BELLY));
        }
        if (butt != null) {
            butt.setPhysicsOffset(
                    this.physics.offsetX(AvatarPhysics.CV_BUTT),
                    this.physics.offsetY(AvatarPhysics.CV_BUTT),
                    this.physics.offsetZ(AvatarPhysics.CV_BUTT));
        }
    }

    /* BUILD 9.77: joint world position + rotation basis for
     * physics, from the drawn composition avatarWorld x
     * pelvisTranslate x boneGlobal. posOut[3], rotOut[9]
     * column-major basis. False if unavailable. */
    private boolean physicsJointWorld(AvatarSkeleton skel,
            SLSkeletonBoneID boneID, float[] posOut, float[] rotOut) {
        if (!this.physicsWorldValid) {
            return false;
        }
        SLSkeletonBone bone = skel.getBones().get(boneID);
        if (bone == null) {
            return false;
        }
        float[] g = bone.getGlobalMatrix();
        float[] w = this.physicsWorld;
        float lx = this.pelvisTranslateX + g[12];
        float ly = this.pelvisTranslateY + g[13];
        float lz = this.pelvisTranslateZ + g[14];
        posOut[0] = w[0] * lx + w[4] * ly + w[8] * lz + w[12];
        posOut[1] = w[1] * lx + w[5] * ly + w[9] * lz + w[13];
        posOut[2] = w[2] * lx + w[6] * ly + w[10] * lz + w[14];
        for (int c = 0; c < 3; c++) {
            for (int r = 0; r < 3; r++) {
                rotOut[c * 3 + r] = w[r] * g[c * 4]
                        + w[4 + r] * g[c * 4 + 1]
                        + w[8 + r] * g[c * 4 + 2];
            }
        }
        return true;
    }

    private final AvatarAnimationList getRunningAnimations() {
        AvatarAnimationList avatarAnimationList;
        synchronized (this.animationLock) {
            avatarAnimationList = new AvatarAnimationList(this.animations.values());
        }
        return avatarAnimationList;
    }

    private final void refreshPartVisibility() {
        EnumSet used = EnumSet.noneOf(AvatarTextureFaceIndex.class);
        for (LinkedTreeNode<SLObjectInfo> firstChild = this.avatarObject.getTreeNode().getFirstChild(); firstChild != null; firstChild = firstChild.getNextChild()) {
            Intrinsics.checkNotNull(used);
            collectUsedBakedFaces(firstChild, used);
        }
        BakesOnMesh bakesOnMesh = BakesOnMesh.INSTANCE;
        Intrinsics.checkNotNull(used);
        this.hiddenParts = bakesOnMesh.hiddenMeshParts(used);
    }

    private final void collectUsedBakedFaces(LinkedTreeNode<SLObjectInfo> node, Set<AvatarTextureFaceIndex> out) {
        SLObjectInfo dataObject = node.getDataObject();
        PrimDrawParams params = dataObject != null ? dataObject.getPrimDrawParams() : null;
        if (params != null) {
            out.addAll(params.usedBakedFaces());
        }
        for (LinkedTreeNode<SLObjectInfo> firstChild = node.getFirstChild(); firstChild != null; firstChild = firstChild.getNextChild()) {
            collectUsedBakedFaces(firstChild, out);
        }
    }

    private final void processUpdateAttachments() {
        Object[] array;
        DrawableObject drawable;
        SLAttachmentPoint point;
        ArrayListMultimap<Integer, DrawableObject> attachmentsByPoint = ArrayListMultimap.create();
        Intrinsics.checkNotNullExpressionValue(attachmentsByPoint, "create(...)");
        Set liveRiggedMeshes = Collections.newSetFromMap(new IdentityHashMap());
        Intrinsics.checkNotNullExpressionValue(liveRiggedMeshes, "newSetFromMap(...)");
        int displayedHUD = this.displayedHUDid.get();
        DrawableHUD hud = null;
        LinkedTreeNode<SLObjectInfo> firstChild = this.avatarObject.getTreeNode().getFirstChild();
        while (true) {
            boolean z = false;
            if (firstChild == null) {
                break;
            }
            SLObjectInfo attachment = firstChild.getDataObject();
            if (!attachment.getIsDead()) {
                int attachmentPoint = attachment.getAttachmentID();
                if (attachmentPoint >= 0 && attachmentPoint < 56) {
                    z = true;
                }
                if (z && (point = SLAttachmentPoint.attachmentPoints[attachmentPoint]) != null) {
                    if (!point.getIsHUD()) {
                        updateAttachmentParts(attachment, attachmentsByPoint, attachmentPoint);
                    } else if (displayedHUD == attachment.getLocalID()) {
                        hud = new DrawableHUD(point, this.drawableAttachments, attachment, this.drawableStore, this);
                    }
                }
            }
            firstChild = firstChild.getNextChild();
        }
        synchronized (this.deadAttachmentsLock) {
            if (this.deadAttachmentsList.isEmpty()) {
                array = null;
            } else {
                Collection $this$toTypedArray$iv = this.deadAttachmentsList;
                array = $this$toTypedArray$iv.toArray(new DrawListEntry[0]);
                this.deadAttachmentsList.clear();
            }
            Unit unit = Unit.INSTANCE;
        }
        boolean riggedMeshesChanged = false;
        for (DrawableObject drawable2 : attachmentsByPoint.values()) {
            // BUILD 9.14: every live worn drawable counts as
            // live, loaded-rigged or not. Pruning a registered
            // rigged mesh merely because its prim is mid-reload
            // (isRiggedMesh() false at this instant) dropped a
            // deformer body from the fold with no re-register
            // path; retained, it contributes nothing until its
            // prim is rigged again (ApplyJointTranslations gates
            // on isRiggedMesh) and refolds on resource-ready.
            // Only drawables no longer in the worn tree prune.
            liveRiggedMeshes.add(drawable2);
            if (drawable2.isRiggedMesh()) {
                Set<DrawableObject> set = this.riggedMeshes;
                Intrinsics.checkNotNull(drawable2);
                if (set.add(drawable2)) {
                    riggedMeshesChanged = true;
                }
            }
        }
        if (array != null) {
            Iterator it = ArrayIteratorKt.iterator(array);
            while (it.hasNext()) {
                DrawListEntry dead = (DrawListEntry) it.next();
                this.drawableAttachments.removeEntry(dead);
                if ((dead instanceof DrawListPrimEntry) && (drawable = ((DrawListPrimEntry) dead).getDrawableObject()) != null) {
                    liveRiggedMeshes.remove(drawable);
                    if (this.riggedMeshes.remove(drawable)) {
                        riggedMeshesChanged = true;
                    }
                }
            }
        }
        for (DrawableObject drawable3 : this.riggedMeshes) {
            if (!liveRiggedMeshes.contains(drawable3)) {
                this.riggedMeshes.remove(drawable3);
                riggedMeshesChanged = true;
            }
        }
        this.drawableHUD = hud;
        this.drawableAttachmentList = new DrawableAttachments(attachmentsByPoint);
        if (riggedMeshesChanged) {
            this.riggedMeshesVersion.incrementAndGet();
            updateRiggedMeshes();
        }
        refreshPartVisibility();
    }

    private final void updateAttachmentParts(SLObjectInfo objectInfo, Multimap<Integer, DrawableObject> multimap, int attachmentPoint) {
        DrawListObjectEntry drawListEntry = objectInfo.getDrawListEntry();
        DrawEntryList drawEntryList = this.drawableAttachments;
        Intrinsics.checkNotNull(drawListEntry);
        drawEntryList.addEntry(drawListEntry);
        if (drawListEntry instanceof DrawListPrimEntry) {
            multimap.put(Integer.valueOf(attachmentPoint), ((DrawListPrimEntry) drawListEntry).getDrawableAttachment(this.drawableStore, this));
        }
        for (LinkedTreeNode<SLObjectInfo> firstChild = objectInfo.getTreeNode().getFirstChild(); firstChild != null; firstChild = firstChild.getNextChild()) {
            SLObjectInfo dataObject = firstChild.getDataObject();
            if (dataObject != null) {
                updateAttachmentParts(dataObject, multimap, attachmentPoint);
            }
        }
    }

    private final void updateRiggedMeshes() {
        requestShapeParamsUpdate();
    }

    public final void AnimationRemove(UUID uuid) {
        boolean removed;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        synchronized (this.animationLock) {
            removed = this.animations.remove(uuid) != null;
            Unit unit = Unit.INSTANCE;
        }
        if (removed) {
            updateRunningAnimations();
        }
    }

    public final void AnimationUpdate(AnimationSequenceInfo animationSequenceInfo) {
        Intrinsics.checkNotNullParameter(animationSequenceInfo, "animationSequenceInfo");
        UUID uuid = animationSequenceInfo.animationID;
        synchronized (this.animationLock) {
            AvatarAnimationState existing = this.animations.get(uuid);
            if (existing == null) {
                this.animations.put(uuid, new AvatarAnimationState(animationSequenceInfo, this));
            } else {
                existing.updateSequenceInfo$app_debug(animationSequenceInfo);
            }
            Unit unit = Unit.INSTANCE;
        }
        updateRunningAnimations();
    }

    public final int resyncAnimations(Collection<AnimationSequenceInfo> infos, boolean forceRetry) {
        Intrinsics.checkNotNullParameter(infos, "infos");
        int repairs = 0;
        long now = System.currentTimeMillis();
        synchronized (this.animationLock) {
            HashMap<UUID, AnimationSequenceInfo> wanted = new HashMap<>(infos.size());
            for (AnimationSequenceInfo info : infos) {
                wanted.put(info.animationID, info);
            }
            Iterator<Map.Entry<UUID, AvatarAnimationState>> it = this.animations.entrySet().iterator();
            while (it.hasNext()) {
                if (!wanted.containsKey(it.next().getKey())) {
                    it.remove();
                    repairs++;
                }
            }
            for (Map.Entry entry : wanted.entrySet()) {
                UUID uuid = (UUID) entry.getKey();
                AnimationSequenceInfo info2 = (AnimationSequenceInfo) entry.getValue();
                AvatarAnimationState existing = this.animations.get(uuid);
                if (existing == null) {
                    this.animations.put(uuid, new AvatarAnimationState(info2, this));
                    repairs++;
                } else {
                    if (existing.getSequenceInfo() != info2) {
                        existing.updateSequenceInfo$app_debug(info2);
                        repairs++;
                    }
                    if (existing.ensureAnimationData$app_debug(now, forceRetry)) {
                        repairs++;
                    }
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        updateRunningAnimations();
        return repairs;
    }

    public final void Draw(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.122 impostor tier: snapshot billboard
         * (clothed -- capture draws the full avatar,
         * worn linksets included) refreshed on the
         * 9.143 distance-graded cadence (2-4 frames
         * close, 32/48/64 rank bands beyond far).
         * Any failure (no GL20, FBO incomplete, behind
         * camera, shadow-caster pass handled below)
         * falls back to the full draw -- never the
         * simplified naked tier, never names-only.
         * Shadow casters: impostors do not cast (the
         * snapshot is a camera-facing billboard). */
        if (isImpostorTier()) {
            if (renderContext.shadowCasterPass) {
                return;
            }
            if (renderContext.getHasGL20()
                    && drawImpostor(renderContext)) {
                return;
            }
            this.impostorFallbacks++;
        } else if (com.lumiyaviewer.lumiya.render
                .Perf9196.engaged9196()
                && !renderContext.shadowCasterPass
                && !renderContext.glowSourcePass) {
            /* BUILD 9.196 governor (scan 65: FPS
             * still bad looking away): a full-tier
             * avatar entirely off-camera is not
             * submitted while engaged. Rect is the
             * widened impostor proxy; any doubt
             * (behind camera, NaN, intersecting)
             * falls through to the exact prior
             * draw. Shadow/glow exempt. */
            float[] centre9196 = new float[3];
            float[] rect9196 = new float[6];
            if (impostorRect(renderContext,
                    centre9196, rect9196)
                    && com.lumiyaviewer.lumiya.render
                            .Perf9196.offCamera9196(
                                    rect9196[0],
                                    rect9196[1],
                                    rect9196[2],
                                    rect9196[3])) {
                com.lumiyaviewer.lumiya.render.Perf9196
                        .fullCulledOffCam9196++;
                return;
            }
        }
        float[] worldMatrix = getWorldMatrix(renderContext);
        if (worldMatrix == null) {
            return;
        }
        try {
            renderContext.glObjWorldPushAndMultMatrixf(worldMatrix, 0);
            drawParts(renderContext);
            renderContext.glObjWorldPopMatrix();
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    /* BUILD 9.122: impostor extents from the cull box
     * (getBoundingBox: +-1 m, bodySize tall), widened
     * for tails/wings/held linksets. Firestorm uses
     * spatial extents; Phoenix has no per-avatar
     * spatial extent, so this is the mobile proxy. */
    /* BUILD 9.134 allocation scratch for impostor
     * rect math (render thread only; was float[6] +
     * float[8] per impostor per frame, plus centre /
     * rect arrays in drawImpostor). */
    private float[] impostorBox9134;
    private float[] impostorV9134;
    private float[] impostorCentre9134;
    private float[] impostorRect9134;
    private int[] impostorPrevFbo9134;
    private float[] impostorPrevClear9134;

    private boolean impostorRect(RenderContext rc,
            float[] outCentre, float[] outNdcRect) {
        float[] box;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.impostorBox9134 == null) {
                this.impostorBox9134 = new float[6];
                this.impostorV9134 = new float[8];
            } else {
                com.lumiyaviewer.lumiya.render.Perf9134
                        .impostorScratchReuse++;
            }
            box = this.impostorBox9134;
        } else {
            box = new float[6];
        }
        getBoundingBox(rc, box);
        float cx = (box[0] + box[3]) * 0.5f;
        float cy = (box[1] + box[4]) * 0.5f;
        float cz = (box[2] + box[5]) * 0.5f;
        float halfW = Math.max(0.6f,
                (box[3] - box[0]) * 0.5f * 1.25f);
        float halfH = Math.max(0.6f,
                (box[5] - box[2]) * 0.5f * 1.15f + 0.1f);
        outCentre[0] = cx;
        outCentre[1] = cy;
        outCentre[2] = cz;
        /* Camera right = normalize(cross(up, toCentre))
         * in SL Z-up world; billboard stays upright. */
        float tx = cx - rc.frameCamera.getX();
        float ty = cy - rc.frameCamera.getY();
        float tz = cz - rc.frameCamera.getZ();
        float dist = (float) Math.sqrt(tx * tx + ty * ty
                + tz * tz);
        if (!(dist > 0.1f)) return false;
        float rx = -ty / dist;
        float ry = tx / dist;
        float rLen = (float) Math.sqrt(rx * rx + ry * ry);
        if (rLen < 0.01f) {
            rx = 1.0f;
            ry = 0.0f;
        } else {
            rx /= rLen;
            ry /= rLen;
        }
        float[] mvp = rc.modelViewMatrix.getMMatrix();
        int mvpOff = rc.modelViewMatrix.getMTop();
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        float centreZ = 0.0f;
        float[] v = com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled() && this.impostorV9134 != null
                ? this.impostorV9134 : new float[8];
        for (int corner = 0; corner < 4; corner++) {
            float sx = (corner & 1) == 0 ? -halfW : halfW;
            float sz = (corner & 2) == 0 ? -halfH : halfH;
            v[0] = cx + rx * sx;
            v[1] = cy + ry * sx;
            v[2] = cz + sz;
            v[3] = 1.0f;
            Matrix.multiplyMV(v, 4, mvp, mvpOff, v, 0);
            if (!(v[7] > 0.01f)) return false;
            float nx = v[4] / v[7];
            float ny = v[5] / v[7];
            if (corner == 0) centreZ = v[6] / v[7];
            minX = Math.min(minX, nx);
            maxX = Math.max(maxX, nx);
            minY = Math.min(minY, ny);
            maxY = Math.max(maxY, ny);
        }
        if (!(maxX > minX) || !(maxY > minY)) return false;
        outNdcRect[0] = minX;
        outNdcRect[1] = minY;
        outNdcRect[2] = maxX;
        outNdcRect[3] = maxY;
        outNdcRect[4] = centreZ;
        outNdcRect[5] = dist;
        return true;
    }

    private boolean ensureImpostorFbo(int w, int h,
            boolean mipmaps9142) {
        if (this.impostorFbo != 0
                && this.impostorTexW == w
                && this.impostorTexH == h) {
            return true;
        }
        releaseImpostorGl();
        int[] ids = new int[1];
        GLES20.glGenTextures(1, ids, 0);
        this.impostorTex = ids[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,
                this.impostorTex);
        /* BUILD 9.142: on GL30 the snapshot gets
         * mipmaps (NPOT-safe in ES3) so a raised
         * resolution minifies cleanly instead of
         * shimmering; GL20 keeps plain linear. */
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER,
                mipmaps9142
                        ? GLES20.GL_LINEAR_MIPMAP_LINEAR
                        : GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MAG_FILTER,
                GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_S,
                GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_WRAP_T,
                GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0,
                GLES20.GL_RGBA, w, h, 0,
                GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE,
                null);
        GLES20.glGenRenderbuffers(1, ids, 0);
        this.impostorDepthRb = ids[0];
        GLES20.glBindRenderbuffer(
                GLES20.GL_RENDERBUFFER,
                this.impostorDepthRb);
        GLES20.glRenderbufferStorage(
                GLES20.GL_RENDERBUFFER,
                GLES20.GL_DEPTH_COMPONENT16, w, h);
        GLES20.glGenFramebuffers(1, ids, 0);
        this.impostorFbo = ids[0];
        GLES20.glBindFramebuffer(
                GLES20.GL_FRAMEBUFFER, this.impostorFbo);
        GLES20.glFramebufferTexture2D(
                GLES20.GL_FRAMEBUFFER,
                GLES20.GL_COLOR_ATTACHMENT0,
                GLES20.GL_TEXTURE_2D, this.impostorTex, 0);
        GLES20.glFramebufferRenderbuffer(
                GLES20.GL_FRAMEBUFFER,
                GLES20.GL_DEPTH_ATTACHMENT,
                GLES20.GL_RENDERBUFFER,
                this.impostorDepthRb);
        int status = GLES20.glCheckFramebufferStatus(
                GLES20.GL_FRAMEBUFFER);
        GLES20.glBindFramebuffer(
                GLES20.GL_FRAMEBUFFER, 0);
        if (status != GLES20.GL_FRAMEBUFFER_COMPLETE
                || this.impostorTex == 0) {
            releaseImpostorGl();
            return false;
        }
        this.impostorTexW = w;
        this.impostorTexH = h;
        this.impostorLastCaptureFrame = -1L;
        return true;
    }

    private void releaseImpostorGl() {
        int[] ids = new int[1];
        if (this.impostorFbo != 0) {
            ids[0] = this.impostorFbo;
            GLES20.glDeleteFramebuffers(1, ids, 0);
            this.impostorFbo = 0;
        }
        if (this.impostorDepthRb != 0) {
            ids[0] = this.impostorDepthRb;
            GLES20.glDeleteRenderbuffers(1, ids, 0);
            this.impostorDepthRb = 0;
        }
        if (this.impostorTex != 0) {
            ids[0] = this.impostorTex;
            GLES20.glDeleteTextures(1, ids, 0);
            this.impostorTex = 0;
        }
        this.impostorTexW = 0;
        this.impostorTexH = 0;
        this.impostorLastCaptureFrame = -1L;
    }

    /* Capture: render the FULL avatar (drawParts with
     * tier temporarily full, so worn linksets draw)
     * into the snapshot FBO using the live camera MVP
     * and an offset viewport mapping the avatar's
     * screen rect onto the texture. Same matrices as
     * the scene draw, so lighting/materials match. */
    private boolean captureImpostor(RenderContext rc,
            float[] ndcRect) {
        int viewW = Math.max(1, rc.viewportRect[2]);
        int viewH = Math.max(1, rc.viewportRect[3]);
        float rectWpx = (ndcRect[2] - ndcRect[0])
                * 0.5f * viewW;
        float rectHpx = (ndcRect[3] - ndcRect[1])
                * 0.5f * viewH;
        if (!(rectWpx > 2.0f) || !(rectHpx > 2.0f)) {
            return false;
        }
        /* BUILD 9.142 impostor quality: size from
         * the user's rule (distance steps close->
         * far in 32 px increments, or fixed),
         * read live from GlobalOptions. Hysteresis:
         * under unchanged settings a target within
         * one 32 px step of the live texture keeps
         * the live size, so hovering on a step
         * boundary does not realloc the FBO every
         * refresh; a settings change always
         * resizes. Failure below still falls back
         * to the full clothed draw. */
        /* BUILD 9.143: rules from Perf9143 --
         * Rule 1 close / optional Rule 2 middle /
         * Rule 3 far (renumbered to page order in
         * 9.144), resolutions exactly
         * 32/64/128/256/512. Size hysteresis is
         * distance-based now (steps are 2x, so the
         * old one-32px-step band is too coarse):
         * under unchanged settings a different
         * step within 15% of the distance the live
         * size was chosen at keeps the live size;
         * moving further resizes. A settings
         * change always resizes. */
        GlobalOptions opts9142 =
                GlobalOptions.getInstance();
        float dist9142 = Math.max(0.1f, ndcRect[5]);
        int sig9142 = com.lumiyaviewer.lumiya.render
                .Perf9143.settingsSignature9143(
                opts9142.impostorDistanceStepsEnabled,
                opts9142.impostorMidEnabled,
                opts9142.impostorCloseDistance,
                opts9142.impostorCloseResolution,
                opts9142.impostorMidDistance,
                opts9142.impostorMidResolution,
                opts9142.impostorFarDistance,
                opts9142.impostorFarResolution,
                opts9142.impostorFixedResolution);
        int band9142 = com.lumiyaviewer.lumiya.render
                .Perf9143.band9143(
                opts9142.impostorDistanceStepsEnabled,
                opts9142.impostorMidEnabled,
                dist9142,
                opts9142.impostorCloseDistance,
                opts9142.impostorMidDistance,
                opts9142.impostorFarDistance);
        int texW = com.lumiyaviewer.lumiya.render
                .Perf9143.targetWidth9143(
                opts9142.impostorDistanceStepsEnabled,
                opts9142.impostorMidEnabled,
                dist9142,
                opts9142.impostorCloseDistance,
                opts9142.impostorCloseResolution,
                opts9142.impostorMidDistance,
                opts9142.impostorMidResolution,
                opts9142.impostorFarDistance,
                opts9142.impostorFarResolution,
                opts9142.impostorFixedResolution,
                rectWpx);
        int texH = com.lumiyaviewer.lumiya.render
                .Perf9142.impostorTargetHeight9142(
                texW, rectWpx, rectHpx);
        if (this.impostorTex != 0
                && sig9142 == this.impostorQualitySig9142
                && texW != this.impostorTexW
                && this.impostorSizeDist9143 > 0.0f
                && Math.abs(dist9142
                        - this.impostorSizeDist9143)
                        <= 0.15f
                                * this.impostorSizeDist9143) {
            texW = this.impostorTexW;
            texH = this.impostorTexH;
        }
        boolean sizeChanged9143 =
                texW != this.impostorTexW;
        if (!ensureImpostorFbo(texW, texH,
                rc.getHasGL30())) return false;
        float kx = texW / rectWpx;
        float ky = texH / rectHpx;
        float x0px = (ndcRect[0] + 1.0f) * 0.5f * viewW;
        float y0px = (ndcRect[1] + 1.0f) * 0.5f * viewH;
        int[] prevFbo;
        float[] prevClear;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.impostorPrevFbo9134 == null) {
                this.impostorPrevFbo9134 = new int[1];
                this.impostorPrevClear9134 = new float[4];
            } else {
                com.lumiyaviewer.lumiya.render.Perf9134
                        .impostorScratchReuse++;
            }
            prevFbo = this.impostorPrevFbo9134;
            prevClear = this.impostorPrevClear9134;
        } else {
            prevFbo = new int[1];
            prevClear = new float[4];
        }
        GLES20.glGetIntegerv(
                GLES20.GL_FRAMEBUFFER_BINDING, prevFbo, 0);
        GLES20.glGetFloatv(GLES20.GL_COLOR_CLEAR_VALUE,
                prevClear, 0);
        boolean prevBlend = GLES20.glIsEnabled(
                GLES20.GL_BLEND);
        boolean prevDepth = GLES20.glIsEnabled(
                GLES20.GL_DEPTH_TEST);
        int savedTier = this.distanceTier;
        try {
            GLES20.glBindFramebuffer(
                    GLES20.GL_FRAMEBUFFER,
                    this.impostorFbo);
            GLES20.glViewport(Math.round(-x0px * kx),
                    Math.round(-y0px * ky),
                    Math.round(viewW * kx),
                    Math.round(viewH * ky));
            GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
            GLES20.glClearDepthf(1.0f);
            GLES20.glDepthMask(true);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT
                    | GLES20.GL_DEPTH_BUFFER_BIT);
            this.distanceTier =
                    AvatarDistancePolicy.TIER_FULL;
            float[] worldMatrix = getWorldMatrix(rc);
            if (worldMatrix == null) return false;
            rc.glObjWorldPushAndMultMatrixf(
                    worldMatrix, 0);
            try {
                drawParts(rc);
            } finally {
                rc.glObjWorldPopMatrix();
            }
            this.impostorLastCaptureFrame = rc.frameCount;
            this.impostorCaptures++;
            this.impostorQualitySig9142 = sig9142;
            if (sizeChanged9143
                    || this.impostorSizeDist9143 <= 0.0f) {
                this.impostorSizeDist9143 = dist9142;
            }
            /* 9.142 counters keep counting (middle
             * band folds into step there); 9.143
             * counters carry the real band/period. */
            com.lumiyaviewer.lumiya.render.Perf9142
                    .noteImpostorCapture9142(
                            band9142 == com.lumiyaviewer
                                    .lumiya.render.Perf9143
                                    .BAND_MID9143
                                    ? com.lumiyaviewer.lumiya
                                            .render.Perf9142
                                            .IMPOSTOR_BAND_STEP9142
                                    : band9142,
                            texW, texH, dist9142);
            com.lumiyaviewer.lumiya.render.Perf9143
                    .noteCapture9143(band9142,
                            texW, texH, dist9142,
                            this.impostorPeriod9143);
            if (rc.getHasGL30()) {
                GLES20.glBindTexture(
                        GLES20.GL_TEXTURE_2D,
                        this.impostorTex);
                GLES20.glGenerateMipmap(
                        GLES20.GL_TEXTURE_2D);
            }
            return true;
        } catch (Throwable t) {
            Debug.Warning(t instanceof Exception
                    ? (Exception) t
                    : new Exception(t));
            return false;
        } finally {
            this.distanceTier = savedTier;
            GLES20.glBindFramebuffer(
                    GLES20.GL_FRAMEBUFFER, prevFbo[0]);
            GLES20.glViewport(rc.viewportRect[0],
                    rc.viewportRect[1],
                    rc.viewportRect[2],
                    rc.viewportRect[3]);
            GLES20.glClearColor(prevClear[0],
                    prevClear[1], prevClear[2],
                    prevClear[3]);
            if (!prevBlend) {
                GLES20.glDisable(GLES20.GL_BLEND);
            }
            if (!prevDepth) {
                GLES20.glDisable(GLES20.GL_DEPTH_TEST);
            }
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
        }
    }

    private boolean drawImpostor(RenderContext rc) {
        int contextId = System.identityHashCode(rc);
        if (contextId != this.impostorContextId) {
            /* EGL recreation: old ids belong to a dead
             * context; drop without deleting. */
            this.impostorContextId = contextId;
            this.impostorFbo = 0;
            this.impostorTex = 0;
            this.impostorDepthRb = 0;
            this.impostorTexW = 0;
            this.impostorTexH = 0;
            this.impostorLastCaptureFrame = -1L;
            this.impostorFailed = false;
            this.impostorQualitySig9142 =
                    Integer.MIN_VALUE;
        }
        if (this.impostorFailed) return false;
        float[] centre;
        float[] rect;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.impostorCentre9134 == null) {
                this.impostorCentre9134 = new float[3];
                this.impostorRect9134 = new float[6];
            } else {
                com.lumiyaviewer.lumiya.render.Perf9134
                        .impostorScratchReuse++;
            }
            centre = this.impostorCentre9134;
            rect = this.impostorRect9134;
        } else {
            centre = new float[3];
            rect = new float[6];
        }
        if (!impostorRect(rc, centre, rect)) {
            return false;
        }
        /* BUILD 9.196 governor (scan 65): entirely
         * off-camera impostor captures/billboards
         * are culled while engaged -- return true
         * (handled) so Draw does NOT fall back to
         * the expensive full draw. No snapshot yet
         * simply waits; first capture forces on
         * return to view. Not engaged = exact
         * prior (capture + clipped billboard). */
        if (com.lumiyaviewer.lumiya.render.Perf9196
                .engaged9196()
                && com.lumiyaviewer.lumiya.render
                        .Perf9196.offCamera9196(
                                rect[0], rect[1],
                                rect[2], rect[3])) {
            com.lumiyaviewer.lumiya.render.Perf9196
                    .impostorCulledOffCam9196++;
            if (this.impostorTex == 0) {
                com.lumiyaviewer.lumiya.render.Perf9196
                        .captureDeferredOffCam9196++;
            }
            return true;
        }
        float dx = centre[0] - rc.frameCamera.getX();
        float dy = centre[1] - rc.frameCamera.getY();
        float dz = centre[2] - rc.frameCamera.getZ();
        float dist = Math.max(0.1f, rect[5]);
        float dirX = dx / dist;
        float dirY = dy / dist;
        float dirZ = dz / dist;
        int phase = this.avatarUUID == null ? 0
                : (int) (this.avatarUUID
                        .getMostSignificantBits() & 63L);
        /* BUILD 9.143: refresh period graded by
         * distance against the rule anchors (2-4
         * frames close, old 32/48/64 rank bands
         * beyond the far distance) instead of the
         * rank-only 32/48/64 at every distance
         * that throttled close animations to the
         * far rate. */
        GlobalOptions opts9143 =
                GlobalOptions.getInstance();
        int period9143 = com.lumiyaviewer.lumiya
                .render.Perf9143
                .refreshPeriodFrames9143(dist,
                        opts9143.impostorCloseDistance,
                        opts9143.impostorFarDistance,
                        Math.max(1, this.distanceRank),
                        this.distanceCap);
        this.impostorPeriod9143 = period9143;
        boolean due = com.lumiyaviewer.lumiya.render
                .Perf9143.refreshDue9143(rc.frameCount,
                        this.impostorLastCaptureFrame,
                        period9143, phase);
        /* Firestorm angle/distance refresh triggers:
         * view direction moved or distance changed
         * >10% since capture. BUILD 9.172: dot is
         * computed unconditionally (pure read) so
         * the change gate can classify the reason;
         * the trigger itself is exact 9.171. */
        float dot9172 = dirX
                * this.impostorCaptureDir[0]
                + dirY * this.impostorCaptureDir[1]
                + dirZ * this.impostorCaptureDir[2];
        boolean angleDue9172 =
                this.impostorLastCaptureFrame >= 0L
                && (dot9172 < 0.985f
                    || Math.abs(dist
                            - this.impostorCaptureDist)
                            > 0.1f
                                    * this.impostorCaptureDist);
        if (!due && angleDue9172) {
            due = true;
        }
        /* BUILD 9.142: quality settings changed
         * since this snapshot was captured --
         * recapture now at the new size/rule
         * instead of waiting out the cadence.
         * BUILD 9.172: evaluated whenever a
         * snapshot exists so the gate sees it as
         * an appearance change; due outcome is
         * exact 9.171. */
        boolean qualityChanged9172 = false;
        if (this.impostorTex != 0) {
            int sig9142 = com.lumiyaviewer.lumiya
                    .render.Perf9143
                    .settingsSignature9143(
                    opts9143.impostorDistanceStepsEnabled,
                    opts9143.impostorMidEnabled,
                    opts9143.impostorCloseDistance,
                    opts9143.impostorCloseResolution,
                    opts9143.impostorMidDistance,
                    opts9143.impostorMidResolution,
                    opts9143.impostorFarDistance,
                    opts9143.impostorFarResolution,
                    opts9143.impostorFixedResolution);
            qualityChanged9172 =
                    sig9142 != this.impostorQualitySig9142;
            if (!due && qualityChanged9172) {
                due = true;
            }
        }
        /* BUILD 9.172 change gate: a due recapture
         * (period / angle / quality / texture-
         * stale) is skipped ONLY when pose,
         * camera, extents and appearance are all
         * provably unchanged since capture and
         * the snapshot is inside the safety age
         * bound. First capture (no texture) is
         * never skipped; toggle OFF captures
         * exactly as 9.171. A skip does not
         * consume the 9.143 capture budget and
         * does not move impostorLastCaptureFrame,
         * so age grows to the bound and then
         * forces a recapture. */
        int gateReason9172 = com.lumiyaviewer.lumiya
                .render.Perf9172.REASON_FIRST9172;
        boolean gateSkip9172 = false;
        /* Between counted checks (see
         * gateNextCheck9172): keep drawing the
         * billboard without re-counting. Any
         * angle/quality/texture trigger, or the
         * toggle going OFF, re-evaluates at once,
         * so OFF stays exact 9.171 and appearance
         * changes are never delayed. A pose-only
         * change waits at most one period, the
         * existing cadence staleness bound. */
        if ((due || this.impostorTexStale9141)
                && this.impostorTex != 0
                && rc.frameCount < this.gateNextCheck9172
                && !angleDue9172 && !qualityChanged9172
                && !this.impostorTexStale9141
                && com.lumiyaviewer.lumiya.render
                        .Perf9172.enabled9172()) {
            gateSkip9172 = true;
        } else if ((due || this.impostorTexStale9141)
                && this.impostorTex != 0) {
            Object preset9172 = null;
            try {
                preset9172 = rc.getWindlightPreset();
            } catch (Throwable ignored) {
            }
            boolean poseChanged9172 =
                    this.poseVersion9172
                            != this.capturedPoseVersion9172
                    || this.skeleton
                            != this.capturedSkeleton9172;
            boolean cameraChanged9172 =
                    com.lumiyaviewer.lumiya.render
                            .Perf9172.cameraChanged9172(
                                    dot9172, dist,
                                    this.impostorCaptureDist);
            boolean extentChanged9172 =
                    com.lumiyaviewer.lumiya.render
                            .Perf9172.extentChanged9172(
                                    rect[2] - rect[0],
                                    rect[3] - rect[1],
                                    this.capturedRectW9172,
                                    this.capturedRectH9172);
            boolean appearanceChanged9172 =
                    this.impostorTexStale9141
                    || qualityChanged9172
                    || this.riggedMeshesVersion.get()
                            != this.capturedRiggedVersion9172
                    || this.drawableAttachmentList
                            != this.capturedAttachList9172
                    || this.hiddenParts
                            != this.capturedHiddenParts9172
                    || preset9172
                            != this.capturedPreset9172
                    || rc.lightCount
                            != this.capturedLightCount9172
                    || rc.shadowEnabledThisFrame
                            != this.capturedShadow9172
                    || rc.underWater
                            != this.capturedUnderWater9172;
            gateReason9172 = com.lumiyaviewer.lumiya
                    .render.Perf9172.decide9172(
                            com.lumiyaviewer.lumiya.render
                                    .Perf9172
                                    .enabled9172(),
                            true, poseChanged9172,
                            cameraChanged9172,
                            extentChanged9172,
                            appearanceChanged9172,
                            rc.frameCount
                                    - this.impostorLastCaptureFrame,
                            period9143);
            gateSkip9172 = gateReason9172
                    == com.lumiyaviewer.lumiya.render
                            .Perf9172.REASON_SKIP9172;
            if (gateSkip9172) {
                com.lumiyaviewer.lumiya.render
                        .Perf9172.noteSkipped9172();
                this.gateNextCheck9172 =
                        rc.frameCount + period9143;
            } else {
                this.gateNextCheck9172 = 0L;
            }
        }
        if (!gateSkip9172 && (due
                || this.impostorTexStale9141
                || this.impostorTex == 0)) {
            /* BUILD 9.143 capture budget: at most
             * MAX_CAPTURES_PER_FRAME9143 recaptures
             * a frame, so a close crowd refreshing
             * every 2-4 frames spreads its full-
             * avatar FBO draws instead of spiking
             * one frame. Deferred = keep drawing
             * the existing clothed billboard and
             * retry next frame (stale flag kept).
             * No snapshot yet is never deferred:
             * budget must not force a full draw. */
            boolean budgetOk9143;
            if (this.impostorTex == 0) {
                com.lumiyaviewer.lumiya.render.Perf9143
                        .noteForcedCapture9143(
                                rc.frameCount);
                budgetOk9143 = true;
            } else {
                budgetOk9143 = com.lumiyaviewer.lumiya
                        .render.Perf9143
                        .tryAcquireCapture9143(
                                rc.frameCount)
                        /* BUILD 9.196 governor:
                         * recapture count/ms budget
                         * while engaged; first
                         * capture (branch above) and
                         * appearance-stale recapture
                         * never deferred, deferral
                         * reuses the clothed
                         * snapshot. Not engaged =
                         * exact 9.195. */
                        && com.lumiyaviewer.lumiya
                                .render.Perf9196
                                .captureAllowed9196(
                                        System
                                                .currentTimeMillis(),
                                        true,
                                        this
                                                .impostorTexStale9141,
                                        true);
            }
            if (budgetOk9143) {
            this.impostorTexStale9141 = false;
            long t9166 = com.lumiyaviewer.lumiya.render
                    .Perf9166.now9166();
            long t9196 = com.lumiyaviewer.lumiya
                    .render.Perf9196.engaged9196()
                    ? System.nanoTime() : 0L;
            boolean captured9166 = captureImpostor(rc, rect);
            if (t9196 != 0L) {
                com.lumiyaviewer.lumiya.render
                        .Perf9196.noteCaptureMs9196(
                                (System.nanoTime()
                                        - t9196)
                                        / 1000000L);
            }
            com.lumiyaviewer.lumiya.render.Perf9166
                    .notePass9166(com.lumiyaviewer.lumiya
                            .render.Perf9166
                            .PASS_IMPOSTOR9166, t9166);
            if (!captured9166) {
                if (this.impostorTex == 0) {
                    this.impostorFailed = true;
                }
                return false;
            }
            this.impostorCaptureDir[0] = dirX;
            this.impostorCaptureDir[1] = dirY;
            this.impostorCaptureDir[2] = dirZ;
            this.impostorCaptureDist = dist;
            /* BUILD 9.172: record every tracked
             * snapshot input for the change gate,
             * after capture (drawParts may have
             * replaced the worn list). Counted by
             * gate reason; a first capture counts
             * as first. */
            this.capturedPoseVersion9172 =
                    this.poseVersion9172;
            this.capturedSkeleton9172 = this.skeleton;
            this.capturedRiggedVersion9172 =
                    this.riggedMeshesVersion.get();
            this.capturedAttachList9172 =
                    this.drawableAttachmentList;
            this.capturedHiddenParts9172 =
                    this.hiddenParts;
            try {
                this.capturedPreset9172 =
                        rc.getWindlightPreset();
            } catch (Throwable ignored) {
                this.capturedPreset9172 = null;
            }
            this.capturedLightCount9172 = rc.lightCount;
            this.capturedShadow9172 =
                    rc.shadowEnabledThisFrame;
            this.capturedUnderWater9172 = rc.underWater;
            this.capturedRectW9172 = rect[2] - rect[0];
            this.capturedRectH9172 = rect[3] - rect[1];
            com.lumiyaviewer.lumiya.render.Perf9172
                    .noteCaptured9172(gateReason9172);
            }
        }
        /* Billboard quad in NDC via QuadProgram.
         * scale.y negative flips UV (FBO v=0 is feet;
         * quad uv v=0 is its top vertex). */
        try {
            com.lumiyaviewer.lumiya.render.shaders
                    .QuadProgram quad =
                    rc.getQuadProgram();
            if (quad == null) return false;
            rc.getQuad().PrepareDrawQuads(rc);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,
                    this.impostorTex);
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            float w = rect[2] - rect[0];
            float h = rect[3] - rect[1];
            GLES20.glUniform3f(quad.uPreTranslate,
                    cx, cy, rect[4]);
            GLES20.glUniform3f(quad.uScale, w, -h, 1.0f);
            GLES20.glUniform3f(quad.uPostTranslate,
                    0.0f, 0.0f, 0.0f);
            GLES20.glUniform4f(quad.uColor,
                    1.0f, 1.0f, 1.0f, 1.0f);
            GLES20.glUniform1i(quad.uColorize, 0);
            GLES20.glUniform1i(quad.sTexture, 0);
            boolean prevCull = GLES20.glIsEnabled(
                    GLES20.GL_CULL_FACE);
            GLES20.glDisable(GLES20.GL_CULL_FACE);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            /* BUILD 9.144: depth WRITE on. The sky
             * pass runs after the avatar pass at
             * far-plane depth with LEQUAL, filling
             * every pixel where nothing wrote depth;
             * with depthMask(false) here it painted
             * opaque sky over the billboard wherever
             * sky was behind her (upper body cut at
             * the horizon, Nessa's 9.143 screenshot).
             * quad.fsh discards alpha < 0.1, so the
             * transparent surround still writes no
             * depth; only the clothed figure does,
             * like Firestorm's renderImpostor and
             * every other avatar-pass draw. */
            GLES20.glDepthMask(true);
            rc.getQuad().DrawQuad(rc);
            GLES20.glDepthMask(true);
            com.lumiyaviewer.lumiya.render.Perf9144
                    .noteBillboard9144(rect[4]);
            if (prevCull) {
                GLES20.glEnable(GLES20.GL_CULL_FACE);
            }
            rc.getQuad().EndDrawQuads(rc);
            rc.setCurPrimProgram(null);
            rc.clearFaceTexture();
            this.impostorBillboards++;
            /* Head position for the name tag (drawParts
             * normally maintains it). */
            if (this.headPosition == null) {
                this.headPosition = new LLVector3();
            }
            AvatarSkeleton skel = this.skeleton;
            float headZ = centre[2] + (skel != null
                    ? skel.getBodySize() * 0.5f : 1.0f);
            this.headPosition.set(centre[0], centre[1],
                    headZ);
            return true;
        } catch (Throwable t) {
            Debug.Warning(t instanceof Exception
                    ? (Exception) t
                    : new Exception(t));
            return false;
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub
    public void DrawNameTag(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        // BUILD 9.124: photo-mode name-tag gate (full
        // avatar path; stub path gated in the superclass).
        if (com.lumiyaviewer.lumiya.ui.render.ScreenshotHud
                .nameTagsHiddenForPhoto()) {
            return;
        }
        /* BUILD 9.201: @shownames=n. */
        if (!com.lumiyaviewer.lumiya.slproto.modules
                .rlv.Perf9199.showNames9201) {
            return;
        }
        DrawableHoverText hoverText = this.drawableNameTag;
        if (hoverText == null) {
            return;
        }
        LLVector3 hp = this.headPosition;
        if (hp != null) {
            if (!nametagWithinRange(renderContext,
                    hp.getX(), hp.getY(), hp.getZ())) {
                return;
            }
            hoverText.DrawAtWorld(renderContext, hp.getX(), hp.getY(), hp.getZ(), 0.5f, renderContext.projectionMatrix, false, 0);
        } else {
            super.DrawNameTag(renderContext);
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub
    protected float[] voiceIndicatorAnchor(RenderContext renderContext) {
        LLVector3 hp = this.headPosition;
        if (hp == null) {
            return super.voiceIndicatorAnchor(renderContext);
        }
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            com.lumiyaviewer.lumiya.render.Perf9131
                    .gcScratchReuse++;
            this.voiceAnchorScratch9131[0] = hp.getX();
            this.voiceAnchorScratch9131[1] = hp.getY();
            this.voiceAnchorScratch9131[2] = hp.getZ()
                    + VoiceIndicatorState
                            .HEIGHT_ABOVE_HEAD;
            return this.voiceAnchorScratch9131;
        }
        return new float[]{hp.getX(), hp.getY(), hp.getZ() + VoiceIndicatorState.HEIGHT_ABOVE_HEAD};
    }

    public final boolean IsAnimationStopped(UUID uuid) {
        boolean zHasStopped$app_debug;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        synchronized (this.animationLock) {
            AvatarAnimationState state = this.animations.get(uuid);
            zHasStopped$app_debug = state != null ? state.hasStopped$app_debug() : false;
        }
        return zHasStopped$app_debug;
    }

    @Override // com.lumiyaviewer.lumiya.render.picking.IntersectPickable
    public ObjectIntersectInfo PickObject(RenderContext renderContext, float x, float y, float minDepth) {
        AvatarSkeleton avatarSkeleton;
        float[] floats2;
        float[] floats;
        int[] viewportRect;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        float[] worldMatrix = getWorldMatrix(renderContext);
        if (worldMatrix == null || (avatarSkeleton = this.skeleton) == null) {
            return null;
        }
        int[] viewportRect2 = renderContext.viewportRect;
        float[] floats3 = new float[32];
        float[] floats4 = new float[6];
        float adjustedY = viewportRect2[3] - y;
        boolean z = false;
        renderContext.glObjWorldPushAndMultMatrixf(worldMatrix, 0);
        renderContext.glObjWorldTranslatef(this.pelvisTranslateX, this.pelvisTranslateY, this.pelvisTranslateZ);
        ObjectIntersectInfo result = null;
        for (SLSkeletonBone bone : avatarSkeleton.getBones().values()) {
            if (!bone.getBoneID().getIsJoint()) {
                renderContext.glObjWorldPushAndMultMatrixf(avatarSkeleton.getJointWorldMatrix(), bone.getBoneID().ordinal() * 16);
                if (renderContext.getHasGL20()) {
                    Matrix.scaleM(floats3, 0, renderContext.objWorldMatrix.getMMatrix(), renderContext.objWorldMatrix.getMTop(), 1.0f, 1.0f, 1.0f);
                    floats2 = floats4;
                    floats = floats3;
                    viewportRect = viewportRect2;
                    RenderContext.INSTANCE.gluUnProject(x, adjustedY, 0.0f, floats3, 0, renderContext.modelViewMatrix.getMMatrix(), renderContext.modelViewMatrix.getMTop(), viewportRect2, 0, floats2, 0);
                    RenderContext.INSTANCE.gluUnProject(x, adjustedY, 1.0f, floats, 0, renderContext.modelViewMatrix.getMMatrix(), renderContext.modelViewMatrix.getMTop(), viewportRect, 0, floats2, 3);
                } else {
                    floats2 = floats4;
                    floats = floats3;
                    viewportRect = viewportRect2;
                    Matrix.scaleM(floats, 16, renderContext.objWorldMatrix.getMMatrix(), renderContext.objWorldMatrix.getMTop(), 1.0f, 1.0f, 1.0f);
                    Matrix.multiplyMM(floats, 0, renderContext.modelViewMatrix.getMMatrix(), renderContext.modelViewMatrix.getMTop(), floats, 16);
                    RenderContext.INSTANCE.gluUnProject(x, adjustedY, 0.0f, floats, 0, renderContext.projectionMatrix.getMMatrix(), renderContext.projectionMatrix.getMTop(), viewportRect, 0, floats2, 0);
                    RenderContext.INSTANCE.gluUnProject(x, adjustedY, 1.0f, floats, 0, renderContext.projectionMatrix.getMMatrix(), renderContext.projectionMatrix.getMTop(), viewportRect, 0, floats2, 3);
                }
                renderContext.glObjWorldPopMatrix();
                LLVector3 origin = new LLVector3(floats2[0], floats2[1], floats2[2]);
                LLVector3 target = new LLVector3(floats2[3], floats2[4], floats2[5]);
                LLVector3[] vertices = CollisionBox.INSTANCE.getInstance().vertices;
                GLRayTrace.RayIntersectInfo rayHit = null;
                for (int i = 0; i < 12 && (rayHit = GLRayTrace.INSTANCE.intersect_RayTriangle(origin, target, vertices, i * 3)) == null; i++) {
                }
                if (rayHit == null) {
                    floats3 = floats;
                    z = z;
                    floats4 = floats2;
                    viewportRect2 = viewportRect;
                } else {
                    float[] floats5 = floats;
                    float depth = GLRayTrace.INSTANCE.getIntersectionDepth(renderContext, rayHit.intersectPoint, floats5);
                    if (depth < minDepth) {
                        floats3 = floats5;
                        z = z;
                        floats4 = floats2;
                        viewportRect2 = viewportRect;
                    } else {
                        result = new ObjectIntersectInfo(new IntersectInfo(rayHit.intersectPoint), this.avatarObject, depth);
                        break;
                    }
                }
            }
        }
        renderContext.glObjWorldPopMatrix();
        return result;
    }

    public final void getBoundingBox(RenderContext renderContext, float[] outBox) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(outBox, "outBox");
        float[] worldMatrix = getWorldMatrix(renderContext);
        if (worldMatrix == null) {
            outBox[0] = 0.0f;
            outBox[1] = 0.0f;
            outBox[2] = 0.0f;
            outBox[3] = 0.0f;
            outBox[4] = 0.0f;
            outBox[5] = 0.0f;
            return;
        }
        float wx = worldMatrix[12];
        float wy = worldMatrix[13];
        float wz = worldMatrix[14];
        AvatarSkeleton avatarSkeleton = this.skeleton;
        float height = avatarSkeleton != null ? avatarSkeleton.getBodySize() : 2.0f;
        float halfHeight = height / 2.0f;
        /* BUILD 9.99: the cull box follows the hover
         * shift the draw applies, or a strongly hovered
         * avatar culls at the frustum edge. */
        float hoverZ = HoverHeight.composeTermZ(
                this.avatarUUID,
                this.avatarObject.getParentID() != 0);
        outBox[0] = wx - 1.0f;
        outBox[1] = wy - 1.0f;
        outBox[2] = wz - halfHeight + hoverZ;
        outBox[3] = wx + 1.0f;
        outBox[4] = wy + 1.0f;
        outBox[5] = wz + halfHeight + hoverZ;
    }

    public final void RunAnimationsThrottled(RenderContext renderContext, FrustrumPlanes frustrumPlanes, float cameraX, float cameraY, float cameraZ, boolean isFocal) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        float[] avatarBox = new float[6];
        getBoundingBox(renderContext, avatarBox);
        boolean isOffscreen = frustrumPlanes != null && frustrumPlanes.testBoundingBox(avatarBox, null) == -1;
        boolean isSelf = this.avatarObject.getIsMyAvatarField();
        if (isOffscreen && !isSelf) {
            this.wasOffscreen = true;
            /* BUILD 9.77: re-entry is a physics discontinuity. */
            this.physicsDiscontinuity = true;
            return;
        }
        AvatarSkeleton skel = this.skeleton;
        if (this.wasOffscreen) {
            this.wasOffscreen = false;
            if (skel != null) {
                skel.setForceAnimate();
            }
        }
        float[] worldMatrix = getWorldMatrix(renderContext);
        /* BUILD 9.77: capture the avatar world transform for
         * physics joint velocity; seat/parent change is a
         * discontinuity, world movement wakes a settled
         * remote avatar. Captured even when the throttle
         * below defers RunAnimations -- dt is measured
         * there, joint displacement inside the integrator. */
        if (worldMatrix != null) {
            int parentID = this.avatarObject.getParentID();
            if (this.physicsWorldValid
                    && parentID != this.physicsParentID) {
                this.physicsDiscontinuity = true;
            }
            this.physicsParentID = parentID;
            if (this.physicsWorldValid) {
                for (int i = 0; i < 16; i++) {
                    if (Math.abs(worldMatrix[i]
                            - this.physicsWorld[i]) > 0.0001f) {
                        this.physicsWake = true;
                        break;
                    }
                }
            }
            System.arraycopy(worldMatrix, 0, this.physicsWorld, 0, 16);
            this.physicsWorldValid = true;
        }
        float wx = worldMatrix != null ? worldMatrix[12] : 0.0f;
        float wy = worldMatrix != null ? worldMatrix[13] : 0.0f;
        float wz = worldMatrix != null ? worldMatrix[14] : 0.0f;
        float dx = wx - cameraX;
        float dy = wy - cameraY;
        float dz = wz - cameraZ;
        float distSq = (dx * dx) + (dy * dy) + (dz * dz);
        boolean effectiveFocal = isFocal || this.isFocalAvatar || this.avatarObject.getIsMyAvatarField();
        /* BUILD 9.108: Firestorm update-period grading by
         * tier+distance, UUID-staggered so a crowd tier
         * does not compose every skeleton on one frame.
         * Live distance (not the draw-list snapshot) so
         * walking toward someone speeds them up at once.
         * Throttle setting off = legacy 16/66 exactly. */
        float distM = (float) Math.sqrt(distSq);
        this.distanceM = distM;
        long minIntervalMs = AvatarDistancePolicy
                .updateIntervalMs(this.distanceTier, distM,
                        effectiveFocal,
                        GlobalOptions.INSTANCE.getInstance()
                                .avatarThrottleEnabled);
        /* BUILD 9.143: impostor-tier skeleton
         * compose graded by distance against the
         * rule anchors (16/33 ms close, 250 ms
         * beyond far) instead of the flat
         * 100/166/250 tier>=simplified grading
         * that capped close impostor poses at
         * 10 Hz. Throttle setting off keeps the
         * legacy 16/66 above exactly; simplified
         * and names-only tiers are unchanged;
         * self/focal already returned 16 ms. */
        if (!effectiveFocal
                && this.distanceTier
                        == AvatarDistancePolicy
                                .TIER_IMPOSTOR
                && GlobalOptions.INSTANCE.getInstance()
                        .avatarThrottleEnabled) {
            GlobalOptions opts9143 =
                    GlobalOptions.getInstance();
            minIntervalMs = com.lumiyaviewer.lumiya
                    .render.Perf9143.animIntervalMs9143(
                            distM,
                            opts9143.impostorCloseDistance,
                            opts9143.impostorFarDistance);
        }
        long now = System.currentTimeMillis();
        // BUILD 9.15: a pending skeleton swap (Reset Skeleton
        // or a refold) must not sit throttle-deferred behind
        // the old skeleton's force flag.
        boolean force = (skel != null && skel.isForceAnimate())
                || this.updatedSkeleton.get() != null;
        if (!isSelf && !force && !AvatarDistancePolicy.isDue(
                now, this.lastAnimationUpdateTimeMs,
                minIntervalMs,
                AvatarDistancePolicy.phaseOffsetMs(
                        this.avatarUUID, minIntervalMs))) {
            return;
        }
        this.lastAnimationUpdateTimeMs = now;
        RunAnimations();
    }

    public final void RunAnimations() {
        AvatarSkeleton updated = this.updatedSkeleton.getAndSet(null);
        if (updated != null) {
            this.skeleton = updated;
            /* BUILD 9.172: skeleton swap is a pose
             * change for the impostor gate. */
            this.poseVersion9172++;
            /* BUILD 9.77: skeleton swap resets physics. */
            this.physicsDiscontinuity = true;
        }
        AvatarSkeleton skel = this.skeleton;
        if (skel == null) {
            return;
        }
        if (this.avatarObject.getIsMyAvatarField()) {
            long watchdogNow = System.currentTimeMillis();
            if (watchdogNow - this.lastWatchdogMs >= 250) {
                this.lastWatchdogMs = watchdogNow;
                synchronized (this.animationLock) {
                    for (AvatarAnimationState state : this.animations.values()) {
                        state.watchdogDataRequest$app_debug(watchdogNow);
                    }
                    Unit unit = Unit.INSTANCE;
                }
            }
        }
        AvatarVisualState visualState = this.avatarObject.getAvatarVisualState();
        if (visualState.getResyncValidationPending()) {
            visualState.validatePlayingAgainstSignaled();
        }
        /* BUILD 9.77: avatar physics. Toggle off / strength
         * Off settles to exact zero offsets (one compose if
         * they were non-zero). Otherwise, when the animate
         * gate opens, compose once to refresh reference-joint
         * globals with the current animation (CV offsets do
         * not move mChest/mPelvis), step the integrator from
         * joint world positions, then compose again with the
         * new CV offsets so the palette upload carries them. */
        GlobalOptions options = GlobalOptions.getInstance();
        /* BUILD 9.108: physics distance/tier gate --
         * simplified and far avatars settle to zero
         * offsets (the !physicsOn path below) instead of
         * paying the integrator + second compose. */
        boolean physicsOn = options.avatarPhysicsEnabled
                && options.avatarPhysicsStrength > 0f
                && AvatarDistancePolicy.physicsAllowed(
                        this.distanceTier, this.distanceM,
                        this.avatarObject.getIsMyAvatarField());
        if (options.avatarPhysicsStrength
                != this.physicsLastStrength) {
            /* Strength changed (e.g. in Settings): wake so a
             * settled remote avatar recomputes its offsets
             * at the new scale instead of freezing stale. */
            this.physicsLastStrength = options.avatarPhysicsStrength;
            this.physicsWake = true;
        }
        long physicsNowMs = System.currentTimeMillis();
        float physicsDt = this.physicsLastMs == 0L ? 0f
                : (physicsNowMs - this.physicsLastMs) / 1000f;
        this.physicsLastMs = physicsNowMs;
        if (!physicsOn) {
            boolean wasNonZero = this.physics.hasNonZeroOffsets();
            this.physics.reset();
            this.physicsWake = false;
            this.physicsDiscontinuity = false;
            applyPhysicsOffsets(skel);
            if (animate(skel) || wasNonZero) {
                skel.UpdateGlobalPositions(this.animationSkeletonData);
                this.jointMatrixUpdated = true;
                /* BUILD 9.172: composed pose moved. */
                this.poseVersion9172++;
            }
            return;
        }
        boolean physicsWasNonZero = false;
        if (this.physicsDiscontinuity) {
            physicsWasNonZero = this.physics.hasNonZeroOffsets();
            this.physics.reset();
            this.physicsDiscontinuity = false;
            applyPhysicsOffsets(skel);
        }
        if (animate(skel) || physicsWasNonZero) {
            computePelvisTranslate(skel);
            skel.UpdateGlobalPositions(this.animationSkeletonData);
            float[] chestPos = this.physicsChestPos;
            float[] chestRot = this.physicsChestRot;
            float[] pelvisPos = this.physicsPelvisPos;
            float[] pelvisRot = this.physicsPelvisRot;
            /* BUILD 9.81: snapshot CV offsets; if the
             * step leaves them unchanged (settled), the
             * second full skeleton compose (~580-740
             * native matrix calls/avatar) is skipped --
             * the palette already carries these offsets. */
            float[] offsetsBefore = this.physicsOffsetsBefore;
            for (int cv = 0; cv < 4; cv++) {
                offsetsBefore[cv * 3] = this.physics.offsetX(cv);
                offsetsBefore[cv * 3 + 1] = this.physics.offsetY(cv);
                offsetsBefore[cv * 3 + 2] = this.physics.offsetZ(cv);
            }
            if (physicsJointWorld(skel, SLSkeletonBoneID.mChest,
                        chestPos, chestRot)
                    && physicsJointWorld(skel, SLSkeletonBoneID.mPelvis,
                        pelvisPos, pelvisRot)) {
                /* Own avatar: worn WT_PHYSICS values via the
                 * side channel. Remote: null = LAD defaults +
                 * synthesized MaxEffect (see AvatarPhysics). */
                float[] wearable = this.avatarObject
                        .getIsMyAvatarField()
                        ? AvatarPhysics.ownWearableParams() : null;
                this.physics.update(physicsDt, chestPos, chestRot,
                        pelvisPos, pelvisRot,
                        options.avatarPhysicsStrength, wearable);
                boolean offsetsChanged = false;
                for (int cv = 0; cv < 4 && !offsetsChanged; cv++) {
                    offsetsChanged =
                        offsetsBefore[cv * 3] != this.physics.offsetX(cv)
                        || offsetsBefore[cv * 3 + 1] != this.physics.offsetY(cv)
                        || offsetsBefore[cv * 3 + 2] != this.physics.offsetZ(cv);
                }
                if (offsetsChanged) {
                    applyPhysicsOffsets(skel);
                    skel.UpdateGlobalPositions(this.animationSkeletonData);
                }
            }
            this.physicsWake = false;
            this.jointMatrixUpdated = true;
            /* BUILD 9.172: composed pose moved. */
            this.poseVersion9172++;
        }
    }

    public final void UpdateShapeParams(AvatarShapeParams avatarShapeParams) {
        Intrinsics.checkNotNullParameter(avatarShapeParams, "avatarShapeParams");
        this.shapeParams = avatarShapeParams;
        requestShapeParamsUpdate();
    }

    public final void UpdateTextures(AvatarTextures avatarTextures) {
        Intrinsics.checkNotNullParameter(avatarTextures, "avatarTextures");
        for (Map.Entry<MeshIndex, DrawableAvatarPart> entry : this.parts.entrySet()) {
            entry.getKey();
            DrawableAvatarPart part = entry.getValue();
            part.setTexture$app_debug(this.drawableStore.glTextureCache, avatarTextures.getTexture(part.getFaceIndex()));
        }
        if (this.avatarUUID != null) {
            AvatarBakes bakes = avatarTextures.getBakes(this.avatarUUID);
            if (!Intrinsics.areEqual(bakes, this.avatarBakes)) {
                this.avatarBakes = bakes;
                this.drawableAttachmentList.forEachObject(new Consumer() { // from class: com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar$$ExternalSyntheticLambda2
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((DrawableObject) obj).refreshBakesOnMesh();
                    }
                });
            }
        }
        this.impostorTexStale9141 = true;
        com.lumiyaviewer.lumiya.render.Perf9141.impostorTexStale9141++;
        refreshPartVisibility();
    }

    /** BUILD 9.15 decision seam for the rig: Reset Skeleton
     *  applies to ANY avatar, own or other -- Firestorm
     *  resets a selected other avatar locally
     *  (llviewermenu.cpp LLAvatarResetSkeleton) and the own
     *  avatar via the HUD-effect broadcast. The 9.7 own-only
     *  gate was the scope fault behind "reset doesn't work"
     *  for deformed users Nessa sees. The one refusal left
     *  is Firestorm's: no received appearance/shape to
     *  rebuild from. */
    public static boolean shouldResetSkeleton(
            boolean hasShapeParams) {
        return hasShapeParams;
    }

    /** BUILD 9.7-diag: Reset Skeleton (Nessa's menu item),
     *  Firestorm parity shape. Firestorm clearAttachmentOverrides
     *  + buildSkeleton + resetVisualParams + reapply appearance
     *  + updateAttachmentOverrides: every joint position/scale
     *  override and the pelvis fixup are cleared, the skeleton
     *  is rebuilt from the current shape, and overrides are
     *  then restored from the items currently worn -- so stale
     *  overrides not backed by a worn item die, legitimate
     *  worn overrides return, and animations are NOT stopped
     *  (that is Firestorm's separate Reset Skeleton &
     *  Animations). Phoenix holds overrides only inside the
     *  built AvatarSkeleton (folded from riggedMeshes at shape
     *  build), so the equivalent is: reconcile the worn set,
     *  invalidate the last-built cache (the early return in
     *  doShapeParamsUpdate is what let a stale fold persist),
     *  and force the rebuild. The new skeleton swaps in on
     *  the next RunAnimations, immediate, no relog. Any
     *  avatar (BUILD 9.15); control avatars / linksets
     *  untouched. Returns whether the reset was accepted,
     *  so callers toast honestly instead of always. */
    public final boolean resetSkeleton() {
        if (!shouldResetSkeleton(this.shapeParams != null)) {
            return false;
        }
        // BUILD 9.14: field-held task (see field comment) --
        // the inline Runnable was collectable from the weak
        // queue. Latch coalesces repeat taps while queued; the
        // task reconciles the worn set at run time, so a
        // coalesced tap loses nothing.
        if (this.resetSkeletonPending.compareAndSet(false, true)) {
            PrimComputeExecutor.INSTANCE.getInstance()
                    .execute(this.resetSkeletonTask);
        }
        return true;
    }

    private final void doShapeParamsUpdate() {
        AvatarShapeParams params = this.shapeParams;
        if (params == null) {
            return;
        }
        int version = this.riggedMeshesVersion.get();
        if (Intrinsics.areEqual(params, this.lastBuiltShapeParams) && version == this.lastBuiltRiggedVersion) {
            return;
        }
        Debug.Printf("Avatar: shapeParamsUpdate: %d rigged meshes", Integer.valueOf(this.riggedMeshes.size()));
        MeshJointTranslations meshJointTranslations = new MeshJointTranslations();
        boolean hasExtended = false;
        for (DrawableObject drawable : this.riggedMeshes) {
            // UNIFIED6 (regression audit, symptom A): an animesh-flagged
            // worn linkset contributes NOTHING to the host skeleton
            // build. Build 31 folded every worn rigged attachment's
            // joint translations in here; an animesh carries a whole
            // independent character's worth, which displaced the
            // wearer's pelvis/head/limbs ("merged with my body"). The
            // flag is tested on the drawable's own object and on its
            // linkset root (the flag is a linkset property; the sim
            // stamps it on the root). Ordinary rigged attachments
            // (Bento heads, tails, ...) are not flagged and fold in
            // exactly as before.
            // BUILD 53 (change 1): the test is now the single live
            // root-level classification (SLObjectInfo.
            // isAnimatedLinkset) -- the same answer the draw
            // partition routes by -- so a linkset is wholly
            // excluded here exactly when it is wholly CAV-routed
            // there. (The pre-53 own-flag disjunct could exclude a
            // prim whose linkset was not CAV-routed at all,
            // stranding its overrides in neither skeleton.)
            SLObjectInfo objInfo = drawable.getObjInfo();
            boolean animeshWorn = objInfo != null
                    && objInfo.isAnimatedLinkset();
            if (!animeshWorn) {
                drawable.ApplyJointTranslations(meshJointTranslations);
            }
            hasExtended |= drawable.hasExtendedBones();
        }
        AvatarSkeleton newSkeleton = new AvatarSkeleton(params, meshJointTranslations, hasExtended);
        this.updatedSkeleton.set(newSkeleton);
        this.lastBuiltShapeParams = params;
        this.lastBuiltRiggedVersion = version;
        for (Map.Entry<MeshIndex, DrawableAvatarPart> entry : this.parts.entrySet()) {
            MeshIndex meshIndex = entry.getKey();
            DrawableAvatarPart part = entry.getValue();
            float[] morphParams$app_debug = newSkeleton.getMorphParams$app_debug(meshIndex);
            Intrinsics.checkNotNull(morphParams$app_debug);
            part.setPartMorphParams$app_debug(morphParams$app_debug);
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.spatial.DrawEntryList.EntryRemovalListener
    public void onEntryRemovalRequested(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        synchronized (this.deadAttachmentsLock) {
            this.deadAttachmentsList.add(drawListEntry);
        }
        updateAttachments();
    }

    public final void onRiggedMeshReady(DrawableObject drawableObject) {
        Intrinsics.checkNotNullParameter(drawableObject, "drawableObject");
        // BUILD 9.14: bump even when already a member -- the
        // caller (DrawableObject) now notifies on prim identity
        // change / wearer claim, so a mesh swap under the same
        // drawable (different overrides, same set membership)
        // must refold; the old membership-only bump left the
        // early return in doShapeParamsUpdate swallowing it.
        if (drawableObject.isRiggedMesh()) {
            this.riggedMeshes.add(drawableObject);
        }
        this.riggedMeshesVersion.incrementAndGet();
        updateRiggedMeshes();
    }

    public final void setDisplayedHUDid(int id) {
        if (this.displayedHUDid.getAndSet(id) != id) {
            updateAttachments();
        }
    }

    public final void updateAttachments() {
        PrimComputeExecutor.INSTANCE.getInstance().execute(this.updateAttachmentsRunnable);
    }

    // BUILD 46: a worn object's recorded ANIMATED flag flipped (see
    // SLObjectInfo.onAnimatedObjectFlagFlipped). The fold in
    // doShapeParamsUpdate excludes an animesh linkset's joint
    // translations based on that flag, but the fold only re-runs
    // when riggedMeshesVersion moves -- and a flag flip changes no
    // mesh set, so without this bump the host skeleton kept the
    // stale fold until an unrelated change. Bump the fold epoch and
    // re-run the attachments update (which re-partitions the worn
    // linkset between the wearer passes and its control avatar).
    public final void onWornAnimatedFlagChanged() {
        this.riggedMeshesVersion.incrementAndGet();
        updateAttachments();
    }

    public final void updateRunningAnimations() {
        if (this.animationsInitialized) {
            this.runningAnimations = getRunningAnimations();
            AvatarSkeleton avatarSkeleton = this.skeleton;
            if (avatarSkeleton != null) {
                avatarSkeleton.setForceAnimate();
            }
        }
    }
}
