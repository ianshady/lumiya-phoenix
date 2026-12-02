package com.lumiyaviewer.lumiya.slproto.inventory;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTaskInventory.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0015\b\u0016\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\u0002\u0010\u0006R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/inventory/SLTaskInventory;", "", "()V", "entries", "", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "(Ljava/util/Collection;)V", "Lcom/google/common/collect/ImmutableList;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLTaskInventory {
    public final ImmutableList<SLInventoryEntry> entries;

    public SLTaskInventory() {
        ImmutableList<SLInventoryEntry> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.entries = immutableListOf;
    }

    public SLTaskInventory(Collection<? extends SLInventoryEntry> entries) {
        Intrinsics.checkNotNullParameter(entries, "entries");
        ImmutableList<SLInventoryEntry> immutableListCopyOf = ImmutableList.copyOf((Collection) entries);
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        this.entries = immutableListCopyOf;
    }
}
