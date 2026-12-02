package com.lumiyaviewer.lumiya.render.avatar;

import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarRunningAnimation.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0000\u0018\u0000 \u00172\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0017B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J?\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\f2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00120\u000f¢\u0006\u0002\u0010\u0013J\u0011\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0000H\u0096\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "", "sequence", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "jointSet", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointSet;", "(Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData$AnimationJointSet;)V", "animate", "", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "floats", "", "floats2", "quaternions", "", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "vector3s", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "(Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;[F[F[Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "compareTo", "", "other", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarRunningAnimation implements Comparable<AvatarRunningAnimation> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final AnimationData.AnimationJointSet jointSet;
    private final AvatarRunningSequence sequence;

    @JvmStatic
    public static final int compare(int i, int i2, int i3, int i4) {
        return INSTANCE.compare(i, i2, i3, i4);
    }

    public AvatarRunningAnimation(AvatarRunningSequence sequence, AnimationData.AnimationJointSet jointSet) {
        Intrinsics.checkNotNullParameter(sequence, "sequence");
        Intrinsics.checkNotNullParameter(jointSet, "jointSet");
        this.sequence = sequence;
        this.jointSet = jointSet;
    }

    public final void animate(AvatarSkeleton avatarSkeleton, float[] floats, float[] floats2, LLQuaternion[] quaternions, LLVector3[] vector3s) {
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        Intrinsics.checkNotNullParameter(floats, "floats");
        Intrinsics.checkNotNullParameter(floats2, "floats2");
        Intrinsics.checkNotNullParameter(quaternions, "quaternions");
        Intrinsics.checkNotNullParameter(vector3s, "vector3s");
        this.jointSet.animate$app_debug(avatarSkeleton, this.sequence, floats, floats2, quaternions, vector3s);
    }

    @Override // java.lang.Comparable
    public int compareTo(AvatarRunningAnimation other) {
        Intrinsics.checkNotNullParameter(other, "other");
        int priority = other.jointSet.getPriority() - this.jointSet.getPriority();
        if (priority != 0) {
            return priority;
        }
        int sequenceOrder = other.sequence.sequenceID - this.sequence.sequenceID;
        if (sequenceOrder != 0) {
            return sequenceOrder;
        }
        return 0;
    }

    /* JADX INFO: compiled from: AvatarRunningAnimation.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0004H\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation$Companion;", "", "()V", "compare", "", "priorityA", "sequenceIdA", "priorityB", "sequenceIdB", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int compare(int priorityA, int sequenceIdA, int priorityB, int sequenceIdB) {
            int priority = priorityB - priorityA;
            if (priority != 0) {
                return priority;
            }
            return sequenceIdB - sequenceIdA;
        }
    }
}
