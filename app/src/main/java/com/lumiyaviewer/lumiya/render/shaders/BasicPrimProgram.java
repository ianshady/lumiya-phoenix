package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BasicPrimProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\f\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0018\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018J\b\u0010\u0019\u001a\u00020\u0014H\u0014J\u000e\u0010\u001a\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00020\u001cR\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/BasicPrimProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderProgram;", "vertexShader", "Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "fragmentShader", "(Lcom/lumiyaviewer/lumiya/render/shaders/Shader;Lcom/lumiyaviewer/lumiya/render/shaders/Shader;)V", "LightAmbientColor", "", "LightDiffuseColor", "LightDiffuseDir", "sTexture", "uMVPMatrix", "uObjCoordScale", "uObjWorldMatrix", "useTexture", "vColor", "vNormal", "vPosition", "vTexCoord", "SetupLighting", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "windlightPreset", "Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset;", "bindVariables", "setTextureEnabled", "textureEnabled", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class BasicPrimProgram extends ShaderProgram {
    public int LightAmbientColor;
    public int LightDiffuseColor;
    public int LightDiffuseDir;
    public int sTexture;
    public int uMVPMatrix;
    public int uObjCoordScale;
    public int uObjWorldMatrix;
    public int useTexture;
    public int vColor;
    public int vNormal;
    public int vPosition;
    public int vTexCoord;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public BasicPrimProgram(Shader vertexShader, Shader fragmentShader) {
        super(vertexShader, fragmentShader);
        Intrinsics.checkNotNullParameter(vertexShader, "vertexShader");
        Intrinsics.checkNotNullParameter(fragmentShader, "fragmentShader");
    }

    public final void SetupLighting(RenderContext renderContext, WindlightPreset windlightPreset) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        if (windlightPreset == null) {
            GLES20.glUniform3f(this.LightDiffuseDir, 0.0f, 1.0f, 0.0f);
            GLES20.glUniform3f(this.LightDiffuseColor, 0.0f, 0.0f, 0.0f);
            GLES20.glUniform3f(this.LightAmbientColor, 1.0f, 1.0f, 1.0f);
            return;
        }
        int i = this.LightDiffuseDir;
        float[] fArr = windlightPreset.lightnorm;
        Intrinsics.checkNotNull(fArr);
        float f = fArr[0];
        float[] fArr2 = windlightPreset.lightnorm;
        Intrinsics.checkNotNull(fArr2);
        float f2 = fArr2[2];
        float[] fArr3 = windlightPreset.lightnorm;
        Intrinsics.checkNotNull(fArr3);
        GLES20.glUniform3f(i, f, f2, -fArr3[1]);
        float[] fArr4 = windlightPreset.lightnorm;
        Intrinsics.checkNotNull(fArr4);
        if (Math.abs(fArr4[1]) <= 0.1f) {
            GLES20.glUniform3f(this.LightDiffuseColor, 0.0f, 0.0f, 0.0f);
        } else {
            GLES20.glUniform3fv(this.LightDiffuseColor, 1, renderContext.underWater ? windlightPreset.sunlightBelowWater : windlightPreset.sunlight_color, 0);
        }
        GLES20.glUniform3fv(this.LightAmbientColor, 1, renderContext.underWater ? windlightPreset.ambientBelowWater : windlightPreset.ambient, 0);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        this.vPosition = GLES20.glGetAttribLocation(this.handle, "vPosition");
        this.vTexCoord = GLES20.glGetAttribLocation(this.handle, "vTexCoord");
        this.vNormal = GLES20.glGetAttribLocation(this.handle, "vNormal");
        this.vColor = GLES20.glGetUniformLocation(this.handle, "vColor");
        this.sTexture = GLES20.glGetUniformLocation(this.handle, "sTexture");
        this.useTexture = GLES20.glGetUniformLocation(this.handle, "useTexture");
        this.uMVPMatrix = GLES20.glGetUniformLocation(this.handle, "uMVPMatrix");
        this.uObjWorldMatrix = GLES20.glGetUniformLocation(this.handle, "uObjWorldMatrix");
        this.uObjCoordScale = GLES20.glGetUniformLocation(this.handle, "uObjCoordScale");
        this.LightDiffuseDir = GLES20.glGetUniformLocation(this.handle, "LightDiffuseDir");
        this.LightDiffuseColor = GLES20.glGetUniformLocation(this.handle, "LightDiffuseColor");
        this.LightAmbientColor = GLES20.glGetUniformLocation(this.handle, "LightAmbientColor");
    }

    public final void setTextureEnabled(boolean textureEnabled) {
        GLES20.glUniform1i(this.useTexture, textureEnabled ? 1 : 0);
    }
}
