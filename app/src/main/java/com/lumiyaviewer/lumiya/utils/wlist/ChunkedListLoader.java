package com.lumiyaviewer.lumiya.utils.wlist;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.collect.Lists;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.utils.Identifiable;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.RandomAccess;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChunkedListLoader.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\b\n\u0002\u0010%\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\b\u0011\b\u0016\u0018\u0000*\u000e\b\u0000\u0010\u0001*\b\u0012\u0004\u0012\u00020\u00030\u00022\b\u0012\u0004\u0012\u0002H\u00010\u00042\b\u0012\u0004\u0012\u0002H\u00010\u00052\u00020\u0006:\u0002CDB%\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u000e¢\u0006\u0002\u0010\u000fJ\u0013\u0010/\u001a\u0002002\u0006\u00101\u001a\u00028\u0000¢\u0006\u0002\u00102J\u000e\u00103\u001a\b\u0012\u0004\u0012\u00028\u000004H\u0016J\u0016\u00105\u001a\u00028\u00002\u0006\u00106\u001a\u00020\bH\u0096\u0002¢\u0006\u0002\u00107J\u0006\u00108\u001a\u00020\fJ&\u00109\u001a\b\u0012\u0004\u0012\u00028\u00000\u001a2\u0006\u0010:\u001a\u00020\b2\u0006\u0010;\u001a\u00020\u00032\u0006\u0010<\u001a\u00020\fH\u0014J\u0006\u0010=\u001a\u000200J\u0006\u0010>\u001a\u000200J\u0016\u0010?\u001a\u0002002\u0006\u0010@\u001a\u00020\b2\u0006\u0010A\u001a\u00020\bJ\u0013\u0010B\u001a\u0002002\u0006\u00101\u001a\u00028\u0000¢\u0006\u0002\u00102R\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00028\u00000\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00028\u00000\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00028\u00000\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0019\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u001e\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020!X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020%X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020!X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010)\u001a\u00020\b8VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b*\u0010+R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010-\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00028\u00000.X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006E"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader;", ExifInterface.LONGITUDE_EAST, "Lcom/lumiyaviewer/lumiya/utils/Identifiable;", "", "Ljava/util/AbstractList;", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedList$ChunkFactory;", "Ljava/util/RandomAccess;", "windowSize", "", "executor", "Ljava/util/concurrent/Executor;", "startFromStart", "", "listener", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;", "(ILjava/util/concurrent/Executor;ZLcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;)V", "addedElements", "Ljava/util/concurrent/ConcurrentLinkedQueue;", "chatMessageComparator", "Ljava/util/Comparator;", "hasAbove", "hasBelow", "items", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedList;", "listenerExecutor", "loadAboveResult", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$LoadResult;", "loadAboveTopmostId", "loadAboveWanted", "loadBelowLastId", "loadBelowResult", "loadBelowWanted", "loadMoreData", "Ljava/lang/Runnable;", "loadRequested", "Ljava/util/concurrent/atomic/AtomicBoolean;", "lock", "", "processUpdate", "reloadAccepted", "reloadRequested", "size", "getSize", "()I", "updatePosted", "updatedElements", "", "addElement", "", "e", "(Lcom/lumiyaviewer/lumiya/utils/Identifiable;)V", "createEmptyChunk", "", "get", "index", "(I)Lcom/lumiyaviewer/lumiya/utils/Identifiable;", "hasMoreItemsAtBottom", "loadInBackground", "count", "fromId", "forward", "postUpdate", "reload", "setVisibleRange", "first", "last", "updateElement", "EventListener", "LoadResult", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChunkedListLoader<E extends Identifiable<Long>> extends AbstractList<E> implements ChunkedList.ChunkFactory<E>, RandomAccess {
    private final ConcurrentLinkedQueue<E> addedElements;
    private final Comparator<E> chatMessageComparator;
    private final Executor executor;
    private boolean hasAbove;
    private boolean hasBelow;
    private ChunkedList<E> items;
    private final EventListener listener;
    private final Executor listenerExecutor;
    private LoadResult<E> loadAboveResult;
    private long loadAboveTopmostId;
    private boolean loadAboveWanted;
    private long loadBelowLastId;
    private LoadResult<E> loadBelowResult;
    private boolean loadBelowWanted;
    private final Runnable loadMoreData;
    private final AtomicBoolean loadRequested;
    private final Object lock;
    private final Runnable processUpdate;
    private final AtomicBoolean reloadAccepted;
    private final AtomicBoolean reloadRequested;
    private final boolean startFromStart;
    private final AtomicBoolean updatePosted;
    private final Map<Long, E> updatedElements;
    private final int windowSize;

    /* JADX INFO: compiled from: ChunkedListLoader.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\bf\u0018\u00002\u00020\u0001J\b\u0010\u0006\u001a\u00020\u0007H&J\u0010\u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\nH&J\u0018\u0010\u000b\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\nH&J\u0018\u0010\u000e\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\nH&J\b\u0010\u000f\u001a\u00020\u0007H&R\u0012\u0010\u0002\u001a\u00020\u0003X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0004\u0010\u0005¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$EventListener;", "", "listEventsExecutor", "Ljava/util/concurrent/Executor;", "getListEventsExecutor", "()Ljava/util/concurrent/Executor;", "onListItemAddedAtEnd", "", "onListItemChanged", "index", "", "onListItemsAdded", "start", "count", "onListItemsRemoved", "onListReloaded", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface EventListener {
        Executor getListEventsExecutor();

        void onListItemAddedAtEnd();

        void onListItemChanged(int index);

        void onListItemsAdded(int start, int count);

        void onListItemsRemoved(int start, int count);

        void onListReloaded();
    }

    public /* bridge */ boolean contains(Identifiable<?> identifiable) {
        return super.contains((Object) identifiable);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ boolean contains(Object element) {
        if (element == null ? true : element instanceof Identifiable) {
            return contains((Identifiable<?>) element);
        }
        return false;
    }

    public /* bridge */ int indexOf(Identifiable<?> identifiable) {
        return super.indexOf((Object) identifiable);
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ int indexOf(Object element) {
        if (element == null ? true : element instanceof Identifiable) {
            return indexOf((Identifiable<?>) element);
        }
        return -1;
    }

    public /* bridge */ int lastIndexOf(Identifiable<?> identifiable) {
        return super.lastIndexOf((Object) identifiable);
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ int lastIndexOf(Object element) {
        if (element == null ? true : element instanceof Identifiable) {
            return lastIndexOf((Identifiable<?>) element);
        }
        return -1;
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ E remove(int i) {
        return (E) removeAt(i);
    }

    public /* bridge */ boolean remove(Identifiable<?> identifiable) {
        return super.remove((Object) identifiable);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ boolean remove(Object element) {
        if (element == null ? true : element instanceof Identifiable) {
            return remove((Identifiable<?>) element);
        }
        return false;
    }

    public /* bridge */ Identifiable<?> removeAt(int p0) {
        return (Identifiable) super.remove(p0);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ int size() {
        return getSize();
    }

    public ChunkedListLoader(int windowSize, Executor executor, boolean startFromStart, EventListener listener) {
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(listener, "listener");
        this.windowSize = windowSize;
        this.executor = executor;
        this.startFromStart = startFromStart;
        this.listener = listener;
        this.listenerExecutor = this.listener.getListEventsExecutor();
        this.addedElements = new ConcurrentLinkedQueue<>();
        this.updatePosted = new AtomicBoolean();
        this.loadRequested = new AtomicBoolean();
        this.reloadRequested = new AtomicBoolean();
        this.reloadAccepted = new AtomicBoolean();
        this.lock = new Object();
        this.updatedElements = new HashMap();
        this.loadMoreData = new Runnable() { // from class: com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                ChunkedListLoader.loadMoreData$lambda$4(ChunkedListLoader.this);
            }
        };
        this.processUpdate = new Runnable() { // from class: com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ChunkedListLoader.processUpdate$lambda$9(ChunkedListLoader.this);
            }
        };
        this.chatMessageComparator = new Comparator() { // from class: com.lumiyaviewer.lumiya.utils.wlist.ChunkedListLoader$$ExternalSyntheticLambda2
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return ChunkedListLoader.chatMessageComparator$lambda$10((Identifiable) obj, (Identifiable) obj2);
            }
        };
        this.items = new ChunkedList<>();
        this.hasAbove = true;
        this.hasBelow = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final <E extends Identifiable<Long>> void loadMoreData$lambda$4(ChunkedListLoader<E> this$0) {
        boolean z;
        boolean needAbove;
        long aboveId;
        boolean needBelow;
        long belowId;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Debug.Printf("ChatView: processing loadMoreData(), reloadRequested %b", Boolean.valueOf(this$0.reloadRequested.get()));
        this$0.loadRequested.set(false);
        synchronized (this$0.lock) {
            z = true;
            needAbove = this$0.loadAboveWanted && this$0.loadAboveResult == null && !this$0.reloadRequested.get();
            aboveId = this$0.loadAboveTopmostId;
            Unit unit = Unit.INSTANCE;
        }
        boolean didLoad = false;
        if (needAbove) {
            LoadResult loadResultLoadInBackground = this$0.loadInBackground(this$0.windowSize, aboveId, false);
            synchronized (this$0.lock) {
                this$0.loadAboveResult = loadResultLoadInBackground;
                Unit unit2 = Unit.INSTANCE;
            }
            didLoad = true;
        }
        synchronized (this$0.lock) {
            needBelow = this$0.loadBelowWanted && this$0.loadBelowResult == null && !this$0.reloadRequested.get();
            belowId = this$0.loadBelowLastId;
            Unit unit3 = Unit.INSTANCE;
        }
        if (needBelow) {
            LoadResult loadResultLoadInBackground2 = this$0.loadInBackground(this$0.windowSize, belowId, true);
            synchronized (this$0.lock) {
                this$0.loadBelowResult = loadResultLoadInBackground2;
                Unit unit4 = Unit.INSTANCE;
            }
            didLoad = true;
        }
        if (this$0.reloadRequested.getAndSet(false)) {
            this$0.reloadAccepted.set(true);
        } else {
            z = didLoad;
        }
        boolean shouldPostUpdate = z;
        if (shouldPostUpdate) {
            this$0.postUpdate();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final <E extends Identifiable<Long>> void processUpdate$lambda$9(ChunkedListLoader<E> this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        int addedBelow = 0;
        this$0.updatePosted.set(false);
        Debug.Printf("ChatView: processUpdate, reloadAccepted: %b", Boolean.valueOf(this$0.reloadAccepted.get()));
        if (this$0.reloadAccepted.getAndSet(false)) {
            synchronized (this$0.lock) {
                this$0.loadAboveWanted = false;
                this$0.loadAboveResult = null;
                this$0.loadBelowResult = null;
                this$0.loadBelowWanted = false;
                Unit unit = Unit.INSTANCE;
            }
            this$0.hasAbove = true;
            this$0.hasBelow = true;
            this$0.addedElements.clear();
            this$0.items.clear();
            this$0.listener.onListReloaded();
            return;
        }
        LoadResult loadResult = null;
        synchronized (this$0.lock) {
            LoadResult loadResult2 = this$0.loadAboveResult;
            if (loadResult2 != null) {
                loadResult = loadResult2;
                this$0.loadAboveResult = null;
                this$0.loadAboveWanted = false;
            }
            Unit unit2 = Unit.INSTANCE;
        }
        int addedAbove = 0;
        if (loadResult != null) {
            addedAbove = loadResult.getEntries().size();
            ChunkedList<E> chunkedList = this$0.items;
            List listReverse = Lists.reverse(loadResult.getEntries());
            Intrinsics.checkNotNullExpressionValue(listReverse, "reverse(...)");
            chunkedList.addChunkAtStart(CollectionsKt.toMutableList((Collection) listReverse));
            this$0.hasAbove = loadResult.getHasMore();
            if (loadResult.getFromId() == Long.MAX_VALUE) {
                this$0.hasBelow = false;
            }
        }
        if (addedAbove != 0) {
            this$0.listener.onListItemsAdded(0, addedAbove);
        }
        int prevSize = this$0.items.size();
        LoadResult loadResult3 = null;
        synchronized (this$0.lock) {
            LoadResult loadResult4 = this$0.loadBelowResult;
            if (loadResult4 != null) {
                loadResult3 = loadResult4;
                this$0.loadBelowResult = null;
                this$0.loadBelowWanted = false;
            }
            Unit unit3 = Unit.INSTANCE;
        }
        if (loadResult3 != null) {
            int sz = loadResult3.getEntries().size();
            this$0.items.addChunkAtEnd(CollectionsKt.toMutableList((Collection) loadResult3.getEntries()));
            this$0.hasBelow = loadResult3.getHasMore();
            if (loadResult3.getFromId() == 0) {
                this$0.hasAbove = false;
            }
            addedBelow = sz;
        }
        boolean addedAtEnd = false;
        while (true) {
            E ePoll = this$0.addedElements.poll();
            if (ePoll == null) {
                break;
            }
            long lastId = this$0.items.size() > 0 ? ((Number) this$0.items.get(this$0.items.size() - 1).getId()).longValue() : -1L;
            Debug.Printf("ChatView: added element: id %d, lastId %d, hasBelow %b", ePoll.getId(), Long.valueOf(lastId), Boolean.valueOf(this$0.hasBelow));
            if (!this$0.hasBelow && ((Number) ePoll.getId()).longValue() > lastId) {
                this$0.items.addElement(ePoll, this$0.windowSize, this$0);
                addedBelow++;
                addedAtEnd = true;
            }
        }
        if (addedBelow != 0) {
            this$0.listener.onListItemsAdded(prevSize, addedBelow);
        }
        if (addedAtEnd) {
            this$0.listener.onListItemAddedAtEnd();
        }
        while (true) {
            E value = null;
            synchronized (this$0.lock) {
                Iterator<Map.Entry<Long, E>> it = this$0.updatedElements.entrySet().iterator();
                if (it.hasNext()) {
                    value = it.next().getValue();
                    it.remove();
                }
                Unit unit4 = Unit.INSTANCE;
            }
            if (value == null) {
                return;
            }
            int replacedIndex = this$0.items.replaceElement(value, this$0.chatMessageComparator);
            Debug.Printf("ChunkedListLoader: replace: replacedIndex is %d", Integer.valueOf(replacedIndex));
            if (replacedIndex >= 0) {
                this$0.listener.onListItemChanged(replacedIndex);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int chatMessageComparator$lambda$10(Identifiable a, Identifiable b) {
        return Long.signum(((Number) a.getId()).longValue() - ((Number) b.getId()).longValue());
    }

    /* JADX INFO: compiled from: ChunkedListLoader.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\b\b\u0014\u0018\u0000*\u0004\b\u0001\u0010\u00012\u00020\u0002B#\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tR\u0017\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000f¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedListLoader$LoadResult;", ExifInterface.LONGITUDE_EAST, "", "entries", "", "hasMore", "", "fromId", "", "(Ljava/util/List;ZJ)V", "getEntries", "()Ljava/util/List;", "getFromId", "()J", "getHasMore", "()Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    protected static class LoadResult<E> {
        private final List<E> entries;
        private final long fromId;
        private final boolean hasMore;

        /* JADX WARN: Multi-variable type inference failed */
        public LoadResult(List<? extends E> entries, boolean hasMore, long fromId) {
            Intrinsics.checkNotNullParameter(entries, "entries");
            this.entries = (List<E>) (List) entries;
            this.hasMore = hasMore;
            this.fromId = fromId;
        }

        public final List<E> getEntries() {
            return this.entries;
        }

        public final boolean getHasMore() {
            return this.hasMore;
        }

        public final long getFromId() {
            return this.fromId;
        }
    }

    public final void postUpdate() {
        if (!this.updatePosted.compareAndSet(false, true)) {
            Debug.Printf("ChatView: processUpdate () already requested", new Object[0]);
        } else {
            Debug.Printf("ChatView: requesting processUpdate ()", new Object[0]);
            this.listenerExecutor.execute(this.processUpdate);
        }
    }

    public final void addElement(E e) {
        Intrinsics.checkNotNullParameter(e, "e");
        Debug.Printf("ChatView: addElement: adding element with id %d", e.getId());
        this.addedElements.add(e);
        postUpdate();
    }

    @Override // com.lumiyaviewer.lumiya.utils.wlist.ChunkedList.ChunkFactory
    public List<E> createEmptyChunk() {
        return new ArrayList(this.windowSize);
    }

    @Override // java.util.AbstractList, java.util.List
    public E get(int index) {
        return this.items.get(index);
    }

    /* JADX INFO: renamed from: hasMoreItemsAtBottom, reason: from getter */
    public final boolean getHasBelow() {
        return this.hasBelow;
    }

    protected LoadResult<E> loadInBackground(int count, long fromId, boolean forward) {
        return new LoadResult<>(new ArrayList(0), false, fromId);
    }

    public final void reload() {
        this.reloadRequested.set(true);
        if (this.loadRequested.compareAndSet(false, true)) {
            this.executor.execute(this.loadMoreData);
        }
    }

    public final void setVisibleRange(int first, int last) {
        boolean canTrim;
        int removed;
        boolean canTrim2;
        boolean shouldLoad = false;
        synchronized (this.lock) {
            Debug.Printf("ChatView: new visible range %d, %d size %d above possible %s below possible %s", Integer.valueOf(first), Integer.valueOf(last), Integer.valueOf(this.items.size()), (this.loadAboveWanted || this.loadAboveResult != null) ? "no" : "yes", (this.loadBelowWanted || this.loadBelowResult != null) ? "no" : "yes");
            Unit unit = Unit.INSTANCE;
        }
        if (this.items.size() > 0) {
            if (first <= 0 && this.hasAbove) {
                synchronized (this.lock) {
                    if (!this.loadAboveWanted && this.loadAboveResult == null) {
                        this.loadAboveTopmostId = ((Number) this.items.get(0).getId()).longValue();
                        this.loadAboveWanted = true;
                        Debug.Printf("ChatView: requesting load above id %d", Long.valueOf(this.loadAboveTopmostId));
                        shouldLoad = true;
                    }
                    Unit unit2 = Unit.INSTANCE;
                }
            } else if (first > 0) {
                synchronized (this.lock) {
                    canTrim = !this.loadAboveWanted && this.loadAboveResult == null;
                    Unit unit3 = Unit.INSTANCE;
                }
                if (canTrim && (removed = this.items.removeElementsBefore(first)) != 0) {
                    this.hasAbove = true;
                    this.listener.onListItemsRemoved(0, removed);
                }
            }
            if (last >= this.items.size() - 1 && this.hasBelow) {
                synchronized (this.lock) {
                    if (!this.loadBelowWanted && this.loadBelowResult == null) {
                        this.loadBelowLastId = ((Number) this.items.get(this.items.size() - 1).getId()).longValue();
                        this.loadBelowWanted = true;
                        Debug.Printf("ChatView: requesting load below id %d", Long.valueOf(this.loadBelowLastId));
                        shouldLoad = true;
                    }
                    Unit unit4 = Unit.INSTANCE;
                }
            } else {
                if (last >= 0 && last < this.items.size() - 1) {
                    synchronized (this.lock) {
                        canTrim2 = !this.loadBelowWanted && this.loadBelowResult == null;
                        Unit unit5 = Unit.INSTANCE;
                    }
                    if (canTrim2) {
                        int prevSize = this.items.size();
                        int removed2 = this.items.removeElementsAfter(last);
                        if (removed2 != 0) {
                            this.hasBelow = true;
                            this.listener.onListItemsRemoved(prevSize - removed2, removed2);
                        }
                    }
                }
            }
        } else {
            boolean canTrim3 = this.startFromStart;
            if (canTrim3) {
                if (this.hasBelow) {
                    synchronized (this.lock) {
                        if (!this.loadBelowWanted && this.loadBelowResult == null) {
                            this.loadBelowLastId = 0L;
                            this.loadBelowWanted = true;
                            Debug.Printf("ChatView: requesting load below id %d", Long.valueOf(this.loadBelowLastId));
                            shouldLoad = true;
                        }
                        Unit unit6 = Unit.INSTANCE;
                    }
                }
            } else if (this.hasAbove) {
                synchronized (this.lock) {
                    if (!this.loadAboveWanted && this.loadAboveResult == null) {
                        this.loadAboveTopmostId = Long.MAX_VALUE;
                        this.loadAboveWanted = true;
                        Debug.Printf("ChatView: requesting load above id %d", Long.valueOf(this.loadAboveTopmostId));
                        shouldLoad = true;
                    }
                    Unit unit7 = Unit.INSTANCE;
                }
            }
        }
        if (shouldLoad) {
            if (!this.loadRequested.compareAndSet(false, true)) {
                Debug.Printf("ChatView: loadMoreData() already requested", new Object[0]);
            } else {
                Debug.Printf("ChatView: requesting loadMoreData ()", new Object[0]);
                this.executor.execute(this.loadMoreData);
            }
        }
    }

    public int getSize() {
        return this.items.size();
    }

    public final void updateElement(E e) {
        Intrinsics.checkNotNullParameter(e, "e");
        Debug.Printf("ChatView: addElement: updated element with id %d", e.getId());
        synchronized (this.lock) {
            this.updatedElements.put((Long) e.getId(), e);
            Unit unit = Unit.INSTANCE;
        }
        postUpdate();
    }
}
