package com.lumiyaviewer.lumiya.media;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import androidx.core.app.NotificationCompat;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: SoundManager.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000v\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\"\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u001d\bÆ\u0002\u0018\u00002\u00020\u0001:\u0003BCDB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u000b0\u001bJ\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u001d\u001a\u00020\u000bJ\u0016\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\u000b2\u0006\u0010!\u001a\u00020\"J\u001c\u0010#\u001a\u0004\u0018\u00010$2\u0006\u0010 \u001a\u00020\u000b2\b\u0010!\u001a\u0004\u0018\u00010\"H\u0002J\u000e\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020(J\u000e\u0010)\u001a\u00020\u00102\u0006\u0010 \u001a\u00020\u000bJ\u0006\u0010*\u001a\u00020\u0010J\u000e\u0010+\u001a\u00020\u00102\u0006\u0010\u001d\u001a\u00020\u000bJ\u000e\u0010,\u001a\u00020\u00102\u0006\u0010'\u001a\u00020(J\u0006\u0010-\u001a\u00020\u0010J\u0006\u0010.\u001a\u00020\u0010J\u0006\u0010/\u001a\u00020&J\u0018\u00100\u001a\u00020\u001f2\u0006\u00101\u001a\u00020\u00042\u0006\u00102\u001a\u00020\u0004H\u0002JJ\u00103\u001a\u00020\u00102\u0006\u0010 \u001a\u00020\u000b2\b\u0010!\u001a\u0004\u0018\u00010\"2\u0006\u00104\u001a\u00020&2\b\b\u0002\u00105\u001a\u00020\u00102\n\b\u0002\u00106\u001a\u0004\u0018\u00010\u000b2\b\b\u0002\u0010'\u001a\u00020(2\b\b\u0002\u00107\u001a\u00020&J\n\u00108\u001a\u0004\u0018\u00010\u0019H\u0002J\u0006\u00109\u001a\u00020\u0004J\u0016\u0010:\u001a\u00020\u001f2\u0006\u0010\u001d\u001a\u00020\u000b2\u0006\u0010;\u001a\u00020&J\u0016\u0010<\u001a\u00020\u001f2\u0006\u0010\u001d\u001a\u00020\u000b2\u0006\u00104\u001a\u00020&J\u0018\u0010=\u001a\u00020\u00042\u0006\u00101\u001a\u00020\u00042\u0006\u0010>\u001a\u00020\u0015H\u0002J\u0006\u0010?\u001a\u00020\u001fJ\u000e\u0010@\u001a\u00020\u001f2\u0006\u0010\u001d\u001a\u00020\u000bJ\u000e\u0010A\u001a\u00020\u00042\u0006\u0010'\u001a\u00020(R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\nX\u0082\u0004¢\u0006\u0002\n\u0000RN\u0010\r\u001aB\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u000b0\u000b\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00100\u0010 \u000f* \u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u000b0\u000b\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00100\u0010\u0018\u00010\u000e0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00040\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0013\u001a\u0014\u0012\u0004\u0012\u00020\u0004\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00150\u00140\nX\u0082\u0004¢\u0006\u0002\n\u0000RN\u0010\u0016\u001aB\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00040\u0004\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00100\u0010 \u000f* \u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00040\u0004\u0012\f\u0012\n \u000f*\u0004\u0018\u00010\u00100\u0010\u0018\u00010\u000e0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006E"}, d2 = {"Lcom/lumiyaviewer/lumiya/media/SoundManager;", "", "()V", "MAX_STREAMS", "", "SOUND_CACHE_DIR", "", "STALE_PLAY_MS", "", "attachedStreams", "Ljava/util/concurrent/ConcurrentHashMap;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/media/SoundManager$AttachedState;", "failedAssets", "Ljava/util/concurrent/ConcurrentHashMap$KeySetView;", "kotlin.jvm.PlatformType", "", "loadedSounds", "lock", "pendingPlays", "", "Lcom/lumiyaviewer/lumiya/media/SoundManager$PendingPlay;", "readySounds", "soundIdToAsset", "soundPool", "Landroid/media/SoundPool;", "attachedObjectIDs", "", "attachedSoundID", "objectID", "cacheAsset", "", "soundID", "data", "", "cacheFile", "Ljava/io/File;", "channelVolume", "", "soundClass", "Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "hasCached", "isAnyWorldSoundEnabled", "isAttachedPlaying", "isClassEnabled", "isMasterSoundEnabled", "isWorldSoundEnabled", "masterVolume", "onLoadComplete", "soundId", NotificationCompat.CATEGORY_STATUS, "playAsset", "gain", "loop", "attachedObjectID", "distMeters", "pool", "refreshAttachedVolumes", "setAttachedDistanceFactor", "factor", "setAttachedGain", "startStream", "play", "stopAll", "stopAttached", "stopClass", "AttachedState", "PendingPlay", "SoundClass", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SoundManager {
    private static final int MAX_STREAMS = 16;
    private static final String SOUND_CACHE_DIR = "world_sounds";
    private static final long STALE_PLAY_MS = 4000;
    private static volatile SoundPool soundPool;
    public static final SoundManager INSTANCE = new SoundManager();
    private static final Object lock = new Object();
    private static final ConcurrentHashMap<UUID, Integer> loadedSounds = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap.KeySetView<Integer, Boolean> readySounds = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<Integer, UUID> soundIdToAsset = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, List<PendingPlay>> pendingPlays = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap.KeySetView<UUID, Boolean> failedAssets = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<UUID, AttachedState> attachedStreams = new ConcurrentHashMap<>();

    /* BUILD 9.80: bounded SoundPool retention. Before,
     * every distinct sound ever loaded stayed decoded in
     * the native SoundPool for the process lifetime (no
     * unload/cap anywhere; stopAll cleared only attached
     * streams + pending plays) -- monotonic native-memory
     * growth in a sound-rich crowd. Now an access-order
     * LRU capped at MAX_LOADED_SOUNDS unloads the eldest
     * eligible sound. Eligible means: load finished
     * (ready), not attached, not a playing unattached
     * loop, no pending plays, and not played within
     * EVICT_GRACE_MS (SoundPool has no stream-completion
     * callback, so recency is the playing proxy for
     * one-shots; attached/ambient loops are tracked
     * exactly and never evicted). A burst of >cap distinct
     * sounds inside the grace window may exceed the cap
     * until the next load/play eviction pass. Evicted
     * sounds simply reload from the on-disk cache on
     * next play. */
    public static final int MAX_LOADED_SOUNDS = 64;
    public static final int MAX_FAILED_ASSETS = 128;
    public static final int MAX_PENDING_PER_SOUND = 4;
    private static final long EVICT_GRACE_MS = 10000L;
    /* Access-order LRU: asset -> last play/load ms.
     * Guarded by lock. */
    private static final LinkedHashMap<UUID, Long> soundLru =
        new LinkedHashMap<>(128, 0.75f, true);
    /* Unattached looping sounds currently playing (pinned
     * until stopAll/stopClass can no longer reach them --
     * they have no attached object to stop by, exactly as
     * before; pinning only prevents unloading under them). */
    private static final ConcurrentHashMap.KeySetView<UUID, Boolean>
        playingLoops = ConcurrentHashMap.newKeySet();
    private static final ArrayDeque<UUID> failedOrder =
        new ArrayDeque<>();

    /** BUILD 9.80 seam: eldest-first eviction victims to
     * bring the LRU to cap, skipping pinned assets and
     * assets used within the grace window. Pure. */
    public static List<UUID> soundEvictionVictims(
            LinkedHashMap<UUID, Long> lru, Set<UUID> pinned,
            int cap, long nowMs) {
        ArrayList<UUID> victims = new ArrayList<>();
        int excess = lru.size() - cap;
        if (excess <= 0) {
            return victims;
        }
        for (Map.Entry<UUID, Long> e : lru.entrySet()) {
            if (victims.size() >= excess) {
                break;
            }
            if (pinned != null && pinned.contains(e.getKey())) {
                continue;
            }
            if (nowMs - e.getValue().longValue()
                    < EVICT_GRACE_MS) {
                continue;
            }
            victims.add(e.getKey());
        }
        return victims;
    }

    /** BUILD 9.80 seam: pending-play admission for one
     * sound. -1 = append, -2 = drop the incoming play,
     * >=0 = evict that queued index then append (an
     * incoming attached/ambient play displaces the oldest
     * queued one-shot rather than being lost). */
    public static int pendingAdmission(int pendingSize,
            boolean incomingAttached,
            int firstNonAttachedIndex) {
        if (pendingSize < MAX_PENDING_PER_SOUND) {
            return -1;
        }
        if (incomingAttached && firstNonAttachedIndex >= 0) {
            return firstNonAttachedIndex;
        }
        return -2;
    }

    /** BUILD 9.80: record a failed asset, forgetting the
     * eldest failures beyond MAX_FAILED_ASSETS so the set
     * cannot grow per distinct bad asset all session
     * (a forgotten failure may be retried later). */
    public static void addFailedAsset(UUID assetID) {
        synchronized (lock) {
            if (!failedAssets.add(assetID)) {
                return;
            }
            failedOrder.addLast(assetID);
            while (failedOrder.size() > MAX_FAILED_ASSETS) {
                failedAssets.remove(failedOrder.pollFirst());
            }
        }
    }

    private static void touchSound(UUID assetID) {
        synchronized (lock) {
            soundLru.put(assetID,
                Long.valueOf(System.currentTimeMillis()));
        }
    }

    /* BUILD 9.80: unload eldest eligible sounds beyond
     * the cap. Pinned = attached, playing unattached
     * loop, still loading (not ready), or pending plays. */
    private static void evictExcessSounds() {
        SoundPool pool = soundPool;
        if (pool == null) {
            return;
        }
        synchronized (lock) {
            if (loadedSounds.size() <= MAX_LOADED_SOUNDS) {
                return;
            }
            HashSet<UUID> pinned = new HashSet<>();
            for (AttachedState state : attachedStreams.values()) {
                pinned.add(state.getSoundID());
            }
            pinned.addAll(playingLoops);
            for (Map.Entry<UUID, Integer> e
                    : loadedSounds.entrySet()) {
                Integer sid = e.getValue();
                if (!readySounds.contains(sid)
                        || pendingPlays.containsKey(sid)) {
                    pinned.add(e.getKey());
                }
            }
            // LRU entries for assets no longer loaded are
            // dropped so the LRU itself stays bounded.
            soundLru.keySet().retainAll(loadedSounds.keySet());
            for (UUID victim : soundEvictionVictims(soundLru,
                    pinned, MAX_LOADED_SOUNDS,
                    System.currentTimeMillis())) {
                Integer sid = loadedSounds.remove(victim);
                soundLru.remove(victim);
                if (sid == null) {
                    continue;
                }
                readySounds.remove(sid);
                soundIdToAsset.remove(sid, victim);
                pendingPlays.remove(sid);
                try {
                    pool.unload(sid.intValue());
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: compiled from: SoundManager.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "", "(Ljava/lang/String;I)V", "SOUNDS", "AMBIENT", "INTERFACE", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum SoundClass {
        SOUNDS,
        AMBIENT,
        INTERFACE;

        private static final /* synthetic */ SoundClass[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<SoundClass> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: SoundManager.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[SoundClass.values().length];
            try {
                iArr[SoundClass.SOUNDS.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[SoundClass.AMBIENT.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[SoundClass.INTERFACE.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private SoundManager() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SoundManager.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0010\b\u0002\u0018\u00002\u00020\u0001BM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\b\b\u0002\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\b\u0012\b\b\u0002\u0010\f\u001a\u00020\r\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u0003¢\u0006\u0002\u0010\u000fR\u0013\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u000e\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0013R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u000b\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0011R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0013¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/media/SoundManager$PendingPlay;", "", "volume", "", "rawGain", "loop", "", "attachedObjectID", "Ljava/util/UUID;", "soundClass", "Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "soundID", "queuedAtMs", "", "distMeters", "(FFZLjava/util/UUID;Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;Ljava/util/UUID;JF)V", "getAttachedObjectID", "()Ljava/util/UUID;", "getDistMeters", "()F", "getLoop", "()Z", "getQueuedAtMs", "()J", "getRawGain", "getSoundClass", "()Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "getSoundID", "getVolume", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class PendingPlay {
        private final UUID attachedObjectID;
        private final float distMeters;
        private final boolean loop;
        private final long queuedAtMs;
        private final float rawGain;
        private final SoundClass soundClass;
        private final UUID soundID;
        private final float volume;

        public PendingPlay(float volume, float rawGain, boolean loop, UUID attachedObjectID, SoundClass soundClass, UUID soundID, long queuedAtMs, float distMeters) {
            Intrinsics.checkNotNullParameter(soundClass, "soundClass");
            Intrinsics.checkNotNullParameter(soundID, "soundID");
            this.volume = volume;
            this.rawGain = rawGain;
            this.loop = loop;
            this.attachedObjectID = attachedObjectID;
            this.soundClass = soundClass;
            this.soundID = soundID;
            this.queuedAtMs = queuedAtMs;
            this.distMeters = distMeters;
        }

        public /* synthetic */ PendingPlay(float f, float f2, boolean z, UUID uuid, SoundClass soundClass, UUID uuid2, long j, float f3, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(f, f2, z, uuid, (i & 16) != 0 ? SoundClass.SOUNDS : soundClass, uuid2, (i & 64) != 0 ? System.currentTimeMillis() : j, (i & 128) != 0 ? Float.NaN : f3);
        }

        public final float getVolume() {
            return this.volume;
        }

        public final float getRawGain() {
            return this.rawGain;
        }

        public final boolean getLoop() {
            return this.loop;
        }

        public final UUID getAttachedObjectID() {
            return this.attachedObjectID;
        }

        public final SoundClass getSoundClass() {
            return this.soundClass;
        }

        public final UUID getSoundID() {
            return this.soundID;
        }

        public final long getQueuedAtMs() {
            return this.queuedAtMs;
        }

        public final float getDistMeters() {
            return this.distMeters;
        }
    }

    /* JADX INFO: compiled from: SoundManager.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0017\b\u0002\u0018\u00002\u00020\u0001B9\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0005¢\u0006\u0002\u0010\fR\u001a\u0010\u000b\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u000e\"\u0004\b\u0012\u0010\u0010R\u001a\u0010\u0006\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u000e\"\u0004\b\u0014\u0010\u0010R\u001a\u0010\u0007\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u001a\u0010\u0002\u001a\u00020\u0003X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u001e\"\u0004\b\u001f\u0010 ¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/media/SoundManager$AttachedState;", "", "streamId", "", "gain", "", "rawGain", "soundClass", "Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "soundID", "Ljava/util/UUID;", "distanceFactor", "(IFFLcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;Ljava/util/UUID;F)V", "getDistanceFactor", "()F", "setDistanceFactor", "(F)V", "getGain", "setGain", "getRawGain", "setRawGain", "getSoundClass", "()Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;", "setSoundClass", "(Lcom/lumiyaviewer/lumiya/media/SoundManager$SoundClass;)V", "getSoundID", "()Ljava/util/UUID;", "setSoundID", "(Ljava/util/UUID;)V", "getStreamId", "()I", "setStreamId", "(I)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AttachedState {
        private volatile float distanceFactor;
        private volatile float gain;
        private volatile float rawGain;
        private volatile SoundClass soundClass;
        private volatile UUID soundID;
        private volatile int streamId;

        public AttachedState(int streamId, float gain, float rawGain, SoundClass soundClass, UUID soundID, float distanceFactor) {
            Intrinsics.checkNotNullParameter(soundClass, "soundClass");
            Intrinsics.checkNotNullParameter(soundID, "soundID");
            this.streamId = streamId;
            this.gain = gain;
            this.rawGain = rawGain;
            this.soundClass = soundClass;
            this.soundID = soundID;
            this.distanceFactor = distanceFactor;
        }

        /* JADX WARN: Illegal instructions before constructor call */
        public /* synthetic */ AttachedState(int i, float f, float f2, SoundClass soundClass, UUID uuid, float f3, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(i, f, f2, (i2 & 8) == 0 ? soundClass : SoundClass.SOUNDS, uuid, (i2 & 32) == 0 ? f3 : 1.0f);
        }

        public final int getStreamId() {
            return this.streamId;
        }

        public final void setStreamId(int i) {
            this.streamId = i;
        }

        public final float getGain() {
            return this.gain;
        }

        public final void setGain(float f) {
            this.gain = f;
        }

        public final float getRawGain() {
            return this.rawGain;
        }

        public final void setRawGain(float f) {
            this.rawGain = f;
        }

        public final SoundClass getSoundClass() {
            return this.soundClass;
        }

        public final void setSoundClass(SoundClass soundClass) {
            Intrinsics.checkNotNullParameter(soundClass, "<set-?>");
            this.soundClass = soundClass;
        }

        public final UUID getSoundID() {
            return this.soundID;
        }

        public final void setSoundID(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "<set-?>");
            this.soundID = uuid;
        }

        public final float getDistanceFactor() {
            return this.distanceFactor;
        }

        public final void setDistanceFactor(float f) {
            this.distanceFactor = f;
        }
    }

    public final boolean isMasterSoundEnabled() {
        try {
            return GlobalOptions.INSTANCE.getInstance().masterSoundEnabled;
        } catch (Throwable th) {
            return true;
        }
    }

    public final boolean isClassEnabled(SoundClass soundClass) {
        boolean z;
        Intrinsics.checkNotNullParameter(soundClass, "soundClass");
        try {
            GlobalOptions options = GlobalOptions.INSTANCE.getInstance();
            if (!options.masterSoundEnabled) {
                return false;
            }
            switch (WhenMappings.$EnumSwitchMapping$0[soundClass.ordinal()]) {
                case 1:
                    z = options.worldSoundEnabled;
                    break;
                case 2:
                    z = options.ambientSoundEnabled;
                    break;
                case 3:
                    z = options.interfaceSoundEnabled;
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            return z;
        } catch (Throwable th) {
            return true;
        }
    }

    public final boolean isAnyWorldSoundEnabled() {
        return isClassEnabled(SoundClass.SOUNDS) || isClassEnabled(SoundClass.AMBIENT);
    }

    public final boolean isWorldSoundEnabled() {
        return isClassEnabled(SoundClass.SOUNDS);
    }

    public final float channelVolume(SoundClass soundClass) {
        float channel;
        Intrinsics.checkNotNullParameter(soundClass, "soundClass");
        try {
            GlobalOptions options = GlobalOptions.INSTANCE.getInstance();
            switch (WhenMappings.$EnumSwitchMapping$0[soundClass.ordinal()]) {
                case 1:
                    channel = options.worldSoundVolume;
                    break;
                case 2:
                    channel = options.ambientSoundVolume;
                    break;
                case 3:
                    channel = 1.0f;
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            return RangesKt.coerceIn(options.masterSoundVolume * channel, 0.0f, 1.0f);
        } catch (Throwable th) {
            return 1.0f;
        }
    }

    public final float masterVolume() {
        return channelVolume(SoundClass.SOUNDS);
    }

    private final SoundPool pool() {
        SoundPool soundPool2;
        SoundPool created;
        SoundPool soundPool3 = soundPool;
        if (soundPool3 != null) {
            return soundPool3;
        }
        synchronized (lock) {
            soundPool2 = soundPool;
            if (soundPool2 == null) {
                try {
                    AudioAttributes attributes = new AudioAttributes.Builder().setUsage(1).setContentType(0).build();
                    created = new SoundPool.Builder().setMaxStreams(16).setAudioAttributes(attributes).build();
                    created.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() { // from class: com.lumiyaviewer.lumiya.media.SoundManager$$ExternalSyntheticLambda0
                        @Override // android.media.SoundPool.OnLoadCompleteListener
                        public final void onLoadComplete(SoundPool soundPool4, int i, int i2) {
                            SoundManager.pool$lambda$1$lambda$0(soundPool4, i, i2);
                        }
                    });
                } catch (Throwable e) {
                    Debug.Printf("SoundManager: failed to create SoundPool: %s", e.getMessage());
                    created = null;
                }
                soundPool2 = created;
                soundPool = soundPool2;
            }
            Unit unit = Unit.INSTANCE;
        }
        return soundPool2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pool$lambda$1$lambda$0(SoundPool soundPool2, int soundId, int status) {
        INSTANCE.onLoadComplete(soundId, status);
    }

    private final void onLoadComplete(int soundId, int status) {
        UUID assetID = soundIdToAsset.get(Integer.valueOf(soundId));
        List<PendingPlay> listRemove = pendingPlays.remove(Integer.valueOf(soundId));
        if (status != 0) {
            if (assetID != null) {
                // BUILD 9.80: capped failed set; drop every
                // registry entry for the failed sound (the
                // soundIdToAsset entry used to leak).
                addFailedAsset(assetID);
                loadedSounds.remove(assetID, Integer.valueOf(soundId));
                soundIdToAsset.remove(Integer.valueOf(soundId), assetID);
                readySounds.remove(Integer.valueOf(soundId));
                synchronized (lock) {
                    soundLru.remove(assetID);
                }
                return;
            }
            return;
        }
        readySounds.add(Integer.valueOf(soundId));
        if (assetID != null) {
            touchSound(assetID);
        }
        if (listRemove != null) {
            long now = System.currentTimeMillis();
            for (PendingPlay play : listRemove) {
                if (now - play.getQueuedAtMs() > STALE_PLAY_MS) {
                    Debug.Printf("SoundManager: dropping stale queued play for %s (reason=stale, age %d ms)", play.getSoundID(), Long.valueOf(now - play.getQueuedAtMs()));
                } else {
                    startStream(soundId, play);
                }
            }
        }
        // BUILD 9.80: a newly-ready sound may make older
        // sounds evictable beyond the cap.
        evictExcessSounds();
    }

    private final int startStream(int soundId, PendingPlay play) {
        SoundPool pool;
        if (!isClassEnabled(play.getSoundClass()) || (pool = pool()) == null) {
            return 0;
        }
        try {
            // BUILD 9.23: recompute the channel volume at start
            // time from the raw gain, not the volume frozen
            // when the play was queued -- a slider move while
            // the asset was loading/fetching now applies to
            // the sound that actually starts.
            float volume = RangesKt.coerceIn(
                    play.getRawGain() * channelVolume(play.getSoundClass()),
                    0.0f, 1.0f);
            int streamId = pool.play(soundId, volume, volume, 1, play.getLoop() ? -1 : 0, 1.0f);
            if (streamId != 0) {
                // BUILD 9.80: recency for LRU eviction; an
                // unattached loop is pinned while playing.
                touchSound(play.getSoundID());
                if (play.getLoop()
                        && play.getAttachedObjectID() == null) {
                    playingLoops.add(play.getSoundID());
                }
            }
            if (streamId != 0 && play.getAttachedObjectID() != null) {
                // BUILD 9.23: one attached stream per object --
                // stop any previous stream before replacing it,
                // or a duplicate start orphans a loop at its
                // old volume that no slider/refresh/stop can
                // ever reach again.
                AttachedState previous = attachedStreams.put(play.getAttachedObjectID(), new AttachedState(streamId, volume, play.getRawGain(), play.getSoundClass(), play.getSoundID(), 0.0f, 32, null));
                if (previous != null && previous.getStreamId() != streamId) {
                    try {
                        pool.stop(previous.getStreamId());
                    } catch (Throwable th2) {
                    }
                }
            }
            return streamId;
        } catch (Throwable th) {
            return 0;
        }
    }

    private final File cacheFile(UUID soundID, byte[] data) {
        String str = ".wav";
        try {
            Context context = LumiyaApp.INSTANCE.getContext();
            if (context == null) {
                return null;
            }
            File dir = new File(context.getCacheDir(), SOUND_CACHE_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File existingOgg = new File(dir, soundID.toString() + ".ogg");
            if (existingOgg.exists()) {
                return existingOgg;
            }
            File existingWav = new File(dir, soundID.toString() + ".wav");
            if (existingWav.exists()) {
                return existingWav;
            }
            if (data == null) {
                return null;
            }
            boolean z = false;
            if (data.length >= 4 && data[0] == 82 && data[1] == 73 && data[2] == 70 && data[3] == 70) {
                z = true;
            }
            boolean isWav = z;
            StringBuilder sbAppend = new StringBuilder().append(soundID.toString());
            if (!isWav) {
                str = ".ogg";
            }
            File file = new File(dir, sbAppend.append(str).toString());
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                FileOutputStream out = fileOutputStream;
                out.write(data);
                Unit unit = Unit.INSTANCE;
                CloseableKt.closeFinally(fileOutputStream, null);
                return file;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(fileOutputStream, th);
                    throw th2;
                }
            }
        } catch (Throwable th3) {
            return null;
        }
    }

    public final boolean hasCached(UUID soundID) {
        Intrinsics.checkNotNullParameter(soundID, "soundID");
        return cacheFile(soundID, null) != null;
    }

    public final void cacheAsset(UUID soundID, byte[] data) {
        Intrinsics.checkNotNullParameter(soundID, "soundID");
        Intrinsics.checkNotNullParameter(data, "data");
        cacheFile(soundID, data);
    }

    /* BUILD 9.80: queue a pending play under the
     * per-sound cap (see pendingAdmission). Caller holds
     * lock. Returns false when the play was dropped. */
    private static boolean queuePending(int soundId,
            PendingPlay play) {
        List<PendingPlay> list = pendingPlays.computeIfAbsent(
            Integer.valueOf(soundId),
            k -> new ArrayList<>());
        int firstNonAttached = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAttachedObjectID() == null) {
                firstNonAttached = i;
                break;
            }
        }
        int admission = pendingAdmission(list.size(),
            play.getAttachedObjectID() != null,
            firstNonAttached);
        if (admission == -2) {
            return false;
        }
        if (admission >= 0) {
            list.remove(admission);
        }
        list.add(play);
        return true;
    }

    public final boolean playAsset(UUID soundID, byte[] data, float gain, boolean loop, UUID attachedObjectID, SoundClass soundClass, float distMeters) {
        Intrinsics.checkNotNullParameter(soundID, "soundID");
        Intrinsics.checkNotNullParameter(soundClass, "soundClass");
        if (!isClassEnabled(soundClass) || failedAssets.contains(soundID)) {
            return false;
        }
        File file = cacheFile(soundID, data);
        SoundPool pool = pool();
        if (file == null || pool == null) {
            return false;
        }
        float volume = RangesKt.coerceIn(channelVolume(soundClass) * gain, 0.0f, 1.0f);
        PendingPlay play = new PendingPlay(volume, gain, loop, attachedObjectID, soundClass, soundID, 0L, distMeters, 64, null);
        Integer loadedId = loadedSounds.get(soundID);
        if (loadedId != null && readySounds.contains(loadedId)) {
            return startStream(loadedId.intValue(), play) != 0;
        }
        synchronized (lock) {
            Integer existing = loadedSounds.get(soundID);
            if (existing == null) {
                try {
                    int soundId = pool.load(file.getAbsolutePath(), 1);
                    if (soundId == 0) {
                        return false;
                    }
                    loadedSounds.put(soundID, Integer.valueOf(soundId));
                    soundIdToAsset.put(Integer.valueOf(soundId), soundID);
                    soundLru.put(soundID, Long.valueOf(
                        System.currentTimeMillis()));
                    boolean queued = queuePending(soundId, play);
                    // BUILD 9.80: bound total decoded sounds.
                    evictExcessSounds();
                    return queued;
                } catch (Throwable th) {
                    return false;
                }
            }
            if (readySounds.contains(existing)) {
                return INSTANCE.startStream(existing.intValue(), play) != 0;
            }
            return queuePending(existing.intValue(), play);
        }
    }

    public final void setAttachedGain(UUID objectID, float gain) {
        Intrinsics.checkNotNullParameter(objectID, "objectID");
        AttachedState state = attachedStreams.get(objectID);
        if (state == null) {
            return;
        }
        float volume = RangesKt.coerceIn(state.getDistanceFactor() * gain * channelVolume(state.getSoundClass()), 0.0f, 1.0f);
        state.setRawGain(gain);
        state.setGain(volume);
        SoundPool pool = soundPool;
        if (pool == null) {
            return;
        }
        try {
            pool.setVolume(state.getStreamId(), volume, volume);
        } catch (Throwable th) {
        }
    }

    public final void setAttachedDistanceFactor(UUID objectID, float factor) {
        Intrinsics.checkNotNullParameter(objectID, "objectID");
        AttachedState state = attachedStreams.get(objectID);
        if (state == null) {
            return;
        }
        state.setDistanceFactor(factor);
        float volume = RangesKt.coerceIn(state.getRawGain() * factor * channelVolume(state.getSoundClass()), 0.0f, 1.0f);
        state.setGain(volume);
        SoundPool pool = soundPool;
        if (pool == null) {
            return;
        }
        try {
            pool.setVolume(state.getStreamId(), volume, volume);
        } catch (Throwable th) {
        }
    }

    public final Set<UUID> attachedObjectIDs() {
        return new HashSet(attachedStreams.keySet());
    }

    public final UUID attachedSoundID(UUID objectID) {
        Intrinsics.checkNotNullParameter(objectID, "objectID");
        AttachedState attachedState = attachedStreams.get(objectID);
        if (attachedState != null) {
            return attachedState.getSoundID();
        }
        return null;
    }

    public final int refreshAttachedVolumes() {
        SoundPool pool = soundPool;
        if (pool == null) {
            return 0;
        }
        int count = 0;
        for (AttachedState state : attachedStreams.values()) {
            float volume = RangesKt.coerceIn(state.getRawGain() * state.getDistanceFactor() * channelVolume(state.getSoundClass()), 0.0f, 1.0f);
            state.setGain(volume);
            pool.setVolume(state.getStreamId(), volume, volume);
            count++;
        }
        return count;
    }

    public final int stopClass(SoundClass soundClass) {
        Intrinsics.checkNotNullParameter(soundClass, "soundClass");
        SoundPool pool = soundPool;
        int count = 0;
        Iterator<Map.Entry<UUID, AttachedState>> it = attachedStreams.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, AttachedState> next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            Map.Entry<UUID, AttachedState> entry = next;
            if (entry.getValue().getSoundClass() == soundClass) {
                it.remove();
                count++;
                if (pool != null) {
                    pool.stop(entry.getValue().getStreamId());
                }
            }
        }
        return count;
    }

    public final void stopAttached(final UUID objectID) {
        SoundPool pool;
        Intrinsics.checkNotNullParameter(objectID, "objectID");
        synchronized (lock) {
            for (List<PendingPlay> list : pendingPlays.values()) {
                Intrinsics.checkNotNull(list);
                CollectionsKt.removeAll((List) list, (Function1) new Function1<PendingPlay, Boolean>() { // from class: com.lumiyaviewer.lumiya.media.SoundManager$stopAttached$1$1
                    @Override // kotlin.jvm.functions.Function1
                    public final Boolean invoke(SoundManager.PendingPlay it) {
                        Intrinsics.checkNotNullParameter(it, "it");
                        return Boolean.valueOf(Intrinsics.areEqual(it.getAttachedObjectID(), objectID));
                    }
                });
            }
            Unit unit = Unit.INSTANCE;
        }
        AttachedState state = attachedStreams.remove(objectID);
        if (state == null || (pool = soundPool) == null) {
            return;
        }
        try {
            pool.stop(state.getStreamId());
        } catch (Throwable th) {
        }
    }

    public final boolean isAttachedPlaying(UUID objectID) {
        Intrinsics.checkNotNullParameter(objectID, "objectID");
        return attachedStreams.containsKey(objectID);
    }

    public final void stopAll() {
        SoundPool pool = soundPool;
        if (pool != null) {
            for (AttachedState state : attachedStreams.values()) {
                pool.stop(state.getStreamId());
            }
        }
        attachedStreams.clear();
        pendingPlays.clear();
    }
}
