package com.lumiyaviewer.lumiya.slproto.events;

import kotlin.Metadata;

/* JADX INFO: compiled from: SLBakingProgressEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\t\u0010\b\u001a\u00020\u0003HÆ\u0003J\t\u0010\t\u001a\u00020\u0003HÆ\u0003J\t\u0010\n\u001a\u00020\u0006HÆ\u0003J'\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\f\u001a\u00020\u00032\b\u0010\r\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000e\u001a\u00020\u0006HÖ\u0001J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001R\u0012\u0010\u0004\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLBakingProgressEvent;", "", "first", "", "done", "progress", "", "(ZZI)V", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLBakingProgressEvent {
    public boolean done;
    public boolean first;
    public int progress;

    public static /* synthetic */ SLBakingProgressEvent copy$default(SLBakingProgressEvent sLBakingProgressEvent, boolean z, boolean z2, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            z = sLBakingProgressEvent.first;
        }
        if ((i2 & 2) != 0) {
            z2 = sLBakingProgressEvent.done;
        }
        if ((i2 & 4) != 0) {
            i = sLBakingProgressEvent.progress;
        }
        return sLBakingProgressEvent.copy(z, z2, i);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final boolean component1() {
        return this.first;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final boolean component2() {
        return this.done;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final int component3() {
        return this.progress;
    }

    public final SLBakingProgressEvent copy(boolean first, boolean done, int progress) {
        return new SLBakingProgressEvent(first, done, progress);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SLBakingProgressEvent)) {
            return false;
        }
        SLBakingProgressEvent sLBakingProgressEvent = (SLBakingProgressEvent) other;
        return this.first == sLBakingProgressEvent.first && this.done == sLBakingProgressEvent.done && this.progress == sLBakingProgressEvent.progress;
    }

    public int hashCode() {
        return (((Boolean.hashCode(this.first) * 31) + Boolean.hashCode(this.done)) * 31) + Integer.hashCode(this.progress);
    }

    public String toString() {
        return "SLBakingProgressEvent(first=" + this.first + ", done=" + this.done + ", progress=" + this.progress + ')';
    }

    public SLBakingProgressEvent(boolean first, boolean done, int progress) {
        this.first = first;
        this.done = done;
        this.progress = progress;
    }
}
