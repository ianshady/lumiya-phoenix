package com.lumiyaviewer.lumiya.slproto.events;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLInventoryNewContentsEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u001e\u0010\f\u001a\u00020\r2\u0006\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\b2\u0006\u0010\u0005\u001a\u00020\u0006J\u0006\u0010\u000f\u001a\u00020\u0004R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLInventoryNewContentsEvent;", "", "()V", "firstIsFolder", "", "firstItemName", "", "firstParentUUID", "Ljava/util/UUID;", "newFolderCount", "", "newItemCount", "AddItem", "", "uuid", "isEmpty", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLInventoryNewContentsEvent {
    public boolean firstIsFolder;
    public String firstItemName;
    public UUID firstParentUUID;
    public int newFolderCount;
    public int newItemCount;

    public final void AddItem(boolean firstIsFolder, UUID uuid, String firstItemName) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(firstItemName, "firstItemName");
        if (firstIsFolder) {
            this.newFolderCount++;
        } else {
            this.newItemCount++;
        }
        if (this.firstParentUUID == null) {
            this.firstIsFolder = firstIsFolder;
            this.firstParentUUID = uuid;
            this.firstItemName = firstItemName;
        } else if (firstIsFolder && !this.firstIsFolder) {
            this.firstIsFolder = firstIsFolder;
            this.firstParentUUID = uuid;
            this.firstItemName = firstItemName;
        }
    }

    public final boolean isEmpty() {
        return this.newFolderCount == 0 && this.newItemCount == 0;
    }
}
