package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SkyProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\b\u0010\u0010\u001a\u00020\rH\u0014J\b\u0010\u0011\u001a\u00020\u0012H\u0016R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/SkyProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderProgram;", "()V", "fragmentShader", "Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "(Lcom/lumiyaviewer/lumiya/render/shaders/Shader;)V", "hazeColor", "", "hazeHorizon", "skyColor", "uMVPMatrix", "vPosition", "ApplyWindlight", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bindVariables", "hasCloudsTexture", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SkyProgram extends ShaderProgram {
    public int hazeColor;
    public int hazeHorizon;
    public int skyColor;
    public int uMVPMatrix;
    public int vPosition;

    public SkyProgram() {
        super(Shader.SkyVertexShader, Shader.SkyNoCloudsFragmentShader);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SkyProgram(Shader fragmentShader) {
        super(Shader.SkyVertexShader, fragmentShader);
        Intrinsics.checkNotNullParameter(fragmentShader, "fragmentShader");
    }

    public void ApplyWindlight(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        WindlightPreset windlightPreset = renderContext.getWindlightPreset();
        int i = this.skyColor;
        float[] fArr = windlightPreset.blue_horizon;
        Intrinsics.checkNotNull(fArr);
        float f = fArr[0];
        float[] fArr2 = windlightPreset.sunlight_color;
        Intrinsics.checkNotNull(fArr2);
        float f2 = f + fArr2[0];
        float[] fArr3 = windlightPreset.ambient;
        Intrinsics.checkNotNull(fArr3);
        float f3 = f2 + fArr3[0];
        float[] fArr4 = windlightPreset.blue_density;
        Intrinsics.checkNotNull(fArr4);
        float f4 = f3 * fArr4[0];
        float[] fArr5 = windlightPreset.blue_horizon;
        Intrinsics.checkNotNull(fArr5);
        float f5 = fArr5[1];
        float[] fArr6 = windlightPreset.sunlight_color;
        Intrinsics.checkNotNull(fArr6);
        float f6 = f5 + fArr6[1];
        float[] fArr7 = windlightPreset.ambient;
        Intrinsics.checkNotNull(fArr7);
        float f7 = f6 + fArr7[1];
        float[] fArr8 = windlightPreset.blue_density;
        Intrinsics.checkNotNull(fArr8);
        float f8 = f7 * fArr8[1];
        float[] fArr9 = windlightPreset.blue_horizon;
        Intrinsics.checkNotNull(fArr9);
        float f9 = fArr9[2];
        float[] fArr10 = windlightPreset.sunlight_color;
        Intrinsics.checkNotNull(fArr10);
        float f10 = f9 + fArr10[2];
        float[] fArr11 = windlightPreset.ambient;
        Intrinsics.checkNotNull(fArr11);
        float f11 = f10 + fArr11[2];
        float[] fArr12 = windlightPreset.blue_density;
        Intrinsics.checkNotNull(fArr12);
        GLES20.glUniform3f(i, f4, f8, f11 * fArr12[2]);
        int i2 = this.hazeHorizon;
        float[] fArr13 = windlightPreset.haze_horizon;
        Intrinsics.checkNotNull(fArr13);
        GLES20.glUniform1f(i2, fArr13[0]);
        int i3 = this.hazeColor;
        float[] fArr14 = windlightPreset.haze_density;
        Intrinsics.checkNotNull(fArr14);
        float f12 = fArr14[0];
        float[] fArr15 = windlightPreset.ambient;
        Intrinsics.checkNotNull(fArr15);
        float f13 = f12 * fArr15[0];
        float[] fArr16 = windlightPreset.haze_density;
        Intrinsics.checkNotNull(fArr16);
        float f14 = fArr16[0];
        float[] fArr17 = windlightPreset.ambient;
        Intrinsics.checkNotNull(fArr17);
        float f15 = f14 * fArr17[1];
        float[] fArr18 = windlightPreset.ambient;
        Intrinsics.checkNotNull(fArr18);
        float f16 = fArr18[2];
        float[] fArr19 = windlightPreset.haze_density;
        Intrinsics.checkNotNull(fArr19);
        GLES20.glUniform3f(i3, f13, f15, f16 * fArr19[0]);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        this.vPosition = GLES20.glGetAttribLocation(this.handle, "vPosition");
        this.uMVPMatrix = GLES20.glGetUniformLocation(this.handle, "uMVPMatrix");
        this.skyColor = GLES20.glGetUniformLocation(this.handle, "skyColor");
        this.hazeHorizon = GLES20.glGetUniformLocation(this.handle, "hazeHorizon");
        this.hazeColor = GLES20.glGetUniformLocation(this.handle, "hazeColor");
    }

    public boolean hasCloudsTexture() {
        return false;
    }
}
