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
    /* BUILD 9.69: discs + bloom + custom textures.
     * Locations may be -1 on a shader without them;
     * glUniform on -1 is ignored. */
    public int sunDir;
    public int moonDir;
    public int sunColor;
    public int moonColor;
    public int discRadius;
    public int sunTexture;
    public int moonTexture;
    public int bloomTexture;
    public int texFlags;
    public int cloudTexture;
    public int cloudParams;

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
        applyBodies(renderContext);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        this.vPosition = GLES20.glGetAttribLocation(this.handle, "vPosition");
        this.uMVPMatrix = GLES20.glGetUniformLocation(this.handle, "uMVPMatrix");
        this.skyColor = GLES20.glGetUniformLocation(this.handle, "skyColor");
        this.hazeHorizon = GLES20.glGetUniformLocation(this.handle, "hazeHorizon");
        this.hazeColor = GLES20.glGetUniformLocation(this.handle, "hazeColor");
        this.sunDir = GLES20.glGetUniformLocation(this.handle, "sunDir");
        this.moonDir = GLES20.glGetUniformLocation(this.handle, "moonDir");
        this.sunColor = GLES20.glGetUniformLocation(this.handle, "sunColor");
        this.moonColor = GLES20.glGetUniformLocation(this.handle, "moonColor");
        this.discRadius = GLES20.glGetUniformLocation(this.handle, "discRadius");
        this.sunTexture = GLES20.glGetUniformLocation(this.handle, "sunTexture");
        this.moonTexture = GLES20.glGetUniformLocation(this.handle, "moonTexture");
        this.bloomTexture = GLES20.glGetUniformLocation(this.handle, "bloomTexture");
        this.texFlags = GLES20.glGetUniformLocation(this.handle, "texFlags");
        this.cloudTexture = GLES20.glGetUniformLocation(this.handle, "cloudTexture");
        this.cloudParams = GLES20.glGetUniformLocation(this.handle, "cloudParams");
    }

    /* BUILD 9.69: preset space (x east, y up,
     * z -north) -> dome space (x east, y north,
     * z up), normalized. */
    public static float[] domeDir(float[] presetDir) {
        float x = presetDir[0];
        float y = -presetDir[2];
        float z = presetDir[1];
        float len = (float) Math.sqrt(x * x + y * y + z * z);
        if (len < 0.0001f) {
            return new float[]{0.0f, 0.0f, 1.0f};
        }
        return new float[]{x / len, y / len, z / len};
    }

    /* BUILD 9.69 disc/bloom uniforms. Texture-use
     * flags start at 0; WindlightSky raises them
     * after binding a loaded custom texture. */
    public void applyBodies(RenderContext renderContext) {
        WindlightPreset preset =
                renderContext.getWindlightPreset();
        float[] sun = domeDir(preset.lightnorm);
        float[] moon = domeDir(preset.moonDir);
        GLES20.glUniform3f(this.sunDir, sun[0], sun[1],
                sun[2]);
        GLES20.glUniform3f(this.moonDir, moon[0], moon[1],
                moon[2]);
        float sunFade = com.lumiyaviewer.lumiya.slproto
                .windlight.EnvironmentManager.discFade(
                        preset.lightnorm[1], false);
        float moonFade = com.lumiyaviewer.lumiya.slproto
                .windlight.EnvironmentManager.discFade(
                        preset.moonDir[1], true);
        GLES20.glUniform4f(this.sunColor,
                Math.min(1.2f, preset.sunlight_color[0]
                        * 1.6f + 0.25f),
                Math.min(1.2f, preset.sunlight_color[1]
                        * 1.6f + 0.22f),
                Math.min(1.2f, preset.sunlight_color[2]
                        * 1.6f + 0.18f),
                sunFade);
        float mb = Math.max(0.0f,
                Math.min(1.5f, preset.moonBrightness));
        GLES20.glUniform4f(this.moonColor, mb, mb, mb,
                moonFade);
        GLES20.glUniform2f(this.discRadius,
                com.lumiyaviewer.lumiya.slproto.windlight
                        .EnvironmentManager.discRadius(
                                preset.sunScale),
                com.lumiyaviewer.lumiya.slproto.windlight
                        .EnvironmentManager.discRadius(
                                preset.moonScale));
        GLES20.glUniform1i(this.cloudTexture, 1);
        GLES20.glUniform1i(this.sunTexture, 2);
        GLES20.glUniform1i(this.moonTexture, 3);
        GLES20.glUniform1i(this.bloomTexture, 4);
        float bloomStrength = Math.max(0.0f, Math.min(
                1.0f, preset.star_brightness * 0.1f));
        GLES20.glUniform4f(this.texFlags, 0.0f, 0.0f,
                0.0f, bloomStrength);
        float cloudScale = preset.cloudScale > 0.001f
                ? preset.cloudScale : 0.42f;
        GLES20.glUniform4f(this.cloudParams, 0.0f,
                cloudScale * 0.5f, 0.0f, 0.0f);
    }

    public boolean hasCloudsTexture() {
        return false;
    }
}
