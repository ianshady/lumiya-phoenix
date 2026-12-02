package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import kotlin.Metadata;

/* JADX INFO: compiled from: FlexiPrimProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\b\u001a\u00020\tH\u0014R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/FlexiPrimProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/PrimProgram;", "opaque", "", "(Z)V", "uNumSectionMatrices", "", "uSectionMatrices", "bindVariables", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class FlexiPrimProgram extends PrimProgram {
    public int uNumSectionMatrices;
    public int uSectionMatrices;

    public FlexiPrimProgram(boolean opaque) {
        super(Shader.FlexiVertexShader, opaque ? Shader.PrimOpaqueFragmentShader : Shader.PrimFragmentShader);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.PrimProgram, com.lumiyaviewer.lumiya.render.shaders.BasicPrimProgram, com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        super.bindVariables();
        this.uSectionMatrices = GLES20.glGetUniformLocation(this.handle, "uSectionMatrices");
        this.uNumSectionMatrices = GLES20.glGetUniformLocation(this.handle, "uNumSectionMatrices");
    }
}
