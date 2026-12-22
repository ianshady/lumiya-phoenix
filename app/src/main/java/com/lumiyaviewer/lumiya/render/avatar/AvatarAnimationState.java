package com.lumiyaviewer.lumiya.render.avatar;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.anim.AnimationCache;
import java.lang.ref.WeakReference;
import java.util.Collection;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarAnimationState.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001f\n\u0002\u0018\u0002\n\u0002\b\r\u0018\u0000 22\u00020\u0001:\u000212B\u0019\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0001\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u001a\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u001bH\u0016J\u001d\u0010\u001c\u001a\u00020\u001b2\u0006\u0010\u001d\u001a\u00020\u000e2\u0006\u0010\u001e\u001a\u00020\u001bH\u0000¢\u0006\u0002\b\u001fJ)\u0010 \u001a\u00020\u00172\f\u0010!\u001a\b\u0012\u0004\u0012\u00020#0\"2\f\u0010$\u001a\b\u0012\u0004\u0012\u00020&0%H\u0000¢\u0006\u0002\b'J\r\u0010(\u001a\u00020\u001bH\u0000¢\u0006\u0002\b)J\r\u0010*\u001a\u00020\u001bH\u0000¢\u0006\u0002\b+J\u0017\u0010,\u001a\u00020\u00172\b\b\u0001\u0010-\u001a\u00020\u0003H\u0000¢\u0006\u0002\b.J\u0015\u0010/\u001a\u00020\u001b2\u0006\u0010\u001d\u001a\u00020\u000eH\u0000¢\u0006\u0002\b0R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u0004\u0018\u00010\n8\u0002@\u0002X\u0083\u000e¢\u0006\b\n\u0000\u0012\u0004\b\u000b\u0010\fR\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00050\u000f8\u0002X\u0083\u0004¢\u0006\b\n\u0000\u0012\u0004\b\u0010\u0010\fR\u000e\u0010\u0011\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R&\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0012\u001a\u00020\u00038\u0006@BX\u0087\u000e¢\u0006\u000e\n\u0000\u0012\u0004\b\u0013\u0010\f\u001a\u0004\b\u0014\u0010\u0015¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationState;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "sequenceInfo", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "drawableAvatar", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "(Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;)V", "animationData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "animationPair", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationState$AnimationPair;", "getAnimationPair$annotations", "()V", "dataRequestIssuedMs", "", "Ljava/lang/ref/WeakReference;", "getDrawableAvatar$annotations", "lastDataRequestMs", "<set-?>", "getSequenceInfo$annotations", "getSequenceInfo", "()Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "OnResourceReady", "", "obj", "", "z", "", "ensureAnimationData", "nowMs", "force", "ensureAnimationData$app_debug", "getRunningAnimations", "builder", "Lcom/google/common/collect/ImmutableList$Builder;", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "collection", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "getRunningAnimations$app_debug", "hasAnimationData", "hasAnimationData$app_debug", "hasStopped", "hasStopped$app_debug", "updateSequenceInfo", "animationSequenceInfo", "updateSequenceInfo$app_debug", "watchdogDataRequest", "watchdogDataRequest$app_debug", "AnimationPair", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarAnimationState implements ResourceConsumer {
    private static final long DATA_RETRY_INTERVAL_MS = 5000;
    private static final long WATCHDOG_MOVEMENT_STALE_MS = 1250;
    private static final long WATCHDOG_STALE_MS = 6000;
    private volatile AnimationData animationData;
    private volatile AnimationPair animationPair;
    private volatile long dataRequestIssuedMs;
    private final WeakReference<DrawableAvatar> drawableAvatar;
    // ANIMESH (unified4): alternative data-ready notification for
    // control avatars, which are not DrawableAvatars. Null on the
    // avatar path, whose behavior is unchanged.
    private final Runnable dataReadyCallback;
    private volatile long lastDataRequestMs;
    private volatile AnimationSequenceInfo sequenceInfo;

    @Nullable
    private static /* synthetic */ void getAnimationPair$annotations() {
    }

    @Nonnull
    private static /* synthetic */ void getDrawableAvatar$annotations() {
    }

    @Nonnull
    public static /* synthetic */ void getSequenceInfo$annotations() {
    }

    public AvatarAnimationState(@Nonnull AnimationSequenceInfo sequenceInfo, @Nonnull DrawableAvatar drawableAvatar) {
        Intrinsics.checkNotNullParameter(sequenceInfo, "sequenceInfo");
        Intrinsics.checkNotNullParameter(drawableAvatar, "drawableAvatar");
        this.drawableAvatar = new WeakReference<>(drawableAvatar);
        this.dataReadyCallback = null;
        this.sequenceInfo = sequenceInfo;
        this.lastDataRequestMs = System.currentTimeMillis();
        this.dataRequestIssuedMs = this.lastDataRequestMs;
        AnimationCache.INSTANCE.getInstance().RequestResource(sequenceInfo.animationID, (ResourceConsumer) this);
    }

    // ANIMESH (unified4): control-avatar constructor. Identical state
    // machine; when the animation asset arrives, the callback runs
    // instead of a DrawableAvatar poke.
    public AvatarAnimationState(@Nonnull AnimationSequenceInfo sequenceInfo, @Nonnull Runnable dataReadyCallback) {
        Intrinsics.checkNotNullParameter(sequenceInfo, "sequenceInfo");
        Intrinsics.checkNotNullParameter(dataReadyCallback, "dataReadyCallback");
        this.drawableAvatar = new WeakReference<>(null);
        this.dataReadyCallback = dataReadyCallback;
        this.sequenceInfo = sequenceInfo;
        this.lastDataRequestMs = System.currentTimeMillis();
        this.dataRequestIssuedMs = this.lastDataRequestMs;
        AnimationCache.INSTANCE.getInstance().RequestResource(sequenceInfo.animationID, (ResourceConsumer) this);
    }

    public final AnimationSequenceInfo getSequenceInfo() {
        return this.sequenceInfo;
    }

    /* JADX INFO: compiled from: AvatarAnimationState.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u0019\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0001\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\"\u0010\u0010\u001a\u00020\u00112\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\b0\u00132\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015J\u0006\u0010\u0017\u001a\u00020\u0018R\u001e\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\t\u0010\n\u001a\u0004\b\u000b\u0010\fR\u001e\u0010\r\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u000e\u0010\n\u001a\u0004\b\u000f\u0010\f¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarAnimationState$AnimationPair;", "", "animationSequenceInfo", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "animationData", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "(Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;)V", "runningAnimation", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "getRunningAnimation$annotations", "()V", "getRunningAnimation", "()Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningSequence;", "stoppingAnimation", "getStoppingAnimation$annotations", "getStoppingAnimation", "getRunningAnimations", "", "builder", "Lcom/google/common/collect/ImmutableList$Builder;", "collection", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarRunningAnimation;", "hasStopped", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AnimationPair {
        private final AvatarRunningSequence runningAnimation;
        private final AvatarRunningSequence stoppingAnimation;

        @Nullable
        public static /* synthetic */ void getRunningAnimation$annotations() {
        }

        @Nullable
        public static /* synthetic */ void getStoppingAnimation$annotations() {
        }

        public AnimationPair(@Nonnull AnimationSequenceInfo animationSequenceInfo, @Nonnull AnimationData animationData) {
            AvatarRunningSequence avatarRunningSequence;
            Intrinsics.checkNotNullParameter(animationSequenceInfo, "animationSequenceInfo");
            Intrinsics.checkNotNullParameter(animationData, "animationData");
            if (animationSequenceInfo.sequenceID != 0) {
                avatarRunningSequence = new AvatarRunningSequence(animationData, animationSequenceInfo.sequenceID, animationSequenceInfo.runningSince, -1L, animationSequenceInfo.dontEaseIn);
            } else {
                avatarRunningSequence = null;
            }
            this.runningAnimation = avatarRunningSequence;
            this.stoppingAnimation = animationSequenceInfo.stoppingSequenceID != 0 ? new AvatarRunningSequence(animationData, animationSequenceInfo.stoppingSequenceID, animationSequenceInfo.stoppingRunningSince, animationSequenceInfo.stoppingEasingOutSince, animationSequenceInfo.dontEaseIn) : null;
        }

        public final AvatarRunningSequence getRunningAnimation() {
            return this.runningAnimation;
        }

        public final AvatarRunningSequence getStoppingAnimation() {
            return this.stoppingAnimation;
        }

        public final void getRunningAnimations(ImmutableList.Builder<AvatarRunningSequence> builder, Collection<AvatarRunningAnimation> collection) {
            Intrinsics.checkNotNullParameter(builder, "builder");
            Intrinsics.checkNotNullParameter(collection, "collection");
            AvatarRunningSequence it = this.runningAnimation;
            if (it != null) {
                builder.add(it);
                it.getRunningAnimations(collection);
            }
            AvatarRunningSequence it2 = this.stoppingAnimation;
            if (it2 != null) {
                builder.add(it2);
                it2.getRunningAnimations(collection);
            }
        }

        public final boolean hasStopped() {
            if (this.runningAnimation != null) {
                return false;
            }
            AvatarRunningSequence avatarRunningSequence = this.stoppingAnimation;
            if (avatarRunningSequence != null) {
                return avatarRunningSequence.hasStopped();
            }
            return true;
        }
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object obj, boolean z) {
        if (obj instanceof AnimationData) {
            this.animationData = (AnimationData) obj;
            DrawableAvatar drawableAvatar = this.drawableAvatar.get();
            if (drawableAvatar != null) {
                drawableAvatar.updateRunningAnimations();
                return;
            }
            Runnable callback = this.dataReadyCallback;
            if (callback != null) {
                callback.run();
            }
            return;
        }
        if (obj == null) {
            this.animationData = null;
            this.dataRequestIssuedMs = System.currentTimeMillis();
        }
    }

    public final void getRunningAnimations$app_debug(ImmutableList.Builder<AvatarRunningSequence> builder, Collection<AvatarRunningAnimation> collection) {
        Intrinsics.checkNotNullParameter(builder, "builder");
        Intrinsics.checkNotNullParameter(collection, "collection");
        AnimationPair pair = this.animationPair;
        if (pair == null && this.animationData != null) {
            AnimationSequenceInfo animationSequenceInfo = this.sequenceInfo;
            AnimationData animationData = this.animationData;
            Intrinsics.checkNotNull(animationData);
            pair = new AnimationPair(animationSequenceInfo, animationData);
            this.animationPair = pair;
        }
        if (pair != null) {
            pair.getRunningAnimations(builder, collection);
        }
    }

    public final boolean hasStopped$app_debug() {
        AnimationPair animationPair = this.animationPair;
        if (animationPair != null) {
            return animationPair.hasStopped();
        }
        return false;
    }

    public final void updateSequenceInfo$app_debug(@Nonnull AnimationSequenceInfo animationSequenceInfo) {
        Intrinsics.checkNotNullParameter(animationSequenceInfo, "animationSequenceInfo");
        AnimationSequenceInfo current = this.sequenceInfo;
        boolean keepPair = this.animationPair != null && animationSequenceInfo.sequenceID != 0 && current.sequenceID != 0 && animationSequenceInfo.runningSince == current.runningSince && animationSequenceInfo.stoppingSequenceID == current.stoppingSequenceID && animationSequenceInfo.stoppingRunningSince == current.stoppingRunningSince && animationSequenceInfo.stoppingEasingOutSince == current.stoppingEasingOutSince;
        this.sequenceInfo = animationSequenceInfo;
        if (!keepPair) {
            this.animationPair = null;
        }
        watchdogDataRequest$app_debug(System.currentTimeMillis());
        ensureAnimationData$app_debug(System.currentTimeMillis(), false);
    }

    public final boolean ensureAnimationData$app_debug(long nowMs, boolean force) {
        if (this.animationData != null) {
            return false;
        }
        if (!force && nowMs - this.lastDataRequestMs < DATA_RETRY_INTERVAL_MS) {
            return false;
        }
        this.lastDataRequestMs = nowMs;
        this.dataRequestIssuedMs = nowMs;
        AnimationCache.INSTANCE.getInstance().RequestResource(this.sequenceInfo.animationID, (ResourceConsumer) this);
        return true;
    }

    public final boolean watchdogDataRequest$app_debug(long nowMs) {
        long staleMs;
        if (this.animationData != null || this.sequenceInfo.sequenceID == 0) {
            return false;
        }
        long issuedMs = this.dataRequestIssuedMs;
        if (AvatarVisualState.INSTANCE.isMovementAnimation(this.sequenceInfo.animationID)) {
            staleMs = WATCHDOG_MOVEMENT_STALE_MS;
        } else {
            staleMs = WATCHDOG_STALE_MS;
        }
        if (issuedMs == 0 || nowMs - issuedMs < staleMs) {
            return false;
        }
        this.dataRequestIssuedMs = nowMs;
        this.lastDataRequestMs = nowMs;
        AnimationCache cache = AnimationCache.INSTANCE.getInstance();
        cache.CancelRequest(this);
        cache.RequestResource(this.sequenceInfo.animationID, (ResourceConsumer) this);
        return true;
    }

    public final boolean hasAnimationData$app_debug() {
        return this.animationData != null;
    }

}
