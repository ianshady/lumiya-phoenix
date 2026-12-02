package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import kotlin.Metadata;

/* JADX INFO: compiled from: QuadProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0014R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/QuadProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderProgram;", "()V", "sTexture", "", "uColor", "uColorize", "uPostTranslate", "uPreTranslate", "uScale", "vPosition", "vTexCoord", "bindVariables", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class QuadProgram extends ShaderProgram {
    public int sTexture;
    public int uColor;
    public int uColorize;
    public int uPostTranslate;
    public int uPreTranslate;
    public int uScale;
    public int vPosition;
    public int vTexCoord;

    public QuadProgram() {
        super(Shader.QuadVertexShader, Shader.QuadFragmentShader);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        this.vPosition = GLES20.glGetAttribLocation(this.handle, "vPosition");
        this.vTexCoord = GLES20.glGetAttribLocation(this.handle, "vTexCoord");
        this.sTexture = GLES20.glGetUniformLocation(this.handle, "sTexture");
        this.uColor = GLES20.glGetUniformLocation(this.handle, "uColor");
        this.uColorize = GLES20.glGetUniformLocation(this.handle, "uColorize");
        this.uPreTranslate = GLES20.glGetUniformLocation(this.handle, "uPreTranslate");
        this.uScale = GLES20.glGetUniformLocation(this.handle, "uScale");
        this.uPostTranslate = GLES20.glGetUniformLocation(this.handle, "uPostTranslate");
    }
}
