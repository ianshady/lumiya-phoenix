package com.firestorm.build;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BuildToolController.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0010\u000e\n\u0002\b\u0014\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u0000 ,2\u00020\u0001:\u0001,B\u0005¢\u0006\u0002\u0010\u0002J&\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tJ\b\u0010\f\u001a\u0004\u0018\u00010\u0004J&\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00072\u0006\u0010\u0010\u001a\u00020\t2\u0006\u0010\u0011\u001a\u00020\t2\u0006\u0010\u0012\u001a\u00020\tJ\u0016\u0010\u0013\u001a\u00020\u000e2\u0006\u0010\u0014\u001a\u00020\u00072\u0006\u0010\u0015\u001a\u00020\u0016JN\u0010\u0017\u001a\u00020\u000e2\u0006\u0010\u0018\u001a\u00020\t2\u0006\u0010\u0019\u001a\u00020\t2\u0006\u0010\u001a\u001a\u00020\t2\u0006\u0010\u001b\u001a\u00020\t2\u0006\u0010\u001c\u001a\u00020\t2\u0006\u0010\u001d\u001a\u00020\t2\u0006\u0010\u001e\u001a\u00020\t2\u0006\u0010\u001f\u001a\u00020\t2\u0006\u0010 \u001a\u00020\tJV\u0010!\u001a\u00020\u000e2\u0006\u0010\u0014\u001a\u00020\u00072\u0006\u0010\"\u001a\u00020\u00162\u0006\u0010#\u001a\u00020\u00162\u0006\u0010$\u001a\u00020\t2\u0006\u0010%\u001a\u00020\t2\u0006\u0010&\u001a\u00020\t2\u0006\u0010'\u001a\u00020\t2\u0006\u0010(\u001a\u00020\t2\u0006\u0010)\u001a\u00020\t2\u0006\u0010*\u001a\u00020+R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/firestorm/build/BuildToolController;", "", "()V", "currentPrim", "Lcom/firestorm/build/BuildPrimitiveState;", "createPrim", "shapeType", "", "x", "", "y", "z", "getCurrentPrim", "onGizmoTransform", "", "mode", "dx", "dy", "dz", "pickTextureFromInventory", "faceIndex", "inventoryItemId", "", "updateShapeParameters", "cutStart", "cutEnd", "twistStart", "twistEnd", "hollow", "taperX", "taperY", "shearX", "shearY", "updateTextureParameters", "textureId", "colorHex", "scaleU", "scaleV", "offsetU", "offsetV", "rotationDeg", "glow", "fullbright", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BuildToolController {
    public static final int GIZMO_MODE_MOVE = 0;
    public static final int GIZMO_MODE_ROTATE = 1;
    public static final int GIZMO_MODE_SCALE = 2;
    private BuildPrimitiveState currentPrim;

    public final BuildPrimitiveState getCurrentPrim() {
        return this.currentPrim;
    }

    public final BuildPrimitiveState createPrim(int shapeType, float x, float y, float z) {
        BuildPrimitiveState prim = new BuildPrimitiveState(shapeType, x, y, z);
        this.currentPrim = prim;
        return prim;
    }

    public final void onGizmoTransform(int mode, float dx, float dy, float dz) {
        BuildPrimitiveState prim = this.currentPrim;
        if (prim != null && mode == 0) {
            prim.x += dx;
            prim.y += dy;
            prim.z += dz;
        }
    }

    public final void updateTextureParameters(int faceIndex, String textureId, String colorHex, float scaleU, float scaleV, float offsetU, float offsetV, float rotationDeg, float glow, boolean fullbright) {
        Intrinsics.checkNotNullParameter(textureId, "textureId");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        BuildPrimitiveState prim = this.currentPrim;
        if (prim == null) {
            return;
        }
        prim.setFaceTexture(faceIndex, new BuildPrimitiveState.FaceTextureState(textureId, colorHex, scaleU, scaleV, offsetU, offsetV, rotationDeg, glow, fullbright));
    }

    public final void pickTextureFromInventory(int faceIndex, String inventoryItemId) {
        Intrinsics.checkNotNullParameter(inventoryItemId, "inventoryItemId");
        BuildPrimitiveState prim = this.currentPrim;
        if (prim == null) {
            return;
        }
        BuildPrimitiveState.FaceTextureState existing = prim.getFaceTexture(faceIndex);
        if (existing != null) {
            existing.textureId = inventoryItemId;
        } else {
            prim.setFaceTexture(faceIndex, new BuildPrimitiveState.FaceTextureState(inventoryItemId, "#FFFFFFFF", 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, false));
        }
    }

    public final void updateShapeParameters(float cutStart, float cutEnd, float twistStart, float twistEnd, float hollow, float taperX, float taperY, float shearX, float shearY) {
        BuildPrimitiveState prim = this.currentPrim;
        if (prim == null) {
            return;
        }
        prim.cutStart = cutStart;
        prim.cutEnd = cutEnd;
        prim.twistStart = twistStart;
        prim.twistEnd = twistEnd;
        prim.hollow = hollow;
        prim.taperX = taperX;
        prim.taperY = taperY;
        prim.shearX = shearX;
        prim.shearY = shearY;
    }
}
