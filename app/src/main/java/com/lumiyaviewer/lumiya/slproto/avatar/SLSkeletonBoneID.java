package com.lumiyaviewer.lumiya.slproto.avatar;

import com.google.common.collect.ImmutableMap;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLSkeletonBoneID.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000#\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0011\n\u0003\b¢\u0001\b\u0086\u0081\u0002\u0018\u0000 \u00ad\u00012\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0002\u00ad\u0001B\u001f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0011\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00000\f¢\u0006\u0002\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0004\u0010\nR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0002\u0010\nj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%j\u0002\b&j\u0002\b'j\u0002\b(j\u0002\b)j\u0002\b*j\u0002\b+j\u0002\b,j\u0002\b-j\u0002\b.j\u0002\b/j\u0002\b0j\u0002\b1j\u0002\b2j\u0002\b3j\u0002\b4j\u0002\b5j\u0002\b6j\u0002\b7j\u0002\b8j\u0002\b9j\u0002\b:j\u0002\b;j\u0002\b<j\u0002\b=j\u0002\b>j\u0002\b?j\u0002\b@j\u0002\bAj\u0002\bBj\u0002\bCj\u0002\bDj\u0002\bEj\u0002\bFj\u0002\bGj\u0002\bHj\u0002\bIj\u0002\bJj\u0002\bKj\u0002\bLj\u0002\bMj\u0002\bNj\u0002\bOj\u0002\bPj\u0002\bQj\u0002\bRj\u0002\bSj\u0002\bTj\u0002\bUj\u0002\bVj\u0002\bWj\u0002\bXj\u0002\bYj\u0002\bZj\u0002\b[j\u0002\b\\j\u0002\b]j\u0002\b^j\u0002\b_j\u0002\b`j\u0002\baj\u0002\bbj\u0002\bcj\u0002\bdj\u0002\bej\u0002\bfj\u0002\bgj\u0002\bhj\u0002\bij\u0002\bjj\u0002\bkj\u0002\blj\u0002\bmj\u0002\bnj\u0002\boj\u0002\bpj\u0002\bqj\u0002\brj\u0002\bsj\u0002\btj\u0002\buj\u0002\bvj\u0002\bwj\u0002\bxj\u0002\byj\u0002\bzj\u0002\b{j\u0002\b|j\u0002\b}j\u0002\b~j\u0002\b\u007fj\u0003\b\u0080\u0001j\u0003\b\u0081\u0001j\u0003\b\u0082\u0001j\u0003\b\u0083\u0001j\u0003\b\u0084\u0001j\u0003\b\u0085\u0001j\u0003\b\u0086\u0001j\u0003\b\u0087\u0001j\u0003\b\u0088\u0001j\u0003\b\u0089\u0001j\u0003\b\u008a\u0001j\u0003\b\u008b\u0001j\u0003\b\u008c\u0001j\u0003\b\u008d\u0001j\u0003\b\u008e\u0001j\u0003\b\u008f\u0001j\u0003\b\u0090\u0001j\u0003\b\u0091\u0001j\u0003\b\u0092\u0001j\u0003\b\u0093\u0001j\u0003\b\u0094\u0001j\u0003\b\u0095\u0001j\u0003\b\u0096\u0001j\u0003\b\u0097\u0001j\u0003\b\u0098\u0001j\u0003\b\u0099\u0001j\u0003\b\u009a\u0001j\u0003\b\u009b\u0001j\u0003\b\u009c\u0001j\u0003\b\u009d\u0001j\u0003\b\u009e\u0001j\u0003\b\u009f\u0001j\u0003\b \u0001j\u0003\b¡\u0001j\u0003\b¢\u0001j\u0003\b£\u0001j\u0003\b¤\u0001j\u0003\b¥\u0001j\u0003\b¦\u0001j\u0003\b§\u0001j\u0003\b¨\u0001j\u0003\b©\u0001j\u0003\bª\u0001j\u0003\b«\u0001j\u0003\b¬\u0001¨\u0006®\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "", "isJoint", "", "isExtended", "animatedIndex", "", "(Ljava/lang/String;IZZI)V", "getAnimatedIndex", "()I", "()Z", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "mPelvis", "mTorso", "mChest", "mNeck", "mHead", "mSkull", "mEyeRight", "mEyeLeft", "mCollarLeft", "mShoulderLeft", "mElbowLeft", "mWristLeft", "mCollarRight", "mShoulderRight", "mElbowRight", "mWristRight", "mHipRight", "mKneeRight", "mAnkleRight", "mFootRight", "mToeRight", "mHipLeft", "mKneeLeft", "mAnkleLeft", "mFootLeft", "mToeLeft", "PELVIS", "BUTT", "BELLY", "LEFT_HANDLE", "RIGHT_HANDLE", "LOWER_BACK", "CHEST", "LEFT_PEC", "RIGHT_PEC", "UPPER_BACK", "NECK", "HEAD", "L_CLAVICLE", "L_UPPER_ARM", "L_LOWER_ARM", "L_HAND", "R_CLAVICLE", "R_UPPER_ARM", "R_LOWER_ARM", "R_HAND", "R_UPPER_LEG", "R_LOWER_LEG", "R_FOOT", "L_UPPER_LEG", "L_LOWER_LEG", "L_FOOT", "mSpine1", "mSpine2", "mSpine3", "mSpine4", "mFaceRoot", "mFaceEyeAltRight", "mFaceEyeAltLeft", "mFaceForeheadLeft", "mFaceForeheadRight", "mFaceEyebrowOuterLeft", "mFaceEyebrowCenterLeft", "mFaceEyebrowInnerLeft", "mFaceEyebrowOuterRight", "mFaceEyebrowCenterRight", "mFaceEyebrowInnerRight", "mFaceEyeLidUpperLeft", "mFaceEyeLidLowerLeft", "mFaceEyeLidUpperRight", "mFaceEyeLidLowerRight", "mFaceEar1Left", "mFaceEar2Left", "mFaceEar1Right", "mFaceEar2Right", "mFaceNoseLeft", "mFaceNoseCenter", "mFaceNoseRight", "mFaceCheekLowerLeft", "mFaceCheekUpperLeft", "mFaceCheekLowerRight", "mFaceCheekUpperRight", "mFaceJaw", "mFaceChin", "mFaceTeethLower", "mFaceLipLowerLeft", "mFaceLipLowerRight", "mFaceLipLowerCenter", "mFaceTongueBase", "mFaceTongueTip", "mFaceJawShaper", "mFaceForeheadCenter", "mFaceNoseBase", "mFaceTeethUpper", "mFaceLipUpperLeft", "mFaceLipUpperRight", "mFaceLipCornerLeft", "mFaceLipCornerRight", "mFaceLipUpperCenter", "mFaceEyecornerInnerLeft", "mFaceEyecornerInnerRight", "mFaceNoseBridge", "mHandMiddle1Left", "mHandMiddle2Left", "mHandMiddle3Left", "mHandIndex1Left", "mHandIndex2Left", "mHandIndex3Left", "mHandRing1Left", "mHandRing2Left", "mHandRing3Left", "mHandPinky1Left", "mHandPinky2Left", "mHandPinky3Left", "mHandThumb1Left", "mHandThumb2Left", "mHandThumb3Left", "mHandMiddle1Right", "mHandMiddle2Right", "mHandMiddle3Right", "mHandIndex1Right", "mHandIndex2Right", "mHandIndex3Right", "mHandRing1Right", "mHandRing2Right", "mHandRing3Right", "mHandPinky1Right", "mHandPinky2Right", "mHandPinky3Right", "mHandThumb1Right", "mHandThumb2Right", "mHandThumb3Right", "mWingsRoot", "mWing1Left", "mWing2Left", "mWing3Left", "mWing4Left", "mWing4FanLeft", "mWing1Right", "mWing2Right", "mWing3Right", "mWing4Right", "mWing4FanRight", "mTail1", "mTail2", "mTail3", "mTail4", "mTail5", "mTail6", "mGroin", "mHindLimbsRoot", "mHindLimb1Left", "mHindLimb2Left", "mHindLimb3Left", "mHindLimb4Left", "mHindLimb1Right", "mHindLimb2Right", "mHindLimb3Right", "mHindLimb4Right", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLSkeletonBoneID {
    mPelvis(true, false, 0),
    mTorso(true, false, 1),
    mChest(true, false, 2),
    mNeck(true, false, 3),
    mHead(true, false, 4),
    mSkull(true, false, 5),
    mEyeRight(true, false, 6),
    mEyeLeft(true, false, 7),
    mCollarLeft(true, false, 8),
    mShoulderLeft(true, false, 9),
    mElbowLeft(true, false, 10),
    mWristLeft(true, false, 11),
    mCollarRight(true, false, 12),
    mShoulderRight(true, false, 13),
    mElbowRight(true, false, 14),
    mWristRight(true, false, 15),
    mHipRight(true, false, 16),
    mKneeRight(true, false, 17),
    mAnkleRight(true, false, 18),
    mFootRight(true, false, 19),
    mToeRight(true, false, 20),
    mHipLeft(true, false, 21),
    mKneeLeft(true, false, 22),
    mAnkleLeft(true, false, 23),
    mFootLeft(true, false, 24),
    mToeLeft(true, false, 25),
    PELVIS(false, false, -1),
    BUTT(false, false, -1),
    BELLY(false, false, -1),
    LEFT_HANDLE(false, false, -1),
    RIGHT_HANDLE(false, false, -1),
    LOWER_BACK(false, false, -1),
    CHEST(false, false, -1),
    LEFT_PEC(false, false, -1),
    RIGHT_PEC(false, false, -1),
    UPPER_BACK(false, false, -1),
    NECK(false, false, -1),
    HEAD(false, false, -1),
    L_CLAVICLE(false, false, -1),
    L_UPPER_ARM(false, false, -1),
    L_LOWER_ARM(false, false, -1),
    L_HAND(false, false, -1),
    R_CLAVICLE(false, false, -1),
    R_UPPER_ARM(false, false, -1),
    R_LOWER_ARM(false, false, -1),
    R_HAND(false, false, -1),
    R_UPPER_LEG(false, false, -1),
    R_LOWER_LEG(false, false, -1),
    R_FOOT(false, false, -1),
    L_UPPER_LEG(false, false, -1),
    L_LOWER_LEG(false, false, -1),
    L_FOOT(false, false, -1),
    mSpine1(true, true, 26),
    mSpine2(true, true, 27),
    mSpine3(true, true, 28),
    mSpine4(true, true, 29),
    mFaceRoot(true, true, 30),
    mFaceEyeAltRight(true, true, 31),
    mFaceEyeAltLeft(true, true, 32),
    mFaceForeheadLeft(true, true, 33),
    mFaceForeheadRight(true, true, 34),
    mFaceEyebrowOuterLeft(true, true, 35),
    mFaceEyebrowCenterLeft(true, true, 36),
    mFaceEyebrowInnerLeft(true, true, 37),
    mFaceEyebrowOuterRight(true, true, 38),
    mFaceEyebrowCenterRight(true, true, 39),
    mFaceEyebrowInnerRight(true, true, 40),
    mFaceEyeLidUpperLeft(true, true, 41),
    mFaceEyeLidLowerLeft(true, true, 42),
    mFaceEyeLidUpperRight(true, true, 43),
    mFaceEyeLidLowerRight(true, true, 44),
    mFaceEar1Left(true, true, 45),
    mFaceEar2Left(true, true, 46),
    mFaceEar1Right(true, true, 47),
    mFaceEar2Right(true, true, 48),
    mFaceNoseLeft(true, true, 49),
    mFaceNoseCenter(true, true, 50),
    mFaceNoseRight(true, true, 51),
    mFaceCheekLowerLeft(true, true, 52),
    mFaceCheekUpperLeft(true, true, 53),
    mFaceCheekLowerRight(true, true, 54),
    mFaceCheekUpperRight(true, true, 55),
    mFaceJaw(true, true, 56),
    mFaceChin(true, true, 57),
    mFaceTeethLower(true, true, 58),
    mFaceLipLowerLeft(true, true, 59),
    mFaceLipLowerRight(true, true, 60),
    mFaceLipLowerCenter(true, true, 61),
    mFaceTongueBase(true, true, 62),
    mFaceTongueTip(true, true, 63),
    mFaceJawShaper(true, true, 64),
    mFaceForeheadCenter(true, true, 65),
    mFaceNoseBase(true, true, 66),
    mFaceTeethUpper(true, true, 67),
    mFaceLipUpperLeft(true, true, 68),
    mFaceLipUpperRight(true, true, 69),
    mFaceLipCornerLeft(true, true, 70),
    mFaceLipCornerRight(true, true, 71),
    mFaceLipUpperCenter(true, true, 72),
    mFaceEyecornerInnerLeft(true, true, 73),
    mFaceEyecornerInnerRight(true, true, 74),
    mFaceNoseBridge(true, true, 75),
    mHandMiddle1Left(true, true, 76),
    mHandMiddle2Left(true, true, 77),
    mHandMiddle3Left(true, true, 78),
    mHandIndex1Left(true, true, 79),
    mHandIndex2Left(true, true, 80),
    mHandIndex3Left(true, true, 81),
    mHandRing1Left(true, true, 82),
    mHandRing2Left(true, true, 83),
    mHandRing3Left(true, true, 84),
    mHandPinky1Left(true, true, 85),
    mHandPinky2Left(true, true, 86),
    mHandPinky3Left(true, true, 87),
    mHandThumb1Left(true, true, 88),
    mHandThumb2Left(true, true, 89),
    mHandThumb3Left(true, true, 90),
    mHandMiddle1Right(true, true, 91),
    mHandMiddle2Right(true, true, 92),
    mHandMiddle3Right(true, true, 93),
    mHandIndex1Right(true, true, 94),
    mHandIndex2Right(true, true, 95),
    mHandIndex3Right(true, true, 96),
    mHandRing1Right(true, true, 97),
    mHandRing2Right(true, true, 98),
    mHandRing3Right(true, true, 99),
    mHandPinky1Right(true, true, 100),
    mHandPinky2Right(true, true, 101),
    mHandPinky3Right(true, true, 102),
    mHandThumb1Right(true, true, 103),
    mHandThumb2Right(true, true, 104),
    mHandThumb3Right(true, true, 105),
    mWingsRoot(true, true, 106),
    mWing1Left(true, true, 107),
    mWing2Left(true, true, 108),
    mWing3Left(true, true, 109),
    mWing4Left(true, true, 110),
    mWing4FanLeft(true, true, 111),
    mWing1Right(true, true, 112),
    mWing2Right(true, true, 113),
    mWing3Right(true, true, 114),
    mWing4Right(true, true, 115),
    mWing4FanRight(true, true, 116),
    mTail1(true, true, 117),
    mTail2(true, true, 118),
    mTail3(true, true, 119),
    mTail4(true, true, 120),
    mTail5(true, true, 121),
    mTail6(true, true, 122),
    mGroin(true, true, 123),
    mHindLimbsRoot(true, true, 124),
    mHindLimb1Left(true, true, 125),
    mHindLimb2Left(true, true, 126),
    mHindLimb3Left(true, true, 127),
    mHindLimb4Left(true, true, 128),
    mHindLimb1Right(true, true, 129),
    mHindLimb2Right(true, true, 130),
    mHindLimb3Right(true, true, 131),
    mHindLimb4Right(true, true, 132);

    public static final int NUM_ANIMATED = 133;
    public static final int NUM_BASE_BONES = 52;
    public static final int NUM_BASE_JOINTS = 26;
    public static final int NUM_JOINTS = 133;
    public static final ImmutableMap<String, SLSkeletonBoneID> bones;
    private final int animatedIndex;
    private final boolean isExtended;
    private final boolean isJoint;
    private static final /* synthetic */ SLSkeletonBoneID[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);
    public static final SLSkeletonBoneID[] VALUES = values();

    public static EnumEntries<SLSkeletonBoneID> getEntries() {
        return $ENTRIES;
    }

    SLSkeletonBoneID(boolean isJoint, boolean isExtended, int animatedIndex) {
        this.isJoint = isJoint;
        this.isExtended = isExtended;
        this.animatedIndex = animatedIndex;
    }

    public final int getAnimatedIndex() {
        return this.animatedIndex;
    }

    /* JADX INFO: renamed from: isExtended, reason: from getter */
    public final boolean getIsExtended() {
        return this.isExtended;
    }

    /* JADX INFO: renamed from: isJoint, reason: from getter */
    public final boolean getIsJoint() {
        return this.isJoint;
    }

    static {
        ImmutableMap<String, SLSkeletonBoneID> immutableMapBuild = new ImmutableMap.Builder().put("avatar_mPelvis", mPelvis).put("mPelvis", mPelvis).put("hip", mPelvis).put("mTorso", mTorso).put("avatar_mTorso", mTorso).put("abdomen", mTorso).put("avatar_mChest", mChest).put("chest", mChest).put("mChest", mChest).put("mNeck", mNeck).put("neck", mNeck).put("avatar_mNeck", mNeck).put("head", mHead).put("avatar_mHead", mHead).put("mHead", mHead).put("mSkull", mSkull).put("figureHair", mSkull).put("avatar_mSkull", mSkull).put("mEyeRight", mEyeRight).put("avatar_mEyeRight", mEyeRight).put("mEyeLeft", mEyeLeft).put("avatar_mEyeLeft", mEyeLeft).put("avatar_mCollarLeft", mCollarLeft).put("mCollarLeft", mCollarLeft).put("lCollar", mCollarLeft).put("avatar_mShoulderLeft", mShoulderLeft).put("lShldr", mShoulderLeft).put("mShoulderLeft", mShoulderLeft).put("lForeArm", mElbowLeft).put("avatar_mElbowLeft", mElbowLeft).put("mElbowLeft", mElbowLeft).put("avatar_mWristLeft", mWristLeft).put("mWristLeft", mWristLeft).put("lHand", mWristLeft).put("rCollar", mCollarRight).put("mCollarRight", mCollarRight).put("avatar_mCollarRight", mCollarRight).put("mShoulderRight", mShoulderRight).put("rShldr", mShoulderRight).put("avatar_mShoulderRight", mShoulderRight).put("mElbowRight", mElbowRight).put("rForeArm", mElbowRight).put("avatar_mElbowRight", mElbowRight).put("avatar_mWristRight", mWristRight).put("mWristRight", mWristRight).put("rHand", mWristRight).put("mHipRight", mHipRight).put("avatar_mHipRight", mHipRight).put("rThigh", mHipRight).put("avatar_mKneeRight", mKneeRight).put("rShin", mKneeRight).put("mKneeRight", mKneeRight).put("avatar_mAnkleRight", mAnkleRight).put("rFoot", mAnkleRight).put("mAnkleRight", mAnkleRight).put("avatar_mFootRight", mFootRight).put("mFootRight", mFootRight).put("mToeRight", mToeRight).put("avatar_mToeRight", mToeRight).put("avatar_mHipLeft", mHipLeft).put("lThigh", mHipLeft).put("mHipLeft", mHipLeft).put("mKneeLeft", mKneeLeft).put("lShin", mKneeLeft).put("avatar_mKneeLeft", mKneeLeft).put("mAnkleLeft", mAnkleLeft).put("lFoot", mAnkleLeft).put("avatar_mAnkleLeft", mAnkleLeft).put("mFootLeft", mFootLeft).put("avatar_mFootLeft", mFootLeft).put("avatar_mToeLeft", mToeLeft).put("mToeLeft", mToeLeft).put("PELVIS", PELVIS).put("BUTT", BUTT).put("BELLY", BELLY).put("LEFT_HANDLE", LEFT_HANDLE).put("RIGHT_HANDLE", RIGHT_HANDLE).put("LOWER_BACK", LOWER_BACK).put("CHEST", CHEST).put("LEFT_PEC", LEFT_PEC).put("RIGHT_PEC", RIGHT_PEC).put("UPPER_BACK", UPPER_BACK).put("NECK", NECK).put("HEAD", HEAD).put("L_CLAVICLE", L_CLAVICLE).put("L_UPPER_ARM", L_UPPER_ARM).put("L_LOWER_ARM", L_LOWER_ARM).put("L_HAND", L_HAND).put("R_CLAVICLE", R_CLAVICLE).put("R_UPPER_ARM", R_UPPER_ARM).put("R_LOWER_ARM", R_LOWER_ARM).put("R_HAND", R_HAND).put("R_UPPER_LEG", R_UPPER_LEG).put("R_LOWER_LEG", R_LOWER_LEG).put("R_FOOT", R_FOOT).put("L_UPPER_LEG", L_UPPER_LEG).put("L_LOWER_LEG", L_LOWER_LEG).put("L_FOOT", L_FOOT).put("mSpine1", mSpine1).put("mSpine2", mSpine2).put("mSpine3", mSpine3).put("mSpine4", mSpine4).put("mFaceRoot", mFaceRoot).put("mFaceEyeAltRight", mFaceEyeAltRight).put("mFaceEyeAltLeft", mFaceEyeAltLeft).put("mFaceForeheadLeft", mFaceForeheadLeft).put("mFaceForeheadRight", mFaceForeheadRight).put("mFaceEyebrowOuterLeft", mFaceEyebrowOuterLeft).put("mFaceEyebrowCenterLeft", mFaceEyebrowCenterLeft).put("mFaceEyebrowInnerLeft", mFaceEyebrowInnerLeft).put("mFaceEyebrowOuterRight", mFaceEyebrowOuterRight).put("mFaceEyebrowCenterRight", mFaceEyebrowCenterRight).put("mFaceEyebrowInnerRight", mFaceEyebrowInnerRight).put("mFaceEyeLidUpperLeft", mFaceEyeLidUpperLeft).put("mFaceEyeLidLowerLeft", mFaceEyeLidLowerLeft).put("mFaceEyeLidUpperRight", mFaceEyeLidUpperRight).put("mFaceEyeLidLowerRight", mFaceEyeLidLowerRight).put("mFaceEar1Left", mFaceEar1Left).put("mFaceEar2Left", mFaceEar2Left).put("mFaceEar1Right", mFaceEar1Right).put("mFaceEar2Right", mFaceEar2Right).put("mFaceNoseLeft", mFaceNoseLeft).put("mFaceNoseCenter", mFaceNoseCenter).put("mFaceNoseRight", mFaceNoseRight).put("mFaceCheekLowerLeft", mFaceCheekLowerLeft).put("mFaceCheekUpperLeft", mFaceCheekUpperLeft).put("mFaceCheekLowerRight", mFaceCheekLowerRight).put("mFaceCheekUpperRight", mFaceCheekUpperRight).put("mFaceJaw", mFaceJaw).put("mFaceChin", mFaceChin).put("mFaceTeethLower", mFaceTeethLower).put("mFaceLipLowerLeft", mFaceLipLowerLeft).put("mFaceLipLowerRight", mFaceLipLowerRight).put("mFaceLipLowerCenter", mFaceLipLowerCenter).put("mFaceTongueBase", mFaceTongueBase).put("mFaceTongueTip", mFaceTongueTip).put("mFaceJawShaper", mFaceJawShaper).put("mFaceForeheadCenter", mFaceForeheadCenter).put("mFaceNoseBase", mFaceNoseBase).put("mFaceTeethUpper", mFaceTeethUpper).put("mFaceLipUpperLeft", mFaceLipUpperLeft).put("mFaceLipUpperRight", mFaceLipUpperRight).put("mFaceLipCornerLeft", mFaceLipCornerLeft).put("mFaceLipCornerRight", mFaceLipCornerRight).put("mFaceLipUpperCenter", mFaceLipUpperCenter).put("mFaceEyecornerInnerLeft", mFaceEyecornerInnerLeft).put("mFaceEyecornerInnerRight", mFaceEyecornerInnerRight).put("mFaceNoseBridge", mFaceNoseBridge).put("mHandMiddle1Left", mHandMiddle1Left).put("mHandMiddle2Left", mHandMiddle2Left).put("mHandMiddle3Left", mHandMiddle3Left).put("mHandIndex1Left", mHandIndex1Left).put("mHandIndex2Left", mHandIndex2Left).put("mHandIndex3Left", mHandIndex3Left).put("mHandRing1Left", mHandRing1Left).put("mHandRing2Left", mHandRing2Left).put("mHandRing3Left", mHandRing3Left).put("mHandPinky1Left", mHandPinky1Left).put("mHandPinky2Left", mHandPinky2Left).put("mHandPinky3Left", mHandPinky3Left).put("mHandThumb1Left", mHandThumb1Left).put("mHandThumb2Left", mHandThumb2Left).put("mHandThumb3Left", mHandThumb3Left).put("mHandMiddle1Right", mHandMiddle1Right).put("mHandMiddle2Right", mHandMiddle2Right).put("mHandMiddle3Right", mHandMiddle3Right).put("mHandIndex1Right", mHandIndex1Right).put("mHandIndex2Right", mHandIndex2Right).put("mHandIndex3Right", mHandIndex3Right).put("mHandRing1Right", mHandRing1Right).put("mHandRing2Right", mHandRing2Right).put("mHandRing3Right", mHandRing3Right).put("mHandPinky1Right", mHandPinky1Right).put("mHandPinky2Right", mHandPinky2Right).put("mHandPinky3Right", mHandPinky3Right).put("mHandThumb1Right", mHandThumb1Right).put("mHandThumb2Right", mHandThumb2Right).put("mHandThumb3Right", mHandThumb3Right).put("mWingsRoot", mWingsRoot).put("mWing1Left", mWing1Left).put("mWing2Left", mWing2Left).put("mWing3Left", mWing3Left).put("mWing4Left", mWing4Left).put("mWing4FanLeft", mWing4FanLeft).put("mWing1Right", mWing1Right).put("mWing2Right", mWing2Right).put("mWing3Right", mWing3Right).put("mWing4Right", mWing4Right).put("mWing4FanRight", mWing4FanRight).put("mTail1", mTail1).put("mTail2", mTail2).put("mTail3", mTail3).put("mTail4", mTail4).put("mTail5", mTail5).put("mTail6", mTail6).put("mGroin", mGroin).put("mHindLimbsRoot", mHindLimbsRoot).put("mHindLimb1Left", mHindLimb1Left).put("mHindLimb2Left", mHindLimb2Left).put("mHindLimb3Left", mHindLimb3Left).put("mHindLimb4Left", mHindLimb4Left).put("mHindLimb1Right", mHindLimb1Right).put("mHindLimb2Right", mHindLimb2Right).put("mHindLimb3Right", mHindLimb3Right).put("mHindLimb4Right", mHindLimb4Right).build();
        Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
        bones = immutableMapBuild;
    }

    public final SLSkeletonBoneID[] valuesCustom() {
        return values();
    }
}
