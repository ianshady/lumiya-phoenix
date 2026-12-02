package com.lumiyaviewer.lumiya.slproto.avatar;

import android.opengl.GLES10;
import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.glres.buffers.GLLoadableBuffer;
import com.lumiyaviewer.lumiya.render.shaders.AvatarProgram;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAnimatedMeshData.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0018\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0016J\b\u0010\u0017\u001a\u0004\u0018\u00010\nJ\u0006\u0010\u0018\u001a\u00020\u0012J\u0010\u0010\u0019\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0018\u0010\u000b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\r0\fX\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u000eR\u000e\u0010\u000f\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAnimatedMeshData;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLMeshData;", "polyMesh", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "z", "", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;Z)V", "VBOLoaded", "animated", "animatedVertexData", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "glBuffers", "", "Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "[Lcom/lumiyaviewer/lumiya/render/glres/buffers/GLLoadableBuffer;", "texCoordsDirty", "verticesDirty", "GLDraw", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "drawableFaceTexture", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture;", "getAnimatedVertexData", "setVerticesDirty", "setupVBOs", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAnimatedMeshData extends SLMeshData {
    private static final int BUF_INDEX = 1;
    private static final int BUF_TEXCOORD = 2;
    private static final int BUF_VERTEX = 0;
    private static final int BUF_WEIGHTS = 3;
    private boolean VBOLoaded;
    private boolean animated;
    private DirectByteBuffer animatedVertexData;
    private GLLoadableBuffer[] glBuffers;
    private boolean texCoordsDirty;
    private boolean verticesDirty;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SLAnimatedMeshData(SLPolyMesh polyMesh, boolean z) {
        super(polyMesh);
        Intrinsics.checkNotNullParameter(polyMesh, "polyMesh");
        this.glBuffers = new GLLoadableBuffer[4];
        boolean z2 = false;
        if (polyMesh.getHasWeights() && !z) {
            z2 = true;
        }
        this.animated = z2;
        if (!this.animated) {
            this.animatedVertexData = null;
            return;
        }
        DirectByteBuffer vertexBuffer$app_debug = getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug);
        this.animatedVertexData = new DirectByteBuffer(vertexBuffer$app_debug);
        this.verticesDirty = true;
    }

    private final void setupVBOs(RenderContext renderContext) {
        if (!this.VBOLoaded || this.texCoordsDirty || this.verticesDirty) {
            if (!this.VBOLoaded || this.verticesDirty) {
                DirectByteBuffer directByteBuffer = this.animated ? this.animatedVertexData : getVertexBuffer();
                if (this.glBuffers[0] == null) {
                    GLLoadableBuffer[] gLLoadableBufferArr = this.glBuffers;
                    Intrinsics.checkNotNull(directByteBuffer);
                    gLLoadableBufferArr[0] = new GLLoadableBuffer(directByteBuffer);
                } else if (this.animated) {
                    GLLoadableBuffer gLLoadableBuffer = this.glBuffers[0];
                    Intrinsics.checkNotNull(gLLoadableBuffer);
                    gLLoadableBuffer.Reload(renderContext);
                }
            }
            if (!this.VBOLoaded) {
                if (renderContext.getHasGL20()) {
                    SLPolyMesh referenceData$app_debug = getReferenceData();
                    Intrinsics.checkNotNull(referenceData$app_debug);
                    if (referenceData$app_debug.getHasWeights()) {
                        GLLoadableBuffer[] gLLoadableBufferArr2 = this.glBuffers;
                        SLPolyMesh referenceData$app_debug2 = getReferenceData();
                        Intrinsics.checkNotNull(referenceData$app_debug2);
                        DirectByteBuffer weightsBuffer$app_debug = referenceData$app_debug2.getWeightsBuffer();
                        Intrinsics.checkNotNull(weightsBuffer$app_debug);
                        gLLoadableBufferArr2[3] = new GLLoadableBuffer(weightsBuffer$app_debug);
                    }
                }
                GLLoadableBuffer[] gLLoadableBufferArr3 = this.glBuffers;
                DirectByteBuffer indexBuffer$app_debug = getIndexBuffer();
                Intrinsics.checkNotNull(indexBuffer$app_debug);
                gLLoadableBufferArr3[1] = new GLLoadableBuffer(indexBuffer$app_debug);
            }
            if (!this.VBOLoaded || this.texCoordsDirty) {
                if (this.glBuffers[2] == null) {
                    GLLoadableBuffer[] gLLoadableBufferArr4 = this.glBuffers;
                    DirectByteBuffer texCoordsBuffer$app_debug = getTexCoordsBuffer();
                    Intrinsics.checkNotNull(texCoordsBuffer$app_debug);
                    gLLoadableBufferArr4[2] = new GLLoadableBuffer(texCoordsBuffer$app_debug);
                } else {
                    GLLoadableBuffer gLLoadableBuffer2 = this.glBuffers[2];
                    Intrinsics.checkNotNull(gLLoadableBuffer2);
                    gLLoadableBuffer2.Reload(renderContext);
                }
            }
            this.VBOLoaded = true;
            this.verticesDirty = false;
            this.texCoordsDirty = false;
        }
    }

    public final void GLDraw(RenderContext renderContext, DrawableFaceTexture drawableFaceTexture) {
        boolean z;
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        setupVBOs(renderContext);
        if (drawableFaceTexture == null) {
            z = false;
        } else {
            if (!renderContext.getHasGL20()) {
                GLES10.glEnable(LegacyGlesBackend.GL_TEXTURE_2D);
            }
            boolean z2 = drawableFaceTexture.GLDraw(renderContext);
            if (!z2 && !renderContext.getHasGL20()) {
                GLES10.glDisable(LegacyGlesBackend.GL_TEXTURE_2D);
            }
            z = z2;
        }
        boolean z3 = renderContext.getHasGL20();
        if (!z3) {
            SLPolyMesh referenceData$app_debug = getReferenceData();
            Intrinsics.checkNotNull(referenceData$app_debug);
            if ((referenceData$app_debug.getHasWeights() ? this.animatedVertexData : getVertexBuffer()) != null) {
                GLES10.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                GLLoadableBuffer gLLoadableBuffer = this.glBuffers[0];
                Intrinsics.checkNotNull(gLLoadableBuffer);
                gLLoadableBuffer.Bind(renderContext, 32884, 3, 5126, 24, 0);
                GLLoadableBuffer gLLoadableBuffer2 = this.glBuffers[0];
                Intrinsics.checkNotNull(gLLoadableBuffer2);
                gLLoadableBuffer2.Bind(renderContext, 32885, 3, 5126, 24, 12);
                GLLoadableBuffer gLLoadableBuffer3 = this.glBuffers[2];
                Intrinsics.checkNotNull(gLLoadableBuffer3);
                gLLoadableBuffer3.Bind(renderContext, LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY, 2, 5126, 8, 0);
                GLLoadableBuffer gLLoadableBuffer4 = this.glBuffers[1];
                Intrinsics.checkNotNull(gLLoadableBuffer4);
                gLLoadableBuffer4.BindElements(renderContext);
                GLLoadableBuffer gLLoadableBuffer5 = this.glBuffers[1];
                Intrinsics.checkNotNull(gLLoadableBuffer5);
                gLLoadableBuffer5.DrawElements(renderContext, 4, getNumFaces() * 3, 5123, 0);
                GLES10.glDisableClientState(32885);
                GLES10.glDisableClientState(LegacyGlesBackend.GL_TEXTURE_COORD_ARRAY);
            }
        } else if (this.VBOLoaded) {
            AvatarProgram avatarProgram = renderContext.getAvatarProgram();
            Intrinsics.checkNotNull(avatarProgram);
            avatarProgram.setTextureEnabled(z);
            if (!z) {
                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
            }
            renderContext.glObjWorldApplyMatrix(avatarProgram.uObjWorldMatrix);
            if (z) {
                GLES20.glUniform4f(avatarProgram.vColor, 1.0f, 1.0f, 1.0f, 1.0f);
            } else {
                GLES20.glUniform4f(avatarProgram.vColor, 0.5f, 0.5f, 0.5f, 1.0f);
            }
            GLLoadableBuffer gLLoadableBuffer6 = this.glBuffers[0];
            Intrinsics.checkNotNull(gLLoadableBuffer6);
            gLLoadableBuffer6.Bind20(renderContext, avatarProgram.vPosition, 3, 5126, 24, 0);
            GLLoadableBuffer gLLoadableBuffer7 = this.glBuffers[0];
            Intrinsics.checkNotNull(gLLoadableBuffer7);
            gLLoadableBuffer7.Bind20(renderContext, avatarProgram.vNormal, 3, 5126, 24, 12);
            GLLoadableBuffer gLLoadableBuffer8 = this.glBuffers[1];
            Intrinsics.checkNotNull(gLLoadableBuffer8);
            gLLoadableBuffer8.BindElements20(renderContext);
            if (z) {
                GLLoadableBuffer gLLoadableBuffer9 = this.glBuffers[2];
                Intrinsics.checkNotNull(gLLoadableBuffer9);
                gLLoadableBuffer9.Bind20(renderContext, avatarProgram.vTexCoord, 2, 5126, 8, 0);
            } else {
                GLES20.glDisableVertexAttribArray(avatarProgram.vTexCoord);
            }
            if (this.glBuffers[3] != null) {
                GLLoadableBuffer gLLoadableBuffer10 = this.glBuffers[3];
                Intrinsics.checkNotNull(gLLoadableBuffer10);
                gLLoadableBuffer10.Bind20(renderContext, avatarProgram.vWeight, 1, 5126, 4, 0);
                SLPolyMesh referenceData$app_debug2 = getReferenceData();
                Intrinsics.checkNotNull(referenceData$app_debug2);
                int[] jointMap = referenceData$app_debug2.jointMap;
                Intrinsics.checkNotNull(jointMap);
                GLES20.glUniform1iv(avatarProgram.uJointMap, jointMap.length, jointMap, 0);
                GLES20.glUniform1i(avatarProgram.uJointMapLength, jointMap.length);
                GLES20.glUniform1i(avatarProgram.uUseWeight, 1);
            } else {
                GLES20.glDisableVertexAttribArray(avatarProgram.vWeight);
                GLES20.glUniform1i(avatarProgram.uUseWeight, 0);
            }
            GLLoadableBuffer gLLoadableBuffer11 = this.glBuffers[1];
            Intrinsics.checkNotNull(gLLoadableBuffer11);
            gLLoadableBuffer11.DrawElements20(4, getNumFaces() * 3, 5123, 0);
        }
        if (z) {
            if (renderContext.getHasGL20()) {
                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
            } else {
                GLES10.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, 0);
                GLES10.glDisable(LegacyGlesBackend.GL_TEXTURE_2D);
            }
        }
    }

    public final DirectByteBuffer getAnimatedVertexData() {
        return this.animatedVertexData;
    }

    public final void setVerticesDirty() {
        this.verticesDirty = true;
    }
}
