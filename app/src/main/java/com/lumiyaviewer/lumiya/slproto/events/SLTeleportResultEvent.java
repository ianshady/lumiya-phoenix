package com.lumiyaviewer.lumiya.slproto.events;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLTeleportResultEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u0007\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\b\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u001f\u0010\t\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005HÆ\u0001J\u0013\u0010\n\u001a\u00020\u00032\b\u0010\u000b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\f\u001a\u00020\rHÖ\u0001J\t\u0010\u000e\u001a\u00020\u0005HÖ\u0001R\u0014\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLTeleportResultEvent;", "", "success", "", "message", "", "(ZLjava/lang/String;)V", "component1", "component2", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLTeleportResultEvent {
    public String message;
    public boolean success;

    public static /* synthetic */ SLTeleportResultEvent copy$default(SLTeleportResultEvent sLTeleportResultEvent, boolean z, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            z = sLTeleportResultEvent.success;
        }
        if ((i & 2) != 0) {
            str = sLTeleportResultEvent.message;
        }
        return sLTeleportResultEvent.copy(z, str);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final boolean component1() {
        return this.success;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String component2() {
        return this.message;
    }

    public final SLTeleportResultEvent copy(boolean success, String message) {
        return new SLTeleportResultEvent(success, message);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SLTeleportResultEvent)) {
            return false;
        }
        SLTeleportResultEvent sLTeleportResultEvent = (SLTeleportResultEvent) other;
        return this.success == sLTeleportResultEvent.success && Intrinsics.areEqual(this.message, sLTeleportResultEvent.message);
    }

    public int hashCode() {
        return (Boolean.hashCode(this.success) * 31) + (this.message == null ? 0 : this.message.hashCode());
    }

    public String toString() {
        return "SLTeleportResultEvent(success=" + this.success + ", message=" + this.message + ')';
    }

    public SLTeleportResultEvent(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
