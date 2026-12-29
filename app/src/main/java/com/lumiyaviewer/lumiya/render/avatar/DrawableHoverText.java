package com.lumiyaviewer.lumiya.render.avatar;

import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.lumiyaviewer.lumiya.render.MatrixStack;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLCleanable;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTextTexture;
import com.lumiyaviewer.lumiya.render.glres.textures.GLTextTextureCache;
import com.lumiyaviewer.lumiya.render.shaders.QuadProgram;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.text.DrawableTextParams;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DrawableHoverText.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0000\n\u0000\u0018\u00002\u00020\u00012\u00020\u0002B\u001d\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJF\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u00132\u0006\u0010\u0016\u001a\u00020\u00132\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\r2\u0006\u0010\u001a\u001a\u00020\bJ\b\u0010\u001b\u001a\u00020\u000fH\u0016J6\u0010\u001c\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\r2\u0006\u0010\u001a\u001a\u00020\bJ\u001a\u0010\u001d\u001a\u00020\u000f2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001f2\u0006\u0010\u0015\u001a\u00020\rH\u0016R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHoverText;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "Lcom/lumiyaviewer/lumiya/render/glres/GLCleanable;", "textTextureCache", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextTextureCache;", "hoverText", "", "backgroundColor", "", "(Lcom/lumiyaviewer/lumiya/render/glres/textures/GLTextTextureCache;Ljava/lang/String;I)V", "hoverTextTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTextTexture;", "textureRequested", "", "DrawAtWorld", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "x", "", "y", "z", "yOffset", "matrixStack", "Lcom/lumiyaviewer/lumiya/render/MatrixStack;", "colorize", TypedValues.Custom.S_COLOR, "GLCleanup", "GLDraw", "OnResourceReady", "obj", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DrawableHoverText implements ResourceConsumer, GLCleanable {
    private final int backgroundColor;
    private final String hoverText;
    private volatile GLLoadedTextTexture hoverTextTexture;
    /* BUILD 9.183: not final -- rebinds to the
     * current context's cache after recreation
     * (theme change), see GLDraw. */
    private volatile GLTextTextureCache textTextureCache;
    private volatile RenderContext lastContext9183;
    private boolean textureRequested;
    /* BUILD 9.140: projection scratch (draw is
     * synchronous; the array never escapes).
     * GC toggle gated; OFF exact 9.139. */
    private final float[] project9140 = new float[8];

    public DrawableHoverText(GLTextTextureCache textTextureCache, String hoverText, int backgroundColor) {
        Intrinsics.checkNotNullParameter(textTextureCache, "textTextureCache");
        Intrinsics.checkNotNullParameter(hoverText, "hoverText");
        this.textTextureCache = textTextureCache;
        this.hoverText = hoverText;
        this.backgroundColor = backgroundColor;
    }

    public final void DrawAtWorld(RenderContext renderContext, float x, float y, float z, float yOffset, MatrixStack matrixStack, boolean colorize, int color) {
        boolean z2;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(matrixStack, "matrixStack");
        float[] floats;
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            floats = this.project9140;
            com.lumiyaviewer.lumiya.render.Perf9140
                    .hoverScratchReuse9140++;
        } else {
            floats = new float[8];
        }
        float[] matrixData = renderContext.modelViewMatrix.getMMatrix();
        int matrixDataOffset = renderContext.modelViewMatrix.getMTop();
        float[] matrixData2 = matrixStack.getMMatrix();
        int matrixDataOffset2 = matrixStack.getMTop();
        boolean z3 = false;
        floats[0] = x;
        floats[1] = y;
        floats[2] = z;
        floats[3] = 1.0f;
        Matrix.multiplyMV(floats, 4, matrixData, matrixDataOffset, floats, 0);
        floats[5] = floats[5] + yOffset;
        if (renderContext.getHasGL20()) {
            System.arraycopy(floats, 4, floats, 0, 4);
        } else {
            Matrix.multiplyMV(floats, 0, matrixData2, matrixDataOffset2, floats, 4);
        }
        if (floats[3] != 0.0f) {
            z2 = false;
        } else {
            z2 = true;
        }
        if (!z2) {
            float screenX = floats[0] / floats[3];
            float screenY = floats[1] / floats[3];
            if (floats[3] == 0.0f) {
                z3 = true;
            }
            if (!z3) {
                GLDraw(renderContext, screenX, screenY, floats[2] / floats[3], colorize, color);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLCleanable
    public void GLCleanup() {
        this.textTextureCache.CancelRequest(this);
        this.textureRequested = false;
        this.hoverTextTexture = null;
    }

    public final void GLDraw(RenderContext renderContext, float x, float y, float z, boolean colorize, int color) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        /* BUILD 9.183: theme change recreates the
         * activity/surface/GL context. If this
         * drawable survived (retained draw-list
         * entry, worn attachment, name tag), its
         * texture handle belongs to the dead
         * context and samples as a solid block,
         * and textureRequested stayed true so it
         * never re-requested. Rebind to the new
         * context's text cache and re-request;
         * the bitmap is re-rasterised (unicode
         * preserved) and re-uploaded in the new
         * context, no relog needed. */
        if (com.lumiyaviewer.lumiya.render.Perf9183
                .hoverNeedsRebind9183(
                        this.lastContext9183,
                        renderContext)) {
            this.textTextureCache.CancelRequest(this);
            this.textTextureCache = renderContext
                    .getDrawableStore().textTextureCache;
            this.hoverTextTexture = null;
            this.textureRequested = false;
            com.lumiyaviewer.lumiya.render.Perf9183
                    .hoverRebind9183++;
        }
        this.lastContext9183 = renderContext;
        if (!this.textureRequested) {
            this.textureRequested = true;
            this.textTextureCache.RequestResource(DrawableTextParams.INSTANCE.create(this.hoverText, this.backgroundColor), this);
        }
        GLLoadedTextTexture texture = this.hoverTextTexture;
        if (texture == null) {
            return;
        }
        /* BUILD 63: this is the single sizing point for every text
         * texture drawn through this class -- avatar name tags and
         * object floating/hover text (the only GLTextTextureCache
         * consumers). The texture is rasterised at a fixed pixel
         * size, so without compensation the quad spans a fixed
         * number of SURFACE pixels and the compositor's
         * magnification makes the presented text grow as the render
         * scale drops. Multiplying the extent by the render-scale
         * factor keeps the presented size constant; at 100% the
         * factor is 1.0f and the arithmetic is the build 61/62
         * expression exactly. */
        float width = RenderSettings.textExtent(texture.getWidth(), renderContext.viewportRect[2], renderContext.textScaleFactor);
        float height = RenderSettings.textExtent(texture.getHeight(), renderContext.viewportRect[3], renderContext.textScaleFactor);
        if (renderContext.getHasGL20()) {
            QuadProgram quadProgram = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram);
            GLES20.glUniform3f(quadProgram.uPreTranslate, x, y, z);
            QuadProgram quadProgram2 = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram2);
            GLES20.glUniform3f(quadProgram2.uScale, width, height, 1.0f);
            QuadProgram quadProgram3 = renderContext.getQuadProgram();
            Intrinsics.checkNotNull(quadProgram3);
            GLES20.glUniform3f(quadProgram3.uPostTranslate, 0.0f, texture.baselineOffset, 0.0f);
            texture.GLDraw();
            if (colorize) {
                QuadProgram quadProgram4 = renderContext.getQuadProgram();
                Intrinsics.checkNotNull(quadProgram4);
                GLES20.glUniform4f(quadProgram4.uColor, ((color >> 0) & 255) / 255.0f, ((color >> 8) & 255) / 255.0f, ((color >> 16) & 255) / 255.0f, (255 - ((color >> 24) & 255)) / 255.0f);
                QuadProgram quadProgram5 = renderContext.getQuadProgram();
                Intrinsics.checkNotNull(quadProgram5);
                GLES20.glUniform1i(quadProgram5.uColorize, 1);
            } else {
                QuadProgram quadProgram6 = renderContext.getQuadProgram();
                Intrinsics.checkNotNull(quadProgram6);
                GLES20.glUniform4f(quadProgram6.uColor, 1.0f, 1.0f, 1.0f, 1.0f);
                QuadProgram quadProgram7 = renderContext.getQuadProgram();
                Intrinsics.checkNotNull(quadProgram7);
                GLES20.glUniform1i(quadProgram7.uColorize, 0);
            }
        } else {
            GLES10.glLoadIdentity();
            GLES10.glTranslatef(x, y, z);
            GLES10.glScalef(width, height, 1.0f);
            GLES10.glTranslatef(0.0f, texture.baselineOffset, 0.0f);
            if (colorize) {
                GLES10.glColor4f(((color >> 0) & 255) / 255.0f, ((color >> 8) & 255) / 255.0f, ((color >> 16) & 255) / 255.0f, 1.0f - (((color >> 24) & 255) / 255.0f));
            } else {
                GLES10.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            }
            texture.GLDraw();
        }
        renderContext.getQuad().DrawQuad(renderContext);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object obj, boolean z) {
        if (obj instanceof GLLoadedTextTexture) {
            this.hoverTextTexture = (GLLoadedTextTexture) obj;
        } else if (obj == null) {
            this.hoverTextTexture = null;
        }
    }
}
