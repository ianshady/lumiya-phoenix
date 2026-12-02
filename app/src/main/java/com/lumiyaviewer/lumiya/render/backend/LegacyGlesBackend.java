package com.lumiyaviewer.lumiya.render.backend;

import android.opengl.GLES10;
import android.opengl.GLES11;
import android.opengl.GLES20;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LegacyGlesBackend.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 *2\u00020\u0001:\u0001*B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u000b\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J \u0010\f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\t2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0018\u0010\u0010\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u000fH\u0016J\u0018\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\t2\u0006\u0010\u0014\u001a\u00020\tH\u0016J0\u0010\u0015\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\t2\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00172\u0006\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u001a\u001a\u00020\u0017H\u0016J \u0010\u001b\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\t2\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\tH\u0016J:\u0010\u001f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\t2\b\u0010#\u001a\u0004\u0018\u00010$2\u0006\u0010%\u001a\u00020\u001d2\u0006\u0010&\u001a\u00020\tH\u0016J\b\u0010'\u001a\u00020\u0004H\u0016J\u0010\u0010(\u001a\u00020\u00042\u0006\u0010)\u001a\u00020\tH\u0016¨\u0006+"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/backend/LegacyGlesBackend;", "Lcom/lumiyaviewer/lumiya/render/backend/RenderBackend;", "()V", "beginFrame", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bindTexture2D", "textureHandle", "", "endFrame", "onContextInitialized", "setMaterialColor", "rgba", "selected", "", "setTextureEnabled", "enabled", "setUniform1i", "uniformLocation", VrSettingsProviderContract.SETTING_VALUE_KEY, "setUniform4f", "x", "", "y", "z", "w", "setUniformMatrix4fv", "values", "", TypedValues.CycleType.S_WAVE_OFFSET, "submitMeshDraw", "drawableGeometry", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableGeometry;", "faceIndex", "legacyFaceBuffer", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "texMatrix", "texMatrixOffset", "unbindTexture2D", "useProgram", "programHandle", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LegacyGlesBackend implements RenderBackend {
    private static final Companion Companion = new Companion(null);

    @Deprecated
    public static final int GL_MODELVIEW = 5888;

    @Deprecated
    public static final int GL_TEXTURE = 5890;

    @Deprecated
    public static final int GL_TEXTURE_2D = 3553;

    @Deprecated
    public static final int GL_TEXTURE_COORD_ARRAY = 32888;

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void onContextInitialized(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void beginFrame(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void endFrame(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void useProgram(int programHandle) {
        GLES20.glUseProgram(programHandle);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void bindTexture2D(int textureHandle) {
        GLES20.glBindTexture(GL_TEXTURE_2D, textureHandle);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void unbindTexture2D() {
        bindTexture2D(0);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void setTextureEnabled(RenderContext renderContext, boolean enabled) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (!renderContext.getHasGL20()) {
            if (enabled) {
                GLES10.glEnable(GL_TEXTURE_2D);
                GLES10.glEnableClientState(GL_TEXTURE_COORD_ARRAY);
                return;
            } else {
                GLES10.glDisable(GL_TEXTURE_2D);
                GLES10.glDisableClientState(GL_TEXTURE_COORD_ARRAY);
                return;
            }
        }
        if (!enabled && renderContext.getCurPrimProgram() != null) {
            unbindTexture2D();
        }
        PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
        if (curPrimProgram != null) {
            curPrimProgram.setTextureEnabled(enabled);
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void setMaterialColor(RenderContext renderContext, int rgba, boolean selected) {
        float f;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        float r = selected ? 1.0f : (255 - (rgba & 255)) / 255.0f;
        float f2 = 0.0f;
        if (!selected) {
            f = (255 - ((rgba >> 8) & 255)) / 255.0f;
        } else {
            f = 0.0f;
        }
        float g = f;
        if (!selected) {
            f2 = (255 - ((rgba >> 16) & 255)) / 255.0f;
        }
        float b = f2;
        float a = selected ? 0.6f : (255 - ((rgba >> 24) & 255)) / 255.0f;
        if (renderContext.getHasGL20()) {
            PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram);
            setUniform4f(curPrimProgram.vColor, r, g, b, a);
            return;
        }
        GLES10.glColor4f(r, g, b, a);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void setUniform1i(int uniformLocation, int value) {
        GLES20.glUniform1i(uniformLocation, value);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void setUniform4f(int uniformLocation, float x, float y, float z, float w) {
        GLES20.glUniform4f(uniformLocation, x, y, z, w);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void setUniformMatrix4fv(int uniformLocation, float[] values, int offset) {
        Intrinsics.checkNotNullParameter(values, "values");
        GLES20.glUniformMatrix4fv(uniformLocation, 1, false, values, offset);
    }

    @Override // com.lumiyaviewer.lumiya.render.backend.RenderBackend
    public void submitMeshDraw(RenderContext renderContext, DrawableGeometry drawableGeometry, int faceIndex, GLLoadableBuffer legacyFaceBuffer, float[] texMatrix, int texMatrixOffset) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        Intrinsics.checkNotNullParameter(drawableGeometry, "drawableGeometry");
        Intrinsics.checkNotNullParameter(texMatrix, "texMatrix");
        if (renderContext.getHasGL20()) {
            PrimProgram curPrimProgram = renderContext.getCurPrimProgram();
            Intrinsics.checkNotNull(curPrimProgram);
            setUniformMatrix4fv(curPrimProgram.uTexMatrix, texMatrix, texMatrixOffset);
            if (faceIndex != -1) {
                drawableGeometry.GLDrawFace20(renderContext, faceIndex);
                return;
            } else {
                drawableGeometry.GLDrawAll20(renderContext);
                return;
            }
        }
        GLES11.glMatrixMode(GL_TEXTURE);
        GLES11.glPushMatrix();
        GLES11.glLoadMatrixf(texMatrix, texMatrixOffset);
        if (faceIndex == -1) {
            drawableGeometry.GLDrawAll10(renderContext);
        } else {
            Intrinsics.checkNotNull(legacyFaceBuffer);
            drawableGeometry.GLDrawFace10(renderContext, faceIndex, legacyFaceBuffer);
        }
        GLES11.glPopMatrix();
        GLES11.glMatrixMode(GL_MODELVIEW);
    }

    /* JADX INFO: compiled from: LegacyGlesBackend.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/backend/LegacyGlesBackend$Companion;", "", "()V", "GL_MODELVIEW", "", "GL_TEXTURE", "GL_TEXTURE_2D", "GL_TEXTURE_COORD_ARRAY", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }
}
