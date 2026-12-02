package com.lumiyaviewer.lumiya.render.glres.textures;

import android.graphics.Bitmap;
import com.lumiyaviewer.lumiya.render.RenderContext;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLLoadedTextTexture.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTextTexture;", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "context", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bitmap", "Landroid/graphics/Bitmap;", "baselineOffset", "", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;Landroid/graphics/Bitmap;F)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GLLoadedTextTexture extends GLLoadedTexture {
    public final float baselineOffset;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLLoadedTextTexture(RenderContext context, Bitmap bitmap, float baselineOffset) {
        super(context, bitmap);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        this.baselineOffset = baselineOffset;
    }
}
