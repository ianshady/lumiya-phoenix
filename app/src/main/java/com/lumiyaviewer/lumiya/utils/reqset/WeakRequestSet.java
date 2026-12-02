package com.lumiyaviewer.lumiya.utils.reqset;

import androidx.exifinterface.media.ExifInterface;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WeakRequestSet.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0001\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J \u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\b\u00028\u00002\u0006\u0010\f\u001a\u00020\u0002ø\u0001\u0000¢\u0006\u0002\u0010\rJ\u0018\u0010\u000e\u001a\u00020\u000f2\b\u0010\u000b\u001a\u0004\b\u00028\u0000ø\u0001\u0000¢\u0006\u0002\u0010\u0010J\r\u0010\u0011\u001a\u0004\u0018\u00018\u0000¢\u0006\u0002\u0010\u0012R\u000e\u0010\u0004\u001a\u00020\u0002X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\u0005\u001a\u001a\u0012\u0004\u0012\u00028\u0000\u0012\u0010\u0012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00020\b0\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000\u0082\u0002\u0004\n\u0002\b9¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/reqset/WeakRequestSet;", ExifInterface.GPS_DIRECTION_TRUE, "", "()V", "lock", "requests", "", "", "Ljava/lang/ref/WeakReference;", "addRequest", "", "key", "requester", "(Ljava/lang/Object;Ljava/lang/Object;)Z", "completeRequest", "", "(Ljava/lang/Object;)V", "getRequest", "()Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WeakRequestSet<T> {
    private final Map<T, Set<WeakReference<Object>>> requests = new HashMap();
    private final Object lock = new Object();

    public final boolean addRequest(T key, Object requester) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(requester, "requester");
        synchronized (this.lock) {
            Set<WeakReference<Object>> set = this.requests.get(key);
            if (set == null) {
                HashSet newSet = new HashSet();
                newSet.add(new WeakReference(requester));
                this.requests.put(key, newSet);
                return true;
            }
            Iterator<WeakReference<Object>> it = set.iterator();
            boolean alreadyPresent = false;
            while (it.hasNext()) {
                Object obj = it.next().get();
                if (obj == null) {
                    it.remove();
                } else if (obj == requester) {
                    alreadyPresent = true;
                }
            }
            if (alreadyPresent) {
                return false;
            }
            set.add(new WeakReference<>(requester));
            return true;
        }
    }

    public final void completeRequest(T key) {
        Intrinsics.checkNotNullParameter(key, "key");
        synchronized (this.lock) {
            Set<WeakReference<Object>> setRemove = this.requests.remove(key);
            if (setRemove == null) {
                return;
            }
            Unit unit = Unit.INSTANCE;
            Iterator<WeakReference<Object>> it = setRemove.iterator();
            while (it.hasNext()) {
                Object obj = it.next().get();
                if (obj != null && (obj instanceof RequestCompleteListener)) {
                    ((RequestCompleteListener) obj).onRequestComplete(key);
                }
            }
        }
    }

    public final T getRequest() {
        synchronized (this.lock) {
            Iterator<Map.Entry<T, Set<WeakReference<Object>>>> it = this.requests.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<T, Set<WeakReference<Object>>> next = it.next();
                Iterator<WeakReference<Object>> it2 = next.getValue().iterator();
                while (it2.hasNext()) {
                    if (it2.next().get() == null) {
                        it2.remove();
                    }
                }
                if (!next.getValue().isEmpty()) {
                    return next.getKey();
                }
                it.remove();
            }
            return null;
        }
    }
}
