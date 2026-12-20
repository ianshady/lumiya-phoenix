package com.lumiyaviewer.lumiya.openjpeg;

import android.graphics.Bitmap;
import android.opengl.ETC1;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.GLES30;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.GLTexture;
import com.lumiyaviewer.lumiya.render.TextureMemoryTracker;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.glres.textures.MipmapPolicy;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OpenJPEG.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000\u008c\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0007\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0011\n\u0002\u0010\u0011\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0003\n\u0002\u0010\u0014\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0005\n\u0002\b\u0017\u0018\u0000 r2\u00020\u0001:\u0002rsB7\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003¢\u0006\u0002\u0010\tB)\b\u0016\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\u0006\u0010\f\u001a\u00020\u0003\u0012\u0006\u0010\r\u001a\u00020\u0003\u0012\u0006\u0010\u000e\u001a\u00020\u000f¢\u0006\u0002\u0010\u0010B)\b\u0016\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\u0006\u0010\u0011\u001a\u00020\u0012\u0012\u0006\u0010\u0013\u001a\u00020\u0014\u0012\u0006\u0010\u0015\u001a\u00020\u000f¢\u0006\u0002\u0010\u0016B?\b\u0016\u0012\u0006\u0010\u0017\u001a\u00020\u0018\u0012\u0006\u0010\u0013\u001a\u00020\u0014\u0012\u0006\u0010\u0019\u001a\u00020\u000f\u0012\u0006\u0010\u001a\u001a\u00020\u000f\u0012\u0006\u0010\u001b\u001a\u00020\u001c\u0012\u0006\u0010\u001d\u001a\u00020\u001c\u0012\u0006\u0010\u001e\u001a\u00020\u000f¢\u0006\u0002\u0010\u001fJ\u0006\u0010*\u001a\u00020\u000fJ\u000e\u0010+\u001a\u00020,2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010-\u001a\u00020,2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010.\u001a\u00020,2\u0006\u0010\n\u001a\u00020\u000bJ\u0006\u0010/\u001a\u00020\u0003J\b\u00100\u001a\u00020\u0003H\u0016J\u000e\u00101\u001a\u00020\u00032\u0006\u00102\u001a\u00020\u0003J;\u00103\u001a\u0004\u0018\u00010)2\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u00032\u0006\u00107\u001a\u00020\u00032\u0006\u00108\u001a\u00020\u00032\u0006\u00109\u001a\u00020\u0003H\u0082 J\u0013\u0010:\u001a\u0004\u0018\u00010)2\u0006\u00104\u001a\u00020\u0003H\u0082 Jf\u0010;\u001a\u00020,2\u0006\u0010<\u001a\u00020)2\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u000e\u0010=\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010)0>2\u0006\u0010?\u001a\u00020@2\u0006\u0010A\u001a\u00020@2\u0006\u0010B\u001a\u00020@2\u0006\u0010C\u001a\u00020D2\u0006\u00106\u001a\u00020\u00032\u0006\u00107\u001a\u00020\u0003H\u0082 ¢\u0006\u0002\u0010EJ\u0016\u0010F\u001a\u00020,2\u0006\u0010G\u001a\u00020\u00002\u0006\u0010H\u001a\u00020\u000fJ;\u0010I\u001a\u0004\u0018\u00010)2\u0006\u0010J\u001a\u00020K2\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u0010H\u001a\u00020\u000f2\u0006\u00106\u001a\u00020\u00032\u0006\u00107\u001a\u00020\u0003H\u0082 J;\u0010L\u001a\u0004\u0018\u00010)2\u0006\u0010M\u001a\u00020N2\u0006\u0010H\u001a\u00020\u000f2\u0006\u0010O\u001a\u00020\u000f2\u0006\u0010P\u001a\u00020\u001c2\u0006\u0010Q\u001a\u00020\u001c2\u0006\u0010R\u001a\u00020\u000fH\u0082 J\u001e\u0010S\u001a\u00020,2\u0006\u0010G\u001a\u00020\u00002\u0006\u00104\u001a\u00020\u00032\u0006\u0010H\u001a\u00020\u000fJq\u0010T\u001a\u00020,2\u0006\u0010<\u001a\u00020)2\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u00032\u0006\u0010U\u001a\u00020)2\u0006\u00107\u001a\u00020\u00032\u0006\u00108\u001a\u00020\u00032\u0006\u00109\u001a\u00020\u00032\u0006\u0010V\u001a\u00020\u00032\u0006\u0010H\u001a\u00020\u000f2\u0006\u0010O\u001a\u00020\u000f2\u0006\u0010R\u001a\u00020\u000f2\u0006\u0010W\u001a\u00020\u000fH\u0082 J&\u0010X\u001a\u00020,2\u0006\u0010G\u001a\u00020\u00002\u0006\u00104\u001a\u00020\u00032\u0006\u0010H\u001a\u00020\u000f2\u0006\u0010O\u001a\u00020\u000fJ\b\u0010Y\u001a\u00020,H\u0004J\n\u0010Z\u001a\u0004\u0018\u00010[H\u0016J\u0010\u0010\\\u001a\u00020]2\u0006\u00104\u001a\u00020\u0003H\u0016J\u0006\u0010^\u001a\u00020[J\n\u0010_\u001a\u0004\u0018\u00010)H\u0016J\b\u0010`\u001a\u00020\u0003H\u0016J\u0006\u0010a\u001a\u00020\u0003J\b\u0010b\u001a\u00020\u0003H\u0016J\u0010\u0010c\u001a\u00020\u00032\u0006\u00104\u001a\u00020\u0003H\u0016J\b\u0010d\u001a\u00020\u0003H\u0016J\u0006\u0010e\u001a\u00020\u000fJ\u001e\u0010f\u001a\u00020,2\u0006\u0010g\u001a\u00020\u00032\u0006\u0010?\u001a\u00020@2\u0006\u0010h\u001a\u00020\u0003J\u0013\u0010i\u001a\u0004\u0018\u00010)2\u0006\u0010J\u001a\u00020KH\u0082 J\u0011\u0010j\u001a\u00020,2\u0006\u0010<\u001a\u00020)H\u0082 J\u0016\u0010k\u001a\u00020,2\u0006\u0010l\u001a\u00020\u00032\u0006\u0010m\u001a\u00020]JA\u0010n\u001a\u00020,2\u0006\u0010<\u001a\u00020)2\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u00032\u0006\u00107\u001a\u00020\u00032\u0006\u00108\u001a\u00020\u00032\u0006\u0010o\u001a\u00020]H\u0082 J9\u0010p\u001a\u00020\u00032\u0006\u0010J\u001a\u00020K2\u0006\u0010<\u001a\u00020)2\u0006\u00104\u001a\u00020\u00032\u0006\u00105\u001a\u00020\u00032\u0006\u00106\u001a\u00020\u00032\u0006\u00107\u001a\u00020\u0003H\u0082 J\u0019\u0010q\u001a\u00020,2\u0006\u0010<\u001a\u00020)2\u0006\u0010J\u001a\u00020KH\u0082 R\u0012\u0010 \u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010!\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020$X\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010&\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010'\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0010\u0010(\u001a\u0004\u0018\u00010)X\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006t"}, d2 = {"Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "Lcom/lumiyaviewer/lumiya/render/GLTexture;", "width", "", "height", "numComponents", "bytesPerPixel", "numExtraComponents", "flags", "(IIIIII)V", "file", "Ljava/io/File;", "maxWidth", "maxHeight", "asPrim", "", "(Ljava/io/File;IIZ)V", "textureClass", "Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;", "imageFormat", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat;", "scalePrim", "(Ljava/io/File;Lcom/lumiyaviewer/lumiya/render/tex/TextureClass;Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat;Z)V", "inputStream", "Ljava/io/InputStream;", "flipVertical", "flipHorizontal", "scaleX", "", "scaleY", "premultiplyAlpha", "(Ljava/io/InputStream;Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat;ZZFFZ)V", "bytes_per_pixel", "error_code", "mmapped", "mmappedAddr", "", "mmappedSize", "num_components", "num_extra_components", "rawBuffer", "Ljava/nio/ByteBuffer;", "CompressETC1", "SaveJPEG2K", "", "SaveRaw", "SaveToFile", "SetAsImmutableTexture", "SetAsTexture", "SetAsTextureTarget", TypedValues.AttributesType.S_TARGET, "allocateNew", "i", "i2", "i3", "i4", "i5", "i6", "allocateRaw", "bakeTerrainRaw", "byteBuffer", "byteBufferArr", "", "ints", "", "ints2", "ints3", "floats", "", "(Ljava/nio/ByteBuffer;II[Ljava/nio/ByteBuffer;[I[I[I[FII)V", "blendAlpha", "other", "z", "decompress", "str", "", "decompressTGA", "bytes", "", "z2", "f", "f2", "z3", "draw", "drawBuf", "byteBuffer2", "i7", "z4", "drawBump", "finalize", "getAsBitmap", "Landroid/graphics/Bitmap;", "getByte", "", "getExtraAsBitmap", "getExtraComponentsBuffer", "getHeight", "getLoadedSize", "getNumComponents", "getRGB", "getWidth", "hasAlphaLayer", "putPixelRow", "row", "count", "readRaw", "release", "setComponent", "component", VrSettingsProviderContract.SETTING_VALUE_KEY, "setComponentBuf", "b", "writeJPEG2K", "writeRaw", "Companion", "ImageFormat", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OpenJPEG implements GLTexture {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int ETC1_BYTES_PER_PIXEL = 888;
    public int bytes_per_pixel;
    public int error_code;
    public int height;
    private boolean mmapped;
    private long mmappedAddr;
    private long mmappedSize;
    public int num_components;
    public int num_extra_components;
    private ByteBuffer rawBuffer;
    public int width;

    /* JADX INFO: compiled from: OpenJPEG.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ImageFormat.values().length];
            try {
                iArr[ImageFormat.JPEG2000.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[ImageFormat.Raw.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[ImageFormat.TGA.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private final native ByteBuffer allocateNew(int i, int i2, int i3, int i4, int i5, int i6);

    private final native ByteBuffer allocateRaw(int i);

    @JvmStatic
    public static final native void applyFlexibleMorph(ByteBuffer byteBuffer, ByteBuffer byteBuffer2, int i, float[] fArr);

    @JvmStatic
    public static final native void applyMeshMorph(float f, ByteBuffer byteBuffer, ByteBuffer byteBuffer2, int i, ByteBuffer byteBuffer3, ByteBuffer byteBuffer4, ByteBuffer byteBuffer5, int i2, int i3, int i4, ByteBuffer byteBuffer6);

    @JvmStatic
    public static final native void applyMorphingTransform(int i, ByteBuffer byteBuffer, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int[] iArr, float[] fArr);

    @JvmStatic
    public static final native void applyRiggedMeshMorph(ByteBuffer byteBuffer, int i, float[] fArr, float[] fArr2, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int i2);

    @JvmStatic
    public static final OpenJPEG bakeTerrain(int i, int i2, OpenJPEG[] openJPEGArr, float[] fArr, int i3, int i4) {
        return INSTANCE.bakeTerrain(i, i2, openJPEGArr, fArr, i3, i4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final native void bakeTerrainRaw(ByteBuffer byteBuffer, int i, int i2, ByteBuffer[] byteBufferArr, int[] ints, int[] ints2, int[] ints3, float[] floats, int i3, int i4);

    @JvmStatic
    public static final native void calcFlexiSections(float[] fArr, int i, float[] fArr2, float[] fArr3, int i2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, boolean z);

    @JvmStatic
    public static final native int checkFrustrumOcclusion(float[] fArr, float[] fArr2, float f, float f2, float f3);

    private final native ByteBuffer decompress(String str, int i, int i2, boolean z, int i3, int i4);

    private final native ByteBuffer decompressTGA(byte[] bytes, boolean z, boolean z2, float f, float f2, boolean z3);

    private final native void drawBuf(ByteBuffer byteBuffer, int i, int i2, int i3, ByteBuffer byteBuffer2, int i4, int i5, int i6, int i7, boolean z, boolean z2, boolean z3, boolean z4);

    @JvmStatic
    public static final native int getFlexiDataSize(int i);

    @JvmStatic
    public static final native void meshPrepareInfluenceBuffer(ByteBuffer byteBuffer, int i, ByteBuffer byteBuffer2, int i2);

    @JvmStatic
    public static final native void meshPrepareSeparateInfluenceBuffer(ByteBuffer byteBuffer, int i, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int i2);

    private final native ByteBuffer readRaw(String str);

    private final native void release(ByteBuffer byteBuffer);

    private final native void setComponentBuf(ByteBuffer byteBuffer, int i, int i2, int i3, int i4, int i5, byte b);

    private final native int writeJPEG2K(String str, ByteBuffer byteBuffer, int i, int i2, int i3, int i4);

    private final native void writeRaw(ByteBuffer byteBuffer, String str);

    /* JADX INFO: compiled from: OpenJPEG.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u0000 \u00062\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0006B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat;", "", "(Ljava/lang/String;I)V", "Raw", "JPEG2000", "TGA", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ImageFormat {
        Raw,
        JPEG2000,
        TGA;

        private static final /* synthetic */ ImageFormat[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<ImageFormat> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final ImageFormat[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: OpenJPEG.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat;", "()[Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$ImageFormat;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ImageFormat[] valuesCustom() {
                Collection $this$toTypedArray$iv = ImageFormat.getEntries();
                return (ImageFormat[]) $this$toTypedArray$iv.toArray(new ImageFormat[0]);
            }
        }
    }

    public OpenJPEG(int width, int height, int numComponents, int bytesPerPixel, int numExtraComponents, int flags) throws OutOfMemoryError {
        this.width = width;
        this.height = height;
        this.num_components = numComponents;
        this.num_extra_components = numExtraComponents;
        this.bytes_per_pixel = bytesPerPixel;
        ByteBuffer byteBufferAllocateNew = allocateNew(width, height, numComponents, bytesPerPixel, numExtraComponents, flags);
        if (byteBufferAllocateNew == null) {
            throw new OutOfMemoryError("allocateNew() returned NULL");
        }
        this.rawBuffer = byteBufferAllocateNew;
        ByteBuffer byteBuffer = this.rawBuffer;
        Intrinsics.checkNotNull(byteBuffer);
        TextureMemoryTracker.allocOpenJpegMemory(byteBuffer.capacity(), this.mmapped);
    }

    public OpenJPEG(File file, int maxWidth, int maxHeight, boolean asPrim) throws IOException {
        if (file == null) {
            throw new IOException("Null source file");
        }
        String absolutePath = file.getAbsolutePath();
        Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
        ByteBuffer byteBufferDecompress = decompress(absolutePath, 0, 0, asPrim, maxWidth, maxHeight);
        if (byteBufferDecompress == null) {
            throw new IOException("Failed to decompress texture (" + this.error_code + ") " + file.getAbsolutePath());
        }
        this.rawBuffer = byteBufferDecompress;
        ByteBuffer byteBuffer = this.rawBuffer;
        Intrinsics.checkNotNull(byteBuffer);
        TextureMemoryTracker.allocOpenJpegMemory(byteBuffer.capacity(), this.mmapped);
    }

    public OpenJPEG(File file, TextureClass textureClass, ImageFormat imageFormat, boolean scalePrim) throws IOException {
        Intrinsics.checkNotNullParameter(textureClass, "textureClass");
        Intrinsics.checkNotNullParameter(imageFormat, "imageFormat");
        if (file == null) {
            throw new IOException("Null source file");
        }
        Debug.Log("OpenJPEG: decompressing " + file.getName() + " class " + textureClass + " format " + imageFormat);
        boolean applyScale = textureClass == TextureClass.Prim && !scalePrim;
        switch (WhenMappings.$EnumSwitchMapping$0[imageFormat.ordinal()]) {
            case 1:
                String absolutePath = file.getAbsolutePath();
                Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
                ByteBuffer byteBufferDecompress = decompress(absolutePath, applyScale ? 1 : 0, applyScale ? 6 : 0, textureClass == TextureClass.Prim, 0, 0);
                if (byteBufferDecompress == null) {
                    throw new IOException("Failed to decompress texture (" + this.error_code + ") " + file.getAbsolutePath());
                }
                this.rawBuffer = byteBufferDecompress;
                break;
            case 2:
                String absolutePath2 = file.getAbsolutePath();
                Intrinsics.checkNotNullExpressionValue(absolutePath2, "getAbsolutePath(...)");
                ByteBuffer raw = readRaw(absolutePath2);
                if (raw == null) {
                    throw new IOException("Failed to read raw texture " + file.getAbsolutePath());
                }
                this.rawBuffer = raw;
                break;
            case 3:
                throw new IOException("TGA not supported for non-asset files");
        }
        ByteBuffer byteBuffer = this.rawBuffer;
        Intrinsics.checkNotNull(byteBuffer);
        TextureMemoryTracker.allocOpenJpegMemory(byteBuffer.capacity(), this.mmapped);
    }

    public OpenJPEG(InputStream inputStream, ImageFormat imageFormat, boolean flipVertical, boolean flipHorizontal, float scaleX, float scaleY, boolean premultiplyAlpha) throws IOException {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        Intrinsics.checkNotNullParameter(imageFormat, "imageFormat");
        if (imageFormat != ImageFormat.TGA) {
            throw new IOException("Unsupported format for image stream.");
        }
        byte[] bytes = new byte[inputStream.available()];
        inputStream.read(bytes);
        ByteBuffer byteBufferDecompressTGA = decompressTGA(bytes, flipVertical, flipHorizontal, scaleX, scaleY, premultiplyAlpha);
        if (byteBufferDecompressTGA == null) {
            throw new IOException("Failed to decompress TGA texture.");
        }
        this.rawBuffer = byteBufferDecompressTGA;
        ByteBuffer byteBuffer = this.rawBuffer;
        Intrinsics.checkNotNull(byteBuffer);
        TextureMemoryTracker.allocOpenJpegMemory(byteBuffer.capacity(), this.mmapped);
    }

    public final boolean CompressETC1() throws IOException {
        ByteBuffer buf = this.rawBuffer;
        if (buf == null || this.num_components != 3 || this.num_extra_components != 0 || (this.bytes_per_pixel != 2 && this.bytes_per_pixel != 3)) {
            return false;
        }
        int encodedDataSize = ETC1.getEncodedDataSize(this.width, this.height);
        ByteBuffer allocateRaw = allocateRaw(encodedDataSize);
        if (allocateRaw == null) {
            throw new IOException("Out of memory for " + encodedDataSize + " allocation");
        }
        ETC1.encodeImage(buf, this.width, this.height, this.bytes_per_pixel, this.width * this.bytes_per_pixel, allocateRaw);
        TextureMemoryTracker.releaseOpenJpegMemory(buf.capacity(), this.mmapped);
        release(buf);
        this.rawBuffer = allocateRaw;
        TextureMemoryTracker.allocOpenJpegMemory(allocateRaw.capacity(), this.mmapped);
        this.bytes_per_pixel = ETC1_BYTES_PER_PIXEL;
        return true;
    }

    public final void SaveJPEG2K(File file) throws IOException {
        Intrinsics.checkNotNullParameter(file, "file");
        ByteBuffer buf = this.rawBuffer;
        if (buf == null) {
            return;
        }
        String absolutePath = file.getAbsolutePath();
        Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
        if (writeJPEG2K(absolutePath, buf, this.width, this.height, this.num_components, this.num_extra_components) != 0) {
            throw new IOException("Failed to save JPEG2k to " + file.getAbsolutePath());
        }
    }

    public final void SaveRaw(File file) {
        Intrinsics.checkNotNullParameter(file, "file");
        ByteBuffer it = this.rawBuffer;
        if (it != null) {
            String absolutePath = file.getAbsolutePath();
            Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
            writeRaw(it, absolutePath);
        }
    }

    public final void SaveToFile(File file) {
        Intrinsics.checkNotNullParameter(file, "file");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file, false);
            try {
                FileOutputStream fos = fileOutputStream;
                fos.getChannel().write(this.rawBuffer);
                CloseableKt.closeFinally(fileOutputStream, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(fileOutputStream, th);
                    throw th2;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------
    // BUILD 50 FIX (dome-alpha-audit.md candidate 1; a deliberate
    // deviation from the original at Nessa's direction -- the
    // fall-through fixed here is original smali, verified): the
    // upload format switches below used to handle component counts
    // 1, 3 and 4 only. Any other count fell into a default that used
    // the raw component count itself as the GL format enum
    // (format = this.num_components) -- an invalid value, so
    // glTexImage2D failed, nothing checked glGetError, no image was
    // ever allocated, and the texture sampled as (0,0,0,1): solid
    // black under any tint. That is the club domes' fault: textures
    // whose channel count the classification accepts (hasAlphaLayer
    // takes >= 4) but the upload could not store. The mapping is
    // now TOTAL: every count maps to a valid GL format.
    //
    // Decoded-buffer layout (the reason a format-only change is not
    // enough for counts > 4): the main region of rawBuffer is
    // INTERLEAVED, one pixel's components contiguous, stride =
    // num_components bytes per pixel at one byte per component --
    // getAsBitmap() reads pixel (x,y) at (y*width+x)*num_components
    // with alpha at +3, putPixelRow() writes rows at
    // width*num_components stride, getRGB() reads a pixel's first
    // three bytes at consecutive offsets. Components beyond the
    // main four therefore cannot be handed to GL as-is (a GL_RGBA
    // read would stride 4 over a 5+-byte pixel and skew); they are
    // repacked at upload time by repackFirstFourToRGBA(). The
    // num_extra_components tail region (getExtraComponentsBuffer,
    // offset width*height*num_components) is a separate planar area
    // and is not part of the main region the repack reads. The
    // native decoder is not touched.
    // ------------------------------------------------------------------

    /**
     * The mutable-upload GL format for a decoded component count:
     * 1 → GL_ALPHA (6406), 2 → GL_LUMINANCE_ALPHA (6410),
     * 3 → GL_RGB (6407), 4 and every count above → GL_RGBA (6408).
     * Counts 1/3/4 return exactly what the pre-fix switches returned;
     * the mapping is total, so no count can reach GL as a raw number.
     */
    public static int uploadFormatForComponents(int numComponents) {
        switch (numComponents) {
            case 1:
                return 6406;
            case 2:
                return 6410;
            case 3:
                return 6407;
            default:
                return 6408;
        }
    }

    /**
     * Repack the first four components of each pixel of an
     * interleaved decoded buffer (stride numComponents bytes per
     * pixel, one byte per component) into a tightly packed RGBA
     * buffer of width*height*4 bytes, position 0, ready for upload.
     * Returns src unchanged when no repack applies (count <= 4 or
     * degenerate input); a short source is zero-padded rather than
     * read past its end.
     */
    public static ByteBuffer repackFirstFourToRGBA(ByteBuffer src, int width, int height, int numComponents) {
        if (src == null || numComponents <= 4 || width <= 0 || height <= 0) {
            return src;
        }
        int pixels = width * height;
        ByteBuffer in = src.duplicate();
        in.clear();
        int avail = Math.min(in.remaining(), pixels * numComponents);
        byte[] inBytes = new byte[avail];
        in.get(inBytes);
        byte[] outBytes = new byte[pixels * 4];
        for (int p = 0; p < pixels; p++) {
            int s = p * numComponents;
            int d = p * 4;
            for (int k = 0; k < 4; k++) {
                int idx = s + k;
                outBytes[d + k] = idx < avail ? inBytes[idx] : (byte) 0;
            }
        }
        ByteBuffer out = ByteBuffer.allocateDirect(outBytes.length);
        out.put(outBytes);
        out.flip();
        return out;
    }

    /**
     * BUILD 9.29: whether the decoded buffer holds ETC1-
     * compressed data (CompressETC1 ran). Compressed textures
     * cannot glGenerateMipmap and stay single-level; see
     * MipmapPolicy.
     */
    public final boolean isETC1Compressed() {
        return this.bytes_per_pixel == ETC1_BYTES_PER_PIXEL;
    }

    /**
     * BUILD 9.47: copy of the decoded RGBA8 pixels for the
     * ETC2 alpha encoder, or null when this image is not
     * plain 4-component RGBA8 (ETC1 blocks, extra
     * components, other component counts, short buffer).
     * The decoded buffer itself is never modified: the
     * alpha-mask histogram and every non-ES3 upload keep
     * reading the source pixels exactly as before.
     */
    public final byte[] rgbaPixelsCopy() {
        ByteBuffer buf = this.rawBuffer;
        if (buf == null || this.num_components != 4
                || this.num_extra_components != 0
                || this.bytes_per_pixel != 4
                || this.width <= 0 || this.height <= 0) {
            return null;
        }
        int size = this.width * this.height * 4;
        if (buf.capacity() < size) {
            return null;
        }
        byte[] out = new byte[size];
        ByteBuffer in = buf.duplicate();
        in.clear();
        in.get(out);
        return out;
    }

    /* BUILD 9.30: cached Firestorm alpha-mask histogram
     * verdict for this decoded image; -1 unknown, else
     * AlphaMaskPolicy verdict bits (BUILD 9.34 adds the
     * all-255-alpha bit). Computed once from the
     * interleaved raw buffer (alpha at +1 for 2-component,
     * +3 for 4+; 1- and 3-component images have no alpha
     * channel to mask). ETC1-compressed buffers hold
     * compressed blocks, not pixels, and never qualify.
     * See AlphaMaskPolicy. */
    private volatile int alphaVerdict = -1;

    private int alphaVerdict() {
        int verdict = this.alphaVerdict;
        if (verdict >= 0) {
            return verdict;
        }
        int result = 0;
        if (!isETC1Compressed() && this.rawBuffer != null
                && (this.num_components == 2 || this.num_components >= 4)) {
            int alphaOffset = this.num_components == 2 ? 1 : 3;
            result = com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy
                    .analyzeAlpha(this.rawBuffer, this.width, this.height,
                            alphaOffset, this.num_components);
        }
        this.alphaVerdict = result;
        return result;
    }

    public final boolean isAlphaMask() {
        return (alphaVerdict()
                & com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy.ALPHA_MASK) != 0;
    }

    /* BUILD 9.34: alpha channel present but 255 at every
     * texel -- no transparency information (skin/bake). */
    public final boolean isAlphaOpaque() {
        return (alphaVerdict()
                & com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy.ALPHA_OPAQUE) != 0;
    }

    public final int SetAsImmutableTexture() {
        int internalFormat;
        int format;
        ByteBuffer buf = this.rawBuffer;
        if (buf != null) {
            if (this.bytes_per_pixel == ETC1_BYTES_PER_PIXEL) {
                // BUILD 9.29: ETC1 (stored as ETC2) cannot
                // generate mipmaps from compressed data; the
                // single level and the caller's non-mipmap
                // filter stand exactly as before.
                GLES30.glTexStorage2D(LegacyGlesBackend.GL_TEXTURE_2D, 1, 37492, this.width, this.height);
                GLES30.glCompressedTexSubImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, 0, 0, this.width, this.height, 37492, buf.capacity(), buf);
            } else {
                int type = 5121;
                ByteBuffer uploadBuf = buf;
                switch (this.num_components) {
                    case 1:
                        internalFormat = 33321;
                        format = 6403;
                        break;
                    case 2:
                        return SetAsTexture();
                    case 3:
                        internalFormat = this.bytes_per_pixel == 2 ? 36194 : 32849;
                        format = 6407;
                        if (this.bytes_per_pixel == 2) {
                            type = 33635;
                        }
                        break;
                    case 4:
                        internalFormat = 32856;
                        format = 6408;
                        break;
                    default:
                        // BUILD 50 FIX: counts >= 5 (and any other
                        // unhandled count) upload as RGBA from the
                        // repacked buffer instead of falling through
                        // to the mutable path's once-invalid format.
                        internalFormat = 32856;
                        format = 6408;
                        uploadBuf = repackFirstFourToRGBA(buf, this.width, this.height, this.num_components);
                        break;
                }
                int finalType = (this.bytes_per_pixel == 2 && this.num_components == 3) ? 33635 : type;
                // BUILD 9.29: allocate the FULL mip chain, not
                // the single level that made generation
                // impossible. This path only runs in an ES3
                // context (GLLoadedTexture gates on hasGL30), so
                // NPOT chains are legal; the caller issues
                // glGenerateMipmap after the base-level upload.
                // The 2-component fallback above returns through
                // the mutable path, where the same caller-side
                // generate applies.
                int levels = MipmapPolicy.storageLevels(this.width, this.height, false, true);
                GLES30.glTexStorage2D(LegacyGlesBackend.GL_TEXTURE_2D, levels, internalFormat, this.width, this.height);
                GLES30.glTexSubImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, 0, 0, this.width, this.height, format, finalType, uploadBuf);
                if (this.num_components == 1) {
                    GLES30.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 36418, 1);
                    GLES30.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 36419, 1);
                    GLES30.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 36420, 1);
                    GLES30.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 36421, 6403);
                }
            }
        }
        int internalFormat2 = getLoadedSize();
        return internalFormat2;
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public int SetAsTexture() {
        int format;
        ByteBuffer buf = this.rawBuffer;
        if (buf != null) {
            if (this.bytes_per_pixel == ETC1_BYTES_PER_PIXEL) {
                GLES10.glCompressedTexImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, 36196, this.width, this.height, 0, buf.capacity(), buf);
            } else {
                // BUILD 50 FIX: the total mapping replaces the
                // switch whose default used the raw component count
                // as the GL format (invalid; silent black). Counts
                // 1/3/4 map to exactly the pre-fix values; 2 is
                // GL_LUMINANCE_ALPHA (the interleaved (L,A) pixel
                // pairs are already in that layout); counts >= 5
                // upload the repacked RGBA buffer.
                format = uploadFormatForComponents(this.num_components);
                ByteBuffer uploadBuf = this.num_components > 4
                        ? repackFirstFourToRGBA(buf, this.width, this.height, this.num_components)
                        : buf;
                int type = (this.bytes_per_pixel == 2 && this.num_components == 3) ? 33635 : 5121;
                GLES10.glTexImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, format, this.width, this.height, 0, format, type, uploadBuf);
            }
        }
        return getLoadedSize();
    }

    public final int SetAsTextureTarget(int target) {
        int format;
        ByteBuffer buf = this.rawBuffer;
        if (buf == null) {
            return 0;
        }
        if (this.bytes_per_pixel == ETC1_BYTES_PER_PIXEL) {
            int capacity = buf.capacity();
            GLES20.glCompressedTexImage2D(target, 0, 36196, this.width, this.height, 0, capacity, buf);
            return capacity;
        }
        // BUILD 50 FIX: same total mapping as SetAsTexture -- this
        // switch carried the identical raw-count default.
        format = uploadFormatForComponents(this.num_components);
        ByteBuffer uploadBuf = this.num_components > 4
                ? repackFirstFourToRGBA(buf, this.width, this.height, this.num_components)
                : buf;
        int type = (this.bytes_per_pixel == 2 && this.num_components == 3) ? 33635 : 5121;
        GLES20.glTexImage2D(target, 0, format, this.width, this.height, 0, format, type, uploadBuf);
        return this.width * this.height * this.bytes_per_pixel;
    }

    public final void blendAlpha(OpenJPEG other, boolean z) {
        ByteBuffer otherBuf;
        Intrinsics.checkNotNullParameter(other, "other");
        ByteBuffer myBuf = this.rawBuffer;
        if (myBuf == null || (otherBuf = other.rawBuffer) == null || this.num_components < 4 || other.num_components < 4) {
            return;
        }
        drawBuf(myBuf, this.width, this.height, this.num_components, otherBuf, other.width, other.height, other.num_components, 0, false, true, z, false);
    }

    public final void draw(OpenJPEG other, int i, boolean z) {
        ByteBuffer otherBuf;
        Intrinsics.checkNotNullParameter(other, "other");
        ByteBuffer myBuf = this.rawBuffer;
        if (myBuf == null || (otherBuf = other.rawBuffer) == null) {
            return;
        }
        drawBuf(myBuf, this.width, this.height, this.num_components, otherBuf, other.width, other.height, other.num_components, i, z, false, false, false);
    }

    public final void drawBump(OpenJPEG other, int i, boolean z, boolean z2) {
        ByteBuffer otherBuf;
        Intrinsics.checkNotNullParameter(other, "other");
        ByteBuffer myBuf = this.rawBuffer;
        if (myBuf == null || (otherBuf = other.rawBuffer) == null || this.num_extra_components < 1 || other.num_components < 4) {
            return;
        }
        drawBuf(myBuf, this.width, this.height, this.num_components, otherBuf, other.width, other.height, other.num_components, 0, false, false, z2, true);
    }

    protected final void finalize() throws Throwable {
        ByteBuffer buf = this.rawBuffer;
        if (buf != null) {
            TextureMemoryTracker.releaseOpenJpegMemory(buf.capacity(), this.mmapped);
            release(buf);
            this.rawBuffer = null;
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public Bitmap getAsBitmap() {
        int pixel;
        Bitmap createBitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888);
        if (createBitmap == null) {
            return null;
        }
        int i = this.height;
        for (int j = 0; j < i; j++) {
            int i2 = this.width;
            for (int k = 0; k < i2; k++) {
                if (this.num_components == 1) {
                    int v = getByte(((this.width * j) + k) * this.num_components) & 255;
                    pixel = (v << 16) | v | ViewCompat.MEASURED_STATE_MASK | (v << 8);
                } else {
                    int offset = ((this.width * j) + k) * this.num_components;
                    int alpha = this.num_components >= 4 ? getByte(offset + 3) & 255 : 255;
                    pixel = (alpha << 24) | ((getByte(offset) & 255) << 16) | ((getByte(offset + 1) & 255) << 8) | (255 & getByte(offset + 2));
                }
                createBitmap.setPixel(k, (this.height - 1) - j, pixel);
            }
        }
        return createBitmap;
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public byte getByte(int i) {
        ByteBuffer byteBuffer = this.rawBuffer;
        if (byteBuffer != null) {
            return byteBuffer.get(i);
        }
        return (byte) 0;
    }

    public final Bitmap getExtraAsBitmap() {
        int v;
        Bitmap createBitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(createBitmap, "createBitmap(...)");
        int i = this.height;
        for (int j = 0; j < i; j++) {
            int i2 = this.width;
            for (int k = 0; k < i2; k++) {
                if (this.num_extra_components == 1) {
                    int v2 = getByte((this.width * this.height * this.num_components) + (this.width * j) + k) & 255;
                    v = (v2 << 16) | v2 | ViewCompat.MEASURED_STATE_MASK | (v2 << 8);
                } else {
                    v = 0;
                }
                createBitmap.setPixel(k, (this.height - 1) - j, v);
            }
        }
        return createBitmap;
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public ByteBuffer getExtraComponentsBuffer() {
        ByteBuffer buf;
        if (this.num_extra_components == 0 || (buf = this.rawBuffer) == null) {
            return null;
        }
        ByteBuffer asReadOnly = buf.asReadOnlyBuffer();
        int pos = this.width * this.height * this.num_components;
        boolean z = false;
        if (pos >= 0 && pos <= asReadOnly.limit()) {
            z = true;
        }
        if (!z) {
            return null;
        }
        asReadOnly.position(pos);
        return asReadOnly;
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public int getHeight() {
        return this.height;
    }

    public final int getLoadedSize() {
        ByteBuffer buf = this.rawBuffer;
        if (buf == null) {
            return 0;
        }
        if (this.bytes_per_pixel == ETC1_BYTES_PER_PIXEL) {
            return buf.capacity();
        }
        return (this.bytes_per_pixel == 3 && this.num_components == 3) ? this.width * this.height * (this.bytes_per_pixel + 1) : this.width * this.height * this.bytes_per_pixel;
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    /* JADX INFO: renamed from: getNumComponents, reason: from getter */
    public int getNumComponents() {
        return this.num_components;
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public int getRGB(int i) {
        ByteBuffer buf = this.rawBuffer;
        if (buf == null) {
            return 0;
        }
        return ((buf.get(i) << 16) & 16711680) | ((buf.get(i + 1) << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (buf.get(i + 2) & 255);
    }

    @Override // com.lumiyaviewer.lumiya.render.GLTexture
    public int getWidth() {
        return this.width;
    }

    public final boolean hasAlphaLayer() {
        /* BUILD 9.79: 2-component (luminance+alpha) has an
         * alpha layer -- Firestorm pools 2-component
         * textures as alpha (getPoolTypeFromTE). Before
         * this a 2-component SHEER texture (histogram not
         * mask-qualified) classified opaque and its alpha
         * was ignored in pass 1, drawing transparent-texel
         * RGB solid. The verdict offsets were already
         * correct for 2-component (alpha at +1, stride 2
         * in alphaVerdict()); only this component test
         * excluded it. ETC1 never encodes 2-component, so
         * the ETC1 guard is unchanged. */
        return this.bytes_per_pixel != ETC1_BYTES_PER_PIXEL && (this.num_components >= 4 || this.num_components == 1 || this.num_components == 2);
    }

    public final void putPixelRow(int row, int[] ints, int count) {
        Intrinsics.checkNotNullParameter(ints, "ints");
        ByteBuffer buf = this.rawBuffer;
        if (buf == null) {
            return;
        }
        int pos = this.width * this.num_components * row;
        if (this.num_components == 3) {
            int i = 0;
            while (i < count) {
                int px = ints[i];
                int pos2 = pos + 1;
                buf.put(pos, (byte) (px >> 16));
                int pos3 = pos2 + 1;
                buf.put(pos2, (byte) (px >> 8));
                buf.put(pos3, (byte) px);
                i++;
                pos = pos3 + 1;
            }
            return;
        }
        int i2 = this.num_components;
        if (i2 == 4) {
            for (int i3 = 0; i3 < count; i3++) {
                int px2 = ints[i3];
                int pos4 = pos + 1;
                buf.put(pos, (byte) (px2 >> 16));
                int pos5 = pos4 + 1;
                buf.put(pos4, (byte) (px2 >> 8));
                int pos6 = pos5 + 1;
                buf.put(pos5, (byte) px2);
                pos = pos6 + 1;
                buf.put(pos6, (byte) (px2 >> 24));
            }
        }
    }

    public final void setComponent(int component, byte value) {
        ByteBuffer it = this.rawBuffer;
        if (it != null) {
            setComponentBuf(it, this.width, this.height, this.num_components, this.num_extra_components, component, value);
        }
    }

    /* JADX INFO: compiled from: OpenJPEG.kt */
    @Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\t\n\u0002\u0010\u0015\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J)\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\fH\u0087 Jc\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0011\u001a\u00020\b2\u0006\u0010\u0012\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u00042\b\u0010\u0016\u001a\u0004\u0018\u00010\bH\u0087 J9\u0010\u0017\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u000b\u001a\u00020\fH\u0087 JA\u0010\u001a\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\f2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u0004H\u0087 JE\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u00042\u0006\u0010\u001f\u001a\u00020\u00042\u000e\u0010 \u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u001d0!2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u0004H\u0007¢\u0006\u0002\u0010\"J\u0089\u0001\u0010#\u001a\u00020\u00062\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\u001b\u001a\u00020\f2\u0006\u0010$\u001a\u00020\f2\u0006\u0010\u0013\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010%\u001a\u00020\u000f2\u0006\u0010&\u001a\u00020\u000f2\u0006\u0010'\u001a\u00020\u000f2\u0006\u0010(\u001a\u00020\u000f2\u0006\u0010)\u001a\u00020\u000f2\u0006\u0010*\u001a\u00020\u000f2\u0006\u0010+\u001a\u00020\u000f2\u0006\u0010,\u001a\u00020\u000f2\u0006\u0010-\u001a\u00020\u000f2\u0006\u0010.\u001a\u00020/H\u0087 J1\u00100\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010%\u001a\u00020\u000f2\u0006\u0010&\u001a\u00020\u000fH\u0087 J\u0011\u00101\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u0004H\u0087 J)\u00102\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u0004H\u0087 J1\u00103\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\b2\u0006\u0010\u0013\u001a\u00020\u0004H\u0087 R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u00064"}, d2 = {"Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG$Companion;", "", "()V", "ETC1_BYTES_PER_PIXEL", "", "applyFlexibleMorph", "", "byteBuffer", "Ljava/nio/ByteBuffer;", "byteBuffer2", "i", "floats", "", "applyMeshMorph", "f", "", "byteBuffer3", "byteBuffer4", "byteBuffer5", "i2", "i3", "i4", "byteBuffer6", "applyMorphingTransform", "ints", "", "applyRiggedMeshMorph", "floats2", "bakeTerrain", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "w", "h", "sources", "", "(II[Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;[FII)Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "calcFlexiSections", "floats3", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10", "z", "", "checkFrustrumOcclusion", "getFlexiDataSize", "meshPrepareInfluenceBuffer", "meshPrepareSeparateInfluenceBuffer", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public final void applyFlexibleMorph(ByteBuffer byteBuffer, ByteBuffer byteBuffer2, int i, float[] floats) {
            OpenJPEG.applyFlexibleMorph(byteBuffer, byteBuffer2, i, floats);
        }

        @JvmStatic
        public final void applyMeshMorph(float f, ByteBuffer byteBuffer, ByteBuffer byteBuffer2, int i, ByteBuffer byteBuffer3, ByteBuffer byteBuffer4, ByteBuffer byteBuffer5, int i2, int i3, int i4, ByteBuffer byteBuffer6) {
            OpenJPEG.applyMeshMorph(f, byteBuffer, byteBuffer2, i, byteBuffer3, byteBuffer4, byteBuffer5, i2, i3, i4, byteBuffer6);
        }

        @JvmStatic
        public final void applyMorphingTransform(int i, ByteBuffer byteBuffer, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int[] ints, float[] floats) {
            OpenJPEG.applyMorphingTransform(i, byteBuffer, byteBuffer2, byteBuffer3, ints, floats);
        }

        @JvmStatic
        public final void applyRiggedMeshMorph(ByteBuffer byteBuffer, int i, float[] floats, float[] floats2, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int i2) {
            OpenJPEG.applyRiggedMeshMorph(byteBuffer, i, floats, floats2, byteBuffer2, byteBuffer3, i2);
        }

        @JvmStatic
        public final void calcFlexiSections(float[] floats, int i, float[] floats2, float[] floats3, int i2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, boolean z) {
            OpenJPEG.calcFlexiSections(floats, i, floats2, floats3, i2, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, z);
        }

        @JvmStatic
        public final int checkFrustrumOcclusion(float[] floats, float[] floats2, float f, float f2, float f3) {
            return OpenJPEG.checkFrustrumOcclusion(floats, floats2, f, f2, f3);
        }

        @JvmStatic
        public final int getFlexiDataSize(int i) {
            return OpenJPEG.getFlexiDataSize(i);
        }

        @JvmStatic
        public final void meshPrepareInfluenceBuffer(ByteBuffer byteBuffer, int i, ByteBuffer byteBuffer2, int i2) {
            OpenJPEG.meshPrepareInfluenceBuffer(byteBuffer, i, byteBuffer2, i2);
        }

        @JvmStatic
        public final void meshPrepareSeparateInfluenceBuffer(ByteBuffer byteBuffer, int i, ByteBuffer byteBuffer2, ByteBuffer byteBuffer3, int i2) {
            OpenJPEG.meshPrepareSeparateInfluenceBuffer(byteBuffer, i, byteBuffer2, byteBuffer3, i2);
        }

        private Companion() {
        }

        @JvmStatic
        public final OpenJPEG bakeTerrain(int w, int h, OpenJPEG[] sources, float[] floats, int i3, int i4) {
            Intrinsics.checkNotNullParameter(sources, "sources");
            Intrinsics.checkNotNullParameter(floats, "floats");
            OpenJPEG result = new OpenJPEG(w, h, 3, 2, 0, 0);
            ByteBuffer[] buffers = new ByteBuffer[sources.length];
            int[] widths = new int[sources.length];
            int[] heights = new int[sources.length];
            int[] components = new int[sources.length];
            int length = sources.length;
            for (int j = 0; j < length; j++) {
                OpenJPEG src = sources[j];
                if (src != null) {
                    buffers[j] = src.rawBuffer;
                    widths[j] = src.width;
                    heights[j] = src.height;
                    components[j] = src.num_components;
                } else {
                    buffers[j] = null;
                    widths[j] = 0;
                    heights[j] = 0;
                    components[j] = 0;
                }
            }
            ByteBuffer byteBuffer = result.rawBuffer;
            Intrinsics.checkNotNull(byteBuffer);
            result.bakeTerrainRaw(byteBuffer, w, h, buffers, widths, heights, components, floats, i3, i4);
            return result;
        }
    }

    static {
        System.loadLibrary("openjpeg");
    }
}
