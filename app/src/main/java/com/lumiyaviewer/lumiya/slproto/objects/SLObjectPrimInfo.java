package com.lumiyaviewer.lumiya.slproto.objects;

import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import kotlin.Metadata;

/* JADX INFO: compiled from: SLObjectPrimInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0014J\b\u0010\u0005\u001a\u00020\u0006H\u0016¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectPrimInfo;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "()V", "createDrawListEntry", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "isAvatar", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLObjectPrimInfo extends SLObjectInfo {
    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo
    protected DrawListObjectEntry createDrawListEntry() {
        return new DrawListPrimEntry(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo
    public boolean isAvatar() {
        return false;
    }
}
