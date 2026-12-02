package com.lumiyaviewer.lumiya.slproto.terrain;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.messages.RegionHandshake;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainTextures.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0002\b\u0007\b\u0016\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0013\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0007J>\u0010\u0013\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\u0006\u0010\u0014\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00172\u0006\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u001a\u001a\u00020\u0017J\u000e\u0010\u001b\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u0011J\b\u0010\u001c\u001a\u00020\u0011H\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\f¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainTextures;", "", "()V", "regionInfo", "Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo;", "(Lcom/lumiyaviewer/lumiya/slproto/messages/RegionHandshake$RegionInfo;)V", "terrainHeightRange", "", "terrainStartHeight", "textureIDs", "", "Ljava/util/UUID;", "[Ljava/util/UUID;", "equals", "", "obj", "getNeededLayerMask", "", "fArr", "getTextureHeightMap", "i", "i2", "f", "", "f2", "f3", "f4", "getTextureUUID", "hashCode", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TerrainTextures {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final UUID[] defaultTerrainTextures;
    private final float[] terrainHeightRange;
    private final float[] terrainStartHeight;
    private final UUID[] textureIDs;

    public TerrainTextures() {
        this.terrainStartHeight = new float[4];
        this.terrainHeightRange = new float[4];
        UUID[] uuidArr = new UUID[4];
        for (int i = 0; i < 4; i++) {
            uuidArr[i] = new UUID(0L, 0L);
        }
        this.textureIDs = uuidArr;
        System.arraycopy(defaultTerrainTextures, 0, this.textureIDs, 0, 4);
    }

    public TerrainTextures(RegionHandshake.RegionInfo regionInfo) {
        UUID uuid;
        Intrinsics.checkNotNullParameter(regionInfo, "regionInfo");
        this.terrainStartHeight = new float[4];
        this.terrainHeightRange = new float[4];
        UUID[] details = {regionInfo.TerrainDetail0, regionInfo.TerrainDetail1, regionInfo.TerrainDetail2, regionInfo.TerrainDetail3};
        UUID[] uuidArr = new UUID[4];
        for (int i = 0; i < 4; i++) {
            uuidArr[i] = new UUID(0L, 0L);
        }
        for (int i2 = 0; i2 < 4; i2++) {
            Debug.Printf("Terrain: texture[%d] = %s", Integer.valueOf(i2), String.valueOf(details[i2]));
            if (details[i2] == null || Intrinsics.areEqual(details[i2], UUIDPool.ZeroUUID)) {
                uuid = defaultTerrainTextures[i2];
            } else {
                uuid = details[i2];
                Intrinsics.checkNotNull(uuid);
            }
            uuidArr[i2] = uuid;
        }
        this.textureIDs = uuidArr;
        this.terrainStartHeight[0] = regionInfo.TerrainStartHeight00;
        this.terrainStartHeight[1] = regionInfo.TerrainStartHeight01;
        this.terrainStartHeight[2] = regionInfo.TerrainStartHeight10;
        this.terrainStartHeight[3] = regionInfo.TerrainStartHeight11;
        this.terrainHeightRange[0] = regionInfo.TerrainHeightRange00;
        this.terrainHeightRange[1] = regionInfo.TerrainHeightRange01;
        this.terrainHeightRange[2] = regionInfo.TerrainHeightRange10;
        this.terrainHeightRange[3] = regionInfo.TerrainHeightRange11;
    }

    public boolean equals(Object obj) {
        if ((obj instanceof TerrainTextures) && Arrays.equals(this.textureIDs, ((TerrainTextures) obj).textureIDs) && Arrays.equals(this.terrainStartHeight, ((TerrainTextures) obj).terrainStartHeight)) {
            return Arrays.equals(this.terrainHeightRange, ((TerrainTextures) obj).terrainHeightRange);
        }
        return false;
    }

    public final int getNeededLayerMask(float[] fArr) {
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        int i = 0;
        for (float f : fArr) {
            int floor = (int) Math.floor(f);
            i |= 1 << floor;
            if (!(f - ((float) floor) == 0.0f)) {
                i |= 1 << (floor + 1);
            }
        }
        return i & 15;
    }

    public final float[] getTextureHeightMap(float[] fArr, int i, int i2, float f, float f2, float f3, float f4) {
        Intrinsics.checkNotNullParameter(fArr, "fArr");
        float[] fArr2 = new float[i * i2];
        for (int i3 = 0; i3 < i2; i3++) {
            float f5 = i3 / (i2 - 1);
            for (int i4 = 0; i4 < i; i4++) {
                float f6 = i4 / (i - 1);
                fArr2[(i3 * i) + i4] = Math.min(3.0f, Math.max(0.0f, ((fArr[(i3 * i) + i4] - INSTANCE.bilinearCorners(this.terrainStartHeight, (f6 * f3) + f, (f5 * f4) + f2)) * 4.0f) / INSTANCE.bilinearCorners(this.terrainHeightRange, (f6 * f3) + f, (f5 * f4) + f2)));
            }
        }
        return fArr2;
    }

    public final UUID getTextureUUID(int i) {
        return this.textureIDs[i];
    }

    public int hashCode() {
        return Arrays.hashCode(this.textureIDs) + Arrays.hashCode(this.terrainStartHeight) + Arrays.hashCode(this.terrainHeightRange);
    }

    /* JADX INFO: compiled from: TerrainTextures.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\bH\u0002R\u0016\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0006¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainTextures$Companion;", "", "()V", "defaultTerrainTextures", "", "Ljava/util/UUID;", "[Ljava/util/UUID;", "bilinearCorners", "", "fArr", "", "f", "f2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final float bilinearCorners(float[] fArr, float f, float f2) {
            return (((fArr[0] * f) + (fArr[1] * (1.0f - f))) * f2) + (((fArr[2] * f) + (fArr[3] * (1.0f - f))) * (1.0f - f2));
        }
    }

    static {
        UUID uuidFromString = UUID.fromString("0bc58228-74a0-7e83-89bc-5c23464bcec5");
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        UUID uuidFromString2 = UUID.fromString("63338ede-0037-c4fd-855b-015d77112fc8");
        Intrinsics.checkNotNullExpressionValue(uuidFromString2, "fromString(...)");
        UUID uuidFromString3 = UUID.fromString("303cd381-8560-7579-23f1-f0a880799740");
        Intrinsics.checkNotNullExpressionValue(uuidFromString3, "fromString(...)");
        UUID uuidFromString4 = UUID.fromString("53a2f406-4895-1d13-d541-d2e3b86bc19c");
        Intrinsics.checkNotNullExpressionValue(uuidFromString4, "fromString(...)");
        defaultTerrainTextures = new UUID[]{uuidFromString, uuidFromString2, uuidFromString3, uuidFromString4};
    }
}
