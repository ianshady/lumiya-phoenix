package com.lumiyaviewer.lumiya.render.spatial;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;

/* JADX INFO: compiled from: SpatialListEntry.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00028\u0000¢\u0006\u0002\u0010\u0004J\u000e\u0010\n\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0000R\u0012\u0010\u0003\u001a\u00028\u00008\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0005R\u001a\u0010\u0006\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u00008\u0000@\u0000X\u0081\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0000@\u0000X\u0081\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u00008\u0000@\u0000X\u0081\u000e¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/SpatialListEntry;", ExifInterface.GPS_DIRECTION_TRUE, "", "data", "(Ljava/lang/Object;)V", "Ljava/lang/Object;", "next", "node", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTreeNode;", "prev", "getNext", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SpatialListEntry<T> {
    public final T data;
    public SpatialListEntry<T> next;
    public SpatialTreeNode node;
    public SpatialListEntry<T> prev;

    public SpatialListEntry(T t) {
        this.data = t;
    }

    public final SpatialListEntry<T> getNext() {
        return this.next;
    }
}
