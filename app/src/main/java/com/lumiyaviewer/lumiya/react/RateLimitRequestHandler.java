package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import com.lumiyaviewer.lumiya.Debug;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RateLimitRequestHandler.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010#\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010%\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\f\n\u0002\u0010\u0003\n\u0002\b\u0005\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\b\u0012\u0004\u0012\u0002H\u00010\u00032\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00042\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00052\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0006B\u0019\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0005¢\u0006\u0002\u0010\bJ\"\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00028\u00000\u0003H\u0016J\u0016\u0010\u0018\u001a\u00020\u00192\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00028\u00000\u0003H\u0016J\u000f\u0010\u001a\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010\u001bJ\u0014\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006H\u0016J\u0015\u0010\u001d\u001a\u00020\u00192\u0006\u0010\u001e\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u001fJ\u0015\u0010 \u001a\u00020\u00192\u0006\u0010\u001e\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u001fJ\u001d\u0010!\u001a\u00020\u00192\u0006\u0010\u001e\u001a\u00028\u00002\u0006\u0010\"\u001a\u00028\u0001H\u0016¢\u0006\u0002\u0010#J\u001d\u0010$\u001a\u00020\u00192\u0006\u0010\u001e\u001a\u00028\u00002\u0006\u0010%\u001a\u00020&H\u0016¢\u0006\u0002\u0010'J\u0015\u0010(\u001a\u00020\u00192\u0006\u0010\u001e\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u001fJ\b\u0010)\u001a\u00020\u0019H\u0002J\u000f\u0010*\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010\u001bR\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00028\u00000\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0011\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00020\u00130\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RateLimitRequestHandler;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "Lcom/lumiyaviewer/lumiya/react/RequestQueue;", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "requestSource", "(Lcom/lumiyaviewer/lumiya/react/RequestSource;)V", "cancellable", "", "lock", "", "maxInFlight", "", "pendingRequests", "", "requestHandler", "requestTimeout", "", "requestsInFlight", "", "resultHandler", "attachRequestHandler", "detachRequestHandler", "", "getNextRequest", "()Ljava/lang/Object;", "getResultHandler", "onRequest", "key", "(Ljava/lang/Object;)V", "onRequestCancelled", "onResultData", "data", "(Ljava/lang/Object;Ljava/lang/Object;)V", "onResultError", "error", "", "(Ljava/lang/Object;Ljava/lang/Throwable;)V", "returnRequest", "runPendingRequests", "waitForRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RateLimitRequestHandler<K, T> implements RequestHandler<K>, RequestQueue<K, T>, RequestSource<K, T>, ResultHandler<K, T> {
    private boolean cancellable;
    private final Object lock;
    private int maxInFlight;
    private final Set<K> pendingRequests;
    private RequestHandler<K> requestHandler;
    private long requestTimeout;
    private final Map<K, Long> requestsInFlight;
    private final ResultHandler<K, T> resultHandler;

    public RateLimitRequestHandler(RequestSource<K, T> requestSource) {
        Intrinsics.checkNotNullParameter(requestSource, "requestSource");
        this.resultHandler = requestSource.attachRequestHandler(this);
        this.lock = new Object();
        this.pendingRequests = new HashSet();
        this.requestsInFlight = new HashMap();
        this.maxInFlight = Integer.MAX_VALUE;
        this.requestTimeout = Long.MAX_VALUE;
    }

    private final void runPendingRequests() {
        synchronized (this.lock) {
            Debug.Printf("UserPic: RateLimitHandler: pending count %d, in flight %d", Integer.valueOf(this.pendingRequests.size()), Integer.valueOf(this.requestsInFlight.size()));
            RequestHandler handler = this.requestHandler;
            if (handler != null) {
                long currentTimeMillis = System.currentTimeMillis();
                if (this.requestsInFlight.size() >= this.maxInFlight && this.requestTimeout != Long.MAX_VALUE) {
                    Iterator<Map.Entry<K, Long>> it = this.requestsInFlight.entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry<K, Long> next = it.next();
                        if (currentTimeMillis >= next.getValue().longValue() + this.requestTimeout) {
                            K key = next.getKey();
                            it.remove();
                            if (this.cancellable) {
                                handler.onRequestCancelled(key);
                            }
                            this.pendingRequests.remove(key);
                        }
                    }
                }
                if (this.requestsInFlight.size() < this.maxInFlight) {
                    Iterator<K> it2 = this.pendingRequests.iterator();
                    if (it2.hasNext()) {
                        K next2 = it2.next();
                        it2.remove();
                        this.requestsInFlight.put(next2, Long.valueOf(currentTimeMillis));
                        handler.onRequest(next2);
                    }
                }
            }
            if (!this.pendingRequests.isEmpty()) {
                Object obj = this.lock;
                Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
                obj.notifyAll();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestSource
    public ResultHandler<K, T> attachRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        synchronized (this.lock) {
            if (this.requestHandler != requestHandler) {
                if (this.requestHandler != null) {
                    this.requestHandler = null;
                    this.pendingRequests.addAll(this.requestsInFlight.keySet());
                    this.requestsInFlight.clear();
                }
                this.requestHandler = requestHandler;
                if (requestHandler instanceof RequestHandlerLimits) {
                    this.cancellable = ((RequestHandlerLimits) requestHandler).isRequestCancellable();
                    this.maxInFlight = ((RequestHandlerLimits) requestHandler).getMaxRequestsInFlight();
                    this.requestTimeout = ((RequestHandlerLimits) requestHandler).getRequestTimeout();
                } else {
                    this.cancellable = true;
                    this.maxInFlight = Integer.MAX_VALUE;
                    this.requestTimeout = Long.MAX_VALUE;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        runPendingRequests();
        return this;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestSource
    public void detachRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        synchronized (this.lock) {
            if (this.requestHandler == requestHandler) {
                this.requestHandler = null;
                this.pendingRequests.addAll(this.requestsInFlight.keySet());
                this.requestsInFlight.clear();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestQueue
    public K getNextRequest() {
        synchronized (this.lock) {
            Iterator<K> it = this.pendingRequests.iterator();
            if (it.hasNext()) {
                K next = it.next();
                it.remove();
                this.requestsInFlight.put(next, Long.valueOf(System.currentTimeMillis()));
                return next;
            }
            Unit unit = Unit.INSTANCE;
            return null;
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestQueue
    public ResultHandler<K, T> getResultHandler() {
        return this;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(K key) {
        Debug.Printf("UserPic: RateLimitHandler: new for %s", String.valueOf(key));
        synchronized (this.lock) {
            this.pendingRequests.add(key);
        }
        runPendingRequests();
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(K key) {
        Debug.Printf("UserPic: RateLimitHandler: cancelled for %s", String.valueOf(key));
        synchronized (this.lock) {
            this.pendingRequests.remove(key);
            RequestHandler<K> requestHandler = this.requestHandler;
            if (requestHandler != null && this.cancellable && this.requestsInFlight.remove(key) != null) {
                requestHandler.onRequestCancelled(key);
            }
            Unit unit = Unit.INSTANCE;
        }
        runPendingRequests();
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultData(K key, T data) {
        synchronized (this.lock) {
            this.pendingRequests.remove(key);
            this.requestsInFlight.remove(key);
        }
        this.resultHandler.onResultData(key, data);
        runPendingRequests();
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultError(K key, Throwable error) {
        Intrinsics.checkNotNullParameter(error, "error");
        synchronized (this.lock) {
            this.pendingRequests.remove(key);
            this.requestsInFlight.remove(key);
        }
        this.resultHandler.onResultError(key, error);
        runPendingRequests();
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestQueue
    public void returnRequest(K key) {
        synchronized (this.lock) {
            if (this.requestsInFlight.remove(key) != null) {
                this.pendingRequests.add(key);
            }
            Unit unit = Unit.INSTANCE;
        }
        runPendingRequests();
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestQueue
    public K waitForRequest() throws InterruptedException {
        synchronized (this.lock) {
            while (true) {
                Iterator<K> it = this.pendingRequests.iterator();
                if (it.hasNext()) {
                    K next = it.next();
                    it.remove();
                    this.requestsInFlight.put(next, Long.valueOf(System.currentTimeMillis()));
                    return next;
                } else {
                    Object obj = this.lock;
                    Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
                    obj.wait();
                }
            }
        }
    }
}
