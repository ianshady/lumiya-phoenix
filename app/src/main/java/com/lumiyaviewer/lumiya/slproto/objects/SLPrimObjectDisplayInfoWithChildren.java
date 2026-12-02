package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.collect.ImmutableList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLPrimObjectDisplayInfoWithChildren.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B+\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0002\u0010\fJ\u000e\u0010\r\u001a\b\u0012\u0004\u0012\u00020\t0\bH\u0016J\b\u0010\u000e\u001a\u00020\u000bH\u0016R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLPrimObjectDisplayInfoWithChildren;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLPrimObjectDisplayInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo$HasChildrenObjects;", "sLObjectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "f", "", "children", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "implicitlyAdded", "", "(Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;FLcom/google/common/collect/ImmutableList;Z)V", "getChildren", "isImplicitlyAdded", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLPrimObjectDisplayInfoWithChildren extends SLPrimObjectDisplayInfo implements SLObjectDisplayInfo.HasChildrenObjects {
    public final ImmutableList<SLObjectDisplayInfo> children;
    private final boolean implicitlyAdded;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLPrimObjectDisplayInfoWithChildren(SLObjectInfo sLObjectInfo, float f, ImmutableList<SLObjectDisplayInfo> children, boolean implicitlyAdded) {
        super(sLObjectInfo, f);
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        Intrinsics.checkNotNullParameter(children, "children");
        this.children = children;
        this.implicitlyAdded = implicitlyAdded;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectDisplayInfo.HasChildrenObjects
    public ImmutableList<SLObjectDisplayInfo> getChildren() {
        return this.children;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectDisplayInfo.HasChildrenObjects
    /* JADX INFO: renamed from: isImplicitlyAdded, reason: from getter */
    public boolean isImplicitlyAdded() {
        return this.implicitlyAdded;
    }
}
