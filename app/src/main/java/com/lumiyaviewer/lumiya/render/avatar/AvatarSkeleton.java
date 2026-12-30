package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.Matrix;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.avatar.MeshIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParams;
import com.lumiyaviewer.lumiya.slproto.avatar.SLBaseAvatar;
import com.lumiyaviewer.lumiya.slproto.avatar.SLDefaultSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLPolyMesh;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.avatar.SLVisualParamID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nonnull;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarSkeleton.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\u0088\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0010\u0018\u0000 =2\u00020\u0001:\u0002<=B!\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0001\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ<\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001f2\u0012\u0010 \u001a\u000e\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020#0!2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020\u0011H\u0002J\u0010\u0010)\u001a\u00020\u001d2\u0006\u0010*\u001a\u00020+H\u0016J\u0010\u0010,\u001a\u0004\u0018\u00010\u000b2\u0006\u0010-\u001a\u00020.J\u0017\u0010/\u001a\u0004\u0018\u00010\u00192\u0006\u0010-\u001a\u00020.H\u0000¢\u0006\u0002\b0J\b\u00101\u001a\u00020\u0011H\u0016J\u0017\u00102\u001a\u0004\u0018\u00010\u00192\u0006\u00103\u001a\u00020\u0018H\u0000¢\u0006\u0002\b4J\r\u00105\u001a\u00020\u0011H\u0000¢\u0006\u0002\b6J\b\u00107\u001a\u00020\u0011H\u0016J\u0006\u00108\u001a\u00020\u0007J\u0006\u00109\u001a\u00020\u0007J\u0006\u0010:\u001a\u00020\u001dJ\b\u0010;\u001a\u00020\u001dH\u0002R\u0018\u0010\t\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\nX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\fR\u0018\u0010\r\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000e0\nX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u001a\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u00190\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006>"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLDefaultSkeleton;", "avatarShapeParams", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams;", "meshJointTranslations", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "hasExtendedBones", "", "(Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams;Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;Z)V", "animatedBones", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "attachmentPoints", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton$AttachmentPoint;", "[Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton$AttachmentPoint;", "bodySize", "", "forceAnimate", "Ljava/util/concurrent/atomic/AtomicBoolean;", "getHasExtendedBones", "()Z", "partMorphParams", "Ljava/util/EnumMap;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "", "pelvisOffset", "pelvisToFoot", "ApplyMorphParam", "", "baseAvatar", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLBaseAvatar;", "map", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$SkeletonParamValue;", "avatarParam", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$AvatarParam;", "visualParamID", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLVisualParamID;", VrSettingsProviderContract.SETTING_VALUE_KEY, "UpdateGlobalPositions", "animationSkeletonData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSkeletonData;", "getAnimatedBone", "index", "", "getAttachmentMatrix", "getAttachmentMatrix$app_debug", "getBodySize", "getMorphParams", "meshIndex", "getMorphParams$app_debug", "getPelvisOffset", "getPelvisOffset$app_debug", "getPelvisToFoot", "isForceAnimate", "needForceAnimate", "setForceAnimate", "updateAttachmentMatrix", "AttachmentPoint", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarSkeleton extends SLDefaultSkeleton {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int NUM_ANIMATED_BONES = 133;
    private static final int NUM_ATTACHMENT_POINTS = 56;
    // BUILD 47 (F1): the default (unit) scale substituted for the
    // shape-accumulated scale on scale-locked joints; never mutated
    // (deform/deformHierarchy only read their scale argument).
    private static final LLVector3 UNIT_SCALE = new LLVector3(1.0f, 1.0f, 1.0f);
    private final SLSkeletonBone[] animatedBones;
    private final AttachmentPoint[] attachmentPoints;
    private final float bodySize;
    private final AtomicBoolean forceAnimate;
    private final boolean hasExtendedBones;
    private final EnumMap<MeshIndex, float[]> partMorphParams;
    // BUILD 9.70: the fold this skeleton was built from,
    // kept for its resolved attachment-point palette
    // overrides (slot >= 159). Read live in
    // updateAttachmentMatrix, so a fold removal is
    // reflected on the next pose update; the wearer fold
    // is rebuilt (and this skeleton with it) on every
    // shape-params update in any case.
    private final MeshJointTranslations meshJointTranslations;
    private final float pelvisOffset;
    private final float pelvisToFoot;

    @JvmStatic
    public static final float getDrivenWeight(float f, SLAvatarParams.AvatarParam avatarParam, SLAvatarParams.DrivenParam drivenParam, SLAvatarParams.AvatarParam avatarParam2) {
        return INSTANCE.getDrivenWeight(f, avatarParam, drivenParam, avatarParam2);
    }

    public final boolean getHasExtendedBones() {
        return this.hasExtendedBones;
    }

    public AvatarSkeleton(@Nonnull AvatarShapeParams avatarShapeParams, @Nonnull MeshJointTranslations meshJointTranslations, boolean hasExtendedBones) {
        Intrinsics.checkNotNullParameter(avatarShapeParams, "avatarShapeParams");
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        this.meshJointTranslations = meshJointTranslations;
        this.hasExtendedBones = hasExtendedBones;
        this.partMorphParams = new EnumMap<>(MeshIndex.class);
        this.attachmentPoints = new AttachmentPoint[56];
        this.forceAnimate = new AtomicBoolean(true);
        this.animatedBones = new SLSkeletonBone[133];
        prepareSkeleton();
        for (Map.Entry<SLSkeletonBoneID, SLSkeletonBone> entry : getBones().entrySet()) {
            SLSkeletonBoneID key = entry.getKey();
            SLSkeletonBone value = entry.getValue();
            int animatedIndex = key.getAnimatedIndex();
            if (animatedIndex >= 0 && animatedIndex < 133) {
                this.animatedBones[animatedIndex] = value;
            }
        }
        EnumMap enumMap = new EnumMap(SLSkeletonBoneID.class);
        SLBaseAvatar baseAvatar = SLBaseAvatar.INSTANCE.getInstance();
        applyJointTranslations(meshJointTranslations);
        this.pelvisOffset = meshJointTranslations.pelvisOffset;
        for (MeshIndex meshIndex : MeshIndex.VALUES) {
            SLBaseAvatar.MeshEntry meshEntry = baseAvatar.getMeshEntry(meshIndex);
            Intrinsics.checkNotNull(meshEntry);
            SLPolyMesh sLPolyMesh = meshEntry.polyMesh;
            Intrinsics.checkNotNull(sLPolyMesh);
            float[] floats = new float[sLPolyMesh.getNumMorphs()];
            Arrays.fill(floats, 0.0f);
            this.partMorphParams.put(meshIndex, floats);
        }
        for (SLSkeletonBoneID skeletonBoneID : SLSkeletonBoneID.VALUES) {
            SLAvatarParams.SkeletonParamValue paramValue = new SLAvatarParams.SkeletonParamValue(new LLVector3(), new LLVector3());
            paramValue.scale.set(1.0f, 1.0f, 1.0f);
            paramValue.offset.set(0.0f, 0.0f, 0.0f);
            enumMap.put(skeletonBoneID, paramValue);
        }
        int paramCount = avatarShapeParams.getParamCount();
        for (int j = 0; j < paramCount; j++) {
            SLAvatarParams.ParamSet paramSet = SLAvatarParams.paramDefs[j];
            Intrinsics.checkNotNull(paramSet);
            SLAvatarParams.ParamSet paramSet2 = paramSet;
            UnmodifiableIterator<SLAvatarParams.AvatarParam> it = paramSet2.params.iterator();
            while (it.hasNext()) {
                SLAvatarParams.AvatarParam avatarParam = it.next();
                float paramValue2 = ((avatarShapeParams.getParamValue(j) * (avatarParam.maxValue - avatarParam.minValue)) / 255.0f) + avatarParam.minValue;
                Intrinsics.checkNotNull(avatarParam);
                float paramValue3 = paramValue2;
                paramSet2 = paramSet2;
                ApplyMorphParam(baseAvatar, enumMap, avatarParam, paramSet2.name, paramValue3);
                if (avatarParam.drivenParams != null) {
                    UnmodifiableIterator<SLAvatarParams.DrivenParam> it2 = avatarParam.drivenParams.iterator();
                    while (it2.hasNext()) {
                        SLAvatarParams.DrivenParam drivenParam = it2.next();
                        SLAvatarParams.ParamSet paramSet3 = SLAvatarParams.paramByIDs.get(Integer.valueOf(drivenParam.drivenID));
                        if (paramSet3 != null) {
                            UnmodifiableIterator<SLAvatarParams.AvatarParam> it3 = paramSet3.params.iterator();
                            while (it3.hasNext()) {
                                SLAvatarParams.AvatarParam avatarParam2 = it3.next();
                                EnumMap enumMap2 = enumMap;
                                Intrinsics.checkNotNull(avatarParam2);
                                SLVisualParamID sLVisualParamID = paramSet3.name;
                                Companion companion = INSTANCE;
                                Intrinsics.checkNotNull(drivenParam);
                                float paramValue4 = paramValue3;
                                ApplyMorphParam(baseAvatar, enumMap2, avatarParam2, sLVisualParamID, companion.getDrivenWeight(paramValue4, avatarParam, drivenParam, avatarParam2));
                                paramValue3 = paramValue4;
                                drivenParam = drivenParam;
                                paramSet3 = paramSet3;
                            }
                        }
                    }
                }
            }
        }
        for (SLSkeletonBoneID skeletonBoneID2 : SLSkeletonBoneID.VALUES) {
            SLSkeletonBone sLSkeletonBone = getBones().get(skeletonBoneID2);
            Intrinsics.checkNotNull(sLSkeletonBone);
            Object obj = enumMap.get(skeletonBoneID2);
            Intrinsics.checkNotNull(obj);
            LLVector3 lLVector3 = ((SLAvatarParams.SkeletonParamValue) obj).offset;
            Object obj2 = enumMap.get(skeletonBoneID2);
            Intrinsics.checkNotNull(obj2);
            // BUILD 47 (F1 -- lock-scale, census-vs-build46-audit.md):
            // a joint scale-locked by a worn mesh's lock-scale override
            // deforms at its DEFAULT scale, not the shape-accumulated
            // scale (LLJoint::updateScale: an active attachment scale
            // override replaces the shape-driven scale; Firestorm only
            // ever registers the joint's default scale as the override
            // value). Lumiya bones carry no authored non-unit default
            // scale (SLSkeletonBone.scale starts at (1,1,1) and is only
            // ever multiplied here), so the default scale is the unit
            // vector. The shape OFFSET still applies -- the lock is on
            // scale only, exactly as in the reference. deformHierarchy
            // does not mutate its scale argument, so the shared UNIT
            // vector is safe.
            LLVector3 deformScale = meshJointTranslations.isScaleLocked(skeletonBoneID2)
                    ? UNIT_SCALE
                    : ((SLAvatarParams.SkeletonParamValue) obj2).scale;
            sLSkeletonBone.deformHierarchy(lLVector3, deformScale);
        }
        this.pelvisToFoot = super.getPelvisToFoot();
        this.bodySize = super.getBodySize();
        for (int i = 0; i < 56; i++) {
            SLAttachmentPoint attachmentPoint = SLAttachmentPoint.attachmentPoints[i];
            if (attachmentPoint != null && !attachmentPoint.getIsHUD()) {
                SLSkeletonBoneID bone = attachmentPoint.getBone();
                if (bone != null) {
                    SLSkeletonBone skeletonBone = getBones().get(bone);
                    if (skeletonBone != null) {
                        this.attachmentPoints[i] = new AttachmentPoint(skeletonBone, attachmentPoint);
                    }
                } else {
                    this.attachmentPoints[i] = new AttachmentPoint(null, attachmentPoint);
                }
            }
        }
        updateAttachmentMatrix();
    }

    /* JADX INFO: compiled from: AvatarSkeleton.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0014\n\u0002\b\u0005\b\u0002\u0018\u00002\u00020\u0001B\u0017\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton$AttachmentPoint;", "", "bone", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "point", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;)V", "getBone", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "matrix", "", "getMatrix", "()[F", "getPoint", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AttachmentPoint {
        private final SLSkeletonBone bone;
        private final float[] matrix;
        private final SLAttachmentPoint point;

        public AttachmentPoint(SLSkeletonBone bone, SLAttachmentPoint point) {
            Intrinsics.checkNotNullParameter(point, "point");
            this.bone = bone;
            this.point = point;
            this.matrix = new float[16];
        }

        public final SLSkeletonBone getBone() {
            return this.bone;
        }

        public final SLAttachmentPoint getPoint() {
            return this.point;
        }

        public final float[] getMatrix() {
            return this.matrix;
        }
    }

    private final void ApplyMorphParam(SLBaseAvatar baseAvatar, Map<SLSkeletonBoneID, SLAvatarParams.SkeletonParamValue> map, SLAvatarParams.AvatarParam avatarParam, SLVisualParamID visualParamID, float value) {
        float[] floats;
        if (avatarParam.morph && avatarParam.meshIndex != null && (floats = this.partMorphParams.get(avatarParam.meshIndex)) != null) {
            SLBaseAvatar.MeshEntry meshEntry = baseAvatar.getMeshEntry(avatarParam.meshIndex);
            Intrinsics.checkNotNull(meshEntry);
            SLPolyMesh sLPolyMesh = meshEntry.polyMesh;
            Intrinsics.checkNotNull(sLPolyMesh);
            int morphIndex = sLPolyMesh.getMorphIndex(visualParamID);
            if (morphIndex != -1) {
                floats[morphIndex] = floats[morphIndex] + value;
            }
        }
        if (avatarParam.skeletonParams != null) {
            UnmodifiableIterator it = ((ImmutableSet) avatarParam.skeletonParams.entrySet()).iterator();
            while (it.hasNext()) {
                Map.Entry entry = (Map.Entry) it.next();
                Intrinsics.checkNotNull(entry);
                SLSkeletonBoneID key = (SLSkeletonBoneID) entry.getKey();
                SLAvatarParams.SkeletonParamDefinition paramDef = (SLAvatarParams.SkeletonParamDefinition) entry.getValue();
                SLAvatarParams.SkeletonParamValue paramValue = map.get(key);
                if (paramValue != null) {
                    if (paramDef.scale != null) {
                        paramValue.scale.mulWeighted(paramDef.scale, value);
                    }
                    if (paramDef.offset != null) {
                        paramValue.offset.addMul(paramDef.offset, value);
                    }
                }
            }
        }
    }

    // BUILD 9.70: the attachment-point PALETTE matrix for
    // an overridden slot (see MeshData.
    // deriveAttachmentOverrides). Translation is the
    // parent bone global translated by the authored local
    // position scaled per-axis by the parent scale --
    // the rigid computation with the authored local in
    // place of the LAD offset -- then the point rotation
    // inverse, then a uniform basis scale f =
    // parentScaleX / basisDivisor so the palette basis
    // norm is parentScale/basisDivisor and palette*IBM
    // is identity at bind / rigid with the parent at any
    // shape. basisDivisor <= 0 (alt-bind override) means
    // f = 1, basis norm 1 as today. A non-uniform parent
    // scale also gates f to 1 (the derivation assumes a
    // uniform bind scale; Holly's head is uniform) --
    // the translation override still applies per-axis.
    // Matrix.scaleM post-multiplies (m = m * S: basis
    // columns scaled, translation column untouched), so
    // the translation above survives the basis scale.
    private static final ThreadLocal<float[]>
            PALETTE_SCRATCH_9134 = new ThreadLocal<>();

    public static void buildAttachmentPaletteMatrix(
            float[] boneGlobalMatrix, float scaleX, float scaleY,
            float scaleZ, float[] rotationInverseMatrix,
            float[] override, float[] out) {
        /* BUILD 9.134 allocation: translated-matrix
         * scratch reused under gl_gc_reduction (was
         * float[16] per rigged attachment draw);
         * ThreadLocal because the method is static.
         * Never retained: multiplyMM copies out. */
        float[] translated;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            translated = PALETTE_SCRATCH_9134.get();
            if (translated == null) {
                translated = new float[16];
                PALETTE_SCRATCH_9134.set(translated);
            } else {
                com.lumiyaviewer.lumiya.render.Perf9134
                        .paletteMatrixReuse++;
            }
        } else {
            translated = new float[16];
        }
        Matrix.translateM(translated, 0, boneGlobalMatrix, 0,
                override[0] * scaleX, override[1] * scaleY,
                override[2] * scaleZ);
        Matrix.multiplyMM(out, 0, translated, 0,
                rotationInverseMatrix, 0);
        float basisDivisor = override.length > 3 ? override[3] : 0f;
        float f = 1f;
        if (basisDivisor > 0f
                && Math.abs(scaleY - scaleX) <= 1e-4f
                && Math.abs(scaleZ - scaleX) <= 1e-4f) {
            f = scaleX / basisDivisor;
        }
        if (f != 1f) {
            Matrix.scaleM(out, 0, f, f, f);
        }
    }

    /* BUILD 9.134 allocation scratch (render thread;
     * updateAttachmentMatrix runs per avatar per
     * frame and allocated 2x float[16] each time). */
    private float[] attachFloats9134;
    private float[] attachPalette9134;

    /* BUILD 9.140: pre-boxed attachment-slot keys
     * (slot = joint count + non-HUD index, bounded
     * by the 56 attachment points). */
    private static final Integer[] SLOT_KEYS_9140 =
            new Integer[256];

    public static Integer slotKey9140(int slot) {
        if (slot < 0 || slot >= SLOT_KEYS_9140.length) {
            return Integer.valueOf(slot);
        }
        Integer key = SLOT_KEYS_9140[slot];
        if (key == null) {
            key = Integer.valueOf(slot);
            SLOT_KEYS_9140[slot] = key;
        } else {
            com.lumiyaviewer.lumiya.render.Perf9140
                    .skeletonBoxAvoided9140++;
        }
        return key;
    }

    private final void updateAttachmentMatrix() {
        float[] floats;
        float[] palette;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (this.attachFloats9134 == null) {
                this.attachFloats9134 = new float[16];
                this.attachPalette9134 = new float[16];
            } else {
                com.lumiyaviewer.lumiya.render.Perf9134
                        .attachMatrixReuse++;
            }
            floats = this.attachFloats9134;
            palette = this.attachPalette9134;
        } else {
            floats = new float[16];
            palette = new float[16];
        }
        for (int i = 0; i < 56; i++) {
            AttachmentPoint attachmentPoint = this.attachmentPoints[i];
            if (attachmentPoint != null) {
                SLSkeletonBone bone = attachmentPoint.getBone();
                if (bone != null) {
                    Matrix.translateM(floats, 0, bone.getGlobalMatrix(), 0, attachmentPoint.getPoint().getPosition().getX() * bone.getScaleX(), attachmentPoint.getPoint().getPosition().getY() * bone.getScaleY(), attachmentPoint.getPoint().getPosition().getZ() * bone.getScaleZ());
                    Matrix.multiplyMM(attachmentPoint.getMatrix(), 0, floats, 0, attachmentPoint.getPoint().getRotation().getInverseMatrix(), 0);
                } else {
                    Matrix.setIdentityM(floats, 0);
                    SLSkeletonBone rootBone = getRootBone();
                    Intrinsics.checkNotNull(rootBone);
                    float positionX = rootBone.getPositionX();
                    SLSkeletonBone rootBone2 = getRootBone();
                    Intrinsics.checkNotNull(rootBone2);
                    float positionY = rootBone2.getPositionY();
                    SLSkeletonBone rootBone3 = getRootBone();
                    Intrinsics.checkNotNull(rootBone3);
                    Matrix.translateM(floats, 0, positionX, positionY, rootBone3.getPositionZ());
                    Matrix.translateM(floats, 0, attachmentPoint.getPoint().getPosition().getX(), attachmentPoint.getPoint().getPosition().getY(), attachmentPoint.getPoint().getPosition().getZ());
                    Matrix.multiplyMM(attachmentPoint.getMatrix(), 0, floats, 0, attachmentPoint.getPoint().getRotation().getInverseMatrix(), 0);
                }
                SLAttachmentPoint sLAttachmentPoint = SLAttachmentPoint.attachmentPoints[i];
                Intrinsics.checkNotNull(sLAttachmentPoint);
                int nonHUDindex = sLAttachmentPoint.getNonHUDindex();
                if (nonHUDindex >= 0) {
                    int slot = SLSkeletonBoneID.VALUES.length + nonHUDindex;
                    // BUILD 9.70, palette-only scope: the
                    // rigid attachmentPoint matrix above is
                    // computed exactly as before and is what
                    // getAttachmentMatrix returns; only the
                    // jointWorldMatrix palette slot takes
                    // the authored-position override when
                    // the fold carries one for this slot.
                    // No override (the standard-rig case)
                    // copies the rigid matrix, bit-identical
                    // to 9.69.
                    /* BUILD 9.140: pre-boxed slot key
                     * when the GC toggle is on (slot is
                     * beyond the Integer cache, so
                     * valueOf allocated per point per
                     * composition); OFF exact 9.139. */
                    float[] override = bone != null
                            ? this.meshJointTranslations.attachmentOverrides
                                    .get(com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9131
                                            .gcEnabled()
                                            ? slotKey9140(slot)
                                            : Integer.valueOf(slot))
                            : null;
                    if (override != null && override.length >= 4) {
                        buildAttachmentPaletteMatrix(
                                bone.getGlobalMatrix(),
                                bone.getScaleX(), bone.getScaleY(),
                                bone.getScaleZ(),
                                attachmentPoint.getPoint().getRotation()
                                        .getInverseMatrix(),
                                override, palette);
                        System.arraycopy(palette, 0, getJointWorldMatrix(), slot * 16, 16);
                    } else {
                        System.arraycopy(attachmentPoint.getMatrix(), 0, getJointWorldMatrix(), slot * 16, 16);
                    }
                }
            }
        }
    }

    /* BUILD 9.190: pose stamp for the skinning
     * palette cache; bumped on every pose compose
     * (bones + attachment slots). */
    public int poseVersion9190;

    @Override // com.lumiyaviewer.lumiya.slproto.avatar.SLSkeleton
    public void UpdateGlobalPositions(AnimationSkeletonData animationSkeletonData) {
        Intrinsics.checkNotNullParameter(animationSkeletonData, "animationSkeletonData");
        super.UpdateGlobalPositions(animationSkeletonData);
        updateAttachmentMatrix();
        this.poseVersion9190++;
    }

    public final SLSkeletonBone getAnimatedBone(int index) {
        return this.animatedBones[index];
    }

    public final float[] getAttachmentMatrix$app_debug(int index) {
        AttachmentPoint attachmentPoint;
        if (index < 0 || index >= this.attachmentPoints.length || (attachmentPoint = this.attachmentPoints[index]) == null) {
            return null;
        }
        return attachmentPoint.getMatrix();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.avatar.SLSkeleton
    public float getBodySize() {
        return this.bodySize;
    }

    public final float[] getMorphParams$app_debug(MeshIndex meshIndex) {
        Intrinsics.checkNotNullParameter(meshIndex, "meshIndex");
        return this.partMorphParams.get(meshIndex);
    }

    /* JADX INFO: renamed from: getPelvisOffset$app_debug, reason: from getter */
    public final float getPelvisOffset() {
        return this.pelvisOffset;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.avatar.SLSkeleton
    public float getPelvisToFoot() {
        return this.pelvisToFoot;
    }

    public final boolean needForceAnimate() {
        return this.forceAnimate.getAndSet(false);
    }

    public final boolean isForceAnimate() {
        return this.forceAnimate.get();
    }

    public final void setForceAnimate() {
        this.forceAnimate.set(true);
    }

    /* JADX INFO: compiled from: AvatarSkeleton.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton$Companion;", "", "()V", "NUM_ANIMATED_BONES", "", "NUM_ATTACHMENT_POINTS", "getDrivenWeight", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "avatarParam", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$AvatarParam;", "drivenParam", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$DrivenParam;", "avatarParam2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float getDrivenWeight(float value, SLAvatarParams.AvatarParam avatarParam, SLAvatarParams.DrivenParam drivenParam, SLAvatarParams.AvatarParam avatarParam2) {
            Intrinsics.checkNotNullParameter(avatarParam, "avatarParam");
            Intrinsics.checkNotNullParameter(drivenParam, "drivenParam");
            Intrinsics.checkNotNullParameter(avatarParam2, "avatarParam2");
            float minValue = avatarParam.minValue;
            float maxValue = avatarParam.maxValue;
            float minValue2 = avatarParam2.minValue;
            float maxValue2 = avatarParam2.maxValue;
            if (value <= drivenParam.min1) {
                return (!((drivenParam.min1 > drivenParam.max1 ? 1 : (drivenParam.min1 == drivenParam.max1 ? 0 : -1)) == 0) || drivenParam.min1 > minValue) ? minValue2 : maxValue2;
            }
            if (value <= drivenParam.max1) {
                return ((maxValue2 - minValue2) * ((value - drivenParam.min1) / (drivenParam.max1 - drivenParam.min1))) + minValue2;
            }
            if (value <= drivenParam.max2) {
                return maxValue2;
            }
            if (value <= drivenParam.min2) {
                return ((minValue2 - maxValue2) * ((value - drivenParam.max2) / (drivenParam.min2 - drivenParam.max2))) + maxValue2;
            }
            return drivenParam.max2 < maxValue ? minValue2 : maxValue2;
        }
    }
}
