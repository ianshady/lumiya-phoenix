package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import android.opengl.GLES30;
import kotlin.Metadata;

/* JADX INFO: compiled from: RiggedMeshProgram30.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\f\n\u0002\u0010\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0012\u001a\u00020\u0013H\u0014R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/RiggedMeshProgram30;", "Lcom/lumiyaviewer/lumiya/render/shaders/PrimProgram;", "opaque", "", "(Z)V", "uAnimationDataBlockIndex", "", "uAnimationDataBlockSize", "uBindShapeMatrix", "uJointMapArrayStride", "uJointMapOffset", "uJointMatricesArrayStride", "uJointMatricesColumnStride", "uJointMatricesOffset", "uRiggingDataBlockIndex", "uRiggingDataBlockSize", "vJoint", "vWeight", "bindVariables", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RiggedMeshProgram30 extends PrimProgram {
    /* BUILD 9.190: SkinPaletteData block (binding
     * 2) + CPU normal-matrix uniforms replace the
     * RiggingData/AnimationData blocks. */
    public int uBindShapeMatrix;
    public int uObjNormalMatrix;
    public int uBindNormalMatrix;
    public int uSkinPaletteBlockIndex;
    public int uSkinPaletteBlockSize;
    public int vJoint;
    public int vWeight;

    public RiggedMeshProgram30(boolean opaque) {
        super(Shader.RiggedMeshVertexShader30, opaque ? Shader.PrimOpaqueFragmentShader30 : Shader.PrimFragmentShader30);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.PrimProgram, com.lumiyaviewer.lumiya.render.shaders.BasicPrimProgram, com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        super.bindVariables();
        this.vWeight = GLES20.glGetAttribLocation(this.handle, "vWeight");
        this.vJoint = GLES20.glGetAttribLocation(this.handle, "vJoint");
        this.uBindShapeMatrix = GLES20.glGetUniformLocation(this.handle, "uBindShapeMatrix");
        this.uObjNormalMatrix = GLES20.glGetUniformLocation(this.handle, "uObjNormalMatrix");
        this.uBindNormalMatrix = GLES20.glGetUniformLocation(this.handle, "uBindNormalMatrix");
        int[] ints = new int[1];
        this.uSkinPaletteBlockIndex = GLES30.glGetUniformBlockIndex(this.handle, "SkinPaletteData");
        if (this.uSkinPaletteBlockIndex >= 0) {
            GLES30.glGetActiveUniformBlockiv(this.handle, this.uSkinPaletteBlockIndex, 35392, ints, 0);
            this.uSkinPaletteBlockSize = ints[0];
            GLES30.glUniformBlockBinding(this.handle, this.uSkinPaletteBlockIndex, 2);
        }
    }
}
