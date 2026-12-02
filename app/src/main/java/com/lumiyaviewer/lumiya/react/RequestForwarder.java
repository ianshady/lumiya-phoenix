package com.lumiyaviewer.lumiya.react;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RequestForwarder.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\t\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u0002*\u0004\b\u0002\u0010\u0003*\u0004\b\u0003\u0010\u00042\b\u0012\u0004\u0012\u0002H\u00010\u0005:\u0001 B7\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0007\u0012\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00028\u0002\u0012\u0004\u0012\u00028\u00030\t\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b¢\u0006\u0002\u0010\fJ\u0015\u0010\u0014\u001a\u00028\u00022\u0006\u0010\u0015\u001a\u00028\u0000H$¢\u0006\u0002\u0010\u0016J\u0015\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0015\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0019J\u0015\u0010\u001a\u001a\u00020\u00182\u0006\u0010\u0015\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0019J\u0013\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u0015\u001a\u00028\u0000¢\u0006\u0002\u0010\u0019J\u0017\u0010\u001c\u001a\u00028\u00012\b\u0010\u001d\u001a\u0004\u0018\u00018\u0003H$¢\u0006\u0002\u0010\u0016J\u001d\u0010\u001e\u001a\u00020\u00182\u0006\u0010\u0015\u001a\u00028\u00002\b\u0010\u001d\u001a\u0004\u0018\u00018\u0003¢\u0006\u0002\u0010\u001fR\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00028\u0002\u0012\u0004\u0012\u00028\u00030\tX\u0082\u0004¢\u0006\u0002\n\u0000R6\u0010\u0011\u001a*\u0012\u0004\u0012\u00028\u0000\u0012 \u0012\u001e0\u0013R\u001a\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0012\u0004\u0012\u00028\u0002\u0012\u0004\u0012\u00028\u00030\u00000\u0012X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestForwarder;", "Kup", "Tup", "Kdown", "Tdown", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "requestSource", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "subscribable", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "executor", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/react/RequestSource;Lcom/lumiyaviewer/lumiya/react/Subscribable;Ljava/util/concurrent/Executor;)V", "lock", "", "resultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "subscriptions", "", "Lcom/lumiyaviewer/lumiya/react/RequestForwarder$DownstreamSubscription;", "getDownstreamKey", "key", "(Ljava/lang/Object;)Ljava/lang/Object;", "onRequest", "", "(Ljava/lang/Object;)V", "onRequestCancelled", "processRequestInternal", "processResult", "data", "processResultInternal", "(Ljava/lang/Object;Ljava/lang/Object;)V", "DownstreamSubscription", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class RequestForwarder<Kup, Tup, Kdown, Tdown> implements RequestHandler<Kup> {
    private final Executor executor;
    private final Object lock;
    private final ResultHandler<Kup, Tup> resultHandler;
    private final Subscribable<Kdown, Tdown> subscribable;
    private final Map<Kup, RequestForwarder<Kup, Tup, Kdown, Tdown>.DownstreamSubscription> subscriptions;

    protected abstract Kdown getDownstreamKey(Kup key);

    protected abstract Tup processResult(Tdown data);

    public RequestForwarder(RequestSource<Kup, Tup> requestSource, Subscribable<Kdown, Tdown> subscribable, Executor executor) {
        Intrinsics.checkNotNullParameter(requestSource, "requestSource");
        Intrinsics.checkNotNullParameter(subscribable, "subscribable");
        this.subscribable = subscribable;
        this.executor = executor;
        this.resultHandler = requestSource.attachRequestHandler(this);
        this.lock = new Object();
        this.subscriptions = new HashMap();
    }

    /* JADX INFO: compiled from: RequestForwarder.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0002\b\u0002\b\u0086\u0004\u0018\u00002\b\u0012\u0004\u0012\u00028\u00030\u00012\u00020\u00022\u00020\u0003B\u0017\b\u0000\u0012\u0006\u0010\u0004\u001a\u00028\u0000\u0012\u0006\u0010\u0005\u001a\u00028\u0002¢\u0006\u0002\u0010\u0006J\u0015\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00028\u0003H\u0016¢\u0006\u0002\u0010\u000fJ\u0010\u0010\u0010\u001a\u00020\r2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\b\u0010\u0013\u001a\u00020\rH\u0016R\u0013\u0010\u0004\u001a\u00028\u0000¢\u0006\n\n\u0002\u0010\t\u001a\u0004\b\u0007\u0010\bR\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00028\u0002\u0012\u0004\u0012\u00028\u00030\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestForwarder$DownstreamSubscription;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "Lcom/lumiyaviewer/lumiya/react/UnsubscribableOne;", "key", "downstreamKey", "(Lcom/lumiyaviewer/lumiya/react/RequestForwarder;Ljava/lang/Object;Ljava/lang/Object;)V", "getKey", "()Ljava/lang/Object;", "Ljava/lang/Object;", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "onData", "", "data", "(Ljava/lang/Object;)V", "onError", "error", "", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class DownstreamSubscription implements Subscription.OnData<Tdown>, Subscription.OnError, UnsubscribableOne {
        private final Kup key;
        private final Subscription<Kdown, Tdown> subscription;

        public DownstreamSubscription(Kup kup, Kdown kdown) {
            this.key = kup;
            this.subscription = ((RequestForwarder) RequestForwarder.this).subscribable.subscribe(kdown, ((RequestForwarder) RequestForwarder.this).executor, this, this);
        }

        public final Kup getKey() {
            return this.key;
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public void onData(final Tdown data) {
            Executor exec = ((RequestForwarder) RequestForwarder.this).executor;
            if (exec != null) {
                final RequestForwarder<Kup, Tup, Kdown, Tdown> requestForwarder = RequestForwarder.this;
                exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestForwarder$DownstreamSubscription$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        RequestForwarder.DownstreamSubscription.onData$lambda$0(requestForwarder, RequestForwarder.DownstreamSubscription.this, data);
                    }
                });
            } else {
                RequestForwarder.this.processResultInternal(this.key, data);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onData$lambda$0(RequestForwarder this$0, RequestForwarder.DownstreamSubscription this$1, Object $data) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            this$0.processResultInternal(this$1.key, $data);
        }

        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
        public void onError(Throwable error) {
            Intrinsics.checkNotNullParameter(error, "error");
            ((RequestForwarder) RequestForwarder.this).resultHandler.onResultError(this.key, error);
        }

        @Override // com.lumiyaviewer.lumiya.react.UnsubscribableOne
        public void unsubscribe() {
            this.subscription.unsubscribe();
        }
    }

    public final void processRequestInternal(Kup key) {
        Object old;
        RequestForwarder<Kup, Tup, Kdown, Tdown>.DownstreamSubscription downstreamSubscription = new DownstreamSubscription(key, getDownstreamKey(key));
        synchronized (this.lock) {
            old = this.subscriptions.put(key, downstreamSubscription);
            Unit unit = Unit.INSTANCE;
        }
        RequestForwarder<Kup, Tup, Kdown, Tdown>.DownstreamSubscription downstreamSubscription2 = (DownstreamSubscription) old;
        if (downstreamSubscription2 != null) {
            downstreamSubscription2.unsubscribe();
        }
    }

    public final void processResultInternal(Kup key, Tdown data) {
        this.resultHandler.onResultData(key, processResult(data));
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequest(final Kup key) {
        Executor exec = this.executor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.RequestForwarder$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    RequestForwarder.onRequest$lambda$1(RequestForwarder.this, key);
                }
            });
        } else {
            processRequestInternal(key);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onRequest$lambda$1(RequestForwarder this$0, Object $key) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.processRequestInternal($key);
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestHandler
    public void onRequestCancelled(Kup key) {
        Object remove;
        synchronized (this.lock) {
            remove = this.subscriptions.remove(key);
            Unit unit = Unit.INSTANCE;
        }
        RequestForwarder<Kup, Tup, Kdown, Tdown>.DownstreamSubscription downstreamSubscription = (DownstreamSubscription) remove;
        if (downstreamSubscription != null) {
            downstreamSubscription.unsubscribe();
        }
    }
}
