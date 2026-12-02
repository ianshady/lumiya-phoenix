package com.lumiyaviewer.lumiya.render.glres;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLResource.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0007\u001a\u00020\u00062\u0006\u0010\u0002\u001a\u00020\u0003H$R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "Lcom/lumiyaviewer/lumiya/render/glres/GLGenericResource;", "manager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;)V", "handle", "", "Allocate", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class GLResource implements GLGenericResource {
    public final int handle;

    protected abstract int Allocate(GLResourceManager manager);

    public GLResource(GLResourceManager manager) {
        Intrinsics.checkNotNullParameter(manager, "manager");
        this.handle = Allocate(manager);
    }
}
