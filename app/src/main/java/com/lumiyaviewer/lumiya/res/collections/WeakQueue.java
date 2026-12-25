package com.lumiyaviewer.lumiya.res.collections;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.collect.ObjectArrays;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WeakQueue.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u001e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u001f\n\u0002\b\u0004\n\u0002\u0010)\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010\u0011\n\u0002\u0010\u0000\n\u0002\b\u0006\n\u0002\u0010\"\n\u0002\b\u0004\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002:\u0002?@B\u0005¢\u0006\u0002\u0010\u0003J\u0015\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0014J\u0016\u0010\u0015\u001a\u00020\u00122\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0017H\u0016J\b\u0010\u0018\u001a\u00020\u0019H\u0016J\u0016\u0010\u001a\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00028\u0000H\u0096\u0002¢\u0006\u0002\u0010\u0014J\u0016\u0010\u001b\u001a\u00020\u00122\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0017H\u0016J\u0018\u0010\u001c\u001a\u00020\u000e2\u000e\u0010\u001d\u001a\n\u0012\u0006\b\u0000\u0012\u00028\u00000\u001eH\u0016J \u0010\u001c\u001a\u00020\u000e2\u000e\u0010\u001d\u001a\n\u0012\u0006\b\u0000\u0012\u00028\u00000\u001e2\u0006\u0010\u001f\u001a\u00020\u000eH\u0016J\r\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010 J\b\u0010!\u001a\u00020\u0012H\u0016J\u000f\u0010\"\u001a\b\u0012\u0004\u0012\u00028\u00000#H\u0096\u0002J\u0015\u0010$\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0014J%\u0010$\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00028\u00002\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020(H\u0016¢\u0006\u0002\u0010)J\u000f\u0010*\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010 J\u000f\u0010+\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010 J\u001f\u0010+\u001a\u0004\u0018\u00018\u00002\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020(H\u0016¢\u0006\u0002\u0010,J\u0015\u0010-\u001a\u00020\u00192\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010.J\b\u0010/\u001a\u00020\u000eH\u0016J\r\u00100\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010 J\u0015\u00100\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0014J\u0016\u00101\u001a\u00020\u00122\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0017H\u0016J\u0016\u00102\u001a\u00020\u00122\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0017H\u0016J\r\u00103\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010 J\u0013\u00104\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010605¢\u0006\u0002\u00107J%\u00104\u001a\b\u0012\u0004\u0012\u0002H805\"\u0004\b\u0001\u001082\f\u00109\u001a\b\u0012\u0004\u0012\u0002H805¢\u0006\u0002\u0010:J#\u0010;\u001a\n\u0012\u0006\u0012\u0004\u0018\u000106052\f\u0010<\u001a\b\u0012\u0004\u0012\u00028\u00000=H\u0002¢\u0006\u0002\u0010>R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n \u000b*\u0004\u0018\u00010\n0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u00020\u000e8VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u000f\u0010\u0010¨\u0006A"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue;", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/util/concurrent/BlockingQueue;", "()V", "highPriorityQueue", "", "lock", "Ljava/util/concurrent/locks/ReentrantLock;", "lowPriorityQueue", "notEmpty", "Ljava/util/concurrent/locks/Condition;", "kotlin.jvm.PlatformType", "queue", "size", "", "getSize", "()I", "add", "", "element", "(Ljava/lang/Object;)Z", "addAll", "elements", "", "clear", "", "contains", "containsAll", "drainTo", "c", "", "maxElements", "()Ljava/lang/Object;", "isEmpty", "iterator", "", "offer", "timeout", "", "unit", "Ljava/util/concurrent/TimeUnit;", "(Ljava/lang/Object;JLjava/util/concurrent/TimeUnit;)Z", "peek", "poll", "(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;", "put", "(Ljava/lang/Object;)V", "remainingCapacity", "remove", "removeAll", "retainAll", "take", "toArray", "", "", "()[Ljava/lang/Object;", "T1", "a", "([Ljava/lang/Object;)[Ljava/lang/Object;", "toObjectArray", "set", "", "(Ljava/util/Set;)[Ljava/lang/Object;", "HighPriority", "LowPriority", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WeakQueue<T> implements BlockingQueue<T> {
    private final Set<T> highPriorityQueue;
    private final ReentrantLock lock;
    private final Set<T> lowPriorityQueue;
    private final Condition notEmpty;
    private final Set<T> queue;

    /* JADX INFO: compiled from: WeakQueue.kt */
    @Metadata(d1 = {"\u0000\n\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\bf\u0018\u00002\u00020\u0001¨\u0006\u0002"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue$HighPriority;", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface HighPriority {
    }

    /* JADX INFO: compiled from: WeakQueue.kt */
    @Metadata(d1 = {"\u0000\n\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\bf\u0018\u00002\u00020\u0001¨\u0006\u0002"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/collections/WeakQueue$LowPriority;", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface LowPriority {
    }

    public WeakQueue() {
        Set<T> setNewSetFromMap = Collections.newSetFromMap(new WeakHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap, "newSetFromMap(...)");
        this.highPriorityQueue = setNewSetFromMap;
        Set<T> setNewSetFromMap2 = Collections.newSetFromMap(new WeakHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap2, "newSetFromMap(...)");
        this.queue = setNewSetFromMap2;
        Set<T> setNewSetFromMap3 = Collections.newSetFromMap(new WeakHashMap());
        Intrinsics.checkNotNullExpressionValue(setNewSetFromMap3, "newSetFromMap(...)");
        this.lowPriorityQueue = setNewSetFromMap3;
        this.lock = new ReentrantLock();
        this.notEmpty = this.lock.newCondition();
    }

    @Override // java.util.Collection
    public final /* bridge */ int size() {
        return getSize();
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Queue, java.util.Collection
    public boolean add(T element) {
        if (element == null) {
            return false;
        }
        this.lock.lock();
        try {
            if (element instanceof HighPriority) {
                this.highPriorityQueue.add(element);
            } else if (element instanceof LowPriority) {
                this.lowPriorityQueue.add(element);
            } else {
                this.queue.add(element);
            }
            this.notEmpty.signalAll();
            return true;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean addAll(Collection<? extends T> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        try {
            for (T t : elements) {
                if (t instanceof HighPriority) {
                    this.highPriorityQueue.add(t);
                } else if (t instanceof LowPriority) {
                    this.lowPriorityQueue.add(t);
                } else {
                    this.queue.add(t);
                }
            }
            this.notEmpty.signalAll();
            return true;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public void clear() {
        this.lock.lock();
        try {
            this.highPriorityQueue.clear();
            this.queue.clear();
            this.lowPriorityQueue.clear();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Collection
    public boolean contains(Object element) {
        this.lock.lock();
        try {
            return this.highPriorityQueue.contains(element) || this.queue.contains(element) || this.lowPriorityQueue.contains(element);
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean containsAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        try {
            return this.queue.containsAll(elements) || this.lowPriorityQueue.containsAll(elements);
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public int drainTo(Collection<? super T> c) {
        Intrinsics.checkNotNullParameter(c, "c");
        this.lock.lock();
        int count = 0;
        try {
            for (T item : this.highPriorityQueue) {
                if (item != null) {
                    c.add(item);
                    count++;
                }
            }
            this.highPriorityQueue.clear();
            for (T item2 : this.queue) {
                if (item2 != null) {
                    c.add(item2);
                    count++;
                }
            }
            this.queue.clear();
            for (T item3 : this.lowPriorityQueue) {
                if (item3 != null) {
                    c.add(item3);
                    count++;
                }
            }
            this.lowPriorityQueue.clear();
            return count;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public int drainTo(Collection<? super T> c, int maxElements) {
        Intrinsics.checkNotNullParameter(c, "c");
        this.lock.lock();
        int count = 0;
        try {
            Iterator<T> it = this.highPriorityQueue.iterator();
            while (it.hasNext() && count < maxElements) {
                T next = it.next();
                if (next != null) {
                    c.add(next);
                    count++;
                }
                it.remove();
            }
            Iterator<T> it2 = this.queue.iterator();
            while (it2.hasNext() && count < maxElements) {
                T next2 = it2.next();
                if (next2 != null) {
                    c.add(next2);
                    count++;
                }
                it2.remove();
            }
            Iterator<T> it3 = this.lowPriorityQueue.iterator();
            while (it3.hasNext() && count < maxElements) {
                T item = it3.next();
                if (item != null) {
                    c.add(item);
                    count++;
                }
                it3.remove();
            }
            return count;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Queue
    public T element() {
        T tPeek = peek();
        if (tPeek != null) {
            return tPeek;
        }
        throw new NoSuchElementException();
    }

    @Override // java.util.Collection
    public boolean isEmpty() {
        this.lock.lock();
        try {
            return this.highPriorityQueue.isEmpty() && this.queue.isEmpty() && this.lowPriorityQueue.isEmpty();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection, java.lang.Iterable
    public Iterator<T> iterator() {
        throw new UnsupportedOperationException("Iterating over WeakQueue is not supported");
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Queue
    public boolean offer(T element) {
        return add(element);
    }

    @Override // java.util.concurrent.BlockingQueue
    public boolean offer(T element, long timeout, TimeUnit unit) {
        Intrinsics.checkNotNullParameter(unit, "unit");
        return add(element);
    }

    @Override // java.util.Queue
    public T peek() {
        this.lock.lock();
        try {
            if (!this.highPriorityQueue.isEmpty()) {
                for (T t : this.highPriorityQueue) {
                    if (t != null) {
                        return t;
                    }
                }
            }
            Object item = this.queue;
            if (!((Collection) item).isEmpty()) {
                for (T t2 : this.queue) {
                    if (t2 != null) {
                        return t2;
                    }
                }
            }
            Object item2 = this.lowPriorityQueue;
            if (!((Collection) item2).isEmpty()) {
                for (T t3 : this.lowPriorityQueue) {
                    if (t3 != null) {
                        return t3;
                    }
                }
            }
            return null;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Queue
    public T poll() {
        this.lock.lock();
        try {
            if (!this.highPriorityQueue.isEmpty()) {
                Iterator<T> it = this.highPriorityQueue.iterator();
                while (it.hasNext()) {
                    T next = it.next();
                    if (next != null) {
                        it.remove();
                        this.lock.unlock();
                        return next;
                    }
                }
            }
            if (!this.queue.isEmpty()) {
                Iterator<T> it2 = this.queue.iterator();
                while (it2.hasNext()) {
                    T next2 = it2.next();
                    if (next2 != null) {
                        it2.remove();
                        this.lock.unlock();
                        return next2;
                    }
                }
            }
            if (!this.lowPriorityQueue.isEmpty()) {
                Iterator<T> it3 = this.lowPriorityQueue.iterator();
                while (it3.hasNext()) {
                    T next3 = it3.next();
                    if (next3 != null) {
                        it3.remove();
                        this.lock.unlock();
                        return next3;
                    }
                }
            }
            this.lock.unlock();
            return null;
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public T poll(long timeout, TimeUnit unit) throws InterruptedException {
        Intrinsics.checkNotNullParameter(unit, "unit");
        this.lock.lock();
        try {
            T tPoll;
            boolean zAwait;
            do {
                tPoll = poll();
                if (tPoll != null) {
                    return tPoll;
                }
                zAwait = this.notEmpty.await(timeout, unit);
            } while (zAwait);
            return null;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public void put(T element) {
        add(element);
    }

    @Override // java.util.concurrent.BlockingQueue
    public int remainingCapacity() {
        return Integer.MAX_VALUE;
    }

    @Override // java.util.Queue
    public T remove() {
        T tPoll = poll();
        if (tPoll != null) {
            return tPoll;
        }
        throw new NoSuchElementException();
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Collection
    public boolean remove(Object element) {
        this.lock.lock();
        try {
            return this.highPriorityQueue.remove(element) | this.queue.remove(element) | this.lowPriorityQueue.remove(element);
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean removeAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        try {
            return this.highPriorityQueue.removeAll(CollectionsKt.toSet(elements)) | this.queue.removeAll(CollectionsKt.toSet(elements)) | this.lowPriorityQueue.removeAll(CollectionsKt.toSet(elements));
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean retainAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        try {
            return this.highPriorityQueue.retainAll(CollectionsKt.toSet(elements)) | this.queue.retainAll(CollectionsKt.toSet(elements)) | this.lowPriorityQueue.retainAll(CollectionsKt.toSet(elements));
        } finally {
            this.lock.unlock();
        }
    }

    public int getSize() {
        this.lock.lock();
        try {
            return this.highPriorityQueue.size() + this.queue.size() + this.lowPriorityQueue.size();
        } finally {
            this.lock.unlock();
        }
    }

    /* BUILD 9.128: bounded snapshot without removing,
     * under one lock acquisition. Upload ordering used
     * to drain up to 64 entries and re-offer all but
     * one (128 lock/set operations per upload, for
     * uploadReordered=11/2756 on device). */
    public final java.util.List<T> peekBatch(int max) {
        java.util.List<T> out = new java.util.ArrayList<>();
        if (max <= 0) return out;
        this.lock.lock();
        try {
            for (Set<T> set : new Set[]{this.highPriorityQueue,
                    this.queue, this.lowPriorityQueue}) {
                for (Object item : set) {
                    if (item != null) {
                        @SuppressWarnings("unchecked")
                        T t = (T) item;
                        out.add(t);
                        if (out.size() >= max) return out;
                    }
                }
            }
            return out;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public T take() throws InterruptedException {
        this.lock.lock();
        while (true) {
            try {
                T tPoll = poll();
                if (tPoll == null) {
                    this.notEmpty.await();
                } else {
                    this.lock.unlock();
                    return tPoll;
                }
            } catch (Throwable th) {
                this.lock.unlock();
                throw th;
            }
        }
    }

    private final Object[] toObjectArray(Set<? extends T> set) {
        Object[] result = new Object[set.size()];
        int i = 0;
        for (Object element : set) {
            result[i] = element;
            i++;
        }
        return result;
    }

    @Override // java.util.Collection
    public final Object[] toArray() {
        this.lock.lock();
        try {
            Object[] objArrConcat = ObjectArrays.concat(ObjectArrays.concat(toObjectArray(this.highPriorityQueue), toObjectArray(this.queue), Object.class), toObjectArray(this.lowPriorityQueue), Object.class);
            Intrinsics.checkNotNullExpressionValue(objArrConcat, "concat(...)");
            return objArrConcat;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public final <T1> T1[] toArray(T1[] a) {
        Intrinsics.checkNotNullParameter(a, "a");
        this.lock.lock();
        try {
            Object[] array = toArray();
            if (array.length > a.length) {
                Object objNewInstance = Array.newInstance(a.getClass().getComponentType(), array.length);
                Intrinsics.checkNotNull(objNewInstance, "null cannot be cast to non-null type kotlin.Array<T1 of com.lumiyaviewer.lumiya.res.collections.WeakQueue.toArray>");
                T1[] t1Arr = (T1[]) ((Object[]) objNewInstance);
                System.arraycopy(array, 0, t1Arr, 0, array.length);
                return t1Arr;
            }
            Arrays.fill(a, (Object) null);
            System.arraycopy(array, 0, a, 0, array.length);
            return a;
        } finally {
            this.lock.unlock();
        }
    }
}
