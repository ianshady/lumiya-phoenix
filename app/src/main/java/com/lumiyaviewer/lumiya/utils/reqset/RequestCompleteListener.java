package com.lumiyaviewer.lumiya.utils.reqset;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;

/* JADX INFO: compiled from: RequestCompleteListener.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\bæ\u0080\u0001\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002J\u0015\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00028\u0000H&¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/reqset/RequestCompleteListener;", ExifInterface.GPS_DIRECTION_TRUE, "", "onRequestComplete", "", "result", "(Ljava/lang/Object;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface RequestCompleteListener<T> {
    void onRequestComplete(T result);
}
