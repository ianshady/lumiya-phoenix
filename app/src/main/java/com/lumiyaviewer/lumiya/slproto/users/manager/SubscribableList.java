package com.lumiyaviewer.lumiya.slproto.users.manager;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.base.Optional;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SubscribableList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\b\n\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\u0005¢\u0006\u0002\u0010\u0003J\u001d\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\t2\u0006\u0010\u0013\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\u0014J(\u0010\u0015\u001a\b\u0012\u0004\u0012\u00028\u00000\u00162\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u00052\f\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eJ\b\u0010\u0019\u001a\u00020\u0011H\u0016J\u0016\u0010\u001a\u001a\u00028\u00002\u0006\u0010\u0012\u001a\u00020\tH\u0096\u0002¢\u0006\u0002\u0010\u001bJ\u0015\u0010\u001c\u001a\u00028\u00002\u0006\u0010\u0012\u001a\u00020\tH\u0016¢\u0006\u0002\u0010\u001bJ\u0014\u0010\u001d\u001a\u00020\u00112\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005J\u001e\u0010\u001e\u001a\u00028\u00002\u0006\u0010\u0012\u001a\u00020\t2\u0006\u0010\u0013\u001a\u00028\u0000H\u0096\u0002¢\u0006\u0002\u0010\u001fR\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\u00020\t8VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\n\u0010\u000bR&\u0010\f\u001a\u001a\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u0005\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u000e0\rX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;", ExifInterface.GPS_DIRECTION_TRUE, "Ljava/util/AbstractList;", "()V", "backingList", "", "lock", "", "size", "", "getSize", "()I", "targets", "", "Lcom/google/common/base/Optional;", "Ljava/util/concurrent/Executor;", "add", "", "i", "t", "(ILjava/lang/Object;)V", "addSubscription", "", "list", "optional", "clear", "get", "(I)Ljava/lang/Object;", "removeAt", "removeSubscription", "set", "(ILjava/lang/Object;)Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SubscribableList<T> extends AbstractList<T> {
    private Object lock = new Object();
    private List<T> backingList = new ArrayList();
    private Map<List<T>, Optional<Executor>> targets = new WeakHashMap();

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ T remove(int index) {
        return removeAt(index);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ int size() {
        return getSize();
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(final int i, final T t) {
        ImmutableList immutableListCopyOf;
        synchronized (this.lock) {
            this.backingList.add(i, t);
            immutableListCopyOf = ImmutableList.copyOf((Collection) this.targets.entrySet());
            Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
            Unit unit = Unit.INSTANCE;
        }
        UnmodifiableIterator it = immutableListCopyOf.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            final List list = (List) entry.getKey();
            Executor executor = (Executor) ((Optional) entry.getValue()).orNull();
            if (executor != null) {
                executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SubscribableList$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        SubscribableList.add$lambda$1(list, i, t);
                    }
                });
            } else {
                list.add(i, t);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void add$lambda$1(List list, int $i, Object $t) {
        Intrinsics.checkNotNullParameter(list, "$list");
        list.add($i, $t);
    }

    public final List<T> addSubscription(List<T> list, Optional<Executor> optional) {
        Object copyOf;
        Intrinsics.checkNotNullParameter(list, "list");
        Intrinsics.checkNotNullParameter(optional, "optional");
        synchronized (this.lock) {
            this.targets.put(list, optional);
            copyOf = ImmutableList.copyOf((Collection) this.backingList);
            Intrinsics.checkNotNullExpressionValue(copyOf, "copyOf(...)");
            Unit unit = Unit.INSTANCE;
        }
        return (List) copyOf;
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        ImmutableList immutableListCopyOf;
        synchronized (this.lock) {
            this.backingList.clear();
            immutableListCopyOf = ImmutableList.copyOf((Collection) this.targets.entrySet());
            Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
            Unit unit = Unit.INSTANCE;
        }
        UnmodifiableIterator it = immutableListCopyOf.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            final List list = (List) entry.getKey();
            Executor executor = (Executor) ((Optional) entry.getValue()).orNull();
            if (executor != null) {
                executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SubscribableList$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        SubscribableList.clear$lambda$4(list);
                    }
                });
            } else {
                list.clear();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clear$lambda$4(List list) {
        Intrinsics.checkNotNullParameter(list, "$list");
        list.clear();
    }

    @Override // java.util.AbstractList, java.util.List
    public T get(int i) {
        T t;
        synchronized (this.lock) {
            t = this.backingList.get(i);
        }
        return t;
    }

    public T removeAt(final int i) {
        T tRemove;
        ImmutableList immutableListCopyOf;
        synchronized (this.lock) {
            tRemove = this.backingList.remove(i);
            immutableListCopyOf = ImmutableList.copyOf((Collection) this.targets.entrySet());
            Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
            Unit unit = Unit.INSTANCE;
        }
        UnmodifiableIterator it = immutableListCopyOf.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            final List list = (List) entry.getKey();
            Executor executor = (Executor) ((Optional) entry.getValue()).orNull();
            if (executor != null) {
                executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SubscribableList$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SubscribableList.removeAt$lambda$7(list, i);
                    }
                });
            } else {
                list.remove(i);
            }
        }
        return tRemove;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void removeAt$lambda$7(List list, int $i) {
        Intrinsics.checkNotNullParameter(list, "$list");
        list.remove($i);
    }

    public final void removeSubscription(List<T> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        synchronized (this.lock) {
            this.targets.remove(list);
        }
    }

    @Override // java.util.AbstractList, java.util.List
    public T set(final int i, final T t) {
        T t2;
        ImmutableList immutableListCopyOf;
        synchronized (this.lock) {
            t2 = this.backingList.set(i, t);
            immutableListCopyOf = ImmutableList.copyOf((Collection) this.targets.entrySet());
            Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
            Unit unit = Unit.INSTANCE;
        }
        UnmodifiableIterator it = immutableListCopyOf.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            final List list = (List) entry.getKey();
            Executor executor = (Executor) ((Optional) entry.getValue()).orNull();
            if (executor != null) {
                executor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.slproto.users.manager.SubscribableList$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        SubscribableList.set$lambda$10(list, i, t);
                    }
                });
            } else {
                list.set(i, t);
            }
        }
        return t2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void set$lambda$10(List list, int $i, Object $t) {
        Intrinsics.checkNotNullParameter(list, "$list");
        list.set($i, $t);
    }

    public int getSize() {
        int size;
        synchronized (this.lock) {
            size = this.backingList.size();
        }
        return size;
    }
}
