package com.lumiyaviewer.lumiya.slproto.events;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLDisconnectEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\b\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u001f\u0010\t\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005HÆ\u0001J\u0013\u0010\n\u001a\u00020\u00032\b\u0010\u000b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\f\u001a\u00020\rHÖ\u0001J\t\u0010\u000e\u001a\u00020\u0005HÖ\u0001R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLDisconnectEvent;", "", "normalDisconnect", "", "message", "", "(ZLjava/lang/String;)V", "component1", "component2", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLDisconnectEvent {
    public final String message;
    public final boolean normalDisconnect;

    public static /* synthetic */ SLDisconnectEvent copy$default(SLDisconnectEvent sLDisconnectEvent, boolean z, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            z = sLDisconnectEvent.normalDisconnect;
        }
        if ((i & 2) != 0) {
            str = sLDisconnectEvent.message;
        }
        return sLDisconnectEvent.copy(z, str);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final boolean component1() {
        return this.normalDisconnect;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.message;
    }

    public final SLDisconnectEvent copy(boolean normalDisconnect, String message) {
        return new SLDisconnectEvent(normalDisconnect, message);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SLDisconnectEvent)) {
            return false;
        }
        SLDisconnectEvent sLDisconnectEvent = (SLDisconnectEvent) other;
        return this.normalDisconnect == sLDisconnectEvent.normalDisconnect && Intrinsics.areEqual(this.message, sLDisconnectEvent.message);
    }

    public int hashCode() {
        return (Boolean.hashCode(this.normalDisconnect) * 31) + (this.message == null ? 0 : this.message.hashCode());
    }

    public String toString() {
        return "SLDisconnectEvent(normalDisconnect=" + this.normalDisconnect + ", message=" + this.message + ')';
    }

    public SLDisconnectEvent(boolean normalDisconnect, String message) {
        this.normalDisconnect = normalDisconnect;
        this.message = message;
    }
}
