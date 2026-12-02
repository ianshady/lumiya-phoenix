package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SubscriptionPoolUncached.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004J/\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\u0006\u0010\u0007\u001a\u00028\u00002\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00010\tH\u0016¢\u0006\u0002\u0010\nJ9\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\u0006\u0010\u0007\u001a\u00028\u00002\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00010\t2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0016¢\u0006\u0002\u0010\rJ9\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\u0006\u0010\u0007\u001a\u00028\u00002\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00010\tH\u0016¢\u0006\u0002\u0010\u0010JC\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00062\u0006\u0010\u0007\u001a\u00028\u00002\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\f\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00010\t2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0016¢\u0006\u0002\u0010\u0011¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionPoolUncached;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/Subscribable;", "()V", "subscribe", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "key", "onData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "onError", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "executor", "Ljava/util/concurrent/Executor;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SubscriptionPoolUncached<K, T> implements Subscribable<K, T> {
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
        Intrinsics.checkNotNull(null, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.react.Subscription<K of com.lumiyaviewer.lumiya.react.SubscriptionPoolUncached, T of com.lumiyaviewer.lumiya.react.SubscriptionPoolUncached>");
        return null;
    }
}
