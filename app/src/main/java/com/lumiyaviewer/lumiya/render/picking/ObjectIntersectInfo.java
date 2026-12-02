package com.lumiyaviewer.lumiya.render.picking;

import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectIntersectInfo.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "", "intersectInfo", "Lcom/lumiyaviewer/lumiya/render/picking/IntersectInfo;", "objInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "pickDepth", "", "(Lcom/lumiyaviewer/lumiya/render/picking/IntersectInfo;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;F)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectIntersectInfo {
    public final IntersectInfo intersectInfo;
    public final SLObjectInfo objInfo;
    public final float pickDepth;

    public ObjectIntersectInfo(IntersectInfo intersectInfo, SLObjectInfo objInfo, float pickDepth) {
        Intrinsics.checkNotNullParameter(intersectInfo, "intersectInfo");
        Intrinsics.checkNotNullParameter(objInfo, "objInfo");
        this.intersectInfo = intersectInfo;
        this.objInfo = objInfo;
        this.pickDepth = pickDepth;
    }
}
