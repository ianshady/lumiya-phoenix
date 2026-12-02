package com.lumiyaviewer.lumiya.render.picking;

import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: CollisionBox.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\n\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J@\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\f2\u0006\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\f2\u0006\u0010\u0011\u001a\u00020\nH\u0002J(\u0010\u0012\u001a\u00020\u00052\u0006\u0010\u0013\u001a\u00020\f2\u0006\u0010\u0014\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\f2\u0006\u0010\u0011\u001a\u00020\nH\u0002R\u0018\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00048\u0006X\u0087\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/CollisionBox;", "", "()V", "vertices", "", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "[Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "addCollisionFace", "", "face", "", "lowX", "", "lowY", "highX", "highY", "plane", "axis", "collisionVertex", "x", "y", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CollisionBox {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final CollisionBox instance = new CollisionBox();
    public final LLVector3[] vertices;

    @JvmStatic
    public static final CollisionBox getInstance() {
        return INSTANCE.getInstance();
    }

    private CollisionBox() {
        LLVector3[] lLVector3Arr = new LLVector3[36];
        for (int i = 0; i < 36; i++) {
            lLVector3Arr[i] = new LLVector3();
        }
        this.vertices = lLVector3Arr;
        addCollisionFace(0, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0);
        addCollisionFace(1, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0);
        addCollisionFace(2, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 1);
        addCollisionFace(3, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 1);
        addCollisionFace(4, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 2);
        addCollisionFace(5, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 2);
    }

    private final void addCollisionFace(int face, float lowX, float lowY, float highX, float highY, float plane, int axis) {
        int start = face * 6;
        LLVector3[] corners = {collisionVertex(lowX, lowY, plane, axis), collisionVertex(highX, lowY, plane, axis), collisionVertex(highX, highY, plane, axis), collisionVertex(lowX, highY, plane, axis)};
        this.vertices[start] = corners[0];
        this.vertices[start + 1] = corners[1];
        this.vertices[start + 2] = corners[3];
        this.vertices[start + 3] = corners[1];
        this.vertices[start + 4] = corners[2];
        this.vertices[start + 5] = corners[3];
    }

    private final LLVector3 collisionVertex(float x, float y, float plane, int axis) {
        switch (axis) {
            case 0:
                return new LLVector3(plane, x, y);
            case 1:
                return new LLVector3(x, plane, y);
            case 2:
                return new LLVector3(x, y, plane);
            default:
                throw new IllegalStateException(("Unsupported collision-box axis: " + axis).toString());
        }
    }

    /* JADX INFO: compiled from: CollisionBox.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/picking/CollisionBox$Companion;", "", "()V", "instance", "Lcom/lumiyaviewer/lumiya/render/picking/CollisionBox;", "getInstance", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final CollisionBox getInstance() {
            return CollisionBox.instance;
        }
    }
}
