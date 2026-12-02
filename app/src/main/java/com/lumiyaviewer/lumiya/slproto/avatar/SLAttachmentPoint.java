package com.lumiyaviewer.lumiya.slproto.avatar;

import androidx.constraintlayout.motion.widget.Key;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAttachmentPoint.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000f\u0018\u0000 \u001c2\u00020\u0001:\u0001\u001cBA\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u000e¢\u0006\u0002\u0010\u000fR\u0013\u0010\t\u001a\u0004\u0018\u00010\n¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\u0014R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0013R\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001b¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAttachmentPoint;", "", "id", "", "name", "", "nonHUDindex", "isHUD", "", "bone", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "position", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", Key.ROTATION, "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "(ILjava/lang/String;IZLcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;)V", "getBone", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "getId", "()I", "()Z", "getName", "()Ljava/lang/String;", "getNonHUDindex", "getPosition", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "getRotation", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLAttachmentPoint {
    public static final int NON_HUD_ATTACHMENT_POINTS = 47;
    public static final int NUM_ATTACHMENT_POINTS = 56;
    private final SLSkeletonBoneID bone;
    private final int id;
    private final boolean isHUD;
    private final String name;
    private final int nonHUDindex;
    private final LLVector3 position;
    private final LLQuaternion rotation;
    public static final int[] nonHUDpoints = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55};
    public static final SLAttachmentPoint[] attachmentPoints = new SLAttachmentPoint[56];
    public static final Map<String, SLAttachmentPoint> pointsByName = new HashMap();

    private SLAttachmentPoint(int id, String name, int nonHUDindex, boolean isHUD, SLSkeletonBoneID bone, LLVector3 position, LLQuaternion rotation) {
        this.id = id;
        this.name = name;
        this.nonHUDindex = nonHUDindex;
        this.isHUD = isHUD;
        this.bone = bone;
        this.position = position;
        this.rotation = rotation;
    }

    public final int getId() {
        return this.id;
    }

    public final String getName() {
        return this.name;
    }

    public final int getNonHUDindex() {
        return this.nonHUDindex;
    }

    /* JADX INFO: renamed from: isHUD, reason: from getter */
    public final boolean getIsHUD() {
        return this.isHUD;
    }

    public final SLSkeletonBoneID getBone() {
        return this.bone;
    }

    public final LLVector3 getPosition() {
        return this.position;
    }

    public final LLQuaternion getRotation() {
        return this.rotation;
    }

    static {
        attachmentPoints[1] = new SLAttachmentPoint(1, "Chest", 0, false, SLSkeletonBoneID.mChest, new LLVector3(0.15f, 0.0f, -0.1f), new LLQuaternion(0.5f, 0.5f, 0.5f, 0.5f));
        attachmentPoints[2] = new SLAttachmentPoint(2, "Skull", 1, false, SLSkeletonBoneID.mHead, new LLVector3(0.0f, 0.0f, 0.15f), new LLQuaternion(0.0f, 0.0f, 0.707107f, 0.707107f));
        attachmentPoints[3] = new SLAttachmentPoint(3, "Left Shoulder", 2, false, SLSkeletonBoneID.mCollarLeft, new LLVector3(0.0f, 0.0f, 0.08f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[4] = new SLAttachmentPoint(4, "Right Shoulder", 3, false, SLSkeletonBoneID.mCollarRight, new LLVector3(0.0f, 0.0f, 0.08f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[5] = new SLAttachmentPoint(5, "Left Hand", 4, false, SLSkeletonBoneID.mWristLeft, new LLVector3(0.0f, 0.08f, -0.02f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[6] = new SLAttachmentPoint(6, "Right Hand", 5, false, SLSkeletonBoneID.mWristRight, new LLVector3(0.0f, -0.08f, -0.02f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[7] = new SLAttachmentPoint(7, "Left Foot", 6, false, SLSkeletonBoneID.mFootLeft, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[8] = new SLAttachmentPoint(8, "Right Foot", 7, false, SLSkeletonBoneID.mFootRight, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[9] = new SLAttachmentPoint(9, "Spine", 8, false, SLSkeletonBoneID.mChest, new LLVector3(-0.15f, 0.0f, -0.1f), new LLQuaternion(-0.5f, -0.5f, 0.5f, 0.5f));
        attachmentPoints[10] = new SLAttachmentPoint(10, "Pelvis", 9, false, SLSkeletonBoneID.mPelvis, new LLVector3(0.0f, 0.0f, -0.15f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[11] = new SLAttachmentPoint(11, "Mouth", 10, false, SLSkeletonBoneID.mHead, new LLVector3(0.12f, 0.0f, 0.001f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[12] = new SLAttachmentPoint(12, "Chin", 11, false, SLSkeletonBoneID.mHead, new LLVector3(0.12f, 0.0f, -0.04f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[13] = new SLAttachmentPoint(13, "Left Ear", 12, false, SLSkeletonBoneID.mHead, new LLVector3(0.015f, 0.08f, 0.017f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[14] = new SLAttachmentPoint(14, "Right Ear", 13, false, SLSkeletonBoneID.mHead, new LLVector3(0.015f, -0.08f, 0.017f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[15] = new SLAttachmentPoint(15, "Left Eyeball", 14, false, SLSkeletonBoneID.mEyeLeft, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[16] = new SLAttachmentPoint(16, "Right Eyeball", 15, false, SLSkeletonBoneID.mEyeRight, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[17] = new SLAttachmentPoint(17, "Nose", 16, false, SLSkeletonBoneID.mHead, new LLVector3(0.1f, 0.0f, 0.05f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[18] = new SLAttachmentPoint(18, "R Upper Arm", 17, false, SLSkeletonBoneID.mShoulderRight, new LLVector3(0.01f, -0.13f, 0.01f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[19] = new SLAttachmentPoint(19, "R Forearm", 18, false, SLSkeletonBoneID.mElbowRight, new LLVector3(0.0f, -0.12f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[20] = new SLAttachmentPoint(20, "L Upper Arm", 19, false, SLSkeletonBoneID.mShoulderLeft, new LLVector3(0.01f, 0.15f, -0.01f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[21] = new SLAttachmentPoint(21, "L Forearm", 20, false, SLSkeletonBoneID.mElbowLeft, new LLVector3(0.0f, 0.113f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[22] = new SLAttachmentPoint(22, "Right Hip", 21, false, SLSkeletonBoneID.mHipRight, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[23] = new SLAttachmentPoint(23, "R Upper Leg", 22, false, SLSkeletonBoneID.mHipRight, new LLVector3(-0.017f, 0.041f, -0.31f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[24] = new SLAttachmentPoint(24, "R Lower Leg", 23, false, SLSkeletonBoneID.mKneeRight, new LLVector3(-0.044f, -0.007f, -0.262f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[25] = new SLAttachmentPoint(25, "Left Hip", 24, false, SLSkeletonBoneID.mHipLeft, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[26] = new SLAttachmentPoint(26, "L Upper Leg", 25, false, SLSkeletonBoneID.mHipLeft, new LLVector3(-0.019f, -0.034f, -0.31f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[27] = new SLAttachmentPoint(27, "L Lower Leg", 26, false, SLSkeletonBoneID.mKneeLeft, new LLVector3(-0.044f, -0.007f, -0.261f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[28] = new SLAttachmentPoint(28, "Stomach", 27, false, SLSkeletonBoneID.mPelvis, new LLVector3(0.092f, 0.0f, 0.088f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[29] = new SLAttachmentPoint(29, "Left Pec", 28, false, SLSkeletonBoneID.mTorso, new LLVector3(0.104f, 0.082f, 0.247f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[30] = new SLAttachmentPoint(30, "Right Pec", 29, false, SLSkeletonBoneID.mTorso, new LLVector3(0.104f, -0.082f, 0.247f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[31] = new SLAttachmentPoint(31, "Center 2", -1, true, null, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[32] = new SLAttachmentPoint(32, "Top Right", -1, true, null, new LLVector3(0.0f, -0.5f, 0.5f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[33] = new SLAttachmentPoint(33, "Top", -1, true, null, new LLVector3(0.0f, 0.0f, 0.5f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[34] = new SLAttachmentPoint(34, "Top Left", -1, true, null, new LLVector3(0.0f, 0.5f, 0.5f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[35] = new SLAttachmentPoint(35, "Center", -1, true, null, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[36] = new SLAttachmentPoint(36, "Bottom Left", -1, true, null, new LLVector3(0.0f, 0.5f, -0.5f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[37] = new SLAttachmentPoint(37, "Bottom", -1, true, null, new LLVector3(0.0f, 0.0f, -0.5f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[38] = new SLAttachmentPoint(38, "Bottom Right", -1, true, null, new LLVector3(0.0f, -0.5f, -0.5f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[39] = new SLAttachmentPoint(39, "Neck", 30, false, SLSkeletonBoneID.mNeck, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[40] = new SLAttachmentPoint(40, "Avatar Center", 31, false, null, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[41] = new SLAttachmentPoint(41, "Left Ring Finger", 32, false, SLSkeletonBoneID.mHandRing1Left, new LLVector3(-0.006f, 0.019f, -0.002f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[42] = new SLAttachmentPoint(42, "Right Ring Finger", 33, false, SLSkeletonBoneID.mHandRing1Right, new LLVector3(-0.006f, -0.019f, -0.002f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[43] = new SLAttachmentPoint(43, "Tail Base", 34, false, SLSkeletonBoneID.mTail1, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[44] = new SLAttachmentPoint(44, "Tail Tip", 35, false, SLSkeletonBoneID.mTail6, new LLVector3(-0.025f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[45] = new SLAttachmentPoint(45, "Left Wing", 36, false, SLSkeletonBoneID.mWing4Left, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[46] = new SLAttachmentPoint(46, "Right Wing", 37, false, SLSkeletonBoneID.mWing4Right, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[47] = new SLAttachmentPoint(47, "Jaw", 38, false, SLSkeletonBoneID.mFaceJaw, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[48] = new SLAttachmentPoint(48, "Alt Left Ear", 39, false, SLSkeletonBoneID.mFaceEar1Left, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[49] = new SLAttachmentPoint(49, "Alt Right Ear", 40, false, SLSkeletonBoneID.mFaceEar1Right, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[50] = new SLAttachmentPoint(50, "Alt Left Eye", 41, false, SLSkeletonBoneID.mFaceEyeAltLeft, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[51] = new SLAttachmentPoint(51, "Alt Right Eye", 42, false, SLSkeletonBoneID.mFaceEyeAltRight, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[52] = new SLAttachmentPoint(52, "Tongue", 43, false, SLSkeletonBoneID.mFaceTongueTip, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[53] = new SLAttachmentPoint(53, "Groin", 44, false, SLSkeletonBoneID.mGroin, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[54] = new SLAttachmentPoint(54, "Left Hind Foot", 45, false, SLSkeletonBoneID.mHindLimb4Left, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        attachmentPoints[55] = new SLAttachmentPoint(55, "Right Hind Foot", 46, false, SLSkeletonBoneID.mHindLimb4Right, new LLVector3(0.0f, 0.0f, 0.0f), new LLQuaternion(0.0f, 0.0f, 0.0f, 1.0f));
        Map<String, SLAttachmentPoint> map = pointsByName;
        SLAttachmentPoint sLAttachmentPoint = attachmentPoints[1];
        Intrinsics.checkNotNull(sLAttachmentPoint);
        map.put("Chest", sLAttachmentPoint);
        Map<String, SLAttachmentPoint> map2 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint2 = attachmentPoints[2];
        Intrinsics.checkNotNull(sLAttachmentPoint2);
        map2.put("Skull", sLAttachmentPoint2);
        Map<String, SLAttachmentPoint> map3 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint3 = attachmentPoints[3];
        Intrinsics.checkNotNull(sLAttachmentPoint3);
        map3.put("Left Shoulder", sLAttachmentPoint3);
        Map<String, SLAttachmentPoint> map4 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint4 = attachmentPoints[4];
        Intrinsics.checkNotNull(sLAttachmentPoint4);
        map4.put("Right Shoulder", sLAttachmentPoint4);
        Map<String, SLAttachmentPoint> map5 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint5 = attachmentPoints[5];
        Intrinsics.checkNotNull(sLAttachmentPoint5);
        map5.put("Left Hand", sLAttachmentPoint5);
        Map<String, SLAttachmentPoint> map6 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint6 = attachmentPoints[6];
        Intrinsics.checkNotNull(sLAttachmentPoint6);
        map6.put("Right Hand", sLAttachmentPoint6);
        Map<String, SLAttachmentPoint> map7 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint7 = attachmentPoints[7];
        Intrinsics.checkNotNull(sLAttachmentPoint7);
        map7.put("Left Foot", sLAttachmentPoint7);
        Map<String, SLAttachmentPoint> map8 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint8 = attachmentPoints[8];
        Intrinsics.checkNotNull(sLAttachmentPoint8);
        map8.put("Right Foot", sLAttachmentPoint8);
        Map<String, SLAttachmentPoint> map9 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint9 = attachmentPoints[9];
        Intrinsics.checkNotNull(sLAttachmentPoint9);
        map9.put("Spine", sLAttachmentPoint9);
        Map<String, SLAttachmentPoint> map10 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint10 = attachmentPoints[10];
        Intrinsics.checkNotNull(sLAttachmentPoint10);
        map10.put("Pelvis", sLAttachmentPoint10);
        Map<String, SLAttachmentPoint> map11 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint11 = attachmentPoints[11];
        Intrinsics.checkNotNull(sLAttachmentPoint11);
        map11.put("Mouth", sLAttachmentPoint11);
        Map<String, SLAttachmentPoint> map12 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint12 = attachmentPoints[12];
        Intrinsics.checkNotNull(sLAttachmentPoint12);
        map12.put("Chin", sLAttachmentPoint12);
        Map<String, SLAttachmentPoint> map13 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint13 = attachmentPoints[13];
        Intrinsics.checkNotNull(sLAttachmentPoint13);
        map13.put("Left Ear", sLAttachmentPoint13);
        Map<String, SLAttachmentPoint> map14 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint14 = attachmentPoints[14];
        Intrinsics.checkNotNull(sLAttachmentPoint14);
        map14.put("Right Ear", sLAttachmentPoint14);
        Map<String, SLAttachmentPoint> map15 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint15 = attachmentPoints[15];
        Intrinsics.checkNotNull(sLAttachmentPoint15);
        map15.put("Left Eyeball", sLAttachmentPoint15);
        Map<String, SLAttachmentPoint> map16 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint16 = attachmentPoints[16];
        Intrinsics.checkNotNull(sLAttachmentPoint16);
        map16.put("Right Eyeball", sLAttachmentPoint16);
        Map<String, SLAttachmentPoint> map17 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint17 = attachmentPoints[17];
        Intrinsics.checkNotNull(sLAttachmentPoint17);
        map17.put("Nose", sLAttachmentPoint17);
        Map<String, SLAttachmentPoint> map18 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint18 = attachmentPoints[18];
        Intrinsics.checkNotNull(sLAttachmentPoint18);
        map18.put("R Upper Arm", sLAttachmentPoint18);
        Map<String, SLAttachmentPoint> map19 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint19 = attachmentPoints[19];
        Intrinsics.checkNotNull(sLAttachmentPoint19);
        map19.put("R Forearm", sLAttachmentPoint19);
        Map<String, SLAttachmentPoint> map20 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint20 = attachmentPoints[20];
        Intrinsics.checkNotNull(sLAttachmentPoint20);
        map20.put("L Upper Arm", sLAttachmentPoint20);
        Map<String, SLAttachmentPoint> map21 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint21 = attachmentPoints[21];
        Intrinsics.checkNotNull(sLAttachmentPoint21);
        map21.put("L Forearm", sLAttachmentPoint21);
        Map<String, SLAttachmentPoint> map22 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint22 = attachmentPoints[22];
        Intrinsics.checkNotNull(sLAttachmentPoint22);
        map22.put("Right Hip", sLAttachmentPoint22);
        Map<String, SLAttachmentPoint> map23 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint23 = attachmentPoints[23];
        Intrinsics.checkNotNull(sLAttachmentPoint23);
        map23.put("R Upper Leg", sLAttachmentPoint23);
        Map<String, SLAttachmentPoint> map24 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint24 = attachmentPoints[24];
        Intrinsics.checkNotNull(sLAttachmentPoint24);
        map24.put("R Lower Leg", sLAttachmentPoint24);
        Map<String, SLAttachmentPoint> map25 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint25 = attachmentPoints[25];
        Intrinsics.checkNotNull(sLAttachmentPoint25);
        map25.put("Left Hip", sLAttachmentPoint25);
        Map<String, SLAttachmentPoint> map26 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint26 = attachmentPoints[26];
        Intrinsics.checkNotNull(sLAttachmentPoint26);
        map26.put("L Upper Leg", sLAttachmentPoint26);
        Map<String, SLAttachmentPoint> map27 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint27 = attachmentPoints[27];
        Intrinsics.checkNotNull(sLAttachmentPoint27);
        map27.put("L Lower Leg", sLAttachmentPoint27);
        Map<String, SLAttachmentPoint> map28 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint28 = attachmentPoints[28];
        Intrinsics.checkNotNull(sLAttachmentPoint28);
        map28.put("Stomach", sLAttachmentPoint28);
        Map<String, SLAttachmentPoint> map29 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint29 = attachmentPoints[29];
        Intrinsics.checkNotNull(sLAttachmentPoint29);
        map29.put("Left Pec", sLAttachmentPoint29);
        Map<String, SLAttachmentPoint> map30 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint30 = attachmentPoints[30];
        Intrinsics.checkNotNull(sLAttachmentPoint30);
        map30.put("Right Pec", sLAttachmentPoint30);
        Map<String, SLAttachmentPoint> map31 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint31 = attachmentPoints[31];
        Intrinsics.checkNotNull(sLAttachmentPoint31);
        map31.put("Center 2", sLAttachmentPoint31);
        Map<String, SLAttachmentPoint> map32 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint32 = attachmentPoints[32];
        Intrinsics.checkNotNull(sLAttachmentPoint32);
        map32.put("Top Right", sLAttachmentPoint32);
        Map<String, SLAttachmentPoint> map33 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint33 = attachmentPoints[33];
        Intrinsics.checkNotNull(sLAttachmentPoint33);
        map33.put("Top", sLAttachmentPoint33);
        Map<String, SLAttachmentPoint> map34 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint34 = attachmentPoints[34];
        Intrinsics.checkNotNull(sLAttachmentPoint34);
        map34.put("Top Left", sLAttachmentPoint34);
        Map<String, SLAttachmentPoint> map35 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint35 = attachmentPoints[35];
        Intrinsics.checkNotNull(sLAttachmentPoint35);
        map35.put("Center", sLAttachmentPoint35);
        Map<String, SLAttachmentPoint> map36 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint36 = attachmentPoints[36];
        Intrinsics.checkNotNull(sLAttachmentPoint36);
        map36.put("Bottom Left", sLAttachmentPoint36);
        Map<String, SLAttachmentPoint> map37 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint37 = attachmentPoints[37];
        Intrinsics.checkNotNull(sLAttachmentPoint37);
        map37.put("Bottom", sLAttachmentPoint37);
        Map<String, SLAttachmentPoint> map38 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint38 = attachmentPoints[38];
        Intrinsics.checkNotNull(sLAttachmentPoint38);
        map38.put("Bottom Right", sLAttachmentPoint38);
        Map<String, SLAttachmentPoint> map39 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint39 = attachmentPoints[39];
        Intrinsics.checkNotNull(sLAttachmentPoint39);
        map39.put("Neck", sLAttachmentPoint39);
        Map<String, SLAttachmentPoint> map40 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint40 = attachmentPoints[40];
        Intrinsics.checkNotNull(sLAttachmentPoint40);
        map40.put("Avatar Center", sLAttachmentPoint40);
        Map<String, SLAttachmentPoint> map41 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint41 = attachmentPoints[41];
        Intrinsics.checkNotNull(sLAttachmentPoint41);
        map41.put("Left Ring Finger", sLAttachmentPoint41);
        Map<String, SLAttachmentPoint> map42 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint42 = attachmentPoints[42];
        Intrinsics.checkNotNull(sLAttachmentPoint42);
        map42.put("Right Ring Finger", sLAttachmentPoint42);
        Map<String, SLAttachmentPoint> map43 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint43 = attachmentPoints[43];
        Intrinsics.checkNotNull(sLAttachmentPoint43);
        map43.put("Tail Base", sLAttachmentPoint43);
        Map<String, SLAttachmentPoint> map44 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint44 = attachmentPoints[44];
        Intrinsics.checkNotNull(sLAttachmentPoint44);
        map44.put("Tail Tip", sLAttachmentPoint44);
        Map<String, SLAttachmentPoint> map45 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint45 = attachmentPoints[45];
        Intrinsics.checkNotNull(sLAttachmentPoint45);
        map45.put("Left Wing", sLAttachmentPoint45);
        Map<String, SLAttachmentPoint> map46 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint46 = attachmentPoints[46];
        Intrinsics.checkNotNull(sLAttachmentPoint46);
        map46.put("Right Wing", sLAttachmentPoint46);
        Map<String, SLAttachmentPoint> map47 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint47 = attachmentPoints[47];
        Intrinsics.checkNotNull(sLAttachmentPoint47);
        map47.put("Jaw", sLAttachmentPoint47);
        Map<String, SLAttachmentPoint> map48 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint48 = attachmentPoints[48];
        Intrinsics.checkNotNull(sLAttachmentPoint48);
        map48.put("Alt Left Ear", sLAttachmentPoint48);
        Map<String, SLAttachmentPoint> map49 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint49 = attachmentPoints[49];
        Intrinsics.checkNotNull(sLAttachmentPoint49);
        map49.put("Alt Right Ear", sLAttachmentPoint49);
        Map<String, SLAttachmentPoint> map50 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint50 = attachmentPoints[50];
        Intrinsics.checkNotNull(sLAttachmentPoint50);
        map50.put("Alt Left Eye", sLAttachmentPoint50);
        Map<String, SLAttachmentPoint> map51 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint51 = attachmentPoints[51];
        Intrinsics.checkNotNull(sLAttachmentPoint51);
        map51.put("Alt Right Eye", sLAttachmentPoint51);
        Map<String, SLAttachmentPoint> map52 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint52 = attachmentPoints[52];
        Intrinsics.checkNotNull(sLAttachmentPoint52);
        map52.put("Tongue", sLAttachmentPoint52);
        Map<String, SLAttachmentPoint> map53 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint53 = attachmentPoints[53];
        Intrinsics.checkNotNull(sLAttachmentPoint53);
        map53.put("Groin", sLAttachmentPoint53);
        Map<String, SLAttachmentPoint> map54 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint54 = attachmentPoints[54];
        Intrinsics.checkNotNull(sLAttachmentPoint54);
        map54.put("Left Hind Foot", sLAttachmentPoint54);
        Map<String, SLAttachmentPoint> map55 = pointsByName;
        SLAttachmentPoint sLAttachmentPoint55 = attachmentPoints[55];
        Intrinsics.checkNotNull(sLAttachmentPoint55);
        map55.put("Right Hind Foot", sLAttachmentPoint55);
    }
}
