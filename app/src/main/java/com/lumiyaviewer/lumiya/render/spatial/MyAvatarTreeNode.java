package com.lumiyaviewer.lumiya.render.spatial;

import com.lumiyaviewer.lumiya.utils.InlineList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MyAvatarTreeNode.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u000f\b\u0000\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u0010\u0010\n\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\u0002H\u0016J\u0010\u0010\f\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\u0002H\u0016J\u0010\u0010\r\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\u0002H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/spatial/MyAvatarTreeNode;", "Lcom/lumiyaviewer/lumiya/utils/InlineList;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListEntry;", "spatialTree", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTree;", "(Lcom/lumiyaviewer/lumiya/render/spatial/SpatialTree;)V", "addDrawables", "", "drawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "addEntry", "drawListEntry", "removeEntry", "requestEntryRemoval", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MyAvatarTreeNode extends InlineList<DrawListEntry> {
    private final SpatialTree spatialTree;

    public MyAvatarTreeNode(SpatialTree spatialTree) {
        Intrinsics.checkNotNullParameter(spatialTree, "spatialTree");
        this.spatialTree = spatialTree;
    }

    public final void addDrawables(DrawList drawList) {
        Intrinsics.checkNotNullParameter(drawList, "drawList");
        /* BUILD 9.122 GC: generation cycle guard,
         * no per-rebuild IdentityHashMap. */
        int gen = this.spatialTree.addGen;
        for (DrawListEntry entry = getFirst();
                entry != null && entry.cycleGen != gen;
                entry = entry.getNext()) {
            entry.cycleGen = gen;
            entry.inListGen = gen;
            entry.addToDrawList(drawList);
        }
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void addEntry(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        super.addEntry(drawListEntry);
        this.spatialTree.setDrawListChanged();
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void removeEntry(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        super.removeEntry(drawListEntry);
        this.spatialTree.setDrawListChanged();
    }

    @Override // com.lumiyaviewer.lumiya.utils.InlineList
    public void requestEntryRemoval(DrawListEntry drawListEntry) {
        Intrinsics.checkNotNullParameter(drawListEntry, "drawListEntry");
        this.spatialTree.getSpatialObjectIndex().requestEntryRemoval(drawListEntry);
    }
}
