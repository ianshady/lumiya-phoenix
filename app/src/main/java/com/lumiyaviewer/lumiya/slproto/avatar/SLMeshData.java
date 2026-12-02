package com.lumiyaviewer.lumiya.slproto.avatar;

import androidx.constraintlayout.motion.widget.Key;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLMeshData.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0010\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0006\u0010.\u001a\u00020/R\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u001a\u0010\f\u001a\u00020\rX\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0012\u001a\u00020\rX\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u000f\"\u0004\b\u0014\u0010\u0011R\u001c\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001aR\u001c\u0010\u001b\u001a\u0004\u0018\u00010\u0004X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\u001d\"\u0004\b\u001e\u0010\u0005R\u001c\u0010\u001f\u001a\u0004\u0018\u00010 X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u001c\u0010%\u001a\u0004\u0018\u00010\u0016X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b&\u0010\u0018\"\u0004\b'\u0010\u001aR\u001c\u0010(\u001a\u0004\u0018\u00010\u0007X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b)\u0010\t\"\u0004\b*\u0010\u000bR\u001c\u0010+\u001a\u0004\u0018\u00010\u0007X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b,\u0010\t\"\u0004\b-\u0010\u000b¨\u00060"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLMeshData;", "", "()V", "polyMesh", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;)V", "indexBuffer", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "getIndexBuffer$app_debug", "()Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "setIndexBuffer$app_debug", "(Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;)V", "numFaces", "", "getNumFaces$app_debug", "()I", "setNumFaces$app_debug", "(I)V", "numVertices", "getNumVertices$app_debug", "setNumVertices$app_debug", "position", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "getPosition$app_debug", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "setPosition$app_debug", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "referenceData", "getReferenceData$app_debug", "()Lcom/lumiyaviewer/lumiya/slproto/avatar/SLPolyMesh;", "setReferenceData$app_debug", Key.ROTATION, "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "getRotation$app_debug", "()Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "setRotation$app_debug", "(Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;)V", "scale", "getScale$app_debug", "setScale$app_debug", "texCoordsBuffer", "getTexCoordsBuffer$app_debug", "setTexCoordsBuffer$app_debug", "vertexBuffer", "getVertexBuffer$app_debug", "setVertexBuffer$app_debug", "initFromReference", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLMeshData {
    private DirectByteBuffer indexBuffer;
    private int numFaces;
    private int numVertices;
    private LLVector3 position;
    private SLPolyMesh referenceData;
    private LLQuaternion rotation;
    private LLVector3 scale;
    private DirectByteBuffer texCoordsBuffer;
    private DirectByteBuffer vertexBuffer;

    /* JADX INFO: renamed from: getIndexBuffer$app_debug, reason: from getter */
    public final DirectByteBuffer getIndexBuffer() {
        return this.indexBuffer;
    }

    public final void setIndexBuffer$app_debug(DirectByteBuffer directByteBuffer) {
        this.indexBuffer = directByteBuffer;
    }

    /* JADX INFO: renamed from: getNumFaces$app_debug, reason: from getter */
    public final int getNumFaces() {
        return this.numFaces;
    }

    public final void setNumFaces$app_debug(int i) {
        this.numFaces = i;
    }

    /* JADX INFO: renamed from: getNumVertices$app_debug, reason: from getter */
    public final int getNumVertices() {
        return this.numVertices;
    }

    public final void setNumVertices$app_debug(int i) {
        this.numVertices = i;
    }

    /* JADX INFO: renamed from: getPosition$app_debug, reason: from getter */
    public final LLVector3 getPosition() {
        return this.position;
    }

    public final void setPosition$app_debug(LLVector3 lLVector3) {
        this.position = lLVector3;
    }

    /* JADX INFO: renamed from: getReferenceData$app_debug, reason: from getter */
    public final SLPolyMesh getReferenceData() {
        return this.referenceData;
    }

    public final void setReferenceData$app_debug(SLPolyMesh sLPolyMesh) {
        this.referenceData = sLPolyMesh;
    }

    /* JADX INFO: renamed from: getRotation$app_debug, reason: from getter */
    public final LLQuaternion getRotation() {
        return this.rotation;
    }

    public final void setRotation$app_debug(LLQuaternion lLQuaternion) {
        this.rotation = lLQuaternion;
    }

    /* JADX INFO: renamed from: getScale$app_debug, reason: from getter */
    public final LLVector3 getScale() {
        return this.scale;
    }

    public final void setScale$app_debug(LLVector3 lLVector3) {
        this.scale = lLVector3;
    }

    /* JADX INFO: renamed from: getTexCoordsBuffer$app_debug, reason: from getter */
    public final DirectByteBuffer getTexCoordsBuffer() {
        return this.texCoordsBuffer;
    }

    public final void setTexCoordsBuffer$app_debug(DirectByteBuffer directByteBuffer) {
        this.texCoordsBuffer = directByteBuffer;
    }

    /* JADX INFO: renamed from: getVertexBuffer$app_debug, reason: from getter */
    public final DirectByteBuffer getVertexBuffer() {
        return this.vertexBuffer;
    }

    public final void setVertexBuffer$app_debug(DirectByteBuffer directByteBuffer) {
        this.vertexBuffer = directByteBuffer;
    }

    public SLMeshData() {
    }

    public SLMeshData(SLPolyMesh polyMesh) {
        Intrinsics.checkNotNullParameter(polyMesh, "polyMesh");
        this.referenceData = polyMesh;
        LLVector3 position$app_debug = polyMesh.getPosition();
        Intrinsics.checkNotNull(position$app_debug);
        this.position = new LLVector3(position$app_debug);
        LLVector3 scale$app_debug = polyMesh.getScale();
        Intrinsics.checkNotNull(scale$app_debug);
        this.scale = new LLVector3(scale$app_debug);
        LLQuaternion rotation$app_debug = polyMesh.getRotation();
        Intrinsics.checkNotNull(rotation$app_debug);
        this.rotation = new LLQuaternion(rotation$app_debug);
        this.numVertices = polyMesh.getNumVertices();
        DirectByteBuffer vertexBuffer$app_debug = polyMesh.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug);
        this.vertexBuffer = new DirectByteBuffer(vertexBuffer$app_debug);
        DirectByteBuffer texCoordsBuffer$app_debug = polyMesh.getTexCoordsBuffer();
        Intrinsics.checkNotNull(texCoordsBuffer$app_debug);
        this.texCoordsBuffer = new DirectByteBuffer(texCoordsBuffer$app_debug);
        this.numFaces = polyMesh.getNumFaces();
        DirectByteBuffer indexBuffer$app_debug = polyMesh.getIndexBuffer();
        Intrinsics.checkNotNull(indexBuffer$app_debug);
        this.indexBuffer = new DirectByteBuffer(indexBuffer$app_debug);
    }

    public final void initFromReference() {
        SLPolyMesh reference = this.referenceData;
        Intrinsics.checkNotNull(reference);
        DirectByteBuffer directByteBuffer = this.vertexBuffer;
        Intrinsics.checkNotNull(directByteBuffer);
        DirectByteBuffer vertexBuffer$app_debug = reference.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug);
        DirectByteBuffer vertexBuffer$app_debug2 = reference.getVertexBuffer();
        Intrinsics.checkNotNull(vertexBuffer$app_debug2);
        directByteBuffer.copyFrom(0, vertexBuffer$app_debug, 0, vertexBuffer$app_debug2.asByteBuffer().capacity());
        DirectByteBuffer directByteBuffer2 = this.texCoordsBuffer;
        Intrinsics.checkNotNull(directByteBuffer2);
        DirectByteBuffer texCoordsBuffer$app_debug = reference.getTexCoordsBuffer();
        Intrinsics.checkNotNull(texCoordsBuffer$app_debug);
        DirectByteBuffer texCoordsBuffer$app_debug2 = reference.getTexCoordsBuffer();
        Intrinsics.checkNotNull(texCoordsBuffer$app_debug2);
        directByteBuffer2.copyFrom(0, texCoordsBuffer$app_debug, 0, texCoordsBuffer$app_debug2.asByteBuffer().capacity());
        DirectByteBuffer directByteBuffer3 = this.indexBuffer;
        Intrinsics.checkNotNull(directByteBuffer3);
        DirectByteBuffer indexBuffer$app_debug = reference.getIndexBuffer();
        Intrinsics.checkNotNull(indexBuffer$app_debug);
        DirectByteBuffer indexBuffer$app_debug2 = reference.getIndexBuffer();
        Intrinsics.checkNotNull(indexBuffer$app_debug2);
        directByteBuffer3.copyFrom(0, indexBuffer$app_debug, 0, indexBuffer$app_debug2.asByteBuffer().capacity());
    }
}
