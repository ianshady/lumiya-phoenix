package com.lumiyaviewer.lumiya.render.avatar;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AnimationSequenceInfo.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0005\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B?\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u000e\u0010\u000e\u001a\u00020\f2\u0006\u0010\u000f\u001a\u00020\u0007R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "", "animationID", "Ljava/util/UUID;", "sequenceID", "", "runningSince", "", "stoppingSequenceID", "stoppingRunningSince", "stoppingEasingOutSince", "dontEaseIn", "", "(Ljava/util/UUID;IJIJJZ)V", "hasStopped", "now", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AnimationSequenceInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int INVALID_SEQUENCE_ID = 0;
    private static final long INVALID_TIMESTAMP = -1;
    public static final long MAX_ANIMATION_LENGTH = 60000;
    public final UUID animationID;
    public final boolean dontEaseIn;
    public final long runningSince;
    public final int sequenceID;
    public final long stoppingEasingOutSince;
    public final long stoppingRunningSince;
    public final int stoppingSequenceID;

    public /* synthetic */ AnimationSequenceInfo(UUID uuid, int i, long j, int i2, long j2, long j3, boolean z, DefaultConstructorMarker defaultConstructorMarker) {
        this(uuid, i, j, i2, j2, j3, z);
    }

    @JvmStatic
    public static final AnimationSequenceInfo newSequence(UUID uuid, long j, int i) {
        return INSTANCE.newSequence(uuid, j, i);
    }

    @JvmStatic
    public static final AnimationSequenceInfo resequence(AnimationSequenceInfo animationSequenceInfo, int i) {
        return INSTANCE.resequence(animationSequenceInfo, i);
    }

    @JvmStatic
    public static final AnimationSequenceInfo restartSequence(long j, int i, AnimationSequenceInfo animationSequenceInfo) {
        return INSTANCE.restartSequence(j, i, animationSequenceInfo);
    }

    @JvmStatic
    public static final AnimationSequenceInfo stopSequence(long j, AnimationSequenceInfo animationSequenceInfo) {
        return INSTANCE.stopSequence(j, animationSequenceInfo);
    }

    private AnimationSequenceInfo(UUID animationID, int sequenceID, long runningSince, int stoppingSequenceID, long stoppingRunningSince, long stoppingEasingOutSince, boolean dontEaseIn) {
        this.animationID = animationID;
        this.sequenceID = sequenceID;
        this.runningSince = runningSince;
        this.stoppingSequenceID = stoppingSequenceID;
        this.stoppingRunningSince = stoppingRunningSince;
        this.stoppingEasingOutSince = stoppingEasingOutSince;
        this.dontEaseIn = dontEaseIn;
    }

    public final boolean hasStopped(long now) {
        return this.sequenceID == 0 && (this.stoppingSequenceID == 0 || now >= this.stoppingEasingOutSince + MAX_ANIMATION_LENGTH);
    }

    /* JADX INFO: compiled from: AnimationSequenceInfo.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u0004H\u0007J\u0018\u0010\u000e\u001a\u00020\t2\u0006\u0010\u000f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u0004H\u0007J \u0010\u0010\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\tH\u0007J\u001a\u0010\u0011\u001a\u0004\u0018\u00010\t2\u0006\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo$Companion;", "", "()V", "INVALID_SEQUENCE_ID", "", "INVALID_TIMESTAMP", "", "MAX_ANIMATION_LENGTH", "newSequence", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "animationID", "Ljava/util/UUID;", "runningSince", "sequenceID", "resequence", "previous", "restartSequence", "stopSequence", "now", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final AnimationSequenceInfo newSequence(UUID animationID, long runningSince, int sequenceID) {
            Intrinsics.checkNotNullParameter(animationID, "animationID");
            return new AnimationSequenceInfo(animationID, sequenceID, runningSince, 0, -1L, -1L, false, null);
        }

        @JvmStatic
        public final AnimationSequenceInfo resequence(AnimationSequenceInfo previous, int sequenceID) {
            Intrinsics.checkNotNullParameter(previous, "previous");
            return new AnimationSequenceInfo(previous.animationID, sequenceID, previous.runningSince, previous.stoppingSequenceID, previous.stoppingRunningSince, previous.stoppingEasingOutSince, previous.dontEaseIn, null);
        }

        @JvmStatic
        public final AnimationSequenceInfo restartSequence(long runningSince, int sequenceID, AnimationSequenceInfo previous) {
            Intrinsics.checkNotNullParameter(previous, "previous");
            if (previous.sequenceID != 0) {
                return new AnimationSequenceInfo(previous.animationID, sequenceID, runningSince, previous.sequenceID, previous.runningSince, runningSince, true, null);
            }
            return new AnimationSequenceInfo(previous.animationID, sequenceID, runningSince, previous.stoppingSequenceID, previous.stoppingRunningSince, previous.stoppingRunningSince, true, null);
        }

        @JvmStatic
        public final AnimationSequenceInfo stopSequence(long now, AnimationSequenceInfo previous) {
            Intrinsics.checkNotNullParameter(previous, "previous");
            if (previous.sequenceID != 0) {
                return new AnimationSequenceInfo(previous.animationID, 0, -1L, previous.sequenceID, previous.runningSince, now, previous.dontEaseIn, null);
            }
            return null;
        }
    }
}
