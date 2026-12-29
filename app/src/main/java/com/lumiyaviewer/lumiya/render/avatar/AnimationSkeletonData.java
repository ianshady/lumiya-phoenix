package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.Arrays;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AnimationSkeletonData.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0004\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u0005¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016J#\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00190\u0018H\u0000¢\u0006\u0002\b\u001aJ\u0006\u0010\u001b\u001a\u00020\u0004J\u0006\u0010\u001c\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u000bR\u000e\u0010\f\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\tX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0010¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSkeletonData;", "", "()V", "animMatrix", "", "animMatrixSwap", "animOffsets", "animOffsetsSwap", "animPosArray", "", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "animPriorityPosArray", "animPriorityRotArray", "animRotArray", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "animate", "", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "avatarAnimationList", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationList;", "runningAnimations", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "animate$app_debug", "getAnimMatrix", "getAnimOffsets", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AnimationSkeletonData {
    private static final int NUM_ANIMATED_BONES = 133;
    private float[] animMatrix;
    private float[] animMatrixSwap;
    private float[] animOffsets;
    private float[] animOffsetsSwap;
    private final LLVector3[] animPosArray;
    private final LLQuaternion[] animRotArray;
    private final float[] animPriorityRotArray = new float[133];
    private final float[] animPriorityPosArray = new float[133];

    public AnimationSkeletonData() {
        LLQuaternion[] lLQuaternionArr = new LLQuaternion[133];
        for (int i = 0; i < 133; i++) {
            lLQuaternionArr[i] = new LLQuaternion();
        }
        this.animRotArray = lLQuaternionArr;
        LLVector3[] lLVector3Arr = new LLVector3[133];
        for (int i2 = 0; i2 < 133; i2++) {
            lLVector3Arr[i2] = new LLVector3();
        }
        this.animPosArray = lLVector3Arr;
        this.animMatrix = new float[2128];
        this.animMatrixSwap = new float[2128];
        this.animOffsets = new float[532];
        this.animOffsetsSwap = new float[532];
        for (int i3 = 0; i3 < 133; i3++) {
            Matrix.setIdentityM(this.animMatrix, i3 * 16);
        }
        Arrays.fill(this.animOffsets, 0.0f);
    }

    public final void animate(AvatarSkeleton avatarSkeleton, AvatarAnimationList avatarAnimationList) {
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        Intrinsics.checkNotNullParameter(avatarAnimationList, "avatarAnimationList");
        Arrays.fill(this.animPriorityRotArray, 1.0f);
        Arrays.fill(this.animPriorityPosArray, 1.0f);
        for (int i = 0; i < 133; i++) {
            this.animRotArray[i].setZero();
            this.animPosArray[i].set(0.0f, 0.0f, 0.0f);
        }
        avatarAnimationList.animate(avatarSkeleton, this.animPriorityRotArray, this.animPriorityPosArray, this.animRotArray, this.animPosArray);
        for (int j = 0; j < 133; j++) {
            /* BUILD 9.176 tilt: blended joint
             * quaternions are weighted sums (turn +
             * stand/AO during sustained rotation);
             * magnitude < 1 fed straight into the
             * matrix formula is a non-orthogonal
             * shear -- the slight body tilt. Normalise
             * first (zero quat -> identity, same
             * matrix as before; unit quat unchanged). */
            float mag9176 = this.animRotArray[j]
                    .normalize();
            if (mag9176 > 0.01f
                    && Math.abs(mag9176 - 1.0f) > 0.01f) {
                com.lumiyaviewer.lumiya.render.Perf9176
                        .tiltNorm9176++;
                long dev9176 = (long) (Math.abs(
                        mag9176 - 1.0f) * 1000.0f);
                if (dev9176 > com.lumiyaviewer.lumiya
                        .render.Perf9176
                        .tiltMaxDevMilli9176) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9176.tiltMaxDevMilli9176 =
                            dev9176;
                }
            }
            if (j == 0) {
                /* BUILD 9.177 lean evidence: pelvis
                 * (animated index 0) blended tilt. */
                com.lumiyaviewer.lumiya.render.Perf9177
                        .notePelvis9177(
                                this.animRotArray[j]);
            }
            this.animRotArray[j].getInverseMatrix(this.animMatrixSwap, j * 16);
            this.animOffsetsSwap[(j * 4) + 0] = this.animPosArray[j].getX();
            this.animOffsetsSwap[(j * 4) + 1] = this.animPosArray[j].getY();
            this.animOffsetsSwap[(j * 4) + 2] = this.animPosArray[j].getZ();
            this.animOffsetsSwap[(j * 4) + 3] = 1.0f - this.animPriorityPosArray[j];
        }
        float[] matrixTemp = this.animMatrix;
        this.animMatrix = this.animMatrixSwap;
        this.animMatrixSwap = matrixTemp;
        float[] offsetsTemp = this.animOffsets;
        this.animOffsets = this.animOffsetsSwap;
        this.animOffsetsSwap = offsetsTemp;
    }

    public final void animate$app_debug(AvatarSkeleton avatarSkeleton, List<AvatarRunningAnimation> runningAnimations) {
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        Intrinsics.checkNotNullParameter(runningAnimations, "runningAnimations");
        Arrays.fill(this.animPriorityRotArray, 1.0f);
        Arrays.fill(this.animPriorityPosArray, 1.0f);
        for (int i = 0; i < 133; i++) {
            this.animRotArray[i].setZero();
            this.animPosArray[i].set(0.0f, 0.0f, 0.0f);
        }
        List<AvatarRunningAnimation> sorted = CollectionsKt.sorted(runningAnimations);
        for (AvatarRunningAnimation animation : sorted) {
            animation.animate(avatarSkeleton, this.animPriorityRotArray, this.animPriorityPosArray, this.animRotArray, this.animPosArray);
        }
        int length = this.animPriorityRotArray.length;
        for (int i2 = 0; i2 < length; i2++) {
            float remaining = 1.0f - this.animPriorityRotArray[i2];
            if (remaining > 0.01f && remaining < 1.0f) {
                float factor = 1.0f / remaining;
                LLQuaternion quaternion = this.animRotArray[i2];
                quaternion.setX(quaternion.getX() * factor);
                quaternion.setY(quaternion.getY() * factor);
                quaternion.setZ(quaternion.getZ() * factor);
                quaternion.setW(quaternion.getW() * factor);
            }
        }
        for (int j = 0; j < 133; j++) {
            /* BUILD 9.176 tilt: blended joint
             * quaternions are weighted sums (turn +
             * stand/AO during sustained rotation);
             * magnitude < 1 fed straight into the
             * matrix formula is a non-orthogonal
             * shear -- the slight body tilt. Normalise
             * first (zero quat -> identity, same
             * matrix as before; unit quat unchanged). */
            float mag9176 = this.animRotArray[j]
                    .normalize();
            if (mag9176 > 0.01f
                    && Math.abs(mag9176 - 1.0f) > 0.01f) {
                com.lumiyaviewer.lumiya.render.Perf9176
                        .tiltNorm9176++;
                long dev9176 = (long) (Math.abs(
                        mag9176 - 1.0f) * 1000.0f);
                if (dev9176 > com.lumiyaviewer.lumiya
                        .render.Perf9176
                        .tiltMaxDevMilli9176) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9176.tiltMaxDevMilli9176 =
                            dev9176;
                }
            }
            if (j == 0) {
                /* BUILD 9.177 lean evidence: pelvis
                 * (animated index 0) blended tilt. */
                com.lumiyaviewer.lumiya.render.Perf9177
                        .notePelvis9177(
                                this.animRotArray[j]);
            }
            this.animRotArray[j].getInverseMatrix(this.animMatrixSwap, j * 16);
            this.animOffsetsSwap[(j * 4) + 0] = this.animPosArray[j].getX();
            this.animOffsetsSwap[(j * 4) + 1] = this.animPosArray[j].getY();
            this.animOffsetsSwap[(j * 4) + 2] = this.animPosArray[j].getZ();
            this.animOffsetsSwap[(j * 4) + 3] = 1.0f - this.animPriorityPosArray[j];
        }
        float[] matrixTemp = this.animMatrix;
        this.animMatrix = this.animMatrixSwap;
        this.animMatrixSwap = matrixTemp;
        float[] offsetsTemp = this.animOffsets;
        this.animOffsets = this.animOffsetsSwap;
        this.animOffsetsSwap = offsetsTemp;
    }

    public final float[] getAnimMatrix() {
        return this.animMatrix;
    }

    public final float[] getAnimOffsets() {
        return this.animOffsets;
    }
}
