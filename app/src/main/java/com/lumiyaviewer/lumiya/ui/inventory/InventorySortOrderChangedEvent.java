package com.lumiyaviewer.lumiya.ui.inventory;

import kotlin.Metadata;

/* JADX INFO: compiled from: InventorySortOrderChangedEvent.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\f\u001a\u00020\u0003HÖ\u0001J\t\u0010\r\u001a\u00020\u000eHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySortOrderChangedEvent;", "", "sortOrder", "", "(I)V", "getSortOrder", "()I", "component1", "copy", "equals", "", "other", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class InventorySortOrderChangedEvent {
    private final int sortOrder;

    public static /* synthetic */ InventorySortOrderChangedEvent copy$default(InventorySortOrderChangedEvent inventorySortOrderChangedEvent, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = inventorySortOrderChangedEvent.sortOrder;
        }
        return inventorySortOrderChangedEvent.copy(i);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int component1() {
        return this.sortOrder;
    }

    public final InventorySortOrderChangedEvent copy(int sortOrder) {
        return new InventorySortOrderChangedEvent(sortOrder);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return (other instanceof InventorySortOrderChangedEvent) && this.sortOrder == ((InventorySortOrderChangedEvent) other).sortOrder;
    }

    public int hashCode() {
        return Integer.hashCode(this.sortOrder);
    }

    public String toString() {
        return "InventorySortOrderChangedEvent(sortOrder=" + this.sortOrder + ')';
    }

    public InventorySortOrderChangedEvent(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public final int getSortOrder() {
        return this.sortOrder;
    }
}
