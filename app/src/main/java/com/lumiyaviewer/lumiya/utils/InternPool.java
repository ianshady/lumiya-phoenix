package com.lumiyaviewer.lumiya.utils;

import androidx.exifinterface.media.ExifInterface;
import com.google.vr.cardboard.VrSettingsProviderContract;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.Metadata;

/* JADX INFO: compiled from: InternPool.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u0013\u0010\u0007\u001a\u00028\u00002\u0006\u0010\b\u001a\u00028\u0000¢\u0006\u0002\u0010\tR \u0010\u0004\u001a\u0014\u0012\u0004\u0012\u00028\u0000\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/InternPool;", ExifInterface.GPS_DIRECTION_TRUE, "", "()V", "pool", "Ljava/util/WeakHashMap;", "Ljava/lang/ref/WeakReference;", "intern", VrSettingsProviderContract.SETTING_VALUE_KEY, "(Ljava/lang/Object;)Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InternPool<T> {
    private final WeakHashMap<T, WeakReference<T>> pool = new WeakHashMap<>();

    public final synchronized T intern(T value) {
        T t;
        WeakReference<T> weakReference = this.pool.get(value);
        if (weakReference != null && (t = weakReference.get()) != null) {
            return t;
        }
        Object it = this.pool;
        ((Map) it).put(value, new WeakReference<>(value));
        return value;
    }
}
