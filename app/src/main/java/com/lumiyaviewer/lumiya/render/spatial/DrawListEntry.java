package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.utils.InlineList;
import com.lumiyaviewer.lumiya.utils.InlineListEntry;
import kotlin.Metadata;

/* JADX INFO: compiled from: DrawListEntry.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\b&\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH&J\u0010\u0010\r\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\u0006H\u0016J\n\u0010\u000e\u001a\u0004\u0018\u00010\u0000H\u0016J\n\u0010\u000f\u001a\u0004\u0018\u00010\u0000H\u0016J\b\u0010\u0010\u001a\u00020\nH\u0016J\u0018\u0010\u0011\u001a\u00020\n2\u000e\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\u0006H\u0016J\u0012\u0010\u0012\u001a\u00020\n2\b\u0010\u0007\u001a\u0004\u0018\u00010\u0000H\u0016J\u0012\u0010\u0013\u001a\u00020\n2\b\u0010\u0014\u001a\u0004\u0018\u00010\u0000H\u0016R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0000\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0000X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "Lcom/lumiyaviewer/lumiya/utils/InlineListEntry;", "()V", "boundingBox", "", "list", "Lcom/lumiyaviewer/lumiya/utils/InlineList;", "next", "prev", "addToDrawList", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "getList", "getNext", "getPrev", "requestEntryRemoval", "setList", "setNext", "setPrev", "previous", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class DrawListEntry implements InlineListEntry<DrawListEntry> {
    public final float[] boundingBox = new float[6];
    /* BUILD 9.122 spatial/GC: addDrawables generation
     * stamps replacing the per-node IdentityHashMap
     * cycle guard (allocated per node per rebuild).
     * cycleGen: last generation that visited this
     * entry; inListGen: last generation that actually
     * added it to the draw list (not culled). The
     * visible-moved suppression in SpatialObjectIndex
     * reads inListGen vs the tree's last completed
     * generation. Spatial-thread confined. */
    public int cycleGen;
    public int inListGen;
    private volatile InlineList<DrawListEntry> list;
    private DrawListEntry next;
    private DrawListEntry prev;

    public abstract void addToDrawList(DrawList drawList);

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public InlineList<DrawListEntry> getList() {
        return this.list;
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public DrawListEntry getNext() {
        return this.next;
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public DrawListEntry getPrev() {
        return this.prev;
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public void requestEntryRemoval() {
        InlineList<DrawListEntry> inlineList = this.list;
        if (inlineList != null) {
            inlineList.requestEntryRemoval(this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public void setList(InlineList<DrawListEntry> list) {
        this.list = list;
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public void setNext(DrawListEntry next) {
        this.next = next;
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineListEntry
    public void setPrev(DrawListEntry previous) {
        this.prev = previous;
    }
}
