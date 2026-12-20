package com.lumiyaviewer.lumiya.slproto.avatar;

import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.Iterator;
import kotlin.Metadata;
import kotlin.jvm.internal.ArrayIteratorKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLSkeletonBone.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0006\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0014\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0012\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001B=\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u000e\u0010\u0007\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\b\u0012\u000e\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\b¢\u0006\u0002\u0010\nJ\u0016\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\u00052\u0006\u0010!\u001a\u00020\u0005J\u0016\u0010\"\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\u00052\u0006\u0010!\u001a\u00020\u0005J\u0006\u0010#\u001a\u00020\u0005J\u0006\u0010$\u001a\u00020\u0018J\u0006\u0010%\u001a\u00020\u0014J\u0006\u0010&\u001a\u00020\u0014J\u0006\u0010'\u001a\u00020\u0014J\u0006\u0010(\u001a\u00020\u0014J\u0006\u0010)\u001a\u00020\u0014J\u0006\u0010*\u001a\u00020\u0014J#\u0010+\u001a\u00020\u000f2\u000e\u0010\u0007\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00000\b2\u0006\u0010,\u001a\u00020\u000f¢\u0006\u0002\u0010-J\u000e\u0010.\u001a\u00020\u001f2\u0006\u0010/\u001a\u00020\u0005J\u001e\u00100\u001a\u00020\u001f2\u0006\u00101\u001a\u0002022\u0006\u00103\u001a\u00020\u00182\u0006\u00104\u001a\u00020\u0018R\u000e\u0010\u000b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\u0010\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\bX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0011R\u0018\u0010\t\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\bX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0011R\u000e\u0010\u0012\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00065"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "", "boneID", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "vector34", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "vector35", "skeletonBones", "", "collisionVolumes", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;)V", "basePosition", "getBoneID", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "boneIndex", "", "childBones", "[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;", "defaultBasePosition", "globalBaseX", "", "globalBaseY", "globalBaseZ", "globalMatrix", "", TypedValues.CycleType.S_WAVE_OFFSET, "parent", "scale", "tempMatrix", "usePosition", "deform", "", "vector3", "vector33", "deformHierarchy", "getBasePosition", "getGlobalMatrix", "getPositionX", "getPositionY", "getPositionZ", "getScaleX", "getScaleY", "getScaleZ", "prepareSkeleton", "i", "([Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBone;I)I", "setPositionOverride", "positionOverride", "updateGlobalPos", "animationSkeletonData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSkeletonData;", "floats", "floats2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLSkeletonBone {
    private final LLVector3 basePosition;
    private final SLSkeletonBoneID boneID;
    private final int boneIndex;
    private final SLSkeletonBone[] childBones;
    private final SLSkeletonBone[] collisionVolumes;
    private final LLVector3 defaultBasePosition;
    // BUILD 9.14: authored position actually used at composition
    // (usePosition's default). For true joints this equals
    // defaultBasePosition; for collision volumes basePosition is
    // (0,0,0) and the authored offset lives only in usePosition,
    // so override admission must compare against THIS, not zero.
    private final LLVector3 defaultUsePosition;
    private float globalBaseX;
    private float globalBaseY;
    private float globalBaseZ;
    private final float[] globalMatrix;
    private final LLVector3 offset;
    private SLSkeletonBone parent;
    /* BUILD 9.77: avatar-physics collision-volume offset,
     * written per frame by DrawableAvatar's integrator for
     * LEFT_PEC/RIGHT_PEC/BELLY/BUTT only. Default exact
     * zero, so control avatars / animated linksets (which
     * never get an integrator) and physics-off compose
     * exactly as before. Independent of the shape offset:
     * positionOverrideActive must not zero it, or fitted
     * bodies carrying CV overrides would lose physics. */
    private float physicsOffsetX;
    private float physicsOffsetY;
    private float physicsOffsetZ;
    private boolean positionOverrideActive;
    private final LLVector3 scale;
    private final float[] tempMatrix;
    private final LLVector3 usePosition;

    public SLSkeletonBone(SLSkeletonBoneID boneID, LLVector3 vector34, LLVector3 vector35, SLSkeletonBone[] skeletonBones, SLSkeletonBone[] collisionVolumes) {
        Intrinsics.checkNotNullParameter(boneID, "boneID");
        Intrinsics.checkNotNullParameter(vector34, "vector34");
        Intrinsics.checkNotNullParameter(vector35, "vector35");
        this.boneID = boneID;
        this.boneIndex = this.boneID.ordinal();
        this.childBones = skeletonBones;
        this.collisionVolumes = collisionVolumes;
        this.offset = new LLVector3();
        this.scale = new LLVector3(1.0f, 1.0f, 1.0f);
        this.globalMatrix = new float[16];
        this.tempMatrix = new float[16];
        this.basePosition = new LLVector3(vector35);
        LLVector3 vector3 = new LLVector3(vector34);
        this.defaultBasePosition = new LLVector3(this.basePosition);
        this.usePosition = this.boneID.getIsJoint() ? this.basePosition : vector3;
        this.defaultUsePosition = new LLVector3(this.usePosition);
        this.parent = null;
        this.positionOverrideActive = false;
        this.globalBaseX = 0.0f;
        this.globalBaseY = 0.0f;
        this.globalBaseZ = 0.0f;
        if (skeletonBones != null) {
            Iterator it = ArrayIteratorKt.iterator(skeletonBones);
            while (it.hasNext()) {
                SLSkeletonBone skeletonBone = (SLSkeletonBone) it.next();
                skeletonBone.parent = this;
            }
        }
        if (collisionVolumes == null) {
            return;
        }
        Iterator it2 = ArrayIteratorKt.iterator(collisionVolumes);
        while (it2.hasNext()) {
            SLSkeletonBone skeletonBone2 = (SLSkeletonBone) it2.next();
            skeletonBone2.parent = this;
        }
    }

    public final SLSkeletonBoneID getBoneID() {
        return this.boneID;
    }

    public final void deform(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.offset.add(vector3);
        this.scale.mul(vector33);
    }

    public final void deformHierarchy(LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        this.offset.add(vector3);
        this.scale.mul(vector33);
        if (this.collisionVolumes != null) {
            Iterator it = ArrayIteratorKt.iterator(this.collisionVolumes);
            while (it.hasNext()) {
                SLSkeletonBone skeletonBone = (SLSkeletonBone) it.next();
                skeletonBone.deform(vector3, vector33);
            }
        }
    }

    public final LLVector3 getBasePosition() {
        return this.basePosition;
    }

    // BUILD 9.14: authored default of the composed position
    // (collision volumes: their real offset, not (0,0,0)).
    public final LLVector3 getDefaultPosition() {
        return this.defaultUsePosition;
    }

    public final float[] getGlobalMatrix() {
        return this.globalMatrix;
    }

    public final float getPositionX() {
        return this.usePosition.getX() + (this.positionOverrideActive ? 0.0f : this.offset.getX());
    }

    public final float getPositionY() {
        return this.usePosition.getY() + (this.positionOverrideActive ? 0.0f : this.offset.getY());
    }

    public final float getPositionZ() {
        return this.usePosition.getZ() + (this.positionOverrideActive ? 0.0f : this.offset.getZ());
    }

    public final void setPhysicsOffset(float x, float y, float z) {
        this.physicsOffsetX = x;
        this.physicsOffsetY = y;
        this.physicsOffsetZ = z;
    }

    public final float getPhysicsOffsetX() {
        return this.physicsOffsetX;
    }

    public final float getPhysicsOffsetY() {
        return this.physicsOffsetY;
    }

    public final float getPhysicsOffsetZ() {
        return this.physicsOffsetZ;
    }

    public final float getScaleX() {
        return this.scale.getX();
    }

    public final float getScaleY() {
        return this.scale.getY();
    }

    public final float getScaleZ() {
        return this.scale.getZ();
    }

    public final int prepareSkeleton(SLSkeletonBone[] skeletonBones, int i) {
        Intrinsics.checkNotNullParameter(skeletonBones, "skeletonBones");
        int i2 = 0;
        int i3 = i + 1;
        skeletonBones[i] = this;
        SLSkeletonBone parent = this.parent;
        if (parent == null) {
            this.globalBaseX = this.defaultBasePosition.getX();
            this.globalBaseY = this.defaultBasePosition.getY();
            this.globalBaseZ = this.defaultBasePosition.getZ();
        } else {
            this.globalBaseX = parent.globalBaseX + this.defaultBasePosition.getX();
            this.globalBaseY = parent.globalBaseY + this.defaultBasePosition.getY();
            this.globalBaseZ = parent.globalBaseZ + this.defaultBasePosition.getZ();
        }
        SLSkeletonBone[] childBones = this.childBones;
        if (childBones != null) {
            int length = childBones.length;
            int i4 = 0;
            while (i4 < length) {
                int prepareSkeleton = childBones[i4].prepareSkeleton(skeletonBones, i3);
                i4++;
                i3 = prepareSkeleton;
            }
        }
        SLSkeletonBone[] collisionVolumes = this.collisionVolumes;
        if (collisionVolumes != null) {
            int length2 = collisionVolumes.length;
            while (i2 < length2) {
                int prepareSkeleton2 = collisionVolumes[i2].prepareSkeleton(skeletonBones, i3);
                i2++;
                i3 = prepareSkeleton2;
            }
        }
        return i3;
    }

    // BUILD 9.15: alt-bind admission gate for entries that
    // cannot be authored local positions. 9.14 made
    // collision-volume overrides live (they were inert
    // before: written to unread basePosition), which fixed
    // deformer bodies but also admitted poison entries a
    // tail base blends to: an exact-zero CV entry (exporter
    // identity filler -- pre-9.14 it was sub-threshold
    // against zero and rejected; against the authored
    // offset it admitted and moved the CV to its parent
    // joint's origin) and global-frame CV entries (authored
    // offset + pelvis height, ~1 m from the local default).
    // Legitimate deformer CV moves are local and cm-scale
    // and pass unchanged. Exact-zero entries for extended
    // joints (mTail/mWing/hind/face/hand) are the same
    // identity filler: admitted, they collapse the chain
    // onto the parent origin and float a tail/wing whose
    // attachment point rides that bone. Base joints are
    // untouched (Firestorm admits their entries as-is; the
    // pelvis fence depends on it).
    public static boolean isAdmissibleOverride(
            SLSkeletonBoneID boneID, LLVector3 defaultPos,
            float x, float y, float z) {
        boolean exactZero = x == 0.0f && y == 0.0f && z == 0.0f;
        if (!boneID.getIsJoint()) {
            if (exactZero) {
                return false;
            }
            float dx = x - defaultPos.getX();
            float dy = y - defaultPos.getY();
            float dz = z - defaultPos.getZ();
            return ((dx * dx) + (dy * dy)) + (dz * dz)
                    <= 0.35f * 0.35f;
        }
        if (boneID.getIsExtended() && exactZero) {
            return false;
        }
        // BUILD 9.16: mTail1 is the Tail Base attachment
        // anchor (direct child of mPelvis; BUTT/PELVIS CVs
        // are not its ancestors and cannot move it). 9.14's
        // registration completion (claim records wearer,
        // immediate register, retention) reliably folded
        // ordinary worn items' mTail1 alt-bind entries --
        // full-skeleton exports list mTail1..6 -- into the
        // wearer skeleton for the first time; a global-frame
        // entry (default + pelvis height, ~+1.07 m) or an
        // epsilon filler entry then displaced the anchor
        // and floated the whole animesh tail coherently,
        // pelvis attachments untouched. Extended joints had
        // no distance gate in 9.15 (long tail SEGMENTS
        // legitimately sit far from default -- that reasoning
        // covers mTail2..6, not mTail1's offset from
        // mPelvis). Gate mTail1 like a CV: reject
        // epsilon-zero and entries >0.35 m from the authored
        // default. Legitimate deformer tail-base moves are
        // cm-scale and pass; base joints (pelvis fence) and
        // segment joints are untouched.
        if (boneID == SLSkeletonBoneID.mTail1) {
            if (((x * x) + (y * y)) + (z * z) < 0.01f * 0.01f) {
                return false;
            }
            float dx = x - defaultPos.getX();
            float dy = y - defaultPos.getY();
            float dz = z - defaultPos.getZ();
            return ((dx * dx) + (dy * dy)) + (dz * dz)
                    <= 0.35f * 0.35f;
        }
        return true;
    }

    public final void setPositionOverride(LLVector3 positionOverride) {
        Intrinsics.checkNotNullParameter(positionOverride, "positionOverride");
        // Correction 29 (deliberate deviation, Firestorm rule): admission
        // threshold. An alt-bind translation that merely restates the bone's
        // default position never becomes an override -- Firestorm admits an
        // override only when LLJoint::aboveJointPosThreshold(pos) holds:
        // |pos - defaultPosition| > LL_JOINT_TRESHOLD_POS_OFFSET = 0.0001f m
        // (0.1 mm), a squared-length (Euclidean) comparison against the
        // joint's authored default position (indra/llcharacter/lljoint.cpp:
        // 398-403, lljoint.h:57; call site indra/newview/llvoavatar.cpp:
        // 7873-7877). defaultBasePosition is that default here: captured at
        // construction and never mutated. A sub-threshold entry is ignored
        // entirely -- basePosition keeps the default, the flag stays off and
        // the shape offset keeps applying, exactly as if the mesh had listed
        // no entry for this bone (keeps getBasePosition()-based reads
        // coherent: base == default iff no override is active).
        // BUILD 9.14: compare against the authored composed
        // position. Collision volumes carry basePosition (0,0,0)
        // with the real offset in usePosition; comparing against
        // zero admitted virtually every fitted body's CHEST /
        // BELLY / PELVIS entry, and writing only basePosition
        // meant the override never reached updateGlobalPos
        // (which reads usePosition) while positionOverrideActive
        // still zeroed the shape offset -- torso collision
        // volumes sat at raw defaults against moved joints.
        if (!isAdmissibleOverride(this.boneID,
                this.defaultUsePosition, positionOverride.getX(),
                positionOverride.getY(), positionOverride.getZ())) {
            return;
        }
        float dx = positionOverride.getX() - this.defaultUsePosition.getX();
        float dy = positionOverride.getY() - this.defaultUsePosition.getY();
        float dz = positionOverride.getZ() - this.defaultUsePosition.getZ();
        if (((dx * dx) + (dy * dy)) + (dz * dz) <= 0.0001f * 0.0001f) {
            return;
        }
        this.basePosition.set(positionOverride);
        this.usePosition.set(positionOverride);
        // Correction 28 (deliberate deviation, Firestorm rule): while a mesh
        // joint-position override is active, the bone's shape offset is
        // discarded at composition -- the override IS the position
        // (LLJoint::setPosition, indra/llcharacter/lljoint.cpp, SL-315).
        this.positionOverrideActive = true;
    }

    public final void updateGlobalPos(AnimationSkeletonData animationSkeletonData, float[] floats, float[] floats2) {
        float f;
        float f2;
        float f3;
        Intrinsics.checkNotNullParameter(animationSkeletonData, "animationSkeletonData");
        Intrinsics.checkNotNullParameter(floats, "floats");
        Intrinsics.checkNotNullParameter(floats2, "floats2");
        int animatedIndex = this.boneID.getAnimatedIndex();
        int i2 = animatedIndex * 4;
        int i3 = animatedIndex * 16;
        float posClaimWeight = 0.0f;
        if (animatedIndex >= 0) {
            float[] animOffsets = animationSkeletonData.getAnimOffsets();
            float f4 = animOffsets[i2 + 3];
            if (f4 > 0.0f) {
                posClaimWeight = f4;
                float f5 = animOffsets[i2] * f4;
                float f6 = animOffsets[i2 + 1] * f4;
                float f7 = animOffsets[i2 + 2] * f4;
                f = f7;
                f2 = f6;
                f3 = f5;
            } else {
                f = 0.0f;
                f2 = 0.0f;
                f3 = 0.0f;
            }
        } else {
            f = 0.0f;
            f2 = 0.0f;
            f3 = 0.0f;
        }
        float offsetX = this.positionOverrideActive ? 0.0f : this.offset.getX();
        float offsetY = this.positionOverrideActive ? 0.0f : this.offset.getY();
        float offsetZ = this.positionOverrideActive ? 0.0f : this.offset.getZ();
        SLSkeletonBone parent = this.parent;
        if (parent == null) {
            Matrix.setIdentityM(this.tempMatrix, 0);
            Matrix.translateM(this.tempMatrix, 0, this.usePosition.getX() + offsetX + f3 + this.physicsOffsetX, this.usePosition.getY() + offsetY + f2 + this.physicsOffsetY, this.usePosition.getZ() + f + offsetZ + this.physicsOffsetZ);
        } else {
            // Shape x animation composition fix (D1 + D6, convicted by
            // ShapeAnimCompositionHarnessTest, 2026-12-04: ear fixture
            // 4.386 cm, of which D1 = 4.377 cm; leg knee +6.41 cm =
            // 0.32 x the animated delta). Linden treats a joint position
            // as ONE value: the animation blender REPLACES it with the
            // blended key value while the POS channel is claimed, and
            // LLXformMatrix::update multiplies the WHOLE local position
            // by the parent joint's local scale. The old summand
            // composition scaled only usePosition (D6: the animated
            // delta and the shape offset escaped the parent scale) and
            // added the shape offset on top of the animated key (D1).
            // Now: the whole composed local translation --
            // usePosition + shape contribution + anim term -- is
            // multiplied by the parent scale. A fully claimed joint
            // contributes exactly key * parentScale; an unclaimed
            // joint (base + shape) * parentScale. The root branch
            // above has no parent and is unchanged (the harness
            // excluded the pelvis/root special cases). D2 (the second
            // total-weight application in the offset producer) is NOT
            // touched -- the harness ran at W = 1, where it is a
            // no-op, and did not convict it.
            //
            // UNIFIED6 (regression audit, B-1): the shape summand is
            // no longer dropped in full at any nonzero claim (the
            // unified3 binary gate overshot Linden): it is scaled by
            // (1 - W), W = posClaimWeight = animOffsets[j*4+3], the
            // total claimed POS weight. Linden's blender treats the
            // joint position as one value and blends
            // (1-f)*(base + shape) + f*key during eases; scaling the
            // shape summand by (1 - W) reproduces exactly that blend
            // against this composition's anim term. At W = 1 the
            // summand vanishes (the harness-convicted behaviour is
            // preserved bit-for-bit); at W = 0 the static composition
            // is unchanged; at partial claims the joint no longer pops
            // by (1 - W) * shapeOffset when an animation starts/stops
            // or sits displaced under a layered facial AO.
            float shapeScale = 1.0f - posClaimWeight;
            float shapeX = offsetX * shapeScale;
            float shapeY = offsetY * shapeScale;
            float shapeZ = offsetZ * shapeScale;
            // BUILD 9.77: physics offset composes inside the
            // parent-scale multiply like every other local
            // term, and is not gated by positionOverrideActive
            // or the animation claim (CVs have no claim).
            Matrix.translateM(this.tempMatrix, 0, parent.globalMatrix, 0, (this.usePosition.getX() + shapeX + f3 + this.physicsOffsetX) * parent.scale.getX(), (this.usePosition.getY() + shapeY + f2 + this.physicsOffsetY) * parent.scale.getY(), (this.usePosition.getZ() + shapeZ + f + this.physicsOffsetZ) * parent.scale.getZ());
        }
        if (animatedIndex < 0) {
            System.arraycopy(this.tempMatrix, 0, this.globalMatrix, 0, 16);
        } else {
            Matrix.multiplyMM(this.globalMatrix, 0, this.tempMatrix, 0, animationSkeletonData.getAnimMatrix(), i3);
        }
        Matrix.scaleM(floats2, this.boneIndex * 16, this.globalMatrix, 0, this.scale.getX(), this.scale.getY(), this.scale.getZ());
        Matrix.translateM(floats, this.boneIndex * 16, floats2, this.boneIndex * 16, -this.globalBaseX, -this.globalBaseY, -this.globalBaseZ);
    }
}
