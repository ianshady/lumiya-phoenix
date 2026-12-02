package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;

/* JADX INFO: compiled from: ResultHandler.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\u0003\n\u0002\b\u0002\bf\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003J\u001d\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00028\u00002\u0006\u0010\u0007\u001a\u00028\u0001H&¢\u0006\u0002\u0010\bJ\u001d\u0010\t\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00028\u00002\u0006\u0010\n\u001a\u00020\u000bH&¢\u0006\u0002\u0010\f¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "K", ExifInterface.GPS_DIRECTION_TRUE, "", "onResultData", "", "key", "data", "(Ljava/lang/Object;Ljava/lang/Object;)V", "onResultError", "error", "", "(Ljava/lang/Object;Ljava/lang/Throwable;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface ResultHandler<K, T> {
    void onResultData(K key, T data);

    void onResultError(K key, Throwable error);
}
