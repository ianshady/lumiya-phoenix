package com.lumiyaviewer.lumiya.slproto.events;

import kotlin.Metadata;

/* JADX INFO: compiled from: SLBalanceChangedEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\n\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007J\t\u0010\b\u001a\u00020\u0003HÆ\u0003J\t\u0010\t\u001a\u00020\u0005HÆ\u0003J\t\u0010\n\u001a\u00020\u0005HÆ\u0003J'\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\f\u001a\u00020\u00032\b\u0010\r\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000e\u001a\u00020\u0005HÖ\u0001J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLBalanceChangedEvent;", "", "oldBalanceValid", "", "oldBalance", "", "newBalance", "(ZII)V", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLBalanceChangedEvent {
    public final int newBalance;
    public final int oldBalance;
    public final boolean oldBalanceValid;

    public static /* synthetic */ SLBalanceChangedEvent copy$default(SLBalanceChangedEvent sLBalanceChangedEvent, boolean z, int i, int i2, int i3, Object obj) {
        if ((i3 & 1) != 0) {
            z = sLBalanceChangedEvent.oldBalanceValid;
        }
        if ((i3 & 2) != 0) {
            i = sLBalanceChangedEvent.oldBalance;
        }
        if ((i3 & 4) != 0) {
            i2 = sLBalanceChangedEvent.newBalance;
        }
        return sLBalanceChangedEvent.copy(z, i, i2);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final boolean component1() {
        return this.oldBalanceValid;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final int component2() {
        return this.oldBalance;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int component3() {
        return this.newBalance;
    }

    public final SLBalanceChangedEvent copy(boolean oldBalanceValid, int oldBalance, int newBalance) {
        return new SLBalanceChangedEvent(oldBalanceValid, oldBalance, newBalance);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SLBalanceChangedEvent)) {
            return false;
        }
        SLBalanceChangedEvent sLBalanceChangedEvent = (SLBalanceChangedEvent) other;
        return this.oldBalanceValid == sLBalanceChangedEvent.oldBalanceValid && this.oldBalance == sLBalanceChangedEvent.oldBalance && this.newBalance == sLBalanceChangedEvent.newBalance;
    }

    public int hashCode() {
        return (((Boolean.hashCode(this.oldBalanceValid) * 31) + Integer.hashCode(this.oldBalance)) * 31) + Integer.hashCode(this.newBalance);
    }

    public String toString() {
        return "SLBalanceChangedEvent(oldBalanceValid=" + this.oldBalanceValid + ", oldBalance=" + this.oldBalance + ", newBalance=" + this.newBalance + ')';
    }

    public SLBalanceChangedEvent(boolean oldBalanceValid, int oldBalance, int newBalance) {
        this.oldBalanceValid = oldBalanceValid;
        this.oldBalance = oldBalance;
        this.newBalance = newBalance;
    }
}
