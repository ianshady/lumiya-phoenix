package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.collect.ImmutableList;
import kotlin.Metadata;

/* JADX INFO: compiled from: SLObjectDisplayInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001:\u0001\nB'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0003¢\u0006\u0002\u0010\tR\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "", "localID", "", "name", "", "distance", "", "hierarchyLevel", "(ILjava/lang/String;FI)V", "HasChildrenObjects", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLObjectDisplayInfo {
    public final float distance;
    public final int hierarchyLevel;
    public final int localID;
    public final String name;

    /* JADX INFO: compiled from: SLObjectDisplayInfo.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\bf\u0018\u00002\u00020\u0001J\u000e\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H&J\b\u0010\u0005\u001a\u00020\u0006H&¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo$HasChildrenObjects;", "", "getChildren", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "isImplicitlyAdded", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface HasChildrenObjects {
        ImmutableList<SLObjectDisplayInfo> getChildren();

        boolean isImplicitlyAdded();
    }

    public SLObjectDisplayInfo(int localID, String name, float distance, int hierarchyLevel) {
        this.localID = localID;
        this.name = name;
        this.distance = distance;
        this.hierarchyLevel = hierarchyLevel;
    }
}
