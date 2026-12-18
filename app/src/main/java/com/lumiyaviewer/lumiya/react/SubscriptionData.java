package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable;
import java.util.Collection;
import java.util.LinkedList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SubscriptionData.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000r\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0003\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0007\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\b\u0012\u0004\u0012\u0002H\u00020\u00032\u00020\u00042\u00020\u00052\u00020\u00062\u00020\u0007:\u00014B/\b\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\t\u0012\u0010\b\u0002\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\fJ\u0010\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\u001aH\u0016J\u0006\u0010#\u001a\u00020!J\u000b\u0010$\u001a\u00028\u0001¢\u0006\u0002\u0010%J\r\u0010&\u001a\u0004\u0018\u00018\u0001¢\u0006\u0002\u0010%J\b\u0010'\u001a\u0004\u0018\u00010\u0010J\b\u0010(\u001a\u00020)H\u0016J\u0006\u0010*\u001a\u00020\u0014J\b\u0010+\u001a\u00020!H\u0002J\u0015\u0010\n\u001a\u00020!2\u0006\u0010\r\u001a\u00028\u0001H\u0016¢\u0006\u0002\u0010,J\u0010\u0010\u000b\u001a\u00020!2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010-\u001a\u00020!H\u0016J'\u0010.\u001a\u00020!2\u0012\u0010/\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001002\u0006\u00101\u001a\u00028\u0000¢\u0006\u0002\u00102J\b\u00103\u001a\u00020!H\u0016R\u0012\u0010\r\u001a\u0004\u0018\u00018\u0001X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u000eR\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0013\u001a\u00020\u00148F¢\u0006\u0006\u001a\u0004\b\u0013\u0010\u0015R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u001d\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u001f0\u001eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00065"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable;", "Lcom/lumiyaviewer/lumiya/react/RefreshableOne;", "Lcom/lumiyaviewer/lumiya/react/UnsubscribableOne;", "executor", "Ljava/util/concurrent/Executor;", "onData", "onError", "(Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)V", "data", "Ljava/lang/Object;", "error", "", "inLoadableListeners", "Ljava/util/concurrent/atomic/AtomicBoolean;", "isSubscribed", "", "()Z", "listenersInvokeAgain", "Ljava/util/concurrent/atomic/AtomicInteger;", "loadableStatusListeners", "Ljava/util/LinkedList;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$LoadableStatusListener;", "lock", "", "subscription", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "addLoadableStatusListener", "", "listener", "assertHasData", "get", "()Ljava/lang/Object;", "getData", "getError", "getLoadableStatus", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/Loadable$Status;", "hasData", "invokeLoadableListeners", "(Ljava/lang/Object;)V", "requestRefresh", "subscribe", "subscribable", "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "key", "(Lcom/lumiyaviewer/lumiya/react/Subscribable;Ljava/lang/Object;)V", "unsubscribe", "DataNotReadyException", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SubscriptionData<K, T> implements Subscription.OnData<T>, Subscription.OnError, Loadable, RefreshableOne, UnsubscribableOne {
    private T data;
    private Throwable error;
    private final Executor executor;
    private final AtomicBoolean inLoadableListeners;
    private final AtomicInteger listenersInvokeAgain;
    private final LinkedList<Loadable.LoadableStatusListener> loadableStatusListeners;
    private final Object lock;
    private final Subscription.OnData<T> onData;
    private final Subscription.OnError onError;
    private final AtomicReference<Subscription<K, T>> subscription;

    public SubscriptionData(Executor executor) {
        this(executor, null, null, 6, null);
    }

    public SubscriptionData(Executor executor, Subscription.OnData<T> onData) {
        this(executor, onData, null, 4, null);
    }

    public SubscriptionData(Executor executor, Subscription.OnData<T> onData, Subscription.OnError onError) {
        this.executor = executor;
        this.onData = onData;
        this.onError = onError;
        this.lock = new Object();
        this.subscription = new AtomicReference<>();
        this.loadableStatusListeners = new LinkedList<>();
        this.inLoadableListeners = new AtomicBoolean(false);
        this.listenersInvokeAgain = new AtomicInteger(0);
    }

    public /* synthetic */ SubscriptionData(Executor executor, Subscription.OnData onData, Subscription.OnError onError, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(executor, (i & 2) != 0 ? null : onData, (i & 4) != 0 ? null : onError);
    }

    /* JADX INFO: compiled from: SubscriptionData.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0003\n\u0002\b\u0002\u0018\u00002\u00060\u0001j\u0002`\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u0017\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\b¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionData$DataNotReadyException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "message", "", "(Ljava/lang/String;)V", "cause", "", "(Ljava/lang/String;Ljava/lang/Throwable;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class DataNotReadyException extends Exception {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DataNotReadyException(String message) {
            super(message);
            Intrinsics.checkNotNullParameter(message, "message");
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DataNotReadyException(String message, Throwable cause) {
            super(message, cause);
            Intrinsics.checkNotNullParameter(message, "message");
            Intrinsics.checkNotNullParameter(cause, "cause");
        }
    }

    private final void invokeLoadableListeners() {
        ImmutableList immutableListCopyOf;
        if (this.inLoadableListeners.getAndSet(true)) {
            this.listenersInvokeAgain.incrementAndGet();
            return;
        }
        // Build 9.59: a throwing listener must not kill
        // delivery forever. On 9.58 a DaoException from
        // the search fragment escaped this loop with
        // inLoadableListeners still true, so every later
        // invoke took the coalesce branch and no listener
        // ever fired again. Isolate each listener (the
        // rest of the round still runs), reset the flag
        // in finally, and rethrow the first failure so
        // callers keep the old error visibility.
        RuntimeException firstFailure = null;
        try {
            do {
                synchronized (this.lock) {
                    immutableListCopyOf = ImmutableList.copyOf((Collection) this.loadableStatusListeners);
                    Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
                    Unit unit = Unit.INSTANCE;
                }
                UnmodifiableIterator it = immutableListCopyOf.iterator();
                while (it.hasNext()) {
                    Loadable.LoadableStatusListener listener = (Loadable.LoadableStatusListener) it.next();
                    try {
                        listener.onLoadableStatusChange(this, getLoadableStatus());
                    } catch (RuntimeException e) {
                        if (firstFailure == null) {
                            firstFailure = e;
                        }
                    }
                }
            } while (this.listenersInvokeAgain.getAndSet(0) != 0);
        } finally {
            this.listenersInvokeAgain.set(0);
            this.inLoadableListeners.set(false);
        }
        if (firstFailure != null) {
            throw firstFailure;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable
    public void addLoadableStatusListener(Loadable.LoadableStatusListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        synchronized (this.lock) {
            this.loadableStatusListeners.add(listener);
        }
    }

    public final void assertHasData() throws DataNotReadyException {
        get();
    }

    public final T get() throws DataNotReadyException {
        T t;
        synchronized (this.lock) {
            t = this.data;
            if (t == null) {
                Throwable e = this.error;
                if (e != null) {
                    String message = e.getMessage();
                    if (message == null) {
                        message = "";
                    }
                    throw new DataNotReadyException(message, e);
                }
                throw new DataNotReadyException("Data not ready");
            }
        }
        return t;
    }

    public final T getData() {
        T t;
        synchronized (this.lock) {
            t = this.data;
        }
        return t;
    }

    public final Throwable getError() {
        return this.error;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.Loadable
    public Loadable.Status getLoadableStatus() {
        if (this.subscription.get() == null) {
            return Loadable.Status.Idle;
        }
        if (this.error != null) {
            return Loadable.Status.Error;
        }
        return this.data != null ? Loadable.Status.Loaded : Loadable.Status.Loading;
    }

    public final boolean hasData() {
        boolean z;
        synchronized (this.lock) {
            z = this.data != null;
        }
        return z;
    }

    public final boolean isSubscribed() {
        return this.subscription.get() != null;
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
    public void onData(T data) {
        synchronized (this.lock) {
            this.data = data;
            this.error = null;
            Unit unit = Unit.INSTANCE;
        }
        Subscription.OnData<T> onData = this.onData;
        if (onData != null) {
            onData.onData(data);
        }
        invokeLoadableListeners();
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
    public void onError(Throwable error) {
        Intrinsics.checkNotNullParameter(error, "error");
        synchronized (this.lock) {
            this.data = null;
            this.error = error;
            Unit unit = Unit.INSTANCE;
        }
        Subscription.OnError onError = this.onError;
        if (onError != null) {
            onError.onError(error);
        }
        invokeLoadableListeners();
    }

    @Override // com.lumiyaviewer.lumiya.react.RefreshableOne
    public void requestRefresh() {
        Subscription<K, T> subscription = this.subscription.get();
        if (subscription != null) {
            subscription.requestRefresh();
        }
    }

    public final void subscribe(Subscribable<K, T> subscribable, K key) {
        Intrinsics.checkNotNullParameter(subscribable, "subscribable");
        Subscription<K, T> andSet = this.subscription.getAndSet(null);
        if (andSet != null) {
            andSet.unsubscribe();
            synchronized (this.lock) {
                this.data = null;
                this.error = null;
                Unit unit = Unit.INSTANCE;
            }
        }
        this.subscription.set(subscribable.subscribe(key, this.executor, this, this));
        invokeLoadableListeners();
    }

    @Override // com.lumiyaviewer.lumiya.react.UnsubscribableOne
    public void unsubscribe() {
        Subscription<K, T> andSet = this.subscription.getAndSet(null);
        if (andSet != null) {
            andSet.unsubscribe();
        }
        synchronized (this.lock) {
            this.data = null;
            this.error = null;
            Unit unit = Unit.INSTANCE;
        }
        invokeLoadableListeners();
    }
}
