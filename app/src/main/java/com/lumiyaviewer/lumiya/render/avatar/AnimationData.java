package com.lumiyaviewer.lumiya.render.avatar;

import android.util.SparseArray;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.exifinterface.media.ExifInterface;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBone;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.utils.LittleEndianDataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AnimationData.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\b\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 52\u00020\u0001:\u0006012345B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u001b\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u001b0\u001a2\u0006\u0010\u001c\u001a\u00020\u001dH\u0000¢\u0006\u0002\b\u001eJ\u0006\u0010\u001f\u001a\u00020 J\u0018\u0010!\u001a\u00020\b2\u0006\u0010\"\u001a\u00020\b2\u0006\u0010#\u001a\u00020\bH\u0002J\u0010\u0010$\u001a\u00020\b2\u0006\u0010\"\u001a\u00020\bH\u0002J\u0010\u0010%\u001a\u00020\b2\u0006\u0010\"\u001a\u00020\bH\u0002J\u0018\u0010%\u001a\u00020\b2\u0006\u0010\"\u001a\u00020\b2\u0006\u0010#\u001a\u00020\bH\u0002J\u0006\u0010&\u001a\u00020\nJ5\u0010'\u001a\u00020\u00172\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020)2\u0006\u0010+\u001a\u00020)2\u0006\u0010,\u001a\u00020\u00172\u0006\u0010-\u001a\u00020.H\u0000¢\u0006\u0002\b/R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u000e\u0010\r\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00066"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "", "animationUUID", "Ljava/util/UUID;", "inputStream", "Ljava/io/InputStream;", "(Ljava/util/UUID;Ljava/io/InputStream;)V", "animLength", "", "animPriority", "", "getAnimationUUID", "()Ljava/util/UUID;", "easeInTime", "easeOutTime", "expressionName", "", "handPose", "inPoint", "jointSets", "Landroid/util/SparseArray;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointSet;", "loop", "", "outPoint", "createRunningAnimations", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "avatarRunningSequence", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "createRunningAnimations$app_debug", "dumpAnimationData", "", "getInAnimationTime", "elapsed", "stopElapsed", "getInFactor", "getOutFactor", "getPriority", "updateAnimationTiming", "currentTime", "", "startTime", "stopTime", "dontEaseIn", "animationTiming", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationTiming;", "updateAnimationTiming$app_debug", "AnimationJointData", "AnimationJointSet", "AnimationKeyframe", "AnimationPosKeyframe", "AnimationRotKeyframe", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AnimationData {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float LL_MAX_PELVIS_OFFSET = 5.0f;
    private final float animLength;
    private final int animPriority;
    private final UUID animationUUID;
    private final float easeInTime;
    private final float easeOutTime;
    private final String expressionName;
    private final int handPose;
    private final float inPoint;
    private final SparseArray<AnimationJointSet> jointSets;
    private final boolean loop;
    private final float outPoint;

    @JvmStatic
    public static final float cubicStep(float f) {
        return INSTANCE.cubicStep(f);
    }

    public AnimationData(UUID animationUUID, InputStream inputStream) throws IOException {
        int animatedIndex;
        Intrinsics.checkNotNullParameter(animationUUID, "animationUUID");
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        this.animationUUID = animationUUID;
        this.jointSets = new SparseArray<>();
        LittleEndianDataInputStream littleEndianDataInputStream = new LittleEndianDataInputStream(inputStream);
        littleEndianDataInputStream.skipBytes(4);
        this.animPriority = littleEndianDataInputStream.readInt();
        this.animLength = littleEndianDataInputStream.readFloat();
        this.expressionName = littleEndianDataInputStream.readZeroTerminatedString();
        this.inPoint = littleEndianDataInputStream.readFloat();
        this.outPoint = littleEndianDataInputStream.readFloat();
        this.loop = littleEndianDataInputStream.readInt() != 0;
        this.easeInTime = littleEndianDataInputStream.readFloat();
        this.easeOutTime = littleEndianDataInputStream.readFloat();
        this.handPose = littleEndianDataInputStream.readInt();
        int readInt = littleEndianDataInputStream.readInt();
        for (int j = 0; j < readInt; j++) {
            SLSkeletonBoneID skeletonBoneID = SLSkeletonBoneID.bones.get(littleEndianDataInputStream.readZeroTerminatedString());
            AnimationJointData animationJointData = new AnimationJointData(littleEndianDataInputStream, this.animLength);
            if (skeletonBoneID != null && (animatedIndex = skeletonBoneID.getAnimatedIndex()) >= 0) {
                AnimationJointSet animationJointSet = this.jointSets.get(animationJointData.getPriority());
                if (animationJointSet == null) {
                    animationJointSet = new AnimationJointSet(this.animationUUID, this.animLength, animationJointData.getPriority());
                    this.jointSets.put(animationJointData.getPriority(), animationJointSet);
                }
                animationJointSet.addJointData$app_debug(animatedIndex, animationJointData);
            }
        }
    }

    public final UUID getAnimationUUID() {
        return this.animationUUID;
    }

    /* JADX INFO: compiled from: AnimationData.kt */
    @Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0014\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0000\u0018\u0000 )2\u00020\u0001:\u0001)B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006Jq\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u001a\u001a\u00020\u00052\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001c0\f2\f\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\f2\u0006\u0010\u001f\u001a\u00020\b2\u0006\u0010 \u001a\u00020\u00052\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020\"2\u0006\u0010$\u001a\u00020\u001c2\u0006\u0010%\u001a\u00020\u001e¢\u0006\u0002\u0010&J\b\u0010'\u001a\u00020(H\u0016R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0019\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f¢\u0006\n\n\u0002\u0010\u0010\u001a\u0004\b\u000e\u0010\u000fR\u0019\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00120\f¢\u0006\n\n\u0002\u0010\u0015\u001a\u0004\b\u0013\u0010\u0014¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointData;", "", "littleEndianDataInputStream", "Lcom/lumiyaviewer/lumiya/utils/LittleEndianDataInputStream;", "animLength", "", "(Lcom/lumiyaviewer/lumiya/utils/LittleEndianDataInputStream;F)V", "Priority", "", "getPriority", "()I", "posKeyframes", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationPosKeyframe;", "getPosKeyframes", "()[Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationPosKeyframe;", "[Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationPosKeyframe;", "rotKeyframes", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationRotKeyframe;", "getRotKeyframes", "()[Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationRotKeyframe;", "[Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationRotKeyframe;", "animate", "", "skeletonBone", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "time", "quaternions", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "vector3s", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "index", "factor", "floats", "", "floats2", "quaternion", "vector3", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;FF[Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;IF[F[FLcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "toString", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnimationJointData {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        private final int Priority;
        private final AnimationPosKeyframe[] posKeyframes;
        private final AnimationRotKeyframe[] rotKeyframes;

        public AnimationJointData(LittleEndianDataInputStream littleEndianDataInputStream, float animLength) throws IOException {
            float f;
            Intrinsics.checkNotNullParameter(littleEndianDataInputStream, "littleEndianDataInputStream");
            this.Priority = littleEndianDataInputStream.readInt();
            int readInt = littleEndianDataInputStream.readInt();
            readInt = (readInt < 0 || readInt > 10000) ? 0 : readInt;
            AnimationRotKeyframe[] animationRotKeyframeArr = new AnimationRotKeyframe[readInt];
            int i = 0;
            while (true) {
                f = 0.0f;
                if (i >= readInt) {
                    break;
                }
                animationRotKeyframeArr[i] = new AnimationRotKeyframe(INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), 0.0f, animLength), LLQuaternion.INSTANCE.unpackFromVector3(new LLVector3(INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), -1.0f, 1.0f), INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), -1.0f, 1.0f), INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), -1.0f, 1.0f))));
                i++;
            }
            this.rotKeyframes = animationRotKeyframeArr;
            int readInt2 = littleEndianDataInputStream.readInt();
            readInt2 = (readInt2 < 0 || readInt2 > 10000) ? 0 : readInt2;
            AnimationPosKeyframe[] animationPosKeyframeArr = new AnimationPosKeyframe[readInt2];
            int i2 = 0;
            while (i2 < readInt2) {
                animationPosKeyframeArr[i2] = new AnimationPosKeyframe(INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), f, animLength), new LLVector3(INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), -5.0f, AnimationData.LL_MAX_PELVIS_OFFSET), INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), -5.0f, AnimationData.LL_MAX_PELVIS_OFFSET), INSTANCE.uint16ToFloat(littleEndianDataInputStream.readUnsignedShort(), -5.0f, AnimationData.LL_MAX_PELVIS_OFFSET)));
                i2++;
                f = 0.0f;
            }
            this.posKeyframes = animationPosKeyframeArr;
        }

        public final int getPriority() {
            return this.Priority;
        }

        public final AnimationPosKeyframe[] getPosKeyframes() {
            return this.posKeyframes;
        }

        public final AnimationRotKeyframe[] getRotKeyframes() {
            return this.rotKeyframes;
        }

        public final void animate(SLSkeletonBone skeletonBone, float animLength, float time, LLQuaternion[] quaternions, LLVector3[] vector3s, int index, float factor, float[] floats, float[] floats2, LLQuaternion quaternion, LLVector3 vector3) {
            Intrinsics.checkNotNullParameter(quaternions, "quaternions");
            Intrinsics.checkNotNullParameter(vector3s, "vector3s");
            Intrinsics.checkNotNullParameter(floats, "floats");
            Intrinsics.checkNotNullParameter(floats2, "floats2");
            Intrinsics.checkNotNullParameter(quaternion, "quaternion");
            Intrinsics.checkNotNullParameter(vector3, "vector3");
            if (!(this.posKeyframes.length == 0)) {
                float posFactor = floats2[index] * factor;
                INSTANCE.animateArray(animLength, time, vector3, this.posKeyframes);
                if (skeletonBone != null && skeletonBone.getBoneID() != SLSkeletonBoneID.mPelvis) {
                    vector3.sub(skeletonBone.getBasePosition());
                }
                vector3s[index].addMul(vector3, posFactor);
                floats2[index] = floats2[index] - posFactor;
            }
            if (!(this.rotKeyframes.length == 0)) {
                float rotFactor = floats[index] * factor;
                INSTANCE.animateArray(animLength, time, quaternion, this.rotKeyframes);
                /* BUILD 9.177 lean: hemisphere-align
                 * this contribution to the accumulator
                 * before the weighted sum (Linden
                 * nlerp negates on dot<0). setLerp can
                 * sample w<0 quats; summing opposite
                 * hemispheres rotates the wrong way
                 * -- a real lean normalise cannot fix. */
                com.lumiyaviewer.lumiya.render.Perf9177
                        .alignSign9177(
                                quaternions[index],
                                quaternion);
                quaternions[index].addMul(quaternion, rotFactor);
                floats[index] = floats[index] - rotFactor;
            }
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Priority ").append(this.Priority);
            sb.append(", pos frames ").append(this.posKeyframes.length).append("[");
            for (AnimationPosKeyframe keyframe : this.posKeyframes) {
                sb.append(keyframe.toString());
            }
            sb.append("], rot frames ").append(this.rotKeyframes.length).append("[");
            for (AnimationRotKeyframe keyframe2 : this.rotKeyframes) {
                sb.append(keyframe2.toString());
            }
            sb.append("]");
            String string = sb.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            return string;
        }

        /* JADX INFO: compiled from: AnimationData.kt */
        @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002JA\u0010\u0003\u001a\u00020\u0004\"\u0004\b\u0000\u0010\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u0002H\u00052\u0014\u0010\n\u001a\u0010\u0012\f\b\u0001\u0012\b\u0012\u0004\u0012\u0002H\u00050\f0\u000bH\u0002¢\u0006\u0002\u0010\rJ\u001e\u0010\u000e\u001a\u00020\u00072\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u0007¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointData$Companion;", "", "()V", "animateArray", "", ExifInterface.GPS_DIRECTION_TRUE, "animLength", "", "time", TypedValues.AttributesType.S_TARGET, "keyframes", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationKeyframe;", "(FFLjava/lang/Object;[Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationKeyframe;)Z", "uint16ToFloat", "i", "", "min", "max", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            /* JADX INFO: Access modifiers changed from: private */
            public final <T> boolean animateArray(float animLength, float time, T target, AnimationKeyframe<T>[] keyframes) {
                if (keyframes.length == 1) {
                    keyframes[0].setTransform(target);
                    return true;
                }
                int length = keyframes.length;
                for (int i = 0; i < length; i++) {
                    if (time <= keyframes[i].getTime()) {
                        if (time == keyframes[i].getTime()) {
                            keyframes[i].setTransform(target);
                        } else {
                            int prev = i - 1;
                            if (prev < 0) {
                                prev = 0;
                            }
                            if (prev == i) {
                                keyframes[i].setTransform(target);
                            } else {
                                float nextTime = keyframes[i].getTime();
                                float prevTime = keyframes[prev].getTime();
                                if (prevTime > nextTime) {
                                    prevTime -= animLength;
                                }
                                if (prevTime == nextTime) {
                                    keyframes[i].setTransform(target);
                                } else {
                                    keyframes[prev].setInterpolated(target, (nextTime - time) / (nextTime - prevTime), keyframes[i], (time - prevTime) / (nextTime - prevTime));
                                }
                            }
                        }
                        return true;
                    }
                }
                /* BUILD 9.177 lean: sample time past
                 * the last keyframe. Pre-9.177 this
                 * returned false and both callers
                 * ignored it, blending the stale
                 * scratch target (previous joint or
                 * animation) at full weight -- a
                 * wrong-joint rotation injected for
                 * the tail of the track. Hold the
                 * last keyframe instead, symmetric
                 * with the before-first-key hold. */
                keyframes[length - 1]
                        .setTransform(target);
                com.lumiyaviewer.lumiya.render.Perf9177
                        .keyClamp9177++;
                return true;
            }

            public final float uint16ToFloat(int i, float min, float max) {
                float range = max - min;
                float value = (i * 1.5259022E-5f * range) + min;
                if (Math.abs(value) < 1.5259022E-5f * range) {
                    return 0.0f;
                }
                return value;
            }
        }
    }

    /* JADX INFO: compiled from: AnimationData.kt */
    @Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u001f\b\u0000\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u001d\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00072\u0006\u0010\u0011\u001a\u00020\u000bH\u0000¢\u0006\u0002\b\u0012JK\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u00192\f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u001d0\u001c2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u001f0\u001cH\u0000¢\u0006\u0004\b \u0010!J\r\u0010\"\u001a\u00020\u000fH\u0000¢\u0006\u0002\b#R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointSet;", "", "animationUUID", "Ljava/util/UUID;", "animLength", "", "priority", "", "(Ljava/util/UUID;FI)V", "jointAnims", "Landroid/util/SparseArray;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointData;", "getPriority", "()I", "addJointData", "", "index", "data", "addJointData$app_debug", "animate", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "animationTiming", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationTiming;", "floats", "", "floats2", "quaternions", "", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "vector3s", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "animate$app_debug", "(Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;Lcom/lumiyaviewer/lumiya/render/avatar/AnimationTiming;[F[F[Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "dumpJoints", "dumpJoints$app_debug", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnimationJointSet {
        private final float animLength;
        private final UUID animationUUID;
        private final SparseArray<AnimationJointData> jointAnims;
        private final int priority;

        public AnimationJointSet(UUID animationUUID, float animLength, int priority) {
            Intrinsics.checkNotNullParameter(animationUUID, "animationUUID");
            this.animationUUID = animationUUID;
            this.animLength = animLength;
            this.priority = priority;
            this.jointAnims = new SparseArray<>();
        }

        public final int getPriority() {
            return this.priority;
        }

        public final void addJointData$app_debug(int index, AnimationJointData data) {
            Intrinsics.checkNotNullParameter(data, "data");
            this.jointAnims.put(index, data);
        }

        public final void animate$app_debug(AvatarSkeleton avatarSkeleton, AnimationTiming animationTiming, float[] floats, float[] floats2, LLQuaternion[] quaternions, LLVector3[] vector3s) {
            Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
            Intrinsics.checkNotNullParameter(animationTiming, "animationTiming");
            Intrinsics.checkNotNullParameter(floats, "floats");
            Intrinsics.checkNotNullParameter(floats2, "floats2");
            Intrinsics.checkNotNullParameter(quaternions, "quaternions");
            Intrinsics.checkNotNullParameter(vector3s, "vector3s");
            float inAnimationTime = animationTiming.inAnimationTime;
            float factor = animationTiming.inFactor * animationTiming.outFactor;
            if (factor > 0.0f) {
                LLQuaternion quaternion = new LLQuaternion();
                LLVector3 vector3 = new LLVector3();
                int i = 0;
                for (int size = this.jointAnims.size(); i < size; size = size) {
                    int keyAt = this.jointAnims.keyAt(i);
                    this.jointAnims.valueAt(i).animate(avatarSkeleton.getAnimatedBone(keyAt), this.animLength, inAnimationTime, quaternions, vector3s, keyAt, factor, floats, floats2, quaternion, vector3);
                    i++;
                }
            }
        }

        public final void dumpJoints$app_debug() {
            Debug.Printf("Anim -- joint set -- length %f prio %d joints %d", Float.valueOf(this.animLength), Integer.valueOf(this.priority), Integer.valueOf(this.jointAnims.size()));
            int size = this.jointAnims.size();
            for (int i = 0; i < size; i++) {
                Debug.Printf("Anim -- joint[%d] - jointIndex %d, %s", Integer.valueOf(i), Integer.valueOf(this.jointAnims.keyAt(i)), this.jointAnims.valueAt(i).toString());
            }
        }
    }

    /* JADX INFO: compiled from: AnimationData.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\b\b \u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\r\u0010\b\u001a\u00028\u0000H&¢\u0006\u0002\u0010\tJ3\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00028\u00002\u0006\u0010\r\u001a\u00020\u00042\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00028\u00000\u00002\u0006\u0010\u000f\u001a\u00020\u0004H&¢\u0006\u0002\u0010\u0010J\u0015\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00028\u0000H&¢\u0006\u0002\u0010\u0012R\u0011\u0010\u0003\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationKeyframe;", ExifInterface.GPS_DIRECTION_TRUE, "", "time", "", "(F)V", "getTime", "()F", "getTransform", "()Ljava/lang/Object;", "setInterpolated", "", TypedValues.AttributesType.S_TARGET, "weight1", "other", "weight2", "(Ljava/lang/Object;FLcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationKeyframe;F)V", "setTransform", "(Ljava/lang/Object;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static abstract class AnimationKeyframe<T> {
        private final float time;

        /* JADX INFO: renamed from: getTransform */
        public abstract T getQuaternion();

        public abstract void setInterpolated(T target, float weight1, AnimationKeyframe<T> other, float weight2);

        public abstract void setTransform(T target);

        public AnimationKeyframe(float time) {
            this.time = time;
        }

        public final float getTime() {
            return this.time;
        }
    }

    /* JADX INFO: compiled from: AnimationData.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0000\b\u0000\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0002¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\u0002H\u0016J.\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u00022\u0006\u0010\u000b\u001a\u00020\u00042\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00020\u00012\u0006\u0010\r\u001a\u00020\u0004H\u0016J\u0010\u0010\u000e\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0002H\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016R\u000e\u0010\u0005\u001a\u00020\u0002X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationPosKeyframe;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationKeyframe;", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "time", "", "position", "(FLcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "getTransform", "setInterpolated", "", TypedValues.AttributesType.S_TARGET, "weight1", "other", "weight2", "setTransform", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnimationPosKeyframe extends AnimationKeyframe<LLVector3> {
        private final LLVector3 position;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnimationPosKeyframe(float time, LLVector3 position) {
            super(time);
            Intrinsics.checkNotNullParameter(position, "position");
            this.position = position;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.lumiyaviewer.lumiya.render.avatar.AnimationData.AnimationKeyframe
        /* JADX INFO: renamed from: getTransform, reason: from getter */
        public LLVector3 getQuaternion() {
            return this.position;
        }

        @Override // com.lumiyaviewer.lumiya.render.avatar.AnimationData.AnimationKeyframe
        public void setInterpolated(LLVector3 target, float weight1, AnimationKeyframe<LLVector3> other, float weight2) {
            Intrinsics.checkNotNullParameter(target, "target");
            Intrinsics.checkNotNullParameter(other, "other");
            target.setLerp(this.position, weight1, other.getQuaternion(), weight2);
        }

        @Override // com.lumiyaviewer.lumiya.render.avatar.AnimationData.AnimationKeyframe
        public void setTransform(LLVector3 target) {
            Intrinsics.checkNotNullParameter(target, "target");
            target.set(this.position);
        }

        public String toString() {
            return this.position.toString();
        }
    }

    /* JADX INFO: compiled from: AnimationData.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0000\b\u0000\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0002¢\u0006\u0002\u0010\u0006J\b\u0010\u0007\u001a\u00020\u0002H\u0016J.\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u00022\u0006\u0010\u000b\u001a\u00020\u00042\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00020\u00012\u0006\u0010\r\u001a\u00020\u0004H\u0016J\u0010\u0010\u000e\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0002H\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016R\u000e\u0010\u0005\u001a\u00020\u0002X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationRotKeyframe;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationKeyframe;", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "time", "", "quaternion", "(FLcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;)V", "getTransform", "setInterpolated", "", TypedValues.AttributesType.S_TARGET, "weight1", "other", "weight2", "setTransform", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnimationRotKeyframe extends AnimationKeyframe<LLQuaternion> {
        private final LLQuaternion quaternion;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnimationRotKeyframe(float time, LLQuaternion quaternion) {
            super(time);
            Intrinsics.checkNotNullParameter(quaternion, "quaternion");
            this.quaternion = quaternion;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.lumiyaviewer.lumiya.render.avatar.AnimationData.AnimationKeyframe
        /* JADX INFO: renamed from: getTransform, reason: from getter */
        public LLQuaternion getQuaternion() {
            return this.quaternion;
        }

        @Override // com.lumiyaviewer.lumiya.render.avatar.AnimationData.AnimationKeyframe
        public void setInterpolated(LLQuaternion target, float weight1, AnimationKeyframe<LLQuaternion> other, float weight2) {
            Intrinsics.checkNotNullParameter(target, "target");
            Intrinsics.checkNotNullParameter(other, "other");
            target.setLerp(this.quaternion, weight1, other.getQuaternion(), weight2);
        }

        @Override // com.lumiyaviewer.lumiya.render.avatar.AnimationData.AnimationKeyframe
        public void setTransform(LLQuaternion target) {
            Intrinsics.checkNotNullParameter(target, "target");
            target.set(this.quaternion);
        }

        public String toString() {
            return this.quaternion.toString();
        }
    }

    public final ImmutableList<AvatarRunningAnimation> createRunningAnimations$app_debug(AvatarRunningSequence avatarRunningSequence) {
        Intrinsics.checkNotNullParameter(avatarRunningSequence, "avatarRunningSequence");
        int size = this.jointSets.size();
        Debug.Printf("Animation: creating anims: %d anims", Integer.valueOf(size));
        ImmutableList.Builder builder = ImmutableList.builder();
        for (int i = 0; i < size; i++) {
            AnimationJointSet animationJointSetValueAt = this.jointSets.valueAt(i);
            Intrinsics.checkNotNullExpressionValue(animationJointSetValueAt, "valueAt(...)");
            builder.add(new AvatarRunningAnimation(avatarRunningSequence, animationJointSetValueAt));
        }
        ImmutableList<AvatarRunningAnimation> immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        return immutableListBuild;
    }

    public final void dumpAnimationData() {
        Debug.Printf("Animation -- dump -- priority %d length %f joint sets %d (inPoint %f outPoint %f loop %b easeIn %f easeOut %f)", Integer.valueOf(this.animPriority), Float.valueOf(this.animLength), Integer.valueOf(this.jointSets.size()), Float.valueOf(this.inPoint), Float.valueOf(this.outPoint), Boolean.valueOf(this.loop), Float.valueOf(this.easeInTime), Float.valueOf(this.easeOutTime));
        int size = this.jointSets.size();
        for (int i = 0; i < size; i++) {
            Debug.Printf("Anim -- joint set %d: prio %d", Integer.valueOf(i), Integer.valueOf(this.jointSets.keyAt(i)));
            this.jointSets.valueAt(i).dumpJoints$app_debug();
        }
        Debug.Printf("Animation -- dump end", new Object[0]);
    }

    /* JADX INFO: renamed from: getPriority, reason: from getter */
    public final int getAnimPriority() {
        return this.animPriority;
    }

    public final boolean updateAnimationTiming$app_debug(long currentTime, long startTime, long stopTime, boolean dontEaseIn, AnimationTiming animationTiming) {
        Intrinsics.checkNotNullParameter(animationTiming, "animationTiming");
        float elapsed = (currentTime - startTime) / 1000.0f;
        float stopElapsed = (stopTime == -1 || currentTime < stopTime) ? -1.0f : (currentTime - stopTime) / 1000.0f;
        float inAnimationTime = getInAnimationTime(elapsed, stopElapsed);
        float inFactor = getInFactor(elapsed);
        float outFactor = getOutFactor(elapsed, stopElapsed);
        float effectiveInFactor = dontEaseIn ? 1.0f : inFactor;
        boolean changed = false;
        animationTiming.runningTime = elapsed;
        if (!(animationTiming.inAnimationTime == inAnimationTime)) {
            animationTiming.inAnimationTime = inAnimationTime;
            changed = true;
        }
        if (!(animationTiming.inFactor == effectiveInFactor)) {
            animationTiming.inFactor = effectiveInFactor;
            changed = true;
        }
        if (!(animationTiming.outFactor == outFactor)) {
            animationTiming.outFactor = outFactor;
            return true;
        }
        return changed;
    }

    /* JADX INFO: compiled from: AnimationData.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$Companion;", "", "()V", "LL_MAX_PELVIS_OFFSET", "", "cubicStep", "f", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final float cubicStep(float f) {
            float clamped = Math.max(0.0f, Math.min(1.0f, f));
            return (3.0f - (2.0f * clamped)) * clamped * clamped;
        }
    }

    private final float getInAnimationTime(float elapsed, float stopElapsed) {
        float result;
        if (!this.loop) {
            return Math.min(elapsed, this.animLength);
        }
        if (elapsed < this.inPoint) {
            return elapsed;
        }
        if (stopElapsed < 0.0f) {
            return this.outPoint > this.inPoint ? this.inPoint + ((elapsed - this.inPoint) % (this.outPoint - this.inPoint)) : this.inPoint;
        }
        if (this.outPoint > this.inPoint) {
            result = ((elapsed - stopElapsed) - (((float) Math.floor((elapsed - this.inPoint) / (this.outPoint - this.inPoint))) * (this.outPoint - this.inPoint))) + stopElapsed;
        } else {
            result = this.outPoint + stopElapsed;
        }
        return Math.min(result, this.animLength);
    }

    private final float getInFactor(float elapsed) {
        if (elapsed >= this.easeInTime || this.easeInTime < 0.001f) {
            return 1.0f;
        }
        float step = INSTANCE.cubicStep(elapsed / this.easeInTime);
        if (step > 1.0f) {
            return 1.0f;
        }
        return step;
    }

    private final float getOutFactor(float elapsed) {
        float result = 1.0f;
        if (elapsed >= 0.0f) {
            if (this.easeOutTime < 0.001f) {
                return 0.0f;
            }
            result = INSTANCE.cubicStep(1.0f - (elapsed / this.easeOutTime));
            if (result < 0.0f) {
                return 0.0f;
            }
        }
        return result;
    }

    private final float getOutFactor(float elapsed, float stopElapsed) {
        float fFloor;
        if (stopElapsed < 0.0f) {
            if (this.loop) {
                return 1.0f;
            }
            float f3 = elapsed - (this.animLength - this.easeOutTime);
            if (f3 >= 0.0f) {
                return getOutFactor(f3);
            }
            return 1.0f;
        }
        if (!this.loop) {
            float effectiveStopElapsed = stopElapsed;
            float f5 = elapsed - (this.animLength - this.easeOutTime);
            if (f5 > 0.0f) {
                effectiveStopElapsed = Math.max(stopElapsed, f5);
            }
            return getOutFactor(effectiveStopElapsed);
        }
        if (this.outPoint >= this.animLength) {
            return getOutFactor(stopElapsed);
        }
        float f4 = elapsed - stopElapsed;
        if (this.outPoint > this.inPoint) {
            fFloor = (((float) Math.floor((f4 - this.inPoint) / (this.outPoint - this.inPoint))) * (this.outPoint - this.inPoint)) + this.inPoint + this.animLength;
        } else {
            fFloor = this.animLength + f4;
        }
        return getOutFactor(elapsed - Math.max(fFloor - this.easeOutTime, f4));
    }
}
