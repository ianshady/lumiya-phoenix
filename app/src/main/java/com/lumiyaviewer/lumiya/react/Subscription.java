package com.lumiyaviewer.lumiya.react;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.exifinterface.media.ExifInterface;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Subscription.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0002\b\u0007\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003:\u0003#$%Ba\b\u0000\u0012\u0006\u0010\u0004\u001a\u00028\u0000\u0012\u0012\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00028\u00010\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f\u0012\u001a\u0010\r\u001a\u0016\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0000\u0018\u00010\u000e¢\u0006\u0002\u0010\u000fJ\u0017\u0010\t\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00028\u0001H\u0000¢\u0006\u0004\b\u001c\u0010\u001dJ\u0015\u0010\u000b\u001a\u00020\u001a2\u0006\u0010\u001e\u001a\u00020\u001fH\u0000¢\u0006\u0002\b J\b\u0010!\u001a\u00020\u001aH\u0016J\u0006\u0010\"\u001a\u00020\u001aR\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0013\u0010\u0004\u001a\u00028\u0000¢\u0006\n\n\u0002\u0010\u0012\u001a\u0004\b\u0010\u0010\u0011R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00028\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0017X\u0080\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006&"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/Subscription;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/RefreshableOne;", "key", "subscriptionPool", "Lcom/lumiyaviewer/lumiya/react/Unsubscribable;", "executor", "Ljava/util/concurrent/Executor;", "onData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "onError", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "referenceQueue", "Ljava/lang/ref/ReferenceQueue;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Unsubscribable;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;Ljava/lang/ref/ReferenceQueue;)V", "getKey", "()Ljava/lang/Object;", "Ljava/lang/Object;", "pendingDeliveries", "", "Ljava/lang/Runnable;", TypedValues.Custom.S_REFERENCE, "Lcom/lumiyaviewer/lumiya/react/Subscription$SubscriptionReference;", "getReference$app_debug", "()Lcom/lumiyaviewer/lumiya/react/Subscription$SubscriptionReference;", "", "data", "onData$app_debug", "(Ljava/lang/Object;)V", "error", "", "onError$app_debug", "requestRefresh", "unsubscribe", "OnData", "OnError", "SubscriptionReference", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Subscription<K, T> implements RefreshableOne {
    private final Executor executor;
    private final K key;
    private final OnData<T> onData;
    private final OnError onError;
    private final Set<Runnable> pendingDeliveries;
    private final SubscriptionReference<K, T> reference;
    private final Unsubscribable<K, T> subscriptionPool;

    /* JADX INFO: compiled from: Subscription.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\bæ\u0080\u0001\u0018\u0000*\u0004\b\u0002\u0010\u00012\u00020\u0002J\u0015\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00028\u0002H&¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", ExifInterface.GPS_DIRECTION_TRUE, "", "onData", "", "data", "(Ljava/lang/Object;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnData<T> {
        void onData(T data);
    }

    /* JADX INFO: compiled from: Subscription.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0003\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "", "onError", "", "error", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnError {
        void onError(Throwable error);
    }

    public Subscription(K k, Unsubscribable<K, T> subscriptionPool, Executor executor, OnData<T> onData, OnError onError, ReferenceQueue<Subscription<K, T>> referenceQueue) {
        Intrinsics.checkNotNullParameter(subscriptionPool, "subscriptionPool");
        Intrinsics.checkNotNullParameter(onData, "onData");
        this.key = k;
        this.subscriptionPool = subscriptionPool;
        this.executor = executor;
        this.onData = onData;
        this.onError = onError;
        this.reference = new SubscriptionReference<>(this, referenceQueue);
        Set<Runnable> setSynchronizedSet = Collections.synchronizedSet(new HashSet());
        Intrinsics.checkNotNullExpressionValue(setSynchronizedSet, "synchronizedSet(...)");
        this.pendingDeliveries = setSynchronizedSet;
    }

    public final K getKey() {
        return this.key;
    }

    /* JADX INFO: compiled from: Subscription.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u0000*\u0004\b\u0002\u0010\u0001*\u0004\b\u0003\u0010\u00022\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00040\u0003B7\u0012\u0012\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0002\u0012\u0004\u0012\u00028\u00030\u0004\u0012\u001c\u0010\u0006\u001a\u0018\u0012\u0012\b\u0000\u0012\u000e\u0012\u0004\u0012\u00028\u0002\u0012\u0004\u0012\u00028\u00030\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bR\u0013\u0010\t\u001a\u00028\u0002¢\u0006\n\n\u0002\u0010\f\u001a\u0004\b\n\u0010\u000b¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/Subscription$SubscriptionReference;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "subscription", "referenceQueue", "Ljava/lang/ref/ReferenceQueue;", "(Lcom/lumiyaviewer/lumiya/react/Subscription;Ljava/lang/ref/ReferenceQueue;)V", "key", "getKey", "()Ljava/lang/Object;", "Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class SubscriptionReference<K, T> extends WeakReference<Subscription<K, T>> {
        private final K key;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SubscriptionReference(Subscription<K, T> subscription, ReferenceQueue<? super Subscription<K, T>> referenceQueue) {
            super(subscription, referenceQueue);
            Intrinsics.checkNotNullParameter(subscription, "subscription");
            this.key = subscription.getKey();
        }

        public final K getKey() {
            return this.key;
        }
    }

    public final SubscriptionReference<K, T> getReference$app_debug() {
        return this.reference;
    }

    public final void onData$app_debug(final T data) {
        Executor exec = this.executor;
        if (exec != null) {
            Runnable runnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.react.Subscription$onData$delivery$1

                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ((Subscription) Subscription.this).onData.onData(data);
                    } finally {
                        ((Subscription) Subscription.this).pendingDeliveries.remove(this);
                    }
                }
            };
            this.pendingDeliveries.add(runnable);
            exec.execute(runnable);
            return;
        }
        this.onData.onData(data);
    }

    public final void onError$app_debug(final Throwable error) {
        Intrinsics.checkNotNullParameter(error, "error");
        final OnError handler = this.onError;
        if (handler == null) {
            return;
        }
        Executor exec = this.executor;
        if (exec != null) {
            Runnable runnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.react.Subscription$onError$delivery$1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        handler.onError(error);
                    } finally {
                        Subscription.this.pendingDeliveries.remove(this);
                    }
                }
            };
            this.pendingDeliveries.add(runnable);
            exec.execute(runnable);
            return;
        }
        handler.onError(error);
    }

    @Override // com.lumiyaviewer.lumiya.react.RefreshableOne
    public void requestRefresh() {
        Unsubscribable<K, T> unsubscribable = this.subscriptionPool;
        if (unsubscribable instanceof Refreshable) {
            ((Refreshable) unsubscribable).requestUpdate(this.key);
        }
    }

    public final void unsubscribe() {
        this.subscriptionPool.unsubscribe(this);
    }
}
