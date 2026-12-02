package com.lumiyaviewer.lumiya.slproto.avatar;

import android.opengl.Matrix;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLPolyMesh.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001B\u0019\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0005J \u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u00012\u0006\u0010\u001f\u001a\u00020 2\b\u0010!\u001a\u0004\u0018\u00010\"J\u0016\u0010#\u001a\u00020\u001d2\u0006\u0010$\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 J\u0016\u0010&\u001a\u00020\u001d2\u0006\u0010$\u001a\u00020%2\u0006\u0010\u001f\u001a\u00020 J\u000e\u0010'\u001a\u00020\u00112\u0006\u0010(\u001a\u00020\u0010J\u0006\u0010)\u001a\u00020\u0011R\u001a\u0010\u0006\u001a\u00020\u0007X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u0014\u0010\f\u001a\u0004\u0018\u00010\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00110\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\u0012\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00140\u0013X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0015R\u001c\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0018\u0010\u0019\"\u0004\b\u001a\u0010\u001b¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLMeshData;", "dataInputStream", "Ljava/io/DataInputStream;", "dataInputStream2", "(Ljava/io/DataInputStream;Ljava/io/DataInputStream;)V", "hasWeights", "", "getHasWeights$app_debug", "()Z", "setHasWeights$app_debug", "(Z)V", "jointMap", "", "morphIndices", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLVisualParamID;", "", "morphs", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMorphData;", "[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMorphData;", "weightsBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "getWeightsBuffer$app_debug", "()Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "setWeightsBuffer$app_debug", "(Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;)V", "applyMorphData", "", "sLMeshData", "fArr", "", "gLTexture", "Lcom/lumiyaviewer/lumiya/render/GLTexture;", "applySkeleton", "sLAnimatedMeshData", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAnimatedMeshData;", "applySkeletonSlow", "getMorphIndex", "sLVisualParamID", "getNumMorphs", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLPolyMesh extends SLMeshData {
    private boolean hasWeights;
    public int[] jointMap;
    private final Map<SLVisualParamID, Integer> morphIndices;
    private SLPolyMorphData[] morphs;
    private DirectByteBuffer weightsBuffer;

    /* JADX INFO: renamed from: getHasWeights$app_debug, reason: from getter */
    public final boolean getHasWeights() {
        return this.hasWeights;
    }

    public final void setHasWeights$app_debug(boolean z) {
        this.hasWeights = z;
    }

    /* JADX INFO: renamed from: getWeightsBuffer$app_debug, reason: from getter */
    public final DirectByteBuffer getWeightsBuffer() {
        return this.weightsBuffer;
    }

    public final void setWeightsBuffer$app_debug(DirectByteBuffer directByteBuffer) {
        this.weightsBuffer = directByteBuffer;
    }

    public SLPolyMesh(DataInputStream dataInputStream, DataInputStream dataInputStream2) throws IOException {
        Intrinsics.checkNotNullParameter(dataInputStream, "dataInputStream");
        this.morphIndices = new EnumMap(SLVisualParamID.class);
        this.morphs = new SLPolyMorphData[0];
        setPosition$app_debug(new LLVector3(dataInputStream.readFloat(), dataInputStream.readFloat(), dataInputStream.readFloat()));
        setScale$app_debug(new LLVector3(dataInputStream.readFloat(), dataInputStream.readFloat(), dataInputStream.readFloat()));
        setRotation$app_debug(new LLQuaternion(dataInputStream.readFloat(), dataInputStream.readFloat(), dataInputStream.readFloat(), dataInputStream.readFloat()));
        this.hasWeights = dataInputStream.readByte() != 0;
        setNumVertices$app_debug(dataInputStream.readInt());
        setVertexBuffer$app_debug(new DirectByteBuffer(getNumVertices() * 24));
        setTexCoordsBuffer$app_debug(new DirectByteBuffer(getNumVertices() * 8));
        DirectByteBuffer vertexBuffer$app_debug = getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug);
        vertexBuffer$app_debug.read(dataInputStream);
        DirectByteBuffer texCoordsBuffer$app_debug = getTexCoordsBuffer();
        Intrinsics.checkNotNull(texCoordsBuffer$app_debug);
        texCoordsBuffer$app_debug.read(dataInputStream);
        if (this.hasWeights) {
            this.weightsBuffer = new DirectByteBuffer(getNumVertices() * 4);
            DirectByteBuffer directByteBuffer = this.weightsBuffer;
            Intrinsics.checkNotNull(directByteBuffer);
            directByteBuffer.read(dataInputStream);
        }
        setNumFaces$app_debug(dataInputStream.readInt());
        setIndexBuffer$app_debug(new DirectByteBuffer(getNumFaces() * 2 * 3));
        DirectByteBuffer indexBuffer$app_debug = getIndexBuffer();
        Intrinsics.checkNotNull(indexBuffer$app_debug);
        indexBuffer$app_debug.read(dataInputStream);
        int readInt = dataInputStream.readInt();
        this.morphs = new SLPolyMorphData[readInt];
        int i = 0;
        int i2 = 0;
        DataInputStream dataInputStream3 = dataInputStream;
        while (i < readInt) {
            if (i2 >= 50 && dataInputStream2 != null) {
                i2 = 0;
                dataInputStream3 = dataInputStream2;
            }
            SLVisualParamID sLVisualParamID = SLVisualParamID.INSTANCE.valuesCustom()[dataInputStream3.readInt()];
            this.morphs[i] = new SLPolyMorphData(sLVisualParamID, this, dataInputStream3);
            this.morphIndices.put(sLVisualParamID, Integer.valueOf(i));
            i++;
            i2++;
        }
        int readInt2 = dataInputStream3.readInt();
        int[] jointMapLocal = new int[readInt2];
        this.jointMap = jointMapLocal;
        for (int i3 = 0; i3 < readInt2; i3++) {
            jointMapLocal[i3] = dataInputStream3.readInt();
        }
        Debug.Log("SLPolyMesh: Loaded, numVerts = " + getNumVertices() + ", faces = " + getNumFaces() + ", morphs = " + this.morphs.length);
    }

    public final void applyMorphData(SLMeshData sLMeshData, float[] fArr, GLTexture gLTexture) {
        Intrinsics.checkNotNullParameter(sLMeshData, "sLMeshData");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        int length = fArr.length;
        for (int i = 0; i < length; i++) {
            SLPolyMorphData sLPolyMorphData = this.morphs[i];
            Intrinsics.checkNotNull(sLPolyMorphData);
            sLPolyMorphData.applyMorphData(sLMeshData, fArr[i], gLTexture);
        }
    }

    public final void applySkeleton(SLAnimatedMeshData sLAnimatedMeshData, float[] fArr) {
        DirectByteBuffer animatedVertexData;
        Intrinsics.checkNotNullParameter(sLAnimatedMeshData, "sLAnimatedMeshData");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        int[] jointMapLocal = this.jointMap;
        if (!this.hasWeights || jointMapLocal == null || (animatedVertexData = sLAnimatedMeshData.getAnimatedVertexData()) == null) {
            return;
        }
        OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
        int numVertices$app_debug = getNumVertices();
        DirectByteBuffer vertexBuffer$app_debug = sLAnimatedMeshData.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug);
        ByteBuffer byteBufferAsByteBuffer = vertexBuffer$app_debug.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
        ByteBuffer byteBufferAsByteBuffer2 = animatedVertexData.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer2, "asByteBuffer(...)");
        DirectByteBuffer directByteBuffer = this.weightsBuffer;
        Intrinsics.checkNotNull(directByteBuffer);
        ByteBuffer byteBufferAsByteBuffer3 = directByteBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer3, "asByteBuffer(...)");
        companion.applyMorphingTransform(numVertices$app_debug, byteBufferAsByteBuffer, byteBufferAsByteBuffer2, byteBufferAsByteBuffer3, jointMapLocal, fArr);
    }

    public final void applySkeletonSlow(SLAnimatedMeshData sLAnimatedMeshData, float[] fArr) {
        DirectByteBuffer animatedVertexData;
        float f;
        double d;
        Intrinsics.checkNotNullParameter(sLAnimatedMeshData, "sLAnimatedMeshData");
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        int[] jointMapLocal = this.jointMap;
        if (!this.hasWeights || jointMapLocal == null || (animatedVertexData = sLAnimatedMeshData.getAnimatedVertexData()) == null) {
            return;
        }
        DirectByteBuffer directByteBuffer = this.weightsBuffer;
        Intrinsics.checkNotNull(directByteBuffer);
        FloatBuffer asFloatBuffer = directByteBuffer.asFloatBuffer();
        DirectByteBuffer vertexBuffer$app_debug = sLAnimatedMeshData.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug);
        FloatBuffer asFloatBuffer2 = vertexBuffer$app_debug.asFloatBuffer();
        FloatBuffer asFloatBuffer3 = animatedVertexData.asFloatBuffer();
        float[] fArr2 = new float[16];
        float[] fArr3 = new float[16];
        double d2 = -1.0d;
        int i = 0;
        while (i < getNumVertices()) {
            float f2 = asFloatBuffer.get(i);
            if (((double) f2) == d2) {
                f = 2.24E-44f;
                d = d2;
            } else {
                float floor = (float) Math.floor(f2);
                float f3 = f2 - floor;
                int i2 = ((int) floor) - 1;
                int i3 = 0;
                if (i2 >= 0 && i2 < jointMapLocal.length) {
                    i3 = jointMapLocal[i2];
                }
                int i4 = (i2 + 1 < 0 || i2 + 1 >= jointMapLocal.length) ? i3 : jointMapLocal[i2 + 1];
                double d3 = f2;
                int i5 = i3 * 16;
                int i6 = i4 * 16;
                if (i5 == i6) {
                    f = 2.24E-44f;
                    System.arraycopy(fArr, i5, fArr3, 0, 16);
                } else {
                    f = 2.24E-44f;
                    for (int i7 = 0; i7 < 16; i7++) {
                        fArr3[i7] = (fArr[i5 + i7] * (1.0f - f3)) + (fArr[i6 + i7] * f3);
                    }
                }
                d = d3;
            }
            fArr2[0] = asFloatBuffer2.get((i * 6) + 0);
            fArr2[1] = asFloatBuffer2.get((i * 6) + 1);
            fArr2[2] = asFloatBuffer2.get((i * 6) + 2);
            fArr2[3] = 1.0f;
            int i8 = i;
            Matrix.multiplyMV(fArr2, 4, fArr3, 0, fArr2, 0);
            asFloatBuffer3.put((i8 * 6) + 0, fArr2[4]);
            asFloatBuffer3.put((i8 * 6) + 1, fArr2[5]);
            asFloatBuffer3.put((i8 * 6) + 2, fArr2[6]);
            i = i8 + 1;
            d2 = d;
            fArr3 = fArr3;
            jointMapLocal = jointMapLocal;
        }
    }

    public final int getMorphIndex(SLVisualParamID sLVisualParamID) {
        Intrinsics.checkNotNullParameter(sLVisualParamID, "sLVisualParamID");
        Integer num = this.morphIndices.get(sLVisualParamID);
        if (num == null) {
            return -1;
        }
        return num.intValue();
    }

    public final int getNumMorphs() {
        return this.morphs.length;
    }
}
