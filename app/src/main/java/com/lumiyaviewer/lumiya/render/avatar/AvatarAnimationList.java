package com.lumiyaviewer.lumiya.render.avatar;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.ArrayList;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarAnimationList.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0000\u0018\u00002\u00020\u0001B\u0013\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\u0002\u0010\u0005J?\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00102\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00140\u00132\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00160\u0013¢\u0006\u0002\u0010\u0017J\u000e\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001bR\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\n0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationList;", "", "states", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationState;", "(Ljava/util/Collection;)V", "animations", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "sequences", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "animate", "", "avatarSkeleton", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;", "priorityRot", "", "priorityPos", "quaternions", "", "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "positions", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "(Lcom/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton;[F[F[Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "needAnimate", "", "now", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarAnimationList {
    private final ImmutableList<AvatarRunningAnimation> animations;
    private final ImmutableList<AvatarRunningSequence> sequences;

    public AvatarAnimationList(Collection<AvatarAnimationState> states) {
        Intrinsics.checkNotNullParameter(states, "states");
        ArrayList runningAnimations = new ArrayList(states.size());
        ImmutableList.Builder<AvatarRunningSequence> builder = ImmutableList.builder();
        for (AvatarAnimationState state : states) {
            Intrinsics.checkNotNull(builder);
            state.getRunningAnimations$app_debug(builder, runningAnimations);
        }
        CollectionsKt.sort(runningAnimations);
        ImmutableList<AvatarRunningSequence> immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.sequences = immutableListBuild;
        ImmutableList<AvatarRunningAnimation> immutableListCopyOf = ImmutableList.copyOf((Collection) runningAnimations);
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        this.animations = immutableListCopyOf;
    }

    public final void animate(AvatarSkeleton avatarSkeleton, float[] priorityRot, float[] priorityPos, LLQuaternion[] quaternions, LLVector3[] positions) {
        Intrinsics.checkNotNullParameter(avatarSkeleton, "avatarSkeleton");
        Intrinsics.checkNotNullParameter(priorityRot, "priorityRot");
        Intrinsics.checkNotNullParameter(priorityPos, "priorityPos");
        Intrinsics.checkNotNullParameter(quaternions, "quaternions");
        Intrinsics.checkNotNullParameter(positions, "positions");
        /* BUILD 9.139: index loop over the immutable
         * list (identical order, no iterator alloc
         * per avatar per frame). OFF = exact 9.138. */
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            com.lumiyaviewer.lumiya.render.Perf9139
                    .avatarIterAvoided9139++;
            for (int i = 0; i < this.animations.size(); i++) {
                this.animations.get(i).animate(
                        avatarSkeleton, priorityRot,
                        priorityPos, quaternions, positions);
            }
        } else {
            UnmodifiableIterator<AvatarRunningAnimation> it = this.animations.iterator();
            while (it.hasNext()) {
                AvatarRunningAnimation animation = it.next();
                animation.animate(avatarSkeleton, priorityRot, priorityPos, quaternions, positions);
            }
        }
        int length = priorityRot.length;
        for (int i = 0; i < length; i++) {
            float remaining = 1.0f - priorityRot[i];
            if (remaining > 0.01f && remaining < 1.0f) {
                float factor = 1.0f / remaining;
                LLQuaternion quaternion = quaternions[i];
                quaternion.setX(quaternion.getX() * factor);
                quaternion.setY(quaternion.getY() * factor);
                quaternion.setZ(quaternion.getZ() * factor);
                quaternion.setW(quaternion.getW() * factor);
            }
        }
    }

    public final boolean needAnimate(long now) {
        boolean result = false;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            com.lumiyaviewer.lumiya.render.Perf9139
                    .avatarIterAvoided9139++;
            for (int i = 0; i < this.sequences.size(); i++) {
                result |= this.sequences.get(i)
                        .needAnimate(now);
            }
        } else {
            UnmodifiableIterator<AvatarRunningSequence> it = this.sequences.iterator();
            while (it.hasNext()) {
                AvatarRunningSequence sequence = it.next();
                result |= sequence.needAnimate(now);
            }
        }
        return result;
    }
}
