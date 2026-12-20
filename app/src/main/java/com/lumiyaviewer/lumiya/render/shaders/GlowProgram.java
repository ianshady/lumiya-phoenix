package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;

/* BUILD 9.77: glow halo blur/composite program.
 * Compiled lazily by GlowPass (never in RenderContext's
 * compileShaders, so a failure disables the halo only
 * and can never poison the scene shader verdict). */
public final class GlowProgram extends ShaderProgram {
    public int sTexture;
    public int uTexelStep;
    public int uGain;
    public int vPosition;
    public int vTexCoord;

    public GlowProgram() {
        super(Shader.GlowVertexShader, Shader.GlowFragmentShader);
    }

    @Override
    protected void bindVariables() {
        this.vPosition = GLES20.glGetAttribLocation(this.handle, "vPosition");
        this.vTexCoord = GLES20.glGetAttribLocation(this.handle, "vTexCoord");
        this.sTexture = GLES20.glGetUniformLocation(this.handle, "sTexture");
        this.uTexelStep = GLES20.glGetUniformLocation(this.handle, "uTexelStep");
        this.uGain = GLES20.glGetUniformLocation(this.handle, "uGain");
    }
}
