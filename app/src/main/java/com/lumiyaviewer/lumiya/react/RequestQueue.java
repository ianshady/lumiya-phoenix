package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;

/* JADX INFO: compiled from: RequestQueue.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\bf\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003J\u000f\u0010\u0004\u001a\u0004\u0018\u00018\u0000H&¢\u0006\u0002\u0010\u0005J\u0014\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0007H&J\u0015\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00028\u0000H&¢\u0006\u0002\u0010\u000bJ\u000f\u0010\f\u001a\u0004\u0018\u00018\u0000H&¢\u0006\u0002\u0010\u0005¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestQueue;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/RequestSource;", "getNextRequest", "()Ljava/lang/Object;", "getResultHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "returnRequest", "", "key", "(Ljava/lang/Object;)V", "waitForRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface RequestQueue<K, T> extends RequestSource<K, T> {
    K getNextRequest();

    ResultHandler<K, T> getResultHandler();

    void returnRequest(K key);

    K waitForRequest() throws InterruptedException;
}
