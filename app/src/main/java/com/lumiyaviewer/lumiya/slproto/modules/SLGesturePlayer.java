package com.lumiyaviewer.lumiya.slproto.modules;

import kotlin.collections.KtCollectionsDefaults;


import kotlin.text.KtTextDefaults;

import android.content.SharedPreferences;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.dao.CachedAsset;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.orm.InventoryQuery;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.res.executors.LoaderExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.assets.SLGesture;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLGesturePlayer.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000Ä\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\u0010!\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 [2\u00020\u0001:\u0004YZ[\\B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010/\u001a\u000200H\u0016J\b\u00101\u001a\u000200H\u0016J\u0018\u00102\u001a\u0002002\u0006\u00103\u001a\u00020\u000b2\u0006\u00104\u001a\u000205H\u0002J(\u00106\u001a\u0002002\u0006\u00103\u001a\u00020\u000b2\u0016\u00107\u001a\u0012\u0012\b\u0012\u00060\"R\u00020\u0000\u0012\u0004\u0012\u00020008H\u0002J\f\u00109\u001a\b\u0012\u0004\u0012\u00020;0:J\u0018\u0010<\u001a\u00020\u001d2\u0006\u0010=\u001a\u00020>2\u0006\u0010?\u001a\u00020@H\u0002J\u001c\u0010A\u001a\u0002002\u0006\u00103\u001a\u00020\u000b2\n\u0010B\u001a\u00060\"R\u00020\u0000H\u0002J\u001a\u0010C\u001a\u0002002\u0006\u0010D\u001a\u00020\u000b2\b\u0010E\u001a\u0004\u0018\u00010&H\u0002J\u0012\u0010F\u001a\u0002002\b\u0010E\u001a\u0004\u0018\u00010&H\u0002J\u000e\u0010G\u001a\u00020\u001d2\u0006\u00103\u001a\u00020\u000bJ\u000e\u0010H\u001a\u0002002\u0006\u0010I\u001a\u00020JJ\u0010\u0010K\u001a\u0002002\u0006\u00104\u001a\u000205H\u0002J\b\u0010L\u001a\u000200H\u0002J\b\u0010M\u001a\u000200H\u0002J\u0010\u0010N\u001a\u0002002\u0006\u00103\u001a\u00020\u000bH\u0002J\u0010\u0010O\u001a\u0002002\u0006\u00103\u001a\u00020\u000bH\u0002J\u0010\u0010P\u001a\u0002002\u0006\u00104\u001a\u000205H\u0002J\u0010\u0010Q\u001a\u0002002\u0006\u00103\u001a\u00020\u000bH\u0002J\u001a\u0010R\u001a\u0002002\b\u0010D\u001a\u0004\u0018\u00010\u000b2\u0006\u0010S\u001a\u00020\u001dH\u0002J\u000e\u0010T\u001a\u00020\u00182\u0006\u0010U\u001a\u00020\u0018J\u0010\u0010V\u001a\u0002002\u0006\u0010W\u001a\u00020XH\u0002R\u001e\u0010\t\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\nj\b\u0012\u0004\u0012\u00020\u000b`\fX\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\r\u001a\u001e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000f0\u000ej\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000f`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0011\u001a\n \u0013*\u0004\u0018\u00010\u00120\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0014\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\nj\b\u0012\u0004\u0012\u00020\u000b`\fX\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0015\u001a\u001e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00160\u000ej\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u0016`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R6\u0010\u0017\u001a*\u0012\u0004\u0012\u00020\u0018\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00160\u00190\u000ej\u0014\u0012\u0004\u0012\u00020\u0018\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00160\u0019`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u001e\u001a\n \u0013*\u0004\u0018\u00010\u001f0\u001fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R2\u0010!\u001a&\u0012\u0004\u0012\u00020\u000b\u0012\b\u0012\u00060\"R\u00020\u00000\u000ej\u0012\u0012\u0004\u0012\u00020\u000b\u0012\b\u0012\u00060\"R\u00020\u0000`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010#\u001a\u000e\u0012\u0004\u0012\u00020%\u0012\u0004\u0012\u00020&0$X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010'\u001a\u001e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020&0\u000ej\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020&`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000RB\u0010)\u001a6\u0012\u0004\u0012\u00020\u000b\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020%\u0012\u0004\u0012\u00020&0$0\u000ej\u001a\u0012\u0004\u0012\u00020\u000b\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020%\u0012\u0004\u0012\u00020&0$`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010*\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020,X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010-\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\nj\b\u0012\u0004\u0012\u00020\u000b`\fX\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010.\u001a\u001e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00180\u000ej\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u0018`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006]"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLModule;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "avatarControl", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "soundPlayer", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer;", "(Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;Lcom/lumiyaviewer/lumiya/slproto/modules/SLSoundPlayer;)V", "armFetchesInFlight", "Ljava/util/HashSet;", "Ljava/util/UUID;", "Lkotlin/collections/HashSet;", "armRetryAttempts", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "armRetryScheduler", "Ljava/util/concurrent/ScheduledExecutorService;", "kotlin.jvm.PlatformType", "armedAssetIDs", "armedByAsset", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$ArmedGesture;", "armedByTrigger", "", "", "armedLock", "", "cancelled", "", "executor", "Ljava/util/concurrent/ExecutorService;", "fetchLock", "fetches", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$GestureFetchRequest;", "findGesturesFolder", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "folderLists", "folderLock", "folderSubscriptions", "gesturesRootFolderID", "playing", "Ljava/util/concurrent/atomic/AtomicBoolean;", "wantedAssetIDs", "wantedNames", "HandleCircuitReady", "", "HandleCloseCircuit", "armGesture", "assetID", "gesture", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "fetchGesture", "waiter", "Lkotlin/Function1;", "getArmedGestures", "", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$ArmedGestureInfo;", "isCachedReplayPending", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "key", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "onArmFetchResult", "request", "onGesturesFolderContents", "folderUUID", "inventoryEntryList", "onGesturesFolderFound", "playArmedGesture", "playGesture", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "playParsedGesture", "rebuildArmedGestures", "reconcileFolderSubscriptions", "removeArmedLocked", "retryFetch", "runSteps", "scheduleFetchRetry", "subscribeGesturesFolder", "isRoot", "triggerAndReviseString", "str", "waitStep", "step", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$WaitStep;", "ArmedGesture", "ArmedGestureInfo", "Companion", "GestureFetchRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLGesturePlayer extends SLModule {
    private static final int ASSET_STATUS_DONE = 1;
    private static final int ASSET_TYPE_GESTURE = 21;
    private static final long DEFAULT_ANIM_WAIT_MS = 1000;
    private static final long MAX_WAIT_MS = 60000;
    private final HashSet<UUID> armFetchesInFlight;
    private final HashMap<UUID, Integer> armRetryAttempts;
    private final ScheduledExecutorService armRetryScheduler;
    private final HashSet<UUID> armedAssetIDs;
    private final HashMap<UUID, ArmedGesture> armedByAsset;
    private final HashMap<String, List<ArmedGesture>> armedByTrigger;
    private final Object armedLock;
    private final SLAvatarControl avatarControl;
    private volatile boolean cancelled;
    private final ExecutorService executor;
    private final Object fetchLock;
    private final HashMap<UUID, GestureFetchRequest> fetches;
    private final SubscriptionData<InventoryQuery, InventoryEntryList> findGesturesFolder;
    private final HashMap<UUID, InventoryEntryList> folderLists;
    private final Object folderLock;
    private final HashMap<UUID, SubscriptionData<InventoryQuery, InventoryEntryList>> folderSubscriptions;
    private volatile UUID gesturesRootFolderID;
    private final AtomicBoolean playing;
    private final SLSoundPlayer soundPlayer;
    private final HashSet<UUID> wantedAssetIDs;
    private final HashMap<UUID, String> wantedNames;
    private static final long[] ARM_RETRY_DELAYS_MS = {15000, 45000, 120000};
    // Build 9.25: per-gesture activate/deactivate (Issue #5). The
    // inactive set is persisted by gesture asset UUID; anything not
    // in the set is active, so existing gestures keep triggering
    // until explicitly deactivated. Firestorm semantics: only
    // active gestures trigger from chat keywords.
    public static final String PREF_INACTIVE_GESTURES = "inactive_gestures";

    public static boolean isGestureActive(UUID assetID) {
        if (assetID == null) {
            return true;
        }
        try {
            Set<String> inactive = LumiyaApp.getDefaultSharedPreferences()
                    .getStringSet(PREF_INACTIVE_GESTURES, null);
            return inactive == null || !inactive.contains(assetID.toString());
        } catch (Exception e) {
            return true;
        }
    }

    public static void setGestureActive(UUID assetID, boolean active) {
        if (assetID == null) {
            return;
        }
        try {
            SharedPreferences prefs = LumiyaApp.getDefaultSharedPreferences();
            Set<String> inactive = new HashSet<>(
                    prefs.getStringSet(PREF_INACTIVE_GESTURES, new HashSet<String>()));
            if (active) {
                inactive.remove(assetID.toString());
            } else {
                inactive.add(assetID.toString());
            }
            prefs.edit().putStringSet(PREF_INACTIVE_GESTURES, inactive).apply();
        } catch (Exception e) {
            Debug.Printf("SLGesturePlayer: could not persist gesture active=%s for %s: %s",
                    Boolean.valueOf(active), assetID, e.getMessage());
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLGesturePlayer(SLAgentCircuit agentCircuit, SLAvatarControl avatarControl, SLSoundPlayer soundPlayer) {
        super(agentCircuit);
        Intrinsics.checkNotNullParameter(agentCircuit, "agentCircuit");
        Intrinsics.checkNotNullParameter(avatarControl, "avatarControl");
        Intrinsics.checkNotNullParameter(soundPlayer, "soundPlayer");
        this.avatarControl = avatarControl;
        this.soundPlayer = soundPlayer;
        this.playing = new AtomicBoolean(false);
        this.executor = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return SLGesturePlayer.executor$lambda$0(runnable);
            }
        });
        this.folderLock = new Object();
        this.folderSubscriptions = new HashMap<>();
        this.folderLists = new HashMap<>();
        this.armedLock = new Object();
        this.armedByTrigger = new HashMap<>();
        this.armedByAsset = new HashMap<>();
        this.armedAssetIDs = new HashSet<>();
        this.wantedAssetIDs = new HashSet<>();
        this.wantedNames = new HashMap<>();
        this.armFetchesInFlight = new HashSet<>();
        this.armRetryAttempts = new HashMap<>();
        this.armRetryScheduler = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$$ExternalSyntheticLambda2
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return SLGesturePlayer.armRetryScheduler$lambda$1(runnable);
            }
        });
        this.fetchLock = new Object();
        this.fetches = new HashMap<>();
        this.findGesturesFolder = new SubscriptionData<>(agentCircuit, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                SLGesturePlayer._init_$lambda$2(SLGesturePlayer.this, (InventoryEntryList) obj);
            }
        }, null, 4, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread executor$lambda$0(Runnable runnable) {
        Thread thread = new Thread(runnable, "GesturePlayer");
        thread.setDaemon(true);
        return thread;
    }

    /* JADX INFO: compiled from: SLGesturePlayer.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$ArmedGesture;", "", "name", "", "assetID", "Ljava/util/UUID;", "gesture", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "(Ljava/lang/String;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;)V", "getAssetID", "()Ljava/util/UUID;", "getGesture", "()Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "getName", "()Ljava/lang/String;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class ArmedGesture {
        private final UUID assetID;
        private final SLGesture gesture;
        private final String name;

        public ArmedGesture(String name, UUID assetID, SLGesture gesture) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(assetID, "assetID");
            Intrinsics.checkNotNullParameter(gesture, "gesture");
            this.name = name;
            this.assetID = assetID;
            this.gesture = gesture;
        }

        public final UUID getAssetID() {
            return this.assetID;
        }

        public final SLGesture getGesture() {
            return this.gesture;
        }

        public final String getName() {
            return this.name;
        }
    }

    /* JADX INFO: compiled from: SLGesturePlayer.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$ArmedGestureInfo;", "", "name", "", "assetID", "Ljava/util/UUID;", "(Ljava/lang/String;Ljava/util/UUID;)V", "getAssetID", "()Ljava/util/UUID;", "getName", "()Ljava/lang/String;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ArmedGestureInfo {
        private final boolean active;
        private final UUID assetID;
        private final String name;

        public ArmedGestureInfo(String name, UUID assetID) {
            this(name, assetID, true);
        }

        public ArmedGestureInfo(String name, UUID assetID, boolean active) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(assetID, "assetID");
            this.name = name;
            this.assetID = assetID;
            this.active = active;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final UUID getAssetID() {
            return this.assetID;
        }

        public final String getName() {
            return this.name;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread armRetryScheduler$lambda$1(Runnable runnable) {
        Thread thread = new Thread(runnable, "GestureArmRetry");
        thread.setDaemon(true);
        return thread;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$2(SLGesturePlayer this$0, InventoryEntryList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onGesturesFolderFound(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: SLGesturePlayer.kt */
    @Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0003\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u0003B\u0015\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u001e\u00102\u001a\u0002002\u0016\u00103\u001a\u0012\u0012\b\u0012\u00060\u0000R\u00020/\u0012\u0004\u0012\u0002000.J#\u00104\u001a\u0002002\u001b\u00105\u001a\u0017\u0012\b\u0012\u00060\u0000R\u00020/\u0012\u0004\u0012\u0002000.¢\u0006\u0002\b6J\u0010\u00107\u001a\u0002002\u0006\u00108\u001a\u00020\u0002H\u0016J\u0010\u00109\u001a\u0002002\u0006\u0010:\u001a\u00020\u0013H\u0016R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001c\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017R\u001a\u0010\u0018\u001a\u00020\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u000f\"\u0004\b\u001a\u0010\u0011R\u0011\u0010\u001b\u001a\u00020\u00078F¢\u0006\u0006\u001a\u0004\b\u001c\u0010\u001dR\u001c\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b \u0010!\"\u0004\b\"\u0010#R\u000e\u0010$\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R(\u0010%\u001a\u0010\u0012\u0004\u0012\u00020'\u0012\u0004\u0012\u00020\u0002\u0018\u00010&X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010)\"\u0004\b*\u0010+R>\u0010,\u001a2\u0012\u0014\u0012\u0012\u0012\b\u0012\u00060\u0000R\u00020/\u0012\u0004\u0012\u0002000.0-j\u0018\u0012\u0014\u0012\u0012\u0012\b\u0012\u00060\u0000R\u00020/\u0012\u0004\u0012\u0002000.`1X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006;"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$GestureFetchRequest;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "assetID", "Ljava/util/UUID;", "cachedFirst", "", "(Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;Ljava/util/UUID;Z)V", "getAssetID", "()Ljava/util/UUID;", "concluded", "failureBytes", "", "getFailureBytes", "()I", "setFailureBytes", "(I)V", "failureError", "", "getFailureError", "()Ljava/lang/Throwable;", "setFailureError", "(Ljava/lang/Throwable;)V", "failureStatus", "getFailureStatus", "setFailureStatus", "parseFailed", "getParseFailed", "()Z", "parsedGesture", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "getParsedGesture", "()Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "setParsedGesture", "(Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;)V", "sawCachedDelivery", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "getSubscription", "()Lcom/lumiyaviewer/lumiya/react/Subscription;", "setSubscription", "(Lcom/lumiyaviewer/lumiya/react/Subscription;)V", "waiters", "Ljava/util/ArrayList;", "Lkotlin/Function1;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;", "", "Lkotlin/collections/ArrayList;", "addWaiterLocked", "waiter", "finish", "fill", "Lkotlin/ExtensionFunctionType;", "onData", "data", "onError", "error", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class GestureFetchRequest implements Subscription.OnData<AssetData>, Subscription.OnError {
        private final UUID assetID;
        private final boolean cachedFirst;
        private boolean concluded;
        private int failureBytes;
        private Throwable failureError;
        private int failureStatus;
        private SLGesture parsedGesture;
        private boolean sawCachedDelivery;
        private Subscription<AssetKey, AssetData> subscription;
        final /* synthetic */ SLGesturePlayer this$0;
        private final ArrayList<Function1<GestureFetchRequest, Unit>> waiters;

        public GestureFetchRequest(SLGesturePlayer this$0, UUID assetID, boolean cachedFirst) {
            Intrinsics.checkNotNullParameter(assetID, "assetID");
            this.this$0 = this$0;
            this.assetID = assetID;
            this.cachedFirst = cachedFirst;
            this.failureBytes = -1;
            this.waiters = new ArrayList<>();
        }

        public final UUID getAssetID() {
            return this.assetID;
        }

        public final Subscription<AssetKey, AssetData> getSubscription() {
            return this.subscription;
        }

        public final void setSubscription(Subscription<AssetKey, AssetData> subscription) {
            this.subscription = subscription;
        }

        public final SLGesture getParsedGesture() {
            return this.parsedGesture;
        }

        public final void setParsedGesture(SLGesture sLGesture) {
            this.parsedGesture = sLGesture;
        }

        public final int getFailureStatus() {
            return this.failureStatus;
        }

        public final void setFailureStatus(int i) {
            this.failureStatus = i;
        }

        public final int getFailureBytes() {
            return this.failureBytes;
        }

        public final void setFailureBytes(int i) {
            this.failureBytes = i;
        }

        public final Throwable getFailureError() {
            return this.failureError;
        }

        public final void setFailureError(Throwable th) {
            this.failureError = th;
        }

        public final boolean getParseFailed() {
            return this.failureBytes >= 0;
        }

        public final void addWaiterLocked(Function1<GestureFetchRequest, Unit> waiter) {
            Intrinsics.checkNotNullParameter(waiter, "waiter");
            if (!this.concluded) {
                this.waiters.add(waiter);
            }
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public void onData(final AssetData data) {
            Intrinsics.checkNotNullParameter(data, "data");
            final byte[] bytes = data.getData();
            boolean z = true;
            if (data.getStatus() != 1 || bytes == null) {
                synchronized (this.this$0.fetchLock) {
                    if (!this.concluded && this.cachedFirst && !this.sawCachedDelivery) {
                        this.sawCachedDelivery = true;
                    } else {
                        z = false;
                    }
                }
                boolean replay = z;
                if (replay) {
                    return;
                }
                finish(new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$GestureFetchRequest$onData$3

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(SLGesturePlayer.GestureFetchRequest gestureFetchRequest) {
                        invoke2(gestureFetchRequest);
                        return Unit.INSTANCE;
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final void invoke2(SLGesturePlayer.GestureFetchRequest finish) {
                        Intrinsics.checkNotNullParameter(finish, "$this$finish");
                        finish.setFailureStatus(data.getStatus());
                    }
                });
                return;
            }
            final SLGesture gesture = SLGesture.INSTANCE.parse(bytes);
            if (gesture != null) {
                finish(new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$GestureFetchRequest$onData$1

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(SLGesturePlayer.GestureFetchRequest gestureFetchRequest) {
                        invoke2(gestureFetchRequest);
                        return Unit.INSTANCE;
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final void invoke2(SLGesturePlayer.GestureFetchRequest finish) {
                        Intrinsics.checkNotNullParameter(finish, "$this$finish");
                        finish.setParsedGesture(gesture);
                    }
                });
            } else {
                finish(new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$GestureFetchRequest$onData$2

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(SLGesturePlayer.GestureFetchRequest gestureFetchRequest) {
                        invoke2(gestureFetchRequest);
                        return Unit.INSTANCE;
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final void invoke2(SLGesturePlayer.GestureFetchRequest finish) {
                        Intrinsics.checkNotNullParameter(finish, "$this$finish");
                        finish.setFailureStatus(data.getStatus());
                        finish.setFailureBytes(bytes.length);
                    }
                });
            }
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
        public void onError(final Throwable error) {
            Intrinsics.checkNotNullParameter(error, "error");
            finish(new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$GestureFetchRequest$onError$1

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(SLGesturePlayer.GestureFetchRequest gestureFetchRequest) {
                    invoke2(gestureFetchRequest);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(SLGesturePlayer.GestureFetchRequest finish) {
                    Intrinsics.checkNotNullParameter(finish, "$this$finish");
                    finish.setFailureError(error);
                }
            });
        }

        public final void finish(Function1<? super GestureFetchRequest, Unit> fill) {
            Intrinsics.checkNotNullParameter(fill, "fill");
            Object obj = this.this$0.fetchLock;
            SLGesturePlayer sLGesturePlayer = this.this$0;
            synchronized (obj) {
                if (this.concluded) {
                    return;
                }
                this.concluded = true;
                fill.invoke(this);
                List<Function1<GestureFetchRequest, Unit>> toNotify = new ArrayList<>(this.waiters);
                this.waiters.clear();
                if (sLGesturePlayer.fetches.get(this.assetID) == this) {
                    sLGesturePlayer.fetches.remove(this.assetID);
                }
                Unit unit = Unit.INSTANCE;
                Subscription<AssetKey, AssetData> subscription = this.subscription;
                if (subscription != null) {
                    subscription.unsubscribe();
                }
                for (Function1<GestureFetchRequest, Unit> waiter : toNotify) {
                    waiter.invoke(this);
                }
            }
        }
    }

    private final boolean isCachedReplayPending(UserManager userManager, AssetKey key) {
        try {
            CachedAsset row = userManager.getDaoSession().getCachedAssetDao().load(key.toString());
            if (row != null) {
                return row.getMustRevalidate() || row.getStatus() != 1;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private final void fetchGesture(UUID assetID, Function1<GestureFetchRequest, Unit> waiter) {
        UserManager userManager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getAgentUUID());
        if (userManager == null) {
            GestureFetchRequest orphan = new GestureFetchRequest(this, assetID, false);
            orphan.addWaiterLocked(waiter);
            orphan.finish(new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer.fetchGesture.1
                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(GestureFetchRequest gestureFetchRequest) {
                    invoke2(gestureFetchRequest);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(GestureFetchRequest finish) {
                    Intrinsics.checkNotNullParameter(finish, "$this$finish");
                    finish.setFailureError(new IllegalStateException("no UserManager"));
                }
            });
            return;
        }
        AssetKey key = AssetKey.INSTANCE.createAssetKey(null, null, assetID, 21);
        synchronized (this.fetchLock) {
            GestureFetchRequest existing = this.fetches.get(assetID);
            if (existing != null) {
                existing.addWaiterLocked(waiter);
                return;
            }
            GestureFetchRequest gestureFetchRequest = new GestureFetchRequest(this, assetID, isCachedReplayPending(userManager, key));
            gestureFetchRequest.addWaiterLocked(waiter);
            this.fetches.put(assetID, gestureFetchRequest);
            Unit unit = Unit.INSTANCE;
            gestureFetchRequest.setSubscription(userManager.getAssetResponseCacher().pool.subscribe(key, LoaderExecutor.INSTANCE.getInstance(), gestureFetchRequest, gestureFetchRequest));
        }
    }

    public final void playGesture(SLInventoryEntry entry) {
        Intrinsics.checkNotNullParameter(entry, "entry");
        UUID assetID = entry.assetUUID;
        if (assetID == null || !this.playing.compareAndSet(false, true)) {
            return;
        }
        this.cancelled = false;
        fetchGesture(assetID, new C00861(assetID, this));
    }

    /* JADX INFO: renamed from: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$playGesture$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SLGesturePlayer.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\u0010\u0000\u001a\u00020\u00012\n\u0010\u0002\u001a\u00060\u0003R\u00020\u0004H\n¢\u0006\u0002\b\u0005"}, d2 = {"<anonymous>", "", "request", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer$GestureFetchRequest;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer;", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class C00861 extends Lambda<Unit> implements Function1<GestureFetchRequest, Unit> {
        final /* synthetic */ UUID $assetID;
        final /* synthetic */ SLGesturePlayer this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00861(UUID uuid, SLGesturePlayer sLGesturePlayer) {
            super(1);
            this.$assetID = uuid;
            this.this$0 = sLGesturePlayer;
        }

        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(GestureFetchRequest gestureFetchRequest) {
            invoke2(gestureFetchRequest);
            return Unit.INSTANCE;
        }

        /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2(GestureFetchRequest request) {
            Intrinsics.checkNotNullParameter(request, "request");
            final SLGesture gesture = request.getParsedGesture();
            if (gesture != null) {
                ExecutorService executorService = this.this$0.executor;
                final SLGesturePlayer sLGesturePlayer = this.this$0;
                executorService.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$playGesture$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SLGesturePlayer.C00861.invoke$lambda$0(sLGesturePlayer, gesture);
                    }
                });
                return;
            }
            Throwable error = request.getFailureError();
            if (error != null) {
                Debug.Printf("SLGesturePlayer: fetch error for gesture %s: %s", this.$assetID, error.getMessage());
            } else if (request.getParseFailed()) {
                Debug.Printf("SLGesturePlayer: could not parse gesture asset %s (%d bytes)", this.$assetID, Integer.valueOf(request.getFailureBytes()));
            } else {
                Debug.Printf("SLGesturePlayer: fetch failed for gesture %s (status %d)", this.$assetID, Integer.valueOf(request.getFailureStatus()));
            }
            this.this$0.playing.set(false);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(SLGesturePlayer this$0, SLGesture $gesture) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.runSteps($gesture);
        }
    }

    private final void playParsedGesture(final SLGesture gesture) {
        if (!this.playing.compareAndSet(false, true)) {
            return;
        }
        this.cancelled = false;
        this.executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                SLGesturePlayer.playParsedGesture$lambda$4(SLGesturePlayer.this, gesture);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playParsedGesture$lambda$4(SLGesturePlayer this$0, SLGesture gesture) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(gesture, "$gesture");
        this$0.runSteps(gesture);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCircuitReady() {
        SLInventoryEntry gesturesFolder;
        super.HandleCircuitReady();
        UserManager manager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getAgentUUID());
        if (manager == null) {
            return;
        }
        UUID rootFolder = manager.getInventoryManager().getRootFolder();
        if (rootFolder != null) {
            gesturesFolder = manager.getInventoryManager().getDatabase().findSpecialFolder(rootFolder, 21);
        } else {
            gesturesFolder = null;
        }
        if (gesturesFolder != null) {
            subscribeGesturesFolder(gesturesFolder.uuid, true);
        } else {
            this.findGesturesFolder.subscribe(manager.getInventoryManager().getInventoryEntries(), InventoryQuery.INSTANCE.findFolderWithType(null, 21));
        }
    }

    private final void onGesturesFolderFound(InventoryEntryList inventoryEntryList) {
        if (inventoryEntryList == null) {
            return;
        }
        for (SLInventoryEntry rawEntry : inventoryEntryList) {
            if (rawEntry != null && rawEntry.isFolder && rawEntry.typeDefault == 21) {
                this.findGesturesFolder.unsubscribe();
                subscribeGesturesFolder(rawEntry.uuid, true);
                return;
            }
        }
    }

    private final void subscribeGesturesFolder(final UUID folderUUID, boolean isRoot) {
        UserManager manager;
        if (folderUUID == null || (manager = UserManager.INSTANCE.getUserManager(getAgentCircuit().getAgentUUID())) == null) {
            return;
        }
        synchronized (this.folderLock) {
            if (this.folderSubscriptions.containsKey(folderUUID)) {
                return;
            }
            if (isRoot) {
                this.gesturesRootFolderID = folderUUID;
            }
            SubscriptionData<InventoryQuery, InventoryEntryList> subscriptionData = new SubscriptionData<>(getAgentCircuit(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    SLGesturePlayer.subscribeGesturesFolder$lambda$6$lambda$5(SLGesturePlayer.this, folderUUID, (InventoryEntryList) obj);
                }
            }, null, 4, null);
            this.folderSubscriptions.put(folderUUID, subscriptionData);
            Unit unit = Unit.INSTANCE;
            subscriptionData.subscribe(manager.getInventoryManager().getInventoryEntries(), InventoryQuery.INSTANCE.create(folderUUID, (String) null, true, true, false, (SLAssetType) null));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void subscribeGesturesFolder$lambda$6$lambda$5(SLGesturePlayer this$0, UUID $folderUUID, InventoryEntryList data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onGesturesFolderContents($folderUUID, data);
    }

    private final void onGesturesFolderContents(UUID folderUUID, InventoryEntryList inventoryEntryList) {
        SLInventoryEntry folder;
        if (inventoryEntryList == null || (folder = inventoryEntryList.getFolderField()) == null || !Intrinsics.areEqual(folder.sessionID, getAgentCircuit().getCircuitInfo().sessionID)) {
            return;
        }
        synchronized (this.folderLock) {
            this.folderLists.put(folderUUID, inventoryEntryList);
            Unit unit = Unit.INSTANCE;
        }
        reconcileFolderSubscriptions();
        rebuildArmedGestures();
    }

    private final void reconcileFolderSubscriptions() {
        UUID subfolderID;
        HashSet<UUID> present = new HashSet();
        ArrayList toSubscribe = new ArrayList();
        ArrayList<SubscriptionData> toUnsubscribe = new ArrayList();
        synchronized (this.folderLock) {
            for (InventoryEntryList list : this.folderLists.values()) {
                for (SLInventoryEntry rawEntry : list) {
                    if (rawEntry != null && rawEntry.isFolder && (subfolderID = rawEntry.uuid) != null) {
                        present.add(subfolderID);
                    }
                }
            }
            for (UUID subfolderID2 : present) {
                if (!this.folderSubscriptions.containsKey(subfolderID2)) {
                    toSubscribe.add(subfolderID2);
                }
            }
            Iterator<Map.Entry<UUID, SubscriptionData<InventoryQuery, InventoryEntryList>>> it = this.folderSubscriptions.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, SubscriptionData<InventoryQuery, InventoryEntryList>> next = it.next();
                Intrinsics.checkNotNull(next);
                UUID subscribedID = next.getKey();
                SubscriptionData<InventoryQuery, InventoryEntryList> value = next.getValue();
                if (!Intrinsics.areEqual(subscribedID, this.gesturesRootFolderID) && !present.contains(subscribedID)) {
                    it.remove();
                    this.folderLists.remove(subscribedID);
                    toUnsubscribe.add(value);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        for (SubscriptionData subscription : toUnsubscribe) {
            subscription.unsubscribe();
        }
        Iterator it2 = toSubscribe.iterator();
        while (it2.hasNext()) {
            subscribeGesturesFolder((UUID) it2.next(), false);
        }
    }

    private final void rebuildArmedGestures() {
        UUID assetID;
        LinkedHashMap<UUID, String> candidates = new LinkedHashMap<>();
        synchronized (this.folderLock) {
            for (InventoryEntryList list : this.folderLists.values()) {
                for (SLInventoryEntry rawEntry : list) {
                    if (rawEntry != null && !rawEntry.isFolder && rawEntry.assetType == SLAssetType.AT_GESTURE.getTypeCode() && (assetID = rawEntry.assetUUID) != null && !candidates.containsKey(assetID)) {
                        LinkedHashMap linkedHashMap = candidates;
                        String str = rawEntry.name;
                        if (str == null) {
                            str = "";
                        }
                        linkedHashMap.put(assetID, str);
                    }
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        ArrayList<UUID> toFetch = new ArrayList();
        synchronized (this.armedLock) {
            this.wantedAssetIDs.clear();
            this.wantedAssetIDs.addAll(candidates.keySet());
            this.wantedNames.clear();
            this.wantedNames.putAll(candidates);
            Set<UUID> setKeySet = this.armRetryAttempts.keySet();
            Set setKeySet2 = candidates.keySet();
            Intrinsics.checkNotNullExpressionValue(setKeySet2, "<get-keys>(...)");
            setKeySet.retainAll(setKeySet2);
            HashSet<UUID> hashSet = this.armedAssetIDs;
            Set setKeySet3 = candidates.keySet();
            Intrinsics.checkNotNullExpressionValue(setKeySet3, "<get-keys>(...)");
            Set stale = SetsKt.minus((Set) hashSet, (Iterable) setKeySet3);
            Iterator it = stale.iterator();
            while (it.hasNext()) {
                removeArmedLocked((UUID) it.next());
            }
            for (UUID assetID2 : candidates.keySet()) {
                if (!this.armedAssetIDs.contains(assetID2) && !this.armFetchesInFlight.contains(assetID2)) {
                    this.armFetchesInFlight.add(assetID2);
                    toFetch.add(assetID2);
                }
            }
            Unit unit2 = Unit.INSTANCE;
        }
        for (final UUID assetID3 : toFetch) {
            Intrinsics.checkNotNull(assetID3);
            fetchGesture(assetID3, new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer.rebuildArmedGestures.3

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(GestureFetchRequest gestureFetchRequest) {
                    invoke2(gestureFetchRequest);
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2(GestureFetchRequest request) {
                    Intrinsics.checkNotNullParameter(request, "request");
                    SLGesturePlayer sLGesturePlayer = SLGesturePlayer.this;
                    UUID assetID4 = assetID3;
                    Intrinsics.checkNotNullExpressionValue(assetID4, "$assetID");
                    sLGesturePlayer.onArmFetchResult(assetID4, request);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onArmFetchResult(UUID assetID, GestureFetchRequest request) {
        synchronized (this.armedLock) {
            this.armFetchesInFlight.remove(assetID);
        }
        SLGesture gesture = request.getParsedGesture();
        if (gesture != null) {
            armGesture(assetID, gesture);
            return;
        }
        Throwable error = request.getFailureError();
        if (error != null) {
            Debug.Printf("SLGesturePlayer: arm fetch error for gesture %s: %s", assetID, error.getMessage());
        } else if (request.getParseFailed()) {
            Debug.Printf("SLGesturePlayer: could not parse gesture asset %s (%d bytes) for arming", assetID, Integer.valueOf(request.getFailureBytes()));
        } else {
            Debug.Printf("SLGesturePlayer: arm fetch failed for gesture %s (status %d)", assetID, Integer.valueOf(request.getFailureStatus()));
        }
        if (!request.getParseFailed()) {
            scheduleFetchRetry(assetID);
        }
    }

    private final void scheduleFetchRetry(final UUID assetID) {
        synchronized (this.armedLock) {
            Integer num = this.armRetryAttempts.get(assetID);
            if (num == null) {
                num = 0;
            }
            int attempt = num.intValue() + 1;
            if (attempt > ARM_RETRY_DELAYS_MS.length) {
                return;
            }
            this.armRetryAttempts.put(assetID, Integer.valueOf(attempt));
            Unit unit = Unit.INSTANCE;
            try {
                this.armRetryScheduler.schedule(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        SLGesturePlayer.scheduleFetchRetry$lambda$13(SLGesturePlayer.this, assetID);
                    }
                }, ARM_RETRY_DELAYS_MS[attempt - 1], TimeUnit.MILLISECONDS);
            } catch (Exception e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void scheduleFetchRetry$lambda$13(SLGesturePlayer this$0, UUID assetID) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(assetID, "$assetID");
        this$0.retryFetch(assetID);
    }

    private final void retryFetch(final UUID assetID) {
        if (this.cancelled) {
            return;
        }
        synchronized (this.armedLock) {
            if (this.wantedAssetIDs.contains(assetID) && !this.armedAssetIDs.contains(assetID) && !this.armFetchesInFlight.contains(assetID)) {
                this.armFetchesInFlight.add(assetID);
                fetchGesture(assetID, new Function1<GestureFetchRequest, Unit>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer.retryFetch.2

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(GestureFetchRequest gestureFetchRequest) {
                        invoke2(gestureFetchRequest);
                        return Unit.INSTANCE;
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final void invoke2(GestureFetchRequest request) {
                        Intrinsics.checkNotNullParameter(request, "request");
                        SLGesturePlayer.this.onArmFetchResult(assetID, request);
                    }
                });
            }
        }
    }

    private final void armGesture(UUID assetID, SLGesture gesture) {
        List<ArmedGesture> arrayList;
        synchronized (this.armedLock) {
            if (this.wantedAssetIDs.contains(assetID)) {
                if (this.armedAssetIDs.add(assetID)) {
                    String str = this.wantedNames.get(assetID);
                    if (str == null) {
                        str = "";
                    }
                    Intrinsics.checkNotNull(str);
                    ArmedGesture armed = new ArmedGesture(str, assetID, gesture);
                    this.armedByAsset.put(assetID, armed);
                    if (gesture.getTrigger().length() > 0) {
                        String trigger = gesture.getTrigger();
                        Locale ROOT = Locale.ROOT;
                        Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
                        String triggerKey = trigger.toLowerCase(ROOT);
                        Intrinsics.checkNotNullExpressionValue(triggerKey, "toLowerCase(...)");
                        Map<String, List<ArmedGesture>> $this$getOrPut$iv = this.armedByTrigger;
                        List<ArmedGesture> list = $this$getOrPut$iv.get(triggerKey);
                        if (list == null) {
                            arrayList = new ArrayList();
                            $this$getOrPut$iv.put(triggerKey, arrayList);
                        } else {
                            arrayList = list;
                        }
                        arrayList.add(armed);
                    }
                    this.armRetryAttempts.remove(assetID);
                }
            }
        }
    }

    private final void removeArmedLocked(final UUID assetID) {
        if (!this.armedAssetIDs.remove(assetID)) {
            return;
        }
        this.armedByAsset.remove(assetID);
        Iterator<Map.Entry<String, List<ArmedGesture>>> it = this.armedByTrigger.entrySet().iterator();
        while (it.hasNext()) {
            List<ArmedGesture> value = it.next().getValue();
            Intrinsics.checkNotNullExpressionValue(value, "<get-value>(...)");
            List<ArmedGesture> list = value;
            CollectionsKt.removeAll((List) list, (Function1) new Function1<ArmedGesture, Boolean>() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer.removeArmedLocked.1

                @Override // kotlin.jvm.functions.Function1
                public final Boolean invoke(ArmedGesture it2) {
                    Intrinsics.checkNotNullParameter(it2, "it");
                    return Boolean.valueOf(Intrinsics.areEqual(it2.getAssetID(), assetID));
                }
            });
            if (list.isEmpty()) {
                it.remove();
            }
        }
    }

    // Build 9.26: panel ordering -- active gestures first, then
    // deactivated ones below (each group alphabetical), so a
    // deactivated gesture stays visible and can be reactivated.
    public static List<ArmedGestureInfo> sortActiveFirst(List<ArmedGestureInfo> in) {
        ArrayList<ArmedGestureInfo> out = new ArrayList<>(in);
        java.util.Collections.sort(out, new Comparator<ArmedGestureInfo>() {
            @Override public int compare(ArmedGestureInfo a, ArmedGestureInfo b) {
                if (a.isActive() != b.isActive()) return a.isActive() ? -1 : 1;
                return a.getName().toLowerCase(Locale.ROOT)
                        .compareTo(b.getName().toLowerCase(Locale.ROOT));
            }
        });
        return out;
    }

    // Build 9.26: panel search -- case-insensitive name substring;
    // blank query returns the list unchanged (order preserved).
    public static List<ArmedGestureInfo> filterGestures(List<ArmedGestureInfo> in, String query) {
        if (query == null || query.trim().isEmpty()) return in;
        String q = query.trim().toLowerCase(Locale.ROOT);
        ArrayList<ArmedGestureInfo> out = new ArrayList<>();
        for (ArmedGestureInfo info : in) {
            if (info.getName().toLowerCase(Locale.ROOT).contains(q)) out.add(info);
        }
        return out;
    }

    public final List<ArmedGestureInfo> getArmedGestures() {
        ArrayList result = new ArrayList();
        synchronized (this.armedLock) {
            for (ArmedGesture armed : this.armedByAsset.values()) {
                result.add(new ArmedGestureInfo(armed.getName(), armed.getAssetID(), isGestureActive(armed.getAssetID())));
            }
            Unit unit = Unit.INSTANCE;
        }
        ArrayList $this$sortBy$iv = result;
        if ($this$sortBy$iv.size() > 1) {
            CollectionsKt.sortWith($this$sortBy$iv, new Comparator() { // from class: com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$getArmedGestures$$inlined$sortBy$1
                /* JADX WARN: Multi-variable type inference failed */
                @Override // java.util.Comparator
                public final int compare(Object t, Object t2) {
                    SLGesturePlayer.ArmedGestureInfo it = (SLGesturePlayer.ArmedGestureInfo) t;
                    String name = it.getName();
                    Locale ROOT = Locale.ROOT;
                    Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
                    String lowerCase = name.toLowerCase(ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                    SLGesturePlayer.ArmedGestureInfo it2 = (SLGesturePlayer.ArmedGestureInfo) t2;
                    String name2 = it2.getName();
                    Locale ROOT2 = Locale.ROOT;
                    Intrinsics.checkNotNullExpressionValue(ROOT2, "ROOT");
                    String lowerCase2 = name2.toLowerCase(ROOT2);
                    Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                    return ComparisonsKt.compareValues(lowerCase, lowerCase2);
                }
            });
        }
        return sortActiveFirst(result);
    }

    public final boolean playArmedGesture(UUID assetID) {
        SLGesture gesture;
        Intrinsics.checkNotNullParameter(assetID, "assetID");
        synchronized (this.armedLock) {
            ArmedGesture armedGesture = this.armedByAsset.get(assetID);
            gesture = armedGesture != null ? armedGesture.getGesture() : null;
            Unit unit = Unit.INSTANCE;
        }
        if (gesture == null) {
            return false;
        }
        playParsedGesture(gesture);
        return true;
    }

    public final String triggerAndReviseString(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        /* BUILD 9.201: @sendgesture=n. */
        try {
            if (!getAgentCircuit().getModules()
                    .getRlvController()
                    .canSendGesture9201()) {
                return str;
            }
        } catch (Exception ignored) {
        }
        HashMap snapshot = new HashMap();
        synchronized (this.armedLock) {
            for (Map.Entry<String, List<ArmedGesture>> entry : this.armedByTrigger.entrySet()) {
                String trigger = entry.getKey();
                snapshot.put(trigger, new ArrayList(entry.getValue()));
            }
            Unit unit = Unit.INSTANCE;
        }
        if (snapshot.isEmpty()) {
            return str;
        }
        Iterable $this$filter$iv = KtTextDefaults.split$default((CharSequence) str, new char[]{' '}, false, 0, 6, (Object) null);
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            String it = (String) element$iv$iv;
            if (it.length() > 0) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        List tokens = (List) destination$iv$iv;
        if (tokens.isEmpty()) {
            return str;
        }
        int size = tokens.size();
        for (int index = 0; index < size; index++) {
            String token = (String) tokens.get(index);
            Locale ROOT = Locale.ROOT;
            Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
            String lowerCase = token.toLowerCase(ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            List rawMatches = (List) snapshot.get(lowerCase);
            List matches = null;
            if (rawMatches != null) {
                matches = new ArrayList();
                for (Object candidate : rawMatches) {
                    ArmedGesture armed = (ArmedGesture) candidate;
                    if (isGestureActive(armed.getAssetID())) {
                        matches.add(armed);
                    }
                }
            }
            if (matches != null && !matches.isEmpty()) {
                ArmedGesture chosen = (ArmedGesture) (matches.size() == 1 ? matches.get(0) : matches.get(Random.Default.nextInt(matches.size())));
                playParsedGesture(chosen.getGesture());
                String replaceText = chosen.getGesture().getReplaceText();
                List revised = CollectionsKt.toMutableList((Collection) tokens);
                if (replaceText.length() == 0) {
                    revised.remove(index);
                } else if (!StringsKt.equals(token, replaceText, true)) {
                    revised.set(index, replaceText);
                }
                return KtCollectionsDefaults.joinToString$default(revised, " ", null, null, 0, null, null, 62, null);
            }
        }
        return str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void runSteps(SLGesture gesture) {
        try {
            for (SLGesture.Step step : gesture.getSteps()) {
                if (this.cancelled) {
                    break;
                }
                boolean z = true;
                if (step instanceof SLGesture.AnimationStep) {
                    UUID assetID = ((SLGesture.AnimationStep) step).getAssetID();
                    if (assetID != null) {
                        SLAvatarControl sLAvatarControl = this.avatarControl;
                        if (((SLGesture.AnimationStep) step).isStop()) {
                            z = false;
                        }
                        sLAvatarControl.playAnimation(assetID, z);
                    }
                } else if (step instanceof SLGesture.SoundStep) {
                    UUID assetID2 = ((SLGesture.SoundStep) step).getAssetID();
                    if (assetID2 != null) {
                        this.soundPlayer.playGestureSound(assetID2);
                    }
                } else if (step instanceof SLGesture.ChatStep) {
                    if (((SLGesture.ChatStep) step).getChatText().length() <= 0) {
                        z = false;
                    }
                    if (z) {
                        getAgentCircuit().SendLocalChatMessage(((SLGesture.ChatStep) step).getChatText(), false);
                    }
                } else if (step instanceof SLGesture.WaitStep) {
                    waitStep((SLGesture.WaitStep) step);
                }
            }
        } catch (Throwable e) {
            Debug.Printf("SLGesturePlayer: playback failed: %s", e.getMessage());
        } finally {
            this.playing.set(false);
        }
    }

    private final void waitStep(SLGesture.WaitStep step) {
        long millis = (long) (step.getSeconds() * 1000.0f);
        if (millis <= 0 && step.getWaitsForAnimations()) {
            millis = DEFAULT_ANIM_WAIT_MS;
        }
        if (millis <= 0) {
            return;
        }
        long deadline = System.currentTimeMillis() + RangesKt.coerceAtMost(millis, 60000L);
        while (!this.cancelled && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(Math.min(100L, deadline - System.currentTimeMillis()));
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.modules.SLModule
    public void HandleCloseCircuit() {
        List<SubscriptionData<InventoryQuery, InventoryEntryList>> subscriptions;
        this.cancelled = true;
        this.findGesturesFolder.unsubscribe();
        synchronized (this.folderLock) {
            subscriptions = new ArrayList(this.folderSubscriptions.values());
            this.folderSubscriptions.clear();
            this.folderLists.clear();
            this.gesturesRootFolderID = null;
            Unit unit = Unit.INSTANCE;
        }
        for (SubscriptionData<InventoryQuery, InventoryEntryList> subscription : subscriptions) {
            subscription.unsubscribe();
        }
        synchronized (this.armedLock) {
            this.armedByTrigger.clear();
            this.armedByAsset.clear();
            this.armedAssetIDs.clear();
            this.wantedAssetIDs.clear();
            this.wantedNames.clear();
            this.armFetchesInFlight.clear();
            this.armRetryAttempts.clear();
            Unit unit2 = Unit.INSTANCE;
        }
        this.armRetryScheduler.shutdownNow();
        super.HandleCloseCircuit();
    }
}
