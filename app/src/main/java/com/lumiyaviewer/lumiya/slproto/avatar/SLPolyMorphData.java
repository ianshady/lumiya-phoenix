package com.lumiyaviewer.lumiya.slproto.avatar;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLPolyMorphData.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ \u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aJ \u0010\u001b\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aR\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMorphData;", "", "sLVisualParamID", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLVisualParamID;", "sLPolyMesh", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "dataInputStream", "Ljava/io/DataInputStream;", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLVisualParamID;Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;Ljava/io/DataInputStream;)V", "indexBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "isMasked", "", "mesh", "morphID", "numVertices", "", "texCoordsBuffer", "vertexBuffer", "applyMorphData", "", "sLMeshData", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLMeshData;", "f", "", "gLTexture", "Lcom/lumiyaviewer/lumiya/render/GLTexture;", "applyMorphDataSlow", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLPolyMorphData {
    private DirectByteBuffer indexBuffer;
    private boolean isMasked;
    private SLPolyMesh mesh;
    private SLVisualParamID morphID;
    private int numVertices;
    private DirectByteBuffer texCoordsBuffer;
    private DirectByteBuffer vertexBuffer;

    public SLPolyMorphData(SLVisualParamID sLVisualParamID, SLPolyMesh sLPolyMesh, DataInputStream dataInputStream) throws IOException {
        Intrinsics.checkNotNullParameter(sLVisualParamID, "sLVisualParamID");
        Intrinsics.checkNotNullParameter(sLPolyMesh, "sLPolyMesh");
        Intrinsics.checkNotNullParameter(dataInputStream, "dataInputStream");
        this.morphID = sLVisualParamID;
        this.mesh = sLPolyMesh;
        this.isMasked = dataInputStream.readByte() != 0;
        this.numVertices = dataInputStream.readInt();
        this.vertexBuffer = new DirectByteBuffer(this.numVertices * 24);
        this.texCoordsBuffer = new DirectByteBuffer(this.numVertices * 8);
        this.indexBuffer = new DirectByteBuffer(this.numVertices * 4);
        DirectByteBuffer directByteBuffer = this.vertexBuffer;
        Intrinsics.checkNotNull(directByteBuffer);
        directByteBuffer.read(dataInputStream);
        DirectByteBuffer directByteBuffer2 = this.texCoordsBuffer;
        Intrinsics.checkNotNull(directByteBuffer2);
        directByteBuffer2.read(dataInputStream);
        DirectByteBuffer directByteBuffer3 = this.indexBuffer;
        Intrinsics.checkNotNull(directByteBuffer3);
        directByteBuffer3.read(dataInputStream);
        Debug.Log("SLPolyMorphData: Loaded morph '" + sLVisualParamID + "', vertices = " + this.numVertices);
    }

    public final void applyMorphData(SLMeshData sLMeshData, float f, GLTexture gLTexture) {
        Intrinsics.checkNotNullParameter(sLMeshData, "sLMeshData");
        ByteBuffer byteBuffer = null;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        if (this.isMasked && gLTexture != null) {
            i2 = gLTexture.getWidth();
            i = gLTexture.getHeight();
            byteBuffer = gLTexture.getExtraComponentsBuffer();
            if (byteBuffer != null) {
                i3 = byteBuffer.position();
            }
        }
        OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
        DirectByteBuffer vertexBuffer = sLMeshData.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer);
        ByteBuffer byteBufferAsByteBuffer = vertexBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
        DirectByteBuffer texCoordsBuffer = sLMeshData.getTexCoordsBuffer();
        Intrinsics.checkNotNull(texCoordsBuffer);
        ByteBuffer byteBufferAsByteBuffer2 = texCoordsBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer2, "asByteBuffer(...)");
        int i4 = this.numVertices;
        DirectByteBuffer directByteBuffer = this.indexBuffer;
        Intrinsics.checkNotNull(directByteBuffer);
        ByteBuffer byteBufferAsByteBuffer3 = directByteBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer3, "asByteBuffer(...)");
        DirectByteBuffer directByteBuffer2 = this.vertexBuffer;
        Intrinsics.checkNotNull(directByteBuffer2);
        ByteBuffer byteBufferAsByteBuffer4 = directByteBuffer2.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer4, "asByteBuffer(...)");
        DirectByteBuffer directByteBuffer3 = this.texCoordsBuffer;
        Intrinsics.checkNotNull(directByteBuffer3);
        ByteBuffer byteBufferAsByteBuffer5 = directByteBuffer3.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer5, "asByteBuffer(...)");
        companion.applyMeshMorph(f, byteBufferAsByteBuffer, byteBufferAsByteBuffer2, i4, byteBufferAsByteBuffer3, byteBufferAsByteBuffer4, byteBufferAsByteBuffer5, i2, i, i3, byteBuffer);
    }

    public final void applyMorphDataSlow(SLMeshData sLMeshData, float f, GLTexture gLTexture) {
        float f2;
        Intrinsics.checkNotNullParameter(sLMeshData, "sLMeshData");
        DirectByteBuffer directByteBuffer = this.vertexBuffer;
        Intrinsics.checkNotNull(directByteBuffer);
        FloatBuffer asFloatBuffer = directByteBuffer.asFloatBuffer();
        DirectByteBuffer directByteBuffer2 = this.texCoordsBuffer;
        Intrinsics.checkNotNull(directByteBuffer2);
        FloatBuffer asFloatBuffer2 = directByteBuffer2.asFloatBuffer();
        DirectByteBuffer directByteBuffer3 = this.indexBuffer;
        Intrinsics.checkNotNull(directByteBuffer3);
        IntBuffer asIntBuffer = directByteBuffer3.asIntBuffer();
        DirectByteBuffer vertexBuffer = sLMeshData.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer);
        FloatBuffer asFloatBuffer3 = vertexBuffer.asFloatBuffer();
        DirectByteBuffer texCoordsBuffer = sLMeshData.getTexCoordsBuffer();
        Intrinsics.checkNotNull(texCoordsBuffer);
        FloatBuffer asFloatBuffer4 = texCoordsBuffer.asFloatBuffer();
        boolean z = this.isMasked && gLTexture != null;
        int i = 0;
        int i2 = 0;
        ByteBuffer byteBuffer = null;
        int i3 = 0;
        if (z) {
            Intrinsics.checkNotNull(gLTexture);
            i = gLTexture.getWidth();
            i2 = gLTexture.getHeight();
            byteBuffer = gLTexture.getExtraComponentsBuffer();
            if (byteBuffer != null) {
                i3 = byteBuffer.position();
            } else {
                z = false;
            }
        }
        int i4 = 0;
        int i5 = this.numVertices;
        while (i4 < i5) {
            int i6 = asIntBuffer.get(i4);
            if (z) {
                Intrinsics.checkNotNull(byteBuffer);
                f2 = ((byteBuffer.get(((int) Math.floor(asFloatBuffer4.get((i6 * 2) + 0) * i)) + ((((int) Math.floor(asFloatBuffer4.get((i6 * 2) + 1) * i2)) * i) + i3)) & (-1)) / 255.0f) * f;
            } else {
                f2 = f;
            }
            int i7 = 0;
            while (i7 < 6) {
                asFloatBuffer3.put((i6 * 6) + i7, asFloatBuffer3.get((i6 * 6) + i7) + (asFloatBuffer.get((i4 * 6) + i7) * f2));
                i7++;
                asIntBuffer = asIntBuffer;
            }
            IntBuffer asIntBuffer2 = asIntBuffer;
            for (int i8 = 0; i8 < 2; i8++) {
                asFloatBuffer4.put((i6 * 2) + i8, asFloatBuffer4.get((i6 * 2) + i8) + (asFloatBuffer2.get((i4 * 2) + i8) * f2));
            }
            i4++;
            asFloatBuffer2 = asFloatBuffer2;
            asIntBuffer = asIntBuffer2;
        }
    }
}
