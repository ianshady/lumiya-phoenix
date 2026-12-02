package com.lumiyaviewer.lumiya.slproto.terrain;

import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.utils.BitBuffer;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TerrainPatch.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0005¢\u0006\u0002\u0010\u0002J\u0006\u0010\u000e\u001a\u00020\u0006J\u0006\u0010\u000f\u001a\u00020\u0006R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\u0004\u0018\u00010\r8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatch;", "", "()V", "DCOffset", "", "PatchIDs", "", "QuantWBits", HttpHeaders.RANGE, "WordBits", "heightMap", "", "patches", "", "getX", "getY", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TerrainPatch {
    public static final int END_OF_PATCHES = 97;
    public float DCOffset;
    public int PatchIDs;
    public int QuantWBits;
    public int Range;
    public int WordBits;
    public float[] heightMap;
    public int[] patches;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static float[] DequantizeTable16 = new float[256];
    private static float[] DequantizeTable32 = new float[256];
    private static float[] CosineTable16 = new float[256];
    private static int[] CopyMatrix16 = new int[256];
    private static int[] CopyMatrix32 = new int[256];
    private static float[] QuantizeTable16 = new float[256];
    private static float OO_SQRT2 = 0.70710677f;

    @JvmStatic
    public static final TerrainPatch DecompressPatch(BitBuffer bitBuffer, int i) {
        return INSTANCE.DecompressPatch(bitBuffer, i);
    }

    public final int getX() {
        return this.PatchIDs >> 5;
    }

    public final int getY() {
        return this.PatchIDs & 31;
    }

    /* JADX INFO: compiled from: TerrainPatch.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u000f\u001a\u00020\u0010H\u0002J\b\u0010\u0011\u001a\u00020\u0010H\u0002J\b\u0010\u0012\u001a\u00020\u0010H\u0002J\u001a\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u000bH\u0007J \u0010\u0018\u001a\u00020\u00102\u0006\u0010\u0019\u001a\u00020\u00072\u0006\u0010\u001a\u001a\u00020\u00072\u0006\u0010\u0017\u001a\u00020\u000bH\u0002J \u0010\u001b\u001a\u00020\u00102\u0006\u0010\u0019\u001a\u00020\u00072\u0006\u0010\u001a\u001a\u00020\u00072\u0006\u0010\u0017\u001a\u00020\u000bH\u0002J\b\u0010\u001c\u001a\u00020\u0010H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatch$Companion;", "", "()V", "CopyMatrix16", "", "CopyMatrix32", "CosineTable16", "", "DequantizeTable16", "DequantizeTable32", "END_OF_PATCHES", "", "OO_SQRT2", "", "QuantizeTable16", "BuildCopyMatrix16", "", "BuildDequantizeTable16", "BuildQuantizeTable16", "DecompressPatch", "Lcom/lumiyaviewer/lumiya/slproto/terrain/TerrainPatch;", "bitBuffer", "Lcom/lumiyaviewer/lumiya/utils/BitBuffer;", "i", "IDCTColumn16", "fArr", "fArr2", "IDCTLine16", "SetupCosines16", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void BuildCopyMatrix16() {
            int i = 0;
            int i2 = 0;
            int i3 = 0;
            boolean z = true;
            boolean z2 = false;
            while (i3 < 16 && i2 < 16) {
                int i4 = i + 1;
                TerrainPatch.CopyMatrix16[(i2 * 16) + i3] = i;
                if (z2) {
                    if (z) {
                        i3++;
                        i2--;
                        if (i3 == 15 || i2 == 0) {
                            z2 = false;
                        }
                    } else {
                        i3--;
                        i2++;
                        if (i2 == 15 || i3 == 0) {
                            z2 = false;
                        }
                    }
                } else if (z) {
                    if (i3 < 15) {
                        i3++;
                    } else {
                        i2++;
                    }
                    z = false;
                    z2 = true;
                } else {
                    if (i2 < 15) {
                        i2++;
                    } else {
                        i3++;
                    }
                    z = true;
                    z2 = true;
                }
                i = i4;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void BuildDequantizeTable16() {
            for (int i = 0; i < 16; i++) {
                for (int i2 = 0; i2 < 16; i2++) {
                    TerrainPatch.DequantizeTable16[(i * 16) + i2] = ((i2 + i) * 2.0f) + 1.0f;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void BuildQuantizeTable16() {
            for (int i = 0; i < 16; i++) {
                for (int i2 = 0; i2 < 16; i2++) {
                    TerrainPatch.QuantizeTable16[(i * 16) + i2] = 1.0f / (((i2 + i) * 2.0f) + 1.0f);
                }
            }
        }

        @JvmStatic
        public final TerrainPatch DecompressPatch(BitBuffer bitBuffer, int i) {
            Intrinsics.checkNotNullParameter(bitBuffer, "bitBuffer");
            int bits = bitBuffer.getBits(8);
            if (bits == 97) {
                return null;
            }
            TerrainPatch terrainPatch = new TerrainPatch();
            terrainPatch.QuantWBits = bits;
            terrainPatch.DCOffset = bitBuffer.getFloat();
            terrainPatch.Range = bitBuffer.getBits(16);
            terrainPatch.PatchIDs = bitBuffer.getBits(10);
            terrainPatch.WordBits = (bits & 15) + 2;
            int[] patches = new int[i * i];
            terrainPatch.patches = patches;
            int i2 = 0;
            while (i2 < i * i) {
                if (bitBuffer.getBits(1) == 0) {
                    patches[i2] = 0;
                } else {
                    if (bitBuffer.getBits(1) == 0) {
                        while (i2 < i * i) {
                            patches[i2] = 0;
                            i2++;
                        }
                        break;
                    }
                    if (bitBuffer.getBits(1) != 0) {
                        patches[i2] = bitBuffer.getBits(terrainPatch.WordBits) * (-1);
                    } else {
                        patches[i2] = bitBuffer.getBits(terrainPatch.WordBits);
                    }
                }
                i2++;
            }
            float[] fArr = new float[i * i];
            float[] fArr2 = new float[i * i];
            int i3 = (terrainPatch.QuantWBits >> 4) + 2;
            float f = (1.0f / (1 << i3)) * terrainPatch.Range;
            float f2 = terrainPatch.DCOffset + ((1 << (i3 - 1)) * f);
            if (i == 16) {
                for (int i4 = 0; i4 < 256; i4++) {
                    fArr[i4] = patches[TerrainPatch.CopyMatrix16[i4]] * TerrainPatch.DequantizeTable16[i4];
                }
                float[] fArr3 = new float[256];
                for (int i5 = 0; i5 < 16; i5++) {
                    IDCTColumn16(fArr, fArr3, i5);
                }
                for (int i6 = 0; i6 < 16; i6++) {
                    IDCTLine16(fArr3, fArr, i6);
                }
            } else {
                for (int i7 = 0; i7 < 1024; i7++) {
                    fArr[i7] = patches[TerrainPatch.CopyMatrix32[i7]] * TerrainPatch.DequantizeTable32[i7];
                }
            }
            int length = fArr.length;
            for (int i8 = 0; i8 < length; i8++) {
                fArr2[i8] = (fArr[i8] * f) + f2;
            }
            terrainPatch.heightMap = fArr2;
            return terrainPatch;
        }

        private final void IDCTColumn16(float[] fArr, float[] fArr2, int i) {
            for (int i2 = 0; i2 < 16; i2++) {
                float f = fArr[i] * TerrainPatch.OO_SQRT2;
                for (int i3 = 1; i3 < 16; i3++) {
                    int i4 = i3 * 16;
                    f += TerrainPatch.CosineTable16[i4 + i2] * fArr[i4 + i];
                }
                fArr2[(i2 * 16) + i] = f;
            }
        }

        private final void IDCTLine16(float[] fArr, float[] fArr2, int i) {
            int i2 = i * 16;
            for (int i3 = 0; i3 < 16; i3++) {
                float f = fArr[i2] * TerrainPatch.OO_SQRT2;
                for (int i4 = 1; i4 < 16; i4++) {
                    f += fArr[i2 + i4] * TerrainPatch.CosineTable16[(i4 * 16) + i3];
                }
                fArr2[i2 + i3] = 0.125f * f;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void SetupCosines16() {
            for (int i = 0; i < 16; i++) {
                for (int i2 = 0; i2 < 16; i2++) {
                    TerrainPatch.CosineTable16[(i * 16) + i2] = (float) Math.cos(((i2 * 2.0f) + 1.0f) * i * 0.09817477f);
                }
            }
        }
    }

    static {
        INSTANCE.BuildDequantizeTable16();
        INSTANCE.SetupCosines16();
        INSTANCE.BuildCopyMatrix16();
        INSTANCE.BuildQuantizeTable16();
    }
}
