package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.base.Strings;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLPrimObjectDisplayInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0010\u0010\u0007\u001a\u00020\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u00020\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLPrimObjectDisplayInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "objectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "distance", "", "(Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;F)V", "localID2", "", "payable", "", "touchable", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLPrimObjectDisplayInfo extends SLObjectDisplayInfo {
    public final int localID2;
    public final boolean payable;
    public final boolean touchable;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLPrimObjectDisplayInfo(SLObjectInfo objectInfo, float distance) {
        super(objectInfo.getLocalID(), objectInfo.getNameKnown() ? Strings.nullToEmpty(objectInfo.name) : null, distance, objectInfo.getHierLevel());
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        this.localID2 = objectInfo.getLocalID();
        this.touchable = objectInfo.isTouchable();
        this.payable = objectInfo.isPayable() || objectInfo.getSaleType() != 0;
    }
}
