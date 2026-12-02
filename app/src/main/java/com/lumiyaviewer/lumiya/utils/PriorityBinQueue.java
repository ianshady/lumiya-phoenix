package com.lumiyaviewer.lumiya.utils;

import androidx.exifinterface.media.ExifInterface;
import com.lumiyaviewer.lumiya.Debug;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.CollectionToArray;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: PriorityBinQueue.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010%\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0010#\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u001e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u001f\n\u0002\b\u0004\n\u0002\u0010)\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000f\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0015\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0017J\u0016\u0010\u0018\u001a\u00020\u00152\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00028\u00000\u001aH\u0016J\b\u0010\u001b\u001a\u00020\u001cH\u0016J\u0016\u0010\u001d\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00028\u0000H\u0096\u0002¢\u0006\u0002\u0010\u0017J\u0016\u0010\u001e\u001a\u00020\u00152\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00028\u00000\u001aH\u0016J\u0018\u0010\u001f\u001a\u00020\u00042\u000e\u0010 \u001a\n\u0012\u0006\b\u0000\u0012\u00028\u00000!H\u0016J \u0010\u001f\u001a\u00020\u00042\u000e\u0010 \u001a\n\u0012\u0006\b\u0000\u0012\u00028\u00000!2\u0006\u0010\"\u001a\u00020\u0004H\u0016J\r\u0010\u0016\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010#J\b\u0010$\u001a\u00020\u0015H\u0016J\u000f\u0010%\u001a\b\u0012\u0004\u0012\u00028\u00000&H\u0096\u0002J\u0015\u0010'\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0017J%\u0010'\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00028\u00002\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020+H\u0016¢\u0006\u0002\u0010,J\u000f\u0010-\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010#J\u000f\u0010.\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010#J\u001f\u0010.\u001a\u0004\u0018\u00018\u00002\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020+H\u0016¢\u0006\u0002\u0010/J\u000f\u00100\u001a\u0004\u0018\u00018\u0000H\u0002¢\u0006\u0002\u0010#J\u0015\u00101\u001a\u00020\u001c2\u0006\u0010\u0016\u001a\u00028\u0000H\u0016¢\u0006\u0002\u00102J\b\u00103\u001a\u00020\u0004H\u0016J\r\u00104\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010#J\u0015\u00104\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0017J\u0016\u00105\u001a\u00020\u00152\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00028\u00000\u001aH\u0016J\u0016\u00106\u001a\u00020\u00152\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00028\u00000\u001aH\u0016J\r\u00107\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010#J\u0013\u00108\u001a\u00020\u001c2\u0006\u00109\u001a\u00028\u0000¢\u0006\u0002\u00102R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00020\u00040\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n \f*\u0004\u0018\u00010\u000b0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u000f0\u000eX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0010R\u0014\u0010\u0011\u001a\u00020\u00048VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0012\u0010\u0013¨\u0006:"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/PriorityBinQueue;", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/util/concurrent/BlockingQueue;", "numBins", "", "(I)V", "allItems", "", "lock", "Ljava/util/concurrent/locks/ReentrantLock;", "notEmpty", "Ljava/util/concurrent/locks/Condition;", "kotlin.jvm.PlatformType", "queues", "", "", "[Ljava/util/Set;", "size", "getSize", "()I", "add", "", "element", "(Ljava/lang/Object;)Z", "addAll", "elements", "", "clear", "", "contains", "containsAll", "drainTo", "c", "", "maxElements", "()Ljava/lang/Object;", "isEmpty", "iterator", "", "offer", "timeout", "", "unit", "Ljava/util/concurrent/TimeUnit;", "(Ljava/lang/Object;JLjava/util/concurrent/TimeUnit;)Z", "peek", "poll", "(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;", "pollLocked", "put", "(Ljava/lang/Object;)V", "remainingCapacity", "remove", "removeAll", "retainAll", "take", "updatePriority", "t", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PriorityBinQueue<T> implements BlockingQueue<T> {
    private final Map<T, Integer> allItems = new IdentityHashMap();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = this.lock.newCondition();
    private final int numBins;
    private final Set<T>[] queues;

    @Override // java.util.Collection
    public Object[] toArray() {
        return CollectionToArray.toArray(this);
    }

    @Override // java.util.Collection
    public <T> T[] toArray(T[] array) {
        Intrinsics.checkNotNullParameter(array, "array");
        return (T[]) CollectionToArray.toArray(this, array);
    }

    public PriorityBinQueue(int numBins) {
        this.numBins = numBins;
        int i = this.numBins;
        Set<T>[] setArr = new Set[i];
        for (int i2 = 0; i2 < i; i2++) {
            setArr[i2] = new HashSet();
        }
        this.queues = setArr;
    }

    @Override // java.util.Collection
    public final /* bridge */ int size() {
        return getSize();
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Queue, java.util.Collection
    public boolean add(T element) {
        this.lock.lock();
        try {
            int iCoerceIn = 0;
            if (element instanceof HasPriority) {
                iCoerceIn = RangesKt.coerceIn(((HasPriority) element).getPriority(), 0, this.numBins - 1);
            } else {
                Debug.Printf("Thread %s added item %s without a priority", Thread.currentThread().getName(), String.valueOf(element));
            }
            int priority = iCoerceIn;
            boolean zAdd = this.queues[priority].add(element);
            this.allItems.put(element, Integer.valueOf(priority));
            Debug.Printf("Thread %s added item to the queue, bin %d/%d", Thread.currentThread().getName(), Integer.valueOf(priority), Integer.valueOf(this.numBins));
            this.notEmpty.signalAll();
            return zAdd;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean addAll(Collection<? extends T> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        boolean changed = false;
        Iterator<? extends T> it = elements.iterator();
        while (it.hasNext()) {
            changed |= add(it.next());
        }
        return changed;
    }

    @Override // java.util.Collection
    public void clear() {
        this.lock.lock();
        try {
            int i = this.numBins;
            for (int i2 = 0; i2 < i; i2++) {
                this.queues[i2].clear();
            }
            this.allItems.clear();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Collection
    public boolean contains(Object element) {
        this.lock.lock();
        try {
            return this.allItems.containsKey(element);
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean containsAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        try {
            Collection<? extends Object> $this$all$iv = elements;
            boolean z = true;
            if (!$this$all$iv.isEmpty()) {
                for (Object element$iv : $this$all$iv) {
                    if (!this.allItems.containsKey(element$iv)) {
                        z = false;
                        break;
                    }
                }
            }
            return z;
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
            int i = this.numBins;
            for (int j = 0; j < i; j++) {
                count += this.queues[j].size();
                c.addAll(this.queues[j]);
                this.queues[j].clear();
            }
            this.allItems.clear();
            this.lock.unlock();
            return count;
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public int drainTo(Collection<? super T> c, int maxElements) {
        Intrinsics.checkNotNullParameter(c, "c");
        if (c == this) {
            throw new IllegalArgumentException("Cannot drain a queue into itself");
        }
        this.lock.lock();
        int drained = 0;
        while (drained < maxElements) {
            try {
                T item = pollLocked();
                if (item == null) {
                    break;
                }
                c.add(item);
                drained++;
            } catch (Throwable th) {
                this.lock.unlock();
                throw th;
            }
        }
        this.lock.unlock();
        return drained;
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
            return this.allItems.isEmpty();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection, java.lang.Iterable
    public Iterator<T> iterator() {
        throw new UnsupportedOperationException("Iterator not supported");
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
            for (Set<T> set : this.queues) {
                if (!set.isEmpty()) {
                    return set.iterator().next();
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
            return pollLocked();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public T poll(long timeout, TimeUnit unit) throws InterruptedException {
        Intrinsics.checkNotNullParameter(unit, "unit");
        long remaining = unit.toNanos(timeout);
        this.lock.lockInterruptibly();
        while (true) {
            try {
                T tPollLocked = pollLocked();
                if (tPollLocked != null) {
                    this.lock.unlock();
                    return tPollLocked;
                }
                if (remaining > 0) {
                    remaining = this.notEmpty.awaitNanos(remaining);
                } else {
                    this.lock.unlock();
                    return null;
                }
            } catch (Throwable th) {
                this.lock.unlock();
                throw th;
            }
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
            Integer numRemove = this.allItems.remove(element);
            if (numRemove != null) {
                int bin = numRemove.intValue();
                return this.queues[bin].remove(element);
            }
            return false;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean removeAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        boolean changed = false;
        for (Object element : elements) {
            changed |= remove(element);
        }
        return changed;
    }

    @Override // java.util.Collection
    public boolean retainAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        boolean changed = false;
        try {
            int i = this.numBins;
            for (int i2 = 0; i2 < i; i2++) {
                changed |= this.queues[i2].retainAll(CollectionsKt.toSet(elements));
            }
            this.allItems.keySet().retainAll(CollectionsKt.toSet(elements));
            this.lock.unlock();
            return changed;
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    public int getSize() {
        this.lock.lock();
        try {
            return this.allItems.size();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue
    public T take() throws InterruptedException {
        this.lock.lockInterruptibly();
        while (true) {
            try {
                T tPollLocked = pollLocked();
                if (tPollLocked == null) {
                    this.notEmpty.await();
                } else {
                    this.lock.unlock();
                    return tPollLocked;
                }
            } catch (Throwable th) {
                this.lock.unlock();
                throw th;
            }
        }
    }

    public final void updatePriority(T t) {
        this.lock.lock();
        try {
            if (t instanceof HasPriority) {
                int newPriority = RangesKt.coerceIn(((HasPriority) t).getPriority(), 0, this.numBins - 1);
                Integer num = this.allItems.get(t);
                if (num == null) {
                    return;
                }
                int oldBin = num.intValue();
                if (oldBin != newPriority && this.queues[oldBin].remove(t)) {
                    this.queues[newPriority].add(t);
                    this.allItems.put(t, Integer.valueOf(newPriority));
                }
            }
        } finally {
            this.lock.unlock();
        }
    }

    private final T pollLocked() {
        int i = this.numBins;
        for (int i2 = 0; i2 < i; i2++) {
            Iterator<T> it = this.queues[i2].iterator();
            if (it.hasNext()) {
                T next = it.next();
                it.remove();
                this.allItems.remove(next);
                return next;
            }
        }
        return null;
    }
}
