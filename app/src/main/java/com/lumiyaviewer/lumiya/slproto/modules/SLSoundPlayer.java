package com.lumiyaviewer.lumiya.slproto.modules;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.app.NotificationCompat;
import com.google.common.logging.nano.Vr;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.media.SoundManager;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.res.executors.LoaderExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.handler.SLMessageHandler;
import com.lumiyaviewer.lumiya.slproto.messages.AttachedSound;
import com.lumiyaviewer.lumiya.slproto.messages.AttachedSoundGainChange;
import com.lumiyaviewer.lumiya.slproto.messages.PreloadSound;
import com.lumiyaviewer.lumiya.slproto.messages.SoundTrigger;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SLSoundPlayer.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000 \u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0010\b\u0016\u0018\u0000 Q2\u00020\u0001:\u0006PQRSTUB\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0007J\u0010\u0010\u0018\u001a\u00020\u00152\u0006\u0010\u0019\u001a\u00020\u001aH\u0007J\b\u0010\u001b\u001a\u00020\u0015H\u0016J\b\u0010\u001c\u001a\u00020\u0015H\u0016J\u0010\u0010\u001d\u001a\u00020\u00152\u0006\u0010\u001e\u001a\u00020\u001fH\u0007J\u0010\u0010 \u001a\u00020\u00152\u0006\u0010!\u001a\u00020\"H\u0007J\u0012\u0010#\u001a\u00020$2\b\u0010%\u001a\u0004\u0018\u00010&H\u0002J\u0019\u0010'\u001a\u0004\u0018\u00010$2\b\u0010%\u001a\u0004\u0018\u00010&H\u0002¢\u0006\u0002\u0010(Jb\u0010)\u001a\u00020\u00152\u0006\u0010*\u001a\u00020\t2\u0006\u0010+\u001a\u00020,2\u0006\u0010-\u001a\u00020$2\n\b\u0002\u0010.\u001a\u0004\u0018\u00010\t2\b\b\u0002\u0010/\u001a\u0002002\b\b\u0002\u00101\u001a\u0002022\n\b\u0002\u0010%\u001a\u0004\u0018\u00010&2\b\b\u0002\u00103\u001a\u0002002\n\b\u0002\u00104\u001a\u0004\u0018\u00010\tH\u0002J\u0012\u00105\u001a\u0002002\b\u00106\u001a\u0004\u0018\u00010\tH\u0002J\u0018\u00107\u001a\u0002002\u0006\u0010.\u001a\u00020\t2\u0006\u00108\u001a\u00020\rH\u0002J\u0012\u00109\u001a\u0004\u0018\u00010:2\u0006\u0010.\u001a\u00020\tH\u0002J\u0012\u0010;\u001a\u0004\u0018\u00010&2\u0006\u0010<\u001a\u00020:H\u0002J\u0012\u0010;\u001a\u0004\u0018\u00010&2\u0006\u0010.\u001a\u00020\tH\u0002J\u0010\u0010=\u001a\u00020\u00152\u0006\u0010>\u001a\u00020?H\u0007J\u000e\u0010@\u001a\u00020\u00152\u0006\u0010*\u001a\u00020\tJ\u0006\u0010A\u001a\u00020\u0015J(\u0010B\u001a\u00020\u00152\u0006\u0010C\u001a\u00020\t2\u0006\u0010*\u001a\u00020\t2\u0006\u0010-\u001a\u00020$2\u0006\u0010/\u001a\u000200H\u0002J\b\u0010D\u001a\u00020\u0015H\u0002J\u0018\u0010E\u001a\u00020F2\u0006\u0010.\u001a\u00020\t2\u0006\u00108\u001a\u00020\rH\u0002J\b\u0010G\u001a\u00020\u0015H\u0002J*\u0010H\u001a\u0002022\b\u0010.\u001a\u0004\u0018\u00010\t2\u0006\u0010/\u001a\u0002002\u0006\u0010I\u001a\u0002002\u0006\u00108\u001a\u00020\rH\u0002J@\u0010J\u001a\u00020\u00152\u0006\u0010C\u001a\u00020\t2\u0006\u0010K\u001a\u00020\t2\u0006\u0010-\u001a\u00020$2\u0006\u0010/\u001a\u0002002\u0006\u0010<\u001a\u00020:2\u0006\u0010L\u001a\u00020&2\u0006\u00108\u001a\u00020\rH\u0002J\b\u0010M\u001a\u00020\u0015H\u0002J\b\u0010N\u001a\u00020\u0015H\u0002J\u0010\u0010O\u001a\u00020\u00152\u0006\u00108\u001a\u00020\rH\u0002R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\r0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u000e\u001a\u0012\u0012\u0004\u0012\u00020\t\u0012\b\u0012\u00060\u000fR\u00020\u00000\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u00110\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u00130\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006V"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "avatarControl", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;)V", "attachedIntent", "Ljava/util/concurrent/ConcurrentHashMap;", "Ljava/util/UUID;", "attachedTickTimer", "Ljava/util/Timer;", "failedFetches", "", "inFlight", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$FetchRequest;", "postponedStarts", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$PostponedStart;", "sourceCadence", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$SourceCadence;", "HandleAttachedSound", "", "attachedSound", "Lcom/lumiyaviewer/lumiya/slproto/messages/AttachedSound;", "HandleAttachedSoundGainChange", "gainChange", "Lcom/lumiyaviewer/lumiya/slproto/messages/AttachedSoundGainChange;", "HandleCircuitReady", "HandleCloseCircuit", "HandlePreloadSound", "preloadSound", "Lcom/lumiyaviewer/lumiya/slproto/messages/PreloadSound;", "HandleSoundTrigger", "soundTrigger", "Lcom/lumiyaviewer/lumiya/slproto/messages/SoundTrigger;", "distanceFalloff", "", "position", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "distanceMeters", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)Ljava/lang/Float;", "fetch", "soundID", "purpose", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$Purpose;", "gain", "objectID", "loop", "", "soundClass", "Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "staleExempt", "cadenceKey", "isNullUUID", "uuid", "isPromoted", "nowMs", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "objectPosition", "info", "onGlobalOptionsChanged", NotificationCompat.CATEGORY_EVENT, "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "playGestureSound", "playIMSessionSound", "postponeAttached", "objId", "processPostponedStarts", "recordAudibleStart", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$CadenceTransition;", "revalidateAttachedSounds", "sourceClassFor", "attachmentSide", "startAttachedPlay", "sndId", "srcPos", "startAttachedTick", "stopAttachedTick", "sweepCadence", "CadenceTransition", "Companion", "FetchRequest", "PostponedStart", HttpHeaders.PURPOSE, "SourceCadence", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLSoundPlayer extends SLModule {
    private static final int ASSET_TYPE_SOUND = 1;
    private static final int ATTACHED_FLAG_LOOP = 1;
    private static final long ATTACHED_TICK_MS = 1000;
    private static final int CADENCE_SWEEP_THRESHOLD = 512;
    private static final long DEMOTE_SILENCE_MS = 30000;
    private static final long FAILED_FETCH_COOLDOWN_MS = 60000;
    private static final UUID IM_SESSION_SOUND_ID;
    private static final float MIN_AUDIBLE_FACTOR = 0.01f;
    private static final long POSTPONE_MAX_MS = 15000;
    private static final int PROMOTE_STARTS = 3;
    private static final long PROMOTE_WINDOW_MS = 30000;
    private static final float REF_DISTANCE_M = 1.0f;
    private static final float ROLLOFF_FACTOR = 1.0f;
    private static final long STALE_FETCH_MS = 4000;
    private final ConcurrentHashMap<UUID, UUID> attachedIntent;
    private volatile Timer attachedTickTimer;
    private final SLAvatarControl avatarControl;
    private final ConcurrentHashMap<UUID, Long> failedFetches;
    private final ConcurrentHashMap<UUID, FetchRequest> inFlight;
    private final ConcurrentHashMap<UUID, PostponedStart> postponedStarts;
    private final ConcurrentHashMap<UUID, SourceCadence> sourceCadence;
    private static final UUID NULL_UUID = new UUID(0, 0);

    /* JADX INFO: compiled from: SLSoundPlayer.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$CadenceTransition;", "", "(Ljava/lang/String;I)V", "NONE", "PROMOTED", "DEMOTED", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum CadenceTransition {
        NONE,
        PROMOTED,
        DEMOTED;

        private static final /* synthetic */ CadenceTransition[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<CadenceTransition> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: SLSoundPlayer.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$Purpose;", "", "(Ljava/lang/String;I)V", "TRIGGER", "PRELOAD", "ATTACHED", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private enum Purpose {
        TRIGGER,
        PRELOAD,
        ATTACHED;

        private static final /* synthetic */ Purpose[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<Purpose> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLSoundPlayer(SLAgentCircuit agentCircuit, SLAvatarControl avatarControl) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(avatarControl, "avatarControl");
        this.avatarControl = avatarControl;
        this.inFlight = new ConcurrentHashMap<>();
        this.failedFetches = new ConcurrentHashMap<>();
        this.sourceCadence = new ConcurrentHashMap<>();
        this.attachedIntent = new ConcurrentHashMap<>();
        this.postponedStarts = new ConcurrentHashMap<>();
    }

    /* JADX INFO: compiled from: SLSoundPlayer.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0002\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u0017\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00040\u0010¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$SourceCadence;", "", "()V", "lastStartMs", "", "getLastStartMs", "()J", "setLastStartMs", "(J)V", "promoted", "", "getPromoted", "()Z", "setPromoted", "(Z)V", "starts", "Ljava/util/ArrayDeque;", "getStarts", "()Ljava/util/ArrayDeque;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SourceCadence {
        private long lastStartMs;
        private boolean promoted;
        private final ArrayDeque<Long> starts = new ArrayDeque<>();

        public final ArrayDeque<Long> getStarts() {
            return this.starts;
        }

        public final long getLastStartMs() {
            return this.lastStartMs;
        }

        public final void setLastStartMs(long j) {
            this.lastStartMs = j;
        }

        public final boolean getPromoted() {
            return this.promoted;
        }

        public final void setPromoted(boolean z) {
            this.promoted = z;
        }
    }

    /* JADX INFO: compiled from: SLSoundPlayer.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\n\b\u0002\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$PostponedStart;", "", "soundID", "Ljava/util/UUID;", "gain", "", "loop", "", "postedMs", "", "(Ljava/util/UUID;FZJ)V", "getGain", "()F", "getLoop", "()Z", "getPostedMs", "()J", "getSoundID", "()Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class PostponedStart {
        private final float gain;
        private final boolean loop;
        private final long postedMs;
        private final UUID soundID;

        public PostponedStart(UUID soundID, float gain, boolean loop, long postedMs) {
            Intrinsics.checkNotNullParameter(soundID, "soundID");
            this.soundID = soundID;
            this.gain = gain;
            this.loop = loop;
            this.postedMs = postedMs;
        }

        public final UUID getSoundID() {
            return this.soundID;
        }

        public final float getGain() {
            return this.gain;
        }

        public final boolean getLoop() {
            return this.loop;
        }

        public final long getPostedMs() {
            return this.postedMs;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void postponeAttached(UUID objId, UUID soundID, float gain, boolean loop) {
        long nowMs = System.currentTimeMillis();
        PostponedStart existing = this.postponedStarts.get(objId);
        if (existing != null && Intrinsics.areEqual(existing.getSoundID(), soundID)) {
            return;
        }
        this.postponedStarts.put(objId, new PostponedStart(soundID, gain, loop, nowMs));
        Debug.Printf("SLSoundPlayer: postponing attached sound %s obj %s (source unresolved)", soundID, objId);
    }

    private final boolean isPromoted(UUID objectID, long nowMs) {
        SourceCadence cadence = this.sourceCadence.get(objectID);
        boolean z = false;
        if (cadence == null) {
            return false;
        }
        synchronized (cadence) {
            if (cadence.getPromoted() && nowMs - cadence.getLastStartMs() <= 30000) {
                z = true;
            }
        }
        return z;
    }

    private final SoundManager.SoundClass sourceClassFor(UUID objectID, boolean loop, boolean attachmentSide, long nowMs) {
        // BUILD 38 (Nessa's classification rule, 2026-12-04): any sound whose
        // source is not connected to an avatar is classed AMBIENT and governed
        // by the Ambient toggle; only avatar-connected sources (attachments,
        // avatars, gesture bytes) stay in SOUNDS. Loop state and the cadence
        // promotion no longer decide class (the cadence tracker still records
        // starts, it just does not reclassify). Deliberate divergence from the
        // reference viewer, which classes world/object bytes as SFX.
        if (attachmentSide) {
            return SoundManager.SoundClass.SOUNDS;
        }
        return SoundManager.SoundClass.AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final CadenceTransition recordAudibleStart(UUID objectID, long nowMs) {
        CadenceTransition transition;
        SourceCadence sourceCadencePutIfAbsent;
        ConcurrentMap<UUID, SourceCadence> $this$getOrPut$iv = this.sourceCadence;
        SourceCadence sourceCadence = $this$getOrPut$iv.get(objectID);
        if (sourceCadence == null && (sourceCadencePutIfAbsent = $this$getOrPut$iv.putIfAbsent(objectID, (sourceCadence = new SourceCadence()))) != null) {
            sourceCadence = sourceCadencePutIfAbsent;
        }
        SourceCadence cadence = sourceCadence;
        Intrinsics.checkNotNull(cadence);
        synchronized (cadence) {
            transition = CadenceTransition.NONE;
            if (cadence.getPromoted() && nowMs - cadence.getLastStartMs() > 30000) {
                cadence.setPromoted(false);
                cadence.getStarts().clear();
                transition = CadenceTransition.DEMOTED;
            }
            while (true) {
                Long lPeekFirst = cadence.getStarts().peekFirst();
                if (lPeekFirst == null) {
                    break;
                }
                Intrinsics.checkNotNull(lPeekFirst);
                long head = lPeekFirst.longValue();
                if (nowMs - head <= 30000) {
                    break;
                }
                cadence.getStarts().pollFirst();
            }
            cadence.getStarts().addLast(Long.valueOf(nowMs));
            cadence.setLastStartMs(nowMs);
            if (!cadence.getPromoted() && cadence.getStarts().size() >= 3) {
                cadence.setPromoted(true);
                transition = CadenceTransition.PROMOTED;
            }
        }
        return transition;
    }

    private final void sweepCadence(long nowMs) {
        if (this.sourceCadence.size() <= 512) {
            return;
        }
        Iterator<Map.Entry<UUID, SourceCadence>> it = this.sourceCadence.entrySet().iterator();
        while (it.hasNext()) {
            SourceCadence value = it.next().getValue();
            Intrinsics.checkNotNullExpressionValue(value, "<get-value>(...)");
            SourceCadence cadence = value;
            synchronized (cadence) {
                if (!cadence.getPromoted() && nowMs - cadence.getLastStartMs() > 30000) {
                    it.remove();
                }
                Unit unit = Unit.INSTANCE;
            }
        }
    }

    /* JADX INFO: compiled from: SLSoundPlayer.kt */
    @Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b#\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0003\n\u0000\b\u0082\u0004\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u0003Bi\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u000b\u001a\u00020\f\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0010\u0012\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u0012\u0012\b\b\u0002\u0010\u0013\u001a\u00020\f\u0012\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0015J\u0010\u0010<\u001a\u00020=2\u0006\u0010>\u001a\u00020\u0002H\u0016J\u0010\u0010?\u001a\u00020=2\u0006\u0010@\u001a\u00020AH\u0016R\u001c\u0010\u0014\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0017\"\u0004\b\u0018\u0010\u0019R\u001a\u0010\b\u001a\u00020\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001a\u0010\u001b\"\u0004\b\u001c\u0010\u001dR\u001a\u0010\u000b\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001e\u0010\u001f\"\u0004\b \u0010!R\u001c\u0010\n\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\"\u0010\u0017\"\u0004\b#\u0010\u0019R\u001c\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b$\u0010%\"\u0004\b&\u0010'R\u001a\u0010\u0006\u001a\u00020\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010)\"\u0004\b*\u0010+R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b,\u0010-R\u001a\u0010\r\u001a\u00020\u000eX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b.\u0010/\"\u0004\b0\u00101R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b2\u0010\u0017R\u001a\u0010\u0013\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b3\u0010\u001f\"\u0004\b4\u0010!R(\u00105\u001a\u0010\u0012\u0004\u0012\u000207\u0012\u0004\u0012\u00020\u0002\u0018\u000106X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b8\u00109\"\u0004\b:\u0010;¨\u0006B"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$FetchRequest;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "soundID", "Ljava/util/UUID;", "purpose", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$Purpose;", "gain", "", "objectID", "loop", "", "soundClass", "Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "requestedAtMs", "", "position", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "staleExempt", "cadenceKey", "(Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$Purpose;FLjava/util/UUID;ZLcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;JLcom/lumiyaviewer/lumiya/slproto/types/LLVector3;ZLjava/util/UUID;)V", "getCadenceKey", "()Ljava/util/UUID;", "setCadenceKey", "(Ljava/util/UUID;)V", "getGain", "()F", "setGain", "(F)V", "getLoop", "()Z", "setLoop", "(Z)V", "getObjectID", "setObjectID", "getPosition", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "setPosition", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "getPurpose", "()Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$Purpose;", "setPurpose", "(Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer$Purpose;)V", "getRequestedAtMs", "()J", "getSoundClass", "()Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "setSoundClass", "(Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;)V", "getSoundID", "getStaleExempt", "setStaleExempt", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "getSubscription", "()Lcom/lumiyaviewer/lumiya/react/Subscription;", "setSubscription", "(Lcom/lumiyaviewer/lumiya/react/Subscription;)V", "onData", "", "data", "onError", "error", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class FetchRequest implements Subscription.OnData<AssetData>, Subscription.OnError {
        private UUID cadenceKey;
        private float gain;
        private boolean loop;
        private UUID objectID;
        private LLVector3 position;
        private Purpose purpose;
        private final long requestedAtMs;
        private SoundManager.SoundClass soundClass;
        private final UUID soundID;
        private boolean staleExempt;
        private Subscription<AssetKey, AssetData> subscription;
        final /* synthetic */ SLSoundPlayer this$0;

        /* JADX INFO: compiled from: SLSoundPlayer.kt */
        @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[Purpose.values().length];
                try {
                    iArr[Purpose.PRELOAD.ordinal()] = 1;
                } catch (NoSuchFieldError e) {
                }
                try {
                    iArr[Purpose.TRIGGER.ordinal()] = 2;
                } catch (NoSuchFieldError e2) {
                }
                try {
                    iArr[Purpose.ATTACHED.ordinal()] = 3;
                } catch (NoSuchFieldError e3) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        public FetchRequest(SLSoundPlayer this$0, UUID soundID, Purpose purpose, float gain, UUID objectID, boolean loop, SoundManager.SoundClass soundClass, long requestedAtMs, LLVector3 position, boolean staleExempt, UUID cadenceKey) {
            Intrinsics.checkNotNullParameter(soundID, "soundID");
            Intrinsics.checkNotNullParameter(purpose, "purpose");
            Intrinsics.checkNotNullParameter(soundClass, "soundClass");
            this.this$0 = this$0;
            this.soundID = soundID;
            this.purpose = purpose;
            this.gain = gain;
            this.objectID = objectID;
            this.loop = loop;
            this.soundClass = soundClass;
            this.requestedAtMs = requestedAtMs;
            this.position = position;
            this.staleExempt = staleExempt;
            this.cadenceKey = cadenceKey;
        }

        public /* synthetic */ FetchRequest(SLSoundPlayer sLSoundPlayer, UUID uuid, Purpose purpose, float f, UUID uuid2, boolean z, SoundManager.SoundClass soundClass, long j, LLVector3 lLVector3, boolean z2, UUID uuid3, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(sLSoundPlayer, uuid, purpose, f, (i & 8) != 0 ? null : uuid2, (i & 16) != 0 ? false : z, (i & 32) != 0 ? SoundManager.SoundClass.SOUNDS : soundClass, (i & 64) != 0 ? System.currentTimeMillis() : j, (i & 128) != 0 ? null : lLVector3, (i & 256) != 0 ? false : z2, (i & 512) != 0 ? null : uuid3);
        }

        public final UUID getSoundID() {
            return this.soundID;
        }

        public final Purpose getPurpose() {
            return this.purpose;
        }

        public final void setPurpose(Purpose purpose) {
            Intrinsics.checkNotNullParameter(purpose, "<set-?>");
            this.purpose = purpose;
        }

        public final float getGain() {
            return this.gain;
        }

        public final void setGain(float f) {
            this.gain = f;
        }

        public final UUID getObjectID() {
            return this.objectID;
        }

        public final void setObjectID(UUID uuid) {
            this.objectID = uuid;
        }

        public final boolean getLoop() {
            return this.loop;
        }

        public final void setLoop(boolean z) {
            this.loop = z;
        }

        public final SoundManager.SoundClass getSoundClass() {
            return this.soundClass;
        }

        public final void setSoundClass(SoundManager.SoundClass soundClass) {
            Intrinsics.checkNotNullParameter(soundClass, "<set-?>");
            this.soundClass = soundClass;
        }

        public final long getRequestedAtMs() {
            return this.requestedAtMs;
        }

        public final LLVector3 getPosition() {
            return this.position;
        }

        public final void setPosition(LLVector3 lLVector3) {
            this.position = lLVector3;
        }

        public final boolean getStaleExempt() {
            return this.staleExempt;
        }

        public final void setStaleExempt(boolean z) {
            this.staleExempt = z;
        }

        public final UUID getCadenceKey() {
            return this.cadenceKey;
        }

        public final void setCadenceKey(UUID uuid) {
            this.cadenceKey = uuid;
        }

        public final Subscription<AssetKey, AssetData> getSubscription() {
            return this.subscription;
        }

        public final void setSubscription(Subscription<AssetKey, AssetData> subscription) {
            this.subscription = subscription;
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public void onData(AssetData data) {
            String dropReason;
            float liveGain;
            String dropReason2;
            float liveGain2;
            LLVector3 livePos;
            boolean postpone;
            Intrinsics.checkNotNullParameter(data, "data");
            this.this$0.inFlight.remove(this.soundID, this);
            Subscription<AssetKey, AssetData> subscription = this.subscription;
            if (subscription != null) {
                subscription.unsubscribe();
            }
            byte[] bytes = data.getData();
            if (data.getStatus() != 1 || bytes == null) {
                this.this$0.failedFetches.put(this.soundID, Long.valueOf(System.currentTimeMillis()));
                Debug.Printf("SLSoundPlayer: fetch failed for sound %s (status %d)", this.soundID, Integer.valueOf(data.getStatus()));
                return;
            }
            this.this$0.failedFetches.remove(this.soundID);
            switch (WhenMappings.$EnumSwitchMapping$0[this.purpose.ordinal()]) {
                case 1:
                    SoundManager.INSTANCE.cacheAsset(this.soundID, bytes);
                    break;
                case 2:
                    float liveGain3 = this.gain;
                    LLVector3 pos = this.position;
                    if (pos != null && this.this$0.distanceMeters(pos) == null) {
                        // BUILD 38 (distance rule): positioned source, agent
                        // position unknown -- drop rather than play at
                        // null-distance full volume.
                        dropReason = "no-agent-position";
                        liveGain = liveGain3;
                    } else if (!this.staleExempt && System.currentTimeMillis() - this.requestedAtMs > SLSoundPlayer.STALE_FETCH_MS) {
                        dropReason = "stale";
                        liveGain = liveGain3;
                    } else if (pos != null) {
                        float liveGain4 = this.gain * this.this$0.distanceFalloff(pos);
                        if (liveGain4 > 0.0f) {
                            dropReason = null;
                            liveGain = liveGain4;
                        } else {
                            dropReason = "out-of-range";
                            liveGain = liveGain4;
                        }
                    } else {
                        dropReason = null;
                        liveGain = liveGain3;
                    }
                    if (dropReason != null) {
                        SoundManager.INSTANCE.cacheAsset(this.soundID, bytes);
                        Debug.Printf("SLSoundPlayer: dropping fetched trigger play for %s (reason=%s)", this.soundID, dropReason);
                        break;
                    } else {
                        SoundManager soundManager = SoundManager.INSTANCE;
                        UUID uuid = this.soundID;
                        SoundManager.SoundClass soundClass = this.soundClass;
                        Float fDistanceMeters = this.this$0.distanceMeters(pos);
                        boolean started = soundManager.playAsset(uuid, bytes, liveGain, (24 & 8) != 0 ? false : false, (24 & 16) != 0 ? null : null, (24 & 32) != 0 ? SoundManager.SoundClass.SOUNDS : soundClass, (24 & 64) != 0 ? Float.NaN : fDistanceMeters != null ? fDistanceMeters.floatValue() : Float.NaN);
                        UUID key = this.cadenceKey;
                        if (started && key != null) {
                            this.this$0.recordAudibleStart(key, System.currentTimeMillis());
                            break;
                        }
                    }
                    break;
                case 3:
                    UUID obj = this.objectID;
                    if (obj != null) {
                        float liveGain5 = this.gain;
                        if (!Intrinsics.areEqual(this.this$0.attachedIntent.get(obj), this.soundID)) {
                            dropReason2 = "source-gone";
                            liveGain2 = liveGain5;
                            livePos = null;
                            postpone = false;
                        } else if (System.currentTimeMillis() - this.requestedAtMs <= SLSoundPlayer.STALE_FETCH_MS) {
                            LLVector3 livePos2 = this.this$0.objectPosition(obj);
                            if (livePos2 != null && this.this$0.distanceMeters(livePos2) == null) {
                                // BUILD 38 (distance rule): agent position not
                                // yet known -- postpone instead of starting at
                                // null-distance full volume.
                                dropReason2 = null;
                                liveGain2 = liveGain5;
                                livePos = livePos2;
                                postpone = true;
                            } else if (livePos2 != null) {
                                float falloff = this.this$0.distanceFalloff(livePos2);
                                if (falloff > 0.0f) {
                                    dropReason2 = null;
                                    liveGain2 = this.gain * falloff;
                                    livePos = livePos2;
                                    postpone = false;
                                } else {
                                    dropReason2 = "out-of-range";
                                    liveGain2 = liveGain5;
                                    livePos = livePos2;
                                    postpone = false;
                                }
                            } else {
                                dropReason2 = null;
                                liveGain2 = liveGain5;
                                livePos = livePos2;
                                postpone = true;
                            }
                        } else {
                            dropReason2 = "stale";
                            liveGain2 = liveGain5;
                            livePos = null;
                            postpone = false;
                        }
                        if (postpone) {
                            SoundManager.INSTANCE.cacheAsset(this.soundID, bytes);
                            this.this$0.postponeAttached(obj, this.soundID, this.gain, this.loop);
                            break;
                        } else if (dropReason2 != null) {
                            SoundManager.INSTANCE.cacheAsset(this.soundID, bytes);
                            Debug.Printf("SLSoundPlayer: dropping fetched attached play for %s obj %s (reason=%s)", this.soundID, obj, dropReason2);
                            break;
                        } else {
                            SoundManager soundManager2 = SoundManager.INSTANCE;
                            UUID uuid2 = this.soundID;
                            boolean z = this.loop;
                            SoundManager.SoundClass soundClass2 = this.soundClass;
                            Float fDistanceMeters2 = this.this$0.distanceMeters(livePos);
                            boolean started2 = soundManager2.playAsset(uuid2, bytes, liveGain2, z, obj, soundClass2, fDistanceMeters2 != null ? fDistanceMeters2.floatValue() : Float.NaN);
                            UUID key2 = this.cadenceKey;
                            if (started2 && key2 != null) {
                                this.this$0.recordAudibleStart(key2, System.currentTimeMillis());
                            }
                            if (this.loop && livePos != null) {
                                SoundManager.INSTANCE.setAttachedDistanceFactor(obj, this.this$0.distanceFalloff(livePos));
                                break;
                            }
                        }
                    }
                    break;
            }
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
        public void onError(Throwable error) {
            Intrinsics.checkNotNullParameter(error, "error");
            this.this$0.inFlight.remove(this.soundID, this);
            Subscription<AssetKey, AssetData> subscription = this.subscription;
            if (subscription != null) {
                subscription.unsubscribe();
            }
            this.this$0.failedFetches.put(this.soundID, Long.valueOf(System.currentTimeMillis()));
            Debug.Printf("SLSoundPlayer: fetch error for sound %s: %s", this.soundID, error.getMessage());
        }
    }

    static /* synthetic */ void fetch$default(SLSoundPlayer sLSoundPlayer, UUID uuid, Purpose purpose, float f, UUID uuid2, boolean z, SoundManager.SoundClass soundClass, LLVector3 lLVector3, boolean z2, UUID uuid3, int i, Object obj) {
        if (obj != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: fetch");
        }
        sLSoundPlayer.fetch(uuid, purpose, f, (i & 8) != 0 ? null : uuid2, (i & 16) != 0 ? false : z, (i & 32) != 0 ? SoundManager.SoundClass.SOUNDS : soundClass, (i & 64) != 0 ? null : lLVector3, (i & 128) != 0 ? false : z2, (i & 256) != 0 ? null : uuid3);
    }

    private final void fetch(UUID soundID, Purpose purpose, float gain, UUID objectID, boolean loop, SoundManager.SoundClass soundClass, LLVector3 position, boolean staleExempt, UUID cadenceKey) {
        Long failedAt;
        UserManager userManager;
        FetchRequest existing = this.inFlight.get(soundID);
        if (existing != null) {
            if (existing.getPurpose() == Purpose.PRELOAD && purpose != Purpose.PRELOAD) {
                existing.setPurpose(purpose);
                existing.setGain(gain);
                existing.setObjectID(objectID);
                existing.setLoop(loop);
                existing.setSoundClass(soundClass);
                existing.setPosition(position);
                existing.setStaleExempt(staleExempt);
                existing.setCadenceKey(cadenceKey);
                return;
            }
            return;
        }
        if (((purpose == Purpose.ATTACHED || purpose == Purpose.PRELOAD) && (failedAt = this.failedFetches.get(soundID)) != null && System.currentTimeMillis() - failedAt.longValue() < 60000) || (userManager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getAgentUUID())) == null) {
            return;
        }
        FetchRequest request = new FetchRequest(this, soundID, purpose, gain, objectID, loop, soundClass, 0L, position, staleExempt, cadenceKey, 64, null);
        this.inFlight.put(soundID, request);
        request.setSubscription(userManager.getAssetResponseCacher().pool.subscribe(AssetKey.INSTANCE.createAssetKey(null, null, soundID, 1), LoaderExecutor.INSTANCE.getInstance(), request, request));
    }

    private final boolean isNullUUID(UUID uuid) {
        return uuid == null || Intrinsics.areEqual(uuid, NULL_UUID);
    }

    private final SLObjectInfo objectInfo(UUID objectID) {
        SLParcelInfo sLParcelInfo;
        Map<UUID, SLObjectInfo> map;
        SLGridConnection gridConn = getGridConn();
        if (gridConn == null || (sLParcelInfo = gridConn.parcelInfo) == null || (map = sLParcelInfo.allObjectsNearby) == null) {
            return null;
        }
        return map.get(objectID);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final LLVector3 objectPosition(UUID objectID) {
        SLObjectInfo info = objectInfo(objectID);
        if (info == null) {
            return null;
        }
        return objectPosition(info);
    }

    private final LLVector3 objectPosition(SLObjectInfo info) {
        try {
            return info.getAbsolutePosition();
        } catch (Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void revalidateAttachedSounds() {
        try {
            Set<UUID> setAttachedObjectIDs = SoundManager.INSTANCE.attachedObjectIDs();
            if (setAttachedObjectIDs.isEmpty()) {
                return;
            }
            for (UUID obj : setAttachedObjectIDs) {
                LLVector3 pos = objectPosition(obj);
                if (pos == null) {
                    SoundManager.INSTANCE.stopAttached(obj);
                    Debug.Printf("SLSoundPlayer: stopping attached sound obj %s (reason=source-gone)", obj);
                } else if (distanceMeters(pos) == null) {
                    // BUILD 38 (distance rule): agent position not yet known
                    // -- leave the stream's current distance factor alone
                    // instead of forcing null-distance full volume (1.0).
                    continue;
                } else {
                    float falloff = distanceFalloff(pos);
                    if (falloff <= 0.0f) {
                        SoundManager.INSTANCE.stopAttached(obj);
                        Debug.Printf("SLSoundPlayer: stopping attached sound obj %s (reason=out-of-range)", obj);
                    } else {
                        SoundManager.INSTANCE.setAttachedDistanceFactor(obj, falloff);
                    }
                }
            }
        } catch (Throwable e) {
            Debug.Warning(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void processPostponedStarts() {
        LLVector3 srcPos;
        try {
            if (this.postponedStarts.isEmpty()) {
                return;
            }
            long nowMs = System.currentTimeMillis();
            Iterator<Map.Entry<UUID, PostponedStart>> it = this.postponedStarts.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, PostponedStart> next = it.next();
                Intrinsics.checkNotNullExpressionValue(next, "next(...)");
                Map.Entry<UUID, PostponedStart> entry = next;
                UUID key = entry.getKey();
                Intrinsics.checkNotNullExpressionValue(key, "<get-key>(...)");
                UUID objId = key;
                PostponedStart value = entry.getValue();
                Intrinsics.checkNotNullExpressionValue(value, "<get-value>(...)");
                PostponedStart held = value;
                if (!Intrinsics.areEqual(this.attachedIntent.get(objId), held.getSoundID())) {
                    it.remove();
                } else if (Intrinsics.areEqual(SoundManager.INSTANCE.attachedSoundID(objId), held.getSoundID())) {
                    it.remove();
                } else if (nowMs - held.getPostedMs() > POSTPONE_MAX_MS) {
                    it.remove();
                    Debug.Printf("SLSoundPlayer: dropping postponed attached play for %s obj %s (reason=unresolved)", held.getSoundID(), objId);
                } else {
                    SLObjectInfo info = objectInfo(objId);
                    if (info != null && (srcPos = objectPosition(info)) != null) {
                        it.remove();
                        startAttachedPlay(objId, held.getSoundID(), held.getGain(), held.getLoop(), info, srcPos, nowMs);
                    }
                }
            }
        } catch (Throwable e) {
            Debug.Warning(e);
        }
    }

    private final void startAttachedPlay(UUID objId, UUID sndId, float gain, boolean loop, SLObjectInfo info, LLVector3 srcPos, long nowMs) {
        boolean attachmentSide = info.getIsAttachment() || info.isAvatar();
        SoundManager.SoundClass soundClass = sourceClassFor(objId, loop, attachmentSide, nowMs);
        if (!SoundManager.INSTANCE.isClassEnabled(soundClass)) {
            return;
        }
        if (distanceMeters(srcPos) == null) {
            // BUILD 38 (distance rule): the source position is known but the
            // agent position is not yet established -- postpone the start
            // instead of playing at null-distance full volume; the 1 s tick
            // retries with the real falloff once the position is known.
            postponeAttached(objId, sndId, gain, loop);
            return;
        }
        float falloff = distanceFalloff(srcPos);
        if (falloff <= 0.0f) {
            Debug.Printf("SLSoundPlayer: not starting attached sound %s obj %s (reason=out-of-range)", sndId, objId);
            return;
        }
        float startGain = gain * falloff;
        if (SoundManager.INSTANCE.hasCached(sndId)) {
            SoundManager soundManager = SoundManager.INSTANCE;
            Float fDistanceMeters = distanceMeters(srcPos);
            boolean started = soundManager.playAsset(sndId, null, startGain, loop, objId, soundClass, fDistanceMeters != null ? fDistanceMeters.floatValue() : Float.NaN);
            if (started && !attachmentSide) {
                recordAudibleStart(objId, nowMs);
            }
            if (loop) {
                SoundManager.INSTANCE.setAttachedDistanceFactor(objId, falloff);
                return;
            }
            return;
        }
        fetch$default(this, sndId, Purpose.ATTACHED, gain, objId, loop, soundClass, null, false, attachmentSide ? null : objId, 192, null);
    }

    private final void startAttachedTick() {
        if (this.attachedTickTimer != null) {
            return;
        }
        Timer timer = new Timer("SLSoundPlayerAttachedTick", true);
        this.attachedTickTimer = timer;
        timer.scheduleAtFixedRate(new TimerTask() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLSoundPlayer.startAttachedTick.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                /* BUILD 9.96: guard each half so a throw
                 * neither kills the Timer nor skips the
                 * postponed-start pass. */
                try {
                    SLSoundPlayer.this.revalidateAttachedSounds();
                } catch (Throwable t) {
                    com.lumiyaviewer.lumiya.Debug.Log(
                            "SLSoundPlayer tick revalidate threw: " + t);
                }
                try {
                    SLSoundPlayer.this.processPostponedStarts();
                } catch (Throwable t) {
                    com.lumiyaviewer.lumiya.Debug.Log(
                            "SLSoundPlayer tick postponed threw: " + t);
                }
            }
        }, ATTACHED_TICK_MS, ATTACHED_TICK_MS);
    }

    private final void stopAttachedTick() {
        Timer timer = this.attachedTickTimer;
        if (timer != null) {
            timer.cancel();
        }
        this.attachedTickTimer = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Float distanceMeters(LLVector3 position) {
        ImmutableVector agentPos;
        if (position == null || (agentPos = this.avatarControl.getAgentPosition().getImmutablePosition()) == null) {
            return null;
        }
        float dx = position.getX() - agentPos.x;
        float dy = position.getY() - agentPos.y;
        float dz = position.getZ() - agentPos.z;
        return Float.valueOf((float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final float distanceFalloff(LLVector3 position) {
        Float fDistanceMeters = distanceMeters(position);
        if (fDistanceMeters == null) {
            return 1.0f;
        }
        return falloffForDistance9171(
                fDistanceMeters.floatValue());
    }

    @SLMessageHandler
    public final void HandleSoundTrigger(SoundTrigger soundTrigger) {
        UUID cadenceKey;
        Intrinsics.checkNotNullParameter(soundTrigger, "soundTrigger");
        if (SoundManager.INSTANCE.isAnyWorldSoundEnabled()) {
            SoundTrigger.SoundData data = soundTrigger.SoundData_Field;
            UUID soundID = data.SoundID;
            if (isNullUUID(soundID)) {
                return;
            }
            Intrinsics.checkNotNull(soundID);
            long nowMs = System.currentTimeMillis();
            sweepCadence(nowMs);
            UUID triggerObject = data.ObjectID;
            boolean z = true;
            boolean gesture = triggerObject != null && Intrinsics.areEqual(triggerObject, data.OwnerID);
            UUID uuid = null;
            SLObjectInfo triggerInfo = (gesture || triggerObject == null) ? null : objectInfo(triggerObject);
            if (triggerInfo == null || (!triggerInfo.getIsAttachment() && !triggerInfo.isAvatar())) {
                z = false;
            }
            boolean attachmentSide = z;
            if (!gesture && !attachmentSide) {
                uuid = triggerObject;
            }
            UUID cadenceKey2 = uuid;
            SoundManager.SoundClass soundClass = sourceClassFor(cadenceKey2, false, attachmentSide || gesture, nowMs);
            if (SoundManager.INSTANCE.isClassEnabled(soundClass)) {
                if (distanceMeters(data.Position) == null) {
                    // BUILD 38 (distance rule): the source position is known
                    // but the agent position is not yet established -- never
                    // play at null-distance full volume; drop the one-shot.
                    Debug.Printf("SLSoundPlayer: dropping trigger play for %s (reason=no-agent-position)", soundID);
                    return;
                }
                float gain = RangesKt.coerceIn(data.Gain * distanceFalloff(data.Position), 0.0f, 1.0f);
                if (gain <= 0.0f) {
                    if (SoundManager.INSTANCE.hasCached(soundID)) {
                        return;
                    }
                    fetch$default(this, soundID, Purpose.PRELOAD, 0.0f, null, false, null, null, false, null, TypedValues.PositionType.TYPE_PERCENT_HEIGHT, null);
                } else {
                    if (!SoundManager.INSTANCE.hasCached(soundID)) {
                        fetch$default(this, soundID, Purpose.TRIGGER, data.Gain, null, false, soundClass, data.Position, false, cadenceKey2, Vr.VREvent.VrCore.ErrorCode.DAYDREAM_TRACKING_TRANSITIONAL_FAILED, null);
                        return;
                    }
                    SoundManager soundManager = SoundManager.INSTANCE;
                    Float fDistanceMeters = distanceMeters(data.Position);
                    boolean started = soundManager.playAsset(soundID, null, gain, (24 & 8) != 0 ? false : false, (24 & 16) != 0 ? null : null, (24 & 32) != 0 ? SoundManager.SoundClass.SOUNDS : soundClass, (24 & 64) != 0 ? Float.NaN : fDistanceMeters != null ? fDistanceMeters.floatValue() : Float.NaN);
                    if (started) {
                        cadenceKey = cadenceKey2;
                        if (cadenceKey != null) {
                            recordAudibleStart(cadenceKey, nowMs);
                        }
                    } else {
                        cadenceKey = cadenceKey2;
                    }
                }
            }
        }
    }

    @SLMessageHandler
    public final void HandlePreloadSound(PreloadSound preloadSound) {
        Intrinsics.checkNotNullParameter(preloadSound, "preloadSound");
        if (!SoundManager.INSTANCE.isAnyWorldSoundEnabled()) {
            return;
        }
        for (PreloadSound.DataBlock block : preloadSound.DataBlock_Fields) {
            UUID soundID = block.SoundID;
            if (!isNullUUID(soundID)) {
                Intrinsics.checkNotNull(soundID);
                if (!SoundManager.INSTANCE.hasCached(soundID)) {
                    fetch$default(this, soundID, Purpose.PRELOAD, 0.0f, null, false, null, null, false, null, TypedValues.PositionType.TYPE_PERCENT_HEIGHT, null);
                }
            }
        }
    }

    @SLMessageHandler
    public final void HandleAttachedSound(AttachedSound attachedSound) {
        Intrinsics.checkNotNullParameter(attachedSound, "attachedSound");
        AttachedSound.DataBlock data = attachedSound.DataBlock_Field;
        UUID objectID = data.ObjectID;
        if (isNullUUID(objectID)) {
            return;
        }
        Intrinsics.checkNotNull(objectID);
        UUID soundID = data.SoundID;
        if (isNullUUID(soundID)) {
            this.attachedIntent.remove(objectID);
            this.postponedStarts.remove(objectID);
            SoundManager.INSTANCE.stopAttached(objectID);
            return;
        }
        Intrinsics.checkNotNull(soundID);
        this.attachedIntent.put(objectID, soundID);
        boolean loop = (data.Flags & 1) != 0;
        if (loop && Intrinsics.areEqual(SoundManager.INSTANCE.attachedSoundID(objectID), soundID)) {
            SoundManager.INSTANCE.setAttachedGain(objectID, data.Gain);
            return;
        }
        SoundManager.INSTANCE.stopAttached(objectID);
        if (!SoundManager.INSTANCE.isAnyWorldSoundEnabled()) {
            return;
        }
        long nowMs = System.currentTimeMillis();
        sweepCadence(nowMs);
        SLObjectInfo info = objectInfo(objectID);
        LLVector3 srcPos = info != null ? objectPosition(info) : null;
        if (info == null || srcPos == null) {
            postponeAttached(objectID, soundID, data.Gain, loop);
        } else {
            startAttachedPlay(objectID, soundID, data.Gain, loop, info, srcPos, nowMs);
        }
    }

    @SLMessageHandler
    public final void HandleAttachedSoundGainChange(AttachedSoundGainChange gainChange) {
        Intrinsics.checkNotNullParameter(gainChange, "gainChange");
        AttachedSoundGainChange.DataBlock data = gainChange.DataBlock_Field;
        UUID objectID = data.ObjectID;
        if (isNullUUID(objectID)) {
            return;
        }
        SoundManager soundManager = SoundManager.INSTANCE;
        Intrinsics.checkNotNull(objectID);
        soundManager.setAttachedGain(objectID, data.Gain);
    }

    public final void playGestureSound(UUID soundID) {
        Intrinsics.checkNotNullParameter(soundID, "soundID");
        if (isNullUUID(soundID) || !SoundManager.INSTANCE.isWorldSoundEnabled()) {
            return;
        }
        if (SoundManager.INSTANCE.hasCached(soundID)) {
            SoundManager.INSTANCE.playAsset(soundID, null, 1.0f, false, null, SoundManager.SoundClass.SOUNDS, Float.NaN);
        } else {
            fetch$default(this, soundID, Purpose.TRIGGER, 1.0f, null, false, null, this.avatarControl.getAgentPosition().getPosition(), true, null, 312, null);
        }
        long regionHandle = getAgentCircuit().getRegionHandle();
        if (regionHandle != 0) {
            SoundTrigger trigger = new SoundTrigger();
            trigger.SoundData_Field.SoundID = soundID;
            trigger.SoundData_Field.OwnerID = NULL_UUID;
            trigger.SoundData_Field.ObjectID = NULL_UUID;
            trigger.SoundData_Field.ParentID = NULL_UUID;
            trigger.SoundData_Field.Handle = regionHandle;
            trigger.SoundData_Field.Position = this.avatarControl.getAgentPosition().getPosition();
            trigger.SoundData_Field.Gain = 1.0f;
            SendMessage(trigger);
        }
    }

    /* BUILD 9.171: pure distance-falloff seam
     * (the ambient/normal sound rule: full within
     * 1 m, mild nearby, inaudible far away). */
    public static float falloffForDistance9171(
            float distance) {
        if (distance <= 1.0f) {
            return 1.0f;
        }
        float factor = 1.0f / (((distance - 1.0f)
                * 1.0f) + 1.0f);
        if (factor < 0.01f) {
            return 0.0f;
        }
        return factor;
    }

    /* BUILD 9.171: typing sound (Firestorm
     * UISndTyping, spatial at the typist, avatar/
     * gesture sound class, distance falloff).
     * Fail-open; respects master/class toggles and
     * the typing_sound setting. */
    public final void playTypingSound9171(
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 position) {
        try {
            if (position == null
                    || !com.lumiyaviewer.lumiya
                            .GlobalOptions.INSTANCE
                            .getInstance()
                            .typingSoundEnabled
                    || !SoundManager.INSTANCE
                            .isClassEnabled(
                                    SoundManager
                                            .SoundClass
                                            .SOUNDS)) {
                return;
            }
            if (distanceMeters(position) == null) {
                return;
            }
            float gain = RangesKt.coerceIn(
                    distanceFalloff(position),
                    0.0f, 1.0f);
            if (gain <= 0.0f) {
                if (!SoundManager.INSTANCE.hasCached(
                        com.lumiyaviewer.lumiya.slproto
                                .chat.Typing9171
                                .TYPING_SOUND_UUID)) {
                    fetch$default(this,
                            com.lumiyaviewer.lumiya
                                    .slproto.chat
                                    .Typing9171
                                    .TYPING_SOUND_UUID,
                            Purpose.PRELOAD, 0.0f, null,
                            false, null, null, false,
                            null, 312, null);
                }
                return;
            }
            com.lumiyaviewer.lumiya.slproto.chat
                    .Typing9171.soundPlayed9171++;
            if (SoundManager.INSTANCE.hasCached(
                    com.lumiyaviewer.lumiya.slproto
                            .chat.Typing9171
                            .TYPING_SOUND_UUID)) {
                Float dist = distanceMeters(position);
                SoundManager.INSTANCE.playAsset(
                        com.lumiyaviewer.lumiya.slproto
                                .chat.Typing9171
                                .TYPING_SOUND_UUID,
                        null, gain, false, null,
                        SoundManager.SoundClass.SOUNDS,
                        dist != null
                                ? dist.floatValue()
                                : Float.NaN);
            } else {
                fetch$default(this,
                        com.lumiyaviewer.lumiya.slproto
                                .chat.Typing9171
                                .TYPING_SOUND_UUID,
                        Purpose.TRIGGER, 1.0f, null,
                        false,
                        SoundManager.SoundClass.SOUNDS,
                        position, false, null, 312,
                        null);
            }
        } catch (Throwable ignored) {
        }
    }

    public final void playIMSessionSound() {
        if (SoundManager.INSTANCE.isClassEnabled(SoundManager.SoundClass.INTERFACE)) {
            if (SoundManager.INSTANCE.hasCached(IM_SESSION_SOUND_ID)) {
                SoundManager.INSTANCE.playAsset(IM_SESSION_SOUND_ID, null, 1.0f, false, null, SoundManager.SoundClass.INTERFACE, Float.NaN);
            } else {
                fetch$default(this, IM_SESSION_SOUND_ID, Purpose.TRIGGER, 1.0f, null, false, SoundManager.SoundClass.INTERFACE, null, true, null, 344, null);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        super.HandleCircuitReady();
        EventBus.INSTANCE.getInstance().subscribe(this);
        startAttachedTick();
    }

    @EventHandler
    public final void onGlobalOptionsChanged(GlobalOptions.GlobalOptionsChangedEvent event) {
        Intrinsics.checkNotNullParameter(event, "event");
        if (!SoundManager.INSTANCE.isMasterSoundEnabled()) {
            SoundManager.INSTANCE.stopAll();
            return;
        }
        if (!SoundManager.INSTANCE.isClassEnabled(SoundManager.SoundClass.AMBIENT)) {
            SoundManager.INSTANCE.stopClass(SoundManager.SoundClass.AMBIENT);
        }
        if (!SoundManager.INSTANCE.isClassEnabled(SoundManager.SoundClass.SOUNDS)) {
            SoundManager.INSTANCE.stopClass(SoundManager.SoundClass.SOUNDS);
        }
        SoundManager.INSTANCE.refreshAttachedVolumes();
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        stopAttachedTick();
        this.inFlight.clear();
        this.sourceCadence.clear();
        this.attachedIntent.clear();
        this.postponedStarts.clear();
        SoundManager.INSTANCE.stopAll();
    }

    static {
        UUID uuidFromString = UUID.fromString("67cc2844-00f3-2b3c-b991-6418d01e1bb7");
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        IM_SESSION_SOUND_ID = uuidFromString;
    }
}
