package com.lumiyaviewer.lumiya.slproto.types;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VertexArray.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004Jn\u0010\f\u001a\u00020\r2\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u000e\u001a\u00020\u00002\u0006\u0010\u000f\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u00002\u0006\u0010\u0011\u001a\u00020\u00032\u0006\u0010\u0012\u001a\u00020\u00002\u0006\u0010\u0013\u001a\u00020\u00032\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00152\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001bJ\u0006\u0010\u001d\u001a\u00020\u001eJ\u0006\u0010\u001f\u001a\u00020\u0003J\u0006\u0010 \u001a\u00020\u0006J\u0006\u0010!\u001a\u00020\bJ\u0006\u0010\"\u001a\u00020\u001eJ\u0006\u0010#\u001a\u00020\u0006R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/VertexArray;", "", "i", "", "(I)V", "normals", "Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;", "texCoords", "Lcom/lumiyaviewer/lumiya/slproto/types/Vector2Array;", "vertexAndNormalsData", "Lcom/lumiyaviewer/lumiya/slproto/types/VectorArray;", "vertices", "LerpPlanarVertex", "", "vertexArray", "i2", "vertexArray2", "i3", "vertexArray3", "i4", "f", "", "f2", "lLVector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "lLVector32", "lLVector2", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector2;", "lLVector22", "getData", "", "getLength", "getNormals", "getTexCoords", "getTexCoordsData", "getVertices", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class VertexArray {
    private Vector3Array normals;
    private Vector2Array texCoords;
    private VectorArray vertexAndNormalsData;
    private Vector3Array vertices;

    public VertexArray(int i) {
        this.vertexAndNormalsData = new VectorArray(6, i);
        this.vertices = new Vector3Array(this.vertexAndNormalsData, 0);
        this.normals = new Vector3Array(this.vertexAndNormalsData, 3);
        this.texCoords = new Vector2Array(i);
    }

    public final void LerpPlanarVertex(int i, VertexArray vertexArray, int i2, VertexArray vertexArray2, int i3, VertexArray vertexArray3, int i4, float f, float f2, LLVector3 lLVector3, LLVector3 lLVector32, LLVector2 lLVector2, LLVector2 lLVector22) {
        Intrinsics.checkNotNullParameter(vertexArray, "vertexArray");
        Intrinsics.checkNotNullParameter(vertexArray2, "vertexArray2");
        Intrinsics.checkNotNullParameter(vertexArray3, "vertexArray3");
        Intrinsics.checkNotNullParameter(lLVector3, "lLVector3");
        Intrinsics.checkNotNullParameter(lLVector32, "lLVector32");
        Intrinsics.checkNotNullParameter(lLVector2, "lLVector2");
        Intrinsics.checkNotNullParameter(lLVector22, "lLVector22");
        vertexArray2.vertices.getSub(i3, vertexArray.vertices, i2, lLVector3);
        lLVector3.mul(f);
        vertexArray3.vertices.getSub(i4, vertexArray.vertices, i2, lLVector32);
        lLVector32.mul(f2);
        lLVector32.add(lLVector3);
        vertexArray.vertices.addToVector(i2, lLVector32);
        this.vertices.set(i, lLVector32);
        this.normals.set(i, vertexArray.normals, i2);
        vertexArray2.texCoords.getSub(i3, vertexArray.texCoords, i2, lLVector2);
        lLVector2.mul(f);
        vertexArray3.texCoords.getSub(i4, vertexArray.texCoords, i2, lLVector22);
        lLVector22.mul(f2);
        lLVector22.add(lLVector2);
        vertexArray.texCoords.addToVector(i2, lLVector22);
        this.texCoords.set(i, lLVector22.getX(), lLVector22.getY());
    }

    public final float[] getData() {
        return this.vertexAndNormalsData.getData();
    }

    public final int getLength() {
        return this.vertexAndNormalsData.getLength();
    }

    public final Vector3Array getNormals() {
        return this.normals;
    }

    public final Vector2Array getTexCoords() {
        return this.texCoords;
    }

    public final float[] getTexCoordsData() {
        return this.texCoords.getData();
    }

    public final Vector3Array getVertices() {
        return this.vertices;
    }
}
