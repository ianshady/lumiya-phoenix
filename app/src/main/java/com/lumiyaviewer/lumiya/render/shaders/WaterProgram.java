package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import kotlin.Metadata;

/* JADX INFO: compiled from: WaterProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\t\n\u0002\u0010\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\r\u001a\u00020\u000eH\u0014R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/WaterProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderProgram;", "()V", "uAmplitude", "", "uDirection", "uFrequency", "uMVPMatrix", "uObjWorldMatrix", "uPhase", "uTime", "vColor", "vPosition", "bindVariables", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WaterProgram extends ShaderProgram {
    public int uAmplitude;
    public int uDirection;
    public int uFrequency;
    public int uMVPMatrix;
    public int uObjWorldMatrix;
    public int uPhase;
    public int uTime;
    public int vColor;
    public int vPosition;

    public WaterProgram() {
        super(Shader.WaterVertexShader, Shader.WaterFragmentShader);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        this.vPosition = GLES20.glGetAttribLocation(this.handle, "vPosition");
        this.vColor = GLES20.glGetUniformLocation(this.handle, "vColor");
        this.uMVPMatrix = GLES20.glGetUniformLocation(this.handle, "uMVPMatrix");
        this.uObjWorldMatrix = GLES20.glGetUniformLocation(this.handle, "uObjWorldMatrix");
        this.uTime = GLES20.glGetUniformLocation(this.handle, "time");
        this.uFrequency = GLES20.glGetUniformLocation(this.handle, "frequency");
        this.uPhase = GLES20.glGetUniformLocation(this.handle, TypedValues.CycleType.S_WAVE_PHASE);
        this.uAmplitude = GLES20.glGetUniformLocation(this.handle, "amplitude");
        this.uDirection = GLES20.glGetUniformLocation(this.handle, "direction");
    }
}
