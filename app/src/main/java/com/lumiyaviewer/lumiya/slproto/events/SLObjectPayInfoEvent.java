package com.lumiyaviewer.lumiya.slproto.events;

import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLObjectPayInfoEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\t\u0010\u0005\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\u0006\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\n\u001a\u00020\u000bHÖ\u0001J\t\u0010\f\u001a\u00020\rHÖ\u0001R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLObjectPayInfoEvent;", "", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;)V", "component1", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SLObjectPayInfoEvent {
    public SLObjectInfo objectInfo;

    public static /* synthetic */ SLObjectPayInfoEvent copy$default(SLObjectPayInfoEvent sLObjectPayInfoEvent, SLObjectInfo sLObjectInfo, int i, Object obj) {
        if ((i & 1) != 0) {
            sLObjectInfo = sLObjectPayInfoEvent.objectInfo;
        }
        return sLObjectPayInfoEvent.copy(sLObjectInfo);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final SLObjectInfo component1() {
        return this.objectInfo;
    }

    public final SLObjectPayInfoEvent copy(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        return new SLObjectPayInfoEvent(objectInfo);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return (other instanceof SLObjectPayInfoEvent) && Intrinsics.areEqual(this.objectInfo, ((SLObjectPayInfoEvent) other).objectInfo);
    }

    public int hashCode() {
        return this.objectInfo.hashCode();
    }

    public String toString() {
        return "SLObjectPayInfoEvent(objectInfo=" + this.objectInfo + ')';
    }

    public SLObjectPayInfoEvent(SLObjectInfo objectInfo) {
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        this.objectInfo = objectInfo;
    }
}
