package com.lumiyaviewer.lumiya.render.glres.textures;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import java.io.IOException;
import java.io.InputStream;
import javax.annotation.Nullable;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLLoadedTexture.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0016\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\u0006\u0010\u0014\u001a\u00020\u0015R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0012\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLResourceTexture;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bitmap", "Landroid/graphics/Bitmap;", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;Landroid/graphics/Bitmap;)V", "openJPEG", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "(Lcom/lumiyaviewer/lumiya/render/RenderContext;Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;)V", "hasAlphaLayer", "", "getHasAlphaLayer", "()Z", "height", "", "getHeight", "()I", "width", "getWidth", "GLDraw", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GLLoadedTexture extends GLResourceTexture {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final boolean hasAlphaLayer;
    private final int height;
    private final int width;

    @JvmStatic
    @Nullable
    public static final GLLoadedTexture loadFromAssets(RenderContext renderContext, Context context, String str) {
        return INSTANCE.loadFromAssets(renderContext, context, str);
    }

    public final boolean getHasAlphaLayer() {
        return this.hasAlphaLayer;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getWidth() {
        return this.width;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLLoadedTexture(RenderContext renderContext, Bitmap bitmap) {
        super(renderContext.getGlResourceManager(), bitmap.getHeight() * bitmap.getRowBytes());
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        }
        this.hasAlphaLayer = bitmap.hasAlpha();
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();
        renderContext.keepTexture(bitmap);
        GLUtils.texImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, bitmap, 0);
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
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLLoadedTexture(RenderContext renderContext, OpenJPEG openJPEG) {
        super(renderContext.getGlResourceManager(), openJPEG.getLoadedSize());
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
        }
        this.hasAlphaLayer = openJPEG.hasAlphaLayer();
        this.width = openJPEG.width;
        this.height = openJPEG.height;
        renderContext.keepTexture(openJPEG);
        if (renderContext.getHasGL30()) {
            openJPEG.SetAsImmutableTexture();
        } else {
            openJPEG.SetAsTexture();
        }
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
        if (renderContext.getHasGL20()) {
            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        } else {
            GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
        }
    }

    public final void GLDraw() {
        GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, this.handle);
    }

    /* JADX INFO: compiled from: GLLoadedTexture.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture$Companion;", "", "()V", "loadFromAssets", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "context", "Landroid/content/Context;", "assetName", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        @Nullable
        public final GLLoadedTexture loadFromAssets(RenderContext renderContext, Context context, String assetName) {
            Intrinsics.checkNotNullParameter(renderContext, "renderContext");
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(assetName, "assetName");
            try {
                InputStream stream = context.getAssets().open(assetName);
                Intrinsics.checkNotNullExpressionValue(stream, "open(...)");
                Bitmap decodeStream = BitmapFactory.decodeStream(stream);
                stream.close();
                if (decodeStream != null) {
                    return new GLLoadedTexture(renderContext, decodeStream);
                }
                return null;
            } catch (IOException e) {
                Debug.Warning(e);
                return null;
            }
        }
    }
}
