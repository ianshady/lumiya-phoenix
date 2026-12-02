package com.lumiyaviewer.lumiya.render;

import android.graphics.Bitmap;
import java.nio.ByteBuffer;
import kotlin.Metadata;

/* JADX INFO: compiled from: GLTexture.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0005\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\n\u0010\u0004\u001a\u0004\u0018\u00010\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0003H&J\n\u0010\t\u001a\u0004\u0018\u00010\nH&J\b\u0010\u000b\u001a\u00020\u0003H&J\b\u0010\f\u001a\u00020\u0003H&J\u0010\u0010\r\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\u0003H&J\b\u0010\u000e\u001a\u00020\u0003H&¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/GLTexture;", "", "SetAsTexture", "", "getAsBitmap", "Landroid/graphics/Bitmap;", "getByte", "", "index", "getExtraComponentsBuffer", "Ljava/nio/ByteBuffer;", "getHeight", "getNumComponents", "getRGB", "getWidth", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface GLTexture {
    int SetAsTexture();

    Bitmap getAsBitmap();

    byte getByte(int index);

    ByteBuffer getExtraComponentsBuffer();

    int getHeight();

    int getNumComponents();

    int getRGB(int index);

    int getWidth();
}
