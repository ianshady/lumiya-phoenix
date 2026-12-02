package com.lumiyaviewer.lumiya.res.collections;

import androidx.exifinterface.media.ExifInterface;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.utils.HasPriority;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.TreeMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.CollectionToArray;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PriorityBinQueue.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u001e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u001f\n\u0002\b\u0004\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010)\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002:\u00018B\u0013\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00000\u0004¢\u0006\u0002\u0010\u0005J\u0015\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0015J\u0016\u0010\u0016\u001a\u00020\u00132\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u0018H\u0016J\b\u0010\u0019\u001a\u00020\u001aH\u0016J\u0016\u0010\u001b\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00028\u0000H\u0096\u0002¢\u0006\u0002\u0010\u0015J\u0016\u0010\u001c\u001a\u00020\u00132\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u0018H\u0016J\u0018\u0010\u001d\u001a\u00020\r2\u000e\u0010\u001e\u001a\n\u0012\u0006\b\u0000\u0012\u00028\u00000\u001fH\u0016J \u0010\u001d\u001a\u00020\r2\u000e\u0010\u001e\u001a\n\u0012\u0006\b\u0000\u0012\u00028\u00000\u001f2\u0006\u0010 \u001a\u00020\rH\u0016J\r\u0010\u0014\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010!J\u0012\u0010\"\u001a\u00020\r2\b\u0010#\u001a\u0004\u0018\u00010$H\u0002J\b\u0010%\u001a\u00020\u0013H\u0016J\u000f\u0010&\u001a\b\u0012\u0004\u0012\u00028\u00000'H\u0096\u0002J\u0015\u0010(\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0015J%\u0010(\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00028\u00002\u0006\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020,H\u0016¢\u0006\u0002\u0010-J\u000f\u0010.\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010!J\u000f\u0010/\u001a\u0004\u0018\u00018\u0000H\u0016¢\u0006\u0002\u0010!J\u001f\u0010/\u001a\u0004\u0018\u00018\u00002\u0006\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020,H\u0016¢\u0006\u0002\u00100J\u0015\u00101\u001a\u00020\u001a2\u0006\u0010\u0014\u001a\u00028\u0000H\u0016¢\u0006\u0002\u00102J\b\u00103\u001a\u00020\rH\u0016J\r\u00104\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010!J\u0015\u00104\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0015J\u0016\u00105\u001a\u00020\u00132\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u0018H\u0016J\u0016\u00106\u001a\u00020\u00132\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u0018H\u0016J\r\u00107\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010!R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n \n*\u0004\u0018\u00010\t0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00000\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u000b\u001a\u0014\u0012\u0004\u0012\u00020\r\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u000e0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\u00020\r8VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0010\u0010\u0011¨\u00069"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/collections/PriorityBinQueue;", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/util/concurrent/BlockingQueue;", "queueFactory", "Lcom/lumiyaviewer/lumiya/res/collections/PriorityBinQueue$QueueFactory;", "(Lcom/lumiyaviewer/lumiya/res/collections/PriorityBinQueue$QueueFactory;)V", "lock", "Ljava/util/concurrent/locks/ReentrantLock;", "notEmpty", "Ljava/util/concurrent/locks/Condition;", "kotlin.jvm.PlatformType", "queues", "Ljava/util/TreeMap;", "", "Ljava/util/Queue;", "size", "getSize", "()I", "add", "", "element", "(Ljava/lang/Object;)Z", "addAll", "elements", "", "clear", "", "contains", "containsAll", "drainTo", "c", "", "maxElements", "()Ljava/lang/Object;", "getPriority", "obj", "", "isEmpty", "iterator", "", "offer", "timeout", "", "unit", "Ljava/util/concurrent/TimeUnit;", "(Ljava/lang/Object;JLjava/util/concurrent/TimeUnit;)Z", "peek", "poll", "(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;", "put", "(Ljava/lang/Object;)V", "remainingCapacity", "remove", "removeAll", "retainAll", "take", "QueueFactory", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PriorityBinQueue<T> implements BlockingQueue<T> {
    private final ReentrantLock lock;
    private final Condition notEmpty;
    private final QueueFactory<T> queueFactory;
    private final TreeMap<Integer, Queue<T>> queues;

    /* JADX INFO: compiled from: PriorityBinQueue.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u0000*\u0004\b\u0001\u0010\u00012\u00020\u0002J\u000e\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004H&¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/collections/PriorityBinQueue$QueueFactory;", ExifInterface.GPS_DIRECTION_TRUE, "", "getQueue", "Ljava/util/Queue;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface QueueFactory<T> {
        Queue<T> getQueue();
    }

    @Override // java.util.Collection
    public Object[] toArray() {
        return CollectionToArray.toArray(this);
    }

    @Override // java.util.Collection
    public <T> T[] toArray(T[] array) {
        Intrinsics.checkNotNullParameter(array, "array");
        return (T[]) CollectionToArray.toArray(this, array);
    }

    public PriorityBinQueue(QueueFactory<T> queueFactory) {
        Intrinsics.checkNotNullParameter(queueFactory, "queueFactory");
        this.queueFactory = queueFactory;
        this.queues = new TreeMap<>();
        this.lock = new ReentrantLock();
        this.notEmpty = this.lock.newCondition();
    }

    @Override // java.util.Collection
    public final /* bridge */ int size() {
        return getSize();
    }

    private final int getPriority(Object obj) {
        if (obj instanceof HasPriority) {
            return ((HasPriority) obj).getPriority();
        }
        return 0;
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Queue, java.util.Collection
    public boolean add(T element) {
        Queue<T> queue;
        this.lock.lock();
        try {
            int priority = getPriority(element);
            Debug.Printf("PriorityBinQueue: added %s with prio %d", String.valueOf(element), Integer.valueOf(priority));
            Map<Integer, Queue<T>> $this$getOrPut$iv = this.queues;
            Integer numValueOf = Integer.valueOf(priority);
            Queue<T> queue2 = $this$getOrPut$iv.get(numValueOf);
            if (queue2 == null) {
                queue = this.queueFactory.getQueue();
                $this$getOrPut$iv.put(numValueOf, queue);
            } else {
                queue = queue2;
            }
            boolean zAdd = queue.add(element);
            this.notEmpty.signalAll();
            return zAdd;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean addAll(Collection<? extends T> elements) {
        Queue<T> queue;
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        boolean changed = false;
        try {
            for (T t : elements) {
                int priority = getPriority(t);
                Map<Integer, Queue<T>> $this$getOrPut$iv = this.queues;
                Integer numValueOf = Integer.valueOf(priority);
                Queue<T> queue2 = $this$getOrPut$iv.get(numValueOf);
                if (queue2 == null) {
                    queue = this.queueFactory.getQueue();
                    $this$getOrPut$iv.put(numValueOf, queue);
                } else {
                    queue = queue2;
                }
                changed |= queue.add(t);
                this.notEmpty.signalAll();
            }
            return changed;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public void clear() {
        this.lock.lock();
        try {
            this.queues.clear();
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.concurrent.BlockingQueue, java.util.Collection
    public boolean contains(Object element) {
        this.lock.lock();
        try {
            Queue<T> queue = this.queues.get(Integer.valueOf(getPriority(element)));
            return queue != null ? queue.contains(element) : false;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean containsAll(Collection<? extends Object> elements) {
        ReentrantLock reentrantLock;
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        try {
            for (Object element : elements) {
                Queue<T> queue = this.queues.get(Integer.valueOf(getPriority(element)));
                if (queue == null || !queue.contains(element)) {
                    return false;
                }
            }
            return true;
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
            for (Queue<T> queue : this.queues.values()) {
                while (true) {
                    T item = queue.poll();
                    if (item == null) {
                        break;
                    }
                    c.add(item);
                    count++;
                }
            }
            this.queues.clear();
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
            for (Queue<T> queue : this.queues.values()) {
                while (count < maxElements) {
                    T item = queue.poll();
                    if (item == null) {
                        break;
                    }
                    c.add(item);
                    count++;
                }
                if (count >= maxElements) {
                    break;
                }
            }
            this.lock.unlock();
            return count;
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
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
            Iterable iterableValues = this.queues.values();
            Intrinsics.checkNotNullExpressionValue(iterableValues, "<get-values>(...)");
            Iterable $this$all$iv = iterableValues;
            boolean z = true;
            if (!((Collection) $this$all$iv).isEmpty()) {
                for (Object element$iv : $this$all$iv) {
                    Queue it = (Queue) element$iv;
                    if (!it.isEmpty()) {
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
            for (Queue<T> queue : this.queues.values()) {
                Intrinsics.checkNotNull(queue);
                if (!queue.isEmpty()) {
                    for (T t : queue) {
                        if (t != null) {
                            return t;
                        }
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
            Iterator<Queue<T>> it = this.queues.values().iterator();
            while (it.hasNext()) {
                Iterator<T> it2 = it.next().iterator();
                while (it2.hasNext()) {
                    T next = it2.next();
                    if (next != null) {
                        it2.remove();
                        return next;
                    }
                }
            }
            return null;
        } finally {
            this.lock.unlock();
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
            Queue<T> queue = this.queues.get(Integer.valueOf(getPriority(element)));
            return queue != null ? queue.remove(element) : false;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // java.util.Collection
    public boolean removeAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        boolean changed = false;
        try {
            for (Object item : elements) {
                Queue<T> queue = this.queues.get(Integer.valueOf(getPriority(item)));
                if (queue != null) {
                    changed |= queue.remove(item);
                }
            }
            this.lock.unlock();
            return changed;
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    @Override // java.util.Collection
    public boolean retainAll(Collection<? extends Object> elements) {
        Intrinsics.checkNotNullParameter(elements, "elements");
        this.lock.lock();
        boolean changed = false;
        try {
            Iterator<Queue<T>> it = this.queues.values().iterator();
            while (it.hasNext()) {
                changed |= it.next().retainAll(CollectionsKt.toSet(elements));
            }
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
            Collection<Queue<T>> collectionValues = this.queues.values();
            Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
            Iterator<Queue<T>> it = collectionValues.iterator();
            int size = 0;
            while (it.hasNext()) {
                Queue<T> it2 = it.next();
                size += it2.size();
            }
            this.lock.unlock();
            return size;
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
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
}
