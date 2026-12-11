package com.lumiyaviewer.lumiya.render.glres.textures;

import android.graphics.Bitmap;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 1): the
 * dynamic texture a live media surface draws through. A
 * GLLoadedTexture twin whose bitmap can be replaced as new
 * frames are captured: a same-size frame is a
 * texSubImage2D upload, a size change reallocates with
 * texImage2D. Owned by MediaSurfaceManager, created lazily
 * on the GL thread from the surface's first frame; the
 * GLResourceReference machinery frees the GL texture when
 * the manager drops it, exactly like a static texture.
 *
 * Wrap is REPEAT, matching the static texture this replaces
 * (face UV repeats tile media the same way they tile the
 * placeholder); filtering is LINEAR like GLLoadedTexture's
 * GL20 path.
 */
public final class GLMediaTexture extends GLResourceTexture {
    private int width;
    private int height;
    /** The surface frame sequence this texture currently
     *  holds; the manager uploads only when the surface's
     *  sequence has advanced past it. */
    public int uploadedSeq = -1;

    public GLMediaTexture(RenderContext renderContext, Bitmap bitmap) {
        super(renderContext.getGlResourceManager(), bitmap.getHeight() * bitmap.getRowBytes());
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();
        bind(renderContext);
        GLUtils.texImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, bitmap, 0);
        setParams(renderContext);
        unbind(renderContext);
    }

    /** Upload a newer frame. Returns false if the bitmap was
     *  unusable (recycled mid-handoff); the manager retries
     *  on the next frame. */
    public boolean updateFrame(RenderContext renderContext, Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) {
            return false;
        }
        bind(renderContext);
        if (bitmap.getWidth() == this.width && bitmap.getHeight() == this.height) {
            GLUtils.texSubImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, 0, 0, bitmap);
        } else {
            this.width = bitmap.getWidth();
            this.height = bitmap.getHeight();
            GLUtils.texImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, bitmap, 0);
            setParams(renderContext);
        }
        unbind(renderContext);
        return true;
    }

    private void bind(RenderContext renderContext) {
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        }
    }

    private void unbind(RenderContext renderContext) {
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        }
    }

    private void setParams(RenderContext renderContext) {
        if (renderContext.getHasGL20()) {
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9729);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9729);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497);
        } else {
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728.0f);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728.0f);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497.0f);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497.0f);
        }
    }

    public void GLDraw() {
        GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
