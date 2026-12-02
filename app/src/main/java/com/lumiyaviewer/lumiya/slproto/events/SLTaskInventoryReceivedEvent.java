package com.lumiyaviewer.lumiya.slproto.events;

import com.lumiyaviewer.lumiya.slproto.inventory.SLTaskInventory;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTaskInventoryReceivedEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\t\u0010\b\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\t\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\r\u001a\u00020\u000eHÖ\u0001J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLTaskInventoryReceivedEvent;", "", "taskID", "Ljava/util/UUID;", "taskInventory", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLTaskInventory;", "(Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/inventory/SLTaskInventory;)V", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLTaskInventoryReceivedEvent {
    public final UUID taskID;
    public final SLTaskInventory taskInventory;

    public static /* synthetic */ SLTaskInventoryReceivedEvent copy$default(SLTaskInventoryReceivedEvent sLTaskInventoryReceivedEvent, UUID uuid, SLTaskInventory sLTaskInventory, int i, Object obj) {
        if ((i & 1) != 0) {
            uuid = sLTaskInventoryReceivedEvent.taskID;
        }
        if ((i & 2) != 0) {
            sLTaskInventory = sLTaskInventoryReceivedEvent.taskInventory;
        }
        return sLTaskInventoryReceivedEvent.copy(uuid, sLTaskInventory);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final UUID component1() {
        return this.taskID;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final SLTaskInventory component2() {
        return this.taskInventory;
    }

    public final SLTaskInventoryReceivedEvent copy(UUID taskID, SLTaskInventory taskInventory) {
        Intrinsics.checkNotNullParameter(taskID, "taskID");
        Intrinsics.checkNotNullParameter(taskInventory, "taskInventory");
        return new SLTaskInventoryReceivedEvent(taskID, taskInventory);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SLTaskInventoryReceivedEvent)) {
            return false;
        }
        SLTaskInventoryReceivedEvent sLTaskInventoryReceivedEvent = (SLTaskInventoryReceivedEvent) other;
        return Intrinsics.areEqual(this.taskID, sLTaskInventoryReceivedEvent.taskID) && Intrinsics.areEqual(this.taskInventory, sLTaskInventoryReceivedEvent.taskInventory);
    }

    public int hashCode() {
        return (this.taskID.hashCode() * 31) + this.taskInventory.hashCode();
    }

    public String toString() {
        return "SLTaskInventoryReceivedEvent(taskID=" + this.taskID + ", taskInventory=" + this.taskInventory + ')';
    }

    public SLTaskInventoryReceivedEvent(UUID taskID, SLTaskInventory taskInventory) {
        Intrinsics.checkNotNullParameter(taskID, "taskID");
        Intrinsics.checkNotNullParameter(taskInventory, "taskInventory");
        this.taskID = taskID;
        this.taskInventory = taskInventory;
    }
}
