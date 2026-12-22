package com.lumiyaviewer.lumiya.slproto.mesh;

import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.types.LLVector2;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import kotlin.Metadata;
import kotlin.UShort;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MeshFace.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0014\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0010\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001d\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\bH\u0000¢\u0006\u0002\b\u0012J\u001d\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\bH\u0000¢\u0006\u0002\b\u0012J(\u0010\u0014\u001a\u00020\u000e2\b\u0010\u0013\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0011\u001a\u00020\b2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0016J\b\u0010\u0018\u001a\u0004\u0018\u00010\u0006J\u0006\u0010\u0019\u001a\u00020\bJ\u0006\u0010\u001a\u001a\u00020\bJ\b\u0010\u001b\u001a\u0004\u0018\u00010\u0006J\b\u0010\u001c\u001a\u0004\u0018\u00010\u0006R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshFace;", "", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "(Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;)V", "indexBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "numIndices", "", "numVertices", "texCoordsBuffer", "vertexBuffer", "weightBuffer", "PrepareInfluenceBuffer", "", "meshWeightsBuffer", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshWeightsBuffer;", "i", "PrepareInfluenceBuffer$app_debug", "directByteBuffer", "UpdateRigged", "fArr", "", "fArr2", "getIndices", "getNumIndices", "getNumVertices", "getTexCoords", "getVertices", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MeshFace {
    /* BUILD 9.103: normal provenance for the Dev scan:
     * 0 = asset Normal block, 1 = synthesized
     * area-weighted (9.99, no/truncated Normal block),
     * 2 = no geometry. Behaviour-neutral recording. */
    public int normalSource = 2;
    private final DirectByteBuffer indexBuffer;
    private final int numIndices;
    private final int numVertices;
    private final DirectByteBuffer texCoordsBuffer;
    private final DirectByteBuffer vertexBuffer;
    private final DirectByteBuffer weightBuffer;

    public MeshFace(LLSDNode lLSDNode) throws LLSDException {
        Intrinsics.checkNotNullParameter(lLSDNode, "lLSDNode");
        if (!lLSDNode.keyExists("NoGeometry") && lLSDNode.keyExists("Position")) {
            String str = "TriangleList";
            if (lLSDNode.keyExists("TriangleList")) {
                byte[] asBinary = lLSDNode.byKey("Position").asBinary();
                byte[] asBinary2 = lLSDNode.keyExists("Normal") ? lLSDNode.byKey("Normal").asBinary() : null;
                byte[] asBinary3 = lLSDNode.keyExists("TexCoord0") ? lLSDNode.byKey("TexCoord0").asBinary() : null;
                this.numVertices = asBinary.length / 6;
                /* BUILD 9.96: length validation -- truncated
                 * Normal/TexCoord blocks underflowed the
                 * short buffers below. Drop the block
                 * instead of failing the whole face. */
                if (asBinary2 != null
                        && asBinary2.length < this.numVertices * 6) {
                    asBinary2 = null;
                }
                this.normalSource = asBinary2 != null ? 0 : 1;
                if (asBinary3 != null
                        && asBinary3.length < this.numVertices * 4) {
                    asBinary3 = null;
                }
                DirectByteBuffer vertexBufferLocal = new DirectByteBuffer(this.numVertices * 6 * 4);
                this.vertexBuffer = vertexBufferLocal;
                LLVector3 lLVector3 = new LLVector3(-0.5f, -0.5f, -0.5f);
                LLVector3 lLVector32 = new LLVector3(0.5f, 0.5f, 0.5f);
                if (lLSDNode.keyExists("PositionDomain")) {
                    if (lLSDNode.byKey("PositionDomain").keyExists("Min")) {
                        LLSDNode byKey = lLSDNode.byKey("PositionDomain").byKey("Min");
                        lLVector3.set((float) byKey.byIndex(0).asDouble(), (float) byKey.byIndex(1).asDouble(), (float) byKey.byIndex(2).asDouble());
                    }
                    if (lLSDNode.byKey("PositionDomain").keyExists("Max")) {
                        LLSDNode byKey2 = lLSDNode.byKey("PositionDomain").byKey("Max");
                        lLVector32.set((float) byKey2.byIndex(0).asDouble(), (float) byKey2.byIndex(1).asDouble(), (float) byKey2.byIndex(2).asDouble());
                    }
                } else {
                    str = "TriangleList";
                }
                LLVector2 lLVector2 = null;
                LLVector2 lLVector22 = null;
                if (asBinary3 != null) {
                    /* BUILD 9.99 wedge: default TexCoord0
                     * domain is 0..1 (as PositionDomain
                     * defaults -0.5..0.5 above). Defaulting
                     * max to 0 collapsed every UV of a
                     * domain-less face to a single texel. */
                    lLVector2 = new LLVector2(0.0f, 0.0f);
                    lLVector22 = new LLVector2(1.0f, 1.0f);
                    if (lLSDNode.keyExists("TexCoord0Domain")) {
                        if (lLSDNode.byKey("TexCoord0Domain").keyExists("Min")) {
                            LLSDNode byKey3 = lLSDNode.byKey("TexCoord0Domain").byKey("Min");
                            lLVector2.set((float) byKey3.byIndex(0).asDouble(), (float) byKey3.byIndex(1).asDouble());
                        }
                        if (lLSDNode.byKey("TexCoord0Domain").keyExists("Max")) {
                            LLSDNode byKey4 = lLSDNode.byKey("TexCoord0Domain").byKey("Max");
                            lLVector22.set((float) byKey4.byIndex(0).asDouble(), (float) byKey4.byIndex(1).asDouble());
                        }
                    } else {
                        asBinary2 = asBinary2;
                        lLVector3 = lLVector3;
                        lLVector32 = lLVector32;
                    }
                } else {
                    asBinary2 = asBinary2;
                    lLVector3 = lLVector3;
                    lLVector32 = lLVector32;
                }
                ShortBuffer asShortBuffer = ByteBuffer.wrap(asBinary).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
                ShortBuffer asShortBuffer2 = asBinary2 != null ? ByteBuffer.wrap(asBinary2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer() : null;
                ShortBuffer asShortBuffer3 = asBinary3 != null ? ByteBuffer.wrap(asBinary3).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer() : null;
                vertexBufferLocal.position(0);
                int i = 0;
                int i2 = this.numVertices;
                while (i < i2) {
                    float f = (((asShortBuffer.get() & 0xFFFF) * (lLVector32.getX() - lLVector3.getX())) / 65535.0f) + lLVector3.getX();
                    float f2 = (((asShortBuffer.get() & 0xFFFF) * (lLVector32.getY() - lLVector3.getY())) / 65535.0f) + lLVector3.getY();
                    byte[] asBinary4 = asBinary;
                    float f3 = (((asShortBuffer.get() & 0xFFFF) * (lLVector32.getZ() - lLVector3.getZ())) / 65535.0f) + lLVector3.getZ();
                    vertexBufferLocal.putFloat(f);
                    vertexBufferLocal.putFloat(f2);
                    vertexBufferLocal.putFloat(f3);
                    if (asShortBuffer2 != null) {
                        vertexBufferLocal.putFloat((((asShortBuffer2.get() & 0xFFFF) * 2.0f) / 65535.0f) - 1.0f);
                        vertexBufferLocal.putFloat((((asShortBuffer2.get() & 0xFFFF) * 2.0f) / 65535.0f) - 1.0f);
                        vertexBufferLocal.putFloat((((asShortBuffer2.get() & 0xFFFF) * 2.0f) / 65535.0f) - 1.0f);
                    } else {
                        vertexBufferLocal.putFloat(0.0f);
                        vertexBufferLocal.putFloat(0.0f);
                        vertexBufferLocal.putFloat(0.0f);
                    }
                    i++;
                    asBinary = asBinary4;
                }
                if (asShortBuffer3 != null) {
                    DirectByteBuffer texCoordsBufferLocal = new DirectByteBuffer(this.numVertices * 2 * 4);
                    this.texCoordsBuffer = texCoordsBufferLocal;
                    texCoordsBufferLocal.position(0);
                    Intrinsics.checkNotNull(lLVector2);
                    LLVector2 min2 = lLVector2;
                    Intrinsics.checkNotNull(lLVector22);
                    LLVector2 max2 = lLVector22;
                    int i3 = 0;
                    int i4 = this.numVertices;
                    while (i3 < i4) {
                        LLVector2 lLVector4 = lLVector2;
                        float f4 = (((asShortBuffer3.get() & 0xFFFF) * (max2.getX() - min2.getX())) / 65535.0f) + min2.getX();
                        LLVector2 lLVector23 = lLVector22;
                        float f5 = (((asShortBuffer3.get() & 0xFFFF) * (max2.getY() - min2.getY())) / 65535.0f) + min2.getY();
                        texCoordsBufferLocal.putFloat(f4);
                        texCoordsBufferLocal.putFloat(f5);
                        i3++;
                        lLVector2 = lLVector4;
                        lLVector22 = lLVector23;
                    }
                } else {
                    this.texCoordsBuffer = null;
                }
                byte[] asBinary5 = lLSDNode.byKey(str).asBinary();
                this.numIndices = asBinary5.length / 2;
                DirectByteBuffer indexBufferLocal = new DirectByteBuffer(this.numIndices * 2);
                this.indexBuffer = indexBufferLocal;
                indexBufferLocal.loadFromByteArray(0, asBinary5, 0, this.numIndices * 2);
                if (asShortBuffer2 == null) {
                    /* BUILD 9.99 wedge: no Normal block (or a
                     * truncated one dropped above) left zero
                     * normals; normalize(0) is undefined in
                     * both shader stages and paints whole
                     * triangles black/garbage. Accumulate
                     * area-weighted triangle normals from the
                     * dequantized positions instead. Index
                     * range is validated later by
                     * DrawableGeometry; skip out-of-range
                     * triangles here rather than failing. */
                    float[] acc = new float[this.numVertices * 3];
                    for (int t = 0; t + 2 < this.numIndices; t += 3) {
                        int a = indexBufferLocal.getShort(t) & 0xFFFF;
                        int b = indexBufferLocal.getShort(t + 1) & 0xFFFF;
                        int c = indexBufferLocal.getShort(t + 2) & 0xFFFF;
                        if (a >= this.numVertices
                                || b >= this.numVertices
                                || c >= this.numVertices) {
                            continue;
                        }
                        float ax = vertexBufferLocal.getFloat(a * 6);
                        float ay = vertexBufferLocal.getFloat(a * 6 + 1);
                        float az = vertexBufferLocal.getFloat(a * 6 + 2);
                        float e1x = vertexBufferLocal.getFloat(b * 6) - ax;
                        float e1y = vertexBufferLocal.getFloat(b * 6 + 1) - ay;
                        float e1z = vertexBufferLocal.getFloat(b * 6 + 2) - az;
                        float e2x = vertexBufferLocal.getFloat(c * 6) - ax;
                        float e2y = vertexBufferLocal.getFloat(c * 6 + 1) - ay;
                        float e2z = vertexBufferLocal.getFloat(c * 6 + 2) - az;
                        float cx = e1y * e2z - e1z * e2y;
                        float cy = e1z * e2x - e1x * e2z;
                        float cz = e1x * e2y - e1y * e2x;
                        acc[a * 3] += cx; acc[a * 3 + 1] += cy; acc[a * 3 + 2] += cz;
                        acc[b * 3] += cx; acc[b * 3 + 1] += cy; acc[b * 3 + 2] += cz;
                        acc[c * 3] += cx; acc[c * 3 + 1] += cy; acc[c * 3 + 2] += cz;
                    }
                    for (int vi = 0; vi < this.numVertices; vi++) {
                        float nx = acc[vi * 3];
                        float ny = acc[vi * 3 + 1];
                        float nz = acc[vi * 3 + 2];
                        float len = (float) Math.sqrt(
                            nx * nx + ny * ny + nz * nz);
                        if (len > 1e-12f) {
                            nx /= len; ny /= len; nz /= len;
                        } else {
                            nx = 0.0f; ny = 0.0f; nz = 1.0f;
                        }
                        vertexBufferLocal.putFloat(vi * 6 + 3, nx);
                        vertexBufferLocal.putFloat(vi * 6 + 4, ny);
                        vertexBufferLocal.putFloat(vi * 6 + 5, nz);
                    }
                }
                if (!lLSDNode.keyExists("Weights")) {
                    this.weightBuffer = null;
                    return;
                }
                byte[] asBinary6 = lLSDNode.byKey("Weights").asBinary();
                if (asBinary6.length < this.numVertices) {
                    /* BUILD 9.96: truncated weights -- the
                     * native influence parse walks one entry
                     * per vertex; render unrigged instead. */
                    this.weightBuffer = null;
                    return;
                }
                DirectByteBuffer weightBufferLocal = new DirectByteBuffer(asBinary6.length);
                this.weightBuffer = weightBufferLocal;
                weightBufferLocal.loadFromByteArray(0, asBinary6, 0, asBinary6.length);
                return;
            }
        }
        this.vertexBuffer = null;
        this.indexBuffer = null;
        this.weightBuffer = null;
        this.texCoordsBuffer = null;
        this.numIndices = 0;
        this.numVertices = 0;
    }

    public final void PrepareInfluenceBuffer$app_debug(MeshWeightsBuffer meshWeightsBuffer, int i) {
        Intrinsics.checkNotNullParameter(meshWeightsBuffer, "meshWeightsBuffer");
        /* BUILD 9.33: empty/NoGeometry face (see
         * DrawableGeometry) has no weights and contributes
         * no vertices to the influence buffers; no-op
         * before touching the native library, mirroring
         * UpdateRigged below. */
        if (this.weightBuffer == null || this.numVertices == 0
                || this.numIndices == 0) {
            return;
        }
        OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
        DirectByteBuffer directByteBuffer = this.weightBuffer;
        ByteBuffer byteBufferAsByteBuffer = directByteBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
        int i2 = this.numVertices;
        ByteBuffer byteBufferAsByteBuffer2 = meshWeightsBuffer.jointIndexBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer2, "asByteBuffer(...)");
        ByteBuffer byteBufferAsByteBuffer3 = meshWeightsBuffer.weightsBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer3, "asByteBuffer(...)");
        companion.meshPrepareSeparateInfluenceBuffer(byteBufferAsByteBuffer, i2, byteBufferAsByteBuffer2, byteBufferAsByteBuffer3, i);
    }

    public final void PrepareInfluenceBuffer$app_debug(DirectByteBuffer directByteBuffer, int i) {
        Intrinsics.checkNotNullParameter(directByteBuffer, "directByteBuffer");
        if (this.weightBuffer != null && this.numVertices > 0
                && this.numIndices > 0) {
            OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
            ByteBuffer byteBufferAsByteBuffer = this.weightBuffer.asByteBuffer();
            Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
            int i2 = this.numVertices;
            ByteBuffer byteBufferAsByteBuffer2 = directByteBuffer.asByteBuffer();
            Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer2, "asByteBuffer(...)");
            companion.meshPrepareInfluenceBuffer(byteBufferAsByteBuffer, i2, byteBufferAsByteBuffer2, i);
        }
    }


    public final void UpdateRigged(DirectByteBuffer directByteBuffer, int i, float[] fArr, float[] fArr2) {
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        Intrinsics.checkNotNullParameter(fArr2, "fArr2");
        /* BUILD 9.33: an empty face contributes no vertices
         * to the combined buffer (DrawableGeometry records
         * it 0/0 at the next face's start), so morphing it
         * would write over its neighbour. */
        if (this.weightBuffer == null || this.vertexBuffer == null || directByteBuffer == null
                || this.numVertices == 0 || this.numIndices == 0) {
            return;
        }
        OpenJPEG.Companion companion = OpenJPEG.INSTANCE;
        ByteBuffer byteBufferAsByteBuffer = directByteBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer, "asByteBuffer(...)");
        ByteBuffer byteBufferAsByteBuffer2 = this.vertexBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer2, "asByteBuffer(...)");
        ByteBuffer byteBufferAsByteBuffer3 = this.weightBuffer.asByteBuffer();
        Intrinsics.checkNotNullExpressionValue(byteBufferAsByteBuffer3, "asByteBuffer(...)");
        companion.applyRiggedMeshMorph(byteBufferAsByteBuffer, i, fArr, fArr2, byteBufferAsByteBuffer2, byteBufferAsByteBuffer3, this.numVertices);
    }

    /* JADX INFO: renamed from: getIndices, reason: from getter */
    public final DirectByteBuffer getIndexBuffer() {
        return this.indexBuffer;
    }

    public final int getNumIndices() {
        return this.numIndices;
    }

    public final int getNumVertices() {
        return this.numVertices;
    }

    /* JADX INFO: renamed from: getTexCoords, reason: from getter */
    public final DirectByteBuffer getTexCoordsBuffer() {
        return this.texCoordsBuffer;
    }

    /* JADX INFO: renamed from: getVertices, reason: from getter */
    public final DirectByteBuffer getVertexBuffer() {
        return this.vertexBuffer;
    }
}
