package com.lumiyaviewer.lumiya.render.glres.textures;

import android.graphics.Canvas;
import android.graphics.SurfaceTexture;
import android.opengl.GLES11;
import android.view.Surface;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLExternalTexture.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0014\n\u0000\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0006\u0010\r\u001a\u00020\u000eJ\u0006\u0010\u000f\u001a\u00020\u0010J\u0006\u0010\u0011\u001a\u00020\u0003J\u0006\u0010\u0012\u001a\u00020\u0003J\u000e\u0010\u0013\u001a\u00020\u000e2\u0006\u0010\u0014\u001a\u00020\u0010J\u0006\u0010\u0015\u001a\u00020\u000eJ\u000e\u0010\u0016\u001a\u00020\u000e2\u0006\u0010\u0017\u001a\u00020\u0018R\u000e\u0010\u0006\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLExternalTexture;", "", "width", "", "height", "(II)V", "handle", "onFrameAvailableListener", "Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;", "surface", "Landroid/view/Surface;", "surfaceTexture", "Landroid/graphics/SurfaceTexture;", "bind", "", "getCanvas", "Landroid/graphics/Canvas;", "getHeight", "getWidth", "postCanvas", "canvas", "release", "update", "matrix", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLExternalTexture {
    private final int handle;
    private final int height;
    private final SurfaceTexture.OnFrameAvailableListener onFrameAvailableListener = new SurfaceTexture.OnFrameAvailableListener() { // from class: com.lumiyaviewer.lumiya.render.glres.textures.GLExternalTexture$$ExternalSyntheticLambda0
        @Override // android.graphics.SurfaceTexture.OnFrameAvailableListener
        public final void onFrameAvailable(SurfaceTexture surfaceTexture) {
            GLExternalTexture.onFrameAvailableListener$lambda$0(surfaceTexture);
        }
    };
    private final Surface surface;
    private final SurfaceTexture surfaceTexture;
    private final int width;

    public GLExternalTexture(int width, int height) {
        this.width = width;
        this.height = height;
        int[] ints = new int[1];
        GLES11.glGenTextures(1, ints, 0);
        this.handle = ints[0];
        bind();
        GLES11.glTexImage2D(36197, 0, 6408, this.width, this.height, 0, 6408, 5121, null);
        GLES11.glTexParameteri(36197, 10241, 9729);
        GLES11.glTexParameteri(36197, 10240, 9729);
        this.surfaceTexture = new SurfaceTexture(this.handle);
        this.surfaceTexture.setDefaultBufferSize(this.width, this.height);
        this.surfaceTexture.setOnFrameAvailableListener(this.onFrameAvailableListener);
        this.surface = new Surface(this.surfaceTexture);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onFrameAvailableListener$lambda$0(SurfaceTexture it) {
    }

    public final void bind() {
        GLES11.glBindTexture(36197, this.handle);
    }

    public final Canvas getCanvas() {
        Canvas canvasLockCanvas = this.surface.lockCanvas(null);
        Intrinsics.checkNotNullExpressionValue(canvasLockCanvas, "lockCanvas(...)");
        return canvasLockCanvas;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getWidth() {
        return this.width;
    }

    public final void postCanvas(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        this.surface.unlockCanvasAndPost(canvas);
    }

    public final void release() {
        this.surface.release();
        this.surfaceTexture.release();
        GLES11.glDeleteTextures(1, new int[]{this.handle}, 0);
    }

    public final void update(float[] matrix) {
        Intrinsics.checkNotNullParameter(matrix, "matrix");
        this.surfaceTexture.updateTexImage();
        this.surfaceTexture.getTransformMatrix(matrix);
    }
}
