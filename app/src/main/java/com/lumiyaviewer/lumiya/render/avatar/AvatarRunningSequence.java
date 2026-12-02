package com.lumiyaviewer.lumiya.render.avatar;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarRunningSequence.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u001f\n\u0002\b\u0003\b\u0010\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ\u0006\u0010\u000f\u001a\u00020\u0005J\u0014\u0010\u0010\u001a\u00020\u00112\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000e0\u0013J\u000e\u0010\u0014\u001a\u00020\n2\u0006\u0010\u0015\u001a\u00020\u0007R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationTiming;", "animationData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "sequenceID", "", "runningSince", "", "stoppingSince", "dontEaseIn", "", "(Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;IJJZ)V", "runningAnimations", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "getAnimationPriority", "getRunningAnimations", "", "collection", "", "needAnimate", "now", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AvatarRunningSequence extends AnimationTiming {
    private final AnimationData animationData;
    private final boolean dontEaseIn;
    private final ImmutableList<AvatarRunningAnimation> runningAnimations;
    private final long runningSince;
    public final int sequenceID;
    private final long stoppingSince;

    public AvatarRunningSequence(AnimationData animationData, int sequenceID, long runningSince, long stoppingSince, boolean dontEaseIn) {
        Intrinsics.checkNotNullParameter(animationData, "animationData");
        this.animationData = animationData;
        this.sequenceID = sequenceID;
        this.runningSince = runningSince;
        this.stoppingSince = stoppingSince;
        this.dontEaseIn = dontEaseIn;
        this.runningAnimations = this.animationData.createRunningAnimations$app_debug(this);
    }

    public final int getAnimationPriority() {
        return this.animationData.getAnimPriority();
    }

    public final void getRunningAnimations(Collection<AvatarRunningAnimation> collection) {
        Intrinsics.checkNotNullParameter(collection, "collection");
        collection.addAll(this.runningAnimations);
    }

    public final boolean needAnimate(long now) {
        return this.animationData.updateAnimationTiming$app_debug(now, this.runningSince, this.stoppingSince, this.dontEaseIn, this);
    }
}
