package com.lumiyaviewer.lumiya.slproto.users;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.CachedResponse;
import com.lumiyaviewer.lumiya.dao.DaoManager;
import com.lumiyaviewer.lumiya.dao.DaoSession;
import com.lumiyaviewer.lumiya.data.repository.CachedResponseRepositoryAdapter;
import com.lumiyaviewer.lumiya.data.room.LumiyaRoomDatabase;
import com.lumiyaviewer.lumiya.react.RateLimitRequestHandler;
import com.lumiyaviewer.lumiya.react.Refreshable;
import com.lumiyaviewer.lumiya.react.RequestProcessor;
import com.lumiyaviewer.lumiya.react.RequestSource;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.SubscriptionPool;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ResponseCacher.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0007\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B\u001f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0013\u0010\u0013\u001a\u00020\t2\u0006\u0010\u0014\u001a\u00028\u0000¢\u0006\u0002\u0010\u0015J\u0012\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0017J\u0012\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0019J\u0017\u0010\u001a\u001a\u0004\u0018\u00018\u00012\u0006\u0010\u001b\u001a\u00020\u001cH$¢\u0006\u0002\u0010\u001dJ\u0015\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00028\u0000H\u0002¢\u0006\u0002\u0010!J\u0015\u0010\"\u001a\u00020\u001f2\u0006\u0010 \u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010!J\u0017\u0010#\u001a\u0004\u0018\u00010\u001c2\u0006\u0010$\u001a\u00028\u0001H$¢\u0006\u0002\u0010%R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0012X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/ResponseCacher;", "KeyType", "MessageType", "Lcom/lumiyaviewer/lumiya/react/Refreshable;", "daoSession", "Lcom/lumiyaviewer/lumiya/dao/DaoSession;", "executor", "Ljava/util/concurrent/Executor;", "str", "", "(Lcom/lumiyaviewer/lumiya/dao/DaoSession;Ljava/util/concurrent/Executor;Ljava/lang/String;)V", "cacheExecutor", "cachedResponseRepository", "Lcom/lumiyaviewer/lumiya/data/repository/CachedResponseRepositoryAdapter;", "keyPrefix", "pool", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RateLimitRequestHandler;", "getKeyString", "keytype", "(Ljava/lang/Object;)Ljava/lang/String;", "getPool", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "getRequestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "loadCached", "bytes", "", "([B)Ljava/lang/Object;", "onCacheInvalidate", "", "key", "(Ljava/lang/Object;)V", "requestUpdate", "storeCached", "messagetype", "(Ljava/lang/Object;)[B", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ResponseCacher<KeyType, MessageType> implements Refreshable<KeyType> {
    private final Executor cacheExecutor;
    private final CachedResponseRepositoryAdapter cachedResponseRepository;
    private final String keyPrefix;
    private final SubscriptionPool<KeyType, MessageType> pool;
    private final RateLimitRequestHandler<KeyType, MessageType> requestHandler;

    protected abstract MessageType loadCached(byte[] bytes);

    protected abstract byte[] storeCached(MessageType messagetype);

    public ResponseCacher(DaoSession daoSession, Executor executor, String str) {
        Intrinsics.checkNotNullParameter(daoSession, "daoSession");
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(str, "str");
        this.pool = new SubscriptionPool<>(null, 1, null);
        this.cacheExecutor = executor;
        LumiyaRoomDatabase roomDb = DaoManager.getRoomDatabase(daoSession);
        this.cachedResponseRepository = new CachedResponseRepositoryAdapter(daoSession.getCachedResponseDao(), roomDb != null ? roomDb.cachedResponseDao() : null);
        this.keyPrefix = str;
        this.pool.setCacheInvalidateHandler(new Refreshable() { // from class: com.lumiyaviewer.lumiya.slproto.users.ResponseCacher$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Refreshable
            public final void requestUpdate(Object obj) {
                ResponseCacher._init_$lambda$0(ResponseCacher.this, obj);
            }
        }, executor);
        this.requestHandler = new RateLimitRequestHandler<>(new CacheRequestProcessor(executor, str));
    }

    private final class CacheRequestProcessor extends RequestProcessor<KeyType, MessageType, MessageType> {
        final /* synthetic */ String $str;

        CacheRequestProcessor(Executor executor, String str) {
            super(ResponseCacher.this.pool, executor);
            this.$str = str;
        }

            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            protected boolean isRequestComplete(KeyType key, MessageType result) {
                CachedResponse cached = ((ResponseCacher) ResponseCacher.this).cachedResponseRepository.load(ResponseCacher.this.getKeyString(key));
                return (cached == null || cached.getMustRevalidate()) ? false : true;
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            protected MessageType processRequest(KeyType key) {
                CachedResponse load = ((ResponseCacher) ResponseCacher.this).cachedResponseRepository.load(ResponseCacher.this.getKeyString(key));
                if (load == null || load.getData() == null) {
                    return null;
                }
                ResponseCacher<KeyType, MessageType> responseCacher = ResponseCacher.this;
                byte[] data = load.getData();
                Intrinsics.checkNotNull(data);
                MessageType messagetypeLoadCached = responseCacher.loadCached(data);
                Debug.Printf("%s: returning cached response for key %s (%s)", this.$str, String.valueOf(key), messagetypeLoadCached);
                return messagetypeLoadCached;
            }

            @Override // com.lumiyaviewer.lumiya.react.RequestProcessor
            protected MessageType processResult(KeyType key, MessageType data) {
                Debug.Printf("%s: saving cached data for key %s", this.$str, String.valueOf(key));
                if (data != null) {
                    ((ResponseCacher) ResponseCacher.this).cachedResponseRepository.insertOrReplace(new CachedResponse(ResponseCacher.this.getKeyString(key), ResponseCacher.this.storeCached(data), false));
                }
                return data;
            }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ResponseCacher this$0, Object key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onCacheInvalidate(key);
    }

    private final void onCacheInvalidate(KeyType key) {
        CachedResponse load = this.cachedResponseRepository.load(getKeyString(key));
        if (load != null) {
            load.setMustRevalidate(true);
            this.cachedResponseRepository.update(load);
        }
    }

    public final String getKeyString(KeyType keytype) {
        return this.keyPrefix + ':' + keytype;
    }

    public final Subscribable<KeyType, MessageType> getPool() {
        return this.pool;
    }

    public final RequestSource<KeyType, MessageType> getRequestSource() {
        return this.requestHandler;
    }

    @Override // com.lumiyaviewer.lumiya.react.Refreshable
    public void requestUpdate(KeyType key) {
        this.pool.requestUpdate(key);
    }
}
