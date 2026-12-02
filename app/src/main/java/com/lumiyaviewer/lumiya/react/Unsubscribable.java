package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;

/* JADX INFO: compiled from: Unsubscribable.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003J\u001c\u0010\u0004\u001a\u00020\u00052\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0007H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/Unsubscribable;", "K", ExifInterface.GPS_DIRECTION_TRUE, "", "unsubscribe", "", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface Unsubscribable<K, T> {
    void unsubscribe(Subscription<K, T> subscription);
}
