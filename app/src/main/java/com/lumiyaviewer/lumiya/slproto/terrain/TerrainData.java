package com.lumiyaviewer.lumiya.slproto.terrain;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.slproto.messages.RegionHandshake;
import com.lumiyaviewer.lumiya.utils.BitBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: TerrainData.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0018\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\f\b\u0016\u0018\u0000 )2\u00020\u0001:\u0001)B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017J\u000e\u0010\u0018\u001a\u00020\u00152\u0006\u0010\u0019\u001a\u00020\u001aJ\u0010\u0010\u001b\u001a\u00020\u00152\u0006\u0010\u001c\u001a\u00020\u0011H\u0002J\u0018\u0010\u001d\u001a\u0004\u0018\u00010\u001e2\u0006\u0010\u001f\u001a\u00020\n2\u0006\u0010 \u001a\u00020\nJ\u000e\u0010!\u001a\u00020\u00132\u0006\u0010\u001c\u001a\u00020\u0011J(\u0010\"\u001a\u00020\u00152\u0006\u0010\u001f\u001a\u00020\n2\u0006\u0010 \u001a\u00020\n2\u0006\u0010#\u001a\u00020\n2\u0006\u0010$\u001a\u00020\nH\u0002J\u0006\u0010%\u001a\u00020\u0015J\u0006\u0010&\u001a\u00020\u0015J(\u0010'\u001a\u00020\u00152\u0006\u0010\u001f\u001a\u00020\n2\u0006\u0010(\u001a\u00020\n2\u0006\u0010#\u001a\u00020\n2\u0006\u0010$\u001a\u00020\nH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainData;", "", "()V", "heightMap", "", "patchDirtyMap", "", "terrainTextures", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainTextures;", "validCount", "", "validMap", "vertexHeights", "vertexLock", "vertexNormals", "vertexValids", "waterHeight", "", "waterHeightValid", "", "ApplyRegionInfo", "", "regionInfo", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo;", "ProcessLayerData", "bArr", "", "SetWaterHeight", "f", "getPatchInfo", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatchInfo;", "i", "i2", "isUnderWater", "markVerticesDirty", "i3", "i4", "reset", "updateEntireTerrain", "updateVerticesInRegion", "i2in", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TerrainData {
    public static final int PatchesPerEdge = 16;
    public static final int PatchesSize = 16;
    public static final int TerrainPerEdge = 256;
    private int validCount;
    private float waterHeight;
    private boolean waterHeightValid;
    private final Object vertexLock = new Object();
    private final float[] heightMap = new float[65536];
    private final boolean[] validMap = new boolean[65536];
    private final float[] vertexHeights = new float[66049];
    private final float[] vertexNormals = new float[132098];
    private final boolean[] vertexValids = new boolean[66049];
    private final boolean[] patchDirtyMap = new boolean[256];
    private volatile TerrainTextures terrainTextures = new TerrainTextures();

    private final synchronized void SetWaterHeight(float f) {
        if (!(this.waterHeight == f) || !this.waterHeightValid) {
            this.waterHeight = f;
            this.waterHeightValid = true;
            updateEntireTerrain();
        }
    }

    private final void markVerticesDirty(int i, int i2, int i3, int i4) {
        int i5 = i / 16;
        int i6 = i2 / 16;
        int i7 = i3 / 16;
        int i8 = i4 / 16;
        synchronized (this.vertexLock) {
            int i9 = i6;
            if (i9 <= i8) {
                while (true) {
                    int i10 = i5;
                    if (i10 <= i7) {
                        while (true) {
                            if (i10 >= 0 && i10 < 16 && i9 >= 0 && i9 < 16) {
                                this.patchDirtyMap[(i9 * 16) + i10] = true;
                            }
                            if (i10 == i7) {
                                break;
                            } else {
                                i10++;
                            }
                        }
                    }
                    if (i9 == i8) {
                        break;
                    } else {
                        i9++;
                    }
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        int i11 = i6;
        if (i11 > i8) {
            return;
        }
        while (true) {
            int i12 = i5;
            if (i12 <= i7) {
                while (true) {
                    if (i12 >= 0 && i12 < 16 && i11 >= 0 && i11 < 16) {
                        SpatialIndex.INSTANCE.getInstance().updateTerrainPatch(i12, i11, this);
                    }
                    if (i12 == i7) {
                        break;
                    } else {
                        i12++;
                    }
                }
            }
            if (i11 == i8) {
                return;
            } else {
                i11++;
            }
        }
    }

    private final void updateVerticesInRegion(int i, int i2in, int i3, int i4) {
        for (int i2 = i2in; i2 <= i4; i2++) {
            for (int i5 = i; i5 <= i3; i5++) {
                    int min = Math.min(Math.max(0, i5 - 1), 255);
                    int min2 = Math.min(Math.max(0, i2 - 1), 255);
                    int min3 = Math.min(Math.max(0, i5), 255);
                    int min4 = Math.min(Math.max(0, i2), 255);
                    float f = 0.0f;
                    int i6 = 0;
                    if (min >= 0 && min < 256 && min2 >= 0 && min2 < 256 && this.validMap[(min2 * 256) + min]) {
                        f = this.heightMap[(min2 * 256) + min] + 0.0f;
                        i6 = 1;
                    }
                    if (min3 >= 0 && min3 < 256 && min2 >= 0 && min2 < 256 && this.validMap[(min2 * 256) + min3]) {
                        f += this.heightMap[(min2 * 256) + min3];
                        i6++;
                    }
                    if (min >= 0 && min < 256 && min4 >= 0 && min4 < 256 && this.validMap[(min4 * 256) + min]) {
                        f += this.heightMap[(min4 * 256) + min];
                        i6++;
                    }
                    if (min3 >= 0 && min3 < 256 && min4 >= 0 && min4 < 256 && this.validMap[(min4 * 256) + min3]) {
                        f += this.heightMap[(min4 * 256) + min3];
                        i6++;
                    }
                    if (i6 == 4) {
                        this.vertexHeights[(i2 * 257) + i5] = f / i6;
                        float f2 = this.heightMap[(min4 * 256) + min3] - this.heightMap[(min4 * 256) + min];
                        float f3 = this.heightMap[(min4 * 256) + min3] - this.heightMap[(min2 * 256) + min3];
                        this.vertexNormals[((i2 * 257) + i5) * 2] = f2;
                        this.vertexNormals[(((i2 * 257) + i5) * 2) + 1] = f3;
                        this.vertexValids[(i2 * 257) + i5] = true;
                    } else {
                        this.vertexValids[(i2 * 257) + i5] = false;
                    }
            }
        }
    }

    public final synchronized void ApplyRegionInfo(RegionHandshake.RegionInfo regionInfo) {
        Intrinsics.checkNotNullParameter(regionInfo, "regionInfo");
        SetWaterHeight(regionInfo.WaterHeight);
        TerrainTextures terrainTextures = new TerrainTextures(regionInfo);
        if (!Intrinsics.areEqual(terrainTextures, this.terrainTextures)) {
            this.terrainTextures = terrainTextures;
            updateEntireTerrain();
        }
    }

    public final void ProcessLayerData(byte[] bArr) {
        TerrainPatch decompressPatch;
        Intrinsics.checkNotNullParameter(bArr, "bArr");
        BitBuffer bitBuffer = new BitBuffer(bArr);
        int i = 16;
        int bits = bitBuffer.getBits(16);
        int bits2 = bitBuffer.getBits(8);
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("Terrain: ProcessLayerData: stride 0x%x patchSize 0x%x type 0x%x", Arrays.copyOf(new Object[]{Integer.valueOf(bits), Integer.valueOf(bits2), Integer.valueOf(bitBuffer.getBits(8))}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        Debug.Log(str);
        synchronized (this.vertexLock) {
            while (!bitBuffer.isEOF() && (decompressPatch = TerrainPatch.INSTANCE.DecompressPatch(bitBuffer, bits2)) != null) {
                int x = decompressPatch.getX();
                int y = decompressPatch.getY();
                if (x < i && y < i) {
                    for (int i2 = 0; i2 < bits2; i2++) {
                        int i3 = (y * 16) + i2;
                        if (i3 >= 0) {
                            int i4 = 256;
                            if (i3 < 256) {
                                int i5 = 0;
                                while (i5 < bits2) {
                                    int i6 = (x * 16) + i5;
                                    if (i6 >= 0 && i6 < i4) {
                                        float[] fArr = decompressPatch.heightMap;
                                        Intrinsics.checkNotNull(fArr);
                                        this.heightMap[(i3 * 256) + i6] = fArr[(i2 * bits2) + i5];
                                        if (!this.validMap[(i3 * 256) + i6]) {
                                            this.validCount++;
                                            this.validMap[(i3 * 256) + i6] = true;
                                        }
                                    }
                                    i5++;
                                    i4 = 256;
                                }
                            }
                        }
                    }
                    markVerticesDirty(x * 16, y * 16, ((x + 1) * 16) + 1, ((y + 1) * 16) + 1);
                    i = 16;
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        Debug.Printf("Terrain: LayerData received, valid count is now %d", Integer.valueOf(this.validCount));
    }

    public final TerrainPatchInfo getPatchInfo(int i, int i2) {
        synchronized (this.vertexLock) {
            if (this.patchDirtyMap[(i2 * 16) + i]) {
                this.patchDirtyMap[(i2 * 16) + i] = false;
                updateVerticesInRegion(i * 16, i2 * 16, (i + 1) * 16, (i2 + 1) * 16);
            }
            Unit unit = Unit.INSTANCE;
        }
        boolean z = true;
        for (int i3 = 0; i3 < 17; i3++) {
            int i4 = ((i2 * 16) + i3) * 257;
            for (int i5 = 0; i5 < 17; i5++) {
                if (!this.vertexValids[i4 + i5 + (i * 16)]) {
                    z = false;
                    break;
                }
            }
            if (!z) {
                break;
            }
        }
        if (!z) {
            return null;
        }
        float[] fArr = new float[289];
        float[] fArr2 = new float[578];
        for (int i7 = 0; i7 < 17; i7++) {
            int i8 = ((i2 * 16) + i7) * 257;
            for (int i9 = 0; i9 < 17; i9++) {
                float f = this.vertexHeights[i8 + i9 + (i * 16)];
                float f2 = this.vertexNormals[(i8 + i9 + (i * 16)) * 2];
                float f3 = this.vertexNormals[((i8 + i9 + (i * 16)) * 2) + 1];
                fArr[(i7 * 17) + i9] = f;
                fArr2[((i7 * 17) + i9) * 2] = f2;
                fArr2[(((i7 * 17) + i9) * 2) + 1] = f3;
            }
        }
        return new TerrainPatchInfo(new TerrainPatchHeightMap(this.waterHeight, fArr, fArr2, 17, 17), this.terrainTextures, i / 16.0f, i / 16.0f, 0.0625f, 0.0625f);
    }

    public final boolean isUnderWater(float f) {
        return this.waterHeightValid && f < this.waterHeight;
    }

    public final void reset() {
        synchronized (this.vertexLock) {
            this.waterHeightValid = false;
            this.validCount = 0;
            for (int i = 0; i < 65536; i++) {
                this.validMap[i] = false;
            }
            for (int i2 = 0; i2 < 66049; i2++) {
                this.vertexValids[i2] = false;
            }
            for (int i3 = 0; i3 < 256; i3++) {
                this.patchDirtyMap[i3] = false;
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void updateEntireTerrain() {
        markVerticesDirty(0, 0, 256, 256);
    }
}
