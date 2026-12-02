package com.lumiyaviewer.lumiya.render.glres;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLSizedResource.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\b&\u0018\u00002\u00020\u0001B\u0017\b\u0004\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0007\u001a\u00020\u0005R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLSizedResource;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "manager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "loadedSize", "", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;I)V", "getLoadedSize", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class GLSizedResource extends GLResource {
    private final int loadedSize;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    protected GLSizedResource(GLResourceManager manager, int loadedSize) {
        super(manager);
        Intrinsics.checkNotNullParameter(manager, "manager");
        this.loadedSize = loadedSize;
    }

    public final int getLoadedSize() {
        return this.loadedSize;
    }
}
