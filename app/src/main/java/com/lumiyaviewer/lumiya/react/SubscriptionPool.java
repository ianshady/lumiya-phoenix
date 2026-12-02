package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.base.Predicate;
import com.lumiyaviewer.lumiya.Debug;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SubscriptionPool.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u0086\u0001\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0003\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00032\b\u0012\u0004\u0012\u0002H\u00010\u00042\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00052\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00062\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0007:\u0001AB\u0019\b\u0007\u0012\u0010\b\u0002\u0010\b\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\t¢\u0006\u0002\u0010\nJ\"\u0010\u001b\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00052\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00000\tH\u0016J\b\u0010\u001c\u001a\u00020\u001dH\u0002J\u0016\u0010\u001e\u001a\u00020\u001d2\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00000\tH\u0016J\u001c\u0010\u001f\u001a\u00020\u001d2\u0012\u0010 \u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010!H\u0002J\u001d\u0010\"\u001a\u00020\u001d2\u0006\u0010#\u001a\u00028\u00002\u0006\u0010$\u001a\u00028\u0001H\u0016¢\u0006\u0002\u0010%J\u001d\u0010&\u001a\u00020\u001d2\u0006\u0010#\u001a\u00028\u00002\u0006\u0010'\u001a\u00020(H\u0016¢\u0006\u0002\u0010)J\u0015\u0010*\u001a\u00020\u001d2\u0006\u0010#\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010+J\u0006\u0010,\u001a\u00020\u001dJ\u0014\u0010-\u001a\u00020\u001d2\f\u0010.\u001a\b\u0012\u0004\u0012\u00028\u00000/J*\u00100\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00002\f\u00101\u001a\b\u0012\u0004\u0012\u00028\u00000\u00042\b\u00102\u001a\u0004\u0018\u00010\fJ*\u00103\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00002\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00028\u00010\u00102\b\u00102\u001a\u0004\u0018\u00010\fJ\u001a\u00104\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00002\u0006\u0010\u0019\u001a\u00020\u001aJ/\u00105\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00182\u0006\u0010#\u001a\u00028\u00002\f\u00106\u001a\b\u0012\u0004\u0012\u00028\u000107H\u0016¢\u0006\u0002\u00108J9\u00105\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00182\u0006\u0010#\u001a\u00028\u00002\f\u00106\u001a\b\u0012\u0004\u0012\u00028\u0001072\b\u00109\u001a\u0004\u0018\u00010:H\u0016¢\u0006\u0002\u0010;J9\u00105\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00182\u0006\u0010#\u001a\u00028\u00002\b\u00102\u001a\u0004\u0018\u00010\f2\f\u00106\u001a\b\u0012\u0004\u0012\u00028\u000107H\u0016¢\u0006\u0002\u0010<JC\u00105\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00182\u0006\u0010#\u001a\u00028\u00002\b\u00102\u001a\u0004\u0018\u00010\f2\f\u00106\u001a\b\u0012\u0004\u0012\u00028\u0001072\b\u00109\u001a\u0004\u0018\u00010:H\u0016¢\u0006\u0002\u0010=J\u001c\u0010>\u001a\u00020\u001d2\u0012\u0010?\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0018H\u0016J \u0010@\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00002\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00000\tR\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\r\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000f\u001a\n\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R&\u0010\u0011\u001a\u001a\u0012\u0004\u0012\u00028\u0000\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00130\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0016\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00180\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006B"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionPool;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/Unsubscribable;", "Lcom/lumiyaviewer/lumiya/react/Refreshable;", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "(Lcom/lumiyaviewer/lumiya/react/RequestHandler;)V", "cacheInvalidateExecutor", "Ljava/util/concurrent/Executor;", "cacheInvalidateHandler", "disposeExecutor", "disposeHandler", "Lcom/lumiyaviewer/lumiya/react/DisposeHandler;", "entries", "", "Lcom/lumiyaviewer/lumiya/react/SubscriptionPool$SubscriptionRequestedList;", "lock", "", "refQueue", "Ljava/lang/ref/ReferenceQueue;", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "requestOnce", "", "attachRequestHandler", "collectReferences", "", "detachRequestHandler", "disposeOldData", "subscriptionList", "Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "onResultData", "key", "data", "(Ljava/lang/Object;Ljava/lang/Object;)V", "onResultError", "error", "", "(Ljava/lang/Object;Ljava/lang/Throwable;)V", "requestUpdate", "(Ljava/lang/Object;)V", "requestUpdateAll", "requestUpdateSome", "predicate", "Lcom/google/common/base/Predicate;", "setCacheInvalidateHandler", "refreshable", "executor", "setDisposeHandler", "setRequestOnce", "subscribe", "onData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "onError", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "unsubscribe", "subscription", "withRequestHandler", "SubscriptionRequestedList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SubscriptionPool<K, T> implements Unsubscribable<K, T>, Refreshable<K>, ResultHandler<K, T>, Subscribable<K, T>, RequestSource<K, T> {
    private Executor cacheInvalidateExecutor;
    private Refreshable<K> cacheInvalidateHandler;
    private Executor disposeExecutor;
    private DisposeHandler<T> disposeHandler;
    private final Map<K, SubscriptionRequestedList<K, T>> entries;
    private final Object lock;
    private final ReferenceQueue<Subscription<K, T>> refQueue;
    private RequestHandler<K> requestHandler;
    private boolean requestOnce;

    /* JADX WARN: Multi-variable type inference failed */
    public SubscriptionPool() {
        this(null, 1, null);
    }

    public SubscriptionPool(RequestHandler<K> requestHandler) {
        this.requestHandler = requestHandler;
        this.entries = new HashMap();
        this.lock = new Object();
        this.refQueue = new ReferenceQueue<>();
    }

    public /* synthetic */ SubscriptionPool(RequestHandler requestHandler, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? null : requestHandler);
    }

    /* JADX INFO: compiled from: SubscriptionPool.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0002\u0018\u0000*\u0004\b\u0002\u0010\u0001*\u0004\b\u0003\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004R\u001a\u0010\u0005\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\b\"\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionPool$SubscriptionRequestedList;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "()V", "requested", "", "getRequested", "()Z", "setRequested", "(Z)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SubscriptionRequestedList<K, T> extends SubscriptionList<K, T> {
        private boolean requested;

        public final boolean getRequested() {
            return this.requested;
        }

        public final void setRequested(boolean z) {
            this.requested = z;
        }
    }

    private final void collectReferences() {
        Subscription.SubscriptionReference<?, ?> subscriptionReference;
        Object key;
        while (true) {
            Reference<? extends Subscription<K, T>> referencePoll = this.refQueue.poll();
            if (referencePoll != null) {
                if ((referencePoll instanceof Subscription.SubscriptionReference) && (key = (subscriptionReference = (Subscription.SubscriptionReference) referencePoll).getKey()) != null) {
                    Debug.Printf("UserPic: collecting reference for %s", key.toString());
                    synchronized (this.lock) {
                        SubscriptionRequestedList<K, T> subscriptionRequestedList = this.entries.get(key);
                        if (subscriptionRequestedList != null) {
                            subscriptionRequestedList.removeByReference(subscriptionReference);
                            if (subscriptionRequestedList.isEmpty()) {
                                this.entries.remove(key);
                                RequestHandler<K> requestHandler = this.requestHandler;
                                if (requestHandler != null) {
                                    requestHandler.onRequestCancelled((K) key);
                                }
                                disposeOldData(subscriptionRequestedList);
                            }
                        }
                        Unit unit = Unit.INSTANCE;
                    }
                }
            } else {
                synchronized (this.lock) {
                    Debug.Printf("UserPic: subscriptions = %d", Integer.valueOf(this.entries.size()));
                    Unit unit2 = Unit.INSTANCE;
                }
                return;
            }
        }
    }

    private final void disposeOldData(SubscriptionList<K, T> subscriptionList) {
        final T data;
        final DisposeHandler<T> disposeHandler = this.disposeHandler;
        if (disposeHandler == null || (data = subscriptionList.getData()) == null) {
            return;
        }
        Executor exec = this.disposeExecutor;
        if (exec != null) {
            exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.SubscriptionPool$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    SubscriptionPool.disposeOldData$lambda$2(disposeHandler, data);
                }
            });
        } else {
            disposeHandler.onDispose(data);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void disposeOldData$lambda$2(DisposeHandler handler, Object data) {
        Intrinsics.checkNotNullParameter(handler, "$handler");
        Intrinsics.checkNotNullParameter(data, "$data");
        handler.onDispose(data);
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestSource
    public ResultHandler<K, T> attachRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        synchronized (this.lock) {
            this.requestHandler = requestHandler;
            Unit unit = Unit.INSTANCE;
        }
        return this;
    }

    @Override // com.lumiyaviewer.lumiya.react.RequestSource
    public void detachRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        synchronized (this.lock) {
            if (this.requestHandler == requestHandler) {
                this.requestHandler = null;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultData(K key, T data) {
        List<Subscription<K, T>> subscriptions;
        collectReferences();
        synchronized (this.lock) {
            SubscriptionRequestedList<K, T> subscriptionRequestedList = this.entries.get(key);
            if (subscriptionRequestedList != null) {
                subscriptionRequestedList.setData(data);
                subscriptionRequestedList.setRequested(false);
                subscriptions = subscriptionRequestedList.getSubscriptions(false);
            } else {
                subscriptions = null;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (subscriptions != null) {
            Iterator<Subscription<K, T>> it = subscriptions.iterator();
            while (it.hasNext()) {
                it.next().onData$app_debug(data);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.ResultHandler
    public void onResultError(K key, Throwable error) {
        List<Subscription<K, T>> subscriptions;
        Intrinsics.checkNotNullParameter(error, "error");
        collectReferences();
        synchronized (this.lock) {
            SubscriptionRequestedList<K, T> subscriptionRequestedList = this.entries.get(key);
            if (subscriptionRequestedList != null) {
                subscriptionRequestedList.setError(error);
                subscriptionRequestedList.setRequested(false);
                subscriptions = subscriptionRequestedList.getSubscriptions(false);
            } else {
                subscriptions = null;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (subscriptions != null) {
            Iterator<Subscription<K, T>> it = subscriptions.iterator();
            while (it.hasNext()) {
                it.next().onError$app_debug(error);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.Refreshable
    public void requestUpdate(final K key) {
        synchronized (this.lock) {
            final Refreshable<K> refreshable = this.cacheInvalidateHandler;
            if (refreshable != null) {
                Executor exec = this.cacheInvalidateExecutor;
                if (exec != null) {
                    exec.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.react.SubscriptionPool$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            refreshable.requestUpdate(key);
                        }
                    });
                } else {
                    refreshable.requestUpdate(key);
                }
            }
            SubscriptionRequestedList<K, T> subscriptionRequestedList = this.entries.get(key);
            RequestHandler<K> requestHandler = this.requestHandler;
            if (subscriptionRequestedList != null && requestHandler != null) {
                if (requestHandler instanceof Refreshable) {
                    ((Refreshable) requestHandler).requestUpdate(key);
                } else if (!this.requestOnce || !subscriptionRequestedList.getRequested()) {
                    subscriptionRequestedList.setRequested(true);
                    requestHandler.onRequest(key);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void requestUpdateAll() {
        synchronized (this.lock) {
            for (Map.Entry<K, SubscriptionRequestedList<K, T>> entry : this.entries.entrySet()) {
                K key = entry.getKey();
                SubscriptionRequestedList<K, T> value = entry.getValue();
                RequestHandler<K> requestHandler = this.requestHandler;
                if (value != null && requestHandler != null && (!this.requestOnce || !value.getRequested())) {
                    value.setRequested(true);
                    requestHandler.onRequest(key);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void requestUpdateSome(Predicate<K> predicate) {
        Set set;
        Intrinsics.checkNotNullParameter(predicate, "predicate");
        RequestHandler<K> requestHandler = this.requestHandler;
        if (requestHandler == null) {
            return;
        }
        synchronized (this.lock) {
            Set hashSet = null;
            for (Map.Entry<K, SubscriptionRequestedList<K, T>> entry : this.entries.entrySet()) {
                K key = entry.getKey();
                SubscriptionRequestedList<K, T> value = entry.getValue();
                if (value != null && predicate.apply(key) && (!this.requestOnce || !value.getRequested())) {
                    value.setRequested(true);
                    if (hashSet == null) {
                        hashSet = new HashSet();
                    }
                    hashSet.add(key);
                }
            }
            set = hashSet;
            Unit unit = Unit.INSTANCE;
        }
        if (set != null) {
            Iterator it = set.iterator();
            while (it.hasNext()) {
                requestHandler.onRequest((K) it.next());
            }
        }
    }

    public final SubscriptionPool<K, T> setCacheInvalidateHandler(Refreshable<K> refreshable, Executor executor) {
        Intrinsics.checkNotNullParameter(refreshable, "refreshable");
        this.cacheInvalidateHandler = refreshable;
        this.cacheInvalidateExecutor = executor;
        return this;
    }

    public final SubscriptionPool<K, T> setDisposeHandler(DisposeHandler<T> disposeHandler, Executor executor) {
        Intrinsics.checkNotNullParameter(disposeHandler, "disposeHandler");
        this.disposeHandler = disposeHandler;
        this.disposeExecutor = executor;
        return this;
    }

    public final SubscriptionPool<K, T> setRequestOnce(boolean requestOnce) {
        this.requestOnce = requestOnce;
        return this;
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscribable
    public Subscription<K, T> subscribe(K key, Subscription.OnData<T> onData) {
        Intrinsics.checkNotNullParameter(onData, "onData");
        return subscribe(key, null, onData, null);
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscribable
    public Subscription<K, T> subscribe(K key, Subscription.OnData<T> onData, Subscription.OnError onError) {
        Intrinsics.checkNotNullParameter(onData, "onData");
        return subscribe(key, null, onData, onError);
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscribable
    public Subscription<K, T> subscribe(K key, Executor executor, Subscription.OnData<T> onData) {
        Intrinsics.checkNotNullParameter(onData, "onData");
        return subscribe(key, executor, onData, null);
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscribable
    public Subscription<K, T> subscribe(K key, Executor executor, Subscription.OnData<T> onData, Subscription.OnError onError) {
        Intrinsics.checkNotNullParameter(onData, "onData");
        Subscription<K, T> subscription = new Subscription<>(key, this, executor, onData, onError, this.refQueue);
        synchronized (this.lock) {
            boolean z = false;
            SubscriptionRequestedList subscriptionRequestedList = (SubscriptionRequestedList<K, T>) this.entries.get(key);
            SubscriptionRequestedList subscriptionRequestedList2 = subscriptionRequestedList;
            if (subscriptionRequestedList == null) {
                SubscriptionRequestedList subscriptionRequestedList3 = new SubscriptionRequestedList();
                this.entries.put(key, (SubscriptionRequestedList<K, T>) subscriptionRequestedList3);
                z = true;
                subscriptionRequestedList2 = subscriptionRequestedList3;
            }
            subscriptionRequestedList2.addSubscription(subscription);
            Throwable error = subscriptionRequestedList2.getLastError();
            if (error != null) {
                subscription.onError$app_debug(error);
            } else {
                T data = (T) subscriptionRequestedList2.getData();
                if (data != null) {
                    subscription.onData$app_debug(data);
                }
            }
            if (z && this.requestHandler != null) {
                subscriptionRequestedList2.setRequested(true);
                RequestHandler<K> requestHandler = this.requestHandler;
                Intrinsics.checkNotNull(requestHandler);
                requestHandler.onRequest(key);
            }
            Unit unit = Unit.INSTANCE;
        }
        collectReferences();
        return subscription;
    }

    @Override // com.lumiyaviewer.lumiya.react.Unsubscribable
    public void unsubscribe(Subscription<K, T> subscription) {
        Intrinsics.checkNotNullParameter(subscription, "subscription");
        K key = subscription.getKey();
        synchronized (this.lock) {
            SubscriptionRequestedList<K, T> subscriptionRequestedList = this.entries.get(key);
            if (subscriptionRequestedList != null) {
                subscriptionRequestedList.removeSubscription(subscription);
                if (subscriptionRequestedList.isEmpty()) {
                    this.entries.remove(key);
                    RequestHandler<K> requestHandler = this.requestHandler;
                    if (requestHandler != null) {
                        requestHandler.onRequestCancelled(key);
                    }
                    disposeOldData(subscriptionRequestedList);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        collectReferences();
    }

    public final SubscriptionPool<K, T> withRequestHandler(RequestHandler<K> requestHandler) {
        Intrinsics.checkNotNullParameter(requestHandler, "requestHandler");
        synchronized (this.lock) {
            this.requestHandler = requestHandler;
            Unit unit = Unit.INSTANCE;
        }
        return this;
    }
}
