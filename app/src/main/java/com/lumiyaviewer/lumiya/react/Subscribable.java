package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.concurrent.Executor;
import kotlin.Metadata;

/* JADX INFO: compiled from: Subscribable.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\bf\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003J/\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00052\u0006\u0010\u0006\u001a\u00028\u00002\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00028\u00010\bH&¢\u0006\u0002\u0010\tJ9\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00052\u0006\u0010\u0006\u001a\u00028\u00002\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00028\u00010\b2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH&¢\u0006\u0002\u0010\fJ9\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00052\u0006\u0010\u0006\u001a\u00028\u00002\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00028\u00010\bH&¢\u0006\u0002\u0010\u000fJC\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00052\u0006\u0010\u0006\u001a\u00028\u00002\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00028\u00010\b2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH&¢\u0006\u0002\u0010\u0010¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/Subscribable;", "K", ExifInterface.GPS_DIRECTION_TRUE, "", "subscribe", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "key", "onData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "onError", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "(Ljava/lang/Object;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "executor", "Ljava/util/concurrent/Executor;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "(Ljava/lang/Object;Ljava/util/concurrent/Executor;Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;)Lcom/lumiyaviewer/lumiya/react/Subscription;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface Subscribable<K, T> {
    Subscription<K, T> subscribe(K key, Subscription.OnData<T> onData);

    Subscription<K, T> subscribe(K key, Subscription.OnData<T> onData, Subscription.OnError onError);

    Subscription<K, T> subscribe(K key, Executor executor, Subscription.OnData<T> onData);

    Subscription<K, T> subscribe(K key, Executor executor, Subscription.OnData<T> onData, Subscription.OnError onError);
}
