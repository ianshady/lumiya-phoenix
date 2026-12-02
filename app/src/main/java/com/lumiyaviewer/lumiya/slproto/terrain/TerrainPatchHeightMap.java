package com.lumiyaviewer.lumiya.slproto.terrain;

import com.google.common.primitives.Floats;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainPatchHeightMap.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u000b\b\u0016\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b¢\u0006\u0002\u0010\nJ\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0011\u001a\u00020\bH\u0002J\u0006\u0010\u0012\u001a\u00020\u0005J\u0006\u0010\u0013\u001a\u00020\bJ\u0006\u0010\u0014\u001a\u00020\bJ\u0006\u0010\u0015\u001a\u00020\u0003J\u0006\u0010\u0016\u001a\u00020\u0003J\u0006\u0010\u0017\u001a\u00020\u0005J\u0006\u0010\u0018\u001a\u00020\u0003J\b\u0010\u0019\u001a\u00020\bH\u0016R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;", "", "waterHeight", "", "heightArray", "", "normalArray", "mapWidth", "", "mapHeight", "(F[F[FII)V", "hashCodeValue", "heightMap", "normalMap", "equals", "", "obj", "getHashCode", "getHeightArray", "getMapHeight", "getMapWidth", "getMaxHeight", "getMinHeight", "getNormalArray", "getWaterHeight", "hashCode", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TerrainPatchHeightMap {
    private final int hashCodeValue;
    private final float[] heightMap;
    private final int mapHeight;
    private final int mapWidth;
    private final float[] normalMap;
    private final float waterHeight;

    public TerrainPatchHeightMap(float waterHeight, float[] heightArray, float[] normalArray, int mapWidth, int mapHeight) {
        Intrinsics.checkNotNullParameter(heightArray, "heightArray");
        Intrinsics.checkNotNullParameter(normalArray, "normalArray");
        this.waterHeight = waterHeight;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.heightMap = new float[heightArray.length];
        this.normalMap = new float[normalArray.length];
        System.arraycopy(heightArray, 0, this.heightMap, 0, heightArray.length);
        System.arraycopy(normalArray, 0, this.normalMap, 0, normalArray.length);
        this.hashCodeValue = getHashCode();
    }

    private final int getHashCode() {
        return Float.floatToIntBits(this.waterHeight) + 0 + Arrays.hashCode(this.heightMap) + Arrays.hashCode(this.normalMap) + this.mapWidth + this.mapHeight;
    }

    public boolean equals(Object obj) {
        if (obj instanceof TerrainPatchHeightMap) {
            return ((((TerrainPatchHeightMap) obj).waterHeight > this.waterHeight ? 1 : (((TerrainPatchHeightMap) obj).waterHeight == this.waterHeight ? 0 : -1)) == 0) && ((TerrainPatchHeightMap) obj).mapWidth == this.mapWidth && ((TerrainPatchHeightMap) obj).mapHeight == this.mapHeight && Arrays.equals(((TerrainPatchHeightMap) obj).heightMap, this.heightMap) && Arrays.equals(((TerrainPatchHeightMap) obj).normalMap, this.normalMap);
        }
        return false;
    }

    /* JADX INFO: renamed from: getHeightArray, reason: from getter */
    public final float[] getHeightMap() {
        return this.heightMap;
    }

    public final int getMapHeight() {
        return this.mapHeight;
    }

    public final int getMapWidth() {
        return this.mapWidth;
    }

    public final float getMaxHeight() {
        float[] fArr = this.heightMap;
        return Floats.max(Arrays.copyOf(fArr, fArr.length));
    }

    public final float getMinHeight() {
        float[] fArr = this.heightMap;
        return Floats.min(Arrays.copyOf(fArr, fArr.length));
    }

    /* JADX INFO: renamed from: getNormalArray, reason: from getter */
    public final float[] getNormalMap() {
        return this.normalMap;
    }

    public final float getWaterHeight() {
        return this.waterHeight;
    }

    /* JADX INFO: renamed from: hashCode, reason: from getter */
    public int getHashCodeValue() {
        return this.hashCodeValue;
    }
}
