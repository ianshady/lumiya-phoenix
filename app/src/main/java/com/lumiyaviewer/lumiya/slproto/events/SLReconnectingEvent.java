package com.lumiyaviewer.lumiya.slproto.events;

import kotlin.Metadata;

/* JADX INFO: compiled from: SLReconnectingEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0005\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\u0006\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\n\u001a\u00020\u0003HÖ\u0001J\t\u0010\u000b\u001a\u00020\fHÖ\u0001R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLReconnectingEvent;", "", "attempt", "", "(I)V", "component1", "copy", "equals", "", "other", "hashCode", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLReconnectingEvent {
    public final int attempt;

    public static /* synthetic */ SLReconnectingEvent copy$default(SLReconnectingEvent sLReconnectingEvent, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = sLReconnectingEvent.attempt;
        }
        return sLReconnectingEvent.copy(i);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final int component1() {
        return this.attempt;
    }

    public final SLReconnectingEvent copy(int attempt) {
        return new SLReconnectingEvent(attempt);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return (other instanceof SLReconnectingEvent) && this.attempt == ((SLReconnectingEvent) other).attempt;
    }

    public int hashCode() {
        return Integer.hashCode(this.attempt);
    }

    public String toString() {
        return "SLReconnectingEvent(attempt=" + this.attempt + ')';
    }

    public SLReconnectingEvent(int attempt) {
        this.attempt = attempt;
    }
}
