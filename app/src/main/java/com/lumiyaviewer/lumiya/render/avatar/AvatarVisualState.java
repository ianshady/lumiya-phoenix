package com.lumiyaviewer.lumiya.render.avatar;

import com.google.common.collect.ImmutableSet;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.HoverHeight;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarVisualState.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\u0096\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010#\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b\t\n\u0002\u0010\t\n\u0002\b\t\u0018\u0000 H2\u00020\u0001:\u0001HB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\u000e\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 J\u000e\u0010!\u001a\u00020\u001e2\u0006\u0010\"\u001a\u00020#J\u0016\u0010$\u001a\u00020\u001e2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u0011J\u000e\u0010(\u001a\u00020\u001e2\u0006\u0010)\u001a\u00020*J\u0006\u0010+\u001a\u00020\u001eJ\u000e\u0010,\u001a\u00020-2\u0006\u0010.\u001a\u00020/J\u000e\u00100\u001a\u0002012\u0006\u0010.\u001a\u00020/J\f\u00102\u001a\b\u0012\u0004\u0012\u00020\n03J\u0006\u00104\u001a\u00020\u0003J\f\u00105\u001a\b\u0012\u0004\u0012\u00020\u000306J\b\u00107\u001a\u0004\u0018\u00010\fJ\u0006\u00108\u001a\u00020\u001cJ\u0006\u00109\u001a\u00020\u0011J\u0018\u0010:\u001a\u00020\u001e2\u0006\u0010;\u001a\u00020\u00032\u0006\u0010<\u001a\u00020\u000fH\u0002J\u0006\u0010=\u001a\u00020\u000fJ\u000e\u0010>\u001a\u00020\u000f2\u0006\u0010?\u001a\u00020@J\u0006\u0010A\u001a\u00020\u000fJ*\u0010B\u001a\u00020\u001e2\u0006\u0010;\u001a\u00020\u00032\u0006\u0010<\u001a\u00020\u000f2\u0006\u0010C\u001a\u00020@2\b\u0010D\u001a\u0004\u0018\u00010-H\u0002J\b\u0010E\u001a\u00020\u001eH\u0002J\b\u0010F\u001a\u00020\u001eH\u0002J\u0006\u0010G\u001a\u00020\u000fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u0010\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00030\u00138BX\u0082\u0004¢\u0006\u0006\u001a\u0004\b\u0014\u0010\u0015R \u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f0\t8BX\u0082\u0004¢\u0006\u0006\u001a\u0004\b\u0017\u0010\u0018R \u0010\u0019\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000f0\t8BX\u0082\u0004¢\u0006\u0006\u001a\u0004\b\u001a\u0010\u0018R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006I"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarVisualState;", "", "agentUUID", "Ljava/util/UUID;", "avatarObject", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;", "avatarUUID", "(Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectAvatarInfo;Ljava/util/UUID;)V", "animations", "", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationSequenceInfo;", "avatarShapeParams", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams;", "lastSignaled", "", "", "resyncValidationPending", "", "standStopPending", "", "getStandStopPending", "()Ljava/util/Set;", "standStopSent", "getStandStopSent", "()Ljava/util/Map;", "standSuppressed", "getStandSuppressed", "textures", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarTextures;", "ApplyAvatarAnimation", "", "avatarAnimation", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAnimation;", "ApplyAvatarAppearance", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "ApplyTextures", "textureEntry", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "z", "ApplyVisualParams", "ints", "", "clearStandSuppression", "createDrawableAvatar", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatar;", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "createDrawableAvatarStub", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableAvatarStub;", "getAnimationSequenceInfos", "", "getAvatarUUID", "getRunningAnimations", "", "getShapeParams", "getTextures", "isResyncValidationPending", "noteStandRelapse", "uuid", "sequenceID", "restartAnimations", "revokeNonBasicAnimations", "sitSinceMs", "", "standSuppressionCount", "startAnimation", "currentTime", "drawableAvatar", "updateAvatarShape", "updateTextures", "validatePlayingAgainstSignaled", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarVisualState {
    private static final long SIT_REVOKE_GRACE_MS = 2000;
    private static final ImmutableSet<UUID> basicAnimations;
    private static final UUID defaultStandingAnimation;
    private static final ImmutableSet<UUID> movementAnimations;
    private final UUID agentUUID;
    private final Map<UUID, AnimationSequenceInfo> animations;
    private final SLObjectAvatarInfo avatarObject;
    private volatile AvatarShapeParams avatarShapeParams;
    private final UUID avatarUUID;
    private volatile Map<UUID, Integer> lastSignaled;
    private volatile boolean resyncValidationPending;
    private final AvatarTextures textures;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final ConcurrentHashMap<UUID, Map<UUID, Integer>> agentStandSuppressed = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Map<UUID, Integer>> agentStandStopSent = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Set<UUID>> agentStandStopPending = new ConcurrentHashMap<>();

    @JvmStatic
    public static final List<UUID> drainStandStopPending(UUID uuid) {
        return INSTANCE.drainStandStopPending(uuid);
    }

    public static final ImmutableSet<UUID> getBasicAnimations() {
        return INSTANCE.getBasicAnimations();
    }

    @JvmStatic
    public static final boolean isMovementAnimation(UUID uuid) {
        return INSTANCE.isMovementAnimation(uuid);
    }

    public AvatarVisualState(UUID agentUUID, SLObjectAvatarInfo avatarObject, UUID avatarUUID) {
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        Intrinsics.checkNotNullParameter(avatarObject, "avatarObject");
        Intrinsics.checkNotNullParameter(avatarUUID, "avatarUUID");
        this.agentUUID = agentUUID;
        this.avatarObject = avatarObject;
        this.avatarUUID = avatarUUID;
        this.textures = new AvatarTextures();
        this.animations = new ConcurrentHashMap();
    }

    private final Map<UUID, Integer> getStandSuppressed() {
        return INSTANCE.standSuppressionFor(this.avatarUUID);
    }

    private final Map<UUID, Integer> getStandStopSent() {
        return INSTANCE.standStopSentFor(this.avatarUUID);
    }

    private final Set<UUID> getStandStopPending() {
        return INSTANCE.standStopPendingFor(this.avatarUUID);
    }

    private final void startAnimation(UUID uuid, int sequenceID, long currentTime, DrawableAvatar drawableAvatar) {
        AnimationSequenceInfo animationSequenceInfo;
        boolean changed;
        Integer suppressedSeq = getStandSuppressed().get(uuid);
        if (suppressedSeq != null) {
            if (suppressedSeq.intValue() == sequenceID) {
                noteStandRelapse(uuid, sequenceID);
                return;
            }
            getStandSuppressed().remove(uuid);
        }
        AnimationSequenceInfo existing = this.animations.get(uuid);
        if (existing == null) {
            Debug.Printf("Anim: Starting new animation %s seqID %d", uuid.toString(), Integer.valueOf(sequenceID));
            AnimationSequenceInfo newSequence = AnimationSequenceInfo.INSTANCE.newSequence(uuid, currentTime, sequenceID);
            this.animations.put(uuid, newSequence);
            animationSequenceInfo = newSequence;
            changed = true;
        } else if (sequenceID != existing.sequenceID) {
            if (existing.sequenceID != 0) {
                AnimationSequenceInfo resequenced = AnimationSequenceInfo.INSTANCE.resequence(existing, sequenceID);
                this.animations.put(uuid, resequenced);
                animationSequenceInfo = resequenced;
                changed = true;
            } else {
                AnimationSequenceInfo restartSequence = AnimationSequenceInfo.INSTANCE.restartSequence(currentTime, sequenceID, existing);
                this.animations.put(uuid, restartSequence);
                animationSequenceInfo = restartSequence;
                changed = true;
            }
        } else {
            animationSequenceInfo = existing;
            changed = false;
        }
        if (changed && drawableAvatar != null) {
            drawableAvatar.AnimationUpdate(animationSequenceInfo);
        }
    }

    private final synchronized void updateAvatarShape() {
        DrawableAvatar drawableAvatar = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this.avatarObject);
        AvatarShapeParams shapeParams = this.avatarShapeParams;
        if (drawableAvatar != null && shapeParams != null) {
            drawableAvatar.UpdateShapeParams(shapeParams);
        }
    }

    private final synchronized void updateTextures() {
        DrawableAvatar drawableAvatar = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this.avatarObject);
        if (drawableAvatar != null) {
            drawableAvatar.UpdateTextures(this.textures);
        }
    }

    /* JADX WARN: Code duplicated, block: B:129:0x01a7 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:130:0x01ac A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:134:0x016e A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:135:0x016e A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:80:0x019f  */
    /* JADX WARN: Code duplicated, block: B:81:0x01a0  */
    public final synchronized void ApplyAvatarAnimation(AvatarAnimation avatarAnimation) {
        boolean z;
        boolean completed;
        boolean z2;
        boolean changed;
        AnimationSequenceInfo animationSequenceInfo;
        boolean z3;
        Intrinsics.checkNotNullParameter(avatarAnimation, "avatarAnimation");
        long currentTimeMillis = System.currentTimeMillis();
        HashSet activeSet = new HashSet();
        HashSet<UUID> toStop = new HashSet(this.animations.keySet());
        DrawableAvatar drawableAvatar = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this.avatarObject);
        for (AvatarAnimation.AnimationList animationList : avatarAnimation.AnimationList_Fields) {
            UUID uuid = animationList.AnimID;
            if (uuid != null) {
                activeSet.add(uuid);
                toStop.remove(uuid);
                startAnimation(uuid, animationList.AnimSequenceID, currentTimeMillis, drawableAvatar);
            }
        }
        HashMap signaled = new HashMap();
        for (AvatarAnimation.AnimationList animationList2 : avatarAnimation.AnimationList_Fields) {
            UUID uuid2 = animationList2.AnimID;
            if (uuid2 != null) {
                signaled.put(uuid2, Integer.valueOf(animationList2.AnimSequenceID));
            }
        }
        this.lastSignaled = signaled;
        if (Collections.disjoint(activeSet, basicAnimations)) {
            toStop.remove(defaultStandingAnimation);
            startAnimation(defaultStandingAnimation, 1, currentTimeMillis, drawableAvatar);
        }
        for (UUID uuid3 : toStop) {
            AnimationSequenceInfo animationSequenceInfo2 = this.animations.get(uuid3);
            if (animationSequenceInfo2 != null) {
                boolean shouldRemove = false;
                if (animationSequenceInfo2.sequenceID != 0) {
                    AnimationSequenceInfo stopSequence = AnimationSequenceInfo.INSTANCE.stopSequence(currentTimeMillis, animationSequenceInfo2);
                    if (stopSequence != null) {
                        Map<UUID, AnimationSequenceInfo> map = this.animations;
                        Intrinsics.checkNotNull(uuid3);
                        map.put(uuid3, stopSequence);
                        changed = true;
                        animationSequenceInfo = stopSequence;
                    } else {
                        changed = true;
                        animationSequenceInfo = stopSequence;
                        shouldRemove = true;
                    }
                } else {
                    changed = false;
                    animationSequenceInfo = animationSequenceInfo2;
                }
                if (animationSequenceInfo != null) {
                    shouldRemove = shouldRemove || animationSequenceInfo.hasStopped(currentTimeMillis);
                }
                if (drawableAvatar != null) {
                    if (changed && !shouldRemove && animationSequenceInfo != null) {
                        drawableAvatar.AnimationUpdate(animationSequenceInfo);
                    }
                    if (!shouldRemove) {
                        Intrinsics.checkNotNull(uuid3);
                        shouldRemove = drawableAvatar.IsAnimationStopped(uuid3);
                    }
                }
                if (shouldRemove) {
                    Debug.Printf("Anim: Stopping animation %s", uuid3.toString());
                    this.animations.remove(uuid3);
                    if (drawableAvatar != null) {
                        Intrinsics.checkNotNull(uuid3);
                        drawableAvatar.AnimationRemove(uuid3);
                    }
                }
            }
        }
        if (!getStandSuppressed().isEmpty()) {
            Iterator<UUID> it = getStandSuppressed().keySet().iterator();
            while (it.hasNext()) {
                UUID suppressedUUID = it.next();
                if (!activeSet.contains(suppressedUUID)) {
                    it.remove();
                    getStandStopSent().remove(suppressedUUID);
                }
            }
        }
        AvatarVisualState $this$ApplyAvatarAnimation_u24lambda_u240 = this;
        Iterator<Map.Entry<UUID, AnimationSequenceInfo>> it2 = $this$ApplyAvatarAnimation_u24lambda_u240.animations.entrySet().iterator();
        while (it2.hasNext()) {
            Map.Entry<UUID, AnimationSequenceInfo> next = it2.next();
            UUID pruneUuid = next.getKey();
            AnimationSequenceInfo pruneInfo = next.getValue();
            if (pruneInfo.sequenceID == 0) {
                boolean completed2 = pruneInfo.hasStopped(currentTimeMillis) || (drawableAvatar != null && drawableAvatar.IsAnimationStopped(pruneUuid));
                if (completed2) {
                    it2.remove();
                    if (drawableAvatar != null) {
                        drawableAvatar.AnimationRemove(pruneUuid);
                    }
                }
            }
        }
        if (drawableAvatar != null) {
            drawableAvatar.resyncAnimations(new ArrayList(this.animations.values()), false);
        }
    }

    public final synchronized int restartAnimations() {
        int restarted;
        long now = System.currentTimeMillis();
        DrawableAvatar drawableAvatar = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this.avatarObject);
        Map<UUID, Integer> map = this.lastSignaled;
        restarted = 0;
        for (Map.Entry<UUID, AnimationSequenceInfo> entry : new ArrayList<>(this.animations.entrySet())) {
            Intrinsics.checkNotNull(entry);
            UUID uuid = (UUID) entry.getKey();
            AnimationSequenceInfo info = (AnimationSequenceInfo) entry.getValue();
            if (info.sequenceID != 0 && (map == null || Intrinsics.areEqual(uuid, defaultStandingAnimation) || map.containsKey(uuid))) {
                AnimationSequenceInfo fresh = AnimationSequenceInfo.INSTANCE.newSequence(uuid, now, info.sequenceID);
                this.animations.put(uuid, fresh);
                restarted++;
                if (drawableAvatar != null) {
                    drawableAvatar.AnimationUpdate(fresh);
                }
            }
        }
        if (drawableAvatar != null) {
            drawableAvatar.resyncAnimations(new ArrayList(this.animations.values()), true);
        }
        this.resyncValidationPending = true;
        return restarted;
    }

    /* JADX INFO: renamed from: isResyncValidationPending, reason: from getter */
    public final boolean getResyncValidationPending() {
        return this.resyncValidationPending;
    }

    public final synchronized int validatePlayingAgainstSignaled() {
        AnimationSequenceInfo twin;
        this.resyncValidationPending = false;
        Map<UUID, Integer> map = this.lastSignaled;
        if (map == null) {
            return 0;
        }
        long now = System.currentTimeMillis();
        DrawableAvatar drawableAvatar = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this.avatarObject);
        int stopped = 0;
        for (Map.Entry<UUID, AnimationSequenceInfo> entry : new ArrayList<>(this.animations.entrySet())) {
            Intrinsics.checkNotNull(entry);
            UUID uuid = (UUID) entry.getKey();
            AnimationSequenceInfo info = (AnimationSequenceInfo) entry.getValue();
            if (info.sequenceID != 0 && !Intrinsics.areEqual(uuid, defaultStandingAnimation) && !map.containsKey(uuid) && (twin = AnimationSequenceInfo.INSTANCE.stopSequence(now, info)) != null) {
                this.animations.put(uuid, twin);
                stopped++;
                if (drawableAvatar != null) {
                    drawableAvatar.AnimationUpdate(twin);
                }
            }
        }
        if (stopped > 0 && drawableAvatar != null) {
            drawableAvatar.resyncAnimations(new ArrayList(this.animations.values()), false);
        }
        return stopped;
    }

    public final synchronized int revokeNonBasicAnimations(long sitSinceMs) {
        int revoked;
        long now = System.currentTimeMillis();
        DrawableAvatar drawableAvatar = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this.avatarObject);
        revoked = 0;
        for (Map.Entry<UUID, AnimationSequenceInfo> entry : new ArrayList<>(this.animations.entrySet())) {
            Intrinsics.checkNotNull(entry);
            UUID uuid = (UUID) entry.getKey();
            AnimationSequenceInfo info = (AnimationSequenceInfo) entry.getValue();
            if (info.sequenceID != 0 && !basicAnimations.contains(uuid) && (sitSinceMs <= 0 || info.runningSince >= sitSinceMs - SIT_REVOKE_GRACE_MS)) {
                AnimationSequenceInfo stopped = AnimationSequenceInfo.INSTANCE.stopSequence(now, info);
                if (stopped != null) {
                    this.animations.put(uuid, stopped);
                    getStandSuppressed().put(uuid, Integer.valueOf(info.sequenceID));
                    revoked++;
                    if (drawableAvatar != null) {
                        drawableAvatar.AnimationUpdate(stopped);
                    }
                }
            }
        }
        if (revoked > 0 && drawableAvatar != null) {
            drawableAvatar.resyncAnimations(new ArrayList(this.animations.values()), false);
        }
        return revoked;
    }

    public final synchronized void clearStandSuppression() {
        getStandSuppressed().clear();
        getStandStopSent().clear();
        getStandStopPending().clear();
    }

    private final void noteStandRelapse(UUID uuid, int sequenceID) {
        try {
            if (this.avatarObject.getParentObject() != null) {
                return;
            }
            Integer num = getStandStopSent().get(uuid);
            if (num != null && num.intValue() == sequenceID) {
                return;
            }
            getStandStopSent().put(uuid, Integer.valueOf(sequenceID));
            getStandStopPending().add(uuid);
        } catch (Exception e) {
        }
    }

    public final synchronized void ApplyAvatarAppearance(AvatarAppearance avatarAppearance) {
        Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
        /* BUILD 9.99: hover terms for other avatars.
         * Shape Hover is visual param 252, beyond the
         * 218-param shape array; the hover offset rides
         * the AppearanceHover block, zeroed when absent
         * (Firestorm llvoavatar.cpp:11328-11342). Self
         * is authoritative locally (wearable shape +
         * per-account preference), never from this echo. */
        if (!this.avatarObject.getIsMyAvatarField()) {
            if (avatarAppearance.VisualParam_Fields.size()
                    > HoverHeight.SHAPE_HOVER_PARAM_INDEX) {
                HoverHeight.setShapeHover(this.avatarUUID,
                        HoverHeight.shapeWeightFromByte(
                                avatarAppearance.VisualParam_Fields
                                        .get(HoverHeight
                                                .SHAPE_HOVER_PARAM_INDEX)
                                        .ParamValue));
            }
            HoverHeight.setHoverOffset(this.avatarUUID,
                    avatarAppearance.AppearanceHover_Fields
                                    .isEmpty()
                            ? 0.0f
                            : avatarAppearance
                                    .AppearanceHover_Fields
                                    .get(0).HoverHeightZ);
        }
        AvatarShapeParams oldParams = this.avatarShapeParams;
        this.avatarShapeParams = AvatarShapeParams.INSTANCE.create(oldParams, avatarAppearance);
        if (!Intrinsics.areEqual(this.avatarShapeParams, oldParams)) {
            updateAvatarShape();
        }
        /* BUILD 9.141 counters: appearance received
         * (self vs other) and bake/texture UUID set
         * actually changed -- her scan separates
         * "message never arrived" from "arrived but
         * textures unchanged". */
        if (this.avatarObject.getIsMyAvatarField()) {
            com.lumiyaviewer.lumiya.render.Perf9141.appearanceSelf9141++;
        } else {
            com.lumiyaviewer.lumiya.render.Perf9141.appearanceOther9141++;
        }
        if (this.textures.ApplyAvatarAppearance(avatarAppearance)) {
            com.lumiyaviewer.lumiya.render.Perf9141.appearanceTexChanged9141++;
            updateTextures();
        }
    }

    public final synchronized void ApplyTextures(SLTextureEntry textureEntry, boolean z) {
        Intrinsics.checkNotNullParameter(textureEntry, "textureEntry");
        if (this.textures.ApplyTextures(textureEntry, z)) {
            updateTextures();
        }
    }

    public final synchronized void ApplyVisualParams(int[] ints) {
        Intrinsics.checkNotNullParameter(ints, "ints");
        AvatarShapeParams oldParams = this.avatarShapeParams;
        this.avatarShapeParams = AvatarShapeParams.INSTANCE.create(oldParams, ints);
        if (!Intrinsics.areEqual(this.avatarShapeParams, oldParams)) {
            updateAvatarShape();
        }
    }

    public final synchronized DrawableAvatar createDrawableAvatar(DrawableStore drawableStore) {
        DrawableAvatar drawableAvatar;
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        drawableAvatar = new DrawableAvatar(drawableStore, this.agentUUID, this.avatarObject, this.avatarUUID, this.animations);
        AvatarShapeParams shapeParams = this.avatarShapeParams;
        if (shapeParams != null) {
            drawableAvatar.UpdateShapeParams(shapeParams);
        }
        drawableAvatar.UpdateTextures(this.textures);
        return drawableAvatar;
    }

    public final synchronized DrawableAvatarStub createDrawableAvatarStub(DrawableStore drawableStore) {
        Intrinsics.checkNotNullParameter(drawableStore, "drawableStore");
        return new DrawableAvatarStub(drawableStore, this.agentUUID, this.avatarObject);
    }

    public final synchronized Set<UUID> getRunningAnimations() {
        return this.animations.keySet();
    }

    public final synchronized AvatarShapeParams getShapeParams() {
        return this.avatarShapeParams;
    }

    public final AvatarTextures getTextures() {
        return this.textures;
    }

    public final UUID getAvatarUUID() {
        return this.avatarUUID;
    }

    public final List<AnimationSequenceInfo> getAnimationSequenceInfos() {
        return new ArrayList(this.animations.values());
    }

    public final int standSuppressionCount() {
        return getStandSuppressed().size();
    }

    /* JADX INFO: compiled from: AvatarVisualState.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010#\n\u0000\n\u0002\u0010%\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00070\u00152\u0006\u0010\u0016\u001a\u00020\u0007H\u0007J\u0010\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0007H\u0007J\u0016\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00070\b2\u0006\u0010\u0016\u001a\u00020\u0007H\u0002J\u001c\u0010\u001b\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u000b0\n2\u0006\u0010\u0016\u001a\u00020\u0007H\u0002J\u001c\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u000b0\n2\u0006\u0010\u0016\u001a\u00020\u0007H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R \u0010\u0005\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00070\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\t\u001a\u001a\u0012\u0004\u0012\u00020\u0007\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u000b0\n0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\f\u001a\u001a\u0012\u0004\u0012\u00020\u0007\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u000b0\n0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00070\u000e8\u0006X\u0087\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b\u000f\u0010\u0002\u001a\u0004\b\u0010\u0010\u0011R\u000e\u0010\u0012\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00070\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarVisualState$Companion;", "", "()V", "SIT_REVOKE_GRACE_MS", "", "agentStandStopPending", "Ljava/util/concurrent/ConcurrentHashMap;", "Ljava/util/UUID;", "", "agentStandStopSent", "", "", "agentStandSuppressed", "basicAnimations", "Lcom/google/common/collect/ImmutableSet;", "getBasicAnimations$annotations", "getBasicAnimations", "()Lcom/google/common/collect/ImmutableSet;", "defaultStandingAnimation", "movementAnimations", "drainStandStopPending", "", "avatarUUID", "isMovementAnimation", "", "uuid", "standStopPendingFor", "standStopSentFor", "standSuppressionFor", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public static /* synthetic */ void getBasicAnimations$annotations() {
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final Map<UUID, Integer> standSuppressionFor(UUID avatarUUID) {
            ConcurrentHashMap concurrentHashMap = AvatarVisualState.agentStandSuppressed;
            final Function1<UUID, Map<UUID, Integer>> avatarVisualState$Companion$standSuppressionFor$1 = new Function1<UUID, Map<UUID, Integer>>() { // from class: com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState$Companion$standSuppressionFor$1
                @Override // kotlin.jvm.functions.Function1
                public final Map<UUID, Integer> invoke(UUID it) {
                    Intrinsics.checkNotNullParameter(it, "it");
                    return new ConcurrentHashMap();
                }
            };
            Object objComputeIfAbsent = concurrentHashMap.computeIfAbsent(avatarUUID, new Function() { // from class: com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState$Companion$$ExternalSyntheticLambda2
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return AvatarVisualState.Companion.standSuppressionFor$lambda$0(avatarVisualState$Companion$standSuppressionFor$1, obj);
                }
            });
            Intrinsics.checkNotNullExpressionValue(objComputeIfAbsent, "computeIfAbsent(...)");
            return (Map) objComputeIfAbsent;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final Map standSuppressionFor$lambda$0(Function1 tmp0, Object p0) {
            Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
            return (Map) tmp0.invoke(p0);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final Map<UUID, Integer> standStopSentFor(UUID avatarUUID) {
            ConcurrentHashMap concurrentHashMap = AvatarVisualState.agentStandStopSent;
            final Function1<UUID, Map<UUID, Integer>> avatarVisualState$Companion$standStopSentFor$1 = new Function1<UUID, Map<UUID, Integer>>() { // from class: com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState$Companion$standStopSentFor$1
                @Override // kotlin.jvm.functions.Function1
                public final Map<UUID, Integer> invoke(UUID it) {
                    Intrinsics.checkNotNullParameter(it, "it");
                    return new ConcurrentHashMap();
                }
            };
            Object objComputeIfAbsent = concurrentHashMap.computeIfAbsent(avatarUUID, new Function() { // from class: com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState$Companion$$ExternalSyntheticLambda1
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return AvatarVisualState.Companion.standStopSentFor$lambda$1(avatarVisualState$Companion$standStopSentFor$1, obj);
                }
            });
            Intrinsics.checkNotNullExpressionValue(objComputeIfAbsent, "computeIfAbsent(...)");
            return (Map) objComputeIfAbsent;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final Map standStopSentFor$lambda$1(Function1 tmp0, Object p0) {
            Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
            return (Map) tmp0.invoke(p0);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final Set<UUID> standStopPendingFor(UUID avatarUUID) {
            ConcurrentHashMap concurrentHashMap = AvatarVisualState.agentStandStopPending;
            final Function1<UUID, Set<UUID>> avatarVisualState$Companion$standStopPendingFor$1 = new Function1<UUID, Set<UUID>>() { // from class: com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState$Companion$standStopPendingFor$1
                @Override // kotlin.jvm.functions.Function1
                public final Set<UUID> invoke(UUID it) {
                    Intrinsics.checkNotNullParameter(it, "it");
                    return ConcurrentHashMap.newKeySet();
                }
            };
            Object objComputeIfAbsent = concurrentHashMap.computeIfAbsent(avatarUUID, new Function() { // from class: com.lumiyaviewer.lumiya.render.avatar.AvatarVisualState$Companion$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return AvatarVisualState.Companion.standStopPendingFor$lambda$2(avatarVisualState$Companion$standStopPendingFor$1, obj);
                }
            });
            Intrinsics.checkNotNullExpressionValue(objComputeIfAbsent, "computeIfAbsent(...)");
            return (Set) objComputeIfAbsent;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final Set standStopPendingFor$lambda$2(Function1 tmp0, Object p0) {
            Intrinsics.checkNotNullParameter(tmp0, "$tmp0");
            return (Set) tmp0.invoke(p0);
        }

        @JvmStatic
        public final List<UUID> drainStandStopPending(UUID avatarUUID) {
            Intrinsics.checkNotNullParameter(avatarUUID, "avatarUUID");
            Set pending = (Set) AvatarVisualState.agentStandStopPending.get(avatarUUID);
            if (pending == null) {
                return CollectionsKt.emptyList();
            }
            ArrayList drained = new ArrayList();
            Iterator iterator = pending.iterator();
            while (iterator.hasNext()) {
                drained.add(iterator.next());
                iterator.remove();
            }
            return drained;
        }

        @JvmStatic
        public final boolean isMovementAnimation(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return AvatarVisualState.movementAnimations.contains(uuid);
        }

        public final ImmutableSet<UUID> getBasicAnimations() {
            return AvatarVisualState.basicAnimations;
        }
    }

    static {
        ImmutableSet<UUID> immutableSetBuild = new ImmutableSet.Builder().add(UUID.fromString("6ed24bd8-91aa-4b12-ccc7-c97c857ab4e0")).add(UUID.fromString("f5fc7433-043d-e819-8298-f519a119b688")).add(UUID.fromString("05ddbff8-aaa9-92a1-2b74-8fe77a29b445")).add(UUID.fromString("47f5f6fb-22e5-ae44-f871-73aaaf4a6022")).add(UUID.fromString("aec4610c-757f-bc4e-c092-c6e9caf18daf")).add(UUID.fromString("2b5a38b2-5e00-3a97-a495-4c826bc443e6")).add(UUID.fromString("4ae8016b-31b9-03bb-c401-b1ea941db41d")).add(UUID.fromString("20f063ea-8306-2562-0b07-5c853b37b31e")).add(UUID.fromString("62c5de58-cb33-5743-3d07-9e4cd4352864")).build();
        Intrinsics.checkNotNullExpressionValue(immutableSetBuild, "build(...)");
        movementAnimations = immutableSetBuild;
        UUID uuidFromString = UUID.fromString("2408fe9e-df1d-1d7d-f4ff-1384fa7b350f");
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        defaultStandingAnimation = uuidFromString;
        ImmutableSet<UUID> immutableSetBuild2 = new ImmutableSet.Builder().add(UUID.fromString("2408fe9e-df1d-1d7d-f4ff-1384fa7b350f")).add(UUID.fromString("15468e00-3400-bb66-cecc-646d7c14458e")).add(UUID.fromString("370f3a20-6ca6-9971-848c-9a01bc42ae3c")).add(UUID.fromString("42b46214-4b44-79ae-deb8-0df61424ff4b")).add(UUID.fromString("f22fed8b-a5ed-2c93-64d5-bdd8b93c889f")).add(UUID.fromString("201f3fdf-cb1f-dbec-201f-7333e328ae7c")).add(UUID.fromString("47f5f6fb-22e5-ae44-f871-73aaaf4a6022")).add(UUID.fromString("aec4610c-757f-bc4e-c092-c6e9caf18daf")).add(UUID.fromString("2b5a38b2-5e00-3a97-a495-4c826bc443e6")).add(UUID.fromString("4ae8016b-31b9-03bb-c401-b1ea941db41d")).add(UUID.fromString("20f063ea-8306-2562-0b07-5c853b37b31e")).add(UUID.fromString("62c5de58-cb33-5743-3d07-9e4cd4352864")).add(UUID.fromString("05ddbff8-aaa9-92a1-2b74-8fe77a29b445")).add(UUID.fromString("6ed24bd8-91aa-4b12-ccc7-c97c857ab4e0")).add(UUID.fromString("f5fc7433-043d-e819-8298-f519a119b688")).build();
        Intrinsics.checkNotNullExpressionValue(immutableSetBuild2, "build(...)");
        basicAnimations = immutableSetBuild2;
    }
}
