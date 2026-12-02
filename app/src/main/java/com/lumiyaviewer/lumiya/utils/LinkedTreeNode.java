package com.lumiyaviewer.lumiya.utils;

import androidx.exifinterface.media.ExifInterface;
import java.util.Iterator;
import java.util.NoSuchElementException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.markers.KMappedMarker;

/* JADX INFO: compiled from: LinkedTreeNode.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001c\n\u0002\b\n\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010(\n\u0002\b\u0004\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002:\u0001\u0019B\r\u0012\u0006\u0010\u0003\u001a\u00028\u0000¢\u0006\u0002\u0010\u0004J\u0014\u0010\f\u001a\u00020\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00028\u00000\u0000J\u000e\u0010\u000f\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000J\u000e\u0010\u0010\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000J\r\u0010\u0011\u001a\u0004\u0018\u00018\u0000¢\u0006\u0002\u0010\u0006J\u0012\u0010\u0012\u001a\u00020\u00132\n\u0010\u000e\u001a\u0006\u0012\u0002\b\u00030\u0000J\u0006\u0010\u0014\u001a\u00020\u0013J\u000f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00028\u00000\u0016H\u0096\u0002J\u0014\u0010\u0017\u001a\u00020\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00028\u00000\u0000J\u0006\u0010\u0018\u001a\u00020\rR\u0013\u0010\u0003\u001a\u00028\u0000¢\u0006\n\n\u0002\u0010\u0007\u001a\u0004\b\u0005\u0010\u0006R\u0016\u0010\b\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000b\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;", ExifInterface.GPS_DIRECTION_TRUE, "", "dataObject", "(Ljava/lang/Object;)V", "getDataObject", "()Ljava/lang/Object;", "Ljava/lang/Object;", "firstChild", "nextChild", "parentObject", "prevChild", "addChild", "", "child", "getFirstChild", "getNextChild", "getParent", "hasChild", "", "hasChildren", "iterator", "", "removeChild", "unlinkFromParent", "LinkedTreeIterator", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LinkedTreeNode<T> implements Iterable<T>, KMappedMarker {
    private final T dataObject;
    private LinkedTreeNode<T> firstChild;
    private LinkedTreeNode<T> nextChild;
    private LinkedTreeNode<T> parentObject;
    private LinkedTreeNode<T> prevChild;

    public LinkedTreeNode(T t) {
        this.dataObject = t;
    }

    public final T getDataObject() {
        return this.dataObject;
    }

    /* JADX INFO: compiled from: LinkedTreeNode.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010(\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\u0018\u0000*\u0004\b\u0001\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B\u0013\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004¢\u0006\u0002\u0010\u0005J\t\u0010\b\u001a\u00020\u0007H\u0096\u0002J\u000e\u0010\t\u001a\u00028\u0001H\u0096\u0002¢\u0006\u0002\u0010\nR\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode$LinkedTreeIterator;", ExifInterface.GPS_DIRECTION_TRUE, "", "node", "Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;", "(Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;)V", "isFirst", "", "hasNext", "next", "()Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class LinkedTreeIterator<T> implements Iterator<T>, KMappedMarker {
        private boolean isFirst;
        private LinkedTreeNode<T> node;

        @Override // java.util.Iterator
        public void remove() {
            throw new UnsupportedOperationException("Operation is not supported for read-only collection");
        }

        public LinkedTreeIterator(LinkedTreeNode<T> node) {
            Intrinsics.checkNotNullParameter(node, "node");
            this.node = node;
            this.isFirst = true;
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            if (this.isFirst) {
                if (((LinkedTreeNode) this.node).firstChild != null) {
                    return true;
                }
            } else if (((LinkedTreeNode) this.node).nextChild != null) {
                return true;
            }
            return false;
        }

        @Override // java.util.Iterator
        public T next() {
            if (this.isFirst) {
                LinkedTreeNode<T> linkedTreeNode = ((LinkedTreeNode) this.node).firstChild;
                if (linkedTreeNode == null) {
                    throw new NoSuchElementException();
                }
                this.node = linkedTreeNode;
                this.isFirst = false;
            } else {
                LinkedTreeNode<T> linkedTreeNode2 = ((LinkedTreeNode) this.node).nextChild;
                if (linkedTreeNode2 == null) {
                    throw new NoSuchElementException();
                }
                this.node = linkedTreeNode2;
            }
            return this.node.getDataObject();
        }
    }

    public final synchronized void addChild(LinkedTreeNode<T> child) {
        Intrinsics.checkNotNullParameter(child, "child");
        if (child.parentObject != this) {
            child.unlinkFromParent();
            child.parentObject = this;
            child.prevChild = null;
            child.nextChild = this.firstChild;
            this.firstChild = child;
            LinkedTreeNode<T> linkedTreeNode = child.nextChild;
            if (linkedTreeNode != null) {
                linkedTreeNode.prevChild = child;
            }
        }
    }

    public final synchronized LinkedTreeNode<T> getFirstChild() {
        return this.firstChild;
    }

    public final synchronized LinkedTreeNode<T> getNextChild() {
        return this.nextChild;
    }

    public final synchronized T getParent() {
        LinkedTreeNode<T> linkedTreeNode;
        linkedTreeNode = this.parentObject;
        return linkedTreeNode != null ? linkedTreeNode.dataObject : null;
    }

    public final synchronized boolean hasChild(LinkedTreeNode<?> child) {
        Intrinsics.checkNotNullParameter(child, "child");
        return child.parentObject == this;
    }

    public final synchronized boolean hasChildren() {
        return this.firstChild != null;
    }

    @Override // java.lang.Iterable
    public Iterator<T> iterator() {
        return new LinkedTreeIterator(this);
    }

    public final synchronized void removeChild(LinkedTreeNode<T> child) {
        Intrinsics.checkNotNullParameter(child, "child");
        if (child.parentObject == this) {
            child.unlinkFromParent();
        }
    }

    public final synchronized void unlinkFromParent() {
        LinkedTreeNode<T> linkedTreeNode = this.parentObject;
        if (linkedTreeNode == null) {
            return;
        }
        LinkedTreeNode<T> linkedTreeNode2 = this.prevChild;
        LinkedTreeNode<T> linkedTreeNode3 = this.nextChild;
        if (linkedTreeNode2 != null) {
            linkedTreeNode2.nextChild = linkedTreeNode3;
        } else {
            linkedTreeNode.firstChild = linkedTreeNode3;
        }
        if (linkedTreeNode3 != null) {
            linkedTreeNode3.prevChild = linkedTreeNode2;
        }
        this.parentObject = null;
    }
}
