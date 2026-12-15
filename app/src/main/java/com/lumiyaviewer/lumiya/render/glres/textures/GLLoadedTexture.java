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
    /* BUILD 9.30: Firestorm alpha-mask histogram verdict
     * (AlphaMaskPolicy); Bitmap uploads never mask. */
    private final boolean alphaMask;
    /* BUILD 9.34: alpha channel 255 at every texel
     * (AlphaMaskPolicy); Bitmap uploads never claim it. */
    private final boolean alphaOpaque;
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

    public final boolean isAlphaMask() {
        return this.alphaMask;
    }

    public final boolean isAlphaOpaque() {
        return this.alphaOpaque;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getWidth() {
        return this.width;
    }

    /* BUILD 9.29: driver anisotropy maximum, queried once.
     * -1 = not yet queried; 0 = extension absent. Uploads can
     * race on the async load queue; the value is a device
     * constant, so a benign duplicate query is harmless. */
    private static volatile float cachedMaxAnisotropy = -1.0f;

    private static float maxAnisotropy(RenderContext renderContext) {
        float cached = cachedMaxAnisotropy;
        if (cached >= 0.0f) {
            return cached;
        }
        float result = 0.0f;
        String extensions = renderContext.getGpuCapabilities().getGlExtensions();
        // ES2 exposes the extension string; an ES3 context
        // returns none through glGetString(GL_EXTENSIONS), so an
        // empty string means "ask the driver directly" and let
        // the error check decide. A non-empty string without
        // the extension is a definite no -- do not query.
        if (extensions == null || extensions.isEmpty()
                || extensions.contains("GL_EXT_texture_filter_anisotropic")) {
            // Drain stale errors so the query's own outcome is
            // attributable; nothing else in this path checks them.
            for (int i = 0; i < 8 && GLES20.glGetError() != 0; i++) {
            }
            float[] value = new float[1];
            GLES20.glGetFloatv(MipmapPolicy.QUERY_MAX_ANISOTROPY, value, 0);
            if (GLES20.glGetError() == 0) {
                result = value[0];
            }
        }
        cachedMaxAnisotropy = result;
        return result;
    }

    /**
     * BUILD 9.29: whether this upload gets a generated mip
     * chain. Keyed on the context truth (supportsEs3), not the
     * shader tier -- see MipmapPolicy.
     */
    private static boolean mipEligible(RenderContext renderContext, int width, int height, boolean etc1Compressed) {
        return MipmapPolicy.eligible(width, height, etc1Compressed,
                renderContext.getGpuCapabilities().getSupportsEs3());
    }

    /**
     * BUILD 9.29: post-upload sampling state for a bound static
     * texture. The trilinear min filter is set only when a mip
     * chain was generated (MipmapPolicy.minFilter); ineligible
     * textures keep the exact pre-9.29 filters. Wrap stays
     * GL_REPEAT on both axes, as before. Anisotropy (cap 4) is
     * set only on mipmapped textures in the GL20 path where
     * EXT_texture_filter_anisotropic is exposed; the basic ES1
     * path is left without it deliberately.
     */
    private static void applySamplingParameters(RenderContext renderContext, boolean mipChainGenerated) {
        boolean basic = !renderContext.getHasGL20();
        int magFilter = MipmapPolicy.magFilter(basic);
        int minFilter = MipmapPolicy.minFilter(mipChainGenerated, basic);
        if (!basic) {
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, magFilter);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, minFilter);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497);
            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497);
            if (mipChainGenerated) {
                float anisotropy = MipmapPolicy.anisotropyLevel(maxAnisotropy(renderContext));
                if (anisotropy > 1.0f) {
                    GLES20.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D,
                            MipmapPolicy.PARAM_MAX_ANISOTROPY, anisotropy);
                }
            }
        } else {
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10240, magFilter);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10241, minFilter);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 10497.0f);
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 10497.0f);
        }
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
        this.alphaMask = false;
        this.alphaOpaque = false;
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();
        renderContext.keepTexture(bitmap);
        boolean mips = mipEligible(renderContext, this.width, this.height, false);
        if (!renderContext.getHasGL20() && mips) {
            // Basic ES1 has no glGenerateMipmap; the ES 1.1
            // GENERATE_MIPMAP parameter must be set before the
            // base-level upload it derives the chain from.
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, MipmapPolicy.PARAM_GENERATE_MIPMAP, 1.0f);
        }
        GLUtils.texImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, bitmap, 0);
        if (renderContext.getHasGL20() && mips) {
            GLES20.glGenerateMipmap(LegacyGlesBackend.GL_TEXTURE_2D);
        }
        applySamplingParameters(renderContext, mips);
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
        this.alphaMask = openJPEG.isAlphaMask();
        this.alphaOpaque = openJPEG.isAlphaOpaque();
        this.width = openJPEG.width;
        this.height = openJPEG.height;
        renderContext.keepTexture(openJPEG);
        boolean mips = mipEligible(renderContext, this.width, this.height, openJPEG.isETC1Compressed());
        if (!renderContext.getHasGL20() && mips) {
            // Basic ES1: GENERATE_MIPMAP before the upload (see
            // the Bitmap constructor). ETC1 and NPOT textures are
            // ineligible here, so this never arms generation on
            // a texture that cannot carry a chain.
            GLES10.glTexParameterf(LegacyGlesBackend.GL_TEXTURE_2D, MipmapPolicy.PARAM_GENERATE_MIPMAP, 1.0f);
        }
        if (renderContext.getHasGL30()) {
            // Immutable storage allocates the full chain when
            // eligible (OpenJPEG.SetAsImmutableTexture); the
            // generate below fills it. ETC1 stays single-level
            // and ineligible, so no generate is issued for it.
            openJPEG.SetAsImmutableTexture();
        } else {
            openJPEG.SetAsTexture();
        }
        if (renderContext.getHasGL20() && mips) {
            GLES20.glGenerateMipmap(LegacyGlesBackend.GL_TEXTURE_2D);
        }
        applySamplingParameters(renderContext, mips);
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
