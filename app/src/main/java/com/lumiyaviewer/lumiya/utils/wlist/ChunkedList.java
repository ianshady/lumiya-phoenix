package com.lumiyaviewer.lumiya.utils.wlist;

import androidx.exifinterface.media.ExifInterface;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.RandomAccess;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ChunkedList.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0000\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\n\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u00022\u00020\u0003:\u0001/B\u0005¢\u0006\u0002\u0010\u0004J\u0014\u0010\u0010\u001a\u00020\u00112\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00028\u00000\u0006J\u0014\u0010\u0013\u001a\u00020\u00112\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00028\u00000\u0006J)\u0010\u0014\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00028\u00002\u0006\u0010\u0016\u001a\u00020\b2\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00028\u00000\u0018¢\u0006\u0002\u0010\u0019J\b\u0010\u001a\u001a\u00020\u0011H\u0002J\b\u0010\u001b\u001a\u00020\u0011H\u0016J\u0016\u0010\u001c\u001a\u00028\u00002\u0006\u0010\u001d\u001a\u00020\bH\u0096\u0002¢\u0006\u0002\u0010\u001eJ\u0006\u0010\u001f\u001a\u00020\bJ\u0006\u0010 \u001a\u00020\bJ\u000e\u0010!\u001a\u00020\b2\u0006\u0010\u001d\u001a\u00020\bJ\u000e\u0010\"\u001a\u00020\b2\u0006\u0010\u001d\u001a\u00020\bJ0\u0010#\u001a\u00020\b2\b\u0010\u0015\u001a\u0004\b\u00028\u00002\u0016\u0010$\u001a\u0012\u0012\u0004\u0012\u00028\u00000%j\b\u0012\u0004\u0012\u00028\u0000`&ø\u0001\u0000¢\u0006\u0002\u0010'J@\u0010(\u001a\u00020\b2\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00028\u00000\u00062\b\u0010\u0015\u001a\u0004\b\u00028\u00002\u0016\u0010$\u001a\u0012\u0012\u0004\u0012\u00028\u00000%j\b\u0012\u0004\u0012\u00028\u0000`&H\u0002ø\u0001\u0000¢\u0006\u0002\u0010)J0\u0010*\u001a\u00020\b2\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00028\u00000\u00062\u0006\u0010\u001d\u001a\u00020\b2\b\u0010\u0015\u001a\u0004\b\u00028\u0000H\u0002ø\u0001\u0000¢\u0006\u0002\u0010+J\b\u0010,\u001a\u00020\u0011H\u0002J\u0010\u0010-\u001a\u00020\u00112\u0006\u0010.\u001a\u00020\bH\u0002R\u001a\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00028\u00000\u00060\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u00020\b8VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u000e\u0010\u000f\u0082\u0002\u0004\n\u0002\b9¨\u00060"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedList;", ExifInterface.LONGITUDE_EAST, "Ljava/util/AbstractList;", "Ljava/util/RandomAccess;", "()V", "chunks", "", "count", "", "lastChunk", "lastChunkIndex", "lastChunkSize", "lastChunkStart", "size", "getSize", "()I", "addChunkAtEnd", "", "list", "addChunkAtStart", "addElement", "element", "maxChunkSize", "chunkFactory", "Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedList$ChunkFactory;", "(Ljava/lang/Object;ILcom/lumiyaviewer/lumiya/utils/wlist/ChunkedList$ChunkFactory;)V", "checkConsistency", "clear", "get", "index", "(I)Ljava/lang/Object;", "removeChunkAtEnd", "removeChunkAtStart", "removeElementsAfter", "removeElementsBefore", "replaceElement", "comparator", "Ljava/util/Comparator;", "Lkotlin/Comparator;", "(Ljava/lang/Object;Ljava/util/Comparator;)I", "replaceElementInChunk", "(Ljava/util/List;Ljava/lang/Object;Ljava/util/Comparator;)I", "replaceFoundElement", "(Ljava/util/List;ILjava/lang/Object;)I", "resetLastPosition", "setLastChunk", "position", "ChunkFactory", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChunkedList<E> extends AbstractList<E> implements RandomAccess {
    private final List<List<E>> chunks = new ArrayList();
    private int count;
    private List<E> lastChunk;
    private int lastChunkIndex;
    private int lastChunkSize;
    private int lastChunkStart;

    /* JADX INFO: compiled from: ChunkedList.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010!\n\u0000\bæ\u0080\u0001\u0018\u0000*\u0004\b\u0001\u0010\u00012\u00020\u0002J\u000e\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004H&¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/wlist/ChunkedList$ChunkFactory;", ExifInterface.LONGITUDE_EAST, "", "createEmptyChunk", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface ChunkFactory<E> {
        List<E> createEmptyChunk();
    }

    @Override // java.util.AbstractList, java.util.List
    public final /* bridge */ E remove(int i) {
        return (E) removeAt(i);
    }

    public /* bridge */ Object removeAt(int p0) {
        return super.remove(p0);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final /* bridge */ int size() {
        return getCount();
    }

    private final void checkConsistency() {
        int newCount = 0;
        Iterator<List<E>> it = this.chunks.iterator();
        while (it.hasNext()) {
            newCount += it.next().size();
        }
        if (!(newCount == this.count)) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("newCount %d, count %d", Arrays.copyOf(new Object[]{Integer.valueOf(newCount), Integer.valueOf(this.count)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new IllegalStateException(str.toString());
        }
    }

    private final int replaceElementInChunk(List<E> list, E element, Comparator<E> comparator) {
        int index;
        if (!list.isEmpty() && (index = Collections.binarySearch(list, element, comparator)) >= 0) {
            return replaceFoundElement(list, index, element);
        }
        return -1;
    }

    private final int replaceFoundElement(List<E> list, int index, E element) {
        list.set(index, element);
        int offset = 0;
        for (List<E> list2 : this.chunks) {
            if (list2 == list) {
                return offset + index;
            }
            offset += list2.size();
        }
        return -1;
    }

    private final void resetLastPosition() {
        this.lastChunk = null;
        checkConsistency();
    }

    private final void setLastChunk(int position) {
        if (position < 0 || position >= this.count) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("index %d, count %d", Arrays.copyOf(new Object[]{Integer.valueOf(position), Integer.valueOf(this.count)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new IndexOutOfBoundsException(str);
        }
        checkConsistency();
        if (this.lastChunk == null) {
            this.lastChunkIndex = 0;
            this.lastChunkStart = 0;
            this.lastChunk = this.chunks.get(this.lastChunkIndex);
            List<E> list = this.lastChunk;
            Intrinsics.checkNotNull(list);
            this.lastChunkSize = list.size();
        }
        while (position < this.lastChunkStart) {
            this.lastChunkIndex--;
            this.lastChunk = this.chunks.get(this.lastChunkIndex);
            List<E> list2 = this.lastChunk;
            Intrinsics.checkNotNull(list2);
            this.lastChunkSize = list2.size();
            this.lastChunkStart -= this.lastChunkSize;
        }
        while (position >= this.lastChunkStart + this.lastChunkSize) {
            this.lastChunkIndex++;
            this.lastChunkStart += this.lastChunkSize;
            if (!(this.lastChunkIndex < this.chunks.size())) {
                StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                String str2 = String.format("lastChunkIndex runaway, position %d, count %d, lastChunkStart %d", Arrays.copyOf(new Object[]{Integer.valueOf(position), Integer.valueOf(this.count), Integer.valueOf(this.lastChunkStart)}, 3));
                Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                throw new IllegalStateException(str2.toString());
            }
            this.lastChunk = this.chunks.get(this.lastChunkIndex);
            List<E> list3 = this.lastChunk;
            Intrinsics.checkNotNull(list3);
            this.lastChunkSize = list3.size();
        }
    }

    public final void addChunkAtEnd(List<E> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.chunks.add(list);
        this.count += list.size();
        resetLastPosition();
    }

    public final void addChunkAtStart(List<E> list) {
        Intrinsics.checkNotNullParameter(list, "list");
        this.chunks.add(0, list);
        this.count += list.size();
        resetLastPosition();
    }

    public final void addElement(E element, int maxChunkSize, ChunkFactory<E> chunkFactory) {
        Intrinsics.checkNotNullParameter(chunkFactory, "chunkFactory");
        List<E> list = !this.chunks.isEmpty() ? this.chunks.get(this.chunks.size() - 1) : null;
        if (list == null || list.size() >= maxChunkSize) {
            List<E> listCreateEmptyChunk = chunkFactory.createEmptyChunk();
            listCreateEmptyChunk.add(element);
            this.chunks.add(listCreateEmptyChunk);
            this.count++;
        } else {
            list.add(element);
            this.count++;
            if (this.lastChunk == list) {
                this.lastChunkSize++;
            }
        }
        checkConsistency();
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        this.chunks.clear();
        this.count = 0;
        resetLastPosition();
    }

    @Override // java.util.AbstractList, java.util.List
    public E get(int index) {
        setLastChunk(index);
        if (index < this.lastChunkStart || index >= this.lastChunkStart + this.lastChunkSize) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("index %d, count %d", Arrays.copyOf(new Object[]{Integer.valueOf(index), Integer.valueOf(this.count)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new IndexOutOfBoundsException(str);
        }
        List<E> list = this.lastChunk;
        Intrinsics.checkNotNull(list);
        return list.get(index - this.lastChunkStart);
    }

    public final int removeChunkAtEnd() {
        if (this.chunks.isEmpty()) {
            return 0;
        }
        List<E> listRemove = this.chunks.remove(this.chunks.size() - 1);
        int removedSize = listRemove != null ? listRemove.size() : 0;
        this.count -= removedSize;
        resetLastPosition();
        return removedSize;
    }

    public final int removeChunkAtStart() {
        if (this.chunks.isEmpty()) {
            return 0;
        }
        List<E> listRemove = this.chunks.remove(0);
        int removedSize = listRemove != null ? listRemove.size() : 0;
        this.count -= removedSize;
        resetLastPosition();
        return removedSize;
    }

    public final int removeElementsAfter(int index) {
        checkConsistency();
        if (index < 0 || index >= this.count) {
            return 0;
        }
        setLastChunk(index);
        if (index < this.lastChunkStart || index >= this.lastChunkStart + this.lastChunkSize) {
            return 0;
        }
        int startRemoveIndex = this.lastChunkIndex + 2;
        int removed = 0;
        int i = this.chunks.size() - 1;
        if (startRemoveIndex <= i) {
            while (true) {
                removed += this.chunks.get(i).size();
                this.chunks.remove(i);
                if (i == startRemoveIndex) {
                    break;
                }
                i--;
            }
        }
        this.count -= removed;
        checkConsistency();
        return removed;
    }

    public final int removeElementsBefore(int index) {
        checkConsistency();
        if (index < 0 || index >= this.count) {
            return 0;
        }
        setLastChunk(index);
        if (index < this.lastChunkStart || index >= this.lastChunkStart + this.lastChunkSize) {
            return 0;
        }
        int chunksToRemove = this.lastChunkIndex - 2;
        int removed = 0;
        for (int chunksToRemove2 = chunksToRemove < 0 ? 0 : chunksToRemove + 1; chunksToRemove2 > 0; chunksToRemove2--) {
            removed += this.chunks.get(0).size();
            this.chunks.remove(0);
        }
        this.count -= removed;
        resetLastPosition();
        return removed;
    }

    public final int replaceElement(E element, Comparator<E> comparator) {
        Intrinsics.checkNotNullParameter(element, "element");
        Intrinsics.checkNotNullParameter(comparator, "comparator");
        if (this.chunks.isEmpty()) {
            return -1;
        }
        int chunkIndex = this.chunks.size() / 2;
        int direction = 0;
        while (true) {
            List<E> list = this.chunks.get(chunkIndex);
            if (!list.isEmpty()) {
                int vsFirst = comparator.compare(element, list.get(0));
                if (vsFirst == 0) {
                    return replaceFoundElement(list, 0, element);
                }
                if (vsFirst < 0) {
                    int next = chunkIndex - 1;
                    if (next < 0) {
                        return -1;
                    }
                    direction = -1;
                    chunkIndex = next;
                } else {
                    int vsLast = comparator.compare(element, list.get(list.size() - 1));
                    if (vsLast == 0) {
                        return replaceFoundElement(list, list.size() - 1, element);
                    }
                    if (vsLast <= 0) {
                        return replaceElementInChunk(list, element, comparator);
                    }
                    int next2 = chunkIndex + 1;
                    if (next2 >= this.chunks.size()) {
                        return -1;
                    }
                    direction = 1;
                    chunkIndex = next2;
                }
            } else if (direction < 0) {
                int next3 = chunkIndex - 1;
                if (next3 < 0) {
                    return -1;
                }
                chunkIndex = next3;
            } else if (direction > 0) {
                int next4 = chunkIndex + 1;
                if (next4 >= this.chunks.size()) {
                    return -1;
                }
                chunkIndex = next4;
            } else {
                int next5 = -1;
                int size = this.chunks.size();
                for (int i = 0; i < size; i++) {
                    if (!this.chunks.get(i).isEmpty()) {
                        next5 = i;
                        break;
                    }
                }
                if (next5 == -1) {
                    return -1;
                }
                chunkIndex = next5;
            }
        }
    }

    /* JADX INFO: renamed from: getSize, reason: from getter */
    public int getCount() {
        return this.count;
    }
}
