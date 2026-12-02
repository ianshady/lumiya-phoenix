package com.lumiyaviewer.lumiya.res.anim;

import android.content.res.AssetManager;
import com.google.common.collect.ImmutableSet;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.render.avatar.AnimationData;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.collections.WeakQueue;
import com.lumiyaviewer.lumiya.res.executors.LoaderExecutor;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetResponseCacher;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AnimationCache.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\u0018\u0000 #2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001:\u0006!\"#$%&B\u0007\b\u0002¢\u0006\u0002\u0010\u0004J(\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00022\b\u0010\u0013\u001a\u0004\u0018\u00010\u00032\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015H\u0016J0\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00182\u0006\u0010\u0012\u001a\u00020\u00022\u0012\u0010\u0019\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u001aH\u0014J\u0018\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00022\u0006\u0010\u001c\u001a\u00020\u0016H\u0016J\u0018\u0010\u001d\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00022\u0006\u0010\u001e\u001a\u00020\rH\u0002J\u0010\u0010\u001f\u001a\u00020\u00112\b\u0010 \u001a\u0004\u0018\u00010\nR\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache;", "Lcom/lumiyaviewer/lumiya/res/ResourceMemoryCache;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "()V", "assetAnimations", "Lcom/google/common/collect/ImmutableSet;", "", "assetResponseCacher", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetResponseCacher;", "pendingAssetLoads", "Ljava/util/concurrent/ConcurrentHashMap;", "Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$AssetLoadRequest;", "strongParsedResults", "", "CompleteRequest", "", "params", "result", "consumers", "", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "CreateNewRequest", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "RequestResource", "consumer", "onAssetLoadSettled", "request", "setAssetResponseCacher", "cacher", "AnimDeliveryExecutor", "AssetLoadRequest", "Companion", "DownloadRequest", "InstanceHolder", "LoadDelegate", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AnimationCache extends ResourceMemoryCache<UUID, AnimationData> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int STRONG_PARSED_MAX_ENTRIES = 96;
    private final ImmutableSet<String> assetAnimations;
    private final AtomicReference<AssetResponseCacher> assetResponseCacher;
    private final ConcurrentHashMap<UUID, AssetLoadRequest> pendingAssetLoads;
    private final Map<UUID, AnimationData> strongParsedResults;

    public /* synthetic */ AnimationCache(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    @JvmStatic
    public static final AnimationCache getInstance() {
        return INSTANCE.getInstance();
    }

    private AnimationCache() {
        this.assetResponseCacher = new AtomicReference<>(null);
        this.pendingAssetLoads = new ConcurrentHashMap<>();
        Map<UUID, AnimationData> mapSynchronizedMap = Collections.synchronizedMap(new LinkedHashMap<UUID, AnimationData>() {
            @Override // java.util.LinkedHashMap
            protected boolean removeEldestEntry(Map.Entry<UUID, AnimationData> eldest) {
                Intrinsics.checkNotNullParameter(eldest, "eldest");
                return size() > 96;
            }
        });
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        this.strongParsedResults = mapSynchronizedMap;
        ImmutableSet.Builder builder = ImmutableSet.builder();
        AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
        if (assetManager != null) {
            try {
                String[] list = assetManager.list("anims");
                if (list != null) {
                    builder.addAll((Iterable) ArraysKt.toList(list));
                }
            } catch (IOException e) {
                Debug.Warning(e);
            }
        }
        ImmutableSet<String> immutableSetBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableSetBuild, "build(...)");
        this.assetAnimations = immutableSetBuild;
    }



    /* JADX INFO: compiled from: AnimationCache.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\b\u0010\u0006\u001a\u00020\u0007H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$LoadDelegate;", "Ljava/lang/Runnable;", "Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue$HighPriority;", "request", "Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$AssetLoadRequest;", "(Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$AssetLoadRequest;)V", "run", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class LoadDelegate implements Runnable, WeakQueue.HighPriority {
        private final AssetLoadRequest request;

        public LoadDelegate(AssetLoadRequest request) {
            Intrinsics.checkNotNullParameter(request, "request");
            this.request = request;
        }

        @Override // java.lang.Runnable
        public void run() {
            this.request.run();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: AnimationCache.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0005H\u0016R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$AnimDeliveryExecutor;", "Ljava/util/concurrent/Executor;", "()V", "liveWrappers", "", "Ljava/lang/Runnable;", "execute", "", "command", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final class AnimDeliveryExecutor implements Executor {
        public static final AnimDeliveryExecutor INSTANCE = new AnimDeliveryExecutor();
        public static final Set<Runnable> liveWrappers;

        private AnimDeliveryExecutor() {
        }

        static {
            Set<Runnable> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
            Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
            liveWrappers = setSynchronizedSet;
        }

        @Override // java.util.concurrent.Executor
        public void execute(Runnable command) {
            Intrinsics.checkNotNullParameter(command, "command");
            AnimationCache$AnimDeliveryExecutor$execute$wrapper$1 wrapper = new AnimationCache$AnimDeliveryExecutor$execute$wrapper$1(command);
            liveWrappers.add(wrapper);
            LoaderExecutor.INSTANCE.getInstance().execute(wrapper);
        }
    }

    /* JADX INFO: compiled from: AnimationCache.kt */
    @Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010#\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\b\u0002\u0018\u0000 \u001e2\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\u00020\u0004:\u0001\u001eB1\u0012\u0006\u0010\u0005\u001a\u00020\u0002\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fJ\b\u0010\u0015\u001a\u00020\u0016H\u0016J\u0012\u0010\u0017\u001a\u00020\u00162\b\u0010\u0018\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010\u0019\u001a\u00020\u0016H\u0016J\b\u0010\u001a\u001a\u00020\u0016H\u0002J\u000e\u0010\u001b\u001a\u00020\u00122\u0006\u0010\u001c\u001a\u00020\u000eJ\b\u0010\u001d\u001a\u00020\u0016H\u0016R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00040\u0014X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$AssetLoadRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "Ljava/lang/Runnable;", "uuid", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "assetName", "", "cache", "Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache;", "(Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/res/ResourceManager;Ljava/lang/String;Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache;)V", "lastPostMs", "", "loadClaim", "Ljava/util/concurrent/atomic/AtomicBoolean;", "loadRan", "", "postedDelegates", "", "cancelRequest", "", "completeRequest", "result", "execute", "postDelegate", "redriveIfStale", "nowMs", "run", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AssetLoadRequest extends ResourceRequest<UUID, AnimationData> implements Runnable {
        private static final long REDRIVE_STALE_MS = 4000;
        private final String assetName;
        private final AnimationCache cache;
        private volatile long lastPostMs;
        private final AtomicBoolean loadClaim;
        private volatile boolean loadRan;
        private final Set<Runnable> postedDelegates;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AssetLoadRequest(UUID uuid, ResourceManager<UUID, AnimationData> manager, String assetName, AnimationCache cache) {
            super(uuid, manager);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(manager, "manager");
            Intrinsics.checkNotNullParameter(assetName, "assetName");
            Intrinsics.checkNotNullParameter(cache, "cache");
            this.assetName = assetName;
            this.cache = cache;
            this.loadClaim = new AtomicBoolean(false);
            Set<Runnable> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
            Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
            this.postedDelegates = setSynchronizedSet;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            LoaderExecutor executor = LoaderExecutor.INSTANCE.getInstance();
            synchronized (this.postedDelegates) {
                for (Runnable delegate : this.postedDelegates) {
                    executor.remove(delegate);
                }
                this.postedDelegates.clear();
                Unit unit = Unit.INSTANCE;
            }
            this.cache.onAssetLoadSettled(getParams$app_debug(), this);
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            postDelegate();
        }

        private final void postDelegate() {
            LoadDelegate delegate = new LoadDelegate(this);
            synchronized (this.postedDelegates) {
                this.postedDelegates.add(delegate);
            }
            this.lastPostMs = System.currentTimeMillis();
            LoaderExecutor.INSTANCE.getInstance().execute(delegate);
        }

        public final boolean redriveIfStale(long nowMs) {
            if (this.loadRan || getIsCompleted() || getIsCancelled() || nowMs - this.lastPostMs < REDRIVE_STALE_MS) {
                return false;
            }
            postDelegate();
            return true;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void completeRequest(AnimationData result) {
            this.cache.onAssetLoadSettled(getParams$app_debug(), this);
            super.completeRequest(result);
        }

        @Override // java.lang.Runnable
        public void run() {
            if (getIsCancelled() || !this.loadClaim.compareAndSet(false, true)) {
                return;
            }
            this.loadRan = true;
            AnimationData animationData = null;
            try {
                AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
                if (assetManager != null) {
                    InputStream inputStreamOpen = assetManager.open("anims/" + this.assetName);
                    try {
                        InputStream input = inputStreamOpen;
                        UUID params$app_debug = getParams$app_debug();
                        Intrinsics.checkNotNull(input);
                        AnimationData data = new AnimationData(params$app_debug, input);
                        animationData = data;
                        if (data.getAnimPriority() >= 6) {
                            Debug.Printf("Animation: priority %d loaded from asset %s", Integer.valueOf(data.getAnimPriority()), this.assetName);
                        }
                        Unit unit = Unit.INSTANCE;
                        CloseableKt.closeFinally(inputStreamOpen, null);
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(inputStreamOpen, th);
                            throw th2;
                        }
                    }
                }
            } catch (Throwable e) {
                Debug.Warning(e);
            }
            completeRequest(animationData);
        }
    }

    /* JADX INFO: compiled from: AnimationCache.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0010\u0003\n\u0000\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u00012\b\u0012\u0004\u0012\u00020\u00050\u00042\u00020\u0006B!\u0012\u0006\u0010\u0007\u001a\u00020\u0002\u0012\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\t¢\u0006\u0002\u0010\nJ\b\u0010\u000e\u001a\u00020\u000fH\u0016J\u0012\u0010\u0010\u001a\u00020\u000f2\b\u0010\u0011\u001a\u0004\u0018\u00010\u0003H\u0016J\b\u0010\u0012\u001a\u00020\u000fH\u0016J\u0010\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\u0005H\u0016J\u0010\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0017H\u0016R\u001c\u0010\u000b\u001a\u0010\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u0005\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$DownloadRequest;", "Lcom/lumiyaviewer/lumiya/res/ResourceRequest;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/render/avatar/AnimationData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "uuid", "manager", "Lcom/lumiyaviewer/lumiya/res/ResourceManager;", "(Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/res/ResourceManager;)V", "assetSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "cancelRequest", "", "completeRequest", "result", "execute", "onData", "data", "onError", "error", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class DownloadRequest extends ResourceRequest<UUID, AnimationData> implements Subscription.OnData<AssetData>, Subscription.OnError {
        private Subscription<AssetKey, AssetData> assetSubscription;
        final /* synthetic */ AnimationCache this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DownloadRequest(AnimationCache this$0, UUID uuid, ResourceManager<UUID, AnimationData> manager) {
            super(uuid, manager);
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(manager, "manager");
            this.this$0 = this$0;
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void cancelRequest() {
            Subscription<AssetKey, AssetData> subscription = this.assetSubscription;
            if (subscription != null) {
                subscription.unsubscribe();
            }
            super.cancelRequest();
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void completeRequest(AnimationData result) {
            Subscription<AssetKey, AssetData> subscription = this.assetSubscription;
            if (subscription != null) {
                subscription.unsubscribe();
            }
            super.completeRequest(result);
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceRequest
        public void execute() {
            AssetResponseCacher cacher = (AssetResponseCacher) this.this$0.assetResponseCacher.get();
            if (cacher != null) {
                this.assetSubscription = cacher.pool.subscribe(AssetKey.INSTANCE.createAssetKey(null, null, getParams$app_debug(), 20), AnimDeliveryExecutor.INSTANCE, this, this);
            } else {
                completeRequest((AnimationData) null);
            }
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public void onData(AssetData data) {
            Intrinsics.checkNotNullParameter(data, "data");
            if (data.getData() == null || data.getStatus() != 1) {
                completeRequest((AnimationData) null);
                return;
            }
            AnimationData animationData = null;
            try {
                ByteArrayInputStream input = new ByteArrayInputStream(data.getData());
                animationData = new AnimationData(getParams$app_debug(), input);
                input.close();
            } catch (IOException e) {
                Debug.Warning(e);
            }
            completeRequest(animationData);
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
        public void onError(Throwable error) {
            Intrinsics.checkNotNullParameter(error, "error");
            completeRequest((AnimationData) null);
        }
    }

    /* JADX INFO: compiled from: AnimationCache.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÂ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$InstanceHolder;", "", "()V", "Instance", "Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class InstanceHolder {
        public static final InstanceHolder INSTANCE = new InstanceHolder();
        public static final AnimationCache Instance = new AnimationCache(null);

        private InstanceHolder() {
        }
    }

    /* JADX INFO: compiled from: AnimationCache.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache$Companion;", "", "()V", "STRONG_PARSED_MAX_ENTRIES", "", "getInstance", "Lcom/lumiyaviewer/lumiya/res/anim/AnimationCache;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final AnimationCache getInstance() {
            return InstanceHolder.Instance;
        }
    }

    public void CompleteRequest(UUID params, AnimationData result, Set<? extends ResourceConsumer> consumers) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(consumers, "consumers");
        if (result != null) {
            this.strongParsedResults.put(params, result);
        }
        super.CompleteRequest(params, result, consumers);
    }

    protected ResourceRequest<UUID, AnimationData> CreateNewRequest(UUID params, ResourceManager<UUID, AnimationData> manager) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(manager, "manager");
        String text = params.toString();
        Intrinsics.checkNotNullExpressionValue(text, "toString(...)");
        if (this.assetAnimations.contains(text)) {
            AssetLoadRequest request = new AssetLoadRequest(params, manager, text, this);
            this.pendingAssetLoads.put(params, request);
            return request;
        }
        return new DownloadRequest(this, params, manager);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceMemoryCache, com.lumiyaviewer.lumiya.res.ResourceManager
    public void RequestResource(UUID params, ResourceConsumer consumer) {
        Intrinsics.checkNotNullParameter(params, "params");
        Intrinsics.checkNotNullParameter(consumer, "consumer");
        AnimationData strongHit = this.strongParsedResults.get(params);
        if (strongHit != null) {
            consumer.OnResourceReady(strongHit, false);
            return;
        }
        super.RequestResource(params, consumer);
        AssetLoadRequest assetLoadRequest = this.pendingAssetLoads.get(params);
        if (assetLoadRequest != null) {
            assetLoadRequest.redriveIfStale(System.currentTimeMillis());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onAssetLoadSettled(UUID params, AssetLoadRequest request) {
        this.pendingAssetLoads.remove(params, request);
    }

    public final void setAssetResponseCacher(AssetResponseCacher cacher) {
        this.assetResponseCacher.set(cacher);
    }
}
