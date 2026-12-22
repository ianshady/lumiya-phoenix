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
    /* BUILD 9.95: dynamic-light + shadow uniforms live
     * in the basic program so every prim-family program
     * (incl. AvatarProgram, which has no material stage)
     * stages them from SetupLighting. uMatModeBasic /
     * uAlphaCutoffBasic are the same shader uniforms
     * PrimProgram binds under its own field names; the
     * avatar body needs them to enter caster mode 5. */
    public int uLightCount;
    public int uLightPosRadius;
    public int uLightColorFalloff;
    public int uShadowMap;
    public int uShadowEnabled;
    public int uShadowTexel;
    public int uShadowMatrix;
    public int uMatModeBasic;
    public int uAlphaCutoffBasic;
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
            stageDynamicLighting(renderContext, false);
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
        stageDynamicLighting(renderContext, true);
    }

    /* BUILD 9.95: stage local-light + shadow receiver
     * uniforms. world=false (HUD/null preset) and the
     * caster pass itself stage count 0 / shadow off, so
     * HUD, glow and casters never receive. Defaults are
     * exactly 9.94: no lights, shadow factor 1. */
    public final void stageDynamicLighting(RenderContext renderContext, boolean world) {
        boolean active = world && !renderContext.shadowCasterPass
                && !renderContext.glowSourcePass;
        int count = active ? renderContext.lightCount : 0;
        if (this.uLightCount != -1) {
            GLES20.glUniform1i(this.uLightCount, count);
        }
        if (count > 0) {
            if (this.uLightPosRadius != -1) {
                GLES20.glUniform4fv(this.uLightPosRadius, count,
                        renderContext.lightPosRadius, 0);
            }
            if (this.uLightColorFalloff != -1) {
                GLES20.glUniform4fv(this.uLightColorFalloff, count,
                        renderContext.lightColorFalloff, 0);
            }
        }
        boolean shadow = active && renderContext.shadowEnabledThisFrame;
        if (this.uShadowEnabled != -1) {
            GLES20.glUniform1f(this.uShadowEnabled, shadow ? 1.0f : 0.0f);
        }
        if (shadow) {
            if (this.uShadowMap != -1) {
                GLES20.glUniform1i(this.uShadowMap,
                        com.lumiyaviewer.lumiya.render.LightingPass.SHADOW_TEXTURE_UNIT);
            }
            if (this.uShadowTexel != -1) {
                GLES20.glUniform1f(this.uShadowTexel, renderContext.shadowTexel);
            }
            if (this.uShadowMatrix != -1) {
                GLES20.glUniformMatrix4fv(this.uShadowMatrix, 1, false,
                        renderContext.shadowMatrix, 0);
            }
        }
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
        this.uLightCount = GLES20.glGetUniformLocation(this.handle, "uLightCount");
        this.uLightPosRadius = GLES20.glGetUniformLocation(this.handle, "uLightPosRadius");
        this.uLightColorFalloff = GLES20.glGetUniformLocation(this.handle, "uLightColorFalloff");
        this.uShadowMap = GLES20.glGetUniformLocation(this.handle, "uShadowMap");
        this.uShadowEnabled = GLES20.glGetUniformLocation(this.handle, "uShadowEnabled");
        this.uShadowTexel = GLES20.glGetUniformLocation(this.handle, "uShadowTexel");
        this.uShadowMatrix = GLES20.glGetUniformLocation(this.handle, "uShadowMatrix");
        this.uMatModeBasic = GLES20.glGetUniformLocation(this.handle, "uMatMode");
        this.uAlphaCutoffBasic = GLES20.glGetUniformLocation(this.handle, "uAlphaCutoff");
    }

    public final void setTextureEnabled(boolean textureEnabled) {
        GLES20.glUniform1i(this.useTexture, textureEnabled ? 1 : 0);
    }
}
