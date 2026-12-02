package com.lumiyaviewer.lumiya.slproto.terrain;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainPatchInfo.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u000b\n\u0002\b\n\b\u0016\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\u0006\u0010\n\u001a\u00020\u0007¢\u0006\u0002\u0010\u000bJ\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\u0014\u001a\u00020\rH\u0002J\u0006\u0010\u0015\u001a\u00020\u0003J\u0006\u0010\u0016\u001a\u00020\rJ\u0006\u0010\u0017\u001a\u00020\u0007J\u0006\u0010\u0018\u001a\u00020\u0007J\u0006\u0010\u0019\u001a\u00020\u0010J\u0006\u0010\u001a\u001a\u00020\u0005J\b\u0010\u001b\u001a\u00020\rH\u0016R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "", "heightMap", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;", "textures", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainTextures;", "f", "", "f2", "f3", "f4", "(Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchHeightMap;Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainTextures;FFFF)V", "hashCodeValue", "", "layerMask", "textureHeightMap", "", "equals", "", "obj", "getHashCode", "getHeightMap", "getLayerMask", "getMaxHeight", "getMinHeight", "getTextureHeightMap", "getTextures", "hashCode", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TerrainPatchInfo {
    private final int hashCodeValue;
    private final TerrainPatchHeightMap heightMap;
    private final int layerMask;
    private final float[] textureHeightMap;
    private final TerrainTextures textures;

    public TerrainPatchInfo(TerrainPatchHeightMap heightMap, TerrainTextures textures, float f, float f2, float f3, float f4) {
        Intrinsics.checkNotNullParameter(heightMap, "heightMap");
        Intrinsics.checkNotNullParameter(textures, "textures");
        this.heightMap = heightMap;
        this.textures = textures;
        this.textureHeightMap = this.textures.getTextureHeightMap(this.heightMap.getHeightMap(), this.heightMap.getMapWidth(), this.heightMap.getMapHeight(), f, f2, f3, f4);
        this.layerMask = this.textures.getNeededLayerMask(this.textureHeightMap);
        this.hashCodeValue = getHashCode();
    }

    private final int getHashCode() {
        return this.heightMap.getHashCodeValue() + this.textures.hashCode() + this.layerMask + Arrays.hashCode(this.textureHeightMap);
    }

    public boolean equals(Object obj) {
        if ((obj instanceof TerrainPatchInfo) && Intrinsics.areEqual(this.heightMap, ((TerrainPatchInfo) obj).heightMap) && Intrinsics.areEqual(this.textures, ((TerrainPatchInfo) obj).textures) && this.layerMask == ((TerrainPatchInfo) obj).layerMask) {
            return Arrays.equals(this.textureHeightMap, ((TerrainPatchInfo) obj).textureHeightMap);
        }
        return false;
    }

    public final TerrainPatchHeightMap getHeightMap() {
        return this.heightMap;
    }

    public final int getLayerMask() {
        return this.layerMask;
    }

    public final float getMaxHeight() {
        return this.heightMap.getMaxHeight();
    }

    public final float getMinHeight() {
        return this.heightMap.getMinHeight();
    }

    public final float[] getTextureHeightMap() {
        return this.textureHeightMap;
    }

    public final TerrainTextures getTextures() {
        return this.textures;
    }

    /* JADX INFO: renamed from: hashCode, reason: from getter */
    public int getHashCodeValue() {
        return this.hashCodeValue;
    }
}
