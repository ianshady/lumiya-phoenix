package com.lumiyaviewer.lumiya.render.backend;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import kotlin.Metadata;

/* JADX INFO: compiled from: RenderBackend.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH&J\u0010\u0010\t\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\n\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J \u0010\u000b\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\b2\u0006\u0010\r\u001a\u00020\u000eH&J\u0018\u0010\u000f\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0010\u001a\u00020\u000eH&J\u0018\u0010\u0011\u001a\u00020\u00032\u0006\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\bH&J0\u0010\u0014\u001a\u00020\u00032\u0006\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00162\u0006\u0010\u0018\u001a\u00020\u00162\u0006\u0010\u0019\u001a\u00020\u0016H&J \u0010\u001a\u001a\u00020\u00032\u0006\u0010\u0012\u001a\u00020\b2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\bH&J:\u0010\u001e\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\b2\b\u0010\"\u001a\u0004\u0018\u00010#2\u0006\u0010$\u001a\u00020\u001c2\u0006\u0010%\u001a\u00020\bH&J\b\u0010&\u001a\u00020\u0003H&J\u0010\u0010'\u001a\u00020\u00032\u0006\u0010(\u001a\u00020\bH&¨\u0006)"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/backend/RenderBackend;", "", "beginFrame", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bindTexture2D", "textureHandle", "", "endFrame", "onContextInitialized", "setMaterialColor", "rgba", "selected", "", "setTextureEnabled", "enabled", "setUniform1i", "uniformLocation", VrSettingsProviderContract.SETTING_VALUE_KEY, "setUniform4f", "x", "", "y", "z", "w", "setUniformMatrix4fv", "values", "", TypedValues.CycleType.S_WAVE_OFFSET, "submitMeshDraw", "drawableGeometry", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "faceIndex", "legacyFaceBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "texMatrix", "texMatrixOffset", "unbindTexture2D", "useProgram", "programHandle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface RenderBackend {
    void beginFrame(RenderContext renderContext);

    void bindTexture2D(int textureHandle);

    void endFrame(RenderContext renderContext);

    void onContextInitialized(RenderContext renderContext);

    void setMaterialColor(RenderContext renderContext, int rgba, boolean selected);

    void setTextureEnabled(RenderContext renderContext, boolean enabled);

    void setUniform1i(int uniformLocation, int value);

    void setUniform4f(int uniformLocation, float x, float y, float z, float w);

    void setUniformMatrix4fv(int uniformLocation, float[] values, int offset);

    void submitMeshDraw(RenderContext renderContext, DrawableGeometry drawableGeometry, int faceIndex, GLLoadableBuffer legacyFaceBuffer, float[] texMatrix, int texMatrixOffset);

    void unbindTexture2D();

    void useProgram(int programHandle);
}
