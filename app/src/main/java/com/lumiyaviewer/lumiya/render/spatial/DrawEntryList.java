package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.utils.InlineList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawEntryList.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0001\tB\u000f\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004¢\u0006\u0002\u0010\u0005J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0002H\u0016R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList;", "Lcom/lumiyaviewer/lumiya/utils/InlineList;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "listener", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList$EntryRemovalListener;", "(Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList$EntryRemovalListener;)V", "requestEntryRemoval", "", "drawListEntry", "EntryRemovalListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawEntryList extends InlineList<DrawListEntry> {
    private final EntryRemovalListener listener;

    /* JADX INFO: compiled from: DrawEntryList.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawEntryList$EntryRemovalListener;", "", "onEntryRemovalRequested", "", "drawListEntry", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface EntryRemovalListener {
        void onEntryRemovalRequested(DrawListEntry drawListEntry);
    }

    public DrawEntryList(EntryRemovalListener listener) {
        this.listener = listener;
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void requestEntryRemoval(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        EntryRemovalListener entryRemovalListener = this.listener;
        if (entryRemovalListener != null) {
            entryRemovalListener.onEntryRemovalRequested(drawListEntry);
        }
    }
}
