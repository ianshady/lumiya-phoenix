package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SubscriptionGenericDataPool.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0003\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b&\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00032\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0004B\u0005¢\u0006\u0002\u0010\u0005J#\u0010\n\u001a\u0010\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00028\u0000H$¢\u0006\u0002\u0010\rJ!\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u000b2\u0006\u0010\f\u001a\u00028\u0000H$¢\u0006\u0002\u0010\rJ5\u0010\u000f\u001a\u00020\u00102\u0012\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00122\b\u0010\u0013\u001a\u0004\u0018\u00018\u00012\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0002¢\u0006\u0002\u0010\u0016J\u001c\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00002\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u001d\u0010\u0018\u001a\u00020\u00102\u0006\u0010\f\u001a\u00028\u00002\b\u0010\u0013\u001a\u0004\u0018\u00018\u0001¢\u0006\u0002\u0010\u0019J'\u0010\u0018\u001a\u00020\u00102\u0006\u0010\f\u001a\u00028\u00002\b\u0010\u0013\u001a\u0004\u0018\u00018\u00012\b\u0010\u0014\u001a\u0004\u0018\u00010\u0015¢\u0006\u0002\u0010\u001aJ\u001b\u0010\u001b\u001a\u00020\u00102\u0006\u0010\f\u001a\u00028\u00002\u0006\u0010\u0014\u001a\u00020\u0015¢\u0006\u0002\u0010\u001cJ/\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00122\u0006\u0010\f\u001a\u00028\u00002\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00028\u00010\u001fH\u0016¢\u0006\u0002\u0010 J9\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00122\u0006\u0010\f\u001a\u00028\u00002\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00028\u00010\u001f2\b\u0010!\u001a\u0004\u0018\u00010\"H\u0016¢\u0006\u0002\u0010#J9\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00122\u0006\u0010\f\u001a\u00028\u00002\b\u0010$\u001a\u0004\u0018\u00010%2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00028\u00010\u001fH\u0016¢\u0006\u0002\u0010&JC\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00122\u0006\u0010\f\u001a\u00028\u00002\b\u0010$\u001a\u0004\u0018\u00010%2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00028\u00010\u001f2\b\u0010!\u001a\u0004\u0018\u00010\"H\u0016¢\u0006\u0002\u0010'J\u001c\u0010(\u001a\u00020\u00102\u0012\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0012H\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006)"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionGenericDataPool;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "Lcom/lumiyaviewer/lumiya/react/Unsubscribable;", "()V", "canContainNulls", "", "lock", "", "getExistingSubscriptions", "Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "key", "(Ljava/lang/Object;)Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "getSubscriptions", "invokeSubscription", "", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "data", "error", "", "(Lcom/lumiyaviewer/lumiya/react/Subscription;Ljava/lang/Object;Ljava/lang/Throwable;)V", "setCanContainNulls", "setData", "(Ljava/lang/Object;Ljava/lang/Object;)V", "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Throwable;)V", "setError", "(Ljava/lang/Object;Ljava/lang/Throwable;)V", "subscribe", "onData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "onError", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "executor", "Ljava/util/concurrent/Executor;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "unsubscribe", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SubscriptionGenericDataPool<K, T> implements Subscribable<K, T>, Unsubscribable<K, T> {
    private boolean canContainNulls;
    private final Object lock = new Object();

    protected abstract SubscriptionList<K, T> getExistingSubscriptions(K key);

    protected abstract SubscriptionList<K, T> getSubscriptions(K key);

    private final void invokeSubscription(Subscription<K, T> subscription, T data, Throwable error) {
        if (error != null) {
            subscription.onError$app_debug(error);
        } else if (data != null || this.canContainNulls) {
            subscription.onData$app_debug(data);
        }
    }

    public SubscriptionGenericDataPool<K, T> setCanContainNulls(boolean canContainNulls) {
        this.canContainNulls = canContainNulls;
        return this;
    }

    public final void setData(K key, T data) {
        setData(key, data, null);
    }

    public final void setData(K key, T data, Throwable error) {
        List<Subscription<K, T>> subscriptions;
        synchronized (this.lock) {
            SubscriptionList<K, T> subscriptions2 = getSubscriptions(key);
            if (error != null) {
                subscriptions2.setError(error);
            } else {
                subscriptions2.setData(data);
            }
            subscriptions = subscriptions2.getSubscriptions(true);
            Unit unit = Unit.INSTANCE;
        }
        if (subscriptions != null) {
            Iterator<Subscription<K, T>> it = subscriptions.iterator();
            while (it.hasNext()) {
                invokeSubscription(it.next(), data, error);
            }
        }
    }

    public final void setError(K key, Throwable error) {
        Intrinsics.checkNotNullParameter(error, "error");
        setData(key, null, error);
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
        Throwable lastError;
        T data;
        Intrinsics.checkNotNullParameter(onData, "onData");
        Subscription<K, T> subscription = new Subscription<>(key, this, executor, onData, onError, null);
        synchronized (this.lock) {
            SubscriptionList<K, T> subscriptions = getSubscriptions(key);
            subscriptions.addSubscription(subscription);
            lastError = subscriptions.getLastError();
            data = subscriptions.getData();
            Unit unit = Unit.INSTANCE;
        }
        invokeSubscription(subscription, data, lastError);
        return subscription;
    }

    @Override // com.lumiyaviewer.lumiya.react.Unsubscribable
    public void unsubscribe(Subscription<K, T> subscription) {
        Intrinsics.checkNotNullParameter(subscription, "subscription");
        K key = subscription.getKey();
        synchronized (this.lock) {
            SubscriptionList<K, T> existingSubscriptions = getExistingSubscriptions(key);
            if (existingSubscriptions != null) {
                existingSubscriptions.removeSubscription(subscription);
                Unit unit = Unit.INSTANCE;
            }
        }
    }
}
