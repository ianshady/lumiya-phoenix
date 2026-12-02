package com.lumiyaviewer.lumiya.slproto.events;

import java.util.Set;
import kotlin.Metadata;

/* JADX INFO: compiled from: SLInventoryUpdatedEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\"\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\u0018\u00002\u00020\u0001B-\u0012\u000e\u0010\u0002\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003\u0012\u000e\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u0010\t\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u0004J\u000e\u0010\u000b\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u0004J\u0006\u0010\f\u001a\u00020\u0007R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0002\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLInventoryUpdatedEvent;", "", "updatedFolders", "", "", "updatedItems", "needsReload", "", "(Ljava/util/Set;Ljava/util/Set;Z)V", "isFolderUpdated", "j", "isItemUpdated", "isReloadNeeded", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLInventoryUpdatedEvent {
    private final boolean needsReload;
    private final Set<Long> updatedFolders;
    private final Set<Long> updatedItems;

    public SLInventoryUpdatedEvent(Set<Long> set, Set<Long> set2, boolean needsReload) {
        this.updatedFolders = set;
        this.updatedItems = set2;
        this.needsReload = needsReload;
    }

    public final boolean isFolderUpdated(long j) {
        Set<Long> set = this.updatedFolders;
        if (set != null) {
            return set.contains(Long.valueOf(j));
        }
        return false;
    }

    public final boolean isItemUpdated(long j) {
        Set<Long> set = this.updatedItems;
        if (set != null) {
            return set.contains(Long.valueOf(j));
        }
        return false;
    }

    /* JADX INFO: renamed from: isReloadNeeded, reason: from getter */
    public final boolean getNeedsReload() {
        return this.needsReload;
    }
}
