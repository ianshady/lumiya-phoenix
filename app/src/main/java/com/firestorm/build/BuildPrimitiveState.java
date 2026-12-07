package com.firestorm.build;

import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BuildPrimitiveState.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010$\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001:\u0001\u001cB%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005¢\u0006\u0002\u0010\bJ\u0010\u0010\u0015\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0016\u001a\u00020\u0003J\u0012\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\r0\u0018J\u0016\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0016\u001a\u00020\u00032\u0006\u0010\u001b\u001a\u00020\rR\u0012\u0010\t\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0010\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0012\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0014\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/firestorm/build/BuildPrimitiveState;", "", "shapeType", "", "x", "", "y", "z", "(IFFF)V", "cutEnd", "cutStart", "faceTextures", "", "Lcom/firestorm/build/BuildPrimitiveState$FaceTextureState;", "hollow", "shearX", "shearY", "taperX", "taperY", "twistEnd", "twistStart", "getFaceTexture", "faceIndex", "getFaceTextures", "", "setFaceTexture", "", "state", "FaceTextureState", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BuildPrimitiveState {
    public float cutStart;
    public float hollow;
    public final int shapeType;
    public float shearX;
    public float shearY;
    public float taperX;
    public float taperY;
    public float twistEnd;
    public float twistStart;
    public float x;
    public float y;
    public float z;
    public float cutEnd = 1.0f;
    private final Map<Integer, FaceTextureState> faceTextures = new HashMap();

    public BuildPrimitiveState(int shapeType, float x, float y, float z) {
        this.shapeType = shapeType;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /* JADX INFO: compiled from: BuildPrimitiveState.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001BM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\u0006\u0010\t\u001a\u00020\u0006\u0012\u0006\u0010\n\u001a\u00020\u0006\u0012\u0006\u0010\u000b\u001a\u00020\u0006\u0012\u0006\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eR\u0012\u0010\u0004\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/firestorm/build/BuildPrimitiveState$FaceTextureState;", "", "textureId", "", "colorHex", "scaleU", "", "scaleV", "offsetU", "offsetV", "rotationDeg", "glow", "fullbright", "", "(Ljava/lang/String;Ljava/lang/String;FFFFFFZ)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class FaceTextureState {
        public String colorHex;
        public boolean fullbright;
        public float glow;
        public float offsetU;
        public float offsetV;
        public float rotationDeg;
        public float scaleU;
        public float scaleV;
        public String textureId;

        public FaceTextureState(String textureId, String colorHex, float scaleU, float scaleV, float offsetU, float offsetV, float rotationDeg, float glow, boolean fullbright) {
            Intrinsics.checkNotNullParameter(textureId, "textureId");
            Intrinsics.checkNotNullParameter(colorHex, "colorHex");
            this.textureId = textureId;
            this.colorHex = colorHex;
            this.scaleU = scaleU;
            this.scaleV = scaleV;
            this.offsetU = offsetU;
            this.offsetV = offsetV;
            this.rotationDeg = rotationDeg;
            this.glow = glow;
            this.fullbright = fullbright;
        }
    }

    public final FaceTextureState getFaceTexture(int faceIndex) {
        return this.faceTextures.get(Integer.valueOf(faceIndex));
    }

    public final void setFaceTexture(int faceIndex, FaceTextureState state) {
        Intrinsics.checkNotNullParameter(state, "state");
        this.faceTextures.put(Integer.valueOf(faceIndex), state);
    }

    public final Map<Integer, FaceTextureState> getFaceTextures() {
        return this.faceTextures;
    }
}
