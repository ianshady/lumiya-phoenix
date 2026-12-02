package com.lumiyaviewer.lumiya.react;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AsyncCancellableRequestHandler.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\u001b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00028\u00000\u0002¢\u0006\u0002\u0010\u0006J\u0015\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u000fJ\u0015\u0010\u0010\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u000fR\u001e\u0010\u0007\u001a\u0012\u0012\u0004\u0012\u00028\u0000\u0012\b\u0012\u0006\u0012\u0002\b\u00030\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00028\u00000\u0002X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/AsyncCancellableRequestHandler;", "K", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "executor", "Ljava/util/concurrent/ExecutorService;", "baseHandler", "(Ljava/util/concurrent/ExecutorService;Lcom/lumiyaviewer/lumiya/react/RequestHandler;)V", "activeRequests", "", "Ljava/util/concurrent/Future;", "lock", "", "onRequest", "", "key", "(Ljava/lang/Object;)V", "onRequestCancelled", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AsyncCancellableRequestHandler<K> implements RequestHandler<K> {
    private final Map<K, Future<?>> activeRequests;
    private final RequestHandler<K> baseHandler;
    private final ExecutorService executor;
    private final Object lock;

    public AsyncCancellableRequestHandler(ExecutorService executor, RequestHandler<K> baseHandler) {
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(baseHandler, "baseHandler");
        this.executor = executor;
        this.baseHandler = baseHandler;
        this.activeRequests = new ConcurrentHashMap();
        this.lock = new Object();
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final K key) {
        synchronized (this.lock) {
            Map<K, Future<?>> map = this.activeRequests;
            Future<?> futureSubmit = this.executor.submit(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.AsyncCancellableRequestHandler$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AsyncCancellableRequestHandler.onRequest$lambda$2$lambda$1(AsyncCancellableRequestHandler.this, key);
                }
            });
            Intrinsics.checkNotNullExpressionValue(futureSubmit, "submit(...)");
            map.put(key, futureSubmit);
            Unit unit = Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$2$lambda$1(AsyncCancellableRequestHandler this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            this$0.baseHandler.onRequest($key);
            synchronized (this$0.lock) {
                this$0.activeRequests.remove($key);
            }
        } catch (Throwable th) {
            synchronized (this$0.lock) {
                this$0.activeRequests.remove($key);
                throw th;
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(K key) {
        synchronized (this.lock) {
            Future<?> futureRemove = this.activeRequests.remove(key);
            if (futureRemove != null) {
                Boolean.valueOf(futureRemove.cancel(true));
            }
        }
    }
}
