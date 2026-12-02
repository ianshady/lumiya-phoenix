package com.lumiyaviewer.lumiya.utils;

import androidx.exifinterface.media.ExifInterface;
import com.lumiyaviewer.lumiya.utils.InlineListEntry;
import kotlin.Metadata;

/* JADX INFO: compiled from: InlineListEntry.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\b\bf\u0018\u0000*\u000e\b\u0000\u0010\u0001*\b\u0012\u0004\u0012\u0002H\u00010\u00002\u00020\u0002J\u0010\u0010\u0003\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0004H&J\u000f\u0010\u0005\u001a\u0004\u0018\u00018\u0000H&¢\u0006\u0002\u0010\u0006J\u000f\u0010\u0007\u001a\u0004\u0018\u00018\u0000H&¢\u0006\u0002\u0010\u0006J\b\u0010\b\u001a\u00020\tH&J\u0018\u0010\n\u001a\u00020\t2\u000e\u0010\u000b\u001a\n\u0012\u0004\u0012\u00028\u0000\u0018\u00010\u0004H&J\u0017\u0010\f\u001a\u00020\t2\b\u0010\r\u001a\u0004\u0018\u00018\u0000H&¢\u0006\u0002\u0010\u000eJ\u0017\u0010\u000f\u001a\u00020\t2\b\u0010\u0010\u001a\u0004\u0018\u00018\u0000H&¢\u0006\u0002\u0010\u000e¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;", ExifInterface.GPS_DIRECTION_TRUE, "", "getList", "Lcom/lumiyaviewer/lumiya/utils/InlineList;", "getNext", "()Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;", "getPrev", "requestEntryRemoval", "", "setList", "list", "setNext", "next", "(Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;)V", "setPrev", "previous", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface InlineListEntry<T extends InlineListEntry<T>> {
    InlineList<T> getList();

    T getNext();

    T getPrev();

    void requestEntryRemoval();

    void setList(InlineList<T> list);

    void setNext(T next);

    void setPrev(T previous);
}
