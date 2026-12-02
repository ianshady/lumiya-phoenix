package com.lumiyaviewer.lumiya.slproto.users.manager.assets;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.CachedAsset;
import com.lumiyaviewer.lumiya.dao.CachedAssetDao;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.react.RateLimitRequestHandler;
import com.lumiyaviewer.lumiya.react.Refreshable;
import com.lumiyaviewer.lumiya.react.RequestProcessor;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AssetResponseCacher.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00172\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0001\u0017B\u0017\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\u0012\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\f0\u0010J\u0012\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\f0\u0012J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0002H\u0002J\u0010\u0010\u0016\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0002H\u0016R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\f0\u000b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\f0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetResponseCacher;", "Lcom/lumiyaviewer/lumiya/react/Refreshable;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "executor", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/dao/DaoSession;Ljava/util/concurrent/Executor;)V", "cachedAssetDao", "Lcom/lumiyaviewer/lumiya/dao/CachedAssetDao;", "pool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RateLimitRequestHandler;", "getPool", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getRequestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "onCacheInvalidate", "", "assetKey", "requestUpdate", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class AssetResponseCacher implements Refreshable<AssetKey> {

    @Deprecated
    public static final int ASSET_STATUS_DONE = 1;
    private static final Companion Companion = new Companion(null);
    private final CachedAssetDao cachedAssetDao;
    public final SubscriptionPool<AssetKey, AssetData> pool;
    private final RateLimitRequestHandler<AssetKey, AssetData> requestHandler;

    /* JADX INFO: compiled from: AssetResponseCacher.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetResponseCacher$Companion;", "", "()V", "ASSET_STATUS_DONE", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public AssetResponseCacher(DaoSession daoSession, Executor executor) {
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(executor, "executor");
        this.pool = new SubscriptionPool<>(null, 1, null);
        this.cachedAssetDao = daoSession.getCachedAssetDao();
        this.pool.setCacheInvalidateHandler(new Refreshable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetResponseCacher$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Refreshable
            public final void requestUpdate(Object obj) {
                AssetResponseCacher._init_$lambda$0(AssetResponseCacher.this, (AssetKey) obj);
            }
        }, executor);
        this.requestHandler = new RateLimitRequestHandler<>(new AssetCacheRequestProcessor(executor));
    }

    private final class AssetCacheRequestProcessor extends RequestProcessor<AssetKey, AssetData, AssetData> {
        AssetCacheRequestProcessor(Executor executor) {
            super(AssetResponseCacher.this.pool, executor);
        }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public boolean isRequestComplete(AssetKey key, AssetData result) {
                Intrinsics.checkNotNullParameter(key, "key");
                CachedAsset cachedAsset = AssetResponseCacher.this.cachedAssetDao.load(key.toString());
                return (cachedAsset == null || cachedAsset.getMustRevalidate() || cachedAsset.getStatus() != 1) ? false : true;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public AssetData processRequest(AssetKey key) {
                Intrinsics.checkNotNullParameter(key, "key");
                CachedAsset load = AssetResponseCacher.this.cachedAssetDao.load(key.toString());
                if (load == null) {
                    Debug.Printf("AssetCache: no cached data for key %s", key);
                    return null;
                }
                AssetData assetData = new AssetData(load.getStatus(), load.getData());
                Debug.Printf("AssetCache: returning cached response for key %s", key);
                return assetData;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            public AssetData processResult(AssetKey key, AssetData data) {
                Intrinsics.checkNotNullParameter(key, "key");
                Intrinsics.checkNotNullParameter(data, "data");
                Debug.Printf("AssetCache: saving cached data for key %s", key.toString());
                AssetResponseCacher.this.cachedAssetDao.insertOrReplace(new CachedAsset(key.toString(), data.getStatus(), data.getData(), false));
                return data;
            }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(AssetResponseCacher this$0, AssetKey key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(key, "key");
        this$0.onCacheInvalidate(key);
    }

    public final Subscribable<AssetKey, AssetData> getPool() {
        return this.pool;
    }

    public final RequestSource<AssetKey, AssetData> getRequestSource() {
        return this.requestHandler;
    }

    private final void onCacheInvalidate(AssetKey assetKey) {
        CachedAsset load = this.cachedAssetDao.load(assetKey.toString());
        if (load != null) {
            load.setMustRevalidate(true);
            this.cachedAssetDao.update(load);
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.Refreshable
    public void requestUpdate(AssetKey assetKey) {
        Intrinsics.checkNotNullParameter(assetKey, "assetKey");
        this.pool.requestUpdate(assetKey);
    }
}
