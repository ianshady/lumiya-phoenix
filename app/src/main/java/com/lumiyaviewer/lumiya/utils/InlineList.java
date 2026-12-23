package com.lumiyaviewer.lumiya.utils;

import androidx.exifinterface.media.ExifInterface;
import com.lumiyaviewer.lumiya.utils.InlineListEntry;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InlineList.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000*\u000e\b\u0000\u0010\u0001*\b\u0012\u0004\u0012\u0002H\u00010\u00022\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004J\u0015\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\nJ\r\u0010\u000b\u001a\u0004\u0018\u00018\u0000¢\u0006\u0002\u0010\fJ\u0015\u0010\r\u001a\u00020\b2\u0006\u0010\t\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\nJ\u0015\u0010\u000e\u001a\u00020\b2\u0006\u0010\t\u001a\u00028\u0000H\u0016¢\u0006\u0002\u0010\nR\u0012\u0010\u0005\u001a\u0004\u0018\u00018\u0000X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/InlineList;", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;", "", "()V", "first", "Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;", "addEntry", "", "t", "(Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;)V", "getFirst", "()Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;", "removeEntry", "requestEntryRemoval", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InlineList<T extends InlineListEntry<T>> {
    private T first;

    /* BUILD 9.107 (vanishing/clothes conviction):
     * entry moves between lists were unsynchronized.
     * Wearing clothes: PrimCompute
     * (DrawableAvatar.updateAttachmentParts) moved worn
     * entries into the attachment list while the spatial
     * index thread moved the same entries into spatial
     * nodes; interleaved add/remove created a cycle in
     * a node's entry list, and shrinkBoundingBox walked
     * it forever -- PrimCompute queue 347->506,
     * completed frozen, world geometry never computed
     * (vanished) and worn clothes never appeared. One
     * global mutation lock: a move touches two lists
     * and the entry, so per-list locks cannot cover it.
     * Walks see at most one mutation's intermediate
     * state, which cannot form a cycle; shrink/draw
     * walks additionally carry a cycle guard so a
     * corrupt list can never spin a worker forever. */
    static final Object GLOBAL_LOCK = new Object();

    public void addEntry(T t) {
        Intrinsics.checkNotNullParameter(t, "t");
        synchronized (GLOBAL_LOCK) {
            InlineList<T> list = t.getList();
            if (list != this) {
                if (list != null) {
                    list.removeEntry(t);
                }
                t.setNext(this.first);
                t.setPrev(null);
                T t2 = this.first;
                if (t2 != null) {
                    t2.setPrev(t);
                }
                this.first = t;
                t.setList(this);
            }
        }
    }

    public final T getFirst() {
        return this.first;
    }

    public void removeEntry(T t) {
        Intrinsics.checkNotNullParameter(t, "t");
        synchronized (GLOBAL_LOCK) {
        if (t.getList() == this) {
            T t2 = (T) t.getNext();
            T prev = t.getPrev();
            if (prev != null) {
                prev.setNext(t2);
            } else {
                this.first = t2;
            }
            if (t2 != null) {
                t2.setPrev(prev);
            }
            t.setPrev(null);
            t.setNext(null);
            t.setList(null);
        }
        }
    }

    public void requestEntryRemoval(T t) {
        Intrinsics.checkNotNullParameter(t, "t");
    }
}
