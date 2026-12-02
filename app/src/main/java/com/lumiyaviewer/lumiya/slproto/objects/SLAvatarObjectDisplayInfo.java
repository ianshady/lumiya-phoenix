package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.collect.ImmutableList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAvatarObjectDisplayInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B5\u0012\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00010\n\u0012\u0006\u0010\u000b\u001a\u00020\f¢\u0006\u0002\u0010\rJ\u000e\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00010\nH\u0016J\b\u0010\u0011\u001a\u00020\fH\u0016R\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00010\n8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u00020\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLAvatarObjectDisplayInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo$HasChildrenObjects;", "str", "", "sLObjectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "f", "", "children", "Lcom/google/common/collect/ImmutableList;", "implicitlyAdded", "", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;FLcom/google/common/collect/ImmutableList;Z)V", "uuid", "Ljava/util/UUID;", "getChildren", "isImplicitlyAdded", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAvatarObjectDisplayInfo extends SLObjectDisplayInfo implements SLObjectDisplayInfo.HasChildrenObjects {
    public final ImmutableList<SLObjectDisplayInfo> children;
    private final boolean implicitlyAdded;
    public final UUID uuid;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLAvatarObjectDisplayInfo(String str, SLObjectInfo sLObjectInfo, float f, ImmutableList<SLObjectDisplayInfo> children, boolean implicitlyAdded) {
        super(sLObjectInfo.getLocalID(), str, f, sLObjectInfo.getHierLevel());
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        Intrinsics.checkNotNullParameter(children, "children");
        this.children = children;
        this.implicitlyAdded = implicitlyAdded;
        this.uuid = sLObjectInfo.getId();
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
