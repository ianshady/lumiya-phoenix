package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PrimProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005B\u000f\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\u000b\u001a\u00020\fH\u0014R\u0012\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/PrimProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/BasicPrimProgram;", "vertex", "Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "fragment", "(Lcom/lumiyaviewer/lumiya/render/shaders/Shader;Lcom/lumiyaviewer/lumiya/render/shaders/Shader;)V", "opaque", "", "(Z)V", "uTexMatrix", "", "bindVariables", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PrimProgram extends BasicPrimProgram {
    public int uTexMatrix;
    /* BUILD 7.1 (materials): the per-face material stage
     * (materials-specular-audit.md S5 steps 4-5). Locations for
     * the material uniforms declared by prim.fsh /
     * prim_opaque.fsh / prim_30.fsh / prim_opaque_30.fsh; every
     * PrimProgram subclass pairs with one of those fragments,
     * so the locations are live for all of them. DrawablePrim
     * uploads them per face; uMatMode 0 is the pre-7.1
     * diffuse-only path, bit-identical to 6.9/7.0. */
    public int sMRTexture;
    public int sNormalTexture;
    public int sEmissiveTexture;
    public int uTexMatrixMR;
    public int uTexMatrixNormal;
    public int uTexMatrixEmissive;
    public int uMatMode;
    public int uCameraPosition;
    public int uMetallic;
    public int uRoughness;
    public int uEmissiveFactor;
    public int uSpecColor;
    public int uSpecExponent;
    public int uEnvIntensity;
    public int uAlphaCutoff;
    /* BUILD 9.79: staged blended discard floor (prim.fsh
     * only; -1 in the opaque pair and prim_30, inert). */
    public int uAlphaFloor;
    public int uLegacyEmissive;
    public int uFullbright;
    public int uGlow;
    public int uNormalScale;
    public int uUseMRTexture;
    public int uUseNormalTexture;
    public int uUseEmissiveTexture;
    public int uUseSpecTexture;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PrimProgram(Shader vertex, Shader fragment) {
        super(vertex, fragment);
        Intrinsics.checkNotNullParameter(vertex, "vertex");
        Intrinsics.checkNotNullParameter(fragment, "fragment");
    }

    public PrimProgram(boolean opaque) {
        super(Shader.PrimVertexShader, opaque ? Shader.PrimOpaqueFragmentShader : Shader.PrimFragmentShader);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.BasicPrimProgram, com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        super.bindVariables();
        this.uTexMatrix = GLES20.glGetUniformLocation(this.handle, "uTexMatrix");
        this.sMRTexture = GLES20.glGetUniformLocation(this.handle, "sMRTexture");
        this.sNormalTexture = GLES20.glGetUniformLocation(this.handle, "sNormalTexture");
        this.sEmissiveTexture = GLES20.glGetUniformLocation(this.handle, "sEmissiveTexture");
        this.uTexMatrixMR = GLES20.glGetUniformLocation(this.handle, "uTexMatrixMR");
        this.uTexMatrixNormal = GLES20.glGetUniformLocation(this.handle, "uTexMatrixNormal");
        this.uTexMatrixEmissive = GLES20.glGetUniformLocation(this.handle, "uTexMatrixEmissive");
        this.uMatMode = GLES20.glGetUniformLocation(this.handle, "uMatMode");
        this.uCameraPosition = GLES20.glGetUniformLocation(this.handle, "uCameraPosition");
        this.uMetallic = GLES20.glGetUniformLocation(this.handle, "uMetallic");
        this.uRoughness = GLES20.glGetUniformLocation(this.handle, "uRoughness");
        this.uEmissiveFactor = GLES20.glGetUniformLocation(this.handle, "uEmissiveFactor");
        this.uSpecColor = GLES20.glGetUniformLocation(this.handle, "uSpecColor");
        this.uSpecExponent = GLES20.glGetUniformLocation(this.handle, "uSpecExponent");
        this.uEnvIntensity = GLES20.glGetUniformLocation(this.handle, "uEnvIntensity");
        this.uAlphaCutoff = GLES20.glGetUniformLocation(this.handle, "uAlphaCutoff");
        this.uAlphaFloor = GLES20.glGetUniformLocation(this.handle, "uAlphaFloor");
        this.uLegacyEmissive = GLES20.glGetUniformLocation(this.handle, "uLegacyEmissive");
        this.uFullbright = GLES20.glGetUniformLocation(this.handle, "uFullbright");
        this.uGlow = GLES20.glGetUniformLocation(this.handle, "uGlow");
        this.uNormalScale = GLES20.glGetUniformLocation(this.handle, "uNormalScale");
        this.uUseMRTexture = GLES20.glGetUniformLocation(this.handle, "uUseMRTexture");
        this.uUseNormalTexture = GLES20.glGetUniformLocation(this.handle, "uUseNormalTexture");
        this.uUseEmissiveTexture = GLES20.glGetUniformLocation(this.handle, "uUseEmissiveTexture");
        this.uUseSpecTexture = GLES20.glGetUniformLocation(this.handle, "uUseSpecTexture");
    }
}
