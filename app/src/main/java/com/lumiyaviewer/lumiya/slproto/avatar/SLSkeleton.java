package com.lumiyaviewer.lumiya.slproto.avatar;

import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.EnumMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLSkeleton.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0014\n\u0002\b\r\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010 \u001a\u00020\u001d2\u0006\u0010!\u001a\u00020\"H\u0004J\b\u0010#\u001a\u00020$H\u0016J\b\u0010%\u001a\u00020$H\u0016J\b\u0010&\u001a\u00020\u001dH\u0004R&\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\b\"\u0004\b\t\u0010\nR\u001a\u0010\u000b\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u001a\u0010\u0011\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u000e\"\u0004\b\u0013\u0010\u0010R\u001c\u0010\u0014\u001a\u0004\u0018\u00010\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u0018\u0010\u0019\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00060\u001aX\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u001b¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeleton;", "", "()V", "bones", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "getBones", "()Ljava/util/Map;", "setBones", "(Ljava/util/Map;)V", "jointMatrix", "", "getJointMatrix", "()[F", "setJointMatrix", "([F)V", "jointWorldMatrix", "getJointWorldMatrix", "setJointWorldMatrix", "rootBone", "getRootBone", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "setRootBone", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;)V", "updateBones", "", "[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "UpdateGlobalPositions", "", "animationSkeletonData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSkeletonData;", "applyJointTranslations", "meshJointTranslations", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations;", "getBodySize", "", "getPelvisToFoot", "prepareSkeleton", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLSkeleton {
    private SLSkeletonBone rootBone;
    private Map<SLSkeletonBoneID, SLSkeletonBone> bones = new EnumMap(SLSkeletonBoneID.class);
    private float[] jointMatrix = new float[SLSkeletonBoneID.VALUES.length * 16];
    private float[] jointWorldMatrix = new float[(SLSkeletonBoneID.VALUES.length + 47) * 16];
    private SLSkeletonBone[] updateBones = new SLSkeletonBone[SLSkeletonBoneID.VALUES.length];

    public final SLSkeletonBone getRootBone() {
        return this.rootBone;
    }

    public final void setRootBone(SLSkeletonBone sLSkeletonBone) {
        this.rootBone = sLSkeletonBone;
    }

    public final Map<SLSkeletonBoneID, SLSkeletonBone> getBones() {
        return this.bones;
    }

    public final void setBones(Map<SLSkeletonBoneID, SLSkeletonBone> map) {
        Intrinsics.checkNotNullParameter(map, "<set-?>");
        this.bones = map;
    }

    public final float[] getJointMatrix() {
        return this.jointMatrix;
    }

    public final void setJointMatrix(float[] fArr) {
        Intrinsics.checkNotNullParameter(fArr, "<set-?>");
        this.jointMatrix = fArr;
    }

    public final float[] getJointWorldMatrix() {
        return this.jointWorldMatrix;
    }

    public final void setJointWorldMatrix(float[] fArr) {
        Intrinsics.checkNotNullParameter(fArr, "<set-?>");
        this.jointWorldMatrix = fArr;
    }

    public void UpdateGlobalPositions(AnimationSkeletonData animationSkeletonData) {
        Intrinsics.checkNotNullParameter(animationSkeletonData, "animationSkeletonData");
        for (SLSkeletonBone skeletonBone : this.updateBones) {
            if (skeletonBone != null) {
                skeletonBone.updateGlobalPos(animationSkeletonData, this.jointMatrix, this.jointWorldMatrix);
            }
        }
    }

    protected final void applyJointTranslations(MeshJointTranslations meshJointTranslations) {
        Intrinsics.checkNotNullParameter(meshJointTranslations, "meshJointTranslations");
        for (Map.Entry<SLSkeletonBoneID, SLSkeletonBone> entry : this.bones.entrySet()) {
            float[] floats = meshJointTranslations.jointTranslations.get(entry.getKey());
            if (floats != null) {
                entry.getValue().setPositionOverride(new LLVector3(floats[0], floats[1], floats[2]));
            }
        }
    }

    public float getBodySize() {
        SLSkeletonBone skeletonBone = this.bones.get(SLSkeletonBoneID.mPelvis);
        SLSkeletonBone skeletonBone2 = this.bones.get(SLSkeletonBoneID.mSkull);
        SLSkeletonBone skeletonBone3 = this.bones.get(SLSkeletonBoneID.mHead);
        SLSkeletonBone skeletonBone4 = this.bones.get(SLSkeletonBoneID.mNeck);
        SLSkeletonBone skeletonBone5 = this.bones.get(SLSkeletonBoneID.mChest);
        SLSkeletonBone skeletonBone6 = this.bones.get(SLSkeletonBoneID.mTorso);
        if (skeletonBone == null || skeletonBone2 == null || skeletonBone3 == null || skeletonBone4 == null || skeletonBone5 == null || skeletonBone6 == null) {
            return 0.0f;
        }
        return (skeletonBone.getScaleZ() * skeletonBone6.getPositionZ()) + (skeletonBone4.getPositionZ() * skeletonBone5.getScaleZ()) + getPelvisToFoot() + (((float) Math.sqrt(2.0d)) * skeletonBone2.getPositionZ() * skeletonBone3.getScaleZ()) + (skeletonBone3.getPositionZ() * skeletonBone4.getScaleZ()) + (skeletonBone5.getPositionZ() * skeletonBone6.getScaleZ());
    }

    public float getPelvisToFoot() {
        SLSkeletonBone skeletonBone = this.bones.get(SLSkeletonBoneID.mPelvis);
        SLSkeletonBone skeletonBone2 = this.bones.get(SLSkeletonBoneID.mHipLeft);
        SLSkeletonBone skeletonBone3 = this.bones.get(SLSkeletonBoneID.mKneeLeft);
        SLSkeletonBone skeletonBone4 = this.bones.get(SLSkeletonBoneID.mAnkleLeft);
        SLSkeletonBone skeletonBone5 = this.bones.get(SLSkeletonBoneID.mFootLeft);
        if (skeletonBone == null || skeletonBone2 == null || skeletonBone3 == null || skeletonBone4 == null || skeletonBone5 == null) {
            return 0.0f;
        }
        return (((skeletonBone.getScaleZ() * skeletonBone2.getPositionZ()) - (skeletonBone2.getScaleZ() * skeletonBone3.getPositionZ())) - (skeletonBone4.getPositionZ() * skeletonBone3.getScaleZ())) - (skeletonBone5.getPositionZ() * skeletonBone4.getScaleZ());
    }

    protected final void prepareSkeleton() {
        SLSkeletonBone sLSkeletonBone = this.rootBone;
        if (sLSkeletonBone != null) {
            sLSkeletonBone.prepareSkeleton(this.updateBones, 0);
        }
    }
}
