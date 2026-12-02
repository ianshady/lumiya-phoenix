package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;

/* JADX INFO: compiled from: RequestSource.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003J\"\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00028\u00000\u0007H&J\u0016\u0010\b\u001a\u00020\t2\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00028\u00000\u0007H&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/RequestSource;", "K", ExifInterface.GPS_DIRECTION_TRUE, "", "attachRequestHandler", "Lcom/lumiyaviewer/lumiya/react/ResultHandler;", "requestHandler", "Lcom/lumiyaviewer/lumiya/react/RequestHandler;", "detachRequestHandler", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface RequestSource<K, T> {
    ResultHandler<K, T> attachRequestHandler(RequestHandler<K> requestHandler);

    void detachRequestHandler(RequestHandler<K> requestHandler);
}
