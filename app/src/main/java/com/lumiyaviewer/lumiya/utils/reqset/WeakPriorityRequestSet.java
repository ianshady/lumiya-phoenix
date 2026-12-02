package com.lumiyaviewer.lumiya.utils.reqset;

import androidx.exifinterface.media.ExifInterface;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WeakPriorityRequestSet.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u000e\b\u0007\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0007J(\u0010\u0014\u001a\u00020\u00122\u0006\u0010\u0015\u001a\u00020\u000f2\b\u0010\u0016\u001a\u0004\b\u00028\u00002\u0006\u0010\u0017\u001a\u00020\u0002ø\u0001\u0000¢\u0006\u0002\u0010\u0018J\u0018\u0010\u0019\u001a\u00020\u00122\b\u0010\u0016\u001a\u0004\b\u00028\u0000ø\u0001\u0000¢\u0006\u0002\u0010\u001aJ\r\u0010\u001b\u001a\u0004\u0018\u00018\u0000¢\u0006\u0002\u0010\u001cJ\b\u0010\u001d\u001a\u00020\u0012H\u0002J\u000e\u0010\u001e\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0007J\u0006\u0010\u001f\u001a\u00020\u0012R\u001a\u0010\u0004\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00070\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n \f*\u0004\u0018\u00010\u000b0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\r\u001a\u0014\u0012\u0004\u0012\u00020\u000f\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u00100\u000eX\u0082\u0004¢\u0006\u0002\n\u0000\u0082\u0002\u0004\n\u0002\b9¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/reqset/WeakPriorityRequestSet;", ExifInterface.GPS_DIRECTION_TRUE, "", "()V", "listeners", "", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/utils/reqset/RequestListener;", "lock", "Ljava/util/concurrent/locks/ReentrantLock;", "notEmpty", "Ljava/util/concurrent/locks/Condition;", "kotlin.jvm.PlatformType", "priorityBins", "", "", "Lcom/lumiyaviewer/lumiya/utils/reqset/WeakRequestSet;", "addListener", "", "listener", "addRequest", "priority", "key", "requester", "(ILjava/lang/Object;Ljava/lang/Object;)V", "completeRequest", "(Ljava/lang/Object;)V", "getRequest", "()Ljava/lang/Object;", "invokeListeners", "removeListener", "waitRequest", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WeakPriorityRequestSet<T> {
    private final Map<Integer, WeakRequestSet<T>> priorityBins = new TreeMap();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = this.lock.newCondition();
    private final Set<WeakReference<RequestListener>> listeners = new HashSet();

    private final void invokeListeners() {
        LinkedList activeListeners = new LinkedList();
        this.lock.lock();
        try {
            Iterator<WeakReference<RequestListener>> it = this.listeners.iterator();
            while (it.hasNext()) {
                RequestListener listener = it.next().get();
                if (listener == null) {
                    it.remove();
                } else {
                    activeListeners.add(listener);
                }
            }
            this.lock.unlock();
            Iterator it2 = activeListeners.iterator();
            while (it2.hasNext()) {
                ((RequestListener) it2.next()).onNewRequest();
            }
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    public final void addListener(RequestListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.lock.lock();
        try {
            Iterator<WeakReference<RequestListener>> it = this.listeners.iterator();
            boolean found = false;
            while (it.hasNext()) {
                RequestListener existing = it.next().get();
                if (existing == null) {
                    it.remove();
                } else if (existing == listener) {
                    found = true;
                }
            }
            if (!found) {
                this.listeners.add(new WeakReference<>(listener));
            }
        } finally {
            this.lock.unlock();
        }
    }

    public final void addRequest(int priority, T key, Object requester) {
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(requester, "requester");
        this.lock.lock();
        try {
            WeakRequestSet<T> weakRequestSet = this.priorityBins.get(Integer.valueOf(priority));
            if (weakRequestSet == null) {
                weakRequestSet = new WeakRequestSet<>();
                this.priorityBins.put(Integer.valueOf(priority), weakRequestSet);
            }
            boolean added = weakRequestSet.addRequest(key, requester);
            if (added) {
                this.notEmpty.signalAll();
            }
            if (added) {
                invokeListeners();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public final void completeRequest(T key) {
        Intrinsics.checkNotNullParameter(key, "key");
        this.lock.lock();
        try {
            Iterator<WeakRequestSet<T>> it = this.priorityBins.values().iterator();
            while (it.hasNext()) {
                it.next().completeRequest(key);
            }
            this.lock.unlock();
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    public final T getRequest() {
        this.lock.lock();
        try {
            Iterator<Map.Entry<Integer, WeakRequestSet<T>>> it = this.priorityBins.entrySet().iterator();
            while (it.hasNext()) {
                T request = it.next().getValue().getRequest();
                if (request != null) {
                    return request;
                }
            }
            return null;
        } finally {
            this.lock.unlock();
        }
    }

    public final void removeListener(RequestListener listener) {
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.lock.lock();
        try {
            Iterator<WeakReference<RequestListener>> it = this.listeners.iterator();
            while (it.hasNext()) {
                RequestListener existing = it.next().get();
                if (existing == null || existing == listener) {
                    it.remove();
                }
            }
            this.lock.unlock();
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    public final void waitRequest() throws InterruptedException {
        this.lock.lock();
        try {
            if (getRequest() == null) {
                this.notEmpty.await();
            }
        } finally {
            this.lock.unlock();
        }
    }
}
