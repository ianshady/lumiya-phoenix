package com.lumiyaviewer.lumiya.render.tex;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AstcTranscoder.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \r2\u00020\u0001:\u0003\r\u000e\u000fB\u0005¢\u0006\u0002\u0010\u0002J.\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder;", "", "()V", "transcodeTexture", "", "srcBytes", "width", "", "height", "srcFormat", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$SourceFormat;", "targetFormat", "Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "Companion", "SourceFormat", "TargetAstcFormat", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AstcTranscoder {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int GL_COMPRESSED_RGBA_ASTC_4x4_KHR = 37808;
    public static final int GL_COMPRESSED_RGBA_ASTC_6x6_KHR = 37811;

    /* JADX INFO: compiled from: AstcTranscoder.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$SourceFormat;", "", "(Ljava/lang/String;I)V", "DXT1", "DXT3", "DXT5", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum SourceFormat {
        DXT1,
        DXT3,
        DXT5;

        private static final /* synthetic */ SourceFormat[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<SourceFormat> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: AstcTranscoder.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[SourceFormat.values().length];
            try {
                iArr[SourceFormat.DXT1.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[SourceFormat.DXT3.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[SourceFormat.DXT5.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX INFO: compiled from: AstcTranscoder.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\n\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u001f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\bj\u0002\b\u000bj\u0002\b\f¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$TargetAstcFormat;", "", "glFormat", "", "blockWidth", "blockHeight", "(Ljava/lang/String;IIII)V", "getBlockHeight", "()I", "getBlockWidth", "getGlFormat", "ASTC_4x4", "ASTC_6x6", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum TargetAstcFormat {
        ASTC_4x4(AstcTranscoder.GL_COMPRESSED_RGBA_ASTC_4x4_KHR, 4, 4),
        ASTC_6x6(AstcTranscoder.GL_COMPRESSED_RGBA_ASTC_6x6_KHR, 6, 6);

        private final int blockHeight;
        private final int blockWidth;
        private final int glFormat;
        private static final /* synthetic */ TargetAstcFormat[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<TargetAstcFormat> getEntries() {
            return $ENTRIES;
        }

        TargetAstcFormat(int glFormat, int blockWidth, int blockHeight) {
            this.glFormat = glFormat;
            this.blockWidth = blockWidth;
            this.blockHeight = blockHeight;
        }

        public final int getBlockHeight() {
            return this.blockHeight;
        }

        public final int getBlockWidth() {
            return this.blockWidth;
        }

        public final int getGlFormat() {
            return this.glFormat;
        }
    }

    /* JADX INFO: compiled from: AstcTranscoder.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u000e\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u0004H\u0002J\u001e\u0010\f\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\nJ\u001e\u0010\u0010\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\nJ\u001e\u0010\u0011\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\nJ\u001e\u0010\u0012\u001a\u00020\u00072\u0006\u0010\u0013\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\n2\u0006\u0010\u0015\u001a\u00020\u0004J\u001e\u0010\u0016\u001a\u00020\u00072\u0006\u0010\u0017\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\n2\u0006\u0010\u0015\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/tex/AstcTranscoder$Companion;", "", "()V", "GL_COMPRESSED_RGBA_ASTC_4x4_KHR", "", "GL_COMPRESSED_RGBA_ASTC_6x6_KHR", "decode565", "", "c", "out", "", TypedValues.CycleType.S_WAVE_OFFSET, "decodeDxt1Block", "src", "srcOffset", "outRgbaTexels", "decodeDxt3Block", "decodeDxt5Block", "encodeAstc4x4Block", "rgbaTexels", "outAstcBlock", "outOffset", "encodeAstc6x6Block", "rgbaTexels36", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        private final void decode565(int c, byte[] out, int offset) {
            int r = (c >> 11) & 31;
            int g = (c >> 5) & 63;
            int b = c & 31;
            out[offset] = (byte) (((r * 527) + 23) >> 6);
            out[offset + 1] = (byte) (((g * 259) + 33) >> 6);
            out[offset + 2] = (byte) (((b * 527) + 23) >> 6);
            out[offset + 3] = -1;
        }

        public final void decodeDxt1Block(byte[] src, int srcOffset, byte[] outRgbaTexels) {
            Intrinsics.checkNotNullParameter(src, "src");
            Intrinsics.checkNotNullParameter(outRgbaTexels, "outRgbaTexels");
            int c0 = (src[srcOffset] & 255) | ((src[srcOffset + 1] & 255) << 8);
            int c1 = (src[srcOffset + 2] & 255) | ((src[srcOffset + 3] & 255) << 8);
            decode565(c0, outRgbaTexels, 0);
            decode565(c1, outRgbaTexels, 4);
            int r0 = outRgbaTexels[0] & 255;
            int g0 = outRgbaTexels[1] & 255;
            int b0 = outRgbaTexels[2] & 255;
            int r1 = outRgbaTexels[4] & 255;
            int g1 = outRgbaTexels[5] & 255;
            int b1 = outRgbaTexels[6] & 255;
            if (c0 > c1) {
                outRgbaTexels[8] = (byte) (((r0 * 2) + r1) / 3);
                outRgbaTexels[9] = (byte) (((g0 * 2) + g1) / 3);
                outRgbaTexels[10] = (byte) (((b0 * 2) + b1) / 3);
                outRgbaTexels[11] = -1;
                outRgbaTexels[12] = (byte) (((r1 * 2) + r0) / 3);
                outRgbaTexels[13] = (byte) (((g1 * 2) + g0) / 3);
                outRgbaTexels[14] = (byte) (((b1 * 2) + b0) / 3);
                outRgbaTexels[15] = -1;
            } else {
                outRgbaTexels[8] = (byte) ((r0 + r1) / 2);
                outRgbaTexels[9] = (byte) ((g0 + g1) / 2);
                outRgbaTexels[10] = (byte) ((b0 + b1) / 2);
                outRgbaTexels[11] = -1;
                outRgbaTexels[12] = 0;
                outRgbaTexels[13] = 0;
                outRgbaTexels[14] = 0;
                outRgbaTexels[15] = 0;
            }
            int codeBits = ((src[srcOffset + 5] & 255) << 8) | (src[srcOffset + 4] & 255) | ((src[srcOffset + 6] & 255) << 16) | ((src[srcOffset + 7] & 255) << 24);
            byte[] tempRgba = TransientBufferPool.INSTANCE.obtain4x4TexelBuffer();
            System.arraycopy(outRgbaTexels, 0, tempRgba, 0, 16);
            for (int i = 0; i < 16; i++) {
                int code = codeBits & 3;
                codeBits >>>= 2;
                int srcIdx = code * 4;
                int dstIdx = i * 4;
                outRgbaTexels[dstIdx] = tempRgba[srcIdx];
                outRgbaTexels[dstIdx + 1] = tempRgba[srcIdx + 1];
                outRgbaTexels[dstIdx + 2] = tempRgba[srcIdx + 2];
                outRgbaTexels[dstIdx + 3] = tempRgba[srcIdx + 3];
            }
            TransientBufferPool.INSTANCE.release4x4TexelBuffer(tempRgba);
        }

        public final void decodeDxt3Block(byte[] src, int srcOffset, byte[] outRgbaTexels) {
            int i;
            Intrinsics.checkNotNullParameter(src, "src");
            Intrinsics.checkNotNullParameter(outRgbaTexels, "outRgbaTexels");
            decodeDxt1Block(src, srcOffset + 8, outRgbaTexels);
            for (int i2 = 0; i2 < 16; i2++) {
                int alphaByteIndex = (i2 >> 1) + srcOffset;
                if ((i2 & 1) == 0) {
                    i = src[alphaByteIndex];
                } else {
                    i = src[alphaByteIndex] >>> 4;
                }
                int alphaNibble = i & 15;
                outRgbaTexels[(i2 * 4) + 3] = (byte) ((alphaNibble * 255) / 15);
            }
        }

        public final void decodeDxt5Block(byte[] src, int srcOffset, byte[] outRgbaTexels) {
            Intrinsics.checkNotNullParameter(src, "src");
            Intrinsics.checkNotNullParameter(outRgbaTexels, "outRgbaTexels");
            int a0 = src[srcOffset] & 255;
            int a1 = src[srcOffset + 1] & 255;
            int[] alphas = new int[8];
            alphas[0] = a0;
            alphas[1] = a1;
            if (a0 > a1) {
                for (int i = 1; i < 7; i++) {
                    alphas[i + 1] = (((7 - i) * a0) + (i * a1)) / 7;
                }
            } else {
                for (int i2 = 1; i2 < 5; i2++) {
                    alphas[i2 + 1] = (((5 - i2) * a0) + (i2 * a1)) / 5;
                }
                alphas[6] = 0;
                alphas[7] = 255;
            }
            long alphaBits = 0;
            for (int i3 = 0; i3 < 6; i3++) {
                alphaBits |= (((long) src[(srcOffset + 2) + i3]) & 255) << (i3 * 8);
            }
            int i4 = srcOffset + 8;
            decodeDxt1Block(src, i4, outRgbaTexels);
            for (int i5 = 0; i5 < 16; i5++) {
                int alphaIndex = (int) ((alphaBits >>> (i5 * 3)) & 7);
                outRgbaTexels[(i5 * 4) + 3] = (byte) alphas[alphaIndex];
            }
        }

        public final void encodeAstc4x4Block(byte[] rgbaTexels, byte[] outAstcBlock, int outOffset) {
            byte[] rgbaTexels2 = rgbaTexels;
            Intrinsics.checkNotNullParameter(rgbaTexels2, "rgbaTexels");
            Intrinsics.checkNotNullParameter(outAstcBlock, "outAstcBlock");
            int minR = 255;
            int maxR = 0;
            int minG = 255;
            int maxG = 0;
            int minB = 255;
            int maxB = 0;
            int minA = 255;
            int maxA = 0;
            for (int i = 0; i < 16; i++) {
                int r = rgbaTexels2[i * 4] & 255;
                int g = rgbaTexels2[(i * 4) + 1] & 255;
                int b = rgbaTexels2[(i * 4) + 2] & 255;
                int a = rgbaTexels2[(i * 4) + 3] & 255;
                if (r < minR) {
                    minR = r;
                }
                if (r > maxR) {
                    maxR = r;
                }
                if (g < minG) {
                    minG = g;
                }
                if (g > maxG) {
                    maxG = g;
                }
                if (b < minB) {
                    minB = b;
                }
                if (b > maxB) {
                    maxB = b;
                }
                if (a < minA) {
                    minA = a;
                }
                if (a > maxA) {
                    maxA = a;
                }
            }
            int e0 = ((minR & 248) << 24) | ((minG & 248) << 16) | ((minB & 248) << 8) | (minA & 248);
            int e1 = ((maxR & 248) << 24) | ((maxG & 248) << 16) | ((maxB & 248) << 8) | (maxA & 248);
            long low64 = 300 | ((((long) e0) & 4294967295L) << 13);
            long high64 = (((long) e1) & 4294967295L) | Long.MIN_VALUE;
            long weightBits = 0;
            int i2 = 0;
            while (true) {
                int minB2 = minB;
                if (i2 >= 16) {
                    break;
                }
                int r2 = rgbaTexels2[i2 * 4] & 255;
                int distMin = Math.abs(r2 - minR);
                int distMax = Math.abs(r2 - maxR);
                int weight = distMin + distMax == 0 ? 0 : (distMax * 3) / (distMin + distMax);
                weightBits |= ((long) (weight & 3)) << (i2 * 2);
                i2++;
                rgbaTexels2 = rgbaTexels;
                minB = minB2;
                minR = minR;
                maxR = maxR;
            }
            long high65 = ((weightBits & 4294967295L) << 32) | high64;
            int i3 = 0;
            while (i3 < 8) {
                outAstcBlock[outOffset + i3] = (byte) ((low64 >>> (i3 * 8)) & 255);
                outAstcBlock[outOffset + 8 + i3] = (byte) ((high65 >>> (i3 * 8)) & 255);
                i3++;
                maxB = maxB;
            }
        }

        public final void encodeAstc6x6Block(byte[] rgbaTexels36, byte[] outAstcBlock, int outOffset) {
            byte[] rgbaTexels37 = rgbaTexels36;
            Intrinsics.checkNotNullParameter(rgbaTexels37, "rgbaTexels36");
            Intrinsics.checkNotNullParameter(outAstcBlock, "outAstcBlock");
            int minR = 255;
            int maxR = 0;
            int minG = 255;
            int maxG = 0;
            int minB = 255;
            int maxB = 0;
            int minA = 255;
            int maxA = 0;
            for (int i = 0; i < 36; i++) {
                int r = rgbaTexels37[i * 4] & 255;
                int g = rgbaTexels37[(i * 4) + 1] & 255;
                int b = rgbaTexels37[(i * 4) + 2] & 255;
                int a = rgbaTexels37[(i * 4) + 3] & 255;
                if (r < minR) {
                    minR = r;
                }
                if (r > maxR) {
                    maxR = r;
                }
                if (g < minG) {
                    minG = g;
                }
                if (g > maxG) {
                    maxG = g;
                }
                if (b < minB) {
                    minB = b;
                }
                if (b > maxB) {
                    maxB = b;
                }
                if (a < minA) {
                    minA = a;
                }
                if (a > maxA) {
                    maxA = a;
                }
            }
            int e0 = ((minR & 248) << 24) | ((minG & 248) << 16) | ((minB & 248) << 8) | (minA & 248);
            int e1 = ((maxG & 248) << 16) | ((maxR & 248) << 24) | ((maxB & 248) << 8) | (maxA & 248);
            long low64 = ((((long) e0) & 4294967295L) << 13) | 434;
            long low65 = e1;
            long high64 = (low65 & 4294967295L) | (-8070450532247928832L);
            long weightBits = 0;
            int i2 = 0;
            while (true) {
                int minB2 = minB;
                if (i2 >= 36) {
                    break;
                }
                int r2 = rgbaTexels37[i2 * 4] & 255;
                int distMin = Math.abs(r2 - minR);
                int distMax = Math.abs(r2 - maxR);
                int weight = distMin + distMax == 0 ? 0 : (distMax * 3) / (distMin + distMax);
                weightBits |= ((long) (weight & 1)) << (i2 % 32);
                i2++;
                rgbaTexels37 = rgbaTexels36;
                minB = minB2;
                minR = minR;
                maxR = maxR;
            }
            long high65 = ((weightBits & 4294967295L) << 28) | high64;
            int i3 = 0;
            while (i3 < 8) {
                outAstcBlock[outOffset + i3] = (byte) ((low64 >>> (i3 * 8)) & 255);
                outAstcBlock[outOffset + 8 + i3] = (byte) ((high65 >>> (i3 * 8)) & 255);
                i3++;
                maxB = maxB;
                high65 = high65;
            }
        }
    }

    public final byte[] transcodeTexture(byte[] srcBytes, int width, int height, SourceFormat srcFormat, TargetAstcFormat targetFormat) {
        char c;
        byte[] srcBytes2 = srcBytes;
        Intrinsics.checkNotNullParameter(srcBytes2, "srcBytes");
        Intrinsics.checkNotNullParameter(srcFormat, "srcFormat");
        Intrinsics.checkNotNullParameter(targetFormat, "targetFormat");
        int bw = targetFormat.getBlockWidth();
        int bh = targetFormat.getBlockHeight();
        int numBlocksX = ((width + bw) - 1) / bw;
        int numBlocksY = ((height + bh) - 1) / bh;
        int totalAstcBlocks = numBlocksX * numBlocksY;
        byte[] resultAstc = new byte[totalAstcBlocks * 16];
        char c2 = 4;
        int srcBlocksX = (width + 3) / 4;
        int i = (height + 3) / 4;
        int bytesPerS3tcBlock = srcFormat == SourceFormat.DXT1 ? 8 : 16;
        byte[] texels4x4 = TransientBufferPool.INSTANCE.obtain4x4TexelBuffer();
        if (bw == 4 && bh == 4) {
            for (int by = 0; by < numBlocksY; by++) {
                for (int bx = 0; bx < numBlocksX; bx++) {
                    int s3tcBlockIdx = (by * srcBlocksX) + bx;
                    int s3tcOffset = s3tcBlockIdx * bytesPerS3tcBlock;
                    if (s3tcOffset + bytesPerS3tcBlock <= srcBytes2.length) {
                        switch (WhenMappings.$EnumSwitchMapping$0[srcFormat.ordinal()]) {
                            case 1:
                                INSTANCE.decodeDxt1Block(srcBytes2, s3tcOffset, texels4x4);
                                break;
                            case 2:
                                INSTANCE.decodeDxt3Block(srcBytes2, s3tcOffset, texels4x4);
                                break;
                            case 3:
                                INSTANCE.decodeDxt5Block(srcBytes2, s3tcOffset, texels4x4);
                                break;
                        }
                    }
                    int astcOffset = ((by * numBlocksX) + bx) * 16;
                    INSTANCE.encodeAstc4x4Block(texels4x4, resultAstc, astcOffset);
                }
            }
        } else if (bw == 6 && bh == 6) {
            byte[] texels36 = TransientBufferPool.INSTANCE.obtain6x6TexelBuffer();
            int by2 = 0;
            while (by2 < numBlocksY) {
                int bx2 = 0;
                while (bx2 < numBlocksX) {
                    int i2 = 0;
                    while (i2 < 36) {
                        int bw2 = bw;
                        int px = Math.min((bx2 * 6) + (i2 % 6), width - 1);
                        int bh2 = bh;
                        int py = Math.min((by2 * 6) + (i2 / 6), height - 1);
                        int s3tcBx = px / 4;
                        int s3tcBy = py / 4;
                        int s3tcBlockIdx2 = (s3tcBy * srcBlocksX) + s3tcBx;
                        int numBlocksY2 = numBlocksY;
                        int numBlocksY3 = s3tcBlockIdx2 * bytesPerS3tcBlock;
                        int totalAstcBlocks2 = totalAstcBlocks;
                        int srcBlocksX2 = srcBlocksX;
                        if (numBlocksY3 + bytesPerS3tcBlock <= srcBytes2.length) {
                            switch (WhenMappings.$EnumSwitchMapping$0[srcFormat.ordinal()]) {
                                case 1:
                                    INSTANCE.decodeDxt1Block(srcBytes2, numBlocksY3, texels4x4);
                                    break;
                                case 2:
                                    INSTANCE.decodeDxt3Block(srcBytes2, numBlocksY3, texels4x4);
                                    break;
                                case 3:
                                    INSTANCE.decodeDxt5Block(srcBytes2, numBlocksY3, texels4x4);
                                    break;
                            }
                            int inBlockX = px % 4;
                            int inBlockY = py % 4;
                            c = 4;
                            System.arraycopy(texels4x4, ((inBlockY * 4) + inBlockX) * 4, texels36, i2 * 4, 4);
                        } else {
                            c = 4;
                        }
                        i2++;
                        bw = bw2;
                        bh = bh2;
                        numBlocksY = numBlocksY2;
                        totalAstcBlocks = totalAstcBlocks2;
                        srcBlocksX = srcBlocksX2;
                        srcBytes2 = srcBytes;
                    }
                    int bw3 = bw;
                    int astcOffset2 = ((by2 * numBlocksX) + bx2) * 16;
                    INSTANCE.encodeAstc6x6Block(texels36, resultAstc, astcOffset2);
                    bx2++;
                    c2 = 4;
                    bw = bw3;
                    bh = bh;
                    numBlocksY = numBlocksY;
                    srcBytes2 = srcBytes;
                }
                by2++;
                bh = bh;
                srcBytes2 = srcBytes;
            }
            TransientBufferPool.INSTANCE.release6x6TexelBuffer(texels36);
        }
        TransientBufferPool.INSTANCE.release4x4TexelBuffer(texels4x4);
        return resultAstc;
    }
}
